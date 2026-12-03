package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.EntityRole
import dev.toros.yde.semantic.schema.PathPattern
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 条件の比べる値（場所の値 `{$copy: パス}`）に、文書の値しだいで配列・マップが届いたときの、入口ごとの扱い（UX-399 の後退の確認）。
 * 比べる値が配列・マップかどうかは、定義ではなく文書の値で決まる。定義のエラーを報告できない入口が、例外で落ちないこと。
 * - レンズの絞り込み（`LensFilters`）: エラーを出す場所が無いので、その比べる値は決められない（条件もその not も成り立たない）
 * - 文書ビューの `each.where`（`VirtualViews.resolveDocument`）: 評価できない要素は出さず、セクションの理由（reason）に出す
 * - 段の規則とオーバーライド（`TermChanges`）: 適用できなかった変更のエラー（errors）に出る（生成の定義のエラーになる）
 * 操作（ActionPlanner）・生成（Generators）・図の記法は workspace-core の ConditionOperandKernelEntriesTest、CLI は cli の ConditionOperandCliTest。
 */
class ConditionOperandEntriesTest {
    private val d = "$"

    private fun conditions(where: String) = TransformDef.parseConditions(YamlIO.parseToRaw(where), "where")

    @Test
    fun `条件だけを評価する入口は 比べられない値の扱いを選ぶ`() {
        val here = SemanticTransform.TemplatePlace(
            YamlIO.parse("name: a\ntags: [a, x]\nallowed: [a, b]\ntable: { a: 1 }\nnested: [a, [b]]\nmixed: [z, { a: 1 }]")!!, null, emptyList(),
        )
        fun holds(where: String, operands: ConditionOperands) = SemanticTransform.holds(conditions(where), emptyMap(), here, operands = operands)
        val equals = "{ path: name, equals: { ${d}copy: allowed } }"
        // STRICT: 定義のエラー（今までどおりの文面。呼び出し側が受けて、その入口のエラーにする）
        val error = assertFailsWith<IllegalStateException> { holds(equals, ConditionOperands.STRICT) }
        assertTrue("条件 {path: name, equals: …} の比べる値 {${d}copy: allowed} が配列です" in error.message!!, error.message)
        assertFailsWith<IllegalStateException> { holds("{ path: name, oneOf: { ${d}copy: table } }", ConditionOperands.STRICT) }
        assertFailsWith<IllegalStateException> { holds("{ path: name, oneOf: { ${d}copy: nested } }", ConditionOperands.STRICT) }
        // LENIENT: その比べる値は決められない（条件も、その not も成り立たない）
        for (where in listOf(
            equals, "{ not: $equals }", "{ path: name, notEquals: { ${d}copy: table } }", "{ path: name, startsWith: { ${d}copy: allowed } }",
            "{ path: tags, includes: { ${d}copy: allowed } }", "{ path: name, oneOf: { ${d}copy: table } }", "{ not: { path: name, oneOf: { ${d}copy: table } } }",
        )) assertFalse(holds(where, ConditionOperands.LENIENT), where)
        // or の別の選択肢と、並べた別の条件は、今までどおりに評価する
        assertTrue(holds("{ or: [$equals, { path: name, equals: a }] }", ConditionOperands.LENIENT))
        assertFalse(holds("[{ path: name, equals: a }, $equals]", ConditionOperands.LENIENT))
        // 値の配列の中の比べられない要素は、その要素だけが決められない（等しい要素があれば成り立ち、無ければ決められない）
        assertTrue(holds("{ path: name, oneOf: { ${d}copy: nested } }", ConditionOperands.LENIENT))
        assertFalse(holds("{ path: name, oneOf: { ${d}copy: mixed } }", ConditionOperands.LENIENT))
        assertFalse(holds("{ not: { path: name, oneOf: { ${d}copy: mixed } } }", ConditionOperands.LENIENT))
        // 比べられる値は、どちらの扱いでも同じ結果
        for (operands in ConditionOperands.entries) {
            assertTrue(holds("{ path: name, equals: { ${d}copy: name } }", operands))
            assertTrue(holds("{ path: name, oneOf: { ${d}copy: allowed } }", operands))
            assertTrue(holds("{ path: tags, includesAny: { ${d}copy: allowed } }", operands))
            assertFalse(holds("{ path: name, equals: { ${d}copy: missing } }", operands))
            assertTrue(holds("[{ not: { path: allowed, is: string } }]", operands))
        }
    }

