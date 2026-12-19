# ダッシュボードと要求仕様の対応

この一覧はYAMLの対応台帳・仕様・評価からYDEで生成しています。直接編集しません。
対応は適合判定ではありません。未実現の関連条件も含め、判定と差異を別の欄で示します。
実験用追加には、原資料の要求に数えない操作や観察用の一覧があります。仕様を参照する場合も関連の確認用です。
検証手順の詳細は[検証一覧](verification.md)を参照してください。

## ダッシュボードの操作・閲覧

### CAP-A01 患者情報を登録する（模擬）

[YAML原本](../assurance/capabilities/CAP-A01.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-case

対応・関連仕様: [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R03](../catalog/specifications/SPEC-R03.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) [SPEC-R103](../catalog/specifications/SPEC-R103.yaml) [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml)

検証: CHECK-B-003 CHECK-B-025 CHECK-B-030 CHECK-B-035 CHECK-I-001 CHECK-I-002 CHECK-I-003 CHECK-I-004 CHECK-I-005 CHECK-FC-020 CHECK-PV-001 CHECK-PV-016 CHECK-PV-017

画像なしの患者登録、入力保持、採番、初期状態、通知予定を扱う。画像付き登録はCAP-A26へ分け、同じ登録・通知手順を共有する。 出動場所は救急隊の模擬住所を登録時に事案へ写す。端末の位置取得や住所変換は行わない。

残る条件: 画像パラメータは受け付けない。関連する画像期限はCAP-A25/26で確認する。QR・GPS・実配信・未確定の入力細則等は残り、要求との関連だけで充足としない。 DEC-17の画面契約に関連づけるが、登録前後の専用遷移・状態別詳細・地図リンク・画像拡大の実現とは扱わない。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-23でSPEC-R136・SPEC-R138・SPEC-R139・SPEC-R140・SPEC-R141・SPEC-R142へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A02 受入可否を初めて回答する

[YAML原本](../assurance/capabilities/CAP-A02.yaml) · 操作 · 原仕様に対応

入口: coordinating-cases  / 定義: register-response

対応・関連仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

検証: CHECK-B-007 CHECK-B-008 CHECK-FC-020

医療機関ごとの初回回答と通知の模擬記録。

残る条件: 医療機関IDは申告であり、本人認証ではない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-21の患者入力変更禁止は、既存操作の更新対象の限定だけでは充足せず、全編集経路の認可が未接続。 DEC-23でSPEC-R143へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A03 受入可否を更新する（同じ回答なら変更なし）

[YAML原本](../assurance/capabilities/CAP-A03.yaml) · 操作 · 原仕様に対応

入口: all-responses  / 定義: change-response

対応・関連仕様: [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

検証: CHECK-B-009 CHECK-B-010 CHECK-D-007 CHECK-FC-020

回答変更と同一回答の無操作を扱う。

残る条件: 実配信と医療機関の本人認証は含まない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-21の患者入力変更禁止は、既存操作の更新対象の限定だけでは充足せず、全編集経路の認可が未接続。 DEC-23でSPEC-R143へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A04 電話で合意した受入を確定する

[YAML原本](../assurance/capabilities/CAP-A04.yaml) · 操作 · 原仕様に対応

入口: coordinating-cases  / 定義: confirm-case

対応・関連仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml)

検証: CHECK-B-005 CHECK-B-013 CHECK-B-024 CHECK-B-038 CHECK-FC-020

電話合意の申告後に確定し、搬送先と模擬通知を記録する。

残る条件: 通話そのもの、本人認証、実配信は確認しない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-21の患者入力変更禁止は、既存操作の更新対象の限定だけでは充足せず、全編集経路の認可が未接続。 DEC-23でSPEC-R145へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A05 受入確定を取り下げる

[YAML原本](../assurance/capabilities/CAP-A05.yaml) · 操作 · 原仕様に対応

入口: accepted-cases  / 定義: withdraw-case

対応・関連仕様: [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R26](../catalog/specifications/SPEC-R26.yaml) [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) [SPEC-R147](../catalog/specifications/SPEC-R147.yaml)

検証: CHECK-B-017 CHECK-B-020 CHECK-B-039 CHECK-D-012 CHECK-FC-020

確定病院の申告を比較し、取り下げて再調整へ戻す。

残る条件: 申告病院の本人性と原画面の確認文言の再現は残る。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-21の患者入力変更禁止は、既存操作の更新対象の限定だけでは充足せず、全編集経路の認可が未接続。 DEC-23でSPEC-R146・SPEC-R147へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A06 医療圏を登録する

[YAML原本](../assurance/capabilities/CAP-A06.yaml) · 操作 · 実験用追加

入口: operation-entry  / 定義: register-medical-area

対応・関連仕様:

検証: CHECK-B-047 CHECK-D-016

実験データの医療圏マスタを登録する。

残る条件: 原資料の二次医療圏選択と、その候補を保守する操作は別。保守操作は実験用追加。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A07 医療圏を更新する

[YAML原本](../assurance/capabilities/CAP-A07.yaml) · 操作 · 実験用追加

入口: medical-area-master  / 定義: update-medical-area

対応・関連仕様:

検証: CHECK-B-048

実験データの医療圏名称を更新する。

残る条件: 原資料に医療圏の名称更新操作の直接要求を確認していない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A08 医療圏を削除する

[YAML原本](../assurance/capabilities/CAP-A08.yaml) · 操作 · 実験用追加

入口: medical-area-master  / 定義: delete-medical-area

対応・関連仕様:

検証: CHECK-B-057 CHECK-B-058

未使用の医療圏を削除し、参照中の削除を拒否する。

残る条件: 削除時の参照拒否を含めて実験条件。原資料の要求に追加しない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A09 医療機関を登録する

[YAML原本](../assurance/capabilities/CAP-A09.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-hospital

対応・関連仕様: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml)

検証: CHECK-B-050

医療機関名・メール・医療圏を保持する。

残る条件: 医療機関ユーザーの登録と管理者権限の実効性は含まない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A10 医療機関を更新する

[YAML原本](../assurance/capabilities/CAP-A10.yaml) · 操作 · 原仕様に対応

入口: all-hospitals  / 定義: update-hospital

対応・関連仕様: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml)

検証: CHECK-B-051

医療機関名・メール・医療圏を更新する。

残る条件: 管理者限定の制御は模擬していない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A11 医療機関を削除する

[YAML原本](../assurance/capabilities/CAP-A11.yaml) · 操作 · 原仕様に対応

入口: all-hospitals  / 定義: delete-hospital

対応・関連仕様: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml)

検証: CHECK-B-056 CHECK-B-061

医療機関を削除する。参照中は拒否する。

残る条件: 参照中削除の拒否は実験条件であり、原仕様への適合とは分ける。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A12 救急隊通知先を登録する

