package dev.toros.yde.semantic.schema

import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.parseYPath
import java.text.DecimalFormat

/*
 * 「YAML から YAML への変換」の宣言モデル（P27 段C。計算体系の6つ目の体系「組み立て」＝CORE-CALCULUS §26）。
 *
 * 変換 ＝ 選ぶ × 組み立てる ×（入れ子には）規則を子に当てる。
 * - 選ぶ: `from.match` に既存のクエリ（要素と文書を選んで名前を付ける）。書かなければ、呼び出し側が渡した項1つが入力。
 *   選んだものの「中」は、パスと繰り返し（`$each` / `$eachEntry`）で辿る——クエリ自体は ID の無い場所まで広げない（TF-02）
 * - 組み立てる: 出力の形をそのまま YAML で書いた「ひな型」。`$` で始まるキーを持つマップだけが指示で、それ以外は書いたとおりに出力される
 * - 規則を子に当てる: `rules` に名前を付けた規則を置き、`$apply` で入力の木の子に当てる（TF-03。必ず終わる形だけを認める）
 * 出力は常に YAML の項で、ワークスペースの文書としては保存しない（TF-09）。
 *
 * ひな型に書ける指示（どれも `$when` で「条件に合うときだけ出す」にできる。値が得られない指示は「無い」になり、マップのキーごと出力から落ちる）:
 *   {$copy: パス}                         その場所の値（部分木ごと）をそのまま写す。`.` は、いまの場所そのもの
 *   {$format: "…{パス}…", $at: パス, $with: {名前: ひな型}}
 *                                         文字のひな型を、その場所の値で埋める（既存の Projection。埋まらない穴があれば「無い」）。
 *                                         `$with` は計算した値を穴へ差し込む（場所の値より先に埋まる。値の式の format の with と同じ）
 *   {$map: ひな型, $using: {a: b}}        スカラーの値を辞書で置き換える（辞書に無い値はそのまま）
 *   {$first: [ひな型, …]}                 最初に得られた値
 *   {$date: ひな型, $as: 形}              年月日をそろえる（2021/8/21・2021-8-21・20210821・2021年8月21日 → yyyy-MM-dd。`$as` で yyyyMMdd・yyyy-MM などの形。読めなければ「無い」）
 *   {$number: ひな型, $as: 形}            数として読む（¥ と桁区切りと全角、▲ の負を許す。読めなければ「無い」。値の式の number と同じ読み方）。
 *                                         `$as` は DecimalFormat の形（`00`・`#,##0`）で、その形の文字にして出す（連番の 0 詰めなど）
 *   {$value: 値の式}                      値の式（検査の check・ビューの列と同じ書き方）をいまの場所で計算する（`of` を省くといまの場所、
 *                                         束縛は `of: 名前`。四則演算・集計・日付の部分・each など。グラフを辿る all・refCount・
 *                                         occurrenceCount は「無い」。数の結果は数の項、配列は配列の項、それ以外は文字）
 *   {$view: ビューID, $where: [条件], $one: true}  ビューの行を受け取る（レポート。行＝{id, title, key, cells: [{column, value}], values: {列: 値}}。
 *                                         $where は行の上の条件、$one は最初の 1 行。行は呼び出し側が渡す）
 *   {$trim: ひな型}                       前後の空白を落とし、続く空白を 1 つにまとめる（全角の空白も。空なら「無い」）
 *   {$each: パス, $build: ひな型}         配列の要素ごとに組み立てて、配列を作る（`$apply: 規則名` とも書ける）。
 *                                         パスの代わりに `{$view: ビューID, $where: [条件]}` を書くと、ビューの行を 1 行ずつ
 *                                         いまの場所にして組み立てる（レポート。行の中の配列をさらに `$each` で辿れる）
 *   {$eachEntry: パス, $build: ひな型}    マップの項目ごとに組み立てて、同じキーのマップを作る（同上）
 *   {$zip: {名前: パス, …}, $build: ひな型}  並んだ配列を同じ番号で 1 行（{名前: その番号の要素, …}）にまとめ、行ごとに組み立てて配列を作る
 *                                         （同上。長さが違えば長い方に合わせ、足りない配列の名前は行に無い。行の中のパスは元の配列の場所を指す）
 *   {$apply: 規則名, $at: パス}           名前を付けた規則を、その場所に当てる
 *   {$concat: [ひな型, …]}                配列をつなげる
 *   {$group: パスかひな型, $by: ひな型, $build: ひな型}
 *                                         配列の要素を、`$by`（要素をいまの場所にして計算したキー）が同じものごとにまとめ、まとまりごとに
 *                                         組み立てて配列を作る（`$apply: 規則名` とも書ける）。まとまりの場所は {key: キー, items: [要素, …]}。
 *                                         `$bind: 名前` で、中からまとまりを名前で読める（`$each` の `$bind` と同じ）。
 *                                         まとまりの順は、そのキーが初めて出た順。キーが「無い」要素は、どのまとまりにも入らない
 *                                         （XSLT の for-each-group・SQL の GROUP BY と同じ考え方）
 *   {$entries: ひな型}                    {key, value} の並び（になるひな型）からマップを作る。同じキーは後の値で置き換え、位置は初めの
 *                                         ところのまま。key がスカラーでない・value が「無い」項目は飛ばす（キーを計算で決めるマップ。
 *                                         JavaScript の Object.fromEntries と同じ考え方）
 *   {$compose: ひな型}                    {derived, additions, changes} を組み立て、候補を競合検査して {records, decisions} を返す。
 *                                         誤りは変換の失敗。型・参照・成立条件の検査は後段で行う（manual/generate.md）。
 *   {$fail: ひな型}                       文面（文字）か文面の配列が届いたら、その文面のエラーで変換を止める（入力エラーの報告）。
 *                                         「無い」と空の配列では何もしない（結果は「無い」）。条件は `$when` で書く。
 *                                         `$fail` の値を組み立てる間の `$format` と `$value` の format は、プレースホルダが埋まらなければ
 *                                         「無い」にせずエラーにする（`$first` の最後でない選択肢の中を除く）。操作のひな型には書けない
 *   {$fieldIssues: {field: 項目の定義, value: 値, schemas: […], warnings: true}}
 *                                         項目の定義 1 つ（と、その項目の値 1 つ）を、スキーマの定義の検査と構造の検証で検査し、違反の文面の配列を返す
 *                                         （違反が無ければ空の配列。止めない）。検査は呼び出し側が渡す（生成の input・checks・build で使える）
 *   {$let: {名前: ひな型, …}, $build: ひな型}  値に名前を付ける。値は上から順に 1 回ずつ、いまの場所で組み立て（後の値は前の名前を読める）、
 *                                         名前は本体（`$build`）の中だけで `$of: 名前`・`$名前`・`[$名前]` で読める。値が「無い」名前は束縛しない
 *                                         （読むと「無い」）。名前は、予約名・受け取る値・クエリの束縛名・外側の `$let` / `$bind` と重ねられない
 *   {$when: 条件, $then: ひな型}          条件に合うときだけ、その値
 * 場所の指定には、`$of: 束縛名`（クエリで付けた名前。省略＝いまの場所）と `$in: {schemaId, fileGlob}`（どの文書の出現か）を添えられる。
 * 文字列 `$名前` は、名前の値への参照。読めるのは、繰り返しの名前（下）・受け取った値（params）・ローカルな名前（規則が受け取った値＝with・
 * `$let`・`$bind`）。ローカルな名前は、前の 2 つと重ねられない（定義のエラー）。ローカルな名前は `{$copy: ., $of: 名前}` と同じで、配列・マップは
 * 部分木をコピーする。`$$` は文字 `$`（出力のキーや値を `$` で始めたいとき）。
 * パスの `[$名前]` は、同じ順で読んだ名前の値で、配列要素（0 以上の整数）かマップのキー（スカラーの文字）を指定する（`{$copy: 'current[$key]', $of: target}`）。
 * 読めない名前の `$名前` と `[$名前]` は、定義のエラー。
 * 繰り返しの中では `$key`（マップの項目のキー）と `$index`（配列の番号。0 始まり）と `$position`（何番目か。1 始まり）が使える。
 * 入力が並びの 1 件のとき（skill の取り込みの行）も、呼び出し側が渡せば `$index` / `$position` でその番号を読める（SemanticTransform.run の loop）。
 *
 * 条件は、クエリの where と同じ書き方（path ＋ equals / notEquals / exists / empty / is / oneOf / matches / startsWith / endsWith /
 * contains / lt / lte / gt / gte。`{not: 条件}`・`{or: [条件, …]}`。並べて書けば「かつ」）。`of` は省略できる（いまの場所）。
 * `is` は値の種類（string・number・boolean・null・array・map。1 つか配列）で、値があれば必ず決まる（値が無ければ、`not` でも成り立たない）。
 * `path` に `$名前` を書くと、場所の値の代わりに名前の値（受け取った値・繰り返しの番号・ローカルな名前）を比べる（例 `{path: $index, gt: 0}`）。
 * 比べる値のローカルな名前（`$名前`）と場所の値（`{$copy: パス, $of: 名前}`）は、スカラーならその文字。値の配列を受け取る条件（oneOf・includesAny）では、
 * どちらの配列も要素を並べる（`oneOf: $allowed`・`oneOf: [{$copy: allowed}]`）。マップと、配列の中の配列・マップは、評価のときに定義のエラー。
 * 値 1 つと比べる条件（equals・notEquals・gt など）では、ローカルな名前の配列・マップは定義のエラー、場所の値の配列・マップは、今までどおり
 * 決められない（成り立たない）。配列・マップになる値は、値の種類の条件 is を前に並べて分ける。受け取った値（params）の配列は、今までどおり
 * 要素を並べ、値 1 つと比べる条件は先頭の要素と比べる。
 */

