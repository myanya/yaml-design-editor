<!-- 生成物（レポート basic-error-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エラー定義一覧

エラーケースの原因は、原因の種類ごとに、データ制約・エンティティ・項目・画面なら名称、前提条件ならキー、遷移元状態ならこのアクションを実行できる状態です。1 つのアクションのエラーケースは、アクション定義書にもあります。

## エラー種別

| ID | エラー種別 | 発生タイミング | 表示場所 |
|---|---|---|---|
| ERK-input | 入力エラー | 入力画面の送信時（入力チェック） | 入力画面（項目横のエラーメッセージとエラーサマリ） |
| ERK-input-rule | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ |
| ERK-state | 状態エラー | 確定時 | 確認画面のエラーメッセージ |
| ERK-precondition | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ |
| ERK-rule | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ |
| ERK-empty | 検索結果 0 件（正常） | 一覧画面の表示時 | 一覧画面（表の代わりに 0 件のメッセージ） |
| ERK-not-found | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 |
| ERK-token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 |
| ERK-unexpected | 想定外エラー | 随時 | エラー画面（受付番号だけを表示し、詳細は表示しない） |

## エラーケース

| ID | アクション | エラー種別 | 原因の種類 | 原因 | エラー表示項目 | メッセージ |
|---|---|---|---|---|---|---|
| ERR-add-category.token | カテゴリを追加する | 二重送信・タイムアウト | 画面 | カテゴリを追加する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-add-tag.token | タグを追加する | 二重送信・タイムアウト | 画面 | タグを追加する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-add-todo-comment.check.updated-not-before-created | TODOにコメントを追加する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-add-todo-comment.not-found | TODOにコメントを追加する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-add-todo-comment.token | TODOにコメントを追加する | 二重送信・タイムアウト | 画面 | TODOにコメントを追加する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-add-todo-comment.version-unchanged | TODOにコメントを追加する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-add-todo-task.active | 作業項目を追加する | 事前条件エラー | 前提条件 | active |  | {id} は完了か中止をしているので、作業項目を足せません |
| ERR-add-todo-task.check.closed-has-no-open-task | 作業項目を追加する | 制約違反 | データ制約 | 完了したTODOには、済んでいない作業項目が無いこと |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-add-todo-task.check.updated-not-before-created | 作業項目を追加する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-add-todo-task.not-found | 作業項目を追加する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-add-todo-task.token | 作業項目を追加する | 二重送信・タイムアウト | 画面 | 作業項目を追加する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-add-todo-task.version-unchanged | 作業項目を追加する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-cancel-todo.check.unfinished-has-no-completed-on | TODOを中止する | 制約違反 | データ制約 | 完了以外のTODOには完了日を残さないこと |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-cancel-todo.check.updated-not-before-created | TODOを中止する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-cancel-todo.not-found | TODOを中止する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-cancel-todo.state | TODOを中止する | 状態エラー | 遷移元状態 | 未着手, 対応中, 中断 |  | 「{id}」は「{state}」なので、「TODOを中止する」はできません（できるのは「未完了」のとき） |
| ERR-cancel-todo.token | TODOを中止する | 二重送信・タイムアウト | 画面 | TODOを中止する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-cancel-todo.version-unchanged | TODOを中止する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-complete-todo.check.closed-has-completed-on | TODOを完了する | 入力値が原因の制約違反 | データ制約 | 完了した TODO には完了日があること | 完了日 | 完了した TODO「{id}」に完了日がありません |
| ERR-complete-todo.check.closed-has-no-open-task | TODOを完了する | 制約違反 | データ制約 | 完了したTODOには、済んでいない作業項目が無いこと |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-complete-todo.check.closed-has-result | TODOを完了する | 入力値が原因の制約違反 | データ制約 | 完了したTODOには結果を記録すること | 完了結果 | 完了した TODO「{id}」に結果がありません |
| ERR-complete-todo.check.completed-not-before-created | TODOを完了する | 入力値が原因の制約違反 | データ制約 | 完了日は作成日以降であること | 完了日 | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| ERR-complete-todo.check.updated-not-before-created | TODOを完了する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-complete-todo.no-open-task | TODOを完了する | 事前条件エラー | 前提条件 | no-open-task |  | {id} には済んでいない作業項目があります（済にしてから完了します） |
| ERR-complete-todo.not-found | TODOを完了する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-complete-todo.state | TODOを完了する | 状態エラー | 遷移元状態 | 対応中 |  | 「{id}」は「{state}」なので、「TODOを完了する」はできません（できるのは「対応中」のとき） |
| ERR-complete-todo.token | TODOを完了する | 二重送信・タイムアウト | 画面 | TODOを完了する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-complete-todo.version-unchanged | TODOを完了する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-delete-todo-comment.check.updated-not-before-created | コメントを削除する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-delete-todo-comment.not-found | コメントを削除する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-delete-todo-comment.row.comments | コメントを削除する | 対象データなし（ID 指定） | 項目 | コメント一覧 |  | TODO「{id}」のコメント一覧に、指定した行はありません |
| ERR-delete-todo-comment.token | コメントを削除する | 二重送信・タイムアウト | 画面 | コメントを削除する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-delete-todo-comment.version-unchanged | コメントを削除する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-delete-todo-task.active | 作業項目を削除する | 事前条件エラー | 前提条件 | active |  | {id} は完了か中止をしているので、作業項目を消せません |
| ERR-delete-todo-task.check.closed-has-no-open-task | 作業項目を削除する | 制約違反 | データ制約 | 完了したTODOには、済んでいない作業項目が無いこと |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-delete-todo-task.check.updated-not-before-created | 作業項目を削除する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-delete-todo-task.not-found | 作業項目を削除する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-delete-todo-task.row.tasks | 作業項目を削除する | 対象データなし（ID 指定） | 項目 | 作業項目 |  | TODO「{id}」の作業項目に、指定した行はありません |
| ERR-delete-todo-task.token | 作業項目を削除する | 二重送信・タイムアウト | 画面 | 作業項目を削除する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-delete-todo-task.version-unchanged | 作業項目を削除する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-edit-todo-comment.check.updated-not-before-created | コメントを編集する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo-comment.not-found | コメントを編集する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-edit-todo-comment.row.comments | コメントを編集する | 対象データなし（ID 指定） | 項目 | コメント一覧 |  | TODO「{id}」のコメント一覧に、指定した行はありません |
| ERR-edit-todo-comment.token | コメントを編集する | 二重送信・タイムアウト | 画面 | コメントを編集する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-edit-todo-comment.version-unchanged | コメントを編集する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-edit-todo.check.closed-has-result | TODOを編集する | 入力値が原因の制約違反 | データ制約 | 完了したTODOには結果を記録すること | 結果・中止理由 | 完了した TODO「{id}」に結果がありません |
| ERR-edit-todo.check.completed-not-before-created | TODOを編集する | 入力値が原因の制約違反 | データ制約 | 完了日は作成日以降であること | 作成日 | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.check.due-not-before-created | TODOを編集する | 入力値が原因の制約違反 | データ制約 | 期限は作成日以降であること | 期限, 作成日 | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.check.updated-not-before-created | TODOを編集する | 入力値が原因の制約違反 | データ制約 | 更新日は作成日以降であること | 作成日 | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.not-found | TODOを編集する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-edit-todo.token | TODOを編集する | 二重送信・タイムアウト | 画面 | TODOを編集する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-edit-todo.version-unchanged | TODOを編集する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-register-todo.check.due-not-before-created | TODOを登録する | 入力値が原因の制約違反 | データ制約 | 期限は作成日以降であること | 期限 | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| ERR-register-todo.check.follow-up-of.acyclic | TODOを登録する | 入力値が原因の制約違反 | データ制約 | 「元のTODO」をたどって、元の要素に戻らないこと（循環しない） | 元のTODO | 「元のTODO」をたどると、自分（{id}）に戻ります（循環はできません） |
| ERR-register-todo.check.follows-not-self | TODOを登録する | 入力値が原因の制約違反 | データ制約 | 元のTODOは自分以外であること | 元のTODO | TODO「{id}」の元のTODOに、自分自身は選べません |
| ERR-register-todo.check.updated-not-before-created | TODOを登録する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-register-todo.token | TODOを登録する | 二重送信・タイムアウト | 画面 | TODOを登録する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-resume-todo.check.unfinished-has-no-completed-on | TODOを再開する | 制約違反 | データ制約 | 完了以外のTODOには完了日を残さないこと |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-resume-todo.check.updated-not-before-created | TODOを再開する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-resume-todo.not-found | TODOを再開する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-resume-todo.state | TODOを再開する | 状態エラー | 遷移元状態 | 中断 |  | 「{id}」は「{state}」なので、「TODOを再開する」はできません（できるのは「中断」のとき） |
| ERR-resume-todo.token | TODOを再開する | 二重送信・タイムアウト | 画面 | TODOを再開する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-resume-todo.version-unchanged | TODOを再開する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-start-todo.check.unfinished-has-no-completed-on | TODOに着手する | 制約違反 | データ制約 | 完了以外のTODOには完了日を残さないこと |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-start-todo.check.updated-not-before-created | TODOに着手する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-start-todo.not-found | TODOに着手する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-start-todo.state | TODOに着手する | 状態エラー | 遷移元状態 | 未着手 |  | 「{id}」は「{state}」なので、「TODOに着手する」はできません（できるのは「未着手」のとき） |
| ERR-start-todo.token | TODOに着手する | 二重送信・タイムアウト | 画面 | TODOに着手する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-start-todo.version-unchanged | TODOに着手する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-suspend-todo.check.resume-not-before-suspend | TODOを中断する | 入力値が原因の制約違反 | データ制約 | 再開予定日は中断した日以降であること | 再開予定日, 中断日 | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
| ERR-suspend-todo.check.unfinished-has-no-completed-on | TODOを中断する | 制約違反 | データ制約 | 完了以外のTODOには完了日を残さないこと |  | 完了していない TODO「{id}」に完了日が残っています |
| ERR-suspend-todo.check.updated-not-before-created | TODOを中断する | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-suspend-todo.not-found | TODOを中断する | 対象データなし（ID 指定） | エンティティ | TODO |  | TODO「{id}」は見つかりません |
| ERR-suspend-todo.state | TODOを中断する | 状態エラー | 遷移元状態 | 対応中 |  | 「{id}」は「{state}」なので、「TODOを中断する」はできません（できるのは「対応中」のとき） |
| ERR-suspend-todo.token | TODOを中断する | 二重送信・タイムアウト | 画面 | TODOを中断する |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-suspend-todo.version-unchanged | TODOを中断する | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| ERR-todo-task.finish.check.closed-has-no-open-task | 作業項目を済にする | 制約違反 | データ制約 | 完了したTODOには、済んでいない作業項目が無いこと |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-todo-task.finish.check.updated-not-before-created | 作業項目を済にする | 制約違反 | データ制約 | 更新日は作成日以降であること |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-todo-task.finish.not-found | 作業項目を済にする | 対象データなし（ID 指定） | エンティティ | 作業項目 |  | 作業項目「{id}」は見つかりません |
| ERR-todo-task.finish.token | 作業項目を済にする | 二重送信・タイムアウト | 画面 | 作業項目を済にする |  | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-todo-task.finish.version-unchanged | 作業項目を済にする | 事前条件エラー | 前提条件 | version-unchanged |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
