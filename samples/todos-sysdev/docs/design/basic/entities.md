<!-- 生成物（レポート basic-entity-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エンティティ定義一覧

## エンティティ一覧

| ID | 名称 | ドメイン | 区分 | 親エンティティ | 項目の数 | アクションの数 | 説明 |
|---|---|---|---|---|---|---|---|
| [ENT-category](entities/category.md) | カテゴリ | TODO | マスタ |  | 2 | 1 | TODO を分ける区分です。1 件の TODO は、カテゴリの 1 つに入るか、どれにも入りません（未分類）。 |
| [ENT-tag](entities/tag.md) | タグ | TODO | マスタ |  | 2 | 1 | TODO に付ける目印です。1 件の TODO に、いくつでも付けられます。 |
| [ENT-todo](entities/todo.md) | TODO | TODO | トランザクション |  | 17 | 13 | やることを 1 件ずつ管理する単位です。タイトル・概要・分類（カテゴリとタグ）を一覧に、進み具合（状態・日付・結果・作業項目・コメント・状態の履歴）を個票に書きます。 |
| [ENT-todo-task](entities/todo-task.md) | 作業項目 | TODO | トランザクション | TODO | 3 | 2 | TODO を小分けにした作業です。TODO の中にだけあり、済んでいない作業項目があるうちは TODO を完了できません。 |
