package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.DerivationSelector
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.semantic.schema.PathPattern
import dev.toros.yde.semantic.schema.EntityRole
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.scalarText
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 複合文書ビュー（段階 1）の区画の解決。`fields.in`（同じ ID の別の出現）は変換の写し（`$copy` に `$of: self`）で評価され、
 * 出どころが原本の座標になること。`grid`（表の埋め込み）は開いた文書の値を受け取る値にして行を受け取ること。
 */
class CompositeDocViewTest {

    private val business = DocumentId("model/business.yaml")
    private val physical = DocumentId("model/physical/ENT-1.yaml")
    private val list = DocumentId("model/list.yaml")

    // ENT-1 は業務モデル（定義・概念の側面）と物理テーブル（詳細化・物理の側面）の 2 つの出現を持つ
    private val concept = ScannedId("ENT-1", business, listOf("entities", 0), "TODO", "biz", "model/business.yaml", role = EntityRole.DEFINING)
    private val table = ScannedId("ENT-1", physical, emptyList(), "todos", "phys", "model/physical/ENT-1.yaml", role = EntityRole.DETAIL)
    private val ids = mapOf("ENT-1" to listOf(concept, table))

    private val trees = mapOf(
        business.value to YamlIO.parse("entities:\n  - id: ENT-1\n    name: TODO\n    meaning: 個人が実施する作業\n"),
        physical.value to YamlIO.parse("id: ENT-1\nphysical_name: todos\n"),
        list.value to YamlIO.parse("items:\n  - id: X-1\n"),
    )

    private fun graphOf(): SemanticEntityGraph {
        val scans = ids.values.flatten().groupBy { it.document }.entries.sortedBy { it.key.value }
            .map { (d, occs) -> DocumentScan(d, d.value, occs, emptyList()) }
        return SemanticEntityGraph.build(scans, ids)
    }

    private val gridDef = VirtualGridDef(
        id = "columns", name = "カラム",
        columns = listOf(
            VirtualViewColumn(label = "テーブルID", path = listOf("id")),
            VirtualViewColumn(label = "物理名", path = listOf("physical_name")),
        ),
        source = DocumentId("_views/columns.yaml"), params = listOf("table"),
    )

    private fun view(vararg sections: VirtualDocSection) = VirtualDocViewDef(
        id = "doc", name = "物理テーブル定義書", schemaId = "phys", sections = sections.toList(), source = DocumentId("_views/doc.yaml"),
    )

    /** received: 表を解いたときの（表の ID・見せる列の見出し・受け取る値）。 */
    private fun resolve(view: VirtualDocViewDef, document: DocumentId, received: MutableList<Triple<String, List<String>, Map<String, Any?>>> = mutableListOf()) =
        VirtualViews.resolveDocument(
            view, document, ids, emptyList(), graphOf(), localIds = null, rel = { it.value }, tree = { trees[it.value] },
            gridDef = { id -> gridDef.takeIf { it.id == id } },
            gridRows = { def, params ->
                received += Triple(def.id, def.columns.map { it.label }, params)
                listOf(
                    VirtualRow(
                        id = "COL-1", title = "todo_id", occurrences = listOf(table),
                        cells = def.columns.map { column ->
                            VirtualCell(column, physical, listOf("columns", 0) + column.path, YNode.Scalar(if (column.label == "物理名") "todo_id" else "ENT-1"))
                        },
                        detailDocument = null, detailPath = null,
                    ),
                )
            },
        )

    @Test
    fun `同じ ID の別の出現の区画は 出現の座標と 写しの項と 出どころを持つ`() {
        val section = VirtualDocSection(label = "概念", fieldsPath = emptyList(), fieldsInclude = listOf("meaning"), fieldsIn = DerivationSelector(schemaId = "biz"))
        val resolved = resolve(view(section), physical).single()
        val occ = assertNotNull(resolved.occurrence, resolved.reason)
        assertEquals(business, occ.document)
        assertEquals(listOf<Any>("entities", 0), occ.path)
        // 変換の写し: 項は出現の要素の写しで、出どころは出現の座標（出力の場所は区画のルート）
        val term = assertNotNull(resolved.term) as YNode.Map
        assertEquals("個人が実施する作業", scalarText(term.entries["meaning"]))
        val origin = resolved.origins.single()
        assertEquals(business, origin.document)
        assertEquals(listOf<Any>("entities", 0), origin.path)
        assertTrue(origin.output.isEmpty())
        assertNull(resolved.rows, "被参照の行は無い")
        val text = VirtualViews.renderDocText(view(section), physical.value, listOf(resolved), relOf = { it.value })
        assertTrue("（フォーム: 同じ ID の別の出現）  [model/business.yaml :: entities[0]]（選別: meaning）" in text, text)
    }

