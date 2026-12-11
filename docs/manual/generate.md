# 生成（業務モデルから文書へ）

業務モデル（スキーマの操作・State・Lifecycle・エンティティ型）から、設計書のような YAML の文書を作ります。
作った文書は生成物です。手で直さず、業務モデルか生成の定義（段を読むなら段の規則・補正も）を直して作り直します。実例は `samples/todos-sysdev` です。

## 業務モデルの定義を指す（定義の索引）

業務モデルの定義は、定義を書いた場所の「定義の出現」として索引に載ります。設計書などの文書は、同じ ID を詳細化の出現として書くか、参照で指します。

| 種類（エンティティ型） | ID | 定義の場所 |
|---|---|---|
| `yde-action` | 操作の ID（`complete-todo`）・型の操作は `エンティティ型.操作名`（`todo-task.finish`） | `actions` の要素・型の `methods` |
| `yde-require` | `操作ID.前提ID`（`complete-todo.no-open-task`。名前を付けた前提だけ） | 操作の `require` の要素 |
| `yde-state` | State の ID（`todo-CLOSED`・詳細化の親 `todo-ACTIVE`） | `states` の要素（列挙型から作ったものは `source` の宣言） |
| `yde-lifecycle` | Lifecycle の ID | `lifecycles` の要素 |
| `yde-entity` | エンティティ型の名前（`todo`） | `entity: {type: …}` を書いた object（定義の宣言を優先） |
| `yde-view` | ビューの ID（ダッシュボード `todo-dashboard`・表 `todo-management` など） | ビューの定義の文書（`.yde/views`）のルート |
| `yde-type` | `スキーマID#型の名前`（`common#一行の文`。型の書き方そのもの） | スキーマの `definitions` の名前付きの型（エンティティ型を持つ object は除く） |
| `yde-field` | `エンティティ型.キー`（`todo.title`。同じ型の同じキーは先に見つけた 1 か所） | エンティティ型を持つ object の `fields` の要素（名前付きの型の定義の中・文書のルート） |

```yaml
# 設計書のスキーマ: 業務の操作と同じ ID の詳細化
entity: { type: yde-action, defines: false }
```

業務モデルから消えた操作の設計書が残っていると、「定義出現がありません（浮遊詳細化）」と指摘されます。
`yde-*` を定義（`defines: true`）として宣言するとスキーマの誤りです。

## 業務モデルを展開した形

生成の入力は、業務モデルを展開した 1 つの項です。`generate <ws> --model` で見られます。

- `schemas`: 読み込んだスキーマの原文です。各記録はモジュール名 `id`・元の文書 `document`・定義全体 `declared` を持ちます。`scope` を指定すると、そのスコープの原文だけを含みます。
  型の展開結果から原文を逆算せず、補正して `$schemaModel` へ渡す材料に使えます。`fields`・`item`・`value`・`cases` や操作も保持し、コメントと表記は写しません。原文のない組込み定義は含みません。
- `entities`: エンティティ型と、その側面（どのスキーマの文書の、どこに書かれ、どの項目を持つか）。項目は型を解いた形（型の名前 `type`・基底の種類 `base`・必須・文字数・選択肢など）です。
  参照の項目には参照先のエンティティ型（`target`）、State の値を持つ列挙型の項目には、その State のエンティティ型（`stateOf`）が付きます。
  型には ID の振り方（`numbering`。配列の追加の決まり `methods.insert` か、文書を作る手の `id`）と、入れ子で書かれる型なら外側の型と項目（`owner`。作業項目なら `{entity: todo, field: tasks}`）、
  見出しの項目（`title`。表示解決と同じ順＝`role: title`・title・name・label）が付きます。参照の項目には、参照先の見出しの項目（`targetTitle`）と参照先の型の名前（`targetLabel`）も付きます。
  型には、関係レジストリの宣言の説明（`description`）と、集約（`aggregate`。入れ子の持ち主をたどった、いちばん外側の型。持ち主がいなければ自分）が付きます。
  項目には、項目に書いた説明（無ければ型の説明。`description`）が付き、要素がエンティティの配列には要素の型の名前（`item.entityLabel`）が付きます。
  原文の場所を持つ項目と名前付きの型には `declarations` が付きます。各記録の `declared` は、その場所に明記された属性です。共通型と同じ値・`false`・`0`・空文字・空配列も省略しません。
  `schema` は宣言元のモジュール、`document` はワークスペース内の文書、`path` は原文の場所です。組込みの型には `document` がありません。
  `inherited: true` はその項目の型を解決するときに継承元から加わった宣言です。object の子を合成した場合は、合成元の子の宣言も残します。入れ子は `item`・`value`・`fields`・`cases` に保持します。
  `declarations` は現在の有効値を置き換えるものではありません。操作の入力など、原文の場所を保持しない入口には付きません。
  深い入れ子も固定の深さでは省略しません。現在の経路で同じ型に戻る箇所には `recursiveType`（例 `common#node`）を付けます。その箇所の共通の子は名前付きの型 `types`（エンティティ型なら `entities` の側面）を参照し、利用箇所に明記した子があれば `fields`・`item`・`value`・`cases` に残します。したがって `recursiveType` がある値の子は、継承する全項目の一覧ではありません。
  同じ型を使う別の項目は、それぞれ展開します。再帰するエンティティの側面も、最初の再帰先に `recursiveType` を付けて記録します。
- `actions`: 操作と型の操作。受け取る値・前提（`id` を付けたもの）・主体のエンティティ型（`subject`）・作るエンティティ型（`creates`）・従う Lifecycle（入口・遷移・断りの文）と、効果（`effects`）です。効果は、do の手・Lifecycle が書く状態の値と履歴の行・保存時に自動で入る値の 3 か所を 1 列にまとめ、書き込む項目の種類（`field`）を添えます。
  文書を作る手と要素を足す手には、書く値の項目ごとの基底の種類（`written`）と採番（`numbering`）が付きます。
  受け取る値のうち、別の真偽値の受け取る値で消せるもの（効果の条件が `clear.category が true` で、その項目を消す）には `clearedBy` が付きます。
  操作の `checks` は、その操作が書くと破れうるデータの決まりです（下の `constraints`）。操作が書く項目と決まりが読む項目が重なる（要素の直下のキーで比べる）決まりのうち、
  書いた後の要素が決まりの絞り込み（`where`）に入らないと定義から分かるもの（状態を「中断」に書く操作と「完了した TODO には…」・完了日を書かずに作る要素と「完了日は…」・
  再開予定日を書かない明細の行と「再開予定日は…」）を除きます。重なった項目（`items`）と、決まりが読む値を入れる受け取る値（`params`。あれば、受け取る値が原因で破れうる）、
  決まりの形と重さ（`form`・`level`・`kind`・`multiple`）を持ちます。
- `states`・`lifecycles`: State（列挙型の値・詳細化の親子）と、詳細化を展開した Lifecycle です。State は ID・名前・値の組で書きます。入口と遷移には、操作の名前（`actionLabel`）が付きます。
- `relations`: 関係レジストリの関係です。名前（`id`）・表示名（`label`）・逆向きの表示名（`inverseLabel`）・説明・元と先の型（`source`・`target`）・宣言した多重度（`cardinality`）・
  非循環（`acyclic`）と、その関係の参照を書く項目（`fields`。型・キー・複数か）を持ちます。
- `constraints`: データの決まりです。型の検査・スキーマの検査（`constraints` に直接書いたもの）・関係レジストリの宣言を 1 列にし、名前（`label`＝説明）・文（`message`）・
  重さ（`level`）・形（`form`）・起点のエンティティ型（`entity`）・明細の行の決まりなら場所（`at`。`history[*]`）・読む項目（`reads`。`todo.status` のように型と項目）・
  書かれた形（`rule`。State の名前は値の条件へ置き換えたもの）・書かれた場所（`source`）を持ちます。形は、要素ごとの決まり `element`・入れ子の線や参照を辿る決まり `pattern`・
  書かれた場所の数の決まり `occurrence`・関係レジストリの宣言 `relation`（`kind` は acyclic・outMax・outMin・inMax・inMin・types）です。
  どの決まりをどう確かめるか（設計書の上の確かめ方）は、生成の定義が決めます（`samples/todos-sysdev` のエラー定義書と処理設計書）。
- `types`: 名前付きの型（スキーマの `definitions`。エンティティ型を持つ object は除く）です。名前（`name`。`スキーマID#型の名前`）と、項目と同じ形の型を解いた値（基底の種類・文字数・形・表示形式・選択肢・参照先・行の項目）を持ちます。
  設計の論理型（`samples/todos-sysdev` の基本設計項目一覧（論理型））は、ここから作ります。
