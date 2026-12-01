package dev.toros.yde.app.tools

import dev.toros.yde.app.schema.SchemaDef
import dev.toros.yde.semantic.schema.DefinitionKey
import dev.toros.yde.semantic.schema.FieldDef
import dev.toros.yde.semantic.schema.FieldType
import dev.toros.yde.semantic.schema.RefTarget
import kotlinx.serialization.json.*

/*
 * スキーマ（FieldDef）から JSON Schema へ。ツールの引数の形（操作の受け取る値）と、LLM の構造化出力（agent.llm）が同じ変換を使う。
 * 参照の項目には候補の ID を enum 制約として埋め込める（REF_ENUM_LIMIT 件まで）。
 */

/** 参照候補1件。ID索引の1出現に対応し、REFフィールドのスコープ絞り込みに使う。 */
data class RefCandidate(
    val id: String,
    val schemaId: String?,
    val documentId: String?,
    /** 参照候補の名前空間（R21-03）: エンティティ（既定）／文書ノード（documentId）。 */
    val kind: RefTarget = RefTarget.ENTITY,
)

/** REFフィールドの idPatterns / scope 条件を満たす候補IDを返す（文書参照は文書候補の名前空間から。R21-03）。 */
fun refCandidateIds(field: FieldDef, candidates: List<RefCandidate>): List<String> =
    candidates.asSequence()
        .filter { it.kind == field.refTarget }
        .filter { c ->
            field.refTarget == RefTarget.DOCUMENT ||
                (dev.toros.yde.semantic.idMatchesLayers(c.id, field.idPatternLayers) &&
                    (field.scope.schemaIds.isEmpty() || c.schemaId in field.scope.schemaIds) &&
                    (field.scope.documentIds.isEmpty() || c.documentId in field.scope.documentIds))
        }
        .map { it.id }
        .distinct()
        .sorted()
        .toList()

/** REF候補がこの件数以下のときだけ enum 制約として埋め込む（超える場合はプロンプト内の一覧に任せる）。 */
const val REF_ENUM_LIMIT = 200

/**
 * 再帰する型（定義の中身から、自分に戻れる型。相互に再帰する型は、その組をまとめて）への再入を、1 つの展開の経路で許す回数。
 * 再入は、再帰する型の中から、同じ組の型にもう一度入ること。1 つの型の自己再帰なら、自分の中に、この段数まで展開する。
 * この回数を超える再入の箇所は、展開しない（その項目を、親の properties と required から外す）。
 * 展開の大きさは「組の型を使う項目の数」のこの回数乗の程度で決まる（全体の深さだけで打ち切ると、16 乗になり、項目が 3 つで終わらない）。
 */
const val JSON_SCHEMA_RECURSION_LIMIT = 2

/** 打ち切りの形（項目を持たない object）。ルートそのものを展開できないときだけ使う（通常は、打ち切る項目を親から外す）。 */
private fun cutOff(): JsonObject =
    buildJsonObject { put("type", "object"); putJsonObject("properties") {}; putJsonArray("required") {}; put("additionalProperties", false) }

/**
 * 再帰する定義の判定（1 回の変換の中で使い回す）。定義の中身に書かれた参照（型の連鎖・fields / item / value / cases の中の、名前付きの型）だけを
 * 辺にしたグラフで、自分に戻れる定義が「再帰する定義」。互いにたどり着ける定義は、同じ組（閉路の組）になる。
 * 利用箇所で追加した項目の中で同じ型を使うだけの形（定義の中身は自分を使わない）は、再帰ではない。
 */
private class RecursiveDefinitions(private val schema: SchemaDef) {
    private val edges = HashMap<DefinitionKey, Set<DefinitionKey>>()
    private val reach = HashMap<DefinitionKey, Set<DefinitionKey>>()
    private val groups = HashMap<DefinitionKey, Set<DefinitionKey>>()
    private val targets = HashMap<DefinitionKey, FieldDef>()

    /** field が使う定義の連鎖（field の型 → その定義の型 → …）。名前付きの型を使わなければ空。 */
    fun chainOf(field: FieldDef): List<DefinitionKey> {
        val keys = mutableListOf<DefinitionKey>()
        var current = field
        while (true) {
            val (key, target) = schema.definitionTarget(current) ?: break
            if (key in keys) break
            keys += key
            targets[key] = target
            current = target
        }
        return keys
    }

