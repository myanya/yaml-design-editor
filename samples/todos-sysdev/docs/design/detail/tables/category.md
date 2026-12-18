<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: category

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `TBL-category`

## 概要

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| TBL-category | category | カテゴリ | マスタ | 主テーブル |  | エンティティ「カテゴリ」 | 2 |

## カラム

| ID | No. | カラム名 | 論理名 | データ型 | NOT NULL | 主キー | 初期値 | 自動設定 | CHECK 制約 | 参照先 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| COL-category.id | 01 | id | ID | VARCHAR | ● | 1 |  |  |  |  |  |
| COL-category.name | 02 | name | カテゴリ名 | VARCHAR(100) | ● |  |  |  |  |  |  |

## 索引

なし

## 外部キー

なし
