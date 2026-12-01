package dev.toros.yde.desktop.ui.form

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteractionsProvider
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runComposeUiTest
import dev.toros.yde.semantic.schema.FieldDef
import dev.toros.yde.semantic.schema.FieldType
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import dev.toros.yde.desktop.AppState
import dev.toros.yde.desktop.OpenDocument
import dev.toros.yde.desktop.ui.common.MapSlot
import dev.toros.yde.desktop.ui.common.Slot

/**
 * フォームを画面無しで描いて確かめる（R47-50 の試行。Compose の UI テスト runComposeUiTest）。
 * 描画の結果は semantics（画面の部品が持つ文字・操作の木）で見る。見た目（色・配置）は見ない。
 * - 文書を開くと、スキーマの項目の名前と値がフォームに出る
 * - 閲覧専用では編集できる欄が 1 つも出ない（FormCtx.readOnly の分岐が画面まで届く）
 * - 欄に入力すると文書の木が変わり、未保存（dirty）になる
 * - 表示が表の配列は列の見出しと行の値を並べる（FormTables）・スキーマの無い文書は汎用エディタでキーと値を出す（GenericEditor）
 * - map のキーの削除は確認を出し、キャンセルでは消さず、確定で消す（MapKeyDeleteButton）
 * - file 型の欄とスキーマを書くときの欄は、差し込み口（FormSlots）に渡された部品で描く（form は ui.file・ui.schema を import しない）
 * - 規則ライブラリ（transforms ゾーンの kind: library）は規則ライブラリのメタスキーマの項目だけ、生成の定義は必須の印つきの項目でフォームと構成ツリーに出る
 * - 新しい生成の定義の初期値は、必須の項目（id・output・build）。kind を書き換えて保存すると、その種類のメタスキーマに切り替わる
 * - ビューの定義の order は、ソートキー 1 つならそのままの欄、ソートキーの配列ならソートキーごとの欄で出る（メタスキーマの allowSingle）。どちらも検証で指摘されない
 * fixture は test-fixtures/workspaces/todos を一時ディレクトリへ写して使う（読み取り専用の決まり）。
 */
// 時間: 続けて回すと 6 本で約 4 秒（2026-10-30）。クラスを作り直した直後の 1 回目だけ、最初のテストが 10〜16 秒かかることがある（手元の Windows。順には依らない）
@OptIn(ExperimentalTestApi::class)
class FormViewUiTest {

    private lateinit var dir: Path

    @BeforeTest
    fun setup() {
        dir = createTempDirectory("yde-form-ui")
        val source = Path.of(System.getProperty("fixtures.root") ?: "test-fixtures").resolve("workspaces/todos")
        Files.walk(source).use { paths ->
            paths.forEach { p ->
                val target = dir.resolve(source.relativize(p).toString())
                if (Files.isDirectory(p)) Files.createDirectories(target) else Files.copy(p, target)
            }
        }
    }

