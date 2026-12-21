<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: 作業項目を済にする

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `ACT-todo-task.finish`

## 概要

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| ACT-todo-task.finish | 作業項目を済にする | TODO | 作業項目 |  |  | 版 | 作業項目を済にする |  |

## 状態遷移

なし

## 入力パラメータ

| ID | 名称 | キー | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|
| PRM-todo-task.finish.version | 版 | version | int | ● |  | 親エンティティの現在値 version | 画面を開いたときに取得した版です。確定するときの版と比べて、その間のほかの更新を検出します（人は入力しません。画面が hidden 項目で送ります）。 |

## 前提条件

| ID | キー | エラーメッセージ |
|---|---|---|
| PRE-todo-task.finish.version-unchanged | version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |

## データ更新

| ID | 操作種別 | 更新対象項目 | 設定値 | 採番項目 | 契機 |
|---|---|---|---|---|---|
| EFF-todo-task.finish.01 | 更新 | 済 | true |  | アクション |
| EFF-todo-task.finish.02 | 更新 | 更新日 | システム日付 |  | 自動設定 |
| EFF-todo-task.finish.version | 更新 | 版 | インクリメント |  | 自動設定 |

## データ制約チェック

| ID | 名称 | エラーメッセージ |
|---|---|---|
| RUL-closed-has-no-open-task | 完了したTODOには、済んでいない作業項目が無いこと | 完了したTODO「{id}」に、済んでいない作業項目があります |
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## エラーケース

| ID | エラー種別 | 発生タイミング | 表示場所 | メッセージ |
|---|---|---|---|---|
| ERR-todo-task.finish.check.closed-has-no-open-task | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-todo-task.finish.check.updated-not-before-created | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-todo-task.finish.not-found | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 | 作業項目「{id}」は見つかりません |
| ERR-todo-task.finish.token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-todo-task.finish.version-unchanged | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
