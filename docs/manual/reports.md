# レポート

レポートは、ワークスペースの YAML から Markdown などの文字の文書を作る仕組みです。
月次の売上報告のように、人に渡す文書を原本からいつでも作り直せます。出力は派生物で、原本（YAML）には書きません。

## 仕組み

「値の一式を作る → ひな形にはめ込む」の 2 段です。

1. **値の一式を作る**: 変換のひな型（[schema.md](schema.md)「変換」と同じ `$copy` / `$format` / `$value` / `$each` など）で、レポートに要る値を 1 つの項にまとめます。`{$view: ビューID}` でビューの解決結果（行）を受け取れるので、集計はビューに任せます。
2. **ひな形にはめ込む**: Markdown などの文字のひな形に、穴・繰り返し・条件で値を埋めます。コードは書けず、同じ入力からは同じ文字ができます。

## 定義

`.yde/reports/`（従来配置は `_reports/`）に定義とひな形を置きます。

```yaml
# .yde/reports/monthly-report.yaml
id: monthly-report
name: 月次売上レポート
params: [month]                       # 受け取る値（CLI の --param・画面の欄）
build:
  month: $month
  sales: { $view: month-by-category, $where: [{ path: id, equals: $month }], $one: true }
  orders: { $view: order-grid, $where: [{ path: values.注文月, equals: $month }, { path: values.注文状態, notEquals: cancelled }] }
template: monthly-report.md           # 同じ場所のひな形
output: "reports/{month}.md"          # 既定の出力先（ワークスペース相対。穴は build の値）
```

| 項目 | 意味 |
|---|---|
| id / name / description | レポートID・表示名・説明 |
| params | 受け取る値の名前の並び。ひな型の中では `$名前` で使います |
| build | 値の一式を作るひな型。`$view` のほか、変換の指示がすべて使えます |
| rules | 名前を付けた組み立ての並び（`{id, when, build}`。下の「同じ形を 1 か所に書く」） |
| template | ひな形のファイル。定義と同じ場所からの相対パスです |
| output | 既定の出力先（ワークスペース相対）。穴 `{名前}` は build の値で埋めます。省略すると表示だけで、保存は CLI の `--out` だけです。YAML には書けません |

**`$view`** はビュー（グリッドかクロス集計）の行を受け取ります。行は `{id, title, key, cells: [{column, value}], values: {列の見出し: 値}}` の形です。
`$where` に条件（検査の `where` と同じ書き方。`path` は行の上のパス、値には `$名前` も書けます）を並べると行を絞り、`$one: true` なら最初の 1 行だけ（無ければ「無い」）になります。

`$where` の比較値に書けるのは、次の 4 つです。`$format`・`$value` などの指示は書けません（読み込み時のエラーになります）。

| 比較値 | 意味 |
|---|---|
| 決まった値（`done`） | その値と比べる |
| `$名前` | 受け取った値（`params`）・繰り返しの番号と比べる |
| `{$copy: 行の中のパス}` | 同じ行の値（`values.列の見出し`・`id` など）と比べる |
| `{$copy: パス, $of: 名前}` | 行の外の場所（規則の `with` の名前・`$bind` の名前・生成の定義の `model`・`element`）の値と比べる |

`$where` の条件は、絞り込むビューの行を「いまの場所」にして調べます。比較値の `$copy` も、`$of` が無ければその行から読みます。
行の中のパスは、行のキー（`id`・`title`・`key`・`cells`・`values`）から始まるパスです。
`$of` が無く、行の中のパスでもない書き方（`{$copy: ref}` のような行に無い名前と、行そのものの `{$copy: .}`）は、行の外の値と比べられないので、読み込み時のエラーになります。

```yaml
# 規則が受け取った ID の行を 1 行読む
- id: table-of
  with: [ref]
  build:
    $view: tables
    $where: [{ path: id, equals: { $copy: ., $of: ref } }]   # {$copy: ref} や {$copy: .} はエラー
    $one: true
# 同じ行の列どうしを比べる（担当と確認者が同じ行）
- id: self-reviewed
  build:
    $view: tasks
    $where: [{ path: values.担当, equals: { $copy: values.確認者 } }]
```

**ビューの受け取る値を渡す**: ビューが受け取る値（`params`）を持つときは、`$params: {名前: ひな型}` で渡します。文書ビューの `grid` の `params` と同じ行を、レポートでも読めます。
値は `$view` を書いた場所で組み立てます（`$each` の源の `$view` なら `$each` を書いた場所で、行の上ではありません）。そのため、繰り返しの要素ごとに、要素の値を渡せます。
値はスカラーで、値が無いか空の文字なら、その値は渡さず、ビューはその値で絞りません（ダッシュボードの入力と同じです）。配列・マップと、ビューの `params` に無い名前はエラーです。

```yaml
build:
  entities:
    $each: { $view: entity-list }
    $build:
      id: { $copy: id }
      # 行の ID を、ビューの受け取る値 entity に渡す（そのエンティティの項目の行だけ）
      items:
        $each: { $view: entity-items, $params: { entity: { $copy: id } } }
        $build: { key: { $copy: values.項目 } }
```

**行を 1 行ずつ組み立てる**: `$each` の源にパスの代わりに `{$view: ビューID, $where: [条件]}` を書くと、行を 1 行ずつ「いまの場所」にして `$build` を組み立てます。
行の値（`values.列の見出し`）が配列やマップなら、その中もさらに `$each` で辿れます。値によって書き分けたい文字（状態ごとの印など）は、ひな形では比べられないので、ここで `$when` を使って作ります。

