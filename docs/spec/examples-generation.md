# 仕様の例: 生成と段

<!-- この文書は devtrack から生成する（./gradlew devtrackDocs）。直接直さない。ひな形は devtrack/.yde/reports/examples-md.md（分野ごとのレポートが同じひな形を使う） -->

生成の定義（.yde/transforms/）と、段の規則・補正の例。1 つの例は小さなワークスペース（定義と文書）で、開いて検証したときの結果を添えている。
結果は repo-tests の `SpecTest` が実際に開いて確かめているので、ここに書いてあるとおりに動く。
**原本は [devtrack/](../../devtrack/README.md) の `spec/examples/`**（1 例 1 ファイルの YAML）。足す・直すときは YAML を書き、`./gradlew devtrackDocs` で作り直す。

## checks は、build の前に 1 回だけ評価し、失敗すると文書を作らない

- ID: EX-generate-checks
- 示す仕様: KW-generator.checks・KW-template.$fail
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「records: レコード REC-2 の版（-1）が負です」を含む）。

`.yde/transforms/records.yaml`

```yaml
id: records
each: records
output: "design/records/{id}.yaml"
input:
  records:
    - {id: REC-1, version: 0}
    - {id: REC-2, version: -1}
checks:
  - $fail:
      $each: records
      $build:
        $when: [{path: version, lt: 0}]
        $then: {$format: 'レコード {id} の版（{version}）が負です'}
build:
  id: {$copy: id}
```

## checks は、失敗した検査があっても残りの検査を評価し、失敗をすべて報告する

- ID: EX-generate-checks-all
- 示す仕様: KW-generator.checks・KW-template.$fail
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「records: レコード REC-2 の版（-1）が負です」を含む）。

`.yde/transforms/records.yaml`

```yaml
id: records
each: records
output: "design/records/{id}.yaml"
input:
  owner: ""
  records:
    - {id: REC-1, version: 0}
    - {id: REC-2, version: -1}
checks:
  - $when: [{path: owner, empty: true}]
    $fail: 担当（owner）が空です
  - $fail:
      $each: records
      $build:
        $when: [{path: version, lt: 0}]
        $then: {$format: 'レコード {id} の版（{version}）が負です'}
build:
  id: {$copy: id}
```

## checks が通れば、値は使わず、build の結果だけを文書にする

- ID: EX-generate-checks-pass
- 示す仕様: KW-generator.checks・KW-template.$validate
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
first: REC-1
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  records:
    - {id: REC-1, version: 0}
checks:
  - $fail:
      $each: records
      $build:
        $when: [{path: version, lt: 0}]
        $then: {$format: 'レコード {id} の版が負です'}
  - $validate:
      schemas:
        - id: record
          match: 'records/*.yaml'
          root:
            type: object
            fields:
              - {key: id, type: id, required: true}
              - {key: version, type: int, required: true}
      documents:
        records/first.yaml: {$copy: 'records[0]'}
build:
  first: {$copy: 'records[0].id'}
```

## equals の比べる値にしたローカルな名前が配列だと、定義のエラーになる（is の条件を前に並べると分けられる）

- ID: EX-generate-condition-operand-array
- 示す仕様: KW-condition.equals・KW-condition.is・KW-template.$let
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「条件 {path: target, equals: …} の比べる値 $same が配列です。equals が比べるのは、値 1 つです（配列の要素のどれかと比べるときは oneOf と書きます）」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  corrections:
    - {id: COR-001, target: FLD-title, same: FLD-title}
    - {id: COR-002, target: FLD-memo, same: [FLD-memo]}
build:
  # same が文字のものだけを比べる（is の条件が成り立たなければ、後ろの条件は評価しない）
  guarded:
    $each: corrections
    $build:
      $let: {same: {$copy: same}}
      $build: {$when: [{path: $same, is: string}, {path: target, equals: $same}], $then: {$copy: id}}
  # is を並べないと、COR-002 の same（配列）が equals に届いて、定義のエラーになる
  unguarded:
    $each: corrections
    $build:
      $let: {same: {$copy: same}}
      $build: {$when: [{path: target, equals: $same}], $then: {$copy: id}}
```

## oneOf の比べる値の配列は、$名前 でも {$copy} でも、要素を並べて比べる

- ID: EX-generate-condition-operand-list
- 示す仕様: KW-condition.oneOf・KW-condition.includesAny・KW-template.$let
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
byName:
  - FLD-title
  - FLD-memo
byNameInList:
  - FLD-title
  - FLD-memo
byCopy:
  - FLD-title
  - FLD-memo
byCopyInList:
  - FLD-title
  - FLD-memo
withLiteral:
  - FLD-title
  - FLD-count
  - FLD-memo
others:
  - FLD-count
tagged:
  - FLD-title
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  allowed: [string, text]
  fields:
    - {id: FLD-title, type: string, tags: [text, key]}
    - {id: FLD-count, type: int, tags: [number]}
    - {id: FLD-memo, type: text}
