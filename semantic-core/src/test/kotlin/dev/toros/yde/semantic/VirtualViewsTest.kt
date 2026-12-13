package dev.toros.yde.semantic

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.getAt
import dev.toros.yde.semantic.schema.AnyIndex
import dev.toros.yde.yaml.model.scalarText
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 仮想ビュー（グリッド）カーネルの契約テスト（6E 第1弾・RC-01）。
 * 行×セルの解決がすべて原本座標（DocumentId × YPath）＝来歴つきで返ることを固定する。
 * ルート経由の全機能回帰（クエリ行・計算列含む）は ViewsTest がシェル越しに担保する。
 */
class VirtualViewsTest {

    private val aDoc = DocumentId("items/a.yaml")
    private val bDoc = DocumentId("items/b.yaml")

    private val aId = ScannedId("IT-001", aDoc, emptyList(), "A", "item", "items/a.yaml")
    private val bId = ScannedId("IT-002", bDoc, emptyList(), "B", "item", "items/b.yaml")
    private val bRef = ScannedRef(
        targetId = "IT-001", document = bDoc, path = listOf("link"), viaKey = "link",
        relation = "uses", sourceSchemaId = "item", attributes = mapOf("role" to "承認者"),
    )

    private val trees = mapOf(
        "items/a.yaml" to YamlIO.parse("id: IT-001\ntitle: A\nstatus: open"),
        "items/b.yaml" to YamlIO.parse("id: IT-002\ntitle: B\nlink: IT-001"),
    )

    private fun graphOf(ids: Map<String, List<ScannedId>>, refs: List<ScannedRef>): SemanticEntityGraph {
        val byDoc = ids.values.flatten().groupBy { it.document }
        val refsByDoc = refs.groupBy { it.document }
        val scans = (byDoc.keys + refsByDoc.keys).sortedBy { it.value }.map { d ->
            DocumentScan(d, byDoc[d]?.firstOrNull()?.documentId ?: d.value, byDoc[d].orEmpty(), refsByDoc[d].orEmpty())
        }
        return SemanticEntityGraph.build(scans, ids)
    }

    private fun resolve(view: VirtualGridDef, ids: Map<String, List<ScannedId>>, refs: List<ScannedRef>) =
        VirtualViews.resolve(view, ids, refs, graphOf(ids, refs), rel = { it.value }, tree = { trees[it.value] })

    @Test
    fun `行とセルが原本座標つきで解決されbacklinks列は最内IDと属性注記を持つ`() {
        val ids = mapOf("IT-001" to listOf(aId), "IT-002" to listOf(bId))
        val view = VirtualGridDef(
            id = "v", name = "一覧",
            rows = VirtualRowsDef(idPattern = "IT-*"),
            columns = listOf(
                VirtualViewColumn(label = "状態", path = listOf("status")),
                VirtualViewColumn(label = "被参照", path = emptyList(), backlinks = VirtualBacklinksDef(relation = "uses")),
            ),
            source = DocumentId("_views/v.yaml"),
        )
        val rows = resolve(view, ids, listOf(bRef))
        assertEquals(listOf("IT-001", "IT-002"), rows.map { it.id }, "既定はID順")

        val statusCell = rows[0].cells[0]
        assertEquals(aDoc, statusCell.document, "セルの来歴＝原本文書")
        assertEquals(listOf<Any>("status"), statusCell.path)
        assertEquals("open", scalarText(statusCell.value))

        val backlinkCell = rows[0].cells[1]
        val backlink = backlinkCell.backlinks!!.single()
        assertEquals("IT-002", backlink.sourceId, "参照元の最内ID")
        assertEquals(bDoc, backlink.document)
        assertEquals(listOf<Any>("link"), backlink.path, "参照値の座標＝ジャンプ先")
        assertEquals("role: 承認者", backlink.attributes)
        assertTrue(rows[1].cells[1].backlinks!!.isEmpty(), "IT-002 への被参照はない")

        // IT-002 に status キーはない＝値なしだが座標（編集先）は解決される
        val missing = rows[1].cells[0]
        assertEquals(bDoc, missing.document)
        assertNull(missing.value)
    }

