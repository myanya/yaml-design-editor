package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.validate.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 生成（業務モデルから文書へ）: 生成の定義（.yde/transforms）を業務モデルの項に当てて文書を作り、作り直すたびに
 * 変わったものだけを書き、業務モデルから消えた要素の生成物は消す。書き込みはセッションの 1 トランザクション。
 */
class GenerationTest {
    private val recordSchema = "id: record\nmatch: 'design/*.yaml'\nroot: {type: object, fields: [{key: id, type: id}, {key: value, type: string}]}\n"
    private val recordView = "id: records\nrows: {idPattern: SPEC-*, schemaIds: [record]}\ncolumns: [{label: value, path: value}]\n"

    @Test
    fun `依存していない先行出力と前回の生成物は入力に混ざらない`() {
        for (fileName in listOf("a-producer", "z-producer")) {
            val inputs = mapOf(
                ".yde/schemas/design.yaml" to recordSchema,
                ".yde/views/records.yaml" to recordView,
                ".yde/transforms/$fileName.yaml" to "id: producer\noutput: design/new.yaml\nbuild: {id: SPEC-new, value: new}\n",
                ".yde/transforms/consumer.yaml" to "id: consumer\noutput: design/result.yaml\nbuild: {rows: {${'$'}view: records}}\n",
                "design/old.yaml" to "${Generators.marker("producer")}\nid: SPEC-old\nvalue: old\n",
                "design/result.yaml" to "${Generators.marker("consumer")}\nid: SPEC-self\nvalue: previous\n",
                "design/removed-generator.yaml" to "${Generators.marker("removed")}\nid: SPEC-removed\nvalue: previous\n",
                "design/manual.yaml" to "id: SPEC-manual\nvalue: manual\n",
            )
            val session = WorkspaceSession(store(inputs))
            for (only in listOf(emptySet(), setOf("consumer"))) {
                assertTrue(session.derived.semantic.ids["SPEC-new"].orEmpty().none { it.document.value.startsWith("design/") }, "生成計画前: $fileName / $only")
                val plan = Generators.plan(session, only)
                assertEquals(emptyList(), plan.errors)
                val result = plan.outputs.single { it.generator == "consumer" }.text
                assertTrue("SPEC-manual" in result, result)
                for (hidden in listOf("SPEC-new", "SPEC-old", "SPEC-self", "SPEC-removed")) assertTrue(hidden !in result, "$fileName / $only / $hidden\n$result")
            }
        }
    }

    @Test
    fun `適用後にまだ保存していない生成物も 依存先でなければ入力にしない`() {
        val session = WorkspaceSession(store(mapOf(
            ".yde/schemas/design.yaml" to recordSchema,
            ".yde/views/records.yaml" to recordView,
            ".yde/transforms/specs.yaml" to "id: specs\noutput: design/source.yaml\nbuild: {id: SPEC-source, value: fresh}\n",
            ".yde/transforms/final.yaml" to "id: final\noutput: design/final.yaml\nbuild: {rows: {${'$'}view: records}}\n",
        )))
        val first = Generators.plan(session, setOf("specs"))
        assertEquals(emptyList(), first.errors)
        assertTrue(session.apply(first.transaction).ok)
        assertEquals(null, session.storedText(DocumentId("design/source.yaml")))
        val second = Generators.plan(session, setOf("final"))
        assertEquals(emptyList(), second.errors)
        assertTrue("SPEC-source" !in second.outputs.single().text, second.outputs.single().text)
    }

    @Test
    fun `推移的な依存先は今回の結果だけを読み 消えた要素を前回の結果で補わない`() {
        val session = WorkspaceSession(store(mapOf(
            ".yde/schemas/design.yaml" to recordSchema,
            ".yde/views/records.yaml" to recordView,
            ".yde/transforms/specs.yaml" to "id: specs\noutput: design/source.yaml\nbuild: {id: SPEC-source, value: fresh}\n",
            ".yde/transforms/middle.yaml" to "id: middle\ndependsOn: [specs]\noutput: design/middle.yaml\nbuild: {value: middle}\n",
            ".yde/transforms/final.yaml" to "id: final\ndependsOn: [middle]\noutput: design/final.yaml\nbuild: {rows: {${'$'}view: records}}\n",
            "design/deleted.yaml" to "${Generators.marker("specs")}\nid: SPEC-deleted\nvalue: stale\n",
        )))
        val plan = Generators.plan(session, setOf("final"))
        assertEquals(emptyList(), plan.errors)
        val output = plan.outputs.single { it.generator == "final" }.text
        assertTrue("fresh" in output, output)
        assertTrue("SPEC-deleted" !in output, output)
    }

