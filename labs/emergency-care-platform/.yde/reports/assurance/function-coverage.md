# 機能条件の取り込み点検

YAML原本とYDEのビューから生成しています。直接編集しません。
別紙1の55機能行の「機能概要」「備考」を、全6ページの本文・描画と照合した初回点検です。条件は原文の逐語転記ではなく要約です。原文・PDFページは各行の出典へ辿って確認します。
末端仕様への対応は仕様の充足・実装済みを意味しません。備考の実証中変更、将来案、背景説明を区別し、資料箇所に追記したDEC等の作業メモを原文の条件に数えません。
役割列・画面ID・L3説明・機能IDのない業務行は[列の監査](business-context-audit.md)へ転記しています。55説明は初回照合済みで54行を対応・1行を解釈待ちとしています。報告書を含む全87ページの取り込み監査は残っています。[DEC-22](../assurance/decisions/DEC-22.yaml)に範囲と残作業を記録しています。件数は全体完成率ではありません。

## 次に処理する条件

この節に行がなければ、現在抽出した条件の分解・照合待ちは0件です。全資料の取り込み監査や、各仕様の実現・受入とは別です。

{#each pending}
### {id} {title}

機能行: [{functionReview}](../catalog/function-reviews/{functionReview}.yaml) ／ 欄: {part}

理由: {reason}

担当: {owner}

次の確認: {nextAction}
{/each}

## 条件と仕様の判定

1行は原条件と末端仕様の組です。同じ仕様への複数の対応を、仕様数や充足率の分母に重ねて数えません。

| 原条件 | 末端仕様 | 評価 | 判定 | 実行状態 | 差異 |
|---|---|---|---|---|---|
{#each trace}
| [{condition}](../catalog/function-conditions/{condition}.yaml) | [{specification}](../catalog/specifications/{specification}.yaml) | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |{#each gaps} [{id}](../assurance/gaps/{id}.yaml){/each} |
{/each}

## 原機能行の照合範囲

| 機能行 | 原文・PDFページ | 本文 | 備考 |
|---|---|---|---|
{#each reviews}
| [{id} {title}](../catalog/function-reviews/{id}.yaml) | [{source}](../catalog/fragments/{source}.yaml) | {overviewReview} | {notesReview} |
{/each}

## 条件ごとの処置

{#each conditions}
### {id} {title}

原本: [{id}](../catalog/function-conditions/{id}.yaml) ／ 機能行: [{functionReview}](../catalog/function-reviews/{functionReview}.yaml) ／ 欄: {part} ／ 処置: {disposition}

末端仕様:{#each specifications} [{value}](../catalog/specifications/{value}.yaml){/each}

理由: {reason}

残作業の担当: {owner} ／ 次の確認: {nextAction}
{/each}
