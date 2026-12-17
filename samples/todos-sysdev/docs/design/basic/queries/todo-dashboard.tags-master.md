<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: タグ一覧

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.tags-master`

## 概要

| ID | 名称 | 画面 | 検索種別 | 検索対象 | 固定条件 | 入力条件 | ソート順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.tags-master | タグ一覧 | TODOダッシュボード | 一覧検索 | 各 タグ |  |  | 格納順（tag-list） |

## 表示項目

| ID | 列見出し | 参照項目 | 表示値 |
|---|---|---|---|
| COL-todo-dashboard.tags-master.01 | タグ名 | タグ名 | タグ名 |
| COL-todo-dashboard.tags-master.02 | TODOの数 |  | \|{ x ∈ TODO \| 自レコード ∈ x.タグ }\| |
