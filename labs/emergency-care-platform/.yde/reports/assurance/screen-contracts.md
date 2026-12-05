# 原画面の表示・遷移とモデルの対応

YAML原本からYDEで生成しています。直接編集しません。
画面契約で、未登録の入力・登録後の情報・時間超過、調整中・自院確定後、一覧と詳細を分けています。認証・公開ポリシーは患者データ段階の対象外で、未指定の段階とは区別します。
記載済みの実行ボタンを画面遷移と分けています。ボタン対応の空欄は、操作がないとの判定ではありません。
同じ画面IDに条件違いの契約があります。保持先・代替操作への対応は実装済みや充足を意味しません。

| 画面契約 | 原画面 | 役割 | データ段階 | 遷移の記載 |
|---|---|---|---|---|
{#each items}
| [{id} {title}](../catalog/screens/{id}.yaml) | [{screen}](../catalog/items/{screen}.yaml) | {audience} | {dataStage} | {navigation} |
{/each}
{#each items}
## {id} {title}

対象条件: {condition}

原画面の表示: {display}

表示に対応する保持先:{#each visibleModelFields} {value}{/each}

非表示にする保持項目:{#each hiddenModelFields} {value}{/each}

入力項目の対応:{#each inputs} [{value}](../catalog/input-fields/{value}.yaml){/each}

要求:{#each specifications} [{value}](../catalog/specifications/{value}.yaml){/each}

遷移の記載: {navigation}
{#each transitions}

- {trigger} → [{target}](../catalog/items/{target}.yaml) ／ [{specification}](../catalog/specifications/{specification}.yaml)。{retention}
{/each}

業務操作への対応:
{#each commands}

- 原文「{label}」 ／ {labelStatus} ／ [{labelReview}](../assurance/decisions/{labelReview}.yaml) → [{capability}](../assurance/capabilities/{capability}.yaml) ／ [{specification}](../catalog/specifications/{specification}.yaml)。対象: {precondition} 効果: {effect}
{/each}

代替の操作・閲覧:{#each capabilities} [{value}](../assurance/capabilities/{value}.yaml){/each}

残る差異: {remaining}

出典:{#each sources} [{value}](../catalog/fragments/{value}.yaml){/each} ／ [照合記録](../assurance/decisions/{review}.yaml)
{/each}