- `views`・`dashboards`: ビュー（ID・名前・種類 grid / matrix / chart・行の型 `rows`・行の条件 `where`・並び `order`〔定義に書かれたまま。ソートキー 1 つのマップか、ソートキーの配列〕・列の見出しと読む項目と、項目の型を解いた `field`・
  計算の列の値の式 `value`。集計は数える要素の型 `counts` と、そこへの線 `match`）と、ダッシュボード（絞り込みの入力と、その型を解いた `field`・
  上部の操作・区画・区画の条件が基準日を使うか `usesToday`）です。条件の State の名前は、値の条件（`{path: status, oneOf: [OPEN, …]}`）へ置き換えて持ちます。
  スコープを書いたときは、そのスコープのビューだけを読みます。
- `reach`（と各ダッシュボードの `reach`）: ダッシュボードからたどれる範囲です。区画のビューの行と数える要素の型から、参照の項目の参照先をたどった
  エンティティ型（`entities`）、その中に入れ子で書かれた型（`nested`）、上部の操作と、たどれる型を受け手にする操作（`operations`）。
  業務の流れ（`flow`）の図は、いまは数えません。ダッシュボードからたどれるものを画面にする生成は、ここを読みます（`samples/todos-sysdev` の画面系）。

## スコープ（業務モデルとして読む範囲）

業務モデルと設計書を同じワークスペースに置くと、設計書独自のエンティティ型（アクター定義書のアクターなど）を、生成が業務モデルと取り違えます（業務の型と同じ決まりで、テーブルや Controller の設計書を作ってしまう）。
`.yde/workspace.yaml` にスコープを定義し、生成の定義に読むスコープを書きます。

```yaml
# .yde/workspace.yaml
scopes:
  - id: business
    name: 業務モデル
    include: [schemas/business/**, views/business/**]    # 入る定義体（.yde から見た場所の glob）
  - id: design
    name: 設計
    include: [schemas/design/**, views/design/**, transforms/design/**]
    uses: [business]                                     # 設計は業務モデルを使ってよい（逆は誤り）
```

```yaml
# .yde/transforms/design/table-access.yaml
scope: business      # 業務モデルのスコープのスキーマだけから、業務モデルを展開する
each: entities
```

- スコープは名前のある定義で、置き場所（`include`）は中身を指定する書き方の 1 つです。1 つの定義体が入るスコープは 1 つだけです。
- `uses` は使ってよい別のスコープです。スキーマが、`uses` に書いていないスコープのスキーマを使う（型の名前 `スキーマ#型`・参照先のスキーマ・エンティティ型・操作の受け手）と、スキーマの誤りになります。使う向きは一方向で、たどって戻る書き方は誤りです。
- スコープを書かないワークスペースと、`scope` を書かない生成の定義は、今までどおりワークスペースのすべてのスキーマから読みます。
- 読むスコープの外の定義を、文書の検証にだけ使うときは、`$validate` の `scopes` に書きます（下の「検証にだけスコープの定義を追加する」）。業務モデルの項には追加されません。
- `generate <ws> --model --scope business` で、スコープから展開した業務モデルを見られます。

## 生成の定義（`.yde/transforms/`）

生成の入力を先行する設計書から作る場合は、`dependsOn: [生成の定義ID]` と `input: 変換のひな型` を書きます。
依存先は同じ計画で先に生成され、`input` と `build` の `$view` はその新しい結果を読みます。指定した定義だけを生成するときも依存先を含み、循環・存在しない依存先は誤りになります。
読める生成物は、明示した依存先とその先の依存先の今回の結果だけです。依存しない定義が先に実行されても、その出力は読めません。保存済みの生成物も入力から外すため、前回の出力で欠けた対象を補いません。手書きの文書は引き続き読めます。
依存先が失敗したときは後続を実行しません。計画に誤りが一つでもあれば、成功した部分も含めて書き込みません。
`input` は段を当てる前に業務モデルを受け取り、`rules` も使えます。結果が生成の入力になります。`stages` に適用済みの段を記録した入力では、その先の段だけを当てます。
例はサンプルの `detail-tables`（補正後の基本設計からテーブルを生成）です。項目の `overrides` は共通型と異なる制限、`builtinType` は組込み型の共通の性質です。

```yaml
# .yde/transforms/design/action-specs.yaml
id: action-specs
name: アクション定義書
each: actions                                 # この並びの要素ごとに 1 文書（省くと業務モデル全体から 1 文書）
output: "design/generated/actions/{id}.yaml"  # 作る文書の場所（穴は要素の値）
build:                                        # 文書の中身（変換のひな型）
  id: { $copy: id }
  name: { $copy: label }
  method: { $case: { $copy: id }, $as: camel }   # complete-todo → completeTodo
```

- `build` と `rules` は変換と同じ書き方です（[schema.md](schema.md) の変換のひな型）。いまの場所は要素で、業務モデル全体は `$of: model`、いまの要素は繰り返しの中からも `$of: element` で読めます。
- `$case` は名前の書き方をそろえます（`camel`・`pascal`・`snake`・`kebab`・`constant`）。英語の文法（複数形など）は入れません。
- 条件の比べる値に、別の場所の値を書けます。例: エンティティ型ごとの文書で、その型を主体にする操作だけを並べる。

  ```yaml
  handlers:
    $each: actions
    $of: model
    $build:
      $when: [{ path: subject, equals: { $copy: id, $of: element } }]
      action: { $copy: id }
  ```

- 比べる値にした場所の値（`{$copy: パス, $of: 名前}`）とローカルな名前（`$名前`。規則の `with`・`$let`・`$bind`）が、配列・マップになるときの扱いは、次のとおりです。
  - スカラーは、その文字と比べます。値が「無い」・null・空文字のときは決められず、条件は成り立ちません（`not` でも成り立ちません）。
  - 値の配列を受け取る条件（`oneOf`・`includesAny`）では、配列の要素を並べて比べます。`oneOf: $allowed`・`oneOf: [$allowed]`・`oneOf: {$copy: allowed}`・`oneOf: [{$copy: allowed}]` は同じ結果です。
    マップと、配列の中の配列・マップは、定義のエラーです。
  - 値 1 つと比べる条件（`equals`・`notEquals`・`gt`・`gte`・`lt`・`lte`・`matches`・`startsWith`・`endsWith`・`contains`・`includes`）では、ローカルな名前（`$名前`）でも、場所の値（`{$copy: …}`）でも、配列・マップが届くと、定義のエラーです。
    例 `変換「…」: 条件 {path: name, equals: …} の比べる値 $allowed が配列です。equals が比べるのは、値 1 つです（配列の要素のどれかと比べるときは oneOf と書きます）。配列・マップになる値と比べるときは、この条件の前に、値の種類の条件（is）を並べます`
    （場所の値のときは、比べる値を `{$copy: allowed}` のように出します）。黙って「成り立たない」にすると、`$fail` の前の条件で、違反が通るためです。
  - 配列・マップになるかもしれない値（人が書いた値など）と比べるときは、値の種類の条件を前に並べます（`[{path: $limit, is: number}, {path: size, gt: $limit}]`・`[{path: ref, is: string}, {path: id, equals: {$copy: ref}}]`）。
    条件は並べた順に調べ、成り立たない条件があれば、後ろの条件は評価しません。規則が受け取った値を調べるときは、規則の `when` に書けます（`when: [{path: $name, is: string}]`。合う規則が無ければ「無い」です）。
    配列の要素のどれかと比べるときは、`oneOf`（配列の値なら `includesAny`）を使います。
  - 変換の `params` で受け取った配列は、今までどおりです（`oneOf` などは要素を並べ、値 1 つと比べる条件は先頭の要素と比べます）。
  - 比べる値が配列・マップになるかどうかは、読んだ文書の値で決まります。定義のエラーは、評価した入口のエラーとして出ます。
    生成では、その定義のエラー（`定義ID: 変換「…」: 条件 …`）になり、その定義と依存する定義は文書を作りません。
    同じ条件を書けるほかの場所の扱いは、それぞれのマニュアルにあります（操作の手の `when` は [actions.md](actions.md)、文書ビューの `each.where` とレンズの絞り込みは [views.md](views.md)）。
- 条件の `is` は、値の種類（`string`・`number`・`boolean`・`null`・`array`・`map`。1 つか、その配列）で判定します（下の「値の種類で分ける」）。`equals`・`oneOf` は値を文字にして比べるので、配列・マップ・null を区別するときは `is` を使います。

