<!-- 生成物（レポート detail-access-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計一覧

Mapper はエンティティ 1 つにつき 1 つで、そのエンティティのテーブル（主テーブルと明細テーブル）を読み書きするメソッドを持ちます。生成元は基本設計のエンティティの名称です。

## Mapper 一覧

| ID | Mapper 名 | 名前 | 生成元 | テーブル | メソッド数 |
|---|---|---|---|---|---|
| [ACC-category](table-access/category.md) | CategoryMapper | カテゴリのテーブルアクセス | エンティティ「カテゴリ」 | category | 8 |
| [ACC-tag](table-access/tag.md) | TagMapper | タグのテーブルアクセス | エンティティ「タグ」 | tag | 8 |
| [ACC-todo-task](table-access/todo-task.md) | TodoTaskMapper | 作業項目のテーブルアクセス | エンティティ「作業項目」 | todo_task | 8 |
| [ACC-todo](table-access/todo.md) | TodoMapper | TODOのテーブルアクセス | エンティティ「TODO」 | todo, todo_tags, todo_comments, todo_history | 29 |
