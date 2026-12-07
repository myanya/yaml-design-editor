package dev.toros.yde.workspace

import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 生成の `$fieldIssues`（項目の定義 1 つと、その値 1 つの検査）: 本体と同じ検査（読み取り・スキーマの定義の検査・メタスキーマによる定義の検証・
 * 構造の検証）の違反の文面を、前置きを付けずに配列で返す。入力エラーと schemas の側のエラーは、項目の違反にせず、定義のエラーにする。
 */
class GenerationFieldIssuesTest {
    private val d = "$"

    private fun issues(input: String): List<Any?> = (YamlIO.toAny(SchemaModels.fieldIssues(YamlIO.parse(input.trimIndent())!!)) as List<*>)

    private fun definitionError(input: String): String = assertFailsWith<RuntimeException> { issues(input) }.message!!

    private val common = "schemas: [{ id: common, kind: library, definitions: { title: { type: string, maxLength: 200 } } }]"

    @Test
    fun `定義の違反は 本体の文面のまま 前置きなしで返る`() {
        assertEquals(emptyList(), issues("field: { type: string, pattern: '[a-z]+', maxLength: 20 }"))
        // スキーマの定義の検査
        assertEquals(listOf("pattern が正規表現として不正です: ("), issues("field: { type: string, pattern: '(' }"))
        assertEquals(listOf("format が数の形（DecimalFormat）として読めません: #,##0.0.0"), issues("field: { type: int, format: '#,##0.0.0' }"))
        assertEquals(listOf("format が日付の形（DateTimeFormatter）として読めません: yyyy-QQ-bb{"), issues("field: { type: date, format: 'yyyy-QQ-bb{' }"))
        assertEquals(
            listOf("unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）"),
            issues("field: { type: array, item: { type: string }, unique: [name] }"),
        )
        assertEquals(listOf("min が max を超えています"), issues("field: { type: int, min: 5, max: 1 }"))
        assertEquals(listOf("minLength / maxLength は string / text 型でのみ使用できます"), issues("field: { type: int, maxLength: 3 }"))
        // 読み取りのエラー（読み取れない定義は、その 1 件で終わる）
        assertEquals(listOf("unique は true か、比べる項目のキーの一覧で書きます: abc"), issues("field: { type: array, item: { type: string }, unique: abc, pattern: '(' }"))
        // 数で書く制約（minLength・maxLength・min・max・rows）に書いた、数でない値も、読み取りのエラー（書いていないのと同じにしない）
        assertEquals(listOf("maxLength は整数で書きます: abc"), issues("field: { type: string, maxLength: abc }"))
        assertEquals(listOf("maxLength は整数で書きます: abc"), issues("field: { type: string, pattern: '(', min: 1, maxLength: abc }"))
        assertEquals(listOf("minLength は整数で書きます: 1.5"), issues("field: { type: string, minLength: 1.5 }"))
        assertEquals(listOf("maxLength は整数で書きます: 10（数ではなく、文字として読まれています）"), issues("field: { type: string, maxLength: '10' }"))
        assertEquals(listOf("min は数で書きます: abc"), issues("field: { type: int, min: abc }"))
        assertEquals(listOf("max は数で書きます: abc"), issues("field: { type: number, max: abc }"))
        assertEquals(listOf("rows は整数で書きます: many"), issues("field: { type: string, rows: many }"))
        // メタスキーマによる定義の検証（読み取りは、真偽値でない required を false として読む）
        assertEquals(listOf("「必須」は真偽値である必要があります（現在値: abc）"), issues("field: { type: string, required: abc }"))
        // 違反は、すべて集める（定義の検査 → メタスキーマの順）
        assertEquals(
            listOf("min / max は int / number 型でのみ使用できます", "pattern が正規表現として不正です: (", "「必須」は真偽値である必要があります（現在値: abc）"),
            issues("field: { type: string, pattern: '(', min: 1, required: abc }"),
        )
        // 書いた key は読まない（内部の固定のキーで検査する）。key が無くても、長い説明の文字でも同じ
        assertEquals(listOf("pattern が正規表現として不正です: ("), issues("field: { key: 'オーバーライド COR-900 の pattern', type: string, pattern: '(' }"))
    }