- ビューの行を絞る `$where` の比較値の `$copy` は、`$of` が無ければ絞り込む行の中のパス（`values.列名` など）を読みます。行の外の値と比べるには `$of` が必要です（[reports.md](reports.md) の `$view`）。
  `$of` が無く、行の中のパスでもない書き方（`{$copy: ref}`・`{$copy: .}`）は、読み込み時のエラーになります。
- ビューが受け取る値（`params`）は、`$view` に `$params: {名前: ひな型}` で渡せます（値は `$view` を書いた場所で組み立てます。値が無ければ絞りません。[reports.md](reports.md) の「ビューの受け取る値を渡す」）。

- 同じ値ごとにまとめるのは `$group`、キーを計算で決めるマップは `$entries` です（[schema.md](schema.md) の変換のひな型）。例: 操作の効果のうち、同じテーブルへの値の書き込みを 1 つの update にまとめる・CRUD 表の行（列が操作の ID）を作る。

  ```yaml
  methods:
    $group: { $apply: methods }     # 操作ごとのメソッドの並び（規則で組み立てる）
    $by: { $copy: name }            # メソッド名が同じものを 1 つに
    $build:
      name: { $copy: key }
      set: { $each: items, $build: { $copy: set } }
      operations: { $group: items, $by: { $copy: operation }, $build: { $copy: key } }
  ```

- `build` が何も作らなかった要素（`$when` で外したもの）は、文書を作りません。
- 入力エラーを見つけたときに、文面を指定して生成を止めるのは `$fail`、`build` の前に検査だけを評価するのは `checks` です（下の「入力エラーで生成を止める」）。
- 項目の定義 1 つ（と、その値）が正しいかを検査して、違反の文面を受け取るのは `$fieldIssues` です（下の「項目の定義を検査する」）。
- 作った文書の先頭には「# 生成物（定義ID）」の見出しが付きます。作り直すたびに、出力の場所（プレースホルダを `*` にした場所）にある、同じ定義の生成物で作らなかったものは削除します。見出しの無い文書は削除しません。
- 定義はゾーンの下のフォルダに分けて置けます。ID はゾーン全体で 1 つです（規則ライブラリの ID も同じ名前空間です）。
- `id`・`name`・`description`・`output`・`each`・`scope`・`stage` は文字列で書きます。値に「: 」（コロンと空白）を含めるときは、値を引用符で囲みます（例 `name: "生成入力: 画面"`）。
  引用符が無いと、YAML の構文エラーになるか、値がマップとして読まれ、定義を読み込めません。
- 規則の `with`（受け取る値の名前）は、英字で始まる英数字で書きます。予約名（`key`・`index`・`position`・`model`・`element`）は使えません。
- 途中の値に名前を付けるのは `$let`、名前の値をそのまま読むのは `$名前`、名前の値でマップのキーや配列要素を指定するのは、パスの `[$名前]` です（下の「値に名前を付ける」）。

### 定義の読み込みエラー

読み込めない定義（規則ライブラリも）が 1 つでもあると、`generate` は何も書き込みません（その定義だけを除いて、残りを生成することはしません）。
YAML の構文エラーの定義も同じです。エラーは、文書名と原因つきで、次の 3 か所に出ます。

- `generate` の `errors`: `base.yaml.rules[0].with: 規則「one」の受け取る値の名前「key」は予約名です（予約名: …）` のように、文書名・場所・原因を出します。
  YAML の構文エラーは、行と桁と、その行の文字を出します（`base.yaml: YAML の構文エラーのため、定義を読み込めません（2 行目・11 桁目「name: 生成入力: 画面」）: …`）。
- `validate` の指摘: その定義の文書に、同じ文面を「生成の定義を読み込めません: …」として出します。YAML の構文エラーは「YAML パースエラー」として出ます。
  エラーの指摘（メタスキーマの必須・型の違いなど）が出ている文書には重ねて出しません。そのエラーを直しても読み込めなければ、読み込みエラーが出ます。
  警告だけの文書（メタスキーマの未知のキーは警告です）には、警告と読み込みエラーの両方が出ます。
- アプリで開いている文書の指摘: その定義の文書を開くと、右パネルの検証・ステータスバーの件数・ソースの行の印・フォームの入力枠に、`validate` と同じ指摘が出ます。
  読み込みエラーは、保存した内容で調べます。未保存の編集がある間は、文面に「保存した内容での結果です」と付きます。直して保存すると、指摘が消えます。

読み込めない定義を参照する定義のエラーは、定義が無い場合と区別します。先に、読み込めない文書のエラーを直します。

- `dependsOn`: 「依存先の生成の定義「…」は読み込みエラーです（文書名）」と出ます。定義が無いときは「依存先の生成の定義「…」がありません」です。
- `uses`: YAML の構文エラーの規則ライブラリには「規則ライブラリ「…」は読み込みエラーです（文書名）」、規則にエラーのある規則ライブラリには「規則ライブラリ「…」にエラーがあるため、取り込めません」と出ます。
  規則ライブラリが無いときは「規則ライブラリ「…」がありません」です。
- ID の行（`id:`）が読めない読み込みエラーの文書があるときは、「ありません」のエラーに、その文書名を添えます（その文書の定義かもしれないため）。ID が読めた文書は添えません。

## 規則ライブラリ（規則を定義の間で共有する）

同じ規則（`rules`）を複数の生成の定義で使うときは、規則だけを持つ定義（規則ライブラリ）に書き、使う定義が `uses` で取り込みます。
規則ライブラリは `.yde/transforms/` の下に置き、`kind: library` と書きます。文書を作らないので、`generate` の計画には現れません。

```yaml
# .yde/transforms/design/lib/action-rules.yaml
kind: library
id: action-rules
name: 操作の規則
rules:
  # 前提: いまの場所は業務モデルの操作（actions の要素）
  - id: titled
    with: [prefix]
    build:
      $format: "{prefix}:{label}"
      $with: { prefix: { $copy: ., $of: prefix }, label: { $copy: label } }
```

```yaml
# .yde/transforms/design/action-specs.yaml
id: action-specs
each: actions
uses: [action-rules]                              # 規則ライブラリの ID の配列
output: "design/generated/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $apply: titled, $with: { prefix: 操作 } }   # 取り込んだ規則は、自分の規則と同じように呼ぶ
  method: { $apply: method }
rules:
  - { id: method, build: { $case: { $copy: id }, $as: camel } }
```

- 規則ライブラリに書けるのは `kind`・`id`・`name`・`description`・`rules` だけです。`id` と `rules`（1 つ以上）は必須です。
  `output`・`build`・`each`・`input`・`checks`・`dependsOn`・`scope`・`stage`・`uses` を書くと、検証（`validate`）でも生成でもエラーになります。
- `kind` を省いた定義は、今までどおり生成の定義です（`kind: transform` と書いても、値を空にしても同じです）。生成の定義では `id`・`output`・`build` が必須です。
- 検証とフォームは、種類ごとの項目を使います。`kind: library` の文書のフォームと入力補完には規則ライブラリの項目だけが出て、それ以外の文書には生成の定義の項目が出ます。
  画面で `kind` を書き換えたときは、保存した後に、その種類の項目に切り替わります。新しく作った文書は生成の定義（`id`・`output`・`build`）で始まります。
- `uses` を書くと、読み込み時に、ライブラリの `rules` を自分の `rules` に合成してから読みます。`build`・`input`・`checks`・自分の規則から `$apply` で呼べます。
- **同じ名前の規則はエラー**です。取り込んだ規則と同じ ID の規則を自分の `rules` に書くこと、同じ ID の規則を持つ 2 つのライブラリを一緒に取り込むことはできません。
  1 つの定義（または 1 つのライブラリ）の中で同じ ID の規則を複数書くと、`when` の別案になります。取り込んだ規則に、取り込む側から別案を追加することはできません。
- 規則ライブラリは単体で検査します。ライブラリの規則が `$apply` できるのは、同じライブラリの規則だけです（取り込む定義の規則は呼べません）。
  ライブラリの中のエラーは、`lib/action-rules.yaml（規則ライブラリ）: …` のように、ライブラリの文書名で報告します。
- 規則ライブラリは、ほかの規則ライブラリを取り込めません。
- 取り込んだ規則の中の `$of: model` は、取り込む定義の業務モデル（`scope`・`stage`・`input` の結果）を読みます。`$of: element` も、取り込む定義のいまの要素です。
  ライブラリ単体では `model` の形を検査できないので、規則が前提にする「いまの場所」と `model` の形は、規則のコメントに書きます。必要な値は、引数（`with`）で受け取る形を推奨します。
