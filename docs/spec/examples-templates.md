# 仕様の例: 変換のひな型とレポート

<!-- この文書は devtrack から生成する（./gradlew devtrackDocs）。直接直さない。ひな形は devtrack/.yde/reports/examples-md.md（分野ごとのレポートが同じひな形を使う） -->

変換のひな型の指示と、レポートの例。1 つの例は小さなワークスペース（定義と文書）で、開いて検証したときの結果を添えている。
結果は repo-tests の `SpecTest` が実際に開いて確かめているので、ここに書いてあるとおりに動く。
**原本は [devtrack/](../../devtrack/README.md) の `spec/examples/`**（1 例 1 ファイルの YAML）。足す・直すときは YAML を書き、`./gradlew devtrackDocs` で作り直す。

## レポートには template が必要

- ID: EX-report-needs-template
- 示す仕様: KW-report.template
- 結果: レポートの定義の誤りになる（文面に「template」を含む）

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
# template を書かない例
build:
  x: 1
```

`.yde/reports/example.md`

```yaml
x
```

## $concat は配列をつなげ、$flatten は $each の結果を 1 段ならす

- ID: EX-template-concat-flatten
- 示す仕様: KW-template.$concat・KW-template.$flatten
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
設計・急ぎ・実装
最初・最後
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  tags:
    $each: { $view: tasks }
    $flatten: true
    $build: { $copy: values.札 }
  more:
    $concat:
      - [最初]
      - [最後]
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each tags}{.}{#if more}・{/if}{/each}
{#each more}{.}{#if more}・{/if}{/each}
```

## マップの項目ごとに作った配列を連結し、キーを残せる

- ID: EX-template-entry-flatten
- 示す仕様: KW-template.$eachEntry・KW-template.$flatten
- 結果: 通る（誤りも警告も無い）

生成する `design/entries.yaml`

```yaml
- {case: first, field: a}
- {case: second, field: b}
- {case: second, field: c}
```

`.yde/transforms/entries.yaml`

```yaml
id: entries
output: design/entries.yaml
input:
  cases: {empty: [], first: [{key: a}], second: [{key: b}, {key: c}]}
build:
  $eachEntry: cases
  $flatten: true
  $build:
    $each: .
    $build: {case: $key, field: {$copy: key}}
```

## $format は、埋まらない穴があると「無い」になり、マップのキーごと落ちる

- ID: EX-template-format-missing
- 示す仕様: KW-template.$format・KW-template.$first
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
- TASK-1（3 点） / 3 点
- TASK-2（12 点） / 12 点
- TASK-3（点なし）
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  rows:
    $each: { $view: tasks }
    $build:
      id: { $copy: id }
      points: { $format: "{values.点} 点" }
      label:
        $first:
          - { $format: "{id}（{values.点} 点）" }
          - { $format: "{id}（点なし）" }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each rows}
- {label}{#if points} / {points}{/if}
{/each}
```

## $group は、キーが同じ要素をまとめ、まとまりごとに組み立てる

- ID: EX-template-group
- 示す仕様: KW-template.$group・KW-template.$by・KW-template.$bind
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
done: TASK-1
doing: TASK-2
todo: TASK-3
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  groups:
    $group: { $view: tasks }
    $by: { $copy: values.状態 }
    $build:
      key: { $copy: key }
      ids:
        $each: items
        $build: { $copy: id }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each groups}
{key}: {#each ids}{.}{#if more}, {/if}{/each}
{/each}
```

## $map・$number・$date は、値を置き換え・数として読み・年月日をそろえる

- ID: EX-template-map-number-date
- 示す仕様: KW-template.$map・KW-template.$using・KW-template.$number・KW-template.$date・KW-template.$as
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
TASK-1 完了 003 2026-10-05
TASK-2 doing 012 2026-11-20
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  rows:
    $each: { $view: tasks }
    $build:
      $format: "{id} {state} {num} {due}"
      $with:
        state: { $map: { $copy: values.状態 }, $using: { todo: 未着手, done: 完了 } }
        num: { $number: { $copy: values.点 }, $as: "000" }
        due: { $date: { $copy: values.期限 } }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each rows}
{.}
{/each}
```

## 受け取る値は $名前 で読み、繰り返しの中では $position が使える

- ID: EX-template-params-loop
- 示す仕様: KW-report.params・CTX-template
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力（渡す値: who＝田中）:

```text
田中 さんの一覧
1. TASK-1
2. TASK-2
3. TASK-3
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
params: [who]
build:
  who: $who
  rows:
    $each: { $view: tasks }
    $build:
      n: $position
      id: { $copy: id }