    @Test
    fun `子の定義の違反には 項目からの相対の場所が付く`() {
        assertEquals(
            listOf("item.name: pattern が正規表現として不正です: (", "item.fields[1]: 「必須」は真偽値である必要があります（現在値: x）"),
            issues("field: { type: array, item: { type: object, fields: [{ key: name, type: string, pattern: '(' }, { key: n, type: string, required: x }] } }"),
        )
        // 読み取りのエラーは、子の定義でも、場所の付かない 1 件（読み取りは、最初のエラーで終わる）
        assertEquals(
            listOf("maxLength は整数で書きます: x"),
            issues("field: { type: array, item: { type: object, fields: [{ key: name, type: string, pattern: '(' }, { key: n, type: string, maxLength: x }] } }"),
        )
        assertEquals(listOf("values: enumには選択肢が必要です"), issues("field: { type: enum }"))
        assertEquals(listOf("value: mapには値定義が必要です"), issues("field: { type: map }"))
    }

    @Test
    fun `value を書くと 定義に違反が無いときだけ 値を検証する`() {
        // 文面の項目名は label、無ければ書いた key、どちらも無ければ「値」
        assertEquals(listOf("「初期値」は整数である必要があります（現在値: abc）"), issues("field: { label: 初期値, type: int }\nvalue: abc"))
        assertEquals(listOf("「count」は整数である必要があります（現在値: abc）"), issues("field: { key: count, type: int }\nvalue: abc"))
        assertEquals(listOf("「値」は整数である必要があります（現在値: abc）"), issues("field: { type: int }\nvalue: abc"))
        assertEquals(listOf("「値」の値「z」は選択肢 [a, b] に含まれていません"), issues("field: { type: enum, values: [a, b] }\nvalue: z"))
        assertEquals(listOf("「値」は 3 文字以内で入力してください（現在 6 文字）"), issues("field: { type: string, maxLength: 3 }\nvalue: abcdef"))
        assertEquals(listOf("「値」は形式（[a-z]+）に一致していません（現在値: ABC）"), issues("field: { type: string, pattern: '[a-z]+' }\nvalue: ABC"))
        assertEquals(listOf("「値」に同じ値「a」があります（1 件目と同じ）"), issues("field: { type: array, item: { type: string }, unique: true }\nvalue: [a, a]"))
        assertEquals(listOf("必須項目「名前」が未設定です"), issues("field: { type: object, fields: [{ key: name, label: 名前, type: string, required: true }] }\nvalue: {}"))
        assertEquals(emptyList(), issues("field: { type: int, min: 0 }\nvalue: 3"))
        // value: null は「値がある」ので検証する（必須なら違反）。value のキーが無ければ、定義の検査だけ
        assertEquals(listOf("必須項目「値」が未設定です"), issues("field: { type: string, required: true }\nvalue: null"))
        assertEquals(emptyList(), issues("field: { type: string }\nvalue: null"))
        assertEquals(emptyList(), issues("field: { type: string, required: true }"))
        // 定義に違反があれば、値は検証しない（読めない定義で値を判定しない）
        assertEquals(listOf("pattern が正規表現として不正です: ("), issues("field: { type: string, pattern: '(', maxLength: 1 }\nvalue: abc"))
        assertEquals(listOf("「必須」は真偽値である必要があります（現在値: x）"), issues("field: { type: string, required: x, pattern: '[0-9]+' }\nvalue: abc"))
        assertEquals(listOf("maxLength は整数で書きます: x"), issues("field: { type: string, maxLength: x, pattern: '[0-9]+' }\nvalue: abc"))
    }

