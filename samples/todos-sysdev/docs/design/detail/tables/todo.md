<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: todo

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `TBL-todo`

## 概要

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| TBL-todo | todo | TODO | トランザクション | 主テーブル |  | エンティティ「TODO」 | 13 |

## カラム

| ID | No. | カラム名 | 論理名 | データ型 | NOT NULL | 主キー | 初期値 | 自動設定 | CHECK 制約 | 参照先 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| COL-todo.id | 01 | id | ID | VARCHAR | ● | 1 |  |  |  |  |  |
| COL-todo.title | 02 | title | タイトル | VARCHAR(100) | ● |  |  |  |  |  |  |
| COL-todo.summary | 03 | summary | 概要 | VARCHAR(100) | ● |  |  |  |  |  |  |
| COL-todo.category | 04 | category | カテゴリ | VARCHAR |  |  |  |  |  | category.id |  |
| COL-todo.follows | 05 | follows | 元のTODO | VARCHAR |  |  |  |  |  | todo.id |  |
| COL-todo.status | 06 | status | ステータス | VARCHAR | ● |  | OPEN |  | OPEN, IN_PROGRESS, SUSPENDED, CLOSED, CANCELED |  |  |
| COL-todo.created_on | 07 | created_on | 作成日 | DATE | ● |  |  | 登録時のシステム日付 |  |  |  |
| COL-todo.updated_on | 08 | updated_on | 更新日 | DATE | ● |  |  | 更新時のシステム日付 |  |  |  |
| COL-todo.due_on | 09 | due_on | 期限 | DATE |  |  |  |  |  |  |  |
| COL-todo.completed_on | 10 | completed_on | 完了日 | DATE |  |  |  |  |  |  |  |
| COL-todo.details | 11 | details | 詳細 | VARCHAR |  |  |  |  |  |  |  |
| COL-todo.result | 12 | result | 結果 | VARCHAR |  |  |  |  |  |  |  |
| COL-todo.version | 13 | version | 版 | INTEGER | ● |  | 0 | 更新ごとに 1 加算（楽観ロックの版） |  |  |  |

## 索引

| ID | 索引名 | 一意 | カラム | 作成理由 |
|---|---|---|---|---|
| IDX-ix_todo_category | ix_todo_category |  | category 昇順 | 外部キー fk_todo_category の参照元の検索 |
| IDX-ix_todo_follows | ix_todo_follows |  | follows 昇順 | 外部キー fk_todo_follows の参照元の検索 |
| IDX-ix_todo_status_due_on | ix_todo_status_due_on |  | status 昇順, due_on 昇順 | ダッシュボードの「期限超過」のセクションで、TODO を状態（未着手・対応中）と期限（今日より前）で絞るため |

## 外部キー

| ID | 制約名 | カラム | 参照先テーブル | 参照先カラム | 削除時の動作 |
|---|---|---|---|---|---|
| FK-fk_todo_category | fk_todo_category | category | category | id | 指定なし |
| FK-fk_todo_follows | fk_todo_follows | follows | todo | id | 指定なし |