template: example.md
```

`.yde/reports/example.md`

```yaml
{who} さんの一覧
{#each rows}
{n}. {id}
{/each}
```

## rules は名前を付けた組み立てで、同じ名前は上から when を調べて最初に合ったものを使う

- ID: EX-template-rules-apply
- 示す仕様: CTX-template-rule・KW-template.$apply
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
TASK-1 小
TASK-2 大
TASK-3 点なし
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  rows: { $each: { $view: tasks }, $apply: size }
rules:
  - { id: size, when: [ { path: values.点, gte: 10 } ], build: { $format: "{id} 大" } }
  - { id: size, when: [ { path: values.点, exists: true } ], build: { $format: "{id} 小" } }
  - { id: size, build: { $format: "{id} 点なし" } }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each rows}
{.}
{/each}
```

## $trim は空白をまとめ、$case は名前の書き方をそろえる

- ID: EX-template-trim-case
- 示す仕様: KW-template.$trim・KW-template.$case
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
[設計 の 見直し] designReviewItem
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  rows:
    $each: { $view: tasks, $where: [ { path: id, equals: TASK-1 } ] }
    $build:
      $format: "[{title}] {name}"
      $with:
        title: { $trim: { $copy: values.題 } }
        name: { $case: design review item, $as: camel }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each rows}
{.}
{/each}
```

## $value は、値の式をいまの場所で計算する

- ID: EX-template-value-expr
- 示す仕様: KW-template.$value・CTX-expr
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
TASK-1 6
TASK-2 24
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  rows:
    $each: { $view: tasks }
    $build:
      $format: "{id} {double}"
      $with:
        double: { $value: { multiply: [ { path: values.点 }, 2 ] } }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each rows}
{.}
{/each}
```

## レポートは $view でビューの行を受け取り、ひな形の繰り返しで並べる

- ID: EX-template-view-each
- 示す仕様: CTX-report・KW-template.$view・KW-template.$each・KW-template.$build・KW-template.$copy
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
- TASK-1: done
- TASK-2: doing
- TASK-3: todo
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  rows:
    $each: { $view: tasks }
    $build:
      id: { $copy: id }
      status: { $copy: values.状態 }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each rows}
- {id}: {status}
{/each}
```

## $view の $params でビューの受け取る値を渡し、要素ごとにビューの行を読む。値が無ければ絞らない

- ID: EX-template-view-params
- 示す仕様: CTX-report・KW-template.$view・KW-template.$params・KW-template.$each・KW-view-grid.params
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力（渡す値: none＝）:

```text
- done: 設計, 試験
- doing: 実装
- 全部: 設計, 実装, 試験
```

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
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計
status: done
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: done
```

`.yde/views/tasks-by-status.yaml`

```yaml
id: tasks-by-status
params: [status]
rows:
  match: [{ node: { id: "TASK-*", bind: t } }]
  where: [{ of: t, path: status, equals: $status }]
columns:
  - { label: 題, path: title }
```

`.yde/reports/example.yaml`

```yaml
id: example
params: [none]
build:
  $let:
    statuses: [{ status: done }, { status: doing }]
  $build:
    # 要素ごとに、要素の値をビューの受け取る値 status に渡す（値は $each を書いた場所＝要素で組み立てる）
    groups:
      $each: .
      $of: statuses
      $build:
        status: { $copy: status }
        rows:
          $each: { $view: tasks-by-status, $params: { status: { $copy: status } } }
          $build: { title: { $copy: values.題 } }
    # 空の値は渡さない（その値で絞らない）
    all:
      $each: { $view: tasks-by-status, $params: { status: $none } }
      $build: { title: { $copy: values.題 } }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each groups}
- {status}: {#each rows}{title}{#if more}, {/if}{/each}
{/each}
- 全部: {#each all}{title}{#if more}, {/if}{/each}
```

## $when は条件に合うときだけ出し、$where はビューの行を絞る

- ID: EX-template-when-where
- 示す仕様: KW-template.$when・KW-template.$then・KW-template.$where
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
- TASK-2（対応中）
- TASK-3
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  open:
    $each: { $view: tasks, $where: [ { path: values.状態, notEquals: done } ] }
    $build:
      id: { $copy: id }
      mark: { $when: { path: values.状態, equals: doing }, $then: 対応中 }
