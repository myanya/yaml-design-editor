# 患者入力と画面・ER図・業務モデルの対応

YAML原本とYDEのビューから生成しています。直接編集しません。
対象は患者入力画面の17項目と3制御です。ER図は代表項目を示し、記載がないことは不要・対象外の根拠になりません。
保持先への対応は要求の充足を意味しません。選択肢・専用画面・実端末の動作は個別仕様の評価と差異へ辿ります。

| 項目・制御 | 原仕様の型 | 値の場所 | ER図での記載 | 要求 |
|---|---|---|---|---|
| [INPUT-01 氏名](../catalog/input-fields/INPUT-01.yaml) | テキスト型 | patientName | 代表項目に記載 | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml)  |
| [INPUT-02 性別](../catalog/input-fields/INPUT-02.yaml) | 単一選択型 | sex | 代表項目に記載 | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml)  |
| [INPUT-03 生年月日](../catalog/input-fields/INPUT-03.yaml) | 日付型 | birthDate | 代表項目に記載 | [SPEC-R03](../catalog/specifications/SPEC-R03.yaml) [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)  |
| [INPUT-04 主訴・その他既往歴等](../catalog/input-fields/INPUT-04.yaml) | ロングテキスト型 | complaint | 代表項目に記載 | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml)  |
| [INPUT-05 意識レベル（JCS）](../catalog/input-fields/INPUT-05.yaml) | 単一選択型 | vitals.jcs | 図に記載なし（不要とは判断しない） | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml)  |
| [INPUT-06 意識レベル（GCS）](../catalog/input-fields/INPUT-06.yaml) | 数値型・EVM入力規則あり | vitals.gcs | 図に記載なし（不要とは判断しない） | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)  |
| [INPUT-07 呼吸](../catalog/input-fields/INPUT-07.yaml) | 数値型 | vitals.respiration | 図に記載なし（不要とは判断しない） | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)  |
| [INPUT-08 脈拍](../catalog/input-fields/INPUT-08.yaml) | 数値型 | vitals.pulse | 図に記載なし（不要とは判断しない） | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)  |
| [INPUT-09 血圧 - 収縮期](../catalog/input-fields/INPUT-09.yaml) | 数値型 | vitals.systolic | 図に記載なし（不要とは判断しない） | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)  |
| [INPUT-10 血圧 - 拡張期](../catalog/input-fields/INPUT-10.yaml) | 数値型 | vitals.diastolic | 図に記載なし（不要とは判断しない） | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)  |
| [INPUT-11 体温](../catalog/input-fields/INPUT-11.yaml) | 数値型 | vitals.temperature | 図に記載なし（不要とは判断しない） | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)  |
| [INPUT-12 SpO2](../catalog/input-fields/INPUT-12.yaml) | 数値型 | vitals.spo2 | 図に記載なし（不要とは判断しない） | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)  |
| [INPUT-13 救急隊（変更前：消防本部/消防署）](../catalog/input-fields/INPUT-13.yaml) | QRによる事前設定 | team | 旧名称が記載 | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml)  |
| [INPUT-14 救急車車両番号](../catalog/input-fields/INPUT-14.yaml) | QRによる事前設定 | vehicle | 代表項目に記載 | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)  |
| [INPUT-15 SMS受信用の実証端末電話番号](../catalog/input-fields/INPUT-15.yaml) | 電話番号型・ハイフンなし・必須 | smsPhone | 図に記載なし（不要とは判断しない） | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)  |
| [INPUT-16 通知先の二次医療圏](../catalog/input-fields/INPUT-16.yaml) | 複数選択型 | medicalAreas | 図に記載なし（不要とは判断しない） | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml)  |
| [INPUT-17 患者に添付する画像](../catalog/input-fields/INPUT-17.yaml) | 画像・複数枚 | images | 添付ファイルの関係 | [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml)  |
| [INPUT-18 バイタル入力欄の表示切替](../catalog/input-fields/INPUT-18.yaml) | 表示/非表示の切替 | — | 図に記載なし（不要とは判断しない） | [SPEC-R37](../catalog/specifications/SPEC-R37.yaml)  |
| [INPUT-19 JCS/GCS入力方式の切替](../catalog/input-fields/INPUT-19.yaml) | 入力方式の切替 | vitals.consciousnessScale | 図に記載なし（不要とは判断しない） | [SPEC-R37](../catalog/specifications/SPEC-R37.yaml)  |
| [INPUT-20 和暦/西暦入力の切替](../catalog/input-fields/INPUT-20.yaml) | 暦入力方式の選択 | — | 図に記載なし（不要とは判断しない） | [SPEC-R38](../catalog/specifications/SPEC-R38.yaml)  |
## INPUT-01 氏名

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R33](../catalog/specifications/SPEC-R33.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 傷病者の氏名を入力する。取得困難な患者情報は省略可能。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.patientName。値の場所: patientName。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: 文字数・許容文字の追加制約は資料から確定していない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-02 性別

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R34](../catalog/specifications/SPEC-R34.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 性別を一つ選ぶ。ガイドの表示例だけを全選択肢とは扱わない。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.sex。値の場所: sex。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: モデルは自由文字列。全選択肢と未選択の意味を確定する。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-03 生年月日

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R03](../catalog/specifications/SPEC-R03.yaml) [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 有効な日付を入力し、和暦・西暦の入力を選択する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.birthDate。値の場所: birthDate。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: 日付値の保持と和暦・西暦の入力UIを分離する。高齢者に近い初期日付の設定は実証で見送りとの備考がある。 DEC-23でSPEC-R140へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-04 主訴・その他既往歴等

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R33](../catalog/specifications/SPEC-R33.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 長文の患者情報を入力する。取得困難な項目の省略を認める。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.complaint。値の場所: complaint。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: 文字数・改行・禁止文字の追加条件は資料から確定していない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-05 意識レベル（JCS）

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R36](../catalog/specifications/SPEC-R36.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: JCS方式の値を単一選択する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.jcs。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: モデルは自由文字列。全候補と切替時に他方式の値を消すかは未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-06 意識レベル（GCS）

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 無効なEVMの数字3桁では次の画面に進めない。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.gcs。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: モデルは3桁数字の文字列。EVM各桁の許容範囲は未確定。数値型要求との表現差も残す。 DEC-23でSPEC-R140へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-07 呼吸

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: バイタル欄で数値を入力する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.respiration。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: 単位・許容範囲・桁数は記載箇所では未確定。一般的な医療知識から補わない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-08 脈拍

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: バイタル欄で数値を入力する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.pulse。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: 単位・許容範囲・桁数は記載箇所では未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-09 血圧 - 収縮期

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 収縮期を拡張期と別の数値として入力する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.systolic。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: 単位・上下関係・許容範囲は記載箇所では未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-10 血圧 - 拡張期

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 拡張期を収縮期と別の数値として入力する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.diastolic。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: 単位・上下関係・許容範囲は記載箇所では未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-11 体温

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: バイタル欄で数値を入力する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.temperature。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: 単位・小数桁・許容範囲は記載箇所では未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-12 SpO2

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R35](../catalog/specifications/SPEC-R35.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: バイタル欄で数値を入力する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.spo2。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: 単位・小数桁・許容範囲は記載箇所では未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-13 救急隊（変更前：消防本部/消防署）

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml)

