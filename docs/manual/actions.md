# 操作（型の操作とアクション）

スキーマに「操作」を定義すると、決まった手順の変更に名前が付き、人も AI も同じ名前で呼べるようになります。
操作は 2 種類あります。

- **型の操作**（`methods`）: object の定義に書き、その型の要素 1 つを受け手にします。書き換えられるのは受け手の中だけ（保有する子を含む）で、他の要素や文書には触れません。
- **アクション**（`actions`）: スキーマ文書の `actions:` に書き、複数の要素や文書にまたがる操作です。受け取る値・前提・手の並びを持ち、型の操作を呼べます。

どちらも結果は**変更セット**になり、適用はこれまでと同じ経路を通ります（競合の検出・保存時に自動で入る値・適用後の姿の検証・Undo 1 回）。原本に直接書く別の経路は作りません。
使える入口は画面（操作メニュー・行の ⋯・右ペインの「操作」タブ → 浮いたパネル）・検査の指摘・CLI（[cli.md](cli.md)）・AI エージェントのツールです。

## 型の操作（`methods`）

object の定義（`definitions` の名前付きの型でも、配列の要素などその場の object でも）に `methods:` を書きます。

```yaml
# _schemas/business-rule.yaml（抜粋）
      item:
        type: object
        fields:
          - { key: id, type: id, required: true }
          - { key: status, type: enum, values: [draft, approved, deprecated] }
          - { key: deprecated_reason, type: string }
        methods:
          deprecate:
            label: 廃止にする
            params:
              - { key: reason, label: 廃止の理由, type: string, required: true }
            do:
              - set: { path: status, value: deprecated }
              - set: { path: deprecated_reason, value: $reason }
```

