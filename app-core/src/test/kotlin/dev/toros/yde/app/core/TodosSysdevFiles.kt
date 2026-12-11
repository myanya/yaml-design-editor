package dev.toros.yde.app.core

import dev.toros.yde.app.schema.BuiltinSchemas
import dev.toros.yde.workspace.DocumentStore
import dev.toros.yde.workspace.WorkspaceCheckRunner
import dev.toros.yde.workspace.WorkspaceReader
import dev.toros.yde.workspace.layout.WorkspaceLayout
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.pretty
import java.nio.file.Files
import java.nio.file.Path

/** 設計サンプルのテスト入力。生成アプリやそのビルド成果物を設計の検証に取り込まない。 */
internal object TodosSysdevFiles {
    fun definition(root: Path, zone: String, name: String): String =
        Files.walk(root.resolve(".yde/$zone/design")).use { paths ->
            val found = paths.filter { Files.isRegularFile(it) && it.fileName.toString() == "$name.yaml" }.toList().single()
            root.relativize(found).toString().replace('\\', '/')
        }

    fun inputs(root: Path): List<Path> = buildList {
        val definitions = root.resolve(".yde")
        Files.list(definitions).use { entries -> entries.forEach { entry ->
            if (Files.isRegularFile(entry)) add(entry)
            else if (entry.fileName.toString() in setOf("schemas", "transforms", "views", "reports", "stages")) {
                Files.walk(entry).use { paths -> addAll(paths.filter { Files.isRegularFile(it) }.toList()) }
            }
        } }
        Files.walk(root.resolve("design")).use { paths -> addAll(paths.filter { Files.isRegularFile(it) }.toList()) }
    }

    fun copy(root: Path, destination: Path) {
        inputs(root).forEach { source ->
            val target = destination.resolve(root.relativize(source))
            Files.createDirectories(target.parent)
            Files.copy(source, target)
        }
    }

    /**
     * ワークスペース全体の検証（`yde validate` と同じ検査）のエラー。1 件は「文書:場所: 文面」の形（例 `design/basic/inputs/decisions.yaml:decisions[4].set.maxLength: …`）。
     * 生成（`Generators.plan`）を通さないので、入力バリデーション（生成の定義）の検査は含まない。入力のスキーマだけで指摘されることを確かめるときに使う。
     */
    fun validationErrors(store: DocumentStore, root: Path): List<String> {
        val ws = WorkspaceReader.load(store, builtins = BuiltinSchemas.kernelSchemas(WorkspaceLayout.of(root)))
        check(ws.schemaErrors.isEmpty()) { ws.schemaErrors.toString() }
        return WorkspaceCheckRunner.validateAll(ws).flatMap { (doc, validation) ->
            validation.issues.filter { it.severity.name == "ERROR" }.map { "${doc.value}:${it.path.pretty()}: ${it.message}" }
        }
    }

    /** 基本設計の個別のオーバーライド（人が書く入力。種類の違う対象を 1 つの一覧に書く。BDEC-）。 */
    const val DECISIONS = "design/basic/inputs/decisions.yaml"

    /** 基本設計の全体の方針指定（人が書く入力。区分の定義 ADD- と、方式の指定 SPC-）。 */
    const val POLICIES = "design/basic/inputs/policies.yaml"

    /**
     * サンプルの個別のオーバーライド（区分の割当 BDEC-001〜004）の後ろに、オーバーライドを追加した入力の文面。
     * entries は、フロー形式の 1 件（例 `{id: BDEC-901, target: FLD-todo.title, set: {maxLength: 60}, reason: 検証}`）。
     * except は、外すサンプルのオーバーライドの ID（同じ対象に、別の区分を割り当てる試験で、サンプルの割当と競合させない）。
     */
    fun decisions(root: Path, entries: List<String>, except: Set<String> = emptySet()): String {
        val lines = Files.readAllLines(root.resolve(DECISIONS))
        val at = lines.indexOf("decisions:")
        check(at > 0 && lines.drop(at + 1).all { it.startsWith("  - {id: BDEC-") }) { "サンプルの個別のオーバーライドは、1 行 1 件のフロー形式で書く" }
        val kept = lines.drop(at + 1).filter { line -> except.none { "{id: $it," in line } }
        return (lines.take(at + 1) + kept + entries.map { "  - $it" }).joinToString("") { "$it\n" }
    }

    /**
     * サンプルの全体の方針指定に、追加（additions）と方式の指定（specifications）を追加した入力の文面。
     * どちらも、フロー形式の 1 件（例 `{id: SPC-900, target: CLS-master, rule: optimistic-lock, settings: {key: revision, label: 版}, reason: 検証}`）。
     */
    fun policies(root: Path, additions: List<String> = emptyList(), specifications: List<String> = emptyList()): String {
        val text = Files.readString(root.resolve(POLICIES)).trimEnd() + "\n"
        val at = text.indexOf("specifications:\n")
        check(at > 0) { "サンプルの全体の方針指定は、additions の後ろに specifications を書く" }
        return text.substring(0, at) + additions.joinToString("") { "  - $it\n" } + text.substring(at) + specifications.joinToString("") { "  - $it\n" }
    }

