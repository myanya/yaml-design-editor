# エンティティ定義の生成処理と対応範囲

[ADR-0039](../../../docs/decisions/0039-finalized-design-items.md) と、[属性・ビューの案](entity-definition-plan.md)に従う。
既存のエンティティ定義書・横断の項目一覧・C/U とテーブル生成は、検査した確定項目へ切り替えた。
これは実装の到達点であり、設計書のオーナーレビュー完了ではない。

## 到達点と残る作業

| 区切り | 到達条件 | 状況 |
|---|---|---|
| 既存ビューの切り替え | 明記を保ってオーバーライドし、個別・横断・後段が同じ確定値を読む | 接続済み。型・参照・側面間の食い違い・受け付けない入力を検査 |
| 追加と方式の拡張 | 人や規則が追加した項目もオーバーライドし、成立条件を検査する | 区分の追加・指定・オーバーライドを接続済み。方式の展開は、同時更新を版で検出する方式（`optimistic-lock`）を、項目・テーブルの列と、対象エンティティがそのエンティティの操作（読んだときの版を渡す入力・前提・効果）まで接続した。対象エンティティが子エンティティの操作は、親の行を読んでチェックする。その他の個別の追加と、ほかの方式は残る |
| 内容のレビュー | 必要な属性・表示・根拠を確認し、オーナーが了承する | エンティティ・テーブルを含む設計書全体で、内容と整合性のレビューを継続 |

エンティティ・テーブル以外の対応範囲・接続・確認手順は、[設計書の確定と全体レビュー](design-document-migration-plan.md)にある。

条件付き必須・項目間の業務規則・CRUD の R/D は保留する。SQL・Java の具体的な型は詳細設計で扱う。
今の TODO だけで足りるかではなく、設計書として必要な内容と業務モデルの構造から過不足を判断する。

## 入力と保存先

| 場所 | 内容 | 編集する側 |
|---|---|---|
| `.yde/schemas/business/` | 業務モデル（型・エンティティ型・操作）。変換定義が直接読む | 人（samples/todos を直してコピーする） |
| `design/basic/inputs/policies.yaml` | 全体の方針指定。新しい設計項目の追加（`additions`。現在は区分の定義。ID は `ADD-`）と、方式の指定（`specifications`。ID は `SPC-`） | 人 |
| `design/basic/inputs/decisions.yaml` | 個別のオーバーライド（`decisions`。ID は `BDEC-`）。対象の ID と置き換える値を、1 つの一覧に書く（エンティティ・項目・区分・操作・操作の入力・画面とその部品・メッセージ。区分の割当も、ここに書く） | 人 |
| `design/basic/final/types.yaml` | 確定した論理型 | 生成（`basic-types`） |
| `design/basic/final/classes.yaml` | 確定した区分 | 生成（`basic-classes`） |
| `design/basic/final/entities/<エンティティ>.yaml` | 確定したエンティティ・項目・操作・C/U。1 エンティティ 1 ファイル（ファイル名は、業務モデルのエンティティ型の ID）。エンティティの並び順は、レコードの `seq` | 生成（`basic-entities`） |
| `design/basic/composed/review.yaml` | 確定の後の検証結果（検証したファイルの一覧。ステップ 6-4 で、`composed/final.yaml` から名前を変えた） | 生成（`basic-final`） |
| `design/basic/composed/input-check.yaml` | 入力バリデーションの結果（ステップ 6-4 で、`composed/documents/` のフォルダを無くした） | 生成（`basic-document-input-gate`） |

旧 `ledger.yaml` の区分定義は追加へ、割当は個別のオーバーライド（対象 `ENT-…`、`set` の `entityClass`）へ移した。
人が書く入力は、この 2 ファイルだけである（ステップ 6-2 で、`inputs/entities/additions.yaml`・`inputs/entities/corrections.yaml`・`inputs/operations/corrections.yaml`・`inputs/screens/corrections.yaml`・`inputs/decisions.yaml` の 5 ファイルをまとめた。
個別のオーバーライドの ID は `BDEC-` に統一し、`COR-` は無くした。区分の割当の方式 `entity-class` も無くした）。
どちらのファイルも、先頭に `inputId`（`INPUT-basic-policies`・`INPUT-basic-decisions`）を書く。入力バリデーションは、この ID でファイル全体を読んで検証する。
追加の `designId`・オーバーライドと指定の `target` は文字であり、生成中のレコードで対象を確認する。
通常の設計 ID と参照は確定文書にだけ登録し、前回の生成物へ頼らない。

`design/basic/derived/` と、`design/basic/composed/` のほかのファイル（候補・採用記録・解決し直した業務モデル）は、古い多段のパイプラインの中間ファイルだった。
確定したレコードを作る変換定義が読まなくなったので、変換定義 10 本・スキーマ・ビューと一緒に削除した（ステップ 5-3）。`design/basic/composed/` に残るのは、上の 2 つの検証結果だけである。

## 現在の変換経路

変換定義 1 本が、業務モデルと人が書く入力を直接読んで、レコードを作る（ADR-0042。中間ファイルを持たない）。

1. `basic-document-input-gate`（入力バリデーション）が、入力の 2 ファイルを、ファイル全体でスキーマ（`basic-policies`・`basic-decisions`）で検証し、受け付ける範囲（下の「オーバーライドの対応範囲」）を検査する。
2. `basic-types` が、業務モデルの名前付きの型と、項目が使う組込み型から、論理型のレコードを作る。違う名前から同じ ID ができる型と、型の中の項目は、生成を止める。
3. `basic-classes` が、追加から区分のレコードを作る。区分の名前の重複は生成を止める。
4. `basic-entities` が、業務モデルのエンティティ型と操作から、エンティティ・項目・操作・書込のレコードを作る（1 エンティティ 1 ファイル。`each: entities`）。
   - レコードを作る前に、検査（`checks`）で入力エラーを止める。項目へのオーバーライドの競合と存在しない対象、値の制約のオーバーライドの入力エラー（下の「オーバーライドの対応範囲」）、
     側面の間の値の食い違い、同じ ID のレコード、方式が追加する項目のキーの重なり、エンティティ・操作を対象にした入力の対象と、割り当てた区分があること。
   - 同じ項目の値やネストが側面間で食い違えば停止する。業務モデルの食い違いは業務モデルを直す（オーバーライドした属性は、オーバーライドの値で比べる）。
     属性ごとに比べるので、エラーの文面に、違う属性と側面のスキーマが出る（例 `「FLD-todo.id」の 側面ごとの値.description に異なる規則の既定値 があります（根拠: todo-detail、todo-list）`。ネストの違いは `側面ごとの値.fields` のように、入れ物の属性で出る）。
   - 項目へのオーバーライドを、レコードへ直接適用する（業務スキーマの原文は変えない）。
   - 区分の割当（エンティティへのオーバーライドの `entityClass`）を適用する。区分を対象にした方式の指定（`rule: optimistic-lock`）は、確定した区分がその区分のエンティティ（子エンティティを除く）に項目「版」を追加する（`addedBy` に指定の ID。子エンティティには、追加しなかった理由を根拠に残す）。
