<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOを完了する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-complete-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-complete-todo | TODOを完了する | アクション画面 |  |  | TODO | TODOを完了する |  |
| SCR-complete-todo.input | TODOを完了する（入力） | 入力画面 | GET | /todo/{id}/complete-todo | TODO | TODOを完了する |  |
| SCR-complete-todo.confirm | TODOを完了する（確認） | 確認画面 | POST | /todo/{id}/complete-todo/confirm | TODO | TODOを完了する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-complete-todo.date | 完了日 | date | 年月日 | ● |
| PRM-complete-todo.result | 完了結果 | result | 操作の記録 | ● |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-complete-todo.date | 完了日 | date | 年月日 | ● |
| PRM-complete-todo.result | 完了結果 | result | 操作の記録 | ● |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-complete-todo.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-complete-todo.input.submit | TODOを完了する（入力） | 送信 |  | TODOを完了する（確認） |  |
| NAV-complete-todo.confirm.back | TODOを完了する（確認） | 戻る |  | TODOを完了する（入力） |  |
| NAV-complete-todo.confirm.execute | TODOを完了する（確認） | 確定 |  | 遷移元画面 | TODOを完了しました（{id}） |
