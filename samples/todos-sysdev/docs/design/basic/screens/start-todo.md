<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOに着手する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-start-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-start-todo | TODOに着手する | アクション画面 |  |  | TODO | TODOに着手する |  |
| SCR-start-todo.confirm | TODOに着手する（確認） | 確認画面 | GET | /todo/{id}/start-todo/confirm | TODO | TODOに着手する |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-start-todo.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-start-todo.confirm.execute | TODOに着手する（確認） | 確定 |  | 遷移元画面 | TODOに着手しました（{id}） |