    @Test
    fun `レンズの絞り込みは 比べる値に配列やマップが届いても 例外にせず 成り立たないとして扱う`() {
        fun box(id: String, data: String) = LensFilters.Candidate(id, "item") {
            SemanticTransform.TemplatePlace(YamlIO.fromAny(mapOf("id" to id, "entityType" to "item", "data" to YamlIO.parseToRaw(data))), null, emptyList())
        }
        // B は allowed に配列、C はマップを書いた文書（定義は同じ）
        val boxes = listOf(
            box("A", "{ status: active, allowed: active }"),
            box("B", "{ status: active, allowed: [active, away] }"),
            box("C", "{ status: active, allowed: { active: true } }"),
            box("D", "{ status: away, allowed: active }"),
        )
        fun hidden(mode: LensFilterMode, where: String) =
            LensFilters.hidden(listOf(LensFilter("f", "f", mode, conditions(where))), "entity", boxes)
        val equals = "{ path: data.status, equals: { ${d}copy: data.allowed } }"
        // hide: 成り立つ箱（A）だけを隠す。配列・マップが届いた箱（B・C）は決められないので隠さない
        assertEquals(setOf("A"), hidden(LensFilterMode.HIDE, equals))
        // show: 成り立つ箱（A）だけを表示する。決められない箱（B・C）は、値が無い箱と同じく隠す
        assertEquals(setOf("B", "C", "D"), hidden(LensFilterMode.SHOW, equals))
        // not でも成り立たない（決められない）
        assertEquals(setOf("D"), hidden(LensFilterMode.HIDE, "{ not: $equals }"))
        // ほかの値 1 つと比べる条件も同じ
        assertEquals(setOf("A"), hidden(LensFilterMode.HIDE, "{ path: data.status, startsWith: { ${d}copy: data.allowed } }"))
        // 値の配列を受け取る条件（oneOf）は、配列の要素を並べて比べる（B も合う）。マップ（C）は決められない
        assertEquals(setOf("A", "B"), hidden(LensFilterMode.HIDE, "{ path: data.status, oneOf: { ${d}copy: data.allowed } }"))
        // 値の種類の条件（is）を前に並べた定義は、今までどおり
        assertEquals(setOf("A"), hidden(LensFilterMode.HIDE, "[{ path: data.allowed, is: string }, $equals]"))
        // つながりで残す相手の条件も同じ評価（相手 B の比べる値が配列でも落ちない。B は相手に数えない）
        val keep = LensFilter(
            "f", "f", LensFilterMode.HIDE, conditions("{ path: data.status, equals: away }"),
            keepIfLinked = LensFilterKeep(conditions = conditions(equals)),
        )
        val result = LensFilters.evaluate(listOf(keep), "entity", boxes, links = mapOf("D" to listOf(LensLink(null, "B"))))
        assertEquals(LensFilters.Result(hidden = setOf("D"), kept = emptySet()), result)
    }

