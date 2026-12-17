<!-- 生成物（レポート basic-message-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】メッセージ定義一覧

エラーと通知のメッセージは、メッセージキーで参照します。生成元は、生成元の種類ごとに、データ制約・アクション・エンティティ・項目なら名称、前提条件ならキー、遷移元状態ならこのアクションを実行できる状態です。バリデーションメッセージはメッセージキーを持たず、アクション・入力パラメータ・チェック種別で決まります。

## プレースホルダ

- {id}: 対象エンティティの ID（登録するアクションは登録したレコードの ID。データ制約は、チェック対象のレコードの ID）
- {state}: 対象エンティティの現在の状態名
- {left}: データ制約の比較の左辺の値（画面の表示形式）
- {right}: データ制約の比較の右辺の値（画面の表示形式）
- {no}: 受付番号（ログとの照合用）

## エラーと通知のメッセージ

| ID | メッセージ種別 | メッセージキー | メッセージ | 生成元の種類 | 生成元 |
|---|---|---|---|---|---|
| MSG-start-todo.state | 状態エラー | start-todo.state | 「{id}」は「{state}」なので、「TODOに着手する」はできません（できるのは「未着手」のとき） | 遷移元状態 | 未着手 |
| MSG-suspend-todo.state | 状態エラー | suspend-todo.state | 「{id}」は「{state}」なので、「TODOを中断する」はできません（できるのは「対応中」のとき） | 遷移元状態 | 対応中 |
| MSG-resume-todo.state | 状態エラー | resume-todo.state | 「{id}」は「{state}」なので、「TODOを再開する」はできません（できるのは「中断」のとき） | 遷移元状態 | 中断 |
| MSG-complete-todo.state | 状態エラー | complete-todo.state | 「{id}」は「{state}」なので、「TODOを完了する」はできません（できるのは「対応中」のとき） | 遷移元状態 | 対応中 |
| MSG-cancel-todo.state | 状態エラー | cancel-todo.state | 「{id}」は「{state}」なので、「TODOを中止する」はできません（できるのは「未完了」のとき） | 遷移元状態 | 未着手, 対応中, 中断 |
| MSG-add-todo-comment.version-unchanged | 事前条件エラー | add-todo-comment.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-edit-todo-comment.version-unchanged | 事前条件エラー | edit-todo-comment.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-delete-todo-comment.version-unchanged | 事前条件エラー | delete-todo-comment.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-add-todo-task.active | 事前条件エラー | add-todo-task.active | {id} は完了か中止をしているので、作業項目を足せません | 前提条件 | active |
| MSG-add-todo-task.version-unchanged | 事前条件エラー | add-todo-task.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-delete-todo-task.active | 事前条件エラー | delete-todo-task.active | {id} は完了か中止をしているので、作業項目を消せません | 前提条件 | active |
| MSG-delete-todo-task.version-unchanged | 事前条件エラー | delete-todo-task.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-edit-todo.version-unchanged | 事前条件エラー | edit-todo.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-start-todo.version-unchanged | 事前条件エラー | start-todo.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-suspend-todo.version-unchanged | 事前条件エラー | suspend-todo.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-resume-todo.version-unchanged | 事前条件エラー | resume-todo.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-complete-todo.no-open-task | 事前条件エラー | complete-todo.no-open-task | {id} には済んでいない作業項目があります（済にしてから完了します） | 前提条件 | no-open-task |
| MSG-complete-todo.version-unchanged | 事前条件エラー | complete-todo.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-cancel-todo.version-unchanged | 事前条件エラー | cancel-todo.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-todo-task.finish.version-unchanged | 事前条件エラー | todo-task.finish.version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） | 前提条件 | version-unchanged |
| MSG-check.due-not-before-created | 制約違反 | check.due-not-before-created | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です | データ制約 | 期限は作成日以降であること |
| MSG-check.updated-not-before-created | 制約違反 | check.updated-not-before-created | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です | データ制約 | 更新日は作成日以降であること |
| MSG-check.completed-not-before-created | 制約違反 | check.completed-not-before-created | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です | データ制約 | 完了日は作成日以降であること |
| MSG-check.closed-has-completed-on | 制約違反 | check.closed-has-completed-on | 完了した TODO「{id}」に完了日がありません | データ制約 | 完了した TODO には完了日があること |
| MSG-check.closed-has-result | 制約違反 | check.closed-has-result | 完了した TODO「{id}」に結果がありません | データ制約 | 完了したTODOには結果を記録すること |
| MSG-check.unfinished-has-no-completed-on | 制約違反 | check.unfinished-has-no-completed-on | 完了していない TODO「{id}」に完了日が残っています | データ制約 | 完了以外のTODOには完了日を残さないこと |
| MSG-check.resume-not-before-suspend | 制約違反 | check.resume-not-before-suspend | 再開予定日（{left}）は、中断した日（{right}）より前にできません | データ制約 | 再開予定日は中断した日以降であること |
| MSG-check.follows-not-self | 制約違反 | check.follows-not-self | TODO「{id}」の元のTODOに、自分自身は選べません | データ制約 | 元のTODOは自分以外であること |
| MSG-check.closed-has-no-open-task | 制約違反 | check.closed-has-no-open-task | 完了したTODO「{id}」に、済んでいない作業項目があります | データ制約 | 完了したTODOには、済んでいない作業項目が無いこと |
| MSG-check.follow-up-of.acyclic | 制約違反 | check.follow-up-of.acyclic | 「元のTODO」をたどると、自分（{id}）に戻ります（循環はできません） | データ制約 | 「元のTODO」をたどって、元の要素に戻らないこと（循環しない） |
| MSG-add-category.done | 完了通知 | add-category.done | カテゴリを追加しました（{id}） | アクション | カテゴリを追加する |
| MSG-register-todo.done | 完了通知 | register-todo.done | TODOを登録しました（{id}） | アクション | TODOを登録する |
| MSG-add-todo-comment.done | 完了通知 | add-todo-comment.done | TODOにコメントを追加しました（{id}） | アクション | TODOにコメントを追加する |
| MSG-edit-todo-comment.done | 完了通知 | edit-todo-comment.done | コメントを編集しました（{id}） | アクション | コメントを編集する |
| MSG-delete-todo-comment.done | 完了通知 | delete-todo-comment.done | コメントを削除しました（{id}） | アクション | コメントを削除する |
| MSG-add-todo-task.done | 完了通知 | add-todo-task.done | 作業項目を追加しました（{id}） | アクション | 作業項目を追加する |
| MSG-delete-todo-task.done | 完了通知 | delete-todo-task.done | 作業項目を削除しました（{id}） | アクション | 作業項目を削除する |
| MSG-edit-todo.done | 完了通知 | edit-todo.done | TODOを編集しました（{id}） | アクション | TODOを編集する |
| MSG-start-todo.done | 完了通知 | start-todo.done | TODOに着手しました（{id}） | アクション | TODOに着手する |
| MSG-suspend-todo.done | 完了通知 | suspend-todo.done | TODOを中断しました（{id}） | アクション | TODOを中断する |
| MSG-resume-todo.done | 完了通知 | resume-todo.done | TODOを再開しました（{id}） | アクション | TODOを再開する |
| MSG-complete-todo.done | 完了通知 | complete-todo.done | TODOを完了しました（{id}） | アクション | TODOを完了する |
| MSG-cancel-todo.done | 完了通知 | cancel-todo.done | TODOを中止しました（{id}） | アクション | TODOを中止する |
| MSG-add-tag.done | 完了通知 | add-tag.done | タグを追加しました（{id}） | アクション | タグを追加する |
| MSG-todo-task.finish.done | 完了通知 | todo-task.finish.done | 作業項目を済にしました（{id}） | アクション | 作業項目を済にする |
| MSG-list.empty.todo | 検索結果 0 件 | list.empty.todo | 該当するTODOはありません | エンティティ | TODO |
| MSG-list.empty.category | 検索結果 0 件 | list.empty.category | 該当するカテゴリはありません | エンティティ | カテゴリ |
| MSG-list.empty.tag | 検索結果 0 件 | list.empty.tag | 該当するタグはありません | エンティティ | タグ |
| MSG-error.notFound.todo | 対象データなし | error.notFound.todo | TODO「{id}」は見つかりません | エンティティ | TODO |
| MSG-error.notFound.category | 対象データなし | error.notFound.category | カテゴリ「{id}」は見つかりません | エンティティ | カテゴリ |
| MSG-error.notFound.tag | 対象データなし | error.notFound.tag | タグ「{id}」は見つかりません | エンティティ | タグ |
| MSG-error.notFound.todo-task | 対象データなし | error.notFound.todo-task | 作業項目「{id}」は見つかりません | エンティティ | 作業項目 |
| MSG-error.notFound.todo.comments | 対象データなし | error.notFound.todo.comments | TODO「{id}」のコメント一覧に、指定した行はありません | 項目 | コメント一覧 |
| MSG-error.notFound.todo.tasks | 対象データなし | error.notFound.todo.tasks | TODO「{id}」の作業項目に、指定した行はありません | 項目 | 作業項目 |
| MSG-error.token | 二重送信・タイムアウト | error.token | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |  |  |
| MSG-error.unexpected | 想定外エラー | error.unexpected | 処理できませんでした。時間をおいてやり直してください（受付番号 {no}） |  |  |

