package dev.toros.yde.workspace

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 項目の初期値（default）の点検（UX-394）: 初期値が、その項目の構造の検証（型・選択肢・文字数・数の範囲・形式）のエラーになるなら、
 * スキーマの定義の誤り（読み込みエラー）にする。検証は、解決した項目から導出した構造のスキーマで行う（名前付きの型・使う側で狭めた制約も効く）。
 */
class SchemaDefaultChecksTest {

    private val prefix = "default が、この項目の型と制約に合いません: "

    /** fields は root の項目（YAML の並びの要素を、行ごとに）。definitions は definitions の中身。 */
    private fun errors(fields: String, definitions: String = ""): List<String> {
        val schema = buildString {
            append("id: item\nname: 項目\nmatch: \"items/*.yaml\"\n")
            if (definitions.isNotBlank()) append("definitions:\n").append(definitions.trimIndent().prependIndent("  ")).append("\n")
            append("root:\n  type: object\n  fields:\n").append(fields.trimIndent().prependIndent("    ")).append("\n")
        }
        return WorkspaceReader.load(InMemoryDocumentStore(mapOf("_schemas/item.yaml" to schema))).schemaErrors
    }

    private fun at(path: String, message: String) = "item.yaml [$path]: $prefix$message"

    @Test
    fun `型に合わない初期値は 読み込みエラーになる`() {
        assertEquals(listOf(at("root.n", "「n」は整数である必要があります（現在値: abc）")), errors("- { key: n, type: int, default: abc }"))
        assertEquals(listOf(at("root.n", "「件数」は整数である必要があります（現在値: 1.5）")), errors("- { key: n, label: 件数, type: int, default: 1.5 }"))
        assertEquals(listOf(at("root.r", "「r」は数値である必要があります（現在値: abc）")), errors("- { key: r, type: number, default: abc }"))
        assertEquals(listOf(at("root.b", "「b」は真偽値である必要があります（現在値: maybe）")), errors("- { key: b, type: boolean, default: maybe }"))
        assertEquals(listOf(at("root.e", "「状態」の値「c」は選択肢 [a, b] に含まれていません")), errors("- { key: e, label: 状態, type: enum, values: [a, b], default: c }"))
        // 値を 1 つ書く型の項目の、配列・マップの初期値（UX-393 の型のエラー）
        assertEquals(listOf(at("root.n", "「n」は整数である必要があります（配列が書かれています）")), errors("- { key: n, type: int, default: [1] }"))
        assertEquals(listOf(at("root.e", "「e」は選択肢から 1 つを書きます（マップが書かれています）")), errors("- { key: e, type: enum, values: [a, b], default: { a: 1 } }"))
        // int・number・boolean の空文字は、文書の検証と同じく、型のエラー
        assertEquals(listOf(at("root.n", "「n」は整数である必要があります（現在値: ）")), errors("- { key: n, type: int, default: '' }"))
    }

    @Test
    fun `制約に合わない初期値は 読み込みエラーになる`() {
        assertEquals(listOf(at("root.s", "「s」は 3 文字以内で入力してください（現在 4 文字）")), errors("- { key: s, type: string, maxLength: 3, default: abcd }"))
        assertEquals(listOf(at("root.s", "「s」は 3 文字以上で入力してください（現在 2 文字）")), errors("- { key: s, type: string, minLength: 3, default: ab }"))
        assertEquals(listOf(at("root.s", "「s」は形式（[a-z]+）に一致していません（現在値: ABC）")), errors("- { key: s, type: string, pattern: '[a-z]+', default: ABC }"))
        assertEquals(listOf(at("root.n", "「n」は 1 以上で入力してください（現在値: 0）")), errors("- { key: n, type: int, min: 1, default: 0 }"))
        assertEquals(listOf(at("root.r", "「r」は 0.5 以下で入力してください（現在値: 0.75）")), errors("- { key: r, type: number, max: 0.5, default: 0.75 }"))
        // 日付・時刻・日時の形（特別な値 today などは無い。初期値は、書いた値がそのまま入る）
        assertEquals(1, errors("- { key: d, type: date, default: today }").size)
        assertEquals(1, errors("- { key: t, type: time, default: noon }").size)
        assertEquals(1, errors("- { key: at, type: datetime, default: 2026-01-01 }").size)
        // 違反が複数あれば、すべて出る
        assertEquals(
            listOf(at("root.s", "「s」は 3 文字以内で入力してください（現在 4 文字）"), at("root.s", "「s」は形式（[a-z]+）に一致していません（現在値: ABCD）")),
            errors("- { key: s, type: string, maxLength: 3, pattern: '[a-z]+', default: ABCD }"),
        )
    }

