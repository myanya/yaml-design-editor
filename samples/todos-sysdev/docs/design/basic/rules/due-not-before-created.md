<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 期限は作成日以降であること

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-due-not-before-created`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-due-not-before-created | 期限は作成日以降であること | TODO | 単一エンティティ | エラー | 各 TODO | 期限 ≠ 空 | 期限 ≥ 作成日 | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-edit-todo | TODOを編集する | TODO | 現在値を表示し、変更した項目だけを更新します。状態と完了日は変えません（着手・完了・再開・中止の操作で変えます）。空文字への変更と消去は別で、消去は「値を消す」で指定します。 |
| ACT-register-todo | TODOを登録する | TODO | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-edit-todo.check.due-not-before-created | TODOを編集する | 入力値が原因の制約違反 | 期限, 作成日 | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| ERR-register-todo.check.due-not-before-created | TODOを登録する | 入力値が原因の制約違反 | 期限 | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
