package dev.toros.yde.semantic.schema

import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.parseYPath

/*
 * 操作の定義（P41。計算体系の「書き換え（Rewrite）」の、初めての利用者定義体。CORE-CALCULUS §11）。二層に分かれる。
 *
 * - 型の操作（methods）: object の定義（名前付きでも、その場でも）に書く、その型の要素 1 つを受け手にする操作。
 *   書き換えは受け手の部分木（保有する子を含む）の中だけで、パスは受け手からの相対。他の要素・他の文書・グラフには触れない
 *   （それが要るならアクション）。予約の名前は `create`（新しい要素の中身。省けば必須の初期値＋受け取った値）。
 *   配列の項目に書く methods は `insert`（追加のときの採番 `id` と、同じ明細の見分け `key`。skill の取り込みと同じ綴り）だけ。
 * - 横断の操作（actions）: スキーマ文書の `actions:` に書く。受け手は `target`（`on` は YAML が真偽値に読むため使わない）。パラメータ（項目の定義そのまま）× 前提（検査と同じ書き方。
 *   起点は選んだ要素に固定）× 効果（set / insert / delete / create / call / each）。効果は変更セットになり、既存の適用
 *   （ChangeSetApplier＝検証・競合・Undo 1 回）を通る。新しい書込経路は作らない。
 *
 * 値とひな型は変換定義のひな型（Template）で書く。受け取った値の一式が「いまの場所」（`$copy: name` や条件の `path: from` は
 * 受け取った値を読む）、要素は束縛名で指す（`$of: 束縛名`。受け手は `self`）。文字列 `$名前` は受け取った値そのもの。
 * 「今日」などの非決定の値は式に入れず、呼び出し側が受け取った値として渡す。
 * 計画（変更セットの生成）は workspace-core の ActionPlanner。ここは宣言と、その形の点検だけ。
 */

/**
 * パスの中の「名前の値で指定する区切り」（`comments[$row]`・`current[$key]` の `[$名前]`）。
 * - 手のパス（書き込み。set・insert・delete・each の場所）では、操作が受け取った値のインデックス（0 から数える）で、配列要素を指定する。
 *   計画のとき、その値のインデックスに置き換える（ActionPlanner）。
 * - ひな型と条件の読み出しのパスでは、名前（繰り返しの名前 → 受け取った値 → ローカルな名前の順）の値で、配列要素（0 以上の整数）か
 *   マップのキー（スカラーの文字）を指定する。たどるときに、その場所の項の種類で読む（SemanticTransform）。
 */
data class ParamIndex(val name: String) {
    override fun toString(): String = "[\$$name]"
}

/**
 * 操作の対象の場所: どの束縛の（null＝いまの要素）・どの文書の出現の・どのパス（受け手からの相対）。
 * パスの区切りには、キー・決まった番号のほかに、受け取った値の番号（ParamIndex）が入る。
 */
data class StepSite(val of: String? = null, val inDoc: DerivationSelector? = null, val path: YPath = emptyList()) {
    /** パスの中で番号として読む、受け取った値の名前。 */
    val indexParams: List<String> get() = path.filterIsInstance<ParamIndex>().map { it.name }
}

/** `[$名前]`（名前の値で指定する区切り）を含むパスの読み書き。 */
object StepPaths {
    private val INDEX_PARAM = Regex("""\[\$([A-Za-z][A-Za-z0-9_]*)]""")
    // 読むあいだだけ、受け取った値の番号を大きな番号に置き換えて、ふつうのパスとして読む
    private const val PLACEHOLDER = 1_000_000_000

    /**
     * パスを読む。strict（手のパス）では、[$名前] 以外の $ を誤りにする。
     * ひな型の読み出しのパスは $key・$of などのキーも通るので、strict を外して読む。
     */
    fun parse(text: String, strict: Boolean = true): YPath {
        if ('$' !in text) return parseYPath(text)
        val names = mutableListOf<String>()
        val plain = INDEX_PARAM.replace(text) { m -> names += m.groupValues[1]; "[${PLACEHOLDER + names.size - 1}]" }
        if (strict) require('$' !in plain) { "番号を受け取った値で指すときは [\$名前] と書きます（例 comments[\$row]）" }
        return parseYPath(plain).map { seg -> if (seg is Int && seg >= PLACEHOLDER) ParamIndex(names[seg - PLACEHOLDER]) else seg }
    }

    /** 読める形のパス（受け取った値の番号は `[$名前]` のまま）。 */
    fun pretty(path: YPath): String {
        if (path.isEmpty()) return "(root)"
        val sb = StringBuilder()
        for (seg in path) when (seg) {
            is Int -> sb.append('[').append(seg).append(']')
            is ParamIndex -> sb.append(seg.toString())
            else -> { if (sb.isNotEmpty()) sb.append('.'); sb.append(seg) }
        }
        return sb.toString()
    }
}

/** 効果の 1 手。conditions（`when`）に合わないときは飛ばす。 */
sealed interface ActionStep {
    val conditions: List<TemplateCondition>
    /** 書かれた場所（誤りの文面と、計画の要約に使う）。 */
    val origin: String

    /** 値を入れる（無ければ作る）。 */
    data class Set(val site: StepSite, val value: Template, override val conditions: List<TemplateCondition>, override val origin: String) : ActionStep

    /** 配列の末尾へ足す。params は要素の型の create へ渡す値、value は要素そのもののひな型（どちらか一方）。 */
    data class Insert(
        val site: StepSite,
        val params: Template?,
        val value: Template?,
        override val conditions: List<TemplateCondition>,
        override val origin: String,
    ) : ActionStep

    /** 要素や値を消す。 */
    data class Delete(val site: StepSite, override val conditions: List<TemplateCondition>, override val origin: String) : ActionStep

    /**
     * 文書を作る（そのスキーマのルートの型の create）。id は採番（受け取った値に ID が無ければ、接頭辞＋連番。
     * 配列の追加の決まり・skill の取り込みと同じ綴りの {prefix, digits}。ID の項目は文書のスキーマから決まる）。
     * bind は作った文書を後の手から指す束縛名（`$copy: id, $of: 名前` で採番した ID を読む・`of: 名前` でその文書へ書く）。
     * 使えるのは同じ並びの後の手と、その中の手だけ。
     */
    data class Create(
        val schemaId: String,
        val params: Template,
        override val conditions: List<TemplateCondition>,
        override val origin: String,
        val id: IdNumbering? = null,
        val bind: String? = null,
    ) : ActionStep

