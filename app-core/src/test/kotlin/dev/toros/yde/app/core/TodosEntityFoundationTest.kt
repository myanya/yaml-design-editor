package dev.toros.yde.app.core

import dev.toros.yde.semantic.VirtualRow
import dev.toros.yde.workspace.FileSystemDocumentStore
import dev.toros.yde.workspace.Generators
import dev.toros.yde.workspace.WorkspaceSession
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
        val todo = doc(dir, TodosSysdevFiles.entityFile("todo"))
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
        assertEquals(listOf(TodosSysdevFiles.entityFile("todo")), fresh.derived.semantic.ids.getValue("FLD-todo.title").map { it.document.value })
        assertTrue(Generators.plan(fresh, setOf("basic-entities")).upToDate)
    }

    @Test
    fun `違う名前から同じ ID ができる業務モデルは 生成の定義のエラーで止まる`() {
        // 設計項目の ID は、業務モデルの名前から機械的に作る。同じ ID のレコードを 2 つ作らず、ID と、重なった場所を示して止める
        // （削除した古い多段のパイプラインでは、変換定義の $compose が、重複として生成を止めていた）
        fun stopped(schemas: Map<String, String>, target: String, vararg expected: String) = copy { dir ->
            schemas.forEach { (name, text) -> Files.writeString(dir.resolve(".yde/schemas/business/$name.yaml"), text) }
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf(target))
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$schemas: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty())
        }
        fun entity(fields: String, definitions: String = "") = "id: extra\nkind: document\nmatch: extra/*.yaml\nentity: {type: extra, defines: true}\n$definitions" +
            "root:\n  type: object\n  fields:\n    - {key: id, type: id}\n$fields"
        // 型: alpha#beta.item と alpha.beta#item は、どちらも TYP-alpha.beta.item になる
        stopped(mapOf("alpha" to "id: alpha\nkind: library\ndefinitions: {beta.item: {type: string}}\n", "alpha-beta" to "id: alpha.beta\nkind: library\ndefinitions: {item: {type: string}}\n"),
            "basic-types", "basic-types: ID「TYP-alpha.beta.item」のレコードが、2 つ以上できます", "型 alpha#beta.item", "型 alpha.beta#item", "業務モデル（.yde/schemas/business）のスキーマ・型・項目の名前を変えて")
        // 型の中の項目: 項目 a.b と、object の項目 a の子 b は、どちらも FLD-alpha.shape.a.b になる
        stopped(mapOf("alpha" to "id: alpha\nkind: library\ndefinitions: {shape: {type: object, fields: [{key: a.b, type: string}, {key: a, type: object, fields: [{key: b, type: string}]}]}}\n"),
            "basic-types", "basic-types: ID「FLD-alpha.shape.a.b」のレコードが、2 つ以上できます", "型 alpha#shape（TYP-alpha.shape の項目 a.b）", "型 alpha#shape（FLD-alpha.shape.a の項目 b）")
        // 型の中の項目と、エンティティの項目: スキーマ extra の型 part の項目 note と、エンティティ型 extra の項目 part の子 note は、どちらも FLD-extra.part.note になる。
        // 確定の後の検証（basic-final）を通らない部分生成でも止まる
        stopped(mapOf("extra" to entity("    - {key: part, type: part}\n", "definitions:\n  part:\n    type: object\n    fields:\n      - {key: note, type: string}\n")),
            "detail-tables", "basic-entities: ID「FLD-extra.part.note」のレコードが、2 つ以上できます", "エンティティ extra（FLD-extra.part の項目 note）", "型 extra#part（TYP-extra.part の項目 note）")
        // エンティティの中: object の項目 x の子 y と、キー x.y の項目は、どちらも FLD-extra.x.y になる
        stopped(mapOf("extra" to entity("    - {key: x, type: object, fields: [{key: y, type: string}]}\n    - {key: x.y, type: string}\n")),
            "detail-tables", "basic-entities: ID「FLD-extra.x.y」のレコードが、2 つ以上できます", "エンティティ extra（FLD-extra.x の項目 y）", "エンティティ extra（ENT-extra の項目 x.y）")
        // 名前を変えて ID が重ならなければ、通る
        copy { dir ->
            Files.writeString(dir.resolve(".yde/schemas/business/extra.yaml"),
                entity("    - {key: other, type: part}\n    - {key: x, type: object, fields: [{key: y, type: string}]}\n", "definitions:\n  part:\n    type: object\n    fields:\n      - {key: note, type: string}\n"))
            assertEquals(emptyList(), Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-entities")).errors)
        }
    }

    @Test
    fun `エンティティの個票は 概要と レビュー用の表を そのエンティティを根にして重ねる`() {
        val ws = Workspace.open(root)
        val catalog = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), catalog.errors)
        val entities = TodosSysdevFiles.entities(root)
        for (entity in entities) {
            val id = entity["id"].toString()
            // 該当するのは確定項目のエンティティ（ENT-*）で、根は、そのエンティティのファイル（1 エンティティ 1 ファイル）の根
            val (sheet, occurrence) = assertNotNull(catalog.elementViewFor(id, ws.index.occurrences(id)), id)
            assertEquals("entity-definition-sheet", sheet.id)
            assertEquals(TodosSysdevFiles.entityFile(entity["source"].toString()), occurrence.document.value)
            assertEquals(emptyList(), occurrence.path)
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
        // 文書ビューとしては、エンティティのファイルに当たらない（編集画面のビューのタブには出ない。個票は、要素（ENT-）から開く）
        assertEquals(null, catalog.docViewFor(TodosSysdevFiles.entityFile("todo"), "basic-entity-list")?.takeIf { it.id == "entity-definition-sheet" })
    }

    @Test
    fun `子要素への作用は 業務モデルの追加する 入れ替える 削除するから導き 子要素ごとの表は確定項目と一致する`() {
        val ws = Workspace.open(root)
        val entities = TodosSysdevFiles.entities(root)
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
        val entities = TodosSysdevFiles.entities(root)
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
    fun `エンティティで絞らないときも 項目と操作はエンティティの seq の順から文書の中の順で並ぶ`() {
        val ws = Workspace.open(root)
        // レコードの seq の順（業務モデルでの並び順）。エンティティのファイルの名前の順（category・tag・todo-task・todo）とは違う
        val entities = TodosSysdevFiles.entities(root)
        assertEquals(listOf("ENT-category", "ENT-tag", "ENT-todo", "ENT-todo-task"), entities.map { it["id"] })
        val items = entities.flatMap { list(it, "items") }
        val operations = entities.flatMap { list(it, "operations") }
        // 項目・操作を行にするビュー: エンティティの seq の順 → レコードの中の順（ビューの order のソートキーの配列。1 つ目のソートキーが親のエンティティの seq）
        for (view in listOf("entity-definition-items", "entity-definition-review-items", "entity-definition-crud")) {
            assertEquals(items.map { it["id"] }, rows(ws, view).map { it.id }, view)
        }
        for (view in listOf("entity-definition-operations", "entity-definition-review-operations")) {
            assertEquals(operations.map { it["id"] }, rows(ws, view).map { it.id }, view)
        }
        assertEquals(items.filter { it["base"] == "array" }.map { it["id"] }, rows(ws, "entity-definition-children").map { it.id })
        // 操作の列（columns の each.rows の order）も同じ順
        val labels = operations.map { it["label"] }
        assertEquals(listOf("項番", "項目", "名称") + labels, rows(ws, "entity-definition-crud").first().cells.map { it.column.label })
        assertEquals(listOf("項番", "子要素") + labels, rows(ws, "entity-definition-children").first().cells.map { it.column.label })
        // 生成用のビュー: 行は確定項目一覧の項目（FLD-）のすべて（配列の要素・ネストした項目の中の項目も含む）で、
        // エンティティの seq の順にグループになり、レコードの直下の項目はレコードの中の順
        val fields = rows(ws, "basic-model-fields")
        assertEquals(
            ws.index.entries.filter { (id, occurrences) -> id.startsWith("FLD-") && occurrences.any { it.schemaId == "basic-entity-list" } }.keys,
            fields.map { it.id }.toSet(),
        )
        assertEquals(fields.size, fields.map { it.id }.distinct().size, "項目 1 つが 1 行")
        val owners = fields.map { it.bindings?.get("e") }
        assertEquals(entities.map { it["id"] }, owners.filterIndexed { i, owner -> i == 0 || owners[i - 1] != owner })
        assertEquals(items.map { it["id"] }, fields.map { it.id }.filter { id -> items.any { it["id"] == id } })
    }

    @Test
    fun `操作の入力と効果は 操作の seq の順から文書の中の順で並び 子要素のビューはエンティティの seq の順のまま`() {
        val ws = Workspace.open(root)
        // 操作のレコードは 1 件 1 ファイル。seq の順（業務モデルでの並び順）は、ファイルの名前の順（add-category・add-tag・add-todo-comment …）とは違う
        val operations = Files.list(root.resolve("design/basic/final/operations")).use { paths ->
            paths.filter { it.toString().endsWith(".yaml") }.map { doc(root, root.relativize(it).toString()) }.toList()
        }.sortedBy { it["seq"].toString() }
        assertEquals("ACT-add-category", operations.first()["id"])
        assertTrue(operations.map { it["id"].toString() } != operations.map { it["id"].toString() }.sorted(), "seq の順とファイルの名前の順が同じなら、このテストは順を確かめられません")
        assertEquals(operations.flatMap { list(it, "inputs") }.map { it["id"] }, rows(ws, "operation-definition-inputs").map { it.id })
        assertEquals(operations.flatMap { list(it, "effects") }.map { it["id"] }, rows(ws, "operation-definition-effects").map { it.id })
        // 子要素（配列の項目の中の項目）のビュー: エンティティの seq の順 → 文書の中の順。行は、エンティティの直下の配列の項目の、要素の中の項目
        val entities = TodosSysdevFiles.entities(root)
        val nested = entities.flatMap { entity ->
            list(entity, "items").flatMap { item -> ((item["item"] as? Map<*, *>)?.get("fields") as? List<*>).orEmpty().map { (it as Map<*, *>)["id"] } }
        }
        assertTrue(nested.isNotEmpty())
        for (view in listOf("entity-definition-review-nested", "entity-definition-child-items", "entity-definition-child-crud")) {
            assertEquals(nested, rows(ws, view).map { it.id }, view)
        }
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
        val rawTitle = list(doc(dir, TodosSysdevFiles.entityFile("todo")), "items").single { it["key"] == "title" }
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
            "corrections: [{id: COR-900, target: FLD-todo.category, set: {type: TYP-common.タグ参照}, reason: 検査}]" to listOf("basic-document-input-gate", "COR-900", "項目の型（参照先・基底の種類）の変更は", "業務モデル"),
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
            // オーバーライドで割り当てた区分が、作っていない区分。区分でない ID（エンティティ）も、作った区分に無いので止まる
            "corrections: [{id: COR-900, target: ENT-todo, set: {entityClass: CLS-nothing}, reason: 検査}]" to listOf("basic-entities", "変更対象「CLS-nothing」", "COR-900"),
            "corrections: [{id: COR-900, target: ENT-todo, set: {entityClass: ENT-tag}, reason: 検査}]" to listOf("basic-entities", "変更対象「ENT-tag」", "COR-900"),
            // 空の名称
            "corrections: [{id: COR-900, target: FLD-todo.title, set: {label: ''}, reason: 検査}]" to listOf("basic-document-input-gate", "オーバーライド COR-900（対象 FLD-todo.title の label）が空です。名称（label）は、空にできません"),
            // 同じ ID の入力（入力ビューの行は ID ごとに 1 つなので、止めないと、片方だけが読まれる）
            "corrections: [{id: COR-900, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: COR-900, target: FLD-todo.summary, set: {maxLength: 50}, reason: B}]" to
                listOf("basic-document-input-gate: オーバーライド COR-900 が、2 か所にあります", "同じ ID の入力は、1 つだけが読まれ、残りは適用されません"),
            "specifications: [{id: SPC-optimistic-lock, target: CLS-master, rule: optimistic-lock, settings: {key: revision, label: 版}, reason: 検査}]" to
                listOf("basic-document-input-gate: 方式の指定 SPC-optimistic-lock が、2 か所にあります"),
            // 方式の指定の組み合わせ: 同じエンティティへの区分の割当の重複、同じ区分への版の重複（キーが違っても。どちらの指定からも、相手の ID を示す）
            "specifications: [{id: SPC-900, target: ENT-todo, rule: entity-class, settings: {entityClass: CLS-transaction}, reason: 検査}]" to
                listOf("basic-document-input-gate: 方式の指定 SPC-900（対象 ENT-todo・方式 entity-class）は、SPC-class-ENT-todo と同じエンティティへの区分の割当です"),
            "specifications: [{id: SPC-900, target: CLS-transaction, rule: optimistic-lock, settings: {key: version, label: 版}, reason: 検査}]" to
                listOf("basic-document-input-gate: 方式の指定 SPC-900（対象 CLS-transaction・方式 optimistic-lock）は、SPC-optimistic-lock と同じ区分に、版の項目を追加します。区分に追加する版の項目は 1 つなので、指定を 1 つにします"),
            "specifications: [{id: SPC-900, target: CLS-transaction, rule: optimistic-lock, settings: {key: rev, label: 改訂}, reason: 検査}]" to
                listOf("basic-document-input-gate: 方式の指定 SPC-optimistic-lock（対象 CLS-transaction・方式 optimistic-lock）は、SPC-900 と同じ区分に、版の項目を追加します。区分に追加する版の項目は 1 つなので、指定を 1 つにします"),
            // 版の項目のキーが、追加先のエンティティの項目と同じ
            "specifications: [{id: SPC-900, target: CLS-master, rule: optimistic-lock, settings: {key: name, label: 版}, reason: 検査}]" to
                listOf("basic-entities: 方式の指定 SPC-900（対象 CLS-master・方式 optimistic-lock）が追加する版の項目のキー「name」は、ENT-category の項目 FLD-category.name と同じです"),
            // 同時更新の版の未対応の設定
            "specifications: [{id: SPC-900, target: CLS-master, rule: optimistic-lock, settings: {key: revision, label: 版, start: 1}, reason: 検査}]" to
                listOf("basic-document-input-gate", "方式の指定 SPC-900 の設定 start", "同時更新の版（optimistic-lock）の設定は、key・label だけです"),
        )
        fun saved() = TodosSysdevFiles.entities(dir).map { it["source"].toString() }.associateWith { Files.readString(dir.resolve(TodosSysdevFiles.entityFile(it))) }
        val before = saved()
        for ((input, expected) in cases) {
            Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), "$input\n")
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("detail-tables"))
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$input: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty())
            assertEquals(before, saved())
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
            "{id: ADD-001, kind: class, class: {designId: CLS-review, name: review, label: 確認中}, reason: 同じ ID の追加}" to listOf("basic-document-input-gate: 追加 ADD-001 が、2 か所にあります"),
        )
        for ((addition, expected) in additions) {
            Files.writeString(dir.resolve("design/basic/inputs/entities/additions-test.yaml"), "additions:\n  - $addition\n")
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-entities"))
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$addition: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 別の区分に版を追加する指定は通る（組み合わせの検査は、同じ区分への版の重複と、エンティティの項目と同じキーだけを止める）
        Files.delete(dir.resolve("design/basic/inputs/entities/additions-test.yaml"))
        Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"),
            "specifications: [{id: SPC-900, target: CLS-master, rule: optimistic-lock, settings: {key: revision, label: 版}, reason: 検査}]\n")
        assertEquals(emptyList(), Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-entities")).errors)
    }

    @Test
    fun `エンティティ型を追加するとファイルを作って seq を振り直し 削除するとファイルを削除して元に戻す`() = copy { dir ->
        // エンティティのレコードは 1 エンティティ 1 ファイルで、並び順はレコードの seq（業務モデルでの並び順）が持つ。
        // 途中に入るエンティティ型（label は category の次）を追加すると、後ろのエンティティのファイルも、seq の 1 行が変わる
        fun saved() = Files.list(dir.resolve(TodosSysdevFiles.ENTITIES)).use { paths -> paths.toList().associate { it.fileName.toString() to Files.readString(it) } }
        fun seqOf(plan: dev.toros.yde.workspace.GenerationPlan) = plan.outputs.filter { it.generator == "basic-entities" }
            .map { YamlIO.parseToRaw(it.text) as Map<*, *> }.sortedBy { it["seq"].toString() }.map { it["seq"] to it["id"] }
        val before = saved()
        val types = Files.readString(dir.resolve("design/basic/final/types.yaml"))
        val schema = dir.resolve(".yde/schemas/business/label-list.yaml")
        Files.writeString(schema, """
            id: label-list
            name: ラベル一覧
            kind: document
            match: todos/label-list.yaml
            entity: {type: label, idType: common#カテゴリ番号, defines: true, owns: [name]}
            root:
              type: object
              fields:
                - key: labels
                  label: ラベル一覧
                  type: array
                  default: []
                  item:
                    type: object
                    label: ラベル
                    fields:
                      - {key: id, label: ID, type: common#カテゴリ番号, required: true}
                      - {key: name, label: ラベル名, type: common#一行の文, role: title, required: true}
        """.trimIndent() + "\n")
        val input = dir.resolve("design/basic/inputs/entities/corrections-test.yaml")
        Files.writeString(input, "specifications: [{id: SPC-class-ENT-label, target: ENT-label, rule: entity-class, settings: {entityClass: CLS-master}, reason: 検査}]\n")
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        val added = Generators.plan(session, setOf("basic-final"))
        assertEquals(emptyList(), added.errors)
        assertEquals(listOf(TodosSysdevFiles.entityFile("label")), added.created.map { it.value })
        assertEquals(emptyList(), added.deleted)
        assertEquals(listOf("01" to "ENT-category", "02" to "ENT-label", "03" to "ENT-tag", "04" to "ENT-todo", "05" to "ENT-todo-task"), seqOf(added))
        // 前のエンティティ（category）のファイルは変わらず、後ろの 3 本は作り直す
        val updated = added.updated.map { it.value }
        assertTrue(TodosSysdevFiles.entityFile("category") !in updated, updated.toString())
        assertTrue(updated.containsAll(listOf("tag", "todo", "todo-task").map(TodosSysdevFiles::entityFile)), updated.toString())
        assertTrue(session.apply(added.transaction).ok)
        assertTrue(session.save().ok)
        val after = saved()
        assertEquals(before.keys + "label.yaml", after.keys)
        assertEquals(before.getValue("category.yaml"), after.getValue("category.yaml"))
        // 後ろのエンティティのファイルの差分は、seq の 1 行だけ
        for ((name, from, to) in listOf(Triple("tag", "02", "03"), Triple("todo", "03", "04"), Triple("todo-task", "04", "05"))) {
            val (old, new) = before.getValue("$name.yaml").lines() to after.getValue("$name.yaml").lines()
            assertEquals(old.size, new.size, name)
            assertEquals(listOf("seq: '$from'" to "seq: '$to'"), old.zip(new).filter { it.first != it.second }, name)
        }
        // 検証したファイルの一覧（basic-final）も、seq の順
        val validated = (YamlIO.parseToRaw(Files.readString(dir.resolve("design/basic/composed/final.yaml"))) as Map<*, *>)["validated"] as List<*>
        assertEquals(listOf("category", "label", "tag", "todo", "todo-task").map(TodosSysdevFiles::entityFile), validated.take(5))
        // 業務モデルからエンティティ型を削除すると、そのファイルを削除し、seq を元に戻す計画になる
        Files.delete(schema)
        Files.delete(input)
        val fresh = WorkspaceSession(FileSystemDocumentStore(dir))
        val removed = Generators.plan(fresh, setOf("basic-final"))
        assertEquals(emptyList(), removed.errors)
        assertEquals(listOf(TodosSysdevFiles.entityFile("label")), removed.deleted.map { it.value })
        assertEquals(emptyList(), removed.created)
        assertEquals(listOf("01" to "ENT-category", "02" to "ENT-tag", "03" to "ENT-todo", "04" to "ENT-todo-task"), seqOf(removed))
        assertTrue(fresh.apply(removed.transaction).ok)
        assertTrue(fresh.save().ok)
        assertEquals(before, saved())
        assertEquals(types, Files.readString(dir.resolve("design/basic/final/types.yaml")))
        assertTrue(Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-final")).upToDate)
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
        // basic-entities が型（types）と状態（states）を読むのは、検査だけ（再帰する型の配列の unique のキーを、その型の項目と照合する。
        // 選択肢を絞るオーバーライドが、状態が使う値を外していないかを検査する）。レコードは、エンティティ型と操作から作る
        assertEquals(setOf("entities", "types", "states", "actions"), concepts("basic-entities"))
        assertEquals(emptySet(), concepts("basic-classes"))
        assertEquals(emptySet(), concepts("basic-final"))
        assertEquals(listOf("basic-values"), lineage.getValue("basic-types")["uses"])
        assertEquals(listOf("basic-values", "basic-choices", "basic-attributes"), lineage.getValue("basic-entities")["uses"])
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
        // エンティティは 1 エンティティ 1 ファイル。並びは seq（業務モデルでの並び順）で、ファイルの名前の順（todo-task が todo より先）ではない
        assertEquals(listOf("category", "tag", "todo", "todo-task").map(TodosSysdevFiles::entityFile) + listOf("design/basic/final/types.yaml", "design/basic/final/classes.yaml"), checked["validated"])
        assertEquals(listOf("01" to "ENT-category", "02" to "ENT-tag", "03" to "ENT-todo", "04" to "ENT-todo-task"), TodosSysdevFiles.entities(root).map { it["seq"] to it["id"] })
        assertTrue(Files.notExists(root.resolve("design/basic/final/entities.yaml")), "全エンティティの 1 ファイルは無い")
    }
}
