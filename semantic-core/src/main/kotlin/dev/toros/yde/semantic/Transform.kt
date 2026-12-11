package dev.toros.yde.semantic

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.getAt
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.model.scalarText
import dev.toros.yde.semantic.schema.DerivationSelector
import dev.toros.yde.semantic.schema.NameCase
import dev.toros.yde.semantic.schema.ParamIndex
import dev.toros.yde.semantic.schema.Projection
import dev.toros.yde.semantic.schema.QueryNodeKind
import dev.toros.yde.semantic.schema.StepPaths
import dev.toros.yde.semantic.schema.Template
import dev.toros.yde.semantic.schema.TemplateCondition
import dev.toros.yde.semantic.schema.TemplateSite
import dev.toros.yde.semantic.schema.TemplateTest
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.semantic.schema.ValueKind
import dev.toros.yde.semantic.schema.ValueExpr
import dev.toros.yde.yaml.YamlIO
import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.IdentityHashMap
import java.util.Locale

/** 出力の場所（output）の値が、入力のどの文書のどの場所から来たか（TF-06。document が null＝呼び出し側が文書を告げなかった入力）。 */
data class TransformOrigin(val output: YPath, val document: DocumentId?, val path: YPath)

/**
 * ビューの行（`$view`）の供給元: ビュー ID と受け取る値（`$params`。名前 → 文字。null は値が無い＝その値で絞らない）→ 行の配列（無ければ null）。
 * 供給元は、ビューの params に無い名前を誤りにし、値のある名前だけをビューへ渡す（`VirtualViews.bindParams`）。
 */
typealias ViewRowsSource = (view: String, params: Map<String, String?>) -> YNode?

/** 変換の結果: 組み立てた項（何も得られなければ null）と、値の出どころ。 */
class TransformResult(val term: YNode?, val origins: List<TransformOrigin>, val query: SemanticQueryResult? = null)

/**
 * `$fail` に文面が届いた（変換の定義が、入力エラーとして変換を止めた）。messages は文面（1 件以上・同じ文面は 1 件）。
 * 例外の文面は、文面を改行でつないだもの（前置きを付けない）。入口は、ほかの変換の失敗と同じく、その入口のエラーとして報告する。
 * 文面を 1 件ずつ報告する入口（生成・段の規則とオーバーライド）は messages を読む。
 */
class TransformFailure(val messages: List<String>) : IllegalStateException(messages.joinToString("\n"))

/**
 * 条件の比べる値（ローカルな名前 `$名前`・場所の値 `{$copy: パス, $of: 名前}`）に、比べられない値が届いたときの扱い。
 * 比べられない値は、値 1 つと比べる条件（`equals` ほか）の配列・マップと、値の配列を受け取る条件（`oneOf`・`includesAny`）の
 * マップ・配列の中の配列やマップ。届くかどうかは、定義だけでなく、読んだ文書の値で決まる。扱いを決めるのはここの 1 か所で、
 * 入口は、エラーを利用者に表示できるかどうかで選ぶ（入口に、配列・マップの判定を書かない）。
 */
enum class ConditionOperands {
    /**
     * 定義のエラー（例外）にする。呼び出し側が、定義のエラーとして利用者に表示する入口で使う
     * （変換定義を評価する入口＝[SemanticTransform.run]・[SemanticTransform.runAt] と、ひな型を組み立てる入口＝[SemanticTransform.build] は、
     * いつもこれ。黙って「成り立たない」にすると、`$fail` の前の条件や、書き込む手の条件で、違反が通る。UX-399）。
     */
    STRICT,

    /**
     * その比べる値を「決められない」として扱う（条件も、その `not` も成り立たない。値の配列の中の比べられない要素は、その要素だけ）。
     * エラーを出す場所が無く、描画の途中で評価する入口で使う（レンズの絞り込み）。
     */
    LENIENT,
}

/**
 * 「YAML から YAML への変換」の評価器（P27 段C。計算体系の6つ目の体系「組み立て」＝CORE-CALCULUS §26）。宣言は schema.TransformDef。
 * - 純粋で決定的: 入力を書き換えず、同じ入力と定義からは同じ出力になる。出力は新しい項で、入力の部分木は写し（コメントと表記は持ち込まない）
 * - 値が得られない指示は「無い」（null）になり、マップのキーごと出力から落ちる・配列の要素なら飛ばされる
 * - 規則を当てること（`$apply`）は、必ず終わる: 同じ規則を同じ場所に当てている最中に、もう一度同じ規則を同じ場所に当てると定義エラー
 *   （入力の場所は有限なので、入れ子の深さは「規則の数 × 場所の数」を超えない。CORE-CALCULUS §19 の「止まらない計算を入れない」を守る形）
 * - クエリで選んだ束縛の値は、文書の指定（`$in`）に合う出現のうち、定義した側を優先して1つから読む（値の式と同じ決定的な選び方。CALC-19）
 * - 値の条件・文字のひな型・辞書での置き換えは、既存の共有部品（SemanticExpression.test / isEmpty・Projection）を使う
 * - `$fail` は、文面が届いたら [TransformFailure] で変換を止める（変換定義を評価する入口で使える。ひな型だけを評価する [build] では使えない）
 */
object SemanticTransform {

    /** ビューの行の供給元が無い入口（`$view` は「ビューの行を受け取れません」のエラー）。 */
    val NO_VIEW_ROWS: ViewRowsSource = { _, _ -> null }

    /** 呼び出し側が渡した項1つを変換する（定義に from を書かない変換。例: 構造のスキーマの導出）。 */
    fun run(
        def: TransformDef,
        input: YNode,
        document: DocumentId? = null,
        params: Map<String, Any?> = emptyMap(),
        /** ビューの行（`$view`。レポート）の供給元: ビュー ID と受け取る値 → 行の配列（無ければ null）。 */
        views: ViewRowsSource = NO_VIEW_ROWS,
        /**
         * 入力が並びの 1 件のとき、その番号（`$index`＝0 始まり・`$position`＝1 始まり）。skill の取り込みが行ごとに渡す。
         * 名前は繰り返しの中と同じ（LOOP_NAMES）で、params には宣言しない。
         */
        loop: Map<String, Any?> = emptyMap(),
        /** 組み立てたスキーマからモデルを作る供給元（生成が渡す）。未提供の入口では使用を拒否する。 */
        schemaModel: ((YNode) -> YNode)? = null,
        schemaUses: ((YNode) -> YNode)? = null,
        validate: ((YNode) -> YNode)? = null,
        /** 項目の定義 1 つを検査して、違反の文面の配列を返す供給元（`$fieldIssues`。生成が渡す）。未提供の入口では使用を拒否する。 */
        fieldIssues: ((YNode) -> YNode)? = null,
    ): TransformResult {
        require(def.from == null) { "変換「${def.id}」はクエリで入力を選ぶ定義です（from.match）。索引を渡して実行してください" }
        loop.keys.firstOrNull { it !in TransformDef.LOOP_NAMES }?.let { error("変換「${def.id}」: 繰り返しの名前ではありません: $it") }
        return runAt(
            def, TemplatePlace(input, document, emptyList()), params, views, loop,
            schemaModel = schemaModel, schemaUses = schemaUses, validate = validate, fieldIssues = fieldIssues,
        )
    }

