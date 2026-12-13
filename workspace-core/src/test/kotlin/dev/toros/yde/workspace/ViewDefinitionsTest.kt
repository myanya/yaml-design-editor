package dev.toros.yde.workspace

import dev.toros.yde.semantic.VirtualGridDef
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * ビュー定義の読み取りとリント（P27 段D の D-c で root の core/Views.kt から移した）が、カーネルだけで動くこと。
 * 書き方の細かなケースは、root の ViewsTest が、今までどおり保証する（root の core.Views は、ファイルを読んでここを呼ぶ窓口）。
 */
class ViewDefinitionsTest {

    private val screenSchema = """
        id: screen
        match: "screens/*.yaml"
        definitions:
          item:
            type: object
            fields:
              - { key: id, type: id, required: true }
              - { key: label, label: 表示名, type: string }
              - { key: required, type: boolean }
              - { key: notes, type: array, item: { type: string } }
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: name, type: string }
            - key: items
              type: array
              item: { ${'$'}ref: item }
    """.trimIndent()

    private fun schemas() = WorkspaceReader.load(InMemoryDocumentStore(mapOf("_schemas/screen.yaml" to screenSchema))).schemas

    private val grid = """
        id: screen-list
        name: 画面一覧
        rows: { idPattern: "SCR-*", schemaIds: [screen] }
        columns:
          - { label: 名前, schemaId: screen, path: name, editable: true }
        detail: { schemaId: screen, filePattern: "screens/{id}.yaml" }
    """.trimIndent()

    private val document = """
        id: screen-doc
        kind: document
        schemaId: screen
        sections:
          - label: 項目
            fields: { path: items, definition: item, include: [label, required] }
        attachments:
          - at: "items[*]"
            backlinks: { relation: uses }
    """.trimIndent()

    @Test
    fun `要素に当てる文書ビューは idPattern だけで読め 文書には当たらず 区画は fields と backlinks と grid だけ`() {
        val sheet = """
            id: screen-sheet
            kind: document
            idPattern: "SCR-*"
            sections:
              - { label: 概要, fields: { include: [name] } }
              - label: 画面の一覧
                grid: { view: screen-list }
        """.trimIndent()
        val catalog = ViewDefinitions.load(listOf(DocumentId("_views/a-grid.yaml") to grid, DocumentId("_views/c-sheet.yaml") to sheet), schemas())
        assertTrue(catalog.errors.none { "c-sheet" in it }, catalog.errors.toString())
        val view = catalog.docViews.single { it.id == "screen-sheet" }
        assertEquals("SCR-*", view.idPattern)
        assertTrue(view.appliesToElement("SCR-1", "screens/list.yaml", "screen"))
        assertEquals(null, catalog.docViewFor("screens/list.yaml", "screen"), "文書のビューのタブには出さない")
        // 当て先が 1 つも無い・要素に当てるビューに書けない物
        fun errorsOf(text: String) = ViewDefinitions.load(listOf(DocumentId("_views/x.yaml") to text.trimIndent()), schemas()).errors.joinToString("\n")
        assertTrue("idPattern" in errorsOf("id: x\nkind: document\nsections:\n  - fields: {}"), "当て先の案内に idPattern も出す")
        assertTrue("attachments は書けません" in errorsOf("""
            id: x
            kind: document
            idPattern: "SCR-*"
            sections:
              - fields: {}
            attachments:
              - at: "items[*]"
                backlinks: { relation: uses }
        """))
    }

