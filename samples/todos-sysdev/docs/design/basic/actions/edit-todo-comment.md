<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: コメントを編集する

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `ACT-edit-todo-comment`

## 概要

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| ACT-edit-todo-comment | コメントを編集する | TODO | TODO |  |  | コメントの番号, 記録日, コメント本文, 版 | コメントを編集する | TODOの個票のコメント 1 件の、記録日と本文を直します。変更した項目だけを更新します。 |

## 状態遷移

なし

## 入力パラメータ

| ID | 名称 | キー | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|
| PRM-edit-todo-comment.row | コメントの番号 | row | int | ● | 0.0 以上 |  | コメント一覧の何番目か（0 から数えます） |
| PRM-edit-todo-comment.date | 記録日 | date | 年月日 |  |  | 現在値 comments[$row].date | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| PRM-edit-todo-comment.body | コメント本文 | body | 操作の記録 |  |  | 現在値 comments[$row].body | 完了結果・中止理由・中断理由・コメントとして残す空でない文章。 |
| PRM-edit-todo-comment.version | 版 | version | int | ● |  | 現在値 version | 画面を開いたときに取得した版です。確定するときの版と比べて、その間のほかの更新を検出します（人は入力しません。画面が hidden 項目で送ります）。 |

## 前提条件

| ID | キー | エラーメッセージ |
|---|---|---|
| PRE-edit-todo-comment.version-unchanged | version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |

## データ更新

| ID | 操作種別 | 更新対象項目 | 設定値 | 採番項目 | 契機 |
|---|---|---|---|---|---|
| EFF-edit-todo-comment.01 | 更新 | コメント一覧（インデックス指定: コメントの番号）の date | date: 入力パラメータ date |  | アクション |
| EFF-edit-todo-comment.02 | 更新 | コメント一覧（インデックス指定: コメントの番号）の body | body: 入力パラメータ body |  | アクション |
| EFF-edit-todo-comment.03 | 更新 | 更新日 | システム日付 |  | 自動設定 |
| EFF-edit-todo-comment.version | 更新 | 版 | インクリメント |  | 自動設定 |

## データ制約チェック

| ID | 名称 | エラーメッセージ |
|---|---|---|
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## エラーケース

| ID | エラー種別 | 発生タイミング | 表示場所 | メッセージ |
|---|---|---|---|---|
| ERR-edit-todo-comment.check.updated-not-before-created | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo-comment.not-found | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 | TODO「{id}」は見つかりません |
| ERR-edit-todo-comment.row.comments | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 | TODO「{id}」のコメント一覧に、指定した行はありません |
| ERR-edit-todo-comment.token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-edit-todo-comment.version-unchanged | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
