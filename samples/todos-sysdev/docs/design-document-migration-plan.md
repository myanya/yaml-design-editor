# 設計書の確定と全体レビュー

> **この文書は役目を終えた（2026-11-29）。** ここで計画した仕組み（ドキュメント形式の設計書を、導出 → 文書へのオーバーライド・指定・追加 → 確定の順に作り、`system-final` が確定前に検査する）は、
> 設計書をすべて ID 付きレコードにしたので無くなった。入力ファイル・スキーマ・ビュー・中間ファイル・名前のマッピングテーブルは、ステップ 4（4-1〜4-4）で削除した。
> 現状は次の文書にある。以下は、何が何に置き換わったかの記録だけを残す。
>
> - いまの設計書の一覧・人が書く入力・試し方: [README](../README.md)
> - 置き換えの経緯と、削除したもの: [ファイル体系の全体](file-system-plan.md)「ステップ 4 で決まったこと・変えたこと」
> - 移行の進み具合: [移行計画](system-model-plan.md)・[移行の進み具合](design-progress.html)
> - 作業で守ること: [AGENTS.md](../AGENTS.md)

方針は [ADR-0039](../../../docs/decisions/0039-finalized-design-items.md) と [ADR-0042](../../../docs/decisions/0042-system-models-and-views.md)、エンティティの対応範囲は [生成処理](entity-generation-contract.md) に従う。

## 無くなった仕組みと、いまの仕組み

| 無くなった仕組み | いまの仕組み |
|---|---|
| ドキュメント形式の設計書（`final/` の `designId: DOC-種類.導出元` を持つ文書）と、導出の記録（`derived/documents/`） | ID 付きレコード。変換定義 1 本が、上流のレコードから直接作る（導出と確定に分けない）。定義書・設計書はビュー |
| 文書へのオーバーライド・指定（`inputs/documents/corrections.yaml`。ID は `SCOR-`・`SSPC-`） | レコードへの個別のオーバーライド。基本設計は `design/basic/inputs/decisions.yaml`（`BDEC-`）、詳細設計は `design/detail/inputs/decisions.yaml`（`DDEC-`）に、対象のレコードの ID と `set` を書く。操作と画面へのオーバーライドも、同じ `design/basic/inputs/decisions.yaml` に書く（ステップ 6-2 で、`operations/corrections.yaml`・`screens/corrections.yaml` をまとめた） |
| 文書への追加（`inputs/documents/additions.yaml`。ID は `SADD-`） | 追加する種類ごとの入力。CSS クラスの追加は `design/detail/inputs/policies.yaml` のセクション `additions`（`DCSS-`。ステップ 6-6 で、`appearance/classes.yaml` から移した） |
| 方式の既定値（`specifications`） | 方式の指定。詳細設計は全体の方針指定（`design/detail/inputs/policies.yaml` の `specifications`。`DSPC-`。いまは論理削除。ステップ 6-6 で、`specifications.yaml` から移した）、基本設計は全体の方針指定（`design/basic/inputs/policies.yaml` の `specifications`。`SPC-`。ステップ 6-2 で、`entities/corrections.yaml` から移した） |
| 入力ファイルの形のスキーマ（`system-inputs`・`detail-document-corrections`・`detail-document-additions`） | `basic-decisions`・`basic-policies`・`detail-decisions`・`detail-policies` の、入力のファイルごとのスキーマ |
| 文書の確定前検査（`system-final` が、今回の文書を集めて型・参照・識別子・未処理の入力を検査する。結果は `finalization-gate.yaml`） | 入力ファイルは `basic-document-input-gate`・`detail-document-input-gate` が検証する。存在しない対象と、変更できない属性は、各変換定義のオーバーライドの適用（`$compose`）が止める。`system-final` は、テーブルのレコードのスキーマと ID 参照の検証だけを行う（テーブルへのオーバーライドの `set` が `any` で、型の誤りを入力のスキーマで止められないため） |
| 中間ファイル（参照解決済みの操作 `operations-resolved.yaml`・参照解決済みの画面 `screens-resolved.yaml`） | 参照元の変換定義が、基本設計のレコードを直接読み、ID の参照先を定義の中のルールで解決する |
| 名前のマッピングテーブル（`system-screen-bindings`・`system-access-bindings`・`system-process-bindings`・`system-session-bindings`） | レコードを ID で参照する。名前は、参照元の入力アダプタが ID から取得する |
| 設計書別のダッシュボード（`design-review-<kind>`）と、文書を選ぶビュー（`system-document-*`・`system-design-document`・`system-related-documents`） | レコードを読むビュー（`process-definition`・`page-definition`・`handler-definition` など）。全体レビュー（`system-review`）は、操作とエンティティの対応表だけを出す |
| 全体の検証結果（`design/detail/composed/review.yaml`）の、確定した文書と入力の一覧 | 同じファイルに、`system-final` が検証したファイルの一覧（`validated`）だけを持つ。オーナーの承認を意味しない |

オーバーライドの書き方の例（詳細設計のレコード）:

```yaml
# design/detail/inputs/decisions.yaml
inputId: INPUT-detail-decisions
decisions:
  - id: DDEC-001
    target: MTH-todo.completeTodo
    set: {name: saveCompletion}
    reason: 保存のメソッド名を統一する
```

生成物を直接編集しない。対象のレコードの ID と、置き換えられる値は、各入力ファイルの先頭のコメントにある。

## 検査と試し方

- 入力ファイルの形（スキーマに無いキー・型の誤り）は、`basic-document-input-gate`・`detail-document-input-gate` が検証する。
- 存在しない対象・対象に合わないキー・識別する値の変更は、その種類の変換定義が止める。
- 操作の効果・状態・前提は、操作への個別のオーバーライドでは変えられない（入力のスキーマ `basic-design-contract` の「オーバーライド」の条件 `correction-keeps-behavior` が止める）。業務モデルを直して作り直す。
- 失敗すれば生成計画の全体を書き込まず、前回の生成物と人が書いた入力を保つ。
- 業務の要素と設計のレコードの対応は、スコープを持つワークスペースの対応の検査（`.yde/schemas/design/common/coverage.yaml`）でチェックする。

オーバーライドは、作業用コピーで `generate <コピー> --apply` と `report <コピー> ddl` を実行して試す。
レコードを読むビューは `view <コピー> process-definition` のように、文書ビューは `view <コピー> action-design design/basic/final/operations/complete-todo.yaml` のように使う。

`TodosSystemDocumentsTest` は、レコードへのオーバーライドが下流（物理名 → Mapper → Service → Controller、画面の入力 → Form・メッセージ、セッション）へ反映されること、
存在しない対象・スキーマに無いキー・対象に合わないキーで書き込まないこと、ドキュメント形式の設計書と文書への入力が残っていないことを確認する。
設計用のコピーには `.yde/` の定義と `design/` だけを含め、`app/` と表示状態を含めないことも確認する。
`TodosSysdevTest` と `TodosEntityFoundationTest` は、生成物が最新であること・ビュー・DDL と H2 への適用を確認する。

## 対応していない範囲

条件付き必須・項目間の規則・CRUD の R/D の新しい扱いは追加していない。
`any` で保持する式やコンポーネントは、各変換定義の対応範囲に従う。任意のオーバーライドを Java や HTML として実行できると検証したものではない。
ログイン、CSRF、H2 以外の DB は別の作業である。
配置の整理と独立したアプリの生成は [作業計画](application-generation-plan.md) に従う。
