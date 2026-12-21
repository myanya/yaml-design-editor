<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: TODOを編集する

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `ACT-edit-todo`

## 概要

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| ACT-edit-todo | TODOを編集する | TODO | TODO |  |  | タイトル, 概要, カテゴリ, タグ, 作成日, 期限, 詳細, 結果・中止理由, 値を消す, 版 | TODOを編集する | 現在値を表示し、変更した項目だけを更新します。状態と完了日は変えません（着手・完了・再開・中止の操作で変えます）。空文字への変更と消去は別で、消去は「値を消す」で指定します。 |

## 状態遷移

なし

## 入力パラメータ

| ID | 名称 | キー | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|
| PRM-edit-todo.title | タイトル | title | 一行の文 |  | 100 文字まで | 現在値 title |  |
| PRM-edit-todo.summary | 概要 | summary | 一行の文 |  | 100 文字まで | 現在値 summary |  |
| PRM-edit-todo.category | カテゴリ | category | カテゴリ参照 |  | → カテゴリ | 現在値 category | カテゴリ一覧の ID を 1 件。未分類なら省略します。 |
| PRM-edit-todo.tags | タグ | tags | タグ参照 の配列 |  | → タグ | 現在値 tags | 入力した並びで全体を置き換えます。 |
| PRM-edit-todo.created_on | 作成日 | created_on | 年月日 |  |  | 現在値 created_on | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| PRM-edit-todo.due_on | 期限 | due_on | 年月日 |  |  | 現在値 due_on | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| PRM-edit-todo.details | 詳細 | details | 文章 |  |  | 現在値 details |  |
| PRM-edit-todo.result | 結果・中止理由 | result | 文章 |  |  | 現在値 result |  |
| PRM-edit-todo.clear | 値を消す | clear | object |  |  | {} | チェックした項目を消去します。同じ項目に入力した値より消去が優先します。 |
| PRM-edit-todo.version | 版 | version | int | ● |  | 現在値 version | 画面を開いたときに取得した版です。確定するときの版と比べて、その間のほかの更新を検出します（人は入力しません。画面が hidden 項目で送ります）。 |

## 前提条件

| ID | キー | エラーメッセージ |
|---|---|---|
| PRE-edit-todo.version-unchanged | version-unchanged | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |

## データ更新

| ID | 操作種別 | 更新対象項目 | 設定値 | 採番項目 | 契機 |
|---|---|---|---|---|---|
| EFF-edit-todo.01 | 更新 | タイトル | 入力パラメータ title |  | アクション |
| EFF-edit-todo.02 | 更新 | 概要 | 入力パラメータ summary |  | アクション |
| EFF-edit-todo.03 | 更新 | カテゴリ | 入力パラメータ category |  | アクション |
| EFF-edit-todo.04 | 更新 | タグ | 入力パラメータ tags |  | アクション |
| EFF-edit-todo.05 | 更新 | 作成日 | 入力パラメータ created_on |  | アクション |
| EFF-edit-todo.06 | 更新 | 期限 | 入力パラメータ due_on |  | アクション |
| EFF-edit-todo.07 | 更新 | 詳細 | 入力パラメータ details |  | アクション |
| EFF-edit-todo.08 | 更新 | 結果 | 入力パラメータ result |  | アクション |
| EFF-edit-todo.09 | 削除 | カテゴリ |  |  | アクション |
| EFF-edit-todo.10 | 削除 | タグ |  |  | アクション |
| EFF-edit-todo.11 | 削除 | 期限 |  |  | アクション |
| EFF-edit-todo.12 | 削除 | 詳細 |  |  | アクション |
| EFF-edit-todo.13 | 削除 | 結果 |  |  | アクション |
| EFF-edit-todo.14 | 更新 | 更新日 | システム日付 |  | 自動設定 |
| EFF-edit-todo.version | 更新 | 版 | インクリメント |  | 自動設定 |

## データ制約チェック

| ID | 名称 | エラーメッセージ |
|---|---|---|
| RUL-closed-has-result | 完了したTODOには結果を記録すること | 完了した TODO「{id}」に結果がありません |
| RUL-completed-not-before-created | 完了日は作成日以降であること | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| RUL-due-not-before-created | 期限は作成日以降であること | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| RUL-in-category.outMax | 「カテゴリ」は 1 つまで |  |
| RUL-in-category.types | 「カテゴリ」は、宣言した型（todo → category）の間に引くこと |  |
| RUL-tagged.types | 「タグ」は、宣言した型（todo → tag）の間に引くこと |  |
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## エラーケース

| ID | エラー種別 | 発生タイミング | 表示場所 | メッセージ |
|---|---|---|---|---|
| ERR-edit-todo.check.closed-has-result | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | 完了した TODO「{id}」に結果がありません |
| ERR-edit-todo.check.completed-not-before-created | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.check.due-not-before-created | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.check.updated-not-before-created | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-edit-todo.not-found | 対象データなし（ID 指定） | 詳細画面・アクションの画面の表示時（ID で対象データを取得したとき） | 対象データなし画面 | TODO「{id}」は見つかりません |
| ERR-edit-todo.token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
| ERR-edit-todo.version-unchanged | 事前条件エラー | 確定時 | 確認画面のエラーメッセージ | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
