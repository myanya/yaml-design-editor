<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOを完了する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-complete-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-complete-todo | TODOを完了する | アクション画面 |  |  |  |  |  | CompleteTodoForm | TodoService.completeTodo |
| PAGE-complete-todo.input | TODOを完了する | 入力画面 | GET | /todo/{id}/complete-todo | todo/complete-todo/input | 中（m） |  |  |  |
| PAGE-complete-todo.confirm | TODOを完了する（確認） | 確認画面 | POST | /todo/{id}/complete-todo/confirm | todo/complete-todo/confirm | 中（m） |  |  |  |

## 入力画面: TODOを完了する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-complete-todo.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-complete-todo.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-complete-todo.input.03-form.01-field | フォーム | 完了日 | 入力欄 | date | 日付 | 必須 | 10ch |  |  |  |  |  |
| UIF-complete-todo.input.03-form.02-field | フォーム | 完了結果 | 入力欄 | result | テキストエリア | 必須 | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-complete-todo.input.03-form.03-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/complete-todo/confirm |  | プライマリ |  |  |
| UIB-complete-todo.input.03-form.03-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-complete-todo.input.03-form | フォーム | POST /todo/{id}/complete-todo/confirm | CompleteTodoForm | version, from |  |

## 確認画面: TODOを完了する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-complete-todo.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-complete-todo.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-complete-todo.confirm.03-facts.01 | 入力した値 | 完了日 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-complete-todo.confirm.03-facts.02 | 入力した値 | 完了結果 | 表示項目 | result |  |  |  |  |  | 改行を残す |  |  |
| UIF-complete-todo.confirm.04-facts.01 | 状態の移り方 | 状態 | 表示項目 |  |  |  |  |  |  | 対応中 → 完了 |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-complete-todo.confirm.05-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/complete-todo |  | プライマリ |  |  |
| UIB-complete-todo.confirm.05-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/complete-todo/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-complete-todo.confirm.05-form | フォーム | POST /todo/{id}/complete-todo |  | date, result, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-complete-todo.date | CompleteTodoForm | date | LocalDate | @NotNull, @DateTimeFormat(iso = ISO.DATE) | 完了日 |
| FFD-complete-todo.result | CompleteTodoForm | result | String | @NotNull, @Size(min = 1) | 完了結果 |
| FFD-complete-todo.version | CompleteTodoForm | version | Long | @NotNull | 版 |
