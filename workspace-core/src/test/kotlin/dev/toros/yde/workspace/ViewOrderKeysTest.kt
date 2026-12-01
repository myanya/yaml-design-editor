package dev.toros.yde.workspace

import dev.toros.yde.semantic.ResolvedRows
import dev.toros.yde.semantic.VirtualViews
import dev.toros.yde.workspace.layout.WorkspaceLayout
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * ビューの order の配列の形（ソートキーを上から順に比べる。ソートキーの of で、行の照合の束縛の要素の値を読む）。
 * 親を 1 件 1 ファイルに分けると、ファイルの名前の順と、親に書いた並び順（seq）が食い違う。子を行にするビューを、
 * 親の seq の順 → 文書の中の順 で並べられることと、行の順が変換の `$view` でも同じになることを確かめる。
 */
class ViewOrderKeysTest {
    private val d = "$"

    private val schema = """
        id: group
        match: "groups/*.yaml"
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: name, type: string, role: title }
            - { key: seq, type: int }
            - key: items
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id, required: true }
                  - { key: name, type: string, role: title }
                  - { key: size, type: int }
    """.trimIndent()

    // ファイルの名前の順は alpha → beta → delta → gamma。seq の順は beta(2) → gamma(3) → alpha(10)。delta は seq を書いていない
    private val documents = mapOf(
        "groups/alpha.yaml" to "id: GRP-A\nname: A\nseq: 10\nitems:\n  - { id: ITM-A2, name: p, size: 5 }\n  - { id: ITM-A1, name: q, size: 5 }\n",
        "groups/beta.yaml" to "id: GRP-B\nname: B\nseq: 2\nitems:\n  - { id: ITM-B1, name: r, size: 7 }\n",
        "groups/gamma.yaml" to "id: GRP-C\nname: C\nseq: 3\nitems:\n  - { id: ITM-C1, name: s }\n",
        "groups/delta.yaml" to "id: GRP-D\nname: D\nitems:\n  - { id: ITM-D1, name: t }\n",
    )

    private fun view(id: String, order: String, limit: Int = 0) = ".yde/views/$id.yaml" to """
        id: $id
        rows:
          match:
            - node: { id: "GRP-*", bind: g }
            - edge: { contains: true }
            - node: { id: "ITM-*", bind: i }
          rowKey: i
          ${if (limit > 0) "limit: $limit" else ""}
        ${if (order.isNotEmpty()) "order: $order" else ""}
        columns:
          - { label: 名前, path: name }
          - { label: 親, of: g, path: name }
    """.trimIndent()

    private fun session(vararg views: Pair<String, String>, extra: Map<String, String> = emptyMap()) = WorkspaceSession(
        InMemoryDocumentStore(mapOf(".yde/workspace.yaml" to "ledger: [groups, out]\n", ".yde/schemas/group.yaml" to schema) + documents + views.toMap() + extra),
    )

    /** ビューを、生成の入力のビュー（Generators の viewRows）と同じ渡し方で解決する。 */
    private fun resolve(session: WorkspaceSession, id: String): ResolvedRows {
        val snapshot = session.snapshot
        val catalog = ViewDefinitions.load(
            snapshot.documents.keys.filter { session.layout.zoneOf(it.value) == WorkspaceLayout.Zone.VIEWS }.mapNotNull { doc -> session.storedText(doc)?.let { doc to it } },
            session.schemas, session.viewKinds,
        )
        assertEquals(emptyList(), catalog.errors)
        val semantic = session.derivedWith(emptyMap()).semantic
        fun tree(doc: DocumentId): YNode? = snapshot.documents[doc]?.document?.documents?.firstOrNull()
        fun schemaOf(doc: DocumentId) = session.schemas.firstOrNull { it.id == snapshot.documents[doc]?.schemaId }?.tree
        return VirtualViews.resolveDetailed(
            catalog.view(id)!!, semantic.ids, semantic.refs, semantic.graph, { it.value }, ::tree,
            fieldAt = { doc, path -> tree(doc)?.let { schemaOf(doc)?.fieldAt(it, path) } }, schemaFor = ::schemaOf,
        )
    }

    private fun ids(session: WorkspaceSession, id: String) = resolve(session, id).rows.map { it.id.removePrefix("ITM-") }

    @Test
    fun `親の値の順から文書の中の順で並び 親の値の無い行は後ろ 向きはソートキーごと`() {
        val s = session(
            view("plain", ""),
            view("by-doc", "{ schemaId: group }"),
            view("by-parent", "[{ of: g, path: seq }, { schemaId: group }]"),
            view("by-parent-desc", "[{ of: g, path: seq, direction: desc }, { schemaId: group }]"),
            view("by-parent-text", "[{ of: g, path: name, direction: desc }, { path: name, direction: desc }]"),
            view("by-size", "[{ path: size, direction: desc }, { of: g, path: seq }, { path: name, direction: desc }]"),
            view("by-own-doc", "[{ of: i, schemaId: group }]"),
        )
        // order が無ければクエリの順（束縛名の順 g → i で、束縛した要素の ID の順）。今までと同じ
        assertEquals(listOf("A1", "A2", "B1", "C1", "D1"), ids(s, "plain"))
        // マップ 1 つの order（今までの書き方）は、行キーの要素の出現の、ファイル → 文書の中の順（alpha → beta → delta → gamma）
        assertEquals(listOf("A2", "A1", "B1", "D1", "C1"), ids(s, "by-doc"))
        // 親の seq の順（項目の型が int なので数の順: 2 → 3 → 10）→ 文書の中の順。seq の無い親の行は後ろ
        assertEquals(listOf("B1", "C1", "A2", "A1", "D1"), ids(s, "by-parent"))
        // 向きはそのソートキーだけ: 親は大きい順、親の中は文書の中の順のまま。値の無い行は、向きによらず後ろ
        assertEquals(listOf("A2", "A1", "C1", "B1", "D1"), ids(s, "by-parent-desc"))
        // 値のソートキーを 2 つ: 親の名前の大きい順 → 行の名前の大きい順
        assertEquals(listOf("D1", "C1", "B1", "A1", "A2"), ids(s, "by-parent-text"))
        // 行の値 → 親の値 → 行の値: size の無い行（C1・D1）は後ろに回り、その中は次のソートキー（親の seq。無い D1 が後ろ）で並ぶ
        assertEquals(listOf("B1", "A1", "A2", "C1", "D1"), ids(s, "by-size"))
        // of に行キーの束縛を書くと、省いたときと同じ
        assertEquals(ids(s, "by-doc"), ids(s, "by-own-doc"))
    }

