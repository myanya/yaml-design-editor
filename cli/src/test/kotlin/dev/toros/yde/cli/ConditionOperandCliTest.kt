package dev.toros.yde.cli

import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFails
import kotlin.test.assertTrue

/**
 * 条件の比べる値（`{$copy: パス}`）に、文書の値しだいで配列が届いたときの、CLI での出方（UX-399 の後退の確認）。
 * - `view`（文書ビューの `each.where`）: 命令は失敗せず、評価できた要素のグループと、セクションの理由（reason）を出す
 * - `action`（手の `when`）: 計画できない理由に、手の場所と条件が出る
 */
class ConditionOperandCliTest {
    private val d = "$"
    private val root = Files.createTempDirectory("condition-operand-cli")
    @AfterTest fun cleanup() { root.toFile().deleteRecursively() }

    private fun write(path: String, text: String) {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, text.trimIndent() + "\n")
    }

    private fun workspace() {
        write(".yde/workspace.yaml", "ledger: [items]")
        write(
            ".yde/schemas/item.yaml",
            """
            id: item
            match: "items/*.yaml"
            entity: { type: item, idPattern: "ITM-*", defines: true }
            root:
              type: object
              fields:
                - { key: id, type: id, required: true }
                - { key: kind, type: string }
                - { key: kinds, type: string }
                - { key: note, type: string }
                - key: parts
                  type: array
                  item:
                    type: object
                    fields:
                      - { key: id, type: id, pattern: "^PRT-[0-9]+${d}" }
                      - { key: label, type: string, role: title }
                      - { key: kind, type: string }
                      - { key: kinds, type: string }
            actions:
              - id: mark
                label: 印を付ける
                target: { entity: item }
                do:
                  - when: [ { of: self, path: kind, equals: { ${d}copy: kinds, ${d}of: self } } ]
                    set: { path: note, value: 済 }
            """,
        )
        // PRT-2 と、品目そのものの kinds に配列を書いた（スキーマは文字。文書の値しだいで、比べる値が配列になる）
        write(
            "items/ITM-1.yaml",
            """
            id: ITM-1
            kind: wood
            kinds: [wood, steel]
            parts:
              - { id: PRT-1, label: 天板, kind: wood, kinds: wood }
              - { id: PRT-2, label: 脚, kind: wood, kinds: [wood, steel] }
              - { id: PRT-3, label: 引き出し, kind: wood, kinds: steel }
            """,
        )
        write(
            ".yde/views/item-sheet.yaml",
            """
            id: item-sheet
            name: 品目の個票
            kind: document
            schemaId: item
            sections:
              - label: "部品: {label}"
                each: { path: "parts[*]", where: [ { path: kind, equals: { ${d}copy: kinds } } ] }
                sections:
                  - { label: 部品の内容, fields: { include: [label] } }
            """,
        )
    }

    @Test
    fun `view は each の where を評価できない要素があっても失敗せず セクションの理由に出す`() {
        workspace()
        // 長い文面は YAML の出力で折り返されるので、空白をそろえてから比べる
        val out = runCli(arrayOf("view", root.toString(), "item-sheet", "items/ITM-1.yaml")).replace(Regex("\\s+"), " ")
        assertTrue("label: '部品: 天板'" in out, out)
        assertTrue("部品: 脚" !in out && "部品: 引き出し" !in out, out)
        assertTrue("each（parts[*]）の where を評価できない要素があります（parts[1]）" in out, out)
        assertTrue("の比べる値 {${d}copy: kinds} が配列です" in out, out)
    }

    @Test
    fun `action は 手の when の比べる値に配列が届くと 手の場所を付けた理由で止まる`() {
        workspace()
        val failure = assertFails { runCli(arrayOf("action", root.toString(), "mark", "--on", "ITM-1")) }
        val message = failure.message.orEmpty()
        assertTrue(".do[0].when: " in message, message)
        assertTrue("の比べる値 {${d}copy: kinds, ${d}of: self} が配列です" in message, message)
    }
}
