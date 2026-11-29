package dev.toros.yde.workspace

import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.YNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 生成の `$validate` の `scopes`: 書いたスコープ（workspace.yaml の scopes）のスキーマ文書とビュー定義の原文を、検証用のワークスペースに追加する。
 * 追加した定義は検証にだけ使い、業務モデルの項（ひな型の `$of: model`）には入らない。`scopes` を書かなければ、渡した定義だけで検証する。
 */
class ValidateScopesTest {
    private val config = """
        ledger: [tasks, design]
        scopes:
          - id: business
            name: 業務モデル
            include: [schemas/business/**, views/business/**]
          - id: design
            name: 設計
            include: [schemas/design/**, views/design/**, transforms/**]
            uses: [business]
    """.trimIndent()

    // 業務モデル: エンティティ型 task と操作 note-task が、定義の索引に ID として載る
    private val task = """
        id: task
        match: "tasks/*.yaml"
        entity: { type: task, defines: true }
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: memo, type: string }
        actions:
          - id: note-task
            target: { entity: task }
            do: [{ set: { path: memo, value: x, of: self } }]
    """.trimIndent()

    private val taskList = """
        id: task-list
        rows: { idPattern: 'T-*' }
        columns: [{ label: メモ, path: memo }]
    """.trimIndent()

    // 設計: レコードの source・action・view は、業務モデルの要素（エンティティ型・操作・ビュー）への参照
    private val record = """
        id: record
        match: "design/final/*.yaml"
        entity: { type: record, defines: true }
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: source, type: ref }
            - { key: action, type: ref }
            - { key: view, type: ref }
    """.trimIndent()

    /** 設計スコープの生成の定義。入力で検証し、同じ業務モデルの項から、読めるスキーマ・エンティティ型・ビュー定義の ID も出す。 */
    private fun generator(vararg validateKeys: String, scope: String? = "design") = listOfNotNull(
        "id: final",
        scope?.let { "scope: $it" },
        "output: design/review.yaml",
        "input:",
        "  checked:",
        "    ${'$'}validate:",
        *validateKeys.map { "      $it" }.toTypedArray(),
        "      documents:",
        "        design/final/a.yaml: { id: REC-1, source: task, action: note-task, view: task-list }",
        "  schemas: { ${'$'}each: schemas, ${'$'}of: model, ${'$'}build: { ${'$'}copy: id } }",
        "  entities: { ${'$'}each: entities, ${'$'}of: model, ${'$'}build: { ${'$'}copy: id } }",
        "  views: { ${'$'}each: viewDefinitions, ${'$'}of: model, ${'$'}build: { ${'$'}copy: id } }",
        "build:",
        "  ${'$'}copy: .",
    ).joinToString("\n", postfix = "\n")

    private val designSchemas = "schemas: { ${'$'}each: schemas, ${'$'}of: model, ${'$'}build: { ${'$'}copy: declared } }"

    private fun session(generator: String, extra: Map<String, String> = emptyMap()) = WorkspaceSession(
        InMemoryDocumentStore(
            mapOf(
                ".yde/workspace.yaml" to config,
                ".yde/schemas/business/task.yaml" to task,
                ".yde/views/business/task-list.yaml" to taskList,
                ".yde/schemas/design/record.yaml" to record,
                ".yde/transforms/final.yaml" to generator,
            ) + extra,
        ),
    )

    private fun output(plan: GenerationPlan): Map<*, *> = YamlIO.parseToRaw(plan.outputs.single().text) as Map<*, *>

    @Test
    fun `scopes に書いたスコープのスキーマとビュー定義が検証に追加され 業務モデルの要素への参照が解決される`() {
        val s = session(generator(designSchemas, "scopes: [business]"))
        assertEquals(emptyList(), s.schemaErrors)
        val plan = Generators.plan(s)
        assertEquals(emptyList(), plan.errors)
        val result = output(plan)
        assertEquals(
            mapOf("design/final/a.yaml" to mapOf("id" to "REC-1", "source" to "task", "action" to "note-task", "view" to "task-list")),
            result["checked"], "検証した文書は変更せず返す",
        )
    }

    @Test
    fun `scopes で追加した定義は 設計スコープの業務モデルの項に現れない`() {
        val result = output(Generators.plan(session(generator(designSchemas, "scopes: [business]"))))
        assertEquals(listOf("record"), result["schemas"], "検証に追加した業務のスキーマは model.schemas に入らない")
        assertEquals(listOf("record"), result["entities"], "業務のエンティティ型も入らない")
        assertEquals(emptyList<Any>(), result["views"], "業務のビュー定義も入らない")
    }

    @Test
    fun `scopes を書かなければ 渡した定義だけで検証して参照切れになる`() {
        val errors = Generators.plan(session(generator(designSchemas))).errors
        assertEquals(1, errors.size, errors.toString())
        assertTrue(errors[0].startsWith("final.input:") && "検査に失敗しました" in errors[0], errors[0])
        for (missing in listOf("task", "note-task", "task-list")) assertTrue(missing in errors[0], errors[0])
    }

