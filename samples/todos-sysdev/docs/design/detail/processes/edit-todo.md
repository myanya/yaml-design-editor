<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: TODOを編集する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-edit-todo`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-edit-todo | TODOを編集する | TodoService | editTodo | id, title, summary, category, tags, createdOn, dueOn, details, result, clear, version | checkEditTodo | アクション「TODOを編集する」 | 1 操作 1 トランザクション（全部書けたときだけ確定する） | 10 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 画面が引き継ぐ |
|---|---|---|---|---|---|---|---|---|---|
| ARG-edit-todo.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |  |  |  |
| ARG-edit-todo.title | title | タイトル | title | 一行の文 | string |  | 100 |  |  |
| ARG-edit-todo.summary | summary | 概要 | summary | 一行の文 | string |  | 100 |  |  |
| ARG-edit-todo.category | category | カテゴリ | category | カテゴリ参照 | ref |  |  | カテゴリ |  |
| ARG-edit-todo.tags | tags | タグ | tags | タグ参照 の配列 | array |  |  | タグ |  |
| ARG-edit-todo.createdOn | createdOn | 作成日 | created_on | 年月日 | date |  |  |  |  |
| ARG-edit-todo.dueOn | dueOn | 期限 | due_on | 年月日 | date |  |  |  |  |
| ARG-edit-todo.details | details | 詳細 | details | 文章 | string |  |  |  |  |
| ARG-edit-todo.result | result | 結果・中止理由 | result | 文章 | string |  |  |  |  |
| ARG-edit-todo.clear | clear | 値を消す | clear |  | object |  |  |  |  |
| ARG-edit-todo.version | version | 版 | version | int | int | 必須 |  |  | 引き継ぐ（人は入力しない） |

## 処理フロー

| ID | No | 処理 | テーブル | Mapper | メソッド | 内容 | 実行する条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-edit-todo.01 | 01 | 検索 | todo | TodoMapper | findById | 主キー = :id で 1 行取得する |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-edit-todo.02 | 02 | チェック |  |  |  | 前提条件「version-unchanged」 |  |  |
| STP-edit-todo.03 | 03 | チェック |  |  |  | 制約「期限は作成日以降であること」 |  |  |
| STP-edit-todo.04 | 04 | チェック |  |  |  | 制約「更新日は作成日以降であること」 |  |  |
| STP-edit-todo.05 | 05 | チェック |  |  |  | 制約「完了日は作成日以降であること」 |  |  |
| STP-edit-todo.06 | 06 | チェック |  |  |  | 制約「完了したTODOには結果を記録すること」 |  |  |
| STP-edit-todo.07 | 07 | 更新 | todo | TodoMapper | editTodo | id = :id の行を更新する |  |  |
| STP-edit-todo.08 | 08 | 削除 | todo_tags | TodoMapper | deleteTodoTags | todo_id = :id の行をすべて削除する | :tags があるとき |  |
| STP-edit-todo.09 | 09 | 登録 | todo_tags | TodoMapper | insertTodoTags | :tags の要素ごとに 1 行登録する（seq は要素の順番。1 から） | :tags があるとき |  |
| STP-edit-todo.10 | 10 | 削除 | todo_tags | TodoMapper | deleteTodoTags | todo_id = :id の行をすべて削除する | :clear.tags が true のとき |  |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドでもチェック | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-edit-todo.02 | 02 | 前提条件「version-unchanged」 | t（読んだ行） |  | t.version = :version | Java（読んだ行） | 書く前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-edit-todo.03 | 03 | 制約「期限は作成日以降であること」 | new（書いた後の値） | new.due_on IS NOT NULL | new.due_on >= new.created_on | Java（書いた後の値） | 書く前 |  | する（エラーを表示する入力: dueOn） | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| STP-edit-todo.04 | 04 | 制約「更新日は作成日以降であること」 | new（書いた後の値） |  | new.updated_on >= new.created_on | Java（書いた後の値） | 書く前 |  | する（エラーを表示する入力: createdOn） | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-edit-todo.05 | 05 | 制約「完了日は作成日以降であること」 | new（書いた後の値） | new.completed_on IS NOT NULL | new.completed_on >= new.created_on | Java（書いた後の値） | 書く前 |  | する（エラーを表示する入力: createdOn） | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| STP-edit-todo.06 | 06 | 制約「完了したTODOには結果を記録すること」 | new（書いた後の値） | new.status = 'CLOSED', new.result が空 | 対象の条件に当たれば違反 | Java（書いた後の値） | 書く前 |  | する（エラーを表示する入力: result） | 完了した TODO「{id}」に結果がありません |