5. 2〜4 は、レコードごとに根拠（`origins`）を付ける。導出元、業務モデルの宣言（明記と継承。原文の場所）、オーバーライド・指定・追加の順である。
6. `basic-final` が、3 種のレコードを、スキーマと ID 参照で検証する（業務モデルのスキーマとビュー定義は、`$validate` の `scopes: [business]` で検証にだけ追加する）。オーバーライドと指定の対象が、確定したレコードにあることも検証する。

2〜4 が共有する規則（値の組み立て・宣言の対応付け・確定と根拠）は、規則ライブラリ `basic-values`（`.yde/transforms/design/basic/lib-basic-values.yaml`）にある。
選択肢を絞る指定（`values`）の検査の規則は、規則ライブラリ `basic-choices`（`lib-basic-choices.yaml`）にあり、`basic-entities`・`basic-operations`・`basic-queries`・`basic-rules` が取り込む。
2〜4 の入力エラーの検査は、各定義の `checks`（`build` の前に評価する検査）にある。文面を指定して止める検査は `$fail`、対象の有無と競合は `$compose` を使う。正規表現・書式・`unique` の要素の形・`default` の値は、本体と同じ検査（`$fieldIssues`）に渡し、返った違反の文面を `$fail` で止める。
1 にも `checks` があり、ファイル全体を読めない入力（先頭の `inputId` が決まった値でない・ファイルが無い）と、方式の指定の組み合わせを `$fail` で止める。
依存関係は `dependsOn` で明示する（2〜4 は 1 に、4 は 2 と 3 に、6 は 2〜4 に依存する）。今回成功した依存出力だけを読み、前回の生成物を隠す。
ビューと `detail-tables` などの下流は、2〜4 のレコードを読む。6 には依存しないので、部分生成では 6 は実行されない。入力エラーは 1 と、2〜4 の検査が止める。
循環・競合・型のエラー・受け付けない入力があれば、後続と計画全体の書き込みを止める。
この経路へ `stage` を再適用しない。

## オーバーライドの対応範囲

オーバーライドは、レコードへ直接適用する。業務スキーマの原文を変えて、型を解決し直すことはしない。
個別のオーバーライドは、`design/basic/inputs/decisions.yaml` の 1 つの一覧（`decisions`）に、種類の違う対象を並べて書く。
各変換定義は、対象（`target`）の接頭辞で、自分の扱う種類だけを読む。

| 対象 | 置き換えられる属性 | 適用する定義 |
|---|---|---|
| エンティティ `ENT-` | `label`・`description`・`entityClass`（区分の割当。区分の ID `CLS-…` を書く） | `basic-entities` |
| 項目 `FLD-`（エンティティの項目と、その中の項目） | `label`・`description`・`required`・`default`・`minLength`・`maxLength`・`pattern`・`format`・`min`・`max`・`unique`・`values`（選択肢を絞る） | `basic-entities` |
| エンティティの操作 `OPS-` | `label`・`description` | `basic-entities` |
| 区分 `CLS-` | `label`・`description` | `basic-classes` |
| 操作 `ACT-` | `label`・`description`・`submit`（入力の送り方） | `basic-operations` |
| 操作の入力 `PRM-` | `label`・`description`・`required`・`default`・`minLength`・`maxLength`・`min`・`max`・`pattern`・`format`・`multiline`・`values`（選択肢を絞る）・`initial`（はじめの値） | `basic-operations` |
| 画面 `SCR-`（入力画面 `SCR-操作.input`・確認画面 `SCR-操作.confirm` を含む） | `label`・`description`・`url`・`request`・`executeRequest`・`backRequest`（画面の種類ごとに、置き換えられる値が決まる） | `basic-screens` |
| 絞り込み `FLT-`・セクションと表 `SEC-`・ボタン `BTN-` | `label` | `basic-screens` |
| メッセージ `MSG-` | `text` | `basic-messages`（変えたテキストは、詳細設計のメッセージ `detail-messages` のレコード `DMSG-` を通って、プログラム設計と `app/` へ届く） |

対象にできるのは、この表の種類だけである。型 `TYP-` と書込 `CRUD-` は、原因を示して止める（下の表）。ほかの接頭辞（知らない接頭辞、前提 `PRE-`・効果 `EFF-` など）は、対象の形の検査で止まる。
どの種類の対象も、どれかの定義が必ず読む。存在しない ID を対象にしたオーバーライドは、その種類のレコードを作る定義（上の表の「適用する定義」）の `$compose` が、対象の無い変更として止める
（部分生成では、その定義が実行されるときに止まる。全体の生成では、必ず止まる）。
何も置き換えないオーバーライド（`set: {}`）は、対象が存在しなくても `$compose` に届かないので、入力のスキーマの条件（`set-not-empty`）が、対象の種類に関係なく止める。

個別のオーバーライドの入力の検査は、次の 4 段である。

| 検査 | 止めるもの | 止める場所 |
|---|---|---|
| ファイル全体の検証（スキーマ `basic-decisions`。`basic-design-contract` の「オーバーライド」） | ID の形（`BDEC-…` でない ID。古い形の `COR-…` も）、同じ ID の重複、対象の形（上の表に無い接頭辞）、スキーマに無いキー（`corrections` など）、文字でない対象・理由、`set` に無いキー（どの種類でも書けないキー。`unknownFields: error`）、対象の種類に合わないキー（ほかの種類では書けるキー。種類ごとの条件 `set-fits-<種類>`）、空の `set`（条件 `set-not-empty`）、数・真偽値で書く属性（`minLength`・`maxLength`・`min`・`max`、`required`・`multiline`）に書いた文字（`maxLength: abc`・`required: 'true'`。`set` の項目の型） | `basic-document-input-gate`（入力のスキーマなので、`./yde validate` でも指摘される） |
| 受け付ける範囲（スキーマ `basic-input-gate` の `constraints`。オーバーライド 1 件の属性 1 つを 1 行にして検査する） | 対象の種類ごとの、表に無い属性。型 `TYP-`・書込 `CRUD-` へのオーバーライド。空の名称、文字でない名称・説明・区分の割当 | `basic-document-input-gate` |
| 対象があること・同じ対象の同じ属性への異なる値 | 存在しない ID、競合 | 対象の種類のレコードを作る定義の `$compose` |
| 値の検査（属性ごと） | 値の種類、業務モデルより緩い値、選択肢、画面の種類に合わない値 など | 対象の種類のレコードを作る定義の検査（`$fail`） |

- 項目の値の制約は、その項目のレコードだけを変える。型のレコードと、同じ型を使うほかの項目は変わらない。テーブルのカラム・DDL まで反映される。操作の入力（`PRM-`）には反映されない（操作の入力を対象にした個別のオーバーライドで変える）。
- 配列（`item`）・マップ（`value`）・object（`fields`）・選択肢（`cases`）の中の項目も、`FLD-todo.comments.item.body` のような ID を対象にして、同じように置き換えられる。型から継承した選択肢の中の項目も対象にできる。
- 文字数と数の範囲（`minLength`・`maxLength`・`min`・`max`）は、狭めるだけである。`maxLength`・`max` を大きくする、`minLength`・`min` を小さくするなど、業務モデルの制約より緩い値は受け付けない。
  `required: false`（必須を外す）と `unique: false`（重複の禁止を外す）は、緩める方向だが受け付ける。
