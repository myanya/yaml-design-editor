<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 「元のTODO」をたどって、元の要素に戻らないこと（循環しない）

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-follow-up-of.acyclic`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-follow-up-of.acyclic | 「元のTODO」をたどって、元の要素に戻らないこと（循環しない） | TODO | 関連 | エラー | 各 TODO |  | 自分 ∉ 元のTODO⁺ |  |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-register-todo | TODOを登録する | TODO | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-register-todo.check.follow-up-of.acyclic | TODOを登録する | 入力値が原因の制約違反 | 元のTODO | 「元のTODO」をたどると、自分（{id}）に戻ります（循環はできません） |
