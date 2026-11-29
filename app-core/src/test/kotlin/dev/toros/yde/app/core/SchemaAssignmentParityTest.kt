package dev.toros.yde.app.core

import dev.toros.yde.workspace.WorkspaceReader
import dev.toros.yde.yaml.model.DocumentId
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * 文書へのスキーマの割り当ては、カーネルの規則（WorkspaceReader.assignSchema）の 1 つで決まる。
 * 同じワークスペースで、アプリの窓口（Workspace.schemaFor。ディスクの内容）とセッションの割り当て（schemaId）が一致することを固定する。
 * transforms ゾーンの文書だけが中身の kind を見て、規則ライブラリ（kind: library）のメタスキーマに振り分けられる。
 */
class SchemaAssignmentParityTest {
    private lateinit var ws: Path

    private val transformId = WorkspaceReader.TRANSFORM_SCHEMA_ID
    private val libraryId = WorkspaceReader.RULE_LIBRARY_SCHEMA_ID

    private companion object {
        const val CONFIG = ".yde/workspace.yaml"
    }

    /** 定義のゾーン（transforms・reports・stages・views・schemas）と構成ファイルと台帳の文書。kind: library は、transforms ゾーンの外にも書く。 */
    private val documents = mapOf(
        ".yde/workspace.yaml" to "ledger: [tasks, notes]\n",
        ".yde/schemas/task.yaml" to "id: task\nmatch: \"tasks/*.yaml\"\nentity: { type: task, defines: true }\nroot: { type: object, fields: [{ key: id, type: id, required: true }] }\n",
        ".yde/schemas/shared.yaml" to "id: shared\nkind: library\ndefinitions: { 名前: { type: string } }\n",
        ".yde/schemas/relations.yaml" to "id: rel\nkind: relations\nrelations:\n  - { name: uses, label: 利用する }\n",
        ".yde/transforms/specs.yaml" to "id: specs\nuses: [rules]\noutput: design/specs.yaml\nbuild: { value: 1 }\n",
        ".yde/transforms/explicit.yaml" to "kind: transform\nid: explicit\noutput: design/explicit.yaml\nbuild: { value: 1 }\n",
        ".yde/transforms/lib/rules.yaml" to "kind: library\nid: rules\nrules: [{ id: one, build: 1 }]\n",
        ".yde/reports/list.yaml" to "kind: library\nid: list\n",
        ".yde/stages/basic/rule.yaml" to "kind: library\nid: rule\n",
        ".yde/views/tasks.yaml" to "kind: library\nid: tasks\n",
        "tasks/t1.yaml" to "kind: library\nid: t1\n",
        "notes/n1.yaml" to "kind: library\nid: n1\n",
    )

    @BeforeTest
    fun setup() {
        ws = createTempDirectory("yde-schema-assignment")
        documents.forEach { (rel, text) -> write(rel, text) }
    }

    @AfterTest
    fun cleanup() {
        Files.walk(ws).use { it.sorted(Comparator.reverseOrder()).forEach(Files::delete) }
    }

    private fun write(rel: String, text: String) {
        val file = ws.resolve(rel)
        Files.createDirectories(file.parent)
        Files.writeString(file, text)
    }

    /** 文書ごとの割り当て（アプリの窓口とセッションが一致することを確かめてから返す）。 */
    private fun assigned(): Map<String, String?> {
        val workspace = Workspace.open(ws)
        assertEquals(emptyList(), workspace.schemaErrors)
        val session = workspace.mirror.snapshot.documents
        return documents.keys.associateWith { rel ->
            val id = DocumentId(rel)
            val viaApp = workspace.schemaFor(id)?.id
            // 構成ファイルはセッションの文書の集合に入らない（アプリの窓口の結果だけを見る）
            if (rel != CONFIG) assertEquals(session.getValue(id).schemaId, viaApp, "アプリの窓口とセッションの割り当てが一致する: $rel")
            viaApp
        }
    }

