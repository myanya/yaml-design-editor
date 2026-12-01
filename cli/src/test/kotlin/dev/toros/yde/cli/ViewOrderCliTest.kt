package dev.toros.yde.cli

import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertTrue

/**
 * ビューの order の配列の形の、CLI `view` での出方。
 * 行は、親の値の順 → 文書の中の順 で出る（親を 1 件 1 ファイルに分けても、ファイルの名前の順にならない）。
 * 読めない鍵（知らない束縛名）は、定義のエラーになる（黙って ID の順にしない）。
 */
class ViewOrderCliTest {
    private val root = Files.createTempDirectory("view-order-cli")
    @AfterTest fun cleanup() { root.toFile().deleteRecursively() }

    private fun write(path: String, text: String) {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, text.trimIndent() + "\n")
    }

    private fun view(order: String) = """
        id: items
        rows:
          match:
            - node: { id: "GRP-*", bind: g }
            - edge: { contains: true }
            - node: { id: "ITM-*", bind: i }
          rowKey: i
        order: $order
        columns:
          - { label: 名前, path: name }
    """

    @Test
    fun `view は 親の値の順から文書の中の順で行を出し 読めない鍵は定義のエラーにする`() {
        write(".yde/workspace.yaml", "ledger: [groups]")
        write(
            ".yde/schemas/group.yaml",
            """
            id: group
            match: "groups/*.yaml"
            root:
              type: object
              fields:
                - { key: id, type: id, required: true }
                - { key: seq, type: int }
                - key: items
                  type: array
                  item: { type: object, fields: [{ key: id, type: id, required: true }, { key: name, type: string }] }
            """,
        )
        // ファイルの名前の順は alpha → beta。seq の順は beta（2）→ alpha（10）
        write("groups/alpha.yaml", "id: GRP-A\nseq: 10\nitems:\n  - { id: ITM-A2, name: p }\n  - { id: ITM-A1, name: q }")
        write("groups/beta.yaml", "id: GRP-B\nseq: 2\nitems:\n  - { id: ITM-B1, name: r }")
        fun rowIds() = Regex("- id: (ITM-\\w+)").findAll(runCli(arrayOf("view", root.toString(), "items"))).map { it.groupValues[1] }.toList()

        write(".yde/views/items.yaml", view("{ schemaId: group }"))
        assertEquals(listOf("ITM-A2", "ITM-A1", "ITM-B1"), rowIds(), "今までの書き方は、ファイルの名前の順 → 文書の中の順")
        write(".yde/views/items.yaml", view("[{ of: g, path: seq }, { schemaId: group }]"))
        assertEquals(listOf("ITM-B1", "ITM-A2", "ITM-A1"), rowIds(), "親の seq の順 → 文書の中の順")
        assertEquals(emptyList(), Regex("severity: ERROR").findAll(runCli(arrayOf("validate", root.toString()))).toList(), "配列の order は、メタスキーマの検証も通る")

        write(".yde/views/items.yaml", view("[{ of: e, path: seq }, { schemaId: group }]"))
        // 定義のエラーは、ビューの一覧の errors に出る。エラーのある定義は読み込まれないので、ID を指定した解決は失敗する
        val listing = runCli(arrayOf("view", root.toString()))
        assertTrue("items.yaml: order[0].of の束縛「e」が rows.match に見つかりません" in listing, listing)
        assertFails { runCli(arrayOf("view", root.toString(), "items")) }
    }
}
