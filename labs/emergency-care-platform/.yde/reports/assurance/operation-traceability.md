# ダッシュボードと要求仕様の対応

この一覧はYAMLの対応台帳・仕様・評価からYDEで生成しています。直接編集しません。
対応は適合判定ではありません。未実現の関連条件も含め、判定と差異を別の欄で示します。
実験用追加には、原資料の要求に数えない操作や観察用の一覧があります。仕様を参照する場合も関連の確認用です。
検証手順の詳細は[検証一覧](verification.md)を参照してください。

## ダッシュボードの操作・閲覧

{#each capabilities}
### {id} {title}

[YAML原本](../assurance/capabilities/{id}.yaml) · {kind} · {basis}

入口: {#each entries}{id} {/each} / 定義: {model}

対応・関連仕様:{#each specifications} [{id}](../catalog/specifications/{id}.yaml){/each}

検証:{#each checks} {id}{/each}

{scope}

残る条件: {limitations}

{/each}

## 仕様・出典・評価への逆引き

1行は操作・閲覧と仕様の組です。行数を仕様数や適合率の分母に使いません。

実行記録は各評価のYAMLから辿れます。

| 機能 | 仕様 | 要求 | 出典箇所 | 判定 | 評価・差異 |
|---|---|---|---|---|---|
{#each links}
| [{capability}](../assurance/capabilities/{capability}.yaml) | [{specification}](../catalog/specifications/{specification}.yaml) | {statement} | {#each sources}[{id}](../catalog/fragments/{id}.yaml) {/each} | {result} | [{assessment}](../assurance/assessments/{assessment}.yaml) {#each gaps}[{id}](../assurance/gaps/{id}.yaml) {/each} |
{/each}