    @Test
    fun `依存先の失敗を古い生成物で補わず 計画の誤りがあれば変更を適用できない`() {
        val session = WorkspaceSession(store(mapOf(
            ".yde/schemas/design.yaml" to recordSchema,
            ".yde/views/records.yaml" to recordView,
            ".yde/transforms/specs.yaml" to "id: specs\noutput: design/{missing}.yaml\nbuild: {id: SPEC-source, value: fresh}\n",
            ".yde/transforms/final.yaml" to "id: final\ndependsOn: [specs]\noutput: design/final.yaml\nbuild: {rows: {${'$'}view: records}}\n",
            ".yde/transforms/valid.yaml" to "id: valid\noutput: design/valid.yaml\nbuild: {value: valid}\n",
            "design/source.yaml" to "${Generators.marker("specs")}\nid: SPEC-source\nvalue: old\n",
        )))
        val plan = Generators.plan(session)
        assertTrue(plan.errors.any { "依存先の生成が成功していません" in it }, plan.errors.toString())
        assertTrue(plan.outputs.none { it.generator == "final" })
        assertTrue(plan.transaction.operations.isEmpty(), "別の生成が成功していても、誤りのある計画からは変更しない")
        assertTrue(session.apply(plan.transaction).ok)
        assertEquals(null, session.storedText(DocumentId("design/valid.yaml")))
        val invalid = store(mapOf(".yde/transforms/specs.yaml" to generator + "\ndependsOn: [missing]\n"))
        assertTrue(Generators.plan(WorkspaceSession(invalid)).transaction.operations.isEmpty())
    }

