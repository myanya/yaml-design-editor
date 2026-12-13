<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOを中止する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-cancel-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-cancel-todo | TODOを中止する | アクション画面 |  |  | TODO | TODOを中止する |  |
| SCR-cancel-todo.input | TODOを中止する（入力） | 入力画面 | GET | /todo/{id}/cancel-todo | TODO | TODOを中止する |  |
| SCR-cancel-todo.confirm | TODOを中止する（確認） | 確認画面 | POST | /todo/{id}/cancel-todo/confirm | TODO | TODOを中止する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-cancel-todo.reason | 中止理由 | reason | 操作の記録 | ● |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-cancel-todo.reason | 中止理由 | reason | 操作の記録 | ● |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-cancel-todo.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-cancel-todo.input.submit | TODOを中止する（入力） | 送信 |  | TODOを中止する（確認） |  |
| NAV-cancel-todo.confirm.back | TODOを中止する（確認） | 戻る |  | TODOを中止する（入力） |  |
| NAV-cancel-todo.confirm.execute | TODOを中止する（確認） | 確定 |  | 遷移元画面 | TODOを中止しました（{id}） |
