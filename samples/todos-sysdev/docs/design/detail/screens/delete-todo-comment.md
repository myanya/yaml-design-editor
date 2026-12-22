<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: コメントを削除する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-delete-todo-comment`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-delete-todo-comment | コメントを削除する | アクション画面 |  |  |  |  |  | DeleteTodoCommentForm | TodoService.deleteTodoComment |
| PAGE-delete-todo-comment.confirm | コメントを削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-comment/confirm | todo/delete-todo-comment/confirm | 中（m） |  |  |  |

## 確認画面: コメントを削除する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-delete-todo-comment.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-delete-todo-comment.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-delete-todo-comment.confirm.03-facts.01 | 対象の行（コメント一覧） | 日付 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-delete-todo-comment.confirm.03-facts.02 | 対象の行（コメント一覧） | コメント本文 | 表示項目 | body |  |  |  |  |  | 改行を残す |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-delete-todo-comment.confirm.04-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/delete-todo-comment |  | プライマリ |  |  |
| UIB-delete-todo-comment.confirm.04-form.01-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-delete-todo-comment.confirm.04-form | フォーム | POST /todo/{id}/delete-todo-comment |  | row, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-delete-todo-comment.row | DeleteTodoCommentForm | row | Long | @NotNull | コメントの番号 |
| FFD-delete-todo-comment.version | DeleteTodoCommentForm | version | Long | @NotNull | 版 |
