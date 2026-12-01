package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.workspace.validate.CodedChecks
import dev.toros.yde.workspace.validate.IssueDelivery
import dev.toros.yde.yaml.validate.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * root にだけあった点検と検査が、カーネルだけで動くこと（P27 段D の D-a。意図的差分 D-33）:
 * スキーマの定義の点検・宣言のない関係名の点検（スキーマの読み込みエラー）と、ID のパターンからの逸脱・重複所有・
 * テンプレートの健全性（文書へ配る指摘）。アプリ側と結果が一致することは、root の KernelCheckLoadingTest が確かめる。
 */
class KernelOnlyChecksTest {

    private val relations = """
        id: relations
        kind: relations
        relations:
          - { name: typed-as, label: 値型 }
    """.trimIndent()

    private fun concepts(extraFields: String = "") = """
        id: concepts
        name: 概念
        match: "concepts.yaml"
        entity:
          - { type: vtype, idPattern: "VT-*", defines: true }
          - { type: field, idPattern: "FLD-*", defines: true }
        root:
          type: object
          fields:
            - key: types
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id, required: true }
                  - { key: maxLength, type: int }
            - key: fields
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id, required: true }
                  - { key: vtype, type: ref, idPattern: "VT-*", relation: typed-as }
    """.trimIndent() + extraFields

    private val mapping = """
        id: mapping
        name: 型写像
        match: "mapping.yaml"
        root:
          type: object
          fields:
            - key: mappings
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id, required: true }
                  - { key: to, type: string }
    """.trimIndent()

    private val impl = """
        id: impl
        name: 実装設計
        match: "impl.yaml"
        consistency:
          - description: 実装型は型写像から導出した値と一致すること
            idPattern: "FLD-*"
            path: type
            expected:
              lookup: { schemaId: concepts, via: vtype }
              source: { schemaId: mapping }
              path: to
              values:
                - schemaId: concepts
        root:
          type: object
          fields:
            - key: rows
              type: array
              item:
                type: object
                fields:
                  - { key: id, type: id, required: true }
                  - { key: type, type: string }
    """.trimIndent()

    private fun screenSchema(id: String, dir: String, entity: String) = """
        id: $id
        name: 画面（$id）
        match: "$dir/*.yaml"
        entity: $entity
        root:
          type: object
          fields:
            - { key: id, type: id, required: true }
            - { key: layout, type: string }
            - { key: memo, type: string }
    """.trimIndent()

    private fun load(files: Map<String, String>) = WorkspaceReader.load(InMemoryDocumentStore(files))

    @Test
    fun `スキーマの定義の点検と 宣言のない関係名の点検は スキーマの読み込みエラーになる`() {
        val ws = load(
            mapOf(
                "_schemas/relations.yaml" to relations,
                "_schemas/concepts.yaml" to concepts(
                    "\n          - { key: owner, type: ref, relation: owned-by }" +
                        "\n          - { key: note, type: int, maxLength: 5 }",
                ),
            )
        )
        assertEquals(
            listOf(
                "concepts.yaml [root.fields.item.note]: minLength / maxLength は string / text 型でのみ使用できます",
                "concepts.yaml: 関係「owned-by」は関係レジストリに宣言されていません",
            ),
            ws.schemaErrors,
        )
        // 関係レジストリが無ければ、関係名の点検はしない（宣言のないワークスペースは挙動不変）
        val withoutRegistry = load(mapOf("_schemas/concepts.yaml" to concepts("\n          - { key: owner, type: ref, relation: owned-by }")))
        assertTrue(withoutRegistry.schemaErrors.isEmpty(), withoutRegistry.schemaErrors.toString())
    }