    @Test
    fun `出現が無い・ルートに ID が無いときは理由つきで解決しない`() {
        val section = VirtualDocSection(label = "論理", fieldsPath = emptyList(), fieldsIn = DerivationSelector(schemaId = "logical"))
        val missing = resolve(view(section), physical).single()
        assertNull(missing.occurrence)
        assertEquals("同じ ID「ENT-1」の出現がスキーマ「logical」の文書にありません", missing.reason)
        // 一覧文書（ルートに ID が無い）には、側面の区画は出せない
        val noRoot = resolve(view(section), list).single()
        assertNull(noRoot.occurrence)
        assertTrue(noRoot.reason!!.startsWith("この文書のルートに ID がありません"), noRoot.reason)
        val text = VirtualViews.renderDocText(view(section), list.value, listOf(noRoot), relOf = { it.value })
        assertTrue("（この文書のルートに ID がありません" in text, text)
    }

    @Test
    fun `表の区画は 開いた文書の値を受け取る値にして行を受け取り 値が無ければ理由を残す`() {
        val grid = VirtualDocSection(label = "カラム定義", grid = VirtualDocGrid("columns", mapOf("table" to listOf("id"))))
        val received = mutableListOf<Triple<String, List<String>, Map<String, Any?>>>()
        val resolved = resolve(view(grid), physical, received).single()
        assertEquals(listOf(Triple("columns", listOf("テーブルID", "物理名"), mapOf<String, Any?>("table" to "ENT-1"))), received,
            "表の ID・全部の列・文書から読んだ受け取る値")
        assertEquals(mapOf<String, Any?>("table" to "ENT-1"), resolved.gridParams)
        assertEquals(listOf("COL-1"), resolved.gridRows!!.map { it.id })
        assertEquals(gridDef, resolved.gridView)
        // 行はビューの行のひな型（$view）で項になる（レポートと同じ形）
        val rows = assertNotNull(resolved.term) as YNode.Seq
        assertEquals("COL-1", scalarText((rows.items.single() as YNode.Map).entries["id"]))
        assertTrue(resolved.origins.isEmpty(), "行は派生なので出どころは無い")
        val text = VirtualViews.renderDocText(view(grid), physical.value, listOf(resolved), relOf = { it.value })
        assertTrue("（表: columns。受け取る値: table=ENT-1）" in text, text)
        assertTrue("todo_id" in text, text)

        // 受け取る値の元の項目が無い文書では、行を求めずに理由を残す
        val noValue = resolve(view(grid), list).single()
        assertNull(noValue.gridRows)
        assertEquals("受け取る値「table」の元の項目「id」に値がありません", noValue.reason)
        // 表が無い（供給元が null）
        val unknown = resolve(view(VirtualDocSection(grid = VirtualDocGrid("nosuch"))), physical).single()
        assertNull(unknown.gridRows)
        assertEquals("表「nosuch」が無いか、行の供給元が渡されていません", unknown.reason)
    }

    @Test
    fun `表の区画で見せる列を選ぶと 列を選んだ定義で解き 見出しの順に並ぶ`() {
        val grid = VirtualDocSection(label = "カラム定義", grid = VirtualDocGrid("columns", mapOf("table" to listOf("id")), columns = listOf("物理名")))
        val received = mutableListOf<Triple<String, List<String>, Map<String, Any?>>>()
        val resolved = resolve(view(grid), physical, received).single()
        assertEquals(listOf("物理名"), received.single().second, "全行が同じ値の テーブルID は外す")
        assertEquals(listOf("物理名"), resolved.gridView!!.columns.map { it.label })
        assertEquals(listOf("todo_id"), resolved.gridRows!!.single().cells.map { scalarText(it.value) })
        // 選別の関数そのもの: 見出しの順・無い見出しは落とす・空なら定義のまま
        assertEquals(listOf("物理名", "テーブルID"), VirtualViews.selectColumns(gridDef, listOf("物理名", "なし", "テーブルID")).columns.map { it.label })
        assertEquals(gridDef, VirtualViews.selectColumns(gridDef, emptyList()))
    }

