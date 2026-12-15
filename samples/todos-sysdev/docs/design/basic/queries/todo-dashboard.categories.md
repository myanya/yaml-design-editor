<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: カテゴリ別の状況

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.categories`

## 概要

| ID | 名称 | 画面 | 読み出しの形 | 対象 | 条件 | 絞り込み | 並び順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.categories | カテゴリ別の状況 | TODOダッシュボード | 集計 | 各 カテゴリ |  |  | 文書に書いた順（category-list） |

## 集計

| ID | 行 | 列の軸 | セルの値 | 未分類の行 |
|---|---|---|---|---|
| QRY-todo-dashboard.categories | 各 カテゴリ | ステータス ∈ { 未着手, 対応中, 中断, 完了, 中止 } | \|{ t ∈ TODO \| t.カテゴリ = 行 ∧ t.ステータス = 列 }\| | 出さない |