    @Test
    fun `型と制約に合う初期値は 通る`() {
        assertEquals(
            emptyList(),
            errors(
                """
                - { key: n, type: int, min: 0, max: 10, default: 5 }
                - { key: r, type: number, default: 1.5 }
                - { key: whole, type: number, default: 2 }
                - { key: b, type: boolean, default: false }
                - { key: e, type: enum, values: [a, b], default: a }
                - { key: flag, type: enum, values: ['true', 'false'], default: true }
                - { key: level, type: enum, values: [1, 2, 3], default: 2 }
                - { key: s, type: string, minLength: 1, maxLength: 5, pattern: '[a-z]+', default: abc }
                - { key: code, type: string, default: 123 }
                - { key: d, type: date, default: 2026-01-01 }
                - { key: t, type: time, default: '09:30' }
                - { key: at, type: datetime, default: '2026-01-01 09:30' }
                - { key: memo, type: text, default: "1 行目\n2 行目" }
                """,
            ),
        )
    }

    @Test
    fun `名前付きの型と 使う側で狭めた制約で 初期値を点検する`() {
        val definitions = """
            コード: { type: string, maxLength: 3, pattern: '[A-Z]+' }
            既定つき: { type: string, maxLength: 5, default: abcde }
            短い: { type: 既定つき, maxLength: 2 }
        """
        // 型の制約に、使う側の初期値が合わない
        assertEquals(listOf(at("root.c", "「c」は 3 文字以内で入力してください（現在 4 文字）")), errors("- { key: c, type: コード, default: ABCD }", definitions).filter { "root.c" in it })
        assertEquals(listOf(at("root.c", "「c」は形式（[A-Z]+）に一致していません（現在値: abc）")), errors("- { key: c, \$ref: コード, default: abc }", definitions).filter { "root.c" in it })
        // 使う側（項目でも、型から型へでも）が狭めた制約に、型の初期値が合わなくなる
        assertEquals(
            listOf(at("definitions.短い", "「default」は 2 文字以内で入力してください（現在 5 文字）")),
            errors("- { key: ok, type: 既定つき }", definitions),
        )
        assertEquals(
            listOf(at("root.s", "「s」は 4 文字以内で入力してください（現在 5 文字）")),
            errors("- { key: s, type: 既定つき, maxLength: 4 }", definitions.lines().filterNot { "短い" in it }.joinToString("\n")),
        )
        // 使う側が初期値を書き直せば、その値で点検する
        assertEquals(emptyList(), errors("- { key: s, type: 既定つき, maxLength: 4, default: abcd }", definitions.lines().filterNot { "短い" in it }.joinToString("\n")))
        // 型そのものの初期値が、型の制約に合わない（ほかの定義の点検と同じく、使う箇所と、使う箇所から辿った定義でも同じ指摘になる）
        assertEquals(
            listOf(
                at("definitions.item#旗", "「default」は形式（[a-z]+）に一致していません（現在値: ABC）"),
                at("root.f", "「f」は形式（[a-z]+）に一致していません（現在値: ABC）"),
                at("definitions.旗", "「default」は形式（[a-z]+）に一致していません（現在値: ABC）"),
            ),
            errors("- { key: f, type: 旗 }", "旗: { type: string, pattern: '[a-z]+', default: ABC }"),
        )
        // 組込みの型（word は、空白を含まない 1 語）
        assertEquals(1, errors("- { key: w, type: word, default: a b }").size)
        assertEquals(emptyList(), errors("- { key: w, type: word, default: ab }"))
    }

