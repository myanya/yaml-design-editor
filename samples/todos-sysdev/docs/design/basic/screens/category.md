<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: カテゴリ詳細

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-category`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-category | カテゴリ詳細 | 詳細画面 | GET | /category/{id} | カテゴリ |  |  |

## 表示項目

| ID | 名称 | キー | 型 | リンク先画面 |
|---|---|---|---|---|
| FLD-category.id | ID | id | カテゴリ番号 |  |
| FLD-category.name | カテゴリ名 | name | 一行の文 |  |

## テーブル

なし

## ボタン

なし

## 画面遷移

なし