- `params` は受け取る値の宣言で、項目の定義と同じ書き方です（`type`・`required`・`values`・`default` など。[schema.md](schema.md)）。名前は英字で始まる英数字にします（`$名前` で参照するため）。
- `do` は手の並びです。書けるのは `set`（値を入れる）・`insert`（配列へ足す）・`delete`（消す）・`each: {path, do}`（自分の配列の要素ごとに）。`path` は受け手からの相対で、受け手の外（親・兄弟・他の文書）には触れません。
- 値は変換のひな型で書きます（[views.md](views.md)「変換」）。文字列 `$名前` は受け取った値そのもの（ひな型の中の `$let`・`$bind` で付けた名前も読めます。`$let`・`$bind` の名前は、受け取る値（`params`）の名前と同じにできません。[generate.md「値に名前を付ける」](generate.md#値に名前を付ける)）、`{$format: "廃止: {reason}"}` は受け取った値でプレースホルダを埋めた文字、`{$copy: name, $of: self}` は対象エンティティの値です。計算した値は `{$value: 値の式}`（例 `{$value: {multiply: [{path: unitPrice}, {path: quantity}]}}`。対象エンティティの値は式の `of: self`）で書きます。
- **受け取った値の一式が「いまの場所」**です。`$copy: reason` や条件の `path: reason` は受け取った値を読みます。受け手の要素は `$of: self`（条件なら `of: self`）で指します。
- 型を使う側（`type: 名前` で項目を足した型）は操作を引き継ぎます。同じ名前を書けば置き換え、`create` だけは定義側の上に重ねます。

### 予約の名前 `create`

`create` は新しい要素の中身を決める操作で、`do` ではなく `build`（ひな型）を書きます。省けば「必須の項目の初期値 ＋ 受け取った値のうち項目のキーに合うもの」です。

```yaml
        methods:
          create:
            params:
              - { key: id, type: id, required: true }
              - { key: name, type: string, required: true }
              - { key: summary, type: string }
            build: { id: $id, name: $name, derived_from: [], summary: { $copy: summary } }
```

`build` を書いたときは、必須の初期値の上にひな型の出力を重ねます（受け取った値は自動では写りません）。値が得られない項目（省いた `summary`）はひな型から落ちます。
`create` は直接は呼べません。アクションの `insert` と `create`、配列の追加の呼び手が使います。

### 配列の追加の決まり（配列の `methods.insert`）

配列の項目には `insert` だけを書けます。要素を足すときの採番と、同じ明細の見分けです。skill の取り込み（`target.id` / `target.key`）と同じ綴りです。

```yaml
    - key: screens
      type: array
      methods:
        insert:
          id: { path: id, prefix: "SCR-", digits: 3 }   # id が空なら SCR-001, SCR-002 … と採番
          key: [name]                                   # 同じ name の行が既にあれば足さない
      item: { ... }
```

- `id.prefix` はひな型です。新しい要素で穴を埋められます（例 `{$format: "TX-{date}-"}`）。配列を持つ要素（親）の値は `$of: self` で読めます（例 `{$format: "{orderId}-", $of: self}`＝注文の明細を「注文番号-01」「-02」と採番する。アクションの `insert`、フォームの追加ボタン、ビューの新規行のどれでも同じ）。
  表が ID の無い要素の中にあるとき（便の中の明細・節の中の表など）は、`$of: owner` で ID を持つ最も近い外側の要素を読めます（例 `{$format: "R{number}-", $of: owner}`＝テーマの番号で表の行を採番する）。ID を持つかは、その要素の型に値の入った id 型の項目があるかで決めます。連番は、ワークスペースの既存の ID と配列の中と同じ操作で付けた ID の最大の次です。
- `key` が同じ要素が既にあれば足しません（計画の要約に「同じ明細が既にあります」と出ます）。

## アクション（`actions`）

スキーマ文書（文書のスキーマか `kind: library`）の `actions:` に書きます。

```yaml
# _schemas/screen-list.yaml（抜粋）
actions:
  - id: add-screen
    label: 画面を追加する
    params:
      - { key: id, label: 画面ID, type: id, required: true }
      - { key: name, label: 画面名, type: string, required: true }
      - { key: derived_from, label: 導出元, type: array, required: true, item: { type: ref } }
      - { key: from, label: 遷移元画面, type: ref, idPattern: "SCR-*" }
      - { key: trigger, label: 遷移の契機, type: string }
    require:
      - match: [ { node: { id: $id } } ]
        expect: absent
        message: "$id は既にあります"
    do:
      - insert: { in: { schemaId: screen-list }, path: screens, params: { id: $id, name: $name, derived_from: $derived_from } }
      - create: { schema: screen-def, params: { id: $id } }
      - when: { path: from, exists: true }
        insert: { in: { schemaId: screen-transition }, path: transitions, params: { from: $from, to: $id, trigger: $trigger } }
```

| キー | 意味 |
|---|---|
| `id` / `label` / `description` | 操作の名前と説明 |
| `target` | 受け手＝`{entity: 型, bind: 名前}`（エンティティの要素、`bind` 省略時は `self`）か `{schema: スキーマID}`（その文書 1 つ）で、省けばワークスペースの操作 |
| `params` | 受け取る値（項目の定義と同じ書き方） |
| `input` | 画面の初期設定（`initial` のひな型と `submit: all / changed`） |
| `require` | 前提（検査と同じ書き方＝`match` ＋ `expect` / `count` / `check` ＋ `message`。[checks.md](checks.md)） |
| `do` | 手の並び |

受け手のキーは `target` です（`on` は YAML が真偽値として読むため使えません）。

### 入力欄の初期設定

アクションの `input.initial` に、入力名と既存のひな型を書きます。`params.default` は固定の省略値、`input` は画面を開くときの準備です。

```yaml
input:
  submit: changed
  initial:
    title: { $copy: title, $of: self, $in: { schemaId: todo-list } }
    details: { $copy: details, $of: self, $in: { schemaId: todo-detail } }
    date: { $copy: today, $of: context }
```

入力名は `params` へ宣言します。対象は `target.bind`（省略時 `self`）で指し、同じIDの一覧と個票を読み分ける場合は `$in` を指定します。出現・項目が無ければ初期値を作りません。
並びの 1 件を番号で指す操作では、`$copy` のパスにも `[$名前]` を書けます（例 `{ $copy: "comments[$row].body", $of: self, $in: { schemaId: todo-detail } }`）。
読み出しのパス（`$copy`・`$each`・条件の `path`）の `[$名前]` は、その場所がマップなら、値の文字をキーにして読みます（`{ $copy: "labels[$kind]", $of: self }`）。
行の「⋯」から始めると番号が先に渡るので、選んだ行の今の値が初期表示されます。番号がまだ無いときは、その初期値を作りません。
`context.today` は操作開始時のローカル日付、`context.now` は同じ時点の日時です。`context` はこの初期設定内の予約名で、対象の束縛名には使えません。
優先順は `params.default` → `initial` → 検査の対応などから明示された値です。初期値同士は順番に依存せず、同じ入力一式から組み立てます。

- `submit: all`（省略時）: フォームにある値を渡します。
- `submit: changed`: 読み込んだ初期値から変えた項目だけを渡します。必須項目と起動時に明示された値は常に渡します。元の値へ戻すと変更分から外れます。
- `input` のある操作では空文字・空配列も入力値として渡し、型の検証を受けます。項目自体の削除は、消去用の入力と `delete` の手などで操作ごとに定義します。フォームから値を取り除くだけでは、保存先の項目を削除しません。
- `changed` で省いた値にも実行時の `params.default` は効きます。変更の有無を `when: {path: …, exists: true}` で判定する項目には、固定の `default` を付けず `initial` を使ってください。

対象変更と「初期値を読み直す」では初期値を設定し直します。変更中なら破棄の確認が出ます。読み直しても基準日時は操作開始時のままです。
「いったん隠す」から再表示したときは入力を保持します。本日を更新したい場合は、新しい操作として開始してください。
入力元が変わった場合は読み直しを求め、確認後に入力・ワークスペースが変わった場合は古い差分を取り下げます。

`input` は `actions` の設定です。型の `methods`、CLI・AIの実行では自動的な現在値・日時の補完はせず、必要な値を明示して渡します。保存先の `auto` の意味も変えません。

### 手の書き方

| 手 | 書き方 | 意味 |
|---|---|---|
| `set` | `{of, in, path, value}` | 値を入れる（無ければ作る） |
| `insert` | `{of, in, path, params}` または `{..., value}` | 配列の末尾へ足す（`params` は要素の型の `create` へ渡す値、`value` は要素そのもののひな型） |
| `delete` | `{of, in, path}` | 要素や値を消す |
| `create` | `{schema, params, id, bind}` | そのスキーマの文書を作る（中身はルートの型の `create`、置き場所は `filePattern` か単純な `match`）。`id: {prefix, digits}` を書くと、ID を渡さないときに採番する。`bind` は作った文書を後の手から指す名前 |
| `call` | `{of, method, params}` | 要素の型の操作を呼ぶ |
| `each` | `{from, match, where, do}` | 起点を固定した照合の解ごとに、中の手を当てる（`from` 省略時は受け手） |
| `each` | `{of, in, path, do}` | 配列の要素ごとに、その要素を受け手として中の手を当てる |

- 手の対象は `of`（束縛名。受け手は `target` の `bind`、照合で付けた名前は `each` の中だけ）→ `in`（`{schemaId, fileGlob}` に合う文書がちょうど 1 つ）→ 受け手、の順で決まります。合う文書が複数あれば止まります（`fileGlob` で絞るか、`of` で要素を指します）。
- `path` には、並びの 1 件を**受け取った値の番号**で指す `[$名前]` を書けます（例 `comments[$row].body`・`comments[$row]`）。ID を持たない並び（コメントなど）の 1 件を直す・消す操作に使います。
  番号は 0 から数えます（`comments[0]` と同じ数え方）。名前は `params` に宣言し、整数で渡します。その並びに無い番号・整数でない値・並びでない場所は、何も書かずに止まります。
  `key`・`index`・`position` は繰り返しの中で使う名前なので、受け取る値の名前には使えません（`row` などにします）。型の操作の `path` にも書けます。

  ```yaml
  - id: delete-todo-comment
    label: コメントを削除する
    target: { entity: todo }
    params:
      - { key: row, label: 番号, type: int, required: true }
    do:
      - delete: { in: { schemaId: todo-detail }, path: "comments[$row]", of: self }
  ```
- 各手に `when:`（条件。クエリの `where` と同じ書き方）を添えると、合うときだけ当てます。条件の `path` は受け取った値を読み、`of: 束縛名` でその要素を読みます。
  - 比べる値に、要素の値（`{$copy: パス, $of: 束縛名}`）を書けます。その値が配列・マップのとき、値 1 つと比べる条件（`equals`・`gt` など）は評価できません。
    手を飛ばさずに、計画を止めます（書くはずの変更が抜けた計画を作らないため）。計画できない理由に、手の場所と条件が出ます。
    例 `actions[0].do[0].when: 変換「template」: 条件 {path: status, equals: …} の比べる値 {$copy: allowed, $of: self} が配列です。equals が比べるのは、値 1 つです（…）`
  - 配列・マップになるかもしれない値と比べるときは、値の種類の条件を前に並べます（`when: [{of: self, path: allowed, is: string}, {path: status, equals: {$copy: allowed, $of: self}}]`）。
    配列の要素のどれかと比べるときは `oneOf` を使います。手の値・入力の初期値（`input.initial`）・Lifecycle の記録の値のひな型の `$when` も、同じ扱いです
    （理由に `actions[0].input.initial.名前:` のように場所が出ます）。
  - 使える操作の判定（メニューの有効・無効）は、手を評価しないので、文書の値で変わりません。
- 手は上から順に、作業用の写しの上で当たります。後の手は前の手の結果を読めます。配列がまだ無ければ作ります。
- `create` の採番（`id: {prefix: "UX-", digits: 2}`）は、配列の追加の採番と同じ数え方です。ワークスペースの既存の ID と、同じ操作で作った ID のうち、同じ接頭辞の最大の番号の次を振ります。
  接頭辞のひな型は、作る文書の値に加えて操作の受け取った値でも埋まります（例 `prefix: {$format: "{f}-", $with: {f: $family}}`＝受け取った系統ごとに数える）。
  ID の項目は文書のスキーマが決めるので `path` は書きません。ID を渡せばその ID を使います。1 件 1 ファイルの台帳の登録で、CLI やエージェントが番号を調べずに済みます。
  ルートの型の `create` が受け取る値（`params`）に ID を宣言していなくても、採番した ID は文書に入ります（`build` で ID を使うときだけ、`params` に ID を宣言します）。
- `create` に `bind: 名前` を書くと、作った文書を同じ並びの後の手（とその中の手）から、その名前で指せます。採番した ID は `{$copy: id, $of: 名前}` で読め、`of: 名前` でその文書へ書けます。
  一覧に行を足して詳細の文書も作る登録で、番号を採番に任せられます。例は `samples/todos` の「TODOを登録する」です。

  ```yaml
  do:
    - create: { schema: todo-detail, id: { prefix: "TODO-", digits: 3 }, bind: todo, params: { status: OPEN } }
    - insert: { in: { schemaId: todo-list }, path: todos, value: { id: { $copy: id, $of: todo }, title: $title } }
  ```

  名前は、受け手の `bind`・照合の束縛・前の `create` の `bind` と別にします。`when` で飛ばした `create` の名前は、後の手で指せません。
- `create` と `insert` で作る要素の中に、配列の行を入れ子で書くと（`params: {fees: [{amount: $fee}]}` など）、その配列の追加の決まり（`methods.insert.id`）で、ID が空の行に番号が付きます。
  追加ボタンと同じ数え方で、同じ配列の行・同じ操作で作った ID も数えます。接頭辞の `$of: owner` は、作った文書（ID を持つ最も近い外側の要素）を読みます。

### 状態を Lifecycle に任せる（`lifecycle`）

状態を変える操作に `lifecycle: Lifecycle の ID`（か `{id, history}`）を書くと、どの状態からできるか・状態の値の書き込み・状態の履歴の行を、Lifecycle の遷移から作ります（ADR-0029。書き方と点検は [schema.md](schema.md)「Lifecycle を正にする」）。
状態の条件を `require` に、状態の値の `set` や履歴の `insert` を `do` に書く必要はありません。`do` を省くこともできます。

```yaml
- id: start-todo
  label: TODOに着手する
  target: { entity: todo }
  lifecycle: todo-lifecycle                 # 未着手 → 対応中（todo-behavior.yaml の transitions）
- id: suspend-todo
  target: { entity: todo }
  params: [ { key: reason, type: 操作の記録, required: true }, { key: resume_on, type: common#年月日 } ]
  lifecycle: { id: todo-lifecycle, history: { note: $reason, resume_on: { $copy: resume_on } } }
```

状態を変えない操作で「この状態のときだけ」を書くときは、`require` の `where` に State の名前を書きます（`{of: t, state: todo-ACTIVE}`。[schema.md](schema.md)「条件に State の名前を書く」）。状態の値を操作の側に並べ直しません。

### 前提（`require`）

- 受け手があるアクションでは、`match` の先頭の node が受け手に当たり、検査と同じ 4 つの結果で決めます。**違反と保留（相手の見つからない参照などで決められない）は実行しません。**理由が文面に出ます。
- 受け手の無いアクションの前提に書けるのは `expect` と `count` だけです（照合の全体の件数で判定）。
- 文面の `{id}` は起点（受け手）の ID、`{束縛名.id}` `{束縛名.title}` は見つかった解、`$名前` は受け取った値です。前提で使う受け取った値は、必ず渡します（渡さないと止まります）。
- 前提には名前（`id`）を付けられます（例 `id: no-open-task`）。英字で始まる英数字（`-` `_` 可）で、操作の中で 1 つにします。判定には使わず、断りの種類を指す名前です。システムの設計書では、`操作ID.前提ID`（`complete-todo.no-open-task`）がエラーとメッセージの名前になります。

### 受け手を持つアクションの例

```yaml
# _schemas/business-rule.yaml（抜粋）
actions:
  - id: deprecate-rule
    label: ビジネスルールを廃止する
    target: { entity: business-rule, bind: br }
    params:
      - { key: reason, label: 廃止の理由, type: string, required: true }
    require:
      - match:
          - node: { entity: business-rule }
          - edge: { dir: in, relation: based-on }
          - node: { bind: x }
        expect: absent
        message: "{id} はまだ {x.id} から根拠として参照されています。先に参照を外してください"
    do:
      - call: { of: br, method: deprecate, params: { reason: $reason } }
```

参照元をまとめて変えるときは `each` で解を集め、相手の型の操作を呼びます。相手の型ごとに同じ名前の操作の中身が違ってよいのが、型に操作を置く利点です。

```yaml
    do:
      - each:
          from: br
          match: [ { node: { entity: business-rule } }, { edge: { dir: in, relation: based-on } }, { node: { entity: usecase, bind: uc } } ]
          do:
            - call: { of: uc, method: drop-basis, params: { rule: { $copy: id, $of: br } } }
      - call: { of: br, method: deprecate, params: { reason: $reason } }
```

## 画面で使う

画面には「編集」と「操作」の 2 つがあり、浮いたパネルの題名の脇の札で見分けます。

- **編集**＝この文書の木を変えること。フォームの追加・削除・AI 候補と、追加のパネル（型の `create` に受け取る値があるとき）はこちらです。保存はされず、保存ボタンで書きます（Ctrl+Z で戻せます）。閲覧専用モードでは使えません。
- **操作**＝スキーマに定義した操作（型の操作とアクション）。確認してから書いて保存します（Ctrl+Z 1 回で戻せます）。閲覧専用モードでも使えます（閲覧専用が封じるのは編集だけです。パネルにその旨が出ます）。閲覧専用モードで適用した操作の取り消し・やり直しは、戻した内容を保存まで行います（未保存の編集を残しません）。

操作を選ぶと、画面の中央に浮いたパネルが出ます（「AI で作成」と同じ大きさ）。入口は 5 つです。

- **エンティティページの操作メニュー**（右上の ⋮）: その要素の型の操作と、その型を受け手にするアクションが、改名・統合・削除の上に並びます。対象はその要素です。
- **行の ⋯**: フォームの配列の各行（上へ・下へ・削除の並び）と、ビューグリッドの ID の横に出ます。その行の要素に使える操作が並び、対象はその行です。
  ID の無い行（コメントなど）には、その行を番号で指す操作（`path` に `並び[$名前]` を書いたアクション）が並びます。対象は行を持つ ID の要素（個票なら、その個票）で、行の番号は先に入っています。
- **文書ヘッダーの「文書操作」（⋯）**: その文書を受け手にするアクション（`target: {schema: …}`）。受け手にするアクションがある文書では「操作: 名前」が並びます。
- **コマンドパレット**（Ctrl+K）: 受け手の無いアクションと、開いている文書のアクションが「操作: …」として並びます。
- **右ペインの「操作」タブ**: ID横ぐしビューでは選択IDを対象にし、文書未表示でも利用できます。操作がない要素も選択IDとその旨を表示します。文書画面で行や子項目を明示選択すると、所有する要素を「選択中」に表示し、対象へ渡します。選択がなければ文書ルートのIDを使い、台帳には型別に対象を選ぶ入口も残します。ワークスペースの操作もここに出ます。

対象の状態だけで前提違反と分かる操作は無効になり、理由が表示されます。前提を判定できない場合も理由を出して止めます。入力値に依存する条件は入力後に確認するため、メニューから入力を始められます。確認・適用時にも前提を検査します。

パネルの流れは「対象と受け取る値を入れる →「確認」→ 差分と検証を見る →「適用」」です。

- **対象**の欄は、要素を受け手にする操作に出ます。候補はその型の要素だけ（ID と 1 行要約）で、打ち込んだ文字で絞れます。エンティティページ・行・検査の指摘から開いたときは先に入っています。型の要素でない ID は赤で知らせ、「確認」が止まります。
- 受け取る値の欄は、ふつうのフォームと同じ部品です。参照なら候補が出て、ID なら連番の提案と補完が効き、選択肢はプルダウンになります。`input` のない従来の操作では空欄を省略し、`input` のある操作は上記の送信方式に従います。
- 「確認」で計画を作ります。要約・適用後の検証・文書ごとの差分が出ます。原本はまだ変わりません。前提や入力の誤りは赤字で知らせます。値を直すと差分を取り下げるので、もう一度「確認」してください。
- 「適用（書いて保存）」は書いて**保存まで**行います（変更セットの承認と同じ）。Ctrl+Z 1 回で全部戻ります（作った文書は消え、書き換えた文書は未保存の編集として元の内容に戻るので、保存してください）。検証エラーが残るときは適用ボタンが押せず、「検証エラーがあっても適用する」にチェックを入れると押せます。対象の文書に未保存の編集があるときは、先に保存するよう案内して適用しません。
- パネルは外側をクリックしても閉じません。「いったん隠す」と Esc は隠すだけで、入れた値と計画は残ります。右ペインの「操作」タブの「作業中」から「パネルを開く」で戻れます。「やめる」で捨てます。

## 追加ボタンと新規行

フォームの配列の「追加」とビューグリッドの「新規行」（配列モード）は、要素の型の `create` と配列の `insert` の決まりで要素を作ります。

- 要素の型の `create` に `params` が書いてあれば、「編集」の札の付いた浮いたパネルが開き、値を入れて「行を追加」を押します。足した要素は未保存の編集です（Ctrl+Z で戻せます）。
- その配列へ足すアクション（例: `add-screen` は画面一覧の行に加えて画面定義と遷移も足す）があれば、追加のパネルの上に「まとめて足す操作があります」と案内が出ます。「操作に切り替える」を押すと、入れた値を持ち越して操作のパネルに変わります。
- `params` が無ければ今までどおりその場で足します。配列に `methods.insert.id` があれば、ID の項目に連番が入ります。
- 「詳細文書を作成」と新規行のファイルモードで作る文書は、そのスキーマのルートの型の `create` の `build` を通ります（`{id}`・`{title}` を受け取った値として使えます）。
- skill の取り込み（`build` / `target.id`）とエージェントの `create_document` は今までどおりです。

## 検査の指摘から起動する

検査（[checks.md](checks.md)「パターン制約」）の `responses` に `action` を書くと、その検査の指摘のメニューに操作が並びます。選ぶとパネルが開き、対象は指摘の起点の要素、`with` に書いた値は先に入っています。確認 → 適用は画面と同じです。

```yaml
# _schemas/business-rule.yaml（抜粋）: 参照されていない承認済みルールの警告から、廃止の操作を起動する
constraints:
  - id: br-referenced
    match: [ { node: { entity: business-rule, bind: br } }, { edge: { dir: in, relation: based-on } }, { node: {} } ]
    where: [ { of: br, path: status, equals: approved } ]
    expect: exists
    level: warning
    responses:
      - { action: deprecate-rule, label: 廃止にする（参照されていないため）, with: { reason: どこからも根拠として参照されていないため廃止 } }
```

- `action` はアクションの id か `型名.操作名`。`with` の文面には指摘の文面と同じ穴（`{id}`・`{束縛名.id}`・`{left}` など）を書けます。省いた値はパネルで入力します。
- 定義されていない操作を指すと、スキーマの読み込みの誤りになります。
- 「指摘が消えるまで操作を繰り返す」一括の形はまだありません（1 件ずつ起動します）。

## AI エージェントから使う

アクティビティ定義（[ai.md](ai.md)）に `actions` を書くと、その操作がエージェントのツールになります。書いたものだけがツールになり、省けば無しです。

```yaml
# _activities/maintain-screens.yaml（抜粋）
actions: [add-screen, business-rule.deprecate]   # アクションの id か 型名.操作名
tools: [explore, validate, actions]              # edit を外すと、書込は操作だけになる
```

- ツール名は `action_` ＋操作の名前（`.` と日本語は `_`）で、説明に本当の名前と内容が出ます。引数は受け取る値の定義そのままの JSON Schema で、受け手がある操作には `target`（要素の ID か文書の相対パス）が付きます。
- 呼ぶと、ステージング（作業コピー）の内容を踏まえて計画し、変更をステージングへ積みます。原本は提出と承認まで変わりません。前提に合わない・値に誤りがあるときは理由がそのまま返るので、エージェントは直して呼び直せます。
- 許可した操作の書込は `allowedFiles` / `allowedPaths` の外でも通ります（操作の定義が範囲を決め、定義は人間だけが書けるため）。予約ディレクトリと台帳の外は今までどおり書けません。
- 定義されていない操作を許可したアクティビティは、実行を始められません。

## CLI で使う

```bash
./gradlew runCli -q --args="action labs/sysdev-template"                                   # 使える操作の一覧
./gradlew runCli -q --args="action labs/sysdev-template add-screen --param id=SCR-ROOM-DETAIL --param name=会議室詳細画面 --param derived_from=[UA-003] --param from=SCR-ROOM-LIST --param trigger=会議室名クリック"
./gradlew runCli -q --args="action labs/sysdev-template deprecate-rule --on BR-004 --param reason=統合"
./gradlew runCli -q --args="action labs/sysdev-template business-rule.deprecate --on BR-004 --param reason=統合"
```

- 引数なしは一覧です（アクションは `id`、型の操作は `型名.操作名`。`kind: create` は直接呼べません）。
- 既定は**計画だけ**です。変更セット（`changes`）と、適用後の姿の検証の結果（`results`）が出て、原本は変わりません。`--apply` で書き込みます。**検証エラーが残るなら書きません**（`--allow-errors` で書きます）。
- `--on` は受け手（エンティティの ID か、文書の相対パス）。受け手が `schema` で文書が 1 つしか無いときは省けます。
- `--param 名前=値` の値は YAML として読みます（配列は `--param "derived_from=[UA-003]"`）。
- 前提に反する・受け取った値に誤りがある・受け手が見つからない、のときは理由を出して止まります（終了コード 1）。

上の `add-screen` を計画すると、画面一覧の行・画面定義の文書・遷移の行の 3 つの変更ができ、適用後の姿の検証が「新しい画面から出る遷移がなく、終端としても宣言されていません」をエラーにします。戻りの遷移を足すまで `--apply` は書きません。検査が守る不変条件を、操作の前に確かめる使い方です。

## いまの制限

- skill の取り込み・エージェントの `create_document` を `create` / `insert` に寄せることは次の段階です。
- 対象は 1 件ずつです。一覧の行や構成内の項目を選ぶと、右ペインの「選択中」に所有要素が表示され、操作へ引き継がれます。スクロールや背後の選択では入力中の操作対象を変えません。
- 型の操作から他の要素・文書は変えられません（設計どおり）。必要ならアクションに書きます。
- `each` の照合は起点を固定した形だけです（受け手か束縛から辿る）。
- 新しく作った文書は、`create` の `bind` で後の手から指せます。ただし照合（`each` の `from`）の起点にはできません（照合は操作を始める前の索引で行います）。作った文書へ書くときは `of: 名前` を使います。`insert` で足した要素は束縛にできません。
- 人の実行は履歴（Undo）に残り、実行記録（`_runs`）には残しません。
