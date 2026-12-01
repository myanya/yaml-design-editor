package dev.toros.yde.semantic

import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/**
 * 条件の比べる値に、配列・マップが届いたときの扱い（ローカルな名前＝`$名前` の with・`$let`・`$bind` と、場所の値＝`{$copy: パス, $of: 名前}`）。
 * - 値の配列を受け取る条件（oneOf・includesAny）は、どちらの配列も要素を並べて比べる。マップと、配列の中の配列・マップは定義のエラー
 * - 値 1 つと比べる条件（equals・notEquals・gt など）では、ローカルな名前の配列・マップも、場所の値の配列・マップも、定義のエラー
 *   （黙って「成り立たない」にしない。UX-399）。配列・マップになる値は、前に値の種類の条件（is）を並べて分ける
 * - 受け取った値（params）の配列は、今までどおり（要素を並べ、値 1 つと比べる条件は先頭の要素と比べる）
 */
class TransformConditionOperandTest {
    private val d = "$"

    private val input = "name: a\nsize: 5\ntags: [a, x]\nallowed: [a, b]\nnone: [y, z]\nlimit: 3\ntable: { a: 1 }\nnested: [a, [b]]\nmixed: [a, { b: 1 }]\nsettings: { allowed: [a, b] }"

    /** 条件を 1 つ書いて、成り立てば true、成り立たなければ null（`$let` で、入力の値にローカルな名前を付ける）。 */
    private fun holds(condition: String, params: Map<String, Any?> = emptyMap(), declared: String = ""): Any? {
        val def = TransformDef.parse(
            YamlIO.parseToRaw(
                """
                id: t
                params: [$declared]
                build:
                  ${d}let:
                    allowed: { ${d}copy: allowed }
                    none: { ${d}copy: none }
                    limit: { ${d}copy: limit }
                    table: { ${d}copy: table }
                    nested: { ${d}copy: nested }
                    settings: { ${d}copy: settings }
                    absent: { ${d}copy: missing }
                  ${d}build: { ${d}when: [$condition], ${d}then: true }
                """.trimIndent(),
            ),
        )
        return SemanticTransform.runAt(def, SemanticTransform.TemplatePlace(YamlIO.parseFirst(input)!!, null, emptyList()), params).term?.let(YamlIO::toAny)
    }

    private fun error(condition: String): String = assertFailsWith<IllegalStateException> { holds(condition) }.message!!

    @Test
    fun `oneOf と includesAny は copy の配列も 名前の配列も 要素を並べて比べる`() {
        // 4 つの書き方が同じ結果になる（今までは、{$copy} の配列は、条件もその not も成り立たなかった）
        for (operand in listOf("${d}allowed", "[${d}allowed]", "{ ${d}copy: allowed }", "[{ ${d}copy: allowed }]", "{ ${d}copy: allowed, ${d}of: settings }")) {
            assertEquals(true, holds("{ path: name, oneOf: $operand }"), operand)
            assertEquals(null, holds("{ not: { path: name, oneOf: $operand } }"), operand)
        }
        for (operand in listOf("${d}none", "[${d}none]", "{ ${d}copy: none }", "[{ ${d}copy: none }]")) {
            assertEquals(null, holds("{ path: name, oneOf: $operand }"), operand)
            assertEquals(true, holds("{ not: { path: name, oneOf: $operand } }"), operand)
        }
        // 決まった値と配列を並べて書ける
        assertEquals(true, holds("{ path: name, oneOf: [z, { ${d}copy: allowed }] }"))
        assertEquals(true, holds("{ path: name, oneOf: [{ ${d}copy: none }, a] }"))
        // スカラーの値は、今までどおり 1 つの選択肢
        assertEquals(true, holds("{ path: name, oneOf: [{ ${d}copy: name }] }"))
        // includesAny（配列の値が、どれかを要素に持つ）
        assertEquals(true, holds("{ path: tags, includesAny: { ${d}copy: allowed } }"))
        assertEquals(true, holds("{ path: tags, includesAny: ${d}allowed }"))
        assertEquals(null, holds("{ path: tags, includesAny: [{ ${d}copy: none }] }"))
        assertEquals(true, holds("{ not: { path: tags, includesAny: ${d}none } }"))
    }

