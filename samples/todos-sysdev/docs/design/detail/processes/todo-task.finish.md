<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: 作業項目を済にする

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-todo-task.finish`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-todo-task.finish | 作業項目を済にする | TodoTaskService | todoTaskFinish | id, version |  | アクション「作業項目を済にする」 | 1 操作 1 トランザクション（全部書けたときだけ確定する） | 7 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 画面が引き継ぐ |
|---|---|---|---|---|---|---|---|---|---|
| ARG-todo-task.finish.id | id | 対象の ID（作業項目） |  | 作業項目番号 | id | 必須 |  |  |  |
| ARG-todo-task.finish.version | version | 版 | version | int | int | 必須 |  |  | 引き継ぐ（人は入力しない） |

## 処理フロー

| ID | No | 処理 | テーブル | Mapper | メソッド | 内容 | 実行する条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-todo-task.finish.01 | 01 | 検索 | todo_task | TodoTaskMapper | findById | 主キー = :id で 1 行取得する |  | 見つからなければ NotFoundException（error.notFound.todo-task） |
| STP-todo-task.finish.02 | 02 | 親の検索 | todo | TodoMapper | findById | 主キー = t.todo_id で親の行を 1 行取得する |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-todo-task.finish.03 | 03 | チェック |  |  |  | 前提条件「version-unchanged」 |  |  |
| STP-todo-task.finish.04 | 04 | チェック |  |  |  | 制約「更新日は作成日以降であること」 |  |  |
| STP-todo-task.finish.05 | 05 | 更新 | todo_task | TodoTaskMapper | todoTaskFinish | id = :id の行を更新する |  |  |
| STP-todo-task.finish.06 | 06 | 更新 | todo | TodoMapper | todoTaskFinish | id = t.todo_id の行を更新する |  |  |
| STP-todo-task.finish.07 | 07 | チェック | todo_task | TodoTaskMapper | countClosedHasNoOpenTask | 制約「完了したTODOには、済んでいない作業項目が無いこと」 |  | 例外（RefusedException）を投げ、書いたものをトランザクションごと取り消す |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドでもチェック | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-todo-task.finish.03 | 03 | 前提条件「version-unchanged」 | owner（読んだ親の行） |  | owner.version = :version | Java（読んだ親の行） | 書く前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-todo-task.finish.04 | 04 | 制約「更新日は作成日以降であること」 | new（書いた後の値） |  | new.updated_on >= new.created_on | Java（書いた後の値） | 書く前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-todo-task.finish.07 | 07 | 制約「完了したTODOには、済んでいない作業項目が無いこと」 | —（SQL で数える） |  | countClosedHasNoOpenTask で数え、0 件なら通す | SQL（件数。書いた後） | 書いた後 |  |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
