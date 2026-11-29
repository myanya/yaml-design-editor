package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.validate.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 規則ライブラリ（transforms ゾーンの `kind: library`）: 規則だけを持つ定義を、生成の定義が `uses` で取り込む。
 * 読み込み時に規則を合成してから変換定義として読むので、評価と系譜は合成後の規則だけを見る。ライブラリ自体は文書を作らない。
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
            label: メモを消す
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
    fun `取り込んだ規則を 引数つきでも when の別案つきでも当てられる`() {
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
    fun `input のひな型からも 取り込んだ規則を当てられる`() {
        val viaInput = """
            id: specs
            uses: [action-rules]
            output: design/all.yaml
            input: { names: { ${d}each: actions, ${d}apply: summary } }
            build: { names: { ${d}copy: names } }
        """.trimIndent()
        val plan = Generators.plan(WorkspaceSession(store(generatorText = viaInput)))
        assertEquals(emptyList(), plan.errors)
        assertTrue("title: 操作:メモを消す" in plan.outputs.single().text, plan.outputs.single().text)
    }

    @Test
    fun `規則ライブラリは生成の対象にならない`() {
        val store = store()
        val session = WorkspaceSession(store)
        val plan = Generators.plan(session)
        assertEquals(emptyList(), plan.errors)
        assertEquals(setOf("specs"), plan.outputs.map { it.generator }.toSet(), "ライブラリの名前の出力は無い")
        assertEquals(listOf("specs"), Generators.definitions(session).first.map { it.id })
        assertEquals(listOf("action-rules"), Generators.libraries(session).map { it.id })
        assertEquals(listOf("titled", "size", "summary", "all-actions"), Generators.libraries(session).single().ruleIds)
        assertTrue(session.apply(plan.transaction).ok)
        assertTrue(session.save().ok)
        assertTrue(Generators.plan(WorkspaceSession(store)).upToDate, "ライブラリがあっても、作り直すものは無い")
        // どこからも取り込まれない規則ライブラリは、エラーにしない
        val unused = store(generatorText = "id: specs\noutput: design/all.yaml\nbuild: { value: 1 }\n")
        assertEquals(emptyList(), Generators.plan(WorkspaceSession(unused)).errors)
        // 生成の対象に指定する・依存先に書くのはエラー（文書を作らない）
        val selected = Generators.plan(WorkspaceSession(store()), setOf("action-rules")).errors
        assertTrue(selected.any { "「action-rules」は規則ライブラリです" in it }, selected.toString())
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
    }

    @Test
    fun `規則ライブラリは 規則だけを持ち ほかのライブラリを取り込めない`() {
        val nested = errorsOf(libraryText = library.replace("id: action-rules", "id: action-rules\nuses: [other-rules]"))
        assertTrue(nested.any { "lib/action-rules.yaml: 規則ライブラリは、ほかの規則ライブラリを取り込めません" in it }, nested.toString())
        // 読めなかったライブラリを取り込む定義は「ありません」でなく、ライブラリのエラーを直すように伝える
        assertTrue(nested.any { "specs.yaml.uses: 規則ライブラリ「action-rules」にエラーがあるため、取り込めません" in it }, nested.toString())
        for (key in listOf("output: design/x.yaml", "build: { value: 1 }", "each: actions", "input: { value: 1 }", "dependsOn: [specs]", "scope: business", "stage: basic")) {
            val errors = errorsOf(libraryText = library.replace("id: action-rules", "id: action-rules\n$key"))
            val name = key.substringBefore(':')
            assertTrue(errors.any { "lib/action-rules.yaml: 規則ライブラリ（kind: library）に $name は書けません" in it }, "$key: $errors")
        }
        val empty = errorsOf(libraryText = "kind: library\nid: action-rules\n")
        assertTrue(empty.any { "lib/action-rules.yaml: 規則ライブラリには rules（規則の配列）が必要です" in it }, empty.toString())
        val duplicated = errorsOf(mapOf(".yde/transforms/lib/copy.yaml" to library))
        assertTrue(duplicated.any { "生成の定義ID「action-rules」が重複しています（lib/action-rules.yaml, lib/copy.yaml）" in it }, duplicated.toString())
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
        // 取り込む定義からの当て方のエラーには、規則がどのライブラリのものかを添える
        val wrongArguments = errorsOf(generatorText = generator.replace("direct: { ${d}apply: titled, ${d}with: { prefix: 直接 } }", "direct: { ${d}apply: titled }"))
        assertTrue(
            wrongArguments.any { it.startsWith("specs.yaml: 規則「titled」へ渡す値") && "規則「titled」は規則ライブラリ「action-rules」（lib/action-rules.yaml）の規則です" in it },
            wrongArguments.toString(),
        )
        // 当てている最中のエラー（同じ場所へ当て直す）にも、ライブラリを添える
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

    /** メタスキーマ（builtin-transform）を入れて、transforms ゾーンの文書を検証した結果（文書 → 重さと文面）。 */
    private fun validated(store: InMemoryDocumentStore): Map<String, List<Pair<Severity, String>>> {
        val layout = WorkspaceReader.load(store).layout
        val loaded = WorkspaceReader.load(store, builtins = BuiltinSchemaResources.kernelSchemas(layout))
        assertEquals(emptyList(), loaded.schemaErrors)
        assertEquals("builtin-transform", loaded.snapshot.documents.getValue(DocumentId(".yde/transforms/lib/action-rules.yaml")).schemaId)
        return WorkspaceCheckRunner.validateAll(loaded).filterKeys { it.value.startsWith(".yde/transforms/") }
            .mapKeys { it.key.value }.mapValues { (_, v) -> v.issues.map { it.severity to it.message } }.filterValues { it.isNotEmpty() }
    }

    @Test
    fun `規則ライブラリと uses を書いた定義は 文書の検証でエラーにも警告にもならない`() {
        assertEquals(emptyMap(), validated(store()))
        assertEquals(emptyMap(), validated(store(generatorText = generator.replace("id: specs", "id: specs\nkind: transform"))))
    }

    @Test
    fun `文書の検証は 種類ごとの必須と書けないキーを指摘する`() {
        val issues = validated(store(
            mapOf(".yde/transforms/no-output.yaml" to "id: no-output\nrules:\n  - { id: a, build: x }\n"),
            libraryText = "kind: library\nid: action-rules\noutput: design/x.yaml\nuses: [other]\n",
        ))
        val definition = issues.getValue(".yde/transforms/no-output.yaml")
        assertTrue(definition.all { it.first == Severity.ERROR })
        assertTrue(definition.any { "output（作る文書の場所）が必要です" in it.second } && definition.any { "build（文書の中身）が必要です" in it.second }, definition.toString())
        val lib = issues.getValue(".yde/transforms/lib/action-rules.yaml")
        assertTrue(lib.all { it.first == Severity.ERROR })
        for (text in listOf("rules（規則の配列）が必要です", "書けるのは kind・id・name・description・rules だけです", "ほかの規則ライブラリを取り込めません")) {
            assertTrue(lib.any { text in it.second }, "$text: $lib")
        }
    }
}
