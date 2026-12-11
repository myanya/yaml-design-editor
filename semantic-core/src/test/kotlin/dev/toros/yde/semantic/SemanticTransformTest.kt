package dev.toros.yde.semantic

import dev.toros.yde.yaml.model.DocumentId
import dev.toros.yde.yaml.model.YNode
import dev.toros.yde.yaml.model.parseYPath
import dev.toros.yde.semantic.schema.EntityDecl
import dev.toros.yde.semantic.schema.SchemaTreeParser
import dev.toros.yde.semantic.schema.TransformDef
import dev.toros.yde.yaml.YamlIO
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * 「YAML から YAML への変換」（P27 段C。計算体系の6つ目の体系「組み立て」）: 選ぶ × 組み立てる ×（入れ子には）規則を子に当てる。
 * semantic-core 単体で「変換の定義 → 出力の項と出どころ」が閉じることを固定する。
 */
class SemanticTransformTest {

    private fun def(yaml: String): TransformDef = TransformDef.parse(YamlIO.parseToRaw(yaml.trimIndent()))

    private fun plain(node: YNode?): Any? = node?.let { YamlIO.toAny(it) }

    private fun expected(yaml: String): Any? = YamlIO.parseToRaw(yaml.trimIndent())

    // ---------------------------------------------------------------- ビューの行（レポートの $view）

    @Test
    fun `view はビューの行を受け取り where で絞り one なら最初の 1 行`() {
        val transform = def(
            """
            id: t
            params: [month]
            build:
              all: { ${'$'}view: sales }
              one: { ${'$'}view: sales, ${'$'}where: [{ path: id, equals: ${'$'}month }], ${'$'}one: true }
              none: { ${'$'}view: sales, ${'$'}where: [{ path: id, equals: 2000-01 }], ${'$'}one: true }
            """
        )
        val rows = YamlIO.parse("- { id: 2026-09, values: { 合計: 100 } }\n- { id: 2026-10, values: { 合計: 200 } }")
        val result = SemanticTransform.run(transform, YamlIO.parse("{}"), params = mapOf("month" to "2026-10"), views = { id, _ -> rows.takeIf { id == "sales" } })
        assertEquals(
            expected(
                """
                all:
                  - { id: 2026-09, values: { 合計: 100 } }
                  - { id: 2026-10, values: { 合計: 200 } }
                one: { id: 2026-10, values: { 合計: 200 } }
                """
            ),
            plain(result.term),
        )
        // 無いビューは誤り、$one の書き方の誤りは定義エラー
        assertFailsWith<IllegalStateException> { SemanticTransform.run(transform, YamlIO.parse("{}"), params = mapOf("month" to "2026-10")) }
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { x: { ${'$'}view: sales, ${'$'}one: 1 } }") }
    }