- `$view` を読む規則を取り込むときは、取り込む定義に `dependsOn` を書きます（規則ライブラリは `dependsOn` を持ちません）。
- 存在しない ID・規則ライブラリでない定義の ID を `uses` に書くとエラーです。どこからも取り込まれない規則ライブラリは、エラーになりません。
- 規則ライブラリの ID を、`generate` の対象や `dependsOn` に書くとエラーです。

## 値に名前を付ける

途中の値を、後の条件と文面の両方で使うときは、`$let` で名前を付けます。値ごとに規則を分けて、引数で渡し直す必要がなくなります。

```yaml
# 業務モデルより緩い値（文字数と数の範囲）。value はオーバーライドの値、limit は業務モデルの値
- id: loosened
  with: [field, attribute, value, limit]
  build:
    $let:
      direction:                       # 狭める向き（緩める指定でなければ「無い」）
        $first:
          - $when: [{path: $attribute, oneOf: [maxLength, max]}, {path: $value, gt: $limit}]
            $then: 小さい
          - $when: [{path: $attribute, oneOf: [minLength, min]}, {path: $value, lt: $limit}]
            $then: 大きい
    $build:                            # 名前は、この中だけで読める
      $when: [{path: $direction, exists: true}]
      $then:
        $format: '{f} の {a}: {v} は、業務モデルの {b} より緩い値です（いまより{d}値にします）'
        $with: {f: $field, a: $attribute, v: $value, b: $limit, d: $direction}
```

- `{$let: {名前: ひな型, …}, $build: ひな型}` と書きます。値は、`$let` に来たときに、上から順に 1 回ずつ、いまの場所で組み立てます。後の値は、前の名前を読めます。
  本体（`$build`）が読まない値も組み立てるので、値の中の `$fail`・`$validate` は、そこで止まります。
- 名前は、本体の中だけで読めます（中の `$each`・`$group`・`$when`・`$first` からも読めます）。読み方は、`$of: 名前`（`$copy`・`$format`・`$each`・条件の `of` など）と、`$名前`、パスの `[$名前]` です。
- 値が「無い」名前は、束縛しません。読むと「無い」で、`{path: $名前, exists: false}` で判定できます。
- 名前は、既に読める名前と重ねられません（読み込みエラーです）。重ねられないのは、予約名（`key`・`index`・`position`・`model`・`element`）、その規則が受け取る値（`with`）、変換の `params`、`from` のクエリで付けた名前、外側の `$let` と `$bind` の名前です。
  `$let` の本体の中の `$bind` を、`$let` の名前と同じにすることもできません。例 `…: 規則「titled」の $let の名前「target」は、規則が受け取る値（with）の名前と重なります。別の名前にします`
- `$apply` で呼んだ規則の中からは読めません（規則は、呼び出し側の名前を取り込みません）。規則へは `$with` で渡します。
  繰り返しの略記（`{$each: パス, $apply: 規則, $with: …}`）の `$with` は、繰り返しを書いた場所で組み立てるので、その場所が本体の中なら読めます。
- `$let` と並べて書けるのは、`$build` と `$when` だけです。`$each`・`$apply` などは、`$build` の中に書きます。並べた `$when` は `$let` より先に評価するので、その条件から `$let` の名前は読めません（本体の中に `$when` を書きます）。
- `$fail` の中に書いた `$let` の値の `$format` は、埋まらなければ定義のエラーです。`$fail` の外で組み立てた値を `$fail` に渡すときは、渡す側の `$format` は検査しません（`$with` で渡した値と同じです）。文面は `$fail` の中で組み立てます。

### 名前の値をそのまま読む（$名前）

文字列 `$名前` は、名前の値です。規則が受け取った値（`with`）・`$let`・`$bind` の名前も読めます。`{$copy: ., $of: 名前}` と同じ意味で、配列とマップは部分木をコピーします。

```yaml
$apply: loosened
$with: {field: $field, attribute: $key, value: $value, limit: {$copy: '[$key]', $of: current}}
```

- 読めるのは、繰り返しの名前（`key`・`index`・`position`）、変換の `params`、ローカルな名前（`with`・`$let`・`$bind`）です。
  規則の `with` と、繰り返しの `$bind` の名前は、変換の `params` と同じ名前にできません（読み込みエラーです。同じ名前だと、`$名前` は `params` の値を、`$of: 名前` は `with`・`$bind` の値を読むためです）。
  例 `…: 規則「r」の受け取る値の名前「mode」は、変換が受け取る値（params）の名前と重なります。別の名前にします`
- ひな型の値を書ける場所のどこにでも書けます（`$with`・出力の値・`$first` の要素・`$number` などの入力）。条件では、`path: $名前`（その値を比べる）と、比べる値（`gt: $limit`・`oneOf: $allowed`）に書けます。
  比べる値にしたローカルな名前は、スカラーならその文字で、配列は `oneOf`・`includesAny` でだけ要素を並べます。
  値 1 つと比べる条件（`equals`・`gt` など）に届いた配列と、マップは、定義のエラーです（上の「生成の定義」の、条件の比べる値）。
- その場所で読めない名前（宣言していない名前・`$let` の本体の外・`$bind` の繰り返しの外・呼ばれた規則の中から見た呼び出し側の名前）は、読み込みエラーです。
  渡される場所（`model`・`element`）とクエリの束縛名は、`$名前` では読めません（`$of` で読みます）。
- `$format` のプレースホルダは、今までどおり、いまの場所と `$with` だけを読みます。名前の値を入れるときは `$with: {v: $value}` と書きます。

### 名前の値でキーを指定する（[$名前]）

パスの `[$名前]` は、名前の値で、マップのキーか配列要素を指定します。表をキーで読むときに使います。

```yaml
$let:
  table:                               # 属性 → 指定できる基底の種類
    maxLength: {bases: [string]}
    min: {bases: [int, number]}
  allowed: {$copy: '[$attribute]', $of: table}    # table のうち、キーが attribute の値のもの
$build:
  $when: [{not: {of: allowed, path: bases, includes: $base}}]
  $then: {$format: '{a} は指定できません', $with: {a: $attribute}}
```

- 名前は、`$名前` と同じ順（繰り返しの名前・`params`・ローカルな名前）で読みます。`[$key]`・`[$index]` も書けます。
- `[$名前]` に来たとき、その場所がマップなら、値（スカラー）の文字をキーにして読みます。配列なら、値（0 以上の整数）をインデックスにして読みます。
- キーや要素が無いとき、値が配列・マップ・「無い」のとき、場所がスカラーのときは「無い」です。
- `$copy`・`$each`・`$eachEntry`・`$zip`・`$group` のパス、`$format` と `$apply` の `$at`、条件の `path`（`{of: set, path: '[$key]', exists: true}`）に書けます。
- 読めない名前を書いた `[$名前]` は、読み込みエラーです（例 `…: パスの [$name] の名前「name」が宣言されていません（ここで読める名前: …）`）。
- YAML では、`[` を含むパスを引用符で囲みます（`'current[$key]'`）。

## 段（基本設計・詳細設計）と、規則・補正

設計書を、業務モデルの項から直接ではなく、段の項から作れます（段階的詳細化）。段の項は、前の段の項に、その段の規則と補正を当てたものです。
業務モデルに無いが、システムとして当たり前に要るもの（更新者・テナント分離・名前の決まりなど）を、段の規則として外付けで差し込みます。

```yaml
# .yde/workspace.yaml
stages:                      # 並びの順に当てる。最初の段の入力は業務モデルの項
  - id: basic
    name: 基本設計
  - id: detail
    name: 詳細設計
```

```yaml
# .yde/transforms/design/table-access.yaml
scope: business
stage: detail                # 詳細設計の段の項を読む（基本設計の規則・補正も当たっている）
each: entities
```

規則と補正は `.yde/stages/` に置きます。

```yaml
# .yde/stages/design/audit-updated-by.yaml
id: audit-updated-by
name: 更新者を記録する
stage: basic
kind: rule                                   # rule＝全体の方針・patch＝個別の例外
changes:
  - each: "entities[*].aspects[*].fields"    # 並びの要素ごとに（[*] で入れ子の並びにも広がる）
    where: [{ path: auto, equals: updated }] # 選ぶ条件（変換の $when と同じ書き方）
    after:                                   # 選んだ要素の後ろへ足す
      - { key: updated_by, label: 更新者, type: 利用者ID, base: string, required: true, maxLength: 50 }
  - each: "actions[*].effects"
    where: [{ path: auto, equals: updated }]
    after:
      - { op: set, schema: { $copy: schema }, entity: { $copy: entity }, path: updated_by, value: { $$copy: actor, $$of: context } }
```