    /** 合成した入力の来歴を保つ入口。図の入力なども同じ Construct と規則を使う。 */
    fun runAt(
        def: TransformDef, input: TemplatePlace, params: Map<String, Any?> = emptyMap(),
        views: ViewRowsSource = NO_VIEW_ROWS, loop: Map<String, Any?> = emptyMap(),
        /** 名前の付いた場所（定義の places に宣言した名前。`$of: 名前` で読む）。 */
        places: Map<String, TemplatePlace> = emptyMap(),
        schemaModel: ((YNode) -> YNode)? = null,
        schemaUses: ((YNode) -> YNode)? = null,
        validate: ((YNode) -> YNode)? = null,
        fieldIssues: ((YNode) -> YNode)? = null,
    ): TransformResult {
        require(def.from == null) { "変換「${def.id}」はクエリで入力を選ぶ定義です" }
        require(loop.keys.all { it in TransformDef.LOOP_NAMES }) { "繰り返しの名前ではない入力があります" }
        def.places.firstOrNull { it !in places }?.let { error("変換「${def.id}」: 場所「$it」が渡されていません") }
        val run = Run(def, params, bindings = places.mapValues { (_, place) -> { _: DerivationSelector? -> place } }, views = views, schemaModel = schemaModel, schemaUses = schemaUses, validate = validate, fieldIssues = fieldIssues, allowFail = true)
        return TransformResult(run.build(def.build, input, emptyList(), loop), run.origins)
    }

    /**
     * クエリ（from.match）で選んだ行ごとに組み立てる。出力は、行ごとの結果を並べた配列（何も得られなかった行は飛ばす）。
     * 「いまの場所」は、クエリの最初の束縛（起点）の要素。
     */
    fun run(
        def: TransformDef,
        ids: Map<String, List<ScannedId>>,
        refs: List<ScannedRef>,
        graph: SemanticEntityGraph,
        rel: (DocumentId) -> String = { it.value },
        params: Map<String, Any?> = emptyMap(),
        /** ビューの行（`$view`。レポート）の供給元。loader より前に置き、末尾のラムダが loader のままになるようにする。 */
        views: ViewRowsSource = NO_VIEW_ROWS,
        loader: (DocumentId) -> YNode?,
    ): TransformResult {
        val spec = def.from ?: error("変換「${def.id}」は、呼び出し側が入力の項を渡す定義です（from がありません）")
        val trees = HashMap<DocumentId, YNode?>()
        fun tree(d: DocumentId): YNode? = trees.getOrPut(d) { loader(d) }
        val query = SemanticQuery.run(ids, refs, graph, spec, loader = ::tree)
        val rows = query.rows
        val origins = mutableListOf<TransformOrigin>()
        val items = mutableListOf<YNode>()
        for (row in rows) {
            val bindings = row.bindings.mapValues { (_, ref) ->
                { selector: DerivationSelector? -> placeOf(ref, selector, graph, rel, ::tree) }
            }
            val run = Run(def, params, bindings, views, allowFail = true)
            val here = spec.start.bind?.let { bindings[it]?.invoke(null) }
            val built = run.build(def.build, here, listOf(items.size), emptyMap()) ?: continue
            items += built
            origins += run.origins
        }
        return TransformResult(YNode.Seq(items), origins, query)
    }

    /** 束縛の要素の場所: エンティティは、文書の指定に合う出現のうち定義した側を優先して1つ・文書はそのルート。 */
    private fun placeOf(
        ref: SemanticQueryNodeRef,
        selector: DerivationSelector?,
        graph: SemanticEntityGraph,
        rel: (DocumentId) -> String,
        tree: (DocumentId) -> YNode?,
    ): TemplatePlace? = when (ref.kind) {
        QueryNodeKind.ENTITY -> SemanticExpression.preferDefining(graph.entities[ref.id]?.occurrences.orEmpty())
            .firstOrNull { selector == null || selector.matches(it.schemaId, rel(it.document)) }
            ?.let { occ -> tree(occ.document)?.let { getAt(it, occ.path) }?.let { TemplatePlace(it, occ.document, occ.path) } }
        QueryNodeKind.DOCUMENT -> graph.documents[ref.id]?.let { doc -> tree(doc.document)?.let { TemplatePlace(it, doc.document, emptyList()) } }
    }

    /**
     * ひな型 1 つを、受け取った値（params）・いまの場所（here）・束縛（名前 → 文書の指定に合う場所）で組み立てる
     * （操作の計画＝workspace-core の ActionPlanner と、複合文書ビューの区画＝VirtualViews.resolveDocument が使う。
     * 変換定義の rules は無いので `$apply` は「無い」になる）。views はビューの行（`$view`）の供給元（文書ビューの表の区画）。
     * ひな型の中の条件（`$when`・`$view` の `$where`）の比べる値に配列・マップが届くと、定義のエラー（[ConditionOperands.STRICT]）。
     * 呼び出し側が受けて、その入口のエラーにする（操作の計画は、場所を付けた拒否の理由にする）。
     */
    fun build(
        template: Template,
        params: Map<String, Any?>,
        here: TemplatePlace?,
        bindings: Map<String, (DerivationSelector?) -> TemplatePlace?> = emptyMap(),
        views: ViewRowsSource = NO_VIEW_ROWS,
    ): TransformResult {
        val run = Run(TransformDef("template", null, params.keys.toList(), null, template, emptyList()), params, bindings, views)
        return TransformResult(run.build(template, here, emptyList(), emptyMap()), run.origins)
    }

    /**
     * 条件（並べて「かつ」）が、受け取った値・いまの場所・束縛の上で成り立つか（値が得られず決められない条件は成り立たない）。
     * operands は、比べる値に配列・マップが届いたときの扱い（[ConditionOperands]）。条件だけを評価する入口は、文書の値しだいで
     * 呼ばれるので、入口ごとに必ず選ぶ: 定義のエラー（IllegalStateException）を受けて利用者に表示する入口は STRICT、表示する場所が無い入口は LENIENT。
     */
    fun holds(
        conditions: List<TemplateCondition>,
        params: Map<String, Any?>,
        here: TemplatePlace?,
        bindings: Map<String, (DerivationSelector?) -> TemplatePlace?> = emptyMap(),
        operands: ConditionOperands,
    ): Boolean {
        if (conditions.isEmpty()) return true
        val run = Run(
            TransformDef("template", null, params.keys.toList(), null, Template.Literal(null), emptyList()), params, bindings,
            operandPolicy = operands,
        )
        return conditions.all { run.holds(it, here, emptyMap()) }
    }

