package dev.toros.yde.semantic.schema

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

/**
 * 項目の制約に数で書く属性（minLength・maxLength・min・max・rows）の読み取り（UX-395）:
 * 数でない値は、書いていないのと同じにせず、スキーマの読み込みのエラーにする（書いた制約が、黙って効かなくなるのを防ぐ）。
 */
class SchemaTreeParserTest {

    private fun field(attrs: String): FieldDef =
        SchemaTreeParser.parse("id: t\nroot:\n  type: object\n  fields:\n    - { key: f, $attrs }\n", "t").root.fields.single()

    private fun failure(attrs: String): String? = assertFailsWith<IllegalStateException>(attrs) { field(attrs) }.message

    @Test
    fun `数で書いた制約は そのまま読む`() {
        val text = field("type: string, minLength: 1, maxLength: 20, rows: 3")
        assertEquals(listOf<Int?>(1, 20, 3), listOf(text.minLength, text.maxLength, text.hints.rows))
        val int = field("type: int, min: -5, max: 10")
        assertEquals(listOf<Double?>(-5.0, 10.0), listOf(int.min, int.max))
        val number = field("type: number, min: 0.5, max: 1500.25")
        assertEquals(listOf<Double?>(0.5, 1500.25), listOf(number.min, number.max))
        // 書いていない制約と、値の無い（null の）制約は、制約なし
        val none = field("type: string, maxLength: ")
        assertEquals(listOf<Any?>(null, null, null, null, null), listOf(none.minLength, none.maxLength, none.min, none.max, none.hints.rows))
    }

    @Test
    fun `整数で書く制約に 整数でない値を書くと 読み込みのエラーになる`() {
        assertEquals("maxLength は整数で書きます: abc", failure("type: string, maxLength: abc"))
        assertEquals("minLength は整数で書きます: abc", failure("type: string, minLength: abc"))
        assertEquals("rows は整数で書きます: many", failure("type: string, rows: many"))
        // 小数と真偽値と、配列・マップも整数ではない
        assertEquals("maxLength は整数で書きます: 1.5", failure("type: string, maxLength: 1.5"))
        assertEquals("maxLength は整数で書きます: true", failure("type: string, maxLength: true"))
        assertEquals("maxLength は整数で書きます: [1]", failure("type: string, maxLength: [1]"))
        assertEquals("minLength は整数で書きます: {a=1}", failure("type: string, minLength: {a: 1}"))
        // 引用符を付けた数は文字（数に見えるので、理由を添える。YAML が文字として読む書き方 1.5e3 も同じ）
        assertEquals("maxLength は整数で書きます: 10（数ではなく、文字として読まれています）", failure("type: string, maxLength: '10'"))
        // 型に合わない制約（int の maxLength）でも、値が数でなければ、同じエラーになる（型に合わないことは、定義の検査が別に指摘する）
        assertEquals("maxLength は整数で書きます: abc", failure("type: int, maxLength: abc"))
        // 既存の検査（rows は 1 以上）は変わらない
        assertEquals("rows は 1 以上が必要です: 0", assertFailsWith<IllegalArgumentException> { field("type: string, rows: 0") }.message)
    }

    @Test
    fun `数で書く制約に 数でない値を書くと 読み込みのエラーになる`() {
        assertEquals("min は数で書きます: abc", failure("type: int, min: abc"))
        assertEquals("max は数で書きます: abc", failure("type: number, max: abc"))
        assertEquals("min は数で書きます: true", failure("type: int, min: true"))
        assertEquals("max は数で書きます: [1]", failure("type: int, max: [1]"))
        assertEquals("min は数で書きます: 1（数ではなく、文字として読まれています）", failure("type: int, min: '1'"))
        assertEquals("max は数で書きます: 1.5e3（数ではなく、文字として読まれています）", failure("type: number, max: 1.5e3"))
    }

    @Test
    fun `定義と 入れ子の項目に書いた制約も 同じに読む`() {
        val nested = "id: t\nroot:\n  type: object\n  fields:\n    - key: items\n      type: array\n      item: { type: string, maxLength: abc }\n"
        assertEquals("maxLength は整数で書きます: abc", assertFailsWith<IllegalStateException> { SchemaTreeParser.parse(nested, "t") }.message)
        val definition = "id: t\ndefinitions:\n  code: { type: string, maxLength: abc }\nroot:\n  type: object\n  fields: []\n"
        assertEquals("maxLength は整数で書きます: abc", assertFailsWith<IllegalStateException> { SchemaTreeParser.parse(definition, "t") }.message)
        assertNull(SchemaTreeParser.parse(definition.replace("abc", "3"), "t").definitions.getValue("code").minLength)
    }
}
