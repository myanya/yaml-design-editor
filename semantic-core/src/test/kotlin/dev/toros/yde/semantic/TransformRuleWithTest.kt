package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 規則へ値を渡す（`$apply` の `$with` と、規則の `with`）。規則は外側の繰り返しの名前を読めないので、
 * 入れ子をたどる規則が外側の事実（親の名前・親のキーの並び）を要るときに、当てる側が渡す。
 */
class TransformRuleWithTest {
    private val d = "$"

    private fun parse(text: String) = TransformDef.parse(YamlIO.parseToRaw(text))

    // 配列の項目ごとに表 1 つ。表のキーは、親のキーに自分の並び順を足したもの。行の中の配列は、さらに下の表
    private val tables = """
        rules:
          - id: tables
            with: [parent]
            when: [{ path: type, equals: array }]
            build:
              ${d}concat:
                - - name: { ${d}format: "{p}_{key}", ${d}with: { p: { ${d}copy: name, ${d}of: parent } } }
                    keys: { ${d}concat: [{ ${d}copy: keys, ${d}of: parent }, ["seq"]] }
                # 略記の渡す値は、繰り返しを書いた場所（この配列の項目）で計算する
                - ${d}each: item.fields
                  ${d}flatten: true
                  ${d}apply: tables
                  ${d}with:
                    parent:
                      name: { ${d}format: "{p}_{key}", ${d}with: { p: { ${d}copy: name, ${d}of: parent } } }
                      keys: { ${d}concat: [{ ${d}copy: keys, ${d}of: parent }, [{ ${d}format: "{key}_seq" }]] }
          - id: tables
            with: [parent]
            build: []
    """.trimIndent()

    private val input = YamlIO.parseFirst(
        """
        name: todo
        fields:
          - { key: title, type: string }
          - key: comments
            type: array
            item:
              fields:
                - { key: body, type: string }
                - { key: files, type: array, item: { fields: [{ key: path, type: string }] } }
          - { key: labels, type: array, item: { fields: [] } }
        """.trimIndent(),
    )!!

