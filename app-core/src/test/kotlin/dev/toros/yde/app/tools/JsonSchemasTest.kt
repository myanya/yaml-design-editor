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
 * 再帰する型は、自分の中に決まった段数だけ展開して打ち切る（自分を使う項目が複数あっても、大きさが段数で決まる）。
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

    /** properties の key をたどれる段数（打ち切りの空の object で止まる）。 */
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

    @Test
    fun `自分を複数の項目で使う再帰型でも JSON Schema の作成が終わり 大きさは打ち切りの段数で決まる`() {
        listOf(3, 6).forEach { branches ->
            val (field, defs) = selfUsing(branches)
            val schema = schemaOf(field, defs)
            val json = within(20, "自分を $branches つ使う再帰型の JSON Schema の作成") { fieldToJsonSchema(field, schema) }
            assertEquals("object", json["type"]?.jsonPrimitive?.content)
            // 再帰する型は、自分の中に RECURSION_LIMIT 段まで展開して、その先は空の object で打ち切る
            assertEquals(JSON_SCHEMA_RECURSION_LIMIT + 1, depthOf(json, "n1"))
            val expanded = (0..JSON_SCHEMA_RECURSION_LIMIT).sumOf { level -> Math.pow(branches.toDouble(), level.toDouble()).toInt() }
            assertTrue(countObjects(json) < expanded * (branches + 4) * 4, "大きさが段数で決まっていません: ${countObjects(json)}")
            assertFalse(within(20, "containsMap") { containsMap(field, schema) })
        }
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
    fun `再帰しない型の出力は変わらない 同じ型を並べて使っても 何段ネストしても そのまま展開する`() {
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
