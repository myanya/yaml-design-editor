<!-- 生成物（レポート detail-table-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計一覧

論理名・テーブル区分・生成元は、基本設計のエンティティと項目の名称です。主テーブルはエンティティ 1 つ、明細テーブルは配列・マップの項目 1 つから作ります。

## テーブル一覧

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| [TBL-category](tables/category.md) | category | カテゴリ | マスタ | 主テーブル |  | エンティティ「カテゴリ」 | 2 |
| [TBL-tag](tables/tag.md) | tag | タグ | マスタ | 主テーブル |  | エンティティ「タグ」 | 2 |
| [TBL-todo](tables/todo.md) | todo | TODO | トランザクション | 主テーブル |  | エンティティ「TODO」 | 13 |
| [TBL-todo_task](tables/todo_task.md) | todo_task | 作業項目 | トランザクション | 主テーブル | todo | エンティティ「作業項目」 | 6 |
| [TBL-todo_tags](tables/todo_tags.md) | todo_tags | TODOのタグ | トランザクション | 明細テーブル | todo | 項目「タグ」 | 3 |
| [TBL-todo_comments](tables/todo_comments.md) | todo_comments | TODOのコメント一覧 | トランザクション | 明細テーブル | todo | 項目「コメント一覧」 | 4 |
| [TBL-todo_history](tables/todo_history.md) | todo_history | TODOの状態の履歴 | トランザクション | 明細テーブル | todo | 項目「状態の履歴」 | 8 |