    /** `$number` の `$as` の形の記号（小数点は `.`・桁区切りは `,`。表示の整形 ValueFormat と同じ）。 */
    private val NUMBER_SYMBOLS: DecimalFormatSymbols = DecimalFormatSymbols(Locale.US)

    /** 入力の中の場所1つ（項と、その座標）。 */
    open class TemplatePlace(val node: YNode, val document: DocumentId?, val path: YPath) {
        open fun at(relative: YPath): TemplatePlace? =
            if (relative.isEmpty()) this else getAt(node, relative)?.let { TemplatePlace(it, document, path + relative) }

        /** 部分木を写したときの来歴。合成した入力は子ごとの原本を保持できる。 */
        open fun copyOrigins(output: YPath): List<TransformOrigin> = listOf(TransformOrigin(output, document, path))
    }

    /**
     * `$zip` の 1 行: 名前 → 並んだ配列のその番号の要素。項は {名前: 要素} のマップで、名前から先のパスは元の配列の場所へ進む
     * （`{$copy: mhp}` の出どころは `params[0][i]`）。行そのものは入力に無いので、座標は持たない。
     */
    private class ZipRow(private val cells: Map<String, TemplatePlace>) :
        TemplatePlace(YNode.Map(cells.mapValuesTo(LinkedHashMap()) { it.value.node }), null, emptyList()) {
        override fun at(relative: YPath): TemplatePlace? {
            if (relative.isEmpty()) return this
            return cells[relative.first() as? String]?.at(relative.drop(1))
        }
    }

