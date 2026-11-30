package dev.toros.yde.app.core

import dev.toros.yde.workspace.FileSystemDocumentStore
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
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * 項目（FLD-）へのオーバーライドを、エンティティのレコード（design/basic/final/entities.yaml）へ直接適用することを確かめる。
 * 変換定義は basic-entities の 1 本（規則ライブラリ basic-values）で、業務モデルと人が書く入力を直接読む。
 * 型（TYP-）の制約と、項目の型の変更は、オーバーライドでは受け付けない（業務モデルを直す。ADR-0042）。
 */
class TodosFieldCorrectionsTest {
    private val sample = Path.of("samples/todos-sysdev")
    private fun rows(m: Map<*, *>, key: String) = (m[key] as List<*>).map { it as Map<*, *> }
    private fun raw(text: String) = YamlIO.parseToRaw(text) as Map<*, *>
    // --- 古い多段のパイプライン（basic-derived 〜 basic-field-model）。レコードはこれを読まない。パイプラインを削除するときに、store・result・fields と下のテスト 1 件も削除する ---
    private fun store(changes: String = "[]", explicit: Boolean = false, extra: Boolean = false): InMemoryDocumentStore {
        val files = sample.resolve(".yde/schemas/business").listDirectoryEntries("*.yaml").sorted().associate { file ->
            val source = Files.readString(file)
            val text = if (explicit && file.fileName.toString() == "common.yaml")
                source.replace("        type: 一行の文\n        role: title", "        type: 一行の文\n        maxLength: 100\n        role: title") else source
            ".yde/schemas/business/${file.fileName}" to text
        }.toMutableMap()
        for (name in listOf("basic-design-values", "basic-derived-model", "basic-derived", "basic-design-contract", "basic-targets", "basic-descriptions", "basic-type-changes", "basic-type-model", "basic-field-uses", "basic-field-changes", "basic-field-model")) {
            val path = TodosSysdevFiles.definition(sample, "schemas", name)
            files[path] = Files.readString(sample.resolve(path))
        }
        for (name in listOf("basic-derived", "basic-targets", "basic-descriptions", "basic-type-changes", "basic-type-model", "basic-field-uses", "basic-field-changes", "basic-field-model")) {
            val path = TodosSysdevFiles.definition(sample, "transforms", name)
            files[path] = Files.readString(sample.resolve(path))
        }
        for (name in listOf("basic-derived-input", "basic-targets-input", "basic-description-corrections-input", "basic-type-changes-input", "basic-type-model-input", "basic-field-uses-input", "basic-field-changes-input")) {
            val path = TodosSysdevFiles.definition(sample, "views", name)
            files[path] = Files.readString(sample.resolve(path))
        }
        files[".yde/schemas/design/basic/basic-corrections.yaml"] = "id: basic-corrections\nmatch: design/basic/inputs/entities/corrections*.yaml\nroot: {type: basic-design-contract#オーバーライドと指定一覧}\n"
        files[".yde/workspace.yaml"] = "ledger: [design]\nscopes: [{id: business, include: ['schemas/business/**']}]\n"
        files["design/basic/inputs/entities/corrections.yaml"] = Files.readString(sample.resolve("design/basic/inputs/entities/corrections.yaml"))
        files["design/basic/inputs/entities/corrections-test.yaml"] = "corrections: $changes\n"
        if (extra) files[".yde/schemas/business/extra.yaml"] = extraSchema
        return InMemoryDocumentStore(files).also { assertEquals(emptyList(), WorkspaceReader.load(it).schemaErrors) }
    }
    private fun result(store: InMemoryDocumentStore): Map<*, *> {
        val plan = Generators.plan(WorkspaceSession(store))
        assertEquals(emptyList(), plan.errors)
        return raw(plan.outputs.single { it.generator == "basic-field-model" }.text)
    }
    private fun fields(model: Map<*, *>, entity: String) = rows(rows(model, "entities").single { it["id"] == entity }, "aspects").flatMap { rows(it, "fields") }
    private fun field(model: Map<*, *>, entity: String, key: String) = fields(model, entity).first { it["key"] == key }

