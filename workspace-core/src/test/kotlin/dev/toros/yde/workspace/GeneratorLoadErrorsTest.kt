package dev.toros.yde.workspace

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.pretty
import dev.toros.yde.yaml.validate.Severity
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * 生成の定義の読み込みエラー: 定義が読み込めなくなる書き方（規則の `with` の予約名・YAML の構文エラー・文字で書くキーの型の違い）を、
 * 文書名と原因つきで、生成の errors と文書の検証の指摘に出す。読み込めなかった定義に依存する定義のエラーは、
 * 「定義が無い」と区別する。
 */
class GeneratorLoadErrorsTest {
    private val d = "$"

    private val next = "id: next\ndependsOn: [base]\noutput: design/next.yaml\nbuild: { value: 1 }\n"

    private fun base(name: String = "name: 基本", argument: String = "label") = """
        id: base
        $name
        output: design/base.yaml
        build: { title: { ${d}apply: one, ${d}with: { $argument: 見出し } } }
        rules:
          - id: one
            with: [$argument]
            build: { ${d}copy: ., ${d}of: $argument }
    """.trimIndent() + "\n"

    private fun store(vararg transforms: Pair<String, String>) = InMemoryDocumentStore(
        mapOf(".yde/workspace.yaml" to "ledger: [design]\n") + transforms.associate { (name, text) -> ".yde/transforms/$name" to text },
    )

    private fun errors(store: InMemoryDocumentStore, only: Set<String> = emptySet()) = Generators.plan(WorkspaceSession(store), only).errors

    /** メタスキーマを入れて検証した、transforms ゾーンの文書の指摘（文書 → 重さ・場所・文面）。 */
    private fun issues(store: InMemoryDocumentStore): Map<String, List<Triple<Severity, String, String>>> {
        val layout = WorkspaceReader.load(store).layout
        val loaded = WorkspaceReader.load(store, builtins = BuiltinSchemaResources.kernelSchemas(layout))
        return WorkspaceCheckRunner.validateAll(loaded).filterKeys { it.value.startsWith(".yde/transforms/") }
            .mapKeys { it.key.value.removePrefix(".yde/transforms/") }
            .mapValues { (_, v) -> v.issues.map { Triple(it.severity, it.path.pretty(), it.message) } }
    }

    @Test
    fun `正しい定義は エラーも指摘も無く 今までどおりに生成する`() {
        val store = store("base.yaml" to base(), "next.yaml" to next)
        val plan = Generators.plan(WorkspaceSession(store))
        assertEquals(emptyList(), plan.errors)
        assertEquals(
            mapOf("design/base.yaml" to "title: 見出し\n", "design/next.yaml" to "value: 1\n"),
            plan.outputs.associate { it.document.value to it.text.substringAfter('\n') },
        )
        assertEquals(emptyMap(), issues(store))
    }

    @Test
    fun `規則の with に予約名を書くと 規則名と予約名の一覧つきのエラーになる`() {
        val store = store("base.yaml" to base(argument = "key"), "next.yaml" to next)
        val reserved = "base.yaml.rules[0].with: 規則「one」の受け取る値の名前「key」は予約名です（予約名: key・index・position・model・element）。別の名前にします"
        assertEquals(
            listOf(reserved, "依存先の生成の定義「base」は読み込みエラーです（base.yaml。その文書のエラーを先に直します。依存している定義: next）"),
            errors(store),
        )
        // 文書の検証にも、同じ文面を、書いた場所の指摘として出す
        assertEquals(mapOf("base.yaml" to listOf(Triple(Severity.ERROR, "rules[0].with", "生成の定義を読み込めません: $reserved"))), issues(store))
        // 予約名は、繰り返しの中で使う名前と、生成が渡す場所の名前のすべて
        for (name in listOf("index", "position", "model", "element")) {
            assertEquals(
                "base.yaml.rules[0].with: 規則「one」の受け取る値の名前「$name」は予約名です（予約名: key・index・position・model・element）。別の名前にします",
                errors(store("base.yaml" to base(argument = name))).single(),
            )
        }
        assertEquals(
            "base.yaml.rules[0].with: 規則「one」の受け取る値の名前は、英字で始まる英数字で書きます: 1st",
            errors(store("base.yaml" to base().replace("with: [label]", "with: [1st]"))).first(),
        )
    }

