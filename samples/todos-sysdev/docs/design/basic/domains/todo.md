<!-- 生成物（レポート basic-domain-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】ドメイン定義書: TODO

[【基本設計】ドメイン定義一覧](../domains.md) ／ 設計項目ID `DOM-todo`

## 概要

| 項目 | 値 |
|---|---|
| 名称 | TODO |
| 説明 | やることを登録し、着手・中断・完了・中止で進み具合を追う。分類のカテゴリとタグ、やることを分けた作業項目も、ここで扱う |

## エンティティ

| ID | 名称 | 区分 | 親エンティティ | 説明 |
|---|---|---|---|---|
| [ENT-category](../entities/category.md) | カテゴリ | マスタ |  | TODO を分ける区分です。1 件の TODO は、カテゴリの 1 つに入るか、どれにも入りません（未分類）。 |
| [ENT-tag](../entities/tag.md) | タグ | マスタ |  | TODO に付ける目印です。1 件の TODO に、いくつでも付けられます。 |
| [ENT-todo](../entities/todo.md) | TODO | トランザクション |  | やることを 1 件ずつ管理する単位です。タイトル・概要・分類（カテゴリとタグ）を一覧に、進み具合（状態・日付・結果・作業項目・コメント・状態の履歴）を個票に書きます。 |
| [ENT-todo-task](../entities/todo-task.md) | 作業項目 | トランザクション | TODO | TODO を小分けにした作業です。TODO の中にだけあり、済んでいない作業項目があるうちは TODO を完了できません。 |

## 関連（このドメインからの参照）

| ID | 参照元エンティティ | 参照項目 | 参照先エンティティ | 多重度 | 参照先ドメイン |
|---|---|---|---|---|---|
| FLD-todo.category | TODO | カテゴリ | カテゴリ | 0..1 | TODO |
| FLD-todo.tags | TODO | タグ | タグ | 0..* | TODO |
| FLD-todo.follows | TODO | 元のTODO | TODO | 0..1 | TODO |

## 関連（ほかのドメインからの参照）

なし

## 状態遷移

| ID | エンティティ | アクション | 遷移元状態 | 遷移先状態 |
|---|---|---|---|---|
| TRN-todo-lifecycle.register-todo | TODO | TODOを登録する |  | 未着手 |
| TRN-todo-lifecycle.complete-todo | TODO | TODOを完了する | 対応中 | 完了 |
| TRN-todo-lifecycle.cancel-todo | TODO | TODOを中止する | 未着手, 対応中, 中断 | 中止 |
| TRN-todo-lifecycle.start-todo | TODO | TODOに着手する | 未着手 | 対応中 |
| TRN-todo-lifecycle.suspend-todo | TODO | TODOを中断する | 対応中 | 中断 |
| TRN-todo-lifecycle.resume-todo | TODO | TODOを再開する | 中断 | 対応中 |

## アクション

