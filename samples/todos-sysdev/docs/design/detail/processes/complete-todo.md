<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: TODOを完了する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-complete-todo`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-complete-todo | TODOを完了する | TodoService | completeTodo | id, date, result, version | checkCompleteTodo | アクション「TODOを完了する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 11 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 入力方法 |
|---|---|---|---|---|---|---|---|---|---|
| ARG-complete-todo.id | id | 対象の ID（TODO） |  | TODO番号 | id | 必須 |  |  | URL のパス（{id}） |
| ARG-complete-todo.date | date | 完了日 | date | 年月日 | date | 必須 |  |  | 入力欄 |
| ARG-complete-todo.result | result | 完了結果 | result | 操作の記録 | string | 必須 |  |  | 入力欄 |
| ARG-complete-todo.version | version | 版 | version | int | int | 必須 |  |  | hidden 項目（画面表示時に取得した値） |

## 処理フロー

| ID | No | 処理区分 | 内容 | テーブル | Mapper | メソッド | 実行条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-complete-todo.01 | 01 | 検索 | 主キー = :id で 1 行取得する | todo | TodoMapper | findById |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-complete-todo.02 | 02 | チェック | 状態チェック（status が実行できる状態か） |  |  |  |  |  |
| STP-complete-todo.03 | 03 | チェック | 前提条件「no-open-task」 | todo_task | TodoTaskMapper | countCompleteTodoNoOpenTask |  |  |
| STP-complete-todo.04 | 04 | チェック | 前提条件「version-unchanged」 |  |  |  |  |  |
| STP-complete-todo.05 | 05 | チェック | 制約「更新日は作成日以降であること」 |  |  |  |  |  |
| STP-complete-todo.06 | 06 | チェック | 制約「完了日は作成日以降であること」 |  |  |  |  |  |
| STP-complete-todo.07 | 07 | チェック | 制約「完了した TODO には完了日があること」 |  |  |  |  |  |
| STP-complete-todo.08 | 08 | チェック | 制約「完了したTODOには結果を記録すること」 |  |  |  |  |  |
| STP-complete-todo.09 | 09 | 更新 | id = :id の行を更新する | todo | TodoMapper | completeTodo |  |  |
| STP-complete-todo.10 | 10 | 登録 | 1 行登録する（seq は maxSeqTodoHistory で取得した最大値 + 1） | todo_history | TodoMapper | insertTodoHistory |  |  |
| STP-complete-todo.11 | 11 | チェック | 制約「完了したTODOには、済んでいない作業項目が無いこと」 | todo_task | TodoTaskMapper | countClosedHasNoOpenTask |  | RefusedException を投げ、トランザクションをロールバックする |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドのエラー表示先 | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-complete-todo.02 | 02 | 状態チェック | t（取得したレコード） |  | t.status が実行できる状態のどれか | Java（取得したレコードの状態） | DB 更新前 | 対応中 |  | 「{id}」は「{state}」なので、「TODOを完了する」はできません（できるのは「対応中」のとき） |
| STP-complete-todo.03 | 03 | 前提条件「no-open-task」 | —（SQL で件数を数える） |  | countCompleteTodoNoOpenTask の件数が 0 件であること | SQL（件数） | DB 更新前 |  |  | {id} には済んでいない作業項目があります（済にしてから完了します） |
| STP-complete-todo.04 | 04 | 前提条件「version-unchanged」 | t（取得したレコード） |  | t.version = :version | Java（取得したレコード） | DB 更新前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-complete-todo.05 | 05 | 制約「更新日は作成日以降であること」 | new（更新後の値） |  | new.updated_on >= new.created_on | Java（更新後の値） | DB 更新前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-complete-todo.06 | 06 | 制約「完了日は作成日以降であること」 | new（更新後の値） | new.completed_on IS NOT NULL | new.completed_on >= new.created_on | Java（更新後の値） | DB 更新前 |  | date | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| STP-complete-todo.07 | 07 | 制約「完了した TODO には完了日があること」 | new（更新後の値） | new.status = 'CLOSED', new.completed_on IS NULL | 対象の条件に当たれば違反 | Java（更新後の値） | DB 更新前 |  | date | 完了した TODO「{id}」に完了日がありません |
| STP-complete-todo.08 | 08 | 制約「完了したTODOには結果を記録すること」 | new（更新後の値） | new.status = 'CLOSED', new.result が空 | 対象の条件に当たれば違反 | Java（更新後の値） | DB 更新前 |  | result | 完了した TODO「{id}」に結果がありません |
| STP-complete-todo.11 | 11 | 制約「完了したTODOには、済んでいない作業項目が無いこと」 | —（SQL で件数を数える） |  | countClosedHasNoOpenTask の件数が 0 件であること | SQL（件数。DB 更新後） | DB 更新後（コミット前） |  |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
