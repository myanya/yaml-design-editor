<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 再開予定日は中断した日以降であること

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-resume-not-before-suspend`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-resume-not-before-suspend | 再開予定日は中断した日以降であること | TODO | 単一エンティティ | エラー | 各 状態の記録 | 再開予定日 ≠ 空 | 再開予定日 ≥ 日付 | 再開予定日（{left}）は、中断した日（{right}）より前にできません |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-suspend-todo | TODOを中断する | TODO | 対応中の作業を一時止めます。理由と再開予定日を状態の履歴に残します。完了や中止と違い、再開できます。 |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-suspend-todo.check.resume-not-before-suspend | TODOを中断する | 入力値が原因の制約違反 | 再開予定日, 中断日 | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