    @Test
    fun `補正を重ねるビューは 当たり先が行の補正の値をセルに出し 元の値を来歴に持つ`() {
        val cDoc = DocumentId("corrections/c.yaml")
        val corrections = YamlIO.parse("corrections:\n  - id: COR-1\n    target: IT-001\n    set: { status: closed }\n")
        val corrId = ScannedId("COR-1", cDoc, listOf("corrections", 0), null, "corr", "corrections/c.yaml")
        val corrRef = ScannedRef(targetId = "IT-001", document = cDoc, path = listOf("corrections", 0, "target"), viaKey = "target", sourceSchemaId = "corr")
        val ids = mapOf("IT-001" to listOf(aId), "IT-002" to listOf(bId), "COR-1" to listOf(corrId))
        val view = VirtualGridDef(
            id = "v", name = "一覧",
            rows = VirtualRowsDef(idPattern = "IT-*"),
            columns = listOf(VirtualViewColumn(label = "状態", path = listOf("status")), VirtualViewColumn(label = "名前", path = listOf("title"))),
            source = DocumentId("_views/v.yaml"),
            corrections = VirtualCorrectionsDef(schemaIds = listOf("corr")),
        )
        val all = trees + ("corrections/c.yaml" to corrections)
        val rows = VirtualViews.resolve(view, ids, listOf(corrRef), graphOf(ids, listOf(corrRef)), rel = { it.value }, tree = { all[it.value] })
        val status = rows.single { it.id == "IT-001" }.cells[0]
        assertEquals("closed", scalarText(status.value), "補正の値を重ねる")
        assertEquals(cDoc, status.document, "座標は補正の値の場所")
        assertEquals(listOf<Any>("corrections", 0, "set", "status"), status.path)
        assertTrue(status.computed, "重ねたセルは読み取り専用")
        assertTrue("COR-1" in status.trace!!.raw && "open" in status.trace!!.raw, status.trace!!.raw)
        assertEquals(listOf<Any>("status"), status.trace!!.inputs.single { it.placeholder == "元の値" }.path, "元の値の場所")
        assertEquals("A", scalarText(rows.single { it.id == "IT-001" }.cells[1].value), "補正に無い項目は元の値")
        assertEquals(null, rows.single { it.id == "IT-002" }.cells[0].value, "当たり先でない行は元のまま")
        assertEquals("open", scalarText(getAt(trees.getValue("items/a.yaml"), listOf("status"))), "原本は変えない")
    }

    @Test
    fun `orderの文書の中の順のソートキーは出現の文書内順でschemaIdsは行を絞る`() {
        val z = ScannedId("ZZ-01", aDoc, emptyList(), null, "item", "items/a.yaml")
        val a2 = ScannedId("AA-02", bDoc, emptyList(), null, "item", "items/b.yaml")
        val other = ScannedId("XX-03", DocumentId("notes/x.yaml"), emptyList(), null, "note", "notes/x.yaml")
        val ids = mapOf("ZZ-01" to listOf(z), "AA-02" to listOf(a2), "XX-03" to listOf(other))
        fun view(orderBy: VirtualViewSource?) = VirtualGridDef(
            id = "v", name = "一覧",
            rows = VirtualRowsDef(idPattern = "*", schemaIds = listOf("item")),
            columns = listOf(VirtualViewColumn(label = "T", path = listOf("title"))),
            order = listOfNotNull(orderBy?.let { VirtualOrderKey(source = it) }),
            source = DocumentId("_views/v.yaml"),
        )
        assertEquals(
            listOf("AA-02", "ZZ-01"),
            resolve(view(null), ids, emptyList()).map { it.id },
            "schemaIds で XX-03 が除外され、既定はID順",
        )
        assertEquals(
            listOf("ZZ-01", "AA-02"),
            resolve(view(VirtualViewSource(fileGlob = "items/*")), ids, emptyList()).map { it.id },
            "文書の中の順のソートキーはファイル順（a.yaml → b.yaml）",
        )
    }