    @Test
    fun `value の検証は 文書の検証と同じで 形式には合うが存在しない日付と時刻と日時も違反にする`() {
        // 構造の検証は形式（^\d{4}-\d{2}-\d{2}$ など）だけを見る。その値として存在するかは、文書の検証と同じ検査（CodedDocumentChecks.valueIssues）が見る
        for ((type, label, values) in listOf(
            Triple("date", "日付", listOf("2026-02-30", "2026-00-10")),
            Triple("time", "時刻", listOf("'24:00'", "'25:00'")),
            Triple("datetime", "日時", listOf("'2026-02-30T10:00'", "'2026-01-01 24:00'", "'2026-12-31 23:59:60'")),
        )) for (value in values) {
            assertEquals(
                listOf("「初期値」は${label}として読めません（現在値: ${value.trim('\'')}）"),
                issues("field: { label: 初期値, type: $type }\nvalue: $value"), "$type $value",
            )
        }
        // 存在する値は通る。形式に合わない値は、今までどおり形式の違反 1 件だけ（存在の違反を重ねない）
        assertEquals(emptyList(), issues("field: { type: date }\nvalue: 2026-02-28"))
        assertEquals(emptyList(), issues("field: { type: time }\nvalue: '23:59'"))
        assertEquals(emptyList(), issues("field: { type: datetime }\nvalue: '2026-12-31 23:59:59'"))
        assertEquals(1, issues("field: { type: date }\nvalue: abc").size)
        // 配列の要素・object の子の項目の値も同じ
        assertEquals(
            listOf("「値[1]」は日付として読めません（現在値: 2026-02-30）"),
            issues("field: { type: array, item: { type: date } }\nvalue: [2026-02-28, 2026-02-30]"),
        )
        assertEquals(
            listOf("「期限」は日付として読めません（現在値: 2026-13-01）"),
            issues("field: { type: object, fields: [{ key: due, label: 期限, type: date }] }\nvalue: { due: 2026-13-01 }"),
        )
        // 名前付きの型（schemas で渡した型）の値も同じ
        assertEquals(
            listOf("「値」は日付として読めません（現在値: 2026-02-30）"),
            issues("field: { type: common#day }\nvalue: 2026-02-30\nschemas: [{ id: common, kind: library, definitions: { day: { type: date } } }]"),
        )
        // 式を受け取る項目（expression: true）の値が、式として読めるか
        assertEquals(emptyList(), issues("field: { type: string, expression: true }\nvalue: '{id}.yaml'"))
        assertTrue(issues("field: { type: string, expression: true }\nvalue: { bogus: 1 }").any { "式が読めません" in it.toString() })
        // file 型の値の書き方と拡張子（ワークスペースの外かどうかと、ファイルの存在は見ない）
        assertEquals(listOf("「値」は png / jpg のファイルを指定します（現在値: a.txt）"), issues("field: { type: file, extensions: [png, jpg] }\nvalue: a.txt"))
        assertEquals(listOf("「値」のファイルの場所が読めません（現在値: images/）"), issues("field: { type: file }\nvalue: images/"))
        assertEquals(emptyList(), issues("field: { type: file, extensions: [png] }\nvalue: /outside/none.png\nwarnings: true"))
    }

    @Test
    fun `warnings を書いたときだけ 警告の文面も返る`() {
        // 値の検証の警告
        assertEquals(emptyList(), issues("field: { type: string }\nvalue: [a]"))
        assertEquals(listOf("「値」はスカラー値を想定しています"), issues("field: { type: string }\nvalue: [a]\nwarnings: true"))
        assertEquals(emptyList(), issues("field: { type: string }\nvalue: [a]\nwarnings: false"))
        // 定義の検証（メタスキーマ）の警告: 知らない属性
        assertEquals(emptyList(), issues("field: { type: string, maxLenght: 3 }"))
        assertEquals(listOf("スキーマに定義されていない項目です: maxLenght"), issues("field: { type: string, maxLenght: 3 }\nwarnings: true"))
        // 警告だけの定義は、値の検証を止めない
        assertEquals(
            listOf("スキーマに定義されていない項目です: maxLenght", "「値」は整数である必要があります（現在値: abc）"),
            issues("field: { type: int, maxLenght: 3 }\nvalue: abc\nwarnings: true"),
        )
        // その型で使えない属性でも、数でない値は、読み取りのエラー（数で書けば、型に合わない属性の違反になる）
        assertEquals(listOf("maxLength は整数で書きます: abc"), issues("field: { type: int, maxLength: abc }"))
    }

