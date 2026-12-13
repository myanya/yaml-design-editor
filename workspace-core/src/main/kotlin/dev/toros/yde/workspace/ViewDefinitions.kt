package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.parseYPath
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.semantic.schema.BuiltinTypes
import dev.toros.yde.semantic.schema.ExpressionFields
import dev.toros.yde.semantic.schema.DisplayCore
import dev.toros.yde.semantic.schema.FieldDef
import dev.toros.yde.semantic.schema.NumberDisplay
import dev.toros.yde.semantic.schema.ValueFormat
import dev.toros.yde.semantic.schema.FieldType
import dev.toros.yde.semantic.schema.QueryNodeKind
import dev.toros.yde.semantic.schema.QuerySpec
import dev.toros.yde.semantic.schema.ValueExpr
import dev.toros.yde.semantic.schema.globToRegex
import dev.toros.yde.semantic.schema.AnyIndex
import dev.toros.yde.semantic.schema.PathPattern
import dev.toros.yde.semantic.SemanticValues
import dev.toros.yde.semantic.VirtualBacklinksDef
import dev.toros.yde.semantic.VirtualDetailDef
import dev.toros.yde.semantic.VirtualDocAttachment
import dev.toros.yde.semantic.VirtualDocBacklinkColumn
import dev.toros.yde.semantic.VirtualDocBacklinksDef
import dev.toros.yde.semantic.VirtualDocEach
import dev.toros.yde.semantic.VirtualDocGrid
import dev.toros.yde.semantic.VirtualDocSection
import dev.toros.yde.semantic.schema.DerivationSelector
import dev.toros.yde.semantic.VirtualDocViewDef
import dev.toros.yde.semantic.VirtualEachDef
import dev.toros.yde.semantic.VirtualGridDef
import dev.toros.yde.semantic.VirtualCorrectionsDef
import dev.toros.yde.semantic.LensArrow
import dev.toros.yde.semantic.LensFilter
import dev.toros.yde.semantic.LensFilterMode
import dev.toros.yde.semantic.LensFilterKeep
import dev.toros.yde.semantic.VirtualDiagramNotationDef
import dev.toros.yde.semantic.VirtualLensDef
import dev.toros.yde.semantic.VirtualLensRelation
import dev.toros.yde.semantic.VirtualDashboardDef
import dev.toros.yde.semantic.DashboardPlacement
import dev.toros.yde.semantic.DashboardInputType
import dev.toros.yde.semantic.DashboardInput
import dev.toros.yde.semantic.schema.SchemaTreeParser
import dev.toros.yde.semantic.schema.RefTarget
import dev.toros.yde.semantic.schema.RefScope
import dev.toros.yde.semantic.DashboardSection
import dev.toros.yde.semantic.DashboardFlow
import dev.toros.yde.semantic.DashboardFlowDirection
import dev.toros.yde.semantic.DashboardFlowGroup
import dev.toros.yde.semantic.DashboardFlowStart
import dev.toros.yde.semantic.DashboardFlows
import dev.toros.yde.semantic.DashboardHistory
import dev.toros.yde.semantic.DashboardMove
import dev.toros.yde.semantic.schema.ActionRequire
import dev.toros.yde.semantic.schema.TransitionCause
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.semantic.VirtualMatrixCells
import dev.toros.yde.semantic.VirtualMatrixDef
import dev.toros.yde.semantic.SeriesColumn
import dev.toros.yde.semantic.VirtualMatrixKey
import dev.toros.yde.semantic.VirtualNewRowDef
import dev.toros.yde.semantic.VirtualOrderKey
import dev.toros.yde.semantic.schema.ExpressionValue
import dev.toros.yde.semantic.VirtualRowsDef
import dev.toros.yde.semantic.VirtualViewColumn
import dev.toros.yde.semantic.VirtualViewDefinition
import dev.toros.yde.semantic.ExtensionViewDef
import dev.toros.yde.semantic.VirtualDocEmbed
import dev.toros.yde.semantic.VirtualViewSource
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.validate.Severity
import dev.toros.yde.workspace.validate.CheckIssue
import dev.toros.yde.workspace.validate.CodedChecks
import dev.toros.yde.workspace.validate.IssueDelivery

/**
 * 定義のエラーで読み込めなかったビュー定義の文書 1 つ。id は文書に書かれた id（読めなければ null）、
 * message はファイル名を付けない文面（一覧の errors には、ファイル名を付けて入る）。
 */
data class ViewLoadFailure(val source: DocumentId, val id: String?, val message: String)

/** 読み込んだビュー定義の一式（エラー収集つき）。 */
data class ViewCatalog(
    val views: List<VirtualGridDef>,
    val docViews: List<VirtualDocViewDef>,
    val errors: List<String>,
    /** レンズの見え方（kind: lens）。レンズは全部の定義を合わせて読む。 */
    val lensViews: List<VirtualLensDef> = emptyList(),
    val dashboards: List<VirtualDashboardDef> = emptyList(),
    /** 拡張の種類のビュー（chart など。ADR-0014）。読めるのは入口が登録した種類だけ。 */
    val extensionViews: List<ExtensionViewDef> = emptyList(),
    val notations: List<VirtualDiagramNotationDef> = emptyList(),
    /** 定義のエラーで読み込めなかった文書（errors にも同じ文面が入る。ID を指定されたときに、原因を答えるのに使う）。 */
    val failures: List<ViewLoadFailure> = emptyList(),
) {
    fun view(id: String): VirtualGridDef? = views.firstOrNull { it.id == id }

    fun docView(id: String): VirtualDocViewDef? = docViews.firstOrNull { it.id == id }


    fun extensionView(id: String): ExtensionViewDef? = extensionViews.firstOrNull { it.id == id }

    /** 文書に適用する文書ビュー。スキーマの match と同じ「定義ファイル名順の先勝ち」。 */
    fun docViewFor(relPath: String, schemaId: String?): VirtualDocViewDef? =
        docViews.firstOrNull { it.appliesTo(relPath, schemaId) }
}

/**
 * ビュー定義（`_views` 配下の YAML）の読み取りとリント（P27 段D の D-c で、root の core/Views.kt から移した）。
 * 宣言の型と解決は semantic-core の semantic/VirtualViews.kt。ここに置くのは、リントが「作り先に合うスキーマ」を選ぶ
 * （WorkspaceSchema.matches）ため。root の core.Views は、ファイルを読んでここを呼ぶ窓口。
 */
object ViewDefinitions {

    /** 中核の種類（拡張の種類はこれと重ねない。ADR-0014）。 */
    val CORE_KINDS: List<String> = listOf("grid", "document", "matrix", "lens", "dashboard", "diagram-notation")

    /** ビュー定義文書のファイル名（エラーの文面の先頭に使う）。 */
    /** 誤りの文に出す名前（ゾーンから見た場所。下のフォルダなら `business/todo.yaml`）。 */
    private fun fileName(source: DocumentId): String = dev.toros.yde.workspace.layout.WorkspaceLayout.nameInZone(source.value)

    /**
     * ビュー定義の一式を読み込む（エラー収集つき）。sources は（文書ID, 本文）の、定義ファイル名順。
     * schemas を渡すと、definition 参照の列展開（R14-02）と、ビュー→スキーマの整合検査（リント）が有効になる。
     * kinds は入口が登録した拡張の種類（chart など。ADR-0014）。渡さなければ中核の種類だけを読む。
     */
    fun load(sources: List<Pair<DocumentId, String>>, schemas: List<WorkspaceSchema> = emptyList(), kinds: List<ViewKind> = emptyList()): ViewCatalog {
        val all = mutableListOf<VirtualViewDefinition>().apply { addAll(DiagramDefinitions.builtins) }
        val errors = mutableListOf<String>()
        val failures = mutableListOf<ViewLoadFailure>()
        sources.forEach { (source, text) ->
            var writtenId: String? = null
            runCatching {
                val raw = YamlIO.parseToRaw(text) as? Map<*, *>
                    ?: error("ルートはobjectである必要があります")
                writtenId = raw["id"]?.toString()
                parseView(raw, source, schemas, kinds)
            }.onSuccess { all += it }
                .onFailure {
                    val message = it.message ?: it::class.simpleName.orEmpty()
                    failures += ViewLoadFailure(source, writtenId, message)
                    errors += "${fileName(source)}: $message"
                }
        }
        all.groupBy { it.id }.filterValues { it.size > 1 }.forEach { (id, duplicates) ->
            errors += "ビューID「$id」が重複しています（${duplicates.joinToString(", ") { fileName(it.source) }}）"
        }
        val views = all.filterIsInstance<VirtualGridDef>()
        val docViews = all.filterIsInstance<VirtualDocViewDef>()
        val lensViews = all.filterIsInstance<VirtualLensDef>()
        val notations = all.filterIsInstance<VirtualDiagramNotationDef>()
        lensViews.forEach { lens -> DiagramDefinitions.lint(lens.appearance, notations).forEach { errors += "${fileName(lens.source)}: $it" } }
        val dashboards = all.filterIsInstance<VirtualDashboardDef>()
        val extensionViews = all.filterIsInstance<ExtensionViewDef>()
        fun kindOf(def: ExtensionViewDef): ViewKind? = kinds.firstOrNull { it.id == def.viewKind }
        // ダッシュボードの区画に置けるもの: グリッド・クロス集計と、区画に置ける拡張の種類
        val dashboardTargets = (listOf("グリッド", "クロス集計") + kinds.filter { it.inDashboard }.map { it.label }).joinToString("・")
        if (dashboards.count { it.default } > 1) errors += "既定のダッシュボード（default: true）は1件だけ指定してください"
        dashboards.forEach { dashboard ->
            dashboard.sections.forEach { section ->
                val target = all.filter { it.id == section.view }
                val single = target.singleOrNull()
                when {
                    single is ExtensionViewDef && kindOf(single)?.inDashboard == true -> if (section.filter != null) {
                        errors += "${fileName(dashboard.source)}: ${single.kindLabel}の区画にはfilterを指定できません（絞り込みは元の表で）"
                    }
                    single !is VirtualGridDef ->
                        errors += "${fileName(dashboard.source)}: sections.${section.id}.view「${section.view}」は一意な${dashboardTargets}を参照してください"
                    single.matrix != null && section.filter != null ->
                        errors += "${fileName(dashboard.source)}: クロス集計の区画にはfilterを指定できません（合計との不一致を防ぐため）"
                }
            }
            // 流れ（flow）: 段は行に対象を持つ区画（グリッド。クロス集計・チャートは段にしない）
            dashboard.flow?.steps?.forEach { step ->
                val section = dashboard.sections.firstOrNull { it.id == step } ?: return@forEach
                val single = all.filter { it.id == section.view }.singleOrNull()
                if (single is VirtualGridDef && single.matrix != null || single is ExtensionViewDef)
                    errors += "${fileName(dashboard.source)}: flow.steps の「$step」はグリッドの区画にしてください（クロス集計・チャートは段にできません）"
            }
            // 行の ID を押したときに開く文書ビュー（opens）: 要素の個票（idPattern を書いた文書ビュー）
            dashboard.sections.forEach { section ->
                val opens = section.opens ?: return@forEach
                val target = all.filter { it.id == opens }.singleOrNull()
                if (target !is VirtualDocViewDef || target.idPattern == null)
                    errors += "${fileName(dashboard.source)}: sections.${section.id}.opens「$opens」は一意な、idPattern を書いた文書ビューを参照してください"
            }
            DashboardFlows.lint(dashboard).forEach { errors += "${fileName(dashboard.source)}: $it" }
            if (schemas.isNotEmpty()) errors += lintDashboard(dashboard, schemas)
        }
        // 拡張の種類の点検（チャートの元の表の有無・フローの適用先のスキーマなど）は種類が行う
        extensionViews.forEach { def ->
            val kind = kindOf(def) ?: return@forEach
            val found = kind.lint(def, all, schemas) + (if (schemas.isNotEmpty()) kind.lintDefinition(def, schemas) else emptyList())
            found.forEach { errors += "${fileName(def.source)}: $it" }
        }
        if (schemas.isNotEmpty()) errors += lint(views, docViews, schemas)
        if (schemas.isNotEmpty()) errors += lintLens(lensViews, schemas)
        // 既定の個票（default: false でない要素の個票）は、同じ ID の形・同じ文書の絞り込みに 1 つ（2 つあると、開くビューが読み込みの順で決まる）
        docViews.filter { it.idPattern != null && it.default }.groupBy { Triple(it.idPattern, it.schemaId, it.match) }
            .filterValues { it.size > 1 }.forEach { (key, duplicates) ->
                errors += "idPattern「${key.first}」の既定の個票が複数あります（${duplicates.joinToString(", ") { fileName(it.source) }}）。" +
                    "既定にしないビューに default: false を書き、ダッシュボードの区画の opens で開きます"
            }
        docViews.forEach { doc ->
            fun check(section: VirtualDocSection, w: String) {
                section.each?.sections?.forEachIndexed { k, inner -> check(inner, "$w.sections[$k]") }
                section.embed?.takeIf { it.inline == null }?.let { embed ->
                    val matches = all.filter { it.id == embed.view }
                    if (matches.size != 1 || (matches.single() as? ExtensionViewDef)?.viewKind != embed.kind) {
                        errors += "${fileName(doc.source)}: $w.${embed.kind}.view「${embed.view}」は一意な${embed.label}（kind: ${embed.kind}）を参照してください"
                    }
                }
                // 表の埋め込み: 一意なグリッドかクロス集計で、受け取る値の名前はその表の params に宣言されていること
                section.grid?.let { grid ->
                    val target = all.filter { it.id == grid.view }.singleOrNull() as? VirtualGridDef
                    if (target == null) {
                        errors += "${fileName(doc.source)}: $w.grid.view「${grid.view}」は一意なグリッドかクロス集計（kind: grid / matrix）を参照してください"
                    } else {
                        grid.params.keys.filterNot { it in target.params }.forEach { name ->
                            errors += "${fileName(doc.source)}: $w.grid.params「$name」はビュー「${grid.view}」の params にありません" +
                                "（params: ${target.params.joinToString(", ").ifEmpty { "なし" }}）"
                        }
                        // 見せる列: クロス集計は列が軸から決まるので選べない。グリッドは見出しが列にあること（要素ごとに広げる列は選べない）
                        if (grid.columns.isNotEmpty()) {
                            if (target.matrix != null) {
                                errors += "${fileName(doc.source)}: $w.grid.columns はクロス集計（kind: matrix）の表には書けません（列は軸から決まります）"
                            } else {
                                val labels = target.columns.filter { it.each == null }.map { it.label }
                                grid.columns.filterNot { it in labels }.forEach { label ->
                                    errors += "${fileName(doc.source)}: $w.grid.columns「$label」はビュー「${grid.view}」の列にありません" +
                                        "（列: ${labels.joinToString(", ").ifEmpty { "なし" }}）"
                                }
                            }
                        }
                    }
                }
            }
            doc.sections.forEachIndexed { i, section -> check(section, "sections[$i]") }
        }
        return ViewCatalog(
            views = views, docViews = docViews, errors = errors, failures = failures, lensViews = lensViews, dashboards = dashboards,
            extensionViews = extensionViews, notations = notations,
        )
    }