    @Test
    fun `view の params は書いた場所で組み立てて ビューの受け取る値として供給元へ渡す 無い値と空の文字は null`() {
        val d = "${'$'}"
        val transform = def(
            """
            id: t
            params: [owner]
            build:
              # 繰り返しの要素ごとに、要素の値をビューへ渡す（繰り返しの源のビューの行も、繰り返しを書いた場所で組み立てる）
              byItem:
                ${d}each: items
                ${d}build:
                  rows: { ${d}view: tasks, ${d}params: { entity: { ${d}copy: id }, owner: ${d}owner } }
                  each:
                    ${d}each: { ${d}view: tasks, ${d}params: { entity: { ${d}copy: id } } }
                    ${d}build: { ${d}copy: id }
              # 値が無い・空の文字は null（渡さない＝絞らない）
              missing: { ${d}view: tasks, ${d}params: { entity: { ${d}copy: nothing }, owner: "" } }
            """
        )
        val calls = mutableListOf<Pair<String, Map<String, String?>>>()
        val result = SemanticTransform.run(
            transform, YamlIO.parse("{ items: [{ id: E-1 }, { id: E-2 }] }"), params = mapOf("owner" to "me"),
            views = { id, given -> calls += id to given; YamlIO.parse("- { id: " + (given["entity"] ?: "all") + " }") },
        )
        assertEquals(
            expected(
                """
                byItem:
                  - { rows: [{ id: E-1 }], each: [E-1] }
                  - { rows: [{ id: E-2 }], each: [E-2] }
                missing: [{ id: all }]
                """
            ),
            plain(result.term),
        )
        assertEquals(
            listOf(
                "tasks" to mapOf("entity" to "E-1", "owner" to "me"), "tasks" to mapOf("entity" to "E-1"),
                "tasks" to mapOf("entity" to "E-2", "owner" to "me"), "tasks" to mapOf("entity" to "E-2"),
                "tasks" to mapOf("entity" to null, "owner" to null),
            ),
            calls,
        )
        // 渡す値の出どころは記録しない（値は出力ではない）
        assertTrue(result.origins.none { it.output.firstOrNull() == "missing" })
        // $params の無い $view は、空の受け取る値で呼ぶ（いままでどおり）
        val none = mutableListOf<Map<String, String?>>()
        SemanticTransform.run(def("id: t\nbuild: { x: { ${d}view: tasks } }"), YamlIO.parse("{}"), views = { _, given -> none += given; YamlIO.parse("[]") })
        assertEquals(listOf(emptyMap<String, String?>()), none)
        // 配列・マップは渡せない（評価のエラー）
        assertFailsWith<IllegalStateException> {
            SemanticTransform.run(
                def("id: t\nbuild: { x: { ${d}view: tasks, ${d}params: { entity: { ${d}copy: items } } } }"),
                YamlIO.parse("{ items: [a, b] }"), views = { _, _ -> YamlIO.parse("[]") },
            )
        }
        // 書き方の誤り: マップでない・空・名前の形・$view 以外に添える・宣言していない受け取る値
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { x: { ${d}view: tasks, ${d}params: [entity] } }") }
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { x: { ${d}view: tasks, ${d}params: {} } }") }
        assertFailsWith<IllegalArgumentException> { def("id: t\nbuild: { x: { ${d}view: tasks, ${d}params: { 1st: a } } }") }
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { x: { ${d}copy: id, ${d}params: { entity: a } } }") }
        assertFailsWith<IllegalArgumentException> { def("id: t\nbuild: { x: { ${d}view: tasks, ${d}params: { entity: ${d}undeclared } } }") }
    }