    /** 要素の型の操作を呼ぶ。 */
    data class Call(
        val site: StepSite,
        val method: String,
        val params: Template,
        override val conditions: List<TemplateCondition>,
        override val origin: String,
    ) : ActionStep

    /** 起点を固定した照合の解ごとに、中の手を当てる（アクションだけ）。from は起点の束縛（省略＝受け手）。 */
    data class EachMatch(
        val from: String?,
        val spec: QuerySpec,
        val steps: List<ActionStep>,
        override val conditions: List<TemplateCondition>,
        override val origin: String,
    ) : ActionStep

    /** 配列の要素ごとに、その要素を受け手として中の手を当てる。 */
    data class EachPath(val site: StepSite, val steps: List<ActionStep>, override val conditions: List<TemplateCondition>, override val origin: String) : ActionStep
}

/** 手を書ける場所。型の操作は受け手の部分木に閉じる。 */
enum class StepScope { METHOD, ACTION }

/** 手の読み取り。 */
object ActionSteps {
    private val KINDS = listOf("set", "insert", "delete", "create", "call", "each")
    private val SITE_KEYS = setOf("of", "in", "path")
    private val BIND = Regex("""[A-Za-z][A-Za-z0-9_-]*""")

    fun parse(raw: Any?, where: String, scope: StepScope): List<ActionStep> {
        val list = raw as? List<*> ?: error("$where は手の配列である必要があります")
        require(list.isNotEmpty()) { "$where には 1 手以上が必要です" }
        return list.mapIndexed { i, e -> parseStep(e, "$where[$i]", scope) }
    }

