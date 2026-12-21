<!-- 生成物（レポート detail-process-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計書: TODOを登録する

[【詳細設計】処理設計一覧](../processes.md) ／ 設計項目ID `PRC-register-todo`

## 概要

| ID | 処理名 | Service クラス | メソッド | 引数 | 確認メソッド | 生成元 | トランザクション | ステップ数 |
|---|---|---|---|---|---|---|---|---|
| PRC-register-todo | TODOを登録する | TodoService | registerTodo | title, summary, category, tags, follows, due, details | checkRegisterTodo | アクション「TODOを登録する」 | 1 操作 1 トランザクション（すべて成功したときだけコミットする） | 8 |

## Service の引数

| ID | 引数名 | 名称 | 基本設計の入力パラメータ | 型 | 基本データ型 | 必須 | 最大長 | 参照先 | 入力方法 |
|---|---|---|---|---|---|---|---|---|---|
| ARG-register-todo.title | title | タイトル | title | 一行の文 | string | 必須 | 100 |  | 入力欄 |
| ARG-register-todo.summary | summary | 概要 | summary | 一行の文 | string | 必須 | 100 |  | 入力欄 |
| ARG-register-todo.category | category | カテゴリ | category | カテゴリ参照 | ref |  |  | カテゴリ | 入力欄 |
| ARG-register-todo.tags | tags | タグ | tags | タグ参照 の配列 | array |  |  | タグ | 入力欄 |
| ARG-register-todo.follows | follows | 元のTODO | follows | TODO参照 | ref |  |  | TODO | 入力欄 |
| ARG-register-todo.due | due | 期限 | due | 年月日 | date |  |  |  | 入力欄 |
| ARG-register-todo.details | details | 詳細 | details | 文章 | string |  |  |  | 入力欄 |

## 処理フロー

| ID | No | 処理区分 | 内容 | テーブル | Mapper | メソッド | 実行条件 | エラー時 |
|---|---|---|---|---|---|---|---|---|
| STP-register-todo.01 | 01 | 採番 | ID を採番する（'TODO-' + 3 桁の連番。最大値 + 1） | todo | TodoMapper | maxId |  |  |
| STP-register-todo.02 | 02 | チェック | 制約「期限は作成日以降であること」 |  |  |  |  |  |
| STP-register-todo.03 | 03 | チェック | 制約「更新日は作成日以降であること」 |  |  |  |  |  |
| STP-register-todo.04 | 04 | チェック | 制約「元のTODOは自分以外であること」 |  |  |  |  |  |
| STP-register-todo.05 | 05 | チェック | 制約「「元のTODO」をたどって、元の要素に戻らないこと（循環しない）」 | todo | TodoMapper | findById |  |  |
| STP-register-todo.06 | 06 | 登録 | 1 行登録する | todo | TodoMapper | insert |  |  |
| STP-register-todo.07 | 07 | 登録 | :tags の要素ごとに 1 行登録する（seq は要素の順番。1 から） | todo_tags | TodoMapper | insertTodoTags |  |  |
| STP-register-todo.08 | 08 | 登録 | 1 行登録する（seq は maxSeqTodoHistory で取得した最大値 + 1） | todo_history | TodoMapper | insertTodoHistory |  |  |

## チェック

| ID | No | チェック内容 | チェックする行 | 対象の条件（すべて AND） | 判定式 | 実装方式 | タイミング | 実行できる状態 | 確認メソッドのエラー表示先 | メッセージ |
|---|---|---|---|---|---|---|---|---|---|---|
| STP-register-todo.02 | 02 | 制約「期限は作成日以降であること」 | new（更新後の値） | new.due_on IS NOT NULL | new.due_on >= new.created_on | Java（更新後の値） | DB 更新前 |  | due | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| STP-register-todo.03 | 03 | 制約「更新日は作成日以降であること」 | new（更新後の値） |  | new.updated_on >= new.created_on | Java（更新後の値） | DB 更新前 |  |  | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| STP-register-todo.04 | 04 | 制約「元のTODOは自分以外であること」 | new（更新後の値） | new.follows IS NOT NULL | new.follows <> new.id | Java（更新後の値） | DB 更新前 |  | follows | TODO「{id}」の元のTODOに、自分自身は選べません |
| STP-register-todo.05 | 05 | 制約「「元のTODO」をたどって、元の要素に戻らないこと（循環しない）」 | —（参照の先をたどる） |  | 更新する参照の先から、同じ項目の参照を findById でたどり、対象エンティティ（登録の操作では、登録するレコード）に戻ればエラーにする | Java（参照をたどる） | DB 更新前 |  | follows | 「元のTODO」をたどると、自分（{id}）に戻ります（循環はできません） |
