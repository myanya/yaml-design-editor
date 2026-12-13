<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: コメントを削除する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-delete-todo-comment`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-delete-todo-comment | コメントを削除する | アクション画面 |  |  | TODO | コメントを削除する |  |
| SCR-delete-todo-comment.confirm | コメントを削除する（確認） | 確認画面 | GET | /todo/{id}/delete-todo-comment/confirm | TODO | コメントを削除する |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-delete-todo-comment.row | コメントの番号 | row | int | ● |
| PRM-delete-todo-comment.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-delete-todo-comment.confirm.execute | コメントを削除する（確認） | 確定 |  | 遷移元画面 | コメントを削除しました（{id}） |
