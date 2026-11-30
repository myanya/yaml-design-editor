package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.validate.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 生成の `$fail`（文面を指定してエラーで止める）と `checks`（build の前に 1 回だけ評価する検査）。
 * `$fail` に文面が届くと、生成の定義のエラー `定義ID: 文面` になり、その定義と依存する定義は文書を作らず、計画は何も書き込まない。
 */
class GenerationFailTest {
    private val d = "$"

    // 業務モデル: エンティティ型 task と、操作 note-task・close-task
    private val task = """
        id: task
        match: "tasks/*.yaml"
        entity: { type: task, defines: true }
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: memo, type: string }
        actions:
          - id: note-task
            label: メモを書く
            target: { entity: task }
            do: [{ set: { path: memo, value: x, of: self } }]
          - id: close-task
            label: 閉じる
            target: { entity: task }
            do: [{ set: { path: memo, value: done, of: self } }]
    """.trimIndent()

    private fun store(vararg transforms: Pair<String, String>, extra: Map<String, String> = emptyMap()) = InMemoryDocumentStore(
        mapOf(".yde/workspace.yaml" to "ledger: [tasks, design]\n", ".yde/schemas/task.yaml" to task) +
            transforms.associate { (name, text) -> ".yde/transforms/$name" to text.trimIndent() + "\n" } + extra,
    )

    private fun plan(vararg transforms: Pair<String, String>, extra: Map<String, String> = emptyMap(), only: Set<String> = emptySet()) =
        Generators.plan(WorkspaceSession(store(*transforms, extra = extra)), only)

    /** 作る文書（場所 → 見出しを除いた中身）。 */
    private fun outputs(plan: GenerationPlan): Map<String, String> = plan.outputs.associate { it.document.value to it.text.substringAfter('\n') }

    private val next = "id: next\ndependsOn: [final]\noutput: design/next.yaml\nbuild: { value: 1 }"
    private val other = "id: other\noutput: design/other.yaml\nbuild: { value: 2 }"

    /** 型（TYP-）を対象にした操作があれば止める検査。stopped に書いた ID の操作を、受け付けない入力として扱う。 */
    private fun rejecting(stopped: String) = """
        ${d}fail:
          ${d}each: actions
          ${d}of: model
          ${d}build:
            ${d}when: [{ path: id, oneOf: [$stopped] }]
            ${d}then: { ${d}format: '操作 {id}（{label}）は受け付けません' }
    """.trimIndent()

    @Test
    fun `build の fail に文面が届くと 定義のエラーになり 依存する定義も止まって 何も書き込まない`() {
        val final = "id: final\noutput: design/final.yaml\nbuild:\n  title: 見出し\n  check:\n" + rejecting("note-task").prependIndent("    ")
        val session = WorkspaceSession(store("final.yaml" to final, "next.yaml" to next, "other.yaml" to other))
        val plan = Generators.plan(session)
        assertEquals(
            listOf("final: 操作 note-task（メモを書く）は受け付けません", "next: 依存先の生成が成功していません（final）"),
            plan.errors, "文面に余計な前置き・後置きを付けない",
        )
        assertEquals(mapOf("design/other.yaml" to "value: 2\n"), outputs(plan), "止めた定義と、依存する定義は文書を作らない")
        assertTrue(plan.transaction.operations.isEmpty(), "計画にエラーがあれば、成功した定義の分も書き込まない")
        assertFalse(plan.upToDate)
        session.apply(plan.transaction)
        assertEquals(null, session.snapshot.documents[DocumentId("design/other.yaml")], "適用しても、文書は作られない")
        // 止めた定義だけを対象にしても同じ
        assertEquals(listOf("final: 操作 note-task（メモを書く）は受け付けません"), Generators.plan(session, setOf("final")).errors)
    }