- 属性の値は、その属性の値の種類で書く。文字数と数の範囲（`minLength`・`maxLength`・`min`・`max`）は数、`pattern`・`format` は文字のある文字列、`required` は真偽値、`label`・`description` は文字である。
  配列・マップ・`null` と、種類の違う値（`maxLength: abc`・`maxLength: '50'`・`required: 'true'`）は受け付けない。操作と操作の入力へのオーバーライド（`ACT-`・`PRM-`）も同じである。
- 属性は、項目の基底の種類に合うものだけを書ける。`minLength`・`maxLength` は string（text も基底の種類は string）、`min`・`max` は int・number、`format` は int・number・date・time・datetime、
  `unique` は array、`pattern` は string・id・ref・file・date・time・datetime。属性と基底の種類の対応は、スキーマの定義の検査と同じである。
- 重複の禁止（`unique`）は、`true`・`false` か、比べる項目のキーの一覧（例 `[body]`）で書く。配列の要素の形に合うものだけを書ける（スキーマの定義の検査と同じ検査を使う）。
  `true` は、要素がスカラー（文字・数・選択肢・参照など）の配列に書ける。キーの一覧は、要素が object の配列（要素がエンティティの配列も）に書け、キーは要素の項目にあるものに限る。
  要素が再帰する型の配列（例 型 `part` の項目 `next` が、`part` の配列）では、キーを、その型の項目と照合する
  （業務モデルは、同じ型に戻る箇所の要素を `recursiveType` で打ち切り、項目を持たせないので、検査は、業務モデルの名前付きの型 `types` から項目のキーを読む）。
  `true`・`false` は、引用符を付けずに書く（`unique: 'true'` は文字なので、受け付けない）。キーの一覧の要素は、項目のキー（文字）だけである（`[[body]]` のような配列の配列は、受け付けない）。
  `true` とキーの一覧は、レコードの `unique` に入る。明細テーブルになる配列（要素がスカラーか object の配列）では、テーブルの一意インデックス（親の ID と、要素かキーのカラム）になる。
  要素がエンティティの配列（子エンティティ）では、レコードには入るが、子エンティティのテーブルに一意インデックスは作られない（5-2 より前からの動作）。
- 初期値（`default`）は、項目の基底の種類に合う値で、選択肢のある項目では選択肢の 1 つに限る。
  - 値の形: 値が 1 つの基底の種類（string・int・number・boolean・enum・date・time・datetime・file・id・ref）の項目には、値を 1 つ書く。配列とマップ（空の `[]`・`{}` も）は受け付けない。
  - `default: null` は、どの項目でも受け付けない。オーバーライドでは、初期値を外せない（項目が初期値を持つかどうかは業務の事実なので、業務モデルを直す）。
  - 空文字（`default: ''`。空白だけの文字も）は、基底の種類が string の項目の初期値として受け付ける（file・id・ref の項目でも止めない）。int・number・boolean・enum・date・time・datetime の項目では受け付けない。
  - 配列の項目の初期値は配列で、マップと object の項目の初期値はマップで書く（値 1 つは受け付けない）。
  - 値の中身（基底の種類に合う値か、選択肢の 1 つか）を検証するのは、基底の種類が string・int・number・boolean・date・time・datetime・enum の項目である。
    値の種類も合わせる。string の項目に数・真偽値（`default: 12345`）、int・number の項目に、引用符を付けた数（`default: '1'`）は受け付けない。
    enum の項目の初期値は、残す値（`values`）と同じ書き方で、選択肢の `value` を、文字か整数で書く（選択肢が `'1'`・`'2'` なら `default: 1` も `default: '1'` も通る。真偽値と小数は、引用符を付けて文字で書く）。
    配列・マップ・object の項目の初期値の中身と、参照・ID・ファイルの項目の初期値の中身（参照先があるか、など）は、検証しない。
  - 初期値は、オーバーライドを適用した後の値の制約（`minLength`・`maxLength`・`min`・`max`・`pattern`）に合うこと（基底の種類が string・int・number・date・time・datetime の項目）。
    オーバーライドした初期値が業務モデルの制約に合わない場合（`min: 1` の項目に `default: 0`）も、業務モデルの初期値が、狭めた制約に合わなくなる場合（初期値 5 の項目に `min: 6`）も、生成が止まる。
    後者は、初期値も一緒にオーバーライドする（`set: {min: 6, default: 7}`）。
- 選択肢（`values`）は、絞るだけである。基底の種類が enum の項目に、残す値（選択肢の `value`）の一覧を書く（例 `set: {values: [HIGH, LOW]}`）。
  - レコードの `values` には、業務モデルの選択肢のうち、残す値だけが、業務モデルの順と表示名のまま残る（書いた順には並べ替えない。表示名と順は変えられない）。
    根拠（`origins`）には、書いた一覧がそのまま残る。型のレコードと、同じ型を使うほかの項目は変わらない。
  - 一覧には、値を 1 つ以上、1 回ずつ書く。業務モデルの選択肢に無い値は書けない（選択肢の追加はできない。業務モデルを直す）。
    残す値は、文字にして、選択肢の `value` と比べる（業務モデルの展開は、選択肢の `value` を文字にする。スキーマの `values: [1, 2, 3]` は `'1'`・`'2'`・`'3'`）。
    整数の選択肢は、数（`[2, 1]`）でも、引用符付きの文字（`['2', '1']`）でも書ける。数の `2` と文字の `'2'` は同じ値で、両方書くと重複になる。
    真偽値と小数は、引用符を付けて文字で書く（`['1.5']`・`['true']`。`1.0` と `1`、`yes` と `true` のような、表記の違う同じ値を取り違えないため、引用符の無い真偽値と小数は止まる）。
  - 絞った結果と合わない設計は、生成が止まる。残す値に無い初期値（業務モデルの `default` か、オーバーライドした `default`。`default` も一緒にオーバーライドすれば通る）、
    状態の項目で、状態が使う値を外す指定、選択肢ごとの項目（`cases`）を持つ値を外す指定は、`basic-entities` が止める。
    外した値を名指しで使う設計は、その値を読む段が止める（下の表）。
  - 後段には、項目のレコードの `values` を読むところへ届く: 詳細画面と一覧の表示名（画面設計と、Web の確定設定）、テーブルの CHECK 制約（DDL。テーブル設計書のビューが、導出元の項目から読む）。
    型（`TYP-`）から作る共有の定義（一覧の検索条件の入力の選択肢・状態の Java の enum）は、型のままである。
  - 操作の入力（`PRM-`）には届かない。項目へ直接書く入力の選択肢が、項目より広いと、生成が止まる。操作の入力を対象にした個別のオーバーライド（対象は `PRM-`）の `values` で、入力も同じ値に絞る。
    入力の選択肢は、入力画面の選択肢・処理フローの入力のチェック・Service の入力の検証まで届く。
- 適用後に、`minLength` が `maxLength` を、`min` が `max` を超える指定は受け付けない（別々のオーバーライドが書いた値も、合成した結果で比べる）。
- 形（`pattern`）は、型の形に追加する（両方を満たす形の配列になる）。正規表現として読めない形は受け付けない。`unique: false` は、指定を外す。
- 名称（`label`）は、空にできない（エンティティ・区分・操作の名称も同じ）。
- 書式（`format`）は、項目の基底の種類の書式として読めるものだけを書ける（int・number は `DecimalFormat`、date・time・datetime は `DateTimeFormatter` のパターン）。
- `false`・`0`・空文字・空配列はキーが無い場合と区別する。

