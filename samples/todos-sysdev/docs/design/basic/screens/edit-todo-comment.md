<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: コメントを編集する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-edit-todo-comment`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-edit-todo-comment | コメントを編集する | アクション画面 |  |  | TODO | コメントを編集する |  |
| SCR-edit-todo-comment.input | コメントを編集する（入力） | 入力画面 | GET | /todo/{id}/edit-todo-comment | TODO | コメントを編集する |  |
| SCR-edit-todo-comment.confirm | コメントを編集する（確認） | 確認画面 | POST | /todo/{id}/edit-todo-comment/confirm | TODO | コメントを編集する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-edit-todo-comment.date | 記録日 | date | 年月日 |  |
| PRM-edit-todo-comment.body | コメント本文 | body | 操作の記録 |  |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-edit-todo-comment.date | 記録日 | date | 年月日 |  |
| PRM-edit-todo-comment.body | コメント本文 | body | 操作の記録 |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-edit-todo-comment.row | コメントの番号 | row | int | ● |
| PRM-edit-todo-comment.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-edit-todo-comment.input.submit | コメントを編集する（入力） | 送信 |  | コメントを編集する（確認） |  |
| NAV-edit-todo-comment.confirm.back | コメントを編集する（確認） | 戻る |  | コメントを編集する（入力） |  |
| NAV-edit-todo-comment.confirm.execute | コメントを編集する（確認） | 確定 |  | 遷移元画面 | コメントを編集しました（{id}） |
