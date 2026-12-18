<!-- 生成物（レポート detail-access-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計書: TodoMapper

[【詳細設計】テーブルアクセス設計一覧](../table-access.md) ／ 設計項目ID `ACC-todo`

## 概要

| ID | Mapper 名 | 名前 | 生成元 | テーブル | メソッド数 |
|---|---|---|---|---|---|
| ACC-todo | TodoMapper | TODOのテーブルアクセス | エンティティ「TODO」 | todo, todo_tags, todo_comments, todo_history | 29 |

## メソッド一覧

| ID | メソッド名 | 処理種別 | テーブル | 呼び出し元 |
|---|---|---|---|---|
| MTH-todo.findDetail | findDetail | 検索 | todo | 画面「TODO詳細」 |
| MTH-todo.selectAll | selectAll | 検索 | todo | エンティティ「TODO」 |
| MTH-todo.selectTodoDashboardOverdue | selectTodoDashboardOverdue | 検索 | todo | 検索条件「期限超過」 |
| MTH-todo.countTodoDashboardOverdue | countTodoDashboardOverdue | 件数取得 | todo | 検索条件「期限超過」 |
| MTH-todo.selectTodoDashboardAll | selectTodoDashboardAll | 検索 | todo | 検索条件「すべてのTODO」 |
| MTH-todo.countTodoDashboardAll | countTodoDashboardAll | 件数取得 | todo | 検索条件「すべてのTODO」 |
| MTH-todo.findById | findById | 検索 | todo | アクション「TODOにコメントを追加する」, アクション「コメントを編集する」, アクション「コメントを削除する」, アクション「作業項目を追加する」, アクション「作業項目を削除する」, アクション「TODOを編集する」, アクション「TODOに着手する」, アクション「TODOを中断する」, アクション「TODOを再開する」, アクション「TODOを完了する」, アクション「TODOを中止する」 |
| MTH-todo.insert | insert | 登録 | todo | アクション「TODOを登録する」 |
| MTH-todo.maxId | maxId | 最大値取得 | todo | アクション「TODOを登録する」 |
| MTH-todo.insertTodoTags | insertTodoTags | 登録 | todo_tags | アクション「TODOを登録する」, アクション「TODOを編集する」 |
| MTH-todo.insertTodoHistory | insertTodoHistory | 登録 | todo_history | アクション「TODOを登録する」, アクション「TODOに着手する」, アクション「TODOを中断する」, アクション「TODOを再開する」, アクション「TODOを完了する」, アクション「TODOを中止する」 |
| MTH-todo.maxSeqTodoHistory | maxSeqTodoHistory | 最大値取得 | todo_history | アクション「TODOを登録する」, アクション「TODOに着手する」, アクション「TODOを中断する」, アクション「TODOを再開する」, アクション「TODOを完了する」, アクション「TODOを中止する」 |
| MTH-todo.insertTodoComments | insertTodoComments | 登録 | todo_comments | アクション「TODOにコメントを追加する」 |
| MTH-todo.maxSeqTodoComments | maxSeqTodoComments | 最大値取得 | todo_comments | アクション「TODOにコメントを追加する」 |
| MTH-todo.addTodoComment | addTodoComment | 更新 | todo | アクション「TODOにコメントを追加する」 |
| MTH-todo.editTodoCommentCommentsRow | editTodoCommentCommentsRow | 更新 | todo_comments | アクション「コメントを編集する」 |
| MTH-todo.editTodoComment | editTodoComment | 更新 | todo | アクション「コメントを編集する」 |
| MTH-todo.deleteTodoCommentCommentsRow | deleteTodoCommentCommentsRow | 削除 | todo_comments | アクション「コメントを削除する」 |
| MTH-todo.deleteTodoComment | deleteTodoComment | 更新 | todo | アクション「コメントを削除する」 |
| MTH-todo.addTodoTask | addTodoTask | 更新 | todo | アクション「作業項目を追加する」 |
| MTH-todo.deleteTodoTask | deleteTodoTask | 更新 | todo | アクション「作業項目を削除する」 |
| MTH-todo.editTodo | editTodo | 更新 | todo | アクション「TODOを編集する」 |
| MTH-todo.deleteTodoTags | deleteTodoTags | 削除 | todo_tags | アクション「TODOを編集する」 |
| MTH-todo.startTodo | startTodo | 更新 | todo | アクション「TODOに着手する」 |
| MTH-todo.suspendTodo | suspendTodo | 更新 | todo | アクション「TODOを中断する」 |
| MTH-todo.resumeTodo | resumeTodo | 更新 | todo | アクション「TODOを再開する」 |
| MTH-todo.completeTodo | completeTodo | 更新 | todo | アクション「TODOを完了する」 |
| MTH-todo.cancelTodo | cancelTodo | 更新 | todo | アクション「TODOを中止する」 |
| MTH-todo.todoTaskFinish | todoTaskFinish | 更新 | todo | アクション「作業項目を済にする」 |

## 検索系メソッド