    @Test
    fun `マップ 1 つの order はソートキー 1 つの配列と同じ結果になる`() {
        val s = session(
            view("doc-map", "{ schemaId: group }"), view("doc-list", "[{ schemaId: group }]"),
            view("value-map", "{ schemaId: group, path: name, direction: desc }"), view("value-list", "[{ schemaId: group, path: name, direction: desc }]"),
        )
        assertEquals(resolve(s, "doc-map").rows.map { it.key }, resolve(s, "doc-list").rows.map { it.key })
        assertEquals(listOf("D1", "C1", "B1", "A1", "A2"), ids(s, "value-map"))
        assertEquals(resolve(s, "value-map").rows.map { it.key }, resolve(s, "value-list").rows.map { it.key })
    }

    @Test
    fun `limit は すべてのソートキーで並べてから切る`() {
        val s = session(view("limited", "[{ of: g, path: seq }, { schemaId: group }]", limit = 3))
        val resolved = resolve(s, "limited")
        assertEquals(listOf("ITM-B1", "ITM-C1", "ITM-A2"), resolved.rows.map { it.id })
        assertEquals(5, resolved.total)
        assertTrue(resolved.truncated)
    }

    @Test
    fun `列を広げる each の rows の order もソートキーの配列で並び クロス集計の行もソートキーの配列で並ぶ`() {
        val columns = ".yde/views/columns.yaml" to """
            id: columns
            rows: { idPattern: "GRP-*", schemaIds: [group] }
            order: { path: seq }
            columns:
              - each:
                  rows:
                    match:
                      - node: { id: "GRP-*", bind: g }
                      - edge: { contains: true }
                      - node: { id: "ITM-*", bind: i }
                    rowKey: i
                  order: [{ of: g, path: seq }, { schemaId: group }]
                  bind: item
                value: { count: { all: { match: [{ node: { id: "GRP-*" } }, { edge: { contains: true } }, { node: { id: ${d}item, bind: x } }], of: x } } }
        """.trimIndent()
        val matrix = ".yde/views/matrix.yaml" to """
            id: matrix
            kind: matrix
            rows: { idPattern: "GRP-*", schemaIds: [group] }
            order: [{ path: seq, direction: desc }, { schemaId: group }]
            cells:
              match: [{ node: { id: "GRP-*" } }, { edge: { contains: true } }, { node: { id: "ITM-*", bind: i } }]
              of: i
              columns: { path: size, values: [5, 7] }
        """.trimIndent()
        val s = session(columns, matrix)
        val grid = resolve(s, "columns")
        // 行は seq の順（無い行は後ろ）、列は親の seq の順 → 文書の中の順（見出しは要素のタイトル）
        assertEquals(listOf("GRP-B", "GRP-C", "GRP-A", "GRP-D"), grid.rows.map { it.id })
        assertEquals(listOf("r", "s", "p", "q", "t"), grid.rows.first().cells.map { it.column.label })
        // クロス集計の行: seq の大きい順（無い行は後ろ）。合計の行は最後
        assertEquals(listOf("GRP-A", "GRP-C", "GRP-B", "GRP-D", VirtualViews.TOTAL_LABEL), resolve(s, "matrix").rows.map { it.id })
    }

    @Test
    fun `変換の view の行の順も 同じソートキーの順になる`() {
        val s = session(
            view("by-parent", "[{ of: g, path: seq }, { schemaId: group }]"),
            extra = mapOf(
                ".yde/schemas/out.yaml" to "id: out\nmatch: 'out/*.yaml'\nroot: {type: object, fields: [{key: ids, type: array, item: {type: string}}]}\n",
                ".yde/transforms/ids.yaml" to "id: ids\noutput: out/ids.yaml\ninput: {rows: {${d}view: by-parent}}\nbuild: {ids: {${d}each: rows, ${d}build: {${d}copy: id}}}\n",
            ),
        )
        val plan = Generators.plan(s)
        assertEquals(emptyList(), plan.errors)
        val text = plan.outputs.single().text
        assertEquals(listOf("ITM-B1", "ITM-C1", "ITM-A2", "ITM-A1", "ITM-D1"), Regex("ITM-\\w+").findAll(text).map { it.value }.toList(), text)
        assertEquals(resolve(s, "by-parent").rows.map { it.id }, Regex("ITM-\\w+").findAll(text).map { it.value }.toList())
    }
}