次のものは受け付けない。原因を示したエラーで、生成が止まる。業務モデルを直す。

| 入力 | 止める場所 |
|---|---|
| 型 `TYP-` へのオーバーライド（制約も説明も。組込み型も） | `basic-document-input-gate` |
| 型の中の項目（`FLD-<スキーマ>.<型名>.…`）へのオーバーライド | `basic-types` |
| 項目の型・基底の種類（`type`・`base`）の変更 | `basic-document-input-gate` |
| 上の表に無い属性（対象の種類ごと）、書込 `CRUD-` へのオーバーライド | `basic-document-input-gate` |
| 対象にできない種類の ID（上の表に無い接頭辞）、`BDEC-…` でないオーバーライドの ID（古い形の `COR-…` も） | `basic-document-input-gate`（ファイル全体の検証） |
| ファイル全体を読めない入力（先頭の `inputId` が `INPUT-basic-decisions`・`INPUT-basic-policies` でない、ファイルが無い） | `basic-document-input-gate` の検査（`$fail`） |
| 対応していない方式（`optimistic-lock` 以外。区分の割当を方式で書いた `entity-class` も）、指定の `uses` | `basic-document-input-gate` |
| 対象の種類が方式に合わない指定（`optimistic-lock` の対象が区分でない） | `basic-document-input-gate` |
| 方式に必須の設定が無い指定（`optimistic-lock` の `settings.key`・`settings.label`） | `basic-document-input-gate` |
| 区分以外の追加（`kind` が `class` でないもの） | `basic-document-input-gate` |
| 空の名称（`label: ''`）、同時更新の版（`optimistic-lock`）の未対応の設定（`key`・`label` 以外） | `basic-document-input-gate` |
| 文字でない名称・説明（`label`・`description` に数・真偽値・配列・マップ。`FLD-`・`ENT-`・`CLS-`・`OPS-`）、文字でない区分の割当（`ENT-` の `entityClass`） | `basic-document-input-gate` |
| 同じ ID の入力（`BDEC-`・`SPC-`・`ADD-`。対象の種類が違っても） | `basic-document-input-gate`（ファイル全体の検証。ID は、文書の中で 1 つだけ） |
| 同じ区分への版（`optimistic-lock`）が 2 つ以上（キーが違っても） | `basic-document-input-gate` の検査（`$fail`） |
| 存在しない対象、同じ対象の同じ属性への異なる値（同じエンティティへの、違う区分の割当も）、作っていない区分と、区分でない ID の割当（オーバーライドの `entityClass`） | 対象の種類のレコードを作る定義の `$compose`（`ENT-`・`FLD-`・`OPS-` は `basic-entities`、`CLS-` は `basic-classes`、`ACT-`・`PRM-` は `basic-operations`、`SCR-`・`FLT-`・`SEC-`・`BTN-` は `basic-screens`、`MSG-` は `basic-messages`） |
| 区分の名前（`name`）の重複、同じ ID の区分（`designId`）の追加 | `basic-classes` の `$compose` |
| 業務モデルの制約より緩い値、基底の種類に合わない属性、適用後に最小が最大を超える範囲、`true`・`false`・キーの一覧のどれでもない `unique`（引用符を付けた `'true'`、配列の配列を含む） | `basic-entities` の検査（`$fail`） |
| 値の種類が合わない属性（数でない `minLength`・`maxLength`・`min`・`max`、文字のある文字列でない `pattern`・`format`、真偽値でない `required`） | `basic-entities` の検査（`$fail`。規則ライブラリ `basic-attributes`） |
| 値の形が合わない `default`（値が 1 つの基底の種類の項目への配列とマップ、`null`、int・number・boolean・enum・date・time・datetime の項目への空文字、配列の項目への配列でない値、マップ・object の項目へのマップでない値、string の項目への数・真偽値、int・number の項目への文字、enum の項目への引用符の無い真偽値と小数） | `basic-entities` の検査（`$fail`） |
| 適用後の値の制約（文字数・数の範囲・形）に合わない初期値（オーバーライドした初期値も、業務モデルの初期値も） | `basic-entities` の検査（`$fail`。文面は、本体と同じ検査 `$fieldIssues` が返す） |
| 正規表現として読めない `pattern`、書式として読めない `format`、配列の要素の形に合わない `unique`、基底の種類と選択肢に合わない `default` | `basic-entities` の検査（`$fail`。文面は、本体と同じ検査 `$fieldIssues` が返す） |
| 同時更新の版（`optimistic-lock`）が追加する項目のキー（`settings.key`）が、追加先のエンティティの項目のキーと同じ | `basic-entities` の検査（`$fail`） |
| 違う名前から同じ ID ができる業務モデル（型・型の中の項目・エンティティの項目） | `basic-types`・`basic-entities` の検査（`$fail`） |
| 選択肢を絞る指定（`values`）の入力エラー: 一覧でない値（値 1 つ・マップ・`null`・真偽値）、空の一覧、値 1 つでない要素（配列・マップ・`null`・空文字）、同じ値の重複、業務モデルの選択肢に無い値（文字にして比べる。引用符の無い真偽値と小数も）、enum でない項目への指定（この 1 件だけを報告する。一覧の形と、絞った結果は、enum の項目でだけ検査する） | `basic-entities` の検査（`$fail`） |
| 選択肢を絞った結果と合わない設計: 残す値に無い初期値、状態の項目で状態が使う値を外す指定、選択肢ごとの項目（`cases`）を持つ値を外す指定 | `basic-entities` の検査（`$fail`） |
| 選択肢から外した値を、名指しで使う設計: データ制約の条件（型に書いた決まりは、その型を使う場所の項目で比べる。例 `history[*]` の決まりの `from` は `FLD-todo.history.item.from`） | `basic-rules` の検査（`$fail`） |
| 同: 一覧の条件・セクションの条件・クロス集計の軸・列の計算式（`value`）の中の、集合を読む式（`all`）の条件 | `basic-queries` の検査（`$fail`） |
| 同: 操作の前提の条件・操作が項目へ書く固定の値（配列に追加する要素の項目と、object の項目の中の項目も） | `basic-operations` の検査（`$fail`） |
| 選択肢から外した値が、書き込まれうる設計: 操作が、同じ文書のほかの enum の項目からコピーして書く値（`{$copy: 項目, $of: self}`。書き込まれうる値は、コピー元が状態の項目で操作に遷移があれば、遷移の元の状態の値。それ以外は、コピー元の項目の、絞った後の選択肢のすべて。操作の前提の条件が、コピー元の値を限っていれば、その条件に合う値だけ） | `basic-operations` の検査（`$fail`） |
| 項目へ直接書く操作の入力（`PRM-`）の `minLength`・`maxLength`・`min`・`max` が、項目より緩い。入力の選択肢に、項目の選択肢に無い値がある | `basic-operations` の検査（`$fail`） |
| 操作の入力（`PRM-`）の選択肢を絞る指定の入力エラー（項目と同じ。enum でない入力、残す値に無い既定値も） | `basic-operations` の検査（`$fail`） |
| 操作と操作の入力へのオーバーライド（`ACT-`・`PRM-`）の、値の種類が合わない属性（項目と同じ。配列・マップも、種類の違う値 1 つも） | `basic-operations` の検査（`$fail`。規則ライブラリ `basic-attributes`） |
| 画面の種類に合わない値（例 操作の画面への `url`、詳細画面への `executeRequest`） | `basic-screens` の検査（`$fail`） |

