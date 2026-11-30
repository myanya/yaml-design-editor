package dev.toros.yde.app.core

import dev.toros.yde.yaml.YamlIO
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
