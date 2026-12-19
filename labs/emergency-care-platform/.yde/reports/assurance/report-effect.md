# 報告書の効果測定・現地意見の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

第3章3-3-3（PDF23〜30ページ）の115項目と、公表値55件を照合しました。[照合記録](../assurance/decisions/DEC-38.yaml)・[具体作業](../planning/work-packages/WP-20-15.yaml)から範囲を確認できます。31〜42ページのアンケートも[照合済み](report-survey.md)です。[仕様書案の初回照合](draft-audit.md)も完了しました。

新しい末端仕様・現行仕様への採用対応は追加していません。過去の調査工程、参加者の実感、原報告の評価、未採用の提案を区別します。現時点の判定と実行件数は[業務モデルの実行範囲](execution-review.md)を参照してください。人による確認計画84件は未実施です。

27ページは分母が変わります。受入確定登録2,041件はPF登録2,299件に対して88.78%、全搬送3,305件に対して61.75%です。比率を搬送完了率や現在の仕様適合率へ読み替えません。図の括弧ではPF患者登録件数までが消防の受領データ、確定登録がPF登録データです。

24ページの約70%は消防と医療機関を含む回答者の実感で、本頁に回答人数はありません。28ページの月次集計と29ページの平均注記は対象・期間・算出方法が同じと仮定しません。「実証参加あり医療機関のみ」は29ページの架電時間の図だけに明記されています。日別の原値は掲載されていないため、折れ線・軸文字から数値を復元していません。

全体の短縮効果が限定的という評価と、一部事案で短縮を感じた意見を併記します。資料にない対象件数・欠測/除外条件・重み付け・有意差や因果効果を補完しません。1日1回程度のログインを許容する意見は「無操作24時間後」の現行条件と別です。

## 公表値と集計条件

同じ値の再掲も、ページ上の別の出現として保持します。単位・小数桁・約の表記は原資料のままです。

| 測定値 | 指標・回答区分 | 期間 | 原値 | 出典 |
|---|---|---|---|---|
{#each measurements}
| [{id}](../catalog/report-measurements/{id}.yaml) | {metric} | {period} | {value}{unit} | [{audit}](../catalog/report-audit/{audit}.yaml) |
{/each}

## 分母を辿る利用割合

分子・分母は掲載件数への参照です。図の区画関係の解釈であることを原本に記録し、再計算値で公表割合を置き換えません。

| 測定値 | 割合の対象 | 原値 | 分子の件数 | 分母の件数 | 分母の対象・原値 |
|---|---|---|---|---|---|
{#each ratios}
| [{id}](../catalog/report-measurements/{id}.yaml) | {metric} | {value}% | [{numerator}](../catalog/report-measurements/{numerator}.yaml) | [{denominator}](../catalog/report-measurements/{denominator}.yaml) | {denominatorTitle}・{denominatorValue}件 |
{/each}

## 115項目の処置一覧

| 監査項目 | PDFページ | 種類 | 処置 | 図表の位置・役割 |
|---|---|---|---|---|
{#each rows}
| [{id}](../catalog/report-audit/{id}.yaml) | {pdfPage} | {kind} | {disposition} | {part} |
{/each}

## 記載と処置理由

抜粋の折返し・空白・括弧を整え、離れた箇所を「／」で区切ります。表の行列、色・記号、レーン、括弧・矢印と注記を画像で照合しました。図表の値とラベルの組は、連続した本文の引用ではなく、画像で対応付けた転記として原本に注記しています。説明上の患者例を業務データに複写しません。

{#each rows}
### {id} {title}

出典: [{source}](../catalog/fragments/{source}.yaml) — {location}

抜粋: {excerpt}

解釈: {interpretation}

比較する仕様（採用ではない）:{#each relatedSpecifications} [{id}](../catalog/specifications/{id}.yaml){/each}

将来案の目録:{#each proposalGroup} [{id}](../catalog/specifications/{id}.yaml){/each}

次の確認: {nextAction}
{/each}

## 比較先の現在の判定

参照は採用・充足の根拠ではありません。この表は判定のある末端仕様だけを表示し、入力項目の親仕様SPEC-R19への比較参照は上の個票に保持します。過去の利用実績や参加者の意見から現在の未実施・未評価を変更しません。

| 監査項目 | 比較する仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each comparisons}
| [{context}](../catalog/report-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}

## 測定条件の詳細

{#each measurements}
### {id} {metric}

原値: {value}{unit} — {statistic}

対象: {population}

期間: {period}

出所: {dataSource}

限定・未記載: {limitations}
{/each}
