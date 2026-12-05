# ER図と業務モデルの対応

YAML原本とYDEのビューから生成しています。直接編集しません。
別紙3 PDF2の8データ単位・28代表項目・6関係線を照合しました。原図は代表セクション・代表項目を示し、非管理テーブルを省略しています。記載のない項目・一時記録を禁止する意味ではありません。
原図の1:Nは最小件数・NULL許可・削除連鎖まで指定していません。YDEの必須・参照中削除拒否を原図の条件へ逆輸入しません。
患者情報IDはSalesforceの内部IDです。業務上の患者番号やYDEのIDと同一と確定しません。原図のオブジェクト・レコードタイプとモデルの保有配列は別の構造です。
台帳と保持先の照合は要求の充足ではありません。[DEC-21](../assurance/decisions/DEC-21.yaml)に範囲と残る条件を記録しています。

## データ単位

| 原図 | 種別 | モデルの対応方式 | 生成入力のエンティティ |
|---|---|---|---|
{#each objects}
| [{id} {title}](../catalog/er/objects/{id}.yaml) | {sourceKind} | {binding} | {modelEntity} |
{/each}
{#each objects}
### {id} {title}

原オブジェクト: {objectName} ／ 名称変更前: {baseObject} ／ レコードタイプ: {recordType}

原図の備考: {sourceNotes}

データ目録: [{dataItem}](../catalog/items/{dataItem}.yaml) ／ 定義参照: {modelDefinition}

要求:{#each specifications} [{value}](../catalog/specifications/{value}.yaml){/each} ／ 差異:{#each gaps} [{value}](../assurance/gaps/{value}.yaml){/each}

残る条件: {remaining}

出典: [{source}](../catalog/fragments/{source}.yaml)
{/each}

## 代表項目

項目定義の参照は実在する親の項目を指します。入れ子のエンティティ内の項目は「生成入力の保持先」と定義原本で照合し、架空の定義IDを作りません。

| 原項目 | 所属 | 原セクション | 原図での役割 | 生成入力の保持先 | 定義参照 |
|---|---|---|---|---|---|
{#each fields}
| [{id} {title}](../catalog/er/fields/{id}.yaml) | [{object}](../catalog/er/objects/{object}.yaml) | {section} | {sourceRole} | {modelEntity}.{modelKey} | {modelField} |
{/each}
{#each fields}
- [{id}](../catalog/er/fields/{id}.yaml): {remaining} 定義原本: {definitionFile} ／ [出典](../catalog/fragments/{source}.yaml)
{/each}

## 関係線

| 原図の線 | 1側 | N側 | 多重度 | 最小件数 | 削除連鎖 | モデルの保持先 |
|---|---|---|---|---|---|---|
{#each relations}
| [{id} {title}](../catalog/er/relations/{id}.yaml) | [{one}](../catalog/er/objects/{one}.yaml) | [{many}](../catalog/er/objects/{many}.yaml) | {sourceCardinality} | {minimum} | {deletion} | {modelEntity}.{modelKey} |
{/each}
{#each relations}
### {id} {title}

対応方式: {binding} ／ 定義参照: {modelField} ／ N側の原項目: {sourceField}

要求:{#each specifications} [{value}](../catalog/specifications/{value}.yaml){/each} ／ 差異:{#each gaps} [{value}](../assurance/gaps/{value}.yaml){/each}

残る条件: {remaining}

出典: [{source}](../catalog/fragments/{source}.yaml)
{/each}