    @Test
    fun `入れ子をたどる規則に 親の名前とキーの並びを渡して 深さの決まっていない木から表を作れる`() {
        val def = parse(
            """
            id: t
            build:
              ${d}each: fields
              ${d}flatten: true
              ${d}apply: tables
              ${d}with:
                parent: { name: { ${d}copy: name }, keys: [{ ${d}format: "{name}_id" }] }
            """.trimIndent() + "\n" + tables,
        )
        val out = YamlIO.toAny(SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(input, null, emptyList())).term!!)
        assertEquals(
            listOf(
                mapOf("name" to "todo_comments", "keys" to listOf("todo_id", "seq")),
                mapOf("name" to "todo_comments_files", "keys" to listOf("todo_id", "comments_seq", "seq")),
                mapOf("name" to "todo_labels", "keys" to listOf("todo_id", "seq")),
            ),
            out,
        )
    }

    @Test
    fun `ひな型の中に書いた $apply の渡す値は いまの場所で計算し 繰り返しの名前も読める`() {
        val def = parse(
            """
            id: t
            build:
              ${d}each: fields
              ${d}bind: f
              ${d}flatten: true
              ${d}build:
                ${d}apply: tables
                ${d}with:
                  parent: { name: { ${d}format: "{n}_x", ${d}with: { n: { ${d}copy: key, ${d}of: f } } }, keys: [k] }
            """.trimIndent() + "\n" + tables,
        )
        val out = YamlIO.toAny(SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(input, null, emptyList())).term!!) as List<*>
        assertEquals(listOf("comments_x_comments", "comments_x_comments_files", "labels_x_labels"), out.map { (it as Map<*, *>)["name"] })
    }

    @Test
    fun `渡す名前と受け取る名前が合わない定義は誤り`() {
        val missing = assertFailsWith<IllegalArgumentException> {
            parse(
                """
                id: t
                build: { ${d}apply: r }
                rules:
                  - { id: r, with: [parent], build: { ${d}copy: name, ${d}of: parent } }
                """.trimIndent(),
            )
        }
        assertTrue("受け取る: parent" in missing.message!!, missing.message)
        val extra = assertFailsWith<IllegalArgumentException> {
            parse(
                """
                id: t
                build: { ${d}apply: r, ${d}with: { parent: x } }
                rules:
                  - { id: r, build: { ${d}copy: name } }
                """.trimIndent(),
            )
        }
        assertTrue("渡す: parent" in extra.message!!, extra.message)
        val differs = assertFailsWith<IllegalStateException> {
            parse(
                """
                id: t
                build: { ${d}apply: r, ${d}with: { parent: x } }
                rules:
                  - { id: r, with: [parent], when: [{ path: a, exists: true }], build: { ${d}copy: name, ${d}of: parent } }
                  - { id: r, build: x }
                """.trimIndent(),
            )
        }
        assertTrue("同じ名前の規則" in differs.message!!, differs.message)
        // 受け取っていない名前は、規則の中で読めない（外側の繰り返しの名前と同じ扱い）
        assertFailsWith<IllegalArgumentException> {
            parse(
                """
                id: t
                build: { ${d}each: xs, ${d}bind: x, ${d}apply: r }
                rules:
                  - { id: r, build: { ${d}copy: name, ${d}of: x } }
                """.trimIndent(),
            )
        }
        // 略記の渡す値は繰り返しの外側で計算するので、その繰り返しの $bind は読めない
        assertFailsWith<IllegalArgumentException> {
            parse(
                """
                id: t
                build: { ${d}each: xs, ${d}bind: x, ${d}apply: r, ${d}with: { p: { ${d}copy: name, ${d}of: x } } }
                rules:
                  - { id: r, with: [p], build: { ${d}copy: name, ${d}of: p } }
                """.trimIndent(),
            )
        }
        // $with は $apply か $format と一緒にだけ
        assertFailsWith<IllegalStateException> { parse("id: t\nbuild: { ${d}each: xs, ${d}build: { a: 1 }, ${d}with: { p: 1 } }") }
    }

    @Test
    fun `渡した値の写しは 入力の足あとに 元の場所として数える`() {
        val def = parse(
            """
            id: t
            build:
              ${d}each: entities
              ${d}bind: e
              ${d}build:
                ${d}each: fields
                ${d}apply: column
                ${d}with: { owner: { ${d}copy: ., ${d}of: e } }
            rules:
              - id: column
                with: [owner]
                build: { ${d}format: "{o}.{key}", ${d}with: { o: { ${d}copy: id, ${d}of: owner } } }
            """.trimIndent(),
        )
        val reads = TransformReads.of(def, emptyMap(), emptyList())
        assertTrue("entities[*].id" in reads, reads.toString())
        assertTrue("entities[*].fields[*].key" in reads, reads.toString())
    }

    // 並びの番号が、入力の別の場所にある番号の一覧に入っているか（MZ の System.json の skillTypes と magicSkills。UX-239）
    @Test
    fun `渡した一覧に 自分の番号があるかを 規則の中の条件で調べられる`() {
        val def = parse(
            """
            id: t
            build:
              ${d}each: skillTypes
              ${d}apply: skillType
              ${d}with: { magic: { ${d}copy: magicSkills } }
            rules:
              - id: skillType
                when: [{ path: ., empty: false }]
                with: [magic]
                build:
                  name: { ${d}copy: . }
                  magic: { ${d}when: { of: magic, includes: ${d}index }, ${d}then: true }
            """.trimIndent(),
        )
        val out = SemanticTransform.runAt(
            def,
            SemanticTransform.TemplatePlace(YamlIO.parseFirst("skillTypes: ['', 術, 技, 祈り]\nmagicSkills: [1, 3]")!!, null, emptyList()),
        ).term!!
        assertEquals(
            listOf(mapOf("name" to "術", "magic" to true), mapOf("name" to "技"), mapOf("name" to "祈り", "magic" to true)),
            YamlIO.toAny(out),
            "一覧に無い番号の要素には、条件つきの項目ごと出ない",
        )
    }

    private fun out(def: TransformDef, input: String, params: Map<String, Any?> = emptyMap()): Any? =
        SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(YamlIO.parseFirst(input)!!, null, emptyList()), params).term?.let(YamlIO::toAny)

    @Test
    fun `名前の参照は 規則が受け取った値と let と bind の名前も読む`() {
        val def = parse(
            """
            id: t
            build:
              ${d}let: { label: { ${d}copy: label } }
              ${d}build:
                ${d}each: items
                ${d}bind: item
                ${d}build:
                  ${d}apply: row
                  ${d}with: { item: ${d}item, label: ${d}label, tags: { ${d}copy: tags } }
            rules:
              - id: row
                with: [item, label, tags]
                build:
                  # スカラー・配列・マップのどれも、{${d}copy: ., ${d}of: 名前} と同じ値になる
                  label: ${d}label
                  tags: ${d}tags
                  item: ${d}item
                  same: { ${d}copy: ., ${d}of: item }
                  text: { ${d}format: '{l}: {n}', ${d}with: { l: ${d}label, n: { ${d}copy: name, ${d}of: item } } }
                  first: { ${d}first: [{ ${d}number: ${d}label }, ${d}label] }
            """.trimIndent(),
        )
        val item = mapOf("name" to "a", "tags" to listOf("x", "y"))
        assertEquals(
            listOf(mapOf("label" to "見出し", "tags" to listOf("x", "y"), "item" to item, "same" to item, "text" to "見出し: a", "first" to "見出し")),
            out(def, "label: 見出し\nitems: [{ name: a, tags: [x, y] }]"),
        )
        // 渡されなかった値（「無い」）を読むと「無い」
        assertEquals(listOf(mapOf("item" to mapOf("name" to "b"), "same" to mapOf("name" to "b"))), out(def, "items: [{ name: b }]"))
    }

    @Test
    fun `params と同じ名前の with と bind は 読み込みエラーになる`() {
        fun error(text: String) = assertFailsWith<RuntimeException> { parse(text.trimIndent()) }.message!!
        // 同じ名前だと、${d}名前 は params の値を、${d}of: 名前 は with の値を読む。黙って別の値を読む書き方なので、読み込みで止める
        assertEquals(
            "transform.rules[0].with: 規則「r」の受け取る値の名前「mode」は、変換が受け取る値（params）の名前と重なります。別の名前にします",
            error(
                """
                id: t
                params: [mode]
                build: { ${d}apply: r, ${d}with: { mode: 渡した値 } }
                rules:
                  - { id: r, with: [mode], build: { named: ${d}mode, local: { ${d}copy: ., ${d}of: mode } } }
                """,
            ),
        )
        // 繰り返しの ${d}bind（${d}each・${d}eachEntry・${d}group）も同じ。build の中でも、規則の中でも
        assertEquals(
            "transform: ${d}bind の名前「mode」は、変換が受け取る値（params）の名前と重なります。別の名前にします",
            error("id: t\nparams: [mode]\nbuild: { ${d}each: items, ${d}bind: mode, ${d}build: ${d}mode }"),
        )
        assertEquals(
            "transform: 規則「r」の ${d}bind の名前「mode」は、変換が受け取る値（params）の名前と重なります。別の名前にします",
            error("id: t\nparams: [mode]\nbuild: { ${d}apply: r }\nrules:\n  - { id: r, build: { ${d}group: items, ${d}by: { ${d}copy: kind }, ${d}bind: mode, ${d}build: { ${d}copy: key } } }"),
        )
        assertTrue("${d}bind の名前「mode」は、変換が受け取る値（params）の名前と重なります" in
            error("id: t\nparams: [mode]\nbuild: { ${d}eachEntry: table, ${d}bind: mode, ${d}build: 1 }"))
        // params と重ならない名前は、今までどおり読める（${d}bind どうし・${d}bind と with の重なりも、内側が優先するまま）
        val def = parse(
            """
            id: t
            params: [mode]
            build: { ${d}each: items, ${d}bind: item, ${d}build: { ${d}apply: r, ${d}with: { item: ${d}item } } }
            rules:
              - { id: r, with: [item], build: { mode: ${d}mode, name: { ${d}copy: name, ${d}of: item }, inner: { ${d}each: tags, ${d}bind: item, ${d}build: ${d}item } } }
            """.trimIndent(),
        )
        assertEquals(
            listOf(mapOf("mode" to "受け取った値", "name" to "a", "inner" to listOf("x", "y"))),
            out(def, "items: [{ name: a, tags: [x, y] }]", mapOf("mode" to "受け取った値")),
        )
    }

    @Test
    fun `条件の比べる値と path にも ローカルな名前を書ける`() {
        val def = TransformDef.parse(YamlIO.parseToRaw(
            """
            id: t
            build:
              ${d}each: items
              ${d}build:
                ${d}apply: judge
                ${d}with: { value: { ${d}copy: value }, limit: { ${d}copy: limit, ${d}of: settings }, allowed: { ${d}copy: allowed, ${d}of: settings }, table: { ${d}copy: ., ${d}of: settings } }
            rules:
              - id: judge
                with: [value, limit, allowed, table]
                build:
                  over: { ${d}when: [{ path: ${d}value, gt: ${d}limit }], ${d}then: true }
                  same: { ${d}when: [{ path: name, equals: ${d}value }], ${d}then: true }
                  allowed: { ${d}when: [{ path: name, oneOf: ${d}allowed }], ${d}then: true }
                  listed: { ${d}when: [{ path: name, oneOf: [z, ${d}allowed] }], ${d}then: true }
                  array: { ${d}when: [{ path: ${d}allowed, is: array }], ${d}then: true }
                  # マップになる値は、値の種類の条件を前に並べて分ける（並べないと定義のエラー。TransformConditionOperandTest）
                  map: { ${d}when: [{ path: ${d}table, is: string }, { path: name, equals: ${d}table }], ${d}then: true }
                  has: { ${d}when: [{ of: allowed, path: ., includes: ${d}value }], ${d}then: true }
            """.trimIndent(),
        ), places = setOf("settings"))
        assertEquals(
            listOf(
                mapOf("over" to true, "array" to true),
                mapOf("same" to true, "allowed" to true, "listed" to true, "array" to true, "has" to true),
                mapOf("listed" to true, "array" to true),
            ),
            SemanticTransform.runAt(
                def, SemanticTransform.TemplatePlace(YamlIO.parseFirst("items: [{ name: n, value: 12 }, { name: a, value: a }, { name: z }]")!!, null, emptyList()),
                places = mapOf("settings" to SemanticTransform.TemplatePlace(YamlIO.parseFirst("limit: 10\nallowed: [a, b]")!!, null, emptyList())),
            ).term?.let(YamlIO::toAny),
        )
    }

    @Test
    fun `読めない名前の参照は読み込みエラーになる`() {
        fun error(text: String) = assertFailsWith<RuntimeException> { parse(text) }.message!!
        // 規則の中で、受け取っていない名前（呼び出し側の with ではない）
        val undeclared = error("id: t\nbuild: { ${d}apply: r, ${d}with: { a: 1 } }\nrules:\n  - id: r\n    with: [a]\n    build: { v: ${d}b }")
        assertEquals("transform: 受け取る値「${d}b」が params に宣言されていません（ここで読める名前: a。繰り返しの中では key・index・position。文字 ${d} で始まる値は ${d}${d} と書きます）", undeclared)
        // 渡される場所とクエリの束縛名は、${d}名前 では読めない（${d}of で読む）
        assertTrue("受け取る値「${d}model」が params に宣言されていません" in assertFailsWith<RuntimeException> {
            TransformDef.parse(YamlIO.parseToRaw("id: t\nbuild: { v: ${d}model }"), places = setOf("model"))
        }.message!!)
        // 条件の比べる値と path
        assertTrue("条件の「${d}b」が params に宣言されていません" in error("id: t\nbuild: { ${d}when: [{ path: x, equals: ${d}b }], ${d}then: 1 }"))
        assertTrue("条件の「${d}b」が params に宣言されていません" in error("id: t\nbuild: 1\nrules:\n  - { id: r, when: [{ path: ${d}b, exists: true }], build: 1 }"))
        // ${d}bind の名前は、繰り返しの中だけで読める
        assertTrue("受け取る値「${d}item」が params に宣言されていません" in error("id: t\nbuild: { a: { ${d}each: items, ${d}bind: item, ${d}build: 1 }, b: ${d}item }"))
        // 繰り返しの略記の ${d}with は、繰り返しを書いた場所で計算するので、その ${d}bind は読めない
        assertTrue("受け取る値「${d}item」が params に宣言されていません" in
            error("id: t\nbuild: { ${d}each: items, ${d}bind: item, ${d}apply: r, ${d}with: { a: ${d}item } }\nrules:\n  - { id: r, with: [a], build: 1 }"))
    }
}
