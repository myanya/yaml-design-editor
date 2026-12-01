# 外部基準の版と適用確認

YAML原本とYDEのビューから生成しています。直接編集しません。
取得した版、実証時の探索候補、合意した適用版は別です。台帳の検証は条項の充足や準拠を証明しません。
採用・対象外の合意記録は各台帳の`decision`で参照します。調査記録だけでは採用を確定できません。

| 基準 | 採用判断 | 今回確認できた版 | 取得範囲と不足 | 確認先 |
|---|---|---|---|---|
{#each standards}
| [{id} {title}](../catalog/standards/{id}.yaml) | {selection} | {observedEdition} | {acquisition} | {owner} |
{/each}

{#each standards}
## {id} {title}

要求: [{specification}](../catalog/specifications/{specification}.yaml) ／ 原資料箇所: [{originalSource}](../catalog/fragments/{originalSource}.yaml) ／ 調査: [{research}](../assurance/decisions/{research}.yaml)

実証時の探索候補: {historicalCandidate}

資料に記載された対象: {scopeFromSource}

取得済みの版候補:{#each candidateSources} [{value}](../catalog/sources/{value}.yaml){/each}

照合箇所:{#each scopeEvidence} [{value}](../catalog/fragments/{value}.yaml){/each}

採用判断: {selection}。{decisionRationale}

合意した資料（空欄は指定なし）:{#each selectedSources} [{value}](../catalog/sources/{value}.yaml){/each}

確認すること: {confirmation}

次の作業: {nextAction}

{/each}