    /**
     * ビュー定義1件（編集中の未保存ツリーでもよい）の検査（UX-43）。
     * パース不能はその内容を1件、パースできればリント（ビュー→スキーマの整合検査）の指摘を返す。
     * 検証パネルが `_views` の文書を開いている間、保存を待たずにその場で指摘を出すために使う。
     */
    fun lintDocument(root: YNode?, source: DocumentId, schemas: List<WorkspaceSchema>, kinds: List<ViewKind> = emptyList()): List<String> {
        if (root == null) return emptyList()  // パースエラーは検証本体が報告する
        val raw = runCatching { YamlIO.parseToRaw(YamlIO.dumpPlain(root)) }.getOrNull() as? Map<*, *>
            ?: return listOf("ビュー定義のルートはobjectである必要があります")
        val def = runCatching { parseView(raw, source, schemas, kinds) }
            .getOrElse { return listOf(it.message ?: (it::class.simpleName ?: "定義を解析できません")) }
        return when (def) {
            is VirtualGridDef -> lint(listOf(def), emptyList(), schemas)
            is VirtualDocViewDef -> lint(emptyList(), listOf(def), schemas)
            is VirtualLensDef -> lintLens(listOf(def), schemas)
            is VirtualDiagramNotationDef -> emptyList()
            is VirtualDashboardDef -> lintDashboard(def, schemas)
            // 拡張の種類: 定義 1 件で分かる点検だけ（チャートの元の表の有無のような一式を見る点検は load で行う）
            is ExtensionViewDef -> kinds.firstOrNull { it.id == def.viewKind }?.lintDefinition(def, schemas).orEmpty()
        }
    }

    /** 読み込みエラーの文面の先頭の、種類の引用（`kind: lens では…`・`kind: matrix の rows は…`）。この後ろは場所ではない。 */
    private const val KIND_QUOTE = "kind: "

    /**
     * ビュー定義 1 件の読み込みエラー（定義のエラーで読み込めない）を、文書の指摘にしたもの。読み込めれば null。
     * 文書の検証（CLI validate）に出す: 読み込めないビューは一覧にも出ず、ID を指定しても「見つかりません」になるので、原因を文書の指摘として出す。
     * 文面は、ビューの一覧の errors と同じ（ファイル名つき）。指摘の場所は、文面の先頭の場所（`order[0].of`・`columns[1].each.order`）のうち、
     * 文書の中にある所まで（無ければルート）。文面の先頭が場所でなく種類の引用（`kind: chart では使えないキーです: type`）なら、ルートにする
     * （`kind` の値の誤りではないので、`kind` を指さない）。リント（ビュー → スキーマの整合。読み込みは止めない）は含めない。
     * kinds は入口が登録した拡張の種類。YAML の構文エラー（root が null）は、文書の検証が指摘する。
     */
    fun loadIssue(root: YNode?, source: DocumentId, schemas: List<WorkspaceSchema>, kinds: List<ViewKind> = emptyList()): CheckIssue? {
        if (root == null) return null
        val message = runCatching {
            val raw = YamlIO.parseToRaw(YamlIO.dumpPlain(root)) as? Map<*, *> ?: error("ルートはobjectである必要があります")
            parseView(raw, source, schemas, kinds)
        }.exceptionOrNull()?.let { it.message ?: it::class.simpleName.orEmpty() } ?: return null
        val path = if (message.startsWith(KIND_QUOTE)) emptyList() else writtenPathIn(message.substringBefore(": ").substringBefore(" "), root)
        return CheckIssue(
            Severity.ERROR, "ビューの定義を読み込めません: ${fileName(source)}: $message", path,
            source = CodedChecks.source(CodedChecks.DEFINITION, "view-load", IssueDelivery.VALUE, emptyList(), path),
        )
    }

    /**
     * ビュー定義1件のパース（kind で分岐）。ステージングの定義ゲート（Staging）からも使う。
     * schemas は definition 参照の解決に使う（未指定時は definition を使う定義がパースエラーになる）。
     * kinds は入口が登録した拡張の種類（ADR-0014）。登録していない種類は「使える種類」を並べた誤りになる。
     */
    fun parseView(
        given: Map<*, *>, source: DocumentId, schemas: List<WorkspaceSchema> = emptyList(), kinds: List<ViewKind> = emptyList(),
    ): VirtualViewDefinition {
        // 条件に State を名前で書いた（where の state。UX-315）定義は、State の条件へ置き換えてから読む
        val raw = if (!StateConditions.uses(given)) given else {
            val found = mutableListOf<String>()
            val expanded = StateConditions.expand(given, StateConditions.loweringsOf(BehaviorChecks.compile(schemas)), found) as Map<*, *>
            found.firstOrNull()?.let { error(it) }
            expanded
        }
        return when (val kind = raw["kind"]?.toString()) {
            null, "grid" -> parseGridView(raw, source, schemas)
            "document" -> parseDocView(raw, source, schemas, kinds)
            "matrix" -> parseMatrixView(raw, source)
            "lens" -> parseLensView(raw, source)
            "diagram-notation" -> DiagramDefinitions.parse(raw, source)
            "dashboard" -> parseDashboard(raw, source, schemas)
            else -> kinds.firstOrNull { it.id == kind }?.parse(raw, source)
                ?: error("kind は ${(CORE_KINDS + kinds.map { it.id }).joinToString(" / ")} のいずれかである必要があります: $kind")
        }
    }

    private val PARAM_NAME = Regex("""[A-Za-z][A-Za-z0-9_]*""")

    /** 受け取る値（params）の宣言と、原文（rows / cells）で使っている `$名前` の点検。 */
    private fun parseParams(raw: Map<*, *>, used: Any?, where: String): List<String> {
        val params = when (val p = raw["params"]) {
            null -> emptyList()
            is List<*> -> p.map { it?.toString()?.takeIf { t -> PARAM_NAME.matches(t) } ?: error("$where.params は英字で始まる英数字の名前の配列で書きます") }
            else -> error("$where.params は名前の配列で書きます")
        }
        require(params.distinct().size == params.size) { "$where.params に同じ名前があります" }
        ActionRequire.referencedNames(used).firstOrNull { it !in params }
            ?.let { error("$where: 受け取る値「\$$it」が params に宣言されていません（rows / cells の \$名前は params に書いた名前だけ）") }
        return params
    }

