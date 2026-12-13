<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOにコメントを追加する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-add-todo-comment`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-add-todo-comment | TODOにコメントを追加する | アクション画面 |  |  | TODO | TODOにコメントを追加する |  |
| SCR-add-todo-comment.input | TODOにコメントを追加する（入力） | 入力画面 | GET | /todo/{id}/add-todo-comment | TODO | TODOにコメントを追加する |  |
| SCR-add-todo-comment.confirm | TODOにコメントを追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-comment/confirm | TODO | TODOにコメントを追加する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-todo-comment.date | 記録日 | date | 年月日 | ● |
| PRM-add-todo-comment.body | コメント本文 | body | 操作の記録 | ● |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-todo-comment.date | 記録日 | date | 年月日 | ● |
| PRM-add-todo-comment.body | コメント本文 | body | 操作の記録 | ● |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-todo-comment.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-add-todo-comment.input.submit | TODOにコメントを追加する（入力） | 送信 |  | TODOにコメントを追加する（確認） |  |
| NAV-add-todo-comment.confirm.back | TODOにコメントを追加する（確認） | 戻る |  | TODOにコメントを追加する（入力） |  |
| NAV-add-todo-comment.confirm.execute | TODOにコメントを追加する（確認） | 確定 |  | 遷移元画面 | TODOにコメントを追加しました（{id}） |
