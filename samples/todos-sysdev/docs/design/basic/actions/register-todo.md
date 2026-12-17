<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: TODOを登録する

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `ACT-register-todo`

## 概要

| ID | 名称 | ドメイン | 対象エンティティ | 遷移元状態 | 遷移先状態 | 入力パラメータ | 画面 | 説明 |
|---|---|---|---|---|---|---|---|---|
| ACT-register-todo | TODOを登録する | TODO | TODO | 初期状態 | 未着手 | タイトル, 概要, カテゴリ, タグ, 元のTODO, 期限, 詳細 | TODOを登録する | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |

## 状態遷移

| ID | ライフサイクル | 遷移元状態 | 遷移先状態 | 状態エラーメッセージ |
|---|---|---|---|---|
| ACT-register-todo | LCY-todo-lifecycle | 初期状態 | 未着手 |  |

## 入力パラメータ

| ID | 名称 | キー | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|
| PRM-register-todo.title | タイトル | title | 一行の文 | ● | 100 文字まで |  |  |
| PRM-register-todo.summary | 概要 | summary | 一行の文 | ● | 100 文字まで |  |  |
| PRM-register-todo.category | カテゴリ | category | カテゴリ参照 |  | → カテゴリ |  | カテゴリ一覧の ID を 1 件。未分類なら省略します。 |
| PRM-register-todo.tags | タグ | tags | タグ参照 の配列 |  | → タグ |  |  |
| PRM-register-todo.follows | 元のTODO | follows | TODO参照 |  | → TODO |  | 完了したTODOに追加の作業が要るときに、その元のTODOを選びます。 |
| PRM-register-todo.due | 期限 | due | 年月日 |  |  |  | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| PRM-register-todo.details | 詳細 | details | 文章 |  |  |  |  |

## 前提条件

なし

## データ更新

| ID | 操作種別 | 更新対象項目 | 設定値 | 採番項目 | 契機 |
|---|---|---|---|---|---|
| EFF-register-todo.01 | 新規作成 | TODO | due_on: 入力パラメータ due, details: 入力パラメータ details, comments | id | アクション |
| EFF-register-todo.02 | 追加 | TODO | id: todo.id, title: 入力パラメータ title, summary: 入力パラメータ summary, category: 入力パラメータ category, tags: 入力パラメータ tags, follows: 入力パラメータ follows |  | アクション |
| EFF-register-todo.03 | 更新 | ステータス | OPEN |  | 状態遷移 |
| EFF-register-todo.04 | 追加 | 状態の履歴 | date: システム日付, action: register-todo, to: OPEN |  | 状態遷移 |
| EFF-register-todo.05 | 更新 | 作成日 | システム日付 |  | 自動設定 |
| EFF-register-todo.06 | 更新 | 更新日 | システム日付 |  | 自動設定 |

## データ制約チェック

| ID | 名称 | エラーメッセージ |
|---|---|---|
| RUL-due-not-before-created | 期限は作成日以降であること | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| RUL-follow-up-of.acyclic | 「元のTODO」をたどって、元の要素に戻らないこと（循環しない） |  |
| RUL-follow-up-of.outMax | 「元のTODO」は 1 つまで |  |
| RUL-follow-up-of.types | 「元のTODO」は、宣言した型（todo → todo）の間に引くこと |  |
| RUL-follows-not-self | 元のTODOは自分以外であること | TODO「{id}」の元のTODOに、自分自身は選べません |
| RUL-has-detail | 一覧のTODOには個票があること | TODO「{id}」に個票がありません（TODOは「TODOを登録する」で一覧と個票を一緒に作ります） |
| RUL-in-category.outMax | 「カテゴリ」は 1 つまで |  |
| RUL-in-category.types | 「カテゴリ」は、宣言した型（todo → category）の間に引くこと |  |
| RUL-tagged.types | 「タグ」は、宣言した型（todo → tag）の間に引くこと |  |
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |

## エラーケース

| ID | エラー種別 | 発生タイミング | 表示場所 | メッセージ |
|---|---|---|---|---|
| ERR-register-todo.check.due-not-before-created | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| ERR-register-todo.check.follow-up-of.acyclic | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | 「元のTODO」をたどると、自分（{id}）に戻ります（循環はできません） |
| ERR-register-todo.check.follows-not-self | 入力値が原因の制約違反 | 入力画面の送信時（入力値でチェック）と確定時 | 入力画面（項目横のエラーメッセージとエラーサマリ）と確認画面のエラーメッセージ | TODO「{id}」の元のTODOに、自分自身は選べません |
| ERR-register-todo.check.updated-not-before-created | 制約違反 | 確定時（更新後の値でチェック） | 確認画面のエラーメッセージ | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| ERR-register-todo.token | 二重送信・タイムアウト | 確定時（確認画面を経由していない・確定済み・有効期限切れ） | 遷移元画面に戻り、通知メッセージを表示 | この操作は確定済みか、時間が経って無効になりました。もう一度やり直してください |