    @Test
    fun `値を 1 つ書く型の項目の値に書いた配列とマップは 型の違反になる`() {
        // 本体の構造の検証と同じ: int・number・boolean・enum の項目の配列・マップは、型に合わないスカラーと同じエラー（warnings を書かなくても返る）
        assertEquals(listOf("「値」は整数である必要があります（配列が書かれています）"), issues("field: { type: int }\nvalue: [1]"))
        assertEquals(listOf("「値」は数値である必要があります（マップが書かれています）"), issues("field: { type: number }\nvalue: { a: 1 }"))
        assertEquals(listOf("「値」は真偽値である必要があります（配列が書かれています）"), issues("field: { type: boolean }\nvalue: [true]"))
        assertEquals(listOf("「値」は選択肢から 1 つを書きます（配列が書かれています）"), issues("field: { type: enum, values: [a, b] }\nvalue: [a]"))
        // string の項目は、今までどおり警告（warnings を書いたときだけ返る）
        assertEquals(emptyList(), issues("field: { type: string }\nvalue: { a: 1 }"))
    }

    @Test
    fun `項目の定義に書いた default は 定義の検査が 型と制約で点検する`() {
        val prefix = "default が、この項目の型と制約に合いません: "
        assertEquals(listOf(prefix + "「値」は整数である必要があります（現在値: abc）"), issues("field: { type: int, default: abc }"))
        assertEquals(
            listOf(prefix + "「初期値」の値「NOPE」は選択肢 [OPEN, DONE] に含まれていません"),
            issues("field: { label: 初期値, type: enum, values: [OPEN, DONE], default: NOPE }"),
        )
        assertEquals(listOf(prefix + "「値」は 3 文字以内で入力してください（現在 6 文字）"), issues("field: { type: string, maxLength: 3, default: abcdef }"))
        assertEquals(listOf(prefix + "「値」は 1 以上で入力してください（現在値: 0）"), issues("field: { type: int, min: 1, default: 0 }"))
        assertEquals(emptyList(), issues("field: { type: int, min: 0, default: 3 }"))
        // 子の定義の default には、項目からの相対の場所が付く
        assertEquals(
            listOf("item.n: " + prefix + "「n」は整数である必要があります（現在値: x）"),
            issues("field: { type: array, item: { type: object, fields: [{ key: n, type: int, default: x }] } }"),
        )
        // 名前付きの型（schemas で渡した型）の制約でも点検する
        assertEquals(
            listOf(prefix + "「値」は 200 文字以内で入力してください（現在 201 文字）"),
            issues("field: { type: common#title, default: ${"x".repeat(201)} }\n$common"),
        )
        // 定義に違反があるので、value は検証しない
        assertEquals(listOf(prefix + "「値」は整数である必要があります（現在値: abc）"), issues("field: { type: int, default: abc }\nvalue: xyz"))
        // 定義の検査が見ないもの: 警告だけの値（string の項目の配列）・実在しない日付（構造の検証の外）。こちらは、value に渡せば検証する
        assertEquals(emptyList(), issues("field: { type: string, default: [a] }\nwarnings: true"))
        assertEquals(emptyList(), issues("field: { type: date, default: 2026-02-30 }"))
        assertEquals(listOf("「値」は日付として読めません（現在値: 2026-02-30）"), issues("field: { type: date }\nvalue: 2026-02-30"))
    }