    @Test
    fun `where の比較値の copy は 行の中のパスか of で読む場所を書く 行の外を読むつもりの書き方は定義エラー`() {
        val d = "${'$'}"
        val rows = YamlIO.parse("- { id: T-1, values: { 名前: 一覧, 別名: T-1 } }\n- { id: T-2, values: { 名前: 詳細, 別名: 詳細 } }")
        fun run(transform: TransformDef) = plain(SemanticTransform.run(transform, YamlIO.parse("{ items: [{ ref: T-2 }, { ref: T-9 }] }"), views = { id, _ -> rows.takeIf { id == "tables" } }).term)
        // 正しい書き方: 繰り返しの要素に名前を付け、規則が受け取った値を $of で読む
        val correct = def(
            """
            id: t
            build:
              found:
                ${d}each: items
                ${d}bind: item
                ${d}build:
                  ref: { ${d}copy: ref }
                  name: { ${d}apply: name-of, ${d}with: { ref: { ${d}copy: ref } } }
                  rows: { ${d}view: tables, ${d}where: [{ path: id, equals: { ${d}copy: ref, ${d}of: item } }] }
            rules:
              - id: name-of
                with: [ref]
                build:
                  ${d}first:
                    - ${d}each: { ${d}view: tables, ${d}where: { path: id, equals: { ${d}copy: ., ${d}of: ref } } }
                      ${d}build: { ${d}copy: values.名前 }
            """
        )
        assertEquals(
            expected(
                """
                found:
                  - { ref: T-2, name: [詳細], rows: [{ id: T-2, values: { 名前: 詳細, 別名: 詳細 } }] }
                  - { ref: T-9, name: [], rows: [] }
                """
            ),
            run(correct),
        )
        // 行に無い名前（{$copy: ref}）と行そのもの（{$copy: .}）は、行の外の値を読むつもりの書き方で、条件に合う行が黙って 0 件になっていた。読み込みの段階で止める
        fun message(where: String) = assertFailsWith<IllegalStateException> {
            def("id: t\nbuild: { found: { ${d}each: items, ${d}build: { rows: { ${d}view: tables, ${d}where: $where } } } }")
        }.message
        fun tail(written: String) = "${d}where の比較値の {${d}copy: $written} は、絞り込むビューの行（id・title・key・cells・values）の中のパスではありません。" +
            "行の外の値と比べるには ${d}of が必要です。どこから読むかを ${d}of: 名前（規則の with の名前・${d}bind の名前・渡される場所の名前）で書きます（例 {${d}copy: ., ${d}of: ref}）。" +
            "同じ行の列と比べるなら、values.列名 のように行の中のパスを書きます（例 {${d}copy: values.列名}）"
        assertEquals("transform.build.found.${d}build.rows.${d}where[0]: ${tail("ref")}", message("[{ path: id, equals: { ${d}copy: ref } }]"))
        assertEquals("transform.build.found.${d}build.rows.${d}where: ${tail(".")}", message("{ path: id, notEquals: { ${d}copy: . } }"))
        assertEquals("transform.build.found.${d}build.rows.${d}where[1]: ${tail("ref.id")}", message("[{ path: id, exists: true }, { or: [{ path: id, equals: a }, { path: id, oneOf: [b, { ${d}copy: ref.id }] }] }]"))
        // 行は配列ではないので、番号から始まるパスも行の中のパスではない
        assertEquals("transform.build.found.${d}build.rows.${d}where[0]: ${tail("[0]")}", message("[{ path: id, equals: { ${d}copy: \"[0]\" } }]"))
        // 規則の中と、繰り返しの源（$each: {$view, $where}）でも同じ
        val inRule = assertFailsWith<IllegalStateException> {
            def("id: t\nbuild: { x: 1 }\nrules:\n  - id: r\n    with: [ref]\n    build: { ${d}each: { ${d}view: tables, ${d}where: [{ path: id, equals: { ${d}copy: ref } }] }, ${d}build: { ${d}copy: id } }")
        }.message
        assertEquals("transform.rules[0].build.${d}each.${d}where[0]: ${tail("ref")}", inRule)
        // 同じ行の列と比べる: 比較値の $copy に行の中のパス（id・title・key・cells・values から始まる）を書く。$of は要らない
        val sameRow = def(
            """
            id: t
            build:
              same: { ${d}view: tables, ${d}where: [{ path: id, equals: { ${d}copy: values.別名 } }] }
              differs: { ${d}each: { ${d}view: tables, ${d}where: { path: values.名前, notEquals: { ${d}copy: values.別名 } } }, ${d}build: { ${d}copy: id } }
              byId: { ${d}each: { ${d}view: tables, ${d}where: [{ path: values.別名, equals: { ${d}copy: id } }] }, ${d}build: { ${d}copy: id } }
              byCell: { ${d}each: { ${d}view: tables, ${d}where: [{ path: id, equals: { ${d}copy: "cells[1].value" } }] }, ${d}build: { ${d}copy: id } }
            """
        )
        assertEquals(
            expected(
                """
                same: [{ id: T-1, values: { 名前: 一覧, 別名: T-1 } }]
                differs: [T-1]
                byId: [T-1]
                byCell: []
                """
            ),
            run(sameRow),
        )
        // $each と $build の $when でも絞れる（$build の中では行がいまの場所）
        val sameRowWhen = def("id: t\nbuild: { same: { ${d}each: { ${d}view: tables }, ${d}build: { ${d}when: [{ path: id, equals: { ${d}copy: values.別名 } }], ${d}then: { ${d}copy: id } } } }")
        assertEquals(expected("same: [T-1]"), run(sameRowWhen))
        // 比較値に書ける形は、決まった値・受け取った値（$名前）・{$copy, $of} だけ（$format などは今までどおり定義エラー）
        assertFailsWith<IllegalArgumentException> { def("id: t\nbuild: { rows: { ${d}view: tables, ${d}where: [{ path: id, equals: { ${d}format: \"T-{n}\" } }] } }") }
    }

    @Test
    fun `each の源にビューの行を書くと 行を 1 行ずつ いまの場所にして組み立てる`() {
        val transform = def(
            """
            id: t
            build:
              themes:
                ${'$'}each: { ${'$'}view: themes, ${'$'}where: [{ path: values.状態, notEquals: done }] }
                ${'$'}build:
                  id: { ${'$'}copy: id }
                  items:
                    ${'$'}each: values.項目
                    ${'$'}build:
                      ${'$'}first:
                        - { ${'$'}when: { path: state, equals: done }, ${'$'}then: { ${'$'}format: "{id} ✅ {date}" } }
                        - { ${'$'}format: "{id} 📋" }
            """
        )
        val rows = YamlIO.parse(
            """
            - { id: P1, values: { 状態: done, 項目: [] } }
            - { id: P2, values: { 状態: todo, 項目: [ { id: R2-01, state: done, date: 2026-11-08 }, { id: R2-02, state: todo } ] } }
            """.trimIndent()
        )
        val result = SemanticTransform.run(transform, YamlIO.parse("{}"), views = { id, _ -> rows.takeIf { id == "themes" } })
        assertEquals(expected("themes:\n  - { id: P2, items: [\"R2-01 ✅ 2026-11-08\", \"R2-02 📋\"] }"), plain(result.term))
        // 源のビューの行に of / in・$one は書けない
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { x: { ${'$'}each: { ${'$'}view: v, ${'$'}one: true }, ${'$'}build: { ${'$'}copy: id } } }") }
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { x: { ${'$'}each: { ${'$'}view: v }, ${'$'}of: a, ${'$'}build: { ${'$'}copy: id } } }") }
    }

