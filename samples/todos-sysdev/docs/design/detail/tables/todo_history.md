<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: todo_history

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `TBL-todo_history`

## 概要

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| TBL-todo_history | todo_history | TODOの状態の履歴 | トランザクション | 明細テーブル | todo | 項目「状態の履歴」 | 8 |

## カラム

| ID | No. | カラム名 | 論理名 | データ型 | NOT NULL | 主キー | 初期値 | 自動設定 | CHECK 制約 | 参照先 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| COL-todo_history.todo_id | 01 | todo_id | TODOのID | VARCHAR | ● | 1 |  |  |  | todo.id | 配列・マップを持つエンティティの行の ID（親のテーブルの主キーを参照する） |
| COL-todo_history.seq | 02 | seq | 並び順 | INTEGER | ● | 2 |  |  |  |  | 業務モデルの配列の中の順（1 から） |
| COL-todo_history.date | 03 | date | 日付 | DATE | ● |  |  | 登録時のシステム日付 |  |  |  |
| COL-todo_history.action | 04 | action | 操作 | VARCHAR | ● |  |  |  | register-todo, start-todo, complete-todo, suspend-todo, resume-todo, cancel-todo |  |  |
| COL-todo_history.from_ | 05 | from_ | 前の状態 | VARCHAR |  |  |  |  | OPEN, IN_PROGRESS, SUSPENDED, CLOSED, CANCELED |  |  |
| COL-todo_history.to_ | 06 | to_ | 後の状態 | VARCHAR | ● |  |  |  | OPEN, IN_PROGRESS, SUSPENDED, CLOSED, CANCELED |  |  |
| COL-todo_history.note | 07 | note | 理由 | VARCHAR |  |  |  |  |  |  |  |
| COL-todo_history.resume_on | 08 | resume_on | 再開予定日 | DATE |  |  |  |  |  |  |  |

## 索引

なし

## 外部キー

| ID | 制約名 | カラム | 参照先テーブル | 参照先カラム | 削除時の動作 |
|---|---|---|---|---|---|
| FK-fk_todo_history_todo | fk_todo_history_todo | todo_id | todo | id | CASCADE（親の行と一緒に削除） |
