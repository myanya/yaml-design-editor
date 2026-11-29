package dev.toros.yde.app.core

import dev.toros.yde.workspace.Generators
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.validate.Severity
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 生成の定義の読み込みエラーは、アプリの検証（Workspace.validate。CLI validate）にも、生成の errors と同じ文面で出る。
 * 判定はカーネルの Generators.loadIssues で、ここは文書の指摘に追加されることだけを確かめる。
 */
class GeneratorLoadIssuesTest {
    private lateinit var ws: Path
    private val d = "$"

    @BeforeTest
    fun setup() {
        ws = createTempDirectory("yde-generator-load")
        write(".yde/workspace.yaml", "ledger: [design]\n")
        write(".yde/transforms/base.yaml", "id: base\noutput: design/base.yaml\nbuild: { title: { ${d}apply: one, ${d}with: { key: 見出し } } }\nrules:\n  - { id: one, with: [key], build: 1 }\n")
        write(".yde/transforms/next.yaml", "id: next\ndependsOn: [base]\noutput: design/next.yaml\nbuild: { value: 1 }\n")
        write(".yde/transforms/fine.yaml", "id: fine\noutput: design/fine.yaml\nbuild: { value: 1 }\n")
    }

    @AfterTest
    fun cleanup() {
        Files.walk(ws).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    private fun write(rel: String, text: String) {
        val file = ws.resolve(rel)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }

    @Test
    fun `読み込めない生成の定義は 検証の指摘と生成の errors に 同じ文面で出る`() {
        val workspace = Workspace.open(ws)
        val reserved = "base.yaml.rules[0].with: 規則「one」の受け取る値の名前「key」は予約名です（予約名: key・index・position・model・element）。別の名前にします"
        assertEquals(
            listOf(Triple(Severity.ERROR, "rules[0].with", "生成の定義を読み込めません: $reserved")),
            workspace.validate(".yde/transforms/base.yaml").map { Triple(it.severity, it.path.pretty(), it.message) },
        )
        // 読み込めた定義には指摘が無い（依存先のエラーは、生成の errors に出る）
        assertEquals(emptyList(), workspace.validate(".yde/transforms/next.yaml"))
        assertEquals(emptyList(), workspace.validate(".yde/transforms/fine.yaml"))
        assertEquals(
            listOf(reserved, "依存先の生成の定義「base」は読み込みエラーです（base.yaml。その文書のエラーを先に直します。依存している定義: next）"),
            Generators.plan(workspace.mirror).errors,
        )
        // 直して読み込み直すと、指摘が消える
        write(".yde/transforms/base.yaml", "id: base\noutput: design/base.yaml\nbuild: { title: { ${d}apply: one, ${d}with: { label: 見出し } } }\nrules:\n  - { id: one, with: [label], build: 1 }\n")
        workspace.refresh()
        assertEquals(emptyList(), workspace.validate(".yde/transforms/base.yaml"))
        assertEquals(emptyList(), Generators.plan(workspace.mirror).errors)
    }
}
