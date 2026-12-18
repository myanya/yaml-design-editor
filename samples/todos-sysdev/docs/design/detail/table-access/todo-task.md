<!-- 生成物（レポート detail-access-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計書: TodoTaskMapper

[【詳細設計】テーブルアクセス設計一覧](../table-access.md) ／ 設計項目ID `ACC-todo-task`

## 概要

| ID | Mapper 名 | 名前 | 生成元 | テーブル | メソッド数 |
|---|---|---|---|---|---|
| ACC-todo-task | TodoTaskMapper | 作業項目のテーブルアクセス | エンティティ「作業項目」 | todo_task | 8 |

## メソッド一覧

| ID | メソッド名 | 処理種別 | テーブル | 呼び出し元 |
|---|---|---|---|---|
| MTH-todo-task.findById | findById | 検索 | todo_task | アクション「作業項目を済にする」 |
| MTH-todo-task.insert | insert | 登録 | todo_task | アクション「作業項目を追加する」 |
| MTH-todo-task.maxId | maxId | 最大値取得 | todo_task | アクション「作業項目を追加する」 |
| MTH-todo-task.maxSeq | maxSeq | 最大値取得 | todo_task | アクション「作業項目を追加する」 |
| MTH-todo-task.deleteTodoTaskTasksRow | deleteTodoTaskTasksRow | 更新（論理削除） | todo_task | アクション「作業項目を削除する」 |
| MTH-todo-task.todoTaskFinish | todoTaskFinish | 更新 | todo_task | アクション「作業項目を済にする」 |
| MTH-todo-task.countCompleteTodoNoOpenTask | countCompleteTodoNoOpenTask | 件数取得 | todo_task | アクション「TODOを完了する」 |
| MTH-todo-task.countClosedHasNoOpenTask | countClosedHasNoOpenTask | 件数取得 | todo_task | アクション「作業項目を追加する」, アクション「作業項目を削除する」, アクション「TODOを完了する」, アクション「作業項目を済にする」 |

## 検索系メソッド

| ID | メソッド名 | 処理種別 | 取得カラム | 結合するテーブル | 検索条件（すべて AND） | ソート順 | 同時に取得する明細 | 名称を取得する参照 | 補足 |
|---|---|---|---|---|---|---|---|---|---|
| MTH-todo-task.findById | findById | 検索 | 全カラム |  | id = :id, deleted = false |  |  |  |  |
| MTH-todo-task.maxId | maxId | 最大値取得 | id の最大値 |  | todo_id = :id |  |  |  | 採番（親の ID + '-S' + 2 桁の連番） |
| MTH-todo-task.maxSeq | maxSeq | 最大値取得 | seq の最大値 |  | todo_id = :id |  |  |  |  |
| MTH-todo-task.countCompleteTodoNoOpenTask | countCompleteTodoNoOpenTask | 件数取得 | 件数 |  | todo_id = :id, done = false, deleted = false |  |  |  | 前提条件 no-open-task のチェック（0 件であること） |
| MTH-todo-task.countClosedHasNoOpenTask | countClosedHasNoOpenTask | 件数取得 | 件数 | todo（todo.id = todo_task.todo_id） | todo_id = :todoId, todo.status = 'CLOSED', done = false, deleted = false |  |  |  | データ制約「完了したTODOには、済んでいない作業項目が無いこと」のチェック（0 件であること） |

## 更新系メソッド

| ID | メソッド名 | 処理種別 | テーブル | 更新カラム | 更新条件（すべて AND） |
|---|---|---|---|---|---|
| MTH-todo-task.insert | insert | 登録 | todo_task | 全カラム |  |
| MTH-todo-task.deleteTodoTaskTasksRow | deleteTodoTaskTasksRow | 更新（論理削除） | todo_task | deleted = true | todo_id = :id, seq = :row, deleted = false |
| MTH-todo-task.todoTaskFinish | todoTaskFinish | 更新 | todo_task | done = true | id = :id |
