<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOにコメントを追加する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-add-todo-comment`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-add-todo-comment | TODOにコメントを追加する | アクション画面 |  |  |  |  |  | AddTodoCommentForm | TodoService.addTodoComment |
| PAGE-add-todo-comment.input | TODOにコメントを追加する | 入力画面 | GET | /todo/{id}/add-todo-comment | todo/add-todo-comment/input | 中（m） |  |  |  |
| PAGE-add-todo-comment.confirm | TODOにコメントを追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-comment/confirm | todo/add-todo-comment/confirm | 中（m） |  |  |  |

## 入力画面: TODOにコメントを追加する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-add-todo-comment.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-add-todo-comment.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-add-todo-comment.input.03-form.01-field | フォーム | 記録日 | 入力欄 | date | 日付 | 必須 | 10ch |  |  |  |  |  |
| UIF-add-todo-comment.input.03-form.02-field | フォーム | コメント本文 | 入力欄 | body | テキストエリア | 必須 | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-add-todo-comment.input.03-form.03-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/add-todo-comment/confirm |  | プライマリ |  |  |
| UIB-add-todo-comment.input.03-form.03-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-add-todo-comment.input.03-form | フォーム | POST /todo/{id}/add-todo-comment/confirm | AddTodoCommentForm | version, from |  |

## 確認画面: TODOにコメントを追加する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-add-todo-comment.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-add-todo-comment.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-add-todo-comment.confirm.03-facts.01 | 入力した値 | 記録日 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-add-todo-comment.confirm.03-facts.02 | 入力した値 | コメント本文 | 表示項目 | body |  |  |  |  |  | 改行を残す |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-add-todo-comment.confirm.04-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/add-todo-comment |  | プライマリ |  |  |
| UIB-add-todo-comment.confirm.04-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/add-todo-comment/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-add-todo-comment.confirm.04-form | フォーム | POST /todo/{id}/add-todo-comment |  | date, body, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-add-todo-comment.date | AddTodoCommentForm | date | LocalDate | @NotNull, @DateTimeFormat(iso = ISO.DATE) | 記録日 |
| FFD-add-todo-comment.body | AddTodoCommentForm | body | String | @NotNull, @Size(min = 1) | コメント本文 |
| FFD-add-todo-comment.version | AddTodoCommentForm | version | Long | @NotNull | 版 |
