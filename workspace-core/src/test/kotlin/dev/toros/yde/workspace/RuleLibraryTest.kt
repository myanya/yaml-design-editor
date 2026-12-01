package dev.toros.yde.workspace

import dev.toros.yde.semantic.schema.SchemaScaffold
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.edit.YamlOperation
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.DefaultYamlCodec
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.validate.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 規則ライブラリ（transforms ゾーンの `kind: library`）: 規則だけを持つ定義を、生成の定義が `uses` で取り込む。
 * 読み込み時に規則を合成してから変換定義として読むので、評価と系譜は合成後の規則だけを見る。ライブラリ自体は文書を作らない。
 * 文書の検証は、kind が library の文書だけ規則ライブラリのメタスキーマ（builtin-transform-library）で、ほかは生成の定義のメタスキーマで行う。
 */
class RuleLibraryTest {
    private val d = "$"

    private val schema = """
        id: task
        match: "tasks/*.yaml"
        entity: { type: task, defines: true }
        root:
          type: object
          label: 作業
          fields:
            - { key: id, type: id, required: true }
            - { key: memo, type: string }
        actions:
          - id: note-task
            label: メモを書く
            target: { entity: task }
            params: [{ key: memo, type: string, required: true }]
            do: [{ set: { path: memo, value: ${d}memo, of: self } }]
          - id: clear-task
            label: メモを削除する
            target: { entity: task }
            do: [{ delete: { path: memo, of: self } }]
    """.trimIndent()

    /** 引数つきの規則・`when` の別案つきの規則・ライブラリの中の規則を呼ぶ規則・`$of: model` を読む規則。 */
    private val library = """
        kind: library
        id: action-rules
        name: 操作の規則
        description: 前提 いまの場所は業務モデルの操作（actions の要素）
        rules:
          - id: titled
            with: [prefix]
            build:
              ${d}format: "{prefix}:{label}"
              ${d}with: { prefix: { ${d}copy: ., ${d}of: prefix }, label: { ${d}copy: label } }
          - { id: size, when: [{ path: params, empty: false }], build: 受け取る値あり }
          - { id: size, build: 受け取る値なし }
          - id: summary
            build:
              title: { ${d}apply: titled, ${d}with: { prefix: 操作 } }
              size: { ${d}apply: size }
          - id: all-actions
            build: { ${d}each: actions, ${d}of: model, ${d}build: { ${d}copy: id } }
    """.trimIndent()

    private val generator = """
        id: specs
        name: 操作の一覧
        each: actions
        uses: [action-rules]
        output: "design/{id}.yaml"
        build:
          id: { ${d}copy: id }
          summary: { ${d}apply: summary }
          direct: { ${d}apply: titled, ${d}with: { prefix: 直接 } }
          own: { ${d}apply: own }
          siblings: { ${d}apply: all-actions }
        rules:
          - { id: own, build: { ${d}case: { ${d}copy: id }, ${d}as: camel } }
    """.trimIndent()

    private fun store(extra: Map<String, String> = emptyMap(), generatorText: String? = generator, libraryText: String? = library) = InMemoryDocumentStore(
        buildMap {
            put(".yde/workspace.yaml", "ledger: [tasks, design]\n")
            put(".yde/schemas/task.yaml", schema)
            generatorText?.let { put(".yde/transforms/specs.yaml", it) }
            libraryText?.let { put(".yde/transforms/lib/action-rules.yaml", it) }
            putAll(extra)
        },
    )

    private fun errorsOf(extra: Map<String, String> = emptyMap(), generatorText: String? = generator, libraryText: String? = library) =
        Generators.plan(WorkspaceSession(store(extra, generatorText, libraryText))).errors

    @Test
    fun `取り込んだ規則を 引数つきでも when の別案つきでも適用できる`() {
        val plan = Generators.plan(WorkspaceSession(store()))
        assertEquals(emptyList(), plan.errors)
        val note = plan.outputs.single { it.document.value == "design/note-task.yaml" }.text
        assertTrue("title: 操作:メモを書く" in note, note)
        assertTrue("size: 受け取る値あり" in note, note)
        assertTrue("direct: 直接:メモを書く" in note, note)
        assertTrue("own: noteTask" in note, note)
        val clear = plan.outputs.single { it.document.value == "design/clear-task.yaml" }.text
        assertTrue("size: 受け取る値なし" in clear, clear)
    }

    @Test
    fun `取り込んだ規則の model は 取り込む定義の model を読む`() {
        val plan = Generators.plan(WorkspaceSession(store()))
        assertEquals(emptyList(), plan.errors)
        val note = plan.outputs.single { it.document.value == "design/note-task.yaml" }.text
        assertTrue(Regex("""siblings:\s*\n\s*- note-task\s*\n\s*- clear-task""").containsMatchIn(note), note)
        // input で model を組み替えた定義では、取り込んだ規則も組み替えた後の model を読む
        val reshaped = generator.replace("each: actions\n", "each: actions\ninput: { actions: [{ id: only-one, label: 1 件だけ }] }\n")
        val only = Generators.plan(WorkspaceSession(store(generatorText = reshaped)))
        assertEquals(emptyList(), only.errors)
        val text = only.outputs.single().text
        assertEquals("design/only-one.yaml", only.outputs.single().document.value)
        assertTrue(Regex("""siblings:\s*\n\s*- only-one\s*\n""").containsMatchIn(text) && "note-task" !in text, text)
    }