- 変更の書き方は、選ぶ（`each`・`where`）と、置き換える（`set: {場所: 値}`）・中へ足す（`add: {並びの場所: 値}`）・後ろへ足す（`after`）です。入れ子の `changes` と、選んだ要素の名前 `bind` も書けます。
- 値は変換のひな型です。いまの場所は選んだ要素で、当てる前の項は `$of: model`、外側の変更で選んだ要素は `$of: <bind>` で読めます。出力のキーを `$` で始めるときは `$$` と書きます。
- 段の中では、規則を先に、補正を後に当てます（どちらも置き場の名前の順）。補正は規則の結果も直せます。
- 補正は、当たる要素が 1 つも無い変更を誤りにします（業務モデルの ID や名前が変わったことに気づくため）。規則は誤りにしません。
- 足した要素には出どころ `origin`（段・規則か補正の ID と名前・種類）が付き、置き換えた場所は要素の `origins` に残ります。設計書はこれを写して、業務モデルに無い項目がなぜあるかを示せます。段の項の頭の `stages` は、当てた段と規則・補正の一覧です。
- 直すところは 3 つです。業務の事実は業務モデル、全体の方針は段の規則、個別の例外は段の補正に書きます。生成物は直しません。
- `generate <ws> --model --scope business --stage basic` で、段の項を見られます。

## 子の配列を集める

マップの各項目にある子の配列を集める場合は、`$eachEntry` に `$flatten: true` を添えられます。
元のキーは `$key` で読み、作った配列を一つの配列へ連結します。省略時の `$eachEntry` はキーを保ったマップを返します。
例えば、`cases` の選択肢ごとの項目を、選択肢名付きの一覧にできます。

```yaml
$eachEntry: cases
$flatten: true
$build:
  $each: .
  $build: {case: $key, field: {$copy: .}}
```

## 変更候補を合成する

`$compose` は、導出・追加・変更の候補をまとめ、競合が無いときだけ `records` と採用記録 `decisions` を返す変換の指示です。
例えば、`input` で合成し、`build` で保存する形へ整えます。入力は `$view`・`$each` などのひな型で組み立てられます。
入力用ビューで同じ ID の複数の出現を扱うときは、列にも `schemaId: 読むスキーマ` を指定します。行の対象を選ぶ `schemaIds` と、値を読む出現の指定は別です。

```yaml
id: combine
output: design/composed.yaml
input:
  $compose:
    derived:
      - id: title
        value: {type: string, maxLength: 100}
        source: {id: derived-title}
    additions: []
    changes:
      - target: title
        set: {maxLength: 200}
        priority: individual
        source: {id: correction-title, document: design/corrections.yaml, path: [corrections, 0]}
build:
  records: {$copy: records}
  decisions: {$copy: decisions}
```

| 入力 | 書き方 |
|---|---|
| `derived`・`additions` | `{id, value, source}` の配列。`id` は生成中の対象名、`value` は object |
| 同じ所属内のキーの重複検査 | 各候補に `keySpace: {scope: 所属名, path: [key]}` を付ける。同じ scope の同じ値は追加前・補正後とも誤り |
| `changes` | `{target, set, priority, source}` の配列（`set` の各キーの値を置き換え、マップの値もその属性全体を置き換える） |
| 子の属性を変更する | `set` の代わりに `path: [item, maxLength]` と `value: 100` を書く。中間の入れ物は既存であること |
| `source` | `id` は根拠の記録名で必須。`document`・`path` で原文の場所を添えられる |

三つの配列は必須で、候補が無ければ `[]` と書きます。`id`・`target` は通常の ID 索引や前回の生成物では解決しません。
`priority: rule` は規則の既定値、`individual` は個別指定です。異なる規則の値は、個別指定で採用値を明示すれば解決できます。
同じ優先度に異なる値があれば競合、同じ値ならすべての根拠を残します。異なる個別指定同士は競合です。
対象消失・ID やキーの重複・親全体と子への変更の重なりも、適用順で解決せず誤りにします。

`records` は合成後の `{id, value, source, keySpace?}`、`decisions` は `{target, path, candidates, selected}` の配列です。
各候補には `value`・`priority`・`source` を残し、不採用の規則も追えます。`false`・`0`・空文字・空配列・`null` は値として保持し、キーの欠落と区別します。
`null` は削除の指示にはなりません。原文への経路は、この明示した `source` を使います。

合成の誤りは生成計画の失敗となり、後続と書き込みを止めます。`--allow-errors` でも回避できません。
成功は型・参照・方式の成立条件まで検査した意味ではありません。それらを確認する後段を経てから、確定項目として扱います。
既存の段の補正やビューの補正は、`$compose` を使う変換へ移すまでは従来の処理です。

## 組み立てた型を解決する

生成の `input`・`build` では、`$schemaModel` でスキーマ文書の配列を組み立て、型を解いた業務モデルの項を受け取れます。
`{schemas: スキーマ文書の配列, views: ビュー定義の配列}` でも渡せます。`views` は省略できます。
ビューを渡すと、補正後の型を使って列の項目情報とダッシュボードからの到達範囲も解決します。
業務モデルの `viewDefinitions` は、読むスコープ内のビュー原文の配列です。解決済みの `views`・`dashboards` と区別します。
合成した候補をスキーマへ対応付ける処理も、変換のひな型で書きます。型の意味は通常のスキーマと共通です。

```yaml
id: resolved-types
output: design/resolved-types.yaml
input:
  $schemaModel:
    - id: common
      kind: library
      definitions:
        title: {type: string, maxLength: 200}
        inherited: {type: title}
        explicit: {type: title, maxLength: 100}
build:
  types: {$copy: types}
```

この例では `common#inherited` の最大文字数は 200、`common#explicit` は 100 です。
`entities`・`types` などの形は通常の業務モデルの項と同じです。初期値の `false`・`0`・空文字・空配列も保持します。

型は渡した文書と組込みの型だけで解決します。外のワークスペースに同名の型があっても補いません。
各文書には空でない文字の `id` が必要です。重複、定義の誤り、型の参照切れ、制約を緩める指定、定義の検査の保留があれば後続と書き込みを止めます。
ここで検査するのはスキーマ定義で、利用者データに対する成立条件の評価ではありません。

宣言の `document` は入力の位置に対応する仮の座標 `.yde/schemas/input/<番号>.yaml` です。
導出・補正の原本へたどるための `source` と `decisions` は別に保持してください。
単独の CLI `transform`、レポート、操作のひな型ではこの指示を使えません。

## 組み立てた文書を検査する

生成の `input`・`build` では、`$validate` に `schemas` と `documents` を渡すと、組み立てた文書の構造・参照・成立条件を検査できます。
`schemas` はスキーマ文書の配列、`documents` は相対 YAML パスから内容へのマップです。
任意の `views` にビュー定義の配列を渡すと、文書からその定義への参照も検査します。
同じ種類の定義 ID の重複や、配列以外の `views` はエラーです。
成功時は `documents` を変更せず返します。渡していない参照先や前回の生成物は補いません（例外は、下の「検証にだけスコープの定義を追加する」の `scopes` です）。

```yaml
input:
  $validate:
    schemas:
      - id: record
        match: '*.yaml'
        root:
          type: object
          fields:
            - {key: id, type: id, required: true}
            - {key: version, type: int, required: true}
          constraints:
            - {id: valid-version, check: [{gte: [{path: version}, 0]}], level: error, message: 版は零以上です}
    documents:
      row.yaml: {id: REC-1, version: 0}
build:
  verified: {$copy: .}
```

検査エラーや判定保留があれば、後続と書き込みを止めます。警告だけでは止めないため、確定に必須の条件は `level: error` と書きます。
各文書には対応するスキーマが必要です。文書の場所に絶対パス・親への移動・予約領域は使えません。
これは候補を合成する `$compose` や型を解く `$schemaModel` の後で使う検査で、値の採用規則は持ちません。

### 検証にだけスコープの定義を追加する

`scopes` にスコープ（`.yde/workspace.yaml` の `scopes`）の ID の配列を書くと、そのスコープのスキーマ文書とビュー定義の原文を、検証に追加します。
スコープを 1 つ以上書いたときは、どのスコープにも入らないスキーマ文書とビュー定義（どのスコープの `include` にも入らない場所に置いた共通の定義）も追加します。どのスコープの定義体からも使える定義だからです。
設計のスコープを読む生成の定義（`scope: design`）が、業務モデルの要素（エンティティ型・項目・操作・ビューなど）を参照する文書を検証するときに使います。

