# 仕様の例: ビューと値の式

<!-- この文書は devtrack から生成する（./gradlew devtrackDocs）。直接直さない。ひな形は devtrack/.yde/reports/examples-md.md（分野ごとのレポートが同じひな形を使う） -->

ビュー（グリッド・クロス集計・ダッシュボード・レンズ）、クエリと条件、値の式の例。1 つの例は小さなワークスペース（定義と文書）で、開いて検証したときの結果を添えている。
結果は repo-tests の `SpecTest` が実際に開いて確かめているので、ここに書いてあるとおりに動く。
**原本は [devtrack/](../../devtrack/README.md) の `spec/examples/`**（1 例 1 ファイルの YAML）。足す・直すときは YAML を書き、`./gradlew devtrackDocs` で作り直す。

## 条件の is は、値の種類（配列・マップ・null・文字・数・真偽値）で絞る

- ID: EX-condition-is
- 示す仕様: KW-condition.is・KW-condition.not
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-2`: 題＝真偽値
  - `TASK-3`: 題＝配列
  - `TASK-5`: 題＝値が null

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: extra, type: any }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 文字
extra: "true"
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 真偽値
extra: true
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 配列
extra: []
```

`tasks/d.yaml`

```yaml
id: TASK-4
title: 書いていない
```

`tasks/e.yaml`

```yaml
id: TASK-5
title: 値が null
extra:
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows:
  match:
    - node: { entity: task, bind: t }
  where:
    # 文字でも数でもない値。書いていない TASK-4 は、決められないので選ばれない
    - { not: { of: t, path: extra, is: [string, number] } }
columns:
  - { label: 題, path: title }
```

## 条件の oneOf と、順序の比較（項目の型で比べる）

- ID: EX-condition-oneof-order
- 示す仕様: KW-condition.oneOf・KW-condition.gte・KW-condition.exists
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-2`: 期限＝2026-11-20

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows:
  match:
    - node: { entity: task, bind: t }
  where:
    - { of: t, path: status, oneOf: [doing, done] }
    - { of: t, path: due, gte: "2026-11-01" }
columns:
  - { label: 期限, path: due }
```

## ダッシュボードに、ダッシュボードの語でないキーは書けない

- ID: EX-dashboard-unknown-key
- 示す仕様: CTX-dashboard
- 結果: ビューの定義の誤りになる（文面に「rows」を含む）

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
kind: dashboard
sections: []
rows: { idPattern: "TASK-*" }
```

## パスの [*] は配列を返し、集計は配列を受け取る

- ID: EX-expr-aggregate-array
- 示す仕様: KW-expr.max・KW-expr.count・KW-expr.path・KW-expr.type
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 最後のコメント＝2026-10-04、コメントの数＝2
  - `TASK-2`
  - `TASK-3`

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 最後のコメント
    value: { max: { path: "comments[*].date", type: date } }
  - label: コメントの数
    value: { count: { path: "comments[*].date" } }
```

## all はクエリの解から配列を作り、count で件数になる

- ID: EX-expr-all-count
- 示す仕様: KW-expr.all・KW-expr.count・CTX-query-edge
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 子の数＝2
  - `TASK-2`: 子の数＝0
  - `TASK-3`: 子の数＝0

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 子の数
    value:
      count:
        all:
          of: c
          match:
            - node: { entity: task, bind: p }
            - edge: { relation: child-of, dir: in }
            - node: { entity: task, bind: c }
```

## 四則演算は数を計算し、結果の表記をそろえる

- ID: EX-expr-arithmetic
- 示す仕様: KW-expr.multiply・KW-expr.add・KW-expr.divide
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 倍＝30、半分＝1.5、足す＝14
  - `TASK-2`: 倍＝50、半分＝2.5、足す＝16
  - `TASK-3`: 倍＝20、半分＝1、足す＝13

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 倍
    value: { multiply: [ { path: points }, 10 ] }
  - label: 半分
    value: { divide: [ { path: points }, 2 ] }
  - label: 足す
    value: { add: [ { path: points }, 1, 10 ] }
```

## 日付の月と日、日付の差（終わり − 始まり）、引き算

