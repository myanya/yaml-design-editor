<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: コメントを編集する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-edit-todo-comment`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-edit-todo-comment | コメントを編集する | アクション画面 |  |  |  |  |  | EditTodoCommentForm | TodoService.editTodoComment |
| PAGE-edit-todo-comment.input | コメントを編集する | 入力画面 | GET | /todo/{id}/edit-todo-comment | todo/edit-todo-comment/input | 中（m） |  |  |  |
| PAGE-edit-todo-comment.confirm | コメントを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo-comment/confirm | todo/edit-todo-comment/confirm | 中（m） |  |  |  |

## 入力画面: コメントを編集する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-edit-todo-comment.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-edit-todo-comment.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-edit-todo-comment.input.03-form.01-field | フォーム | 記録日 | 入力欄 | date | 日付 |  | 10ch |  |  |  |  |  |
| UIF-edit-todo-comment.input.03-form.02-field | フォーム | コメント本文 | 入力欄 | body | テキストエリア |  | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-edit-todo-comment.input.03-form.03-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/edit-todo-comment/confirm |  | プライマリ |  |  |
| UIB-edit-todo-comment.input.03-form.03-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-edit-todo-comment.input.03-form | フォーム | POST /todo/{id}/edit-todo-comment/confirm | EditTodoCommentForm | row, version, from | 行の seq（パラメータ row） |

## 確認画面: コメントを編集する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-edit-todo-comment.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-edit-todo-comment.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-edit-todo-comment.confirm.03-facts.01 | 対象の行（コメント一覧） | 日付 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-edit-todo-comment.confirm.03-facts.02 | 対象の行（コメント一覧） | コメント本文 | 表示項目 | body |  |  |  |  |  | 改行を残す |  |  |
| UIF-edit-todo-comment.confirm.04-facts.01 | 変わる項目 | 記録日 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-edit-todo-comment.confirm.04-facts.02 | 変わる項目 | コメント本文 | 表示項目 | body |  |  |  |  |  | 改行を残す |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-edit-todo-comment.confirm.05-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/edit-todo-comment |  | プライマリ |  |  |
| UIB-edit-todo-comment.confirm.05-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/edit-todo-comment/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-edit-todo-comment.confirm.05-form | フォーム | POST /todo/{id}/edit-todo-comment |  | row, date, body, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-edit-todo-comment.row | EditTodoCommentForm | row | Long | @NotNull | コメントの番号 |
| FFD-edit-todo-comment.date | EditTodoCommentForm | date | LocalDate | @DateTimeFormat(iso = ISO.DATE) | 記録日 |
| FFD-edit-todo-comment.body | EditTodoCommentForm | body | String | @Size(min = 1) | コメント本文 |
| FFD-edit-todo-comment.version | EditTodoCommentForm | version | Long | @NotNull | 版 |
