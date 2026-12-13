<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: 作業項目を済にする

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-todo-task.finish`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-todo-task.finish | 作業項目を済にする | アクション画面 |  |  | 作業項目 | 作業項目を済にする |  |
| SCR-todo-task.finish.confirm | 作業項目を済にする（確認） | 確認画面 | GET | /todo-task/{id}/todo-task.finish/confirm | 作業項目 | 作業項目を済にする |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-todo-task.finish.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-todo-task.finish.confirm.execute | 作業項目を済にする（確認） | 確定 |  | 遷移元画面 | 作業項目を済にしました（{id}） |