    /**
     * 全体の方針指定の文面の、サンプルのドメイン DOM-todo に、試験で業務モデルに足したエンティティを入れたもの。
     * エンティティは、どれか 1 つのドメインに入れる（どのドメインにも入らないと、basic-domains の検査で生成が止まる）。
     */
    fun withDomainEntities(policies: String, ids: List<String>): String {
        val last = "      - ENT-todo-task\n"
        check(policies.split(last).size == 2) { "サンプルのドメイン DOM-todo は、入るエンティティの最後に ENT-todo-task を書く" }
        return policies.replace(last, last + ids.joinToString("") { "      - $it\n" })
    }

    /** 詳細設計の個別のオーバーライド（人が書く入力。レコードへのオーバーライド DDEC- と、索引の追加 IDX-）。 */
    const val DETAIL_DECISIONS = "design/detail/inputs/decisions.yaml"

    /** 詳細設計の全体の方針指定（人が書く入力。方式の指定 DSPC-・画面のクラスの追加 DCSS-・型対応表 SQL-・Java の型対応・画面デザイン台帳）。 */
    const val DETAIL_POLICIES = "design/detail/inputs/policies.yaml"

    /**
     * サンプルの索引の追加（個別のオーバーライドのファイルの、キー indexes の行から最後まで）。
     * 個別のオーバーライドのファイルを、先頭から書き直す試験が、後ろに付ける（セクションは省けない。省くと、入力バリデーションが止める）。
     */
    fun detailIndexes(root: Path): String {
        val text = Files.readString(root.resolve(DETAIL_DECISIONS)).trimEnd() + "\n"
        val at = text.indexOf("\nindexes:\n")
        check(at > 0) { "サンプルの個別のオーバーライドは、decisions の後ろに indexes を書く" }
        return text.substring(at + 1)
    }

    /**
     * 詳細設計の個別のオーバーライドのファイルの文面。レコードへのオーバーライド（decisions）を entries にして、索引の追加（indexes）は、サンプルのまま残す。
     * entries は、フロー形式の 1 件（例 `{id: DDEC-901, target: COL-todo.title, set: {name: subject}, reason: 検証}`）。
     */
    fun detailDecisions(root: Path, entries: List<String>): String =
        "inputId: INPUT-detail-decisions\n" + (if (entries.isEmpty()) "decisions: []\n" else "decisions:\n" + entries.joinToString("") { "  - $it\n" }) + detailIndexes(root)

    /**
     * 詳細設計の全体の方針指定のファイルの文面。方式の指定（specifications）を entries にして、ほかのセクションは、サンプルのまま残す。
     * entries は、フロー形式の 1 件（例 `{id: DSPC-001, rule: soft-delete, target: ENT-todo-task, reason: 検証}`）。inputId は、先頭の inputId（読めない入力の試験で変える）。
     */
    fun detailPolicies(root: Path, entries: List<String>, inputId: String = "INPUT-detail-policies"): String {
        val text = Files.readString(root.resolve(DETAIL_POLICIES)).trimEnd() + "\n"
        val from = text.indexOf("\nspecifications:\n")
        val to = text.indexOf("\nadditions:\n")
        check(from > 0 && to > from) { "サンプルの全体の方針指定は、specifications の後ろに additions を書く" }
        val specifications = if (entries.isEmpty()) "specifications: []\n" else "specifications:\n" + entries.joinToString("") { "  - $it\n" }
        return "inputId: $inputId\n" + specifications + text.substring(to + 1)
    }

    /**
     * 詳細設計の全体の方針指定の文面（text）の、型対応表（セクション sqlTypes）の末尾に、行を追加する。
     * rows は、行を並べた文面（1 行 1 件のフロー形式。字下げ 2 文字。例 `  - { seq: '92', id: SQL-number, type: TYP-number, sql: 'DECIMAL(10, 2)', literal: number }`）。
     */
    fun withSqlTypes(text: String, rows: String): String {
        val at = text.indexOf("\njavaTypes:\n")
        check(at > 0 && text.indexOf("\nsqlTypes:\n") in 1 until at) { "サンプルの全体の方針指定は、sqlTypes の後ろに javaTypes を書く" }
        return text.substring(0, at + 1) + rows.trimEnd() + "\n" + text.substring(at + 1)
    }

    /** 基本設計のエンティティのレコードの場所（1 エンティティ 1 ファイル）。 */
    const val ENTITIES = "design/basic/final/entities"

    /** 基本設計のエンティティのレコード（ENT-）を、seq（業務モデルでの並び順）の順に読む。 */
    @Suppress("UNCHECKED_CAST")
    fun entities(root: Path): List<Map<String, Any?>> = Files.list(root.resolve(ENTITIES)).use { paths ->
        paths.filter { it.fileName.toString().endsWith(".yaml") }.toList()
            .map { YamlIO.parseToRaw(Files.readString(it)) as Map<String, Any?> }
            .sortedBy { it["seq"] as String }
    }

    /** エンティティのレコードのファイル（entity は ENT- の後ろ＝業務モデルのエンティティ型の ID）。 */
    fun entityFile(entity: String): String = "$ENTITIES/$entity.yaml"

    fun documents(root: Path): List<Path> = listOf("basic", "detail").flatMap { phase ->
        Files.walk(root.resolve("design/$phase/final")).use { paths ->
            paths.filter { Files.isRegularFile(it) && it.toString().endsWith(".yaml") }.toList()
                .filter { (YamlIO.parseToRaw(Files.readString(it)) as? Map<*, *>)?.containsKey("designId") == true }
        }
    }
}
