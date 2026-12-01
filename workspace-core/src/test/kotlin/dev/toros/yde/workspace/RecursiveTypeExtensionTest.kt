package dev.toros.yde.workspace

import dev.toros.yde.semantic.schema.FieldType
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YPath
import dev.toros.yde.yaml.model.parseYPath
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 再帰する型が、自分を使う箇所で項目を追加・上書きするスキーマ。
 * 構造スキーマの導出は、展開した中身に同じ利用箇所がもう一度現れたところを、追加した定義への参照で閉じる。
 * 再帰の先でも、追加した項目と上書きした制約が、どの深さでも同じように効くことを見る。
 */
class RecursiveTypeExtensionTest {
    private fun load(schema: String, vararg documents: Pair<String, String>): LoadedWorkspace =
        WorkspaceReader.load(InMemoryDocumentStore(mapOf("_schemas/tree.yaml" to schema.trimIndent()) + documents.toMap()))

    /** 文書の指摘の場所（指摘の無い文書は空）。 */
    private fun issuePaths(ws: LoadedWorkspace, path: String): Set<YPath> =
        WorkspaceCheckRunner.validateAll(ws)[DocumentId(path)]?.issues.orEmpty().map { it.path }.toSet()

    private fun schema(ws: LoadedWorkspace, id: String): WorkspaceSchema = ws.schemas.single { it.id == id }

    /** UX-392 の再現: 配列の要素で自分を使い、項目 more を追加する。 */
    private val arrayOfSelf = """
        id: tree
        match: 'trees/*.yaml'
        definitions:
          part:
            type: object
            unknownFields: error
            fields:
              - {key: note, type: string, maxLength: 5}
              - key: next
                type: array
                item: {type: part, fields: [{key: more, type: int}]}
        root: {type: part}
    """

    @Test
    fun `配列の要素で自分を使って項目を追加する型を読めて どの深さでも追加した項目を検査する`() {
        val ws = load(arrayOfSelf,
            "trees/ok.yaml" to "note: a\nnext:\n  - {note: b, more: 1, next: [{more: 2, next: [{note: c, more: 3}]}]}\n",
            // ルートは追加の無い part なので more を書けない。再帰の先では、深さ 3 でも型と長さと未定義のキーを検査する
            "trees/ng.yaml" to "note: a\nmore: 1\nnext:\n  - {more: x, next: [{note: toolong, next: [{extra: 1, more: 4}]}]}\n",
        )
        assertEquals(emptyList(), ws.schemaErrors)
        assertEquals(emptySet(), issuePaths(ws, "trees/ok.yaml"))
        assertEquals(setOf(parseYPath("more"), parseYPath("next[0].more"), parseYPath("next[0].next[0].note"),
            parseYPath("next[0].next[0].next[0].extra")), issuePaths(ws, "trees/ng.yaml"))
    }

    @Test
    fun `再帰を閉じる定義は利用者の定義と重ならない名前で 追加の無い導出は変わらない`() {
        val ws = load(arrayOfSelf.replace("        root:", "          part~1: {type: string}\n        root:"))
        assertEquals(emptyList(), ws.schemaErrors)
        val structure = schema(ws, "tree").structures.at(null)
        assertEquals(setOf("part", "part~1", "part~2"), structure.definitions.keys)
        assertEquals("part", structure.root.ref)
        // 外側の利用箇所は今までどおり展開し、その中の同じ利用箇所だけが定義への参照になる
        val item = structure.definitions.getValue("part").fields.single { it.key == "next" }.item!!
        assertEquals(listOf("note", "next", "more"), item.fields.map { it.key })
        assertEquals("part~2", item.fields.single { it.key == "next" }.item!!.ref)
        assertEquals(item, structure.definitions.getValue("part~2"))
    }

    @Test
    fun `再帰する項目そのものを上書きしても 上書きした制約が再帰の先まで効く`() {
        val ws = load("""
            id: tree
            match: 'trees/*.yaml'
            definitions:
              node:
                type: object
                unknownFields: error
                fields:
                  - {key: name, type: string, maxLength: 10}
                  - key: child
                    type: node
                    fields:
                      - key: child
                        fields: [{key: name, maxLength: 3}, {key: local, type: boolean}]
            root: {type: node}
        """,
            "trees/ok.yaml" to "name: abcdefghij\nchild: {name: abcdefghij, child: {name: abc, local: true, child: {name: abc, local: false}}}\n",
            "trees/ng.yaml" to "name: a\nchild: {local: true, child: {name: abcd, child: {name: abcd, child: {local: 1}}}}\n",
        )
        assertEquals(emptyList(), ws.schemaErrors)
        assertEquals(emptySet(), issuePaths(ws, "trees/ok.yaml"))
        assertEquals(setOf(parseYPath("child.local"), parseYPath("child.child.name"), parseYPath("child.child.child.name"),
            parseYPath("child.child.child.child.local")), issuePaths(ws, "trees/ng.yaml"))
    }

