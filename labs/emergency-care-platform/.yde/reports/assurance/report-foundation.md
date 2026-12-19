# 報告書の冒頭・第1/2章の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

対象は実証報告書の冒頭・第1/2章（PDF1〜11ページ）。55項目を現行5・将来6・目的12・事業記録15・観察8・参考9へ整理しました。[照合記録](../assurance/decisions/DEC-35.yaml)と[具体作業WP-20-12](../planning/work-packages/WP-20-12.yaml)に範囲を残しています。第4章は[別の照合一覧](report-audit.md)、第3章12〜19ページは[作成・地域選定・開始準備の一覧](report-preparation.md)、20〜22ページは[実証業務・端末条件](report-operation.md)で照合し、23〜30ページは[効果測定・現地意見](report-effect.md)で照合し、31〜42ページは[アンケート](report-survey.md)として照合済みです。[仕様書案の初回照合](draft-audit.md)も完了しました。

現行5項目は既存7仕様に対応します。仕様の追加や判定変更はありません。現時点の判定と実行件数は[業務モデルの実行範囲](execution-review.md)を参照してください。人による確認計画84件は未実施です。資料への対応・参照があっても充足とは判定しません。

時間短縮・費用軽減は目指す効果です。報告書の「一定の効果を確認」は過去の事業についての記載で、YDEで実証した記録ではありません。測定条件・母数は[第3章の照合](report-effect.md)で、未記載条件も含めて追跡します。令和6〜7年の日程は現在のWPの期限へ、支援・助言の関係は患者データの閲覧権限へ変換しません。

4ページ左の実証時動作と右の将来案、6ページの課題/期待効果、10ページの月単位の工程、11ページの実施・支援体制を区別します。A/B市・aaa〜hhh病院等は模式例として保持し、実マスタ・件数上限・権限継承を補いません。

抜粋は折返し・空白を整え、離れた箇所を「／」で区切っています。表紙に紙面番号の印字はありません。共通の章名・著作権表示は文書の文脈として扱います。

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