```yaml
scope: design                 # 業務モデルの項（$of: model）は、設計のスコープの定義だけから作る
input:
  $validate:
    schemas: {$each: schemas, $of: model, $build: {$copy: declared}}   # 設計のスキーマの原文
    scopes: [business]        # 業務モデルのスコープのスキーマとビュー定義を、検証にだけ追加する
    documents:
      design/final/task.yaml: {id: REC-task, source: task}             # source は業務モデルのエンティティ型への参照
```

- 追加した定義は検証にだけ使います。業務モデルの項（`$of: model` の `schemas`・`entities`・`viewDefinitions` など）には現れないので、導出には使えません。
- 追加するのは、書いたスコープの定義と、どのスコープにも入らない定義だけです。書いたスコープの `uses` の先は追加しないので、必要なら並べて書きます。
- `scopes` を書かなければ、渡した定義だけで検証します（どのスコープにも入らない定義も追加しません）。
- どのスコープにも入らない定義が、`scopes` に書いていないスコープの定義を使っているときは、スキーマの解決のエラーになります。そのスコープも `scopes` に書くか、`schemas` で渡します。
- `scopes` に書けるスコープは、生成の定義の `scope` と、そのスコープの `uses` では制限しません。追加した定義は検証にしか使えないので、どのスコープも書けます。
- `scopes` を 1 つ以上書いたときは、`schemas` を省略できます（例: `scopes: [design, business]`）。一部のスキーマを除いて検証するときは、`schemas` で渡します。
- 存在しないスコープ、配列でない `scopes`、同じスコープの重複は、生成の定義のエラーです。
- `schemas`・`views` で渡した定義と同じ ID の定義が、追加する定義にあるときは、内容が同じなら 1 つにし、内容が違えばエラーにします。内容は値で比較します（引用符などの表記と、マップのキーの順の違いは同じ内容です）。
- `schemas` で渡した定義と、追加した定義の `match` が同じ文書に重なるときは、`schemas` で渡した定義がその文書に適用されます。実際のワークスペースの読み込み順と違うことがあります。
- 追加した定義の検査のエラー（項目の値の型の違いなど）では、文面に `.yde/schemas/input/scopes/business/common.yaml` のような検証用の場所が出ます。`scopes/` の後ろは、元のファイルの `.yde/schemas/`・`.yde/views/` からの相対パスです。どのスコープにも入らない定義は `.yde/schemas/input/unscoped/shared.yaml` のように、`unscoped/` の下に出ます。
- スキーマの解決のエラー（未知の型など）では、検証用の場所ではなく、`common.yaml [root.code]` のようにファイル名と定義の中の場所が出ます（`schemas` で渡した定義は `0.yaml` のように入力の位置）。

## 項目の定義を検査する

人が書いた属性（オーバーライドの `pattern`・`format`・`unique`・`default` など）が、項目の定義として正しいかは、`$fieldIssues` で検査します。
項目の定義 1 つを、本体と同じ検査で検査して、違反の文面の配列を返します。検査のためだけに、仮のスキーマと文書を組み立てて `$validate` に渡す必要はありません。

```yaml
checks:
  - $fail:
      $each: corrections
      $flatten: true
      $build:
        $let:
          correction: {$copy: .}
          issues:
            $fieldIssues:
              field:                           # 必須。項目の定義（スキーマの fields の要素と同じ書き方）
                type: {$copy: base}
                pattern: {$copy: set.pattern}  # 書いていない属性は、キーごと落ちる
              value: {$copy: set.default}      # 任意。書くと、この値を項目の値として検証する
        $build:
          $each: .
          $of: issues
          $build:
            $format: 'オーバーライド {id}（対象 {target}）は受け付けません。{issue}'
            $of: correction
            $with: {issue: {$copy: .}}
```

- 結果は、違反の文面の配列です。違反が無ければ空の配列で、`$fail` に渡しても止まりません。`$fieldIssues` は止めないので、止めるときは `$fail` に渡します（配列をそのまま渡せます）。
  1 件ずつ文面にするときは、上のように `$let` で結果に名前を付けて、`$each` で繰り返します。
- 定義の検査は 3 つで、違反をすべて集めます。
  - 読み取りのエラー（例 `unique は true か、比べる項目のキーの一覧で書きます: abc`・`maxLength は整数で書きます: abc`）。読み取れない定義は、この 1 件で終わります（子の定義でも、場所は付きません）。
  - スキーマの定義の検査（例 `pattern が正規表現として不正です: (`・`format が日付の形（DateTimeFormatter）として読めません: …`・`min が max を超えています`・型を狭める規則の違反・
    `default が、この項目の型と制約に合いません: 「値」は整数である必要があります（現在値: abc）`）。
  - メタスキーマによる定義の検証（例 `「必須」は真偽値である必要があります（現在値: abc）`）。
- `value` を書くと、定義に違反が無いときだけ、その値を検証します（型・選択肢・文字数・数の範囲・`pattern`・`unique`・必須・子の項目。例 `「初期値」は整数である必要があります（現在値: abc）`）。
  文書の検証（`validate`）が項目の値 1 つについて行う検査と同じです。形式には合うが存在しない日付・時刻・日時（例 `「初期値」は日付として読めません（現在値: 2026-02-30）`）、
  式を受け取る項目（`expression: true`）の値が式として読めるか、`file` 型の値の書き方と拡張子も検証します。
  `value` が null でも、キーがあれば検証します（必須の項目なら違反です）。`value` のキーが無いとき（ひな型が「無い」になったときも）は、定義の検査だけです。
- 初期値は、`field` の `default` に書いても検査できます（`field: {type: {$copy: base}, default: {$copy: set.default}}`）。スキーマの定義の検査が、型・選択肢・文字数・数の範囲・`pattern`・日付と時刻の形に合うかを見ます。
  `value` に渡したときとの違いは、次のとおりです。配列・マップの初期値（array・object・map の項目）、実在しない日付、式を受け取る項目の初期値、必須、警告だけの値（string の項目の配列）は、`default` では検査しません。
  これらも検査するときは、上の例のように `value` に渡します。`default` に違反があると、`value` は検証しません。
- 文面は本体の文面のままで、文書名や場所の前置きを付けません。項目の子（`item`・`fields`・`value`・`cases`）の定義の違反だけ、項目からの相対の場所が前に付きます（例 `item.name: pattern が正規表現として不正です: (`）。
- `field` の `key` は読みません。値の検証の文面に出る項目名は `label`、無ければ `key`、どちらも無ければ「値」です。
- `warnings: true` と書くと、警告の文面も返します（例 `「値」はスカラー値を想定しています`・`スキーマに定義されていない項目です: maxLenght`）。既定はエラーだけです。
- 検査の厳しさは本体と同じです。本体が指摘しない値は、`$fieldIssues` も指摘しません。
  - `int`・`number`・`boolean`・`enum` の項目の値に書いた配列とマップは、違反です（例 `「値」は整数である必要があります（配列が書かれています）`）。`string`・`date` の項目では警告です。
  - 数で書く制約（`minLength`・`maxLength`・`min`・`max`・`rows`）に書いた、数でない値（文字・引用符を付けた数・配列・マップ。文字数と `rows` は小数も）は、読み取りのエラーです
    （例 `maxLength は整数で書きます: [1]`・`min は数で書きます: abc`）。その型では使えない制約（`int` の項目の `maxLength`）でも同じです。
    真偽値で書く `required` に書いた配列とマップは、メタスキーマの検証の違反です（例 `「必須」は真偽値である必要があります（配列が書かれています）`）。
    `pattern: [a]` は、正規表現 `[a]` として読み、警告（`「形式（正規表現）」はスカラー値を想定しています`）だけを返します。
  - null と空文字は「値が無い」と読むので、指摘しません。条件の `is`（「値の種類で分ける」）で先に止めます。
  - どの入力のことかが分かる文面にしたいときも、`{not: {path: set.maxLength, is: number}}` のように、属性ごとに値の種類を先に検査します。
- 型は、渡した定義と組込みの型（`text`・`line`・`word` など）だけで解決します。ワークスペースの型は補いません。名前付きの型（`type: common#title`）を使う定義は、`schemas` にスキーマ文書の配列を渡します（`$schemaModel` と同じ形）。

  ```yaml
  $fieldIssues:
    field: {type: common#title, maxLength: {$copy: set.maxLength}}
    schemas: {$each: schemas, $of: model, $build: {$copy: declared}}
  ```

  渡さないと、`未知の型です: common#title（…）` の違反になります（メタスキーマの検証の `「型」の値「common#title」は選択肢 […] に含まれていません` も一緒に返ります）。