- ID: EX-expr-date-diff
- 示す仕様: KW-expr.month・KW-expr.day・KW-expr.daysBetween・KW-expr.subtract
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 月＝10、日＝5、年末まで＝87、点から 1 を引く＝2
  - `TASK-2`: 月＝11、日＝20、年末まで＝41、点から 1 を引く＝4

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: scores
      type: array
      item: { type: int }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`.yde/schemas/task-detail.yaml`

```yaml
id: task-detail
match: "details/*.yaml"
entity: { type: task }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: owner, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: Design
status: done
points: 3
due: 2026-10-05
scores: [2, 5, 1]
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: Build
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`details/a.yaml`

```yaml
id: TASK-1
owner: 田中
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*", schemaIds: [task] }
columns:
  - label: 月
    value: { month: { path: due } }
  - label: 日
    value: { day: { path: due } }
  - label: 年末まで
    value: { daysBetween: [ { path: due }, { value: "2026-12-31" } ] }
  - label: 点から 1 を引く
    value: { subtract: [ { path: points }, 1 ] }
```

## 日付の部分を取り出す

- ID: EX-expr-date-parts
- 示す仕様: KW-expr.yearMonth・KW-expr.year・KW-expr.weekStart
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 年月＝2026-10、年＝2026、週の初め＝2026-10-05
  - `TASK-2`: 年月＝2026-11、年＝2026、週の初め＝2026-11-16
  - `TASK-3`: 年月＝、年＝

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 年月
    value: { yearMonth: { path: due } }
  - label: 年
    value: { year: { path: due } }
  - label: 週の初め
    value: { weekStart: { path: due } }
```

## format は、埋まらない穴があると「得られない」になり、first で次の式に進む。first の要素でも {パス} を含む文字列は短い書き方で、そのまま出す文字は value で書く

- ID: EX-expr-format-missing
- 示す仕様: KW-expr.format・KW-expr.first
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 期限＝2026-10-05 まで、そのままの文字＝{due} まで
  - `TASK-2`: 期限＝2026-11-20 まで
  - `TASK-3`: 期限＝期限なし、そのままの文字＝{due} まで

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 期限
    value: { first: [ "{due} まで", 期限なし ] }
  - label: そのままの文字
    value: { first: [ { value: "{due} まで" }, 期限なし ] }
```

## {パス} を含む文字列は、format の短い書き方

- ID: EX-expr-format-short
- 示す仕様: KW-expr.format・KW-view-column.value
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 要約＝設計（done）
  - `TASK-2`: 要約＝実装（doing）
  - `TASK-3`: 要約＝試験（todo）

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - { label: 要約, value: "{title}（{status}）" }
```

## 辞書での置き換えと、文字の一部の取り出し

- ID: EX-expr-map-extract
- 示す仕様: KW-expr.map・KW-expr.using・KW-expr.extract
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 状態の名前＝完了、番号＝1
  - `TASK-2`: 状態の名前＝doing、番号＝2
  - `TASK-3`: 状態の名前＝未着手、番号＝3

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 状態の名前
    value: { map: { path: status }, using: { todo: 未着手, done: 完了 } }
  - label: 番号
    value: { extract: [ { path: id }, "[0-9]+$" ] }
```

## occurrenceCount は、その ID が書かれている場所のうち、指定に合うものを数える

- ID: EX-expr-occurrence-count
- 示す仕様: KW-expr.occurrenceCount
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 詳細の数＝1、書かれた場所＝2
  - `TASK-2`: 詳細の数＝0、書かれた場所＝1

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: scores
      type: array
      item: { type: int }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`.yde/schemas/task-detail.yaml`

```yaml
id: task-detail
match: "details/*.yaml"
entity: { type: task }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: owner, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: Design
status: done
points: 3
due: 2026-10-05
scores: [2, 5, 1]
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: Build
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`details/a.yaml`

```yaml
id: TASK-1
owner: 田中
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*", schemaIds: [task] }
columns:
  - label: 詳細の数
    value: { occurrenceCount: { schema: task-detail } }
  - label: 書かれた場所
    value: { occurrenceCount: {} }
```

## クエリの行では、of で束縛したほかの要素から読む

- ID: EX-expr-of-binding
- 示す仕様: KW-expr.of・KW-expr.path
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-2`: 親と子＝Design > Build

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: scores
      type: array
      item: { type: int }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`.yde/schemas/task-detail.yaml`

```yaml
id: task-detail
match: "details/*.yaml"
entity: { type: task }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: owner, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: Design
status: done
points: 3
due: 2026-10-05
scores: [2, 5, 1]
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: Build
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`details/a.yaml`