    private fun parseStep(raw: Any?, where: String, scope: StepScope): ActionStep {
        val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
        m.keys.map { it.toString() }.firstOrNull { it !in KINDS && it != "when" }
            ?.let { error("$where: 未知のキーです: $it（使えるキー: ${(KINDS + "when").joinToString(", ")}）") }
        val kinds = KINDS.filter { m.containsKey(it) }
        require(kinds.size == 1) { "$where: 手の種類（${KINDS.joinToString(" / ")}）をちょうど 1 つ書きます" }
        val conditions = TransformDef.parseConditions(m["when"], "$where.when", indexNames = true)
        val kind = kinds.single()
        val body = m[kind] as? Map<*, *> ?: error("$where.$kind はobjectである必要があります")
        fun keys(vararg allowed: String) {
            body.keys.map { it.toString() }.firstOrNull { it !in SITE_KEYS && it !in allowed }
                ?.let { error("$where.$kind: 未知のキーです: $it（使えるキー: ${(SITE_KEYS + allowed).joinToString(", ")}）") }
        }
        fun site(): StepSite {
            val of = body["of"]?.toString()?.takeIf { it.isNotBlank() }
            val inDoc = ValueExpr.parseSelector(body["in"], "$where.$kind.in")
            if (scope == StepScope.METHOD) {
                require(of == null && inDoc == null) {
                    "$where.$kind: 型の操作では of / in を書けません（受け手の要素の中だけを、相対のパスで書き換えます。他の要素や文書に触る操作はアクションに書きます）"
                }
            }
            val text = body["path"]?.toString() ?: ""
            val path = if (text.isBlank() || text == ".") emptyList() else runCatching { StepPaths.parse(text) }
                .getOrElse { error("$where.$kind.path: パスとして読めません: $text${it.message?.let { m -> "（$m）" } ?: ""}") }
            return StepSite(of, inDoc, path)
        }
        fun template(key: String, required: Boolean): Template? {
            val v = body[key] ?: return if (required) error("$where.$kind.$key が必要です") else null
            return parseActionTemplate(v, "$where.$kind.$key")
        }
        return when (kind) {
            "set" -> { keys("value"); ActionStep.Set(site(), template("value", true)!!, conditions, where) }
            "delete" -> { keys(); ActionStep.Delete(site(), conditions, where) }
            "insert" -> {
                keys("params", "value")
                val params = template("params", false)
                val value = template("value", false)
                require((params != null) != (value != null)) { "$where.insert: params（要素の型の create へ渡す値）か value（要素そのもの）のどちらか一方を書きます" }
                ActionStep.Insert(site(), params, value, conditions, where)
            }
            "create" -> {
                require(scope == StepScope.ACTION) { "$where.create: 文書を作るのはアクションだけです（型の操作は受け手の要素の中だけを書き換えます）" }
                body.keys.map { it.toString() }.firstOrNull { it !in setOf("schema", "params", "id", "bind") }
                    ?.let { error("$where.create: 未知のキーです: $it（使えるキー: schema, params, id, bind）") }
                val schemaId = body["schema"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.create.schema（作る文書のスキーマ ID）が必要です")
                // 採番は {prefix, digits}。ID の項目は文書のスキーマが決めるので path は書かない
                val id = body["id"]?.let { raw ->
                    (raw as? Map<*, *>)?.keys?.map { it.toString() }?.firstOrNull { it !in setOf("prefix", "digits") }
                        ?.let { error("$where.create.id: 未知のキーです: $it（使えるキー: prefix, digits。ID の項目は文書のスキーマから決まります）") }
                    IdNumbering.parse(raw, "$where.create.id")
                }
                val bind = body["bind"]?.let { raw ->
                    raw.toString().takeIf { BIND.matches(it) }
                        ?: error("$where.create.bind: 束縛名は英字で始まる英数字（- _ 可）で書きます: $raw")
                }
                ActionStep.Create(schemaId, template("params", true)!!, conditions, where, id, bind)
            }
            "call" -> {
                require(scope == StepScope.ACTION) { "$where.call: 他の要素の操作を呼べるのはアクションだけです" }
                keys("method", "params")
                val s = site()
                require(s.path.isEmpty()) { "$where.call: path は書けません（of で要素を指します）" }
                val method = body["method"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.call.method（操作の名前）が必要です")
                require(method != MethodDef.CREATE) { "$where.call: create は呼べません（新しい要素は insert か create で作ります）" }
                ActionStep.Call(s, method, template("params", false) ?: Template.MapOf(emptyList()), conditions, where)
            }
            else -> {  // each
                val inner = body["do"] ?: error("$where.each.do（中の手）が必要です")
                if (body.containsKey("match")) {
                    require(scope == StepScope.ACTION) { "$where.each: 照合（match）で相手を集められるのはアクションだけです（型の操作では path で自分の配列を回します）" }
                    body.keys.map { it.toString() }.firstOrNull { it !in setOf("from", "match", "where", "also", "limit", "do") }
                        ?.let { error("$where.each: 未知のキーです: $it（使えるキー: from, match, where, also, limit, do）") }
                    val spec = QuerySpec.parse(body, "$where.each", ignoreKeys = setOf("from", "do")).let { s ->
                        if (body["limit"] == null) s.copy(limit = Int.MAX_VALUE) else s
                    }
                    require(spec.start.kind == QueryNodeKind.ENTITY) { "$where.each: match の先頭の node は kind: entity である必要があります（起点の要素に合わせます）" }
                    ActionStep.EachMatch(
                        body["from"]?.toString()?.takeIf { it.isNotBlank() }, spec,
                        parse(inner, "$where.each.do", scope), conditions, where,
                    )
                } else {
                    keys("do")
                    ActionStep.EachPath(site(), parse(inner, "$where.each.do", scope), conditions, where)
                }
            }
        }
    }

    /** 手の中で受け取った値として参照している名前（宣言の点検に使う）。 */
    fun paramNames(steps: List<ActionStep>): Set<String> {
        val out = LinkedHashSet<String>()
        fun conditions(list: List<TemplateCondition>) = out.addAll(list.namesRead(LocalNames()))
        fun walk(s: ActionStep) {
            conditions(s.conditions)
            when (s) {
                is ActionStep.Set -> { out += s.site.indexParams; out += s.value.paramNames() }
                is ActionStep.Insert -> { out += s.site.indexParams; s.params?.let { out += it.paramNames() }; s.value?.let { out += it.paramNames() } }
                is ActionStep.Delete -> out += s.site.indexParams
                is ActionStep.Create -> out += s.params.paramNames()
                is ActionStep.Call -> out += s.params.paramNames()
                is ActionStep.EachMatch -> s.steps.forEach(::walk)
                is ActionStep.EachPath -> { out += s.site.indexParams; s.steps.forEach(::walk) }
            }
        }
        steps.forEach(::walk)
        return out
    }

    /** 手のひな型の中の `$let` が付けた名前（操作が受け取る値の名前と重ならないことの検査に使う）。 */
    fun letNames(steps: List<ActionStep>): Set<String> {
        val out = LinkedHashSet<String>()
        fun walk(s: ActionStep) {
            when (s) {
                is ActionStep.Set -> out += s.value.letNames()
                is ActionStep.Insert -> listOfNotNull(s.params, s.value).forEach { out += it.letNames() }
                is ActionStep.Delete -> Unit
                is ActionStep.Create -> out += s.params.letNames()
                is ActionStep.Call -> out += s.params.letNames()
                is ActionStep.EachMatch -> s.steps.forEach(::walk)
                is ActionStep.EachPath -> s.steps.forEach(::walk)
            }
        }
        steps.forEach(::walk)
        return out
    }

    /** `$let` の名前が、操作が受け取る値の名前（declared）と重なっていれば、そのエラーの文。 */
    fun letNameConflict(names: Set<String>, declared: Set<String>, where: String): String? =
        names.firstOrNull { it in declared }?.let { "$where: \$let の名前「$it」は、操作が受け取る値（params）の名前と重なります。別の名前にします" }

    /** 手のひな型の中の、繰り返しの `$bind` が付けた名前（操作が受け取る値の名前と重ならないことの検査に使う）。 */
    fun loopBindNames(steps: List<ActionStep>): Set<String> {
        val out = LinkedHashSet<String>()
        fun walk(s: ActionStep) {
            when (s) {
                is ActionStep.Set -> out += s.value.loopBindNames()
                is ActionStep.Insert -> listOfNotNull(s.params, s.value).forEach { out += it.loopBindNames() }
                is ActionStep.Delete -> Unit
                is ActionStep.Create -> out += s.params.loopBindNames()
                is ActionStep.Call -> out += s.params.loopBindNames()
                is ActionStep.EachMatch -> s.steps.forEach(::walk)
                is ActionStep.EachPath -> s.steps.forEach(::walk)
            }
        }
        steps.forEach(::walk)
        return out
    }

    /**
     * 繰り返しの `$bind` の名前が、操作が受け取る値の名前（declared）と重なっていれば、そのエラーの文。同じ名前だと、`$名前` は受け取った値を、
     * `$of: 名前` は `$bind` の値を読む。値が渡されなかったときは `$名前` も `$bind` の値を読むので、宣言の検査で止める。
     */
    fun bindNameConflict(names: Set<String>, declared: Set<String>, where: String): String? =
        names.firstOrNull { it in declared }?.let { "$where: \$bind の名前「$it」は、操作が受け取る値（params）の名前と重なります。別の名前にします" }

    /**
     * 手の中で使っている束縛名（`of` / `from`。宣言の点検に使う）。中の each が付ける名前と、前の create が bind で付けた名前
     * （同じ並びの後の手と、その中の手で使える）は除く。
     */
    fun bindNames(steps: List<ActionStep>): Set<String> {
        val out = LinkedHashSet<String>()
        walkBinds(steps, emptySet(), out)
        return out
    }

    private fun walkBinds(steps: List<ActionStep>, outer: Set<String>, out: MutableSet<String>) {
        var declared = outer
        for (s in steps) {
            fun use(name: String?) { if (name != null && name !in declared) out += name }
            when (s) {
                is ActionStep.Set -> { use(s.site.of); s.value.bindNames().forEach(::use) }
                is ActionStep.Insert -> { use(s.site.of); listOfNotNull(s.params, s.value).flatMap { it.bindNames() }.forEach(::use) }
                is ActionStep.Delete -> use(s.site.of)
                is ActionStep.Create -> s.params.bindNames().forEach(::use)
                is ActionStep.Call -> { use(s.site.of); s.params.bindNames().forEach(::use) }
                is ActionStep.EachMatch -> { use(s.from); walkBinds(s.steps, declared + s.spec.binds, out) }
                is ActionStep.EachPath -> { use(s.site.of); walkBinds(s.steps, declared, out) }
            }
            s.conditions.forEach { c -> c.alternatives.forEach { t -> use(t.site.of) } }
            if (s is ActionStep.Create && s.bind != null) declared = declared + s.bind
        }
    }

    /**
     * create の bind が、そこで既に使える名前（受け手・照合の束縛・前の create の bind）と重ならないこと。重なれば誤りの文。
     * outer はアクションの受け手の束縛名。
     */
    fun createBindConflict(steps: List<ActionStep>, outer: Set<String>): String? {
        var declared = outer
        for (s in steps) {
            val inner = when (s) {
                is ActionStep.EachMatch -> createBindConflict(s.steps, declared + s.spec.binds)
                is ActionStep.EachPath -> createBindConflict(s.steps, declared)
                else -> null
            }
            if (inner != null) return inner
            if (s is ActionStep.Create && s.bind != null) {
                if (s.bind in declared || s.bind == MethodDef.SELF) return "${s.origin}.create.bind: 束縛名「${s.bind}」は既に使われています（受け手・照合の束縛・前の create と別の名前にします）"
                declared = declared + s.bind
            }
        }
        return null
    }
}

/**
 * その場所で読めるローカルな名前（`$of: 名前`・`$名前`・`[$名前]` で読む）: 規則が受け取る値（with）・繰り返しの `$bind`・`$let`。
 * どこで付けた名前かを持つ（`$let` の名前は、ほかの名前と重ねられない。エラーの文面にも使う）。
 */
internal data class LocalNames(val origins: Map<String, Origin> = emptyMap()) {
    enum class Origin(val label: String) { WITH("規則が受け取る値（with）の名前"), BIND("外側の \$bind の名前"), LET("外側の \$let の名前") }

    operator fun contains(name: String): Boolean = name in origins
    val names: Set<String> get() = origins.keys

    /** 繰り返しの `$bind`（無ければそのまま）。同名は内側が優先する。 */
    fun bound(name: String?): LocalNames = if (name == null) this else LocalNames(origins + (name to Origin.BIND))
    fun let(name: String): LocalNames = LocalNames(origins + (name to Origin.LET))

    companion object {
        fun received(with: Collection<String>): LocalNames = LocalNames(with.associateWith { Origin.WITH })
    }
}

/**
 * ひな型と、その中に書かれたひな型を、書いた順にすべて訪ねる（条件の比較値は訪ねない）。訪ねる先には、その場所で読めるローカルな名前を渡す
 * （`$bind` は繰り返す中身、`$let` は後の値と本体。繰り返しの略記の `$with` は、繰り返しを書いた場所の名前＝outer）。
 */
internal fun Template.forEachNested(local: LocalNames = LocalNames(), outer: LocalNames = local, visit: (Template, LocalNames) -> Unit) {
    visit(this, local)
    fun Template.inner() = forEachNested(local, local, visit)
    when (this) {
        is Template.Literal, is Template.Param, is Template.Copy, is Template.ValueOf -> Unit
        // ビューの受け取る値（$params）は、$view を書いた場所で組み立てる
        is Template.ViewRows -> params.forEach { it.second.inner() }
        is Template.MapOf -> entries.forEach { it.second.inner() }
        is Template.ListOf -> items.forEach { it.inner() }
        is Template.Format -> with.forEach { it.second.inner() }
        is Template.MapValue -> input.inner()
        is Template.First -> options.forEach { it.inner() }
        is Template.DateOf -> input.inner()
        is Template.NumberOf -> input.inner()
        is Template.TrimOf -> input.inner()
        is Template.CaseOf -> input.inner()
        is Template.Each -> { rows?.inner(); body.forEachNested(local.bound(bind), local, visit) }
        is Template.Zip -> body.forEachNested(local, local, visit)
        is Template.Apply -> with.forEach { it.second.forEachNested(if (this.outer) outer else local, visit = visit) }
        is Template.Concat -> parts.forEach { it.inner() }
        is Template.Group -> { input.inner(); by.inner(); body.forEachNested(local.bound(bind), local, visit) }
        is Template.EntriesOf -> input.inner()
        is Template.Compose -> input.inner()
        is Template.SchemaModel -> input.inner()
        is Template.Validate -> input.inner()
        is Template.FieldIssues -> input.inner()
        is Template.Fail -> input.inner()
        is Template.Let -> {
            var scope = local
            for ((name, value) in bindings) {
                value.forEachNested(scope, scope, visit)
                scope = scope.let(name)
            }
            body.forEachNested(scope, scope, visit)
        }
        is Template.Guarded -> inner.inner()
    }
}

/** ひな型 1 つ（中は見ない）が読み出しのパスに書いた `[$名前]` の名前。 */
internal fun Template.indexNames(): List<String> {
    fun names(site: TemplateSite) = site.path.filterIsInstance<ParamIndex>().map { it.name }
    return when (this) {
        is Template.Copy -> names(site)
        is Template.Format -> names(site)
        is Template.Each -> names(site)
        is Template.Zip -> sites.flatMap { names(it.second) }
        is Template.Apply -> names(site)
        else -> emptyList()
    }
}

/**
 * 条件が名前で読む値（比べる値の `$名前`・`path: $名前`・パスの `[$名前]`）のうち、受け取った値として宣言が要る名前
 * （操作の宣言の検査に使う）。その場所で読めるローカルな名前は除く。繰り返しの名前は、`path: $名前` とパスの `[$名前]` でだけ除く
 * （比べる値に書いた繰り返しの名前は、今までどおり宣言が要る）。
 */
internal fun List<TemplateCondition>.namesRead(local: LocalNames): Set<String> {
    val out = LinkedHashSet<String>()
    forEach { c ->
        c.alternatives.forEach { test ->
            out += test.operands.filterIsInstance<Template.Param>().map { it.name }
            val places = listOfNotNull(test.param) + test.site.path.filterIsInstance<ParamIndex>().map { it.name } +
                test.operands.filterIsInstance<Template.Copy>().flatMap { it.indexNames() }
            out += places.filter { it !in TransformDef.LOOP_NAMES }
        }
    }
    return out.filterTo(LinkedHashSet()) { it !in local }
}

/**
 * ひな型の中の、受け取った値への参照の名前（`$名前`・パスの `[$名前]`・条件が名前で読む値）。繰り返しの名前（key・index・position）と、
 * その場所で読めるローカルな名前（`$bind`・`$let`）は、受け取った値ではないので除く。
 */
internal fun Template.paramNames(): Set<String> {
    val out = LinkedHashSet<String>()
    forEachNested { t, local ->
        fun use(name: String) { if (name !in TransformDef.LOOP_NAMES && name !in local) out += name }
        when (t) {
            is Template.Param -> use(t.name)
            is Template.Guarded -> out += t.conditions.namesRead(local)
            else -> Unit
        }
        t.indexNames().forEach(::use)
    }
    return out
}

/** ひな型の中の `$let` が付けた名前（操作が受け取る値の名前と重ならないことの検査に使う）。 */
internal fun Template.letNames(): Set<String> {
    val out = LinkedHashSet<String>()
    forEachNested { t, _ -> if (t is Template.Let) out += t.bindings.map { it.first } }
    return out
}

/** ひな型の中の、繰り返しの `$bind`（`$each`・`$eachEntry`・`$group`）が付けた名前（操作が受け取る値の名前と重ならないことの検査に使う）。 */
internal fun Template.loopBindNames(): Set<String> {
    val out = LinkedHashSet<String>()
    forEachNested { t, _ ->
        when (t) {
            is Template.Each -> t.bind?.let { out += it }
            is Template.Group -> t.bind?.let { out += it }
            else -> Unit
        }
    }
    return out
}

/**
 * `$let` の名前が、その場所で既に読める名前と重ならないこと（変換定義と操作のひな型が共有する検査）。taken は、ローカルな名前のほかに
 * 使われている名前 → 何の名前か（予約名・受け取る値・クエリの束縛名など。無ければ null）。`$let` の本体の中の `$bind` が、`$let` の名前と
 * 同じ場合もエラーにする（`$bind` どうし・`$bind` と with の重なりは、内側が優先する）。label は、エラーの文面の頭（場所と規則名）。
 * bindTaken は、繰り返しの `$bind` の名前と重ねられない名前 → 何の名前か（変換が受け取る値。無ければ null）。
 */
internal fun Template.requireLetNames(
    label: String, start: LocalNames = LocalNames(), bindTaken: (String) -> String? = { null }, taken: (String) -> String? = { null },
) {
    forEachNested(start) { t, local ->
        when (t) {
            is Template.Let -> {
                var scope = local
                for ((name, _) in t.bindings) {
                    val clash = taken(name) ?: scope.origins[name]?.label
                    if (clash != null) error("$label\$let の名前「$name」は、${clash}と重なります。別の名前にします")
                    scope = scope.let(name)
                }
            }
            is Template.Each -> requireBindFree(t.bind, local, label, bindTaken)
            is Template.Group -> requireBindFree(t.bind, local, label, bindTaken)
            else -> Unit
        }
    }
}

private fun requireBindFree(bind: String?, local: LocalNames, label: String, taken: (String) -> String?) {
    if (bind == null) return
    val clash = taken(bind) ?: "外側の \$let の名前".takeIf { local.origins[bind] == LocalNames.Origin.LET }
    if (clash != null) error("$label\$bind の名前「$bind」は、${clash}と重なります。別の名前にします")
}

/**
 * 操作のひな型（手の値・初期値・採番の接頭辞・型の create の build・遷移の記録の値）を読む。`$fail` は書けない
 * （変換定義を止める語。操作を拒否する条件は require が持つ）。条件つきの `$fail` は、条件が成り立つ入力が届くまで評価されないので、
 * 届いたときではなく読み取りの段階で止める。`$let` の名前は、繰り返しの名前・対象エンティティ（self）・外側のローカルな名前と重ねられない
 * （操作が受け取る値の名前と、`$let`・`$bind` の名前の重なりは、宣言を読む側が [letNames]・[loopBindNames] で調べる）。
 */
internal fun parseActionTemplate(raw: Any?, where: String): Template = TransformDef.parseTemplate(raw, where).also { template ->
    template.forEachNested { it, _ ->
        if (it is Template.Fail) error("$where: 操作のひな型では \$fail を使えません（変換定義の build・rules・checks で使います。操作を拒否する条件は require に書きます）")
    }
    template.requireLetNames("$where: ") { name ->
        when (name) {
            in TransformDef.LOOP_NAMES -> "繰り返しの中で使う名前（予約名）"
            MethodDef.SELF -> "対象エンティティの名前（予約名）"
            else -> null
        }
    }
}

/** 配列の追加の決まり（配列の項目の `methods.insert`）: 採番と、同じ明細の見分け。skill の取り込みの `target.id` / `target.key` と同じ綴り。 */
data class InsertRule(val id: IdNumbering?, val key: List<YPath>, val origin: String) {
    companion object {
        fun parse(raw: Any?, where: String): InsertRule {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("id", "key", "label", "description") }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: id, key, label, description）") }
            val id = m["id"]?.let { IdNumbering.parse(it, "$where.id") }
            val key = when (val k = m["key"]) {
                null -> emptyList()
                is List<*> -> k.map { parseYPath(it.toString()) }
                else -> listOf(parseYPath(k.toString()))
            }
            return InsertRule(id, key, where)
        }
    }
}

/**
 * 採番: 要素の ID の項目（path）が空なら、接頭辞（要素で埋めるひな型）＋連番（digits 桁）を付ける。
 * prefixRaw は接頭辞の書かれたままの形（業務モデルの項が、設計書へ採番の決まりを写すため）。
 */
data class IdNumbering(val path: YPath, val prefix: Template, val digits: Int, val prefixRaw: Any? = null) {
    companion object {
        fun parse(raw: Any?, where: String): IdNumbering {
            val m = raw as? Map<*, *> ?: error("$where は {path, prefix, digits} のobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("path", "prefix", "digits") }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: path, prefix, digits）") }
            val path = m["path"]?.toString()?.takeIf { it.isNotBlank() }?.let { parseYPath(it) } ?: listOf("id")
            val prefix = parseActionTemplate(m["prefix"] ?: error("$where.prefix（接頭辞）が必要です"), "$where.prefix")
            val digits = (m["digits"] as? Number)?.toInt() ?: 3
            require(digits in 1..9) { "$where.digits は 1〜9 です: $digits" }
            return IdNumbering(path, prefix, digits, m["prefix"])
        }
    }
}

