<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: todo_task

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `TBL-todo_task`

## 概要

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| TBL-todo_task | todo_task | 作業項目 | トランザクション | 主テーブル | todo | エンティティ「作業項目」 | 6 |

## カラム

| ID | No. | カラム名 | 論理名 | データ型 | NOT NULL | 主キー | 初期値 | 自動設定 | CHECK 制約 | 参照先 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| COL-todo_task.id | 01 | id | ID | VARCHAR | ● | 1 |  |  |  |  |  |
| COL-todo_task.todo_id | 02 | todo_id | TODOのID | VARCHAR | ● |  |  |  |  | todo.id | ネストして持つ外側のエンティティの行の ID（親のテーブルの主キーを参照する） |
| COL-todo_task.seq | 03 | seq | 並び順 | INTEGER | ● |  |  |  |  |  | 業務モデルの配列の中の順（1 から） |
| COL-todo_task.title | 04 | title | 作業 | VARCHAR(100) | ● |  |  |  |  |  |  |
| COL-todo_task.done | 05 | done | 済 | BOOLEAN | ● |  | false |  |  |  |  |
| COL-todo_task.deleted | 06 | deleted | 削除の印 | BOOLEAN | ● |  | false |  |  |  | 削除した行に true を立てる（論理削除）。読み取りと件数取得のテーブルアクセスは、false の行だけを対象にする |

## 索引

| ID | 索引名 | 一意 | カラム | 作成理由 |
|---|---|---|---|---|
| IDX-ix_todo_task_todo_id | ix_todo_task_todo_id |  | todo_id 昇順 | 外部キー fk_todo_task_todo の参照元の検索 |

## 外部キー

| ID | 制約名 | カラム | 参照先テーブル | 参照先カラム | 削除時の動作 |
|---|---|---|---|---|---|
| FK-fk_todo_task_todo | fk_todo_task_todo | todo_id | todo | id | CASCADE（親の行と一緒に削除） |
