<!-- 生成物（レポート basic-action-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義一覧

## アクション一覧

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| [ACT-add-category](actions/add-category.md) | カテゴリを追加する | TODO | カテゴリ |  |  | カテゴリ名 | カテゴリを追加する | TODOを分類するカテゴリを作ります。IDは一覧の追加規則で自動採番します。 |
| [ACT-register-todo](actions/register-todo.md) | TODOを登録する | TODO | TODO | 初期状態 | 未着手 | タイトル, 概要, カテゴリ, タグ, 元のTODO, 期限, 詳細 | TODOを登録する | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |
| [ACT-add-todo-comment](actions/add-todo-comment.md) | TODOにコメントを追加する | TODO | TODO |  |  | 記録日, コメント本文, 版 | TODOにコメントを追加する | TODOの個票へ、状態に関係なく日付と本文を記録します。 |
| [ACT-edit-todo-comment](actions/edit-todo-comment.md) | コメントを編集する | TODO | TODO |  |  | コメントの番号, 記録日, コメント本文, 版 | コメントを編集する | TODOの個票のコメント 1 件の、記録日と本文を直します。変更した項目だけを更新します。 |
| [ACT-delete-todo-comment](actions/delete-todo-comment.md) | コメントを削除する | TODO | TODO |  |  | コメントの番号, 版 | コメントを削除する | TODOの個票のコメント 1 件を消します。ほかのコメントは変えません。 |
| [ACT-add-todo-task](actions/add-todo-task.md) | 作業項目を追加する | TODO | TODO |  |  | 作業, 版 | 作業項目を追加する | 未完了のTODOに、作業項目を足します。番号はTODOの番号に続けて自動で振ります（TODO-004-S04 など）。済にするのは、個票の作業項目の行の「⋯」の「作業項目を済にする」です。 |
| [ACT-delete-todo-task](actions/delete-todo-task.md) | 作業項目を削除する | TODO | TODO |  |  | 作業項目の番号, 版 | 作業項目を削除する | 未完了のTODOの作業項目 1 件を消します。ほかの作業項目は変えません（残った作業項目の番号は振り直しません）。 |
| [ACT-edit-todo](actions/edit-todo.md) | TODOを編集する | TODO | TODO |  |  | タイトル, 概要, カテゴリ, タグ, 作成日, 期限, 詳細, 結果・中止理由, 値を消す, 版 | TODOを編集する | 現在値を表示し、変更した項目だけを更新します。状態と完了日は変えません（着手・完了・再開・中止の操作で変えます）。空文字への変更と消去は別で、消去は「値を消す」で指定します。 |
| [ACT-start-todo](actions/start-todo.md) | TODOに着手する | TODO | TODO | 未着手 | 対応中 | 版 | TODOに着手する | 未着手の作業を対応中にします。追加の入力はありません。 |
| [ACT-suspend-todo](actions/suspend-todo.md) | TODOを中断する | TODO | TODO | 対応中 | 中断 | 中断日, 中断理由, 再開予定日, 版 | TODOを中断する | 対応中の作業を一時止めます。理由と再開予定日を状態の履歴に残します。完了や中止と違い、再開できます。 |
| [ACT-resume-todo](actions/resume-todo.md) | TODOを再開する | TODO | TODO | 中断 | 対応中 | 再開日, メモ, 版 | TODOを再開する | 中断した作業を対応中に戻します。 |
| [ACT-complete-todo](actions/complete-todo.md) | TODOを完了する | TODO | TODO | 対応中 | 完了 | 完了日, 完了結果, 版 | TODOを完了する | 対応中の作業を完了にし、完了日と成果を記録します。済んでいない作業項目があるうちは完了できません。完了したTODOは戻せません（追加の作業は、元のTODOを選んで新しく登録します）。 |
| [ACT-cancel-todo](actions/cancel-todo.md) | TODOを中止する | TODO | TODO | 未着手, 対応中, 中断 | 中止 | 中止理由, 版 | TODOを中止する | 未着手・対応中・中断の作業を中止し、理由を結果欄と状態の履歴に残します。 |
| [ACT-add-tag](actions/add-tag.md) | タグを追加する | TODO | タグ |  |  | タグ名 | タグを追加する | TODOに付けるタグを作ります。IDは一覧の追加規則で自動採番します。 |
| [ACT-todo-task.finish](actions/todo-task.finish.md) | 作業項目を済にする | TODO | 作業項目 |  |  | 版 | 作業項目を済にする |  |