    @Test
    fun `ダッシュボードの区画の opens は idPattern の文書ビューを名指しし default false の個票は既定にならない`() {
        val sheet = "id: screen-sheet\nkind: document\nidPattern: \"SCR-*\"\nsections:\n  - { label: 概要, fields: { include: [name] } }"
        val memo = "id: screen-memo\nkind: document\nidPattern: \"SCR-*\"\ndefault: false\nsections:\n  - { label: 名前, fields: { include: [name] } }"
        val dashboard = "id: board\nkind: dashboard\nsections:\n  - { id: screens, view: screen-list, opens: screen-memo }"
        fun load(vararg files: Pair<String, String>) =
            ViewDefinitions.load(listOf(DocumentId("_views/a-grid.yaml") to grid) + files.map { DocumentId("_views/${it.first}.yaml") to it.second }, schemas())
        val catalog = load("c-sheet" to sheet, "d-memo" to memo, "e-board" to dashboard)
        assertEquals(emptyList(), catalog.errors)
        assertEquals("screen-memo", catalog.dashboards.single().sections.single().opens)
        assertEquals(listOf(true, false), catalog.docViews.map { it.default })
        // 名指しの先は idPattern を書いた文書ビュー
        assertTrue(load("e-board" to dashboard.replace("opens: screen-memo", "opens: screen-list")).errors.any { "opens「screen-list」" in it })
        // default は要素の個票にだけ書け、同じ ID の形の既定の個票は 1 つ
        assertTrue(load("x" to "id: x\nkind: document\nschemaId: screen\ndefault: false\nsections:\n  - fields: {}").errors.any { "default は idPattern を書いた文書ビュー" in it })
        assertTrue(load("c-sheet" to sheet, "d-memo" to memo.replace("default: false\n", "")).errors.any { "既定の個票が複数あります" in it })
    }

    @Test
    fun `区画の繰り返しは each と sections で読め パスと中の区画を その要素を根にして検査する`() {
        val sheet = """
            id: screen-sheet
            kind: document
            schemaId: screen
            sections:
              - { label: 概要, fields: { include: [name] } }
              - label: "項目: {label}"
                each: { path: "items[*]", where: [ { path: required, equals: true } ] }
                sections:
                  - { label: 内容, fields: { include: [label, required] } }
                  - label: 画面の一覧
                    grid: { view: screen-list }
        """.trimIndent()
        val catalog = ViewDefinitions.load(listOf(DocumentId("_views/a-grid.yaml") to grid, DocumentId("_views/c-sheet.yaml") to sheet), schemas())
        assertTrue(catalog.errors.none { "c-sheet" in it }, catalog.errors.toString())
        val each = assertNotNull(catalog.docViews.single { it.id == "screen-sheet" }.sections[1].each)
        assertEquals("items[*]", each.pathText)
        assertEquals(1, each.where.size)
        assertEquals(listOf("内容", "画面の一覧"), each.sections.map { it.label })
        assertEquals(listOf("label", "required"), each.sections[0].fieldsInclude)

        fun errorsOf(body: String) = ViewDefinitions.load(
            listOf(DocumentId("_views/a-grid.yaml") to grid, DocumentId("_views/x.yaml") to ("id: x\nkind: document\nschemaId: screen\nsections:\n" + body.trimIndent().prependIndent("  "))),
            schemas(),
        ).errors.joinToString("\n")
        // 書き方の誤り: 中の区画が無い・each 無しの sections・ほかの区画と一緒・未知のキー
        assertTrue("sections が必要です" in errorsOf("""- each: { path: "items[*]" }"""))
        assertTrue("each（区画の繰り返し）と一緒に書きます" in errorsOf("- fields: {}\n  sections:\n    - fields: {}"))
        assertTrue("いずれか一方" in errorsOf("""- each: { path: "items[*]" }
  fields: {}
  sections:
    - fields: {}"""))
        // 区画を出す条件（when）は、区画の種類によらず書け、条件の書き方の誤りは定義のエラー
        val shown = ViewDefinitions.load(
            listOf(DocumentId("_views/a-grid.yaml") to grid, DocumentId("_views/w.yaml") to "id: w\nkind: document\nschemaId: screen\nsections:\n  - { label: 必須の項目, when: [ { path: name, exists: true } ], each: { path: \"items[*]\" }, sections: [ { fields: {} } ] }\n  - { label: 概要, when: [ { path: name, exists: true } ], fields: {} }"),
            schemas(),
        )
        assertTrue(shown.errors.none { "w.yaml" in it }, shown.errors.toString())
        assertEquals(listOf(1, 1), shown.docViews.single { it.id == "w" }.sections.map { it.shownWhen.size })
        assertTrue("when" in errorsOf("""- { fields: {}, when: [ { path: name, nothing: 1 } ] }"""))
        assertTrue("未知のキーです: when" in errorsOf("""- each: { path: "items[*]", when: [] }
  sections:
    - fields: {}"""))
        // 検査: パスがスキーマから解決できない・中の区画の選別キーは要素（items の要素）の項目で見る
        assertTrue("each.path「nothing[*]」" in errorsOf("""- each: { path: "nothing[*]" }
  sections:
    - fields: {}"""))
        val inner = errorsOf("""- each: { path: "items[*]" }
  sections:
    - fields: { include: [name] }""")
        assertTrue("選別キー「name」はスキーマにありません" in inner, inner)
        // 中の表の点検（参照先のビュー）も繰り返しの中へ入る
        val grids = errorsOf("""- each: { path: "items[*]" }
  sections:
    - grid: { view: nothing }""")
        assertTrue("sections[0].sections[0].grid.view「nothing」" in grids, grids)
    }

