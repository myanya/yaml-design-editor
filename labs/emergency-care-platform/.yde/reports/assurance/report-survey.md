# 報告書のアンケート照合

YAML原本とYDEのビューから生成しています。直接編集しません。

PDF31〜42ページの代表者29行・個別アンケート14系列・自由回答6欄（計49記録）と掲載76値を照合しました。[WP-20-16](../planning/work-packages/WP-20-16.yaml)・[DEC-39](../assurance/decisions/DEC-39.yaml)から範囲を辿れます。

代表者の回答概要は複数機関の同様の回答を一部修正して統合した記載です。機関別の生回答ではありません。「なし」は質問・回答欄の記載で、業務の不存在や回答0件を示しません。観察と要望が混在する回答は、要望部分を未採用案としても記録します。

34ページのa〜dは複数回答で、4+0+3+1の合計8は回答機関数ではありません。38〜41ページの各図の合計は消防208・医療機関59ですが、これは掲載値からの派生値です。対象者数・質問別の公表母数・回収率・欠測条件を補完しません。Q1の医療機関側には「2週間程度」の区分がなく、0件のデータを追加していません。実感を実測の時間短縮や現在の仕様充足に読み替えません。

報告書全49ページの初回照合は終了しました。[仕様書案の初回照合](draft-audit.md)も完了し、資料間の判断と3目標全体の受入を継続しています。新規末端仕様・採用対応・既存判定の変更はありません。

## 質問別の掲載値合計

| 質問 | 役割 | 形式 | 掲載値合計（派生） | 公表母数 |
|---|---|---|---:|---|
{#each totals}
| [{id}](../catalog/survey-questions/{id}.yaml) | {role} | {mode} | {total} | {base} |
{/each}

## 掲載76値

| 値 | 質問 | 役割 | 区分 | 原値 | 原単位 |
|---|---|---|---|---:|---|
{#each values}
| [{id}](../catalog/survey-values/{id}.yaml) | [{question}](../catalog/survey-questions/{question}.yaml) | {role} | {option} | {count} | {unit} |
{/each}

## 質問・回答と条件

{#each questions}
### {id} — {business}

PDF {page}ページ・{surveyType}・{role}・{nature}・{mode}。[出典監査](../catalog/report-audit/{audit}.yaml)

質問: {question}

回答概要: {answer}

条件・限定: {limitations}
{/each}

## 比較先の現在の判定

| 質問 | 仕様 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|
{#each comparisons}
| [{question}](../catalog/survey-questions/{question}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}

## 出典と処置の全項目

{#each audits}
### {id} — PDF {page}ページ

位置: {part} / 種類: {kind}

転記: {excerpt}

処置: {interpretation}
{/each}
