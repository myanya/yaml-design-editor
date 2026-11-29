package dev.toros.yde.app.core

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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** 設計書をまたいだオーバーライドの伝達と、誤った入力を保存しない条件を実際の生成経路でチェックする。 */
class TodosSystemDocumentsTest {
    private val sample = Path.of("samples/todos-sysdev")
    private fun raw(text: String) = YamlIO.parseToRaw(text) as Map<*, *>
    private fun rows(value: Map<*, *>, key: String) = (value[key] as List<*>).map { it as Map<*, *> }
    private fun map(value: Map<*, *>, key: String) = value[key] as Map<*, *>

    @Test
    fun `設計用のコピーはアプリと表示状態を入力へ混ぜない`() {
        val original = Files.createTempDirectory("sysdev-inputs")
        val copied = Files.createTempDirectory("sysdev-copy")
        try {
            val included = listOf(".yde/workspace.yaml", ".yde/schemas/design/basic/sample.yaml", ".yde/reports/design/detail/ddl.sql", "design/basic/inputs/sample.yaml")
            val excluded = listOf(".yde/state/view.yaml", "app/src/main/resources/application.yaml", "app/build/classes/Sample.class", "app/.gradle/state.bin")
            for (name in included + excluded) {
                val target = original.resolve(name)
                Files.createDirectories(target.parent)
                Files.writeString(target, name)
            }
            TodosSysdevFiles.copy(original, copied)
            assertEquals(included.toSet(), TodosSysdevFiles.inputs(copied).map { copied.relativize(it).toString().replace('\\', '/') }.toSet())
            assertTrue(excluded.all { Files.notExists(copied.resolve(it)) })
        } finally {
            original.toFile().deleteRecursively()
            copied.toFile().deleteRecursively()
        }
    }

    @Test
    fun `ドキュメント形式で無くなった種類へのオーバーライドと指定と追加は確定前に止める`() {
        // 設計書はすべて ID 付きレコードになったので、文書へのオーバーライド・指定・追加の種類（kind）は 1 つも無い。基本設計には文書への入力のファイルが無い
        assertTrue(Files.notExists(sample.resolve("design/basic/inputs/documents")))
        for ((phase, kind, target) in listOf(Triple("detail", "screen-transitions", "todo-dashboard"), Triple("detail", "session-design", "session-design"), Triple("detail", "screen-flows", "todo"))) {
            val input = store()
            val corrections = "design/$phase/inputs/documents/corrections.yaml"
            val additions = "design/$phase/inputs/documents/additions.yaml"
            input.write(DocumentId(corrections), """
                inputId: INPUT-$phase-document-corrections
                corrections: [{id: SCOR-wrong, kind: $kind, target: DOC-$kind.$target, set: {name: 別の段階}, reason: 検証}]
                specifications: [{id: SSPC-wrong, kind: $kind, target: DOC-$kind.$target, rule: defaults, settings: {name: 別の段階}, reason: 検証}]
            """.trimIndent())
            input.write(DocumentId(additions), """
                inputId: INPUT-$phase-document-additions
                additions: [{id: SADD-wrong, kind: $kind, document: {id: extra}, reason: 検証}]
            """.trimIndent())
            val plan = Generators.plan(WorkspaceSession(input))
            val errors = plan.errors.joinToString("\n")
            assertTrue(corrections in errors && additions in errors, errors)
            assertTrue("corrections" in errors && "specifications" in errors && "additions" in errors && "kind" in errors, errors)
            assertTrue(plan.transaction.operations.isEmpty())
        }
    }