```yaml
id: TASK-1
owner: 田中
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows:
  match:
    - node: { entity: task, bind: c }
    - edge: { relation: child-of }
    - node: { entity: task, bind: p }
columns:
  - label: 親と子
    value: { format: "{parent} > {child}", with: { parent: { of: p, path: title }, child: { of: c, path: title } } }
```

## 読み出しは、参照をたどった相手（via）や、同じ ID の別の文書（in）からも読める。format は scopes で入れ物を、with で計算した値を指す（穴は with・予約の穴・scopes・いまの要素の順に探すので、親が無い TASK-1 は自分の点になる）

- ID: EX-expr-read-elsewhere
- 示す仕様: KW-expr.via・KW-expr.in・KW-expr.scopes・KW-expr.with
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 親の題＝、担当＝田中、親から＝親の点は 3、倍の点＝6 点
  - `TASK-2`: 親の題＝Design、担当＝、親から＝親の点は 3、倍の点＝10 点

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: scores
      type: array
      item: { type: int }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`.yde/schemas/task-detail.yaml`

```yaml
id: task-detail
match: "details/*.yaml"
entity: { type: task }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: owner, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: Design
status: done
points: 3
due: 2026-10-05
scores: [2, 5, 1]
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: Build
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`details/a.yaml`

```yaml
id: TASK-1
owner: 田中
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*", schemaIds: [task] }
columns:
  - label: 親の題
    value: { via: parent, path: title }
  - label: 担当
    value: { in: { schemaId: task-detail }, path: owner }
  - label: 親から
    value: { format: "親の点は {points}", scopes: [ { via: parent } ] }
  - label: 倍の点
    value: { format: "{n} 点", with: { n: { multiply: [ { path: points }, 2 ] } } }
```

## refCount は、出ていく・入ってくる参照の本数を数える

- ID: EX-expr-ref-count
- 示す仕様: KW-expr.refCount
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 入る参照＝2、出る参照＝0
  - `TASK-2`: 入る参照＝0、出る参照＝1
  - `TASK-3`: 入る参照＝0、出る参照＝1

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 入る参照
    value: { refCount: { dir: in, relation: child-of } }
  - label: 出る参照
    value: { refCount: { dir: out } }
```

## 文字の計算（文字数・大文字・小文字）と、数として読み直す number、決まった値の value

- ID: EX-expr-string-functions
- 示す仕様: KW-expr.length・KW-expr.upper・KW-expr.lower・KW-expr.number・KW-expr.value
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 文字数＝6、大文字＝DESIGN、小文字＝design、数＝12
  - `TASK-2`: 文字数＝5、大文字＝BUILD、小文字＝build、数＝12

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: scores
      type: array
      item: { type: int }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`.yde/schemas/task-detail.yaml`

```yaml
id: task-detail
match: "details/*.yaml"
entity: { type: task }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: owner, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: Design
status: done
points: 3
due: 2026-10-05
scores: [2, 5, 1]
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: Build
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`details/a.yaml`

```yaml
id: TASK-1
owner: 田中
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*", schemaIds: [task] }
columns:
  - label: 文字数
    value: { length: { path: title } }
  - label: 大文字
    value: { upper: { path: title } }
  - label: 小文字
    value: { lower: { path: title } }
  - label: 数
    value: { number: { value: "12.0" } }
```

## 配列の合計と最小、要素ごとの式（each）

- ID: EX-expr-sum-min-each
- 示す仕様: KW-expr.sum・KW-expr.min・KW-expr.each
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 合計＝8、最初のコメント＝2026-10-01、コメントの文＝着手・完了
  - `TASK-2`

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: scores
      type: array
      item: { type: int }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`.yde/schemas/task-detail.yaml`

```yaml
id: task-detail
match: "details/*.yaml"
entity: { type: task }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: owner, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: Design
status: done
points: 3
due: 2026-10-05
scores: [2, 5, 1]
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: Build
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`details/a.yaml`

```yaml
id: TASK-1
owner: 田中
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*", schemaIds: [task] }
columns:
  - label: 合計
    value: { sum: { path: "scores[*]" } }
  - label: 最初のコメント
    value: { min: { path: "comments[*].date", type: date } }
  - label: コメントの文
    value: { each: { path: comments }, value: { path: text } }
```