- ほかの文書を読む検査（参照先の存在・ID の重複・ファイルの存在）と、ワークスペースの設定で決まる検査（`file` 型の値がワークスペースの外かどうか）、型の `constraints` は行いません。文書をまとめて検査するときは `$validate` を使います。
- 入力エラーは、違反なしにせず、定義のエラーにします（`field` が無い・`field` がマップでない・未知のキー・入力が「無い」）。
  `schemas` の側のエラー（渡したスキーマが読めない・ID の重複・渡したスキーマの定義のエラー）も、項目の違反として返さず、定義のエラー（`$fieldIssues: schemas を解決できません …`）にします。
  項目の定義の読み込みエラーのうち、上の 3 つの検査の文面にできないもの（例 型の `constraints` の `where` に書いた `state` が指す State が無い）も、定義のエラー（`$fieldIssues: 項目の定義（field）を読み込めません …`）です。
- 使えるのは、生成の `input`・`checks`・`build` と、そこから呼ぶ規則（規則ライブラリの規則も）です。ほかの入口では「この入口では $fieldIssues を使えません」のエラーになります。

## 入力エラーで生成を止める

人が書く入力（オーバーライドなど）に受け付けないものがあったときは、`$fail` で、文面を指定して生成をエラーで止めます。

```yaml
build:
  title: 確定した設計
  check:
    $when: [{path: correction.target, startsWith: TYP-}]     # 止める条件
    $then:
      $fail:                                                 # 文面（文字）か、文面の配列
        $format: 'オーバーライド {correction.id}（対象 {correction.target}）は受け付けません。型は業務モデルを直します'
```

- `$fail` の値が文面（空でない文字）なら、その文面のエラーで止まります。値が「無い」か空の配列なら何もせず、結果は「無い」です（上の `check` のキーは、出力に出ません）。
- 止める条件は `$when` で書きます。`$when` と `$then` で囲む形のほかに、`{$when: [...], $fail: 文面}` のように `$fail` と並べても書けます。条件が成り立たなければ、文面のひな型は評価しません。
- エラーは、生成の `errors` に `定義ID: 文面` の形で出ます（例 `final: オーバーライド COR-001（対象 TYP-common.title）は受け付けません。型は業務モデルを直します`）。文面の前後には何も付けません。
- 止まった定義と、その定義に依存する定義（`dependsOn`）は文書を作りません。依存する定義には「依存先の生成が成功していません」が出ます。
  計画にエラーが 1 つでもあれば、成功した定義の分も書き込みません。`--allow-errors` でも回避できません（`$compose`・`$validate` の失敗と同じ扱いです）。
- `$fail` は、`build`・`input`・`checks` と、そこから呼ぶ規則（`rules`。規則ライブラリの規則も）に書けます。`each` を書いた定義の `build` では要素ごとに評価し、止まった要素の文面がすべて出ます。

### 違反をまとめて止める

違反を 1 件ずつ集めた文面の配列を渡すと、1 件ずつのエラーになります。ネストした繰り返しは、`$flatten: true` と `$concat` で 1 つの配列にします。同じ文面は 1 件にまとめます。

```yaml
build:
  $fail:
    $each: corrections
    $bind: correction
    $flatten: true
    $build:
      $concat:
        - - $when: [{path: target, startsWith: TYP-}]
            $then: {$format: 'オーバーライド {id}: 型（{target}）は変えられません'}
        - $eachEntry: set
          $flatten: true
          $build:
            - $when: [{path: $key, oneOf: [type, base]}]
              $then:
                $format: 'オーバーライド {id}: 属性 {attribute} は変えられません'
                $with: {id: {$copy: id, $of: correction}, attribute: $key}
```

### 値の種類で分ける

人が書いた値が、配列か、マップか、null か、文字か、数か、真偽値かで分けるときは、条件の `is` を使います。

```yaml
$fail:
  $each: corrections
  $build:
    $when: [{not: {path: set.unique, is: [boolean, array]}}]   # unique が、真偽値でも配列でもない
    $then: {$format: 'オーバーライド {id}: unique は、true・false か、項目のキーの配列で書きます'}
```

- 種類は `string`・`number`・`boolean`・`null`・`array`・`map` の 6 つで、1 つか、その配列（どれか）を書きます。値の型と項の種類だけで決まり、引用符の有無や、フローとブロックの書き方では変わりません。
  空の配列は `array`、空のマップは `map`、空文字は `string` です。
- `'true'`（文字）と `true`（真偽値）は、YAML が別の型の値として読む違う値で、種類も違います（`'1'` と `1` も同じ）。YAML の読み方に従うので、`yes`・`no`・`on`・`off` は真偽値、引用符なしの日付と時刻（`2026-08-21`・`09:30`）は文字です。
- 値があれば、必ず決まります。`{not: {path: …, is: …}}` は、配列・マップ・null・空文字でも成り立ちます。
  `equals`・`notEquals`・`oneOf` は、値を文字にして比べ、値が配列・マップ・null・空文字のときは決められないので、`not` でも成り立ちません（`{path: v, notEquals: false}` は、配列では成り立ちません）。
- 値が無い（キーが書かれていない）ときは決められず、`is` も、その `not` も成り立ちません。上の例は、`unique` を書いていないオーバーライドを対象にしません。書かれていないことは `exists: false` で書きます。
- null の種類は `is: null` と書きます。値を書き忘れた `is:` も、YAML が null と読むので、null の種類として読まれます（読み込みエラーになりません）。
  種類の名前でない値（未知の名前・真偽値・数・マップ・`$名前`）と空の配列は、読み込みエラーです。
- ほかの条件とは、並べて「かつ」にします。空文字だけ＝`[{path: v, is: string}, {path: v, empty: true}]`、真偽値の true だけ＝`[{path: v, is: boolean}, {path: v, equals: true}]`、
  文字の `'true'`・`'false'`＝`[{path: v, is: string}, {path: v, oneOf: ['true', 'false']}]`。
- `path: $key`・`path: $index` のような受け取った値・繰り返しの名前にも使えます（`$key` は `string`、`$index` は `number`）。

### 文面を作れないとき

違反を見つけたのに文面を作れないときは、黙って通さず、定義のエラーにします。

- `$fail` の値を組み立てる間に評価する `$format`（呼び出した規則の中も含みます）は、プレースホルダが埋まらないとき、「無い」にせず、次のエラーにします。
  `final: 変換「final」: $fail の文面を作れません（埋まらないプレースホルダ: correction.reason。ひな型: …）。埋まらないときに別の文面にするなら、$first に並べます（最後の選択肢は、埋まらなければこのエラーになります）`
- 値が無いことがある項目を文面に入れるときは、`$first` に別の文面を並べます。最後でない選択肢の `$format` は、今までどおり「無い」になり、次の選択肢に進みます。
  最後の選択肢は、埋まらなければ上と同じ定義のエラーです（選択肢がすべて埋まらない違反を、黙って通しません）。最後には、必ず埋まる文面を書きます。

  ```yaml
  $fail:
    $first:
      - $format: 'オーバーライド {id}（{reason}）は受け付けません'
      - $format: 'オーバーライド {id} は受け付けません'      # 最後の選択肢: 埋まらなければ定義のエラー
  ```

  `$when` を添えた選択肢は、条件が成り立たなければ `$format` を評価せずに「無い」になります（最後の選択肢でも同じです。違反なしを条件で書く形は変わりません）。
- 値の式で文面を作る `$value` の `format` も、`$format` と同じ扱いです。埋まらなければ定義のエラーで、別の文面は式の `first` に並べます（最後でない選択肢は次へ進み、最後の選択肢は埋まらなければエラーです）。
- 文面にならない値（空の文字・文字でない値・マップ・配列の中の配列）が `$fail` に届いたときも、定義のエラーです。書いた時点で分かる形（`$fail: ''`・`$fail: {message: …}` など）は、定義の読み込みエラーになります。
  `$when` と `$then` で囲んだ値と、`$first` の選択肢の中も、読み込みのときに調べます（例 `$fail: {$when: […], $then: 3}`）。
- `$copy` で読んだ値が無いときは「無い」なので、止まりません。別の場所で作った文面を読むときは、その場所に文面が必ずあることを、作る側で保証します。
- 規則が受け取った文面（`$with` で渡した値）で止めることもできますが、渡す側の `$format` は検査しません（規則に入る前に組み立て済みのため）。文面は `$fail` の中で組み立てます。

### 生成前の検査（checks）

検査を評価するためだけのひな型は、生成の定義の `checks` に書きます。`build` の出力に検査用のキーを書いたり、規則の読まない引数に検査の結果を渡したりする必要がなくなります。

