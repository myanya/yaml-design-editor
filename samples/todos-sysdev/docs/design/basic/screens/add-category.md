<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: カテゴリを追加する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-add-category`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-add-category | カテゴリを追加する | アクション画面 |  |  | カテゴリ | カテゴリを追加する |  |
| SCR-add-category.input | カテゴリを追加する（入力） | 入力画面 | GET | /category/add-category | カテゴリ | カテゴリを追加する |  |
| SCR-add-category.confirm | カテゴリを追加する（確認） | 確認画面 | POST | /category/add-category/confirm | カテゴリ | カテゴリを追加する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-category.name | カテゴリ名 | name | 一行の文 | ● |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-category.name | カテゴリ名 | name | 一行の文 | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-add-category.input.submit | カテゴリを追加する（入力） | 送信 |  | カテゴリを追加する（確認） |  |
| NAV-add-category.confirm.back | カテゴリを追加する（確認） | 戻る |  | カテゴリを追加する（入力） |  |
| NAV-add-category.confirm.execute | カテゴリを追加する（確認） | 確定 |  | 遷移元画面 | カテゴリを追加しました（{id}） |
