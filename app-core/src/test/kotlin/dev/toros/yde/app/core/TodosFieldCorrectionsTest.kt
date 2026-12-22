package dev.toros.yde.app.core

import dev.toros.yde.workspace.FileSystemDocumentStore
import dev.toros.yde.workspace.Generators
import dev.toros.yde.workspace.WorkspaceSession
import dev.toros.yde.yaml.YamlIO
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * 項目（FLD-）へのオーバーライドを、エンティティのレコード（design/basic/final/entities/<エンティティ>.yaml）へ直接適用することを検証する。
 * 変換定義は basic-entities の 1 本（規則ライブラリ basic-values）で、業務モデルと人が書く入力を直接読む。
 * 型（TYP-）の制約と、項目の型の変更は、オーバーライドでは受け付けない（業務モデルを直す。ADR-0042）。
 * 値の制約のオーバーライドの入力エラー（業務モデルより緩い値・基底の種類に合わない属性・逆転した範囲・読めない正規表現・読めない書式・
 * 配列の要素の形に合わない unique・基底の種類と選択肢に合わない default・値の形が合わない default＝スカラーの項目への配列とマップ、null、
 * 選択肢・日付・時刻・数・真偽値の項目への空文字）は、basic-entities の検査（checks）が、文面を指定して止める（`$fail`）。
 * 項目の定義として読めるか（正規表現・書式・unique の要素の形・default の値）は、本体と同じ検査（`$fieldIssues`）の文面に、オーバーライドの ID・対象・属性を前に付けた文面になる。
 */
