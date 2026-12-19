# 残作業の見積もり

`planning/estimates/` と `planning/estimate-baselines/` を原本とし、YDEで生成しています。直接編集しません。

{#each totals}
基準日: {date}。{confidence}

当面の3目標: **残り {remainingLow}〜{remainingHigh}時間**。見積開始時の {initialLow}〜{initialHigh}時間から、完了した作業分を差し引き、追加で合意した範囲の工数を加えています。人日への換算は時間を8で割り、予定待ちを含む経過日数とは区別します。次段階の受け渡し準備は別枠で {nextLow}〜{nextHigh}時間です。

時間の意味: {unit}

自動検証の待ち時間は別に **{waitLow}〜{waitHigh}時間程度**。{waitBasis}

対象: {scope}

重複除外: {dedup}

含まない範囲: {exclusions}

依頼者等の確認: {approvals}

更新方法: {update}
{/each}

## WPごとの内訳

currentは当面の3目標、nextは次段階の受け渡し準備です。未充足件数・WP件数からの比例計算ではありません。

| WP・作業 | 範囲 | 着手時（時間） | 残量（時間） | この行に含め重複計上しないWP |
|---|---|---:|---:|---|
{#each rows}
| [{wp} {title}](../planning/work-packages/{wp}.yaml) | {scope} | {low}〜{high} | {remainLow}〜{remainHigh} | {#each covers}{.} {/each} |
{/each}

## 算定範囲と変動要因

{#each rows}
### {id} {title}

範囲: {basis}

幅・依存: {uncertainty}
{/each}
