<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOを編集する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-edit-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-edit-todo | TODOを編集する | アクション画面 |  |  |  |  |  | EditTodoForm | TodoService.editTodo |
| PAGE-edit-todo.input | TODOを編集する | 入力画面 | GET | /todo/{id}/edit-todo | todo/edit-todo/input | 中（m） |  |  |  |
| PAGE-edit-todo.confirm | TODOを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo/confirm | todo/edit-todo/confirm | 中（m） |  |  |  |

## 入力画面: TODOを編集する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-edit-todo.input.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-edit-todo.input.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-edit-todo.input.03-form.01-field | フォーム | タイトル | 入力欄 | title | テキスト |  | 40ch |  |  |  |  |  |
| UIF-edit-todo.input.03-form.02-field | フォーム | 概要 | 入力欄 | summary | テキスト |  | 40ch |  |  |  |  |  |
| UIF-edit-todo.input.03-form.03-field | フォーム | カテゴリ | 入力欄 | category | プルダウン |  |  |  |  |  |  | カテゴリの name（selectAll） |
| UIF-edit-todo.input.03-form.04-choices | フォーム | タグ | 選択肢 | tags | チェックボックス |  |  |  |  |  |  | タグの name（selectAll） |
| UIF-edit-todo.input.03-form.05-field | フォーム | 作成日 | 入力欄 | created_on | 日付 |  | 10ch |  |  |  |  |  |
| UIF-edit-todo.input.03-form.06-field | フォーム | 期限 | 入力欄 | due_on | 日付 |  | 10ch |  |  |  |  |  |
| UIF-edit-todo.input.03-form.07-field | フォーム | 詳細 | 入力欄 | details | テキストエリア |  | 5 行 |  |  |  |  |  |
| UIF-edit-todo.input.03-form.08-field | フォーム | 結果・中止理由 | 入力欄 | result | テキストエリア |  | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-edit-todo.input.03-form.09-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/{id}/edit-todo/confirm |  | プライマリ |  |  |
| UIB-edit-todo.input.03-form.09-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-edit-todo.input.03-form | フォーム | POST /todo/{id}/edit-todo/confirm | EditTodoForm | version, from |  |

## 確認画面: TODOを編集する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-edit-todo.confirm.02-facts.01 | 対象 | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-edit-todo.confirm.02-facts.02 | 対象 |  | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-edit-todo.confirm.03-facts.01 | 変わる項目 | タイトル | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-edit-todo.confirm.03-facts.02 | 変わる項目 | 概要 | 表示項目 | summary |  |  |  |  |  |  |  |  |
| UIF-edit-todo.confirm.03-facts.03 | 変わる項目 | カテゴリ | 表示項目 | category |  |  |  |  |  |  |  |  |
| UIF-edit-todo.confirm.03-facts.04 | 変わる項目 | タグ | 表示項目 | tags |  |  |  |  |  |  |  |  |
| UIF-edit-todo.confirm.03-facts.05 | 変わる項目 | 作成日 | 表示項目 | created_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-edit-todo.confirm.03-facts.06 | 変わる項目 | 期限 | 表示項目 | due_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-edit-todo.confirm.03-facts.07 | 変わる項目 | 詳細 | 表示項目 | details |  |  |  |  |  | 改行を残す |  |  |
| UIF-edit-todo.confirm.03-facts.08 | 変わる項目 | 結果・中止理由 | 表示項目 | result |  |  |  |  |  | 改行を残す |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-edit-todo.confirm.04-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/{id}/edit-todo |  | プライマリ |  |  |
| UIB-edit-todo.confirm.04-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/{id}/edit-todo/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-edit-todo.confirm.04-form | フォーム | POST /todo/{id}/edit-todo |  | title, summary, category, tags, created_on, due_on, details, result, clear, version, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-edit-todo.title | EditTodoForm | title | String | @Size(min = 1, max = 100), @Pattern(regexp = "^[^\r\n]*$") | タイトル |
| FFD-edit-todo.summary | EditTodoForm | summary | String | @Size(min = 1, max = 100), @Pattern(regexp = "^[^\r\n]*$") | 概要 |
| FFD-edit-todo.category | EditTodoForm | category | String |  | カテゴリ |
| FFD-edit-todo.tags | EditTodoForm | tags | List<String> | @UniqueElements | タグ |
| FFD-edit-todo.createdOn | EditTodoForm | createdOn | LocalDate | @DateTimeFormat(iso = ISO.DATE) | 作成日 |
| FFD-edit-todo.dueOn | EditTodoForm | dueOn | LocalDate | @DateTimeFormat(iso = ISO.DATE) | 期限 |
| FFD-edit-todo.details | EditTodoForm | details | String |  | 詳細 |
| FFD-edit-todo.result | EditTodoForm | result | String |  | 結果・中止理由 |
| FFD-edit-todo.clear | EditTodoForm | clear | EditTodoClear |  | 値を消す |
| FFD-edit-todo.version | EditTodoForm | version | Long | @NotNull | 版 |
| FFD-edit-todo.clear.category | EditTodoClear | clear.category | Boolean |  |  |
| FFD-edit-todo.clear.tags | EditTodoClear | clear.tags | Boolean |  |  |
| FFD-edit-todo.clear.dueOn | EditTodoClear | clear.dueOn | Boolean |  |  |
| FFD-edit-todo.clear.details | EditTodoClear | clear.details | Boolean |  |  |
| FFD-edit-todo.clear.result | EditTodoClear | clear.result | Boolean |  |  |
