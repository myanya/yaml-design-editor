package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath

private val PATH_SEGMENT = Regex("""\[(\d+)\]|([^.\[\]]+)""")

/**
 * 定義の読み込みエラーの文面に書かれた場所（`rules[0].with`・`order[0].of`）を、文書の中の場所にする。
 * 文書の中にある所まで（途中で無くなれば、そこまで。先頭から無ければルート）。生成の定義とビュー定義の読み込みエラーの指摘の場所に使う。
 */
internal fun writtenPathIn(written: String, root: YNode?): YPath {
    val path = mutableListOf<Any>()
    var node = root
    for (segment in PATH_SEGMENT.findAll(written)) {
        val step: Any = segment.groupValues[1].toIntOrNull() ?: segment.groupValues[2]
        node = when {
            node is YNode.Map && step is String -> node.entries[step]
            node is YNode.Seq && step is Int -> node.items.getOrNull(step)
            else -> null
        } ?: break
        path += step
    }
    return path
}