    @Test
    fun `値 1 つと比べる条件に ローカルな名前の配列やマップが届くと 定義のエラーになる`() {
        // 今までは、equals: $配列 は先頭の要素とだけ比べて成り立ち、equals: $マップ は黙って成り立たなかった
        assertEquals(
            "変換「t」: 条件 {path: name, equals: …} の比べる値 ${d}allowed が配列です。equals が比べるのは、値 1 つです（配列の要素のどれかと比べるときは oneOf と書きます）。" +
                "配列・マップになる値と比べるときは、この条件の前に、値の種類の条件（is）を並べます",
            error("{ path: name, equals: ${d}allowed }"),
        )
        for (key in listOf("notEquals", "gt", "gte", "lt", "lte", "startsWith", "endsWith", "contains", "matches")) {
            assertEquals(true, "条件 {path: size, $key: …} の比べる値 ${d}allowed が配列です。$key が比べるのは、値 1 つです" in error("{ path: size, $key: ${d}allowed }"), key)
            assertEquals(true, "の比べる値 ${d}table がマップです" in error("{ path: size, $key: ${d}table }"), key)
        }
        // 否定でも、path の値が無くても（条件が決められないときも）、同じエラー
        assertEquals(true, "が配列です" in error("{ not: { path: name, equals: ${d}allowed } }"))
        assertEquals(true, "条件 {path: missing, equals: …} の比べる値 ${d}allowed が配列です" in error("{ path: missing, equals: ${d}allowed }"))
        assertEquals(true, "条件 {path: ${d}limit, gt: …} の比べる値 ${d}allowed が配列です" in error("{ path: ${d}limit, gt: ${d}allowed }"))
        // includes は値 1 つ（配列の要素のどれかは includesAny）
        assertEquals(true, "includes が比べるのは、値 1 つです（配列の要素のどれかと比べるときは includesAny と書きます）" in error("{ path: tags, includes: ${d}allowed }"))
    }

    @Test
    fun `値の配列を受け取る条件でも マップと 配列の中の配列やマップは 定義のエラーになる`() {
        // ローカルな名前でも、場所の値でも同じ
        assertEquals(
            "変換「t」: 条件 {path: name, oneOf: …} の比べる値 ${d}table がマップです。oneOf が比べるのは、値か、スカラーの値の配列です。" +
                "配列・マップになる値と比べるときは、この条件の前に、値の種類の条件（is）を並べます",
            error("{ path: name, oneOf: ${d}table }"),
        )
        assertEquals(true, "の比べる値 {${d}copy: table} がマップです" in error("{ path: name, oneOf: [z, { ${d}copy: table }] }"))
        assertEquals(true, "の比べる値 ${d}nested が配列の中に配列がある値です" in error("{ path: name, oneOf: ${d}nested }"))
        assertEquals(true, "の比べる値 {${d}copy: mixed} が配列の中にマップがある値です" in error("{ path: tags, includesAny: { ${d}copy: mixed } }"))
    }