- `$fail` で止めたエラーは「定義 ID: 文面」の形で、文面は入力の ID・対象・属性と、直し方を示す。`$compose` で止めたエラーは「定義 ID.checks: …」の形になる。
- 正規表現として読めるか、書式として読めるか、`unique` が配列の要素の形に合うか、`default` が基底の種類と選択肢に合うかは、変換の条件では検査できない。
  `basic-entities` の検査が、オーバーライドの属性ごとに、項目の定義 1 つを組み立てて、本体と同じ検査（`$fieldIssues`）に渡す
  （`pattern` はその形を持つ string の項目、`format` は対象の項目と同じ基底の種類でその書式を持つ項目、`unique` は対象の項目と同じ要素の形＝要素の基底の種類と要素の項目のキーを持つ配列の項目、
  `default` は対象の項目と同じ基底の種類と選択肢を持つ項目と、その値）。
  返った違反の文面（本体の文面のまま）に、オーバーライドの ID・対象と属性を前に付けて、`$fail` で止める
  （例 `basic-entities: オーバーライド BDEC-900（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([a-z`、
  `basic-entities: オーバーライド BDEC-900（対象 FLD-todo.status）の default: 「初期値」の値「NOPE」は選択肢 [OPEN, …] に含まれていません`）。
- 本体の検査（`$fieldIssues`）は、文字で書く項目（string など）に入れた配列・マップをエラーにせず（警告にとどめる。int・number・boolean・enum の項目に入れた配列・マップは、型のエラーにする）、
  `null` と空文字を「値が無い」と読む。そのため、値の種類は、条件の `is` で先に止める
  （例 `basic-entities: オーバーライド BDEC-900（対象 FLD-todo.title の default）は受け付けません。基底の種類が string の項目の初期値は、値を 1 つ書きます（配列とマップは書けません）`）。
  `default` の値を本体の検査に渡すのは、文字のある値 1 つだけである。`unique` も、`true`・`false`・キーの一覧のどれでもない値は、本体の検査に渡す前に止める（文面は 1 件だけになる）。
- 条件の `equals`・`notEquals`・`oneOf` は、文字のあるスカラーの値でだけ成り立ち、値を文字にして比べる（真偽値の `true` と文字の `'true'` は同じ）。
  `empty` は、`null`・空文字・空の配列・空のマップを、どれも「空」と判定する。
  値の種類（`string`・`number`・`boolean`・`null`・`array`・`map`）で分けるときは、条件の `is` を使う（`basic-entities` の規則 `unique-violations`・`default-violations`）。
- 検査は 2 つに分かれている。属性ごとの検査（`attribute-checks`。上の表の「`basic-entities` の検査（`$fail`）」のうち、オーバーライド 1 件だけで決まるもの）と、
  オーバーライドを合成した結果の検査（`field-checks`。競合と存在しない対象の `$compose`、適用後に最小が最大を超える範囲の `$fail`、側面の間の値の食い違いの `$compose`）である。
  競合や存在しない対象があっても、属性ごとの入力エラーは一緒に報告する（対象の無いオーバーライドの属性は、検査しない）。
  どちらも、オーバーライド 1 件と、その対象の項目（側面ごとに 1 件）の組を、規則 `correction-fields` から読む。
  属性と、その属性を持てる基底の種類の表は、規則ライブラリ `basic-values` の規則 `attribute-kinds` の 1 つである（属性ごとの状態 `attributeStates` と、`unsupported-base` が読む）。
- 設計項目の ID は、業務モデルの名前から機械的に作る。違う名前から同じ ID ができる業務モデルは、同じ ID のレコードを 2 つ作らず、ID と、重なった場所を示して止める。業務モデルの名前を変える。
  - 型: スキーマ `alpha` の型 `beta.item` と、スキーマ `alpha.beta` の型 `item` は、どちらも `TYP-alpha.beta.item`。
  - 型の中の項目とエンティティの項目: スキーマ `extra` の型 `part` の項目 `note` と、エンティティ型 `extra` の項目 `part` の子 `note` は、どちらも `FLD-extra.part.note`。
  - エンティティの中: object の項目 `x` の子 `y` と、キー `x.y` の項目は、どちらも `FLD-<エンティティ>.x.y`。
  - `basic-final` は、ビューの行（ID ごとに 1 行）から文書を組み立て直して検証するので、同じ ID のレコード（`TYP-`・`ENT-`）が 2 件あっても、検証には 1 件しか入らず、重複を検出しない
    （1 つのレコードの中の項目の ID の重複は検出する）。重複は、レコードを作る定義の検査が止める。
- 入力ビュー（`basic-decisions-input` ほか）の行も ID ごとに 1 つなので、同じ ID の入力が 2 つ以上あると、1 つだけが読まれる。入力バリデーションの、ファイル全体の検証が、文書の中の ID の重複として、どちらの場所も示して止める
  （例 `design/basic/inputs/decisions.yaml:[decisions, 4]: ID「BDEC-900」がこの文書内で重複しています`）。
- 「項目へ直接書く操作の入力」の行は、項目の値の制約と選択肢のオーバーライドが、操作の入力に届かないための検査である。項目だけを狭めると、入力が通した値を保存できなくなるので、
  操作の入力を対象にした個別のオーバーライド（同じ `design/basic/inputs/decisions.yaml`。対象は `PRM-`）でも同じ値に狭める。エラーの文面が、狭める入力と値を示す。
  この検査は `basic-operations` にあるので、`basic-operations` に依存しない部分生成（例 `generate <ws> detail-tables`）では実行されない。全体の生成では止まる。
- 操作が書く値の検査（入力が項目より緩い・固定の値・コピーして書く値）は、書き込み先の項目（`FLD-`）のレコードと比べる。書き込み先は、次のように引く（規則 `write-target`・`written-item`）。
  - 項目 1 つへ書く効果（`set`）: パスが、キー 1 つなら、その項目（効果のレコードの `item`）。キーを `.` でつないだパス（object の項目の中の項目。例 `path: frame.kind`）なら、`FLD-エンティティ.frame.kind`
    （効果のレコードの `item` は、パスの先頭の項目 `FLD-エンティティ.frame` のままで、変えていない。検査だけが、パスから引く）。
  - 配列に追加する要素・作る文書・インデックスで指定した配列の要素に書く項目（効果のレコードの `written`）: キーごとの項目（例 `FLD-todo.history.item.from`）。
  - パスから作った ID の項目が無い形は、検査しない: マップの値の中の項目へ書く効果（`path: named.キー.kind`。項目の ID は `FLD-エンティティ.named.value.kind` で、パスからは作れない）。
