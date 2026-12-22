<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: 作業項目を追加する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-add-todo-task`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-add-todo-task | 作業項目を追加する | アクション画面 |  |  |  |  |  | AddTodoTaskForm | TodoService.addTodoTask |
| PAGE-add-todo-task.input | 作業項目を追加する | 入力画面 | GET | /todo/{id}/add-todo-task | todo/add-todo-task/input | 中（m） |  |  |  |
| PAGE-add-todo-task.confirm | 作業項目を追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-task/confirm | todo/add-todo-task/confirm | 中（m） |  |  |  |

## 入力画面: 作業項目を追加する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-add-todo-task.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-add-todo-task.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-add-todo-task.input.03-form.01-field | フォーム | 作業 | 入力欄 | title | テキスト | 必須 | 40ch |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-add-todo-task.input.03-form.02-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/add-todo-task/confirm |  | プライマリ |  |  |
| UIB-add-todo-task.input.03-form.02-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-add-todo-task.input.03-form | フォーム | POST /todo/{id}/add-todo-task/confirm | AddTodoTaskForm | version, from |  |

## 確認画面: 作業項目を追加する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-add-todo-task.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-add-todo-task.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-add-todo-task.confirm.03-facts.01 | 入力した値 | 作業 | 表示項目 | title |  |  |  |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-add-todo-task.confirm.04-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/add-todo-task |  | プライマリ |  |  |
| UIB-add-todo-task.confirm.04-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/add-todo-task/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-add-todo-task.confirm.04-form | フォーム | POST /todo/{id}/add-todo-task |  | title, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-add-todo-task.title | AddTodoTaskForm | title | String | @NotNull, @Size(min = 1, max = 100), @Pattern(regexp = "^[^\r\n]*$") | 作業 |
| FFD-add-todo-task.version | AddTodoTaskForm | version | Long | @NotNull | 版 |