template: example.md
```

`.yde/reports/example.md`

```yaml
{#each open}
- {id}{#if mark}（{mark}）{/if}
{/each}
```

## $where の比較値の $copy で、$of を書かずに行に無い名前を読むと、読み込み時のエラーになる

- ID: EX-template-where-copy-needs-of
- 示す仕様: KW-template.$where・KW-template.$view・KW-template.$of
- 結果: 検証のエラーになる（文面に「summary.yaml.rules[0].build.$each.$where[0]: $where の比較値の {$copy: ref} は、絞り込むビューの行（id・title・key・cells・values）の中のパスではありません。行の外の値と比べるには $of が必要です」を含む）

生成は誤りになる（文面に「行の外の値と比べるには $of が必要です」を含む）。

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
output: "design/summary.yaml"
build:
  first: { $apply: status-of, $with: { ref: TASK-1 } }
rules:
  # 正しくは { $copy: ., $of: ref }。$of が無いと、絞り込む行から読む。ref は行のキー（id・title・key・cells・values）に無いので、行の外の値（受け取った ref）を読むつもりの書き方としてエラーにする
  - id: status-of
    with: [ref]
    build:
      $each: { $view: tasks, $where: [{ path: id, equals: { $copy: ref } }] }
      $build: { $copy: values.状態 }
```

## $where の比較値に、規則が受け取った値を {$copy: ., $of: 名前} で書く

- ID: EX-template-where-copy-of
- 示す仕様: KW-template.$where・KW-template.$view・KW-template.$of・KW-template-rule.with
- 結果: 通る（誤りも警告も無い）

生成する `design/summary.yaml`

```yaml
first: [done]
third: [todo]
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
output: "design/summary.yaml"
build:
  first: { $apply: status-of, $with: { ref: TASK-1 } }
  third: { $apply: status-of, $with: { ref: TASK-3 } }
rules:
  - id: status-of
    with: [ref]
    build:
      $each: { $view: tasks, $where: [{ path: id, equals: { $copy: ., $of: ref } }] }
      $build: { $copy: values.状態 }
```

## $where の比較値に、同じ行の列を {$copy: values.列の見出し} で書く

- ID: EX-template-where-copy-same-row
- 示す仕様: KW-template.$where・KW-template.$view・KW-template.$copy
- 結果: 通る（誤りも警告も無い）

生成する `design/summary.yaml`

```yaml
selfReviewed: [TASK-2]
reviewedByOther: [TASK-1]
```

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
    - { key: owner, type: string }
    - { key: reviewer, type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: 設計の見直し
owner: 佐藤
reviewer: 鈴木
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
owner: 鈴木
reviewer: 鈴木
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
owner: 田中
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 担当, path: owner }
  - { label: 確認者, path: reviewer }
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
output: "design/summary.yaml"
build:
  # $of が無い $copy は、絞り込む行から読む。行の中のパス（values.列の見出し・id など）なら、同じ行の列との比較になる
  selfReviewed:
    $each: { $view: tasks, $where: [{ path: values.担当, equals: { $copy: values.確認者 } }] }
    $build: { $copy: id }
  reviewedByOther:
    $each: { $view: tasks, $where: [{ path: values.担当, notEquals: { $copy: values.確認者 } }] }
    $build: { $copy: id }
```

## ひな形の XML と Java の形式は値を出力言語に合わせて逃がす

- ID: EX-text-template-code-literals
- 示す仕様: KW-report.template
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
<x value="O&apos;Brien &amp; &lt;tag&gt;">&apos;O&apos;&apos;Brien &amp; &lt;tag&gt;&apos;</x>
String value = "a\n\"b\"\\c";
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  text: "O'Brien & <tag>"
  java: "a\n\"b\"\\c"
template: example.txt
```

`.yde/reports/example.txt`

```yaml
<x value="{text:xml}">{text:sql-string-xml}</x>
String value = {java:java-string};
```

## ひな形の穴は、形と表のセルの書き方を添えられる

- ID: EX-text-template-format-cell
- 示す仕様: KW-report.template
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
合計 1,234,567
| a\|b |
{そのまま}
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  total: 1234567
  note: "a|b"
template: example.md
```

`.yde/reports/example.md`

```yaml
合計 {total:#,##0}
| {note:cell} |
{{そのまま}}
```

## ひな形の穴の sql-string は、値を SQL の文字列定数にする

- ID: EX-text-template-sql-string
- 示す仕様: KW-report.template
- 結果: 通る（誤りも警告も無い）

レポート `example` の出力:

```text
VALUES ('O''Brien', '');
```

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
    - { key: due, type: string }
    - key: tags
      type: array
      item: { type: string }
```

`tasks/a.yaml`

```yaml
id: TASK-1
title: "  設計  の  見直し "
status: done
points: 3
due: 2026/10/5
tags: [設計, 急ぎ]
```

`tasks/b.yaml`

```yaml
id: TASK-2
title: 実装
status: doing
points: 12
due: 2026年11月20日
tags: [実装]
```

`tasks/c.yaml`

```yaml
id: TASK-3
title: 試験
status: todo
```

`.yde/views/tasks.yaml`

```yaml
id: tasks
rows: { idPattern: "TASK-*" }
columns:
  - { label: 題, path: title }
  - { label: 状態, path: status }
  - { label: 点, path: points }
  - { label: 期限, path: due }
  - { label: 札, path: tags }
```

`.yde/reports/example.yaml`

```yaml
id: example
build:
  name: "O'Brien"
  empty: ""
template: example.md
```

`.yde/reports/example.md`

```yaml
VALUES ({name:sql-string}, {empty:sql-string});
```