    /** 定義の中身に書かれた参照。 */
    private fun edgesOf(key: DefinitionKey): Set<DefinitionKey> = edges.getOrPut(key) {
        val out = LinkedHashSet<DefinitionKey>()
        fun walk(f: FieldDef) {
            schema.definitionTarget(f)?.let { (k, t) -> out += k; targets[k] = t }
            f.fields.forEach(::walk)
            f.item?.let(::walk)
            f.value?.let(::walk)
            f.cases.values.forEach { it.forEach(::walk) }
        }
        targets[key]?.let(::walk)
        out
    }

    /** key から、辺を 1 つ以上たどって着ける定義。 */
    private fun reachOf(key: DefinitionKey): Set<DefinitionKey> = reach.getOrPut(key) {
        val out = LinkedHashSet<DefinitionKey>()
        val queue = ArrayDeque(edgesOf(key))
        while (queue.isNotEmpty()) {
            val next = queue.removeFirst()
            if (out.add(next)) queue += edgesOf(next)
        }
        out
    }

    /** key と同じ閉路の組（key を含む）。再帰しない定義なら空。 */
    fun groupOf(key: DefinitionKey): Set<DefinitionKey> = groups.getOrPut(key) {
        val reached = reachOf(key)
        if (key !in reached) emptySet() else reached.filterTo(LinkedHashSet()) { key in reachOf(it) }
    }
}

/**
 * いまの展開の経路: 経路の上にある再帰する定義と、再入の回数。再帰しない定義は数えない
 * （同じ型を兄弟の項目で並べて使っても、利用箇所で追加した項目の中で同じ型を何段使っても、出力は変わらない）。
 */
private class ExpansionPath(
    private val recursion: RecursiveDefinitions,
    private val onPath: Set<DefinitionKey> = emptySet(),
    private val reentries: Int = 0,
) {
    /**
     * original（名前付きの型を使う箇所なら、その型）へ入った経路。再入の回数が上限を超えるなら null（展開しない）。
     * 再入の回数は、定義ごとではなく、経路の全体で数える（定義ごとに数えると、相互に再帰する型の数だけ経路が伸び、大きさが抑えられない）。
     */
    fun entering(original: FieldDef): ExpansionPath? {
        val recursive = recursion.chainOf(original).filter { recursion.groupOf(it).isNotEmpty() }
        if (recursive.isEmpty()) return this
        val reentry = recursive.any { key -> recursion.groupOf(key).any { it in onPath } }
        if (reentry && reentries >= JSON_SCHEMA_RECURSION_LIMIT) return null
        return ExpansionPath(recursion, onPath + recursive, if (reentry) reentries + 1 else reentries)
    }
}

/** 子を展開する種類か（object・配列・マップ・属性付き参照）。それ以外は、再帰の経路に数えない（展開が続かないので、打ち切らない）。 */
private fun expands(field: FieldDef): Boolean =
    field.type == FieldType.OBJECT || field.type == FieldType.ARRAY || field.type == FieldType.MAP ||
        (field.type == FieldType.REF && field.fields.isNotEmpty())

/**
 * 項目の定義から JSON Schema を作る。`$ref` は解決し、制約語彙（長さ・パターン・選択肢・必須）を伝える。
 * 結果は 1 つのオブジェクトに展開する（呼び出し側が、ツールの引数や構造化出力のスキーマの中に埋め込むので、定義と参照には分けない）。
 * 再帰する型は、1 つの経路で [JSON_SCHEMA_RECURSION_LIMIT] 回の再入まで展開し（1 つの型の自己再帰なら、自分の中に 2 段）、その先の項目は出さない
 * （親の properties と required から外す。配列の要素・マップの値を展開できないときは、その配列・マップの項目ごと外す）。
 * 空の object を置くと、モデルはその場所に `{}` を出すしかなく、必須の項目を持つ型では検証に通らない。全体の深さも 16 で打ち切る（同じく外す）。
 */
fun fieldToJsonSchema(original: FieldDef, schema: SchemaDef, depth: Int = 0, candidates: List<RefCandidate> = emptyList()): JsonObject =
    fieldToJsonSchema(original, schema, depth, candidates, ExpansionPath(RecursiveDefinitions(schema))) ?: cutOff()