    @Test
    fun `グリッドと文書ビューを読み取り 定義ファイル名順に並べる`() {
        val catalog = ViewDefinitions.load(
            listOf(DocumentId("_views/a-grid.yaml") to grid, DocumentId("_views/b-doc.yaml") to document),
            schemas(),
        )
        assertTrue(catalog.errors.isEmpty(), catalog.errors.toString())
        val view = assertNotNull(catalog.view("screen-list"))
        assertEquals(DocumentId("_views/a-grid.yaml"), view.source)
        assertEquals("screens/{id}.yaml", view.detail?.filePattern?.text)
        val doc = assertNotNull(catalog.docViewFor("screens/SCR-1.yaml", "screen"))
        assertEquals("screen#item", doc.sections.single().fieldsDefinition)
        assertTrue(doc.attachments.single().matches(listOf("items", 3)))
        assertEquals(null, catalog.docViewFor("screens/SCR-1.yaml", "other"))
    }

    @Test
    fun `definition を参照する列は 定義のセル型の項目へ展開される`() {
        val raw = YamlIO.parseToRaw(
            "id: items\nrows: { idPattern: \"IT-*\" }\ncolumns:\n  - { definition: \"screen#item\", schemaId: screen, editable: true }"
        ) as Map<*, *>
        val view = ViewDefinitions.parseView(raw, DocumentId("_views/items.yaml"), schemas()) as VirtualGridDef
        // ID の項目と、配列の項目は列にならない。ラベルはスキーマから
        assertEquals(listOf("表示名" to listOf<Any>("label"), "required" to listOf<Any>("required")), view.columns.map { it.label to it.path })
        assertTrue(view.columns.all { it.editable })
    }

    @Test
    fun `リントは スキーマから解決できない参照と 同じ ID の重複を報告する`() {
        val broken = """
            id: screen-list
            rows: { idPattern: "SCR-*", schemaIds: [nothing] }
            columns:
              - { label: 名前, schemaId: screen, path: title }
            newRow: { filePattern: "elsewhere/{id}.yaml" }
        """.trimIndent()
        val catalog = ViewDefinitions.load(
            listOf(DocumentId("_views/a-grid.yaml") to grid, DocumentId("_views/z-broken.yaml") to broken, DocumentId("_views/bad.yaml") to "- not-a-map"),
            schemas(),
        )
        val errors = catalog.errors
        assertTrue(errors.any { it == "bad.yaml: ルートはobjectである必要があります" }, errors.toString())
        assertTrue(errors.any { "ビューID「screen-list」が重複しています（a-grid.yaml, z-broken.yaml）" in it }, errors.toString())
        assertTrue(errors.any { it == "z-broken.yaml: rows.schemaIds のスキーマ「nothing」が見つかりません" }, errors.toString())
        assertTrue(errors.any { "z-broken.yaml: 列「名前」のパス「title」はスキーマ「screen」のID要素から解決できません" in it }, errors.toString())
        assertTrue(errors.any { "newRow.filePattern「elsewhere/{id}.yaml」の作成先にマッチするスキーマがありません" in it }, errors.toString())
        // 編集中の1件の検査（保存を待たない）も、同じリント
        val lint = ViewDefinitions.lintDocument(YamlIO.parse(broken), DocumentId("_views/z-broken.yaml"), schemas())
        assertEquals(3, lint.size, lint.toString())
    }

