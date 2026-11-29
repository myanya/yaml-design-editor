package dev.toros.yde.workspace

import dev.toros.yde.semantic.SemanticTransform
import dev.toros.yde.semantic.TextTemplate
import dev.toros.yde.semantic.ReportRows
import dev.toros.yde.semantic.VirtualViews
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.workspace.layout.WorkspaceLayout
import dev.toros.yde.yaml.DefaultYamlCodec
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.YPath

/** 生成の定義 1 件（`.yde/transforms/` の文書のうち、規則ライブラリでないもの。メタスキーマ builtin-transform）。 */
data class GeneratorDef(
    val id: String,
    val name: String,
    val description: String?,
    /** 業務モデルのどの並びの要素ごとに 1 文書を作るか（null＝業務モデル全体から 1 文書）。 */
    val each: String?,
    /** 業務モデルを、どのスコープ（workspace.yaml の scopes）の定義体から作るか（null＝ワークスペースのすべてのスキーマ）。 */
    val scope: String?,
    /** 作る文書の場所（ワークスペース相対の YAML。穴 `{パス}` は要素の値）。 */
    val output: String,
    /** 文書の中身を組み立てる変換（いまの場所＝要素。業務モデル全体は `$of: model`）。 */
    val transform: TransformDef,
    val source: DocumentId,
    /**
     * どの段（workspace.yaml の stages）の項を読むか（null＝業務モデルの項そのもの）。段の項は、業務モデルの項に、その段までの
     * 規則と補正を当てたもの（[Stages]。形は同じで、足したものに出どころが付く）。
     */
    val stage: String? = null,
    /** 入力を組み立てる前に同じ計画で生成する定義。 */
    val dependsOn: List<String> = emptyList(),
    /** 段の項とビューの行から、生成に使う入力を組み立てる変換。 */
    val input: TransformDef? = null,
    /** 取り込む規則ライブラリの ID（書いた順）。[transform] と [input] の規則は、ライブラリの規則を合成したもの。 */
    val uses: List<String> = emptyList(),
)

/**
 * 規則ライブラリ 1 件（transforms ゾーンの `kind: library` の文書。メタスキーマ builtin-transform-library。ADR-0043）。規則だけを持ち、生成の対象にならない。
 * 生成の定義が `uses` で取り込むと、読み込み時に規則を合成してから変換定義として読む（評価器は合成後の規則だけを見る）。
 */
data class RuleLibrary(
    val id: String,
    val name: String,
    val description: String?,
    /** 規則の ID（書いた順。`when` の別案で同じ ID を複数書いたものは 1 つ）。 */
    val ruleIds: List<String>,
    val source: DocumentId,
    /** 規則の原文（取り込む定義の rules の後ろへ、この並びのまま合成する）。 */
    val rules: List<Any?>,
)

/** 生成した文書 1 つ（文字は保存する形＝見出しのコメントつき）。 */
data class GeneratedDocument(val generator: String, val document: DocumentId, val text: String)

/**
 * 生成の計画: 作る・作り直す・消す・変わらない文書と、定義や組み立ての誤り。適用はセッションの 1 トランザクション（Undo 1 回で戻る）。
 * 生成物が最新か（[upToDate]）は、作る文書がすべて保存された内容と同じで、消すものが無く、誤りも無いこと。
 */
data class GenerationPlan(
    val outputs: List<GeneratedDocument>,
    val created: List<DocumentId>,
    val updated: List<DocumentId>,
    val deleted: List<DocumentId>,
    val unchanged: List<DocumentId>,
    val errors: List<String>,
    val transaction: WorkspaceTransaction,
) {
    val upToDate: Boolean get() = created.isEmpty() && updated.isEmpty() && deleted.isEmpty() && errors.isEmpty()
}

/**
 * 生成（業務モデルから文書へ）。生成の定義（変換のひな型）を、業務モデルを展開した形（[BusinessModel]）に当てて、YAML の文書を作る。
 * - 作った文書は生成物: 先頭に見出しのコメント（[marker]）を付け、手で直さない。業務モデルか生成の定義を直して作り直す
 * - 作り直すたびに、出力の場所（穴を * にした場所）にある、同じ定義の生成物で作らなかったものは消す（業務モデルから消えた操作など）
 * - 書き込みはセッションの取引（作成・置き換え・削除）で、検証も保存も今までの経路。計算は決定的で、同じ定義からは同じ文書になる
 */
