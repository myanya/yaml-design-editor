<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: 期限超過

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.overdue`

## 概要

| ID | 名称 | 画面 | 読み出しの形 | 対象 | 条件 | 絞り込み | 並び順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.overdue | 期限超過 | TODOダッシュボード | 行の一覧 | 各 TODO | ステータス ∈ { 未着手, 対応中 } ∧ 期限 ≠ 空 ∧ 期限 < 今日 | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 期限 の昇順 |

## 列

| ID | 見出し | 項目 | 値 |
|---|---|---|---|
| COL-todo-dashboard.overdue.01 | タイトル | タイトル | タイトル |
| COL-todo-dashboard.overdue.02 | ステータス | ステータス | ステータス |
| COL-todo-dashboard.overdue.03 | 期限 | 期限 | 期限 |
| COL-todo-dashboard.overdue.04 | 完了日 | 完了日 | 完了日 |
