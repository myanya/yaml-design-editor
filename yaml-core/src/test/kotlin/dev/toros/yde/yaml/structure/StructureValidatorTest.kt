package dev.toros.yde.yaml.structure

import dev.toros.yde.yaml.validate.Severity
import dev.toros.yde.yaml.validate.StructuralIssueKind
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 最小の構造のスキーマ（P27 段C の C-1）の読み取りと検証。yaml-core 単体で閉じる——ID・参照・フェーズを知らず、
 * その値1つと、その項目の決まりだけを見て決まるチェックだけを行う。
 */
class StructureValidatorTest {

    private fun schema(yaml: String): StructureSchema = StructureParser.parse(YamlIO.parseToRaw(yaml.trimIndent()), "s")

    private fun validate(schema: StructureSchema, document: String) = StructureValidator.validate(YamlIO.parse(document), schema)

    private val screen = schema(
        """
        id: screen
        root:
          type: object
          fields:
            - { key: id, label: 画面ID, type: string, required: true, pattern: "SCR-[0-9]+" }
            - { key: name, type: string, maxLength: 5 }
            - { key: count, type: int, min: 1, max: 10 }
            - key: kind
              type: enum
              values: [list, form]
              cases:
                form:
                  - { key: submit, type: string, required: true }
            - key: items
              type: array
              item: { ${'$'}ref: item }
        definitions:
          item:
            type: object
            fields:
              - { key: label, type: string, required: true }
              - { key: children, type: array, item: { ${'$'}ref: item } }   # 定義への参照で、再帰の形を書ける
        """
    )

    @Test
    fun `値の形 必須 値の形式的なチェックを検証する`() {
        assertEquals(emptyList(), validate(screen, "id: SCR-1\nname: 一覧\ncount: 3\nkind: list"))
        val issues = validate(screen, "id: screen\nname: 長すぎる名前\ncount: 11\nkind: table\nextra: 1")
        assertEquals(
            setOf(StructuralIssueKind.FORMAT, StructuralIssueKind.LENGTH, StructuralIssueKind.RANGE, StructuralIssueKind.ENUM, StructuralIssueKind.UNKNOWN_KEY),
            issues.map { it.kind }.toSet(),
        )
        assertTrue(validate(screen, "name: 一覧").any { it.kind == StructuralIssueKind.REQUIRED && it.message == "必須項目「画面ID」が未設定です" })
    }

    @Test
    fun `選択肢の値ごとの項目は その値のときだけ有効になる`() {
        assertEquals(emptyList(), validate(screen, "id: SCR-1\nkind: form\nsubmit: 登録"))
        assertTrue(validate(screen, "id: SCR-1\nkind: form").any { it.kind == StructuralIssueKind.REQUIRED && it.path == listOf<Any>("submit") })
        val inactive = validate(screen, "id: SCR-1\nkind: list\nsubmit: 登録").single()
        assertEquals(StructuralIssueKind.INACTIVE_KEY, inactive.kind)
        assertTrue("form のときのみ" in inactive.message, inactive.message)
    }

    @Test
    fun `定義への参照で 入れ子の深さが決まっていない形を検証できる`() {
        val document = "id: SCR-1\nitems:\n  - label: 親\n    children:\n      - label: 子\n        children:\n          - { other: 孫 }"
        val issues = validate(screen, document)
        val path = listOf<Any>("items", 0, "children", 0, "children", 0)
        assertTrue(issues.any { it.kind == StructuralIssueKind.REQUIRED && it.path == path + "label" }, issues.toString())
        assertTrue(issues.any { it.kind == StructuralIssueKind.UNKNOWN_KEY && it.path == path + "other" }, issues.toString())
    }

    @Test
    fun `値の形ごとの決まりは 値の形を見て1つに決まる`() {
        val owner = schema(
            """
            id: s
            root:
              type: object
              fields:
                - key: owner
                  label: 担当
                  required: true
                  shapes:
                    scalar: { type: string }
                    object:
                      type: object
                      fields:
                        - { key: to, label: 担当 の to, type: string, required: true }
                        - { key: since, type: int }
            """
        )
        assertEquals(emptyList(), validate(owner, "owner: ACT-1"))
        assertEquals(emptyList(), validate(owner, "owner: { to: ACT-1, since: 2026 }"))
        // オブジェクトの形なら、オブジェクトの決まりで検証する
        val wrong = validate(owner, "owner: { since: 去年, extra: x }")
        assertEquals(
            setOf(StructuralIssueKind.REQUIRED, StructuralIssueKind.TYPE, StructuralIssueKind.UNKNOWN_KEY),
            wrong.map { it.kind }.toSet(),
        )
        // 決まりの無い形（配列）は、書ける形を案内する。必須は、外側の項目のものを引き継ぐ
        val form = validate(owner, "owner: [ACT-1]").single()
        assertEquals(Severity.WARNING to "「担当」は、スカラーかオブジェクトのどちらかで書きます", form.severity to form.message)
        assertTrue(validate(owner, "owner:").any { it.kind == StructuralIssueKind.REQUIRED })
        assertTrue(validate(owner, "other: 1").any { it.kind == StructuralIssueKind.REQUIRED && it.path == listOf<Any>("owner") })
    }

