<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOに着手する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-start-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-start-todo | TODOに着手する | アクション画面 |  |  |  |  |  | StartTodoForm | TodoService.startTodo |
| PAGE-start-todo.confirm | TODOに着手する（確認） | 確認画面 | GET | /todo/{id}/start-todo/confirm | todo/start-todo/confirm | 中（m） |  |  |  |

## 確認画面: TODOに着手する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-start-todo.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-start-todo.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-start-todo.confirm.03-facts.01 | 状態の移り方 | 状態 | 表示項目 |  |  |  |  |  |  | 未着手 → 対応中 |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-start-todo.confirm.04-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/start-todo |  | プライマリ |  |  |
| UIB-start-todo.confirm.04-form.01-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-start-todo.confirm.04-form | フォーム | POST /todo/{id}/start-todo |  | version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-start-todo.version | StartTodoForm | version | Long | @NotNull | 版 |