    // ---------------------------------------------------------------- 呼び出し側が渡した項1つを変換する

    @Test
    fun `ひな型は書いたとおりに出力され 値が得られない項目は落ちる`() {
        val transform = def(
            """
            id: t
            build:
              title: { ${'$'}copy: name }
              owner: { ${'$'}copy: owner }          # 入力に無い → キーごと落ちる
              fixed: 決まった値
              nested:
                tags: { ${'$'}copy: tags }          # 部分木をそのまま写す
              list: [ 1, { ${'$'}copy: missing }, 3 ]
            """
        )
        val result = SemanticTransform.run(transform, YamlIO.parse("name: 予約\ntags: [a, b]"))
        assertEquals(
            expected(
                """
                title: 予約
                fixed: 決まった値
                nested: { tags: [a, b] }
                list: [1, 3]
                """
            ),
            plain(result.term),
        )
    }

    @Test
    fun `写した部分木は入力と別の項で 入力は書き換わらない`() {
        val input = YamlIO.parse("tags: [a, b]")
        val result = SemanticTransform.run(def("id: t\nbuild: { ${'$'}copy: tags }"), input)
        ((result.term as YNode.Seq).items[0] as YNode.Scalar).value = "changed"
        assertEquals(listOf("a", "b"), plain(input.let { (it as YNode.Map).entries["tags"] }))
    }

    @Test
    fun `条件 最初に得られた値 辞書での置き換え 文字のひな型`() {
        val transform = def(
            """
            id: t
            params: [reached]
            build:
              type: { ${'$'}map: { ${'$'}copy: type }, ${'$'}using: { id: string, ref: string } }
              kept: { ${'$'}map: { ${'$'}copy: other }, ${'$'}using: { id: string } }
              required:
                ${'$'}first:
                  - { ${'$'}when: { path: required, equals: true }, ${'$'}then: true }
                  - { ${'$'}when: { path: requiredFrom, oneOf: ${'$'}reached }, ${'$'}then: true }
              heading: { ${'$'}format: "{key}（{type}）" }
              broken: { ${'$'}format: "{nothing}" }       # 埋まらない穴がある → 無い
              only-when-ref:
                ${'$'}when: [ { path: type, equals: ref }, { not: { path: key, startsWith: x } } ]
                relation: { ${'$'}copy: relation }
            """
        )
        fun run(input: String, reached: List<String>) =
            plain(SemanticTransform.run(transform, YamlIO.parse(input), params = mapOf("reached" to reached)).term)
        assertEquals(
            expected("{ type: string, kept: enum, required: true, heading: owner（ref）, only-when-ref: { relation: owns } }"),
            run("key: owner\ntype: ref\nother: enum\nrequiredFrom: 詳細設計\nrelation: owns", listOf("基本設計", "詳細設計")),
        )
        // フェーズに達していなければ必須にならない・条件に合わないマップは、キーごと出ない
        assertEquals(
            expected("{ type: string, heading: xid（id） }"),
            run("key: xid\ntype: id\nrequiredFrom: 詳細設計", listOf("基本設計")),
        )
    }

