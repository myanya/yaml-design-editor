# 差異の代替と再評価計画

YAML原本とYDEのビューから生成しています。直接編集しません。
領域と残る理由は別の軸です。未着手をYDEの制約と断定せず、再現済みの制約には根拠を残します。
確認計画の整備・台帳検証の成功は、要求の実行済み・充足・差異の解消を意味しません。

## 対応方針の一覧

| 差異 | 領域 | 残る理由 | 方針 | 確認先 | 次にすること |
|---|---|---|---|---|---|
{#each gaps}
| [{id} {title}](../assurance/gaps/{id}.yaml) | {kind} | {#each causes}{label} {/each} | {handling} | {owner} | {nextAction} |
{/each}

## 個別の根拠と再評価

{#each gaps}
### {id} {title}

要求: {impact}

対象仕様: {#each specifications}[{value}](../catalog/specifications/{value}.yaml) {/each}

分類の根拠: {rationale}

今回の代替: {alternative}

実行定義: {#each models}{value} {/each}

残る差異: {remaining}

根拠・再現手順: {#each basis}[{value}](../{value}) {/each}

確認先: {owner}

再評価を始める条件: {revisit}

確認する内容と証跡: {confirmation}

次の作業: {nextAction}

{/each}

## 要求からの逆引き

1行は差異と仕様の組です。末端仕様がfalseの行は未分解の親仕様であり、適合判定の母数へ加えません。

| 仕様 | 末端仕様 | 要求 | 差異 | 確認先 |
|---|---|---|---|---|
{#each links}
| [{spec}](../catalog/specifications/{spec}.yaml) | {leaf} | {statement} | [{gap}](../assurance/gaps/{gap}.yaml) | {owner} |
{/each}
