<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOダッシュボード

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-todo-dashboard`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-todo-dashboard | TODOダッシュボード | 一覧画面 | GET | / |  |  | 業務の流れで状態ごとの件数と、いま操作できるTODOを示します。気になる状況の件数を選び、一覧のIDから詳細と操作へ進みます。期限超過は未完了で期限が基準日より前のTODOです。 |

## フィルタ

| ID | 名称 | キー | 型 | 複数選択 |
|---|---|---|---|---|
| FLT-todo-dashboard.tags | タグ | tags | タグ参照 | ● |
| FLT-todo-dashboard.category | カテゴリ | category | カテゴリ参照 |  |

## セクション

| ID | 名称 | 行リンクの遷移先 | セルリンクの遷移先 | 行ボタン |
|---|---|---|---|---|
| SEC-todo-dashboard.overdue | 期限超過 | TODO詳細 |  | TODOにコメントを追加する, 作業項目を追加する, TODOを編集する, TODOに着手する, TODOを中断する, TODOを再開する, TODOを完了する, TODOを中止する |
| SEC-todo-dashboard.all | すべてのTODO | TODO詳細 |  | TODOにコメントを追加する, 作業項目を追加する, TODOを編集する, TODOに着手する, TODOを中断する, TODOを再開する, TODOを完了する, TODOを中止する |
| SEC-todo-dashboard.categories | カテゴリ別の状況 |  | TODOダッシュボード |  |
| SEC-todo-dashboard.tags | タグ別の状況 |  | TODOダッシュボード |  |
| SEC-todo-dashboard.categories-master | カテゴリ一覧 | カテゴリ詳細 |  |  |
| SEC-todo-dashboard.tags-master | タグ一覧 | タグ詳細 |  |  |

## ボタン

| ID | ボタン名 | アクション | 遷移先画面 |
|---|---|---|---|
| BTN-todo-dashboard.register-todo | TODOを登録する | TODOを登録する | TODOを登録する（入力） |
| BTN-todo-dashboard.add-category | カテゴリを追加する | カテゴリを追加する | カテゴリを追加する（入力） |
| BTN-todo-dashboard.add-tag | タグを追加する | タグを追加する | タグを追加する（入力） |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-todo-dashboard.overdue.link | TODOダッシュボード | 行リンク | 期限超過 | TODO詳細 |  |
| NAV-todo-dashboard.all.link | TODOダッシュボード | 行リンク | すべてのTODO | TODO詳細 |  |
| NAV-todo-dashboard.categories.cell | TODOダッシュボード | セルリンク | カテゴリ別の状況 | TODOダッシュボード |  |
| NAV-todo-dashboard.tags.cell | TODOダッシュボード | セルリンク | タグ別の状況 | TODOダッシュボード |  |
| NAV-todo-dashboard.categories-master.link | TODOダッシュボード | 行リンク | カテゴリ一覧 | カテゴリ詳細 |  |
| NAV-todo-dashboard.tags-master.link | TODOダッシュボード | 行リンク | タグ一覧 | タグ詳細 |  |
| NAV-todo-dashboard.register-todo | TODOダッシュボード | ボタン | TODOを登録する | TODOを登録する（入力） |  |
| NAV-todo-dashboard.add-category | TODOダッシュボード | ボタン | カテゴリを追加する | カテゴリを追加する（入力） |  |
| NAV-todo-dashboard.add-tag | TODOダッシュボード | ボタン | タグを追加する | タグを追加する（入力） |  |
| NAV-todo-dashboard.overdue.add-todo-comment | TODOダッシュボード | 行ボタン | TODOにコメントを追加する | TODOにコメントを追加する（入力） |  |
| NAV-todo-dashboard.overdue.add-todo-task | TODOダッシュボード | 行ボタン | 作業項目を追加する | 作業項目を追加する（入力） |  |
| NAV-todo-dashboard.overdue.edit-todo | TODOダッシュボード | 行ボタン | TODOを編集する | TODOを編集する（入力） |  |
| NAV-todo-dashboard.overdue.start-todo | TODOダッシュボード | 行ボタン | TODOに着手する | TODOに着手する（確認） |  |
| NAV-todo-dashboard.overdue.suspend-todo | TODOダッシュボード | 行ボタン | TODOを中断する | TODOを中断する（入力） |  |
| NAV-todo-dashboard.overdue.resume-todo | TODOダッシュボード | 行ボタン | TODOを再開する | TODOを再開する（入力） |  |
| NAV-todo-dashboard.overdue.complete-todo | TODOダッシュボード | 行ボタン | TODOを完了する | TODOを完了する（入力） |  |
| NAV-todo-dashboard.overdue.cancel-todo | TODOダッシュボード | 行ボタン | TODOを中止する | TODOを中止する（入力） |  |
| NAV-todo-dashboard.all.add-todo-comment | TODOダッシュボード | 行ボタン | TODOにコメントを追加する | TODOにコメントを追加する（入力） |  |
| NAV-todo-dashboard.all.add-todo-task | TODOダッシュボード | 行ボタン | 作業項目を追加する | 作業項目を追加する（入力） |  |
| NAV-todo-dashboard.all.edit-todo | TODOダッシュボード | 行ボタン | TODOを編集する | TODOを編集する（入力） |  |
| NAV-todo-dashboard.all.start-todo | TODOダッシュボード | 行ボタン | TODOに着手する | TODOに着手する（確認） |  |
| NAV-todo-dashboard.all.suspend-todo | TODOダッシュボード | 行ボタン | TODOを中断する | TODOを中断する（入力） |  |
| NAV-todo-dashboard.all.resume-todo | TODOダッシュボード | 行ボタン | TODOを再開する | TODOを再開する（入力） |  |
| NAV-todo-dashboard.all.complete-todo | TODOダッシュボード | 行ボタン | TODOを完了する | TODOを完了する（入力） |  |
| NAV-todo-dashboard.all.cancel-todo | TODOダッシュボード | 行ボタン | TODOを中止する | TODOを中止する（入力） |  |
