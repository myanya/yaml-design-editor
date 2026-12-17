<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: すべてのTODO

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.all`

## 概要

| ID | 名称 | 画面 | 検索種別 | 検索対象 | 固定条件 | 入力条件 | ソート順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.all | すべてのTODO | TODOダッシュボード | 一覧検索 | 各 TODO |  | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 格納順（todos/todo-list.yaml） |

## 表示項目

| ID | 列見出し | 参照項目 | 表示値 |
|---|---|---|---|
| COL-todo-dashboard.all.01 | カテゴリ | カテゴリ | カテゴリ.カテゴリ名 |
| COL-todo-dashboard.all.02 | ステータス | ステータス | ステータス |
| COL-todo-dashboard.all.03 | 作業 |  | {done}/{all}（done = \|{ s ∈ 作業項目 \| s.済 = true }\|, all = \|作業項目\|。「0/0」は空欄） |
| COL-todo-dashboard.all.04 | タグ | タグ | { x.タグ名 \| x ∈ タグ } |
| COL-todo-dashboard.all.05 | 期限 | 期限 | 期限 |
| COL-todo-dashboard.all.06 | 概要 | 概要 | 概要 |
| COL-todo-dashboard.all.07 | 作成日 | 作成日 | 作成日 |
| COL-todo-dashboard.all.08 | 更新日 | 更新日 | 更新日 |