/**
 * 型の操作 1 つ。create は builds（定義側 → 使う側の順に重ねる）、それ以外は steps。
 * 使う側（`type: 名前` で項目を足した型）は定義側の操作を引き継ぎ、同じ名前を書けば置き換える。create だけは重ねる。
 */
data class MethodDef(
    val name: String,
    val label: String?,
    val description: String?,
    val params: List<FieldDef>,
    /** create の中身のひな型（定義側から順）。無ければ必須の初期値＋受け取った値。 */
    val builds: List<Template> = emptyList(),
    val steps: List<ActionStep> = emptyList(),
    val origin: String,
) {
    val isCreate: Boolean get() = name == CREATE
    val displayName: String get() = label ?: name

    companion object {
        const val CREATE = "create"
        private val RESERVED_ELSEWHERE = setOf("insert", "delete", "rename", "merge")
        private val NAME = Regex("""[A-Za-z][A-Za-z0-9_-]*""")

        /** object の `methods`（名前 → 定義）。 */
        fun parseObjectMethods(raw: Any?, where: String, definitionScope: String): List<MethodDef> {
            val m = raw as? Map<*, *> ?: error("$where はobject（操作の名前 → 定義）である必要があります")
            return m.entries.map { (k, v) ->
                val name = k.toString()
                require(NAME.matches(name)) { "$where: 操作の名前は英字で始まる英数字（- _ 可）で書きます: $name" }
                require(name !in RESERVED_ELSEWHERE) {
                    when (name) {
                        "insert" -> "$where.insert: insert は配列の項目の methods に書きます（追加のときの採番と同じ明細の見分け）"
                        else -> "$where.$name: $name は組込みの操作で、定義し直せません"
                    }
                }
                parseOne(name, v, "$where.$name", definitionScope)
            }
        }

        /** 配列の `methods`（insert だけ）。 */
        fun parseArrayMethods(raw: Any?, where: String): InsertRule {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it != "insert" }
                ?.let { error("$where: 配列の項目に書ける操作は insert だけです: $it") }
            return InsertRule.parse(m["insert"] ?: error("$where.insert が必要です"), "$where.insert")
        }

        private fun parseOne(name: String, raw: Any?, where: String, definitionScope: String): MethodDef {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            val allowed = setOf("label", "description", "params") + (if (name == CREATE) setOf("build") else setOf("do"))
            m.keys.map { it.toString() }.firstOrNull { it !in allowed }?.let { k ->
                error(
                    when {
                        name == CREATE && k == "do" -> "$where: create は build（新しい要素の中身のひな型）で書きます（do は書けません）"
                        name != CREATE && k == "build" -> "$where: build は create にだけ書けます（他の操作は do に手を並べます）"
                        else -> "$where: 未知のキーです: $k（使えるキー: ${allowed.joinToString(", ")}）"
                    }
                )
            }
            val params = ActionParams.parse(m["params"], "$where.params", definitionScope)
            val declared = params.mapNotNull { it.key }.toSet()
            val builds = if (name == CREATE) listOfNotNull(m["build"]?.let { parseActionTemplate(it, "$where.build") }) else emptyList()
            val steps = if (name == CREATE) emptyList() else ActionSteps.parse(m["do"] ?: error("$where.do（手の並び）が必要です"), "$where.do", StepScope.METHOD)
            val used = (builds.flatMap { it.paramNames() } + ActionSteps.paramNames(steps)).toSet()
            used.firstOrNull { it !in declared }?.let { error("$where: 受け取る値「\$$it」が params に宣言されていません") }
            ActionSteps.letNameConflict((builds.flatMap { it.letNames() } + ActionSteps.letNames(steps)).toSet(), declared, where)?.let { error(it) }
            ActionSteps.bindNameConflict((builds.flatMap { it.loopBindNames() } + ActionSteps.loopBindNames(steps)).toSet(), declared, where)?.let { error(it) }
            (builds.flatMap { it.bindNames() } + ActionSteps.bindNames(steps)).firstOrNull { it != SELF }
                ?.let { error("$where: 型の操作で指せる要素は受け手（$SELF）だけです: $it") }
            return MethodDef(
                name = name,
                label = m["label"]?.toString()?.takeIf { it.isNotBlank() },
                description = m["description"]?.toString()?.takeIf { it.isNotBlank() },
                params = params,
                builds = builds,
                steps = steps,
                origin = where,
            )
        }

        /** 受け手の束縛名。 */
        const val SELF = "self"

        /** 配列の追加の採番の接頭辞で、ID を持つ最も近い外側の要素の束縛名（`$of: owner`。配列を持つ要素は `$of: self`）。 */
        const val OWNER = "owner"

        /** 使う側の操作を定義側の上に重ねる: 同じ名前は置き換え、create は build を重ね params は同じキーを置き換えて足す。 */
        fun merge(def: List<MethodDef>, use: List<MethodDef>): List<MethodDef> {
            if (use.isEmpty()) return def
            if (def.isEmpty()) return use
            val out = def.toMutableList()
            for (u in use) {
                val i = out.indexOfFirst { it.name == u.name }
                if (i < 0) { out += u; continue }
                out[i] = if (u.isCreate) {
                    val d = out[i]
                    u.copy(
                        params = d.params.map { p -> u.params.firstOrNull { it.key == p.key } ?: p } + u.params.filter { p -> d.params.none { it.key == p.key } },
                        builds = d.builds + u.builds,
                        label = u.label ?: d.label,
                        description = u.description ?: d.description,
                    )
                } else u
            }
            return out
        }
    }
}

