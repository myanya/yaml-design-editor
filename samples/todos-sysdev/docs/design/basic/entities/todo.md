<!-- 生成物（レポート basic-entity-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エンティティ定義書: TODO

[【基本設計】エンティティ定義一覧](../entities.md) ／ 設計項目ID `ENT-todo`

## 概要

| ID | 名称 | ドメイン | 区分 | 親エンティティ | 項目の数 | アクションの数 | 説明 |
|---|---|---|---|---|---|---|---|
| ENT-todo | TODO | TODO | トランザクション |  | 17 | 13 | やることを 1 件ずつ管理する単位です。タイトル・概要・分類（カテゴリとタグ）を一覧に、進み具合（状態・日付・結果・作業項目・コメント・状態の履歴）を個票に書きます。 |

## ID の採番

| 項目 | 値 |
|---|---|
| ID項目 | FLD-todo.id |
| 接頭辞 | TODO- |
| 桁 | 3 |
| ID形式の説明 | 「TODO-」に 3 桁の番号を続ける（使われている番号の次） |

## 項目

| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
| FLD-todo.id | 01 | ID | id | TODO番号 | ● |  |  | TODO を識別する番号。一覧と個票で共通に使い、個票のファイル名にも使います（例：TODO-001）。 |
| FLD-todo.title | 02 | タイトル | title | 一行の文 | ● | 100 文字まで |  |  |
| FLD-todo.summary | 03 | 概要 | summary | 一行の文 | ● | 100 文字まで |  |  |
| FLD-todo.category | 04 | カテゴリ | category | カテゴリ参照 |  | → カテゴリ |  | カテゴリ一覧の ID を 1 件。未分類なら省略します。 |
| FLD-todo.tags | 05 | タグ | tags | タグ参照 の並び |  | → タグ |  | いくつでも付けられます（カテゴリは 1 つまで）。同じタグは 1 度だけです。付けなければ省略します。 |
| FLD-todo.follows | 06 | 元のTODO | follows | TODO参照 |  | → TODO |  | 完了したTODOに追加の作業が要るとき、このTODOがその続きであることを示します。 |
| FLD-todo.status | 07 | ステータス | status | ステータス | ● | 未着手, 対応中, 中断, 完了, 中止 | OPEN |  |
| FLD-todo.created_on | 08 | 作成日 | created_on | 年月日 | ● |  | 自動: 作成した日 | 個票を作成した日を自動で記録します。登録操作ではTODOの登録日になります。過去分は「TODOを編集する」でも修正できます。 |
| FLD-todo.updated_on | 09 | 更新日 | updated_on | 年月日 | ● |  | 自動: 更新した日 | 個票の中身を変えて保存した日を自動で記録します（操作の適用でも入ります）。一覧の側（タイトル・概要・カテゴリ）だけの変更では変わりません。 |
| FLD-todo.due_on | 10 | 期限 | due_on | 年月日 |  |  |  | 未定の場合は省略します。作成日より前の日付は検査が指摘します。 |
| FLD-todo.completed_on | 11 | 完了日 | completed_on | 年月日 |  |  |  | 完了時に入力します。未完了・中止の場合は省略します。 |
| FLD-todo.details | 12 | 詳細 | details | 文章 |  |  |  | 作業内容や完了条件を記載します。 |
| FLD-todo.result | 13 | 結果 | result | 文章 |  |  |  | 対応結果や中止理由を記載します。 |
| FLD-todo.tasks | 14 | 作業項目 | tasks | 作業項目 の並び |  |  |  | 作業を小分けにした明細です。済んでいない作業項目があるうちは完了できません。 |
| FLD-todo.comments | 15 | コメント一覧 | comments | コメント の並び |  |  |  | 並び順は任意です。 |
| FLD-todo.history | 16 | 状態の履歴 | history | 状態の記録 の並び |  |  |  | 状態の流れ（todo-behavior.yaml）が、状態を変える操作のたびに古い順に 1 行ずつ足します。手で書き足す必要はありません。 |
| FLD-todo.version | 17 | 版 | version | int | ● |  | 0 | 更新のたびに 1 進む番号です。読んだときの版と保存するときの版を比べて、同時の更新を検出します（方式 optimistic-lock が追加する項目で、業務モデルにはありません）。 |

## 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

| ID | 項番 | 項目 | 名称 | TODOを登録する | TODOにコメントを追加する | コメントを編集する | コメントを削除する | 作業項目を追加する | 作業項目を削除する | TODOを編集する | TODOに着手する | TODOを中断する | TODOを再開する | TODOを完了する | TODOを中止する | 作業項目を済にする |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| FLD-todo.id | 01 | id | ID | C |  |  |  |  |  |  |  |  |  |  |  |  |
| FLD-todo.title | 02 | title | タイトル | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.summary | 03 | summary | 概要 | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.category | 04 | category | カテゴリ | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.tags | 05 | tags | タグ | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.follows | 06 | follows | 元のTODO | C |  |  |  |  |  |  |  |  |  |  |  |  |
| FLD-todo.status | 07 | status | ステータス | C |  |  |  |  |  |  | U | U | U | U | U |  |
| FLD-todo.created_on | 08 | created_on | 作成日 | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.updated_on | 09 | updated_on | 更新日 | C | U | U | U | U | U | U | U | U | U | U | U | U |
| FLD-todo.due_on | 10 | due_on | 期限 | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.completed_on | 11 | completed_on | 完了日 |  |  |  |  |  |  |  |  |  |  | U |  |  |
| FLD-todo.details | 12 | details | 詳細 | C |  |  |  |  |  | U |  |  |  |  |  |  |
| FLD-todo.result | 13 | result | 結果 |  |  |  |  |  |  | U |  |  |  | U | U |  |
| FLD-todo.tasks | 14 | tasks | 作業項目 |  |  |  |  | U | U |  |  |  |  |  |  | U |
| FLD-todo.comments | 15 | comments | コメント一覧 | C | U | U | U |  |  |  |  |  |  |  |  |  |
| FLD-todo.history | 16 | history | 状態の履歴 | C |  |  |  |  |  |  | U | U | U | U | U |  |
| FLD-todo.version | 17 | version | 版 |  |  |  |  |  |  |  |  |  |  |  |  |  |

