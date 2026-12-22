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
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** 設計のレコードへのオーバーライドが下流の段へ反映されることと、誤った入力では書き込まないことを、実際の生成経路でチェックする。 */
class TodosSystemDocumentsTest {
    private val sample = Path.of("samples/todos-sysdev")
    private fun raw(text: String) = YamlIO.parseToRaw(text) as Map<*, *>
    private fun rows(value: Map<*, *>, key: String) = (value[key] as List<*>).map { it as Map<*, *> }
    private fun map(value: Map<*, *>, key: String) = value[key] as Map<*, *>

    private companion object {
        /** 詳細設計の個別のオーバーライド（人が書く入力。レコードへのオーバーライド DDEC- と、索引の追加 IDX-）。 */
        const val DETAIL_DECISIONS = TodosSysdevFiles.DETAIL_DECISIONS

        /** 詳細設計の全体の方針指定（人が書く入力。方式の指定 DSPC-・画面のクラスの追加 DCSS-・型対応表 SQL-・Java の型対応・画面デザイン台帳）。 */
        const val DETAIL_POLICIES = TodosSysdevFiles.DETAIL_POLICIES
    }

    /** サンプルの索引の追加（セクション indexes）。個別のオーバーライドのファイルを先頭から書き直す試験が、後ろに付ける（セクションは省けない） */
    private val indexes: String get() = TodosSysdevFiles.detailIndexes(sample)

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
    fun `ドキュメント形式の設計書と設計書別ダッシュボードは残っていない`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        // 設計書はすべて ID 付きレコード。designId を持つ確定文書と、文書の種類ごとのレビュー用ダッシュボード（design-review-*）は無い
        assertEquals(emptyList(), TodosSysdevFiles.documents(sample))
        assertEquals(emptyList(), views.dashboards.filter { it.id.startsWith("design-review-") }.map { it.id })
        assertTrue(ws.index.entries.keys.none { it.startsWith("DOC-") }, "DOC- の ID は残っていない")
        // ドキュメントへのオーバーライド・指定・追加の入力（inputs/documents）と、その ID（SCOR-・SADD-・SSPC-）も無い。
        // 人が書く入力は、個別のオーバーライド（decisions.yaml）と、全体の方針指定（policies.yaml。方式の指定・クラスの追加など）
        assertTrue(Files.notExists(sample.resolve("design/basic/inputs/documents")) && Files.notExists(sample.resolve("design/detail/inputs/documents")))
        assertTrue(ws.index.entries.keys.none { it.startsWith("SCOR-") || it.startsWith("SADD-") || it.startsWith("SSPC-") })
        assertTrue(listOf("system-document-list", "system-document-content", "system-document-summary").all { views.view(it) == null })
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

    /**
     * 基本設計の入口は、ダッシュボード「【基本設計】○○定義一覧」（全件。入力なし）の 11 本。
     * ドメイン・エンティティ・アクション・画面・画面遷移・状態遷移・データ制約は、一覧の先頭の区画の行の ID を押すと、文書ビュー「【基本設計】○○定義書」（idPattern）が開く。
     * 画面遷移定義書はドメインごとの 1 枚で、ドメインの ID の既定の個票（ドメイン定義書）ではないので、区画の opens で名指しして開く。
     * どの一覧の区画も行が出て、定義書は、並べた表をその要素の分に絞る。
     */
    @Test
    fun `基本設計の定義一覧のダッシュボードは どの区画にも行が出て 先頭の行の ID から定義書の文書ビューが開く`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        val date = LocalDate.of(2026, 12, 10)
        fun resolve(id: String) = Dashboards.resolve(views.dashboards.single { it.id == id }, date, views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())

        val dashboards = views.dashboards.filter { it.id.startsWith("basic-review-") }.associateBy { it.id }
        val lists = listOf("domain", "entity", "action", "screen", "transition", "error", "message", "rule", "query", "type", "state").map { "basic-review-$it-list" }
        assertEquals(lists.toSet(), dashboards.keys)
        assertTrue(dashboards.values.all { it.name.startsWith("【基本設計】") && it.name.endsWith("定義一覧") && it.inputs.isEmpty() }, "名前は【基本設計】○○定義一覧で、入力を持たない")
        // どの区画も、誤りなく行が出る
        val resolved = lists.associateWith { resolve(it) }
        resolved.forEach { (id, result) ->
            assertTrue(result.sections.all { it.error == null && it.pending.isEmpty() && it.rows.isNotEmpty() },
                "$id: " + result.sections.filter { it.error != null || it.rows.isEmpty() }.map { it.definition.id to it.error })
        }

        // 一覧の先頭の区画の行の ID に、定義書の文書ビューが当たる（業務詳細で ID を押すと開く 1 枚）
        val sheets = mapOf(
            "basic-review-domain-list" to "basic-review-domain-sheet",
            "basic-review-entity-list" to "entity-definition-sheet",
            "basic-review-action-list" to "basic-review-action-sheet",
            "basic-review-screen-list" to "basic-review-screen-sheet",
            "basic-review-transition-list" to "basic-review-transition-sheet",
            "basic-review-state-list" to "basic-review-state-sheet",
            "basic-review-rule-list" to "basic-review-rule-sheet",
            "basic-review-query-list" to "basic-review-query-sheet",
        )
        for ((list, sheet) in sheets) {
            assertEquals("【基本設計】" + views.dashboards.single { it.id == list }.name.removePrefix("【基本設計】").removeSuffix("一覧") + "書", assertNotNull(views.docView(sheet)).name)
            val first = resolved.getValue(list).sections.first()
            first.rows.forEach { row ->
                assertEquals(sheet, views.elementViewFor(row.id, ws.index.occurrences(row.id), first.definition.opens)?.first?.id, "$list ${row.id}")
            }
        }
        // 個票の無い種類の一覧の行には、定義書は当たらない
        (lists - sheets.keys).forEach { list ->
            val first = resolved.getValue(list).sections.first().rows.first().id
            assertEquals(null, views.elementViewFor(first, ws.index.occurrences(first)), "$list $first")
        }

