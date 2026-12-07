# スキーマ定義リファレンス

`_schemas/*.yaml`（`.yde` 構成では `.yde/schemas/*.yaml`）に、1 ファイル 1 スキーマまたは宣言文書で配置します。種類は `document`（既定）・`library`・`relations`・`behavior` です。

定義が増えたら、下のフォルダに分けて置けます（例 `.yde/schemas/business/common.yaml` と `.yde/schemas/design/process.yaml`）。フォルダは置き場所の整理だけで、参照（`common#型の名前` など）にフォルダ名は入りません。ID はフォルダをまたいで 1 つです。ビュー・レポート・skill・エージェント・アクティビティ・評価の定義も同じです（別のフォルダに同じ ID があれば、両方の場所を示して誤りにします）。点で始まるフォルダは読みません。

```yaml
id: requirement                       # 安定したスキーマID（省略時はスキーマファイル名）
name: 要求                             # 表示用のスキーマ名
kind: document                        # document（既定）/ library（共通定義のみ）/ relations（関係レジストリ）/ behavior（State・Lifecycle の宣言）
description: |                         # スキーマ全体の説明（任意・複数行）
  要求事項を管理するスキーマです。
  要求の状態と関連を一貫した形式で記録します。
match: "requirements/**/*.{yaml,yml}" # 適用対象の glob（**, *, ?, {a,b} に対応）
root:                                 # ルートのフィールド定義（通常 type: object）
  type: object
  fields:
    - key: id
      label: 要求ID
      type: id
      required: true
      description: 論理要素を識別するID（同一文書内で一意）
    - key: status
      type: enum
      values: [draft, review, approved, deprecated]
      default: draft
    - key: relates_to
      type: array
      item:
        type: ref
        idPattern: "REQ-*"            # 利用者定義のID体系で候補を限定
        scope:
          schemaIds: [requirement]    # 安定したスキーマIDで探索範囲を限定
```

トップレベルの `description`（スキーマの目的や対象）は、スキーマ設計画面では複数行テキスト欄として編集できます。

## 業務の State と Lifecycle（S-28）

`kind: behavior` はデータファイルに直接適用されない宣言文書です。既存の状態フィールドと操作をそのまま使って、業務上の意味を持つ名前付き状態とその遷移を定義できます。

```yaml
id: task-behavior
kind: behavior
states:
  - source: { entity: task, path: status, enum: common#進捗 }
    idPrefix: task-
lifecycles:
  - id: task-lifecycle
    entity: task
    states: [task-new, task-done]
    entry:
      - { to: task-new, by: { action: create-task } }
    transitions:
      - { from: task-new, to: task-done, by: { action: finish-task } }
    termination:
      terminal: [task-done]
      openEnded: false
```

`common#進捗` が `new` と `done` の enum であれば、`task-new` と `task-done` の State が生成されます。`status` の値そのものは保存済みデータのままです。State の意味は「そのエンティティの `status` が `new` と等しい」という述語で、別途 State を保存しません。`idPrefix` 省略時は `entity-` です。

enum を使わず、業務上の条件を明示することもできます。`predicate` の構文は既存の `constraints` と同じです。

```yaml
states:
  - id: task-approved
    entity: task
    label: 承認済み
    predicate:
      match: [{ node: { entity: task, bind: t } }]
      where: [{ of: t, path: approved, equals: true }]
      expect: exists
```

Lifecycle の `entry` は生成に相当する入り口、`transitions` は「どの State からどこへ、何によって移るか」、`termination.terminal` は終端 State です。終端は削除を意味しません。破棄／終了しないエンティティでは、終端の列挙に代えて `termination: {openEnded: true}` を明示できます。State の遷移を伴わない Action は列挙する必要がありません。
`history: {path: history}` を書くと、Lifecycle を正にした操作（下の「Lifecycle を正にする」）が移るたびに、その配列へ記録の行（`date`・`action`・`from`・`to`）を足します。`path` はエンティティの要素からの相対で、その項目を持つ出現（一覧の行と個票なら個票）の配列です。

### Lifecycle を正にする（操作と業務の流れを導く）

状態はLifecycleを正にして管理できます（ADR-0029）。アクションに `lifecycle: Lifecycle の ID` を書くと、その操作の次の 3 つを Lifecycle の遷移（`by: {action: この操作}`）から作ります。操作には、状態の条件も状態の値の書き込みも書きません（`do` を省けます）。

| 作るもの | 内容 |
|---|---|
| 前提 | 受け手のいまの State から、この操作の遷移があること。無ければ「「TODO-005」は「未着手」なので、「TODOを完了する」はできません（できるのは「対応中」のとき）」のように止め、メニューも同じ理由で無効にします |
| 状態の値 | 行き先の State の値を、その State の項目（`source.path`）を持つ出現へ書きます。入口の操作は、同じ操作で作った対象の文書に初めの State を書きます |
| 記録の行 | Lifecycle に `history` があれば 1 行足します。操作の `lifecycle: {id, history: {date: $date, note: $reason}}` で値を足し、上書きできます |

```yaml
# 操作（operations.yaml）: 状態以外に書く値と、記録の行に足す値だけを書く
- id: complete-todo
  target: { entity: todo }
  params: [ { key: date, type: common#年月日, required: true }, { key: result, type: 操作の記録, required: true } ]
  lifecycle: { id: todo-lifecycle, history: { date: $date } }
  do:
    - set: { in: { schemaId: todo-detail }, path: completed_on, value: $date, of: self }
```

読み込みのときに、その Lifecycle に入口か遷移があること・受け手の型が Lifecycle の対象であること・同じ State から行き先が 1 つに決まること・行き先が enum から作った State であることを確かめます。
結果によって行き先が分かれる操作（同じ状態・同じ操作で、成功なら A・失敗なら B）には `lifecycle` を書かず、手で状態を書きます（照合は今までどおり）。
ダッシュボードの業務の流れも `flow: {lifecycle: ID, view, group}` で同じ Lifecycle から作れます（[dashboards.md](dashboards.md)「業務の流れ（flow）」）。実例は `samples/todos` です。

### State の中の流れを詳しく書く（詳細化）

Lifecycle の 1 つの State（親）の中の流れを、`refinements` に同じ ID で別に書けます（ADR-0030）。粗い Lifecycle は書き換えません。
親は `predicate` を書かずに宣言します。値は子に保存し、親は「子のどれか」のとき真になります（子が同じ項目の enum から作った State のとき）。

```yaml
states:
  - source: { entity: todo, path: status, enum: common#ステータス }
    idPrefix: todo-
  - { id: todo-ACTIVE, entity: todo, label: 未完了 }   # 親（述語を書かない）
lifecycles:
  - id: todo-lifecycle
    entity: todo
    states: [todo-ACTIVE, todo-CLOSED, todo-CANCELED]
    entry: [ { to: todo-ACTIVE, by: { action: register-todo } } ]
    transitions:
      - { from: todo-ACTIVE, to: todo-CLOSED, by: { action: complete-todo } }
      - { from: todo-ACTIVE, to: todo-CANCELED, by: { action: cancel-todo } }
    termination: { terminal: [todo-CLOSED, todo-CANCELED] }
refinements:
  - state: todo-ACTIVE
    states: [todo-OPEN, todo-IN_PROGRESS, todo-SUSPENDED]
    entry: [ { to: todo-OPEN, by: { action: register-todo } } ]
    transitions:
      - { from: todo-OPEN, to: todo-IN_PROGRESS, by: { action: start-todo } }
      - { from: todo-IN_PROGRESS, to: todo-SUSPENDED, by: { action: suspend-todo } }
      - { from: todo-SUSPENDED, to: todo-IN_PROGRESS, by: { action: resume-todo } }
    exits:
      - { by: { action: complete-todo }, from: [todo-IN_PROGRESS] }
```

| キー | 意味 |
|---|---|
| `state` | 詳しくする親の State |
| `states` | 子の State（子をさらに詳細化してもよい。子の親は 1 つ） |
| `entry` | 親へ入る原因ごとに、入る子。親へ入る原因の全部に書き、親へ入らない原因は書きません |
| `transitions` | 子どうしの移り方 |
| `exits` | 親から出る移り方を、出られる子に狭めます。書かない原因はどの子からも出られます（上の例の中止）。親から出ない原因は書けません |

操作・業務の流れ（`flow: {lifecycle}`）・業務シナリオは、親を子へ展開した流れを使います。上の例では、完了は対応中からだけ、中止は未着手・対応中・中断のどれからでもできます。
断るときは子がそろった親の名前でまとめます（「「TODO-007」は「中止」なので、「TODOを中止する」はできません（できるのは「未完了」のとき）」）。
粗い流れはそれだけで点検し、展開した流れも同じ規則（中の行き止まり・到達・enum の網羅）で点検します。終端の State の詳細化には移り方を書けません。

### 条件に State の名前を書く

状態を変えない操作の前提（「未完了のときだけ」）、検査、ダッシュボードの区画の条件には、状態の値を並べる代わりに State の名前を書けます。
`where` の項目に `{of: 束縛名, state: State の ID}`（並べるなら配列）と書き、型の検査では `of` を省けます。