    @Test
    fun `組込みのメタスキーマだけのとき アプリの窓口とセッションの割り当てが一致する`() {
        val assigned = assigned()
        assertEquals(transformId, assigned[".yde/transforms/specs.yaml"])
        assertEquals(transformId, assigned[".yde/transforms/explicit.yaml"])
        assertEquals(libraryId, assigned[".yde/transforms/lib/rules.yaml"])
        assertEquals("builtin-report", assigned[".yde/reports/list.yaml"])
        assertEquals("builtin-stage", assigned[".yde/stages/basic/rule.yaml"])
        assertEquals(WorkspaceReader.META_SCHEMA_ID, assigned[".yde/schemas/task.yaml"])
        assertEquals(WorkspaceReader.META_SCHEMA_ID, assigned[".yde/schemas/shared.yaml"])
        assertEquals(WorkspaceReader.RELATIONS_SCHEMA_ID, assigned[".yde/schemas/relations.yaml"])
        assertEquals(WorkspaceReader.WORKSPACE_SCHEMA_ID, assigned[".yde/workspace.yaml"])
        assertEquals("task", assigned["tasks/t1.yaml"])
        assertNull(assigned["notes/n1.yaml"])
    }

    @Test
    fun `規則ライブラリのメタスキーマの match を広げても transforms ゾーンの外の文書には適用しない`() {
        write(".yde/schemas/library-meta.yaml", "id: $libraryId\nmatch: \"**/*.yaml\"\nroot: { type: object, unknownFields: error, fields: [{ key: id, type: id }] }\n")
        val assigned = assigned()
        assertNull(assigned["notes/n1.yaml"], "kind: library と書いても、transforms ゾーンの外では規則ライブラリにならない")
        assertEquals("task", assigned["tasks/t1.yaml"])
        assertEquals("builtin-report", assigned[".yde/reports/list.yaml"])
        assertEquals(libraryId, assigned[".yde/transforms/lib/rules.yaml"])
        assertEquals(transformId, assigned[".yde/transforms/specs.yaml"])
        // カーネルの検証（workspace validate）とアプリの検証（validate）のどちらも、この文書に規則ライブラリのメタスキーマの指摘を出さない
        assertEquals(emptyList(), Workspace.open(ws).validate("notes/n1.yaml").map { it.message })
    }

    @Test
    fun `生成の定義と規則ライブラリの両方のメタスキーマの match を広げても transforms ゾーンの外では kind を見ない`() {
        write(".yde/schemas/library-meta.yaml", "id: $libraryId\nmatch: \"**/*.yaml\"\nroot: { type: object, fields: [{ key: id, type: id }] }\n")
        write(".yde/schemas/transform-meta.yaml", "id: $transformId\nmatch: \"**/*.yaml\"\nroot: { type: object, fields: [{ key: id, type: id }] }\n")
        val assigned = assigned()
        assertEquals(transformId, assigned["notes/n1.yaml"])
        assertEquals(libraryId, assigned[".yde/transforms/lib/rules.yaml"])
        assertEquals(transformId, assigned[".yde/transforms/specs.yaml"])
    }

    @Test
    fun `利用者のスキーマが先に合えば 生成の定義も規則ライブラリも そのスキーマになる`() {
        write(".yde/schemas/anything.yaml", "id: anything\nmatch: \"**/*.yaml\"\nroot: { type: object, fields: [{ key: id, type: id }] }\n")
        val assigned = assigned()
        assertEquals("anything", assigned[".yde/transforms/specs.yaml"])
        assertEquals("anything", assigned[".yde/transforms/explicit.yaml"])
        assertEquals("anything", assigned[".yde/transforms/lib/rules.yaml"])
        assertEquals("anything", assigned["notes/n1.yaml"])
        // schemas ゾーンと構成ファイルには、一般のスキーマの match は及ばない
        assertEquals(WorkspaceReader.META_SCHEMA_ID, assigned[".yde/schemas/task.yaml"])
        assertEquals(WorkspaceReader.WORKSPACE_SCHEMA_ID, assigned[".yde/workspace.yaml"])
    }
}