/** 値を読む場所の指定: どの束縛の（null＝いまの場所）・どの文書の出現の・どのパスか。 */
data class TemplateSite(val of: String? = null, val inDoc: DerivationSelector? = null, val path: YPath = emptyList())

/** ひな型の1ノード。 */
sealed interface Template {
    /** 決まった値（スカラー）。 */
    data class Literal(val value: Any?) : Template

    /** 名前の値（`$名前`）: 繰り返しの中の `$key` / `$index` / `$position`・受け取った値（params）・ローカルな名前（with・`$let`・`$bind`）。 */
    data class Param(val name: String) : Template

    /** 書いたとおりのマップ（値が「無い」項目は出力から落ちる）。 */
    data class MapOf(val entries: List<Pair<String, Template>>) : Template

    /** 書いたとおりの配列（値が「無い」要素は飛ばす）。 */
    data class ListOf(val items: List<Template>) : Template

    data class Copy(val site: TemplateSite) : Template

    /** 文字のひな型。with は計算した値を穴へ差し込む（名前 → ひな型。場所の値より先に埋まる）。 */
    data class Format(val template: String, val site: TemplateSite, val with: List<Pair<String, Template>> = emptyList()) : Template
    data class MapValue(val input: Template, val using: Map<String, String>) : Template
    data class First(val options: List<Template>) : Template

    /** 年月日をそろえる（pattern は出力の形。null＝yyyy-MM-dd）。 */
    data class DateOf(val input: Template, val pattern: String?) : Template

    /** 数として読む（pattern は出力の形＝DecimalFormat。null＝数の項、あれば その形の文字）。 */
    data class NumberOf(val input: Template, val pattern: String? = null) : Template

    /** 前後の空白を落とし、続く空白を 1 つにまとめる。 */
    data class TrimOf(val input: Template) : Template

    /** 名前の書き方をそろえる（style は camel・pascal・snake・kebab・constant。`SemanticExpression.nameCase`）。 */
    data class CaseOf(val input: Template, val style: String) : Template

    /** 値の式をいまの場所で計算する（R30-01。`of` の省略＝いまの場所、束縛は `of: 名前`）。 */
    data class ValueOf(val expr: ValueExpr) : Template

    /**
     * ビューの行（レポートの `$view`。R30-04）: 行＝{id, title, key, cells: [{column, value}], values: {列: 値}}。
     * `$where` の条件で行を絞り（条件はその行の上で見る）、`$one` なら最初の 1 行（無ければ「無い」）。行は呼び出し側が渡す。
     * params はビューの受け取る値（`$params`。名前 → ひな型。書いた場所で組み立て、スカラーの文字にして渡す。
     * 「無い」と空の文字は値を渡さない＝その値で絞らない。ビューの params に無い名前は、行の供給元が誤りにする）。
     */
    data class ViewRows(
        val view: String, val conditions: List<TemplateCondition> = emptyList(), val one: Boolean = false,
        val params: List<Pair<String, Template>> = emptyList(),
    ) : Template {
        companion object {
            const val ROW_ID = "id"
            const val ROW_TITLE = "title"
            const val ROW_KEY = "key"
            const val ROW_CELLS = "cells"
            const val ROW_VALUES = "values"

            /** 行のキー。行を作る `ReportRows` と、`$where` の比較値の検査（`TransformDef` の読み取り）が、この 1 つを使う。 */
            val ROW_KEYS = listOf(ROW_ID, ROW_TITLE, ROW_KEY, ROW_CELLS, ROW_VALUES)
        }
    }

    /**
     * 繰り返し。entries = true はマップの項目ごと（既定の出力もマップ）・false は配列の要素ごと。
     * flatten = true はどちらも、各項目から作った配列を連結して一つの配列にする。
     * rows があれば、場所の代わりにビューの行（`{$each: {$view: …}}`。レポート）を 1 行ずつ「いまの場所」にする。
     */
    data class Each(
        val site: TemplateSite, val entries: Boolean, val body: Template,
        val bind: String? = null, val flatten: Boolean = false,
        val rows: ViewRows? = null,
    ) : Template

    /** 並べて組む（`$zip`）。sites は行の名前 → 配列の場所。番号ごとの行（いまの場所）で body を組み立て、出力は配列。 */
    data class Zip(val sites: List<Pair<String, TemplateSite>>, val body: Template) : Template

    /**
     * 規則を当てる。with は規則へ渡す値（名前 → ひな型。規則の中では `$of: 名前` で読む）。値は書いた場所で計算する:
     * `{$apply: 規則, $with: …}` ならいまの場所、繰り返しの略記（`{$each: パス, $apply: 規則, $with: …}`。outer＝true）なら
     * 繰り返しを書いた場所（要素ではなく、その外側）。規則は外側の繰り返しの名前（`$bind`）を読めないので、
     * 入れ子をたどる規則が外側の事実（親の名前など）を要るときに渡す。
     */
    data class Apply(
        val rule: String, val site: TemplateSite, val with: List<Pair<String, Template>> = emptyList(), val outer: Boolean = false,
    ) : Template
    data class Concat(val parts: List<Template>) : Template