    @Test
    fun `レンズの見え方は関係ごとの矢印の向きを持ち レジストリに無い関係名はリントが指摘する`() {
        val lens = "id: lens\nkind: lens\nrelations:\n  - { name: uses, arrow: reverse }\n  - { name: owns }\n"
        val withRegistry = WorkspaceReader.load(
            InMemoryDocumentStore(
                mapOf(
                    "_schemas/screen.yaml" to screenSchema,
                    "_schemas/relations.yaml" to "id: relations\nkind: relations\nrelations:\n  - { name: uses, label: 利用する, inverseLabel: 利用される }\n",
                )
            )
        ).schemas
        val catalog = ViewDefinitions.load(listOf(DocumentId("_views/lens.yaml") to lens), withRegistry)
        val def = catalog.lensViews.single()
        assertEquals(setOf("uses"), def.reversedRelations)
        assertEquals(dev.toros.yde.semantic.LensArrow.FORWARD, def.relations.last().arrow, "既定は参照を書いた側から相手へ")
        assertEquals(listOf("lens.yaml: 関係「owns」は関係レジストリに宣言されていません"), catalog.errors)
        // レジストリが無ければ関係名は判定しない。知らない向き・知らないキーは読み取りの誤り
        assertTrue(ViewDefinitions.load(listOf(DocumentId("_views/lens.yaml") to lens), schemas()).errors.isEmpty())
        val bad = ViewDefinitions.load(listOf(DocumentId("_views/lens.yaml") to lens.replace("reverse", "both")), schemas()).errors
        assertTrue(bad.any { "arrow" in it }, bad.toString())
        val badKey = ViewDefinitions.load(listOf(DocumentId("_views/lens.yaml") to "id: lens\nkind: lens\ncolumns: []\n"), schemas()).errors
        assertTrue(badKey.any { "kind: lens では使えないキー" in it }, badKey.toString())
    }

    @Test
    fun `レンズの定義は箱の絞り込みを持ち 絞り込みだけの定義も見え方として選べる`() {
        val lens = """
            id: open-lens
            name: 残りだけ
            kind: lens
            relations:
              - { name: uses, arrow: reverse }
            filters:
              - id: open-only
                label: 未解決だけ
                mode: show
                entityType: item
                where: [{ path: data.status, oneOf: [todo, doing] }]
                default: true
              - id: no-drafts
                mode: hide
                level: entity
                where: { path: data.draft, equals: true }
        """.trimIndent()
        val catalog = ViewDefinitions.load(listOf(DocumentId("_views/open-lens.yaml") to lens), schemas())
        assertTrue(catalog.errors.isEmpty(), catalog.errors.toString())
        val def = catalog.lensViews.single()
        assertTrue(def.selectable, "絞り込みを持つ定義は記法が無くても選ぶ定義")
        val (open, drafts) = def.filters
        assertEquals("未解決だけ", open.label)
        assertEquals(dev.toros.yde.semantic.LensFilterMode.SHOW, open.mode)
        assertEquals("item", open.entityType)
        assertTrue(open.default)
        assertEquals("no-drafts", drafts.label, "label を省くと id")
        assertEquals("entity", drafts.level)
        assertTrue(!drafts.default, "default の既定は入れない")
        // 誤り: 向きが無い・知らない向き・条件が無い・知らないキー・ID の重複・段の誤り
        fun errorsOf(text: String) = ViewDefinitions.load(listOf(DocumentId("_views/l.yaml") to text), schemas()).errors
        val head = "id: l\nkind: lens\nfilters:\n"
        assertTrue(errorsOf(head + "  - { id: a, where: { path: id, equals: x } }\n").any { "mode" in it })
        assertTrue(errorsOf(head + "  - { id: a, mode: only, where: { path: id, equals: x } }\n").any { "show / hide" in it })
        assertTrue(errorsOf(head + "  - { id: a, mode: hide }\n").any { "where" in it })
        assertTrue(errorsOf(head + "  - { id: a, mode: hide, where: { path: id, equals: x }, color: red }\n").any { "使えないキー" in it })
        assertTrue(errorsOf(head + "  - { id: a, mode: hide, where: { path: id, equals: x } }\n  - { id: a, mode: show, where: { path: id, equals: y } }\n")
            .any { "重複" in it })
        assertTrue(errorsOf(head + "  - { id: a, mode: hide, level: doc, where: { path: id, equals: x } }\n").any { "level" in it })
        assertTrue(errorsOf(head + "  - { id: a, mode: hide, where: { path: id, between: x } }\n").isNotEmpty(), "条件の書き方は変換の \$when と同じ")
    }

