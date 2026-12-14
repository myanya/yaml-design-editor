<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 完了したTODOには、済んでいない作業項目が無いこと

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-closed-has-no-open-task`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-closed-has-no-open-task | 完了したTODOには、済んでいない作業項目が無いこと | TODO | 複数エンティティ | エラー | 各 TODO | ステータス = 完了 | { s ∈ 作業項目 \| s.済 = false } = ∅ | 完了したTODO「{id}」に、済んでいない作業項目があります |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-add-todo-task | 作業項目を追加する | TODO | 未完了のTODOに、作業項目を足します。番号はTODOの番号に続けて自動で振ります（TODO-004-S04 など）。済にするのは、個票の作業項目の行の「⋯」の「作業項目を済にする」です。 |
| ACT-complete-todo | TODOを完了する | TODO | 対応中の作業を完了にし、完了日と成果を記録します。済んでいない作業項目があるうちは完了できません。完了したTODOは戻せません（追加の作業は、元のTODOを選んで新しく登録します）。 |
| ACT-delete-todo-task | 作業項目を削除する | TODO | 未完了のTODOの作業項目 1 件を消します。ほかの作業項目は変えません（残った作業項目の番号は振り直しません）。 |
| ACT-todo-task.finish | 作業項目を済にする | 作業項目 |  |

## エラー

| ID | アクション | エラー種別 | エラー表示項目 | メッセージ |
|---|---|---|---|---|
| ERR-add-todo-task.check.closed-has-no-open-task | 作業項目を追加する | 制約違反 |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-complete-todo.check.closed-has-no-open-task | TODOを完了する | 制約違反 |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-delete-todo-task.check.closed-has-no-open-task | 作業項目を削除する | 制約違反 |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
| ERR-todo-task.finish.check.closed-has-no-open-task | 作業項目を済にする | 制約違反 |  | 完了したTODO「{id}」に、済んでいない作業項目があります |