build:
  # 4 つの書き方は同じ結果（型が allowed のどれかである項目）
  byName:
    $let: {allowed: {$copy: allowed}}
    $build: {$each: fields, $build: {$when: [{path: type, oneOf: $allowed}], $then: {$copy: id}}}
  byNameInList:
    $let: {allowed: {$copy: allowed}}
    $build: {$each: fields, $build: {$when: [{path: type, oneOf: [$allowed]}], $then: {$copy: id}}}
  byCopy: {$each: fields, $build: {$when: [{path: type, oneOf: {$copy: allowed, $of: model}}], $then: {$copy: id}}}
  byCopyInList: {$each: fields, $build: {$when: [{path: type, oneOf: [{$copy: allowed, $of: model}]}], $then: {$copy: id}}}
  # 決まった値と並べて書ける。not も成り立つ
  withLiteral: {$each: fields, $build: {$when: [{path: type, oneOf: [int, {$copy: allowed, $of: model}]}], $then: {$copy: id}}}
  others: {$each: fields, $build: {$when: [{not: {path: type, oneOf: {$copy: allowed, $of: model}}}], $then: {$copy: id}}}
  # includesAny（配列の値が、どれかを要素に持つ）。tags を書いていない FLD-memo は、決められないので選ばれない
  tagged: {$each: fields, $build: {$when: [{path: tags, includesAny: {$copy: allowed, $of: model}}], $then: {$copy: id}}}
```

## 依存先の定義が読み込みエラーのときは、定義が無い場合と区別して報告する

- ID: EX-generate-depends-on-load-error
- 示す仕様: KW-generator.dependsOn・KW-generator.name
- 結果: 検証のエラーになる（文面に「base.yaml.name は文字列で書きます（マップになっています」を含む）

生成は誤りになる（文面に「依存先の生成の定義「base」は読み込みエラーです（base.yaml。その文書のエラーを先に直します。依存している定義: summary）」を含む）。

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
```

`.yde/transforms/base.yaml`

```yaml
id: base
# 引用符の無い値の中の「: 」で、name がマップになっている（文字列で書くキー）
name:
  生成入力: 一覧
output: "design/base.yaml"
build:
  x: 1
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
dependsOn: [base]
output: "design/summary.yaml"
build:
  x: 1
```

## 生成の定義は、業務モデルの並びの要素ごとに 1 文書を作る

- ID: EX-generate-each-actions
- 示す仕様: CTX-generator・KW-generator.each・KW-generator.output・KW-generator.build
- 結果: 通る（誤りも警告も無い）

生成する `design/actions/finish-task.yaml`

```yaml
id: finish-task
name: 完了にする
method: finishTask
```

生成する `design/actions/reopen-task.yaml`

```yaml
id: reopen-task
name: やり直す
method: reopenTask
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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
each: actions
output: "design/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $copy: label }
  method: { $case: { $copy: id }, $as: camel }
```

## each を書いたときは、output に要素ごとに変わる穴が要る

- ID: EX-generate-each-needs-hole
- 示す仕様: KW-generator.each・KW-generator.output
- 結果: 検証のエラーになる（文面に「生成の定義を読み込めません: actions.yaml: each を書いたときは、output に要素ごとに変わる穴」を含む）

生成は誤りになる（文面に「穴」を含む）。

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
each: actions
output: "design/actions.yaml"
build:
  id: { $copy: id }
```

## 文面を指定して、生成をエラーで止める

- ID: EX-generate-fail
- 示す仕様: KW-template.$fail・KW-template.$when
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: オーバーライド COR-001（対象 TYP-common.title）は受け付けません。型は業務モデルを直します」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  correction: {id: COR-001, target: TYP-common.title}
build:
  title: 確定した設計
  check:
    $when: [{path: correction.target, startsWith: TYP-}]
    $then:
      $fail:
        $format: 'オーバーライド {correction.id}（対象 {correction.target}）は受け付けません。型は業務モデルを直します'
```

## $fail の中の $first は、最後の選択肢の文面が埋まらないと、黙って通さず、定義のエラーになる

- ID: EX-generate-fail-first
- 示す仕様: KW-template.$fail・KW-template.$first・KW-template.$format
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: 変換「final」: $fail の文面を作れません（埋まらないプレースホルダ: correction.note。ひな型: オーバーライド {correction.id}（{correction.note}）は受け付けません）」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  correction: {id: COR-001, target: TYP-common.title}
build:
  $when: [{path: correction.target, startsWith: TYP-}]
  $fail:
    $first:
      - $format: 'オーバーライド {correction.id}（{correction.reason}）は受け付けません'
      - $format: 'オーバーライド {correction.id}（{correction.note}）は受け付けません'
```

## $fail の文面が埋まらないときの別の文面は、$first に並べる（最後の選択肢は必ず埋まる文面にする）

- ID: EX-generate-fail-first-pass
- 示す仕様: KW-template.$fail・KW-template.$first・KW-template.$format
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: オーバーライド COR-001 は受け付けません」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  correction: {id: COR-001, target: TYP-common.title}
build:
  $when: [{path: correction.target, startsWith: TYP-}]
  $fail:
    $first:
      - $format: 'オーバーライド {correction.id}（{correction.reason}）は受け付けません'
      - $format: 'オーバーライド {correction.id} は受け付けません'
```