    @Test
    fun `マップの値と別のモジュールの型でも 項目を追加した再帰を読める`() {
        val ws = WorkspaceReader.load(InMemoryDocumentStore(mapOf(
            "_schemas/lib.yaml" to """
                id: lib
                kind: library
                definitions:
                  folder:
                    type: object
                    unknownFields: error
                    fields:
                      - {key: title, type: string}
                      - key: children
                        type: map
                        value: {type: folder, fields: [{key: order, type: int, required: true}]}
            """.trimIndent(),
            "_schemas/tree.yaml" to """
                id: tree
                match: 'trees/*.yaml'
                root:
                  type: lib#folder
                  fields: [{key: owner, type: string, required: true}]
            """.trimIndent(),
            "trees/ok.yaml" to "owner: me\nchildren:\n  a: {order: 1, children: {b: {order: 2, title: t}}}\n",
            "trees/ng.yaml" to "children:\n  a: {children: {b: {order: x, owner: me}}}\n",
        )))
        assertEquals(emptyList(), ws.schemaErrors)
        assertEquals(emptySet(), issuePaths(ws, "trees/ok.yaml"))
        assertEquals(setOf(parseYPath("owner"), parseYPath("children.a.order"), parseYPath("children.a.children.b.order"),
            parseYPath("children.a.children.b.owner")), issuePaths(ws, "trees/ng.yaml"))
    }

    /** 自分を使う箇所が 6 つあり、それぞれが項目を追加して、再帰する 6 つの項目を上書きする型。noteType は追加する項目の型。 */
    private fun branching(noteType: String): String {
        val keys = listOf("left", "right", "up", "down", "front", "back")
        val overrides = keys.joinToString(", ") { "{key: $it, label: ${it}の先}" }
        val branches = keys.joinToString("\n") { "      - {key: $it, type: node, fields: [{key: ${it}Note, type: $noteType}, $overrides]}" }
        return "id: tree\nmatch: 'trees/*.yaml'\ndefinitions:\n  node:\n    type: object\n    unknownFields: error\n    fields:\n" +
            "      - {key: name, type: string}\n$branches\nroot: {type: node}\n"
    }

    @Test
    fun `自分を使う箇所が複数あり それぞれが再帰する項目を上書きしても読める`() {
        // 同じ利用箇所を組合せの数だけ展開し直すと、この大きさで終わらなくなる
        val ws = load(branching("string"),
            "trees/ok.yaml" to "left: {leftNote: a, right: {rightNote: b, up: {upNote: c, left: {leftNote: d}}}}\n",
            "trees/ng.yaml" to "left: {rightNote: a, right: {rightNote: b, up: {leftNote: c}}}\n",
        )
        assertEquals(emptyList(), ws.schemaErrors)
        assertEquals(emptySet(), issuePaths(ws, "trees/ok.yaml"))
        assertEquals(setOf(parseYPath("left.rightNote"), parseYPath("left.right.up.leftNote")), issuePaths(ws, "trees/ng.yaml"))
        assertTrue("recursiveType: tree#node" in YamlIO.dumpPlain(BusinessModel.of(ws)))
    }

    @Test
    fun `スコープの点検は 再帰する項目を上書きした型でも終わり 追加した項目が使う型を見る`() {
        val ws = WorkspaceReader.load(InMemoryDocumentStore(mapOf(
            ".yde/workspace.yaml" to """
                ledger: [trees]
                scopes:
                  - {id: business, name: 業務モデル, include: [schemas/business/**]}
                  - {id: design, name: 設計, include: [schemas/design/**], uses: [business]}
            """.trimIndent(),
            ".yde/schemas/business/tree.yaml" to branching("parts#label"),
            ".yde/schemas/design/parts.yaml" to "id: parts\nkind: library\ndefinitions:\n  label: {type: string, maxLength: 10}\n",
        )))
        val error = ws.schemaErrors.single()
        assertTrue("スコープ「業務モデル」のスキーマ「tree」" in error && "スコープ「設計」のスキーマ「parts」" in error, error)
    }

    @Test
    fun `項目を追加した再帰でも 業務モデルとパスからの項目の解決は終わる`() {
        val ws = load(arrayOfSelf, "trees/ok.yaml" to "note: a\nnext: [{more: 1, next: [{more: 2}]}]\n")
        val tree = schema(ws, "tree").tree
        val root = ws.snapshot.documents.getValue(DocumentId("trees/ok.yaml")).document.documents.first()
        assertEquals(FieldType.INT, tree.fieldAt(root, parseYPath("next[0].next[0].more"))?.type)
        val model = YamlIO.dumpPlain(BusinessModel.of(ws))
        assertTrue("recursiveType: tree#part" in model, model)
    }
}
