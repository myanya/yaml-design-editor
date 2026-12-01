package dev.toros.yde.app.validate

import dev.toros.yde.app.core.Views
import dev.toros.yde.app.core.Workspace
import dev.toros.yde.yaml.validate.Severity
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * クエリの条件（スキーマの `constraints` の `where`・型の検査の `where`・ビューの `rows.where`）の `is`（値の種類）。
 * 同じ ID が複数の文書にあるときは、値のある出現のどれかの種類が合えば成り立つ。値のある出現が無ければ判定できない（`not` でも選ばれない）。
 */
class QueryWhereKindTest {

    private lateinit var dir: Path

    @BeforeTest
    fun setup() {
        dir = createTempDirectory("yde-where-kind")
        write(
            "_schemas/task.yaml",
            """
            id: task
            match: "tasks/*.yaml"
            entity: { type: task, idPattern: "T-*", defines: true }
            definitions:
              line:
                type: object
                fields:
                  - { key: name, type: string }
                  - { key: value, type: any }
                constraints:
                  - id: line-value-is-scalar
                    description: 明細の値は、配列やマップにしないこと
                    where: [ { path: value, is: [array, map] } ]
                    expect: absent
                    level: error
                    message: "明細の値が入れ物です（{path}）"
                  - id: line-value-not-null
                    description: 明細の値を書くなら、null にしないこと
                    where: [ { not: { path: value, is: [string, number, boolean, array, map] } } ]
                    expect: absent
                    level: error
                    message: "明細の値が null です（{path}）"
            root:
              type: object
              fields:
                - { key: id, type: id, required: true }
                - { key: title, type: string, role: title }
                - { key: extra, type: any }
                - { key: lines, type: array, item: { type: line } }
            constraints:
              - id: extra-is-not-a-container
                description: extra は、配列やマップにしないこと
                match:
                  - node: { entity: task, bind: t }
                where:
                  - { of: t, path: extra, is: [array, map] }
                expect: absent
                level: error
            """,
        )
        write(
            "_schemas/task-note.yaml",
            """
            id: task-note
            match: "notes/*.yaml"
            entity: { type: task, idPattern: "T-*" }
            root:
              type: object
              fields:
                - { key: id, type: id, required: true }
                - { key: extra, type: any }
            """,
        )
        write("tasks/t1.yaml", "id: T-1\ntitle: 文字\nextra: abc")
        write("tasks/t2.yaml", "id: T-2\ntitle: 配列\nextra: [a]")
        write("tasks/t3.yaml", "id: T-3\ntitle: 無し")
        write("tasks/t4.yaml", "id: T-4\ntitle: null\nextra:")
        write("tasks/t5.yaml", "id: T-5\ntitle: 定義は文字で詳細はマップ\nextra: abc")
        write("notes/t5.yaml", "id: T-5\nextra: { memo: x }")
        write("tasks/t6.yaml", "id: T-6\ntitle: 真偽値\nextra: true")
        write("tasks/t7.yaml", "id: T-7\ntitle: 明細\nlines:\n  - { name: a, value: 1 }\n  - { name: b, value: [x] }\n  - { name: c }\n  - { name: d, value: }\n  - { name: e, value: '' }")
    }

