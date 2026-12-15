<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: タグ一覧

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.tags-master`

## 概要

| ID | 名称 | 画面 | 読み出しの形 | 対象 | 条件 | 絞り込み | 並び順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.tags-master | タグ一覧 | TODOダッシュボード | 行の一覧 | 各 タグ |  |  | 文書に書いた順（tag-list） |

## 列

| ID | 見出し | 項目 | 値 |
|---|---|---|---|
| COL-todo-dashboard.tags-master.01 | タグ名 | タグ名 | タグ名 |
| COL-todo-dashboard.tags-master.02 | TODOの数 |  | \|{ x ∈ TODO \| 行 ∈ x.タグ }\| |
