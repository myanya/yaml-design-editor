<!-- 生成物（レポート detail-status-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】状態チェック設計書: TodoStatus

[【詳細設計】状態チェック設計一覧](../status.md) ／ 設計項目ID `ENM-todo-lifecycle`

## 概要

| ID | enum 名 | エンティティ | 状態を保存するカラム | 初期状態 | 終了状態 | 定数の数 | 判定メソッドの数 |
|---|---|---|---|---|---|---|---|
| ENM-todo-lifecycle | TodoStatus | TODO | status | OPEN | CLOSED, CANCELED | 5 | 1 |

## 定数

| ID | 定数名 | 名称 | 保存する値 | 判定メソッド | 生成元 |
|---|---|---|---|---|---|
| ENC-todo-OPEN | OPEN | 未着手 | OPEN | isTodoActive | 状態「未着手」 |
| ENC-todo-IN_PROGRESS | IN_PROGRESS | 対応中 | IN_PROGRESS | isTodoActive | 状態「対応中」 |
| ENC-todo-SUSPENDED | SUSPENDED | 中断 | SUSPENDED | isTodoActive | 状態「中断」 |
| ENC-todo-CLOSED | CLOSED | 完了 | CLOSED |  | 状態「完了」 |
| ENC-todo-CANCELED | CANCELED | 中止 | CANCELED |  | 状態「中止」 |

## 判定メソッド

| ID | メソッド名 | 名称 | 対象の定数 | 生成元 |
|---|---|---|---|---|
| ENG-todo-ACTIVE | isTodoActive | 未完了 | OPEN, IN_PROGRESS, SUSPENDED | 状態グループ「未完了」 |

## 状態チェック

| ID | アクション | 遷移元状態 | 遷移先状態 |
|---|---|---|---|
| TRN-todo-lifecycle.register-todo | TODOを登録する |  | OPEN |
| TRN-todo-lifecycle.complete-todo | TODOを完了する | IN_PROGRESS | CLOSED |
| TRN-todo-lifecycle.cancel-todo | TODOを中止する | IN_PROGRESS, OPEN, SUSPENDED | CANCELED |
| TRN-todo-lifecycle.start-todo | TODOに着手する | OPEN | IN_PROGRESS |
| TRN-todo-lifecycle.suspend-todo | TODOを中断する | IN_PROGRESS | SUSPENDED |
| TRN-todo-lifecycle.resume-todo | TODOを再開する | SUSPENDED | IN_PROGRESS |