    @Test
    fun `繰り返しと 規則を子に当てる再帰で 深さの決まっていない木を変換できる`() {
        // 入れ子の項目の木（スキーマの形）を、型の置き換えと不要なキーの削除つきで写す
        val transform = def(
            """
            id: t
            build: { ${'$'}apply: field }
            rules:
              - id: field
                build:
                  key: { ${'$'}copy: key }
                  type: { ${'$'}map: { ${'$'}copy: type }, ${'$'}using: { id: string, ref: string } }
                  fields: { ${'$'}each: fields, ${'$'}apply: field }
                  item: { ${'$'}apply: field, ${'$'}at: item }
                  cases: { ${'$'}eachEntry: cases, ${'$'}build: { ${'$'}each: ., ${'$'}apply: field } }
            """
        )
        val input = YamlIO.parse(
            """
            type: object
            fields:
              - { key: id, type: id, role: title }
              - key: kind
                type: enum
                cases:
                  manual: [ { key: assignee, type: ref, relation: assigned } ]
              - key: steps
                type: array
                item:
                  type: object
                  fields:
                    - key: uses
                      type: array
                      item: { type: ref, relation: uses }
            """.trimIndent()
        )
        assertEquals(
            expected(
                """
                type: object
                fields:
                  - { key: id, type: string }
                  - key: kind
                    type: enum
                    cases:
                      manual: [ { key: assignee, type: string } ]
                  - key: steps
                    type: array
                    item:
                      type: object
                      fields:
                        - key: uses
                          type: array
                          item: { type: string }
                """
            ),
            plain(SemanticTransform.run(transform, input).term),
        )
    }

    @Test
    fun `同じ名前の規則は 上から順に条件を調べて最初に合ったものを使う`() {
        val transform = def(
            """
            id: t
            build: { ${'$'}each: items, ${'$'}apply: item }
            rules:
              - id: item
                when: { path: kind, equals: special }
                build: { special: { ${'$'}copy: name } }
              - id: item
                when: { path: name, exists: true }
                build: { plain: { ${'$'}copy: name }, at: ${'$'}index }
            """
        )
        val input = YamlIO.parse("items:\n  - { name: a }\n  - { name: b, kind: special }\n  - { other: c }")
        // どの規則の条件にも合わない要素は「無い」＝配列から飛ばされる
        assertEquals(expected("[ { plain: a, at: 0 }, { special: b } ]"), plain(SemanticTransform.run(transform, input).term))
    }

    @Test
    fun `入力が並びの 1 件なら その番号を index と position で読める`() {
        val transform = def("id: t\nbuild: { name: { ${'$'}copy: . }, at: ${'$'}index, pos: ${'$'}position }")
        val result = SemanticTransform.run(transform, YamlIO.parse("炎"), loop = mapOf("index" to 2, "position" to 3))
        assertEquals(expected("{ name: 炎, at: 2, pos: 3 }"), plain(result.term))
        // 繰り返しの名前でないものは渡せない（受け取る値は params で宣言する）
        assertFailsWith<IllegalStateException> { SemanticTransform.run(transform, YamlIO.parse("炎"), loop = mapOf("month" to 1)) }
    }

    @Test
    fun `zip は並んだ配列を同じ番号で 1 行にまとめ 条件の path に番号を書ける`() {
        // 能力値ごとの並び（0 番目は使わない）を、レベルごとの行に組み替える
        val transform = def(
            """
            id: t
            build:
              rows:
                ${'$'}zip: { mhp: "params[0]", atk: "params[1]" }
                ${'$'}build:
                  ${'$'}when: { path: ${'$'}index, gt: 0 }
                  ${'$'}then: { level: ${'$'}index, mhp: { ${'$'}copy: mhp }, atk: { ${'$'}copy: atk } }
              pairs: { ${'$'}zip: { name: names, motion: motions }, ${'$'}apply: pair }
            rules:
              - { id: pair, when: { path: name, empty: false }, build: { name: { ${'$'}copy: name }, type: { ${'$'}copy: motion.type } } }
            """
        )
        val input = YamlIO.parse("params: [[0, 450, 480], [9, 16, 18]]\nnames: ['', 剣]\nmotions: [{ type: 0 }, { type: 1 }, { type: 2 }]")
        val result = SemanticTransform.run(transform, input, DocumentId("in.yaml"))
        assertEquals(
            expected("{ rows: [ { level: 1, mhp: 450, atk: 16 }, { level: 2, mhp: 480, atk: 18 } ], pairs: [ { name: 剣, type: 1 } ] }"),
            plain(result.term),
        )
        // 行の中のパスは元の配列の場所を指す（出どころ）。長い方に合わせ、足りない名前は行に無い（3 番目の motion だけの行は条件で落ちる）
        val origins = result.origins.associate { it.output to it.path }
        assertEquals(parseYPath("params[0][2]"), origins[parseYPath("rows[1].mhp")])
        assertEquals(parseYPath("motions[1].type"), origins[parseYPath("pairs[0].type")])
        // どの名前も配列でなければ「無い」・書き方の誤りは読み込みで分かる
        assertEquals(expected("{}"), plain(SemanticTransform.run(transform, YamlIO.parse("other: 1")).term))
        val error = assertFailsWith<IllegalStateException> { def("id: t\nbuild: { ${'$'}zip: params, ${'$'}build: { a: 1 } }") }
        assertTrue("行の名前: 配列のパス" in error.message.orEmpty(), error.message)
        val undeclared = assertFailsWith<IllegalArgumentException> { def("id: t\nbuild: { ${'$'}when: { path: ${'$'}month, equals: 1 }, ${'$'}then: 1 }") }
        assertTrue("「${'$'}month」" in undeclared.message.orEmpty(), undeclared.message)
    }

