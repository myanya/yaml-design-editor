<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: タグを追加する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-add-tag`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-add-tag | タグを追加する | TagService | addTag | name |  | アクション「タグを追加する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 2 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 入力方法 |
|---|---|---|---|---|---|---|---|---|---|
| ARG-add-tag.name | name | タグ名 | name | 一行の文 | string | 必須 | 100 |  | 入力欄 |

## 処理フロー

| ID | No | 処理区分 | 内容 | テーブル | Mapper | メソッド | 実行条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-add-tag.01 | 01 | 採番 | ID を採番する（'TAG-' + 3 桁の連番。最大値 + 1） | tag | TagMapper | maxId |  |  |
| STP-add-tag.02 | 02 | 登録 | 1 行登録する | tag | TagMapper | insert |  |  |

## チェック

なし
