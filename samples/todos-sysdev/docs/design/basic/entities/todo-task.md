<!-- 生成物（レポート basic-entity-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エンティティ定義書: 作業項目

[【基本設計】エンティティ定義一覧](../entities.md) ／ 設計項目ID `ENT-todo-task`

## 概要

| ID | 名称 | ドメイン | 区分 | 親エンティティ | 項目の数 | アクションの数 | 説明 |
|---|---|---|---|---|---|---|---|
| ENT-todo-task | 作業項目 | TODO | トランザクション | TODO | 3 | 2 | TODO を小分けにした作業です。TODO の中にだけあり、済んでいない作業項目があるうちは TODO を完了できません。 |

## ID の採番

| 項目 | 値 |
|---|---|
| ID項目 | FLD-todo-task.id |
| 接頭辞 | {id}-S（owner の値で穴を埋める） |
| 桁 | 2 |
| ID形式の説明 | 親の ID に「-S」と 2 桁の番号を続ける（使われている番号の次） |

## 項目

| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
| FLD-todo-task.id | 01 | ID | id | 作業項目番号 | ● |  |  | 追加すると自動で振ります（例 TODO-002-S01）。 |
| FLD-todo-task.title | 02 | 作業 | title | 一行の文 | ● | 100 文字まで |  |  |
| FLD-todo-task.done | 03 | 済 | done | boolean | ● |  | false |  |

## 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

| ID | 項番 | 項目 | 名称 | 作業項目を追加する | 作業項目を済にする |
|---|---|---|---|---|---|
| FLD-todo-task.id | 01 | id | ID | C |  |
| FLD-todo-task.title | 02 | title | 作業 | C |  |
| FLD-todo-task.done | 03 | done | 済 | C | U |

## 子要素 × アクション（C＝追加する・U＝更新する・D＝削除する）

なし
