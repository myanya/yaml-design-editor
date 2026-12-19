<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: TODOを中断する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-suspend-todo`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-suspend-todo | TODOを中断する | TodoService | suspendTodo | id, date, reason, resumeOn, version | checkSuspendTodo | アクション「TODOを中断する」 | 1 操作 1 トランザクション（全部書けたときだけ確定する） | 8 |

## 入力パラメータ

| ID | パラメータ名 | 名称 | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 画面が引き継ぐ |
|---|---|---|---|---|---|---|---|---|
| PRM-suspend-todo.date | date | 中断日 | 年月日 | date | 必須 |  |  |  |
| PRM-suspend-todo.reason | reason | 中断理由 | 操作の記録 | string | 必須 |  |  |  |
| PRM-suspend-todo.resume_on | resume_on | 再開予定日 | 年月日 | date |  |  |  |  |
| PRM-suspend-todo.version | version | 版 | int | int | 必須 |  |  | 引き継ぐ（人は入力しない） |

## 処理フロー

| ID | No | 処理 | テーブル | Mapper | メソッド | 内容 | 実行する条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-suspend-todo.01 | 01 | 検索 | todo | TodoMapper | findById | 主キー = :id で 1 行取得する |  | 見つからなければ NotFoundException（error.notFound.todo） |
| STP-suspend-todo.02 | 02 | チェック |  |  |  | 状態チェック（status が実行できる状態か） |  |  |
| STP-suspend-todo.03 | 03 | チェック |  |  |  | 前提条件「version-unchanged」 |  |  |
| STP-suspend-todo.04 | 04 | チェック |  |  |  | 制約「更新日は作成日以降であること」 |  |  |
| STP-suspend-todo.05 | 05 | チェック |  |  |  | 制約「完了以外のTODOには完了日を残さないこと」 |  |  |
| STP-suspend-todo.06 | 06 | チェック |  |  |  | 制約「再開予定日は中断した日以降であること」 |  |  |
| STP-suspend-todo.07 | 07 | 更新 | todo | TodoMapper | suspendTodo | id = :id の行を更新する |  |  |
| STP-suspend-todo.08 | 08 | 登録 | todo_history | TodoMapper | insertTodoHistory | 1 行登録する（seq は maxSeqTodoHistory で取得した最大値 + 1） |  |  |

## チェック

| ID | No | チェック内容 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドでもチェック | メッセージ |
|---|---|---|---|---|---|---|---|---|---|
| STP-suspend-todo.02 | 02 | 状態チェック |  | t.status が実行できる状態のどれか | Java（読んだ行の状態） | 書く前 | 対応中 |  | 「{id}」は「{state}」なので、「TODOを中断する」はできません（できるのは「対応中」のとき） |
| STP-suspend-todo.03 | 03 | 前提条件「version-unchanged」 |  | t.version = :version | Java（読んだ行） | 書く前 |  |  | {id} は、ほかの人が先に更新しました（画面を開き直してから、もう一度操作します） |
| STP-suspend-todo.04 | 04 | 制約「更新日は作成日以降であること」 |  | updated_on >= created_on | Java（書いた後の値） | 書く前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-suspend-todo.05 | 05 | 制約「完了以外のTODOには完了日を残さないこと」 | status <> 'CLOSED', completed_on IS NOT NULL | 対象の条件に当たれば違反 | Java（書いた後の値） | 書く前 |  |  | 完了していない TODO「{id}」に完了日が残っています |
| STP-suspend-todo.06 | 06 | 制約「再開予定日は中断した日以降であること」 | resume_on IS NOT NULL | resume_on >= date | Java（書いた後の値） | 書く前 |  | する（エラーを表示する入力: resumeOn） | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
