package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * パスの `[$名前]`: 名前（繰り返しの名前 → 受け取った値 → ローカルな名前）の値で、マップのキーか配列要素を指定して読む。
 * 読めないとき（キーが無い・値がスカラーでない・場所がスカラー）は「無い」。宣言していない名前は読み込みエラー。
 */
class TransformLookupTest {
    private val d = "$"

    /** root は、繰り返しの中から入力の根を読むための、渡される場所。 */
    private fun parse(text: String) = TransformDef.parse(YamlIO.parseToRaw(text.trimIndent()), places = setOf("root"))

    private val input = """
        current: { maxLength: 20, pattern: "[a-z]+", "2": 二 }
        rows: [甲, 乙, 丙]
        scalar: 文字
        set: { maxLength: 10, label: 件名 }
        attributes: [maxLength, pattern, label]
        columns: { a: [1, 2], b: [x, y] }
    """.trimIndent()

    private fun out(def: TransformDef, params: Map<String, Any?> = emptyMap()): Any? {
        val root = SemanticTransform.TemplatePlace(YamlIO.parseFirst(input)!!, null, emptyList())
        return SemanticTransform.runAt(def, root, params, places = mapOf("root" to root)).term?.let(YamlIO::toAny)
    }

    @Test
    fun `名前の値で マップのキーと配列要素を指定して読める`() {
        val def = parse(
            """
            id: t
            params: [row]
            build:
              ${d}let:
                table: { maxLength: { bases: [string] }, min: { bases: [int, number] } }
                attribute: maxLength
                second: 1
                column: b
                which: set
              ${d}build:
                # マップのキー: ローカルな名前（${d}let）・繰り返しの名前（${d}key）
                byLet: { ${d}copy: 'current[${d}attribute]' }
                bases: { ${d}copy: '[${d}attribute].bases', ${d}of: table }
                byKey: { ${d}eachEntry: set, ${d}build: { ${d}copy: 'current[${d}key]', ${d}of: root } }
                # 配列要素: 受け取った値・ローカルな名前・繰り返しの名前
                byParam: { ${d}copy: 'rows[${d}row]' }
                byLocal: { ${d}copy: 'rows[${d}second]' }
                byIndex: { ${d}each: attributes, ${d}build: { ${d}copy: 'rows[${d}index]', ${d}of: root } }
                # 繰り返しの要素（${d}bind）の値をキーにする
                byBind: { ${d}each: attributes, ${d}bind: name, ${d}build: { ${d}copy: 'set[${d}name]', ${d}of: root } }
                # 数の値でも、場所がマップならキーの文字として読む
                numberKey: { ${d}copy: 'current[${d}row]' }
                # ${d}copy のほかの場所の指定にも書ける
                each: { ${d}each: 'columns[${d}column]', ${d}build: { ${d}copy: . } }
                format: { ${d}format: '{maxLength}', ${d}at: '[${d}which]' }
                applied: { ${d}apply: label, ${d}at: 'rows[${d}second]' }
            rules:
              - { id: label, build: { ${d}format: '要素 {v}', ${d}with: { v: { ${d}copy: . } } } }
            """,
        )
        assertEquals(
            mapOf(
                "byLet" to 20, "bases" to listOf("string"), "byKey" to mapOf("maxLength" to 20),
                "byParam" to "丙", "byLocal" to "乙", "byIndex" to listOf("甲", "乙", "丙"),
                "byBind" to listOf(10, "件名"), "numberKey" to "二",
                "each" to listOf("x", "y"), "format" to "10", "applied" to "要素 乙",
            ),
            out(def, mapOf("row" to 2)),
        )
    }

    @Test
    fun `読めないときは無いになる`() {
        val def = parse(
            """
            id: t
            params: [row]
            build:
              ${d}let:
                unknown: other
                list: [a, b]
                map: { k: v }
                text: abc
                negative: -1
                far: 9
                missing: { ${d}copy: nothing }
              ${d}build:
                noKey: { ${d}copy: 'current[${d}unknown]' }
                arrayValue: { ${d}copy: 'current[${d}list]' }
                mapValue: { ${d}copy: 'current[${d}map]' }
                scalarPlace: { ${d}copy: 'scalar[${d}text]' }
                notNumber: { ${d}copy: 'rows[${d}text]' }
                negative: { ${d}copy: 'rows[${d}negative]' }
                outOfRange: { ${d}copy: 'rows[${d}far]' }
                unbound: { ${d}copy: 'current[${d}missing]' }
                noParam: { ${d}copy: 'rows[${d}row]' }
                noPlace: { ${d}copy: 'nothing[${d}text]' }
                after: { ${d}copy: 'current[${d}unknown].deep' }
                found: { ${d}copy: 'rows[${d}far]', ${d}of: root }
            """,
        )
        assertEquals(emptyMap<String, Any?>(), out(def))
    }

