package dev.toros.yde.app.core

import dev.toros.yde.workspace.FileSystemDocumentStore
import dev.toros.yde.workspace.Generators
import dev.toros.yde.workspace.InMemoryDocumentStore
import dev.toros.yde.workspace.WorkspaceSession
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** デザインと Form の確定値を共有し、未確定の台帳やオーバーライドを画面へ混ぜない。 */
class TodosWebDesignTest {
    private val sample = Path.of("samples/todos-sysdev")
    private val themeInput = TodosSysdevFiles.DETAIL_POLICIES
    private val formsOutput = "design/program/final/application-web-forms.yaml"
    private fun raw(text: String) = YamlIO.parseToRaw(text) as Map<*, *>
    private fun rows(value: Map<*, *>, key: String) = (value[key] as List<*>).map { it as Map<*, *> }
    private fun originals() = TodosSysdevFiles.inputs(sample).filter { it.toString().endsWith(".yaml") }.associate {
        sample.relativize(it).toString().replace('\\', '/') to Files.readString(it)
    }
    private fun put(store: InMemoryDocumentStore, file: String, value: Any) = store.write(DocumentId(file), YamlIO.dumpPlain(YamlIO.fromAny(value)))
    private fun render(root: Path, id: String, params: Map<String, Any?> = emptyMap()): String {
        val workspace = Workspace.open(root)
        val reports = Reports.load(root)
        val views = Views.load(root, workspace.schemas)
        assertEquals(emptyList(), reports.errors)
        assertEquals(emptyList(), views.errors)
        return Reports.run(reports.reports.single { it.def.id == id }, params, views, workspace.index, workspace::treeOf, workspace::schemaFor).also {
            assertEquals(emptyList(), it.missing)
        }.text
    }

    @Test
    fun `画面デザインは設計書別の予約IDを使わず確定テーマとクラスを並べる`() {
        val workspace = Workspace.open(sample)
        val views = Views.load(sample, workspace.schemas)
        assertEquals(emptyList(), views.errors)
        val dashboard = views.dashboards.single { it.id == "appearance-definition" }
        val result = Dashboards.resolve(dashboard, LocalDate.of(2026, 11, 21), views, workspace.index, workspace::schemaFor, workspace::treeOf)
        assertEquals(listOf("APP-theme"), result.sections.single { it.definition.id == "theme" }.rows.map { it.id })
        val classes = result.sections.single { it.definition.id == "classes" }.rows.map { it.id }
        assertTrue(classes.size == 48 && classes.all { it.startsWith("CSS-") } && "CSS-table" in classes && "CSS-shell-header" in classes, classes.toString())
        assertTrue(result.sections.all { it.error == null && it.pending.isEmpty() })
    }

