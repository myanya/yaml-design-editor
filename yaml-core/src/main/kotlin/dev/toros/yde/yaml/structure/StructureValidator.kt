package dev.toros.yde.yaml.structure

import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.scalarText
import dev.toros.yde.yaml.structure.UnknownFieldsPolicy
import dev.toros.yde.yaml.validate.Severity
import dev.toros.yde.yaml.validate.StructuralIssue
import dev.toros.yde.yaml.validate.StructuralIssueKind

/**
 * 文書1つを、最小の構造のスキーマで検証する（P27 段C の C-1）。
 * 見るのは、値の形・必須・値の形式的なチェック・選択肢の値ごとの項目・未定義の項目だけ——その値1つと、その項目の決まりだけを見て決まるもの。
 * ID・参照・フェーズを知らない（フェーズに達したら必須は、導出のときに素の必須へ畳まれている）。
 * 指摘の文面・種類・重大度は、以前の検証（利用者が書いたスキーマの木をそのまま読む StructuralValidator）と同じ（違いは意図的差分 D-30）。
 */
object StructureValidator {

    private val DATE_RE = Regex("""\d{4}-\d{2}-\d{2}""")

    /**
     * 日付として読める書き方か（YYYY-MM-DD）。組込みの型 date の形式（semantic-core の定義体）と、値の式の日付の順序（semantic-core）が
     * 同じ規則を使う（1 つの意味には 1 つの判定）。この形の文字列は、文字の順がそのまま日付の順になる。
     */
    fun isDateText(text: String): Boolean = DATE_RE.matches(text)

    fun validate(root: YNode, schema: StructureSchema): List<StructuralIssue> {
        val issues = mutableListOf<StructuralIssue>()
        checkField(schema.root, root, emptyList(), issues, schema)
        return issues
    }

    private fun numText(d: Double): String =
        if (d == Math.floor(d) && !d.isInfinite()) d.toLong().toString() else d.toString()

    /** 数値の範囲。値が数値として読めるときだけ検査する。 */
    private fun checkRange(f: StructureField, label: String, v: Any?, path: YPath, issues: MutableList<StructuralIssue>) {
        if (f.min == null && f.max == null) return
        val n = (v as? Number)?.toDouble() ?: (v as? String)?.toDoubleOrNull() ?: return
        f.min?.let { limit ->
            if (n < limit) issues += StructuralIssue(Severity.ERROR, "「$label」は ${numText(limit)} 以上で入力してください（現在値: $v）", path, StructuralIssueKind.RANGE)
        }
        f.max?.let { limit ->
            if (n > limit) issues += StructuralIssue(Severity.ERROR, "「$label」は ${numText(limit)} 以下で入力してください（現在値: $v）", path, StructuralIssueKind.RANGE)
        }
    }

    /**
     * 配列の要素が重ならないこと（unique）。keys が空ならスカラーの要素の値、そうでなければ object の要素のその項目の組を比べる。
     * 指摘は後から出た要素（重なった方）に付ける。値が無い要素（スカラーでない・項目が書かれていない）は比べない（SQL の NULL と同じ）。
     * 数（int / number）は数として比べ（1 と 1.0 は同じ）、ほかは書いた値で比べる（日付は正準の形に決まっている）。
     */
    private fun checkUnique(
        keys: List<String>, label: String, item: StructureField, node: YNode.Seq, path: YPath,
        issues: MutableList<StructuralIssue>, schema: StructureSchema,
    ) {
        fun canonical(text: String, type: ValueType): String =
            if (type == ValueType.INT || type == ValueType.NUMBER) text.toBigDecimalOrNull()?.stripTrailingZeros()?.toPlainString() ?: text
            else text
        val keyFields = keys.map { k -> item.fields.firstOrNull { it.key == k }?.let { schema.resolve(it) ?: it } }
        val first = HashMap<List<String>, Int>()
        node.items.forEachIndexed { i, child ->
            val values: List<String> = if (keys.isEmpty()) {
                val text = (child as? YNode.Scalar)?.let { scalarText(it) } ?: return@forEachIndexed
                listOf(canonical(text, item.type))
            } else {
                val map = child as? YNode.Map ?: return@forEachIndexed
                keys.mapIndexed { j, k ->
                    val text = scalarText(map.entries[k] ?: return@forEachIndexed) ?: return@forEachIndexed
                    canonical(text, keyFields[j]?.type ?: ValueType.STRING)
                }
            }
            val earlier = first.putIfAbsent(values, i) ?: return@forEachIndexed
            val shown = values.joinToString("・")
            val message = if (keys.isEmpty()) "「$label」に同じ値「$shown」があります（${earlier + 1} 件目と同じ）"
            else "「$label」の「${keys.mapIndexed { j, k -> keyFields[j]?.displayLabel ?: k }.joinToString("・")}」が「$shown」の要素が重なっています（${earlier + 1} 件目と同じ）"
            issues += StructuralIssue(Severity.ERROR, message, path + i, StructuralIssueKind.UNIQUE)
        }
    }

