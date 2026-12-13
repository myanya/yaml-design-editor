<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: TODOを再開する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-resume-todo`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-resume-todo | TODOを再開する | アクション画面 |  |  | TODO | TODOを再開する |  |
| SCR-resume-todo.input | TODOを再開する（入力） | 入力画面 | GET | /todo/{id}/resume-todo | TODO | TODOを再開する |  |
| SCR-resume-todo.confirm | TODOを再開する（確認） | 確認画面 | POST | /todo/{id}/resume-todo/confirm | TODO | TODOを再開する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-resume-todo.date | 再開日 | date | 年月日 | ● |
| PRM-resume-todo.note | メモ | note | 文章 |  |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-resume-todo.date | 再開日 | date | 年月日 | ● |
| PRM-resume-todo.note | メモ | note | 文章 |  |

## hidden 項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-resume-todo.version | 版 | version | int | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-resume-todo.input.submit | TODOを再開する（入力） | 送信 |  | TODOを再開する（確認） |  |
| NAV-resume-todo.confirm.back | TODOを再開する（確認） | 戻る |  | TODOを再開する（入力） |  |
| NAV-resume-todo.confirm.execute | TODOを再開する（確認） | 確定 |  | 遷移元画面 | TODOを再開しました（{id}） |
