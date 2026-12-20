# 報告書の実証業務・端末条件の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

対象は第3章3-3-2（PDF20〜22ページ）。40項目を現行6・目的8・将来4・事業記録9・参考13へ整理しました。[照合記録](../assurance/decisions/DEC-37.yaml)と[WP-20-14](../planning/work-packages/WP-20-14.yaml)に範囲を残しています。23〜30ページは[効果測定・現地意見](report-effect.md)として照合済み。31〜42ページも[アンケート](report-survey.md)として照合済みです。[仕様書案の初回照合](draft-audit.md)も完了しました。

現行6項目は既存4末端仕様への7対応です。電話での受入合意→確定登録→自院での氏名・生年月日表示を保持します。図の概略ボタン名は詳細画面の原文を置き換えません。現時点の判定と実行件数は[業務モデルの実行範囲](execution-review.md)を参照してください。人による確認計画84件は未実施です。新規末端仕様は追加していません。

21ページは業務フローの一例です。AsIs/ToBe（案）のレーン、病院収容前後、灰色の周辺業務・薄緑の今回の効果対象・点線枠の将来連携と指示線を分けます。①〜④は20ページの吹き出しとの対応で、実行済みの印ではありません。電子カルテ・消防OAへの連携は未採用です。

22ページの1隊1台/1院1台、iPhone12/iPad第9世代、ケース・Lightning端子、設定済み配布・MDMは実証時の記録です。現在の機種制約・同時接続上限・端末操作の許可や試験完了へ転記しません。比較する端末対策の現在の判定は下表で確認できます。

抜粋の折返し・空白・括弧を整え、離れた箇所を「／」で区切ります。共通の章名・実証ステップ・著作権表記は文脈とし、画面の人物・症状・端末識別子の例を業務データへ複写しません。図の色と枠の意味は画像と凡例を照合した解釈として記録しています。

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

## 期待・案・過去記録との比較と現在の判定

この表の参照は採用・充足の根拠ではありません。原事業の設定済み配布やMDM導入が記載されていても、今回の対象版で確認を実施した証跡には使いません。

| 監査項目 | 比較する仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each comparisons}
| [{context}](../catalog/report-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}
