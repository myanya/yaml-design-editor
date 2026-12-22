<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOを中止する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-cancel-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-cancel-todo | TODOを中止する | アクション画面 |  |  |  |  |  | CancelTodoForm | TodoService.cancelTodo |
| PAGE-cancel-todo.input | TODOを中止する | 入力画面 | GET | /todo/{id}/cancel-todo | todo/cancel-todo/input | 中（m） |  |  |  |
| PAGE-cancel-todo.confirm | TODOを中止する（確認） | 確認画面 | POST | /todo/{id}/cancel-todo/confirm | todo/cancel-todo/confirm | 中（m） |  |  |  |

## 入力画面: TODOを中止する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-cancel-todo.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-cancel-todo.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-cancel-todo.input.03-form.01-field | フォーム | 中止理由 | 入力欄 | reason | テキストエリア | 必須 | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-cancel-todo.input.03-form.02-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/cancel-todo/confirm |  | プライマリ |  |  |
| UIB-cancel-todo.input.03-form.02-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-cancel-todo.input.03-form | フォーム | POST /todo/{id}/cancel-todo/confirm | CancelTodoForm | version, from |  |

## 確認画面: TODOを中止する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-cancel-todo.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-cancel-todo.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-cancel-todo.confirm.03-facts.01 | 入力した値 | 中止理由 | 表示項目 | reason |  |  |  |  |  | 改行を残す |  |  |
| UIF-cancel-todo.confirm.04-facts.01 | 状態の移り方 | 状態 | 表示項目 |  |  |  |  |  |  | 未着手・対応中・中断 → 中止 |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-cancel-todo.confirm.05-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/cancel-todo |  | プライマリ |  |  |
| UIB-cancel-todo.confirm.05-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/cancel-todo/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-cancel-todo.confirm.05-form | フォーム | POST /todo/{id}/cancel-todo |  | reason, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-cancel-todo.reason | CancelTodoForm | reason | String | @NotNull, @Size(min = 1) | 中止理由 |
| FFD-cancel-todo.version | CancelTodoForm | version | Long | @NotNull | 版 |
