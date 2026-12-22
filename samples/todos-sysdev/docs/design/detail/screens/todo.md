<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: TODO詳細

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-todo | TODO詳細 | 詳細画面 | GET | /todo/{id} | todo/detail | 広い（l） | TodoMapper.findDetail |  |  |

## 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-todo.02-facts.01 |  | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-todo.02-facts.02 |  | タイトル | 表示項目 | title |  |  |  |  |  |  |  |  |
| UIF-todo.02-facts.03 |  | 概要 | 表示項目 | summary |  |  |  |  |  |  |  |  |
| UIF-todo.02-facts.04 |  | カテゴリ | 表示項目 | category |  |  |  |  |  |  | カテゴリ詳細（name を表示） |  |
| UIF-todo.02-facts.05 |  | タグ | 表示項目 | tags |  |  |  |  |  |  | タグ詳細（name を表示） |  |
| UIF-todo.02-facts.06 |  | 元のTODO | 表示項目 | follows |  |  |  |  |  |  | TODO詳細（title を表示） |  |
| UIF-todo.02-facts.07 |  | ステータス | 表示項目 | status |  |  |  |  |  | OPEN＝未着手, IN_PROGRESS＝対応中, SUSPENDED＝中断, CLOSED＝完了, CANCELED＝中止 |  |  |
| UIF-todo.02-facts.08 |  | 作成日 | 表示項目 | created_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.02-facts.09 |  | 更新日 | 表示項目 | updated_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.02-facts.10 |  | 期限 | 表示項目 | due_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.02-facts.11 |  | 完了日 | 表示項目 | completed_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.02-facts.12 |  | 詳細 | 表示項目 | details |  |  |  |  |  | 改行を残す |  |  |
| UIF-todo.02-facts.13 |  | 結果 | 表示項目 | result |  |  |  |  |  | 改行を残す |  |  |
| UIF-todo.03-section.01-table.01 | コメント一覧 | 日付 | 表の列 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.03-section.01-table.02 | コメント一覧 | コメント本文 | 表の列 | body |  |  |  |  |  | 改行を残す |  |  |
| UIF-todo.04-section.01-table.01 | 状態の履歴 | 日付 | 表の列 | date |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.04-section.01-table.02 | 状態の履歴 | 操作 | 表の列 | action |  |  |  |  |  | register-todo＝TODOを登録する, start-todo＝TODOに着手する, complete-todo＝TODOを完了する, suspend-todo＝TODOを中断する, resume-todo＝TODOを再開する, cancel-todo＝TODOを中止する |  |  |
| UIF-todo.04-section.01-table.03 | 状態の履歴 | 前の状態 | 表の列 | from |  |  |  |  |  | OPEN＝未着手, IN_PROGRESS＝対応中, SUSPENDED＝中断, CLOSED＝完了, CANCELED＝中止 |  |  |
| UIF-todo.04-section.01-table.04 | 状態の履歴 | 後の状態 | 表の列 | to |  |  |  |  |  | OPEN＝未着手, IN_PROGRESS＝対応中, SUSPENDED＝中断, CLOSED＝完了, CANCELED＝中止 |  |  |
| UIF-todo.04-section.01-table.05 | 状態の履歴 | 理由 | 表の列 | note |  |  |  |  |  | 改行を残す |  |  |
| UIF-todo.04-section.01-table.06 | 状態の履歴 | 再開予定日 | 表の列 | resume_on |  |  |  |  | yyyy年M月d日 |  |  |  |
| UIF-todo.05-section.01-table.01 | 作業項目 | ID | 表の列 | id |  |  |  |  |  |  |  |  |
| UIF-todo.05-section.01-table.02 | 作業項目 | 作業 | 表の列 | title |  |  |  |  |  |  |  |  |
| UIF-todo.05-section.01-table.03 | 作業項目 | 済 | 表の列 | done |  |  |  |  |  | true＝済, false＝未 |  |  |

## ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-todo.03-section.01-table.01 | コメント一覧 | コメントを編集する | 行のリンク | GET /todo/{id}/edit-todo-comment | コメントを編集する | セカンダリ | いつも | 行の seq（パラメータ row） |
| UIB-todo.03-section.01-table.02 | コメント一覧 | コメントを削除する | 行のリンク | GET /todo/{id}/delete-todo-comment/confirm | コメントを削除する | セカンダリ | いつも | 行の seq（パラメータ row） |
| UIB-todo.05-section.01-table.01 | 作業項目 | 作業項目を済にする | 行のリンク | GET /todo-task/{id}/todo-task.finish/confirm | 作業項目を済にする | セカンダリ | いつも |  |
| UIB-todo.05-section.01-table.02 | 作業項目 | 作業項目を削除する | 行のリンク | GET /todo/{id}/delete-todo-task/confirm | 作業項目を削除する | セカンダリ | いつも | 行の seq（パラメータ row） |
| UIB-todo.06-actions.01 | 画面 | TODOにコメントを追加する | リンク | GET /todo/{id}/add-todo-comment | TODOにコメントを追加する | セカンダリ | いつも |  |
| UIB-todo.06-actions.02 | 画面 | 作業項目を追加する | リンク | GET /todo/{id}/add-todo-task | 作業項目を追加する | セカンダリ | いつも |  |
| UIB-todo.06-actions.03 | 画面 | TODOを編集する | リンク | GET /todo/{id}/edit-todo | TODOを編集する | セカンダリ | いつも |  |
| UIB-todo.06-actions.04 | 画面 | TODOに着手する | リンク | GET /todo/{id}/start-todo/confirm | TODOに着手する | セカンダリ | 未着手 |  |
| UIB-todo.06-actions.05 | 画面 | TODOを中断する | リンク | GET /todo/{id}/suspend-todo | TODOを中断する | セカンダリ | 対応中 |  |
| UIB-todo.06-actions.06 | 画面 | TODOを再開する | リンク | GET /todo/{id}/resume-todo | TODOを再開する | セカンダリ | 中断 |  |
| UIB-todo.06-actions.07 | 画面 | TODOを完了する | リンク | GET /todo/{id}/complete-todo | TODOを完了する | セカンダリ | 対応中 |  |
| UIB-todo.06-actions.08 | 画面 | TODOを中止する | リンク | GET /todo/{id}/cancel-todo | TODOを中止する | セカンダリ | 未着手, 対応中, 中断 |  |
