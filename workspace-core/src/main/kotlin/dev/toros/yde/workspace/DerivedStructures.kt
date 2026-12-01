package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.semantic.schema.BuiltinTypes
import dev.toros.yde.semantic.schema.FieldDef
import dev.toros.yde.semantic.schema.FieldType
import dev.toros.yde.semantic.schema.FieldYaml
import dev.toros.yde.semantic.schema.SchemaTree
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.semantic.SemanticTransform
import dev.toros.yde.yaml.structure.StructureField
import dev.toros.yde.yaml.structure.StructureParser
import dev.toros.yde.yaml.structure.StructureSchema
import dev.toros.yde.yaml.structure.StructureValidator
import dev.toros.yde.yaml.validate.Severity
import dev.toros.yde.yaml.validate.StructuralIssue
import dev.toros.yde.yaml.validate.StructuralIssueKind
import dev.toros.yde.yaml.YamlIO
import java.util.concurrent.ConcurrentHashMap

/** 組込みの変換定義（同梱の YAML。資源 builtin-transforms）。 */
object BuiltinTransforms {
    /** 資源の原文。 */
    fun text(name: String): String =
        requireNotNull(BuiltinTransforms::class.java.getResourceAsStream("/builtin-transforms/$name.yaml")) {
            "組込みの変換定義が見つかりません: $name"
        }.bufferedReader(Charsets.UTF_8).use { it.readText() }

    fun parse(name: String): TransformDef = TransformDef.parse(YamlIO.parseToRaw(text(name)), "builtin-transforms/$name")

    /** 構造のスキーマの導出（意味のスキーマ → 最小の構造のスキーマ）。 */
    val structuralSchema: TransformDef by lazy { parse("structural-schema") }
}

/**
 * 利用者が書いたスキーマ1件から導出した、最小の構造のスキーマ（P27 段C の C-1。architecture/schema.md「構造スキーマの導出」・意図的差分 D-30）。
 * 構造の検証の入口——アプリ（root の Validator）とカーネル（WorkspaceReader・セッション）が、同じここを通る。
 * - 導出は、組込みの変換定義（builtin-transforms/structural-schema.yaml）を SemanticTransform で実行する。入力は、スキーマの項目の木を
 *   利用者が書く形の YAML へ書き出したもの（FieldYaml）——ファイルのスキーマも、派生スキーマも、語彙のキーを足したメタスキーマも同じ経路
 * - フェーズに達したら必須（requiredFrom）は、ここで文書のフェーズを読み、到達したフェーズの一覧を変換へ渡して、素の必須へ畳む。
 *   導出した構造のスキーマは、文書のフェーズごとに1つ（覚えておく）。yaml-core はフェーズを知らない
 * - 他のモジュールの定義（`モジュール#名前`）も、同じ変換で導出してつなぐ
 * - 定義されていないフェーズの申告の警告は、フェーズの解釈なので、ここ（意味の側）が出す
 */
class DerivedStructures(private val schema: SchemaTree) {

    /** フェーズの順位（フェーズの宣言が無ければ -1）→ 導出した構造のスキーマ。 */
    private val byPhase = ConcurrentHashMap<Int, StructureSchema>()

    /** この文書を検証するための、構造のスキーマ（文書の現在のフェーズに応じたもの）。 */
    fun at(root: YNode?): StructureSchema {
        val phaseIndex = schema.currentPhaseIndex(root) ?: -1
        return byPhase.computeIfAbsent(phaseIndex) { derive(it) }
    }

    /** 構造の検証: 定義されていないフェーズの申告の警告と、導出した構造のスキーマによる検証。 */
    fun validate(root: YNode): List<StructuralIssue> {
        val issues = mutableListOf<StructuralIssue>()
        schema.phases?.let { phases ->
            val declared = schema.currentPhaseValue(root)
            if (declared != null && declared !in phases.order) {
                issues += StructuralIssue(
                    Severity.WARNING,
                    "フェーズ「$declared」は phases（${phases.order.joinToString(" → ")}）に定義されていません（先頭フェーズとして扱います）",
                    listOf(phases.key),
                    StructuralIssueKind.PHASE,
                )
            }
        }
        issues += StructureValidator.validate(root, at(root))
        return issues
    }

    private fun derive(phaseIndex: Int): StructureSchema {
        val reached = if (phaseIndex < 0) emptyList() else schema.phases?.order.orEmpty().take(phaseIndex + 1)
        val own = transform(schema.id, schema.root, schema.definitions, reached)
        val parsed = StructureParser.parse(own, schema.id)
        // 他のモジュールの定義も、同じ変換で導出してつなぐ（必須の畳み込みは、検証する文書のフェーズで行う）
        val catalog = LinkedHashMap<String, Map<String, StructureField>>()
        catalog[schema.id] = parsed.definitions
        for ((moduleId, definitions) in schema.definitionCatalog.modules()) {
            if (moduleId == schema.id || definitions.isEmpty()) continue
            val raw = transform(moduleId, null, definitions, reached) as? Map<*, *>
            catalog[moduleId] = StructureParser.parseDefinitions(raw?.get("definitions"), moduleId)
        }
        return parsed.copy(catalog = catalog)
    }

    private fun transform(id: String, root: FieldDef?, definitions: Map<String, FieldDef>, reached: List<String>): Any? {
        // 型の連鎖（P33）は導出の前に解決して、解決した中身に置き換える。構造のスキーマは型の名前を知らない
        val inliner = Inliner(id, definitions.keys)
        val inlinedRoot = root?.let(inliner::inline)
        val inlinedDefinitions = definitions.mapValues { (_, d) -> inliner.inline(d) }
        val term = FieldYaml.schemaTerm(id, inlinedRoot, inlinedDefinitions + inliner.closed)
        val result = SemanticTransform.run(BuiltinTransforms.structuralSchema, term, params = mapOf("reachedPhases" to reached))
        return result.term?.let { YamlIO.toAny(it) }
    }