[YAML原本](../assurance/capabilities/CAP-A12.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-emergency-phone

対応・関連仕様: [SPEC-R41](../catalog/specifications/SPEC-R41.yaml)

検証: CHECK-B-063

救急隊が登録時に使う通知先番号をマスタ登録する。

残る条件: 実番号ではなく架空の番号。管理者権限は実装していない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A13 救急隊通知先を更新する

[YAML原本](../assurance/capabilities/CAP-A13.yaml) · 操作 · 原仕様に対応

入口: emergency-phone-master  / 定義: update-emergency-phone

対応・関連仕様: [SPEC-R42](../catalog/specifications/SPEC-R42.yaml)

検証: CHECK-B-064

救急隊通知先の番号・名称を更新する。

残る条件: 管理者限定の制御は残る。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A14 救急隊通知先を削除する

[YAML原本](../assurance/capabilities/CAP-A14.yaml) · 操作 · 原仕様に対応

入口: emergency-phone-master  / 定義: delete-emergency-phone

対応・関連仕様: [SPEC-R42](../catalog/specifications/SPEC-R42.yaml)

検証: CHECK-B-067

救急隊通知先を削除する。

残る条件: 過去の通知記録には送信時点の番号を保持する実験条件。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A15 医療機関通知先を登録する

[YAML原本](../assurance/capabilities/CAP-A15.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-hospital-phone

対応・関連仕様: [SPEC-R43](../catalog/specifications/SPEC-R43.yaml)

検証: CHECK-B-069

医療機関の通知先番号を登録する。

残る条件: 架空の番号を使い、管理者権限や実配信を確認しない。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A16 医療機関通知先を更新する

[YAML原本](../assurance/capabilities/CAP-A16.yaml) · 操作 · 原仕様に対応

入口: hospital-phone-master  / 定義: update-hospital-phone

対応・関連仕様: [SPEC-R44](../catalog/specifications/SPEC-R44.yaml)

検証: CHECK-B-070

医療機関通知先の番号・名称を更新する。

残る条件: 管理者限定の制御は残る。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A17 医療機関通知先を削除する

[YAML原本](../assurance/capabilities/CAP-A17.yaml) · 操作 · 原仕様に対応

入口: hospital-phone-master  / 定義: delete-hospital-phone

対応・関連仕様: [SPEC-R44](../catalog/specifications/SPEC-R44.yaml)

検証: CHECK-B-072

医療機関通知先を削除する。

残る条件: 過去の通知記録の保持は実験条件。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-A18 医療機関ユーザーを登録する

[YAML原本](../assurance/capabilities/CAP-A18.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-hospital-user

対応・関連仕様: [SPEC-R47](../catalog/specifications/SPEC-R47.yaml)

検証: CHECK-S-003 CHECK-S-004 CHECK-S-005 CHECK-S-009 CHECK-S-011

模擬台帳の登録・保存値・一覧への反映を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。

### CAP-A19 医療機関ユーザーを更新する

[YAML原本](../assurance/capabilities/CAP-A19.yaml) · 操作 · 原仕様に対応

入口: hospital-user-master  / 定義: update-hospital-user

対応・関連仕様: [SPEC-R48](../catalog/specifications/SPEC-R48.yaml)

検証: CHECK-S-006 CHECK-S-007 CHECK-S-008 CHECK-S-010

模擬台帳の登録・保存値・一覧への反映を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。

### CAP-A20 医療機関ユーザーを削除する

[YAML原本](../assurance/capabilities/CAP-A20.yaml) · 操作 · 原仕様に対応

入口: hospital-user-master  / 定義: delete-hospital-user

対応・関連仕様: [SPEC-R48](../catalog/specifications/SPEC-R48.yaml)

検証: CHECK-S-012 CHECK-S-013 CHECK-S-025

模擬台帳の登録・保存値・一覧への反映を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。

### CAP-A21 救急隊QRレコードを登録する

[YAML原本](../assurance/capabilities/CAP-A21.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-emergency-qr

対応・関連仕様: [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)

検証: CHECK-S-014 CHECK-S-015 CHECK-S-018 CHECK-S-020 CHECK-S-022 CHECK-FC-020

模擬台帳の登録・保存値・一覧への反映を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。 DEC-23でSPEC-R137へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A22 救急隊QRレコードを更新する

[YAML原本](../assurance/capabilities/CAP-A22.yaml) · 操作 · 原仕様に対応

入口: emergency-qr-master  / 定義: update-emergency-qr

対応・関連仕様: [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)

検証: CHECK-S-016 CHECK-S-017 CHECK-S-019 CHECK-S-021 CHECK-FC-020

模擬台帳の登録・保存値・一覧への反映を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。 DEC-23でSPEC-R137へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-A23 救急隊QRレコードを削除する

[YAML原本](../assurance/capabilities/CAP-A23.yaml) · 操作 · 原仕様に対応

入口: emergency-qr-master  / 定義: delete-emergency-qr

対応・関連仕様: [SPEC-R50](../catalog/specifications/SPEC-R50.yaml)

検証: CHECK-S-023 CHECK-S-024 CHECK-S-025

模擬台帳の登録・保存値・一覧への反映を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。

### CAP-A24 期限確認用の観測日時を指定する（実験）

[YAML原本](../assurance/capabilities/CAP-A24.yaml) · 操作 · 実験用追加

入口: operation-entry  / 定義: set-simulation-time

対応・関連仕様: [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R51](../catalog/specifications/SPEC-R51.yaml)

検証: CHECK-TM-012 CHECK-TM-014 CHECK-TM-019 CHECK-TM-021 CHECK-TM-025

申告時刻による期限付き操作、またはcare-dashboardの期限フィルタによる公開範囲を確認する。候補ビュー単体にはフィルタを適用しない。

残る条件: 自動時計・実アップロード時刻の保証・認可・全経路の遮断・専用再起動画面は未実現。画像は模擬SVGで、保存データは削除しない。GAP-04を参照。

### CAP-A25 画像入力を確認する（次へ相当）

[YAML原本](../assurance/capabilities/CAP-A25.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: review-image-input

対応・関連仕様: [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R132](../catalog/specifications/SPEC-R132.yaml)

検証: CHECK-TM-002 CHECK-TM-003 CHECK-TM-004 CHECK-TM-005 CHECK-TM-006 CHECK-TM-029 CHECK-TM-030

申告時刻による期限付き操作、またはcare-dashboardの期限フィルタによる公開範囲を確認する。候補ビュー単体にはフィルタを適用しない。

残る条件: 自動時計・実アップロード時刻の保証・認可・全経路の遮断・専用再起動画面は未実現。画像は模擬SVGで、保存データは削除しない。GAP-04を参照。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。

### CAP-A26 画像付き患者情報を登録する（模擬）

[YAML原本](../assurance/capabilities/CAP-A26.yaml) · 操作 · 原仕様に対応

入口: operation-entry  / 定義: register-case-with-images

対応・関連仕様: [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R03](../catalog/specifications/SPEC-R03.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) [SPEC-R103](../catalog/specifications/SPEC-R103.yaml) [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml)

検証: CHECK-TM-007 CHECK-TM-008 CHECK-TM-009 CHECK-TM-010 CHECK-TM-011 CHECK-TM-032 CHECK-TM-034 CHECK-TM-035 CHECK-FC-020 CHECK-PV-015

既存の模擬画像ファイル参照と申告したアップロード時刻を受け取り、画像付き登録・通知予定・期限を確認する。原仕様の画像取得・選択との関連を追跡する。 出動場所は救急隊の模擬住所を登録時に事案へ写す。端末の位置取得や住所変換は行わない。

残る条件: 自動時計・実アップロード時刻の保証・認可・全経路の遮断・専用再起動画面は未実現。画像は模擬SVGで、保存データは削除しない。GAP-04を参照。 写真アプリ・カメラからの実取得、候補サムネイル、候補からの最終選択は未実装（SPEC-R93〜96・GAP-03）。入力ファイル一覧の保持をこれらの充足としない。 DEC-17の画面契約に関連づけるが、登録前後の専用遷移・状態別詳細・地図リンク・画像拡大の実現とは扱わない。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-23でSPEC-R136・SPEC-R138・SPEC-R139・SPEC-R140・SPEC-R141・SPEC-R142へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-V01 患者・マスタの登録入口

[YAML原本](../assurance/capabilities/CAP-V01.yaml) · 閲覧・入口 · 実験用追加

入口: operation-entry  / 定義: operation-entry

対応・関連仕様:

検証: CHECK-D-001 CHECK-T-001

PF-01を選んで患者・各マスタ登録を始める実験用の共通入口。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-V02 搬送先調整中（氏名・生年月日を省いた射影）

[YAML原本](../assurance/capabilities/CAP-V02.yaml) · 閲覧・入口 · 原仕様に対応

入口: coordinating-cases  / 定義: coordinating-cases

対応・関連仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [SPEC-R111](../catalog/specifications/SPEC-R111.yaml) [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) [SPEC-R17](../catalog/specifications/SPEC-R17.yaml)

検証: CHECK-D-001 CHECK-T-001 CHECK-FC-020

調整中の事案を表示する。認証・管理者の閲覧制限・48時間の非表示は未実現。 登録済みの出動場所を模擬値として表示する。参加医療機関別の期限付き表示はCAP-V14/15で扱う。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-17の画面契約に関連づけるが、登録前後の専用遷移・状態別詳細・地図リンク・画像拡大の実現とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-21の患者入力変更禁止は、既存操作の更新対象の限定だけでは充足せず、全編集経路の認可が未接続。 DEC-23でSPEC-R144・SPEC-R146へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。 出動場所の表示から地図への遷移は未接続。

### CAP-V03 指定医療機関の受入確定（認可ではない）

[YAML原本](../assurance/capabilities/CAP-V03.yaml) · 閲覧・入口 · 原仕様に対応

入口: accepted-cases  / 定義: accepted-cases

対応・関連仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) [SPEC-R17](../catalog/specifications/SPEC-R17.yaml)

検証: CHECK-D-001 CHECK-T-001 CHECK-FC-020

確定済みの事案を表示する。病院による絞込みは認証・アクセス制御ではない。 登録済みの出動場所を模擬値として表示する。参加医療機関別の期限付き表示はCAP-V14/15で扱う。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-17の画面契約に関連づけるが、登録前後の専用遷移・状態別詳細・地図リンク・画像拡大の実現とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。 DEC-21の患者入力変更禁止は、既存操作の更新対象の限定だけでは充足せず、全編集経路の認可が未接続。 DEC-23でSPEC-R144・SPEC-R146へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。 出動場所の表示から地図への遷移は未接続。

### CAP-V04 受入可否回答

[YAML原本](../assurance/capabilities/CAP-V04.yaml) · 閲覧・入口 · 原仕様に対応

入口: all-responses  / 定義: all-responses

対応・関連仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml)

検証: CHECK-D-001 CHECK-T-001

事案・医療機関別の回答を表示し、回答の変更対象を選ぶ。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-18の一覧・検索・対応状況と関連づけるが、患者番号末尾検索、自院の回答の結合、定期リロード、専用の詳細遷移・現在の対応状況の表示は未実現。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。

### CAP-V05 通知の模擬記録

[YAML原本](../assurance/capabilities/CAP-V05.yaml) · 閲覧・入口 · 実験用追加

入口: case-notifications  / 定義: case-notifications

対応・関連仕様: [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) [SPEC-R147](../catalog/specifications/SPEC-R147.yaml)

検証: CHECK-D-001 CHECK-T-001 CHECK-FC-020

実配信の代わりに宛先・内容の模擬記録を観察する実験用一覧。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。 DEC-17の画面契約に関連づけるが、登録前後の専用遷移・状態別詳細・地図リンク・画像拡大の実現とは扱わない。 DEC-23でSPEC-R142・SPEC-R143・SPEC-R145・SPEC-R147へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-V06 医療機関マスタ

[YAML原本](../assurance/capabilities/CAP-V06.yaml) · 閲覧・入口 · 原仕様に対応

入口: all-hospitals  / 定義: all-hospitals

対応・関連仕様: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml)

検証: CHECK-D-001 CHECK-T-001

医療機関マスタを閲覧し保守対象を選ぶ。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-V07 二次医療圏

[YAML原本](../assurance/capabilities/CAP-V07.yaml) · 閲覧・入口 · 実験用追加

入口: medical-area-master  / 定義: medical-area-master

対応・関連仕様:

検証: CHECK-D-001 CHECK-T-001

通知先選択の候補を整える実験用の医療圏マスタ一覧。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-V08 救急隊通知先

[YAML原本](../assurance/capabilities/CAP-V08.yaml) · 閲覧・入口 · 原仕様に対応

入口: emergency-phone-master  / 定義: emergency-phone-master

対応・関連仕様: [SPEC-R42](../catalog/specifications/SPEC-R42.yaml)

検証: CHECK-D-001 CHECK-T-001

救急隊通知先を閲覧し保守対象を選ぶ。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-V09 医療機関通知先

[YAML原本](../assurance/capabilities/CAP-V09.yaml) · 閲覧・入口 · 原仕様に対応

入口: hospital-phone-master  / 定義: hospital-phone-master

対応・関連仕様: [SPEC-R44](../catalog/specifications/SPEC-R44.yaml)

検証: CHECK-D-001 CHECK-T-001

医療機関通知先を閲覧し保守対象を選ぶ。

残る条件: 専用の原画面や実際の権限制御の再現とは区別する。適合判定と残る差異は仕様ごとの評価台帳を参照する。参照の存在だけで充足とは扱わない。

### CAP-V10 医療機関ユーザー台帳

[YAML原本](../assurance/capabilities/CAP-V10.yaml) · 閲覧・入口 · 原仕様に対応

入口: hospital-user-master  / 定義: hospital-user-master

対応・関連仕様: [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) [SPEC-R48](../catalog/specifications/SPEC-R48.yaml)

検証: CHECK-S-001 CHECK-S-004 CHECK-S-007 CHECK-S-013

保守する対象を一覧から選び、保存値と関連する要求を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。

### CAP-V11 救急隊QRレコード

[YAML原本](../assurance/capabilities/CAP-V11.yaml) · 閲覧・入口 · 原仕様に対応

入口: emergency-qr-master  / 定義: emergency-qr-master

対応・関連仕様: [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)

検証: CHECK-S-001 CHECK-S-015 CHECK-S-017 CHECK-S-024 CHECK-FC-020

保守する対象を一覧から選び、保存値と関連する要求を確認する。

残る条件: 実認証・管理者権限・QR生成読取と台帳の保守を区別する。参照中削除の拒否と画像ファイルを残す扱いはDEC-10の実験条件。判定は仕様ごとの評価台帳で確認する。 DEC-23でSPEC-R137へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-V12 事案の48時間公開範囲

[YAML原本](../assurance/capabilities/CAP-V12.yaml) · 閲覧・入口 · 原仕様に対応

入口: time-case-candidates  / 定義: time-case-candidates

対応・関連仕様: [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml)

検証: CHECK-TM-020 CHECK-TM-022 CHECK-TM-024 CHECK-TM-026 CHECK-TM-028 CHECK-FC-020

申告時刻による期限付き操作、またはcare-dashboardの期限フィルタによる公開範囲を確認する。候補ビュー単体にはフィルタを適用しない。

残る条件: 自動時計・実アップロード時刻の保証・認可・全経路の遮断・専用再起動画面は未実現。画像は模擬SVGで、保存データは削除しない。GAP-04を参照。 DEC-23でSPEC-R146へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

### CAP-V13 画像の10分公開範囲

[YAML原本](../assurance/capabilities/CAP-V13.yaml) · 閲覧・入口 · 原仕様に対応

入口: time-image-candidates  / 定義: time-image-candidates

対応・関連仕様: [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) [SPEC-R108](../catalog/specifications/SPEC-R108.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml)

検証: CHECK-TM-013 CHECK-TM-015 CHECK-TM-017 CHECK-TM-018

申告時刻による期限付き操作、またはcare-dashboardの期限フィルタによる公開範囲を確認する。候補ビュー単体にはフィルタを適用しない。

残る条件: 自動時計・実アップロード時刻の保証・認可・全経路の遮断・専用再起動画面は未実現。画像は模擬SVGで、保存データは削除しない。GAP-04を参照。 DEC-17の画面契約に関連づけるが、登録前後の専用遷移・状態別詳細・地図リンク・画像拡大の実現とは扱わない。 DEC-19の実行ボタンとの対応は、原画面のボタン配置・確認段階・表示連動・共通の戻りやエラー案内の実現ではない。取り下げの原文表記はDEC-04の判断待ちを維持する。 DEC-20の入口/共通遷移との対応は、認証・ログアウト・ポリシーリンクを実装した意味ではない。

### CAP-V14 参加医療機関別の搬送先調整中

[YAML原本](../assurance/capabilities/CAP-V14.yaml) · 閲覧・入口 · 原仕様に対応

入口: participant-coordinating  / 定義: participant-coordinating

対応・関連仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml)

検証: CHECK-PV-001 CHECK-PV-002 CHECK-PV-003 CHECK-PV-004 CHECK-PV-007 CHECK-PV-008 CHECK-PV-010 CHECK-PV-012 CHECK-PV-013

通知の有無を問わず参加医療機関ごとに調整中の事案を表示する。搬送調整の業務で登録から48時間未満の行を表示。入力が空欄なら全院比較。

残る条件: 閲覧元は入力値であり、ログイン・所属確認・原本の認可は未接続。候補ビュー単体は期限で絞らない。ホーム・メニュー、原画面の全項目や自院の回答欄、定期更新の実現は含まない。

### CAP-V15 参加医療機関別の自院受入確定

[YAML原本](../assurance/capabilities/CAP-V15.yaml) · 閲覧・入口 · 原仕様に対応

入口: participant-confirmed  / 定義: participant-confirmed

対応・関連仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R112](../catalog/specifications/SPEC-R112.yaml)