    @AfterTest
    fun cleanup() {
        Files.walk(dir).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    private fun write(rel: String, content: String) {
        val file = dir.resolve(rel)
        Files.createDirectories(file.parent)
        Files.writeString(file, content.trimIndent() + "\n")
    }

    private fun errorsOf(ws: Workspace, rel: String): List<String> = ws.validate(rel).filter { it.severity == Severity.ERROR }.map { it.message }

    /** ビューの where を 1 つ書いて、選ばれた行の ID を返す。 */
    private fun rows(where: String): List<String> {
        write(
            "_views/kinds.yaml",
            """
            id: kinds
            name: 種類
            rows:
              match:
                - node: { entity: task, bind: t }
              where:
                - $where
            columns:
              - { label: 題, path: title }
            """,
        )
        val ws = Workspace.open(dir)
        assertEquals(emptyList(), ws.schemaErrors)
        val loaded = Views.load(dir, ws.schemas)
        assertTrue(loaded.errors.isEmpty(), loaded.errors.toString())
        return Views.resolve(loaded.view("kinds")!!, ws.index, ws::treeOf, ws::schemaFor).map { it.id }
    }

    @Test
    fun `スキーマの検査の where で 値の種類で絞れる`() {
        val ws = Workspace.open(dir)
        assertEquals(emptyList(), ws.schemaErrors)
        assertEquals(emptyList(), errorsOf(ws, "tasks/t1.yaml"))
        assertTrue(errorsOf(ws, "tasks/t2.yaml").single().contains("extra は、配列やマップにしないこと"))
        // 値が無い・null は、配列でもマップでもない
        assertEquals(emptyList(), errorsOf(ws, "tasks/t3.yaml"))
        assertEquals(emptyList(), errorsOf(ws, "tasks/t4.yaml"))
        // 同じ ID の別の出現（詳細化の文書）の値がマップなら成り立つ（どれかの出現）
        assertTrue(errorsOf(ws, "tasks/t5.yaml").single().contains("extra は、配列やマップにしないこと"))
    }

    @Test
    fun `型の検査の where で 要素ごとに値の種類を判定する`() {
        val ws = Workspace.open(dir)
        // 配列の値（b）と null の値（d）だけが違反。値を書いていない要素（c）は、is も not is も成り立たないので対象外
        assertEquals(
            listOf("明細の値が入れ物です（lines[1]） — 明細の値は、配列やマップにしないこと", "明細の値が null です（lines[3]） — 明細の値を書くなら、null にしないこと"),
            errorsOf(ws, "tasks/t7.yaml"),
        )
    }

    @Test
    fun `ビューの where で 値の種類で行を絞れる`() {
        assertEquals(listOf("T-1", "T-5"), rows("{ of: t, path: extra, is: string }"))
        // T-5 は、定義の文書が文字・詳細化の文書がマップ（どれかの出現が合えば成り立つ）
        assertEquals(listOf("T-2", "T-5"), rows("{ of: t, path: extra, is: [array, map] }"))
        assertEquals(listOf("T-4"), rows("{ of: t, path: extra, is: null }"))
        assertEquals(listOf("T-6"), rows("{ of: t, path: extra, is: boolean }"))
        // 否定: 値のある出現があり、どれも合わない。値のある出現が無い T-3・T-7 は、判定できないので選ばれない
        assertEquals(listOf("T-2", "T-4", "T-6"), rows("{ not: { of: t, path: extra, is: string } }"))
        assertEquals(listOf("T-3", "T-7"), rows("{ of: t, path: extra, exists: false }"))
        // or の中にも書ける
        assertEquals(listOf("T-1", "T-5"), rows("{ or: [{ of: t, path: extra, is: string }, { of: t, path: extra, is: number }] }"))
    }

    @Test
    fun `種類の名前でない値は ビューとスキーマの読み込みエラーになる`() {
        write(
            "_views/kinds.yaml",
            """
            id: kinds
            name: 種類
            rows:
              match:
                - node: { entity: task, bind: t }
              where:
                - { of: t, path: extra, is: list }
            columns:
              - { label: 題, path: title }
            """,
        )
        val ws = Workspace.open(dir)
        val errors = Views.load(dir, ws.schemas).errors.map { it.toString() }
        assertTrue(errors.any { "値の種類（string・number・boolean・null・array・map）か、その配列（1つ以上）で書きます: list" in it }, errors.toString())

        Files.writeString(
            dir.resolve("_schemas/task.yaml"),
            Files.readString(dir.resolve("_schemas/task.yaml")).replace("{ of: t, path: extra, is: [array, map] }", "{ of: t, path: extra, is: array, exists: true }"),
        )
        val schemaErrors = Workspace.open(dir).schemaErrors
        assertTrue(schemaErrors.any { "のいずれか一つが必要です" in it }, schemaErrors.toString())
    }

    @Test
    fun `値の種類の条件に 順序の比較の種類の type は書けない`() {
        // type（date・number）は、順序の比較（lt・lte・gt・gte）の読み方を決めるキー。値の種類の条件（is）と一緒に書くと、読み込みエラー
        val expected = Regex("""type は順序の比較（.*）にだけ書けます""")
        write(
            "_views/kinds.yaml",
            """
            id: kinds
            name: 種類
            rows:
              match:
                - node: { entity: task, bind: t }
              where:
                - { of: t, path: extra, is: string, type: date }
            columns:
              - { label: 題, path: title }
            """,
        )
        val ws = Workspace.open(dir)
        assertEquals(emptyList(), ws.schemaErrors)
        val errors = Views.load(dir, ws.schemas).errors
        assertTrue(errors.any { expected.containsMatchIn(it) }, errors.toString())

        // スキーマの検査の where と、型の検査の where でも同じ
        val schema = Files.readString(dir.resolve("_schemas/task.yaml"))
        Files.writeString(dir.resolve("_schemas/task.yaml"), schema.replace("{ of: t, path: extra, is: [array, map] }", "{ of: t, path: extra, is: [array, map], type: number }"))
        val schemaErrors = Workspace.open(dir).schemaErrors
        assertTrue(schemaErrors.any { expected.containsMatchIn(it) }, schemaErrors.toString())
        Files.writeString(dir.resolve("_schemas/task.yaml"), schema.replace("where: [ { path: value, is: [array, map] } ]", "where: [ { path: value, is: [array, map], type: date } ]"))
        val typeErrors = Workspace.open(dir).schemaErrors
        assertTrue(typeErrors.any { expected.containsMatchIn(it) }, typeErrors.toString())
    }
}
