package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.AnyIndex
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * 変換のひな型の語 `$fieldIssues`（項目の定義 1 つの検査）の、評価器の側の決まり: 入力を組み立てて、呼び出し側が渡した検査へ渡し、
 * 結果（違反の文面の配列）をそのまま返す。止めない（止めるのは `$fail`）。検査の中身は workspace-core の SchemaModels.fieldIssues。
 */
class TransformFieldIssuesTest {
    private val d = "$"

    private fun parse(text: String, places: Set<String> = emptySet()) = TransformDef.parse(YamlIO.parseToRaw(text.trimIndent()), places = places)

    /** 受け取った入力を覚え、pattern を書いた定義にだけ違反を 1 件返す、検査の代わり。 */
    private val received = mutableListOf<Any?>()
    private val checker: (YNode) -> YNode = { input ->
        received += YamlIO.toAny(input)
        val field = (input as YNode.Map).entries["field"] as? YNode.Map
        YamlIO.fromAny(field?.entries?.get("pattern")?.let { listOf("pattern が正規表現として不正です: ${(it as YNode.Scalar).value}") } ?: emptyList<String>())
    }

    private fun run(def: TransformDef, input: String, check: ((YNode) -> YNode)? = checker) =
        SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(YamlIO.parse(input.trimIndent())!!, DocumentId("input.yaml"), emptyList()), fieldIssues = check)

    @Test
    fun `入力を組み立てて検査へ渡し 違反の文面の配列を返す`() {
        val def = parse(
            """
            id: t
            build:
              issues:
                ${d}fieldIssues:
                  field: { type: string, pattern: { ${d}copy: set.pattern } }
                  value: { ${d}copy: set.default }
            """,
        )
        val result = run(def, "set: { pattern: '(', default: null }")
        assertEquals(mapOf("issues" to listOf("pattern が正規表現として不正です: (")), YamlIO.toAny(result.term!!))
        // value: null は「値がある」（キーが残る）。検査は、キーの有無で値の検証をするかどうかを決める
        assertEquals<List<Any?>>(listOf(mapOf("field" to mapOf("type" to "string", "pattern" to "("), "value" to null)), received)
        assertEquals(emptyList(), result.origins, "結果は検査が作った文面で、入力の場所に結びつかない")
        // ひな型が「無い」になった属性と value は、キーごと落ちる。違反が無ければ空の配列（キーは出力に残る）
        received.clear()
        assertEquals(mapOf("issues" to emptyList<String>()), YamlIO.toAny(run(def, "set: { label: 件名 }").term!!))
        assertEquals<List<Any?>>(listOf(mapOf("field" to mapOf("type" to "string"))), received)
    }

    @Test
    fun `止めるのは fail で 空の配列では止まらない`() {
        val def = parse("id: t\nbuild: { id: { ${d}copy: id }, check: { ${d}fail: { ${d}fieldIssues: { field: { type: string, pattern: { ${d}copy: pattern } } } } } }")
        assertEquals(mapOf("id" to "A"), YamlIO.toAny(run(def, "id: A").term!!))
        assertEquals(listOf("pattern が正規表現として不正です: ("), assertFailsWith<TransformFailure> { run(def, "id: A\npattern: '('") }.messages)
    }

    @Test
    fun `結果に let で名前を付けて 1 件ずつ文面にできる`() {
        val def = parse(
            """
            id: t
            build:
              ${d}fail:
                ${d}let:
                  row: { ${d}copy: . }
                  issues: { ${d}fieldIssues: { field: { type: string, pattern: { ${d}copy: set.pattern } } } }
                ${d}build:
                  ${d}each: .
                  ${d}of: issues
                  ${d}build:
                    ${d}format: 'オーバーライド {id}（対象 {target} の pattern）は受け付けません。{issue}'
                    ${d}of: row
                    ${d}with: { issue: { ${d}copy: . } }
            """,
        )
        assertEquals(
            listOf("オーバーライド COR-900（対象 FLD-todo.title の pattern）は受け付けません。pattern が正規表現として不正です: ("),
            assertFailsWith<TransformFailure> { run(def, "id: COR-900\ntarget: FLD-todo.title\nset: { pattern: '(' }") }.messages,
        )
        assertEquals(null, run(def, "id: COR-901\ntarget: FLD-todo.title\nset: { label: 件名 }").term)
    }

    @Test
    fun `入力が無いときと 検査を渡さない入口と マップでない書き方は 黙って通さない`() {
        // 入力のひな型が「無い」になったら、違反なしにしない
        val guarded = parse("id: t\nbuild: { ${d}fieldIssues: { ${d}when: [{ path: go, equals: run }], ${d}then: { field: { type: string } } } }")
        assertEquals(emptyList<String>(), YamlIO.toAny(run(guarded, "go: run").term!!))
        assertTrue("\$fieldIssues の入力がありません" in assertFailsWith<IllegalArgumentException> { run(guarded, "go: stop") }.message!!)
        // 検査を渡さない入口（変換の単発の実行・レポート・操作のひな型など）
        val def = parse("id: t\nbuild: { ${d}fieldIssues: { field: { type: string } } }")
        assertTrue(
            "この入口では \$fieldIssues を使えません（生成の input・checks・build で使います）" in assertFailsWith<IllegalArgumentException> { run(def, "a: 1", check = null) }.message!!,
        )
        // 書いた時点で分かる形の誤りは、読み込みエラー
        for (written in listOf("abc", "[a]", "")) {
            val message = assertFailsWith<IllegalStateException> { parse("id: t\nbuild: { ${d}fieldIssues: $written }") }.message!!
            assertEquals("transform.build.${d}fieldIssues は {field: 項目の定義, value: 値, schemas: […], warnings: true} で書きます（field は必須）", message)
        }
        // ほかの指示とは並べられない（${d}when だけ添えられる）
        assertEquals(
            "transform.build: ${d}fieldIssues と ${d}of は一緒に書けません",
            assertFailsWith<IllegalStateException> { parse("id: t\nbuild: { ${d}fieldIssues: { field: {} }, ${d}of: model }", places = setOf("model")) }.message,
        )
        // 未知の指示のエラーの「使える指示」に載る
        assertTrue("\$fieldIssues" in assertFailsWith<IllegalStateException> { parse("id: t\nbuild: { ${d}unknown: 1 }") }.message!!)
    }

    @Test
    fun `系譜は 入力の読み取りを数える`() {
        val def = parse(
            """
            id: t
            build:
              ${d}fail:
                ${d}fieldIssues:
                  field: { type: { ${d}copy: base }, pattern: { ${d}copy: set.pattern } }
                  value: { ${d}copy: set.default }
                  schemas: { ${d}each: schemas, ${d}of: model, ${d}build: { ${d}copy: declared } }
            """,
            places = setOf("model", "element"),
        )
        assertEquals(
            listOf("actions[*].base", "actions[*].set.pattern", "actions[*].set.default", "schemas", "schemas[*].declared"),
            TransformReads.of(def, mapOf("model" to emptyList(), "element" to listOf("actions", AnyIndex)), listOf("actions", AnyIndex)),
        )
    }
}