## 違反を集めた文面の配列は、1 件ずつのエラーになる

- ID: EX-generate-fail-list
- 示す仕様: KW-template.$fail・KW-template.$each・KW-template.$flatten・KW-template.$concat
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: オーバーライド COR-003: 属性 base は変えられません」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  corrections:
    - {id: COR-001, target: TYP-common.title, set: {maxLength: 10}}
    - {id: COR-002, target: FLD-task.title, set: {label: 件名}}
    - {id: COR-003, target: FLD-task.memo, set: {type: text, base: string}}
build:
  $fail:
    $each: corrections
    $bind: correction
    $flatten: true
    $build:
      $concat:
        - - $when: [{path: target, startsWith: TYP-}]
            $then: {$format: 'オーバーライド {id}: 型（{target}）は変えられません'}
        - $eachEntry: set
          $flatten: true
          $build:
            - $when: [{path: $key, oneOf: [type, base]}]
              $then:
                $format: 'オーバーライド {id}: 属性 {attribute} は変えられません'
                $with: {id: {$copy: id, $of: correction}, attribute: $key}
```

## $fail の文面のプレースホルダが埋まらないときは、黙って通さず、定義のエラーになる

- ID: EX-generate-fail-message
- 示す仕様: KW-template.$fail・KW-template.$format
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: 変換「final」: $fail の文面を作れません（埋まらないプレースホルダ: correction.reason。ひな型: オーバーライド {correction.id}（{correction.reason}）は受け付けません）」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  correction: {id: COR-001, target: TYP-common.title}
build:
  $when: [{path: correction.target, startsWith: TYP-}]
  $fail:
    $format: 'オーバーライド {correction.id}（{correction.reason}）は受け付けません'
```

## 止める条件に合わなければ、$fail は何もせず、キーごと出力から落ちる

- ID: EX-generate-fail-pass
- 示す仕様: KW-template.$fail
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
title: 確定した設計
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  correction: {id: COR-001, target: FLD-task.title}
  violations: []
build:
  title: 確定した設計
  check:
    $when: [{path: correction.target, startsWith: TYP-}]
    $then:
      $fail:
        $format: 'オーバーライド {correction.id}（対象 {correction.target}）は受け付けません'
  listed:
    $fail: {$copy: violations}
```

## $fieldIssues で項目の定義を検査し、違反を 1 件ずつ文面にして止める

- ID: EX-generate-field-issues
- 示す仕様: KW-template.$fieldIssues・KW-template.$fail・KW-template.$let・KW-generator.checks
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: オーバーライド COR-003（対象 FLD-task.tags）は受け付けません。unique のキーは、要素が object の配列で比べる項目を書きます（要素がスカラーなら unique: true）」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  corrections:
    - {id: COR-001, target: FLD-task.title, base: string, set: {pattern: '[A-Z].*'}}
    - {id: COR-002, target: FLD-task.code, base: string, set: {pattern: '('}}
    - {id: COR-003, target: FLD-task.tags, base: array, item: {type: string}, set: {unique: [name]}}
checks:
  - $fail:
      $each: corrections
      $flatten: true
      $build:
        $let:
          correction: {$copy: .}
          issues:
            $fieldIssues:
              field:
                type: {$copy: base}
                item: {$copy: item}
                pattern: {$copy: set.pattern}
                unique: {$copy: set.unique}
        $build:
          $each: .
          $of: issues
          $build:
            $format: 'オーバーライド {id}（対象 {target}）は受け付けません。{issue}'
            $of: correction
            $with: {issue: {$copy: .}}
build:
  title: 確定した設計
```

## 違反が無ければ $fieldIssues は空の配列を返し、$fail は止まらない

- ID: EX-generate-field-issues-pass
- 示す仕様: KW-template.$fieldIssues・KW-template.$fail
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
issues: []
broken:
  - "pattern が正規表現として不正です: ("
  - "「最大文字数」は整数である必要があります（現在値: many）"
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  set: {pattern: '[A-Z].*', maxLength: 20}
checks:
  - $fail:
      $fieldIssues:
        field: {type: string, pattern: {$copy: set.pattern}, maxLength: {$copy: set.maxLength}, format: {$copy: set.format}}
build:
  # 結果は配列の値（違反なしは空の配列）。書いていない属性（format）は、キーごと落ちる
  issues:
    $fieldIssues:
      field: {type: string, pattern: {$copy: set.pattern}, maxLength: {$copy: set.maxLength}, format: {$copy: set.format}}
  broken:
    $fieldIssues:
      field: {type: string, pattern: '(', maxLength: many}