    @Test
    fun `同じ名前付きの型の 2 つ目以降の利用箇所に書いた関係名も 宣言のない関係名の点検が見る`() {
        // 型 vtypeRef を 2 か所で使う。関係名は利用箇所に書く（1 つ目は宣言のある名前、2 つ目は宣言のない名前）
        fun schema(first: String, second: String) = """
            id: uses
            name: 利用
            match: "uses.yaml"
            definitions:
              vtypeRef: { type: ref, idPattern: "VT-*" }
              holder:
                type: object
                fields:
                  - { key: note, type: string }
            root:
              type: object
              fields:
                - { key: owner, type: vtypeRef, relation: $first }
                - { key: reviewer, type: vtypeRef, relation: $second }
        """.trimIndent()
        fun errors(first: String, second: String, extra: String = "") =
            load(mapOf("_schemas/relations.yaml" to relations, "_schemas/uses.yaml" to schema(first, second) + extra)).schemaErrors
        assertEquals(emptyList(), errors("typed-as", "typed-as"))
        assertEquals(listOf("uses.yaml: 関係「reviewed-by」は関係レジストリに宣言されていません"), errors("reviewed-by", "typed-as"))
        assertEquals(listOf("uses.yaml: 関係「reviewed-by」は関係レジストリに宣言されていません"), errors("typed-as", "reviewed-by"), "2 つ目の利用箇所の関係名も見る（順によらない）")
        // 利用箇所で追加した項目の中の関係名も、2 つ目以降の利用箇所で見る
        val added = "\n    - { key: a, type: holder }\n    - { key: b, type: holder, fields: [{ key: link, type: ref, idPattern: \"VT-*\", relation: linked-to }] }"
        assertEquals(listOf("uses.yaml: 関係「linked-to」は関係レジストリに宣言されていません"), errors("typed-as", "typed-as", added))
        // 再帰する型が、自分を使う箇所で追加した項目の関係名も見る（走査は終わる）
        val recursive = "\n    - { key: tree, type: node }\n".let { use ->
            schema("typed-as", "typed-as").replace("definitions:\n", "definitions:\n  node:\n    type: object\n    fields:\n      - { key: label, type: string }\n" +
                "      - { key: children, type: array, item: { type: node, fields: [{ key: via, type: ref, idPattern: \"VT-*\", relation: child-of }] } }\n") + use
        }
        assertEquals(
            listOf("uses.yaml: 関係「child-of」は関係レジストリに宣言されていません"),
            load(mapOf("_schemas/relations.yaml" to relations, "_schemas/uses.yaml" to recursive)).schemaErrors,
        )
    }

    @Test
    fun `型を省いて上書きした子の関係名も 利用箇所の順によらず 宣言のない関係名の点検が見る`() {
        // 型 holder の子（link・links の要素）を、利用箇所で型を省いて上書きし、関係名だけを書く。
        // 上書きした子は、定義の子と合成して初めて参照の項目になる（書かれた子だけを見ると、型は既定の string）
        fun schema(vararg uses: String) = """
            id: uses
            name: 利用
            match: "uses.yaml"
            definitions:
              holder:
                type: object
                fields:
                  - { key: link, type: ref, idPattern: "VT-*" }
                  - { key: links, type: array, item: { type: ref, idPattern: "VT-*" } }
                  - { key: byKey, type: map, value: { type: ref, idPattern: "VT-*" } }
              kind:
                type: enum
                values: [x, y]
                cases:
                  x: [{ key: target, type: ref, idPattern: "VT-*", relation: typed-as }]
            root:
              type: object
              fields:
        """.trimIndent() + uses.joinToString("") { "\n    - $it" }
        fun errors(vararg uses: String) =
            load(mapOf("_schemas/relations.yaml" to relations, "_schemas/uses.yaml" to schema(*uses))).schemaErrors
        val plain = "{ key: a, type: holder }"
        fun undeclared(name: String) = listOf("uses.yaml: 関係「$name」は関係レジストリに宣言されていません")
        val overrides = mapOf(
            "linked-to" to "{ key: b, type: holder, fields: [{ key: link, relation: linked-to }] }",
            "item-of" to "{ key: b, type: holder, fields: [{ key: links, item: { relation: item-of } }] }",
            "value-of" to "{ key: b, type: holder, fields: [{ key: byKey, value: { relation: value-of } }] }",
        )
        for ((name, use) in overrides) {
            assertEquals(undeclared(name), errors(use, plain), "上書きした利用箇所が 1 つ目: $name")
            assertEquals(undeclared(name), errors(plain, use), "上書きした利用箇所が 2 つ目: $name")
        }
        // 宣言のある名前なら、どちらの順でも出ない
        val declared = "{ key: b, type: holder, fields: [{ key: link, relation: typed-as }] }"
        assertEquals(emptyList(), errors(plain, declared))
        assertEquals(emptyList(), errors(declared, plain))
        // 型に cases があるとき、利用箇所の cases は合成で捨てられる（定義の cases が勝つ）。捨てられる cases の関係名は、どちらの順でも見ない
        val kindPlain = "{ key: k1, type: kind }"
        val kindCases = "{ key: k2, type: kind, cases: { y: [{ key: other, type: ref, idPattern: \"VT-*\", relation: dropped }] } }"
        // （この書き方そのものは「cases は型…に既にあるため書けません」のエラー。関係名の指摘を重ねない）
        for (uses in listOf(listOf(kindPlain, kindCases), listOf(kindCases, kindPlain))) {
            val found = errors(*uses.toTypedArray())
            assertTrue(found.any { "cases は型「uses#kind」に既にあるため書けません" in it }, found.toString())
            assertEquals(emptyList(), found.filter { "dropped" in it }, "捨てられる cases の関係名は見ない: $uses")
        }
        // 型に cases が無ければ、利用箇所の cases が採られる。その中の関係名は、どちらの順でも見る
        val flagPlain = "{ key: f1, type: flag }"
        val flagCases = "{ key: f2, type: flag, cases: { on: [{ key: via, type: ref, idPattern: \"VT-*\", relation: case-of }] } }"
        val withFlag = "\n  flag: { type: enum, values: [on, off] }"
        fun flagErrors(vararg uses: String) = load(mapOf(
            "_schemas/relations.yaml" to relations,
            "_schemas/uses.yaml" to schema(*uses).replace("definitions:", "definitions:$withFlag"),
        )).schemaErrors
        assertEquals(undeclared("case-of"), flagErrors(flagPlain, flagCases))
        assertEquals(undeclared("case-of"), flagErrors(flagCases, flagPlain))
    }