    @Test
    fun `違反が無ければ止まらず fail のキーは出力に出ない`() {
        val final = "id: final\noutput: design/final.yaml\nbuild:\n  title: 見出し\n  check:\n" + rejecting("no-such-action").prependIndent("    ")
        val plan = plan("final.yaml" to final, "next.yaml" to next)
        assertEquals(emptyList(), plan.errors)
        assertEquals(mapOf("design/final.yaml" to "title: 見出し\n", "design/next.yaml" to "value: 1\n"), outputs(plan))
        // 条件が成り立たないときは、文面のひな型（埋まらないプレースホルダ）を評価しない
        val guarded = """
            id: final
            output: design/final.yaml
            build:
              title: 見出し
              check: { ${d}when: [{ of: model, path: missing, exists: true }], ${d}then: { ${d}fail: { ${d}format: '{missing} は受け付けません' } } }
        """
        assertEquals(emptyList(), plan("final.yaml" to guarded).errors)
    }

    @Test
    fun `配列の文面は 1 件ずつ errors に出る`() {
        val final = "id: final\noutput: design/final.yaml\nbuild:\n  check:\n" + rejecting("note-task, close-task").prependIndent("    ")
        assertEquals(
            listOf("final: 操作 note-task（メモを書く）は受け付けません", "final: 操作 close-task（閉じる）は受け付けません"),
            plan("final.yaml" to final).errors,
        )
    }

    @Test
    fun `文面を作れないときは 黙って通さず 定義のエラーになる`() {
        val final = """
            id: final
            output: design/final.yaml
            build:
              check: { ${d}fail: { ${d}each: actions, ${d}of: model, ${d}build: { ${d}format: '操作 {id}（{reason}）は受け付けません' } } }
        """
        val plan = plan("final.yaml" to final, "next.yaml" to next)
        assertEquals(
            listOf(
                "final: 変換「final」: ${d}fail の文面を作れません（埋まらないプレースホルダ: reason。ひな型: 操作 {id}（{reason}）は受け付けません）。" +
                    "埋まらないときに別の文面にするなら、${d}first に並べます",
                "next: 依存先の生成が成功していません（final）",
            ),
            plan.errors,
        )
        assertTrue(plan.outputs.isEmpty())
    }

    @Test
    fun `input の中でも止まり 文面は定義 ID だけを付けて出す`() {
        val final = """
            id: final
            output: design/final.yaml
            input:
              actions: { ${d}copy: actions }
              check: { ${d}fail: { ${d}format: '入力の操作 {actions[0].id} は受け付けません' } }
            build: { count: { ${d}copy: 'actions[0].id' } }
        """
        val plan = plan("final.yaml" to final, "next.yaml" to next)
        assertEquals(listOf("final: 入力の操作 note-task は受け付けません", "next: 依存先の生成が成功していません（final）"), plan.errors)
        // 止まらなければ、input の結果は今までどおり（fail のキーは無い）
        val passing = final.replace("${d}fail: {", "${d}when: [{ path: missing, exists: true }], ${d}fail: {")
        val passed = plan("final.yaml" to passing)
        assertEquals(emptyList(), passed.errors)
        assertEquals(mapOf("design/final.yaml" to "count: note-task\n"), outputs(passed))
    }

    @Test
    fun `規則ライブラリの規則の中でも止まり 文面に規則ライブラリの注記を付けない`() {
        val library = """
            kind: library
            id: gate
            rules:
              - id: reject
                with: [stopped]
                build:
                  ${d}fail:
                    ${d}each: actions
                    ${d}build:
                      ${d}when: [{ path: id, equals: { ${d}copy: ., ${d}of: stopped } }]
                      ${d}then: { ${d}format: '規則「reject」は、操作 {id} を受け付けません' }
        """
        val final = """
            id: final
            uses: [gate]
            output: design/final.yaml
            build: { title: 見出し, check: { ${d}apply: reject, ${d}with: { stopped: close-task } } }
        """
        assertEquals(listOf("final: 規則「reject」は、操作 close-task を受け付けません"), plan("final.yaml" to final, "lib/gate.yaml" to library).errors)
        val passed = plan("final.yaml" to final.replace("close-task", "none"), "lib/gate.yaml" to library)
        assertEquals(emptyList(), passed.errors)
        assertEquals(mapOf("design/final.yaml" to "title: 見出し\n"), outputs(passed))
    }

