# 患者入力と画面・ER図・業務モデルの対応

YAML原本とYDEのビューから生成しています。直接編集しません。
対象は患者入力画面の17項目と3制御です。ER図は代表項目を示し、記載がないことは不要・対象外の根拠になりません。
保持先への対応は要求の充足を意味しません。選択肢・専用画面・実端末の動作は個別仕様の評価と差異へ辿ります。

| 項目・制御 | 原仕様の型 | 値の場所 | ER図での記載 | 要求 |
|---|---|---|---|---|
{#each items}
| [{id} {title}](../catalog/input-fields/{id}.yaml) | {sourceType} | {modelPath} | {erTreatment} | {#each specifications}[{value}](../catalog/specifications/{value}.yaml) {/each} |
{/each}
{#each items}
## {id} {title}

原画面: [{screen}](../catalog/items/{screen}.yaml) ／ データ目録: [{dataItem}](../catalog/items/{dataItem}.yaml)

要求:{#each specifications} [{value}](../catalog/specifications/{value}.yaml){/each}

入力の出典:{#each sources} [{value}](../catalog/fragments/{value}.yaml){/each} ／ ER図: [{erSource}](../catalog/fragments/{erSource}.yaml)

原仕様の条件: {sourceRule}

モデル項目の対応: {binding}。定義参照: {modelField}。値の場所: {modelPath}。定義原本: {definitionFile}

残る差異・確認事項: {remaining}

照合記録: [{review}](../assurance/decisions/{review}.yaml)
{/each}