<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODOダッシュボード

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-todo-dashboard`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-todo-dashboard | TODOダッシュボード | 一覧画面 | GET | / | todo-dashboard/list | 広い（l） |  |  |  |

## 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-todo-dashboard.02-filters.01-choices | 入力条件 | タグ | 選択肢 | tags | チェックボックス |  |  |  |  |  |  | タグの name（selectAll） |
| UIF-todo-dashboard.02-filters.02-field | 入力条件 | カテゴリ | 入力欄 | category | プルダウン |  |  |  |  |  |  | カテゴリの name（selectAll） |
| UIF-todo-dashboard.02-filters.03-field | 入力条件 | 基準日 | 入力欄 | date | 日付 |  | 10ch | 今日 |  |  |  |  |
| UIF-todo-dashboard.04-section.01-section.01-table.01 | 注意, 期限超過 | ID | 表の列 | id |  |  |  |  |  |  | TODO詳細 |  |
| UIF-todo-dashboard.04-section.01-section.01-table.02 | 注意, 期限超過 | タイトル | 表の列 | title |  |  |  |  |  |  |  |  |
| UIF-todo-dashboard.04-section.01-section.01-table.03 | 注意, 期限超過 | ステータス | 表の列 | status |  |  |  |  |  | OPEN＝未着手, IN_PROGRESS＝対応中, SUSPENDED＝中断, CLOSED＝完了, CANCELED＝中止 |  |  |
| UIF-todo-dashboard.04-section.01-section.01-table.04 | 注意, 期限超過 | 期限 | 表の列 | due_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo-dashboard.04-section.01-section.01-table.05 | 注意, 期限超過 | 完了日 | 表の列 | completed_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo-dashboard.05-section.01-section.01-table.01 | 全体, すべてのTODO | ID | 表の列 | id |  |  |  |  |  |  | TODO詳細 |  |
| UIF-todo-dashboard.05-section.01-section.01-table.02 | 全体, すべてのTODO | カテゴリ | 表の列 | category |  |  |  |  |  |  | カテゴリ詳細（name を表示） |  |
| UIF-todo-dashboard.05-section.01-section.01-table.03 | 全体, すべてのTODO | ステータス | 表の列 | status |  |  |  |  |  | OPEN＝未着手, IN_PROGRESS＝対応中, SUSPENDED＝中断, CLOSED＝完了, CANCELED＝中止 |  |  |
| UIF-todo-dashboard.05-section.01-section.01-table.04 | 全体, すべてのTODO | 作業 | 表の列 |  |  |  |  |  |  | 計算した値 |  |  |
| UIF-todo-dashboard.05-section.01-section.01-table.05 | 全体, すべてのTODO | タグ | 表の列 | tags |  |  |  |  |  |  | タグ詳細（name を表示） |  |
| UIF-todo-dashboard.05-section.01-section.01-table.06 | 全体, すべてのTODO | 期限 | 表の列 | due_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo-dashboard.05-section.01-section.01-table.07 | 全体, すべてのTODO | 概要 | 表の列 | summary |  |  |  |  |  |  |  |  |
| UIF-todo-dashboard.05-section.01-section.01-table.08 | 全体, すべてのTODO | 作成日 | 表の列 | created_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo-dashboard.05-section.01-section.01-table.09 | 全体, すべてのTODO | 更新日 | 表の列 | updated_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo-dashboard.06-section.01-section.01-table.01 | マスタ, カテゴリ一覧 | ID | 表の列 | id |  |  |  |  |  |  | カテゴリ詳細 |  |
| UIF-todo-dashboard.06-section.01-section.01-table.02 | マスタ, カテゴリ一覧 | カテゴリ名 | 表の列 | name |  |  |  |  |  |  |  |  |
| UIF-todo-dashboard.06-section.01-section.01-table.03 | マスタ, カテゴリ一覧 | TODOの数 | 表の列 |  |  |  |  |  |  | 計算した値 |  |  |
| UIF-todo-dashboard.06-section.02-section.01-table.01 | マスタ, タグ一覧 | ID | 表の列 | id |  |  |  |  |  |  | タグ詳細 |  |
| UIF-todo-dashboard.06-section.02-section.01-table.02 | マスタ, タグ一覧 | タグ名 | 表の列 | name |  |  |  |  |  |  |  |  |
| UIF-todo-dashboard.06-section.02-section.01-table.03 | マスタ, タグ一覧 | TODOの数 | 表の列 |  |  |  |  |  |  | 計算した値 |  |  |

## ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-todo-dashboard.02-filters.04-actions.01 | 入力条件 | 絞る | 送信ボタン | GET / |  | プライマリ |  |  |
| UIB-todo-dashboard.02-filters.04-actions.02 | 入力条件 | 戻す | リンク | GET / |  | セカンダリ |  |  |
| UIB-todo-dashboard.03-actions.01 | 画面 | TODOを登録する | リンク | GET /todo/register-todo | TODOを登録する | セカンダリ | いつも |  |
| UIB-todo-dashboard.03-actions.02 | 画面 | カテゴリを追加する | リンク | GET /category/add-category | カテゴリを追加する | セカンダリ | いつも |  |
| UIB-todo-dashboard.03-actions.03 | 画面 | タグを追加する | リンク | GET /tag/add-tag | タグを追加する | セカンダリ | いつも |  |
| UIB-todo-dashboard.04-section.01-section.01-table.01 | 注意, 期限超過 | TODOにコメントを追加する | 行のリンク | GET /todo/{id}/add-todo-comment | TODOにコメントを追加する | セカンダリ | いつも |  |
| UIB-todo-dashboard.04-section.01-section.01-table.02 | 注意, 期限超過 | 作業項目を追加する | 行のリンク | GET /todo/{id}/add-todo-task | 作業項目を追加する | セカンダリ | いつも |  |
| UIB-todo-dashboard.04-section.01-section.01-table.03 | 注意, 期限超過 | TODOを編集する | 行のリンク | GET /todo/{id}/edit-todo | TODOを編集する | セカンダリ | いつも |  |
| UIB-todo-dashboard.04-section.01-section.01-table.04 | 注意, 期限超過 | TODOに着手する | 行のリンク | GET /todo/{id}/start-todo/confirm | TODOに着手する | セカンダリ | 未着手 |  |
| UIB-todo-dashboard.04-section.01-section.01-table.05 | 注意, 期限超過 | TODOを中断する | 行のリンク | GET /todo/{id}/suspend-todo | TODOを中断する | セカンダリ | 対応中 |  |
| UIB-todo-dashboard.04-section.01-section.01-table.06 | 注意, 期限超過 | TODOを再開する | 行のリンク | GET /todo/{id}/resume-todo | TODOを再開する | セカンダリ | 中断 |  |
| UIB-todo-dashboard.04-section.01-section.01-table.07 | 注意, 期限超過 | TODOを完了する | 行のリンク | GET /todo/{id}/complete-todo | TODOを完了する | セカンダリ | 対応中 |  |
| UIB-todo-dashboard.04-section.01-section.01-table.08 | 注意, 期限超過 | TODOを中止する | 行のリンク | GET /todo/{id}/cancel-todo | TODOを中止する | セカンダリ | 未着手, 対応中, 中断 |  |
| UIB-todo-dashboard.05-section.01-section.01-table.01 | 全体, すべてのTODO | TODOにコメントを追加する | 行のリンク | GET /todo/{id}/add-todo-comment | TODOにコメントを追加する | セカンダリ | いつも |  |
| UIB-todo-dashboard.05-section.01-section.01-table.02 | 全体, すべてのTODO | 作業項目を追加する | 行のリンク | GET /todo/{id}/add-todo-task | 作業項目を追加する | セカンダリ | いつも |  |
| UIB-todo-dashboard.05-section.01-section.01-table.03 | 全体, すべてのTODO | TODOを編集する | 行のリンク | GET /todo/{id}/edit-todo | TODOを編集する | セカンダリ | いつも |  |
| UIB-todo-dashboard.05-section.01-section.01-table.04 | 全体, すべてのTODO | TODOに着手する | 行のリンク | GET /todo/{id}/start-todo/confirm | TODOに着手する | セカンダリ | 未着手 |  |
| UIB-todo-dashboard.05-section.01-section.01-table.05 | 全体, すべてのTODO | TODOを中断する | 行のリンク | GET /todo/{id}/suspend-todo | TODOを中断する | セカンダリ | 対応中 |  |
| UIB-todo-dashboard.05-section.01-section.01-table.06 | 全体, すべてのTODO | TODOを再開する | 行のリンク | GET /todo/{id}/resume-todo | TODOを再開する | セカンダリ | 中断 |  |
| UIB-todo-dashboard.05-section.01-section.01-table.07 | 全体, すべてのTODO | TODOを完了する | 行のリンク | GET /todo/{id}/complete-todo | TODOを完了する | セカンダリ | 対応中 |  |
| UIB-todo-dashboard.05-section.01-section.01-table.08 | 全体, すべてのTODO | TODOを中止する | 行のリンク | GET /todo/{id}/cancel-todo | TODOを中止する | セカンダリ | 未着手, 対応中, 中断 |  |

## フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-todo-dashboard.02-filters | 入力条件 | GET / |  |  |  |