    @Test
    fun `文書ビューの each の where は 評価できない要素を出さず セクションの理由に出す`() {
        val doc = DocumentId("model/catalog.yaml")
        // PRT-2 は kinds に配列を書いた（文書の値しだいで、比べる値が配列になる）
        val tree = YamlIO.parse(
            """
            entities:
              - id: ENT-9
                name: 注文
                parts:
                  - { id: PRT-1, label: 明細, kind: list, kinds: list }
                  - { id: PRT-2, label: 備考, kind: list, kinds: [list, text] }
                  - { id: PRT-3, label: 履歴, kind: text, kinds: list }
                  - { id: PRT-4, label: 添付, kind: list, kinds: { list: true } }
            """.trimIndent(),
        )
        val scanned = listOf(
            ScannedId("ENT-9", doc, listOf("entities", 0), "注文", "cat", doc.value, role = EntityRole.DEFINING),
        ) + (0..3).map { i -> ScannedId("PRT-${i + 1}", doc, listOf("entities", 0, "parts", i), null, "cat", doc.value, role = EntityRole.DEFINING) }
        fun resolve(where: String): VirtualDocSectionResolved {
            val each = VirtualDocEach(
                pathText = "parts[*]", path = PathPattern.parse("parts[*]"), where = conditions(where),
                sections = listOf(VirtualDocSection(label = "項目", fieldsPath = emptyList())),
            )
            val sheet = VirtualDocViewDef(
                id = "sheet", name = "個票", idPattern = "ENT-*",
                sections = listOf(VirtualDocSection(label = "部品: {label}", each = each)), source = DocumentId("_views/sheet.yaml"),
            )
            return VirtualViews.resolveDocument(
                sheet, doc, scanned.groupBy { it.id }, emptyList(),
                SemanticEntityGraph.build(listOf(DocumentScan(doc, doc.value, scanned, emptyList())), scanned.groupBy { it.id }),
                localIds = null, rel = { it.value }, tree = { tree.takeIf { _ -> it == doc } }, at = listOf("entities", 0),
            ).single()
        }
        val resolved = resolve("[{ path: kind, equals: { ${d}copy: kinds } }]")
        // 評価できた要素は、今までどおり（合う PRT-1 だけがグループになる）。評価できない要素（PRT-2・PRT-4）は出さない
        assertEquals(listOf("PRT-1"), assertNotNull(resolved.groups).map { it.id })
        // セクションの理由に、どの繰り返しのどの要素の、どの条件かが出る
        val reason = assertNotNull(resolved.reason)
        assertTrue("each（parts[*]）の where を評価できない要素があります（entities[0].parts[1] ほか 1 件）" in reason, reason)
        assertTrue("条件 {path: kind, equals: …} の比べる値 {${d}copy: kinds} が配列です" in reason, reason)
        // 評価できない要素が無ければ、理由は無い（値の種類の条件を前に並べた定義・比べる値が決まった値の定義）
        val guarded = resolve("[{ path: kinds, is: string }, { path: kind, equals: { ${d}copy: kinds } }]")
        assertEquals(listOf("PRT-1"), assertNotNull(guarded.groups).map { it.id })
        assertNull(guarded.reason)
        assertNull(resolve("[{ path: kind, equals: list }]").reason)
    }

    @Test
    fun `段の規則とオーバーライドの where は 比べる値に配列が届くと 適用できなかった変更のエラーになる`() {
        val term = YamlIO.fromAny(YamlIO.parseToRaw("entities:\n  - { id: a, kind: x, kinds: x }\n  - { id: b, kind: x, kinds: [x, y] }"))
        val doc = TermChanges.parse(
            YamlIO.parseToRaw(
                """
                id: r
                stage: basic
                kind: rule
                changes:
                  - each: entities
                    where: [{ path: kind, equals: { ${d}copy: kinds } }]
                    set: { marked: true }
                """.trimIndent(),
            ),
            "r.yaml",
        )
        val applied = TermChanges.apply(term, doc, mapOf("stage" to "basic", "by" to "r"))
        // 例外にならず、エラーに、文書の ID と条件が出る（生成は、これを定義のエラーとして報告する）
        assertTrue(applied.errors.any { it.startsWith("r: ") && "の比べる値 {${d}copy: kinds} が配列です" in it }, applied.errors.toString())
    }
}