    @Test
    fun `orderの文書の中の順のソートキーは マップのキーを名前でなく書いた順で比べる`() {
        // 同じ文書のマップの中の要素（input → confirm の順に書いた）。キーの名前の順なら confirm が先になる
        val doc = DocumentId("screens/s.yaml")
        val tree = YamlIO.parse("id: SCR-1\ninput:\n  id: SCR-1.input\nconfirm:\n  id: SCR-1.confirm\n")
        val ids = listOf(
            ScannedId("SCR-1", doc, emptyList(), null, "screen", doc.value),
            ScannedId("SCR-1.input", doc, listOf("input"), null, "screen", doc.value),
            ScannedId("SCR-1.confirm", doc, listOf("confirm"), null, "screen", doc.value),
        ).associate { it.id to listOf(it) }
        val view = VirtualGridDef(
            id = "v", name = "画面",
            rows = VirtualRowsDef(idPattern = "SCR-*"),
            columns = listOf(VirtualViewColumn(label = "ID", path = listOf("id"))),
            order = listOf(VirtualOrderKey(source = VirtualViewSource(schemaId = "screen"))),
            source = DocumentId("_views/v.yaml"),
        )
        val rows = VirtualViews.resolve(view, ids, emptyList(), graphOf(ids, emptyList()), rel = { it.value }, tree = { tree.takeIf { _ -> it == doc } })
        assertEquals(listOf("SCR-1", "SCR-1.input", "SCR-1.confirm"), rows.map { it.id })
    }

    @Test
    fun `文書ビューは被参照表を原本座標つきで解決しアタッチはat一致要素だけを行にする`() {
        val spec = DocumentId("specs/s.yaml")
        val task = DocumentId("tasks/t.yaml")
        val specRoot = ScannedId("SP-1", spec, emptyList(), "仕様", "spec", "specs/s.yaml")
        val specItem = ScannedId("SP-1-A", spec, listOf("items", 0), "項目A", "spec", "specs/s.yaml")
        val taskId = ScannedId("T-1", task, emptyList(), "実装タスク", "task", "tasks/t.yaml")
        val ref = ScannedRef(
            targetId = "SP-1-A", document = task, path = listOf("ref"), viaKey = "ref",
            relation = "impl", sourceSchemaId = "task",
        )
        val ids = mapOf("SP-1" to listOf(specRoot), "SP-1-A" to listOf(specItem), "T-1" to listOf(taskId))
        val docTrees = mapOf("tasks/t.yaml" to YamlIO.parse("id: T-1\nstatus: doing\nref: SP-1-A"))
        val backlinksDef = VirtualDocBacklinksDef(
            filter = VirtualBacklinksDef(relation = "impl"),
            columns = listOf(VirtualDocBacklinkColumn("状態", listOf("status"))),
        )
        val view = VirtualDocViewDef(
            id = "dv", name = "文書ビュー",
            sections = listOf(
                VirtualDocSection(label = "本文", fieldsPath = emptyList()),
                VirtualDocSection(label = "被参照", backlinks = backlinksDef),
            ),
            attachments = listOf(
                VirtualDocAttachment(atText = "items[*]", at = listOf("items", AnyIndex), backlinks = backlinksDef),
            ),
            source = DocumentId("_views/dv.yaml"),
        )
        val graph = graphOf(ids, listOf(ref))
        val sections = VirtualViews.resolveDocument(
            view, spec, ids, listOf(ref), graph, localIds = null,
            rel = { it.value }, tree = { docTrees[it.value] },
        )
        assertNull(sections[0].rows, "fields セクションは描画側の担当")
        val rows = sections[1].rows!!
        assertEquals(listOf("SP-1", "SP-1-A"), rows.map { it.id }, "文書内パス順")
        val backlink = rows[1].backlinks.single()
        assertEquals("T-1", backlink.sourceId)
        assertEquals(task, backlink.document)
        assertEquals(listOf<Any>("ref"), backlink.refPath, "参照値の座標＝ジャンプ先")
        assertEquals("doing", scalarText(backlink.values.single()), "参照元要素からの列値")
        assertTrue(rows[0].backlinks.isEmpty(), "SP-1 への impl 被参照はない")

        // アタッチは at（items[*]）一致要素だけが行になる
        val attachments = VirtualViews.resolveAttachments(
            view, spec, ids, listOf(ref), graph, localIds = null,
            rel = { it.value }, tree = { docTrees[it.value] },
        )
        assertEquals(listOf("SP-1-A"), attachments.single().rows.map { it.id })

        // localIds（未保存編集の文書内ID）を渡すと行だけがそれへ追随する
        val local = VirtualViews.resolveDocument(
            view, spec, ids, listOf(ref), graph,
            localIds = listOf(specItem.copy(id = "SP-1-B", path = listOf("items", 1))),
            rel = { it.value }, tree = { docTrees[it.value] },
        )
        assertEquals(listOf("SP-1-B"), local[1].rows!!.map { it.id })
    }

