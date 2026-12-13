# 階層別の進捗

この文書は `planning/work-packages/` からYDEのレポートで生成しています。直接編集しません。

**目標 → 工程 → 具体作業**の順に確認します。「完了」はその作業の完了であり、業務仕様の充足とは別です。
件数は現在列挙した具体作業だけを数え、目標・工程を重複して数えません。作業の大きさは一定ではないため、工数や全体の完成率には換算しません。

残作業量は[工数見積もり](work-estimates.md)で確認できます。原本はWPに紐づく見積YAMLで、重なる作業を一度だけ数え、検証待ち・確認待ちを分けています。

## 目標別の内訳

| 目標・共通作業 | 状態・範囲 | 到達点 | 計画済み | 完了 | 作業中 | 確認待ち | 未着手 | 次にすること |
|---|---|---|---:|---:|---:|---:|---:|---|
{#each goals}
| [{title}](../planning/work-packages/{id}.yaml) | {state}・{scope} | {values.現在の到達点} | {values.計画済み作業} | {values.完了} | {values.作業中} | {values.確認待ち} | {values.未着手} | {values.次にすること} |
{/each}

## 工程と具体作業

{#each tree}

### {title}

{#each phases}

#### {id} {title} — {state}

[工程の完了条件と根拠](../planning/work-packages/{id}.yaml)

| 作業 | 状態 | 到達点 | 次にすること |
|---|---|---|---|
{#each tasks}
| [{id} {title}](../planning/work-packages/{id}.yaml) | {state} | {summary} | {next} |
{/each}
{/each}
{/each}