    @Test
    fun `extract で文字の一部を取り出し number で数にする`() {
        val transform = def(
            """
            id: t
            build:
              id: { ${'$'}number: { ${'$'}value: { extract: [ { path: id }, "[0-9]+${'$'}" ] } } }
              kind: { ${'$'}value: { extract: [ { path: id }, "^([A-Z]+)-" ] } }
              none: { ${'$'}value: { extract: [ { path: id }, "^X" ] } }
            """
        )
        // 番号は 0 詰めを落とした数の項。括弧があれば中身。合わなければ「無い」でキーごと落ちる
        assertEquals(expected("{ id: 10, kind: SKL }"), plain(SemanticTransform.run(transform, YamlIO.parse("id: SKL-0010")).term))
        val error = assertFailsWith<IllegalStateException> { def("id: t\nbuild: { ${'$'}value: { extract: [ { path: id }, \"[\" ] } }") }
        assertTrue("正規表現として読めません" in error.message.orEmpty(), error.message)
    }

    @Test
    fun `配列をつなげる 出力のキーをドル記号で始める`() {
        val transform = def(
            """
            id: t
            build:
              ${'$'}${'$'}ref: { ${'$'}copy: ${'$'}${'$'}ref }
              literal: ${'$'}${'$'}not-a-param
              fields:
                ${'$'}concat:
                  - [ { key: to } ]
                  - { ${'$'}each: fields, ${'$'}build: { key: { ${'$'}copy: key } } }
                  - { ${'$'}copy: more }
            """
        )
        val result = SemanticTransform.run(transform, YamlIO.parse("${'$'}ref: step\nfields: [ { key: a } ]\nmore: [ { key: z } ]"), DocumentId("in.yaml"))
        assertEquals(
            expected("{ \"${'$'}ref\": step, literal: \"${'$'}not-a-param\", fields: [ { key: to }, { key: a }, { key: z } ] }"),
            plain(result.term),
        )
        // 出どころ: つなげた後の番号で、入力の場所を指す（まるごと写した配列は、要素ごとに）
        val origins = result.origins.associate { it.output to it.path }
        assertEquals(parseYPath("fields[0].key"), origins[parseYPath("fields[1].key")])
        assertEquals(parseYPath("more[0]"), origins[parseYPath("fields[2]")])
        assertTrue(result.origins.all { it.document == DocumentId("in.yaml") })
    }

    @Test
    fun `規則を同じ場所へ当て続ける定義は 止まらずに回る前に定義エラーになる`() {
        val transform = def(
            """
            id: t
            build: { ${'$'}apply: a }
            rules:
              - { id: a, build: { x: { ${'$'}apply: b } } }
              - { id: b, build: { y: { ${'$'}apply: a } } }
            """
        )
        val error = assertFailsWith<IllegalStateException> { SemanticTransform.run(transform, YamlIO.parse("k: v")) }
        assertTrue("もう一度当てています" in error.message.orEmpty(), error.message)
    }

    @Test
    fun `定義の誤りは 読み込みの段階で分かる`() {
        fun failure(yaml: String): String = assertFailsWith<IllegalStateException> { def(yaml) }.message.orEmpty()
            .ifEmpty { error("メッセージがありません") }
        fun illegal(yaml: String): String = assertFailsWith<IllegalArgumentException> { def(yaml) }.message.orEmpty()
        assertTrue("規則「nothing」" in illegal("id: t\nbuild: { ${'$'}apply: nothing }"))
        assertTrue("params に宣言されていません" in illegal("id: t\nbuild: { v: ${'$'}undeclared }"))
        assertTrue("未知の指示" in failure("id: t\nbuild: { ${'$'}copi: name }"))
        assertTrue("一緒に書けません" in failure("id: t\nbuild: { ${'$'}copy: name, other: 1 }"))
        assertTrue("一緒に書けません" in failure("id: t\nbuild: { ${'$'}copy: name, ${'$'}first: [1] }"))
        assertTrue("from のクエリで付けた名前ではありません" in illegal("id: t\nbuild: { ${'$'}copy: name, ${'$'}of: scr }"))
        // 受け取らない値を渡すのも誤り
        assertFailsWith<IllegalStateException> {
            SemanticTransform.run(def("id: t\nbuild: { v: 1 }"), YamlIO.parse("k: v"), params = mapOf("extra" to 1))
        }
    }

