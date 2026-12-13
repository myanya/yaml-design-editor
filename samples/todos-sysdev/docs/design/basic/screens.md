<!-- 生成物（レポート basic-screen-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義一覧

## 画面一覧

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| [SCR-todo-dashboard](screens/todo-dashboard.md) | TODOダッシュボード | 一覧画面 | GET | / |  |  | 業務の流れで状態ごとの件数と、いま操作できるTODOを示します。気になる状況の件数を選び、一覧のIDから詳細と操作へ進みます。期限超過は未完了で期限が基準日より前のTODOです。 |
| [SCR-todo](screens/todo.md) | TODO詳細 | 詳細画面 | GET | /todo/{id} | TODO |  |  |
| [SCR-category](screens/category.md) | カテゴリ詳細 | 詳細画面 | GET | /category/{id} | カテゴリ |  |  |
| [SCR-tag](screens/tag.md) | タグ詳細 | 詳細画面 | GET | /tag/{id} | タグ |  |  |
| [SCR-add-category](screens/add-category.md) | カテゴリを追加する | アクション画面 |  |  | カテゴリ | カテゴリを追加する |  |
| [SCR-add-category.input](screens/add-category.md) | カテゴリを追加する（入力） | 入力画面 | GET | /category/add-category | カテゴリ | カテゴリを追加する |  |
| [SCR-add-category.confirm](screens/add-category.md) | カテゴリを追加する（確認） | 確認画面 | POST | /category/add-category/confirm | カテゴリ | カテゴリを追加する |  |
| [SCR-register-todo](screens/register-todo.md) | TODOを登録する | アクション画面 |  |  | TODO | TODOを登録する |  |
| [SCR-register-todo.input](screens/register-todo.md) | TODOを登録する（入力） | 入力画面 | GET | /todo/register-todo | TODO | TODOを登録する |  |
| [SCR-register-todo.confirm](screens/register-todo.md) | TODOを登録する（確認） | 確認画面 | POST | /todo/register-todo/confirm | TODO | TODOを登録する |  |
| [SCR-add-todo-comment](screens/add-todo-comment.md) | TODOにコメントを追加する | アクション画面 |  |  | TODO | TODOにコメントを追加する |  |
| [SCR-add-todo-comment.input](screens/add-todo-comment.md) | TODOにコメントを追加する（入力） | 入力画面 | GET | /todo/{id}/add-todo-comment | TODO | TODOにコメントを追加する |  |
| [SCR-add-todo-comment.confirm](screens/add-todo-comment.md) | TODOにコメントを追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-comment/confirm | TODO | TODOにコメントを追加する |  |
| [SCR-edit-todo-comment](screens/edit-todo-comment.md) | コメントを編集する | アクション画面 |  |  | TODO | コメントを編集する |  |
| [SCR-edit-todo-comment.input](screens/edit-todo-comment.md) | コメントを編集する（入力） | 入力画面 | GET | /todo/{id}/edit-todo-comment | TODO | コメントを編集する |  |
| [SCR-edit-todo-comment.confirm](screens/edit-todo-comment.md) | コメントを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo-comment/confirm | TODO | コメントを編集する |  |
| [SCR-delete-todo-comment](screens/delete-todo-comment.md) | コメントを削除する | アクション画面 |  |  | TODO | コメントを削除する |  |
| [SCR-delete-todo-comment.confirm](screens/delete-todo-comment.md) | コメントを削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-comment/confirm | TODO | コメントを削除する |  |
| [SCR-add-todo-task](screens/add-todo-task.md) | 作業項目を追加する | アクション画面 |  |  | TODO | 作業項目を追加する |  |
| [SCR-add-todo-task.input](screens/add-todo-task.md) | 作業項目を追加する（入力） | 入力画面 | GET | /todo/{id}/add-todo-task | TODO | 作業項目を追加する |  |
| [SCR-add-todo-task.confirm](screens/add-todo-task.md) | 作業項目を追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-task/confirm | TODO | 作業項目を追加する |  |
| [SCR-delete-todo-task](screens/delete-todo-task.md) | 作業項目を削除する | アクション画面 |  |  | TODO | 作業項目を削除する |  |
| [SCR-delete-todo-task.confirm](screens/delete-todo-task.md) | 作業項目を削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-task/confirm | TODO | 作業項目を削除する |  |
| [SCR-edit-todo](screens/edit-todo.md) | TODOを編集する | アクション画面 |  |  | TODO | TODOを編集する |  |
| [SCR-edit-todo.input](screens/edit-todo.md) | TODOを編集する（入力） | 入力画面 | GET | /todo/{id}/edit-todo | TODO | TODOを編集する |  |
| [SCR-edit-todo.confirm](screens/edit-todo.md) | TODOを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo/confirm | TODO | TODOを編集する |  |
| [SCR-start-todo](screens/start-todo.md) | TODOに着手する | アクション画面 |  |  | TODO | TODOに着手する |  |
| [SCR-start-todo.confirm](screens/start-todo.md) | TODOに着手する（確認） | 確認画面 | GET | /todo/{id}/start-todo/confirm | TODO | TODOに着手する |  |
| [SCR-suspend-todo](screens/suspend-todo.md) | TODOを中断する | アクション画面 |  |  | TODO | TODOを中断する |  |
| [SCR-suspend-todo.input](screens/suspend-todo.md) | TODOを中断する（入力） | 入力画面 | GET | /todo/{id}/suspend-todo | TODO | TODOを中断する |  |
| [SCR-suspend-todo.confirm](screens/suspend-todo.md) | TODOを中断する（確認） | 確認画面 | POST | /todo/{id}/suspend-todo/confirm | TODO | TODOを中断する |  |
| [SCR-resume-todo](screens/resume-todo.md) | TODOを再開する | アクション画面 |  |  | TODO | TODOを再開する |  |
| [SCR-resume-todo.input](screens/resume-todo.md) | TODOを再開する（入力） | 入力画面 | GET | /todo/{id}/resume-todo | TODO | TODOを再開する |  |
| [SCR-resume-todo.confirm](screens/resume-todo.md) | TODOを再開する（確認） | 確認画面 | POST | /todo/{id}/resume-todo/confirm | TODO | TODOを再開する |  |
| [SCR-complete-todo](screens/complete-todo.md) | TODOを完了する | アクション画面 |  |  | TODO | TODOを完了する |  |
| [SCR-complete-todo.input](screens/complete-todo.md) | TODOを完了する（入力） | 入力画面 | GET | /todo/{id}/complete-todo | TODO | TODOを完了する |  |
| [SCR-complete-todo.confirm](screens/complete-todo.md) | TODOを完了する（確認） | 確認画面 | POST | /todo/{id}/complete-todo/confirm | TODO | TODOを完了する |  |
| [SCR-cancel-todo](screens/cancel-todo.md) | TODOを中止する | アクション画面 |  |  | TODO | TODOを中止する |  |
| [SCR-cancel-todo.input](screens/cancel-todo.md) | TODOを中止する（入力） | 入力画面 | GET | /todo/{id}/cancel-todo | TODO | TODOを中止する |  |
| [SCR-cancel-todo.confirm](screens/cancel-todo.md) | TODOを中止する（確認） | 確認画面 | POST | /todo/{id}/cancel-todo/confirm | TODO | TODOを中止する |  |
| [SCR-add-tag](screens/add-tag.md) | タグを追加する | アクション画面 |  |  | タグ | タグを追加する |  |
| [SCR-add-tag.input](screens/add-tag.md) | タグを追加する（入力） | 入力画面 | GET | /tag/add-tag | タグ | タグを追加する |  |
| [SCR-add-tag.confirm](screens/add-tag.md) | タグを追加する（確認） | 確認画面 | POST | /tag/add-tag/confirm | タグ | タグを追加する |  |
| [SCR-todo-task.finish](screens/todo-task.finish.md) | 作業項目を済にする | アクション画面 |  |  | 作業項目 | 作業項目を済にする |  |
| [SCR-todo-task.finish.confirm](screens/todo-task.finish.md) | 作業項目を済にする（確認） | 確認画面 | GET | /todo-task/{id}/todo-task.finish/confirm | 作業項目 | 作業項目を済にする |  |