/** 展開しない項目（再入の上限・深さの上限を超える）は null。 */
private fun fieldToJsonSchema(original: FieldDef, schema: SchemaDef, depth: Int, candidates: List<RefCandidate>, outer: ExpansionPath): JsonObject? {
    if (depth > 16) return null
    val field = schema.resolve(original) ?: original
    val path = if (expands(field)) outer.entering(original) ?: return null else outer
    fun child(c: FieldDef): JsonObject? = fieldToJsonSchema(c, schema, depth + 1, candidates, path)
    // 配列の要素・マップの値を展開できないなら、この項目ごと出さない
    val items = if (field.type == FieldType.ARRAY) field.item?.let { child(it) ?: return null } else null
    val mapValue = if (field.type == FieldType.MAP) field.value?.let { child(it) ?: return null } else null
    return buildJsonObject {
        // 配列の要素が重ならない決まり（unique。UX-316）は説明の文で伝える（uniqueItems はモデルの構造化出力で使えない場合がある）
        val uniqueNote = field.unique.takeIf { field.type == FieldType.ARRAY }?.joinToString(" ") { keys ->
            if (keys.isEmpty()) "要素の値は重ならないこと（同じ値を 2 回書かない）。" else "要素の「${keys.joinToString("・")}」は重ならないこと。"
        }?.takeIf { it.isNotEmpty() }
        listOfNotNull(field.description?.takeIf { it.isNotBlank() }, uniqueNote).joinToString(" ").takeIf { it.isNotEmpty() }
            ?.let { put("description", it) }
        when (field.type) {
            FieldType.STRING -> {
                put("type", "string")
                // 制約語彙（R16-01）を Structured Outputs へ伝搬する（生成値が検証を通りやすくなる）
                field.minLength?.let { put("minLength", it) }
                field.maxLength?.let { put("maxLength", it) }
                field.pattern?.let { put("pattern", it) }
            }
            // 意味の基底型（日付・時刻・日時）は文字列＋ JSON Schema の format（date / time / date-time）
            FieldType.DATE, FieldType.TIME, FieldType.DATETIME -> {
                put("type", "string")
                field.type.value?.let { put("format", it.jsonFormat) }
                field.pattern?.let { put("pattern", it) }
            }
            FieldType.ID -> put("type", "string")
            // ファイルの場所: 文字列。拡張子の制限があれば形式として伝える（書き方の案内は項目の説明が担う）
            FieldType.FILE -> {
                put("type", "string")
                if (field.extensions.isNotEmpty()) put("pattern", "\\.(" + field.extensions.joinToString("|") + ")$")
                else field.pattern?.let { put("pattern", it) }
            }
            FieldType.REF -> {
                if (field.fields.isNotEmpty()) {
                    // 属性付き参照（R20-03。architecture/graph-query.md「エンティティ型と関係レジストリ」）: {to: enum制約, 属性...} の object へ変換する
                    put("type", "object")
                    val properties = LinkedHashMap<String, JsonObject>()
                    properties["to"] = buildJsonObject {
                        put("type", "string")
                        val ids = refCandidateIds(field, candidates)
                        if (ids.isNotEmpty() && ids.size <= REF_ENUM_LIMIT) {
                            putJsonArray("enum") { ids.forEach(::add) }
                        }
                    }
                    field.fields.forEach { c -> c.key?.let { key -> child(c)?.let { properties[key] = it } } }
                    putProperties(properties)
                } else {
                    put("type", "string")
                    val ids = refCandidateIds(field, candidates)
                    if (ids.isNotEmpty() && ids.size <= REF_ENUM_LIMIT) {
                        putJsonArray("enum") { ids.forEach(::add) }
                    }
                }
            }
            FieldType.INT -> {
                put("type", "integer")
                field.min?.let { put("minimum", it.toLong()) }
                field.max?.let { put("maximum", it.toLong()) }
            }
            FieldType.NUMBER -> {
                put("type", "number")
                field.min?.let { put("minimum", it) }
                field.max?.let { put("maximum", it) }
            }
            FieldType.BOOLEAN -> put("type", "boolean")
            FieldType.ENUM -> {
                put("type", "string")
                putJsonArray("enum") { field.values.forEach(::add) }
            }
            FieldType.ARRAY -> {
                put("type", "array")
                put("items", items ?: buildJsonObject { put("type", "string") })
            }
            FieldType.OBJECT -> {
                val discriminators = field.fields.mapNotNull { c ->
                    val eff = schema.resolve(c) ?: c
                    if (c.key != null && eff.type == FieldType.ENUM && eff.cases.isNotEmpty()) c.key to eff else null
                }
                val single = discriminators.singleOrNull()?.takeIf { it.second.values.isNotEmpty() }
                if (single != null) {
                    // 判別 enum が1つの object は、値ごとの分岐（判別子を固定し case フィールドを加えた object）の anyOf にする
                    val (discKey, disc) = single
                    putJsonArray("anyOf") {
                        disc.values.forEach { discValue ->
                            add(buildJsonObject {
                                put("type", "object")
                                val properties = LinkedHashMap<String, JsonObject>()
                                field.fields.forEach { c ->
                                    c.key?.let { key ->
                                        if (key == discKey) properties[key] = buildJsonObject {
                                            put("type", "string")
                                            putJsonArray("enum") { add(discValue) }
                                        }
                                        else child(c)?.let { properties[key] = it }
                                    }
                                }
                                disc.cases[discValue].orEmpty().forEach { caseField ->
                                    caseField.key?.let { key -> child(caseField)?.let { properties[key] = it } }
                                }
                                putProperties(properties)
                            })
                        }
                    }
                } else {
                    // 判別 enum が複数の object は厳密な分岐を諦め、全 case フィールドの和集合で受ける
                    put("type", "object")
                    val union = LinkedHashMap<String, FieldDef>()
                    field.fields.forEach { c -> c.key?.let { union[it] = c } }
                    discriminators.forEach { (_, disc) ->
                        disc.cases.values.flatten().forEach { caseField -> caseField.key?.let { union.putIfAbsent(it, caseField) } }
                    }
                    val properties = LinkedHashMap<String, JsonObject>()
                    union.forEach { (key, c) -> child(c)?.let { properties[key] = it } }
                    putProperties(properties)
                }
            }
            FieldType.MAP -> {
                put("type", "object")
                put("additionalProperties", mapValue ?: buildJsonObject { put("type", "string") })
            }
            // any を含むスキーマは containsMap で構造化出力が無効化されるため、ここは保険の文字列扱い
            FieldType.ANY -> put("type", "string")
        }
    }
}

