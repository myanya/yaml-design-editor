package dev.toros.yde.semantic.schema

import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.parseYPath

/**
 * クエリコアの宣言モデルとパース（R22-01。architecture/graph-query.md「クエリコア」）。
 * グラフパターン照合の語彙（node / edge の交互連鎖＋1段分岐＋プロパティ述語＋ノード一致 same）をここに一元化し、
 * ビューの `rows: match:`・foreach の `source: query`・スキーマの `constraints:`・CLI `query` が共用する。
 * 評価器は `index/Query.kt`（依存方向 §2 上、`Validator` から使うため index 層。architecture/transform.md「計算列と決定論的射影」 の Derivation と同じ2分割）。
 *
 * やらないこと（P22 の不変条件。architecture/graph-query.md「クエリコア」）: 集約は件数のみ・任意深さの再帰パスなし・任意式なし・
 * optional 結合なし・分岐は also の1段まで。
 */

/** ノードの種別。エンティティ（論理ID）と文書（容れ物の仮想ノード）は別種（ROADMAP architecture/agents.md「AI 生成」 原則3）。 */
enum class QueryNodeKind(val id: String) {
    ENTITY("entity"),
    DOCUMENT("document");

    companion object {
        fun parse(raw: String): QueryNodeKind = entries.firstOrNull { it.id == raw }
            ?: error("kind は entity / document のいずれかです: $raw")
    }
}

/** エッジを辿る向き。out = 参照を辿る、in = 被参照を辿る。 */
enum class QueryDir(val id: String) {
    OUT("out"),
    IN("in");

    companion object {
        fun parse(raw: String): QueryDir = entries.firstOrNull { it.id == raw }
            ?: error("dir は out / in のいずれかです: $raw")
    }
}

/**
 * ノードの絞り込み条件（エンティティ型のどれか・出現スキーマ・IDパターン）。node ステップの否定（not）が持つ。
 * 複数書くと「すべてに合う」で、not はその全体の否定になる。
 */
data class QueryNodeFilter(
    val entities: List<String> = emptyList(),
    val schema: String? = null,
    val idPattern: String? = null,
) {
    val isEmpty: Boolean get() = entities.isEmpty() && schema == null && idPattern == null
}

/**
 * node ステップ: フロンティアのノード集合を絞る（kind・エンティティ型・出現スキーマ・IDパターン）。
 * entity には型を1つ、または型の並び（どれかに合えばよい＝「または」）を書ける。not には同じ絞り込みを書き、
 * それに合わないノードだけを残す（SP-02。型が宣言されていないエンティティは、型の否定では判定保留＝残さない）。
 * bind を書いたノードは結果の束縛列になる（束縛されない中間ノードは行の同一性に関与しない）。
 * same を書いたノードは「先行して束縛済みのノードそのもの」に到達することを要求する
 * （ノード一致。2経路が同一ノードへ到達する照合＝型不一致検査等の土台。R28-07）。
 * same は他のキーと同居できない（到達先の同一性がフィルタのすべてのため）。
 */
