<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 完了以外のTODOには完了日を残さないこと

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-unfinished-has-no-completed-on`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-unfinished-has-no-completed-on | 完了以外のTODOには完了日を残さないこと | TODO | 単一エンティティ | エラー | 各 TODO | ステータス ≠ 完了 | 完了日 = 空 | 完了していない TODO「{id}」に完了日が残っています |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-cancel-todo | TODOを中止する | TODO | 未着手・対応中・中断の作業を中止し、理由を結果欄と状態の履歴に残します。 |
| ACT-resume-todo | TODOを再開する | TODO | 中断した作業を対応中に戻します。 |
| ACT-start-todo | TODOに着手する | TODO | 未着手の作業を対応中にします。追加の入力はありません。 |
| ACT-suspend-todo | TODOを中断する | TODO | 対応中の作業を一時止めます。理由と再開予定日を状態の履歴に残します。完了や中止と違い、再開できます。 |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-cancel-todo.check.unfinished-has-no-completed-on | TODOを中止する | 制約違反 |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-resume-todo.check.unfinished-has-no-completed-on | TODOを再開する | 制約違反 |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-start-todo.check.unfinished-has-no-completed-on | TODOに着手する | 制約違反 |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-suspend-todo.check.unfinished-has-no-completed-on | TODOを中断する | 制約違反 |  | 完了していない TODO「{id}」に完了日が残っています |