    @Test
    fun `input のひな型からも 取り込んだ規則を適用できる`() {
        val viaInput = """
            id: specs
            uses: [action-rules]
            output: design/all.yaml
            input: { names: { ${d}each: actions, ${d}apply: summary } }
            build: { names: { ${d}copy: names } }
        """.trimIndent()
        val plan = Generators.plan(WorkspaceSession(store(generatorText = viaInput)))
        assertEquals(emptyList(), plan.errors)
        assertTrue("title: 操作:メモを削除する" in plan.outputs.single().text, plan.outputs.single().text)
    }

    @Test
    fun `規則ライブラリは生成の対象にならない`() {
        val store = store()
        val session = WorkspaceSession(store)
        val plan = Generators.plan(session)
        assertEquals(emptyList(), plan.errors)
        assertEquals(setOf("specs"), plan.outputs.map { it.generator }.toSet(), "ライブラリの名前の出力は無い")
        assertEquals(listOf("specs"), Generators.definitions(session).first.map { it.id })
        val parsed = Generators.parseLibrary(YamlIO.parseToRaw(library), DocumentId(".yde/transforms/lib/action-rules.yaml"))
        assertEquals("action-rules", parsed.id)
        assertEquals(listOf("titled", "size", "summary", "all-actions"), parsed.ruleIds, "when の別案で同じ ID を複数書いた規則は 1 つ")
        assertTrue(session.apply(plan.transaction).ok)
        assertTrue(session.save().ok)
        assertTrue(Generators.plan(WorkspaceSession(store)).upToDate, "ライブラリがあっても、作り直すものは無い")
        // どこからも取り込まれない規則ライブラリは、エラーにしない
        val unused = store(generatorText = "id: specs\noutput: design/all.yaml\nbuild: { value: 1 }\n")
        assertEquals(emptyList(), Generators.plan(WorkspaceSession(unused)).errors)
        // 生成の対象に指定する・依存先に書くのはエラー（文書を作らない）
        val selected = Generators.plan(WorkspaceSession(store()), setOf("action-rules")).errors
        assertEquals(listOf("「action-rules」は規則ライブラリです（生成の対象ではありません。取り込む生成の定義を指定します）"), selected, "依存先のエラーとして重ねて報告しない")
        val depended = errorsOf(generatorText = generator.replace("uses: [action-rules]", "uses: [action-rules]\ndependsOn: [action-rules]"))
        assertTrue(depended.any { "依存先「action-rules」は規則ライブラリです" in it }, depended.toString())
    }

    @Test
    fun `同じ名前の規則が 取り込む定義とライブラリにあるとエラー`() {
        val clash = generator.replace("{ id: own, build:", "{ id: size, build: 自分の別案 }\n  - { id: own, build:")
        val errors = errorsOf(generatorText = clash)
        assertTrue(errors.any { "specs.yaml: 規則「size」は、取り込んだ規則ライブラリ「action-rules」（lib/action-rules.yaml）にもあります" in it }, errors.toString())
    }

    @Test
    fun `同じ名前の規則が 取り込んだライブラリどうしにあるとエラー`() {
        val other = "kind: library\nid: other-rules\nrules:\n  - { id: titled, with: [prefix], build: x }\n"
        val both = generator.replace("uses: [action-rules]", "uses: [action-rules, other-rules]")
        val errors = errorsOf(mapOf(".yde/transforms/lib/other-rules.yaml" to other), generatorText = both)
        assertTrue(
            errors.any { "規則「titled」が、取り込んだ規則ライブラリ「action-rules」（lib/action-rules.yaml）と規則ライブラリ「other-rules」（lib/other-rules.yaml）の両方にあります" in it },
            errors.toString(),
        )
        // 一緒に取り込まれなければ、ライブラリどうしで同じ名前の規則を持てる
        assertEquals(emptyList(), errorsOf(mapOf(".yde/transforms/lib/other-rules.yaml" to other)))
    }

    @Test
    fun `uses に書けるのは ある規則ライブラリだけ`() {
        val missing = errorsOf(generatorText = generator.replace("uses: [action-rules]", "uses: [action-rules, nope]"))
        assertTrue(missing.any { "specs.yaml.uses: 規則ライブラリ「nope」がありません（ある規則ライブラリ: action-rules）" in it }, missing.toString())
        val plain = "id: plain\noutput: design/plain.yaml\nbuild: { value: 1 }\nrules:\n  - { id: shared, build: x }\n"
        val notLibrary = errorsOf(mapOf(".yde/transforms/plain.yaml" to plain), generatorText = generator.replace("uses: [action-rules]", "uses: [action-rules, plain]"))
        assertTrue(notLibrary.any { "specs.yaml.uses: 「plain」は規則ライブラリではありません（plain.yaml は生成の定義です" in it }, notLibrary.toString())
        val twice = errorsOf(generatorText = generator.replace("uses: [action-rules]", "uses: [action-rules, action-rules]"))
        assertTrue(twice.any { "規則ライブラリ「action-rules」を 2 回書いています" in it }, twice.toString())
        val shape = errorsOf(generatorText = generator.replace("uses: [action-rules]", "uses: action-rules"))
        assertTrue(shape.any { "specs.yaml.uses は規則ライブラリの ID の配列です" in it }, shape.toString())
        val notArray = errorsOf(generatorText = generator.replace(Regex("""rules:\n.*$"""), "rules: { own: x }"))
        assertTrue(notArray.any { "specs.yaml.rules は規則の配列で書きます" in it }, notArray.toString())
        val kind = errorsOf(generatorText = generator.replace("id: specs", "id: specs\nkind: other"))
        assertTrue(kind.any { "kind は transform（生成の定義。既定）か library（規則ライブラリ）で書きます: other" in it }, kind.toString())
        // 値が空の kind は、書かないときと同じ（生成の定義）
        for (empty in listOf("kind:", "kind: \"\"")) assertEquals(emptyList(), errorsOf(generatorText = generator.replace("id: specs", "id: specs\n$empty")), empty)
    }