検証: CHECK-PV-007 CHECK-PV-008 CHECK-PV-010 CHECK-PV-012 CHECK-PV-013

確定先を閲覧元とする事案を表示する。搬送調整の業務で登録から48時間未満の行を表示。入力が空欄なら全院比較。

残る条件: 閲覧元は入力値であり、ログイン・所属確認・原本の認可は未接続。候補ビュー単体は期限で絞らない。ホーム・メニュー、原画面の全項目や自院の回答欄、定期更新の実現は含まない。


## 仕様・出典・評価への逆引き

1行は操作・閲覧と仕様の組です。行数を仕様数や適合率の分母に使いません。

実行記録は各評価のYAMLから辿れます。

| 機能 | 仕様 | 要求 | 出典箇所 | 判定 | 評価・差異 |
|---|---|---|---|---|---|
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) | 登録時に一意の患者番号を自動採番する。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 充足 | [AS-R01](../assurance/assessments/AS-R01.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) | 登録時に一意の患者番号を自動採番する。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 充足 | [AS-R01](../assurance/assessments/AS-R01.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | 登録時の状態を搬送先調整中にする。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 充足 | [AS-R02](../assurance/assessments/AS-R02.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | 登録時の状態を搬送先調整中にする。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 充足 | [AS-R02](../assurance/assessments/AS-R02.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R03](../catalog/specifications/SPEC-R03.yaml) | 存在しない日付の入力を拒否する。 | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml)  | 充足 | [AS-R03](../assurance/assessments/AS-R03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R03](../catalog/specifications/SPEC-R03.yaml) | 存在しない日付の入力を拒否する。 | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml)  | 充足 | [AS-R03](../assurance/assessments/AS-R03.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 医療機関は対象患者に自院の受入可否回答を登録する。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-REPORT-P04-05](../catalog/fragments/FR-REPORT-P04-05.yaml)  | 充足 | [AS-R04](../assurance/assessments/AS-R04.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 医療機関は対象患者に自院の受入可否回答を登録する。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-REPORT-P04-05](../catalog/fragments/FR-REPORT-P04-05.yaml)  | 充足 | [AS-R04](../assurance/assessments/AS-R04.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | 自院の回答を受入可から不可、または不可から可へ更新する。 | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 充足 | [AS-R05](../assurance/assessments/AS-R05.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | 自院の回答を受入可から不可、または不可から可へ更新する。 | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 充足 | [AS-R05](../assurance/assessments/AS-R05.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) | 登録済みと同じ回答を選んでも回答レコードを更新しない。 | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 充足 | [AS-R06](../assurance/assessments/AS-R06.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) | 登録済みと同じ回答を選んでも回答レコードを更新しない。 | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 充足 | [AS-R06](../assurance/assessments/AS-R06.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 救急隊と電話で合意した後に受入確定を登録する。 | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-REPORT-P04-05](../catalog/fragments/FR-REPORT-P04-05.yaml) [FR-REPORT-P20-02](../catalog/fragments/FR-REPORT-P20-02.yaml) [FR-REPORT-P20-06](../catalog/fragments/FR-REPORT-P20-06.yaml) [FR-REPORT-P20-08](../catalog/fragments/FR-REPORT-P20-08.yaml)  | 部分充足 | [AS-R07](../assurance/assessments/AS-R07.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 電話照会を基本ルートとし、事前の受入可否回答なしでも確定できる。 | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-SRC-04-01](../catalog/fragments/FR-SRC-04-01.yaml)  | 充足 | [AS-R08](../assurance/assessments/AS-R08.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 受入確定で搬送先確定の状態と確定した医療機関を記録する。 | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml)  | 充足 | [AS-R09](../assurance/assessments/AS-R09.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | 取り下げで搬送先調整中へ戻し、搬送先を空にする。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 充足 | [AS-R10](../assurance/assessments/AS-R10.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | 登録完了画面に、プラットフォームへ登録した情報と採番された患者番号を表示する。 | [FR-F-1-1-2-14](../catalog/fragments/FR-F-1-1-2-14.yaml) [FR-F-1-1-2-15](../catalog/fragments/FR-F-1-1-2-15.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R100](../assurance/assessments/AS-R100.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | 登録完了画面に、プラットフォームへ登録した情報と採番された患者番号を表示する。 | [FR-F-1-1-2-14](../catalog/fragments/FR-F-1-1-2-14.yaml) [FR-F-1-1-2-15](../catalog/fragments/FR-F-1-1-2-15.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R100](../assurance/assessments/AS-R100.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) | 登録完了画面に、患者登録通知を送信した医療機関の一覧画面へ遷移するリンクを表示する。 | [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R101](../assurance/assessments/AS-R101.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) | 登録完了画面に、患者登録通知を送信した医療機関の一覧画面へ遷移するリンクを表示する。 | [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R101](../assurance/assessments/AS-R101.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) | 登録完了画面に、患者登録通知を送信した医療機関の一覧画面へ遷移するリンクを表示する。 | [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R101](../assurance/assessments/AS-R101.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) | 入力時に選んだ二次医療圏に属し、患者登録通知の通知先となる医療機関名を一覧表示する。 | [FR-F-1-1-2-17](../catalog/fragments/FR-F-1-1-2-17.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R102](../assurance/assessments/AS-R102.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) | 入力時に選んだ二次医療圏に属し、患者登録通知の通知先となる医療機関名を一覧表示する。 | [FR-F-1-1-2-17](../catalog/fragments/FR-F-1-1-2-17.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R102](../assurance/assessments/AS-R102.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) | 入力時に選んだ二次医療圏に属し、患者登録通知の通知先となる医療機関名を一覧表示する。 | [FR-F-1-1-2-17](../catalog/fragments/FR-F-1-1-2-17.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R102](../assurance/assessments/AS-R102.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R103](../catalog/specifications/SPEC-R103.yaml) | 画面遷移図に従い、登録完了画面の「完了」から患者情報入力画面へ戻る。 | [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R103](../assurance/assessments/AS-R103.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R103](../catalog/specifications/SPEC-R103.yaml) | 画面遷移図に従い、登録完了画面の「完了」から患者情報入力画面へ戻る。 | [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R103](../assurance/assessments/AS-R103.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 搬送先調整中の患者詳細では、患者番号・状態・登録日時・年齢・性別・出動場所・主訴等・意識レベル・バイタル・救急隊・車両番号を表示し、氏名・生年月日は表示しない。 | [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-REPORT-P14-09](../catalog/fragments/FR-REPORT-P14-09.yaml) [FR-REPORT-P20-07](../catalog/fragments/FR-REPORT-P20-07.yaml)  | 未充足 | [AS-R104](../assurance/assessments/AS-R104.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院が受入確定した患者の詳細には、調整中の詳細項目に加えて氏名・生年月日を表示する。 | [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-REPORT-P14-09](../catalog/fragments/FR-REPORT-P14-09.yaml) [FR-REPORT-P20-03](../catalog/fragments/FR-REPORT-P20-03.yaml) [FR-REPORT-P20-09](../catalog/fragments/FR-REPORT-P20-09.yaml)  | 未充足 | [AS-R105](../assurance/assessments/AS-R105.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) | 患者詳細の出動場所にGoogleMapのハイパーリンクを設ける。出動場所はGPS由来の目安として扱う。 | [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml)  | 未充足 | [AS-R106](../assurance/assessments/AS-R106.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) | 患者詳細の出動場所にGoogleMapのハイパーリンクを設ける。出動場所はGPS由来の目安として扱う。 | [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml)  | 未充足 | [AS-R106](../assurance/assessments/AS-R106.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) | 患者詳細に紐づく登録済み画像をサムネイル表示し、押下すると画像拡大表示画面を開く。 | [FR-F-1-2-5-6](../catalog/fragments/FR-F-1-2-5-6.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml)  | 未充足 | [AS-R107](../assurance/assessments/AS-R107.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R108](../catalog/specifications/SPEC-R108.yaml) | 患者に紐づく画像を、同一タブ内でページ遷移して拡大表示する。 | [FR-F-1-2-5-7](../catalog/fragments/FR-F-1-2-5-7.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml)  | 未充足 | [AS-R108](../assurance/assessments/AS-R108.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 医療機関サイトのホームとナビゲーションから、状態が搬送先調整中の患者一覧を開く。実証参加医療機関は、登録通知がなくても調整中の患者を確認できる。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-REPORT-P14-07](../catalog/fragments/FR-REPORT-P14-07.yaml) [FR-DRAFT-P09-03](../catalog/fragments/FR-DRAFT-P09-03.yaml)  | 部分充足 | [AS-R109](../assurance/assessments/AS-R109.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V14](../assurance/capabilities/CAP-V14.yaml) | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 医療機関サイトのホームとナビゲーションから、状態が搬送先調整中の患者一覧を開く。実証参加医療機関は、登録通知がなくても調整中の患者を確認できる。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-REPORT-P14-07](../catalog/fragments/FR-REPORT-P14-07.yaml) [FR-DRAFT-P09-03](../catalog/fragments/FR-DRAFT-P09-03.yaml)  | 部分充足 | [AS-R109](../assurance/assessments/AS-R109.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V15](../assurance/capabilities/CAP-V15.yaml) | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 医療機関サイトのホームとナビゲーションから、状態が搬送先調整中の患者一覧を開く。実証参加医療機関は、登録通知がなくても調整中の患者を確認できる。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-REPORT-P14-07](../catalog/fragments/FR-REPORT-P14-07.yaml) [FR-DRAFT-P09-03](../catalog/fragments/FR-DRAFT-P09-03.yaml)  | 部分充足 | [AS-R109](../assurance/assessments/AS-R109.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) | 確定した医療機関だけが受入確定を取り下げる。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 部分充足 | [AS-R11](../assurance/assessments/AS-R11.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 調整中一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・自院の受入可否回答を表示する。未回答の場合は一覧の回答欄を空欄とする。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R110](../assurance/assessments/AS-R110.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 調整中一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・自院の受入可否回答を表示する。未回答の場合は一覧の回答欄を空欄とする。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R110](../assurance/assessments/AS-R110.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V14](../assurance/capabilities/CAP-V14.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 調整中一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・自院の受入可否回答を表示する。未回答の場合は一覧の回答欄を空欄とする。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R110](../assurance/assessments/AS-R110.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R111](../catalog/specifications/SPEC-R111.yaml) | 調整中一覧を継続して開いている間、可能な限り最新の状態を表示するため定期的に自動リロードする。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R111](../assurance/assessments/AS-R111.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) | ナビゲーションから自院が受入確定した患者一覧を開き、受入確定した医療機関が自院である患者を表示する。 | [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml)  | 部分充足 | [AS-R112](../assurance/assessments/AS-R112.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V15](../assurance/capabilities/CAP-V15.yaml) | [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) | ナビゲーションから自院が受入確定した患者一覧を開き、受入確定した医療機関が自院である患者を表示する。 | [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml)  | 部分充足 | [AS-R112](../assurance/assessments/AS-R112.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) | 自院確定一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊を表示する。 | [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml)  | 未充足 | [AS-R113](../assurance/assessments/AS-R113.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) | 医療機関サイトのヘッダーから患者番号を入力して検索する。簡易ガイドでは患者番号の末尾の数字による検索を案内する。 | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R114](../assurance/assessments/AS-R114.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) | 医療機関サイトのヘッダーから患者番号を入力して検索する。簡易ガイドでは患者番号の末尾の数字による検索を案内する。 | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R114](../assurance/assessments/AS-R114.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) | 検索結果一覧に患者番号・状態・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・搬送先医療機関を表示する。 | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml)  | 未充足 | [AS-R115](../assurance/assessments/AS-R115.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) | 検索結果一覧に患者番号・状態・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・搬送先医療機関を表示する。 | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml)  | 未充足 | [AS-R115](../assurance/assessments/AS-R115.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | 調整中一覧・自院確定一覧・検索結果一覧の患者番号を押すと、選んだ患者の詳細画面へ遷移する。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R116](../assurance/assessments/AS-R116.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | 調整中一覧・自院確定一覧・検索結果一覧の患者番号を押すと、選んだ患者の詳細画面へ遷移する。 | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml)  | 未充足 | [AS-R116](../assurance/assessments/AS-R116.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) | 対象患者に紐づく受入可否レコードを一覧表示し、自院の回答と他院の回答をともに参照する。 | [FR-F-1-2-5-8](../catalog/fragments/FR-F-1-2-5-8.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R117](../assurance/assessments/AS-R117.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) | 患者詳細の「すべて表示」から、その患者の受入可否一覧へ進む。 | [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R118](../assurance/assessments/AS-R118.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R119](../assurance/assessments/AS-R119.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | SMS受信先が+の場合、救急隊への通知を送らない。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 充足 | [AS-R12](../assurance/assessments/AS-R12.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R120](../assurance/assessments/AS-R120.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 搬送先調整中の患者詳細に「受入可」「受入不可」ボタンを配置する。初回回答と登録済み回答の更新を、対象患者・自院の回答の有無で区別する。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R121](../assurance/assessments/AS-R121.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 搬送先調整中の患者詳細に「受入可」「受入不可」ボタンを配置する。初回回答と登録済み回答の更新を、対象患者・自院の回答の有無で区別する。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R121](../assurance/assessments/AS-R121.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 搬送先調整中の患者詳細に「受入可」「受入不可」ボタンを配置する。初回回答と登録済み回答の更新を、対象患者・自院の回答の有無で区別する。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R121](../assurance/assessments/AS-R121.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | 自院の受入可否を登録又は変更したとき、患者詳細の現在の対応状況を「受入可」又は「受入不可」に更新する。同じ回答の再押下では回答レコードを更新しない。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 未充足 | [AS-R122](../assurance/assessments/AS-R122.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | 自院の受入可否を登録又は変更したとき、患者詳細の現在の対応状況を「受入可」又は「受入不可」に更新する。同じ回答の再押下では回答レコードを更新しない。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 未充足 | [AS-R122](../assurance/assessments/AS-R122.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | 自院の受入可否を登録又は変更したとき、患者詳細の現在の対応状況を「受入可」又は「受入不可」に更新する。同じ回答の再押下では回答レコードを更新しない。 | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml)  | 未充足 | [AS-R122](../assurance/assessments/AS-R122.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) | 調整中の患者詳細の「受入確定」ボタンから、受入確定を登録するか確認する受入確定登録画面を開く。 | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R123](../assurance/assessments/AS-R123.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) | 調整中の患者詳細の「受入確定」ボタンから、受入確定を登録するか確認する受入確定登録画面を開く。 | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml)  | 未充足 | [AS-R123](../assurance/assessments/AS-R123.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | 受入確定登録画面で「救急隊と電話し受入確定」を押下して確定し、患者詳細の現在の対応状況を「受入確定」に更新する。 | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-REPORT-P20-08](../catalog/fragments/FR-REPORT-P20-08.yaml)  | 未充足 | [AS-R124](../assurance/assessments/AS-R124.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) | 自院が受入確定した患者詳細に「受入確定の取り下げ」ボタンを配置し、取り下げるかを確認する画面を開く。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R125](../assurance/assessments/AS-R125.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) | 自院が受入確定した患者詳細に「受入確定の取り下げ」ボタンを配置し、取り下げるかを確認する画面を開く。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R125](../assurance/assessments/AS-R125.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) | 受入確定を取り下げた後、現在の対応状況を自院の回答登録状況に合わせて「受入可否未回答」「受入可」「受入不可」に更新する。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R126](../assurance/assessments/AS-R126.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) | 受入確定を取り下げた後、現在の対応状況を自院の回答登録状況に合わせて「受入可否未回答」「受入可」「受入不可」に更新する。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml)  | 未充足 | [AS-R126](../assurance/assessments/AS-R126.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R127](../assurance/assessments/AS-R127.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R127](../assurance/assessments/AS-R127.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R127](../assurance/assessments/AS-R127.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R127](../assurance/assessments/AS-R127.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R127](../assurance/assessments/AS-R127.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 未充足 | [AS-R127](../assurance/assessments/AS-R127.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | 医療機関サイトURLからログイン状態では搬送先調整中の患者一覧（ホーム）、ログアウト状態ではログイン画面へ進む。ログイン押下後は二要素認証の完了時にホームへ遷移する。 | [FR-F-1-2-4-1](../catalog/fragments/FR-F-1-2-4-1.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R128](../assurance/assessments/AS-R128.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 部分充足 | [AS-R13](../assurance/assessments/AS-R13.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) | 患者情報登録Webフォームのフッターに、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。 | [FR-F-2-4-2-1](../catalog/fragments/FR-F-2-4-2-1.yaml) [FR-SCREEN-POLICY](../catalog/fragments/FR-SCREEN-POLICY.yaml)  | 未充足 | [AS-R132](../assurance/assessments/AS-R132.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A25](../assurance/capabilities/CAP-A25.yaml) | [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) | 患者情報登録Webフォームのフッターに、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。 | [FR-F-2-4-2-1](../catalog/fragments/FR-F-2-4-2-1.yaml) [FR-SCREEN-POLICY](../catalog/fragments/FR-SCREEN-POLICY.yaml)  | 未充足 | [AS-R132](../assurance/assessments/AS-R132.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) | 患者情報登録Webフォームのフッターに、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。 | [FR-F-2-4-2-1](../catalog/fragments/FR-F-2-4-2-1.yaml) [FR-SCREEN-POLICY](../catalog/fragments/FR-SCREEN-POLICY.yaml)  | 未充足 | [AS-R132](../assurance/assessments/AS-R132.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml)  | 未充足 | [AS-R134](../assurance/assessments/AS-R134.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml)  | 未充足 | [AS-R135](../assurance/assessments/AS-R135.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml)  | 未充足 | [AS-R135](../assurance/assessments/AS-R135.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml)  | 未充足 | [AS-R135](../assurance/assessments/AS-R135.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml)  | 未充足 | [AS-R135](../assurance/assessments/AS-R135.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml)  | 未充足 | [AS-R135](../assurance/assessments/AS-R135.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml)  | 未充足 | [AS-R135](../assurance/assessments/AS-R135.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | 救急隊はログインを行わずに患者情報登録Webフォームへアクセスできる。 | [FR-F-1-1-1-1](../catalog/fragments/FR-F-1-1-1-1.yaml)  | 未充足 | [AS-R136](../assurance/assessments/AS-R136.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | 救急隊はログインを行わずに患者情報登録Webフォームへアクセスできる。 | [FR-F-1-1-1-1](../catalog/fragments/FR-F-1-1-1-1.yaml)  | 未充足 | [AS-R136](../assurance/assessments/AS-R136.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A21](../assurance/capabilities/CAP-A21.yaml) | [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | 救急車車両番号に対応するQRコードを紙媒体で、その車両番号が一致する救急車へ配置する。 | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml)  | 未充足 | [AS-R137](../assurance/assessments/AS-R137.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-A22](../assurance/capabilities/CAP-A22.yaml) | [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | 救急車車両番号に対応するQRコードを紙媒体で、その車両番号が一致する救急車へ配置する。 | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml)  | 未充足 | [AS-R137](../assurance/assessments/AS-R137.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-V11](../assurance/capabilities/CAP-V11.yaml) | [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | 救急車車両番号に対応するQRコードを紙媒体で、その車両番号が一致する救急車へ配置する。 | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml)  | 未充足 | [AS-R137](../assurance/assessments/AS-R137.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | 患者情報入力画面のSMS受信用電話番号は入力必須の電話番号型・ハイフンなしとし、別機能に明記されたエラー回避文字列「+」を例外として扱う。 | [FR-F-1-1-2-4](../catalog/fragments/FR-F-1-1-2-4.yaml) [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml)  | 未充足 | [AS-R138](../assurance/assessments/AS-R138.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | 患者情報入力画面のSMS受信用電話番号は入力必須の電話番号型・ハイフンなしとし、別機能に明記されたエラー回避文字列「+」を例外として扱う。 | [FR-F-1-1-2-4](../catalog/fragments/FR-F-1-1-2-4.yaml) [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml)  | 未充足 | [AS-R138](../assurance/assessments/AS-R138.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) | SMS受信用電話番号が通知先マスタにない場合、患者情報入力画面にエラーメッセージを表示する。「+」の入力ではこのエラーを表示しない。 | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml)  | 未充足 | [AS-R139](../assurance/assessments/AS-R139.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) | SMS受信用電話番号が通知先マスタにない場合、患者情報入力画面にエラーメッセージを表示する。「+」の入力ではこのエラーを表示しない。 | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml)  | 未充足 | [AS-R139](../assurance/assessments/AS-R139.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 確定後は確定した医療機関だけが患者情報を参照できる。 | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml)  | 部分充足 | [AS-R14](../assurance/assessments/AS-R14.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 確定後は確定した医療機関だけが患者情報を参照できる。 | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml)  | 部分充足 | [AS-R14](../assurance/assessments/AS-R14.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V14](../assurance/capabilities/CAP-V14.yaml) | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 確定後は確定した医療機関だけが患者情報を参照できる。 | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml)  | 部分充足 | [AS-R14](../assurance/assessments/AS-R14.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V15](../assurance/capabilities/CAP-V15.yaml) | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 確定後は確定した医療機関だけが患者情報を参照できる。 | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml)  | 部分充足 | [AS-R14](../assurance/assessments/AS-R14.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) | 無効な生年月日、無効なEVMの数字3桁、SMS受信用電話番号の未入力がある場合、患者情報入力画面にエラーを表示し、入力内容確認画面へ遷移しない。 | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml)  | 未充足 | [AS-R140](../assurance/assessments/AS-R140.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) | 無効な生年月日、無効なEVMの数字3桁、SMS受信用電話番号の未入力がある場合、患者情報入力画面にエラーを表示し、入力内容確認画面へ遷移しない。 | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml)  | 未充足 | [AS-R140](../assurance/assessments/AS-R140.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) | 患者情報入力画面から入力内容確認画面に遷移するときに端末GPSから位置情報を取得し、目安の出動場所として患者情報に記録する。 | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml)  | 未充足 | [AS-R141](../assurance/assessments/AS-R141.yaml) [GAP-05](../assurance/gaps/GAP-05.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) | 患者情報入力画面から入力内容確認画面に遷移するときに端末GPSから位置情報を取得し、目安の出動場所として患者情報に記録する。 | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml)  | 未充足 | [AS-R141](../assurance/assessments/AS-R141.yaml) [GAP-05](../assurance/gaps/GAP-05.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | 患者登録完了SMSに、患者番号、登録日時、通知先医療機関一覧へのリンク、年齢、性別、主訴・その他既往歴等を含める。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml)  | 未充足 | [AS-R142](../assurance/assessments/AS-R142.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | 患者登録完了SMSに、患者番号、登録日時、通知先医療機関一覧へのリンク、年齢、性別、主訴・その他既往歴等を含める。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml)  | 未充足 | [AS-R142](../assurance/assessments/AS-R142.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | 患者登録完了SMSに、患者番号、登録日時、通知先医療機関一覧へのリンク、年齢、性別、主訴・その他既往歴等を含める。 | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml)  | 未充足 | [AS-R142](../assurance/assessments/AS-R142.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 受入可否回答レコードの登録または更新に伴う救急隊宛SMSに、患者番号、回答した医療機関、受入可否、回答日時を含める。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml)  | 未充足 | [AS-R143](../assurance/assessments/AS-R143.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 受入可否回答レコードの登録または更新に伴う救急隊宛SMSに、患者番号、回答した医療機関、受入可否、回答日時を含める。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml)  | 未充足 | [AS-R143](../assurance/assessments/AS-R143.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 受入可否回答レコードの登録または更新に伴う救急隊宛SMSに、患者番号、回答した医療機関、受入可否、回答日時を含める。 | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml)  | 未充足 | [AS-R143](../assurance/assessments/AS-R143.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) | 他の医療機関が受入確定した患者情報への不正な遷移等により参照できない場合、エラーメッセージを画面上に表示する。 | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml)  | 未充足 | [AS-R144](../assurance/assessments/AS-R144.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) | 他の医療機関が受入確定した患者情報への不正な遷移等により参照できない場合、エラーメッセージを画面上に表示する。 | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml)  | 未充足 | [AS-R144](../assurance/assessments/AS-R144.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定登録時の救急隊宛SMSに、患者番号、受入確定した医療機関、受入確定の登録日時を含める。 | [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml)  | 未充足 | [AS-R145](../assurance/assessments/AS-R145.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定登録時の救急隊宛SMSに、患者番号、受入確定した医療機関、受入確定の登録日時を含める。 | [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml)  | 未充足 | [AS-R145](../assurance/assessments/AS-R145.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 保留 | [AS-R146](../assurance/assessments/AS-R146.yaml) [GAP-23](../assurance/gaps/GAP-23.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 保留 | [AS-R146](../assurance/assessments/AS-R146.yaml) [GAP-23](../assurance/gaps/GAP-23.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 保留 | [AS-R146](../assurance/assessments/AS-R146.yaml) [GAP-23](../assurance/gaps/GAP-23.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V12](../assurance/capabilities/CAP-V12.yaml) | [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 保留 | [AS-R146](../assurance/assessments/AS-R146.yaml) [GAP-23](../assurance/gaps/GAP-23.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) | 受入確定取り下げ時の救急隊宛SMSに、患者番号、受入確定を取り下げた医療機関、取り下げ日時を含める。 | [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 未充足 | [AS-R147](../assurance/assessments/AS-R147.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) | 受入確定取り下げ時の救急隊宛SMSに、患者番号、受入確定を取り下げた医療機関、取り下げ日時を含める。 | [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml)  | 未充足 | [AS-R147](../assurance/assessments/AS-R147.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A24](../assurance/capabilities/CAP-A24.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V12](../assurance/capabilities/CAP-V12.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V14](../assurance/capabilities/CAP-V14.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V15](../assurance/capabilities/CAP-V15.yaml) | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間経過した事案を医療機関へ非表示にする。 | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)  | 部分充足 | [AS-R15](../assurance/assessments/AS-R15.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | 最初の画像のアップロードから10分が経過した後の次へ・登録操作ではフォーム再起動を求める。 | [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml)  | 部分充足 | [AS-R16](../assurance/assessments/AS-R16.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A24](../assurance/capabilities/CAP-A24.yaml) | [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | 最初の画像のアップロードから10分が経過した後の次へ・登録操作ではフォーム再起動を求める。 | [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml)  | 部分充足 | [AS-R16](../assurance/assessments/AS-R16.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A25](../assurance/capabilities/CAP-A25.yaml) | [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | 最初の画像のアップロードから10分が経過した後の次へ・登録操作ではフォーム再起動を求める。 | [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml)  | 部分充足 | [AS-R16](../assurance/assessments/AS-R16.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | 最初の画像のアップロードから10分が経過した後の次へ・登録操作ではフォーム再起動を求める。 | [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml)  | 部分充足 | [AS-R16](../assurance/assessments/AS-R16.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 位置情報を自動取得し目安の出動場所を記録する。救急隊の手入力・修正を必要とせず、自動取得の誤差を許容した目安地点として扱う。 | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) [FR-DRAFT-P12-04](../catalog/fragments/FR-DRAFT-P12-04.yaml)  | 部分充足 | [AS-R17](../assurance/assessments/AS-R17.yaml) [GAP-05](../assurance/gaps/GAP-05.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 位置情報を自動取得し目安の出動場所を記録する。救急隊の手入力・修正を必要とせず、自動取得の誤差を許容した目安地点として扱う。 | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) [FR-DRAFT-P12-04](../catalog/fragments/FR-DRAFT-P12-04.yaml)  | 部分充足 | [AS-R17](../assurance/assessments/AS-R17.yaml) [GAP-05](../assurance/gaps/GAP-05.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 位置情報を自動取得し目安の出動場所を記録する。救急隊の手入力・修正を必要とせず、自動取得の誤差を許容した目安地点として扱う。 | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) [FR-DRAFT-P12-04](../catalog/fragments/FR-DRAFT-P12-04.yaml)  | 部分充足 | [AS-R17](../assurance/assessments/AS-R17.yaml) [GAP-05](../assurance/gaps/GAP-05.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 位置情報を自動取得し目安の出動場所を記録する。救急隊の手入力・修正を必要とせず、自動取得の誤差を許容した目安地点として扱う。 | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) [FR-DRAFT-P12-04](../catalog/fragments/FR-DRAFT-P12-04.yaml)  | 部分充足 | [AS-R17](../assurance/assessments/AS-R17.yaml) [GAP-05](../assurance/gaps/GAP-05.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | 2025-02-16の変更後は、生年月日から年齢を算出する。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 部分充足 | [AS-R18](../assurance/assessments/AS-R18.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | 2025-02-16の変更後は、生年月日から年齢を算出する。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 部分充足 | [AS-R18](../assurance/assessments/AS-R18.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | 2025-02-16の変更後は、生年月日から年齢を算出する。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 部分充足 | [AS-R18](../assurance/assessments/AS-R18.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | 2025-02-16の変更後は、生年月日から年齢を算出する。 | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)  | 部分充足 | [AS-R18](../assurance/assessments/AS-R18.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 医療機関向けサイトは知識認証と所有物認証でログインする。 | [FR-F-1-2-4-1](../catalog/fragments/FR-F-1-2-4-1.yaml) [FR-SRC-02-16](../catalog/fragments/FR-SRC-02-16.yaml) [FR-SRC-05-01](../catalog/fragments/FR-SRC-05-01.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) [FR-GUIDE-LOGIN](../catalog/fragments/FR-GUIDE-LOGIN.yaml) [FR-REPORT-P48-03](../catalog/fragments/FR-REPORT-P48-03.yaml) [FR-REPORT-P04-07](../catalog/fragments/FR-REPORT-P04-07.yaml)  | 未充足 | [AS-R21](../assurance/assessments/AS-R21.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 医療機関向けサイトは知識認証と所有物認証でログインする。 | [FR-F-1-2-4-1](../catalog/fragments/FR-F-1-2-4-1.yaml) [FR-SRC-02-16](../catalog/fragments/FR-SRC-02-16.yaml) [FR-SRC-05-01](../catalog/fragments/FR-SRC-05-01.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) [FR-GUIDE-LOGIN](../catalog/fragments/FR-GUIDE-LOGIN.yaml) [FR-REPORT-P48-03](../catalog/fragments/FR-REPORT-P48-03.yaml) [FR-REPORT-P04-07](../catalog/fragments/FR-REPORT-P04-07.yaml)  | 未充足 | [AS-R21](../assurance/assessments/AS-R21.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) | +以外の受信電話番号は登録済みの救急隊通知先に限定する。 | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml)  | 充足 | [AS-R22](../assurance/assessments/AS-R22.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) | +以外の受信電話番号は登録済みの救急隊通知先に限定する。 | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml)  | 充足 | [AS-R22](../assurance/assessments/AS-R22.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) | 障害対応等に不可欠な場合を除き、管理者は患者情報を閲覧しない。 | [FR-SRC-08-02](../catalog/fragments/FR-SRC-08-02.yaml)  | 未充足 | [AS-R25](../assurance/assessments/AS-R25.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) | 障害対応等に不可欠な場合を除き、管理者は患者情報を閲覧しない。 | [FR-SRC-08-02](../catalog/fragments/FR-SRC-08-02.yaml)  | 未充足 | [AS-R25](../assurance/assessments/AS-R25.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R26](../catalog/specifications/SPEC-R26.yaml) | 取り下げの確認画面から操作の意味を識別できる。 | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml)  | 保留 | [AS-R26](../assurance/assessments/AS-R26.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | 選択した医療圏に属する医療機関の通知受信用番号を通知先とする。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml)  | 充足 | [AS-R27](../assurance/assessments/AS-R27.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | 選択した医療圏に属する医療機関の通知受信用番号を通知先とする。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml)  | 充足 | [AS-R27](../assurance/assessments/AS-R27.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | 選択した医療圏に属する医療機関の通知受信用番号を通知先とする。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml)  | 充足 | [AS-R27](../assurance/assessments/AS-R27.yaml) [GAP-08](../assurance/gaps/GAP-08.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | 患者番号・登録日時・年齢・性別・主訴等を通知本文に含める。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml)  | 充足 | [AS-R28](../assurance/assessments/AS-R28.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | 患者番号・登録日時・年齢・性別・主訴等を通知本文に含める。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml)  | 充足 | [AS-R28](../assurance/assessments/AS-R28.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | 患者番号・登録日時・年齢・性別・主訴等を通知本文に含める。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml)  | 充足 | [AS-R28](../assurance/assessments/AS-R28.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 患者登録を契機に医療機関の端末へSMSを送信する。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 未充足 | [AS-R29](../assurance/assessments/AS-R29.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 患者登録を契機に医療機関の端末へSMSを送信する。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 未充足 | [AS-R29](../assurance/assessments/AS-R29.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 患者登録を契機に医療機関の端末へSMSを送信する。 | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 未充足 | [AS-R29](../assurance/assessments/AS-R29.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) | 受入可と回答した他院へ確定・取り下げ通知を振り分ける。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml)  | 充足 | [AS-R30](../assurance/assessments/AS-R30.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) | 受入可と回答した他院へ確定・取り下げ通知を振り分ける。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml)  | 充足 | [AS-R30](../assurance/assessments/AS-R30.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R30](../catalog/specifications/SPEC-R30.yaml) | 受入可と回答した他院へ確定・取り下げ通知を振り分ける。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml)  | 充足 | [AS-R30](../assurance/assessments/AS-R30.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) | 患者番号・性別・年齢を通知本文へ含める。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml)  | 充足 | [AS-R31](../assurance/assessments/AS-R31.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) | 患者番号・性別・年齢を通知本文へ含める。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml)  | 充足 | [AS-R31](../assurance/assessments/AS-R31.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) | 患者番号・性別・年齢を通知本文へ含める。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml)  | 充足 | [AS-R31](../assurance/assessments/AS-R31.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | 他院への通知をSMSとサイト内通知で送信し、サイトのヘッダーから参照できる。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 未充足 | [AS-R32](../assurance/assessments/AS-R32.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | 他院への通知をSMSとサイト内通知で送信し、サイトのヘッダーから参照できる。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 未充足 | [AS-R32](../assurance/assessments/AS-R32.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-V05](../assurance/capabilities/CAP-V05.yaml) | [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | 他院への通知をSMSとサイト内通知で送信し、サイトのヘッダーから参照できる。 | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml)  | 未充足 | [AS-R32](../assurance/assessments/AS-R32.yaml) [GAP-02](../assurance/gaps/GAP-02.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | 氏名、日付型の生年月日、長文の主訴・既往歴を入力する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 充足 | [AS-R33](../assurance/assessments/AS-R33.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | 氏名、日付型の生年月日、長文の主訴・既往歴を入力する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 充足 | [AS-R33](../assurance/assessments/AS-R33.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | 性別を単一選択として入力する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 部分充足 | [AS-R34](../assurance/assessments/AS-R34.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | 性別を単一選択として入力する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 部分充足 | [AS-R34](../assurance/assessments/AS-R34.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) | 呼吸・脈拍・血圧の収縮期と拡張期・体温・SpO2を数値で保持する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 充足 | [AS-R35](../assurance/assessments/AS-R35.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) | 呼吸・脈拍・血圧の収縮期と拡張期・体温・SpO2を数値で保持する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 充足 | [AS-R35](../assurance/assessments/AS-R35.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | JCSの単一選択とGCSのEVM入力規則を備える。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 部分充足 | [AS-R36](../assurance/assessments/AS-R36.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | JCSの単一選択とGCSのEVM入力規則を備える。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 部分充足 | [AS-R36](../assurance/assessments/AS-R36.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) | バイタル入力を初期状態で非表示とし、表示とJCS/GCS方式を切り替える。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 未充足 | [AS-R37](../assurance/assessments/AS-R37.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) | バイタル入力を初期状態で非表示とし、表示とJCS/GCS方式を切り替える。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 未充足 | [AS-R37](../assurance/assessments/AS-R37.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) | 生年月日は和暦・西暦を選択して入力する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 未充足 | [AS-R38](../assurance/assessments/AS-R38.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) | 生年月日は和暦・西暦を選択して入力する。 | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml)  | 未充足 | [AS-R38](../assurance/assessments/AS-R38.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) | 実証参加医療機関が属する全二次医療圏を初期選択する。 | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml)  | 充足 | [AS-R39](../assurance/assessments/AS-R39.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) | 実証参加医療機関が属する全二次医療圏を初期選択する。 | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml)  | 充足 | [AS-R39](../assurance/assessments/AS-R39.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | QRコードの救急隊・車両を入力画面へ事前設定し編集できなくする。 | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-REPORT-P09-03](../catalog/fragments/FR-REPORT-P09-03.yaml) [FR-REPORT-P14-06](../catalog/fragments/FR-REPORT-P14-06.yaml)  | 部分充足 | [AS-R40](../assurance/assessments/AS-R40.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) [GAP-06](../assurance/gaps/GAP-06.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | QRコードの救急隊・車両を入力画面へ事前設定し編集できなくする。 | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-REPORT-P09-03](../catalog/fragments/FR-REPORT-P09-03.yaml) [FR-REPORT-P14-06](../catalog/fragments/FR-REPORT-P14-06.yaml)  | 部分充足 | [AS-R40](../assurance/assessments/AS-R40.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) [GAP-06](../assurance/gaps/GAP-06.yaml)  |
| [CAP-V11](../assurance/capabilities/CAP-V11.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | QRコードの救急隊・車両を入力画面へ事前設定し編集できなくする。 | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-REPORT-P09-03](../catalog/fragments/FR-REPORT-P09-03.yaml) [FR-REPORT-P14-06](../catalog/fragments/FR-REPORT-P14-06.yaml)  | 部分充足 | [AS-R40](../assurance/assessments/AS-R40.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml) [GAP-06](../assurance/gaps/GAP-06.yaml)  |
| [CAP-A12](../assurance/capabilities/CAP-A12.yaml) | [SPEC-R41](../catalog/specifications/SPEC-R41.yaml) | 管理者が救急隊通知受信用電話番号を登録する。 | [FR-F-2-3-1-1](../catalog/fragments/FR-F-2-3-1-1.yaml)  | 部分充足 | [AS-R41](../assurance/assessments/AS-R41.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A13](../assurance/capabilities/CAP-A13.yaml) | [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) | 管理者が通知先を参照・更新・削除する。 | [FR-F-2-3-2-1](../catalog/fragments/FR-F-2-3-2-1.yaml)  | 部分充足 | [AS-R42](../assurance/assessments/AS-R42.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A14](../assurance/capabilities/CAP-A14.yaml) | [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) | 管理者が通知先を参照・更新・削除する。 | [FR-F-2-3-2-1](../catalog/fragments/FR-F-2-3-2-1.yaml)  | 部分充足 | [AS-R42](../assurance/assessments/AS-R42.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-V08](../assurance/capabilities/CAP-V08.yaml) | [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) | 管理者が通知先を参照・更新・削除する。 | [FR-F-2-3-2-1](../catalog/fragments/FR-F-2-3-2-1.yaml)  | 部分充足 | [AS-R42](../assurance/assessments/AS-R42.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A15](../assurance/capabilities/CAP-A15.yaml) | [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) | 管理者が医療機関と電話番号を関連付けて登録する。 | [FR-F-2-3-3-1](../catalog/fragments/FR-F-2-3-3-1.yaml)  | 部分充足 | [AS-R43](../assurance/assessments/AS-R43.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A16](../assurance/capabilities/CAP-A16.yaml) | [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) | 管理者が医療機関通知先を参照・更新・削除する。 | [FR-F-2-3-4-1](../catalog/fragments/FR-F-2-3-4-1.yaml)  | 部分充足 | [AS-R44](../assurance/assessments/AS-R44.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A17](../assurance/capabilities/CAP-A17.yaml) | [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) | 管理者が医療機関通知先を参照・更新・削除する。 | [FR-F-2-3-4-1](../catalog/fragments/FR-F-2-3-4-1.yaml)  | 部分充足 | [AS-R44](../assurance/assessments/AS-R44.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-V09](../assurance/capabilities/CAP-V09.yaml) | [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) | 管理者が医療機関通知先を参照・更新・削除する。 | [FR-F-2-3-4-1](../catalog/fragments/FR-F-2-3-4-1.yaml)  | 部分充足 | [AS-R44](../assurance/assessments/AS-R44.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml)  |
| [CAP-A09](../assurance/capabilities/CAP-A09.yaml) | [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | 管理者が医療機関名・メール・二次医療圏を登録・参照・更新・削除する。 | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml)  | 部分充足 | [AS-R45](../assurance/assessments/AS-R45.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A10](../assurance/capabilities/CAP-A10.yaml) | [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | 管理者が医療機関名・メール・二次医療圏を登録・参照・更新・削除する。 | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml)  | 部分充足 | [AS-R45](../assurance/assessments/AS-R45.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A11](../assurance/capabilities/CAP-A11.yaml) | [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | 管理者が医療機関名・メール・二次医療圏を登録・参照・更新・削除する。 | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml)  | 部分充足 | [AS-R45](../assurance/assessments/AS-R45.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-V06](../assurance/capabilities/CAP-V06.yaml) | [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | 管理者が医療機関名・メール・二次医療圏を登録・参照・更新・削除する。 | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml)  | 部分充足 | [AS-R45](../assurance/assessments/AS-R45.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | 参加医療機関の属する二次医療圏から複数を選ぶ。 | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml)  | 部分充足 | [AS-R46](../assurance/assessments/AS-R46.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | 参加医療機関の属する二次医療圏から複数を選ぶ。 | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml)  | 部分充足 | [AS-R46](../assurance/assessments/AS-R46.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A18](../assurance/capabilities/CAP-A18.yaml) | [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) | システム管理者が医療機関レコードに紐づけて医療機関ユーザーを登録する。 | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R47](../assurance/assessments/AS-R47.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-V10](../assurance/capabilities/CAP-V10.yaml) | [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) | システム管理者が医療機関レコードに紐づけて医療機関ユーザーを登録する。 | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R47](../assurance/assessments/AS-R47.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-A19](../assurance/capabilities/CAP-A19.yaml) | [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) | システム管理者が医療機関ユーザーを参照・更新・削除する。 | [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R48](../assurance/assessments/AS-R48.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-A20](../assurance/capabilities/CAP-A20.yaml) | [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) | システム管理者が医療機関ユーザーを参照・更新・削除する。 | [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R48](../assurance/assessments/AS-R48.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-V10](../assurance/capabilities/CAP-V10.yaml) | [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) | システム管理者が医療機関ユーザーを参照・更新・削除する。 | [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R48](../assurance/assessments/AS-R48.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-11](../assurance/gaps/GAP-11.yaml)  |
| [CAP-A21](../assurance/capabilities/CAP-A21.yaml) | [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) | システム管理者が救急隊・救急車車両番号・QRコード画像を含むレコードを登録する。 | [FR-F-2-2-1-1](../catalog/fragments/FR-F-2-2-1-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R49](../assurance/assessments/AS-R49.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-V11](../assurance/capabilities/CAP-V11.yaml) | [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) | システム管理者が救急隊・救急車車両番号・QRコード画像を含むレコードを登録する。 | [FR-F-2-2-1-1](../catalog/fragments/FR-F-2-2-1-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R49](../assurance/assessments/AS-R49.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-A22](../assurance/capabilities/CAP-A22.yaml) | [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) | システム管理者が救急隊QRレコードを参照・更新・削除する。 | [FR-F-2-2-2-1](../catalog/fragments/FR-F-2-2-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R50](../assurance/assessments/AS-R50.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-A23](../assurance/capabilities/CAP-A23.yaml) | [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) | システム管理者が救急隊QRレコードを参照・更新・削除する。 | [FR-F-2-2-2-1](../catalog/fragments/FR-F-2-2-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R50](../assurance/assessments/AS-R50.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-V11](../assurance/capabilities/CAP-V11.yaml) | [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) | システム管理者が救急隊QRレコードを参照・更新・削除する。 | [FR-F-2-2-2-1](../catalog/fragments/FR-F-2-2-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml)  | 部分充足 | [AS-R50](../assurance/assessments/AS-R50.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-10](../assurance/gaps/GAP-10.yaml)  |
| [CAP-A24](../assurance/capabilities/CAP-A24.yaml) | [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) | 画像は最初の画像がアップロードされてから10分間を有効期間とし、10分経過時点で非公開にする。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml)  | 部分充足 | [AS-R51](../assurance/assessments/AS-R51.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) | 画像は最初の画像がアップロードされてから10分間を有効期間とし、10分経過時点で非公開にする。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml)  | 部分充足 | [AS-R51](../assurance/assessments/AS-R51.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) | 画像は最初の画像がアップロードされてから10分間を有効期間とし、10分経過時点で非公開にする。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml)  | 部分充足 | [AS-R51](../assurance/assessments/AS-R51.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)  |
| [CAP-A02](../assurance/capabilities/CAP-A02.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-A03](../assurance/capabilities/CAP-A03.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-A04](../assurance/capabilities/CAP-A04.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-A05](../assurance/capabilities/CAP-A05.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-V02](../assurance/capabilities/CAP-V02.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-V03](../assurance/capabilities/CAP-V03.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-V04](../assurance/capabilities/CAP-V04.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-V13](../assurance/capabilities/CAP-V13.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)  | 未評価 | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | 写真アプリから、撮影済み画像を1枚または複数枚選んでアップロードする。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml)  | 未充足 | [AS-R93](../assurance/assessments/AS-R93.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | 患者情報入力画面からカメラアプリを起動し、その場で撮影した画像をアップロードする。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml)  | 未充足 | [AS-R94](../assurance/assessments/AS-R94.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) | アップロードした画像を患者情報入力画面にサムネイル形式で表示する。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml)  | 未充足 | [AS-R95](../assurance/assessments/AS-R95.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | アップロードした画像候補から、最終的に患者情報として登録する画像を選択する。 | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml)  | 未充足 | [AS-R96](../assurance/assessments/AS-R96.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | 患者情報入力画面の「次へ」で入力内容確認画面へ進み、入力した情報を表示する。 | [FR-F-1-1-2-7](../catalog/fragments/FR-F-1-1-2-7.yaml) [FR-F-1-1-2-10](../catalog/fragments/FR-F-1-1-2-10.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R97](../assurance/assessments/AS-R97.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | 患者情報入力画面の「次へ」で入力内容確認画面へ進み、入力した情報を表示する。 | [FR-F-1-1-2-7](../catalog/fragments/FR-F-1-1-2-7.yaml) [FR-F-1-1-2-10](../catalog/fragments/FR-F-1-1-2-10.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R97](../assurance/assessments/AS-R97.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) | 入力内容確認画面の「前へ」で患者情報入力画面へ戻り、入力されていた情報を保持する。 | [FR-F-1-1-2-11](../catalog/fragments/FR-F-1-1-2-11.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R98](../assurance/assessments/AS-R98.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) | 入力内容確認画面の「前へ」で患者情報入力画面へ戻り、入力されていた情報を保持する。 | [FR-F-1-1-2-11](../catalog/fragments/FR-F-1-1-2-11.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R98](../assurance/assessments/AS-R98.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A01](../assurance/capabilities/CAP-A01.yaml) | [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) | 入力内容確認画面の「登録」を押すと登録処理を行い、登録完了画面へ遷移する。 | [FR-F-1-1-2-12](../catalog/fragments/FR-F-1-1-2-12.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R99](../assurance/assessments/AS-R99.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
| [CAP-A26](../assurance/capabilities/CAP-A26.yaml) | [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) | 入力内容確認画面の「登録」を押すと登録処理を行い、登録完了画面へ遷移する。 | [FR-F-1-1-2-12](../catalog/fragments/FR-F-1-1-2-12.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml)  | 未充足 | [AS-R99](../assurance/assessments/AS-R99.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml)  |
