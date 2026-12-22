<!-- 生成物（レポート detail-screen-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計一覧

画面は、基本設計の画面 1 つにつき 1 つです。一覧画面・詳細画面はテンプレート 1 枚、アクション画面は入力画面と確認画面のテンプレート（入力が無い操作は確認画面だけ）を持ちます。読み出しは、詳細画面が 1 件を取得する Mapper のメソッドで、処理は、アクション画面が確定したときに呼ぶ Service のメソッドです。

## 画面の一覧

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| [PAGE-todo-dashboard](screens/todo-dashboard.md) | TODOダッシュボード | 一覧画面 | GET | / | todo-dashboard/list | 広い（l） |  |  |  |
| [PAGE-todo](screens/todo.md) | TODO詳細 | 詳細画面 | GET | /todo/{id} | todo/detail | 広い（l） | TodoMapper.findDetail |  |  |
| [PAGE-category](screens/category.md) | カテゴリ詳細 | 詳細画面 | GET | /category/{id} | category/detail | 広い（l） | CategoryMapper.findDetail |  |  |
| [PAGE-tag](screens/tag.md) | タグ詳細 | 詳細画面 | GET | /tag/{id} | tag/detail | 広い（l） | TagMapper.findDetail |  |  |
| [PAGE-add-category](screens/add-category.md) | カテゴリを追加する | アクション画面 |  |  |  |  |  | AddCategoryForm | CategoryService.addCategory |
| [PAGE-add-category.input](screens/add-category.md) | カテゴリを追加する | 入力画面 | GET | /category/add-category | category/add-category/input | 中（m） |  |  |  |
| [PAGE-add-category.confirm](screens/add-category.md) | カテゴリを追加する（確認） | 確認画面 | POST | /category/add-category/confirm | category/add-category/confirm | 中（m） |  |  |  |
| [PAGE-register-todo](screens/register-todo.md) | TODOを登録する | アクション画面 |  |  |  |  |  | RegisterTodoForm | TodoService.registerTodo |
| [PAGE-register-todo.input](screens/register-todo.md) | TODOを登録する | 入力画面 | GET | /todo/register-todo | todo/register-todo/input | 中（m） |  |  |  |
| [PAGE-register-todo.confirm](screens/register-todo.md) | TODOを登録する（確認） | 確認画面 | POST | /todo/register-todo/confirm | todo/register-todo/confirm | 中（m） |  |  |  |
| [PAGE-add-todo-comment](screens/add-todo-comment.md) | TODOにコメントを追加する | アクション画面 |  |  |  |  |  | AddTodoCommentForm | TodoService.addTodoComment |
| [PAGE-add-todo-comment.input](screens/add-todo-comment.md) | TODOにコメントを追加する | 入力画面 | GET | /todo/{id}/add-todo-comment | todo/add-todo-comment/input | 中（m） |  |  |  |
| [PAGE-add-todo-comment.confirm](screens/add-todo-comment.md) | TODOにコメントを追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-comment/confirm | todo/add-todo-comment/confirm | 中（m） |  |  |  |
| [PAGE-edit-todo-comment](screens/edit-todo-comment.md) | コメントを編集する | アクション画面 |  |  |  |  |  | EditTodoCommentForm | TodoService.editTodoComment |
| [PAGE-edit-todo-comment.input](screens/edit-todo-comment.md) | コメントを編集する | 入力画面 | GET | /todo/{id}/edit-todo-comment | todo/edit-todo-comment/input | 中（m） |  |  |  |
| [PAGE-edit-todo-comment.confirm](screens/edit-todo-comment.md) | コメントを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo-comment/confirm | todo/edit-todo-comment/confirm | 中（m） |  |  |  |
| [PAGE-delete-todo-comment](screens/delete-todo-comment.md) | コメントを削除する | アクション画面 |  |  |  |  |  | DeleteTodoCommentForm | TodoService.deleteTodoComment |
| [PAGE-delete-todo-comment.confirm](screens/delete-todo-comment.md) | コメントを削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-comment/confirm | todo/delete-todo-comment/confirm | 中（m） |  |  |  |
| [PAGE-add-todo-task](screens/add-todo-task.md) | 作業項目を追加する | アクション画面 |  |  |  |  |  | AddTodoTaskForm | TodoService.addTodoTask |
| [PAGE-add-todo-task.input](screens/add-todo-task.md) | 作業項目を追加する | 入力画面 | GET | /todo/{id}/add-todo-task | todo/add-todo-task/input | 中（m） |  |  |  |
| [PAGE-add-todo-task.confirm](screens/add-todo-task.md) | 作業項目を追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-task/confirm | todo/add-todo-task/confirm | 中（m） |  |  |  |
| [PAGE-delete-todo-task](screens/delete-todo-task.md) | 作業項目を削除する | アクション画面 |  |  |  |  |  | DeleteTodoTaskForm | TodoService.deleteTodoTask |
| [PAGE-delete-todo-task.confirm](screens/delete-todo-task.md) | 作業項目を削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-task/confirm | todo/delete-todo-task/confirm | 中（m） |  |  |  |
| [PAGE-edit-todo](screens/edit-todo.md) | TODOを編集する | アクション画面 |  |  |  |  |  | EditTodoForm | TodoService.editTodo |
| [PAGE-edit-todo.input](screens/edit-todo.md) | TODOを編集する | 入力画面 | GET | /todo/{id}/edit-todo | todo/edit-todo/input | 中（m） |  |  |  |
| [PAGE-edit-todo.confirm](screens/edit-todo.md) | TODOを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo/confirm | todo/edit-todo/confirm | 中（m） |  |  |  |
| [PAGE-start-todo](screens/start-todo.md) | TODOに着手する | アクション画面 |  |  |  |  |  | StartTodoForm | TodoService.startTodo |
| [PAGE-start-todo.confirm](screens/start-todo.md) | TODOに着手する（確認） | 確認画面 | GET | /todo/{id}/start-todo/confirm | todo/start-todo/confirm | 中（m） |  |  |  |
| [PAGE-suspend-todo](screens/suspend-todo.md) | TODOを中断する | アクション画面 |  |  |  |  |  | SuspendTodoForm | TodoService.suspendTodo |
| [PAGE-suspend-todo.input](screens/suspend-todo.md) | TODOを中断する | 入力画面 | GET | /todo/{id}/suspend-todo | todo/suspend-todo/input | 中（m） |  |  |  |
| [PAGE-suspend-todo.confirm](screens/suspend-todo.md) | TODOを中断する（確認） | 確認画面 | POST | /todo/{id}/suspend-todo/confirm | todo/suspend-todo/confirm | 中（m） |  |  |  |
| [PAGE-resume-todo](screens/resume-todo.md) | TODOを再開する | アクション画面 |  |  |  |  |  | ResumeTodoForm | TodoService.resumeTodo |
| [PAGE-resume-todo.input](screens/resume-todo.md) | TODOを再開する | 入力画面 | GET | /todo/{id}/resume-todo | todo/resume-todo/input | 中（m） |  |  |  |
| [PAGE-resume-todo.confirm](screens/resume-todo.md) | TODOを再開する（確認） | 確認画面 | POST | /todo/{id}/resume-todo/confirm | todo/resume-todo/confirm | 中（m） |  |  |  |
| [PAGE-complete-todo](screens/complete-todo.md) | TODOを完了する | アクション画面 |  |  |  |  |  | CompleteTodoForm | TodoService.completeTodo |
| [PAGE-complete-todo.input](screens/complete-todo.md) | TODOを完了する | 入力画面 | GET | /todo/{id}/complete-todo | todo/complete-todo/input | 中（m） |  |  |  |
| [PAGE-complete-todo.confirm](screens/complete-todo.md) | TODOを完了する（確認） | 確認画面 | POST | /todo/{id}/complete-todo/confirm | todo/complete-todo/confirm | 中（m） |  |  |  |
| [PAGE-cancel-todo](screens/cancel-todo.md) | TODOを中止する | アクション画面 |  |  |  |  |  | CancelTodoForm | TodoService.cancelTodo |
| [PAGE-cancel-todo.input](screens/cancel-todo.md) | TODOを中止する | 入力画面 | GET | /todo/{id}/cancel-todo | todo/cancel-todo/input | 中（m） |  |  |  |
| [PAGE-cancel-todo.confirm](screens/cancel-todo.md) | TODOを中止する（確認） | 確認画面 | POST | /todo/{id}/cancel-todo/confirm | todo/cancel-todo/confirm | 中（m） |  |  |  |
| [PAGE-add-tag](screens/add-tag.md) | タグを追加する | アクション画面 |  |  |  |  |  | AddTagForm | TagService.addTag |
| [PAGE-add-tag.input](screens/add-tag.md) | タグを追加する | 入力画面 | GET | /tag/add-tag | tag/add-tag/input | 中（m） |  |  |  |
| [PAGE-add-tag.confirm](screens/add-tag.md) | タグを追加する（確認） | 確認画面 | POST | /tag/add-tag/confirm | tag/add-tag/confirm | 中（m） |  |  |  |
| [PAGE-todo-task.finish](screens/todo-task.finish.md) | 作業項目を済にする | アクション画面 |  |  |  |  |  | TodoTaskFinishForm | TodoTaskService.todoTaskFinish |
| [PAGE-todo-task.finish.confirm](screens/todo-task.finish.md) | 作業項目を済にする（確認） | 確認画面 | GET | /todo-task/{id}/todo-task.finish/confirm | todo-task/todo-task.finish/confirm | 中（m） |  |  |  |
