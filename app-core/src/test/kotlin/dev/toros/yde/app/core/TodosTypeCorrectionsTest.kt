package dev.toros.yde.app.core

import dev.toros.yde.workspace.BusinessModel
import dev.toros.yde.workspace.Generators
import dev.toros.yde.workspace.InMemoryDocumentStore
import dev.toros.yde.workspace.WorkspaceReader
import dev.toros.yde.workspace.WorkspaceSession
import dev.toros.yde.yaml.YamlIO
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.listDirectoryEntries
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * 古い多段のパイプライン（basic-derived → basic-targets → basic-type-changes → basic-type-model）が、オーバーライドが無いときに業務モデルを変えないことを検証する。
 * 型（TYP-）の制約へのオーバーライドは受け付けなくなったので（業務モデルを直す。ADR-0042）、型へのオーバーライドを検証していたテストは削除した。
 * 型・区分・エンティティのレコードは、このパイプラインを読まない（`TodosEntityFoundationTest`・`TodosFieldCorrectionsTest`）。パイプラインを削除するときに、このテストも削除する。
 */
class TodosTypeCorrectionsTest {
    private val sample = Path.of("samples/todos-sysdev")
    private fun raw(text: String) = YamlIO.parseToRaw(text) as Map<*, *>
    private fun rows(m: Map<*, *>, key: String) = (m[key] as List<*>).map { it as Map<*, *> }

    private fun store(corrections: String = "[]", explicit: Boolean = false, extra: String? = null): InMemoryDocumentStore {
        val files = sample.resolve(".yde/schemas/business").listDirectoryEntries("*.yaml").sorted()
            .associate { file ->
                val source = Files.readString(file)
                val text = if (explicit && file.fileName.toString() == "common.yaml")
                    source.replace("        type: 一行の文\n        role: title", "        type: 一行の文\n        maxLength: 100\n        role: title") else source
                ".yde/schemas/business/${file.fileName}" to text
            }.toMutableMap()
        for (name in listOf("basic-design-values", "basic-derived-model", "basic-derived", "basic-design-contract", "basic-targets", "basic-type-changes", "basic-type-model")) {
            val path = TodosSysdevFiles.definition(sample, "schemas", name)
            files[path] = Files.readString(sample.resolve(path))
        }
        for (name in listOf("basic-derived", "basic-targets", "basic-type-changes", "basic-type-model")) {
            val path = TodosSysdevFiles.definition(sample, "transforms", name)
            files[path] = Files.readString(sample.resolve(path))
        }
        for (name in listOf("basic-derived-input", "basic-targets-input", "basic-description-corrections-input", "basic-type-changes-input")) {
            val path = TodosSysdevFiles.definition(sample, "views", name)
            files[path] = Files.readString(sample.resolve(path))
        }
        files[".yde/schemas/design/basic/basic-corrections.yaml"] = "id: basic-corrections\nmatch: design/basic/inputs/entities/corrections.yaml\nroot: {type: basic-design-contract#オーバーライドと指定一覧}\n"
        files[".yde/workspace.yaml"] = "ledger: [design]\nscopes: [{id: business, include: ['schemas/business/**']}]\n"
        files["design/basic/inputs/entities/corrections.yaml"] = "corrections: $corrections\n"
        if (extra != null) files[".yde/schemas/business/extra.yaml"] = extra
        return InMemoryDocumentStore(files).also { assertEquals(emptyList(), WorkspaceReader.load(it).schemaErrors) }
    }

    private fun resolved(store: InMemoryDocumentStore): Map<*, *> {
        val plan = Generators.plan(WorkspaceSession(store))
        assertEquals(emptyList(), plan.errors)
        return raw(plan.outputs.single { it.generator == "basic-type-model" }.text)
    }

    private fun normalize(value: Any?, documents: Map<String, String>): Any? = when (value) {
        is Map<*, *> -> value.mapValues { normalize(it.value, documents) }
        is List<*> -> value.map { normalize(it, documents) }
        is String -> documents[value] ?: value
        else -> value
    }

    @Test
    fun `オーバーライドがなければ操作や関係と原文を含む全モデルが仮の文書座標以外は一致する`() {
        val input = store()
        val original = YamlIO.toAny(BusinessModel.of(WorkspaceReader.load(input), "business")) as Map<*, *>
        val documents = rows(original, "schemas").mapIndexed { i, s -> s["document"].toString() to ".yde/schemas/input/$i.yaml" }.toMap()
        assertEquals(normalize(original, documents), resolved(input)["model"])
    }
}