    @Test
    fun `規則ライブラリは 規則だけを持ち ほかのライブラリを取り込めない`() {
        val nested = errorsOf(libraryText = library.replace("id: action-rules", "id: action-rules\nuses: [other-rules]"))
        assertTrue(nested.any { "lib/action-rules.yaml: 規則ライブラリは、ほかの規則ライブラリを取り込めません" in it }, nested.toString())
        // 読めなかったライブラリを取り込む定義は「ありません」でなく、ライブラリのエラーを直すように伝える
        assertTrue(nested.any { "specs.yaml.uses: 規則ライブラリ「action-rules」にエラーがあるため、取り込めません" in it }, nested.toString())
        for ((name, line) in forbiddenInLibrary - "uses") {
            val errors = errorsOf(libraryText = library.replace("id: action-rules", "id: action-rules\n$line"))
            assertTrue(errors.any { "lib/action-rules.yaml: 規則ライブラリ（kind: library）に $name は書けません" in it }, "$line: $errors")
        }
        val empty = errorsOf(libraryText = "kind: library\nid: action-rules\n")
        assertTrue(empty.any { "lib/action-rules.yaml: 規則ライブラリには rules（規則の配列）が必要です" in it }, empty.toString())
    }

    /** 生成の定義には書けて、規則ライブラリには書けないキー（キー → 書いた 1 行）。読み取りのキーの集合から決まる。 */
    private val forbiddenInLibrary: Map<String, String> = mapOf(
        "output" to "output: design/x.yaml", "build" to "build: { value: 1 }", "each" to "each: actions", "input" to "input: { value: 1 }", "checks" to "checks: [{ value: 1 }]",
        "dependsOn" to "dependsOn: [specs]", "scope" to "scope: business", "stage" to "stage: basic", "uses" to "uses: [other-rules]",
    ).also { assertEquals(Generators.KEYS - Generators.LIBRARY_KEYS, it.keys, "規則ライブラリに書けないキーが増減したら、この表と文書の説明も直す") }

    @Test
    fun `ID は生成の定義と規則ライブラリで 1 つの名前空間で 重複はどの種類の文書かを添えて報告する`() {
        val libraries = errorsOf(mapOf(".yde/transforms/lib/copy.yaml" to library))
        assertTrue(libraries.any { it == "規則ライブラリID「action-rules」が重複しています（lib/action-rules.yaml, lib/copy.yaml）" }, libraries.toString())
        val plain = "id: plain\noutput: design/plain.yaml\nbuild: { value: 1 }\n"
        val definitions = errorsOf(mapOf(".yde/transforms/plain.yaml" to plain, ".yde/transforms/plain-copy.yaml" to plain))
        assertTrue(definitions.any { it == "生成の定義ID「plain」が重複しています（plain-copy.yaml, plain.yaml）" }, definitions.toString())
        // 生成の定義と規則ライブラリが同じ ID を持つ（uses を書かなくても、読み込みでエラー）
        val mixed = errorsOf(mapOf(".yde/transforms/same.yaml" to plain.replace("id: plain", "id: action-rules")), generatorText = null)
        assertTrue(
            mixed.any { "ID「action-rules」が、生成の定義と規則ライブラリで重複しています（lib/action-rules.yaml（規則ライブラリ）, same.yaml（生成の定義））" in it },
            mixed.toString(),
        )
        assertTrue(Generators.plan(WorkspaceSession(store(mapOf(".yde/transforms/same.yaml" to plain.replace("id: plain", "id: action-rules")), generatorText = null))).outputs.isEmpty())
    }

    @Test
    fun `取り込んだ規則のエラーを添えて投げ直すときは 元の例外を cause に残す`() {
        val source = DocumentId(".yde/transforms/specs.yaml")
        val libraries = mapOf("action-rules" to Generators.parseLibrary(YamlIO.parseToRaw(library), DocumentId(".yde/transforms/lib/action-rules.yaml")))
        val wrongArguments = generator.replace("direct: { ${d}apply: titled, ${d}with: { prefix: 直接 } }", "direct: { ${d}apply: titled }")
        val noted = assertFailsWith<IllegalStateException> { Generators.parse(YamlIO.parseToRaw(wrongArguments), source, libraries) }
        assertTrue("規則「titled」は規則ライブラリ「action-rules」（lib/action-rules.yaml）の規則です" in noted.message.orEmpty(), noted.message)
        val cause = assertNotNull(noted.cause, "元の例外（変換定義の読み取りのエラー）を捨てない")
        assertTrue(noted.message!!.startsWith(cause.message!!), "元の文面の後ろに添える: ${cause.message}")
        // 添えるものが無いエラー（自分の規則のエラー）は、元の例外のまま通す
        val own = assertFailsWith<Exception> { Generators.parse(YamlIO.parseToRaw(generator.replace("own: { ${d}apply: own }", "own: { ${d}apply: nope }")), source, libraries) }
        assertNull(own.cause)
        assertTrue("規則「nope」が rules にありません" in own.message.orEmpty() && "規則ライブラリ「" !in own.message.orEmpty(), own.message)
    }

