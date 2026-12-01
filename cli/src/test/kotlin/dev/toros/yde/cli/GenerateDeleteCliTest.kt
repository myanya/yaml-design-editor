package dev.toros.yde.cli

import java.nio.file.Files
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 生成（generate）が文書を削除する計画の、CLI での適用。
 * 削除する文書は適用後には存在しないので、その文書の中の参照切れでは止めず、`--allow-errors` なしで書ける。
 * 残る文書が、削除する文書の ID を参照しているときは、その文書の検証エラーで止める。
 */
class GenerateDeleteCliTest {
    private val d = "$"
    private val root = Files.createTempDirectory("generate-delete-cli")
    @AfterTest fun cleanup() { root.toFile().deleteRecursively() }

    private fun write(path: String, text: String) {
        val file = root.resolve(path)
        Files.createDirectories(file.parent)
        Files.writeString(file, text.trimIndent() + "\n")
    }

    private fun task(actions: String) = """
        id: task
        match: "tasks/*.yaml"
        entity: { type: task, defines: true }
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: memo, type: string }
        actions:
    """.trimIndent() + "\n" + actions.trimIndent().prependIndent("  ")

    private val note = "- { id: note-task, label: メモを書く, target: { entity: task }, do: [{ set: { path: memo, value: x, of: self } }] }"
    private val clear = "- { id: clear-task, label: メモを消す, target: { entity: task }, do: [{ delete: { path: memo, of: self } }] }"

    @Test
    fun `削除する文書の参照切れでは止めず 残る文書からの参照切れでは止める`() {
        write(".yde/workspace.yaml", "ledger: [tasks, design]")
        write(".yde/schemas/task.yaml", task("$note\n$clear"))
        write(".yde/schemas/list.yaml", "id: list\nmatch: 'design/list.yaml'\nroot: {type: object, fields: [{key: specs, type: array, item: {type: object, fields: [{key: id, type: id}]}}]}")
        write(".yde/schemas/usage.yaml", "id: usage\nmatch: 'design/usages/*.yaml'\nroot: {type: object, fields: [{key: id, type: id}, {key: spec, type: ref}]}")
        write(".yde/schemas/memo.yaml", "id: memo\nmatch: 'design/memos/*.yaml'\nroot: {type: object, fields: [{key: id, type: id}, {key: usage, type: ref}]}")
        write(".yde/transforms/specs.yaml", "id: specs\nname: 操作の一覧\noutput: design/list.yaml\nbuild:\n  specs:\n    ${d}each: actions\n    ${d}build: { id: { ${d}format: 'SPEC-{id}' } }")
        write(".yde/transforms/usages.yaml", "id: usages\nname: 操作ごとの文書\neach: actions\noutput: 'design/usages/{id}.yaml'\nbuild: { id: { ${d}format: 'USE-{id}' }, spec: { ${d}format: 'SPEC-{id}' } }")
        val created = runCli(arrayOf("generate", root.toString(), "--apply"))
        assertTrue("applied: true" in created && "issues: []" in created, created)
        assertTrue(Files.exists(root.resolve("design/usages/clear-task.yaml")))

        // 残る文書が、削除する文書の ID を参照している間は、その文書の検証エラーで書かない
        write(".yde/schemas/task.yaml", task(note))
        write("design/memos/broken.yaml", "id: MEMO-broken\nusage: USE-clear-task")
        val stopped = runCli(arrayOf("generate", root.toString(), "--apply"))
        assertTrue("applied: false" in stopped && "適用後の状態に検証エラーがあるので書きません" in stopped, stopped)
        assertTrue("file: design/memos/broken.yaml" in stopped && "USE-clear-task" in stopped, stopped)
        assertFalse("file: design/usages/clear-task.yaml" in stopped, stopped)
        assertTrue(Files.exists(root.resolve("design/usages/clear-task.yaml")))

        // 参照を無くせば、削除する文書の中の参照切れ（一覧から消える SPEC-clear-task）では止まらず、--allow-errors なしで書ける
        Files.delete(root.resolve("design/memos/broken.yaml"))
        val removed = runCli(arrayOf("generate", root.toString(), "--apply"))
        assertTrue("applied: true" in removed && "issues: []" in removed, removed)
        assertTrue("- design/usages/clear-task.yaml" in removed.substringAfter("deleted:").substringBefore("unchanged:"), removed)
        assertFalse(Files.exists(root.resolve("design/usages/clear-task.yaml")))
        assertTrue("upToDate: true" in runCli(arrayOf("generate", root.toString(), "--check")))
    }
}
