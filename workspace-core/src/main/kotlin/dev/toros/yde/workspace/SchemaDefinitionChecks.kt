package dev.toros.yde.workspace

import dev.toros.yde.semantic.schema.AutoValue
import dev.toros.yde.semantic.schema.DefinitionKey
import dev.toros.yde.semantic.schema.FieldDef
import dev.toros.yde.semantic.schema.FieldRole
import dev.toros.yde.semantic.schema.FieldType
import dev.toros.yde.semantic.schema.RelationDef
import dev.toros.yde.semantic.schema.SchemaKind
import dev.toros.yde.semantic.schema.SchemaTree
import dev.toros.yde.semantic.schema.ValueFormat
import dev.toros.yde.semantic.schema.globToRegex
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.structure.UnknownFieldsPolicy
import dev.toros.yde.yaml.validate.Severity

/** スキーマの定義の点検で見つかった誤り1件（path は、スキーマ文書の中の場所の表示）。 */
data class SchemaIssue(val message: String, val path: String)

/**
 * スキーマの定義そのものの点検（P27 段D の D-a で、root の `SchemaDef.validateDefinition` と `SchemaLoader` から移した。意図的差分 D-33）。
 * - スキーマの定義の点検（issuesOf）: 種別ごとに書けるもの・型と制約の食い違い・`$ref` の参照先・cases・フェーズの宣言など
 * - 宣言のない関係名の点検（undeclaredRelations）: 関係レジストリがあるのに、参照の項目がレジストリに無い関係名を使っている
 * スキーマ置き場に書かれたスキーマについて WorkspaceReader.buildSchemas が行い、スキーマの読み込みエラーへ足す（loadErrors）。
 * 組込みスキーマと、derive から導出されたスキーマには行わない。
 */
object SchemaDefinitionChecks {

    /** relation（関係名）を書ける項目の種類: 参照と、ID を持つ要素を書く項目（保有の名前。P40）。 */
    private val RELATION_TYPES = setOf(FieldType.REF, FieldType.ARRAY, FieldType.OBJECT, FieldType.MAP)

    /** 初期値（default）を点検する基底の種類: 値を 1 つ書く種類のうち、ID に関わらないもの（[issuesOf] の checkDefault）。 */
    private val DEFAULT_CHECKED_TYPES = setOf(
        FieldType.STRING, FieldType.INT, FieldType.NUMBER, FieldType.BOOLEAN, FieldType.ENUM,
        FieldType.DATE, FieldType.TIME, FieldType.DATETIME, FieldType.FILE,
    )

    /** スキーマ置き場に書かれたスキーマの点検の結果を、読み込みエラーの文面にする（文面は、root にあったときと同じ）。 */
    fun loadErrors(written: List<WorkspaceSchema>, registry: Map<String, RelationDef>): List<String> {
        val errors = mutableListOf<String>()
        fun fileName(schema: WorkspaceSchema) = schema.source.value.substringAfterLast('/')
        written.forEach { schema ->
            issuesOf(schema).forEach { issue -> errors += "${fileName(schema)} [${issue.path}]: ${issue.message}" }
        }
        // 未宣言 relation の lint（R20-02）: レジストリが1つでもあるときだけ判定する（非破壊。architecture/graph-query.md「エンティティ型と関係レジストリ」）
        if (registry.isNotEmpty()) {
            written.filter { it.kind == SchemaKind.DOCUMENT }.forEach { schema ->
                undeclaredRelations(schema, registry).forEach { name ->
                    errors += "${fileName(schema)}: 関係「$name」は関係レジストリに宣言されていません"
                }
            }
        }
        return errors
    }

    /** スキーマの参照の項目が使う関係名のうち、関係レジストリに宣言のないもの（名前順）。 */
    fun undeclaredRelations(schema: WorkspaceSchema, registry: Map<String, RelationDef>): List<String> =
        relationNames(schema).filter { it !in registry }.sorted()

    /**
     * スキーマの項目が宣言する関係名（relation）を収集する（参照の項目と、ID を持つ要素を書く項目の保有の名前。P40）。
     * 同じ名前付きの型を使う箇所は、どれも見る（関係名は、利用箇所ごとに書ける。SchemaTree.walkUseSites）。
     */
    private fun relationNames(schema: WorkspaceSchema): Set<String> {
        val names = mutableSetOf<String>()
        schema.tree.walkUseSites { _, effective ->
            if (effective.type in RELATION_TYPES) effective.relation?.let(names::add)
            true
        }
        return names
    }

