package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 変換のひな型の語 `$fail`: 文面（文字）か文面の配列が届いたら、その文面のエラー（[TransformFailure]）で変換を止める。
 * 「無い」と空の配列では止まらない。文面を作る `$format` が埋まらないときは、黙って通さずに定義のエラーにする。
 */
class TransformFailTest {
    private val d = "$"

    private fun definition(build: String, rules: String? = null) = TransformDef.parse(
        YamlIO.parseToRaw("id: check\nbuild:\n" + build.trimIndent().prependIndent("  ") + (rules?.let { "\nrules:\n" + it.trimIndent().prependIndent("  ") } ?: "")),
    )

    private fun run(def: TransformDef, input: Any? = mapOf("id" to "COR-1", "target" to "FLD-x")) =
        SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(YamlIO.fromAny(input), DocumentId("input.yaml"), emptyList()))

    private fun messages(def: TransformDef, input: Any? = mapOf("id" to "COR-1", "target" to "FLD-x")): List<String> =
        assertFailsWith<TransformFailure> { run(def, input) }.messages

    @Test
    fun `文面が届くと その文面だけのエラーで変換が止まる`() {
        val failure = assertFailsWith<TransformFailure> { run(definition("{ ${d}fail: 受け付けない入力です }")) }
        assertEquals(listOf("受け付けない入力です"), failure.messages)
        assertEquals("受け付けない入力です", failure.message, "例外の文面に前置きを付けない")
        // $format で組み立てた文面と、$when を添えた形
        assertEquals(
            listOf("オーバーライド COR-1（対象 FLD-x）は受け付けません"),
            messages(definition("{ ${d}fail: { ${d}format: 'オーバーライド {id}（対象 {target}）は受け付けません' } }")),
        )
        assertEquals(
            listOf("対象 FLD-x は変えられません"),
            messages(definition("{ ${d}when: [{ path: target, startsWith: FLD- }], ${d}fail: { ${d}format: '対象 {target} は変えられません' } }")),
        )
        // 出力のマップの中に書いても止まる（キーの値として評価される）
        assertEquals(listOf("止める"), messages(definition("{ id: { ${d}copy: id }, check: { ${d}fail: 止める } }")))
    }

    @Test
    fun `値が無いときと空の配列では止まらず 結果は無いになる`() {
        // 条件に合わない・読む場所が無い・空の配列
        for (value in listOf(
            "{ ${d}when: [{ path: target, startsWith: TYP- }], ${d}then: 型は変えられません }",
            "{ ${d}copy: violations }",
            "[]",
            "{ ${d}each: missing, ${d}build: { ${d}copy: . } }",
            "{ ${d}concat: [] }",
        )) {
            val result = run(definition("{ id: { ${d}copy: id }, check: { ${d}fail: $value } }"))
            assertEquals(mapOf("id" to "COR-1"), YamlIO.toAny(result.term!!), "止まらず、キーごと出力から落ちる: $value")
        }
        assertNull(run(definition("{ ${d}fail: { ${d}copy: violations } }")).term)
        // 配列の中の「無い」要素は飛ばされるので、残りが無ければ止まらない
        val skipped = definition("{ ${d}fail: [{ ${d}when: [{ path: target, startsWith: TYP- }], ${d}then: 型は変えられません }] }")
        assertNull(run(skipped).term)
    }

    @Test
    fun `条件が成り立たないときは 文面のひな型を評価しない`() {
        // 文面のプレースホルダは埋まらないが、$when が成り立たないので $fail に届かない
        val guarded = "{ ${d}when: [{ path: target, startsWith: TYP- }], ${d}then: { ${d}fail: { ${d}format: '{missing} は受け付けません' } } }"
        assertNull(run(definition(guarded)).term)
        val added = "{ ${d}when: [{ path: target, startsWith: TYP- }], ${d}fail: { ${d}format: '{missing} は受け付けません' } }"
        assertNull(run(definition(added)).term)
    }

    @Test
    fun `配列が届くと 文面を 1 件ずつ出し 同じ文面は 1 件にする`() {
        val input = mapOf(
            "corrections" to listOf(
                mapOf("id" to "COR-1", "target" to "TYP-a"), mapOf("id" to "COR-2", "target" to "FLD-b"),
                mapOf("id" to "COR-3", "target" to "TYP-c"), mapOf("id" to "COR-1", "target" to "TYP-a"),
            ),
        )
        val each = definition(
            """
            ${d}fail:
              ${d}each: corrections
              ${d}build:
                ${d}when: [{ path: target, startsWith: TYP- }]
                ${d}then: { ${d}format: 'オーバーライド {id}（対象 {target}）は受け付けません' }
            """,
        )
        assertEquals(
            listOf("オーバーライド COR-1（対象 TYP-a）は受け付けません", "オーバーライド COR-3（対象 TYP-c）は受け付けません"),
            messages(each, input),
        )
        // 入れ子の繰り返しを $flatten で 1 つの配列にして渡す
        val flattened = definition(
            """
            ${d}fail:
              ${d}each: corrections
              ${d}flatten: true
              ${d}build:
                - { ${d}when: [{ path: target, startsWith: TYP- }], ${d}then: { ${d}format: '{id}: 型は変えられません' } }
                - { ${d}when: [{ path: id, equals: COR-3 }], ${d}then: { ${d}format: '{id}: 廃止されました' } }
            """,
        )
        assertEquals(listOf("COR-1: 型は変えられません", "COR-3: 型は変えられません", "COR-3: 廃止されました"), messages(flattened, input))
        // 書いたとおりの配列と $concat
        assertEquals(listOf("一つ目", "二つ目"), messages(definition("{ ${d}fail: [一つ目, 二つ目, 一つ目] }")))
        assertEquals(listOf("一つ目", "二つ目"), messages(definition("{ ${d}fail: { ${d}concat: [[一つ目], [二つ目]] } }")))
    }

    @Test
    fun `文面のプレースホルダが埋まらないときは 黙って通さず 定義のエラーにする`() {
        val direct = assertFailsWith<IllegalStateException> { run(definition("{ ${d}fail: { ${d}format: '{id} の {attribute}（{reason}）は受け付けません' } }")) }
        assertTrue(direct !is TransformFailure)
        assertEquals(
            "変換「check」: ${d}fail の文面を作れません（埋まらないプレースホルダ: attribute・reason。ひな型: {id} の {attribute}（{reason}）は受け付けません）。" +
                "埋まらないときに別の文面にするなら、${d}first に並べます（最後の選択肢は、埋まらなければこのエラーになります）",
            direct.message,
        )
        // 配列の要素の文面・$with で渡す値・呼び出した規則の中の文面も同じ（「無い」になって飛ばされない）
        val input = mapOf("corrections" to listOf(mapOf("id" to "COR-1", "target" to "TYP-a"), mapOf("target" to "TYP-b")))
        val element = definition("{ ${d}fail: { ${d}each: corrections, ${d}build: { ${d}format: 'オーバーライド {id} は受け付けません' } } }")
        assertTrue("埋まらないプレースホルダ: id" in assertFailsWith<IllegalStateException> { run(element, input) }.message!!)
        val with = definition("{ ${d}fail: { ${d}format: '{c} は受け付けません', ${d}with: { c: { ${d}copy: missing } } } }")
        assertTrue("埋まらないプレースホルダ: c" in assertFailsWith<IllegalStateException> { run(with) }.message!!)
        val rule = definition(
            "{ ${d}fail: { ${d}apply: text } }",
            "- { id: text, build: { ${d}format: '{id}（{missing}）は受け付けません' } }",
        )
        assertTrue("埋まらないプレースホルダ: missing" in assertFailsWith<IllegalStateException> { run(rule) }.message!!)
        // $format が読む場所が無いときも同じ
        val at = definition("{ ${d}fail: { ${d}format: '{id} は受け付けません', ${d}at: missing } }")
        assertTrue("${d}format が読む場所がありません" in assertFailsWith<IllegalStateException> { run(at) }.message!!)
    }

    @Test
    fun `埋まらないときの別の文面は first に並べ fail の外の format は今までどおり無いになる`() {
        val fallback = definition("{ ${d}fail: { ${d}first: [{ ${d}format: '{id} の {attribute} は受け付けません' }, { ${d}format: '{id} は受け付けません' }] } }")
        assertEquals(listOf("COR-1 は受け付けません"), messages(fallback))
        // $first を抜けた後の文面は、また検査する
        val after = definition(
            "{ ${d}fail: [{ ${d}first: [{ ${d}format: '{missing}' }, 決まった文面] }, { ${d}format: '{missing} は受け付けません' }] }",
        )
        assertTrue("埋まらないプレースホルダ: missing" in assertFailsWith<IllegalStateException> { run(after) }.message!!)
        // $fail の外の $format は、埋まらなければ「無い」（キーごと落ちる）。$fail を評価した後も変わらない
        val outside = definition(
            "{ check: { ${d}fail: { ${d}copy: violations } }, label: { ${d}format: '{missing}' }, id: { ${d}copy: id } }",
        )
        assertEquals(mapOf("id" to "COR-1"), YamlIO.toAny(run(outside).term!!))
        // $fail の外の $first は、最後の選択肢が埋まらなくても「無い」のまま
        val outsideFirst = definition("{ label: { ${d}first: [{ ${d}format: '{missing1}' }, { ${d}format: '{missing2}' }] }, id: { ${d}copy: id } }")
        assertEquals(mapOf("id" to "COR-1"), YamlIO.toAny(run(outsideFirst).term!!))
    }

    @Test
    fun `fail の中の first は 最後の選択肢が埋まらなければ 黙って通さず 定義のエラーにする`() {
        // 選択肢がすべて埋まらない: 最後の選択肢のプレースホルダで止まる（前の選択肢は、今までどおり次へ進むだけ）
        val all = definition("{ ${d}fail: { ${d}first: [{ ${d}format: '{id} の {missing1}' }, { ${d}format: '{id} の {missing2}' }] } }")
        val e = assertFailsWith<IllegalStateException> { run(all) }
        assertTrue(e !is TransformFailure)
        assertEquals(
            "変換「check」: ${d}fail の文面を作れません（埋まらないプレースホルダ: missing2。ひな型: {id} の {missing2}）。" +
                "埋まらないときに別の文面にするなら、${d}first に並べます（最後の選択肢は、埋まらなければこのエラーになります）",
            e.message,
        )
        // 選択肢が 1 つだけでも、最後の選択肢
        val single = definition("{ ${d}fail: { ${d}first: [{ ${d}format: '{missing}' }] } }")
        assertTrue("埋まらないプレースホルダ: missing" in assertFailsWith<IllegalStateException> { run(single) }.message!!)
        // 入れ子の $first: 外側の最後でない選択肢の中は、内側の最後の選択肢も「無い」のまま
        val nested = definition(
            "{ ${d}fail: { ${d}first: [{ ${d}first: [{ ${d}format: '{missing1}' }, { ${d}format: '{missing2}' }] }, { ${d}format: '{id} は受け付けません' }] } }",
        )
        assertEquals(listOf("COR-1 は受け付けません"), messages(nested))
        // 最後の選択肢が $when つきで、条件が成り立たなければ「無い」（違反なし。$format を評価しない）
        val guarded = definition(
            "{ ${d}fail: { ${d}first: [{ ${d}format: '{missing1}' }, { ${d}when: [{ path: target, startsWith: TYP- }], ${d}then: { ${d}format: '{missing2}' } }] } }",
        )
        assertNull(run(guarded).term)
        // 最後の選択肢が $copy で、値が無ければ「無い」（$copy は今までどおり）
        val copied = definition("{ ${d}fail: { ${d}first: [{ ${d}format: '{missing1}' }, { ${d}copy: violations }] } }")
        assertNull(run(copied).term)
        // 最後の選択肢から呼んだ規則の中の $format も、埋まらなければエラー
        val rule = definition(
            "{ ${d}fail: { ${d}first: [{ ${d}format: '{missing1}' }, { ${d}apply: text }] } }",
            "- { id: text, build: { ${d}format: '{id}（{missing2}）' } }",
        )
        assertTrue("埋まらないプレースホルダ: missing2" in assertFailsWith<IllegalStateException> { run(rule) }.message!!)
    }

    @Test
    fun `fail の中の value の format も 埋まらなければ 定義のエラーにする`() {
        // 埋まれば、その文面で止まる
        assertEquals(listOf("COR-1（対象 FLD-x）"), messages(definition("{ ${d}fail: { ${d}value: { format: '{id}（対象 {target}）' } } }")))
        val direct = assertFailsWith<IllegalStateException> { run(definition("{ ${d}fail: { ${d}value: { format: '{id} の {missing}' } } }")) }
        assertTrue(direct !is TransformFailure)
        assertEquals(
            "変換「check」: ${d}fail の文面を作れません（埋まらないプレースホルダ: missing。ひな型: {id} の {missing}）。" +
                "埋まらないときに別の文面にするなら、${d}value の first に並べます（最後の選択肢は、埋まらなければこのエラーになります）",
            direct.message,
        )
        // 式の first: 最後でない選択肢は次へ進み、最後の選択肢が埋まらなければエラー
        val fallback = definition("{ ${d}fail: { ${d}value: { first: ['{id} の {missing}', '{id} は受け付けません'] } } }")
        assertEquals(listOf("COR-1 は受け付けません"), messages(fallback))
        val all = definition("{ ${d}fail: { ${d}value: { first: ['{id} の {missing1}', '{id} の {missing2}'] } } }")
        assertTrue("埋まらないプレースホルダ: missing2" in assertFailsWith<IllegalStateException> { run(all) }.message!!)
        // ひな型の $first の、最後でない選択肢の中は「無い」のまま。最後の選択肢ならエラー
        val inFirst = definition("{ ${d}fail: { ${d}first: [{ ${d}value: { format: '{id} の {missing}' } }, { ${d}format: '{id} は受け付けません' }] } }")
        assertEquals(listOf("COR-1 は受け付けません"), messages(inFirst))
        val lastOfFirst = definition("{ ${d}fail: { ${d}first: [{ ${d}format: '{missing1}' }, { ${d}value: { format: '{id} の {missing2}' } }] } }")
        assertTrue("埋まらないプレースホルダ: missing2" in assertFailsWith<IllegalStateException> { run(lastOfFirst) }.message!!)
        // 繰り返しの要素ごとの文面でも同じ（「無い」になって飛ばされない）
        val input = mapOf("corrections" to listOf(mapOf("id" to "COR-1"), mapOf("target" to "TYP-b")))
        val element = definition("{ ${d}fail: { ${d}each: corrections, ${d}build: { ${d}value: { format: 'オーバーライド {id} は受け付けません' } } } }")
        assertTrue("埋まらないプレースホルダ: id" in assertFailsWith<IllegalStateException> { run(element, input) }.message!!)
        // format ではない式（読み出し）が得られないのは、$copy と同じく「無い」
        assertNull(run(definition("{ ${d}fail: { ${d}value: { path: violations } } }")).term)
        // $fail の外の $value は、今までどおり「無い」（キーごと落ちる）
        val outside = definition("{ label: { ${d}value: { format: '{id} の {missing}' } }, id: { ${d}copy: id } }")
        assertEquals(mapOf("id" to "COR-1"), YamlIO.toAny(run(outside).term!!))
    }

    @Test
    fun `規則の中でも止まり 規則へ渡した文面は 渡す側で組み立てたものを使う`() {
        val inRule = definition(
            "{ ${d}apply: reject-types }",
            """
            - id: reject-types
              build:
                ${d}when: [{ path: target, startsWith: FLD- }]
                ${d}then: { ${d}fail: { ${d}format: '{id}: 項目は変えられません' } }
            """,
        )
        assertEquals(listOf("COR-1: 項目は変えられません"), messages(inRule))
        // 規則が受け取った値（文面の配列）で止める形
        val passed = definition(
            "{ ${d}apply: reject, ${d}with: { violations: [{ ${d}format: '{id}: 一つ目' }, 二つ目] } }",
            "- { id: reject, with: [violations], build: { ${d}fail: { ${d}copy: ., ${d}of: violations } } }",
        )
        assertEquals(listOf("COR-1: 一つ目", "二つ目"), messages(passed))
        val none = definition(
            "{ ${d}apply: reject, ${d}with: { violations: [] } }",
            "- { id: reject, with: [violations], build: { ${d}fail: { ${d}copy: ., ${d}of: violations } } }",
        )
        assertNull(run(none).term)
    }

    @Test
    fun `文面にならない値が届いたら 黙って通さず 定義のエラーにする`() {
        fun failure(value: String, input: Any? = mapOf("empty" to "", "count" to 3, "nested" to listOf(listOf("a")), "record" to mapOf("a" to 1))): String {
            val e = assertFailsWith<IllegalStateException> { run(definition("{ ${d}fail: $value }"), input) }
            assertTrue(e !is TransformFailure, value)
            return e.message!!
        }
        val expected = "変換「check」: ${d}fail の値は、文面（空でない文字）か、文面の配列で書きます"
        assertEquals("$expected（文面が空です。場所: (root)）", failure("{ ${d}copy: empty }"))
        assertEquals("$expected（文字ではない値が渡されました: 3。場所: (root)）", failure("{ ${d}copy: count }"))
        assertEquals("$expected（配列の中に配列が渡されました。場所: (root)）", failure("{ ${d}copy: nested }"))
        assertEquals("$expected（マップが渡されました。場所: (root)）", failure("{ ${d}copy: record }"))
        assertEquals("$expected（マップが渡されました。場所: (root)）", failure("{ ${d}each: nested, ${d}build: { message: x } }"))
    }

    @Test
    fun `形の誤りは 読み込みの段階でエラーになる`() {
        fun error(build: String): String = assertFails { definition(build) }.message!!
        assertEquals("transform.build: 指示（${d}fail）と、出力のキー（id）は一緒に書けません", error("{ ${d}fail: 止める, id: x }"))
        assertEquals("transform.build: ${d}fail と ${d}of は一緒に書けません", error("{ ${d}fail: 止める, ${d}of: model }"))
        assertTrue("一緒に書けません" in error("{ ${d}fail: 止める, ${d}copy: id }"))
        val expected = "${d}fail は、文面（空でない文字）か、文面の配列で書きます"
        assertEquals("transform.build.${d}fail: $expected（文面が空です）", error("{ ${d}fail: '' }"))
        assertEquals("transform.build.${d}fail: $expected（文面が空です）", error("{ ${d}fail: }"))
        assertEquals("transform.build.${d}fail: $expected（文字ではない値です: 3）", error("{ ${d}fail: 3 }"))
        assertEquals("transform.build.${d}fail: $expected（文字ではない値です: true）", error("{ ${d}fail: true }"))
        assertEquals(
            "transform.build.${d}fail: $expected（マップは書けません。条件は ${d}when、文面の組み立ては ${d}format で書きます）",
            error("{ ${d}fail: { message: 止める } }"),
        )
        assertEquals("transform.build.${d}fail[1]: $expected（文面が空です）", error("{ ${d}fail: [止める, ''] }"))
        assertEquals("transform.build.${d}fail[0]: $expected（配列の中に配列は書けません）", error("{ ${d}fail: [[止める]] }"))
        // 条件つきの値（$when と $then）と $first の選択肢の中も見る
        assertEquals(
            "transform.build.${d}fail.${d}then: $expected（文字ではない値です: 3）",
            error("{ ${d}fail: { ${d}when: [{ path: target, exists: true }], ${d}then: 3 } }"),
        )
        assertEquals(
            "transform.build.${d}fail.${d}then: $expected（マップは書けません。条件は ${d}when、文面の組み立ては ${d}format で書きます）",
            error("{ ${d}fail: { ${d}when: [{ path: target, exists: true }], ${d}then: { message: 止める } } }"),
        )
        assertEquals(
            "transform.build.${d}fail: $expected（マップは書けません。条件は ${d}when、文面の組み立ては ${d}format で書きます）",
            error("{ ${d}fail: { ${d}when: [{ path: target, exists: true }], message: 止める } }"),
        )
        assertEquals("transform.build.${d}fail.${d}first[1]: $expected（文面が空です）", error("{ ${d}fail: { ${d}first: [{ ${d}format: '{id}' }, ''] } }"))
        assertEquals(
            "transform.build.${d}fail[0].${d}then.${d}first[0]: $expected（配列の中に配列は書けません）",
            error("{ ${d}fail: [{ ${d}when: [{ path: target, exists: true }], ${d}then: { ${d}first: [[止める]] } }] }"),
        )
        // 正しい形は読める（条件つきの文面・$first に並べた文面と配列）
        definition("{ ${d}fail: { ${d}when: [{ path: target, exists: true }], ${d}then: [一つ目, 二つ目] } }")
        definition("{ ${d}fail: { ${d}first: [{ ${d}copy: violations }, [一つ目], 二つ目] } }")
        // 規則名・受け取る値の名前は、ほかの語の中と同じに調べる
        assertTrue("規則「missing」が rules にありません" in error("{ ${d}fail: { ${d}apply: missing } }"))
        assertTrue("受け取る値「${d}name」が params に宣言されていません" in error("{ ${d}fail: ${d}name }"))
    }

    @Test
    fun `ひな型だけを評価する入口では使えない`() {
        val template = TransformDef.parseTemplate(YamlIO.parseToRaw("{ ${d}fail: 止める }"), "do")
        val here = SemanticTransform.TemplatePlace(YamlIO.fromAny(mapOf("id" to "x")), null, emptyList())
        val e = assertFailsWith<IllegalStateException> { SemanticTransform.build(template, emptyMap(), here) }
        assertTrue(e !is TransformFailure)
        assertEquals("変換「template」: この入口では ${d}fail を使えません（変換定義の build・rules で使います。操作の前提は require に書きます）", e.message)
        // 条件に合わず、届かなければ評価しない（ほかの語と同じ）
        val guarded = TransformDef.parseTemplate(YamlIO.parseToRaw("{ ${d}when: [{ path: id, equals: y }], ${d}then: { ${d}fail: 止める } }"), "do")
        assertNull(SemanticTransform.build(guarded, emptyMap(), here).term)
    }

    @Test
    fun `止まらなかったときは 出どころを残さず 読む場所は定義の読み取りに数える`() {
        val def = definition(
            """
            id: { ${d}copy: id }
            check:
              ${d}fail:
                ${d}each: corrections
                ${d}build:
                  ${d}when: [{ path: target, startsWith: TYP- }]
                  ${d}then: { ${d}format: '{id} は受け付けません' }
            """,
        )
        val result = run(def, mapOf("id" to "X", "corrections" to listOf(mapOf("id" to "COR-1", "target" to "FLD-a"))))
        assertEquals(mapOf("id" to "X"), YamlIO.toAny(result.term!!))
        assertEquals(listOf(listOf<Any>("id")), result.origins.map { it.output }, "文面の組み立ての出どころは、出力の出どころにしない")
        assertEquals(
            listOf("id", "corrections", "corrections[*].target", "corrections[*].id"),
            TransformReads.of(def, emptyMap(), emptyList()),
        )
    }
}