## 子要素 × アクション（C＝追加する・U＝更新する・D＝削除する）

| ID | 項番 | 子要素 | TODOを登録する | TODOにコメントを追加する | コメントを編集する | コメントを削除する | 作業項目を追加する | 作業項目を削除する | TODOを編集する | TODOに着手する | TODOを中断する | TODOを再開する | TODOを完了する | TODOを中止する | 作業項目を済にする |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| FLD-todo.tags | 05 | タグ | C |  |  |  |  |  | C, U, D |  |  |  |  |  |  |
| FLD-todo.tasks | 14 | 作業項目 |  |  |  |  | C | D |  |  |  |  |  |  | U |
| FLD-todo.comments | 15 | コメント一覧 |  | C | U | D |  |  |  |  |  |  |  |  |  |
| FLD-todo.history | 16 | 状態の履歴 | C |  |  |  |  |  |  | C | C | C | C | C |  |

## 子要素: コメント一覧

### 項目

| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
| FLD-todo.comments.item.date | 01 | 日付 | date | 年月日 | ● |  |  | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| FLD-todo.comments.item.body | 02 | コメント本文 | body | text | ● |  |  |  |

### 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

| ID | 項番 | 項目 | 名称 | TODOにコメントを追加する | コメントを編集する | コメントを削除する |
|---|---|---|---|---|---|---|
| FLD-todo.comments.item.date | 01 | date | 日付 | C | U | D |
| FLD-todo.comments.item.body | 02 | body | コメント本文 | C | U | D |

## 子要素: 状態の履歴

### 項目

| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
| FLD-todo.history.item.date | 01 | 日付 | date | 年月日 | ● |  | 自動: 作成した日 | 完了・中断・再開は入力した日付、登録・着手・中止は適用した日です。 |
| FLD-todo.history.item.action | 02 | 操作 | action | TODOの操作 | ● | TODOを登録する, TODOに着手する, TODOを完了する, TODOを中断する, TODOを再開する, TODOを中止する |  |  |
| FLD-todo.history.item.from | 03 | 前の状態 | from | ステータス |  | 未着手, 対応中, 中断, 完了, 中止 |  | 登録の行には書きません。 |
| FLD-todo.history.item.to | 04 | 後の状態 | to | ステータス | ● | 未着手, 対応中, 中断, 完了, 中止 |  |  |
| FLD-todo.history.item.note | 05 | 理由 | note | 文章 |  |  |  | 中止と中断の理由、再開のメモです。 |
| FLD-todo.history.item.resume_on | 06 | 再開予定日 | resume_on | 年月日 |  |  |  | 中断の行にだけ書きます。 |

### 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

| ID | 項番 | 項目 | 名称 | TODOを登録する | TODOに着手する | TODOを中断する | TODOを再開する | TODOを完了する | TODOを中止する |
|---|---|---|---|---|---|---|---|---|---|
| FLD-todo.history.item.date | 01 | date | 日付 | C | C | C | C | C | C |
| FLD-todo.history.item.action | 02 | action | 操作 | C | C | C | C | C | C |
| FLD-todo.history.item.from | 03 | from | 前の状態 |  | C | C | C | C | C |
| FLD-todo.history.item.to | 04 | to | 後の状態 | C | C | C | C | C | C |
| FLD-todo.history.item.note | 05 | note | 理由 |  |  | C | C |  | C |
| FLD-todo.history.item.resume_on | 06 | resume_on | 再開予定日 |  |  | C |  |  |  |

## 子要素: 作業項目

エンティティ [ENT-todo-task](todo-task.md) の項目です（詳しくは、そのエンティティ定義書）。

### 項目

| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
| FLD-todo-task.id | 01 | ID | id | 作業項目番号 | ● |  |  | 追加すると自動で振ります（例 TODO-002-S01）。 |
| FLD-todo-task.title | 02 | 作業 | title | 一行の文 | ● | 100 文字まで |  |  |
| FLD-todo-task.done | 03 | 済 | done | boolean | ● |  | false |  |

### 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

| ID | 項番 | 項目 | 名称 | 作業項目を追加する | 作業項目を済にする |
|---|---|---|---|---|---|
| FLD-todo-task.id | 01 | id | ID | C |  |
| FLD-todo-task.title | 02 | title | 作業 | C |  |
| FLD-todo-task.done | 03 | done | 済 | C | U |