    /**
     * スカラーでない値の種類の名前（スカラーなら null）。値を 1 つ書く型（int・number・boolean・enum）の項目に配列やマップが書かれたときの
     * 文面に使う（中身は文面に出さない）。スカラーでない値を「値が無い」と同じに扱わない——型に合わないスカラーと同じ重さのエラーにする。
     */
    private fun nonScalarName(node: YNode): String? = when (node) {
        is YNode.Scalar -> null
        is YNode.Seq -> "配列"
        is YNode.Map -> "マップ"
    }

    private fun unknownSeverity(f: StructureField): Severity? = when (f.unknownFields ?: UnknownFieldsPolicy.WARNING) {
        UnknownFieldsPolicy.ALLOW -> null
        UnknownFieldsPolicy.WARNING -> Severity.WARNING
        UnknownFieldsPolicy.ERROR -> Severity.ERROR
    }

    private fun checkField(field: StructureField, node: YNode?, path: YPath, issues: MutableList<StructuralIssue>, schema: StructureSchema) {
        val f = schema.resolve(field) ?: field
        val label = f.displayLabel
        if (node == null) {
            if (f.required) issues += StructuralIssue(Severity.ERROR, "必須項目「$label」が未設定です", path, StructuralIssueKind.REQUIRED)
            return
        }
        // 値の形ごとの決まり: 値の形（スカラー・オブジェクト・配列）を見て、決まりを1つ選ぶ
        f.shapes?.let { shapes ->
            val chosen = when (node) {
                is YNode.Scalar -> shapes.scalar
                is YNode.Map -> shapes.obj
                is YNode.Seq -> shapes.array
            }
            if (chosen == null) {
                val forms = listOfNotNull(
                    "スカラー".takeIf { shapes.scalar != null }, "オブジェクト".takeIf { shapes.obj != null }, "配列".takeIf { shapes.array != null },
                )
                val text = if (forms.size == 2) "${forms[0]}か${forms[1]}のどちらかで書きます" else "${forms.joinToString("・")}で書きます"
                issues += StructuralIssue(Severity.WARNING, "「$label」は、$text", path, StructuralIssueKind.TYPE)
            } else {
                // 必須と表示名は、外側の項目のものを引き継ぐ
                checkField(chosen.copy(key = f.key, label = f.label ?: chosen.label, required = f.required), node, path, issues, schema)
            }
            return
        }
        when (f.type) {
            ValueType.OBJECT -> {
                if (node !is YNode.Map) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」はオブジェクトである必要があります", path, StructuralIssueKind.TYPE)
                } else {
                    val effective = schema.effectiveFields(f.fields, node)
                    for (ch in effective.fields) {
                        val key = ch.key ?: continue
                        checkField(ch, node.entries[key], path + key, issues, schema)
                    }
                    val definedKeys = effective.fields.mapNotNull { it.key }.toSet()
                    val unknownKeys = node.entries.keys.filter { it !in definedKeys && !(path.isEmpty() && it == "_document") }
                    val severity = unknownSeverity(f)
                    if (severity != null) {
                        unknownKeys.forEach { key ->
                            val inactive = effective.inactive[key]
                            issues += if (inactive != null) {
                                StructuralIssue(
                                    severity,
                                    "「$key」は「${inactive.discriminator.displayLabel}」が ${inactive.values.joinToString(" / ")} のときのみ使用できます",
                                    path + key,
                                    StructuralIssueKind.INACTIVE_KEY,
                                )
                            } else {
                                StructuralIssue(severity, "スキーマに定義されていない項目です: $key", path + key, StructuralIssueKind.UNKNOWN_KEY)
                            }
                        }
                    }
                }
            }
            ValueType.ARRAY -> {
                if (node !is YNode.Seq) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」は配列である必要があります", path, StructuralIssueKind.TYPE)
                } else {
                    val itemDef = f.item ?: return
                    node.items.forEachIndexed { i, child ->
                        checkField(itemDef.copy(label = "$label[$i]"), child, path + i, issues, schema)
                    }
                    f.unique.forEach { keys -> checkUnique(keys, label, schema.resolve(itemDef) ?: itemDef, node, path, issues, schema) }
                }
            }
            ValueType.MAP -> {
                if (node !is YNode.Map) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」はMapである必要があります", path, StructuralIssueKind.TYPE)
                } else {
                    val valueDef = f.value ?: return
                    node.entries.forEach { (key, value) ->
                        checkField(valueDef.copy(label = "$label.$key"), value, path + key, issues, schema)
                    }
                }
            }
            ValueType.ENUM -> {
                val v = scalarText(node)
                val written = nonScalarName(node)
                if (written != null) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」は選択肢から 1 つを書きます（${written}が書かれています）", path, StructuralIssueKind.TYPE)
                } else if (v == null) {
                    if (f.required) issues += StructuralIssue(Severity.ERROR, "必須項目「$label」が未設定です", path, StructuralIssueKind.REQUIRED)
                } else if (v !in f.values) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」の値「$v」は選択肢 ${f.values} に含まれていません", path, StructuralIssueKind.ENUM)
                }
            }
            ValueType.INT -> {
                val v = (node as? YNode.Scalar)?.value
                val written = nonScalarName(node)
                val ok = v == null || v is Int || v is Long || (v is String && v.toLongOrNull() != null)
                if (written != null) issues += StructuralIssue(Severity.ERROR, "「$label」は整数である必要があります（${written}が書かれています）", path, StructuralIssueKind.TYPE)
                else if (!ok) issues += StructuralIssue(Severity.ERROR, "「$label」は整数である必要があります（現在値: $v）", path, StructuralIssueKind.TYPE)
                else checkRange(f, label, v, path, issues)
            }
            ValueType.NUMBER -> {
                val v = (node as? YNode.Scalar)?.value
                val written = nonScalarName(node)
                val ok = v == null || v is Number || (v is String && v.toDoubleOrNull() != null)
                if (written != null) issues += StructuralIssue(Severity.ERROR, "「$label」は数値である必要があります（${written}が書かれています）", path, StructuralIssueKind.TYPE)
                else if (!ok) issues += StructuralIssue(Severity.ERROR, "「$label」は数値である必要があります（現在値: $v）", path, StructuralIssueKind.TYPE)
                else checkRange(f, label, v, path, issues)
            }
            ValueType.BOOLEAN -> {
                val v = (node as? YNode.Scalar)?.value
                val written = nonScalarName(node)
                if (written != null) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」は真偽値である必要があります（${written}が書かれています）", path, StructuralIssueKind.TYPE)
                } else if (v != null && v !is Boolean) {
                    issues += StructuralIssue(Severity.ERROR, "「$label」は真偽値である必要があります（現在値: $v）", path, StructuralIssueKind.TYPE)
                }
            }
            ValueType.STRING -> {
                if (node !is YNode.Scalar) {
                    issues += StructuralIssue(Severity.WARNING, "「$label」はスカラー値を想定しています", path, StructuralIssueKind.TYPE)
                } else if (f.required && scalarText(node) == null) {
                    issues += StructuralIssue(Severity.ERROR, "必須項目「$label」が未設定です", path, StructuralIssueKind.REQUIRED)
                } else {
                    // 文字数・正規表現（値が入っているときだけ検査する）
                    val text = scalarText(node)
                    if (text != null) {
                        f.minLength?.let { limit ->
                            if (text.length < limit) {
                                issues += StructuralIssue(Severity.ERROR, "「$label」は $limit 文字以上で入力してください（現在 ${text.length} 文字）", path, StructuralIssueKind.LENGTH)
                            }
                        }
                        f.maxLength?.let { limit ->
                            if (text.length > limit) {
                                issues += StructuralIssue(Severity.ERROR, "「$label」は $limit 文字以内で入力してください（現在 ${text.length} 文字）", path, StructuralIssueKind.LENGTH)
                            }
                        }
                        // 形式は一覧のすべてに一致すること（型の連鎖で重ねた形式）
                        f.patterns.forEach { p ->
                            // 正規表現として読めない形式は、スキーマの定義の検証が指摘するため、ここでは黙って飛ばす
                            runCatching { Regex(p) }.getOrNull()?.let { re ->
                                if (!re.matches(text)) {
                                    issues += StructuralIssue(Severity.ERROR, "「$label」は形式（$p）に一致していません（現在値: $text）", path, StructuralIssueKind.FORMAT)
                                }
                            }
                        }
                    }
                }
            }
            // any は「検証しない」の明示。必須（書かれていない）だけが手前で効く
            ValueType.ANY -> Unit
        }
    }
}
