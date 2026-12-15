<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: すべてのTODO

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.all`

## 概要

| ID | 名称 | 画面 | 読み出しの形 | 対象 | 条件 | 絞り込み | 並び順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.all | すべてのTODO | TODOダッシュボード | 行の一覧 | 各 TODO |  | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 文書に書いた順（todos/todo-list.yaml） |

## 列

| ID | 見出し | 項目 | 値 |
|---|---|---|---|
| COL-todo-dashboard.all.01 | カテゴリ | カテゴリ | カテゴリ.カテゴリ名 |
| COL-todo-dashboard.all.02 | ステータス | ステータス | ステータス |
| COL-todo-dashboard.all.03 | 作業 |  | {done}/{all}（done = \|{ s ∈ 作業項目 \| s.済 = true }\|, all = \|作業項目\|。「0/0」は空欄） |
| COL-todo-dashboard.all.04 | タグ | タグ | { x.タグ名 \| x ∈ タグ } |
| COL-todo-dashboard.all.05 | 期限 | 期限 | 期限 |
| COL-todo-dashboard.all.06 | 概要 | 概要 | 概要 |
| COL-todo-dashboard.all.07 | 作成日 | 作成日 | 作成日 |
| COL-todo-dashboard.all.08 | 更新日 | 更新日 | 更新日 |
