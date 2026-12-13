<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: 作業項目を追加する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-add-todo-task`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-add-todo-task | 作業項目を追加する | アクション画面 |  |  | TODO | 作業項目を追加する |  |
| SCR-add-todo-task.input | 作業項目を追加する（入力） | 入力画面 | GET | /todo/{id}/add-todo-task | TODO | 作業項目を追加する |  |
| SCR-add-todo-task.confirm | 作業項目を追加する（確認） | 確認画面 | POST | /todo/{id}/add-todo-task/confirm | TODO | 作業項目を追加する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-todo-task.title | 作業 | title | 一行の文 | ● |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-todo-task.title | 作業 | title | 一行の文 | ● |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-todo-task.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-add-todo-task.input.submit | 作業項目を追加する（入力） | 送信 |  | 作業項目を追加する（確認） |  |
| NAV-add-todo-task.confirm.back | 作業項目を追加する（確認） | 戻る |  | 作業項目を追加する（入力） |  |
| NAV-add-todo-task.confirm.execute | 作業項目を追加する（確認） | 確定 |  | 遷移元画面 | 作業項目を追加しました（{id}） |
