<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: カテゴリ詳細

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-category`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-category | カテゴリ詳細 | 詳細画面 | GET | /category/{id} | category/detail | 広い（l） | CategoryMapper.findDetail |  |  |

## 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-category.02-facts.01 |  | ID | 表示項目 | id |  |  |  |  |  |  |  |  |
| UIF-category.02-facts.02 |  | カテゴリ名 | 表示項目 | name |  |  |  |  |  |  |  |  |

## ボタン・リンク

なし