```yaml
# 操作の前提（samples/todos の「作業項目を追加する」）
require:
  - match: [{ node: { entity: todo, bind: t } }]
    where: [{ of: t, state: todo-ACTIVE }]            # 未完了＝未着手・対応中・中断のどれか
    expect: exists
# ダッシュボードの区画（期限超過は未着手と対応中だけ）
where: [{ of: t, state: [todo-OPEN, todo-IN_PROGRESS] }]
# 型の検査（完了以外には完了日を残さない）
where: [{ not: { state: todo-CLOSED } }, { path: completed_on, exists: true }]
```

- 読み込みのときに、State の条件（値の項目が値と等しい・値のどれか）へ置き換えます。詳細化の親は子の値のどれかになるので、状態を足しても条件を直さずに済みます。
- 書けるのは、enum から作った State と、その詳細化の親です。`predicate` で書いた State、見つからない State、`state` と `path` を一緒に書いた条件は、読み込みのエラーになります。並べる State は、同じエンティティの同じ項目のものにします。
- 状態を変える操作の前提は、今までどおり `lifecycle:` が状態の流れから決めます。状態を変えない操作は状態の流れに書かず、操作の側から State の名前を指します。

### 読み込みの点検

スキーマの読込時に、State／Lifecycle の参照、原因 Action／Event の存在、生成入口、終端と行き止まり、入口からの到達可能性を静的検証します。**静的検証だけでは Action の実行結果や Event の実際の発生まで証明できません。** Event の種類の定義と検査用APIは S-31 で追加しました。実例は `labs/adventurers-guild/.yde/schemas/quest-behavior.yaml` を参照してください。小さな公開の例は `samples/todos` の `.yde/schemas/todo-behavior.yaml`（粗い流れと未完了の詳細化。展開すると状態 5 つ・遷移 8 本）と、業務シナリオ `scenarios/lifecycle.yaml` です。

### 実データの State と Action の遷移確認（S-29）

`BehaviorRuntime.evaluate` では、実際に存在するエンティティ ID について名前付き State を調べられます。結果は次の4種類です。

| 値 | 意味 |
| --- | --- |
| `TRUE` | State の条件が成立する |
| `FALSE` | 条件が成立しない |
| `UNKNOWN` | 参照不明などで判定を保留した |
| `NOT_APPLICABLE` | 条件の対象ではない |

デスクトップの「操作」→「確認」では、実行前と変更候補を突き合わせ、該当する Lifecycle の判定を表示します。

- `MATCHED`: Action と生成入口／遷移が定義どおり。
- `UNCHANGED`: 操作の前後で State は変わらない。遷移定義は不要。
- `UNDECLARED`: State は変わったが、その Action による遷移が定義されていない（生成入口の不一致も含む）。
- `UNDETERMINED`: 参照未解決などで一部の State が確定できない。
- `INCONSISTENT`: 生存するエンティティが Lifecycle の State に一つも該当しない、または複数該当する。

確認はデータを保存せず、実際の Action の計画を使います。「要確認」は業務仕様の改善に向けた**診断**です。Action の適用を強制的には止めません（`lifecycle` を書いた操作は、計画の前提として止めます）。

### 関係先の State への波及（S-30）

Action が直接変更した文書以外も、**エンティティの参照関係や保有関係を辿って** State が変わった可能性のあるエンティティを確認します。

例えば「依頼」が「規程」を参照し、「規程」が「許可フラグ」を参照しているとします。許可フラグを変更すると、依頼文書を変更していなくても「受付可能」という依頼の State が変わるかもしれません。今回の検証は、このような関係先の State 遷移を表示します。

- 変更前後の関係を両方調べるため、参照の付け替えや参照先の削除による影響も候補に含みます。
- Action の対象が「許可フラグ」で Lifecycle の対象が「依頼」でも、正当な間接遷移として定義できます。
- 変更文書の外にある Entity の診断には **[関連先]** と表示します。State に変化が無い関連先は表示しません。

対象は参照・保有グラフで辿れる範囲です。全件の集計や、他の参照を伴わない式から生じる影響をすべて保証するものではありません。大きな連結成分では判定対象が多くなる点にも注意してください。

### Event を原因とする State 遷移の検査（S-31）

Event は **「何を実行するか」ではなく「何が起きたか」** という事実の種類です。`kind: behavior` で宣言します。

```yaml
events:
  - id: approval-granted
    entity: flag
    label: 許可を確認した
    description: 外部から許可が成立した事実を受領した
lifecycles:
  - id: task-lifecycle
    entity: task
    states: [task-blocked, task-ready]
    entry: [{to: task-blocked, by: {action: create-task}}]
    transitions:
      - {from: task-blocked, to: task-ready, by: {event: approval-granted}}
    termination: {terminal: [task-ready]}
```

`events` の必須項目は `id` で、`entity`・`label`・`description` は任意です。`entity` は事実が発生した対象（この例では `flag`）で、遷移する Lifecycle の対象（`task`）と異なって構いません。Event の ID の重複と、定義のない Event を `by.event` で指定した場合はスキーマの読み込み時に指摘します。

カーネル API `BehaviorRuntime.reviewEvent` に `EventOccurrence("approval-granted", "F-001")` と外部変更の `PreparedChangeSet` を渡すと、関連先の依頼まで辿り、State の前後と Event 原因の一致を検査できます。Action で同じ変更が起きても、Event を自動的に発生したとは扱いません。

Event の種類の宣言と遷移診断に加えて、CLI では Event の発生申告を記録できます（下記）。外部通知の自動受信や画面からの申告はまだ提供していません。申告された事実の真偽は、この検証では確認できません。

### Event の申告・記録（CLI）（S-32）

`event` コマンドは「何が起きたと申告されたか」を記録します。Action を実行したり業務文書を書き換えたりするコマンドではありません。

```bash
# 宣言された Event 種類の一覧
./gradlew runCli -q --args="event samples/orders"

# 申告内容を確認する（保存しない）
./gradlew runCli -q --args="event my-workspace approval-granted --on F-001 --source external-workflow"

# 外部の通知を申告として保存する（時刻・証拠参照は任意）
./gradlew runCli -q --args="event my-workspace approval-granted --on F-001 --source external-workflow --evidence notification/123 --occurred-at 2026-11-11T09:00:00+09:00 --record"

# 保存した Event を表示する
./gradlew runCli -q --args="event my-workspace --history"

# 変更セットを使って State / Lifecycle の遷移を照合する（原本は変更しない）
./gradlew runCli -q --args="event my-workspace approval-granted --on F-001 --source external-workflow --changeset proposal.yaml"
```

- `--record` を省くと保存しません。保存時は `--source` が必須です。`--occurred-at` 省略時は記録時刻を発生時刻として扱います。タイムゾーン付き ISO 8601 日時を指定できます。
- 申告した Event が未定義、対象 ID が存在しない、宣言された対象 Entity 型と一致しない場合は拒否します。新しく作る Entity を対象とする Event は `--changeset` による作成候補の照合で確認できます。
- `--changeset` は未適用の候補を読み、`MATCHED` / `UNDECLARED` などを返します。申告と遷移照合を `--record` で保存しても **変更セットは適用されません**。保存された記録にも `proposed-changes-only` を明記します。
- 記録はレガシー構成なら `_runs/events/`、`.yde` 構成なら `.yde/runs/events/` に YAML で追記します。業務データの索引には含まれません。`occurrenceStatus: reported-not-verified` は、申告元・証拠参照を保存しただけで事実の真正性を証明していないことを表します。

### 業務仕様の接続と未証明範囲の確認（S-33）

State / Event / Lifecycle の宣言を作ったら、次の読み取り専用コマンドで接続状況を確認できます。

```bash
./gradlew runCli -q --args="behavior-audit labs/adventurers-guild"
```

出力の `lifecycles[].states` は State ごとに `entryBy`（生成原因）、`incoming`（流入遷移）、`outgoing`（流出遷移）、`terminal`（終端）を並べます。定義のリンクが不整合である場合は、従来のスキーマ検証による `schemaErrors` が表示されます。

| 区分 | 意味 |
| --- | --- |
| `schema-errors` | 宣言に参照漏れ・到達不能などの構造上の問題がある |
| `needs-review` | 同一の State と原因から異なる遷移先があり、意図した条件分岐か要確認 |
| `structurally-checked` | 静的に調べられる構造上の問題が見つからなかった（**業務仕様の完全性は未証明**） |
| `not-modeled` | State / Event / Lifecycle がいずれも宣言されていない |

`findings[].level: info` は単独 State や記録専用 Event の可能性を知らせるだけです。Lifecycle に結び付かないこと自体を誤りと断定しません。`review` は人間が分岐の意図を確かめる候補です。常に `proofStatus: not-proven` と `proofLimits` が表示されます。これらは、Action が必ず期待どおりに働くこと、Event が現実に発生したこと、State が排他的・網羅的であること、業務シナリオが漏れなく書かれたことを静的に証明できないためです。