- 選択肢を絞る指定（`values`）の検査の文面は、オーバーライドの ID・対象と、直し方を示す
  （例 `basic-entities: オーバーライド BDEC-900（対象 FLD-todo.history.item.from の values）は受け付けません。値 DONE は、業務モデルの選択肢にありません。values は、選択肢を絞るだけです（…）。選択肢を追加するときは、業務モデル（.yde/schemas/business）を直します`、
  `basic-operations: 操作 ACT-cancel-todo の効果 EFF-cancel-todo.03（書く項目 to）が、項目 FLD-todo.history.item.to の値 CANCELED を使っていますが、オーバーライド BDEC-900（対象 FLD-todo.history.item.to の values）が、この値を選択肢から外しています。…`）。
  違反は、値ごとに 1 件のエラーになる（変換の語には、配列を 1 つの文字に連結するものが無いので、文面に、残す値の一覧は出さない）。
  - 外した値を使う設計の検査は、「その値を読む段」の定義の `checks` にある（ADR-0042）。絞った項目は、エンティティのレコードの根拠（`origins`）から読む（規則 `narrowed-choices`）。
    絞った項目が無ければ、何も評価しない。状態の項目だけは、状態（`STA-`）・遷移・履歴・操作の前提が広く使うので、入口の `basic-entities` が、状態が使う値を外す指定を止める。
  - 読むのは、条件の `equals`・`notEquals`・`oneOf`（`or`・`not` の入れ子も）と、クロス集計の軸の値、操作が項目へ書く固定の値である。
    一覧の列の計算式（`value`）は、式の入れ子（`map`・`format` の `with`・`count` など）をすべてたどって、集合を読む式（`all`。照合 `match` を持つもの）の条件（`where`）を読む。次のものは検査しない:
    値の比較（`check`）の式の中の値、配列の要素を束縛して比べる条件（条件の `of` が、照合 `match` のノードでないもの）、条件のパスに `[*]` を書いて読む配列の中の項目、
    要素が、そのまま配列かマップである場所の型に書いた決まり（配列の配列 `nested[*][*]`・マップの中の配列 `named.*[*]`・配列の中のマップ `rows[*].*`・マップの中のマップ `named.*.*`。
    規則 `element-prefix` が、この形の場所から項目の ID を作らないので、その決まりの条件は読まない）、
    静的に決まらない、コピーして書く値（インデックスで指定した配列の要素からコピーする値＝`{$copy: 'comments[$row].date', $of: self}`、操作の対象（`$of: self`）でないものからコピーする値＝束縛した要素・親の文書（`$of: owner`）・文脈（`context`）、
    enum でない項目からコピーする値、式で決まる値）、マップの値の中の項目へ書く効果（`path: named.キー.kind`）の値（固定の値も、コピーして書く値も。書き込み先の項目を、パスから引けない）。
    この形で、外した値が書き込まれる設計は、生成では止まらず、実行時に、テーブルの CHECK 制約で失敗する。
  - 同じ文書のほかの enum の項目からコピーして書く値（`{$copy: 項目, $of: self}`）は、書き込まれうる値を静的に決めて検査する。
    状態の履歴の「前の状態」（`FLD-todo.history.item.from`）は、操作の遷移（`TRN-`）の元の状態の値が書き込まれる（「TODOに着手する」なら `OPEN` だけ）。
    残す値が、遷移の元になる状態（`OPEN`・`IN_PROGRESS`・`SUSPENDED`）を含んでいれば通る。含まない値があれば、操作・効果・書き込まれる値・オーバーライドの ID を示して止まる
    （例 `basic-operations: 操作 ACT-start-todo の効果 EFF-start-todo.02（書く項目 from）が、項目 FLD-todo.status の値をコピーして、項目 FLD-todo.history.item.from へ書きますが、書き込まれる値 OPEN を、オーバーライド BDEC-900（対象 FLD-todo.history.item.from の values）が、選択肢から外しています。…`）。
    遷移の無い操作と、状態でない項目からのコピーでは、コピー元の項目の（絞った後の）選択肢のすべてが、書き込まれうる値である。
    どちらの場合も、操作の前提の条件（`require`）が、コピー元の項目の値を限っていれば、どの条件にも合う値だけを比べる（前提に合わない値のときは、操作が断られて、書き込まれない）。
    読む前提は、受け手そのものを照合する前提（照合 `match` が、受け手のエンティティのノード 1 つで、`expect: exists`）の、受け手の束縛（`of`）への条件のうち、
    状態の条件（`state:`。業務モデルの展開が、状態の項目への `oneOf` にする）と、コピー元の項目を、決まった値と比べる `equals`・決まった値の一覧と比べる `oneOf` である
    （例 前提が `state: todo-ACTIVE` の操作が、状態をコピーして書くとき、書き込まれうる値は `OPEN`・`IN_PROGRESS`・`SUSPENDED`）。
    ほかの形の条件（`notEquals`・`not`・`or`、受け取る値 `$名前` と比べる条件、ほかの要素を照合する前提、`expect: absent` の前提）は読まない。その条件が実際には値を限っていても、絞らないので、広めに止まる。
    文面の最後は、何を根拠にしたかを示す（「書き込まれうるのは、遷移 TRN-… の元の状態の値です」「…コピー元の項目の選択肢のうち、前提 PRE-… の条件に合う値です」「…コピー元の項目の選択肢のすべてです」。
    遷移と前提の両方があれば「遷移 TRN-… の元の状態の値のうち、前提 PRE-… の条件に合う値です」）。
  - これらの検査は、`basic-rules`・`basic-queries`・`basic-operations` にあるので、その定義に依存しない部分生成（例 `generate <ws> basic-entities`）では実行されない。全体の生成では止まる。
- 属性の値の種類（例 `maxLength: [1]`・`maxLength: '50'`・`pattern: [a]`・`required: [true]`）は、規則ライブラリ `basic-attributes` の規則 `kind-violations` が、条件の `is` で検査する
  （例 `basic-entities: オーバーライド BDEC-900（対象 FLD-todo.title の maxLength）は受け付けません。maxLength は、数で書きます（引用符を付けた文字・配列・マップ・null は書けません）`）。
  値の種類が合わない属性では、その属性のほかの検査（業務モデルより緩い値・基底の種類・項目の定義として読めるか）を行わない（値を比べられないため。文面は 1 件になる）。
  数・真偽値で書く属性に書いた、種類の違う値 1 つ（`maxLength: abc`・`required: 'true'`）と、配列・マップ（`maxLength: [1]`・`required: [true]`）は、この検査より先に、入力バリデーションが、
  入力のスキーマの `set` の値の型で止める（例 `design/basic/inputs/decisions.yaml:[decisions, 4, set, maxLength]: 「最大の長さ」は数値である必要があります（配列が書かれています）`）。
  人が書く入力のスキーマは、個別のオーバーライドの `set` を、すべての種類のキーを並べた 1 つの object（`unknownFields: error`）で受け取り、種類ごとの絞り込みを、条件（`set-fits-<種類>`）で書く
  （本体のスキーマは、対象の接頭辞で `set` の形を切り替えられないので、「この種類では置き換えられないキーが、`set` に無いこと」を、種類ごとの条件にしている）。
  数・真偽値で書く属性（`minLength`・`maxLength`・`min`・`max`、`required`・`multiline`）は、`set` の項目の型で宣言している。数でない文字（`maxLength: abc`・`max: ''`）と、真偽値でない値（`required: abc`・`required: 'true'`・`multiline: 1`）は、
  入力バリデーション（ファイル全体の検証）が止める（例 `design/basic/inputs/decisions.yaml:[decisions, 4, set, maxLength]: 「最大の長さ」は数値である必要があります（現在値: abc）`。
  `./yde validate` でも、どの部分生成でも、同じ入力が止まる。ステップ 6-2 の後、いったん、対象の種類の定義が実行される部分生成だけで止まるようになっていたのを、戻した）。
  項目の型では止まらない値（配列・マップ・null・引用符を付けた数）は、これまで通り、変換定義の検査（規則 `kind-violations`）が止める。
  対象の種類ごとの属性の名前は、入力のスキーマの条件（`set-fits-<種類>`）と、受け付ける範囲の検査（`basic-input-gate`。属性 1 つを 1 行にして、どの属性かを示す）の両方が止める（エラーは 2 行になる）。
