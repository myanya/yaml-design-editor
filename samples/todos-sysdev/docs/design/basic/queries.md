<!-- 生成物（レポート basic-query-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義一覧

対象・条件・絞り込み・並び順は、「対象の各要素のうち、条件と絞り込みを満たすものを、並び順で読む」と読みます（条件が空欄なら、対象のすべての要素）。項目と選択肢の値は名称で書き、今日は基準日です。絞り込みの「:名前」は画面の絞り込みの入力で、入力が空なら、その条件は外します。

## 検索条件一覧

| ID | 名称 | 画面 | 読み出しの形 | 対象 | 条件 | 絞り込み | 並び順 |
|---|---|---|---|---|---|---|---|
| [QRY-todo-dashboard.overdue](queries/todo-dashboard.overdue.md) | 期限超過 | TODOダッシュボード | 行の一覧 | 各 TODO | ステータス ∈ { 未着手, 対応中 } ∧ 期限 ≠ 空 ∧ 期限 < 今日 | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 期限 の昇順 |
| [QRY-todo-dashboard.all](queries/todo-dashboard.all.md) | すべてのTODO | TODOダッシュボード | 行の一覧 | 各 TODO |  | タグ ∩ :タグ ≠ ∅ ∧ カテゴリ = :カテゴリ | 文書に書いた順（todos/todo-list.yaml） |
| [QRY-todo-dashboard.categories](queries/todo-dashboard.categories.md) | カテゴリ別の状況 | TODOダッシュボード | 集計 | 各 カテゴリ |  |  | 文書に書いた順（category-list） |
| [QRY-todo-dashboard.tags](queries/todo-dashboard.tags.md) | タグ別の状況 | TODOダッシュボード | 集計 | 各 タグ |  |  | 文書に書いた順（tag-list） |
| [QRY-todo-dashboard.categories-master](queries/todo-dashboard.categories-master.md) | カテゴリ一覧 | TODOダッシュボード | 行の一覧 | 各 カテゴリ |  |  | 文書に書いた順（category-list） |
| [QRY-todo-dashboard.tags-master](queries/todo-dashboard.tags-master.md) | タグ一覧 | TODOダッシュボード | 行の一覧 | 各 タグ |  |  | 文書に書いた順（tag-list） |
