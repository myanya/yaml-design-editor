<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: コメントを削除する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-delete-todo-comment`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-delete-todo-comment | コメントを削除する | TodoService | deleteTodoComment | id, row, version |  | アクション「コメントを削除する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 5 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 入力方法 |
|---|---|---|---|---|---|---|---|---|---|
| ARG-delete-todo-comment.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |  |  | URL のパス（{id}） |
| ARG-delete-todo-comment.row | row | コメントの番号 | row | int | int | 必須 |  |  | 行のボタンの番号（URL のパラメータ。以降の画面では hidden 項目） |
| ARG-delete-todo-comment.version | version | 版 | version | int | int | 必須 |  |  | hidden 項目（画面表示時に取得した値） |

## 処理フロー

| ID | No | 処理区分 | 内容 | テーブル | Mapper | メソッド | 実行条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-delete-todo-comment.01 | 01 | 検索 | 主キー = :id で 1 行取得する | todo | TodoMapper | findById |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-delete-todo-comment.02 | 02 | チェック | 前提条件「version-unchanged」 |  |  |  |  |  |
| STP-delete-todo-comment.03 | 03 | チェック | 制約「更新日は作成日以降であること」 |  |  |  |  |  |
| STP-delete-todo-comment.04 | 04 | 削除 | todo_id = :id AND seq = :row の行を削除する | todo_comments | TodoMapper | deleteTodoCommentCommentsRow |  | 行が無ければ NotFoundException（error.notFound.todo.comments） |
| STP-delete-todo-comment.05 | 05 | 更新 | id = :id の行を更新する | todo | TodoMapper | deleteTodoComment |  |  |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドのエラー表示先 | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-delete-todo-comment.02 | 02 | 前提条件「version-unchanged」 | t（取得したレコード） |  | t.version = :version | Java（取得したレコード） | DB 更新前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-delete-todo-comment.03 | 03 | 制約「更新日は作成日以降であること」 | new（更新後の値） |  | new.updated_on >= new.created_on | Java（更新後の値） | DB 更新前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