    /**
     * まとめる（`$group`）: input（配列）の要素を、by（要素をいまの場所にして計算したキー）が同じものごとにまとめ、
     * まとまり {key, items} をいまの場所にして body を組み立てる。出力は配列。
     */
    data class Group(val input: Template, val by: Template, val body: Template, val bind: String? = null) : Template

    /** {key, value} の並びからマップを作る（`$entries`。キーを計算で決めるマップ）。 */
    data class EntriesOf(val input: Template) : Template

    /** 導出・追加・変更の候補を検査して合成する。型の解決や参照の検査は別の段階で行う。 */
    data class Compose(val input: Template) : Template

    /** 組み立てたスキーマ文書の並びを、呼び出し側の共通の型解決へ渡す。 */
    data class SchemaModel(val input: Template, val uses: Boolean = false) : Template

    /** 組み立てた文書一式を既存の構造・参照・成立条件の検査へ渡す。 */
    data class Validate(val input: Template) : Template

    /**
     * 項目の定義 1 つを検査して、違反の文面の配列を返す（`$fieldIssues`）。input は {field, value, schemas, warnings} になるひな型。
     * `$validate` と違って止めない（結果を `$fail` に渡すか、`$let` で名前を付けて 1 件ずつ文面にする）。検査は呼び出し側が渡す。
     */
    data class FieldIssues(val input: Template) : Template

    /**
     * 文面を指定して変換を止める（`$fail`）。input は文面（文字）か文面の配列になるひな型で、「無い」と空の配列では何もしない。
     * 条件は外側の `$when` で書く。文面を作る `$format`・`$value` の format が埋まらないときは、黙って通さずエラーにする（評価器 SemanticTransform）。
     */
    data class Fail(val input: Template) : Template

    /**
     * 値に名前を付ける（`$let`）。bindings は、名前 → 値のひな型（書いた順に、いまの場所で 1 回ずつ組み立てる。後の値は前の名前を読める）。
     * 名前は body の中だけで読める（`$of: 名前`・`$名前`・`[$名前]`）。`$apply` で呼んだ規則の中からは読めない（規則へは `$with` で渡す）。
     */
    data class Let(val bindings: List<Pair<String, Template>>, val body: Template) : Template

    /** 条件に合うときだけ出す。 */
    data class Guarded(val conditions: List<TemplateCondition>, val inner: Template) : Template
}

/**
 * 条件1つ（where と同じ書き方）。operands は比べる値（決まった値か、受け取った値への参照）。
 * param があれば、場所（site）の値の代わりに、その名前の値（受け取った値・繰り返しの番号・ローカルな名前。`path: $index`）を比べる。
 */
data class TemplateTest(
    val site: TemplateSite,
    val kind: Kind,
    val op: CheckOp? = null,
    val operands: List<Template> = emptyList(),
    val flag: Boolean = true,
    val negated: Boolean = false,
    val param: String? = null,
    /** 値の種類の条件（`is`）で、合う種類。 */
    val kinds: List<ValueKind> = emptyList(),
) {
    enum class Kind { EQUALS, NOT_EQUALS, EXISTS, EMPTY, IS, TEST }
}

/** 条件の「または」（1つなら単独の条件）。 */
data class TemplateCondition(val alternatives: List<TemplateTest>)

/**
 * 名前を付けた規則。同じ名前の規則を複数書くと、上から順に条件（when）を調べ、最初に合ったものを使う。
 * with は受け取る値の名前（適用する側が `$with` で渡す。規則の中と条件で `$of: 名前`・`$名前` で読む）。同じ名前の規則は同じ名前を受け取る。
 * 変換が受け取る値（params）と同じ名前にはできない。
 */
data class TransformRule(val id: String, val conditions: List<TemplateCondition>, val build: Template, val with: List<String> = emptyList())