## via でたどる参照が書かれていない行と、参照先に値が無い行は、空欄になる

- ID: EX-expr-via-optional
- 示す仕様: KW-expr.via・KW-expr.path
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: 親＝、親の期限＝、親の題＝
  - `TASK-2`: 親＝TASK-1、親の期限＝2026-10-05、親の題＝設計
  - `TASK-3`: 親＝TASK-2、親の期限＝、親の題＝実装

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
due: 2026-10-05
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
parent: TASK-2
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - label: 親
    path: parent
  # TASK-1 は親を書いていない（任意の参照が空）。TASK-3 の親（TASK-2）は期限を書いていない。どちらも空欄で、エラーではない
  - label: 親の期限
    value: { via: parent, path: due }
  - label: 親の題
    value: { via: parent, path: title }
```

## レンズの絞り込みに、決まった語でないキーは書けない

- ID: EX-lens-filter-unknown-key
- 示す仕様: CTX-lens-filter
- 結果: ビューの定義の誤りになる（文面に「color」を含む）

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
kind: lens
filters:
  - { id: open, mode: hide, where: { path: data.status, equals: done }, color: red }
```

## cells は、クロス集計（kind: matrix）にだけ書ける

- ID: EX-view-cells-only-in-matrix
- 示す仕様: KW-view-matrix.cells・CTX-view-grid
- 結果: ビューの定義の誤りになる（文面に「matrix」を含む）

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
columns:
  - { label: 状態, path: status }
cells: { of: c }
```

## rows を書かない each.order に path を書くと定義のエラーになる

- ID: EX-view-each-order-path
- 示す仕様: KW-view-column-each.order
- 結果: ビューの定義の誤りになる（文面に「columns[1].each.order に path は書けません」を含む）

`.yde/schemas/entity.yaml`

```yaml
id: entity
match: "entities/*.yaml"
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: seq, type: int }
    - { key: label, type: string, role: title }
```

`entities/todo.yaml`

```yaml
id: ENT-todo
seq: 1
label: TODO
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "ENT-*" }
columns:
  - { label: 名前, path: label }
  # 列を seq の順に並べるときは、列にする要素を each.rows で書く（rows を書かない each.order は schemaId・fileGlob だけ）
  - each: { idPattern: "ENT-*", bind: other, order: { schemaId: entity, path: seq } }
    value: { path: label }
```

## グリッドには columns が必要

- ID: EX-view-grid-needs-columns
- 示す仕様: KW-view-grid.columns
- 結果: ビューの定義の誤りになる（文面に「columns」を含む）

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
```

## order の配列で、親の要素の値の順 → 文書の中の順に並べる

- ID: EX-view-grid-order-parent
- 示す仕様: CTX-view-order・KW-view-order.of・KW-view-grid.order・KW-view-rows.match
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `FLD-category.id`: エンティティ＝カテゴリ、項目＝ID
  - `FLD-category.name`: エンティティ＝カテゴリ、項目＝カテゴリ名
  - `FLD-todo.title`: エンティティ＝TODO、項目＝タイトル
  - `FLD-todo.due`: エンティティ＝TODO、項目＝期限
  - `FLD-todo-task.title`: エンティティ＝作業項目、項目＝作業名

`.yde/schemas/entity.yaml`

```yaml
id: entity
match: "entities/*.yaml"
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: label, type: string, role: title }
    - { key: seq, type: int }
    - key: items
      type: array
      item:
        type: object
        fields:
          - { key: id, type: id, required: true }
          - { key: label, type: string, role: title }
```

`entities/category.yaml`

```yaml
id: ENT-category
label: カテゴリ
seq: 1
items:
  - { id: FLD-category.id, label: ID }
  - { id: FLD-category.name, label: カテゴリ名 }
```

`entities/todo-task.yaml`

```yaml
id: ENT-todo-task
label: 作業項目
seq: 3
items:
  - { id: FLD-todo-task.title, label: 作業名 }
```

`entities/todo.yaml`

