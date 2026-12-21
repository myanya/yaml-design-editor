<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: 作業項目を削除する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-delete-todo-task`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-delete-todo-task | 作業項目を削除する | TodoService | deleteTodoTask | id, row, version |  | アクション「作業項目を削除する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 入力方法 |
|---|---|---|---|---|---|---|---|---|---|
| ARG-delete-todo-task.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |  |  | URL のパス（{id}） |
| ARG-delete-todo-task.row | row | 作業項目の番号 | row | int | int | 必須 |  |  | 行のボタンの番号（URL のパラメータ。以降の画面では hidden 項目） |
| ARG-delete-todo-task.version | version | 版 | version | int | int | 必須 |  |  | hidden 項目（画面表示時に取得した値） |

## 処理フロー

| ID | No | 処理区分 | 内容 | テーブル | Mapper | メソッド | 実行条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-delete-todo-task.01 | 01 | 検索 | 主キー = :id で 1 行取得する | todo | TodoMapper | findById |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-delete-todo-task.02 | 02 | チェック | 前提条件「active」 |  |  |  |  |  |
| STP-delete-todo-task.03 | 03 | チェック | 前提条件「version-unchanged」 |  |  |  |  |  |
| STP-delete-todo-task.04 | 04 | チェック | 制約「更新日は作成日以降であること」 |  |  |  |  |  |
| STP-delete-todo-task.05 | 05 | 削除 | todo_id = :id AND seq = :row の行を削除する | todo_task | TodoTaskMapper | deleteTodoTaskTasksRow |  | 行が無ければ NotFoundException（error.notFound.todo.tasks） |
| STP-delete-todo-task.06 | 06 | 更新 | id = :id の行を更新する | todo | TodoMapper | deleteTodoTask |  |  |
| STP-delete-todo-task.07 | 07 | チェック | 制約「完了したTODOには、済んでいない作業項目が無いこと」 | todo_task | TodoTaskMapper | countClosedHasNoOpenTask |  | RefusedException を投げ、トランザクションをロールバックする |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドのエラー表示先 | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-delete-todo-task.02 | 02 | 前提条件「active」 | t（取得したレコード） |  | t.status IN ('OPEN', 'IN_PROGRESS', 'SUSPENDED') | Java（取得したレコード） | DB 更新前 |  |  | {id} は完了か中止をしているので、作業項目を消せません |
| STP-delete-todo-task.03 | 03 | 前提条件「version-unchanged」 | t（取得したレコード） |  | t.version = :version | Java（取得したレコード） | DB 更新前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-delete-todo-task.04 | 04 | 制約「更新日は作成日以降であること」 | new（更新後の値） |  | new.updated_on >= new.created_on | Java（更新後の値） | DB 更新前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-delete-todo-task.07 | 07 | 制約「完了したTODOには、済んでいない作業項目が無いこと」 | —（SQL で件数を数える） |  | countClosedHasNoOpenTask の件数が 0 件であること | SQL（件数。DB 更新後） | DB 更新後（コミット前） |  |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
