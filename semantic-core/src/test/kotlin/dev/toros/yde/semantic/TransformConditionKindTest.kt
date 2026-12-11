package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.semantic.schema.ValueKind
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 条件の `is`（値の種類）: 項の種類（配列・マップ・スカラー）とスカラーの値の型で判定する。表記（引用符・フローとブロック）は読まない。
 * 値があれば必ず決まり（`not` も成り立つ）、値が無ければ決められない（`is` も `not is` も成り立たない）。
 */
class TransformConditionKindTest {
    private val d = "$"

    private fun definition(text: String) = TransformDef.parse(YamlIO.parseToRaw(text.trimIndent()))

    private fun run(def: TransformDef, input: String, params: Map<String, Any?> = emptyMap()) =
        SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(YamlIO.parse(input.trimIndent())!!, DocumentId("input.yaml"), emptyList()), params)
            .term?.let(YamlIO::toAny)

    /** 条件 1 つが成り立つか（いまの場所は input）。 */
    private fun holds(condition: String, input: String): Boolean =
        run(definition("id: t\nbuild: { hit: { ${d}when: [$condition], ${d}then: true } }"), input) == mapOf("hit" to true)

    /** 値の例（YAML の文字で書く。読み込みが決めた値の型で判定されることを検証するため、YamlIO.parse を通す）。 */
    private val samples = linkedMapOf(
        "abc" to "string", "''" to "string", "'true'" to "string", "'1'" to "string", "'null'" to "string", "2026-08-21" to "string", "09:30" to "string",
        "1" to "number", "0" to "number", "1.5" to "number", "-3" to "number",
        "true" to "boolean", "false" to "boolean", "yes" to "boolean",
        "null" to "null", "~" to "null", "" to "null",
        "[]" to "array", "[a, b]" to "array", "[[]]" to "array",
        "{}" to "map", "{a: 1}" to "map",
    )

    @Test
    fun `6 つの種類は 値の型と項の種類だけで決まる`() {
        val kinds = ValueKind.entries.map { it.id }
        assertEquals(listOf("string", "number", "boolean", "null", "array", "map"), kinds)
        for ((value, expected) in samples) {
            for (kind in kinds) {
                assertEquals(kind == expected, holds("{ path: v, is: $kind }", "v: $value"), "v: $value は $expected（is: $kind）")
            }
        }
    }

    @Test
    fun `文字の true と真偽値の true や 文字の 1 と数の 1 を区別する`() {
        assertTrue(holds("{ path: v, is: string }", "v: 'true'") && !holds("{ path: v, is: boolean }", "v: 'true'"))
        assertTrue(holds("{ path: v, is: boolean }", "v: true") && !holds("{ path: v, is: string }", "v: true"))
        assertTrue(holds("{ path: v, is: string }", "v: '1'") && holds("{ path: v, is: number }", "v: 1"))
        // null・空文字・キーが無い、の 3 つは別のもの
        assertTrue(holds("{ path: v, is: 'null' }", "v: null") && !holds("{ path: v, is: string }", "v: null"))
        assertTrue(holds("{ path: v, is: string }", "v: ''") && !holds("{ path: v, is: 'null' }", "v: ''"))
        assertTrue(!holds("{ path: v, is: 'null' }", "w: 1") && !holds("{ path: v, is: string }", "w: 1"))
        // 既存の条件と組み合わせて書く: 真偽値の true だけ・空文字だけ
        assertTrue(holds("{ path: v, is: boolean }, { path: v, equals: true }", "v: true"))
        assertTrue(!holds("{ path: v, is: boolean }, { path: v, equals: true }", "v: 'true'"))
        assertTrue(holds("{ path: v, is: string }, { path: v, empty: true }", "v: ''"))
        assertTrue(!holds("{ path: v, is: string }, { path: v, empty: true }", "v: null"))
    }

    @Test
    fun `表記の違いでは結果が変わらない`() {
        // 引用符の有無（同じ文字の値）
        for (text in listOf("v: abc", "v: 'abc'", "v: \"abc\"")) assertTrue(holds("{ path: v, is: string }", text), text)
        // フローとブロック（同じ配列・同じマップ）
        for (text in listOf("v: [a, b]", "v:\n  - a\n  - b")) assertTrue(holds("{ path: v, is: array }", text), text)
        for (text in listOf("v: {a: 1}", "v:\n  a: 1")) assertTrue(holds("{ path: v, is: map }", text), text)
        // 数の書き方
        for (text in listOf("v: 16", "v: 0x10", "v: 1.0", "v: -2")) assertTrue(holds("{ path: v, is: number }", text), text)
    }

    @Test
    fun `種類の配列は どれかに合えば成り立つ`() {
        assertTrue(holds("{ path: v, is: [array, map] }", "v: []"))
        assertTrue(holds("{ path: v, is: [array, map] }", "v: {}"))
        assertTrue(!holds("{ path: v, is: [array, map] }", "v: a"))
        // 配列の中の null は、null の種類
        assertTrue(holds("{ path: v, is: [null, string] }", "v:"))
        assertTrue(holds("{ path: v, is: [null, string] }", "v: a"))
        assertTrue(!holds("{ path: v, is: [null, string] }", "v: 1"))
        // 値を書かない is: は、null の種類として読む
        assertTrue(holds("{ path: v, is: }", "v: null") && !holds("{ path: v, is: }", "v: a"))
        assertTrue(holds("{ path: v, is: null }", "v: ~"))
    }

    @Test
    fun `否定は 値があれば配列やマップや null でも成り立ち 値が無ければ成り立たない`() {
        for (value in listOf("[]", "[a]", "{}", "{a: 1}", "null", "''", "abc", "1")) {
            assertTrue(holds("{ not: { path: v, is: boolean } }", "v: $value"), "v: $value は boolean でない")
        }
        assertTrue(!holds("{ not: { path: v, is: boolean } }", "v: false"))
        // 値が無い（キーが書かれていない）ときは、is も not is も成り立たない。書かれていないことは exists: false で書く
        assertTrue(!holds("{ path: v, is: string }", "w: 1"))
        assertTrue(!holds("{ not: { path: v, is: string } }", "w: 1"))
        assertTrue(holds("{ path: v, exists: false }", "w: 1"))
        // or の中にも書ける
        assertTrue(holds("{ or: [{ path: v, is: array }, { path: v, equals: none }] }", "v: none"))
        assertTrue(holds("{ or: [{ not: { path: v, is: string } }, { path: v, empty: true }] }", "v: ''"))
    }

    @Test
    fun `繰り返しの名前と受け取った値と 規則の when と ビューの行の条件に書ける`() {
        val def = definition(
            """
            id: t
            params: [limit]
            build:
              keys: { ${d}eachEntry: set, ${d}build: { ${d}when: [{ path: ${d}key, is: string }], ${d}then: { ${d}copy: . } } }
              numbers: { ${d}each: items, ${d}build: { ${d}when: [{ path: ${d}index, is: number }, { path: ., is: number }], ${d}then: { ${d}copy: . } } }
              limit: { ${d}when: [{ path: ${d}limit, is: number }], ${d}then: 数 }
              kinds: { ${d}each: items, ${d}apply: kind }
              rows: { ${d}each: { ${d}view: list, ${d}where: [{ path: values.tags, is: array }] }, ${d}build: { ${d}copy: id } }
            rules:
              - { id: kind, when: [{ path: ., is: [array, map] }], build: 入れ物 }
              - { id: kind, when: [{ path: ., is: null }], build: 空 }
              - { id: kind, build: 値 }
            """,
        )
        val rows = YamlIO.parse("- { id: A, values: { tags: [x] } }\n- { id: B, values: { tags: x } }\n- { id: C, values: {} }")
        fun result(input: String, limit: Any?) = SemanticTransform.runAt(
            def, SemanticTransform.TemplatePlace(YamlIO.parse(input)!!, DocumentId("input.yaml"), emptyList()),
            params = mapOf("limit" to limit), views = { id, _ -> if (id == "list") rows else null },
        ).term!!.let(YamlIO::toAny) as Map<*, *>
        assertEquals(
            mapOf(
                "keys" to mapOf("a" to 1, "b" to 2), "numbers" to listOf(1), "limit" to "数",
                "kinds" to listOf("値", "値", "入れ物", "入れ物", "空"), "rows" to listOf("A"),
            ),
            result("set: { a: 1, b: 2 }\nitems: [1, x, [2], {k: v}, null]", 3),
        )
        // 受け取った値が文字なら、数ではない（受け取った値の型で決まる）
        assertEquals(null, result("set: {}\nitems: []", "3")["limit"])
    }

    @Test
    fun `レンズの絞り込みの where にも書ける`() {
        // レンズの絞り込みは、名前を受け取らない入口（parseConditions の indexNames なし）で条件を読む
        fun box(id: String, data: String) = LensFilters.Candidate(id, "item") {
            SemanticTransform.TemplatePlace(YamlIO.fromAny(mapOf("id" to id, "entityType" to "item", "data" to YamlIO.parseToRaw(data))), null, emptyList())
        }
        val boxes = listOf(box("A", "tags: [x]"), box("B", "tags: x"), box("C", "tags: null"), box("D", "{}"))
        fun hidden(where: String) = LensFilters.hidden(
            listOf(LensFilter("f", "f", LensFilterMode.HIDE, TransformDef.parseConditions(YamlIO.parseToRaw(where), "filters[0].where"))), "entity", boxes,
        )
        assertEquals(setOf("A"), hidden("{ path: data.tags, is: array }"))
        assertEquals(setOf("B", "C"), hidden("{ path: data.tags, is: [string, null] }"))
        // 値が無い箱（D）は、is も not is も成り立たないので隠れない
        assertEquals(setOf("B", "C"), hidden("{ not: { path: data.tags, is: array } }"))
        val error = assertFailsWith<IllegalStateException> { TransformDef.parseConditions(YamlIO.parseToRaw("{ path: data.tags, is: list }"), "filters[0].where") }
        assertTrue("filters[0].where.is は、値の種類" in error.message!!, error.message)
    }

    @Test
    fun `段の規則の where にも書ける`() {
        val term = YamlIO.fromAny(YamlIO.parseToRaw("entities:\n  - { id: a, tags: [x] }\n  - { id: b, tags: x }\n  - { id: c }\n  - { id: d, tags: null }"))
        fun marked(where: String): List<Any?> {
            val rule = TermChanges.parse(
                YamlIO.parseToRaw("id: r\nstage: basic\nkind: rule\nchanges:\n  - each: entities\n    where: [$where]\n    set: { marked: true }"), "r.yaml",
            )
            val applied = TermChanges.apply(term, rule, mapOf("stage" to "basic", "by" to "r"))
            assertEquals(emptyList(), applied.errors)
            @Suppress("UNCHECKED_CAST")
            val entities = (YamlIO.toAny(applied.term) as Map<String, Any?>)["entities"] as List<Map<String, Any?>>
            return entities.filter { it["marked"] == true }.map { it["id"] }
        }
        assertEquals(listOf("a"), marked("{ path: tags, is: array }"))
        assertEquals(listOf("b", "d"), marked("{ not: { path: tags, is: array } }"))
        assertEquals(listOf("d"), marked("{ path: tags, is: null }"))
        assertEquals(listOf("c"), marked("{ path: tags, exists: false }"))
        val error = assertFailsWith<IllegalStateException> {
            TermChanges.parse(YamlIO.parseToRaw("id: r\nstage: basic\nkind: rule\nchanges:\n  - each: entities\n    where: [{ path: tags, is: list }]\n    set: { marked: true }"), "r.yaml")
        }
        assertTrue("値の種類（string・number・boolean・null・array・map）か、その配列（1つ以上）で書きます: list" in error.message!!, error.message)
    }

    @Test
    fun `種類の名前でない値は 読み込みエラーになる`() {
        fun message(condition: String) = assertFailsWith<IllegalStateException> { definition("id: t\nbuild: { ${d}when: [$condition], ${d}then: 1 }") }.message!!
        val expected = "値の種類（string・number・boolean・null・array・map）か、その配列（1つ以上）で書きます"
        assertEquals("transform.build.${d}when[0].is は、$expected: xyz", message("{ path: v, is: xyz }"))
        assertEquals("transform.build.${d}when[0].is は、$expected（配列が空です）", message("{ path: v, is: [] }"))
        assertTrue(expected in message("{ path: v, is: { kind: array } }"))
        assertTrue(expected in message("{ path: v, is: ${d}name }"), "受け取った値は書けない")
        assertTrue(expected in message("{ path: v, is: true }"), "真偽値は種類の名前ではない")
        assertTrue(expected in message("{ path: v, is: 1 }"))
        assertTrue(expected in message("{ path: v, is: [array, nil] }"))
        assertTrue(expected in message("{ path: v, is: [[array]] }"))
        // ほかの条件と 1 つの条件に並べられない（並べて「かつ」にする）。値を書かない is: も、条件 1 つとして数える
        assertTrue("のいずれか一つが必要です" in message("{ path: v, is: array, equals: a }"))
        assertTrue("のいずれか一つが必要です" in message("{ path: v, is: , exists: true }"))
        // 条件のキーの一覧に is が載る
        assertTrue("equals / notEquals / exists / empty / is / lte" in message("{ path: v }"))
    }

    @Test
    fun `既存の条件の結果は変わらない`() {
        // 文字にして比べる: 真偽値の true と文字の 'true' は、equals では同じ
        assertTrue(holds("{ path: v, equals: true }", "v: true") && holds("{ path: v, equals: true }", "v: 'true'"))
        assertTrue(holds("{ path: v, oneOf: [1, 2] }", "v: '1'") && holds("{ path: v, oneOf: [1, 2] }", "v: 1"))
        // スカラーでない値（配列・マップ）と空の値は、equals・notEquals・oneOf では決められない（否定でも成り立たない）
        for (value in listOf("[a]", "{a: 1}", "null", "''")) {
            assertTrue(!holds("{ path: v, equals: a }", "v: $value"), value)
            assertTrue(!holds("{ path: v, notEquals: false }", "v: $value"), "notEquals は、$value では成り立たない")
            assertTrue(!holds("{ not: { path: v, equals: a } }", "v: $value"), value)
            assertTrue(!holds("{ path: v, oneOf: [a] }", "v: $value"), value)
        }
        // empty は、書かれていない・null・空文字・空の配列・空のマップの 5 つとも「空」
        for (input in listOf("w: 1", "v: null", "v: ''", "v: []", "v: {}")) assertTrue(holds("{ path: v, empty: true }", input), input)
        assertTrue(holds("{ path: v, exists: true }", "v: null") && holds("{ path: v, empty: false }", "v: [a]"))
    }
}