### 具体的な業務シナリオで遷移を検証する（S-34）

State / Event / Lifecycle の定義を静的に確認したら、具体的なデータに対して Action が予定どおりの遷移を起こすか、Event の変更候補が宣言と整合するかを確認できます。以下の例を `scenarios.yaml` として保存します。

```yaml
cases:
  - id: finish-task
    action: finish-task
    target: T-001
    at: 2026-11-11T10:00:00  # 任意。自動日時の再現に用いる
    expect:
      - lifecycle: task-lifecycle
        entity: T-001
        before: [task-new]
        after: [task-done]
        verdict: MATCHED
  - id: approval-granted
    event: approval-granted
    subject: F-001
    changeset:              # Event 側の変更は外部からの候補。発生の証明ではない
      changes:
        - file: flags/F-001.yaml
          ops: [{op: set, path: enabled, value: true}]
    expect:
      - lifecycle: task-lifecycle
        entity: T-001        # Event の対象と、変化する Lifecycle の Entity は別でもよい
        before: [task-blocked]
        after: [task-ready]
        verdict: MATCHED
        indirectlyAffected: true  # 任意。参照を介する変化を確認する
```

```bash
./gradlew runCli -q --args="behavior-scenarios my-workspace scenarios.yaml"
```

- `cases` は独立したテストケースの配列です。各ケースに `id`、`action` または `event` のどちらか一つ、`expect` の配列（空でも可）を指定します。Action は `target` と任意の `params` を、Event は `subject` と必須の `changeset` を使います。`changeset` は CLI `apply` と同じ構造です。
- 各 `expect` には `lifecycle`・`entity`・`before`・`after`（State ID の配列）・`verdict` が必要です。変更対象や参照先など、実際に照合された全 Entity の期待値を書きます。期待値にない照合が見つかった場合も失敗です。
- `cases[].status` は `passed`（期待値一致）、`failed`（期待値不一致・実行候補エラー）、`needs-review`（期待値とは一致したが未宣言・不確定・不整合の判定あり）を区別します。`coverage` は Lifecycle の生成入口と遷移ごとに `exercisedBy` を示し、空のものが未実行です。
- **原本も Event 履歴も更新されません**。ケース間で変更も引き継がず、いずれも保存済みの同じ初期データから評価します。`proofStatus: not-proven` は、通ったシナリオ以外の条件や全業務の完全性を証明していないという意味です。

## フィールド定義のプロパティ

フィールド定義に書けるキーの一覧は、[仕様の参照文書「スキーマの項目定義」](../spec/schema-fields.md) にあります。キーごとに、書ける型・値の形・省いたとき・意味を載せています。
この一覧は実装から突き合わせて作っているので、ここには写しを置きません。スキーマ文書のトップレベルのキーは [「スキーマ文書」](../spec/schema-document.md)、動きを確かめた例は [「仕様の例: スキーマ」](../spec/examples-schema.md) です。

一覧には無い、使い方の補足です。

- `label` を省くと、フォームには `key` が出ます。`description` は Markdown で書けます（`backlog/<ID>.yaml` のような山括弧は文字のまま出ます）。
- `display` を省いた `array` / `map` は、表示形式を自動で決めます。要素〔array は `item`、map は `value`〕が object で、スカラー系の列が2〜8個 かつ 項目の過半を占めるとき表形式。選択肢で項目が変わる要素〔`cases` を持つ要素〕は、変わる項目が列に出ないので自動では表にしません。
- `display: grouped`（`int` / `number`）は桁区切りです（45000 → 45,000。フォームとビューの見せ方だけで、値・検証・CLI や書き出しは変えず、編集中は元の表記で、打ち込んだ区切りは落とします）。
- `minLength` / `maxLength` は、AI 生成の JSON Schema にも伝わります。
- `default` には、その項目の型と制約に合う値を書きます。合わない値は、スキーマの読み込みエラーになります（例 `item.yaml [root.count]: default が、この項目の型と制約に合いません: 「件数」は整数である必要があります（現在値: abc）`）。
  点検するのは、値を 1 つ書く型（string・int・number・boolean・enum・date・time・datetime・file と、それらを基底にする型）の、型・選択肢・文字数・数の範囲・`pattern`・日付と時刻の形です。型の名前（`type: 名前`）や `$ref` の項目は、型の制約と、使う側で狭めた制約の両方で点検します。
  式を受け取る項目（`expression: true`）、保存時に自動で入る値の項目（`auto`）、object・array・map・any の項目、ref・id の項目の `default` は点検しません。形には合うが実在しない日付（`2026-02-30`）も、ここでは指摘しません（その値が入った文書の検証が指摘します）。
- 数で書く制約（`minLength`・`maxLength`・`min`・`max`・`rows`）に、数でない値（文字・引用符を付けた数・配列・マップ。文字数と `rows` は小数も）を書くと、スキーマの読み込みエラーになります
  （例 `maxLength は整数で書きます: abc`・`min は数で書きます: abc`）。書いた制約が、効かないまま読み込まれることはありません。
- `pattern` を `id` に書くと ID の形の強制になり（例 `TASK-\d{3}`）、フォームの ID 入力メニューの採番の提案の元にもなります。
- 使い方を別の節・別の文書で説明しているキー:
  - `requiredFrom` は下の「フェーズ機構」、`expression` は「新しい文書の置き場所とひな型」、`auto` は「保存時に自動で入る値」、`unique` は「配列の要素を重ねない」、`allowSingle` は「要素 1 つをそのまま書く」、`cases` と `values` は enum の節。
  - `entity`・`relation`・`target`・`idPattern`・`scope` は [ids.md](ids.md)、`constraints` は [checks.md](checks.md)、`methods` は [actions.md](actions.md)、`extensions` は [files.md](files.md)。

## 型一覧

| type | フォーム表現 | 検証 |
|---|---|---|
| `string` | 自由な文字列。欄は 1 行で始まり、改行が入れば縦に伸びる | required |
| `text` | 複数行の編集を保証した `string`（組込みの型＝後述「型の定義」。`rows: 5` で欄の行数） | required |
| `line` | 改行なしを保証した `string`（組込みの型。空白は可） | 改行を含まないこと |
| `word` | 1 語（空白なし）を保証した `line`（組込みの型） | 空白を含まないこと |
| `int` | テキスト（整数変換） | 整数であること |
| `number` | テキスト（数値変換） | 数値であること |
| `boolean` | チェックボックス | 真偽値であること |
| `enum` | ドロップダウン | `values` に含まれること。`cases` で値ごとの追加フィールドを定義可能 |
| `date` | テキスト（意味の基底型＝内部は日付・ファイルは `YYYY-MM-DD`・案内とサンプル値は型の既定） | `YYYY-MM-DD` 形式に一致し、存在する日付であること（`2026-02-30` は誤り） |
| `time` | テキスト（意味の基底型＝案内 `HH:MM`） | `HH:MM` か `HH:MM:SS` 形式に一致し、存在する時刻であること |
| `datetime` | テキスト（意味の基底型＝案内 `YYYY-MM-DD HH:MM`） | `YYYY-MM-DD HH:MM`（秒は任意・区切りは空白か `T`）形式に一致し、存在する日時であること |
| `file` | ファイルの場所の入力欄（「選ぶ」「OS で開く」付き）で、画像は欄の下に表示（[files.md](files.md)） | 書き方・`extensions`・ワークスペースの外・無いファイル（[files.md](files.md)） |
| `id` | テキスト＋重複警告＋被参照数 | 必須チェック、重複検出、空白を含まないこと（直列化は `word`） |
| `ref` | テキスト＋候補ドロップダウン＋ジャンプボタン。解決済みの参照は入力欄の枠内右端に参照先タイトルを併記（IDと表示名を1つの領域で確認できる） | 参照解決、空白を含まないこと（直列化は `word`） |
| `array` | 要素の追加・削除・並べ替え | 要素ごとに `item` を再帰検証 |
| `map` | 任意キーの追加・削除＋型付き値エディタ | 各キーの値を `value` で再帰検証 |
| `object` | 枠付きのネストフォーム | `fields` を再帰検証 |
| `any` | 汎用エディタ（値の形に合わせた編集） | 検証しない（必須チェックのみ）。単一の型で表せない値の明示に使い、AI生成では `map` と同様に構造化出力が無効化される |

`object` / `array` / `map` は任意の深さでネストできます（例: サブ項目の配列の中に `id` を持たせて、サブ項目単位で参照させることも可能）。

`int` / `number` / `boolean` / `enum` の項目に配列やマップを書くと、型に合わないスカラーと同じく検証エラーです（例 `「数量」は整数である必要があります（配列が書かれています）`）。
`string` と、文字列として書く型（`date`・`id`・`ref` など）の項目では警告（`「…」はスカラー値を想定しています`）です。

`object` にスキーマ外のキーがある場合、既定ではそのキーの位置に警告を1件表示します。`unknownFields: error` ならエラー、`allow` なら通知しません。未知キーの配下はスキーマ検証およびID・参照索引の対象外とし、配下の各要素へ同じ問題を重複表示しません。ルートの予約項目 `_document` はこの検査から除外されます。

