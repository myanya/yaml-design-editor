<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: todo_tags

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `TBL-todo_tags`

## 概要

| ID | テーブル名 | 論理名 | テーブル区分 | 種別 | 親テーブル | 生成元 | カラム数 |
|---|---|---|---|---|---|---|---|
| TBL-todo_tags | todo_tags | TODOのタグ | トランザクション | 明細テーブル | todo | 項目「タグ」 | 3 |

## カラム

| ID | No. | カラム名 | 論理名 | データ型 | NOT NULL | 主キー | 初期値 | 自動設定 | CHECK 制約 | 参照先 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| COL-todo_tags.todo_id | 01 | todo_id | TODOのID | VARCHAR | ● | 1 |  |  |  | todo.id | 配列・マップを持つエンティティの行の ID（親のテーブルの主キーを参照する） |
| COL-todo_tags.seq | 02 | seq | 並び順 | INTEGER | ● | 2 |  |  |  |  | 業務モデルの配列の中の順（1 から） |
| COL-todo_tags.tag_id | 03 | tag_id | タグ | VARCHAR | ● |  |  |  |  | tag.id |  |

## 索引

| ID | 索引名 | 一意 | カラム | 作成理由 |
|---|---|---|---|---|
| IDX-ux_todo_tags_tag_id | ux_todo_tags_tag_id | ● | todo_id 昇順, tag_id 昇順 | 項目「タグ」の重複禁止 |
| IDX-ix_todo_tags_tag_id | ix_todo_tags_tag_id |  | tag_id 昇順 | 外部キー fk_todo_tags_tag_id の参照元の検索 |

## 外部キー

| ID | 制約名 | カラム | 参照先テーブル | 参照先カラム | 削除時の動作 |
|---|---|---|---|---|---|
| FK-fk_todo_tags_todo | fk_todo_tags_todo | todo_id | todo | id | CASCADE（親の行と一緒に削除） |
| FK-fk_todo_tags_tag_id | fk_todo_tags_tag_id | tag_id | tag | id | 指定なし |
