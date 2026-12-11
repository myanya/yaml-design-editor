package dev.toros.yde.cli

import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * CLI `view` の表のセルの出方。スカラーだけの配列は、画面のグリッドと同じく要素を「, 」でつなぐ（UX-447）。
 * 以前は「（配列 N 件）」と出て、CLI だけでは中身を確かめられなかった。
 */
class ViewCellTextCliTest {
    private val root = Files.createTempDirectory("view-cell-text-cli")
    @AfterTest fun cleanup() { root.toFile().deleteRecursively() }

    private fun write(path: String, text: String) {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, text.trimIndent() + "\n")
    }

    @Test
    fun `view は スカラーの配列のセルを 要素をつないで出す`() {
        write(".yde/workspace.yaml", "ledger: [items]")
        write(
            ".yde/schemas/item.yaml",
            """
            id: item
            match: "items/*.yaml"
            entity: "ITM-*"
            root:
              type: object
              fields:
                - { key: id, type: id, required: true }
                - { key: tags, type: array, item: { type: string } }
            """,
        )
        write(
            ".yde/views/items.yaml",
            """
            id: items
            rows: { idPattern: "ITM-*" }
            columns:
              - { label: タグ, path: tags }
              - label: タグ（値の式）
                value: { path: tags }
            """,
        )
        write("items/a.yaml", "id: ITM-A\ntags: [赤, 青]")
        val out = runCli(arrayOf("view", root.toString(), "items"))
        assertTrue(Regex("value: 赤, 青").findAll(out).count() == 2, out)
        assertFalse("（配列" in out, out)
    }
}