## バリデーションメッセージ

| ID | アクション | 入力パラメータ | チェック種別 | メッセージ |
|---|---|---|---|---|
| MSG-input.add-category.name.required | カテゴリを追加する | カテゴリ名 | 必須チェック | カテゴリ名を入力してください |
| MSG-input.add-category.name.length | カテゴリを追加する | カテゴリ名 | 桁数チェック | カテゴリ名は100文字以内で入力してください |
| MSG-input.add-category.name.pattern | カテゴリを追加する | カテゴリ名 | 形式チェック | カテゴリ名の書き方が正しくありません |
| MSG-input.register-todo.title.required | TODOを登録する | タイトル | 必須チェック | タイトルを入力してください |
| MSG-input.register-todo.title.length | TODOを登録する | タイトル | 桁数チェック | タイトルは100文字以内で入力してください |
| MSG-input.register-todo.title.pattern | TODOを登録する | タイトル | 形式チェック | タイトルの書き方が正しくありません |
| MSG-input.register-todo.summary.required | TODOを登録する | 概要 | 必須チェック | 概要を入力してください |
| MSG-input.register-todo.summary.length | TODOを登録する | 概要 | 桁数チェック | 概要は100文字以内で入力してください |
| MSG-input.register-todo.summary.pattern | TODOを登録する | 概要 | 形式チェック | 概要の書き方が正しくありません |
| MSG-input.register-todo.tags.unique | TODOを登録する | タグ | 重複チェック | タグに同じものを 2 回選べません |
| MSG-input.register-todo.due.date | TODOを登録する | 期限 | 日付形式チェック | 期限は年月日で入力してください |
| MSG-input.add-todo-comment.date.required | TODOにコメントを追加する | 記録日 | 必須チェック | 記録日を入力してください |
| MSG-input.add-todo-comment.date.date | TODOにコメントを追加する | 記録日 | 日付形式チェック | 記録日は年月日で入力してください |
| MSG-input.add-todo-comment.body.required | TODOにコメントを追加する | コメント本文 | 必須チェック | コメント本文を入力してください |
| MSG-input.add-todo-comment.body.length | TODOにコメントを追加する | コメント本文 | 桁数チェック | コメント本文は1文字以上で入力してください |
| MSG-input.add-todo-comment.version.required | TODOにコメントを追加する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.edit-todo-comment.row.required | コメントを編集する | コメントの番号 | 必須チェック | コメントの番号を入力してください |
| MSG-input.edit-todo-comment.date.date | コメントを編集する | 記録日 | 日付形式チェック | 記録日は年月日で入力してください |
| MSG-input.edit-todo-comment.body.length | コメントを編集する | コメント本文 | 桁数チェック | コメント本文は1文字以上で入力してください |
| MSG-input.edit-todo-comment.version.required | コメントを編集する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.delete-todo-comment.row.required | コメントを削除する | コメントの番号 | 必須チェック | コメントの番号を入力してください |
| MSG-input.delete-todo-comment.version.required | コメントを削除する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.add-todo-task.title.required | 作業項目を追加する | 作業 | 必須チェック | 作業を入力してください |
| MSG-input.add-todo-task.title.length | 作業項目を追加する | 作業 | 桁数チェック | 作業は100文字以内で入力してください |
| MSG-input.add-todo-task.title.pattern | 作業項目を追加する | 作業 | 形式チェック | 作業の書き方が正しくありません |
| MSG-input.add-todo-task.version.required | 作業項目を追加する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.delete-todo-task.row.required | 作業項目を削除する | 作業項目の番号 | 必須チェック | 作業項目の番号を入力してください |
| MSG-input.delete-todo-task.version.required | 作業項目を削除する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.edit-todo.title.length | TODOを編集する | タイトル | 桁数チェック | タイトルは100文字以内で入力してください |
| MSG-input.edit-todo.title.pattern | TODOを編集する | タイトル | 形式チェック | タイトルの書き方が正しくありません |
| MSG-input.edit-todo.summary.length | TODOを編集する | 概要 | 桁数チェック | 概要は100文字以内で入力してください |
| MSG-input.edit-todo.summary.pattern | TODOを編集する | 概要 | 形式チェック | 概要の書き方が正しくありません |
| MSG-input.edit-todo.tags.unique | TODOを編集する | タグ | 重複チェック | タグに同じものを 2 回選べません |
| MSG-input.edit-todo.created_on.date | TODOを編集する | 作成日 | 日付形式チェック | 作成日は年月日で入力してください |
| MSG-input.edit-todo.due_on.date | TODOを編集する | 期限 | 日付形式チェック | 期限は年月日で入力してください |
| MSG-input.edit-todo.version.required | TODOを編集する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.start-todo.version.required | TODOに着手する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.suspend-todo.date.required | TODOを中断する | 中断日 | 必須チェック | 中断日を入力してください |
| MSG-input.suspend-todo.date.date | TODOを中断する | 中断日 | 日付形式チェック | 中断日は年月日で入力してください |
| MSG-input.suspend-todo.reason.required | TODOを中断する | 中断理由 | 必須チェック | 中断理由を入力してください |
| MSG-input.suspend-todo.reason.length | TODOを中断する | 中断理由 | 桁数チェック | 中断理由は1文字以上で入力してください |
| MSG-input.suspend-todo.resume_on.date | TODOを中断する | 再開予定日 | 日付形式チェック | 再開予定日は年月日で入力してください |
| MSG-input.suspend-todo.version.required | TODOを中断する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.resume-todo.date.required | TODOを再開する | 再開日 | 必須チェック | 再開日を入力してください |
| MSG-input.resume-todo.date.date | TODOを再開する | 再開日 | 日付形式チェック | 再開日は年月日で入力してください |
| MSG-input.resume-todo.version.required | TODOを再開する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.complete-todo.date.required | TODOを完了する | 完了日 | 必須チェック | 完了日を入力してください |
| MSG-input.complete-todo.date.date | TODOを完了する | 完了日 | 日付形式チェック | 完了日は年月日で入力してください |
| MSG-input.complete-todo.result.required | TODOを完了する | 完了結果 | 必須チェック | 完了結果を入力してください |
| MSG-input.complete-todo.result.length | TODOを完了する | 完了結果 | 桁数チェック | 完了結果は1文字以上で入力してください |
| MSG-input.complete-todo.version.required | TODOを完了する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.cancel-todo.reason.required | TODOを中止する | 中止理由 | 必須チェック | 中止理由を入力してください |
| MSG-input.cancel-todo.reason.length | TODOを中止する | 中止理由 | 桁数チェック | 中止理由は1文字以上で入力してください |
| MSG-input.cancel-todo.version.required | TODOを中止する | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
| MSG-input.add-tag.name.required | タグを追加する | タグ名 | 必須チェック | タグ名を入力してください |
| MSG-input.add-tag.name.length | タグを追加する | タグ名 | 桁数チェック | タグ名は100文字以内で入力してください |
| MSG-input.add-tag.name.pattern | タグを追加する | タグ名 | 形式チェック | タグ名の書き方が正しくありません |
| MSG-input.todo-task.finish.version.required | 作業項目を済にする | 版 | 必須チェック | 版を受け取れませんでした。画面を開き直してから、もう一度操作してください |