/** object の properties・required（出した項目のすべて）・additionalProperties: false を書く。展開しなかった項目は properties に無いので、required にも入らない。 */
private fun JsonObjectBuilder.putProperties(properties: Map<String, JsonObject>) {
    putJsonObject("properties") { properties.forEach { (key, value) -> put(key, value) } }
    putJsonArray("required") { properties.keys.forEach(::add) }
    put("additionalProperties", false)
}

/**
 * 構造化出力（Structured Outputs）で表現できない型（map / any）を含むか。含む場合はプロンプト指示へフォールバックする。
 * 見る範囲は [fieldToJsonSchema] が出す範囲と同じ（再帰する型の再入の上限と、全体の深さ 16 を超える項目は、出さないので見ない。
 * 要素・値を展開できずに項目ごと外れる配列・マップも見ない）。
 */
fun containsMap(original: FieldDef, schema: SchemaDef, depth: Int = 0): Boolean =
    containsMap(original, schema, depth, ExpansionPath(RecursiveDefinitions(schema))) == true

/** 出さない項目（[fieldToJsonSchema] が null にする項目）は null。 */
private fun containsMap(original: FieldDef, schema: SchemaDef, depth: Int, outer: ExpansionPath): Boolean? {
    if (depth > 16) return null
    val field = schema.resolve(original) ?: original
    val path = if (expands(field)) outer.entering(original) ?: return null else outer
    fun child(c: FieldDef): Boolean? = containsMap(c, schema, depth + 1, path)
    return when (field.type) {
        FieldType.ANY -> true
        // 値を展開できないマップは、項目ごと外れる
        FieldType.MAP -> { field.value?.let { child(it) ?: return null }; true }
        FieldType.ARRAY -> field.item?.let { child(it) ?: return null } ?: false
        // 判別の enum の cases の項目は、親の object の項目として出る（enum の項目の分岐で見る）
        FieldType.OBJECT -> field.fields.any { child(it) == true }
        FieldType.ENUM -> field.cases.values.flatten().any { child(it) == true }
        // 属性付き参照（R20-03）: 属性に map / any を含む場合も構造化出力を無効化する
        FieldType.REF -> field.fields.any { child(it) == true }
        else -> false
    }
}
