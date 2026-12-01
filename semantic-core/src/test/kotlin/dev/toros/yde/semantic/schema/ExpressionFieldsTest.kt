package dev.toros.yde.semantic.schema

import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.parseYPath
import dev.toros.yde.yaml.model.pretty
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 式を受け取る項目（`expression: true` の印。P31・R31-05）の共通の読み取り: どの項目が式かは項目の定義だけが知り、
 * 読み取りはスキーマの木に沿って文書を辿る1実装（`$ref` で合成した印・入れ子の中も同じ）。読めない値は共通の文面。
 */
class ExpressionFieldsTest {

    private fun tree(): SchemaTree {
        val root = SchemaTreeParser.parseRoot(
            mapOf(
                "type" to "object",
                "fields" to listOf(
                    mapOf("key" to "filePattern", "label" to "置き場所", "type" to "string", "expression" to true),
                    mapOf("key" to "plain", "type" to "string"),
                    mapOf(
                        "key" to "items", "type" to "array",
                        "item" to mapOf("type" to "object", "fields" to listOf(mapOf("key" to "path", "\$ref" to "pathType"))),
                    ),
                ),
            ),
            SchemaKind.DOCUMENT, "t", false,
        )
        val definitions = SchemaTreeParser.parseDefinitions(
            mapOf("pathType" to mapOf("type" to "string", "expression" to true, "label" to "パス")),
            "t",
        )
        return SchemaTree("t", root, definitions, null)
    }

    /**
     * 型 label・box（と、recursive なら node）を、fields に書いた順で使う木（利用箇所は、型の名前と、その場で追加・上書きする内容）。
     * 定義の側には印を書かない（node だけ、自分を使う箇所で印のある項目を追加する）。
     */
    private fun typedTree(vararg fields: Map<String, Any?>, recursive: Boolean = false): SchemaTree {
        val root = SchemaTreeParser.parseRoot(mapOf("type" to "object", "fields" to fields.toList()), SchemaKind.DOCUMENT, "t", false)
        val definitions = SchemaTreeParser.parseDefinitions(
            mapOf(
                "label" to mapOf("type" to "string"),
                "box" to mapOf("type" to "object", "fields" to listOf(mapOf("key" to "note", "type" to "string"))),
            ) + if (!recursive) emptyMap() else mapOf(
                // 自分を使う箇所で、式を受け取る項目を追加する再帰型
                "node" to mapOf(
                    "type" to "object",
                    "fields" to listOf(
                        mapOf("key" to "name", "type" to "string"),
                        mapOf(
                            "key" to "children", "type" to "array",
                            "item" to mapOf("\$ref" to "node", "fields" to listOf(mapOf("key" to "rule", "type" to "string", "expression" to true))),
                        ),
                    ),
                ),
            ),
            "t",
        )
        return SchemaTree("t", root, definitions, null)
    }

    @Test
    fun `同じ名前付きの型の 2 つ目以降の利用箇所に書いた印も見つける`() {
        val plain = mapOf("key" to "plain", "\$ref" to "label")
        val calc = mapOf("key" to "calc", "\$ref" to "label", "expression" to true)
        val doc = YamlIO.parse("plain: a\ncalc: { bogus: 1 }\n")
        // 印のある利用箇所が、印の無い利用箇所の後でも前でも、同じ結果になる（走査が定義を 1 度しか見ないことに左右されない）
        listOf(typedTree(plain, calc), typedTree(calc, plain)).forEach { tree ->
            assertTrue(ExpressionFields.declares(tree))
            val result = ExpressionFields.readAll(doc, tree)
            assertEquals(listOf("calc"), result.errors.map { it.first.pretty() })
            assertTrue("式が読めません" in result.errors.single().second, result.errors.toString())
        }
        assertFalse(ExpressionFields.declares(typedTree(plain, mapOf("key" to "other", "\$ref" to "label"))))
        // 利用箇所で追加した項目の印（object の fields・配列の item の中）も、2 つ目以降の利用箇所で見つける
        val added = typedTree(
            mapOf("key" to "first", "\$ref" to "box"),
            mapOf("key" to "second", "\$ref" to "box", "fields" to listOf(mapOf("key" to "extra", "type" to "string", "expression" to true))),
            mapOf("key" to "list", "type" to "array", "item" to mapOf("\$ref" to "box", "fields" to listOf(mapOf("key" to "more", "type" to "string", "expression" to true)))),
        )
        assertTrue(ExpressionFields.declares(added))
        val values = ExpressionFields.readAll(YamlIO.parse("first: { note: \"{a}\" }\nsecond: { note: \"{a}\", extra: \"{id}\" }\nlist:\n  - { more: \"{name}\" }\n"), added)
        assertEquals(emptyList(), values.errors)
        assertEquals(listOf("second.extra", "list[0].more"), values.values.keys.map { it.pretty() })
    }

