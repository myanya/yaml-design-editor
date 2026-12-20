# 業務モデルの実行範囲

[作業の進捗](progress.md) ／ [操作・閲覧の対応](operation-traceability.md) ／ [検証手順](verification.md) ／ [差異の対応計画](gap-response-plan.md)

仕様と評価のYAML原本からYDEで生成します。末端仕様を一度ずつ数え、出典や差異が複数ある場合も同じ行にまとめます。

[資料基準 DEC-01](../assurance/decisions/DEC-01.yaml) の対象 **156件** のうち、架空データで実行済み **42件**、未実行 **114件** です。

| 充足 | 部分充足 | 未充足 | 保留 | 未評価 | 対象外 |
|---:|---:|---:|---:|---:|---:|
| 18 | 24 | 87 | 27 | 0 | 0 |

## 一致度の読み方

対象外を除く **156件** に対する割合です。保留・未評価も分母に残し、率は小数第3位を四捨五入します。分母が0件の場合は未算定です。

| 指標 | 件数 | 割合（%） | 数える条件 |
|---|---:|---:|---|
| モデル対応 | 45 | 28.85 | 評価からモデル定義を参照できる |
| 確認実施 | 42 | 26.92 | 実行済みで証跡がある |
| 適合 | 18 | 11.54 | 確認実施のうち原仕様を充足したもの |

部分充足に点数を付けません。未実施の確認計画は確認実施件数に含めません。上の指標は記録された判定の集計です。変更後の原本を評価するときは[版照合と再検証の手順](../assurance/VERIFICATION.md)を確認してください。

### モデル対応のうち未実行の仕様

- [SPEC-R29](../assurance/assessments/AS-R29.yaml)　登録時に送信先と通知内容を模擬記録する。医療機関の端末へのSMS配信と受信は未確認。
- [SPEC-R32](../assurance/assessments/AS-R32.yaml)　確定・取り下げで他院向けの通知を模擬記録する。実際のSMS受信とサイトのヘッダーからの参照は未確認。
- [SPEC-R38](../assurance/assessments/AS-R38.yaml)　生年月日を日付で保持する。和暦・西暦の入力を切り替え、同じ日付に変換されることを確認する画面は未実装。

## 仕様種別ごとの判定

| 種別 | 充足 | 部分充足 | 未充足 | 保留 | 未評価 | 対象外 |
|---|---:|---:|---:|---:|---:|---:|
| 情報保護 | 0 | 1 | 16 | 6 | 0 | 0 |
| 業務 | 0 | 0 | 4 | 2 | 0 | 0 |
| 機能 | 18 | 21 | 11 | 1 | 0 | 0 |
| 画面 | 0 | 2 | 46 | 1 | 0 | 0 |
| 非機能 | 0 | 0 | 10 | 17 | 0 | 0 |