/** 受け取る値（パラメータ）の宣言: 項目の定義そのまま。名前は `$名前` で参照できる形（英字で始まる英数字）。 */
object ActionParams {
    private val NAME = Regex("""[A-Za-z][A-Za-z0-9_]*""")

    fun parse(raw: Any?, where: String, definitionScope: String): List<FieldDef> {
        val list = when (raw) {
            null -> return emptyList()
            is List<*> -> raw
            else -> error("$where は項目の定義の配列である必要があります")
        }
        val params = list.mapIndexed { i, e ->
            val m = e as? Map<*, *> ?: error("$where[$i] はobjectである必要があります")
            val key = m["key"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where[$i].key（受け取る値の名前）が必要です")
            require(NAME.matches(key)) { "$where[$i].key: 名前は英字で始まる英数字で書きます（\$名前 で参照するため）: $key" }
            require(key !in TransformDef.LOOP_NAMES) { "$where[$i].key: $key は繰り返しの中で使う名前のため、宣言できません" }
            SchemaTreeParser.parseField(m, key, definitionScope)
        }
        params.groupBy { it.key }.filterValues { it.size > 1 }.keys.firstOrNull()?.let { error("$where: 名前「$it」が重複しています") }
        return params
    }
}

/** アクションの受け手: エンティティ型の要素か、スキーマの文書。bind は手の中でその要素を指す名前。 */
data class ActionTarget(val entity: String?, val schema: String?, val bind: String) {
    companion object {
        fun parse(raw: Any?, where: String): ActionTarget {
            val m = raw as? Map<*, *> ?: error("$where は {entity | schema, bind} のobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in setOf("entity", "schema", "bind") }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: entity, schema, bind）") }
            val entity = m["entity"]?.toString()?.takeIf { it.isNotBlank() }
            val schema = m["schema"]?.toString()?.takeIf { it.isNotBlank() }
            require((entity != null) != (schema != null)) { "$where: entity（エンティティ型）か schema（文書のスキーマ）のどちらか一方を書きます" }
            val bind = m["bind"]?.toString()?.takeIf { it.isNotBlank() } ?: MethodDef.SELF
            return ActionTarget(entity, schema, bind)
        }
    }
}

