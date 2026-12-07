package dev.toros.yde.workspace

import dev.toros.yde.workspace.layout.FilePolicy
import dev.toros.yde.workspace.layout.FilePolicyLevel
import dev.toros.yde.workspace.layout.WorkspaceLayout
import dev.toros.yde.workspace.validate.CodedDocumentChecks
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.pretty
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

    /** `$fieldIssues` が検査する項目に付ける、内部の固定のキー（書いた `key` は読まない）と、検査用のスキーマ文書の場所。 */
    private const val FIELD_KEY = "value"
    private const val FIELD_SCHEMA_ID = "yde-field-issues"
    private const val FIELD_SCHEMA_FILE = "field-issues.yaml"
    private const val FIELD_SCHEMA_PATH = ".yde/schemas/input/$FIELD_SCHEMA_FILE"
    private const val FIELD_CONFIG = "scopes: [{id: input, include: ['schemas/input/**']}]\n"

    /** 検査用のワークスペースの配置と組込みスキーマ（どの呼び出しでも同じ。組込みスキーマの解析を 1 回にする）。 */
    private val fieldLayout: WorkspaceLayout by lazy {
        WorkspaceReader.detectLayout(mapOf(DocumentId(".yde/workspace.yaml") to FIELD_CONFIG))
    }
    private val fieldBuiltins: List<WorkspaceSchema> by lazy { BuiltinSchemaResources.kernelSchemas(fieldLayout) }

    /**
     * 項目の値 1 つの検査に使う、文書の検証の検査（ほかの文書を読まないものだけを呼ぶ）。
     * file 型の値は、書き方と拡張子だけを見る: ワークスペースの外かどうか（`.yde/workspace.yaml` の `files:` で決まる）は判定せず、ファイルの存在も見ない。
     */
    private val fieldValueChecks = CodedDocumentChecks(
        schemas = emptyList(), ids = emptyMap(), rel = { it.value }, tree = { null },
        files = FilePolicy(outside = FilePolicyLevel.ALLOW), fileExists = null,
    )

    /**
     * 項目の定義 1 つ（と、その項目の値 1 つ）を、本体と同じ検査で検査して、違反の文面の配列を返す（生成の `$fieldIssues`）。違反が無ければ空の配列。
     * 入力は {field: 項目の定義, value: 値, schemas: [スキーマ文書, …], warnings: true / false}（field は必須）。
     *
     * 検査は、項目を 1 つだけ持つ検査用のスキーマ文書を組み立てて、既存の経路で行う（検査を書き足さない）:
     * 1. 読み取り（SchemaDocuments）のエラー（数で書く制約 maxLength・min などの、数でない値も）。読み取れなければ、その 1 件で終わる
     * 2. スキーマの定義の検査（[SchemaDefinitionChecks.issuesOf] のうち、この項目とその子の指摘）と、宣言のない関係名
     * 3. メタスキーマによる、定義の構造の検証（属性の値の型など。読み取りが false として読む、真偽値でない required などを落とさない）
     * 4. 値の検証（value のキーがあり、1〜3 にエラーが無いときだけ）: 文書の検証（DocumentValidator）が、項目の値 1 つについて行う検査と同じ
     *    - 導出した構造のスキーマによる検証（型・選択肢・文字数・範囲・pattern・unique・必須）
     *    - 式を受け取る項目（expression: true）の値が、式として読めるか（[CodedDocumentChecks.expressionIssues]）
     *    - 意味の基底型（date / time / datetime）の値が、その値として存在するか（[CodedDocumentChecks.valueIssues]。形式には合う 2026-02-30 など）
     *    - file 型の値の書き方と拡張子（[CodedDocumentChecks.fileIssues]。ワークスペースの外かどうかと、ファイルの存在は見ない）
     * 文面は本体の文面のままで、文書名や場所の前置きを付けない。項目の子（item・fields・value・cases）の定義の違反だけ、項目からの相対の場所を前に付ける。
     * warnings が true なら、3 と 4 の警告の文面も返す（既定はエラーだけ）。
     *
     * 型の解決は、渡した定義と組込みの型だけで行う（ワークスペースの型は補わない。名前付きの型を使う定義は schemas に渡す）。
     * ほかの文書を読む検査（参照先の存在・ID の重複・ファイルの存在）と、ワークスペースの設定で決まる検査（file 型の値がワークスペースの外か。
     * `.yde/workspace.yaml` の `files:`）、型の constraints（要素ごとの検査）は行わない。
     * 属性の値が配列・マップのとき、int・number・boolean の属性（`maxLength: [1]`・`required: [true]`）は 3 の型のエラーとして返る。
     * `pattern: [a]` は、本体の読み取りが文字にして読むので、警告だけになる（どの入力のことかが分かる文面にする定義は、先に値の種類の条件 `is` で止める）。
     * 入力エラー（field が無い・未知のキー）と、schemas の側のエラーは、項目の違反として返さず、定義のエラー（例外）にする。
     * 項目の定義の読み込みエラーのうち、1〜3 の文面にできないもの（スキーマをまとめて読むときの検査。例 where の state が指す State が無い）も、
     * 定義のエラーにする（文面は「項目の定義（field）を読み込めません」）。
     */
    fun fieldIssues(input: YNode): YNode {
        val op = "\$fieldIssues"
        val root = input as? YNode.Map ?: error("$op: 入力は {field: 項目の定義, value: 値, schemas: […], warnings: true} のマップです（field は必須）")
        root.entries.keys.firstOrNull { it !in setOf("field", "value", "schemas", "warnings") }
            ?.let { error("$op: 未知のキーです: $it（使えるキー: field, value, schemas, warnings）") }
        val field = root.entries["field"] as? YNode.Map
            ?: error("$op: field（項目の定義のマップ）が必要です${if (root.entries.containsKey("field")) "（マップではない値が渡されました）" else ""}")
        val warnings = when (val w = root.entries["warnings"]) {
            null -> false
            else -> (w as? YNode.Scalar)?.value as? Boolean ?: error("$op: warnings は true / false で書きます")
        }
        val given = when (val schemas = root.entries["schemas"]) {
            null -> emptyList()
            is YNode.Seq -> schemas.items
            else -> error("$op: schemas はスキーマ文書の配列です")
        }
        val severities = if (warnings) setOf(Severity.ERROR, Severity.WARNING) else setOf(Severity.ERROR)

        // 検査用のスキーマ文書: 項目を 1 つだけ持つ object。書いた key は読まず、固定のキーで検査する。
        // 値の検証の文面に出る項目名は label、無ければ書いた key、どちらも無ければ「値」
        @Suppress("UNCHECKED_CAST")
        val fieldRaw = LinkedHashMap(YamlIO.toAny(field) as Map<String, Any?>)
        val written = fieldRaw["key"]?.toString()?.takeIf { it.isNotBlank() }
        fieldRaw["key"] = FIELD_KEY
        if (fieldRaw["label"] == null) fieldRaw["label"] = written ?: "値"
        val schemaRaw = linkedMapOf(
            "id" to FIELD_SCHEMA_ID, "match" to "value.yaml",
            "root" to linkedMapOf("type" to "object", "fields" to listOf(fieldRaw)),
        )

        // 1) 読み取り: 読み取れない定義（unique: abc など）は、その文面 1 件で終わる。違反の文面にするのは、読み取りが定義のエラーとして
        //    投げる例外（error＝IllegalStateException・require＝IllegalArgumentException）だけ。それ以外（NullPointerException など）は
        //    内部の不具合なので、項目の違反にせず、そのまま投げる
        try {
            SchemaDocuments.parseRaw(schemaRaw, FIELD_SCHEMA_ID, FIELD_SCHEMA_FILE, null, BuiltinSchemaResources.metaSchemaTree)
        } catch (e: IllegalStateException) {
            return messages(listOf(e.message ?: e.toString()))
        } catch (e: IllegalArgumentException) {
            return messages(listOf(e.message ?: e.toString()))
        }

        // 渡したスキーマ文書と一緒に、既存の読み込み（型のリンク・定義の検査）へ渡す
        val sources = mutableListOf<Pair<DocumentId, String>>()
        val ids = mutableSetOf(FIELD_SCHEMA_ID)
        given.forEachIndexed { index, node ->
            val raw = YamlIO.toAny(node) as? Map<*, *> ?: error("$op: schemas[$index]: スキーマ文書はマップです")
            val id = (raw["id"] as? String)?.takeIf { it.isNotBlank() } ?: error("$op: schemas[$index]: 空でない文字の id が必要です")
            require(ids.add(id)) { "$op: schemas[$index]: スキーマ ID「$id」が重複しています" }
            sources += DocumentId(".yde/schemas/input/$index.yaml") to YamlIO.dumpPlain(node)
        }
        val fieldDocument = DocumentId(FIELD_SCHEMA_PATH)
        sources += fieldDocument to YamlIO.dumpPlain(YamlIO.fromAny(schemaRaw))
        val built = WorkspaceReader.buildSchemas(sources, fieldBuiltins, emptyList(), fieldLayout)
        val schema = built.schemas.firstOrNull { it.source == fieldDocument }
        // 2) 定義の検査。読み込みエラーのうち、検査用のスキーマの指摘（文面と場所が分かれた SchemaIssue から作り直せるもの）以外は、
        //    渡した schemas の側のエラーなので、項目の違反にしない
        val own = schema?.let { SchemaDefinitionChecks.issuesOf(it) }.orEmpty()
        val undeclared = schema?.takeIf { built.declarations.relations.isNotEmpty() }
            ?.let { SchemaDefinitionChecks.undeclaredRelations(it, built.declarations.relations) }.orEmpty()
        val ownErrors = schema?.let { SchemaDefinitionChecks.loadErrors(listOf(it), built.declarations.relations) }.orEmpty().toSet()
        val fieldPath = "root.$FIELD_KEY"
        val (inField, outside) = own.partition { it.path == fieldPath || it.path.startsWith("$fieldPath.") }
        val others = built.errors.filter { it !in ownErrors } + outside.map { "${it.path}: ${it.message}" }
        require(schema != null && others.isEmpty()) {
            // schemas を渡していないか、どのエラーも検査用のスキーマ文書のものなら、項目の定義の側の読み込みエラー
            // （スキーマの定義の検査のほかの、読み込みの検査。例 where の state が指す State が無い）。検査用のスキーマ文書の場所は、文面から外す
            val ownSide = given.isEmpty() || (others.isNotEmpty() && others.all { FIELD_SCHEMA_FILE in it })
            if (ownSide) {
                val own = others.map { it.removePrefix("$FIELD_SCHEMA_PATH: ").removePrefix("$FIELD_SCHEMA_FILE: ") }
                "$op: 項目の定義（field）を読み込めません\n${own.joinToString("\n")}".trimEnd()
            } else "$op: schemas を解決できません\n${others.joinToString("\n")}"
        }
        val found = mutableListOf<String>()
        found += inField.map { issue ->
            // 項目の子の定義の違反には、項目からの相対の場所を付ける（項目そのものの違反には付けない）
            val relative = issue.path.removePrefix(fieldPath).removePrefix(".")
            if (relative.isEmpty()) issue.message else "$relative: ${issue.message}"
        }
        found += undeclared.map { "関係「$it」は関係レジストリに宣言されていません" }
        // 3) メタスキーマによる定義の構造の検証（読み取りは、真偽値でない required などを false として読む。真偽値の属性に書いた配列・マップもここで型のエラーになる）
        val definitionPath = listOf<Any>("root", "fields", 0)
        val meta = built.schemas.firstOrNull { it.id == WorkspaceReader.META_SCHEMA_ID } ?: error("$op: メタスキーマを読めません")
        val metaIssues = meta.structures.validate(YamlIO.fromAny(schemaRaw))
            .filter { it.path.size >= definitionPath.size && it.path.subList(0, definitionPath.size) == definitionPath }
        found += metaIssues.filter { it.severity in severities }.map { issue ->
            // 属性そのものの違反（項目の直下）には場所を付けない。子の定義の属性には、その定義の場所を付ける
            val parent = issue.path.subList(definitionPath.size, issue.path.size).dropLast(1)
            if (parent.isEmpty()) issue.message else "${parent.pretty()}: ${issue.message}"
        }
        // 4) 値の検証: value を書き、定義にエラーが無いときだけ（値が null でも、キーがあれば検証する）
        val definitionErrors = inField.isNotEmpty() || undeclared.isNotEmpty() || metaIssues.any { it.severity == Severity.ERROR }
        val value = root.entries["value"]
        if (value != null && !definitionErrors) {
            val document = YNode.Map(linkedMapOf(FIELD_KEY to YamlIO.fromAny(YamlIO.toAny(value))))
            found += schema.structures.validate(document).filter { it.severity in severities }.map { it.message }
            // 構造の検証のほかに、文書の検証が項目の値について行う検査（文書の検証と同じ関数。検査を書き写さない）。
            // 形式には合うが、その値として存在しない日付・時刻・日時（2026-02-30 など）は、構造の検証（形式だけを見る）では違反にならない
            val coded = fieldValueChecks
            val checked = coded.expressionIssues(fieldDocument, schema, document, emptyList()) +
                coded.valueIssues(fieldDocument, schema, document, emptyList()) +
                coded.fileIssues(fieldDocument, schema, document, emptyList())
            found += checked.filter { it.severity in severities }.map { it.message }
        }
        return messages(found)
    }

    /** 文面の配列の項（同じ文面は 1 件）。 */
    private fun messages(found: List<String>): YNode = YNode.Seq(found.distinct().mapTo(mutableListOf()) { YNode.Scalar(it) })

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