    @Test
    fun `型は 渡した schemas と組込みの型だけで解決する`() {
        // 組込みの型（text・line・word）は解決できる
        assertEquals(1, issues("field: { type: word }\nvalue: a b").size, "空白を含む値は、1 語の型の違反")
        assertEquals(emptyList(), issues("field: { type: word }\nvalue: ab"))
        assertEquals(emptyList(), issues("field: { type: text, maxLength: 10 }"))
        // schemas を渡さない名前付きの型は、未知の型（ワークスペースに同じ名前の型があっても補わない。この関数はワークスペースを読まない）
        val unknown = issues("field: { type: common#title }")
        assertEquals("未知の型です: common#title（基底の種類か、definitions に定義した型の名前を書きます）", unknown.first())
        // schemas を渡すと解決し、狭める規則の違反を返す。値の検証にも、型の制約が効く
        assertEquals(emptyList(), issues("field: { type: common#title, maxLength: 100 }\n$common"))
        assertEquals(listOf("maxLength 300 は型「common#title」の 200 より緩いため書けません（型は狭めるだけ）"), issues("field: { type: common#title, maxLength: 300 }\n$common"))
        assertEquals(listOf("「値」は 200 文字以内で入力してください（現在 201 文字）"), issues("field: { type: common#title }\n$common\nvalue: ${"x".repeat(201)}"))
        // 関係レジストリを渡したときは、宣言のない関係名も違反
        val registry = "schemas: [{ id: rel, kind: relations, relations: [{ name: uses }] }]"
        assertEquals(listOf("関係「owns」は関係レジストリに宣言されていません"), issues("field: { type: ref, relation: owns }\n$registry"))
        assertEquals(emptyList(), issues("field: { type: ref, relation: uses }\n$registry"))
    }

    @Test
    fun `schemas の側のエラーと 入力エラーは 項目の違反にせず 定義のエラーにする`() {
        // 渡したスキーマの定義のエラー
        assertEquals(
            "${d}fieldIssues: schemas を解決できません\n0.yaml [definitions.title]: pattern が正規表現として不正です: (",
            definitionError("field: { type: string }\nschemas: [{ id: common, kind: library, definitions: { title: { type: string, pattern: '(' } } }]"),
        )
        assertTrue("schemas を解決できません" in definitionError("field: { type: string }\nschemas: [{ id: broken, kind: nothing }]"))
        assertEquals("${d}fieldIssues: schemas[1]: スキーマ ID「common」が重複しています", definitionError("field: { type: string }\nschemas: [{ id: common, kind: library, definitions: { a: { type: string } } }, { id: common, kind: library, definitions: { b: { type: string } } }]"))
        assertEquals("${d}fieldIssues: schemas[0]: 空でない文字の id が必要です", definitionError("field: { type: string }\nschemas: [{ kind: library }]"))
        assertEquals("${d}fieldIssues: schemas[0]: スキーマ文書はマップです", definitionError("field: { type: string }\nschemas: [abc]"))
        assertEquals("${d}fieldIssues: schemas はスキーマ文書の配列です", definitionError("field: { type: string }\nschemas: { id: x }"))
        // 入力の形の誤り（違反なしにしない）
        assertEquals("${d}fieldIssues: field（項目の定義のマップ）が必要です", definitionError("value: 1"))
        assertEquals("${d}fieldIssues: field（項目の定義のマップ）が必要です（マップではない値が渡されました）", definitionError("field: abc"))
        assertEquals("${d}fieldIssues: field（項目の定義のマップ）が必要です（マップではない値が渡されました）", definitionError("field: [{ type: string }]"))
        assertEquals("${d}fieldIssues: 未知のキーです: scopes（使えるキー: field, value, schemas, warnings）", definitionError("field: { type: string }\nscopes: [a]"))
        assertEquals("${d}fieldIssues: warnings は true / false で書きます", definitionError("field: { type: string }\nwarnings: all"))
        assertTrue("入力は {field: 項目の定義" in definitionError("[a]"))
    }