/**
 * 前提 1 件: 検査と同じ書き方（match ＋ expect / count / check ＋ message）。受け取った値（`$名前`）を差し込んでから
 * 検査の形に読むため、原文のまま持つ。定義の段階では仮の値で形だけ確かめる。
 */
data class ActionRequire(val raw: Map<String, Any?>, val origin: String, val referenced: Set<String> = emptySet()) {
    /**
     * 前提の名前（`id`。書かなければ null）。操作の中で 1 つで、断りの種類を指す名前になる（設計書のエラー定義・
     * メッセージのキー `操作ID.前提ID`）。判定には使わない。
     */
    val id: String? get() = raw["id"]?.toString()?.takeIf { it.isNotBlank() }

    /** 受け取った値を差し込んだ検査。使っている値が無ければ（省かれた任意の値）誤り——黙って絞り込みが外れるのを防ぐ。 */
    fun rule(values: Map<String, Any?>): ConstraintRule {
        referenced.firstOrNull { values[it] == null }
            ?.let { error("前提（$origin）は受け取る値「\$$it」を使いますが、値がありません（この前提を使う操作では、その値を必ず渡します）") }
        val substituted = CheckLibrary.substitute(raw, values) as? Map<*, *> ?: error("$origin はobjectである必要があります")
        return ConstraintRule.parse(substituted, origin)
    }

