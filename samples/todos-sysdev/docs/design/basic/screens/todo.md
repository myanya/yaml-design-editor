<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODO詳細

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-todo | TODO詳細 | 詳細画面 | GET | /todo/{id} | TODO |  |  |

## 表示項目

| ID | 名称 | キー | 型 | リンク先画面 |
|---|---|---|---|---|
| FLD-todo.id | ID | id | TODO番号 |  |
| FLD-todo.title | タイトル | title | 一行の文 |  |
| FLD-todo.summary | 概要 | summary | 一行の文 |  |
| FLD-todo.category | カテゴリ | category | カテゴリ参照 | カテゴリ詳細 |
| FLD-todo.tags | タグ | tags | タグ参照 | タグ詳細 |
| FLD-todo.follows | 元のTODO | follows | TODO参照 | TODO詳細 |
| FLD-todo.status | ステータス | status | ステータス |  |
| FLD-todo.created_on | 作成日 | created_on | 年月日 |  |
| FLD-todo.updated_on | 更新日 | updated_on | 年月日 |  |
| FLD-todo.due_on | 期限 | due_on | 年月日 |  |
| FLD-todo.completed_on | 完了日 | completed_on | 年月日 |  |
| FLD-todo.details | 詳細 | details | 文章 |  |
| FLD-todo.result | 結果 | result | 文章 |  |

## テーブル

| ID | 名称 | キー | 子エンティティ | 行ボタン |
|---|---|---|---|---|
| SEC-todo.comments | コメント一覧 | comments |  | コメントを編集する, コメントを削除する |
| SEC-todo.history | 状態の履歴 | history |  |  |
| SEC-todo.tasks | 作業項目 | tasks | 作業項目 | 作業項目を済にする, 作業項目を削除する |

## ボタン

| ID | ボタン名 | アクション | 遷移先画面 |
|---|---|---|---|
| BTN-todo.add-todo-comment | TODOにコメントを追加する | TODOにコメントを追加する | TODOにコメントを追加する（入力） |
| BTN-todo.add-todo-task | 作業項目を追加する | 作業項目を追加する | 作業項目を追加する（入力） |
| BTN-todo.edit-todo | TODOを編集する | TODOを編集する | TODOを編集する（入力） |
| BTN-todo.start-todo | TODOに着手する | TODOに着手する | TODOに着手する（確認） |
| BTN-todo.suspend-todo | TODOを中断する | TODOを中断する | TODOを中断する（入力） |
| BTN-todo.resume-todo | TODOを再開する | TODOを再開する | TODOを再開する（入力） |
| BTN-todo.complete-todo | TODOを完了する | TODOを完了する | TODOを完了する（入力） |
| BTN-todo.cancel-todo | TODOを中止する | TODOを中止する | TODOを中止する（入力） |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-todo.category.link | TODO詳細 | 項目リンク | カテゴリ | カテゴリ詳細 |  |
| NAV-todo.tags.link | TODO詳細 | 項目リンク | タグ | タグ詳細 |  |
| NAV-todo.follows.link | TODO詳細 | 項目リンク | 元のTODO | TODO詳細 |  |
| NAV-todo.add-todo-comment | TODO詳細 | ボタン | TODOにコメントを追加する | TODOにコメントを追加する（入力） |  |
| NAV-todo.add-todo-task | TODO詳細 | ボタン | 作業項目を追加する | 作業項目を追加する（入力） |  |
| NAV-todo.edit-todo | TODO詳細 | ボタン | TODOを編集する | TODOを編集する（入力） |  |
| NAV-todo.start-todo | TODO詳細 | ボタン | TODOに着手する | TODOに着手する（確認） |  |
| NAV-todo.suspend-todo | TODO詳細 | ボタン | TODOを中断する | TODOを中断する（入力） |  |
| NAV-todo.resume-todo | TODO詳細 | ボタン | TODOを再開する | TODOを再開する（入力） |  |
| NAV-todo.complete-todo | TODO詳細 | ボタン | TODOを完了する | TODOを完了する（入力） |  |
| NAV-todo.cancel-todo | TODO詳細 | ボタン | TODOを中止する | TODOを中止する（入力） |  |
| NAV-todo.comments.edit-todo-comment | TODO詳細 | 行ボタン | コメントを編集する | コメントを編集する（入力） |  |
| NAV-todo.comments.delete-todo-comment | TODO詳細 | 行ボタン | コメントを削除する | コメントを削除する（確認） |  |
| NAV-todo.tasks.todo-task.finish | TODO詳細 | 行ボタン | 作業項目を済にする | 作業項目を済にする（確認） |  |
| NAV-todo.tasks.delete-todo-task | TODO詳細 | 行ボタン | 作業項目を削除する | 作業項目を削除する（確認） |  |
