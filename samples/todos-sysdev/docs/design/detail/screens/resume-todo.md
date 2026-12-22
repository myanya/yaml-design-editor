<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOを再開する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-resume-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-resume-todo | TODOを再開する | アクション画面 |  |  |  |  |  | ResumeTodoForm | TodoService.resumeTodo |
| PAGE-resume-todo.input | TODOを再開する | 入力画面 | GET | /todo/{id}/resume-todo | todo/resume-todo/input | 中（m） |  |  |  |
| PAGE-resume-todo.confirm | TODOを再開する（確認） | 確認画面 | POST | /todo/{id}/resume-todo/confirm | todo/resume-todo/confirm | 中（m） |  |  |  |

## 入力画面: TODOを再開する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-resume-todo.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-resume-todo.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-resume-todo.input.03-form.01-field | フォーム | 再開日 | 入力欄 | date | 日付 | 必須 | 10ch |  |  |  |  |  |
| UIF-resume-todo.input.03-form.02-field | フォーム | メモ | 入力欄 | note | テキストエリア |  | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-resume-todo.input.03-form.03-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/resume-todo/confirm |  | プライマリ |  |  |
| UIB-resume-todo.input.03-form.03-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-resume-todo.input.03-form | フォーム | POST /todo/{id}/resume-todo/confirm | ResumeTodoForm | version, from |  |

## 確認画面: TODOを再開する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-resume-todo.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-resume-todo.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-resume-todo.confirm.03-facts.01 | 入力した値 | 再開日 | 表示項目 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-resume-todo.confirm.03-facts.02 | 入力した値 | メモ | 表示項目 | note |  |  |  |  |  | 改行を残す |  |  |
| UIF-resume-todo.confirm.04-facts.01 | 状態の移り方 | 状態 | 表示項目 |  |  |  |  |  |  | 中断 → 対応中 |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-resume-todo.confirm.05-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/resume-todo |  | プライマリ |  |  |
| UIB-resume-todo.confirm.05-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/resume-todo/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-resume-todo.confirm.05-form | フォーム | POST /todo/{id}/resume-todo |  | date, note, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-resume-todo.date | ResumeTodoForm | date | LocalDate | @NotNull, @DateTimeFormat(iso = ISO.DATE) | 再開日 |
| FFD-resume-todo.note | ResumeTodoForm | note | String |  | メモ |
| FFD-resume-todo.version | ResumeTodoForm | version | Long | @NotNull | 版 |
