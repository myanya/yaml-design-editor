# 設計書の確定と全体レビュー

> 2026-11-29 に、設計書はすべて ID 付きレコードになり、ドキュメント形式の設計書は無くなった（[ファイル体系の全体](file-system-plan.md)「ステップ 4 で決まったこと・変えたこと」）。
> この文書が説明する仕組み（導出 → 文書へのオーバーライド・指定・追加 → 確定、`system-final` の検査、設計書別のダッシュボード）は、対象の種類が 0 件で、何も適用しない。
> 個別のオーバーライドは `design/basic/inputs/decisions.yaml`・`design/detail/inputs/decisions.yaml` に書く。以下は、仕組みを作った時点の記録として残している。

現在の記載内容を基に、エンティティ・テーブル以外の設計書を、導出・オーバーライドと指定・追加から確定する経路へ移した。
設計書ごとの承認を待つ進め方から、全体をそろえて整合性をレビューする進め方に変更した。内容のレビュー完了はオーナーが判断する。
方針は [ADR-0039](../../../docs/decisions/0039-finalized-design-items.md)、エンティティの対応範囲は [生成処理](entity-generation-contract.md) に従う。

## 保存するもの

| 分類 | 場所 | 扱い |
|---|---|---|
| 導出 | 各段階の `derived/documents/` | 業務モデルと上流の確定値から生成。中の識別子を確定項目の ID として登録しない |
| オーバーライド・指定 | 各段階の `inputs/documents/corrections.yaml` | 人が書く。個別オーバーライドと方式の既定値を区別する |
| 追加 | 各段階の `inputs/documents/additions.yaml` | 人が書く。文書、または既存文書のコレクションへ項目を追加する |
| 確定 | 各段階の `final/` | `designId` は `DOC-種類.導出元`、従来の `id` は導出元を示す |
| 根拠 | 確定文書の `origins` | 導出の規則、候補と採用結果、オーバーライド・指定・追加の理由 |
| 全体の検証結果 | `design/detail/composed/review.yaml` | 今回確定した文書と入力の一覧。オーナーの承認を意味しない |

各段階は `design/basic/` と `design/detail/`。基本設計の種類を詳細設計の入力へ書くなど、段階を間違えたオーバーライド・指定・追加は保存前に拒否する
（2026-11-28 に画面遷移を ID 付きレコードにして、基本設計にはドキュメント形式の設計書が無くなった。文書へのオーバーライド・追加の入力は `design/detail/inputs/documents/` だけ）。
エンティティと型のオーバーライド・追加は `design/basic/inputs/entities/` に置く。
物理設計の型対応表・索引の台帳・オーバーライドは `design/detail/inputs/tables/` に置き、オーバーライド後の結果を `design/detail/final/tables.yaml` に保存する。
テーブルのビューと DDL はその保存値を読む。型対応と台帳の候補を、確定項目と同じ ID の出現として二重登録しない。

## 対象と受け渡し

現行サンプルでは次の 15 種類が対象となる（アクション定義書は 2026-11-26 に、画面定義書の 3 種と状態チェックは 2026-11-27 に ID 付きレコードにして、この仕組みの対象から外した。状態の型への個別のオーバーライドは `design/detail/inputs/decisions.yaml` に書く。操作と画面への個別のオーバーライドは `design/basic/inputs/operations/corrections.yaml`・`design/basic/inputs/screens/corrections.yaml` に、項目の ID を対象にして書く）。種類数は一覧・詳細・操作の画面や Controller を分けて数える。

