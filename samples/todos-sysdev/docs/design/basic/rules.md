<!-- 生成物（レポート basic-rule-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義一覧

対象・前提・条件は、「対象の各要素について、前提 ⇒ 条件」と読みます（前提が空欄なら、対象のすべての要素）。項目と選択肢の値は名称で書きます。

## データ制約一覧

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| [RUL-due-not-before-created](rules/due-not-before-created.md) | 期限は作成日以降であること | TODO | 単一エンティティ | エラー | 各 TODO | 期限 ≠ 空 | 期限 ≥ 作成日 | TODO「{id}」の期限（{left}）が、作成日（{right}）より前です |
| [RUL-updated-not-before-created](rules/updated-not-before-created.md) | 更新日は作成日以降であること | TODO | 単一エンティティ | エラー | 各 TODO |  | 更新日 ≥ 作成日 | TODO「{id}」の更新日（{left}）が、作成日（{right}）より前です |
| [RUL-completed-not-before-created](rules/completed-not-before-created.md) | 完了日は作成日以降であること | TODO | 単一エンティティ | エラー | 各 TODO | 完了日 ≠ 空 | 完了日 ≥ 作成日 | TODO「{id}」の完了日（{left}）が、作成日（{right}）より前です |
| [RUL-closed-has-completed-on](rules/closed-has-completed-on.md) | 完了した TODO には完了日があること | TODO | 単一エンティティ | エラー | 各 TODO | ステータス = 完了 | 完了日 ≠ 空 | 完了した TODO「{id}」に完了日がありません |
| [RUL-closed-has-result](rules/closed-has-result.md) | 完了したTODOには結果を記録すること | TODO | 単一エンティティ | エラー | 各 TODO | ステータス = 完了 | 結果 ≠ 空 | 完了した TODO「{id}」に結果がありません |
| [RUL-unfinished-has-no-completed-on](rules/unfinished-has-no-completed-on.md) | 完了以外のTODOには完了日を残さないこと | TODO | 単一エンティティ | エラー | 各 TODO | ステータス ≠ 完了 | 完了日 = 空 | 完了していない TODO「{id}」に完了日が残っています |
| [RUL-resume-not-before-suspend](rules/resume-not-before-suspend.md) | 再開予定日は中断した日以降であること | TODO | 単一エンティティ | エラー | 各 状態の記録 | 再開予定日 ≠ 空 | 再開予定日 ≥ 日付 | 再開予定日（{left}）は、中断した日（{right}）より前にできません |
| [RUL-follows-not-self](rules/follows-not-self.md) | 元のTODOは自分以外であること | TODO | 単一エンティティ | エラー | 各 TODO | 元のTODO ≠ 空 | 元のTODO ≠ ID | TODO「{id}」の元のTODOに、自分自身は選べません |
| [RUL-closed-has-no-open-task](rules/closed-has-no-open-task.md) | 完了したTODOには、済んでいない作業項目が無いこと | TODO | 複数エンティティ | エラー | 各 TODO | ステータス = 完了 | { s ∈ 作業項目 \| s.済 = false } = ∅ | 完了したTODO「{id}」に、済んでいない作業項目があります |
| [RUL-has-detail](rules/has-detail.md) | 一覧のTODOには個票があること | TODO | 出現件数 | エラー | 各 TODO |  | \|todo-detail への出現\| ≥ 1 | TODO「{id}」に個票がありません（TODOは「TODOを登録する」で一覧と個票を一緒に作ります） |
| [RUL-in-category.outMax](rules/in-category.outMax.md) | 「カテゴリ」は 1 つまで | TODO | 関連 | 警告 | 各 TODO |  | \|カテゴリ\| ≤ 1 |  |
| [RUL-in-category.types](rules/in-category.types.md) | 「カテゴリ」は、宣言した型（todo → category）の間に引くこと | TODO | 関連 | 警告 | 各 TODO |  | カテゴリ ⊆ カテゴリ（エンティティ） |  |
| [RUL-tagged.types](rules/tagged.types.md) | 「タグ」は、宣言した型（todo → tag）の間に引くこと | TODO | 関連 | 警告 | 各 TODO |  | タグ ⊆ タグ（エンティティ） |  |
| [RUL-follow-up-of.acyclic](rules/follow-up-of.acyclic.md) | 「元のTODO」をたどって、元の要素に戻らないこと（循環しない） | TODO | 関連 | エラー | 各 TODO |  | 自分 ∉ 元のTODO⁺ |  |
| [RUL-follow-up-of.outMax](rules/follow-up-of.outMax.md) | 「元のTODO」は 1 つまで | TODO | 関連 | 警告 | 各 TODO |  | \|元のTODO\| ≤ 1 |  |
| [RUL-follow-up-of.types](rules/follow-up-of.types.md) | 「元のTODO」は、宣言した型（todo → todo）の間に引くこと | TODO | 関連 | 警告 | 各 TODO |  | 元のTODO ⊆ TODO（エンティティ） |  |
