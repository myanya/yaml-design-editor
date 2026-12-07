package dev.toros.yde.yaml.structure

import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.scalarText
import dev.toros.yde.yaml.structure.UnknownFieldsPolicy

/*
 * 最小の構造のスキーマ（P27 段C の C-1。ROADMAP の SC-01〜04）。
 * 利用者が書くスキーマ（意味のスキーマ）から導出され、yaml-core はこれだけを使って文書の構造を検証する。
 * 持つのは、値の形・必須・値の形式的なチェック（選択肢・範囲・文字数・形式）・選択肢の値ごとの項目（cases）・
 * 未定義の項目の扱い・定義への参照（再帰）・値の形ごとの決まり、だけ。
 * ID・参照・関係・参照先の範囲・フェーズ・表示のヒントを知らない（導出のときに、意味の側が畳むか落とす）。
 * 指摘の文面のために、項目の表示名（label）だけは持つ（SC-04）。
 */

/**
 * 値の型。ID と参照は、構造の上では文字列（意味は、意味のスキーマだけが持つ）。
 * 複数行の文字列 text と日付 date（時刻 time・日時 datetime）は、構造の上では string（組込みの型＝意味の側の定義体。
 * 導出のときに string ＋ 形式へ解決される。P33）。
 */
enum class ValueType(val id: String) {
    STRING("string"),
    INT("int"),
    NUMBER("number"),
    BOOLEAN("boolean"),
    ENUM("enum"),
    ARRAY("array"),
    MAP("map"),
    OBJECT("object"),
    ANY("any"),
}

/**
 * 値の形ごとの決まり（SC-03）: スカラーならこの決まり・オブジェクトならこの決まり・配列ならこの決まり。
 * 値の形を見れば決まりが1つに決まるので、試して戻る処理は要らない（属性付き参照＝スカラーでも {to, 属性…} でも書ける、の形）。
 */
data class ValueShapes(
    val scalar: StructureField? = null,
    val obj: StructureField? = null,
    val array: StructureField? = null,
)

/** 構造のスキーマの項目1つ。 */
data class StructureField(
    val key: String? = null,
    /** 指摘の文面に使う表示名（未指定なら key）。 */
    val label: String? = null,
    val type: ValueType = ValueType.STRING,
    val required: Boolean = false,
    /** ENUM の選択肢。 */
    val values: List<String> = emptyList(),
    /** ENUM の値ごとに、親のオブジェクトへ足される項目。 */
    val cases: Map<String, List<StructureField>> = emptyMap(),
    val item: StructureField? = null,
    val value: StructureField? = null,
    val fields: List<StructureField> = emptyList(),
    val minLength: Int? = null,
    val maxLength: Int? = null,
    /** 形式（正規表現）の一覧。値はすべてに一致すること（型の連鎖で重ねた形式は、導出が一覧にして渡す。P33）。 */
    val patterns: List<String> = emptyList(),
    val min: Double? = null,
    val max: Double? = null,
    /**
     * 配列の要素が重ならないこと（`unique`）。決まり 1 つは比べる項目のキーの組で、空ならスカラーの要素の値そのものを比べる。
     * 決まりが複数あれば、どれも成り立つこと（型と使う側の両方に書いたとき）。
     */
    val unique: List<List<String>> = emptyList(),
    val unknownFields: UnknownFieldsPolicy? = null,
    /** 定義への参照（`名前` か `モジュール#名前`）。 */
    val ref: String? = null,
    /** 非修飾の参照を引くモジュール（読み取りが付ける）。 */
    val module: String? = null,
    val shapes: ValueShapes? = null,
) {
    val displayLabel: String get() = label ?: key ?: "(root)"
}

