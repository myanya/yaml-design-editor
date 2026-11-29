package dev.toros.yde.workspace

import dev.toros.yde.semantic.RefactorDocument
import dev.toros.yde.semantic.RefactoringPlan
import dev.toros.yde.semantic.RefactoringRequest
import dev.toros.yde.semantic.SchemaSemantics
import dev.toros.yde.semantic.SemanticDeclarations
import dev.toros.yde.semantic.SemanticDelta
import dev.toros.yde.semantic.SemanticAutoValues
import dev.toros.yde.semantic.SemanticRefactor
import dev.toros.yde.workspace.layout.WorkspaceLayout
import dev.toros.yde.yaml.edit.EditBatch
import dev.toros.yde.yaml.edit.YamlEdit
import dev.toros.yde.yaml.edit.YamlOperation
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YDocument
import dev.toros.yde.yaml.model.deepCopy
import dev.toros.yde.yaml.validate.Severity
import dev.toros.yde.yaml.validate.StructuralIssue
import dev.toros.yde.yaml.DefaultYamlCodec
import java.time.Instant
import java.time.LocalDateTime

/**
 * ワークスペースのworking状態とトランザクション（3層コア移行 Phase 8・WS-004。計画書§4.3）。
 * - `apply` は working snapshot だけを更新し、ファイルへの書込は `save` だけが行う（ADR-0005。D-01）
 * - 変更は「対象文書の deep copy → 適用 → 検証 → 交換」（copy-on-write。ADR-0003）。
 *   途中失敗・検証拒否は候補を捨てるだけで、working 状態に触れない
 * - Undo/Redo・dirty・履歴はこのクラスだけが所有する（ADR-0006。D-07）。
 *   dirty 判定は保存済みテキストと現在の dump 結果の比較（ADR-0007）
 * - バージョンは単一の連番。apply / undo / redo / reload のたびに +1（ADR-0007）
 * v1 の既知の未対応: MoveDocument（参照更新＝DocMove の移行と併せて後続）・外部変更の検出（watch）。
 */

/** ワークスペースへの操作1件。 */
sealed interface WorkspaceOperation {
    /** 1文書への型付き編集（先頭ドキュメントが対象。R8-05）。 */
    data class EditDocument(val documentId: DocumentId, val operations: List<YamlOperation>) : WorkspaceOperation

    /**
     * 文書の新規作成。persistedText は undo（削除の巻き戻し）専用で、
     * 新規作成では null のまま使う（保存済みリンクの復元に使う内部情報）。
     */
    data class CreateDocument(
        val documentId: DocumentId,
        val document: YDocument,
        val persistedText: String? = null,
    ) : WorkspaceOperation

    /** 文書の削除（ストアからの削除は save 時。それまでは削除予約）。 */
    data class DeleteDocument(val documentId: DocumentId) : WorkspaceOperation

    /**
     * 文書全体の置換（全ドキュメント列。逆操作は旧内容の ReplaceDocument）。
     * 承認済みエージェント変更の適用（A-2b）・インポートなど、文書単位で取り込むトランザクションが使う。
     */
    data class ReplaceDocument(val documentId: DocumentId, val document: YDocument) : WorkspaceOperation

    /**
     * 文書の移動。スキーマ割当・台帳判定は移動先で再評価する。
     * ストア上は save 時に「新パスへ書き、旧パスを削除」する（参照の書き換えは Phase 9 の DocMove 系）。
     * toPersistedText は undo（移動の巻き戻し）専用で、保存済みリンクの復元に使う内部情報。
     */
    data class MoveDocument(
        val from: DocumentId,
        val to: DocumentId,
        val toPersistedText: String? = null,
    ) : WorkspaceOperation
}

/** 変更の意図（履歴・表示用の1行）。 */
data class ChangeIntent(val description: String = "")

/** 複数文書にまたがる原子的な変更。baseVersion が現在の version と一致するときだけ適用される。 */
data class WorkspaceTransaction(
    val baseVersion: Long,
    val intent: ChangeIntent,
    val operations: List<WorkspaceOperation>,
)

/** 意味のある変更履歴の1件（計画書§5）。保存は履歴項目ではない。 */
data class ChangeRecord(
    val id: Long,
    val intent: ChangeIntent,
    val beforeVersion: Long,
    val afterVersion: Long,
    val forward: WorkspaceTransaction,
    val inverse: WorkspaceTransaction,
    val occurredAt: Instant,
)

/** apply / undo / redo の結果。 */
data class TransactionResult(
    val ok: Boolean,
    val message: String? = null,
    val version: Long,
    /** baseVersion 不一致による拒否か（CLI の exit code 4 の型付き判定。計画書 Phase 10）。 */
    val staleBase: Boolean = false,
    val externalConflict: Boolean = false,
)

/** 保存時に自動で入る値を当てた結果: トランザクションの結果と、文書ごとに入れた値の計画（空＝何も入れなかった）。 */
data class AutoValuesApplied(
    val result: TransactionResult,
    val plans: Map<DocumentId, SemanticAutoValues.Plan>,
) {
    val isEmpty: Boolean get() = plans.isEmpty()
}

/** save の結果。一部失敗時も成功済みを明示する（計画書 Phase 8 保存の安全性）。 */
data class SaveResult(
    val written: List<DocumentId>,
    val deleted: List<DocumentId>,
    val failures: Map<DocumentId, String>,
    val conflicts: Set<DocumentId> = emptySet(),
) {
    val ok: Boolean get() = failures.isEmpty()
}

