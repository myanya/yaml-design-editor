# 報告書の作成・地域選定・開始準備の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

対象は第3章の章扉・3-1・3-2・3-3-1（PDF12〜19ページ）。74項目を現行3・目的13・事業記録43・参考15へ整理しました。[照合記録](../assurance/decisions/DEC-36.yaml)と[WP-20-13](../planning/work-packages/WP-20-13.yaml)に範囲を残しています。20〜22ページは[実証業務・端末条件](report-operation.md)として照合済み。23〜30ページは[効果測定・現地意見](report-effect.md)として照合済み。31〜42ページも[アンケート](report-survey.md)として照合済みです。[仕様書案の初回照合](draft-audit.md)も完了しました。

現行3項目は既存5仕様に対応します。現時点の判定と実行件数は[業務モデルの実行範囲](execution-review.md)を参照してください。人による確認計画84件は未実施です。新しい末端仕様は追加していません。

15ページの「3自治体程度」「地域全体として人口約70万人以上」は候補地域の条件、16ページの2自治体・2消防機関・8医療機関は過去の参加実績です。参考人口や参加隊数を現在の業務マスタへ複写せず、条件の対象・単位・概数を維持します。資料の脚注表記は保持し、外部資料の版や現在人口を検証済みとは扱いません。

19ページのチェックリスト9行の「〇」と承認・開始日時は原事業の記録です。現在の訓練・受入テストの完了、実装の充足、データ削除や実環境接続の許可へ転記しません。現在の判定は下の対応表・比較表で別に確認できます。

抜粋では折返し・空白を整え、離れた箇所を「／」で区切ります。表の備考欄が空欄の行は、その旨を補記しています。ページ共通の章名・著作権表示・実証ステップの図は文脈として扱い、画像内の人物・患者・車両の例を業務データへ複写しません。

## 一覧

| 監査項目 | PDFページ | 種類 | 処置 | 左右・表の欄・図注 |
|---|---|---|---|---|
{#each rows}
| [{id}](../catalog/report-audit/{id}.yaml) | {pdfPage} | {kind} | {disposition} | {part} |
{/each}

## 記載と処置理由

{#each rows}
### {id} {title}

出典: [{source}](../catalog/fragments/{source}.yaml) — {location}

抜粋: {excerpt}

解釈: {interpretation}

対応する現行の末端仕様:{#each specifications} [{id}](../catalog/specifications/{id}.yaml){/each}

比較する仕様（採用ではない）:{#each relatedSpecifications} [{id}](../catalog/specifications/{id}.yaml){/each}

将来案の目録:{#each proposalGroup} [{id}](../catalog/specifications/{id}.yaml){/each}

残る判断:{#each decisions} [{id}](../assurance/decisions/{id}.yaml){/each}

担当: {owner}

次の確認: {nextAction}
{/each}

## 現行条件の受入条件と実装判定

取り込み対応と充足・実行状態は別です。将来案や比較の参照はこの表へ含めません。

| 監査項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each matches}
| [{context}](../catalog/report-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}

## 目的・過去記録との比較と現在の判定

この表の参照は採用・充足の根拠ではありません。原事業の訓練や開始判定が完了していても、今回の対象版で確認を実施した証跡には使いません。

| 監査項目 | 比較する仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each comparisons}
| [{context}](../catalog/report-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}
