<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 更新日は作成日以降であること

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-updated-not-before-created`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO | 単一エンティティ | エラー | 各 TODO |  | 更新日 ≥ 作成日 | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-add-todo-comment | TODOにコメントを追加する | TODO | TODOの個票へ、状態に関係なく日付と本文を記録します。 |
| ACT-add-todo-task | 作業項目を追加する | TODO | 未完了のTODOに、作業項目を足します。番号はTODOの番号に続けて自動で振ります（TODO-004-S04 など）。済にするのは、個票の作業項目の行の「⋯」の「作業項目を済にする」です。 |
| ACT-cancel-todo | TODOを中止する | TODO | 未着手・対応中・中断の作業を中止し、理由を結果欄と状態の履歴に残します。 |
| ACT-complete-todo | TODOを完了する | TODO | 対応中の作業を完了にし、完了日と成果を記録します。済んでいない作業項目があるうちは完了できません。完了したTODOは戻せません（追加の作業は、元のTODOを選んで新しく登録します）。 |
| ACT-delete-todo-comment | コメントを削除する | TODO | TODOの個票のコメント 1 件を消します。ほかのコメントは変えません。 |
| ACT-delete-todo-task | 作業項目を削除する | TODO | 未完了のTODOの作業項目 1 件を消します。ほかの作業項目は変えません（残った作業項目の番号は振り直しません）。 |
| ACT-edit-todo-comment | コメントを編集する | TODO | TODOの個票のコメント 1 件の、記録日と本文を直します。変更した項目だけを更新します。 |
| ACT-edit-todo | TODOを編集する | TODO | 現在値を表示し、変更した項目だけを更新します。状態と完了日は変えません（着手・完了・再開・中止の操作で変えます）。空文字への変更と消去は別で、消去は「値を消す」で指定します。 |
| ACT-register-todo | TODOを登録する | TODO | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |
| ACT-resume-todo | TODOを再開する | TODO | 中断した作業を対応中に戻します。 |
| ACT-start-todo | TODOに着手する | TODO | 未着手の作業を対応中にします。追加の入力はありません。 |
| ACT-suspend-todo | TODOを中断する | TODO | 対応中の作業を一時止めます。理由と再開予定日を状態の履歴に残します。完了や中止と違い、再開できます。 |
| ACT-todo-task.finish | 作業項目を済にする | 作業項目 |  |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-add-todo-comment.check.updated-not-before-created | TODOにコメントを追加する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-add-todo-task.check.updated-not-before-created | 作業項目を追加する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-cancel-todo.check.updated-not-before-created | TODOを中止する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-complete-todo.check.updated-not-before-created | TODOを完了する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-delete-todo-comment.check.updated-not-before-created | コメントを削除する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-delete-todo-task.check.updated-not-before-created | 作業項目を削除する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo-comment.check.updated-not-before-created | コメントを編集する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.check.updated-not-before-created | TODOを編集する | 入力値が原因の制約違反 | 作成日 | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-register-todo.check.updated-not-before-created | TODOを登録する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-resume-todo.check.updated-not-before-created | TODOを再開する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-start-todo.check.updated-not-before-created | TODOに着手する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-suspend-todo.check.updated-not-before-created | TODOを中断する | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-todo-task.finish.check.updated-not-before-created | 作業項目を済にする | 制約違反 |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