    /** ダッシュボードの共有の入力（inputs）。 */
    /**
     * 共有の入力（inputs）。type は基底の種類（date / enum / string / ref）か、スキーマの型の名前（`common#タグ参照`。項目の定義と同じ）。
     * 型の名前は、その型の基底の種類で決まる: 選択肢なら型の選択肢、参照なら型の idPattern / scope が候補になる。
     * ref を直接書くときは、参照の項目と同じ idPattern / idPatterns / scope で候補を絞る。multiple は選択（enum / ref）だけ。
     */
    private fun parseInputs(raw: Any?, schemas: List<WorkspaceSchema>): List<DashboardInput> {
        val list = when (raw) {
            null -> return emptyList()
            is List<*> -> raw
            else -> error("dashboard.inputs は配列で書きます")
        }
        val tree = schemas.firstOrNull()?.tree
        val inputs = list.mapIndexed { i, item ->
            val at = "dashboard.inputs[$i]"
            val m = item as? Map<*, *> ?: error("$at はobjectで指定してください")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("key", "label", "type", "values", "default", "multiple", "idPattern", "idPatterns", "scope") }
                ?.let { error("$at: 未知のキーです: $it") }
            val key = m["key"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$at.key（名前）が必要です")
            require(PARAM_NAME.matches(key)) { "$at.key は英字で始まる英数字で書きます: $key" }
            require(key != "today") { "$at.key に today は使えません（基準日の名前）" }
            val typeText = m["type"]?.toString()?.takeIf { it.isNotBlank() }
            val baseKind = typeText?.let { t -> DashboardInputType.entries.firstOrNull { it.id == t } }
            // 型の名前: スキーマの定義を引き、基底の種類と候補（選択肢・参照の絞り込み）をその型から取る
            val named = if (typeText != null && baseKind == null) {
                require('#' in typeText) { "$at.type: 型の名前はモジュールを付けて書きます（例 common#タグ参照）。基底の種類なら ${DashboardInputType.entries.joinToString(" / ") { it.id }}: $typeText" }
                tree?.resolveTypeName(typeText)?.let { tree.resolve(it) ?: it } ?: error("$at.type: 型「$typeText」が見つかりません")
            } else null
            val type = baseKind ?: when (named?.type) {
                null -> DashboardInputType.STRING
                FieldType.ENUM -> DashboardInputType.ENUM
                FieldType.REF -> DashboardInputType.REF
                FieldType.DATE -> DashboardInputType.DATE
                FieldType.STRING -> DashboardInputType.STRING
                else -> error("$at.type: 型「$typeText」（${named.type.id}）は入力に使えません（使えるのは日付・選択肢・文字・参照の型）")
            }
            val written = (m["values"] as? List<*>)?.map { v ->
                when (v) {
                    is Map<*, *> -> (v["value"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$at.values の各要素は値か {value, label} で書きます")) to v["label"]?.toString()
                    else -> v.toString() to null
                }
            }.orEmpty()
            if (named != null) require(written.isEmpty()) { "$at: 型の名前を書いた入力には values を書きません（候補は型から）" }
            val values = named?.takeIf { type == DashboardInputType.ENUM }?.enumOptions()?.map { it.value to it.label } ?: written
            if (type == DashboardInputType.ENUM) require(values.isNotEmpty()) { "$at: type: enum には values（選択の候補）が必要です" }
            if (type != DashboardInputType.ENUM) require(values.isEmpty()) { "$at: values は type: enum のときだけ書きます" }
            // 参照の候補の絞り込み: 型の名前ならその型の idPattern / scope、直接書くなら参照の項目と同じキー
            val refKeys = listOf("idPattern", "idPatterns", "scope").filter { m[it] != null }
            if (type != DashboardInputType.REF || named != null) require(refKeys.isEmpty()) {
                "$at: ${refKeys.joinToString(" / ")} は type: ref を直接書いた入力のときだけ書きます（型の名前なら、その型の決まりを使います）"
            }
            val inline = if (baseKind == DashboardInputType.REF) SchemaTreeParser.parseField(
                linkedMapOf("type" to "ref", "idPattern" to m["idPattern"], "idPatterns" to m["idPatterns"], "scope" to m["scope"]).filterValues { it != null },
                null, "dashboard",
            ) else null
            val ref = named?.takeIf { type == DashboardInputType.REF } ?: inline
            require(ref == null || ref.refTarget == RefTarget.ENTITY) { "$at: 文書への参照（target: document）は入力に使えません" }
            val multiple = m["multiple"]?.let { it as? Boolean ?: error("$at.multiple は true / false で書きます") } ?: false
            require(!multiple || type == DashboardInputType.ENUM || type == DashboardInputType.REF) { "$at: multiple は選択（enum）か参照（ref）の入力のときだけ書きます" }
            DashboardInput(key, m["label"]?.toString()?.takeIf { it.isNotBlank() } ?: key, type, values, m["default"]?.toString()?.takeIf { it.isNotBlank() },
                refPatterns = ref?.idPatternLayers.orEmpty(), refScope = ref?.scope ?: RefScope(), multiple = multiple, typeName = named?.let { typeText })
        }
        require(inputs.map { it.key }.distinct().size == inputs.size) { "dashboard.inputs の key が重複しています" }
        return inputs
    }

    private fun parseDashboard(raw: Map<*, *>, source: DocumentId, schemas: List<WorkspaceSchema> = emptyList()): VirtualDashboardDef {
        fun keys(map: Map<*, *>, allowed: Set<String>, at: String) {
            map.keys.firstOrNull { it !in allowed }?.let { error("$at: 未知のキーです: $it") }
        }
        fun text(map: Map<*, *>, key: String, at: String): String =
            (map[key] as? String)?.takeIf { it.isNotBlank() } ?: error("$at.$key は空でない文字列で指定してください")
        keys(raw, setOf("id", "name", "description", "kind", "sections", "actions", "default", "placement", "inputs", "flow"), "dashboard")
        require(!raw.containsKey("default") || raw["default"] is Boolean) { "dashboard.default は真偽値で指定してください" }
        val id = text(raw, "id", "dashboard")
        val inputs = parseInputs(raw["inputs"], schemas)
        // 流れを Lifecycle から作るときは、段の区画も Lifecycle の State から作り、書いた区画の前に置く
        val flowMap = raw["flow"] as? Map<*, *>
        val fromLifecycle = flowMap?.takeIf { it.containsKey("lifecycle") }?.let { flowFromLifecycle(it, schemas, inputs) }
        val sections = (raw["sections"] as? List<*>)?.takeIf { it.isNotEmpty() || fromLifecycle != null }
            ?: error("dashboard.sections は1件以上の配列で指定してください")
        val parsed = fromLifecycle?.second.orEmpty() + sections.mapIndexed { i, item ->
            val at = "dashboard.sections[$i]"
            val map = item as? Map<*, *> ?: error("$at はobjectで指定してください")
            keys(map, setOf("id", "label", "view", "filter", "group", "opens"), at)
            val key = text(map, "id", at)
            DashboardSection(key, map["label"]?.let { text(map, "label", at) } ?: key, text(map, "view", at),
                map["filter"]?.let { ActionRequire.parse(it, "$at.filter", setOf("today") + inputs.map { i -> i.key }, hasStart = true) },
                group = map["group"]?.let { text(map, "group", at) }, opens = map["opens"]?.let { text(map, "opens", at) })
        }
        require(parsed.map { it.id }.distinct().size == parsed.size) { "dashboard.sections のidが重複しています（流れを Lifecycle から作ると、State の ID の区画ができます）" }
        val actions = when (val value = raw["actions"]) {
            null -> emptyList()
            is List<*> -> value.map { (it as? String)?.takeIf(String::isNotBlank) ?: error("dashboard.actions は操作IDの配列です") }
            else -> error("dashboard.actions は操作IDの配列です")
        }
        require(actions.distinct().size == actions.size) { "dashboard.actions の操作IDが重複しています" }
        return VirtualDashboardDef(id, raw["name"]?.let { text(raw, "name", "dashboard") } ?: id,
            raw["description"]?.let { text(raw, "description", "dashboard") }, source, parsed, actions, raw["default"] == true,
            placement = raw["placement"]?.let { DashboardPlacement.parse(it as? String, "dashboard.placement") } ?: DashboardPlacement.AUTO,
            inputs = inputs, flow = fromLifecycle?.first ?: raw["flow"]?.let { parseFlow(it) })
    }

    /**
     * Lifecycle から作る流れ（`flow: {lifecycle, view, group, direction}`。ADR-0029）: 段は Lifecycle の State（区画の id は
     * State の ID・見出しは State の表示名・filter は State の判定）、工程は操作による遷移、入口は操作による入口、履歴は
     * Lifecycle の記録。区画（段）は view のグリッドで並べ、group の見出しの群に入れる。
     * 詳細化した State（ADR-0030）は段を囲む群（枠）と区画になり、群の全部の段から出る工程は群から出る 1 本にまとめる。
     */
    private fun flowFromLifecycle(
        map: Map<*, *>, schemas: List<WorkspaceSchema>, inputs: List<DashboardInput>,
    ): Pair<DashboardFlow, List<DashboardSection>> {
        map.keys.firstOrNull { it !in setOf("lifecycle", "view", "group", "direction") }?.let {
            error("dashboard.flow: lifecycle を書いたときに使えるキーは lifecycle・view・group・direction です（段・工程・入口・履歴は Lifecycle から作ります）: $it")
        }
        fun text(key: String): String =
            (map[key] as? String)?.takeIf { it.isNotBlank() } ?: error("dashboard.flow.$key は空でない文字列で指定してください")
        val id = text("lifecycle")
        val view = text("view")
        val group = map["group"]?.let { text("group") }
        if (schemas.isEmpty()) error("dashboard.flow.lifecycle「$id」の展開にはスキーマ情報が必要です")
        val catalog = BehaviorChecks.compile(schemas)
        val lifecycle = catalog.lifecycles.firstOrNull { it.id == id } ?: error("dashboard.flow.lifecycle「$id」が見つかりません")
        fun section(stateId: String): DashboardSection {
            val state = catalog.states.firstOrNull { it.id == stateId } ?: error("dashboard.flow.lifecycle「$id」の State「$stateId」が見つかりません")
            val predicate = state.predicateRaw ?: error("dashboard.flow.lifecycle「$id」の State「$stateId」の判定の原文がありません")
            return DashboardSection(
                state.id, state.label ?: state.id, view,
                ActionRequire.parse(predicate, "dashboard.flow.lifecycle の State「$stateId」", setOf("today") + inputs.map { it.key }, hasStart = true),
                group = group,
            )
        }
        val leaves = lifecycle.states
        // 詳細化の親（ADR-0030）: 葉が全部この流れにある、いちばん外側の親が段の群（枠）になり、区画（子のどれか）も作る。
        // 入れ子の詳細化は外側の親だけを枠にする（内側の親は枠にしない）
        val parents = catalog.children.keys.filter { p -> catalog.leavesOf(p).let { it.isNotEmpty() && it.all { leaf -> leaf in leaves } } }
        val outer = parents.filter { p -> parents.none { o -> o != p && p in catalog.descendantsOf(o) } }
            .sortedBy { p -> catalog.leavesOf(p).minOf { leaves.indexOf(it) } }
        val groups = outer.map { p -> DashboardFlowGroup(p, leaves.filter { it in catalog.leavesOf(p) }) }
        // 区画の並び: 群の区画は、その最初の段の前に置く
        val groupAt = groups.associateBy { it.steps.first() }
        val sections = leaves.flatMap { leaf -> listOfNotNull(groupAt[leaf]?.let { section(it.id) }, section(leaf)) }
        // 工程: 群の全部の段から同じ操作で同じ外の段へ移る工程は、群から出る 1 本にまとめる（出口で狭めていない移り方）
        val moves = lifecycle.transitions.mapNotNull { t -> (t.by as? TransitionCause.Action)?.let { DashboardMove(t.from, it.id, t.to) } }
            .distinct().toMutableList()
        groups.forEach { g ->
            moves.filter { it.from in g.steps && it.to !in g.steps }.groupBy { it.action to it.to }
                .filterValues { list -> list.map { it.from }.toSet() == g.steps.toSet() }
                .forEach { (key, list) ->
                    val at = moves.indexOf(list.first())
                    moves.removeAll(list)
                    moves.add(at.coerceAtMost(moves.size), DashboardMove(g.id, key.first, key.second))
                }
        }
        val start = lifecycle.entry.firstNotNullOfOrNull { e -> (e.by as? TransitionCause.Action)?.let { DashboardFlowStart(it.id, e.to) } }
        val history = lifecycle.history?.let { DashboardHistory(it.path) }
        val direction = map["direction"]?.let { DashboardFlowDirection.parse(it as? String, "dashboard.flow.direction") } ?: DashboardFlowDirection.RIGHT
        return DashboardFlow(leaves, moves, start, direction, history, groups) to sections
    }


    /** 流れ（flow）: 段（区画の id）・工程（from の段の対象に action を当てて to の段へ）・入口・履歴・向き。 */
    private fun parseFlow(raw: Any): DashboardFlow {
        val map = raw as? Map<*, *> ?: error("dashboard.flow は object で書きます")
        map.keys.firstOrNull { it !in setOf("direction", "start", "steps", "moves", "history") }
            ?.let { error("dashboard.flow: 未知のキーです: $it") }
        fun text(m: Map<*, *>, key: String, at: String): String =
            (m[key] as? String)?.takeIf { it.isNotBlank() } ?: error("$at.$key は空でない文字列で指定してください")
        val steps = (map["steps"] as? List<*>)?.takeIf { it.isNotEmpty() }?.map { (it as? String)?.takeIf(String::isNotBlank)
            ?: error("dashboard.flow.steps は区画の id の配列です") } ?: error("dashboard.flow.steps は区画の id の 1 件以上の配列で指定してください")
        require(steps.distinct().size == steps.size) { "dashboard.flow.steps に同じ区画があります" }
        val moves = when (val list = map["moves"]) {
            null -> emptyList()
            is List<*> -> list.mapIndexed { i, item ->
                val at = "dashboard.flow.moves[$i]"
                val m = item as? Map<*, *> ?: error("$at は object で書きます")
                m.keys.firstOrNull { it !in setOf("from", "action", "to") }?.let { error("$at: 未知のキーです: $it") }
                DashboardMove(text(m, "from", at), text(m, "action", at), m["to"]?.let { text(m, "to", at) })
            }
            else -> error("dashboard.flow.moves は工程の配列で書きます")
        }
        require(moves.distinct().size == moves.size) { "dashboard.flow.moves に同じ工程があります" }
        val start = map["start"]?.let { item ->
            val m = item as? Map<*, *> ?: error("dashboard.flow.start は object で書きます")
            m.keys.firstOrNull { it !in setOf("action", "to") }?.let { error("dashboard.flow.start: 未知のキーです: $it") }
            DashboardFlowStart(text(m, "action", "dashboard.flow.start"), text(m, "to", "dashboard.flow.start"))
        }
        val history = map["history"]?.let { item ->
            val m = item as? Map<*, *> ?: error("dashboard.flow.history は object で書きます")
            val keys = listOf("path", "date", "action", "from", "to", "note")
            m.keys.firstOrNull { it !in keys }?.let { error("dashboard.flow.history: 未知のキーです: $it") }
            fun opt(key: String, default: String) = m[key]?.let { text(m, key, "dashboard.flow.history") } ?: default
            DashboardHistory(text(m, "path", "dashboard.flow.history"), opt("date", "date"), opt("action", "action"),
                opt("from", "from"), opt("to", "to"), opt("note", "note"))
        }
        val direction = map["direction"]?.let { DashboardFlowDirection.parse(it as? String, "dashboard.flow.direction") }
            ?: DashboardFlowDirection.RIGHT
        return DashboardFlow(steps, moves, start, direction, history)
    }

    private fun lintDashboard(view: VirtualDashboardDef, schemas: List<WorkspaceSchema>): List<String> {
        val all = schemas.flatMap { it.actions }
        val errors = view.actions.mapNotNull { id ->
            val actions = all.filter { it.id == id }
            if (actions.size == 1 && actions.single().target == null) null
            else "${fileName(view.source)}: actions「$id」は対象を持たない一意なアクションを参照してください"
        }.toMutableList()
        // 流れの工程は要素を受け手にするアクション、入口は受け手を持たないアクション
        view.flow?.let { flow ->
            flow.moves.map { it.action }.distinct().forEach { id ->
                val actions = all.filter { it.id == id }
                if (actions.size != 1 || actions.single().target?.entity == null)
                    errors += "${fileName(view.source)}: flow.moves の action「$id」は要素を受け手にする（target: {entity: …}）一意なアクションを参照してください"
            }
            flow.start?.let { start ->
                val actions = all.filter { it.id == start.action }
                if (actions.size != 1 || actions.single().target != null)
                    errors += "${fileName(view.source)}: flow.start の action「${start.action}」は対象を持たない一意なアクションを参照してください"
            }
        }
        return errors
    }

    /**
     * レンズの見え方（kind: lens）のパース: 関係ごとの矢印の向き（architecture/views.md「レンズの見え方」）。
     * 記法の適用と関係の見え方と、箱の絞り込み（filters。ADR-0027）を読む。入れる・外すは画面の操作。
     */
    private fun parseLensView(raw: Map<*, *>, source: DocumentId): VirtualLensDef {
        val keys = setOf("id", "name", "description", "kind", "relations", "appearance", "filters")
        raw.keys.firstOrNull { it !in keys }?.let { error("kind: lens では使えないキーです: $it") }
        fun text(key: String): String? = if (!raw.containsKey(key)) null else
            (raw[key] as? String)?.takeIf { it.isNotBlank() } ?: error("$key は空でない文字列で書きます")
        val id = text("id") ?: error("id が必要です")
        val list = if (!raw.containsKey("relations")) emptyList<Any?>() else raw["relations"] as? List<*> ?: error("relations はリストで書きます")
        val relations = list.mapIndexed { i, e ->
            val m = e as? Map<*, *> ?: error("relations[$i] は object で書きます")
            m.keys.firstOrNull { it != "name" && it != "arrow" }?.let { error("relations[$i] で使えないキーです: $it") }
            val name = (m["name"] as? String)?.takeIf { it.isNotBlank() } ?: error("relations[$i].name（関係名）が必要です")
            val arrow = m["arrow"]?.let { v -> LensArrow.parse(v.toString()) ?: error("relations[$i].arrow は forward / reverse で書きます: $v") }
                ?: LensArrow.FORWARD
            VirtualLensRelation(name, arrow)
        }
        relations.groupBy { it.name }.filterValues { it.size > 1 }.keys.firstOrNull()?.let { error("relations に関係「$it」が重複しています") }
        return VirtualLensDef(id, text("name") ?: id, text("description"), source, relations, DiagramDefinitions.appearance(raw["appearance"]),
            parseLensFilters(raw["filters"]))
    }

    private val LENS_FILTER_KEYS = setOf("id", "label", "mode", "level", "entityType", "where", "default", "keepIfLinked")
    private val LENS_KEEP_KEYS = setOf("via", "entityType", "where", "depth")

    /** 箱の絞り込み（ADR-0027）。条件は変換の `$when` と同じ書き方（`TransformDef.parseConditions`）。 */
    private fun parseLensFilters(raw: Any?): List<LensFilter> {
        if (raw == null) return emptyList()
        val list = raw as? List<*> ?: error("filters はリストで書きます")
        return list.mapIndexed { i, e ->
            val m = e as? Map<*, *> ?: error("filters[$i] は object で書きます")
            m.keys.firstOrNull { it !in LENS_FILTER_KEYS }?.let { error("filters[$i] で使えないキーです: $it（使えるキー: ${LENS_FILTER_KEYS.joinToString(", ")}）") }
            fun text(key: String): String? = m[key]?.let { v -> v.toString().takeIf { it.isNotBlank() } ?: error("filters[$i].$key は空でない文字列で書きます") }
            val id = text("id") ?: error("filters[$i].id が必要です")
            val mode = text("mode")?.let { v -> LensFilterMode.parse(v) ?: error("filters[$i].mode は show / hide で書きます: $v") }
                ?: error("filters[$i].mode（show＝条件に合う箱だけ見せる / hide＝条件に合う箱を隠す）が必要です")
            val level = text("level")?.also { require(it == "entity" || it == "type") { "filters[$i].level は entity / type で書きます: $it" } }
            if (m["where"] == null) error("filters[$i].where（条件）が必要です")
            val conditions = TransformDef.parseConditions(m["where"], "filters[$i].where")
            val default = m["default"]?.let { it as? Boolean ?: error("filters[$i].default は true / false で書きます") } ?: false
            LensFilter(id, text("label") ?: id, mode, conditions, level, text("entityType"), default, parseLensKeep(m["keepIfLinked"], "filters[$i].keepIfLinked"))
        }.also { filters ->
            filters.groupBy { it.id }.filterValues { it.size > 1 }.keys.firstOrNull()?.let { error("filters に絞り込み「$it」が重複しています") }
        }
    }

    /** 絞り込みの例外「つながりで残す」（via＝見る線の関係名・相手の型・相手の条件・辿る段数。どれも省ける）。 */
    private fun parseLensKeep(raw: Any?, where: String): LensFilterKeep? {
        if (raw == null) return null
        val m = raw as? Map<*, *> ?: error("$where は object で書きます（via・entityType・where）")
        m.keys.firstOrNull { it !in LENS_KEEP_KEYS }?.let { error("$where で使えないキーです: $it（使えるキー: ${LENS_KEEP_KEYS.joinToString(", ")}）") }
        val via = when (val v = m["via"]) {
            null -> emptyList()
            is String -> listOf(v)
            is List<*> -> v.map { e -> (e as? String)?.takeIf { it.isNotBlank() } ?: error("$where.via は関係名の並びで書きます") }
            else -> error("$where.via は関係名の並びで書きます")
        }
        val type = m["entityType"]?.let { v -> v.toString().takeIf { it.isNotBlank() } ?: error("$where.entityType は空でない文字列で書きます") }
        val depth = m["depth"]?.let { v -> (v as? Int ?: (v as? Long)?.toInt())?.takeIf { it >= 1 } ?: error("$where.depth は 1 以上の整数で書きます: $v") } ?: 1
        return LensFilterKeep(via.toSet(), type, TransformDef.parseConditions(m["where"], "$where.where"), depth)
    }

    /** レンズの定義のリント: 関係レジストリがあれば、関係名が宣言されているか（レジストリが無ければ判定しない）。 */
    private fun lintLens(views: List<VirtualLensDef>, schemas: List<WorkspaceSchema>): List<String> {
        val declared = schemas.filter { it.kind == dev.toros.yde.semantic.schema.SchemaKind.RELATIONS }
            .flatMap { s -> s.relations.map { it.name } }.toSet()
        if (declared.isEmpty()) return emptyList()
        return views.flatMap { view ->
            view.relations.filter { it.name !in declared }.map { "${fileName(view.source)}: 関係「${it.name}」は関係レジストリに宣言されていません" } +
                view.filters.flatMap { f -> f.keepIfLinked?.via.orEmpty().filter { it !in declared }.map {
                    "${fileName(view.source)}: 絞り込み「${f.id}」の keepIfLinked.via の関係「$it」は関係レジストリに宣言されていません"
                } }
        }
    }

    private val MATRIX_KEYS = listOf("cells", "totals", "unclassified", "cumulative")

    /**
     * クロス集計（kind: matrix）のパース。行の軸は rows（idPattern）、列の軸とセルの集計は cells。
     * 列は解決のときに索引から広げるので、ここでは columns を空にした VirtualGridDef（matrix つき）にする。
     */
    private fun parseMatrixView(raw: Map<*, *>, source: DocumentId): VirtualGridDef {
        val id = raw["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("id が必要です")
        listOf("columns", "detail", "newRow", "sections", "attachments", "match", "schemaId").firstOrNull { raw.containsKey(it) }
            ?.let { error("$it は kind: matrix のビューでは使えません（列は cells.columns で決まります）") }
        // 列ごとの行の鍵（cells.series）: 行は各列の鍵の値から決まるので、rows は書かない
        val seriesMode = (raw["cells"] as? Map<*, *>)?.containsKey("series") == true
        if (seriesMode) {
            listOf("rows", "order", "unclassified").firstOrNull { raw.containsKey(it) }
                ?.let { error("cells.series（列ごとの行の鍵）のクロス集計に $it は書けません（行は各列の鍵の値の順に並び、未分類の列はありません）") }
        }
        val rowsMap = (raw["rows"] as? Map<*, *>) ?: if (seriesMode) emptyMap<Any?, Any?>() else error("rows が必要です")
        if (rowsMap.containsKey("match")) error("kind: matrix の rows は idPattern か value で書きます（クエリ行は使えません）")
        // 行の軸: 論理 ID（idPattern）か、起点の要素ごとに計算した値（value。P46。同じ値を 1 行にまとめる）
        val rowsValue = rowsMap["value"]?.let { v ->
            rowsMap.keys.map { it.toString() }.firstOrNull { it != "value" && it != "unclassified" }
                ?.let { error("rows.value と rows.$it は一緒に書けません（行の軸は ID か値のどちらか）") }
            if (raw.containsKey("order")) error("行の軸が値（rows.value）のクロス集計に order は書けません（値の順に並びます）")
            ExpressionValue.of(v, "rows.value", "行")
        }
        if (rowsValue == null && rowsMap.containsKey("unclassified")) error("rows.unclassified は rows.value（値の軸）と一緒に書きます（値が得られない要素の行の見出し）")
        val rowsDef = if (rowsValue != null || seriesMode) null else VirtualRowsDef(
            idPattern = rowsMap["idPattern"]?.toString()?.takeIf { it.isNotBlank() } ?: error("rows.idPattern か rows.value が必要です"),
            schemaIds = stringList(rowsMap["schemaIds"]),
        )
        // 行の並び（ソートキー 1 つか、ソートキーの配列）。行は照合を書かないので、ソートキーの of は書けない
        val order = parseOrder(raw["order"], null, "order")
        val cellsMap = raw["cells"] as? Map<*, *> ?: error("cells（セルの集計）が必要です")
        val params = parseParams(raw, cellsMap, "matrix")
        val known = listOf("match", "where", "also", "of", "in", "path", "columns", "series", "aggregate", "type")
        cellsMap.keys.map { it.toString() }.firstOrNull { it !in known }
            ?.let { error("cells: 未知のキーです: $it（使えるキー: ${known.joinToString(", ")}）") }
        val of = cellsMap["of"]?.toString()?.takeIf { it.isNotBlank() } ?: error("cells.of（数える要素の束縛名）が必要です")
        if (!cellsMap.containsKey("match")) error("cells.match（行の要素からセルの要素への照合）が必要です")
        val aggregate = cellsMap["aggregate"]?.toString()?.let { t ->
            ValueExpr.AggregateFn.entries.firstOrNull { it.id == t } ?: error("cells.aggregate は count / sum / min / max のいずれかです: $t")
        } ?: ValueExpr.AggregateFn.COUNT
        // 順序の種類（type）は省くと集計が読む項目の型から決まる
        val kind = cellsMap["type"]?.toString()?.let { ValueExpr.OrderKind.parse(it, "cells") }
        if (aggregate != ValueExpr.AggregateFn.COUNT && !cellsMap.containsKey("path")) {
            error("cells.path（集計する値の相対パス）が必要です（aggregate: ${aggregate.id}）")
        }
        val key = if (seriesMode) {
            if (cellsMap.containsKey("columns")) error("cells.series（列ごとの行の鍵）と cells.columns（列の軸）は一緒に書けません")
            parseSeriesKey(cellsMap["series"] as? List<*> ?: error("cells.series は列（{label, key}）の並びで書きます"))
        } else {
            parseMatrixKey(cellsMap["columns"] as? Map<*, *> ?: error("cells.columns（列の軸: via か path か value）か、cells.series（列ごとの行の鍵の並び）が必要です"))
        }
        val all = LinkedHashMap<String, Any?>()
        listOf("match", "where", "also", "of", "in", "path").forEach { k -> cellsMap[k]?.let { all[k] = it } }
        // 定義の点検: 列の絞りを足す前の式（合計の列と同じ形）が、値の式として読めること
        val probe = LinkedHashMap<String, Any?>()
        probe[aggregate.id] = mapOf("all" to all)
        if (aggregate != ValueExpr.AggregateFn.COUNT) kind?.let { probe["type"] = it.id }
        ExpressionValue.of(probe, "cells")
        val totals = when (val t = raw["totals"]) {
            null -> true
            is Boolean -> t
            else -> error("totals は true / false で書きます: $t")
        }
        val unclassified = when (val u = raw["unclassified"]) {
            null -> "（未分類）"  // 括弧つき: 「未分類」という名前のエンティティ（費目など）の列と見分けるため
            false -> null
            is String -> u.takeIf { it.isNotBlank() } ?: error("unclassified は見出しの文字か false で書きます")
            else -> error("unclassified は見出しの文字か false で書きます: $u")
        }
        // 値の軸の行で、値が得られない要素の行の見出し（rows.unclassified）。無ければ列と同じ unclassified（false なら出さない）
        val rowsUnclassified = if (!rowsMap.containsKey("unclassified")) unclassified else when (val u = rowsMap["unclassified"]) {
            false -> null
            is String -> u.takeIf { it.isNotBlank() } ?: error("rows.unclassified は見出しの文字か false で書きます")
            else -> error("rows.unclassified は見出しの文字か false で書きます: $u")
        }
        val display = runCatching { NumberDisplay.parse(raw["display"]?.toString()) }.getOrElse { error("display: ${it.message}") }
        // 累計: 行の順に足し上げるので、行が値の順に並ぶとき（rows.value か列ごとの鍵）だけ書ける
        val cumulative = when (val c = raw["cumulative"]) {
            null -> false
            is Boolean -> c
            else -> error("cumulative は true / false で書きます: $c")
        }
        if (cumulative && rowsValue == null && !seriesMode) error("cumulative（累計）は、行が値の軸（rows.value）か列ごとの行の鍵（cells.series）のクロス集計に書けます（行が値の順に並ぶため）")
        return VirtualGridDef(
            id = id,
            name = raw["name"]?.toString() ?: id,
            description = raw["description"]?.toString(),
            rows = rowsDef,
            columns = emptyList(),
            order = order,
            source = source,
            params = params,
            matrix = VirtualMatrixDef(
                cells = VirtualMatrixCells(all = all, of = of, aggregate = aggregate, kind = kind, key = key),
                totals = totals,
                unclassified = unclassified,
                display = display,
                rowsValue = rowsValue,
                rowsUnclassified = rowsUnclassified,
                cumulative = cumulative,
            ),
        )
    }

    /**
     * 列ごとの行の鍵（cells.series）: 各列は {label, key}。key は、セルに数える要素ごとに、その列で数える行を決める値の式
     * （例 {weekStart: {path: origin_on}}）。見出しは重ならないこと。
     */
    private fun parseSeriesKey(list: List<*>): VirtualMatrixKey.Series {
        if (list.isEmpty()) error("cells.series には、列（{label, key}）を 1 つ以上書きます")
        val columns = list.mapIndexed { i, raw ->
            val m = raw as? Map<*, *> ?: error("cells.series[$i] は {label, key} で書きます")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("label", "key") }
                ?.let { error("cells.series[$i]: 未知のキーです: $it（使えるキー: label, key）") }
            val label = m["label"]?.toString()?.takeIf { it.isNotBlank() } ?: error("cells.series[$i].label（列の見出し）が必要です")
            val key = m["key"] ?: error("cells.series[$i].key（要素を数える行を決める値の式）が必要です")
            SeriesColumn(label, ExpressionValue.of(key, "cells.series[$i].key", label))
        }
        columns.groupBy { it.label }.filterValues { it.size > 1 }.keys.firstOrNull()?.let { error("cells.series の見出し「$it」が重なっています") }
        return VirtualMatrixKey.Series(columns)
    }

    /** 列の軸（cells.columns）: via（参照先を列に。idPattern・schemaIds・order）か path（値を列に。values）。 */
    private fun parseMatrixKey(m: Map<*, *>): VirtualMatrixKey {
        val via = m["via"]?.toString()?.takeIf { it.isNotBlank() }
        val pathText = m["path"]?.toString()?.takeIf { it.isNotBlank() }
        // 値の式が列（P46）: 要素ごとに計算した値で列を広げる（列はデータから決まる。他の書き方とは一緒に書けない）
        if (m.containsKey("value")) {
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("value", "label", "order") }
                ?.let { error("cells.columns の value と $it は一緒に書けません（列の軸は値の式で決まり、添えられるのは label＝見出しの式 と order＝先に並べる値 です）") }
            val label = m["label"]?.let { ExpressionValue.of(it, "cells.columns.label", "列の見出し") }
            val order = when (val o = m["order"]) {
                null -> emptyList()
                is List<*> -> o.map { it?.toString()?.takeIf { t -> t.isNotBlank() } ?: error("cells.columns.order は先に並べる値の配列で書きます") }
                else -> error("cells.columns.order は先に並べる値の配列で書きます（value の列の並び。書かない値はその後ろに値の順）")
            }
            return VirtualMatrixKey.Expr(ExpressionValue.of(m["value"], "cells.columns.value", "列"), label, order)
        }
        if (via == null && pathText == null) error("cells.columns には via（要素の参照先を列に）か path（要素の値を列に）か value（要素ごとの値の式を列に）が必要です")
        if (via != null && pathText != null) error("cells.columns の via と path は、どちらか一方を書きます")
        if (via != null) {
            if (m.containsKey("values")) error("cells.columns の values は path と一緒に書きます")
            val idPattern = m["idPattern"]?.toString()?.takeIf { it.isNotBlank() } ?: error("cells.columns.idPattern（列にする ID の形）が必要です")
            val order = m["order"]?.let { o ->
                parseOrderSource(
                    o as? Map<*, *> ?: error("cells.columns.order は {schemaId, fileGlob} で書きます（via の列の並び基準の出現。ソートキーの配列は行の order にだけ書けます）"),
                    "cells.columns.order", "via の列の並び基準の出現。値の順や of のソートキーは、行の order にだけ書けます",
                )
            }
            return VirtualMatrixKey.Ref(via = via, idPattern = idPattern, schemaIds = stringList(m["schemaIds"]), order = order)
        }
        listOf("idPattern", "schemaIds", "order").firstOrNull { m.containsKey(it) }?.let { error("cells.columns の $it は via と一緒に書きます") }
        val path = runCatching { parseYPath(pathText!!) }.getOrElse { error("cells.columns.path が読めません: $pathText") }
        val values = (m["values"] as? List<*>)?.takeIf { it.isNotEmpty() } ?: error("cells.columns.values（列にする値の並び）が必要です")
        val parsed = values.map { v ->
            when (v) {
                is Map<*, *> -> (v["value"]?.toString()?.takeIf { it.isNotBlank() } ?: error("cells.columns.values の各要素は値か {value, label} で書きます")) to v["label"]?.toString()
                else -> v.toString() to null
            }
        }
        return VirtualMatrixKey.Value(path = path, pathText = pathText!!, values = parsed)
    }

    /** 横断グリッド（kind: grid）のパース。 */
    private fun parseGridView(
        raw: Map<*, *>,
        source: DocumentId,
        schemas: List<WorkspaceSchema>,
        /** order のエラーの文面に出す場所（列を広げる each.rows から呼ぶときは columns[i].each.order）。 */
        orderWhere: String = "order",
        /** order の of のエラーの文面に出す、行の照合の場所（列を広げる each.rows から呼ぶときは columns[i].each.rows）。 */
        orderRowsWhere: String = "rows",
    ): VirtualGridDef {
        val id = raw["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("id が必要です")
        if (raw.containsKey("sections")) error("sections は kind: document のビューでのみ使えます")
        MATRIX_KEYS.firstOrNull { raw.containsKey(it) }?.let { error("$it は kind: matrix のビューでのみ使えます") }
        val rowsMap = raw["rows"] as? Map<*, *> ?: error("rows が必要です")
        // 行の定義: 従来（idPattern×schemaIds）とクエリ行（match。R22-02 / architecture/graph-query.md「クエリコア」）の排他
        var rowsDef: VirtualRowsDef? = null
        // 受け取る値（params）: rows の中の $名前 は宣言した名前だけ（列の値の式の $名前 は each の列の束縛で別物）
        val params = parseParams(raw, rowsMap, "grid")
        var rowsQuery: QuerySpec? = null
        var rowKey: String? = null
        if (rowsMap.containsKey("match")) {
            listOf("idPattern", "schemaIds").firstOrNull { rowsMap.containsKey(it) }
                ?.let { error("rows: match と $it は併用できません（従来の行定義とクエリ行は排他）") }
            // 上限は limit を書いたときだけ（書かなければ上限なし＝値の式の all と同じ。黙って切れないように）
            val spec = QuerySpec.parse(rowsMap, "rows", ignoreKeys = setOf("rowKey"))
                .let { if (rowsMap.containsKey("limit")) it else it.copy(limit = Int.MAX_VALUE) }
            require(spec.binds.isNotEmpty()) { "rows.match には bind（束縛名）が1つ以上必要です" }
            val keyName = rowsMap["rowKey"]?.toString()?.takeIf { it.isNotBlank() } ?: spec.binds.first()
            require(keyName in spec.binds) { "rows.rowKey の束縛「$keyName」が match に見つかりません" }
            require(spec.bindStep(keyName)?.kind == QueryNodeKind.ENTITY) {
                "rows.rowKey の束縛「$keyName」は kind: entity である必要があります（行キーは論理ID）"
            }
            rowsQuery = spec
            rowKey = keyName
        } else {
            val idPattern = rowsMap["idPattern"]?.toString()?.takeIf { it.isNotBlank() }
                ?: error("rows.idPattern か rows.match が必要です")
            rowsDef = VirtualRowsDef(idPattern = idPattern, schemaIds = stringList(rowsMap["schemaIds"]))
        }
        val binds = rowsQuery?.binds
        // 値の式を受け取る項目（builtin-view の expression: true の印。P31）: どの項目かは印だけが知り、読み取りは共通。
        // each の列の値の式は、列の要素を指す $名前 が決まった ID の文字として読めるので、そのまま点検できる（列を広げるときに本当の ID になる）
        val expressions = ExpressionFields.read(YamlIO.fromAny(raw), BuiltinSchemaResources.viewSchemaTree)
        val columnsRaw = raw["columns"] as? List<*> ?: error("columns が必要です")
        require(columnsRaw.isNotEmpty()) { "columns には1列以上が必要です" }
        val columns = columnsRaw.flatMapIndexed { i: Int, entry: Any? ->
            val m = entry as? Map<*, *> ?: error("columns[$i] はobjectである必要があります")
            // of（R22-02）: クエリ行の値元の束縛。従来の行定義では使えない
            val of = m["of"]?.toString()?.takeIf { it.isNotBlank() }
            if (of != null) {
                if (binds == null) error("columns[$i]: of は rows: match のビューでのみ使えます")
                require(of in binds) { "columns[$i]: of の束縛「$of」が rows.match に見つかりません" }
            }
            if (m.containsKey("each")) {
                // 要素ごとに列を広げる: 読み取り専用の派生列。見出し・列は要素から決まるので、他の列の種類・編集とは排他
                val e = m["each"] as? Map<*, *> ?: error("columns[$i].each は object（idPattern・bind など）で書きます")
                listOf("label", "path", "backlinks", "definition", "of").firstOrNull { m.containsKey(it) }
                    ?.let { error("columns[$i]: each と $it は併用できません（見出しは要素のタイトルになります）") }
                if (m["editable"] == true) error("columns[$i]: each の列は editable にできません（読み取り専用の派生列）")
                if (!m.containsKey("value")) error("columns[$i]: each には value（列ごとの値の式。列の要素は \$名前 で指す）が必要です")
                val selection = e["rows"]?.let { rows ->
                    require(e["idPattern"] == null && e["schemaIds"] == null) { "columns[$i].each.rows と idPattern / schemaIds は併用できません" }
                    parseGridView(mapOf("id" to "$id-columns-$i", "rows" to rows, "order" to e["order"], "params" to raw["params"],
                        "columns" to listOf(mapOf("label" to "ID", "path" to "id"))), source, schemas,
                        orderWhere = "columns[$i].each.order", orderRowsWhere = "columns[$i].each.rows")
                }
                val idPattern = e["idPattern"]?.toString()?.takeIf { it.isNotBlank() } ?: if (selection != null) "*" else error("columns[$i].each.idPattern か rows（列にする要素）が必要です")
                val bind = e["bind"]?.toString()?.takeIf { it.isNotBlank() } ?: error("columns[$i].each.bind（式の中で列の要素を指す名前）が必要です")
                // each.rows があれば、列の並びは行と同じ読み取り（上の parseGridView の order）。無ければ並び基準の出現だけ
                val order = if (selection != null) null else e["order"]?.let { o ->
                    parseOrderSource(
                        o as? Map<*, *> ?: error("columns[$i].each.order は {schemaId, fileGlob} で書きます（列の並び基準の出現。ソートキーの配列は each.rows と一緒に書きます）"),
                        "columns[$i].each.order", "列の並び基準の出現。path・of などのソートキーは、列にする要素を each.rows で書いて、一緒に書きます",
                    )
                }
                val value = expressions[listOf("columns", i, "value")] ?: error("columns[$i].value を読めません")
                return@flatMapIndexed listOf(
                    VirtualViewColumn(
                        label = "$idPattern（要素ごと）", from = parseSource(m), path = emptyList(), value = value,
                        display = parseDisplay(m, i), format = parseFormat(m, i),
                        each = VirtualEachDef(idPattern = idPattern, schemaIds = stringList(e["schemaIds"]), order = order, bind = bind, rawValue = m["value"], selection = selection),
                    )
                )
            }
            if (m.containsKey("value")) {
                // 値の式の列: 読み取り専用の派生列のため、他の列の種類・編集とは排他。出現の選択（schemaId / fileGlob）は普通の列と同じ
                listOf("path", "backlinks", "definition", "computed").firstOrNull { m.containsKey(it) }
                    ?.let { error("columns[$i]: value と $it は併用できません") }
                if (m["editable"] == true) error("columns[$i]: value 列は editable にできません（読み取り専用の派生列）")
                val label = m["label"]?.toString()?.takeIf { it.isNotBlank() } ?: error("columns[$i].label が必要です")
                val value = expressions[listOf("columns", i, "value")] ?: error("columns[$i].value を読めません")
                return@flatMapIndexed listOf(
                    VirtualViewColumn(
                        label = label, from = parseSource(m), path = emptyList(), value = value, of = of,
                        display = parseDisplay(m, i), format = parseFormat(m, i),
                    )
                )
            }
            if (m.containsKey("definition")) {
                if (of != null) error("columns[$i]: definition と of は併用できません")
                // definition 参照列（R14-02）: named definition のセル型フィールドを列集合に展開する
                return@flatMapIndexed expandDefinitionColumns(m, i, schemas)
            }
            val label = m["label"]?.toString()?.takeIf { it.isNotBlank() } ?: error("columns[$i].label が必要です")
            if (m.containsKey("computed")) {
                // 廃止した書き方（テンプレートの導出）: 同じ意味の value の書き方を文面で案内する（黙って別の意味にしない）
                error("columns[$i]: computed は廃止されました。同じ意味の value で書いてください:\n${computedToValueHint(m)}")
            }
            if (m.containsKey("backlinks")) {
                // バックリンク列: 被参照の派生表示のため、出現の選択（path / schemaId / fileGlob）や編集とは排他
                val b = m["backlinks"] as? Map<*, *> ?: error("columns[$i].backlinks はobjectである必要があります")
                if (m["path"] != null) error("columns[$i]: path と backlinks は併用できません")
                if (m["editable"] == true) error("columns[$i]: backlinks 列は editable にできません")
                if (m["schemaId"] != null || m["fileGlob"] != null) {
                    error("columns[$i]: backlinks 列に schemaId / fileGlob は指定できません（絞り込みは backlinks 配下に書きます）")
                }
                listOf(
                    VirtualViewColumn(
                        label = label,
                        path = emptyList(),
                        backlinks = VirtualBacklinksDef(
                            relation = b["relation"]?.toString(),
                            schemaIds = stringList(b["schemaIds"]),
                        ),
                        of = of,
                    )
                )
            } else listOf(
                VirtualViewColumn(
                    label = label,
                    from = parseSource(m),
                    path = parseYPath(m["path"]?.toString() ?: error("columns[$i].path が必要です")),
                    editable = m["editable"] as? Boolean ?: false,
                    of = of,
                    display = parseDisplay(m, i),
                    format = parseFormat(m, i),
                )
            )
        }
        val detail = (raw["detail"] as? Map<*, *>)?.let { m ->
            // 作り先は、ファイル名として使う式（いまの要素＝行の要素）
            val pattern = expressions[listOf("detail", "filePattern")]?.let { FileNameRules.requireWellFormed(it) }
            VirtualDetailDef(source = parseSource(m), filePattern = pattern)
        }
        val newRow = (raw["newRow"] as? Map<*, *>)?.let { m ->
            val fileMode = m["filePattern"]?.takeIf { it !is String || it.isNotBlank() } != null
            if (fileMode) {
                // ファイルモード: 配列モードのキーとは排他（どちらの意図か曖昧な定義を弾く）
                listOf("file", "path").firstOrNull { m.containsKey(it) }
                    ?.let { error("newRow: filePattern と $it は併用できません（配列モードとファイルモードは排他）") }
                // 行がまだ無いので、埋められる穴は {id} だけ（判断点 E-07）
                val pattern = expressions[listOf("newRow", "filePattern")]?.let { FileNameRules.requireWellFormed(it, idOnly = true) }
                    ?: error("newRow.filePattern を読めません")
                VirtualNewRowDef(filePattern = pattern)
            } else VirtualNewRowDef(
                file = m["file"]?.toString()?.takeIf { it.isNotBlank() } ?: error("newRow.file か newRow.filePattern が必要です"),
                path = parseYPath(m["path"]?.toString() ?: error("newRow.path が必要です")),
            )
        }
        return VirtualGridDef(
            id = id,
            name = raw["name"]?.toString() ?: id,
            description = raw["description"]?.toString(),
            rows = rowsDef,
            rowsQuery = rowsQuery,
            rowKey = rowKey,
            columns = columns,
            order = parseOrder(raw["order"], rowsQuery, orderWhere, orderRowsWhere),
            detail = detail,
            newRow = newRow,
            source = source,
            params = params,
            rowsRaw = if (rowsQuery != null && params.isNotEmpty()) rowsMap.entries.associate { it.key.toString() to it.value } else null,
            corrections = (raw["corrections"] as? Map<*, *>)?.let { m ->
                // 補正を重ねる: 補正の文書のスキーマ（必須）・当たり先の参照の項目・置き換える値の object の項目
                m.keys.map { it.toString() }.firstOrNull { it !in setOf("schemaIds", "target", "set") }
                    ?.let { error("corrections: 未知のキーです: $it（使えるキー: schemaIds, target, set）") }
                VirtualCorrectionsDef(
                    schemaIds = stringList(m["schemaIds"]).ifEmpty { error("corrections.schemaIds（補正の文書のスキーマ）が必要です") },
                    target = m["target"]?.toString()?.takeIf { it.isNotBlank() } ?: "target",
                    set = m["set"]?.toString()?.takeIf { it.isNotBlank() } ?: "set",
                )
            } ?: (raw["corrections"]?.let { error("corrections は object（schemaIds・target・set）で書きます") }),
        )
    }

    /**
     * definition 参照列（R14-02）の展開。named definition（object）のセル型フィールド
     * （`Display.tableColumns` と同じ規則。ID型は行キーと重複するため除く）を列に展開し、
     * ラベル・パスをスキーマから導出する（列定義の重複記載をなくす）。
     */
    private fun expandDefinitionColumns(m: Map<*, *>, index: Int, schemas: List<WorkspaceSchema>): List<VirtualViewColumn> {
        listOf("label", "path", "backlinks").firstOrNull { m.containsKey(it) }
            ?.let { error("columns[$index]: definition と $it は併用できません（ラベル・パスは定義から導出されます）") }
        val from = parseSource(m)
        val ref = m["definition"]?.toString()?.takeIf { it.isNotBlank() } ?: error("columns[$index].definition が空です")
        val (schema, target) = resolveDefinition(ref, from.schemaId, schemas)
            ?: error("columns[$index]: definition「$ref」が見つかりません")
        val resolved = schema.tree.resolve(target) ?: target
        require(resolved.type == FieldType.OBJECT) { "columns[$index]: definition「$ref」は object である必要があります" }
        val editable = m["editable"] as? Boolean ?: false
        val columns = resolved.fields.mapNotNull { field ->
            val key = field.key ?: return@mapNotNull null
            val eff = schema.tree.resolve(field) ?: field
            if (eff.type !in DisplayCore.CELL_TYPES || eff.type == FieldType.ID) return@mapNotNull null
            VirtualViewColumn(label = eff.label ?: key, from = from, path = listOf(key), editable = editable)
        }
        require(columns.isNotEmpty()) { "columns[$index]: definition「$ref」に列にできるセル型フィールドがありません" }
        return columns
    }

    /**
     * definition 参照（`module#name`。非修飾は fallbackModule の definitions から引く）を解決する。
     * schemas 未指定（定義ゲート以外からの素のパース）では解決できないため null。
     */
    private fun resolveDefinition(
        ref: String,
        fallbackModule: String?,
        schemas: List<WorkspaceSchema>,
    ): Pair<WorkspaceSchema, FieldDef>? {
        if (schemas.isEmpty()) error("definition「$ref」の解決にはスキーマ情報が必要です")
        val hash = ref.indexOf('#')
        val moduleId = if (hash >= 0) ref.substring(0, hash)
        else fallbackModule ?: error("definition「$ref」には module#name 形式か、schemaId の指定が必要です")
        val name = if (hash >= 0) ref.substring(hash + 1) else ref
        val schema = schemas.firstOrNull { it.id == moduleId } ?: return null
        val target = schema.tree.definitions[name] ?: return null
        return schema to target
    }

    /** 文書ビュー（kind: document。R14-01）のパース。 */
    private fun parseDocView(raw: Map<*, *>, source: DocumentId, schemas: List<WorkspaceSchema>, kinds: List<ViewKind>): VirtualDocViewDef {
        val id = raw["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("id が必要です")
        listOf("rows", "columns", "order", "detail", "newRow").firstOrNull { raw.containsKey(it) }
            ?.let { error("$it は kind: grid のビューでのみ使えます") }
        MATRIX_KEYS.firstOrNull { raw.containsKey(it) }?.let { error("$it は kind: matrix のビューでのみ使えます") }
        val match = raw["match"]?.toString()?.takeIf { it.isNotBlank() }
        val schemaId = raw["schemaId"]?.toString()?.takeIf { it.isNotBlank() }
        // 要素に当てるビュー（個票に出す）: この形の ID を持つ要素を根にして区画を読む。match / schemaId は要素が書かれた文書の絞り込み
        val idPattern = raw["idPattern"]?.toString()?.takeIf { it.isNotBlank() }
        if (match == null && schemaId == null && idPattern == null) {
            error("文書ビューには match（適用先glob）か schemaId か idPattern（当てる要素の ID の形）が必要です")
        }
        // 既定の個票か（default。要素に当てるビューだけ）: false なら、ダッシュボードの区画の opens で名指ししたときだけ開く
        val default = raw["default"]?.let { it as? Boolean ?: error("default は true / false で書きます") } ?: true
        if (raw.containsKey("default") && idPattern == null) error("default は idPattern を書いた文書ビュー（要素の個票）にだけ書けます")
        if (idPattern != null && raw.containsKey("attachments")) error("idPattern を書いた文書ビューに attachments は書けません（要素の個票に当てるビューは区画だけ）")
        match?.let { runCatching { globToRegex(it) }.getOrElse { e -> error("match が不正です: ${e.message}") } }
        val sectionsRaw = raw["sections"] as? List<*> ?: error("sections が必要です")
        require(sectionsRaw.isNotEmpty()) { "sections には1つ以上のセクションが必要です" }
        // 区画を出す条件（`when`）: 根の要素（each の中ならその要素）に対する条件。区画の種類によらず書ける
        fun parseSection(entry: Any?, w: String, element: Boolean): VirtualDocSection {
            val shownWhen = (entry as? Map<*, *>)?.get("when")?.let { raw ->
                runCatching { TransformDef.parseConditions(raw, "$w.when") }.getOrElse { error(it.message ?: "$w.when が読めません") }
            }.orEmpty()
            val section = run body@{
        val m = entry as? Map<*, *> ?: error("$w はobjectである必要があります")
        val label = m["label"]?.toString()?.takeIf { it.isNotBlank() }
        val fieldsRaw = m["fields"]
        val backlinksRaw = m["backlinks"]
        val gridRaw = m["grid"]
        val eachRaw = m["each"]
        // 拡張の種類の埋め込み（`flow: {view}`・`chart: {view}` など。キーは種類の sectionKey）
        val embeds = kinds.mapNotNull { k -> k.sectionKey?.let { key -> m[key]?.let { key to it } } }
        if (listOf(fieldsRaw, backlinksRaw, gridRaw, eachRaw).count { it != null } + embeds.size != 1) {
            error("$w: ${(listOf("fields", "backlinks", "grid", "each") + kinds.mapNotNull { it.sectionKey }).joinToString(" / ")} のいずれか一方が必要です")
        }
        if (eachRaw == null && m.containsKey("sections")) error("$w.sections は each（区画の繰り返し）と一緒に書きます")
        // 区画の繰り返し: `each: {path, where}` に合う要素ごとに、その要素を根にして sections を重ねる
        if (eachRaw != null) {
            val em = eachRaw as? Map<*, *> ?: error("$w.each は {path: 要素のパス, where: [条件]} で書きます")
            em.keys.map { it.toString() }.firstOrNull { it !in setOf("path", "where") }
                ?.let { error("$w.each: 未知のキーです: $it（使えるキー: path / where）") }
            val pathText = em["path"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$w.each.path が必要です（例 items[*]）")
            val pattern = runCatching { PathPattern.parse(pathText) }.getOrElse { error("$w.each.path が読めません: $pathText") }
            val conditions = runCatching { TransformDef.parseConditions(em["where"], "$w.each.where") }
                .getOrElse { error(it.message ?: "$w.each.where が読めません") }
            val innerRaw = (m["sections"] as? List<*>)?.takeIf { it.isNotEmpty() }
                ?: error("$w.sections が必要です（each の要素ごとに重ねる区画を 1 つ以上）")
            val inner = innerRaw.mapIndexed { k, e -> parseSection(e, "$w.sections[$k]", element = true) }
            return@body VirtualDocSection(label = label, each = VirtualDocEach(pathText, pattern, conditions, inner))
        }
        // 表の埋め込み（複合文書ビュー 段階 1）: `grid: {view, params: {名前: {path}}, columns: [見出し…]}`。受け取る値は開いた文書の値
        if (gridRaw != null) {
            val gm = gridRaw as? Map<*, *> ?: error("$w.grid はobjectである必要があります")
            gm.keys.map { it.toString() }.firstOrNull { it !in setOf("view", "params", "columns") }
                ?.let { error("$w.grid: 未知のキーです: $it（使えるキー: view / params / columns）") }
            val target = (gm["view"] as? String)?.takeIf { it.isNotBlank() } ?: error("$w.grid.view が必要です")
            val params = when (val p = gm["params"]) {
                null -> emptyMap()
                is Map<*, *> -> p.entries.associate { (k, v) ->
                    val name = k.toString()
                    val pm = v as? Map<*, *> ?: error("$w.grid.params.$name は {path: 文書の中のパス} で書きます")
                    pm.keys.map { it.toString() }.firstOrNull { it != "path" }
                        ?.let { error("$w.grid.params.$name: 未知のキーです: $it（使えるキー: path）") }
                    val pathText = pm["path"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$w.grid.params.$name.path が必要です")
                    name to runCatching { parseYPath(pathText) }.getOrElse { error("$w.grid.params.$name.path が読めません: $pathText") }
                }
                else -> error("$w.grid.params は {名前: {path: 文書の中のパス}} で書きます")
            }
            // 見せる列（見出しの並び。空なら表の全部の列）
            val columns = when (val c = gm["columns"]) {
                null -> emptyList()
                is List<*> -> c.map { it?.toString()?.takeIf { l -> l.isNotBlank() } ?: error("$w.grid.columns は列の見出しの並びで書きます") }
                else -> error("$w.grid.columns は列の見出しの並びで書きます（例 [物理名, 論理名]）")
            }
            columns.groupingBy { it }.eachCount().filterValues { it > 1 }.keys.firstOrNull()
                ?.let { error("$w.grid.columns: 見出し「$it」が重複しています") }
            return@body VirtualDocSection(label = label, grid = VirtualDocGrid(target, params, columns))
        }
        embeds.singleOrNull()?.let { (key, value) ->
            if (element) error("$w.$key: 要素を根にした区画（idPattern を書いた文書ビュー・each の中）には書けません（書けるのは fields / backlinks / grid / each）")
            val em = value as? Map<*, *> ?: error("$w.$key はobjectである必要があります")
            val kind = kinds.first { it.sectionKey == key }
            // view を書かない形は、その場の定義（開いた文書から解決する。種類が読めなければ view だけを書ける）
            if (!em.containsKey("view")) {
                val where = "$w.$key"
                val inline = kind.parseSection(em, source, where) ?: error("${where}にはviewが必要です")
                return@body VirtualDocSection(label = label, embed = VirtualDocEmbed(kind.id, where, kind.label, inline))
            }
            require(em.keys.all { it == "view" }) { "$w.${key}にはviewだけを指定できます（その場の定義なら view を書きません）" }
            val target = (em["view"] as? String)?.takeIf { it.isNotBlank() } ?: error("$w.$key.viewが必要です")
            return@body VirtualDocSection(label = label, embed = VirtualDocEmbed(kind.id, target, kind.label))
        }
        return@body if (fieldsRaw != null) {
            val fm = fieldsRaw as? Map<*, *> ?: error("$w.fields はobjectである必要があります（空なら {}）")
            // definition（R14-02）: このセクションが参照する named definition の宣言。修飾名へ正規化して保持し、
            // 存在（パース・ゲート）と実使用（リント）を検査する
            val definition = fm["definition"]?.toString()?.takeIf { it.isNotBlank() }?.let { ref ->
                val qualified = if (ref.contains('#')) ref
                else "${schemaId ?: error("$w.fields.definition: 非修飾名「$ref」を使うにはビューの schemaId が必要です")}#$ref"
                if (schemas.isNotEmpty() && resolveDefinition(qualified, null, schemas) == null) {
                    error("$w.fields.definition「$qualified」が見つかりません")
                }
                qualified
            }
            // 表示キーの選別（R14-03）: include はこの順で表示、exclude は除外（両立不可）
            val include = stringList(fm["include"])
            val exclude = stringList(fm["exclude"])
            if (include.isNotEmpty() && exclude.isNotEmpty()) {
                error("$w.fields: include と exclude は併用できません")
            }
            // 同じ ID の別の出現（側面）のフォーム（複合文書ビュー 段階 1）: `in: {schemaId / fileGlob}`。段階 1 はルートの ID の出現のルート要素
            val fieldsIn = fm["in"]?.let { raw ->
                val im = raw as? Map<*, *> ?: error("$w.fields.in は {schemaId, fileGlob} で書きます")
                im.keys.map { it.toString() }.firstOrNull { it !in setOf("schemaId", "fileGlob") }
                    ?.let { error("$w.fields.in: 未知のキーです: $it（使えるキー: schemaId / fileGlob）") }
                val selector = DerivationSelector(
                    schemaId = im["schemaId"]?.toString()?.takeIf { it.isNotBlank() },
                    fileGlob = im["fileGlob"]?.toString()?.takeIf { it.isNotBlank() },
                )
                if (selector.isEmpty) error("$w.fields.in には schemaId か fileGlob が必要です")
                selector.fileGlob?.let { g -> runCatching { globToRegex(g) }.getOrElse { e -> error("$w.fields.in.fileGlob が不正です: ${e.message}") } }
                if (fm["path"]?.toString()?.isNotBlank() == true) {
                    error("$w.fields: in と path は一緒に書けません（in の区画は、同じ ID の別の出現のルート要素を出します）")
                }
                if (definition != null) error("$w.fields: in と definition は一緒に書けません")
                selector
            }
            VirtualDocSection(
                label = label,
                fieldsPath = parseYPath(fm["path"]?.toString() ?: ""),
                fieldsDefinition = definition,
                fieldsInclude = include,
                fieldsExclude = exclude,
                fieldsIn = fieldsIn,
            )
        } else {
            val bm = backlinksRaw as? Map<*, *> ?: error("$w.backlinks はobjectである必要があります")
            VirtualDocSection(label = label, backlinks = parseDocBacklinks(bm, "$w.backlinks"))
        }
    
            }
            return if (shownWhen.isEmpty()) section else section.copy(shownWhen = shownWhen)
        }
        val sections = sectionsRaw.mapIndexed { i, entry -> parseSection(entry, "sections[$i]", element = idPattern != null) }
        val attachments = (raw["attachments"] as? List<*>)?.mapIndexed { i, entry ->
            val m = entry as? Map<*, *> ?: error("attachments[$i] はobjectである必要があります")
            val atText = m["at"]?.toString()?.takeIf { it.isNotBlank() } ?: error("attachments[$i].at が必要です")
            val bm = m["backlinks"] as? Map<*, *> ?: error("attachments[$i].backlinks が必要です")
            VirtualDocAttachment(
                label = m["label"]?.toString()?.takeIf { it.isNotBlank() },
                atText = atText,
                at = runCatching { parseAttachPattern(atText) }
                    .getOrElse { error("attachments[$i].at が不正です: ${it.message}") },
                backlinks = parseDocBacklinks(bm, "attachments[$i].backlinks"),
            )
        } ?: emptyList()
        return VirtualDocViewDef(
            id = id,
            name = raw["name"]?.toString() ?: id,
            description = raw["description"]?.toString(),
            match = match,
            schemaId = schemaId,
            sections = sections,
            attachments = attachments,
            source = source,
            idPattern = idPattern,
            default = default,
        )
    }

    /** 被参照表の定義（セクション・アタッチ共用）のパース。 */
    private fun parseDocBacklinks(bm: Map<*, *>, where: String): VirtualDocBacklinksDef {
        val columns = (bm["columns"] as? List<*>)?.mapIndexed { ci, c ->
            val cm = c as? Map<*, *> ?: error("$where.columns[$ci] はobjectである必要があります")
            VirtualDocBacklinkColumn(
                label = cm["label"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.columns[$ci].label が必要です"),
                path = parseYPath(cm["path"]?.toString() ?: error("$where.columns[$ci].path が必要です")),
            )
        } ?: emptyList()
        return VirtualDocBacklinksDef(
            idPattern = bm["idPattern"]?.toString()?.takeIf { it.isNotBlank() },
            filter = VirtualBacklinksDef(
                relation = bm["relation"]?.toString(),
                schemaIds = stringList(bm["schemaIds"]),
            ),
            columns = columns,
        )
    }

    /** アタッチ先のパスパターン。YPath 構文＋ `[*]`（任意のインデックス。schema.PathPattern）。 */
    private fun parseAttachPattern(text: String): List<Any> = PathPattern.parse(text)

    /**
     * 廃止した `computed`（lookup / source / path / values / map / default）から、同じ意味の `value` の列の書き方を作る
     * （定義エラーの文面に添える案内）。参照を辿る lookup は読み出しと入れ物の `via`、source と values は `in`、
     * 穴の解決順（source → values → 行の要素）は scopes の並びと末尾に暗黙に続く「いまの要素」で同じになる。
     * 行の出現（旧 lookup の起点。無ければ source）は列の schemaId / fileGlob にする。
     */
    private fun computedToValueHint(m: Map<*, *>): String {
        val comp = m["computed"] as? Map<*, *> ?: return ""
        val lookup = comp["lookup"] as? Map<*, *>
        val via = lookup?.get("via")?.toString()?.takeIf { it.isNotBlank() }
        val source = comp["source"] as? Map<*, *>
        fun scope(selector: Map<*, *>?): Map<String, Any?> = linkedMapOf<String, Any?>().apply {
            via?.let { put("via", it) }
            selector?.let { put("in", it) }
        }
        val template = scope(source) + mapOf("path" to comp["path"])
        val scopes = listOf(scope(source)) + (comp["values"] as? List<*>).orEmpty().map { scope(it as? Map<*, *>) }
        var expr: Any = linkedMapOf("format" to template, "scopes" to scopes)
        (comp["map"] as? Map<*, *>)?.let { expr = linkedMapOf("map" to expr, "using" to it) }
        comp["default"]?.let { expr = linkedMapOf("first" to listOf(expr, it)) }
        val column = linkedMapOf<String, Any?>("label" to m["label"])
        val from = lookup ?: source
        from?.get("schemaId")?.let { column["schemaId"] = it }
        from?.get("fileGlob")?.let { column["fileGlob"] = it }
        m["of"]?.let { column["of"] = it }
        column["value"] = expr
        return YamlIO.dumpPlain(YamlIO.fromAny(listOf(column))).trim()
    }

    private val ORDER_KEYS = listOf("of", "schemaId", "fileGlob", "path", "type", "direction")

    /**
     * 行の並び（order）: ソートキーのマップ 1 つか、ソートキーの配列（上から順に比べる）。マップ 1 つは、ソートキー 1 つの配列と同じ。
     * query は行の照合（rows.match。null＝照合を書かない行で、ソートキーの of は書けない）。where はエラーの文面に出す場所、
     * rowsWhere は of のエラーの文面に出す、行の照合の場所（行は rows、列を広げる each は columns[i].each.rows）。
     */
    private fun parseOrder(raw: Any?, query: QuerySpec?, where: String, rowsWhere: String = "rows"): List<VirtualOrderKey> = when (raw) {
        null -> emptyList()
        is Map<*, *> -> listOf(parseOrderKey(raw, query, where, rowsWhere))
        is List<*> -> {
            if (raw.isEmpty()) error("$where の配列には、ソートキー（{${ORDER_KEYS.joinToString(", ")}}）を 1 つ以上書きます")
            raw.mapIndexed { i, entry ->
                parseOrderKey(entry as? Map<*, *> ?: error("$where[$i] はソートキー（{${ORDER_KEYS.joinToString(", ")}}）で書きます"), query, "$where[$i]", rowsWhere)
            }
        }
        else -> error("$where はソートキー（{${ORDER_KEYS.joinToString(", ")}}）か、ソートキーの配列で書きます")
    }

    /**
     * ソートキー 1 つ。path があれば値のソートキー（type・direction を添えられる）、無ければ文書の中の順のソートキー（schemaId / fileGlob が要る）。
     * of は、ソートキーが読む要素を決める行の照合の束縛名（要素のノードだけ。省くと行キーの要素）。
     */
    private fun parseOrderKey(m: Map<*, *>, query: QuerySpec?, where: String, rowsWhere: String): VirtualOrderKey {
        m.keys.map { it.toString() }.firstOrNull { it !in ORDER_KEYS }
            ?.let { error("$where: 未知のキーです: $it（使えるキー: ${ORDER_KEYS.joinToString(", ")}）") }
        val of = m["of"]?.let { v -> v.toString().takeIf { it.isNotBlank() } ?: error("$where.of は行の照合（$rowsWhere.match）の束縛名で書きます") }
        if (of != null) {
            if (query == null) error(if (rowsWhere == "rows") "$where.of は rows: match のビューでのみ使えます" else "$where.of は、列にする要素を照合（$rowsWhere.match）で書いたときだけ使えます")
            if (of in query.edgeBinds && of !in query.binds) error("$where.of の束縛「$of」は線（edge）の束縛です（ソートキーに書けるのは、要素のノードの束縛）")
            require(of in query.binds) { "$where.of の束縛「$of」が $rowsWhere.match に見つかりません" }
            require(query.bindStep(of)?.kind == QueryNodeKind.ENTITY) { "$where.of の束縛「$of」は kind: entity である必要があります（文書のノードの値では並べられません）" }
        }
        val source = parseSource(m).takeIf { !it.isEmpty }
        val value = parseOrderValue(m, where)
        if (value == null && source == null) {
            error("$where には path（値の順）か、schemaId・fileGlob（その出現の文書の中の順）が必要です")
        }
        return VirtualOrderKey(of = of, source = source, value = value)
    }

    /**
     * 列の並び基準の出現（rows を書かない each.order と、クロス集計の列の軸 cells.columns.order）: {schemaId, fileGlob} だけ。
     * ほかのキー（行の order のソートキーに書く path・of・type・direction を含む）と、schemaId も fileGlob も無いマップは、
     * 定義のエラーにする（黙って無視すると、列が ID 順のままになる）。hint は、書ける先の案内。
     */
    private fun parseOrderSource(m: Map<*, *>, where: String, hint: String): VirtualViewSource {
        m.keys.map { it.toString() }.firstOrNull { it != "schemaId" && it != "fileGlob" }
            ?.let { error("$where に $it は書けません（書けるのは schemaId・fileGlob＝$hint）") }
        return parseSource(m).takeIf { !it.isEmpty }
            ?: error("$where には schemaId か fileGlob が必要です（$hint）")
    }

    /** ソートキーの値（path・type・direction）。path が無ければ文書の中の順のソートキーで、type / direction は書けない。 */
    private fun parseOrderValue(m: Map<*, *>, where: String): dev.toros.yde.semantic.VirtualOrderValue? {
        val pathText = m["path"]?.toString()?.takeIf { it.isNotBlank() }
        if (pathText == null) {
            listOf("type", "direction").firstOrNull { m.containsKey(it) }?.let { error("$where.$it は $where.path（並びの値）と一緒に書きます") }
            return null
        }
        val path = runCatching { parseYPath(pathText) }.getOrElse { error("$where.path が読めません: $pathText") }
        val kind = m["type"]?.toString()?.let { dev.toros.yde.semantic.schema.ValueExpr.OrderKind.parse(it, where) }
        val descending = when (val d = m["direction"]?.toString()) {
            null, "asc" -> false
            "desc" -> true
            else -> error("$where.direction は asc / desc のどちらかです: $d")
        }
        return dev.toros.yde.semantic.VirtualOrderValue(path, kind, descending)
    }

    /** 列の数の表示の形（display: grouped＝桁区切り）。 */
    private fun parseDisplay(m: Map<*, *>, i: Int): NumberDisplay? =
        runCatching { NumberDisplay.parse(m["display"]?.toString()) }.getOrElse { error("columns[$i]: ${it.message}") }

    /** 列の表示の形（format: DecimalFormat / DateTimeFormatter のパターン。画面の見せ方だけ）。 */
    private fun parseFormat(m: Map<*, *>, i: Int): String? =
        m["format"]?.toString()?.takeIf { it.isNotBlank() }?.also { format ->
            if (ValueFormat.validate(FieldType.INT, format) != null && ValueFormat.validate(FieldType.DATE, format) != null) {
                error("columns[$i]: format が数（DecimalFormat）の形としても日付（DateTimeFormatter）の形としても読めません: $format")
            }
        }

    /** 出現の選択条件（schemaId / fileGlob）を、定義の当該オブジェクト直下のキーから読む。 */
    private fun parseSource(m: Map<*, *>): VirtualViewSource = VirtualViewSource(
        schemaId = m["schemaId"]?.toString(),
        fileGlob = m["fileGlob"]?.toString(),
    )

    private fun stringList(raw: Any?): List<String> = when (raw) {
        is List<*> -> raw.map { it.toString() }
        null -> emptyList()
        else -> listOf(raw.toString())
    }

    // ---------------------------------------------------------------- ビュー定義リント（R14-02）

    /**
     * ビュー→スキーマの参照（schemaId・パス・definition）の整合検査。スキーマ変更でビューが黙って
     * 壊れる事態をロード時に検出する。指摘はビューを無効化しない（解決・表示は従来どおり行われる）。
     * パスの検査は「スキーマのID要素（ID型フィールドを持つ object）のいずれかから静的に解決できるか」で
     * 判定する（出現要素は必ずID要素のため。ID要素が見つからないスキーマでは判定しない＝誤検知を避ける）。
     */
    fun lint(views: List<VirtualGridDef>, docViews: List<VirtualDocViewDef>, schemas: List<WorkspaceSchema>): List<String> {
        val errors = mutableListOf<String>()
        val ids = schemas.map { it.id }.toSet()
        val byId = schemas.associateBy { it.id }
        val idElementsCache = mutableMapOf<String, List<FieldDef>>()
        fun idElementsOf(s: WorkspaceSchema): List<FieldDef> = idElementsCache.getOrPut(s.id) { idElements(s) }
        fun unresolvableFromIdElements(s: WorkspaceSchema, path: YPath): Boolean {
            if (path.isEmpty()) return false
            val candidates = idElementsOf(s)
            return candidates.isNotEmpty() && candidates.none { staticFieldAt(s, it, path) != null }
        }
        // fileGlob だけの出現選択は、代表パス（glob のワイルドカードを仮埋め）にマッチするスキーマで検査する
        // （newRow.filePattern の検査と同じ流儀。マッチするスキーマが無ければ判定しない＝誤検知を避ける。UX-36）
        fun representative(glob: String): String = glob
            .replace(Regex("\\{([^}]*)\\}")) { it.groupValues[1].substringBefore(',') }
            .replace("**", "X").replace("*", "X").replace("?", "X")
        fun schemasBy(schemaId: String?, fileGlob: String?): List<WorkspaceSchema> = when {
            schemaId != null -> listOfNotNull(byId[schemaId])
            fileGlob != null -> representative(fileGlob).let { rel -> schemas.filter { it.matches(rel) } }
            else -> emptyList()
        }
        fun schemasFor(sel: VirtualViewSource): List<WorkspaceSchema> = schemasBy(sel.schemaId, sel.fileGlob)
        fun names(sels: List<WorkspaceSchema>): String = sels.joinToString("、") { it.id }

        views.forEach { v ->
            fun report(msg: String) { errors += "${fileName(v.source)}: $msg" }
            v.rows?.schemaIds?.filterNot { it in ids }?.forEach { report("rows.schemaIds のスキーマ「$it」が見つかりません") }
            v.order.mapNotNull { it.source?.schemaId }.distinct().filterNot { it in ids }.forEach { report("order のスキーマ「$it」が見つかりません") }
            // 列を広げる each の並び（rows を書かない each.order の出現と、each.rows と一緒に書いた order のソートキー）も同じに見る
            v.columns.mapNotNull { it.each }.flatMap { each -> listOfNotNull(each.order?.schemaId) + each.selection?.order.orEmpty().mapNotNull { it.source?.schemaId } }
                .distinct().filterNot { it in ids }.forEach { report("each.order のスキーマ「$it」が見つかりません") }
            v.detail?.source?.schemaId?.let { if (it !in ids) report("detail のスキーマ「$it」が見つかりません") }
            v.columns.forEach { col ->
                col.backlinks?.schemaIds?.filterNot { it in ids }?.forEach {
                    report("列「${col.label}」の参照元スキーマ「$it」が見つかりません")
                }
                if (col.backlinks != null) return@forEach
                col.value?.let { value ->
                    // 値の式の列: 読む項目（いまの要素からの読み出し・短い書き方の穴・集計のパス・参照を辿る項目）が出現のスキーマの
                    // ID要素から解決できるか。`in` / `via` で相手を指定した読み出しの path は相手のスキーマから。
                    // 集計の順序の種類（type）と項目の型の食い違いも指摘する（日付の項目は type: date で比べる）
                    col.from.schemaId?.let { sid ->
                        if (sid !in ids) { report("列「${col.label}」のスキーマ「$sid」が見つかりません"); return@forEach }
                    }
                    val expr = value.expr
                    expr.sources().mapNotNull { it.inDoc?.schemaId }.distinct().filterNot { it in ids }.forEach {
                        report("列「${col.label}」の in のスキーマ「$it」が見つかりません")
                    }
                    val fromSchemas = schemasFor(col.from)
                    if (fromSchemas.isEmpty()) return@forEach
                    val reserved = setOf(SemanticValues.RESERVED_ID, SemanticValues.RESERVED_TITLE)
                    // いまの要素から読む場所: 短い書き方の穴・of も in も via も無い読み出し（集計の短い書き方を含む）
                    val ownReads = expr.holes() +
                        expr.reads().filter { it.of == null && it.via.isEmpty() && it.inDoc == null }.map { PathPattern.pretty(it.path) }
                    ownReads.distinct().filterNot { it in reserved }.forEach { read ->
                        val pattern = runCatching { PathPattern.parse(read) }.getOrNull() ?: return@forEach
                        if (fromSchemas.all { unresolvableFromIdElements(it, pattern) }) {
                            report("列「${col.label}」の値の式が読む「$read」はスキーマ「${names(fromSchemas)}」のID要素から解決できません")
                        }
                    }
                    // 参照を辿る項目（via の最初の段）は、行のスキーマの参照（ref）型の項目。2 段目からは相手のスキーマの項目なので、解決のときに確かめる
                    expr.sources().filter { it.of == null }.mapNotNull { it.via.firstOrNull() }.distinct().forEach { via ->
                        val fields = fromSchemas.flatMap { s -> idElementsOf(s).mapNotNull { staticFieldAt(s, it, via) }.map { s.tree.resolve(it) ?: it } }
                        when {
                            fields.isEmpty() -> report("列「${col.label}」の via「${via.pretty()}」はスキーマ「${names(fromSchemas)}」のID要素から解決できません")
                            fields.none { it.type == FieldType.REF } -> report("列「${col.label}」の via「${via.pretty()}」は参照（ref）型の項目ではありません（参照の線として辿ります）")
                        }
                    }
                    // 相手を指定した読み出しの path は、相手のスキーマ（in の指定）のID要素から
                    expr.reads().filter { it.of == null && (it.via.isNotEmpty() || it.inDoc != null) }.forEach { get ->
                        val targetSchemas = schemasBy(get.inDoc?.schemaId, get.inDoc?.fileGlob)
                        if (targetSchemas.isNotEmpty() && targetSchemas.all { unresolvableFromIdElements(it, get.path) }) {
                            report("列「${col.label}」の path「${PathPattern.pretty(get.path)}」はスキーマ「${names(targetSchemas)}」のID要素から解決できません")
                        }
                    }
                    // 集計に書いた順序の種類（type）と項目の型の食い違い: 引数がいまの要素からの読み出し（短い書き方）のときだけ静的に
                    // 見られる（type を省けば項目の型で比べるので、指摘するのは書いた種類が項目の型と食い違うときだけ）
                    value.expr.aggregates()
                        .filter { it.fn != ValueExpr.AggregateFn.COUNT && it.kind != null }
                        .forEach { agg ->
                            val get = agg.input as? ValueExpr.Get ?: return@forEach
                            if (get.of != null || get.via.isNotEmpty() || get.inDoc != null) return@forEach
                            val pattern = get.path
                            val fields = fromSchemas.flatMap { s ->
                                idElementsOf(s).mapNotNull { staticFieldAt(s, it, pattern) }.map { s.tree.resolve(it) ?: it }
                            }
                            if (fields.isEmpty()) return@forEach
                            // 項目の型が持つ順序の種類（意味の基底型は連鎖の末端の型で見分ける）
                            val typed = fields.mapNotNull { ValueExpr.OrderKind.ofType(it.type) }.distinct()
                            val declared = agg.kind!!
                            val subject = "${agg.fn.id} が読む「${PathPattern.pretty(pattern)}」"
                            if (typed.isNotEmpty() && declared !in typed) {
                                report("列「${col.label}」の${subject}は${typed.joinToString(" / ") { it.label }}の項目です（type: ${declared.id} は書けません。type を省くと項目の型で比べます）")
                            } else if (typed.isEmpty() && declared.value != null) {
                                report("列「${col.label}」の${subject}は${declared.label}の項目ではありません（type: ${declared.id} は${declared.label}の項目に書きます）")
                            }
                        }
                    return@forEach
                }
                col.from.schemaId?.let { sid ->
                    if (sid !in ids) { report("列「${col.label}」のスキーマ「$sid」が見つかりません"); return@forEach }
                }
                val fromSchemas = schemasFor(col.from)
                if (fromSchemas.isNotEmpty() && fromSchemas.all { unresolvableFromIdElements(it, col.path) }) {
                    report("列「${col.label}」のパス「${col.path.pretty()}」はスキーマ「${names(fromSchemas)}」のID要素から解決できません")
                }
            }
            v.detail?.filePattern?.let { pattern ->
                if (!pattern.usesId) report(FileNameRules.message(FileNameRules.Kind.NO_ID, pattern.where))
            }
            v.newRow?.filePattern?.let { pattern ->
                // 代表ID（idPattern の * を仮埋め。クエリ行では行キー束縛の id パターン・なければ "X"）で
                // 作成先を解決し、スキーマなし・detail 認定外の事故を検出する
                val representativeId = (v.rows?.idPattern ?: v.rowKey?.let { v.rowsQuery?.bindStep(it)?.idPattern })
                    ?.replace("*", "X") ?: "X"
                val rel = DocumentScaffolds.representativePath(pattern, representativeId) ?: return@let
                val matched = schemas.firstOrNull { it.matches(rel) }
                if (matched == null) {
                    report("newRow.filePattern「${pattern.text}」の作成先にマッチするスキーマがありません（作成される文書が空になります）")
                }
                v.detail?.source?.let { src ->
                    val globOk = src.fileGlob?.let { g ->
                        runCatching { globToRegex(g).matches(rel) }.getOrDefault(true)
                    } ?: true
                    val schemaOk = src.schemaId == null || matched == null || matched.id == src.schemaId
                    if (!globOk || !schemaOk) {
                        report("newRow.filePattern「${pattern.text}」の作成先が detail の認定条件に一致しません（作成直後の行が「未作成」になります）")
                    }
                }
            }
        }

        docViews.forEach { v ->
            fun report(msg: String) { errors += "${fileName(v.source)}: $msg" }
            val docSchema = v.schemaId?.let { sid ->
                byId[sid] ?: run { report("適用先スキーマ「$sid」が見つかりません"); null }
            }
            // パスと選別キーを解決する根。文書のビューはスキーマのルート。要素に当てるビュー（idPattern）は、スキーマの ID を持つ要素の
            // どれか（どの要素に当たるかは ID の形で決まり、定義からは 1 つに決まらないので、どれかで解決できればよい）
            val roots: List<FieldDef> = docSchema?.let { sc ->
                if (v.idPattern != null) idElementsOf(sc).map { sc.tree.resolve(it) ?: it } else listOf(sc.tree.root)
            }.orEmpty()
            fun lintSection(s: VirtualDocSection, where: String, roots: List<FieldDef>) {
                // 区画の繰り返し: パスが根から解決でき、中の区画は、その要素を根にして解決できること
                s.each?.let { each ->
                    val inner = if (docSchema == null) emptyList() else roots.mapNotNull { staticFieldAt(docSchema, it, each.path) }
                    if (docSchema != null && inner.isEmpty()) {
                        report("セクション「$where」の each.path「${each.pathText}」はスキーマ「${docSchema.id}」から解決できません")
                        return
                    }
                    val elements = inner.map { docSchema?.tree?.resolve(it) ?: it }
                    each.sections.forEachIndexed { k, child -> lintSection(child, child.label ?: "$where.sections[${k + 1}]", elements) }
                    return
                }
                val fieldsPath = s.fieldsPath
                // 同じ ID の別の出現（側面）の区画: 出現のスキーマが在り、選別キーがそのスキーマの ID 要素の子項目にあること
                s.fieldsIn?.let { sel ->
                    val other = sel.schemaId?.let { sid -> byId[sid] ?: run { report("セクション「$where」の in.schemaId「$sid」が見つかりません"); null } }
                    val selection = s.fieldsInclude + s.fieldsExclude
                    if (other != null && selection.isNotEmpty()) {
                        val keys = idElementsOf(other).flatMap { el ->
                            val resolved = other.tree.resolve(el) ?: el
                            if (resolved.type == FieldType.OBJECT) staticChildren(other, resolved).mapNotNull { it.key } else emptyList()
                        }.toSet()
                        selection.filterNot { it in keys }.forEach {
                            report("セクション「$where」の選別キー「$it」はスキーマ「${other.id}」の ID を持つ要素にありません")
                        }
                    }
                }
                // 表の埋め込み: 受け取る値のパスが、この文書のスキーマから解決できること
                s.grid?.let { grid ->
                    if (docSchema != null) grid.params.forEach { (name, path) ->
                        if (roots.none { staticFieldAt(docSchema, it, path) != null }) {
                            report("セクション「$where」の受け取る値「$name」のパス「${path.pretty()}」はスキーマ「${docSchema.id}」から解決できません")
                        }
                    }
                }
                if (fieldsPath != null && s.fieldsIn == null && docSchema != null) {
                    val fieldsAt = roots.mapNotNull { staticFieldAt(docSchema, it, fieldsPath) }
                    val field = fieldsAt.firstOrNull()
                    if (fieldsPath.isNotEmpty() && field == null) {
                        report("セクション「$where」のパス「${fieldsPath.pretty()}」はスキーマ「${docSchema.id}」から解決できません")
                    } else if (s.fieldsDefinition != null && field != null) {
                        // 宣言した definition を、パス先のフィールド（配列は要素・map は値）が実際に参照しているか
                        val resolved = docSchema.tree.resolve(field) ?: field
                        val actual = listOfNotNull(field, resolved.item, resolved.value)
                            .firstNotNullOfOrNull { docSchema.tree.definitionRefOf(it) }
                        if (actual != s.fieldsDefinition) {
                            report(
                                "セクション「$where」のパス「${fieldsPath.pretty()}」は definition「${s.fieldsDefinition}」を参照していません" +
                                    (actual?.let { "（実際: $it）" } ?: "")
                            )
                        }
                    }
                    // 選別キー（include / exclude）がスキーマの子フィールドに存在するか（R14-03）
                    val selection = s.fieldsInclude + s.fieldsExclude
                    if (selection.isNotEmpty() && field != null) {
                        val objects = fieldsAt.map { docSchema.tree.resolve(it) ?: it }.filter { it.type == FieldType.OBJECT }
                        if (objects.isNotEmpty()) {
                            val keys = objects.flatMap { staticChildren(docSchema, it).mapNotNull { c -> c.key } }.toSet()
                            selection.filterNot { it in keys }.forEach {
                                report("セクション「$where」の選別キー「$it」はスキーマにありません")
                            }
                        }
                    }
                }
                s.backlinks?.let { b ->
                    b.filter.schemaIds.filterNot { it in ids }.forEach {
                        report("セクション「$where」の参照元スキーマ「$it」が見つかりません")
                    }
                    val sourceSchemas = b.filter.schemaIds.mapNotNull { byId[it] }
                    if (b.columns.isNotEmpty() && sourceSchemas.isNotEmpty()) {
                        b.columns.forEach { col ->
                            val ok = sourceSchemas.any { !unresolvableFromIdElements(it, col.path) }
                            if (!ok) {
                                report("セクション「$where」の列「${col.label}」のパス「${col.path.pretty()}」は参照元スキーマのID要素から解決できません")
                            }
                        }
                    }
                }
            
            }
            v.sections.forEachIndexed { i, s -> lintSection(s, s.label ?: "sections[${i + 1}]", roots) }
            v.attachments.forEachIndexed { i, a ->
                val where = a.label ?: "attachments[${i + 1}]"
                a.backlinks.filter.schemaIds.filterNot { it in ids }.forEach {
                    report("アタッチ「$where」の参照元スキーマ「$it」が見つかりません")
                }
                val sourceSchemas = a.backlinks.filter.schemaIds.mapNotNull { byId[it] }
                if (a.backlinks.columns.isNotEmpty() && sourceSchemas.isNotEmpty()) {
                    a.backlinks.columns.forEach { col ->
                        val ok = sourceSchemas.any { !unresolvableFromIdElements(it, col.path) }
                        if (!ok) {
                            report("アタッチ「$where」の列「${col.label}」のパス「${col.path.pretty()}」は参照元スキーマのID要素から解決できません")
                        }
                    }
                }
                if (docSchema != null) {
                    val target = staticFieldAt(docSchema, docSchema.tree.root, a.at)
                    if (target == null) {
                        report("アタッチ「$where」の at「${a.atText}」はスキーマ「${docSchema.id}」から解決できません")
                    } else {
                        // アタッチ先の要素にIDがなければ被参照を解決できず、何も表示されない
                        val resolvedTarget = docSchema.tree.resolve(target) ?: target
                        val hasId = resolvedTarget.type == FieldType.OBJECT &&
                            staticChildren(docSchema, resolvedTarget).any { (docSchema.tree.resolve(it) ?: it).type == FieldType.ID }
                        if (!hasId) {
                            report("アタッチ「$where」の at「${a.atText}」の要素にID型フィールドがありません（被参照はIDに対して解決されます）")
                        }
                    }
                }
            }
        }
        return errors
    }

    /** スキーマ内の「ID要素」（ID型フィールドを持つ object）の候補。出現要素からのパス検査の起点に使う。 */
    fun idElements(schema: WorkspaceSchema): List<FieldDef> {
        val result = mutableListOf<FieldDef>()
        fun walk(field: FieldDef?, depth: Int, stack: Set<String>) {
            if (field == null || depth > 24) return
            // 再帰スキーマ（$ref の循環）は definition の修飾名で打ち切る（generateSample と同じ規則）
            val refKey = schema.tree.definitionRefOf(field)
            if (refKey != null && refKey in stack) return
            val nextStack = if (refKey == null) stack else stack + refKey
            val f = schema.tree.resolve(field) ?: return
            when (f.type) {
                FieldType.OBJECT -> {
                    val children = staticChildren(schema, f)
                    if (children.any { (schema.tree.resolve(it) ?: it).type == FieldType.ID }) result += f
                    children.forEach { walk(it, depth + 1, nextStack) }
                }
                FieldType.ARRAY -> walk(f.item, depth + 1, nextStack)
                FieldType.MAP -> walk(f.value, depth + 1, nextStack)
                else -> Unit
            }
        }
        walk(schema.tree.root, 0, emptySet())
        return result
    }

    /** object の静的な子フィールド候補（enum cases は全ケースの和＝「存在しうる子」。ノードなしの検査用）。 */
    fun staticChildren(schema: WorkspaceSchema, def: FieldDef): List<FieldDef> {
        val out = mutableListOf<FieldDef>()
        fun add(field: FieldDef, depth: Int) {
            out += field
            if (depth > 8) return
            val eff = schema.tree.resolve(field) ?: field
            if (eff.type == FieldType.ENUM) eff.cases.values.flatten().forEach { add(it, depth + 1) }
        }
        def.fields.forEach { add(it, 0) }
        return out
    }

    /**
     * データノードなしでスキーマ定義だけを辿るフィールド解決（リント用の `fieldAt` の静的版）。
     * 戻り値は**未解決**のフィールド（definition 判定に `$ref` を残す）。配列は任意インデックス
     * （アタッチパターンの `[*]` 含む）、map は任意キーとして辿る。解決できなければ null。
     */
    fun staticFieldAt(schema: WorkspaceSchema, start: FieldDef, path: List<Any>): FieldDef? {
        var current = start
        for (seg in path) {
            val def = schema.tree.resolve(current) ?: return null
            val next: FieldDef? = when {
                def.type == FieldType.OBJECT && seg is String -> staticChildren(schema, def).firstOrNull { it.key == seg }
                def.type == FieldType.MAP && seg is String -> def.value
                def.type == FieldType.ARRAY && (seg is Int || seg === AnyIndex) -> def.item
                else -> null
            }
            current = next ?: return null
        }
        return current
    }
}
