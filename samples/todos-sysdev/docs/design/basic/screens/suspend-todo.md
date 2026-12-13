<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOを中断する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-suspend-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-suspend-todo | TODOを中断する | アクション画面 |  |  | TODO | TODOを中断する |  |
| SCR-suspend-todo.input | TODOを中断する（入力） | 入力画面 | GET | /todo/{id}/suspend-todo | TODO | TODOを中断する |  |
| SCR-suspend-todo.confirm | TODOを中断する（確認） | 確認画面 | POST | /todo/{id}/suspend-todo/confirm | TODO | TODOを中断する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-suspend-todo.date | 中断日 | date | 年月日 | ● |
| PRM-suspend-todo.reason | 中断理由 | reason | 操作の記録 | ● |
| PRM-suspend-todo.resume_on | 再開予定日 | resume_on | 年月日 |  |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-suspend-todo.date | 中断日 | date | 年月日 | ● |
| PRM-suspend-todo.reason | 中断理由 | reason | 操作の記録 | ● |
| PRM-suspend-todo.resume_on | 再開予定日 | resume_on | 年月日 |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-suspend-todo.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-suspend-todo.input.submit | TODOを中断する（入力） | 送信 |  | TODOを中断する（確認） |  |
| NAV-suspend-todo.confirm.back | TODOを中断する（確認） | 戻る |  | TODOを中断する（入力） |  |
| NAV-suspend-todo.confirm.execute | TODOを中断する（確認） | 確定 |  | 遷移元画面 | TODOを中断しました（{id}） |