```yaml
build:
  open:
    $each: { $view: theme-rows, $where: [{ path: values.状態, notEquals: done }] }
    $build:
      id: { $copy: id }
      items:
        $each: values.項目
        $build:
          $first:
            - { $when: { path: state, equals: done }, $then: { $format: "{id} ✅ {date}" } }
            - { $format: "{id} 📋" }
```

**同じ形を 1 か所に書く**（`rules`）: 何か所でも同じ形を組み立てるときは、名前を付けて `rules` に置き、`{$apply: 名前}`（いまの場所に）か `{$each: パス, $apply: 名前}`（要素ごとに）で使います。
同じ名前の規則を並べると、上から順に `when` の条件を調べて最初に合ったものを使います（`when` を省いた規則はいつでも合う）。
規則は、外側の `$bind` の名前を読めません。入れ子をたどる規則に外側の値（親の名前など）を渡すときは、規則に受け取る名前を `with: [名前]` と書き、当てる側で `$with: {名前: ひな型}` と渡します（規則の中では `$of: 名前` で読む）。`{$each: パス, $apply: 名前, $with: …}` の値は、要素ごとではなく `$each` を書いた場所で計算します。

```yaml
build:
  rows: { $each: { $view: orders }, $apply: size }
rules:
  - { id: size, when: [{ path: values.合計, gte: 5000 }], build: { $format: "{id} 大" } }
  - { id: size, build: { $format: "{id} 小" } }
```

## ひな形の書き方

| 書き方 | 意味 |
|---|---|
| `{パス}` | 穴。値の一式の中のパス（`sales.values.合計` のように `.` でたどります）。繰り返しの中では、いま見ている要素 → その外側 → 根の順に探します |
| `{パス:形}` | 形を添えた穴。数は DecimalFormat の形（`#,##0`）、日付は `yyyy/MM/dd` のような形です |
| `{パス:cell}` | Markdown の表のセルに入れる穴。値の縦棒（`\|`）の前に `\` を付け、改行を `<br>` にして、表の行が崩れないようにします |
| `{パス:sql-string}` | 値を `'` で囲み、値の中の `'` を `''` にして SQL の文字列定数にします（`O'Brien` → `'O''Brien'`、空文字 → `''`、型の判断は行わない） |
| `{パス:xml}` | XML の本文・引用符で囲む属性に入れる文字。`&`・`<`・`>`・引用符を実体参照へ、改行・復帰・タブを文字参照へ変えます。XML 1.0 に書けない文字は誤りにします |
| `{パス:sql-string-xml}` | `sql-string` の結果を XML に入れられる形にします。Mapper XML 内の文字列定数などに使います |
| `{パス:java-string}` | 値を二重引用符で囲み、引用符・バックスラッシュ・制御文字を逃がした Java の文字列定数にします。空文字も `""` になります |
| `{#each パス}` … `{/each}` | 配列の要素ごとに中を繰り返します。中では `{index}`（0 始まり）と `{position}`（1 始まり）、後ろにまだ要素があるか `more` も使えます（`{#if more}・{/if}` で並びを区切る）。マップなら要素は `{key}` と `{value}` です |
| `{#if パス}` … `{/if}` | 値があり、空・false・0 件でないときだけ中を出します |
| `{{` `}}` | 文字の `{` と `}` |

タグだけの行は行ごと消えるので、表の行を `{#each}` で書けます。

```markdown
| カテゴリー | 売上 |
|---|---|
{#each sales.cells}
| {column} | {value:#,##0} |
{/each}
```

埋まらなかった穴は空になり、画面と CLI に名前が出ます（定義エラーにはしません）。閉じ忘れは定義エラーです。

## 作る・保存する

- **画面**: 台帳スペースの「ビュー」の一覧にレポートが並びます。受け取る値を入れて「作る」で表示し（未保存の編集も映ります）、「Markdown で見る」で元の文字、「保存（出力先）」で `output` の場所に書きます。
- **CLI**: `report <workspace> <id> --param 名前=値 [--out <file>] [--print]`。`--print` で書かずに表示し、引数なしで一覧を出します。

```bash
./gradlew runCli -q --args="report samples/orders monthly-report --param month=2026-10 --print"
```

## 一括で保存する

複数の出力を一度に保存する場合は `report <workspace> --batch <一覧.yaml>` を使います。JSON も同じ形で読めます。
一覧のファイルはコマンドを起動した場所からのパス、`destination` はワークスペースからの相対パスです。

```yaml
outputs:
  - report: monthly-report
    params: {month: '2026-10'}
  - report: monthly-report
    params: {month: '2026-11'}
    destination: reports/review.md
```

`destination` を省くと定義の `output` を使います。ワークスペースと定義を一度だけ読み、一覧の順で作ります。
定義の誤り・不足した引数・埋まらない穴・出力先の重複があれば、全件を書き込まずに終了します。
保存中のディスク障害などによる書き込みの途中失敗は元に戻しません。`--batch` と個別の ID・`--param`・`--out`・`--print` は併用できません。
結果は `outputs` の配列で、各要素に `report`・`written`・`file`・`missing` を返します。

## 決まり

- 出力は派生物です。YAML と、定義・記録の場所（`.yde/` の下）には書きません。
- レポートの定義に集計を書きません。数はビュー（クロス集計・値の式の列）で求め、`$view` で受け取ります。
- ひな形は穴・繰り返し・条件だけです。並べ替えや計算が要るなら、ビューか `build` の側で行います。