| 設計書 | 種類（kind） | 主な接続 |
|---|---|---|
| エラー定義書 | `errors` | エラー種別、入力エラー、既存のデータ制約の扱い |
| メッセージ定義書 | `messages` | 確定した画面入力から入力メッセージを生成。本文を処理と画面へ渡す |
| テーブルアクセス設計書 | `table-access` | 確定したテーブル・列名と設計 ID を使い、メソッドの確定名を利用側へ渡す |
| 処理設計書 | `processes` | Mapper の確定名を使い、Service の確定名を Controller とエラー設計へ渡す |
| セッション情報設計 | `session-design` | 役割とキーを分け、オーバーライド後のキーを Controller へ渡す |
| 画面のクラスの対応表 | `screen-styles` | 規則から生成する対応表にもオーバーライド・指定・追加を適用する |
| 画面設計書 | `screen-designs-operations`（一覧画面と詳細画面は 2026-11-28 に ID 付きレコードにして、この仕組みから外した） | 論理画面の確定値、入力制約と確定した読み出し先を使う |
| エラー設計書 | `error-handling` | メッセージ・処理・セッションを入力に例外と応答を保存 |
| 画面遷移設計 | `dashboard-flows`・`screen-flows` | 確定した URL・Mapper・Service・セッションキーを使う |
| ドメインと関連 | `domains`・`domain-relations` | オーバーライドした業務情報を使い、関連の名前は確定したドメイン定義を読む |

生成順は `dependsOn` で宣言し、今回の依存出力を読む。前回の出力やファイル名の順番から値を補わない。
画面の入力は、操作の入力（`PRM-`）が持つ。参照解決済みの画面（`basic-screens-resolved`）の入力から、Form とメッセージを作る（2026-11-27 に、画面を ID 付きレコードにして、画面の入力を先に確定する段をなくした）。
これにより、画面の最大文字数をオーバーライドしても入力メッセージだけが古いままになる循環を避ける。

## オーバーライド・指定・追加の例

生成物を直接編集しない。対象の `designId` は「全設計書の一覧」で確認する。

```yaml
# design/detail/inputs/documents/corrections.yaml
inputId: INPUT-detail-document-corrections
corrections:
  - id: SCOR-session-token
    kind: session-design
    target: DOC-session-design.session-design
    select: {collection: attributes, key: role, equals: token}
    set: {key: confirmationToken}
    reason: セッション属性の名前を統一する
specifications: []
```

ID 付きレコードにした種類（状態の型・テーブルアクセス・処理フロー・エラーハンドリング）は、文書へのオーバーライドではなく、レコードの ID を対象にしたオーバーライド（個別のオーバーライド）で書く。

```yaml
# design/detail/inputs/decisions.yaml
inputId: INPUT-detail-decisions
decisions:
  - id: DDEC-001
    target: MTH-todo.completeTodo
    set: {name: saveCompletion}
    reason: 保存のメソッド名を統一する
```

`select` は先頭のコレクションからキーの値で一つを選び、順番が変わっても同じ項目をオーバーライドする。
選択先が無い・複数ある場合は止める。文書の属性は `set`、子の属性は `changes: [{path: [service, method], value: finish}]` で指定する。
数で配列の位置を指定する場合は、導出内容が変わったときに対象を再確認する。

```yaml
# design/detail/inputs/documents/additions.yaml
inputId: INPUT-detail-document-additions
additions:
  - id: SADD-review-preference
    kind: session-design
    target: DOC-session-design.session-design
    collection: attributes
    items:
      - {key: reviewPreference, role: reviewPreference, contents: 表示設定, purpose: タブをまたいで共有する設定}
    reason: 表示方式による追加
```

コレクションの項目は `key`・`id`・`name`・`class`・`action`・`constant`・`method`・`kind` のうち先に得られる値を識別子にする。
同じ値の新規追加も重複として止める。追加してから個別オーバーライドを適用するので、既存項目のオーバーライドと別項目の追加を同時に書ける。
各設計書の先頭のコレクションを合成でき、未知の追加先は保存しない。ただし、後続への接続がない構造の変更は下記の整合性検査で止める。ネストへの追加は既存属性のオーバーライドとして書く。
文書の追加は `document` に内容を書く。導出元の参照、形式、保存先の一意性も満たす必要がある。

方式の既定値は `specifications` に `{id, kind, target, rule: defaults, settings, reason}` を書く。
異なる既定値は競合し、個別オーバーライドが採用値を決めた場合だけ解決する。不採用の候補と理由も残る。
`false`・`0`・空文字・空配列は値として保持し、未指定と区別する。

## 検査と試し方

