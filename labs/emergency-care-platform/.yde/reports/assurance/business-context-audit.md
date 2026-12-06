# 別紙1の業務行・列の監査

YAML原本とYDEのビューから生成しています。直接編集しません。

保存PDFの全6ページにある57業務行の列を転記しています。55機能行のL3説明は意味の照合待ちです。電話の架電・受電の2行は、原資料がシステム処理を含まないと明記する業務として保持します。転記、条件の取り込み、仕様の充足は別の状態です。

対象者欄の〇を閲覧権限へ読み替えません。画面IDの長音記号「ー」は、画面との無関係を意味しません。原PDFの位置はページとヘッダを除いた業務行番号で示します。列の意味と残作業は[DEC-25](../assurance/decisions/DEC-25.yaml)に記録しています。

## 一覧

| 行監査 | PDFページ・業務行 | 業務目録 | 原機能ID | 救急隊 | 医療機関 | 管理者 | 原画面ID | L3説明の処置 |
|---|---|---|---|---|---|---|---|---|
{#each rows}
| [{id}](../catalog/business-contexts/{id}.yaml) | {pdfPage}・{dataRow} | [{process}](../catalog/items/{process}.yaml) | {functionId} | {rescueMark} | {hospitalMark} | {adminMark} | {screenId} | {descriptionReview} |
{/each}

## 行ごとの転記と次の確認

{#each rows}
### {id}

原機能ID: {functionId} ／ 機能概要・備考の照合: {functionReview}

原画面: {screenId} {screenName} ／ 画面目録: {screen}

対象者欄の〇に対応する役割:{#each markedRoles} [{id}](../catalog/items/{id}.yaml){/each}

L3説明（原文の折返しを保持）:

{description}

処置: {descriptionReview}

理由: {reason}

担当: {owner}

次の確認: {nextAction}
{/each}