    @Test
    fun `点検の窓口は 1件のスキーマにも使える`() {
        val ws = load(mapOf("_schemas/concepts.yaml" to concepts("\n          - { key: kind, type: string, cases: { a: [] } }")))
        val schema = ws.schemas.single { it.id == "concepts" }
        assertEquals(listOf("casesはenum型でのみ使用できます"), SchemaDefinitionChecks.issuesOf(schema).map { it.message })
        assertEquals(listOf("typed-as"), SchemaDefinitionChecks.undeclaredRelations(schema, emptyMap()))
    }

    @Test
    fun `ID のパターンからの逸脱 重複所有 テンプレートの健全性は 文書へ配る指摘になる`() {
        val ws = load(
            mapOf(
                "_schemas/relations.yaml" to relations,
                "_schemas/concepts.yaml" to concepts(),
                "_schemas/mapping.yaml" to mapping,
                "_schemas/impl.yaml" to impl,
                "_schemas/design.yaml" to screenSchema("design", "details-design", "{ type: screen, idPattern: \"SCR-*\", aspect: 設計, owns: [layout, memo] }"),
                "_schemas/memo.yaml" to screenSchema("memo", "details-memo", "{ type: screen, idPattern: \"SCR-*\", defines: true }"),
                "concepts.yaml" to "types:\n  - id: VT-TITLE\n    maxLength: 100\n  - id: BAD-1\nfields:\n  - id: FLD-TITLE\n    vtype: VT-TITLE\n",
                "mapping.yaml" to "mappings:\n  - id: VT-TITLE\n    to: varchar({maxlen})\n  - id: VT-OK\n    to: varchar({id})\n",
                "impl.yaml" to "rows:\n  - id: FLD-TITLE\n    type: varchar(100)\n",
                "details-design/scr-001.yaml" to "id: SCR-001\nlayout: 2列\nmemo: 設計のメモ\n",
                "details-memo/scr-001.yaml" to "id: SCR-001\nmemo: 補足メモ\n",
            )
        )
        assertTrue(ws.schemaErrors.isEmpty(), ws.schemaErrors.toString())
        val delivered = WorkspaceCheckRunner.deliverAll(ws)
        fun issuesOf(rel: String) = delivered[DocumentId(rel)]?.issues.orEmpty()

        val pattern = issuesOf("concepts.yaml").single()
        assertEquals(Severity.WARNING to "ID「BAD-1」はエンティティ型の idPattern（VT-*, FLD-*）のいずれにも一致しません", pattern.severity to pattern.message)
        assertEquals(listOf<Any>("types", 1), pattern.path)
        assertEquals(Triple("(code):entity#0", "id-pattern", "BAD-1"), Triple(pattern.source.rule?.key, pattern.source.kind, pattern.source.subjectId))
        assertTrue(pattern.source.coded)

        // 重複所有は、双方の出現の文書に出る（少なくとも一方が明示の owns を持つ組だけ）
        for ((rel, other) in listOf("details-design/scr-001.yaml" to "details-memo/scr-001.yaml", "details-memo/scr-001.yaml" to "details-design/scr-001.yaml")) {
            val issue = issuesOf(rel).single()
            assertEquals(
                "エンティティ「SCR-001」のフィールド（layout, memo）が $other の出現でも所有されています（重複所有。片側の owns を絞ってください）",
                issue.message,
            )
            assertEquals("duplicate-ownership", issue.source.kind)
        }

        // テンプレートの健全性は、テンプレートが書かれた場所への指摘（解決できる穴には出ない）
        val template = issuesOf("mapping.yaml").single()
        assertEquals("プレースホルダ {maxlen} を導出の入力（値型定義等）から解決できません — 実装型は型写像から導出した値と一致すること", template.message)
        assertEquals(listOf<Any>("mappings", 0, "to"), template.path)
        assertEquals(CodedChecks.TEMPLATE to IssueDelivery.VALUE, template.source.rule?.at to template.source.delivery)
    }
    @Test
    fun `文書の1つ1つの検証は 構造 意味 文書へ配る指摘を 決まった並びで返す`() {
        // P27 段D の D-b（意図的差分 D-34）: 文書1つの検証の全体（validate.DocumentValidator）は、アプリとカーネル側の CLI の共通の入口
        val ws = load(
            mapOf(
                "_schemas/relations.yaml" to relations,
                "_schemas/concepts.yaml" to concepts(),
                "concepts.yaml" to "types:\n  - id: VT-TITLE\n  - id: VT-TITLE\n  - id: BAD-1\nfields:\n  - id: FLD-X\n    vtype: VT-GONE\nextra: 1\n",
            )
        )
        val issues = WorkspaceCheckRunner.validateAll(ws).getValue(DocumentId("concepts.yaml")).issues
        assertEquals(
            listOf(
                "(code):structure#0/unknown-key", "(code):id#0/duplicate", "(code):id#0/duplicate",
                "(code):reference#0/unresolved", "(code):entity#0/id-pattern",
            ),
            issues.filter { it.source.coded }.map { "${it.source.rule?.key}/${it.source.kind}" },
        )
        // 定義体の検査（組込みのエンティティの整合＝同じ ID を2か所で定義している）は、エンティティ型の点検の後ろに並ぶ
        assertEquals(listOf(false), issues.drop(5).map { it.source.coded }, issues.drop(5).toString())
    }