data class QueryNodeStep(
    val kind: QueryNodeKind = QueryNodeKind.ENTITY,
    val entities: List<String> = emptyList(), // エンティティ型名（kind: entity のみ。複数 = どれか）
    val schema: String? = null,     // 出現スキーマID（kind: entity のみ）
    val idPattern: String? = null,  // ID（kind: document では documentId）の glob
    val bind: String? = null,       // 束縛名（結果の列になる）
    val same: String? = null,       // 先行する束縛名（そのノード自身への到達を要求。R28-07）
    val not: QueryNodeFilter? = null, // この絞り込みに合わないノードだけを残す（SP-02）
    val typed: Boolean? = null,     // true = エンティティ型が宣言されている要素だけ／false = 宣言されていない要素だけ
) {
    /** 母集団を絞る条件が1つでも書かれているか（マトリクス・遷移検証の選択は1つ以上を要求する）。 */
    val hasFilter: Boolean get() = entities.isNotEmpty() || schema != null || idPattern != null || not != null || typed != null

    companion object {
        private val KEYS = setOf("kind", "entity", "schema", "id", "bind", "same", "not", "typed")
        internal val BIND_RE = Regex("""[a-zA-Z][a-zA-Z0-9_-]*""")

        /** entity の値: 型名1つ、または型名の並び（1つ以上）。 */
        private fun parseEntities(raw: Any?, where: String): List<String> = when (raw) {
            null -> emptyList()
            is List<*> -> raw.map { it?.toString()?.takeIf { s -> s.isNotBlank() } ?: error("$where.entity に空の型名は書けません") }
                .also { require(it.isNotEmpty()) { "$where.entity の並びには1つ以上の型名が必要です" } }
            else -> listOfNotNull(raw.toString().takeIf { it.isNotBlank() })
        }

        fun parse(raw: Any?, where: String): QueryNodeStep {
            val m = raw as? Map<*, *> ?: error("$where.node はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in KEYS }
                ?.let { error("$where.node: 未知のキーです: $it（使えるキー: ${KEYS.joinToString(", ")}）") }
            val same = m["same"]?.toString()?.takeIf { it.isNotBlank() }
            if (same != null) {
                if (m.keys.size > 1) {
                    error("$where.node: same には他のキーを同居できません（到達先は束縛済みノードそのものになります）")
                }
                return QueryNodeStep(same = same)
            }
            val kind = m["kind"]?.toString()?.let { QueryNodeKind.parse(it) } ?: QueryNodeKind.ENTITY
            val entities = parseEntities(m["entity"], "$where.node")
            val schema = m["schema"]?.toString()?.takeIf { it.isNotBlank() }
            val not = m["not"]?.let { raw ->
                val n = raw as? Map<*, *> ?: error("$where.node.not はobject（{entity, schema, id}）である必要があります")
                n.keys.map { it.toString() }.firstOrNull { it !in setOf("entity", "schema", "id") }
                    ?.let { error("$where.node.not: 未知のキーです: $it（使えるキー: entity, schema, id）") }
                QueryNodeFilter(
                    entities = parseEntities(n["entity"], "$where.node.not"),
                    schema = n["schema"]?.toString()?.takeIf { it.isNotBlank() },
                    idPattern = n["id"]?.toString()?.takeIf { it.isNotBlank() },
                ).also { require(!it.isEmpty) { "$where.node.not には entity / schema / id のいずれかが必要です" } }
            }
            if (kind == QueryNodeKind.DOCUMENT &&
                (entities.isNotEmpty() || schema != null || not?.entities?.isNotEmpty() == true || not?.schema != null || m["typed"] != null)
            ) {
                error("$where.node: kind: document に entity / schema は指定できません（文書ノードは id（documentId のパターン）で絞ります）")
            }
            val bind = m["bind"]?.toString()?.takeIf { it.isNotBlank() }
            if (bind != null && !BIND_RE.matches(bind)) {
                error("$where.node.bind は英字で始まる英数字・ハイフン・アンダースコアである必要があります: $bind")
            }
            return QueryNodeStep(
                kind = kind,
                entities = entities,
                schema = schema,
                idPattern = m["id"]?.toString()?.takeIf { it.isNotBlank() },
                bind = bind,
                not = not,
                typed = m["typed"]?.let { it as? Boolean ?: error("$where.node.typed は true / false で書きます") },
            )
        }
    }
}

/**
 * edge ステップ: フロンティアから参照エッジを1段辿る。
 * inDoc は「その参照が書かれた文書」の指定（SP-01。同じ ID が複数の文書に書かれているとき、
 * どの文書に書かれた参照を辿るかを絞る。値を読む文書の指定と同じ書き方）。
 * bind を書くと、辿った**参照そのもの**（どの文書のどこに書かれた参照か）を束縛する。束縛した参照は解の同一性に
 * 加わり（同じ相手への参照が2本あれば2つの解）、指摘を参照の場所へ出す reportAt: {ref: 束縛名} で使える。
 *
 * 何段でも辿る（SP-06。P29 Phase 6）: `repeat: true` を書くと、この線を1回以上くり返して**辿り着けるすべての要素**へ進む
 * （`repeat: {min: 0}` は0回以上＝出発した要素そのものも含む）。辿る計算はコードの専用アルゴリズム（辿り着ける要素の
 * 集まりを求める。必ず止まる）が行い、その先の判定（あること・ないこと・件数・値の比較）は今までどおり YAML で書く。
 * 途中で通る要素は node の絞り込みを受けない（絞り込みは、辿り着いた先の要素にだけ効く）。見つけた道すじ（最短）は、
 * 指摘の文面の `{path}` に出せる。repeat を書いた線に bind は書けない（何本もの参照を通るため）。
 *
 * 行を線とみなす（SP-07）: `row: {from: {relation: A}, to: {relation: B}}` を書くと、同じ行（object）の直下に書かれた
 * 2つの参照——A の相手から B の相手へ——を1本の線として辿る（遷移の表のように、ID を持たない行に from と to が並ぶ書き方）。
 * dir: in は逆向き（B の相手から A の相手へ）。row を書いた線に relation / via は書けない。bind は、辿り着いた側の参照を束縛する。
 *
 * 参照を書いた要素（意図的差分 D-27）: 参照の線は、向きによらず「その参照を含む最も内側の ID を持つ要素」が書いたものとして辿る。
 * `dir: out` はその要素が直接書いた参照だけ・`dir: in` の相手はその参照を直接書いた要素（入れ子の要素が書いた参照を、外側の要素の参照とはみなさない）。
 * `via` は、参照が書かれた場所の末尾のキーの並び（1語ならキー名。`target.ref` は「target の下の ref」に書かれた参照。配列の番号は無視）。
 *
 * 入れ子の線: `contains: true` を書くと、参照ではなく**入れ子**を辿る——その要素の直下に入れ子になった ID を持つ要素へ進む
 * （dir: in は外側の要素へ。文書ノードとの間は、その文書にいちばん外側で書かれた要素）。repeat と組み合わせれば、何段の入れ子でも辿れる。
 * contains を書いた線に relation / via / in / bind / row は書けない（参照を通らないため）。
 */
data class QueryEdgeStep(
    val dir: QueryDir = QueryDir.OUT,
    val relation: String? = null,
    val via: String? = null,        // 参照が書かれたキー名（viaKey）
    val inDoc: DerivationSelector? = null, // 参照が書かれた文書の指定（SP-01）
    val bind: String? = null,       // 参照の束縛名
    val repeatMin: Int? = null,     // 何段でも辿る（null = 1段だけ・1 = 1回以上・0 = 0回以上）
    val row: FlowEdges? = null,     // 同じ行の2つの参照を1本の線とみなす（from の相手 → to の相手）
    val contains: Boolean = false,  // 入れ子の線（参照ではなく、要素の入れ子を辿る）
) {
    /** 参照が書かれた場所が via の指定に合うか（1語ならキー名・複数語なら場所の末尾のキーの並び。配列の番号は無視）。 */
    fun viaMatches(viaKey: String, path: List<Any>): Boolean = via == null || viaMatches(via, viaKey, path)

    companion object {
        private val KEYS = setOf("dir", "relation", "via", "in", "bind", "repeat", "row", "contains")

        /** via の指定と、参照が書かれた場所の突き合わせ（edge と、値の式 refCount・文脈の開示が共有する）。 */
        fun viaMatches(via: String, viaKey: String, path: List<Any>): Boolean {
            val keys = via.split('.').map { it.substringBefore('[').trim() }.filter { it.isNotEmpty() }
            if (keys.size <= 1) return viaKey == (keys.firstOrNull() ?: via)
            return path.filterIsInstance<String>().takeLast(keys.size) == keys
        }

        fun parse(raw: Any?, where: String): QueryEdgeStep {
            val m = raw as? Map<*, *> ?: error("$where.edge はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in KEYS }
                ?.let { error("$where.edge: 未知のキーです: $it（使えるキー: ${KEYS.joinToString(", ")}）") }
            val repeatMin = when (val r = m["repeat"]) {
                null, false -> null
                true -> 1
                is Map<*, *> -> {
                    r.keys.map { it.toString() }.firstOrNull { it != "min" }
                        ?.let { error("$where.edge.repeat: 未知のキーです: $it（使えるキー: min）") }
                    ((r["min"] as? Number)?.toInt() ?: 1).also {
                        require(it == 0 || it == 1) { "$where.edge.repeat.min は 0 か 1 です（0 = 出発した要素そのものも含む）: $it" }
                    }
                }
                else -> error("$where.edge.repeat は true か {min: 0 | 1} で書きます")
            }
            val row = m["row"]?.let { FlowEdges.parse(it, "$where.edge.row") }
            if (row != null && (m["relation"] != null || m["via"] != null)) {
                error("$where.edge: row を書いた線に relation / via は書けません（線になる2つの参照は row の from と to で決まります）")
            }
            val contains = when (val c = m["contains"]) {
                null, false -> false
                true -> true
                else -> error("$where.edge.contains は true で書きます")
            }
            if (contains) {
                listOf("relation", "via", "in", "bind", "row").firstOrNull { m[it] != null }
                    ?.let { error("$where.edge: contains（入れ子の線）を書いた線に $it は書けません（参照を通らないため）") }
            }
            if (repeatMin != null && m["bind"] != null) {
                error("$where.edge: repeat を書いた線に bind は書けません（何本もの参照を通るため、1本に決まりません）")
            }
            return QueryEdgeStep(
                repeatMin = repeatMin,
                row = row,
                contains = contains,
                dir = m["dir"]?.toString()?.let { QueryDir.parse(it) } ?: QueryDir.OUT,
                relation = m["relation"]?.toString()?.takeIf { it.isNotBlank() },
                via = m["via"]?.toString()?.takeIf { it.isNotBlank() },
                inDoc = ValueExpr.parseSelector(m["in"], "$where.edge.in"),
                bind = m["bind"]?.toString()?.takeIf { it.isNotBlank() }?.also {
                    if (!QueryNodeStep.BIND_RE.matches(it)) {
                        error("$where.edge.bind は英字で始まる英数字・ハイフン・アンダースコアである必要があります: $it")
                    }
                },
            )
        }
    }
}

/** 連鎖の1ホップ（edge で移動して node で絞る）。 */
data class QueryHop(val edge: QueryEdgeStep, val node: QueryNodeStep)

/** 束縛済みノードからの分岐（1段のみ・内部結合。architecture/graph-query.md「クエリコア」）。 */
data class QueryBranch(val from: String, val hops: List<QueryHop>)

/**
 * プロパティ述語（ノードを値で絞る条件）。条件を一つだけ持つ。
 * 値は「いずれかの出現の該当パスのスカラー」（多段定義の OR）——どれかの出現の値が条件を満たせば成立。
 * - equals / notEquals: notEquals は「値が1つ以上あり、どの出現の値も指定値でない」（equals の OR 解釈の否定。
 *   値がなければ黙る＝判定保留の哲学 architecture/transform.md「計算列と決定論的射影」。R28-02）
 * - exists: true = 項目が書かれている／false = どの出現にも書かれていない
 * - empty: false = 中身のある値が書かれている／true = どの出現にも中身のある値がない
 *   （書かれていない・空文字・null・空の配列・空の object を「空」とみなす）
 * - 値の条件（check と同じ演算子・同じ判定。test）: oneOf（選択肢のどれか）・matches（正規表現の全体一致）・
 *   startsWith / endsWith / contains・lt / lte / gt / gte（数値として読めない値は成立しない）
 * - is: 値の種類（[ValueKind]。1 つか、その配列）。値のある出現のどれかの種類が合えば成立し、値のある出現があってどれも合わなければ
 *   不成立（値があれば必ず決まる）。値のある出現が無ければ判定できない
 */
data class QueryWhere(
    val of: String,
    val path: YPath,
    val equals: String? = null,
    val exists: Boolean? = null,
    val notEquals: String? = null,
    val empty: Boolean? = null,
    /** 値の条件（演算子と、比べる決まった値。oneOf は複数・他は1つ）。 */
    val test: Pair<CheckOp, List<String>>? = null,
    /** 条件の否定（SP-02）。条件が「成り立たない」ときに成立する（値が無く判定できないときは成立しない）。 */
    val negated: Boolean = false,
    /** 順序の比較（lt / lte / gt / gte）の種類（`type: date`）。null＝項目の型から決める（決まらなければ数値）。 */
    val kind: ValueExpr.OrderKind? = null,
    /**
     * State を名前で書いた条件（`{of, state}`。UX-315）の、まだ置き換えていない形。ワークスペースの読み込みが、State の条件
     * （値の項目の equals / oneOf）へ置き換える（workspace.StateConditions）。置き換わらずに残った条件は評価しない（判定保留）。
     */
    val states: List<String> = emptyList(),
    /** 値の種類の条件（`is`）。値の種類が、このどれかであること。 */
    val kinds: List<ValueKind>? = null,
) {
    companion object {
        /** 「いまの要素」を指す束縛名（型の検査＝要素ごとの検査で `of` を省いたとき。利用者の束縛名とは重ならない綴り）。 */
        const val SELF = "<self>"

        /** where に書ける値の条件（eq / ne は equals / notEquals が担う）。 */
        private val TEST_OPS = CheckOp.entries.filter { it != CheckOp.EQ && it != CheckOp.NE }
        private val ORDER_OPS = setOf(CheckOp.LT, CheckOp.LTE, CheckOp.GT, CheckOp.GTE)
        private val CONDITION_KEYS = listOf("equals", "notEquals", "exists", "empty", ValueKind.KEY) + TEST_OPS.map { it.id }
        private val KEYS = setOf("of", "path", "type", "state") + CONDITION_KEYS

        /** current は「いまの要素」のある場面（型の検査）: `of` を省くといまの要素（SELF）。 */
        fun parse(raw: Any?, where: String, current: Boolean = false): QueryWhere {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in KEYS }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: ${KEYS.joinToString(", ")}）") }
            val of = m["of"]?.toString()?.takeIf { it.isNotBlank() }
                ?: if (current) SELF else error("$where.of（束縛名）が必要です")
            // State を名前で書いた条件（UX-315）: of と state だけ。置き換えはワークスペースの読み込みが行う
            m["state"]?.let { raw ->
                m.keys.map { it.toString() }.firstOrNull { it != "of" && it != "state" }
                    ?.let { error("$where: state を書いた条件には of と state だけを書きます（$it は書けません）") }
                val states = when (raw) {
                    is List<*> -> raw.map { it?.toString()?.takeIf(String::isNotBlank) ?: error("$where.state の State ID は空にできません") }
                    else -> listOf(raw.toString().takeIf(String::isNotBlank) ?: error("$where.state は空にできません"))
                }
                require(states.isNotEmpty()) { "$where.state は State ID か、その配列（1つ以上）で書きます" }
                return QueryWhere(of = of, path = emptyList(), states = states)
            }
            val path = parseYPath(m["path"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.path が必要です"))
            val given = CONDITION_KEYS.filter { ValueKind.written(m, it) }
            if (given.size != 1) error("$where: 条件（${CONDITION_KEYS.joinToString(" / ")}）のいずれか一つが必要です")
            fun flag(key: String): Boolean? = m[key]?.let { it as? Boolean ?: error("$where.$key は true / false で書きます") }
            val test = TEST_OPS.firstOrNull { m[it.id] != null }?.let { op ->
                val v = m[op.id]
                val operands = when {
                    // 並びを受け取る演算子（oneOf / includesAny）は、並びか値 1 つ（共有の入力の差し込みで、選んだ 1 つでも並びでもよい）
                    op.listRight -> ((v as? List<*>)?.map { it.toString() } ?: listOf(v.toString())).takeIf { it.isNotEmpty() }
                        ?: error("$where.${op.id} は値か値の配列（1つ以上）である必要があります")
                    v is List<*> || v is Map<*, *> -> error("$where.${op.id} は決まった値（文字列・数値）で書きます")
                    else -> listOf(v.toString())
                }
                op.requireValidOperand(operands.first(), "$where.${op.id}")
                op to operands
            }
            val kind = m["type"]?.toString()?.takeIf { it.isNotBlank() }?.let { ValueExpr.OrderKind.parse(it, where) }
            if (kind != null && test?.first !in ORDER_OPS) {
                error("$where: type は順序の比較（${ORDER_OPS.joinToString(" / ") { it.id }}）にだけ書けます")
            }
            return QueryWhere(
                of = of, path = path,
                equals = m["equals"]?.toString(), exists = flag("exists"), notEquals = m["notEquals"]?.toString(),
                empty = flag("empty"), test = test, kind = kind,
                kinds = if (m.containsKey(ValueKind.KEY)) ValueKind.parse(m[ValueKind.KEY], "$where.${ValueKind.KEY}") else null,
            )
        }
    }
}

/**
 * 値の種類（条件の `is`。クエリの where と、変換の条件の両方が使う）。判定に使うのは、項の種類（配列・マップ・スカラー）と
 * スカラーの値の型だけで、表記（引用符の有無・フローとブロック）は読まない。`'true'`（文字）と `true`（真偽値）は、表記が違う同じ値ではなく、
 * YAML の読み込みが別の型の値として持つ違う値（構造の検証の boolean の判定と同じ区別）。空の配列・空のマップ・空文字も、それぞれの種類。
 */
enum class ValueKind(val id: String) {
    STRING("string"), NUMBER("number"), BOOLEAN("boolean"), NULL("null"), ARRAY("array"), MAP("map");

    companion object {
        /** 条件のキー。 */
        const val KEY = "is"

        /** 項の種類。 */
        fun of(node: YNode): ValueKind = when (node) {
            is YNode.Seq -> ARRAY
            is YNode.Map -> MAP
            is YNode.Scalar -> when (node.value) {
                null -> NULL
                is Boolean -> BOOLEAN
                is Number -> NUMBER
                else -> STRING
            }
        }

        /**
         * 条件のマップに、その条件のキーが書かれているか。ほかの条件は値が null なら「書かれていない」と読むが、`is` だけは
         * `is: null`（null の種類）と書くので、キーがあれば書かれている（値を書き忘れた `is:` も null の種類として読む）。
         */
        fun written(m: Map<*, *>, key: String): Boolean = if (key == KEY) m.containsKey(KEY) else m[key] != null

        /**
         * `is` の値を読む: 種類の名前 1 つか、その配列（1 つ以上）。YAML の null（`is: null`・`is:`・配列の中の null）は null の種類。
         * 種類の名前でない値（未知の名前・真偽値・数・マップ・`$名前`）と空の配列は、定義のエラー。
         */
        fun parse(raw: Any?, where: String): List<ValueKind> {
            fun expected(): String = "値の種類（${entries.joinToString("・") { it.id }}）か、その配列（1つ以上）で書きます"
            fun one(v: Any?): ValueKind = when (v) {
                null -> NULL
                is String -> entries.firstOrNull { it.id == v } ?: error("$where は、${expected()}: $v")
                else -> error("$where は、${expected()}: $v")
            }
            return when (raw) {
                is List<*> -> raw.map(::one).distinct().takeIf { it.isNotEmpty() } ?: error("$where は、${expected()}（配列が空です）")
                else -> listOf(one(raw))
            }
        }
    }
}

/**
 * where の1件（SP-02）: 条件1つ、その否定（`{not: 条件}`）、または条件の「または」（`{or: [条件, ...]}`）。
 * 入れ子は1段まで——or の中には条件かその否定を書ける（or の中の or・not の中の or や not は書けない）。
 * or の条件はすべて同じ束縛（of）について書く（束縛が決まった時点で判定して枝刈りするため）。
 * 「かつ」は where に並べて書く。
 */
data class QueryWhereClause(val alternatives: List<QueryWhere>) {
    val of: String get() = alternatives.first().of

    companion object {
        fun parse(raw: Any?, where: String, current: Boolean = false): QueryWhereClause {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            if (m.containsKey("or")) {
                if (m.size != 1) error("$where: or は単独で書きます（{or: [条件, ...]}）")
                val list = (m["or"] as? List<*>)?.takeIf { it.size >= 2 } ?: error("$where.or は条件の配列（2つ以上）である必要があります")
                val alternatives = list.mapIndexed { i, e -> parseLeaf(e, "$where.or[$i]", current) }
                require(alternatives.map { it.of }.distinct().size == 1) { "$where.or の条件は、すべて同じ束縛（of）について書きます" }
                return QueryWhereClause(alternatives)
            }
            return QueryWhereClause(listOf(parseLeaf(raw, where, current)))
        }

        /** 条件1つ、またはその否定。 */
        private fun parseLeaf(raw: Any?, where: String, current: Boolean): QueryWhere {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            if (m.containsKey("or")) error("$where: or の入れ子は書けません（入れ子は1段まで）")
            if (!m.containsKey("not")) return QueryWhere.parse(raw, where, current)
            if (m.size != 1) error("$where: not は単独で書きます（{not: 条件}）")
            val inner = m["not"] as? Map<*, *> ?: error("$where.not は条件のobjectである必要があります")
            if (inner.containsKey("not") || inner.containsKey("or")) error("$where.not の中に not / or は書けません（入れ子は1段まで）")
            return QueryWhere.parse(inner, "$where.not", current).copy(negated = true)
        }
    }
}

/**
 * パターン照合のスペック1件。match（node で始まり node で終わる交互連鎖）＋ also（分岐）＋ where（述語）＋ limit。
 * パースは raw Map（YAML/JSON 由来）からの1実装で、日本語エラーをそのまま定義エラーとして表示する。
 */
data class QuerySpec(
    val start: QueryNodeStep,
    val hops: List<QueryHop>,
    val also: QueryBranch? = null,
    val where: List<QueryWhereClause> = emptyList(),
    val limit: Int = DEFAULT_LIMIT,
) {
    /** ノードの束縛名の一覧（宣言順）。結果の列順・rowKey / of / from の解決に使う。 */
    val binds: List<String> =
        (listOf(start) + hops.map { it.node } + also?.hops?.map { it.node }.orEmpty()).mapNotNull { it.bind }

    /** 参照（edge）の束縛名の一覧（宣言順）。reportAt: {ref} の解決に使う。 */
    val edgeBinds: List<String> = (hops + also?.hops.orEmpty()).mapNotNull { it.edge.bind }

    /** 束縛名に対応する node ステップ（ビューの rowKey の kind 検査等に使う）。 */
    fun bindStep(name: String): QueryNodeStep? =
        (listOf(start) + hops.map { it.node } + also?.hops?.map { it.node }.orEmpty()).firstOrNull { it.bind == name }

    companion object {
        const val DEFAULT_LIMIT = 100
        private val KEYS = setOf("match", "also", "where", "limit")

        /**
         * スペックのパース。ignoreKeys は同じ object に同居する消費側の追加キー
         * （ビューの rowKey・制約の expect 等）で、ここでは未知キー扱いにしない。
         */
        fun parse(raw: Map<*, *>, where: String, ignoreKeys: Set<String> = emptySet()): QuerySpec {
            raw.keys.map { it.toString() }.firstOrNull { it !in KEYS && it !in ignoreKeys }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: ${(KEYS + ignoreKeys).joinToString(", ")}）") }
            val matchRaw = raw["match"] as? List<*> ?: error("$where.match（node / edge の連鎖）が必要です")
            val (startStep, hops) = parseChain(matchRaw, "$where.match", startsWithNode = true)
            val start = startStep ?: error("$where.match は node で始まる必要があります")
            val also = (raw["also"] as? Map<*, *>)?.let { m ->
                m.keys.map { it.toString() }.firstOrNull { it !in setOf("from", "steps") }
                    ?.let { error("$where.also: 未知のキーです: $it（使えるキー: from, steps）") }
                val from = m["from"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.also.from（束縛名）が必要です")
                val stepsRaw = m["steps"] as? List<*> ?: error("$where.also.steps が必要です")
                val (branchStart, branchHops) = parseChain(stepsRaw, "$where.also.steps", startsWithNode = false)
                require(branchStart == null) { "$where.also.steps は edge で始まる必要があります（起点は from の束縛ノード）" }
                require(branchHops.isNotEmpty()) { "$where.also.steps には1ホップ以上が必要です" }
                QueryBranch(from = from, hops = branchHops)
            } ?: run {
                if (raw.containsKey("also")) error("$where.also はobjectである必要があります")
                null
            }
            val whereList = (raw["where"] as? List<*>)?.mapIndexed { i, e -> QueryWhereClause.parse(e, "$where.where[$i]") }
                ?: run {
                    if (raw.containsKey("where")) error("$where.where は配列である必要があります")
                    emptyList()
                }
            val limit = (raw["limit"] as? Number)?.toInt() ?: DEFAULT_LIMIT
            require(limit >= 1) { "$where.limit は1以上である必要があります" }

            val spec = QuerySpec(start = start, hops = hops, also = also, where = whereList, limit = limit)
            // 束縛名の重複と、also.from / where.of の解決をパース段階で固定する（実行時に黙って空にならないため）
            (spec.binds + spec.edgeBinds).groupBy { it }.filterValues { it.size > 1 }.keys.firstOrNull()
                ?.let { error("$where: 束縛名「$it」が重複しています") }
            also?.let { branch ->
                val matchBinds = (listOf(start) + hops.map { it.node }).mapNotNull { it.bind }
                require(branch.from in matchBinds) { "$where.also.from の束縛「${branch.from}」が match に見つかりません" }
            }
            whereList.forEach { pred ->
                require(pred.of in spec.binds) { "$where.where の束縛「${pred.of}」が見つかりません" }
            }
            // same の解決: 宣言順で「先行する」束縛のみ参照できる（起点には書けない。R28-07）
            run {
                require(start.same == null) { "$where.match: 先頭 node に same は書けません（先行する束縛がありません）" }
                val seen = mutableSetOf<String>()
                start.bind?.let { seen += it }
                (hops.map { it.node to "$where.match" } + also?.hops?.map { it.node to "$where.also.steps" }.orEmpty())
                    .forEach { (node, at) ->
                        node.same?.let {
                            require(it in seen) { "$at: same の束縛「$it」がこのステップより前に見つかりません" }
                        }
                        node.bind?.let { seen += it }
                    }
            }
            return spec
        }

        /** edge で始まり node で終わる連鎖（also.steps と同じ形）を読む。forAll の steps が使う。 */
        internal fun parseBranch(list: List<*>, where: String): List<QueryHop> {
            val (start, hops) = parseChain(list, where, startsWithNode = false)
            require(start == null) { "$where は edge で始まる必要があります" }
            require(hops.isNotEmpty()) { "$where には1ホップ以上が必要です" }
            return hops
        }

        /**
         * node / edge の交互連鎖をパースする。startsWithNode=true は match（node 始まり）、
         * false は also.steps（edge 始まり）。いずれも node で終わることを強制する。
         * 戻り値は（先頭 node（edge 始まりでは null）, 以降のホップ列）。
         */
        private fun parseChain(list: List<*>, where: String, startsWithNode: Boolean): Pair<QueryNodeStep?, List<QueryHop>> {
            require(list.isNotEmpty()) { "$where には1ステップ以上が必要です" }
            var start: QueryNodeStep? = null
            val hops = mutableListOf<QueryHop>()
            var pendingEdge: QueryEdgeStep? = null
            var expectNode = startsWithNode
            list.forEachIndexed { i, e ->
                val m = e as? Map<*, *> ?: error("$where[$i] はobjectである必要があります")
                val nodeRaw = m["node"]
                val edgeRaw = m["edge"]
                if ((nodeRaw != null) == (edgeRaw != null)) error("$where[$i] は node か edge のどちらか一方を持つ必要があります")
                m.keys.map { it.toString() }.firstOrNull { it !in setOf("node", "edge") }
                    ?.let { error("$where[$i]: 未知のキーです: $it（使えるキー: node, edge）") }
                if (nodeRaw != null) {
                    if (!expectNode) error("$where[$i]: node が連続しています（node と edge は交互に書きます）")
                    val node = QueryNodeStep.parse(nodeRaw, "$where[$i]")
                    val edge = pendingEdge
                    if (edge != null && (edge.repeatMin != null || edge.row != null) && node.kind != QueryNodeKind.ENTITY) {
                        error("$where[$i]: repeat / row を書いた線の先は kind: entity の node です（何段でも辿る線と、行を線とみなす指定は、要素どうしをつなぎます）")
                    }
                    if (edge == null) start = node else hops += QueryHop(edge, node)
                    pendingEdge = null
                    expectNode = false
                } else {
                    if (expectNode) error("$where[$i]: edge が連続しています（node と edge は交互に書きます）")
                    pendingEdge = QueryEdgeStep.parse(edgeRaw, "$where[$i]")
                    expectNode = true
                }
            }
            if (pendingEdge != null) error("$where は node で終わる必要があります（最後の edge の到達先を node で書きます）")
            return start to hops
        }
    }
}

/**
 * 「すべての要素について」の判定（SP-04。P29 Phase 6 第5段）: 起点とは参照でつながらない、もう1つの集まり（node）を
 * 持ち込み、その**すべての要素について**、起点側の要素（from。省略時は起点）から steps を辿った流れに解があることを求める。
 * steps の中では、集まりの要素を `node: {same: 束縛名}` で指す。解のなかった要素が「不足」で、1つでもあれば違反
 * （不足の一覧は文面の `{missing}`・件数は `{count}`）。集まりが空なら判定しない（判定保留）。
 * ある要素の解を探す途中で相手の見つからない参照に出会ったら、その要素は不足に数えない（CALC-17）。
 * 例（網羅マトリクス）: 起点＝処理・集まり＝試験観点・steps＝処理を指すテスト項目が、その観点も指していること。
 */
data class ConstraintForAll(
    /** もう1つの集まり（kind: entity。bind が必要）。 */
    val node: QueryNodeStep,
    /** steps を辿り始める、起点側の束縛名。 */
    val from: String,
    /** from の要素から辿る連鎖（edge で始まり node で終わる）。 */
    val hops: List<QueryHop>,
) {
    companion object {
        fun parse(raw: Any?, mainBinds: List<String>, startBind: String?, where: String): ConstraintForAll {
            val m = raw as? Map<*, *> ?: error("$where はobject（{node, from, steps}）である必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("node", "from", "steps") }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: node, from, steps）") }
            val node = QueryNodeStep.parse(m["node"] ?: error("$where.node（もう1つの集まり）が必要です"), where)
            require(node.kind == QueryNodeKind.ENTITY) { "$where.node は kind: entity です" }
            val bind = node.bind ?: error("$where.node.bind（集まりの要素の束縛名）が必要です")
            require(node.same == null) { "$where.node に same は書けません" }
            require(node.hasFilter) { "$where.node は entity / schema / id のいずれかで集まりを絞る必要があります" }
            require(bind !in mainBinds) { "$where.node.bind「$bind」は match の束縛名と重複しています" }
            val from = m["from"]?.toString()?.takeIf { it.isNotBlank() } ?: startBind
                ?: error("$where.from（辿り始める束縛名）が必要です（起点の node に bind を書けば省略できます）")
            require(from in mainBinds) { "$where.from の束縛「$from」が match に見つかりません" }
            val stepsRaw = m["steps"] as? List<*> ?: error("$where.steps（edge で始まり node で終わる連鎖）が必要です")
            val hops = QuerySpec.parseBranch(stepsRaw, "$where.steps")
            // same で指せるのは、match の束縛・集まりの要素・steps の中で先に束縛したもの
            val seen = (mainBinds + bind).toMutableSet()
            hops.forEach { hop ->
                hop.node.same?.let { require(it in seen) { "$where.steps: same の束縛「$it」がこのステップより前に見つかりません" } }
                hop.node.bind?.let { require(seen.add(it)) { "$where.steps: 束縛名「$it」が重複しています" } }
            }
            require(hops.any { it.node.same == bind }) { "$where.steps の中で、集まりの要素を node: {same: $bind} として指す必要があります" }
            return ConstraintForAll(node, from, hops)
        }
    }
}

/** パターン制約の期待。exists = 解が1つ以上あること、absent = 解がないこと。 */
enum class ConstraintExpect(val id: String) {
    EXISTS("exists"),
    ABSENT("absent");

    companion object {
        fun parse(raw: String): ConstraintExpect = entries.firstOrNull { it.id == raw }
            ?: error("expect は exists / absent のいずれかです: $raw")
    }
}

/**
 * count 制約の範囲（min / max の少なくとも一方。R28-02）。
 * 解の件数 = 束縛の組（bind 列）の distinct 件数（クエリ結果の行と同じ同一性）。
 * 数えたい対象のノードに bind を書くこと（束縛のないパターンでは件数は最大1になる）。
 */
data class ConstraintCount(val min: Int? = null, val max: Int? = null) {
    /**
     * 件数判定。unknownDropped（解探索での候補喪失。CALC-17）が真のとき、下限未達は
     * 判定保留＝違反にしない（失われた候補が不足分だったかもしれないため）。
     * 上限超過は見つかった解が実在する証拠のため降格しない。
     */
    fun violated(n: Int, unknownDropped: Boolean = false): Boolean =
        (min != null && n < min && !unknownDropped) || (max != null && n > max)
    fun describe(): String = listOfNotNull(min?.let { "min $it" }, max?.let { "max $it" }).joinToString("・")

    companion object {
        fun parse(raw: Any?, where: String): ConstraintCount {
            val m = raw as? Map<*, *> ?: error("$where.count はobjectである必要があります（min / max）")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("min", "max") }
                ?.let { error("$where.count: 未知のキーです: $it（使えるキー: min, max）") }
            val min = (m["min"] as? Number)?.toInt()
            val max = (m["max"] as? Number)?.toInt()
            if (min == null && max == null) error("$where.count には min / max の少なくとも一方が必要です")
            if (min != null && min < 0) error("$where.count.min は0以上である必要があります")
            if (max != null && max < 0) error("$where.count.max は0以上である必要があります")
            if (min != null && max != null && min > max) error("$where.count: min が max を超えています")
            return ConstraintCount(min = min, max = max)
        }
    }
}

/**
 * 値の条件の演算子（R28-08・P29 Phase 6 の部品 SP-10）。check（判定）と where（ノードの絞り込み）が共有する。
 * - eq / ne: スカラー文字列の等値（数値の表記は揃えない。揃えたいときは値の計算 number を通す）
 * - lte / gte / lt / gt: 数値比較（数値として読めなければ評価できない＝判定保留）
 * - oneOf: 選択肢のどれかと等しい（右辺は値の並びか値 1 つ）
 * - matches: 正規表現の全体一致（フィールドの pattern と同じ規則）
 * - startsWith / endsWith / contains: 前方・後方・部分の一致
 * - includes / includesAny: 左が配列で、その要素に右（includes は 1 つ・includesAny は並びのどれか）がある（ADR-0010 の
 *   「値は項」を条件の側へ。要素の型が数なら数として比べる）。配列でない左は評価しない（判定保留）
 * violationSymbol は、条件を満たさなかった組を文面に示すときに左右の間へ置く言葉。
 */
enum class CheckOp(val id: String, val violationSymbol: String, val satisfiedSymbol: String) {
    LTE("lte", ">", "≤"),
    GTE("gte", "<", "≥"),
    LT("lt", "≥", "<"),
    GT("gt", "≤", ">"),
    EQ("eq", "≠", "="),
    NE("ne", "=", "≠"),
    ONE_OF("oneOf", "が次のどれでもない:", "が次のどれかである:"),
    MATCHES("matches", "が次の正規表現に一致しない:", "が次の正規表現に一致する:"),
    STARTS_WITH("startsWith", "が次で始まらない:", "が次で始まる:"),
    ENDS_WITH("endsWith", "が次で終わらない:", "が次で終わる:"),
    CONTAINS("contains", "が次を含まない:", "が次を含む:"),
    INCLUDES("includes", "が次を要素に持たない:", "が次を要素に持つ:"),
    INCLUDES_ANY("includesAny", "が次のどれも要素に持たない:", "が次のどれかを要素に持つ:");

    /** 左に配列を受け取る演算子。 */
    val arrayLeft: Boolean get() = this == INCLUDES || this == INCLUDES_ANY

    /** 右に値の並びを受け取る演算子（oneOf は並びだけ・includesAny は並びか値 1 つ）。 */
    val listRight: Boolean get() = this == ONE_OF || this == INCLUDES_ANY

    /** 決まった値として書かれた右辺の、定義時の点検（正規表現として読めること）。 */
    fun requireValidOperand(literal: String, where: String) {
        if (this == MATCHES) {
            runCatching { Regex(literal) }.onFailure { error("$where は正規表現として読めません: $literal") }
        }
    }

    companion object {
        fun parse(raw: String, where: String): CheckOp = entries.firstOrNull { it.id == raw }
            ?: error("$where: 演算子は ${entries.joinToString(" / ") { it.id }} のいずれかです: $raw")
    }
}

/**
 * check 判定述語の値の条件1つ（R28-08。CORE-CALCULUS §8 の判定述語）: 2つの値の比較。
 * 書き方は2通り——`{演算子: [左, 右]}`（1キーの短い形）と、
 * `{op: 演算子, left: 左, right: 右}`（演算子を値として渡せる形。定義体のひな型で使う）。
 * 左右は値の式（schema.ValueExpr。束縛からの読み出し・テンプレートの展開・計算・決まった値）。
 * oneOf の右は値の式の並び（`{oneOf: [左, [選択肢, ...]]}`）で、rights に全ての選択肢が入る（他の演算子は1つ）。
 * 値の条件1つが CheckTerm、check の1項目（条件1つ、またはその「または」）が ConstraintCheck。
 * 評価は、同じ ID が書かれた文書のうちどれから値を読むかの全ての組を調べ、条件を満たさない組を1つでも見つけたら
 * 違反（その組を指摘に示す）・評価できる組がなければ黙る（判定保留 architecture/transform.md「計算列と決定論的射影」）。項目の中で同じ「束縛と文書の指定」は
 * 同じ文書から読む。
 */
data class CheckTerm(
    val op: CheckOp,
    val left: ValueExpr,
    val rights: List<ValueExpr>,
    /** 条件の否定（SP-02）。`{not: {演算子: [左, 右]}}`。評価できない組は、否定しても評価できないまま（判定保留）。 */
    val negated: Boolean = false,
    /**
     * 順序の比較（lt / lte / gt / gte）の種類（`{lte: [左, 右], type: date}`）。null＝左右の値を読んだ項目の型から決める
     * （決まらなければ数値）。決まった値どうしを日付として比べるときだけ書く。
     */
    val kind: ValueExpr.OrderKind? = null,
) {
    /** 右辺（oneOf では最初の選択肢）。 */
    val right: ValueExpr get() = rights.first()

    /** この条件の値の式すべて（左・右の順）。 */
    val operands: List<ValueExpr> get() = listOf(left) + rights

    /** 条件を満たさなかった組を文面に示すときに、左右の間へ置く言葉（否定した条件は、成り立ってしまった関係を示す）。 */
    val violationSymbol: String get() = if (negated) op.satisfiedSymbol else op.violationSymbol
}

/**
 * check の1項目: 値の条件1つ、またはその「または」（`{or: [条件, ...]}`。SP-02）。入れ子は1段まで——
 * or の中には条件かその否定（`{not: 条件}`）を書ける。「かつ」は check に並べて書く。
 * or は、どれかが成り立てば成立・成り立つものがなく評価できない条件が残れば判定保留・すべて成り立たなければ違反。
 */
data class ConstraintCheck(val terms: List<CheckTerm>) {

    constructor(op: CheckOp, left: ValueExpr, right: ValueExpr) : this(listOf(CheckTerm(op, left, listOf(right))))

    /** この項目の値の式すべて。 */
    val operands: List<ValueExpr> get() = terms.flatMap { it.operands }

    /** この項目が読む束縛の名前（パース時の束縛の解決検査に使う）。 */
    val binds: List<String> get() = operands.flatMap { it.binds() }.distinct()

    companion object {
        /** current は「いまの要素」のある場面（型の検査）: 値の式で `of` を省くといまの要素。 */
        fun parse(raw: Any?, where: String, current: Boolean = false): ConstraintCheck {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります（{演算子: [左, 右]}）")
            if (m.containsKey("or")) {
                if (m.size != 1) error("$where: or は単独で書きます（{or: [条件, ...]}）")
                val list = (m["or"] as? List<*>)?.takeIf { it.size >= 2 } ?: error("$where.or は条件の配列（2つ以上）である必要があります")
                return ConstraintCheck(list.mapIndexed { i, e -> parseTerm(e, "$where.or[$i]", nested = true, current = current) })
            }
            return ConstraintCheck(listOf(parseTerm(raw, where, nested = false, current = current)))
        }

        /** 値の条件1つ、またはその否定。nested は or の中（or の入れ子は書けない）。 */
        private fun parseTerm(raw: Any?, where: String, nested: Boolean, current: Boolean): CheckTerm {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります（{演算子: [左, 右]}）")
            if (m.containsKey("or")) error("$where: or の入れ子は書けません（入れ子は1段まで）")
            if (m.containsKey("not")) {
                if (m.size != 1) error("$where: not は単独で書きます（{not: {演算子: [左, 右]}}）")
                val inner = m["not"] as? Map<*, *> ?: error("$where.not は条件のobjectである必要があります")
                if (inner.containsKey("not") || inner.containsKey("or")) error("$where.not の中に not / or は書けません（入れ子は1段まで）")
                return parseCompare(inner, "$where.not", current).copy(negated = true)
            }
            return parseCompare(m, where, current)
        }

        private fun parseCompare(m: Map<*, *>, where: String, current: Boolean): CheckTerm {
            // 順序の種類（type）は、順序の比較にだけ添えられる（省けば項目の型から）
            val kind = m["type"]?.toString()?.takeIf { it.isNotBlank() }?.let { ValueExpr.OrderKind.parse(it, where) }
            fun checkedKind(op: CheckOp): ValueExpr.OrderKind? {
                if (kind != null && op !in ORDER_OPS) error("$where: type は順序の比較（${ORDER_OPS.joinToString(" / ") { it.id }}）にだけ書けます")
                return kind
            }
            if (m.containsKey("op")) {
                m.keys.map { it.toString() }.firstOrNull { it !in setOf("op", "left", "right", "type") }
                    ?.let { error("$where: 未知のキーです: $it（使えるキー: op, left, right, type）") }
                val op = CheckOp.parse(m["op"].toString(), where)
                return CheckTerm(
                    op = op,
                    left = ValueExpr.parse(m["left"] ?: error("$where.left が必要です"), "$where.left", current),
                    rights = parseRights(op, m["right"] ?: error("$where.right が必要です"), "$where.right", current),
                    kind = checkedKind(op),
                )
            }
            val entries = m.entries.filter { it.key.toString() != "type" }
            if (entries.size != 1) {
                error("$where は {演算子: [左, 右]} の1キーで書きます（演算子: ${CheckOp.entries.joinToString(" / ") { it.id }}。順序の比較には type を添えられます）")
            }
            val (k, v) = entries.first()
            val op = CheckOp.parse(k.toString(), where)
            val list = v as? List<*> ?: error("$where.${op.id} は [左, 右] の2要素配列である必要があります")
            if (list.size != 2) error("$where.${op.id} は [左, 右] の2要素配列である必要があります")
            return CheckTerm(
                op = op,
                left = ValueExpr.parse(list[0], "$where.${op.id}[0]", current),
                rights = parseRights(op, list[1], "$where.${op.id}[1]", current),
                kind = checkedKind(op),
            )
        }

        /** 順序の比較の演算子（type を添えられるもの）。 */
        private val ORDER_OPS = listOf(CheckOp.LT, CheckOp.LTE, CheckOp.GT, CheckOp.GTE)

        /** 右辺のパース。oneOf は値の式の並び（1つ以上）・他は値の式1つ。決まった値は定義時に点検する（正規表現など）。 */
        private fun parseRights(op: CheckOp, raw: Any?, where: String, current: Boolean): List<ValueExpr> {
            // 並びを受け取る演算子（oneOf / includesAny）は、並びか値の式 1 つ
            val rights = if (op.listRight && raw is List<*>) {
                raw.takeIf { it.isNotEmpty() }?.mapIndexed { i, e -> ValueExpr.parse(e, "$where[$i]", current) }
                    ?: error("$where は値の配列（1つ以上）である必要があります")
            } else {
                if (raw is List<*>) error("$where は値の式1つで書きます（配列を書けるのは oneOf の選択肢と includesAny の値だけです）")
                listOf(ValueExpr.parse(raw, where, current))
            }
            rights.forEach { r -> (r as? ValueExpr.Literal)?.value?.let { op.requireValidOperand(it, where) } }
            return rights
        }
    }
}

/**
 * 指摘を出す場所の宣言（SP-08）。書かなければ、起点を定義した場所に出る。
 * - 値が書かれた場所 `{of: 束縛名, in: 文書の指定, path: 相対パス}`: 束縛の、指定に合う文書に書かれた要素の中のパス（check と組み合わせる）
 * - 参照が書かれた場所 `{ref: 参照の束縛名}`: edge の bind で束縛した参照の場所（expect: absent か check と組み合わせる。
 *   見つかった解ごとに、その参照が書かれた文書の検証で報告する）
 */
data class ReportAt(
    val of: String = "",
    val inDoc: DerivationSelector? = null,
    val path: YPath = emptyList(),
    val ref: String? = null,
) {
    val source: ValueExpr.ScopeRef get() = ValueExpr.ScopeRef(of, inDoc)

    companion object {
        fun parse(raw: Any?, where: String): ReportAt {
            val m = raw as? Map<*, *>
            if (m != null && m.containsKey("ref")) {
                if (m.size != 1) error("$where: ref は単独で書きます（{ref: 参照の束縛名}）")
                return ReportAt(ref = m["ref"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.ref（参照の束縛名）が必要です"))
            }
            val get = ValueExpr.parse(raw, where) as? ValueExpr.Get
                ?: error("$where は {of: 束縛名, in: 文書の指定, path: 相対パス} か {ref: 参照の束縛名} で書きます")
            return ReportAt(get.of ?: error("$where.of（束縛名）が必要です"), get.inDoc, get.path)
        }
    }
}

/**
 * エラー時の対応の宣言（SP-09）。対応の種類は閉じた一覧で、定義の側はどれを・どのラベルで示すかを選ぶ。
 * - jump: 値の出どころへ移動する。対象は `left.source` / `right.source`（テンプレートなど元の値が書かれた場所）と
 *   `left.inputs` / `right.inputs`（テンプレートへ差し込んだ値が書かれた場所。入力ごとに1件）
 *   と `referenceSources`（起点の要素への参照を書き足せそうな文書。`relation: 関係名` を添える。候補ごとに1件。
 *   ラベルに `{file}`＝候補の文書のパス）
 * - apply: 値（`left` / `right`）を、指摘の場所へ書き込む（reportAt を宣言した検査でだけ使える）
 * - create: 文書を新しく作る。`detailDocument`＝起点の ID の詳細文書を、`schemas` のスキーマの置き場所に作って開く
 *   （スキーマごとに1件。ラベルに `{schema}`＝作るスキーマの ID）
 * ラベルのひな型には `{left}` `{right}` `{left.raw}` `{right.raw}`、inputs では `{input.placeholder}` `{input.value}` を書ける。
 * note はメニューでラベルの下に添える補足の1行（省略可）。
 */
data class ResponseDecl(
    val kind: Kind,
    val target: String,
    val label: String,
    /** jump: referenceSources のときの関係名。 */
    val relation: String? = null,
    val note: String? = null,
    /** create: detailDocument のときの、作る文書のスキーマ ID。 */
    val schemas: List<String> = emptyList(),
    /** action のときの、操作へ渡す値（受け取る値の名前 → 文面のひな型。`{id}` `{束縛名.id}` `{left}` などを書ける）。 */
    val with: Map<String, String> = emptyMap(),
) {
    enum class Kind { JUMP, APPLY, CREATE, ACTION }

    /** 値の比較（check）で条件を満たさなかった組を使う対応か（使わない対応は、どの判定の検査にも書ける）。 */
    val needsCheck: Boolean get() = kind == Kind.APPLY || (kind == Kind.JUMP && target != REFERENCE_SOURCES)

    companion object {
        const val REFERENCE_SOURCES = "referenceSources"
        const val DETAIL_DOCUMENT = "detailDocument"
        private val JUMP_TARGETS = setOf("left.source", "right.source", "left.inputs", "right.inputs", REFERENCE_SOURCES)
        private val APPLY_TARGETS = setOf("left", "right")
        private val KEYS = setOf("jump", "apply", "create", "action", "label", "relation", "note", "schemas", "with")

        fun parse(raw: Any?, where: String): ResponseDecl {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります（{jump / apply / create / action, label}）")
            m.keys.map { it.toString() }.firstOrNull { it !in KEYS }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: ${KEYS.joinToString(", ")}）") }
            val label = m["label"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.label が必要です")
            val note = m["note"]?.toString()?.takeIf { it.isNotBlank() }
            val relation = m["relation"]?.toString()?.takeIf { it.isNotBlank() }
            val jump = m["jump"]?.toString()
            val apply = m["apply"]?.toString()
            val create = m["create"]?.toString()
            val action = m["action"]?.toString()?.takeIf { it.isNotBlank() }
            if (listOfNotNull(jump, apply, create, action).size != 1) error("$where には jump / apply / create / action のどれか1つが必要です")
            if (action != null) {
                // 操作を起動する（P41）: 受け手は起点の要素。with は操作へ渡す値（文面のひな型。省けば受け取る値のカードで入力する）
                require(relation == null && m["schemas"] == null) { "$where: relation / schemas は action には書けません" }
                val with = when (val w = m["with"]) {
                    null -> emptyMap()
                    is Map<*, *> -> w.entries.associate { (k, v) -> k.toString() to (v?.toString() ?: "") }
                    else -> error("$where.with はobject（受け取る値の名前: 文面）である必要があります")
                }
                return ResponseDecl(Kind.ACTION, action, label, note = note, with = with)
            }
            require(m["with"] == null) { "$where: with は action のときだけ書けます" }
            if (create != null) {
                require(create == DETAIL_DOCUMENT) { "$where.create は $DETAIL_DOCUMENT です: $create" }
                require(relation == null) { "$where: relation は jump: $REFERENCE_SOURCES のときだけ書けます" }
                val schemas = when (val v = m["schemas"]) {
                    is List<*> -> v.map { it.toString() }
                    null -> emptyList()
                    else -> listOf(v.toString())
                }
                require(schemas.isNotEmpty()) { "$where.schemas（作る文書のスキーマ ID）が必要です" }
                return ResponseDecl(Kind.CREATE, create, label, note = note, schemas = schemas)
            }
            require(m["schemas"] == null) { "$where: schemas は create のときだけ書けます" }
            return if (jump != null) {
                require(jump in JUMP_TARGETS) { "$where.jump は ${JUMP_TARGETS.joinToString(" / ")} のいずれかです: $jump" }
                require((jump == REFERENCE_SOURCES) == (relation != null)) {
                    "$where: relation（関係名）は jump: $REFERENCE_SOURCES のときに、必ず書きます"
                }
                ResponseDecl(Kind.JUMP, jump, label, relation, note)
            } else {
                require(apply in APPLY_TARGETS) { "$where.apply は ${APPLY_TARGETS.joinToString(" / ")} のいずれかです: $apply" }
                require(relation == null) { "$where: relation は jump: $REFERENCE_SOURCES のときだけ書けます" }
                ResponseDecl(Kind.APPLY, apply!!, label, note = note)
            }
        }
    }
}

/**
 * 直せる場所への案内の宣言（SP-08）: この検査の指摘は「別の文書へ何かを書き足す」ことで直る——その書き足し先になる
 * スキーマの文書の検証に、指摘が出ている起点の ID の一覧を、案内（情報）として出す。
 * message は案内の文面のひな型（`{count}`＝ID の件数・`{ids}`＝ID の並び。先頭5件と残りの件数）。
 * その文書に既に書かれている ID は載せない（書き足したその場で案内から消える）。
 */
data class FixSite(val schemas: List<String>, val message: String) {
    companion object {
        fun parse(raw: Any?, where: String): FixSite {
            val m = raw as? Map<*, *> ?: error("$where はobject（{schema, message}）である必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("schema", "message") }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: schema, message）") }
            val schemas = when (val v = m["schema"]) {
                is List<*> -> v.map { it.toString() }
                null -> emptyList()
                else -> listOf(v.toString())
            }
            require(schemas.isNotEmpty()) { "$where.schema（書き足し先になる文書のスキーマ ID）が必要です" }
            return FixSite(schemas, m["message"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.message が必要です"))
        }
    }
}

/**
 * 検査の出どころ（P27 段A）: どの文書の・どの書き方から展開された・何番目の検査か。指摘に付けて、どの検査の指摘かを
 * 見分けるのに使う（検査の `id` は利用者が付ける呼び名で、定義のひな型から展開した検査どうしでは重なりうるため、見分けには使わない）。
 * - owner: 検査を宣言した文書（スキーマの id。組込み定義体に直接書いた検査は `(builtin)`）
 * - at: 書かれた場所と使った定義（`constraints[2]`・`relations[0]（定義 relation-is-acyclic）` など。展開の記録と同じ文字列）
 * - index: 同じ場所から展開された検査の中の何番目か
 */
data class RuleOrigin(val owner: String, val at: String, val index: Int = 0) {
    /** ワークスペースの中で検査を見分けるキー。 */
    val key: String get() = "$owner:$at#$index"
}

/**
 * パターン制約（R22-03。architecture/graph-query.md「クエリコア」）。スキーマの `constraints:` に列挙する。
 * 「起点束縛（match の先頭 node。kind: entity 限定）に一致する各エンティティについて、
 * 残りのパターンに解が存在すること（expect: exists）／しないこと（expect: absent）／
 * 解の件数が範囲内であること（count: {min, max}。R28-02）／解ごとに束縛間の値比較が
 * 成り立つこと（check。R28-08）」をカバレッジの一般形として検証する。
 * expect・count・check はいずれか一つを宣言する。
 */
data class ConstraintRule(
    val id: String? = null,
    val description: String? = null,
    val spec: QuerySpec,
    val expect: ConstraintExpect? = null,
    val count: ConstraintCount? = null,
    val check: List<ConstraintCheck> = emptyList(),
    /** 「すべての要素について」の判定（SP-04）。expect・count・check・forAll はいずれか一つ。 */
    val forAll: ConstraintForAll? = null,
    val level: CoverageLevel = CoverageLevel.WARNING,
    val activeFrom: String? = null,
    /**
     * 指摘の文面のひな型（SP-08。null = 判定の種類ごとの既定の文面）。どの判定にも書ける。
     * 書けるもの: `{id}`＝起点の ID・`{束縛名.id}` `{束縛名.type}` `{束縛名.title}`＝見つかった解のノード・
     * `{count}`＝解の件数（count）・`{left}` `{right}` `{left.raw}` `{right.raw}`＝比べた値（check）。
     */
    val message: String? = null,
    /** 指摘を出す場所（SP-08。null = 起点を定義した場所）。値が書かれた場所を選ぶと、その文書の検証で報告する。 */
    val reportAt: ReportAt? = null,
    /** エラー時の対応（SP-09）。 */
    val responses: List<ResponseDecl> = emptyList(),
    /**
     * 充足の状況の一覧に出す宣言（SP-08）。書いた検査は、要素ごとの「検査の状況」（満たしている・不足している・
     * フェーズ未到達）の一覧に出る。値は、状況を1行で示すひな型（message と同じものを埋め込める。例「出現 {left} 件（必要 {right} 件）」）。
     */
    val status: String? = null,
    /** 直せる場所への案内（SP-08）。 */
    val fixSite: FixSite? = null,
    /**
     * 重大度の切り替え: 関係レジストリの強制スイッチ（enforcement）のキー名。そのキーが宣言されていれば、その重大度で
     * 指摘する（宣言されていなければ level）。ワークスペースごとに「警告に留めるか、エラーで塞ぐか」を選べる検査に使う。
     */
    val levelFrom: String? = null,
    /** 検査の出どころ（スキーマの読み込みが、展開の記録から付ける。単体でパースした検査は null）。 */
    val origin: RuleOrigin? = null,
) {
    companion object {
        private val OWN_KEYS = setOf(
            "id", "description", "expect", "count", "check", "forAll", "level", "activeFrom", "message", "reportAt", "responses",
            "status", "fixSite", "levelFrom",
        )

        fun parse(raw: Any?, where: String): ConstraintRule {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            val spec = QuerySpec.parse(m, where, ignoreKeys = OWN_KEYS)
            require(spec.start.kind == QueryNodeKind.ENTITY) { "$where: 制約の起点（match の先頭 node）は kind: entity である必要があります" }
            val expectRaw = m["expect"]?.toString()
            val countRaw = m["count"]
            val checkRaw = m["check"]
            val forAllRaw = m["forAll"]
            if (listOf(expectRaw != null, countRaw != null, checkRaw != null, forAllRaw != null).count { it } != 1) {
                error("$where: expect（exists / absent）・count（min / max）・check（値の比較）・forAll（すべての要素について）のいずれか一つが必要です")
            }
            val forAll = forAllRaw?.let {
                require(spec.hops.isEmpty() && spec.also == null) { "$where: forAll を書く検査の match は、起点の node 1つだけにします" }
                ConstraintForAll.parse(it, spec.binds, spec.start.bind, "$where.forAll")
            }
            val expect = expectRaw?.let { ConstraintExpect.parse(it) }
            val count = countRaw?.let { ConstraintCount.parse(it, where) }
            val check = when {
                checkRaw == null -> emptyList()
                checkRaw !is List<*> -> error("$where.check は配列である必要があります")
                checkRaw.isEmpty() -> error("$where.check には1項目以上が必要です")
                else -> checkRaw.mapIndexed { i, e -> ConstraintCheck.parse(e, "$where.check[$i]") }
            }
            // 束縛の解決はパース段階で固定する（where.of と同じ規約。実行時に黙って空にならないため）
            check.forEach { c ->
                c.binds.forEach { bind ->
                    require(bind in spec.binds) { "$where.check の束縛「$bind」が見つかりません" }
                }
            }
            val reportAt = m["reportAt"]?.let { ReportAt.parse(it, "$where.reportAt") }
            reportAt?.let {
                if (it.ref != null) {
                    require(it.ref in spec.edgeBinds) { "$where.reportAt の参照の束縛「${it.ref}」が見つかりません（edge に bind を書きます）" }
                    require(check.isNotEmpty() || expect == ConstraintExpect.ABSENT) {
                        "$where.reportAt の ref は、expect: absent か check と組み合わせて使います（見つかった解ごとに、その参照の場所へ指摘します）"
                    }
                } else {
                    require(it.of in spec.binds) { "$where.reportAt の束縛「${it.of}」が見つかりません" }
                    require(check.isNotEmpty()) { "$where.reportAt は check と組み合わせて使います（値の場所へ指摘を出すのは値の比較だけです）" }
                }
            }
            val responses = when (val r = m["responses"]) {
                null -> emptyList()
                is List<*> -> r.mapIndexed { i, e -> ResponseDecl.parse(e, "$where.responses[$i]") }
                else -> error("$where.responses は配列である必要があります")
            }
            responses.firstOrNull { it.kind == ResponseDecl.Kind.APPLY }?.let {
                require(reportAt != null && reportAt.ref == null) { "$where.responses の apply は reportAt（書き込む値の場所）の宣言が必要です" }
            }
            require(responses.none { it.needsCheck } || check.isNotEmpty()) {
                "$where.responses の jump（left / right の出どころ）と apply は、check と組み合わせて使います"
            }
            val level = when (val v = m["level"]?.toString()) {
                null -> CoverageLevel.WARNING
                else -> CoverageLevel.entries.firstOrNull { it.id == v } ?: error("$where.level は warning / error のいずれかです: $v")
            }
            return ConstraintRule(
                id = m["id"]?.toString()?.takeIf { it.isNotBlank() },
                description = m["description"]?.toString()?.takeIf { it.isNotBlank() },
                spec = spec,
                expect = expect,
                count = count,
                check = check,
                forAll = forAll,
                level = level,
                activeFrom = m["activeFrom"]?.toString()?.takeIf { it.isNotBlank() },
                message = m["message"]?.toString()?.takeIf { it.isNotBlank() },
                reportAt = reportAt,
                responses = responses,
                status = m["status"]?.toString()?.takeIf { it.isNotBlank() }?.also {
                    require(reportAt == null) { "$where.status は、起点を定義した場所へ報告する検査に書けます（reportAt とは組み合わせられません）" }
                },
                levelFrom = m["levelFrom"]?.toString()?.takeIf { it.isNotBlank() }?.also {
                    require(it in EnforcementDef.KEYS) { "$where.levelFrom は ${EnforcementDef.KEYS.joinToString(" / ")} のいずれかです: $it" }
                },
                fixSite = m["fixSite"]?.let { FixSite.parse(it, "$where.fixSite") }?.also {
                    require(reportAt == null) { "$where.fixSite は、起点を定義した場所へ報告する検査に書けます（reportAt とは組み合わせられません）" }
                },
            )
        }
    }
}