    @Test
    fun `each の要素ごとの build では 止まった要素の文面がすべて出る`() {
        val final = """
            id: final
            each: actions
            output: "design/actions/{id}.yaml"
            build:
              id: { ${d}copy: id }
              check: { ${d}when: [{ path: id, endsWith: -task }], ${d}fail: { ${d}format: '操作 {id} の設計書は作れません' } }
        """
        val plan = plan("final.yaml" to final)
        assertEquals(listOf("final: 操作 note-task の設計書は作れません", "final: 操作 close-task の設計書は作れません"), plan.errors)
        assertTrue(plan.transaction.operations.isEmpty())
    }

    // ---- checks ----

    private fun checked(checks: String, head: String = "", build: String = "build: { id: { ${d}copy: id } }") =
        "id: final\n$head" + "each: actions\noutput: \"design/actions/{id}.yaml\"\nchecks:\n" + checks.trimIndent().prependIndent("  ") + "\n$build"

    private val both = mapOf("design/actions/note-task.yaml" to "id: note-task\n", "design/actions/close-task.yaml" to "id: close-task\n")

    @Test
    fun `checks は build の前に 1 回だけ評価し 失敗すると文書を作らない`() {
        // each の要素は 2 つだが、検査は 1 回（文面は 1 件）
        val failing = checked("- { ${d}fail: { ${d}format: '操作が {actions[0].id} から始まるので、受け付けません' } }")
        val plan = plan("final.yaml" to failing, "next.yaml" to next, "other.yaml" to other)
        assertEquals(listOf("final: 操作が note-task から始まるので、受け付けません", "next: 依存先の生成が成功していません（final）"), plan.errors)
        assertEquals(mapOf("design/other.yaml" to "value: 2\n"), outputs(plan))
        assertTrue(plan.transaction.operations.isEmpty())
        // いまの場所と $of: model は、業務モデル全体
        val model = checked("- " + rejecting("close-task").replace("\n", "\n  "))
        assertEquals(listOf("final: 操作 close-task（閉じる）は受け付けません"), plan("final.yaml" to model).errors)
    }

    @Test
    fun `checks の値は使わず 通れば checks を書かない定義と同じ文書を作る`() {
        val validate = """
            ${d}validate:
              schemas: [{ id: record, match: '*.yaml', root: { type: object, fields: [{ key: id, type: id, required: true }] } }]
              documents: { a.yaml: DOCUMENT }
        """.trimIndent()
        val compose = "${d}compose: { derived: [], additions: [], changes: CHANGES }"
        val passing = checked(
            "- " + rejecting("no-such-action").replace("\n", "\n  ") + "\n" +
                "- " + validate.replace("DOCUMENT", "{ id: A }").replace("\n", "\n  ") + "\n" +
                "- " + compose.replace("CHANGES", "[]") + "\n" +
                "- { kept: { ${d}copy: actions } }\n" +
                "- { ${d}apply: label }",
            build = "build: { id: { ${d}copy: id } }\nrules:\n  - { id: label, build: { ${d}copy: 'actions[0].label' } }",
        )
        val plan = plan("final.yaml" to passing)
        assertEquals(emptyList(), plan.errors)
        assertEquals(both, outputs(plan))
        assertEquals(both, outputs(plan("final.yaml" to "id: final\neach: actions\noutput: \"design/actions/{id}.yaml\"\nbuild: { id: { ${d}copy: id } }")))
        assertEquals(both, outputs(plan("final.yaml" to checked("[]"))), "空の checks は何もしない")
        // $validate・$compose の失敗は、その定義のエラー（評価の場所 checks を付ける）
        val invalid = plan("final.yaml" to checked("- " + validate.replace("DOCUMENT", "{}").replace("\n", "\n  ")))
        assertEquals(1, invalid.errors.size, invalid.errors.toString())
        assertTrue(invalid.errors.single().startsWith("final.checks: ${d}validate: 検査に失敗しました"), invalid.errors.toString())
        assertTrue(invalid.outputs.isEmpty())
        val conflict = plan("final.yaml" to checked("- " + compose.replace("CHANGES", "[{ target: none, set: { a: 1 }, priority: rule, source: { id: c } }]")))
        assertEquals(1, conflict.errors.size, conflict.errors.toString())
        assertTrue(conflict.errors.single().startsWith("final.checks: 変換「final-checks」の ${d}compose"), conflict.errors.toString())
    }