    @Test
    fun `renderTextは座標つきの機械可読テキストでref値へタイトルを注記する`() {
        val ids = mapOf("IT-001" to listOf(aId), "IT-002" to listOf(bId))
        val view = VirtualGridDef(
            id = "v", name = "一覧",
            rows = VirtualRowsDef(idPattern = "IT-*"),
            columns = listOf(
                VirtualViewColumn(label = "リンク", path = listOf("link"), editable = true),
                VirtualViewColumn(label = "被参照", path = emptyList(), backlinks = VirtualBacklinksDef(relation = "uses")),
            ),
            newRow = VirtualNewRowDef(file = "items/list.yaml", path = listOf("items")),
            source = DocumentId("_views/v.yaml"),
        )
        val rows = resolve(view, ids, listOf(bRef))
        val text = VirtualViews.renderText(view, rows, ids = ids, rel = { it.value })
        assertTrue("新規行: items/list.yaml :: items へ要素を追加し、IDを設定すると行になる" in text, "新規行の作り方の案内:\n$text")
        assertTrue("リンク: IT-001（A）  [items/b.yaml :: link  編集可]" in text, "ref値のタイトル注記＋原本座標＋編集可:\n$text")
        assertTrue("リンク: （未設定）  [items/a.yaml :: link  編集可]" in text, "値なしでも座標（編集先）は出る:\n$text")
        assertTrue("被参照: IT-002 B（role: 承認者）  [items/b.yaml :: link]" in text, "被参照の最内ID・属性注記・参照値の座標:\n$text")
    }

    @Test
    fun `renderDocTextは被参照表を参照値の座標つきで列挙する`() {
        val spec = DocumentId("specs/s.yaml")
        val task = DocumentId("tasks/t.yaml")
        val specItem = ScannedId("SP-1-A", spec, listOf("items", 0), "項目A", "spec", "specs/s.yaml")
        val taskId = ScannedId("T-1", task, emptyList(), "実装タスク", "task", "tasks/t.yaml")
        val ref = ScannedRef(
            targetId = "SP-1-A", document = task, path = listOf("ref"), viaKey = "ref",
            relation = "impl", sourceSchemaId = "task",
        )
        val ids = mapOf("SP-1-A" to listOf(specItem), "T-1" to listOf(taskId))
        val docTrees = mapOf("tasks/t.yaml" to YamlIO.parse("id: T-1\nstatus: doing\nref: SP-1-A"))
        val backlinksDef = VirtualDocBacklinksDef(
            filter = VirtualBacklinksDef(relation = "impl"),
            columns = listOf(VirtualDocBacklinkColumn("状態", listOf("status"))),
        )
        val view = VirtualDocViewDef(
            id = "dv", name = "文書ビュー",
            sections = listOf(
                VirtualDocSection(label = "本文", fieldsPath = emptyList()),
                VirtualDocSection(label = "被参照", backlinks = backlinksDef),
            ),
            attachments = listOf(
                VirtualDocAttachment(atText = "items[*]", at = listOf("items", AnyIndex), backlinks = backlinksDef),
            ),
            source = DocumentId("_views/dv.yaml"),
        )
        val graph = graphOf(ids, listOf(ref))
        val sections = VirtualViews.resolveDocument(
            view, spec, ids, listOf(ref), graph, localIds = null,
            rel = { it.value }, tree = { docTrees[it.value] },
        )
        val attachments = VirtualViews.resolveAttachments(
            view, spec, ids, listOf(ref), graph, localIds = null,
            rel = { it.value }, tree = { docTrees[it.value] },
        )
        val text = VirtualViews.renderDocText(view, "specs/s.yaml", sections, attachments, relOf = { it.value })
        assertTrue("文書ビュー: 文書ビュー（dv） 対象: specs/s.yaml" in text, "ヘッダ:\n$text")
        assertTrue("セクション1: 本文（フォーム）  [specs/s.yaml :: (root)]" in text, "fieldsセクションは対象座標のみ:\n$text")
        assertTrue("セクション2: 被参照（被参照表）" in text, "backlinksセクションの見出し:\n$text")
        assertTrue("- SP-1-A  項目A  [specs/s.yaml :: items[0]]" in text, "行＝文書内IDと原本座標:\n$text")
        assertTrue("← T-1 実装タスク  [tasks/t.yaml :: ref]  状態: doing" in text, "被参照＝参照値の座標と参照元要素の列値:\n$text")
        assertTrue("アタッチ: 被参照（at: items[*]）" in text, "アタッチの見出し:\n$text")
    }