object Generators {
    /** 生成の定義が `$of` で読む、業務モデル全体の場所の名前。 */
    const val MODEL = "model"

    /** 生成の定義が `$of` で読む、いまの要素（each の要素。繰り返しの中から外側の要素を読む）の名前。 */
    const val ELEMENT = "element"

    /** 定義の種類（`kind`）。書かなければ生成の定義。 */
    const val KIND_TRANSFORM = "transform"
    const val KIND_LIBRARY = "library"

    /** 生成の定義に書けるキー（メタスキーマ builtin-schemas/transform.yaml のルートの項目と同じ。RuleLibraryTest が照合する）。 */
    internal val KEYS = setOf("kind", "id", "name", "description", "scope", "stage", "each", "uses", "output", "build", "rules", "dependsOn", "input")

    /** 規則ライブラリに書けるキー（メタスキーマ builtin-schemas/transform-library.yaml のルートの項目と同じ。RuleLibraryTest が照合する）。 */
    internal val LIBRARY_KEYS = setOf("kind", "id", "name", "description", "rules")

    /** エラーの文面の中の規則名（`規則「名前」`。semantic-core の変換の文面の書き方）。 */
    private val RULE_IN_MESSAGE = Regex("""規則「([^」]+)」""")

    /** 生成物の見出しの始まり（この定義の生成物かを見分ける）。 */
    fun marker(generator: String): String = "# 生成物（$generator）"

    private fun header(def: GeneratorDef): String =
        if (def.stage == null) "${marker(def.id)}: 手で直さず、業務モデルか生成の定義（${WorkspaceLayout.nameInZone(def.source.value)}）を直して作り直します（CLI generate）。"
        // 段の項を読む生成物は、段の規則・補正（.yde/stages）でも直せる（ADR-0034）
        else "${marker(def.id)}: 手で直さず、業務モデルか段の規則・補正（.yde/stages）か生成の定義（${WorkspaceLayout.nameInZone(def.source.value)}）を直して作り直します（CLI generate）。"

    /** 定義の種類を読む（transforms ゾーンの文書のルート）。値が空の kind は、書かないときと同じ（文書の検証と同じ扱い）。 */
    private fun kindOf(m: Map<*, *>, where: String): String = when (val kind = m["kind"]?.toString()?.takeIf { it.isNotBlank() }) {
        null, KIND_TRANSFORM -> KIND_TRANSFORM
        KIND_LIBRARY -> KIND_LIBRARY
        else -> error("$where: kind は $KIND_TRANSFORM（生成の定義。既定）か $KIND_LIBRARY（規則ライブラリ）で書きます: $kind")
    }