    @Test
    fun `値を 1 つ書く型の項目に書いた配列とマップは 型のエラーになる`() {
        val typed = schema(
            """
            id: s
            root:
              type: object
              fields:
                - { key: n, label: 数量, type: int, min: 1 }
                - { key: r, type: number }
                - { key: b, type: boolean }
                - { key: e, label: 状態, type: enum, values: [open, done], required: true }
                - { key: s, type: string }
            """
        )
        assertEquals(emptyList(), validate(typed, "n: 3\nr: 1.5\nb: true\ne: open\ns: x"))
        // 型に合わないスカラー（n: abc）と同じ重さ・同じ種類。書かれた配列やマップの中身は文面に出さない
        for ((document, message) in listOf(
            "n: [1]" to "「数量」は整数である必要があります（配列が書かれています）",
            "n: { a: 1 }" to "「数量」は整数である必要があります（マップが書かれています）",
            "r: [1.5, 2]" to "「r」は数値である必要があります（配列が書かれています）",
            "r: { a: 1 }" to "「r」は数値である必要があります（マップが書かれています）",
            "b: [true]" to "「b」は真偽値である必要があります（配列が書かれています）",
            "b: { a: true }" to "「b」は真偽値である必要があります（マップが書かれています）",
            "n: []" to "「数量」は整数である必要があります（配列が書かれています）",
            "b: {}" to "「b」は真偽値である必要があります（マップが書かれています）",
        )) {
            val issue = validate(typed, "e: open\n$document").single()
            assertEquals(Triple(Severity.ERROR, StructuralIssueKind.TYPE, message), Triple(issue.severity, issue.kind, issue.message), document)
            assertEquals(listOf<Any>(document.substringBefore(':')), issue.path, document)
        }
        // enum は、必須でも「未設定」ではなく、型のエラー 1 件にする（値は書かれている）
        for ((document, message) in listOf(
            "e: [open]" to "「状態」は選択肢から 1 つを書きます（配列が書かれています）",
            "e: { open: true }" to "「状態」は選択肢から 1 つを書きます（マップが書かれています）",
        )) {
            val issue = validate(typed, document).single()
            assertEquals(Triple(Severity.ERROR, StructuralIssueKind.TYPE, message), Triple(issue.severity, issue.kind, issue.message), document)
        }
        // string の項目は、今までどおり警告
        val text = validate(typed, "e: open\ns: [a]").single()
        assertEquals(Severity.WARNING to "「s」はスカラー値を想定しています", text.severity to text.message)
        // 値が無い（null）ときは、今までどおり指摘しない（必須の enum だけ「未設定」）
        assertEquals(emptyList(), validate(typed, "e: open\nn:\nr:\nb:"))
        assertEquals("必須項目「状態」が未設定です", validate(typed, "e:").single().message)
    }

    @Test
    fun `値の形ごとの決まりを通る項目は 形で振り分けた先の決まりだけで検証する`() {
        // 1 つだけならそのまま書ける配列（allowSingle）の導出の出力と同じ形: 並びでなければ要素 1 つの決まり、並びなら配列の決まり
        val single = schema(
            """
            id: s
            root:
              type: object
              fields:
                - key: sizes
                  label: 大きさ
                  shapes:
                    scalar: { type: int }
                    object: { type: int }
                    array: { type: array, item: { type: int } }
                - key: mode
                  shapes:
                    scalar: { type: enum, values: [a, b] }
            """
        )
        // 配列は配列の決まりへ行くので、スカラーの決まり（int）に配列が来ることは無い
        assertEquals(emptyList(), validate(single, "sizes: 1"))
        assertEquals(emptyList(), validate(single, "sizes: [1, 2]"))
        assertEquals("「大きさ[1]」は整数である必要があります（現在値: x）", validate(single, "sizes: [1, x]").single().message)
        // 要素に書いた配列・マップは、要素 1 つの決まり（int）の型のエラー
        assertEquals("「大きさ[0]」は整数である必要があります（配列が書かれています）", validate(single, "sizes: [[1]]").single().message)
        assertEquals("「大きさ」は整数である必要があります（マップが書かれています）", validate(single, "sizes: { a: 1 }").single().message)
        // 決まりの無い形は、今までどおり書ける形の案内（警告）で、型のエラーは重ねない
        val form = validate(single, "mode: [a]").single()
        assertEquals(Severity.WARNING to "「mode」は、スカラーで書きます", form.severity to form.message)
    }

    @Test
    fun `構造のスキーマに書けない語彙は 読み取りの段階で誤りになる`() {
        // ID・参照・フェーズ・表示のヒントは、構造のスキーマの語彙に無い（導出のときに、意味の側が畳むか落とす）
        for (field in listOf("{ key: id, type: id }", "{ key: uses, type: ref }", "{ key: a, requiredFrom: 詳細設計 }", "{ key: a, relation: uses }", "{ key: a, role: title }")) {
            assertFailsWith<IllegalStateException>(field) { schema("id: s\nroot:\n  type: object\n  fields:\n    - $field") }
        }
    }