| ID | 名称 | エンティティ | 遷移先状態 | 説明 |
|---|---|---|---|---|
| [ACT-add-category](../actions/add-category.md) | カテゴリを追加する | カテゴリ |  | TODOを分類するカテゴリを作ります。IDは一覧の追加規則で自動採番します。 |
| [ACT-register-todo](../actions/register-todo.md) | TODOを登録する | TODO | 未着手 | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |
| [ACT-add-todo-comment](../actions/add-todo-comment.md) | TODOにコメントを追加する | TODO |  | TODOの個票へ、状態に関係なく日付と本文を記録します。 |
| [ACT-edit-todo-comment](../actions/edit-todo-comment.md) | コメントを編集する | TODO |  | TODOの個票のコメント 1 件の、記録日と本文を直します。変更した項目だけを更新します。 |
| [ACT-delete-todo-comment](../actions/delete-todo-comment.md) | コメントを削除する | TODO |  | TODOの個票のコメント 1 件を消します。ほかのコメントは変えません。 |
| [ACT-add-todo-task](../actions/add-todo-task.md) | 作業項目を追加する | TODO |  | 未完了のTODOに、作業項目を足します。番号はTODOの番号に続けて自動で振ります（TODO-004-S04 など）。済にするのは、個票の作業項目の行の「⋯」の「作業項目を済にする」です。 |
| [ACT-delete-todo-task](../actions/delete-todo-task.md) | 作業項目を削除する | TODO |  | 未完了のTODOの作業項目 1 件を消します。ほかの作業項目は変えません（残った作業項目の番号は振り直しません）。 |
| [ACT-edit-todo](../actions/edit-todo.md) | TODOを編集する | TODO |  | 現在値を表示し、変更した項目だけを更新します。状態と完了日は変えません（着手・完了・再開・中止の操作で変えます）。空文字への変更と消去は別で、消去は「値を消す」で指定します。 |
| [ACT-start-todo](../actions/start-todo.md) | TODOに着手する | TODO | 対応中 | 未着手の作業を対応中にします。追加の入力はありません。 |
| [ACT-suspend-todo](../actions/suspend-todo.md) | TODOを中断する | TODO | 中断 | 対応中の作業を一時止めます。理由と再開予定日を状態の履歴に残します。完了や中止と違い、再開できます。 |
| [ACT-resume-todo](../actions/resume-todo.md) | TODOを再開する | TODO | 対応中 | 中断した作業を対応中に戻します。 |
| [ACT-complete-todo](../actions/complete-todo.md) | TODOを完了する | TODO | 完了 | 対応中の作業を完了にし、完了日と成果を記録します。済んでいない作業項目があるうちは完了できません。完了したTODOは戻せません（追加の作業は、元のTODOを選んで新しく登録します）。 |
| [ACT-cancel-todo](../actions/cancel-todo.md) | TODOを中止する | TODO | 中止 | 未着手・対応中・中断の作業を中止し、理由を結果欄と状態の履歴に残します。 |
| [ACT-add-tag](../actions/add-tag.md) | タグを追加する | タグ |  | TODOに付けるタグを作ります。IDは一覧の追加規則で自動採番します。 |
| [ACT-todo-task.finish](../actions/todo-task.finish.md) | 作業項目を済にする | 作業項目 |  |  |

## データ制約

| ID | 名称 | エンティティ | 重大度 | エラーメッセージ |
|---|---|---|---|---|
| RUL-due-not-before-created | 期限は作成日以降であること | TODO | エラー | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| RUL-updated-not-before-created | 更新日は作成日以降であること | TODO | エラー | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| RUL-completed-not-before-created | 完了日は作成日以降であること | TODO | エラー | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| RUL-closed-has-completed-on | 完了した TODO には完了日があること | TODO | エラー | 完了した TODO「{id}」に完了日がありません |
| RUL-closed-has-result | 完了したTODOには結果を記録すること | TODO | エラー | 完了した TODO「{id}」に結果がありません |
| RUL-unfinished-has-no-completed-on | 完了以外のTODOには完了日を残さないこと | TODO | エラー | 完了していない TODO「{id}」に完了日が残っています |
| RUL-resume-not-before-suspend | 再開予定日は中断した日以降であること | TODO | エラー | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
| RUL-follows-not-self | 元のTODOは自分以外であること | TODO | エラー | TODO「{id}」の元のTODOに、自分自身は選べません |
| RUL-closed-has-no-open-task | 完了したTODOには、済んでいない作業項目が無いこと | TODO | エラー | 完了したTODO「{id}」に、済んでいない作業項目があります |
| RUL-has-detail | 一覧のTODOには個票があること | TODO | エラー | TODO「{id}」に個票がありません（TODOは「TODOを登録する」で一覧と個票を一緒に作ります） |
| RUL-in-category.outMax | 「カテゴリ」は 1 つまで | TODO | 警告 |  |
| RUL-in-category.types | 「カテゴリ」は、宣言した型（todo → category）の間に引くこと | TODO | 警告 |  |
| RUL-tagged.types | 「タグ」は、宣言した型（todo → tag）の間に引くこと | TODO | 警告 |  |
| RUL-follow-up-of.acyclic | 「元のTODO」をたどって、元の要素に戻らないこと（循環しない） | TODO | エラー |  |
| RUL-follow-up-of.outMax | 「元のTODO」は 1 つまで | TODO | 警告 |  |
| RUL-follow-up-of.types | 「元のTODO」は、宣言した型（todo → todo）の間に引くこと | TODO | 警告 |  |