    @Test
    fun `値ノードは原本ツリーの参照でsnapshotには保持されない`() {
        val ids = mapOf("IT-001" to listOf(aId))
        val view = VirtualGridDef(
            id = "v", name = "一覧",
            rows = VirtualRowsDef(idPattern = "IT-*"),
            columns = listOf(VirtualViewColumn(label = "状態", path = listOf("status"))),
            source = DocumentId("_views/v.yaml"),
        )
        val cell = resolve(view, ids, emptyList()).single().cells.single()
        val original = getAt(trees.getValue("items/a.yaml"), listOf("status"))
        assertTrue(cell.value === original, "エフェメラル読み出しモデル＝原本ノードの参照（写しではない）")
    }

    @Test
    fun `行の並びの種類は宣言しなければ項目の型から決まり 型が分からなければ文字の順`() {
        val docs = mapOf(
            "items/p.yaml" to YamlIO.parse("id: IT-P\namount: 9\nday: 2026-03-01"),
            "items/q.yaml" to YamlIO.parse("id: IT-Q\namount: 10\nday: 2026-01-15"),
            "items/r.yaml" to YamlIO.parse("id: IT-R\namount: 100\nday: 2026-02-01"),
        )
        val ids = docs.keys.associate { rel ->
            val id = "IT-" + rel.substringAfter("items/").substringBefore(".yaml").uppercase()
            id to listOf(ScannedId(id, DocumentId(rel), emptyList(), null, "item", rel))
        }
        fun view(path: String, kind: dev.toros.yde.semantic.schema.ValueExpr.OrderKind? = null) = VirtualGridDef(
            id = "v", name = "一覧",
            rows = VirtualRowsDef(idPattern = "IT-*"),
            columns = listOf(VirtualViewColumn(label = "A", path = listOf(path))),
            order = listOf(VirtualOrderKey(value = VirtualOrderValue(path = listOf(path), kind = kind))),
            source = DocumentId("_views/v.yaml"),
        )
        val fields = mapOf(
            "amount" to dev.toros.yde.semantic.schema.FieldDef(key = "amount", type = dev.toros.yde.semantic.schema.FieldType.INT),
            "day" to dev.toros.yde.semantic.schema.FieldDef(key = "day", type = dev.toros.yde.semantic.schema.FieldType.DATE),
        )
        fun order(view: VirtualGridDef, typed: Boolean) = VirtualViews.resolve(
            view, ids, emptyList(), graphOf(ids, emptyList()), rel = { it.value }, tree = { docs[it.value] },
            fieldAt = if (typed) { _, path -> fields[path.lastOrNull()] } else NO_FIELDS,
        ).map { it.id }
        // 項目の型が int なら数の順。型が分からなければ文字の順（"10" < "100" < "9"）
        assertEquals(listOf("IT-P", "IT-Q", "IT-R"), order(view("amount"), typed = true))
        assertEquals(listOf("IT-Q", "IT-R", "IT-P"), order(view("amount"), typed = false))
        // 宣言は型より優先
        assertEquals(listOf("IT-P", "IT-Q", "IT-R"), order(view("amount", dev.toros.yde.semantic.schema.ValueExpr.OrderKind.NUMBER), typed = false))
        // 日付の項目は日付の順（降順も）
        assertEquals(listOf("IT-Q", "IT-R", "IT-P"), order(view("day"), typed = true))
        assertEquals(listOf("IT-P", "IT-R", "IT-Q"), order(view("day").copy(order = listOf(VirtualOrderKey(value = VirtualOrderValue(listOf("day"), null, descending = true)))), typed = true))
    }

