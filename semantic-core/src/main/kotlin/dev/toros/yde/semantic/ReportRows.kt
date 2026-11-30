package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.Template
import dev.toros.yde.yaml.model.YNode

/**
 * レポートの `$view`（R30-04）: 解決したビューの行を項にする。
 * 行＝`{id, title, key, cells: [{column, value}], values: {列の見出し: 値}}`。cells は列の順（同じ見出しが 2 つあってもそのまま）、
 * values は見出しで引く（同じ見出しは最初の列）。値は解決したセルの項そのもの（数は数、無いセルは落とす）。
 * 行のキーは `Template.ViewRows.ROW_KEYS`（`$where` の比較値の検査が同じ定数を見る。キーを増やすときは定数に追加する）。
 */
object ReportRows {
    fun node(rows: List<VirtualRow>): YNode.Seq = YNode.Seq(rows.mapTo(mutableListOf<YNode>()) { row ->
        val cells = YNode.Seq(row.cells.mapTo(mutableListOf<YNode>()) { c ->
            val m = LinkedHashMap<String, YNode>()
            m["column"] = YNode.Scalar(c.column.label)
            c.value?.let { m["value"] = it }
            YNode.Map(m)
        })
        val values = LinkedHashMap<String, YNode>()
        row.cells.forEach { c -> c.value?.let { v -> if (c.column.label !in values) values[c.column.label] = v } }
        val m = LinkedHashMap<String, YNode>()
        m[Template.ViewRows.ROW_ID] = YNode.Scalar(row.id)
        row.title?.let { m[Template.ViewRows.ROW_TITLE] = YNode.Scalar(it) }
        m[Template.ViewRows.ROW_KEY] = YNode.Scalar(row.key)
        m[Template.ViewRows.ROW_CELLS] = cells
        m[Template.ViewRows.ROW_VALUES] = YNode.Map(values)
        YNode.Map(m)
    })
}
