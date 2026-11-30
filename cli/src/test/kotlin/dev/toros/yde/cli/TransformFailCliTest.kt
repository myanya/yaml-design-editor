package dev.toros.yde.cli

import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 変換のひな型の `$fail`（文面を指定してエラーで止める）の、CLI での出方。
 * 生成は errors に `定義ID: 文面` を出して書き込まず（`--allow-errors` でも）、単発の変換とレポートは、文面のエラーで終わる。
 */
class TransformFailCliTest {
    private val d = "$"
    private val root = Files.createTempDirectory("fail-cli")
    @AfterTest fun cleanup() { root.toFile().deleteRecursively() }

    private fun write(path: String, text: String) {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, text.trimIndent() + "\n")
    }

    @Test
    fun `生成は fail の文面を errors に出し allow-errors でも書き込まない`() {
        write(".yde/workspace.yaml", "ledger: [design]")
        write(
            ".yde/transforms/final.yaml",
            """
            id: final
            output: design/final.yaml
            checks:
              - { ${d}fail: [オーバーライド COR-1 は受け付けません, オーバーライド COR-2 は受け付けません] }
            build: { value: 1 }
            """,
        )
        write(".yde/transforms/other.yaml", "id: other\noutput: design/other.yaml\nbuild: { value: 2 }")
        val result = runCli(arrayOf("generate", root.toString(), "--apply", "--allow-errors"))
        assertTrue("final: オーバーライド COR-1 は受け付けません" in result, result)
        assertTrue("final: オーバーライド COR-2 は受け付けません" in result, result)
        assertTrue("applied: false" in result && "生成の定義に誤りがあるので書きません" in result, result)
        assertFalse(Files.exists(root.resolve("design/final.yaml")), "止めた定義の文書は書かない")
        assertFalse(Files.exists(root.resolve("design/other.yaml")), "計画にエラーがあれば、ほかの定義の文書も書かない")
        val check = assertFails { runCli(arrayOf("generate", root.toString(), "--check")) }
        assertTrue("\n- final: オーバーライド COR-1 は受け付けません\n- final: オーバーライド COR-2 は受け付けません" in check.message!!, check.message)
    }

    @Test
    fun `単発の変換とレポートは fail の文面のエラーで終わる`() {
        write("input.yaml", "id: COR-1\ntarget: TYP-a")
        write("reject.yaml", "id: reject\nbuild:\n  ${d}when: [{ path: target, startsWith: TYP- }]\n  ${d}fail: { ${d}format: 'オーバーライド {id}（対象 {target}）は受け付けません' }")
        val transform = assertFails { runCli(arrayOf("transform", root.toString(), root.resolve("reject.yaml").toString(), "--input", "input.yaml")) }
        assertEquals("オーバーライド COR-1（対象 TYP-a）は受け付けません", transform.message)
        // 止まらなければ、今までどおり（何も得られない）
        write("input.yaml", "id: COR-1\ntarget: FLD-a")
        assertTrue("何も得られませんでした" in runCli(arrayOf("transform", root.toString(), root.resolve("reject.yaml").toString(), "--input", "input.yaml")))
        write("_reports/item.yaml", "id: item\nparams: [value]\nbuild: { value: ${d}value, check: { ${d}when: [{ path: ${d}value, equals: bad }], ${d}fail: 値 bad は出力できません } }\ntemplate: item.txt")
        Files.writeString(root.resolve("_reports/item.txt"), "値 {value}")
        val report = assertFails { runCli(arrayOf("report", root.toString(), "item", "--param", "value=bad", "--print")) }
        assertEquals("値 bad は出力できません", report.message)
        assertTrue("値 good" in runCli(arrayOf("report", root.toString(), "item", "--param", "value=good", "--print")))
    }
}
