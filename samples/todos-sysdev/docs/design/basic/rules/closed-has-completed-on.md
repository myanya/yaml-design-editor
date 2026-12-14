<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 完了した TODO には完了日があること

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-closed-has-completed-on`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-closed-has-completed-on | 完了した TODO には完了日があること | TODO | 単一エンティティ | エラー | 各 TODO | ステータス = 完了 | 完了日 ≠ 空 | 完了した TODO「{id}」に完了日がありません |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-complete-todo | TODOを完了する | TODO | 対応中の作業を完了にし、完了日と成果を記録します。済んでいない作業項目があるうちは完了できません。完了したTODOは戻せません（追加の作業は、元のTODOを選んで新しく登録します）。 |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-complete-todo.check.closed-has-completed-on | TODOを完了する | 入力値が原因の制約違反 | 完了日 | 完了した TODO「{id}」に完了日がありません |