    @Test
    fun `絞り込みの例外 つながりで残す は線の関係名と相手の型と条件を持ち 関係名はレジストリでリントする`() {
        val lens = """
            id: l
            kind: lens
            filters:
              - id: hide-closed
                mode: hide
                where: { path: data.status, oneOf: [resolved, declined] }
                keepIfLinked:
                  via: [uses]
                  entityType: item
                  where: { not: { path: data.status, oneOf: [resolved, declined] } }
                  depth: 2
              - id: any-line
                mode: hide
                where: { path: data.draft, equals: true }
                keepIfLinked: { via: owns }
        """.trimIndent()
        val catalog = ViewDefinitions.load(listOf(DocumentId("_views/l.yaml") to lens), schemas())
        assertTrue(catalog.errors.isEmpty(), catalog.errors.toString())
        val (closed, anyLine) = catalog.lensViews.single().filters
        val keep = closed.keepIfLinked!!
        assertEquals(setOf("uses"), keep.via)
        assertEquals("item", keep.entityType)
        assertEquals(1, keep.conditions.size)
        assertEquals(2, keep.depth)
        assertEquals(1, anyLine.keepIfLinked!!.depth, "depth の既定は 1 段")
        assertEquals(setOf("owns"), anyLine.keepIfLinked!!.via, "via は 1 つなら文字でも書ける")
        assertTrue(anyLine.keepIfLinked!!.conditions.isEmpty())
        // 関係レジストリがあれば、via の関係名の宣言を見る
        val withRegistry = WorkspaceReader.load(InMemoryDocumentStore(mapOf(
            "_schemas/screen.yaml" to screenSchema,
            "_schemas/relations.yaml" to "id: relations\nkind: relations\nrelations:\n  - { name: uses, label: 利用する }\n",
        ))).schemas
        assertEquals(listOf("l.yaml: 絞り込み「any-line」の keepIfLinked.via の関係「owns」は関係レジストリに宣言されていません"),
            ViewDefinitions.load(listOf(DocumentId("_views/l.yaml") to lens), withRegistry).errors)
        // 誤り: 知らないキー・via の形
        val head = "id: l\nkind: lens\nfilters:\n  - id: a\n    mode: hide\n    where: { path: id, equals: x }\n"
        assertTrue(ViewDefinitions.load(listOf(DocumentId("_views/l.yaml") to head + "    keepIfLinked: { steps: 2 }\n"), schemas()).errors
            .any { "使えないキー" in it })
        listOf("0", "1.5", "two").forEach { bad ->
            assertTrue(ViewDefinitions.load(listOf(DocumentId("_views/l.yaml") to head + "    keepIfLinked: { depth: $bad }\n"), schemas()).errors
                .any { "depth は 1 以上の整数" in it }, bad)
        }
        assertTrue(ViewDefinitions.load(listOf(DocumentId("_views/l.yaml") to head + "    keepIfLinked: { via: [{ name: x }] }\n"), schemas()).errors
            .any { "via" in it })
    }

