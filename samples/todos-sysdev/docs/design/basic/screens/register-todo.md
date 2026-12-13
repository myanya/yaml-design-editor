<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOを登録する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-register-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-register-todo | TODOを登録する | アクション画面 |  |  | TODO | TODOを登録する |  |
| SCR-register-todo.input | TODOを登録する（入力） | 入力画面 | GET | /todo/register-todo | TODO | TODOを登録する |  |
| SCR-register-todo.confirm | TODOを登録する（確認） | 確認画面 | POST | /todo/register-todo/confirm | TODO | TODOを登録する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-register-todo.title | タイトル | title | 一行の文 | ● |
| PRM-register-todo.summary | 概要 | summary | 一行の文 | ● |
| PRM-register-todo.category | カテゴリ | category | カテゴリ参照 |  |
| PRM-register-todo.tags | タグ | tags | タグ参照 |  |
| PRM-register-todo.follows | 元のTODO | follows | TODO参照 |  |
| PRM-register-todo.due | 期限 | due | 年月日 |  |
| PRM-register-todo.details | 詳細 | details | 文章 |  |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-register-todo.title | タイトル | title | 一行の文 | ● |
| PRM-register-todo.summary | 概要 | summary | 一行の文 | ● |
| PRM-register-todo.category | カテゴリ | category | カテゴリ参照 |  |
| PRM-register-todo.tags | タグ | tags | タグ参照 |  |
| PRM-register-todo.follows | 元のTODO | follows | TODO参照 |  |
| PRM-register-todo.due | 期限 | due | 年月日 |  |
| PRM-register-todo.details | 詳細 | details | 文章 |  |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-register-todo.input.submit | TODOを登録する（入力） | 送信 |  | TODOを登録する（確認） |  |
| NAV-register-todo.confirm.back | TODOを登録する（確認） | 戻る |  | TODOを登録する（入力） |  |
| NAV-register-todo.confirm.execute | TODOを登録する（確認） | 確定 |  | 遷移元画面 | TODOを登録しました（{id}） |
