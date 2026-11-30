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
 * 項目（FLD-）へのオーバーライドを、エンティティのレコード（design/basic/final/entities.yaml）へ直接適用することを検証する。
 * 変換定義は basic-entities の 1 本（規則ライブラリ basic-values）で、業務モデルと人が書く入力を直接読む。
 * 型（TYP-）の制約と、項目の型の変更は、オーバーライドでは受け付けない（業務モデルを直す。ADR-0042）。
 * 値の制約のオーバーライドの誤り（業務モデルより緩い値・基底の種類に合わない属性・逆転した範囲・読めない正規表現・読めない書式）は、basic-entities の検査（checks）が止める。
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
    private fun plan(dir: Path, corrections: String, target: String = "basic-entities") = run {
        Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), "corrections: $corrections\n")
        Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf(target))
    }
    /** 古い多段のパイプライン（次のステップで削除する 10 本）を、コピーから削除する。削除しても、入力エラーで止まることを検証するために使う。 */
    private fun dropStagedPipeline(dir: Path) {
        for (name in listOf("basic-derived", "basic-targets", "basic-descriptions", "basic-type-changes", "basic-type-model", "basic-field-uses",
            "basic-field-changes", "basic-field-model", "basic-entity-candidates", "basic-type-candidates")) {
            Files.delete(dir.resolve(TodosSysdevFiles.definition(dir, "transforms", name)))
        }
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
            "[{id: COR-200, target: FLD-extra.code, set: {minLength: 2}, reason: 短くする}]" to listOf("basic-entities", "COR-200", "FLD-extra.code の minLength: 2", "業務モデルの minLength: 3 より緩い", "いまより大きい値にする"),
            "[{id: COR-200, target: FLD-extra.count, set: {min: 0}, reason: 下限を下げる}]" to listOf("basic-entities", "COR-200", "FLD-extra.count の min: 0", "業務モデルの min: 1 より緩い", "いまより大きい値にする"),
            "[{id: COR-200, target: FLD-extra.count, set: {max: 20}, reason: 上限を上げる}]" to listOf("basic-entities", "COR-200", "FLD-extra.count の max: 20", "業務モデルの max: 10 より緩い", "いまより小さい値にする"),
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
        // 文面を指定して止めるエラー（$fail）は「定義 ID: 文面」だけで、検証（$validate）の前置きと、条件の説明の後置きは付かない
        assertEquals(
            listOf("basic-entities: オーバーライド COR-200（対象 FLD-extra.left.note の maxLength: 150）は、業務モデルの maxLength: 100 より緩いため、受け付けません。" +
                "文字数と数の範囲（minLength・maxLength・min・max）は、オーバーライドでは狭めるだけです（いまより小さい値にする）。緩めるときは、業務モデル（.yde/schemas/business）を直します"),
            plan(dir, "[{id: COR-200, target: FLD-extra.left.note, set: {maxLength: 150}, reason: 型より広い}]").errors,
        )
        assertEquals(
            listOf("basic-types: オーバーライド COR-200（対象 FLD-extra.part.note）は受け付けません。型の中の項目は、型の定義の一部です。" +
                "型の制約は、オーバーライドではなく、業務モデル（.yde/schemas/business）を直します。エンティティの項目だけを変えるときは、その項目（FLD-<エンティティ>.…）を対象にします"),
            plan(dir, "[{id: COR-200, target: FLD-extra.part.note, set: {maxLength: 80}, reason: 型の中の項目}]").errors.filter { "依存先の生成が成功していません" !in it },
        )
    }

    @Test
    fun `基底の種類に合わない属性と逆転した範囲と読めない正規表現は 古い段を削除した部分生成でも止まる`() = copy { dir ->
        // 古いパイプラインでは、スキーマの解決（basic-field-model の $schemaModel）が止めていた入力。basic-entities の検査（checks）が止めるので、
        // 古いパイプラインを削除しても、確定の後の検証（basic-final）を通らない部分生成（detail-tables）でも止まる
        dropStagedPipeline(dir)
        val inputs = listOf(
            "[{id: COR-200, target: FLD-todo.due_on, set: {maxLength: 5}, reason: 日付に文字数}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.due_on の maxLength）は受け付けません。maxLength を指定できるのは、基底の種類が string の項目です（この項目の基底の種類は date）"),
            "[{id: COR-200, target: FLD-todo.title, set: {min: 3}, reason: 文字に数の範囲}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title の min）は受け付けません。min を指定できるのは、基底の種類が int・number の項目です（この項目の基底の種類は string）"),
            "[{id: COR-200, target: FLD-todo.title, set: {format: yyyy}, reason: 文字に表示の形}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title の format）は受け付けません。format を指定できるのは、基底の種類が int・number・date・time・datetime の項目です（この項目の基底の種類は string）"),
            "[{id: COR-200, target: FLD-todo.title, set: {pattern: '([a-z'}, reason: 読めない正規表現}]" to
                listOf("basic-entities.checks", "オーバーライド COR-200（対象 FLD-todo.title）の pattern", "pattern が正規表現として不正です: ([a-z"),
            "[{id: COR-200, target: FLD-todo.title, set: {minLength: 150}, reason: 最大より大きい最小}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title）を適用すると、minLength: 150 が maxLength: 100 を超えます。minLength は、maxLength 以下の値にします"),
            "[{id: COR-200, target: FLD-tag.name, set: {unique: true}, reason: 文字に重複の禁止}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-tag.name の unique）は受け付けません。unique を指定できるのは、基底の種類が array の項目です（この項目の基底の種類は string）"),
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes, target = "detail-tables")
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$changes: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator in setOf("basic-entities", "detail-tables") }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 別々のオーバーライドが書いた最小と最大も、合成した結果で比べる（その属性を書いたオーバーライドごとに報告する）
        val split = plan(dir, "[{id: COR-200, target: FLD-todo.title, set: {minLength: 50}, reason: 最小}, {id: COR-201, target: FLD-todo.title, set: {maxLength: 30}, reason: 最大}]")
        for (id in listOf("COR-200", "COR-201")) {
            assertTrue("basic-entities: オーバーライド $id（対象 FLD-todo.title）を適用すると、minLength: 50 が maxLength: 30 を超えます。minLength は、maxLength 以下の値にします" in split.errors, split.errors.toString())
        }
        // 正しい入力は、古いパイプラインが無くても通る
        assertEquals(emptyList(), plan(dir, "[{id: COR-200, target: FLD-todo.title, set: {minLength: 2, maxLength: 60, pattern: '^[^ ].*'}, reason: 狭める}]", target = "detail-tables").errors)
    }

    @Test
    fun `書式として読めない format は 部分生成でも止まり 読める書式はレコードへ適用する`() {
        // 古いパイプラインでは、スキーマの解決（basic-field-model の $schemaModel）が止めていた入力。basic-entities の検査（checks）が、対象の項目と同じ基底の種類の項目のスキーマを組み立てて検証する
        copy { dir ->
            val unreadable = plan(dir, "[{id: COR-200, target: FLD-todo.due_on, set: {format: 'yyyy-bb'}, reason: 読めない日付の書式}]", target = "detail-tables")
            assertTrue(unreadable.errors.any { error ->
                listOf("basic-entities.checks", "オーバーライド COR-200（対象 FLD-todo.due_on）の format", "format が日付の形（DateTimeFormatter）として読めません: yyyy-bb").all { it in error }
            }, unreadable.errors.toString())
            assertTrue(unreadable.outputs.none { it.generator in setOf("basic-entities", "detail-tables") })
            assertTrue(unreadable.transaction.operations.isEmpty())
            val readable = plan(dir, "[{id: COR-200, target: FLD-todo.due_on, set: {format: yyyy/MM/dd}, reason: 読める日付の書式}]", target = "detail-tables")
            assertEquals(emptyList(), readable.errors)
            assertEquals("yyyy/MM/dd", records(readable).getValue("FLD-todo.due_on")["format"])
        }
        // 数の項目は、数の書式（DecimalFormat）として検証する
        copy(extra = true) { dir ->
            val unreadable = plan(dir, "[{id: COR-200, target: FLD-extra.qty, set: {format: '#,##0.0.0'}, reason: 読めない数の書式}]")
            assertTrue(unreadable.errors.any { error ->
                listOf("basic-entities.checks", "オーバーライド COR-200（対象 FLD-extra.qty）の format", "format が数の形（DecimalFormat）として読めません: #,##0.0.0").all { it in error }
            }, unreadable.errors.toString())
            assertTrue(unreadable.transaction.operations.isEmpty())
            assertEquals("#,##0", records(dir, "[{id: COR-200, target: FLD-extra.qty, set: {format: '#,##0'}, reason: 読める数の書式}]").getValue("FLD-extra.qty")["format"])
        }
    }

    @Test
    fun `操作の名称と エンティティの区分のオーバーライドも レコードへ適用する`() = copy { dir ->
        // 区分の割当は、方式の指定（entity-class）と同じ優先度なので、同じエンティティに両方を書くと競合になる。タグの指定を外して、オーバーライドで割り当てる
        val input = dir.resolve("design/basic/inputs/entities/corrections.yaml")
        val original = Files.readString(input)
        val specification = Regex("""  - id: SPC-class-ENT-tag\n(    .*\n)+""").find(original)!!.value
        Files.writeString(input, original.replace(specification, ""))
        val records = records(dir, "[{id: COR-201, target: OPS-todo.register-todo, set: {label: 登録, description: TODO を新しく作ります。}, reason: 操作の名称}, " +
            "{id: COR-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: 区分の割当}]")
        val operation = records.getValue("OPS-todo.register-todo")
        assertEquals("登録", operation["label"])
        assertEquals("TODO を新しく作ります。", operation["description"])
        assertEquals(listOf("COR-201"), corrections(operation))
        assertEquals("TODOを編集する", records.getValue("OPS-todo.edit-todo")["label"], "ほかの操作は変わらない")
        val tag = records.getValue("ENT-tag")
        assertEquals("CLS-transaction", tag["entityClass"])
        assertEquals(listOf("COR-202"), corrections(tag))
        assertEquals("CLS-master", records.getValue("ENT-category")["entityClass"])
        // 方式の指定と違う区分をオーバーライドで割り当てると競合で止まり、作っていない区分を割り当てると対象の無い変更として止まる（部分生成でも）
        Files.writeString(input, original)
        val conflict = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: 区分の割当}]")
        assertTrue(conflict.errors.any { "basic-entities" in it && "「ENT-tag」の entityClass に異なる個別指定" in it }, conflict.errors.toString())
        val missing = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-nothing}, reason: 作っていない区分}]", target = "detail-tables")
        assertTrue(missing.errors.any { "basic-entities" in it && "変更対象「CLS-nothing」" in it && "COR-202" in it }, missing.errors.toString())
        assertTrue(missing.transaction.operations.isEmpty())
    }

    @Test
    fun `項目の制約だけを狭めて 操作の入力が項目より緩くなると 直し方を示して止まる`() = copy { dir ->
        // 項目の値の制約のオーバーライドは、操作の入力（PRM-）には届かない。入力が通した値を項目に保存できなくなるので、basic-operations の検査（checks）が止める
        val narrowed = "[{id: COR-201, target: FLD-todo.title, set: {maxLength: 60}, reason: 項目だけを狭める}]"
        val plan = plan(dir, narrowed, target = "basic-operations")
        assertEquals(
            listOf("PRM-register-todo.title", "PRM-edit-todo.title").map { input ->
                "basic-operations: 操作の入力 $input（maxLength: 100）が、書き込み先の項目 FLD-todo.title（maxLength: 60）より緩い制約です。入力が通した値を、項目に保存できません。" +
                    "項目の値の制約のオーバーライドは、操作の入力には届きません。操作へのオーバーライド（design/basic/inputs/operations/corrections.yaml。対象 $input）でも、maxLength を 60 に狭めます"
            },
            plan.errors,
        )
        assertTrue(plan.outputs.none { it.generator == "basic-operations" })
        assertTrue(plan.transaction.operations.isEmpty())
        // 文面のとおりに、操作へのオーバーライドで入力も同じ値に狭めると通る
        val operations = dir.resolve("design/basic/inputs/operations/corrections.yaml")
        Files.writeString(operations, Files.readString(operations).replace("corrections: []", "corrections:\n" +
            "  - {id: COR-801, target: PRM-register-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}\n" +
            "  - {id: COR-802, target: PRM-edit-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}\n"))
        assertEquals(emptyList(), plan(dir, narrowed, target = "basic-operations").errors)
        // 制約を持たない入力（指定なし）と、配列の中の項目・子のエンティティの項目へ書く入力も、同じ検査の対象
        val nested = plan(dir, "[{id: COR-201, target: FLD-todo.comments.item.body, set: {maxLength: 500}, reason: コメントの長さ}, " +
            "{id: COR-202, target: FLD-todo-task.title, set: {maxLength: 50}, reason: 作業の件名}, {id: COR-203, target: FLD-category.name, set: {minLength: 2}, reason: 分類の名前}]", target = "basic-operations")
        for (expected in listOf(
            listOf("PRM-add-todo-comment.body（maxLength: 指定なし）", "FLD-todo.comments.item.body（maxLength: 500）"),
            listOf("PRM-edit-todo-comment.body（maxLength: 指定なし）", "FLD-todo.comments.item.body（maxLength: 500）"),
            listOf("PRM-add-todo-task.title（maxLength: 100）", "FLD-todo-task.title（maxLength: 50）"),
            listOf("PRM-add-category.name（minLength: 1）", "FLD-category.name（minLength: 2）", "minLength を 2 に狭めます"),
        )) assertTrue(nested.errors.any { error -> expected.all { it in error } }, "$expected: ${nested.errors}")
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
            - {key: code, type: string, minLength: 3, maxLength: 10}
            - {key: count, type: int, min: 1, max: 10}
    """.trimIndent()
}
