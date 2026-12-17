<!-- 生成物（レポート basic-query-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義書: タグ別の状況

[【基本設計】検索条件定義一覧](../queries.md) ／ 設計項目ID `QRY-todo-dashboard.tags`

## 概要

| ID | 名称 | 画面 | 検索種別 | 検索対象 | 固定条件 | 入力条件 | ソート順 |
|---|---|---|---|---|---|---|---|
| QRY-todo-dashboard.tags | タグ別の状況 | TODOダッシュボード | クロス集計 | 各 タグ |  |  | 格納順（tag-list） |

## クロス集計

| ID | 縦軸 | 横軸 | 集計値 | 未分類行 |
|---|---|---|---|---|
| QRY-todo-dashboard.tags | 各 タグ | ステータス ∈ { 未着手, 対応中, 中断, 完了, 中止 } | \|{ t ∈ TODO \| 縦軸 ∈ t.タグ ∧ t.ステータス = 横軸 }\| | 表示しない |
