<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOを編集する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-edit-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-edit-todo | TODOを編集する | アクション画面 |  |  | TODO | TODOを編集する |  |
| SCR-edit-todo.input | TODOを編集する（入力） | 入力画面 | GET | /todo/{id}/edit-todo | TODO | TODOを編集する |  |
| SCR-edit-todo.confirm | TODOを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo/confirm | TODO | TODOを編集する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-edit-todo.title | タイトル | title | 一行の文 |  |
| PRM-edit-todo.summary | 概要 | summary | 一行の文 |  |
| PRM-edit-todo.category | カテゴリ | category | カテゴリ参照 |  |
| PRM-edit-todo.tags | タグ | tags | タグ参照 |  |
| PRM-edit-todo.created_on | 作成日 | created_on | 年月日 |  |
| PRM-edit-todo.due_on | 期限 | due_on | 年月日 |  |
| PRM-edit-todo.details | 詳細 | details | 文章 |  |
| PRM-edit-todo.result | 結果・中止理由 | result | 文章 |  |
| PRM-edit-todo.clear | 値を消す | clear | object |  |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-edit-todo.title | タイトル | title | 一行の文 |  |
| PRM-edit-todo.summary | 概要 | summary | 一行の文 |  |
| PRM-edit-todo.category | カテゴリ | category | カテゴリ参照 |  |
| PRM-edit-todo.tags | タグ | tags | タグ参照 |  |
| PRM-edit-todo.created_on | 作成日 | created_on | 年月日 |  |
| PRM-edit-todo.due_on | 期限 | due_on | 年月日 |  |
| PRM-edit-todo.details | 詳細 | details | 文章 |  |
| PRM-edit-todo.result | 結果・中止理由 | result | 文章 |  |
| PRM-edit-todo.clear | 値を消す | clear | object |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-edit-todo.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-edit-todo.input.submit | TODOを編集する（入力） | 送信 |  | TODOを編集する（確認） |  |
| NAV-edit-todo.confirm.back | TODOを編集する（確認） | 戻る |  | TODOを編集する（入力） |  |
| NAV-edit-todo.confirm.execute | TODOを編集する（確認） | 確定 |  | 遷移元画面 | TODOを編集しました（{id}） |