```

## $fieldIssues の value で、初期値を項目の定義で検証する（名前付きの型は schemas で渡す）

- ID: EX-generate-field-issues-value
- 示す仕様: KW-template.$fieldIssues
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
number:
  - "「初期値」は整数である必要があります（現在値: abc）"
choice:
  - "「status」の値「doing」は選択肢 [todo, done] に含まれていません"
typed:
  - "「値」は 5 文字以内で入力してください（現在 7 文字）"
unset: []
empty:
  - "必須項目「値」が未設定です"
warned:
  - "「値」はスカラー値を想定しています"
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  types:
    - id: common
      kind: library
      definitions:
        title: {type: string, maxLength: 5}
build:
  number:
    $fieldIssues:
      field: {label: 初期値, type: int, min: 0}
      value: abc
  choice:
    $fieldIssues:
      field: {key: status, type: enum, values: [todo, done]}
      value: doing
  # 名前付きの型は、schemas に渡したスキーマ文書から解決する（ワークスペースの型は補わない）
  typed:
    $fieldIssues:
      field: {type: common#title}
      value: 長すぎる題です
      schemas: {$copy: types}
  # value のキーが無ければ、定義の検査だけ。value: null は、必須の違反
  unset:
    $fieldIssues:
      field: {type: string, required: true}
  empty:
    $fieldIssues:
      field: {type: string, required: true}
      value: null
  # 警告は、warnings: true と書いたときだけ返る
  warned:
    $fieldIssues:
      field: {type: string}
      value: [a, b]
      warnings: true
```

## $let で値に名前を付け、$名前 で読む（規則を 2 つに分けずに、途中の値を条件に使う）

- ID: EX-generate-let
- 示す仕様: KW-template.$let・KW-template.$build・KW-template-rule.with・KW-template.$with・KW-template.$first
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
loosened:
  - "FLD-title の maxLength: 300 は、業務モデルの 200 より緩い値です（いまより小さい値にします）"
  - "FLD-count の min: -1 は、業務モデルの 0 より緩い値です（いまより大きい値にします）"
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  fields:
    - {id: FLD-title, maxLength: 200, override: {maxLength: 300}}
    - {id: FLD-memo, maxLength: 200, override: {maxLength: 100}}
    - {id: FLD-count, min: 0, override: {min: -1}}
    - {id: FLD-name, maxLength: 50}
build:
  loosened:
    $each: fields
    $bind: field
    $flatten: true
    $build:
      $eachEntry: override
      $bind: value
      $flatten: true
      $build:
        - $apply: loosened
          $with: {field: {$copy: id, $of: field}, attribute: $key, value: $value, limit: {$copy: '[$key]', $of: field}}
rules:
  # 業務モデルより緩い値。value はオーバーライドの値、limit は業務モデルの値
  - id: loosened
    with: [field, attribute, value, limit]
    build:
      $let:
        direction:                    # 狭める向き（緩める指定でなければ「無い」）
          $first:
            - $when: [{path: $attribute, oneOf: [maxLength, max]}, {path: $value, gt: $limit}]
              $then: 小さい
            - $when: [{path: $attribute, oneOf: [minLength, min]}, {path: $value, lt: $limit}]
              $then: 大きい
      $build:
        $when: [{path: $direction, exists: true}]
        $then:
          $format: '{f} の {a}: {v} は、業務モデルの {b} より緩い値です（いまより{d}値にします）'
          $with: {f: $field, a: $attribute, v: $value, b: $limit, d: $direction}
```

## $let の名前を、規則が受け取る値の名前と同じにするとエラーになる

- ID: EX-generate-let-clash
- 示す仕様: KW-template.$let・KW-template-rule.with
- 結果: 検証のエラーになる（文面に「生成の定義を読み込めません: final.yaml: 規則「titled」の $let の名前「target」は、規則が受け取る値（with）の名前と重なります。別の名前にします」を含む）

生成は誤りになる（文面に「規則「titled」の $let の名前「target」は、規則が受け取る値（with）の名前と重なります」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
build:
  title: {$apply: titled, $with: {target: 一覧}}
rules:
  # target は、規則が受け取る値の名前なので、$let の名前にできない
  - id: titled
    with: [target]
    build:
      $let: {target: {$format: '{t} の表', $with: {t: $target}}}
      $build: $target
```

## 規則ライブラリの規則は、取り込む定義の規則を呼べない（単体で検査する）

- ID: EX-generate-library-closed
- 示す仕様: KW-rule-library.rules・KW-generator.uses
- 結果: 検証のエラーになる（文面に「生成の定義を読み込めません: lib/action-rules.yaml（規則ライブラリ）: 規則「method」が rules にありません」を含む）

生成は誤りになる（文面に「lib/action-rules.yaml（規則ライブラリ）: 規則「method」が rules にありません」を含む）。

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/lib/action-rules.yaml`

```yaml
kind: library
id: action-rules
rules:
  - id: summary
    build:
      method: { $apply: method }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
each: actions
uses: [action-rules]
output: "design/actions/{id}.yaml"
build: { $apply: summary }
rules:
  - { id: method, build: { $case: { $copy: id }, $as: camel } }
```

## 取り込んだ規則ライブラリと同じ名前の規則を、自分の rules に書くとエラーになる

- ID: EX-generate-library-duplicate-rule
- 示す仕様: KW-generator.uses・KW-generator.rules
- 結果: 検証のエラーになる（文面に「生成の定義を読み込めません: actions.yaml: 規則「method」は、取り込んだ規則ライブラリ「action-rules」（lib/action-rules.yaml）にもあります」を含む）

生成は誤りになる（文面に「同じ名前の規則は取り込めません」を含む）。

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/lib/action-rules.yaml`

