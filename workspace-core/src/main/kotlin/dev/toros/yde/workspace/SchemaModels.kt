package dev.toros.yde.workspace

import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.validate.Severity

/**
 * スコープ 1 つ（または、どのスコープにも入らない定義）の原文（ゾーンの中の場所 → 内容）。生成の `$validate` の `scopes` が、検証用のワークスペースに追加する。
 * 読むのは [BusinessModel.scopeDefinitions]（業務モデルの項と同じ絞り方）。
 */
class ScopeDefinitions(val schemas: Map<String, YNode>, val views: Map<String, YNode>)

/**
 * Construct で組み立てたスキーマの項を、既存の読取・定義検査・型解決へ渡す（生成の `$schemaModel`）。
 * 外のワークスペースや以前の生成物を補わず、引数の文書と組込みの型だけで解決する。
 * 例外は `$validate` の `scopes` で、書いたスコープと、どのスコープにも入らないスキーマ文書とビュー定義だけを、検証用のワークスペースに追加する。
 * 設計項目とスキーマの対応付けは変換定義の責務で、ここには持ち込まない。
 */
object SchemaModels {
    fun resolve(input: YNode): YNode {
        val bundle = input as? YNode.Map
        if (bundle == null) return BusinessModel.of(load(input), "input")
        require(bundle.entries.keys.all { it in setOf("schemas", "views") }) { "\$schemaModel: schemas と views 以外のキーがあります" }
        val schemas = bundle.entries["schemas"] ?: error("\$schemaModel: schemas が必要です")
        return BusinessModel.of(load(schemas, views = viewsOf(bundle, "\$schemaModel")), "input")
    }

    /**
     * 文書の内容を変えず、渡された定義と文書だけで構造・参照・成立条件を検査する。
     * `scopes` にスコープの ID を書くと、そのスコープのスキーマ文書とビュー定義の原文を [scopeDefinitions] から読んで、検証用のワークスペースに追加する
     * （検証にだけ使い、返す値には入らない）。スコープを 1 つ以上書いたときは、どのスコープにも入らない定義も追加する
     * （どのスコープの定義体からも使える共通の定義。[scopeDefinitions] に null を渡して読む）。
     * [scopeDefinitions] を渡さない入口では `scopes` を使えない。
     */
    fun validate(input: YNode, scopeDefinitions: ((String?) -> ScopeDefinitions)? = null): YNode {
        val root = input as? YNode.Map ?: error("\$validate: 入力は schemas・documents（と任意の views・scopes）のマップです")
        require(root.entries.keys.all { it in setOf("schemas", "views", "documents", "scopes") }) { "\$validate: schemas・views・documents・scopes 以外のキーがあります" }
        val scopes = root.entries["scopes"]?.let { node ->
            val ids = (node as? YNode.Seq)?.items?.map { ((it as? YNode.Scalar)?.value as? String)?.takeIf(String::isNotBlank) }
            require(ids != null && null !in ids) { "\$validate: scopes はスコープの ID の配列です" }
            ids.filterNotNull().also { list ->
                val repeated = list.groupBy { it }.filterValues { it.size > 1 }.keys.firstOrNull()
                require(repeated == null) { "\$validate: scopes のスコープ「$repeated」が重複しています" }
            }
        }.orEmpty()
        // スコープを 1 つ以上書いたときだけ、schemas を省略できる（定義がどこにも無い検証は、書き忘れとして止める）
        val schemas = root.entries["schemas"]
            ?: if (scopes.isNotEmpty()) YNode.Seq(mutableListOf()) else error("\$validate: schemas が必要です（scopes にスコープを書いたときだけ省略できます）")
        val documents = root.entries["documents"] as? YNode.Map ?: error("\$validate: documents は文書の場所と内容のマップです")
        val texts = documents.entries.mapValues { (path, value) ->
            require(path.endsWith(".yaml") && path.split('/').all { it.isNotEmpty() && !it.startsWith('.') } && ':' !in path && '\\' !in path) {
                "\$validate: 文書の場所は予約領域の外の相対 YAML パスです: $path"
            }
            YamlIO.dumpPlain(value)
        }
        val views = viewsOf(root, "\$validate")
        val definitions = linkedMapOf<String, String>()
        if (scopes.isNotEmpty()) {
            val read = requireNotNull(scopeDefinitions) { "\$validate: この入口では scopes を使えません（ワークスペースのスコープを読める、生成の input・build で使います）" }
            val givenSchemas = byId((schemas as? YNode.Seq)?.items.orEmpty())
            val givenViews = byId(views)
            for (scope in scopes) {
                val found = runCatching { read(scope) }.getOrElse { throw IllegalArgumentException("\$validate: scopes: ${it.message}", it) }
                definitions += added(found.schemas, givenSchemas, "スコープ「$scope」", "schemas", "scopes", "スキーマ")
                definitions += added(found.views, givenViews, "スコープ「$scope」", "views", "scopes", "ビュー")
            }
            // どのスコープにも入らない定義は、どのスコープの定義体からも使える（ADR-0032）。追加しないと、スコープの定義が使う共通の型を解決できない
            val shared = read(null)
            definitions += added(shared.schemas, givenSchemas, "どのスコープにも入らない定義", "schemas", UNSCOPED, "スキーマ")
            definitions += added(shared.views, givenViews, "どのスコープにも入らない定義", "views", UNSCOPED, "ビュー")
        }
        load(schemas, "\$validate", texts, views, definitions)
        return YamlIO.fromAny(YamlIO.toAny(documents))
    }