### 配列の要素を重ねない（`unique`）

`array` に `unique` を書くと、要素が重なったときに検証エラーにします。要素がスカラー（文字・数・選択肢・参照など）なら `true`、object なら比べる項目のキーの一覧です。

```yaml
- key: tags
  type: array
  unique: true            # 同じタグを 2 回書けない
  item: { type: タグ参照 }
- key: columns
  type: array
  unique: [name]          # 名前が同じカラムを 2 つ書けない（[schema, name] のように複数書けば、その組で比べる）
  item: { type: カラム }
```

- 指摘は重なった方（後から出た要素）に付きます（例「「タグ」に同じ値「TAG-002」があります（2 件目と同じ）」）。
- 数（`int` / `number`）は数として比べます（`1` と `1.0` は同じ）。ほかは書いた値で比べます。項目が書かれていない要素は比べません。
- 型に書けば使う側に引き継がれます。使う側は決まりを足せますが、外せません（両方に書けば両方が効きます）。
- フォームでは、参照と選択肢の候補のうち、同じ配列のほかの要素が使っている値を「この一覧で選択済み」として選べなくします（`unique: true` の配列）。操作の受け取る値の欄でも同じです。
- スカラーの要素に `[キー]`、object の要素に `true`、要素に無いキーを書くと、スキーマの定義の点検が指摘します。
- JSON Schema の `uniqueItems`、テーブル設計の UNIQUE 制約（多対多の参照なら中間テーブルの主キー）にあたります。

### 要素 1 つをそのまま書く（`allowSingle`）

`array` に `allowSingle: true` を書くと、要素が 1 つだけのとき、並びにせずそのまま書けます。

```yaml
- key: tags
  type: array
  allowSingle: true
  item: { type: string }
```

```yaml
tags: 急ぎ          # tags: [急ぎ] と同じ
tags: [急ぎ, 外部]  # 並びでも書ける
```

- そのまま書いた値も、要素の決まり（型・形式・選択肢・参照）で確かめます。参照なら参照として索引に入ります。
- 値の場所は項目そのものです（`tags[0]` ではなく `tags`）。式・クエリ・ビューのパス `tags[*]` は並びの書き方にだけ合うので、パスで読む項目には使わないでください（定義の語のように、読み取りが決まっている項目に向きます）。
- フォームでは要素の欄で編集でき、「並びにする」で配列の書き方に直せます。AI 生成は並びの書き方で出します。
- 型に書けば使う側に引き継がれます。

## 任意キーのMap

任意の文字列キーを持つ連想配列は `map` で定義します。`value` は必須で、Map内のすべての値に同じフィールド定義が適用されます。

```yaml
root:
  type: object
  fields:
    - key: inputs
      label: 入力
      type: map
      value:
        type: string
```

上記のスキーマでは、次のようなデータをフォームから追加・編集でき、各値が `string` として検証されます。

```yaml
inputs:
  username: ユーザ名
  password: パスワード
  email: メールアドレス
```

`value` には `object`、`array`、`ref`、別の `map` など、すべての型を再帰的に指定できます。

フォームではMapの件数と各キーが表示されます。「キーを追加」で任意のキーを作成し、値は `value` で指定した型のエディタで編集します。キーの重複と空文字は追加できず、不要なキーは行ごとに削除できます。Mapフィールド自体が未作成の場合は「Mapを作成」から空のMapを作成します。

`value` を省略したスキーマはスキーマ定義エラーになります。また、データ側がYAMLマッピングでない場合や、Map内の値が `value` の型に一致しない場合は検証エラーになります。

値をオブジェクトにする場合は、次のように定義します。

```yaml
- key: environments
  type: map
  value:
    type: object
    fields:
      - key: endpoint
        type: string
        required: true
      - key: enabled
        type: boolean
```

```yaml
environments:
  development:
    endpoint: http://localhost:8080
    enabled: true
  production:
    endpoint: https://example.com
    enabled: false
```

ルート定義に `type: map` を指定することもできます。

## enum のリッチ選択肢（label / description）

`values` の要素は文字列のほか、`{value, label, description}` の形で表示ラベルと説明を付けられます（混在可・後方互換）。

```yaml
- key: status
  type: enum
  values:
    - open                                       # 文字列だけの選択肢（従来どおり）
    - { value: in-progress, label: 対応中 }
    - value: closed
      label: 完了
      description: 対応が終わり、確認も済んだ状態
```

- **データ・検証・`cases` のキー・AI生成の制約は常に `value`** を使います。ファイルに保存されるのも `value` です。
- フォームのドロップダウンは `label` を表示し、現在の選択値に ✓ を付け、`description` を選択肢と選択後の欄外に表示します。`label` と `value` が異なる場合は候補に値も併記します。
- スキーマ設計UIの「選択肢」欄からも値・ラベル・説明を編集できます（ラベル・説明を空にすると文字列形へ戻ります）。

**選択肢をワークスペースのデータで管理したい場合**は、enum ではなく `type: ref` ＋ `scope` を使ってください。選択肢を1文書（または1要素）＝1IDの台帳として持ち、`scope.schemaIds` / `idPatterns` で候補を台帳に限定すれば、「ドロップダウンから選ぶ」体験のまま、選択肢の追加・説明・被参照の追跡が原本側の編集として管理できます（[ids.md](ids.md) 参照候補の絞り込み）。

## enum 値ごとの追加フィールド（cases）

「選択した値によって設定できる項目が変わる」構造（判別共用体）は、`enum` フィールドの `cases` で定義します。`cases` のキーは `values` のいずれかの値、値はフィールド定義のリストで、その enum 値が選択されているときだけ**親オブジェクトのフィールド**として有効になります。

```yaml
- key: type
  label: 入力種別
  type: enum
  values: [text, radio, checkbox, date]
  cases:
    radio:
      - key: options
        label: 選択肢
        type: array
        required: true
        item:
          type: string
    checkbox:
      - key: options
        label: 選択肢
        type: array
        item:
          type: string
```

上記のスキーマでは、`type: radio` の要素だけが `options` を持てます（`radio` のときは必須）。

挙動の要点:

- **フォーム**: case フィールドは判別フィールド（enum）の直後に行として表示され、enum の値を切り替えると表示が追随します。切り替えで不要になったキーのデータは削除されず、「現在の選択では使用しないキー」として案内つきで表示されます。
- **ネスト**: case から追加するフィールドをさらに `cases` つきの enum にできます。選択された case を順に展開し、追加フィールドはすべて同じ親オブジェクトの兄弟フィールドとして扱います。
- **検証**: アクティブな case のフィールドは通常のフィールドと同様に検証されます（`required` はその case が選択されているときのみ有効）。非アクティブな case のキーがデータに残っている場合は「「options」は「入力種別」が radio / checkbox のときのみ使用できます」のような案内になり、重大度はそのオブジェクトの `unknownFields` ポリシー（既定 warning）に従います。
- **ID・参照の索引**: アクティブな case フィールド配下の `type: id` / `type: ref` は通常どおり索引化されます。非アクティブな case のキー配下はスキーマ外サブツリーと同様に走査境界となります。
- **制約**: `cases` は `enum` 型でのみ使用できます。case のキーは共通フィールドや、同一オブジェクト内の別の enum の `cases` と重複できません（同じ enum の複数の case での重複は可。上例の `options`）。これらはメタスキーマ検証で検出されます。
- **`$ref`**: 名前付き定義の enum に `cases` を持たせて `$ref` で参照できます。

## 名前付き定義と再帰スキーマ

共通または再帰的な構造は `definitions` に置き、`$ref` で参照できます。同じスキーマ内は定義名だけ、別のスキーマ・ライブラリは `スキーマID#定義名` で参照します。名前付き定義はスキーマ内の再利用だけでなく、**ビュー定義からも参照できます**（グリッドの定義参照列・文書ビューの `fields.definition`。[views.md](views.md)）。

```yaml
name: outline
match: "outlines/**/*.yaml"
definitions:
  node:
    type: object
    fields:
      - key: title
        type: string
        required: true
      - key: children
        type: array
        item:
          $ref: node
root:
  $ref: node
```

複数の工程別スキーマで共通する構造は、業務文書へ直接適用されない `kind: library` に切り出せます。library は `definitions` だけを持ち、`match` / `root` / `phases` / `coverage` は持ちません。

```yaml
# _schemas/_common.yaml
id: common
name: 共通フィールド
kind: library
definitions:
  column:
    type: object
    fields:
      - { key: name, type: string, required: true }
      - { key: dataType, type: enum, values: [string, number, boolean] }
```

```yaml
# _schemas/logical-table.yaml
id: logical-table
name: 論理テーブル
match: "tables/logical/**/*.yaml"
root:
  type: object
  fields:
    - key: columns
      type: array
      item:
        $ref: common#column
```

修飾参照した共通定義の内部で非修飾 `$ref` を使った場合、その参照は利用側ではなく共通定義を宣言したライブラリ内で解決されます。ライブラリIDの重複と未解決参照はロード時のスキーマ定義エラーになります。