    @Test
    fun `再帰する型が 自分を使う箇所で追加した印も見つけ 走査は終わる`() {
        val tree = typedTree(mapOf("key" to "first", "\$ref" to "box"), mapOf("key" to "tree", "\$ref" to "node"), recursive = true)
        assertTrue(ExpressionFields.declares(tree))
        val values = ExpressionFields.readAll(YamlIO.parse("tree:\n  name: a\n  children:\n    - name: b\n      rule: \"{name}\"\n      children:\n        - { name: c, rule: \"{id}\" }\n"), tree)
        assertEquals(setOf("tree.children[0].rule", "tree.children[0].children[0].rule"), values.values.keys.map { it.pretty() }.toSet())
        // 印の無い再帰型（定義の中身の再帰は 1 回だけたどる）
        val noMark = SchemaTree(
            "t", SchemaTreeParser.parseRoot(mapOf("type" to "object", "fields" to listOf(mapOf("key" to "tree", "\$ref" to "n"))), SchemaKind.DOCUMENT, "t", false),
            SchemaTreeParser.parseDefinitions(mapOf("n" to mapOf("type" to "object", "fields" to listOf(mapOf("key" to "kids", "type" to "array", "item" to mapOf("\$ref" to "n"))))), "t"), null,
        )
        assertFalse(ExpressionFields.declares(noMark))
    }

    @Test
    fun `印のある項目の値だけを集め 入れ子と ref で合成した印も同じ`() {
        val doc = YamlIO.parse(
            """
            filePattern: "x/{id}.yaml"
            plain: "{a}"
            items:
              - path: "{id}/{name}"
              - path: { format: "{id}", with: { n: { path: name } } }
            """.trimIndent()
        )
        val values = ExpressionFields.read(doc, tree())
        assertEquals(listOf("filePattern", "items[0].path", "items[1].path"), values.keys.map { it.pretty() })
        val top = values.getValue(parseYPath("filePattern"))
        assertEquals("置き場所", top.label)
        assertEquals(listOf("id"), top.reads)
        assertTrue(top.isString)
        // $ref の定義の側の印とラベルが効く
        val nested = values.getValue(parseYPath("items[0].path"))
        assertEquals("パス", nested.label)
        assertEquals(listOf("id", "name"), nested.reads)
        val full = values.getValue(parseYPath("items[1].path"))
        assertFalse(full.isString)
        assertEquals(listOf("id", "name"), full.reads)
        assertTrue(ExpressionFields.declares(tree()))
    }

    @Test
    fun `式として読めない値は 項目の名前つきの共通の文面になる`() {
        val doc = YamlIO.parse("filePattern: { format: \"{id}.yaml\", bogus: 1 }\nplain: x\n")
        val result = ExpressionFields.readAll(doc, tree())
        assertTrue(result.values.isEmpty())
        val (path, message) = result.errors.single()
        assertEquals("filePattern", path.pretty())
        assertTrue(message.startsWith("「置き場所」（filePattern）の式が読めません"), message)
        val e = assertFailsWith<IllegalArgumentException> { ExpressionFields.read(doc, tree()) }
        assertEquals(message, e.message)
    }

    @Test
    fun `印の無いスキーマでは文書を辿らない`() {
        val root = SchemaTreeParser.parseRoot(mapOf("type" to "object", "fields" to listOf(mapOf("key" to "a", "type" to "string"))), SchemaKind.DOCUMENT, "u", false)
        val plain = SchemaTree("u", root, emptyMap(), null)
        assertFalse(ExpressionFields.declares(plain))
        assertTrue(ExpressionFields.readAll(YamlIO.parse("a: \"{x}\""), plain).values.isEmpty())
    }
}
