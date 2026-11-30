package dev.toros.yde.desktop.ui.shell

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.runComposeUiTest
import dev.toros.yde.app.session.DocumentSession
import dev.toros.yde.desktop.AppState
import dev.toros.yde.desktop.OpenDocument
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.validate.Severity
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 開いている文書の指摘（AppState.validateOpen。サイドパネル・ステータスバーの件数・ソースの行の印・フォームの入力枠が読む 1 つの入口）に、
 * 生成の定義の読み込みエラーが出る。全体の検証・CLI と同じ文面で、読み込みエラーは保存した内容が基準なので、
 * 未保存の編集がある間は文面に注記が付き、直して保存すると消える。
 */
@OptIn(ExperimentalTestApi::class)
class OpenDocumentLoadErrorsTest {
    private lateinit var dir: Path
    private val d = "$"
    private val reserved = "base.yaml.rules[0].with: 規則「one」の受け取る値の名前「key」は予約名です（予約名: key・index・position・model・element）。別の名前にします"
    private val message = "生成の定義を読み込めません: $reserved"

    @BeforeTest
    fun setup() {
        dir = createTempDirectory("yde-open-load-errors")
        write(".yde/workspace.yaml", "ledger: [design]\n")
        write(".yde/transforms/base.yaml", "id: base\noutput: design/base.yaml\nbuild: { title: { ${d}apply: one, ${d}with: { key: 見出し } } }\nrules:\n  - { id: one, with: [key], build: 1 }\n")
        write(".yde/transforms/fine.yaml", "id: fine\noutput: design/fine.yaml\nbuild: { value: 1 }\n")
    }

    @AfterTest
    fun cleanup() {
        Files.walk(dir).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    private fun write(rel: String, text: String) {
        val file = dir.resolve(rel)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }

    private fun open(rel: String): Pair<AppState, OpenDocument> {
        val state = AppState()
        state.openWorkspace(dir)
        state.openFile(dir.resolve(rel))
        return state to state.openDoc!!
    }

    private fun issues(state: AppState, doc: OpenDocument) = state.validateOpen(doc).map { Triple(it.severity, it.path.pretty(), it.message) }

    @Test
    fun `開いている生成の定義の指摘に 読み込みエラーが 全体の検証と同じ文面で出る`() {
        val (state, doc) = open(".yde/transforms/base.yaml")
        assertEquals(listOf(Triple(Severity.ERROR, "rules[0].with", message)), issues(state, doc))
        // 全体の検証（検証タブの「全体」）と同じ指摘
        assertEquals(
            listOf(doc.file to listOf(Triple(Severity.ERROR, "rules[0].with", message))),
            state.validateWorkspace().map { (file, found) -> file to found.map { Triple(it.severity, it.path.pretty(), it.message) } },
        )
        // 読み込めた定義には出ない
        val (other, fine) = open(".yde/transforms/fine.yaml")
        assertEquals(emptyList(), issues(other, fine))
    }

    @Test
    fun `読み込みエラーは保存した内容が基準で 未保存の編集がある間は注記が付き 直して保存すると消える`() {
        val (state, doc) = open(".yde/transforms/base.yaml")
        // 予約名を別の名前に直す（まだ保存しない）: 保存した内容での結果のままなので、そのことを文面に添える
        val root = doc.root as YNode.Map
        val rule = (root.entries["rules"] as YNode.Seq).items[0] as YNode.Map
        (rule.entries["with"] as YNode.Seq).items[0] = YNode.Scalar("label")
        val passed = ((root.entries["build"] as YNode.Map).entries["title"] as YNode.Map).entries["${d}with"] as YNode.Map
        passed.entries["label"] = passed.entries.remove("key")!!
        doc.markEdited()
        assertTrue(doc.dirty)
        assertEquals(listOf(Triple(Severity.ERROR, "rules[0].with", message + DocumentSession.UNSAVED_LOAD_ERROR_NOTE)), issues(state, doc))

        state.saveCurrent()
        assertFalse(doc.dirty, state.status)
        assertEquals(emptyList(), issues(state, doc))
        assertEquals(emptyList(), state.validateWorkspace())
    }

    @Test
    fun `サイドパネルの検証に 読み込みエラーの文面と件数が出る`() = runComposeUiTest {
        val (state, _) = open(".yde/transforms/base.yaml")
        setContent { SidePanel(state) }
        assertTrue(onAllNodes(hasText(message, substring = true), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "読み込みエラーの文面が出ていません")
        assertTrue(onAllNodes(hasText("検証 1"), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "検証タブの件数が 1 になっていません")
    }
}