    @Test
    fun `YAML の構文エラーの定義は 行と桁つきで報告し 黙って飛ばさない`() {
        val store = store("base.yaml" to base(name = "name: 生成入力: 画面"), "next.yaml" to next)
        assertEquals(
            listOf(
                "base.yaml: YAML の構文エラーのため、定義を読み込めません（2 行目・11 桁目「name: 生成入力: 画面」）: mapping values are not allowed here" +
                    "。値に「: 」（コロンと空白）を含めるときは、値を引用符で囲みます",
                "依存先の生成の定義「base」は読み込みエラーです（base.yaml。その文書のエラーを先に直します。依存している定義: next）",
            ),
            errors(store),
        )
        // 対象に指定したときも、「ありません」ではなく読み込みエラーと報告する
        assertEquals(
            "生成の定義「base」は読み込みエラーのため、生成できません（base.yaml。その文書のエラーを直します）",
            errors(store, setOf("base")).last(),
        )
        // 文書の検証では、YAML のパースエラーとして報告される（読み込みエラーの指摘は重ねない）
        assertEquals(emptyMap(), issues(store))
        assertEquals(setOf(DocumentId(".yde/transforms/base.yaml")), WorkspaceReader.load(store).parseErrors.keys)
        // ほかの構文エラー（閉じていない [）も、行と桁つき
        val open = errors(store("base.yaml" to "id: base\noutput: design/base.yaml\nbuild: { value: [a, b }\n")).single()
        assertTrue(open.startsWith("base.yaml: YAML の構文エラーのため、定義を読み込めません（3 行目・"), open)
    }

    @Test
    fun `ID が分からない読み込みエラーの文書があれば 依存先が無いエラーに添える`() {
        val broken = "name: 生成入力: 画面\nid: base\n"
        // id の行より前で読めなくなっても、id の行が読めれば、依存先は読み込みエラーと報告する
        assertEquals(
            "依存先の生成の定義「base」は読み込みエラーです（broken.yaml。その文書のエラーを先に直します。依存している定義: next）",
            errors(store("broken.yaml" to broken, "next.yaml" to next)).last(),
        )
        assertEquals(
            "依存先の生成の定義「base」がありません（依存している定義: next）。読み込みエラーの文書があります（broken.yaml）。その文書の定義なら、先にそのエラーを直します",
            errors(store("broken.yaml" to "name: 生成入力: 画面\n", "next.yaml" to next)).last(),
        )
        // 読み込みエラーの文書が無ければ、定義が無いことだけを報告する
        assertEquals(listOf("依存先の生成の定義「base」がありません（依存している定義: next）"), errors(store("next.yaml" to next)))
    }

    @Test
    fun `ID の分かる読み込みエラーの文書は 本当に無い依存先のエラーに挙げない`() {
        val nothing = "id: lonely\ndependsOn: [nothing]\noutput: design/lonely.yaml\nbuild: { value: 1 }\n"
        val missing = "依存先の生成の定義「nothing」がありません（依存している定義: lonely）"
        // 読み込みエラーの定義（予約名）と YAML の構文エラーの定義は、どちらも id が読める。無い依存先「nothing」の定義ではないので、添えない
        val reserved = store("base.yaml" to base(argument = "key"), "broken.yaml" to "id: other\nname: 生成入力: 画面\n", "lonely.yaml" to nothing)
        assertEquals(missing, errors(reserved).last())
        assertEquals(3, errors(reserved).size, errors(reserved).toString())
        // 対象に指定した ID が無いときも同じ
        assertEquals("生成の定義「nothing」がありません（ある定義: lonely）", errors(reserved, setOf("nothing")).last())
        // ID が分からない文書（YAML の構文エラーで id の行が無い・id の無い定義）だけを添える
        val unidentified = store(
            "base.yaml" to base(argument = "key"), "broken.yaml" to "name: 生成入力: 画面\n",
            "anonymous.yaml" to "output: design/anonymous.yaml\nbuild: { value: 1 }\n", "lonely.yaml" to nothing,
        )
        assertEquals(
            "$missing。読み込みエラーの文書があります（broken.yaml, anonymous.yaml）。その文書の定義なら、先にそのエラーを直します",
            errors(unidentified).last(),
        )
    }