    @Test
    fun `項目の定義の側の読み込みエラーは schemas のエラーとは別の文面になる`() {
        // スキーマの定義の検査のほかの、読み込みの検査のエラー（where の state が指す State が無い）。schemas を渡していないので、schemas のエラーではない
        val field = "field: { type: object, fields: [{ key: a, type: string }], constraints: [{ id: c, where: [{ state: Open }], expect: absent }] }"
        val expected = "${d}fieldIssues: 項目の定義（field）を読み込めません\nwhere の state「Open」は、enum から作った State か、その詳細化の親ではありません（見つからないか、述語で定義された State です）"
        assertEquals(expected, definitionError(field))
        // 正しい schemas を渡していても、項目の定義の側のエラーだけなら同じ文面
        assertEquals(expected, definitionError("$field\n$common"))
        // schemas の側にもエラーがあれば、schemas のエラーとして、両方の文面を出す
        val both = definitionError("$field\nschemas: [{ id: common, kind: library, definitions: { title: { type: string, pattern: '(' } } }]")
        assertTrue(both.startsWith("${d}fieldIssues: schemas を解決できません\n") && "pattern が正規表現として不正です: (" in both && "state「Open」" in both, both)
    }

    @Test
    fun `属性の値が配列やマップのときは 読み取りのエラーか メタスキーマの検証の違反になる`() {
        // 数で書く制約（maxLength・minLength・min・max）の配列・マップは、読み取りのエラー。真偽値で書く required の配列・マップは、
        // メタスキーマの検証が、型のエラーにする。定義に違反があるので、値は検証しない
        for ((attribute, message) in listOf(
            "maxLength: [1]" to "maxLength は整数で書きます: [1]",
            "maxLength: { a: 1 }" to "maxLength は整数で書きます: {a=1}",
            "minLength: [1]" to "minLength は整数で書きます: [1]",
            "required: [true]" to "「必須」は真偽値である必要があります（配列が書かれています）",
        )) {
            assertEquals(listOf(message), issues("field: { type: string, $attribute }"), attribute)
            assertEquals(listOf(message), issues("field: { type: string, $attribute }\nvalue: abcdef\nwarnings: true"), attribute)
        }
        assertEquals(listOf("min は数で書きます: [1]"), issues("field: { type: int, min: [1] }\nvalue: 0"))
        assertEquals(listOf("min は数で書きます: {a=1}"), issues("field: { type: number, min: { a: 1 } }"))
        // pattern の配列は、文字にした正規表現（[a]）として読む。エラーにはならず、警告だけ
        assertEquals(emptyList(), issues("field: { type: string, pattern: [a] }"))
        assertEquals(listOf("「形式（正規表現）」はスカラー値を想定しています"), issues("field: { type: string, pattern: [a] }\nwarnings: true"))
        assertEquals(listOf("「値」は形式（[a]）に一致していません（現在値: b）"), issues("field: { type: string, pattern: [a] }\nvalue: b"))
        // pattern のマップは、文字にした {a=1} が正規表現として読めないので、たまたま違反になる
        assertEquals(listOf("pattern が正規表現として不正です: {a=1}"), issues("field: { type: string, pattern: { a: 1 } }"))
        // 人が書いた値を検査する定義は、値の種類の条件（is）を先に書けば、どの入力のことかが分かる文面にできる（$fieldIssues の違反も一緒に出る）
        val definition = """
            id: final
            output: design/final.yaml
            input:
              corrections:
                - { id: COR-001, set: { maxLength: [1] } }
                - { id: COR-002, set: { maxLength: 20 } }
                - { id: COR-003, set: {} }
            checks:
              - ${d}fail:
                  ${d}each: corrections
                  ${d}build:
                    ${d}when: [{ path: set.maxLength, exists: true }, { not: { path: set.maxLength, is: number } }]
                    ${d}then: { ${d}format: 'オーバーライド {id} の maxLength は数で書きます' }
              - ${d}fail:
                  ${d}each: corrections
                  ${d}flatten: true
                  ${d}build: { ${d}fieldIssues: { field: { type: string, maxLength: { ${d}copy: set.maxLength } } } }
            build: { ok: true }
        """
        assertEquals(
            listOf("final: オーバーライド COR-001 の maxLength は数で書きます", "final: maxLength は整数で書きます: [1]"),
            plan(definition).errors,
        )
    }