    private val queryRows = """
        rows:
          match:
            - node: { id: "SCR-*", bind: s }
            - edge: { contains: true }
            - node: { id: "ITM-*", bind: i }
          also: { from: s, steps: [{ edge: { relation: uses, bind: line } }, { node: { kind: document, bind: doc } }] }
          rowKey: i
        columns:
          - { label: 名前, path: label }
    """.trimIndent()

    @Test
    fun `order はソートキー 1 つかソートキーの配列で読め 配列の of は行の照合の要素の束縛名`() {
        fun load(text: String) = ViewDefinitions.load(listOf(DocumentId("_views/x.yaml") to text.trimIndent()), schemas())
        val listed = load("id: x\n$queryRows\norder:\n  - { of: s, schemaId: screen, path: name, type: number, direction: desc }\n  - { fileGlob: \"screens/*.yaml\" }\n")
        assertEquals(emptyList(), listed.errors)
        val (first, second) = listed.views.single().order
        assertEquals("s", first.of)
        assertEquals("screen", first.source?.schemaId)
        assertEquals(listOf<Any>("name"), first.value?.path)
        assertEquals(dev.toros.yde.semantic.schema.ValueExpr.OrderKind.NUMBER, first.value?.kind)
        assertTrue(first.value!!.descending)
        assertEquals(null, second.of)
        assertEquals("screens/*.yaml", second.source?.fileGlob)
        assertEquals(null, second.value, "path の無いソートキーは、文書の中の順のソートキー")
        // マップ 1 つは、ソートキー 1 つの配列と同じ。order を省けばソートキーなし
        assertEquals(load("id: x\n$queryRows\norder: [{ schemaId: screen, path: name }]\n").views.single().order, load("id: x\n$queryRows\norder: { schemaId: screen, path: name }\n").views.single().order)
        assertEquals(emptyList(), load("id: x\n$queryRows\n").views.single().order)
        // スキーマの存在はソートキーごとに見る
        assertEquals(listOf("x.yaml: order のスキーマ「nosuch」が見つかりません"), load("id: x\n$queryRows\norder: [{ schemaId: screen }, { of: s, schemaId: nosuch, path: name }]\n").errors)
    }

    @Test
    fun `order の読めないソートキーと 知らない束縛名は 定義のエラーになる`() {
        fun errorOf(order: String, body: String = queryRows) =
            ViewDefinitions.load(listOf(DocumentId("_views/x.yaml") to "id: x\n$body\norder: $order\n"), schemas()).errors.joinToString("\n")
        // 束縛名: 照合に無い名前・線の束縛・文書のノードの束縛・空の名前
        assertTrue("order[0].of の束縛「e」が rows.match に見つかりません" in errorOf("[{ of: e, path: name }]"), errorOf("[{ of: e, path: name }]"))
        assertTrue("order[1].of の束縛「line」は線（edge）の束縛です" in errorOf("[{ path: name }, { of: line, path: name }]"))
        assertTrue("order[0].of の束縛「doc」は kind: entity である必要があります" in errorOf("[{ of: doc, path: name }]"))
        assertTrue("order.of の束縛「e」が rows.match に見つかりません" in errorOf("{ of: e, path: name }"), "マップ 1 つの書き方でも同じ")
        assertTrue("order[0].of は行の照合（rows.match）の束縛名で書きます" in errorOf("[{ of: \"\", path: name }]"))
        // 照合を書かない行のビューには of を書けない
        val plainRows = "rows: { idPattern: \"SCR-*\" }\ncolumns:\n  - { label: 名前, path: name }"
        assertTrue("order[0].of は rows: match のビューでのみ使えます" in errorOf("[{ of: s, path: name }]", plainRows))
        // ソートキーとして読めない要素
        assertTrue("order[0] には path（値の順）か、schemaId・fileGlob（その出現の文書の中の順）が必要です" in errorOf("[{ of: s }]"))
        assertTrue("order の配列には、ソートキー" in errorOf("[]"))
        assertTrue("order[1] はソートキー" in errorOf("[{ path: name }, name]"))
        assertTrue("order はソートキー" in errorOf("name"))
        assertTrue("order[0].direction は order[0].path（並びの値）と一緒に書きます" in errorOf("[{ schemaId: screen, direction: desc }]"))
        assertTrue("order.type は order.path（並びの値）と一緒に書きます" in errorOf("{ schemaId: screen, type: number }"), "今までと同じ文面")
        assertTrue("order[0].direction は asc / desc のどちらかです: down" in errorOf("[{ path: name, direction: down }]"))
        assertTrue("order[0]: 未知のキーです: by（使えるキー: of, schemaId, fileGlob, path, type, direction）" in errorOf("[{ by: name }]"))
        assertTrue("order: 未知のキーです: series" in errorOf("{ series: 件数, direction: desc }"), "チャートの書き方は、グリッドでは定義のエラー")
        assertTrue("order には path（値の順）か" in errorOf("{}"))
    }

