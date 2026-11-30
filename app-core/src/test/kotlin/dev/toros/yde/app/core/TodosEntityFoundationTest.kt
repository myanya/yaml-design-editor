package dev.toros.yde.app.core

import dev.toros.yde.semantic.VirtualRow
import dev.toros.yde.workspace.ChangeSetValidation
import dev.toros.yde.workspace.FileSystemDocumentStore
import dev.toros.yde.workspace.Generators
import dev.toros.yde.workspace.WorkspaceSession
import dev.toros.yde.yaml.DefaultYamlCodec
import dev.toros.yde.yaml.YamlIO
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** エンティティ定義書は、生成物が最新なだけでなく、業務の値・項目固有の制限・オーバーライドを出力まで保持する。 */
class TodosEntityFoundationTest {
    private val root = Path.of("samples/todos-sysdev")
    private fun doc(dir: Path, name: String) = YamlIO.toAny(YamlIO.parseFirst(Files.readString(dir.resolve(name)))!!) as Map<*, *>
    private fun list(m: Map<*, *>, key: String) = (m[key] as List<*>).map { it as Map<*, *> }
    private var viewWorkspace: Workspace? = null
    private lateinit var views: Views.LoadResult
    private fun rows(ws: Workspace, name: String, entity: String? = null): List<VirtualRow> {
        if (viewWorkspace !== ws) {
            views = Views.load(ws.root, ws.schemas)
            viewWorkspace = ws
        }
        assertEquals(emptyList(), views.errors)
        return Views.resolve(assertNotNull(views.view(name)), ws.index, ws::treeOf, ws::schemaFor,
            entity?.let { mapOf("entity" to it) }.orEmpty())
    }
    private fun value(row: VirtualRow, label: String): Any? = row.cells.single { it.column.label == label }.value?.let(YamlIO::toAny)
    private fun generate(dir: Path) {
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        // 詳細だけ指定しても基本の生成を先に行い、その新しい値を同じ計画で読む。
        val plan = Generators.plan(session, setOf("detail-tables"))
        assertEquals(emptyList(), plan.errors)
        assertTrue(session.apply(plan.transaction).ok)
        assertTrue(session.save().ok)
        assertTrue(Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("detail-tables")).upToDate)
    }
    private fun copy(block: (Path) -> Unit) {
        val dir = Files.createTempDirectory("entity-foundation")
        try {
            TodosSysdevFiles.copy(root, dir)
            block(dir)
        } finally { dir.toFile().deleteRecursively() }
    }

    @Test
    fun `項目の根拠は 共通型と同じ値の明記も 継承と区別して残す`() = copy { dir ->
        val common = dir.resolve(".yde/schemas/business/common.yaml")
        val title = "      - key: title\n        label: タイトル\n        type: 一行の文\n"
        val original = Files.readString(common)
        assertTrue(title in original)
        // 共通型と同じ値を明記する。値の差から判別する方式ではこの指定が失われる。
        Files.writeString(common, original.replace(title, title + "        maxLength: 100\n"))
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        val plan = Generators.plan(session, setOf("basic-entities"))
        assertEquals(emptyList(), plan.errors)
        assertTrue(session.apply(plan.transaction).ok)
        assertTrue(session.save().ok)
        val todo = list(doc(dir, "design/basic/final/entities.yaml"), "entities").single { it["id"] == "ENT-todo" }
        val record = list(todo, "items").single { it["id"] == "FLD-todo.title" }
        assertEquals(100, record["maxLength"])
        // 根拠（origins）には、業務モデルの宣言を、明記（derived。原文の場所つき）と継承（inherited）に分けて残す
        val declarations = list(record, "origins").filter { it["value"] is Map<*, *> }
        val own = declarations.first { it["kind"] == "derived" }
        assertEquals(100, (own["value"] as Map<*, *>)["maxLength"])
        assertEquals(".yde/schemas/business/common.yaml", own["document"])
        assertEquals(listOf("definitions", "TODO一覧の行", "fields", 1), own["path"])
        assertTrue(declarations.any { it["kind"] == "inherited" && it["path"] == listOf("definitions", "一行の文") && (it["value"] as Map<*, *>)["maxLength"] == 100 })
        // 根拠の中の値は、確定項目の ID として索引に登録しない（同じ ID の出現は、レコードの 1 か所だけ）
        val fresh = WorkspaceSession(FileSystemDocumentStore(dir))
        assertEquals(listOf("design/basic/final/entities.yaml"), fresh.derived.semantic.ids.getValue("FLD-todo.title").map { it.document.value })
        assertTrue(Generators.plan(fresh, setOf("basic-entities")).upToDate)
    }

    @Test
    fun `違う型の名前から同じ ID ができても 1 つにまとめず 作る文書の検証で指摘する`() = copy { dir ->
        // alpha#beta.item と alpha.beta#item は、どちらも TYP-alpha.beta.item になる
        Files.writeString(dir.resolve(".yde/schemas/business/alpha.yaml"), "id: alpha\nkind: library\ndefinitions: {beta.item: {type: string}}\n")
        Files.writeString(dir.resolve(".yde/schemas/business/alpha-beta.yaml"), "id: alpha.beta\nkind: library\ndefinitions: {item: {type: string}}\n")
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        val plan = Generators.plan(session, setOf("basic-types"))
        // 生成の定義のエラーにはならない（削除した古い多段のパイプラインでは、変換定義の $compose が、重複として生成を止めていた）
        assertEquals(emptyList(), plan.errors)
        val output = plan.outputs.single { it.generator == "basic-types" }
        val duplicated = list(YamlIO.parseToRaw(output.text) as Map<*, *>, "types").filter { it["id"] == "TYP-alpha.beta.item" }
        assertEquals(setOf("alpha#beta.item", "alpha.beta#item"), duplicated.map { it["name"] }.toSet(), "2 つの型を、1 件にまとめない")
        // 作る文書の検証が、ID の重複をエラーにする（CLI の generate は、--allow-errors を付けなければ書かない）
        val issues = ChangeSetValidation.validate(session, mapOf(output.document to DefaultYamlCodec.parse(output.document, output.text))).values.flatten()
        assertTrue(issues.any { it.severity.name == "ERROR" && "TYP-alpha.beta.item" in it.message && "重複" in it.message }, issues.toString())
    }

    @Test
    fun `エンティティの個票は 概要と レビュー用の表を そのエンティティを根にして重ねる`() {
        val ws = Workspace.open(root)
        val catalog = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), catalog.errors)
        val entities = list(doc(root, "design/basic/final/entities.yaml"), "entities")
        for (entity in entities) {
            val id = entity["id"].toString()
            // 該当するのは確定項目のエンティティ（ENT-*）で、根は entities.yaml の中のその要素
            val (sheet, occurrence) = assertNotNull(catalog.elementViewFor(id, ws.index.occurrences(id)), id)
            assertEquals("entity-definition-sheet", sheet.id)
            assertEquals("design/basic/final/entities.yaml", occurrence.document.value)
            val sections = Views.resolveDocument(sheet, occurrence.document, ws.index, loader = ws::treeOf, schemaFor = ws::schemaFor, catalog = catalog, at = occurrence.path)
            assertEquals(
                listOf("概要", "項目", "操作と、書く項目", "項目 × 操作", "子要素 × 操作（C＝追加する・U＝変える・D＝削除する）", "子要素: {label}", "子要素: {label}"),
                sections.map { it.section.label },
            )
            sections.forEach { assertEquals(null, it.reason, "$id ${it.section.label}") }
            // 表はどれも、このエンティティの id を受け取る値にして解く
            sections.subList(1, 5).forEach { assertEquals(mapOf<String, Any?>("entity" to id), it.gridParams, it.section.label) }
            val items = list(entity, "items")
            assertEquals(items.map { it["id"] }, assertNotNull(sections[1].gridRows).map { it.id }, "項目は確定項目の順")
            assertEquals(list(entity, "operations").map { it["id"] }, assertNotNull(sections[2].gridRows).map { it.id })
            assertEquals(items.map { it["id"] }, assertNotNull(sections[3].gridRows).map { it.id })
            assertEquals(items.filter { it["base"] == "array" }.map { it["id"] }, assertNotNull(sections[4].gridRows).map { it.id }, "子要素は配列の項目")
            // 子要素ごとのグループ: 配列の中に項目を持つ子要素と、子がエンティティの子要素に分かれ、その子要素を根にして表を解く
            val inline = items.filter { (it["item"] as? Map<*, *>)?.get("fields") != null }
            val nested = items.filter { (it["item"] as? Map<*, *>)?.get("entity") != null }
            val inlineGroups = assertNotNull(sections[5].groups)
            assertEquals(inline.map { it["id"] }, inlineGroups.map { it.id })
            assertEquals(inline.map { "子要素: ${it["label"]}" }, inlineGroups.map { it.label })
            inlineGroups.forEach { g ->
                g.sections.forEach { assertEquals(mapOf<String, Any?>("field" to g.id), it.gridParams, "${g.id} ${it.section.label}") }
                val fields = list(inline.single { it["id"] == g.id }["item"] as Map<*, *>, "fields").map { it["id"] }
                g.sections.forEach { assertEquals(fields, assertNotNull(it.gridRows).map { r -> r.id }, "${g.id} ${it.section.label}") }
            }
            val nestedGroups = assertNotNull(sections[6].groups)
            assertEquals(nested.map { it["id"] }, nestedGroups.map { it.id })
            nestedGroups.forEach { g ->
                val child = (nested.single { it["id"] == g.id }["item"] as Map<*, *>)["entity"]
                g.sections.forEach { assertEquals(mapOf<String, Any?>("entity" to child), it.gridParams, "${g.id} ${it.section.label}") }
                val fields = list(entities.single { it["id"] == child }, "items").map { it["id"] }
                g.sections.forEach { assertEquals(fields, assertNotNull(it.gridRows).map { r -> r.id }, "${g.id} ${it.section.label}") }
            }
        }
        // TODO の個票には、コメント一覧・状態の履歴（配列の中の項目）と、作業項目（子のエンティティ）のグループが出る
        val todoSheet = assertNotNull(catalog.elementViewFor("ENT-todo", ws.index.occurrences("ENT-todo")))
        val todoSections = Views.resolveDocument(todoSheet.first, todoSheet.second.document, ws.index, loader = ws::treeOf, schemaFor = ws::schemaFor, catalog = catalog, at = todoSheet.second.path)
        assertEquals(listOf("子要素: コメント一覧", "子要素: 状態の履歴"), todoSections[5].groups?.map { it.label })
        assertEquals(listOf("子要素: 作業項目"), todoSections[6].groups?.map { it.label })
        // レビュー用の表は、値を読みやすい言葉に直すだけ（型は名前・必須は ●・書く項目は名称）
        val title = rows(ws, "entity-definition-review-items", "ENT-todo").single { it.id == "FLD-todo.title" }
        assertEquals("一行の文", value(title, "型"))
        assertEquals("●", value(title, "必須"))
        assertEquals("100 文字まで", value(title, "文字数"))
        val tags = rows(ws, "entity-definition-review-items", "ENT-todo").single { it.id == "FLD-todo.tags" }
        assertEquals("タグ参照 の並び", value(tags, "型"))
        assertEquals(listOf("タグ"), value(tags, "参照先"))
        val comment = rows(ws, "entity-definition-review-operations", "ENT-todo").single { it.id == "OPS-todo.add-todo-comment" }
        assertEquals("更新", value(comment, "作成・更新"))
        assertEquals(setOf("コメント一覧", "更新日"), (value(comment, "書く項目") as List<*>).toSet())
        assertEquals(listOf("コメント一覧", "コメント一覧"), rows(ws, "entity-definition-review-nested", "ENT-todo").take(2).map { value(it, "親の項目") })
        // 文書ビューとしては entities.yaml に当たらない（編集画面のビューのタブには出ない）
        assertEquals(null, catalog.docViewFor("design/basic/final/entities.yaml", "basic-entity-list")?.takeIf { it.id == "entity-definition-sheet" })
    }

    @Test
    fun `子要素への作用は 業務モデルの追加する 入れ替える 削除するから導き 子要素ごとの表は確定項目と一致する`() {
        val ws = Workspace.open(root)
        val entities = list(doc(root, "design/basic/final/entities.yaml"), "entities")
        val todo = entities.single { it["id"] == "ENT-todo" }
        fun write(action: String, item: String) = list(list(todo, "operations").single { it["action"] == action }, "writes").single { it["item"] == "FLD-todo.$item" }
        // 追加する（insert）＝C と、そのとき書く子の項目
        assertEquals(listOf("C"), write("add-todo-comment", "comments")["element"])
        assertEquals(listOf("FLD-todo.comments.item.date", "FLD-todo.comments.item.body"), write("add-todo-comment", "comments")["elementItems"])
        // 状態の履歴は操作ごとに書く項目が違う（中断だけが再開予定日を書く）
        assertEquals(listOf("date", "action", "to"), (write("register-todo", "history")["elementItems"] as List<*>).map { it.toString().substringAfterLast('.') })
        assertTrue("FLD-todo.history.item.resume_on" in write("suspend-todo", "history")["elementItems"] as List<*>)
        assertTrue("FLD-todo.history.item.resume_on" !in write("resume-todo", "history")["elementItems"] as List<*>)
        // インデックスで指定した 1 件の書き換え＝U（書く項目だけ）、1 件の削除＝D（子要素のすべての項目）
        assertEquals(listOf("U"), write("edit-todo-comment", "comments")["element"])
        assertEquals(listOf("FLD-todo.comments.item.date", "FLD-todo.comments.item.body"), write("edit-todo-comment", "comments")["elementItems"])
        assertEquals(listOf("D"), write("delete-todo-comment", "comments")["element"])
        assertEquals(listOf("FLD-todo.comments.item.date", "FLD-todo.comments.item.body"), write("delete-todo-comment", "comments")["elementItems"])
        // 「TODOを編集する」はコメントを書かない（コメントは追加・編集・削除の操作で変える）
        assertEquals(emptyList(), list(list(todo, "operations").single { it["action"] == "edit-todo" }, "writes").filter { it["item"] == "FLD-todo.comments" })
        // 丸ごと入れ替える（set）と削除する（delete）＝C・U・D。子に項目の無い並び（タグ）は項目を持たない
        assertEquals(listOf("C", "U", "D"), write("edit-todo", "tags")["element"])
        assertEquals(null, write("edit-todo", "tags")["elementItems"])
        // 作るときに値を入れる並び（タグ）は C。空で作る並び（コメント一覧）と、並びでない項目には付かない
        assertEquals(listOf("C"), write("register-todo", "tags")["element"])
        assertEquals(null, write("register-todo", "comments")["element"])
        assertEquals(null, write("register-todo", "title")["element"])
        // 子のエンティティ: 追加するのは親の並びへの C、子の中への作用（済にする）は親から見て U
        assertEquals(listOf("C") to listOf("FLD-todo-task.id", "FLD-todo-task.title", "FLD-todo-task.done"),
            write("add-todo-task", "tasks").let { it["element"] to it["elementItems"] })
        assertEquals(listOf("U") to listOf("FLD-todo-task.done"), write("todo-task.finish", "tasks").let { it["element"] to it["elementItems"] })
        assertEquals("U", write("todo-task.finish", "tasks")["crud"])

        // 子要素 × 操作: 行は配列の項目、セルは確定項目の element のまま
        val children = rows(ws, "entity-definition-children", "ENT-todo")
        assertEquals(listOf("FLD-todo.tags", "FLD-todo.tasks", "FLD-todo.comments", "FLD-todo.history"), children.map { it.id })
        for (operation in list(todo, "operations")) for (row in children) {
            val expected = list(operation, "writes").singleOrNull { it["item"] == row.id }?.get("element") as? List<*>
            assertEquals(expected.orEmpty(), value(row, operation["label"].toString()), "${row.id} × ${operation["label"]}")
        }
        assertEquals(listOf("U"), value(children.single { it.id == "FLD-todo.tasks" }, "作業項目を済にする"))
        assertEquals(listOf("U"), value(children.single { it.id == "FLD-todo.comments" }, "コメントを編集する"))
        assertEquals(listOf("D"), value(children.single { it.id == "FLD-todo.comments" }, "コメントを削除する"))
        assertEquals(emptyList<Any>(), value(children.single { it.id == "FLD-todo.comments" }, "TODOを編集する"))
        assertEquals(listOf("C", "U", "D"), value(children.single { it.id == "FLD-todo.tags" }, "TODOを編集する"))

        // 子要素の 項目 × 操作: 列はその子要素に触る操作だけ。セルは、その項目を書く操作の element
        fun childRows(name: String, field: String) = Views.resolve(assertNotNull(views.view(name)), ws.index, ws::treeOf, ws::schemaFor, mapOf("field" to field))
        val history = childRows("entity-definition-child-crud", "FLD-todo.history")
        assertEquals(
            listOf("項番", "項目", "名称", "TODOを登録する", "TODOに着手する", "TODOを中断する", "TODOを再開する", "TODOを完了する", "TODOを中止する"),
            history.first().cells.map { it.column.label },
        )
        val resumeOn = history.single { it.id == "FLD-todo.history.item.resume_on" }
        assertEquals(listOf("C"), value(resumeOn, "TODOを中断する"))
        assertEquals(emptyList<Any>(), value(resumeOn, "TODOを再開する"))
        assertEquals(emptyList<Any>(), value(history.single { it.id == "FLD-todo.history.item.from" }, "TODOを登録する"), "登録には前の状態が無い")
        val comments = childRows("entity-definition-child-crud", "FLD-todo.comments")
        assertEquals(listOf("TODOにコメントを追加する", "コメントを編集する", "コメントを削除する"), comments.first().cells.drop(3).map { it.column.label })
        comments.forEach {
            assertEquals(listOf("C"), value(it, "TODOにコメントを追加する"))
            assertEquals(listOf("U"), value(it, "コメントを編集する"))
            assertEquals(listOf("D"), value(it, "コメントを削除する"))
        }
        // 子要素の項目の表は、その子要素の項目だけ（一緒くたにしない）
        assertEquals(listOf("日付", "コメント本文"), childRows("entity-definition-child-items", "FLD-todo.comments").map { value(it, "名称") })
        assertEquals(6, childRows("entity-definition-child-items", "FLD-todo.history").size)
    }

    @Test
    fun `全項目の基底と C U 表は生成原本と一致し 書込の無い項目も残る`() {
        val ws = Workspace.open(root)
        val entities = list(doc(root, "design/basic/final/entities.yaml"), "entities")
        var writes = 0
        for (entity in entities) {
            val id = entity["id"].toString()
            val items = list(entity, "items")
            val shown = rows(ws, "entity-definition-items", id)
            val crud = rows(ws, "entity-definition-crud", id)
            assertEquals(items.map { it["id"] }, shown.map { it.id })
            assertEquals(shown.map { it.id }, crud.map { it.id })
            for (item in items) assertEquals(assertNotNull(item["base"]), value(shown.single { it.id == item["id"] }, "基底の種類"))
            for (operation in list(entity, "operations")) {
                val expected = list(operation, "writes").associate { it["item"] to it["crud"] }
                writes += expected.size
                for (row in crud) assertEquals(expected[row.id]?.let { listOf(it) }.orEmpty(), value(row, operation["label"].toString()))
            }
            assertEquals(listOf("項番", "項目", "名称") + list(entity, "operations").map { it["label"] }, crud.first().cells.map { it.column.label })
        }
        // C/U の書込は 56 個（子のエンティティの中への作用＝作業項目を済にする → TODO の作業項目を U、を含む。
        // コメントの編集と削除は、TODO のコメント一覧と更新日を書く）
        assertEquals(58, writes)
        val todo = rows(ws, "entity-definition-items", "ENT-todo")
        assertEquals(listOf("ENT-tag"), value(todo.single { it.id == "FLD-todo.tags" }, "要素の参照先"))
        assertEquals("ENT-todo-task", value(todo.single { it.id == "FLD-todo.tasks" }, "要素のエンティティ"))
        assertEquals(5, (value(todo.single { it.id == "FLD-todo.status" }, "選択肢") as List<*>).size)
    }

    @Test
    fun `項目固有の制限と共通型を分けて保持し オーバーライドは参照と詳細生成にも届く`() = copy { dir ->
        val common = dir.resolve(".yde/schemas/business/common.yaml")
        val title = "      - key: title\n        label: タイトル\n        type: 一行の文\n"
        val original = Files.readString(common)
        assertTrue(title in original)
        Files.writeString(common, original.replace(title, title + "        maxLength: 40\n")
            .replace("- { key: body, label: コメント本文, type: text, required: true }", "- { key: body, label: コメント本文, type: text, maxLength: 55, required: true }"))
        generate(dir)
        val types = list(doc(dir, "design/basic/final/types.yaml"), "types").associateBy { it["id"] }
        assertEquals(100, types.getValue("TYP-common.一行の文")["maxLength"])
        assertEquals(true, types.getValue("TYP-text")["multiline"])
        assertEquals(55, list(types.getValue("TYP-common.コメント"), "fields").single { it["key"] == "body" }["maxLength"])
        assertEquals("40", value(rows(Workspace.open(dir), "entity-definition-items", "ENT-todo").single { it.id == "FLD-todo.title" }, "最大文字数").toString())
        // この試験のオーバーライドを別文書で追加する。型（TYP-）の制約と、項目の型の変更は、オーバーライドでは受け付けない（業務モデルを直す）。
        // 項目の値の制約・名称と、エンティティの名称は、レコードへ直接適用する
        Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), """
            corrections:
              - { id: COR-102, target: FLD-todo.title, set: { maxLength: 30, label: 修正した名称 }, reason: この項目の例外 }
              - { id: COR-104, target: FLD-todo.tags, set: { unique: false }, reason: 索引への反映を確認 }
              - { id: COR-105, target: FLD-todo.summary, set: { default: '' }, reason: 空文字の初期値を確認 }
              - { id: COR-107, target: ENT-todo, set: { label: 改訂TODO }, reason: 概要と明細の名前を確認 }
        """.trimIndent() + "\n")
        generate(dir)
        val ws = Workspace.open(dir)
        val shown = rows(ws, "entity-definition-items", "ENT-todo")
        val titleRow = shown.single { it.id == "FLD-todo.title" }
        assertEquals("30", value(titleRow, "最大文字数").toString())
        assertEquals("修正した名称", value(titleRow, "名称"))
        assertTrue((value(titleRow, "根拠") as List<*>).any { (it as Map<*, *>)["source"] == "COR-102" })
        assertEquals("100", value(rows(ws, "entity-definition-items", "ENT-category").single { it.id == "FLD-category.name" }, "最大文字数").toString(), "ほかの項目と型は変わらない")
        assertEquals(100, list(doc(dir, "design/basic/final/types.yaml"), "types").single { it["id"] == "TYP-common.一行の文" }["maxLength"])
        val tables = list(doc(dir, "design/detail/final/tables.yaml"), "tables").associateBy { it["name"] }
        assertEquals(30, list(tables.getValue("todo"), "columns").single { it["name"] == "title" }["maxLength"], "テーブルのカラムまで反映される")
        assertTrue(list(tables.getValue("todo_tags"), "indexes").none { it["unique"] == true })
        val ddl = Reports.run(assertNotNull(Reports.load(dir).report("ddl")), emptyMap(), Views.load(dir, ws.schemas), ws.index, ws::treeOf, ws::schemaFor).text
        assertTrue("title VARCHAR(30) NOT NULL" in ddl, ddl)
        assertTrue("name VARCHAR(100) NOT NULL" in ddl, ddl)
        assertTrue("summary VARCHAR(100) DEFAULT '' NOT NULL" in ddl, ddl)
        assertTrue("-- 改訂TODO（トランザクション）" in ddl, ddl)
        val rawTitle = list(list(doc(dir, "design/basic/final/entities.yaml"), "entities").single { it["id"] == "ENT-todo" }, "items").single { it["key"] == "title" }
        assertEquals(30, rawTitle["maxLength"], "保存する確定項目とビューは同じオーバーライド後の値")
        assertEquals("present", (rawTitle["attributeStates"] as Map<*, *>)["maxLength"])
        assertTrue("maxLength: 40" in Files.readString(common), "業務モデルの原文は変更しない")
        val cross = rows(ws, "entity-definition-items").single { it.id == titleRow.id }
        assertEquals(value(titleRow, "最大文字数"), value(cross, "最大文字数"))
        assertEquals(rawTitle["maxLength"].toString(), value(cross, "最大文字数").toString())
    }

    @Test
    fun `区分の追加と指定とオーバーライドを確定して 既存ビューと詳細生成で共有する`() = copy { dir ->
        Files.writeString(dir.resolve("design/basic/inputs/entities/additions-test.yaml"), """
            additions:
              - id: ADD-900
                kind: class
                reason: レビュー用の区分
                class: {designId: CLS-review, name: review, label: 確認中}
        """.trimIndent() + "\n")
        val input = dir.resolve("design/basic/inputs/entities/corrections.yaml")
        Files.writeString(input, Files.readString(input).replace("entityClass: CLS-transaction", "entityClass: CLS-review"))
        Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), """
            corrections:
              - {id: COR-900, target: CLS-review, set: {label: レビュー対象, description: 確認するデータ}, reason: 区分の名称と説明}
        """.trimIndent() + "\n")
        generate(dir)
        val ws = Workspace.open(dir)
        assertEquals("レビュー対象", value(rows(ws, "entity-definition-summary", "ENT-todo").single(), "区分"))
        val finalClass = list(doc(dir, "design/basic/final/classes.yaml"), "classes").single { it["id"] == "CLS-review" }
        assertEquals("レビュー対象", finalClass["label"])
        assertEquals("確認するデータ", finalClass["description"])
        assertEquals(setOf("ADD-900", "COR-900"), list(finalClass, "origins").map { it["source"] }.toSet())
        val ddl = Reports.run(assertNotNull(Reports.load(dir).report("ddl")), emptyMap(), Views.load(dir, ws.schemas), ws.index, ws::treeOf, ws::schemaFor).text
        assertTrue("-- TODO（レビュー対象）" in ddl, ddl)
    }

    @Test
    fun `受け付けない入力と消えた対象は 確定の検証を通らない部分生成でも止まり 前回の生成物も変更しない`() = copy { dir ->
        // detail-tables の依存先に basic-final（確定の後の検証）は入らない。入力エラーは、入力バリデーションと、適用する変換定義が止める
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        val selected = Generators.plan(session, setOf("detail-tables"))
        assertEquals(emptyList(), selected.errors)
        assertTrue(selected.outputs.none { it.generator == "basic-final" }, "basic-final は、型・区分・エンティティの依存先ではない")
        val cases = listOf(
            "corrections: [{id: COR-900, target: ENT-missing, set: {label: 無い対象}, reason: 検査}]" to listOf("basic-entities", "変更対象「ENT-missing」"),
            "corrections: [{id: COR-900, target: FLD-todo.missing, set: {maxLength: 10}, reason: 検査}]" to listOf("basic-entities", "変更対象「FLD-todo.missing」"),
            "corrections: [{id: COR-900, target: ENT-todo, set: {unknown: true}, reason: 検査}]" to listOf("basic-document-input-gate", "COR-900", "未対応の属性"),
            "corrections: [{id: COR-900, target: TYP-common.一行の文, set: {maxLength: 200}, reason: 検査}]" to listOf("basic-document-input-gate", "COR-900", "型（TYP-）の制約と説明は", "業務モデル"),
            "corrections: [{id: COR-900, target: FLD-common.コメント.body, set: {maxLength: 55}, reason: 検査}]" to listOf("basic-types", "COR-900", "型の中の項目は、型の定義の一部です", "業務モデル"),
            "corrections: [{id: COR-900, target: FLD-todo.category, set: {type: TYP-common.タグ参照}, reason: 検査}]" to listOf("basic-document-input-gate", "COR-900", "項目の型（参照先・基底の種類・選択肢）の変更は", "業務モデル"),
            "corrections: [{id: COR-900, target: FLD-todo.title, set: {maxLength: 200}, reason: 検査}]" to listOf("basic-entities", "COR-900", "業務モデルの maxLength: 100 より緩い"),
            "corrections: [{id: COR-900, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: COR-901, target: FLD-todo.title, set: {maxLength: 80}, reason: B}]" to listOf("basic-entities", "「FLD-todo.title」の maxLength に異なる個別指定"),
            "specifications: [{id: SPC-900, target: ENT-todo, rule: unknown, reason: 検査}]" to listOf("basic-document-input-gate", "SPC-900", "対応していない方式"),
            "specifications: [{id: SPC-900, target: CLS-missing, rule: optimistic-lock, settings: {key: version, label: 版}, reason: 検査}]" to listOf("basic-classes", "変更対象「CLS-missing」"),
            // 同時更新の版（optimistic-lock）の対象は区分。エンティティや、存在しない項目を対象にした指定は、入力バリデーションで止まる
            "specifications: [{id: SPC-900, target: ENT-category, rule: optimistic-lock, settings: {key: version, label: 版}, reason: 検査}]" to listOf("basic-document-input-gate", "SPC-900", "同時更新の版（optimistic-lock）の対象は、区分（CLS-）です"),
            "specifications: [{id: SPC-900, target: FLD-nothing.x, rule: optimistic-lock, settings: {key: version, label: 版}, reason: 検査}]" to listOf("basic-document-input-gate", "SPC-900", "同時更新の版（optimistic-lock）の対象は、区分（CLS-）です"),
            // 方式に必須の設定が無い指定
            "specifications: [{id: SPC-900, target: CLS-master, rule: optimistic-lock, reason: 検査}]" to listOf("basic-document-input-gate", "SPC-900", "設定 settings.key（追加する版の項目のキー）がありません", "設定 settings.label（追加する版の項目の名称）がありません"),
            "specifications: [{id: SPC-900, target: CLS-master, rule: optimistic-lock, settings: {key: version}, reason: 検査}]" to listOf("basic-document-input-gate", "SPC-900", "設定 settings.label（追加する版の項目の名称）がありません"),
            "specifications: [{id: SPC-900, target: ENT-todo, rule: entity-class, reason: 検査}]" to listOf("basic-document-input-gate", "SPC-900", "設定 settings.entityClass（割り当てる区分の ID）がありません"),
            // オーバーライドで割り当てた区分が、作っていない区分
            "corrections: [{id: COR-900, target: ENT-todo, set: {entityClass: CLS-nothing}, reason: 検査}]" to listOf("basic-entities", "変更対象「CLS-nothing」", "COR-900"),
        )
        val before = Files.readString(dir.resolve("design/basic/final/entities.yaml"))
        for ((input, expected) in cases) {
            Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), "$input\n")
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("detail-tables"))
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$input: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty())
            assertEquals(before, Files.readString(dir.resolve("design/basic/final/entities.yaml")))
        }
        Files.delete(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"))
        // 作っていない区分の割当
        val input = dir.resolve("design/basic/inputs/entities/corrections.yaml")
        val original = Files.readString(input)
        Files.writeString(input, original.replace("entityClass: CLS-transaction", "entityClass: CLS-missing"))
        val unassigned = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("detail-tables"))
        assertTrue(unassigned.errors.any { "basic-entities" in it && "変更対象「CLS-missing」" in it }, unassigned.errors.toString())
        Files.writeString(input, original)
        val additions = listOf(
            "{id: ADD-900, kind: class, class: {designId: CLS-duplicate, name: master, label: 重複}, reason: 同じ名前の追加}" to listOf("basic-classes", "キー「master」が重複"),
            "{id: ADD-900, kind: field, field: {designId: FLD-todo.extra, key: extra, owner: ENT-todo}, reason: 項目の追加}" to listOf("basic-document-input-gate", "ADD-900", "未対応の追加"),
        )
        for ((addition, expected) in additions) {
            Files.writeString(dir.resolve("design/basic/inputs/entities/additions-test.yaml"), "additions:\n  - $addition\n")
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-entities"))
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$addition: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty())
        }
    }

    @Test
    fun `型と区分とエンティティは 業務モデルと人が書く入力だけを読み 中間ファイルを読まない`() {
        val session = WorkspaceSession(FileSystemDocumentStore(root))
        val definitions = Generators.definitions(session).first.associateBy { it.id }
        fun closure(id: String): Set<String> = definitions.getValue(id).dependsOn.flatMap { closure(it) + it }.toSet()
        assertEquals(setOf("basic-document-input-gate"), closure("basic-types"))
        assertEquals(setOf("basic-document-input-gate"), closure("basic-classes"))
        assertEquals(setOf("basic-document-input-gate", "basic-types", "basic-classes"), closure("basic-entities"))
        assertEquals(setOf("basic-document-input-gate", "basic-types", "basic-classes", "basic-entities"), closure("basic-final"), "確定の後に検証する（3 本は basic-final に依存しない）")
        for (id in listOf("basic-types", "basic-classes", "basic-entities", "basic-final", "basic-document-input-gate")) {
            val text = Files.readString(root.resolve(TodosSysdevFiles.definition(root, "transforms", id)))
            val views = Regex("""\${'$'}view: (\S+)""").findAll(text).map { it.groupValues[1] }.toSet() +
                (if (definitions.getValue(id).uses.isEmpty()) emptySet() else Regex("""\${'$'}view: (\S+)""")
                    .findAll(Files.readString(root.resolve(TodosSysdevFiles.definition(root, "transforms", "lib-basic-values")))).map { it.groupValues[1] }.toSet())
            // 読むビューは、人が書く入力（COR-・SPC-・ADD- ほか）と、確定したレコード（ENT-・TYP-・CLS-）だけ
            val allowed = setOf("basic-description-corrections-input", "basic-specifications-input", "basic-additions-input", "system-classes-input",
                "basic-model-entities", "basic-model-types", "basic-operation-corrections", "basic-screen-corrections", "basic-decisions")
            assertTrue(allowed.containsAll(views), "$id: ${views - allowed}")
        }
        // 系譜: 型とエンティティは、業務モデルの型・エンティティ・操作を直接読む。区分と検証は、業務モデルを読まない
        val lineage = Generators.lineage(session).associateBy { it["id"] }
        fun concepts(id: String) = (lineage.getValue(id)["concepts"] as List<*>).map { it.toString().substringBefore(".") }.toSet()
        assertEquals(setOf("types", "entities"), concepts("basic-types"))
        assertEquals(setOf("entities", "actions"), concepts("basic-entities"))
        assertEquals(emptySet(), concepts("basic-classes"))
        assertEquals(emptySet(), concepts("basic-final"))
        assertEquals(listOf("basic-values"), lineage.getValue("basic-types")["uses"])
        assertEquals(listOf("basic-values"), lineage.getValue("basic-entities")["uses"])
        // 確定の後の検証までの部分生成の計画は、この 5 本だけ（中間ファイルを作る定義は無い）
        val plan = Generators.plan(session, setOf("basic-final"))
        assertEquals(emptyList(), plan.errors)
        assertEquals(setOf("basic-document-input-gate", "basic-types", "basic-classes", "basic-entities", "basic-final"), plan.outputs.map { it.generator }.toSet())
        // 古い多段のパイプラインの中間ファイル（derived/ と、composed/ の候補・変更の記録・解決し直した業務モデル）は無い
        assertTrue(Files.notExists(root.resolve("design/basic/derived")))
        assertEquals(listOf("documents", "final.yaml"), Files.list(root.resolve("design/basic/composed")).use { paths -> paths.map { it.fileName.toString() }.sorted().toList() })
        // 確定値の検証結果は、検証したファイルの一覧だけを持つ（レコードのコピーを持たない）
        val checked = doc(root, "design/basic/composed/final.yaml")
        assertEquals(setOf("id", "status", "validated"), checked.keys)
        assertEquals(listOf("design/basic/final/entities.yaml", "design/basic/final/types.yaml", "design/basic/final/classes.yaml"), checked["validated"])
    }
}
