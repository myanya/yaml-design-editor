<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: カテゴリを追加する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-add-category`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-add-category | カテゴリを追加する | CategoryService | addCategory | name |  | アクション「カテゴリを追加する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 2 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 画面が引き継ぐ |
|---|---|---|---|---|---|---|---|---|---|
| ARG-add-category.name | name | カテゴリ名 | name | 一行の文 | string | 必須 | 100 |  |  |

## 処理フロー

| ID | No | 処理 | テーブル | Mapper | メソッド | 内容 | 実行する条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-add-category.01 | 01 | 採番 | category | CategoryMapper | maxId | ID を採番する（'CAT-' + 3 桁の連番。最大値 + 1） |  |  |
| STP-add-category.02 | 02 | 登録 | category | CategoryMapper | insert | 1 行登録する |  |  |

## チェック

なし