- 適用後の初期値の検査（`field-checks` の `defaults`。規則 `default-fit`）は、オーバーライドを合成した結果の値の制約を持つ項目の定義を組み立てて、初期値を本体の検査（`$fieldIssues`）に渡す
  （例 `basic-entities: オーバーライド BDEC-900（対象 FLD-extra.qty）を適用すると、初期値が、項目の値の制約に合わなくなります: 「初期値」は 6 以上で入力してください（現在値: 5）。初期値（default）か、値の制約のオーバーライドを直します`）。
  形（`pattern`）は、業務モデルの形とオーバーライドの形の 1 つずつで検査する。選択肢を絞った結果との照合は、選択肢の検査（上）が行う。

文字で書く場所に書いた、数・真偽値・配列・マップは、入力バリデーションが、入力の ID と場所を示して止める（入力のスキーマの条件 `text-…`。条件の `is`）。

| 入力 | 文字で書く場所 |
|---|---|
| 個別のオーバーライド（`BDEC-`。どの種類の対象も） | ID `id`・対象 `target`・理由 `reason` |
| 同: エンティティ・項目・区分・エンティティの操作（`ENT-`・`FLD-`・`CLS-`・`OPS-`） | `set` の名称・説明・区分の割当（受け付ける範囲の検査 `basic-input-gate`） |
| 同: 操作と操作の入力（`ACT-`・`PRM-`） | `set` の値の種類は、`basic-operations` の検査 |
| 同: 画面とその部品（`SCR-`・`FLT-`・`SEC-`・`BTN-`） | `set` の値（名称・説明・URL・リクエスト） |
| 同: メッセージ（`MSG-`） | `set.text` |
| 方式の指定（`SPC-`） | 対象 `target`・方式 `rule`・理由 `reason`・設定 `settings.key`・`settings.label` |
| 追加（`ADD-`） | 追加するもの `kind`・理由 `reason`・区分の `class.designId`・`class.name`・`class.label`・`class.description`・`class.seq` |

例:「design/basic/inputs/policies.yaml:[specifications, 0]: 方式の指定 SPC-optimistic-lock の設定 settings.key（追加する版の項目のキー）は、文字で書きます（数・真偽値・配列・マップは書けません）」。
エラーの場所は、書いたファイルと、その中の番号で出る（例 `design/basic/inputs/decisions.yaml:[decisions, 4]`。受け付ける範囲の検査の行は `input-gate.yaml:[decisions, 番号]` で、文面に、オーバーライドの ID・対象・属性が出る）。
版の項目のキーと名称（`settings.key`・`settings.label`）に書いた数と真偽値（`key: 1`）も止まる（変更前は、キーが `1` の項目ができていた）。
本体の構造の検証は、文字の項目に書いた配列・マップをエラーにしないので、スキーマの型ではなく、条件で検査している。
ID が読めない要素（`id` が文字でない・形が違う）は、1 件ずつ読む入力ビューの行にならないが、入力バリデーションが、ファイル全体を読んで検証するので、生成でも止まる
（例 `design/basic/inputs/decisions.yaml:[decisions, 4, id]: 「オーバーライドの ID」は形式（^BDEC-\S+$）に一致していません（現在値: COR-900）`）。
ファイル全体を読むビューの行は、先頭の `inputId` で決まるので、`inputId` が決まった値でないファイルは、入力バリデーションの検査（`$fail`）が止める。
検査は、行があるかではなく、そのファイルから読めたか（列 `record` の `inputId`）を見る（2 ファイルの `inputId` を入れ替えた入力も止まる）。

入力のフォルダ（`design/basic/inputs/`）にある、2 ファイル以外の YAML（古い場所の `entities/corrections.yaml`・名前を書き間違えた `decision.yaml`・分けた `decisions-2.yaml` など）は、どの定義も読まない。
受け皿のスキーマ `basic-unread-inputs`（`match: design/basic/inputs/**/*.yaml`。2 ファイルには、`basic-decisions`・`basic-policies` が先に一致する）に一致して、必ずエラーになる
（`./yde validate` が、ファイルの場所を示す。例 `design/basic/inputs/entities/corrections.yaml: このファイルは、基本設計の入力として読まれません。…`）。
生成は、入力バリデーションの検査が、そこに書かれた ID（`inputId` と、`decisions`・`corrections`・`additions`・`specifications` の要素の `id`）ごとに止める
（例 `basic-document-input-gate: 基本設計の入力のフォルダ（design/basic/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID COR-900）。…`。部分生成でも止まる）。
ID を 1 つも持たないファイル（例 `corrections: []` だけ）は、生成では止められない（検査が読むビューの行は、ID で決まる）。`./yde validate` は指摘する。

方式の指定には、次の制限がある。

- 区分に追加する版の項目は 1 つである。同じ区分を対象にした同時更新の版（`optimistic-lock`）の指定が 2 つ以上あると、設定のキー（`settings.key`）が違っても、入力バリデーションが、両方の指定の ID を示して止める
  （キーが同じなら同じ ID の項目が 2 つでき、キーが違っても、保存のたびに 1 ずつ増える版の項目が 2 つできるため）。
- 区分は、エンティティへの個別のオーバーライド（`ENT-` の `entityClass`）で割り当てる。区分の割当の方式（`entity-class`）は無い（ステップ 6-2 で無くした。書くと、対応していない方式として止まり、文面が、書き直す先を示す）。
  確定した区分は、レコードの `entityClass` に入り、根拠（`origins`）に、オーバーライド（`kind: correction`）が、書いた区分と一緒に残る。
  同じエンティティに、違う区分を割り当てるオーバーライドが 2 つあると、競合で止まる（オーバーライドの間に優先は無い）。同じ区分なら通り、根拠には両方が残る。
  割り当てた区分が、作った区分にあることを検査する（作っていない区分と、区分でない ID は、対象の無い変更として止まる）。
- 同時更新の版（`optimistic-lock`）は、確定した区分が、指定の対象の区分であるエンティティに、項目を追加する（子エンティティを除く）。
  確定した区分は、オーバーライドで割り当てた区分である（`basic-entities` の規則 `assigned-class`）。版の項目のキーの重なりの検査と、
  子エンティティに版を追加しなかった理由の根拠も、確定した区分で決める。
