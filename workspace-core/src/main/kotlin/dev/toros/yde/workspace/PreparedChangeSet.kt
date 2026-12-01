package dev.toros.yde.workspace

import dev.toros.yde.workspace.validate.CheckIssue
import dev.toros.yde.semantic.schema.FilePath
import dev.toros.yde.semantic.schema.RefTarget
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YDocument
import dev.toros.yde.yaml.validate.Severity

/** 確認と保存で共用する確定候補。可変の木を外へ出さず、表記と自動値を固定する。 */
data class PreparedDocumentChange(val id: DocumentId, val before: String?, val after: String)

class PreparedChangeSet internal constructor(
    val documents: List<PreparedDocumentChange>,
    val issues: Map<DocumentId, List<CheckIssue>>,
    val failures: Map<String, String>,
) {
    val valid: Boolean get() = failures.isEmpty() && issues.values.flatten().none { it.severity == Severity.ERROR }
}

/** 保存できたことと、書込失敗時に元のままか確認できたことを区別する。 */
enum class ChangePersistence { WRITTEN, UNCHANGED, NOT_WRITTEN, UNKNOWN }

/** 変更前後の定義 ID と参照から、ステージングと適用で同じ検証範囲を作る。 */
object ChangeSetValidation {
    /**
     * 変更を適用した後の状態を検証する。overlays は作成・置き換える文書、removed は削除する文書。
     * 削除する文書は適用後には存在しないので、検証の対象にも結果にも入れない（その文書の中の指摘で適用を止めない）。
     * 残る文書が、削除する文書の ID や文書そのものを参照していれば、その文書を影響先として検証し、参照切れのエラーにする。
     * 削除する文書を場所で参照する値（file 型）も、適用後には無いファイルとして検査する（「ファイルがありません」）。
     * 作成する文書を場所で参照する値は、適用後にあるファイルとして検査する（ストアにまだ無いことを理由に、適用を止めない）。
     */
    fun validate(
        base: WorkspaceSession,
        overlays: Map<DocumentId, YDocument>,
        includeAffected: Boolean = true,
        removed: Set<DocumentId> = emptySet(),
    ): Map<DocumentId, List<CheckIssue>> {
        val derived = base.derivedWith(overlays + removed.associateWith { null })
        val documents = LinkedHashMap(base.snapshot.documents)
        removed.forEach(documents::remove)
        overlays.forEach { (id, doc) -> documents[id] = WorkspaceDocument(
            doc, null, WorkspaceReader.assignSchemaId(id.value, doc, base.schemas, base.layout), base.layout.inLedger(id.value),
        ) }
        // 適用後にファイルがあるか（file 型の値の存在の検査）: 作成・置き換える文書は、ストアにまだ無くても、あるものとして扱う。
        // 削除する文書は、ストアにまだあっても、無いものとして扱う。検査が渡す場所は、ワークスペースのルートからの相対パス（FilePath で畳んだもの）。
        // 絶対パスの値は、ワークスペースの中を指していても「ワークスペースの外」の扱い（FilePolicy.outsideLevel）なので、文書の場所とは照合しない
        val fileExistsAfter: (String) -> Boolean =
            if (removed.isEmpty() && overlays.isEmpty()) base::fileExists
            else { path ->
                val id = DocumentId(FilePath.normalize(path))
                id in overlays || (id !in removed && base.fileExists(path))
            }
        val targets = overlays.keys.toMutableSet()
        if (includeAffected) {
            val before = base.derived.semantic
            val after = derived.semantic
            // 内容が変わる文書と削除する文書が定義していた ID・文書 ID への参照元を、影響先にする
            val changed = overlays.keys + removed
            val ids = (before.ids.values.flatten() + after.ids.values.flatten())
                .filter { it.document in changed }.map { it.id }.toSet()
            val documentIds = (before.scans + after.scans).filter { it.document in changed }.map { it.documentId }.toSet()
            targets += (before.refs + after.refs).filter {
                if (it.targetKind == RefTarget.DOCUMENT) it.targetId in documentIds else it.targetId in ids
            }.map { it.document }
            // 明示的な参照を介さない横断の検査も、結果が変わる文書を影響先へ含める。
            // 無関係な文書に元からある同じエラーでは確定を塞がない。
            val oldResults = WorkspaceCheckRunner.validateAll(base.schemas, base.declarations, base.layout,
                base.snapshot.documents, base.derived, indexedOf = { true }, fileExists = base::fileExists)
            val newResults = WorkspaceCheckRunner.validateAll(base.schemas, base.declarations, base.layout,
                documents, derived, indexedOf = { true }, fileExists = fileExistsAfter)
            targets += (oldResults.keys + newResults.keys).filter { oldResults[it] != newResults[it] }
            targets -= removed
            return newResults.filterKeys { it in targets }.mapValues { it.value.issues }
        }
        return WorkspaceCheckRunner.validateAll(
            base.schemas, base.declarations, base.layout, documents, derived,
            only = targets, indexedOf = { true }, fileExists = fileExistsAfter,
        ).mapValues { it.value.issues }
    }
}