    @Test
    fun `読み込みエラーの指摘の場所は 文面の先頭の場所で 先頭が種類の引用ならルートにする`() {
        fun issueOf(text: String) = ViewDefinitions.loadIssue(YamlIO.parse(text), DocumentId("_views/x.yaml"), schemas())
        fun placeOf(text: String) = issueOf(text)?.let { it.path to it.message }
        // 文面の先頭が場所: 文書の中にある所まで
        assertEquals(
            listOf<Any>("order", 0, "of") to "ビューの定義を読み込めません: x.yaml: order[0].of の束縛「e」が rows.match に見つかりません",
            placeOf("id: x\n$queryRows\norder: [{ of: e, path: name }]\n"),
        )
        // kind の値の誤りは、文面の先頭が kind（場所）
        assertEquals(listOf<Any>("kind"), issueOf("id: x\nkind: nosuch\n")?.path)
        // 文面の先頭が種類の引用（kind: lens では…・kind: matrix の rows は…）: kind の値の誤りではないので、kind を指さない
        assertEquals(
            emptyList<Any>() to "ビューの定義を読み込めません: x.yaml: kind: lens では使えないキーです: type",
            placeOf("id: x\nkind: lens\ntype: reverse\n"),
        )
        val matrix = issueOf("id: x\nkind: matrix\nrows: { match: [] }\n")
        assertTrue(matrix != null && matrix.path.isEmpty() && "x.yaml: kind: matrix の rows は" in matrix.message, matrix.toString())
        // 読み込める定義には出さない（リントの指摘も含めない）
        assertEquals(null, issueOf("id: x\n$queryRows\n"))
    }