入力の出典: [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: QRから設定し編集不可。2025-02-16に救急隊へ名称変更したという機能一覧の備考を保持する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.team。値の場所: team。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: ER図には消防本部/消防署の表記が残る。モデルは救急隊参照。QR読取と入力画面の編集不可は未実現。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-14 救急車車両番号

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)

入力の出典: [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: QRから設定し編集不可。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vehicle。値の場所: vehicle。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: モデルは選んだ隊の車両番号を登録時に転記。実QR読取と編集不可の画面を再現したものではない。 DEC-23でSPEC-R137へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-15 SMS受信用の実証端末電話番号

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)

入力の出典: [FR-F-1-1-2-4](../catalog/fragments/FR-F-1-1-2-4.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 入力必須。登録済みの救急隊通知先と照合し、例外文字列+を認める。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.smsPhone。値の場所: smsPhone。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: 必須・ハイフンなし・電話番号型と例外「+」をSPEC-R138、マスタ不一致の入力画面案内をSPEC-R139、未入力時の確認遷移禁止をSPEC-R140へ分けた。桁数・国番号・正規化方式と画面内検査の発火時点は未指定。登録時の照合だけを画面制御の実現としない。ER図の通知先マスタと患者入力値は同一レコードと断定しない。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-16 通知先の二次医療圏

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml)

入力の出典: [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 参加医療機関が属する全医療圏を候補とし、初期状態ですべて選択する。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.medicalAreas。値の場所: medicalAreas。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: モデルは医療圏参照配列。画面上の選択部品と空選択時の取り扱いを区別して確認する。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-17 患者に添付する画像

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml)

入力の出典: [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 写真アプリ選択またはカメラ撮影、候補サムネイル、最終選択を経て登録する。最初の画像から10分の期限を持つ。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.images。値の場所: images。定義原本: .yde/schemas/business/care-case.yaml

残る差異・確認事項: モデルは模擬画像のファイル参照配列。アップロード候補と保存画像の区別、実撮影・サムネイル・実ファイルの保護は未実現。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-18 バイタル入力欄の表示切替

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R37](../catalog/specifications/SPEC-R37.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 初期状態は非表示。ボタン切替でバイタル欄を表示する。

モデル項目の対応: 保持先なし・専用UI未実装。定義参照: —。値の場所: —。定義原本: —

残る差異・確認事項: 専用UIの表示状態はモデル化していない。値の省略可能と画面の初期非表示は別の条件。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-19 JCS/GCS入力方式の切替

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R37](../catalog/specifications/SPEC-R37.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: ボタンでJCSとGCSの入力方式を切り替える。

モデル項目の対応: 値の保持先あり（充足判定とは別）。定義参照: care-case.vitals。値の場所: vitals.consciousnessScale。定義原本: .yde/schemas/business/care-types.yaml

残る差異・確認事項: モデルの列挙値JCS/GCSの保持は画面切替の実現ではない。両方の値がある場合の扱いは未確定。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
## INPUT-20 和暦/西暦入力の切替

原画面: [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml)

要求: [SPEC-R38](../catalog/specifications/SPEC-R38.yaml)

入力の出典: [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) ／ ER図: [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml)

原仕様の条件: 生年月日を和暦または西暦で入力する。

モデル項目の対応: 保持先なし・専用UI未実装。定義参照: —。値の場所: —。定義原本: —

残る差異・確認事項: モデルは日付値のみ保持。元号・暦の入力方式・変換の専用UIは未実現。

照合記録: [DEC-16](../assurance/decisions/DEC-16.yaml)