        // 定義書の表（区画の名前 → 行の ID）
        fun sheet(id: String, named: String? = null): Map<String, List<String>> {
            val (view, occurrence) = assertNotNull(views.elementViewFor(id, ws.index.occurrences(id), named), id)
            val sections = Views.resolveDocument(view, occurrence.document, ws.index, loader = ws::treeOf, schemaFor = ws::schemaFor, catalog = views, at = occurrence.path)
            sections.forEach { assertEquals(null, it.reason, "$id ${it.section.label}") }
            return sections.filter { it.gridRows != null }.associate { it.section.label.orEmpty() to assertNotNull(it.gridRows).map { r -> r.id } }
        }
        // ドメイン定義書: ドメインに入るエンティティから、関連・状態遷移・アクション・データ制約をたどる
        val domain = sheet("DOM-todo")
        assertEquals(listOf("ENT-category", "ENT-tag", "ENT-todo", "ENT-todo-task"), domain["エンティティ"])
        assertEquals(listOf("FLD-todo.category", "FLD-todo.tags", "FLD-todo.follows"), domain["関連（このドメインからの参照）"])
        assertEquals(emptyList(), domain["関連（ほかのドメインからの参照）"])
        assertEquals(6, domain.getValue("状態遷移").size)
        assertEquals(15, domain.getValue("アクション").size)
        assertEquals(16, domain.getValue("データ制約").size)
        // アクション定義書: 概要・状態遷移はその操作の 1 行、入力パラメータ・前提条件・データ更新・エラーケースはその操作の分。確認用の表も同じ行
        val action = sheet("ACT-complete-todo")
        assertEquals(
            listOf("概要", "状態遷移", "入力パラメータ", "前提条件", "データ更新", "データ制約チェック", "エラーケース",
                "確認用: 概要", "確認用: 入力パラメータ", "確認用: データ更新", "確認用: エラーケース"),
            action.keys.toList(),
        )
        assertEquals(listOf("ACT-complete-todo"), action["概要"])
        assertEquals(listOf("ACT-complete-todo"), action["状態遷移"])
        assertTrue(action.getValue("入力パラメータ").isNotEmpty() && action.getValue("入力パラメータ").all { it.startsWith("PRM-complete-todo.") })
        assertEquals(listOf("PRE-complete-todo.no-open-task", "PRE-complete-todo.version-unchanged"), action["前提条件"])
        assertTrue(action.getValue("データ更新").isNotEmpty() && action.getValue("データ更新").all { it.startsWith("EFF-complete-todo.") })
        assertEquals(5, action.getValue("データ制約チェック").size)
        assertTrue(action.getValue("エラーケース").isNotEmpty() && action.getValue("エラーケース").all { it.startsWith("ERR-complete-todo.") })
        listOf("概要", "入力パラメータ", "データ更新", "エラーケース").forEach { assertEquals(action[it], action["確認用: $it"], it) }
        assertEquals(emptyList(), sheet("ACT-add-tag")["状態遷移"], "状態を変えないアクションの状態遷移は空")
        // 画面定義書: セクションは画面種別ごとに違う（when）。アクション画面は、入力画面・確認画面（子画面）の行と、その項目と、そこからの遷移も出る。
        // 子画面の ID でも開き、その子画面の分だけになる
        val operationScreen = sheet("SCR-complete-todo")
        assertEquals(
            listOf("概要", "入力画面の入力項目", "確認画面の表示項目", "hidden 項目", "画面遷移", "確認用: 概要", "確認用: 画面遷移"),
            operationScreen.keys.toList(),
        )
        assertEquals(listOf("SCR-complete-todo", "SCR-complete-todo.input", "SCR-complete-todo.confirm"), operationScreen["概要"], "アクション画面 → 入力画面 → 確認画面の順")
        assertEquals(operationScreen["概要"], operationScreen["確認用: 概要"])
        assertEquals(listOf("PRM-complete-todo.date", "PRM-complete-todo.result"), operationScreen["入力画面の入力項目"])
        assertEquals(listOf("PRM-complete-todo.date", "PRM-complete-todo.result"), operationScreen["確認画面の表示項目"])
        assertEquals(listOf("PRM-complete-todo.version"), operationScreen["hidden 項目"])
        assertEquals(setOf("NAV-complete-todo.input.submit", "NAV-complete-todo.confirm.back", "NAV-complete-todo.confirm.execute"), operationScreen.getValue("画面遷移").toSet())
        assertTrue("確認画面の表示項目" !in sheet("SCR-delete-todo-comment"), "表示項目の無い確認画面は、セクションを出さない")
        val input = sheet("SCR-complete-todo.input")
        assertEquals(listOf("概要", "入力項目", "画面遷移", "確認用: 概要", "確認用: 画面遷移"), input.keys.toList())
        assertEquals(listOf("SCR-complete-todo.input"), input["概要"])
        assertEquals(listOf("NAV-complete-todo.input.submit"), input["画面遷移"])
        val detail = sheet("SCR-todo")
        assertEquals(
            listOf("概要", "表示項目", "テーブル", "ボタン", "画面遷移", "確認用: 概要", "確認用: セクションとテーブル", "確認用: ボタン", "確認用: 画面遷移"),
            detail.keys.toList(),
        )
        assertEquals(listOf("SCR-todo"), detail["概要"], "画面の ID の後ろに続く別の画面（SCR-todo-dashboard）は入らない")
        assertEquals(listOf("FLD-todo.id", "FLD-todo.title"), detail.getValue("表示項目").take(2))
        assertEquals(listOf("SEC-todo.comments", "SEC-todo.history", "SEC-todo.tasks"), detail["テーブル"])
        assertTrue(detail.getValue("ボタン").isNotEmpty() && detail.getValue("ボタン").all { it.startsWith("BTN-todo.") && it.count { c -> c == '.' } == 1 }, "画面に置くボタンだけ（行ボタンはテーブルの列）")
        assertTrue(detail.getValue("確認用: ボタン").any { it.startsWith("BTN-todo.comments.") }, "確認用のボタンは行ボタンも含む")
        assertTrue("NAV-todo.complete-todo" in detail.getValue("画面遷移") && detail.getValue("画面遷移").none { it.startsWith("NAV-todo-dashboard.") })
        val list = sheet("SCR-todo-dashboard")
        assertEquals(
            listOf("概要", "フィルタ", "セクション", "ボタン", "画面遷移", "確認用: 概要", "確認用: セクションとテーブル", "確認用: ボタン", "確認用: 画面遷移"),
            list.keys.toList(),
        )
        assertEquals(listOf("FLT-todo-dashboard.tags", "FLT-todo-dashboard.category"), list["フィルタ"])
        assertEquals("SEC-todo-dashboard.overdue", list.getValue("セクション").first(), "セクションは書いた順")
        // 画面遷移定義書（ドメインごと。opens で名指しして開く）: 遷移のドメインは遷移元画面のドメインで、入力画面・確認画面からの遷移も入る
        val transitions = sheet("DOM-todo", "basic-review-transition-sheet")
        assertEquals(listOf("概要", "画面遷移", "確認用: 画面遷移"), transitions.keys.toList())
        assertEquals(listOf("DOM-todo"), transitions["概要"])
        val allTransitions = resolved.getValue("basic-review-transition-list").sections.single { it.definition.id == "transitions" }.rows.map { it.id }
        assertEquals(allTransitions, transitions["画面遷移"], "ドメインが 1 つなので、全件と同じ遷移が同じ順に並ぶ")
        assertEquals(transitions["画面遷移"], transitions["確認用: 画面遷移"])
        assertTrue(listOf("NAV-todo-dashboard.all.link", "NAV-complete-todo.input.submit").all { it in allTransitions }, allTransitions.toString())
        // 状態遷移定義書（ライフサイクルごと）: 状態・状態グループ・状態遷移を読む表と、ID のままの確認用の表。要素を作るアクションの遷移が先に並ぶ
        val lifecycle = sheet("LCY-todo-lifecycle")
        assertEquals(listOf("概要", "状態", "状態グループ", "状態遷移", "確認用: 状態", "確認用: 状態遷移"), lifecycle.keys.toList())
        assertEquals(listOf("STA-todo-OPEN", "STA-todo-IN_PROGRESS", "STA-todo-SUSPENDED", "STA-todo-CLOSED", "STA-todo-CANCELED"), lifecycle["状態"])
        assertEquals(listOf("STG-todo-ACTIVE"), lifecycle["状態グループ"])
        assertEquals("TRN-todo-lifecycle.register-todo", lifecycle.getValue("状態遷移").first())
        assertEquals(lifecycle["状態遷移"], lifecycle["確認用: 状態遷移"])
        assertEquals(resolved.getValue("basic-review-state-list").sections.single { it.definition.id == "transitions" }.rows.map { it.id }, lifecycle["状態遷移"], "ライフサイクルが 1 つなので、一覧の全件と同じ")
        // データ制約定義書（制約ごと）: チェックするアクション（checks が参照する）と、原因がこの制約のエラー。条件の式は確認用のフォーム（表ではない）
        val rule = sheet("RUL-closed-has-result")
        assertEquals(listOf("概要", "チェックするアクション", "エラー", "確認用: 概要", "確認用: エラー"), rule.keys.toList())
        assertEquals(listOf("RUL-closed-has-result"), rule["概要"])
        assertEquals(setOf("ACT-complete-todo", "ACT-edit-todo"), rule.getValue("チェックするアクション").toSet())
        assertEquals(listOf("ERR-complete-todo.check.closed-has-result", "ERR-edit-todo.check.closed-has-result").sorted(), rule.getValue("エラー").sorted())
        assertEquals(rule["エラー"], rule["確認用: エラー"])
        val relationRule = sheet("RUL-in-category.outMax")
        assertEquals(emptyList(), relationRule["エラー"], "警告の関連の制約は、エラーにならない")
        assertTrue(relationRule.getValue("チェックするアクション").isNotEmpty(), "関連の制約も、DB 更新前にチェックする")
        // データ制約定義一覧: 対象・前提・条件（「対象の各要素について、前提 ⇒ 条件」）は、生成定義 basic-rules が業務モデルの式から名称で組み立てる。
        // 単体のレコードは項目どうしの比較、「無いこと」（expect: absent）は最後の条件を否定して条件にし、集合は |…|・{ … | … }・∅・⊆・⁺ で書く
        val formulas = resolved.getValue("basic-review-rule-list").sections.single().rows.associate { row ->
            val cells = row.cells.associate { it.column.label to (it.value as? dev.toros.yde.yaml.model.YNode.Scalar)?.value?.toString() }
            row.id to listOf(cells["対象"], cells["前提"], cells["条件"])
        }
        assertEquals(
            mapOf(
                "RUL-due-not-before-created" to listOf("各 TODO", "期限 ≠ 空", "期限 ≥ 作成日"),
                "RUL-updated-not-before-created" to listOf("各 TODO", null, "更新日 ≥ 作成日"),
                "RUL-completed-not-before-created" to listOf("各 TODO", "完了日 ≠ 空", "完了日 ≥ 作成日"),
                "RUL-closed-has-completed-on" to listOf("各 TODO", "ステータス = 完了", "完了日 ≠ 空"),
                "RUL-closed-has-result" to listOf("各 TODO", "ステータス = 完了", "結果 ≠ 空"),
                "RUL-unfinished-has-no-completed-on" to listOf("各 TODO", "ステータス ≠ 完了", "完了日 = 空"),
                "RUL-resume-not-before-suspend" to listOf("各 状態の記録", "再開予定日 ≠ 空", "再開予定日 ≥ 日付"),
                "RUL-follows-not-self" to listOf("各 TODO", "元のTODO ≠ 空", "元のTODO ≠ ID"),
                "RUL-closed-has-no-open-task" to listOf("各 TODO", "ステータス = 完了", "{ s ∈ 作業項目 | s.済 = false } = ∅"),
                "RUL-has-detail" to listOf("各 TODO", null, "|todo-detail への出現| ≥ 1"),
                "RUL-in-category.outMax" to listOf("各 TODO", null, "|カテゴリ| ≤ 1"),
                "RUL-in-category.types" to listOf("各 TODO", null, "カテゴリ ⊆ カテゴリ（エンティティ）"),
                "RUL-tagged.types" to listOf("各 TODO", null, "タグ ⊆ タグ（エンティティ）"),
                "RUL-follow-up-of.acyclic" to listOf("各 TODO", null, "自分 ∉ 元のTODO⁺"),
                "RUL-follow-up-of.outMax" to listOf("各 TODO", null, "|元のTODO| ≤ 1"),
                "RUL-follow-up-of.types" to listOf("各 TODO", null, "元のTODO ⊆ TODO（エンティティ）"),
            ),
            formulas,
        )
        // 検索条件定義書（一覧画面のセクションごと）: 一覧検索は表示項目（COL-。表示項目の順）、クロス集計は縦軸・横軸・集計値。業務モデルの式は確認用のフォーム
        val all = sheet("QRY-todo-dashboard.all")
        assertEquals(listOf("概要", "表示項目", "確認用: 概要"), all.keys.toList())
        assertEquals((1..8).map { "COL-todo-dashboard.all.%02d".format(it) }, all["表示項目"])
        val tags = sheet("QRY-todo-dashboard.tags")
        assertEquals(listOf("概要", "クロス集計", "確認用: 概要"), tags.keys.toList())
        // 検索条件定義一覧: 検索対象・固定条件・入力条件・ソート順は、生成定義 basic-queries が業務モデルのビューとセクションの式から名称で組み立てる。
        // 「:名前」は画面の検索項目の入力値、「システム日付」は基準日。クロス集計の集計値と、計算項目の表示値も、名称で書いた式
        val queryRows = resolved.getValue("basic-review-query-list").sections.single().rows.associate { row ->
            // 画面は値の式の列（all）なので並び。並びは「, 」でつなぐ
            val cells = row.cells.associate { c ->
                c.column.label to when (val v = c.value) {
                    is dev.toros.yde.yaml.model.YNode.Seq -> v.items.joinToString(", ") { (it as dev.toros.yde.yaml.model.YNode.Scalar).value.toString() }
                    else -> (v as? dev.toros.yde.yaml.model.YNode.Scalar)?.value?.toString()
                }
            }
            row.id to listOf(cells["画面"], cells["検索種別"], cells["検索対象"], cells["固定条件"], cells["入力条件"], cells["ソート順"])
        }
        val narrowing = "タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ"
        assertEquals(
            mapOf(
                "QRY-todo-dashboard.overdue" to listOf("TODOダッシュボード", "一覧検索", "各 TODO", "ステータス ∈ { 未着手, 対応中 } ∧ 期限 ≠ 空 ∧ 期限 < システム日付", narrowing, "期限 昇順"),
                "QRY-todo-dashboard.all" to listOf("TODOダッシュボード", "一覧検索", "各 TODO", null, narrowing, "格納順（todos/todo-list.yaml）"),
                "QRY-todo-dashboard.categories" to listOf("TODOダッシュボード", "クロス集計", "各 カテゴリ", null, null, "格納順（category-list）"),
                "QRY-todo-dashboard.tags" to listOf("TODOダッシュボード", "クロス集計", "各 タグ", null, null, "格納順（tag-list）"),
                "QRY-todo-dashboard.categories-master" to listOf("TODOダッシュボード", "一覧検索", "各 カテゴリ", null, null, "格納順（category-list）"),
                "QRY-todo-dashboard.tags-master" to listOf("TODOダッシュボード", "一覧検索", "各 タグ", null, null, "格納順（tag-list）"),
            ),
            queryRows,
        )
        val queries = raw(Files.readString(sample.resolve("design/basic/final/queries.yaml"))).let { it["queries"] as List<*> }.map { it as Map<*, *> }.associateBy { it["id"] }
        assertEquals("|{ t ∈ TODO | t.カテゴリ = 縦軸 ∧ t.ステータス = 横軸 }|", queries.getValue("QRY-todo-dashboard.categories")["cellValue"], "関係の参照が 1 つまでなら =")
        assertEquals("|{ t ∈ TODO | 縦軸 ∈ t.タグ ∧ t.ステータス = 横軸 }|", queries.getValue("QRY-todo-dashboard.tags")["cellValue"], "関係の参照が複数なら ∈")
        assertEquals("ステータス ∈ { 未着手, 対応中, 中断, 完了, 中止 }", queries.getValue("QRY-todo-dashboard.tags")["axisValues"])
        fun columnFormulas(id: String) = (queries.getValue(id)["columns"] as List<*>).map { (it as Map<*, *>)["label"] to it["formula"] }
        assertEquals(
            listOf(
                "カテゴリ" to "カテゴリ.カテゴリ名", "ステータス" to "ステータス",
                "作業" to "{done}/{all}（done = |{ s ∈ 作業項目 | s.済 = true }|, all = |作業項目|。「0/0」は空欄）",
                "タグ" to "{ x.タグ名 | x ∈ タグ }", "期限" to "期限", "概要" to "概要", "作成日" to "作成日", "更新日" to "更新日",
            ),
            columnFormulas("QRY-todo-dashboard.all"),
        )
        assertEquals(listOf("タグ名" to "タグ名", "TODOの数" to "|{ x ∈ TODO | 自レコード ∈ x.タグ }|"), columnFormulas("QRY-todo-dashboard.tags-master"))
        // 画面定義一覧: 画面種別・HTTP メソッド・URL・アクションを言葉と名称で読む（子画面のアクションは、外側のアクション画面から）
        fun screenRow(id: String) = resolved.getValue("basic-review-screen-list").sections.first().rows.single { it.id == id }
            .cells.associate { c ->
                // 値の式の列（all）は並び。並びは「, 」でつなぐ（画面の表の見せ方と同じ）
                c.column.label to when (val v = c.value) {
                    is dev.toros.yde.yaml.model.YNode.Seq -> v.items.joinToString(", ") { (it as dev.toros.yde.yaml.model.YNode.Scalar).value.toString() }
                    else -> (v as? dev.toros.yde.yaml.model.YNode.Scalar)?.value?.toString()
                }
            }
        assertEquals(
            listOf("入力画面", "GET", "/todo/{id}/complete-todo", "TODO", "TODOを完了する"),
            screenRow("SCR-complete-todo.input").let { listOf(it["画面種別"], it["HTTP メソッド"], it["URL"], it["エンティティ"], it["アクション"]) },
        )
        assertEquals(listOf("一覧画面", "GET", "/"), screenRow("SCR-todo-dashboard").let { listOf(it["画面種別"], it["HTTP メソッド"], it["URL"]) })
        // 操作・画面のファイルの文書ビュー（基本から詳細まで読む設計書）は、ファイルに当たり、要素の定義書とは別に残る
        assertEquals("action-design", views.docViewFor("design/basic/final/operations/complete-todo.yaml", "basic-operation")?.id)
        assertEquals("screen-design", views.docViewFor("design/basic/final/screens/complete-todo.yaml", "basic-screen")?.id)
    }

    /**
     * ドメイン（全体の方針指定 policies.yaml の domains）: エンティティは、どれか 1 つのドメインにだけ入る。
     * 無いエンティティ・どのドメインにも入らないエンティティ・2 つのドメインに入るエンティティは、ドメインのレコードを作る basic-domains の検査が止め、
     * ID の重なりと、同じドメインに同じエンティティを 2 度書いたものは、入力バリデーションが止める。
     */
    @Test
    fun `ドメインに入れるエンティティの誤りは 生成の前に止まる`() {
        val policies = DocumentId(TodosSysdevFiles.POLICIES)
        val text = store().read(policies)!!.text
        fun errors(edit: (String) -> String): List<String> {
            val input = store()
            input.write(policies, edit(text))
            return Generators.plan(WorkspaceSession(input), setOf("basic-domains")).errors
        }
        assertEquals(emptyList(), errors { it })
        val entities = "      - ENT-todo\n      - ENT-category\n      - ENT-tag\n      - ENT-todo-task\n"
        assertTrue(entities in text, "サンプルのドメインの書き方")
        val unknown = errors { it.replace(entities, entities + "      - ENT-nothing\n") }
        assertEquals(listOf("basic-domains: ドメイン DOM-todo に書いたエンティティ ENT-nothing はありません。全体の方針指定（design/basic/inputs/policies.yaml）の domains には、確定したエンティティ（design/basic/final/entities/）の ID を書きます"), unknown)
        val missing = errors { it.replace("      - ENT-tag\n", "") }
        assertEquals(listOf("basic-domains: エンティティ ENT-tag は、どのドメインにも入っていません。全体の方針指定（design/basic/inputs/policies.yaml）の domains で、どれか 1 つのドメインの entities に書きます"), missing)
        val other = "  - id: DOM-master\n    label: 分類\n    description: TODO を分ける区分\n    entities: [ENT-tag]\nadditions:\n"
        val twice = errors { it.replace("additions:\n", other) }
        assertEquals(setOf("DOM-master と DOM-todo", "DOM-todo と DOM-master").map { "basic-domains: エンティティ ENT-tag は、ドメイン $it の両方に入っています。エンティティは、1 つのドメインにだけ入れます（全体の方針指定 design/basic/inputs/policies.yaml の domains）" }.toSet(), twice.toSet())
        // 入力バリデーション（ID の重なり・同じエンティティの 2 度書き）
        val sameId = errors { it.replace("additions:\n", "  - id: DOM-todo\n    label: 重なり\n    description: 重なり\n    entities: []\nadditions:\n") }
        assertTrue(sameId.first().contains("ID「DOM-todo」がこの文書内で重複しています"), sameId.toString())
        val duplicate = errors { it.replace("      - ENT-tag\n", "      - ENT-tag\n      - ENT-tag\n") }
        assertTrue(duplicate.first().contains("「入るエンティティ」に同じ値「ENT-tag」があります"), duplicate.toString())
        // ドメインを 2 つに分けると、どちらにもレコードができる
        val split = store()
        split.write(policies, text.replace("      - ENT-category\n      - ENT-tag\n", "").replace("additions:\n", other.replace("[ENT-tag]", "[ENT-category, ENT-tag]")))
        val plan = Generators.plan(WorkspaceSession(split), setOf("basic-domains"))
        assertEquals(emptyList(), plan.errors)
        val domains = YamlIO.toAny(YamlIO.parseFirst(plan.outputs.single { it.generator == "basic-domains" }.text)!!) as Map<*, *>
        assertEquals(mapOf<Any?, Any?>("DOM-master" to listOf("ENT-category", "ENT-tag"), "DOM-todo" to listOf("ENT-todo", "ENT-todo-task")),
            (domains["domains"] as List<*>).associate { d -> (d as Map<*, *>)["id"] to d["entities"] })
    }

    /**
     * ドメイン定義一覧・ドメイン定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューの行から作る。
     * レポートは、文書ビューの grid と同じく、部品のビューに受け取る値 domain を $view の $params で渡す（行の選び方をレポートに書かない。UX-448）。
     * ドメインを 2 つに分けても、各表の行が、そのドメインの文書ビューの表の行と同じことを見る（受け取る値がドメインごとに渡っていること）。
     */
    @Test
    fun `ドメインの定義書のマークダウンは 文書ビューと同じ行で ドメインごとに 1 ファイル作る`() {
        /** マークダウンの区画（## 見出し）ごとの、表の行の先頭の列（ID。リンクなら文字だけ）。「なし」は 0 行 */
        fun tableIds(text: String): Map<String, List<String>> {
            val out = LinkedHashMap<String, MutableList<String>>()
            var heading: String? = null
            for (line in text.lines()) {
                when {
                    line.startsWith("## ") -> heading = line.removePrefix("## ").also { out[it] = mutableListOf() }
                    heading != null && line.startsWith("| ") && !line.startsWith("| ID |") && !line.startsWith("| 項目 |") ->
                        out.getValue(heading) += line.split(" | ").first().removePrefix("| ").replace(Regex("""^\[(.+)]\(.+\)$"""), "$1")
                }
            }
            return out
        }
        fun outputs(root: Path): Map<String, String> = designDocs(root) { it.startsWith("basic-domain-") }
        // 文書ビューの表（区画の名前 → 行の ID）
        fun sheet(root: Path, id: String): Map<String, List<String>> {
            val ws = Workspace.open(root)
            val views = Views.load(root, ws.schemas)
            val (view, occurrence) = assertNotNull(views.elementViewFor(id, ws.index.occurrences(id)), id)
            assertEquals("basic-review-domain-sheet", view.id)
            return Views.resolveDocument(view, occurrence.document, ws.index, loader = ws::treeOf, schemaFor = ws::schemaFor, catalog = views, at = occurrence.path)
                .filter { it.gridRows != null }.associate { it.section.label.orEmpty() to assertNotNull(it.gridRows).map { r -> r.id } }
        }

        // 定義書のレポートが読むビューは、文書ビューの表と同じ部品のビューと、概要の 1 行の一覧だけ（生成入力のビューから行を選び直さない）
        val sheetReport = Files.readString(sample.resolve(".yde/reports/design/basic/domain-sheet-md.yaml"))
        val sheetGrids = Regex("""view: (domain-definition-[\w-]+), params: \{ domain:""")
            .findAll(Files.readString(sample.resolve(".yde/views/design/basic/review/basic-review-domain-sheet.yaml"))).map { it.groupValues[1] }.toSet()
        assertEquals(sheetGrids + "domain-definition-domains", viewsReadBy(sheetReport))
        sheetGrids.forEach { view -> assertTrue("\$view: $view, \$params: { domain: \$domain }" in sheetReport, "$view に受け取る値 domain を渡す") }

        // サンプル: 一覧とドメイン定義書（DOM-todo）の 2 ファイルで、Git に入れたものが最新
        val current = outputs(sample)
        assertEquals(listOf("docs/design/basic/domains.md", "docs/design/basic/domains/todo.md"), current.keys.toList())
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        val todo = tableIds(current.getValue("docs/design/basic/domains/todo.md"))
        assertEquals(sheet(sample, "DOM-todo"), todo - "概要")
        assertTrue("## 関連（ほかのドメインからの参照）\n\nなし\n" in current.getValue("docs/design/basic/domains/todo.md"), "行が 0 の表は「なし」")
        assertEquals(mapOf("ドメイン一覧" to listOf("DOM-todo")), tableIds(current.getValue("docs/design/basic/domains.md")))
        assertTrue("| [DOM-todo](domains/todo.md) | TODO |" in current.getValue("docs/design/basic/domains.md"), "一覧の ID からドメイン定義書へリンクする")

        // ドメインを 2 つに分けた作業用コピー: ファイルはドメインごとにでき、どの表も、そのドメインの文書ビューの表と同じ行（受け取る値がドメインごとに渡る）
        val copy = Files.createTempDirectory("sysdev-domain-docs")
        try {
            TodosSysdevFiles.copy(sample, copy)
            val policies = copy.resolve(TodosSysdevFiles.POLICIES)
            val master = "  - id: DOM-master\n    label: 分類\n    description: TODO を分ける区分 | 目印\n    entities: [ENT-category, ENT-tag]\nadditions:\n"
            Files.writeString(policies, Files.readString(policies).replace("      - ENT-category\n      - ENT-tag\n", "").replace("additions:\n", master))
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(copy)), setOf("basic-domains"))
            assertEquals(emptyList(), plan.errors)
            plan.outputs.forEach { Files.writeString(copy.resolve(it.document.value), it.text) }
            val split = outputs(copy)
            assertEquals(setOf("docs/design/basic/domains.md", "docs/design/basic/domains/todo.md", "docs/design/basic/domains/master.md"), split.keys)
            for ((id, path) in listOf("DOM-todo" to "docs/design/basic/domains/todo.md", "DOM-master" to "docs/design/basic/domains/master.md")) {
                assertEquals(sheet(copy, id), tableIds(split.getValue(path)) - "概要", id)
            }
            val masterSheet = tableIds(split.getValue("docs/design/basic/domains/master.md"))
            assertEquals(listOf("FLD-todo.category", "FLD-todo.tags"), masterSheet["関連（ほかのドメインからの参照）"], "ドメインをまたぐ関連は、指される側の定義書にも出る")
            assertEquals(listOf("ACT-add-category", "ACT-add-tag"), masterSheet["アクション"], "アクションは、対象のエンティティのドメインに入る")
            assertTrue("| 説明 | TODO を分ける区分 \\| 目印 |" in split.getValue("docs/design/basic/domains/master.md"), "表のセルの縦棒は逃がす")
        } finally {
            copy.toFile().deleteRecursively()
        }
    }

    /**
     * 定義書のマークダウン（scripts/design-docs.py と同じ: 計画のレポート design-docs-outputs が決めた出力を、report --batch の形で作る）。
     * 出力先 → 中身（計画の順）。どのレポートも埋まらない穴を残さない。reports は作るレポートの ID の条件（試験の時間を抑えるため、見る定義書のレポートだけを実行する）
     */
    private fun designDocs(root: Path, reports: (String) -> Boolean): Map<String, String> {
        val ws = Workspace.open(root)
        val loaded = Reports.load(root)
        assertEquals(emptyList(), loaded.errors)
        val catalog = Views.load(root, ws.schemas)
        fun run(id: String, params: Map<String, Any?> = emptyMap()) =
            Reports.run(assertNotNull(loaded.report(id)), params, catalog, ws.index, ws::treeOf, ws::schemaFor).also { assertEquals(emptyList(), it.missing, id) }
        // 作るファイルの一覧は、計画のレポートがドメインとエンティティのレコードから決める（report --batch の形）
        val plan = (YamlIO.toAny(YamlIO.parseFirst(run("design-docs-outputs").text)!!) as Map<*, *>)["outputs"] as List<*>
        return plan.map { it as Map<*, *> }.filter { reports(it["report"].toString()) }.associate { request ->
            val result = run(request["report"].toString(), (request["params"] as Map<*, *>?).orEmpty().mapKeys { it.key.toString() })
            assertNotNull(result.outputRel) to result.text
        }
    }

    /**
     * マークダウンの表: 見出し（## と ###。### は「## の見出し / ### の見出し」）→ 列の見出しと、行の先頭の列（ID。リンクなら文字だけ）。
     * 「なし」は列も行も空。見出しの下に表が無い区画（文だけ）は入らない
     */
    private fun markdownTables(text: String): Map<String, Pair<List<String>, List<String>>> {
        val out = LinkedHashMap<String, Pair<MutableList<String>, MutableList<String>>>()
        var section: String? = null
        var top: String? = null
        var lines = 0
        fun cells(line: String) = line.removePrefix("|").removeSuffix("|").split(Regex("""(?<!\\)\|""")).map { it.trim() }
        for (line in text.lines()) {
            when {
                line.startsWith("## ") -> { top = line.removePrefix("## "); section = top; lines = 0 }
                line.startsWith("### ") -> { section = "$top / ${line.removePrefix("### ")}"; lines = 0 }
                section != null && line == "なし" -> out[section!!] = mutableListOf<String>() to mutableListOf()
                section != null && line.startsWith("|") -> {
                    val (headers, ids) = out.getOrPut(section!!) { mutableListOf<String>() to mutableListOf() }
                    when (lines++) {
                        0 -> headers += cells(line)
                        1 -> Unit
                        else -> ids += cells(line).first().replace(Regex("""^\[(.+)]\(.+\)$"""), "$1")
                    }
                }
            }
        }
        return out
    }

    /** 基本設計のレコードの文書ビューの表: 区画の名前（each の区画は「まとまりの見出し / 中の区画の名前」）→ 列の見出し（ID と、先頭の行のセルの列）と、行の ID。 */
    private fun docViewTables(root: Path, id: String, view: String): Map<String, Pair<List<String>, List<String>>> {
        val ws = Workspace.open(root)
        val views = Views.load(root, ws.schemas)
        // 既定の個票はそのまま当たり、既定にしない個票（default: false）は名指しで当たる
        val (found, occurrence) = assertNotNull(views.elementViewFor(id, ws.index.occurrences(id), view.takeIf { views.docView(it)?.default == false }), id)
        assertEquals(view, found.id)
        fun table(section: dev.toros.yde.semantic.VirtualDocSectionResolved): Pair<List<String>, List<String>> {
            assertEquals(null, section.reason, "$id ${section.section.label}")
            val rows = assertNotNull(section.gridRows)
            return (if (rows.isEmpty()) emptyList() else listOf("ID") + rows.first().cells.map { it.column.label }) to rows.map { it.id }
        }
        val out = LinkedHashMap<String, Pair<List<String>, List<String>>>()
        for (section in Views.resolveDocument(found, occurrence.document, ws.index, loader = ws::treeOf, schemaFor = ws::schemaFor, catalog = views, at = occurrence.path)) {
            if (section.gridRows != null) out[section.section.label.orEmpty()] = table(section)
            section.groups?.forEach { group ->
                group.sections.filter { it.gridRows != null }.forEach { inner -> out["${group.label} / ${inner.section.label}"] = table(inner) }
            }
        }
        return out
    }

    /**
     * エンティティ定義一覧・エンティティ定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（entity・field）を渡して作る。エンティティごとに 1 ファイルで、どの表も、文書ビューの表と同じ列の見出しと行
     * （項目 × アクション・子要素 × アクションの列は、そのエンティティのアクション）。確認用の区画は出さない。
     */
    @Test
    fun `エンティティの定義書のマークダウンは 文書ビューと同じ列と行で エンティティごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-entity-") }
        val names = listOf("category", "tag", "todo", "todo-task")
        assertEquals(listOf("docs/design/basic/entities.md") + names.map { "docs/design/basic/entities/$it.md" }, current.keys.toList())
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }

        // 一覧: ダッシュボードの表と同じ行。ID から定義書へリンクする
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-entity-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listRows = dashboard.sections.single().rows
        val list = markdownTables(current.getValue("docs/design/basic/entities.md")).getValue("エンティティ一覧")
        assertEquals(listOf("ID") + listRows.first().cells.map { it.column.label }, list.first)
        assertEquals(listRows.map { it.id }, list.second)
        assertEquals(names.map { "ENT-$it" }, list.second)
        assertTrue("| [ENT-todo](entities/todo.md) | TODO | TODO |" in current.getValue("docs/design/basic/entities.md"), "一覧の ID からエンティティ定義書へリンクする")

        // 定義書: 確認用でない表は、どれも文書ビューと同じ列の見出しと行。ID の採番は「項目 | 値」の表
        for (name in names) {
            val text = current.getValue("docs/design/basic/entities/$name.md")
            val markdown = markdownTables(text)
            val sheet = docViewTables(sample, "ENT-$name", "entity-definition-sheet").filterKeys { !it.startsWith("確認用") }
            assertEquals(sheet.keys.toList(), (markdown - "ID の採番").keys.toList(), name)
            sheet.forEach { (label, table) -> assertEquals(table, markdown[label], "$name $label") }
            assertEquals(listOf("項目", "値"), markdown.getValue("ID の採番").first, name)
            assertTrue("確認用" !in text, "$name: 確認用の区画は出さない")
        }
        val todo = current.getValue("docs/design/basic/entities/todo.md")
        val todoTables = markdownTables(todo)
        // 項目 × アクションの列は、TODO のアクション（列の数はアクションの数）
        val actionCount = listRows.single { it.id == "ENT-todo" }.cells.single { it.column.label == "アクションの数" }.value.let { (it as dev.toros.yde.yaml.model.YNode.Scalar).value.toString().toInt() }
        assertEquals(4 + actionCount, todoTables.getValue("項目 × アクション（C＝作成・U＝更新・D＝削除）").first.size)
        assertEquals(listOf("ID項目", "接頭辞", "桁", "ID形式の説明"), todoTables.getValue("ID の採番").second)
        // 子要素: 項目を持つ子要素（コメント一覧・状態の履歴）と、子がエンティティの子要素（作業項目。そのエンティティの定義書へリンクする）
        assertTrue("## 子要素: コメント一覧" in todo && "## 子要素: 状態の履歴" in todo && "## 子要素: 作業項目" in todo)
        assertTrue("エンティティ [ENT-todo-task](todo-task.md) の項目です" in todo, "子のエンティティの定義書へリンクする")
        assertTrue("| 接頭辞 | {id}-S（owner の値で穴を埋める） |" in current.getValue("docs/design/basic/entities/todo-task.md"), "組み立ての接頭辞は、ひな型と読む場所を書く")
        // ドメイン定義書のエンティティの表から、エンティティ定義書へリンクする
        assertTrue("| [ENT-todo](../entities/todo.md) | TODO |" in Files.readString(sample.resolve("docs/design/basic/domains/todo.md")))
    }

    /**
     * アクション定義一覧・アクション定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（operation）を渡して作る。アクションごとに 1 ファイルで、どの表も、文書ビューの表と同じ列の見出しと行。確認用の区画は出さない。
     */
    @Test
    fun `アクションの定義書のマークダウンは 文書ビューと同じ列と行で アクションごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-action-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }

        // 一覧: ダッシュボードの表と同じ列と行。ID から定義書へリンクする
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-action-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listRows = dashboard.sections.single().rows
        val list = markdownTables(current.getValue("docs/design/basic/actions.md")).getValue("アクション一覧")
        assertEquals(listOf("ID") + listRows.first().cells.map { it.column.label }, list.first)
        assertEquals(listRows.map { it.id }, list.second)
        val names = list.second.map { it.removePrefix("ACT-") }
        assertEquals(listOf("docs/design/basic/actions.md") + names.map { "docs/design/basic/actions/$it.md" }, current.keys.toList())
        assertTrue("| [ACT-complete-todo](actions/complete-todo.md) | TODOを完了する |" in current.getValue("docs/design/basic/actions.md"), "一覧の ID からアクション定義書へリンクする")

        // 定義書: 確認用でない表は、どれも文書ビューと同じ列の見出しと行（行の無い表は「なし」）
        for (name in names) {
            val text = current.getValue("docs/design/basic/actions/$name.md")
            val sheet = docViewTables(sample, "ACT-$name", "basic-review-action-sheet").filterKeys { !it.startsWith("確認用") }
            assertEquals(sheet, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用の区画は出さない")
        }
        val complete = current.getValue("docs/design/basic/actions/complete-todo.md")
        assertTrue("| EFF-complete-todo.05 | 更新 | 更新日 | システム日付 |  | 自動設定 |" in complete, "データ更新は、定義書と同じ言葉")
        assertTrue("## 状態遷移\n\nなし\n" in current.getValue("docs/design/basic/actions/add-tag.md"), "状態遷移の無いアクションは「なし」")
        // ドメイン定義書のアクションの表から、アクション定義書へリンクする
        assertTrue("| [ACT-complete-todo](../actions/complete-todo.md) | TODOを完了する |" in Files.readString(sample.resolve("docs/design/basic/domains/todo.md")))
    }

    /**
     * 画面定義一覧・画面定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（screen）を渡して作る。一覧画面・詳細画面・アクション画面ごとに 1 ファイルで、入力画面・確認画面は外側のアクション画面のファイルに入る。
     * 出すセクションは文書ビューの when と同じで、どの表も、文書ビューの表と同じ列の見出しと行。確認用のセクションは出さない。
     */
    @Test
    fun `画面の定義書のマークダウンは 文書ビューと同じセクションと列と行で 画面ごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-screen-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }

        // 一覧: ダッシュボードの表と同じ列と行。ID から定義書へリンクし、子画面の行は外側のアクション画面の定義書へ
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-screen-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listRows = dashboard.sections.single().rows
        val list = markdownTables(current.getValue("docs/design/basic/screens.md")).getValue("画面一覧")
        assertEquals(listOf("ID") + listRows.first().cells.map { it.column.label }, list.first)
        assertEquals(listRows.map { it.id }, list.second)
        // 子画面（入力画面・確認画面）でない画面ごと。型の操作の画面（SCR-todo-task.finish）は、根の画面の ID にも点が入る
        val names = list.second.filterNot { Regex("""\.(input|confirm)$""").containsMatchIn(it) }.map { it.removePrefix("SCR-") }
        assertTrue("todo-task.finish" in names, "型の操作の画面の定義書も作る")
        assertEquals(listOf("docs/design/basic/screens.md") + names.map { "docs/design/basic/screens/$it.md" }, current.keys.toList())
        val listText = current.getValue("docs/design/basic/screens.md")
        assertTrue("| [SCR-todo](screens/todo.md) | TODO詳細 |" in listText, "一覧の ID から画面定義書へリンクする")
        assertTrue("| [SCR-complete-todo.input](screens/complete-todo.md) |" in listText, "子画面は、外側のアクション画面の定義書へリンクする")

        // 定義書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行（行の無い表は「なし」）
        for (name in names) {
            val text = current.getValue("docs/design/basic/screens/$name.md")
            val sheet = docViewTables(sample, "SCR-$name", "basic-review-screen-sheet").filterKeys { !it.startsWith("確認用") }
            assertEquals(sheet.keys.toList(), markdownTables(text).keys.toList(), name)
            assertEquals(sheet, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用のセクションは出さない")
        }
        assertEquals(listOf("概要", "フィルタ", "セクション", "ボタン", "画面遷移"), markdownTables(current.getValue("docs/design/basic/screens/todo-dashboard.md")).keys.toList())
        assertEquals(listOf("概要", "hidden 項目", "画面遷移"), markdownTables(current.getValue("docs/design/basic/screens/delete-todo-comment.md")).keys.toList(), "項目の無い入力画面・確認画面のセクションは出さない")
        assertTrue("| NAV-complete-todo.input.submit | TODOを完了する（入力） | 送信 |  | TODOを完了する（確認） |  |" in current.getValue("docs/design/basic/screens/complete-todo.md"))
    }

    /**
     * 画面遷移定義一覧・画面遷移定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（domain）を渡して作る。画面遷移定義書はドメインごとに 1 ファイルで、一覧のドメインの ID からリンクする（ダッシュボードの opens と同じ行き先）。
     * どの表も、ダッシュボード・文書ビューの表と同じ列の見出しと行。確認用のセクションは出さない。
     */
    @Test
    fun `画面遷移の定義書のマークダウンは 文書ビューと同じセクションと列と行で ドメインごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-transition-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/basic/transitions.md", "docs/design/basic/transitions/todo.md"), current.keys.toList())

        // 一覧: ダッシュボードの 2 つの表と同じ列と行。ドメインの ID から画面遷移定義書へリンクする
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-transition-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listText = current.getValue("docs/design/basic/transitions.md")
        val list = markdownTables(listText)
        assertEquals(dashboard.sections.map { it.definition.label }, list.keys.toList())
        dashboard.sections.forEach { section ->
            val table = list.getValue(section.definition.label)
            assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first, section.definition.label)
            assertEquals(section.rows.map { it.id }, table.second, section.definition.label)
        }
        assertTrue("| [DOM-todo](transitions/todo.md) | TODO |" in listText, "ドメインの ID から画面遷移定義書へリンクする")

        // 定義書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行
        val text = current.getValue("docs/design/basic/transitions/todo.md")
        val sheet = docViewTables(sample, "DOM-todo", "basic-review-transition-sheet").filterKeys { !it.startsWith("確認用") }
        assertEquals(listOf("概要", "画面遷移"), sheet.keys.toList())
        assertEquals(sheet, markdownTables(text))
        assertTrue("確認用" !in text, "確認用のセクションは出さない")
        assertTrue("| NAV-complete-todo.input.submit | TODOを完了する（入力） | 送信 |  | TODOを完了する（確認） |  |" in text, "入力画面からの遷移も、アクション画面のドメインに入る")
    }

    /**
     * 状態遷移定義一覧・状態遷移定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（lifecycle）を渡して作る。状態遷移定義書はライフサイクルごとに 1 ファイルで、一覧のライフサイクルの ID からリンクする。
     * どの表も、ダッシュボード・文書ビューの表と同じ列の見出しと行。確認用のセクションは出さない。
     */
    @Test
    fun `状態遷移の定義書のマークダウンは 文書ビューと同じセクションと列と行で ライフサイクルごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-state-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/basic/states.md", "docs/design/basic/states/todo-lifecycle.md"), current.keys.toList())

        // 一覧: ダッシュボードの 2 つの表と同じ列と行。ライフサイクルの ID から状態遷移定義書へリンクする
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-state-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listText = current.getValue("docs/design/basic/states.md")
        val list = markdownTables(listText)
        assertEquals(dashboard.sections.map { it.definition.label }, list.keys.toList())
        dashboard.sections.forEach { section ->
            val table = list.getValue(section.definition.label)
            assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first, section.definition.label)
            assertEquals(section.rows.map { it.id }, table.second, section.definition.label)
        }
        assertTrue("| [LCY-todo-lifecycle](states/todo-lifecycle.md) | TODO |" in listText, "ライフサイクルの ID から状態遷移定義書へリンクする")

        // 定義書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行。見出しはエンティティの名称
        val text = current.getValue("docs/design/basic/states/todo-lifecycle.md")
        val sheet = docViewTables(sample, "LCY-todo-lifecycle", "basic-review-state-sheet").filterKeys { !it.startsWith("確認用") }
        assertEquals(listOf("概要", "状態", "状態グループ", "状態遷移"), sheet.keys.toList())
        assertEquals(sheet, markdownTables(text))
        assertTrue("# 【基本設計】状態遷移定義書: TODO\n" in text, text.lines().take(3).toString())
        assertTrue("確認用" !in text, "確認用のセクションは出さない")
        assertTrue("| STG-todo-ACTIVE | 未完了 | 未着手, 対応中, 中断 |" in text)
    }

    /**
     * データ制約定義一覧・データ制約定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（rule）を渡して作る。データ制約定義書は制約ごとに 1 ファイルで、一覧のデータ制約の ID からリンクする。
     * どの表も、ダッシュボード・文書ビューの表と同じ列の見出しと行。確認用のセクションは出さない。条件の式の「|」は、表の区切りと取り違えないよう「\|」で書く。
     */
    @Test
    fun `データ制約の定義書のマークダウンは 文書ビューと同じセクションと列と行で 制約ごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-rule-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }

        // 一覧: ダッシュボードの表と同じ列と行。データ制約の ID からデータ制約定義書へリンクする
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-rule-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listText = current.getValue("docs/design/basic/rules.md")
        val list = markdownTables(listText)
        assertEquals(dashboard.sections.map { it.definition.label }, list.keys.toList())
        val section = dashboard.sections.single()
        val table = list.getValue(section.definition.label)
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first)
        assertEquals(section.rows.map { it.id }, table.second)
        val names = section.rows.map { it.id.removePrefix("RUL-") }
        assertEquals(listOf("docs/design/basic/rules.md") + names.map { "docs/design/basic/rules/$it.md" }, current.keys.toList())
        assertTrue("| [RUL-due-not-before-created](rules/due-not-before-created.md) | 期限は作成日以降であること |" in listText, "データ制約の ID からデータ制約定義書へリンクする")
        assertTrue("| 各 TODO | ステータス = 完了 | { s ∈ 作業項目 \\| s.済 = false } = ∅ |" in listText, "条件の式の「|」は「\\|」で書く")

        // 定義書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行（行の無い表は「なし」）。見出しは制約の名称
        for (name in names) {
            val text = current.getValue("docs/design/basic/rules/$name.md")
            val sheet = docViewTables(sample, "RUL-$name", "basic-review-rule-sheet").filterKeys { !it.startsWith("確認用") }
            assertEquals(listOf("概要", "チェックするアクション", "エラー"), sheet.keys.toList(), name)
            assertEquals(sheet, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用のセクションは出さない")
        }
        val closed = current.getValue("docs/design/basic/rules/closed-has-result.md")
        assertTrue("# 【基本設計】データ制約定義書: 完了したTODOには結果を記録すること\n" in closed, closed.lines().take(3).toString())
        assertTrue("## エラー\n\nなし\n" in current.getValue("docs/design/basic/rules/in-category.outMax.md"), "エラーの無い制約は「なし」")
    }

    /**
     * 検索条件定義一覧・検索条件定義書のマークダウン（docs/design/basic/。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと文書ビューと同じ部品のビューに、
     * 文書ビューの grid と同じ受け取る値（query）を渡して作る。検索条件定義書は一覧の検索条件（一覧画面のセクション）ごとに 1 ファイルで、一覧の ID からリンクする。
     * 表示項目（一覧検索）とクロス集計（クロス集計）は、文書ビューの when と同じく、どちらか一方だけ。確認用のセクションは出さない。
     */
    @Test
    fun `検索条件の定義書のマークダウンは 文書ビューと同じセクションと列と行で 検索条件ごとに 1 ファイル作る`() {
        val current = designDocs(sample) { it.startsWith("basic-query-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }

        // 一覧: ダッシュボードの表と同じ列と行。検索条件の ID から検索条件定義書へリンクする
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-query-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val listText = current.getValue("docs/design/basic/queries.md")
        val list = markdownTables(listText)
        assertEquals(dashboard.sections.map { it.definition.label }, list.keys.toList())
        val section = dashboard.sections.single()
        val table = list.getValue(section.definition.label)
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first)
        assertEquals(section.rows.map { it.id }, table.second)
        val names = section.rows.map { it.id.removePrefix("QRY-") }
        assertEquals(listOf("docs/design/basic/queries.md") + names.map { "docs/design/basic/queries/$it.md" }.sorted(), listOf(current.keys.first()) + current.keys.drop(1).sorted())
        assertTrue("| [QRY-todo-dashboard.overdue](queries/todo-dashboard.overdue.md) | 期限超過 | TODOダッシュボード | 一覧検索 |" in listText, "検索条件の ID から検索条件定義書へリンクする")

        // 定義書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行。見出しは検索条件の名称
        for (name in names) {
            val text = current.getValue("docs/design/basic/queries/$name.md")
            val sheet = docViewTables(sample, "QRY-$name", "basic-review-query-sheet").filterKeys { !it.startsWith("確認用") }
            assertEquals(sheet, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用のセクションは出さない")
        }
        assertEquals(listOf("概要", "表示項目"), markdownTables(current.getValue("docs/design/basic/queries/todo-dashboard.all.md")).keys.toList())
        val tags = current.getValue("docs/design/basic/queries/todo-dashboard.tags.md")
        assertEquals(listOf("概要", "クロス集計"), markdownTables(tags).keys.toList())
        assertTrue("# 【基本設計】検索条件定義書: タグ別の状況\n" in tags, tags.lines().take(3).toString())
        assertTrue("\\|{ t ∈ TODO \\| 縦軸 ∈ t.タグ ∧ t.ステータス = 横軸 }\\|" in tags, "式の「|」は「\\|」で書く")
    }

    /**
     * エラー定義一覧のマークダウン（docs/design/basic/errors.md。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと同じ部品のビューの行から作る。
     * エラーは定義書を持たないので、ファイルは一覧の 1 つだけで、ID はリンクにしない。確認用の章（参照先の ID のままの表）は出さない。
     * エラーケースの原因は ID でなく名称で、原因の種類ごとに、データ制約・エンティティ・項目・画面は名称、前提条件はキー、状態エラーは遷移元状態。
     */
    @Test
    fun `エラー定義一覧のマークダウンは ダッシュボードと同じ列と行で 確認用の章を除いて作る`() {
        val current = designDocs(sample) { it.startsWith("basic-error-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/basic/errors.md"), current.keys.toList())

        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-error-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        assertEquals(listOf("エラー種別", "エラーケース", "確認用: エラーケース"), dashboard.sections.map { it.definition.label })
        val text = current.getValue("docs/design/basic/errors.md")
        val list = markdownTables(text)
        val sections = dashboard.sections.filter { !it.definition.label.startsWith("確認用") }
        assertEquals(sections.map { it.definition.label }, list.keys.toList())
        sections.forEach { section ->
            val table = list.getValue(section.definition.label)
            assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first, section.definition.label)
            assertEquals(section.rows.map { it.id }, table.second, section.definition.label)
        }
        assertTrue("確認用" !in text, "確認用の章は出さない")
        assertEquals(listOf("エラー種別", "発生タイミング", "表示場所"), list.getValue("エラー種別").first.drop(1))
        assertEquals(listOf("アクション", "エラー種別", "原因の種類", "原因", "エラー表示項目", "メッセージ"), list.getValue("エラーケース").first.drop(1))
        // エラー種別は、生成定義に書いた順（入力エラーが先頭）。エラーケースは ID の順（アクション定義書のエラーケースと同じ）
        assertEquals("ERK-input", list.getValue("エラー種別").second.first())
        assertTrue("| ERK-input-rule | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ |" in text, "発生タイミングは画面のボタン（送信・確定）で書く")
        // 原因: データ制約は名称で、入力値が原因ならエラー表示項目（入力パラメータの名称）も出す
        assertTrue("| ERR-register-todo.check.due-not-before-created | TODOを登録する | 入力値が原因の制約違反 | データ制約 | 期限は作成日以降であること | 期限 |" in text, "データ制約は名称")
        // 状態エラーは遷移元状態（そのアクションを実行できる状態。複数のことがある）
        assertTrue("| ERR-complete-todo.state | TODOを完了する | 状態エラー | 遷移元状態 | 対応中 |" in text, "状態エラーは遷移元状態")
        assertTrue("| ERR-cancel-todo.state | TODOを中止する | 状態エラー | 遷移元状態 | 未着手, 対応中, 中断 |" in text, "遷移元状態が複数")
        assertTrue("| ERR-complete-todo.not-found | TODOを完了する | 対象データなし（ID 指定） | エンティティ | TODO |" in text, "対象データなしはエンティティの名称")
        assertTrue("| ERR-complete-todo.no-open-task | TODOを完了する | 事前条件エラー | 前提条件 | no-open-task |" in text, "前提条件はキー")
        assertTrue("| ERR-complete-todo.token | TODOを完了する | 二重送信・タイムアウト | 画面 | TODOを完了する |" in text, "二重送信は画面の名称")
        assertTrue(Regex("""\| (ENT|FLD|TRN|PRE|RUL|SCR|PRM)-""").find(text) == null, "原因とエラー表示項目は ID で出さない")
    }

    /**
     * メッセージ定義一覧のマークダウン（docs/design/basic/messages.md。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと同じ部品のビューの行から作る。
     * メッセージは定義書を持たないので、ファイルは一覧の 1 つだけで、ID はリンクにしない。確認用の章（参照先の ID とコードのままの表）は出さない。
     * プレースホルダ（ID を持たない）は箇条書き。エラーと通知のメッセージ（メッセージキーを持つ）と、バリデーションメッセージ（チェック種別を持つ）は、表を分けて、合わせて全件。
     */
    @Test
    fun `メッセージ定義一覧のマークダウンは ダッシュボードと同じ列と行で 確認用の章を除いて作る`() {
        val current = designDocs(sample) { it.startsWith("basic-message-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/basic/messages.md"), current.keys.toList())

        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-message-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        assertEquals(listOf("プレースホルダ", "エラーと通知のメッセージ", "バリデーションメッセージ", "確認用: メッセージ"), dashboard.sections.map { it.definition.label })
        val text = current.getValue("docs/design/basic/messages.md")
        val list = markdownTables(text)
        val tables = dashboard.sections.filter { it.definition.label in setOf("エラーと通知のメッセージ", "バリデーションメッセージ") }
        assertEquals(tables.map { it.definition.label }, list.keys.toList())
        tables.forEach { section ->
            val table = list.getValue(section.definition.label)
            assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first, section.definition.label)
            assertEquals(section.rows.map { it.id }, table.second, section.definition.label)
        }
        // 2 つの表で、確認用の表（全件）と同じ行
        assertEquals(dashboard.sections.last().rows.map { it.id }.toSet(), tables.flatMap { it.rows.map { r -> r.id } }.toSet())
        assertEquals(dashboard.sections.last().rows.size, tables.sumOf { it.rows.size })
        assertTrue("確認用" !in text, "確認用の章は出さない")
        assertEquals(listOf("メッセージ種別", "メッセージキー", "メッセージ", "生成元の種類", "生成元"), list.getValue("エラーと通知のメッセージ").first.drop(1))
        assertEquals(listOf("アクション", "入力パラメータ", "チェック種別", "メッセージ"), list.getValue("バリデーションメッセージ").first.drop(1))
        // プレースホルダは、テキストに書く形と意味の箇条書き
        assertTrue("## プレースホルダ\n\n- {id}: 対象エンティティの ID" in text, text.substringAfter("## プレースホルダ").take(200))
        assertTrue("- {no}: 受付番号（ログとの照合用）\n" in text)
        // 生成元は名称（前提条件はキー、状態遷移は遷移元状態）
        assertTrue("| MSG-cancel-todo.state | 状態エラー | cancel-todo.state |" in text && "| 遷移元状態 | 未着手, 対応中, 中断 |" in text, "状態遷移は遷移元状態")
        assertTrue("| 前提条件 | no-open-task |" in text, "前提条件はキー")
        assertTrue("| MSG-check.due-not-before-created | 制約違反 | check.due-not-before-created | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です | データ制約 | 期限は作成日以降であること |" in text)
        assertTrue("| MSG-register-todo.done | 完了通知 | register-todo.done | TODOを登録しました（{id}） | アクション | TODOを登録する |" in text)
        assertTrue("| 対象データなし |" in text, "エラー種別と同じ名前（対象データなし）")
        // バリデーションメッセージは、アクション・入力パラメータの名称と、チェック種別の名前
        assertTrue("| MSG-input.add-category.name.required | カテゴリを追加する | カテゴリ名 | 必須チェック | カテゴリ名を入力してください |" in text)
        assertTrue("| 重複チェック |" in text && "| 日付形式チェック |" in text && "| 桁数チェック |" in text && "| 形式チェック |" in text)
        assertTrue(Regex("""\| (ENT|FLD|TRN|PRE|RUL|ACT|PRM)-""").find(text) == null, "生成元・アクション・入力パラメータは ID で出さない")
    }

    /**
     * 型定義一覧のマークダウン（docs/design/basic/types.md。scripts/design-docs.py が作り直す）は、レポートが、ダッシュボードと同じ部品のビューの行から作る。
     * 型は定義書を持たないので、ファイルは一覧の 1 つだけで、ID はリンクにしない。確認用の章（生成元・属性の状態・根拠と、コードのままの表）は出さない。
     * 型名は業務モデルの型の名前の # の後ろ、基本型は名前、選択肢は「名称（値）」、項目は「名称（キー）」、参照先はエンティティの名称。
     */
    @Test
    fun `型定義一覧のマークダウンは ダッシュボードと同じ列と行で 確認用の章を除いて作る`() {
        val current = designDocs(sample) { it.startsWith("basic-type-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/basic/types.md"), current.keys.toList())

        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        val dashboard = Dashboards.resolve(views.dashboards.single { it.id == "basic-review-type-list" }, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        assertEquals(listOf("論理型", "確認用: 論理型"), dashboard.sections.map { it.definition.label })
        val text = current.getValue("docs/design/basic/types.md")
        val list = markdownTables(text)
        val section = dashboard.sections.first()
        assertEquals(listOf("論理型"), list.keys.toList())
        val table = list.getValue("論理型")
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, table.first)
        assertEquals(section.rows.map { it.id }, table.second)
        assertEquals(dashboard.sections.last().rows.map { it.id }, table.second, "確認用の表と同じ行")
        assertTrue("確認用" !in text, "確認用の章は出さない")
        assertEquals(listOf("型名", "基本型", "桁数", "複数行", "パターン", "表示形式", "選択肢", "参照先", "項目", "説明"), table.first.drop(1))
        assertTrue("| TYP-common.一行の文 | 一行の文 | 文字列 | 100 文字まで |" in text, "型名は # の後ろ。桁数は最大桁数から")
        assertTrue("| TYP-todo-operations.操作の記録 | 操作の記録 | 文字列 | 1 文字以上 | ● |" in text, "桁数は最小桁数から。複数行は ●")
        assertTrue("| TYP-common.カテゴリ参照 | カテゴリ参照 | 参照 |" in text && "|  | カテゴリ |  | カテゴリ一覧の ID を 1 件。" in text, "参照先はエンティティの名称")
        assertTrue("未着手（OPEN）, 対応中（IN_PROGRESS）, 中断（SUSPENDED）, 完了（CLOSED）, 中止（CANCELED）" in text, "選択肢は名称（値）")
        assertTrue("日付（date）, コメント本文（body）" in text, "項目は名称（キー）")
        assertTrue("| TYP-boolean | boolean | 真偽値 |" in text, "組込みの型は名前のまま")
        assertTrue(Regex("""\| (ENT|FLD)-""").find(text) == null, "参照先と項目は ID で出さない")
    }

    /**
     * 詳細設計のテーブルの入口は、ダッシュボード「【詳細設計】テーブル設計一覧」（全件。入力なし）。テーブル一覧の行の ID を押すと、
     * 文書ビュー「【詳細設計】テーブル設計書」（idPattern: TBL-*）が開く。マークダウン（docs/design/detail/。scripts/design-docs.py が作り直す）は、
     * レポートが、ダッシュボードと文書ビューと同じ部品のビューに、文書ビューの grid と同じ受け取る値（table）を渡して作る。確認用のセクションは出さない。
     * 読む表は名前と名称で、ID・コード・生成元・オーバーライドは確認用の表（DDL のレポートも読む表）に置く。
     */
    @Test
    fun `テーブル設計一覧の行の ID からテーブル設計書が開き マークダウンは文書ビューと同じセクションと列と行で テーブルごとに 1 ファイル作る`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        val definition = views.dashboards.single { it.id == "detail-review-table-list" }
        assertEquals("【詳細設計】テーブル設計一覧", definition.name)
        assertTrue(definition.inputs.isEmpty(), "入力を持たない")
        assertEquals(null, views.dashboards.firstOrNull { it.id == "table-definition" }, "テーブルを入力で選ぶダッシュボードは置き換えた")
        assertEquals("【詳細設計】テーブル設計書", assertNotNull(views.docView("detail-review-table-sheet")).name)
        val dashboard = Dashboards.resolve(definition, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val section = dashboard.sections.single()
        assertTrue(section.error == null && section.pending.isEmpty())
        val ids = section.rows.map { it.id }
        assertEquals(listOf("TBL-category", "TBL-tag", "TBL-todo", "TBL-todo_task", "TBL-todo_tags", "TBL-todo_comments", "TBL-todo_history"), ids)
        ids.forEach { id -> assertEquals("detail-review-table-sheet", views.elementViewFor(id, ws.index.occurrences(id), section.definition.opens)?.first?.id, id) }

        val current = designDocs(sample) { it.startsWith("detail-table-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        val names = ids.map { it.removePrefix("TBL-") }
        assertEquals(listOf("docs/design/detail/tables.md") + names.map { "docs/design/detail/tables/$it.md" }, current.keys.toList())
        // 一覧: ダッシュボードの表と同じ列と行。テーブルの ID からテーブル設計書へリンクする
        val listText = current.getValue("docs/design/detail/tables.md")
        val list = markdownTables(listText)
        assertEquals(listOf("テーブル一覧"), list.keys.toList())
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, list.getValue("テーブル一覧").first)
        assertEquals(ids, list.getValue("テーブル一覧").second)
        assertTrue("| [TBL-todo_tags](tables/todo_tags.md) | todo_tags | TODOのタグ | トランザクション | 明細テーブル | todo | 項目「タグ」 | 3 |" in listText, "生成元は基本設計の名称")
        // 設計書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行（行の無い表は「なし」）。見出しはテーブル名
        for (name in names) {
            val text = current.getValue("docs/design/detail/tables/$name.md")
            val sheet = docViewTables(sample, "TBL-$name", "detail-review-table-sheet")
            assertEquals(listOf("概要", "カラム", "索引", "外部キー", "確認用: 概要", "確認用: カラム", "確認用: 索引", "確認用: 外部キー"), sheet.keys.toList(), name)
            assertEquals(sheet.filterKeys { !it.startsWith("確認用") }, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用のセクションは出さない")
            assertTrue("# 【詳細設計】テーブル設計書: $name\n" in text, text.lines().take(3).toString())
            // 確認用の表は、読む表と同じ行
            listOf("カラム", "索引", "外部キー").forEach { assertEquals(sheet.getValue(it).second, sheet.getValue("確認用: $it").second, "$name $it") }
        }
        val todo = current.getValue("docs/design/detail/tables/todo.md")
        assertTrue("| COL-todo.title | 02 | title | タイトル | VARCHAR(100) | ● |" in todo, "データ型は型対応表に最大桁数を入れる。NOT NULL は基本設計の必須")
        assertTrue("| COL-todo.status | 06 | status | ステータス | VARCHAR | ● |  | OPEN |  | OPEN, IN_PROGRESS, SUSPENDED, CLOSED, CANCELED |" in todo, "初期値と CHECK 制約の値")
        assertTrue("| 登録時のシステム日付 |" in todo && "| 更新ごとに 1 加算（楽観ロックの版） |" in todo, "自動設定は名前で")
        assertTrue("| category.id |" in todo, "参照先はテーブル名.カラム名")
        assertTrue("| IDX-ix_todo_status_due_on | ix_todo_status_due_on |  | status 昇順, due_on 昇順 | ダッシュボードの「期限超過」" in todo, "人が追加した索引は書いた理由")
        assertTrue("| 外部キー fk_todo_category の参照元の検索 |" in todo, "外部キーの索引")
        val tags = current.getValue("docs/design/detail/tables/todo_tags.md")
        assertTrue("| IDX-ux_todo_tags_tag_id | ux_todo_tags_tag_id | ● | todo_id 昇順, tag_id 昇順 | 項目「タグ」の重複禁止 |" in tags, "一意索引")
        assertTrue("| FK-fk_todo_tags_todo | fk_todo_tags_todo | todo_id | todo | id | CASCADE（親の行と一緒に削除） |" in tags)
        assertTrue("## 索引\n\nなし\n" in current.getValue("docs/design/detail/tables/category.md"), "索引の無いテーブルは「なし」")
        // ID は行の ID の列だけ（ほかの列は、名前と名称）
        val idCells = current.values.flatMap { text -> text.lines().filter { it.startsWith("| ") }.flatMap { line -> line.split(" | ").drop(1) } }
            .filter { Regex("""\b(TBL|COL|IDX|FK|SQL|TYP|ENT|FLD)-""").containsMatchIn(it) }
        assertEquals(emptyList(), idCells)
    }

    /**
     * 詳細設計のテーブルアクセスの入口は、ダッシュボード「【詳細設計】テーブルアクセス設計一覧」（Mapper の全件。入力なし）。Mapper 一覧の行の ID を押すと、
     * 文書ビュー「【詳細設計】テーブルアクセス設計書」（idPattern: ACC-*）が開く。マークダウン（docs/design/detail/。scripts/design-docs.py が作り直す）は、
     * レポートが、ダッシュボードと文書ビューと同じ部品のビューに、文書ビューの grid と同じ受け取る値（mapper）を渡して作る。確認用のセクションは出さない。
     * 読む表は名前と名称で、条件と更新カラムは SQL に近い書き方。処理種別のコードと、テーブル・生成元・前提条件・データ制約の ID は確認用の表に置く。
     */
    @Test
    fun `テーブルアクセス設計一覧の行の ID からテーブルアクセス設計書が開き マークダウンは文書ビューと同じセクションと列と行で Mapper ごとに 1 ファイル作る`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        val definition = views.dashboards.single { it.id == "detail-review-access-list" }
        assertEquals("【詳細設計】テーブルアクセス設計一覧", definition.name)
        assertTrue(definition.inputs.isEmpty(), "入力を持たない")
        assertEquals("【詳細設計】テーブルアクセス設計書", assertNotNull(views.docView("detail-review-access-sheet")).name)
        val dashboard = Dashboards.resolve(definition, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val section = dashboard.sections.single()
        assertTrue(section.error == null && section.pending.isEmpty())
        val ids = section.rows.map { it.id }
        assertEquals(listOf("ACC-category", "ACC-tag", "ACC-todo-task", "ACC-todo"), ids)
        ids.forEach { id -> assertEquals("detail-review-access-sheet", views.elementViewFor(id, ws.index.occurrences(id), section.definition.opens)?.first?.id, id) }

        val current = designDocs(sample) { it.startsWith("detail-access-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        val names = ids.map { it.removePrefix("ACC-") }
        assertEquals(listOf("docs/design/detail/table-access.md") + names.map { "docs/design/detail/table-access/$it.md" }, current.keys.toList())
        // 一覧: ダッシュボードの表と同じ列と行。Mapper の ID からテーブルアクセス設計書へリンクする
        val listText = current.getValue("docs/design/detail/table-access.md")
        val list = markdownTables(listText)
        assertEquals(listOf("Mapper 一覧"), list.keys.toList())
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, list.getValue("Mapper 一覧").first)
        assertEquals(ids, list.getValue("Mapper 一覧").second)
        assertTrue("| [ACC-todo](table-access/todo.md) | TodoMapper | TODOのテーブルアクセス | エンティティ「TODO」 | todo, todo_tags, todo_comments, todo_history | 29 |" in listText, "生成元は基本設計の名称、テーブルは名前")
        // 設計書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行。見出しは Mapper 名
        for (name in names) {
            val text = current.getValue("docs/design/detail/table-access/$name.md")
            val sheet = docViewTables(sample, "ACC-$name", "detail-review-access-sheet")
            assertEquals(listOf("概要", "メソッド一覧", "検索系メソッド", "更新系メソッド", "確認用: Mapper", "確認用: メソッド"), sheet.keys.toList(), name)
            assertEquals(sheet.filterKeys { !it.startsWith("確認用") }, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用のセクションは出さない")
            // メソッドは、検索系と更新系のどちらか一方にだけ出る。確認用の表は、メソッド一覧と同じ行
            val methods = sheet.getValue("メソッド一覧").second
            assertEquals(methods.sorted(), (sheet.getValue("検索系メソッド").second + sheet.getValue("更新系メソッド").second).sorted(), name)
            assertEquals(methods, sheet.getValue("確認用: メソッド").second, name)
            assertEquals(listOf("ACC-$name"), sheet.getValue("確認用: Mapper").second, name)
        }
        val todo = current.getValue("docs/design/detail/table-access/todo.md")
        assertTrue("# 【詳細設計】テーブルアクセス設計書: TodoMapper\n" in todo, todo.lines().take(3).toString())
        assertTrue("| MTH-todo.findById | findById | 検索 | todo | アクション「TODOにコメントを追加する」, " in todo, "呼び出し元はアクションの名称")
        assertTrue("tags IN :tags（todo_tags で判定。:tags が空なら条件にしない）, category = :category（:category が空なら条件にしない）, status IN ('OPEN', 'IN_PROGRESS'), due_on IS NOT NULL, due_on < :today | due_on NULLS LAST |" in todo,
            "検索条件とソート順は SQL に近い書き方")
        assertTrue("| countTodoDashboardOverdue | 件数取得 | 件数 |  | selectTodoDashboardOverdue と同じ |" in todo, "件数取得は、同じ検索条件のメソッドを名前で")
        assertTrue("| todo_tags（seq 順）, todo_comments（seq 順）, todo_history（seq 順）, todo_task（seq 順。deleted = false） | category → category.name, tags → tag.name, follows → todo.title |" in todo,
            "同時に取得する明細と、名称を取得する参照")
        assertTrue("| maxId | 最大値取得 | id の最大値 |  | id LIKE 'TODO-%' |  |  |  | 採番（'TODO-' + 3 桁の連番） |" in todo, "採番")
        assertTrue("title = :title（:title が NULL でないとき）" in todo && "category = NULL（:clear.category = true のとき）" in todo, "条件つきの更新カラム")
        assertTrue("| completeTodo | 更新 | todo | completed_on = :date, result = :result, status = 'CLOSED', updated_on = システム日付, version = 現在の version + 1 | id = :id |" in todo,
            "パラメータ・決まった値・自動で入る値")
        val task = current.getValue("docs/design/detail/table-access/todo-task.md")
        assertTrue("| deleteTodoTaskTasksRow | 更新（論理削除） | todo_task | deleted = true | todo_id = :id, seq = :row, deleted = false |" in task, "論理削除")
        assertTrue("| todo（todo.id = todo_task.todo_id） | todo_id = :todoId, todo.status = 'CLOSED', done = false, deleted = false |" in task, "結合するテーブル")
        assertTrue("前提条件 no-open-task のチェック（0 件であること）" in task && "データ制約「完了したTODOには、済んでいない作業項目が無いこと」のチェック（0 件であること）" in task)
        assertTrue("採番（親の ID + '-S' + 2 桁の連番）" in task, "親の ID からの採番")
        assertTrue("| todo の件数（category.id × todo.status ごと） |" in current.getValue("docs/design/detail/table-access/category.md"), "集計")
        // ID は行の ID の列だけ（ほかの列は、名前と名称）
        val idCells = current.values.flatMap { text -> text.lines().filter { it.startsWith("| ") }.flatMap { line -> line.split(" | ").drop(1) } }
            .filter { Regex("""\b(ACC|MTH|TBL|COL|ENT|ACT|QRY|SCR|PRE|RUL)-""").containsMatchIn(it) }
        assertEquals(emptyList(), idCells)
    }

    /**
     * 詳細設計の状態の型の入口は、ダッシュボード「【詳細設計】状態チェック設計一覧」（全件。入力なし）。一覧の行の ID を押すと、
     * 文書ビュー「【詳細設計】状態チェック設計書」（idPattern: ENM-*）が開く。マークダウン（docs/design/detail/。scripts/design-docs.py が作り直す）は、
     * レポートが、ダッシュボードと文書ビューと同じ部品のビューに、文書ビューの grid と同じ受け取る値（status）を渡して作る。確認用のセクションは出さない。
     * 状態チェックの行は基本設計の状態遷移で、遷移元状態・遷移先状態は詳細設計の定数名。その値は、詳細設計のレコードの遷移（entries・transitions）と同じ。
     */
    @Test
    fun `状態チェック設計一覧から設計書が開き マークダウンは文書ビューと同じ表で 状態チェックはレコードの遷移と同じ`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        val definition = views.dashboards.single { it.id == "detail-review-status-list" }
        assertEquals("【詳細設計】状態チェック設計一覧", definition.name)
        assertTrue(definition.inputs.isEmpty(), "入力を持たない")
        assertEquals("【詳細設計】状態チェック設計書", assertNotNull(views.docView("detail-review-status-sheet")).name)
        val dashboard = Dashboards.resolve(definition, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val section = dashboard.sections.single()
        assertTrue(section.error == null && section.pending.isEmpty())
        val ids = section.rows.map { it.id }
        assertEquals(listOf("ENM-todo-lifecycle"), ids)
        ids.forEach { id -> assertEquals("detail-review-status-sheet", views.elementViewFor(id, ws.index.occurrences(id), section.definition.opens)?.first?.id, id) }

        val current = designDocs(sample) { it.startsWith("detail-status-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/detail/status.md", "docs/design/detail/status/todo-lifecycle.md"), current.keys.toList())
        val listText = current.getValue("docs/design/detail/status.md")
        val list = markdownTables(listText)
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, list.getValue("状態の型の一覧").first)
        assertEquals(ids, list.getValue("状態の型の一覧").second)
        assertTrue("| [ENM-todo-lifecycle](status/todo-lifecycle.md) | TodoStatus | TODO | status | OPEN | CLOSED, CANCELED | 5 | 1 |" in listText, listText)

        val text = current.getValue("docs/design/detail/status/todo-lifecycle.md")
        val sheet = docViewTables(sample, "ENM-todo-lifecycle", "detail-review-status-sheet")
        assertEquals(listOf("概要", "定数", "判定メソッド", "状態チェック", "確認用: 型と遷移", "確認用: 定数"), sheet.keys.toList())
        assertEquals(sheet.filterKeys { !it.startsWith("確認用") }, markdownTables(text))
        assertTrue("確認用" !in text, "確認用のセクションは出さない")
        assertTrue("# 【詳細設計】状態チェック設計書: TodoStatus\n" in text, text.lines().take(3).toString())
        assertEquals(sheet.getValue("定数").second, sheet.getValue("確認用: 定数").second, "確認用の定数の表は、読む表と同じ行")
        assertTrue("| ENC-todo-OPEN | OPEN | 未着手 | OPEN | isTodoActive | 状態「未着手」 |" in text, "定数は定数名・名称・コード値・判定メソッド")
        assertTrue("| ENG-todo-ACTIVE | isTodoActive | 未完了 | OPEN, IN_PROGRESS, SUSPENDED | 状態グループ「未完了」 |" in text)

        // 状態チェックの行（基本設計の状態遷移）と値は、詳細設計のレコードの遷移と同じ（遷移元状態は集合として比べる）
        val record = raw(Files.readString(sample.resolve("design/detail/final/status/todo-lifecycle.yaml")))
        val constants = (record["constants"] as List<*>).associate { c -> (c as Map<*, *>).let { it["id"].toString() to it["constant"].toString() } }
        fun names(value: Any?): Set<String> = when (value) {
            null -> emptySet()
            is List<*> -> value.map { constants.getValue(it.toString()) }.toSet()
            else -> setOf(constants.getValue(value.toString()))
        }
        val expected = ((record["entries"] as List<*>) + (record["transitions"] as List<*>)).map { it as Map<*, *> }
            .associate { it["source"].toString() to (names(it["from"]) to names(it["to"])) }
        val views2 = Views.load(sample, ws.schemas)
        val (found, occurrence) = assertNotNull(views2.elementViewFor("ENM-todo-lifecycle", ws.index.occurrences("ENM-todo-lifecycle"), null))
        val checks = Views.resolveDocument(found, occurrence.document, ws.index, loader = ws::treeOf, schemaFor = ws::schemaFor, catalog = views2, at = occurrence.path)
            .single { it.section.label == "状態チェック" }
        val rows = assertNotNull(checks.gridRows)
        assertEquals(expected.keys.toList(), rows.map { it.id }, "行はレコードの遷移の生成元と同じ順")
        rows.forEach { row ->
            fun cell(label: String): Set<String> = when (val v = row.cells.single { it.column.label == label }.value?.let(YamlIO::toAny)) {
                null -> emptySet()
                is List<*> -> v.map { it.toString() }.toSet()
                else -> setOf(v.toString())
            }
            assertEquals(expected.getValue(row.id), cell("遷移元状態") to cell("遷移先状態"), row.id)
        }
        val idCells = current.values.flatMap { t -> t.lines().filter { it.startsWith("| ") }.flatMap { line -> line.split(" | ").drop(1) } }
            .filter { Regex("""\b(ENM|ENC|ENG|LCY|STA|STG|TRN|ENT|OPS)-""").containsMatchIn(it) }
        assertEquals(emptyList(), idCells, "ID は行の ID の列だけ")
    }

    /**
     * 詳細設計の処理の入口は、ダッシュボード「【詳細設計】処理設計一覧」（全件。入力なし）。一覧の行の ID を押すと、
     * 文書ビュー「【詳細設計】処理設計書」（idPattern: PRC-*）が開く。マークダウンは、レポートが同じ部品のビューに、受け取る値（process）を渡して作る。
     * Service の引数の行はレコードの parameters で、引数名は service.arguments と同じ並び（処理フローとチェックの :名前 は、この引数名）。
     * 処理フローの行はレコードのステップと同じ順で、チェックの行はその中のチェック。列「確認メソッドのエラー表示先」が空でない行は、レコードの confirm の制約と同じ。
     */
    @Test
    fun `処理設計一覧から設計書が開き マークダウンは文書ビューと同じ表で 行はレコードのステップと同じ`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        val definition = views.dashboards.single { it.id == "detail-review-process-list" }
        assertEquals("【詳細設計】処理設計一覧", definition.name)
        assertTrue(definition.inputs.isEmpty(), "入力を持たない")
        assertEquals("【詳細設計】処理設計書", assertNotNull(views.docView("detail-review-process-sheet")).name)
        val dashboard = Dashboards.resolve(definition, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val section = dashboard.sections.single()
        assertTrue(section.error == null && section.pending.isEmpty())
        val ids = section.rows.map { it.id }
        // 並びは文書の順（ファイル名の順。edit-todo-comment.yaml が edit-todo.yaml より先）
        val files = Files.list(sample.resolve("design/detail/final/processes")).use { s -> s.map { it.fileName.toString() }.sorted().toList() }
            .map { it.removeSuffix(".yaml") }
        assertEquals(files.map { "PRC-$it" }, ids, "処理のレコードの全件")
        ids.forEach { id -> assertEquals("detail-review-process-sheet", views.elementViewFor(id, ws.index.occurrences(id), section.definition.opens)?.first?.id, id) }

        val current = designDocs(sample) { it.startsWith("detail-process-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/detail/processes.md") + files.map { "docs/design/detail/processes/$it.md" }, current.keys.toList())
        val list = markdownTables(current.getValue("docs/design/detail/processes.md"))
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, list.getValue("処理の一覧").first)
        assertEquals(ids, list.getValue("処理の一覧").second)

        val text = current.getValue("docs/design/detail/processes/complete-todo.md")
        val sheet = docViewTables(sample, "PRC-complete-todo", "detail-review-process-sheet")
        assertEquals(listOf("概要", "Service の引数", "処理フロー", "チェック", "確認用: 処理", "確認用: ステップ"), sheet.keys.toList())
        assertEquals(sheet.filterKeys { !it.startsWith("確認用") }, markdownTables(text))
        assertTrue("確認用" !in text, "確認用のセクションは出さない")
        assertTrue("# 【詳細設計】処理設計書: TODOを完了する\n" in text, text.lines().take(3).toString())
        assertTrue("| STP-complete-todo.01 | 01 | 検索 | 主キー = :id で 1 行取得する | todo | TodoMapper | findById |  | 見つからなければ NotFoundException（error.notFound.todo） |" in text)
        assertTrue("| STP-complete-todo.04 | 04 | 前提条件「version-unchanged」 | t（取得したレコード） |  | t.version = :version | Java（取得したレコード） | DB 更新前 |" in text)
        assertTrue("| ARG-complete-todo.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |" in text, "対象の ID も引数の 1 行")
        // 入力方法: 対象の ID は URL のパス、版は hidden 項目、行の番号は行のボタン、ほかは入力欄
        assertTrue("| ARG-complete-todo.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |  |  | URL のパス（{id}） |" in text)
        assertTrue("| ARG-complete-todo.version | version | 版 | version | int | int | 必須 |  |  | hidden 項目（画面表示時に取得した値） |" in text)
        assertTrue("| ARG-complete-todo.result | result | 完了結果 | result | 操作の記録 | string | 必須 |  |  | 入力欄 |" in text)
        assertTrue("| row | コメントの番号 | row | int | int | 必須 |  |  | 行のボタンの番号（URL のパラメータ。以降の画面では hidden 項目） |" in current.getValue("docs/design/detail/processes/edit-todo-comment.md"))
        assertEquals(listOf("No", "処理区分", "内容", "テーブル", "Mapper", "メソッド", "実行条件", "エラー時"), sheet.getValue("処理フロー").first.drop(1))
        // Mapper のパラメータ名（todoId）ではなく、値の出どころ（取得したレコード t のカラム）で書く
        assertTrue("| STP-todo-task.finish.06 | 06 | 更新 | id = t.todo_id の行を更新する | todo | TodoMapper | todoTaskFinish |" in current.getValue("docs/design/detail/processes/todo-task.finish.md"))

        // 処理ごとに: 処理フローの行はレコードのステップと同じ順、チェックの行はその中のチェック、確認メソッドのエラー表示先がある行は confirm の制約と同じ
        files.forEach { name ->
            val record = raw(Files.readString(sample.resolve("design/detail/final/processes/$name.yaml")))
            val steps = (record["steps"] as List<*>).map { it as Map<*, *> }
            val confirm = (record["confirm"] as List<*>).flatMap { c -> ((c as Map<*, *>)["constraints"] as List<*>? ?: emptyList<Any>()).map { (it as Map<*, *>)["constraint"].toString() } }
            val tables = docViewTables(sample, "PRC-$name", "detail-review-process-sheet")
            val parameters = (record["parameters"] as List<*>).map { it as Map<*, *> }
            assertEquals(record["service"].let { (it as Map<*, *>)["arguments"] }, parameters.map { it["name"] }, "$name の引数は service.arguments と同じ並び")
            assertEquals(parameters.map { it["id"].toString() }, tables.getValue("Service の引数").second, name)
            assertEquals(steps.map { it["id"].toString() }, tables.getValue("処理フロー").second, name)
            assertEquals(steps.filter { it["step"] == "check" }.map { it["id"].toString() }, tables.getValue("チェック").second, name)
            val sheetText = current.getValue("docs/design/detail/processes/$name.md")
            val checkLines = sheetText.substringAfter("## チェック\n").substringBefore("\n\n").lines().filter { it.startsWith("| ") }
            // チェックが無い処理は「なし」（表が無い）
            val column = checkLines.firstOrNull()?.split(" | ")?.indexOf("確認メソッドのエラー表示先")
            assertTrue(checkLines.isEmpty() || column!! > 0, "$name のチェックに列「確認メソッドのエラー表示先」がある")
            val confirmed = checkLines.drop(1).map { it.split(" | ") }.filter { it[column!!].isNotBlank() }.map { it[0].removePrefix("| ") }
            assertEquals(confirm, steps.filter { it["id"] in confirmed }.map { it["constraint"].toString() }, "$name の確認メソッドでもチェックする制約")
        }
        val idCells = current.values.flatMap { t -> t.lines().filter { it.startsWith("| ") }.flatMap { line -> line.split(" | ").drop(1) } }
            .filter { Regex("""\b(PRC|ARG|STP|MTH|ACC|PRE|RUL|ERR|MSG|ENT|ENC|ACT|PRM|TYP|TBL|FLD)-""").containsMatchIn(it) }
        assertEquals(emptyList(), idCells, "ID は行の ID の列だけ")
    }

    /**
     * 詳細設計の画面の入口は、ダッシュボード「【詳細設計】画面設計一覧」（全件。入力なし）。一覧の行の ID を押すと、
     * 文書ビュー「【詳細設計】画面設計書」（idPattern: PAGE-*）が開く。マークダウンは、レポートが同じ部品のビューに、受け取る値（page・template）を渡して作る。
     * 画面項目・ボタンとリンクの表の行は、テンプレートのコンポーネントツリーの部品の ID（UIF-・UIB-。規則ライブラリ page-ids が付ける）で、ツリーの上からの順。
     * Form の表の行は、Form の項目の ID（FFD-）で、レコードの順（Form の直下の項目 → ネストしたクラスの項目）。
     */
    @Test
    fun `画面設計一覧から設計書が開き マークダウンは文書ビューと同じ表で 行はコンポーネントツリーの部品と同じ`() {
        val ws = Workspace.open(sample)
        val views = Views.load(ws.root, ws.schemas)
        assertEquals(emptyList(), views.errors)
        val definition = views.dashboards.single { it.id == "detail-review-screen-list" }
        assertEquals("【詳細設計】画面設計一覧", definition.name)
        assertTrue(definition.inputs.isEmpty(), "入力を持たない")
        assertEquals("【詳細設計】画面設計書", assertNotNull(views.docView("detail-review-screen-sheet")).name)
        val dashboard = Dashboards.resolve(definition, LocalDate.of(2026, 12, 10), views, ws.index, ws::schemaFor, ws::treeOf, emptyMap())
        val section = dashboard.sections.single()
        assertTrue(section.error == null && section.pending.isEmpty())
        val ids = section.rows.map { it.id }
        ids.forEach { id -> assertEquals("detail-review-screen-sheet", views.elementViewFor(id, ws.index.occurrences(id), section.definition.opens)?.first?.id, id) }
        // 画面は、基本設計の画面 1 つにつき 1 つ（レコードのファイル）。並びは基本設計の画面の seq で、アクション画面の後ろに入力画面・確認画面が続く
        val records = Files.walk(sample.resolve("design/detail/final/screen-designs")).use { s -> s.filter { it.toString().endsWith(".yaml") && it.fileName.toString() != "styles.yaml" }.toList() }
            .associate { it.fileName.toString().removeSuffix(".yaml") to raw(Files.readString(it)) }
        val names = ids.filterNot { Regex("""\.(input|confirm)$""").containsMatchIn(it) }.map { it.removePrefix("PAGE-") }
        assertEquals(records.keys.sorted(), names.sorted(), "画面のレコードの全件")
        assertEquals(19, names.size)
        assertEquals(listOf("PAGE-todo-dashboard", "PAGE-todo", "PAGE-category", "PAGE-tag"), ids.take(4), "一覧画面・詳細画面が先")
        assertEquals(listOf("PAGE-edit-todo", "PAGE-edit-todo.input", "PAGE-edit-todo.confirm"), ids.dropWhile { it != "PAGE-edit-todo" }.take(3))

        val current = designDocs(sample) { it.startsWith("detail-screen-") }
        current.forEach { (path, text) -> assertEquals(Files.readString(sample.resolve(path)), text, "$path は最新（scripts/design-docs.py --apply で作り直す）") }
        assertEquals(listOf("docs/design/detail/screens.md") + names.map { "docs/design/detail/screens/$it.md" }, current.keys.toList(), "一覧の順")
        val listText = current.getValue("docs/design/detail/screens.md")
        val list = markdownTables(listText).getValue("画面の一覧")
        assertEquals(listOf("ID") + section.rows.first().cells.map { it.column.label }, list.first)
        assertEquals(ids, list.second)
        assertTrue("| [PAGE-todo](screens/todo.md) | TODO詳細 | 詳細画面 | GET | /todo/{id} | todo/detail | 広い（l） | TodoMapper.findDetail |  |  |" in listText)
        assertTrue("| [PAGE-todo-task.finish.confirm](screens/todo-task.finish.md) |" in listText, "入力画面・確認画面は、外側のアクション画面の画面設計書へリンクする")

        // 設計書: 確認用でないセクションは、文書ビューと同じ順と名前で、どの表も同じ列の見出しと行（行の無い表は「なし」）
        for (name in names) {
            val text = current.getValue("docs/design/detail/screens/$name.md")
            val sheet = docViewTables(sample, "PAGE-$name", "detail-review-screen-sheet")
            assertEquals(sheet.filterKeys { !it.startsWith("確認用") }, markdownTables(text), name)
            assertTrue("確認用" !in text, "$name: 確認用のセクションは出さない")
        }
        assertEquals(listOf("概要", "画面項目", "ボタン・リンク", "フォーム", "確認用: 画面", "確認用: コンポーネントツリー"),
            docViewTables(sample, "PAGE-todo-dashboard", "detail-review-screen-sheet").keys.toList())
        assertEquals(listOf("概要", "画面項目", "ボタン・リンク", "確認用: 画面", "確認用: コンポーネントツリー"),
            docViewTables(sample, "PAGE-todo", "detail-review-screen-sheet").keys.toList())
        assertEquals(listOf("概要") + listOf("入力画面: コメントを編集する", "確認画面: コメントを編集する（確認）").flatMap { c -> listOf("画面項目", "ボタン・リンク", "フォーム").map { "$c / $it" } } +
            listOf("Form", "確認用: 画面", "確認用: コンポーネントツリー", "確認用: Form"),
            docViewTables(sample, "PAGE-edit-todo-comment", "detail-review-screen-sheet").keys.toList())
        assertEquals(listOf("画面項目", "ボタン・リンク", "フォーム"), docViewTables(sample, "PAGE-edit-todo-comment.input", "detail-review-screen-sheet").keys.toList(),
            "入力画面の ID から開くと、そのテンプレートの表だけ")

        // 画面ごとに: 画面項目・ボタンとリンクの行は、テンプレートのコンポーネントツリーの部品（UIF-・UIB-）と同じ順。Form の行は、Form の項目（FFD-）と同じ順
        fun idsIn(node: Any?, prefix: String): List<String> = when (node) {
            is Map<*, *> -> listOfNotNull((node["id"] as? String)?.takeIf { it.startsWith(prefix) }) + node.values.flatMap { idsIn(it, prefix) }
            is List<*> -> node.flatMap { idsIn(it, prefix) }
            else -> emptyList()
        }
        for ((name, record) in records) {
            val tables = docViewTables(sample, "PAGE-$name", "detail-review-screen-sheet")
            val templates = listOfNotNull(record.takeIf { "page" in it }?.let { "" to it }, (record["input"] as Map<*, *>?)?.let { "入力画面: ${(it["page"] as Map<*, *>)["title"]} / " to it },
                (record["confirm"] as Map<*, *>?)?.let { "確認画面: ${(it["page"] as Map<*, *>)["title"]} / " to it })
            assertTrue(templates.isNotEmpty(), name)
            for ((chapter, template) in templates) {
                val body = (template["page"] as Map<*, *>)["body"]
                assertEquals(idsIn(body, "UIF-"), tables.getValue("${chapter}画面項目").second, "$name $chapter")
                assertEquals(idsIn(body, "UIB-"), tables.getValue("${chapter}ボタン・リンク").second, "$name $chapter")
            }
            record["form"]?.let { assertEquals(idsIn(it, "FFD-"), tables.getValue("Form").second, name) }
        }

        // 読む列: 配置は見出しを持つ外側の部品、表示の変換・リンク先・候補・表示条件は言葉で、Form の項目は Bean Validation のアノテーションで
        val screens = { n: String -> current.getValue("docs/design/detail/screens/$n.md") }
        assertTrue("| UIF-complete-todo.confirm.04-facts.01 | 状態の移り方 | 状態 | 表示項目 |  |  |  |  |  |  | 対応中 → 完了 |  |  |" in screens("complete-todo"))
        assertTrue("| UIF-todo.02-facts.04 |  | カテゴリ | 表示項目 | category |  |  |  |  |  |  | カテゴリ詳細（name を表示） |  |" in screens("todo"))
        assertTrue("| UIF-todo-dashboard.02-filters.01-choices | 入力条件 | タグ | 選択肢 | tags | チェックボックス |  |  |  |  |  |  | タグの name（selectAll） |" in screens("todo-dashboard"))
        assertTrue("| UIB-todo.06-actions.08 | 画面 | TODOを中止する | リンク | GET /todo/{id}/cancel-todo | TODOを中止する | セカンダリ | 未着手, 対応中, 中断 |  |" in screens("todo"))
        assertTrue("| UIC-edit-todo-comment.input.03-form | フォーム | POST /todo/{id}/edit-todo-comment/confirm | EditTodoCommentForm | row, version, from | 行の seq（パラメータ row） |" in screens("edit-todo-comment"))
        assertTrue("| FFD-edit-todo.title | EditTodoForm | title | String | @Size(min = 1, max = 100), @Pattern(regexp = \"^[^\\r\\n]*\$\") | タイトル |" in screens("edit-todo"))
        assertTrue("| FFD-edit-todo.clear.category | EditTodoClear | clear.category | Boolean |  |  |" in screens("edit-todo"), "ネストしたクラスの項目は、リクエストのパラメータ名")
        val idCells = current.values.flatMap { t -> t.lines().filter { it.startsWith("| ") }.flatMap { line -> line.split(" | ").drop(1) } }
            .filter { Regex("""\b(PAGE|UIC|UIF|UIB|FRM|FFD|FCL|SCR|ACT|PRC|PRM|MTH|ENT)-""").containsMatchIn(it) }
        assertEquals(emptyList(), idCells, "ID は行の ID の列だけ")
    }

    /** ワークスペースの入力のコピー（without は、コピーしないファイル） */
    private fun store(without: String? = null): InMemoryDocumentStore {
        val files = TodosSysdevFiles.inputs(sample).filter { it.toString().endsWith(".yaml") }
            .associate { sample.relativize(it).toString().replace('\\', '/') to Files.readString(it) }
        return InMemoryDocumentStore(files.filterKeys { it != without })
    }

    @Test
    fun `物理名と呼出先と画面入力とメッセージとセッションのオーバーライドを後段へ渡す`() {
        val input = store()
        // 基本設計のレコードへの個別のオーバーライドは、種類の違う対象を、1 つの一覧（decisions.yaml）に書く。
        // メッセージのテキストは、メッセージ（MSG-）を ID で参照する。
        // 操作は、基本設計の「操作」の項目（操作 ACT-・入力 PRM-）を ID で参照する。
        // 画面は、基本設計の「画面」の項目（画面 SCR-・絞り込み FLT-・セクションと表 SEC-・ボタン BTN-）を ID で参照する。
        // 画面で置き換えられるのは名称・説明・URL・リクエストで、入力の制約は操作の入力（PRM-）に書く（画面と処理で検査がずれない）
        input.write(DocumentId(TodosSysdevFiles.DECISIONS), TodosSysdevFiles.decisions(sample, listOf(
            "{id: BDEC-901, target: MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります（確認用）。}, reason: 文の見直し}",
            "{id: BDEC-911, target: ACT-cancel-todo, set: {label: TODOを取りやめる}, reason: 操作の名称}",
            "{id: BDEC-912, target: PRM-cancel-todo.reason, set: {maxLength: 200}, reason: 入力の上限}",
            "{id: BDEC-913, target: PRM-complete-todo.result, set: {maxLength: 123}, reason: 入力の上限}",
            "{id: BDEC-921, target: SCR-todo-dashboard, set: {label: TODO 全体の確認, url: /overview}, reason: 一覧の名称}",
            "{id: BDEC-922, target: SCR-complete-todo, set: {executeRequest: 'POST /todo/{id}/finish'}, reason: URL}",
            "{id: BDEC-923, target: BTN-todo.complete-todo, set: {label: 完了}, reason: ボタンの名称}",
        )))
        // 詳細設計のレコードへの個別のオーバーライドも、種類の違う対象を、1 つの一覧（decisions.yaml。DDEC-）に書く。
        // 物理名は、テーブル（TBL-）とカラム（COL-）を、テーブルアクセスは、グループ（ACC-）とメソッド（MTH-）を ID で参照する
        input.write(DocumentId(DETAIL_DECISIONS), """
            inputId: INPUT-detail-decisions
            decisions:
              - {id: DDEC-911, target: TBL-todo, set: {name: todo_records}, reason: 物理名}
              - {id: DDEC-912, target: COL-todo.result, set: {name: completion_result}, reason: 物理名}
              - {id: DDEC-901, target: ACC-todo, set: {mapper: TodoStore}, reason: 保存先}
              - {id: DDEC-902, target: MTH-todo.completeTodo, set: {name: saveCompletion}, reason: 呼出名}
              - {id: DDEC-903, target: PRC-complete-todo, set: {serviceClass: CompletionService, serviceMethod: finish}, reason: 呼出名}
              - {id: DDEC-904, target: SES-token, set: {key: confirmationToken}, reason: セッションのキー}
              - {id: DDEC-905, target: CTL-todo, set: {class: TodoPageController}, reason: クラス名}
              - {id: DDEC-906, target: HDL-todo.completeTodoConfirm, set: {method: reviewCompletion}, reason: メソッド名}
        """.trimIndent() + "\n" + indexes)
        val plan = Generators.plan(WorkspaceSession(input))
        assertEquals(emptyList(), plan.errors)
        fun doc(path: String) = raw(plan.outputs.single { it.document.value == path }.text)
        val access = doc("design/detail/final/table-access/todo.yaml")
        val method = rows(access, "methods").single { it["id"] == "MTH-todo.completeTodo" }
        assertEquals(listOf("TodoStore", "saveCompletion"), listOf(access["mapper"], method["name"]), "名前のオーバーライドはレコードへ直接該当する")
        assertEquals("TBL-todo", method["table"], "テーブルは ID で参照する（名前をコピーしない）")
        assertEquals("COL-todo.result", rows(method, "set").single { it["item"] == "result" }["column"])
        // テーブルとカラムの名前は、テーブルのレコードへ直接適用する（ID は変わらない）。適用したオーバーライドは、詳細設計項目一覧の decisions に残る
        val tables = doc("design/detail/final/tables.yaml")
        val todoTable = rows(tables, "tables").single { it["id"] == "TBL-todo" }
        assertEquals(listOf("todo_records", "todo"), listOf(todoTable["name"], todoTable["originalName"]))
        assertEquals("completion_result", rows(todoTable, "columns").single { it["id"] == "COL-todo.result" }["name"])
        assertEquals(setOf("TBL-todo" to "DDEC-911", "COL-todo.result" to "DDEC-912"),
            rows(tables, "decisions").map { applied -> applied["target"] to rows(applied, "selected").single().let { map(it, "source")["id"] } }.toSet())
        val mapperSql = plan.outputs.single { it.document.value == "design/program/final/application-access.yaml" }.text
        assertTrue("todo_records" in mapperSql && "completion_result" in mapperSql, "物理名のオーバーライドは、テーブルの項目から Mapper のプログラム設計へ届く")
        val process = doc("design/detail/final/processes/complete-todo.yaml")
        // ステップは、Mapper のメソッドとメッセージを ID で参照する（名前とテキストはコピーしない）。変更後の名前とテキストは、参照先のレコードと、下流のプログラム設計に出る
        assertEquals("MTH-todo.completeTodo", rows(process, "steps").first { it["step"] == "write" }["call"])
        assertEquals("MSG-complete-todo.no-open-task", rows(process, "steps").single { it["precondition"] == "PRE-complete-todo.no-open-task" }["message"])
        assertEquals(listOf<Any?>("CompletionService", "finish"), map(process, "service").let { listOf(it["class"], it["method"]) })
        val serviceBindings = plan.outputs.single { it.document.value == "design/program/final/application-service-bindings.yaml" }.text
        val servicePrograms = plan.outputs.single { it.document.value == "design/program/final/application-service-programs.yaml" }.text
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
        val web = plan.outputs.single { it.document.value == "design/program/final/application-web.yaml" }.text
        assertEquals(emptyList(), listOf("CompletionService.finish", "TodoPageController", "handler: reviewCompletion", "- confirmationToken", "key: confirmationToken").filter { it !in web }, "変更後の名前とキーが、Web のプログラム設計に届く")
        assertTrue("TodoController" !in web && "completeTodoConfirm" !in web, "変更前の名前は残らない")
        val form = map(doc("design/detail/final/screen-designs/operations/complete-todo.yaml"), "form")
        val result = rows(form, "fields").single { it["name"] == "result" }
        assertEquals(123, rows(result, "validations").single { it["name"] == "Size" }["max"])
        val validation = rows(doc("design/basic/final/messages.yaml"), "messages").filter { it["input"] == "PRM-complete-todo.result" }
        assertTrue(validation.any { it["check"] == "length" && "123" in it["text"].toString() }, validation.toString())
        val formMessages = rows(doc("design/program/final/application-web-forms.yaml"), "validationMessages").associate { it["key"] to it["text"] }
        assertTrue("123" in formMessages["validation.Size.completeTodoForm.result"].toString(), "入力バリデーションのキーは、Form のプログラム設計が組み立てる")
        // 画面の項目に該当して、適用したオーバーライドがレコードに残る。エラーメッセージは項目にコピーせず、前提を ID で参照する（文はメッセージ定義書が持つ）
        val screen = doc("design/basic/final/screens/complete-todo.yaml")
        assertEquals("POST /todo/{id}/finish", map(screen, "execute")["request"])
        assertEquals(listOf(listOf("BDEC-922")), rows(screen, "decisions").map { it["by"] })
        assertEquals("PRE-complete-todo.no-open-task", rows(map(screen, "execute"), "refusals").single { it["key"] == "complete-todo.no-open-task" }["precondition"])
        assertEquals(listOf("TODO 全体の確認", "/overview"), doc("design/basic/final/screens/todo-dashboard.yaml").let { listOf(it["label"], it["url"]) })
        // ボタンの名称は、この画面でだけ変わる（ほかの画面のボタンと、操作の名称は変わらない）
        assertEquals("完了", rows(doc("design/basic/final/screens/todo.yaml"), "buttons").single { it["id"] == "BTN-todo.complete-todo" }["label"])
        // 詳細設計の画面設計書まで届く（詳細画面のそのボタンだけが変わり、操作の名称をコピーするほかの箇所は変わらない）
        val detailDesign = plan.outputs.single { it.document.value == "design/detail/final/screen-designs/details/todo.yaml" }.text
        assertTrue(Regex("""operation: ACT-complete-todo\n\s+label: 完了\n""").containsMatchIn(detailDesign), "詳細画面のボタン")
        assertTrue("label: TODOを完了する" in detailDesign, "状態の履歴の操作の名称は変わらない")
        val listDesign = plan.outputs.single { it.document.value == "design/detail/final/screen-designs/lists/todo-dashboard.yaml" }.text
        assertTrue(Regex("""operation: ACT-complete-todo\n\s+label: TODOを完了する\n""").containsMatchIn(listDesign), "一覧画面の行のボタンは変わらない")
        // 一覧画面はテンプレートのレコード（PAGE-）。画面（SCR-）を参照し、画面の名称と URL のオーバーライドが届く
        assertTrue("id: PAGE-todo-dashboard\nsource: SCR-todo-dashboard\n" in listDesign && "title: TODO 全体の確認\n" in listDesign && "action: GET /overview\n" in listDesign, listDesign.take(400))
        // 画面遷移のレコードは、画面を ID で参照するだけで、名称も URL もコピーしない
        val navigation = rows(doc("design/basic/final/transitions.yaml"), "transitions")
        assertTrue(navigation.any { it["from"] == "SCR-todo-dashboard" } && "TODO 全体の確認" !in navigation.toString() && "/overview" !in navigation.toString())
        // 操作への個別のオーバーライドは、項目に該当して、適用したオーバーライドがレコードに残り、詳細設計まで届く（詳細設計は操作を項目から読む）
        val operation = doc("design/basic/final/operations/cancel-todo.yaml")
        assertEquals("TODOを取りやめる", operation["label"])
        assertEquals(200, rows(operation, "inputs").single { it["id"] == "PRM-cancel-todo.reason" }["maxLength"])
        assertEquals(setOf(listOf("BDEC-911"), listOf("BDEC-912")), rows(operation, "decisions").map { it["by"] }.toSet())
        assertEquals("TODOを取りやめる", doc("design/detail/final/processes/cancel-todo.yaml")["label"])
        val cancelForm = map(doc("design/detail/final/screen-designs/operations/cancel-todo.yaml"), "form")
        assertEquals(200, rows(rows(cancelForm, "fields").single { it["name"] == "reason" }, "validations").single { it["name"] == "Size" }["max"])
        assertEquals("validated", doc("design/detail/composed/review.yaml")["status"])
        plan.outputs.forEach { input.write(it.document, it.text) }
        assertTrue(Generators.plan(WorkspaceSession(input)).upToDate, "オーバーライド後の二度目の生成は同じ結果になる")
    }

    @Test
    fun `存在しない対象と選択先と不正な型と識別子変更では前回の出力を保存したまま止まる`() {
        // Controller・ハンドラ・セッション属性へのオーバーライド（decisions.yaml）は、
        // 存在しない対象・スキーマに無いキー・対象に合わないキーで止まる
        val cases = listOf(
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
            input.write(DocumentId(file), text + indexes)
            val id = DocumentId("design/detail/final/processes/complete-todo.yaml")
            val before = input.read(id)?.text
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(plan.errors.isNotEmpty(), corrections)
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            assertEquals(before, input.read(id)?.text)
        }
        // テーブルの種類（TBL-・COL-・IDX-・FK-・SQL-）へのオーバーライドは、入力バリデーションが、set のキーと値の種類（文字・真偽値）を絞る。
        // 値の中身（選択肢に無い値・存在しない参照先）は、入力のスキーマでは止まらない。
        // オーバーライドの後のテーブルの確定値の検証（system-final）が、生成の定義のエラーとして止める
        val tableCases = listOf(
            "{id: DDEC-901, target: COL-todo.title, set: {sqlType: SQL-nothing}, reason: 検証}" to "SQL-nothing",
            "{id: DDEC-901, target: FK-fk_todo_category, set: {onDelete: wrong}, reason: 検証}" to "wrong",
        )
        for ((correction, expected) in tableCases) {
            val input = store()
            input.write(DocumentId(DETAIL_DECISIONS), "inputId: INPUT-detail-decisions\ndecisions: [$correction]\n" + indexes)
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(plan.errors.any { it.startsWith("system-final") && "design/detail/final/tables.yaml" in it && expected in it }, "$correction: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
        }
        // 真偽値で書く値に書いた、種類の違う値（notNull: maybe）は、入力のスキーマ（set の値の型）が先に止める（system-final には届かない）
        store().also { it.write(DocumentId(DETAIL_DECISIONS), "inputId: INPUT-detail-decisions\ndecisions: [{id: DDEC-901, target: COL-category.name, set: {notNull: maybe}, reason: 検証}]\n" + indexes) }.let { input ->
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(plan.errors.any { it.startsWith("detail-document-input-gate") &&
                "design/detail/inputs/decisions.yaml:[decisions, 0, set, notNull]: 「NOT NULL」は真偽値である必要があります（現在値: maybe）" in it }, plan.errors.toString())
            assertTrue(plan.errors.none { it.startsWith("system-final.input") }, plan.errors.toString())
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
        }
        // 操作の項目へのオーバーライド: 無い対象・入力以外の項目・書けないキー・識別する値・振る舞い・対象に合わないキーは、どれも止める
        val operationCases = listOf(
            "{id: BDEC-test, target: ACT-missing, set: {label: 不明}, reason: 検証}" to "ACT-missing",
            "{id: BDEC-test, target: PRM-complete-todo.missing, set: {maxLength: 5}, reason: 検証}" to "PRM-complete-todo.missing",
            "{id: BDEC-test, target: EFF-complete-todo.01, set: {label: 不明}, reason: 検証}" to "target",
            "{id: BDEC-test, target: ACT-complete-todo, set: {typo: 不明}, reason: 検証}" to "typo",
            "{id: BDEC-test, target: PRM-complete-todo.result, set: {key: other}, reason: 検証}" to "correction-keeps-identity",
            "{id: BDEC-test, target: ACT-complete-todo, set: {effects: []}, reason: 検証}" to "correction-keeps-behavior",
            "{id: BDEC-test, target: ACT-complete-todo, set: {maxLength: 5}, reason: 検証}" to "correction-fits-operation",
        )
        for ((correction, expected) in operationCases) {
            val input = store()
            input.write(DocumentId(TodosSysdevFiles.DECISIONS), TodosSysdevFiles.decisions(sample, listOf(correction)))
            val id = DocumentId("design/detail/final/processes/complete-todo.yaml")
            val before = input.read(id)?.text
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(expected in plan.errors.joinToString("\n"), "$correction: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            assertEquals(before, input.read(id)?.text)
        }
        // 画面の項目へのオーバーライド: 無い対象・その対象では置き換えられない値・書けないキー（入力の制約など）は、どれも止める
        val screenCases = listOf(
            "{id: BDEC-test, target: BTN-missing, set: {label: 不明}, reason: 検証}" to "BTN-missing",
            "{id: BDEC-test, target: SCR-complete-todo, set: {url: /x}, reason: 検証}" to "url は、この対象では置き換えられません",
            "{id: BDEC-test, target: SCR-todo, set: {executeRequest: POST /x}, reason: 検証}" to "executeRequest は、この対象では置き換えられません",
            "{id: BDEC-test, target: SCR-start-todo, set: {backRequest: POST /x}, reason: 検証}" to "backRequest は、この対象では置き換えられません",
            "{id: BDEC-test, target: SCR-complete-todo.confirm, set: {label: 不明}, reason: 検証}" to "label は、この対象では置き換えられません",
            "{id: BDEC-test, target: BTN-todo.edit-todo, set: {request: GET /x}, reason: 検証}" to "correction-fits-part",
            "{id: BDEC-test, target: SCR-complete-todo.input, set: {maxLength: 3}, reason: 検証}" to "maxLength",
            // 画面の部品にも操作にも無い種類の対象（前提 PRE-）は、対象にできない
            "{id: BDEC-test, target: PRE-complete-todo.no-open-task, set: {label: 不明}, reason: 検証}" to "target",
        )
        for ((correction, expected) in screenCases) {
            val input = store()
            input.write(DocumentId(TodosSysdevFiles.DECISIONS), TodosSysdevFiles.decisions(sample, listOf(correction)))
            val id = DocumentId("design/detail/final/processes/complete-todo.yaml")
            val before = input.read(id)?.text
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(expected in plan.errors.joinToString("\n"), "$correction: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            assertEquals(before, input.read(id)?.text)
        }
    }

    @Test
    fun `テーブルとカラムと ほかの種類へのオーバーライドを 1 つの一覧に書くと それぞれのレコードに すべて適用される`() {
        // テーブル・カラム・外部キー・索引・型対応表の行（detail-tables）と、処理（detail-processes）・状態の型（detail-status）を、1 つの decisions に並べる
        val input = store()
        input.write(DocumentId(DETAIL_DECISIONS), """
            inputId: INPUT-detail-decisions
            decisions:
              - {id: DDEC-901, target: TBL-todo, set: {name: todo_records, primaryKeyName: pk_records}, reason: 物理名}
              - {id: DDEC-902, target: COL-todo.title, set: {name: subject, notNull: true}, reason: 物理名}
              - {id: DDEC-903, target: PRC-complete-todo, set: {serviceMethod: finish}, reason: 呼出名}
              - {id: DDEC-904, target: FK-fk_todo_category, set: {name: fk_todo_group, onDelete: restrict}, reason: 使われている分類は削除させない}
              - {id: DDEC-905, target: IDX-ix_todo_category, set: {name: ix_todo_group}, reason: 索引名}
              - {id: DDEC-906, target: ENM-todo-lifecycle, set: {enum: TaskState}, reason: 型の名前}
              - {id: DDEC-907, target: SQL-common.文章, set: {sql: VARCHAR(4000)}, reason: 長さを決める}
        """.trimIndent() + "\n" + indexes)
        val plan = Generators.plan(WorkspaceSession(input))
        assertEquals(emptyList(), plan.errors)
        fun doc(path: String) = raw(plan.outputs.single { it.document.value == path }.text)
        // テーブルの種類（detail-tables）。名前を変えても、レコードの ID と出どころは変わらない
        val tables = doc("design/detail/final/tables.yaml")
        val todo = rows(tables, "tables").single { it["id"] == "TBL-todo" }
        assertEquals(listOf("todo_records", "pk_records", "ENT-todo", "todo", "todo"), listOf(todo["name"], todo["primaryKeyName"], todo["source"], todo["entity"], todo["originalName"]))
        val title = rows(todo, "columns").single { it["id"] == "COL-todo.title" }
        assertEquals(listOf("subject", true, "FLD-todo.title", "title", 100), listOf(title["name"], title["notNull"], title["source"], title["item"], title["maxLength"]))
        assertEquals(listOf("fk_todo_group", "restrict"), rows(todo, "foreignKeys").single { it["id"] == "FK-fk_todo_category" }.let { listOf(it["name"], it["onDelete"]) })
        assertEquals("ix_todo_group", rows(todo, "indexes").single { it["id"] == "IDX-ix_todo_category" }["name"])
        assertEquals("VARCHAR(4000)", rows(tables, "mappings").single { it["id"] == "SQL-common.文章" }["sql"])
        // 適用したオーバーライドは、詳細設計項目一覧の decisions に残る（ほかの種類のオーバーライドは、テーブルには残らない）
        assertEquals(setOf("DDEC-901", "DDEC-902", "DDEC-904", "DDEC-905", "DDEC-907"),
            rows(tables, "decisions").flatMap { applied -> rows(applied, "selected").map { map(it, "source")["id"] } }.toSet())
        // 処理（detail-processes）と状態の型（detail-status）
        assertEquals("finish", map(doc("design/detail/final/processes/complete-todo.yaml"), "service")["method"])
        val status = doc("design/detail/final/status/todo-lifecycle.yaml")
        assertEquals(listOf<Any?>("TaskState", listOf(listOf("DDEC-906"))), listOf(status["enum"], rows(status, "decisions").map { it["by"] }))
        // 下流（Mapper のプログラム設計）まで、物理名が届く
        val access = plan.outputs.single { it.document.value == "design/program/final/application-access.yaml" }.text
        assertTrue("todo_records" in access && "subject" in access, "物理名のオーバーライドは、Mapper のプログラム設計へ届く")
        assertEquals("validated", doc("design/detail/composed/review.yaml")["status"])
        // 1 件でも対象が無いと、テーブルの種類のレコードを作る定義が止める（ほかの種類のオーバーライドに紛れて、読まれないことはない）
        for (target in listOf("TBL-nothing", "COL-todo.nothing", "IDX-nothing", "FK-nothing", "SQL-nothing")) {
            val missing = store()
            missing.write(DocumentId(DETAIL_DECISIONS), "inputId: INPUT-detail-decisions\ndecisions: [" +
                "{id: DDEC-908, target: PRC-complete-todo, set: {serviceMethod: finish}, reason: 検証}, {id: DDEC-909, target: $target, set: {${if (target.startsWith("SQL-")) "sql" else "name"}: other}, reason: 検証}]\n" + indexes)
            val stopped = Generators.plan(WorkspaceSession(missing), setOf("detail-tables"))
            assertTrue(stopped.errors.any { it.startsWith("detail-tables") && "変更対象「$target」が今回の導出・追加にありません" in it && "DDEC-909" in it }, "$target: ${stopped.errors}")
            assertTrue(stopped.transaction.operations.isEmpty(), target)
        }
    }

    @Test
    fun `テーブル設計書のレコードは 適用した個別のオーバーライドを根拠に持ち ビューのオーバーライドの列に ID が出る`() {
        val tablesFile = "design/detail/final/tables.yaml"
        val dir = Files.createTempDirectory("sysdev-table-origins")
        try {
            TodosSysdevFiles.copy(sample, dir)
            // テーブル・カラム・索引・外部キー・型対応表の行に 1 つずつ。カラムには 2 つ（ID の順と違う順で書く）。セッション属性は、テーブルの種類ではない
            Files.writeString(dir.resolve(DETAIL_DECISIONS), TodosSysdevFiles.detailDecisions(sample, listOf(
                "{id: DDEC-901, target: TBL-todo, set: {name: todo_records}, reason: テーブル名}",
                "{id: DDEC-909, target: COL-todo.title, set: {notNull: true}, reason: 必ず入れる}",
                "{id: DDEC-902, target: COL-todo.title, set: {name: subject}, reason: カラム名}",
                "{id: DDEC-903, target: IDX-ix_todo_category, set: {name: ix_todo_group}, reason: 索引名}",
                "{id: DDEC-904, target: FK-fk_todo_category, set: {onDelete: restrict}, reason: 使われている分類は削除させない}",
                "{id: DDEC-905, target: SQL-common.文章, set: {sql: VARCHAR(4000)}, reason: 長さを決める}",
                "{id: DDEC-906, target: SES-token, set: {key: confirmationToken}, reason: セッションのキー}",
            )))
            val expected = mapOf(
                "TBL-todo" to listOf("DDEC-901"), "COL-todo.title" to listOf("DDEC-909", "DDEC-902"), "IDX-ix_todo_category" to listOf("DDEC-903"),
                "FK-fk_todo_category" to listOf("DDEC-904"), "SQL-common.文章" to listOf("DDEC-905"),
            )
            val session = WorkspaceSession(FileSystemDocumentStore(dir))
            val plan = Generators.plan(session)
            assertEquals(emptyList(), plan.errors)
            // レコードの根拠（origins）: 対象のレコードにだけ付く。同じレコードの 2 つは、入力に書いた順。形は、基本設計のレコードの根拠の correction と同じ
            val tables = raw(plan.outputs.single { it.document.value == tablesFile }.text)
            fun records(document: Map<*, *>) = rows(document, "tables").flatMap { table ->
                listOf(table) + rows(table, "columns") + rows(table, "indexes") + rows(table, "foreignKeys") } + rows(document, "mappings")
            assertEquals(expected, records(tables).filter { it.containsKey("origins") }.associate { it["id"] as String to rows(it, "origins").map { origin -> origin["source"] as String } })
            val title = records(tables).single { it["id"] == "COL-todo.title" }
            assertEquals(listOf(
                mapOf("kind" to "correction", "source" to "DDEC-909", "value" to mapOf("notNull" to true), "reason" to "必ず入れる"),
                mapOf("kind" to "correction", "source" to "DDEC-902", "value" to mapOf("name" to "subject"), "reason" to "カラム名"),
            ), title["origins"])
            assertEquals(listOf<Any?>("subject", true, "origins"), listOf(title["name"], title["notNull"], title.keys.last()), "オーバーライドは適用済みで、根拠はレコードの末尾に付く")
            // 後ろの生成物（テーブルアクセス・プログラム設計など）へ、根拠は渡らない（テーブルの種類のオーバーライドの ID が出るのは、テーブルのレコードだけ）
            assertEquals(emptyList(), plan.outputs.filter { output -> output.document.value != tablesFile && expected.values.flatten().any { it in output.text } }.map { it.document.value })
            assertEquals("validated", raw(plan.outputs.single { it.document.value == "design/detail/composed/review.yaml" }.text)["status"])
            assertTrue(session.apply(plan.transaction).ok)
            assertTrue(session.save().ok)
            assertEquals(emptyList(), TodosSysdevFiles.validationErrors(FileSystemDocumentStore(dir), dir), "根拠を持つレコードは、スキーマ detail-table-list の検証を通る")
            // テーブル設計書のビュー 4 本と型対応表のビューの、最後の列「オーバーライド」に、その行に適用したオーバーライドの ID が出る
            val ws = Workspace.open(dir)
            val views = Views.load(ws.root, ws.schemas)
            assertEquals(emptyList(), views.errors)
            val shown = listOf("table-definition-summary", "table-definition-columns", "table-definition-indexes", "table-definition-foreign-keys").associateWith { mapOf("table" to "TBL-todo") } +
                ("sql-type-map" to emptyMap())
            val applied = shown.flatMap { (name, params) ->
                val view = assertNotNull(views.view(name), name)
                assertEquals("オーバーライド", view.columns.last().label, name)
                Views.resolve(view, ws.index, ws::treeOf, ws::schemaFor, params).map { row ->
                    Triple(name, row.id, row.cells.single { it.column.label == "オーバーライド" }.value?.let(YamlIO::toAny).let { ids -> (ids as List<*>).map { it as String } })
                }
            }
            assertEquals(listOf(1, 13, 3, 2, 17), shown.keys.map { name -> applied.count { it.first == name } }, "TODO のテーブル・カラム・索引・外部キーと、型対応表の行")
            assertEquals(expected.map { (id, ids) -> Triple(when (id.substringBefore('-')) {
                "TBL" -> "table-definition-summary"; "COL" -> "table-definition-columns"; "IDX" -> "table-definition-indexes"; "FK" -> "table-definition-foreign-keys"; else -> "sql-type-map"
            }, id, ids) }.toSet(), applied.filter { it.third.isNotEmpty() }.toSet(), "オーバーライドの無い行は、空")
            // オーバーライドが 0 件なら、根拠のキーは無い（生成物は、サンプルの生成物と同じ）
            Files.writeString(dir.resolve(DETAIL_DECISIONS), Files.readString(sample.resolve(DETAIL_DECISIONS)))
            val without = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("detail-tables"))
            assertEquals(emptyList(), without.errors)
            val restored = without.outputs.single { it.document.value == tablesFile }.text
            assertEquals(Files.readString(sample.resolve(tablesFile)), restored)
            assertTrue(records(raw(restored)).none { it.containsKey("origins") })
        } finally { dir.toFile().deleteRecursively() }
    }

    @Test
    fun `詳細設計の個別のオーバーライドの 置き換えられない属性と 古い形と 読めない ID は 入力バリデーションが止める`() {
        fun planned(input: InMemoryDocumentStore, target: String?) = Generators.plan(WorkspaceSession(input), setOfNotNull(target))
        fun plan(decisions: String, target: String? = "detail-tables") = planned(store().also { it.write(DocumentId(DETAIL_DECISIONS), decisions) }, target)
        fun decided(vararg entries: String) = "inputId: INPUT-detail-decisions\ndecisions: [${entries.joinToString(", ")}]\n" + indexes
        fun stopped(plan: dev.toros.yde.workspace.GenerationPlan, vararg expected: String) {
            val gate = plan.errors.filter { it.startsWith("detail-document-input-gate") }.joinToString("\n")
            assertTrue(gate.isNotEmpty() && expected.all { it in gate }, "${expected.toList()}: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
        }
        val listed = "design/detail/inputs/decisions.yaml:[decisions, 0"
        // 置き換えられない属性（ほかの種類では書けるキー）: 入力のスキーマの、種類ごとの条件（set-fits-…）が、置き換えられる属性を示して止める
        val unfit = "$listed]: オーバーライド DDEC-900 の set に、"
        for ((entry, expected) in listOf(
            "{id: DDEC-900, target: TBL-todo, set: {sqlType: SQL-boolean}, reason: 検証}" to "テーブル（TBL-）では置き換えられない属性があります。テーブルで置き換えられるのは、name（テーブル名）・primaryKeyName（主キーの制約名）・label（テーブル日本語名）です",
            "{id: DDEC-900, target: COL-todo.title, set: {name: subject, class: Other}, reason: 検証}" to "カラム（COL-）では置き換えられない属性があります。カラムで置き換えられるのは、name（カラム名）・sqlType（型対応表の行 SQL-…）・notNull（NOT NULL）・label（カラム日本語名）・description（説明）です",
            "{id: DDEC-900, target: IDX-ix_todo_category, set: {onDelete: cascade}, reason: 検証}" to "索引（IDX-）では置き換えられない属性があります。索引で置き換えられるのは、name（索引名）・unique（一意）・columns（索引のカラムと並び）です",
            "{id: DDEC-900, target: FK-fk_todo_category, set: {columns: []}, reason: 検証}" to "外部キー（FK-）では置き換えられない属性があります。外部キーで置き換えられるのは、name（制約名）・onDelete（削除したときの動き）です",
            "{id: DDEC-900, target: SQL-boolean, set: {description: 説明}, reason: 検証}" to "型対応表の行（SQL-）では置き換えられない属性があります。型対応表の行で置き換えられるのは、sql（SQL の型）・literal（初期値の出力方法）です",
        )) stopped(plan(decided(entry)), unfit + expected)
        // 置き換えられない属性が 1 つでもあると、ほかの種類のレコードを作る部分生成でも止まる
        stopped(plan(decided("{id: DDEC-900, target: SES-token, set: {key: confirmationToken}, reason: 検証}", "{id: DDEC-901, target: TBL-todo, set: {key: other}, reason: 検証}"), target = "detail-session"),
            "design/detail/inputs/decisions.yaml:[decisions, 1]: オーバーライド DDEC-901 の set に、テーブル（TBL-）では置き換えられない属性があります")
        // レコードの ID・出どころ・並びと、基本設計から届く値は、set に無い項目として止まり、直す場所を示す
        stopped(plan(decided("{id: DDEC-900, target: COL-todo.title, set: {source: FLD-todo.summary, seq: '09'}, reason: 検証}")),
            "$listed, set, source]: スキーマに定義されていない項目です: source", "$listed, set, seq]: スキーマに定義されていない項目です: seq",
            "$listed]: オーバーライド DDEC-900: テーブルの種類（TBL-・COL-・IDX-・FK-・SQL-）のレコードの ID（id）・出どころ（source・entity・item・table・originalName・addedBy）・並び（seq）は、置き換えられません")
        stopped(plan(decided("{id: DDEC-900, target: COL-todo.title, set: {maxLength: 5, base: int}, reason: 検証}")),
            "$listed, set, maxLength]: スキーマに定義されていない項目です: maxLength", "$listed, set, base]: スキーマに定義されていない項目です: base",
            "$listed]: オーバーライド DDEC-900: テーブルの種類（TBL-・COL-・IDX-・FK-・SQL-）では、基本設計から届く値と、そこから決まる構成", "は、置き換えられません（基本設計の項目へのオーバーライド design/basic/inputs/decisions.yaml か、業務モデルを直します）")
        for (attribute in listOf("id: TBL-other", "entity: tag", "originalName: other", "kind: detail", "columns: []", "typo: 不明")) {
            val key = attribute.substringBefore(":")
            val expected = if (key == "columns") unfit + "テーブル（TBL-）では置き換えられない属性があります" else "$listed, set, $key]: スキーマに定義されていない項目です: $key"
            stopped(plan(decided("{id: DDEC-900, target: TBL-todo, set: {$attribute}, reason: 検証}")), expected)
        }
        // 古い形の ID（DCOR-）は、ID の形で止まり、書き直す先を示す。対象の種類に関係なく、どの種類のレコードを作る部分生成でも止まる
        for (target in listOf("detail-tables", "detail-status", "detail-session", "detail-screen-styles")) {
            stopped(plan(decided("{id: DCOR-001, target: COL-todo.title, set: {name: subject}, reason: 検証}"), target = target),
                "$listed, id]: 「オーバーライドの ID」は形式（^DDEC-\\S+\$）に一致していません（現在値: DCOR-001）",
                "$listed]: オーバーライド DCOR-001 の ID は、DDEC-… で書きます（テーブル・カラムへのオーバーライドの ID の DCOR- は、無くしました")
        }
        // 対象にできない種類の ID（知らない接頭辞・基本設計のレコード・名前を変えられない定数 ENC-）は、対象の形で止まる
        for (target in listOf("XYZ-todo", "ENT-todo", "FLD-todo.title", "ENC-todo-OPEN", "todo")) {
            stopped(plan(decided("{id: DDEC-900, target: $target, set: {name: other}, reason: 検証}")), "$listed, target]: 「対象」は形式（", "に一致していません（現在値: $target）")
        }
        // 同じ ID のオーバーライドは、種類の違う対象でも、文書の中の重複として止まる
        stopped(plan(decided("{id: DDEC-900, target: COL-todo.title, set: {name: subject}, reason: A}", "{id: DDEC-900, target: PRC-complete-todo, set: {serviceMethod: finish}, reason: B}")),
            "$listed]: ID「DDEC-900」がこの文書内で重複しています", "design/detail/inputs/decisions.yaml:[decisions, 1]: ID「DDEC-900」がこの文書内で重複しています")
        // ID を読めない要素（文字でない ID）は、1 件ずつ読むビューの行にならない。ファイル全体の検証が止める（黙って読まれないことはない。UX-424）
        for (id in listOf("[DDEC-900]", "{a: DDEC-900}", "12")) {
            for (target in listOf("COL-todo.title" to "detail-tables", "SES-token" to "detail-session")) {
                val attribute = if (target.first.startsWith("COL-")) "name" else "key"
                stopped(plan(decided("{id: $id, target: ${target.first}, set: {$attribute: other}, reason: 検証}"), target = target.second), "design/detail/inputs/decisions.yaml:[decisions, 0")
            }
        }
        stopped(plan(decided("{id: [DDEC-900], target: SES-token, set: {key: other}, reason: 検証}"), target = null),
            "$listed]: オーバーライドの ID（id）は、文字で書きます（数・真偽値・配列・マップは書けません）")
        // 文字でない対象と理由も、入力の ID を示して止まる
        stopped(plan(decided("{id: DDEC-900, target: [COL-todo.title], set: {name: other}, reason: 検証}")), "$listed]: オーバーライド DDEC-900 の対象（target）は、文字で書きます")
        stopped(plan(decided("{id: DDEC-900, target: COL-todo.title, set: {name: other}, reason: [検証]}")), "$listed]: オーバーライド DDEC-900 の理由（reason）は、文字で書きます")
        // 古い形の一覧のキー（corrections）は、スキーマに無い項目として止まる
        stopped(plan("inputId: INPUT-detail-decisions\ndecisions: []\ncorrections: [{id: DDEC-900, target: COL-todo.title, set: {name: subject}, reason: 検証}]\n" + indexes),
            "design/detail/inputs/decisions.yaml:[corrections]: スキーマに定義されていない項目です: corrections")
        // ファイル全体を読めない入力（先頭の inputId が決まった値でない・ファイルが無い）は、検証されないまま、ID を読めない要素が黙って読まれなくなるので、止める
        val unreadable = "detail-document-input-gate: 個別のオーバーライド（design/detail/inputs/decisions.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-detail-decisions にします"
        for (inputId in listOf("INPUT-other", "[INPUT-detail-decisions]")) {
            stopped(plan("inputId: $inputId\ndecisions: [{id: [DDEC-900], target: SES-token, set: {key: other}, reason: 検証}]\n" + indexes, target = null), unreadable)
            stopped(plan("inputId: $inputId\ndecisions: [{id: DDEC-900, target: COL-todo.title, set: {source: FLD-todo.summary}, reason: 検証}]\n" + indexes), unreadable)
        }
        stopped(planned(store(without = DETAIL_DECISIONS), "detail-tables"), unreadable)
        // 方式の指定（全体の方針指定 policies.yaml のセクション specifications）も同じ。ID を読めない指定は、方式が黙って適用されなくなるので、止める
        fun specified(vararg entries: String, inputId: String = "INPUT-detail-policies", target: String? = "detail-tables") =
            planned(store().also { it.write(DocumentId(DETAIL_POLICIES), TodosSysdevFiles.detailPolicies(sample, entries.toList(), inputId)) }, target)
        val specification = "design/detail/inputs/policies.yaml:[specifications, 0"
        stopped(specified("{id: [DSPC-001], rule: soft-delete, target: ENT-todo-task, reason: 検証}", target = null),
            "$specification]: 方式の指定の ID（id）は、文字で書きます（数・真偽値・配列・マップは書けません）")
        stopped(specified("{id: DSPC-001, rule: [soft-delete], target: ENT-todo-task, reason: 検証}"),
            "$specification]: 方式の指定 DSPC-001 の方式（rule）は、文字で書きます")
        stopped(specified("{id: DSPC-001, rule: soft-delete, target: [ENT-todo-task], reason: 検証}"),
            "$specification]: 方式の指定 DSPC-001 の対象（target）は、文字で書きます")
        stopped(specified("{id: SPC-001, rule: soft-delete, target: ENT-todo-task, reason: 検証}"),
            "$specification, id]: 「指定の ID」は形式（^DSPC-\\S+\$）に一致していません（現在値: SPC-001）")
        stopped(specified("{id: DSPC-001, rule: soft-delete, target: ENT-todo-task, reason: A}", "{id: DSPC-001, rule: soft-delete, target: ENT-todo, reason: B}"),
            "$specification]: ID「DSPC-001」がこの文書内で重複しています")
        val unreadablePolicies = "detail-document-input-gate: 全体の方針指定（design/detail/inputs/policies.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-detail-policies にします"
        for (inputId in listOf("INPUT-other", "[INPUT-detail-policies]")) {
            stopped(specified("{id: DSPC-001, rule: soft-delete, target: ENT-todo-task, reason: 検証}", inputId = inputId, target = null), unreadablePolicies)
        }
        stopped(planned(store(without = DETAIL_POLICIES), "detail-tables"), unreadablePolicies)
        // 入力を元に戻すと、止まらない（置き換えられる属性だけのオーバーライドは、適用される）
        val accepted = plan(decided("{id: DDEC-900, target: COL-todo.title, set: {name: subject}, reason: 検証}", "{id: DDEC-901, target: SES-token, set: {key: confirmationToken}, reason: 検証}"))
        assertEquals(emptyList(), accepted.errors)
        assertEquals(emptyList(), planned(store(), "detail-tables").errors)
    }

    @Test
    fun `詳細設計の set のキーと値の種類と 空の set は 入力のスキーマが止め 検証でも どの部分生成でも 同じ入力が止まる`() {
        val file = DETAIL_DECISIONS
        fun input(entries: List<String>) = store().also { it.write(DocumentId(file), TodosSysdevFiles.detailDecisions(sample, entries)) }
        fun validated(entries: List<String>) = TodosSysdevFiles.validationErrors(input(entries), sample).filter { it.startsWith("$file:") }
        fun gate(entries: List<String>, target: String?) = Generators.plan(WorkspaceSession(input(entries)), setOfNotNull(target))
            .errors.filter { it.startsWith("detail-document-input-gate") }.joinToString("\n")
        fun entry(number: Int, target: String, set: String) = "{id: DDEC-9${number.toString().padStart(2, '0')}, target: $target, set: {$set}, reason: 検証}"
        // 種類ごとの対象と、その種類では置き換えられない属性（ほかの種類では書けるキー）。
        // テーブルの種類でない対象（ENM-〜SES-）は、これまで、それぞれの種類のレコードを作る定義だけが止めていた（検証と、ほかの種類の部分生成では止まらなかった）
        val kinds = listOf(
            Triple("ENM-todo-lifecycle", "key: abc", "状態の型（ENM-）"), Triple("ENG-todo-ACTIVE", "serviceClass: Foo", "判定（ENG-）"),
            Triple("ACC-category", "class: Foo", "テーブルアクセスのグループ（ACC-）"), Triple("MTH-category.insert", "method: foo", "テーブルアクセスのメソッド（MTH-）"),
            Triple("PRC-add-category", "enum: Foo", "処理（PRC-）"), Triple("EXC-notFound", "mapper: Foo", "例外（EXC-）"),
            Triple("CSS-page", "name: foo", "画面のクラス（CSS-）"), Triple("FRM-add-category", "serviceMethod: foo", "Form（FRM-）"),
            Triple("CTL-category", "method: foo", "Controller（CTL-）"), Triple("HDL-category.addCategory", "class: Foo", "Controller のハンドラ（HDL-）"),
            Triple("SES-csrf", "serviceClass: Foo", "セッション属性（SES-）"), Triple("TBL-todo", "sqlType: SQL-boolean", "テーブル（TBL-）"),
            Triple("COL-todo.title", "class: Other", "カラム（COL-）"), Triple("IDX-ix_todo_category", "onDelete: cascade", "索引（IDX-）"),
            Triple("FK-fk_todo_category", "columns: []", "外部キー（FK-）"), Triple("SQL-common.文章", "description: 説明", "型対応表の行（SQL-）"),
        )
        val crossed = kinds.mapIndexed { index, (target, set, _) -> entry(index + 1, target, set) }
        val unfit = kinds.mapIndexed { index, (_, _, kind) -> "$file:[decisions, $index]: オーバーライド DDEC-9${(index + 1).toString().padStart(2, '0')} の set に、${kind}では置き換えられない属性があります" }
        validated(crossed).let { errors -> unfit.forEach { expected ->
            assertTrue(errors.any { it.replace("decisions[", "[decisions, ").startsWith(expected) }, "$expected: $errors")
        } }
        for (target in listOf(null, "detail-tables", "detail-session", "detail-status")) {
            val stopped = gate(crossed, target)
            unfit.forEach { assertTrue(it in stopped, "$target: $it: $stopped") }
        }
        // 値の種類: 文字で書く値の配列・マップ・数と、真偽値で書く値の文字・配列。これまで、配列とマップは、黙って読まれないか、後段の分かりにくい文面で止まっていた
        val wrong = listOf(
            "SES-csrf" to "key: [a]" to "のセッション属性のキー（set.key）は、文字で書きます", "PRC-add-category" to "serviceClass: [Foo]" to "の Service のクラス名（set.serviceClass）は、文字で書きます",
            "EXC-notFound" to "class: {a: b}" to "のクラス名（set.class）は、文字で書きます", "CSS-page" to "applies: [x]" to "の CSS の宣言（set.applies）は、文字で書きます",
            "MTH-category.insert" to "name: [a]" to "の名前（set.name）は、文字で書きます", "COL-todo.title" to "notNull: [true]" to "の NOT NULL（set.notNull）は、true か false で書きます",
            "IDX-ix_todo_status_due_on" to "unique: abc" to "の一意（set.unique）は、true か false で書きます", "COL-todo.summary" to "name: [a, b]" to "の名前（set.name）は、文字で書きます",
            "COL-category.name" to "notNull: 'true'" to "の NOT NULL（set.notNull）は、true か false で書きます", "COL-todo.details" to "label: {a: b}" to "の日本語名（set.label）は、文字で書きます",
            "SQL-common.文章" to "literal: [x]" to "の初期値の出力方法（set.literal）は、文字で書きます", "TBL-category" to "name: 5" to "の名前（set.name）は、文字で書きます",
            "COL-todo.title" to "sqlType: [SQL-boolean]" to "の型対応（set.sqlType）は、文字で書きます", "FK-fk_todo_category" to "onDelete: [cascade]" to "の削除したときの動き（set.onDelete）は、文字で書きます",
        )
        val typed = wrong.mapIndexed { index, (written, _) -> entry(index + 1, written.first, written.second) }
        val kindMessages = wrong.mapIndexed { index, (_, message) -> "$file:[decisions, $index]: オーバーライド DDEC-9${(index + 1).toString().padStart(2, '0')} $message" }
        validated(typed).let { errors -> kindMessages.forEach { expected ->
            assertTrue(errors.any { it.replace("decisions[", "[decisions, ").startsWith(expected) }, "$expected: $errors")
        } }
        for (target in listOf(null, "detail-tables", "detail-session")) {
            val stopped = gate(typed, target)
            kindMessages.forEach { assertTrue(it in stopped, "$target: $it: $stopped") }
        }
        // 空の set: 何も置き換えないオーバーライドは、種類に関係なく止まる（これまで、テーブルの種類は後段の文面で止まり、ほかの種類は黙って読まれなかった）
        val empty = listOf("SES-notice", "TBL-todo", "PRC-add-category", "COL-todo.title").mapIndexed { index, target -> entry(index + 1, target, "") }
        val emptyMessages = empty.indices.map { "$file:[decisions, $it]: オーバーライド DDEC-90${it + 1} の set が空です。置き換える属性を 1 つ以上書きます（置き換えるものが無いときは、このオーバーライドを削除します）" }
        validated(empty).let { errors -> emptyMessages.forEach { expected ->
            assertTrue(errors.any { it.replace("decisions[", "[decisions, ").startsWith(expected) }, "$expected: $errors")
        } }
        for (target in listOf(null, "detail-tables", "detail-session")) {
            val stopped = gate(empty, target)
            emptyMessages.forEach { assertTrue(it in stopped, "$target: $it: $stopped") }
        }
        // 種類ごとの、置き換えられる属性だけのオーバーライドは、検証で指摘されない
        val valid = listOf(
            "ENM-todo-lifecycle" to "enum: TaskState", "ENG-todo-ACTIVE" to "method: isLive", "ACC-category" to "mapper: CategoryStore", "MTH-category.insert" to "name: add",
            "PRC-add-category" to "serviceClass: CategoryOps, serviceMethod: add", "EXC-notFound" to "class: MissingException", "CSS-page" to "applies: 'color: red'",
            "FRM-add-category" to "class: NewCategoryForm", "CTL-category" to "class: CategoryPages", "HDL-category.addCategory" to "method: add", "SES-csrf" to "key: csrfToken",
            "TBL-todo" to "name: todo_records, primaryKeyName: pk_records, label: TODO の記録", "COL-todo.title" to "name: subject, sqlType: SQL-common.文章, notNull: true, label: 件名, description: 説明",
            "IDX-ix_todo_category" to "name: ix_todo_group, unique: false, columns: [category_id]", "FK-fk_todo_category" to "name: fk_todo_group, onDelete: restrict", "SQL-common.文章" to "sql: VARCHAR(4000), literal: string",
        ).mapIndexed { index, (target, set) -> entry(index + 1, target, set) }
        assertEquals(emptyList(), validated(valid))
        assertEquals("", gate(valid, "detail-session"))
    }

    @Test
    fun `詳細設計とプログラム設計の 読まれない入力ファイルと 読めない入力は 検証と生成が止める`() {
        fun errors(input: InMemoryDocumentStore, target: String?) = Generators.plan(WorkspaceSession(input), setOfNotNull(target)).also { plan ->
            if (plan.errors.isNotEmpty()) assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
        }.errors
        fun changed(file: String, change: (String) -> String) = store().also { input ->
            val text = input.read(DocumentId(file))!!.text
            input.write(DocumentId(file), change(text).also { assertTrue(it != text, file) })
        }
        fun validated(input: InMemoryDocumentStore, folder: String) = TodosSysdevFiles.validationErrors(input, sample).filter { it.startsWith(folder) }
        // サンプルの入力は、受け皿のスキーマ（detail-unread-inputs・program-unread-inputs）に一致しない（一致すると、必ずエラーになる）
        store().let { input ->
            assertEquals(emptyList(), validated(input, "design/detail/inputs/"))
            assertEquals(emptyList(), validated(input, "design/program/inputs/"))
        }
        // 読まれないファイル（古い場所・名前の書き間違い）: 検証が場所を示し、生成は、そこに書かれた ID ごとに止まる（部分生成でも）
        val old = "design/detail/inputs/tables/corrections.yaml"
        store().also { it.write(DocumentId(old), "corrections: [{id: DCOR-001, target: COL-todo.title, set: {name: subject}, reason: 検証}, {id: DDEC-950, target: COL-todo.title, set: {name: subject}, reason: 検証}]\n") }.let { input ->
            assertEquals(listOf("$old:(root): このファイルは、詳細設計の入力として読まれません"), validated(input, "design/detail/inputs/").map { it.substringBefore("。") })
            for (target in listOf(null, "detail-session")) {
                val stopped = errors(input, target).filter { it.startsWith("detail-document-input-gate") }.joinToString("\n")
                for (id in listOf("DCOR-001", "DDEC-950")) {
                    assertTrue("detail-document-input-gate: 詳細設計の入力のフォルダ（design/detail/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID $id）" in stopped, "$target $id: $stopped")
                }
            }
        }
        val extra = "design/program/inputs/settings-2.yaml"
        store().also { it.write(DocumentId(extra), "inputId: INPUT-application-settings-2\nsettings: {name: other}\n") }.let { input ->
            assertEquals(listOf("$extra:(root): このファイルは、プログラム設計の入力として読まれません"), validated(input, "design/program/inputs/").map { it.substringBefore("。") })
            val stopped = errors(input, "application-configuration")
            assertTrue(stopped.any { it.startsWith("application-input-gate: プログラム設計の入力のフォルダ（design/program/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID INPUT-application-settings-2）") }, stopped.toString())
        }
        // 2 ファイルの inputId の入れ替え: どちらのファイルも読めていない（検証されない）ので、止める
        store().also { input ->
            input.write(DocumentId(DETAIL_DECISIONS), "inputId: INPUT-detail-policies\ndecisions: [{id: [DDEC-900], target: SES-token, set: {key: other}, reason: 検証}]\n" + indexes)
            input.write(DocumentId(DETAIL_POLICIES), input.read(DocumentId(DETAIL_POLICIES))!!.text.replace("inputId: INPUT-detail-policies", "inputId: INPUT-detail-decisions"))
        }.let { input ->
            for (target in listOf(null, "detail-session", "application-theme")) {
                val stopped = errors(input, target).joinToString("\n")
                assertTrue("detail-document-input-gate: 個別のオーバーライド（design/detail/inputs/decisions.yaml）を読めません" in stopped, "$target: $stopped")
                assertTrue("detail-document-input-gate: 全体の方針指定（design/detail/inputs/policies.yaml）を読めません" in stopped, "$target: $stopped")
            }
        }
        // 先頭の inputId を読めないファイルは、入力バリデーションが、ファイルと、書く inputId を示して止める（どのセクションを読む部分生成でも）。
        // 詳細設計の入力は 2 ファイル（ステップ 6-6 で、7 ファイルをまとめた）。まとめる前は、ファイルごとに 1 件ずつ、同じ形の文面で止めていた（UX-426）
        val unreadableDecisions = "detail-document-input-gate: 個別のオーバーライド（design/detail/inputs/decisions.yaml）を読めません"
        val unreadablePolicies = "detail-document-input-gate: 全体の方針指定（design/detail/inputs/policies.yaml）を読めません"
        for ((file, inputId, targets, expected) in listOf(
            listOf(DETAIL_POLICIES, "INPUT-detail-policies", listOf("detail-screen-styles", "application-theme", "application-java-types", "detail-tables"), unreadablePolicies),
            listOf(DETAIL_DECISIONS, "INPUT-detail-decisions", listOf("detail-session", "detail-tables"), unreadableDecisions),
            listOf("design/program/inputs/settings.yaml", "INPUT-application-settings", listOf("application-configuration"), "application-input-gate: アプリの方式設定（design/program/inputs/settings.yaml）を読めません"),
        )) {
            for (written in listOf("[$inputId]", "INPUT-other")) {
                val input = changed(file as String) { it.replace("inputId: $inputId", "inputId: $written") }
                for (target in targets as List<*>) {
                    val stopped = errors(input, target as String)
                    assertTrue(stopped.any { it.startsWith("$expected。ファイルを置いて、先頭の inputId を $inputId にします") }, "$file $written $target: $stopped")
                }
            }
        }
        for (target in listOf("detail-tables", "detail-session", "application-theme", "application-java-types")) {
            assertTrue(errors(store(without = DETAIL_DECISIONS), target).any { it.startsWith(unreadableDecisions) }, target)
            assertTrue(errors(store(without = DETAIL_POLICIES), target).any { it.startsWith(unreadablePolicies) }, target)
        }
        // 詳細設計の入力バリデーションは 1 本（ステップ 6-4 で、テーマの入力バリデーションをまとめた）。テーマ・画面のクラスの追加の入力エラーは、
        // テーマを読まない部分生成でも止まり、テーマだけを作る部分生成も、ほかの入力ファイルの入力エラーで止まる
        changed(DETAIL_POLICIES) { it.replace("background: '#080D19'", "background: 'blue-ish'") }.let { input ->
            val message = "design/detail/inputs/policies.yaml:[theme, theme, colors, background]: 「背景」は形式（^#[0-9A-Fa-f]{6}\$）に一致していません（現在値: blue-ish）"
            for (target in listOf("application-theme", "detail-screen-styles", "detail-session")) {
                val stopped = errors(input, target)
                assertTrue(stopped.any { it.startsWith("detail-document-input-gate.input") && message in it }, "$target: $stopped")
            }
        }
        changed(DETAIL_DECISIONS) { it.replace("inputId: INPUT-detail-decisions", "inputId: INPUT-other") }.let { input ->
            assertTrue(errors(input, "application-theme").any { it.startsWith(unreadableDecisions) })
        }
        assertTrue(Files.notExists(sample.resolve(".yde/transforms/design/detail/application-theme-input-gate.yaml")), "テーマだけの入力バリデーションの定義は無い")
        assertTrue(Files.notExists(sample.resolve("design/detail/composed/appearance")) && Files.notExists(sample.resolve("design/detail/composed/documents")), "検証結果は composed/ の直下")
        // ID が文字でない要素: 画面のクラスの追加は、ファイル全体の検証（条件 text-id）が、索引の追加と型対応表の行は、入力バリデーションの検査が止める（検証でも、条件 text-id が指摘する）
        changed(DETAIL_POLICIES) { it.replace("  - id: DCSS-001", "  - id: [DCSS-001]") }.let { input ->
            val message = "画面のクラスの追加の ID（id）は、文字で書きます（数・真偽値・配列・マップは書けません）"
            assertTrue(errors(input, "detail-screen-styles").any { it.startsWith("detail-document-input-gate") && "design/detail/inputs/policies.yaml:[additions, 0]: $message" in it })
            assertTrue(validated(input, "design/detail/inputs/").any { it.startsWith("design/detail/inputs/policies.yaml:additions[0]: $message") })
        }
        changed(DETAIL_DECISIONS) { it.replace("    id: IDX-ix_todo_status_due_on", "    id: [IDX-ix_todo_status_due_on]") }.let { input ->
            assertTrue(errors(input, "detail-tables").any { it.startsWith("detail-document-input-gate: 索引の追加（design/detail/inputs/decisions.yaml の indexes）の索引（索引名 ix_todo_status_due_on）の ID（id）は、文字で書きます") })
            assertTrue(validated(input, "design/detail/inputs/").any { it.startsWith("design/detail/inputs/decisions.yaml:indexes[0]: 索引の追加の ID（id）は、文字で書きます") })
        }
        changed(DETAIL_POLICIES) { it.replace("    id: SQL-common.TODO番号", "    id: [SQL-common.TODO番号]") }.let { input ->
            assertTrue(errors(input, "detail-tables").any { it.startsWith("detail-document-input-gate: 型対応表（design/detail/inputs/policies.yaml の sqlTypes）の行（SQL の型 VARCHAR）の ID（id）は、文字で書きます") })
            assertTrue(validated(input, "design/detail/inputs/").any { it.startsWith("design/detail/inputs/policies.yaml:sqlTypes[0]: 型対応表の行の ID（id）は、文字で書きます") })
        }
    }

    /** 入力ファイルの文面から、先頭のキー key のセクション（次の先頭のキーの手前まで）を外す。replacement は、代わりに書く行。 */
    private fun withoutSection(text: String, key: String, replacement: String? = null): String {
        val lines = text.trimEnd().lines()
        val at = lines.indexOfFirst { it.startsWith("$key:") }
        assertTrue(at > 0, key)
        val end = (at + 1 until lines.size).firstOrNull { lines[it].firstOrNull()?.isLetter() == true } ?: lines.size
        return (lines.take(at) + listOfNotNull(replacement) + lines.drop(end)).joinToString("") { "$it\n" }
    }

    @Test
    fun `詳細設計の入力の 2 ファイルは 先頭の inputId とスキーマで読まれ まとめる前の場所のファイルは 読まれないファイルとして止まる`() {
        fun errors(input: InMemoryDocumentStore, target: String?) = Generators.plan(WorkspaceSession(input), setOfNotNull(target)).also { plan ->
            if (plan.errors.isNotEmpty()) assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
        }.errors
        fun validated(input: InMemoryDocumentStore) = TodosSysdevFiles.validationErrors(input, sample).filter { it.startsWith("design/detail/inputs/") }
        // 人が書く詳細設計の入力は 2 ファイルだけ（まとめる前のフォルダとファイルは無い）
        val folder = sample.resolve("design/detail/inputs")
        assertEquals(listOf("decisions.yaml", "policies.yaml"),
            Files.walk(folder).use { paths -> paths.filter { Files.isRegularFile(it) }.map { folder.relativize(it).toString().replace('\\', '/') }.toList().sorted() })
        // それぞれ、自分のスキーマに一致する（受け皿のスキーマ detail-unread-inputs より先に一致する）。先頭の inputId は、ファイルごとに決まった値
        val ws = Workspace.open(sample)
        for ((file, schema, inputId) in listOf(Triple(DETAIL_DECISIONS, "detail-decisions", "INPUT-detail-decisions"), Triple(DETAIL_POLICIES, "detail-policies", "INPUT-detail-policies"))) {
            assertEquals(schema, ws.schemaFor(DocumentId(file))?.id, file)
            assertEquals(inputId, raw(Files.readString(sample.resolve(file)))["inputId"], file)
            assertEquals(setOf(DocumentId(file)), ws.index.entries.getValue(inputId).map { it.document }.toSet(), "$inputId は、$file の ID")
        }
        // 確定値の source は、入力のファイルの先頭の inputId のコピー（まとめる前の入力の名前を、生成物に残さない。UX-440）
        for (file in listOf("design/detail/final/java-types.yaml", "design/detail/final/application-theme.yaml")) {
            assertEquals("INPUT-detail-policies", raw(Files.readString(sample.resolve(file)))["source"], file)
        }
        assertEquals("INPUT-detail-policies", map(raw(Files.readString(sample.resolve("design/program/final/application-web.yaml"))), "theme")["source"])
        val ddlHeader = Files.readString(sample.resolve("design/detail/reports/ddl/schema.sql")).lineSequence().first()
        assertTrue("索引の追加・型対応表・個別のオーバーライド（詳細設計）" in ddlHeader, ddlHeader)
        for (old in listOf("INPUT-application-java-types", "INPUT-application-theme", "詳細設計項目台帳", "補正一覧")) {
            for (folder in listOf("design/detail/final", "design/detail/reports", "design/program/final")) {
                Files.walk(sample.resolve(folder)).use { paths ->
                    paths.filter { Files.isRegularFile(it) }.forEach { assertTrue(old !in Files.readString(it), "$it に、まとめる前の名前 $old が残っている") }
                }
            }
        }
        // テーブルの合成の生成元の名前は、いまのセクションの名前（入力エラーの文面の根拠に出る）
        val duplicated = store().also { input ->
            input.write(DocumentId(DETAIL_DECISIONS), Files.readString(sample.resolve(DETAIL_DECISIONS)).replace("id: IDX-ix_todo_status_due_on", "id: IDX-ix_todo_category"))
        }
        errors(duplicated, "detail-tables").let { found ->
            assertTrue(found.any { "生成対象「IDX-ix_todo_category」が重複しています" in it && "indexes（design/detail/inputs/decisions.yaml:" in it }, found.toString())
        }
        // セクションの並びは、ファイルに書いた順（まとめる前の 7 ファイルが、セクションになった）
        assertEquals(listOf("inputId", "decisions", "indexes"), raw(Files.readString(sample.resolve(DETAIL_DECISIONS))).keys.toList())
        assertEquals(listOf("inputId", "specifications", "additions", "sqlTypes", "javaTypes", "theme"), raw(Files.readString(sample.resolve(DETAIL_POLICIES))).keys.toList())
        // まとめる前の場所のファイル（古い場所に置いたまま・マージの取りこぼし）は、どの定義も読まない。検証が場所を示し、生成は、そこに書かれた ID ごとに止まる（部分生成でも）
        val policies = raw(Files.readString(sample.resolve(DETAIL_POLICIES)))
        val decisions = raw(Files.readString(sample.resolve(DETAIL_DECISIONS)))
        fun dumped(value: Map<String, Any?>) = YamlIO.dump(YamlIO.fromAny(value))
        val before = listOf(
            Triple("design/detail/inputs/specifications.yaml", "INPUT-detail-specifications", mapOf("specifications" to policies["specifications"])),
            Triple("design/detail/inputs/appearance/classes.yaml", "INPUT-detail-appearance-classes", mapOf("additions" to policies["additions"])),
            Triple("design/detail/inputs/tables/sql-types.yaml", "INPUT-detail-sql-types", mapOf("mappings" to policies["sqlTypes"])),
            Triple("design/detail/inputs/tables/ledger.yaml", "INPUT-detail-ledger", mapOf("indexes" to decisions["indexes"])),
            Triple("design/detail/inputs/application/java-types.yaml", "INPUT-application-java-types", map(policies, "javaTypes").mapKeys { it.key as String }),
            Triple("design/detail/inputs/appearance/theme.yaml", "INPUT-application-theme", map(policies, "theme").mapKeys { it.key as String }),
        )
        for ((file, inputId, content) in before) {
            val input = store().also { it.write(DocumentId(file), dumped(mapOf("inputId" to inputId) + content)) }
            // 検証は、ファイルの場所を示す（同じ ID を 2 か所に書いたことになる要素は、ID の重複も指摘される）
            assertTrue(validated(input).any { it.startsWith("$file:(root): このファイルは、詳細設計の入力として読まれません") }, "$file: ${validated(input)}")
            for (target in listOf(null, "detail-session", "application-theme")) {
                val stopped = errors(input, target).filter { it.startsWith("detail-document-input-gate") }.joinToString("\n")
                assertTrue("detail-document-input-gate: 詳細設計の入力のフォルダ（design/detail/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID $inputId）" in stopped, "$file $target: $stopped")
            }
        }
        // 古い場所のファイルに書いた要素の ID（方式の指定・クラスの追加・型対応表の行・索引）も、ID ごとに止まる
        store().also { input ->
            input.write(DocumentId("design/detail/inputs/specifications.yaml"), "specifications: [{id: DSPC-950, rule: soft-delete, target: ENT-todo, reason: 検証}]\n")
            input.write(DocumentId("design/detail/inputs/appearance/classes.yaml"), "additions: [{id: DCSS-950, reason: 検証, classes: [{class: x-new, applies: 'color: red'}]}]\n")
            input.write(DocumentId("design/detail/inputs/tables/sql-types.yaml"), "mappings: [{id: SQL-old, sql: VARCHAR, literal: string}]\nsqlTypes: [{id: SQL-new, sql: VARCHAR, literal: string}]\n")
            input.write(DocumentId("design/detail/inputs/tables/ledger.yaml"), "indexes: [{id: IDX-ix_old, name: ix_old, table: TBL-todo, columns: [{column: COL-todo.title}], reason: 検証}]\n")
        }.let { input ->
            val stopped = errors(input, "detail-session").filter { it.startsWith("detail-document-input-gate") }.joinToString("\n")
            for (id in listOf("DSPC-950", "DCSS-950", "SQL-old", "SQL-new", "IDX-ix_old")) assertTrue("（そのファイルに書かれた ID $id）" in stopped, "$id: $stopped")
        }
        // 2 ファイルと同じ名前を、別の場所・別の名前で置いたファイル（分けたファイル・名前の書き間違い）も、読まれないファイルとして止まる
        for (file in listOf("design/detail/inputs/policies-2.yaml", "design/detail/inputs/tables/policies.yaml", "design/detail/inputs/policy.yaml")) {
            val input = store().also { it.write(DocumentId(file), Files.readString(sample.resolve(DETAIL_POLICIES)).replace("inputId: INPUT-detail-policies", "inputId: INPUT-detail-policies-2")) }
            assertTrue(validated(input).any { it.startsWith("$file:(root): このファイルは、詳細設計の入力として読まれません") }, file)
            assertTrue(errors(input, "detail-tables").any { it.startsWith("detail-document-input-gate: 詳細設計の入力のフォルダ（design/detail/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID INPUT-detail-policies-2）") }, file)
        }
    }

    @Test
    fun `詳細設計の入力のセクションは省けず セクションごとの入力エラーは 検証と どの部分生成でも止まる`() {
        fun gate(input: InMemoryDocumentStore, target: String?) = Generators.plan(WorkspaceSession(input), setOfNotNull(target)).also { plan ->
            assertTrue(plan.errors.isNotEmpty() && plan.transaction.operations.isEmpty(), plan.errors.toString())
        }.errors.filter { it.startsWith("detail-document-input-gate") }.joinToString("\n")
        fun validated(input: InMemoryDocumentStore) = TodosSysdevFiles.validationErrors(input, sample).filter { it.startsWith("design/detail/inputs/") }
        fun changed(file: String, change: (String) -> String) = store().also { input ->
            val text = input.read(DocumentId(file))!!.text
            input.write(DocumentId(file), change(text).also { assertTrue(it != text, file) })
        }
        val targets = listOf(null, "detail-session", "detail-tables", "application-theme", "application-java-types")
        // セクションを省く（キーが無い）と、書き忘れと区別できないので、止める。一覧のセクションは、無いときも [] と書く（まとめる前は、方式の指定・クラスの追加・オーバーライドの
        // 一覧のキーを省いても、止まらなかった。索引の追加・型対応表のキーを省くと、テーブルを作る定義が、入力のファイルを示さない文面で止まっていた）
        val sections = listOf(
            Triple(DETAIL_POLICIES, "specifications", "方式の指定のセクション（specifications）がありません。方式の指定が無いときも、specifications: [] と書きます"),
            Triple(DETAIL_POLICIES, "additions", "画面のクラスの追加のセクション（additions）がありません。追加するクラスが無いときも、additions: [] と書きます"),
            Triple(DETAIL_POLICIES, "sqlTypes", "必須項目「型対応」が未設定です"),
            Triple(DETAIL_POLICIES, "javaTypes", "必須項目「Java の型対応」が未設定です"),
            Triple(DETAIL_POLICIES, "theme", "必須項目「画面デザイン台帳」が未設定です"),
            Triple(DETAIL_DECISIONS, "decisions", "個別のオーバーライドのセクション（decisions）がありません。オーバーライドが無いときも、decisions: [] と書きます"),
            Triple(DETAIL_DECISIONS, "indexes", "索引の追加のセクション（indexes）がありません。追加する索引が無いときも、indexes: [] と書きます"),
        )
        for ((file, key, message) in sections) {
            val input = changed(file) { withoutSection(it, key) }
            assertTrue(validated(input).any { it.startsWith("$file:") && message in it }, "$key: ${validated(input)}")
            for (target in targets) {
                val stopped = gate(input, target)
                assertTrue(stopped.lines().any { it.startsWith(file) && message in it }, "$key $target: $stopped")
            }
        }
        // 空の一覧は、書ける（方式の指定・クラスの追加・オーバーライド・索引の追加が無い）
        store().also { input ->
            input.write(DocumentId(DETAIL_POLICIES), withoutSection(withoutSection(input.read(DocumentId(DETAIL_POLICIES))!!.text, "specifications", "specifications: []"), "additions", "additions: []"))
            input.write(DocumentId(DETAIL_DECISIONS), withoutSection(input.read(DocumentId(DETAIL_DECISIONS))!!.text, "indexes", "indexes: []"))
        }.let { input ->
            assertEquals(emptyList(), validated(input))
            assertEquals(emptyList(), Generators.plan(WorkspaceSession(input), setOf("detail-document-input-gate")).errors)
        }
        // 一覧でないセクション（数・マップ・値なし）と、知らない先頭のキーも、スキーマが止める
        for ((file, key) in sections.map { it.first to it.second }) {
            for (written in listOf("$key: 5", "$key:")) {
                val input = changed(file) { withoutSection(it, key, written) }
                assertTrue(validated(input).any { it.startsWith("$file:") }, "$written: ${validated(input)}")
                for (target in listOf(null, "detail-session")) assertTrue(gate(input, target).lines().any { it.startsWith(file) }, "$written $target")
            }
        }
        for (file in listOf(DETAIL_POLICIES, DETAIL_DECISIONS)) {
            val input = changed(file) { it.trimEnd() + "\nmappings: []\n" }
            assertTrue(validated(input).any { it.startsWith("$file:mappings: スキーマに定義されていない項目です: mappings") }, validated(input).toString())
            assertTrue("$file:[mappings]: スキーマに定義されていない項目です: mappings" in gate(input, "detail-session"))
        }
        // セクションごとの入力エラー（1 件ずつ）。入力バリデーションは 1 本なので、どのセクションの入力エラーも、そのセクションを読まない部分生成でも止まる
        // 場所は、入力バリデーション（生成）の書き方と、検証（validate）の書き方の 2 つ
        data class Case(val input: InMemoryDocumentStore, val file: String, val gatePath: String, val path: String)
        val cases = listOf(
            // 方式の指定: 知らない方式
            Case(changed(DETAIL_POLICIES) { it.replace("    rule: soft-delete\n", "    rule: hard-delete\n") }, DETAIL_POLICIES, "[specifications, 0, rule]: ", "specifications[0].rule: "),
            // 画面のクラスの追加: クラス名の形
            Case(changed(DETAIL_POLICIES) { it.replace("      - class: shell-header\n", "      - class: Shell_Header\n") }, DETAIL_POLICIES, "[additions, 0, classes, 0, class]: ", "additions[0].classes[0].class: "),
            // Java の型対応: 知らない基底の種類（まとめる前は、確定する定義 application-java-types の入力バリデーションが止めていた）と、理由が無い
            Case(changed(DETAIL_POLICIES) { it.replace("    - base: date\n", "    - base: datetime\n") }, DETAIL_POLICIES, "[javaTypes, mappings, ", "javaTypes.mappings["),
            Case(changed(DETAIL_POLICIES) { it.replace("  reason: Form ", "  why: Form ") }, DETAIL_POLICIES, "[javaTypes, reason]: 必須項目", "javaTypes.reason: 必須項目"),
            // 画面デザイン台帳: 単位と、出力方式
            Case(changed(DETAIL_POLICIES) { it.replace("body: 16px", "body: 16em") }, DETAIL_POLICIES, "[theme, theme, dimensions, body]: ", "theme.theme.dimensions.body: "),
            Case(changed(DETAIL_POLICIES) { it.replace("implementation: css", "implementation: tailwind") }, DETAIL_POLICIES, "[theme, theme, implementation]: ", "theme.theme.implementation: "),
            // 個別のオーバーライド: 対象に無い set のキー
            Case(changed(DETAIL_DECISIONS) { it.replace("decisions: []\n", "decisions:\n  - {id: DDEC-900, target: SES-csrf, set: {serviceClass: Foo}, reason: 検証}\n") }, DETAIL_DECISIONS,
                "[decisions, 0]: オーバーライド DDEC-900 の set に、セッション属性（SES-）では置き換えられない属性があります", "decisions[0]: オーバーライド DDEC-900 の set に、セッション属性（SES-）では置き換えられない属性があります"),
        )
        for (case in cases) {
            assertTrue(validated(case.input).any { it.startsWith("${case.file}:${case.path}") }, "${case.path}: ${validated(case.input)}")
            for (target in targets) gate(case.input, target).let { stopped -> assertTrue("${case.file}:${case.gatePath}" in stopped, "${case.gatePath} $target: $stopped") }
        }
        // 型対応表と索引の追加の行の中身は、入力バリデーションでは検証しない（参照先のレコードが、生成の途中でできる）。
        // 型対応表の行が無い論理型と、索引の追加の、存在しないカラムは、テーブルのレコードになった後で、確定の後の検証（system-final）が止める
        changed(DETAIL_POLICIES) { it.replace("    id: SQL-common.TODO番号\n", "    id: SQL-common.別の番号\n") }.let { input ->
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(plan.errors.isNotEmpty() && plan.errors.none { it.startsWith("detail-document-input-gate") }, plan.errors.toString())
            assertTrue(plan.transaction.operations.isEmpty())
        }
        changed(DETAIL_DECISIONS) { it.replace("      - column: COL-todo.status\n", "      - column: COL-todo.nothing\n") }.let { input ->
            val plan = Generators.plan(WorkspaceSession(input))
            assertTrue(plan.errors.any { it.startsWith("system-final.input: ") } && plan.errors.none { it.startsWith("detail-document-input-gate") }, plan.errors.toString())
            assertTrue(plan.transaction.operations.isEmpty())
            // 部分生成でも、入力バリデーションは通る（行の中身は、ここでは見ない）
            assertEquals(emptyList(), Generators.plan(WorkspaceSession(input), setOf("detail-document-input-gate")).errors)
        }
    }

    @Test
    fun `方式の指定は区分のエンティティに項目を追加し テーブルの列まで届く`() {
        fun items(entity: Map<*, *>) = rows(entity, "items")
        // サンプルは、区分 CLS-transaction を対象に、同時更新を版で検出する方式（optimistic-lock）を指定している
        val final = TodosSysdevFiles.entities(sample).associateBy { it["id"] }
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
        // 対象エンティティがそのエンティティの操作には、取得したときの版を渡す入力・版が同じという前提・版を進める効果が追加される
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
        // 入力画面の無い操作も、hidden 項目で送る入力として持つ。読み元は操作の入力が持ち、Controller のレコードの操作のグループが carried として持つ（確認画面を出すときに読む）
        assertEquals(listOf("PRM-start-todo.version"), raw(Files.readString(sample.resolve("design/basic/final/screens/start-todo.yaml")))["hidden"])
        val startOperation = rows(raw(Files.readString(sample.resolve("design/detail/final/controllers/todo.yaml"))), "operations").single { it["operation"] == "ACT-start-todo" }
        assertEquals(mapOf("version" to mapOf("\$copy" to "version", "\$of" to "self")), map(startOperation, "input")["carried"])
        // 業務の画面の表示項目にはならない（詳細画面の項目は、業務モデルのエンティティの側面から作る。オーバーライド適用後の業務モデルのファイルは無い）
        val detailItems = rows(raw(Files.readString(sample.resolve("design/basic/final/screens/todo.yaml"))), "items").map { it["item"] }
        assertTrue("FLD-todo.title" in detailItems && "FLD-todo.version" !in detailItems, detailItems.toString())
        assertTrue(Files.notExists(sample.resolve("design/basic/composed/model.yaml")))
        // 指定を外すと、項目は出ない
        val policies = TodosSysdevFiles.POLICIES
        val without = store()
        val text = without.read(DocumentId(policies))!!.text
        val start = text.indexOf("specifications:\n")
        assertTrue(start > 0, "サンプルの指定の位置")
        without.write(DocumentId(policies), text.substring(0, start) + "specifications: []\n")
        val plan = Generators.plan(WorkspaceSession(without))
        assertEquals(emptyList(), plan.errors)
        val regenerated = plan.outputs.filter { it.generator == "basic-entities" }.map { raw(it.text) }
        assertEquals(listOf("ENT-category", "ENT-tag", "ENT-todo", "ENT-todo-task"), regenerated.map { it["id"] })
        assertTrue(regenerated.flatMap(::items).none { it["key"] == "version" })
        // 接続していない方式は、確定の前に止める
        val unknown = store()
        unknown.write(DocumentId(policies), text.replace("rule: optimistic-lock", "rule: audit-trail"))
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

    private val basicMessages = "design/basic/final/messages.yaml"
    private val detailMessages = "design/detail/final/messages.yaml"

    /** 定義の文面が読むビュー（`$view: 名前`）の ID。 */
    private fun viewsReadBy(text: String) = Regex("\\\$view:\\s*([\\w-]+)").findAll(text).map { it.groupValues[1] }.toSet()

    /** 置き場所（.yde/ の下のフォルダ）にある定義のファイル。 */
    private fun definitionFiles(folder: String) = Files.walk(sample.resolve(".yde/$folder")).use { paths ->
        paths.filter { Files.isRegularFile(it) && it.toString().endsWith(".yaml") }.toList().sorted()
    }

    @Test
    fun `詳細設計のメッセージは 基本設計のメッセージと 1 対 1 で プログラム設計とアプリのレポートは 基本設計のメッセージに依存しない`() {
        // 詳細設計のメッセージ（DMSG-）は、基本設計のメッセージ（MSG-）1 件を 1 件にする。順は同じで、導出元を ID で参照し、プログラム設計が使う項目を、同じ値で持つ
        val basic = raw(Files.readString(sample.resolve(basicMessages)))
        val detail = raw(Files.readString(sample.resolve(detailMessages)))
        assertEquals("detail-message-list", Workspace.open(sample).schemaFor(DocumentId(detailMessages))?.id)
        assertEquals(listOf("documentId", "holes", "messages"), detail.keys.toList())
        assertEquals(basic["holes"], detail["holes"], "プレースホルダの意味も、詳細設計のメッセージへ渡す")
        val sources = rows(basic, "messages")
        val records = rows(detail, "messages")
        assertEquals(114, sources.size)
        assertEquals(sources.map { it["id"] }, records.map { it["source"] }, "件数と順が同じで、導出元は基本設計のメッセージの ID")
        assertEquals(sources.map { "D" + it["id"] }, records.map { it["id"] }, "ID は、導出元の ID の接頭辞を DMSG- に替えたもの")
        for ((source, record) in sources.zip(records)) {
            assertEquals(listOf("key", "kind", "text", "operation", "input", "check").map { source[it] }, listOf("key", "kind", "text", "operation", "input", "check").map { record[it] }, record["id"].toString())
            assertEquals(setOf("id", "source") + source.keys.filter { it != "source" }.map { it.toString() }, record.keys.map { it.toString() }.toSet(), "基本設計のメッセージのテキストの生成元は、持たない: ${record["id"]}")
        }
        assertEquals(58, records.count { "check" in it.keys }, "入力バリデーションのメッセージ")
        assertEquals(mapOf("id" to "DMSG-complete-todo.state", "source" to "MSG-complete-todo.state", "key" to "complete-todo.state", "kind" to "状態エラー",
            "text" to "「{id}」は「{state}」なので、「TODOを完了する」はできません（できるのは「対応中」のとき）"), records.single { it["source"] == "MSG-complete-todo.state" })
        assertEquals(mapOf("id" to "DMSG-input.add-category.name.required", "source" to "MSG-input.add-category.name.required", "kind" to "入力エラー", "text" to "カテゴリ名を入力してください",
            "operation" to "ACT-add-category", "input" to "PRM-add-category.name", "check" to "required"), records.single { it["source"] == "MSG-input.add-category.name.required" })
        // メッセージ設計のビュー（詳細設計のレビュー用）は、1 件を 1 行で、同じ順に出す
        val ws = Workspace.open(sample)
        val design = Views.resolve(assertNotNull(Views.load(ws.root, ws.schemas).view("message-design")), ws.index, ws::treeOf, ws::schemaFor, emptyMap())
        assertEquals(records.map { it["id"] }, design.map { it.id })

        // プログラム設計の変換定義と規則ライブラリは、基本設計の変換定義に依存せず、基本設計のレコードを選ぶビューを読まない。
        // メッセージを読む定義は、詳細設計のメッセージ（detail-messages）に依存する
        val schemaPlaces = definitionFiles("schemas").associate { raw(Files.readString(it)).let { schema -> schema["id"] to schema["match"]?.toString() } }
        val views = definitionFiles("views").associate { raw(Files.readString(it)).let { view -> view["id"].toString() to view } }
        fun basicViews(text: String) = viewsReadBy(text).filter { id ->
            val selected = (views.getValue(id)["rows"] as? Map<*, *>)?.get("schemaIds") as? List<*> ?: emptyList<Any?>()
            id in setOf("messages-input", "basic-model-messages") || selected.any { schemaPlaces[it]?.startsWith("design/basic/") == true }
        }
        val programs = definitionFiles("transforms/design/program")
        assertEquals(15, programs.size)
        val definitions = Generators.definitions(WorkspaceSession(FileSystemDocumentStore(sample))).first.associateBy { it.id }
        val readers = mutableSetOf<String>()
        for (file in programs) {
            val text = Files.readString(file)
            val definition = raw(text)
            assertEquals(emptyList(), basicViews(text), "$file が、基本設計のレコードを選ぶビューを読んでいる")
            if (definition["kind"] == "library") continue
            val dependsOn = definitions.getValue(definition["id"].toString()).dependsOn
            assertEquals(emptyList(), dependsOn.filter { it.startsWith("basic-") }, "${definition["id"]} が、基本設計の変換定義に依存している")
            val uses = (definition["uses"] as? List<*>).orEmpty()
            if ("process-records" in uses || viewsReadBy(text).any { it in setOf("detail-messages-input", "detail-model-messages") }) {
                readers += definition["id"].toString()
                assertTrue("detail-messages" in dependsOn, "${definition["id"]} は、詳細設計のメッセージを作る定義に依存する: $dependsOn")
            }
        }
        assertEquals(setOf("application-service-inputs", "application-service-bindings", "application-service-programs", "application-process-gate",
            "application-web-forms", "application-web-bindings", "application-web"), readers, "詳細設計のメッセージを読むプログラム設計の定義")
        assertEquals(setOf("basic-messages", "detail-document-input-gate"), definitions.getValue("detail-messages").dependsOn.toSet(), "詳細設計のメッセージの入力は、基本設計のメッセージだけ")
        // 系譜（generate --lineage）でもチェックする。プログラム設計の定義と、詳細設計のメッセージの定義は、スコープが design で、業務モデルを model から読めない。
        // 詳細設計のメッセージの定義が、基本設計のメッセージのレコードから読む項目は、レコードに持たせる項目と同じ（導出元にする id と、プレースホルダの意味・キー・種類・テキスト・操作・入力・検査の種類）
        val lineage = Generators.lineage(WorkspaceSession(FileSystemDocumentStore(sample))).associateBy { it["id"] }
        for (file in programs) {
            val definition = raw(Files.readString(file))
            if (definition["kind"] != "library") assertEquals("design", lineage.getValue(definition["id"])["scope"], "${definition["id"]} のスコープ")
        }
        assertEquals("design", lineage.getValue("detail-messages")["scope"])
        assertEquals(listOf("values.record.holes", "values.record.messages") + listOf("id", "key", "kind", "text", "operation", "input", "check").map { "values.record.messages[*].$it" },
            lineage.getValue("detail-messages")["reads"])
        assertEquals(setOf("application-service-inputs", "application-service-bindings", "application-service-programs", "application-process-gate"),
            lineage.values.filter { "process-records" in (it["uses"] as? List<*>).orEmpty() }.map { it["id"] }.toSet(), "規則ライブラリ process-records を取り込む定義")
        // アプリのレポートも、基本設計のレコードを選ぶビューを読まない（入力バリデーションのメッセージは、Form のプログラム設計から読む）
        for (file in definitionFiles("reports/application")) assertEquals(emptyList(), basicViews(Files.readString(file)), "$file が、基本設計のレコードを選ぶビューを読んでいる")
        assertEquals(setOf("application-configuration-input", "application-validation-messages-input"),
            viewsReadBy(Files.readString(sample.resolve(".yde/reports/application/app-validation-messages.yaml"))))
        // 基本設計のメッセージを読むビューを読むのは、詳細設計の定義だけ（メッセージ設計と、一覧画面のテンプレート）
        val basicReaders = definitionFiles("transforms").filter { file -> viewsReadBy(Files.readString(file)).any { it in setOf("messages-input", "basic-model-messages") } }
            .map { it.fileName.toString() }.toSet()
        assertEquals(setOf("detail-messages.yaml", "detail-pages-lists.yaml"), basicReaders)
    }

    @Test
    fun `メッセージのテキストに関わる入力の変更は 詳細設計のメッセージと プログラム設計を通って アプリのメッセージのリソースまで届く`() {
        // 基本設計の個別のオーバーライド: メッセージのテキスト（業務エラー・入力バリデーション・0 件・二重送信）、操作の名称（完了通知のテキストに入る）、入力の上限（文字数のメッセージに入る）。
        // 状態エラーのテキストは、業務モデルの Lifecycle の文のコピーなので、操作の名称のオーバーライドは入らない（ステップ 6-5 より前から同じ。UX-445）
        val input = store()
        input.write(DocumentId(TodosSysdevFiles.DECISIONS), TodosSysdevFiles.decisions(sample, listOf(
            "{id: BDEC-901, target: MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります（確認用）。}, reason: 検証}",
            "{id: BDEC-902, target: MSG-input.add-category.name.required, set: {text: カテゴリ名は必須です（確認用）}, reason: 検証}",
            "{id: BDEC-903, target: MSG-list.empty.todo, set: {text: TODO はありません（確認用）}, reason: 検証}",
            "{id: BDEC-904, target: MSG-error.token, set: {text: やり直してください（確認用）}, reason: 検証}",
            "{id: BDEC-911, target: ACT-cancel-todo, set: {label: TODOを取りやめる}, reason: 検証}",
            "{id: BDEC-913, target: PRM-complete-todo.result, set: {maxLength: 123}, reason: 検証}",
        )))
        val plan = Generators.plan(WorkspaceSession(input))
        assertEquals(emptyList(), plan.errors)
        fun doc(path: String) = raw(plan.outputs.single { it.document.value == path }.text)
        // 詳細設計のメッセージ: 導出元のテキストが、そのまま届く（ID・キー・導出元は変わらない）
        val records = rows(doc(detailMessages), "messages").associateBy { it["source"] }
        assertEquals(listOf("DMSG-complete-todo.no-open-task", "complete-todo.no-open-task", "未完了の作業があります（確認用）。"),
            records.getValue("MSG-complete-todo.no-open-task").let { listOf(it["id"], it["key"], it["text"]) })
        assertEquals("カテゴリ名は必須です（確認用）", records.getValue("MSG-input.add-category.name.required")["text"])
        assertEquals("TODO はありません（確認用）", records.getValue("MSG-list.empty.todo")["text"])
        assertEquals("やり直してください（確認用）", records.getValue("MSG-error.token")["text"])
        assertEquals("「TODOを取りやめる」が済みました（{id}）", records.getValue("MSG-cancel-todo.done")["text"], "操作の名称は、完了通知のテキストに入る")
        val refusal = "「{id}」は「{state}」なので、「TODOを中止する」はできません（できるのは「未完了」のとき）"
        assertEquals(refusal, records.getValue("MSG-cancel-todo.state")["text"], "状態エラーのテキストは、業務モデルの Lifecycle の文のまま（UX-445）")
        assertTrue("123" in records.getValue("MSG-input.complete-todo.result.length")["text"].toString())
        assertEquals(rows(doc(basicMessages), "messages").map { it["text"] }, rows(doc(detailMessages), "messages").map { it["text"] }, "テキストは、基本設計のメッセージと同じ")
        // プログラム設計: Web のメッセージカタログ（キーとテキスト）、Form の入力バリデーションのメッセージ、Service のステップ（業務エラーのテキスト）
        val web = doc("design/program/final/application-web.yaml")
        val catalogue = rows(map(web, "messages"), "messages").associate { it["key"] to it["text"] }
        assertEquals(listOf("未完了の作業があります（確認用）。", "TODO はありません（確認用）", "やり直してください（確認用）"),
            listOf("complete-todo.no-open-task", "list.empty.todo", "error.token").map { catalogue[it] })
        assertTrue("TODOを取りやめる" in catalogue["cancel-todo.done"].toString())
        assertEquals(refusal, catalogue["cancel-todo.state"])
        assertEquals(56, catalogue.size, "キーを持つメッセージだけが、カタログに出る")
        val validation = rows(doc("design/program/final/application-web-forms.yaml"), "validationMessages").associate { it["key"] to it["text"] }
        assertEquals("カテゴリ名は必須です（確認用）", validation["validation.NotNull.addCategoryForm.name"])
        assertTrue("123" in validation["validation.Size.completeTodoForm.result"].toString())
        // 処理フロー・Controller・一覧画面のレコードが持つ MSG-… の参照は、ID の文字からではなく、詳細設計のメッセージの導出元で照合して、キーにする。
        // 詳細設計のメッセージのキーだけを変えた入力（依存する生成を省いた試験用の定義。確定値は、生成物の印の無い入力にする）で、変えたキーが、プログラム設計に出る
        val saved = TodosSysdevFiles.inputs(sample).filter { it.toString().endsWith(".yaml") }.associate {
            val path = sample.relativize(it).toString().replace('\\', '/')
            path to Files.readString(it).let { text -> if ("/final/" in path) YamlIO.dumpPlain(YamlIO.fromAny(raw(text))) else text }
        }
        val renamed = saved.getValue(detailMessages).replace("key: check.closed-has-no-open-task\n", "key: renamed.check\n").replace("key: list.empty.todo\n", "key: renamed.empty\n")
        assertTrue("key: renamed.check\n" in renamed && "key: renamed.empty\n" in renamed && "source: MSG-check.closed-has-no-open-task\n" in renamed)
        for ((generator, expected) in listOf(
            "application-service-programs" to listOf("value: renamed.check"),
            "application-web" to listOf("- renamed.check", "key: renamed.check", "empty: renamed.empty", "key: renamed.empty"),
        )) {
            val probe = InMemoryDocumentStore(saved + (detailMessages to renamed))
            val definition = raw(saved.getValue(TodosSysdevFiles.definition(sample, "transforms", generator))).toMutableMap()
            definition["id"] = "detail-messages-probe"
            definition["dependsOn"] = emptyList<String>()
            definition["output"] = "probe/detail-messages.yaml"
            probe.write(DocumentId(".yde/transforms/design/program/detail-messages-probe.yaml"), YamlIO.dumpPlain(YamlIO.fromAny(definition)))
            val probed = Generators.plan(WorkspaceSession(probe), setOf("detail-messages-probe"))
            assertEquals(emptyList(), probed.errors, generator)
            val text = probed.outputs.single().text
            assertEquals(emptyList(), expected.filter { it !in text }, "$generator に、詳細設計のメッセージのキーが出る")
            assertTrue("check.closed-has-no-open-task" !in text && "list.empty.todo" !in text, "$generator に、MSG-… の ID の文字から作ったキーが残っていない")
        }
        // アプリのメッセージのリソース: 生成した確定値を書いたコピーで、レポートを作る（web-model.json の messages と、入力バリデーションのメッセージの Java ソース）
        val copy = Files.createTempDirectory("sysdev-detail-messages")
        try {
            TodosSysdevFiles.copy(sample, copy)
            plan.outputs.forEach { output -> copy.resolve(output.document.value).also { Files.createDirectories(it.parent) }.let { Files.writeString(it, output.text) } }
            val workspace = Workspace.open(copy)
            val reports = Reports.load(copy)
            val loaded = Views.load(copy, workspace.schemas)
            assertEquals(emptyList(), reports.errors)
            fun rendered(id: String) = Reports.run(reports.reports.single { it.def.id == id }, emptyMap(), loaded, workspace.index, workspace::treeOf, workspace::schemaFor)
                .also { assertEquals(emptyList(), it.missing, id) }.text
            val model = rendered("app-web-model")
            for (text in listOf("未完了の作業があります（確認用）。", "TODO はありません（確認用）", "やり直してください（確認用）", "TODOを取りやめる")) assertTrue(text in model, "web-model.json に届く: $text")
            assertTrue("未完了の作業があります。" !in model || "未完了の作業があります（確認用）。" in model)
            val messages = rendered("app-validation-messages")
            assertTrue("messages.put(\"validation.NotNull.addCategoryForm.name\", \"カテゴリ名は必須です（確認用）\");" in messages, messages.lines().filter { "addCategoryForm" in it }.toString())
            assertTrue(messages.lines().any { "validation.Size.completeTodoForm.result" in it && "123" in it })
        } finally { copy.toFile().deleteRecursively() }
    }

    @Test
    fun `基本設計と詳細設計のメッセージの食い違いは 検証が止め 詳細設計のメッセージへのオーバーライドは受け付けない`() {
        fun errors(input: InMemoryDocumentStore) = TodosSysdevFiles.validationErrors(input, sample).filter { it.startsWith(basicMessages) || it.startsWith(detailMessages) }
        fun changed(file: String, change: (String) -> String) = store().also { input -> input.write(DocumentId(file), change(input.read(DocumentId(file))!!.text)) }
        assertEquals(emptyList(), errors(store()), "サンプルは、1 対 1 で、内容が同じ")
        val missing = "を導出元にする詳細設計のメッセージ（design/detail/final/messages.yaml の DMSG-）が、ちょうど 1 つではありません（generate で作り直します）"
        val differs = "が、導出元の基本設計のメッセージと食い違っています（generate で作り直します。テキストを変えるのは、基本設計の個別のオーバーライド）"
        val record = """
            |  - id: DMSG-suspend-todo.state
            |    source: MSG-suspend-todo.state
            |    key: suspend-todo.state
            |    kind: 状態エラー
            |    text: 「{id}」は「{state}」なので、「TODOを中断する」はできません（できるのは「対応中」のとき）
            |""".trimMargin()
        // 詳細設計のメッセージが足りない（基本設計のメッセージに、詳細設計のメッセージが無い）
        errors(changed(detailMessages) { text -> text.replace(record, "").also { assertTrue(it != text) } }).let { found ->
            assertEquals(listOf("$basicMessages:messages[1]: メッセージ「MSG-suspend-todo.state」$missing"), found.map { it.substringBefore(" — ") })
        }
        // 詳細設計のメッセージが余っている（導出元が無い）・重なっている（同じ導出元が 2 件）
        errors(changed(detailMessages) { it + "  - {id: DMSG-extra, source: MSG-nothing, key: extra, kind: 完了通知, text: 余り}\n" }).let { found ->
            assertEquals(listOf("$detailMessages:messages[114].source: 参照「MSG-nothing」（messages[114].source）を解決できません"), found)
        }
        errors(changed(detailMessages) { it + record.replace("DMSG-suspend-todo.state", "DMSG-suspend-todo.copy") }).let { found ->
            assertEquals(listOf("$basicMessages:messages[1]: メッセージ「MSG-suspend-todo.state」$missing"), found.map { it.substringBefore(" — ") })
        }
        // 詳細設計のメッセージだけが古い（基本設計のメッセージのテキスト・キーが変わったのに、詳細設計を作り直していない）
        errors(changed(basicMessages) { text -> text.replace("できません（できるのは「対応中」のとき）\n    source: TRN-todo-lifecycle.suspend-todo", "できません。\n    source: TRN-todo-lifecycle.suspend-todo").also { assertTrue(it != text) } }).let { found ->
            assertEquals(listOf("$detailMessages:messages[1]: 詳細設計のメッセージ「DMSG-suspend-todo.state」$differs"), found.map { it.substringBefore(" — ") })
        }
        errors(changed(detailMessages) { text -> text.replace("    key: suspend-todo.state\n", "    key: suspend-todo.status\n").also { assertTrue(it != text) } }).let { found ->
            assertEquals(listOf("$detailMessages:messages[1]: 詳細設計のメッセージ「DMSG-suspend-todo.state」$differs"), found.map { it.substringBefore(" — ") })
        }
        // レコードの形: キーも検査の種類も無いレコード・知らないキー・ID の形は、スキーマが止める
        errors(changed(detailMessages) { text -> text.replace("    key: suspend-todo.state\n", "").also { assertTrue(it != text) } }).let { found ->
            assertTrue(found.any { "メッセージ DMSG-suspend-todo.state に、キー（key）も、検査の種類（check）もありません" in it }, found.toString())
        }
        errors(changed(detailMessages) { text -> text.replace("    key: suspend-todo.state\n", "    key: suspend-todo.state\n    label: 中断\n") }).let { found ->
            assertTrue(found.any { it.startsWith("$detailMessages:messages[1].label: スキーマに定義されていない項目です: label") }, found.toString())
        }
        errors(changed(detailMessages) { text -> text.replace("  - id: DMSG-suspend-todo.state\n", "  - id: MSGX-suspend-todo.state\n") }).let { found ->
            assertTrue(found.any { it.startsWith("$detailMessages:messages[1].id:") && "^DMSG-" in it }, found.toString())
        }
        // 詳細設計だけが古いとき、生成は、詳細設計のメッセージを作り直す（最新ではない）。作り直した内容は、サンプルと同じ
        val stale = changed(detailMessages) { it.replace("できません（できるのは「対応中」のとき）", "できません") }
        Generators.plan(WorkspaceSession(stale)).let { plan ->
            assertEquals(emptyList(), plan.errors)
            assertEquals(listOf(detailMessages), plan.updated.map { it.value })
            assertEquals(Files.readString(sample.resolve(detailMessages)), plan.outputs.single { it.document.value == detailMessages }.text)
        }
        // 詳細設計のメッセージ（DMSG-）は、個別のオーバーライドの対象にできない（テキストを変えるのは、基本設計の個別のオーバーライド）。入力バリデーションが止める
        val overridden = store().also { it.write(DocumentId(DETAIL_DECISIONS), TodosSysdevFiles.detailDecisions(sample, listOf("{id: DDEC-901, target: DMSG-error.token, set: {text: 変える}, reason: 検証}"))) }
        for (target in listOf(null, "detail-messages", "application-web")) {
            val plan = Generators.plan(WorkspaceSession(overridden), setOfNotNull(target))
            assertTrue(plan.errors.first().startsWith("detail-document-input-gate.input: \$validate: 検査に失敗しました") && "現在値: DMSG-error.token" in plan.errors.first(), plan.errors.toString())
            assertTrue(plan.transaction.operations.isEmpty())
        }
    }
}