- 子エンティティの版は、親（集約のルート）が持つ。子エンティティの確定した区分が版（`optimistic-lock`）の対象で、親の確定した区分が、どの版の指定の対象でもない組み合わせは、
  `basic-entities` の検査（`revision-holders`）が止める（子の更新を守る版が、どこにも無くなるため）。親の区分を子と同じ区分にするか、親の区分にも `optimistic-lock` を指定する。
  親に区分が無いときも止める。親が版の対象で、子が版の対象でない組み合わせは、止めない（親の版が、子の更新も守る）。
  例:「方式の指定 SPC-optimistic-lock（対象 CLS-transaction・方式 optimistic-lock）: 子エンティティ ENT-todo-task（区分 CLS-transaction）の版は、集約のルート ENT-todo が持ちますが、
  ENT-todo の区分 CLS-master は版の対象ではありません。ENT-todo の区分を CLS-transaction にするか、CLS-master にも optimistic-lock を指定します」

受け付ける範囲は、スキーマ `basic-input-gate`（`.yde/schemas/design/basic/`）の `constraints` に書いている（対象の種類ごとの属性の名前）。範囲を変えるときは、適用する規則（`basic-values` の `value`・`complete`）と、レコードを作る定義の検査（`checks`）を一緒に直す。
`set` のキーと値の型（すべての種類のキーの一覧、種類ごとの条件 `set-fits-<種類>`、空の `set` を止める条件 `set-not-empty`）は、スキーマ `basic-design-contract` の「オーバーライド」に書いている。属性を増やすときは、`set` の項目と、その属性を書けない種類の条件の一覧を一緒に直す（`basic-input-gate` の条件も）。
対象の種類に合わない属性のうち、1 件のオーバーライドの中で決まるもの（操作 `ACT-` への入力の制約・部品への名称以外・識別する値・振る舞い）も、同じ場所の `constraints` に書いている（`values` の中身は、`basic-operations` の検査が検証する）。

## 区分を追加して指定する例

```yaml
# design/basic/inputs/policies.yaml
inputId: INPUT-basic-policies
additions:
  - id: ADD-001
    kind: class
    reason: 業務モデルから導けない区分を定義する
    class: {designId: CLS-master, name: master, label: マスタ}
```

```yaml
# design/basic/inputs/decisions.yaml
inputId: INPUT-basic-decisions
decisions:
  - {id: BDEC-001, target: ENT-category, set: {entityClass: CLS-master}, reason: 参照されるデータとして分類する}
```

同じ一覧に、種類の違う対象へのオーバーライドを並べて書く。

```yaml
decisions:
  - {id: BDEC-001, target: ENT-category, set: {entityClass: CLS-master}, reason: 参照されるデータとして分類する}
  - {id: BDEC-101, target: FLD-todo.title, set: {maxLength: 60}, reason: 件名を短くする}
  - {id: BDEC-102, target: PRM-register-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}
  - {id: BDEC-103, target: PRM-edit-todo.title, set: {maxLength: 60}, reason: 項目に合わせる}
  - {id: BDEC-104, target: SCR-todo-dashboard, set: {label: TODO の一覧}, reason: 画面の名称}
  - {id: BDEC-105, target: MSG-complete-todo.no-open-task, set: {text: 未完了の作業があります。}, reason: 文面の見直し}
```

追加した区分の表示名も `target: CLS-master` のオーバーライドで変更できる。
オーバーライド対象の消失は、前回の確定文書に同じ ID が残っていても指摘する。

## 確定値の形とレビュー

論理型への参照を保持し、各項目にも適用する基底・制約・初期値を保存する。
配列は `item`、マップは `value`、object は `fields`、選択肢の子は `cases` に保持する。
利用箇所の子は `FLD-todo.comments.item.body` のように入れ物を含む ID を持つ。再帰する型は `type` の参照で閉じる。
参照条件は `reference` の対象種別・関係名・探索範囲・ID 条件の層・対象エンティティの配列に保持する。
`attributeStates` は `present`・`unconstrained`・`not-applicable` を使い、値へ表示用の文字を混ぜない。
`origins` に、原文の各宣言とオーバーライド・追加・指定を残す。
操作と C/U の原本は `operations[].writes` 一つであり、別の `crud` 表を保存しない。
配列の項目への書込は、子要素（配列要素）への作用も同じ書込に保存する。`element` は C（追加する）・U（変える）・D（削除する）の並びで、`elementItems` は書く子の項目の ID である。
追加する（`insert`）は C と書いた子の項目、丸ごと入れ替える（`set`）と削除する（`delete`）は C・U・D と子要素のすべての項目になる。作るときに値を入れる並びは C、空で作る並びには付けない。
子のエンティティの中への作用（型の操作）は、親のエンティティの操作にも、その配列の項目への U の書込として現れる（`element: [U]` と、変えた子の項目）。
ビューは選択・並び・集計・表示を担当し、オーバーライドや型継承を計算し直さない。

確認は作業用コピーで生成し、次を比較する。

1. エンティティ定義書（文書ビュー `entity-definition-sheet`）で TODO を開き、タイトルの最大文字数 100、日付形式、`tasks` の初期値 `[]` を確認する。
2. エンティティ定義一覧（ダッシュボード `basic-review-entity-list`）の横断の項目一覧で、同じ値を確認する。保存された `entities/<エンティティ>.yaml` とも一致する。
3. TODO のタイトルだけを 60 にオーバーライドして再生成する（`design/basic/inputs/decisions.yaml` に `target: FLD-todo.title`・`set: {maxLength: 60}`。タイトルへ書く操作の入力 `PRM-register-todo.title`・`PRM-edit-todo.title` も、同じ値に狭める）。タイトルは 60、カテゴリ名は 100 のまま、DDL もそれぞれの長さになる。
4. 概要の区分、操作一覧と CRUD、コメントの子項目の制約と導出元を確認する。
5. 対象のないオーバーライド、未対応の方式、型（`TYP-`）へのオーバーライドを入れると、原因を示したエラーで生成が止まり、前回の生成物を変えないことを確認する。

CLI は `generate <コピー> --apply`、`view <コピー> entity-definition-sheet ENT-todo`（エンティティ定義書。文書ビューを ID で開く）、`report <コピー> ddl` を使う。
`TodosEntityFoundationTest`・`TodosFieldCorrectionsTest`・`TodosSysdevTest` は保存値とビュー・DDL、オーバーライドの適用と受け付けない入力、側面の間の説明の食い違い、根拠（明記と継承）、再生成、検証、H2 への適用を確認する。

## 次に接続する追加と方式

区分以外の追加と方式も、準備 → 展開 → 確定の順を守る。
規則は YAML で追加・変更の候補と成立条件を出し、処理順を `dependsOn` で指定する。
個別オーバーライドは規則の既定値の競合を解決できるが、成立条件を免除しない。
同じ値の候補は全根拠を保持し、同じ ID やキーの新規追加は重複として指摘する。
既存項目の兼用は使用項目を明示し、指定がなければ専用項目を追加する。
楽観ロックなら版の項目・操作との関係・照合と更新の成立条件を一緒に扱う。
一般的な合成規則（候補の競合・個別指定・重複・対象消失）は、本体のテスト（`TermCompositionTest`・`TransformCompositionTest`）で検証済みだが、実サンプルの方式の展開は未接続である。