    /**
     * 新しい文書の置き場所（式を受け取る項目 filePattern。P31）を、ファイル名として使う決まり（FileNameRules）で点検する:
     * 文書のスキーマにだけ書ける・書き方・代表値で解決した作り先が match に合う・{id} の有無（注意）。文面は FileNameRules の表。
     */
    private fun filePatternIssues(schema: WorkspaceSchema): List<SchemaIssue> {
        val pattern = schema.expressionAt("filePattern") ?: return emptyList()
        if (schema.kind != SchemaKind.DOCUMENT || schema.isTemplate) {
            return listOf(SchemaIssue(FileNameRules.message(FileNameRules.Kind.NOT_DOCUMENT_SCHEMA, pattern.where), "filePattern"))
        }
        // 代表の ID: idPattern の * を仮埋め・idType なら型のサンプル値
        val representative = schema.entities.firstNotNullOfOrNull { decl ->
            decl.idPattern?.replace("*", "X") ?: decl.idType?.let { schema.tree.resolveTypeName(it)?.sample?.toString() }
        } ?: "X"
        val issues = FileNameRules.formIssues(pattern) +
            FileNameRules.placementIssues(pattern, representative, schema.match, schema::matches)
        return issues.map { SchemaIssue(it.message, "filePattern") }
    }