    @Test
    fun `ビュー定義も追加するので スキーマだけを渡した場合と違い ビューへの参照も解決される`() {
        // 業務のスキーマを schemas で渡しても、ビュー定義を渡さなければ、ビューへの参照だけが残る
        val errors = Generators.plan(session(generator(designSchemas, scope = null))).errors
        assertEquals(1, errors.size, errors.toString())
        assertTrue("task-list" in errors[0] && "note-task" !in errors[0], errors[0])
    }

    @Test
    fun `存在しないスコープは生成の定義のエラーになる`() {
        val errors = Generators.plan(session(generator(designSchemas, "scopes: [business, nope]"))).errors
        assertEquals(1, errors.size, errors.toString())
        assertTrue("final.input: \$validate: scopes: スコープ「nope」がありません（workspace.yaml の scopes: business, design）" in errors[0], errors[0])
    }

    @Test
    fun `scopes を書けば schemas を省略でき スコープの定義だけで検証する`() {
        val plan = Generators.plan(session(generator("scopes: [design, business]")))
        assertEquals(emptyList(), plan.errors)
        // 使う先のスコープを書かなければ、補わない（設計のスキーマだけでは、業務モデルの要素への参照を解決できない）
        val alone = Generators.plan(session(generator("scopes: [design]"))).errors
        assertTrue(alone.single().let { "検査に失敗しました" in it && "task" in it }, alone.toString())
    }

    @Test
    fun `schemas と scopes に同じ定義があれば 内容が同じなら 1 つにし 違えばエラーにする`() {
        // スコープを書かない定義の model.schemas は全スキーマ。同じ内容の業務のスキーマが scopes と重なる
        val same = Generators.plan(session(generator(designSchemas, "scopes: [business]", scope = null)))
        assertEquals(emptyList(), same.errors)
        // 渡した定義が、スコープの同じ ID の定義と違う内容
        val definitions = ScopeDefinitions(
            schemas = mapOf("business/task.yaml" to YamlIO.fromAny(YamlIO.parseToRaw(task))),
            views = mapOf("business/task-list.yaml" to YamlIO.fromAny(YamlIO.parseToRaw(taskList))),
        )
        fun validate(schemas: List<String>, views: List<String> = emptyList()) = SchemaModels.validate(
            YamlIO.fromAny(mapOf(
                "schemas" to schemas.map { YamlIO.parseToRaw(it) }, "views" to views.map { YamlIO.parseToRaw(it) },
                "scopes" to listOf("business"), "documents" to emptyMap<String, Any>(),
            )),
        ) { definitions }
        validate(listOf(task), listOf(taskList))
        val schemaError = assertFailsWith<IllegalArgumentException> { validate(listOf(task.replace("type: string", "type: text"))) }
        assertEquals("\$validate: スキーマ ID「task」が schemas とスコープ「business」（business/task.yaml）の両方にあり、内容が違います", schemaError.message)
        val viewError = assertFailsWith<IllegalArgumentException> { validate(emptyList(), listOf(taskList.replace("メモ", "備考"))) }
        assertEquals("\$validate: ビュー ID「task-list」が views とスコープ「business」（business/task-list.yaml）の両方にあり、内容が違います", viewError.message)
    }

    @Test
    fun `配列でない scopes と重複と スコープを読めない入口はエラーにする`() {
        fun input(scopes: String, schemas: String = "schemas: []\n") = YamlIO.fromAny(YamlIO.parseToRaw("${schemas}scopes: $scopes\ndocuments: {}\n"))
        val none = ScopeDefinitions(emptyMap(), emptyMap())
        for (bad in listOf("business", "{id: business}", "[1]", "[{id: business}]", "['']")) {
            val error = assertFailsWith<IllegalArgumentException>(bad) { SchemaModels.validate(input(bad)) { none } }
            assertEquals("\$validate: scopes はスコープの ID の配列です", error.message, bad)
        }
        assertEquals(
            "\$validate: scopes のスコープ「business」が重複しています",
            assertFailsWith<IllegalStateException> { SchemaModels.validate(input("[business, business]")) { none } }.message,
        )
        // 空の配列は、書かないのと同じ（schemas は省略できない）
        SchemaModels.validate(input("[]"))
        assertTrue("schemas が必要です" in assertFailsWith<IllegalStateException> { SchemaModels.validate(input("[]", schemas = "")) }.message!!)
        // スコープを読む手段を渡さない入口
        assertTrue("この入口では scopes を使えません" in assertFailsWith<IllegalArgumentException> { SchemaModels.validate(input("[business]")) }.message!!)
        assertTrue(SchemaModels.validate(input("[business]")) { none } is YNode.Map)
    }
}
