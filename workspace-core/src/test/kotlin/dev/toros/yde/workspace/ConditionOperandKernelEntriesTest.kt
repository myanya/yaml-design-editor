package dev.toros.yde.workspace

import dev.toros.yde.semantic.DiagramBinding
import dev.toros.yde.semantic.DiagramNotations
import dev.toros.yde.semantic.SemanticTransform
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.patch.PatchOp
import java.time.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 条件の比べる値（場所の値 `{$copy: パス, $of: 名前}`）に、文書の値しだいで配列・マップが届いたときの、入口ごとの扱い（UX-399 の後退の確認）。
 * 定義のエラーを報告する仕組みがある入口は、例外を素通しにせず、その仕組みに載せる（どの定義のどの条件かが分かる文面）。
 * - 操作の計画（`ActionPlanner.plan`・`prepareInput`）: 操作の拒否の理由（`ActionFailure`）。使える操作の判定（`availability`）は手を評価しないので変わらない
 * - 生成（`Generators.plan`）: 定義のエラー（`errors`）
 * - 図の記法（`DiagramNotations.resolve`）: 図の指摘（`notices`）
 * レンズの絞り込み・文書ビューの `each.where`・段の規則は semantic-core の ConditionOperandEntriesTest、Lifecycle の記録の値は LifecycleActionsTest。
 */
class ConditionOperandKernelEntriesTest {
    private val d = "$"
    private val now = LocalDateTime.of(2026, 12, 3, 9, 0)

    private val memo = """
        id: memo
        match: "memos/*.yaml"
        entity: { type: memo, idPattern: "M-*", defines: true }
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: status, type: string }
            - { key: allowed, type: string }
            - { key: note, type: string }
        actions:
          - id: mark
            label: 印を付ける
            target: { entity: memo }
            do:
              - when: [ { of: self, path: status, equals: { ${d}copy: allowed, ${d}of: self } } ]
                set: { path: note, value: 済 }
          - id: mark-value
            label: 値で印を付ける
            target: { entity: memo }
            do:
              - set:
                  path: note
                  value: { ${d}when: [ { of: self, path: status, equals: { ${d}copy: allowed, ${d}of: self } } ], ${d}then: 済 }
          - id: review
            label: 見直す
            target: { entity: memo }
            input:
              initial:
                note: { ${d}when: [ { of: self, path: status, equals: { ${d}copy: allowed, ${d}of: self } } ], ${d}then: 済 }
            params:
              - { key: note, label: メモ, type: string }
            do:
              - when: [ { path: note, exists: true } ]
                set: { path: note, value: ${d}note }
    """.trimIndent() + "\n"

    // M-2 は allowed に配列を書いた文書（スキーマは文字。文書の値しだいで、比べる値が配列になる）
    private fun session() = WorkspaceSession(InMemoryDocumentStore(mapOf(
        "_schemas/memo.yaml" to memo,
        "memos/M-1.yaml" to "id: M-1\nstatus: open\nallowed: open\n",
        "memos/M-2.yaml" to "id: M-2\nstatus: open\nallowed: [open, closed]\n",
    )))

    private fun plan(s: WorkspaceSession, name: String, target: String) = ActionPlanner.plan(s, ActionRequest(name, target), now)

    private val operand = "の比べる値 {${d}copy: allowed, ${d}of: self} が配列です"

    @Test
    fun `手の when の比べる値に配列が届くと 手を飛ばさず 場所を付けた理由で計画を拒否する`() {
        val s = session()
        assertEquals(emptyList(), s.schemaErrors)
        // スカラーなら、今までどおり
        assertEquals("note", (plan(s, "mark", "M-1").changeSet.changes.single().ops.single() as PatchOp.Set).path.pretty())
        // 配列が届いたら、操作の拒否の理由（ActionFailure）。どの手の when かが分かる
        val failure = assertFailsWith<ActionFailure> { plan(s, "mark", "M-2") }
        assertTrue(".do[0].when: " in failure.message!! && operand in failure.message!!, failure.message)
        // 手の値の中の ${d}when は、前から、手の場所を付けた拒否の理由になる
        val inValue = assertFailsWith<ActionFailure> { plan(s, "mark-value", "M-2") }
        assertTrue(".do[0]: " in inValue.message!! && operand in inValue.message!!, inValue.message)
    }

