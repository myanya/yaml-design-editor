package dev.toros.yde.workspace

import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.YNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 生成の `$validate` の `scopes`: 書いたスコープ（workspace.yaml の scopes）のスキーマ文書とビュー定義の原文を、検証用のワークスペースに追加する。
 * スコープを 1 つ以上書いたときは、どのスコープにも入らない定義も追加する。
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
    private fun generator(
        vararg validateKeys: String, scope: String? = "design",
        document: String = "{ id: REC-1, source: task, action: note-task, view: task-list }",
    ) = listOfNotNull(
        "id: final",
        scope?.let { "scope: $it" },
        "output: design/review.yaml",
        "input:",
        "  checked:",
        "    ${'$'}validate:",
        *validateKeys.map { "      $it" }.toTypedArray(),
        "      documents:",
        "        design/final/a.yaml: $document",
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

    private val none = ScopeDefinitions(emptyMap(), emptyMap())

    private fun node(yaml: String): YNode = YamlIO.fromAny(YamlIO.parseToRaw(yaml))

    // どのスコープにも入らない共通の定義（ライブラリの型とビュー）。スコープの include の外（schemas/・views/ の直下）に置く
    private val shared = """
        id: shared
        kind: library
        definitions:
          code: { type: string, maxLength: 4 }
    """.trimIndent()

    private val sharedList = """
        id: shared-list
        rows: { idPattern: 'T-*' }
        columns: [{ label: メモ, path: memo }]
    """.trimIndent()

    /** 業務のスキーマと設計のスキーマが、どのスコープにも入らない共通の型 `shared#code` を使うワークスペース。 */
    private fun sharedWorkspace(generator: String, extra: Map<String, String> = emptyMap()) = session(
        generator,
        mapOf(
            ".yde/schemas/shared.yaml" to shared,
            ".yde/views/shared-list.yaml" to sharedList,
            ".yde/schemas/business/task.yaml" to task.replace("{ key: memo, type: string }", "{ key: memo, type: 'shared#code' }"),
            ".yde/schemas/design/record.yaml" to record.replace("{ key: view, type: ref }", "{ key: view, type: ref }\n    - { key: code, type: 'shared#code' }"),
        ) + extra,
    )

    private val sharedDocument = "{ id: REC-1, source: task, action: note-task, view: shared-list, code: ab }"

    /** 文書の項目 key に書いた参照 id が、検証用のワークスペースのどの定義にも解決できない場合の、検査のエラーの 1 行。 */
    private fun unresolved(key: String, id: String) = "design/final/a.yaml:[$key]: 参照「$id」（$key）を解決できません"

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
        assertEquals(
            listOf(
                "final.input: \$validate: 検査に失敗しました\n" +
                    "${unresolved("source", "task")}\n" +
                    "${unresolved("action", "note-task")}\n" +
                    "${unresolved("view", "task-list")}",
            ),
            errors,
        )
    }

    @Test
    fun `ビュー定義も追加するので スキーマだけを渡した場合と違い ビューへの参照も解決される`() {
        // 業務のスキーマを schemas で渡しても、ビュー定義を渡さなければ、ビューへの参照だけが残る
        val errors = Generators.plan(session(generator(designSchemas, scope = null))).errors
        assertEquals(listOf("final.input: \$validate: 検査に失敗しました\n${unresolved("view", "task-list")}"), errors)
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
        assertEquals(
            listOf(
                "final.input: \$validate: 検査に失敗しました\n" +
                    "${unresolved("source", "task")}\n" +
                    "${unresolved("action", "note-task")}\n" +
                    "${unresolved("view", "task-list")}",
            ),
            alone,
        )
    }

    @Test
    fun `schemas と scopes に同じ定義があれば 内容が同じなら 1 つにし 違えばエラーにする`() {
        // スコープを書かない定義の model.schemas は全スキーマ。同じ内容の業務のスキーマが scopes と重なる
        val same = Generators.plan(session(generator(designSchemas, "scopes: [business]", scope = null)))
        assertEquals(emptyList(), same.errors)
        // 渡した定義が、スコープの同じ ID の定義と違う内容
        val definitions = ScopeDefinitions(
            schemas = mapOf("business/task.yaml" to node(task)),
            views = mapOf("business/task-list.yaml" to node(taskList)),
        )
        fun validate(schemas: List<String>, views: List<String> = emptyList()) = SchemaModels.validate(
            YamlIO.fromAny(mapOf(
                "schemas" to schemas.map { YamlIO.parseToRaw(it) }, "views" to views.map { YamlIO.parseToRaw(it) },
                "scopes" to listOf("business"), "documents" to emptyMap<String, Any>(),
            )),
        ) { scope -> if (scope == "business") definitions else none }
        validate(listOf(task), listOf(taskList))
        val schemaError = assertFailsWith<IllegalArgumentException> { validate(listOf(task.replace("type: string", "type: text"))) }
        assertEquals("\$validate: スキーマ ID「task」が schemas とスコープ「business」（business/task.yaml）の両方にあり、内容が違います", schemaError.message)
        val viewError = assertFailsWith<IllegalArgumentException> { validate(emptyList(), listOf(taskList.replace("メモ", "備考"))) }
        assertEquals("\$validate: ビュー ID「task-list」が views とスコープ「business」（business/task-list.yaml）の両方にあり、内容が違います", viewError.message)
    }

    @Test
    fun `配列でない scopes と重複と 存在しないスコープと スコープを読めない入口は 同じ種類の例外にする`() {
        fun input(scopes: String, schemas: String = "schemas: []\n") = YamlIO.fromAny(YamlIO.parseToRaw("${schemas}scopes: $scopes\ndocuments: {}\n"))
        for (bad in listOf("business", "{id: business}", "[1]", "[{id: business}]", "['']")) {
            val error = assertFailsWith<IllegalArgumentException>(bad) { SchemaModels.validate(input(bad)) { none } }
            assertEquals("\$validate: scopes はスコープの ID の配列です", error.message, bad)
        }
        assertEquals(
            "\$validate: scopes のスコープ「business」が重複しています",
            assertFailsWith<IllegalArgumentException> { SchemaModels.validate(input("[business, business]")) { none } }.message,
        )
        // 空の配列は、書かないのと同じ（schemas は省略できない）
        SchemaModels.validate(input("[]"))
        assertTrue("schemas が必要です" in assertFailsWith<IllegalStateException> { SchemaModels.validate(input("[]", schemas = "")) }.message!!)
        // 存在しないスコープ（スコープを読む関数のエラー）も、同じ種類の例外にする
        val unknown = assertFailsWith<IllegalArgumentException> {
            SchemaModels.validate(input("[nope]")) { scope -> if (scope == null) none else throw IllegalArgumentException("スコープ「$scope」がありません") }
        }
        assertEquals("\$validate: scopes: スコープ「nope」がありません", unknown.message)
        // スコープを読む手段を渡さない入口
        assertTrue("この入口では scopes を使えません" in assertFailsWith<IllegalArgumentException> { SchemaModels.validate(input("[business]")) }.message!!)
        assertTrue(SchemaModels.validate(input("[business]")) { none } is YNode.Map)
    }

    @Test
    fun `表記とキーの順が違っても 内容が同じ重なりは同じ定義と判定する`() {
        val definitions = ScopeDefinitions(
            schemas = mapOf("business/task.yaml" to node(task)), views = mapOf("business/task-list.yaml" to node(taskList)),
        )
        // スコープの定義と同じ内容を、引用符・フロー形式とブロック形式・マップのキーの順を変えて書いたもの
        val rewrittenTask = """
            match: 'tasks/*.yaml'
            actions:
              - do:
                  - set: { of: "self", value: 'x', path: memo }
                target:
                  entity: "task"
                id: note-task
            root:
              fields:
                - { required: true, type: "id", key: id }
                - type: string
                  key: 'memo'
              type: object
            entity: { defines: true, type: task }
            id: "task"
        """.trimIndent()
        val rewrittenView = """
            columns:
              - path: "memo"
                label: メモ
            rows:
              idPattern: "T-*"
            id: 'task-list'
        """.trimIndent()
        fun validate(schema: String, view: String) = SchemaModels.validate(
            YamlIO.fromAny(mapOf(
                "schemas" to listOf(YamlIO.parseToRaw(schema)), "views" to listOf(YamlIO.parseToRaw(view)),
                "scopes" to listOf("business"), "documents" to mapOf("tasks/T-1.yaml" to mapOf("id" to "T-1", "memo" to "x")),
            )),
        ) { scope -> if (scope == "business") definitions else none }
        // 同じ定義が 2 つ置かれると ID の重複で止まるので、成功すれば 1 つにまとめている
        assertEquals(mapOf("tasks/T-1.yaml" to mapOf("id" to "T-1", "memo" to "x")), YamlIO.toAny(validate(rewrittenTask, rewrittenView)))
        // 配列の順は内容のうち（列の順が違えば、違う定義）
        val twoColumns = taskList.replace("columns: [{ label: メモ, path: memo }]", "columns: [{ label: メモ, path: memo }, { label: ID, path: id }]")
        val swapped = taskList.replace("columns: [{ label: メモ, path: memo }]", "columns: [{ label: ID, path: id }, { label: メモ, path: memo }]")
        val error = assertFailsWith<IllegalArgumentException> {
            SchemaModels.validate(
                YamlIO.fromAny(mapOf("views" to listOf(YamlIO.parseToRaw(swapped)), "scopes" to listOf("business"), "documents" to emptyMap<String, Any>())),
            ) { scope -> if (scope == "business") ScopeDefinitions(definitions.schemas, mapOf("business/task-list.yaml" to node(twoColumns))) else none }
        }
        assertEquals("\$validate: ビュー ID「task-list」が views とスコープ「business」（business/task-list.yaml）の両方にあり、内容が違います", error.message)
    }

    @Test
    fun `workspace_yaml に scopes が無いワークスペースで scopes を書くとエラーにする`() {
        val s = session(generator(designSchemas, "scopes: [business]", scope = null), mapOf(".yde/workspace.yaml" to "ledger: [tasks, design]\n"))
        assertEquals(emptyList(), s.schemaErrors)
        assertEquals(listOf("final.input: \$validate: scopes: スコープ「business」がありません（workspace.yaml の scopes: なし）"), Generators.plan(s).errors)
    }

    @Test
    fun `スコープの定義の検査のエラーは 検証用の場所で報告する`() {
        // 業務のスキーマの項目の required が真偽値でない（メタスキーマの検査のエラー）
        val broken = task.replace("{ key: memo, type: string }", "{ key: memo, type: string, required: maybe }")
        val errors = Generators.plan(session(generator(designSchemas, "scopes: [business]"), mapOf(".yde/schemas/business/task.yaml" to broken))).errors
        assertEquals(1, errors.size, errors.toString())
        // scopes/ の後ろは、元のファイルの .yde/schemas/ からの相対パス
        val expected = "final.input: \$validate: 検査に失敗しました\n.yde/schemas/input/scopes/business/task.yaml:[root, fields, 1, required]: "
        assertTrue(errors[0].startsWith(expected) && "maybe" in errors[0] && errors[0].lines().size == 2, errors[0])
    }

    @Test
    fun `スコープの定義のスキーマの解決のエラーは ファイル名で報告する`() {
        // 設計のスキーマが業務の型を使う。uses の先は追加しないので、設計のスコープだけでは型を解決できない
        val extra = mapOf(
            ".yde/schemas/business/task.yaml" to "$task\ndefinitions:\n  code: { type: string, maxLength: 4 }\n",
            ".yde/schemas/design/record.yaml" to record.replace("{ key: view, type: ref }", "{ key: view, type: ref }\n    - { key: code, type: 'task#code' }"),
        )
        val s = session(generator("scopes: [design]"), extra)
        assertEquals(emptyList(), s.schemaErrors, "実ワークスペースでは解決できる")
        val errors = Generators.plan(s).errors
        assertEquals(1, errors.size, errors.toString())
        val expected = "final.input: \$validate: スキーマを解決できません\nrecord.yaml [root.code]: 未知の型です: task#code"
        assertTrue(errors[0].startsWith(expected) && errors[0].lines().size == 2, errors[0])
        // 使う先のスコープも書けば解決できる
        assertEquals(emptyList(), Generators.plan(session(generator("scopes: [design, business]"), extra)).errors)
    }

    @Test
    fun `scopes を書くと どのスコープにも入らない定義も検証に追加され 業務モデルの項には現れない`() {
        val s = sharedWorkspace(generator(designSchemas, "scopes: [business]", document = sharedDocument))
        assertEquals(emptyList(), s.schemaErrors, "どのスコープにも入らない定義は、どのスコープからも使える")
        val plan = Generators.plan(s)
        // 業務のスキーマが使う共通の型 shared#code と、共通のビュー shared-list への参照が解決される
        assertEquals(emptyList(), plan.errors)
        val result = output(plan)
        assertEquals(listOf("record"), result["schemas"], "検証に追加した共通のスキーマは model.schemas に入らない")
        assertEquals(listOf("record"), result["entities"])
        assertEquals(emptyList<Any>(), result["views"], "共通のビュー定義も入らない")
        // 共通の型の制約も検証に使われる（maxLength: 4）
        val tooLong = Generators.plan(sharedWorkspace(generator(designSchemas, "scopes: [business]", document = sharedDocument.replace("code: ab", "code: abcde")))).errors
        assertEquals(1, tooLong.size, tooLong.toString())
        assertTrue(tooLong[0].startsWith("final.input: \$validate: 検査に失敗しました\ndesign/final/a.yaml:[code]: ") && tooLong[0].lines().size == 2, tooLong[0])
    }

    @Test
    fun `scopes を書かなければ どのスコープにも入らない定義は追加されない`() {
        // 設計のスキーマだけを渡すと、設計のスキーマが使う共通の型を解決できない（渡した定義だけで検証する）
        val errors = Generators.plan(sharedWorkspace(generator(designSchemas, document = sharedDocument))).errors
        assertEquals(1, errors.size, errors.toString())
        val expected = "final.input: \$validate: スキーマを解決できません\n0.yaml [root.code]: 未知の型です: shared#code"
        assertTrue(errors[0].startsWith(expected) && errors[0].lines().size == 2, errors[0])
        // すべてのスキーマを渡しても、ビュー定義は渡していないので、共通のビューへの参照だけが残る
        val all = Generators.plan(sharedWorkspace(generator(designSchemas, scope = null, document = sharedDocument))).errors
        assertEquals(listOf("final.input: \$validate: 検査に失敗しました\n${unresolved("view", "shared-list")}"), all)
    }

    @Test
    fun `どのスコープにも入らない定義と schemas の重なりも 内容が同じなら 1 つにし 違えばエラーにする`() {
        // スコープを書かない定義の model.schemas は全スキーマ。共通のスキーマと業務のスキーマが、追加する定義と同じ内容で重なる
        val same = Generators.plan(sharedWorkspace(generator(designSchemas, "scopes: [business]", scope = null, document = sharedDocument)))
        assertEquals(emptyList(), same.errors)
        val unscoped = ScopeDefinitions(schemas = mapOf("shared.yaml" to node(shared)), views = mapOf("shared-list.yaml" to node(sharedList)))
        fun validate(schemas: List<String>, views: List<String> = emptyList()) = SchemaModels.validate(
            YamlIO.fromAny(mapOf(
                "schemas" to schemas.map { YamlIO.parseToRaw(it) }, "views" to views.map { YamlIO.parseToRaw(it) },
                "scopes" to listOf("business"), "documents" to emptyMap<String, Any>(),
            )),
        ) { scope -> if (scope == null) unscoped else none }
        validate(listOf(shared), listOf(sharedList))
        val schemaError = assertFailsWith<IllegalArgumentException> { validate(listOf(shared.replace("maxLength: 4", "maxLength: 8"))) }
        assertEquals("\$validate: スキーマ ID「shared」が schemas とどのスコープにも入らない定義（shared.yaml）の両方にあり、内容が違います", schemaError.message)
        val viewError = assertFailsWith<IllegalArgumentException> { validate(emptyList(), listOf(sharedList.replace("メモ", "備考"))) }
        assertEquals("\$validate: ビュー ID「shared-list」が views とどのスコープにも入らない定義（shared-list.yaml）の両方にあり、内容が違います", viewError.message)
    }

    @Test
    fun `どのスコープにも入らない定義のエラーは スコープの定義と別の検証用の場所で報告する`() {
        val broken = "$shared\n  flag: { type: object, fields: [{ key: note, type: string, required: maybe }] }\n"
        val errors = Generators.plan(sharedWorkspace(generator(designSchemas, "scopes: [business]", document = sharedDocument), mapOf(".yde/schemas/shared.yaml" to broken))).errors
        assertEquals(1, errors.size, errors.toString())
        val expected = "final.input: \$validate: 検査に失敗しました\n.yde/schemas/input/unscoped/shared.yaml:[definitions, flag, fields, 0, required]: "
        assertTrue(errors[0].startsWith(expected) && errors[0].lines().size == 2, errors[0])
    }
}
