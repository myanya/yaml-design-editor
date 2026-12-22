<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOを登録する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-register-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-register-todo | TODOを登録する | アクション画面 |  |  |  |  |  | RegisterTodoForm | TodoService.registerTodo |
| PAGE-register-todo.input | TODOを登録する | 入力画面 | GET | /todo/register-todo | todo/register-todo/input | 中（m） |  |  |  |
| PAGE-register-todo.confirm | TODOを登録する（確認） | 確認画面 | POST | /todo/register-todo/confirm | todo/register-todo/confirm | 中（m） |  |  |  |

## 入力画面: TODOを登録する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-register-todo.input.02-form.01-field | フォーム | タイトル | 入力欄 | title | テキスト | 必須 | 40ch |  |  |  |  |  |
| UIF-register-todo.input.02-form.02-field | フォーム | 概要 | 入力欄 | summary | テキスト | 必須 | 40ch |  |  |  |  |  |
| UIF-register-todo.input.02-form.03-field | フォーム | カテゴリ | 入力欄 | category | プルダウン |  |  |  |  |  |  | カテゴリの name（selectAll） |
| UIF-register-todo.input.02-form.04-choices | フォーム | タグ | 選択肢 | tags | チェックボックス |  |  |  |  |  |  | タグの name（selectAll） |
| UIF-register-todo.input.02-form.05-field | フォーム | 元のTODO | 入力欄 | follows | プルダウン |  |  |  |  |  |  | TODOの title（selectAll） |
| UIF-register-todo.input.02-form.06-field | フォーム | 期限 | 入力欄 | due | 日付 |  | 10ch |  |  |  |  |  |
| UIF-register-todo.input.02-form.07-field | フォーム | 詳細 | 入力欄 | details | テキストエリア |  | 5 行 |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-register-todo.input.02-form.08-actions.01 | フォーム | 確認へ | 送信ボタン | POST /todo/register-todo/confirm |  | プライマリ |  |  |
| UIB-register-todo.input.02-form.08-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-register-todo.input.02-form | フォーム | POST /todo/register-todo/confirm | RegisterTodoForm | from |  |

## 確認画面: TODOを登録する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-register-todo.confirm.02-facts.01 | 入力した値 | タイトル | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-register-todo.confirm.02-facts.02 | 入力した値 | 概要 | 表示項目 | summary |  |  |  |  |  |  |  |  |
| UIF-register-todo.confirm.02-facts.03 | 入力した値 | カテゴリ | 表示項目 | category |  |  |  |  |  |  |  |  |
| UIF-register-todo.confirm.02-facts.04 | 入力した値 | タグ | 表示項目 | tags |  |  |  |  |  |  |  |  |
| UIF-register-todo.confirm.02-facts.05 | 入力した値 | 元のTODO | 表示項目 | follows |  |  |  |  |  |  |  |  |
| UIF-register-todo.confirm.02-facts.06 | 入力した値 | 期限 | 表示項目 | due |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-register-todo.confirm.02-facts.07 | 入力した値 | 詳細 | 表示項目 | details |  |  |  |  |  | 改行を残す |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-register-todo.confirm.03-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /todo/register-todo |  | プライマリ |  |  |
| UIB-register-todo.confirm.03-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /todo/register-todo/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-register-todo.confirm.03-form | フォーム | POST /todo/register-todo |  | title, summary, category, tags, follows, due, details, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-register-todo.title | RegisterTodoForm | title | String | @NotNull, @Size(max = 100), @Pattern(regexp = "^[^\r\n]*$") | タイトル |
| FFD-register-todo.summary | RegisterTodoForm | summary | String | @NotNull, @Size(max = 100), @Pattern(regexp = "^[^\r\n]*$") | 概要 |
| FFD-register-todo.category | RegisterTodoForm | category | String |  | カテゴリ |
| FFD-register-todo.tags | RegisterTodoForm | tags | List<String> | @UniqueElements | タグ |
| FFD-register-todo.follows | RegisterTodoForm | follows | String |  | 元のTODO |
| FFD-register-todo.due | RegisterTodoForm | due | LocalDate | @DateTimeFormat(iso = ISO.DATE) | 期限 |
| FFD-register-todo.details | RegisterTodoForm | details | String |  | 詳細 |