    @Test
    fun `checks は上から順に評価し 最初に失敗した検査で止まる`() {
        val plan = plan("final.yaml" to checked("- { ${d}fail: 一つ目の検査 }\n- { ${d}fail: 二つ目の検査 }"))
        assertEquals(listOf("final: 一つ目の検査"), plan.errors)
        val second = plan("final.yaml" to checked("- { ${d}when: [{ path: missing, exists: true }], ${d}fail: 一つ目の検査 }\n- { ${d}fail: 二つ目の検査 }"))
        assertEquals(listOf("final: 二つ目の検査"), second.errors)
    }

    @Test
    fun `checks は input の結果を読む`() {
        val head = "input: { gate: closed, actions: { ${d}copy: actions } }\n"
        val plan = plan("final.yaml" to checked("- { ${d}when: [{ path: gate, equals: closed }], ${d}fail: { ${d}format: '入力の gate が {gate} です' } }", head))
        assertEquals(listOf("final: 入力の gate が closed です"), plan.errors)
        val open = plan("final.yaml" to checked("- { ${d}when: [{ path: gate, equals: open }], ${d}fail: 止める }", head))
        assertEquals(emptyList(), open.errors)
        assertEquals(both, outputs(open))
    }

    @Test
    fun `checks の形の誤りは 読み込みエラーになり 文書の検証にも場所つきで出る`() {
        fun errors(definition: String) = plan("final.yaml" to definition).errors
        assertEquals(listOf("final.yaml.checks は、検査のひな型の配列で書きます"), errors(checked("").replace("checks:\n", "checks: { ${d}fail: 止める }\n")))
        assertEquals(
            listOf("final.yaml.checks[0].${d}fail: ${d}fail は、文面（空でない文字）か、文面の配列で書きます（文面が空です）"),
            errors(checked("- { ${d}fail: '' }")),
        )
        assertEquals(listOf("final.yaml.checks[1]: 指示（${d}fail）と、出力のキー（id）は一緒に書けません"), errors(checked("- { ok: 1 }\n- { ${d}fail: 止める, id: x }")))
        // checks は要素ごとではないので、$of: element は読めない（そこから呼ぶ規則の中も）
        val element = "final.yaml.checks: checks（と、そこから呼ぶ規則）では ${d}of: element を読めません" +
            "（each の要素ごとではなく、1 回だけ評価します。業務モデル全体は ${d}of: model で読みます）"
        assertEquals(listOf(element), errors(checked("- { ${d}fail: { ${d}format: '{id}', ${d}of: element } }")))
        val rules = "\nrules:\n  - { id: outer, build: { ${d}apply: inner } }\n  - { id: inner, build: { ${d}copy: id, ${d}of: element } }"
        assertEquals(listOf(element), errors(checked("- { ${d}apply: outer }") + rules))
        // build だけが呼ぶ規則が element を読むのは、今までどおり
        val buildOnly = checked("- { ${d}when: [{ path: missing, exists: true }], ${d}fail: 止める }", build = "build: { id: { ${d}apply: outer } }") + rules
        val plan = plan("final.yaml" to buildOnly)
        assertEquals(emptyList(), plan.errors)
        assertEquals(both, outputs(plan))
        // 文書の検証: 読み込みエラーを、checks の中の場所に出す。正しい checks は指摘されない（メタスキーマに項目がある）
        assertEquals(
            listOf(Triple(Severity.ERROR, "checks[0].${d}fail", "生成の定義を読み込めません: final.yaml.checks[0].${d}fail: ${d}fail は、文面（空でない文字）か、文面の配列で書きます（文面が空です）")),
            issues(store("final.yaml" to checked("- { ${d}fail: '' }")))["final.yaml"],
        )
        assertEquals(emptyMap(), issues(store("final.yaml" to checked("- { ${d}fail: { ${d}copy: violations } }"))))
    }