    /** 1回の組み立て（1つの入力、またはクエリの1行）。 */
    private class Run(
        val def: TransformDef,
        val params: Map<String, Any?>,
        val bindings: Map<String, (DerivationSelector?) -> TemplatePlace?>,
        /** ビューの行（`$view`）の供給元（レポート以外は無い）。 */
        val views: ViewRowsSource = NO_VIEW_ROWS,
        val schemaModel: ((YNode) -> YNode)? = null,
        val schemaUses: ((YNode) -> YNode)? = null,
        val validate: ((YNode) -> YNode)? = null,
        val fieldIssues: ((YNode) -> YNode)? = null,
        /** `$fail` を使える入口か（変換定義を評価する入口。ひな型だけを評価する入口＝操作の計画では使えない。操作を拒否する条件は require が持つ）。 */
        val allowFail: Boolean = false,
        /** 条件の比べる値に配列・マップが届いたときの扱い（[holds] の入口だけが選ぶ。ほかの入口は定義のエラー）。 */
        val operandPolicy: ConditionOperands = ConditionOperands.STRICT,
    ) {
        val origins = mutableListOf<TransformOrigin>()

        /**
         * `$fail` の値を組み立てている最中か。その間の `$format` と `$value` の format は、埋まらなければ「無い」にせずエラーにする。
         * `$first` の最後でない選択肢の中は除く（埋まらなければ次の選択肢へ進む場所。最後の選択肢は、次が無いのでエラーにする）。
         */
        private var failMessage = false

        /** 当てている最中の「規則 × 場所」（同じ組へもう一度入ったら、止まらない定義）。 */
        private val active = IdentityHashMap<YNode, MutableSet<String>>()
        private val localBindings = LinkedHashMap<String, TemplatePlace>()

        init {
            params.keys.firstOrNull { it !in def.params }
                ?.let { error("変換「${def.id}」は「$it」を受け取りません（受け取る値: ${def.params.joinToString(", ").ifEmpty { "なし" }}）") }
        }

        /**
         * `$名前`・`[$名前]`・条件の `path: $名前` が読む、名前の値。読む順は、繰り返しの名前（key・index・position）→ 受け取った値（params）→
         * ローカルな名前（規則が受け取った値＝with・`$let`・`$bind`）。ローカルな名前は、前の 2 つと重ねられない
         * （読み込みの検査が止める。検査を通らない入口では、[let]・[requireBindFree] が評価のときに止める）。
         */
        private fun named(name: String, loop: Map<String, Any?>): YNode? = when {
            name in loop -> loop[name]?.let { YamlIO.fromAny(it) }
            name in def.params -> params[name]?.let { YamlIO.fromAny(it) }
            else -> localBindings[name]?.node
        }

        private fun place(site: TemplateSite, here: TemplatePlace?, loop: Map<String, Any?>): TemplatePlace? {
            val base = (if (site.of == null) here else if (site.of in localBindings) {
                localBindings[site.of].takeIf { site.inDoc == null }
            } else bindings[site.of]?.invoke(site.inDoc)) ?: return null
            if (site.path.none { it is ParamIndex }) return base.at(site.path)
            // [$名前]: パスをたどりながら、名前の値で次の区切りを決める。その場所が配列なら 0 以上の整数（インデックス）、
            // マップならスカラーの文字（キー）。場所がスカラー・値が配列やマップ・値が無い・合う要素が無いなら「無い」。
            // 行を合成した場所（$zip の行）でも動くように、区切りごとに at を呼ぶ
            var current: TemplatePlace = base
            val pending = mutableListOf<Any>()
            for (segment in site.path) {
                if (segment !is ParamIndex) {
                    pending += segment
                    continue
                }
                current = current.at(pending.toList()) ?: return null
                pending.clear()
                val text = (named(segment.name, loop) as? YNode.Scalar)?.let(::scalarText)?.trim() ?: return null
                val step: Any = when (current.node) {
                    is YNode.Seq -> text.toIntOrNull()?.takeIf { it >= 0 } ?: return null
                    is YNode.Map -> text
                    is YNode.Scalar -> return null
                }
                current = current.at(listOf(step)) ?: return null
            }
            return current.at(pending.toList())
        }

        /** 繰り返しの略記（`$each … $apply … $with`）で規則へ渡す値（繰り返しの外側で計算したもの）。入れ子で同じ略記に入るときは、戻ったら元の値に戻す。 */
        private val outerPassed = IdentityHashMap<Template.Apply, Map<String, TemplatePlace>>()

        /**
         * `$view` の `$params`: 書いた場所で組み立て、スカラーの文字にする。「無い」と空の文字は null（渡さない＝その値で絞らない。
         * 名前は残し、ビューの params に無い名前を供給元が誤りにできるようにする）。配列・マップは定義のエラー。値は出力ではないので来歴は捨てる。
         */
        private fun viewParams(t: Template.ViewRows, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): Map<String, String?> {
            if (t.params.isEmpty()) return emptyMap()
            val recordedBefore = origins.size
            val passed = LinkedHashMap<String, String?>()
            for ((name, child) in t.params) {
                passed[name] = when (val built = build(child, here, out, loop)) {
                    null -> null
                    is YNode.Scalar -> scalarText(built)?.takeIf { it.isNotBlank() }
                    else -> error("変換「${def.id}」: ビュー「${t.view}」へ渡す値「$name」は、スカラーの値で渡します（配列・マップは渡せません）")
                }
            }
            while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
            return passed
        }

        private fun passedValues(with: List<Pair<String, Template>>, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): Map<String, TemplatePlace> {
            val passed = LinkedHashMap<String, TemplatePlace>()
            for ((name, child) in with) build(child, here, out, loop)?.let { passed[name] = TemplatePlace(it, null, emptyList()) }
            return passed
        }

        /** 中身が規則の略記で、渡す値があれば、繰り返しを書いた場所（here）で計算してから繰り返す。 */
        private fun passingOuter(body: Template, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>, run: () -> YNode?): YNode? {
            val a = body as? Template.Apply
            if (a == null || !a.outer || a.with.isEmpty()) return run()
            val previous = outerPassed.put(a, passedValues(a.with, here, out, loop))
            return try { run() } finally { if (previous == null) outerPassed.remove(a) else outerPassed[a] = previous }
        }

        /**
         * `$bind` の名前が、受け取った値と重ならないこと。重なると、`$名前` は受け取った値を、`$of: 名前` は `$bind` の値を読む。
         * 読み込みの検査（変換定義と操作の宣言）が止めるが、検査を通らない入口でも、黙って別の値を読まないように、ここでもエラーにする。
         */
        private fun requireBindFree(name: String) {
            if (name in def.params) error("変換「${def.id}」: \$bind の名前「$name」は、受け取る値と重なります。別の名前にします")
        }

        /** 局所的な名前は繰り返す中身だけで有効。同名の外側の場所は、評価後に戻す。 */
        private fun boundBody(t: Template.Each, child: TemplatePlace, out: YPath, loop: Map<String, Any?>): YNode? {
            val name = t.bind ?: return build(t.body, child, out, loop)
            requireBindFree(name)
            val previous = localBindings.put(name, child)
            return try { build(t.body, child, out, loop) } finally {
                if (previous == null) localBindings.remove(name) else localBindings[name] = previous
            }
        }

        /** ひな型を、いまの場所（here）で組み立てる。out は出力の中の場所（出どころの記録用）。loop は繰り返しの中の `$key` / `$index`。 */
        fun build(t: Template, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? = when (t) {
            is Template.Literal -> YNode.Scalar(t.value)
            // ローカルな名前は {$copy: ., $of: 名前} と同じ（部分木のコピーと来歴）。繰り返しの名前と受け取った値は、その値
            is Template.Param -> if (t.name in loop || t.name in def.params) named(t.name, loop) else localBindings[t.name]?.let { found ->
                origins += found.copyOrigins(out)
                copyOf(found.node)
            }
            is Template.MapOf -> {
                val entries = LinkedHashMap<String, YNode>()
                for ((key, child) in t.entries) build(child, here, out + key, loop)?.let { entries[key] = it }
                YNode.Map(entries)
            }
            is Template.ListOf -> {
                val items = mutableListOf<YNode>()
                for (child in t.items) build(child, here, out + items.size, loop)?.let { items += it }
                YNode.Seq(items)
            }
            is Template.Copy -> place(t.site, here, loop)?.let { found ->
                origins += found.copyOrigins(out)
                copyOf(found.node)
            }
            is Template.Format -> format(t, here, out, loop)
            is Template.DateOf -> build(t.input, here, out, loop)?.let { input ->
                scalarText(input)?.let(SemanticExpression::readDate)?.let { YNode.Scalar(SemanticExpression.formatDate(it, t.pattern)) }
            }
            is Template.NumberOf -> build(t.input, here, out, loop)?.let { input ->
                scalarText(input)?.let(SemanticExpression::numberOf)?.let { n ->
                    // 形（$as）があればその形の文字（連番の 0 詰めなど）、無ければ数の項
                    if (t.pattern != null) YNode.Scalar(DecimalFormat(t.pattern, NUMBER_SYMBOLS).format(n)) else numberTerm(n)
                }
            }
            is Template.TrimOf -> build(t.input, here, out, loop)?.let { input ->
                scalarText(input)?.let { SemanticExpression.squashSpaces(it) }?.takeIf { it.isNotEmpty() }?.let { YNode.Scalar(it) }
            }
            is Template.CaseOf -> build(t.input, here, out, loop)?.let { input ->
                scalarText(input)?.let { NameCase.convert(it, t.style) }?.takeIf { it.isNotEmpty() }?.let { YNode.Scalar(it) }
            }
            is Template.ValueOf -> valueOf(t.expr, here, out, loop)
            // ビューの行（レポートの $view）: 呼び出し側が渡した行の配列を、条件で絞って写す（解決した行は派生なので出どころは持たない）
            is Template.ViewRows -> {
                val rows = views(t.view, viewParams(t, here, out, loop)) ?: error("変換「${def.id}」: ビュー「${t.view}」の行を受け取れません（ビューが無いか、行の供給元が渡されていません）")
                val items = (rows as? YNode.Seq)?.items.orEmpty().filter { row -> t.conditions.all { holds(it, TemplatePlace(row, null, emptyList()), loop) } }
                if (t.one) items.firstOrNull()?.let(::copyOf) else YNode.Seq(items.mapTo(mutableListOf()) { copyOf(it) })
            }
            is Template.MapValue -> build(t.input, here, out, loop)?.let { input ->
                val text = scalarText(input)
                if (text != null && text in t.using) YNode.Scalar(t.using.getValue(text)) else input
            }
            is Template.First -> {
                // 最後でない選択肢は「得られなければ次」を書く場所なので、$fail の中でも、埋まらない $format は「無い」のまま。
                // 最後の選択肢は次が無いので、$fail の中では、埋まらなければエラーにする（すべての選択肢が埋まらない違反を黙って落とさない）
                val strict = failMessage
                try {
                    t.options.withIndex().firstNotNullOfOrNull { (i, option) ->
                        failMessage = strict && i == t.options.lastIndex
                        build(option, here, out, loop)
                    }
                } finally { failMessage = strict }
            }
            is Template.Each -> passingOuter(t.body, here, out, loop) {
                if (t.rows != null) {
                    // ビューの行を 1 行ずつ、いまの場所にする（行は原本の座標を持たない）
                    build(t.rows, here, out, loop)?.let { rows -> each(t, TemplatePlace(rows, null, emptyList()), out, loop) }
                } else place(t.site, here, loop)?.let { found -> each(t, found, out, loop) }
            }
            is Template.Zip -> passingOuter(t.body, here, out, loop) { zip(t, here, out, loop) }
            is Template.Apply -> place(t.site, here, loop)?.let { found ->
                // 渡す値は書いた場所で計算する（規則の中では、当てる側の名前を読めないため）。繰り返しの略記は、繰り返しの外側で計算済み
                val passed = if (t.outer) outerPassed[t].orEmpty() else passedValues(t.with, here, out, loop)
                apply(t.rule, found, out, loop, passed)
            }
            is Template.Concat -> {
                val items = mutableListOf<YNode>()
                for (part in t.parts) {
                    val base = items.size
                    val recordedBefore = origins.size
                    // 部品は、仮の場所（out の下の [base]）で組み立てる
                    when (val built = build(part, here, out + base, loop)) {
                        null -> Unit
                        is YNode.Seq -> {
                            relocateOrigins(recordedBefore, provisional = out + base, out = out, base = base, size = built.items.size)
                            items += built.items
                        }
                        else -> error("変換「${def.id}」: \$concat の中身は配列になるひな型で書きます（${out.pretty()}）")
                    }
                }
                YNode.Seq(items)
            }
            is Template.Group -> passingOuter(t.body, here, out, loop) { group(t, here, out, loop) }
            // {key, value} の並びからマップ（同じキーは後の値で置き換え、位置は初めのところ）。並びの出どころは捨てる（組み替えた値）
            is Template.EntriesOf -> {
                val recordedBefore = origins.size
                val built = build(t.input, here, out, loop) as? YNode.Seq
                while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
                built?.let { seq ->
                    val entries = LinkedHashMap<String, YNode>()
                    for (item in seq.items) {
                        val m = item as? YNode.Map ?: continue
                        val key = (m.entries["key"] as? YNode.Scalar)?.let(::scalarText) ?: continue
                        val value = m.entries["value"] ?: continue
                        entries[key] = value
                    }
                    YNode.Map(entries)
                }
            }
            is Template.Compose -> {
                val recordedBefore = origins.size
                val input = build(t.input, here, out, loop)
                // 合成すると入力の番号と出力の番号は一致しない。根拠は合成結果の source・decisions が持つ。
                while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
                TermCompositionFormat.compose(input, "変換「${def.id}」の \$compose（${out.pretty()}）")
            }
            is Template.SchemaModel -> {
                val name = if (t.uses) "\$schemaUses" else "\$schemaModel"
                val resolver = requireNotNull(if (t.uses) schemaUses else schemaModel) { "変換「${def.id}」: この入口では $name を使えません（生成の input・build で使います）" }
                val recordedBefore = origins.size
                val input = requireNotNull(build(t.input, here, out, loop)) { "変換「${def.id}」: $name の入力がありません" }
                // 型を解いた後の場所は、組み立て前の配列番号とは異なる。宣言の来歴はモデル側に保持する。
                while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
                resolver(input)
            }
            is Template.Validate -> {
                val checker = requireNotNull(validate) { "変換「${def.id}」: この入口では \$validate を使えません（生成の input・build で使います）" }
                val recordedBefore = origins.size
                val input = requireNotNull(build(t.input, here, out, loop)) { "変換「${def.id}」: \$validate の入力がありません" }
                while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
                checker(input)
            }
            is Template.FieldIssues -> {
                val checker = requireNotNull(fieldIssues) { "変換「${def.id}」: この入口では \$fieldIssues を使えません（生成の input・checks・build で使います）" }
                val recordedBefore = origins.size
                // 入力が「無い」ときに、違反なし（空の配列）にしない。検査する項目の定義が無いのは、定義の誤り
                val input = requireNotNull(build(t.input, here, out, loop)) { "変換「${def.id}」: \$fieldIssues の入力がありません" }
                // 結果は検査が作った文面で、入力の場所に結びつかない
                while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
                checker(input)
            }
            is Template.Fail -> fail(t, here, out, loop)
            is Template.Let -> let(t, here, out, loop)
            is Template.Guarded -> if (t.conditions.all { holds(it, here, loop) }) build(t.inner, here, out, loop) else null
        }

        /**
         * 文字のひな型（`$format`）。埋まらないプレースホルダがあれば「無い」。ただし `$fail` の値を組み立てている最中は、
         * 「無い」にすると違反が黙って落ちるので、定義のエラーにする（違反が無いことは、`$when` か空の配列で書く）。
         */
        private fun format(t: Template.Format, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? {
            val found = place(t.site, here, loop)
            if (found == null) {
                if (failMessage) error("変換「${def.id}」: \$fail の文面を作れません（\$format が読む場所がありません。ひな型: ${t.template}）")
                return null
            }
            // $with: 計算した値を穴へ（いまの場所で計算し、場所の値より先に埋まる）
            val computed = LinkedHashMap<String, YNode>()
            for ((name, child) in t.with) build(child, here, out, loop)?.let { computed[name] = it }
            val scopes = if (computed.isEmpty()) listOf(found.node) else listOf(YNode.Map(computed), found.node)
            val evaluated = Projection.evaluate(t.template, scopes)
            if (!evaluated.complete) {
                if (failMessage) unfilledMessage(evaluated.resolutions.filter { it.scopeIndex == null }.map { it.placeholder }, t.template, "\$first")
                return null
            }
            origins += TransformOrigin(out, found.document, found.path)
            return YNode.Scalar(evaluated.text)
        }

        /** `$fail` の文面を作る format（`$format`・`$value` の format）が埋まらなかったときの、定義のエラー。first は、別の文面を並べる語の名前。 */
        private fun unfilledMessage(placeholders: List<String>, template: String, first: String): Nothing = error(
            "変換「${def.id}」: \$fail の文面を作れません（埋まらないプレースホルダ: ${placeholders.joinToString("・")}。ひな型: $template）。" +
                "埋まらないときに別の文面にするなら、$first に並べます（最後の選択肢は、埋まらなければこのエラーになります）",
        )

        /**
         * 文面を指定して止める（`$fail`）。値が「無い」か空の配列なら何もしない（結果は「無い」）。文面（空でない文字）か、その配列が届いたら
         * [TransformFailure] で止める。それ以外の値（マップ・空の文字・文字でない値・配列の中の配列）は、文面にならないので定義のエラー
         * （届いたのに黙って通さない）。文面は出力にならないので、組み立ての間に記録した来歴（origins）は捨てる。
         */
        private fun fail(t: Template.Fail, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? {
            if (!allowFail) error("変換「${def.id}」: この入口では \$fail を使えません（変換定義の build・rules で使います。操作の前提は require に書きます）")
            val recordedBefore = origins.size
            val outer = failMessage
            failMessage = true
            val built = try { build(t.input, here, out, loop) } finally { failMessage = outer }
            while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
            fun message(node: YNode): String = ((node as? YNode.Scalar)?.value as? String)?.takeIf { it.isNotBlank() } ?: error(
                "変換「${def.id}」: \$fail の値は、文面（空でない文字）か、文面の配列で書きます（" + when (node) {
                    is YNode.Map -> "マップが渡されました"
                    is YNode.Seq -> "配列の中に配列が渡されました"
                    is YNode.Scalar -> if (node.value == null || node.value is String) "文面が空です" else "文字ではない値が渡されました: ${node.value}"
                } + "。場所: ${out.pretty()}）",
            )
            val messages = when (built) {
                null -> emptyList()
                is YNode.Seq -> built.items.map(::message)
                else -> listOf(message(built))
            }.distinct()
            if (messages.isNotEmpty()) throw TransformFailure(messages)
            return null
        }

        /**
         * 値に名前を付ける（`$let`）。値は、書いた順に 1 回ずつ、いまの場所で組み立てる（本体が読まない値も組み立てるので、値の中の
         * `$fail`・`$validate` はここで止まる）。後の値は前の名前を読める。値が「無い」名前は束縛しない（読むと「無い」）。
         * 名前は本体の中だけで読め、本体の後で外す。値は出力ではないので、値を組み立てる間の来歴は捨てる（名前から読んだ値の来歴は、
         * `$with` で渡した値と同じく文書を持たない）。名前が、渡された束縛（クエリの束縛名・渡される場所・操作の対象エンティティ）や受け取った値と
         * 重なる定義は、読み込みの検査を通らない入口（操作のひな型）でも黙って読み替えないように、ここでもエラーにする。
         */
        private fun let(t: Template.Let, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? {
            val previous = LinkedHashMap<String, TemplatePlace?>()
            try {
                for ((name, value) in t.bindings) {
                    if (name in bindings || name in def.params) {
                        error("変換「${def.id}」: \$let の名前「$name」は、${if (name in bindings) "束縛名" else "受け取る値"}と重なります。別の名前にします")
                    }
                    val recordedBefore = origins.size
                    val built = build(value, here, out, loop)
                    while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
                    previous[name] = if (built != null) localBindings.put(name, TemplatePlace(built, null, emptyList())) else localBindings.remove(name)
                }
                return build(t.body, here, out, loop)
            } finally {
                for ((name, before) in previous) if (before == null) localBindings.remove(name) else localBindings[name] = before
            }
        }

        /**
         * まとめる（`$group`）: 配列の要素を、キー（要素をいまの場所にして計算した値）が同じものごとにまとめ、まとまり
         * {key, items} をいまの場所にして組み立てる。キーは構造で比べ、まとまりの順はキーが初めて出た順。キーが「無い」要素は落とす。
         * まとめた後の場所は入力の座標を持たないので、要素とキーを計算した間に記録した出どころは捨てる。
         */
        private fun group(t: Template.Group, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? {
            val recordedBefore = origins.size
            val input = build(t.input, here, out, loop) as? YNode.Seq
            val groups = LinkedHashMap<String, Pair<YNode, MutableList<YNode>>>()
            input?.items?.forEachIndexed { i, item ->
                val key = build(t.by, TemplatePlace(item, null, emptyList()), out, loop + ("index" to i) + ("position" to i + 1))
                    ?: return@forEachIndexed
                groups.getOrPut(YamlIO.dumpPlain(key)) { key to mutableListOf() }.second += item
            }
            while (origins.size > recordedBefore) origins.removeAt(origins.size - 1)
            if (input == null) return null
            val items = mutableListOf<YNode>()
            groups.values.forEachIndexed { i, (key, members) ->
                val place = TemplatePlace(YNode.Map(linkedMapOf("key" to key, "items" to YNode.Seq(members))), null, emptyList())
                val previous = t.bind?.let { requireBindFree(it); localBindings.put(it, place) }
                try {
                    build(t.body, place, out + items.size, loop + ("index" to i) + ("position" to i + 1))?.let { items += it }
                } finally {
                    t.bind?.let { if (previous == null) localBindings.remove(it) else localBindings[it] = previous }
                }
            }
            return YNode.Seq(items)
        }

        /**
         * $concat の部品は、仮の場所（provisional＝out の下の [base]）で組み立てている（部品の配列の i 番目は、仮の場所の下の [i]）。
         * その部品の組み立てで記録した出どころ（from 番目以降）を、つなげた後の本当の場所（out の下の [base + i]）へ直す。
         * 配列をまるごと写した部品（出どころが仮の場所そのもの）は、要素ごとの出どころへ分ける。
         */
        private fun relocateOrigins(from: Int, provisional: YPath, out: YPath, base: Int, size: Int) {
            val recorded = origins.subList(from, origins.size).toList()
            while (origins.size > from) origins.removeAt(origins.size - 1)
            for (o in recorded) {
                when {
                    o.output == provisional ->
                        for (i in 0 until size) origins += TransformOrigin(out + (base + i), o.document, o.path + i)
                    o.output.size > provisional.size && o.output.subList(0, provisional.size) == provisional -> {
                        val index = o.output[provisional.size] as? Int
                        origins += if (index == null) o
                        else o.copy(output = out + (base + index) + o.output.subList(provisional.size + 1, o.output.size))
                    }
                    else -> origins += o
                }
            }
        }

        private fun each(t: Template.Each, found: TemplatePlace, out: YPath, loop: Map<String, Any?>): YNode? = when (val node = found.node) {
            is YNode.Seq -> if (t.entries) null else {
                val items = mutableListOf<YNode>()
                node.items.indices.forEach { i ->
                    // `$index` は 0 始まり・`$position` は 1 始まり（明細番号のような「何番目か」に）
                    appendEach(t, found.at(listOf(i))!!, out, loop + ("index" to i) + ("position" to i + 1), items)
                }
                YNode.Seq(items)
            }
            is YNode.Map -> if (!t.entries) null else if (t.flatten) {
                val items = mutableListOf<YNode>()
                for (key in node.entries.keys) appendEach(t, found.at(listOf(key))!!, out, loop + ("key" to key), items)
                YNode.Seq(items)
            } else {
                val entries = LinkedHashMap<String, YNode>()
                for (key in node.entries.keys) {
                    boundBody(t, found.at(listOf(key))!!, out + key, loop + ("key" to key))?.let { entries[key] = it }
                }
                YNode.Map(entries)
            }
            // 配列でもマップでもない値の上では、繰り返せない（無いものとして扱う）
            is YNode.Scalar -> null
        }

        /** 各要素から作った値を並べる。配列とマップの平坦化で、空の結果と来歴の移動を共用する。 */
        private fun appendEach(t: Template.Each, found: TemplatePlace, out: YPath, loop: Map<String, Any?>, items: MutableList<YNode>) {
            val base = items.size
            val recordedBefore = origins.size
            val built = boundBody(t, found, out + base, loop)
            when {
                built == null -> Unit
                !t.flatten -> items += built
                built is YNode.Seq -> {
                    relocateOrigins(recordedBefore, out + base, out, base, built.items.size)
                    items += built.items
                }
                else -> error("変換「${def.id}」: \$flatten: true の中身は配列になるひな型で書きます（${out.pretty()}）")
            }
        }

        /**
         * 並べて組む（`$zip`）: 名前ごとの配列の i 番目を 1 行にまとめて組み立てる。長さが違えば長い方に合わせ、足りない配列の名前は行に無い。
         * どの名前も配列でなければ「無い」。
         */
        private fun zip(t: Template.Zip, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? {
            val columns = t.sites.mapNotNull { (name, site) -> place(site, here, loop)?.takeIf { it.node is YNode.Seq }?.let { name to it } }
            if (columns.isEmpty()) return null
            val size = columns.maxOf { (_, found) -> (found.node as YNode.Seq).items.size }
            val items = mutableListOf<YNode>()
            for (i in 0 until size) {
                val cells = LinkedHashMap<String, TemplatePlace>()
                for ((name, found) in columns) found.at(listOf(i))?.let { cells[name] = it }
                build(t.body, ZipRow(cells), out + items.size, loop + ("index" to i) + ("position" to i + 1))?.let { items += it }
            }
            return YNode.Seq(items)
        }

        /** 名前の規則を、その場所に当てる。同じ名前の規則は上から順に条件を調べ、最初に合ったものを使う（どれも合わなければ「無い」）。 */
        private fun apply(ruleId: String, found: TemplatePlace, out: YPath, loop: Map<String, Any?>, passed: Map<String, TemplatePlace> = emptyMap()): YNode? {
            val entered = active.getOrPut(found.node) { mutableSetOf() }
            if (!entered.add(ruleId)) {
                error("変換「${def.id}」: 規則「$ruleId」を、同じ場所（${found.path.pretty()}）へ当てている最中に、もう一度当てています。規則は、入力の木の子へ向かって当ててください（\$at・\$each・\$eachEntry）")
            }
            // 名前付き規則は宣言された場所の束縛と、渡された値（with）だけを使い、呼出し側の局所名を取り込まない。
            val savedBindings = localBindings.toMap()
            localBindings.clear()
            localBindings.putAll(passed)
            try {
                val rule = def.rules.firstOrNull { r -> r.id == ruleId && r.conditions.all { holds(it, found, loop) } } ?: return null
                return build(rule.build, found, out, loop)
            } finally {
                localBindings.clear()
                localBindings.putAll(savedBindings)
                entered.remove(ruleId)
            }
        }

        /** 条件（「または」）が成り立つか。値が得られず決められない条件は、成り立たない（否定でも成り立たない）。 */
        fun holds(condition: TemplateCondition, here: TemplatePlace?, loop: Map<String, Any?>): Boolean =
            condition.alternatives.any { test ->
                val result = evaluate(test, here, loop)
                if (test.negated) result == false else result == true
            }

        private fun evaluate(test: TemplateTest, here: TemplatePlace?, loop: Map<String, Any?>): Boolean? {
            // path: $名前 は、名前の値（繰り返しの番号・受け取った値・ローカルな名前）を比べる
            val node = if (test.param != null) named(test.param, loop) else place(test.site, here, loop)?.node
            return when (test.kind) {
                TemplateTest.Kind.EXISTS -> (node != null) == test.flag
                TemplateTest.Kind.EMPTY -> SemanticExpression.isEmpty(node) == test.flag
                // 値の種類: 値があれば必ず決まる（配列・マップ・null・空文字でも）。値が無ければ決められない（否定でも成り立たない）
                TemplateTest.Kind.IS -> node?.let { ValueKind.of(it) in test.kinds }
                // 比べる値は、path の値が決められないときも先に読む（ローカルな名前の配列・マップが届く定義を、path の値によらず定義のエラーにする）
                TemplateTest.Kind.EQUALS -> operands(test, "equals", here, loop).firstOrNull().let { right -> scalarText(node)?.let { text -> right?.let { text == it } } }
                TemplateTest.Kind.NOT_EQUALS -> operands(test, "notEquals", here, loop).firstOrNull().let { right -> scalarText(node)?.let { text -> right?.let { text != it } } }
                TemplateTest.Kind.TEST -> {
                    val op = test.op!!
                    val rights = operands(test, op.id, here, loop, list = op.listRight, any = if (op.arrayLeft) "includesAny" else "oneOf")
                    // 配列を受け取る条件（includes / includesAny）は、場所の配列の要素で比べる（where・check と同じ）
                    if (op.arrayLeft) (node as? YNode.Seq)?.let { seq -> SemanticExpression.testArray(seq.items.map { scalarText(it) }, rights) }
                    else scalarText(node)?.let { text -> SemanticExpression.test(op, text, rights) }
                }
            }
        }

        /**
         * 条件の比べる値（文字。「無い」・null・空文字は null＝決められない）。key は条件のキー（エラーの文面に出す）、list は値の配列を受け取る条件か
         * （oneOf・includesAny）。
         * - 決まった値は、その文字。受け取った値（params）と繰り返しの名前は、今までどおり（配列は要素を並べ、値 1 つと比べる条件は先頭の要素と比べる）
         * - ローカルな名前（with・`$let`・`$bind`）の `$名前` と、場所の値（`{$copy: パス, $of: 名前}`）のスカラーは、その文字
         * - list の条件では、どちらの配列も、要素（スカラー）を並べる。マップと、配列の中の配列・マップは、比べられないので定義のエラー
         * - 値 1 つと比べる条件では、どちらの配列・マップも定義のエラー（黙って「成り立たない」にすると、`$fail` の前の条件で違反が通る。UX-399）。
         *   配列・マップになるかもしれない値と比べる定義は、前に値の種類の条件（`is`）を並べる
         * - 定義のエラーにするのは、入口が [ConditionOperands.STRICT] のとき。LENIENT の入口では、比べられない値（要素）は「決められない」（null）
         */
        private fun operands(
            test: TemplateTest, key: String, here: TemplatePlace?, loop: Map<String, Any?>,
            list: Boolean = false,
            /** 配列の要素のどれかと比べる条件のキー（エラーの文面に出す案内）。 */
            any: String = "oneOf",
        ): List<String?> {
            fun written(operand: Template): String = when (operand) {
                is Template.Param -> "\$${operand.name}"
                is Template.Copy -> "{\$copy: " + (if (operand.site.path.isEmpty()) "." else StepPaths.pretty(operand.site.path)) +
                    operand.site.of?.let { ", \$of: $it" }.orEmpty() + "}"
                else -> operand.toString()
            }
            fun reject(operand: Template, found: String): String? {
                if (operandPolicy == ConditionOperands.LENIENT) return null
                val path = test.param?.let { "\$$it" } ?: if (test.site.path.isEmpty()) "." else StepPaths.pretty(test.site.path)
                val accepts = if (list) "$key が比べるのは、値か、スカラーの値の配列です"
                else "$key が比べるのは、値 1 つです（配列の要素のどれかと比べるときは $any と書きます）"
                error(
                    "変換「${def.id}」: 条件 {path: $path, $key: …} の比べる値 ${written(operand)} が${found}です。$accepts。" +
                        "配列・マップになる値と比べるときは、この条件の前に、値の種類の条件（is）を並べます",
                )
            }
            fun terms(operand: Template, node: YNode?): List<String?> = when (node) {
                null -> listOf(null)
                is YNode.Scalar -> listOf(scalarText(node))
                is YNode.Seq -> if (!list) listOf(reject(operand, "配列")) else node.items.map { item ->
                    if (item is YNode.Scalar) scalarText(item) else reject(operand, if (item is YNode.Seq) "配列の中に配列がある値" else "配列の中にマップがある値")
                }
                is YNode.Map -> listOf(reject(operand, "マップ"))
            }
            return test.operands.flatMap { operand ->
                when (operand) {
                    is Template.Literal -> listOf(operand.value?.toString())
                    is Template.Param -> if (operand.name in loop || operand.name in def.params) {
                        when (val v = if (operand.name in loop) loop[operand.name] else params[operand.name]) {
                            is Collection<*> -> v.map { it?.toString() }
                            else -> listOf(v?.toString())
                        }
                    } else terms(operand, localBindings[operand.name]?.node)
                    // 別の場所の値（外側の要素の ID など）。ローカルな名前と同じ扱い（値 1 つと比べる条件では、配列・マップは定義のエラー）
                    is Template.Copy -> terms(operand, place(operand.site, here, loop)?.node)
                    else -> listOf(null)
                }
            }
        }

        /** 数の項: 整数なら整数の値（YAML を読んだときと同じ Int / Long）、そうでなければ小数の値。 */
        private fun numberTerm(n: BigDecimal): YNode.Scalar {
            val whole = n.stripTrailingZeros()
            return YNode.Scalar(
                when {
                    whole.scale() > 0 -> n.toDouble()
                    whole.toBigInteger().bitLength() < 32 -> whole.toInt()
                    else -> whole.toBigInteger().toLong()
                }
            )
        }

        /**
         * 値の式をいまの場所で計算する（`$value`。R30-01）。いまの場所と、式が指す束縛の要素だけを読める合成の環境で評価する
         * （文書は仮の名前で、いまの場所をその根にする。グラフ・解の一覧・項目の型は無いので、all・refCount・occurrenceCount は
         * 「無い」になり、順序の種類は式の `type` で宣言する）。出どころはいまの場所。
         * `$fail` の値を組み立てている最中は、式の中の format が埋まらなければ、`$format` と同じく定義のエラーにする
         * （式の first の最後でない選択肢の中は除く。いまの場所が無いときも、format が埋まるかどうかまで評価する）。
         */
        private fun valueOf(expr: ValueExpr, here: TemplatePlace?, out: YPath, loop: Map<String, Any?>): YNode? {
            if (here == null && !failMessage) return null
            val docs = HashMap<DocumentId, YNode>()
            val hereDoc = DocumentId("\$here")
            here?.let { docs[hereDoc] = it.node }
            val nodes = HashMap<String, SemanticQueryNodeRef>()
            val assignment = HashMap<ValueExpr.ScopeRef, SemanticExpression.Occurrence?>()
            for (name in expr.binds()) {
                val place = place(TemplateSite(of = name), here, loop) ?: continue
                val doc = DocumentId("\$bind:$name")
                docs[doc] = place.node
                nodes[name] = SemanticQueryNodeRef(QueryNodeKind.ENTITY, name, null, null, doc, emptyList())
                assignment[ValueExpr.ScopeRef(name, null)] = SemanticExpression.Occurrence(doc, emptyList())
            }
            val env = SemanticValues.Environment(
                tree = { docs[it] },
                current = here?.let { SemanticQueryNodeRef(QueryNodeKind.ENTITY, "\$here", null, null, hereDoc, emptyList()) },
                currentOccurrence = here?.let { SemanticExpression.Occurrence(hereDoc, emptyList()) },
                nodes = nodes,
                assignment = assignment,
            )
            val result = SemanticValues.evaluateDetailed(expr, env)
            if (failMessage) result.unfilledFormats.firstOrNull()?.let { unfilledMessage(it.placeholders, it.template, "\$value の first") }
            val side = result.side ?: return null
            here?.let { origins += TransformOrigin(out, it.document, it.path) }
            return termOf(side)
        }

        /** 値の式の結果を項に: 配列・マップはその項の写し、数（順序の種類が数値）は数の項、それ以外は文字。 */
        private fun termOf(side: SemanticCheckSide): YNode = when {
            side.node != null -> copyOf(side.node)
            side.kind == ValueExpr.OrderKind.NUMBER -> SemanticExpression.numberOf(side.text)?.let(::numberTerm) ?: YNode.Scalar(side.text)
            else -> YNode.Scalar(side.text)
        }

        /** 部分木の写し（値と形だけ。コメントと表記は持ち込まない＝出力は派生した成果物）。 */
        private fun copyOf(node: YNode): YNode = when (node) {
            is YNode.Scalar -> YNode.Scalar(node.value)
            is YNode.Seq -> YNode.Seq(node.items.mapTo(mutableListOf()) { copyOf(it) })
            is YNode.Map -> YNode.Map(LinkedHashMap<String, YNode>().also { m -> node.entries.forEach { (k, v) -> m[k] = copyOf(v) } })
        }
    }
}
