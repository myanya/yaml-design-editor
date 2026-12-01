package dev.toros.yde.app.tools

import dev.toros.yde.app.schema.SchemaDef
import dev.toros.yde.semantic.schema.FieldDef
import dev.toros.yde.semantic.schema.FieldType
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.nio.file.Path
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.TimeoutException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * 項目の定義から JSON Schema を作る変換（AI 生成の構造化出力と、操作のツール定義が使う）の、再帰する型の扱い。
 * JSON Schema は 1 つのオブジェクトに展開して返す（呼び出し側が、ほかのスキーマの中に埋め込むため、定義と参照には分けない）。
 * 再帰する型は、1 つの経路で決まった回数の再入まで展開し、その先の項目は出さない（自分を使う項目が複数あっても、相互に再帰しても、大きさが抑えられる）。
 * 再帰しない型は、同じ型を 1 つの経路で何回使っても、そのまま展開する。
 */
class JsonSchemasTest {

    private fun schemaOf(root: FieldDef, definitions: Map<String, FieldDef> = emptyMap()) =
        SchemaDef(id = "test", name = "テスト", match = "*.yaml", root = root, definitions = definitions, source = Path.of("_schemas/test.yaml"))

    /** 時間内に終わらなければ失敗にする（終わらない展開を、テストの実行全体を止めずに見つける）。 */
    private fun <T> within(seconds: Long, what: String, block: () -> T): T {
        val executor = Executors.newSingleThreadExecutor { r -> Thread(r, "json-schema-test").apply { isDaemon = true } }
        try {
            return executor.submit(Callable { block() }).get(seconds, TimeUnit.SECONDS)
        } catch (e: TimeoutException) {
            fail("$what が $seconds 秒で終わりません")
        } finally {
            executor.shutdownNow()
        }
    }

    private fun countObjects(json: JsonElement): Int = when (json) {
        is JsonObject -> 1 + json.values.sumOf(::countObjects)
        is JsonArray -> json.sumOf(::countObjects)
        else -> 0
    }

    /** properties の key をたどれる段数（その項目を出さなくなった所で止まる）。 */
    private fun depthOf(json: JsonObject, key: String): Int {
        var current = json
        var depth = 0
        while (true) {
            current = current["properties"]?.jsonObject?.get(key)?.jsonObject ?: return depth
            depth++
        }
    }

    /** 自分を branches 個の項目で使う再帰型（left / right / up / down …）と、文字の項目 1 つ。 */
    private fun selfUsing(branches: Int): Pair<FieldDef, Map<String, FieldDef>> {
        val defs = mapOf(
            "node" to FieldDef(
                type = FieldType.OBJECT,
                fields = listOf(FieldDef(key = "name", type = FieldType.STRING)) + (1..branches).map { FieldDef(key = "n$it", ref = "node") },
            ),
        )
        return FieldDef(key = "tree", ref = "node") to defs
    }

    /** JSON の中の、項目を持たない object（properties が空）の数。打ち切りの場所に空の object を置いていないことを確かめる。 */
    private fun emptyObjects(json: JsonElement): Int = when (json) {
        is JsonObject -> (if (json["properties"]?.let { it is JsonObject && it.isEmpty() } == true) 1 else 0) + json.values.sumOf(::emptyObjects)
        is JsonArray -> json.sumOf(::emptyObjects)
        else -> 0
    }

    private fun required(json: JsonObject): List<String> = (json["required"] as JsonArray).map { it.jsonPrimitive.content }
    private fun properties(json: JsonObject): JsonObject = json["properties"]!!.jsonObject

    @Test
    fun `自分を複数の項目で使う再帰型でも JSON Schema の作成が終わり 大きさは打ち切りの段数で決まる`() {
        listOf(3, 6).forEach { branches ->
            val (field, defs) = selfUsing(branches)
            val schema = schemaOf(field, defs)
            val json = within(20, "自分を $branches つ使う再帰型の JSON Schema の作成") { fieldToJsonSchema(field, schema) }
            assertEquals("object", json["type"]?.jsonPrimitive?.content)
            // 再帰する型は、自分の中に RECURSION_LIMIT 段まで展開する。その先の項目は出さない（properties と required から外す）
            assertEquals(JSON_SCHEMA_RECURSION_LIMIT, depthOf(json, "n1"))
            var innermost = json
            repeat(JSON_SCHEMA_RECURSION_LIMIT) { innermost = properties(innermost)["n1"]!!.jsonObject }
            assertEquals(listOf("name"), properties(innermost).keys.toList(), "最後の段は、自分を使う項目を持たない")
            assertEquals(listOf("name"), required(innermost), "出さない項目は required にも入れない")
            assertEquals(0, emptyObjects(json), "打ち切りの場所に、空の object を置かない")
            val expanded = (0..JSON_SCHEMA_RECURSION_LIMIT).sumOf { level -> Math.pow(branches.toDouble(), level.toDouble()).toInt() }
            assertTrue(countObjects(json) < expanded * (branches + 4) * 4, "大きさが段数で決まっていません: ${countObjects(json)}")
            assertFalse(within(20, "containsMap") { containsMap(field, schema) })
        }
    }

