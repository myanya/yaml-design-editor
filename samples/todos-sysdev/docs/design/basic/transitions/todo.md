<!-- 生成物（レポート basic-transition-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面遷移定義書: TODO

[【基本設計】画面遷移定義一覧](../transitions.md) ／ 設計項目ID `DOM-todo`

## 概要

| ID | 名称 | 画面の数 | 画面遷移の数 | 説明 |
|---|---|---|---|---|
| DOM-todo | TODO | 19 | 77 | やることを登録し、着手・中断・完了・中止で進み具合を追う。分類のカテゴリとタグ、やることを分けた作業項目も、ここで扱う |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-todo-dashboard.overdue.link | TODOダッシュボード | 行リンク | 期限超過 | TODO詳細 |  |
| NAV-todo-dashboard.all.link | TODOダッシュボード | 行リンク | すべてのTODO | TODO詳細 |  |
| NAV-todo-dashboard.categories.cell | TODOダッシュボード | セルリンク | カテゴリ別の状況 | TODOダッシュボード |  |
| NAV-todo-dashboard.tags.cell | TODOダッシュボード | セルリンク | タグ別の状況 | TODOダッシュボード |  |
| NAV-todo-dashboard.categories-master.link | TODOダッシュボード | 行リンク | カテゴリ一覧 | カテゴリ詳細 |  |
| NAV-todo-dashboard.tags-master.link | TODOダッシュボード | 行リンク | タグ一覧 | タグ詳細 |  |
| NAV-todo-dashboard.register-todo | TODOダッシュボード | ボタン | TODOを登録する | TODOを登録する（入力） |  |
| NAV-todo-dashboard.add-category | TODOダッシュボード | ボタン | カテゴリを追加する | カテゴリを追加する（入力） |  |
| NAV-todo-dashboard.add-tag | TODOダッシュボード | ボタン | タグを追加する | タグを追加する（入力） |  |
| NAV-todo-dashboard.overdue.add-todo-comment | TODOダッシュボード | 行ボタン | TODOにコメントを追加する | TODOにコメントを追加する（入力） |  |
| NAV-todo-dashboard.overdue.add-todo-task | TODOダッシュボード | 行ボタン | 作業項目を追加する | 作業項目を追加する（入力） |  |
| NAV-todo-dashboard.overdue.edit-todo | TODOダッシュボード | 行ボタン | TODOを編集する | TODOを編集する（入力） |  |
| NAV-todo-dashboard.overdue.start-todo | TODOダッシュボード | 行ボタン | TODOに着手する | TODOに着手する（確認） |  |
| NAV-todo-dashboard.overdue.suspend-todo | TODOダッシュボード | 行ボタン | TODOを中断する | TODOを中断する（入力） |  |
| NAV-todo-dashboard.overdue.resume-todo | TODOダッシュボード | 行ボタン | TODOを再開する | TODOを再開する（入力） |  |
| NAV-todo-dashboard.overdue.complete-todo | TODOダッシュボード | 行ボタン | TODOを完了する | TODOを完了する（入力） |  |
| NAV-todo-dashboard.overdue.cancel-todo | TODOダッシュボード | 行ボタン | TODOを中止する | TODOを中止する（入力） |  |
| NAV-todo-dashboard.all.add-todo-comment | TODOダッシュボード | 行ボタン | TODOにコメントを追加する | TODOにコメントを追加する（入力） |  |
| NAV-todo-dashboard.all.add-todo-task | TODOダッシュボード | 行ボタン | 作業項目を追加する | 作業項目を追加する（入力） |  |
| NAV-todo-dashboard.all.edit-todo | TODOダッシュボード | 行ボタン | TODOを編集する | TODOを編集する（入力） |  |
| NAV-todo-dashboard.all.start-todo | TODOダッシュボード | 行ボタン | TODOに着手する | TODOに着手する（確認） |  |
| NAV-todo-dashboard.all.suspend-todo | TODOダッシュボード | 行ボタン | TODOを中断する | TODOを中断する（入力） |  |
| NAV-todo-dashboard.all.resume-todo | TODOダッシュボード | 行ボタン | TODOを再開する | TODOを再開する（入力） |  |
| NAV-todo-dashboard.all.complete-todo | TODOダッシュボード | 行ボタン | TODOを完了する | TODOを完了する（入力） |  |
| NAV-todo-dashboard.all.cancel-todo | TODOダッシュボード | 行ボタン | TODOを中止する | TODOを中止する（入力） |  |
| NAV-todo.category.link | TODO詳細 | 項目リンク | カテゴリ | カテゴリ詳細 |  |
| NAV-todo.tags.link | TODO詳細 | 項目リンク | タグ | タグ詳細 |  |
| NAV-todo.follows.link | TODO詳細 | 項目リンク | 元のTODO | TODO詳細 |  |
| NAV-todo.add-todo-comment | TODO詳細 | ボタン | TODOにコメントを追加する | TODOにコメントを追加する（入力） |  |
| NAV-todo.add-todo-task | TODO詳細 | ボタン | 作業項目を追加する | 作業項目を追加する（入力） |  |
| NAV-todo.edit-todo | TODO詳細 | ボタン | TODOを編集する | TODOを編集する（入力） |  |
| NAV-todo.start-todo | TODO詳細 | ボタン | TODOに着手する | TODOに着手する（確認） |  |
| NAV-todo.suspend-todo | TODO詳細 | ボタン | TODOを中断する | TODOを中断する（入力） |  |
| NAV-todo.resume-todo | TODO詳細 | ボタン | TODOを再開する | TODOを再開する（入力） |  |
| NAV-todo.complete-todo | TODO詳細 | ボタン | TODOを完了する | TODOを完了する（入力） |  |
| NAV-todo.cancel-todo | TODO詳細 | ボタン | TODOを中止する | TODOを中止する（入力） |  |
| NAV-todo.comments.edit-todo-comment | TODO詳細 | 行ボタン | コメントを編集する | コメントを編集する（入力） |  |
| NAV-todo.comments.delete-todo-comment | TODO詳細 | 行ボタン | コメントを削除する | コメントを削除する（確認） |  |
| NAV-todo.tasks.todo-task.finish | TODO詳細 | 行ボタン | 作業項目を済にする | 作業項目を済にする（確認） |  |
| NAV-todo.tasks.delete-todo-task | TODO詳細 | 行ボタン | 作業項目を削除する | 作業項目を削除する（確認） |  |
| NAV-add-category.input.submit | カテゴリを追加する（入力） | 送信 |  | カテゴリを追加する（確認） |  |
| NAV-add-category.confirm.back | カテゴリを追加する（確認） | 戻る |  | カテゴリを追加する（入力） |  |
| NAV-add-category.confirm.execute | カテゴリを追加する（確認） | 確定 |  | 遷移元画面 | カテゴリを追加しました（{id}） |
| NAV-register-todo.input.submit | TODOを登録する（入力） | 送信 |  | TODOを登録する（確認） |  |
| NAV-register-todo.confirm.back | TODOを登録する（確認） | 戻る |  | TODOを登録する（入力） |  |
| NAV-register-todo.confirm.execute | TODOを登録する（確認） | 確定 |  | 遷移元画面 | TODOを登録しました（{id}） |
| NAV-add-todo-comment.input.submit | TODOにコメントを追加する（入力） | 送信 |  | TODOにコメントを追加する（確認） |  |
| NAV-add-todo-comment.confirm.back | TODOにコメントを追加する（確認） | 戻る |  | TODOにコメントを追加する（入力） |  |
| NAV-add-todo-comment.confirm.execute | TODOにコメントを追加する（確認） | 確定 |  | 遷移元画面 | TODOにコメントを追加しました（{id}） |
| NAV-edit-todo-comment.input.submit | コメントを編集する（入力） | 送信 |  | コメントを編集する（確認） |  |
| NAV-edit-todo-comment.confirm.back | コメントを編集する（確認） | 戻る |  | コメントを編集する（入力） |  |
| NAV-edit-todo-comment.confirm.execute | コメントを編集する（確認） | 確定 |  | 遷移元画面 | コメントを編集しました（{id}） |
| NAV-delete-todo-comment.confirm.execute | コメントを削除する（確認） | 確定 |  | 遷移元画面 | コメントを削除しました（{id}） |
| NAV-add-todo-task.input.submit | 作業項目を追加する（入力） | 送信 |  | 作業項目を追加する（確認） |  |
| NAV-add-todo-task.confirm.back | 作業項目を追加する（確認） | 戻る |  | 作業項目を追加する（入力） |  |
| NAV-add-todo-task.confirm.execute | 作業項目を追加する（確認） | 確定 |  | 遷移元画面 | 作業項目を追加しました（{id}） |
| NAV-delete-todo-task.confirm.execute | 作業項目を削除する（確認） | 確定 |  | 遷移元画面 | 作業項目を削除しました（{id}） |
| NAV-edit-todo.input.submit | TODOを編集する（入力） | 送信 |  | TODOを編集する（確認） |  |
| NAV-edit-todo.confirm.back | TODOを編集する（確認） | 戻る |  | TODOを編集する（入力） |  |
| NAV-edit-todo.confirm.execute | TODOを編集する（確認） | 確定 |  | 遷移元画面 | TODOを編集しました（{id}） |
| NAV-start-todo.confirm.execute | TODOに着手する（確認） | 確定 |  | 遷移元画面 | TODOに着手しました（{id}） |
| NAV-suspend-todo.input.submit | TODOを中断する（入力） | 送信 |  | TODOを中断する（確認） |  |
| NAV-suspend-todo.confirm.back | TODOを中断する（確認） | 戻る |  | TODOを中断する（入力） |  |
| NAV-suspend-todo.confirm.execute | TODOを中断する（確認） | 確定 |  | 遷移元画面 | TODOを中断しました（{id}） |
| NAV-resume-todo.input.submit | TODOを再開する（入力） | 送信 |  | TODOを再開する（確認） |  |
| NAV-resume-todo.confirm.back | TODOを再開する（確認） | 戻る |  | TODOを再開する（入力） |  |
| NAV-resume-todo.confirm.execute | TODOを再開する（確認） | 確定 |  | 遷移元画面 | TODOを再開しました（{id}） |
| NAV-complete-todo.input.submit | TODOを完了する（入力） | 送信 |  | TODOを完了する（確認） |  |
| NAV-complete-todo.confirm.back | TODOを完了する（確認） | 戻る |  | TODOを完了する（入力） |  |
| NAV-complete-todo.confirm.execute | TODOを完了する（確認） | 確定 |  | 遷移元画面 | TODOを完了しました（{id}） |
| NAV-cancel-todo.input.submit | TODOを中止する（入力） | 送信 |  | TODOを中止する（確認） |  |
| NAV-cancel-todo.confirm.back | TODOを中止する（確認） | 戻る |  | TODOを中止する（入力） |  |
| NAV-cancel-todo.confirm.execute | TODOを中止する（確認） | 確定 |  | 遷移元画面 | TODOを中止しました（{id}） |
| NAV-add-tag.input.submit | タグを追加する（入力） | 送信 |  | タグを追加する（確認） |  |
| NAV-add-tag.confirm.back | タグを追加する（確認） | 戻る |  | タグを追加する（入力） |  |
| NAV-add-tag.confirm.execute | タグを追加する（確認） | 確定 |  | 遷移元画面 | タグを追加しました（{id}） |
| NAV-todo-task.finish.confirm.execute | 作業項目を済にする（確認） | 確定 |  | 遷移元画面 | 作業項目を済にしました（{id}） |
