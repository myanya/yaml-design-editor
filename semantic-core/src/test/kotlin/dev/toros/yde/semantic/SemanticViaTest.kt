package dev.toros.yde.semantic

import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.parseYPath
import dev.toros.yde.semantic.schema.QueryNodeKind
import dev.toros.yde.semantic.schema.SchemaTreeParser
import dev.toros.yde.semantic.schema.ValueExpr
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFails
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 値の式の「参照を 1 段辿る」読み出しと入れ物（`via`）のテスト。ビューの派生列（旧 computed の lookup）が
 * 「クエリ＋値の式」の形に落ちることを固定する。参照は線として辿り（検査の edge と同じ突き合わせ）、
 * ちょうど 1 本のときだけ相手が決まる。相手の出現は `in` の指定に合うものを定義出現優先で 1 つ。
 */
class SemanticViaTest {

    private fun schema(id: String, yaml: String) = SchemaTreeParser.parse(yaml.trimIndent(), fallbackId = id)

    private val attr = schema(
        "attr",
        """
        id: attr
        root:
          type: object
          fields:
            - key: attrs
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id }
                  - { key: vtype, type: ref }
                  - { key: tags, type: array, item: { type: ref } }
                  - { key: marks, type: array, item: { type: ref } }
                  - { key: links, type: array, item: { type: object, fields: [{ key: to, type: ref }, { key: note, type: string }] } }
        """,
    )
    private val vt = schema(
        "vt",
        """
        id: vt
        root:
          type: object
          fields:
            - key: types
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id }
                  - { key: name, type: string }
                  - { key: maxLength, type: int }
                  - { key: group, type: ref }
                  - { key: seeAlso, type: array, item: { type: ref } }
        """,
    )
    private val ddl = schema(
        "vt-ddl",
        """
        id: vt-ddl
        root:
          type: object
          fields:
            - key: mappings
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id }
                  - { key: to, type: string }
        """,
    )

    private val grp = schema(
        "grp",
        """
        id: grp
        root:
          type: object
          fields:
            - key: groups
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id }
                  - { key: label, type: string }
        """,
    )

    private val attrsDoc = DocumentId("attrs.yaml")
    private val trees = mapOf(
        "attrs.yaml" to YamlIO.parse(
            "attrs:\n  - { id: FLD-TITLE, vtype: VT-TITLE, tags: [VT-TITLE, VT-NOTE], marks: [VT-NOTE, GRP-TEXT], links: [{ to: GRP-TEXT, note: a }, { to: VT-NOTE, note: b }] }\n  - { id: FLD-FREE }\n  - { id: FLD-NOTE, vtype: VT-NOTE }",
        ),
        "types.yaml" to YamlIO.parse("types:\n  - { id: VT-TITLE, name: タイトル, maxLength: 100, group: GRP-TEXT, seeAlso: [VT-NOTE, GRP-TEXT] }\n  - { id: VT-NOTE, name: メモ }"),
        "ddl-mapping.yaml" to YamlIO.parse("mappings:\n  - { id: VT-TITLE, to: \"varchar({maxLength})\" }"),
        "groups.yaml" to YamlIO.parse("groups:\n  - { id: GRP-TEXT, label: 文字 }"),
    )
    private val snapshot = SemanticEngine.build(
        SemanticInput(
            1,
            listOf(
                SemanticDocument(attrsDoc, trees.getValue("attrs.yaml"), attr, "attr"),
                SemanticDocument(DocumentId("types.yaml"), trees.getValue("types.yaml"), vt, "vt"),
                SemanticDocument(DocumentId("ddl-mapping.yaml"), trees.getValue("ddl-mapping.yaml"), ddl, "vt-ddl"),
                SemanticDocument(DocumentId("groups.yaml"), trees.getValue("groups.yaml"), grp, "grp"),
            ),
        ),
    )