/** 構造のスキーマ1件: ルートと、名前の付いた定義。catalog は、他のモジュールの定義も引ける一覧（モジュール → 名前 → 定義）。 */
data class StructureSchema(
    val id: String,
    val root: StructureField,
    val definitions: Map<String, StructureField> = emptyMap(),
    val catalog: Map<String, Map<String, StructureField>> = mapOf(id to definitions),
) {
    /** 定義への参照を1段ずつ解決する（使う側に書いた必須・表示名・値のチェックは、定義の側より優先）。循環は打ち切る。 */
    fun resolve(field: StructureField?): StructureField? {
        var current = field ?: return null
        val seen = mutableSetOf<Pair<String, String>>()
        while (current.ref != null) {
            val ref = current.ref!!
            val hash = ref.indexOf('#')
            val moduleId = if (hash >= 0) ref.substring(0, hash) else (current.module ?: id)
            val name = if (hash >= 0) ref.substring(hash + 1) else ref
            val target = catalog[moduleId]?.get(name) ?: return current
            if (!seen.add(moduleId to name)) return current
            current = target.copy(
                key = current.key ?: target.key,
                label = current.label ?: target.label,
                required = current.required || target.required,
                unknownFields = current.unknownFields ?: target.unknownFields,
                cases = current.cases.ifEmpty { target.cases },
                minLength = current.minLength ?: target.minLength,
                maxLength = current.maxLength ?: target.maxLength,
                patterns = (target.patterns + current.patterns).distinct(),
                min = current.min ?: target.min,
                max = current.max ?: target.max,
                unique = (target.unique + current.unique).distinct(),
            )
        }
        return current
    }

    /**
     * オブジェクトの子の項目に、データの選択肢の値に応じた項目（cases）を足して返す。足した項目は、選択肢の項目の直後に入る。
     * inactive は、いまの値では使えない項目のキー → それを使えるようにする選択肢の項目と値。
     * inactive は知らない項目の案内にだけ使うので、読まれたときに作る（節ごとに作ると、選択肢と cases の多い
     * メタスキーマで検証の時間の大半を占めていた。UX-293）。判別の項目といまの値は、合成のときに覚えておく。
     */
    fun effectiveFields(fields: List<StructureField>, node: YNode.Map?): EffectiveStructure {
        val result = mutableListOf<StructureField>()
        val discriminators = mutableListOf<Pair<StructureField, String?>>()
        fun append(child: StructureField, depth: Int) {
            result += child
            if (depth > 32) return
            val eff = resolve(child) ?: child
            if (eff.type != ValueType.ENUM || eff.cases.isEmpty()) return
            val current = child.key?.let { k -> scalarText(node?.entries?.get(k)) }
            if (current != null) eff.cases[current].orEmpty().forEach { append(it, depth + 1) }
            // 入れ子の判別の項目の案内を先に（putIfAbsent で先に入れたものが残る。以前の順のまま）
            discriminators += eff to current
        }
        fields.forEach { append(it, 0) }
        return EffectiveStructure(result) { inactiveKeys(discriminators, result) }
    }

    private fun inactiveKeys(discriminators: List<Pair<StructureField, String?>>, active: List<StructureField>): Map<String, InactiveKey> {
        val inactive = LinkedHashMap<String, InactiveKey>()
        for ((eff, current) in discriminators) {
            for ((value, caseFields) in eff.cases) {
                if (value == current) continue
                for (caseField in caseFields) {
                    val key = caseField.key ?: continue
                    if (key in inactive) continue
                    val enabling = eff.values.filter { v -> eff.cases[v].orEmpty().any { it.key == key } }
                        .ifEmpty { eff.cases.filterValues { list -> list.any { it.key == key } }.keys.toList() }
                    inactive[key] = InactiveKey(eff, enabling)
                }
            }
        }
        active.forEach { it.key?.let(inactive::remove) }
        return inactive
    }
}

/** いまの選択肢の値では使えない項目の案内（選択肢の項目と、その項目を使えるようにする値）。 */
data class InactiveKey(val discriminator: StructureField, val values: List<String>)

/** オブジェクトの実効の項目。使えない項目の案内（inactive）は、読まれたときに作る。 */
class EffectiveStructure(val fields: List<StructureField>, inactiveOf: () -> Map<String, InactiveKey>) {
    val inactive: Map<String, InactiveKey> by lazy(LazyThreadSafetyMode.NONE, inactiveOf)
}

/** 構造のスキーマの読み取り（YAML を読んだままの値から）。知らないキーは誤りにする（導出の出力は、この形に閉じている）。 */
object StructureParser {
    private val TOP_KEYS = setOf("id", "root", "definitions")
    private val FIELD_KEYS = setOf(
        "key", "label", "type", "required", "values", "cases", "item", "value", "fields",
        "minLength", "maxLength", "pattern", "min", "max", "unique", "unknownFields", "\$ref", "shapes",
    )
    private val SHAPE_KEYS = setOf("scalar", "object", "array")

    fun parse(raw: Any?, fallbackId: String): StructureSchema {
        val m = raw as? Map<*, *> ?: error("構造のスキーマのルートはobjectである必要があります")
        m.keys.map { it.toString() }.firstOrNull { it !in TOP_KEYS }?.let { error("構造のスキーマ: 未知のキーです: $it") }
        val id = m["id"]?.toString() ?: fallbackId
        val definitions = parseDefinitions(m["definitions"], id)
        val root = (m["root"] as? Map<*, *>)?.let { parseField(it, null, id, "root") } ?: StructureField(type = ValueType.OBJECT, module = id)
        return StructureSchema(id, root, definitions)
    }

    fun parseDefinitions(raw: Any?, moduleId: String): Map<String, StructureField> =
        (raw as? Map<*, *>)?.entries?.associate { (name, value) ->
            val definition = value as? Map<*, *> ?: error("definitions.$name: objectである必要があります")
            name.toString() to parseField(definition, null, moduleId, "definitions.$name")
        } ?: emptyMap()