class WorkspaceSession private constructor(
    private val store: DocumentStore,
    /**
     * 増分導出を使うか（Phase 11・PF-002）。false で全トランザクションが全再構築になる
     * （性能最適化を無効化しても正しく動くことの保証。計画書 Phase 11 完了条件）。
     */
    private val incrementalDerive: Boolean,
    /** 組込スキーマの注入口（C-2。メタスキーマ等。reload・スキーマ再構築でも維持される）。 */
    private var builtins: List<WorkspaceSchema>,
    /** 入口が登録したビューの種類（chart など。ADR-0014）。ビュー定義を読む所（改名の影響）が使う。 */
    internal val viewKinds: List<ViewKind>,
    /** 読み込み済みの状態（fork 用）。null なら、ストアから読み込む。 */
    seed: Seed?,
    /** 時刻は注入し、テストで固定する（計画書§5）。 */
    private val clock: () -> Instant,
) {
    /** ストアから読み込んで開く。時刻は注入し、テストで固定する（末尾引数を維持＝既存の末尾ラムダ呼び出し互換）。 */
    constructor(
        store: DocumentStore,
        incrementalDerive: Boolean = true,
        builtins: List<WorkspaceSchema> = emptyList(),
        viewKinds: List<ViewKind> = emptyList(),
        sourceTexts: Map<DocumentId, String>? = null,
        clock: () -> Instant = { Instant.now() },
    ) : this(store, incrementalDerive, builtins, viewKinds, sourceTexts?.let {
        val loaded = WorkspaceReader.load(store, builtins = builtins, sourceTexts = it)
        Seed(loaded, loaded.storeTexts, emptyMap())
    }, clock)

    /** fork が渡す、読み込み済みの状態（読み取り専用の写し）。dumps は書き出しの覚え（木の同一性で確かめるので、未保存を含む写しにも渡せる）。 */
    private class Seed(val loaded: LoadedWorkspace, val storeTexts: Map<DocumentId, String>, val dumps: Map<DocumentId, Pair<YDocument, String>>)

    var layout: WorkspaceLayout
        private set

    /** ファイル（YAML 以外も）があるか（file 型の値の存在の検査。ストアに聞く）。 */
    fun fileExists(path: String): Boolean = store.exists(path)

    /** スキーマ束（スキーマ文書の変更を含むトランザクションで再構築される。WS-006）。 */
    var schemas: List<WorkspaceSchema>
        private set

    /** スキーマ文書のパース失敗（再構築のたびに更新）。 */
    var schemaErrors: List<String>
        private set

    /** 関係レジストリの集約（関係・エンティティ型・強制スイッチ。スキーマの再構築のたびに更新）。 */
    var declarations: SemanticDeclarations
        private set

    private var workingDocuments: MutableMap<DocumentId, WorkspaceDocument>

    /** 読取・保存時点のストア生テキスト（外部変更検出用。dirty 判定＝persistedText とは別の基準）。 */
    private val storeTexts = mutableMapOf<DocumentId, String>()

    /**
     * 未保存の判定の覚え: 文書 → （書き出した木, その書き出し）。working の木は差し替えでだけ変わる（ADR-0003 の copy-on-write。
     * 増分導出も同一性で入れ替わりを見る）ので、同じ木なら書き出しも同じ。状態の通知のたびに全文書を書き出していたのを、
     * 入れ替わった文書だけにする。覚えは文書ごとに 1 つなので、文書の数より増えない。所有スレッド以外（fork を作る IO）からも読む。
     */
    private val dumps = java.util.concurrent.ConcurrentHashMap<DocumentId, Pair<YDocument, String>>()

    private fun dumpOf(id: DocumentId, document: YDocument): String {
        dumps[id]?.let { (tree, text) -> if (tree === document) return text }
        return DefaultYamlCodec.dump(document).also { dumps[id] = document to it }
    }

    /** 削除予約（apply 済み・save でストアから消す）。 */
    private val pendingDeletes = mutableSetOf<DocumentId>()

    var version: Long = 0
        private set

    var derived: WorkspaceDerivedState
        private set

    private val undoStack = ArrayDeque<ChangeRecord>()
    private val redoStack = ArrayDeque<ChangeRecord>()
    /** 採用した外部版と両立しない履歴。記録を消さず、対象の一手全体を拒否する。 */
    private val invalidatedHistory = mutableMapOf<Long, Set<DocumentId>>()
    val historySize: Int get() = undoStack.size + redoStack.size
    private var recordCounter = 0L
    private val fileArrangements = mutableMapOf<Long, FileArrangementJournal>()
    fun fileArrangement(recordId: Long): FileArrangementPlan? = fileArrangements[recordId]?.plan

    /** 一般ファイルも含む移動は明示的に適用＋保存する。通常の apply は従来どおりメモリだけ。 */
    fun applyFileArrangement(plan: FileArrangementPlan): TransactionResult {
        if (plan.transaction.baseVersion != version) return TransactionResult(false, "計画が古いため再確認してください", version, true)
        val journal = FileArrangementJournal(plan)
        return withFileRollback {
            val applied = apply(plan.transaction)
            require(applied.ok) { applied.message ?: "適用できません" }
            journal.run(false) { expected ->
                expected.forEach { (id, text) -> acknowledgeStoreText(id, text) }
                val saved = save(plan.documentIds, force = true)
                require(saved.ok) { saved.failures.toString() }
                refreshArrangementLayout(plan.root)
            }
            fileArrangements[undoStack.last().id] = journal
            applied
        }
    }

    private fun fileHistoryStep(record: ChangeRecord, journal: FileArrangementJournal, undo: Boolean): TransactionResult = withFileRollback {
        val tx = if (undo) record.inverse else record.forward
        val result = applyOperations(tx.operations, requireValid = false) { }
        require(result.ok) { result.message ?: "履歴を適用できません" }
        journal.run(undo) { expected ->
            expected.forEach { (id, text) -> acknowledgeStoreText(id, text) }
            val saved = save(journal.plan.documentIds, force = true)
            require(saved.ok) { saved.failures.toString() }
            refreshArrangementLayout(journal.plan.root)
        }
        result
    }

    /** 保存失敗でも、メモリ・履歴とディスクの復元が対応するようにする。 */
    private fun withFileRollback(action: () -> TransactionResult): TransactionResult {
        val documents = LinkedHashMap(workingDocuments)
        val texts = storeTexts.toMap()
        val deletes = pendingDeletes.toSet()
        val oldSchemas = schemas; val oldDeclarations = declarations; val oldErrors = schemaErrors
        val oldDerived = derived; val oldVersion = version; val oldLayout = layout
        val undo = undoStack.toList(); val redo = redoStack.toList()
        return try { action() } catch (e: Exception) {
            workingDocuments = documents
            storeTexts.clear(); storeTexts.putAll(texts)
            pendingDeletes.clear(); pendingDeletes.addAll(deletes)
            schemas = oldSchemas; declarations = oldDeclarations; schemaErrors = oldErrors
            derived = oldDerived; version = oldVersion; layout = oldLayout
            undoStack.clear(); undoStack.addAll(undo); redoStack.clear(); redoStack.addAll(redo)
            TransactionResult(false, e.message ?: "ファイル操作に失敗しました", version)
        }
    }

    private fun refreshArrangementLayout(root: java.nio.file.Path) {
        val next = WorkspaceLayout.of(root)
        if (next == layout) return
        layout = next
        workingDocuments = workingDocuments.mapValues { (id, d) ->
            d.copy(inLedger = layout.inLedger(id.value), schemaId = WorkspaceReader.assignSchemaId(id.value, d.document, schemas, layout))
        }.toMutableMap()
        derived = WorkspaceReader.derive(workingDocuments, schemas, declarations, layout, version)
    }

    // 編集記録の合体（UX-11 のセッション版。RA-06）: 直前の記録と同じキー・時間窓内なら記録を置き換える
    private var lastCoalesceKey: Any? = null
    private var lastCoalesceDoc: DocumentId? = null
    private var lastCoalesceAtMillis: Long = 0L
    private var lastCoalesceRecordId: Long = -1L

    private companion object {
        /** 連続入力を1記録へ合体する時間窓（ms。EditBuffer.COALESCE_WINDOW_MS と同値）。 */
        const val COALESCE_WINDOW_MS = 1000L

    }

    /** 合体の連鎖を断ち切る（Undo/Redo・取り込み・適用など、編集の連続性が切れる操作で呼ぶ）。 */
    private fun resetCoalesce() {
        lastCoalesceKey = null
        lastCoalesceDoc = null
        lastCoalesceRecordId = -1L
    }

    /** 連続入力のまとまりを閉じる。画面移動などに使い、内容・履歴・Redo・dirty は変更しない。 */
    fun endEditGroup() = resetCoalesce()

    init {
        val loaded = seed?.loaded ?: WorkspaceReader.load(store, version = 0, builtins = builtins)
        layout = loaded.layout
        schemas = loaded.schemas
        schemaErrors = loaded.schemaErrors
        declarations = loaded.declarations
        workingDocuments = LinkedHashMap(loaded.snapshot.documents)
        version = loaded.snapshot.version
        derived = loaded.derived
        storeTexts.putAll(seed?.storeTexts ?: loaded.storeTexts)
        // 読み込んだままの文書は、保存基準と同じ木なので書き出しを覚えなくても未保存でないと分かる（WorkspaceDocument.matchesPersisted）
        seed?.dumps?.let(dumps::putAll)
    }

    /**
     * このセッションの、保存済みの状態から、別のセッションを起こす（ストアを読み直さない・パースし直さない）。
     * アプリが、ディスクを映すセッションと編集用のセッションの2つを開くときに、同じワークスペースを2回読まないために使う
     * （P27 段D の D-d・D-e）。履歴は引き継がない。文書の中身（YNode）は初めは同じものを指すが、セッションは、変更のたびに
     * 対象を写してから書き換える（ADR-0003）ので、片方の編集がもう片方へ漏れることはない。
     * 未保存の変更を持つセッションからは起こせない（保存済みの状態と食い違うため）。
     */
    fun fork(): WorkspaceSession {
        require(dirtyDocuments().isEmpty() && pendingDeletes.isEmpty()) { "未保存の変更を持つセッションからは fork できません" }
        val loaded = LoadedWorkspace(
            layout = layout, schemas = schemas, declarations = declarations, schemaErrors = schemaErrors,
            parseErrors = emptyMap(), snapshot = WorkspaceSnapshot(version, workingDocuments.toMap()), derived = derived,
        )
        return WorkspaceSession(store, incrementalDerive, builtins, viewKinds, Seed(loaded, storeTexts.toMap(), HashMap(dumps)), clock)
    }

    /**
     * ファイル操作専用の独立した作業。元のセッションを IO へ渡さず、履歴を含む結果を所有スレッドで採用する。
     * prepare から finish までは所有側が更新を止める。読み取りは元の確定済み状態を使える。
     * 通常の fork と違い、未保存状態と履歴も保持する。一般の編集セッション作成には使わない。
     */
    class PendingFileOperation internal constructor(
        private val executeAction: () -> TransactionResult,
        private val finishAction: (TransactionResult) -> TransactionResult,
    ) {
        private var started = false
        private var finished = false
        private var result: TransactionResult? = null
        fun execute() {
            check(!started) { "ファイル操作は実行済みです" }
            started = true
            result = executeAction()
        }
        fun finish(): TransactionResult {
            check(!finished) { "ファイル操作は反映済みです" }
            val completed = checkNotNull(result) { "ファイル操作が完了していません" }
            finished = true
            return finishAction(completed)
        }
    }

    fun prepareFileArrangement(plan: FileArrangementPlan): PendingFileOperation =
        prepareFileOperation { it.applyFileArrangement(plan) }

    fun prepareFileHistory(undo: Boolean): PendingFileOperation =
        prepareFileOperation { if (undo) it.undo() else it.redo() }

    /** 背景の配置計画が読む独立した状態。履歴のない fork と違い未保存の本文も読めるが、原本へ採用しない。 */
    fun snapshotForFilePlanning(): WorkspaceSession {
        val loaded = LoadedWorkspace(
            layout = layout, schemas = schemas, declarations = declarations, schemaErrors = schemaErrors,
            parseErrors = emptyMap(), snapshot = WorkspaceSnapshot(version, workingDocuments.toMap()), derived = derived,
        )
        return WorkspaceSession(store, incrementalDerive, builtins, viewKinds, Seed(loaded, storeTexts.toMap(), HashMap(dumps)), clock)
    }

    private fun prepareFileOperation(action: (WorkspaceSession) -> TransactionResult): PendingFileOperation {
        val baseVersion = version
        val baseTexts = storeTexts.toMap()
        val loaded = LoadedWorkspace(
            layout = layout, schemas = schemas, declarations = declarations, schemaErrors = schemaErrors,
            parseErrors = emptyMap(), snapshot = WorkspaceSnapshot(version, workingDocuments.toMap()), derived = derived,
        )
        val work = WorkspaceSession(store, incrementalDerive, builtins, viewKinds, Seed(loaded, baseTexts, HashMap(dumps)), clock)
        work.copyMutableStateFrom(this)
        return PendingFileOperation(
            executeAction = { action(work) },
            finishAction = { result ->
                check(version == baseVersion && storeTexts == baseTexts) { "ファイル操作中に編集状態が変わりました" }
                if (result.ok) copyMutableStateFrom(work)
                result
            },
        )
    }

    private fun copyMutableStateFrom(other: WorkspaceSession) {
        workingDocuments = LinkedHashMap(other.workingDocuments)
        storeTexts.clear(); storeTexts.putAll(other.storeTexts)
        pendingDeletes.clear(); pendingDeletes.addAll(other.pendingDeletes)
        layout = other.layout; schemas = other.schemas; schemaErrors = other.schemaErrors
        declarations = other.declarations; builtins = other.builtins; derived = other.derived; version = other.version
        undoStack.clear(); undoStack.addAll(other.undoStack)
        redoStack.clear(); redoStack.addAll(other.redoStack)
        invalidatedHistory.clear(); invalidatedHistory.putAll(other.invalidatedHistory)
        fileArrangements.clear(); other.fileArrangements.forEach { (id, journal) -> fileArrangements[id] = journal.copyForWork() }
        recordCounter = other.recordCounter
        lastCoalesceKey = other.lastCoalesceKey; lastCoalesceDoc = other.lastCoalesceDoc
        lastCoalesceAtMillis = other.lastCoalesceAtMillis; lastCoalesceRecordId = other.lastCoalesceRecordId
    }

    /**
     * 読み込み済みのディスク版を取り込み、未保存文書と下書きは保存基準ごと保持する。
     * 採用した外部版と衝突する履歴は無効化し、構成を継承できない場合は全体を拒否する。
     * 候補の導出が成功するまで現在値・保存基準・履歴を変更せず、ストアへの書込も行わない。
     */
    fun refreshFrom(disk: WorkspaceSession, protectedDocuments: Set<DocumentId> = emptySet()): TransactionResult = try {
        require(disk.dirtyDocuments().isEmpty() && disk.pendingDeletes.isEmpty()) { "再読込元に未保存の変更があります" }
        val changed = (storeTexts.keys + disk.storeTexts.keys).filter { storeTexts[it] != disk.storeTexts[it] }.toSet()
        val protected = dirtyDocuments().toSet() + pendingDeletes + protectedDocuments
        val historyDocuments = (undoStack + redoStack).flatMap(::historyDocuments).toSet()
        val conflicts = changed.intersect(protected)
        val imported = changed - protected
        val definitionsChanged = layout != disk.layout || changed.any {
            touchesSchemas(it.value) || disk.touchesSchemas(it.value) ||
                (layout.configDir != null && it.value.startsWith("${layout.configDir}/")) ||
                (disk.layout.configDir != null && it.value.startsWith("${disk.layout.configDir}/"))
        }
        val excluded = (protected + historyDocuments).filter { !disk.acceptsDocument(it) && acceptsDocument(it) }
        require(excluded.isEmpty()) {
            "新しい構成では編集・履歴の対象を扱えないため再読込を中止しました: ${excluded.joinToString { it.value }}"
        }
        if (definitionsChanged) {
            require(disk.schemaErrors.isEmpty()) { "スキーマに読込エラーがあるため再読込を中止しました: ${disk.schemaErrors.joinToString("・")}" }
            val config = DocumentId("${WorkspaceLayout.CONFIG_DIR}/${WorkspaceLayout.CONFIG_FILE}")
            if (config in changed) disk.storeTexts[config]?.let { DefaultYamlCodec.parse(config, it) }
        }
        if (changed.isEmpty() && !definitionsChanged) {
            resetCoalesce()
            TransactionResult(true, null, version)
        } else {
            val candidate = LinkedHashMap(workingDocuments)
            candidate.keys.filterNot(disk::acceptsDocument).forEach(candidate::remove)
            imported.forEach { id ->
                val document = disk.workingDocuments[id]
                if (document == null) candidate.remove(id) else candidate[id] = document
            }
            disk.workingDocuments.forEach { (id, doc) ->
                if (id !in candidate && id !in protected && !acceptsDocument(id)) candidate[id] = doc
            }
            val nextLayout = disk.layout
            val built = if (definitionsChanged) WorkspaceReader.buildSchemas(
                candidate.filterKeys { nextLayout.zoneOf(it.value) == WorkspaceLayout.Zone.SCHEMAS }
                    .map { (id, doc) -> id to DefaultYamlCodec.dump(doc.document) }.sortedBy { it.first.value },
                disk.builtins, candidate.map { (id, doc) -> id to doc.document }, nextLayout,
            ) else null
            require(built == null || built.errors.isEmpty()) {
                "編集中の定義と新しい構成を組み合わせられないため再読込を中止しました: ${built?.errors?.joinToString("・")}"
            }
            val nextSchemas = built?.schemas ?: schemas
            val nextDeclarations = built?.declarations ?: declarations
            if (definitionsChanged) candidate.replaceAll { id, doc -> doc.copy(
                schemaId = WorkspaceReader.assignSchemaId(id.value, doc.document, nextSchemas, nextLayout),
                inLedger = nextLayout.inLedger(id.value),
            ) }
            val nextDerived = if (incrementalDerive && !definitionsChanged) {
                // 構成と定義が同じなら、入れ替わった文書だけを導出し直す（取り込むのは外部で保存された数件が多い）
                val touched = candidate.filter { (id, doc) -> workingDocuments[id] !== doc }.keys
                deriveIncremental(candidate, touched, workingDocuments.keys - candidate.keys, version + 1)
            } else WorkspaceReader.derive(candidate, nextSchemas, nextDeclarations, nextLayout, version + 1)
            workingDocuments = candidate
            schemas = nextSchemas
            declarations = nextDeclarations
            layout = nextLayout
            if (definitionsChanged) { schemaErrors = built!!.errors; builtins = disk.builtins }
            invalidateHistory(imported)
            imported.forEach { id -> acknowledgeStoreText(id, disk.storeTexts[id]) }
            derived = nextDerived
            version += 1
            resetCoalesce()
            val notices = listOfNotNull(
                conflicts.takeIf { it.isNotEmpty() }?.let { "未保存の競合を保持: ${it.sortedBy { id -> id.value }.joinToString { id -> id.value }}" },
                imported.intersect(historyDocuments).takeIf { it.isNotEmpty() }?.let {
                    "外部版を取り込んだため以前の履歴は適用できません: ${it.sortedBy { id -> id.value }.joinToString { id -> id.value }}"
                },
            )
            TransactionResult(true, notices.takeIf { it.isNotEmpty() }?.joinToString(" ／ "), version,
                externalConflict = conflicts.isNotEmpty())
        }
    } catch (e: Exception) {
        TransactionResult(false, e.message ?: "再読込に失敗しました", version)
    }

    /** working snapshot（読み取り専用ビュー）。 */
    val snapshot: WorkspaceSnapshot get() = WorkspaceSnapshot(version, workingDocuments.toMap())

    /** 文書としてセッションに載っているか（snapshot の全コピーを避ける軽量版。編集ごとの直結＝RA-05 が使う）。 */
    fun hasDocument(id: DocumentId): Boolean = id in workingDocuments

    /** 現在の文書を画面・読み出し用にコピーする。可変の木を履歴や working と共有しない。 */
    fun copyDocument(id: DocumentId): YDocument? = workingDocuments[id]?.document?.let { document ->
        document.copy(documents = document.documents.map { it.deepCopy() })
    }

    /** ストアにいま保存されている内容（無ければ null）。変更セットの適用が、競合の判定と、操作を当てる元の内容に使う。 */
    fun storedText(id: DocumentId): String? = store.read(id)?.text

    /** 読み込み済みの生テキスト。再読込候補を画面へ反映する際にストアを読み直さない。 */
    fun expectedStoreText(id: DocumentId): String? = storeTexts[id]

    /** 背景で外部変更を照合するための原文の写し。可変の文書やセッションを渡さない。 */
    fun storeBaseline(): Map<DocumentId, String> = storeTexts.toMap()

    /** 操作の前提。実行記録の増加では計画を失効させない。 */
    fun storedState(): Map<DocumentId, String> = storeTexts.filterKeys { layout.zoneOf(it.value) != WorkspaceLayout.Zone.RUNS }

    /** 監視の通知前でも、本文と一覧の変化を確認する。 */
    fun readStoreState(): Map<DocumentId, String> = store.list().map { it.id }
        .filter { layout.zoneOf(it.value) != WorkspaceLayout.Zone.RUNS }
        .associateWith { requireNotNull(store.read(it)) { "読込中に文書が消えました: ${it.value}" }.text }

    /** 外部確定は新しい Undo を作らない。前提を広く変える更新は全ての古い一手を止める。 */
    fun invalidateExternalHistory(ids: Set<DocumentId>) {
        if (ids.any { layout.isReserved(it.value) && layout.zoneOf(it.value) != WorkspaceLayout.Zone.RUNS }) {
            (undoStack + redoStack).forEach { invalidatedHistory[it.id] = invalidatedHistory[it.id].orEmpty() + ids }
        } else invalidateHistory(ids)
        resetCoalesce()
    }

    /** 保存直前の検査。dirty や履歴、保存済みの意味内容は変えない。 */
    fun checkSave(id: DocumentId) = store.checkUnchanged(id, storeTexts[id])

    /** 利用者が上書きを許可したディスク版だけを次回保存の比較基準にする。 */
    fun acknowledgeStoreText(id: DocumentId, text: String?) {
        if (text == null) storeTexts.remove(id) else storeTexts[id] = text
    }

    /** 明示的に選んだディスク版を取り込む。Undo/Redo は保持する。 */
    fun acceptStoreText(id: DocumentId, text: String?) {
        val candidate = LinkedHashMap(workingDocuments)
        val parsed = text?.let { runCatching { DefaultYamlCodec.parse(id, it) }.getOrNull() }
        if (parsed == null) candidate.remove(id)
        else candidate[id] = WorkspaceDocument.loaded(parsed,
            WorkspaceReader.assignSchemaId(id.value, parsed, schemas, layout), layout.inLedger(id.value))
        commitCandidate(candidate, touched = if (parsed != null) setOf(id) else emptySet(),
            removed = if (parsed == null) setOf(id) else emptySet(), schemaTouched = touchesSchemas(id.value))
        acknowledgeStoreText(id, text)
        pendingDeletes.remove(id)
        resetCoalesce()
        invalidateHistory(setOf(id))
    }

    private fun historyDocuments(record: ChangeRecord): Set<DocumentId> =
        (record.forward.operations + record.inverse.operations).flatMap { op -> when (op) {
            is WorkspaceOperation.EditDocument -> listOf(op.documentId)
            is WorkspaceOperation.CreateDocument -> listOf(op.documentId)
            is WorkspaceOperation.ReplaceDocument -> listOf(op.documentId)
            is WorkspaceOperation.DeleteDocument -> listOf(op.documentId)
            is WorkspaceOperation.MoveDocument -> listOf(op.from, op.to)
        } }.toSet()

    private fun invalidateHistory(ids: Set<DocumentId>) {
        (undoStack + redoStack).forEach { record ->
            val affected = historyDocuments(record).intersect(ids)
            if (affected.isNotEmpty()) invalidatedHistory[record.id] = invalidatedHistory[record.id].orEmpty() + affected
        }
    }

    /** 確認前と適用直前の両方で使用する。未監視の外部変更も、生テキストで検出する。 */
    fun checkHistory(undoing: Boolean): TransactionResult = try {
        val record = (if (undoing) undoStack.lastOrNull() else redoStack.lastOrNull())
        if (record == null) TransactionResult(false, "対象の履歴がありません", version)
        else {
            val conflicts = invalidatedHistory[record.id].orEmpty() + historyDocuments(record).filter {
                store.read(it)?.text != storeTexts[it]
            }
            if (conflicts.isEmpty()) TransactionResult(true, null, version)
            else TransactionResult(false,
                "外部変更と競合するため、この履歴全体を適用できません: ${conflicts.sortedBy { it.value }.joinToString { it.value }}" +
                    "（未保存の競合はディスク版の採用か上書き許可で解決できます。採用済み外部版と衝突する古い履歴は戻せません）",
                version, externalConflict = true)
        }
    } catch (e: Exception) { TransactionResult(false, "履歴の競合確認に失敗しました: ${e.message}", version) }

    /** ストアにいま保存されている YAML 文書の一覧（パースできない文書も含む。定義文書の言及の走査などが使う）。 */
    fun storedDocuments(): List<DocumentId> = store.list().map { it.id }

    /** 変更履歴（古い順）。 */
    val history: List<ChangeRecord> get() = undoStack.toList()

    fun canUndo(): Boolean = undoStack.isNotEmpty()
    fun canRedo(): Boolean = redoStack.isNotEmpty()

    /** 次に undo される記録（あれば）。UIが影響文書を先に把握してツリーを追随させるために使う（RA-06）。 */
    fun peekUndo(): ChangeRecord? = undoStack.lastOrNull()

    /** 次に redo される記録（あれば）。 */
    fun peekRedo(): ChangeRecord? = redoStack.lastOrNull()

    /** dirty か（保存済みテキストと現在の dump 結果の比較。ADR-0007）。 */
    fun isDirty(id: DocumentId): Boolean {
        val d = workingDocuments[id] ?: return false
        // 保存基準を書き出した元の木のままなら、書き出して比べるまでもない（開いただけの文書を書き出さない）
        if (d.matchesPersisted) return false
        return d.persistedText != dumpOf(id, d.document)
    }

    /** dirty な文書と削除予約の一覧。 */
    fun dirtyDocuments(): Set<DocumentId> =
        workingDocuments.keys.filterTo(linkedSetOf()) { isDirty(it) } + pendingDeletes

    /**
     * トランザクションを適用する（working snapshot のみ更新。ストアには書かない）。
     * requireValid = true のときは、候補の検証で structural / semantic の ERROR があれば適用しない。
     */
    fun apply(tx: WorkspaceTransaction, requireValid: Boolean = false): TransactionResult {
        resetCoalesce()
        if (tx.baseVersion != version) {
            return TransactionResult(
                false, "baseVersion が古いため適用できません（現在 $version・指定 ${tx.baseVersion}）", version, staleBase = true,
            )
        }
        return applyOperations(tx.operations, requireValid) { inverseOps ->
            val record = ChangeRecord(
                id = ++recordCounter,
                intent = tx.intent,
                beforeVersion = version - 1,
                afterVersion = version,
                forward = tx,
                inverse = WorkspaceTransaction(version, tx.intent, inverseOps),
                occurredAt = clock(),
            )
            undoStack.addLast(record)
            redoStack.clear()
        }
    }

    /** 1手戻す（履歴の逆トランザクションを適用する）。 */
    fun undo(): TransactionResult {
        val checked = checkHistory(true)
        if (!checked.ok) return checked
        resetCoalesce()
        val record = undoStack.removeLastOrNull()
            ?: return TransactionResult(false, "戻す変更がありません", version)
        val result = fileArrangements[record.id]?.let { fileHistoryStep(record, it, undo = true) }
            ?: applyOperations(record.inverse.operations, requireValid = false) { }
        if (result.ok) redoStack.addLast(record) else undoStack.addLast(record)
        return result
    }

    /** 1手進める（forward トランザクションを再適用する）。 */
    fun redo(): TransactionResult {
        val checked = checkHistory(false)
        if (!checked.ok) return checked
        resetCoalesce()
        val record = redoStack.removeLastOrNull()
            ?: return TransactionResult(false, "やり直す変更がありません", version)
        val result = fileArrangements[record.id]?.let { fileHistoryStep(record, it, undo = false) }
            ?: applyOperations(record.forward.operations, requireValid = false) { }
        if (result.ok) undoStack.addLast(record) else redoStack.addLast(record)
        return result
    }

    /**
     * dirty な文書と削除予約をストアへ書く。履歴・version には触れない（保存は履歴項目ではない。§5）。
     * selection を渡すとその文書だけ保存する。
     */
    fun save(selection: Set<DocumentId>? = null, force: Boolean = false): SaveResult {
        // 保存の成否にかかわらず、保存操作の前後の入力を別の Undo にする。
        endEditGroup()
        val written = mutableListOf<DocumentId>()
        val deleted = mutableListOf<DocumentId>()
        val failures = linkedMapOf<DocumentId, String>()
        val conflicts = linkedSetOf<DocumentId>()
        for (id in pendingDeletes.toList()) {
            if (selection != null && id !in selection) continue
            runCatching { checkSave(id); if (storeTexts[id] != null) store.delete(id) }
                .onSuccess {
                    pendingDeletes.remove(id)
                    storeTexts.remove(id)
                    deleted += id
                }
                .onFailure { failures[id] = it.message ?: it.toString(); if (it is StoreConflictException) conflicts += id }
        }
        for ((id, d) in workingDocuments) {
            if (selection != null && id !in selection) continue
            if (!force && d.matchesPersisted) continue
            val text = dumpOf(id, d.document)
            if (!force && text == d.persistedText) continue
            runCatching { checkSave(id); store.write(id, text) }
                .onSuccess {
                    workingDocuments[id] = d.withPersistedText(text, ofDocument = true)
                    storeTexts[id] = text
                    written += id
                }
                .onFailure { failures[id] = it.message ?: it.toString(); if (it is StoreConflictException) conflicts += id }
        }
        return SaveResult(written, deleted, failures, conflicts)
    }

    // ---------------------------------------------------------------- リファクタリング（Phase 9: plan は semantic-core・apply はここ）

    /** スキーマの意味束（リファクタリング計画などカーネルAPIの入力。再構築に追随するため都度組む）。 */
    private fun schemaSemantics(): Map<String, SchemaSemantics> =
        schemas.associate {
            it.id to SchemaSemantics(
                id = it.id,
                tree = it.tree,
                entities = it.entities,
                source = if (it.isTemplate) null else it.source,
                kind = it.kind,
            )
        }

    /** リファクタリング対象の文書一覧（スキーマ割当済みの working 文書）。 */
    private fun refactorDocuments(): List<RefactorDocument> =
        workingDocuments.mapNotNull { (id, d) ->
            d.document.documents.firstOrNull()?.let { RefactorDocument(id, d.schemaId, it) }
        }

    /**
     * リファクタリング計画を生成する（workspace は変化しない）。
     * 計画の sourceVersion は現在の version で、適用（applyRefactoring）時に古い計画は拒否される。
     * ワークスペースの定義文書を見て決まる分（フィールドの改名へのビュー定義の追随・言及の警告・ビュー定義の対象から外れる警告）も、
     * ここで計画に含める（RefactoringImpact。P27 段D の D-c・意図的差分 D-36）——どの入口でも同じ計画になる。
     */
    fun planRefactoring(request: RefactoringRequest): RefactoringPlan {
        // 文書移動の前提検査と、スキーマ適用の変化警告（DocMove.plan と同じ内容）は working 状態を知るここで行う
        if (request is RefactoringRequest.MoveDocument) {
            require(request.from in workingDocuments) { "ファイルが存在しません: ${request.from.value}" }
            require(request.to !in workingDocuments) { "移動先に同名のファイルが存在します: ${request.to.value}" }
            val plan = SemanticRefactor.plan(derived.semantic, schemaSemantics(), request) { id ->
                workingDocuments[id]?.document?.documents?.firstOrNull()
            }
            val moved = workingDocuments[request.from]?.document?.documents?.firstOrNull()
            // 文書への割り当てと同じ規則（移動の前後で、割り当てが変わるかを見る）
            val oldSchema = WorkspaceReader.assignSchema(request.from.value, schemas, layout) { moved }
            val newSchema = WorkspaceReader.assignSchema(request.to.value, schemas, layout) { moved }
            val warning = if (oldSchema?.id != newSchema?.id) {
                listOf("スキーマの適用が変わります: ${oldSchema?.id ?: "（なし）"} → ${newSchema?.id ?: "（なし）"}")
            } else emptyList()
            // ビュー定義が、このファイルを対象にしなくなる警告
            val viewWarnings = RefactoringImpact.moveWarnings(this, request.from.value, request.to.value)
            return plan.copy(warnings = plan.warnings + warning + viewWarnings)
        }
        val plan = SemanticRefactor.plan(derived.semantic, schemaSemantics(), request, refactorDocuments()) { id ->
            workingDocuments[id]?.document?.documents?.firstOrNull()
        }
        return when (request) {
            is RefactoringRequest.RenameField -> {
                val impact = RefactoringImpact.fieldRename(this, request.schemaId, request.fieldPath, request.newName)
                // セッションが扱わない文書（パースできないビュー定義など）への追随は適用できないため、警告へ降格する
                val (applicable, outside) = impact.changes.partition { hasDocument(it.document) }
                val viewOps = applicable.sumOf { it.operations.size }
                plan.copy(
                    changes = plan.changes + applicable,
                    // 定型の警告（追随しません）は、実測の影響（追随の結果と、要確認の列挙）で置き換える
                    warnings = impact.warnings +
                        outside.map { "ビュー定義（${it.document.value}）は台帳外のため自動追随できません（手動で更新してください）" },
                    summary = plan.summary + (if (viewOps > 0) listOf("ビュー $viewOps 箇所を追随") else emptyList()),
                )
            }
            // 定型の警告（追随しません）は、実測の言及の走査（該当するビュー・宣言の列挙）で置き換える
            is RefactoringRequest.DeleteField ->
                plan.copy(warnings = RefactoringImpact.fieldDeleteWarnings(this, request.fieldPath))
            is RefactoringRequest.RenameEntity ->
                plan.copy(warnings = plan.warnings + RefactoringImpact.viewMentionWarnings(this, request.oldId))
            is RefactoringRequest.RenameRelation ->
                plan.copy(warnings = plan.warnings + RefactoringImpact.viewMentionWarnings(this, request.oldName))
            is RefactoringRequest.RenameSchemaId ->
                plan.copy(warnings = plan.warnings + RefactoringImpact.viewMentionWarnings(this, request.oldId))
            is RefactoringRequest.MoveField ->
                plan.copy(warnings = plan.warnings + RefactoringImpact.viewMentionWarnings(
                    this, request.fieldPath.substringAfterLast('.'),
                ))
            else -> plan
        }
    }

    /**
     * リファクタリング計画を1つのトランザクションとして適用する（1回の Undo で全変更が戻る）。
     * 物理移動（moves）は参照書き換え（changes）より先に適用する。
     */
    fun applyRefactoring(plan: RefactoringPlan, requireValid: Boolean = false): TransactionResult =
        apply(
            WorkspaceTransaction(
                baseVersion = plan.sourceVersion,
                intent = ChangeIntent(plan.summary.firstOrNull() ?: "リファクタリング"),
                operations = plan.moves.map { (from, to) -> WorkspaceOperation.MoveDocument(from, to) } +
                    plan.changes.map { WorkspaceOperation.EditDocument(it.document, it.operations) },
            ),
            requireValid = requireValid,
        )

    /**
     * ストア側の外部変更を検出する（保存済みの生テキストとストア内容の比較）。
     * 変更・削除された既知の文書を返す（新規ファイルは reload で取り込まれる）。
     */
    fun externalChanges(ids: Collection<DocumentId> = workingDocuments.keys): List<DocumentId> {
        val known = ids.filter { it in storeTexts }
        val current = store.readAll(known)
        return known.filter { id -> current[id]?.text != storeTexts[id] }
    }

    /** 外部変更の照合（externalChanges）を背景で行うための既知の原文の写し。working の文書に限る。 */
    fun externalChangeBaseline(): Map<DocumentId, String> =
        workingDocuments.keys.mapNotNull { id -> storeTexts[id]?.let { id to it } }.toMap()

    /**
     * 保存時に自動で入る値（印 `auto`。architecture/schema.md「保存時に自動で入る値」）を、保存の直前に当てる。
     * 対象の文書ごとに、保存済みの内容（persistedText。新しい文書は null）と working を比べて計画（SemanticAutoValues）を作り、
     * 全部をまとめて 1 つのトランザクション（履歴 1 件。Undo で日付と版が戻る）として適用する。何も入れなければ履歴は増えない。
     * スキーマの無い文書・パース不能の保存済み内容（全部を新しい要素と見る）・セッションに無い文書は、計画が空になる。
     * 「今」は呼ぶ側が渡す（テストは固定の時刻を渡す）。
     */
    fun applyAutoValues(ids: Collection<DocumentId>, now: LocalDateTime): AutoValuesApplied {
        val plans = autoValuePlans(ids, now)
        if (plans.isEmpty()) return AutoValuesApplied(TransactionResult(true, null, version), emptyMap())
        val intent = ChangeIntent(
            "自動の値を設定: " + plans.entries.joinToString("、") { (id, plan) -> "${id.value}（${plan.describe()}）" },
        )
        val result = apply(WorkspaceTransaction(version, intent, autoValueOperations(plans)))
        return AutoValuesApplied(result, if (result.ok) plans else emptyMap())
    }

    /**
     * 内容の変更と、それに伴う自動値を一つの履歴として適用する（ストアには書かない）。
     * 計画専用の写しで変更後の木・スキーマを求め、既存の計画器で作った操作を元のトランザクションへ同梱する。
     * 途中状態は公開せず、Redo は確定した操作を再適用するため日時や版を再計算しない。
     */
    fun applyWithAutoValues(
        tx: WorkspaceTransaction,
        ids: Collection<DocumentId>,
        now: LocalDateTime,
        requireValid: Boolean = false,
    ): AutoValuesApplied {
        val plans = try {
            // 保存を行わない計画専用の写し。公開の fork と違い、未保存の木と保存基準をそのまま使う。
            val loaded = LoadedWorkspace(layout, schemas, declarations, schemaErrors, emptyMap(), snapshot, derived)
            val candidate = WorkspaceSession(store, incrementalDerive, builtins, viewKinds, Seed(loaded, storeTexts.toMap(), HashMap(dumps)), clock)
            val prepared = candidate.apply(tx)
            if (!prepared.ok) return AutoValuesApplied(prepared, emptyMap())
            candidate.autoValuePlans(ids, now)
        } catch (e: Exception) {
            return AutoValuesApplied(TransactionResult(false, e.message ?: "自動値を計画できません", version), emptyMap())
        }
        val result = apply(tx.copy(operations = tx.operations + autoValueOperations(plans)), requireValid)
        return AutoValuesApplied(result, if (result.ok) plans else emptyMap())
    }

    private fun autoValueOperations(plans: Map<DocumentId, SemanticAutoValues.Plan>): List<WorkspaceOperation> =
        plans.map { (id, plan) -> WorkspaceOperation.EditDocument(id, plan.operations) }

    private fun autoValuePlans(ids: Collection<DocumentId>, now: LocalDateTime): Map<DocumentId, SemanticAutoValues.Plan> {
        val plans = LinkedHashMap<DocumentId, SemanticAutoValues.Plan>()
        for (id in ids.distinct()) {
            val d = workingDocuments[id] ?: continue
            val tree = d.schemaId?.let { sid -> schemas.firstOrNull { it.id == sid } }?.tree ?: continue
            val working = d.document.documents.firstOrNull() ?: continue
            val base = d.persistedText?.let { text ->
                runCatching { DefaultYamlCodec.parse(id, text).documents.firstOrNull() }.getOrNull()
            }
            val plan = SemanticAutoValues.plan(tree, base, working, now)
            if (plan.isEmpty) continue
            plans[id] = plan
        }
        return plans
    }

    /**
     * 文書1件を新しい内容で置き換える（Phase A-2a の併存期経路: UI（EditBuffer）の編集内容の反映）。
     * - working だけを更新し、ストアには書かない（保存は `save`）。**履歴には積まない**——
     *   Undo / dirty は A-3（履歴一元化）まで UI 層（EditBuffer）が所有し、以後 apply 経由に置き換える
     * - 受け取ったツリーは deep copy して取り込む（UI 側の可変ツリーと共有しない。ADR-0003）
     * - スキーマ文書・derive 導出元の置換はスキーマ束の再構築へ振り分ける（WS-006 / C-2 と同型）
     */
    fun replaceDocument(id: DocumentId, document: YDocument): TransactionResult {
        resetCoalesce()
        val rel = id.value
        val copied = document.copy(documents = document.documents.map { it.deepCopy() })
        val existing = workingDocuments[id]
        val schemaTouched = layout.zoneOf(rel) == WorkspaceLayout.Zone.SCHEMAS ||
            schemas.any { s -> s.derive?.matchesSource(rel) == true }
        val candidate = LinkedHashMap(workingDocuments)
        candidate[id] = existing?.let { reassigned(id, it.copy(document = copied)) }
            ?: WorkspaceDocument(copied, null, WorkspaceReader.assignSchemaId(rel, copied, schemas, layout), layout.inLedger(rel))
        commitCandidate(candidate, touched = setOf(id), removed = emptySet(), schemaTouched = schemaTouched)
        return TransactionResult(true, null, version)
    }

    /** スキーマ文書（または derive の導出元）か。触れたらスキーマ束を組み直す必要がある。 */
    private fun touchesSchemas(rel: String): Boolean =
        layout.zoneOf(rel) == WorkspaceLayout.Zone.SCHEMAS || schemas.any { s -> s.derive?.matchesSource(rel) == true }

    /**
     * 候補の文書集合を working に確定し、派生状態を進める（履歴は積まない）。
     * スキーマに触れたときは候補の working 内容からスキーマ束を組み直し、全文書の割当を再評価する。
     */
    private fun commitCandidate(
        candidate: LinkedHashMap<DocumentId, WorkspaceDocument>,
        touched: Set<DocumentId>,
        removed: Set<DocumentId>,
        schemaTouched: Boolean,
    ) {
        if (!incrementalDerive || schemaTouched) {
            var nextSchemas = schemas
            var nextDeclarations = declarations
            var nextSchemaErrors = schemaErrors
            if (schemaTouched) {
                val sources = candidate.entries
                    .filter { layout.zoneOf(it.key.value) == WorkspaceLayout.Zone.SCHEMAS }
                    .sortedBy { it.key.value }
                    .map { (docId, d) -> docId to DefaultYamlCodec.dump(d.document) }
                val built = WorkspaceReader.buildSchemas(sources, builtins, candidate.map { (docId, d) -> docId to d.document }, layout)
                nextSchemas = built.schemas
                nextDeclarations = built.declarations
                nextSchemaErrors = built.errors
                for ((docId, d) in candidate) {
                    val newId = WorkspaceReader.assignSchemaId(docId.value, d.document, nextSchemas, layout)
                    if (newId != d.schemaId) candidate[docId] = d.copy(schemaId = newId)
                }
            }
            val nextDerived = WorkspaceReader.derive(candidate, nextSchemas, nextDeclarations, layout, version + 1)
            workingDocuments = candidate
            schemas = nextSchemas
            declarations = nextDeclarations
            schemaErrors = nextSchemaErrors
            version += 1
            derived = nextDerived
        } else {
            derived = deriveIncremental(candidate, touched, removed, version + 1)
            workingDocuments = candidate
            version += 1
        }
    }

    /** セッションが文書として扱う場所か（隠しパスと構成ディレクトリの外）。テキスト文書を戻すときの判定に使う。 */
    fun acceptsDocument(id: DocumentId): Boolean {
        val rel = id.value
        if (WorkspaceReader.hiddenPath(rel, layout)) return false
        val config = layout.configDir ?: return true
        return rel != config && !rel.startsWith("$config/") || layout.zoneOf(rel) != null
    }

    /**
     * 解析できないテキストをそのまま保存し、文書を文書集合から外す（P43 R43-04「壊れたまま保存」）。
     * ディスク上で解析できないファイルと同じ扱い＝索引・検証・派生の対象外になる。履歴は消さない（`reload` と違う点）。
     * その文書に関わる履歴の記録は、文書が戻る（`attachDocument` か、解析できる内容で保存されて `noteStoreChanges` が取り込む）まで
     * 適用できない。直して解析できるようになれば `attachDocument` で戻す。
     */
    fun saveAsText(id: DocumentId, text: String, expectedText: String? = storeTexts[id]): TransactionResult {
        resetCoalesce()
        return runCatching { store.checkUnchanged(id, expectedText); store.write(id, text) }.fold(
            onSuccess = {
                storeTexts[id] = text
                pendingDeletes.remove(id)
                val candidate = LinkedHashMap(workingDocuments)
                val removed = if (candidate.remove(id) != null) setOf(id) else emptySet()
                commitCandidate(candidate, touched = emptySet(), removed = removed, schemaTouched = touchesSchemas(id.value))
                TransactionResult(true, null, version)
            },
            onFailure = { TransactionResult(false, it.message ?: it.toString(), version, externalConflict = it is StoreConflictException) },
        )
    }

    /**
     * 文書集合に無い文書を載せる（履歴は積まない）。テキストのまま保存した文書が再び解析できるようになったとき、
     * 開いた時点で解析できなかった文書が直ったときに使う。persistedText は保存済みの内容（ストアの今のテキスト）で、
     * 載せた内容と違えば dirty になる。既に載っていれば `replaceDocument` と同じ。
     */
    fun attachDocument(id: DocumentId, document: YDocument, persistedText: String? = store.read(id)?.text): TransactionResult {
        require(acceptsDocument(id)) { "セッションが文書として扱わない場所です: ${id.value}" }
        if (id in workingDocuments) return replaceDocument(id, document)
        resetCoalesce()
        val rel = id.value
        val copied = document.copy(documents = document.documents.map { it.deepCopy() })
        val candidate = LinkedHashMap(workingDocuments)
        candidate[id] = WorkspaceDocument(
            document = copied,
            persistedText = persistedText,
            schemaId = WorkspaceReader.assignSchemaId(rel, copied, schemas, layout),
            inLedger = layout.inLedger(rel),
        )
        persistedText?.let { storeTexts[id] = it }
        commitCandidate(candidate, touched = setOf(id), removed = emptySet(), schemaTouched = touchesSchemas(rel))
        return TransactionResult(true, null, version)
    }

    /**
     * UI編集1回の記録（Phase A-3・RA-06。ADR-0006: 履歴の単一所有）: 文書全体の置換を**履歴つき**で
     * 適用する。フォーム・ソース編集の「1編集=1記録」の入口で、粒度は EditBuffer のスナップショット履歴と
     * 同じ文書単位（細粒度の型付き操作化は将来の改善——ReplaceDocument も型付き・逆操作つきの操作である）。
     * coalesceKey（UX-11）: 直前の記録と同じキー・同じ文書・時間窓内・redo なしのとき、新しい記録を
     * 積まず直前の記録の forward を置き換える（inverse は据え置き＝グループ先頭の前状態へ戻る）。
     * nowMillis はテストからの時刻注入用（タイマー・sleep を使わない規約）。
     */
    fun recordEdit(
        id: DocumentId,
        document: YDocument,
        coalesceKey: Any? = null,
        nowMillis: Long = System.currentTimeMillis(),
    ): TransactionResult {
        // 履歴に UI の可変ツリーを共有しない（ADR-0003）: 記録時点の deep copy で操作を作る
        val op = WorkspaceOperation.ReplaceDocument(
            id, document.copy(documents = document.documents.map { it.deepCopy() }),
        )
        val coalesce = coalesceKey != null && coalesceKey == lastCoalesceKey && id == lastCoalesceDoc &&
            nowMillis - lastCoalesceAtMillis <= COALESCE_WINDOW_MS && redoStack.isEmpty() &&
            undoStack.lastOrNull()?.id == lastCoalesceRecordId
        val result = applyOperations(listOf(op), requireValid = false) { inverseOps ->
            if (coalesce && undoStack.isNotEmpty()) {
                val top = undoStack.removeLast()
                undoStack.addLast(
                    top.copy(
                        forward = top.forward.copy(operations = listOf(op)),
                        afterVersion = version,
                    )
                )
                lastCoalesceRecordId = top.id
            } else {
                val intent = ChangeIntent("編集: ${id.value}")
                val record = ChangeRecord(
                    id = ++recordCounter,
                    intent = intent,
                    beforeVersion = version - 1,
                    afterVersion = version,
                    forward = WorkspaceTransaction(version - 1, intent, listOf(op)),
                    inverse = WorkspaceTransaction(version, intent, inverseOps),
                    occurredAt = clock(),
                )
                undoStack.addLast(record)
                lastCoalesceRecordId = record.id
            }
            redoStack.clear()
        }
        if (result.ok) {
            lastCoalesceKey = coalesceKey
            lastCoalesceDoc = id
            lastCoalesceAtMillis = nowMillis
        }
        return result
    }

    /**
     * ストア側のファイル変更（保存・外部変更・削除）を増分で取り込む（root `Workspace.noteDiskChanges` の
     * セッション版＝Phase A-1・RA-01。イベント駆動 watch（A-4）もこの入口を使う予定）。
     * R9-02 と同じ振り分けで、走査規則が変わる変更だけ全再読込へ降格する:
     * - スキーマゾーン・構成ディレクトリに触れる変更 → reload()（スキーマ束・割当・レイアウトの作り直し。
     *   未保存のworking変更は失われるため、呼び出し側（UI）が編集中文書を再反映する＝RA-05）
     * - 履歴・削除予約が残っている場合 → reload()（取り込みで巻き戻せない状態を作らない）
     * - 未保存のworking変更がある文書（dirty）の変更・削除 → **取り込まない**（working を保持＝UIの
     *   「見たまま」を守る。競合の検出・解決は UI 層（externalConflict）の責務。RA-05）
     * - それ以外 → 変更文書だけストアから読み直し、増分導出で派生状態を更新する（結果は全再構築と一致）
     * パース不能になった文書・ストアから消えた文書は文書集合から外れる（load と同じ扱い）。
     */
    fun noteStoreChanges(changed: Collection<DocumentId>, removed: Collection<DocumentId> = emptyList()): TransactionResult {
        resetCoalesce()
        // 隠しパスは文書集合の対象外（load と同じ規則）——変更として渡されても無視する
        val changedDocs = changed.filterNot { WorkspaceReader.hiddenPath(it.value, layout) }
        val removedDocs = removed.filterNot { WorkspaceReader.hiddenPath(it.value, layout) }
        val needsFullReload = (changedDocs + removedDocs).any { id ->
            layout.zoneOf(id.value) == WorkspaceLayout.Zone.SCHEMAS ||
                (layout.configDir != null && id.value.startsWith("${layout.configDir}/")) ||
                // derive の導出元文書の変更はスキーマ変更と同じ扱い（R11-03 / C-2。root noteDiskChanges と同型）
                schemas.any { s -> s.derive?.matchesSource(id.value) == true }
        } || undoStack.isNotEmpty() || redoStack.isNotEmpty() || pendingDeletes.isNotEmpty()
        if (needsFullReload) return reload()

        val touched = mutableSetOf<DocumentId>()
        val gone = mutableSetOf<DocumentId>()
        for (id in removedDocs) {
            if (isDirty(id)) continue  // 未保存編集を保持（削除の競合解決は UI 層）
            if (workingDocuments.remove(id) != null) gone += id
            storeTexts.remove(id)
        }
        for (id in changedDocs.filterNot { isDirty(it) }) {
            val text = store.read(id)?.text
            if (text == null) {
                if (workingDocuments.remove(id) != null) gone += id
                storeTexts.remove(id)
                continue
            }
            storeTexts[id] = text
            val parsed = runCatching { DefaultYamlCodec.parse(id, text) }.getOrNull()
            if (parsed == null) {
                if (workingDocuments.remove(id) != null) gone += id
                continue
            }
            val rel = id.value
            workingDocuments[id] = WorkspaceDocument.loaded(parsed, WorkspaceReader.assignSchemaId(rel, parsed, schemas, layout), layout.inLedger(rel))
            touched += id
        }
        version += 1
        derived = deriveIncremental(workingDocuments, touched, gone, version)
        return TransactionResult(true, null, version)
    }

    /**
     * 未保存編集（UI層のオーバーレイ）を重ねた派生状態を導出する読み出しモデル（Phase A-1・RA-01。
     * UX-03「見たまま判定」のカーネル供給版）。セッションの状態（working・履歴・version）は変えない。
     * - overlays: 文書ID → 編集中の内容（null = パース不能。文書集合から外して判定する）
     * - 構造検証は overlay 文書だけ再検証し、意味解析は SemanticEngine.update（増分導出と同じ正しさ経路）
     * - スキーマ文書の overlay はスキーマ束へ反映しない（索引と同じ「保存で反映」の二層規律。architecture/index-references.md「索引の二層」）
     */
    fun derivedWith(overlays: Map<DocumentId, YDocument?>): WorkspaceDerivedState {
        if (overlays.isEmpty()) return derived
        val candidate = LinkedHashMap(workingDocuments)
        val touched = mutableSetOf<DocumentId>()
        val removedIds = mutableSetOf<DocumentId>()
        for ((id, doc) in overlays) {
            if (doc == null) {
                if (candidate.remove(id) != null) removedIds += id
                continue
            }
            val rel = id.value
            val existing = candidate[id]
            candidate[id] = existing?.let { reassigned(id, it.copy(document = doc)) }
                ?: WorkspaceDocument(doc, null, WorkspaceReader.assignSchemaId(rel, doc, schemas, layout), layout.inLedger(rel))
            touched += id
        }
        return deriveIncremental(candidate, touched, removedIds, version)
    }

    /** ストアから読み直す（外部変更の取り込み。履歴は破棄される）。 */
    fun reload(): TransactionResult {
        resetCoalesce()
        val loaded = WorkspaceReader.load(store, version = version + 1, builtins = builtins)
        schemas = loaded.schemas
        schemaErrors = loaded.schemaErrors
        declarations = loaded.declarations
        workingDocuments = LinkedHashMap(loaded.snapshot.documents)
        pendingDeletes.clear()
        undoStack.clear()
        redoStack.clear()
        invalidatedHistory.clear()
        fileArrangements.clear()
        version += 1
        derived = loaded.derived
        storeTexts.clear()
        storeTexts.putAll(loaded.storeTexts)
        return TransactionResult(true, null, version)
    }

    // ---------------------------------------------------------------- 適用の本体（CoW）

    /**
     * 中身でメタスキーマが決まる場所（transforms ゾーン。kind: library は規則ライブラリのメタスキーマ）の文書は、中身を変えたら
     * スキーマを割り当て直す（kind を書き換えた直後から、その種類の検証になる）。トランザクションの適用・文書の置き換え・
     * 未保存の編集を重ねた導出が共有する。ほかの場所の割り当ては場所だけで決まるので変えない（schemas ゾーンは、スキーマの
     * 再構築で割り当て直す）。
     */
    private fun reassigned(id: DocumentId, d: WorkspaceDocument): WorkspaceDocument {
        if (layout.zoneOf(id.value) != WorkspaceLayout.Zone.TRANSFORMS) return d
        val schemaId = WorkspaceReader.assignSchemaId(id.value, d.document, schemas, layout)
        return if (schemaId == d.schemaId) d else d.copy(schemaId = schemaId)
    }

    private fun applyOperations(
        operations: List<WorkspaceOperation>,
        requireValid: Boolean,
        onCommit: (inverseOps: List<WorkspaceOperation>) -> Unit,
    ): TransactionResult {
        // 候補の構築: 対象文書だけを deep copy し、成功時に参照を交換する（ADR-0003）
        val candidate = LinkedHashMap(workingDocuments)
        val deleteReservations = mutableListOf<DocumentId>()
        val deleteCancellations = mutableListOf<DocumentId>()
        val inverseOps = mutableListOf<WorkspaceOperation>()
        try {
            for (op in operations) {
                when (op) {
                    is WorkspaceOperation.EditDocument -> {
                        val d = candidate[op.documentId]
                            ?: error("文書が存在しません: ${op.documentId.value}")
                        val roots = d.document.documents.map { it.deepCopy() }
                        val root = roots.firstOrNull() ?: error("空の文書は編集できません: ${op.documentId.value}")
                        val inverse = YamlEdit.applyBatch(root, EditBatch(op.operations))
                        candidate[op.documentId] = reassigned(op.documentId, d.copy(document = d.document.copy(documents = roots)))
                        inverseOps.add(0, WorkspaceOperation.EditDocument(op.documentId, inverse))
                    }
                    is WorkspaceOperation.CreateDocument -> {
                        require(op.documentId !in candidate) { "既に存在する文書です: ${op.documentId.value}" }
                        val rel = op.documentId.value
                        candidate[op.documentId] = WorkspaceDocument(
                            document = op.document.copy(documents = op.document.documents.map { it.deepCopy() }),
                            persistedText = op.persistedText,
                            schemaId = WorkspaceReader.assignSchemaId(rel, op.document, schemas, layout),
                            inLedger = layout.inLedger(rel),
                        )
                        // 削除の巻き戻し（persistedText 付き）なら削除予約も取り消す
                        if (op.persistedText != null) deleteCancellations += op.documentId
                        inverseOps.add(0, WorkspaceOperation.DeleteDocument(op.documentId))
                    }
                    is WorkspaceOperation.ReplaceDocument -> {
                        val d = candidate[op.documentId]
                            ?: error("文書が存在しません: ${op.documentId.value}")
                        inverseOps.add(
                            0,
                            WorkspaceOperation.ReplaceDocument(
                                op.documentId,
                                d.document.copy(documents = d.document.documents.map { it.deepCopy() }),
                            ),
                        )
                        candidate[op.documentId] = reassigned(op.documentId, d.copy(
                            document = op.document.copy(documents = op.document.documents.map { it.deepCopy() }),
                        ))
                    }
                    is WorkspaceOperation.DeleteDocument -> {
                        val d = candidate.remove(op.documentId)
                            ?: error("文書が存在しません: ${op.documentId.value}")
                        if (d.persistedText != null) deleteReservations += op.documentId
                        inverseOps.add(
                            0,
                            WorkspaceOperation.CreateDocument(
                                op.documentId,
                                d.document.copy(documents = d.document.documents.map { it.deepCopy() }),
                                persistedText = d.persistedText,
                            ),
                        )
                    }
                    is WorkspaceOperation.MoveDocument -> {
                        val d = candidate.remove(op.from) ?: error("移動元が存在しません: ${op.from.value}")
                        require(op.to !in candidate) { "移動先が既に存在します: ${op.to.value}" }
                        val rel = op.to.value
                        candidate[op.to] = d.withPersistedText(op.toPersistedText).copy(
                            schemaId = WorkspaceReader.assignSchemaId(rel, d.document, schemas, layout),
                            inLedger = layout.inLedger(rel),
                        )
                        // 移動元が保存済みなら削除予約（save で旧パスを消す）。巻き戻し（toPersistedText 付き）は予約取消
                        if (d.persistedText != null) deleteReservations += op.from
                        if (op.toPersistedText != null) deleteCancellations += op.to
                        inverseOps.add(0, WorkspaceOperation.MoveDocument(op.to, op.from, toPersistedText = d.persistedText))
                    }
                }
            }
        } catch (e: Exception) {
            // 候補を捨てるだけ。working 状態は変わっていない（部分変更を公開しない）
            return TransactionResult(false, e.message ?: e.toString(), version)
        }

        // スキーマ文書（または derive の導出元文書＝C-2）に触れた場合は候補の working 内容から
        // スキーマ束を再構築し、全文書の割当を再評価する（WS-006。「スキーマが変わったら必ず rebuild」の
        // セッション版。undo / redo も同経路で対称に戻る）
        val schemaTouched = operations.any { op ->
            val ids = when (op) {
                is WorkspaceOperation.EditDocument -> listOf(op.documentId)
                is WorkspaceOperation.CreateDocument -> listOf(op.documentId)
                is WorkspaceOperation.ReplaceDocument -> listOf(op.documentId)
                is WorkspaceOperation.DeleteDocument -> listOf(op.documentId)
                is WorkspaceOperation.MoveDocument -> listOf(op.from, op.to)
            }
            ids.any { id ->
                layout.zoneOf(id.value) == WorkspaceLayout.Zone.SCHEMAS ||
                    schemas.any { s -> s.derive?.matchesSource(id.value) == true }
            }
        }
        var newSchemas = schemas
        var newDeclarations = declarations
        var newSchemaErrors = schemaErrors
        if (schemaTouched) {
            val sources = candidate.entries
                .filter { layout.zoneOf(it.key.value) == WorkspaceLayout.Zone.SCHEMAS }
                .sortedBy { it.key.value }
                .map { (id, d) -> id to DefaultYamlCodec.dump(d.document) }
            // 組込＋derive 展開込みの再構築（導出元はセッションの working 状態＝候補。C-2）
            val built = WorkspaceReader.buildSchemas(sources, builtins, candidate.map { (id, d) -> id to d.document }, layout)
            newSchemas = built.schemas
            newDeclarations = built.declarations
            newSchemaErrors = built.errors
            for ((id, d) in candidate) {
                val newId = WorkspaceReader.assignSchemaId(id.value, d.document, newSchemas, layout)
                if (newId != d.schemaId) candidate[id] = d.copy(schemaId = newId)
            }
        }

        // 候補の上で検証してから交換する（計画書§4.3 適用順序）。
        // スキーマに触れた場合は影響範囲が不明なため必ず全再構築（Phase 11 作業5）。
        // それ以外は触れた文書だけ再検証・再走査する増分導出（結果は全再構築と一致＝oracle テストで固定）
        val touched = mutableSetOf<DocumentId>()
        val removed = mutableSetOf<DocumentId>()
        for (op in operations) {
            when (op) {
                is WorkspaceOperation.EditDocument -> touched += op.documentId
                is WorkspaceOperation.CreateDocument -> touched += op.documentId
                is WorkspaceOperation.ReplaceDocument -> touched += op.documentId
                is WorkspaceOperation.DeleteDocument -> removed += op.documentId
                is WorkspaceOperation.MoveDocument -> {
                    removed += op.from
                    touched += op.to
                }
            }
        }
        val candidateDerived = if (!incrementalDerive || schemaTouched) {
            WorkspaceReader.derive(candidate, newSchemas, newDeclarations, layout, version + 1)
        } else {
            deriveIncremental(candidate, touched, removed, version + 1)
        }
        if (requireValid) {
            val structuralError = candidateDerived.structuralIssues.values.flatten()
                .firstOrNull { it.severity == Severity.ERROR }
            val semanticError = candidateDerived.semantic.issues.firstOrNull { it.severity == Severity.ERROR }
            if (structuralError != null || semanticError != null) {
                val reason = structuralError?.message ?: semanticError?.message
                return TransactionResult(false, "検証エラーのため適用しません: $reason", version)
            }
        }

        workingDocuments = candidate
        pendingDeletes += deleteReservations
        pendingDeletes -= deleteCancellations.toSet()
        schemas = newSchemas
        declarations = newDeclarations
        schemaErrors = newSchemaErrors
        version += 1
        derived = candidateDerived
        onCommit(inverseOps)
        return TransactionResult(true, null, version)
    }

    /**
     * 増分導出（Phase 11・PF-002）: 構造検証は触れた文書だけ再検証（他は前回結果を再利用・キー順は
     * 文書順を維持）、意味解析は触れた文書だけ再走査して集約し直す（SemanticEngine.update）。
     * スキーマ束・宣言・レイアウトが変わらないトランザクション専用（呼び分けは applyOperations）。
     */
    private fun deriveIncremental(
        candidate: Map<DocumentId, WorkspaceDocument>,
        touched: Set<DocumentId>,
        removed: Set<DocumentId>,
        newVersion: Long,
    ): WorkspaceDerivedState {
        val byId = schemas.associateBy { it.id }
        // 触れていない文書は、前の結果の入れ物をそのまま引き継ぐ（計算していなければ、しないまま）。触れた文書は、読まれたときに検証する
        val before = derived.structuralIssues
        val structural = WorkspaceReader.structuralIssues(candidate.filterKeys { it in touched || before.containsKey(it) }, byId) { id ->
            if (id in touched) null else (before as? StructuralIssueMap)?.cell(id) ?: before[id]?.let(::lazyOf)
        }
        val changedSemanticDocs = touched.mapNotNull { id ->
            candidate[id]?.let { WorkspaceReader.semanticDocument(id, it, byId, layout) }
        }
        val semanticSnapshot = dev.toros.yde.semantic.SemanticEngine.update(
            derived.semantic,
            SemanticDelta(
                workspaceVersion = newVersion,
                changed = changedSemanticDocs,
                removed = removed + touched,
                declarations = declarations,
            ),
        )
        return WorkspaceDerivedState(newVersion, structural, semanticSnapshot)
    }

    /**
     * working 状態からの全再構築（oracle。Phase 11 完了条件「増分更新と全再構築が同一結果を返す」の
     * 突合先。テスト・診断用で、セッションの状態は変えない）。
     */
    fun fullDerived(): WorkspaceDerivedState =
        WorkspaceReader.derive(workingDocuments, schemas, declarations, layout, version)
}