    /**
     * 生成の定義 1 件を読む。libraries は `uses` で取り込める規則ライブラリ（ID → ライブラリ）。取り込んだ規則は、自分の rules の後ろへ
     * 合成してから変換定義として読む（自分の規則の場所 `rules[i]` は書いたとおりの番号のまま）。
     */
    fun parse(raw: Any?, source: DocumentId, libraries: Map<String, RuleLibrary> = emptyMap()): GeneratorDef {
        val where = WorkspaceLayout.nameInZone(source.value)
        val m = raw as? Map<*, *> ?: error("$where: ルートは object で書きます")
        m.keys.map { it.toString() }.firstOrNull { it !in KEYS }?.let { error("$where: 未知のキーです: $it（使えるキー: ${KEYS.joinToString(", ")}）") }
        require(kindOf(m, where) == KIND_TRANSFORM) { "$where: 規則ライブラリ（kind: $KIND_LIBRARY）は、生成の定義として読めません" }
        val id = m["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where: id が必要です")
        val output = m["output"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where: output（作る文書の場所）が必要です")
        require(output.endsWith(".yaml") || output.endsWith(".yml")) { "$where: output は YAML の文書の場所（.yaml）で書きます: $output" }
        val each = m["each"]?.toString()?.takeIf { it.isNotBlank() }
        if (each != null) require('{' in output) { "$where: each を書いたときは、output に要素ごとに変わる穴（例 {id}）を書きます: $output" }
        val uses = m["uses"]?.let { value ->
            (value as? List<*>)?.map { it as? String ?: error("$where.uses は規則ライブラリの ID の配列です") }
                ?: error("$where.uses は規則ライブラリの ID の配列です")
        }.orEmpty()
        val rules = mergedRules(m["rules"], uses, libraries, where)
        val transform = withRuleSources(uses, libraries) {
            TransformDef.parse(
                linkedMapOf("id" to id, "description" to m["description"], "build" to m["build"], "rules" to rules).filterValues { it != null },
                where, places = setOf(MODEL, ELEMENT),
            )
        }
        val scope = m["scope"]?.toString()?.takeIf { it.isNotBlank() }
        val stage = m["stage"]?.toString()?.takeIf { it.isNotBlank() }
        val dependencies = m["dependsOn"]?.let { value ->
            (value as? List<*>)?.map { it as? String ?: error("$where.dependsOn は生成の定義 ID の並びです") }
                ?: error("$where.dependsOn は生成の定義 ID の並びです")
        }.orEmpty()
        val input = m["input"]?.let { build -> withRuleSources(uses, libraries) { TransformDef.parse(
            mapOf("id" to "$id-input", "build" to build, "rules" to rules).filterValues { it != null },
            "$where.input", places = setOf(MODEL, ELEMENT),
        ) } }
        return GeneratorDef(id, m["name"]?.toString() ?: id, m["description"]?.toString(), each, scope, output, transform, source, stage, dependencies, input, uses)
    }

    /**
     * 規則ライブラリ 1 件を読む。規則は単体で閉じていること（`$apply` する規則がライブラリの中にあること・`$of` の名前など、
     * 生成の定義と同じ静的検査）を、ここで検査する。取り込む定義の規則を呼ぶライブラリは読めない。
     */
    fun parseLibrary(raw: Any?, source: DocumentId): RuleLibrary {
        val where = WorkspaceLayout.nameInZone(source.value)
        val m = raw as? Map<*, *> ?: error("$where: ルートは object で書きます")
        require(kindOf(m, where) == KIND_LIBRARY) { "$where: 規則ライブラリには kind: $KIND_LIBRARY を書きます" }
        m.keys.map { it.toString() }.firstOrNull { it !in LIBRARY_KEYS }?.let { key ->
            val allowed = "規則ライブラリに書けるキー: ${LIBRARY_KEYS.joinToString(", ")}"
            error(
                when (key) {
                    "uses" -> "$where: 規則ライブラリは、ほかの規則ライブラリを取り込めません（uses は書けません。$allowed）"
                    in KEYS -> "$where: 規則ライブラリ（kind: $KIND_LIBRARY）に $key は書けません（規則だけを持ち、文書を作りません。$allowed）"
                    else -> "$where: 未知のキーです: $key（$allowed）"
                },
            )
        }
        val id = m["id"]?.toString()?.takeIf { it.isNotBlank() } ?: error("$where: id が必要です")
        val rules = (m["rules"] as? List<*>)?.takeIf { it.isNotEmpty() } ?: error("$where: 規則ライブラリには rules（規則の配列）が必要です")
        // ひな型は空のマップ（何も呼ばない）にして、規則だけを変換定義と同じ読み取りと検査に通す
        val checked = TransformDef.parse(
            mapOf("id" to id, "build" to emptyMap<String, Any?>(), "rules" to rules),
            "$where（規則ライブラリ）", places = setOf(MODEL, ELEMENT),
        )
        return RuleLibrary(id, m["name"]?.toString() ?: id, m["description"]?.toString(), checked.rules.map { it.id }.distinct(), source, rules)
    }

    /** 自分の規則の後ろへ、取り込む規則ライブラリの規則を合成する。同じ名前の規則が 2 か所にあればエラー（黙って別案に混ぜない）。 */
    private fun mergedRules(own: Any?, uses: List<String>, libraries: Map<String, RuleLibrary>, where: String): Any? {
        if (uses.isEmpty()) return own
        uses.groupBy { it }.filterValues { it.size > 1 }.keys.firstOrNull()?.let { error("$where.uses: 規則ライブラリ「$it」を 2 回書いています") }
        val used = uses.map { id ->
            libraries[id] ?: error("$where.uses: 規則ライブラリ「$id」がありません（ある規則ライブラリ: ${libraries.keys.sorted().joinToString(", ").ifEmpty { "なし" }}）")
        }
        // 配列でない rules を変換定義の読み取りは無いものとして扱うので、取り込んだ規則まで黙って落とさないように、ここで止める
        val ownRules = own as? List<*> ?: if (own == null) emptyList<Any?>() else error("$where.rules は規則の配列で書きます")
        fun label(library: RuleLibrary) = "規則ライブラリ「${library.id}」（${WorkspaceLayout.nameInZone(library.source.value)}）"
        val ownIds = ownRules.mapNotNull { (it as? Map<*, *>)?.get("id")?.toString() }.toSet()
        val owner = HashMap<String, RuleLibrary>()
        for (library in used) for (rule in library.ruleIds) {
            require(rule !in ownIds) { "$where: 規則「$rule」は、取り込んだ${label(library)}にもあります。同じ名前の規則は取り込めません（どちらかの名前を変えるか、自分の規則を削除します）" }
            owner.put(rule, library)?.let { first -> error("$where: 規則「$rule」が、取り込んだ${label(first)}と${label(library)}の両方にあります。同じ名前の規則は取り込めません") }
        }
        return ownRules + used.flatMap { it.rules }
    }

    /**
     * 読み取りのエラーの文面に出た規則が、取り込んだ規則ライブラリのものなら、そのライブラリを添えて投げ直す（元の例外は cause に残す）。
     * 添えるものが無いエラーは、元の例外のまま通す。
     */
    private fun <T> withRuleSources(uses: List<String>, libraries: Map<String, RuleLibrary>, block: () -> T): T {
        if (uses.isEmpty()) return block()
        return try {
            block()
        } catch (e: Exception) {
            val noted = ruleSources(e.message, uses, libraries)
            if (noted == e.message) throw e
            throw IllegalStateException(noted, e)
        }
    }

    /**
     * エラーの文面に出た規則が、取り込んだ規則ライブラリのものなら、そのライブラリの ID と文書名を添える
     * （取り込んだ規則の中のエラーが、取り込む定義の規則のエラーに見えないように）。文面の無いエラー（null）はそのまま返す。
     */
    private fun ruleSources(message: String?, uses: List<String>, libraries: Map<String, RuleLibrary>): String? {
        if (message == null || uses.isEmpty()) return message
        val notes = RULE_IN_MESSAGE.findAll(message).map { it.groupValues[1] }.distinct().mapNotNull { rule ->
            uses.firstNotNullOfOrNull { id -> libraries[id]?.takeIf { rule in it.ruleIds } }
                ?.let { "規則「$rule」は規則ライブラリ「${it.id}」（${WorkspaceLayout.nameInZone(it.source.value)}）の規則です" }
        }.toList()
        return if (notes.isEmpty()) message else "$message（${notes.joinToString("・")}）"
    }

    /** transforms ゾーンの文書を読んだ結果（生成の定義・規則ライブラリ・エラー）。 */
    private class Loaded(val definitions: List<GeneratorDef>, val libraries: Map<String, RuleLibrary>, val errors: List<String>)

    /**
     * transforms ゾーンの文書を 2 段で読む。先に規則ライブラリ（`kind: library`）を単体で読み、次に生成の定義を、`uses` の
     * ライブラリの規則を合成して読む。ID は生成の定義と規則ライブラリで 1 つの名前空間（重複はエラー）。
     */
    private fun load(session: WorkspaceSession): Loaded {
        val errors = mutableListOf<String>()
        val documents = session.snapshot.documents.entries
            .filter { session.layout.zoneOf(it.key.value) == WorkspaceLayout.Zone.TRANSFORMS }
            .sortedBy { WorkspaceLayout.nameInZone(it.key.value) }
            .mapNotNull { (id, d) -> d.document.documents.firstOrNull()?.let { id to it } }
        fun idOf(raw: Any?) = (raw as? Map<*, *>)?.get("id")?.toString()
        // 規則ライブラリかどうかは、メタスキーマの割り当てと同じ判定（WorkspaceReader.isRuleLibrary）で決める
        val (libraryRoots, definitionRoots) = documents.partition { WorkspaceReader.isRuleLibrary(it.second) }
        val libraryDocuments = libraryRoots.map { (id, root) -> id to YamlIO.toAny(root) }
        val definitionDocuments = definitionRoots.map { (id, root) -> id to YamlIO.toAny(root) }
        val libraries = libraryDocuments.mapNotNull { (id, raw) ->
            runCatching { parseLibrary(raw, id) }.onFailure { errors += it.message ?: "規則ライブラリを読めません" }.getOrNull()
        }
        val byId = libraries.associateBy { it.id }
        // 取り込めない ID（読めなかった規則ライブラリ・生成の定義）は「ありません」でなく、何であるかを報告する
        val broken = libraryDocuments.mapNotNull { idOf(it.second) }.toSet() - byId.keys
        val generators = definitionDocuments.mapNotNull { (id, raw) -> idOf(raw)?.let { it to id } }.toMap()
        val defs = definitionDocuments.mapNotNull { (id, raw) ->
            val where = WorkspaceLayout.nameInZone(id.value)
            val uses = ((raw as? Map<*, *>)?.get("uses") as? List<*>).orEmpty().map { it.toString() }
            val refused = uses.firstNotNullOfOrNull { used ->
                when {
                    used in byId -> null
                    used in broken -> "$where.uses: 規則ライブラリ「$used」にエラーがあるため、取り込めません（規則ライブラリのエラーを先に直します）"
                    used in generators -> "$where.uses: 「$used」は規則ライブラリではありません（${WorkspaceLayout.nameInZone(generators.getValue(used).value)} は生成の定義です。" +
                        "取り込めるのは kind: $KIND_LIBRARY の定義だけです）"
                    else -> null
                }
            }
            if (refused != null) { errors += refused; return@mapNotNull null }
            runCatching { parse(raw, id, byId) }.onFailure { errors += it.message ?: "生成の定義を読めません" }.getOrNull()
        }
        // ID は生成の定義と規則ライブラリで 1 つの名前空間。規則ライブラリが含まれる重複は、どの文書がどちらの種類かを添える
        val definition = "生成の定義"
        val library = "規則ライブラリ"
        (defs.map { Triple(it.id, it.source, definition) } + libraries.map { Triple(it.id, it.source, library) }).groupBy { it.first }.filterValues { it.size > 1 }.forEach { (id, found) ->
            val kinds = found.map { it.third }.distinct()
            fun names(withKind: Boolean) = found.map { (_, source, kind) -> WorkspaceLayout.nameInZone(source.value) + if (withKind) "（$kind）" else "" }.sorted().joinToString(", ")
            errors += if (kinds.size == 1) "${kinds.single()}ID「$id」が重複しています（${names(false)}）"
            else "ID「$id」が、生成の定義と規則ライブラリで重複しています（${names(true)}）。生成の定義と規則ライブラリの ID は、同じ名前空間です"
        }
        return Loaded(defs.distinctBy { it.id }, byId, errors)
    }

    /** セッションの transforms ゾーンの生成の定義（下のフォルダも。ID の重複はエラー）。規則ライブラリは含めない（生成の対象ではない）。 */
    fun definitions(session: WorkspaceSession): Pair<List<GeneratorDef>, List<String>> = load(session).let { it.definitions to it.errors }

    /**
     * 生成の系譜: 生成の定義ごとに、業務モデルの項のどこを読むか（[dev.toros.yde.semantic.TransformReads]）。定義を当てずに読むので、
     * 業務モデルが空でも分かる。concepts は読む場所の見出し（頭のキーと、その下の中を読む入れ物。`actions.effects`。設計書がどの概念から作られるか）。
     * 規則ライブラリは行にならない（生成の対象ではない）。取り込んだ規則の読み取りは、取り込んだ定義の行に入る（合成後の規則から読むため）。
     */
    fun lineage(session: WorkspaceSession): List<Map<String, Any?>> = definitions(session).first.map { def ->
        val element = def.each?.let { dev.toros.yde.semantic.schema.PathPattern.parse(it) + dev.toros.yde.semantic.schema.AnyIndex }
        val places = buildMap<String, List<Any>> {
            put("model", emptyList())
            element?.let { put("element", it) }
        }
        val reads = dev.toros.yde.semantic.TransformReads.of(def.transform, places, element ?: emptyList())
        // 概念: 頭のキーと、その下の入れ物（さらに中を読むもの。actions.effects・entities.aspects）。値（id・label）は頭のキーに含める
        val concepts = reads.mapNotNull { r ->
            val p = if (r == "(root)") emptyList() else dev.toros.yde.semantic.schema.PathPattern.parse(r)
            val names = p.filterIsInstance<String>()
            val second = names.getOrNull(1)
            when {
                names.isEmpty() -> null
                second != null && (names.size >= 3 || p.indexOf(second).let { i -> p.getOrNull(i + 1) === dev.toros.yde.semantic.schema.AnyIndex }) ->
                    "${names[0]}.$second"
                else -> names[0]
            }
        }.distinct().let { all -> all.filter { c -> '.' in c || all.none { it.startsWith("$c.") } } }
        linkedMapOf<String, Any?>(
            "id" to def.id, "name" to def.name, "scope" to def.scope, "stage" to def.stage, "each" to def.each, "output" to def.output,
            // 取り込んだ規則ライブラリ（読む場所は、取り込んだ規則の読み取りも含めて reads に入っている）
            "uses" to def.uses.ifEmpty { null },
            "concepts" to concepts, "reads" to reads,
        ).filterValues { it != null }
    }

    /** 生成を計画する（only を渡すとその定義だけ）。保存はしない。 */
    fun plan(session: WorkspaceSession, only: Set<String> = emptySet()): GenerationPlan {
        val loaded = load(session)
        val defs = loaded.definitions
        val libraries = loaded.libraries
        val errors = loaded.errors.toMutableList()
        only.filter { name -> defs.none { it.id == name } }.forEach {
            errors += if (it in libraries) "「$it」は規則ライブラリです（生成の対象ではありません。取り込む生成の定義を指定します）"
            else "生成の定義「$it」がありません（ある定義: ${defs.joinToString(", ") { d -> d.id }.ifEmpty { "なし" }}）"
        }
        val selected = mutableListOf<GeneratorDef>()
        val visiting = linkedSetOf<String>()
        val visited = mutableSetOf<String>()
        val dependencies = mutableMapOf<String, Set<String>>()
        fun select(id: String) {
            if (id in visited) return
            val def = defs.firstOrNull { it.id == id } ?: run {
                errors += if (id in libraries) "依存先「$id」は規則ライブラリです（文書を作らないので、dependsOn には書けません。規則を取り込むときは uses に書きます）"
                else "依存先の生成の定義「$id」がありません"
                return
            }
            if (!visiting.add(id)) { errors += "生成の依存が循環しています: ${(visiting + id).joinToString(" → ")}"; return }
            def.dependsOn.forEach(::select)
            visiting.remove(id)
            dependencies[id] = def.dependsOn.toSet() + def.dependsOn.flatMap { dependencies[it].orEmpty() }
            if (visited.add(id)) selected += def
        }
        // 対象に指定した規則ライブラリは、上で報告済み（依存先のエラーとして重ねて報告しない）
        (if (only.isEmpty()) defs.map { it.id } else only.toList().sorted().filter { it !in libraries }).forEach(::select)
        if (errors.isNotEmpty()) return GenerationPlan(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), errors.distinct(),
            WorkspaceTransaction(session.version, ChangeIntent("生成の定義の誤り"), emptyList()))
        // 業務モデルは、生成の定義が読むスコープごとに 1 回だけ作る。段の項は、スコープと段の組ごとに 1 回（誤りも 1 回だけ出す）
        val business = HashMap<String?, YNode?>()
        val models = HashMap<Pair<String?, String?>, YNode?>()
        // $validate の scopes が検証に追加する、スコープのスキーマ文書とビュー定義の原文（スコープごとに 1 回だけ読む。業務モデルの項には入れない）。
        // キーが null のものは、どのスコープにも入らない定義
        val scopeDefinitions = HashMap<String?, ScopeDefinitions>()
        val validate = { input: YNode -> SchemaModels.validate(input) { scope -> scopeDefinitions.getOrPut(scope) { BusinessModel.scopeDefinitions(session, scope) } } }
        val outputs = mutableListOf<GeneratedDocument>()
        val completed = mutableSetOf<String>()
        val snapshot = session.snapshot
        // 前回の生成物は入力にしない。依存先の今回の出力だけを、後で読み取り用に重ねる。
        val generated = snapshot.documents.filterValues { document ->
            // 適用済みで未保存の生成物も含む。ディスクだけを調べると、その前回の結果を読んでしまう。
            val text = DefaultYamlCodec.dump(document.document)
            text.startsWith("# 生成物（") && '）' in text.lineSequence().first()
        }.keys
        val catalog by lazy {
            ViewDefinitions.load(snapshot.documents.filterKeys { session.layout.zoneOf(it.value) == WorkspaceLayout.Zone.VIEWS }
                .map { (id, doc) -> id to DefaultYamlCodec.dump(doc.document) }, session.schemas, session.viewKinds)
        }
        for (def in selected) {
            val failedDependencies = def.dependsOn.filter { it !in completed }
            if (failedDependencies.isNotEmpty()) {
                errors += "${def.id}: 依存先の生成が成功していません（${failedDependencies.joinToString("・")}）"
                continue
            }
            val errorsBefore = errors.size
            val stageBefore = def.stage.takeIf { def.input == null }
            val stagedModel = models.getOrPut(def.scope to stageBefore) {
                val base = business.getOrPut(def.scope) {
                    runCatching { BusinessModel.of(session, def.scope) }.getOrElse { errors += "${def.id}: ${it.message}"; null }
                } ?: return@getOrPut null
                if (stageBefore == null) base else Stages.term(session, base, stageBefore).let { staged ->
                    // 前の段の誤りは、後の段の項を作るときにも出るので、計画の最後に重なりを除く
                    errors += staged.errors
                    staged.term.takeIf { staged.errors.isEmpty() }
                }
            } ?: continue
            // ファイル名順の先行出力は見せず、明示した依存先（推移的な依存先を含む）だけを読む。
            val overlays by lazy {
                val result = linkedMapOf<DocumentId, dev.toros.yde.yaml.model.YDocument?>()
                generated.forEach { result[it] = null }
                outputs.filter { it.generator in dependencies.getValue(def.id) && it.generator in completed }
                    .forEach { result[it.document] = DefaultYamlCodec.parse(it.document, it.text) }
                result
            }
            val derived by lazy { session.derivedWith(overlays) }
            fun tree(id: DocumentId): YNode? = (if (id in overlays) overlays[id] else snapshot.documents[id]?.document)?.documents?.firstOrNull()
            fun schema(id: DocumentId) = session.schemas.firstOrNull { it.id == (snapshot.documents[id]?.schemaId
                ?: overlays[id]?.let { doc -> WorkspaceReader.assignSchemaId(id.value, doc, session.schemas, session.layout) }) }?.tree
            val viewCache = mutableMapOf<String, YNode>()
            fun viewRows(id: String): YNode = viewCache.getOrPut(id) {
                require(catalog.errors.isEmpty()) { catalog.errors.joinToString("\n") }
                val view = requireNotNull(catalog.view(id)) { "ビュー「$id」がありません" }
                val semantic = derived.semantic
                ReportRows.node(VirtualViews.resolveDetailed(view, semantic.ids, semantic.refs, semantic.graph,
                    { it.value }, ::tree, fieldAt = { document, path -> tree(document)?.let { schema(document)?.fieldAt(it, path) } }, schemaFor = ::schema).rows)
            }
            val model = if (def.input == null) stagedModel else runCatching {
                val place = SemanticTransform.TemplatePlace(stagedModel, null, emptyList())
                SemanticTransform.runAt(def.input, place, views = ::viewRows, places = mapOf(MODEL to place, ELEMENT to place), schemaModel = SchemaModels::resolve, schemaUses = SchemaUses::prepare, validate = validate).term?.let { input ->
                    if (def.stage == null) input else Stages.term(session, input, def.stage).let { staged ->
                        errors += staged.errors
                        staged.term.takeIf { staged.errors.isEmpty() }
                    }
                }
            }.getOrElse { errors += "${def.id}.input: ${ruleSources(it.message, def.uses, libraries)}"; null } ?: continue
            val modelPlace = SemanticTransform.TemplatePlace(model, null, emptyList())
            for ((index, element) in elementsOf(def, model, errors).withIndex()) {
                val (node, path) = element
                val term = runCatching {
                    SemanticTransform.runAt(
                        def.transform, SemanticTransform.TemplatePlace(node, null, path),
                        views = ::viewRows,
                        schemaModel = SchemaModels::resolve,
                        schemaUses = SchemaUses::prepare,
                        validate = validate,
                        loop = mapOf("index" to index, "position" to index + 1),
                        places = mapOf(MODEL to modelPlace, ELEMENT to SemanticTransform.TemplatePlace(node, null, path)),
                    ).term
                }.getOrElse { errors += "${def.id}: ${ruleSources(it.message, def.uses, libraries)}"; null } ?: continue
                val rendered = TextTemplate.render(def.output, node)
                if (rendered.missing.isNotEmpty()) {
                    errors += "${def.id}: 作る文書の場所「${def.output}」の穴（${rendered.missing.joinToString("・")}）が要素の値で埋まりません"
                    continue
                }
                val target = runCatching { documentOf(rendered.text, session.layout) }.getOrElse { errors += "${def.id}: ${it.message}"; null } ?: continue
                outputs += GeneratedDocument(def.id, target, header(def) + "\n" + YamlIO.dumpPlain(term))
            }
            if (errors.size == errorsBefore) completed += def.id
        }
        outputs.groupBy { it.document }.filterValues { it.size > 1 }.forEach { (doc, list) ->
            errors += "同じ場所「${doc.value}」に ${list.size} つの文書を作ります（${list.map { it.generator }.distinct().joinToString(", ")}）。output の穴で場所を分けます"
        }
        val unique = outputs.distinctBy { it.document }
        val created = mutableListOf<DocumentId>()
        val updated = mutableListOf<DocumentId>()
        val unchanged = mutableListOf<DocumentId>()
        val operations = mutableListOf<WorkspaceOperation>()
        for (out in unique) {
            val parsed = DefaultYamlCodec.parse(out.document, out.text)
            val stored = session.storedText(out.document)
            when {
                stored == null -> { created += out.document; operations += WorkspaceOperation.CreateDocument(out.document, parsed) }
                stored == DefaultYamlCodec.dump(parsed) -> unchanged += out.document
                else -> { updated += out.document; operations += WorkspaceOperation.ReplaceDocument(out.document, parsed) }
            }
        }
        // 作り直さなかった生成物（出力の場所にある、この定義の見出しを持つ文書）は消す
        val produced = unique.map { it.document }.toSet()
        val deleted = selected.flatMap { def ->
            val glob = dev.toros.yde.semantic.schema.globToRegex(HOLE.replace(def.output, "*"))
            session.snapshot.documents.keys.filter { id ->
                id !in produced && glob.matches(id.value) && session.storedText(id)?.startsWith(marker(def.id)) == true
            }
        }.distinct().sortedBy { it.value }
        deleted.forEach { operations += WorkspaceOperation.DeleteDocument(it) }
        return GenerationPlan(
            unique, created, updated, deleted, unchanged, errors.distinct(),
            WorkspaceTransaction(session.version, ChangeIntent("生成: ${selected.joinToString("・") { it.name }}"), if (errors.isEmpty()) operations else emptyList()),
        )
    }