    // ---------------------------------------------------------------- クエリで選んだ行ごとに組み立てる

    private val schema = SchemaTreeParser.parse(
        """
        id: node
        root:
          type: object
          fields:
            - { key: id, type: id }
            - { key: name, type: string }
            - key: uses
              type: array
              item: { type: ref, relation: uses }
            - key: items
              type: array
              item:
                type: object
                fields:
                  - { key: label, type: string }
        """.trimIndent(),
        fallbackId = "node",
    )

    private val detailSchema = SchemaTreeParser.parse(
        "id: detail\nroot:\n  type: object\n  fields:\n    - { key: id, type: id }\n    - key: items\n      type: array\n      item:\n        type: object\n        fields:\n          - { key: label, type: string }",
        fallbackId = "detail",
    )

    private val entities = listOf(
        EntityDecl(type = "screen", idPattern = "SCR-*", defines = true),
        EntityDecl(type = "usecase", idPattern = "UC-*", defines = true),
    )

    private val trees = linkedMapOf(
        "screens/a.yaml" to ("node" to "id: SCR-A\nname: 一覧画面\nuses: [UC-1, UC-2]"),
        "screens/b.yaml" to ("node" to "id: SCR-B\nname: 登録画面\nuses: [UC-1]"),
        "ucs/1.yaml" to ("node" to "id: UC-1\nname: 予約する"),
        "ucs/2.yaml" to ("node" to "id: UC-2\nname: 取り消す"),
        // 同じ画面の詳細文書（同じ ID の、もう1つの出現）
        "details/a.yaml" to ("detail" to "id: SCR-A\nitems:\n  - { label: 日付 }\n  - { label: 会議室 }"),
    ).mapValues { (_, v) -> v.first to YamlIO.parse(v.second) }

    private val snapshot: SemanticSnapshot = SemanticEngine.build(
        SemanticInput(
            1,
            trees.map { (name, v) ->
                val (schemaId, tree) = v
                SemanticDocument(
                    DocumentId(name), tree, if (schemaId == "node") schema else detailSchema, schemaId,
                    if (schemaId == "node") entities else listOf(EntityDecl(type = "screen", idPattern = "SCR-*", defines = false)),
                )
            },
        )
    )

    private fun runQuery(transform: TransformDef): TransformResult =
        SemanticTransform.run(transform, snapshot.ids, snapshot.refs, snapshot.graph) { trees[it.value]?.second }

    @Test
    fun `クエリで選んだ行ごとに組み立てる 平らな表も 入れ子の出力も`() {
        val transform = def(
            """
            id: t
            from:
              match:
                - node: { entity: screen, bind: scr }
                - edge: { relation: uses }
                - node: { entity: usecase, bind: uc }
            build:
              画面: { ${'$'}copy: name }                       # いまの場所＝クエリの起点の要素
              ユースケース: { ${'$'}copy: name, ${'$'}of: uc }
              項目:                                            # 同じ画面の、詳細文書の側の出現から読む
                ${'$'}each: items
                ${'$'}of: scr
                ${'$'}in: { schemaId: detail }
                ${'$'}build: { ${'$'}copy: label }
            """
        )
        val result = runQuery(transform)
        assertEquals(
            expected(
                """
                - { 画面: 一覧画面, ユースケース: 予約する, 項目: [日付, 会議室] }
                - { 画面: 一覧画面, ユースケース: 取り消す, 項目: [日付, 会議室] }
                - { 画面: 登録画面, ユースケース: 予約する }
                """
            ),
            plain(result.term),
        )
        // 出どころ: 出力の場所 → 入力の文書と場所
        val origin = result.origins.single { it.output == parseYPath("[1].項目[1]") }
        assertEquals(DocumentId("details/a.yaml"), origin.document)
        assertEquals(parseYPath("items[1].label"), origin.path)
    }