`_schemas` 配下のファイルを開くと「設計」が表示され、document / library の切替、名前付き定義、ローカル／横断参照を構造化UIで編集できます。document から library への変更では適用定義が削除されるため確認ダイアログが表示されます。

構成一覧と詳細編集の操作は [スキーマ設計画面](schema-editor.md) を参照してください。

## 型の定義（ユーザ定義の値型）

`definitions` にスカラーの定義（`string` / `int` / `enum` / `id` / `ref` などに決まりを足したもの）を置くと、それは**型**になり、項目の `type` に名前で書けます。XSD の simpleType や SQL の `CREATE DOMAIN` に当たります。同じスキーマ内は定義名だけ、別のスキーマ・ライブラリは `スキーマID#定義名` で書きます。

```yaml
# _schemas/common.yaml
id: common
kind: library
definitions:
  金額:         { type: int, min: 0, display: grouped, description: 円単位 }
  画面ID:       { type: id, pattern: "^SCR-\\d{3}$" }
  メールアドレス: { type: string, maxLength: 100, pattern: "^[^@]+@[^@]+$" }
  社員メール:    { type: メールアドレス, pattern: "^[^@]+@example\\.com$", maxLength: 50 }   # 型から型へ
  業務データ型参照: { type: ref, idPattern: "DT-*", relation: dtype, scope: { schemaIds: [data-type-list] } }
  予約状態:      { type: enum, values: [RESERVED, CANCELED] }
  有効な状態:    { type: 予約状態, values: [RESERVED] }                                        # 選択肢は部分集合

# 使う側（別のスキーマ）
root:
  type: object
  fields:
    - { key: id, type: common#画面ID, required: true }
    - { key: amount, label: 金額, type: common#金額 }
    - { key: mail, type: common#メールアドレス, maxLength: 50 }   # 使う側で狭める
```

- **型の連鎖**: 型の定義は必ず `type` を持ち、値は基底の種類（型一覧）か別の型の名前です。連鎖の末端が基底の種類で、フォームの編集欄・検証・AI 生成はその基底の種類で動きます。循環する定義（`a: { type: b }`・`b: { type: a }`）はスキーマの定義エラーです。
- **狭めるだけ**: 使う側（型から型へ、も同じ）に書いた決まりは型の決まりと合わさり、緩めることはできません。緩める書き方はスキーマの読み込みエラーになります（例: 「maxLength 200 は型「common#メールアドレス」の 100 より緩いため書けません（型は狭めるだけ）」）。

| 決まり | 規則 |
|---|---|
| `minLength` / `min` | 型の値以上 |
| `maxLength` / `max` | 型の値以下 |
| `pattern` | 型の形式と両方に一致すること（形式は重なる） |
| `values`（enum） | 型の選択肢の部分集合 |
| `cases` | 型に無いときだけ書ける |
| `required` / `requiredFrom` | 足すだけ |
| ref の `idPattern` | 重ね合わせ（型の絞り込みと使う側の絞り込みの両方に合う ID だけ） |
| ref の `scope` | 共通部分 |
| ref の `relation` | 型に無いときだけ。違う関係名は書けない |
| `unknownFields` | 厳しくするだけ（allow → warning → error） |
| `label` / `description` / `display` / `default` | 決まりではないので、使う側が優先 |

- **組込みの型（定義体）**: 文字列の階層 `text`（複数行を保証＝`{ type: string, display: multiline }`）・`line`（改行なし）・`word`（空白なし）は Kotlin の型ではなく、組込みの型の定義です。
- **意味の基底型**: `date` / `time` / `datetime` と `id` / `ref` は内部に値（日付・時刻・日時・ID・参照）を持ち、ファイルには正準の文字（`YYYY-MM-DD`、ID は `word`）で書きます。形式に合っても存在しない値（`2026-02-30`）は誤りになり、`予約時刻: { type: time, pattern: "^\\d{2}:(00|30)$" }` のように狭めた型を作れます。空白を含む ID・参照は誤りです。
- 利用者の型と同じ仕組みで、`type: text` や `type: date` から自分の型を作れます（`備考: { type: text, maxLength: 2000 }`・`予約日: { type: date, description: 会議室を使う日 }`）。同じ名前の定義を自分のスキーマに置けば、そちらが優先されます。
- **ヒントの引き継ぎ**: `label` / `description` / `display`（`multiline` / `grouped`）/ `format` / `placeholder` / `sample` / `default` は、使う側に書いたものが優先され、書かなければ型のものを引き継ぎます。
- **値と表示形式**: `金額: { type: int, min: 0, format: "¥#,##0" }` なら、ファイルと編集中は `20000`、見るときは `¥20,000` です（Excel の表示形式と同じ考え方）。`利用日: { type: date, format: "yyyy年M月d日" }` ならファイルは `2026-10-01`、見るときは `2026年10月1日`。検証・CLI・書き出しは値のままです。
- フォームは型の名前でなくヒントで動くので、`{ type: string, display: multiline }` と書けば `text` を通さなくても複数行の欄になります。
- **`$ref` との関係**: `$ref: 名前` も同じ意味で使えます（構造＝`object` などの定義は今までどおり `$ref` で）。ただしメタスキーマは、`$ref` を書いた項目の決まりのキー（`maxLength` など）を「型が string のときのみ」と警告するので、型は `type: 名前` で書いてください。型の名前は読み込み時にメタスキーマの `type` の選択肢へ足されます。
- **順序は型で決まる**: 検査の `lt` / `lte` / `gt` / `gte`、集計の `min` / `max`、ビューの行の並びは、値を読んだ項目の型で比べ方が決まります（`int` は数・`date` は日付。[checks.md](checks.md)「値の条件」・[views.md](views.md)「行の並び」）。読み方は数で読みます（`¥10,000` のような文字の金額は読みません。金額は `int` の型に `format` を付けて表示だけ整えます）。
- **ID の型をエンティティ型の判別に**: `画面ID: { type: id, pattern: "^SCR-\\d{3}$" }` のような型は、スキーマの `entity` の `idType: 画面ID` にも書けます（`idPattern` の glob の代わりに、型の形式で判別。[checks.md](checks.md)「エンティティ型宣言」）。
- **実例**: `samples/todos` の `.yde/schemas/common.yaml`（値の型＝ID の形式・日付の見せ方・1 行の文・複数行の文章・ステータス・操作の名前と、オブジェクト型＝一覧の行・個票・コメント・状態の履歴の行。一覧と個票のスキーマは `type: common#名前` で使う）。
- **スキーマ設計画面**: 構成の「名前付き定義 → ＋ 追加」で「型（スカラー）」を選ぶとスカラーの定義になり、項目の「型」の選択肢に基底の種類と型の名前が並びます。型の名前を選ぶと、その基底の種類で書ける決まりの入力欄が出ます。文字で打つ型（string / 数 / 日付など / id / ref）には「入力欄の案内」「サンプル値」、string には「複数行で編集」（`display: multiline`）と「行数」の欄があり、エンティティ節には「ID の型」の選択肢（id を狭めた型）が出ます。
- **リファクタリング**: `extract-definition` はスカラーの項目を型として抽出し、使う側を `type: 名前` にします（構造は `$ref`）。`rename-definition` は `type: 名前` の言及も書き換えます。`convert-type` の string ↔ text は型の名前の書き換えだけで、文書は変わりません。
### オブジェクト型（object の定義に同一性を持たせ、項目を足す）

object の定義も `type: 名前` で使えます（`$ref` と同じ意味）。object には **同一性** `entity` を書けます——この object の要素がどのエンティティ型か、です。名前付きの型にも、配列の要素などその場の object にも書け、文書スキーマの `entity:`（ID の形で判別）より優先されます。1 つの文書に複数の型の要素があるとき、ID の形で見分けなくても要素の形で型が決まります。

```yaml
# _schemas/model-types.yaml（kind: library）
definitions:
  ユーザアクション:
    type: object
    label: ユーザアクション
    entity: { defines: true }            # 名前付きの型では type を省くと定義名（ユーザアクション）
    fields:
      - { key: id, type: common#アクションID, required: true }
      - { key: name, label: アクション名, type: line, role: title, required: true }
      - { key: summary, label: 概要, type: string }

# _schemas/domain-detail.yaml
root:
  type: object
  fields:
    - key: user_actions
      type: array
      item:
        type: model-types#ユーザアクション          # 使う側
        fields:
          - { key: summary, required: true }          # 定義にあるキー → 同じ項目を狭める（必須にする）
          - { key: owner, label: 担当, type: string } # 定義に無いキー → 末尾に足す
    - key: events
      type: array
      item:
        type: object
        entity: { type: system-event, defines: true }   # その場の object にも書ける（type は必須）
        fields: [ ... ]
```

使う側の `fields` の規則は「同じキーは狭める・新しいキーは足す」です。TypeScript の `interface B extends A` で同じ項目を書き直すと A より狭い型しか許されないのと同じです。

