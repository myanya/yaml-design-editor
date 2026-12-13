<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: 作業項目を削除する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-delete-todo-task`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-delete-todo-task | 作業項目を削除する | アクション画面 |  |  | TODO | 作業項目を削除する |  |
| SCR-delete-todo-task.confirm | 作業項目を削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-task/confirm | TODO | 作業項目を削除する |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-delete-todo-task.row | 作業項目の番号 | row | int | ● |
| PRM-delete-todo-task.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-delete-todo-task.confirm.execute | 作業項目を削除する（確認） | 確定 |  | 遷移元画面 | 作業項目を削除しました（{id}） |