| ID | メソッド名 | 処理種別 | 取得カラム | 結合するテーブル | 検索条件（すべて AND） | ソート順 | 同時に取得する明細 | 名称を取得する参照 | 補足 |
|---|---|---|---|---|---|---|---|---|---|
| MTH-todo.findDetail | findDetail | 検索 | 全カラム |  | id = :id |  | todo_tags（seq 順）, todo_comments（seq 順）, todo_history（seq 順）, todo_task（seq 順。deleted = false） | category → category.name, tags → tag.name, follows → todo.title |  |
| MTH-todo.selectAll | selectAll | 検索 | id, title |  |  | id |  |  |  |
| MTH-todo.selectTodoDashboardOverdue | selectTodoDashboardOverdue | 検索 | id, title, status, due_on, completed_on |  | tags IN :tags（todo_tags で判定。:tags が空なら条件にしない）, category = :category（:category が空なら条件にしない）, status IN ('OPEN', 'IN_PROGRESS'), due_on IS NOT NULL, due_on < :today | due_on NULLS LAST |  |  |  |
| MTH-todo.countTodoDashboardOverdue | countTodoDashboardOverdue | 件数取得 | 件数 |  | selectTodoDashboardOverdue と同じ |  |  |  |  |
| MTH-todo.selectTodoDashboardAll | selectTodoDashboardAll | 検索 | id, category（category.name）, status, 作業（計算値）, tags（tag.name の一覧）, due_on, summary, created_on, updated_on |  | tags IN :tags（todo_tags で判定。:tags が空なら条件にしない）, category = :category（:category が空なら条件にしない） | id |  |  |  |
| MTH-todo.countTodoDashboardAll | countTodoDashboardAll | 件数取得 | 件数 |  | selectTodoDashboardAll と同じ |  |  |  |  |
| MTH-todo.findById | findById | 検索 | 全カラム |  | id = :id |  |  |  |  |
| MTH-todo.maxId | maxId | 最大値取得 | id の最大値 |  | id LIKE 'TODO-%' |  |  |  | 採番（'TODO-' + 3 桁の連番） |
| MTH-todo.maxSeqTodoHistory | maxSeqTodoHistory | 最大値取得 | seq の最大値 |  | todo_id = :id |  |  |  |  |
| MTH-todo.maxSeqTodoComments | maxSeqTodoComments | 最大値取得 | seq の最大値 |  | todo_id = :id |  |  |  |  |

## 更新系メソッド

| ID | メソッド名 | 処理種別 | テーブル | 更新カラム | 更新条件（すべて AND） |
|---|---|---|---|---|---|
| MTH-todo.insert | insert | 登録 | todo | 全カラム |  |
| MTH-todo.insertTodoTags | insertTodoTags | 登録 | todo_tags | 全カラム |  |
| MTH-todo.insertTodoHistory | insertTodoHistory | 登録 | todo_history | 全カラム |  |
| MTH-todo.insertTodoComments | insertTodoComments | 登録 | todo_comments | 全カラム |  |
| MTH-todo.addTodoComment | addTodoComment | 更新 | todo | updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.editTodoCommentCommentsRow | editTodoCommentCommentsRow | 更新 | todo_comments | date = :date（:date が NULL でないとき）, body = :body（:body が NULL でないとき） | todo_id = :id, seq = :row |
| MTH-todo.editTodoComment | editTodoComment | 更新 | todo | updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.deleteTodoCommentCommentsRow | deleteTodoCommentCommentsRow | 削除 | todo_comments |  | todo_id = :id, seq = :row |
| MTH-todo.deleteTodoComment | deleteTodoComment | 更新 | todo | updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.addTodoTask | addTodoTask | 更新 | todo | updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.deleteTodoTask | deleteTodoTask | 更新 | todo | updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.editTodo | editTodo | 更新 | todo | title = :title（:title が NULL でないとき）, summary = :summary（:summary が NULL でないとき）, category = :category（:category が NULL でないとき）, created_on = :created_on（:created_on が NULL でないとき）, due_on = :due_on（:due_on が NULL でないとき）, details = :details（:details が NULL でないとき）, result = :result（:result が NULL でないとき）, category = NULL（:clear.category = true のとき）, due_on = NULL（:clear.due_on = true のとき）, details = NULL（:clear.details = true のとき）, result = NULL（:clear.result = true のとき）, updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.deleteTodoTags | deleteTodoTags | 削除 | todo_tags |  | todo_id = :id |
| MTH-todo.startTodo | startTodo | 更新 | todo | status = 'IN_PROGRESS', updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.suspendTodo | suspendTodo | 更新 | todo | status = 'SUSPENDED', updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.resumeTodo | resumeTodo | 更新 | todo | status = 'IN_PROGRESS', updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.completeTodo | completeTodo | 更新 | todo | completed_on = :date, result = :result, status = 'CLOSED', updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.cancelTodo | cancelTodo | 更新 | todo | result = :reason, status = 'CANCELED', updated_on = システム日付, version = 現在の version + 1 | id = :id |
| MTH-todo.todoTaskFinish | todoTaskFinish | 更新 | todo | updated_on = システム日付, version = 現在の version + 1 | id = :todoId |