| 使う側に書いたもの | 挙動 |
|---|---|
| 定義に無いキー | 項目を足す（末尾に追加） |
| 定義にあるキー ＋ `required` / `requiredFrom` | 必須にする（必須を外すことはできない。`required: false` は効かない） |
| 定義にあるキー ＋ 決まり（`maxLength` `min` `pattern` `values` …） | 型と同じ狭める規則（緩めれば定義エラー） |
| 定義にあるキー ＋ `type` | 省略が普通。書くなら定義側の型を狭めた型だけ（基底の種類が変わる書き方は定義エラー） |
| 定義にあるキー ＋ 表示のヒント（`label` `description` `placeholder` `sample` `format` `display` `default` `role`） | 使う側が勝つ |
| 定義にあるキーが object / array / map | 子（`fields` / `item` / `value`）にも同じ規則 |
| 項目を外す・並べ替える・`entity.type` を変える | できない |

位置は、同じキーなら定義の場所のまま、新しいキーは末尾です。root を型で書く（`root: { type: common#画面定義 }`）こともでき、その型が `entity` を持てばスキーマの `entity:` は省略できます。段階的詳細化（同じ ID を複数の文書に書く）はそのままで、一覧の要素の型と個票の型に同じエンティティ型名を書けば、側面がつながります。

- **表示名**: 型の `label` は、関係レジストリ（`entities:`）に宣言が無いエンティティ型の表示名になります（エンティティページ・ID 横ぐしビュー・一覧の型の表示）。レジストリに宣言があればそちらが勝ちます。
- **設計画面**: 構成の「名前付き定義 → ＋ 追加」で「オブジェクト型」を選び、定義カードの「同一性（entity）」で型名（省略すると定義名）・定義（誕生）・側面・所有する項目を設定できます。配列の要素などその場の object にも同じ欄が出ます。
- **型の検査（要素ごとの検査）**: object の定義に `constraints` を書くと、**その型の要素ごとに**評価されます。ID の無い型にも書けます。条件や値の式で `of` を省くと、その要素の値です。他の要素へ線を辿る検査（`match` の edge）は型には書けず、スキーマの `constraints` に `node: {entity: 型}` で書きます。

```yaml
definitions:
  明細行:
    type: object                       # ID は無い
    fields:
      - { key: price, label: 単価, type: int, min: 0, required: true }
      - { key: qty, label: 数量, type: int, min: 1, required: true }
      - { key: amount, label: 金額, type: int, required: true }
    constraints:
      - id: amount-is-price-times-qty
        description: 金額は単価 × 数量であること
        check: [ { eq: [ { path: amount }, { multiply: [ { path: price }, { path: qty } ] } ] } ]
        level: error
      - id: no-free
        description: 単価 0 の明細は無いこと
        where: [ { path: price, equals: "0" } ]
        expect: absent                 # 条件に合う要素があってはならない
        message: "単価 0 の明細があります（{path}）"
```

- 1 件に書けるのは `id`・`description`・`where`（要素を絞る条件。[checks.md](checks.md)「パターン制約」の `where` と同じ書き方で `of` を省く）・`check`（値の条件。すべて成立が期待）か `expect: absent`・`level`・`message`（`{left}` `{right}` `{left.raw}` `{right.raw}` `{id}` `{path}`）です。
- 判定は検査と同じ 4 つ（違反・充足・保留・対象外）で、比べる値が無ければ保留になります。指摘はその要素の場所（例 `lines[1]`）に出て、文面は「`types#明細行` の要素（lines[1]）が検査を満たしません。反例: amount: 250 ≠ 「300」（= 100 × 3） — 金額は単価 × 数量であること」のように反例を添えます。
- 型を使う側の object に書いた `constraints` は、型の検査に足されます。CLI `checks` の `typeChecks` に一覧が出ます。

## スキーマ・リファクタリング（既存文書を追随させるスキーマ変更）

スキーマの `key` や構造を直接書き換えると、既存文書のキーが「スキーマ外項目」として残留します。スキーマ・リファクタリングは、スキーマ変更と既存文書・ビューの追随を**1つの計画**（プレビュー→適用。オール・オア・ナッシング）にまとめます。GUI からの適用は1つのトランザクションとして記録され、**Ctrl+Z（Undo）1回で全変更が戻ります**。

スキーマ設計画面からは次の操作が使えます（項目を選んだ詳細の「文書も一括変更」メニュー。未保存の変更があるときは保存を促します）。

- **一括改名…**: スキーマ定義のキー（`$ref` で共有された定義のフィールドなら定義側＝全使用スキーマの文書が対象。ルート直下のフィールドが `phases` の申告キーなら `phases.key` も追随）＋全該当文書のデータキー（値・キー順・コメントを保った改名。`cases` 由来のキーは、その case が有効な文書だけが対象）＋ビューのパス（通常列・計算列・文書ビューなど、解決が一意に定まる場合のみ。多義な列は書き換えず警告）
- **一括削除…**: スキーマ定義と全該当文書のデータキーを削除。**値が入っている件数**をプレビューで明示します（ID型・フェーズ申告キーは拒否）
- **文書をスキーマ順へ整列…**（ルート定義の右上）: 全該当文書のキー順をスキーマのフィールド順へ正規化します（値・コメント保持。`_document` は先頭・スキーマ外キーは末尾に相対順で残る。スキーマは変更しません）

CLI の `workspace refactor`（[cli.md](cli.md)）にはさらに次があります。フィールドパスはドット区切り（例 `details.priority`。配列・map は暗黙に降ります）。フィールドの改名（`rename-field`）は、GUI と同じく、ビュー定義も追随します（書き換えられない言及は、警告に挙がります）。

- `move-field <schema-id> <field-path> <dest-path>`: フィールドの親子移動（`dest-path` は object のパス・ルートは `.`）。移動元と移動先が**同じ要素コンテキスト**にある場合のみ（配列・map の境界をまたぐ移動は1対Nの対応になるため拒否）。文書側は中間 object を生成し、空になった親 object は削除します（`--keep-empty` で残す）
- `rename-enum-value <schema-id> <field-path> <old> <new>`: enum 値の改名。`values`・`cases` のキー・`default`・（フェーズ申告フィールドなら）`phases.order` と `requiredFrom` / `activeFrom`・全該当文書の現在値が追随します
- `require-field <schema-id> <field-path> --default <値> [--from <フェーズ>]`: 必須化と同時に、値が無い（キー欠落・空）文書へ既定値を一括充填します（`--from` 指定時はそのフェーズに達している文書だけ）
- `convert-type <schema-id> <field-path> <型> [--values a,b,c]`: 決定的な型変換の一括版。スカラー→`array`（1要素に包む）・array→要素の型（1要素は引き継ぎ・空は削除・複数要素は拒否）・string→`enum`（逸脱値があれば一覧つき拒否）／`int`／`number`（解析検証つき）・enum／数値等→`string`・string↔`text`（組込みの型の名前の書き換えだけ。文書は変わらない）
- `rename-definition <module-id> <name> <new>` / `extract-definition <schema-id> <field-path> <name>` / `inline-definition <schema-id> <field-path>`: 名前付き定義の改名（`$ref` を横断書換）・インライン構造の定義化・定義参照のインライン化（参照が残らない定義は削除）。文書は変わりません
- `rename-relation <old> <new>` / `rename-schema-id <old> <new>`: 関係名（レジストリ・スキーマの `relation:`・ビュー）とスキーマID（修飾 `$ref`・`schemaId` 系の参照）の横断改名

共通の安全規則: 改名・移動先のキーが既存文書に存在する等の衝突は**適用せずに中止**します（対象を提示）。アクティビティの指示文など自動書換できない参照は、言及箇所を**警告として列挙**するので適用後に確認してください。派生スキーマ（`derive`）のフィールドは対象外です（導出元文書を修正してください）。適用は保存を伴うため、対象に未保存の編集があるときは先に保存してください（未保存のまま適用しようとすると拒否されます）。

## カバレッジルール（詳細文書の必須化）

スキーマのルート直下に `coverage` を書くと、「指定スキーマの文書にも同じIDが出現する＝詳細文書があること」（出現ベース `detailIn`）を検証できます。一覧と詳細を同一ID（1:1の詳細化。[ids.md](ids.md)）で運用するとき、詳細未作成のIDを機械検出できます。

```yaml
id: screen-list
match: "screens/index.yaml"
coverage:
  - idPattern: "SCR-*"            # 対象ID（省略時はこのスキーマの全ID）
    detailIn:
      schemaIds: [screen-detail]  # 出現先（詳細文書）のスキーマ（必須）
      minCount: 1                 # 必要な出現数（既定 1）
    level: warning                # warning（既定）/ error
    activeFrom: detail-design     # フェーズ機構（後述）: このフェーズに達するまで判定を保留（省略可）
    description: 全画面は画面定義（詳細文書）を持つこと
```

**カバレッジルールは組込みの定義体です**（後述「検査の定義と語彙の定義」）。`coverage` という書き方は、検証の前に基本の検査（その ID が書かれた場所の数の比較）へ展開されて、`constraints` と同じ規則で評価されます。不足の指摘・充足状況の一覧・「詳細文書を作成」のメニュー・詳細文書の側への案内は、すべてこの定義の宣言（`message` / `status` / `responses` / `fixSite`）から作られており、展開結果は CLI `checks` で確認できます。