    /**
     * 画面のクラスは ID 付きレコード（CSS-）。画面コンポーネントに無いクラスは、全体の方針指定（inputs/policies.yaml の additions）で追加し、追加した指定の ID が addedBy に残る。
     * 宣言のオーバーライド（inputs/decisions.yaml）は CSS まで届く。同じクラスの二重の追加・存在しない対象・変更できない属性では、生成が止まる。
     */
    @Test
    fun `画面のクラスの追加とオーバーライドはレコードに適用し 誤りは確定前に止める`() {
        val stylesOutput = "design/detail/final/screen-designs/styles.yaml"
        val saved = rows(raw(Files.readString(sample.resolve(stylesOutput))), "classes")
        assertEquals(listOf("CSS-shell-header", "DCSS-001"), saved.single { it["class"] == "shell-header" }.let { listOf(it["id"], it["addedBy"]) })
        assertTrue(saved.single { it["class"] == "table" }["addedBy"] == null && saved.count { it["addedBy"] == "DCSS-001" } == 18)
        val decisions = "design/detail/inputs/decisions.yaml"
        val additions = TodosSysdevFiles.DETAIL_POLICIES
        fun decided(line: String) = Files.readString(sample.resolve(decisions)).replace("decisions: []", "decisions:\n  - $line\n")
        val copy = Files.createTempDirectory("sysdev-web-styles")
        try {
            TodosSysdevFiles.copy(sample, copy)
            Files.writeString(copy.resolve(decisions), decided("{id: DDEC-901, target: CSS-table, set: {applies: 'width: 90%'}, reason: 検証}"))
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(copy)), setOf("detail-screen-styles"))
            assertEquals(emptyList(), plan.errors)
            plan.outputs.forEach { Files.createDirectories(copy.resolve(it.document.value).parent); Files.writeString(copy.resolve(it.document.value), it.text) }
            val changed = raw(Files.readString(copy.resolve(stylesOutput)))
            assertEquals("width: 90%", rows(changed, "classes").single { it["id"] == "CSS-table" }["applies"])
            assertEquals(listOf(listOf("DDEC-901")), rows(changed, "decisions").map { it["by"] })
            assertTrue(".table { width: 90%; }" in render(copy, "app-theme-css").replace(Regex("\\s+"), " "), "オーバーライドした宣言が CSS に出る")
        } finally { copy.toFile().deleteRecursively() }
        val sources = originals()
        for ((file, text) in listOf(
            additions to sources.getValue(additions).replace("\nsqlTypes:\n", "\n      - class: table\n        applies: 'width: 1px'\nsqlTypes:\n"),
            decisions to decided("{id: DDEC-902, target: CSS-nothing, set: {applies: 'a: b'}, reason: 検証}"),
            decisions to decided("{id: DDEC-903, target: CSS-table, set: {name: other}, reason: 検証}"))) {
            val store = InMemoryDocumentStore(sources)
            store.write(DocumentId(file), text)
            val stopped = Generators.plan(WorkspaceSession(store), setOf("detail-screen-styles"))
            assertTrue(stopped.errors.any { "CSS-" in it }, "$file: ${stopped.errors}")
            assertTrue(stopped.transaction.operations.isEmpty())
        }
    }

    @Test
    fun `デザイン台帳を確定してからCSSとHTMLが同じ値を読む`() {
        val copy = Files.createTempDirectory("sysdev-web-design")
        try {
            TodosSysdevFiles.copy(sample, copy)
            val before = render(copy, "app-theme-css")
            Files.writeString(copy.resolve(themeInput), Files.readString(copy.resolve(themeInput)).replace("#63F5EC", "#C0FFEE").replace("NEON OPS", "REVIEW <OPS>"))
            assertEquals(before, render(copy, "app-theme-css"))
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(copy)), setOf("application-theme"))
            assertEquals(emptyList(), plan.errors)
            plan.outputs.forEach { Files.createDirectories(copy.resolve(it.document.value).parent); Files.writeString(copy.resolve(it.document.value), it.text) }
            assertTrue("--primary: #C0FFEE" in render(copy, "app-theme-css"))
            assertTrue("REVIEW &lt;OPS&gt;" in render(copy, "app-design-preview"))
            assertTrue("#C0FFEE" in render(copy, "app-design-preview"))
            assertTrue(Generators.plan(WorkspaceSession(FileSystemDocumentStore(copy)), setOf("application-theme")).upToDate)
            val forms = raw(Files.readString(copy.resolve(formsOutput))).toMutableMap()
            forms["forms"] = rows(forms, "forms").map { form -> form.toMutableMap().also { updated ->
                if (form["className"] == "RegisterTodoForm") updated["fields"] = rows(form, "fields").map { field -> field.toMutableMap().also {
                    if (field["item"] == "title") { it["name"] = "heading"; it["accessor"] = "Heading" }
                } }
            } }
            Files.writeString(copy.resolve(formsOutput), YamlIO.dumpPlain(YamlIO.fromAny(forms)))
            assertTrue("getHeading()" in render(copy, "app-web-form", mapOf("form" to "JFORM-register-todo")))
            assertTrue("th:field=\"*{heading}\"" in render(copy, "app-design-preview"))
        } finally { copy.toFile().deleteRecursively() }
    }

    @Test
    fun `不正なCSS値と未対応の方式では確定を止める`() {
        val sources = originals()
        for ((key, value) in listOf("colors" to mapOf("primary" to "red; } body { display: none"), "implementation" to "unknown")) {
            val store = InMemoryDocumentStore(sources)
            // 画面デザイン台帳は、詳細設計の全体の方針指定（policies.yaml）のセクション theme（その中の theme が、テーマの値）
            val input = raw(sources.getValue(themeInput)).toMutableMap()
            val section = (input.getValue("theme") as Map<*, *>).toMutableMap()
            val theme = (section.getValue("theme") as Map<*, *>).toMutableMap()
            theme[key] = if (key == "colors") (theme[key] as Map<*, *>).toMutableMap().also { it["primary"] = (value as Map<*, *>)["primary"] } else value
            section["theme"] = theme
            input["theme"] = section
            put(store, themeInput, input)
            val plan = Generators.plan(WorkspaceSession(store), setOf("application-theme"))
            assertTrue(plan.errors.isNotEmpty(), key)
            assertTrue(plan.transaction.operations.isEmpty())
        }
    }

    /**
     * Form は ID 付きレコード（FRM-）。クラス名のオーバーライド（inputs/decisions.yaml）は、画面コンポーネントと入力のレコードに適用され、
     * Form のプログラム設計（クラス名とバリデーションメッセージのキー）・Controller の設計・Web のプログラム設計まで届く。
     * 存在しない対象と、変更できない属性では、生成が止まる。
     */
    @Test
    fun `Form のクラス名のオーバーライドは Form と Controller のプログラム設計まで届き 誤りは確定前に止める`() {
        val decisions = "design/detail/inputs/decisions.yaml"
        fun decided(line: String) = Files.readString(sample.resolve(decisions)).replace("decisions: []", "decisions:\n  - $line\n")
        val sources = originals()
        val store = InMemoryDocumentStore(sources)
        store.write(DocumentId(decisions), decided("{id: DDEC-901, target: FRM-complete-todo, set: {class: FinishTodoForm}, reason: 検証}"))
        val plan = Generators.plan(WorkspaceSession(store), setOf("application-web"))
        assertEquals(emptyList(), plan.errors)
        fun output(file: String) = raw(plan.outputs.single { it.document.value == file }.text)
        val page = output("design/detail/final/screen-designs/operations/complete-todo.yaml")
        assertEquals(listOf("FRM-complete-todo", "FinishTodoForm"), (page["form"] as Map<*, *>).let { listOf(it["id"], it["class"]) })
        assertEquals(listOf(listOf("DDEC-901")), rows(page, "decisions").map { it["by"] })
        val forms = output(formsOutput)
        val form = rows(forms, "forms").single { it["source"] == "FRM-complete-todo" }
        assertEquals(listOf("FinishTodoForm", "finishTodoForm"), listOf(form["className"], form["beanName"]))
        val keys = rows(forms, "validationMessages").map { it["key"].toString() }
        assertTrue(keys.any { it.startsWith("validation.NotNull.finishTodoForm.") } && keys.none { ".completeTodoForm." in it }, "バリデーションメッセージのキーは、Form のクラス名から組み立てる")
        // Controller のレコードは Form を ID で参照する（クラス名はコピーしない）。変更後のクラス名は、Web のプログラム設計に出る
        val operation = rows(output("design/detail/final/controllers/todo.yaml"), "operations").single { it["operation"] == "ACT-complete-todo" }
        assertEquals("FRM-complete-todo", operation["form"])
        val web = plan.outputs.single { it.document.value == "design/program/final/application-web.yaml" }.text
        assertTrue("FinishTodoForm" in web && "CompleteTodoForm" !in web)
        // 無い対象は、画面コンポーネントの変換定義（$compose）が止める。
        // Form では置き換えられない属性（name）は、入力のスキーマの条件（set-fits-form）が、入力バリデーションで先に止める
        for ((line, stopper) in listOf(
            "{id: DDEC-902, target: FRM-nothing, set: {class: OtherForm}, reason: 検証}" to "detail-pages-operations",
            "{id: DDEC-903, target: FRM-complete-todo, set: {name: other}, reason: 検証}" to "detail-document-input-gate")) {
            val wrong = InMemoryDocumentStore(sources)
            wrong.write(DocumentId(decisions), decided(line))
            val stopped = Generators.plan(WorkspaceSession(wrong), setOf("detail-pages-operations"))
            assertTrue(stopped.errors.any { it.startsWith(stopper) && "FRM-" in it }, "$line: ${stopped.errors}")
            assertTrue(stopped.transaction.operations.isEmpty())
        }
    }

    @Test
    fun `入力を持つ全操作とネストを生成し未知の検査やメッセージ不足を拒否する`() {
        val saved = raw(Files.readString(sample.resolve(formsOutput)))
        val forms = rows(saved, "forms")
        assertEquals(15, forms.size)
        // 編集の入力のネストは「値を削除する」だけ（コメント一覧の行は、追加・編集・削除の操作へ移った）
        assertEquals(listOf("EditTodoClear"), rows(forms.single { it["className"] == "EditTodoForm" }, "classes").map { it["name"] })
        val sources = originals().mapValues { (file, text) -> if ("/final/" in file) YamlIO.dumpPlain(YamlIO.fromAny(raw(text))) else text }
        for (change in listOf("valid", "unknown", "message", "type", "limit")) {
            val store = InMemoryDocumentStore(sources)
            val definition = raw(Files.readString(sample.resolve(TodosSysdevFiles.definition(sample, "transforms", "application-web-forms")))).toMutableMap()
            definition["id"] = "web-forms-probe"
            definition["dependsOn"] = emptyList<String>()
            definition["output"] = "probe/forms.yaml"
            put(store, ".yde/transforms/design/program/web-forms-probe.yaml", definition)
            val file = "design/detail/final/screen-designs/operations/register-todo.yaml"
            val document = raw(sources.getValue(file)).toMutableMap()
            val form = (document["form"] as Map<*, *>).toMutableMap()
            form["fields"] = rows(form, "fields").map { field -> field.toMutableMap().also {
                // メッセージ定義に無い検査（詳細の形式の検査）を追加すると、バリデーションメッセージが不足する
                if (change == "message" && it["name"] == "details") it["validations"] = listOf(mapOf("name" to "Pattern", "regexp" to "^a$"))
                if (it["name"] == "title") {
                    if (change == "unknown") it["validations"] = listOf(mapOf("name" to "UnknownCheck"))
                    if (change == "type") it["type"] = "Long"
                    if (change == "limit") it["validations"] = listOf(mapOf("name" to "Size", "max" to "invalid"))
                }
            } }
            document["form"] = form
            put(store, file, document)
            val plan = Generators.plan(WorkspaceSession(store), setOf("web-forms-probe"))
            if (change == "valid") {
                assertEquals(emptyList(), plan.errors)
                assertEquals(15, rows(raw(plan.outputs.single().text), "forms").size)
            } else {
                assertTrue(plan.errors.isNotEmpty(), change)
                assertTrue(plan.transaction.operations.isEmpty(), change)
            }
        }
    }
}