    @Test
    fun `値 1 つと比べる条件に 場所の値の配列やマップが届いても 定義のエラーになる`() {
        // {$copy} の配列・マップも、ローカルな名前と同じ文面のエラー（比べる値は、書いたとおりの {$copy: パス, $of: 名前} で出す）。
        // 今までは、エラーにならず、条件もその not も成り立たなかった（$fail の前の条件で、違反が黙って通った）
        assertEquals(
            "変換「t」: 条件 {path: name, equals: …} の比べる値 {${d}copy: allowed} が配列です。equals が比べるのは、値 1 つです（配列の要素のどれかと比べるときは oneOf と書きます）。" +
                "配列・マップになる値と比べるときは、この条件の前に、値の種類の条件（is）を並べます",
            error("{ path: name, equals: { ${d}copy: allowed } }"),
        )
        val operands = listOf(
            "{ ${d}copy: allowed }" to "{${d}copy: allowed} が配列です",
            "{ ${d}copy: table }" to "{${d}copy: table} がマップです",
            "{ ${d}copy: allowed, ${d}of: settings }" to "{${d}copy: allowed, ${d}of: settings} が配列です",
            "{ ${d}copy: ., ${d}of: table }" to "{${d}copy: ., ${d}of: table} がマップです",
        )
        for ((operand, found) in operands) {
            for (key in listOf("equals", "notEquals", "gt", "gte", "lt", "lte", "startsWith", "endsWith", "contains", "matches")) {
                assertEquals(true, "条件 {path: name, $key: …} の比べる値 $found。$key が比べるのは、値 1 つです" in error("{ path: name, $key: $operand }"), "$key $operand")
                // 否定でも、path の値が無くても（条件が決められないときも）、同じエラー
                assertEquals(true, "の比べる値 $found" in error("{ not: { path: name, $key: $operand } }"), "not $key $operand")
                assertEquals(true, "条件 {path: missing, $key: …} の比べる値 $found" in error("{ path: missing, $key: $operand }"), "missing $key $operand")
            }
            // includes は値 1 つ（配列の要素のどれかは includesAny）
            assertEquals(true, "の比べる値 $found。includes が比べるのは、値 1 つです（配列の要素のどれかと比べるときは includesAny と書きます）" in error("{ path: tags, includes: $operand }"), operand)
        }
        // 「または」は、先に成り立つ条件があれば後ろを評価しないので、エラーにならない。先の条件が成り立たなければ、後ろの比べる値を読んでエラーになる
        assertEquals(true, holds("{ or: [{ path: name, equals: a }, { path: name, equals: { ${d}copy: table } }] }"))
        assertEquals(true, "{${d}copy: table} がマップです" in error("{ or: [{ path: name, equals: { ${d}copy: table } }, { path: name, equals: a }] }"))
    }

    @Test
    fun `値の種類の条件を前に並べると 配列やマップになる値を分けられる`() {
        // 条件は並べた順に調べ、成り立たない条件があれば、後ろの条件は評価しない
        assertEquals(null, holds("{ path: ${d}allowed, is: [string, number, boolean] }, { path: name, equals: ${d}allowed }"))
        assertEquals(null, holds("{ path: ${d}table, is: string }, { path: name, equals: ${d}table }"))
        assertEquals(true, holds("{ path: ${d}limit, is: number }, { path: size, gt: ${d}limit }"))
        // 場所の値も同じ（path で種類を調べてから、{$copy} で比べる）
        assertEquals(null, holds("{ path: allowed, is: [string, number, boolean] }, { path: name, equals: { ${d}copy: allowed } }"))
        assertEquals(null, holds("{ path: table, is: string }, { path: name, equals: { ${d}copy: table } }"))
        assertEquals(true, holds("{ path: limit, is: number }, { path: size, gt: { ${d}copy: limit } }"))
        // or は、先に成り立つ条件があれば、後ろを評価しない
        assertEquals(true, holds("{ or: [{ path: name, equals: a }, { path: name, equals: ${d}allowed }] }"))
    }

    @Test
    fun `スカラーと 無い値の扱いは変わらない`() {
        assertEquals(true, holds("{ path: size, gt: ${d}limit }"))
        assertEquals(true, holds("{ path: size, gt: { ${d}copy: limit } }"))
        assertEquals(true, holds("{ path: name, equals: { ${d}copy: name } }"))
        // 比べる値が「無い」ときは決められない（成り立たない。否定でも成り立たない）。エラーにはしない
        for (operand in listOf("${d}absent", "{ ${d}copy: missing }")) {
            assertEquals(null, holds("{ path: name, equals: $operand }"), operand)
            assertEquals(null, holds("{ not: { path: name, equals: $operand } }"), operand)
            assertEquals(null, holds("{ path: name, oneOf: [z, $operand] }"), operand)
            assertEquals(true, holds("{ path: name, oneOf: [a, $operand] }"), operand)
        }
    }

    @Test
    fun `受け取った値の配列は 今までどおり 先頭の要素と比べる`() {
        // params の配列: 値の配列を受け取る条件は要素を並べ、値 1 つと比べる条件は先頭の要素と比べる（既存の定義の結果を変えない）
        val list = mapOf("given" to listOf("a", "b"))
        assertEquals(true, holds("{ path: name, oneOf: ${d}given }", list, "given"))
        assertEquals(true, holds("{ path: name, equals: ${d}given }", list, "given"))
        assertEquals(null, holds("{ path: name, equals: ${d}given }", mapOf("given" to listOf("b", "a")), "given"))
        assertEquals(true, holds("{ path: name, notEquals: ${d}given }", mapOf("given" to listOf("b", "a")), "given"))
    }
}