    /** スキーマ定義自体を検証するメタスキーマ検証。 */
    fun issuesOf(schema: WorkspaceSchema): List<SchemaIssue> = with(schema) {
        val root = tree.root
        val definitions = tree.definitions
        val phases = tree.phases
        val issues = mutableListOf<SchemaIssue>()
        issues += filePatternIssues(schema)
        // 定義の索引の種類（yde-*）は業務モデルの定義が定義の出現を持つ。利用者は詳細化（defines: false）としてだけ宣言できる
        // （組込みのメタスキーマ builtin-view は、ビューの文書を yde-view の定義の出現にするため宣言する。ADR-0033）
        (entities + definitions.values.mapNotNull { it.entity } + listOfNotNull(root.entity))
            .filter { it.defines && it.type.startsWith(DefinitionIndex.PREFIX) && !(id == "builtin-view" && it.type == DefinitionIndex.VIEW) }
            .map { it.type }.distinct()
            .forEach { type ->
                issues += SchemaIssue("エンティティ型「$type」は業務モデルの定義の種類です（定義の出現は YDE が作ります）。defines: false の詳細化として宣言します", "entity")
            }
        if (name.isBlank()) issues += SchemaIssue("スキーマ名が空です", "name")
        if (id.isBlank()) issues += SchemaIssue("スキーマIDが空です", "id")
        val deriveDef = derive
        if (kind == SchemaKind.DOCUMENT && deriveDef != null) {
            // 派生スキーマの宣言（R11-03）: 自身は文書にマッチしないため match は持たず、root は共通フィールドの object
            runCatching { globToRegex(deriveDef.from) }
                .onFailure { issues += SchemaIssue("derive.from が不正です: ${it.message}", "derive.from") }
            if (tree.resolve(root)?.type != FieldType.OBJECT) {
                issues += SchemaIssue("derive 宣言スキーマの root は object である必要があります（共通フィールドとして合成されます）", "root")
            }
        } else if (kind == SchemaKind.DOCUMENT) {
            if (match.isBlank()) issues += SchemaIssue("適用パターンが空です", "match")
            runCatching { globToRegex(match) }
                .onFailure { issues += SchemaIssue("適用パターンが不正です: ${it.message}", "match") }
        } else if (kind == SchemaKind.RELATIONS) {
            // 関係レジストリ（R20-02）: 文書には適用されない宣言専用の文書。architecture/graph-query.md「エンティティ型と関係レジストリ」
            if (match.isNotBlank()) issues += SchemaIssue("relations 文書に match は定義できません", "match")
            if (relations.isEmpty()) issues += SchemaIssue("kind: relations には1つ以上の relations が必要です", "relations")
            if (definitions.isNotEmpty()) issues += SchemaIssue("relations 文書に definitions は定義できません", "definitions")
            if (expandedChecks.any { it.origin.startsWith("coverage[") }) {
                issues += SchemaIssue("relations 文書に coverage は定義できません", "coverage")
            }
            // 関係の宣言（relations[]）に書かれた語彙は検査へ展開される（多重度・対象型など。P29 Phase 6 第2段）。
            // 検査を直接書くこと（constraints）はできない——関係レジストリは宣言の文書で、検査は語彙を通して作る
            if (expandedChecks.any { it.origin.startsWith("constraints[") }) {
                issues += SchemaIssue("relations 文書に検査（constraints）は直接定義できません（関係の宣言に書く語彙から展開されます）", "constraints")
            }
            if (phases != null) issues += SchemaIssue("relations 文書に phases は定義できません", "phases")
            relations.groupBy { it.name }.filterValues { it.size > 1 }.keys.forEach {
                issues += SchemaIssue("関係「$it」が重複しています", "relations")
            }
            // エンティティ型のレジストリ宣言（R23-01）: 型・アスペクト名の文書内重複を検出する
            entityTypes.groupBy { it.type }.filterValues { it.size > 1 }.keys.forEach {
                issues += SchemaIssue("エンティティ型「$it」の宣言が重複しています", "entities")
            }
            entityTypes.forEachIndexed { i, t ->
                t.aspects.groupBy { it.name }.filterValues { it.size > 1 }.keys.forEach {
                    issues += SchemaIssue("アスペクト「$it」が重複しています", "entities[$i].aspects")
                }
            }
            relations.forEachIndexed { i, r ->
                r.cardinality?.let { c ->
                    listOfNotNull(c.inMin, c.inMax, c.outMin, c.outMax).forEach { v ->
                        if (v < 0) issues += SchemaIssue("cardinality は 0 以上が必要です", "relations[$i].cardinality")
                    }
                    val inMin = c.inMin
                    val inMax = c.inMax
                    if (inMin != null && inMax != null && inMin > inMax) {
                        issues += SchemaIssue("inMin が inMax を超えています", "relations[$i].cardinality")
                    }
                    val outMin = c.outMin
                    val outMax = c.outMax
                    if (outMin != null && outMax != null && outMin > outMax) {
                        issues += SchemaIssue("outMin が outMax を超えています", "relations[$i].cardinality")
                    }
                }
            }
        } else if (kind == SchemaKind.BEHAVIOR) {
            if (match.isNotBlank()) issues += SchemaIssue("behavior 文書に match は定義できません", "match")
            if (states.isEmpty() && events.isEmpty() && lifecycles.isEmpty()) {
                issues += SchemaIssue("behavior 文書には states / events / lifecycles のいずれかが必要です", "states")
            }
            if (definitions.isNotEmpty()) issues += SchemaIssue("behavior 文書に definitions は定義できません", "definitions")
            if (constraints.isNotEmpty() || checkers.isNotEmpty()) {
                issues += SchemaIssue("behavior 文書に constraints / coverage は定義できません", "constraints")
            }
            if (actions.isNotEmpty()) issues += SchemaIssue("behavior 文書に actions は定義できません", "actions")
            if (phases != null) issues += SchemaIssue("behavior 文書に phases は定義できません", "phases")
        } else {
            if (match.isNotBlank()) issues += SchemaIssue("library スキーマに match は定義できません", "match")
            // library は共有する定義の置き場——フィールドの定義（definitions）か、検査の定義・語彙の定義（functions / vocabulary）か、
            // 横断の操作（actions。manual/actions.md の案内どおり、操作だけを置いた library も使える）を持つ
            if (definitions.isEmpty() && checkLibrary.functions.isEmpty() && checkLibrary.words.isEmpty() && constraints.isEmpty() && checkers.isEmpty() && actions.isEmpty()) {
                issues += SchemaIssue("library スキーマには definitions・functions・vocabulary・constraints・actions のいずれかが必要です", "definitions")
            }
            // library に直接書いた検査（constraints）は、特定のスキーマに属さない検査——ワークスペースのどの文書に
            // 定義された要素にも適用される（組込み定義体のエンティティの整合と同じ扱い。P29 Phase 6 第3段）
            if (phases != null) issues += SchemaIssue("library スキーマに phases は定義できません", "phases")
        }

        // エンティティ型宣言（R20-01）の妥当性: 型の重複・catch-all（ID の決まりなし）の多重宣言・ID の型（idType）の解決
        entities.groupBy { it.type }.filterValues { it.size > 1 }.keys.forEach {
            issues += SchemaIssue("エンティティ型「$it」が重複しています", "entity")
        }
        if (entities.count { !it.hasIdRule } > 1) {
            issues += SchemaIssue("idPattern / idType のないエンティティ型宣言は1つまでです（複数型は idPattern か idType で判別します）", "entity")
        }
        entities.mapNotNull { it.idTypeError }.forEach { issues += SchemaIssue(it, "entity") }

        // 狭める規則（P33）: 使う側（型から型へ、も同じ）に書いた決まりは、型（解決済みの定義 def）の決まりより緩くできない
        fun checkNarrowing(use: FieldDef, def: FieldDef, key: DefinitionKey, path: String) {
            val name = key.toString()
            fun looser(what: String, own: Any, base: Any) {
                issues += SchemaIssue("$what $own は型「$name」の $base より緩いため書けません（型は狭めるだけ）", path)
            }
            fun numText(d: Double): String = if (d == Math.floor(d) && !d.isInfinite()) d.toLong().toString() else d.toString()
            use.minLength?.let { own -> def.minLength?.let { base -> if (own < base) looser("minLength", own, base) } }
            use.maxLength?.let { own -> def.maxLength?.let { base -> if (own > base) looser("maxLength", own, base) } }
            use.min?.let { own -> def.min?.let { base -> if (own < base) looser("min", numText(own), numText(base)) } }
            use.max?.let { own -> def.max?.let { base -> if (own > base) looser("max", numText(own), numText(base)) } }
            if (use.values.isNotEmpty() && def.values.isNotEmpty()) {
                val extra = use.values.filter { it !in def.values }
                if (extra.isNotEmpty()) {
                    issues += SchemaIssue("選択肢 ${extra.joinToString(", ")} は型「$name」に無いため書けません（型は狭めるだけ）", path)
                }
            }
            if (use.cases.isNotEmpty() && def.cases.isNotEmpty()) {
                issues += SchemaIssue("cases は型「$name」に既にあるため書けません（cases は型に無いときだけ足せます）", path)
            }
            fun rank(p: UnknownFieldsPolicy?) = when (p ?: UnknownFieldsPolicy.WARNING) {
                UnknownFieldsPolicy.ALLOW -> 0
                UnknownFieldsPolicy.WARNING -> 1
                UnknownFieldsPolicy.ERROR -> 2
            }
            use.unknownFields?.let { own ->
                if (rank(own) < rank(def.unknownFields)) looser("unknownFields", own.id, (def.unknownFields ?: UnknownFieldsPolicy.WARNING).id)
            }
            use.relation?.let { own ->
                def.relation?.let { base -> if (own != base) issues += SchemaIssue("relation「$own」は型「$name」の「$base」と違うため書けません", path) }
            }
            fun disjoint(what: String, own: List<String>, base: List<String>) {
                if (own.isNotEmpty() && base.isNotEmpty() && own.none { it in base }) {
                    issues += SchemaIssue("$what は型「$name」の範囲（${base.joinToString(", ")}）と共通部分がありません", path)
                }
            }
            disjoint("scope.schemaIds", use.scope.schemaIds, def.scope.schemaIds)
            disjoint("scope.documentIds", use.scope.documentIds, def.scope.documentIds)
        }

        /**
         * 配列の要素が重ならないこと（unique。UX-316）: 配列だけに書ける。スカラーの要素は true、object の要素は比べる項目のキー
         * （要素の項目にあること）。属性付き参照（{to, 属性…} でも書ける参照）はスカラーとして値を比べる。
         */
        fun checkUnique(f: FieldDef, path: String) {
            if (f.unique.isEmpty()) return
            if (f.type != FieldType.ARRAY) {
                issues += SchemaIssue("unique（要素が重ならない）は type: array の項目でのみ使用できます", path)
                return
            }
            val item = f.item?.let { tree.resolve(it) ?: it }
            if (item == null) {
                issues += SchemaIssue("unique を書いた配列には、要素の定義（item）が要ります", path)
                return
            }
            val objectItem = item.type == FieldType.OBJECT
            val scalarItem = item.type !in setOf(FieldType.OBJECT, FieldType.ARRAY, FieldType.MAP, FieldType.ANY)
            f.unique.forEach { keys ->
                when {
                    keys.isEmpty() && objectItem ->
                        issues += SchemaIssue("要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）", path)
                    keys.isEmpty() && !scalarItem ->
                        issues += SchemaIssue("unique: true は要素がスカラー（文字・数・選択肢・参照など）の配列でのみ使用できます", path)
                    keys.isNotEmpty() && !objectItem ->
                        issues += SchemaIssue("unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）", path)
                    keys.isNotEmpty() -> keys.filter { k -> item.fields.none { it.key == k } }.forEach {
                        issues += SchemaIssue("unique のキー「$it」は要素の項目にありません", path)
                    }
                }
            }
        }

        // 制約語彙（R16-01）の妥当性: 型との適合・範囲の整合・正規表現の可否
        fun checkConstraints(f: FieldDef, path: String) {
            val stringy = f.type == FieldType.STRING
            if ((f.minLength != null || f.maxLength != null) && !stringy) {
                issues += SchemaIssue("minLength / maxLength は string / text 型でのみ使用できます", path)
            }
            if (f.expression && !stringy) {
                issues += SchemaIssue("expression（値の式を受け取る印）は string / text 型でのみ使用できます", path)
            }
            // 保存時に自動で入る値（印 auto）: 日付・時刻・日時には created / updated、int には revision。式とは併用できない
            f.auto?.let { auto ->
                val fits = if (auto == AutoValue.REVISION) f.type == FieldType.INT else f.type.value != null
                if (!fits) {
                    issues += SchemaIssue(
                        if (auto == AutoValue.REVISION) "auto: revision（保存のたびに +1）は int 型でのみ使用できます"
                        else "auto: ${auto.id}（保存時に入る日付・時刻）は date / time / datetime 型でのみ使用できます",
                        path,
                    )
                }
                if (f.expression) issues += SchemaIssue("auto（保存時に自動で入る値）と expression（値の式）は同じ項目に書けません", path)
            }
            // pattern は文字列として直列化される種類（string と、意味の基底型 id / ref / date / time / datetime）に書ける（ID の形式の強制 UX-79 を含む）
            if (f.pattern != null && !f.type.isTextual) {
                issues += SchemaIssue("pattern は string / id / ref / date / time / datetime 型でのみ使用できます", path)
            }
            if ((f.min != null || f.max != null) && f.type != FieldType.INT && f.type != FieldType.NUMBER) {
                issues += SchemaIssue("min / max は int / number 型でのみ使用できます", path)
            }
            checkUnique(f, path)
            // relation は参照の関係名（ref）か、ID を持つ要素を書く項目の保有の関係名（array / object / map）
            if (f.relation != null && f.type !in RELATION_TYPES) {
                issues += SchemaIssue("relation は ref か、ID を持つ要素を書く項目（array / object / map）でのみ使用できます", path)
            }
            if (f.hints.textDisplay != null && !stringy) {
                issues += SchemaIssue("display: multiline は基底の種類が string の型でのみ使用できます", path)
            }
            if (f.hints.rows != null && !stringy) {
                issues += SchemaIssue("rows は基底の種類が string の型でのみ使用できます", path)
            }
            // 表示の形（format）は数と日付・時刻・日時だけ。パターンが読めるかもここで点検する
            f.format?.let { format -> ValueFormat.validate(f.type, format)?.let { issues += SchemaIssue(it, path) } }
            val minLength = f.minLength
            val maxLength = f.maxLength
            if (minLength != null && minLength < 0) issues += SchemaIssue("minLength は 0 以上が必要です", path)
            if (minLength != null && maxLength != null && minLength > maxLength) {
                issues += SchemaIssue("minLength が maxLength を超えています", path)
            }
            val min = f.min
            val max = f.max
            if (min != null && max != null && min > max) issues += SchemaIssue("min が max を超えています", path)
            f.patterns.forEach { p ->
                runCatching { Regex(p) }.onFailure { issues += SchemaIssue("pattern が正規表現として不正です: $p", path) }
            }
        }

        /**
         * 初期値（default）の点検（UX-394）: 初期値が、その項目の構造の検証（型・選択肢・文字数・数の範囲・形式）のエラーになるなら、定義の誤りにする
         * （新しい文書・要素に、そのまま入る値なので、書いた時点で、検証を通らない値だと分かる）。f は、解決した項目（型の連鎖の制約を合成したもの）。
         * 検証は、この項目 1 つだけのスキーマから導出した構造のスキーマで行う（FieldDef の制約を、ここで読み直さない）。
         * 点検しないもの:
         * - 式を受け取る項目（expression）と、保存時に自動で入る値の項目（auto）の初期値: そのまま検証される値ではない
         * - object・array・map（と any）の初期値: 中の項目の必須や、定義に無いキーまで見ることになり、書きかけの形を誤りにしてしまう
         * - ref・id の初期値: 構造の検証は、ID の形しか見ない（参照先の存在は、文書の検証が見る）
         * 必須（required・requiredFrom）は使わない（値が null・空文字の初期値は「値が無い」）。警告だけの値（string の項目の配列・マップ）は指摘しない。
         * 日付・時刻が実在するか（2026-02-30）は、構造の検証ではなく文書の検証の検査なので、ここでは見ない。
         */
        val defaultErrors = HashMap<FieldDef, List<String>>()
        fun checkDefault(f: FieldDef, path: String) {
            val default = f.default ?: return
            if (f.ref != null || f.expression || f.auto != null || f.type !in DEFAULT_CHECKED_TYPES) return
            // 選択肢の無い enum と、読めない正規表現は、それぞれの点検が指摘する（初期値の指摘を重ねない）
            if (f.type == FieldType.ENUM && f.values.isEmpty()) return
            if (f.patterns.any { runCatching { Regex(it) }.isFailure }) return
            val probe = f.copy(
                key = f.key ?: "default", required = false, requiredFrom = null, typeName = null, lineage = emptyList(),
                cases = emptyMap(), declarations = emptyList(),
            )
            val errors = defaultErrors.getOrPut(probe) {
                val structures = DerivedStructures(SchemaTree(id, FieldDef(type = FieldType.OBJECT, fields = listOf(probe), definitionScope = id)))
                runCatching { structures.validate(YamlIO.fromAny(mapOf(probe.key to default))) }.getOrDefault(emptyList())
                    .filter { it.severity == Severity.ERROR }.map { it.message }.distinct()
            }
            errors.forEach { issues += SchemaIssue("default が、この項目の型と制約に合いません: $it", path) }
        }

        /**
         * 入れ物の型を使う側の点検（オブジェクト型。P33 第三弾）: 定義にあるキーを書き直した項目は「同じ項目を狭める」——
         * 型を書くなら定義側の型を狭めた型（基底の種類が同じで、連鎖に定義側の型を含む）であること・決まりは緩めないこと。
         * 足した項目（定義に無いキー）は普通の項目として点検する。同一性（entity）は型が持てば使う側では書けない。
         * 配列の要素・map の値にも同じ規則を当てる。
         * merged は、使う側を定義に合成した項目（解決の結果）。書き直した項目の初期値は、合成した制約で点検する
         * （使う側が狭めた制約に、定義の初期値が合わなくなる場合と、使う側の初期値が、定義の制約に合わない場合の両方）。
         */
        fun checkContainerNarrowing(
            use: FieldDef, base: FieldDef, merged: FieldDef?, name: String, path: String, stack: Set<DefinitionKey>,
            checkField: (FieldDef, String, Set<DefinitionKey>) -> Unit,
        ) {
            if (use.entity != null && base.entity != null) {
                issues += SchemaIssue("entity（同一性）は型「$name」に既にあるため書けません（entity.type は変えられません）", path)
            }
            val baseKeys = base.fields.associateBy { it.key }
            val mergedKeys = merged?.fields.orEmpty().associateBy { it.key }
            use.fields.forEachIndexed { index, u ->
                val childPath = "$path.${u.key ?: index}"
                val d = u.key?.let { baseKeys[it] }
                if (d == null) {
                    if (u.key.isNullOrBlank()) issues += SchemaIssue("フィールドのキーが空です", "$path.fields[$index]")
                    checkField(u, childPath, stack)
                    return@forEachIndexed
                }
                val rd = tree.resolve(d) ?: d
                val mergedChild = mergedKeys[u.key]?.let { tree.resolve(it) ?: it }
                mergedChild?.let { checkDefault(it, childPath) }
                if (u.typeGiven) {
                    val ru = tree.resolve(u) ?: u
                    val written = u.typeName ?: u.ref?.let { "\$$it" } ?: u.type.id
                    when {
                        u.ref != null && tree.definitionTarget(u) == null -> checkField(u, childPath, stack)  // 未知の型は普通の点検が指摘する
                        ru.type != rd.type ->
                            issues += SchemaIssue("項目「${u.key}」の型 $written（${ru.type.id}）は型「$name」の項目の型（${rd.type.id}）と違うため書けません（同じ項目は狭めるだけ）", childPath)
                        rd.lineage.isNotEmpty() && rd.lineage.first() !in ru.lineage ->
                            issues += SchemaIssue("項目「${u.key}」の型 $written は型「$name」の項目の型「${rd.lineage.first()}」を狭めていないため書けません", childPath)
                    }
                    if (u.ref == null) checkConstraints(u, childPath)
                }
                checkNarrowing(u, rd, DefinitionKey(name.substringBefore('#'), "${name.substringAfter('#')}.${u.key}"), childPath)
                if (u.fields.isNotEmpty() || u.item != null || u.value != null) checkContainerNarrowing(u, rd, mergedChild, "$name.${u.key}", childPath, stack, checkField)
            }
            fun holder(f: FieldDef?, key: String): FieldDef? = f?.let { FieldDef(fields = listOf(it.copy(key = key))) }
            use.item?.let { ui -> base.item?.let { di -> checkContainerNarrowing(holder(ui, "item")!!, holder(tree.resolve(di) ?: di, "item")!!, holder(merged?.item, "item"), name, path, stack, checkField) } }
            use.value?.let { uv -> base.value?.let { dv -> checkContainerNarrowing(holder(uv, "value")!!, holder(tree.resolve(dv) ?: dv, "value")!!, holder(merged?.value, "value"), name, path, stack, checkField) } }
        }

        fun check(field: FieldDef, path: String, stack: Set<DefinitionKey>) {
            field.requiredFrom?.let { from ->
                if (phases == null) issues += SchemaIssue("requiredFrom を使うには phases の宣言が必要です", path)
                else if (from !in phases.order) issues += SchemaIssue("requiredFrom「$from」は phases に含まれていません", path)
                if (field.required) issues += SchemaIssue("required と requiredFrom は併用できません", path)
            }
            field.ref?.let { ref ->
                val located = tree.definitionTarget(field)
                if (located == null) {
                    // 型の名前（type: 名前。P33）が引けなければ「未知の型」、$ref なら「未定義の参照」
                    issues += if (field.typeName != null) SchemaIssue("未知の型です: $ref（基底の種類か、definitions に定義した型の名前を書きます）", path)
                    else SchemaIssue("未定義の参照です: \$$ref", path)
                } else {
                    val (key, target) = located
                    if (key !in stack) check(target, "definitions.$key", stack + key)
                    val resolved = tree.resolve(field) ?: field
                    if (resolved.cases.isNotEmpty() && resolved.type != FieldType.ENUM) {
                        issues += SchemaIssue("casesはenum型でのみ使用できます", path)
                    }
                    if (resolved.display != null && resolved.type != FieldType.ARRAY && resolved.type != FieldType.MAP) {
                        issues += SchemaIssue("displayはarray / map型でのみ使用できます", path)
                    }
                    checkConstraints(resolved, path)
                    checkDefault(resolved, path)
                    val base = tree.resolve(target) ?: target
                    checkNarrowing(field, base, key, path)
                    checkContainerNarrowing(field, base, resolved, key.toString(), path, stack) { f, p, s -> check(f, p, s) }
                    if (field.entity != null && resolved.type != FieldType.OBJECT) {
                        issues += SchemaIssue("entity（同一性）は object でのみ使用できます", path)
                    }
                }
                return
            }
            if (field.entity != null && field.type != FieldType.OBJECT) issues += SchemaIssue("entity（同一性）は object でのみ使用できます", path)
            checkConstraints(field, path)
            checkDefault(field, path)
            if (field.cases.isNotEmpty() && field.type != FieldType.ENUM) {
                issues += SchemaIssue("casesはenum型でのみ使用できます", path)
            }
            if (field.display != null && field.type != FieldType.ARRAY && field.type != FieldType.MAP) {
                issues += SchemaIssue("displayはarray / map型でのみ使用できます", path)
            }
            when (field.type) {
                FieldType.OBJECT -> {
                    val keys = field.fields.mapNotNull { it.key }
                    keys.groupBy { it }.filterValues { it.size > 1 }.keys.forEach {
                        issues += SchemaIssue("キー「$it」が重複しています", path)
                    }
                    // 表示役割（R10-01）は object 内で各1つまで（複数あると表示解決が先頭のみを使い、意図が曖昧になる）
                    FieldRole.entries.forEach { role ->
                        val holders = field.fields.mapNotNull { ch -> ch.key?.takeIf { (tree.resolve(ch) ?: ch).role == role } }
                        if (holders.size > 1) {
                            issues += SchemaIssue("role「${role.id}」が複数のフィールド（${holders.joinToString(", ")}）に指定されています", path)
                        }
                    }
                    field.fields.forEachIndexed { index, child ->
                        if (child.key.isNullOrBlank()) issues += SchemaIssue("フィールドのキーが空です", "$path.fields[$index]")
                        check(child, "$path.${child.key ?: index}", stack)
                    }
                    // case 由来キーの衝突検査（共通フィールド・別の判別フィールドの cases と重複させない）
                    val commonKeys = keys.toSet()
                    val caseKeyOwner = mutableMapOf<String, String>()
                    field.fields.forEach { child ->
                        val eff = tree.resolve(child) ?: child
                        if (eff.type != FieldType.ENUM || eff.cases.isEmpty()) return@forEach
                        val discriminator = child.key ?: return@forEach
                        eff.cases.values.flatten().mapNotNull { it.key }.distinct().forEach { caseKey ->
                            if (caseKey in commonKeys) {
                                issues += SchemaIssue("caseのキー「$caseKey」が既存のフィールドと重複しています", "$path.$discriminator.cases")
                            } else {
                                val owner = caseKeyOwner.putIfAbsent(caseKey, discriminator)
                                if (owner != null && owner != discriminator) {
                                    issues += SchemaIssue("caseのキー「$caseKey」が「$owner」と「$discriminator」の両方のcasesに現れています", path)
                                }
                            }
                        }
                    }
                }
                FieldType.ARRAY -> {
                    val item = field.item
                    if (item == null) issues += SchemaIssue("arrayには要素定義が必要です", "$path.item")
                    else check(item, "$path.item", stack)
                }
                FieldType.MAP -> {
                    val value = field.value
                    if (value == null) issues += SchemaIssue("mapには値定義が必要です", "$path.value")
                    else check(value, "$path.value", stack)
                }
                FieldType.ENUM -> {
                    if (field.values.isEmpty()) issues += SchemaIssue("enumには選択肢が必要です", "$path.values")
                    field.values.groupBy { it }.filterValues { it.size > 1 }.keys.forEach {
                        issues += SchemaIssue("選択肢の値「$it」が重複しています", "$path.values")
                    }
                    field.cases.forEach { (value, caseFields) ->
                        if (value !in field.values) {
                            issues += SchemaIssue("casesの値「$value」は選択肢に含まれていません", "$path.cases")
                        }
                        caseFields.mapNotNull { it.key }.groupBy { it }.filterValues { it.size > 1 }.keys.forEach {
                            issues += SchemaIssue("キー「$it」が重複しています", "$path.cases.$value")
                        }
                        caseFields.forEachIndexed { index, caseField ->
                            if (caseField.key.isNullOrBlank()) issues += SchemaIssue("フィールドのキーが空です", "$path.cases.$value[$index]")
                            check(caseField, "$path.cases.$value.${caseField.key ?: index}", stack)
                        }
                    }
                }
                FieldType.REF -> {
                    // 属性付き参照（R20-03）: 属性は「IDを持たない注記」。入れ子の ref / id は不許可（走査境界。architecture/graph-query.md「エンティティ型と関係レジストリ」）
                    if (field.fields.isNotEmpty()) {
                        field.fields.mapNotNull { it.key }.groupBy { it }.filterValues { it.size > 1 }.keys.forEach {
                            issues += SchemaIssue("キー「$it」が重複しています", path)
                        }
                        fun checkNoRefIn(f0: FieldDef, p: String, seen: Set<DefinitionKey>) {
                            val located = tree.definitionTarget(f0)
                            if (located != null && located.first in seen) return
                            val nextSeen = if (located != null) seen + located.first else seen
                            val f = tree.resolve(f0) ?: f0
                            if (f.type == FieldType.REF || f.type == FieldType.ID) {
                                issues += SchemaIssue("属性付き参照の属性に ref / id 型は使えません（関係の詳細化は 1:N 具体化を使う）", p)
                                return
                            }
                            f.fields.forEach { checkNoRefIn(it, "$p.${it.key}", nextSeen) }
                            f.item?.let { checkNoRefIn(it, "$p.item", nextSeen) }
                            f.value?.let { checkNoRefIn(it, "$p.value", nextSeen) }
                            f.cases.values.flatten().forEach { checkNoRefIn(it, "$p.cases", nextSeen) }
                        }
                        field.fields.forEachIndexed { index, attr ->
                            if (attr.key.isNullOrBlank()) issues += SchemaIssue("属性フィールドのキーが空です", "$path.fields[$index]")
                            if (attr.key == "to") issues += SchemaIssue("「to」は参照値の予約キーのため属性名に使えません", "$path.fields[$index]")
                            checkNoRefIn(attr, "$path.${attr.key ?: index}", stack)
                            check(attr, "$path.${attr.key ?: index}", stack)
                        }
                    }
                }
                else -> Unit
            }
        }
        if (kind == SchemaKind.DOCUMENT) check(root, "root", emptySet())
        definitions.forEach { (name, field) ->
            // 型の連鎖の循環（a → b → a）は定義の誤り（object の再帰は fields / item / value を通るので循環にならない。P33）
            tree.typeChainCycle(field)?.let { cycle ->
                issues += SchemaIssue("型の定義が循環しています: ${cycle.joinToString(" → ")}", "definitions.$name")
            }
            check(field, "definitions.$name", setOf(DefinitionKey(id, name)))
        }
        // activeFrom の静的検査は全検証語彙で共通（R29-03。従来は coverage / consistency のみだった）
        fun checkActiveFrom(activeFrom: String?, where: String) {
            activeFrom?.let { from ->
                if (phases == null) issues += SchemaIssue("activeFrom を使うには phases の宣言が必要です", where)
                else if (from !in phases.order) issues += SchemaIssue("activeFrom「$from」は phases に含まれていません", where)
            }
        }
        // constraints と checkers の各検査の由来（それぞれ、同じ並び）
        val constraintOrigins = expandedChecks.filter { !it.usesChecker }.map { it.origin }
        val checkerOrigins = expandedChecks.filter { it.usesChecker }.map { it.origin }
        constraints.forEachIndexed { i, rule -> checkActiveFrom(rule.activeFrom, constraintOrigins.getOrNull(i) ?: "constraints[$i]") }
        checkers.forEachIndexed { i, rule -> checkActiveFrom(rule.activeFrom, checkerOrigins.getOrNull(i) ?: "constraints[$i]") }
        phases?.let { p ->
            if (p.order.isEmpty()) issues += SchemaIssue("phases には1つ以上のフェーズが必要です", "phases")
            if (p.key.isBlank()) issues += SchemaIssue("phases のフェーズ申告キーが空です", "phases.key")
            p.order.groupBy { it }.filterValues { it.size > 1 }.keys.forEach {
                issues += SchemaIssue("フェーズ「$it」が重複しています", "phases.order")
            }
        }
        issues.distinct()
    }
}
