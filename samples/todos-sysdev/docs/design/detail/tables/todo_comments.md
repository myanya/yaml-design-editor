<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: todo_comments

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `TBL-todo_comments`

## 概要

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| TBL-todo_comments | todo_comments | TODOのコメント一覧 | トランザクション | 明細テーブル | todo | 項目「コメント一覧」 | 4 |

## カラム

| ID | No. | カラム名 | 論理名 | データ型 | NOT NULL | 主キー | 初期値 | 自動設定 | CHECK 制約 | 参照先 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| COL-todo_comments.todo_id | 01 | todo_id | TODOのID | VARCHAR | ● | 1 |  |  |  | todo.id | 配列・マップを持つエンティティの行の ID（親のテーブルの主キーを参照する） |
| COL-todo_comments.seq | 02 | seq | 並び順 | INTEGER | ● | 2 |  |  |  |  | 業務モデルの配列の中の順（1 から） |
| COL-todo_comments.date | 03 | date | 日付 | DATE | ● |  |  |  |  |  |  |
| COL-todo_comments.body | 04 | body | コメント本文 | VARCHAR | ● |  |  |  |  |  |  |

## 索引

なし

## 外部キー

| ID | 制約名 | カラム | 参照先テーブル | 参照先カラム | 削除時の動作 |
|---|---|---|---|---|---|
| FK-fk_todo_comments_todo | fk_todo_comments_todo | todo_id | todo | id | CASCADE（親の行と一緒に削除） |
