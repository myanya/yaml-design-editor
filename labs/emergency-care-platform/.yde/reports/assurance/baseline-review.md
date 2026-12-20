# 基準版と保留条件の確認

[原資料の照合](draft-audit.md)と[外部基準の版候補](external-baselines.md)から判断の必要な箇所を抽出しました。この一覧はYDEで生成します。

まず[DEC-01](../assurance/decisions/DEC-01.yaml)で旧表記と実証中の変更を確認してください。年齢の算出時点などは[DEC-05](../assurance/decisions/DEC-05.yaml)に残ります。判断を合意した後も、対象仕様の受入条件と証跡を再確認してから判定を更新します。

## 評価を保留した仕様

| 仕様 | 評価と差異 | 保留の理由 | 確認先と次の作業 |
|---|---|---|---|
{#each holds}
| [{id} {title}](../catalog/specifications/{id}.yaml) | [{assessment}](../assurance/assessments/{assessment}.yaml){#each gaps} [{.}](../assurance/gaps/{.}.yaml){/each} | {why} | [{decision}](../assurance/decisions/{decision}.yaml)　{owner}　{next} |
{/each}

## 画面・導入支援の保留と確認計画

[分解時の判断](../assurance/decisions/DEC-14.yaml)を引き継ぎ、[評価の扱い](../assurance/decisions/DEC-55.yaml)を更新しました。上表の保留のうち表4-1の確認手順を示します。担当は候補の役割です。実施日や結果は未記録です。

| 確認計画と仕様 | 条件を確認する相手 | 試すこと | 残す証跡 |
|---|---|---|---|
{#each manual}
| [{review}](../assurance/reviews/{review}.yaml)・[{spec}](../catalog/specifications/{spec}.yaml) | [{decision}](../assurance/decisions/{decision}.yaml)　{who} | {how} | {proof} |
{/each}

## 外部基準ごとの判断

[今回の受入条件](../assurance/decisions/DEC-49.yaml)は4基準すべての適用版・適用範囲の確定です。4件とも[準拠対象文書の原要求](../catalog/specifications/SPEC-R64.yaml)を保持します。2025-02-16時点の公開版をラボの実証業務に適用し、実証当時の契約や後続環境での適用と区別します。資料にアクセスできても本件での採用・準拠が確定するわけではありません。

| 対象 | 採否 | 残る確認 | 確認先 |
|---|---|---|---|
{#each standards}
| [{id} {title}](../catalog/standards/{id}.yaml) | {selection} | {confirmation} | {owner} |
{/each}

## ラボで確定した適用版と業務範囲

| 判断 | 基準 | 適用版 | 対象業務と境界 |
|---|---|---|---|
{#each applications}
| [{decision}](../assurance/decisions/{decision}.yaml) | [{standard}](../catalog/standards/{standard}.yaml) | {edition} | {scope} |
{/each}

## 争点ごとの根拠と提案

{#each issues}
### [{id}](../assurance/decisions/{id}.yaml) {title}（{area}・{status}）

{q}

{current}

{why}

確認先　{owner}

次の確認　{next}

関連仕様　{#each targets} [{.}](../catalog/specifications/{.}.yaml){/each}

根拠箇所　{#each refs} [{.}](../catalog/fragments/{.}.yaml){/each}

{/each}
## 情報保護・非機能・運用の確認先

各行は末端仕様と差異の組です。確認先の作業は[差異の対応計画](gap-response-plan.md)にまとめています。実端末・導入支援を含む未実施の確認計画は[検証一覧](verification.md)で参照できます。

| 分類 | 仕様 | 受入条件 | 判定と差異 | 確認先と次の作業 |
|---|---|---|---|---|
{#each nf}
| [{parent}](../catalog/specifications/{parent}.yaml) | [{id} {title}](../catalog/specifications/{id}.yaml) | {acceptance} | [{result}](../assurance/assessments/{assessment}.yaml)　[{gap}](../assurance/gaps/{gap}.yaml) | {owner}　{next} |
{/each}