    @Test
    fun `使える操作の判定は手を評価しないので 比べる値に配列が届く文書でも変わらない`() {
        val s = session()
        for (name in listOf("mark", "mark-value", "review")) {
            assertEquals(ActionAvailability(true), ActionPlanner.availability(s, ActionRequest(name, "M-2")), name)
        }
        assertEquals(listOf("mark", "mark-value", "review"), ActionPlanner.forEntity(s, "M-2").map { it.name })
    }

    @Test
    fun `入力の初期値のひな型の比べる値に配列が届くと 場所を付けた理由で拒否する`() {
        val s = session()
        assertEquals("済", ActionPlanner.prepareInput(s, ActionRequest("review", "M-1"), now).values["note"])
        val failure = assertFailsWith<ActionFailure> { ActionPlanner.prepareInput(s, ActionRequest("review", "M-2"), now) }
        assertTrue(".input.initial.note: " in failure.message!! && operand in failure.message!!, failure.message)
    }

    @Test
    fun `生成は 比べる値に配列が届く定義を 定義のエラーとして報告し ほかの定義は作る`() {
        val task = """
            id: task
            match: "tasks/*.yaml"
            entity: { type: task, defines: true }
            root:
              type: object
              fields:
                - { key: id, type: id, required: true }
            actions:
              - id: note-task
                label: メモを書く
                target: { entity: task }
                do: [{ set: { path: memo, value: x, of: self } }]
        """.trimIndent()
        // 業務モデルの actions は配列。値 1 つと比べる条件の比べる値にすると、定義のエラー
        val broken = """
            id: broken
            output: design/broken.yaml
            build:
              hit:
                ${d}each: actions
                ${d}of: model
                ${d}build: { ${d}when: [{ path: id, equals: { ${d}copy: actions, ${d}of: model } }], ${d}then: { ${d}copy: id } }
        """.trimIndent()
        val other = "id: other\noutput: design/other.yaml\nbuild: { value: 2 }"
        val plan = Generators.plan(WorkspaceSession(InMemoryDocumentStore(mapOf(
            ".yde/workspace.yaml" to "ledger: [tasks, design]\n", ".yde/schemas/task.yaml" to task,
            ".yde/transforms/broken.yaml" to broken + "\n", ".yde/transforms/other.yaml" to other + "\n",
        ))))
        assertEquals(
            listOf(
                "broken: 変換「broken」: 条件 {path: id, equals: …} の比べる値 {${d}copy: actions, ${d}of: model} が配列です。" +
                    "equals が比べるのは、値 1 つです（配列の要素のどれかと比べるときは oneOf と書きます）。" +
                    "配列・マップになる値と比べるときは、この条件の前に、値の種類の条件（is）を並べます",
            ),
            plan.errors,
        )
        assertEquals(listOf("design/other.yaml"), plan.outputs.map { it.document.value })
        assertTrue(plan.transaction.operations.isEmpty(), "計画にエラーがあれば、何も書き込まない")
    }

    @Test
    fun `図の記法は 比べる値に配列が届くと 図の指摘にする`() {
        val definition = DocumentId(".yde/views/kind.yaml")
        val def = DiagramDefinitions.parse(
            YamlIO.parseToRaw(
                "id: kind\ntarget: node\nbuild: { kind: text, text: { ${d}when: [{ path: kind, equals: { ${d}copy: kinds } }], ${d}then: 同じ } }",
            ) as Map<*, *>,
            definition,
        )
        val binding = DiagramBinding("kind", TransformDef.ofTemplate("input", mapOf("${d}copy" to "."), "input"))
        fun render(input: String) = DiagramNotations.resolve(
            listOf(def), listOf(binding), SemanticTransform.TemplatePlace(YamlIO.parse(input), DocumentId("tables.yaml"), emptyList()), definition, "node",
        )!!
        assertTrue(render("kind: a\nkinds: a").notices.isEmpty())
        val failed = render("kind: a\nkinds: [a, b]")
        assertNull(failed.node)
        val notice = failed.notices.single()
        assertTrue(notice.message.startsWith("記法「kind」を解決できません: ") && "の比べる値 {${d}copy: kinds} が配列です" in notice.message, notice.message)
    }
}