    /** ID → 内容（ID を読めない要素は載せない。形式のエラーは [load] が位置を付けて報告する）。 */
    private fun byId(nodes: List<YNode>): Map<String, Any?> = nodes.mapNotNull { node ->
        val raw = YamlIO.toAny(node)
        ((raw as? Map<*, *>)?.get("id") as? String)?.let { it to raw }
    }.toMap()

    /** どのスコープにも入らない定義を置く、検証用のワークスペースのフォルダ（スコープの定義の `scopes` と分ける）。 */
    private const val UNSCOPED = "unscoped"

    /**
     * スコープ（origin）から追加する定義（検証用のワークスペースの中の場所 → 内容）。置く場所は `.yde/<zone>/input/<folder>/<ゾーンの中の場所>`。
     * 同じ ID の定義を schemas・views でも渡しているときは、内容が同じなら渡したほうの 1 つにし、内容が違えばエラーにする
     * （どちらで検証するかを黙って決めない）。内容は値で比べる（引用符などの表記と、マップのキーの順の違いは同じ内容）。
     */
    private fun added(found: Map<String, YNode>, given: Map<String, Any?>, origin: String, zone: String, folder: String, label: String): Map<String, String> =
        found.mapNotNull { (name, node) ->
            val raw = YamlIO.toAny(node)
            val id = (raw as? Map<*, *>)?.get("id") as? String
            if (id != null && id in given) {
                require(given[id] == raw) { "\$validate: ${label} ID「$id」が $zone と$origin（$name）の両方にあり、内容が違います" }
                null
            } else ".yde/$zone/input/$folder/$name" to YamlIO.dumpPlain(node)
        }.toMap()

    private fun viewsOf(input: YNode.Map, operation: String): List<YNode> = input.entries["views"]?.let {
        (it as? YNode.Seq)?.items ?: error("$operation: views はビュー定義の配列です")
    }.orEmpty()

    /** definitions は、入力のほかに置く定義（検証用のワークスペースの中の場所 → 内容。`$validate` の `scopes` が追加する）。 */
    internal fun load(
        input: YNode, operation: String = "\$schemaModel", values: Map<String, String> = emptyMap(), views: List<YNode> = emptyList(),
        definitions: Map<String, String> = emptyMap(),
    ): LoadedWorkspace {
        val documents = (input as? YNode.Seq)?.items
            ?: error("$operation: 入力はスキーマ文書の配列です")
        val ids = mutableSetOf<String>()
        val texts = linkedMapOf(".yde/workspace.yaml" to "scopes: [{id: input, include: ['schemas/input/**', 'views/input/**']}]\n")
        documents.forEachIndexed { index, node ->
            val raw = YamlIO.toAny(node) as? Map<*, *>
                ?: error("$operation[$index]: スキーマ文書はマップです")
            val id = (raw["id"] as? String)?.takeIf { it.isNotBlank() }
                ?: error("$operation[$index]: 空でない文字の id が必要です")
            require(ids.add(id)) { "$operation[$index]: スキーマ ID「$id」が重複しています" }
            // ID をファイル名にせず、入力の位置を使う。解決後の宣言の document もこの仮の座標になる。
            texts[".yde/schemas/input/$index.yaml"] = YamlIO.dumpPlain(node)
        }
        val viewIds = mutableSetOf<String>()
        views.forEachIndexed { index, node ->
            val raw = YamlIO.toAny(node) as? Map<*, *> ?: error("$operation.views[$index]: ビュー定義はマップです")
            val id = (raw["id"] as? String)?.takeIf { it.isNotBlank() } ?: error("$operation.views[$index]: 空でない文字の id が必要です")
            require(viewIds.add(id)) { "$operation.views[$index]: ビュー ID「$id」が重複しています" }
            texts[".yde/views/input/$index.yaml"] = YamlIO.dumpPlain(node)
        }
        val store = InMemoryDocumentStore(texts + definitions + values)
        val loaded = WorkspaceReader.load(store, builtins = BuiltinSchemaResources.kernelSchemas(WorkspaceReader.detectLayout(store)))
        val errors = loaded.schemaErrors + loaded.parseErrors.map { (document, message) -> "${document.value}: $message" }
        require(errors.isEmpty()) { "$operation: スキーマを解決できません\n${errors.joinToString("\n")}" }
        require(values.keys.all { path -> loaded.snapshot.documents.entries.any { it.key.value == path && it.value.schemaId != null } }) { "$operation: 文書に対応するスキーマが必要です" }
        val checks = WorkspaceCheckRunner.validateAll(loaded)
        val invalid = checks.flatMap { (document, result) ->
            result.issues.filter { it.severity == Severity.ERROR }.map { "${document.value}:${it.path}: ${it.message}" } +
                result.withheld.map { "${document.value}: ${it.text}" }
        }
        require(invalid.isEmpty()) { "$operation: 検査に失敗しました\n${invalid.joinToString("\n")}" }
        return loaded
    }
}