```yaml
kind: library
id: action-rules
rules:
  - { id: method, build: { $case: { $copy: id }, $as: camel } }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
each: actions
uses: [action-rules]
output: "design/actions/{id}.yaml"
build:
  method: { $apply: method }
rules:
  # 変換定義の中なら「when の別案」になる書き方だが、取り込んだ規則には追加できない
  - { id: method, when: [ { path: id, equals: finish-task } ], build: finish }
```

## 規則ライブラリに output や build を書くと、文書の検証でエラーになる

- ID: EX-generate-library-rules-only
- 示す仕様: CTX-rule-library・KW-rule-library.kind
- 結果: 検証のエラーになる（文面に「スキーマに定義されていない項目です: output」を含む）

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/lib/action-rules.yaml`

```yaml
kind: library
id: action-rules
output: "design/rules.yaml"
build: { value: 1 }
rules:
  - { id: method, build: { $case: { $copy: id }, $as: camel } }
```

## 規則ライブラリの規則を uses で取り込み、$apply で使う（ライブラリ自体は文書を作らない）

- ID: EX-generate-library-uses
- 示す仕様: KW-generator.uses・KW-rule-library.kind・KW-rule-library.rules・KW-template.$apply
- 結果: 通る（誤りも警告も無い）

生成する `design/actions/finish-task.yaml`

```yaml
id: finish-task
name: "操作:完了にする"
method: finishTask
all: [finish-task, reopen-task]
```

生成する `design/actions/reopen-task.yaml`

```yaml
id: reopen-task
name: "操作:やり直す"
method: reopenTask
all: [finish-task, reopen-task]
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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/lib/action-rules.yaml`

```yaml
kind: library
id: action-rules
name: 操作の規則
rules:
  # 前提: いまの場所は業務モデルの操作（actions の要素）
  - id: titled
    with: [prefix]
    build:
      $format: "{prefix}:{label}"
      $with: { prefix: { $copy: ., $of: prefix }, label: { $copy: label } }
  # 取り込んだ規則の $of: model は、取り込む定義の業務モデル
  - id: all-actions
    build: { $each: actions, $of: model, $build: { $copy: id } }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
each: actions
uses: [action-rules]
output: "design/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $apply: titled, $with: { prefix: 操作 } }
  method: { $apply: method }
  all: { $apply: all-actions }
rules:
  - { id: method, build: { $case: { $copy: id }, $as: camel } }
```

## [$名前] で、$let に書いた表を名前の値のキーで読む

- ID: EX-generate-lookup
- 示す仕様: KW-template.$copy・KW-template.$let・KW-template.$eachEntry・KW-template.$bind
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
unsupported:
  - "FLD-title の min は指定できません（基底の種類は string）"
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  fields:
    - {id: FLD-title, base: string, set: {maxLength: 100, min: 1}}
    - {id: FLD-count, base: int, set: {min: 0, format: '#,##0', label: 件数}}
build:
  $let:
    table:                       # 属性 → 指定できる基底の種類
      maxLength: {bases: [string]}
      min: {bases: [int, number]}
      format: {bases: [int, number, date]}
  $build:
    unsupported:
      $each: fields
      $bind: field
      $flatten: true
      $build:
        $eachEntry: set
        $flatten: true
        $build:
          # 表に無い属性（label）は対象にしない。'[$key]' は、table のうち、キーがいまの属性のもの
          - $when:
              - {of: table, path: '[$key]', exists: true}
              - {not: {of: table, path: '[$key].bases', includes: {$copy: base, $of: field}}}
            $then:
              $format: '{id} の {a} は指定できません（基底の種類は {b}）'
              $with: {id: {$copy: id, $of: field}, a: $key, b: {$copy: base, $of: field}}
```

## 生成の定義に output を書かないと、文書の検証で output の場所にエラーが出る

- ID: EX-generate-output-required
- 示す仕様: KW-generator.output・KW-generator.kind
- 結果: 検証のエラーになる（文面に「.yde/transforms/summary.yaml output: 必須項目「作る文書の場所」が未設定です」を含む）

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
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
rules:
  - { id: method, build: { $case: { $copy: id }, $as: camel } }
```

## output は YAML の文書の場所で書く

- ID: EX-generate-output-yaml
- 示す仕様: KW-generator.output
- 結果: 検証のエラーになる（文面に「生成の定義を読み込めません: actions.yaml: output は YAML の文書の場所（.yaml）で書きます」を含む）

生成は誤りになる（文面に「.yaml」を含む）。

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/actions.yaml`

```yaml
id: summary
output: "design/summary.md"
build:
  x: 1
```

## 規則の with に予約名（key・index・position・model・element）を書くとエラーになる

- ID: EX-generate-rule-with-reserved
- 示す仕様: KW-template-rule.with・KW-generator.rules
- 結果: 検証のエラーになる（文面に「.yde/transforms/summary.yaml rules[0].with: 生成の定義を読み込めません: summary.yaml.rules[0].with: 規則「titled」の受け取る値の名前「key」は予約名です（予約名: key・index・position・model・element）。別の名前にします」を含む）

