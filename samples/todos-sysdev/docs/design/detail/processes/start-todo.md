<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: TODOに着手する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-start-todo`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-start-todo | TODOに着手する | TodoService | startTodo | id, version |  | アクション「TODOに着手する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 7 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 入力方法 |
|---|---|---|---|---|---|---|---|---|---|
| ARG-start-todo.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |  |  | URL のパス（{id}） |
| ARG-start-todo.version | version | 版 | version | int | int | 必須 |  |  | hidden 項目（画面表示時に取得した値） |

## 処理フロー

| ID | No | 処理区分 | 内容 | テーブル | Mapper | メソッド | 実行条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-start-todo.01 | 01 | 検索 | 主キー = :id で 1 行取得する | todo | TodoMapper | findById |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-start-todo.02 | 02 | チェック | 状態チェック（status が実行できる状態か） |  |  |  |  |  |
| STP-start-todo.03 | 03 | チェック | 前提条件「version-unchanged」 |  |  |  |  |  |
| STP-start-todo.04 | 04 | チェック | 制約「更新日は作成日以降であること」 |  |  |  |  |  |
| STP-start-todo.05 | 05 | チェック | 制約「完了以外のTODOには完了日を残さないこと」 |  |  |  |  |  |
| STP-start-todo.06 | 06 | 更新 | id = :id の行を更新する | todo | TodoMapper | startTodo |  |  |
| STP-start-todo.07 | 07 | 登録 | 1 行登録する（seq は maxSeqTodoHistory で取得した最大値 + 1） | todo_history | TodoMapper | insertTodoHistory |  |  |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドのエラー表示先 | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-start-todo.02 | 02 | 状態チェック | t（取得したレコード） |  | t.status が実行できる状態のどれか | Java（取得したレコードの状態） | DB 更新前 | 未着手 |  | 「{id}」は「{state}」なので、「TODOに着手する」はできません（できるのは「未着手」のとき） |
| STP-start-todo.03 | 03 | 前提条件「version-unchanged」 | t（取得したレコード） |  | t.version = :version | Java（取得したレコード） | DB 更新前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-start-todo.04 | 04 | 制約「更新日は作成日以降であること」 | new（更新後の値） |  | new.updated_on >= new.created_on | Java（更新後の値） | DB 更新前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-start-todo.05 | 05 | 制約「完了以外のTODOには完了日を残さないこと」 | new（更新後の値） | new.status <> 'CLOSED', new.completed_on IS NOT NULL | 対象の条件に当たれば違反 | Java（更新後の値） | DB 更新前 |  |  | 完了していない TODO「{id}」に完了日が残っています |
