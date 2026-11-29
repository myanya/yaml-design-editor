# 分解前の親仕様の判定

RUN-PILOT-02時点の記録です。現在の集計・充足根拠には使いません。

```yaml
id: AS-R19
title: 患者入力項目
specification: SPEC-R19
baseline: DEC-01
result: partial
executed: true
model:
- care-case
evidence:
- RUN-PILOT-02
gaps:
- GAP-06
- GAP-03
rationale: 実行できた部分は証跡に残したが、原仕様との差があり充足とは判定しない。
```

```yaml
id: AS-R20
title: 医療圏別の病院通知
specification: SPEC-R20
baseline: DEC-01
result: unfulfilled
executed: false
model: []
evidence: []
gaps:
- GAP-02
- GAP-06
rationale: 代表モデルに未実装。YDEでの表現不能とは断定せず、差異の確認先・再評価条件に従って追加する。
```

```yaml
id: AS-R23
title: 受入可と回答した他院への通知
specification: SPEC-R23
baseline: DEC-01
result: unfulfilled
executed: false
model: []
evidence: []
gaps:
- GAP-02
- GAP-06
rationale: 代表モデルに未実装。YDEでの表現不能とは断定せず、差異の確認先・再評価条件に従って追加する。
```