    private val HOLE = Regex("""\{[^}]*\}""")

    /** 要素の並び（each の並びの各要素とその場所。each が無ければ業務モデル全体）。 */
    private fun elementsOf(def: GeneratorDef, model: YNode, errors: MutableList<String>): List<Pair<YNode, YPath>> {
        val each = def.each ?: return listOf(model to emptyList())
        val seq = (model as? YNode.Map)?.entries?.get(each) as? YNode.Seq
        if (seq == null) {
            errors += "${def.id}: 業務モデルに並び「$each」がありません（${(model as? YNode.Map)?.entries?.keys?.joinToString("・")}）"
            return emptyList()
        }
        return seq.items.mapIndexed { i, node -> node to listOf(each, i) }
    }

    /** 作る文書の場所を点検する（ワークスペース相対・.yde と定義の置き場の外）。 */
    private fun documentOf(text: String, layout: WorkspaceLayout): DocumentId {
        val rel = WorkspacePaths.relative(text).toString().replace('\\', '/')
        require(!layout.isReserved(rel)) { "作る文書の場所「$rel」は定義・記録の置き場です（.yde の下には書けません）" }
        require(rel.split('/').none { it.startsWith(".") }) { "作る文書の場所「$rel」に点で始まるフォルダは使えません" }
        return DocumentId(rel)
    }
}