    @Test
    fun `再帰しない型は 同じ型を 1 つの経路で何回使っても打ち切らない`() {
        // 利用箇所で追加した項目の中で、同じ型 section を使う（定義の中身は自分を使わないので、再帰ではない）。4 段とも、そのまま展開する
        val section = FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "title", type = FieldType.STRING, required = true)))
        val para = FieldDef(key = "para", ref = "section", fields = listOf(FieldDef(key = "note", type = FieldType.STRING, required = true)))
        val subsub = FieldDef(key = "subsub", ref = "section", fields = listOf(para))
        val sub = FieldDef(key = "sub", ref = "section", fields = listOf(subsub))
        val doc = FieldDef(key = "doc", ref = "section", fields = listOf(sub))
        val root = FieldDef(type = FieldType.OBJECT, fields = listOf(doc))
        val schema = schemaOf(root, mapOf("section" to section))
        val text = """{"type":"string"}"""
        fun sectionOf(extraKey: String, extra: String) =
            """{"type":"object","properties":{"title":$text,"$extraKey":$extra},"required":["title","$extraKey"],"additionalProperties":false}"""
        val expected = """{"type":"object","properties":{"doc":${sectionOf("sub", sectionOf("subsub", sectionOf("para", sectionOf("note", text))))}},"required":["doc"],"additionalProperties":false}"""
        // 期待値は、再帰の打ち切りを入れる前（深さ 16 の打ち切りだけ）の実装の出力と同じ文字
        assertEquals(expected, fieldToJsonSchema(root, schema).toString())
        assertFalse(containsMap(root, schema))
        // 配列の要素として重ねても同じ（6 段。全体の深さ 16 の打ち切りには届かない）。4 段目より深い所の map も見つける
        var nested = FieldDef(key = "leaf", ref = "section", fields = listOf(FieldDef(key = "byKey", type = FieldType.MAP, value = FieldDef(type = FieldType.STRING))))
        repeat(5) { level -> nested = FieldDef(key = "level$level", ref = "section", fields = listOf(FieldDef(key = "items", type = FieldType.ARRAY, item = nested))) }
        val deep = FieldDef(type = FieldType.OBJECT, fields = listOf(nested))
        val deepSchema = schemaOf(deep, mapOf("section" to section))
        val deepJson = fieldToJsonSchema(deep, deepSchema).toString()
        assertEquals(6, Regex("\"title\":").findAll(deepJson).count(), deepJson)
        assertTrue("\"byKey\":{\"type\":\"object\",\"additionalProperties\":{\"type\":\"string\"}}" in deepJson, deepJson)
        assertEquals(0, emptyObjects(fieldToJsonSchema(deep, deepSchema)))
        assertTrue(containsMap(deep, deepSchema))
    }

    @Test
    fun `再帰する型を 利用箇所で追加した項目の中で使う形は 再入として数える`() {
        // node は自分を使う（再帰する）。利用箇所で追加した項目 extra の中で node を使うのも、経路の上の再入
        val node = FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "name", type = FieldType.STRING), FieldDef(key = "next", ref = "node")))
        var use = FieldDef(key = "extra", ref = "node")
        repeat(4) { use = FieldDef(key = "extra", ref = "node", fields = listOf(use)) }
        val schema = schemaOf(use, mapOf("node" to node))
        val json = within(20, "利用箇所で重ねた再帰型") { fieldToJsonSchema(use, schema) }
        assertEquals(JSON_SCHEMA_RECURSION_LIMIT, depthOf(json, "extra"))
        assertEquals(JSON_SCHEMA_RECURSION_LIMIT, depthOf(json, "next"))
        assertEquals(0, emptyObjects(json))
    }

    @Test
    fun `相互に再帰する型でも 大きさが抑えられる`() {
        // types 個の型が、互いを（自分も含めて）1 項目ずつ使う。定義ごとに回数を数えると、経路が型の数だけ伸びて終わらない（4 型で約 96 MB）
        fun mutual(types: Int, viaArray: Boolean): Pair<FieldDef, Map<String, FieldDef>> {
            val defs = (1..types).associate { t ->
                "t$t" to FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "name", type = FieldType.STRING)) + (1..types).map { u ->
                    if (viaArray) FieldDef(key = "to$u", type = FieldType.ARRAY, item = FieldDef(ref = "t$u")) else FieldDef(key = "to$u", ref = "t$u")
                })
            }
            return FieldDef(key = "root", ref = "t1") to defs
        }
        for (types in listOf(4, 5, 8)) for (viaArray in listOf(false, true)) {
            val (field, defs) = mutual(types, viaArray)
            val schema = schemaOf(field, defs)
            val json = within(10, "$types 型が互いを使う JSON Schema の作成") { fieldToJsonSchema(field, schema) }
            // 展開する型は、外側 + 再入 RECURSION_LIMIT 段（1 + types + types²）。型 1 つの object の数は、項目の数の程度
            val expandedTypes = (0..JSON_SCHEMA_RECURSION_LIMIT).sumOf { level -> Math.pow(types.toDouble(), level.toDouble()).toInt() }
            assertTrue(countObjects(json) <= expandedTypes * (types + 3) * 2, "$types 型: object が ${countObjects(json)} 個")
            assertTrue(json.toString().length < 200_000, "$types 型: ${json.toString().length} 文字")
            assertEquals(0, emptyObjects(json))
            assertFalse(within(10, "containsMap") { containsMap(field, schema) })
        }
    }

    @Test
    fun `打ち切る項目は親から外し 配列の要素とマップの値が打ち切りなら その項目ごと外す`() {
        // node の必須の項目 id と、自分を使う 3 つの形（項目・配列の要素・マップの値）。空の object を置くと、モデルは必須の id の無い {} を出すしかない
        val node = FieldDef(type = FieldType.OBJECT, fields = listOf(
            FieldDef(key = "id", type = FieldType.STRING, required = true),
            FieldDef(key = "next", ref = "node"),
            FieldDef(key = "children", type = FieldType.ARRAY, item = FieldDef(ref = "node")),
            FieldDef(key = "byKey", type = FieldType.MAP, value = FieldDef(ref = "node")),
        ))
        val field = FieldDef(key = "tree", ref = "node")
        val schema = schemaOf(field, mapOf("node" to node))
        val json = fieldToJsonSchema(field, schema)
        assertEquals(listOf("id", "next", "children", "byKey"), required(json))
        val second = properties(properties(json)["children"]!!.jsonObject["items"]!!.jsonObject)["next"]!!.jsonObject
        // 再入 2 回目の node: 自分を使う項目は、3 つとも出さない（required も id だけ）
        assertEquals(listOf("id"), properties(second).keys.toList())
        assertEquals(listOf("id"), required(second))
        assertEquals(0, emptyObjects(json))
        // 出している範囲に map があるので、構造化出力は使えない
        assertTrue(containsMap(field, schema))
        // map が、出さない範囲（再入の上限の先）にしか無ければ、含まない扱い（JSON Schema と同じ範囲を見る）
        val chain = FieldDef(type = FieldType.OBJECT, fields = listOf(
            FieldDef(key = "id", type = FieldType.STRING),
            FieldDef(key = "next", ref = "chain", fields = listOf(FieldDef(key = "deeper", ref = "chain", fields = listOf(
                FieldDef(key = "deepest", ref = "chain", fields = listOf(FieldDef(key = "extra", type = FieldType.MAP, value = FieldDef(type = FieldType.STRING)))),
            )))),
        ))
        val chainField = FieldDef(key = "c", ref = "chain")
        val chainSchema = schemaOf(chainField, mapOf("chain" to chain))
        assertFalse("extra" in fieldToJsonSchema(chainField, chainSchema).toString())
        assertFalse(containsMap(chainField, chainSchema))
        // 配列だけで再帰する型（要素を出せない配列しか残らない）でも、形は壊れない
        val lists = FieldDef(type = FieldType.ARRAY, item = FieldDef(ref = "lists"))
        val listsField = FieldDef(key = "l", ref = "lists")
        val listsJson = fieldToJsonSchema(listsField, schemaOf(listsField, mapOf("lists" to lists)))
        assertEquals("object", listsJson["type"]?.jsonPrimitive?.content)
    }

    @Test
    fun `判別の enum の cases を通る再帰と 型の連鎖を通る再帰も 再入として数える`() {
        // node の kind（名前付きの enum）が branch のときだけ children（node の配列）を持つ。閉路は node → kind → node
        val defs = mapOf(
            "kind" to FieldDef(type = FieldType.ENUM, values = listOf("leaf", "branch"), cases = mapOf(
                "branch" to listOf(FieldDef(key = "children", type = FieldType.ARRAY, item = FieldDef(ref = "alias"))),
            )),
            "node" to FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "name", type = FieldType.STRING), FieldDef(key = "kind", ref = "kind"))),
            // 型の連鎖: alias は node の別名
            "alias" to FieldDef(ref = "node"),
        )
        val field = FieldDef(key = "tree", ref = "alias")
        val json = within(20, "cases を通る再帰") { fieldToJsonSchema(field, schemaOf(field, defs)) }
        fun branchOf(node: JsonObject): JsonObject = (node["anyOf"] as JsonArray).map { it.jsonObject }
            .first { properties(it)["kind"]!!.jsonObject["enum"].toString() == "[\"branch\"]" }
        val level1 = properties(branchOf(json))["children"]!!.jsonObject["items"]!!.jsonObject
        val level2 = properties(branchOf(level1))["children"]!!.jsonObject["items"]!!.jsonObject
        // 2 段目の node は、判別の kind を持ったまま、children だけを出さない
        assertEquals(listOf("name", "kind"), properties(branchOf(level2)).keys.toList())
        assertEquals(listOf("name", "kind"), required(branchOf(level2)))
    }

    @Test
    fun `配列の要素と 相互に再帰する型でも終わり 再帰の先の map も見つける`() {
        // a は b の配列を 3 つ、b は a を 3 つ持つ（相互の再帰）。b は、自分を使う箇所の 1 つで map の項目を追加する
        val defs = mapOf(
            "a" to FieldDef(type = FieldType.OBJECT, fields = (1..3).map { FieldDef(key = "list$it", type = FieldType.ARRAY, item = FieldDef(ref = "b")) }),
            "b" to FieldDef(type = FieldType.OBJECT, fields = (1..3).map { FieldDef(key = "back$it", ref = "a") }),
        )
        val field = FieldDef(key = "root", ref = "a")
        val schema = schemaOf(field, defs)
        val json = within(20, "相互に再帰する型の JSON Schema の作成") { fieldToJsonSchema(field, schema) }
        assertEquals("array", json["properties"]?.jsonObject?.get("list1")?.jsonObject?.get("type")?.jsonPrimitive?.content)
        assertFalse(within(20, "containsMap") { containsMap(field, schema) })
        val withMap = defs + ("b" to FieldDef(
            type = FieldType.OBJECT,
            fields = listOf(FieldDef(key = "back1", ref = "a", fields = listOf(FieldDef(key = "extra", type = FieldType.MAP, value = FieldDef(type = FieldType.STRING))))) +
                (2..3).map { FieldDef(key = "back$it", ref = "a") },
        ))
        assertTrue(within(20, "containsMap") { containsMap(field, schemaOf(field, withMap)) }, "再帰の先の利用箇所で追加した map を見つけます")
    }

    @Test
    fun `再帰しない型の出力は変わらない 同じ型を並べて使っても 別々の型を何段ネストしても そのまま展開する`() {
        // 同じ型を兄弟の項目と、ネストの 4 段目まで使う（再帰ではない）。打ち切りの空の object は出ない
        val defs = mapOf(
            "leaf" to FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "name", type = FieldType.STRING, maxLength = 5))),
            "l1" to FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "a", ref = "leaf"), FieldDef(key = "b", ref = "leaf"), FieldDef(key = "c", ref = "leaf"))),
            "l2" to FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "a", ref = "l1"), FieldDef(key = "b", ref = "l1"), FieldDef(key = "leaf", ref = "leaf"))),
            "l3" to FieldDef(type = FieldType.OBJECT, fields = listOf(FieldDef(key = "a", ref = "l2"), FieldDef(key = "items", type = FieldType.ARRAY, item = FieldDef(ref = "l2")))),
        )
        val field = FieldDef(key = "root", ref = "l3")
        val json = fieldToJsonSchema(field, schemaOf(field, defs))
        val leaf = """{"type":"object","properties":{"name":{"type":"string","maxLength":5}},"required":["name"],"additionalProperties":false}"""
        val l1 = """{"type":"object","properties":{"a":$leaf,"b":$leaf,"c":$leaf},"required":["a","b","c"],"additionalProperties":false}"""
        val l2 = """{"type":"object","properties":{"a":$l1,"b":$l1,"leaf":$leaf},"required":["a","b","leaf"],"additionalProperties":false}"""
        val l3 = """{"type":"object","properties":{"a":$l2,"items":{"type":"array","items":$l2}},"required":["a","items"],"additionalProperties":false}"""
        assertEquals(l3, json.toString())
    }
}