```yaml
id: basic-entities
each: entities
output: "design/entities/{id}.yaml"
checks:                              # build の前に、上から順に 1 回だけ評価する。値は使わず、失敗はすべて報告する
  - $apply: narrowed-overrides       # 規則（rules か、uses で取り込んだ規則）の中の $fail・$validate・$compose で止める
  - $fail:
      $each: actions
      $build:
        $when: [{path: label, empty: true}]
        $then: {$format: '操作 {id} に表示名がありません'}
build:
  id: {$copy: id}
```

- 評価するのは、`input` の結果（段を適用した後の業務モデル）が決まった後、`build` と `each` の展開の前です。`each` を書いた定義でも、要素ごとではなく 1 回だけ評価します。
- いまの場所は業務モデル全体です（`$of: model` でも読めます）。`$of: element` は読めません。`checks` と、そこから呼ぶ規則に書くと、定義の読み込みエラーになります。
- 値は使いません。`$fail`・`$validate`・`$compose` の失敗と、検査の評価中の定義のエラー（文面を作れない、など）が、その定義のエラーになります。`$fail` の文面は `定義ID: 文面`、ほかの失敗は `定義ID.checks: …` の形です。
- 失敗した検査があっても、残りの検査を上から順にすべて評価し、失敗をまとめて報告します（直して再実行する回数を減らすためです）。`$fail` の同じ文面は、検査をまたいでも 1 件にします。
  先の検査が通ることを前提にする検査は、前提が崩れたときに、その検査のエラーも一緒に出ます。前提も含めて 1 つにしたい検査は、1 つの検査（1 つの `$fail` か規則）に書きます。
- `checks` にエラーが 1 件でもあれば、`build` と `each` は評価しません（その定義は文書を作りません）。
- `checks` で使う中間結果（オーバーライドを合成した結果など）を `build` でも使うときは、同じ規則を `checks` と `build` の両方から呼びます（2 回評価されます。結果は同じです）。
- 規則ライブラリ（`kind: library`）には書けません。
- 生成の定義の `checks` は、業務モデルの項の操作の `checks`（その操作が書くと破れうるデータ制約の一覧。上の「業務モデルを展開した形」）とは別のものです。

### ほかの定義での $fail

`$fail` は、変換定義を評価するほかの入口でも使えます。止まり方は、その入口の変換の失敗と同じです。

| 入口 | 止まり方 |
|---|---|
| 段の規則とオーバーライド（`.yde/stages` の `kind: rule`・`kind: patch`）の値 | その段を読む生成の `errors` に `文書ID: 文面` が出て、生成が止まります |
| レポートの `build`・CLI `transform` | 文面のエラーで終わります（出力を書きません） |
| skill の取り込みの `build` | その行・その要素のエラー（`行3: 文面`・`要素[2]: 文面`）になり、取り込みません |
| skill の書き出しの `build` | 止まった文書の場所を付けたエラー（`文書の場所: 文面`）で終わり、ファイルを書きません |
| 図の記法（記法の `build` と、記法へ渡す入力） | その図の診断（`記法「ID」を解決できません: 文面`）になります |

操作のひな型（`actions`・型の `methods` の `do` の値・初期値・採番の接頭辞・遷移の記録の値、型の `create` の `build`）には書けません。
書くと、スキーマの読み込みエラー（`…: 操作のひな型では $fail を使えません`）になり、検証（`validate`）で分かります。条件を添えた `$fail` でも同じです。操作を拒否する条件は `require` に書きます。

## 利用箇所に個別の指定を書く

共通の object 型を二か所で使い、片方の子項目だけに制約を指定する場合、型の定義そのものを変えると両方へ伝わります。
`$schemaUses` は、型への参照と原文の明記を残して、利用箇所に子の指定を書く場所を用意します。生成の `input`・`build` で使います。

```yaml
input:
  $schemaUses:
    - id: common
      kind: library
      definitions:
        part:
          type: object
          fields: [{key: note, type: string, maxLength: 100}]
        box:
          type: object
          fields: [{key: left, type: part}, {key: right, type: part}]
```

戻り値の `schemas` は入力と同じ順の文書です。`box` の `left`・`right` に、それぞれ `fields: [{key: note}]` が加わります。
継承した `maxLength: 100` は写しません。`left` の子だけに `maxLength: 60` を書き、`schemas` を `$schemaModel` に渡すと、左は 60、右は 100 になります。
もともと明記された値は残り、`fields`・`item`・`value` の入れ子も型の構造に沿って用意します。再帰する型は有限の範囲で参照に閉じます。

`uses` は次の座標を持つ配列です。対応付けや変更候補の組み立ては、変換の定義で行います。

| キー | 内容 |
|---|---|
| `owner` | `{entity: 業務エンティティ名}` または `{type: モジュール#型名}` |
| `path` | 所属内の構造上の経路。例 `[fields, left, fields, note]` |
| `schema` | `schemas` 内の文書のモジュール ID |
| `at` | その文書の中の書き込み先。例 `[definitions, box, fields, 0, fields, 0]` |
| `writable` | 指定を解決できる場所かどうか |

継承した `cases` の子は、現在の型解決で利用箇所の指定を採用しないため `writable: false` です。この場所を補正済みとして扱わないでください。
入力の検査と解決範囲は `$schemaModel` と同じです。入力の木は変更せず、設計 ID や補正の優先順位も決めません。

## 作る・作り直す

```bash
./gradlew runCli -q --args="generate samples/todos-sysdev"            # 計画だけ（作成・置き換え・削除する文書と、適用後の状態の検証）
./gradlew runCli -q --args="generate samples/todos-sysdev --apply"    # 書く
./gradlew runCli -q --args="generate samples/todos-sysdev --check"    # 最新でなければ失敗（終了コード 1）
```

- 書く前に、計画を適用した後の状態を検証します。検証エラーがあれば書きません（「適用後の状態に検証エラーがあるので書きません」。`--allow-errors` で書きます）。
  - 検証するのは、作成・置き換える文書と、その影響を受ける文書です。削除する文書は、適用後には存在しないので検証しません（削除する文書の中の「参照を解決できません」では止まりません）。
  - 残る文書が、削除する文書の ID を参照していると、その文書の参照切れのエラーで止まります。削除する文書を場所で参照している値（`file` 型）も、「ファイルがありません」になります（計画が作成する文書を場所で参照している値は、まだファイルが無くても、適用後にあるファイルとして通します）。定義を指定した部分生成で、作り直さない文書が古い参照を持ったまま残るときも同じです（全体を生成するか、`--allow-errors` で書いてから残りを作り直します）。
  - 生成の定義にエラーがある計画（`errors`）は書きません。このとき、失敗した定義の今までの生成物は、作らなかった文書として `deleted` に並びますが、削除はしません。
    検証（`issues`）も、それを削除する文書として扱いません。計画が作れた文書のうち、作成・置き換えるものだけを重ねて検証します（無ければ `issues` は空です）。
    作れた文書には、成功した定義の出力のほかに、`each` の一部の要素だけが失敗した定義の、作れた要素の出力も入ります。先に `errors` を直します。
- 書き込みは 1 トランザクションです。生成物は git に入れておくと、作り直した後の差分で、何が変わったかを読めます。
- 生成物が最新かをテストで確かめると、業務モデルを直したのに作り直し忘れた、を防げます（`samples/todos-sysdev` は app-core の `TodosSysdevTest`）。

## 生成の系譜（どの概念から作るか）

```bash
./gradlew runCli -q --args="generate samples/todos-sysdev --lineage"
```

生成の定義ごとに、業務モデルの項のどこを読むかを出します。定義を適用せずに読むので、業務モデルの中身に関係なく分かります。
規則ライブラリは行になりません。取り込んだ規則の読み取りは、取り込んだ定義の行に入ります。

- `reads`: 読む場所のパターン（`actions[*].effects[*].field.key`）。`$copy`・`$format` のプレースホルダ・`$each` の源・条件・値の式・規則（同じ名前の規則はすべて）から集めます。
  `checks` の読み取りと、`$fail` の文面と条件の読み取りも数えます。
  `$group` の入力が場所なら、まとまりの `items[n]` はその要素として数えます。計算した値の中（まとまりのキーなど）の読み取りは数えません。
- `concepts`: 読む場所の見出し（頭のキーと、その下で中を読む入れ物。`actions.effects`・`entities.aspects`）。設計書がどの概念から作られるかの一覧になります。
- `uses`: 取り込んだ規則ライブラリの ID（取り込んだ定義だけに出ます）。
