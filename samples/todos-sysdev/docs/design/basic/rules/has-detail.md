<!-- 生成物（レポート basic-rule-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義書: 一覧のTODOには個票があること

[【基本設計】データ制約定義一覧](../rules.md) ／ 設計項目ID `RUL-has-detail`

## 概要

| ID | 名称 | エンティティ | 制約の種別 | 重大度 | 対象 | 前提 | 条件 | エラーメッセージ |
|---|---|---|---|---|---|---|---|---|
| RUL-has-detail | 一覧のTODOには個票があること | TODO | 出現件数 | エラー | 各 TODO |  | \|todo-detail への出現\| ≥ 1 | TODO「{id}」に個票がありません（TODOは「TODOを登録する」で一覧と個票を一緒に作ります） |

## チェックするアクション

| ID | 名称 | 対象エンティティ | 説明 |
|---|---|---|---|
| ACT-register-todo | TODOを登録する | TODO | 一覧と未着手の個票を一度に作成します。TODO番号は、使われている番号の次を自動で振ります。状態（未着手）と状態の履歴の最初の行は、状態の流れ（todo-lifecycle）の入口から入ります。 |

## エラー

なし
