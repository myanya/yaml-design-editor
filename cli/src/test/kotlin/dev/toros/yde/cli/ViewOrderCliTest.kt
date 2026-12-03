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
 * 読めないソートキー（知らない束縛名）は、定義のエラーになる（黙って ID の順にしない）。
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
    fun `view は 親の値の順から文書の中の順で行を出し 読めないソートキーは定義のエラーにする`() {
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
        // ID を指定したときは、「見つかりません」ではなく、その定義のエラーを答える
        val failure = assertFails { runCli(arrayOf("view", root.toString(), "items")) }
        assertEquals("ビュー「items」は、定義のエラーで読み込めません: items.yaml: order[0].of の束縛「e」が rows.match に見つかりません", failure.message)
        assertEquals("ビュー「nosuch」が見つかりません（view コマンドで一覧を確認できます）", assertFails { runCli(arrayOf("view", root.toString(), "nosuch")) }.message)
        // 検証（validate）にも、同じ文面が、その文書の指摘として出る（場所は、文面の先頭の場所）
        val validated = runCli(arrayOf("validate", root.toString()))
        assertTrue("file: .yde/views/items.yaml" in validated, validated)
        assertTrue("ビューの定義を読み込めません: items.yaml: order[0].of の束縛「e」が rows.match に見つかりません" in validated, validated)
        assertTrue("path: order[0].of" in validated, validated)
        assertTrue(Regex("(?m)^errors: 1$").containsMatchIn(validated), validated)

        // rows を書かない each.order に、ソートキーのキー（path）を書いたビューも、黙って ID 順にせず、定義のエラーで止まる
        write(
            ".yde/views/items.yaml",
            """
            id: items
            rows: { idPattern: "GRP-*" }
            columns:
              - each: { idPattern: "ITM-*", bind: item, order: { schemaId: group, path: name } }
                value: { path: seq }
            """,
        )
        val eachFailure = assertFails { runCli(arrayOf("view", root.toString(), "items")) }
        assertTrue("items.yaml: columns[0].each.order に path は書けません" in eachFailure.message.orEmpty(), eachFailure.message)
        assertTrue("ビューの定義を読み込めません: items.yaml: columns[0].each.order に path は書けません" in runCli(arrayOf("validate", root.toString())))
    }

    @Test
    fun `validate は 読み込めるチャートに指摘を出さず 読み込みエラーの場所を kind にせず メタスキーマのエラーには重ねない`() {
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
            """,
        )
        write("groups/alpha.yaml", "id: GRP-A\nseq: 10")
        write(".yde/views/groups.yaml", "id: groups\nrows: { idPattern: \"GRP-*\" }\ncolumns:\n  - { label: 順, path: seq }")
        fun chart(id: String, rest: String) = write(".yde/views/$id.yaml", "id: $id\nkind: chart\nchart: bar\nview: groups\n$rest")
        /** validate の出力のうち、その文書の指摘（重さ・場所・文面の先頭の 48 文字）。指摘が無い文書は、出力に出ない（null）。 */
        fun issuesOf(id: String): List<Triple<String, String, String>>? {
            val out = runCli(arrayOf("validate", root.toString()))
            val block = out.substringAfter("  - file: .yde/views/$id.yaml\n", "").takeIf { it.isNotEmpty() }?.substringBefore("\n  - file: ")?.substringBefore("\nerrors: ")
                ?: return null
            return Regex("""- severity: (\w+)\n\s+path: (.+)\n\s+message: '?(.+)""").findAll(block).map { Triple(it.groupValues[1], it.groupValues[2], it.groupValues[3].trim('\'').take(48)) }.toList()
        }

        // 読み込めるチャート（拡張の種類。CLI は種類を登録している）には、指摘が出ない
        chart("sales", "series: [順]")
        assertEquals(null, issuesOf("sales"), "読み込めるチャートは、validate の出力に出ない")
        assertEquals(null, issuesOf("groups"))

        // 文面の先頭が場所でなく種類の引用（kind: chart では…）のエラーは、kind を指さない（場所を決められないので、ルート）。
        // 知らないキーは、メタスキーマでは WARNING なので、読み込みエラーも出る
        chart("sales", "series: [順]\ntype: bar")
        assertEquals(
            listOf(
                Triple("WARNING", "type", "スキーマに定義されていない項目です: type"),
                Triple("ERROR", "(root)", "ビューの定義を読み込めません: sales.yaml: kind: chart では使えないキー"),
            ),
            issuesOf("sales"),
        )

        // メタスキーマのエラー（ERROR）がある文書には、同じ原因の読み込みエラー（series は列の見出しの配列で書きます）を重ねない
        chart("sales", "series: 順")
        assertEquals(listOf("ERROR" to "series"), issuesOf("sales")?.map { it.first to it.second })
        // 読み込めないことは、ビューの一覧の errors に出ている
        assertTrue("sales.yaml: series は列の見出しの配列で書きます" in runCli(arrayOf("view", root.toString())))
    }
}