    @Test
    fun `同じ入力の結果の使い回しは 値の型を区別する`() {
        // 結果は、同じ入力なら 1 回の計画の間使い回す。文字の 'true' と真偽値の true は別の入力（表記ではなく、値の型で分かれる）
        val planned = plan(
            """
            id: final
            output: design/final.yaml
            build:
              plainFirst: { ${d}fieldIssues: { field: { type: boolean }, value: true } }
              quoted: { ${d}fieldIssues: { field: { type: boolean }, value: 'true' } }
              plainAgain: { ${d}fieldIssues: { field: { type: boolean }, value: true } }
              quotedAgain: { ${d}fieldIssues: { field: { type: boolean }, value: "true" } }
            """,
        )
        assertEquals(emptyList(), planned.errors)
        val violation = listOf("「値」は真偽値である必要があります（現在値: true）")
        val result = YamlIO.parseToRaw(planned.outputs.single().text) as Map<*, *>
        assertEquals(emptyList<String>(), result["plainFirst"])
        assertEquals(violation, result["quoted"])
        assertEquals(emptyList<String>(), result["plainAgain"])
        assertEquals(violation, result["quotedAgain"])
    }

    // ---- 生成の定義から使う ----

    private fun plan(transform: String, extra: Map<String, String> = emptyMap()) = Generators.plan(
        WorkspaceSession(InMemoryDocumentStore(mapOf(".yde/workspace.yaml" to "ledger: [design]\n", ".yde/transforms/final.yaml" to transform.trimIndent() + "\n") + extra)),
    )

    private val corrections = """
        input:
          corrections:
            - { id: COR-001, target: FLD-task.title, base: string, set: { pattern: '[A-Z].*', default: Abc } }
            - { id: COR-002, target: FLD-task.code, base: string, set: { pattern: '(' } }
            - { id: COR-003, target: FLD-task.count, base: int, set: { default: many } }
            - { id: COR-004, target: FLD-task.memo, base: string, set: { label: メモ } }
    """.trimIndent()

    /** オーバーライドごとに、項目の定義と default を検査して、1 件ずつ文面にする検査。 */
    private val check = """
        ${d}fail:
          ${d}each: corrections
          ${d}flatten: true
          ${d}build:
            ${d}let:
              correction: { ${d}copy: . }
              issues:
                ${d}fieldIssues:
                  field: { label: { ${d}copy: target }, type: { ${d}copy: base }, pattern: { ${d}copy: set.pattern } }
                  value: { ${d}copy: set.default }
            ${d}build:
              ${d}each: .
              ${d}of: issues
              ${d}build: { ${d}format: 'オーバーライド {id}（対象 {target}）は受け付けません。{issue}', ${d}of: correction, ${d}with: { issue: { ${d}copy: . } } }
    """.trimIndent()