生成は誤りになる（文面に「規則「titled」の受け取る値の名前「key」は予約名です」を含む）。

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
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
output: "design/summary.yaml"
build:
  title: { $apply: titled, $with: { key: 一覧 } }
rules:
  # key は、繰り返しの中で使う名前（マップのキー）なので、受け取る値の名前にできない
  - id: titled
    with: [key]
    build: { $copy: ., $of: key }
```

## 組み立てた共通型を解き、継承する値と項目に明記した値を生成する

- ID: EX-generate-schema-model
- 示す仕様: KW-template.$schemaModel・KW-generator.input
- 結果: 通る（誤りも警告も無い）

生成する `design/values.yaml`

```yaml
types:
  - {name: common#title, maxLength: 200}
  - {name: common#inherited, maxLength: 200}
  - {name: common#explicit, maxLength: 100}
```

`.yde/transforms/resolve.yaml`

```yaml
id: resolve
output: design/values.yaml
input:
  $schemaModel:
    - id: common
      kind: library
      definitions:
        title: {type: string, maxLength: 200}
        inherited: {type: title}
        explicit: {type: title, maxLength: 100}
build:
  types:
    $each: types
    $build:
      name: {$copy: name}
      maxLength: {$copy: maxLength}
```

## 型の制約を緩める指定があれば、生成の途中で止める

- ID: EX-generate-schema-model-invalid
- 示す仕様: KW-template.$schemaModel
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「$schemaModel」を含む）。

`.yde/transforms/resolve.yaml`

```yaml
id: resolve
output: design/values.yaml
build:
  $schemaModel:
    - id: common
      kind: library
      definitions:
        title: {type: string, maxLength: 100}
        invalid: {type: title, maxLength: 200}
```

## 生成の入力はスコープ内のスキーマの原文と文書の場所を保持する

- ID: EX-generate-schema-sources
- 示す仕様: KW-generator.build・KW-generator.scope
- 結果: 通る（誤りも警告も無い）

生成する `design/sources.yaml`

```yaml
- id: common
  document: .yde/schemas/business/shared.yaml
  declared:
    id: common
    kind: library
    definitions:
      line: {type: string, maxLength: 100}
      explicit: {type: line, maxLength: 100}
      inherited: {type: line}
      flag: {type: boolean, default: false}
```

`.yde/workspace.yaml`

```yaml
scopes:
  - {id: business, include: ['schemas/business/**']}
  - {id: design, include: ['schemas/design/**']}
```

`.yde/schemas/business/shared.yaml`

```yaml
id: common
kind: library
definitions:
  line: {type: string, maxLength: 100}
  explicit: {type: line, maxLength: 100}
  inherited: {type: line}
  flag: {type: boolean, default: false}
```

`.yde/schemas/design/other.yaml`

```yaml
id: other
kind: library
definitions: {other: {type: string}}
```

`.yde/transforms/sources.yaml`

```yaml
id: sources
scope: business
output: design/sources.yaml
build: {$copy: schemas}
```

## 共有する型の参照と明記を保ち、利用箇所に個別指定を書く場所を用意する

- ID: EX-generate-schema-uses
- 示す仕様: KW-template.$schemaUses・KW-generator.input
- 結果: 通る（誤りも警告も無い）

生成する `design/uses.yaml`

```yaml
fields:
  - {key: left, type: part, fields: [{key: note}]}
  - {key: right, type: part, fields: [{key: note, maxLength: 60}]}
```

`.yde/transforms/prepare.yaml`

```yaml
id: prepare
output: design/uses.yaml
input:
  $schemaUses:
    - id: common
      kind: library
      definitions:
        part:
          type: object
          fields: [{key: note, type: string, maxLength: 100}]
        box:
          type: object
          fields:
            - {key: left, type: part}
            - {key: right, type: part, fields: [{key: note, maxLength: 60}]}
build:
  fields: {$copy: 'schemas[0].definitions.box.fields'}
```

## build が何も作らなかった要素は、文書を作らない

- ID: EX-generate-skip-when
- 示す仕様: KW-generator.build・KW-template.$when
- 結果: 通る（誤りも警告も無い）

生成する `design/actions/finish-task.yaml`

```yaml
id: finish-task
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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
each: actions
output: "design/actions/{id}.yaml"
build:
  $when: [ { path: id, equals: finish-task } ]
  $then:
    id: { $copy: id }
```

## 取り込む規則ライブラリが YAML の構文エラーのときは、規則ライブラリが無い場合と区別して報告する

- ID: EX-generate-uses-load-error
- 示す仕様: KW-generator.uses・KW-rule-library.kind
- 結果: 検証のエラーになる（文面に「summary.yaml.uses: 規則ライブラリ「names」は読み込みエラーです（lib/names.yaml。その文書のエラーを先に直します）」を含む）

生成は誤りになる（文面に「summary.yaml.uses: 規則ライブラリ「names」は読み込みエラーです（lib/names.yaml。その文書のエラーを先に直します）」を含む）。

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
```

`.yde/transforms/lib/names.yaml`

```yaml
kind: library
id: names
# 引用符の無い値の中の「: 」で、YAML として読み込めない
name: 共通の規則: 名前
rules:
  - id: label
    build: 見出し
```

`.yde/transforms/summary.yaml`

```yaml
id: summary
uses: [names]
output: "design/summary.yaml"
build:
  title: { $apply: label }
```

## 組み立てた文書の構造・参照・成立条件を検査する

- ID: EX-generate-validate
- 示す仕様: KW-template.$validate・KW-generator.input
- 結果: 通る（誤りも警告も無い）

生成する `design/final.yaml`

```yaml
verified:
  parent.yaml: {id: P, version: 0}
  child.yaml: {id: C, parent: P, version: 1}
```

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  $validate:
    schemas:
      - id: records
        match: '*.yaml'
        root:
          type: object
          fields:
            - {key: id, type: id, required: true}
            - {key: parent, type: ref}
            - {key: version, type: int, required: true}
          constraints:
            - {id: valid-version, check: [{gte: [{path: version}, 0]}], level: error, message: 版は零以上です}
    documents:
      parent.yaml: {id: P, version: 0}
      child.yaml: {id: C, parent: P, version: 1}
build:
  verified: {$copy: .}
```

## 検証にだけ、別のスコープのスキーマとビュー定義を追加する

- ID: EX-generate-validate-scopes
- 示す仕様: KW-template.$validate・KW-generator.scope
- 結果: 通る（誤りも警告も無い）

生成する `design/review.yaml`

```yaml
checked:
  design/final/task.yaml: {id: REC-task, source: task, view: task-list}
schemas: [record]
```

`.yde/workspace.yaml`

```yaml
scopes:
  - {id: business, include: ['schemas/business/**', 'views/business/**']}
  - {id: design, include: ['schemas/design/**', 'transforms/**'], uses: [business]}
```

`.yde/schemas/business/task.yaml`

```yaml
id: task
match: 'tasks/*.yaml'
entity: {type: task, defines: true}
root:
  type: object
  fields:
    - {key: id, type: id, required: true}
    - {key: memo, type: string}
```

`.yde/views/business/task-list.yaml`

```yaml
id: task-list
rows: {idPattern: 'T-*'}
columns: [{label: メモ, path: memo}]
```

`.yde/schemas/design/record.yaml`

```yaml
id: record
match: 'design/final/*.yaml'
root:
  type: object
  fields:
    - {key: id, type: id, required: true}
    - {key: source, type: ref}
    - {key: view, type: ref}
```

`.yde/transforms/final.yaml`

```yaml
id: final
scope: design
output: design/review.yaml
input:
  checked:
    $validate:
      schemas: {$each: schemas, $of: model, $build: {$copy: declared}}
      scopes: [business]
      documents:
        design/final/task.yaml: {id: REC-task, source: task, view: task-list}
  schemas: {$each: schemas, $of: model, $build: {$copy: id}}
build: {$copy: .}
```

## 検証に追加するスコープが無ければ、生成の定義のエラーになる

- ID: EX-generate-validate-scopes-unknown
- 示す仕様: KW-template.$validate
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「スコープ「business」がありません」を含む）。

`.yde/workspace.yaml`

```yaml
scopes:
  - {id: design, include: ['schemas/design/**', 'transforms/**']}
```

`.yde/schemas/design/record.yaml`

```yaml
id: record
match: 'design/final/*.yaml'
root:
  type: object
  fields:
    - {key: id, type: id, required: true}
```

`.yde/transforms/final.yaml`

```yaml
id: final
scope: design
output: design/review.yaml
build:
  $validate:
    scopes: [design, business]
    documents:
      design/final/task.yaml: {id: REC-task}
```

## scopes を書くと、どのスコープにも入らない定義も検証に追加する

- ID: EX-generate-validate-scopes-unscoped
- 示す仕様: KW-template.$validate
- 結果: 通る（誤りも警告も無い）

生成する `design/review.yaml`

```yaml
checked:
  design/final/task.yaml: {id: REC-task, source: task}
schemas: [record]
```

`.yde/workspace.yaml`

```yaml
scopes:
  - {id: business, include: ['schemas/business/**']}
  - {id: design, include: ['schemas/design/**', 'transforms/**'], uses: [business]}
```

`.yde/schemas/shared.yaml`

```yaml
id: shared
kind: library
definitions:
  code: {type: string, maxLength: 4}
```

`.yde/schemas/business/task.yaml`

```yaml
id: task
match: 'tasks/*.yaml'
entity: {type: task, defines: true}
root:
  type: object
  fields:
    - {key: id, type: id, required: true}
    - {key: code, type: 'shared#code'}
```

`.yde/schemas/design/record.yaml`

```yaml
id: record
match: 'design/final/*.yaml'
root:
  type: object
  fields:
    - {key: id, type: id, required: true}
    - {key: source, type: ref}
```

`.yde/transforms/final.yaml`

```yaml
id: final
scope: design
output: design/review.yaml
input:
  checked:
    $validate:
      schemas: {$each: schemas, $of: model, $build: {$copy: declared}}
      scopes: [business]
      documents:
        design/final/task.yaml: {id: REC-task, source: task}
  schemas: {$each: schemas, $of: model, $build: {$copy: id}}
build: {$copy: .}
```

## $when の is で、配列・マップ・null を区別して入力エラーにする

- ID: EX-generate-when-is
- 示す仕様: KW-condition.is・KW-template.$when・KW-template.$fail・KW-template.$first
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「final: オーバーライド COR-005: unique は、true・false か、項目のキーの配列で書きます（値が書かれていません）」を含む）。

`.yde/transforms/final.yaml`

```yaml
id: final
output: design/final.yaml
input:
  corrections:
    - {id: COR-001, set: {unique: true}}
    - {id: COR-002, set: {unique: 'true'}}
    - {id: COR-003, set: {unique: [name]}}
    - {id: COR-004, set: {unique: {key: name}}}
    - {id: COR-005, set: {unique: }}
    - {id: COR-006, set: {label: 件名}}
build:
  $fail:
    $each: corrections
    $build:
      # unique を書いていない COR-006 は、is も not is も成り立たないので、対象にならない
      $when: [{not: {path: set.unique, is: [boolean, array]}}]
      $then:
        $format: 'オーバーライド {id}: unique は、true・false か、項目のキーの配列で書きます（{reason}）'
        $with:
          reason:
            $first:
              - {$when: [{path: set.unique, is: string}], $then: 文字が書かれています。true・false には引用符を付けません}
              - {$when: [{path: set.unique, is: null}], $then: 値が書かれていません}
              - マップは書けません
```

## each を省くと、業務モデル全体から 1 文書を作る

- ID: EX-generate-whole-model
- 示す仕様: KW-generator.each
- 結果: 通る（誤りも警告も無い）

生成する `design/summary.yaml`

```yaml
actions: [finish-task, reopen-task]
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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/transforms/actions.yaml`

```yaml
id: summary
output: "design/summary.yaml"
build:
  actions:
    $each: actions
    $build: { $copy: id }
```

## 補正は、当たる要素が 1 つも無い変更を誤りにする

- ID: EX-stage-patch-no-match
- 示す仕様: KW-stage.kind
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「rename」を含む）。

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/workspace.yaml`

```yaml
stages:
  - { id: basic, name: 基本設計 }
```

`.yde/stages/rename.yaml`

```yaml
id: rename
stage: basic
kind: patch
changes:
  - each: actions
    where: [ { path: id, equals: archive-task } ]
    set: { label: 保管する }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
stage: basic
each: actions
output: "design/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $copy: label }
  audited: { $copy: audited }
```

## 段の補正は、個別の要素を選んで変える

- ID: EX-stage-patch-where
- 示す仕様: KW-stage.kind・KW-stage-change.where・KW-stage-change.set
- 結果: 通る（誤りも警告も無い）

生成する `design/actions/finish-task.yaml`

```yaml
id: finish-task
name: 完了にする
```

生成する `design/actions/reopen-task.yaml`

```yaml
id: reopen-task
name: 差し戻す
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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/workspace.yaml`

```yaml
stages:
  - { id: basic, name: 基本設計 }
```

`.yde/stages/rename.yaml`

```yaml
id: rename
stage: basic
kind: patch
changes:
  - each: actions
    where: [ { path: id, equals: reopen-task } ]
    set: { label: 差し戻す }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
stage: basic
each: actions
output: "design/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $copy: label }
  audited: { $copy: audited }
```

## 段の規則は、条件で選んだ要素を横ぐしに変える。stage を書いた生成の定義が、その段の項を読む

- ID: EX-stage-rule
- 示す仕様: CTX-stage・CTX-stage-change・KW-generator.stage・KW-workspace.stages
- 結果: 通る（誤りも警告も無い）

生成する `design/actions/finish-task.yaml`

```yaml
id: finish-task
name: 完了にする
audited: true
```

生成する `design/actions/reopen-task.yaml`

```yaml
id: reopen-task
name: やり直す
audited: true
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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/workspace.yaml`

```yaml
stages:
  - { id: basic, name: 基本設計 }
```

`.yde/stages/audit.yaml`

```yaml
id: audit
name: 監査の対象にする
stage: basic
kind: rule
changes:
  - each: actions
    set: { audited: true }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
stage: basic
each: actions
output: "design/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $copy: label }
  audited: { $copy: audited }
```

## 生成の定義の stage は、workspace.yaml の stages にある段を指す

- ID: EX-stage-unknown
- 示す仕様: KW-generator.stage・KW-workspace.stages
- 結果: 通る（誤りも警告も無い）

生成は誤りになる（文面に「detail」を含む）。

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
    - { key: status, type: enum, values: [todo, done] }
actions:
  - id: finish-task
    label: 完了にする
    target: { entity: task }
    do:
      - set: { path: status, value: done }
  - id: reopen-task
    label: やり直す
    target: { entity: task }
    do:
      - set: { path: status, value: todo }
```

`.yde/workspace.yaml`

```yaml
stages:
  - { id: basic, name: 基本設計 }
```

`.yde/transforms/actions.yaml`

```yaml
id: action-specs
stage: detail
each: actions
output: "design/actions/{id}.yaml"
build:
  id: { $copy: id }
  name: { $copy: label }
  audited: { $copy: audited }
```