    private fun env(id: String, index: Int): SemanticValues.Environment {
        val path = parseYPath("attrs[$index]")
        return SemanticValues.Environment(
            tree = { d -> trees[d.value] },
            current = SemanticQueryNodeRef(QueryNodeKind.ENTITY, id, null, null, attrsDoc, path),
            currentOccurrence = SemanticExpression.Occurrence(attrsDoc, path),
            graph = snapshot.graph,
        )
    }

    private val derived: ValueExpr = ValueExpr.parseValue(
        mapOf(
            "format" to mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt-ddl"), "path" to "to"),
            "scopes" to listOf(
                mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt-ddl")),
                mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt")),
            ),
        ),
        "value",
    )

    @Test
    fun `参照を辿った相手のひな型を相手の出現の値で穴埋めし出どころを持つ`() {
        val side = assertNotNull(SemanticValues.evaluate(derived, env("FLD-TITLE", 0)))
        assertEquals("varchar(100)", side.text)
        assertEquals("varchar({maxLength})", side.raw)
        // 座標はひな型の場所（参照先の写像行）。穴の入力値は参照先の定義（types.yaml）
        assertEquals(DocumentId("ddl-mapping.yaml"), side.sourceDocument)
        assertEquals(parseYPath("mappings[0].to"), side.sourcePath)
        val input = side.inputs.single()
        assertEquals("maxLength", input.placeholder)
        assertEquals(DocumentId("types.yaml"), input.document)
        assertEquals(parseYPath("types[0].maxLength"), input.path)
        // 読み出しだけでも辿れる
        val name = SemanticValues.evaluate(ValueExpr.parseValue(mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"), "path" to "name"), "x"), env("FLD-TITLE", 0))!!
        assertEquals("タイトル", name.text)
    }

    @Test
    fun `参照が無い複数ある相手の出現が無いときは得られず理由が残る`() {
        val none = SemanticValues.evaluateDetailed(derived, env("FLD-FREE", 1))
        assertNull(none.side)
        assertEquals("vtype に参照が書かれていません", none.reason)
        val many = SemanticValues.evaluateDetailed(
            ValueExpr.parseValue(mapOf("via" to "tags", "in" to mapOf("schemaId" to "vt"), "path" to "name"), "x"),
            env("FLD-TITLE", 0),
        )
        assertNull(many.side)
        assertEquals("tags の参照が 1 つに決まりません（2 本）", many.reason)
        val noTarget = SemanticValues.evaluateDetailed(derived, env("FLD-NOTE", 2))
        assertNull(noTarget.side)
        assertEquals("参照先「VT-NOTE」の出現がありません（in の指定に合う文書）", noTarget.reason)
        // 「書かれていない」だけで得られないのは、参照が無いときだけ（参照が複数・相手の出現が無いのは誤り）
        assertEquals(listOf(true, false, false), listOf(none.unwritten, many.unwritten, noTarget.unwritten))
    }

    @Test
    fun `参照先の項目に値が無いときは 書かれていないだけとして区別できる`() {
        fun read(path: String, id: String, index: Int) =
            SemanticValues.evaluateDetailed(ValueExpr.parseValue(mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"), "path" to path), "x"), env(id, index))
        // 参照先（値型の定義）に無い項目: 値は得られず、読めなかった項目の名前が残る。誤りではない
        val absent = read("nothing", "FLD-TITLE", 0)
        assertNull(absent.side)
        assertEquals(listOf("nothing"), absent.missing)
        assertNull(absent.reason)
        assertTrue(absent.unwritten)
        // 値が得られたときと、ひな型のプレースホルダが埋まらないときは、書かれていないだけではない
        assertEquals(false, read("name", "FLD-TITLE", 0).unwritten)
        val unfilled = SemanticValues.evaluateDetailed(ValueExpr.parseValue(mapOf("format" to "{nothing}/{name}", "scopes" to listOf(mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt")))), "x"), env("FLD-TITLE", 0))
        assertNull(unfilled.side)
        assertEquals(false, unfilled.unwritten)
        // 書かれていない読み出しの後で誤りが起きたら、誤りの理由を残す
        val mixed = SemanticValues.evaluateDetailed(
            ValueExpr.parseValue(mapOf("first" to listOf(mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"), "path" to "nothing"), mapOf("via" to "tags", "path" to "name"))), "x"),
            env("FLD-TITLE", 0),
        )
        assertNull(mixed.side)
        assertEquals(false, mixed.unwritten)
        assertEquals("tags の参照が 1 つに決まりません（2 本）", mixed.reason)
        // どの読み出しも書かれていないだけなら、first の全体も書かれていないだけ
        val allAbsent = SemanticValues.evaluateDetailed(
            ValueExpr.parseValue(mapOf("first" to listOf(mapOf("via" to "vtype", "path" to "name"), mapOf("via" to "tags", "path" to "name"))), "x"), env("FLD-FREE", 1),
        )
        assertNull(allAbsent.side)
        assertTrue(allAbsent.unwritten)
    }

    @Test
    fun `書かれていない読み出しを包む式は 書かれていないだけになる`() {
        // FLD-FREE は vtype（参照）も nothing（値）も書いていない
        fun result(raw: Any?) = SemanticValues.evaluateDetailed(ValueExpr.parseValue(raw, "x"), env("FLD-FREE", 1))
        val noRef = mapOf("via" to "vtype", "path" to "name")
        val noValue = mapOf("path" to "nothing")
        val wrapped = listOf(
            noRef, noValue,
            mapOf("first" to listOf(noRef, noValue)),
            mapOf("map" to noValue, "using" to mapOf("a" to "b")),
            mapOf("upper" to noRef), mapOf("year" to noValue), mapOf("length" to noValue),
            mapOf("extract" to listOf(noValue, "[0-9]+")),
            mapOf("add" to listOf(noValue, 1)), mapOf("multiply" to listOf(2, noRef)),
            mapOf("sum" to noValue), mapOf("count" to noValue), mapOf("max" to noRef),
            mapOf("each" to noValue, "value" to mapOf("path" to "note")),
            mapOf("format" to noValue),
            mapOf("first" to listOf(mapOf("upper" to noRef), mapOf("add" to listOf(noValue, 1)))),
        )
        for (raw in wrapped) {
            val r = result(raw)
            assertNull(r.side, raw.toString())
            assertTrue(r.unwritten, "書かれていないだけのはず: $raw（理由: ${r.reason}）")
        }
    }

    @Test
    fun `誤りが 1 つでもあれば first の別の選択肢が書かれていないだけでも 書かれていないだけにならない`() {
        fun result(raw: Any?, id: String = "FLD-TITLE", index: Int = 0) = SemanticValues.evaluateDetailed(ValueExpr.parseValue(raw, "x"), env(id, index))
        // FLD-TITLE: nothing は書かれていない（誤りではない）。vtype の参照先の name は「タイトル」（数でも日付でもない）
        val noValue = mapOf("path" to "nothing")
        val name = mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"), "path" to "name")
        val errors = mapOf(
            // 理由の文面を持たない誤り（今までは、first の中で書かれていない読み出しと並ぶと、空欄に隠れた）
            "日付として読めない" to mapOf("year" to name),
            "数として読めない" to mapOf("number" to name),
            "計算できない" to mapOf("add" to listOf(name, 1)),
            "0 で割る" to mapOf("divide" to listOf(mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"), "path" to "maxLength"), 0)),
            "束縛が無い" to mapOf("path" to "name", "of" to "nobody"),
            "in の指定に合う出現が無い" to mapOf("path" to "name", "in" to mapOf("schemaId" to "grp")),
            "束縛が無い参照の本数" to mapOf("refCount" to mapOf("of" to "nobody", "dir" to "out")),
            // 理由の文面を持つ誤り
            "参照が複数" to mapOf("via" to "tags", "path" to "name"),
            "参照切れ" to mapOf("via" to "vtype", "in" to mapOf("schemaId" to "grp"), "path" to "label"),
            "合う部分が無い" to mapOf("extract" to listOf(name, "[0-9]+")),
            "プレースホルダが埋まらない" to "{nothing}/{id}",
            "配列の要素に値が無い" to mapOf("path" to "links[*].nothing"),
            "要素ごとの値が得られない" to mapOf("each" to mapOf("path" to "links"), "value" to mapOf("path" to "nothing")),
            "配列でない引数の集計" to mapOf("sum" to mapOf("path" to "id")),
        )
        for ((label, error) in errors) {
            val alone = result(error)
            assertNull(alone.side, "$label: ${alone.side?.text}")
            assertEquals(false, alone.unwritten, label)
            // first の中で、書かれていない読み出しの前でも後ろでも、誤りは隠れない
            for (options in listOf(listOf(noValue, error), listOf(error, noValue), listOf(mapOf("upper" to noValue), error))) {
                val r = result(mapOf("first" to options))
                assertNull(r.side, "$label: ${r.side?.text}")
                assertEquals(false, r.unwritten, "$label が空欄に隠れます: $options")
            }
            // 誤りの式を包んでも同じ
            assertEquals(false, result(mapOf("first" to listOf(noValue, mapOf("upper" to error)))).unwritten, "$label（upper で包む）")
        }
        // 理由の文面: 書かれていない参照のあとに誤りが起きたら誤りの理由。文面を持たない誤りでは、先に入った理由のまま
        val noRef = mapOf("via" to "vtype", "path" to "name")
        val dangling = mapOf("via" to "vtype", "in" to mapOf("schemaId" to "grp"), "path" to "label")
        assertEquals("vtype に参照が書かれていません", result(mapOf("first" to listOf(noRef, mapOf("path" to "nothing"))), "FLD-FREE", 1).reason)
        assertEquals("vtype に参照が書かれていません", result(mapOf("first" to listOf(noRef, mapOf("year" to mapOf("path" to "id")))), "FLD-FREE", 1).reason)
        val noGroup = mapOf("via" to listOf("vtype", "group"), "path" to "label")
        assertEquals("group に参照が書かれていません", result(noGroup, "FLD-NOTE", 2).reason)
        assertEquals("参照先「VT-NOTE」の出現がありません（in の指定に合う文書）", result(mapOf("first" to listOf(noGroup, dangling)), "FLD-NOTE", 2).reason)
        // 値が得られれば、途中の選択肢が何であっても、書かれていないだけではない
        val fallback = result(mapOf("first" to listOf(noValue, mapOf("year" to name), "既定")))
        assertEquals("既定", fallback.side?.text)
        assertEquals(false, fallback.unwritten)
    }

    @Test
    fun `入れ物を書いてもいまの要素が末尾に続く`() {
        // 穴 {vtype} は写像行にも値型の定義にも無く、行の要素（いまの要素）で埋まる
        val expr = ValueExpr.parseValue(
            mapOf(
                "format" to "{name}/{vtype}",
                "scopes" to listOf(mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"))),
            ),
            "x",
        )
        assertEquals("タイトル/VT-TITLE", SemanticValues.evaluate(expr, env("FLD-TITLE", 0))!!.text)
    }

    @Test
    fun `via を並べると段を重ねて辿り in は最後の段に効く`() {
        // 属性 → 値型（vtype）→ 分類（group）と 2 段辿って分類の名前を読む
        val chained = ValueExpr.parseValue(mapOf("via" to listOf("vtype", "group"), "in" to mapOf("schemaId" to "grp"), "path" to "label"), "x")
        val detailed = SemanticValues.evaluateDetailed(chained, env("FLD-TITLE", 0))
        val side = assertNotNull(detailed.side, detailed.reason)
        assertEquals("文字", side.text)
        assertEquals(DocumentId("groups.yaml"), side.sourceDocument)
        // 2 段目の参照が無ければ、その段の理由が残る
        val none = SemanticValues.evaluateDetailed(chained, env("FLD-NOTE", 2))
        assertNull(none.side)
        assertEquals("group に参照が書かれていません", none.reason)
        // in の指定は最後の段の相手に効く（途中の相手は定義出現で選ぶ）
        val wrongIn = SemanticValues.evaluateDetailed(
            ValueExpr.parseValue(mapOf("via" to listOf("vtype", "group"), "in" to mapOf("schemaId" to "vt"), "path" to "label"), "x"),
            env("FLD-TITLE", 0),
        )
        assertNull(wrongIn.side)
        assertEquals("参照先「GRP-TEXT」の出現がありません（in の指定に合う文書）", wrongIn.reason)
        // 配列に空の項目は書けない。1 段の文字はこれまでどおり 1 つの並び
        assertFails { ValueExpr.parseValue(mapOf("via" to listOf("vtype", ""), "path" to "label"), "x") }
        assertEquals(listOf(parseYPath("vtype")), (ValueExpr.parseValue(mapOf("via" to "vtype", "path" to "name"), "x") as ValueExpr.Get).via)
    }

    /**
     * 参照の並びを順に辿る（複合の外部キー・索引のカラムのように、並びの順に意味がある参照）: each の要素が参照そのものなら、
     * いまの要素は参照先（all の要素と同じ）。参照を持つ行（object）なら、行の場所の下に書かれた参照を via で辿れる。
     */
    @Test
    fun `each は参照の並びと 参照を持つ行の並びを 並びの順に辿る`() {
        fun texts(expr: Map<String, Any?>): List<String?> {
            val detailed = SemanticValues.evaluateDetailed(ValueExpr.parseValue(expr, "x"), env("FLD-TITLE", 0))
            return assertNotNull(detailed.side, detailed.reason).elements.orEmpty().map { it.value }
        }
        val nameOrLabel = mapOf("first" to listOf(mapOf("path" to "name"), mapOf("path" to "label")))
        assertEquals(listOf("メモ", "文字"), texts(mapOf("each" to mapOf("path" to "marks"), "value" to nameOrLabel)))
        assertEquals(listOf("文字", "メモ"), texts(mapOf("each" to mapOf("path" to "links"), "value" to mapOf("via" to "to", "path" to "label").let { mapOf("first" to listOf(it, mapOf("via" to "to", "path" to "name"))) })))
        assertEquals(listOf("a", "b"), texts(mapOf("each" to mapOf("path" to "links"), "value" to mapOf("path" to "note"))), "行の値は行の場所から読む")
        // via で辿った先の要素が書いた参照の並び（値型の seeAlso）も、並びの順に参照先を辿る（参照を書いたのは、いまの要素ではない）
        assertEquals(
            listOf("メモ", "文字"),
            texts(mapOf("each" to mapOf("via" to "vtype", "in" to mapOf("schemaId" to "vt"), "path" to "seeAlso"), "value" to nameOrLabel)),
        )
    }

    @Test
    fun `検査の中では via を書けない`() {
        assertFailsWith<IllegalArgumentException> { ValueExpr.parse(mapOf("of" to "a", "via" to "vtype", "path" to "to"), "x") }
        assertFailsWith<IllegalArgumentException> {
            ValueExpr.parse(mapOf("format" to "{x}", "scopes" to listOf(mapOf("of" to "a", "via" to "vtype"))), "x")
        }
        // 文書の木が読めなくても評価器は落ちない
        assertNull(SemanticValues.evaluate(derived, env("FLD-TITLE", 0).let { e -> SemanticValues.Environment(tree = { null }, current = e.current, currentOccurrence = e.currentOccurrence, graph = e.graph) }))
    }
}