    @Test
    fun `checks の中で fail と組み合わせると 違反が 1 件ずつ 定義のエラーになる`() {
        val definition = "id: final\noutput: design/final.yaml\n$corrections\nchecks:\n  - " + check.replace("\n", "\n    ") + "\nbuild: { ok: true }"
        assertEquals(
            listOf(
                "final: オーバーライド COR-002（対象 FLD-task.code）は受け付けません。pattern が正規表現として不正です: (",
                "final: オーバーライド COR-003（対象 FLD-task.count）は受け付けません。「FLD-task.count」は整数である必要があります（現在値: many）",
            ),
            plan(definition).errors,
        )
        // 違反が無ければ止まらず、文書を作る。build と input の中でも使える（結果は配列の値）
        val passing = definition.replace("pattern: '('", "pattern: '[a-z]+'").replace("default: many", "default: 3")
        val ok = plan(passing)
        assertEquals(emptyList(), ok.errors)
        assertEquals(mapOf("ok" to true), YamlIO.parseToRaw(ok.outputs.single().text))
        val inBuild = plan(
            """
            id: final
            output: design/final.yaml
            input:
              found: { ${d}fieldIssues: { field: { type: string, pattern: '(' } } }
            build:
              fromInput: { ${d}copy: found }
              direct: { ${d}fieldIssues: { field: { type: int }, value: x } }
              none: { ${d}fieldIssues: { field: { type: int }, value: 1 } }
            """,
        )
        assertEquals(emptyList(), inBuild.errors)
        assertEquals(
            mapOf("fromInput" to listOf("pattern が正規表現として不正です: ("), "direct" to listOf("「値」は整数である必要があります（現在値: x）"), "none" to emptyList<String>()),
            YamlIO.parseToRaw(inBuild.outputs.single().text),
        )
    }

    @Test
    fun `入力エラーは 違反なしにならず 定義のエラーで止まる`() {
        val missing = plan("id: final\noutput: design/final.yaml\nchecks:\n  - { ${d}fail: { ${d}fieldIssues: { value: 1 } } }\nbuild: { ok: true }")
        assertEquals(1, missing.errors.size, missing.errors.toString())
        assertTrue("final.checks:" in missing.errors.single() && "\$fieldIssues: field（項目の定義のマップ）が必要です" in missing.errors.single(), missing.errors.single())
        assertTrue(missing.outputs.isEmpty())
        // schemas の側のエラーも、項目の違反の文面としては出ない
        val broken = plan(
            """
            id: final
            output: design/final.yaml
            build:
              check:
                ${d}fail:
                  ${d}fieldIssues:
                    field: { type: common#title }
                    schemas: [{ id: common, kind: library, definitions: { title: { type: string, pattern: '(' } } }]
            """,
        )
        assertTrue("\$fieldIssues: schemas を解決できません" in broken.errors.single() && broken.errors.single().startsWith("final"), broken.errors.single())
    }

    @Test
    fun `規則ライブラリの規則の中でも使え 生成の定義でない入口では使えない`() {
        val library = """
            kind: library
            id: field-rules
            rules:
              - id: definition-violations
                with: [correction]
                build:
                  ${d}let:
                    issues:
                      ${d}fieldIssues:
                        field: { type: { ${d}copy: base, ${d}of: correction }, pattern: { ${d}copy: set.pattern, ${d}of: correction } }
                  ${d}build:
                    ${d}each: .
                    ${d}of: issues
                    ${d}build: { ${d}format: '{c}: {issue}', ${d}with: { c: { ${d}copy: id, ${d}of: correction }, issue: { ${d}copy: . } } }
        """.trimIndent() + "\n"
        val definition = "id: final\nuses: [field-rules]\noutput: design/final.yaml\n$corrections\nchecks:\n" +
            "  - { ${d}fail: { ${d}each: corrections, ${d}flatten: true, ${d}build: { ${d}apply: definition-violations, ${d}with: { correction: { ${d}copy: . } } } } }\nbuild: { ok: true }"
        assertEquals(listOf("final: COR-002: pattern が正規表現として不正です: ("), plan(definition, mapOf(".yde/transforms/lib/field-rules.yaml" to library)).errors)
        // 段の規則（stages ゾーン）のように、検査を渡さない入口では、黙って空にせず、使えないエラーにする
        val def = dev.toros.yde.semantic.schema.TransformDef.parse(YamlIO.parseToRaw("id: t\nbuild: { ${d}fieldIssues: { field: { type: string } } }"))
        val error = assertFailsWith<IllegalArgumentException> { dev.toros.yde.semantic.SemanticTransform.run(def, YamlIO.parse("a: 1")!!) }
        assertTrue("この入口では \$fieldIssues を使えません" in error.message!!, error.message)
    }
}