    @Test
    fun `条件の path と比べる値と zip の行でも使える`() {
        val def = parse(
            """
            id: t
            build:
              ${d}let: { attribute: pattern, side: b }
              ${d}build:
                # 条件の path: set と current の両方に書かれている属性
                both:
                  ${d}each: attributes
                  ${d}bind: name
                  ${d}build:
                    ${d}when: [{ of: root, path: 'set[${d}name]', exists: true }, { of: root, path: 'current[${d}name]', exists: true }]
                    ${d}then: ${d}name
                entries:
                  ${d}eachEntry: set
                  ${d}build: { ${d}first: [{ ${d}when: [{ of: root, path: 'current[${d}key]', is: number }], ${d}then: 数 }, 無し] }
                # 比べる値の ${d}copy
                same: { ${d}when: [{ path: current.pattern, equals: { ${d}copy: 'current[${d}attribute]' } }], ${d}then: true }
                # 行を合成した場所（${d}zip の行）でも、名前でたどれる
                zipped: { ${d}zip: { a: columns.a, b: columns.b }, ${d}build: { ${d}copy: '[${d}side]' } }
            """,
        )
        assertEquals(
            mapOf("both" to listOf("maxLength"), "entries" to mapOf("maxLength" to "数", "label" to "無し"), "same" to true, "zipped" to listOf("x", "y")),
            out(def),
        )
    }

    @Test
    fun `宣言していない名前は読み込みエラーになる`() {
        fun error(text: String) = assertFailsWith<RuntimeException> { parse(text) }.message!!
        val tail = "が宣言されていません（ここで読める名前: なし。繰り返しの中では key・index・position。[${d}名前] は、名前の値で配列要素かマップのキーを指定します）"
        // ${d}copy・${d}each・${d}format の ${d}at・${d}apply の ${d}at・${d}zip
        assertEquals("transform: パスの [${d}name] の名前「name」$tail", error("id: t\nbuild: { ${d}copy: 'table[${d}name]' }"))
        fun undeclared(text: String) = error(text).let { assertTrue("パスの [${d}name] の名前「name」が宣言されていません" in it, it) }
        undeclared("id: t\nbuild: { ${d}each: 'table[${d}name]', ${d}build: 1 }")
        undeclared("id: t\nbuild: { ${d}format: '{x}', ${d}at: 'table[${d}name]' }")
        undeclared("id: t\nbuild: { ${d}apply: r, ${d}at: 'table[${d}name]' }\nrules:\n  - { id: r, build: 1 }")
        undeclared("id: t\nbuild: { ${d}zip: { a: 'table[${d}name]' }, ${d}build: 1 }")
        // 条件の path と、比べる値の ${d}copy
        undeclared("id: t\nbuild: { ${d}when: [{ path: 'table[${d}name]', exists: true }], ${d}then: 1 }")
        undeclared("id: t\nbuild: { ${d}when: [{ path: x, equals: { ${d}copy: 'table[${d}name]' } }], ${d}then: 1 }")
        undeclared("id: t\nbuild: { ${d}apply: r }\nrules:\n  - { id: r, when: [{ path: 'table[${d}name]', exists: true }], build: 1 }")
        // 規則の中では、受け取った値だけ（呼び出し側の ${d}let・${d}bind は読めない）
        error("id: t\nbuild: { ${d}let: { name: a }, ${d}build: { ${d}apply: r, ${d}with: { key2: 1 } } }\nrules:\n  - { id: r, with: [key2], build: { ${d}copy: 'table[${d}name]' } }")
            .let { assertTrue("名前「name」が宣言されていません（ここで読める名前: key2。" in it, it) }
        // ${d}let の本体の外・${d}bind の繰り返しの外
        assertTrue("名前「name」が宣言されていません" in error("id: t\nbuild: { a: { ${d}let: { name: a }, ${d}build: 1 }, b: { ${d}copy: 'table[${d}name]' } }"))
        assertTrue("名前「item」が宣言されていません" in error("id: t\nbuild: { a: { ${d}each: items, ${d}bind: item, ${d}build: 1 }, b: { ${d}copy: 'table[${d}item]' } }"))
        // 宣言した名前は読める: params・with・${d}let・${d}bind・繰り返しの名前
        parse("id: t\nparams: [name]\nbuild: { ${d}copy: 'table[${d}name]' }")
        parse("id: t\nbuild: { ${d}copy: 'table[${d}key]' }")
        parse("id: t\nbuild: { ${d}apply: r, ${d}with: { name: a } }\nrules:\n  - { id: r, with: [name], when: [{ path: 'table[${d}name]', exists: true }], build: { ${d}copy: 'table[${d}name]' } }")
    }

    @Test
    fun `名前を受け取らない入口の条件では 今までどおりパスとして読めない`() {
        // レンズの絞り込み・列の each.where は、名前を宣言する場所が無いので、[${d}名前] を黙って「無い」にしない
        val message = assertFailsWith<IllegalArgumentException> {
            TransformDef.parseConditions(YamlIO.parseToRaw("[{ path: 'table[${d}name]', exists: true }]"), "where")
        }.message!!
        assertTrue("配列インデックスが整数ではありません" in message, message)
        assertEquals(1, TransformDef.parseConditions(YamlIO.parseToRaw("[{ path: 'table[0]', exists: true }]"), "where").size)
    }
}
