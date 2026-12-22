<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOを中断する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-suspend-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-suspend-todo | TODOを中断する | アクション画面 |  |  |  |  |  | SuspendTodoForm | TodoService.suspendTodo |
| PAGE-suspend-todo.input | TODOを中断する | 入力画面 | GET | /todo/{id}/suspend-todo | todo/suspend-todo/input | 中（m） |  |  |  |
| PAGE-suspend-todo.confirm | TODOを中断する（確認） | 確認画面 | POST | /todo/{id}/suspend-todo/confirm | todo/suspend-todo/confirm | 中（m） |  |  |  |

## 入力画面: TODOを中断する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-suspend-todo.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-suspend-todo.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-suspend-todo.input.03-form.01-field | フォーム | 中断日 | 入力欄 | date | 日付 | 必須 | 10ch |  |  |  |  |  |
| UIF-suspend-todo.input.03-form.02-field | フォーム | 中断理由 | 入力欄 | reason | テキストエリア | 必須 | 5 行 |  |  |  |  |  |
| UIF-suspend-todo.input.03-form.03-field | フォーム | 再開予定日 | 入力欄 | resume_on | 日付 |  | 10ch |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-suspend-todo.input.03-form.04-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/suspend-todo/confirm |  | プライマリ |  |  |
| UIB-suspend-todo.input.03-form.04-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-suspend-todo.input.03-form | フォーム | POST /todo/{id}/suspend-todo/confirm | SuspendTodoForm | version, from |  |

## 確認画面: TODOを中断する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-suspend-todo.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-suspend-todo.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-suspend-todo.confirm.03-facts.01 | 入力した値 | 中断日 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-suspend-todo.confirm.03-facts.02 | 入力した値 | 中断理由 | 表示項目 | reason |  |  |  |  |  | 改行を残す |  |  |
| UIF-suspend-todo.confirm.03-facts.03 | 入力した値 | 再開予定日 | 表示項目 | resume_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-suspend-todo.confirm.04-facts.01 | 状態の移り方 | 状態 | 表示項目 |  |  |  |  |  |  | 対応中 → 中断 |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-suspend-todo.confirm.05-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/suspend-todo |  | プライマリ |  |  |
| UIB-suspend-todo.confirm.05-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/suspend-todo/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-suspend-todo.confirm.05-form | フォーム | POST /todo/{id}/suspend-todo |  | date, reason, resume_on, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-suspend-todo.date | SuspendTodoForm | date | LocalDate | @NotNull, @DateTimeFormat(iso = ISO.DATE) | 中断日 |
| FFD-suspend-todo.reason | SuspendTodoForm | reason | String | @NotNull, @Size(min = 1) | 中断理由 |
| FFD-suspend-todo.resumeOn | SuspendTodoForm | resumeOn | LocalDate | @DateTimeFormat(iso = ISO.DATE) | 再開予定日 |
| FFD-suspend-todo.version | SuspendTodoForm | version | Long | @NotNull | 版 |