    @Test
    fun `ドキュメント形式の設計書と設計書別ダッシュボードは残っていない`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        // 設計書はすべて ID 付きレコード。designId を持つ確定文書と、文書の種類ごとのレビュー用ダッシュボード（design-review-*）は無い
        assertEquals(emptyList(), TodosSysdevFiles.documents(sample))
        assertEquals(emptyList(), views.dashboards.filter { it.id.startsWith("design-review-") }.map { it.id })
        assertTrue(ws.index.entries.keys.none { it.startsWith("DOC-") }, "DOC- の ID は残っていない")
        // 全体レビューのダッシュボードは、操作とエンティティの対応表だけを出す
        val review = views.dashboards.single { it.id == "system-review" }
        val result = Dashboards.resolve(review, LocalDate.of(2026, 11, 29), views, ws.index, ws::schemaFor, ws::treeOf)
        assertEquals(listOf("actions" to 15, "entities" to 4), result.sections.map { it.definition.id to it.rows.size })
        assertTrue(result.sections.all { it.error == null && it.pending.isEmpty() })
    }

    @Test
    fun `横断と個別のビューは確定文書を表示し 設計の型を業務の対応表へ混ぜない`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        fun shown(name: String, params: Map<String, Any?> = emptyMap()) = Views.resolve(
            assertNotNull(views.view(name)), ws.index, ws::treeOf, ws::schemaFor, params)
        fun cell(row: dev.toros.yde.semantic.VirtualRow, label: String) =
            row.cells.single { it.column.label == label }.value?.let(YamlIO::toAny)
        assertEquals(0, shown("system-document-list").size, "ドキュメント形式の設計書は無い")
        assertEquals(setOf("category", "tag", "todo", "todo-task"), shown("entity-trace").map { it.id }.toSet())
        assertEquals(15, shown("action-trace").size)
        val process = raw(Files.readString(sample.resolve("design/detail/final/processes/complete-todo.yaml")))
        val individual = shown("action-design-related", mapOf("source" to "complete-todo")).single()
        assertEquals(process["steps"], cell(individual, "steps"))
        assertEquals(listOf("PRC-complete-todo", "ACT-complete-todo"), listOf(process["id"], process["source"]), "処理フローは ID 付きレコードで、基本設計の操作を参照する")
        val detailed = raw(Files.readString(sample.resolve("design/detail/final/screen-designs/operations/complete-todo.yaml")))
        val screen = shown("screen-design-related", mapOf("source" to "complete-todo")).single()
        assertEquals(detailed["form"], cell(screen, "form"))
        assertEquals(detailed["input"], cell(screen, "input"))
        assertEquals(detailed["confirm"], cell(screen, "confirm"))
        assertEquals(listOf("PAGE-complete-todo", "SCR-complete-todo"), listOf(detailed["id"], detailed["source"]), "操作の画面コンポーネントと入力は ID 付きレコードで、基本設計の画面を参照する")
    }
    /** ワークスペースの入力のコピー。ドキュメントへのオーバーライド・追加の入力（種類が無いので、中身は空）は、空の内容にそろえる */
    private fun store(): InMemoryDocumentStore {
        val files = TodosSysdevFiles.inputs(sample).filter { it.toString().endsWith(".yaml") }
            .associate { sample.relativize(it).toString().replace('\\', '/') to Files.readString(it) }.toMutableMap()
        files["design/detail/inputs/documents/corrections.yaml"] = YamlIO.dumpPlain(YamlIO.fromAny(mapOf(
            "inputId" to "INPUT-detail-document-corrections", "corrections" to emptyList<Any>(), "specifications" to emptyList<Any>())))
        files["design/detail/inputs/documents/additions.yaml"] = YamlIO.dumpPlain(YamlIO.fromAny(mapOf(
            "inputId" to "INPUT-detail-document-additions", "additions" to emptyList<Any>())))
        return InMemoryDocumentStore(files)
    }

    @Test
    fun `物理名と呼出先と画面入力とメッセージとセッションのオーバーライドを後段へ渡す`() {
        val input = store()
        input.write(DocumentId("design/detail/inputs/tables/corrections.yaml"), """
            corrections:
              - {id: DCOR-901, target: TBL-todo, set: {name: todo_records}, reason: 物理名}
              - {id: DCOR-902, target: COL-todo.result, set: {name: completion_result}, reason: 物理名}
        """.trimIndent())
        // メッセージのテキストへの個別のオーバーライドは、基本設計のレコード（メッセージ MSG-）を ID で参照する
        input.write(DocumentId("design/basic/inputs/decisions.yaml"), """
            inputId: INPUT-basic-decisions
            decisions:
              - {id: BDEC-901, target: MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります（確認用）。}, reason: 文の見直し}
        """.trimIndent())
        // テーブルアクセスへの個別のオーバーライドは、詳細設計のレコード（グループ ACC-・メソッド MTH-）を ID で参照する
        input.write(DocumentId("design/detail/inputs/decisions.yaml"), """
            inputId: INPUT-detail-decisions
            decisions:
              - {id: DDEC-901, target: ACC-todo, set: {mapper: TodoStore}, reason: 保存先}
              - {id: DDEC-902, target: MTH-todo.completeTodo, set: {name: saveCompletion}, reason: 呼出名}
              - {id: DDEC-903, target: PRC-complete-todo, set: {serviceClass: CompletionService, serviceMethod: finish}, reason: 呼出名}
              - {id: DDEC-904, target: SES-token, set: {key: confirmationToken}, reason: セッションのキー}
              - {id: DDEC-905, target: CTL-todo, set: {class: TodoPageController}, reason: クラス名}
              - {id: DDEC-906, target: HDL-todo.completeTodoConfirm, set: {method: reviewCompletion}, reason: メソッド名}
        """.trimIndent())
        // 操作への個別のオーバーライドは、基本設計の「操作」の項目（操作 ACT-・入力 PRM-）を ID で参照する
        input.write(DocumentId("design/basic/inputs/operations/corrections.yaml"), """
            inputId: INPUT-basic-operation-corrections
            corrections:
              - {id: COR-901, target: ACT-cancel-todo, set: {label: TODOを取りやめる}, reason: 操作の名称}
              - {id: COR-902, target: PRM-cancel-todo.reason, set: {maxLength: 200}, reason: 入力の上限}
              - {id: COR-903, target: PRM-complete-todo.result, set: {maxLength: 123}, reason: 入力の上限}
        """.trimIndent())
        // 画面への個別のオーバーライドは、基本設計の「画面」の項目（画面 SCR-・絞り込み FLT-・セクションと表 SEC-・ボタン BTN-）を ID で参照する。
        // 置き換えられるのは名称・説明・URL・リクエストで、入力の制約は操作の入力（PRM-）に書く（画面と処理で検査がずれない）
        input.write(DocumentId("design/basic/inputs/screens/corrections.yaml"), """
            inputId: INPUT-basic-screen-corrections
            corrections:
              - {id: COR-911, target: SCR-todo-dashboard, set: {label: TODO 全体の確認, url: /overview}, reason: 一覧の名称}
              - {id: COR-912, target: SCR-complete-todo, set: {executeRequest: 'POST /todo/{id}/finish'}, reason: URL}
              - {id: COR-913, target: BTN-todo.complete-todo, set: {label: 完了}, reason: ボタンの名称}
        """.trimIndent())
        val plan = Generators.plan(WorkspaceSession(input))
        assertEquals(emptyList(), plan.errors)
        fun doc(path: String) = raw(plan.outputs.single { it.document.value == path }.text)
        val access = doc("design/detail/final/table-access/todo.yaml")
        val method = rows(access, "methods").single { it["id"] == "MTH-todo.completeTodo" }
        assertEquals(listOf("TodoStore", "saveCompletion"), listOf(access["mapper"], method["name"]), "名前のオーバーライドはレコードへ直接該当する")
        assertEquals("TBL-todo", method["table"], "テーブルは ID で参照する（名前をコピーしない）")
        assertEquals("COL-todo.result", rows(method, "set").single { it["item"] == "result" }["column"])
        val mapperSql = plan.outputs.single { it.document.value == "design/detail/final/application-access.yaml" }.text
        assertTrue("todo_records" in mapperSql && "completion_result" in mapperSql, "物理名のオーバーライドは、テーブルの項目から Mapper のプログラム設計へ届く")
        val process = doc("design/detail/final/processes/complete-todo.yaml")
        // ステップは、Mapper のメソッドとメッセージを ID で参照する（名前とテキストはコピーしない）。変更後の名前とテキストは、参照先のレコードと、下流のプログラム設計に出る
        assertEquals("MTH-todo.completeTodo", rows(process, "steps").first { it["step"] == "write" }["call"])
        assertEquals("MSG-complete-todo.no-open-task", rows(process, "steps").single { it["precondition"] == "PRE-complete-todo.no-open-task" }["message"])
        assertEquals(listOf<Any?>("CompletionService", "finish"), map(process, "service").let { listOf(it["class"], it["method"]) })
        val serviceBindings = plan.outputs.single { it.document.value == "design/detail/final/application-service-bindings.yaml" }.text
        val servicePrograms = plan.outputs.single { it.document.value == "design/detail/final/application-service-programs.yaml" }.text
        assertTrue("TodoStore.saveCompletion" in serviceBindings && "CompletionService" in servicePrograms, "名前のオーバーライドは、ID から解決して Service のプログラム設計へ届く")
        // Controller のレコードは、処理フロー・セッション属性・Form を ID で参照する（名前はコピーしない）。
        // Controller のクラス名とハンドラのメソッド名のオーバーライドは、レコードへ直接適用する（ID は変わらない）
        val controller = doc("design/detail/final/controllers/todo.yaml")
        assertEquals(listOf("CTL-todo", "ENT-todo", "TodoPageController"), listOf(controller["id"], controller["source"], controller["class"]))
        val handler = rows(controller, "operations").single { it["operation"] == "ACT-complete-todo" }
        assertEquals(listOf("PRC-complete-todo", "FRM-complete-todo", "ENT-todo"), listOf(handler["process"], handler["form"], handler["receiver"]))
        assertEquals(listOf("HDL-todo.completeTodoConfirm" to "reviewCompletion"), rows(handler, "handlers").filter { it["stage"] == "confirm" }.map { it["id"] to it["method"] })
        val execute = rows(handler, "handlers").last()
        assertEquals("POST /todo/{id}/finish", execute["request"])
        assertEquals(listOf("SES-token"), map(execute, "session")["reads"])
        assertEquals(setOf(listOf("DDEC-905"), listOf("DDEC-906")), rows(controller, "decisions").map { it["by"] }.toSet())
        // セッション属性のキーのオーバーライドは、属性のレコードへ直接適用する（ID は変わらない）。属性のレコードは、put／read するハンドラの一覧を持たない
        val session = doc("design/detail/final/session.yaml")
        val token = rows(session, "attributes").single { it["id"] == "SES-token" }
        assertEquals(listOf("confirmationToken", "token"), listOf(token["key"], token["role"]))
        assertTrue(rows(session, "attributes").none { it.containsKey("puts") || it.containsKey("reads") })
        // 変更後の名前は、ID から解決して Web のプログラム設計へ届く
        val web = plan.outputs.single { it.document.value == "design/detail/final/application-web.yaml" }.text
        assertEquals(emptyList(), listOf("CompletionService.finish", "TodoPageController", "handler: reviewCompletion", "- confirmationToken", "key: confirmationToken").filter { it !in web }, "変更後の名前とキーが、Web のプログラム設計に届く")
        assertTrue("TodoController" !in web && "completeTodoConfirm" !in web, "変更前の名前は残らない")
        val form = map(doc("design/detail/final/screen-designs/operations/complete-todo.yaml"), "form")
        val result = rows(form, "fields").single { it["name"] == "result" }
        assertEquals(123, rows(result, "validations").single { it["name"] == "Size" }["max"])
        val validation = rows(doc("design/basic/final/messages.yaml"), "messages").filter { it["input"] == "PRM-complete-todo.result" }
        assertTrue(validation.any { it["check"] == "length" && "123" in it["text"].toString() }, validation.toString())
        val formMessages = rows(doc("design/detail/final/application-web-forms.yaml"), "validationMessages").associate { it["key"] to it["text"] }
        assertTrue("123" in formMessages["validation.Size.completeTodoForm.result"].toString(), "入力バリデーションのキーは、Form のプログラム設計が組み立てる")
        // 画面の項目に該当して、適用したオーバーライドがレコードに残る。エラーメッセージは項目にコピーせず、前提を ID で参照する（文はメッセージ定義書が持つ）
        val screen = doc("design/basic/final/screens/complete-todo.yaml")
        assertEquals("POST /todo/{id}/finish", map(screen, "execute")["request"])
        assertEquals(listOf(listOf("COR-912")), rows(screen, "decisions").map { it["by"] })
        assertEquals("PRE-complete-todo.no-open-task", rows(map(screen, "execute"), "refusals").single { it["key"] == "complete-todo.no-open-task" }["precondition"])
        assertEquals(listOf("TODO 全体の確認", "/overview"), doc("design/basic/final/screens/todo-dashboard.yaml").let { listOf(it["label"], it["url"]) })
        // ボタンの名称は、この画面でだけ変わる（ほかの画面のボタンと、操作の名称は変わらない）
        assertEquals("完了", rows(doc("design/basic/final/screens/todo.yaml"), "buttons").single { it["id"] == "BTN-todo.complete-todo" }["label"])
        val resolvedScreens = doc("design/basic/composed/screens-resolved.yaml")
        fun resolvedRecord(kind: String, id: String) = rows(resolvedScreens, kind).map { map(it, "record") }.single { it["id"] == id }
        assertEquals("完了", rows(resolvedRecord("details", "todo"), "buttons").single { it["operation"] == "complete-todo" }["label"])
        assertEquals("TODOを完了する", rows(rows(resolvedRecord("lists", "todo-dashboard"), "sections").first(), "rowButtons").single { it["operation"] == "complete-todo" }["label"])
        // 詳細設計の画面設計書まで届く（詳細画面のそのボタンだけが変わり、操作の名称をコピーするほかの箇所は変わらない）
        val detailDesign = plan.outputs.single { it.document.value == "design/detail/final/screen-designs/details/todo.yaml" }.text
        assertTrue(Regex("""- operation: ACT-complete-todo\n\s+label: 完了\n""").containsMatchIn(detailDesign), "詳細画面のボタン")
        assertTrue("label: TODOを完了する" in detailDesign, "状態の履歴の操作の名称は変わらない")
        val listDesign = plan.outputs.single { it.document.value == "design/detail/final/screen-designs/lists/todo-dashboard.yaml" }.text
        assertTrue(Regex("""- operation: ACT-complete-todo\n\s+label: TODOを完了する\n""").containsMatchIn(listDesign), "一覧画面の行のボタンは変わらない")
        // 一覧画面はテンプレートのレコード（PAGE-）。画面（SCR-）を参照し、画面の名称と URL のオーバーライドが届く
        assertTrue("id: PAGE-todo-dashboard\nsource: SCR-todo-dashboard\n" in listDesign && "title: TODO 全体の確認\n" in listDesign && "action: GET /overview\n" in listDesign, listDesign.take(400))
        // 画面遷移のレコードは、画面を ID で参照するだけで、名称も URL もコピーしない
        val navigation = rows(doc("design/basic/final/transitions.yaml"), "transitions")
        assertTrue(navigation.any { it["from"] == "SCR-todo-dashboard" } && "TODO 全体の確認" !in navigation.toString() && "/overview" !in navigation.toString())
        // 操作への個別のオーバーライドは、項目に該当して、適用したオーバーライドがレコードに残り、詳細設計まで届く（詳細設計は操作を項目から読む）
        val operation = doc("design/basic/final/operations/cancel-todo.yaml")
        assertEquals("TODOを取りやめる", operation["label"])
        assertEquals(200, rows(operation, "inputs").single { it["id"] == "PRM-cancel-todo.reason" }["maxLength"])
        assertEquals(setOf(listOf("COR-901"), listOf("COR-902")), rows(operation, "decisions").map { it["by"] }.toSet())
        assertEquals("TODOを取りやめる", doc("design/detail/final/processes/cancel-todo.yaml")["label"])
        val cancelForm = map(doc("design/detail/final/screen-designs/operations/cancel-todo.yaml"), "form")
        assertEquals(200, rows(rows(cancelForm, "fields").single { it["name"] == "reason" }, "validations").single { it["name"] == "Size" }["max"])
        assertEquals("validated", doc("design/detail/composed/review.yaml")["status"])
        plan.outputs.forEach { input.write(it.document, it.text) }
        assertTrue(Generators.plan(WorkspaceSession(input)).upToDate, "オーバーライド後の二度目の生成は同じ結果になる")
    }

    @Test
    fun `存在しない対象と選択先と不正な型と識別子変更では前回の出力を保存したまま止まる`() {
        // ドキュメントへのオーバーライドは、種類が無いので書けない。Controller・ハンドラ・セッション属性へのオーバーライド（decisions.yaml）は、
        // 存在しない対象・スキーマに無いキー・対象に合わないキーで止まる
        val cases = listOf(
            "design/detail/inputs/documents/corrections.yaml" to "inputId: INPUT-detail-document-corrections\ncorrections: [{id: SCOR-test, kind: session-design, target: DOC-session-design.session-design, set: {name: 不明}, reason: 検証}]\nspecifications: []\n",
            "design/detail/inputs/decisions.yaml" to "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-test, target: SES-missing, set: {key: other}, reason: 検証}]\n",
            "design/detail/inputs/decisions.yaml" to "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-test, target: SES-token, set: {typo: 不明}, reason: 検証}]\n",
            "design/detail/inputs/decisions.yaml" to "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-test, target: SES-token, set: {class: Other}, reason: 検証}]\n",
            "design/detail/inputs/decisions.yaml" to "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-test, target: CTL-missing, set: {class: Other}, reason: 検証}]\n",
            "design/detail/inputs/decisions.yaml" to "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-test, target: HDL-todo.completeTodo, set: {class: Other}, reason: 検証}]\n",
            "design/detail/inputs/decisions.yaml" to "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-test, target: CTL-todo, set: {method: other}, reason: 検証}]\n",
        )
        for ((file, text) in cases) {
            val corrections = "$file: $text"
            val input = store()
            input.write(DocumentId(file), text)
            val id = DocumentId("design/detail/final/processes/complete-todo.yaml")
            val before = input.read(id)?.text
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(plan.errors.isNotEmpty(), corrections)
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            assertEquals(before, input.read(id)?.text)
        }
        // 操作の項目へのオーバーライド: 無い対象・入力以外の項目・書けないキー・識別する値・振る舞い・対象に合わないキーは、どれも止める
        val operationCases = listOf(
            "{id: COR-test, target: ACT-missing, set: {label: 不明}, reason: 検証}" to "ACT-missing",
            "{id: COR-test, target: PRM-complete-todo.missing, set: {maxLength: 5}, reason: 検証}" to "PRM-complete-todo.missing",
            "{id: COR-test, target: EFF-complete-todo.01, set: {label: 不明}, reason: 検証}" to "target",
            "{id: COR-test, target: ACT-complete-todo, set: {typo: 不明}, reason: 検証}" to "typo",
            "{id: COR-test, target: PRM-complete-todo.result, set: {key: other}, reason: 検証}" to "correction-keeps-identity",
            "{id: COR-test, target: ACT-complete-todo, set: {effects: []}, reason: 検証}" to "correction-keeps-behavior",
            "{id: COR-test, target: ACT-complete-todo, set: {maxLength: 5}, reason: 検証}" to "correction-fits-operation",
        )
        for ((correction, expected) in operationCases) {
            val input = store()
            input.write(DocumentId("design/basic/inputs/operations/corrections.yaml"), "inputId: INPUT-basic-operation-corrections\ncorrections: [$correction]\n")
            val id = DocumentId("design/detail/final/processes/complete-todo.yaml")
            val before = input.read(id)?.text
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(expected in plan.errors.joinToString("\n"), "$correction: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            assertEquals(before, input.read(id)?.text)
        }
        // 画面の項目へのオーバーライド: 無い対象・その対象では置き換えられない値・書けないキー（入力の制約など）は、どれも止める
        val screenCases = listOf(
            "{id: COR-test, target: BTN-missing, set: {label: 不明}, reason: 検証}" to "BTN-missing",
            "{id: COR-test, target: SCR-complete-todo, set: {url: /x}, reason: 検証}" to "url は、この対象では置き換えられません",
            "{id: COR-test, target: SCR-todo, set: {executeRequest: POST /x}, reason: 検証}" to "executeRequest は、この対象では置き換えられません",
            "{id: COR-test, target: SCR-start-todo, set: {backRequest: POST /x}, reason: 検証}" to "backRequest は、この対象では置き換えられません",
            "{id: COR-test, target: SCR-complete-todo.confirm, set: {label: 不明}, reason: 検証}" to "label は、この対象では置き換えられません",
            "{id: COR-test, target: BTN-todo.edit-todo, set: {request: GET /x}, reason: 検証}" to "correction-fits-part",
            "{id: COR-test, target: SCR-complete-todo.input, set: {maxLength: 3}, reason: 検証}" to "maxLength",
            "{id: COR-test, target: PRM-complete-todo.result, set: {label: 不明}, reason: 検証}" to "target",
        )
        for ((correction, expected) in screenCases) {
            val input = store()
            input.write(DocumentId("design/basic/inputs/screens/corrections.yaml"), "inputId: INPUT-basic-screen-corrections\ncorrections: [$correction]\n")
            val id = DocumentId("design/detail/final/processes/complete-todo.yaml")
            val before = input.read(id)?.text
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(expected in plan.errors.joinToString("\n"), "$correction: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            assertEquals(before, input.read(id)?.text)
        }
    }

    @Test
    fun `方式の指定は区分のエンティティに項目を追加し テーブルの列まで届く`() {
        fun entities(text: String) = rows(raw(text), "entities").associateBy { it["id"] }
        fun items(entity: Map<*, *>) = rows(entity, "items")
        // サンプルは、区分 CLS-transaction を対象に、同時更新を版で検出する方式（optimistic-lock）を指定している
        val final = entities(Files.readString(sample.resolve("design/basic/final/entities.yaml")))
        val version = items(final.getValue("ENT-todo")).single { it["id"] == "FLD-todo.version" }
        assertEquals("SPC-optimistic-lock", version["addedBy"])
        assertEquals(listOf("int", true, 0, "revision"), listOf(version["base"], version["required"], version["default"], version["auto"]))
        assertEquals(items(final.getValue("ENT-todo")).size.toString().padStart(2, '0'), version["seq"], "項番は最後")
        assertEquals(listOf("rule" to "SPC-optimistic-lock"), rows(version, "origins").map { it["kind"] to it["source"] })
        // 子エンティティ（親で守る）と、区分の違うエンティティには追加しない
        for (id in listOf("ENT-todo-task", "ENT-category", "ENT-tag")) assertTrue(items(final.getValue(id)).none { it["addedBy"] != null }, id.toString())
        val column = rows(raw(Files.readString(sample.resolve("design/detail/final/tables.yaml"))), "tables")
            .flatMap { rows(it, "columns") }.single { it["id"] == "COL-todo.version" }
        assertEquals(listOf("FLD-todo.version", "SQL-int"), listOf(column["source"], column["sqlType"]))
        // 対象エンティティがそのエンティティの操作には、読んだときの版を渡す入力・版が同じという前提・版を進める効果が追加される
        fun operation(id: String) = raw(Files.readString(sample.resolve("design/basic/final/operations/$id.yaml")))
        val complete = operation("complete-todo")
        val carried = rows(complete, "inputs").single { it["id"] == "PRM-complete-todo.version" }
        assertEquals(listOf(true, "SPC-optimistic-lock", mapOf("\$copy" to "version", "\$of" to "self")), listOf(carried["carried"], carried["addedBy"], carried["initial"]))
        val unchanged = rows(complete, "preconditions").single { it["id"] == "PRE-complete-todo.version-unchanged" }
        assertEquals(listOf(mapOf("of" to "t", "path" to "version", "equals" to "\$version")), map(unchanged, "rule")["where"])
        val advance = rows(complete, "effects").single { it["id"] == "EFF-complete-todo.version" }
        assertEquals(listOf("revision", "FLD-todo.version", null), listOf(advance["auto"], advance["item"], advance["value"]), "値の式は持たない（前の値の次）")
        // 対象エンティティが子エンティティ（作業項目）の操作は、親の TODO のバージョンを渡し、親の行でチェックし、親の項目を進める
        val finish = operation("todo-task.finish")
        assertEquals(mapOf("\$copy" to "version", "\$of" to "owner"), rows(finish, "inputs").single { it["id"] == "PRM-todo-task.finish.version" }["initial"])
        val ownerRule = map(rows(finish, "preconditions").single { it["id"] == "PRE-todo-task.finish.version-unchanged" }, "rule")
        assertEquals(listOf(mapOf("of" to "owner", "path" to "version", "equals" to "\$version")), ownerRule["where"])
        assertEquals("ENT-todo", rows(finish, "effects").single { it["id"] == "EFF-todo-task.finish.version" }["entity"])
        val finishSteps = rows(raw(Files.readString(sample.resolve("design/detail/final/processes/todo-task.finish.yaml"))), "steps")
        assertEquals(listOf("read", "read-owner"), finishSteps.take(2).map { it["step"] }, "対象エンティティを読んだ後に、親の行を読む")
        assertEquals("owner", finishSteps.single { it["precondition"] == "PRE-todo-task.finish.version-unchanged" }["checkMode"])
        // 登録（対象エンティティが無い）とマスタの操作には追加しない
        for (id in listOf("register-todo", "add-category")) {
            val other = operation(id)
            assertTrue(rows(other, "inputs").none { it["carried"] == true } && rows(other, "effects").none { it["auto"] == "revision" }, id)
        }
        // 画面設計書では、入力画面と確認画面の hidden 項目になり、入力欄と確認の表示には出ない
        val design = raw(Files.readString(sample.resolve("design/detail/final/screen-designs/operations/complete-todo.yaml")))
        assertTrue("label: 版" !in Files.readString(sample.resolve("design/detail/final/screen-designs/operations/complete-todo.yaml")))
        assertTrue(rows(map(design, "form"), "fields").any { it["item"] == "version" })
        // 入力画面の無い操作も、画面が引き継ぐ入力として持つ。読み元は操作の入力が持ち、参照元の形（参照解決済みの形）で carried になる（確認画面を出すときに読む）
        assertEquals(listOf("PRM-start-todo.version"), raw(Files.readString(sample.resolve("design/basic/final/screens/start-todo.yaml")))["hidden"])
        val startResolved = rows(raw(Files.readString(sample.resolve("design/basic/composed/screens-resolved.yaml"))), "operations").map { map(it, "record") }.single { it["id"] == "start-todo" }
        assertEquals(mapOf("version" to mapOf("\$copy" to "version", "\$of" to "self")), startResolved["carried"])
        // 業務モデルをコピーしたモデルには入らない（業務の画面の表示項目にならない）
        assertTrue("version" !in Files.readString(sample.resolve("design/basic/composed/documents/model.yaml")).lines().filter { it.trim().startsWith("key:") }.joinToString())
        // 指定を外すと、項目は出ない
        val corrections = "design/basic/inputs/entities/corrections.yaml"
        val without = store()
        val text = without.read(DocumentId(corrections))!!.text
        val start = text.indexOf("  # 全体の方針指定（方式）")
        assertTrue(start > 0, "サンプルの指定の位置")
        without.write(DocumentId(corrections), text.substring(0, start))
        val plan = Generators.plan(WorkspaceSession(without))
        assertEquals(emptyList(), plan.errors)
        val regenerated = entities(plan.outputs.single { it.document.value == "design/basic/final/entities.yaml" }.text)
        assertTrue(regenerated.values.flatMap(::items).none { it["key"] == "version" })
        // 接続していない方式は、確定の前に止める
        val unknown = store()
        unknown.write(DocumentId(corrections), text.replace("rule: optimistic-lock", "rule: audit-trail"))
        val stopped = Generators.plan(WorkspaceSession(unknown))
        assertTrue(stopped.errors.any { "specifications" in it }, stopped.errors.toString())
        assertTrue(stopped.transaction.operations.isEmpty())
    }

    @Test
    fun `別のダッシュボードからの画面遷移は その一覧画面のボタンとセクションの分だけ`() {
        val input = store()
        input.write(DocumentId(".yde/views/business/category-only.yaml"), """
            id: category-only
            name: カテゴリだけ
            kind: dashboard
            actions: [add-category]
            sections: [{id: categories, view: category-management}]
        """.trimIndent())
        val plan = Generators.plan(WorkspaceSession(input), setOf("basic-transitions"))
        assertEquals(emptyList(), plan.errors)
        val definition = raw(plan.outputs.single { it.document.value == "design/basic/final/transitions.yaml" }.text)
        val added = rows(definition, "transitions").filter { it["from"] == "SCR-category-only" }
        assertEquals(setOf("row-link" to "SCR-category", "button" to "SCR-add-category.input"), added.map { it["trigger"] to it["to"] }.toSet())
        assertEquals(setOf("NAV-category-only.categories.link", "NAV-category-only.add-category"), added.map { it["id"] }.toSet())
        // 追加したダッシュボードにも、一覧画面の Controller のレコードが作られる（表示のハンドラが、画面とテンプレートを ID で参照する）
        val controllers = Generators.plan(WorkspaceSession(input), setOf("detail-controllers"))
        assertEquals(emptyList(), controllers.errors)
        val controller = raw(controllers.outputs.single { it.document.value == "design/detail/final/controllers/dashboards/category-only.yaml" }.text)
        assertEquals(listOf("CTL-category-only", "SCR-category-only", "list", "CategoryOnlyController"), listOf(controller["id"], controller["source"], controller["kind"], controller["class"]))
        assertEquals(listOf(listOf("HDL-category-only.show", "SCR-category-only", "PAGE-category-only")), rows(controller, "handlers").map { listOf(it["id"], it["screen"], it["page"]) })
    }
}