    /**
     * ダッシュボードの共有の入力（空＝絞らない）向け: optional の名前のうち値が無い（空の）ものを使う条件（where / check の項目）を
     * 外してから差し込む。外した結果 expect / count / check / forAll が残らなければ「条件なし」（null）。match などに残った参照は
     * rule と同じく誤り（黙って外れない）。
     */
    fun ruleOrNull(values: Map<String, Any?>, optional: Set<String>): ConstraintRule? {
        val given = values.filterValues { isGiven(it) }
        val missing = optional.filter { it !in given }.toSet()
        val pruned = prune(raw, missing)
        if (RULE_KEYS.none { pruned.containsKey(it) }) return null
        return ActionRequire(pruned, origin, referencedNames(pruned)).rule(given)
    }

    companion object {
        private val PARAM = Regex("""\$([A-Za-z][A-Za-z0-9_]*)""")
        private val REQUIRE_ID = Regex("""[A-Za-z][A-Za-z0-9_-]*""")
        private val RULE_KEYS = setOf("expect", "count", "check", "forAll")

        /** 値が与えられているか（null・空文字・空の並びは「無い」＝絞らない）。 */
        fun isGiven(value: Any?): Boolean = when (value) {
            null -> false
            is Collection<*> -> value.isNotEmpty()
            else -> value.toString().isNotBlank()
        }

        /** 原文の中で参照している受け取る値の名前（`$$` は文字）。ビューの params の点検にも使う。 */
        fun referencedNames(raw: Any?): Set<String> = referencedIn(raw)

        /** 値の無い名前（missing）を使う条件（where / check の項目）を外す。項目が無くなった鍵は消す（空＝絞らない）。 */
        fun prune(raw: Map<String, Any?>, missing: Set<String>): Map<String, Any?> {
            if (missing.isEmpty()) return raw
            val out = LinkedHashMap<String, Any?>()
            for ((k, v) in raw) {
                if ((k == "where" || k == "check") && v is List<*>) {
                    val kept = v.filter { item -> referencedIn(item).none { it in missing } }
                    if (kept.isNotEmpty()) out[k] = kept
                } else out[k] = v
            }
            return out
        }

        /** 原文の中で参照している受け取る値の名前（`$$` は文字）。 */
        private fun referencedIn(raw: Any?): Set<String> = when (raw) {
            is Map<*, *> -> raw.values.flatMap { referencedIn(it) }.toSet()
            is List<*> -> raw.flatMap { referencedIn(it) }.toSet()
            is String -> PARAM.findAll(raw.replace("\$\$", "")).map { it.groupValues[1] }.toSet()
            else -> emptySet()
        }

        fun parse(raw: Any?, where: String, params: Set<String>, hasStart: Boolean): ActionRequire {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            val map = m.entries.associate { it.key.toString() to it.value }
            m.keys.map { it.toString() }.firstOrNull { it in setOf("responses", "reportAt", "status", "fixSite", "level", "levelFrom", "activeFrom") }
                ?.let { error("$where: 前提に $it は書けません（前提は実行できるかを決めるだけで、指摘は出しません）") }
            val referenced = referencedIn(map)
            referenced.firstOrNull { it !in params }?.let { error("$where: 受け取る値「\$$it」が params に宣言されていません") }
            map["id"]?.let { id ->
                require(id is String && REQUIRE_ID.matches(id)) { "$where.id: 前提の ID は英字で始まる英数字（- _ 可）で書きます: $id" }
            }
            val require = ActionRequire(map, where, referenced)
            // 形の点検: 受け取る値に仮の値を入れて、検査として読めること
            val rule = require.rule(params.associateWith { "X" })
            if (!hasStart) {
                require(rule.check.isEmpty() && rule.forAll == null) {
                    "$where: 受け手（on）の無いアクションの前提に書けるのは expect / count だけです（check / forAll は起点の要素が要ります）"
                }
            }
            return require
        }
    }
}

