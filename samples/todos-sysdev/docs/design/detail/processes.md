<!-- 生成物（レポート detail-process-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計一覧

処理は、基本設計のアクション 1 つにつき Service のメソッド 1 つです。1 つの処理は 1 トランザクションで、ステップ（検索・採番・チェック・登録・更新・削除）を順に実行します。確認メソッドは、DB を更新せずに入力をチェックするメソッドです。

## 処理の一覧

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| [PRC-add-category](processes/add-category.md) | カテゴリを追加する | CategoryService | addCategory | name |  | アクション「カテゴリを追加する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 2 |
| [PRC-add-tag](processes/add-tag.md) | タグを追加する | TagService | addTag | name |  | アクション「タグを追加する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 2 |
| [PRC-add-todo-comment](processes/add-todo-comment.md) | TODOにコメントを追加する | TodoService | addTodoComment | id, date, body, version |  | アクション「TODOにコメントを追加する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 5 |
| [PRC-add-todo-task](processes/add-todo-task.md) | 作業項目を追加する | TodoService | addTodoTask | id, title, version |  | アクション「作業項目を追加する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 8 |
| [PRC-cancel-todo](processes/cancel-todo.md) | TODOを中止する | TodoService | cancelTodo | id, reason, version |  | アクション「TODOを中止する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |
| [PRC-complete-todo](processes/complete-todo.md) | TODOを完了する | TodoService | completeTodo | id, date, result, version | checkCompleteTodo | アクション「TODOを完了する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 11 |
| [PRC-delete-todo-comment](processes/delete-todo-comment.md) | コメントを削除する | TodoService | deleteTodoComment | id, row, version |  | アクション「コメントを削除する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 5 |
| [PRC-delete-todo-task](processes/delete-todo-task.md) | 作業項目を削除する | TodoService | deleteTodoTask | id, row, version |  | アクション「作業項目を削除する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |
| [PRC-edit-todo-comment](processes/edit-todo-comment.md) | コメントを編集する | TodoService | editTodoComment | id, row, date, body, version |  | アクション「コメントを編集する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 5 |
| [PRC-edit-todo](processes/edit-todo.md) | TODOを編集する | TodoService | editTodo | id, title, summary, category, tags, createdOn, dueOn, details, result, clear, version | checkEditTodo | アクション「TODOを編集する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 10 |
| [PRC-register-todo](processes/register-todo.md) | TODOを登録する | TodoService | registerTodo | title, summary, category, tags, follows, due, details | checkRegisterTodo | アクション「TODOを登録する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 8 |
| [PRC-resume-todo](processes/resume-todo.md) | TODOを再開する | TodoService | resumeTodo | id, date, note, version |  | アクション「TODOを再開する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |
| [PRC-start-todo](processes/start-todo.md) | TODOに着手する | TodoService | startTodo | id, version |  | アクション「TODOに着手する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |
| [PRC-suspend-todo](processes/suspend-todo.md) | TODOを中断する | TodoService | suspendTodo | id, date, reason, resumeOn, version | checkSuspendTodo | アクション「TODOを中断する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 8 |
| [PRC-todo-task.finish](processes/todo-task.finish.md) | 作業項目を済にする | TodoTaskService | todoTaskFinish | id, version |  | アクション「作業項目を済にする」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |
