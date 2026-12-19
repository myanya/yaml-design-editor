# 外部基準の版と適用確認

YAML原本とYDEのビューから生成しています。直接編集しません。
[今回の受入条件](../assurance/decisions/DEC-49.yaml)は、4基準すべての適用版と適用範囲の確定です。2025-02-16時点の公開版を、このラボで再現する実証業務に適用します。実証当時の契約での採用や後続環境の適用とは区別します。

取得版、実証時の探索候補、ラボの適用版を分けて記載しています。台帳の検証は条項の充足や準拠を証明しません。
依頼者の指定条件に基づく個別の判断は各台帳の`decision`で参照します。対象基準・採否・合意資料を照合し、適用範囲や対象外の理由を確認します。調査記録だけでは採用を確定できません。[判断と確認先の一覧](baseline-review.md)も参照してください。

| 基準 | 採用判断 | 今回確認できた版（比較用を含む） | 取得範囲と不足 | 確認先 |
|---|---|---|---|---|
{#each standards}
| [{id} {title}](../catalog/standards/{id}.yaml) | {selection} | {observedEdition} | {acquisition} | {owner} |
{/each}

## ラボで確定した適用版と業務範囲

| 判断 | 基準 | 適用版 | 対象業務と境界 |
|---|---|---|---|
{#each applications}
| [{decision}](../assurance/decisions/{decision}.yaml) | [{standard}](../catalog/standards/{standard}.yaml) | {edition} | {scope} |
{/each}

{#each standards}
## {id} {title}

要求: [{specification}](../catalog/specifications/{specification}.yaml) ／ 原資料箇所: [{originalSource}](../catalog/fragments/{originalSource}.yaml) ／ 調査: [{research}](../assurance/decisions/{research}.yaml)

実証時の探索候補: {historicalCandidate}

資料に記載された対象: {scopeFromSource}

取得済みの版候補:{#each candidateSources} [{value}](../catalog/sources/{value}.yaml){/each}

照合箇所:{#each scopeEvidence} [{value}](../catalog/fragments/{value}.yaml){/each}

採用判断: {selection}。{decisionRationale}

ラボの適用版の根拠資料（空欄は指定なし）:{#each selectedSources} [{value}](../catalog/sources/{value}.yaml){/each}

残る確認: {confirmation}

次の作業: {nextAction}

{/each}
