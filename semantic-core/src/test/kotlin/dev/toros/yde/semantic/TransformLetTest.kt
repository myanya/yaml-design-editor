package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.DerivationSelector
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 変換のひな型の語 `$let`（値に名前を付ける）: 値は上から順に 1 回ずつ、いまの場所で組み立て、名前は本体（`$build`）の中だけで読める。
 * 値が「無い」名前は読むと「無い」。名前は、既に読める名前（予約名・受け取る値・束縛名・外側の `$let` / `$bind`）と重ねられない。
 */
class TransformLetTest {
    private val d = "$"

    private fun parse(text: String, places: Set<String> = emptySet()) = TransformDef.parse(YamlIO.parseToRaw(text.trimIndent()), places = places)

    private fun run(def: TransformDef, input: String, params: Map<String, Any?> = emptyMap()) =
        SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(YamlIO.parse(input.trimIndent())!!, DocumentId("input.yaml"), emptyList()), params)

    private fun out(def: TransformDef, input: String, params: Map<String, Any?> = emptyMap()): Any? = run(def, input, params).term?.let(YamlIO::toAny)

    private fun loadError(text: String, places: Set<String> = emptySet()): String = assertFailsWith<RuntimeException> { parse(text, places) }.message!!

    @Test
    fun `値に名前を付けて 本体の中で読める`() {
        val def = parse(
            """
            id: t
            build:
              ${d}let:
                limit: { ${d}copy: max }
                table: { a: { label: 甲 }, b: { label: 乙 } }
                # 後の値は、前の名前を読める
                doubled: { ${d}value: { multiply: [{ of: limit, path: . }, 2] } }
                first: { ${d}copy: a.label, ${d}of: table }
              ${d}build:
                limit: { ${d}copy: ., ${d}of: limit }
                same: ${d}limit
                doubled: ${d}doubled
                first: ${d}first
                labels: { ${d}eachEntry: ., ${d}of: table, ${d}build: { ${d}copy: label } }
                text: { ${d}format: '上限 {l}', ${d}with: { l: ${d}limit } }
            """,
        )
        assertEquals(
            mapOf("limit" to 10, "same" to 10, "doubled" to 20, "first" to "甲", "labels" to mapOf("a" to "甲", "b" to "乙"), "text" to "上限 10"),
            out(def, "max: 10"),
        )
    }

    @Test
    fun `値は読まれなくても 1 回ずつ組み立てる`() {
        // 本体が読まない値の中の $fail でも止まる
        val unread = parse("id: t\nbuild: { ${d}let: { check: { ${d}fail: 止める } }, ${d}build: { ok: true } }")
        assertEquals(listOf("止める"), assertFailsWith<TransformFailure> { run(unread, "a: 1") }.messages)
        // 繰り返しの中で名前を何度読んでも、値の組み立ては $let に来たときの 1 回（繰り返しの番号を持たない）
        val once = parse(
            """
            id: t
            build:
              ${d}let: { at: { ${d}first: [${d}position, 外] } }
              ${d}build: { ${d}each: items, ${d}build: ${d}at }
            """,
        )
        assertEquals(listOf("外", "外", "外"), out(once, "items: [a, b, c]"))
        // 繰り返しの中の $let は、要素ごとに組み立て直す
        val each = parse("id: t\nbuild: { ${d}each: items, ${d}build: { ${d}let: { n: ${d}position }, ${d}build: { ${d}format: '{n}:{v}', ${d}with: { n: ${d}n, v: { ${d}copy: . } } } } }")
        assertEquals(listOf("1:a", "2:b", "3:c"), out(each, "items: [a, b, c]"))
    }

    @Test
    fun `値が無い名前は 読むと無いになり exists false で判定できる`() {
        val def = parse(
            """
            id: t
            build:
              ${d}let:
                missing: { ${d}copy: nothing }
                skipped: { ${d}when: [{ path: flag, equals: go }], ${d}then: 1 }
              ${d}build:
                copied: { ${d}copy: ., ${d}of: missing }
                named: ${d}missing
                absent: { ${d}when: [{ path: ${d}missing, exists: false }, { of: skipped, path: ., exists: false }], ${d}then: 無い }
                present: { ${d}when: [{ path: ${d}missing, exists: true }], ${d}then: ある }
                undecided: { ${d}when: [{ not: { path: ${d}missing, is: string } }], ${d}then: 決まる }
            """,
        )
        assertEquals(mapOf("absent" to "無い"), out(def, "flag: stop"))
    }

    @Test
    fun `繰り返しとまとめの中から読め 略記の with は繰り返しを書いた場所で読む`() {
        val def = parse(
            """
            id: t
            build:
              ${d}let:
                prefix: { ${d}copy: prefix }
              ${d}build:
                each: { ${d}each: items, ${d}build: { ${d}format: '{p}{name}', ${d}with: { p: ${d}prefix } } }
                group:
                  ${d}group: items
                  ${d}by: { ${d}copy: kind }
                  ${d}build: { ${d}format: '{p}{key}', ${d}with: { p: { ${d}copy: ., ${d}of: prefix } } }
                passed: { ${d}each: items, ${d}apply: named, ${d}with: { p: ${d}prefix } }
                direct: { ${d}apply: named, ${d}at: "items[0]", ${d}with: { p: { ${d}copy: ., ${d}of: prefix } } }
            rules:
              - id: named
                with: [p]
                build: { ${d}format: '{p}/{name}', ${d}with: { p: ${d}p } }
            """,
        )
        assertEquals(
            mapOf("each" to listOf("x-a", "x-b"), "group" to listOf("x-k1", "x-k2"), "passed" to listOf("x-/a", "x-/b"), "direct" to "x-/a"),
            out(def, "prefix: x-\nitems: [{ name: a, kind: k1 }, { name: b, kind: k2 }]"),
        )
    }

    @Test
    fun `呼んだ規則の中と 本体の外と 並べた when からは読めない`() {
        val rule = "rules:\n  - id: r\n    build: "
        // 規則は、呼び出し側のローカルな名前を取り込まない（$with で渡す）
        assertTrue("\$of / of の「v」は、from のクエリで付けた名前ではありません" in loadError("id: t\nbuild: { ${d}let: { v: 1 }, ${d}build: { ${d}apply: r } }\n$rule{ ${d}copy: ., ${d}of: v }"))
        assertTrue("受け取る値「${d}v」が params に宣言されていません" in loadError("id: t\nbuild: { ${d}let: { v: 1 }, ${d}build: { ${d}apply: r } }\n$rule${d}v"))
        // 本体の外
        assertTrue("「v」は、from のクエリで付けた名前ではありません" in loadError("id: t\nbuild: { a: { ${d}let: { v: 1 }, ${d}build: 1 }, b: { ${d}copy: ., ${d}of: v } }"))
        assertTrue("受け取る値「${d}v」が params に宣言されていません" in loadError("id: t\nbuild: { a: { ${d}let: { v: 1 }, ${d}build: 1 }, b: ${d}v }"))
        // 前の値から、後の名前は読めない
        assertTrue("受け取る値「${d}b」が params に宣言されていません" in loadError("id: t\nbuild: { ${d}let: { a: ${d}b, b: 1 }, ${d}build: 1 }"))
        // $let と並べた $when は、$let より先に評価するので、名前を読めない（本体の中に書く）
        assertTrue("「v」は、from のクエリで付けた名前ではありません" in loadError("id: t\nbuild: { ${d}when: [{ of: v, path: ., exists: true }], ${d}let: { v: 1 }, ${d}build: 1 }"))
        assertTrue("条件の「${d}v」が params に宣言されていません" in loadError("id: t\nbuild: { ${d}when: [{ path: ${d}v, exists: true }], ${d}let: { v: 1 }, ${d}build: 1 }"))
        // 並べた $when は先に評価され、成り立たなければ値も組み立てない
        val guarded = parse("id: t\nbuild: { x: { ${d}when: [{ path: go, equals: run }], ${d}let: { c: { ${d}fail: 止める } }, ${d}build: 1 } }")
        assertEquals(emptyMap<String, Any?>(), out(guarded, "go: stop"))
        // $in で別の出現は選べない（$bind と同じ）
        assertTrue("\$in / in で別の出現は選べません" in loadError("id: t\nbuild: { ${d}let: { v: 1 }, ${d}build: { ${d}copy: ., ${d}of: v, ${d}in: { schemaId: s } } }"))
    }

    @Test
    fun `名前が 既に読める名前と重なると読み込みエラーになる`() {
        fun clash(build: String, head: String = "id: t", rules: String = "", places: Set<String> = emptySet()) =
            loadError("$head\nbuild: $build" + (if (rules.isEmpty()) "" else "\nrules:\n$rules"), places)
        val body = "${d}build: 1"
        // 予約名: 繰り返しの名前と、渡される場所
        for (name in listOf("key", "index", "position")) {
            assertEquals("transform: ${d}let の名前「$name」は、繰り返しの中で使う名前（予約名）と重なります。別の名前にします", clash("{ ${d}let: { $name: 1 }, $body }"))
        }
        for (name in listOf("model", "element")) {
            assertEquals(
                "transform: ${d}let の名前「$name」は、渡される場所の名前（予約名）と重なります。別の名前にします",
                clash("{ ${d}let: { $name: 1 }, $body }", places = setOf("model", "element")),
            )
        }
        // 変換の params と、from のクエリで付けた名前
        assertEquals(
            "transform: ${d}let の名前「month」は、変換が受け取る値（params）の名前と重なります。別の名前にします",
            clash("{ ${d}let: { month: 1 }, $body }", head = "id: t\nparams: [month]"),
        )
        assertEquals(
            "transform: ${d}let の名前「scr」は、from のクエリで付けた束縛名と重なります。別の名前にします",
            clash("{ ${d}let: { scr: 1 }, $body }", head = "id: t\nfrom: { match: [{ node: { entity: screen, bind: scr } }] }"),
        )
        // 規則が受け取る値（with）
        assertEquals(
            "transform: 規則「r」の ${d}let の名前「target」は、規則が受け取る値（with）の名前と重なります。別の名前にします",
            clash("{ ${d}apply: r, ${d}with: { target: 1 } }", rules = "  - id: r\n    with: [target]\n    build: { ${d}let: { target: 1 }, $body }"),
        )
        // 外側の $let と $bind、$let の本体の中の $bind
        assertEquals(
            "transform: ${d}let の名前「v」は、外側の ${d}let の名前と重なります。別の名前にします",
            clash("{ ${d}let: { v: 1 }, ${d}build: { ${d}let: { v: 2 }, $body } }"),
        )
        assertEquals(
            "transform: ${d}let の名前「item」は、外側の ${d}bind の名前と重なります。別の名前にします",
            clash("{ ${d}each: items, ${d}bind: item, ${d}build: { ${d}let: { item: 1 }, $body } }"),
        )
        assertEquals(
            "transform: ${d}bind の名前「v」は、外側の ${d}let の名前と重なります。別の名前にします",
            clash("{ ${d}let: { v: 1 }, ${d}build: { ${d}each: items, ${d}bind: v, ${d}build: 1 } }"),
        )
        assertEquals(
            "transform: ${d}bind の名前「v」は、外側の ${d}let の名前と重なります。別の名前にします",
            clash("{ ${d}let: { v: 1 }, ${d}build: { ${d}group: items, ${d}by: { ${d}copy: k }, ${d}bind: v, ${d}build: 1 } }"),
        )
        // 並んだ別の $let（スコープが重ならない）は、同じ名前を使える。$bind どうしと、$bind と with の重なりは、今までどおり読める
        parse("id: t\nbuild: { a: { ${d}let: { v: 1 }, ${d}build: ${d}v }, b: { ${d}let: { v: 2 }, ${d}build: ${d}v } }")
        parse("id: t\nbuild: { ${d}each: a, ${d}bind: x, ${d}build: { ${d}each: b, ${d}bind: x, ${d}build: { ${d}copy: ., ${d}of: x } } }")
        parse("id: t\nbuild: { ${d}apply: r, ${d}with: { x: 1 } }\nrules:\n  - id: r\n    with: [x]\n    build: { ${d}each: b, ${d}bind: x, ${d}build: { ${d}copy: ., ${d}of: x } }")
    }

    @Test
    fun `書き方の誤りは読み込みエラーになる`() {
        // ほかの主な指示との併記（$build の中に書く）
        assertEquals("transform.build: ${d}each と ${d}let は一緒に書けません", loadError("id: t\nbuild: { ${d}let: { v: 1 }, ${d}each: items, ${d}build: 1 }"))
        assertEquals("transform.build: ${d}let と ${d}apply は一緒に書けません", loadError("id: t\nbuild: { ${d}let: { v: 1 }, ${d}apply: r, ${d}build: 1 }"))
        assertEquals("transform.build: 指示（${d}let）と、出力のキー（name）は一緒に書けません", loadError("id: t\nbuild: { ${d}let: { v: 1 }, ${d}build: 1, name: x }"))
        // $build が無い・空のマップ・マップでない・名前の形
        assertEquals("transform.build: ${d}let には、${d}build（名前を読む本体のひな型）が必要です", loadError("id: t\nbuild: { ${d}let: { v: 1 } }"))
        assertEquals("transform.build.${d}let は {名前: ひな型, …}（1つ以上）で書きます", loadError("id: t\nbuild: { ${d}let: {}, ${d}build: 1 }"))
        assertEquals("transform.build.${d}let は {名前: ひな型, …}（1つ以上）で書きます", loadError("id: t\nbuild: { ${d}let: [v], ${d}build: 1 }"))
        assertEquals("transform.build.${d}let: 名前は英字で始まる英数字で書きます: 1st", loadError("id: t\nbuild: { ${d}let: { 1st: 1 }, ${d}build: 1 }"))
        assertEquals("transform.build.${d}let: 名前は英字で始まる英数字で書きます: ${d}v", loadError("id: t\nbuild: { ${d}let: { ${d}v: 1 }, ${d}build: 1 }"))
    }

    @Test
    fun `fail の中の let の値の format は 埋まらなければ定義のエラーになる`() {
        val inside = parse(
            """
            id: t
            build:
              ${d}fail:
                ${d}let: { text: { ${d}format: 'オーバーライド {id}（{reason}）' } }
                ${d}build: ${d}text
            """,
        )
        assertEquals(listOf("オーバーライド COR-1（重複）"), assertFailsWith<TransformFailure> { run(inside, "id: COR-1\nreason: 重複") }.messages)
        val error = assertFailsWith<IllegalStateException> { run(inside, "id: COR-1") }
        assertTrue(error !is TransformFailure && "\$fail の文面を作れません（埋まらないプレースホルダ: reason" in error.message!!, error.message)
        // $fail の外で組み立てた値は、渡す側の $format を検査しない（$with で渡した値と同じ）。文面は $fail の中で組み立てる
        val outside = parse(
            """
            id: t
            build:
              ${d}let: { text: { ${d}format: 'オーバーライド {id}（{reason}）' } }
              ${d}build: { check: { ${d}fail: ${d}text }, id: { ${d}copy: id } }
            """,
        )
        assertEquals(mapOf("id" to "COR-1"), out(outside, "id: COR-1"))
    }

    @Test
    fun `値を組み立てる間の来歴は捨て 名前から読んだ値の来歴は文書を持たない`() {
        val def = parse("id: t\nbuild: { ${d}let: { v: { ${d}copy: name } }, ${d}build: { direct: { ${d}copy: id }, named: ${d}v, copied: { ${d}copy: ., ${d}of: v } } }")
        val result = run(def, "id: A\nname: 甲")
        assertEquals(mapOf("direct" to "A", "named" to "甲", "copied" to "甲"), YamlIO.toAny(result.term!!))
        assertEquals(
            listOf(Triple(listOf<Any>("direct"), "input.yaml", listOf<Any>("id")), Triple(listOf<Any>("named"), null, emptyList()), Triple(listOf<Any>("copied"), null, emptyList())),
            result.origins.map { Triple(it.output, it.document?.value, it.path) },
        )
    }

    @Test
    fun `ひな型だけを評価する入口でも 束縛名や受け取る値と重なる名前は黙って読み替えない`() {
        val here = SemanticTransform.TemplatePlace(YamlIO.parse("id: A")!!, null, emptyList())
        val self = mapOf<String, (DerivationSelector?) -> SemanticTransform.TemplatePlace?>("item" to { here })
        fun template(name: String) = TransformDef.parseTemplate(YamlIO.parseToRaw("{ ${d}let: { $name: 1 }, ${d}build: { ${d}copy: ., ${d}of: $name } }"), "t")
        assertEquals(1, SemanticTransform.build(template("v"), emptyMap(), here, self).term?.let(YamlIO::toAny))
        assertTrue("\$let の名前「item」は、束縛名と重なります" in assertFailsWith<IllegalStateException> { SemanticTransform.build(template("item"), emptyMap(), here, self) }.message!!)
        assertTrue("\$let の名前「row」は、受け取る値と重なります" in assertFailsWith<IllegalStateException> { SemanticTransform.build(template("row"), mapOf("row" to 1), here, self) }.message!!)
        assertNull(SemanticTransform.build(TransformDef.parseTemplate(YamlIO.parseToRaw("{ ${d}let: { v: { ${d}copy: none } }, ${d}build: ${d}v }"), "t"), emptyMap(), here).term)
    }
}