`basic-document-input-gate`・`detail-document-input-gate` が各段階の入力文書を、各合成が対象消失・重複・競合を検査する。
`system-final` は今回の文書を集め、型・参照・識別子・未処理の入力を `$validate` でチェックする。
操作の効果・状態・前提などを、操作への個別のオーバーライドで変えることも止める（入力の形 `basic-operation-corrections` が止める）。基本設計の C/U や状態チェックと共通の原本なので、業務モデルで変更して導出し直す。
Form のクラス名が画面設計書と Controller で異なる場合も止める。片方だけをオーバーライドして確定することはできない。
現在は状態チェックの構造、一覧画面の絞り込み・ボタン・セクションの構成、Controller 名、Form のクラス名の変更を後続へ接続していないため、これらを導出値と異なる形にオーバーライド・追加しても確定しない。名称・URL・入力制約・物理名・Mapper と Service の呼出名など、上表の受け渡しとは区別する。
失敗すれば生成計画全体を書き込まず、前回の確定文書と手書き入力を保つ。
業務の要素と設計書の対応は、スコープを持つワークスペースの対応検査でチェックする。

1. `samples/todos-sysdev` を開き、ダッシュボードの切替欄から「処理設計書」「テーブルアクセス設計書」などを選ぶ。各種類に専用のダッシュボードがある。
2. 「対象の設計書」で文書を選び、「概要と根拠」「設計内容」を確認する。候補と「この設計書の一覧」には同じ種類だけが出る。対象を空にすると、その種類の全件を比較できる。一覧の行から詳細も開ける。
3. 「設計書の全体レビュー」で全設計書と、操作・エンティティの対応を見る。
4. 操作の設計書で `complete-todo` を開き、基本設計の入力・効果と処理の呼出先を比較する。関連設計書への移動も確認する。
5. 操作の画面の設計書で入力・確認・Form を比較し、メッセージ定義書の同じ欄を照合する。
6. テーブル設計書と Mapper で物理名を、処理と Controller で呼出名を比較する。
7. `origins` で導出元、採用した値、入力の理由を確認する。

オーバーライドの試験は作業用コピーで `generate <コピー> --apply` と `report <コピー> ddl` を実行する。
CLI の個別選択は `view <コピー> system-review --param document=DOC-screen-designs-operations.complete-todo`、文書ビューは
`view <コピー> action-design design/basic/final/operations/complete-todo.yaml` を使う。単独グリッドの `--param` では絞られない。
設計書別のダッシュボードは `design-review-<kind>`（ドキュメント形式で残っている種類だけ）。ID 付きレコードにした種類は、レコードを読むビューで確認する（処理設計書は `view <コピー> process-definition`・`process-definition-steps`）。

`TodosSystemDocumentsTest` は物理名 → Mapper → Service → Controller、画面入力 → Form・メッセージ、
セッション、追加とオーバーライド、競合と対象消失、未対応入力、段階を間違えた入力の拒否、再生成を確認する。
設計用のコピーには `.yde/` の定義と `design/` だけを含め、`app/` と表示状態を含めないことも確認する。
個別ビューと横断ビューの内容の一致、対応表に設計の型を混ぜないこと、複数のダッシュボードの到達範囲も確認する。
`TodosSysdevTest` と `TodosEntityFoundationTest` は従来の生成、ビュー、DDL と H2 への適用を維持する。

## 今回広げない範囲

条件付き必須・項目間の規則・CRUD の R/D の新しい扱いは追加していない。既存の Java・SQL・対象外の判断と理由を保つ。
`any` で保持する式やコンポーネントは各生成規則の対応範囲に従う。任意のオーバーライドを Java や HTML として実行できると検証したものではない。
「手で書く」などの既存の未対応表現、楽観ロック、ログイン、将来扱いの CSRF、H2 以外の実 DB、Spring Boot のアプリ生成は別の作業である。
次は設計書全体の内容をレビューし、コード生成に必要な不足や不整合を具体的な項目として整理する。
配置の整理と独立したアプリの生成は [作業計画](application-generation-plan.md) に従う。