    @Test
    fun `YAML の構文エラーの規則ライブラリを uses に書くと 無い場合と区別して 読み込みエラーと報告する`() {
        val using = "id: using\nuses: [lib-broken]\noutput: design/using.yaml\nbuild: { value: 1 }\n"
        val yaml = "lib-broken.yaml: YAML の構文エラーのため、定義を読み込めません（3 行目・12 桁目「name: 共通の規則: 画面」）: mapping values are not allowed here" +
            "。値に「: 」（コロンと空白）を含めるときは、値を引用符で囲みます"
        val broken = store("lib-broken.yaml" to "kind: library\nid: lib-broken\nname: 共通の規則: 画面\nrules: [{ id: r, build: 1 }]\n", "using.yaml" to using)
        val refused = "using.yaml.uses: 規則ライブラリ「lib-broken」は読み込みエラーです（lib-broken.yaml。その文書のエラーを先に直します）"
        assertEquals(listOf(yaml, refused), errors(broken))
        // 文書の検証でも、取り込む側の定義に同じ文面が出る（規則ライブラリの文書は、YAML のパースエラーとして報告される）
        assertEquals(mapOf("using.yaml" to listOf(Triple(Severity.ERROR, "uses", "生成の定義を読み込めません: $refused"))), issues(broken))
        // id の行が読めない文書は、どの ID の文書か分からないので、「ありません」に読み込みエラーの文書を添える
        val unidentified = store("lib-broken.yaml" to "kind: library\nname: 共通の規則: 画面\n", "using.yaml" to using)
        assertEquals(
            "using.yaml.uses: 規則ライブラリ「lib-broken」がありません（ある規則ライブラリ: なし）。読み込みエラーの文書があります（lib-broken.yaml）。" +
                "その文書の規則ライブラリなら、先にそのエラーを直します",
            errors(unidentified).last(),
        )
        // 読み込みエラーの文書が無ければ、今までどおり「ありません」だけ
        assertEquals(listOf("using.yaml.uses: 規則ライブラリ「lib-broken」がありません（ある規則ライブラリ: なし）"), errors(store("using.yaml" to using)))
    }

    @Test
    fun `文字で書くキーにマップや配列を書くと 場所つきのエラーになる`() {
        val mapped = store("base.yaml" to base().replace("name: 基本", "name:\n  生成入力: 画面"), "next.yaml" to next)
        val message = "base.yaml.name は文字列で書きます（マップになっています。値に「: 」（コロンと空白）や、先頭に「[」「{」を含めるときは、値を引用符で囲みます）"
        assertEquals(
            listOf(message, "依存先の生成の定義「base」は読み込みエラーです（base.yaml。その文書のエラーを先に直します。依存している定義: next）"),
            errors(mapped),
        )
        assertTrue(Triple(Severity.ERROR, "name", "生成の定義を読み込めません: $message") in issues(mapped).getValue("base.yaml"), issues(mapped).toString())
        assertEquals(
            "base.yaml.output は文字列で書きます（配列になっています。値に「: 」（コロンと空白）や、先頭に「[」「{」を含めるときは、値を引用符で囲みます）",
            errors(store("base.yaml" to "id: base\noutput: [design/base.yaml]\nbuild: { value: 1 }\n")).single(),
        )
        // 数値・真偽値は、今までどおり文字として読む
        assertEquals(emptyList(), errors(store("base.yaml" to "id: base\nname: 2024\ndescription: true\noutput: design/base.yaml\nbuild: { value: 1 }\n")))
    }

    @Test
    fun `取り込めない定義と ID の重複も 文書の検証に出る`() {
        val library = "kind: library\nid: lib\nrules: [{ id: r, with: [index], build: 1 }]\n"
        val using = "id: using\nuses: [lib]\noutput: design/using.yaml\nbuild: { value: 1 }\n"
        val copy = "id: next\noutput: design/copy.yaml\nbuild: { value: 2 }\n"
        val found = issues(store("lib.yaml" to library, "using.yaml" to using, "next.yaml" to next.replace("dependsOn: [base]\n", ""), "copy.yaml" to copy))
        assertEquals(setOf("lib.yaml", "using.yaml", "next.yaml", "copy.yaml"), found.keys)
        assertEquals(
            listOf(Triple(Severity.ERROR, "rules[0].with", "生成の定義を読み込めません: lib.yaml（規則ライブラリ）.rules[0].with: 規則「r」の受け取る値の名前「index」は予約名です（予約名: key・index・position・model・element）。別の名前にします")),
            found.getValue("lib.yaml"),
        )
        assertEquals(
            listOf(Triple(Severity.ERROR, "uses", "生成の定義を読み込めません: using.yaml.uses: 規則ライブラリ「lib」にエラーがあるため、取り込めません（規則ライブラリのエラーを先に直します）")),
            found.getValue("using.yaml"),
        )
        for (name in listOf("next.yaml", "copy.yaml")) {
            assertEquals(listOf(Triple(Severity.ERROR, "id", "生成の定義を読み込めません: 生成の定義ID「next」が重複しています（copy.yaml, next.yaml）")), found.getValue(name))
        }
    }
}