不足があると、IDを定義している文書（その ID がこのスキーマの文書に書かれている場所）の「検証」パネルに指摘が表示され、同じ ID が書かれた他の文書には案内（情報）が出ます。詳細スキーマの文書には「このスキーマを出現先とするカバレッジで不足している ID」の案内が出ます（フェーズ未到達で指摘が出ていない ID は載りません）。画面上の判定は未保存の編集を含む「見たまま」で行われ、詳細文書を書いた時点で（保存前でも）反映されます（CLI・エージェントなどのヘッドレス経路はディスク基準）。充足状況はID横ぐしビュー・ビューグリッドの状態列でも確認できます。

**被参照数の要求**（「条件を満たす参照を一定数以上受けること」。旧 `requiredBy`）は、正準の綴りへ一本化しました。
1ホップ・無条件なら関係レジストリの `cardinality`（`inMin` 等。§関係レジストリ）、参照元スキーマの限定など条件付き・多段なら `constraints`（`expect: exists` / `count`）で宣言してください。`requiredBy` を書いたスキーマは移行先を案内する定義エラーになります（使い分けの一覧は [docs/DESIGN-CHECK-CATALOG.md](../DESIGN-CHECK-CATALOG.md)）。

## 新しい文書の置き場所とひな型（`filePattern` / `scaffold`）

詳細文書を「詳細文書を作成」（検証パネルの対応）やビューの「作成」で作るとき、**ファイル名を元の要素の値から決める**ことができます。スキーマ直下に `filePattern` を書きます。書かなければ今までどおり `match` から `{id}` だけのパターンを導きます（ディレクトリにワイルドカードの無い単純な glob だけ。`**` を含む `match` のスキーマも、`filePattern` を書けば作成先を決められます）。

```yaml
id: screen-design
match: 40_detail-design/screens/*.{yaml,yml}
filePattern: "40_detail-design/screens/{id}_{name}.yaml"   # 短い書き方
```

- **短い書き方**は `{パス}` を含む文字列です。穴は**元の要素**（その ID の定義出現＝一覧側の要素）の値で埋まります（`{owner.name}` のような入れ子のパスも書けます）。予約の名前は `{id}`（ID）と `{title}`（表示の解決結果。`role: title` ＞ 予約語）の2つで、要素の項目より先に埋まります。
- **完全な書き方**は、検査の `check` に書ける**値の式**（後述「検査の定義と語彙の定義」）そのものです。`of` を省略すると元の要素を読みます。`format` には `with:`（穴の名前 → 式）を添えて、計算した値を穴に差し込めます。

```yaml
match: 40_detail-design/screens/**/*.{yaml,yml}
filePattern:                                          # ドメインごとのディレクトリへ振り分ける
  format: "40_detail-design/screens/{dir}/{id}.yaml"
  with:
    dir: {map: {path: domain}, using: {予約: reservation, 会議室: room}}
```

