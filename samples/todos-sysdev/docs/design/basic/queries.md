<!-- 生成物（レポート basic-query-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義一覧

検索対象・固定条件・入力条件・ソート順は、「検索対象のうち、固定条件と入力条件を満たすレコードを、ソート順で取得する」と読みます（条件が空欄なら、検索対象のすべてのレコード）。項目と選択肢の値は名称で書きます。入力条件の「:名前」は画面の検索項目の入力値で、未入力なら、その条件は適用しません。

## 検索条件一覧

| ID | 名称 | 画面 | 検索種別 | 検索対象 | 固定条件 | 入力条件 | ソート順 |
|---|---|---|---|---|---|---|---|
| [QRY-todo-dashboard.overdue](queries/todo-dashboard.overdue.md) | 期限超過 | TODOダッシュボード | 一覧検索 | 各 TODO | ステータス ∈ { 未着手, 対応中 } ∧ 期限 ≠ 空 ∧ 期限 < システム日付 | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 期限 昇順 |
| [QRY-todo-dashboard.all](queries/todo-dashboard.all.md) | すべてのTODO | TODOダッシュボード | 一覧検索 | 各 TODO |  | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 格納順（todos/todo-list.yaml） |
| [QRY-todo-dashboard.categories](queries/todo-dashboard.categories.md) | カテゴリ別の状況 | TODOダッシュボード | クロス集計 | 各 カテゴリ |  |  | 格納順（category-list） |
| [QRY-todo-dashboard.tags](queries/todo-dashboard.tags.md) | タグ別の状況 | TODOダッシュボード | クロス集計 | 各 タグ |  |  | 格納順（tag-list） |
| [QRY-todo-dashboard.categories-master](queries/todo-dashboard.categories-master.md) | カテゴリ一覧 | TODOダッシュボード | 一覧検索 | 各 カテゴリ |  |  | 格納順（category-list） |
| [QRY-todo-dashboard.tags-master](queries/todo-dashboard.tags-master.md) | タグ一覧 | TODOダッシュボード | 一覧検索 | 各 タグ |  |  | 格納順（tag-list） |