    @Test
    fun `オブジェクト型の項目を書き直した箇所は 合成した制約で初期値を点検する`() {
        val definitions = """
            箱:
              type: object
              fields:
                - { key: note, type: string, maxLength: 5, default: abc }
                - { key: count, type: int, min: 0 }
        """
        assertEquals(emptyList(), errors("- { key: b, type: 箱 }", definitions))
        // 使う側が制約を狭めて、型の初期値が合わなくなる
        assertEquals(
            listOf(at("root.b.note", "「note」は 2 文字以内で入力してください（現在 3 文字）")),
            errors("- { key: b, type: 箱, fields: [{ key: note, maxLength: 2 }] }", definitions),
        )
        // 使う側が書いた初期値が、型の制約に合わない
        assertEquals(
            listOf(at("root.b.note", "「note」は 5 文字以内で入力してください（現在 7 文字）")),
            errors("- { key: b, type: 箱, fields: [{ key: note, default: toolong }] }", definitions),
        )
        assertEquals(
            listOf(at("root.b.count", "「count」は 0 以上で入力してください（現在値: -1）")),
            errors("- { key: b, type: 箱, fields: [{ key: count, default: -1 }] }", definitions),
        )
        // 配列の要素でも同じ。足した項目（型に無いキー）は、普通の項目として点検する
        assertEquals(
            listOf(at("root.list.item.note", "「note」は 5 文字以内で入力してください（現在 7 文字）"), at("root.list.item.extra", "「extra」は整数である必要があります（現在値: x）")),
            errors("- { key: list, type: array, item: { type: 箱, fields: [{ key: note, default: toolong }, { key: extra, type: int, default: x }] } }", definitions),
        )
    }

    @Test
    fun `入れ子の項目と cases の項目の初期値も点検する`() {
        assertEquals(
            listOf(at("root.o.n", "「n」は整数である必要があります（現在値: x）")),
            errors("- { key: o, type: object, fields: [{ key: n, type: int, default: x }] }"),
        )
        assertEquals(
            listOf(at("root.list.item", "「default」は整数である必要があります（現在値: x）")),
            errors("- { key: list, type: array, item: { type: int, default: x } }"),
        )
        assertEquals(
            listOf(at("root.kind.cases.a.n", "「n」は整数である必要があります（現在値: x）")),
            errors("- { key: kind, type: enum, values: [a, b], cases: { a: [{ key: n, type: int, default: x }] } }"),
        )
    }

    @Test
    fun `点検しない初期値`() {
        assertEquals(
            emptyList(),
            errors(
                """
                # 式を受け取る項目: 初期値は式で、評価した値が項目の値になる
                - { key: x, type: string, expression: true, maxLength: 3, default: '{a}{b}{c}' }
                # 保存時に自動で入る値の項目
                - { key: rev, type: int, auto: revision, default: first }
                # object・array・map の初期値（中の必須・型は見ない）
                - { key: o, type: object, fields: [{ key: a, type: int, required: true }], default: { b: x } }
                - { key: list, type: array, item: { type: int }, default: [x] }
                - { key: m, type: map, value: { type: int }, default: { k: x } }
                - { key: anything, type: any, default: [1, { a: b }] }
                # ref・id の初期値（参照先は、文書の検証が見る）
                - { key: r, type: ref, idPattern: "T-*", default: X-1 }
                - { key: id, type: id, pattern: 'T-\d+', default: none }
                # 必須は使わない: null・空文字の初期値は「値が無い」
                - { key: s1, type: string, required: true, minLength: 3, default: '' }
                - { key: s2, type: string, required: true, default: }
                - { key: e1, type: enum, values: [a, b], required: true, default: '' }
                # 警告だけの値: string の項目の配列・マップ
                - { key: s3, type: string, default: [a] }
                # 形式には合うが、実在しない日付（構造の検証の外。文書の検証の検査が見る）
                - { key: d, type: date, default: 2026-02-30 }
                """,
            ),
        )
        // 選択肢の無い enum と、読めない正規表現は、それぞれの点検の指摘だけ（初期値の指摘を重ねない）
        assertEquals(listOf("item.yaml [root.e.values]: enumには選択肢が必要です"), errors("- { key: e, type: enum, default: a }"))
        assertEquals(listOf("item.yaml [root.s]: pattern が正規表現として不正です: ("), errors("- { key: s, type: string, pattern: '(', default: a }"))
        // 未知の型は、型の指摘だけ
        assertEquals(listOf("item.yaml [root.s]: 未知の型です: 無い型（基底の種類か、definitions に定義した型の名前を書きます）"), errors("- { key: s, type: 無い型, default: a }"))
    }
}