    @Test
    fun `個別指定の場所を用意しても承認した説明以外の項目の値は変わらない`() {
        val plan = Generators.plan(WorkspaceSession(store()))
        assertEquals(emptyList(), plan.errors)
        val before = raw(plan.outputs.single { it.generator == "basic-type-model" }.text)["model"] as Map<*, *>
        val after = raw(plan.outputs.single { it.generator == "basic-field-model" }.text)["model"] as Map<*, *>
        fun values(value: Any?): Any? = when (value) {
            is Map<*, *> -> value.filterKeys { it != "declarations" }.mapValues { (_, v) -> values(v) }
            is List<*> -> value.map(::values)
            else -> value
        }
        for (entity in listOf("todo", "todo-task", "category", "tag")) {
            val expected = fields(before, entity).map { f ->
                if (entity == "todo" && f["key"] == "id") f + ("description" to "TODO を識別する番号。一覧と個票で共通に使い、個票のファイル名にも使います（例：TODO-001）。") else f
            }
            assertEquals(values(expected), values(fields(after, entity)), entity)
        }
    }

    // --- 項目へのオーバーライドを、レコードへ直接適用する（basic-entities） ---
    private fun copy(extra: Boolean = false, block: (Path) -> Unit) {
        val dir = Files.createTempDirectory("field-corrections")
        try {
            TodosSysdevFiles.copy(sample, dir)
            // 業務モデルに、試験用のエンティティ型（共有の型・配列・マップ・選択肢の中の項目を持つ）を追加する（コピーの中だけ）
            if (extra) Files.writeString(dir.resolve(".yde/schemas/business/extra.yaml"), extraSchema + "\n")
            block(dir)
        } finally { dir.toFile().deleteRecursively() }
    }
    private fun plan(dir: Path, corrections: String) = run {
        Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), "corrections: $corrections\n")
        Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-entities"))
    }
    /** 作るエンティティのレコードの中の、すべての項目（FLD-。ネストした項目も）を ID で取得する。 */
    private fun records(plan: dev.toros.yde.workspace.GenerationPlan): Map<String, Map<*, *>> {
        assertEquals(emptyList(), plan.errors)
        val found = LinkedHashMap<String, Map<*, *>>()
        fun walk(node: Any?) {
            when (node) {
                is Map<*, *> -> {
                    (node["id"] as? String)?.let { found[it] = node }
                    node.forEach { (key, value) -> if (key != "origins") walk(value) }
                }
                is List<*> -> node.forEach(::walk)
            }
        }
        walk(raw(plan.outputs.single { it.generator == "basic-entities" }.text))
        return found
    }
    private fun records(dir: Path, corrections: String) = records(plan(dir, corrections))
    private fun corrections(record: Map<*, *>) = rows(record, "origins").filter { it["kind"] == "correction" }.map { it["source"] }

    @Test
    fun `項目の値の制約と名称と説明のオーバーライドは レコードへ直接適用し ほかの項目と型は変えない`() = copy { dir ->
        val plan = plan(dir, "[{id: COR-201, target: FLD-todo.title, set: {maxLength: 60, label: 件名, description: 件名を 1 行で書きます。}, reason: 個別}, " +
            "{id: COR-202, target: FLD-category.name, set: {minLength: 2, pattern: '^[a-z].*'}, reason: 形を狭める}, " +
            "{id: COR-203, target: FLD-todo.tags, set: {unique: false}, reason: 重複を許す}, " +
            "{id: COR-204, target: FLD-todo-task.title, set: {required: false}, reason: 任意にする}]")
        val records = records(plan)
        // 型のレコードは、項目へのオーバーライドで変わらない
        assertTrue(plan.updated.none { it.value == "design/basic/final/types.yaml" }, plan.updated.toString())
        val title = records.getValue("FLD-todo.title")
        assertEquals(60, title["maxLength"])
        assertEquals("件名", title["label"])
        assertEquals("件名を 1 行で書きます。", title["description"])
        assertEquals("TYP-common.一行の文", title["type"], "型への参照は変わらない")
        assertEquals("present", (title["attributeStates"] as Map<*, *>)["maxLength"])
        assertEquals(listOf("COR-201"), corrections(title))
        // 業務モデルの宣言（明記と継承）は、オーバーライドの前の値のまま根拠に残る
        assertTrue(rows(title, "origins").any { it["kind"] == "inherited" && (it["value"] as Map<*, *>)["maxLength"] == 100 })
        // 同じ型を使うほかの項目は変わらない
        assertEquals(100, records.getValue("FLD-todo-task.title")["maxLength"])
        assertEquals(false, records.getValue("FLD-todo-task.title")["required"])
        // 新しい制約は決まった位置に入り、形（pattern）は型の形に追加する（型の形は外せない）
        val name = records.getValue("FLD-category.name")
        assertEquals(2, name["minLength"])
        assertEquals(100, name["maxLength"])
        assertEquals(listOf("^[^\\r\\n]*\$", "^[a-z].*"), name["pattern"])
        assertEquals("present", (name["attributeStates"] as Map<*, *>)["minLength"])
        assertTrue(name.keys.toList().let { it.indexOf("minLength") < it.indexOf("maxLength") && it.indexOf("maxLength") < it.indexOf("attributeStates") }, name.keys.toString())
        // unique を false にすると、指定が外れる（業務モデルで指定が無いときと同じ形）
        val tags = records.getValue("FLD-todo.tags")
        assertFalse(tags.containsKey("unique"))
        assertEquals("unconstrained", (tags["attributeStates"] as Map<*, *>)["unique"])
        assertEquals(listOf("COR-203"), corrections(tags))
    }

    @Test
    fun `共有型を使う項目の片方と 配列とマップと選択肢の中の項目だけをオーバーライドできる`() = copy(extra = true) { dir ->
        val records = records(dir, "[{id: COR-201, target: FLD-extra.left.note, set: {maxLength: 60}, reason: 左}, " +
            "{id: COR-202, target: FLD-extra.nested.item.value.note, set: {maxLength: 50}, reason: ネスト}, " +
            "{id: COR-203, target: FLD-extra.inline.cases.a.note, set: {maxLength: 70}, reason: 選択肢}, " +
            "{id: COR-204, target: FLD-extra.inherited.cases.a.choiceNote, set: {maxLength: 40}, reason: 型から継承した選択肢}, " +
            "{id: COR-205, target: FLD-extra.panel.mode.cases.a.panelNote, set: {maxLength: 30}, reason: 親の型から継承した選択肢}]")
        assertEquals(60, records.getValue("FLD-extra.left.note")["maxLength"])
        assertEquals(100, records.getValue("FLD-extra.right.note")["maxLength"], "同じ型を使う別の項目は変わらない")
        assertEquals(50, records.getValue("FLD-extra.nested.item.value.note")["maxLength"])
        assertEquals(70, records.getValue("FLD-extra.inline.cases.a.note")["maxLength"])
        // 型から継承した選択肢の中の項目も、レコードには 1 件ずつあるので、直接オーバーライドできる（古いパイプラインでは未反映として残っていた）
        assertEquals(40, records.getValue("FLD-extra.inherited.cases.a.choiceNote")["maxLength"])
        assertEquals(30, records.getValue("FLD-extra.panel.mode.cases.a.panelNote")["maxLength"])
        assertEquals(listOf("COR-202"), corrections(records.getValue("FLD-extra.nested.item.value.note")))
    }

    @Test
    fun `偽と零と空文字と空配列のオーバーライドを 初期値として保持する`() = copy(extra = true) { dir ->
        val records = records(dir, "[{id: COR-200, target: FLD-extra.flag, set: {default: false}, reason: 偽}, {id: COR-201, target: FLD-extra.qty, set: {default: 0}, reason: 零}, " +
            "{id: COR-202, target: FLD-extra.blank, set: {default: ''}, reason: 空文字}, {id: COR-203, target: FLD-extra.list, set: {default: []}, reason: 空配列}]")
        for ((key, value) in mapOf("flag" to false, "qty" to 0, "blank" to "", "list" to emptyList<Any>())) {
            val record = records.getValue("FLD-extra.$key")
            assertTrue(record.containsKey("default"), key)
            assertEquals(value, record["default"], key)
            assertEquals("present", (record["attributeStates"] as Map<*, *>)["default"], key)
        }
    }

    @Test
    fun `型の中の項目と型の変更と緩める指定と競合と消えた対象では 原因の分かるエラーで止まる`() = copy(extra = true) { dir ->
        val inputs = listOf(
            "[{id: COR-200, target: FLD-extra.part.note, set: {maxLength: 80}, reason: 型の中の項目}]" to listOf("basic-types", "COR-200", "FLD-extra.part.note", "型の中の項目は、型の定義の一部です"),
            "[{id: COR-200, target: FLD-todo.title, set: {type: TYP-common.文章}, reason: 型の変更}]" to listOf("basic-document-input-gate", "COR-200", "項目の型（参照先・基底の種類・選択肢）の変更は", "業務モデル"),
            "[{id: COR-200, target: FLD-todo.status, set: {values: [OPEN]}, reason: 選択肢の変更}]" to listOf("basic-document-input-gate", "COR-200", "項目の型（参照先・基底の種類・選択肢）の変更は"),
            "[{id: COR-200, target: FLD-extra.left.note, set: {maxLength: 150}, reason: 型より広い}]" to listOf("basic-entities", "COR-200", "FLD-extra.left.note", "業務モデルの maxLength: 100 より緩い"),
            "[{id: COR-200, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: COR-201, target: FLD-todo.title, set: {maxLength: 80}, reason: B}]" to listOf("basic-entities", "「FLD-todo.title」の maxLength に異なる個別指定"),
            "[{id: COR-200, target: FLD-extra.gone, set: {maxLength: 60}, reason: 消えた対象}]" to listOf("basic-entities", "変更対象「FLD-extra.gone」"),
            "[{id: COR-200, target: FLD-todo.title, set: {multiline: true}, reason: 未対応の属性}]" to listOf("basic-document-input-gate", "COR-200", "未対応の属性"),
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes)
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$changes: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator == "basic-entities" }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
    }

    private val extraSchema = """
        id: extra
        kind: document
        match: extra/*.yaml
        entity: {type: extra, defines: true}
        definitions:
          part:
            type: object
            fields:
              - {key: note, type: common#一行の文}
              - {key: next, type: array, item: {type: part}}
          choice:
            type: enum
            values: [a, b]
            cases: {a: [{key: choiceNote, type: common#一行の文}]}
          panelType:
            type: object
            fields:
              - {key: mode, type: enum, values: [a, b], cases: {a: [{key: panelNote, type: common#一行の文}]}}
        root:
          type: object
          fields:
            - {key: id, type: id}
            - {key: left, type: part}
            - {key: right, type: part}
            - {key: nested, type: array, item: {type: map, value: {type: object, fields: [{key: note, type: common#一行の文}]}}}
            - {key: inline, type: enum, values: [a, b], cases: {a: [{key: note, type: common#一行の文}]}}
            - {key: inherited, type: choice}
            - {key: panel, type: panelType}
            - {key: flag, type: boolean, default: true}
            - {key: qty, type: int, default: 5}
            - {key: blank, type: string, default: x}
            - {key: list, type: array, item: {type: string}, default: [x]}
    """.trimIndent()
}