    @Test
    fun `依存先の新しい出力を入力のビューから読み 一度で最新になる`() {
        val store = store(mapOf(
            ".yde/schemas/design.yaml" to "id: spec\nmatch: 'design/*.yaml'\nroot:\n  type: object\n  fields:\n    - {key: id, type: id}\n    - {key: value, type: string}\n",
            ".yde/transforms/specs.yaml" to "id: specs\noutput: design/source.yaml\nbuild: {id: SPEC-1, value: new}\n",
            ".yde/transforms/copy.yaml" to "id: copy\ndependsOn: [specs]\noutput: design/copy.yaml\ninput: {rows: {${'$'}view: records}}\nbuild: {value: {${'$'}copy: 'rows[0].values.value'}}\n",
            ".yde/views/records.yaml" to "id: records\nrows: {idPattern: SPEC-*}\ncolumns: [{label: value, path: value}]\n",
            "design/source.yaml" to "${Generators.marker("specs")}\nid: SPEC-1\nvalue: old\n",
        ))
        val session = WorkspaceSession(store)
        val plan = Generators.plan(session, setOf("copy"))
        assertEquals(emptyList(), plan.errors)
        assertEquals(listOf("specs", "copy"), plan.outputs.map { it.generator })
        assertTrue("value: new" in plan.outputs.last().text, plan.outputs.last().text)
        assertTrue(session.apply(plan.transaction).ok)
        assertTrue(session.save().ok)
        assertTrue(Generators.plan(WorkspaceSession(store), setOf("copy")).upToDate)
        val cycle = store(mapOf(".yde/transforms/specs.yaml" to generator + "\ndependsOn: [specs]\n"))
        assertTrue(Generators.plan(WorkspaceSession(cycle)).errors.any { "循環" in it })
    }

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
            do: [{ set: { path: memo, value: ${'$'}memo, of: self } }]
          - id: clear-task
            label: メモを消す
            target: { entity: task }
            do: [{ delete: { path: memo, of: self } }]
    """.trimIndent()

    private val generator = """
        id: specs
        name: 操作の一覧
        each: actions
        output: "design/{id}.yaml"
        build:
          id: { ${'$'}copy: id }
          name: { ${'$'}copy: label }
          method: { ${'$'}case: { ${'$'}copy: id }, ${'$'}as: camel }
    """.trimIndent()

    private fun store(extra: Map<String, String> = emptyMap()) = InMemoryDocumentStore(
        mapOf(
            ".yde/workspace.yaml" to "ledger: [tasks, design]\n",
            ".yde/schemas/task.yaml" to schema,
            ".yde/transforms/specs.yaml" to generator,
        ) + extra,
    )

    @Test
    fun `作る 変わらない 作り直す 消す`() {
        val store = store()
        val s = WorkspaceSession(store)
        val plan = Generators.plan(s)
        assertEquals(emptyList(), plan.errors)
        assertEquals(listOf("design/note-task.yaml", "design/clear-task.yaml"), plan.created.map { it.value })
        val text = plan.outputs.first().text
        assertTrue(text.startsWith(Generators.marker("specs")), text)
        assertTrue("method: noteTask" in text, text)
        assertTrue(s.apply(plan.transaction).ok)
        assertTrue(s.save().ok)
        // 書いた内容（見出しのコメントつき）から作り直すと、変わらない
        val again = Generators.plan(WorkspaceSession(store))
        assertTrue(again.upToDate, again.toString())
        assertEquals(2, again.unchanged.size)
        // 業務モデルの操作の名前が変わると作り直し、消えた操作の生成物は消す（見出しの無い手書きの文書は消さない）
        store.write(DocumentId(".yde/schemas/task.yaml"), schema.replace("label: メモを書く", "label: メモを記す").replace(Regex("""  - id: clear-task[\s\S]*"""), ""))
        store.write(DocumentId("design/hand.yaml"), "id: hand\n")
        val changed = Generators.plan(WorkspaceSession(store))
        assertEquals(listOf("design/note-task.yaml"), changed.updated.map { it.value })
        assertEquals(listOf("design/clear-task.yaml"), changed.deleted.map { it.value })
        assertTrue(!changed.upToDate)
    }

    /** 操作の一覧（1 文書。SPEC- を定義する）と、操作ごとの文書（USE- を定義し、一覧の SPEC- を参照する）を作るワークスペース。 */
    private fun referencingStore(extra: Map<String, String> = emptyMap()) = store(mapOf(
        ".yde/schemas/list.yaml" to "id: list\nmatch: 'design/list.yaml'\nroot: {type: object, fields: [{key: specs, type: array, item: " +
            "{type: object, fields: [{key: id, type: id}, {key: name, type: string}]}}]}\n",
        ".yde/schemas/usage.yaml" to "id: usage\nmatch: 'design/usages/*.yaml'\nroot: {type: object, fields: [{key: id, type: id}, {key: spec, type: ref}]}\n",
        ".yde/schemas/memo.yaml" to "id: memo\nmatch: 'design/memos/*.yaml'\nroot: {type: object, fields: [{key: id, type: id}, {key: usage, type: ref}]}\n",
        ".yde/transforms/specs.yaml" to "id: specs\nname: 操作の一覧\noutput: design/list.yaml\nbuild:\n  specs:\n    ${'$'}each: actions\n" +
            "    ${'$'}build: { id: { ${'$'}format: 'SPEC-{id}' }, name: { ${'$'}copy: label } }\n",
        ".yde/transforms/usages.yaml" to "id: usages\nname: 操作ごとの文書\neach: actions\noutput: 'design/usages/{id}.yaml'\n" +
            "build: { id: { ${'$'}format: 'USE-{id}' }, spec: { ${'$'}format: 'SPEC-{id}' } }\n",
        "design/memos/kept.yaml" to "id: MEMO-kept\nusage: USE-note-task\n",
    ) + extra)

    private fun errorsOf(session: WorkspaceSession, plan: GenerationPlan): Map<String, List<String>> =
        Generators.validate(session, plan).mapKeys { it.key.value }
            .mapValues { (_, list) -> list.filter { it.severity == Severity.ERROR }.map { it.message } }
            .filterValues { it.isNotEmpty() }

    @Test
    fun `適用後の状態の検証は 削除する文書を対象にせず 残る文書からの参照切れはエラーにする`() {
        val store = referencingStore()
        val first = WorkspaceSession(store)
        val created = Generators.plan(first)
        assertEquals(emptyList(), created.errors)
        assertEquals(emptyMap(), errorsOf(first, created))
        assertTrue(first.apply(created.transaction).ok && first.save().ok)
        // 業務モデルから操作を削除する。一覧から SPEC-clear-task が無くなり、それを参照する usages/clear-task.yaml は計画が削除する
        val withoutClear = schema.replace(Regex("""  - id: clear-task[\s\S]*"""), "")
        store.write(DocumentId(".yde/schemas/task.yaml"), withoutClear)
        val second = WorkspaceSession(store)
        val removing = Generators.plan(second)
        assertEquals(listOf("design/list.yaml"), removing.updated.map { it.value })
        assertEquals(listOf("design/usages/clear-task.yaml"), removing.deleted.map { it.value })
        assertEquals(emptyMap(), errorsOf(second, removing), "削除する文書の中の参照切れで、適用を止めない")
        assertTrue(Generators.validate(second, removing).keys.none { it.value == "design/usages/clear-task.yaml" })
        // 残る文書（手書き）が、削除する文書の ID を参照していれば、その文書の参照切れのエラーになる
        store.write(DocumentId("design/memos/broken.yaml"), "id: MEMO-broken\nusage: USE-clear-task\n")
        val third = WorkspaceSession(store)
        val broken = errorsOf(third, Generators.plan(third))
        assertEquals(setOf("design/memos/broken.yaml"), broken.keys)
        assertTrue(broken.values.single().single().let { "USE-clear-task" in it && "解決できません" in it }, broken.toString())
        // 削除だけの計画（一覧を作り直さない部分生成）でも、同じ検証をする
        val partial = Generators.plan(third, setOf("usages"))
        assertTrue(partial.created.isEmpty() && partial.updated.isEmpty())
        assertEquals(listOf("design/usages/clear-task.yaml"), partial.deleted.map { it.value })
        assertEquals(setOf("design/memos/broken.yaml"), errorsOf(third, partial).keys)
        // 適用して保存すると、削除した文書は無くなり、ワークスペースの検証の結果は、適用前の検証と同じ
        store.delete(DocumentId("design/memos/broken.yaml"))
        val fourth = WorkspaceSession(store)
        val plan = Generators.plan(fourth)
        assertEquals(emptyMap(), errorsOf(fourth, plan))
        assertTrue(fourth.apply(plan.transaction).ok && fourth.save().ok)
        assertEquals(null, store.read(DocumentId("design/usages/clear-task.yaml")))
        assertTrue(Generators.plan(WorkspaceSession(store)).upToDate)
    }

    @Test
    fun `定義のエラーがある計画は 失敗した定義の生成物を削除する文書として検証しない`() {
        val store = referencingStore()
        val first = WorkspaceSession(store)
        assertTrue(first.apply(Generators.plan(first).transaction).ok && first.save().ok)
        // 操作ごとの文書の定義を、検査（checks）で止める。その定義の今までの生成物は、作らなかった文書として deleted に並ぶ（削除はしない）
        store.write(
            DocumentId(".yde/transforms/usages.yaml"),
            "id: usages\nname: 操作ごとの文書\neach: actions\noutput: 'design/usages/{id}.yaml'\nchecks:\n  - { ${'$'}fail: 入力が足りません }\n" +
                "build: { id: { ${'$'}format: 'USE-{id}' }, spec: { ${'$'}format: 'SPEC-{id}' } }\n",
        )
        val second = WorkspaceSession(store)
        val failed = Generators.plan(second)
        assertEquals(listOf("usages: 入力が足りません"), failed.errors)
        assertEquals(listOf("design/usages/clear-task.yaml", "design/usages/note-task.yaml"), failed.deleted.map { it.value })
        assertTrue(failed.transaction.operations.isEmpty(), "エラーのある計画は、何も書かない")
        // 残る文書（memos/kept.yaml）は、deleted に並んだ文書の ID（USE-note-task）を参照しているが、削除しないので参照切れにしない
        assertEquals(emptyMap(), Generators.validate(second, failed), "作成・置き換えが無ければ、指摘は無い（原因の定義のエラーだけが出る）")
        // 成功した定義が置き換える文書は、今までどおり重ねて検証する（失敗した定義の生成物は、残ったものとして参照を解決する）
        store.write(DocumentId(".yde/schemas/task.yaml"), schema.replace("label: メモを書く", "label: メモを記す"))
        val third = WorkspaceSession(store)
        val partly = Generators.plan(third)
        assertEquals(listOf("usages: 入力が足りません"), partly.errors)
        assertEquals(listOf("design/list.yaml"), partly.updated.map { it.value })
        assertEquals(emptyMap(), errorsOf(third, partly))
        assertTrue(Generators.validate(third, partly).keys.none { it.value.startsWith("design/memos/") || it.value.startsWith("design/usages/") })
    }

    @Test
    fun `削除する文書を場所で参照する file 型の値は ファイルがありませんのエラーになる`() {
        val store = referencingStore(mapOf(
            ".yde/schemas/memo.yaml" to "id: memo\nmatch: 'design/memos/*.yaml'\nroot: {type: object, fields: [{key: id, type: id}, {key: usage, type: ref}, {key: sheet, type: file}]}\n",
            "design/memos/kept.yaml" to "id: MEMO-kept\nusage: USE-note-task\nsheet: design/usages/clear-task.yaml\n",
        ))
        val first = WorkspaceSession(store)
        val created = Generators.plan(first)
        // 最初の計画: 参照先のファイルは、まだストアに無いが、この計画が作る。適用後にはあるファイルなので、エラーにしない
        assertTrue(DocumentId("design/usages/clear-task.yaml") in created.created)
        assertEquals(emptyMap(), errorsOf(first, created), "計画が作成する文書は、適用後に存在するファイルとして扱う")
        // 計画が作らない場所への参照は、今までどおり「ファイルがありません」
        store.write(DocumentId("design/memos/missing.yaml"), "id: MEMO-missing\nusage: USE-note-task\nsheet: ./none.yaml\n")
        val withMissing = WorkspaceSession(store)
        val missing = errorsOf(withMissing, Generators.plan(withMissing))
        assertEquals(setOf("design/memos/missing.yaml"), missing.keys, missing.toString())
        assertTrue(missing.values.single().single().let { "ファイルがありません" in it && "./none.yaml" in it }, missing.toString())
        store.delete(DocumentId("design/memos/missing.yaml"))
        assertTrue(first.apply(created.transaction).ok && first.save().ok)
        val saved = WorkspaceSession(store)
        assertEquals(emptyMap(), errorsOf(saved, Generators.plan(saved)))
        // 操作を削除すると、計画が usages/clear-task.yaml を削除する。場所で参照している残る文書は、適用後には無いファイルのエラーになる
        store.write(DocumentId(".yde/schemas/task.yaml"), schema.replace(Regex("""  - id: clear-task[\s\S]*"""), ""))
        val second = WorkspaceSession(store)
        val removing = Generators.plan(second)
        assertEquals(listOf("design/usages/clear-task.yaml"), removing.deleted.map { it.value })
        val errors = errorsOf(second, removing)
        assertEquals(setOf("design/memos/kept.yaml"), errors.keys, errors.toString())
        assertTrue(errors.values.single().single().let { "ファイルがありません" in it && "design/usages/clear-task.yaml" in it }, errors.toString())
    }

    @Test
    fun `削除する文書と作成する文書が同じ ID を定義し直す計画は 残る文書の参照を切らず ID の重複にもしない`() {
        // 操作ごとの文書の場所を、操作の名称で決める。名称を変えると、同じ ID（USE-note-task）の文書を、削除して別の場所に作る
        val store = referencingStore(mapOf(
            ".yde/transforms/usages.yaml" to "id: usages\nname: 操作ごとの文書\neach: actions\noutput: 'design/usages/{label}.yaml'\n" +
                "build: { id: { ${'$'}format: 'USE-{id}' }, spec: { ${'$'}format: 'SPEC-{id}' } }\n",
        ))
        val first = WorkspaceSession(store)
        assertTrue(first.apply(Generators.plan(first).transaction).ok && first.save().ok)
        assertTrue(store.read(DocumentId("design/usages/メモを書く.yaml")) != null)
        store.write(DocumentId(".yde/schemas/task.yaml"), schema.replace("label: メモを書く", "label: メモを記す"))
        val second = WorkspaceSession(store)
        val moving = Generators.plan(second)
        assertEquals(emptyList(), moving.errors)
        assertEquals(listOf("design/usages/メモを記す.yaml"), moving.created.map { it.value })
        assertEquals(listOf("design/usages/メモを書く.yaml"), moving.deleted.map { it.value })
        // 残る文書（memos/kept.yaml）の USE-note-task への参照は、作成する文書が定義するので解決できる。削除する文書と重複にもならない
        assertEquals(emptyMap(), Generators.validate(second, moving).filterValues { it.isNotEmpty() }.mapKeys { it.key.value }.mapValues { e -> e.value.map { it.message } })
        assertTrue(second.apply(moving.transaction).ok && second.save().ok)
        assertEquals(null, store.read(DocumentId("design/usages/メモを書く.yaml")))
        assertTrue(Generators.plan(WorkspaceSession(store)).upToDate)
    }

    @Test
    fun `定義の誤りと 同じ場所に 2 つ作る誤り`() {
        val dup = store(mapOf(".yde/transforms/specs.yaml" to generator.replace("design/{id}.yaml", "design/{kind}.yaml")))
        assertTrue(Generators.plan(WorkspaceSession(dup)).errors.any { "同じ場所「design/action.yaml」に 2 つ" in it })
        val noHole = store(mapOf(".yde/transforms/specs.yaml" to generator.replace("design/{id}.yaml", "design/all.yaml")))
        assertTrue(Generators.plan(WorkspaceSession(noHole)).errors.any { "each を書いたときは" in it })
        val reserved = store(mapOf(".yde/transforms/specs.yaml" to generator.replace("design/{id}.yaml", ".yde/views/{id}.yaml")))
        assertTrue(Generators.plan(WorkspaceSession(reserved)).errors.any { "定義・記録の置き場" in it })
        val unknown = Generators.plan(WorkspaceSession(store()), setOf("nope"))
        assertTrue(unknown.errors.any { "生成の定義「nope」がありません" in it })
    }
}