    @Test
    fun `入力の渡し方を取り違えると分かる`() {
        val query = def("id: t\nfrom: { match: [ { node: { entity: screen, bind: scr } } ] }\nbuild: { id: { ${'$'}copy: id } }")
        assertFailsWith<IllegalArgumentException> { SemanticTransform.run(query, YamlIO.parse("k: v")) }
        assertFailsWith<IllegalStateException> { runQuery(def("id: t\nbuild: { v: 1 }")) }
        assertNull(SemanticTransform.run(def("id: t\nbuild: { ${'$'}copy: nothing }"), YamlIO.parse("k: v")).term)
    }

    // ---------------------------------------------------------------- 値をそろえる指示（$date / $number / $trim）と $format の $with

    @Test
    fun `年月日と数と空白をそろえる 銀行の CSV の行を明細にする`() {
        val transform = def(
            """
            id: t
            build:
              ${'$'}when: { path: 月, exists: true }              # 月の無い行（期首の残高行）は、ひな型ごと「無い」
              ${'$'}then:
                date: { ${'$'}date: { ${'$'}format: "{年}-{月}-{日}" } }
                ym: { ${'$'}date: { ${'$'}format: "{年}-{月}-{日}" }, ${'$'}as: yyyy-MM }
                compact: { ${'$'}date: { ${'$'}copy: 取引日 }, ${'$'}as: yyyyMMdd }
                kind: { ${'$'}first: [ { ${'$'}when: { path: ご入金, exists: true }, ${'$'}then: income }, expense ] }
                amount: { ${'$'}number: { ${'$'}first: [ { ${'$'}copy: ご入金 }, { ${'$'}copy: ご出金 } ] } }
                memo: { ${'$'}trim: { ${'$'}copy: 摘要 } }
                bad: { ${'$'}date: { ${'$'}copy: 摘要 } }            # 日付として読めない → 無い
            """
        )
        val income = YamlIO.parse("年: 2021\n月: 8\n日: 21\n取引日: \"2021/8/21\"\nご入金: \"¥10,000\"\n摘要: \"振込　　　　トウキヨウ　　　\"")
        assertEquals(
            expected("""{ date: "2021-08-21", ym: "2021-08", compact: "20210821", kind: income, amount: 10000, memo: 振込 トウキヨウ }"""),
            plain(SemanticTransform.run(transform, income).term),
        )
        assertNull(SemanticTransform.run(transform, YamlIO.parse("年: 2021\n摘要: 期首")).term)
        // 出金の行は expense。▲ と全角の数字も数として読み、空白だけの摘要は「無い」
        val expense = YamlIO.parse("年: 2021\n月: 12\n日: 3\n取引日: 2021年12月3日\nご出金: \"▲１,５００\"\n摘要: \"　　\"")
        assertEquals(
            expected("""{ date: "2021-12-03", ym: "2021-12", compact: "20211203", kind: expense, amount: -1500 }"""),
            plain(SemanticTransform.run(transform, expense).term),
        )
    }

    @Test
    fun `format の with は計算した値を穴へ差し込む 場所の値より先に埋まる`() {
        val transform = def(
            """
            id: t
            build:
              file: { ${'$'}format: "book/tx/{ym}.yaml", ${'$'}with: { ym: { ${'$'}date: { ${'$'}copy: date }, ${'$'}as: yyyy-MM } } }
              prefix: { ${'$'}format: "TX-{d}-", ${'$'}with: { d: { ${'$'}date: { ${'$'}copy: date }, ${'$'}as: yyyyMMdd } } }
              same: { ${'$'}format: "{date}", ${'$'}with: { date: 上書き } }
              missing: { ${'$'}format: "{x}", ${'$'}with: { x: { ${'$'}copy: nothing } } }   # 計算できず、場所にも無い → 無い
            """
        )
        assertEquals(
            expected("""{ file: book/tx/2021-08.yaml, prefix: TX-20210821-, same: 上書き }"""),
            plain(SemanticTransform.run(transform, YamlIO.parse("date: \"2021-08-21\"")).term),
        )
        // 定義の誤り: $as は年月日の形だけ・$with は {名前: ひな型}・$date に $using は添えられない
        assertFailsWith<IllegalArgumentException> { def("id: t\nbuild: { d: { ${'$'}date: x, ${'$'}as: mm } }") }
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { d: { ${'$'}format: x, ${'$'}with: 1 } }") }
        assertFailsWith<IllegalStateException> { def("id: t\nbuild: { d: { ${'$'}date: x, ${'$'}using: { a: b } } }") }
    }
}