    @Test
    fun `要素に当てるビューは その要素を根にして区画のパスと受け取る値を読む`() {
        val sheet = VirtualDocViewDef(
            id = "sheet", name = "エンティティの個票", schemaId = "biz", idPattern = "ENT-*",
            sections = listOf(
                VirtualDocSection(label = "概要", fieldsPath = emptyList(), fieldsInclude = listOf("name", "meaning")),
                VirtualDocSection(label = "カラム", grid = VirtualDocGrid("columns", mapOf("table" to listOf<Any>("id")))),
                VirtualDocSection(label = "物理", fieldsPath = emptyList(), fieldsIn = DerivationSelector(schemaId = "phys")),
            ),
            source = DocumentId("_views/sheet.yaml"),
        )
        // 当て先は要素（ID の形と、書かれた文書）。文書そのものには当たらない
        assertTrue(sheet.appliesToElement("ENT-1", business.value, "biz"))
        assertTrue(!sheet.appliesToElement("X-1", business.value, "biz"), "ID の形が合わない")
        assertTrue(!sheet.appliesToElement("ENT-1", physical.value, "phys"), "schemaId は要素が書かれた文書の絞り込み")
        assertTrue(!sheet.appliesTo(business.value, "biz"), "文書のビューのタブには出さない")

        val received = mutableListOf<Triple<String, List<String>, Map<String, Any?>>>()
        val resolved = VirtualViews.resolveDocument(
            sheet, business, ids, emptyList(), graphOf(), localIds = null, rel = { it.value }, tree = { trees[it.value] },
            gridDef = { id -> gridDef.takeIf { it.id == id } },
            gridRows = { def, params -> received += Triple(def.id, def.columns.map { it.label }, params); emptyList() },
            at = listOf("entities", 0),
        )
        // 受け取る値は、文書のルートではなく要素の id から読む
        assertEquals(mapOf<String, Any?>("table" to "ENT-1"), received.single().third)
        assertNull(resolved[1].reason)
        // 同じ ID の別の出現も、要素の ID から引く
        assertEquals(physical, assertNotNull(resolved[2].occurrence, resolved[2].reason).document)
        // 根を渡さなければ、文書のルート（id が無い）から読もうとして理由つきで解決しない
        val atRoot = resolve(sheet, business)
        assertTrue("id" in assertNotNull(atRoot[1].reason), atRoot[1].reason)
    }

    @Test
    fun `区画の繰り返しは 合う要素ごとに その要素を根にして区画を重ね 見出しを要素の値で埋める`() {
        val doc = DocumentId("model/catalog.yaml")
        val tree = YamlIO.parse(
            """
            entities:
              - id: ENT-9
                name: 注文
                parts:
                  - { id: PRT-1, label: 明細, kind: list }
                  - { id: PRT-2, label: 備考, kind: text }
                  - { id: PRT-3, label: 履歴, kind: list }
            """.trimIndent()
        )
        val scanned = listOf(
            ScannedId("ENT-9", doc, listOf("entities", 0), "注文", "cat", doc.value, role = EntityRole.DEFINING),
            ScannedId("PRT-1", doc, listOf("entities", 0, "parts", 0), "明細", "cat", doc.value, role = EntityRole.DEFINING),
            ScannedId("PRT-2", doc, listOf("entities", 0, "parts", 1), "備考", "cat", doc.value, role = EntityRole.DEFINING),
            ScannedId("PRT-3", doc, listOf("entities", 0, "parts", 2), "履歴", "cat", doc.value, role = EntityRole.DEFINING),
        )
        val each = VirtualDocEach(
            pathText = "parts[*]", path = PathPattern.parse("parts[*]"),
            where = TransformDef.parseConditions(listOf(mapOf("path" to "kind", "equals" to "list")), "each.where"),
            sections = listOf(VirtualDocSection(label = "カラム", grid = VirtualDocGrid("columns", mapOf("table" to listOf<Any>("id"))))),
        )
        val sheet = VirtualDocViewDef(
            id = "sheet", name = "個票", idPattern = "ENT-*",
            sections = listOf(VirtualDocSection(label = "部品: {label}", each = each)),
            source = DocumentId("_views/sheet.yaml"),
        )
        val received = mutableListOf<Map<String, Any?>>()
        val resolved = VirtualViews.resolveDocument(
            sheet, doc, scanned.groupBy { it.id }, emptyList(),
            SemanticEntityGraph.build(listOf(DocumentScan(doc, doc.value, scanned, emptyList())), scanned.groupBy { it.id }),
            localIds = null, rel = { it.value }, tree = { tree.takeIf { _ -> it == doc } },
            gridDef = { id -> gridDef.takeIf { it.id == id } },
            gridRows = { _, params -> received += params; emptyList() },
            at = listOf("entities", 0),
        )
        // where に合う要素（kind: list）だけが、木の順にまとまりになる。見出しは要素の値で埋まり、まとまりは要素の ID と場所を持つ
        val groups = assertNotNull(resolved.single().groups)
        assertEquals(listOf("部品: 明細", "部品: 履歴"), groups.map { it.label })
        assertEquals(listOf("PRT-1", "PRT-3"), groups.map { it.id })
        assertEquals(listOf<Any>("entities", 0, "parts", 2), groups[1].path)
        // 中の区画の受け取る値は、個票の根（ENT-9）ではなく、その要素から読む
        assertEquals(listOf<Map<String, Any?>>(mapOf("table" to "PRT-1"), mapOf("table" to "PRT-3")), received)
        assertEquals(listOf("カラム"), groups[0].sections.map { it.section.label })
        assertNull(groups[0].sections.single().reason)
    }

