# 仕様書案と全資料の取り込み点検

[照合記録](../assurance/decisions/DEC-40.yaml)・[取り込み監査](../planning/work-packages/WP-20-06.yaml)・[外部基準の版候補](external-baselines.md)

仕様書案のPDF全18ページを章・表・図注に分け、対応する受入条件と判定を下表から辿れるようにしました。表紙と目次には印刷ページがなく、本文はPDFの3ページから始まります。抜粋は空白・折り返しを整え、離れた語句を「／」で区切っています。表3-1の番号は業務のL3番号です。別紙1の機能IDと区別しています。

- 図3-2の「通知なしでも確認」は[一覧の受入条件](../catalog/specifications/SPEC-R109.yaml)と[未実施の確認計画](../assurance/reviews/REVIEW-109.yaml)に反映しました。認証・確定先・公開期限の制限は維持します。
- 3(3)の出動場所は[自動取得の受入条件](../catalog/specifications/SPEC-R17.yaml)に反映しました。手入力や手修正は不要で、精度の数値は未指定です。
- 年代・消防本部/消防署の原表記と変更後の扱いは[基準版の判断](../assurance/decisions/DEC-01.yaml)を参照してください。図表に再掲された仕様を重複して評価しません。

出動場所と通知先外の閲覧については、[実行した範囲と残る差異](execution-review.md)を確認できます。

## 判断待ちと確認先

提案段階の判断を案件全体から抽出します。確認者は根拠を参照し、採否と理由を判断記録に残します。

{#each pending}
### [{id}](../assurance/decisions/{id}.yaml) {q}

{plan}

{why}

確認先　{owner}
{/each}

## 仕様書案の照合

| 項目 | PDF / 紙面 | 章・表・図 | 処置 | 出典の抜粋 | 対応と留意点 |
|---|---|---|---|---|---|
{#each items}
| [{id}](../catalog/draft-audit/{id}.yaml) {title} | {page} / {printed} | {loc} | {choice} | [{quote}](../catalog/fragments/{source}.yaml) | {text}{#each specs} [{.}](../catalog/specifications/{.}.yaml){/each}{#each decisions} [{.}](../assurance/decisions/{.}.yaml){/each} |
{/each}

## 受入条件と判定

1行は照合項目と仕様の組です。複数の箇所で同じ仕様が現れます。個別の評価と実行証跡は評価IDから確認できます。

| 項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each matches}
| {context} | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}

## 公開8資料のページ点検

対象は[当初の公開PDF](../sources/README.md)です。内容確認を終えたページにも、判断待ちや未実現の条件が残ります。

報告書は[冒頭](report-foundation.md)・[開始準備](report-preparation.md)・[業務](report-operation.md)・[効果測定](report-effect.md)・[アンケート](report-survey.md)・[第4章](report-audit.md)に分けています。別紙は[機能](function-coverage.md)・[業務列](business-context-audit.md)・[フロー](flow-audit.md)・[ER](er-mapping.md)・[画面](screen-contracts.md)・[ガイド](guide-audit.md)・[情報保護](../assurance/decisions/DEC-13.yaml)から詳細を確認できます。

| 資料 | PDF | 確認 | 照合範囲・処置の根拠 |
|---|---|---|---|
{#each pages}
| [{src}](../catalog/sources/{src}.yaml) | [{page}](../catalog/fragments/{id}.yaml) | {status} | {reason} |
{/each}