    private fun parseField(m: Map<*, *>, key: String?, moduleId: String, where: String): StructureField {
        m.keys.map { it.toString() }.firstOrNull { it !in FIELD_KEYS }?.let { error("$where: 構造のスキーマに書けないキーです: $it") }
        fun child(raw: Any?, at: String): StructureField =
            parseField(raw as? Map<*, *> ?: error("$where.$at はobjectである必要があります"), null, moduleId, "$where.$at")
        fun children(raw: Any?, at: String): List<StructureField> = (raw as? List<*>).orEmpty().mapIndexed { i, f ->
            val fm = f as? Map<*, *> ?: error("$where.$at[$i] はobjectである必要があります")
            parseField(fm, fm["key"]?.toString(), moduleId, "$where.$at[$i]")
        }
        val typeName = m["type"]?.toString()
        val shapes = (m["shapes"] as? Map<*, *>)?.let { sm ->
            sm.keys.map { it.toString() }.firstOrNull { it !in SHAPE_KEYS }?.let { error("$where.shapes: 未知の形です: $it（${SHAPE_KEYS.joinToString(" / ")}）") }
            ValueShapes(
                scalar = sm["scalar"]?.let { child(it, "shapes.scalar") },
                obj = sm["object"]?.let { child(it, "shapes.object") },
                array = sm["array"]?.let { child(it, "shapes.array") },
            )
        }
        return StructureField(
            key = key,
            label = m["label"]?.toString(),
            type = if (typeName == null) ValueType.STRING
            else ValueType.entries.firstOrNull { it.id == typeName } ?: error("$where: 構造のスキーマに無い型です: $typeName"),
            required = (m["required"] as? Boolean) ?: false,
            values = (m["values"] as? List<*>).orEmpty().map { it.toString() },
            cases = (m["cases"] as? Map<*, *>)?.entries?.associate { (v, defs) -> v.toString() to children(defs, "cases.$v") } ?: emptyMap(),
            item = m["item"]?.let { child(it, "item") },
            value = m["value"]?.let { child(it, "value") },
            fields = children(m["fields"], "fields"),
            minLength = intOf(m, "minLength", "$where.minLength"),
            maxLength = intOf(m, "maxLength", "$where.maxLength"),
            // 形式は 1 つ（文字列）でも一覧（すべてに一致）でも書ける
            patterns = when (val p = m["pattern"]) {
                null -> emptyList()
                is List<*> -> p.map { it.toString() }
                else -> listOf(p.toString())
            },
            min = numberOf(m, "min", "$where.min"),
            max = numberOf(m, "max", "$where.max"),
            unique = parseUnique(m["unique"], "$where.unique"),
            unknownFields = m["unknownFields"]?.toString()?.let { raw ->
                UnknownFieldsPolicy.parse(raw) ?: error("$where.unknownFields は allow / warning / error のいずれかである必要があります: $raw")
            },
            ref = m["\$ref"]?.toString(),
            module = moduleId,
            shapes = shapes,
        )
    }

    /**
     * 整数で書く制約（minLength・maxLength など）の値。書いていない（値が null も）なら null。整数でない値（文字・小数・真偽値・配列・マップ。
     * 引用符を付けた数も文字）は、「書いていない」と同じにせず、定義のエラーにする（書いた制約が、黙って効かなくなるのを防ぐ）。
     * where は、文面に出す場所（省けばキー）。利用者が書くスキーマの読み取り（semantic-core の SchemaTreeParser）も、同じ読み方を使う。
     */
    fun intOf(m: Map<*, *>, key: String, where: String = key): Int? = when (val raw = m[key]) {
        null -> null
        is Int -> raw
        is Long -> raw.takeIf { it in Int.MIN_VALUE..Int.MAX_VALUE }?.toInt() ?: error("$where は整数で書きます: ${shown(raw)}")
        else -> error("$where は整数で書きます: ${shown(raw)}")
    }

    /** 数で書く制約（min・max）の値。書いていない（値が null も）なら null。数でない値は、定義のエラーにする（[intOf] と同じ）。 */
    fun numberOf(m: Map<*, *>, key: String, where: String = key): Double? = when (val raw = m[key]) {
        null -> null
        is Number -> raw.toDouble()
        else -> error("$where は数で書きます: ${shown(raw)}")
    }

    /** 文面に出す値。数として読める文字（引用符を付けた数など）は、数に見えて分かりにくいので、理由を添える。 */
    private fun shown(raw: Any?): String =
        if (raw is String && raw.trim().toDoubleOrNull() != null) "$raw（数ではなく、文字として読まれています）" else raw.toString()

    /**
     * 配列の重ならない決まり: `true`（スカラーの要素の値）・キーの一覧（object の要素の、その項目の組）・
     * 一覧の一覧（決まりを複数。型と使う側の両方に書いたときの導出の出力）。`false` と未指定は決まり無し。
     */
    fun parseUnique(raw: Any?, where: String): List<List<String>> = when (raw) {
        null, false -> emptyList()
        true -> listOf(emptyList())
        is List<*> -> if (raw.isNotEmpty() && raw.all { it is List<*> }) raw.map { keys(it as List<*>, where) }
            else listOf(keys(raw, where))
        else -> error("$where は true か、比べる項目のキーの一覧で書きます: $raw")
    }

    private fun keys(raw: List<*>, where: String): List<String> {
        require(raw.isNotEmpty()) { "$where: 比べる項目のキーを 1 つ以上書きます（スカラーの要素なら true）" }
        return raw.map { k -> k?.toString()?.takeIf { it.isNotBlank() } ?: error("$where: キーは空にできません") }
    }
}