    @Test
    fun `区画を出す条件 when に合わない区画は出さず 評価できない条件は区画に理由を出す`() {
        val doc = DocumentId("model/screens.yaml")
        val tree = YamlIO.parse(
            """
            screens:
              - { id: SCR-1, label: 一覧, kind: list, tags: [a, b] }
              - { id: SCR-2, label: 登録, kind: operation }
            """.trimIndent()
        )
        val scanned = listOf(
            ScannedId("SCR-1", doc, listOf("screens", 0), "一覧", "scr", doc.value, role = EntityRole.DEFINING),
            ScannedId("SCR-2", doc, listOf("screens", 1), "登録", "scr", doc.value, role = EntityRole.DEFINING),
        )
        fun conditions(vararg c: Map<String, Any?>) = TransformDef.parseConditions(c.toList(), "when")
        val sheet = VirtualDocViewDef(
            id = "sheet", name = "画面定義書", idPattern = "SCR-*",
            sections = listOf(
                VirtualDocSection(label = "概要", fieldsPath = emptyList()),
                VirtualDocSection(label = "セクション", fieldsPath = emptyList(), shownWhen = conditions(mapOf("path" to "kind", "equals" to "list"))),
                VirtualDocSection(label = "入力画面", fieldsPath = emptyList(), shownWhen = conditions(mapOf("path" to "kind", "equals" to "operation"))),
                // 比べる値（{$copy: tags}）に配列が届く: 評価できない
                VirtualDocSection(label = "壊れた条件", fieldsPath = emptyList(), shownWhen = conditions(mapOf("path" to "label", "equals" to mapOf("\$copy" to "tags")))),
            ),
            source = DocumentId("_views/sheet.yaml"),
        )
        fun resolve(index: Int) = VirtualViews.resolveDocument(
            sheet, doc, scanned.groupBy { it.id }, emptyList(),
            SemanticEntityGraph.build(listOf(DocumentScan(doc, doc.value, scanned, emptyList())), scanned.groupBy { it.id }),
            localIds = null, rel = { it.value }, tree = { tree.takeIf { _ -> it == doc } },
            at = listOf("screens", index),
        )
        // 条件の無い区画はいつでも出し、条件のある区画は根の要素（idPattern の要素）の値で決まる
        val list = resolve(0)
        assertEquals(listOf("概要", "セクション", "壊れた条件"), list.map { it.section.label })
        assertTrue("when を評価できません" in assertNotNull(list.last().reason), list.last().reason)
        val operation = resolve(1)
        assertEquals(listOf("概要", "入力画面"), operation.map { it.section.label })
        assertTrue(operation.all { it.reason == null })
    }
}