    @Test
    fun `配列の unique は重なった要素を指摘し 数は数として比べ 値の無い要素は比べない`() {
        val tags = schema(
            """
            id: s
            root:
              type: object
              fields:
                - { key: tags, label: タグ, type: array, unique: true, item: { type: string } }
                - { key: scores, type: array, unique: true, item: { type: number } }
                - key: columns
                  label: カラム
                  type: array
                  unique: [name]
                  item:
                    type: object
                    fields:
                      - { key: name, label: 名前, type: string }
                      - { key: type, type: string }
                - key: pairs
                  type: array
                  unique: [[a, b], [c]]   # 決まりを複数（型と使う側の両方に書いたときの導出の出力）
                  item:
                    type: object
                    fields:
                      - { key: a, type: string }
                      - { key: b, type: string }
                      - { key: c, type: string }
            """
        )
        val dup = validate(tags, "tags: [TAG-001, TAG-002, TAG-002]").single()
        assertEquals(StructuralIssueKind.UNIQUE, dup.kind)
        assertEquals(Severity.ERROR, dup.severity)
        assertEquals(listOf<Any>("tags", 2), dup.path)
        assertEquals("「タグ」に同じ値「TAG-002」があります（2 件目と同じ）", dup.message)
        assertTrue(validate(tags, "tags: [TAG-001, TAG-002]").isEmpty())
        // 数は数として比べる（1 と 1.0 は同じ）
        assertEquals(listOf<Any>("scores", 1), validate(tags, "scores: [1, 1.0, 2]").single().path)
        // object の要素は書いたキーの値で比べる。キーが書かれていない要素は比べない
        val col = validate(tags, "columns: [{name: id, type: int}, {type: x}, {type: y}, {name: id, type: text}]").single()
        assertEquals(listOf<Any>("columns", 3), col.path)
        assertEquals("「カラム」の「名前」が「id」の要素が重なっています（1 件目と同じ）", col.message)
        // 決まりが複数なら、どれも成り立つこと
        val pairs = validate(tags, "pairs: [{a: x, b: y, c: p}, {a: x, b: z, c: p}, {a: x, b: y, c: q}]")
        assertEquals(listOf(listOf<Any>("pairs", 2), listOf<Any>("pairs", 1)), pairs.map { it.path })
        // 書き方の誤り
        assertFailsWith<IllegalStateException> { schema("id: s\nroot:\n  type: object\n  fields:\n    - { key: a, type: array, unique: yes-please }") }
        assertFailsWith<IllegalArgumentException> { schema("id: s\nroot:\n  type: object\n  fields:\n    - { key: a, type: array, unique: [] }") }
    }

    @Test
    fun `数で書く制約に 数でない値を書いた構造のスキーマは 読み込みのエラーになる`() {
        fun failure(attrs: String): String? =
            assertFailsWith<IllegalStateException>(attrs) { schema("id: s\nroot:\n  type: object\n  fields:\n    - { key: a, $attrs }") }.message
        // 制約は、書いたとおりに読む。書いていない制約と、値の無い（null の）制約は、制約なし
        val read = schema("id: s\nroot:\n  type: object\n  fields:\n    - { key: a, type: string, minLength: 1, maxLength: 5 }\n    - { key: n, type: number, min: 0.5, max: 10 }\n    - { key: e, type: string, maxLength: }")
        assertEquals(listOf<Int?>(1, 5), read.root.fields[0].let { listOf(it.minLength, it.maxLength) })
        assertEquals(listOf<Double?>(0.5, 10.0), read.root.fields[1].let { listOf(it.min, it.max) })
        assertEquals(null, read.root.fields[2].maxLength)
        // 整数で書く制約（文字数）: 文字・小数・真偽値・配列・マップ・引用符を付けた数は、制約なしと同じにしない
        assertEquals("root.fields[0].maxLength は整数で書きます: abc", failure("type: string, maxLength: abc"))
        assertEquals("root.fields[0].minLength は整数で書きます: 1.5", failure("type: string, minLength: 1.5"))
        assertEquals("root.fields[0].maxLength は整数で書きます: true", failure("type: string, maxLength: true"))
        assertEquals("root.fields[0].maxLength は整数で書きます: [1]", failure("type: string, maxLength: [1]"))
        assertEquals("root.fields[0].maxLength は整数で書きます: 10（数ではなく、文字として読まれています）", failure("type: string, maxLength: '10'"))
        // 数で書く制約（数の範囲）
        assertEquals("root.fields[0].min は数で書きます: abc", failure("type: int, min: abc"))
        assertEquals("root.fields[0].max は数で書きます: {a=1}", failure("type: number, max: {a: 1}"))
        assertEquals("root.fields[0].max は数で書きます: 1（数ではなく、文字として読まれています）", failure("type: int, max: '1'"))
    }
}