    @Test
    fun `ソートキーは上から順に比べ 向きはソートキーごとで 値の無い行は後ろに回って次のソートキーで並ぶ`() {
        // size が同じ行（P・Q）と、size の無い行（S・T）がある。ID の順は P → Q → R → S → T
        val docs = mapOf(
            "items/p.yaml" to YamlIO.parse("id: IT-P\nsize: 5\nname: b"),
            "items/q.yaml" to YamlIO.parse("id: IT-Q\nsize: 5\nname: a"),
            "items/r.yaml" to YamlIO.parse("id: IT-R\nsize: 10\nname: c"),
            "items/s.yaml" to YamlIO.parse("id: IT-S\nname: e"),
            "items/t.yaml" to YamlIO.parse("id: IT-T\nname: d"),
        )
        val ids = docs.keys.associate { rel ->
            val id = "IT-" + rel.substringAfter("items/").substringBefore(".yaml").uppercase()
            id to listOf(ScannedId(id, DocumentId(rel), emptyList(), null, "item", rel))
        }
        val number = dev.toros.yde.semantic.schema.ValueExpr.OrderKind.NUMBER
        fun value(path: String, descending: Boolean = false, numeric: Boolean = false) =
            VirtualOrderKey(value = VirtualOrderValue(listOf(path), number.takeIf { numeric }, descending))
        fun order(vararg keys: VirtualOrderKey) = VirtualViews.resolve(
            VirtualGridDef(
                id = "v", name = "一覧", rows = VirtualRowsDef(idPattern = "IT-*"),
                columns = listOf(VirtualViewColumn(label = "名前", path = listOf("name"))),
                order = keys.toList(), source = DocumentId("_views/v.yaml"),
            ),
            ids, emptyList(), graphOf(ids, emptyList()), rel = { it.value }, tree = { docs[it.value] },
        ).map { it.id.removePrefix("IT-") }
        // 1 つ目のソートキー（size の数の順）が同じ行だけを、2 つ目のソートキー（name）で並べる。size の無い行は後ろで、その中も name の順
        assertEquals(listOf("Q", "P", "R", "T", "S"), order(value("size", numeric = true), value("name")))
        // 向きはソートキーごと: size は大きい順、name は小さい順のまま。値の無い行は、向きによらず後ろ
        assertEquals(listOf("R", "Q", "P", "T", "S"), order(value("size", descending = true, numeric = true), value("name")))
        assertEquals(listOf("P", "Q", "R", "S", "T"), order(value("size", numeric = true), value("name", descending = true)))
        // type を書かず、項目の型も分からなければ文字の順（"10" < "5"）
        assertEquals(listOf("R", "Q", "P", "T", "S"), order(value("size"), value("name")))
        // 文書の中の順のソートキー: 合う出現が無い行は後ろに回り、次のソートキーで並ぶ（合う行どうしは、ファイルの順）
        val onlyRS = VirtualOrderKey(source = VirtualViewSource(fileGlob = "items/{r,s}.yaml"))
        assertEquals(listOf("R", "S", "T", "P", "Q"), order(onlyRS, value("name", descending = true)))
        // ソートキー 1 つの配列は、今までの order（マップ 1 つ）と同じ。すべてのソートキーが同じ行は ID の順
        assertEquals(listOf("P", "Q", "R", "S", "T"), order(value("size", numeric = true)))
        assertEquals(listOf("P", "Q", "R", "S", "T"), order())
    }

    @Test
    fun `表のセルの文字は スカラーだけの配列を つないで出し ほかの複合値は要約のまま`() {
        fun text(yaml: String) = VirtualViews.joinedCellText(YamlIO.parse(yaml))
        assertEquals("未完了, 作業中", text("[未完了, 作業中]"))
        assertEquals("→ タグ", text("[→ タグ]"), "1 件の配列も、値を出す（「（配列 1 件）」にしない）")
        assertEquals("—", text("[]"))
        assertEquals("（配列 2 件）", text("[{a: 1}, {b: 2}]"), "オブジェクトの配列は要約のまま")
        assertEquals("（オブジェクト: a）", text("{a: 1}"))
        assertEquals("100", text("100"))
        assertEquals("a, …", VirtualViews.joinedCellText(YamlIO.parse("[a, b, c]"), 3), "上限を超えると切る")
    }
}
