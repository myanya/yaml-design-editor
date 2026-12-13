<!-- 生成物（レポート basic-state-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】状態遷移定義一覧

## ライフサイクル一覧

| ID | エンティティ | 状態を持つ項目 | 状態の数 | 初期状態 | 終了状態 | 状態遷移の数 |
|---|---|---|---|---|---|---|
| [LCY-todo-lifecycle](states/todo-lifecycle.md) | TODO | ステータス | 5 | 未着手 | 完了, 中止 | 6 |

## 状態遷移一覧

| ID | エンティティ | アクション | 遷移元状態 | 遷移先状態 |
|---|---|---|---|---|
| TRN-todo-lifecycle.register-todo | TODO | TODOを登録する |  | 未着手 |
| TRN-todo-lifecycle.complete-todo | TODO | TODOを完了する | 対応中 | 完了 |
| TRN-todo-lifecycle.cancel-todo | TODO | TODOを中止する | 未着手, 対応中, 中断 | 中止 |
| TRN-todo-lifecycle.start-todo | TODO | TODOに着手する | 未着手 | 対応中 |
| TRN-todo-lifecycle.suspend-todo | TODO | TODOを中断する | 対応中 | 中断 |
| TRN-todo-lifecycle.resume-todo | TODO | TODOを再開する | 中断 | 対応中 |