    @Test
    fun `規則ライブラリの中のエラーは ライブラリの文書名つきで報告する`() {
        // 取り込む定義の規則（own）を呼ぶライブラリは、単体で閉じていないのでエラー
        val open = errorsOf(libraryText = library.replace("size: { ${d}apply: size }", "size: { ${d}apply: own }"))
        assertTrue(open.any { "lib/action-rules.yaml（規則ライブラリ）: 規則「own」が rules にありません（ある規則: titled, size, summary, all-actions）" in it }, open.toString())
        assertTrue(open.none { it.startsWith("specs.yaml: 規則") }, "取り込む定義のエラーとしては出さない: $open")
        val unknownPlace = errorsOf(libraryText = library.replace("${d}of: model", "${d}of: workspace"))
        assertTrue(unknownPlace.any { it.startsWith("lib/action-rules.yaml（規則ライブラリ）: ") && "「workspace」" in it }, unknownPlace.toString())
        val badRule = errorsOf(libraryText = library.replace("- id: summary", "- id: summary\n    unknown: 1"))
        assertTrue(badRule.any { "lib/action-rules.yaml（規則ライブラリ）.rules[3]: 未知のキーです: unknown" in it }, badRule.toString())
        // 取り込む定義からの適用のエラーには、規則がどのライブラリのものかを添える
        val wrongArguments = errorsOf(generatorText = generator.replace("direct: { ${d}apply: titled, ${d}with: { prefix: 直接 } }", "direct: { ${d}apply: titled }"))
        assertTrue(
            wrongArguments.any { it.startsWith("specs.yaml: 規則「titled」へ渡す値") && "規則「titled」は規則ライブラリ「action-rules」（lib/action-rules.yaml）の規則です" in it },
            wrongArguments.toString(),
        )
        // 適用中のエラー（同じ場所へ適用し直す）にも、ライブラリを添える
        val looping = library.replace("- id: summary", "- { id: again, build: { ${d}apply: again } }\n  - id: summary")
        val runtime = errorsOf(libraryText = looping, generatorText = generator.replace("own: { ${d}apply: own }", "own: { ${d}apply: again }"))
        assertTrue(
            runtime.any { it.startsWith("specs: ") && "規則「again」は規則ライブラリ「action-rules」（lib/action-rules.yaml）の規則です" in it },
            runtime.toString(),
        )
    }

    @Test
    fun `系譜は 取り込んだ規則の読み取りを含み ライブラリは行にならない`() {
        val lineage = Generators.lineage(WorkspaceSession(store()))
        assertEquals(listOf("specs"), lineage.map { it["id"] })
        val row = lineage.single()
        assertEquals(listOf("action-rules"), row["uses"])
        val reads = row["reads"] as List<*>
        // label と params は、取り込んだ規則（titled・size）だけが読む。actions[*].id は model を読む規則（all-actions）と自分のひな型
        assertTrue(reads.containsAll(listOf("actions[*].id", "actions[*].label", "actions[*].params")), reads.toString())
    }

    @Test
    fun `uses を書かない定義は 規則ライブラリがあっても同じ結果になる`() {
        val plain = """
            id: specs
            each: actions
            output: "design/{id}.yaml"
            build:
              id: { ${d}copy: id }
              size: { ${d}apply: size }
            rules:
              - { id: size, build: 自分の規則 }
        """.trimIndent()
        val without = Generators.plan(WorkspaceSession(store(generatorText = plain, libraryText = null)))
        val with = Generators.plan(WorkspaceSession(store(generatorText = plain)))
        assertEquals(emptyList(), without.errors)
        assertEquals(emptyList(), with.errors, "取り込んでいないライブラリの規則（size）とは衝突しない")
        assertEquals(without.outputs, with.outputs)
        assertTrue(with.outputs.all { "size: 自分の規則" in it.text })
        val explicit = Generators.plan(WorkspaceSession(store(generatorText = plain.replace("id: specs", "id: specs\nkind: transform"))))
        assertEquals(without.outputs, explicit.outputs, "kind: transform は、書かないときと同じ")
        val lineage = Generators.lineage(WorkspaceSession(store(generatorText = plain, libraryText = null))).single()
        assertTrue("uses" !in lineage.keys, "取り込みの無い定義の系譜に uses の行は出さない")
    }

    private fun loaded(store: InMemoryDocumentStore): LoadedWorkspace {
        val layout = WorkspaceReader.load(store).layout
        return WorkspaceReader.load(store, builtins = BuiltinSchemaResources.kernelSchemas(layout)).also { assertEquals(emptyList(), it.schemaErrors) }
    }