class TodosFieldCorrectionsTest {
    private val sample = Path.of("samples/todos-sysdev")
    private fun rows(m: Map<*, *>, key: String) = (m[key] as List<*>).map { it as Map<*, *> }
    private fun raw(text: String) = YamlIO.parseToRaw(text) as Map<*, *>
    private fun copy(extra: Boolean = false, block: (Path) -> Unit) {
        val dir = Files.createTempDirectory("field-corrections")
        try {
            TodosSysdevFiles.copy(sample, dir)
            // 業務モデルに、試験用のエンティティ型（共有の型・配列・マップ・選択肢の中の項目を持つ）を追加する（コピーの中だけ）
            if (extra) Files.writeString(dir.resolve(".yde/schemas/business/extra.yaml"), extraSchema + "\n")
            block(dir)
        } finally { dir.toFile().deleteRecursively() }
    }
    /**
     * 試験用のワークスペースの、個別のオーバーライド（design/basic/inputs/decisions.yaml の 1 つの一覧）の中身。
     * base は、サンプルの区分の割当（BDEC-001〜004。フロー形式の 1 件ずつ）。entities は、この試験の、エンティティ・項目・区分へのオーバーライド、
     * operations は、操作と操作の入力へのオーバーライド（どちらも、フロー形式の一覧 `[{…}, {…}]`）。書くときは、この順に 1 つの一覧に並べる
     * （この試験のオーバーライドの位置は、サンプルの 4 件の後ろ＝[decisions, 4] から）。
     */
    private class Decisions(var base: List<String>, var entities: String = "[]", var operations: String = "[]")
    private val sampleAssignments: List<String> = Files.readAllLines(sample.resolve(TodosSysdevFiles.DECISIONS))
        .filter { it.startsWith("  - {id: BDEC-") }.map { it.removePrefix("  - ") }
        .also { lines -> assertEquals(listOf("ENT-category", "ENT-tag", "ENT-todo", "ENT-todo-task"), lines.map { it.substringAfter("target: ").substringBefore(",") }) }
    private val written = HashMap<Path, Decisions>()
    private fun decisions(dir: Path) = written.getOrPut(dir) { Decisions(sampleAssignments) }
    private fun writeDecisions(dir: Path) {
        val state = decisions(dir)
        fun entries(list: String) = list.trim().also { assertTrue(it.startsWith("[") && it.endsWith("]"), it) }.drop(1).dropLast(1).trim()
        val all = (state.base + entries(state.entities) + entries(state.operations)).filter { it.isNotEmpty() }
        Files.writeString(dir.resolve(TodosSysdevFiles.DECISIONS), "inputId: INPUT-basic-decisions\ndecisions: [${all.joinToString(", ")}]\n")
    }
    /**
     * サンプルの区分の割当を書き換える。entities は、割当を外すエンティティ（ENT-…）。change は、残りの割当の文面の書き換え。
     * 引数なしで呼ぶと、サンプルの割当に戻す。
     */
    private fun assignments(dir: Path, vararg without: String, change: (String) -> String = { it }) {
        without.forEach { entity -> assertTrue(sampleAssignments.any { "target: $entity," in it }, entity) }
        decisions(dir).base = sampleAssignments.filter { line -> without.none { "target: $it," in line } }.map(change)
        writeDecisions(dir)
    }
    /** この試験の、エンティティ・項目・区分へのオーバーライド（フロー形式の一覧）を書いて、計画する。target が null なら、全体の生成の計画。 */
    private fun plan(dir: Path, corrections: String, target: String? = "basic-entities") = run {
        decisions(dir).entities = corrections
        writeDecisions(dir)
        Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOfNotNull(target))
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
        // エンティティのレコードは、1 エンティティ 1 ファイル
        plan.outputs.filter { it.generator == "basic-entities" }.also { assertTrue(it.isNotEmpty()) }.forEach { walk(raw(it.text)) }
        return found
    }
    private fun records(dir: Path, corrections: String) = records(plan(dir, corrections))
    private fun corrections(record: Map<*, *>) = rows(record, "origins").filter { it["kind"] == "correction" }.map { it["source"] }

    @Test
    fun `項目の値の制約と名称と説明のオーバーライドは レコードへ直接適用し ほかの項目と型は変えない`() = copy { dir ->
        val plan = plan(dir, "[{id: BDEC-201, target: FLD-todo.title, set: {maxLength: 60, label: 件名, description: 件名を 1 行で書きます。}, reason: 個別}, " +
            "{id: BDEC-202, target: FLD-category.name, set: {minLength: 2, pattern: '^[a-z].*'}, reason: 形を狭める}, " +
            "{id: BDEC-203, target: FLD-todo.tags, set: {unique: false}, reason: 重複を許す}, " +
            "{id: BDEC-204, target: FLD-todo-task.title, set: {required: false}, reason: 任意にする}]")
        val records = records(plan)
        // 型のレコードは、項目へのオーバーライドで変わらない
        assertTrue(plan.updated.none { it.value == "design/basic/final/types.yaml" }, plan.updated.toString())
        val title = records.getValue("FLD-todo.title")
        assertEquals(60, title["maxLength"])
        assertEquals("件名", title["label"])
        assertEquals("件名を 1 行で書きます。", title["description"])
        assertEquals("TYP-common.一行の文", title["type"], "型への参照は変わらない")
        assertEquals("present", (title["attributeStates"] as Map<*, *>)["maxLength"])
        assertEquals(listOf("BDEC-201"), corrections(title))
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
        assertEquals(listOf("BDEC-203"), corrections(tags))
    }

    @Test
    fun `共有型を使う項目の片方と 配列とマップと選択肢の中の項目だけをオーバーライドできる`() = copy(extra = true) { dir ->
        val records = records(dir, "[{id: BDEC-201, target: FLD-extra.left.note, set: {maxLength: 60}, reason: 左}, " +
            "{id: BDEC-202, target: FLD-extra.nested.item.value.note, set: {maxLength: 50}, reason: ネスト}, " +
            "{id: BDEC-203, target: FLD-extra.inline.cases.a.note, set: {maxLength: 70}, reason: 選択肢}, " +
            "{id: BDEC-204, target: FLD-extra.inherited.cases.a.choiceNote, set: {maxLength: 40}, reason: 型から継承した選択肢}, " +
            "{id: BDEC-205, target: FLD-extra.panel.mode.cases.a.panelNote, set: {maxLength: 30}, reason: 親の型から継承した選択肢}]")
        assertEquals(60, records.getValue("FLD-extra.left.note")["maxLength"])
        assertEquals(100, records.getValue("FLD-extra.right.note")["maxLength"], "同じ型を使う別の項目は変わらない")
        assertEquals(50, records.getValue("FLD-extra.nested.item.value.note")["maxLength"])
        assertEquals(70, records.getValue("FLD-extra.inline.cases.a.note")["maxLength"])
        // 型から継承した選択肢の中の項目も、レコードには 1 件ずつあるので、直接オーバーライドできる
        assertEquals(40, records.getValue("FLD-extra.inherited.cases.a.choiceNote")["maxLength"])
        assertEquals(30, records.getValue("FLD-extra.panel.mode.cases.a.panelNote")["maxLength"])
        assertEquals(listOf("BDEC-202"), corrections(records.getValue("FLD-extra.nested.item.value.note")))
    }

    @Test
    fun `偽と零と空文字と空配列のオーバーライドを 初期値として保持する`() = copy(extra = true) { dir ->
        val records = records(dir, "[{id: BDEC-200, target: FLD-extra.flag, set: {default: false}, reason: 偽}, {id: BDEC-201, target: FLD-extra.qty, set: {default: 0}, reason: 零}, " +
            "{id: BDEC-202, target: FLD-extra.blank, set: {default: ''}, reason: 空文字}, {id: BDEC-203, target: FLD-extra.list, set: {default: []}, reason: 空配列}]")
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
            "[{id: BDEC-200, target: FLD-extra.part.note, set: {maxLength: 80}, reason: 型の中の項目}]" to listOf("basic-types", "BDEC-200", "FLD-extra.part.note", "型の中の項目は、型の定義の一部です"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {type: TYP-common.文章}, reason: 型の変更}]" to listOf("basic-document-input-gate", "BDEC-200", "項目の型（参照先・基底の種類）の変更は", "業務モデル"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {base: text}, reason: 基底の種類の変更}]" to listOf("basic-document-input-gate", "BDEC-200", "項目の型（参照先・基底の種類）の変更は"),
            "[{id: BDEC-200, target: FLD-extra.left.note, set: {maxLength: 150}, reason: 型より広い}]" to listOf("basic-entities", "BDEC-200", "FLD-extra.left.note", "業務モデルの maxLength: 100 より緩い"),
            "[{id: BDEC-200, target: FLD-extra.code, set: {minLength: 2}, reason: 短くする}]" to listOf("basic-entities", "BDEC-200", "FLD-extra.code の minLength: 2", "業務モデルの minLength: 3 より緩い", "いまより大きい値にする"),
            "[{id: BDEC-200, target: FLD-extra.count, set: {min: 0}, reason: 下限を下げる}]" to listOf("basic-entities", "BDEC-200", "FLD-extra.count の min: 0", "業務モデルの min: 1 より緩い", "いまより大きい値にする"),
            "[{id: BDEC-200, target: FLD-extra.count, set: {max: 20}, reason: 上限を上げる}]" to listOf("basic-entities", "BDEC-200", "FLD-extra.count の max: 20", "業務モデルの max: 10 より緩い", "いまより小さい値にする"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: BDEC-201, target: FLD-todo.title, set: {maxLength: 80}, reason: B}]" to listOf("basic-entities", "「FLD-todo.title」の maxLength に異なる個別指定"),
            "[{id: BDEC-200, target: FLD-extra.gone, set: {maxLength: 60}, reason: 消えた対象}]" to listOf("basic-entities", "変更対象「FLD-extra.gone」"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {multiline: true}, reason: 未対応の属性}]" to listOf("basic-document-input-gate", "BDEC-200", "未対応の属性"),
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes)
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$changes: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator == "basic-entities" }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 文面を指定して止めるエラー（$fail）は「定義 ID: 文面」だけで、検証（$validate）の前置きと、条件の説明の後置きは付かない
        assertEquals(
            listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-extra.left.note の maxLength: 150）は、業務モデルの maxLength: 100 より緩いため、受け付けません。" +
                "文字数と数の範囲（minLength・maxLength・min・max）は、オーバーライドでは狭めるだけです（いまより小さい値にする）。緩めるときは、業務モデル（.yde/schemas/business）を直します"),
            plan(dir, "[{id: BDEC-200, target: FLD-extra.left.note, set: {maxLength: 150}, reason: 型より広い}]").errors,
        )
        assertEquals(
            listOf("basic-types: オーバーライド BDEC-200（対象 FLD-extra.part.note）は受け付けません。型の中の項目は、型の定義の一部です。" +
                "型の制約は、オーバーライドではなく、業務モデル（.yde/schemas/business）を直します。エンティティの項目だけを変えるときは、その項目（FLD-<エンティティ>.…）を対象にします"),
            plan(dir, "[{id: BDEC-200, target: FLD-extra.part.note, set: {maxLength: 80}, reason: 型の中の項目}]").errors.filter { "依存先の生成が成功していません" !in it },
        )
    }

    @Test
    fun `基底の種類に合わない属性と逆転した範囲と読めない正規表現は 部分生成でも止まる`() = copy { dir ->
        // basic-entities の検査（checks）が止めるので、確定の後の検証（basic-final）を通らない部分生成（detail-tables）でも止まる
        // （削除した古い多段のパイプラインでは、業務スキーマを解決し直すとき＝$schemaModel に止まっていた入力）
        val inputs = listOf(
            "[{id: BDEC-200, target: FLD-todo.due_on, set: {maxLength: 5}, reason: 日付に文字数}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.due_on の maxLength）は受け付けません。maxLength を指定できるのは、基底の種類が string の項目です（この項目の基底の種類は date）"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {min: 3}, reason: 文字に数の範囲}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.title の min）は受け付けません。min を指定できるのは、基底の種類が int・number の項目です（この項目の基底の種類は string）"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {format: yyyy}, reason: 文字に表示の形}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.title の format）は受け付けません。format を指定できるのは、基底の種類が int・number・date・time・datetime の項目です（この項目の基底の種類は string）"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {pattern: '([a-z'}, reason: 読めない正規表現}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([a-z"),
            // 形（pattern）は、参照・ID・日付の項目と、配列の中の項目でも、正規表現として検査する
            "[{id: BDEC-200, target: FLD-todo.category, set: {pattern: '(['}, reason: 参照の項目}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.category）の pattern: pattern が正規表現として不正です: (["),
            "[{id: BDEC-200, target: FLD-todo.due_on, set: {pattern: '(['}, reason: 日付の項目}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.due_on）の pattern: pattern が正規表現として不正です: (["),
            "[{id: BDEC-200, target: FLD-todo.comments.item.body, set: {pattern: '(['}, reason: 配列の中の項目}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.comments.item.body）の pattern: pattern が正規表現として不正です: (["),
            // マップと配列は、値の種類の検査が止める（形は、文字で書く。項目の定義の検査には渡さない）
            "[{id: BDEC-200, target: FLD-todo.title, set: {pattern: {a: 1}}, reason: マップ}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.title の pattern）は受け付けません。pattern は、文字で書きます（空文字・数・真偽値・配列・マップ・null は書けません）"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {pattern: ['([']}, reason: 配列}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.title の pattern）は受け付けません。pattern は、文字で書きます（空文字・数・真偽値・配列・マップ・null は書けません）"),
            "[{id: BDEC-200, target: FLD-todo.status, set: {minLength: 1}, reason: 選択肢に文字数}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.status の minLength）は受け付けません。minLength を指定できるのは、基底の種類が string の項目です（この項目の基底の種類は enum）"),
            "[{id: BDEC-200, target: FLD-todo.due_on, set: {max: 3}, reason: 日付に数の範囲}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.due_on の max）は受け付けません。max を指定できるのは、基底の種類が int・number の項目です（この項目の基底の種類は date）"),
            "[{id: BDEC-200, target: FLD-todo.tags, set: {pattern: '^1'}, reason: 配列に形}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.tags の pattern）は受け付けません。pattern を指定できるのは、基底の種類が string・id・ref・file・date・time・datetime の項目です（この項目の基底の種類は array）"),
            "[{id: BDEC-200, target: FLD-todo.title, set: {minLength: 150}, reason: 最大より大きい最小}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-todo.title）を適用すると、minLength: 150 が maxLength: 100 を超えます。minLength は、maxLength 以下の値にします"),
            "[{id: BDEC-200, target: FLD-tag.name, set: {unique: true}, reason: 文字に重複の禁止}]" to
                listOf("basic-entities: オーバーライド BDEC-200（対象 FLD-tag.name の unique）は受け付けません。unique を指定できるのは、基底の種類が array の項目です（この項目の基底の種類は string）"),
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes, target = "detail-tables")
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$changes: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator in setOf("basic-entities", "detail-tables") }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 別々のオーバーライドが書いた最小と最大も、合成した結果で比べる（その属性を書いたオーバーライドごとに報告する）
        val split = plan(dir, "[{id: BDEC-200, target: FLD-todo.title, set: {minLength: 50}, reason: 最小}, {id: BDEC-201, target: FLD-todo.title, set: {maxLength: 30}, reason: 最大}]")
        for (id in listOf("BDEC-200", "BDEC-201")) {
            assertTrue("basic-entities: オーバーライド $id（対象 FLD-todo.title）を適用すると、minLength: 50 が maxLength: 30 を超えます。minLength は、maxLength 以下の値にします" in split.errors, split.errors.toString())
        }
        // 正しい入力は通る
        assertEquals(emptyList(), plan(dir, "[{id: BDEC-200, target: FLD-todo.title, set: {minLength: 2, maxLength: 60, pattern: '^[^ ].*'}, reason: 狭める}]", target = "detail-tables").errors)
        // 属性ごとの入力エラーは、まとめて報告する（1 件ずつの文面。1 つ直して再実行する回数を減らす）
        val several = plan(dir, "[{id: BDEC-200, target: FLD-todo.title, set: {maxLength: 150, pattern: '([', min: 3, default: [a]}, reason: 複数}, " +
            "{id: BDEC-201, target: FLD-todo.due_on, set: {format: 'yyyy-bb', default: abc, maxLength: 3}, reason: 複数}, {id: BDEC-202, target: FLD-todo.tags, set: {unique: [name], default: null}, reason: 複数}]", target = "basic-entities")
        val expected = listOf(
            "オーバーライド BDEC-200（対象 FLD-todo.title の maxLength: 150）は、業務モデルの maxLength: 100 より緩いため、受け付けません。",
            "オーバーライド BDEC-200（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([",
            "オーバーライド BDEC-200（対象 FLD-todo.title の min）は受け付けません。min を指定できるのは、基底の種類が int・number の項目です",
            "オーバーライド BDEC-200（対象 FLD-todo.title の default）は受け付けません。基底の種類が string の項目の初期値は、値を 1 つ書きます",
            "オーバーライド BDEC-201（対象 FLD-todo.due_on）の format: format が日付の形（DateTimeFormatter）として読めません: yyyy-bb",
            "オーバーライド BDEC-201（対象 FLD-todo.due_on）の default: 「初期値」は形式（",
            "オーバーライド BDEC-201（対象 FLD-todo.due_on の maxLength）は受け付けません。maxLength を指定できるのは、基底の種類が string の項目です",
            "オーバーライド BDEC-202（対象 FLD-todo.tags）の unique: unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）",
            "オーバーライド BDEC-202（対象 FLD-todo.tags の default: null）は受け付けません。",
        )
        assertEquals(expected.size, several.errors.size, several.errors.toString())
        for ((error, start) in several.errors.zip(expected)) assertTrue(error.startsWith("basic-entities: $start"), "$start: $error")
        // 競合（$compose）と、属性ごとの入力エラー（$fail）は、別の検査なので、一緒に報告する
        val both = plan(dir, "[{id: BDEC-200, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: BDEC-201, target: FLD-todo.title, set: {maxLength: 80, pattern: '(['}, reason: B}]", target = "basic-entities")
        assertEquals(2, both.errors.size, both.errors.toString())
        assertTrue("basic-entities: オーバーライド BDEC-201（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([" in both.errors, both.errors.toString())
        assertTrue(both.errors.any { "basic-entities.checks" in it && "「FLD-todo.title」の maxLength に異なる個別指定" in it }, both.errors.toString())
    }

    @Test
    fun `書式として読めない format は 部分生成でも止まり 読める書式はレコードへ適用する`() {
        // basic-entities の検査（checks）が、対象の項目と同じ基底の種類の項目の定義として、本体と同じ検査（$fieldIssues）で検査する（削除した古い多段のパイプラインでは、$schemaModel が止めていた入力）
        fun unreadable(target: String, kind: String, format: String) = "basic-entities: オーバーライド BDEC-200（対象 $target）の format: format が${kind}として読めません: $format"
        copy { dir ->
            val stopped = plan(dir, "[{id: BDEC-200, target: FLD-todo.due_on, set: {format: 'yyyy-bb'}, reason: 読めない日付の書式}]", target = "detail-tables")
            assertTrue(unreadable("FLD-todo.due_on", "日付の形（DateTimeFormatter）", "yyyy-bb") in stopped.errors, stopped.errors.toString())
            assertTrue(stopped.outputs.none { it.generator in setOf("basic-entities", "detail-tables") })
            assertTrue(stopped.transaction.operations.isEmpty())
            // マップと真偽値は、値の種類の検査が止める（書式は、文字で書く）
            val notText = "basic-entities: オーバーライド BDEC-200（対象 FLD-todo.due_on の format）は受け付けません。format は、文字で書きます（空文字・数・真偽値・配列・マップ・null は書けません）"
            assertEquals(listOf(notText), plan(dir, "[{id: BDEC-200, target: FLD-todo.due_on, set: {format: {a: 1}}, reason: マップ}]", target = "basic-entities").errors)
            assertEquals(listOf(notText), plan(dir, "[{id: BDEC-200, target: FLD-todo.due_on, set: {format: true}, reason: 真偽値}]", target = "basic-entities").errors)
            val readable = plan(dir, "[{id: BDEC-200, target: FLD-todo.due_on, set: {format: yyyy/MM/dd}, reason: 読める日付の書式}]", target = "detail-tables")
            assertEquals(emptyList(), readable.errors)
            assertEquals("yyyy/MM/dd", records(readable).getValue("FLD-todo.due_on")["format"])
        }
        // 数の項目は、数の書式（DecimalFormat）として検査する。日時・時刻の項目は、それぞれの書式として検査する
        copy(extra = true) { dir ->
            for ((target, kind, format) in listOf(
                Triple("FLD-extra.qty", "数の形（DecimalFormat）", "#,##0.0.0"),
                Triple("FLD-extra.ratio", "数の形（DecimalFormat）", "#,##0.0.0"),
                Triple("FLD-extra.at", "日時の形（DateTimeFormatter）", "yyyy-bb"),
                Triple("FLD-extra.clock", "時刻の形（DateTimeFormatter）", "bb"),
            )) {
                val stopped = plan(dir, "[{id: BDEC-200, target: $target, set: {format: '$format'}, reason: 読めない書式}]")
                assertEquals(listOf(unreadable(target, kind, format)), stopped.errors, target)
                assertTrue(stopped.transaction.operations.isEmpty())
            }
            assertEquals("#,##0", records(dir, "[{id: BDEC-200, target: FLD-extra.qty, set: {format: '#,##0'}, reason: 読める数の書式}]").getValue("FLD-extra.qty")["format"])
            assertEquals("HH:mm", records(dir, "[{id: BDEC-200, target: FLD-extra.clock, set: {format: 'HH:mm'}, reason: 読める時刻の書式}]").getValue("FLD-extra.clock")["format"])
        }
    }

    @Test
    fun `配列の要素の形に合わない unique は 全体の生成でも部分生成でも止まる`() = copy { dir ->
        // basic-entities の検査（checks）が、対象の項目と同じ要素の形を持つ配列の項目の定義として、本体と同じ検査（$fieldIssues）で検査する（削除した古い多段のパイプラインでは、$schemaModel が止めていた入力）。
        // 止めないと、レコードに不正な unique が入るか、適用されずに業務モデルの unique まで外れて、テーブルの一意インデックスが変わる
        val malformed = "basic-entities: オーバーライド BDEC-900（対象 FLD-todo.tags の unique）は受け付けません。unique は、true・false か、比べる項目のキーの一覧（例 [name]）で書きます"
        val quoted = "basic-entities: オーバーライド BDEC-900（対象 FLD-todo.tags の unique）は受け付けません。unique の true・false は、引用符を付けずに書きます（引用符を付けた値は文字で、真偽値として読まれません）"
        val nested = "basic-entities: オーバーライド BDEC-900（対象 FLD-todo.comments の unique）は受け付けません。unique のキーの一覧の要素は、比べる項目のキー（文字）だけです（例 [name]。配列・マップ・空の値は書けません）"
        fun definition(target: String, issue: String) = "basic-entities: オーバーライド BDEC-900（対象 $target）の unique: $issue"
        val inputs = listOf(
            // 要素が参照（スカラー）の配列に、キーの一覧
            "[{id: BDEC-900, target: FLD-todo.tags, set: {unique: [name]}, reason: 検査}]" to
                listOf(definition("FLD-todo.tags", "unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）")),
            // 要素が object の配列に、要素の項目に無いキー
            "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [nothing]}, reason: 検査}]" to
                listOf(definition("FLD-todo.comments", "unique のキー「nothing」は要素の項目にありません")),
            // true・false でも、キーの一覧でもない値
            "[{id: BDEC-900, target: FLD-todo.tags, set: {unique: abc}, reason: 検査}]" to listOf(malformed),
            // 要素がエンティティの配列と、要素が object の配列に、true
            "[{id: BDEC-900, target: FLD-todo.tasks, set: {unique: true}, reason: 検査}]" to
                listOf(definition("FLD-todo.tasks", "要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）")),
            "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: true}, reason: 検査}]" to
                listOf(definition("FLD-todo.comments", "要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）")),
            // 引用符を付けた 'true'（文字。真偽値ではない）
            "[{id: BDEC-900, target: FLD-todo.tags, set: {unique: 'true'}, reason: 検査}]" to listOf(quoted),
            // キーの一覧の要素が、文字でない（配列の配列）
            "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [[body]]}, reason: 検査}]" to listOf(nested),
        )
        for ((changes, expected) in inputs) for (target in listOf(null, "detail-tables")) {
            val plan = plan(dir, changes, target)
            assertTrue(plan.errors.any { error -> expected.all { it in error } }, "$changes（$target）: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator in setOf("basic-entities", "detail-tables") }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 空の一覧も、書けない形として止まる（文面は 1 件だけで、項目の定義の検査の文面を重ねない）。null・数・マップ・空文字・大文字の 'True' も同じ
        for (value in listOf("[]", "null", "5", "{a: 1}", "{}", "''", "'True'")) {
            assertEquals(listOf(malformed.replace("FLD-todo.tags", "FLD-todo.comments")),
                plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: $value}, reason: 検査}]").errors, value)
        }
        // 引用符を付けた 'true' と、配列の配列も、オーバーライドの ID と対象を示す文面の 1 件だけ
        assertEquals(listOf(quoted), plan(dir, "[{id: BDEC-900, target: FLD-todo.tags, set: {unique: 'true'}, reason: 検査}]").errors)
        assertEquals(listOf(quoted), plan(dir, "[{id: BDEC-900, target: FLD-todo.tags, set: {unique: 'false'}, reason: 検査}]").errors)
        assertEquals(listOf(nested), plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [[body]]}, reason: 検査}]").errors)
        assertEquals(listOf(nested), plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [body, {key: date}]}, reason: 検査}]").errors)
        // 一覧の要素が、null か、空白だけの文字
        assertEquals(listOf(nested), plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [null]}, reason: 検査}]").errors)
        assertEquals(listOf(nested), plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [body, '  ']}, reason: 検査}]").errors)
        // 一覧の要素が数と真偽値のときは、項目のキーとして照合する（要素の項目に無いキー）
        assertEquals(listOf(definition("FLD-todo.comments", "unique のキー「1」は要素の項目にありません"), definition("FLD-todo.comments", "unique のキー「true」は要素の項目にありません")),
            plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [1, true]}, reason: 検査}]").errors)
        // 配列でない項目の unique は、基底の種類に合わない属性として止まる。書けない形の値なら、その文面も出る
        val notArray = "basic-entities: オーバーライド BDEC-900（対象 FLD-tag.name の unique）は受け付けません。unique を指定できるのは、基底の種類が array の項目です（この項目の基底の種類は string）"
        assertEquals(listOf(notArray), plan(dir, "[{id: BDEC-900, target: FLD-tag.name, set: {unique: [name]}, reason: 検査}]").errors)
        assertEquals(listOf(notArray, malformed.replace("FLD-todo.tags", "FLD-tag.name")), plan(dir, "[{id: BDEC-900, target: FLD-tag.name, set: {unique: abc}, reason: 検査}]").errors)
        // 要素の形に合う unique は通る（要素が object の配列と、要素がエンティティの配列のキーの一覧。要素がスカラーの配列の true と false）
        assertEquals(emptyList(), plan(dir, "[{id: BDEC-900, target: FLD-todo.comments, set: {unique: [date, body]}, reason: 検査}, " +
            "{id: BDEC-901, target: FLD-todo.tasks, set: {unique: [title]}, reason: 検査}, {id: BDEC-902, target: FLD-todo.tags, set: {unique: true}, reason: 検査}]").errors)
    }

    @Test
    fun `再帰する型の配列の unique は その型の項目のキーで検証する`() = copy(extra = true) { dir ->
        // 型 part の項目 next は、part の配列。業務モデルは、同じ型に戻る箇所の要素を recursiveType で打ち切り、その型の項目を要素に持たせない。
        // 検査は、名前付きの型（業務モデルの types）から項目のキーを読む（要素を、項目の無い object として検証すると、正しいキーの一覧を誤って止める）
        val records = records(dir, "[{id: BDEC-900, target: FLD-extra.left.next, set: {unique: [note]}, reason: 検査}, " +
            "{id: BDEC-901, target: FLD-extra.right.next, set: {unique: [note, next]}, reason: 検査}]")
        assertEquals(listOf("note"), records.getValue("FLD-extra.left.next")["unique"])
        assertEquals(listOf("note", "next"), records.getValue("FLD-extra.right.next")["unique"])
        assertEquals(listOf("BDEC-900"), corrections(records.getValue("FLD-extra.left.next")))
        // その型の項目に無いキーと、true は止まる（要素は object）
        fun definition(target: String, issue: String) = "basic-entities: オーバーライド BDEC-900（対象 $target）の unique: $issue"
        val inputs = listOf(
            "[{id: BDEC-900, target: FLD-extra.left.next, set: {unique: [nothing]}, reason: 検査}]" to
                definition("FLD-extra.left.next", "unique のキー「nothing」は要素の項目にありません"),
            "[{id: BDEC-900, target: FLD-extra.left.next, set: {unique: [note, nothing]}, reason: 検査}]" to
                definition("FLD-extra.left.next", "unique のキー「nothing」は要素の項目にありません"),
            "[{id: BDEC-900, target: FLD-extra.left.next, set: {unique: true}, reason: 検査}]" to
                definition("FLD-extra.left.next", "要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）"),
            // 要素がマップの配列（要素は、スカラーでも object でもない）には、true もキーの一覧も書けない
            "[{id: BDEC-900, target: FLD-extra.nested, set: {unique: true}, reason: 検査}]" to
                definition("FLD-extra.nested", "unique: true は要素がスカラー（文字・数・選択肢・参照など）の配列でのみ使用できます"),
            "[{id: BDEC-900, target: FLD-extra.nested, set: {unique: [note]}, reason: 検査}]" to
                definition("FLD-extra.nested", "unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）"),
            // 要素が文字の配列に、キーの一覧
            "[{id: BDEC-900, target: FLD-extra.list, set: {unique: [a]}, reason: 検査}]" to
                definition("FLD-extra.list", "unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）"),
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes)
            assertEquals(listOf(expected), plan.errors, changes)
            assertTrue(plan.outputs.none { it.generator == "basic-entities" }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        assertEquals(true, records(dir, "[{id: BDEC-900, target: FLD-extra.list, set: {unique: true}, reason: 検査}]").getValue("FLD-extra.list")["unique"])
    }

    @Test
    fun `unique の true とキーの一覧のオーバーライドを レコードとテーブルの一意インデックスへ適用する`() = copy { dir ->
        // 業務モデルのタグ（要素が参照の配列）から unique を外し、オーバーライドの true で付け直す。テーブルは、業務モデルで指定したときと同じになる
        val common = dir.resolve(".yde/schemas/business/common.yaml")
        val declared = Regex("""\n {8}unique: true {2,}# 同じタグは[^\n]*""")
        val original = Files.readString(common)
        assertEquals(1, declared.findAll(original).count())
        Files.writeString(common, declared.replace(original, ""))
        val removed = plan(dir, "[]", target = "detail-tables")
        assertFalse(records(removed).getValue("FLD-todo.tags").containsKey("unique"))
        assertTrue("ux_todo_tags_tag_id" !in removed.outputs.single { it.generator == "detail-tables" }.text)
        val plan = plan(dir, "[{id: BDEC-201, target: FLD-todo.tags, set: {unique: true}, reason: 同じタグは 1 度だけ}, " +
            "{id: BDEC-202, target: FLD-todo.comments, set: {unique: [body]}, reason: 同じ本文のコメントは 1 件だけ}]", target = "detail-tables")
        val records = records(plan)
        val tags = records.getValue("FLD-todo.tags")
        assertEquals(true, tags["unique"])
        assertEquals("present", (tags["attributeStates"] as Map<*, *>)["unique"])
        assertEquals(listOf("BDEC-201"), corrections(tags))
        // キーの一覧（配列の値）も、そのままレコードに入る（変換の条件 notEquals は、配列の値では成り立たない）
        val comments = records.getValue("FLD-todo.comments")
        assertEquals(listOf("body"), comments["unique"])
        assertEquals("present", (comments["attributeStates"] as Map<*, *>)["unique"])
        assertEquals(listOf("BDEC-202"), corrections(comments))
        // テーブルの一意インデックス: タグは業務モデルで指定したときと同じ（親の ID とタグ）、コメントは親の ID と本文
        val tables = rows(raw(plan.outputs.single { it.generator == "detail-tables" }.text), "tables").associateBy { it["name"] }
        fun uniqueColumns(table: String): Map<Any?, List<Any?>> =
            rows(tables.getValue(table), "indexes").filter { it["unique"] == true }.associate { it["id"] to rows(it, "columns").map { c -> c["column"] } }
        assertEquals(mapOf<Any?, List<Any?>>("IDX-ux_todo_tags_tag_id" to listOf("COL-todo_tags.todo_id", "COL-todo_tags.tag_id")), uniqueColumns("todo_tags"))
        assertEquals(mapOf<Any?, List<Any?>>("IDX-ux_todo_comments_body" to listOf("COL-todo_comments.todo_id", "COL-todo_comments.body")), uniqueColumns("todo_comments"))
        val saved = rows(raw(Files.readString(sample.resolve("design/detail/final/tables.yaml"))), "tables").single { it["name"] == "todo_tags" }
        assertEquals(saved["indexes"], tables.getValue("todo_tags")["indexes"], "業務モデルで unique を指定したときのインデックスと同じ")
    }

    @Test
    fun `基底の種類と選択肢に合わない default は 部分生成でも止まり 合う値はレコードへ適用する`() = copy { dir ->
        // basic-entities の検査（checks）が、対象の項目と同じ基底の種類と選択肢を持つ項目の値として、本体と同じ検査（$fieldIssues）で検査する
        val inputs = listOf(
            "[{id: BDEC-900, target: FLD-todo.status, set: {default: NOPE}, reason: 選択肢に無い値}]" to
                "basic-entities: オーバーライド BDEC-900（対象 FLD-todo.status）の default: 「初期値」の値「NOPE」は選択肢 [OPEN, IN_PROGRESS, SUSPENDED, CLOSED, CANCELED] に含まれていません",
            "[{id: BDEC-900, target: FLD-todo.due_on, set: {default: abc}, reason: 日付でない値}]" to
                "basic-entities: オーバーライド BDEC-900（対象 FLD-todo.due_on）の default: 「初期値」は形式（^\\d{4}-\\d{2}-\\d{2}\$）に一致していません（現在値: abc）",
            // 形式には合うが、日付として存在しない値（構造の検証は通る。文書の検証と同じ「値として読めるか」の検査が止める）
            "[{id: BDEC-900, target: FLD-todo.due_on, set: {default: 2026-02-30}, reason: 存在しない日付}]" to
                "basic-entities: オーバーライド BDEC-900（対象 FLD-todo.due_on）の default: 「初期値」は日付として読めません（現在値: 2026-02-30）",
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes, target = "detail-tables")
            assertTrue(expected in plan.errors, "$changes: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator in setOf("basic-entities", "detail-tables") }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        val records = records(dir, "[{id: BDEC-900, target: FLD-todo.status, set: {default: CLOSED}, reason: 選択肢の値}, " +
            "{id: BDEC-901, target: FLD-todo.due_on, set: {default: 2026-12-31}, reason: 日付}]")
        assertEquals("CLOSED", records.getValue("FLD-todo.status")["default"])
        assertEquals("2026-12-31", records.getValue("FLD-todo.due_on")["default"].toString())
    }

    @Test
    fun `数と真偽値と日時と時刻の項目の default も 基底の種類に合わない値で止まる`() = copy(extra = true) { dir ->
        fun stopped(target: String, issue: String) = "basic-entities: オーバーライド BDEC-900（対象 $target）の default: 「初期値」$issue"
        for ((target, value, issue) in listOf(
            Triple("FLD-extra.qty", "abc", "は整数である必要があります（現在値: abc）"),
            Triple("FLD-extra.qty", "1.5", "は整数である必要があります（現在値: 1.5）"),
            Triple("FLD-extra.ratio", "abc", "は数値である必要があります（現在値: abc）"),
            Triple("FLD-extra.flag", "abc", "は真偽値である必要があります（現在値: abc）"),
            // 引用符を付けた 'true' は文字で、真偽値ではない
            Triple("FLD-extra.flag", "'true'", "は真偽値である必要があります（現在値: true）"),
            Triple("FLD-extra.at", "abc", "は形式（^\\d{4}-\\d{2}-\\d{2}[T ]\\d{2}:\\d{2}(:\\d{2})?\$）に一致していません（現在値: abc）"),
            Triple("FLD-extra.clock", "abc", "は形式（^\\d{2}:\\d{2}(:\\d{2})?\$）に一致していません（現在値: abc）"),
            Triple("FLD-extra.inline", "z", "の値「z」は選択肢 [a, b] に含まれていません"),
            // 形式には合うが、時刻・日時として存在しない値
            Triple("FLD-extra.clock", "'25:00'", "は時刻として読めません（現在値: 25:00）"),
            Triple("FLD-extra.at", "'2026-02-30 10:00'", "は日時として読めません（現在値: 2026-02-30 10:00）"),
        )) {
            val plan = plan(dir, "[{id: BDEC-900, target: $target, set: {default: $value}, reason: 検査}]")
            assertEquals(listOf(stopped(target, issue)), plan.errors, "$target: $value")
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 基底の種類に合う値は通る
        val records = records(dir, "[{id: BDEC-900, target: FLD-extra.ratio, set: {default: 0.5}, reason: 数}, {id: BDEC-901, target: FLD-extra.clock, set: {default: '10:00'}, reason: 時刻}, " +
            "{id: BDEC-902, target: FLD-extra.inline, set: {default: b}, reason: 選択肢}]")
        assertEquals(0.5, records.getValue("FLD-extra.ratio")["default"])
        assertEquals("10:00", records.getValue("FLD-extra.clock")["default"])
        assertEquals("b", records.getValue("FLD-extra.inline")["default"])
    }

    @Test
    fun `スカラーの項目への配列とマップと null と 選択肢の項目への空文字の default は 全体の生成でも部分生成でも止まる`() {
        // 本体の検査（$fieldIssues）は、スカラーの項目に入れた配列・マップを指摘せず、null と空文字を「値が無い」と読むので、値の種類は、条件の is で先に止める。
        // 止めないと、配列や null が、レコード・テーブル・Mapper のプログラム設計の初期値まで届く
        fun scalar(target: String, base: String) = "basic-entities: オーバーライド BDEC-900（対象 $target の default）は受け付けません。基底の種類が $base の項目の初期値は、値を 1 つ書きます（配列とマップは書けません）"
        fun blank(target: String, base: String) = "basic-entities: オーバーライド BDEC-900（対象 $target の default）は受け付けません。基底の種類が $base の項目の初期値に、空文字は書けません（空文字を初期値にできるのは、基底の種類が string の項目です）"
        fun nil(target: String) = "basic-entities: オーバーライド BDEC-900（対象 $target の default: null）は受け付けません。オーバーライドでは、初期値を外せません（null は書けません）。" +
            "項目が初期値を持つかどうかは業務の事実なので、初期値を外すときは、業務モデル（.yde/schemas/business）を直します"
        fun change(target: String, value: String) = "[{id: BDEC-900, target: $target, set: {default: $value}, reason: 検査}]"
        copy { dir ->
            val inputs = listOf(
                change("FLD-todo.title", "[a]") to scalar("FLD-todo.title", "string"),
                change("FLD-todo.status", "{a: 1}") to scalar("FLD-todo.status", "enum"),
                change("FLD-todo.status", "null") to nil("FLD-todo.status"),
                change("FLD-todo.status", "''") to blank("FLD-todo.status", "enum"),
            )
            for ((changes, expected) in inputs) for (target in listOf(null, "detail-tables")) {
                val plan = plan(dir, changes, target)
                assertTrue(expected in plan.errors, "$changes（$target）: ${plan.errors}")
                assertTrue(plan.outputs.none { it.generator in setOf("basic-entities", "detail-tables") }, changes)
                assertTrue(plan.transaction.operations.isEmpty())
            }
            // 文面は 1 件だけ（項目の定義の検査の文面を重ねない）。空の配列・空のマップ・参照の項目への配列・日付の項目への空文字も止まる
            for ((changes, expected) in inputs + listOf(
                change("FLD-todo.title", "[]") to scalar("FLD-todo.title", "string"),
                change("FLD-todo.title", "{}") to scalar("FLD-todo.title", "string"),
                change("FLD-todo.category", "[CAT-001]") to scalar("FLD-todo.category", "ref"),
                change("FLD-todo.due_on", "''") to blank("FLD-todo.due_on", "date"),
                change("FLD-todo.title", "null") to nil("FLD-todo.title"),
                change("FLD-todo.tags", "null") to nil("FLD-todo.tags"),
            )) assertEquals(listOf(expected), plan(dir, changes).errors, changes)
            // string の項目への空文字と、参照の項目への値 1 つ、配列の項目への配列は、今までどおり通る
            val records = records(dir, "[{id: BDEC-900, target: FLD-todo.summary, set: {default: ''}, reason: 空文字}, " +
                "{id: BDEC-901, target: FLD-todo.category, set: {default: CAT-001}, reason: 参照}, {id: BDEC-902, target: FLD-todo.tags, set: {default: [TAG-001]}, reason: 配列}]")
            assertEquals("", records.getValue("FLD-todo.summary")["default"])
            assertEquals("CAT-001", records.getValue("FLD-todo.category")["default"])
            assertEquals(listOf("TAG-001"), records.getValue("FLD-todo.tags")["default"])
        }
        // 数・真偽値の項目への空文字（空白だけの文字も）も止まる。object・ID の項目の初期値は、今までどおり通る
        copy(extra = true) { dir ->
            assertEquals(listOf(blank("FLD-extra.flag", "boolean")), plan(dir, change("FLD-extra.flag", "''")).errors)
            assertEquals(listOf(blank("FLD-extra.qty", "int")), plan(dir, change("FLD-extra.qty", "'  '")).errors)
            assertEquals(listOf(scalar("FLD-extra.id", "id")), plan(dir, change("FLD-extra.id", "{a: 1}")).errors)
            assertEquals(listOf(scalar("FLD-extra.flag", "boolean")), plan(dir, change("FLD-extra.flag", "[true]")).errors)
            assertEquals(listOf(scalar("FLD-extra.ratio", "number")), plan(dir, change("FLD-extra.ratio", "[1]")).errors)
            assertEquals(listOf(scalar("FLD-extra.file", "file")), plan(dir, change("FLD-extra.file", "[a]")).errors)
            val records = records(dir, "[{id: BDEC-900, target: FLD-extra.left, set: {default: {note: a}}, reason: object}, {id: BDEC-901, target: FLD-extra.id, set: {default: X-1}, reason: ID}]")
            assertEquals(mapOf("note" to "a"), records.getValue("FLD-extra.left")["default"])
            assertEquals("X-1", records.getValue("FLD-extra.id")["default"])
        }
    }

    @Test
    fun `側面の間で説明が違う項目は 先頭を選ばずに止まり オーバーライドで採用した説明と元の宣言を根拠に残す`() = copy { dir ->
        // サンプルの業務モデルは、TODO の ID の説明を一覧の行と個票でそろえている（ADR-0042）。このテストの入力で、元の食い違いを作る
        val common = dir.resolve(".yde/schemas/business/common.yaml")
        val shared = "TODO を識別する番号。一覧と個票で共通に使い、個票のファイル名にも使います（例：TODO-001）。"
        val listed = "一覧内で一意のID。例：TODO-001。個票のIDとファイル名にも使用します。"
        val detailed = "一覧のIDと一致させ、todos/details/<ID>.yaml に保存します。"
        val original = Files.readString(common)
        assertEquals(2, original.split(shared).size - 1, "一覧の行と個票の ID の説明")
        Files.writeString(common, original.replaceFirst(shared, listed).replaceFirst(shared, detailed))
        val stopped = plan(dir, "[]")
        // エラーの文面に、側面の間で違う属性（description）と、側面のスキーマが出る
        assertTrue(stopped.errors.any { "basic-entities.checks" in it && "「FLD-todo.id」の 側面ごとの値.description に異なる" in it && "todo-detail" in it && "todo-list" in it }, stopped.errors.toString())
        assertTrue(stopped.errors.none { "側面ごとの値.label" in it || "側面ごとの値.required" in it }, "同じ値の属性は、エラーに出ない")
        assertTrue(stopped.outputs.none { it.generator == "basic-entities" })
        assertTrue(stopped.transaction.operations.isEmpty())
        // オーバーライドで代表の説明を採用すると通る。側面ごとの元の説明は、業務モデルの宣言として根拠に残る
        val id = records(dir, "[{id: BDEC-200, target: FLD-todo.id, set: {description: $shared}, reason: 代表の説明にそろえる}]").getValue("FLD-todo.id")
        assertEquals(shared, id["description"])
        assertEquals(listOf("BDEC-200"), corrections(id))
        val declared = rows(id, "origins").filter { it["kind"] == "derived" }.mapNotNull { (it["value"] as? Map<*, *>)?.get("description") }
        assertEquals(listOf(listed, detailed), declared)
        // 異なる説明のオーバーライド同士は、後の文を採用せず、競合として止まる
        val conflict = plan(dir, "[{id: BDEC-200, target: FLD-todo.id, set: {description: $shared}, reason: A}, {id: BDEC-201, target: FLD-todo.id, set: {description: 別の代表文}, reason: B}]")
        assertTrue(conflict.errors.any { "「FLD-todo.id」の description に異なる個別指定" in it }, conflict.errors.toString())
        assertTrue(conflict.transaction.operations.isEmpty())
        // 片方の側面にだけある属性（説明を片方から削除する）と、名称の違いも、属性ごとに出る
        Files.writeString(common, original.replaceFirst("        description: $shared\n", "").replaceFirst("        label: ID\n        type: TODO番号\n        required: true\n        description: $shared", "        label: 番号\n        type: TODO番号\n        required: true\n        description: $shared"))
        val partial = plan(dir, "[]").errors.joinToString("\n")
        assertTrue("「FLD-todo.id」の 側面ごとの値.description に異なる" in partial && "「FLD-todo.id」の 側面ごとの値.label に異なる" in partial, partial)
    }

    @Test
    fun `前回の生成物に対象が残っていても 今回の業務モデルから消えた項目へのオーバーライドは止まる`() = copy(extra = true) { dir ->
        val change = "[{id: BDEC-200, target: FLD-extra.right.note, set: {maxLength: 60}, reason: 右側の注記}]"
        val first = plan(dir, change).also { assertEquals(emptyList(), it.errors) }
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        assertTrue(session.apply(Generators.plan(session, setOf("basic-entities")).transaction).ok)
        assertTrue(session.save().ok)
        val entities = dir.resolve(TodosSysdevFiles.entityFile("extra"))
        val saved = Files.readString(entities)
        assertEquals(first.outputs.single { it.document.value == TodosSysdevFiles.entityFile("extra") }.text, saved)
        assertTrue("id: FLD-extra.right.note" in saved, "前回の生成物には、対象の項目がある")
        // 業務モデルから項目を削除する。対象は、前回の生成物ではなく、今回作るレコードで確認する
        val schema = dir.resolve(".yde/schemas/business/extra.yaml")
        Files.writeString(schema, Files.readString(schema).replace("    - {key: right, type: part}\n", ""))
        val failed = plan(dir, change)
        assertTrue(failed.errors.any { "basic-entities" in it && "変更対象「FLD-extra.right.note」が今回の導出・追加にありません" in it && "BDEC-200" in it }, failed.errors.toString())
        assertTrue(failed.transaction.operations.isEmpty())
        assertEquals(saved, Files.readString(entities), "失敗した計画は、前回の生成物を変更しない")
    }

    @Test
    fun `操作の名称と エンティティの区分のオーバーライドも レコードへ適用する`() = copy { dir ->
        // タグの区分の割当（サンプルの BDEC-002）を外して、この試験のオーバーライドで割り当てる
        assignments(dir, "ENT-tag")
        val records = records(dir, "[{id: BDEC-201, target: OPS-todo.register-todo, set: {label: 登録, description: TODO を新しく作ります。}, reason: 操作の名称}, " +
            "{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: 区分の割当}]")
        val operation = records.getValue("OPS-todo.register-todo")
        assertEquals("登録", operation["label"])
        assertEquals("TODO を新しく作ります。", operation["description"])
        assertEquals(listOf("BDEC-201"), corrections(operation))
        assertEquals("TODOを編集する", records.getValue("OPS-todo.edit-todo")["label"], "ほかの操作は変わらない")
        val tag = records.getValue("ENT-tag")
        assertEquals("CLS-transaction", tag["entityClass"])
        assertEquals(listOf("BDEC-202"), corrections(tag))
        assertEquals("CLS-master", records.getValue("ENT-category")["entityClass"])
        // 区分で決まるもの（同時更新の版の項目の追加先）は、オーバーライドで割り当てた区分に従う
        assertEquals("SPC-optimistic-lock", records.getValue("FLD-tag.version")["addedBy"])
    }

    @Test
    fun `区分の割当が無いエンティティは 検証が 個別のオーバーライドでの書き方を示す`() = copy { dir ->
        // タグの区分の割当（サンプルの BDEC-002）を外す。生成は止まらず、区分を参照しないエンティティのレコードができる
        assignments(dir, "ENT-tag")
        val plan = plan(dir, "[]")
        assertEquals(emptyList(), plan.errors)
        plan.outputs.forEach { Files.writeString(dir.resolve(it.document.value), it.text) }
        // 設計の網羅の検査（スキーマ design-coverage の条件 entity-has-class）が、いまの書き方（個別のオーバーライド。対象 ENT-…、set の entityClass）を示す
        val errors = TodosSysdevFiles.validationErrors(FileSystemDocumentStore(dir), dir).filter { "ENT-tag" in it }
        assertTrue(errors.any { "エンティティ「ENT-tag」に区分を割り当ててください。個別のオーバーライド（design/basic/inputs/decisions.yaml）に、対象 ENT-tag、set の entityClass（区分 CLS-…）で書きます" in it }, errors.toString())
        assertTrue(errors.none { "指定一覧" in it }, errors.toString())
    }

    @Test
    fun `区分の割当は 個別のオーバーライドで決まり 版の項目の追加先も確定した区分に従う`() = copy { dir ->
        val policies = dir.resolve(TodosSysdevFiles.POLICIES)
        val original = Files.readString(policies)
        // 区分の根拠は、個別のオーバーライドだけ（方式 entity-class は無い。規則の既定値 rule との合成はしない）
        fun candidates(record: Map<*, *>) = rows(record, "origins").filter { it["kind"] in setOf("correction", "rule") }
            .map { Triple(it["kind"], it["source"], (it["value"] as Map<*, *>)["entityClass"]) }
        // サンプルの割当（タグはマスタ。版の項目は、区分 CLS-transaction のエンティティにだけ追加される）
        val before = records(dir, "[]")
        assertEquals("CLS-master", before.getValue("ENT-tag")["entityClass"])
        assertEquals(listOf(Triple("correction", "BDEC-002", "CLS-master")), candidates(before.getValue("ENT-tag")))
        assertFalse(before.containsKey("FLD-tag.version"))
        assertEquals("SPC-optimistic-lock", before.getValue("FLD-todo.version")["addedBy"])
        // 割当を書き換えると、その区分になる。根拠には、採用したオーバーライドが、書いた区分と一緒に残る（レコードの entityClass と同じ区分）
        assignments(dir, "ENT-tag", "ENT-todo", "ENT-todo-task")
        val plan = plan(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}, " +
            "{id: BDEC-203, target: ENT-todo, set: {entityClass: CLS-master}, reason: TODO を台帳にする}, " +
            // 子エンティティ（作業項目）も、版の対象でない区分にする（子だけが版の対象の区分のままだと、子を守る版が無いので止まる）
            "{id: BDEC-205, target: ENT-todo-task, set: {entityClass: CLS-master}, reason: 作業項目も台帳にする}]", target = "basic-operations")
        assertEquals(emptyList(), plan.errors)
        val records = records(plan)
        val tag = records.getValue("ENT-tag")
        assertEquals("CLS-transaction", tag["entityClass"])
        assertEquals(listOf(Triple("correction", "BDEC-202", "CLS-transaction")), candidates(tag))
        // 版の項目の追加先は、確定した区分で決まる: タグに追加し、TODO には追加しない
        val version = records.getValue("FLD-tag.version")
        assertEquals("SPC-optimistic-lock", version["addedBy"])
        assertEquals("ENT-tag", version["owner"])
        assertEquals(listOf("id", "name", "version"), rows(tag, "items").map { it["key"] })
        val todo = records.getValue("ENT-todo")
        assertEquals("CLS-master", todo["entityClass"])
        assertEquals(listOf(Triple("correction", "BDEC-203", "CLS-master")), candidates(todo))
        assertFalse(records.containsKey("FLD-todo.version"))
        assertTrue(rows(todo, "items").none { it["auto"] == "revision" })
        // 子エンティティ（作業項目）は、版を追加する区分でも、版を持たない（追加しなかった理由が、根拠に残る）
        val task = before.getValue("ENT-todo-task")
        assertEquals("CLS-transaction", task["entityClass"])
        assertFalse(before.containsKey("FLD-todo-task.version"))
        assertTrue(rows(task, "origins").any { it["source"] == "SPC-optimistic-lock" && (it["value"] as Map<*, *>)["heldBy"] == "ENT-todo" })
        // 子エンティティの区分を変えると、版を追加する区分ではなくなるので、その根拠は付かない
        assignments(dir, "ENT-todo-task")
        val child = records(dir, "[{id: BDEC-204, target: ENT-todo-task, set: {entityClass: CLS-master}, reason: 作業項目を台帳にする}]").getValue("ENT-todo-task")
        assertEquals("CLS-master", child["entityClass"])
        assertTrue(rows(child, "origins").none { it["source"] == "SPC-optimistic-lock" })
        // 同じエンティティに、同じ区分を割り当てる 2 つのオーバーライドは、そのまま通る（値が同じなので競合しない。根拠には両方が残る）
        assignments(dir)
        val same = records(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-master}, reason: 同じ区分}]").getValue("ENT-tag")
        assertEquals("CLS-master", same["entityClass"])
        assertEquals(listOf(Triple("correction", "BDEC-002", "CLS-master"), Triple("correction", "BDEC-202", "CLS-master")), candidates(same))
        // 版の項目のキーの重なりの検査も、確定した区分に従う: キーを name にすると、区分を CLS-transaction にしたタグの項目 name と重なる
        Files.writeString(policies, original.replace("      key: version", "      key: name"))
        assertEquals(emptyList(), plan(dir, "[]").errors, "タグがマスタのままなら、重ならない")
        assignments(dir, "ENT-tag")
        assertEquals(
            listOf("basic-entities: 方式の指定 SPC-optimistic-lock（対象 CLS-transaction・方式 optimistic-lock）が追加する版の項目のキー「name」は、ENT-tag の項目 FLD-tag.name と同じです。" +
                "設定 settings.key を、この区分のエンティティの項目に無いキーにします"),
            plan(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}]").errors,
        )
        Files.writeString(policies, original)
        // 違う区分のオーバーライド同士は、競合で止まる（オーバーライドの間に優先は無い）。サンプルの割当との間でも同じ
        val conflict = plan(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: A}, {id: BDEC-203, target: ENT-tag, set: {entityClass: CLS-master}, reason: B}]")
        assertTrue(conflict.errors.any { "basic-entities" in it && "「ENT-tag」の entityClass に異なる個別指定" in it && "BDEC-202" in it && "BDEC-203" in it }, conflict.errors.toString())
        assertTrue(conflict.transaction.operations.isEmpty())
        assignments(dir)
        val withSample = plan(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}]")
        assertTrue(withSample.errors.any { "basic-entities" in it && "「ENT-tag」の entityClass に異なる個別指定" in it && "BDEC-002" in it && "BDEC-202" in it }, withSample.errors.toString())
        assertTrue(withSample.transaction.operations.isEmpty())
        // 作っていない区分と、区分でない ID は、対象の無い変更として止まる（部分生成でも）
        assignments(dir, "ENT-tag")
        val missing = plan(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: CLS-nothing}, reason: 作っていない区分}]", target = "detail-tables")
        assertTrue(missing.errors.any { "basic-entities" in it && "変更対象「CLS-nothing」" in it && "BDEC-202" in it }, missing.errors.toString())
        assertTrue(missing.transaction.operations.isEmpty())
        val notClass = plan(dir, "[{id: BDEC-202, target: ENT-tag, set: {entityClass: ENT-todo}, reason: 区分でない ID}]")
        assertTrue(notClass.errors.any { "basic-entities" in it && "変更対象「ENT-todo」" in it && "BDEC-202" in it }, notClass.errors.toString())
        // サンプルの割当の区分も、作った区分にあること
        assignments(dir) { it.replace("target: ENT-tag, set: {entityClass: CLS-master}", "target: ENT-tag, set: {entityClass: CLS-nothing}") }
        val wrong = plan(dir, "[]")
        assertTrue(wrong.errors.any { "basic-entities" in it && "変更対象「CLS-nothing」" in it && "BDEC-002" in it }, wrong.errors.toString())
        assertTrue(wrong.transaction.operations.isEmpty())
    }

    @Test
    fun `子エンティティの区分が版の対象で 親の区分が版の対象でない組み合わせは 止まる`() = copy { dir ->
        val policies = dir.resolve(TodosSysdevFiles.POLICIES)
        val original = Files.readString(policies)
        val head = "basic-entities: 方式の指定 SPC-optimistic-lock（対象 CLS-transaction・方式 optimistic-lock）: 子エンティティ ENT-todo-task（区分 CLS-transaction）の版は、集約のルート ENT-todo が持ちますが、"
        val different = head + "ENT-todo の区分 CLS-master は版の対象ではありません。ENT-todo の区分を CLS-transaction にするか、CLS-master にも optimistic-lock を指定します"
        // 親の区分を変える（確定した区分で判定する）。部分生成でも、後ろの段を作る生成でも、basic-entities が止める
        assignments(dir, "ENT-todo")
        val parent = "[{id: BDEC-203, target: ENT-todo, set: {entityClass: CLS-master}, reason: TODO を台帳にする}]"
        val stopped = plan(dir, parent)
        assertEquals(listOf(different), stopped.errors)
        assertTrue(stopped.transaction.operations.isEmpty())
        assertEquals(different, plan(dir, parent, target = "basic-operations").errors.first())
        assertEquals(different, plan(dir, parent, target = null).errors.first())
        // サンプルの割当（BDEC-003）を書き換えても、同じ組み合わせは止まる
        val parentAssignment = "target: ENT-todo, set: {entityClass: CLS-transaction}"
        assertTrue(sampleAssignments.any { parentAssignment in it })
        assignments(dir) { it.replace(parentAssignment, parentAssignment.replace("CLS-transaction", "CLS-master")) }
        assertEquals(listOf(different), plan(dir, "[]").errors)
        // 親に区分が無いときは、区分が無いことを示す
        assignments(dir, "ENT-todo")
        assertEquals(listOf(head + "ENT-todo には区分がありません。ENT-todo の区分を CLS-transaction にします"), plan(dir, "[]").errors)
        // 親の区分にも版の指定があれば通り、親は、その指定の版を持つ（子の根拠は、今までどおり、子の区分の指定）
        Files.writeString(policies, original.trimEnd() + "\n  - {id: SPC-lock-master, target: CLS-master, rule: optimistic-lock, settings: {key: revision, label: 版}, reason: 台帳も版で守る}\n")
        val both = plan(dir, parent)
        assertEquals(emptyList(), both.errors)
        val records = records(both)
        assertEquals("SPC-lock-master", records.getValue("FLD-todo.revision")["addedBy"])
        assertFalse(records.containsKey("FLD-todo.version"))
        assertTrue(rows(records.getValue("ENT-todo-task"), "origins").any { it["source"] == "SPC-optimistic-lock" && (it["value"] as Map<*, *>)["heldBy"] == "ENT-todo" })
        Files.writeString(policies, original)
        // 親が版の対象で、子が版の対象でない組み合わせは、止めない（親の版が、子の更新も守る）
        assignments(dir, "ENT-todo-task")
        val child = plan(dir, "[{id: BDEC-204, target: ENT-todo-task, set: {entityClass: CLS-master}, reason: 作業項目を台帳にする}]", target = "basic-operations")
        assertEquals(emptyList(), child.errors)
        assertEquals("SPC-optimistic-lock", records(child).getValue("FLD-todo.version")["addedBy"])
    }

    @Test
    fun `種類の違う対象へのオーバーライドを 1 つの一覧に書くと それぞれのレコードに すべて適用される`() = copy { dir ->
        // 項目・操作の入力・操作・画面・メッセージ・区分と、区分の割当（タグの割当を、サンプルの BDEC-002 から書き換える）を、1 つの decisions に並べる
        assignments(dir, "ENT-tag")
        val plan = plan(dir, "[{id: BDEC-901, target: FLD-todo.title, set: {maxLength: 60}, reason: 件名を短くする}, " +
            "{id: BDEC-902, target: PRM-register-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}, " +
            "{id: BDEC-903, target: PRM-edit-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}, " +
            "{id: BDEC-904, target: ACT-register-todo, set: {label: TODO を登録}, reason: 操作の名称}, " +
            "{id: BDEC-905, target: SCR-todo-dashboard, set: {label: TODO の一覧表}, reason: 画面の名称}, " +
            "{id: BDEC-906, target: MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります。}, reason: 文面の見直し}, " +
            "{id: BDEC-907, target: CLS-master, set: {label: マスタデータ}, reason: 区分の名称}, " +
            "{id: BDEC-908, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}]", target = null)
        assertEquals(emptyList(), plan.errors)
        fun doc(path: String) = raw(plan.outputs.single { it.document.value == path }.text)
        fun applied(record: Map<*, *>) = rows(record, "decisions").flatMap { it["by"] as List<*> }
        // 項目（basic-entities）
        val records = records(plan)
        assertEquals(60, records.getValue("FLD-todo.title")["maxLength"])
        assertEquals(listOf("BDEC-901"), corrections(records.getValue("FLD-todo.title")))
        // 区分の割当（basic-entities）。版の項目の追加先も、割り当てた区分に従う
        assertEquals("CLS-transaction", records.getValue("ENT-tag")["entityClass"])
        assertEquals(listOf("BDEC-908"), corrections(records.getValue("ENT-tag")))
        assertEquals("SPC-optimistic-lock", records.getValue("FLD-tag.version")["addedBy"])
        // 操作と操作の入力（basic-operations）
        val register = doc("design/basic/final/operations/register-todo.yaml")
        assertEquals("TODO を登録", register["label"])
        assertEquals(60, rows(register, "inputs").single { it["id"] == "PRM-register-todo.title" }["maxLength"])
        assertEquals(setOf("BDEC-902", "BDEC-904"), applied(register).toSet())
        val edit = doc("design/basic/final/operations/edit-todo.yaml")
        assertEquals(60, rows(edit, "inputs").single { it["id"] == "PRM-edit-todo.title" }["maxLength"])
        assertEquals(listOf("BDEC-903"), applied(edit))
        // 画面（basic-screens）
        val dashboard = doc("design/basic/final/screens/todo-dashboard.yaml")
        assertEquals("TODO の一覧表", dashboard["label"])
        assertEquals(listOf("BDEC-905"), applied(dashboard))
        // メッセージ（basic-messages）。メッセージのレコードに残るのは、メッセージへのオーバーライドだけ
        val messages = doc("design/basic/final/messages.yaml")
        assertEquals("未完了の作業があります。", rows(messages, "messages").single { it["id"] == "MSG-complete-todo.no-open-task" }["text"])
        assertEquals(listOf("BDEC-906"), applied(messages))
        // 区分（basic-classes）
        val master = rows(doc("design/basic/final/classes.yaml"), "classes").single { it["id"] == "CLS-master" }
        assertEquals("マスタデータ", master["label"])
        assertEquals(listOf("BDEC-907"), corrections(master))
        // 1 件でも対象が無いと、その種類のレコードを作る定義が止める（ほかの種類のオーバーライドに紛れて、読まれないことはない）
        for ((target, definition) in listOf("ENT-nothing" to "basic-entities", "FLD-todo.nothing" to "basic-entities", "OPS-todo.nothing" to "basic-entities",
            "CLS-nothing" to "basic-classes", "ACT-nothing" to "basic-operations", "PRM-register-todo.nothing" to "basic-operations",
            "SCR-nothing" to "basic-screens", "FLT-nothing.x" to "basic-screens", "SEC-nothing.x" to "basic-screens", "BTN-nothing.x" to "basic-screens")) {
            val missing = plan(dir, "[{id: BDEC-909, target: $target, set: {label: 無い対象}, reason: 検査}]", target = null)
            assertTrue(missing.errors.any { it.startsWith(definition) && "変更対象「$target」が今回の導出・追加にありません" in it && "BDEC-909" in it }, "$target: ${missing.errors}")
            assertTrue(missing.transaction.operations.isEmpty(), target)
        }
        val message = plan(dir, "[{id: BDEC-909, target: MSG-nothing, set: {text: 無い対象}, reason: 検査}]", target = null)
        assertTrue(message.errors.any { it.startsWith("basic-messages") && "変更対象「MSG-nothing」が今回の導出・追加にありません" in it && "BDEC-909" in it }, message.errors.toString())
    }

    @Test
    fun `古い形の入力と 対象にできない種類の ID は 入力バリデーションが 場所を示して止める`() = copy { dir ->
        fun stopped(plan: dev.toros.yde.workspace.GenerationPlan, vararg expected: String) {
            val first = plan.errors.firstOrNull().orEmpty()
            assertTrue(first.startsWith("basic-document-input-gate") && expected.all { it in first }, "${expected.toList()}: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
        }
        val listed = "design/basic/inputs/decisions.yaml:[decisions, 4"
        // 古い形の ID（COR-）は、ID の形で止まる。対象の種類に関係なく、どの種類のレコードを作る部分生成でも止まる
        for (target in listOf("basic-entities", "basic-classes", "basic-operations", "basic-screens", "basic-messages")) {
            stopped(plan(dir, "[{id: COR-900, target: FLD-todo.title, set: {maxLength: 60}, reason: 検査}]", target = target),
                "$listed, id]: 「オーバーライドの ID」は形式（^BDEC-\\S+\$）に一致していません（現在値: COR-900）")
        }
        // 対象にできない種類の ID（知らない接頭辞と、基本設計のレコードでも対象にできない種類＝前提 PRE-・効果 EFF-）は、対象の形で止まる
        for (target in listOf("XYZ-todo", "PRE-complete-todo.no-open-task", "EFF-complete-todo.01", "todo", "TBL-todo")) {
            stopped(plan(dir, "[{id: BDEC-900, target: $target, set: {label: 不明}, reason: 検査}]", target = null),
                "$listed, target]: 「対象」は形式（", "に一致していません（現在値: $target）")
        }
        // 同じ ID のオーバーライドは、種類の違う対象でも、文書の中の重複として止まる（サンプルの割当と同じ ID も同じ）
        stopped(plan(dir, "[{id: BDEC-900, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: BDEC-900, target: SCR-todo-dashboard, set: {label: 一覧}, reason: B}]", target = null),
            "$listed]: ID「BDEC-900」がこの文書内で重複しています", "design/basic/inputs/decisions.yaml:[decisions, 5]: ID「BDEC-900」がこの文書内で重複しています")
        stopped(plan(dir, "[{id: BDEC-001, target: MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります。}, reason: 検査}]", target = null),
            "design/basic/inputs/decisions.yaml:[decisions, 0]: ID「BDEC-001」がこの文書内で重複しています", "$listed]: ID「BDEC-001」がこの文書内で重複しています")
        // 古い形の一覧のキー（corrections）と、個別のオーバーライドの一覧に書いた方式の指定（specifications）は、スキーマに無い項目として止まる
        val file = dir.resolve(TodosSysdevFiles.DECISIONS)
        decisions(dir).entities = "[]"
        writeDecisions(dir)
        val current = Files.readString(file)
        assertTrue("decisions: [" in current && "{id: BDEC-004," in current, current)
        Files.writeString(file, current.replace("decisions: ", "corrections: "))
        stopped(Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), emptySet()), "design/basic/inputs/decisions.yaml", "corrections")
        Files.writeString(file, current)
        // ファイル全体を読めない入力（先頭の inputId が決まった値でない）は、検証されないまま、ID を読めない要素が黙って読まれなくなるので、止める
        val policies = dir.resolve(TodosSysdevFiles.POLICIES)
        for (inputId in listOf("INPUT-other", "[INPUT-basic-decisions]")) {
            Files.writeString(file, current.replace("inputId: INPUT-basic-decisions", "inputId: $inputId").replace("{id: BDEC-004,", "{id: [BDEC-004],"))
            stopped(Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), emptySet()),
                "basic-document-input-gate: 個別のオーバーライド（design/basic/inputs/decisions.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-basic-decisions にします")
        }
        Files.writeString(file, current)
        Files.writeString(policies, TodosSysdevFiles.policies(sample).replace("inputId: INPUT-basic-policies", "inputId: [INPUT-basic-policies]"))
        stopped(Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), emptySet()),
            "basic-document-input-gate: 全体の方針指定（design/basic/inputs/policies.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-basic-policies にします")
        // 区分の割当を、方式（entity-class）で書いた指定は、対応していない方式として止まり、書き直す先を示す
        Files.writeString(policies, TodosSysdevFiles.policies(sample, specifications = listOf(
            "{id: SPC-class-ENT-tag, target: ENT-tag, rule: entity-class, settings: {entityClass: CLS-master}, reason: データの役割に基づきエンティティ区分を指定する}")))
        stopped(plan(dir, "[]", target = null),
            "方式の指定 SPC-class-ENT-tag（対象 ENT-tag・方式 entity-class）は、対応していない方式です。対応している方式は、optimistic-lock（同時更新を版で検出する）です。" +
                "区分の割当は、方式ではなく、個別のオーバーライド（design/basic/inputs/decisions.yaml。対象 ENT-…、set の entityClass）で書きます")
        Files.writeString(policies, TodosSysdevFiles.policies(sample))
        assertEquals(emptyList(), plan(dir, "[]", target = null).errors, "入力を元に戻すと、止まらない")
    }

    @Test
    fun `入力のフォルダにある 読まれないファイルと 入れ替えた inputId は 検証と生成が止める`() = copy { dir ->
        fun gate(target: String?): String {
            val plan = Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOfNotNull(target))
            if (plan.errors.isNotEmpty()) assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString())
            return plan.errors.filter { it.startsWith("basic-document-input-gate") }.joinToString("\n")
        }
        fun validated() = TodosSysdevFiles.validationErrors(FileSystemDocumentStore(dir), dir).filter { it.startsWith("design/basic/inputs/") }
        // サンプルの入力（2 ファイル）は、受け皿のスキーマ basic-unread-inputs に一致しない（一致すると、必ずエラーになる）
        assertEquals(emptyList(), validated())
        assertEquals("", gate("basic-screens"))
        val unread = ": このファイルは、基本設計の入力として読まれません。基本設計で人が書く入力は、design/basic/inputs/ の policies.yaml（ドメイン・区分の定義・方式の指定）と decisions.yaml（個別のオーバーライド）の 2 ファイルです"
        val stopped = "basic-document-input-gate: 基本設計の入力のフォルダ（design/basic/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID "
        val entry = "{id: BDEC-950, target: FLD-todo.title, set: {maxLength: 60}, reason: 検証}"
        // 古い場所のファイル・名前を書き間違えたファイル・分けたファイルは、検証が場所を示し、生成は、そこに書かれた ID ごとに止まる（部分生成でも）
        for ((file, text, ids) in listOf(
            Triple("design/basic/inputs/entities/corrections.yaml", "corrections: [{id: COR-900, target: FLD-todo.title, set: {maxLength: 60}, reason: 検証}, $entry]\n", listOf("COR-900", "BDEC-950")),
            Triple("design/basic/inputs/decision.yaml", "inputId: INPUT-basic-decision\ndecisions: [$entry]\n", listOf("INPUT-basic-decision", "BDEC-950")),
            Triple("design/basic/inputs/decisions-2.yaml", "decisions: [$entry]\n", listOf("BDEC-950")),
        )) {
            val path = dir.resolve(file)
            Files.createDirectories(path.parent)
            Files.writeString(path, text)
            assertEquals(listOf(file), validated().filter { unread in it }.map { it.substringBefore(":") }, file)
            for (target in listOf(null, "basic-screens")) {
                val errors = gate(target)
                ids.forEach { assertTrue("$stopped$it）。基本設計の入力は、policies.yaml（ドメイン・区分の定義・方式の指定）と decisions.yaml（個別のオーバーライド）の 2 ファイルに書きます" in errors, "$file $target $it: $errors") }
            }
            Files.delete(path)
        }
        // ID を 1 つも持たないファイルは、検証は指摘するが、生成は止められない（入力バリデーションが読むビューの行は、ID で決まる）
        val empty = dir.resolve("design/basic/inputs/entities/corrections.yaml")
        Files.writeString(empty, "corrections: []\nspecifications: []\n")
        assertEquals(1, validated().count { unread in it })
        assertEquals("", gate("basic-screens"))
        Files.delete(empty)
        // 2 ファイルの inputId を入れ替えると、ファイル全体を読むビューの行はあるが、どちらのファイルも読めていない（検証されない）ので、止める
        val decisions = dir.resolve(TodosSysdevFiles.DECISIONS)
        val policies = dir.resolve(TodosSysdevFiles.POLICIES)
        val original = Files.readString(decisions) to Files.readString(policies)
        Files.writeString(decisions, original.first.replace("inputId: INPUT-basic-decisions", "inputId: INPUT-basic-policies") + "  - {id: [BDEC-900], target: FLD-todo.title, set: {maxLength: 60}, reason: 検証}\n")
        Files.writeString(policies, original.second.replace("inputId: INPUT-basic-policies", "inputId: INPUT-basic-decisions"))
        gate(null).let { errors ->
            assertTrue("basic-document-input-gate: 個別のオーバーライド（design/basic/inputs/decisions.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-basic-decisions にします" in errors, errors)
            assertTrue("basic-document-input-gate: 全体の方針指定（design/basic/inputs/policies.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-basic-policies にします" in errors, errors)
        }
        Files.writeString(decisions, original.first)
        Files.writeString(policies, original.second)
        assertEquals(emptyList(), Generators.plan(WorkspaceSession(FileSystemDocumentStore(dir)), setOf("basic-screens")).errors, "入力を元に戻すと、止まらない")
    }

    @Test
    fun `文字を書く場所に書いた配列とマップと数は 入力バリデーションが 入力の ID と場所を示して止める`() = copy { dir ->
        val tail = "は、文字で書きます（数・真偽値・配列・マップは書けません）"
        // エラーの一覧は、入力バリデーションのエラー 1 件（指摘は 1 行だけで、その行に、場所と文面がある）と、それに依存する定義の「依存先の生成が成功していません」だけ。
        // 定義のエラー（equals の比べる値に配列・マップが届いた）にも、別の指摘（入力の名前が無い、など）にもならない
        fun single(plan: dev.toros.yde.workspace.GenerationPlan, expected: String, label: String, others: List<String> = emptyList()) {
            val lines = plan.errors.firstOrNull().orEmpty().lines()
            assertEquals("basic-document-input-gate.input: \$validate: 検査に失敗しました", lines.first(), "$label: ${plan.errors}")
            // 指摘の行は、文字で書く場所の 1 行（場所・文面・説明）と、others（値を読めないために、本体の構造の検証が出す行）だけ
            assertEquals(others, lines.drop(1).dropLast(1), "$label: ${plan.errors}")
            assertTrue("$expected — " in lines.last(), "$label: ${plan.errors}")
            assertTrue(plan.errors.size > 1 && plan.errors.drop(1).all { "依存先の生成が成功していません（" in it }, "$label: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), label)
        }
        fun stopped(target: String, expected: String, label: String, others: List<String> = emptyList()) = single(plan(dir, "[]", target = target), expected, label, others)
        // 方式の指定（SPC-）: 設定・対象・方式・理由
        val input = dir.resolve(TodosSysdevFiles.POLICIES)
        val original = Files.readString(input)
        val lock = "design/basic/inputs/policies.yaml:[specifications, 0]: 方式の指定 SPC-optimistic-lock の"
        val settings = "    settings:\n      key: version\n      label: 版\n"
        assertTrue(settings in original)
        listOf("[version]", "{a: version}", "1", "true").forEach { key ->
            Files.writeString(input, original.replace(settings, "    settings:\n      key: $key\n      label: 版\n"))
            stopped("basic-entities", lock + "設定 settings.key（追加する版の項目のキー）" + tail, "key: $key")
        }
        listOf("[版]", "{a: 版}", "1").forEach { label ->
            Files.writeString(input, original.replace(settings, "    settings:\n      key: version\n      label: $label\n"))
            stopped("basic-entities", lock + "設定 settings.label（追加する版の項目の名称）" + tail, "label: $label")
        }
        listOf("[CLS-transaction]", "{a: CLS-transaction}").forEach { target ->
            Files.writeString(input, original.replace("    target: CLS-transaction\n", "    target: $target\n"))
            stopped("basic-entities", lock + "対象（target）" + tail, "target: $target")
        }
        Files.writeString(input, original.replace("    rule: optimistic-lock\n", "    rule: [optimistic-lock]\n"))
        stopped("basic-entities", lock + "方式（rule）" + tail, "rule")
        Files.writeString(input, original.replace(Regex("(?m)^    reason: 同じ TODO.*$"), "    reason: [x]"))
        stopped("basic-entities", lock + "理由（reason）" + tail, "reason")
        Files.writeString(input, original)
        // 区分の割当（サンプルの個別のオーバーライド BDEC-001 の set.entityClass）: 区分の ID
        listOf("[CLS-master]", "{a: CLS-master}", "1").forEach { entityClass ->
            assignments(dir) { it.replace("target: ENT-category, set: {entityClass: CLS-master}", "target: ENT-category, set: {entityClass: $entityClass}") }
            stopped("basic-entities", "input-gate.yaml:[decisions, 0]: オーバーライド BDEC-001（対象 ENT-category の entityClass）は受け付けません。entityClass は、区分の ID（CLS-…）を文字で書きます（空文字・数・真偽値・配列・マップ・null は書けません）", "entityClass: $entityClass")
        }
        assignments(dir)
        // 個別のオーバーライド（BDEC-）: 対象と理由。この試験のオーバーライドは、サンプルの区分の割当 4 件の後ろ（[decisions, 4]）
        val listed = "design/basic/inputs/decisions.yaml:[decisions, 4]: "
        listOf("[FLD-todo.title]", "{a: FLD-todo.title}").forEach { target ->
            // 対象が文字でないオーバーライドの属性の行は作らない（入力の名前が無い、という指摘を重ねない）
            single(plan(dir, "[{id: BDEC-900, target: $target, set: {maxLength: 50}, reason: 検査}]"), listed + "オーバーライド BDEC-900 の対象（target）$tail", target)
        }
        single(plan(dir, "[{id: BDEC-900, target: FLD-todo.title, set: {maxLength: 50}, reason: {a: 検査}}]"),
            listed + "オーバーライド BDEC-900 の理由（reason）$tail", "reason")
        // 追加（ADD-）: 追加するもの・理由と、区分の ID・名前・名称・説明
        mapOf(
            "{id: ADD-900, kind: [class], reason: 検査, class: {designId: CLS-x, name: x, label: X}}" to " kind（追加するもの）",
            "{id: ADD-900, kind: class, reason: [検査], class: {designId: CLS-x, name: x, label: X}}" to "理由（reason）",
            "{id: ADD-900, kind: class, reason: 検査, class: {designId: [CLS-x], name: x, label: X}}" to "区分の ID（class.designId）",
            "{id: ADD-900, kind: class, reason: 検査, class: {designId: CLS-x, name: [x], label: X}}" to "区分の名前（class.name）",
            "{id: ADD-900, kind: class, reason: 検査, class: {designId: CLS-x, name: x, label: [X]}}" to "区分の名称（class.label）",
            "{id: ADD-900, kind: class, reason: 検査, class: {designId: CLS-x, name: x, label: X, description: {a: b}}}" to "区分の説明（class.description）",
        ).forEach { (addition, place) ->
            Files.writeString(input, TodosSysdevFiles.policies(sample, additions = listOf(addition)))
            // 追加するもの（kind）が読めないと、本体の構造の検証も、値の型（選択肢に配列）と、kind ごとの項目を指摘する
            val others = if ("kind: [class]" in addition) listOf(
                "design/basic/inputs/policies.yaml:[additions, 2, kind]: 「追加するもの」は選択肢から 1 つを書きます（配列が書かれています）",
                "design/basic/inputs/policies.yaml:[additions, 2, class]: 「class」は「追加するもの」が class のときのみ使用できます",
            ) else emptyList()
            stopped("basic-classes", "design/basic/inputs/policies.yaml:[additions, 2]: 追加 ADD-900 の$place$tail", addition, others)
        }
        Files.writeString(input, original)
        // 操作と入力へのオーバーライド（ACT-・PRM-）: 対象・ID・理由。ID が文字でない要素は、ID を示せないので、場所（何番目か）だけを示す
        mapOf(
            "{id: BDEC-900, target: {a: PRM-register-todo.title}, set: {maxLength: 50}, reason: 検査}" to "オーバーライド BDEC-900 の対象（target）",
            "{id: BDEC-900, target: [PRM-register-todo.title], set: {maxLength: 50}, reason: 検査}" to "オーバーライド BDEC-900 の対象（target）",
            "{id: BDEC-900, target: PRM-register-todo.title, set: {maxLength: 50}, reason: [検査]}" to "オーバーライド BDEC-900 の理由（reason）",
            "{id: [BDEC-900], target: PRM-register-todo.title, set: {maxLength: 50}, reason: 検査}" to "オーバーライドの ID（id）",
        ).forEach { (correction, place) ->
            operationCorrections(dir, "[$correction]")
            stopped("basic-operations", listed + place + tail, correction)
        }
        operationCorrections(dir, "[]")
        // 画面とメッセージへのオーバーライド（SCR-・MSG-）: 対象と、置き換える値
        single(plan(dir, "[{id: BDEC-900, target: [SCR-add-category], set: {label: 分類}, reason: 検査}]", target = "basic-screens"),
            listed + "オーバーライド BDEC-900 の対象（target）$tail", "画面の対象")
        single(plan(dir, "[{id: BDEC-900, target: SCR-add-category, set: {label: [分類]}, reason: 検査}]", target = "basic-screens"),
            listed + "オーバーライド BDEC-900 の名称（set.label）$tail", "画面の名称")
        single(plan(dir, "[{id: BDEC-900, target: [MSG-add-category.done], set: {text: 追加しました}, reason: 検査}]", target = "basic-messages"),
            listed + "オーバーライド BDEC-900 の対象（target）$tail", "メッセージの対象")
        single(plan(dir, "[{id: BDEC-900, target: MSG-add-category.done, set: {text: [追加しました]}, reason: 検査}]", target = "basic-messages"),
            listed + "オーバーライド BDEC-900 のテキスト（set.text）$tail", "メッセージのテキスト")
        // 直した後は、何も止まらない（入力を元に戻した）
        assertEquals(emptyList(), plan(dir, "[]", target = "basic-operations").errors)
    }

    @Test
    fun `項目の制約だけを狭めて 操作の入力が項目より緩くなると 直し方を示して止まる`() = copy { dir ->
        // 項目の値の制約のオーバーライドは、操作の入力（PRM-）には届かない。入力が通した値を項目に保存できなくなるので、basic-operations の検査（checks）が止める
        val narrowed = "[{id: BDEC-201, target: FLD-todo.title, set: {maxLength: 60}, reason: 項目だけを狭める}]"
        val plan = plan(dir, narrowed, target = "basic-operations")
        assertEquals(
            listOf("PRM-register-todo.title", "PRM-edit-todo.title").map { input ->
                "basic-operations: 操作の入力 $input（maxLength: 100）が、書き込み先の項目 FLD-todo.title（maxLength: 60）より緩い制約です。入力が通した値を、項目に保存できません。" +
                    "項目の値の制約のオーバーライドは、操作の入力には届きません。個別のオーバーライド（design/basic/inputs/decisions.yaml。対象 $input）でも、maxLength を 60 に狭めます"
            },
            plan.errors,
        )
        assertTrue(plan.outputs.none { it.generator == "basic-operations" })
        assertTrue(plan.transaction.operations.isEmpty())
        // 文面のとおりに、操作へのオーバーライドで入力も同じ値に狭めると通る
        operationCorrections(dir, "[{id: BDEC-801, target: PRM-register-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}, " +
            "{id: BDEC-802, target: PRM-edit-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}]")
        assertEquals(emptyList(), plan(dir, narrowed, target = "basic-operations").errors)
        // 制約を持たない入力（指定なし）と、配列の中の項目・子のエンティティの項目へ書く入力も、同じ検査の対象
        val nested = plan(dir, "[{id: BDEC-201, target: FLD-todo.comments.item.body, set: {maxLength: 500}, reason: コメントの長さ}, " +
            "{id: BDEC-202, target: FLD-todo-task.title, set: {maxLength: 50}, reason: 作業の件名}, {id: BDEC-203, target: FLD-category.name, set: {minLength: 2}, reason: 分類の名前}]", target = "basic-operations")
        for (expected in listOf(
            listOf("PRM-add-todo-comment.body（maxLength: 指定なし）", "FLD-todo.comments.item.body（maxLength: 500）"),
            listOf("PRM-edit-todo-comment.body（maxLength: 指定なし）", "FLD-todo.comments.item.body（maxLength: 500）"),
            listOf("PRM-add-todo-task.title（maxLength: 100）", "FLD-todo-task.title（maxLength: 50）"),
            listOf("PRM-add-category.name（minLength: 1）", "FLD-category.name（minLength: 2）", "minLength を 2 に狭めます"),
        )) assertTrue(nested.errors.any { error -> expected.all { it in error } }, "$expected: ${nested.errors}")
    }

    @Test
    fun `値の種類が合わない属性は 部分生成でも 属性と書き方を示して止まる`() = copy { dir ->
        fun stopped(definition: String, target: String, attribute: String, expected: String) =
            "$definition: オーバーライド BDEC-900（対象 $target の $attribute）は受け付けません。$attribute は、$expected"
        val number = "数で書きます（引用符を付けた文字・配列・マップ・null は書けません）"
        val text = "文字で書きます（空文字・数・真偽値・配列・マップ・null は書けません）"
        val flag = "true か false で書きます（引用符を付けた文字・配列・マップ・null は書けません）"
        // 項目（FLD-）の値の制約: basic-entities の検査（checks）が止める。値の種類が合わない属性は、ほかの検査（緩い値・基底の種類）を重ねて報告しない
        // （数・真偽値で書く値に書いた配列とマップは、下のとおり、入力のスキーマが先に止める）
        for ((change, attribute, expected) in listOf(
            Triple("FLD-todo.title, set: {maxLength: '50'}", "maxLength", number),
            Triple("FLD-todo.title, set: {min: null}", "min", number),
            Triple("FLD-todo.title, set: {pattern: [a]}", "pattern", text),
            Triple("FLD-todo.title, set: {pattern: 5}", "pattern", text),
            Triple("FLD-todo.title, set: {pattern: ''}", "pattern", text),
            Triple("FLD-todo.title, set: {format: [a]}", "format", text),
            Triple("FLD-todo.title, set: {format: null}", "format", text),
            Triple("FLD-todo.title, set: {required: null}", "required", flag),
        )) {
            val plan = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]")
            assertEquals(listOf(stopped("basic-entities", "FLD-todo.title", attribute, expected)), plan.errors, change)
            assertTrue(plan.transaction.operations.isEmpty(), change)
        }
        // 真偽値・数で書く値に書いた、種類の違う値（文字・空文字・引用符を付けた真偽値と、配列・マップ）は、入力のスキーマ（set の値の型）が先に止める。
        // basic-entities・basic-operations の検査には届かない（入力バリデーションで止まるので、どの部分生成でも止まる。下の「set のキーと値の型は…」）
        fun typed(key: String, message: String) = "basic-document-input-gate.input: \$validate: 検査に失敗しました\ndesign/basic/inputs/decisions.yaml:[decisions, 4, set, $key]: $message"
        for ((change, key, message) in listOf(
            Triple("FLD-todo.title, set: {maxLength: abc}", "maxLength", "「最大の長さ」は数値である必要があります（現在値: abc）"),
            Triple("FLD-todo.title, set: {max: ''}", "max", "「最大」は数値である必要があります（現在値: ）"),
            Triple("FLD-todo.title, set: {required: abc}", "required", "「必須」は真偽値である必要があります（現在値: abc）"),
            Triple("FLD-todo.title, set: {required: 'true'}", "required", "「必須」は真偽値である必要があります（現在値: true）"),
            Triple("FLD-todo.title, set: {maxLength: [1]}", "maxLength", "「最大の長さ」は数値である必要があります（配列が書かれています）"),
            Triple("FLD-todo.title, set: {minLength: {a: 1}}", "minLength", "「最小の長さ」は数値である必要があります（マップが書かれています）"),
            Triple("FLD-todo.title, set: {max: [10]}", "max", "「最大」は数値である必要があります（配列が書かれています）"),
            Triple("FLD-todo.title, set: {required: [true]}", "required", "「必須」は真偽値である必要があります（配列が書かれています）"),
            Triple("FLD-todo.title, set: {required: {a: true}}", "required", "「必須」は真偽値である必要があります（マップが書かれています）"),
        )) {
            val plan = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]")
            assertEquals(typed(key, message), plan.errors.firstOrNull(), change)
            assertTrue(plan.errors.drop(1).all { "依存先の生成が成功していません（" in it }, "$change: ${plan.errors}")
            assertTrue(plan.transaction.operations.isEmpty(), change)
        }
        // 名称・説明・区分（FLD-・ENT-・CLS-・OPS-）: 入力バリデーションが止める
        for ((change, expected) in listOf(
            "FLD-todo.title, set: {label: [a]}" to "オーバーライド BDEC-900（対象 FLD-todo.title の label）は受け付けません。名称（label）は、文字で書きます（数・真偽値・配列・マップは書けません）",
            "FLD-todo.title, set: {label: 5}" to "オーバーライド BDEC-900（対象 FLD-todo.title の label）は受け付けません。名称（label）は、文字で書きます",
            "FLD-todo.title, set: {description: {a: 1}}" to "オーバーライド BDEC-900（対象 FLD-todo.title の description）は受け付けません。説明（description）は、文字で書きます（数・真偽値・配列・マップ・null は書けません）",
            "ENT-todo, set: {label: [a]}" to "オーバーライド BDEC-900（対象 ENT-todo の label）は受け付けません。名称（label）は、文字で書きます",
            "ENT-todo, set: {description: null}" to "オーバーライド BDEC-900（対象 ENT-todo の description）は受け付けません。説明（description）は、文字で書きます",
            "ENT-todo, set: {entityClass: [CLS-master]}" to "オーバーライド BDEC-900（対象 ENT-todo の entityClass）は受け付けません。entityClass は、区分の ID（CLS-…）を文字で書きます",
            "CLS-master, set: {description: true}" to "オーバーライド BDEC-900（対象 CLS-master の description）は受け付けません。説明（description）は、文字で書きます",
            "OPS-todo.register-todo, set: {label: {a: b}}" to "オーバーライド BDEC-900（対象 OPS-todo.register-todo の label）は受け付けません。名称（label）は、文字で書きます",
        )) {
            val errors = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]").errors
            assertTrue(errors.any { it.startsWith("basic-document-input-gate") && expected in it }, "$change: $errors")
        }
        // 操作と入力（ACT-・PRM-）: 文字で書く値に書いた配列とマップと、引用符を付けた数は、basic-operations の検査（checks）が止める
        // （真偽値・数で書く値に書いた、種類の違う値と、配列・マップは、項目と同じく、入力のスキーマが先に止める）
        for ((change, target, attribute, expected) in listOf(
            listOf("PRM-register-todo.title, set: {pattern: [a]}", "PRM-register-todo.title", "pattern", text),
            listOf("PRM-register-todo.title, set: {label: [a]}", "PRM-register-todo.title", "label", "文字で書きます（数・真偽値・配列・マップ・null は書けません）"),
            listOf("ACT-register-todo, set: {description: {a: 1}}", "ACT-register-todo", "description", "文字で書きます（数・真偽値・配列・マップ・null は書けません）"),
            listOf("PRM-register-todo.title, set: {maxLength: '50'}", "PRM-register-todo.title", "maxLength", number),
        )) {
            operationCorrections(dir, "[{id: BDEC-900, target: $change, reason: 検査}]")
            assertEquals(listOf(stopped("basic-operations", target, attribute, expected)), plan(dir, "[]", target = "basic-operations").errors, change)
        }
        for ((set, key, message) in listOf(
            Triple("{maxLength: abc}", "maxLength", "「最大の長さ」は数値である必要があります（現在値: abc）"),
            Triple("{maxLength: [200]}", "maxLength", "「最大の長さ」は数値である必要があります（配列が書かれています）"),
            Triple("{required: {a: 1}}", "required", "「必須」は真偽値である必要があります（マップが書かれています）"),
        )) {
            operationCorrections(dir, "[{id: BDEC-900, target: PRM-register-todo.title, set: $set, reason: 検査}]")
            assertEquals(typed(key, message), plan(dir, "[]", target = "basic-operations").errors.firstOrNull(), set)
        }
    }

    @Test
    fun `set のキーと値の型は 入力のスキーマが止め 検証でも どの部分生成でも 同じ入力が止まる`() = copy { dir ->
        val file = TodosSysdevFiles.DECISIONS
        fun listed(entries: List<String>) = entries.mapIndexed { index, entry -> "{id: BDEC-9${"%02d".format(index + 1)}, target: $entry, reason: 検査}" }.joinToString(", ", "[", "]")
        fun gate(plan: dev.toros.yde.workspace.GenerationPlan) = plan.errors.filter { it.startsWith("basic-document-input-gate") }.joinToString("\n")
            .also { assertTrue(plan.transaction.operations.isEmpty(), plan.errors.toString()) }
        // 検証（yde validate と同じ検査。生成を通さない）の、個別のオーバーライドのファイルのエラー
        fun validated() = TodosSysdevFiles.validationErrors(FileSystemDocumentStore(dir), dir).filter { it.startsWith("$file:") }
        assertEquals(emptyList(), validated(), "サンプルのままなら、指摘は無い")
        // (1) 真偽値・数で書く値に書いた、種類の違う値。操作の入力（PRM-）も、項目（FLD-）も、set の値の型が止める。
        // 操作のレコードを作らない部分生成（basic-entities・basic-classes など）でも、検証でも止まる（6-2 より前の、操作の入力と同じ範囲）
        val typed = listOf(
            Triple("PRM-register-todo.title, set: {maxLength: abc}", "maxLength", "「最大の長さ」は数値である必要があります（現在値: abc）"),
            Triple("PRM-register-todo.details, set: {required: 'yes'}", "required", "「必須」は真偽値である必要があります（現在値: yes）"),
            Triple("PRM-register-todo.due, set: {multiline: abc}", "multiline", "「複数行」は真偽値である必要があります（現在値: abc）"),
            Triple("PRM-edit-todo.summary, set: {min: abc}", "min", "「最小」は数値である必要があります（現在値: abc）"),
            Triple("PRM-cancel-todo.reason, set: {max: abc}", "max", "「最大」は数値である必要があります（現在値: abc）"),
            Triple("PRM-complete-todo.result, set: {minLength: abc}", "minLength", "「最小の長さ」は数値である必要があります（現在値: abc）"),
            Triple("PRM-edit-todo.title, set: {multiline: 'true'}", "multiline", "「複数行」は真偽値である必要があります（現在値: true）"),
            Triple("FLD-todo.title, set: {maxLength: abc}", "maxLength", "「最大の長さ」は数値である必要があります（現在値: abc）"),
            Triple("FLD-todo.summary, set: {required: 'true'}", "required", "「必須」は真偽値である必要があります（現在値: true）"),
        )
        for (target in listOf(null, "basic-entities", "basic-classes", "basic-operations", "basic-screens", "basic-messages")) {
            val stopped = gate(plan(dir, listed(typed.map { it.first }), target = target))
            typed.forEachIndexed { index, (entry, key, message) ->
                assertTrue("$file:[decisions, ${4 + index}, set, $key]: $message" in stopped, "$target・$entry: $stopped")
            }
        }
        validated().let { errors ->
            typed.forEachIndexed { index, (entry, key, message) -> assertTrue("$file:decisions[${4 + index}].set.$key: $message" in errors, "$entry: $errors") }
        }
        // (2) 知らないキーと、ほかの種類のキー。set に並べたキー（すべての種類の合併）に無いキーは「スキーマに定義されていない項目」、
        // 対象の種類に無いキーは、種類ごとの条件（set-fits-…）が、検証でも止める（生成では、行の検査も、属性の名前を示して止める）
        val keys = listOf(
            "FLD-todo.title, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "ENT-todo, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "CLS-master, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "OPS-todo.register-todo, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "ACT-register-todo, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "PRM-register-todo.title, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "SCR-todo-dashboard, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "FLT-todo-dashboard.category, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "SEC-todo-dashboard.all, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "BTN-todo.edit-todo, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "MSG-complete-todo.no-open-task, set: {foo: 1}" to "スキーマに定義されていない項目です: foo",
            "ENT-todo, set: {maxLength: 5}" to "オーバーライド BDEC-912 の set に、エンティティ（ENT-）では置き換えられない属性があります。エンティティで置き換えられるのは、label・description・entityClass（区分の割当）です",
            "FLD-todo.title, set: {multiline: true}" to "オーバーライド BDEC-913 の set に、項目（FLD-）では置き換えられない属性があります",
            "FLD-todo.title, set: {entityClass: CLS-master}" to "オーバーライド BDEC-914 の set に、項目（FLD-）では置き換えられない属性があります",
            "FLD-todo.title, set: {type: TYP-common.文章}" to "オーバーライド BDEC-915 は受け付けません。項目の型（参照先 type・基底の種類 base）の変更は、オーバーライドではなく、業務モデル（.yde/schemas/business）を直します",
            "CLS-master, set: {entityClass: CLS-master}" to "オーバーライド BDEC-916 の set に、区分（CLS-）・エンティティの操作（OPS-）では置き換えられない属性があります。置き換えられるのは、label・description です",
            "OPS-todo.register-todo, set: {required: true}" to "オーバーライド BDEC-917 の set に、区分（CLS-）・エンティティの操作（OPS-）では置き換えられない属性があります",
            "ACT-register-todo, set: {maxLength: 5}" to "操作（ACT-）で置き換えられるのは、名称・説明・入力の送り方です（入力の制約と選択肢は、入力 PRM- を対象にします）",
            "ACT-register-todo, set: {url: /x}" to "オーバーライド BDEC-919 の set に、操作（ACT-）・操作の入力（PRM-）では置き換えられない属性があります",
            "PRM-register-todo.title, set: {submit: x}" to "入力の送り方（submit）は、操作（ACT-）を対象にします",
            "PRM-register-todo.title, set: {unique: true}" to "オーバーライド BDEC-921 の set に、操作（ACT-）・操作の入力（PRM-）では置き換えられない属性があります",
            "SCR-todo-dashboard, set: {maxLength: 5}" to "オーバーライド BDEC-922 の set に、画面（SCR-）・絞り込み（FLT-）・セクションと表（SEC-）・ボタン（BTN-）では置き換えられない属性があります",
            "FLT-todo-dashboard.category, set: {url: /x}" to "絞り込み（FLT-）・セクションと表（SEC-）・ボタン（BTN-）で置き換えられるのは、名称だけです",
            "SEC-todo-dashboard.all, set: {text: x}" to "オーバーライド BDEC-924 の set に、画面（SCR-）・絞り込み（FLT-）・セクションと表（SEC-）・ボタン（BTN-）では置き換えられない属性があります",
            "BTN-todo.edit-todo, set: {submit: x}" to "オーバーライド BDEC-925 の set に、画面（SCR-）・絞り込み（FLT-）・セクションと表（SEC-）・ボタン（BTN-）では置き換えられない属性があります",
            "MSG-complete-todo.no-open-task, set: {label: x}" to "オーバーライド BDEC-926 の set に、メッセージ（MSG-）では置き換えられない属性があります。メッセージで置き換えられるのは、text（テキスト）です",
            "TYP-text, set: {maxLength: 5}" to "オーバーライド BDEC-927 は受け付けません。型（TYP-）の制約と説明は、オーバーライドではなく、業務モデル（.yde/schemas/business）を直します",
            "CRUD-todo.register-todo, set: {label: x}" to "オーバーライド BDEC-928 は受け付けません。書込（CRUD-）には、置き換えられる属性がありません",
        )
        assertEquals(28, keys.size)
        plan(dir, listed(keys.map { it.first }), target = "basic-classes").let { plan ->
            val lines = gate(plan).lines()
            keys.forEachIndexed { index, (entry, message) ->
                assertTrue(lines.any { it.startsWith("$file:[decisions, ${4 + index}") && message in it }, "$entry: $lines")
            }
            // 生成では、行の検査（スキーマ basic-input-gate）も、属性の名前を示して止める（同じ入力が 2 行になる）
            assertTrue(lines.any { it.startsWith("input-gate.yaml:") && "オーバーライド BDEC-922（対象 SCR-todo-dashboard の maxLength）は、未対応の属性です" in it }, lines.toString())
        }
        validated().let { errors ->
            keys.forEachIndexed { index, (entry, message) ->
                assertTrue(errors.any { it.startsWith("$file:decisions[${4 + index}]") && message in it }, "$entry: $errors")
            }
        }
        // (3) 対象の種類に合うキーだけなら、検証は、どの種類でも指摘しない（種類ごとの条件が、正しいキーを止めない）
        val valid = listOf(
            "ENT-tag, set: {label: 札, description: 説明, entityClass: CLS-master}",
            "FLD-todo.summary, set: {label: 概要, description: 説明, required: true, default: なし, minLength: 1, maxLength: 50, pattern: '.*', format: text, unique: false}",
            "FLD-todo.priority, set: {values: [HIGH, LOW]}", "FLD-todo-task.sort, set: {min: 1, max: 10}",
            "CLS-master, set: {label: マスタ, description: 説明}", "OPS-todo.register-todo, set: {label: 登録, description: 説明}",
            "ACT-edit-todo, set: {label: 編集, description: 説明, submit: 保存}",
            "PRM-register-todo.summary, set: {label: 概要, description: 説明, required: true, default: なし, minLength: 1, maxLength: 50, pattern: '.*', format: text, multiline: true, initial: なし}",
            "PRM-register-todo.priority, set: {values: [HIGH, LOW]}", "PRM-add-todo-task.sort, set: {min: 1, max: 10}",
            "SCR-todo, set: {label: 詳細, description: 説明, url: /todos-x}", "SCR-complete-todo, set: {executeRequest: POST /x, backRequest: POST /y}", "SCR-complete-todo.input, set: {request: GET /x}",
            "FLT-todo-dashboard.category, set: {label: 分類}", "SEC-todo-dashboard.all, set: {label: すべて}", "BTN-todo.edit-todo, set: {label: 直す}",
            "MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります。}",
        )
        decisions(dir).entities = listed(valid)
        writeDecisions(dir)
        assertEquals(emptyList(), validated())
        // (4) 空の set。対象が在っても無くても、検証でも、どの部分生成でも止まる（対象の無いオーバーライドが、何も言われずに通ることはない）
        val empty = listOf("MSG-nothing, set: {}", "FLD-todo.title, set: {}", "SCR-todo-dashboard, set: {}", "TYP-text, set: {}", "CRUD-nothing, set: {}")
        for (target in listOf(null, "basic-messages")) {
            val lines = gate(plan(dir, listed(empty), target = target)).lines()
            empty.forEachIndexed { index, entry ->
                assertTrue(lines.any { it.startsWith("$file:[decisions, ${4 + index}]: オーバーライド BDEC-90${index + 1} の set が空です。置き換える属性を 1 つ以上書きます") }, "$target・$entry: $lines")
            }
        }
        validated().let { errors ->
            empty.forEachIndexed { index, entry -> assertTrue(errors.any { it.startsWith("$file:decisions[${4 + index}]: オーバーライド BDEC-90${index + 1} の set が空です") }, "$entry: $errors") }
        }
        // 直した後は、何も止まらない
        assertEquals(emptyList(), plan(dir, "[]", target = "basic-classes").errors)
        assertEquals(emptyList(), validated())
    }

    @Test
    fun `適用後の値の制約に合わない初期値と 基底の種類に合わない初期値は 止まる`() = copy(extra = true) { dir ->
        fun unfit(target: String, issue: String) = "basic-entities: オーバーライド BDEC-900（対象 $target）を適用すると、初期値が、項目の値の制約に合わなくなります: 「初期値」$issue。" +
            "初期値（default）か、値の制約のオーバーライドを直します"
        fun rejected(target: String, reason: String) = "basic-entities: オーバーライド BDEC-900（対象 $target の default）は受け付けません。$reason"
        for ((change, expected) in listOf(
            // オーバーライドした初期値が、業務モデルの値の制約に合わない
            "FLD-extra.count, set: {default: 0}" to unfit("FLD-extra.count", "は 1 以上で入力してください（現在値: 0）"),
            "FLD-extra.code, set: {default: abcdefghijklmnop}" to unfit("FLD-extra.code", "は 10 文字以内で入力してください（現在 16 文字）"),
            // 業務モデルの初期値が、オーバーライドで狭めた値の制約に合わなくなる（qty の初期値は 5、blank の初期値は x）
            "FLD-extra.qty, set: {min: 6}" to unfit("FLD-extra.qty", "は 6 以上で入力してください（現在値: 5）"),
            "FLD-extra.qty, set: {max: 4}" to unfit("FLD-extra.qty", "は 4 以下で入力してください（現在値: 5）"),
            "FLD-extra.blank, set: {minLength: 2}" to unfit("FLD-extra.blank", "は 2 文字以上で入力してください（現在 1 文字）"),
            // 初期値と値の制約を、一緒にオーバーライドした結果で比べる
            "FLD-extra.count, set: {default: 5, max: 4}" to unfit("FLD-extra.count", "は 4 以下で入力してください（現在値: 5）"),
            "FLD-extra.code, set: {default: abc, pattern: '^[0-9]+\$'}" to unfit("FLD-extra.code", "は形式（^[0-9]+\$）に一致していません（現在値: abc）"),
            // 値の種類: 文字の項目に数・真偽値、数の項目に、数として読める文字
            "FLD-extra.code, set: {default: 12345}" to rejected("FLD-extra.code", "基底の種類が string の項目の初期値は、文字で書きます（数と真偽値は、引用符を付けて文字にします）"),
            "FLD-extra.code, set: {default: true}" to rejected("FLD-extra.code", "基底の種類が string の項目の初期値は、文字で書きます（数と真偽値は、引用符を付けて文字にします）"),
            "FLD-extra.count, set: {default: '1'}" to rejected("FLD-extra.count", "基底の種類が int の項目の初期値は、数で書きます（引用符を付けた文字は書けません）"),
            "FLD-extra.ratio, set: {default: '0.5'}" to rejected("FLD-extra.ratio", "基底の種類が number の項目の初期値は、数で書きます（引用符を付けた文字は書けません）"),
            // 配列・マップ・object の項目に、値 1 つ
            "FLD-extra.list, set: {default: abc}" to rejected("FLD-extra.list", "基底の種類が array の項目の初期値は、配列で書きます（値 1 つとマップは書けません）"),
            "FLD-extra.nested, set: {default: 5}" to rejected("FLD-extra.nested", "基底の種類が array の項目の初期値は、配列で書きます（値 1 つとマップは書けません）"),
            "FLD-extra.left, set: {default: abc}" to rejected("FLD-extra.left", "基底の種類が object の項目の初期値は、マップで書きます（値 1 つと配列は書けません）"),
            "FLD-extra.left, set: {default: [a]}" to rejected("FLD-extra.left", "基底の種類が object の項目の初期値は、マップで書きます（値 1 つと配列は書けません）"),
        )) {
            val plan = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]")
            assertEquals(listOf(expected), plan.errors, change)
            assertTrue(plan.transaction.operations.isEmpty(), change)
        }
        // 値の制約に合う初期値は通る（初期値も一緒に直せば、狭めた制約も通る）
        val records = records(dir, "[{id: BDEC-900, target: FLD-extra.qty, set: {min: 6, default: 7}, reason: 検査}, {id: BDEC-901, target: FLD-extra.count, set: {default: 10}, reason: 検査}, " +
            "{id: BDEC-902, target: FLD-extra.code, set: {default: '12345'}, reason: 検査}]")
        assertEquals(7, records.getValue("FLD-extra.qty")["default"])
        assertEquals(10, records.getValue("FLD-extra.count")["default"])
        assertEquals("12345", records.getValue("FLD-extra.code")["default"])
    }

    // --- 選択肢を絞るオーバーライド（set の values＝残す値の一覧） ---

    /** この試験の、操作と操作の入力へのオーバーライド（フロー形式の一覧）を、コピーの個別のオーバーライドの一覧に書く。 */
    private fun operationCorrections(dir: Path, corrections: String) {
        decisions(dir).operations = corrections
        writeDecisions(dir)
    }
    /** 試験用のエンティティ型 choice（選択肢の項目・データ制約・操作）と、それを読む一覧・クロス集計を、業務モデルに追加したコピー。 */
    private fun copyChoice(block: (Path) -> Unit) = copy { dir ->
        Files.writeString(dir.resolve(".yde/schemas/business/choice.yaml"), choiceSchema + "\n")
        Files.writeString(dir.resolve(".yde/views/business/choice-by-level.yaml"), choiceView + "\n")
        Files.writeString(dir.resolve(".yde/views/business/choice-level-matrix.yaml"), choiceMatrix + "\n")
        val dashboard = dir.resolve(".yde/views/business/todo-dashboard.yaml")
        val sections = Files.readString(dashboard)
        assertTrue("  - id: all\n" in sections)
        Files.writeString(dashboard, sections.replace("  - id: all\n", choiceSections + "\n  - id: all\n"))
        block(dir)
    }

    @Test
    fun `選択肢を絞るオーバーライドは 残す値だけを業務モデルの順と表示名でレコードに残し 詳細画面と DDL の CHECK まで届く`() = copy { dir ->
        // 状態の履歴の「前の状態」（実行時に、いまの状態を写す値）を、遷移の元になる状態だけに絞る。残す値は、書いた順でなく、業務モデルの順に並ぶ
        decisions(dir).entities = "[{id: BDEC-201, target: FLD-todo.history.item.from, set: {values: [SUSPENDED, OPEN, IN_PROGRESS]}, reason: 遷移の元になる状態だけ}]"
        writeDecisions(dir)
        val session = WorkspaceSession(FileSystemDocumentStore(dir))
        val plan = Generators.plan(session, emptySet())
        val records = records(plan)
        val from = records.getValue("FLD-todo.history.item.from")
        assertEquals(listOf("OPEN" to "未着手", "IN_PROGRESS" to "対応中", "SUSPENDED" to "中断"), rows(from, "values").map { it["value"] to it["label"] })
        assertEquals("present", (from["attributeStates"] as Map<*, *>)["values"])
        assertEquals(listOf("BDEC-201"), corrections(from))
        assertEquals(mapOf("values" to listOf("SUSPENDED", "OPEN", "IN_PROGRESS")), rows(from, "origins").single { it["kind"] == "correction" }["value"], "根拠には、書いた一覧のまま残す")
        assertEquals(5, rows(records.getValue("FLD-todo.history.item.to"), "values").size, "ほかの項目と、共有の型は変わらない")
        // 後段: 変わるのは、エンティティのレコードと、選択肢の表示名を持つ詳細画面（画面設計と、Web の確定設定）だけ
        assertEquals(
            listOf("design/basic/final/entities/todo.yaml", "design/detail/final/screen-designs/details/todo.yaml", "design/program/final/application-web.yaml"),
            plan.updated.map { it.value }.sorted(),
        )
        assertEquals(emptyList(), plan.created + plan.deleted)
        val screen = plan.outputs.single { it.document.value == "design/detail/final/screen-designs/details/todo.yaml" }.text
        assertTrue(Regex("""item: from\n +label: 前の状態\n +labels:\n +- value: OPEN\n +label: 未着手\n +- value: IN_PROGRESS\n +label: 対応中\n +- value: SUSPENDED\n +label: 中断\n +- id: \S+\n +item: to\n""").containsMatchIn(screen), screen)
        // テーブルの CHECK 制約は、テーブル設計書のビューが、導出元の項目のレコードから読む（テーブルの確定項目は変わらない）
        assertTrue(session.apply(plan.transaction).ok)
        assertTrue(session.save().ok)
        val ws = Workspace.open(dir)
        val ddl = Reports.run(assertNotNull(Reports.load(dir).report("ddl")), emptyMap(), Views.load(dir, ws.schemas), ws.index, ws::treeOf, ws::schemaFor).text
        assertTrue("  from_ VARCHAR CHECK (from_ IN ('OPEN', 'IN_PROGRESS', 'SUSPENDED')),\n" in ddl, ddl)
        assertTrue("  to_ VARCHAR NOT NULL CHECK (to_ IN ('OPEN', 'IN_PROGRESS', 'SUSPENDED', 'CLOSED', 'CANCELED')),\n" in ddl, ddl)
    }

    @Test
    fun `操作の入力の選択肢を絞るオーバーライドは 入力のレコードに残り 項目だけを絞ると 入力が項目より広いので止まる`() = copyChoice { dir ->
        fun inputs(plan: dev.toros.yde.workspace.GenerationPlan) = run {
            assertEquals(emptyList(), plan.errors)
            rows(raw(plan.outputs.single { it.generator == "basic-operations" && it.document.value.endsWith("/set-choice.yaml") }.text), "inputs").associateBy { it["key"] }
        }
        // 入力（PRM-）の選択肢: 残す値だけが、業務モデルの順と表示名で残る
        operationCorrections(dir, "[{id: BDEC-801, target: PRM-set-choice.level, set: {values: [MID, HIGH]}, reason: 低は選ばせない}]")
        val narrowed = plan(dir, "[]", target = "basic-operations")
        assertEquals(listOf("HIGH" to "高", "MID" to "中"), rows(inputs(narrowed).getValue("level"), "values").map { it["value"] to it["label"] })
        val document = raw(narrowed.outputs.single { it.generator == "basic-operations" && it.document.value.endsWith("/set-choice.yaml") }.text)
        assertEquals(listOf(listOf("BDEC-801")), rows(document, "decisions").filter { (it["path"] as List<*>).last() == "values" }.map { it["by"] })
        // 項目（FLD-）だけを絞ると、入力が通した値を項目に保存できないので、basic-operations の検査（checks）が止める
        operationCorrections(dir, "[]")
        val field = "[{id: BDEC-201, target: FLD-choice.plain, set: {values: [a, c]}, reason: b は使わない}]"
        assertEquals(
            listOf("basic-operations: 操作の入力 PRM-set-choice.plain の選択肢の値 b が、書き込み先の項目 FLD-choice.plain の選択肢にありません。入力が通した値を、項目に保存できません。" +
                "項目の選択肢を絞るオーバーライドは、操作の入力には届きません。個別のオーバーライド（design/basic/inputs/decisions.yaml。対象 PRM-set-choice.plain）の values でも、残す値を、項目の選択肢にある値に絞ります"),
            plan(dir, field, target = "basic-operations").errors,
        )
        // 文面のとおりに、操作へのオーバーライドで入力も同じ値に絞ると通る
        operationCorrections(dir, "[{id: BDEC-801, target: PRM-set-choice.plain, set: {values: [c, a]}, reason: 項目に合わせる}]")
        assertEquals(listOf("a", "c"), rows(inputs(plan(dir, field, target = "basic-operations")).getValue("plain"), "values").map { it["value"] })
    }

    @Test
    fun `数の範囲だけを狭めて 操作の入力が項目より緩くなると 直し方を示して止まる`() = copyChoice { dir ->
        // 試験用のエンティティ型 choice の項目 count（int。1 以上 10 以下）へ、操作 set-choice の入力 count（1 以上 10 以下）を、そのまま書く。
        // 項目だけを狭めると、入力が通した値を保存できなくなるので、basic-operations の検査（write-violations）が、最大と最小をそれぞれ止める
        fun looser(attribute: String, input: Int, item: Int) =
            "basic-operations: 操作の入力 PRM-set-choice.count（$attribute: $input）が、書き込み先の項目 FLD-choice.count（$attribute: $item）より緩い制約です。入力が通した値を、項目に保存できません。" +
                "項目の値の制約のオーバーライドは、操作の入力には届きません。個別のオーバーライド（design/basic/inputs/decisions.yaml。対象 PRM-set-choice.count）でも、$attribute を $item に狭めます"
        val narrowed = "[{id: BDEC-900, target: FLD-choice.count, set: {min: 2, max: 5}, reason: 項目だけを狭める}]"
        val plan = plan(dir, narrowed, target = "basic-operations")
        assertEquals(listOf(looser("max", 10, 5), looser("min", 1, 2)), plan.errors)
        assertTrue(plan.outputs.none { it.generator == "basic-operations" })
        assertTrue(plan.transaction.operations.isEmpty())
        assertEquals(listOf(looser("max", 10, 5)), plan(dir, "[{id: BDEC-900, target: FLD-choice.count, set: {max: 5}, reason: 最大だけ}]", target = "basic-operations").errors)
        assertEquals(listOf(looser("min", 1, 2)), plan(dir, "[{id: BDEC-900, target: FLD-choice.count, set: {min: 2}, reason: 最小だけ}]", target = "basic-operations").errors)
        // 入力を狭めても、項目より緩ければ止まる（入力の値で比べる）
        operationCorrections(dir, "[{id: BDEC-901, target: PRM-set-choice.count, set: {min: 2, max: 6}, reason: 狭め方が足りない}]")
        assertEquals(listOf(looser("max", 6, 5)), plan(dir, narrowed, target = "basic-operations").errors)
        // 入力も同じ値か、より狭い値にすると通る
        operationCorrections(dir, "[{id: BDEC-901, target: PRM-set-choice.count, set: {min: 2, max: 5}, reason: 項目に合わせる}]")
        assertEquals(emptyList(), plan(dir, narrowed, target = "basic-operations").errors)
        operationCorrections(dir, "[{id: BDEC-901, target: PRM-set-choice.count, set: {min: 3, max: 4}, reason: 項目より狭い}]")
        assertEquals(emptyList(), plan(dir, narrowed, target = "basic-operations").errors)
    }

    @Test
    fun `選択肢を絞る指定の入力エラーは 部分生成でも 文面を指定して止まる`() = copyChoice { dir ->
        fun stopped(target: String, reason: String) = "オーバーライド BDEC-900（対象 $target の values）は受け付けません。$reason"
        val notList = "values は、残す値の一覧で書きます（例 [HIGH, LOW]。値 1 つ・マップ・null・真偽値は書けません）"
        val notScalar = "values の一覧の要素は、残す値（選択肢の value）だけです（配列・マップ・null・空文字は書けません）"
        val unknown = "は、業務モデルの選択肢にありません。values は、選択肢を絞るだけです（選択肢の value と、文字にして比べます。整数の選択肢は、数でも文字でも書けます。真偽値と小数は、引用符を付けて、文字で書きます）。" +
            "選択肢を追加するときは、業務モデル（.yde/schemas/business）を直します"
        // 項目（FLD-）: basic-entities の検査（checks）が止める
        val fields = listOf(
            "FLD-choice.level, set: {values: HIGH}" to stopped("FLD-choice.level", notList),
            "FLD-choice.level, set: {values: {HIGH: true}}" to stopped("FLD-choice.level", notList),
            "FLD-choice.level, set: {values: null}" to stopped("FLD-choice.level", notList),
            "FLD-choice.level, set: {values: true}" to stopped("FLD-choice.level", notList),
            "FLD-choice.level, set: {values: []}" to stopped("FLD-choice.level", "values には、残す値を 1 つ以上書きます（空の一覧は書けません。項目を使わないようにするときは、業務モデル（.yde/schemas/business）を直します）"),
            "FLD-choice.level, set: {values: [HIGH, [MID]]}" to stopped("FLD-choice.level", notScalar),
            "FLD-choice.level, set: {values: [HIGH, {value: MID}]}" to stopped("FLD-choice.level", notScalar),
            "FLD-choice.level, set: {values: [HIGH, null]}" to stopped("FLD-choice.level", notScalar),
            "FLD-choice.level, set: {values: [HIGH, '']}" to stopped("FLD-choice.level", notScalar),
            "FLD-choice.level, set: {values: [HIGH, HIGH, MID]}" to stopped("FLD-choice.level", "values の一覧に、同じ値 HIGH が 2 回以上あります。残す値は、1 回ずつ書きます"),
            // 選択肢の追加はできない。残す値は、文字にして、選択肢の value と比べる（rank は、スキーマが values: [1, 2, 3] と、引用符なしで書いた項目。ratio は [1.5, 'true']）。
            // 引用符の無い真偽値と小数は、選択肢に、文字にした同じ値があっても止まる（1.0 と 1 のような、表記の違う同じ値を取り違えない）。数の 2 と文字の '2' は、同じ値
            "FLD-choice.level, set: {values: [HIGH, MID, TOP]}" to stopped("FLD-choice.level", "値 TOP $unknown"),
            "FLD-choice.rank, set: {values: [2, 4]}" to stopped("FLD-choice.rank", "値 4 $unknown"),
            "FLD-choice.rank, set: {values: [2.0, 2]}" to stopped("FLD-choice.rank", "値 2.0 $unknown"),
            "FLD-choice.rank, set: {values: [2, true]}" to stopped("FLD-choice.rank", "値 true $unknown"),
            "FLD-choice.ratio, set: {values: [1.5]}" to stopped("FLD-choice.ratio", "値 1.5 $unknown"),
            "FLD-choice.ratio, set: {values: [true]}" to stopped("FLD-choice.ratio", "値 true $unknown"),
            "FLD-choice.rank, set: {values: [2, '2']}" to stopped("FLD-choice.rank", "values の一覧に、同じ値 2 が 2 回以上あります。残す値は、1 回ずつ書きます"),
            // enum の項目の初期値も、同じ書き方（文字か整数）
            "FLD-choice.ratio, set: {default: 1.5}" to "オーバーライド BDEC-900（対象 FLD-choice.ratio の default）は受け付けません。基底の種類が enum の項目の初期値は、選択肢の value を、文字か整数で書きます（真偽値と小数は、引用符を付けて、文字で書きます）",
            "FLD-choice.ratio, set: {default: true}" to "オーバーライド BDEC-900（対象 FLD-choice.ratio の default）は受け付けません。基底の種類が enum の項目の初期値は、選択肢の value を、文字か整数で書きます（真偽値と小数は、引用符を付けて、文字で書きます）",
            "FLD-choice.name, set: {values: [a]}" to stopped("FLD-choice.name", "values を指定できるのは、基底の種類が enum の項目です（この項目の基底の種類は string）"),
            // enum でない項目への values は、この 1 件だけ（一覧の形と、残す値に無い初期値の文面は、重ねない）
            "FLD-choice.name, set: {values: a}" to stopped("FLD-choice.name", "values を指定できるのは、基底の種類が enum の項目です（この項目の基底の種類は string）"),
            "FLD-todo-task.done, set: {values: [true]}" to stopped("FLD-todo-task.done", "values を指定できるのは、基底の種類が enum の項目です（この項目の基底の種類は boolean）"),
            "FLD-todo.category, set: {values: CAT-001}" to stopped("FLD-todo.category", "values を指定できるのは、基底の種類が enum の項目です（この項目の基底の種類は ref）"),
            // 絞った結果と合わない設計: 残す値に無い初期値・選択肢ごとの項目（cases）を持つ値・状態が使う値
            "FLD-choice.level, set: {values: [HIGH, LOW]}" to
                "オーバーライド BDEC-900（対象 FLD-choice.level の values）を適用すると、初期値 MID が、残す値に含まれなくなります。初期値にしている値を残すか、default も、残す値のどれかにオーバーライドします",
            "FLD-choice.level, set: {values: [HIGH, MID], default: LOW}" to
                "オーバーライド BDEC-900（対象 FLD-choice.level の values）を適用すると、初期値 LOW が、残す値に含まれなくなります。初期値にしている値を残すか、default も、残す値のどれかにオーバーライドします",
            "FLD-choice.mode, set: {values: [y]}" to stopped("FLD-choice.mode", "外す値 x には、その値のときだけの項目（cases）があります。選択肢ごとの項目を持つ値は、オーバーライドでは外せません。" +
                "値を外すときは、業務モデル（.yde/schemas/business）を直します"),
            "FLD-todo.status, set: {values: [OPEN, IN_PROGRESS, SUSPENDED, CLOSED]}" to stopped("FLD-todo.status", "FLD-todo.status は状態の項目で、状態 todo-CANCELED（値 CANCELED）が、外した値を使います。" +
                "状態が使う値は、外せません（状態と遷移・履歴・操作の前提が、その値を使います）。状態を減らすときは、業務モデル（.yde/schemas/business）の振る舞いと選択肢を直します"),
        )
        for ((change, expected) in fields) {
            val plan = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]")
            assertEquals(listOf("basic-entities: $expected"), plan.errors, change)
            assertTrue(plan.transaction.operations.isEmpty(), change)
        }
        // 初期値も、残す値のどれかにすれば通る。整数の選択肢は、数でも、引用符付きの文字でも絞れる（スキーマが数で書いた rank も、文字で書いた digit も）。小数と真偽値は、文字で書けば通る
        val applied = records(dir, "[{id: BDEC-900, target: FLD-choice.level, set: {values: [HIGH, LOW], default: HIGH}, reason: 検査}, {id: BDEC-901, target: FLD-choice.digit, set: {values: [2], default: 2}, reason: 検査}, " +
            "{id: BDEC-902, target: FLD-choice.rank, set: {values: [3, 1], default: '3'}, reason: 検査}, {id: BDEC-903, target: FLD-choice.ratio, set: {values: ['true', '1.5'], default: '1.5'}, reason: 検査}]")
        assertEquals(listOf("HIGH", "LOW"), rows(applied.getValue("FLD-choice.level"), "values").map { it["value"] })
        assertEquals(listOf("2"), rows(applied.getValue("FLD-choice.digit"), "values").map { it["value"] })
        assertEquals(listOf("1", "3"), rows(applied.getValue("FLD-choice.rank"), "values").map { it["value"] })
        assertEquals(listOf("1.5", "true"), rows(applied.getValue("FLD-choice.ratio"), "values").map { it["value"] })
        assertEquals(listOf("2", "3"), rows(records(dir, "[{id: BDEC-900, target: FLD-choice.rank, set: {values: ['3', '2']}, reason: 検査}]").getValue("FLD-choice.rank"), "values").map { it["value"] })
        // 型（TYP-）と、型の中の項目への指定は、今までの検査が止める（型から作る共有の定義は、型のまま）
        for ((change, expected) in listOf(
            "TYP-common.ステータス, set: {values: [OPEN]}" to listOf("basic-document-input-gate", "BDEC-900", "型（TYP-）の制約と説明は"),
            "FLD-choice.選択の形.level, set: {values: [HIGH]}" to listOf("basic-types", "BDEC-900", "型の中の項目は、型の定義の一部です"),
        )) {
            val errors = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]").errors
            assertTrue(errors.any { error -> expected.all { it in error } }, "$change: $errors")
        }
        // 操作の入力（PRM-）: basic-operations の検査（checks）が止める。操作（ACT-）への指定は、入力バリデーションが止める
        val inputs = listOf(
            "PRM-set-choice.plain, set: {values: a}" to listOf("basic-operations: " + stopped("PRM-set-choice.plain", notList)),
            "PRM-set-choice.plain, set: {values: []}" to listOf("basic-operations: " + stopped("PRM-set-choice.plain", "values には、残す値を 1 つ以上書きます（空の一覧は書けません。項目を使わないようにするときは、業務モデル（.yde/schemas/business）を直します）")),
            "PRM-set-choice.plain, set: {values: [a, [c]]}" to listOf("basic-operations: " + stopped("PRM-set-choice.plain", notScalar)),
            "PRM-set-choice.plain, set: {values: [c, c]}" to listOf("basic-operations: " + stopped("PRM-set-choice.plain", "values の一覧に、同じ値 c が 2 回以上あります。残す値は、1 回ずつ書きます")),
            "PRM-set-choice.plain, set: {values: [c, d]}" to listOf("basic-operations: " + stopped("PRM-set-choice.plain", "値 d $unknown")),
            "PRM-set-choice.rank, set: {values: [1, 2.0]}" to listOf("basic-operations: " + stopped("PRM-set-choice.rank", "値 2.0 $unknown")),
            "PRM-set-choice.count, set: {values: [1]}" to listOf("basic-operations: " + stopped("PRM-set-choice.count", "values を指定できるのは、基底の種類が enum の入力です（この入力の基底の種類は int）")),
            "PRM-set-choice.count, set: {values: a}" to listOf("basic-operations: " + stopped("PRM-set-choice.count", "values を指定できるのは、基底の種類が enum の入力です（この入力の基底の種類は int）")),
            "PRM-set-choice.plain, set: {values: [a, b]}" to listOf("basic-operations: オーバーライド BDEC-900（対象 PRM-set-choice.plain の values）を適用すると、入力の既定値（default） c が、残す値に含まれなくなります。" +
                "その値を残すか、default も、残す値のどれかにオーバーライドします"),
        )
        for ((change, expected) in inputs) {
            operationCorrections(dir, "[{id: BDEC-900, target: $change, reason: 検査}]")
            assertEquals(expected, plan(dir, "[]", target = "basic-operations").errors, change)
        }
        operationCorrections(dir, "[{id: BDEC-900, target: ACT-set-choice, set: {values: [a]}, reason: 検査}]")
        assertTrue(plan(dir, "[]", target = "basic-operations").errors.any { "操作（ACT-）で置き換えられるのは、名称・説明・入力の送り方です（入力の制約と選択肢は、入力 PRM- を対象にします）" in it })
    }

    @Test
    fun `外した値を名指しで使うデータ制約と一覧と操作は その値を読む段の検査が止める`() = copyChoice { dir ->
        fun used(place: String, item: String, value: String) = "${place}が、項目 $item の値 $value を使っていますが、オーバーライド BDEC-900（対象 $item の values）が、この値を選択肢から外しています。" +
            "外した値を使う設計は、成り立ちません。オーバーライドでこの値を残すか、業務モデル（.yde/schemas/business）で、この値を使わないようにします"
        fun errors(change: String, target: String) = plan(dir, "[{id: BDEC-900, target: $change, reason: 検査}]", target = target).errors
        // データ制約の条件（equals）
        assertEquals(listOf("basic-rules: " + used("データ制約 RUL-low-has-name の条件", "FLD-choice.level", "LOW")), errors("FLD-choice.level, set: {values: [HIGH, MID]}", "basic-rules"))
        // 一覧の条件（notEquals）・セクションの条件（equals）・列の計算式の中の条件（map → format の with → count → all の where）・クロス集計の軸・入れ子の条件（or と not の中の equals・oneOf）
        assertEquals(
            listOf("basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choices の条件", "FLD-choice.level", "LOW"),
                "basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choices の列「低の数」の計算式の条件", "FLD-choice.level", "LOW"),
                "basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choice-levels の集計の軸", "FLD-choice.level", "LOW")),
            errors("FLD-choice.level, set: {values: [HIGH, MID]}", "basic-queries"),
        )
        assertEquals(
            listOf("basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choices のセクションの条件", "FLD-choice.level", "HIGH"),
                "basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choice-levels の集計の軸", "FLD-choice.level", "HIGH")),
            errors("FLD-choice.level, set: {values: [MID, LOW]}", "basic-queries"),
        )
        assertEquals(listOf("basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choices の条件", "FLD-choice.plain", "a")), errors("FLD-choice.plain, set: {values: [b, c]}", "basic-queries"))
        assertEquals(listOf("basic-queries: " + used("一覧の検索条件 QRY-todo-dashboard.choices の条件", "FLD-choice.plain", "c")), errors("FLD-choice.plain, set: {values: [a, b]}", "basic-queries"))
        // 操作: 項目へ書く固定の値（配列に追加する要素の項目も）と、前提の条件。入力も同じ値に絞っておく（入力が項目より広い、という別のエラーを出さない）
        assertEquals(listOf("basic-operations: " + used("操作 ACT-reset-choice の効果 EFF-reset-choice.02（書く項目 kind）", "FLD-choice.marks.item.kind", "q")), errors("FLD-choice.marks.item.kind, set: {values: [p, r]}", "basic-operations"))
        assertEquals(listOf("basic-operations: " + used("操作 ACT-reset-choice の効果 EFF-reset-choice.03", "FLD-choice.digit", "2")), errors("FLD-choice.digit, set: {values: ['1']}", "basic-operations"))
        operationCorrections(dir, "[{id: BDEC-801, target: PRM-set-choice.plain, set: {values: [a, b], default: a}, reason: 項目に合わせる}]")
        assertEquals(listOf("basic-operations: " + used("操作 ACT-set-choice の前提 PRE-set-choice.not-plain-c の条件", "FLD-choice.plain", "c")), errors("FLD-choice.plain, set: {values: [a, b]}", "basic-operations"))
        // 使っていない値だけを外すなら通る
        operationCorrections(dir, "[]")
        for (target in listOf("basic-rules", "basic-queries", "basic-operations")) {
            assertEquals(emptyList(), errors("FLD-choice.marks.item.kind, set: {values: [q, p]}", target), target)
        }
    }

    @Test
    fun `項目と入力を同じ値に絞ると 一覧の表示名と入力画面と処理フローと Service と Web の設定まで 絞った値で届く`() = copy { dir ->
        // 試験用のエンティティ型 pick。項目も入力も、名前付きの型で書く（詳細設計のテーブルは、名前付きの型を、型対応表から引く。型対応表は人が書く入力なので、コピーに足す。
        // 名前の無い id・string・enum の型は、型対応が無く、全体の生成が止まる＝UX-415）
        Files.writeString(dir.resolve(".yde/schemas/business/pick.yaml"), pickSchema + "\n")
        val policies = dir.resolve(TodosSysdevFiles.POLICIES)
        Files.writeString(policies, TodosSysdevFiles.withDomainEntities(Files.readString(policies), listOf("ENT-pick")))
        Files.writeString(dir.resolve(".yde/views/business/pick-list.yaml"), pickView + "\n")
        val dashboard = dir.resolve(".yde/views/business/todo-dashboard.yaml")
        val sections = Files.readString(dashboard)
        assertTrue("  - id: all\n" in sections)
        Files.writeString(dashboard, sections.replace("  - id: all\n", pickSection + "\n  - id: all\n"))
        val types = dir.resolve(TodosSysdevFiles.DETAIL_POLICIES)
        Files.writeString(types, TodosSysdevFiles.withSqlTypes(Files.readString(types), pickSqlTypes))
        // 項目（FLD-）と、その項目へ書く入力（PRM-）を、同じ値に絞る（書く順は違えておく。どちらも、業務モデルの順に並ぶ）
        operationCorrections(dir, "[{id: BDEC-801, target: PRM-set-pick.level, set: {values: [MID, HIGH]}, reason: 項目に合わせる}]")
        val plan = plan(dir, "[{id: BDEC-900, target: FLD-pick.level, set: {values: [HIGH, MID]}, reason: 低は使わない}]", target = null)
        assertEquals(emptyList(), plan.errors)
        fun text(path: String) = plan.outputs.single { it.document.value == path }.text
        val kept = listOf("HIGH" to "高", "MID" to "中")
        // 項目のレコードと、入力のレコードは、同じ選択肢になる（絞り方は、basic-values の value と、basic-choices の choice-values の 2 か所にある）
        assertEquals(kept, rows(records(plan).getValue("FLD-pick.level"), "values").map { it["value"] to it["label"] })
        val input = rows(raw(text("design/basic/final/operations/set-pick.yaml")), "inputs").single { it["id"] == "PRM-set-pick.level" }
        assertEquals(kept, rows(input, "values").map { it["value"] to it["label"] })
        // 外した値（LOW）が残るのは、型のレコードと、エンティティのレコードの根拠（origins）だけ（現在のサンプルは、LOW という値を持たない）
        assertEquals(
            listOf("design/basic/final/entities/pick.yaml", "design/basic/final/types.yaml"),
            plan.outputs.filter { Regex("""\bLOW\b""").containsMatchIn(it.text) }.map { it.document.value }.sorted(),
        )
        // 後段: 一覧の表示名・入力画面の選択肢と確認画面の表示名・処理フローの入力・Service のプログラム設計の入力・Web の確定設定
        val labels = """labels:\n +- value: HIGH\n +label: 高\n +- value: MID\n +label: 中\n"""
        val values = """values:\n +- value: HIGH\n +label: 高\n +- value: MID\n +label: 中\n"""
        val list = text("design/detail/final/screen-designs/lists/todo-dashboard.yaml")
        assertTrue(Regex("""label: 水準\n +item: level\n +$labels +rowActions:""").containsMatchIn(list), list)
        val screen = text("design/detail/final/screen-designs/operations/set-pick.yaml")
        assertTrue(Regex("""item: level\n +label: 水準\n +control: select\n +required: true\n +$values""").containsMatchIn(screen), screen)
        assertTrue(Regex("""item: level\n +label: 水準\n +$labels""").containsMatchIn(screen), screen)
        // 処理フローの入力パラメータ（inputs の後ろは、Service の引数 parameters）
        val process = text("design/detail/final/processes/set-pick.yaml")
        assertTrue(Regex("""- key: level\n +label: 水準\n +type: pick#水準\n +base: enum\n +required: true\n +${values}parameters:""").containsMatchIn(process), process)
        val programs = text("design/program/final/application-service-programs.yaml")
        assertTrue(Regex("""key: level\n +label: 水準\n +type: pick#水準\n +base: enum\n +required: true\n +$values""").containsMatchIn(programs))
        val web = text("design/program/final/application-web.yaml")
        assertTrue(Regex("""label: 水準\n +item: level\n +$labels +rowActions:""").containsMatchIn(web))
        assertTrue(Regex("""item: level\n +label: 水準\n +control: select\n +required: true\n +$values""").containsMatchIn(web))
    }

    private val pickSchema = """
        id: pick
        kind: document
        match: pick/*.yaml
        entity: {type: pick, defines: true}
        definitions:
          選択番号:
            type: id
          水準:
            type: enum
            values: [{value: HIGH, label: 高}, {value: MID, label: 中}, {value: LOW, label: 低}]
          選択の形:
            type: object
            fields:
              - {key: id, label: 番号, type: 選択番号}
              - {key: level, label: 水準, type: 水準}
        root:
          type: 選択の形
        actions:
          - id: set-pick
            label: 水準を変える
            target: {entity: pick}
            params:
              - {key: level, label: 水準, type: 水準, required: true}
            do:
              - set: {in: {schemaId: pick}, path: level, value: ${'$'}level, of: self}
    """.trimIndent()
    private val pickView = """
        id: pick-list
        name: 選択の一覧
        rows:
          match:
            - node: {entity: pick, bind: p}
        columns:
          - {label: 水準, schemaId: pick, path: level}
    """.trimIndent()
    private val pickSection = """
        |  - id: picks
        |    label: 選択
        |    group: 全体
        |    view: pick-list
    """.trimMargin()
    private val pickSqlTypes = """
        |  - seq: '90'
        |    id: SQL-pick.選択番号
        |    type: TYP-pick.選択番号
        |    literal: string
        |    sql: VARCHAR
        |  - seq: '91'
        |    id: SQL-pick.水準
        |    type: TYP-pick.水準
        |    literal: string
        |    sql: VARCHAR
    """.trimMargin()

    @Test
    fun `ほかの項目からコピーして書く値が 書き込み先の項目の外した値になりうる操作は 止まる`() = copyChoice { dir ->
        fun copied(place: String, source: String, target: String, value: String, by: String, basis: String) =
            "basic-operations: ${place}が、項目 $source の値をコピーして、項目 $target へ書きますが、書き込まれる値 $value を、オーバーライド $by（対象 $target の values）が、選択肢から外しています。" +
                "この値が書き込まれると、実行時に、テーブルの CHECK 制約に違反します。オーバーライドの残す値に、$value を足します（書き込まれうるのは、${basis}です）"
        fun errors(corrections: String) = plan(dir, corrections, target = "basic-operations").errors
        fun from(action: String, effect: String, value: String) = copied("操作 ACT-$action の効果 EFF-$action.$effect（書く項目 from）", "FLD-todo.status", "FLD-todo.history.item.from", value, "BDEC-201",
            "遷移 TRN-todo-lifecycle.$action の元の状態の値")
        // 状態の履歴の「前の状態」は、操作が、実行時の状態をコピーして書く。書き込まれるのは、操作の遷移の元の状態の値（着手は OPEN だけ。中止は OPEN・IN_PROGRESS・SUSPENDED）
        assertEquals(
            listOf(from("start-todo", "02", "OPEN"), from("cancel-todo", "03", "OPEN")),
            errors("[{id: BDEC-201, target: FLD-todo.history.item.from, set: {values: [IN_PROGRESS, SUSPENDED]}, reason: 検査}]"),
        )
        assertEquals(
            listOf(from("suspend-todo", "02", "IN_PROGRESS"), from("complete-todo", "04", "IN_PROGRESS"), from("cancel-todo", "03", "IN_PROGRESS")),
            errors("[{id: BDEC-201, target: FLD-todo.history.item.from, set: {values: [OPEN, SUSPENDED]}, reason: 検査}]"),
        )
        // 遷移の元になる状態のすべてを残せば通る（完了と中止は、どの遷移の元にもならない）
        assertEquals(emptyList(), errors("[{id: BDEC-201, target: FLD-todo.history.item.from, set: {values: [OPEN, IN_PROGRESS, SUSPENDED]}, reason: 遷移の元になる状態だけ}]"))
        // 遷移の無い操作（試験用の copy-choice。plain を copied へコピーする）: 書き込まれうるのは、コピー元の項目の選択肢のすべて。
        // 前提の条件が、コピー元の値を限っている操作（copy-guarded は guard が a か c、copy-fixed は a だけ。guard を copied へコピーする）は、前提に合う値だけを比べる
        fun guarded(action: String, value: String, basis: String) = copied("操作 ACT-$action の効果 EFF-$action.01", "FLD-choice.guard", "FLD-choice.copied", value, "BDEC-900", basis)
        val whenGuardAc = "コピー元の項目の選択肢のうち、前提 PRE-copy-guarded.guard-ac の条件に合う値"
        assertEquals(
            listOf(
                copied("操作 ACT-copy-choice の効果 EFF-copy-choice.01", "FLD-choice.plain", "FLD-choice.copied", "c", "BDEC-900", "コピー元の項目の選択肢のすべて"),
                guarded("copy-guarded", "c", whenGuardAc),
            ),
            errors("[{id: BDEC-900, target: FLD-choice.copied, set: {values: [a, b]}, reason: 検査}]"),
        )
        // 前提が 2 つなら、どちらにも合う値（a）だけ。受け取る値と比べる条件（notEquals: $name）は読まない。文面は、根拠にした前提を並べる
        assertEquals(
            listOf(
                copied("操作 ACT-copy-choice の効果 EFF-copy-choice.01", "FLD-choice.plain", "FLD-choice.copied", "a", "BDEC-900", "コピー元の項目の選択肢のすべて"),
                guarded("copy-guarded", "a", whenGuardAc),
                guarded("copy-fixed", "a", "コピー元の項目の選択肢のうち、前提 PRE-copy-fixed.guard-ac・PRE-copy-fixed.guard-a の条件に合う値"),
            ),
            errors("[{id: BDEC-900, target: FLD-choice.copied, set: {values: [b, c]}, reason: 検査}]"),
        )
        // コピー元も同じ値に絞れば通る（コピー元の、絞った後の選択肢で比べる。入力も同じ値に絞っておく）
        operationCorrections(dir, "[{id: BDEC-801, target: PRM-set-choice.plain, set: {values: [a, c]}, reason: 項目に合わせる}]")
        assertEquals(emptyList(), errors("[{id: BDEC-900, target: FLD-choice.copied, set: {values: [a, c]}, reason: 検査}, {id: BDEC-901, target: FLD-choice.plain, set: {values: [a, c]}, reason: 検査}]"))
        // 遷移の無い操作が、状態の項目をコピーする（作業項目の追加が、履歴に、実行時の状態を書く形にする）。前提 active（状態 todo-ACTIVE＝未着手・対応中・中断）が、状態を限るので、
        // 完了と中止は書き込まれない。前提の状態のすべてを残せば通り、中断を外すと、中断を元にする遷移の操作と一緒に止まる
        val operations = dir.resolve(".yde/schemas/business/operations.yaml")
        val insertTask = "          value: { id: '', title: \$title, done: false }\n          of: self\n"
        val text = Files.readString(operations)
        assertTrue(insertTask in text)
        Files.writeString(operations, text.replace(insertTask, insertTask + "      - insert:\n          in: { schemaId: todo-detail }\n          path: history\n" +
            "          value: { action: start-todo, from: { \$copy: status, \$of: self }, to: { \$copy: status, \$of: self } }\n          of: self\n"))
        assertEquals(emptyList(), errors("[{id: BDEC-201, target: FLD-todo.history.item.from, set: {values: [OPEN, IN_PROGRESS, SUSPENDED]}, reason: 遷移の元になる状態だけ}]"))
        assertEquals(
            listOf(
                copied("操作 ACT-add-todo-task の効果 EFF-add-todo-task.02（書く項目 from）", "FLD-todo.status", "FLD-todo.history.item.from", "SUSPENDED", "BDEC-201",
                    "コピー元の項目の選択肢のうち、前提 PRE-add-todo-task.active の条件に合う値"),
                from("resume-todo", "02", "SUSPENDED"), from("cancel-todo", "03", "SUSPENDED"),
            ),
            errors("[{id: BDEC-201, target: FLD-todo.history.item.from, set: {values: [OPEN, IN_PROGRESS]}, reason: 検査}]"),
        )
    }

    @Test
    fun `object の項目の中の項目へ書く効果は その中の項目で 書く値と入力を検査する`() = copyChoice { dir ->
        // 試験用の choice の項目 frame（object。中に kind＝a・b・c と、size＝1 以上 5 以下）。操作 frame-choice は、plain を frame.kind へコピーし、
        // 操作 frame-fixed は、frame.kind へ固定の値 c を、frame.size へ入力 size（1 以上 5 以下）を書く。効果のレコードの item は、パスの先頭の項目（FLD-choice.frame）なので、
        // 検査は、パスから、書き込み先の項目（FLD-choice.frame.kind・FLD-choice.frame.size）を引く
        fun errors(corrections: String) = plan(dir, corrections, target = "basic-operations").errors
        assertEquals(emptyList(), errors("[]"))
        assertEquals(
            listOf(
                "basic-operations: 操作 ACT-frame-fixed の効果 EFF-frame-fixed.01が、項目 FLD-choice.frame.kind の値 c を使っていますが、オーバーライド BDEC-900（対象 FLD-choice.frame.kind の values）が、この値を選択肢から外しています。" +
                    "外した値を使う設計は、成り立ちません。オーバーライドでこの値を残すか、業務モデル（.yde/schemas/business）で、この値を使わないようにします",
                "basic-operations: 操作 ACT-frame-choice の効果 EFF-frame-choice.01が、項目 FLD-choice.plain の値をコピーして、項目 FLD-choice.frame.kind へ書きますが、書き込まれる値 c を、" +
                    "オーバーライド BDEC-900（対象 FLD-choice.frame.kind の values）が、選択肢から外しています。この値が書き込まれると、実行時に、テーブルの CHECK 制約に違反します。" +
                    "オーバーライドの残す値に、c を足します（書き込まれうるのは、コピー元の項目の選択肢のすべてです）",
            ),
            errors("[{id: BDEC-900, target: FLD-choice.frame.kind, set: {values: [a, b]}, reason: 検査}]"),
        )
        // 固定の値とコピー元の値のすべてを残せば通る
        assertEquals(emptyList(), errors("[{id: BDEC-900, target: FLD-choice.frame.kind, set: {values: [c, a, b]}, reason: 検査}]"))
        // 入力が、書き込み先の項目より緩い（項目だけを狭める）
        assertEquals(
            listOf(
                "basic-operations: 操作の入力 PRM-frame-fixed.size（max: 5）が、書き込み先の項目 FLD-choice.frame.size（max: 3）より緩い制約です。入力が通した値を、項目に保存できません。" +
                    "項目の値の制約のオーバーライドは、操作の入力には届きません。個別のオーバーライド（design/basic/inputs/decisions.yaml。対象 PRM-frame-fixed.size）でも、max を 3 に狭めます",
            ),
            errors("[{id: BDEC-900, target: FLD-choice.frame.size, set: {max: 3}, reason: 項目だけを狭める}]"),
        )
    }

    @Test
    fun `型に書いたデータ制約は その型を使う場所の項目で比べ 同じキーの別の項目を絞っても止まらない`() = copy { dir ->
        // 試験用のエンティティ型 grid: 根・配列の要素（rows[*]）・その中の配列の要素（rows[*].cells[*]）・object の項目（frame）・マップの値（named.*）・配列の配列の要素（nested[*][*]）に、
        // 同じキー kind（p・q・r）の項目があり、それぞれの型が、別の値を名指しする決まりを持つ
        Files.writeString(dir.resolve(".yde/schemas/business/grid.yaml"), gridSchema + "\n")
        fun used(rule: String, item: String, value: String) = "basic-rules: データ制約 RUL-$rule の条件が、項目 $item の値 $value を使っていますが、オーバーライド BDEC-900（対象 $item の values）が、この値を選択肢から外しています。" +
            "外した値を使う設計は、成り立ちません。オーバーライドでこの値を残すか、業務モデル（.yde/schemas/business）で、この値を使わないようにします"
        fun errors(target: String, kept: String) = plan(dir, "[{id: BDEC-900, target: $target, set: {values: $kept}, reason: 検査}]", target = "basic-rules").errors
        // 決まりの場所（at）の項目から、決まりが名指しする値を外すと止まる（配列の要素・2 段の配列の要素・object の項目・マップの値）
        assertEquals(listOf(used("row-not-q", "FLD-grid.rows.item.kind", "q")), errors("FLD-grid.rows.item.kind", "[p, r]"))
        assertEquals(listOf(used("cell-r-has-note", "FLD-grid.rows.item.cells.item.kind", "r")), errors("FLD-grid.rows.item.cells.item.kind", "[p, q]"))
        assertEquals(listOf(used("frame-not-p", "FLD-grid.frame.kind", "p")), errors("FLD-grid.frame.kind", "[q, r]"))
        assertEquals(listOf(used("label-not-p", "FLD-grid.named.value.kind", "p")), errors("FLD-grid.named.value.kind", "[q]"))
        assertEquals(listOf(used("grid-not-r", "FLD-grid.kind", "r")), errors("FLD-grid.kind", "[p, q]"))
        // 同じキーの別の項目を絞っても、その項目を読まない決まりでは止まらない（根の kind から p・q を外しても、行・セル・枠の決まりは別の項目を読む）
        assertEquals(emptyList(), errors("FLD-grid.kind", "[r]"))
        assertEquals(emptyList(), errors("FLD-grid.rows.item.kind", "[q]"))
        assertEquals(emptyList(), errors("FLD-grid.rows.item.cells.item.kind", "[r]"))
        assertEquals(emptyList(), errors("FLD-grid.frame.kind", "[p]"))
        // 場所から項目の ID を作れない形（配列の配列の要素）の決まりは、対象にしない（契約の「検査しないもの」。別の項目と取り違えて止めることもない）
        assertEquals(emptyList(), errors("FLD-grid.nested.item.item.kind", "[q]"))
    }

    private val gridSchema = """
        id: grid
        kind: document
        match: grid/*.yaml
        entity: {type: grid, defines: true}
        definitions:
          セル:
            type: object
            fields:
              - {key: kind, type: enum, values: [p, q, r]}
              - {key: note, type: string}
            constraints:
              - {id: cell-r-has-note, description: 種類 r のセルには備考があること, where: [{path: kind, equals: r}, {path: note, exists: false}], expect: absent, level: error, message: 種類 r のセルに備考がありません}
          行:
            type: object
            fields:
              - {key: kind, type: enum, values: [p, q, r]}
              - {key: cells, type: array, item: {type: セル}}
            constraints:
              - {id: row-not-q, description: 行の種類は q でないこと, where: [{path: kind, oneOf: [q]}], expect: absent, level: error, message: 行の種類が q です}
          枠:
            type: object
            fields:
              - {key: kind, type: enum, values: [p, q, r]}
            constraints:
              - {id: frame-not-p, description: 枠の種類は p でないこと, where: [{path: kind, equals: p}], expect: absent, level: error, message: 枠の種類が p です}
          札:
            type: object
            fields:
              - {key: kind, type: enum, values: [p, q, r]}
            constraints:
              - {id: label-not-p, description: 札の種類は p でないこと, where: [{path: kind, equals: p}], expect: absent, level: error, message: 札の種類が p です}
          入れ子:
            type: object
            fields:
              - {key: kind, type: enum, values: [p, q, r]}
            constraints:
              - {id: nested-not-p, description: 入れ子の種類は p でないこと, where: [{path: kind, equals: p}], expect: absent, level: error, message: 入れ子の種類が p です}
          表の形:
            type: object
            fields:
              - {key: id, type: id}
              - {key: kind, type: enum, values: [p, q, r]}
              - {key: rows, type: array, item: {type: 行}}
              - {key: frame, type: 枠}
              - {key: named, type: map, value: {type: 札}}
              - {key: nested, type: array, item: {type: array, item: {type: 入れ子}}}
            constraints:
              - {id: grid-not-r, description: 表の種類は r でないこと, where: [{path: kind, equals: r}], expect: absent, level: error, message: 表の種類が r です}
        root:
          type: 表の形
    """.trimIndent()
    private val choiceSchema = """
        id: choice
        kind: document
        match: choice/*.yaml
        entity: {type: choice, defines: true}
        definitions:
          選択の形:
            type: object
            fields:
              - {key: id, type: id}
              - {key: name, type: string, maxLength: 20}
              - {key: level, label: 水準, type: enum, values: [{value: HIGH, label: 高}, {value: MID, label: 中}, {value: LOW, label: 低}], default: MID}
              - {key: plain, type: enum, values: [a, b, c]}
              - {key: copied, type: enum, values: [a, b, c]}
              - {key: guard, type: enum, values: [a, b, c]}
              - {key: frame, type: object, fields: [{key: kind, type: enum, values: [a, b, c]}, {key: size, type: int, min: 1, max: 5}]}
              - {key: mode, type: enum, values: [x, y], cases: {x: [{key: note, type: string}]}}
              - {key: digit, type: enum, values: ['1', '2']}
              - {key: rank, type: enum, values: [1, 2, 3], default: 2}
              - {key: ratio, type: enum, values: [1.5, 'true']}
              - {key: count, type: int, min: 1, max: 10}
              - {key: marks, type: array, item: {type: object, fields: [{key: kind, type: enum, values: [p, q, r]}]}}
            constraints:
              - id: low-has-name
                description: 低い水準には名前があること
                where: [{path: level, equals: LOW}, {path: name, exists: false}]
                expect: absent
                level: error
                message: "{id} に名前がありません"
        root:
          type: 選択の形
        actions:
          - id: set-choice
            label: 水準を変える
            target: {entity: choice}
            params:
              - {key: level, label: 水準, type: enum, values: [{value: HIGH, label: 高}, {value: MID, label: 中}, {value: LOW, label: 低}], required: true}
              - {key: count, label: 数, type: int, min: 1, max: 10}
              - {key: plain, label: 種類, type: enum, values: [a, b, c], default: c}
              - {key: rank, label: 順位, type: enum, values: [1, 2, 3]}
            require:
              - id: not-plain-c
                match: [{node: {entity: choice, bind: c}}]
                where: [{of: c, path: plain, oneOf: [a, c]}]
                expect: exists
                message: "{id} は変えられません"
            do:
              - set: {in: {schemaId: choice}, path: level, value: ${'$'}level, of: self}
              - set: {in: {schemaId: choice}, path: count, value: ${'$'}count, of: self}
              - set: {in: {schemaId: choice}, path: plain, value: ${'$'}plain, of: self}
          - id: reset-choice
            label: 水準を戻す
            target: {entity: choice}
            do:
              - set: {in: {schemaId: choice}, path: level, value: LOW, of: self}
              - insert: {in: {schemaId: choice}, path: marks, value: {kind: q}, of: self}
              - set: {in: {schemaId: choice}, path: digit, value: '2', of: self}
          - id: copy-choice
            label: 種類を写す
            target: {entity: choice}
            do:
              - set: {in: {schemaId: choice}, path: copied, value: {${'$'}copy: plain, ${'$'}of: self}, of: self}
          - id: copy-guarded
            label: 種類を写す（前提つき）
            target: {entity: choice}
            require:
              - id: guard-ac
                match: [{node: {entity: choice, bind: c}}]
                where: [{of: c, path: guard, oneOf: [a, c]}]
                expect: exists
                message: "{id} は写せません"
            do:
              - set: {in: {schemaId: choice}, path: copied, value: {${'$'}copy: guard, ${'$'}of: self}, of: self}
          - id: copy-fixed
            label: 種類を写す（前提 2 つ）
            target: {entity: choice}
            params:
              - {key: name, label: 名前, type: string, maxLength: 20}
            require:
              - id: guard-ac
                match: [{node: {entity: choice, bind: c}}]
                where: [{of: c, path: guard, oneOf: [a, c]}, {of: c, path: name, notEquals: ${'$'}name}]
                expect: exists
                message: "{id} は写せません"
              - id: guard-a
                match: [{node: {entity: choice, bind: c}}]
                where: [{of: c, path: guard, equals: a}]
                expect: exists
                message: "{id} は写せません"
            do:
              - set: {in: {schemaId: choice}, path: copied, value: {${'$'}copy: guard, ${'$'}of: self}, of: self}
          - id: frame-choice
            label: 枠の種類を写す
            target: {entity: choice}
            do:
              - set: {in: {schemaId: choice}, path: frame.kind, value: {${'$'}copy: plain, ${'$'}of: self}, of: self}
          - id: frame-fixed
            label: 枠の種類を決める
            target: {entity: choice}
            params:
              - {key: size, label: 大きさ, type: int, min: 1, max: 5}
            do:
              - set: {in: {schemaId: choice}, path: frame.kind, value: c, of: self}
              - set: {in: {schemaId: choice}, path: frame.size, value: ${'$'}size, of: self}
    """.trimIndent()
    private val choiceView = """
        id: choice-by-level
        name: 水準別
        rows:
          match:
            - node: {entity: choice, bind: c}
          where:
            - {of: c, path: level, notEquals: LOW}
            - or:
                - {of: c, path: plain, equals: a}
                - {not: {of: c, path: plain, oneOf: [b, c]}}
        columns:
          - {label: 名前, schemaId: choice, path: name}
          - label: 低の数
            schemaId: choice
            value:
              map:
                format: "{low}/{all}"
                with:
                  low: {count: {all: {match: [{node: {entity: choice, bind: x}}], where: [{of: x, path: level, equals: LOW}], of: x}}}
                  all: {count: {path: "marks[*].kind"}}
              using: {"0/0": ""}
    """.trimIndent()
    private val choiceMatrix = """
        id: choice-level-matrix
        name: 選択×水準
        kind: matrix
        rows: { idPattern: "CH-*" }
        unclassified: false
        cells:
          match:
            - node: { entity: choice, bind: c }
          of: c
          columns:
            path: level
            values:
              - { value: HIGH, label: 高 }
              - { value: MID, label: 中 }
              - { value: LOW, label: 低 }
    """.trimIndent()
    private val choiceSections = """
        |  - id: choices
        |    label: 選択
        |    group: 全体
        |    view: choice-by-level
        |    filter:
        |      match:
        |        - node: {entity: choice, bind: c}
        |      where:
        |        - {of: c, path: level, equals: HIGH}
        |      expect: exists
        |  - id: choice-levels
        |    label: 水準別
        |    group: 全体
        |    view: choice-level-matrix
    """.trimMargin()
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
            - {key: ratio, type: number, min: 0, max: 1}
            - {key: at, type: datetime}
            - {key: clock, type: time}
            - {key: file, type: file}
    """.trimIndent()
}