- **穴が埋まらなければ、作成はエラー**になります（どの穴が埋まらないかを文面に出します。値が未記入のときに、黙って別の名前にはしません）。後退させたいときは `{first: [{path: name}, {path: id}]}` のように書きます。
- **穴に入った値は、ファイル名に使える文字に直されます**（`/` `\` `:` `*` `?` `"` `<` `>` `|` と制御文字は `-` に、前後の空白は落とす）。ひな型に直接書いた `/` はディレクトリの区切りのままです。予約の `{id}` だけは直さず、使えない文字を含む ID は拒否します（今までどおり）。
- **読み込み時の点検**: 代表値で解決した作成先がそのスキーマの `match` に合わなければ、スキーマの読み込みエラーになります。`{id}` を含まないときは注意が出ます（同じ名前になる要素があると、作成は「既に同名のファイルが存在します」で止まります）。項目の改名（スキーマ・リファクタリング）では、`filePattern` / `scaffold` に旧名の言及があれば警告します（自動では書き換えません）。
- **中身**: `scaffold` を書くと、必須の項目の初期値の上に、元の要素から組み立てた内容を重ねられます。
書き方は変換のひな型（CLI `transform` の変換定義の `build` と同じ。`$copy` / `$format`（`$with` で計算した値を穴へ）/ `$map` / `$first` / `$each` / `$zip`（並んだ配列を同じ番号で 1 行に）/ `$when`、
値をそろえる `$date`（年月日を `yyyy-MM-dd` に。`$as` で形）/ `$number`（桁区切りや `¥` を許して数に。`$as: "00"` のような形を添えるとその形の文字に）/ `$trim`（前後の空白を落とす）/ `$case`（名前の書き方をそろえる。`$as` は camel・pascal・snake・kebab・constant。[generate.md](generate.md)）、
配列をまとめる `$group`（`{$group: パスかひな型, $by: キーのひな型, $build: ひな型}`。キーが同じ要素ごとに、まとまり `{key, items}` をいまの場所にして組み立てる。まとまりの順はキーが初めて出た順で、キーが無い要素は入らない。`$bind` でまとまりに名前を付けられる）/ `$entries`（`{key, value}` の並びからマップを作る。同じキーは後の値で置き換える）、
変更候補の競合を検査して合成する `$compose`（[generate.md「変更候補を合成する」](generate.md#変更候補を合成する)）、
文面を指定してエラーで止める `$fail`（[generate.md「入力エラーで生成を止める」](generate.md#入力エラーで生成を止める)）、
条件には配列を受け取る `includes` / `includesAny`（`{path: creates, includes: todo}`）と、値の種類の `is`（`{path: tags, is: array}`。[generate.md「値の種類で分ける」](generate.md#値の種類で分ける)）も書けます、
値の式で計算する `$value`（検査の `check` やビューの列と同じ値の式を、いまの場所で計算する。例 `{$value: {multiply: [{path: unitPrice}, {path: quantity}]}}`・`{$value: {sum: {each: {path: lines}, value: {multiply: [{path: unitPrice}, {path: quantity}]}}}}`。四則演算・集計・日付の部分など。線を辿る `all` などは使えません）。
繰り返し（`$each`・`$zip`）の中では `$index`（0 始まり）と `$position`（1 始まり。`{$number: $position, $as: "00"}` で `01`）が使え、条件の `path` にも書けます（`{$when: {path: $index, gt: 0}, $then: …}`）。いまの場所＝元の要素。[cli.md](cli.md)・skill の取り込みの `build` は [ai.md](ai.md)）です。ルート直下の ID の項目には、今までどおり ID が入ります。

```yaml
scaffold:
  name: {$copy: name}                           # 一覧側の name を写す
  summary: {$copy: summary}
  source: {$format: "{id}（画面一覧から作成）"}
```

- **仕組み（項目の印）**: `filePattern` は、メタスキーマで項目に `expression: true` の印が付いているだけの、ふつうの項目です。利用者のスキーマの項目（`type: string` / `text`）にも同じ印を書けます——その項目の値は値の式でもよくなり（短い書き方でも完全な書き方でも）、式として読めない値は検証で「「項目名」（場所）の式が読めません」と指摘されます。式を何に使うか（いまの要素は何か）は、その値を使う側が決めます。
- **どこに効くか**: 検証パネルの「詳細文書を作成: ID（スキーマ）」（不足の指摘の文面 `{create.places}` にも、評価した実際のパスが出ます）・ビューの詳細列の「作成」（`detail.filePattern` も同じ式。
行の要素の値で埋まります）・CLI `view` の `detailCreatePath`・エージェントの `read_view` の「詳細: 未作成（filePattern: … → 作り先）」。ビューの `newRow.filePattern`（ファイルモード）は行がまだ無いので、書ける穴は `{id}` だけです（他の穴は定義エラー）。
式に書けるのは値の計算だけで、条件分岐・今日の日付・連番は書けません（連番は ID の採番、今日の日付は次の節で）。

## 保存時に自動で入る値（`auto`）

日付・時刻・日時の項目に `auto: created` / `auto: updated`、整数の項目に `auto: revision` と書くと、保存のときに値が自動で入ります。

```yaml
fields:
  - { key: created_on, label: 作成日, type: date, auto: created }
  - { key: updated_on, label: 更新日, type: date, auto: updated }
  - { key: revision, label: 版, type: int, auto: revision, format: "'rev-'000" }
```

| 印 | 書ける型 | 新しい要素 | 中身が変わった要素 |
|---|---|---|---|
| `created` | date / time / datetime | 今の日付・時刻（値が空のときだけ） | 触らない |
| `updated` | date / time / datetime | 今の日付・時刻（値が空のときだけ） | 今の日付・時刻 |
| `revision` | int | 1（値が空のときだけ） | 保存済みの値 +1 |

- **要素**＝その項目を持つ object。配列の要素なら要素ごと、ルートなら文書全体になり、要素の変更は親の文書のものも動かします。
- **いつ入るか**: 保存（`Ctrl+S`・すべて保存）の直前、変更セットの適用（エージェント・CLI・skill）、一括変更、新しい文書の作成と配列の「追加」（初期値で埋まります）。スキーマ・リファクタリングと Undo / Redo では入りません。
- **「変わった」の決め方**: 保存済みの内容と比べます（コメントや表記の違いは数えず、自動の項目は比べません）。要素の対応は `type: id` の項目があれば ID、無ければ位置です（ID の無い配列の先頭に挿すと、ずれた要素も変わったと見えます）。
- **履歴**: 「自動の値を設定: …」という履歴 1 件になり、保存直後の `Ctrl+Z` で日付と版だけ戻ります。入れる値が同じなら履歴は増えません。
- **値の形**: 日付 `2026-10-05`・時刻 `14:30:15`・日時 `2026-10-05 14:30:15`。版は素の数で、見せ方は `format`（`'rev-'000` → `rev-003`）。
- 手で直せますが、中身を変えて保存すると自動の値が優先されます。新しい要素に書かれた値（取り込みなど）は残します。型に書けば引き継がれ、`expression` とは併用できません。
- 日付の型に名前を付けた項目（例 `type: 年月日`）にも書けます。空の値（`''`）は値が無いのと同じに扱うので、操作で日付を空にして足した行には、適用した日が入ります。

## フェーズ機構（工程に応じた検証の強弱）

要件定義→論理設計→物理設計のように、1つの論理要素（例: データモデルの1エンティティ）を複数の工程にまたがって記述していく運用では、後工程の項目を要件定義の時点で必須にすると検証エラーが大量発生してしまいます。`phases` を宣言すると、「この項目はこのフェーズ以降で必須」という**累積的な**必須化ができます。

```yaml
id: entity
match: "models/**/*.yaml"
phases:
  key: phase              # 現在フェーズを申告するルート直下のキー（省略時 phase）
  order: [requirements, logical-design, physical-design]
root:
  type: object
  fields:
    - key: phase
      type: enum
      values: [requirements, logical-design, physical-design]
      default: requirements
    - key: name
      type: string
      required: true       # 無条件必須（全フェーズで必須）
    - key: columns
      type: array
      requiredFrom: logical-design   # logical-design 以降で必須。requirements 段階の未記入はエラーにしない
      item: { type: object, fields: [ { key: name, type: string, required: true } ] }
    - key: physicalName
      type: string
      requiredFrom: physical-design  # 物理設計以降で必須
coverage:
  - detailIn: { schemaIds: [table-design] }
    activeFrom: physical-design      # 物理設計に達するまではカバレッジ判定を保留する
    level: error
```

挙動の要点:

- 文書はルート直下の申告キー（既定 `phase`）で現在フェーズを記載します。未申告・未知の値は**先頭フェーズ**（最も緩い判定）として扱われ、未知の値には警告が出ます。
- `requiredFrom` は「そのフェーズ**以降**で必須」（累積的）。現在フェーズより先の工程に属する項目の未記入はエラーにならず、代わりに「検証」パネルにフェーズ別の記入進捗（例: `logical-design: 1/2 記入`）として表示されます。フェーズが進むと、過去に必須化した項目は引き続き必須のままです。
- `required: true` と `requiredFrom` は併用できません（メタスキーマ検証でエラー）。
- カバレッジルールの `activeFrom` は「IDを**定義している文書**の現在フェーズがそのフェーズに達してから判定する」という保留を表します。未到達の間は「フェーズ未到達」として区別表示され、検証エラー・警告にはなりません（ID横ぐしビュー・ビューグリッドの状態列も同様に区別表示します）。
- 文書の物理的な分割単位（1文書で全工程を書くか、工程ごとにファイルを分けて段階的詳細化するか）はどちらでも成立します。工程ごとに分けた運用では、後工程のスキーマだけ `requiredFrom` を使わず素の `required` で書いても構いません。

CLI `validate` の出力にも、`phases` を宣言したスキーマの文書には `phaseProgress`（フェーズごとの記入済み／総数）が付与されます。


## メタスキーマ（`_schemas` 文書の編集・検証・AI生成）

`_schemas/` 配下のスキーマ文書自体にも、組込みのメタスキーマ（ID `builtin-schema`）が適用されます。

- スキーマ文書は「設計」で編集します。表示メニュー（⋯）の「汎用フォーム」ではメタスキーマで編集できます。文書操作（⋯）の「AIで作成」ではドラフトを生成できます。
- 検証パネル・CLI `validate` はスキーマ文書をメタスキーマで検査します（例: `type` の値が選択肢外、`fields` は `type: object` のときのみ有効、`scope` のキー名間違い）。定義として読み込めない致命的な問題は従来どおりスキーマ読込エラーとして表示されます。
- 一般スキーマの `match` は `_schemas/` には適用されません（catch-all パターンの誤適用を防止）。メタスキーマを差し替えたい場合は、同じID（`builtin-schema`）のスキーマを `_schemas` に置くと上書きできます。
- エージェントの `_schemas` への書込禁止は従来どおりです（メタスキーマは編集・検証のためのもので、書込経路は増えません）。

## スキーマ推測（既存文書からのドラフト作成）

スキーマを書く前にYAML文書が既にある場合、既存文書からスキーマのドラフトを推測できます。

- **入口**: ファイルツリーで文書を選択して「スキーマ推測」ボタン（魔法の杖アイコン）、設計スペース「スキーマ」の「既存文書から推測…」、または CLI `infer-schema`。
- **推測の内容**: glob に一致する複数文書をマージし、①値の実例からの型推測（`int` / `number` / `boolean` / `date` / 長文は `text`）②参照の認識——命名規約（`ref` / `*_ref` / `refs` / `depends_on` 等。
[ids.md](ids.md) の参照認識と同じ規約）に加え、全値がサンプル中の論理IDと一致するフィールドも `ref` と推測 ③小さく反復する値集合の `enum` 候補化（3件以上＋同じ値の反復が条件。IDらしい値＝既存IDと一致・`SCR-001` のようなID形式は enum にしません）④全文書に出現するキーの `required` 候補化 ⑤`id` キーの `type: id` 化 — を行います。
構造が文書間で揺れるキーは `any` になります。
- **仕上げ**: 生成された `_schemas/<ID>.yaml` はドラフトです（先頭にその旨のコメントが付きます）。メタスキーマ検証・スキーマ設計画面で型や必須を確認・調整し、サンプルYAML生成（プレビュー）を逆方向の検算に使ってください。既存のスキーマファイルは上書きしません。

## 派生スキーマ（`derive`: 文書から検証スキーマを導出する）

テーブル定義書のような「実質スキーマの文書」がある場合、その文書を二重にスキーマへ書き写す代わりに、`derive:` を宣言したスキーマ（テンプレート）が導出元文書から検証スキーマを**ロード時にコンパイル**します。

```yaml
# _schemas/record-template.yaml
id: record-template
name: レコード検証
derive:
  from: "tables/**/*.{yaml,yml}"     # 導出元文書（テーブル定義書）の glob。予約ディレクトリは不可
  # each: entities                   # 1文書内の配列要素ごとに導出する場合は配列パスを指定（省略時は文書ルート）
  id: "record-{id}"                  # 導出スキーマのID。{パス} は導出元要素の値で置換される
  name: "{title} レコード"
  match: "records/{id}/**/*.{yaml,yml}"  # 導出スキーマの適用先（`,` を含む {a,b} は glob 構文として残る）
  fields:                            # 写像の語彙（path / map / default）は skill の列マッピング（[ai.md](ai.md)）と同じ
    source: columns                  # フィールド一覧にする配列のパス
    key: name                        # 各要素のこの値 → フィールドのキー
    label: label                     # 任意: 表示ラベル
    description: note                # 任意: 説明
    required: required               # 任意: 必須（真偽値）
    type:                            # 任意: 型の写像（省略時はすべて string）
      path: dataType
      map: { varchar: string, bool: boolean, number: int }
      default: string
root:                                # 任意: 全導出スキーマ共通のフィールド（先頭に合成される）
  type: object
  fields:
    - { key: id, type: id, required: true }
```

- 上の例では `tables/tbl-task.yaml`（`id: TBL-TASK`、`columns` 配列）から、`records/TBL-TASK/**` に適用されるスキーマ `record-TBL-TASK` が導出されます。テーブル定義書に列を足して保存すると、レコード文書は**すぐに新しいルールで再検証**されます。
- `derive` を宣言したスキーマ自身はどの文書にもマッチしません（`match` は書けません）。導出スキーマはファイルとしては存在しない読み取り専用の成果物で、`coverage` / `phases` / `definitions` はテンプレートから引き継がれます。
- 導出できない要素（プレースホルダ値の欠落・フィールドキーの欠落・IDの重複・未知の型）は、理由付きでスキーマ読込エラーに報告されます（他の導出は継続します）。
- 導出元文書は通常の文書なので、エージェントの変更セットが（承認を経て）検証ルールを変えることがあります。このため**導出元文書への自動適用（`approval: auto`）は常に承認待ちへ降格**されます（[ai.md](ai.md)）。