    @AfterTest
    fun cleanup() {
        Files.walk(dir).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    /** 個票 TODO-001 を開いた状態。 */
    private fun openTodo(readOnly: Boolean = false): Pair<AppState, OpenDocument> = open("todos/details/TODO-001.yaml", readOnly)

    private fun open(rel: String, readOnly: Boolean = false): Pair<AppState, OpenDocument> {
        val state = AppState()
        state.openWorkspace(dir)
        state.readOnlyMode = readOnly
        state.openFile(dir.resolve(rel))
        return state to state.openDoc!!
    }

    private fun SemanticsNodeInteractionsProvider.shows(text: String): Boolean =
        onAllNodes(hasText(text), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty()

    private fun SemanticsNodeInteractionsProvider.count(text: String): Int =
        onAllNodesWithText(text, useUnmergedTree = true).fetchSemanticsNodes().size

    private fun SemanticsNodeInteractionsProvider.editableCount(): Int =
        onAllNodes(hasSetTextAction(), useUnmergedTree = true).fetchSemanticsNodes().size

    @Test
    fun `文書を開くとスキーマの項目の名前と値がフォームに出る`() = runComposeUiTest {
        val (state, doc) = openTodo()
        setContent { FormView(state, doc) }
        for (label in listOf("ステータス", "期限", "完了日", "結果", "コメント一覧")) {
            assertTrue(count(label) > 0, "項目の名前「$label」が出ていません")
        }
        val result = "３つのスキーマに関して定義を完了させた。"
        assertTrue(onAllNodes(hasText(result), useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty(), "結果の値が出ていません")
    }

    @Test
    fun `閲覧専用では編集できる欄が出ず 通常は出る`() {
        runComposeUiTest {
            val (state, doc) = openTodo(readOnly = true)
            setContent { FormView(state, doc) }
            assertTrue(count("結果") > 0, "閲覧専用でも項目は出る")
            assertEquals(0, editableCount(), "閲覧専用で編集できる欄がある")
        }
        runComposeUiTest {
            val (state, doc) = openTodo(readOnly = false)
            setContent { FormView(state, doc) }
            assertTrue(editableCount() > 0, "通常のモードで編集できる欄が無い")
        }
    }

    @Test
    fun `表示が表の配列は列の見出しと行の値を並べる`() = runComposeUiTest {
        val (state, doc) = open("todos/todo-list.yaml")
        setContent { FormView(state, doc) }
        for (header in listOf("ID", "タイトル", "カテゴリ")) assertTrue(count(header) > 0, "列の見出し「$header」が出ていません")
        for (value in listOf("TODO-001", "サンプルTODO一覧の作成", "TODO-005", "期限順ビューで予定を確認する")) {
            assertTrue(shows(value), "行の値「$value」が出ていません")
        }
    }

    /** ワークスペースの検証のうち、その名前の文書の指摘の文面。 */
    private fun issuesOf(state: AppState, fileName: String): List<String> =
        state.validateWorkspace().filter { it.first.fileName.toString() == fileName }.flatMap { it.second }.map { it.message }

    @Test
    fun `規則ライブラリは自分の項目だけ 生成の定義は必須の印つきの項目でフォームに出る`() {
        val d = "$"
        Files.createDirectories(dir.resolve(".yde/transforms/lib"))
        Files.writeString(
            dir.resolve(".yde/transforms/lib/names.yaml"),
            "kind: library\nid: names\nname: 名前の規則\nrules:\n  - id: titled\n    with: [prefix]\n    build: { ${d}copy: title }\n",
        )
        Files.writeString(
            dir.resolve(".yde/transforms/specs.yaml"),
            "id: specs\nuses: [names]\noutput: todos/generated.yaml\nbuild: { title: { ${d}apply: titled, ${d}with: { prefix: 題 } } }\n",
        )
        runComposeUiTest {
            val (state, doc) = open(".yde/transforms/lib/names.yaml")
            assertEquals("builtin-transform-library", doc.schema?.id, "kind: library の文書には、規則ライブラリのメタスキーマが適用される")
            assertEquals(emptyList(), issuesOf(state, "names.yaml"), "規則ライブラリの文書は検証で指摘されない")
            setContent { FormView(state, doc) }
            for (text in listOf("種類", "規則ライブラリID", "名前を付けた組み立て", "名前の規則", "titled")) assertTrue(shows(text), "「$text」が出ていません")
            // 規則ライブラリに書けない項目は、フォームに出さない
            for (text in listOf("取り込む規則ライブラリ", "作る文書の場所", "文書の中身（変換のひな型）", "先に生成する定義")) assertFalse(shows(text), "「$text」が出ています")
            // 構成ツリーも規則ライブラリの項目だけで、必須は kind・id・rules
            val outline = documentOutline(doc.root!!, doc.schema).filter { it.depth == 1 }
            assertEquals(listOf("kind", "id", "name", "description", "rules"), outline.map { it.path.single() })
            assertEquals(listOf("kind", "id", "rules"), outline.filter { it.badge == "必須" }.map { it.path.single() })
        }
        runComposeUiTest {
            val (state, doc) = open(".yde/transforms/specs.yaml")
            assertEquals("builtin-transform", doc.schema?.id)
            assertEquals(emptyList(), issuesOf(state, "specs.yaml"), "uses を書いた生成の定義は検証で指摘されない")
            setContent { FormView(state, doc) }
            for (text in listOf("種類", "取り込む規則ライブラリ", "names", "todos/generated.yaml")) assertTrue(shows(text), "「$text」が出ていません")
            // 構成ツリーの必須の印は、id・output・build（kind・uses を追加する前と同じ）
            val outline = documentOutline(doc.root!!, doc.schema).filter { it.depth == 1 }
            assertEquals(listOf("id", "output", "build"), outline.filter { it.badge == "必須" }.map { it.path.single() })
            assertEquals(
                listOf("kind", "id", "name", "description", "scope", "stage", "each", "uses", "dependsOn", "input", "checks", "output", "build", "rules"),
                outline.map { it.path.single() },
            )
        }
    }

    @Test
    fun `新しい生成の定義の初期値は id と output と build で 空の output は項目の場所で指摘される`() {
        Files.createDirectories(dir.resolve(".yde/transforms"))
        val state = AppState()
        state.openWorkspace(dir)
        val created = state.createYaml(dir.resolve(".yde/transforms"), "fresh").getOrThrow()
        assertEquals(mapOf<String, Any?>("id" to "", "output" to "", "build" to ""), YamlIO.parseToRaw(Files.readString(created)))
        state.openFile(created)
        assertEquals("builtin-transform", state.openDoc!!.schema?.id)
        val issues = state.validateWorkspace().filter { it.first == created }.flatMap { it.second }.map { it.path to it.message }
        // 空の値の必須は、項目の場所（output）に出る（build は型が any で、空の値は必須の指摘にならない）
        assertEquals(
            listOf(listOf<Any>("id") to "必須項目「生成の定義ID」が未設定です", listOf<Any>("output") to "必須項目「作る文書の場所」が未設定です"),
            issues,
        )
    }

    @Test
    fun `kind を書き換えて保存すると その種類のメタスキーマに切り替わる`() {
        Files.createDirectories(dir.resolve(".yde/transforms"))
        Files.writeString(dir.resolve(".yde/transforms/names.yaml"), "id: names\noutput: todos/x.yaml\nbuild: { value: 1 }\nrules:\n  - { id: a, build: x }\n")
        val (state, doc) = open(".yde/transforms/names.yaml")
        assertEquals("builtin-transform", doc.schema?.id)
        val root = doc.root as YNode.Map
        root.entries.remove("output")
        root.entries.remove("build")
        root.entries["kind"] = YNode.Scalar("library")
        doc.markEdited()
        assertEquals("builtin-transform", doc.schema?.id, "保存するまでは、保存した内容の種類のまま")
        state.saveCurrent()
        assertFalse(doc.dirty, state.status)
        assertEquals("builtin-transform-library", doc.schema?.id, "保存すると、規則ライブラリのメタスキーマになる")
        assertEquals(emptyList(), issuesOf(state, "names.yaml"))
    }

    @Test
    fun `ビューの定義の order は ソートキー 1 つならそのままの欄で ソートキーの配列ならソートキーごとの欄で出て どちらも検証で指摘されない`() {
        val rows = "rows:\n  match:\n    - node: { entity: category, bind: cat }\n    - edge: { via: category, dir: in }\n    - node: { entity: todo, bind: t }\n  rowKey: t\n"
        val columns = "columns:\n  - { label: 題, path: title }\n"
        Files.writeString(dir.resolve(".yde/views/order-single.yaml"), "id: order-single\n${rows}order: { schemaId: todo-detail, path: due_on }\n$columns")
        Files.writeString(dir.resolve(".yde/views/order-keys.yaml"), "id: order-keys\n${rows}order:\n  - { of: cat, path: name }\n  - { schemaId: todo-list }\n$columns")
        runComposeUiTest {
            val (state, doc) = open(".yde/views/order-single.yaml")
            assertEquals("builtin-view", doc.schema?.id)
            assertEquals(emptyList(), issuesOf(state, "order-single.yaml"), "ソートキー 1 つの order（今までの書き方）は検証で指摘されない")
            setContent { FormView(state, doc) }
            // ソートキー 1 つは、並びにせず、ソートキーの項目の欄でそのまま編集できる
            for (text in listOf("行の並び（chart では項目の並び）", "並び基準の出現スキーマ", "todo-detail", "並びの値（相対パス）", "due_on")) assertTrue(shows(text), "「$text」が出ていません")
            assertTrue(shows("並びにする（要素を足せるようにする）"), "ソートキーを追加できるように、並びにする入口が出ていません")
            // 欄が画面の外にあっても押せるように、位置でなく部品の操作（OnClick）で押す
            onNodeWithText("並びにする（要素を足せるようにする）").performSemanticsAction(SemanticsActions.OnClick)
            waitForIdle()
            val order = (doc.root as YNode.Map).entries["order"]
            assertTrue(order is YNode.Seq && order.items.size == 1, "並びにすると、ソートキー 1 つの配列になる: $order")
            assertEquals(mapOf<String, Any?>("schemaId" to "todo-detail", "path" to "due_on"), YamlIO.toAny((order as YNode.Seq).items.single()))
        }
        runComposeUiTest {
            val (state, doc) = open(".yde/views/order-keys.yaml")
            assertEquals(emptyList(), issuesOf(state, "order-keys.yaml"), "ソートキーの配列の order は検証で指摘されない")
            assertEquals(emptyList(), state.viewCatalog()?.errors.orEmpty().filter { "order-" in it }, "ビューの読み取りでも定義のエラーにならない")
            setContent { FormView(state, doc) }
            for (text in listOf("行の並び（chart では項目の並び）", "並びの要素の束縛名", "cat", "name", "todo-list")) assertTrue(shows(text), "「$text」が出ていません")
            assertFalse(shows("並びにする（要素を足せるようにする）"), "配列で書いた order に、並びにする入口は出さない")
        }
    }

    @Test
    fun `スキーマの無い文書は汎用エディタでキーと値を出す`() = runComposeUiTest {
        Files.writeString(dir.resolve("todos/free.yaml"), "memo: 自由に書いた文書\nitems:\n  - 一つ目\n  - 二つ目\n")
        val (state, doc) = open("todos/free.yaml")
        assertTrue(doc.schema == null, "この文書にはスキーマが当たらない前提")
        setContent { FormView(state, doc) }
        for (text in listOf("memo", "自由に書いた文書", "items", "一つ目", "二つ目")) assertTrue(shows(text), "「$text」が出ていません")
    }

    @Test
    fun `キーの削除は確認を出し キャンセルでは消さず 確定で消す`() = runComposeUiTest {
        // map のキーの削除にも、配列の行と同じ確認を出す（UX-189。対象の判定は MapKeyDeletionTest）
        Files.writeString(dir.resolve("todos/free.yaml"), "memo: 自由に書いた文書\nextra: 消すキー\n")
        val (state, doc) = open("todos/free.yaml")
        setContent { FormView(state, doc) }
        val root = doc.root as YNode.Map
        onAllNodesWithContentDescription("キーを削除", useUnmergedTree = true)[1].performClick()
        waitForIdle()
        assertTrue(shows("キーを削除しますか？"), "確認が出ていません")
        assertTrue(shows("free.yaml：extra"), "原本の場所が出ていません")
        assertEquals(listOf("memo", "extra"), root.entries.keys.toList(), "確認を出しただけでは消さない")
        onNodeWithText("キャンセル").performClick()
        waitForIdle()
        assertFalse(shows("キーを削除しますか？"))
        assertEquals(listOf("memo", "extra"), root.entries.keys.toList())
        assertFalse(doc.dirty)

        onAllNodesWithContentDescription("キーを削除", useUnmergedTree = true)[1].performClick()
        waitForIdle()
        onNodeWithText("削除").performClick()
        waitForIdle()
        assertEquals(listOf("memo"), (doc.root as YNode.Map).entries.keys.toList())
        assertTrue(doc.dirty)
        assertFalse(shows("キーを削除しますか？"), "確定の後は確認を閉じる")
    }

    @Test
    fun `欄に入力すると文書の木が変わり未保存になる`() = runComposeUiTest {
        val (state, doc) = openTodo()
        setContent { FormView(state, doc) }
        assertFalse(doc.dirty)
        onNode(hasSetTextAction() and hasText("３つのスキーマに関して定義を完了させた。"), useUnmergedTree = true)
            .performTextReplacement("画面のテストで書き換えた")
        waitForIdle()
        val value = ((doc.root as YNode.Map).entries["result"] as YNode.Scalar).value
        assertEquals("画面のテストで書き換えた", value)
        assertTrue(doc.dirty, "入力したのに未保存になっていない")
    }

    @Test
    fun `file 型の欄とスキーマを書くときの欄は差し込み口に渡された部品で描く`() = runComposeUiTest {
        val (state, doc) = openTodo()
        val root = doc.root as YNode.Map
        val ctx = FormCtx(state, doc, emptyList())
        val slots = FormSlots(
            fileField = { _, _, _, _, _ -> Text("差し込んだ file 型の欄") },
            schemaAuthoring = object : SchemaAuthoring {
                @Composable
                override fun ValueEditor(ctx: FormCtx, slot: Slot, path: YPath) = Text("差し込んだスキーマの欄")

                @Composable
                override fun DeleteButton(title: String, onDelete: () -> Unit) = Unit
            },
        )
        var provided by mutableStateOf(true)
        setContent {
            val fields = @Composable {
                Column {
                    ValueEditor(ctx, FieldDef(key = "file", type = FieldType.FILE), MapSlot(root, "file"), listOf("file"))
                    ValueEditor(ctx, FieldDef(key = "any", type = FieldType.ANY), MapSlot(root, "any"), listOf("any"))
                }
            }
            if (provided) CompositionLocalProvider(LocalFormSlots provides slots) { fields() } else fields()
        }
        assertTrue(shows("差し込んだ file 型の欄"))
        assertTrue(shows("差し込んだスキーマの欄"))
        // 渡されていなければ、描く部品が無い旨を出す。業務の文書（スキーマを書いていない）の any は汎用エディタ
        provided = false
        waitForIdle()
        assertTrue(shows("file 型の欄 を描く部品が渡されていません"))
        assertFalse(shows("差し込んだスキーマの欄"))
    }
}
