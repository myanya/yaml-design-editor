# 業務モデルの実行範囲

[作業の進捗](progress.md) ／ [操作・閲覧の対応](operation-traceability.md) ／ [検証手順](verification.md) ／ [差異の対応計画](gap-response-plan.md)

仕様と評価のYAML原本からYDEで生成します。末端仕様を一度ずつ数え、出典や差異が複数ある場合も同じ行にまとめます。

{#each totals}
[資料基準 {baseline}](../assurance/decisions/{baseline}.yaml) の対象 **{total}件** のうち、架空データで実行済み **{tested}件**、未実行 **{untested}件** です。

| 充足 | 部分充足 | 未充足 | 保留 | 未評価 | 対象外 |
|---:|---:|---:|---:|---:|---:|
| {passed} | {partial} | {missing} | {held} | {unassessed} | {outside} |
{/each}

## 一致度の読み方

{#each metrics}
対象外を除く **{base}件** に対する割合です。保留・未評価も分母に残し、率は小数第3位を四捨五入します。分母が0件の場合は未算定です。

| 指標 | 件数 | 割合（%） | 数える条件 |
|---|---:|---:|---|
| モデル対応 | {mapped} | {mappedPct} | 評価からモデル定義を参照できる |
| 確認実施 | {verified} | {verifiedPct} | 実行済みで証跡がある |
| 適合 | {met} | {metPct} | 確認実施のうち原仕様を充足したもの |
{/each}

部分充足に点数を付けません。未実施の確認計画は確認実施件数に含めません。上の指標は記録された判定の集計です。変更後の原本を評価するときは[版照合と再検証の手順](../assurance/VERIFICATION.md)を確認してください。

### モデル対応のうち未実行の仕様

{#each linked}
- [{id}](../assurance/assessments/{evaluation}.yaml)　{why}
{/each}

## 仕様種別ごとの判定

| 種別 | 充足 | 部分充足 | 未充足 | 保留 | 未評価 | 対象外 |
|---|---:|---:|---:|---:|---:|---:|
{#each kinds}
| {kind} | {passed} | {partial} | {missing} | {held} | {unassessed} | {outside} |
{/each}

保留の理由と次の確認は[基準版と保留条件](baseline-review.md)から、画面と導入支援の手順は[確認計画](baseline-review.md#画面導入支援の保留と確認計画)から辿れます。

## 登録と病院別の閲覧で確認した範囲

[出動場所](../catalog/specifications/SPEC-R17.yaml)は画像なし・ありの登録時に架空の住所変換結果を受け取ります。[調整中](../catalog/specifications/SPEC-R109.yaml)と[自院確定](../catalog/specifications/SPEC-R112.yaml)の一覧では、登録通知の有無、確定先、観測日時を変えて表示を確認します。実際のGPS、地図、認証・認可、原画面の遷移は未確認です。[判断記録](../assurance/decisions/DEC-53.yaml)と[試し方](../assurance/DASHBOARD.md)を参照してください。

## 実行済み

評価のリンクから実行記録へ進めます。実行した範囲に残る差異も示します。

| 仕様 | 原資料の箇所 | 判定 | 実行定義 | 差異 |
|---|---|---|---|---|
{#each executed}
| [{spec} {title}](../catalog/specifications/{spec}.yaml) |{#each sources} [{.}](../catalog/fragments/{.}.yaml){/each} | [{result}](../assurance/assessments/{evaluation}.yaml) |{#each model} `{.}`{/each} |{#each gaps} [{.}](#{.}){/each} |
{/each}

## 未実行

関連する定義があっても受入条件を試していない場合はここに残します。評価のリンクから理由を、差異のリンクから確認先を引けます。

| 仕様 | 原資料の箇所 | 判定 | 関連する定義 | 差異 |
|---|---|---|---|---|
{#each pending}
| [{spec} {title}](../catalog/specifications/{spec}.yaml) |{#each sources} [{.}](../catalog/fragments/{.}.yaml){/each} | [{result}](../assurance/assessments/{evaluation}.yaml) |{#each model} `{.}`{/each} |{#each gaps} [{.}](#{.}){/each} |
{/each}

## 確認先と次の作業

{#each owners}
<a id="{id}"></a>
### [{id} {title}](../assurance/gaps/{id}.yaml)

{owner}　{next}

{/each}
[差異の対応計画へ戻る](gap-response-plan.md)
