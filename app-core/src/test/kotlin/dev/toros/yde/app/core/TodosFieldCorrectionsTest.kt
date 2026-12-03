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
    /** target が null なら、全体の生成の計画。 */
    private fun plan(dir: Path, corrections: String, target: String? = "basic-entities") = run {
        Files.writeString(dir.resolve("design/basic/inputs/entities/corrections-test.yaml"), "corrections: $corrections\n")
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
        // 型から継承した選択肢の中の項目も、レコードには 1 件ずつあるので、直接オーバーライドできる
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
    fun `基底の種類に合わない属性と逆転した範囲と読めない正規表現は 部分生成でも止まる`() = copy { dir ->
        // basic-entities の検査（checks）が止めるので、確定の後の検証（basic-final）を通らない部分生成（detail-tables）でも止まる
        // （削除した古い多段のパイプラインでは、業務スキーマを解決し直すとき＝$schemaModel に止まっていた入力）
        val inputs = listOf(
            "[{id: COR-200, target: FLD-todo.due_on, set: {maxLength: 5}, reason: 日付に文字数}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.due_on の maxLength）は受け付けません。maxLength を指定できるのは、基底の種類が string の項目です（この項目の基底の種類は date）"),
            "[{id: COR-200, target: FLD-todo.title, set: {min: 3}, reason: 文字に数の範囲}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title の min）は受け付けません。min を指定できるのは、基底の種類が int・number の項目です（この項目の基底の種類は string）"),
            "[{id: COR-200, target: FLD-todo.title, set: {format: yyyy}, reason: 文字に表示の形}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title の format）は受け付けません。format を指定できるのは、基底の種類が int・number・date・time・datetime の項目です（この項目の基底の種類は string）"),
            "[{id: COR-200, target: FLD-todo.title, set: {pattern: '([a-z'}, reason: 読めない正規表現}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([a-z"),
            // 形（pattern）は、参照・ID・日付の項目と、配列の中の項目でも、正規表現として検査する
            "[{id: COR-200, target: FLD-todo.category, set: {pattern: '(['}, reason: 参照の項目}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.category）の pattern: pattern が正規表現として不正です: (["),
            "[{id: COR-200, target: FLD-todo.due_on, set: {pattern: '(['}, reason: 日付の項目}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.due_on）の pattern: pattern が正規表現として不正です: (["),
            "[{id: COR-200, target: FLD-todo.comments.item.body, set: {pattern: '(['}, reason: 配列の中の項目}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.comments.item.body）の pattern: pattern が正規表現として不正です: (["),
            // マップと、読めない正規表現を要素に持つ配列も、文字にした形が正規表現として読めないので止まる
            "[{id: COR-200, target: FLD-todo.title, set: {pattern: {a: 1}}, reason: マップ}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: {a=1}"),
            "[{id: COR-200, target: FLD-todo.title, set: {pattern: ['([']}, reason: 配列}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: [([]"),
            "[{id: COR-200, target: FLD-todo.status, set: {minLength: 1}, reason: 選択肢に文字数}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.status の minLength）は受け付けません。minLength を指定できるのは、基底の種類が string の項目です（この項目の基底の種類は enum）"),
            "[{id: COR-200, target: FLD-todo.due_on, set: {max: 3}, reason: 日付に数の範囲}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.due_on の max）は受け付けません。max を指定できるのは、基底の種類が int・number の項目です（この項目の基底の種類は date）"),
            "[{id: COR-200, target: FLD-todo.tags, set: {pattern: '^1'}, reason: 配列に形}]" to
                listOf("basic-entities: オーバーライド COR-200（対象 FLD-todo.tags の pattern）は受け付けません。pattern を指定できるのは、基底の種類が string・id・ref・file・date・time・datetime の項目です（この項目の基底の種類は array）"),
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
        // 正しい入力は通る
        assertEquals(emptyList(), plan(dir, "[{id: COR-200, target: FLD-todo.title, set: {minLength: 2, maxLength: 60, pattern: '^[^ ].*'}, reason: 狭める}]", target = "detail-tables").errors)
        // 属性ごとの入力エラーは、まとめて報告する（1 件ずつの文面。1 つ直して再実行する回数を減らす）
        val several = plan(dir, "[{id: COR-200, target: FLD-todo.title, set: {maxLength: 150, pattern: '([', min: 3, default: [a]}, reason: 複数}, " +
            "{id: COR-201, target: FLD-todo.due_on, set: {format: 'yyyy-bb', default: abc, maxLength: 3}, reason: 複数}, {id: COR-202, target: FLD-todo.tags, set: {unique: [name], default: null}, reason: 複数}]", target = "basic-entities")
        val expected = listOf(
            "オーバーライド COR-200（対象 FLD-todo.title の maxLength: 150）は、業務モデルの maxLength: 100 より緩いため、受け付けません。",
            "オーバーライド COR-200（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([",
            "オーバーライド COR-200（対象 FLD-todo.title の min）は受け付けません。min を指定できるのは、基底の種類が int・number の項目です",
            "オーバーライド COR-200（対象 FLD-todo.title の default）は受け付けません。基底の種類が string の項目の初期値は、値を 1 つ書きます",
            "オーバーライド COR-201（対象 FLD-todo.due_on）の format: format が日付の形（DateTimeFormatter）として読めません: yyyy-bb",
            "オーバーライド COR-201（対象 FLD-todo.due_on）の default: 「初期値」は形式（",
            "オーバーライド COR-201（対象 FLD-todo.due_on の maxLength）は受け付けません。maxLength を指定できるのは、基底の種類が string の項目です",
            "オーバーライド COR-202（対象 FLD-todo.tags）の unique: unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）",
            "オーバーライド COR-202（対象 FLD-todo.tags の default: null）は受け付けません。",
        )
        assertEquals(expected.size, several.errors.size, several.errors.toString())
        for ((error, start) in several.errors.zip(expected)) assertTrue(error.startsWith("basic-entities: $start"), "$start: $error")
        // 競合（$compose）と、属性ごとの入力エラー（$fail）は、別の検査なので、一緒に報告する
        val both = plan(dir, "[{id: COR-200, target: FLD-todo.title, set: {maxLength: 60}, reason: A}, {id: COR-201, target: FLD-todo.title, set: {maxLength: 80, pattern: '(['}, reason: B}]", target = "basic-entities")
        assertEquals(2, both.errors.size, both.errors.toString())
        assertTrue("basic-entities: オーバーライド COR-201（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([" in both.errors, both.errors.toString())
        assertTrue(both.errors.any { "basic-entities.checks" in it && "「FLD-todo.title」の maxLength に異なる個別指定" in it }, both.errors.toString())
    }

    @Test
    fun `書式として読めない format は 部分生成でも止まり 読める書式はレコードへ適用する`() {
        // basic-entities の検査（checks）が、対象の項目と同じ基底の種類の項目の定義として、本体と同じ検査（$fieldIssues）で検査する（削除した古い多段のパイプラインでは、$schemaModel が止めていた入力）
        fun unreadable(target: String, kind: String, format: String) = "basic-entities: オーバーライド COR-200（対象 $target）の format: format が${kind}として読めません: $format"
        copy { dir ->
            val stopped = plan(dir, "[{id: COR-200, target: FLD-todo.due_on, set: {format: 'yyyy-bb'}, reason: 読めない日付の書式}]", target = "detail-tables")
            assertTrue(unreadable("FLD-todo.due_on", "日付の形（DateTimeFormatter）", "yyyy-bb") in stopped.errors, stopped.errors.toString())
            assertTrue(stopped.outputs.none { it.generator in setOf("basic-entities", "detail-tables") })
            assertTrue(stopped.transaction.operations.isEmpty())
            // マップと真偽値も、文字にした形が書式として読めないので止まる
            assertEquals(listOf(unreadable("FLD-todo.due_on", "日付の形（DateTimeFormatter）", "{a=1}")),
                plan(dir, "[{id: COR-200, target: FLD-todo.due_on, set: {format: {a: 1}}, reason: マップ}]", target = "basic-entities").errors)
            assertEquals(listOf(unreadable("FLD-todo.due_on", "日付の形（DateTimeFormatter）", "true")),
                plan(dir, "[{id: COR-200, target: FLD-todo.due_on, set: {format: true}, reason: 真偽値}]", target = "basic-entities").errors)
            val readable = plan(dir, "[{id: COR-200, target: FLD-todo.due_on, set: {format: yyyy/MM/dd}, reason: 読める日付の書式}]", target = "detail-tables")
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
                val stopped = plan(dir, "[{id: COR-200, target: $target, set: {format: '$format'}, reason: 読めない書式}]")
                assertEquals(listOf(unreadable(target, kind, format)), stopped.errors, target)
                assertTrue(stopped.transaction.operations.isEmpty())
            }
            assertEquals("#,##0", records(dir, "[{id: COR-200, target: FLD-extra.qty, set: {format: '#,##0'}, reason: 読める数の書式}]").getValue("FLD-extra.qty")["format"])
            assertEquals("HH:mm", records(dir, "[{id: COR-200, target: FLD-extra.clock, set: {format: 'HH:mm'}, reason: 読める時刻の書式}]").getValue("FLD-extra.clock")["format"])
        }
    }

    @Test
    fun `配列の要素の形に合わない unique は 全体の生成でも部分生成でも止まる`() = copy { dir ->
        // basic-entities の検査（checks）が、対象の項目と同じ要素の形を持つ配列の項目の定義として、本体と同じ検査（$fieldIssues）で検査する（削除した古い多段のパイプラインでは、$schemaModel が止めていた入力）。
        // 止めないと、レコードに不正な unique が入るか、適用されずに業務モデルの unique まで外れて、テーブルの一意インデックスが変わる
        val malformed = "basic-entities: オーバーライド COR-900（対象 FLD-todo.tags の unique）は受け付けません。unique は、true・false か、比べる項目のキーの一覧（例 [name]）で書きます"
        val quoted = "basic-entities: オーバーライド COR-900（対象 FLD-todo.tags の unique）は受け付けません。unique の true・false は、引用符を付けずに書きます（引用符を付けた値は文字で、真偽値として読まれません）"
        val nested = "basic-entities: オーバーライド COR-900（対象 FLD-todo.comments の unique）は受け付けません。unique のキーの一覧の要素は、比べる項目のキー（文字）だけです（例 [name]。配列・マップ・空の値は書けません）"
        fun definition(target: String, issue: String) = "basic-entities: オーバーライド COR-900（対象 $target）の unique: $issue"
        val inputs = listOf(
            // 要素が参照（スカラー）の配列に、キーの一覧
            "[{id: COR-900, target: FLD-todo.tags, set: {unique: [name]}, reason: 検査}]" to
                listOf(definition("FLD-todo.tags", "unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）")),
            // 要素が object の配列に、要素の項目に無いキー
            "[{id: COR-900, target: FLD-todo.comments, set: {unique: [nothing]}, reason: 検査}]" to
                listOf(definition("FLD-todo.comments", "unique のキー「nothing」は要素の項目にありません")),
            // true・false でも、キーの一覧でもない値
            "[{id: COR-900, target: FLD-todo.tags, set: {unique: abc}, reason: 検査}]" to listOf(malformed),
            // 要素がエンティティの配列と、要素が object の配列に、true
            "[{id: COR-900, target: FLD-todo.tasks, set: {unique: true}, reason: 検査}]" to
                listOf(definition("FLD-todo.tasks", "要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）")),
            "[{id: COR-900, target: FLD-todo.comments, set: {unique: true}, reason: 検査}]" to
                listOf(definition("FLD-todo.comments", "要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）")),
            // 引用符を付けた 'true'（文字。真偽値ではない）
            "[{id: COR-900, target: FLD-todo.tags, set: {unique: 'true'}, reason: 検査}]" to listOf(quoted),
            // キーの一覧の要素が、文字でない（配列の配列）
            "[{id: COR-900, target: FLD-todo.comments, set: {unique: [[body]]}, reason: 検査}]" to listOf(nested),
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
                plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: $value}, reason: 検査}]").errors, value)
        }
        // 引用符を付けた 'true' と、配列の配列も、オーバーライドの ID と対象を示す文面の 1 件だけ
        assertEquals(listOf(quoted), plan(dir, "[{id: COR-900, target: FLD-todo.tags, set: {unique: 'true'}, reason: 検査}]").errors)
        assertEquals(listOf(quoted), plan(dir, "[{id: COR-900, target: FLD-todo.tags, set: {unique: 'false'}, reason: 検査}]").errors)
        assertEquals(listOf(nested), plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: [[body]]}, reason: 検査}]").errors)
        assertEquals(listOf(nested), plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: [body, {key: date}]}, reason: 検査}]").errors)
        // 一覧の要素が、null か、空白だけの文字
        assertEquals(listOf(nested), plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: [null]}, reason: 検査}]").errors)
        assertEquals(listOf(nested), plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: [body, '  ']}, reason: 検査}]").errors)
        // 一覧の要素が数と真偽値のときは、項目のキーとして照合する（要素の項目に無いキー）
        assertEquals(listOf(definition("FLD-todo.comments", "unique のキー「1」は要素の項目にありません"), definition("FLD-todo.comments", "unique のキー「true」は要素の項目にありません")),
            plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: [1, true]}, reason: 検査}]").errors)
        // 配列でない項目の unique は、基底の種類に合わない属性として止まる。書けない形の値なら、その文面も出る
        val notArray = "basic-entities: オーバーライド COR-900（対象 FLD-tag.name の unique）は受け付けません。unique を指定できるのは、基底の種類が array の項目です（この項目の基底の種類は string）"
        assertEquals(listOf(notArray), plan(dir, "[{id: COR-900, target: FLD-tag.name, set: {unique: [name]}, reason: 検査}]").errors)
        assertEquals(listOf(notArray, malformed.replace("FLD-todo.tags", "FLD-tag.name")), plan(dir, "[{id: COR-900, target: FLD-tag.name, set: {unique: abc}, reason: 検査}]").errors)
        // 要素の形に合う unique は通る（要素が object の配列と、要素がエンティティの配列のキーの一覧。要素がスカラーの配列の true と false）
        assertEquals(emptyList(), plan(dir, "[{id: COR-900, target: FLD-todo.comments, set: {unique: [date, body]}, reason: 検査}, " +
            "{id: COR-901, target: FLD-todo.tasks, set: {unique: [title]}, reason: 検査}, {id: COR-902, target: FLD-todo.tags, set: {unique: true}, reason: 検査}]").errors)
    }

    @Test
    fun `再帰する型の配列の unique は その型の項目のキーで検証する`() = copy(extra = true) { dir ->
        // 型 part の項目 next は、part の配列。業務モデルは、同じ型に戻る箇所の要素を recursiveType で打ち切り、その型の項目を要素に持たせない。
        // 検査は、名前付きの型（業務モデルの types）から項目のキーを読む（要素を、項目の無い object として検証すると、正しいキーの一覧を誤って止める）
        val records = records(dir, "[{id: COR-900, target: FLD-extra.left.next, set: {unique: [note]}, reason: 検査}, " +
            "{id: COR-901, target: FLD-extra.right.next, set: {unique: [note, next]}, reason: 検査}]")
        assertEquals(listOf("note"), records.getValue("FLD-extra.left.next")["unique"])
        assertEquals(listOf("note", "next"), records.getValue("FLD-extra.right.next")["unique"])
        assertEquals(listOf("COR-900"), corrections(records.getValue("FLD-extra.left.next")))
        // その型の項目に無いキーと、true は止まる（要素は object）
        fun definition(target: String, issue: String) = "basic-entities: オーバーライド COR-900（対象 $target）の unique: $issue"
        val inputs = listOf(
            "[{id: COR-900, target: FLD-extra.left.next, set: {unique: [nothing]}, reason: 検査}]" to
                definition("FLD-extra.left.next", "unique のキー「nothing」は要素の項目にありません"),
            "[{id: COR-900, target: FLD-extra.left.next, set: {unique: [note, nothing]}, reason: 検査}]" to
                definition("FLD-extra.left.next", "unique のキー「nothing」は要素の項目にありません"),
            "[{id: COR-900, target: FLD-extra.left.next, set: {unique: true}, reason: 検査}]" to
                definition("FLD-extra.left.next", "要素が object の配列の unique は、比べる項目のキーの一覧で書きます（例 unique: [name]）"),
            // 要素がマップの配列（要素は、スカラーでも object でもない）には、true もキーの一覧も書けない
            "[{id: COR-900, target: FLD-extra.nested, set: {unique: true}, reason: 検査}]" to
                definition("FLD-extra.nested", "unique: true は要素がスカラー（文字・数・選択肢・参照など）の配列でのみ使用できます"),
            "[{id: COR-900, target: FLD-extra.nested, set: {unique: [note]}, reason: 検査}]" to
                definition("FLD-extra.nested", "unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）"),
            // 要素が文字の配列に、キーの一覧
            "[{id: COR-900, target: FLD-extra.list, set: {unique: [a]}, reason: 検査}]" to
                definition("FLD-extra.list", "unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）"),
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes)
            assertEquals(listOf(expected), plan.errors, changes)
            assertTrue(plan.outputs.none { it.generator == "basic-entities" }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        assertEquals(true, records(dir, "[{id: COR-900, target: FLD-extra.list, set: {unique: true}, reason: 検査}]").getValue("FLD-extra.list")["unique"])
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
        val plan = plan(dir, "[{id: COR-201, target: FLD-todo.tags, set: {unique: true}, reason: 同じタグは 1 度だけ}, " +
            "{id: COR-202, target: FLD-todo.comments, set: {unique: [body]}, reason: 同じ本文のコメントは 1 件だけ}]", target = "detail-tables")
        val records = records(plan)
        val tags = records.getValue("FLD-todo.tags")
        assertEquals(true, tags["unique"])
        assertEquals("present", (tags["attributeStates"] as Map<*, *>)["unique"])
        assertEquals(listOf("COR-201"), corrections(tags))
        // キーの一覧（配列の値）も、そのままレコードに入る（変換の条件 notEquals は、配列の値では成り立たない）
        val comments = records.getValue("FLD-todo.comments")
        assertEquals(listOf("body"), comments["unique"])
        assertEquals("present", (comments["attributeStates"] as Map<*, *>)["unique"])
        assertEquals(listOf("COR-202"), corrections(comments))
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
            "[{id: COR-900, target: FLD-todo.status, set: {default: NOPE}, reason: 選択肢に無い値}]" to
                "basic-entities: オーバーライド COR-900（対象 FLD-todo.status）の default: 「初期値」の値「NOPE」は選択肢 [OPEN, IN_PROGRESS, SUSPENDED, CLOSED, CANCELED] に含まれていません",
            "[{id: COR-900, target: FLD-todo.due_on, set: {default: abc}, reason: 日付でない値}]" to
                "basic-entities: オーバーライド COR-900（対象 FLD-todo.due_on）の default: 「初期値」は形式（^\\d{4}-\\d{2}-\\d{2}\$）に一致していません（現在値: abc）",
            // 形式には合うが、日付として存在しない値（構造の検証は通る。文書の検証と同じ「値として読めるか」の検査が止める）
            "[{id: COR-900, target: FLD-todo.due_on, set: {default: 2026-02-30}, reason: 存在しない日付}]" to
                "basic-entities: オーバーライド COR-900（対象 FLD-todo.due_on）の default: 「初期値」は日付として読めません（現在値: 2026-02-30）",
        )
        for ((changes, expected) in inputs) {
            val plan = plan(dir, changes, target = "detail-tables")
            assertTrue(expected in plan.errors, "$changes: ${plan.errors}")
            assertTrue(plan.outputs.none { it.generator in setOf("basic-entities", "detail-tables") }, changes)
            assertTrue(plan.transaction.operations.isEmpty())
        }
        val records = records(dir, "[{id: COR-900, target: FLD-todo.status, set: {default: CLOSED}, reason: 選択肢の値}, " +
            "{id: COR-901, target: FLD-todo.due_on, set: {default: 2026-12-31}, reason: 日付}]")
        assertEquals("CLOSED", records.getValue("FLD-todo.status")["default"])
        assertEquals("2026-12-31", records.getValue("FLD-todo.due_on")["default"].toString())
    }

    @Test
    fun `数と真偽値と日時と時刻の項目の default も 基底の種類に合わない値で止まる`() = copy(extra = true) { dir ->
        fun stopped(target: String, issue: String) = "basic-entities: オーバーライド COR-900（対象 $target）の default: 「初期値」$issue"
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
            val plan = plan(dir, "[{id: COR-900, target: $target, set: {default: $value}, reason: 検査}]")
            assertEquals(listOf(stopped(target, issue)), plan.errors, "$target: $value")
            assertTrue(plan.transaction.operations.isEmpty())
        }
        // 基底の種類に合う値は通る
        val records = records(dir, "[{id: COR-900, target: FLD-extra.ratio, set: {default: 0.5}, reason: 数}, {id: COR-901, target: FLD-extra.clock, set: {default: '10:00'}, reason: 時刻}, " +
            "{id: COR-902, target: FLD-extra.inline, set: {default: b}, reason: 選択肢}]")
        assertEquals(0.5, records.getValue("FLD-extra.ratio")["default"])
        assertEquals("10:00", records.getValue("FLD-extra.clock")["default"])
        assertEquals("b", records.getValue("FLD-extra.inline")["default"])
    }

    @Test
    fun `スカラーの項目への配列とマップと null と 選択肢の項目への空文字の default は 全体の生成でも部分生成でも止まる`() {
        // 本体の検査（$fieldIssues）は、スカラーの項目に入れた配列・マップを指摘せず、null と空文字を「値が無い」と読むので、値の種類は、条件の is で先に止める。
        // 止めないと、配列や null が、レコード・テーブル・Mapper のプログラム設計の初期値まで届く
        fun scalar(target: String, base: String) = "basic-entities: オーバーライド COR-900（対象 $target の default）は受け付けません。基底の種類が $base の項目の初期値は、値を 1 つ書きます（配列とマップは書けません）"
        fun blank(target: String, base: String) = "basic-entities: オーバーライド COR-900（対象 $target の default）は受け付けません。基底の種類が $base の項目の初期値に、空文字は書けません（空文字を初期値にできるのは、基底の種類が string の項目です）"
        fun nil(target: String) = "basic-entities: オーバーライド COR-900（対象 $target の default: null）は受け付けません。オーバーライドでは、初期値を外せません（null は書けません）。" +
            "項目が初期値を持つかどうかは業務の事実なので、初期値を外すときは、業務モデル（.yde/schemas/business）を直します"
        fun change(target: String, value: String) = "[{id: COR-900, target: $target, set: {default: $value}, reason: 検査}]"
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
            val records = records(dir, "[{id: COR-900, target: FLD-todo.summary, set: {default: ''}, reason: 空文字}, " +
                "{id: COR-901, target: FLD-todo.category, set: {default: CAT-001}, reason: 参照}, {id: COR-902, target: FLD-todo.tags, set: {default: [TAG-001]}, reason: 配列}]")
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
            val records = records(dir, "[{id: COR-900, target: FLD-extra.left, set: {default: {note: a}}, reason: object}, {id: COR-901, target: FLD-extra.id, set: {default: X-1}, reason: ID}]")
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
        val id = records(dir, "[{id: COR-200, target: FLD-todo.id, set: {description: $shared}, reason: 代表の説明にそろえる}]").getValue("FLD-todo.id")
        assertEquals(shared, id["description"])
        assertEquals(listOf("COR-200"), corrections(id))
        val declared = rows(id, "origins").filter { it["kind"] == "derived" }.mapNotNull { (it["value"] as? Map<*, *>)?.get("description") }
        assertEquals(listOf(listed, detailed), declared)
        // 異なる説明のオーバーライド同士は、後の文を採用せず、競合として止まる
        val conflict = plan(dir, "[{id: COR-200, target: FLD-todo.id, set: {description: $shared}, reason: A}, {id: COR-201, target: FLD-todo.id, set: {description: 別の代表文}, reason: B}]")
        assertTrue(conflict.errors.any { "「FLD-todo.id」の description に異なる個別指定" in it }, conflict.errors.toString())
        assertTrue(conflict.transaction.operations.isEmpty())
        // 片方の側面にだけある属性（説明を片方から削除する）と、名称の違いも、属性ごとに出る
        Files.writeString(common, original.replaceFirst("        description: $shared\n", "").replaceFirst("        label: ID\n        type: TODO番号\n        required: true\n        description: $shared", "        label: 番号\n        type: TODO番号\n        required: true\n        description: $shared"))
        val partial = plan(dir, "[]").errors.joinToString("\n")
        assertTrue("「FLD-todo.id」の 側面ごとの値.description に異なる" in partial && "「FLD-todo.id」の 側面ごとの値.label に異なる" in partial, partial)
    }

    @Test
    fun `前回の生成物に対象が残っていても 今回の業務モデルから消えた項目へのオーバーライドは止まる`() = copy(extra = true) { dir ->
        val change = "[{id: COR-200, target: FLD-extra.right.note, set: {maxLength: 60}, reason: 右側の注記}]"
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
        assertTrue(failed.errors.any { "basic-entities" in it && "変更対象「FLD-extra.right.note」が今回の導出・追加にありません" in it && "COR-200" in it }, failed.errors.toString())
        assertTrue(failed.transaction.operations.isEmpty())
        assertEquals(saved, Files.readString(entities), "失敗した計画は、前回の生成物を変更しない")
    }

    @Test
    fun `操作の名称と エンティティの区分のオーバーライドも レコードへ適用する`() = copy { dir ->
        // タグの区分の指定（方式 entity-class）を外して、オーバーライドだけで割り当てる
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
        // 区分で決まるもの（同時更新の版の項目の追加先）は、オーバーライドだけで割り当てた区分にも従う
        assertEquals("SPC-optimistic-lock", records.getValue("FLD-tag.version")["addedBy"])
    }

    @Test
    fun `区分の割当は オーバーライドが方式の指定より優先し 版の項目の追加先も確定した区分に従う`() = copy { dir ->
        val input = dir.resolve("design/basic/inputs/entities/corrections.yaml")
        val original = Files.readString(input)
        fun candidates(record: Map<*, *>) = rows(record, "origins").filter { it["kind"] in setOf("correction", "rule") }
            .map { Triple(it["kind"], it["source"], (it["value"] as Map<*, *>)["entityClass"]) }
        // オーバーライドが無ければ、方式の指定の区分（タグはマスタ。版の項目は、区分 CLS-transaction のエンティティにだけ追加される）
        val before = records(dir, "[]")
        assertEquals("CLS-master", before.getValue("ENT-tag")["entityClass"])
        assertFalse(before.containsKey("FLD-tag.version"))
        assertEquals("SPC-optimistic-lock", before.getValue("FLD-todo.version")["addedBy"])
        // 同じエンティティに、方式の指定と違う区分のオーバーライドを書くと、オーバーライドの区分になる（競合にならない）。
        // 根拠には、採用したオーバーライドと、採用しなかった方式の指定の両方が、書いた区分と一緒に残る（採用したほうは、レコードの entityClass と同じ区分）
        val plan = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}, " +
            "{id: COR-203, target: ENT-todo, set: {entityClass: CLS-master}, reason: TODO を台帳にする}]", target = "basic-operations")
        val records = records(plan)
        val tag = records.getValue("ENT-tag")
        assertEquals("CLS-transaction", tag["entityClass"])
        assertEquals(listOf(Triple("correction", "COR-202", "CLS-transaction"), Triple("rule", "SPC-class-ENT-tag", "CLS-master")), candidates(tag))
        // 版の項目の追加先は、確定した区分で決まる（方式の指定の設定ではない）: タグに追加し、TODO には追加しない
        val version = records.getValue("FLD-tag.version")
        assertEquals("SPC-optimistic-lock", version["addedBy"])
        assertEquals("ENT-tag", version["owner"])
        assertEquals(listOf("id", "name", "version"), rows(tag, "items").map { it["key"] })
        val todo = records.getValue("ENT-todo")
        assertEquals("CLS-master", todo["entityClass"])
        assertEquals(listOf(Triple("correction", "COR-203", "CLS-master"), Triple("rule", "SPC-class-ENT-todo", "CLS-transaction")), candidates(todo))
        assertFalse(records.containsKey("FLD-todo.version"))
        assertTrue(rows(todo, "items").none { it["auto"] == "revision" })
        // 子エンティティ（作業項目）は、版を追加する区分でも、版を持たない（追加しなかった理由が、根拠に残る）
        val task = before.getValue("ENT-todo-task")
        assertEquals("CLS-transaction", task["entityClass"])
        assertFalse(before.containsKey("FLD-todo-task.version"))
        assertTrue(rows(task, "origins").any { it["source"] == "SPC-optimistic-lock" && (it["value"] as Map<*, *>)["heldBy"] == "ENT-todo" })
        // 子エンティティの区分をオーバーライドで変えると、版を追加する区分ではなくなるので、その根拠は付かない
        val child = records(dir, "[{id: COR-204, target: ENT-todo-task, set: {entityClass: CLS-master}, reason: 作業項目を台帳にする}]").getValue("ENT-todo-task")
        assertEquals("CLS-master", child["entityClass"])
        assertTrue(rows(child, "origins").none { it["source"] == "SPC-optimistic-lock" })
        // 方式の指定と同じ区分のオーバーライドは、そのまま通る（結果は同じ区分）
        assertEquals("CLS-master", records(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-master}, reason: 同じ区分}]").getValue("ENT-tag")["entityClass"])
        // 版の項目のキーの重なりの検査も、確定した区分に従う: キーを name にすると、区分を CLS-transaction にしたタグの項目 name と重なる
        Files.writeString(input, original.replace("      key: version", "      key: name"))
        assertEquals(emptyList(), plan(dir, "[]").errors, "タグがマスタのままなら、重ならない")
        assertEquals(
            listOf("basic-entities: 方式の指定 SPC-optimistic-lock（対象 CLS-transaction・方式 optimistic-lock）が追加する版の項目のキー「name」は、ENT-tag の項目 FLD-tag.name と同じです。" +
                "設定 settings.key を、この区分のエンティティの項目に無いキーにします"),
            plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}]").errors,
        )
        Files.writeString(input, original)
        // 違う区分のオーバーライド同士は、今までどおり競合で止まる（オーバーライドの間に優先は無い）
        val conflict = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: A}, {id: COR-203, target: ENT-tag, set: {entityClass: CLS-master}, reason: B}]")
        assertTrue(conflict.errors.any { "basic-entities" in it && "「ENT-tag」の entityClass に異なる個別指定" in it && "COR-202" in it && "COR-203" in it }, conflict.errors.toString())
        assertTrue(conflict.transaction.operations.isEmpty())
        // 作っていない区分と、区分でない ID は、今までどおり対象の無い変更として止まる（部分生成でも）
        val missing = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-nothing}, reason: 作っていない区分}]", target = "detail-tables")
        assertTrue(missing.errors.any { "basic-entities" in it && "変更対象「CLS-nothing」" in it && "COR-202" in it }, missing.errors.toString())
        assertTrue(missing.transaction.operations.isEmpty())
        val notClass = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: ENT-todo}, reason: 区分でない ID}]")
        assertTrue(notClass.errors.any { "basic-entities" in it && "変更対象「ENT-todo」" in it && "COR-202" in it }, notClass.errors.toString())
        // 採用されない方式の指定の区分も、作った区分にあること（オーバーライドで別の区分にしても、指定の誤りは止まる）
        Files.writeString(input, original.replace("    target: ENT-tag\n    rule: entity-class\n    settings:\n      entityClass: CLS-master", "    target: ENT-tag\n    rule: entity-class\n    settings:\n      entityClass: CLS-nothing"))
        val unused = plan(dir, "[{id: COR-202, target: ENT-tag, set: {entityClass: CLS-transaction}, reason: タグも取引にする}]")
        assertTrue(unused.errors.any { "basic-entities" in it && "変更対象「CLS-nothing」" in it && "SPC-class-ENT-tag" in it }, unused.errors.toString())
        assertTrue(unused.transaction.operations.isEmpty())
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
            - {key: ratio, type: number, min: 0, max: 1}
            - {key: at, type: datetime}
            - {key: clock, type: time}
            - {key: file, type: file}
    """.trimIndent()
}