    @Test
    fun `列を広げる each とクロス集計の order の配列`() {
        fun load(text: String) = ViewDefinitions.load(listOf(DocumentId("_views/x.yaml") to text.trimIndent()), schemas())
        fun each(inner: String) = "id: x\nrows: { idPattern: \"SCR-*\" }\ncolumns:\n  - each:\n" + inner.trimIndent().prependIndent("      ") + "\n      bind: item\n    value: { path: name }\n"
        val eachRows = "rows:\n  match:\n    - node: { id: \"SCR-*\", bind: s }\n    - edge: { contains: true }\n    - node: { id: \"ITM-*\", bind: i }\n  rowKey: i\n"
        // each.rows と一緒なら、行と同じ読み取り（ソートキーの配列・of）
        val selection = load(each(eachRows + "order: [{ of: s, path: name }, { schemaId: screen }]")).also { assertEquals(emptyList(), it.errors) }
            .views.single().columns.single().each!!.selection!!
        assertEquals(listOf("s", null), selection.order.map { it.of })
        // of のエラーは、each.rows の照合を指す（行の rows.match ではない）
        assertTrue("columns[0].each.order[0].of の束縛「e」が columns[0].each.rows.match に見つかりません" in load(each(eachRows + "order: [{ of: e, path: name }]")).errors.joinToString("\n"))
        assertTrue(
            "columns[0].each.order.of は、列にする要素を照合（columns[0].each.rows.match）で書いたときだけ使えます" in
                load(each("rows: { idPattern: \"ITM-*\" }\norder: { of: s, path: name }")).errors.joinToString("\n"),
        )
        // each.rows と一緒に書いた order のスキーマの存在も、行の order と同じに見る
        assertEquals(listOf("x.yaml: each.order のスキーマ「nosuch」が見つかりません"), load(each(eachRows + "order: [{ of: s, path: name }, { schemaId: nosuch }]")).errors)
        // each.rows を書かない each.order は並び基準の出現（{schemaId, fileGlob}）だけ。配列は定義のエラー（黙って無視しない）
        assertEquals(emptyList(), load(each("idPattern: \"ITM-*\"\norder: { schemaId: screen }")).errors)
        assertTrue("columns[0].each.order は {schemaId, fileGlob} で書きます" in load(each("idPattern: \"ITM-*\"\norder: [{ schemaId: screen }]")).errors.joinToString("\n"))
        // rows を書かない each.order に、ソートキーのキー（path・direction・type・of）と空のマップを書くと、定義のエラー（黙って ID 順にしない）
        fun eachError(order: String) = load(each("idPattern: \"ITM-*\"\norder: $order")).errors.joinToString("\n")
        assertTrue("columns[0].each.order に path は書けません（書けるのは schemaId・fileGlob＝列の並び基準の出現。path・of などのソートキーは、列にする要素を each.rows で書いて、一緒に書きます）" in eachError("{ schemaId: screen, path: name }"), eachError("{ schemaId: screen, path: name }"))
        listOf("direction: desc", "type: number", "of: s", "by: name").forEach { extra ->
            assertTrue("columns[0].each.order に ${extra.substringBefore(":")} は書けません" in eachError("{ schemaId: screen, $extra }"), extra)
        }
        assertTrue("columns[0].each.order には schemaId か fileGlob が必要です" in eachError("{}"), eachError("{}"))
        assertEquals("", eachError("{ fileGlob: \"screens/*.yaml\" }"))
        assertEquals("x.yaml: each.order のスキーマ「nosuch」が見つかりません", eachError("{ schemaId: nosuch }"))
        // クロス集計: 行の order はソートキーの配列で書ける（行は照合を書かないので of は書けない）。列の軸の order は配列にできない
        fun matrix(order: String, columnsOrder: String = "") = "id: x\nkind: matrix\nrows: { idPattern: \"SCR-*\" }\n$order\ncells:\n  match: [{ node: { id: \"SCR-*\" } }, { edge: { contains: true } }, { node: { id: \"ITM-*\", bind: i } }]\n  of: i\n  columns: { via: target, idPattern: \"SCR-*\"$columnsOrder }\n"
        val rows = load(matrix("order: [{ path: name, direction: desc }, { schemaId: screen }]")).also { assertEquals(emptyList(), it.errors) }.views.single()
        assertEquals(2, rows.order.size)
        assertTrue("order[0].of は rows: match のビューでのみ使えます" in load(matrix("order: [{ of: i, path: name }]")).errors.joinToString("\n"))
        assertEquals(emptyList(), load(matrix("", ", order: { schemaId: screen }")).errors)
        assertTrue("cells.columns.order は {schemaId, fileGlob} で書きます" in load(matrix("", ", order: [{ schemaId: screen }]")).errors.joinToString("\n"))
        // 列の軸の order も、schemaId・fileGlob 以外のキーと空のマップは定義のエラー
        fun columnsError(order: String) = load(matrix("", ", order: $order")).errors.joinToString("\n")
        assertTrue("cells.columns.order に path は書けません（書けるのは schemaId・fileGlob＝via の列の並び基準の出現。値の順や of のソートキーは、行の order にだけ書けます）" in columnsError("{ schemaId: screen, path: name }"), columnsError("{ schemaId: screen, path: name }"))
        assertTrue("cells.columns.order に of は書けません" in columnsError("{ of: i }"))
        assertTrue("cells.columns.order には schemaId か fileGlob が必要です" in columnsError("{}"))
    }
}