    @Test
    fun `中身が空の文書は 空のマップとして検証する`() {
        // アプリの読み込み（YamlIO.parse）と同じ扱い。以前は、カーネルは空の文書を検証せずに飛ばしていた（BACKLOG UX-117）
        val ws = load(mapOf("_schemas/concepts.yaml" to concepts(), "_schemas/mapping.yaml" to mapping, "mapping.yaml" to "", "concepts.yaml" to ""))
        val validated = WorkspaceCheckRunner.validateAll(ws)
        // 必須の項目を持たないスキーマ（mapping・concepts のルートは任意の項目だけ）では、何も出ない
        assertTrue(validated.isEmpty(), validated.toString())
        val required = load(
            mapOf(
                "_schemas/doc.yaml" to "id: doc\nmatch: \"docs/*.yaml\"\nroot:\n  type: object\n  fields:\n    - { key: id, label: 文書ID, type: id, required: true }",
                "docs/empty.yaml" to "",
            )
        )
        val issue = WorkspaceCheckRunner.validateAll(required).getValue(DocumentId("docs/empty.yaml")).issues.single()
        assertEquals(Severity.ERROR to "必須項目「文書ID」が未設定です", issue.severity to issue.message)
    }

    @Test
    fun `台帳の外の文書には 文書の中で閉じる検証だけを行い 相手の見つからない参照は情報レベルにする`() {
        val ws = load(
            mapOf(
                ".yde/workspace.yaml" to "ledger: doc",
                ".yde/schemas/item.yaml" to """
                    id: item
                    match: "**/*.yaml"
                    entity: { type: item, idPattern: "IT-*", defines: true }
                    root:
                      type: object
                      fields:
                        - key: items
                          type: array
                          item:
                            type: object
                            fields:
                              - { key: id, type: id, required: true }
                              - { key: next, type: ref }
                """.trimIndent(),
                "doc/a.yaml" to "items:\n  - id: IT-1\n    next: IT-404\n",
                "outside/note.yaml" to "items:\n  - id: IT-9\n    next: IT-404\n  - id: IT-9\n  - id: X-1\n",
            )
        )
        assertTrue(ws.schemaErrors.isEmpty(), ws.schemaErrors.toString())
        val validated = WorkspaceCheckRunner.validateAll(ws)
        // 台帳の文書: 相手の見つからない参照はエラー
        assertEquals(listOf(Severity.ERROR), validated.getValue(DocumentId("doc/a.yaml")).issues.map { it.severity })
        // 台帳の外の文書: ID の重複はエラー・相手の見つからない参照は情報レベル・ワークスペースの他の文書も見る検査（ID のパターンなど）は行わない
        val outside = validated.getValue(DocumentId("outside/note.yaml")).issues
        assertEquals(
            listOf("duplicate" to Severity.ERROR, "duplicate" to Severity.ERROR, "out-of-ledger" to Severity.INFO),
            outside.map { it.source.kind to it.severity },
        )
    }
}