/** 変換の定義1件。 */
data class TransformDef(
    val id: String,
    val description: String?,
    /** 受け取る値の名前。 */
    val params: List<String>,
    /** クエリで選ぶときのスペック（null＝呼び出し側が渡した項1つが入力）。 */
    val from: QuerySpec?,
    val build: Template,
    val rules: List<TransformRule>,
    /**
     * 呼び出し側が渡す、名前の付いた場所（`$of: 名前` で読む。例 生成の `model`＝業務モデルを展開した形）。
     * クエリで付けた名前と同じく、宣言していない名前は定義の誤り。
     */
    val places: Set<String> = emptySet(),
) {
    companion object {
        private val TOP_KEYS = setOf("id", "name", "description", "params", "from", "build", "rules")
        private val RULE_KEYS = setOf("id", "when", "with", "build")
        private val PARAM_NAME = Regex("""[A-Za-z][A-Za-z0-9_]*""")

        /**
         * 繰り返しの中で使える名前（params に宣言しなくてよい）: key＝マップのキー・index＝0 始まりの番号・position＝1 始まりの番号
         * （`no` は YAML が真偽値に読むキーなので使わない）。
         */
        val LOOP_NAMES = setOf("key", "index", "position")

        private const val COPY = "\$copy"
        private const val FORMAT = "\$format"
        private const val MAP = "\$map"
        private const val FIRST = "\$first"
        private const val EACH = "\$each"
        private const val EACH_ENTRY = "\$eachEntry"
        private const val ZIP = "\$zip"
        private const val APPLY = "\$apply"
        private const val CONCAT = "\$concat"
        private const val THEN = "\$then"
        private const val OF = "\$of"
        private const val IN = "\$in"
        private const val USING = "\$using"
        private const val BUILD = "\$build"
        private const val AT = "\$at"
        private const val WHEN = "\$when"
        private const val DATE = "\$date"
        private const val NUMBER = "\$number"
        private const val TRIM = "\$trim"
        private const val CASE = "\$case"
        private const val VALUE = "\$value"
        private const val AS = "\$as"
        private const val WITH = "\$with"
        private const val VIEW = "\$view"
        private const val WHERE = "\$where"
        private const val ONE = "\$one"
        private const val PARAMS = "\$params"
        private const val BIND = "\$bind"
        private const val FLATTEN = "\$flatten"
        private const val GROUP = "\$group"
        private const val BY = "\$by"
        private const val ENTRIES = "\$entries"
        private const val COMPOSE = "\$compose"
        private const val SCHEMA_MODEL = "\$schemaModel"
        private const val SCHEMA_USES = "\$schemaUses"
        private const val VALIDATE = "\$validate"
        private const val FAIL = "\$fail"
        private const val LET = "\$let"
        private const val FIELD_ISSUES = "\$fieldIssues"
        private val PRIMARY = listOf(COPY, FORMAT, MAP, FIRST, EACH, EACH_ENTRY, ZIP, GROUP, APPLY, CONCAT, THEN, DATE, NUMBER, TRIM, CASE, VALUE, VIEW, ENTRIES, COMPOSE, SCHEMA_MODEL, SCHEMA_USES, VALIDATE, FAIL, LET, FIELD_ISSUES)
        private val DIRECTIVE_KEYS = PRIMARY + listOf(OF, IN, USING, BUILD, AT, WHEN, AS, WITH, WHERE, ONE, PARAMS, BIND, FLATTEN, BY)

        /** `$as`（日付の出力の形）に書ける文字: 年 y・月 M・日 d と区切り。 */
        private val DATE_PATTERN = Regex("""[yMd\-/.]+""")

        private val CONDITION_OPS = CheckOp.entries.filter { it != CheckOp.EQ && it != CheckOp.NE }
        private val CONDITION_KEYS = listOf("equals", "notEquals", "exists", "empty", ValueKind.KEY) + CONDITION_OPS.map { it.id }

        /**
         * buildWhere は、エラーの文面に出す build の場所（既定は `where.build`）。build を別のキーに書く呼び出し側
         * （生成の定義の `checks`）が、書いたキーの場所で報告するのに使う。
         */
        fun parse(raw: Any?, where: String = "transform", places: Set<String> = emptySet(), buildWhere: String = "$where.build"): TransformDef {
            val m = raw as? Map<*, *> ?: error("$where はobjectである必要があります")
            m.keys.map { it.toString() }.firstOrNull { it !in TOP_KEYS }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: ${TOP_KEYS.joinToString(", ")}）") }
            val id = m["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.id が必要です")
            val params = (m["params"] as? List<*>)?.map { it.toString() }
                ?: (if (m["params"] == null) emptyList() else error("$where.params は名前の配列である必要があります"))
            params.forEach { name ->
                require(PARAM_NAME.matches(name)) { "$where.params: 名前は英字で始まる英数字で書きます: $name" }
                require(name !in LOOP_NAMES) { "$where.params: $name は繰り返しの中で使う名前のため、宣言できません" }
            }
            val from = m["from"]?.let { f ->
                val fm = f as? Map<*, *> ?: error("$where.from はobject（{match: [...]}）である必要があります")
                require(fm["match"] != null) { "$where.from には match（クエリ）が必要です。入力の項を呼び出し側が渡す変換では、from を書きません" }
                QuerySpec.parse(fm, "$where.from").let { spec ->
                    // 変換はすべての行を相手にする——件数の上限は、書いたときだけ効かせる
                    if (fm["limit"] == null) spec.copy(limit = Int.MAX_VALUE) else spec
                }
            }
            val rules = (m["rules"] as? List<*>).orEmpty().mapIndexed { i, r ->
                val rm = r as? Map<*, *> ?: error("$where.rules[$i] はobjectである必要があります")
                rm.keys.map { it.toString() }.firstOrNull { it !in RULE_KEYS }
                    ?.let { error("$where.rules[$i]: 未知のキーです: $it（使えるキー: ${RULE_KEYS.joinToString(", ")}）") }
                val with = when (val w = rm["with"]) {
                    null -> emptyList()
                    is List<*> -> w.map { it.toString() }
                    else -> error("$where.rules[$i].with は受け取る値の名前の配列で書きます（例 [parent]）")
                }
                // エラーの文面に規則名を出す（番号だけでは、どの規則か分かりにくい）。ID の無い規則は、下で id のエラーにする
                val ruleLabel = rm["id"]?.toString()?.takeIf { it.isNotBlank() }?.let { "規則「$it」の" }.orEmpty()
                with.forEach { name ->
                    // 予約名: 繰り返しの中で使う名前（LOOP_NAMES）と、呼び出し側が渡す場所の名前（places。生成では model・element）
                    require(name !in LOOP_NAMES && name !in places) {
                        "$where.rules[$i].with: ${ruleLabel}受け取る値の名前「$name」は予約名です（予約名: ${(LOOP_NAMES + places).joinToString("・")}）。別の名前にします"
                    }
                    require(PARAM_NAME.matches(name)) { "$where.rules[$i].with: ${ruleLabel}受け取る値の名前は、英字で始まる英数字で書きます: $name" }
                    // 同じ名前だと、$名前 は params の値を、$of: 名前 は with の値を読む（黙って別の値を読む書き方を止める）
                    require(name !in params) {
                        "$where.rules[$i].with: ${ruleLabel}受け取る値の名前「$name」は、変換が受け取る値（params）の名前と重なります。別の名前にします"
                    }
                }
                require(with.toSet().size == with.size) { "$where.rules[$i].with: ${ruleLabel}受け取る値の名前に、同じ名前が 2 回あります" }
                TransformRule(
                    id = rm["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.rules[$i].id が必要です"),
                    conditions = parseConditions(rm["when"], "$where.rules[$i].when", indexNames = true),
                    build = parseTemplate(rm["build"] ?: error("$where.rules[$i].build が必要です"), "$where.rules[$i].build"),
                    with = with,
                )
            }
            val build = parseTemplate(m["build"] ?: error("$buildWhere が必要です"), buildWhere)
            val def = TransformDef(id, m["description"]?.toString(), params, from, build, rules, places)
            def.requireClosed(where)
            return def
        }

        /**
         * ひな型だけの変換定義（P31・R31-03。スキーマの `scaffold` など、クエリも規則も受け取る値も持たず、呼び出し側が渡した
         * 項1つを「いまの場所」として組み立てるもの）。宣言の点検は、ふつうの変換定義と同じ。
         */
        fun ofTemplate(id: String, raw: Any?, where: String): TransformDef {
            val def = TransformDef(id, null, emptyList(), null, parseTemplate(raw, where), emptyList())
            def.requireClosed(where)
            return def
        }

        /** ひな型のパース。 */
        fun parseTemplate(raw: Any?, where: String): Template = when (raw) {
            is Map<*, *> -> parseMap(raw, where)
            is List<*> -> Template.ListOf(raw.mapIndexed { i, e -> parseTemplate(e, "$where[$i]") })
            is String -> parseString(raw)
            else -> Template.Literal(raw)
        }

        /** 文字列: `$名前` は受け取った値への参照・先頭の `$$` は文字 `$`。 */
        private fun parseString(raw: String): Template = when {
            raw.startsWith("\$\$") -> Template.Literal(raw.substring(1))
            raw.startsWith("\$") && PARAM_NAME.matches(raw.substring(1)) -> Template.Param(raw.substring(1))
            else -> Template.Literal(raw)
        }

        private fun unescape(text: String): String = if (text.startsWith("\$\$")) text.substring(1) else text

        private fun parseMap(m: Map<*, *>, where: String): Template {
            val keys = m.keys.map { it.toString() }
            val directives = keys.filter { it.startsWith("\$") && !it.startsWith("\$\$") }
            directives.firstOrNull { it !in DIRECTIVE_KEYS }
                ?.let { error("$where: 未知の指示です: $it（使える指示: ${DIRECTIVE_KEYS.joinToString(", ")}。出力のキーを \$ で始めるときは \$\$ と書きます）") }
            val conditions = parseConditions(m[WHEN], "$where.$WHEN", indexNames = true)
            fun guarded(t: Template): Template = if (conditions.isEmpty()) t else Template.Guarded(conditions, t)

            val primary = directives.filter { it in PRIMARY }
            if (primary.isEmpty()) {
                // 書いたとおりのマップ（$when だけは添えられる）
                directives.firstOrNull { it != WHEN }?.let { error("$where: $it は、指示（${PRIMARY.joinToString(" / ")}）と一緒に書きます") }
                val entries = m.entries.filter { it.key.toString() != WHEN }
                    .map { (k, v) -> unescape(k.toString()) to parseTemplate(v, "$where.$k") }
                return guarded(Template.MapOf(entries))
            }
            // $each / $eachEntry / $zip / $group は、繰り返す中身として $apply を取れる（それ以外は、指示は1つだけ）
            val main = primary.firstOrNull { it == EACH || it == EACH_ENTRY || it == ZIP || it == GROUP } ?: primary.first()
            keys.firstOrNull { !it.startsWith("\$") || it.startsWith("\$\$") }
                ?.let { error("$where: 指示（$main）と、出力のキー（$it）は一緒に書けません") }
            fun allow(vararg modifiers: String) {
                directives.firstOrNull { it != main && it != WHEN && it !in modifiers }
                    ?.let { error("$where: $main と $it は一緒に書けません") }
            }
            fun site(pathRaw: Any?, pathWhere: String): TemplateSite {
                val text = pathRaw?.toString() ?: ""
                // [$名前]: 名前の値で、配列要素かマップのキーを指定する（comments[$row].body・current[$key]）
                val path = if (text == "." || text.isBlank()) emptyList() else runCatching { StepPaths.parse(unescape(text), strict = false) }
                    .getOrElse { error("$pathWhere: パスとして読めません: $text") }
                return TemplateSite(
                    of = m[OF]?.toString()?.takeIf { it.isNotBlank() },
                    inDoc = ValueExpr.parseSelector(m[IN], "$where.$IN"),
                    path = path,
                )
            }
            // 規則へ渡す値（$apply と一緒にだけ書ける）
            fun applyWith(): List<Pair<String, Template>> {
                val raw = m[WITH] ?: return emptyList()
                if (!m.containsKey(APPLY)) error("$where: $WITH は $APPLY（規則へ渡す値）か \$format（穴へ差し込む値）と一緒に書きます")
                val wm = raw as? Map<*, *> ?: error("$where.$WITH は {規則が受け取る名前: ひな型} で書きます")
                return wm.entries.map { (k, v) -> k.toString() to parseTemplate(v, "$where.$WITH.$k") }
            }
            return guarded(
                when (main) {
                    COPY -> { allow(OF, IN); Template.Copy(site(m[COPY], "$where.$COPY")) }
                    FORMAT -> {
                        allow(OF, IN, AT, WITH)
                        val with = m[WITH]?.let { raw ->
                            val wm = raw as? Map<*, *> ?: error("$where.$WITH は {穴の名前: ひな型} で書きます")
                            wm.entries.map { (k, v) -> k.toString() to parseTemplate(v, "$where.$WITH.$k") }
                        }.orEmpty()
                        Template.Format(m[FORMAT]?.toString() ?: error("$where.$FORMAT は文字列で書きます"), site(m[AT], "$where.$AT"), with)
                    }
                    DATE -> {
                        allow(AS)
                        val pattern = m[AS]?.toString()?.also { p ->
                            require(DATE_PATTERN.matches(p) && 'y' in p) {
                                "$where.$AS は年月日の形（y・M・d と区切り。例 yyyyMMdd・yyyy-MM）で書きます: $p"
                            }
                        }
                        Template.DateOf(parseTemplate(m[DATE], "$where.$DATE"), pattern)
                    }
                    NUMBER -> {
                        allow(AS)
                        val pattern = m[AS]?.toString()?.also { p ->
                            // 数の形: 桁の印（0 か #）を含む DecimalFormat のパターン
                            val readable = p.any { it == '0' || it == '#' } && runCatching { DecimalFormat(p) }.isSuccess
                            if (!readable) error("$where.$AS は数の形（DecimalFormat のパターン。例 00・#,##0）で書きます: $p")
                        }
                        Template.NumberOf(parseTemplate(m[NUMBER], "$where.$NUMBER"), pattern)
                    }
                    TRIM -> { allow(); Template.TrimOf(parseTemplate(m[TRIM], "$where.$TRIM")) }
                    ENTRIES -> { allow(); Template.EntriesOf(parseTemplate(m[ENTRIES], "$where.$ENTRIES")) }
                    COMPOSE -> { allow(); Template.Compose(parseTemplate(m[COMPOSE], "$where.$COMPOSE")) }
                    SCHEMA_MODEL -> { allow(); Template.SchemaModel(parseTemplate(m[SCHEMA_MODEL], "$where.$SCHEMA_MODEL")) }
                    SCHEMA_USES -> { allow(); Template.SchemaModel(parseTemplate(m[SCHEMA_USES], "$where.$SCHEMA_USES"), uses = true) }
                    VALIDATE -> { allow(); Template.Validate(parseTemplate(m[VALIDATE], "$where.$VALIDATE")) }
                    FIELD_ISSUES -> {
                        allow()
                        // 書いた時点で分かる形の誤り（マップでない入力）は、読み込みの段階で止める。キーの検査は、組み立てた後に検査の側が行う
                        val raw = m[FIELD_ISSUES]
                        if (raw !is Map<*, *>) error("$where.$FIELD_ISSUES は {field: 項目の定義, value: 値, schemas: […], warnings: true} で書きます（field は必須）")
                        Template.FieldIssues(parseTemplate(raw, "$where.$FIELD_ISSUES"))
                    }
                    LET -> {
                        allow(BUILD)
                        val raw = (m[LET] as? Map<*, *>)?.takeIf { it.isNotEmpty() }
                            ?: error("$where.$LET は {名前: ひな型, …}（1つ以上）で書きます")
                        val bindings = raw.entries.map { (k, v) ->
                            val name = k.toString()
                            require(PARAM_NAME.matches(name)) { "$where.$LET: 名前は英字で始まる英数字で書きます: $name" }
                            name to parseTemplate(v, "$where.$LET.$name")
                        }
                        if (!m.containsKey(BUILD)) error("$where: $LET には、$BUILD（名前を読む本体のひな型）が必要です")
                        Template.Let(bindings, parseTemplate(m[BUILD], "$where.$BUILD"))
                    }
                    FAIL -> { allow(); Template.Fail(parseTemplate(m[FAIL], "$where.$FAIL").also { requireMessage(m[FAIL], "$where.$FAIL") }) }
                    CASE -> {
                        allow(AS)
                        val style = m[AS]?.toString()?.takeIf { it in NameCase.STYLES }
                            ?: error("$where.$AS は名前の書き方（${NameCase.STYLES.joinToString("・")}）で書きます: ${m[AS]}")
                        Template.CaseOf(parseTemplate(m[CASE], "$where.$CASE"), style)
                    }
                    VALUE -> { allow(); Template.ValueOf(ValueExpr.parse(m[VALUE], "$where.$VALUE", current = true)) }
                    VIEW -> {
                        // ビューの行（レポート）: $where＝行の上の条件、$one＝最初の 1 行、$params＝ビューの受け取る値
                        allow(WHERE, ONE, PARAMS)
                        val one = when (val o = m[ONE]) {
                            null -> false
                            is Boolean -> o
                            else -> error("$where.$ONE は true / false で書きます")
                        }
                        val conditions = parseConditions(m[WHERE], "$where.$WHERE", indexNames = true)
                        // $where の条件は、絞り込むビューの行を「いまの場所」にして調べる。比較値の {$copy: パス} も、$of が無ければその行から読む。
                        // 行の中のパス（values.列名 など）は同じ行の列との比較で、正しい書き方。行に無い名前（{$copy: ref}）と行そのもの（{$copy: .}）は、
                        // 行の外の値（規則が受け取った値・繰り返しの要素）を読むつもりの書き方で、条件に合う行が黙って 0 件になる。読み込みの段階で止める
                        conditions.forEachIndexed { i, condition ->
                            val at = "$where.$WHERE" + if (m[WHERE] is List<*>) "[$i]" else ""
                            condition.alternatives.flatMap { it.operands }.filterIsInstance<Template.Copy>()
                                .firstOrNull { it.site.of == null && it.site.path.firstOrNull() !in Template.ViewRows.ROW_KEYS }
                                ?.let { copy ->
                                    val written = if (copy.site.path.isEmpty()) "." else StepPaths.pretty(copy.site.path)
                                    error(
                                        "$at: $WHERE の比較値の {$COPY: $written} は、絞り込むビューの行（${Template.ViewRows.ROW_KEYS.joinToString("・")}）の中のパスではありません。" +
                                            "行の外の値と比べるには $OF が必要です。どこから読むかを $OF: 名前（規則の with の名前・$BIND の名前・渡される場所の名前）で書きます（例 {$COPY: ., $OF: ref}）。" +
                                            "同じ行の列と比べるなら、values.列名 のように行の中のパスを書きます（例 {$COPY: values.列名}）",
                                    )
                                }
                        }
                        // $params: ビューの受け取る値（名前 → ひな型）。値は $view を書いた場所で組み立てる（行の上ではない）
                        val params = m[PARAMS]?.let { raw ->
                            val pm = (raw as? Map<*, *>)?.takeIf { it.isNotEmpty() }
                                ?: error("$where.$PARAMS は {ビューの受け取る値の名前: ひな型} で書きます（例 {entity: {\$copy: id}}）")
                            pm.entries.map { (k, v) ->
                                val name = k.toString()
                                require(PARAM_NAME.matches(name)) { "$where.$PARAMS: 名前は英字で始まる英数字で書きます: $name" }
                                name to parseTemplate(v, "$where.$PARAMS.$name")
                            }
                        }.orEmpty()
                        Template.ViewRows(
                            m[VIEW]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where.$VIEW にはビューの ID を書きます"),
                            conditions, one, params,
                        )
                    }
                    MAP -> {
                        allow(USING)
                        val using = (m[USING] as? Map<*, *>)?.entries?.associate { (k, v) -> k.toString() to v.toString() }
                            ?: error("$where.$USING（置き換えの辞書）が必要です")
                        Template.MapValue(parseTemplate(m[MAP], "$where.$MAP"), using)
                    }
                    FIRST -> {
                        allow()
                        val list = (m[FIRST] as? List<*>)?.takeIf { it.isNotEmpty() } ?: error("$where.$FIRST はひな型の配列（1つ以上）である必要があります")
                        Template.First(list.mapIndexed { i, e -> parseTemplate(e, "$where.$FIRST[$i]") })
                    }
                    EACH, EACH_ENTRY, ZIP -> {
                        when (main) {
                            EACH -> allow(OF, IN, BUILD, APPLY, WITH, BIND, FLATTEN)
                            EACH_ENTRY -> allow(OF, IN, BUILD, APPLY, WITH, BIND, FLATTEN)
                            else -> allow(OF, IN, BUILD, APPLY, WITH)
                        }
                        val bind = if (m.containsKey(BIND)) {
                            (m[BIND] as? String)?.takeIf { PARAM_NAME.matches(it) && it !in LOOP_NAMES }
                                ?: error("$where.$BIND は英字で始まる名前で書きます（key・index・position は予約名です）")
                        } else null
                        val flatten = if (m.containsKey(FLATTEN)) m[FLATTEN] as? Boolean
                            ?: error("$where.$FLATTEN は true / false で書きます") else false
                        val body = when {
                            m.containsKey(BUILD) && m.containsKey(APPLY) -> error("$where: $BUILD と $APPLY は、どちらか一方を書きます")
                            m.containsKey(BUILD) -> parseTemplate(m[BUILD], "$where.$BUILD").also { applyWith() }
                            m.containsKey(APPLY) -> Template.Apply(ruleName(m[APPLY], "$where.$APPLY"), TemplateSite(), applyWith(), outer = true)
                            else -> error("$where: $main には、$BUILD（ひな型）か $APPLY（規則名）が必要です")
                        }
                        if (main == ZIP) {
                            val columns = (m[ZIP] as? Map<*, *>)?.takeIf { it.isNotEmpty() }
                                ?: error("$where.$ZIP は {行の名前: 配列のパス, …} で書きます（例 {mhp: \"params[0]\", mmp: \"params[1]\"}）")
                            Template.Zip(columns.entries.map { (k, v) -> k.toString() to site(v, "$where.$ZIP.$k") }, body)
                        } else if (main == EACH && m[main] is Map<*, *>) {
                            // 源にビューの行（{$view: …, $where: …}）。of / in は書けない
                            if (m.containsKey(OF) || m.containsKey(IN)) error("$where: ビューの行を繰り返すときは $OF / $IN を書きません")
                            val rows = parseTemplate(m[main], "$where.$main") as? Template.ViewRows
                                ?: error("$where.$main はパスか、ビューの行（{\$view: ビューID, \$where: [条件]}）で書きます")
                            if (rows.one) error("$where.$main: ビューの行を繰り返すときは \$one を書きません")
                            Template.Each(TemplateSite(), entries = false, body = body, bind = bind, flatten = flatten, rows = rows)
                        } else {
                            Template.Each(site(m[main], "$where.$main"), entries = main == EACH_ENTRY, body = body, bind = bind, flatten = flatten)
                        }
                    }
                    GROUP -> {
                        allow(OF, IN, BY, BUILD, APPLY, WITH, BIND)
                        // まとめる配列: パス（$of / $in を添えられる）か、配列になるひな型（$concat など）
                        val input = when (val raw = m[GROUP]) {
                            is String -> Template.Copy(site(raw, "$where.$GROUP"))
                            else -> {
                                if (m.containsKey(OF) || m.containsKey(IN)) error("$where: \$group にひな型を書くときは $OF / $IN を書きません（ひな型の中に書きます）")
                                parseTemplate(raw, "$where.$GROUP")
                            }
                        }
                        val by = parseTemplate(m[BY] ?: error("$where: \$group には $BY（まとめるキーのひな型）が必要です"), "$where.$BY")
                        val body = when {
                            m.containsKey(BUILD) && m.containsKey(APPLY) -> error("$where: $BUILD と $APPLY は、どちらか一方を書きます")
                            m.containsKey(BUILD) -> parseTemplate(m[BUILD], "$where.$BUILD").also { applyWith() }
                            m.containsKey(APPLY) -> Template.Apply(ruleName(m[APPLY], "$where.$APPLY"), TemplateSite(), applyWith(), outer = true)
                            else -> error("$where: \$group には、$BUILD（ひな型）か $APPLY（規則名）が必要です")
                        }
                        val bind = if (m.containsKey(BIND)) {
                            (m[BIND] as? String)?.takeIf { PARAM_NAME.matches(it) && it !in LOOP_NAMES }
                                ?: error("$where.$BIND は英字で始まる名前で書きます（key・index・position は予約名です）")
                        } else null
                        Template.Group(input, by, body, bind)
                    }
                    APPLY -> { allow(OF, IN, AT, WITH); Template.Apply(ruleName(m[APPLY], "$where.$APPLY"), site(m[AT], "$where.$AT"), applyWith()) }
                    CONCAT -> {
                        allow()
                        val list = m[CONCAT] as? List<*> ?: error("$where.$CONCAT はひな型の配列である必要があります")
                        Template.Concat(list.mapIndexed { i, e -> parseTemplate(e, "$where.$CONCAT[$i]") })
                    }
                    else -> {  // $then
                        allow()
                        require(conditions.isNotEmpty()) { "$where: $THEN は $WHEN（条件）と一緒に書きます" }
                        parseTemplate(m[THEN], "$where.$THEN")
                    }
                }
            )
        }

        /**
         * `$fail` の値のうち、書いた時点で文面にならないと分かる形（空の文字・文字でない決まった値・書いたとおりのマップ・配列の中の配列）を
         * 読み込みの段階で止める。条件つきの値（`$when` と `$then`）と `$first` の選択肢は、その中も見る。
         * それ以外の指示（`$format`・`$each` など）の結果は、評価のときに同じ規則で調べる（SemanticTransform）。
         * raw は、ひな型として読めることを検証した後の、書かれたままの値（エラーの場所を、書いたキーのとおりに出すため）。
         */
        private fun requireMessage(raw: Any?, where: String, inList: Boolean = false) {
            val expected = "\$fail は、文面（空でない文字）か、文面の配列で書きます"
            when (raw) {
                is Map<*, *> -> {
                    val keys = raw.keys.map { it.toString() }
                    when {
                        THEN in keys -> requireMessage(raw[THEN], "$where.$THEN", inList)
                        FIRST in keys -> (raw[FIRST] as? List<*>)?.forEachIndexed { i, option -> requireMessage(option, "$where.$FIRST[$i]", inList) }
                        keys.none { it in PRIMARY } -> error("$where: $expected（マップは書けません。条件は \$when、文面の組み立ては \$format で書きます）")
                    }
                }
                is List<*> ->
                    if (inList) error("$where: $expected（配列の中に配列は書けません）")
                    else raw.forEachIndexed { i, item -> requireMessage(item, "$where[$i]", inList = true) }
                // `$名前`（受け取った値）は、評価のときに調べる
                is String -> require(raw.isNotBlank()) { "$where: $expected（文面が空です）" }
                else -> error("$where: $expected（${if (raw == null) "文面が空です" else "文字ではない値です: $raw"}）")
            }
        }

        private fun ruleName(raw: Any?, where: String): String =
            raw?.toString()?.takeIf { it.isNotBlank() } ?: error("$where には規則名を書きます")

        /**
         * 条件（1つ、または並べて「かつ」）。indexNames は、条件の path に `[$名前]`（名前の値で配列要素・マップのキーを指定する）を書けるか。
         * 書けるのは、名前の宣言を検査する入口（変換定義と操作）だけ。名前を受け取らない入口（レンズの絞り込み・列の each.where）では、
         * 今までどおりパスとして読めないエラーにする（読めない名前を、黙って「無い」にしない）。
         */
        fun parseConditions(raw: Any?, where: String, indexNames: Boolean = false): List<TemplateCondition> = when (raw) {
            null -> emptyList()
            is List<*> -> raw.mapIndexed { i, e -> parseCondition(e, "$where[$i]", indexNames) }
            else -> listOf(parseCondition(raw, where, indexNames))
        }

        private fun parseCondition(raw: Any?, where: String, indexNames: Boolean): TemplateCondition {
            val m = raw as? Map<*, *> ?: error("$where は条件のobjectである必要があります")
            if (m.containsKey("or")) {
                if (m.size != 1) error("$where: or は単独で書きます（{or: [条件, ...]}）")
                val list = (m["or"] as? List<*>)?.takeIf { it.size >= 2 } ?: error("$where.or は条件の配列（2つ以上）である必要があります")
                return TemplateCondition(list.mapIndexed { i, e -> parseLeaf(e, "$where.or[$i]", indexNames) })
            }
            return TemplateCondition(listOf(parseLeaf(raw, where, indexNames)))
        }

        private fun parseLeaf(raw: Any?, where: String, indexNames: Boolean): TemplateTest {
            val m = raw as? Map<*, *> ?: error("$where は条件のobjectである必要があります")
            if (m.containsKey("or")) error("$where: or の入れ子は書けません（入れ子は1段まで）")
            if (m.containsKey("not")) {
                if (m.size != 1) error("$where: not は単独で書きます（{not: 条件}）")
                val inner = m["not"] as? Map<*, *> ?: error("$where.not は条件のobjectである必要があります")
                if (inner.containsKey("not") || inner.containsKey("or")) error("$where.not の中に not / or は書けません（入れ子は1段まで）")
                return parseLeaf(inner, "$where.not", indexNames).copy(negated = true)
            }
            val allowed = setOf("of", "in", "path") + CONDITION_KEYS
            m.keys.map { it.toString() }.firstOrNull { it !in allowed }
                ?.let { error("$where: 未知のキーです: $it（使えるキー: ${allowed.joinToString(", ")}）") }
            val given = CONDITION_KEYS.filter { ValueKind.written(m, it) }
            if (given.size != 1) error("$where: 条件（${CONDITION_KEYS.joinToString(" / ")}）のいずれか一つが必要です")
            val pathText = m["path"]?.toString() ?: ""
            // path: $名前 は、場所の値の代わりに名前の値（受け取った値・繰り返しの番号・ローカルな名前）を比べる
            val param = (parseString(pathText) as? Template.Param)?.name
            if (param != null && (m["of"] != null || m["in"] != null)) error("$where: path に \$$param を書くときは of / in を書きません")
            val site = TemplateSite(
                of = m["of"]?.toString()?.takeIf { it.isNotBlank() },
                inDoc = ValueExpr.parseSelector(m["in"], "$where.in"),
                path = when {
                    param != null || pathText == "." || pathText.isBlank() -> emptyList()
                    // パスの [$名前]（名前の値で配列要素・マップのキーを指定する）は、名前の宣言を検査する入口でだけ読む
                    indexNames -> StepPaths.parse(unescape(pathText), strict = false)
                    else -> parseYPath(unescape(pathText))
                },
            )
            fun flag(key: String): Boolean = m[key] as? Boolean ?: error("$where.$key は true / false で書きます")
            // 比べる値: 決まった値・受け取った値（$名前）・別の場所の値（{$copy: パス, $of: 名前}。例 外側の要素の ID と比べる）
            fun operand(v: Any?): Template = when (v) {
                is String -> parseString(v)
                is Map<*, *> -> parseTemplate(v, "$where.値").also {
                    require(it is Template.Copy) { "$where: 比べる値に書ける場所の指示は {\$copy: パス, \$of: 名前} だけです" }
                }
                else -> Template.Literal(v)
            }
            return when (val key = given.single()) {
                "equals" -> TemplateTest(site, TemplateTest.Kind.EQUALS, operands = listOf(operand(m[key])), param = param)
                "notEquals" -> TemplateTest(site, TemplateTest.Kind.NOT_EQUALS, operands = listOf(operand(m[key])), param = param)
                "exists" -> TemplateTest(site, TemplateTest.Kind.EXISTS, flag = flag(key), param = param)
                "empty" -> TemplateTest(site, TemplateTest.Kind.EMPTY, flag = flag(key), param = param)
                ValueKind.KEY -> TemplateTest(site, TemplateTest.Kind.IS, param = param, kinds = ValueKind.parse(m[key], "$where.$key"))
                else -> {
                    val op = CheckOp.parse(key, where)
                    val v = m[key]
                    val operands = when {
                        v is List<*> -> v.map(::operand)
                        v is Map<*, *> && "\$copy" !in v -> error("$where.$key は決まった値か、受け取った値（\$名前）か、場所の値（{\$copy: パス, \$of: 名前}）で書きます")
                        else -> listOf(operand(v))
                    }
                    operands.filterIsInstance<Template.Literal>().forEach { op.requireValidOperand(it.value.toString(), "$where.$key") }
                    TemplateTest(site, TemplateTest.Kind.TEST, op = op, operands = operands, param = param)
                }
            }
        }
    }

    /**
     * 使っている規則名と名前が、すべて宣言されていること（定義の段階で点検する）。名前は、その場所で読める範囲で調べる:
     * `$of` は、クエリの束縛名・渡される場所・ローカルな名前（with・`$let`・`$bind`）。`$名前` と `[$名前]` は、繰り返しの名前・params・ローカルな名前。
     * `$let` の名前が、既に読める名前と重ならないことと、繰り返しの `$bind` の名前が params と重ならないことも、ここで調べる
     * （規則の with と params の重なりは、規則を読むところで調べる）。
     */
    private fun requireClosed(where: String) {
        val ruleIds = rules.map { it.id }.toSet()
        // 同じ名前の規則は、同じ名前の値を受け取る（当てる側は、どれが選ばれても同じ値を渡す）
        val ruleWith = rules.groupBy { it.id }.mapValues { (id, rs) ->
            val first = rs.first().with.toSet()
            rs.firstOrNull { it.with.toSet() != first }?.let { error("$where: 規則「$id」は、同じ名前の規則で受け取る値（with）が違います（${first.joinToString(", ").ifEmpty { "なし" }} と ${it.with.joinToString(", ").ifEmpty { "なし" }}）") }
            first
        }
        val queryBinds = from?.binds.orEmpty().toSet()
        val binds = queryBinds + places
        fun checkBindings(t: Template, received: Set<String> = emptySet()) {
            (t.bindNames() - received).forEach { name ->
                require(name in binds) { "$where: \$of / of の「$name」は、from のクエリで付けた名前ではありません（渡される場所の名前: ${places.joinToString("・").ifEmpty { "なし" }}。繰り返しの \$bind と \$let の名前は、その中だけで使えます）" }
            }
        }
        fun readable(name: String, local: LocalNames): Boolean = name in params || name in LOOP_NAMES || name in local
        fun localHint(local: LocalNames): String =
            "ここで読める名前: ${(params + local.names).distinct().joinToString("・").ifEmpty { "なし" }}。繰り返しの中では key・index・position"
        fun requireIndexNames(names: List<String>, local: LocalNames) = names.forEach { name ->
            require(readable(name, local)) {
                "$where: パスの [\$$name] の名前「$name」が宣言されていません（${localHint(local)}。[\$名前] は、名前の値で配列要素かマップのキーを指定します）"
            }
        }
        fun conditions(list: List<TemplateCondition>, local: LocalNames) = list.forEach { c ->
            c.alternatives.forEach { test ->
                (test.operands.filterIsInstance<Template.Param>().map { it.name } + listOfNotNull(test.param)).forEach { name ->
                    require(readable(name, local)) { "$where: 条件の「\$$name」が params に宣言されていません（${localHint(local)}）" }
                }
                requireIndexNames(test.site.path.filterIsInstance<ParamIndex>().map { it.name }, local)
                test.operands.filterIsInstance<Template.Copy>().forEach { requireIndexNames(it.indexNames(), local) }
            }
        }
        fun check(t: Template, start: LocalNames, label: String) {
            t.forEachNested(start) { node, local ->
                when (node) {
                    is Template.Param -> require(readable(node.name, local)) {
                        "$where: 受け取る値「\$${node.name}」が params に宣言されていません（${localHint(local)}。文字 \$ で始まる値は \$\$ と書きます）"
                    }
                    is Template.ViewRows -> conditions(node.conditions, local)
                    is Template.Guarded -> conditions(node.conditions, local)
                    is Template.Apply -> {
                        require(node.rule in ruleIds) { "$where: 規則「${node.rule}」が rules にありません（ある規則: ${ruleIds.joinToString(", ").ifEmpty { "なし" }}）" }
                        val expected = ruleWith.getValue(node.rule)
                        val given = node.with.map { it.first }.toSet()
                        require(given == expected) {
                            "$where: 規則「${node.rule}」へ渡す値（\$with）が、規則の受け取る値（with）と合いません（渡す: ${given.joinToString(", ").ifEmpty { "なし" }}・受け取る: ${expected.joinToString(", ").ifEmpty { "なし" }}）"
                        }
                    }
                    else -> Unit
                }
                requireIndexNames(node.indexNames(), local)
            }
            // $let の名前は、予約名・受け取る値・クエリの束縛名・外側のローカルな名前と重ねられない。$bind の名前は、受け取る値と重ねられない
            t.requireLetNames(
                "$where: $label", start,
                bindTaken = { name -> if (name in params) "変換が受け取る値（params）の名前" else null },
            ) { name ->
                when (name) {
                    in LOOP_NAMES -> "繰り返しの中で使う名前（予約名）"
                    in places -> "渡される場所の名前（予約名）"
                    in params -> "変換が受け取る値（params）の名前"
                    in queryBinds -> "from のクエリで付けた束縛名"
                    else -> null
                }
            }
        }
        checkBindings(build)
        check(build, LocalNames(), "")
        rules.forEach { r ->
            val received = LocalNames.received(r.with)
            checkBindings(Template.Guarded(r.conditions, r.build), r.with.toSet())
            conditions(r.conditions, received)
            check(r.build, received, "規則「${r.id}」の ")
        }
    }

    /**
     * build と、そこから `$apply` でたどれる規則が `$of` / `of` で読む、渡される場所（places）の名前。
     * 呼び出し側が、その入口では渡せない場所を読む定義を、読み込みの段階で止めるのに使う（生成の定義の `checks` の `element`）。
     */
    fun placesRead(): Set<String> {
        val read = LinkedHashSet<String>()
        val seen = HashSet<String>()
        val pending = ArrayDeque<String>()
        fun visit(t: Template, received: Set<String>) {
            read += t.bindNames { rule -> if (seen.add(rule)) pending += rule } - received
        }
        visit(build, emptySet())
        while (pending.isNotEmpty()) {
            val id = pending.removeFirst()
            rules.filter { it.id == id }.forEach { visit(Template.Guarded(it.conditions, it.build), it.with.toSet()) }
        }
        return read.filterTo(LinkedHashSet()) { it in places }
    }
}
