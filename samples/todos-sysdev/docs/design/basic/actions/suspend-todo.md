<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: TODOを中断する

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `ACT-suspend-todo`

## 概要

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| ACT-suspend-todo | TODOを中断する | TODO | TODO | 対応中 | 中断 | 中断日, 中断理由, 再開予定日, 版 | TODOを中断する | 対応中の作業を一時止めます。理由と再開予定日を状態の履歴に残します。完了や中止と違い、再開できます。 |

## 状態遷移

| ID | ライフサイクル | 遷移元状態 | 遷移先状態 | 状態エラーメッセージ |
|---|---|---|---|---|
| ACT-suspend-todo | LCY-todo-lifecycle | 対応中 | 中断 | 「{id}」は「{state}」なので、「TODOを中断する」はできません（できるのは「対応中」のとき） |

## 入力パラメータ

| ID | 名称 | キー | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|
| PRM-suspend-todo.date | 中断日 | date | 年月日 | ● |  | システム日付 | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| PRM-suspend-todo.reason | 中断理由 | reason | 操作の記録 | ● |  |  | 完了結果・中止理由・中断理由・コメントとして残す空でない文章。 |
| PRM-suspend-todo.resume_on | 再開予定日 | resume_on | 年月日 |  |  |  | 決まっていれば入れます。中断日以降の日付です。 |
| PRM-suspend-todo.version | 版 | version | int | ● |  | 現在値 version | 画面を開いたときに取得した版です。確定するときの版と比べて、その間のほかの更新を検出します（人は入力しません。画面が hidden 項目で送ります）。 |

## 前提条件

| ID | キー | エラーメッセージ |
|---|---|---|
| PRE-suspend-todo.version-unchanged | version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |

## データ更新

| ID | 操作種別 | 更新対象項目 | 設定値 | 採番項目 | 契機 |
|---|---|---|---|---|---|
| EFF-suspend-todo.01 | 更新 | ステータス | SUSPENDED |  | 状態遷移 |
| EFF-suspend-todo.02 | 追加 | 状態の履歴 | date: 入力パラメータ date, action: suspend-todo, from: 現在値 status, to: SUSPENDED, note: 入力パラメータ reason, resume_on: 入力パラメータ resume_on |  | 状態遷移 |
| EFF-suspend-todo.03 | 更新 | 更新日 | システム日付 |  | 自動設定 |
| EFF-suspend-todo.version | 更新 | 版 | インクリメント |  | 自動設定 |

## データ制約チェック

| ID | 名称 | エラーメッセージ |
|---|---|---|
| RUL-resume-not-before-suspend | 再開予定日は中断した日以降であること | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
| RUL-unfinished-has-no-completed-on | 完了以外のTODOには完了日を残さないこと | 完了していない TODO「{id}」に完了日が残っています |
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## エラーケース

| ID | エラー種別 | 発生タイミング | 表示場所 | メッセージ |
|---|---|---|---|---|
| ERR-suspend-todo.check.resume-not-before-suspend | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
| ERR-suspend-todo.check.unfinished-has-no-completed-on | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | 完了していない TODO「{id}」に完了日が残っています |
| ERR-suspend-todo.check.updated-not-before-created | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-suspend-todo.not-found | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 | TODO「{id}」は見つかりません |
| ERR-suspend-todo.state | 状態エラー | 確定時 | 確認画面のエラーメッセージ | 「{id}」は「{state}」なので、「TODOを中断する」はできません（できるのは「対応中」のとき） |
| ERR-suspend-todo.token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-suspend-todo.version-unchanged | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