    /** メタスキーマを入れて、transforms ゾーンの文書を検証した結果（文書 → 重さ・場所・文面）。 */
    private fun validated(store: InMemoryDocumentStore): Map<String, List<Triple<Severity, String, String>>> =
        WorkspaceCheckRunner.validateAll(loaded(store)).filterKeys { it.value.startsWith(".yde/transforms/") }
            .mapKeys { it.key.value.removePrefix(".yde/transforms/") }
            .mapValues { (_, v) -> v.issues.map { Triple(it.severity, it.path.pretty(), it.message) } }.filterValues { it.isNotEmpty() }

    @Test
    fun `規則ライブラリと uses を書いた定義は 文書の検証でエラーにも警告にもならない`() {
        assertEquals(emptyMap(), validated(store()))
        assertEquals(emptyMap(), validated(store(generatorText = generator.replace("id: specs", "id: specs\nkind: transform"))))
    }

    @Test
    fun `メタスキーマは kind が library の文書だけ 規則ライブラリのものになる`() {
        val definition = "id: {id}\noutput: design/{id}.yaml\nbuild: { value: 1 }\n"
        fun text(id: String, kind: String?) = (kind?.let { "$it\n" } ?: "") + definition.replace("{id}", id)
        val documents = mapOf(
            "plain.yaml" to text("plain", null), "explicit.yaml" to text("explicit", "kind: transform"), "empty.yaml" to text("empty", "kind:"),
            "blank.yaml" to text("blank", "kind: \"\""), "other.yaml" to text("other", "kind: other"), "nested.yaml" to text("nested", "kind: [library]"),
        )
        val store = store(
            documents.mapKeys { ".yde/transforms/${it.key}" } + mapOf(
                // ほかの場所の文書は、kind: library と書いても割り当てが変わらない
                ".yde/reports/list.yaml" to "kind: library\nid: list\n", ".yde/stages/basic/rule.yaml" to "kind: library\nid: rule\n",
                ".yde/schemas/shared.yaml" to "id: shared\nkind: library\ndefinitions: { 名前: { type: string } }\n", "tasks/t1.yaml" to "kind: library\nid: t1\n",
            ),
        )
        val loaded = loaded(store)
        fun schemaOf(rel: String) = loaded.snapshot.documents.getValue(DocumentId(rel)).schemaId
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaOf(".yde/transforms/lib/action-rules.yaml"))
        for (name in documents.keys + "specs.yaml") assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaOf(".yde/transforms/$name"), name)
        assertEquals("builtin-report", schemaOf(".yde/reports/list.yaml"))
        assertEquals("builtin-stage", schemaOf(".yde/stages/basic/rule.yaml"))
        assertEquals(WorkspaceReader.META_SCHEMA_ID, schemaOf(".yde/schemas/shared.yaml"))
        assertEquals("task", schemaOf("tasks/t1.yaml"))
        // 生成の読み取りも同じ分け方（規則ライブラリは 1 件。ほかは生成の定義として読み、不正な kind はその読み取りのエラー）
        val (definitions, errors) = Generators.definitions(WorkspaceSession(store))
        assertEquals(setOf("plain", "explicit", "empty", "blank", "specs"), definitions.map { it.id }.toSet())
        assertEquals(setOf("other.yaml", "nested.yaml"), errors.map { it.substringBefore(':') }.toSet(), errors.toString())
        // 文書の検証では、不正な kind は選択肢の検査で指摘する。スカラーでない値は選択肢の検査の対象外なので、読み込みエラーの指摘で分かる
        val issues = validated(store)
        assertEquals(setOf("other.yaml", "nested.yaml"), issues.keys)
        assertTrue(issues.getValue("other.yaml").single().let { it.first == Severity.ERROR && it.second == "kind" && "選択肢 [transform, library]" in it.third }, issues.toString())
        assertTrue(issues.getValue("nested.yaml").single().let { it.first == Severity.ERROR && it.third.startsWith("生成の定義を読み込めません: nested.yaml: kind は ") }, issues.toString())
        // 場所だけで選ぶ処理（新しい文書の初期値など）は、生成の定義のメタスキーマ
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, WorkspaceReader.matchingSchema(".yde/transforms/new.yaml", loaded.schemas, loaded.layout) { null }?.id)
    }

    @Test
    fun `transforms ゾーンの外の文書は 規則ライブラリのメタスキーマの match を広げても kind を見ない`() {
        val wide = "id: ${WorkspaceReader.RULE_LIBRARY_SCHEMA_ID}\nmatch: \"**/*.yaml\"\nroot: { type: object, unknownFields: error, fields: [{ key: id, type: id }] }\n"
        val note = "kind: library\nid: n1\n"
        val store = store(mapOf(".yde/workspace.yaml" to "ledger: [tasks, design, notes]\n", ".yde/schemas/library-meta.yaml" to wide, "notes/n1.yaml" to note))
        val loaded = loaded(store)
        fun schemaOf(rel: String) = loaded.snapshot.documents.getValue(DocumentId(rel)).schemaId
        assertNull(schemaOf("notes/n1.yaml"), "場所に合うスキーマが無い文書は、kind: library と書いても割り当てが無いまま")
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaOf(".yde/transforms/lib/action-rules.yaml"))
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaOf(".yde/transforms/specs.yaml"))
        assertEquals(emptyList(), WorkspaceCheckRunner.validateAll(loaded)[DocumentId("notes/n1.yaml")]?.issues.orEmpty().map { it.message })
        // 生成の定義のメタスキーマの match まで広げても、transforms ゾーンの外では kind を見ない（生成の定義のメタスキーマのまま）
        val wideTransform = "id: ${WorkspaceReader.TRANSFORM_SCHEMA_ID}\nmatch: \"**/*.yaml\"\nroot: { type: object, fields: [{ key: id, type: id }] }\n"
        val both = loaded(store(mapOf(
            ".yde/workspace.yaml" to "ledger: [tasks, design, notes]\n", ".yde/schemas/library-meta.yaml" to wide,
            ".yde/schemas/transform-meta.yaml" to wideTransform, "notes/n1.yaml" to note,
        )))
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, both.snapshot.documents.getValue(DocumentId("notes/n1.yaml")).schemaId)
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, both.snapshot.documents.getValue(DocumentId(".yde/transforms/lib/action-rules.yaml")).schemaId)
    }

    @Test
    fun `利用者のスキーマが先に合えば 生成の定義も規則ライブラリも そのスキーマになる`() {
        val catchAll = "id: anything\nmatch: \"**/*.yaml\"\nroot: { type: object, fields: [{ key: id, type: id }] }\n"
        val loaded = loaded(store(mapOf(".yde/schemas/anything.yaml" to catchAll)))
        fun schemaOf(rel: String) = loaded.snapshot.documents.getValue(DocumentId(rel)).schemaId
        assertEquals("anything", schemaOf(".yde/transforms/specs.yaml"))
        assertEquals("anything", schemaOf(".yde/transforms/lib/action-rules.yaml"), "規則ライブラリだけ ID の指定を先に効かせない")
    }

    @Test
    fun `利用者が規則ライブラリのメタスキーマだけを上書きしても 生成の定義には適用されない`() {
        val override = "id: ${WorkspaceReader.RULE_LIBRARY_SCHEMA_ID}\nmatch: \".yde/transforms/**/*.yaml\"\nroot: { type: object, fields: [{ key: id, type: id }] }\n"
        val loaded = loaded(store(mapOf(".yde/schemas/library-meta.yaml" to override)))
        // 利用者のスキーマは一覧の前にあるが、kind: library でない文書の候補にはしない
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, loaded.schemas.first { it.matches(".yde/transforms/specs.yaml") }.id)
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, loaded.snapshot.documents.getValue(DocumentId(".yde/transforms/specs.yaml")).schemaId)
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, loaded.snapshot.documents.getValue(DocumentId(".yde/transforms/lib/action-rules.yaml")).schemaId)
    }

    @Test
    fun `kind を書き換えると 保存や再読み込みを待たずにメタスキーマを割り当て直す`() {
        val store = store()
        val session = WorkspaceSession(store, builtins = BuiltinSchemaResources.kernelSchemas(WorkspaceReader.load(store).layout))
        val id = DocumentId(".yde/transforms/lib/action-rules.yaml")
        fun schemaId() = session.snapshot.documents.getValue(id).schemaId
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaId())
        val edit = WorkspaceTransaction(session.version, ChangeIntent("種類を変える"), listOf(
            WorkspaceOperation.EditDocument(id, listOf(YamlOperation.SetScalar(listOf("kind"), "transform"))),
        ))
        assertTrue(session.apply(edit).ok)
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaId(), "生成の定義として検証される（output・build の必須が指摘される）")
        assertTrue(session.undo().ok)
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaId(), "Undo で戻る")
        val replaced = DefaultYamlCodec.parse(id, "id: action-rules\noutput: design/x.yaml\nbuild: { value: 1 }\n")
        assertTrue(session.apply(WorkspaceTransaction(session.version, ChangeIntent("置き換える"), listOf(WorkspaceOperation.ReplaceDocument(id, replaced)))).ok)
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaId())
        // Undo・Redo でも、その時点の中身の kind で割り当て直す
        assertTrue(session.undo().ok)
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaId(), "置き換えの Undo で戻る")
        assertTrue(session.redo().ok)
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaId(), "Redo で、置き換えた後の割り当てになる")
    }

    @Test
    fun `replaceDocument と derivedWith も 中身の kind でメタスキーマを割り当て直す`() {
        val store = store()
        val session = WorkspaceSession(store, builtins = BuiltinSchemaResources.kernelSchemas(WorkspaceReader.load(store).layout))
        val libraryId = DocumentId(".yde/transforms/lib/action-rules.yaml")
        val definitionId = DocumentId(".yde/transforms/specs.yaml")
        fun schemaId(id: DocumentId) = session.snapshot.documents.getValue(id).schemaId
        val asDefinition = DefaultYamlCodec.parse(libraryId, "id: action-rules\nrules: []\n")
        val asLibrary = DefaultYamlCodec.parse(definitionId, "kind: library\nid: specs\nrules: [{ id: r, build: 1 }]\n")
        fun structural(derived: WorkspaceDerivedState, id: DocumentId) = derived.structuralIssues[id].orEmpty().map { it.path.pretty() to it.message }

        // derivedWith: セッションの状態は変えずに、重ねた内容の kind で検証する
        val overlaid = session.derivedWith(mapOf(libraryId to asDefinition, definitionId to asLibrary))
        assertEquals(listOf("output", "build"), structural(overlaid, libraryId).map { it.first }, "kind を削除した文書は、生成の定義として必須を指摘する")
        assertEquals(emptyList(), structural(overlaid, definitionId), "kind: library にした文書は、規則ライブラリとして検証する（output・build は必須でない）")
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaId(libraryId), "セッションの割り当ては変わらない")
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaId(definitionId))

        // replaceDocument（画面の編集内容の反映。履歴に積まない）
        assertTrue(session.replaceDocument(libraryId, asDefinition).ok)
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schemaId(libraryId))
        assertTrue(session.replaceDocument(definitionId, asLibrary).ok)
        assertEquals(WorkspaceReader.RULE_LIBRARY_SCHEMA_ID, schemaId(definitionId))
        assertEquals(listOf("output", "build"), structural(session.derivedWith(mapOf(DocumentId("tasks/none.yaml") to null)), libraryId).map { it.first })
    }

    @Test
    fun `生成の定義の必須は項目の場所で指摘する`() {
        val issues = validated(store(
            mapOf(
                ".yde/transforms/no-output.yaml" to "id: no-output\nbuild: { value: 1 }\n",
                ".yde/transforms/empty-output.yaml" to "id: empty-output\noutput: \"\"\nbuild: { value: 1 }\n",
                ".yde/transforms/blank-output.yaml" to "id: blank-output\noutput: \"  \"\nbuild: { value: 1 }\n",
                ".yde/transforms/no-build.yaml" to "id: no-build\noutput: design/no-build.yaml\n",
                ".yde/transforms/empty-kind.yaml" to "kind:\nid: empty-kind\n",
            ),
        ))
        val output = Triple(Severity.ERROR, "output", "必須項目「作る文書の場所」が未設定です")
        val build = Triple(Severity.ERROR, "build", "必須項目「文書の中身（変換のひな型）」が未設定です")
        assertEquals(
            mapOf(
                "no-output.yaml" to listOf(output), "empty-output.yaml" to listOf(output), "blank-output.yaml" to listOf(output),
                "no-build.yaml" to listOf(build), "empty-kind.yaml" to listOf(output, build),
            ),
            issues,
        )
    }

    @Test
    fun `規則ライブラリの必須と書けないキーは 項目の場所で指摘する`() {
        val written = forbiddenInLibrary.values.joinToString("\n")
        val issues = validated(store(
            mapOf(
                ".yde/transforms/lib/no-rules.yaml" to "kind: library\nid: no-rules\n",
                ".yde/transforms/lib/empty-rules.yaml" to "kind: library\nid: empty-rules\nrules: []\n",
            ),
            libraryText = "$library\n$written\nunknown: 1\n",
        ))
        assertEquals(listOf(Triple(Severity.ERROR, "rules", "必須項目「名前を付けた組み立て」が未設定です")), issues.getValue("lib/no-rules.yaml"))
        assertEquals(listOf(Triple(Severity.ERROR, "(root)", "rules に規則を 1 つ以上書きます — 空の規則ライブラリ")), issues.getValue("lib/empty-rules.yaml"))
        // 生成の定義にだけ書けるキーも、どちらにも無いキーも、未知のキーとしてエラー
        assertEquals(
            (forbiddenInLibrary.keys + "unknown").map { Triple(Severity.ERROR, it, "スキーマに定義されていない項目です: $it") }.toSet(),
            issues.getValue("lib/action-rules.yaml").toSet(),
        )
        // エラーのある規則ライブラリを取り込む定義には、取り込めないことを指摘する（生成の errors と同じ文面）
        assertEquals(
            listOf(Triple(Severity.ERROR, "uses", "生成の定義を読み込めません: specs.yaml.uses: 規則ライブラリ「action-rules」にエラーがあるため、取り込めません（規則ライブラリのエラーを先に直します）")),
            issues.getValue("specs.yaml"),
        )
        assertEquals(setOf("lib/no-rules.yaml", "lib/empty-rules.yaml", "lib/action-rules.yaml", "specs.yaml"), issues.keys)
    }

    /** メタスキーマのルートの項目（資源の原文から。キー → 項目の定義）。 */
    private fun rootFields(resource: String): Map<String, Map<*, *>> =
        ((((YamlIO.parseToRaw(BuiltinSchemaResources.text(resource)) as Map<*, *>)["root"] as Map<*, *>)["fields"] as List<*>)).map { it as Map<*, *> }
            .associateBy { it["key"].toString() }

    @Test
    fun `メタスキーマに書けるキーは 読み取りのキーの集合と同じ`() {
        val transform = rootFields("transform")
        val library = rootFields("transform-library")
        assertEquals(Generators.KEYS, transform.keys, "builtin-schemas/transform.yaml のルートの項目と Generators.KEYS（どちらかに追加したら、もう一方にも追加する）")
        assertEquals(Generators.LIBRARY_KEYS, library.keys, "builtin-schemas/transform-library.yaml のルートの項目と Generators.LIBRARY_KEYS")
        val libraryRoot = (YamlIO.parseToRaw(BuiltinSchemaResources.text("transform-library")) as Map<*, *>)["root"] as Map<*, *>
        assertEquals("error", libraryRoot["unknownFields"], "規則ライブラリに書けないキーは、検証でもエラー（読み取りと同じ）")
        // 必須: 生成の定義は id・output・build、規則ライブラリは kind・id・rules（読み取りが「必要です」で止めるものと同じ）
        assertEquals(setOf("id", "output", "build"), transform.filterValues { it["required"] == true }.keys)
        assertEquals(setOf("kind", "id", "rules"), library.filterValues { it["required"] == true }.keys)
        assertEquals(listOf(Generators.KIND_TRANSFORM, Generators.KIND_LIBRARY), (transform.getValue("kind")["values"] as List<*>).map { (it as Map<*, *>)["value"] })
        assertEquals(listOf(Generators.KIND_LIBRARY), (library.getValue("kind")["values"] as List<*>).map { (it as Map<*, *>)["value"] })
        // 規則 1 つの項目は、2 つのメタスキーマで同じ（片方だけを直さない）
        assertEquals(transform.getValue("rules")["item"], library.getValue("rules")["item"])
    }

    @Test
    fun `新しい生成の定義の初期値は id と output と build`() {
        val loaded = loaded(store())
        val schema = assertNotNull(WorkspaceReader.matchingSchema(".yde/transforms/new.yaml", loaded.schemas, loaded.layout) { null })
        assertEquals(WorkspaceReader.TRANSFORM_SCHEMA_ID, schema.id)
        assertEquals(mapOf("id" to "", "output" to "", "build" to ""), YamlIO.toAny(SchemaScaffold.defaultTree(schema.tree)))
        // ファイルのパターンから作る文書（DocumentScaffolds）も、場所だけで生成の定義のメタスキーマを選ぶ
        val scaffold = DocumentScaffolds.scaffold(".yde/transforms/{id}.yaml", "new", loaded.schemas)
        assertEquals(setOf("id", "output", "build"), (scaffold.root as YNode.Map).entries.keys)
    }

    @Test
    fun `規則ライブラリの規則と checks の中でも let と名前の参照と 名前で指定するキーを使える`() {
        val lookup = """
            kind: library
            id: action-rules
            rules:
              # 表を let に書き、渡された名前のキーで読む
              - id: kind-label
                with: [kind]
                build:
                  ${d}let:
                    table: { set: { label: 書き込み }, delete: { label: 削除 } }
                    entry: { ${d}copy: '[${d}kind]', ${d}of: table }
                  ${d}build:
                    ${d}first:
                      - { ${d}when: [{ path: ${d}entry, exists: true }], ${d}then: { ${d}format: '{k}={l}', ${d}with: { k: ${d}kind, l: { ${d}copy: label, ${d}of: entry } } } }
                      - { ${d}format: '{k}=不明', ${d}with: { k: ${d}kind } }
        """.trimIndent()
        val generatorText = """
            id: specs
            each: actions
            uses: [action-rules]
            output: "design/{id}.yaml"
            checks:
              - ${d}let:
                  known: [note-task, clear-task]
                ${d}build:
                  ${d}fail:
                    ${d}each: actions
                    ${d}build: { ${d}when: [{ not: { path: id, oneOf: ${d}known } }], ${d}then: { ${d}format: '操作 {id} は対象外です' } }
            build:
              id: { ${d}copy: id }
              kinds:
                ${d}each: effects
                ${d}build: { ${d}apply: kind-label, ${d}with: { kind: { ${d}copy: op } } }
        """.trimIndent()
        val plan = Generators.plan(WorkspaceSession(store(generatorText = generatorText, libraryText = lookup)))
        assertEquals(emptyList(), plan.errors)
        val outputs = plan.outputs.associate { it.document.value to YamlIO.parseToRaw(it.text) }
        assertEquals(mapOf("id" to "note-task", "kinds" to listOf("set=書き込み")), outputs["design/note-task.yaml"])
        assertEquals(mapOf("id" to "clear-task", "kinds" to listOf("delete=削除")), outputs["design/clear-task.yaml"])
        // checks の let の名前で止める
        val stopped = Generators.plan(WorkspaceSession(store(generatorText = generatorText.replace("known: [note-task, clear-task]", "known: [note-task]"), libraryText = lookup)))
        assertEquals(listOf("specs: 操作 clear-task は対象外です"), stopped.errors)
        // 宣言していない名前の [${d}名前] は、定義の読み込みエラー（黙って「無い」にしない）
        val undeclared = errorsOf(generatorText = generatorText, libraryText = lookup.replace("'[${d}kind]'", "'[${d}kinds]'"))
        assertTrue(undeclared.any { "lib/action-rules.yaml（規則ライブラリ）: パスの [${d}kinds] の名前「kinds」が宣言されていません（ここで読める名前: kind・table。" in it }, undeclared.toString())
        // ライブラリの規則は、取り込む定義の let の名前を読めない
        val leaked = errorsOf(generatorText = generatorText, libraryText = lookup.replace("with: { k: ${d}kind } }", "with: { k: ${d}known } }"))
        assertTrue(leaked.any { "受け取る値「${d}known」が params に宣言されていません" in it }, leaked.toString())
    }
}