    /** メタスキーマを入れて検証した、transforms ゾーンの文書の指摘（文書 → 重さ・場所・文面）。 */
    private fun issues(store: InMemoryDocumentStore): Map<String, List<Triple<Severity, String, String>>> {
        val layout = WorkspaceReader.load(store).layout
        val loaded = WorkspaceReader.load(store, builtins = BuiltinSchemaResources.kernelSchemas(layout))
        return WorkspaceCheckRunner.validateAll(loaded).filterKeys { it.value.startsWith(".yde/transforms/") }
            .mapKeys { it.key.value.removePrefix(".yde/transforms/") }
            .mapValues { (_, v) -> v.issues.map { Triple(it.severity, it.path.pretty(), it.message) } }
            .filterValues { it.isNotEmpty() }
    }

    @Test
    fun `系譜は checks の読み取りも数え checks を書かない定義の系譜は変わらない`() {
        val build = "build: { id: { ${d}copy: id }, name: { ${d}copy: label } }"
        val plain = "id: final\neach: actions\noutput: \"design/actions/{id}.yaml\"\n$build"
        fun lineage(definition: String) = Generators.lineage(WorkspaceSession(store("final.yaml" to definition))).single()
        val before = lineage(plain)
        assertEquals(listOf("actions[*].id", "actions[*].label"), before["reads"])
        val withChecks = lineage(checked("- " + rejecting("x").replace("\n", "\n  ") +
            "\n- { ${d}when: [{ path: entities, empty: true }], ${d}fail: エンティティがありません }", build = build))
        assertEquals(listOf("actions", "actions[*].id", "actions[*].label", "entities"), withChecks["reads"])
        assertEquals(listOf("actions", "entities"), withChecks["concepts"])
        // build の中の $fail は、ほかの語と同じに読み取りを数える（$fail を書かない定義は変わらない）
        assertEquals(before, lineage(plain))
        val inBuild = lineage(plain.replace("name: {", "check: { ${d}when: [{ path: target.entity, exists: false }], ${d}fail: { ${d}format: '{id}: 対象がありません' } }, name: {"))
        assertEquals(listOf("actions[*].id", "actions[*].target.entity", "actions[*].label"), inBuild["reads"])
    }

    @Test
    fun `段の規則の fail は 文書の ID を付けたエラーになり その段を読む生成が止まる`() {
        val rule = """
            id: gate
            stage: basic
            kind: rule
            changes:
              - each: actions
                where: [{ path: id, equals: close-task }]
                set: { checked: { ${d}fail: { ${d}format: '操作 {id} は、基本設計では受け付けません' } } }
        """.trimIndent() + "\n"
        val final = "id: final\nstage: basic\noutput: design/final.yaml\nbuild: { count: { ${d}copy: 'actions[0].id' } }"
        val plan = Generators.plan(
            WorkspaceSession(
                store("final.yaml" to final, extra = mapOf(".yde/workspace.yaml" to "ledger: [tasks, design]\nstages:\n  - { id: basic, name: 基本設計 }\n", ".yde/stages/gate.yaml" to rule)),
            ),
        )
        assertEquals(listOf("gate: 操作 close-task は、基本設計では受け付けません"), plan.errors)
        assertTrue(plan.outputs.isEmpty())
    }
}
