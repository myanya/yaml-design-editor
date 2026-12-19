# 機能条件の取り込み点検

YAML原本とYDEのビューから生成しています。直接編集しません。
別紙1の55機能行の「機能概要」「備考」を、全6ページの本文・描画と照合した初回点検です。条件は原文の逐語転記ではなく要約です。原文・PDFページは各行の出典へ辿って確認します。
末端仕様への対応は仕様の充足・実装済みを意味しません。備考の実証中変更、将来案、背景説明を区別し、資料箇所に追記したDEC等の作業メモを原文の条件に数えません。
役割列・画面ID・L3説明・機能IDのない業務行は[列の監査](business-context-audit.md)へ転記しています。55説明は初回照合済みで54行を対応・1行を解釈待ちとしています。報告書を含む全87ページの取り込み監査は残っています。[DEC-22](../assurance/decisions/DEC-22.yaml)に範囲と残作業を記録しています。件数は全体完成率ではありません。

## 次に処理する条件

この節に行がなければ、現在抽出した条件の分解・照合待ちは0件です。全資料の取り込み監査や、各仕様の実現・受入とは別です。


## 条件と仕様の判定

1行は原条件と末端仕様の組です。同じ仕様への複数の対応を、仕様数や充足率の分母に重ねて数えません。

| 原条件 | 末端仕様 | 評価 | 判定 | 実行状態 | 差異 |
|---|---|---|---|---|---|
| [FC-1-1-2-13-04](../catalog/function-conditions/FC-1-1-2-13-04.yaml) | [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) | [AS-R01](../assurance/assessments/AS-R01.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-13-03](../catalog/function-conditions/FC-1-1-2-13-03.yaml) | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | [AS-R02](../assurance/assessments/AS-R02.yaml) | 充足 | 実行済み | [GAP-08](../assurance/gaps/GAP-08.yaml) |
| [FC-1-2-6-1-02](../catalog/function-conditions/FC-1-2-6-1-02.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | 実行済み | |
| [FC-1-2-7-1-02](../catalog/function-conditions/FC-1-2-7-1-02.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | 実行済み | |
| [FC-1-2-9-1-01](../catalog/function-conditions/FC-1-2-9-1-01.yaml) | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | [AS-R05](../assurance/assessments/AS-R05.yaml) | 充足 | 実行済み | |
| [FC-1-2-9-1-03](../catalog/function-conditions/FC-1-2-9-1-03.yaml) | [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) | [AS-R06](../assurance/assessments/AS-R06.yaml) | 充足 | 実行済み | |
| [FC-1-3-1-1-02](../catalog/function-conditions/FC-1-3-1-1-02.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) |
| [FC-1-3-1-1-03](../catalog/function-conditions/FC-1-3-1-1-03.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | 実行済み | |
| [FC-1-3-3-1-03](../catalog/function-conditions/FC-1-3-3-1-03.yaml) | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | [AS-R10](../assurance/assessments/AS-R10.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-14-01](../catalog/function-conditions/FC-1-1-2-14-01.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | [AS-R100](../assurance/assessments/AS-R100.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-15-01](../catalog/function-conditions/FC-1-1-2-15-01.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | [AS-R100](../assurance/assessments/AS-R100.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-16-01](../catalog/function-conditions/FC-1-1-2-16-01.yaml) | [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) | [AS-R101](../assurance/assessments/AS-R101.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-17-01](../catalog/function-conditions/FC-1-1-2-17-01.yaml) | [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) | [AS-R102](../assurance/assessments/AS-R102.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-4-01](../catalog/function-conditions/FC-1-2-5-4-01.yaml) | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-4-03](../catalog/function-conditions/FC-1-2-5-4-03.yaml) | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-5-01](../catalog/function-conditions/FC-1-2-5-5-01.yaml) | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-5-03](../catalog/function-conditions/FC-1-2-5-5-03.yaml) | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-4-02](../catalog/function-conditions/FC-1-2-5-4-02.yaml) | [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) | [AS-R106](../assurance/assessments/AS-R106.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-5-02](../catalog/function-conditions/FC-1-2-5-5-02.yaml) | [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) | [AS-R106](../assurance/assessments/AS-R106.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-6-01](../catalog/function-conditions/FC-1-2-5-6-01.yaml) | [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) | [AS-R107](../assurance/assessments/AS-R107.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-7-01](../catalog/function-conditions/FC-1-2-5-7-01.yaml) | [SPEC-R108](../catalog/specifications/SPEC-R108.yaml) | [AS-R108](../assurance/assessments/AS-R108.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-7-02](../catalog/function-conditions/FC-1-2-5-7-02.yaml) | [SPEC-R108](../catalog/specifications/SPEC-R108.yaml) | [AS-R108](../assurance/assessments/AS-R108.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-1-01](../catalog/function-conditions/FC-1-2-5-1-01.yaml) | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | [AS-R109](../assurance/assessments/AS-R109.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml) |
| [FC-1-2-5-1-02](../catalog/function-conditions/FC-1-2-5-1-02.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | [AS-R110](../assurance/assessments/AS-R110.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-1-05](../catalog/function-conditions/FC-1-2-5-1-05.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | [AS-R110](../assurance/assessments/AS-R110.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-1-04](../catalog/function-conditions/FC-1-2-5-1-04.yaml) | [SPEC-R111](../catalog/specifications/SPEC-R111.yaml) | [AS-R111](../assurance/assessments/AS-R111.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-2-01](../catalog/function-conditions/FC-1-2-5-2-01.yaml) | [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) | [AS-R112](../assurance/assessments/AS-R112.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-2-02](../catalog/function-conditions/FC-1-2-5-2-02.yaml) | [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) | [AS-R113](../assurance/assessments/AS-R113.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-2-04](../catalog/function-conditions/FC-1-2-5-2-04.yaml) | [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) | [AS-R113](../assurance/assessments/AS-R113.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-3-01](../catalog/function-conditions/FC-1-2-5-3-01.yaml) | [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) | [AS-R114](../assurance/assessments/AS-R114.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-3-02](../catalog/function-conditions/FC-1-2-5-3-02.yaml) | [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) | [AS-R115](../assurance/assessments/AS-R115.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-3-04](../catalog/function-conditions/FC-1-2-5-3-04.yaml) | [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) | [AS-R115](../assurance/assessments/AS-R115.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-1-03](../catalog/function-conditions/FC-1-2-5-1-03.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | [AS-R116](../assurance/assessments/AS-R116.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-2-03](../catalog/function-conditions/FC-1-2-5-2-03.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | [AS-R116](../assurance/assessments/AS-R116.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-3-03](../catalog/function-conditions/FC-1-2-5-3-03.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | [AS-R116](../assurance/assessments/AS-R116.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-8-01](../catalog/function-conditions/FC-1-2-5-8-01.yaml) | [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) | [AS-R117](../assurance/assessments/AS-R117.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-5-9-01](../catalog/function-conditions/FC-1-2-5-9-01.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | [AS-R119](../assurance/assessments/AS-R119.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-3-1-03](../catalog/function-conditions/FC-1-1-3-1-03.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | 実行済み | |
| [FC-1-2-8-1-03](../catalog/function-conditions/FC-1-2-8-1-03.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | 実行済み | |
| [FC-1-3-2-1-03](../catalog/function-conditions/FC-1-3-2-1-03.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | 実行済み | |
| [FC-1-3-4-1-03](../catalog/function-conditions/FC-1-3-4-1-03.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | 実行済み | |
| [FC-1-2-5-9-02](../catalog/function-conditions/FC-1-2-5-9-02.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | [AS-R120](../assurance/assessments/AS-R120.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-6-1-01](../catalog/function-conditions/FC-1-2-6-1-01.yaml) | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | [AS-R121](../assurance/assessments/AS-R121.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-7-1-01](../catalog/function-conditions/FC-1-2-7-1-01.yaml) | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | [AS-R121](../assurance/assessments/AS-R121.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-6-1-03](../catalog/function-conditions/FC-1-2-6-1-03.yaml) | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | [AS-R122](../assurance/assessments/AS-R122.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-7-1-03](../catalog/function-conditions/FC-1-2-7-1-03.yaml) | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | [AS-R122](../assurance/assessments/AS-R122.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-9-1-02](../catalog/function-conditions/FC-1-2-9-1-02.yaml) | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | [AS-R122](../assurance/assessments/AS-R122.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-1-1-01](../catalog/function-conditions/FC-1-3-1-1-01.yaml) | [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) | [AS-R123](../assurance/assessments/AS-R123.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-1-1-02](../catalog/function-conditions/FC-1-3-1-1-02.yaml) | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | [AS-R124](../assurance/assessments/AS-R124.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-1-1-04](../catalog/function-conditions/FC-1-3-1-1-04.yaml) | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | [AS-R124](../assurance/assessments/AS-R124.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-3-1-01](../catalog/function-conditions/FC-1-3-3-1-01.yaml) | [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) | [AS-R125](../assurance/assessments/AS-R125.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-3-1-04](../catalog/function-conditions/FC-1-3-3-1-04.yaml) | [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) | [AS-R126](../assurance/assessments/AS-R126.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-4-1-02](../catalog/function-conditions/FC-1-2-4-1-02.yaml) | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | [AS-R128](../assurance/assessments/AS-R128.yaml) | 未充足 | 未実行 | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-4-2-01](../catalog/function-conditions/FC-1-2-4-2-01.yaml) | [SPEC-R129](../catalog/specifications/SPEC-R129.yaml) | [AS-R129](../assurance/assessments/AS-R129.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml) |
| [FC-1-1-3-1-01](../catalog/function-conditions/FC-1-1-3-1-01.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | 実行済み | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-2-8-1-01](../catalog/function-conditions/FC-1-2-8-1-01.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | 実行済み | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-3-2-1-01](../catalog/function-conditions/FC-1-3-2-1-01.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | 実行済み | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-3-4-1-01](../catalog/function-conditions/FC-1-3-4-1-01.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | 実行済み | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-2-4-2-02](../catalog/function-conditions/FC-1-2-4-2-02.yaml) | [SPEC-R130](../catalog/specifications/SPEC-R130.yaml) | [AS-R130](../assurance/assessments/AS-R130.yaml) | 未充足 | 未実行 | [GAP-11](../assurance/gaps/GAP-11.yaml) |
| [FC-2-4-1-1-01](../catalog/function-conditions/FC-2-4-1-1-01.yaml) | [SPEC-R131](../catalog/specifications/SPEC-R131.yaml) | [AS-R131](../assurance/assessments/AS-R131.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-20](../assurance/gaps/GAP-20.yaml) |
| [FC-2-4-2-1-01](../catalog/function-conditions/FC-2-4-2-1-01.yaml) | [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) | [AS-R132](../assurance/assessments/AS-R132.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-2-4-2-2-01](../catalog/function-conditions/FC-2-4-2-2-01.yaml) | [SPEC-R133](../catalog/specifications/SPEC-R133.yaml) | [AS-R133](../assurance/assessments/AS-R133.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-1-1-01](../catalog/function-conditions/FC-1-1-1-1-01.yaml) | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | [AS-R136](../assurance/assessments/AS-R136.yaml) | 未充足 | 未実行 | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-1-03](../catalog/function-conditions/FC-1-1-2-1-03.yaml) | [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | [AS-R137](../assurance/assessments/AS-R137.yaml) | 未充足 | 未実行 | [GAP-10](../assurance/gaps/GAP-10.yaml) |
| [FC-1-1-2-4-01](../catalog/function-conditions/FC-1-1-2-4-01.yaml) | [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | [AS-R138](../assurance/assessments/AS-R138.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) |
| [FC-1-1-2-5-02](../catalog/function-conditions/FC-1-1-2-5-02.yaml) | [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) | [AS-R139](../assurance/assessments/AS-R139.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-1-2-01](../catalog/function-conditions/FC-1-3-1-2-01.yaml) | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-8-01](../catalog/function-conditions/FC-1-1-2-8-01.yaml) | [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) | [AS-R140](../assurance/assessments/AS-R140.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) |
| [FC-1-1-2-9-02](../catalog/function-conditions/FC-1-1-2-9-02.yaml) | [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) | [AS-R141](../assurance/assessments/AS-R141.yaml) | 未充足 | 未実行 | [GAP-05](../assurance/gaps/GAP-05.yaml) |
| [FC-1-1-3-1-02](../catalog/function-conditions/FC-1-1-3-1-02.yaml) | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | [AS-R142](../assurance/assessments/AS-R142.yaml) | 未充足 | 未実行 | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-2-8-1-02](../catalog/function-conditions/FC-1-2-8-1-02.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | 未実行 | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-3-1-2-02](../catalog/function-conditions/FC-1-3-1-2-02.yaml) | [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) | [AS-R144](../assurance/assessments/AS-R144.yaml) | 未充足 | 未実行 | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-3-2-1-02](../catalog/function-conditions/FC-1-3-2-1-02.yaml) | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | [AS-R145](../assurance/assessments/AS-R145.yaml) | 未充足 | 未実行 | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-3-3-2-01](../catalog/function-conditions/FC-1-3-3-2-01.yaml) | [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | [AS-R146](../assurance/assessments/AS-R146.yaml) | 保留 | 未実行 | [GAP-23](../assurance/gaps/GAP-23.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml) |
| [FC-1-3-4-1-02](../catalog/function-conditions/FC-1-3-4-1-02.yaml) | [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) | [AS-R147](../assurance/assessments/AS-R147.yaml) | 未充足 | 未実行 | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-2-5-10-01](../catalog/function-conditions/FC-1-2-5-10-01.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | [AS-R15](../assurance/assessments/AS-R15.yaml) | 部分充足 | 実行済み | [GAP-04](../assurance/gaps/GAP-04.yaml) |
| [FC-1-1-2-18-01](../catalog/function-conditions/FC-1-1-2-18-01.yaml) | [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | [AS-R16](../assurance/assessments/AS-R16.yaml) | 部分充足 | 実行済み | [GAP-04](../assurance/gaps/GAP-04.yaml) |
| [FC-1-1-2-9-01](../catalog/function-conditions/FC-1-1-2-9-01.yaml) | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | [AS-R17](../assurance/assessments/AS-R17.yaml) | 部分充足 | 実行済み | [GAP-05](../assurance/gaps/GAP-05.yaml) |
| [FC-1-1-2-13-02](../catalog/function-conditions/FC-1-1-2-13-02.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | [AS-R18](../assurance/assessments/AS-R18.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-13-05](../catalog/function-conditions/FC-1-1-2-13-05.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | [AS-R18](../assurance/assessments/AS-R18.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-3-1-04](../catalog/function-conditions/FC-1-1-3-1-04.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | [AS-R18](../assurance/assessments/AS-R18.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-3-1-04](../catalog/function-conditions/FC-1-2-3-1-04.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | [AS-R18](../assurance/assessments/AS-R18.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-6-2-04](../catalog/function-conditions/FC-1-2-6-2-04.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | [AS-R18](../assurance/assessments/AS-R18.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-4-1-01](../catalog/function-conditions/FC-1-2-4-1-01.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | 未実行 | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml) |
| [FC-1-1-2-5-01](../catalog/function-conditions/FC-1-1-2-5-01.yaml) | [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) | [AS-R22](../assurance/assessments/AS-R22.yaml) | 充足 | 実行済み | [GAP-08](../assurance/gaps/GAP-08.yaml) |
| [FC-1-3-3-1-02](../catalog/function-conditions/FC-1-3-3-1-02.yaml) | [SPEC-R26](../catalog/specifications/SPEC-R26.yaml) | [AS-R26](../assurance/assessments/AS-R26.yaml) | 保留 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-2-3-1-01](../catalog/function-conditions/FC-1-2-3-1-01.yaml) | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | [AS-R27](../assurance/assessments/AS-R27.yaml) | 充足 | 実行済み | [GAP-08](../assurance/gaps/GAP-08.yaml) |
| [FC-1-2-3-1-03](../catalog/function-conditions/FC-1-2-3-1-03.yaml) | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | [AS-R28](../assurance/assessments/AS-R28.yaml) | 充足 | 実行済み | |
| [FC-1-2-3-1-04](../catalog/function-conditions/FC-1-2-3-1-04.yaml) | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | [AS-R28](../assurance/assessments/AS-R28.yaml) | 充足 | 実行済み | |
| [FC-1-2-3-1-02](../catalog/function-conditions/FC-1-2-3-1-02.yaml) | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | [AS-R29](../assurance/assessments/AS-R29.yaml) | 未充足 | 未実行 | [GAP-02](../assurance/gaps/GAP-02.yaml) |
| [FC-1-2-6-2-01](../catalog/function-conditions/FC-1-2-6-2-01.yaml) | [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) | [AS-R30](../assurance/assessments/AS-R30.yaml) | 充足 | 実行済み | |
| [FC-1-2-6-2-03](../catalog/function-conditions/FC-1-2-6-2-03.yaml) | [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) | [AS-R31](../assurance/assessments/AS-R31.yaml) | 充足 | 実行済み | |
| [FC-1-2-6-2-04](../catalog/function-conditions/FC-1-2-6-2-04.yaml) | [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) | [AS-R31](../assurance/assessments/AS-R31.yaml) | 充足 | 実行済み | |
| [FC-1-2-6-2-02](../catalog/function-conditions/FC-1-2-6-2-02.yaml) | [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | [AS-R32](../assurance/assessments/AS-R32.yaml) | 未充足 | 未実行 | [GAP-02](../assurance/gaps/GAP-02.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | [AS-R33](../assurance/assessments/AS-R33.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-2-01](../catalog/function-conditions/FC-1-1-2-2-01.yaml) | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | [AS-R33](../assurance/assessments/AS-R33.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | [AS-R34](../assurance/assessments/AS-R34.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-2-02](../catalog/function-conditions/FC-1-1-2-2-02.yaml) | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | [AS-R34](../assurance/assessments/AS-R34.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) | [AS-R35](../assurance/assessments/AS-R35.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-2-06](../catalog/function-conditions/FC-1-1-2-2-06.yaml) | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) | [AS-R35](../assurance/assessments/AS-R35.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | [AS-R36](../assurance/assessments/AS-R36.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-2-05](../catalog/function-conditions/FC-1-1-2-2-05.yaml) | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | [AS-R36](../assurance/assessments/AS-R36.yaml) | 部分充足 | 実行済み | [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-2-04](../catalog/function-conditions/FC-1-1-2-2-04.yaml) | [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) | [AS-R37](../assurance/assessments/AS-R37.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-2-03](../catalog/function-conditions/FC-1-1-2-2-03.yaml) | [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) | [AS-R38](../assurance/assessments/AS-R38.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-6-02](../catalog/function-conditions/FC-1-1-2-6-02.yaml) | [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) | [AS-R39](../assurance/assessments/AS-R39.yaml) | 充足 | 実行済み | |
| [FC-1-1-2-1-01](../catalog/function-conditions/FC-1-1-2-1-01.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | 実行済み | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) [GAP-06](../assurance/gaps/GAP-06.yaml) |
| [FC-1-1-2-1-02](../catalog/function-conditions/FC-1-1-2-1-02.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | 実行済み | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) [GAP-06](../assurance/gaps/GAP-06.yaml) |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | 実行済み | [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) [GAP-06](../assurance/gaps/GAP-06.yaml) |
| [FC-2-3-1-1-01](../catalog/function-conditions/FC-2-3-1-1-01.yaml) | [SPEC-R41](../catalog/specifications/SPEC-R41.yaml) | [AS-R41](../assurance/assessments/AS-R41.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) |
| [FC-2-3-2-1-01](../catalog/function-conditions/FC-2-3-2-1-01.yaml) | [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) | [AS-R42](../assurance/assessments/AS-R42.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) |
| [FC-2-3-3-1-01](../catalog/function-conditions/FC-2-3-3-1-01.yaml) | [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) | [AS-R43](../assurance/assessments/AS-R43.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) |
| [FC-2-3-4-1-01](../catalog/function-conditions/FC-2-3-4-1-01.yaml) | [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) | [AS-R44](../assurance/assessments/AS-R44.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) |
| [FC-2-1-1-1-01](../catalog/function-conditions/FC-2-1-1-1-01.yaml) | [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | [AS-R45](../assurance/assessments/AS-R45.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) |
| [FC-2-1-2-1-01](../catalog/function-conditions/FC-2-1-2-1-01.yaml) | [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | [AS-R45](../assurance/assessments/AS-R45.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | [AS-R46](../assurance/assessments/AS-R46.yaml) | 部分充足 | 実行済み | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-6-01](../catalog/function-conditions/FC-1-1-2-6-01.yaml) | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | [AS-R46](../assurance/assessments/AS-R46.yaml) | 部分充足 | 実行済み | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-2-1-1-1-02](../catalog/function-conditions/FC-2-1-1-1-02.yaml) | [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) | [AS-R47](../assurance/assessments/AS-R47.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml) |
| [FC-2-1-2-1-02](../catalog/function-conditions/FC-2-1-2-1-02.yaml) | [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) | [AS-R48](../assurance/assessments/AS-R48.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml) |
| [FC-2-2-1-1-01](../catalog/function-conditions/FC-2-2-1-1-01.yaml) | [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) | [AS-R49](../assurance/assessments/AS-R49.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) |
| [FC-2-2-1-1-02](../catalog/function-conditions/FC-2-2-1-1-02.yaml) | [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) | [AS-R49](../assurance/assessments/AS-R49.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) |
| [FC-2-2-2-1-01](../catalog/function-conditions/FC-2-2-2-1-01.yaml) | [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) | [AS-R50](../assurance/assessments/AS-R50.yaml) | 部分充足 | 実行済み | [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) |
| [FC-1-1-2-3-05](../catalog/function-conditions/FC-1-1-2-3-05.yaml) | [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) | [AS-R51](../assurance/assessments/AS-R51.yaml) | 部分充足 | 実行済み | [GAP-04](../assurance/gaps/GAP-04.yaml) |
| [FC-1-1-2-3-01](../catalog/function-conditions/FC-1-1-2-3-01.yaml) | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | [AS-R93](../assurance/assessments/AS-R93.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-3-02](../catalog/function-conditions/FC-1-1-2-3-02.yaml) | [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | [AS-R94](../assurance/assessments/AS-R94.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-3-03](../catalog/function-conditions/FC-1-1-2-3-03.yaml) | [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) | [AS-R95](../assurance/assessments/AS-R95.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | [AS-R96](../assurance/assessments/AS-R96.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-3-04](../catalog/function-conditions/FC-1-1-2-3-04.yaml) | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | [AS-R96](../assurance/assessments/AS-R96.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-10-01](../catalog/function-conditions/FC-1-1-2-10-01.yaml) | [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | [AS-R97](../assurance/assessments/AS-R97.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-7-01](../catalog/function-conditions/FC-1-1-2-7-01.yaml) | [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | [AS-R97](../assurance/assessments/AS-R97.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-11-01](../catalog/function-conditions/FC-1-1-2-11-01.yaml) | [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) | [AS-R98](../assurance/assessments/AS-R98.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-12-01](../catalog/function-conditions/FC-1-1-2-12-01.yaml) | [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) | [AS-R99](../assurance/assessments/AS-R99.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |
| [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) | [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) | [AS-R99](../assurance/assessments/AS-R99.yaml) | 未充足 | 未実行 | [GAP-03](../assurance/gaps/GAP-03.yaml) |

## 原機能行の照合範囲

| 機能行 | 原文・PDFページ | 本文 | 備考 |
|---|---|---|---|
| [FREV-1-1-1-1 機能 1-1-1-1](../catalog/function-reviews/FREV-1-1-1-1.yaml) | [FR-F-1-1-1-1](../catalog/fragments/FR-F-1-1-1-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-1 機能 1-1-2-1](../catalog/function-reviews/FREV-1-1-2-1.yaml) | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-1-2-10 機能 1-1-2-10](../catalog/function-reviews/FREV-1-1-2-10.yaml) | [FR-F-1-1-2-10](../catalog/fragments/FR-F-1-1-2-10.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-11 機能 1-1-2-11](../catalog/function-reviews/FREV-1-1-2-11.yaml) | [FR-F-1-1-2-11](../catalog/fragments/FR-F-1-1-2-11.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-12 機能 1-1-2-12](../catalog/function-reviews/FREV-1-1-2-12.yaml) | [FR-F-1-1-2-12](../catalog/fragments/FR-F-1-1-2-12.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-13 機能 1-1-2-13](../catalog/function-reviews/FREV-1-1-2-13.yaml) | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-1-2-14 機能 1-1-2-14](../catalog/function-reviews/FREV-1-1-2-14.yaml) | [FR-F-1-1-2-14](../catalog/fragments/FR-F-1-1-2-14.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-15 機能 1-1-2-15](../catalog/function-reviews/FREV-1-1-2-15.yaml) | [FR-F-1-1-2-15](../catalog/fragments/FR-F-1-1-2-15.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-16 機能 1-1-2-16](../catalog/function-reviews/FREV-1-1-2-16.yaml) | [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-17 機能 1-1-2-17](../catalog/function-reviews/FREV-1-1-2-17.yaml) | [FR-F-1-1-2-17](../catalog/fragments/FR-F-1-1-2-17.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-18 機能 1-1-2-18](../catalog/function-reviews/FREV-1-1-2-18.yaml) | [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-2 機能 1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-1-2-3 機能 1-1-2-3](../catalog/function-reviews/FREV-1-1-2-3.yaml) | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-4 機能 1-1-2-4](../catalog/function-reviews/FREV-1-1-2-4.yaml) | [FR-F-1-1-2-4](../catalog/fragments/FR-F-1-1-2-4.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-5 機能 1-1-2-5](../catalog/function-reviews/FREV-1-1-2-5.yaml) | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-1-2-6 機能 1-1-2-6](../catalog/function-reviews/FREV-1-1-2-6.yaml) | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-7 機能 1-1-2-7](../catalog/function-reviews/FREV-1-1-2-7.yaml) | [FR-F-1-1-2-7](../catalog/fragments/FR-F-1-1-2-7.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-8 機能 1-1-2-8](../catalog/function-reviews/FREV-1-1-2-8.yaml) | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-2-9 機能 1-1-2-9](../catalog/function-reviews/FREV-1-1-2-9.yaml) | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-1-3-1 機能 1-1-3-1](../catalog/function-reviews/FREV-1-1-3-1.yaml) | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-3-1 機能 1-2-3-1](../catalog/function-reviews/FREV-1-2-3-1.yaml) | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-4-1 機能 1-2-4-1](../catalog/function-reviews/FREV-1-2-4-1.yaml) | [FR-F-1-2-4-1](../catalog/fragments/FR-F-1-2-4-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-4-2 機能 1-2-4-2](../catalog/function-reviews/FREV-1-2-4-2.yaml) | [FR-F-1-2-4-2](../catalog/fragments/FR-F-1-2-4-2.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-5-1 機能 1-2-5-1](../catalog/function-reviews/FREV-1-2-5-1.yaml) | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-5-10 機能 1-2-5-10](../catalog/function-reviews/FREV-1-2-5-10.yaml) | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-5-2 機能 1-2-5-2](../catalog/function-reviews/FREV-1-2-5-2.yaml) | [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-5-3 機能 1-2-5-3](../catalog/function-reviews/FREV-1-2-5-3.yaml) | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-5-4 機能 1-2-5-4](../catalog/function-reviews/FREV-1-2-5-4.yaml) | [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-5-5 機能 1-2-5-5](../catalog/function-reviews/FREV-1-2-5-5.yaml) | [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-5-6 機能 1-2-5-6](../catalog/function-reviews/FREV-1-2-5-6.yaml) | [FR-F-1-2-5-6](../catalog/fragments/FR-F-1-2-5-6.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-5-7 機能 1-2-5-7](../catalog/function-reviews/FREV-1-2-5-7.yaml) | [FR-F-1-2-5-7](../catalog/fragments/FR-F-1-2-5-7.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-5-8 機能 1-2-5-8](../catalog/function-reviews/FREV-1-2-5-8.yaml) | [FR-F-1-2-5-8](../catalog/fragments/FR-F-1-2-5-8.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-5-9 機能 1-2-5-9](../catalog/function-reviews/FREV-1-2-5-9.yaml) | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-6-1 機能 1-2-6-1](../catalog/function-reviews/FREV-1-2-6-1.yaml) | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-6-2 機能 1-2-6-2](../catalog/function-reviews/FREV-1-2-6-2.yaml) | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-1-2-7-1 機能 1-2-7-1](../catalog/function-reviews/FREV-1-2-7-1.yaml) | [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-8-1 機能 1-2-8-1](../catalog/function-reviews/FREV-1-2-8-1.yaml) | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-2-9-1 機能 1-2-9-1](../catalog/function-reviews/FREV-1-2-9-1.yaml) | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-3-1-1 機能 1-3-1-1](../catalog/function-reviews/FREV-1-3-1-1.yaml) | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-3-1-2 機能 1-3-1-2](../catalog/function-reviews/FREV-1-3-1-2.yaml) | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-3-2-1 機能 1-3-2-1](../catalog/function-reviews/FREV-1-3-2-1.yaml) | [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-3-3-1 機能 1-3-3-1](../catalog/function-reviews/FREV-1-3-3-1.yaml) | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-3-3-2 機能 1-3-3-2](../catalog/function-reviews/FREV-1-3-3-2.yaml) | [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) | 照合済み | 原文は記載なし |
| [FREV-1-3-4-1 機能 1-3-4-1](../catalog/function-reviews/FREV-1-3-4-1.yaml) | [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-1-1-1 機能 2-1-1-1](../catalog/function-reviews/FREV-2-1-1-1.yaml) | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-1-2-1 機能 2-1-2-1](../catalog/function-reviews/FREV-2-1-2-1.yaml) | [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-2-1-1 機能 2-2-1-1](../catalog/function-reviews/FREV-2-2-1-1.yaml) | [FR-F-2-2-1-1](../catalog/fragments/FR-F-2-2-1-1.yaml) | 照合済み | 記載あり・照合済み |
| [FREV-2-2-2-1 機能 2-2-2-1](../catalog/function-reviews/FREV-2-2-2-1.yaml) | [FR-F-2-2-2-1](../catalog/fragments/FR-F-2-2-2-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-3-1-1 機能 2-3-1-1](../catalog/function-reviews/FREV-2-3-1-1.yaml) | [FR-F-2-3-1-1](../catalog/fragments/FR-F-2-3-1-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-3-2-1 機能 2-3-2-1](../catalog/function-reviews/FREV-2-3-2-1.yaml) | [FR-F-2-3-2-1](../catalog/fragments/FR-F-2-3-2-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-3-3-1 機能 2-3-3-1](../catalog/function-reviews/FREV-2-3-3-1.yaml) | [FR-F-2-3-3-1](../catalog/fragments/FR-F-2-3-3-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-3-4-1 機能 2-3-4-1](../catalog/function-reviews/FREV-2-3-4-1.yaml) | [FR-F-2-3-4-1](../catalog/fragments/FR-F-2-3-4-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-4-1-1 機能 2-4-1-1](../catalog/function-reviews/FREV-2-4-1-1.yaml) | [FR-F-2-4-1-1](../catalog/fragments/FR-F-2-4-1-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-4-2-1 機能 2-4-2-1](../catalog/function-reviews/FREV-2-4-2-1.yaml) | [FR-F-2-4-2-1](../catalog/fragments/FR-F-2-4-2-1.yaml) | 照合済み | 原文は記載なし |
| [FREV-2-4-2-2 機能 2-4-2-2](../catalog/function-reviews/FREV-2-4-2-2.yaml) | [FR-F-2-4-2-2](../catalog/fragments/FR-F-2-4-2-2.yaml) | 照合済み | 原文は記載なし |

## 条件ごとの処置

### FC-1-1-1-1-01 救急隊の患者情報登録Webフォームをログイン不要で表示する

原本: [FC-1-1-1-1-01](../catalog/function-conditions/FC-1-1-1-1-01.yaml) ／ 機能行: [FREV-1-1-1-1](../catalog/function-reviews/FREV-1-1-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R136](../catalog/specifications/SPEC-R136.yaml)

理由: SPEC-R136の受入条件へ分解し、AS-R136の判定とREVIEW-136の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。入口のログイン不要だけを表す。患者情報全体の匿名公開を認める要求ではない。フォームの配布URL・公開範囲と医療機関認証の境界は別途設計する。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-1-01 QRに埋め込む消防本部/署と車両番号をプリセットし、変更不可にする（名称変更あり）

原本: [FC-1-1-2-1-01](../catalog/function-conditions/FC-1-1-2-1-01.yaml) ／ 機能行: [FREV-1-1-2-1](../catalog/function-reviews/FREV-1-1-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-1-02 消防本部/消防署を救急隊へ変更する

原本: [FC-1-1-2-1-02](../catalog/function-conditions/FC-1-1-2-1-02.yaml) ／ 機能行: [FREV-1-1-2-1](../catalog/function-reviews/FREV-1-1-2-1.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-1-03 車両番号に対応するQRコードを印刷した紙を車両に配置する

原本: [FC-1-1-2-1-03](../catalog/function-conditions/FC-1-1-2-1-03.yaml) ／ 機能行: [FREV-1-1-2-1](../catalog/function-reviews/FREV-1-1-2-1.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)

理由: SPEC-R137の受入条件へ分解し、AS-R137の判定とREVIEW-137の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。別紙1の備考に記載された運用方針。紙の作成・配置をQRレコードの保存と区別する。配布担当・交換頻度・撤去手順は原資料では未指定であり受入前に合意する。消防本部/署から救急隊への2025-02-16変更はSPEC-R40のまま保持する。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-1-04 当初は隊と車両が多対多と想定したが実証では車両ごとに隊が決まっていた

原本: [FC-1-1-2-1-04](../catalog/function-conditions/FC-1-1-2-1-04.yaml) ／ 機能行: [FREV-1-1-2-1](../catalog/function-reviews/FREV-1-1-2-1.yaml) ／ 欄: 備考 ／ 処置: 背景・経緯として保持

末端仕様:

理由: 名称変更の背景として保持する。全国の運用やYDEの恒久的な一対一制約を規定したとは扱わない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-10-01 入力内容確認画面に入力した患者情報を表示する

原本: [FC-1-1-2-10-01](../catalog/function-conditions/FC-1-1-2-10-01.yaml) ／ 機能行: [FREV-1-1-2-10](../catalog/function-reviews/FREV-1-1-2-10.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R97](../catalog/specifications/SPEC-R97.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-11-01 前へボタンで入力画面へ戻り入力済み情報を保持する

原本: [FC-1-1-2-11-01](../catalog/function-conditions/FC-1-1-2-11-01.yaml) ／ 機能行: [FREV-1-1-2-11](../catalog/function-reviews/FREV-1-1-2-11.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R98](../catalog/specifications/SPEC-R98.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-12-01 登録ボタンで処理後に登録完了画面へ進む

原本: [FC-1-1-2-12-01](../catalog/function-conditions/FC-1-1-2-12-01.yaml) ／ 機能行: [FREV-1-1-2-12](../catalog/function-reviews/FREV-1-1-2-12.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R99](../catalog/specifications/SPEC-R99.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-13-01 入力情報をもとに患者情報レコードを登録する

原本: [FC-1-1-2-13-01](../catalog/function-conditions/FC-1-1-2-13-01.yaml) ／ 機能行: [FREV-1-1-2-13](../catalog/function-reviews/FREV-1-1-2-13.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) [SPEC-R99](../catalog/specifications/SPEC-R99.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-13-02 生年月日から年代を算出する（年齢への変更あり）

原本: [FC-1-1-2-13-02](../catalog/function-conditions/FC-1-1-2-13-02.yaml) ／ 機能行: [FREV-1-1-2-13](../catalog/function-reviews/FREV-1-1-2-13.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R18](../catalog/specifications/SPEC-R18.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-13-03 搬送先調整中を初期状態とする

原本: [FC-1-1-2-13-03](../catalog/function-conditions/FC-1-1-2-13-03.yaml) ／ 機能行: [FREV-1-1-2-13](../catalog/function-reviews/FREV-1-1-2-13.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R02](../catalog/specifications/SPEC-R02.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-13-04 患者番号を自動採番する

原本: [FC-1-1-2-13-04](../catalog/function-conditions/FC-1-1-2-13-04.yaml) ／ 機能行: [FREV-1-1-2-13](../catalog/function-reviews/FREV-1-1-2-13.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R01](../catalog/specifications/SPEC-R01.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-13-05 年代を年齢へ変更する

原本: [FC-1-1-2-13-05](../catalog/function-conditions/FC-1-1-2-13-05.yaml) ／ 機能行: [FREV-1-1-2-13](../catalog/function-reviews/FREV-1-1-2-13.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R18](../catalog/specifications/SPEC-R18.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-14-01 登録完了画面で登録した情報を表示する

原本: [FC-1-1-2-14-01](../catalog/function-conditions/FC-1-1-2-14-01.yaml) ／ 機能行: [FREV-1-1-2-14](../catalog/function-reviews/FREV-1-1-2-14.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R100](../catalog/specifications/SPEC-R100.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-15-01 登録完了画面で自動採番した患者番号を表示する

原本: [FC-1-1-2-15-01](../catalog/function-conditions/FC-1-1-2-15-01.yaml) ／ 機能行: [FREV-1-1-2-15](../catalog/function-reviews/FREV-1-1-2-15.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R100](../catalog/specifications/SPEC-R100.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-16-01 登録完了画面から通知先医療機関一覧へのリンクを提供する

原本: [FC-1-1-2-16-01](../catalog/function-conditions/FC-1-1-2-16-01.yaml) ／ 機能行: [FREV-1-1-2-16](../catalog/function-reviews/FREV-1-1-2-16.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R101](../catalog/specifications/SPEC-R101.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-17-01 選択医療圏の通知先医療機関名を一覧表示する

原本: [FC-1-1-2-17-01](../catalog/function-conditions/FC-1-1-2-17-01.yaml) ／ 機能行: [FREV-1-1-2-17](../catalog/function-reviews/FREV-1-1-2-17.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R102](../catalog/specifications/SPEC-R102.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-18-01 最初の画像から10分経過後の次へ・登録で、遷移ボタンのない再起動要求画面を表示する

原本: [FC-1-1-2-18-01](../catalog/function-conditions/FC-1-1-2-18-01.yaml) ／ 機能行: [FREV-1-1-2-18](../catalog/function-reviews/FREV-1-1-2-18.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R16](../catalog/specifications/SPEC-R16.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-01 氏名はテキスト、生年月日は日付、主訴・既往歴等は長文で入力する

原本: [FC-1-1-2-2-01](../catalog/function-conditions/FC-1-1-2-2-01.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R33](../catalog/specifications/SPEC-R33.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-02 性別を単一選択する

原本: [FC-1-1-2-2-02](../catalog/function-conditions/FC-1-1-2-2-02.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R34](../catalog/specifications/SPEC-R34.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-03 和暦と西暦を選んで生年月日を入力する

原本: [FC-1-1-2-2-03](../catalog/function-conditions/FC-1-1-2-2-03.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R38](../catalog/specifications/SPEC-R38.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-04 バイタル入力は初期非表示で、表示とJCS/GCS方式を切り替える

原本: [FC-1-1-2-2-04](../catalog/function-conditions/FC-1-1-2-2-04.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R37](../catalog/specifications/SPEC-R37.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-05 JCSは単一選択、GCSはEVMの数値入力とする

原本: [FC-1-1-2-2-05](../catalog/function-conditions/FC-1-1-2-2-05.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R36](../catalog/specifications/SPEC-R36.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-06 呼吸・脈拍・収縮期/拡張期血圧・体温・SpO2を数値入力する

原本: [FC-1-1-2-2-06](../catalog/function-conditions/FC-1-1-2-2-06.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-07 Salesforceのスマートフォン日付ドラムロールの初期値は高齢者入力に手数を要した

原本: [FC-1-1-2-2-07](../catalog/function-conditions/FC-1-1-2-2-07.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 備考 ／ 処置: 背景・経緯として保持

末端仕様:

理由: 実証の製品制約・課題の記録。現在のYDE入力UIを同じ製品仕様とみなさない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-08 生年月日の初期表示のカスタマイズは見送り、将来は簡便な入力仕様を検討する

原本: [FC-1-1-2-2-08](../catalog/function-conditions/FC-1-1-2-2-08.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 備考 ／ 処置: 将来案として保持

末端仕様:

理由: 原資料の将来改善案。SPEC-R38の現行の和暦/西暦入力とは別に保持し、自動採用しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-2-09 将来のオンライン資格確認による4情報検索を考慮して、生年月日を登録する仕様を採った

原本: [FC-1-1-2-2-09](../catalog/function-conditions/FC-1-1-2-2-09.yaml) ／ 機能行: [FREV-1-1-2-2](../catalog/function-reviews/FREV-1-1-2-2.yaml) ／ 欄: 備考 ／ 処置: 背景・経緯として保持

末端仕様:

理由: 生年月日の採用理由。オンライン資格確認との接続を現行必須としない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-3-01 写真アプリから撮影済み画像を1枚又は複数選ぶ

原本: [FC-1-1-2-3-01](../catalog/function-conditions/FC-1-1-2-3-01.yaml) ／ 機能行: [FREV-1-1-2-3](../catalog/function-reviews/FREV-1-1-2-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R93](../catalog/specifications/SPEC-R93.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-3-02 カメラを起動して撮影した画像をアップロードする

原本: [FC-1-1-2-3-02](../catalog/function-conditions/FC-1-1-2-3-02.yaml) ／ 機能行: [FREV-1-1-2-3](../catalog/function-reviews/FREV-1-1-2-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R94](../catalog/specifications/SPEC-R94.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-3-03 アップロード候補をサムネイル表示する

原本: [FC-1-1-2-3-03](../catalog/function-conditions/FC-1-1-2-3-03.yaml) ／ 機能行: [FREV-1-1-2-3](../catalog/function-reviews/FREV-1-1-2-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R95](../catalog/specifications/SPEC-R95.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-3-04 候補から最終的に登録する画像を選ぶ

原本: [FC-1-1-2-3-04](../catalog/function-conditions/FC-1-1-2-3-04.yaml) ／ 機能行: [FREV-1-1-2-3](../catalog/function-reviews/FREV-1-1-2-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R96](../catalog/specifications/SPEC-R96.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-3-05 最初の画像アップロードから10分間を有効期間とし、経過後は非公開にする

原本: [FC-1-1-2-3-05](../catalog/function-conditions/FC-1-1-2-3-05.yaml) ／ 機能行: [FREV-1-1-2-3](../catalog/function-reviews/FREV-1-1-2-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R51](../catalog/specifications/SPEC-R51.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-4-01 SMS受信用電話番号を電話番号型・ハイフンなし・入力必須とする

原本: [FC-1-1-2-4-01](../catalog/function-conditions/FC-1-1-2-4-01.yaml) ／ 機能行: [FREV-1-1-2-4](../catalog/function-reviews/FREV-1-1-2-4.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R138](../catalog/specifications/SPEC-R138.yaml)

理由: SPEC-R138の受入条件へ分解し、AS-R138の判定とREVIEW-138の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。SPEC-R12の通知省略・SPEC-R22のマスタ照合と重複評価しないよう、ここでは入力欄の必須・形式を扱う。電話番号の桁数・国番号・空白、拒否と正規化の方式は未指定で、実証時設定等で確認する。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-5-01 通知先マスタにない番号を拒否し、特定文字列+は照合エラーを回避する

原本: [FC-1-1-2-5-01](../catalog/function-conditions/FC-1-1-2-5-01.yaml) ／ 機能行: [FREV-1-1-2-5](../catalog/function-reviews/FREV-1-1-2-5.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R22](../catalog/specifications/SPEC-R22.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-5-02 電話番号のマスタ不一致エラーを患者情報入力画面に表示する

原本: [FC-1-1-2-5-02](../catalog/function-conditions/FC-1-1-2-5-02.yaml) ／ 機能行: [FREV-1-1-2-5](../catalog/function-reviews/FREV-1-1-2-5.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R139](../catalog/specifications/SPEC-R139.yaml)

理由: SPEC-R139の受入条件へ分解し、AS-R139の判定とREVIEW-139の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。原文が指定するのは入力画面での表示。キー入力毎・フォーカス離脱時・次へ押下時のいずれかという発火タイミングは未指定である。登録操作の拒否だけを画面上の案内の実現としない。将来のレート制限案は現行条件へ混ぜない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-5-03 総当たりで番号を推測され得るが、実証では地域関係者だけにURLを周知した

原本: [FC-1-1-2-5-03](../catalog/function-conditions/FC-1-1-2-5-03.yaml) ／ 機能行: [FREV-1-1-2-5](../catalog/function-reviews/FREV-1-1-2-5.yaml) ／ 欄: 備考 ／ 処置: 背景・経緯として保持

末端仕様:

理由: 実証のリスク評価の背景。後続システムの安全性や認可済みであることの根拠にはしない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-5-04 広範な公開時には同一IP等による一定時間のゲスト操作制限を検討する

原本: [FC-1-1-2-5-04](../catalog/function-conditions/FC-1-1-2-5-04.yaml) ／ 機能行: [FREV-1-1-2-5](../catalog/function-reviews/FREV-1-1-2-5.yaml) ／ 欄: 備考 ／ 処置: 将来案として保持

末端仕様:

理由: 将来対策案として保持し、閾値・期間・IP制限を現行仕様に補完しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-5-05 災害時のNPO/NGO等は番号の事前登録・災害時の利用者登録・番号なしでSMSを受けない方法を検討する

原本: [FC-1-1-2-5-05](../catalog/function-conditions/FC-1-1-2-5-05.yaml) ／ 機能行: [FREV-1-1-2-5](../catalog/function-reviews/FREV-1-1-2-5.yaml) ／ 欄: 備考 ／ 処置: 将来案として保持

末端仕様:

理由: 相互に異なる将来の選択肢。現行の+例外を理由にすべて採用したとしない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-6-01 参加医療機関の属する二次医療圏から複数選択する

原本: [FC-1-1-2-6-01](../catalog/function-conditions/FC-1-1-2-6-01.yaml) ／ 機能行: [FREV-1-1-2-6](../catalog/function-reviews/FREV-1-1-2-6.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R46](../catalog/specifications/SPEC-R46.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-6-02 候補となる全二次医療圏を初期選択する

原本: [FC-1-1-2-6-02](../catalog/function-conditions/FC-1-1-2-6-02.yaml) ／ 機能行: [FREV-1-1-2-6](../catalog/function-reviews/FREV-1-1-2-6.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R39](../catalog/specifications/SPEC-R39.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-7-01 次へボタンで入力内容確認画面へ進む

原本: [FC-1-1-2-7-01](../catalog/function-conditions/FC-1-1-2-7-01.yaml) ／ 機能行: [FREV-1-1-2-7](../catalog/function-reviews/FREV-1-1-2-7.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R97](../catalog/specifications/SPEC-R97.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-8-01 無効な生年月日・3桁EVM不備・SMS番号未入力でエラーを表示し確認画面へ進めない

原本: [FC-1-1-2-8-01](../catalog/function-conditions/FC-1-1-2-8-01.yaml) ／ 機能行: [FREV-1-1-2-8](../catalog/function-reviews/FREV-1-1-2-8.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)

理由: SPEC-R140の受入条件へ分解し、AS-R140の判定とREVIEW-140の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。GCSの各桁の許容値はDEC-08/GAP-09の未指定を維持し、医療上の範囲を推測しない。数字3文字だけの検査をEVM全条件の充足としない。画像10分条件SPEC-R16、登録時の検査とは別に扱う。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-9-01 端末GPSから出動場所の目安を取得して記録する

原本: [FC-1-1-2-9-01](../catalog/function-conditions/FC-1-1-2-9-01.yaml) ／ 機能行: [FREV-1-1-2-9](../catalog/function-reviews/FREV-1-1-2-9.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R17](../catalog/specifications/SPEC-R17.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-2-9-02 入力画面から確認画面へ移るときに位置情報を取得する

原本: [FC-1-1-2-9-02](../catalog/function-conditions/FC-1-1-2-9-02.yaml) ／ 機能行: [FREV-1-1-2-9](../catalog/function-reviews/FREV-1-1-2-9.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R141](../catalog/specifications/SPEC-R141.yaml)

理由: SPEC-R141の受入条件へ分解し、AS-R141の判定とREVIEW-141の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。SPEC-R17を取得タイミングまで詳細化する。位置許可の拒否・取得失敗・再取得・戻って再度進む場合の扱いは資料未指定で、記録して後続設計で判断する。

残作業の担当: — ／ 次の確認: —
### FC-1-1-3-1-01 入力した番号へ登録を契機に救急隊向けSMSを送る

原本: [FC-1-1-3-1-01](../catalog/function-conditions/FC-1-1-3-1-01.yaml) ／ 機能行: [FREV-1-1-3-1](../catalog/function-reviews/FREV-1-1-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-3-1-02 登録通知へ患者番号・登録日時・通知先医療機関一覧リンク・年代/年齢・性別・主訴等を含める

原本: [FC-1-1-3-1-02](../catalog/function-conditions/FC-1-1-3-1-02.yaml) ／ 機能行: [FREV-1-1-3-1](../catalog/function-reviews/FREV-1-1-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R142](../catalog/specifications/SPEC-R142.yaml)

理由: SPEC-R142の受入条件へ分解し、AS-R142の判定とREVIEW-142の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。2025-02-16の備考に基づき、変更前の年代を年齢へ読み替える。医療機関宛のSPEC-R28、宛先・配信全体のSPEC-R13とは別の本文条件。生年月日等を追加の必須本文項目と推測しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-3-1-03 +の入力時は通知しない

原本: [FC-1-1-3-1-03](../catalog/function-conditions/FC-1-1-3-1-03.yaml) ／ 機能行: [FREV-1-1-3-1](../catalog/function-reviews/FREV-1-1-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R12](../catalog/specifications/SPEC-R12.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-1-3-1-04 登録通知の年代を年齢へ変更する

原本: [FC-1-1-3-1-04](../catalog/function-conditions/FC-1-1-3-1-04.yaml) ／ 機能行: [FREV-1-1-3-1](../catalog/function-reviews/FREV-1-1-3-1.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R18](../catalog/specifications/SPEC-R18.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-3-1-01 選択医療圏に属する医療機関の全登録番号を宛先にする

原本: [FC-1-2-3-1-01](../catalog/function-conditions/FC-1-2-3-1-01.yaml) ／ 機能行: [FREV-1-2-3-1](../catalog/function-reviews/FREV-1-2-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R27](../catalog/specifications/SPEC-R27.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-3-1-02 患者登録を契機に医療機関へSMSを送る

原本: [FC-1-2-3-1-02](../catalog/function-conditions/FC-1-2-3-1-02.yaml) ／ 機能行: [FREV-1-2-3-1](../catalog/function-reviews/FREV-1-2-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R29](../catalog/specifications/SPEC-R29.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-3-1-03 患者番号・登録日時・年代/年齢・性別・主訴等を通知本文に含める

原本: [FC-1-2-3-1-03](../catalog/function-conditions/FC-1-2-3-1-03.yaml) ／ 機能行: [FREV-1-2-3-1](../catalog/function-reviews/FREV-1-2-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R28](../catalog/specifications/SPEC-R28.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-3-1-04 通知本文の年代を年齢へ変更する

原本: [FC-1-2-3-1-04](../catalog/function-conditions/FC-1-2-3-1-04.yaml) ／ 機能行: [FREV-1-2-3-1](../catalog/function-reviews/FREV-1-2-3-1.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-4-1-01 ユーザー名・パスワードの知識認証と端末アプリの所有物認証でログインする

原本: [FC-1-2-4-1-01](../catalog/function-conditions/FC-1-2-4-1-01.yaml) ／ 機能行: [FREV-1-2-4-1](../catalog/function-reviews/FREV-1-2-4-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R21](../catalog/specifications/SPEC-R21.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-4-1-02 認証後に医療機関向けサイトへ入る

原本: [FC-1-2-4-1-02](../catalog/function-conditions/FC-1-2-4-1-02.yaml) ／ 機能行: [FREV-1-2-4-1](../catalog/function-reviews/FREV-1-2-4-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R128](../catalog/specifications/SPEC-R128.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-4-2-01 ログイン画面から利用者自身でパスワード変更へ進む

原本: [FC-1-2-4-2-01](../catalog/function-conditions/FC-1-2-4-2-01.yaml) ／ 機能行: [FREV-1-2-4-2](../catalog/function-reviews/FREV-1-2-4-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R129](../catalog/specifications/SPEC-R129.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-4-2-02 リセットメール受信と変更後パスワード入力を含める

原本: [FC-1-2-4-2-02](../catalog/function-conditions/FC-1-2-4-2-02.yaml) ／ 機能行: [FREV-1-2-4-2](../catalog/function-reviews/FREV-1-2-4-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R130](../catalog/specifications/SPEC-R130.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-1-01 ホーム/ナビゲーションから調整中患者の一覧を参照する

原本: [FC-1-2-5-1-01](../catalog/function-conditions/FC-1-2-5-1-01.yaml) ／ 機能行: [FREV-1-2-5-1](../catalog/function-reviews/FREV-1-2-5-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R109](../catalog/specifications/SPEC-R109.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-1-02 患者番号・登録日時・年代/年齢・性別・主訴等・消防本部/署/救急隊・自院の回答を表示する

原本: [FC-1-2-5-1-02](../catalog/function-conditions/FC-1-2-5-1-02.yaml) ／ 機能行: [FREV-1-2-5-1](../catalog/function-reviews/FREV-1-2-5-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R110](../catalog/specifications/SPEC-R110.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-1-03 患者番号押下で詳細へ進む

原本: [FC-1-2-5-1-03](../catalog/function-conditions/FC-1-2-5-1-03.yaml) ／ 機能行: [FREV-1-2-5-1](../catalog/function-reviews/FREV-1-2-5-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-1-04 画面を開いている間は定期的に自動リロードする

原本: [FC-1-2-5-1-04](../catalog/function-conditions/FC-1-2-5-1-04.yaml) ／ 機能行: [FREV-1-2-5-1](../catalog/function-reviews/FREV-1-2-5-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R111](../catalog/specifications/SPEC-R111.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-1-05 年代を年齢、消防本部/消防署を救急隊へ変更する

原本: [FC-1-2-5-1-05](../catalog/function-conditions/FC-1-2-5-1-05.yaml) ／ 機能行: [FREV-1-2-5-1](../catalog/function-reviews/FREV-1-2-5-1.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R110](../catalog/specifications/SPEC-R110.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-10-01 登録から48時間が経過した患者情報を医療機関ユーザーに非表示にする（論理削除）

原本: [FC-1-2-5-10-01](../catalog/function-conditions/FC-1-2-5-10-01.yaml) ／ 機能行: [FREV-1-2-5-10](../catalog/function-reviews/FREV-1-2-5-10.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R15](../catalog/specifications/SPEC-R15.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-2-01 ナビゲーションから自院が受入確定した患者のみ一覧にする

原本: [FC-1-2-5-2-01](../catalog/function-conditions/FC-1-2-5-2-01.yaml) ／ 機能行: [FREV-1-2-5-2](../catalog/function-reviews/FREV-1-2-5-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R112](../catalog/specifications/SPEC-R112.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-2-02 患者番号・登録日時・年代/年齢・性別・主訴等・消防本部/署/救急隊を表示する

原本: [FC-1-2-5-2-02](../catalog/function-conditions/FC-1-2-5-2-02.yaml) ／ 機能行: [FREV-1-2-5-2](../catalog/function-reviews/FREV-1-2-5-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R113](../catalog/specifications/SPEC-R113.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-2-03 患者番号押下で詳細へ進む

原本: [FC-1-2-5-2-03](../catalog/function-conditions/FC-1-2-5-2-03.yaml) ／ 機能行: [FREV-1-2-5-2](../catalog/function-reviews/FREV-1-2-5-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-2-04 年代を年齢、消防本部/消防署を救急隊へ変更する

原本: [FC-1-2-5-2-04](../catalog/function-conditions/FC-1-2-5-2-04.yaml) ／ 機能行: [FREV-1-2-5-2](../catalog/function-reviews/FREV-1-2-5-2.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R113](../catalog/specifications/SPEC-R113.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-3-01 ヘッダーで患者番号を検索する

原本: [FC-1-2-5-3-01](../catalog/function-conditions/FC-1-2-5-3-01.yaml) ／ 機能行: [FREV-1-2-5-3](../catalog/function-reviews/FREV-1-2-5-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R114](../catalog/specifications/SPEC-R114.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-3-02 結果に番号・状態・日時・年代/年齢・性別・主訴等・消防本部/署/救急隊・搬送先を表示する

原本: [FC-1-2-5-3-02](../catalog/function-conditions/FC-1-2-5-3-02.yaml) ／ 機能行: [FREV-1-2-5-3](../catalog/function-reviews/FREV-1-2-5-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R115](../catalog/specifications/SPEC-R115.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-3-03 患者番号押下で詳細へ進む

原本: [FC-1-2-5-3-03](../catalog/function-conditions/FC-1-2-5-3-03.yaml) ／ 機能行: [FREV-1-2-5-3](../catalog/function-reviews/FREV-1-2-5-3.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-3-04 年代を年齢、消防本部/消防署を救急隊へ変更する

原本: [FC-1-2-5-3-04](../catalog/function-conditions/FC-1-2-5-3-04.yaml) ／ 機能行: [FREV-1-2-5-3](../catalog/function-reviews/FREV-1-2-5-3.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R115](../catalog/specifications/SPEC-R115.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-4-01 調整中詳細に患者番号・状態・日時・年代/年齢・性別・出動場所・主訴等・意識・バイタル・隊・車両を表示し、氏名と生年月日は表示しない

原本: [FC-1-2-5-4-01](../catalog/function-conditions/FC-1-2-5-4-01.yaml) ／ 機能行: [FREV-1-2-5-4](../catalog/function-reviews/FREV-1-2-5-4.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R104](../catalog/specifications/SPEC-R104.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-4-02 GPS由来の目安の場所にGoogleMapリンクを設ける

原本: [FC-1-2-5-4-02](../catalog/function-conditions/FC-1-2-5-4-02.yaml) ／ 機能行: [FREV-1-2-5-4](../catalog/function-reviews/FREV-1-2-5-4.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R106](../catalog/specifications/SPEC-R106.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-4-03 年代を年齢、消防本部/消防署を救急隊へ変更する

原本: [FC-1-2-5-4-03](../catalog/function-conditions/FC-1-2-5-4-03.yaml) ／ 機能行: [FREV-1-2-5-4](../catalog/function-reviews/FREV-1-2-5-4.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R104](../catalog/specifications/SPEC-R104.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-5-01 自院確定後の詳細は調整中の項目に加え氏名と生年月日を表示する

原本: [FC-1-2-5-5-01](../catalog/function-conditions/FC-1-2-5-5-01.yaml) ／ 機能行: [FREV-1-2-5-5](../catalog/function-reviews/FREV-1-2-5-5.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R105](../catalog/specifications/SPEC-R105.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-5-02 GPS由来の目安の場所にGoogleMapリンクを設ける

原本: [FC-1-2-5-5-02](../catalog/function-conditions/FC-1-2-5-5-02.yaml) ／ 機能行: [FREV-1-2-5-5](../catalog/function-reviews/FREV-1-2-5-5.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R106](../catalog/specifications/SPEC-R106.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-5-03 年代を年齢、消防本部/消防署を救急隊へ変更する

原本: [FC-1-2-5-5-03](../catalog/function-conditions/FC-1-2-5-5-03.yaml) ／ 機能行: [FREV-1-2-5-5](../catalog/function-reviews/FREV-1-2-5-5.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R105](../catalog/specifications/SPEC-R105.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-6-01 登録画像をサムネイル表示し押下で拡大表示画面を開く

原本: [FC-1-2-5-6-01](../catalog/function-conditions/FC-1-2-5-6-01.yaml) ／ 機能行: [FREV-1-2-5-6](../catalog/function-reviews/FREV-1-2-5-6.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R107](../catalog/specifications/SPEC-R107.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-7-01 患者に紐づく画像を拡大表示する

原本: [FC-1-2-5-7-01](../catalog/function-conditions/FC-1-2-5-7-01.yaml) ／ 機能行: [FREV-1-2-5-7](../catalog/function-reviews/FREV-1-2-5-7.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R108](../catalog/specifications/SPEC-R108.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-7-02 実証では同一タブ内のページ遷移で拡大表示する

原本: [FC-1-2-5-7-02](../catalog/function-conditions/FC-1-2-5-7-02.yaml) ／ 機能行: [FREV-1-2-5-7](../catalog/function-reviews/FREV-1-2-5-7.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R108](../catalog/specifications/SPEC-R108.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-7-03 工数のためポップアップ化を見送り、全国展開ではよりよい画像表示を検討する

原本: [FC-1-2-5-7-03](../catalog/function-conditions/FC-1-2-5-7-03.yaml) ／ 機能行: [FREV-1-2-5-7](../catalog/function-reviews/FREV-1-2-5-7.yaml) ／ 欄: 備考 ／ 処置: 将来案として保持

末端仕様:

理由: 同一タブという実証時の仕様と分け、現行のポップアップ必須へ置き換えない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-8-01 患者に紐づく受入可否を一覧表示し、自院と他院の回答をともに参照する

原本: [FC-1-2-5-8-01](../catalog/function-conditions/FC-1-2-5-8-01.yaml) ／ 機能行: [FREV-1-2-5-8](../catalog/function-reviews/FREV-1-2-5-8.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R117](../catalog/specifications/SPEC-R117.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-9-01 現在の対応状況は自院の回答と確定に連動する

原本: [FC-1-2-5-9-01](../catalog/function-conditions/FC-1-2-5-9-01.yaml) ／ 機能行: [FREV-1-2-5-9](../catalog/function-reviews/FREV-1-2-5-9.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R119](../catalog/specifications/SPEC-R119.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-5-9-02 未回答かつ未確定の場合は受入可否未回答と表示する

原本: [FC-1-2-5-9-02](../catalog/function-conditions/FC-1-2-5-9-02.yaml) ／ 機能行: [FREV-1-2-5-9](../catalog/function-reviews/FREV-1-2-5-9.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R120](../catalog/specifications/SPEC-R120.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-1-01 調整中詳細に受入可ボタンを配置する

原本: [FC-1-2-6-1-01](../catalog/function-conditions/FC-1-2-6-1-01.yaml) ／ 機能行: [FREV-1-2-6-1](../catalog/function-reviews/FREV-1-2-6-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R121](../catalog/specifications/SPEC-R121.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-1-02 自院未回答なら対象患者・自院・受入可の回答を登録する

原本: [FC-1-2-6-1-02](../catalog/function-conditions/FC-1-2-6-1-02.yaml) ／ 機能行: [FREV-1-2-6-1](../catalog/function-reviews/FREV-1-2-6-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-1-03 現在の対応状況を受入可に更新する

原本: [FC-1-2-6-1-03](../catalog/function-conditions/FC-1-2-6-1-03.yaml) ／ 機能行: [FREV-1-2-6-1](../catalog/function-reviews/FREV-1-2-6-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R122](../catalog/specifications/SPEC-R122.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-2-01 他院の確定及び取り下げ時、受入可と回答していた他院を通知先にする

原本: [FC-1-2-6-2-01](../catalog/function-conditions/FC-1-2-6-2-01.yaml) ／ 機能行: [FREV-1-2-6-2](../catalog/function-reviews/FREV-1-2-6-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R30](../catalog/specifications/SPEC-R30.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-2-02 登録電話番号へSMS送信しサイト内通知をヘッダーから参照する

原本: [FC-1-2-6-2-02](../catalog/function-conditions/FC-1-2-6-2-02.yaml) ／ 機能行: [FREV-1-2-6-2](../catalog/function-reviews/FREV-1-2-6-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R32](../catalog/specifications/SPEC-R32.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-2-03 患者番号・性別・年代/年齢を両通知本文へ含める

原本: [FC-1-2-6-2-03](../catalog/function-conditions/FC-1-2-6-2-03.yaml) ／ 機能行: [FREV-1-2-6-2](../catalog/function-reviews/FREV-1-2-6-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R31](../catalog/specifications/SPEC-R31.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-6-2-04 通知本文の年代を年齢へ変更する

原本: [FC-1-2-6-2-04](../catalog/function-conditions/FC-1-2-6-2-04.yaml) ／ 機能行: [FREV-1-2-6-2](../catalog/function-reviews/FREV-1-2-6-2.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R31](../catalog/specifications/SPEC-R31.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-1-2-7-1-01 調整中詳細に受入不可ボタンを配置する

原本: [FC-1-2-7-1-01](../catalog/function-conditions/FC-1-2-7-1-01.yaml) ／ 機能行: [FREV-1-2-7-1](../catalog/function-reviews/FREV-1-2-7-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R121](../catalog/specifications/SPEC-R121.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-7-1-02 自院未回答なら対象患者・自院・受入不可の回答を登録する

原本: [FC-1-2-7-1-02](../catalog/function-conditions/FC-1-2-7-1-02.yaml) ／ 機能行: [FREV-1-2-7-1](../catalog/function-reviews/FREV-1-2-7-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-7-1-03 現在の対応状況を受入不可に更新する

原本: [FC-1-2-7-1-03](../catalog/function-conditions/FC-1-2-7-1-03.yaml) ／ 機能行: [FREV-1-2-7-1](../catalog/function-reviews/FREV-1-2-7-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R122](../catalog/specifications/SPEC-R122.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-8-1-01 回答登録/更新を契機に入力した番号へ救急隊向けSMSを送る

原本: [FC-1-2-8-1-01](../catalog/function-conditions/FC-1-2-8-1-01.yaml) ／ 機能行: [FREV-1-2-8-1](../catalog/function-reviews/FREV-1-2-8-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-8-1-02 回答通知へ患者番号・医療機関・受入可否・回答日時を含める

原本: [FC-1-2-8-1-02](../catalog/function-conditions/FC-1-2-8-1-02.yaml) ／ 機能行: [FREV-1-2-8-1](../catalog/function-reviews/FREV-1-2-8-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

理由: SPEC-R143の受入条件へ分解し、AS-R143の判定とREVIEW-143の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。同じ回答の再操作で更新しない条件はSPEC-R06に従い、本仕様で送信を新たに要求しない。配信・宛先全体はSPEC-R13。

残作業の担当: — ／ 次の確認: —
### FC-1-2-8-1-03 +の入力時は通知しない

原本: [FC-1-2-8-1-03](../catalog/function-conditions/FC-1-2-8-1-03.yaml) ／ 機能行: [FREV-1-2-8-1](../catalog/function-reviews/FREV-1-2-8-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R12](../catalog/specifications/SPEC-R12.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-9-1-01 受入可から不可、不可から可へ回答を更新する

原本: [FC-1-2-9-1-01](../catalog/function-conditions/FC-1-2-9-1-01.yaml) ／ 機能行: [FREV-1-2-9-1](../catalog/function-reviews/FREV-1-2-9-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R05](../catalog/specifications/SPEC-R05.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-9-1-02 現在の対応状況を変更後の受入可/不可へ更新する

原本: [FC-1-2-9-1-02](../catalog/function-conditions/FC-1-2-9-1-02.yaml) ／ 機能行: [FREV-1-2-9-1](../catalog/function-reviews/FREV-1-2-9-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R122](../catalog/specifications/SPEC-R122.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-2-9-1-03 同じ回答の再押下では回答レコードを更新しない

原本: [FC-1-2-9-1-03](../catalog/function-conditions/FC-1-2-9-1-03.yaml) ／ 機能行: [FREV-1-2-9-1](../catalog/function-reviews/FREV-1-2-9-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R06](../catalog/specifications/SPEC-R06.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-1-1-01 調整中詳細の受入確定ボタンから確認画面を開く

原本: [FC-1-3-1-1-01](../catalog/function-conditions/FC-1-3-1-1-01.yaml) ／ 機能行: [FREV-1-3-1-1](../catalog/function-reviews/FREV-1-3-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R123](../catalog/specifications/SPEC-R123.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-1-1-02 救急隊と電話し受入確定の押下で電話確認後の確定を行う

原本: [FC-1-3-1-1-02](../catalog/function-conditions/FC-1-3-1-1-02.yaml) ／ 機能行: [FREV-1-3-1-1](../catalog/function-reviews/FREV-1-3-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-1-1-03 搬送先確定の状態と自院を搬送先として記録する

原本: [FC-1-3-1-1-03](../catalog/function-conditions/FC-1-3-1-1-03.yaml) ／ 機能行: [FREV-1-3-1-1](../catalog/function-reviews/FREV-1-3-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R09](../catalog/specifications/SPEC-R09.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-1-1-04 現在の対応状況を受入確定へ更新する

原本: [FC-1-3-1-1-04](../catalog/function-conditions/FC-1-3-1-1-04.yaml) ／ 機能行: [FREV-1-3-1-1](../catalog/function-reviews/FREV-1-3-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R124](../catalog/specifications/SPEC-R124.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-1-2-01 確定後は確定した医療機関のユーザーだけに表示する（論理削除）

原本: [FC-1-3-1-2-01](../catalog/function-conditions/FC-1-3-1-2-01.yaml) ／ 機能行: [FREV-1-3-1-2](../catalog/function-reviews/FREV-1-3-1-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-1-2-02 他院確定患者への不正遷移等で参照できない場合はエラーメッセージを画面表示する

原本: [FC-1-3-1-2-02](../catalog/function-conditions/FC-1-3-1-2-02.yaml) ／ 機能行: [FREV-1-3-1-2](../catalog/function-reviews/FREV-1-3-1-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R144](../catalog/specifications/SPEC-R144.yaml)

理由: SPEC-R144の受入条件へ分解し、AS-R144の判定とREVIEW-144の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。SPEC-R14の参照拒否と、画面上の案内を分ける。メッセージの具体的文言・戻り先は原資料では未指定。認可の実効性は別に全参照経路で確認する。

残作業の担当: — ／ 次の確認: —
### FC-1-3-2-1-01 確定を契機に入力した番号へ救急隊向けSMSを送る

原本: [FC-1-3-2-1-01](../catalog/function-conditions/FC-1-3-2-1-01.yaml) ／ 機能行: [FREV-1-3-2-1](../catalog/function-reviews/FREV-1-3-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-2-1-02 確定通知へ患者番号・確定医療機関・確定日時を含める

原本: [FC-1-3-2-1-02](../catalog/function-conditions/FC-1-3-2-1-02.yaml) ／ 機能行: [FREV-1-3-2-1](../catalog/function-reviews/FREV-1-3-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R145](../catalog/specifications/SPEC-R145.yaml)

理由: SPEC-R145の受入条件へ分解し、AS-R145の判定とREVIEW-145の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。確定登録日時とSMS送信/受信日時は同じ意味ではない。配信・宛先全体はSPEC-R13。

残作業の担当: — ／ 次の確認: —
### FC-1-3-2-1-03 +の入力時は通知しない

原本: [FC-1-3-2-1-03](../catalog/function-conditions/FC-1-3-2-1-03.yaml) ／ 機能行: [FREV-1-3-2-1](../catalog/function-reviews/FREV-1-3-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R12](../catalog/specifications/SPEC-R12.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-3-1-01 自院確定患者の詳細から受入確定の取り下げ確認画面を開く

原本: [FC-1-3-3-1-01](../catalog/function-conditions/FC-1-3-3-1-01.yaml) ／ 機能行: [FREV-1-3-3-1](../catalog/function-reviews/FREV-1-3-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R125](../catalog/specifications/SPEC-R125.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-3-1-02 確認画面の原文ボタン表記は受入確定であり、取り下げの意味と照合が必要

原本: [FC-1-3-3-1-02](../catalog/function-conditions/FC-1-3-3-1-02.yaml) ／ 機能行: [FREV-1-3-3-1](../catalog/function-reviews/FREV-1-3-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R26](../catalog/specifications/SPEC-R26.yaml)

理由: 原文の矛盾をSPEC-R26の保留として保持する。取り下げボタンと無断修正しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-3-1-03 取り下げで搬送先調整中に戻し搬送先を空白にする

原本: [FC-1-3-3-1-03](../catalog/function-conditions/FC-1-3-3-1-03.yaml) ／ 機能行: [FREV-1-3-3-1](../catalog/function-reviews/FREV-1-3-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R10](../catalog/specifications/SPEC-R10.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-3-1-04 現在の対応状況を自院の未回答/可/不可へ戻す

原本: [FC-1-3-3-1-04](../catalog/function-conditions/FC-1-3-3-1-04.yaml) ／ 機能行: [FREV-1-3-3-1](../catalog/function-reviews/FREV-1-3-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R126](../catalog/specifications/SPEC-R126.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-3-2-01 取り下げ後の患者情報をすべての医療機関ユーザーに表示する

原本: [FC-1-3-3-2-01](../catalog/function-conditions/FC-1-3-3-2-01.yaml) ／ 機能行: [FREV-1-3-3-2](../catalog/function-reviews/FREV-1-3-3-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R146](../catalog/specifications/SPEC-R146.yaml)

理由: SPEC-R146の受入条件へ分解し、AS-R146の判定とREVIEW-146の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。原文の全医療機関への表示とSPEC-R15の48時間非表示を併記する。保存データの物理削除とは別。既存の申告時刻モデルを原資料の優先規則の証拠としない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-4-1-01 取り下げを契機に入力した番号へ救急隊向けSMSを送る

原本: [FC-1-3-4-1-01](../catalog/function-conditions/FC-1-3-4-1-01.yaml) ／ 機能行: [FREV-1-3-4-1](../catalog/function-reviews/FREV-1-3-4-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-1-3-4-1-02 取り下げ通知へ患者番号・取り下げ医療機関・取り下げ日時を含める

原本: [FC-1-3-4-1-02](../catalog/function-conditions/FC-1-3-4-1-02.yaml) ／ 機能行: [FREV-1-3-4-1](../catalog/function-reviews/FREV-1-3-4-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R147](../catalog/specifications/SPEC-R147.yaml)

理由: SPEC-R147の受入条件へ分解し、AS-R147の判定とREVIEW-147の未実施計画へ接続した。対応済みは充足・実施済みを意味しない。取り下げ日時、確定日時、SMSの送受信日時を分ける。後続の再確定で過去の通知の医療機関・日時を読み替えない。配信・宛先全体はSPEC-R13。

残作業の担当: — ／ 次の確認: —
### FC-1-3-4-1-03 +の入力時は通知しない

原本: [FC-1-3-4-1-03](../catalog/function-conditions/FC-1-3-4-1-03.yaml) ／ 機能行: [FREV-1-3-4-1](../catalog/function-reviews/FREV-1-3-4-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R12](../catalog/specifications/SPEC-R12.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-1-1-1-01 管理者が医療機関名・メールアドレス・二次医療圏を持つ医療機関を登録する

原本: [FC-2-1-1-1-01](../catalog/function-conditions/FC-2-1-1-1-01.yaml) ／ 機能行: [FREV-2-1-1-1](../catalog/function-reviews/FREV-2-1-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-1-1-1-02 管理者が医療機関に紐づく利用者を登録する

原本: [FC-2-1-1-1-02](../catalog/function-conditions/FC-2-1-1-1-02.yaml) ／ 機能行: [FREV-2-1-1-1](../catalog/function-reviews/FREV-2-1-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R47](../catalog/specifications/SPEC-R47.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-1-2-1-01 管理者が医療機関レコードを参照・更新・削除する

原本: [FC-2-1-2-1-01](../catalog/function-conditions/FC-2-1-2-1-01.yaml) ／ 機能行: [FREV-2-1-2-1](../catalog/function-reviews/FREV-2-1-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-1-2-1-02 管理者が医療機関ユーザーを参照・更新・削除する

原本: [FC-2-1-2-1-02](../catalog/function-conditions/FC-2-1-2-1-02.yaml) ／ 機能行: [FREV-2-1-2-1](../catalog/function-reviews/FREV-2-1-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R48](../catalog/specifications/SPEC-R48.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-2-1-1-01 管理者が消防本部/署/救急隊・車両番号・QR画像を持つQRレコードを登録する

原本: [FC-2-2-1-1-01](../catalog/function-conditions/FC-2-2-1-1-01.yaml) ／ 機能行: [FREV-2-2-1-1](../catalog/function-reviews/FREV-2-2-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R49](../catalog/specifications/SPEC-R49.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-2-1-1-02 消防本部/消防署を救急隊へ変更する

原本: [FC-2-2-1-1-02](../catalog/function-conditions/FC-2-2-1-1-02.yaml) ／ 機能行: [FREV-2-2-1-1](../catalog/function-reviews/FREV-2-2-1-1.yaml) ／ 欄: 備考 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R49](../catalog/specifications/SPEC-R49.yaml)

理由: 2025-02-16の実証中変更を適用する。本文の旧表記を消さず、変更後の要求へ対応づける。

残作業の担当: — ／ 次の確認: —
### FC-2-2-2-1-01 管理者が救急隊QRレコードを参照・更新・削除する

原本: [FC-2-2-2-1-01](../catalog/function-conditions/FC-2-2-2-1-01.yaml) ／ 機能行: [FREV-2-2-2-1](../catalog/function-reviews/FREV-2-2-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R50](../catalog/specifications/SPEC-R50.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-3-1-1-01 管理者が電話番号を持つ救急隊通知受信用番号レコードを登録する

原本: [FC-2-3-1-1-01](../catalog/function-conditions/FC-2-3-1-1-01.yaml) ／ 機能行: [FREV-2-3-1-1](../catalog/function-reviews/FREV-2-3-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R41](../catalog/specifications/SPEC-R41.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-3-2-1-01 管理者が救急隊通知受信用番号レコードを参照・更新・削除する

原本: [FC-2-3-2-1-01](../catalog/function-conditions/FC-2-3-2-1-01.yaml) ／ 機能行: [FREV-2-3-2-1](../catalog/function-reviews/FREV-2-3-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R42](../catalog/specifications/SPEC-R42.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-3-3-1-01 管理者が電話番号と医療機関の関連を持つ医療機関通知受信用番号レコードを登録する

原本: [FC-2-3-3-1-01](../catalog/function-conditions/FC-2-3-3-1-01.yaml) ／ 機能行: [FREV-2-3-3-1](../catalog/function-reviews/FREV-2-3-3-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R43](../catalog/specifications/SPEC-R43.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-3-4-1-01 管理者が医療機関通知受信用番号レコードを参照・更新・削除する

原本: [FC-2-3-4-1-01](../catalog/function-conditions/FC-2-3-4-1-01.yaml) ／ 機能行: [FREV-2-3-4-1](../catalog/function-reviews/FREV-2-3-4-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R44](../catalog/specifications/SPEC-R44.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-4-1-1-01 救急隊と医療機関へ公開するページでプライバシーポリシーの文言を表示する

原本: [FC-2-4-1-1-01](../catalog/function-conditions/FC-2-4-1-1-01.yaml) ／ 機能行: [FREV-2-4-1-1](../catalog/function-reviews/FREV-2-4-1-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R131](../catalog/specifications/SPEC-R131.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-4-2-1-01 患者登録フォームのフッターからポリシー画面へのリンクを提供する

原本: [FC-2-4-2-1-01](../catalog/function-conditions/FC-2-4-2-1-01.yaml) ／ 機能行: [FREV-2-4-2-1](../catalog/function-reviews/FREV-2-4-2-1.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R132](../catalog/specifications/SPEC-R132.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
### FC-2-4-2-2-01 医療機関サイトのログイン画面からポリシー画面へのリンクを提供する

原本: [FC-2-4-2-2-01](../catalog/function-conditions/FC-2-4-2-2-01.yaml) ／ 機能行: [FREV-2-4-2-2](../catalog/function-reviews/FREV-2-4-2-2.yaml) ／ 欄: 機能概要 ／ 処置: 末端仕様に対応

末端仕様: [SPEC-R133](../catalog/specifications/SPEC-R133.yaml)

理由: 本文の条件を末端仕様の要求・受入条件へ対応づけた。実装や検証の充足を意味しない。

残作業の担当: — ／ 次の確認: —
