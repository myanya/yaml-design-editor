package dev.toros.yde.workspace

import dev.toros.yde.semantic.SemanticTransform
import dev.toros.yde.semantic.TextTemplate
import dev.toros.yde.semantic.TransformFailure
import dev.toros.yde.semantic.ReportRows
import dev.toros.yde.semantic.VirtualViews
import dev.toros.yde.semantic.schema.Template
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.workspace.layout.WorkspaceLayout
import dev.toros.yde.workspace.validate.CheckIssue
import dev.toros.yde.workspace.validate.CodedChecks
import dev.toros.yde.workspace.validate.IssueDelivery
import dev.toros.yde.yaml.validate.Severity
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
    /** 取り込む規則ライブラリの ID（書いた順）。[transform]・[input]・[checks] の規則は、ライブラリの規則を合成したもの。 */
    val uses: List<String> = emptyList(),
    /**
     * build の前に 1 回だけ評価する検査（ひな型の配列を build にした変換。いまの場所＝input の結果の業務モデル全体）。
     * 値は使わず、失敗（`$fail`・`$validate`・`$compose` と、評価中の定義のエラー）だけが、その定義のエラーになる。
     * 検査は 1 つずつ評価し、失敗した検査があっても残りを評価して、失敗をすべて集める。
     */
    val checks: TransformDef? = null,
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
    internal val KEYS = setOf("kind", "id", "name", "description", "scope", "stage", "each", "uses", "output", "build", "rules", "dependsOn", "input", "checks")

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
        val id = text(m, "id", where)?.takeIf { it.isNotBlank() } ?: error("$where: id が必要です")
        val output = text(m, "output", where)?.takeIf { it.isNotBlank() } ?: error("$where: output（作る文書の場所）が必要です")
        require(output.endsWith(".yaml") || output.endsWith(".yml")) { "$where: output は YAML の文書の場所（.yaml）で書きます: $output" }
        val each = text(m, "each", where)?.takeIf { it.isNotBlank() }
        if (each != null) require('{' in output) { "$where: each を書いたときは、output に要素ごとに変わる穴（例 {id}）を書きます: $output" }
        val uses = m["uses"]?.let { value ->
            (value as? List<*>)?.map { it as? String ?: error("$where.uses は規則ライブラリの ID の配列です") }
                ?: error("$where.uses は規則ライブラリの ID の配列です")
        }.orEmpty()
        val rules = mergedRules(m["rules"], uses, libraries, where)
        val name = text(m, "name", where)
        val description = text(m, "description", where)
        val transform = withRuleSources(uses, libraries) {
            TransformDef.parse(
                linkedMapOf("id" to id, "description" to description, "build" to m["build"], "rules" to rules).filterValues { it != null },
                where, places = setOf(MODEL, ELEMENT),
            )
        }
        val scope = text(m, "scope", where)?.takeIf { it.isNotBlank() }
        val stage = text(m, "stage", where)?.takeIf { it.isNotBlank() }
        val dependencies = m["dependsOn"]?.let { value ->
            (value as? List<*>)?.map { it as? String ?: error("$where.dependsOn は生成の定義 ID の並びです") }
                ?: error("$where.dependsOn は生成の定義 ID の並びです")
        }.orEmpty()
        val input = m["input"]?.let { build -> withRuleSources(uses, libraries) { TransformDef.parse(
            mapOf("id" to "$id-input", "build" to build, "rules" to rules).filterValues { it != null },
            "$where.input", places = setOf(MODEL, ELEMENT),
        ) } }
        val checks = m["checks"]?.let { raw ->
            val list = raw as? List<*> ?: error("$where.checks は、検査のひな型の配列で書きます")
            withRuleSources(uses, libraries) {
                TransformDef.parse(
                    mapOf("id" to "$id-checks", "build" to list, "rules" to rules).filterValues { it != null },
                    "$where.checks", places = setOf(MODEL, ELEMENT), buildWhere = "$where.checks",
                )
            }.also {
                // checks は要素ごとではなく 1 回だけ評価するので、いまの要素は無い（黙って「無い」にせず、読み込みの段階で止める）
                require(ELEMENT !in it.placesRead()) {
                    "$where.checks: checks（と、そこから呼ぶ規則）では \$of: $ELEMENT を読めません（each の要素ごとではなく、1 回だけ評価します。業務モデル全体は \$of: $MODEL で読みます）"
                }
            }
        }
        return GeneratorDef(id, name ?: id, description, each, scope, output, transform, source, stage, dependencies, input, uses, checks)
    }

    /**
     * 変換の失敗を、生成の定義のエラーの文面にする。`$fail` の文面は、定義 ID だけを付けて 1 件ずつ出す（書いた文面のまま報告するので、
     * 評価の場所と規則ライブラリの注記は付けない）。それ以外は、評価の場所（phase。`.input`・`.checks`）と規則ライブラリの注記を付ける。
     */
    private fun failures(def: GeneratorDef, phase: String, failure: Throwable, libraries: Map<String, RuleLibrary>): List<String> =
        (failure as? TransformFailure)?.messages?.map { "${def.id}: $it" }
            ?: listOf("${def.id}$phase: ${ruleSources(failure.message, def.uses, libraries)}")

    /**
     * 文字で書くキー（id・name・description・output・each・scope・stage）の値。マップか配列が書かれていれば、場所つきのエラーにする
     * （引用符の無い「: 」や「[」で、YAML が値を別の型に読んだときに、黙って別の文字にしない）。数値・真偽値は今までどおり文字として読む。
     */
    private fun text(m: Map<*, *>, key: String, where: String): String? = when (val value = m[key]) {
        null -> null
        is Map<*, *>, is List<*> -> error(
            "$where.$key は文字列で書きます（${if (value is Map<*, *>) "マップ" else "配列"}になっています。" +
                "値に「: 」（コロンと空白）や、先頭に「[」「{」を含めるときは、値を引用符で囲みます）",
        )
        else -> value.toString()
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
        val id = text(m, "id", where)?.takeIf { it.isNotBlank() } ?: error("$where: id が必要です")
        val name = text(m, "name", where)
        val description = text(m, "description", where)
        val rules = (m["rules"] as? List<*>)?.takeIf { it.isNotEmpty() } ?: error("$where: 規則ライブラリには rules（規則の配列）が必要です")
        // ひな型は空のマップ（何も呼ばない）にして、規則だけを変換定義と同じ読み取りと検査に通す
        val checked = TransformDef.parse(
            mapOf("id" to id, "build" to emptyMap<String, Any?>(), "rules" to rules),
            "$where（規則ライブラリ）", places = setOf(MODEL, ELEMENT),
        )
        return RuleLibrary(id, name ?: id, description, checked.rules.map { it.id }.distinct(), source, rules)
    }

    private fun missingLibrary(where: String, id: String, libraries: Map<String, RuleLibrary>) =
        "$where.uses: 規則ライブラリ「$id」がありません（ある規則ライブラリ: ${libraries.keys.sorted().joinToString(", ").ifEmpty { "なし" }}）"

    /** 自分の規則の後ろへ、取り込む規則ライブラリの規則を合成する。同じ名前の規則が 2 か所にあればエラー（黙って別案に混ぜない）。 */
    private fun mergedRules(own: Any?, uses: List<String>, libraries: Map<String, RuleLibrary>, where: String): Any? {
        if (uses.isEmpty()) return own
        uses.groupBy { it }.filterValues { it.size > 1 }.keys.firstOrNull()?.let { error("$where.uses: 規則ライブラリ「$it」を 2 回書いています") }
        val used = uses.map { id -> libraries[id] ?: error(missingLibrary(where, id, libraries)) }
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

    /** 定義の読み込みエラー 1 件: 文面（文書名と原因つき）と、エラーのある文書（ID の重複は、関わる文書のすべて）。 */
    private class LoadError(val message: String, val documents: List<DocumentId>, val yaml: Boolean = false)

    /**
     * transforms ゾーンの文書を読んだ結果（生成の定義・規則ライブラリ・エラー）。
     * failed は、読み込めなかった生成の定義（ID → 文書名）。unidentified は、読み込めなかったが ID が分からない文書の名前。
     * 依存先のエラーで「定義が無い」と「定義はあるが読み込めていない」を区別するのに使う。
     */
    private class Loaded(
        val definitions: List<GeneratorDef>, val libraries: Map<String, RuleLibrary>, val failures: List<LoadError>,
        val failed: Map<String, String>, val unidentified: List<String>,
    ) {
        val errors: List<String> get() = failures.map { it.message }
    }

    /** YAML の構文エラーの文面の中の位置（`in 'reader', line 2, column 11:`。文脈の開始位置より、最後の問題の位置を優先する）。 */
    private val YAML_MARK = Regex("""line (\d+), column (\d+)""")

    /** 読み込めなかった文書の ID（ルートの `id:` の行から読む。分からなければ null）。 */
    private val ID_LINE = Regex("""(?m)^id:[ \t]*["']?([^"'\s#]+)""")

    /**
     * YAML として読み込めなかった transforms ゾーンの文書のエラー（文書名・行と桁・その行の文字つき）。
     * セッションの文書の集合には、読み込めた文書しか入らない。読み込めなかった文書を黙って飛ばさないように、保存された文字から調べる。
     */
    private fun yamlError(id: DocumentId, text: String): LoadError? {
        val failure = runCatching { DefaultYamlCodec.parse(id, text) }.exceptionOrNull() ?: return null
        val where = WorkspaceLayout.nameInZone(id.value)
        val message = failure.message ?: failure.toString()
        val reason = message.lineSequence().firstOrNull { it.isNotBlank() }?.trim().orEmpty()
        val mark = YAML_MARK.findAll(message).lastOrNull()?.let { it.groupValues[1].toInt() to it.groupValues[2].toInt() }
        val place = mark?.let { (line, column) ->
            val written = text.lines().getOrNull(line - 1)?.trim()?.takeIf { it.isNotEmpty() }
            "（$line 行目・$column 桁目" + (written?.let { "「$it」" } ?: "") + "）"
        }.orEmpty()
        // よくある原因: 引用符の無い値の中の「: 」
        val hint = if ("mapping values are not allowed" in reason) "。値に「: 」（コロンと空白）を含めるときは、値を引用符で囲みます" else ""
        return LoadError("$where: YAML の構文エラーのため、定義を読み込めません$place: $reason$hint", listOf(id), yaml = true)
    }

    /**
     * transforms ゾーンの文書を 2 段で読む。先に規則ライブラリ（`kind: library`）を単体で読み、次に生成の定義を、`uses` の
     * ライブラリの規則を合成して読む。ID は生成の定義と規則ライブラリで 1 つの名前空間（重複はエラー）。
     * texts は保存された文字（YAML として読み込めなかった文書のエラーを報告するのに使う。渡さなければ、読み込めた文書だけを見る）。
     */
    private fun load(documentsOf: Map<DocumentId, WorkspaceDocument>, layout: WorkspaceLayout, texts: Map<DocumentId, String> = emptyMap()): Loaded {
        val failures = mutableListOf<LoadError>()
        val failed = LinkedHashMap<String, String>()
        val unidentified = mutableListOf<String>()
        // putIfAbsent は新しく入れたときに null を返すので、戻り値で「ID が分からない」と判定しない
        fun remember(known: String?, where: String) {
            if (known != null) failed.putIfAbsent(known, where) else unidentified += where
        }
        // YAML の構文エラーの文書（ID → 文書名。ID が分からない文書は名前だけ）。uses のエラーで、規則ライブラリが無い場合と区別する
        val yamlFailed = LinkedHashMap<String, String>()
        val yamlUnidentified = mutableListOf<String>()
        texts.entries
            .filter { (id, _) -> layout.zoneOf(id.value) == WorkspaceLayout.Zone.TRANSFORMS && id !in documentsOf && !WorkspaceReader.hiddenPath(id.value, layout) }
            .sortedBy { WorkspaceLayout.nameInZone(it.key.value) }
            .forEach { (id, text) ->
                val error = yamlError(id, text) ?: return@forEach
                failures += error
                val where = WorkspaceLayout.nameInZone(id.value)
                val known = ID_LINE.find(text)?.groupValues?.get(1)
                remember(known, where)
                if (known != null) yamlFailed.putIfAbsent(known, where) else yamlUnidentified += where
            }
        val documents = documentsOf.entries
            .filter { layout.zoneOf(it.key.value) == WorkspaceLayout.Zone.TRANSFORMS }
            .sortedBy { WorkspaceLayout.nameInZone(it.key.value) }
            .mapNotNull { (id, d) -> d.document.documents.firstOrNull()?.let { id to it } }
        fun idOf(raw: Any?) = (raw as? Map<*, *>)?.get("id")?.takeIf { it !is Map<*, *> && it !is List<*> }?.toString()?.takeIf { it.isNotBlank() }
        // 規則ライブラリかどうかは、メタスキーマの割り当てと同じ判定（WorkspaceReader.isRuleLibrary）で決める
        val (libraryRoots, definitionRoots) = documents.partition { WorkspaceReader.isRuleLibrary(it.second) }
        val libraryDocuments = libraryRoots.map { (id, root) -> id to YamlIO.toAny(root) }
        val definitionDocuments = definitionRoots.map { (id, root) -> id to YamlIO.toAny(root) }
        val libraries = libraryDocuments.mapNotNull { (id, raw) ->
            runCatching { parseLibrary(raw, id) }.onFailure {
                failures += LoadError(it.message ?: "${WorkspaceLayout.nameInZone(id.value)}: 規則ライブラリを読み込めません（${it::class.simpleName}）", listOf(id))
            }.getOrNull()
        }
        val byId = libraries.associateBy { it.id }
        // 取り込めない ID（読めなかった規則ライブラリ・生成の定義）は「ありません」でなく、何であるかを報告する
        val broken = libraryDocuments.mapNotNull { idOf(it.second) }.toSet() - byId.keys
        val generators = definitionDocuments.mapNotNull { (id, raw) -> idOf(raw)?.let { it to id } }.toMap()
        val defs = definitionDocuments.mapNotNull { (id, raw) ->
            val where = WorkspaceLayout.nameInZone(id.value)
            // 読み込めなかった定義は、ID が分かれば「読み込みエラーの定義」として覚える（依存先のエラーで、定義が無い場合と区別する）
            fun fail(message: String): GeneratorDef? {
                failures += LoadError(message, listOf(id))
                remember(idOf(raw), where)
                return null
            }
            val uses = ((raw as? Map<*, *>)?.get("uses") as? List<*>).orEmpty().map { it.toString() }
            val refused = uses.firstNotNullOfOrNull { used ->
                when {
                    used in byId -> null
                    used in broken -> "$where.uses: 規則ライブラリ「$used」にエラーがあるため、取り込めません（規則ライブラリのエラーを先に直します）"
                    used in generators -> "$where.uses: 「$used」は規則ライブラリではありません（${WorkspaceLayout.nameInZone(generators.getValue(used).value)} は生成の定義です。" +
                        "取り込めるのは kind: $KIND_LIBRARY の定義だけです）"
                    // YAML の構文エラーの文書は、規則ライブラリとして読み込めていない。「ありません」でなく、読み込みエラーと報告する
                    used in yamlFailed -> "$where.uses: 規則ライブラリ「$used」は読み込みエラーです（${yamlFailed.getValue(used)}。その文書のエラーを先に直します）"
                    yamlUnidentified.isNotEmpty() -> missingLibrary(where, used, byId) +
                        "。読み込みエラーの文書があります（${yamlUnidentified.joinToString(", ")}）。その文書の規則ライブラリなら、先にそのエラーを直します"
                    else -> null
                }
            }
            if (refused != null) return@mapNotNull fail(refused)
            runCatching { parse(raw, id, byId) }.getOrElse { fail(it.message ?: "$where: 生成の定義を読み込めません（${it::class.simpleName}）") }
        }
        // ID は生成の定義と規則ライブラリで 1 つの名前空間。規則ライブラリが含まれる重複は、どの文書がどちらの種類かを添える
        val definition = "生成の定義"
        val library = "規則ライブラリ"
        (defs.map { Triple(it.id, it.source, definition) } + libraries.map { Triple(it.id, it.source, library) }).groupBy { it.first }.filterValues { it.size > 1 }.forEach { (id, found) ->
            val kinds = found.map { it.third }.distinct()
            fun names(withKind: Boolean) = found.map { (_, source, kind) -> WorkspaceLayout.nameInZone(source.value) + if (withKind) "（$kind）" else "" }.sorted().joinToString(", ")
            failures += LoadError(
                if (kinds.size == 1) "${kinds.single()}ID「$id」が重複しています（${names(false)}）"
                else "ID「$id」が、生成の定義と規則ライブラリで重複しています（${names(true)}）。生成の定義と規則ライブラリの ID は、同じ名前空間です",
                found.map { it.second },
            )
        }
        // 読み込めた定義と同じ ID の「読み込みエラーの定義」は、依存先としては読み込めた定義を使う
        defs.forEach { failed.remove(it.id) }
        return Loaded(defs.distinctBy { it.id }, byId, failures, failed, unidentified)
    }

    private fun load(session: WorkspaceSession): Loaded = load(session.snapshot.documents, session.layout, session.storeBaseline())

    /**
     * 定義の読み込みエラーを、文書ごとの指摘にしたもの（文書の検証に出す。文面は生成の errors と同じで、文書名と原因つき）。
     * YAML の構文エラーは含めない（文書の検証が「YAML パースエラー」として指摘する）。指摘の場所は、文面の場所（`文書名.rules[0].with`）
     * のうち、文書の中にある所まで（無ければルート）。ID の重複は、関わる文書それぞれの id。
     * texts は保存された文字（YAML の構文エラーの規則ライブラリを uses に書いた定義の文面を、生成と同じにするのに使う。渡さなければ「ありません」になる）。
     */
    fun loadIssues(
        documents: Map<DocumentId, WorkspaceDocument>, layout: WorkspaceLayout, texts: Map<DocumentId, String> = emptyMap(),
    ): Map<DocumentId, List<CheckIssue>> {
        if (documents.keys.none { layout.zoneOf(it.value) == WorkspaceLayout.Zone.TRANSFORMS }) return emptyMap()
        val out = LinkedHashMap<DocumentId, MutableList<CheckIssue>>()
        for (failure in load(documents, layout, texts).failures) {
            if (failure.yaml) continue
            for (document in failure.documents) {
                val root = documents[document]?.document?.documents?.firstOrNull()
                val path = if (failure.documents.size > 1) listOf("id") else pathIn(failure.message, document, root)
                val source = CodedChecks.source(CodedChecks.DEFINITION, "generator-load", IssueDelivery.VALUE, emptyList(), path)
                out.getOrPut(document) { mutableListOf() } += CheckIssue(Severity.ERROR, "生成の定義を読み込めません: ${failure.message}", path, source = source)
            }
        }
        return out
    }

    /** エラーの文面の先頭の場所（`文書名.rules[0].with: …`・`文書名（規則ライブラリ）.rules[2].build: …`）を、文書の中の場所にする。 */
    private fun pathIn(message: String, document: DocumentId, root: YNode?): YPath {
        val name = WorkspaceLayout.nameInZone(document.value)
        val rest = listOf("$name（規則ライブラリ）", name).firstOrNull { message.startsWith(it) }?.let { message.removePrefix(it) } ?: return emptyList()
        if (!rest.startsWith(".")) return emptyList()
        return writtenPathIn(rest.removePrefix(".").substringBefore(": ").substringBefore(" "), root)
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
        // checks の読み取りも、その定義の読み取り（評価の順に、checks → build。checks のいまの場所は業務モデル全体）
        val checkReads = def.checks?.let { dev.toros.yde.semantic.TransformReads.of(it, mapOf("model" to emptyList()), emptyList()) }.orEmpty()
        val reads = (checkReads + dev.toros.yde.semantic.TransformReads.of(def.transform, places, element ?: emptyList())).distinct()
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
        // 読み込めなかった文書（ID が分からないもの）があれば、「ありません」のエラーに添える（その文書の定義かもしれない）
        val unidentified = loaded.unidentified.takeIf { it.isNotEmpty() }
            ?.let { "。読み込みエラーの文書があります（${it.joinToString(", ")}）。その文書の定義なら、先にそのエラーを直します" }.orEmpty()
        only.filter { name -> defs.none { it.id == name } }.forEach {
            errors += when (it) {
                in libraries -> "「$it」は規則ライブラリです（生成の対象ではありません。取り込む生成の定義を指定します）"
                in loaded.failed -> "生成の定義「$it」は読み込みエラーのため、生成できません（${loaded.failed.getValue(it)}。その文書のエラーを直します）"
                else -> "生成の定義「$it」がありません（ある定義: ${defs.joinToString(", ") { d -> d.id }.ifEmpty { "なし" }}）$unidentified"
            }
        }
        val selected = mutableListOf<GeneratorDef>()
        val visiting = linkedSetOf<String>()
        val visited = mutableSetOf<String>()
        val dependencies = mutableMapOf<String, Set<String>>()
        // 見つからない依存先（ID → 依存している定義）。定義が無い場合と、定義はあるが読み込みエラーの場合を、下で分けて報告する
        val missing = LinkedHashMap<String, MutableSet<String>>()
        fun select(id: String, from: String? = null) {
            if (id in visited) return
            val def = defs.firstOrNull { it.id == id } ?: run {
                if (id in libraries) errors += "依存先「$id」は規則ライブラリです（文書を作らないので、dependsOn には書けません。規則を取り込むときは uses に書きます）"
                // 対象に指定した ID が読み込みエラー・無い場合は、上で報告済み
                else if (from != null) missing.getOrPut(id) { linkedSetOf() } += from
                return
            }
            if (!visiting.add(id)) { errors += "生成の依存が循環しています: ${(visiting + id).joinToString(" → ")}"; return }
            def.dependsOn.forEach { select(it, id) }
            visiting.remove(id)
            dependencies[id] = def.dependsOn.toSet() + def.dependsOn.flatMap { dependencies[it].orEmpty() }
            if (visited.add(id)) selected += def
        }
        // 対象に指定した規則ライブラリは、上で報告済み（依存先のエラーとして重ねて報告しない）
        (if (only.isEmpty()) defs.map { it.id } else only.toList().sorted().filter { it !in libraries }).forEach { select(it) }
        missing.forEach { (id, dependents) ->
            val by = "依存している定義: ${dependents.joinToString(", ")}"
            errors += loaded.failed[id]?.let { "依存先の生成の定義「$id」は読み込みエラーです（$it。その文書のエラーを先に直します。$by）" }
                ?: "依存先の生成の定義「$id」がありません（$by）$unidentified"
        }
        if (errors.isNotEmpty()) return GenerationPlan(emptyList(), emptyList(), emptyList(), emptyList(), emptyList(), errors.distinct(),
            WorkspaceTransaction(session.version, ChangeIntent("生成の定義の誤り"), emptyList()))
        // 業務モデルは、生成の定義が読むスコープごとに 1 回だけ作る。段の項は、スコープと段の組ごとに 1 回（誤りも 1 回だけ出す）
        val business = HashMap<String?, YNode?>()
        val models = HashMap<Pair<String?, String?>, YNode?>()
        // $validate の scopes が検証に追加する、スコープのスキーマ文書とビュー定義の原文（スコープごとに 1 回だけ読む。業務モデルの項には入れない）。
        // キーが null のものは、どのスコープにも入らない定義
        val scopeDefinitions = HashMap<String?, ScopeDefinitions>()
        val validate = { input: YNode -> SchemaModels.validate(input) { scope -> scopeDefinitions.getOrPut(scope) { BusinessModel.scopeDefinitions(session, scope) } } }
        // $fieldIssues（項目の定義 1 つの検査）の結果は、同じ入力なら 1 回の計画の間使い回す（同じ定義を、要素ごとに検査し直さない）。
        // 定義のエラー（例外）は覚えない。結果の項は、呼び出しごとに新しく作る（出力の木どうしで共有しない）
        val fieldIssueResults = HashMap<String, List<Any?>>()
        val fieldIssues = { input: YNode ->
            val found = fieldIssueResults.getOrPut(YamlIO.dumpPlain(input)) { (SchemaModels.fieldIssues(input) as YNode.Seq).items.map { (it as YNode.Scalar).value } }
            YNode.Seq(found.mapTo(mutableListOf()) { YNode.Scalar(it) }) as YNode
        }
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
            // 同じビューと受け取る値（$params）の行は 1 回だけ解決する（値の無い名前は絞らない）
            val viewCache = mutableMapOf<Pair<String, Map<String, String?>>, YNode>()
            fun viewRows(id: String, params: Map<String, String?>): YNode = viewCache.getOrPut(id to params) {
                require(catalog.errors.isEmpty()) { catalog.errors.joinToString("\n") }
                val view = requireNotNull(catalog.view(id)) { "ビュー「$id」がありません" }
                VirtualViews.requireParamNames(view, params.keys)
                val semantic = derived.semantic
                ReportRows.node(VirtualViews.resolveDetailed(view, semantic.ids, semantic.refs, semantic.graph,
                    { it.value }, ::tree, fieldAt = { document, path -> tree(document)?.let { schema(document)?.fieldAt(it, path) } }, params = params, schemaFor = ::schema).rows)
            }
            val model = if (def.input == null) stagedModel else runCatching {
                val place = SemanticTransform.TemplatePlace(stagedModel, null, emptyList())
                SemanticTransform.runAt(def.input, place, views = ::viewRows, places = mapOf(MODEL to place, ELEMENT to place), schemaModel = SchemaModels::resolve, schemaUses = SchemaUses::prepare, validate = validate, fieldIssues = fieldIssues).term?.let { input ->
                    if (def.stage == null) input else Stages.term(session, input, def.stage).let { staged ->
                        errors += staged.errors
                        staged.term.takeIf { staged.errors.isEmpty() }
                    }
                }
            }.getOrElse { errors += failures(def, ".input", it, libraries); null } ?: continue
            val modelPlace = SemanticTransform.TemplatePlace(model, null, emptyList())
            // 検査（checks）は、build と each の展開の前に 1 回だけ評価する。値は使わず、失敗すればこの定義は文書を作らない。
            // 検査は上から 1 つずつ評価し、失敗しても残りを評価して、失敗をすべて集める（$fail の文面は、検査をまたいでも同じ文面を 1 件にする）
            val failed = HashSet<String>()
            val checkErrors = def.checks?.let { checks ->
                (checks.build as Template.ListOf).items.flatMap { check ->
                    val failure = runCatching {
                        SemanticTransform.runAt(
                            checks.copy(build = check), modelPlace, views = ::viewRows, places = mapOf(MODEL to modelPlace, ELEMENT to modelPlace),
                            schemaModel = SchemaModels::resolve, schemaUses = SchemaUses::prepare, validate = validate, fieldIssues = fieldIssues,
                        )
                    }.exceptionOrNull() ?: return@flatMap emptyList()
                    failures(def, ".checks", failure, libraries).filter { failure !is TransformFailure || failed.add(it) }
                }
            }.orEmpty()
            if (checkErrors.isNotEmpty()) {
                errors += checkErrors
                continue
            }
            for ((index, element) in elementsOf(def, model, errors).withIndex()) {
                val (node, path) = element
                val term = runCatching {
                    SemanticTransform.runAt(
                        def.transform, SemanticTransform.TemplatePlace(node, null, path),
                        views = ::viewRows,
                        schemaModel = SchemaModels::resolve,
                        schemaUses = SchemaUses::prepare,
                        validate = validate,
                        fieldIssues = fieldIssues,
                        loop = mapOf("index" to index, "position" to index + 1),
                        places = mapOf(MODEL to modelPlace, ELEMENT to SemanticTransform.TemplatePlace(node, null, path)),
                    ).term
                }.getOrElse { errors += failures(def, "", it, libraries); null } ?: continue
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

    /**
     * 計画を適用した後の状態の検証（適用してよいかを決める。入口は、この結果のエラーの有無だけを見る）。
     * 作成・置き換える文書を重ね、削除する文書を除いて、変更セットの適用と同じ検証（[ChangeSetValidation]）を通す。
     * 削除する文書の中の指摘は出さない。残る文書が、削除する文書の ID や場所（file 型の値）を参照していれば、その文書の参照切れのエラーになる。
     *
     * 定義のエラーがある計画（[GenerationPlan.errors]）は適用しない（取引は空）。失敗した定義の既存の生成物は、作らなかった文書として
     * deleted に入るが、削除するわけではないので、削除する文書として検証に渡さない（渡すと、残る文書からの参照切れが大量に出て、
     * 原因の定義のエラーが埋もれる）。このときは、計画が作れた文書のうち、作成・置き換えるものだけを重ねて検証する（無ければ、指摘なし）。
     * 作れた文書には、成功した定義の出力のほかに、each の一部の要素だけが失敗した定義の、作れた要素の出力も入る（[GenerationPlan.outputs]）。
     */
    fun validate(session: WorkspaceSession, plan: GenerationPlan): Map<DocumentId, List<CheckIssue>> {
        val overlays = plan.outputs.filter { it.document in plan.created || it.document in plan.updated }
            .associate { it.document to DefaultYamlCodec.parse(it.document, it.text) }
        val removed = if (plan.errors.isEmpty()) plan.deleted.toSet() else emptySet()
        if (overlays.isEmpty() && removed.isEmpty()) return emptyMap()
        return ChangeSetValidation.validate(session, overlays, includeAffected = true, removed = removed)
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