```yaml
id: ENT-todo
label: TODO
seq: 2
items:
  - { id: FLD-todo.title, label: タイトル }
  - { id: FLD-todo.due, label: 期限 }
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows:
  match:
    - node: { id: "ENT-*", bind: e }
    - edge: { contains: true }
    - node: { id: "FLD-*", bind: f }
  rowKey: f
# 1 つ目のソートキー: 親（束縛 e）の seq の順。2 つ目のソートキー: 行の要素の、文書の中の順。
# order: { schemaId: entity } だけだと、親の間がファイルの名前の順（category → todo-task → todo）になる
order:
  - { of: e, path: seq }
  - { schemaId: entity }
columns:
  - { label: エンティティ, of: e, path: label }
  - { label: 項目, path: label }
```

## グリッドは ID の形で行を選び、order の値の順に並べる

- ID: EX-view-grid-path-order
- 示す仕様: CTX-view-grid・CTX-view-rows・CTX-view-order・KW-view-column.path
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-2`: 状態＝doing、点＝5
  - `TASK-1`: 状態＝done、点＝3
  - `TASK-3`: 状態＝todo、点＝2

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows: { idPattern: "TASK-*" }
order: { schemaId: task, path: points, type: number, direction: desc }
columns:
  - { label: 状態, path: status }
  - { label: 点, path: points }
```

## クロス集計は、行の要素を起点に集めた要素を列の軸ごとに数え、既定では合計の行を出す

- ID: EX-view-matrix-count
- 示す仕様: CTX-view-matrix・CTX-view-cells・CTX-view-cells-columns・KW-view-matrix.totals
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-1`: todo＝1、doing＝1、done＝0
  - `TASK-2`
  - `TASK-3`
  - `合計`: todo＝1、doing＝1、done＝0

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
kind: matrix
rows: { idPattern: "TASK-*" }
cells:
  match:
    - node: { entity: task, bind: p }
    - edge: { relation: child-of, dir: in }
    - node: { entity: task, bind: c }
  of: c
  columns: { path: status, values: [todo, doing, done] }
```

## order の of に、行の照合に無い束縛名を書くと定義のエラーになる

- ID: EX-view-order-unknown-bind
- 示す仕様: KW-view-order.of
- 結果: ビューの定義の誤りになる（文面に「order[0].of の束縛「parent」が rows.match に見つかりません」を含む）

`.yde/schemas/entity.yaml`

```yaml
id: entity
match: "entities/*.yaml"
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: seq, type: int }
    - key: items
      type: array
      item:
        type: object
        fields:
          - { key: id, type: id, required: true }
          - { key: label, type: string, role: title }
```

`entities/todo.yaml`

```yaml
id: ENT-todo
seq: 1
items:
  - { id: FLD-todo.title, label: タイトル }
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows:
  match:
    - node: { id: "ENT-*", bind: e }
    - edge: { contains: true }
    - node: { id: "FLD-*", bind: f }
  rowKey: f
order:
  - { of: parent, path: seq }
  - { schemaId: entity }
columns:
  - { label: 項目, path: label }
```

## クエリの行は、解が行になり、of でほかの束縛の値を列にする

- ID: EX-view-query-rows
- 示す仕様: KW-view-rows.match・KW-view-rows.where・KW-view-column.of・CTX-query-node・CTX-condition
- 結果: 通る（誤りも警告も無い）
- ビュー `example` の行（並びの順）:
  - `TASK-2`: 親＝設計、状態＝doing
  - `TASK-3`: 親＝設計、状態＝todo

`.yde/schemas/task.yaml`

```yaml
id: task
match: "tasks/*.yaml"
entity: { type: task, defines: true }
root:
  type: object
  fields:
    - { key: id, type: id, required: true }
    - { key: title, type: string, role: title }
    - { key: status, type: enum, values: [todo, doing, done] }
    - { key: points, type: int }
    - { key: due, type: date }
    - { key: parent, type: ref, relation: child-of }
    - key: comments
      type: array
      item:
        type: object
        fields:
          - { key: date, type: date }
          - { key: text, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
points: 3
due: 2026-10-05
comments:
  - { date: 2026-10-01, text: 着手 }
  - { date: 2026-10-04, text: 完了 }
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 5
due: 2026-11-20
parent: TASK-1
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
points: 2
parent: TASK-1
```

`.yde/views/example.yaml`

```yaml
id: example
name: 例
rows:
  match:
    - node: { entity: task, bind: c }
    - edge: { relation: child-of }
    - node: { entity: task, bind: p }
  where:
    - { of: c, path: status, notEquals: done }
columns:
  - { label: 親, of: p, path: title }
  - { label: 状態, path: status }
```