/**
 * アクションが従う Lifecycle（`lifecycle: ID` か `{id, history}`）。書いた操作は、状態の前提・状態の値の書き込み・
 * 遷移の記録の行を、その Lifecycle の遷移（`by: {action: この操作}`）から作る（ADR-0029）。history は記録の行に足す・
 * 上書きする値のひな型（例 `{date: $date, note: $reason}`）。
 */
data class ActionLifecycle(val id: String, val history: Template? = null) {
    companion object {
        fun parse(raw: Any?, where: String): ActionLifecycle = when (raw) {
            is String -> ActionLifecycle(raw.takeIf { it.isNotBlank() } ?: error("$where は Lifecycle の ID です"))
            is Map<*, *> -> {
                raw.keys.map { it.toString() }.firstOrNull { it !in setOf("id", "history") }
                    ?.let { error("$where: 未知のキーです: $it（使えるキー: id, history）") }
                val id = raw["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.id（Lifecycle の ID）が必要です")
                val history = raw["history"]?.let { h ->
                    require(h is Map<*, *>) { "$where.history は記録の行に足す値の object です" }
                    parseActionTemplate(h, "$where.history")
                }
                ActionLifecycle(id, history)
            }
            else -> error("$where は Lifecycle の ID か {id, history} です")
        }
    }
}

/** 横断の操作 1 件。 */
data class ActionDef(
    val id: String,
    val label: String?,
    val description: String?,
    val target: ActionTarget?,
    val params: List<FieldDef>,
    val require: List<ActionRequire>,
    val steps: List<ActionStep>,
    val origin: String,
    val input: ActionInput? = null,
    /** 従う Lifecycle（書けば、状態の前提・書き込み・記録の行を Lifecycle の遷移から作る）。 */
    val lifecycle: ActionLifecycle? = null,
) {
    val displayName: String get() = label ?: id

    companion object {
        private val KEYS = setOf("id", "label", "description", "target", "params", "require", "do", "input", "lifecycle")
        private val ID = Regex("""[A-Za-z][A-Za-z0-9_-]*""")

        fun parse(raw: Any?, where: String, definitionScope: String): ActionDef {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in KEYS }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: ${KEYS.joinToString(", ")}）") }
            val id = m["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.id（操作の ID）が必要です")
            require(ID.matches(id)) { "$where.id: ID は英字で始まる英数字（- _ 可）で書きます: $id" }
            val target = m["target"]?.let { ActionTarget.parse(it, "$where.target") }
            val params = ActionParams.parse(m["params"], "$where.params", definitionScope)
            val declared = params.mapNotNull { it.key }.toSet()
            val require = when (val r = m["require"]) {
                null -> emptyList()
                is List<*> -> r.mapIndexed { i, e -> ActionRequire.parse(e, "$where.require[$i]", declared, hasStart = target?.entity != null) }
                else -> error("$where.require は前提の配列である必要があります")
            }
            require.mapNotNull { it.id }.groupBy { it }.filterValues { it.size > 1 }.keys.firstOrNull()
                ?.let { error("$where.require: 前提の ID「$it」が重複しています（操作の中で 1 つにします）") }
            val lifecycle = m["lifecycle"]?.let { ActionLifecycle.parse(it, "$where.lifecycle") }
            // Lifecycle を書いた操作は、状態の書き込みと記録を Lifecycle から作るので、手が無くてもよい
            val steps = m["do"]?.let { ActionSteps.parse(it, "$where.do", StepScope.ACTION) }
                ?: if (lifecycle != null) emptyList() else error("$where.do（手の並び）が必要です")
            (ActionSteps.paramNames(steps) + lifecycle?.history?.paramNames().orEmpty()).firstOrNull { it !in declared }
                ?.let { error("$where: 受け取る値「\$$it」が params に宣言されていません") }
            ActionSteps.letNameConflict(ActionSteps.letNames(steps) + lifecycle?.history?.letNames().orEmpty(), declared, where)?.let { error(it) }
            ActionSteps.bindNameConflict(ActionSteps.loopBindNames(steps) + lifecycle?.history?.loopBindNames().orEmpty(), declared, where)?.let { error(it) }
            lifecycle?.history?.bindNames()?.firstOrNull { it != (target?.bind ?: MethodDef.SELF) }
                ?.let { error("$where.lifecycle.history: 指せる要素は受け手（${target?.bind ?: MethodDef.SELF}）だけです: $it") }
            val binds = setOfNotNull(target?.bind)
            ActionSteps.createBindConflict(steps, binds)?.let { error(it) }
            ActionSteps.bindNames(steps).firstOrNull { it !in binds }
                ?.let { error("$where: 束縛名「$it」は宣言されていません（受け手は target の bind、照合で付けた名前は each の中だけ、create の bind はその後の手で使えます）") }
            return ActionDef(
                id = id,
                label = m["label"]?.toString()?.takeIf { it.isNotBlank() },
                description = m["description"]?.toString()?.takeIf { it.isNotBlank() },
                target = target,
                params = params,
                require = require,
                steps = steps,
                origin = where,
                input = ActionInput.parse(m["input"], params, target?.bind, "$where.input"),
                lifecycle = lifecycle,
            )
        }
    }
}
