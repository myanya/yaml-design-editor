<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: TODOを完了する

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `ACT-complete-todo`

## 概要

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| ACT-complete-todo | TODOを完了する | TODO | TODO | 対応中 | 完了 | 完了日, 完了結果, 版 | TODOを完了する | 対応中の作業を完了にし、完了日と成果を記録します。済んでいない作業項目があるうちは完了できません。完了したTODOは戻せません（追加の作業は、元のTODOを選んで新しく登録します）。 |

## 状態遷移

| ID | ライフサイクル | 遷移元状態 | 遷移先状態 | 状態エラーメッセージ |
|---|---|---|---|---|
| ACT-complete-todo | LCY-todo-lifecycle | 対応中 | 完了 | 「{id}」は「{state}」なので、「TODOを完了する」はできません（できるのは「対応中」のとき） |

## 入力パラメータ

| ID | 名称 | キー | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|
| PRM-complete-todo.date | 完了日 | date | 年月日 | ● |  | システム日付 | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| PRM-complete-todo.result | 完了結果 | result | 操作の記録 | ● |  |  | 完了結果・中止理由・中断理由・コメントとして残す空でない文章。 |
| PRM-complete-todo.version | 版 | version | int | ● |  | 現在値 version | 画面を開いたときに取得した版です。確定するときの版と比べて、その間のほかの更新を検出します（人は入力しません。画面が hidden 項目で送ります）。 |

## 前提条件

| ID | キー | エラーメッセージ |
|---|---|---|
| PRE-complete-todo.no-open-task | no-open-task | {id} には済んでいない作業項目があります（済にしてから完了します） |
| PRE-complete-todo.version-unchanged | version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |

## データ更新

| ID | 操作種別 | 更新対象項目 | 設定値 | 採番項目 | 契機 |
|---|---|---|---|---|---|
| EFF-complete-todo.01 | 更新 | 完了日 | 入力パラメータ date |  | アクション |
| EFF-complete-todo.02 | 更新 | 結果 | 入力パラメータ result |  | アクション |
| EFF-complete-todo.03 | 更新 | ステータス | CLOSED |  | 状態遷移 |
| EFF-complete-todo.04 | 追加 | 状態の履歴 | date: 入力パラメータ date, action: complete-todo, from: 現在値 status, to: CLOSED |  | 状態遷移 |
| EFF-complete-todo.05 | 更新 | 更新日 | システム日付 |  | 自動設定 |
| EFF-complete-todo.version | 更新 | 版 | インクリメント |  | 自動設定 |

## データ制約チェック

| ID | 名称 | エラーメッセージ |
|---|---|---|
| RUL-closed-has-completed-on | 完了した TODO には完了日があること | 完了した TODO「{id}」に完了日がありません |
| RUL-closed-has-no-open-task | 完了したTODOには、済んでいない作業項目が無いこと | 完了したTODO「{id}」に、済んでいない作業項目があります |
| RUL-closed-has-result | 完了したTODOには結果を記録すること | 完了した TODO「{id}」に結果がありません |
| RUL-completed-not-before-created | 完了日は作成日以降であること | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## エラーケース

| ID | エラー種別 | 発生タイミング | 表示場所 | メッセージ |
|---|---|---|---|---|
| ERR-complete-todo.check.closed-has-completed-on | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | 完了した TODO「{id}」に完了日がありません |
| ERR-complete-todo.check.closed-has-no-open-task | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-complete-todo.check.closed-has-result | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | 完了した TODO「{id}」に結果がありません |
| ERR-complete-todo.check.completed-not-before-created | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| ERR-complete-todo.check.updated-not-before-created | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-complete-todo.no-open-task | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ | {id} には済んでいない作業項目があります（済にしてから完了します） |
| ERR-complete-todo.not-found | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 | TODO「{id}」は見つかりません |
| ERR-complete-todo.state | 状態エラー | 確定時 | 確認画面のエラーメッセージ | 「{id}」は「{state}」なので、「TODOを完了する」はできません（できるのは「対応中」のとき） |
| ERR-complete-todo.token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-complete-todo.version-unchanged | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