    /**
     * スカラーの型の連鎖（`type: 名前` や、スカラーの定義への `$ref`）を解決し、基底の種類と合成した制約（狭めた形式の一覧など）を
     * 項目に展開する（P33）。定義への参照のまま残すのは、コンテナ（object / array / map）の定義だけ（再帰のため。中身は定義の側で導出する）。
     * コンテナの型を使う箇所が項目を追加・上書きしていれば、合成した中身を展開する。その展開の中に同じ利用箇所がもう一度現れる
     * （再帰する型が、自分を使う箇所で項目を追加している）ときは、展開した中身を定義として追加し、その定義への参照で再帰を閉じる。
     * モジュール 1 つの導出ごとに 1 つ作る（追加する定義 closed は、そのモジュールの定義と一緒に書き出す）。
     */
    private inner class Inliner(private val moduleId: String, definitionNames: Set<String>) {
        /** 展開している途中の、項目を追加した利用箇所（外側から順）。 */
        private val expanding = ArrayList<FieldDef>()

        /** 自分の展開の中にもう一度現れた利用箇所 → 再帰を閉じる定義の名前。同じ利用箇所かは内容で比べる（解決のたびに新しいインスタンスになるため）。 */
        private val closedNames = HashMap<FieldDef, String>()
        private val takenNames = definitionNames.toMutableSet()

        /** 再帰を閉じるために追加する定義（名前 → 利用箇所を展開した中身）。名前は `型の名前~番号` で、利用者の定義と重ならないものにする。 */
        val closed = LinkedHashMap<String, FieldDef>()

        fun inline(field: FieldDef): FieldDef {
            var extended: FieldDef? = null
            val resolvedOrSelf = if (field.ref != null) {
                val resolved = schema.resolve(field) ?: field
                when {
                    !resolved.type.isContainer -> resolved.copy(ref = null, typeName = null, lineage = emptyList())
                    // コンテナの型を使う箇所が項目を追加・上書きしたとき（オブジェクト型。P33 第三弾）は、合成した中身を展開する
                    field.fields.isNotEmpty() || field.item != null || field.value != null -> {
                        // 展開の途中の利用箇所がもう一度現れたら、展開せずに、外側の展開の結果を定義にして、その定義への参照にする。
                        // 定義にした利用箇所は、その後も参照にする（自分を使う箇所が複数ある型で、同じ展開を組合せの数だけ繰り返さない）
                        if (field in closedNames || field in expanding) {
                            return FieldDef(key = field.key, ref = closedName(field, resolved), definitionScope = moduleId)
                        }
                        check(expanding.size < MAX_EXPANSION_DEPTH) {
                            "スキーマ「${schema.id}」: 型「${typeLabel(field, resolved)}」を使う箇所で追加した項目を、構造のスキーマへ展開しきれません" +
                                "（展開が $MAX_EXPANSION_DEPTH 段を超えました。再帰する型の中で、使う箇所ごとに項目を追加し続けていないか確認してください）"
                        }
                        extended = field
                        resolved.copy(ref = null, typeName = null, lineage = emptyList())
                    }
                    // 追加の無いコンテナの定義への参照は、定義への参照のまま（再帰のため）。type: 名前 で書かれていても $ref の綴りで書き出す
                    else -> field.copy(typeName = null)
                }
            } else field
            // 意味の基底型は構造の上では文字列（P33）: id / ref の直列化は word（空白なし）、date / time / datetime は正準の形（ValueSemantics）
            val value = resolvedOrSelf.type.value
            val inlined = when {
                resolvedOrSelf.type == FieldType.ID || resolvedOrSelf.type == FieldType.REF ->
                    resolvedOrSelf.copy(inheritedPatterns = (resolvedOrSelf.inheritedPatterns + BuiltinTypes.WORD_PATTERN).distinct())
                // ファイルの場所（file）は構造の上では文字列。書き方・存在・許可はコードで実装された検査（CodedDocumentChecks.fileIssues）
                resolvedOrSelf.type == FieldType.FILE -> resolvedOrSelf.copy(type = FieldType.STRING)
                value != null ->
                    resolvedOrSelf.copy(type = FieldType.STRING, inheritedPatterns = (listOf(value.canonicalPattern) + resolvedOrSelf.inheritedPatterns).distinct())
                else -> resolvedOrSelf
            }
            extended?.let(expanding::add)
            val result = try {
                inlined.copy(
                    fields = inlined.fields.map(::inline),
                    item = inlined.item?.let(::inline),
                    value = inlined.value?.let(::inline),
                    cases = inlined.cases.mapValues { (_, list) -> list.map(::inline) },
                )
            } finally {
                if (extended != null) expanding.removeAt(expanding.lastIndex)
            }
            // 展開の中に自分への参照が現れた利用箇所は、展開した中身を定義として追加する（参照先）
            extended?.let(closedNames::get)?.let { closed.putIfAbsent(it, result) }
            return result
        }

        private fun typeLabel(field: FieldDef, resolved: FieldDef): String =
            (resolved.lineage.firstOrNull() ?: field.ref.orEmpty()).substringAfter('#')

        private fun closedName(field: FieldDef, resolved: FieldDef): String = closedNames.getOrPut(field) {
            val base = typeLabel(field, resolved)
            generateSequence(1) { it + 1 }.map { "$base~$it" }.first(takenNames::add)
        }
    }

    private companion object {
        /** 項目を追加した利用箇所の展開のネストの上限（収束しない展開を、StackOverflowError でなく原因の分かるエラーにする）。 */
        const val MAX_EXPANSION_DEPTH = 64
    }
}