保留の理由と次の確認は[基準版と保留条件](baseline-review.md)から、画面と導入支援の手順は[確認計画](baseline-review.md#画面導入支援の保留と確認計画)から辿れます。

## 登録と病院別の閲覧で確認した範囲

[出動場所](../catalog/specifications/SPEC-R17.yaml)は画像なし・ありの登録時に架空の住所変換結果を受け取ります。[調整中](../catalog/specifications/SPEC-R109.yaml)と[自院確定](../catalog/specifications/SPEC-R112.yaml)の一覧では、登録通知の有無、確定先、観測日時を変えて表示を確認します。実際のGPS、地図、認証・認可、原画面の遷移は未確認です。[判断記録](../assurance/decisions/DEC-53.yaml)と[試し方](../assurance/DASHBOARD.md)を参照してください。

## 実行済み

評価のリンクから実行記録へ進めます。実行した範囲に残る差異も示します。

| 仕様 | 原資料の箇所 | 判定 | 実行定義 | 差異 |
|---|---|---|---|---|
| [SPEC-R01 患者番号の自動採番](../catalog/specifications/SPEC-R01.yaml) | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml) | [充足](../assurance/assessments/AS-R01.yaml) | `register-case` | |
| [SPEC-R02 登録時の搬送状態](../catalog/specifications/SPEC-R02.yaml) | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml) | [充足](../assurance/assessments/AS-R02.yaml) | `care-lifecycle` `case-coordinating` | [GAP-08](#GAP-08) |
| [SPEC-R03 無効な生年月日の拒否](../catalog/specifications/SPEC-R03.yaml) | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) | [充足](../assurance/assessments/AS-R03.yaml) | `care-case.birthDate` `register-case` | |
| [SPEC-R04 医療機関別の初回回答](../catalog/specifications/SPEC-R04.yaml) | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-REPORT-P04-05](../catalog/fragments/FR-REPORT-P04-05.yaml) | [充足](../assurance/assessments/AS-R04.yaml) | `register-response` `care-response` | |
| [SPEC-R05 受入可否の変更](../catalog/specifications/SPEC-R05.yaml) | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) | [充足](../assurance/assessments/AS-R05.yaml) | `change-response` | |
| [SPEC-R06 同じ回答の再入力](../catalog/specifications/SPEC-R06.yaml) | [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) | [充足](../assurance/assessments/AS-R06.yaml) | `change-response` | |
| [SPEC-R07 電話後に受入を確定](../catalog/specifications/SPEC-R07.yaml) | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-REPORT-P04-05](../catalog/fragments/FR-REPORT-P04-05.yaml) [FR-REPORT-P20-02](../catalog/fragments/FR-REPORT-P20-02.yaml) [FR-REPORT-P20-06](../catalog/fragments/FR-REPORT-P20-06.yaml) [FR-REPORT-P20-08](../catalog/fragments/FR-REPORT-P20-08.yaml) | [部分充足](../assurance/assessments/AS-R07.yaml) | `confirm-case.phone-agreement` | [GAP-01](#GAP-01) |
| [SPEC-R08 自主回答は必須でない](../catalog/specifications/SPEC-R08.yaml) | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-SRC-04-01](../catalog/fragments/FR-SRC-04-01.yaml) | [充足](../assurance/assessments/AS-R08.yaml) | `confirm-case` `care-lifecycle` | |
| [SPEC-R09 搬送先の確定状態](../catalog/specifications/SPEC-R09.yaml) | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) | [充足](../assurance/assessments/AS-R09.yaml) | `confirm-case` `care-case.destination` `case-confirmed` | |
| [SPEC-R10 確定の取り下げ](../catalog/specifications/SPEC-R10.yaml) | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) | [充足](../assurance/assessments/AS-R10.yaml) | `withdraw-case` `care-lifecycle` | |
| [SPEC-R109 調整中患者一覧のホーム表示と対象条件](../catalog/specifications/SPEC-R109.yaml) | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-REPORT-P14-07](../catalog/fragments/FR-REPORT-P14-07.yaml) [FR-DRAFT-P09-03](../catalog/fragments/FR-DRAFT-P09-03.yaml) | [部分充足](../assurance/assessments/AS-R109.yaml) | `participant-coordinating` `participant-confirmed` `set-simulation-time` | [GAP-01](#GAP-01) [GAP-03](#GAP-03) [GAP-04](#GAP-04) |
| [SPEC-R11 自院だけの取り下げ](../catalog/specifications/SPEC-R11.yaml) | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) | [部分充足](../assurance/assessments/AS-R11.yaml) | `withdraw-case.destination-hospital` | [GAP-01](#GAP-01) |
| [SPEC-R112 自院確定患者一覧の対象条件と入口](../catalog/specifications/SPEC-R112.yaml) | [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) | [部分充足](../assurance/assessments/AS-R112.yaml) | `participant-confirmed` `set-simulation-time` | [GAP-01](#GAP-01) [GAP-03](#GAP-03) |
| [SPEC-R12 プラス入力時の通知省略](../catalog/specifications/SPEC-R12.yaml) | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) | [充足](../assurance/assessments/AS-R12.yaml) | `register-case` `register-response` `change-response` `confirm-case` `withdraw-case` | |
| [SPEC-R13 救急隊へのSMS通知](../catalog/specifications/SPEC-R13.yaml) | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) | [部分充足](../assurance/assessments/AS-R13.yaml) | `care-case.notifications` `care-types#通知記録` | [GAP-02](#GAP-02) |
| [SPEC-R14 患者情報の可視範囲](../catalog/specifications/SPEC-R14.yaml) | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml) | [部分充足](../assurance/assessments/AS-R14.yaml) | `accepted-cases` `coordinating-cases` `participant-coordinating` `participant-confirmed` | [GAP-01](#GAP-01) [GAP-03](#GAP-03) |
| [SPEC-R15 48時間後の非表示](../catalog/specifications/SPEC-R15.yaml) | [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml) | [部分充足](../assurance/assessments/AS-R15.yaml) | `time-case-candidates` `set-simulation-time` `participant-coordinating` `participant-confirmed` | [GAP-04](#GAP-04) |
| [SPEC-R16 画像10分の期限](../catalog/specifications/SPEC-R16.yaml) | [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml) | [部分充足](../assurance/assessments/AS-R16.yaml) | `review-image-input` `register-case-with-images` | [GAP-04](#GAP-04) |
| [SPEC-R17 GPSによる出動場所取得](../catalog/specifications/SPEC-R17.yaml) | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) [FR-DRAFT-P12-04](../catalog/fragments/FR-DRAFT-P12-04.yaml) | [部分充足](../assurance/assessments/AS-R17.yaml) | `register-case` `register-case-with-images` `emergency-team` `care-case` | [GAP-05](#GAP-05) |
| [SPEC-R18 年齢への仕様変更](../catalog/specifications/SPEC-R18.yaml) | [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml) | [部分充足](../assurance/assessments/AS-R18.yaml) | `register-case` `care-case` `coordinating-cases` `accepted-cases` | [GAP-09](#GAP-09) [GAP-03](#GAP-03) |
| [SPEC-R22 通知先電話番号のマスタ照合](../catalog/specifications/SPEC-R22.yaml) | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) | [充足](../assurance/assessments/AS-R22.yaml) | `register-case` `emergency-phone` | [GAP-08](#GAP-08) |
| [SPEC-R27 登録通知の宛先選定](../catalog/specifications/SPEC-R27.yaml) | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) | [充足](../assurance/assessments/AS-R27.yaml) | `register-case` `hospital-phone` | [GAP-08](#GAP-08) |
| [SPEC-R28 医療機関への登録通知の項目](../catalog/specifications/SPEC-R28.yaml) | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) | [充足](../assurance/assessments/AS-R28.yaml) | `register-case` `care-case` | |
| [SPEC-R30 他院確定・取り下げ通知の宛先選定](../catalog/specifications/SPEC-R30.yaml) | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) | [充足](../assurance/assessments/AS-R30.yaml) | `confirm-case` `withdraw-case` `care-response` | |
| [SPEC-R31 他院確定・取り下げ通知の項目](../catalog/specifications/SPEC-R31.yaml) | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) | [充足](../assurance/assessments/AS-R31.yaml) | `confirm-case` `withdraw-case` | |
| [SPEC-R33 氏名・生年月日・主訴の保持](../catalog/specifications/SPEC-R33.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | [充足](../assurance/assessments/AS-R33.yaml) | `register-case` `care-case` | |
| [SPEC-R34 性別の単一選択](../catalog/specifications/SPEC-R34.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | [部分充足](../assurance/assessments/AS-R34.yaml) | `care-case` | [GAP-09](#GAP-09) [GAP-03](#GAP-03) |
| [SPEC-R35 数値のバイタル項目](../catalog/specifications/SPEC-R35.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | [充足](../assurance/assessments/AS-R35.yaml) | `register-case` `care-case` | |
| [SPEC-R36 JCS・GCSの入力規則](../catalog/specifications/SPEC-R36.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | [部分充足](../assurance/assessments/AS-R36.yaml) | `care-case` | [GAP-09](#GAP-09) [GAP-03](#GAP-03) |
| [SPEC-R39 医療圏の初期選択](../catalog/specifications/SPEC-R39.yaml) | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml) | [充足](../assurance/assessments/AS-R39.yaml) | `register-case` `hospital` | |
| [SPEC-R40 救急隊・車両のプリセット](../catalog/specifications/SPEC-R40.yaml) | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-REPORT-P09-03](../catalog/fragments/FR-REPORT-P09-03.yaml) [FR-REPORT-P14-06](../catalog/fragments/FR-REPORT-P14-06.yaml) | [部分充足](../assurance/assessments/AS-R40.yaml) | `register-case` `emergency-team` | [GAP-03](#GAP-03) [GAP-10](#GAP-10) [GAP-06](#GAP-06) |
| [SPEC-R41 救急隊通知先の登録](../catalog/specifications/SPEC-R41.yaml) | [FR-F-2-3-1-1](../catalog/fragments/FR-F-2-3-1-1.yaml) | [部分充足](../assurance/assessments/AS-R41.yaml) | `register-emergency-phone` `emergency-phone` | [GAP-01](#GAP-01) |
| [SPEC-R42 救急隊通知先の参照・更新・削除](../catalog/specifications/SPEC-R42.yaml) | [FR-F-2-3-2-1](../catalog/fragments/FR-F-2-3-2-1.yaml) | [部分充足](../assurance/assessments/AS-R42.yaml) | `update-emergency-phone` `delete-emergency-phone` `emergency-phone-master` | [GAP-01](#GAP-01) |
| [SPEC-R43 医療機関通知先の登録](../catalog/specifications/SPEC-R43.yaml) | [FR-F-2-3-3-1](../catalog/fragments/FR-F-2-3-3-1.yaml) | [部分充足](../assurance/assessments/AS-R43.yaml) | `register-hospital-phone` `hospital-phone` | [GAP-01](#GAP-01) |
| [SPEC-R44 医療機関通知先の参照・更新・削除](../catalog/specifications/SPEC-R44.yaml) | [FR-F-2-3-4-1](../catalog/fragments/FR-F-2-3-4-1.yaml) | [部分充足](../assurance/assessments/AS-R44.yaml) | `update-hospital-phone` `delete-hospital-phone` `hospital-phone-master` | [GAP-01](#GAP-01) |
| [SPEC-R45 医療機関マスタの保持と保守](../catalog/specifications/SPEC-R45.yaml) | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) | [部分充足](../assurance/assessments/AS-R45.yaml) | `register-hospital` `update-hospital` `delete-hospital` `all-hospitals` | [GAP-01](#GAP-01) [GAP-09](#GAP-09) |
| [SPEC-R46 医療圏の複数選択と候補](../catalog/specifications/SPEC-R46.yaml) | [FR-F-1-1-2-6](../catalog/fragments/FR-F-1-1-2-6.yaml) | [部分充足](../assurance/assessments/AS-R46.yaml) | `register-case` `care-case` | [GAP-03](#GAP-03) |
| [SPEC-R47 医療機関ユーザーの所属と登録](../catalog/specifications/SPEC-R47.yaml) | [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml) | [部分充足](../assurance/assessments/AS-R47.yaml) | `hospital-user` `register-hospital-user` | [GAP-01](#GAP-01) [GAP-11](#GAP-11) |
| [SPEC-R48 医療機関ユーザーの参照・更新・削除](../catalog/specifications/SPEC-R48.yaml) | [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml) | [部分充足](../assurance/assessments/AS-R48.yaml) | `hospital-user` `update-hospital-user` `delete-hospital-user` | [GAP-01](#GAP-01) [GAP-11](#GAP-11) |
| [SPEC-R49 救急隊QRレコードの保持と登録](../catalog/specifications/SPEC-R49.yaml) | [FR-F-2-2-1-1](../catalog/fragments/FR-F-2-2-1-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml) | [部分充足](../assurance/assessments/AS-R49.yaml) | `emergency-qr` `register-emergency-qr` | [GAP-01](#GAP-01) [GAP-10](#GAP-10) |
| [SPEC-R50 救急隊QRレコードの参照・更新・削除](../catalog/specifications/SPEC-R50.yaml) | [FR-F-2-2-2-1](../catalog/fragments/FR-F-2-2-2-1.yaml) [FR-SRC-05-02](../catalog/fragments/FR-SRC-05-02.yaml) | [部分充足](../assurance/assessments/AS-R50.yaml) | `emergency-qr` `update-emergency-qr` `delete-emergency-qr` | [GAP-01](#GAP-01) [GAP-10](#GAP-10) |
| [SPEC-R51 最初の画像から10分後の非公開](../catalog/specifications/SPEC-R51.yaml) | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) | [部分充足](../assurance/assessments/AS-R51.yaml) | `time-image-candidates` `care-case.firstImageUploadedAt` | [GAP-04](#GAP-04) |

## 未実行

関連する定義があっても受入条件を試していない場合はここに残します。評価のリンクから理由を、差異のリンクから確認先を引けます。

| 仕様 | 原資料の箇所 | 判定 | 関連する定義 | 差異 |
|---|---|---|---|---|
| [SPEC-R100 登録完了画面の保存済み情報と患者番号](../catalog/specifications/SPEC-R100.yaml) | [FR-F-1-1-2-14](../catalog/fragments/FR-F-1-1-2-14.yaml) [FR-F-1-1-2-15](../catalog/fragments/FR-F-1-1-2-15.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R100.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R101 登録完了から通知先医療機関一覧へのリンク](../catalog/specifications/SPEC-R101.yaml) | [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R101.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R102 通知先医療機関名の一覧表示](../catalog/specifications/SPEC-R102.yaml) | [FR-F-1-1-2-17](../catalog/fragments/FR-F-1-1-2-17.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R102.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R103 完了ボタンから患者情報入力画面へ戻る](../catalog/specifications/SPEC-R103.yaml) | [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R103.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R104 調整中の患者詳細の表示項目と氏名・生年月日の非表示](../catalog/specifications/SPEC-R104.yaml) | [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-REPORT-P14-09](../catalog/fragments/FR-REPORT-P14-09.yaml) [FR-REPORT-P20-07](../catalog/fragments/FR-REPORT-P20-07.yaml) | [未充足](../assurance/assessments/AS-R104.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R105 自院確定後の患者詳細に氏名・生年月日を表示](../catalog/specifications/SPEC-R105.yaml) | [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-REPORT-P14-09](../catalog/fragments/FR-REPORT-P14-09.yaml) [FR-REPORT-P20-03](../catalog/fragments/FR-REPORT-P20-03.yaml) [FR-REPORT-P20-09](../catalog/fragments/FR-REPORT-P20-09.yaml) | [未充足](../assurance/assessments/AS-R105.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R106 出動場所から地図へのリンク](../catalog/specifications/SPEC-R106.yaml) | [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) | [未充足](../assurance/assessments/AS-R106.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R107 患者詳細の添付画像サムネイルと拡大画面への遷移](../catalog/specifications/SPEC-R107.yaml) | [FR-F-1-2-5-6](../catalog/fragments/FR-F-1-2-5-6.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) | [未充足](../assurance/assessments/AS-R107.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R108 同一タブ内の画像拡大表示](../catalog/specifications/SPEC-R108.yaml) | [FR-F-1-2-5-7](../catalog/fragments/FR-F-1-2-5-7.yaml) [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) | [未充足](../assurance/assessments/AS-R108.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R110 調整中一覧の表示項目と自院回答の空欄](../catalog/specifications/SPEC-R110.yaml) | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) | [未充足](../assurance/assessments/AS-R110.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R111 調整中一覧の定期自動リロード](../catalog/specifications/SPEC-R111.yaml) | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) | [未充足](../assurance/assessments/AS-R111.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R113 自院確定患者一覧の表示項目](../catalog/specifications/SPEC-R113.yaml) | [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) | [未充足](../assurance/assessments/AS-R113.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R114 ヘッダー検索と患者番号末尾による検索](../catalog/specifications/SPEC-R114.yaml) | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) | [未充足](../assurance/assessments/AS-R114.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R115 検索結果一覧の表示項目](../catalog/specifications/SPEC-R115.yaml) | [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) | [未充足](../assurance/assessments/AS-R115.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R116 三つの患者一覧から同じ患者の詳細への遷移](../catalog/specifications/SPEC-R116.yaml) | [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) | [未充足](../assurance/assessments/AS-R116.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R117 患者別の自院・他院の受入可否一覧](../catalog/specifications/SPEC-R117.yaml) | [FR-F-1-2-5-8](../catalog/fragments/FR-F-1-2-5-8.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) | [未充足](../assurance/assessments/AS-R117.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R118 患者詳細のすべて表示から受入可否一覧への遷移](../catalog/specifications/SPEC-R118.yaml) | [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) | [未充足](../assurance/assessments/AS-R118.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R119 自院の回答・確定に連動する現在の対応状況](../catalog/specifications/SPEC-R119.yaml) | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) | [未充足](../assurance/assessments/AS-R119.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R120 未回答かつ未確定の場合の対応状況の文言](../catalog/specifications/SPEC-R120.yaml) | [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) | [未充足](../assurance/assessments/AS-R120.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R121 調整中の詳細に受入可・受入不可ボタンを表示する](../catalog/specifications/SPEC-R121.yaml) | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) | [未充足](../assurance/assessments/AS-R121.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R122 回答登録・更新後の現在の対応状況を表示する](../catalog/specifications/SPEC-R122.yaml) | [FR-F-1-2-6-1](../catalog/fragments/FR-F-1-2-6-1.yaml) [FR-F-1-2-7-1](../catalog/fragments/FR-F-1-2-7-1.yaml) [FR-F-1-2-9-1](../catalog/fragments/FR-F-1-2-9-1.yaml) | [未充足](../assurance/assessments/AS-R122.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R123 詳細の受入確定ボタンから確認画面を開く](../catalog/specifications/SPEC-R123.yaml) | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) | [未充足](../assurance/assessments/AS-R123.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R124 電話確認後の確定ボタンと確定後の表示](../catalog/specifications/SPEC-R124.yaml) | [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) [FR-REPORT-P20-08](../catalog/fragments/FR-REPORT-P20-08.yaml) | [未充足](../assurance/assessments/AS-R124.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R125 自院確定の詳細から取り下げ確認画面を開く](../catalog/specifications/SPEC-R125.yaml) | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) | [未充足](../assurance/assessments/AS-R125.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R126 取り下げ後の現在の対応状況を自院回答から表示する](../catalog/specifications/SPEC-R126.yaml) | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) | [未充足](../assurance/assessments/AS-R126.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R127 医療機関画面の共通の戻り操作](../catalog/specifications/SPEC-R127.yaml) | [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) | [未充足](../assurance/assessments/AS-R127.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R128 認証状態による入口と認証完了後の遷移](../catalog/specifications/SPEC-R128.yaml) | [FR-F-1-2-4-1](../catalog/fragments/FR-F-1-2-4-1.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) | [未充足](../assurance/assessments/AS-R128.yaml) | | [GAP-01](#GAP-01) [GAP-03](#GAP-03) |
| [SPEC-R129 ログイン画面からパスワード再設定を開く](../catalog/specifications/SPEC-R129.yaml) | [FR-F-1-2-4-2](../catalog/fragments/FR-F-1-2-4-2.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) | [未充足](../assurance/assessments/AS-R129.yaml) | | [GAP-03](#GAP-03) [GAP-11](#GAP-11) |
| [SPEC-R130 再設定メールの受信と変更後パスワードの入力](../catalog/specifications/SPEC-R130.yaml) | [FR-F-1-2-4-2](../catalog/fragments/FR-F-1-2-4-2.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) | [未充足](../assurance/assessments/AS-R130.yaml) | | [GAP-11](#GAP-11) |
| [SPEC-R131 救急隊・医療機関向けのポリシー公開画面](../catalog/specifications/SPEC-R131.yaml) | [FR-F-2-4-1-1](../catalog/fragments/FR-F-2-4-1-1.yaml) [FR-SCREEN-POLICY](../catalog/fragments/FR-SCREEN-POLICY.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) | [未充足](../assurance/assessments/AS-R131.yaml) | | [GAP-03](#GAP-03) [GAP-20](#GAP-20) |
| [SPEC-R132 患者情報登録フォームのフッターからポリシーを開く](../catalog/specifications/SPEC-R132.yaml) | [FR-F-2-4-2-1](../catalog/fragments/FR-F-2-4-2-1.yaml) [FR-SCREEN-POLICY](../catalog/fragments/FR-SCREEN-POLICY.yaml) | [未充足](../assurance/assessments/AS-R132.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R133 ログイン画面からポリシーを開く](../catalog/specifications/SPEC-R133.yaml) | [FR-F-2-4-2-2](../catalog/fragments/FR-F-2-4-2-2.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) | [未充足](../assurance/assessments/AS-R133.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R134 ログイン後の共通ヘッダーからログアウトする](../catalog/specifications/SPEC-R134.yaml) | [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) | [未充足](../assurance/assessments/AS-R134.yaml) | | [GAP-01](#GAP-01) [GAP-03](#GAP-03) |
| [SPEC-R135 医療機関による救急隊入力内容の変更禁止](../catalog/specifications/SPEC-R135.yaml) | [FR-ARCH-EDIT-BOUNDARY](../catalog/fragments/FR-ARCH-EDIT-BOUNDARY.yaml) | [未充足](../assurance/assessments/AS-R135.yaml) | | [GAP-01](#GAP-01) |
| [SPEC-R136 救急隊の患者情報登録フォームのログイン不要入口](../catalog/specifications/SPEC-R136.yaml) | [FR-F-1-1-1-1](../catalog/fragments/FR-F-1-1-1-1.yaml) | [未充足](../assurance/assessments/AS-R136.yaml) | | [GAP-01](#GAP-01) [GAP-03](#GAP-03) |
| [SPEC-R137 QRコードの紙媒体と救急車車両番号の一致](../catalog/specifications/SPEC-R137.yaml) | [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) | [未充足](../assurance/assessments/AS-R137.yaml) | | [GAP-10](#GAP-10) |
| [SPEC-R138 SMS受信用電話番号の必須・形式と例外入力](../catalog/specifications/SPEC-R138.yaml) | [FR-F-1-1-2-4](../catalog/fragments/FR-F-1-1-2-4.yaml) [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) | [未充足](../assurance/assessments/AS-R138.yaml) | | [GAP-03](#GAP-03) [GAP-09](#GAP-09) |
| [SPEC-R139 入力画面での電話番号マスタ不一致エラー表示](../catalog/specifications/SPEC-R139.yaml) | [FR-F-1-1-2-5](../catalog/fragments/FR-F-1-1-2-5.yaml) | [未充足](../assurance/assessments/AS-R139.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R140 入力不備のエラー表示と確認画面への遷移禁止](../catalog/specifications/SPEC-R140.yaml) | [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) | [未充足](../assurance/assessments/AS-R140.yaml) | | [GAP-03](#GAP-03) [GAP-09](#GAP-09) |
| [SPEC-R141 入力から確認への遷移時のGPS位置取得](../catalog/specifications/SPEC-R141.yaml) | [FR-F-1-1-2-9](../catalog/fragments/FR-F-1-1-2-9.yaml) | [未充足](../assurance/assessments/AS-R141.yaml) | | [GAP-05](#GAP-05) |
| [SPEC-R142 救急隊への登録完了SMSの本文項目](../catalog/specifications/SPEC-R142.yaml) | [FR-F-1-1-3-1](../catalog/fragments/FR-F-1-1-3-1.yaml) | [未充足](../assurance/assessments/AS-R142.yaml) | | [GAP-02](#GAP-02) |
| [SPEC-R143 救急隊への受入可否回答SMSの本文項目](../catalog/specifications/SPEC-R143.yaml) | [FR-F-1-2-8-1](../catalog/fragments/FR-F-1-2-8-1.yaml) | [未充足](../assurance/assessments/AS-R143.yaml) | | [GAP-02](#GAP-02) |
| [SPEC-R144 他院確定患者を参照できないときの画面エラー](../catalog/specifications/SPEC-R144.yaml) | [FR-F-1-3-1-2](../catalog/fragments/FR-F-1-3-1-2.yaml) | [未充足](../assurance/assessments/AS-R144.yaml) | | [GAP-01](#GAP-01) [GAP-03](#GAP-03) |
| [SPEC-R145 救急隊への受入確定SMSの本文項目](../catalog/specifications/SPEC-R145.yaml) | [FR-F-1-3-2-1](../catalog/fragments/FR-F-1-3-2-1.yaml) | [未充足](../assurance/assessments/AS-R145.yaml) | | [GAP-02](#GAP-02) |
| [SPEC-R146 取り下げ後の全医療機関への再表示と48時間条件](../catalog/specifications/SPEC-R146.yaml) | [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml) | [保留](../assurance/assessments/AS-R146.yaml) | | [GAP-23](#GAP-23) [GAP-01](#GAP-01) [GAP-04](#GAP-04) |
| [SPEC-R147 救急隊への受入確定取り下げSMSの本文項目](../catalog/specifications/SPEC-R147.yaml) | [FR-F-1-3-4-1](../catalog/fragments/FR-F-1-3-4-1.yaml) | [未充足](../assurance/assessments/AS-R147.yaml) | | [GAP-02](#GAP-02) |
| [SPEC-R148 QR読取を起点とする患者情報登録フォームの起動](../catalog/specifications/SPEC-R148.yaml) | [FR-L3-1-1-1-1](../catalog/fragments/FR-L3-1-1-1-1.yaml) [FR-L3-2-2-1-1](../catalog/fragments/FR-L3-2-2-1-1.yaml) [FR-REPORT-P09-03](../catalog/fragments/FR-REPORT-P09-03.yaml) [FR-REPORT-P14-06](../catalog/fragments/FR-REPORT-P14-06.yaml) | [未充足](../assurance/assessments/AS-R148.yaml) | | [GAP-10](#GAP-10) [GAP-03](#GAP-03) |
| [SPEC-R149 画像期限経過後の患者情報登録フォームの再起動](../catalog/specifications/SPEC-R149.yaml) | [FR-L3-1-1-2-18](../catalog/fragments/FR-L3-1-1-2-18.yaml) [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml) [FR-GUIDE-P01-04](../catalog/fragments/FR-GUIDE-P01-04.yaml) | [保留](../assurance/assessments/AS-R149.yaml) | | [GAP-04](#GAP-04) [GAP-03](#GAP-03) |
| [SPEC-R150 電話調整時の共通患者番号による同定](../catalog/specifications/SPEC-R150.yaml) | [FR-FLOW-P01-07](../catalog/fragments/FR-FLOW-P01-07.yaml) [FR-FLOW-P02-03](../catalog/fragments/FR-FLOW-P02-03.yaml) [FR-FLOW-P03-03](../catalog/fragments/FR-FLOW-P03-03.yaml) [FR-REPORT-P09-05](../catalog/fragments/FR-REPORT-P09-05.yaml) | [未充足](../assurance/assessments/AS-R150.yaml) | | [GAP-24](#GAP-24) |
| [SPEC-R151 受入確定後の実搬送への引き継ぎ](../catalog/specifications/SPEC-R151.yaml) | [FR-FLOW-P01-19](../catalog/fragments/FR-FLOW-P01-19.yaml) [FR-FLOW-P02-09](../catalog/fragments/FR-FLOW-P02-09.yaml) [FR-FLOW-P03-10](../catalog/fragments/FR-FLOW-P03-10.yaml) [FR-FLOW-P03-11](../catalog/fragments/FR-FLOW-P03-11.yaml) | [保留](../assurance/assessments/AS-R151.yaml) | | [GAP-24](#GAP-24) |
| [SPEC-R152 救急隊による登録後の患者入力内容の修正禁止](../catalog/specifications/SPEC-R152.yaml) | [FR-GUIDE-P01-07](../catalog/fragments/FR-GUIDE-P01-07.yaml) [FR-REPORT-P47-01](../catalog/fragments/FR-REPORT-P47-01.yaml) [FR-REPORT-P04-06](../catalog/fragments/FR-REPORT-P04-06.yaml) | [未充足](../assurance/assessments/AS-R152.yaml) | | [GAP-01](#GAP-01) |
| [SPEC-R153 登録後の訂正内容を医療機関へ電話で伝達](../catalog/specifications/SPEC-R153.yaml) | [FR-GUIDE-P01-08](../catalog/fragments/FR-GUIDE-P01-08.yaml) | [未充足](../assurance/assessments/AS-R153.yaml) | | [GAP-25](#GAP-25) |
| [SPEC-R154 自主的な可否回答を架電先選定の参考にする](../catalog/specifications/SPEC-R154.yaml) | [FR-GUIDE-P02-04](../catalog/fragments/FR-GUIDE-P02-04.yaml) [FR-GUIDE-P04-05](../catalog/fragments/FR-GUIDE-P04-05.yaml) | [未充足](../assurance/assessments/AS-R154.yaml) | | [GAP-25](#GAP-25) |
| [SPEC-R155 利用不能時に通常の方法へ切り替えて搬送調整](../catalog/specifications/SPEC-R155.yaml) | [FR-GUIDE-P02-06](../catalog/fragments/FR-GUIDE-P02-06.yaml) [FR-GUIDE-P04-08](../catalog/fragments/FR-GUIDE-P04-08.yaml) | [保留](../assurance/assessments/AS-R155.yaml) | | [GAP-25](#GAP-25) |
| [SPEC-R156 患者検索時・読込停滞時の手動ページ更新](../catalog/specifications/SPEC-R156.yaml) | [FR-GUIDE-P03-06](../catalog/fragments/FR-GUIDE-P03-06.yaml) [FR-GUIDE-P04-07](../catalog/fragments/FR-GUIDE-P04-07.yaml) | [未充足](../assurance/assessments/AS-R156.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R157 取得困難な任意の患者情報を未入力で登録](../catalog/specifications/SPEC-R157.yaml) | [FR-GUIDE-P01-14](../catalog/fragments/FR-GUIDE-P01-14.yaml) | [未充足](../assurance/assessments/AS-R157.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R158 24時間無操作後の二要素を含む再ログイン](../catalog/specifications/SPEC-R158.yaml) | [FR-REPORT-P48-04](../catalog/fragments/FR-REPORT-P48-04.yaml) | [未充足](../assurance/assessments/AS-R158.yaml) | | [GAP-11](#GAP-11) |
| [SPEC-R159 救急隊による受入確定登録の禁止](../catalog/specifications/SPEC-R159.yaml) | [FR-REPORT-P47-01](../catalog/fragments/FR-REPORT-P47-01.yaml) | [未充足](../assurance/assessments/AS-R159.yaml) | | [GAP-01](#GAP-01) |
| [SPEC-R21 医療機関の二要素認証](../catalog/specifications/SPEC-R21.yaml) | [FR-F-1-2-4-1](../catalog/fragments/FR-F-1-2-4-1.yaml) [FR-SRC-02-16](../catalog/fragments/FR-SRC-02-16.yaml) [FR-SRC-05-01](../catalog/fragments/FR-SRC-05-01.yaml) [FR-SCREEN-ACCESS](../catalog/fragments/FR-SCREEN-ACCESS.yaml) [FR-GUIDE-LOGIN](../catalog/fragments/FR-GUIDE-LOGIN.yaml) [FR-REPORT-P48-03](../catalog/fragments/FR-REPORT-P48-03.yaml) [FR-REPORT-P04-07](../catalog/fragments/FR-REPORT-P04-07.yaml) | [未充足](../assurance/assessments/AS-R21.yaml) | | [GAP-01](#GAP-01) [GAP-11](#GAP-11) |
| [SPEC-R24 保管期限と削除](../catalog/specifications/SPEC-R24.yaml) | [FR-SRC-08-02](../catalog/fragments/FR-SRC-08-02.yaml) | [保留](../assurance/assessments/AS-R24.yaml) | | [GAP-07](#GAP-07) |
| [SPEC-R25 管理者の患者情報閲覧制限](../catalog/specifications/SPEC-R25.yaml) | [FR-SRC-08-02](../catalog/fragments/FR-SRC-08-02.yaml) | [未充足](../assurance/assessments/AS-R25.yaml) | | [GAP-01](#GAP-01) |
| [SPEC-R26 取り下げ確認の画面文言](../catalog/specifications/SPEC-R26.yaml) | [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) | [保留](../assurance/assessments/AS-R26.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R29 医療機関への登録通知の実配信](../catalog/specifications/SPEC-R29.yaml) | [FR-F-1-2-3-1](../catalog/fragments/FR-F-1-2-3-1.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) | [未充足](../assurance/assessments/AS-R29.yaml) | `register-case` | [GAP-02](#GAP-02) |
| [SPEC-R32 他院確定・取り下げ通知の実配信と表示](../catalog/specifications/SPEC-R32.yaml) | [FR-F-1-2-6-2](../catalog/fragments/FR-F-1-2-6-2.yaml) [FR-SRC-02-12](../catalog/fragments/FR-SRC-02-12.yaml) | [未充足](../assurance/assessments/AS-R32.yaml) | `confirm-case` `withdraw-case` | [GAP-02](#GAP-02) [GAP-03](#GAP-03) |
| [SPEC-R37 バイタル項目と方式の表示切替](../catalog/specifications/SPEC-R37.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | [未充足](../assurance/assessments/AS-R37.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R38 和暦・西暦の生年月日入力](../catalog/specifications/SPEC-R38.yaml) | [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) | [未充足](../assurance/assessments/AS-R38.yaml) | `care-case` | [GAP-03](#GAP-03) |
| [SPEC-R52 利用規模と同時アクセスの目安](../catalog/specifications/SPEC-R52.yaml) | [FR-NF-52](../catalog/fragments/FR-NF-52.yaml) | [保留](../assurance/assessments/AS-R52.yaml) | | [GAP-12](#GAP-12) |
| [SPEC-R53 実証データ量の見積り](../catalog/specifications/SPEC-R53.yaml) | [FR-NF-53](../catalog/fragments/FR-NF-53.yaml) | [保留](../assurance/assessments/AS-R53.yaml) | | [GAP-12](#GAP-12) |
| [SPEC-R54 監視とインシデント対応体制](../catalog/specifications/SPEC-R54.yaml) | [FR-NF-54](../catalog/fragments/FR-NF-54.yaml) | [未充足](../assurance/assessments/AS-R54.yaml) | | [GAP-13](#GAP-13) |
| [SPEC-R55 脆弱性診断とパッチ適用](../catalog/specifications/SPEC-R55.yaml) | [FR-NF-55](../catalog/fragments/FR-NF-55.yaml) | [未充足](../assurance/assessments/AS-R55.yaml) | | [GAP-13](#GAP-13) |
| [SPEC-R56 SOCレポートによる統制確認](../catalog/specifications/SPEC-R56.yaml) | [FR-NF-56](../catalog/fragments/FR-NF-56.yaml) | [未充足](../assurance/assessments/AS-R56.yaml) | | [GAP-13](#GAP-13) |
| [SPEC-R57 6か月のログイン履歴](../catalog/specifications/SPEC-R57.yaml) | [FR-NF-57](../catalog/fragments/FR-NF-57.yaml) | [未充足](../assurance/assessments/AS-R57.yaml) | | [GAP-14](#GAP-14) |
| [SPEC-R58 データ登録者と登録日時の記録](../catalog/specifications/SPEC-R58.yaml) | [FR-NF-58](../catalog/fragments/FR-NF-58.yaml) | [未充足](../assurance/assessments/AS-R58.yaml) | | [GAP-14](#GAP-14) |
| [SPEC-R59 実証用端末の操作ログ](../catalog/specifications/SPEC-R59.yaml) | [FR-NF-59](../catalog/fragments/FR-NF-59.yaml) | [未充足](../assurance/assessments/AS-R59.yaml) | | [GAP-14](#GAP-14) |
| [SPEC-R60 保存データの暗号化](../catalog/specifications/SPEC-R60.yaml) | [FR-NF-60](../catalog/fragments/FR-NF-60.yaml) | [未充足](../assurance/assessments/AS-R60.yaml) | | [GAP-15](#GAP-15) |
| [SPEC-R61 通信データの暗号化](../catalog/specifications/SPEC-R61.yaml) | [FR-NF-61](../catalog/fragments/FR-NF-61.yaml) | [未充足](../assurance/assessments/AS-R61.yaml) | | [GAP-15](#GAP-15) |
| [SPEC-R62 計画停止と架電への切替](../catalog/specifications/SPEC-R62.yaml) | [FR-NF-62](../catalog/fragments/FR-NF-62.yaml) | [未充足](../assurance/assessments/AS-R62.yaml) | | [GAP-16](#GAP-16) |
| [SPEC-R63 緊急停止時の架電への切替](../catalog/specifications/SPEC-R63.yaml) | [FR-NF-63](../catalog/fragments/FR-NF-63.yaml) | [未充足](../assurance/assessments/AS-R63.yaml) | | [GAP-16](#GAP-16) |
| [SPEC-R64 準拠対象文書と適用版の確定](../catalog/specifications/SPEC-R64.yaml) | [FR-NF-64](../catalog/fragments/FR-NF-64.yaml) | [保留](../assurance/assessments/AS-R64.yaml) | | [GAP-17](#GAP-17) |
| [SPEC-R65 管理者サイトの二要素認証](../catalog/specifications/SPEC-R65.yaml) | [FR-NF-65](../catalog/fragments/FR-NF-65.yaml) | [未充足](../assurance/assessments/AS-R65.yaml) | | [GAP-01](#GAP-01) |
| [SPEC-R66 国内データセンターでの保管](../catalog/specifications/SPEC-R66.yaml) | [FR-NF-66](../catalog/fragments/FR-NF-66.yaml) | [未充足](../assurance/assessments/AS-R66.yaml) | | [GAP-18](#GAP-18) |
| [SPEC-R67 端末のパスコードと自動ロック](../catalog/specifications/SPEC-R67.yaml) | [FR-NF-67](../catalog/fragments/FR-NF-67.yaml) [FR-REPORT-P48-01](../catalog/fragments/FR-REPORT-P48-01.yaml) | [未充足](../assurance/assessments/AS-R67.yaml) | | [GAP-19](#GAP-19) |
| [SPEC-R68 盗難・紛失端末の遠隔削除](../catalog/specifications/SPEC-R68.yaml) | [FR-NF-68](../catalog/fragments/FR-NF-68.yaml) | [未充足](../assurance/assessments/AS-R68.yaml) | | [GAP-19](#GAP-19) |
| [SPEC-R69 ミラーリング・スナップショット・複製](../catalog/specifications/SPEC-R69.yaml) | [FR-NF-69](../catalog/fragments/FR-NF-69.yaml) | [未充足](../assurance/assessments/AS-R69.yaml) | | [GAP-18](#GAP-18) |
| [SPEC-R70 関東・関西間の冗長構成](../catalog/specifications/SPEC-R70.yaml) | [FR-NF-70](../catalog/fragments/FR-NF-70.yaml) | [未充足](../assurance/assessments/AS-R70.yaml) | | [GAP-18](#GAP-18) |
| [SPEC-R71 搬送患者情報の登録主体と利用目的](../catalog/specifications/SPEC-R71.yaml) | [FR-PR-71](../catalog/fragments/FR-PR-71.yaml) | [未充足](../assurance/assessments/AS-R71.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R72 患者情報の不正アクセス・紛失・破壊・改ざん・漏えい対策](../catalog/specifications/SPEC-R72.yaml) | [FR-PR-72](../catalog/fragments/FR-PR-72.yaml) | [未充足](../assurance/assessments/AS-R72.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R73 第三者提供の原則と5つの例外](../catalog/specifications/SPEC-R73.yaml) | [FR-PR-73](../catalog/fragments/FR-PR-73.yaml) [FR-PR-73-CONT](../catalog/fragments/FR-PR-73-CONT.yaml) | [保留](../assurance/assessments/AS-R73.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R74 開示・訂正等の受付と全部・一部の不応答](../catalog/specifications/SPEC-R74.yaml) | [FR-PR-74](../catalog/fragments/FR-PR-74.yaml) | [保留](../assurance/assessments/AS-R74.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R75 患者情報の取扱いに関する問合せ窓口](../catalog/specifications/SPEC-R75.yaml) | [FR-PR-75](../catalog/fragments/FR-PR-75.yaml) | [未充足](../assurance/assessments/AS-R75.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R76 利用目的に反しない合理的なポリシー改定](../catalog/specifications/SPEC-R76.yaml) | [FR-PR-76](../catalog/fragments/FR-PR-76.yaml) | [保留](../assurance/assessments/AS-R76.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R77 重要なポリシー変更の1週間前までの告知](../catalog/specifications/SPEC-R77.yaml) | [FR-PR-77](../catalog/fragments/FR-PR-77.yaml) | [未充足](../assurance/assessments/AS-R77.yaml) | | [GAP-20](#GAP-20) |
| [SPEC-R78 簡潔で分かりやすい画面](../catalog/specifications/SPEC-R78.yaml) | [FR-UX-78](../catalog/fragments/FR-UX-78.yaml) | [保留](../assurance/assessments/AS-R78.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R79 フォントと文字サイズの視認性](../catalog/specifications/SPEC-R79.yaml) | [FR-UX-79](../catalog/fragments/FR-UX-79.yaml) | [保留](../assurance/assessments/AS-R79.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R80 利用者による画面と文字の大きさの変更](../catalog/specifications/SPEC-R80.yaml) | [FR-UX-80](../catalog/fragments/FR-UX-80.yaml) | [保留](../assurance/assessments/AS-R80.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R81 不要な手順の排除と少ない操作](../catalog/specifications/SPEC-R81.yaml) | [FR-UX-81](../catalog/fragments/FR-UX-81.yaml) | [保留](../assurance/assessments/AS-R81.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R82 指示・説明・メニューの正確で分かりやすい用語](../catalog/specifications/SPEC-R82.yaml) | [FR-UX-82](../catalog/fragments/FR-UX-82.yaml) | [保留](../assurance/assessments/AS-R82.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R83 文字とボタンによる留意点・重要度の伝達](../catalog/specifications/SPEC-R83.yaml) | [FR-UX-83](../catalog/fragments/FR-UX-83.yaml) | [保留](../assurance/assessments/AS-R83.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R84 誤操作を防ぐ配置・デザイン・タイミング案内](../catalog/specifications/SPEC-R84.yaml) | [FR-UX-84](../catalog/fragments/FR-UX-84.yaml) | [保留](../assurance/assessments/AS-R84.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R85 問題のある入力箇所の強調と修正案内](../catalog/specifications/SPEC-R85.yaml) | [FR-UX-85](../catalog/fragments/FR-UX-85.yaml) | [保留](../assurance/assessments/AS-R85.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R86 重要な処理の前の注意喚起](../catalog/specifications/SPEC-R86.yaml) | [FR-UX-86](../catalog/fragments/FR-UX-86.yaml) | [保留](../assurance/assessments/AS-R86.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R87 問題解決に役立つエラーメッセージ](../catalog/specifications/SPEC-R87.yaml) | [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml) | [保留](../assurance/assessments/AS-R87.yaml) | | [GAP-21](#GAP-21) |
| [SPEC-R88 迷ったときに参照できるガイド・操作説明](../catalog/specifications/SPEC-R88.yaml) | [FR-UX-88](../catalog/fragments/FR-UX-88.yaml) | [保留](../assurance/assessments/AS-R88.yaml) | | [GAP-22](#GAP-22) |
| [SPEC-R89 実証開始前の練習環境](../catalog/specifications/SPEC-R89.yaml) | [FR-UX-89](../catalog/fragments/FR-UX-89.yaml) | [保留](../assurance/assessments/AS-R89.yaml) | | [GAP-22](#GAP-22) |
| [SPEC-R90 熟知した管理者によるデモ実演](../catalog/specifications/SPEC-R90.yaml) | [FR-UX-90](../catalog/fragments/FR-UX-90.yaml) | [保留](../assurance/assessments/AS-R90.yaml) | | [GAP-22](#GAP-22) |
| [SPEC-R91 いつでも参照できるデモ動画](../catalog/specifications/SPEC-R91.yaml) | [FR-UX-91](../catalog/fragments/FR-UX-91.yaml) | [保留](../assurance/assessments/AS-R91.yaml) | | [GAP-22](#GAP-22) |
| [SPEC-R92 管理者同席での利用者の操作訓練](../catalog/specifications/SPEC-R92.yaml) | [FR-UX-92](../catalog/fragments/FR-UX-92.yaml) | [保留](../assurance/assessments/AS-R92.yaml) | | [GAP-22](#GAP-22) |
| [SPEC-R93 写真アプリからの画像選択](../catalog/specifications/SPEC-R93.yaml) | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) | [未充足](../assurance/assessments/AS-R93.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R94 入力画面からのカメラ起動と撮影](../catalog/specifications/SPEC-R94.yaml) | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) | [未充足](../assurance/assessments/AS-R94.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R95 アップロード候補のサムネイル表示](../catalog/specifications/SPEC-R95.yaml) | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) | [未充足](../assurance/assessments/AS-R95.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R96 登録する画像の最終選択](../catalog/specifications/SPEC-R96.yaml) | [FR-F-1-1-2-3](../catalog/fragments/FR-F-1-1-2-3.yaml) [FR-FIELD-INPUT](../catalog/fragments/FR-FIELD-INPUT.yaml) [FR-FIELD-GUIDE](../catalog/fragments/FR-FIELD-GUIDE.yaml) | [未充足](../assurance/assessments/AS-R96.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R97 入力内容確認への遷移と入力内容の表示](../catalog/specifications/SPEC-R97.yaml) | [FR-F-1-1-2-7](../catalog/fragments/FR-F-1-1-2-7.yaml) [FR-F-1-1-2-10](../catalog/fragments/FR-F-1-1-2-10.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R97.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R98 前へ戻ったときの入力内容の保持](../catalog/specifications/SPEC-R98.yaml) | [FR-F-1-1-2-11](../catalog/fragments/FR-F-1-1-2-11.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R98.yaml) | | [GAP-03](#GAP-03) |
| [SPEC-R99 登録操作後の完了画面への遷移](../catalog/specifications/SPEC-R99.yaml) | [FR-F-1-1-2-12](../catalog/fragments/FR-F-1-1-2-12.yaml) [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) | [未充足](../assurance/assessments/AS-R99.yaml) | | [GAP-03](#GAP-03) |

## 確認先と次の作業

<a id="GAP-01"></a>
### [GAP-01 本人確認とアクセス制御](../assurance/gaps/GAP-01.yaml)

依頼者・後続設計担当　役割・経路・データごとの権限表と、例外閲覧の承認者を決める。

<a id="GAP-02"></a>
### [GAP-02 SMS・サイト内通知](../assurance/gaps/GAP-02.yaml)

依頼者・後続設計担当　SMSとサイト通知の接点・結果・失敗時の運用を設計する。

<a id="GAP-03"></a>
### [GAP-03 専用画面と表示条件](../assurance/gaps/GAP-03.yaml)

依頼者・後続設計担当　REVIEW-109でホームとメニューの入口、実認証、確定後の他院からの直接参照拒否、公開期限を確認する。QR起動と期限後の再起動はDEC-27/28の未指定条件を確認する。

<a id="GAP-04"></a>
### [GAP-04 時刻による公開停止](../assurance/gaps/GAP-04.yaml)

依頼者・後続設計担当　時刻源・期限判定の配置・ファイル認可・フォーム状態を設計する。 DEC-28で再起動手順と未登録値・旧画像・時刻の扱いを合意する。

<a id="GAP-05"></a>
### [GAP-05 位置情報と外部地図](../assurance/gaps/GAP-05.yaml)

依頼者・後続設計担当　測位拒否・変換失敗の扱いと実機の許可条件を確認し、架空データで取得・変換・登録の記録を比較する。

<a id="GAP-06"></a>
### [GAP-06 運用マスタと実際の利用経路の差異](../assurance/gaps/GAP-06.yaml)

依頼者・後続設計担当　実機・認証基盤の導入時にGAP-01・10・11の証跡と照らし、マスタ更新の反映範囲を確認する。

<a id="GAP-07"></a>
### [GAP-07 保管期限が未確定](../assurance/gaps/GAP-07.yaml)

依頼者・後続設計担当　情報管理責任者に、保持期間と削除・復元の対象範囲を確認する。

<a id="GAP-08"></a>
### [GAP-08 マスタ参照を伴うLifecycle入口の結合](../assurance/gaps/GAP-08.yaml)

依頼者・YDE拡張の判断担当　YDE拡張の要否は別途判断し、現在は初期化と履歴の一致を回帰検証する。

<a id="GAP-09"></a>
### [GAP-09 資料照合後も未確定の入力細則と削除方針](../assurance/gaps/GAP-09.yaml)

依頼者・資料照合担当　実証時の設定または依頼者の判断で入力細則と削除方針を確定する。

<a id="GAP-10"></a>
### [GAP-10 QR画像・URL・読取結果の整合](../assurance/gaps/GAP-10.yaml)

後続設計担当　QR生成読取とフォームの接続方式を決める。

<a id="GAP-11"></a>
### [GAP-11 ユーザー台帳と認証ユーザーの接続](../assurance/gaps/GAP-11.yaml)

後続設計担当　認証基盤の発行・同期・失効とパスワード再設定を設計し、メール/URLの期限・再使用・再設定後の遷移/セッションを確認する。

<a id="GAP-12"></a>
### [GAP-12 規模・容量の試験条件と基盤](../assurance/gaps/GAP-12.yaml)

依頼者・性能試験担当・基盤担当　性能・容量の合格条件を決めて試験計画へ落とし込む。

<a id="GAP-13"></a>
### [GAP-13 監視・診断・監査の運用体制](../assurance/gaps/GAP-13.yaml)

基盤担当・運用責任者・セキュリティ担当　候補基盤と運用側の分担を作り、体制・診断・監査資料を収集する。

<a id="GAP-14"></a>
### [GAP-14 認証・データ・端末の監査記録](../assurance/gaps/GAP-14.yaml)

認証基盤担当・端末管理担当・運用責任者　認証・データ・端末のログ取得点と保管・閲覧権限を設計する。

<a id="GAP-15"></a>
### [GAP-15 保存と通信の暗号化](../assurance/gaps/GAP-15.yaml)

基盤担当・セキュリティ担当　原資料の方式と採用環境の差を記録し、適用基準を確認する。

<a id="GAP-16"></a>
### [GAP-16 停止・架電切替・再開の運用](../assurance/gaps/GAP-16.yaml)

運用責任者・救急隊/医療機関の連絡担当・基盤担当　停止判断者・周知先・停止画面・架電切替・再開の責任分担を具体化する。

<a id="GAP-17"></a>
### [GAP-17 外部基準の適用版と条項照合](../assurance/gaps/GAP-17.yaml)

依頼者・情報管理責任者・基準照合担当　STD-02の版と対象業務が確認できるまで保留。4件の確定後も条項別の要求・実施証跡を確認してから再評価する。

<a id="GAP-18"></a>
### [GAP-18 国内保管・複製・冗長化](../assurance/gaps/GAP-18.yaml)

基盤担当・運用責任者・情報管理責任者　対象基盤と復旧目標を決め、保全範囲・保持削除との整合を確認する。

<a id="GAP-19"></a>
### [GAP-19 端末の離席・盗難・紛失対策](../assurance/gaps/GAP-19.yaml)

端末管理担当・運用責任者　対象端末、管理方式、盗難・紛失時の連絡と削除承認を決める。

<a id="GAP-20"></a>
### [GAP-20 情報保護の利用・提供・受付・改定の運用](../assurance/gaps/GAP-20.yaml)

依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。

<a id="GAP-21"></a>
### [GAP-21 ユーザビリティの実端末・利用者による確認](../assurance/gaps/GAP-21.yaml)

依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。

<a id="GAP-22"></a>
### [GAP-22 導入支援の教材・練習・実演・動画・訓練](../assurance/gaps/GAP-22.yaml)

依頼者・導入担当・操作を熟知した管理者　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。

<a id="GAP-23"></a>
### [GAP-23 取り下げ後の再表示と48時間非表示の優先関係](../assurance/gaps/GAP-23.yaml)

依頼者・業務/認可/時間制御の設計担当　DEC-24の候補をレビューし、合意した期待値をREVIEW-146と自動検証へ反映する。

<a id="GAP-24"></a>
### [GAP-24 電話での患者同定と実搬送への引き継ぎ](../assurance/gaps/GAP-24.yaml)

依頼者・救急隊/医療機関の業務運用担当　電話照合と搬送への引き継ぎの担当・確認順・記録を合意し、机上/模擬通話で検証する。

<a id="GAP-25"></a>
### [GAP-25 登録後の訂正・可否回答の参考利用・利用不能時の切替](../assurance/gaps/GAP-25.yaml)

依頼者・救急隊/医療機関の業務運用担当　運用担当・通常の手順・記録と復旧時の照合を確認し、机上/模擬通話で検証する。

[差異の対応計画へ戻る](gap-response-plan.md)
