# 別紙5の指示・注記・画面例の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

全4ページを43監査項目に整理しました。受入条件への対応28、一部対応・判断待ち3、例・推奨・実証の文脈12です。監査単位の件数であり、全UI部品数や実装の充足率ではありません。[照合記録](../assurance/decisions/DEC-31.yaml)に範囲を残しています。

登録後の編集禁止・電話での訂正伝達・可否回答の参考利用・利用不能時の切替・手動更新・取得困難な任意項目の省略を6仕様へ追加しました。追加分は未充足5・保留1の未実行です。ガイドの既知条件「一から入力し直す」は再起動仕様へ反映しましたが、[再起動の未指定条件](../assurance/decisions/DEC-28.yaml)と[通常手順への切替](../assurance/decisions/DEC-32.yaml)は判断待ちです。

操作・注意と、画面/端末の例・推奨・実証の参加者/連絡先を分けます。画面内の値・選択表示・件数を、固定初期値・全選択肢・臨床基準に転用しません。旧年代の画面例から変更後の年齢仕様を戻さず、ホームボタンの操作例を全端末へ強制しません。問い合わせ先へ連絡は送っていません。

共通の表題・役割・表裏・著作権表示はページの文脈として保持します。抜粋は折返し・空白を整え、「／」で複数箇所を区切っています。実装・人による訓練・端末操作の確認は別の判定です。

## 一覧

| 監査項目 | PDFページ | 対象役割 | 表裏 | 種類 | 処置 | 位置 |
|---|---|---|---|---|---|---|
| [GA-P01-01](../catalog/guide-audit/GA-P01-01.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順1・QRからカメラへの矢印 |
| [GA-P01-02](../catalog/guide-audit/GA-P01-02.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順2・上部の説明 |
| [GA-P01-03](../catalog/guide-audit/GA-P01-03.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順2・右下の注記 |
| [GA-P01-04](../catalog/guide-audit/GA-P01-04.yaml) | 1 | 救急隊 | オモテ | 注意事項 | 一部対応・判断待ち | 手順2・下部の注意枠前半 |
| [GA-P01-05](../catalog/guide-audit/GA-P01-05.yaml) | 1 | 救急隊 | オモテ | 推奨 | 例・推奨・実証の文脈 | 手順2・下部の注意枠後半 |
| [GA-P01-06](../catalog/guide-audit/GA-P01-06.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順3・説明と確認画面の登録ボタン |
| [GA-P01-07](../catalog/guide-audit/GA-P01-07.yaml) | 1 | 救急隊 | オモテ | 注意事項 | 受入条件へ対応（充足とは別） | 手順3・下部の注意枠前半 |
| [GA-P01-08](../catalog/guide-audit/GA-P01-08.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順3・下部の注意枠後半 |
| [GA-P01-09](../catalog/guide-audit/GA-P01-09.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順4・見出しと説明 |
| [GA-P01-10](../catalog/guide-audit/GA-P01-10.yaml) | 1 | 救急隊 | オモテ | 注意事項 | 受入条件へ対応（充足とは別） | 手順4・下部の注記 |
| [GA-P01-11](../catalog/guide-audit/GA-P01-11.yaml) | 1 | 救急隊 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順3・確認画面例の案内と前へボタン |
| [GA-P01-12](../catalog/guide-audit/GA-P01-12.yaml) | 1 | 救急隊 | オモテ | 画面の例 | 例・推奨・実証の文脈 | 手順1〜4・QR紙面と画面例 |
| [GA-P01-13](../catalog/guide-audit/GA-P01-13.yaml) | 1 | 救急隊 | オモテ | 画面の例 | 例・推奨・実証の文脈 | 手順4・SMS画面例 |
| [GA-P01-14](../catalog/guide-audit/GA-P01-14.yaml) | 1 | 救急隊 | オモテ | 注意事項 | 受入条件へ対応（充足とは別） | 手順2・右上の注記 |
| [GA-P02-01](../catalog/guide-audit/GA-P02-01.yaml) | 2 | 救急隊 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順5・説明、会話図、電話必須の注記 |
| [GA-P02-02](../catalog/guide-audit/GA-P02-02.yaml) | 2 | 救急隊 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 下部・未受電の医療機関からの回答とSMSの図 |
| [GA-P02-03](../catalog/guide-audit/GA-P02-03.yaml) | 2 | 救急隊 | ウラ | 注意事項 | 受入条件へ対応（充足とは別） | 下部・SMSの説明内の注記 |
| [GA-P02-04](../catalog/guide-audit/GA-P02-04.yaml) | 2 | 救急隊 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 下部・受入可と受入不可の説明 |
| [GA-P02-05](../catalog/guide-audit/GA-P02-05.yaml) | 2 | 救急隊 | ウラ | 実証の補足 | 例・推奨・実証の文脈 | 右上・補足情報の表 |
| [GA-P02-06](../catalog/guide-audit/GA-P02-06.yaml) | 2 | 救急隊 | ウラ | 注意事項 | 一部対応・判断待ち | 右下・困ったときは、第1項 |
| [GA-P02-07](../catalog/guide-audit/GA-P02-07.yaml) | 2 | 救急隊 | ウラ | 実証の補足 | 例・推奨・実証の文脈 | 右下・困ったときは、第2項 |
| [GA-P02-08](../catalog/guide-audit/GA-P02-08.yaml) | 2 | 救急隊 | ウラ | 画面の例 | 例・推奨・実証の文脈 | 左側・会話図と受入可通知の画面例 |
| [GA-P03-01](../catalog/guide-audit/GA-P03-01.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 左側・手順1と1-1〜1-2 |
| [GA-P03-02](../catalog/guide-audit/GA-P03-02.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 左側・手順1-3〜1-6 |
| [GA-P03-03](../catalog/guide-audit/GA-P03-03.yaml) | 3 | 医療機関 | オモテ | 端末操作の例 | 例・推奨・実証の文脈 | 左側・手順1-4〜1-5の端末操作 |
| [GA-P03-04](../catalog/guide-audit/GA-P03-04.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 右側・手順2の見出しと説明 |
| [GA-P03-05](../catalog/guide-audit/GA-P03-05.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 右上・患者がすぐに見つからないときの注記 |
| [GA-P03-06](../catalog/guide-audit/GA-P03-06.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 右上の更新案内と下部の脚注※1 |
| [GA-P03-07](../catalog/guide-audit/GA-P03-07.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 左下・青字の患者番号への注記 |
| [GA-P03-08](../catalog/guide-audit/GA-P03-08.yaml) | 3 | 医療機関 | オモテ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 右下・自院の受入可否回答の注記 |
| [GA-P03-09](../catalog/guide-audit/GA-P03-09.yaml) | 3 | 医療機関 | オモテ | 画面の例 | 例・推奨・実証の文脈 | 右側・一覧画面のスクリーンショット |
| [GA-P03-10](../catalog/guide-audit/GA-P03-10.yaml) | 3 | 医療機関 | オモテ | 画面の例 | 例・推奨・実証の文脈 | 左側・ログインとAuthenticatorと検証の画面例 |
| [GA-P04-01](../catalog/guide-audit/GA-P04-01.yaml) | 4 | 医療機関 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順3・説明文と下部の可否回答の注記 |
| [GA-P04-02](../catalog/guide-audit/GA-P04-02.yaml) | 4 | 医療機関 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 手順3・上部と右下の受入確定の注記 |
| [GA-P04-03](../catalog/guide-audit/GA-P04-03.yaml) | 4 | 医療機関 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 左下・画像欄への注記 |
| [GA-P04-04](../catalog/guide-audit/GA-P04-04.yaml) | 4 | 医療機関 | ウラ | 注意事項 | 受入条件へ対応（充足とは別） | 右下・受入確定の注記の※ |
| [GA-P04-05](../catalog/guide-audit/GA-P04-05.yaml) | 4 | 医療機関 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 右下・受入可と受入不可の注記 |
| [GA-P04-06](../catalog/guide-audit/GA-P04-06.yaml) | 4 | 医療機関 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 困ったときは・第1項前半 |
| [GA-P04-07](../catalog/guide-audit/GA-P04-07.yaml) | 4 | 医療機関 | ウラ | 操作・業務の指示 | 受入条件へ対応（充足とは別） | 困ったときは・第1項後半 |
| [GA-P04-08](../catalog/guide-audit/GA-P04-08.yaml) | 4 | 医療機関 | ウラ | 注意事項 | 一部対応・判断待ち | 困ったときは・第2項 |
| [GA-P04-09](../catalog/guide-audit/GA-P04-09.yaml) | 4 | 医療機関 | ウラ | 実証の補足 | 例・推奨・実証の文脈 | 右上・補足情報の表と※ |
| [GA-P04-10](../catalog/guide-audit/GA-P04-10.yaml) | 4 | 医療機関 | ウラ | 実証の補足 | 例・推奨・実証の文脈 | 困ったときは・第3項 |
| [GA-P04-11](../catalog/guide-audit/GA-P04-11.yaml) | 4 | 医療機関 | ウラ | 画面の例 | 例・推奨・実証の文脈 | 左側・患者詳細画面のスクリーンショット |

## ガイドの記載と対応理由

### GA-P01-01 救急車のQRからフォームを起動

出典: [FR-GUIDE-P01-01](../catalog/fragments/FR-GUIDE-P01-01.yaml)

抜粋: 救急車のQRコードをカメラで読み取る

指示・例の解釈: QRの読取・フォーム起動と車両への配布は別の仕様へ対応する。模擬QR台帳の登録だけを読取実績としない。

対応する末端仕様: [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-02 患者情報の入力

出典: [FR-GUIDE-P01-02](../catalog/fragments/FR-GUIDE-P01-02.yaml)

抜粋: 患者の氏名・性別・主訴・画像等を入力する

指示・例の解釈: 患者属性・性別・画像の入力/保持と選択へ対応する。取得困難時の省略はGA-P01-14で分けて確認する。

対応する末端仕様: [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-03 手入力の代わりに画像を登録

出典: [FR-GUIDE-P01-03](../catalog/fragments/FR-GUIDE-P01-03.yaml)

抜粋: 手入力ではなく、バイタルサイン等の画像登録も可能です

指示・例の解釈: バイタルサイン等を画像として登録する選択肢へ対応する。画像から値を自動抽出する要求や、バイタル入力方式の切替とは区別する。

対応する末端仕様: [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-04 最初の画像から10分後は一から入力

出典: [FR-GUIDE-P01-04](../catalog/fragments/FR-GUIDE-P01-04.yaml)

抜粋: 画像1枚目をアップロードしてから10分が経過するとWEBフォームが再起動されて一から入力し直す必要があり

指示・例の解釈: 一から入力し直すことを既知の要件へ反映する。自動再起動と再操作の関係、QR由来値、旧画像・旧時刻の扱いは未指定で、患者入力の引継ぎを自由な代替案にしない。

対応する末端仕様: [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R149](../catalog/specifications/SPEC-R149.yaml)

残る判断: [DEC-28](../assurance/decisions/DEC-28.yaml)

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-05 写真をあらかじめ撮影する推奨

出典: [FR-GUIDE-P01-05](../catalog/fragments/FR-GUIDE-P01-05.yaml)

抜粋: 予め撮影した写真をまとめてアップロードすることを推奨します

指示・例の解釈: 時間内の入力に関する推奨。あらかじめ撮影する方法だけを必須とし、その場で撮影する既存の要求を禁止しない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-06 入力内容を確認して登録

出典: [FR-GUIDE-P01-06](../catalog/fragments/FR-GUIDE-P01-06.yaml)

抜粋: 入力した患者情報を確認して登録する

指示・例の解釈: 確認内容の表示と登録成功後の遷移へ対応する。確認画面のサンプル値を初期値としてモデルへ投入しない。

対応する末端仕様: [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R99](../catalog/specifications/SPEC-R99.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-07 救急隊の登録後の患者情報修正を禁止

出典: [FR-GUIDE-P01-07](../catalog/fragments/FR-GUIDE-P01-07.yaml)

抜粋: 登録後の修正は不可能であるため

指示・例の解釈: 救急隊の登録後の変更禁止を追加する。医療機関による入力変更禁止とは対象役割を分け、登録前の戻る操作を禁止しない。

対応する末端仕様: [SPEC-R152](../catalog/specifications/SPEC-R152.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-08 登録後の訂正内容は電話で伝達

出典: [FR-GUIDE-P01-08](../catalog/fragments/FR-GUIDE-P01-08.yaml)

抜粋: 医療機関に電話で修正内容をご連絡ください

指示・例の解釈: 訂正内容の伝達を人の業務として追加する。通知レコードの作成や電話済みの申告を、実際の訂正伝達とみなさない。

対応する末端仕様: [SPEC-R153](../catalog/specifications/SPEC-R153.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-09 登録した患者情報と番号を確認

出典: [FR-GUIDE-P01-09](../catalog/fragments/FR-GUIDE-P01-09.yaml)

抜粋: 患者番号を確認／登録した患者情報を確認して搬送調整に進む

指示・例の解釈: 保存後の情報・患者番号の表示を確認する仕様へ対応する。採番の実行だけでは専用完了画面の表示確認にならない。

対応する末端仕様: [SPEC-R100](../catalog/specifications/SPEC-R100.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-10 電話調整では患者番号を提示

出典: [FR-GUIDE-P01-10](../catalog/fragments/FR-GUIDE-P01-10.yaml)

抜粋: 医療機関に架電する際に「患者番号」は必要です

指示・例の解釈: 共通番号による患者の同定へ対応する。番号の画面表示と電話で双方が同じ患者を確認することは別。

対応する末端仕様: [SPEC-R150](../catalog/specifications/SPEC-R150.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-11 登録前は前へ戻って訂正

出典: [FR-GUIDE-P01-11](../catalog/fragments/FR-GUIDE-P01-11.yaml)

抜粋: 誤りがある場合、ページ下部の「前へ」ボタンより内容を修正してください。

指示・例の解釈: 登録前の確認画面で戻る操作であり、登録後の修正禁止と矛盾しない。画像の期限延長は意味しない。

対応する末端仕様: [SPEC-R98](../catalog/specifications/SPEC-R98.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-12 QRと入力・完了画面の値は例示

出典: [FR-GUIDE-P01-12](../catalog/fragments/FR-GUIDE-P01-12.yaml)

抜粋: QRコード／Sample／患者情報入力画面／入力内容確認画面／登録完了画面

指示・例の解釈: QR・患者番号・氏名・生年月日・車両・選択欄・ブラウザの図例を保持する。実マスタ、固定初期値、全選択肢、対応端末の全範囲には転用しない。登録前後の区別は各指示の項目で扱う。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-13 登録SMSの年代表示は画面例

出典: [FR-GUIDE-P01-13](../catalog/fragments/FR-GUIDE-P01-13.yaml)

抜粋: 患者情報の登録が完了しました。／年齢：50代

指示・例の解釈: 画面例は年代を示すが、別紙1の2025-02-16の変更を持つSPEC-R18/R142を年代へ戻さない。例中の値・日時・通知文を最新仕様の定数にしない。

対応する末端仕様:

残る判断: [DEC-23](../assurance/decisions/DEC-23.yaml)

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P01-14 取得困難な患者情報の省略

出典: [FR-GUIDE-P01-14](../catalog/fragments/FR-GUIDE-P01-14.yaml)

抜粋: 患者情報（氏名等）の取得が困難な項目は未入力で登録可能です

指示・例の解釈: 任意項目の省略を、入力値の保持や全項目の無条件省略と分ける。SMS番号等の必須条件を緩和しない。

対応する末端仕様: [SPEC-R157](../catalog/specifications/SPEC-R157.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-01 電話で患者を照合し搬送先を確定

出典: [FR-GUIDE-P02-01](../catalog/fragments/FR-GUIDE-P02-01.yaml)

抜粋: 医療機関に架電し、患者の搬送先を確定／患者搬送先の「確定」には、救急隊と医療機関で必ず”電話”してください

指示・例の解釈: 可否回答と電話での合意・患者同定を分ける。会話の患者番号は例であり、新しい固定番号や無条件の確定規則にしない。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R150](../catalog/specifications/SPEC-R150.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-02 自主的な可否回答をSMSで知らせる

出典: [FR-GUIDE-P02-02](../catalog/fragments/FR-GUIDE-P02-02.yaml)

抜粋: 医療機関側システムで受入可否が回答された場合、SMS通知があります

指示・例の解釈: 救急隊への通知と回答通知の本文条件へ対応する。模擬記録と実SMSの配信・到達は区別する。

対応する末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-03 全患者への自主回答を前提にしない

出典: [FR-GUIDE-P02-03](../catalog/fragments/FR-GUIDE-P02-03.yaml)

抜粋: 全ての患者情報に、医療機関が受入可否を回答するわけではありません

指示・例の解釈: 自主回答なしでも電話合意後に確定できる既存の仕様へ対応する。未回答を受入不可や必須回答漏れとみなさない。

対応する末端仕様: [SPEC-R08](../catalog/specifications/SPEC-R08.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-04 可否回答は架電先選定の参考

出典: [FR-GUIDE-P02-04](../catalog/fragments/FR-GUIDE-P02-04.yaml)

抜粋: 救急隊が架電先を選ぶ際の参考情報にしてください／受入可：積極的に架電する／受入不可：架電の優先度を下げる

指示・例の解釈: 人による架電先の検討として追加する。受入可を搬送確定に、受入不可を架電禁止に、画面例を自動順位付けアルゴリズムに読み替えない。

対応する末端仕様: [SPEC-R154](../catalog/specifications/SPEC-R154.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-05 実証参加医療機関の一覧

出典: [FR-GUIDE-P02-05](../catalog/fragments/FR-GUIDE-P02-05.yaml)

抜粋: 実証参加医療機関一覧（順不同）

指示・例の解釈: 実証時の8医療機関を示す表。表全体を出典として保持し、現在の参加機関・実行モデルの固定マスタ・優先順位とは扱わない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-06 利用不能時は通常の搬送調整へ切替

出典: [FR-GUIDE-P02-06](../catalog/fragments/FR-GUIDE-P02-06.yaml)

抜粋: システムにアクセスできない、端末が故障した等により、本システムを用いた搬送調整を実施できない現場では、通常の方法に切り替えて搬送調整を行ってください

指示・例の解釈: 切替要求は採用する。通常の方法の具体手順、担当、記録、復旧後の照合はこの資料から決まらないため、合意前に代行処理や自動再送を作らない。

対応する末端仕様: [SPEC-R155](../catalog/specifications/SPEC-R155.yaml)

残る判断: [DEC-32](../assurance/decisions/DEC-32.yaml)

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-07 実証時の問い合わせ先

出典: [FR-GUIDE-P02-07](../catalog/fragments/FR-GUIDE-P02-07.yaml)

抜粋: 実証に関する問合せ先

指示・例の解釈: 掲載連絡先は実証当時の資料情報として保持する。現在も対応する窓口やこのモデルの通知先とは確認しておらず、連絡を送信しない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P02-08 会話とSMSの患者・医療機関の例

出典: [FR-GUIDE-P02-08](../catalog/fragments/FR-GUIDE-P02-08.yaml)

抜粋: 受入できます/受入できません。／【”受入可”の回答あり】

指示・例の解釈: 番号・日時・医療機関名と通知本文の例であり、画面例の文字列を運用データや全イベント共通の通知仕様へ昇格しない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-01 ユーザー名とパスワードからログイン

出典: [FR-GUIDE-P03-01](../catalog/fragments/FR-GUIDE-P03-01.yaml)

抜粋: ユーザー名・パスワードを入力して「ログイン」を押下し

指示・例の解釈: 医療機関の認証入口と認証完了後の遷移へ対応する。救急隊のログイン不要入口と混同しない。

対応する末端仕様: [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-02 Authenticatorの6桁コードで検証

出典: [FR-GUIDE-P03-02](../catalog/fragments/FR-GUIDE-P03-02.yaml)

抜粋: Authenticatorで確認した6桁のコードを入力する／6桁のコードを入力し「検証」を押下する

指示・例の解釈: 既存REVIEW-21が持つ二要素の確認手順へ対応する。コードの期限・再使用・試行制限は画面例から補完しない。

対応する末端仕様: [SPEC-R21](../catalog/specifications/SPEC-R21.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-03 端末のアプリ切替とコピーの案内

出典: [FR-GUIDE-P03-03](../catalog/fragments/FR-GUIDE-P03-03.yaml)

抜粋: 6桁のコードを確認する（タップでコピー可）／ホームボタンを素早く2回押下し開いていた救急PF（Safari）の画面に切り替える

指示・例の解釈: 掲載端末での操作案内。すべての対象端末にホームボタンや同じ切替方法があると仮定しない。認証の成功とは別に利用端末ごとの手順を確認する。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-04 調整中患者の一覧と表示項目

出典: [FR-GUIDE-P03-04](../catalog/fragments/FR-GUIDE-P03-04.yaml)

抜粋: 搬送先を調整中の患者情報（登録日時・性別・年代・主訴等）を一覧上で確認する

指示・例の解釈: 対象条件と一覧項目を対応づける。年代の表記は原文として保持し、別紙1の変更後の年齢算出と区別する。旧表示へ戻したり年齢計算の未指定条件を推測したりしない。

対応する末端仕様: [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [SPEC-R18](../catalog/specifications/SPEC-R18.yaml)

残る判断: [DEC-08](../assurance/decisions/DEC-08.yaml)

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-05 患者番号の末尾で検索

出典: [FR-GUIDE-P03-05](../catalog/fragments/FR-GUIDE-P03-05.yaml)

抜粋: 患者番号の末尾の数字で検索するか

指示・例の解釈: 末尾数字検索へ対応する。最小桁数や別紙1の「患者番号等」の他の検索項目までは決まらず、DEC-27を解決済みにしない。

対応する末端仕様: [SPEC-R114](../catalog/specifications/SPEC-R114.yaml)

残る判断: [DEC-27](../assurance/decisions/DEC-27.yaml)

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-06 患者を探すときのページ更新

出典: [FR-GUIDE-P03-06](../catalog/fragments/FR-GUIDE-P03-06.yaml)

抜粋: ページの更新をお試しください／URL欄の↻を押下するか、スマートフォン同様に下方向へのスワイプ

指示・例の解釈: 利用者による手動更新を定期自動リロードと分ける。実端末ごとの方法を確認し、更新で保有権限や期限が変わるとはみなさない。

対応する末端仕様: [SPEC-R156](../catalog/specifications/SPEC-R156.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-07 電話の患者番号から詳細を開く

出典: [FR-GUIDE-P03-07](../catalog/fragments/FR-GUIDE-P03-07.yaml)

抜粋: 救急隊との電話にて「患者番号」が伝えられ、青字の患者番号から開く患者情報の詳細画面を確認しながら搬送調整を行います

指示・例の解釈: 番号照合と一覧から同じ患者の詳細への遷移へ対応する。リンクの青色だけを識別条件にしない。

対応する末端仕様: [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-08 自院の回答と未回答の空欄

出典: [FR-GUIDE-P03-08](../catalog/fragments/FR-GUIDE-P03-08.yaml)

抜粋: 自院が回答した受入可否が「受入可」または「受入不可」で表示されます／受入可否を未回答の場合は空欄です

指示・例の解釈: 自院の回答を表示し、未回答の空欄を保持する。詳細画面の未回答文言とは表示場所が異なる。

対応する末端仕様: [SPEC-R110](../catalog/specifications/SPEC-R110.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-09 一覧の件数・患者・検索欄の画面例

出典: [FR-GUIDE-P03-09](../catalog/fragments/FR-GUIDE-P03-09.yaml)

抜粋: 搬送先調整中の患者一覧／自院が受入確定した患者一覧

指示・例の解釈: 患者の値、件数、並び、フィルタ表示、年代は図例。全患者の回答必須、固定4件、特定の並び順、入力選択肢の全範囲を導出しない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P03-10 認証画面とアプリアイコンの例

出典: [FR-GUIDE-P03-10](../catalog/fragments/FR-GUIDE-P03-10.yaml)

抜粋: Salesforce Authenticator／IDを検証

指示・例の解釈: 提供製品と画面・アプリの例。図中の資格情報やコードを実行データ・証跡の秘密値へ転記せず、模擬ユーザー台帳を実認証と扱わない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-01 電話前の自主的な受入可否回答

出典: [FR-GUIDE-P04-01](../catalog/fragments/FR-GUIDE-P04-01.yaml)

抜粋: 救急隊と電話前であれば「受入可」または「受入不可」を回答する

指示・例の解釈: 電話前の自主回答と表示ボタンへ対応する。全患者への回答を必須にしない。

対応する末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-02 電話で搬送が確定した後に受入確定を登録

出典: [FR-GUIDE-P04-02](../catalog/fragments/FR-GUIDE-P04-02.yaml)

抜粋: 救急隊との電話で自院への搬送が確定した際は「受入確定」を登録する

指示・例の解釈: 電話合意後の確定操作へ対応する。受入可の回答と確定を同一にしない。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-03 登録した画像を詳細で表示

出典: [FR-GUIDE-P04-03](../catalog/fragments/FR-GUIDE-P04-03.yaml)

抜粋: 登録されたバイタルサインやお薬手帳等の画像が表示されます

指示・例の解釈: 登録画像の表示とサムネイルの仕様へ対応する。画像の内容を臨床判断や文字認識へ自動変換する要求ではない。

対応する末端仕様: [SPEC-R107](../catalog/specifications/SPEC-R107.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-04 確定後の閲覧先と氏名・生年月日

出典: [FR-GUIDE-P04-04](../catalog/fragments/FR-GUIDE-P04-04.yaml)

抜粋: 受入確定した患者情報は、受入確定した医療機関のみが参照可能となり、患者の氏名・生年月日が表示されます

指示・例の解釈: 確定先の閲覧と追加項目へ対応する。YDEビューの射影と全参照経路での認可の実現は別。

対応する末端仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-05 自主回答は架電先選定の情報

出典: [FR-GUIDE-P04-05](../catalog/fragments/FR-GUIDE-P04-05.yaml)

抜粋: 医療機関側から自主的に受入可否を救急隊へ伝達し、救急隊が架電先を選定する情報として活用されます

指示・例の解釈: 救急隊ガイドの参考利用と対応づける。医療機関の回答だけで搬送先が確定するとは扱わない。

対応する末端仕様: [SPEC-R154](../catalog/specifications/SPEC-R154.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-06 ホームへ戻る等の画面案内に従う

出典: [FR-GUIDE-P04-06](../catalog/fragments/FR-GUIDE-P04-06.yaml)

抜粋: 「医療機関向けサイトのホームに戻る」等の案内が表示された際には、画面の案内に沿った操作をお願いします

指示・例の解釈: 既存の復帰案内・未実施計画REVIEW-87へ対応する。表示メッセージの確認を実際の利用不能時の業務切替と混同しない。

対応する末端仕様: [SPEC-R87](../catalog/specifications/SPEC-R87.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-07 読込中に遷移しない場合の更新

出典: [FR-GUIDE-P04-07](../catalog/fragments/FR-GUIDE-P04-07.yaml)

抜粋: 画面が読込中で遷移しない等の場合には、ページの更新をお試しください

指示・例の解釈: 手動更新の利用場面を追加する。二重登録の有無等の細則は合意して確認し、無条件の操作再送とは解釈しない。

対応する末端仕様: [SPEC-R156](../catalog/specifications/SPEC-R156.yaml)

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-08 医療機関の利用不能時の切替

出典: [FR-GUIDE-P04-08](../catalog/fragments/FR-GUIDE-P04-08.yaml)

抜粋: システムにアクセスできない、端末が故障した等により、本システムを用いた搬送調整を実施できない現場では、通常の方法に切り替えて搬送調整を行ってください

指示・例の解釈: 救急隊側と同じ切替要求を医療機関にも保持する。両側の担当と通常手順、復旧時の照合は確認待ち。

対応する末端仕様: [SPEC-R155](../catalog/specifications/SPEC-R155.yaml)

残る判断: [DEC-32](../assurance/decisions/DEC-32.yaml)

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-09 実証参加消防局・消防本部と参加範囲

出典: [FR-GUIDE-P04-09](../catalog/fragments/FR-GUIDE-P04-09.yaml)

抜粋: 実証参加消防局・消防本部（順不同）／各消防局・消防本部管轄エリア内の全救急隊が本実証に参加します

指示・例の解釈: 2組織と当時の実証参加範囲を示す。現在の参加者・認可対象・実行モデルの固定マスタへ自動転記しない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-10 医療機関ガイドの実証問い合わせ先

出典: [FR-GUIDE-P04-10](../catalog/fragments/FR-GUIDE-P04-10.yaml)

抜粋: 実証に関する問合せ先

指示・例の解釈: 実証時点の連絡先であり、現在の運用窓口としての有効性は未確認。連絡や通知を送信しない。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。
### GA-P04-11 患者詳細の画像・臨床値・回答の例

出典: [FR-GUIDE-P04-11](../catalog/fragments/FR-GUIDE-P04-11.yaml)

抜粋: 患者情報／画像（3）／受入可否（1）

指示・例の解釈: 画面例の数値、選択表示、画像枚数、患者番号、住所、電話番号等を初期値・臨床基準・全選択肢・必須件数へ変換しない。既存の項目・画面契約への照合と、全選択肢の未確定を区別する。

対応する末端仕様:

残る判断:

担当: Codex（資料照合）。依頼者・救急隊/医療機関の運用担当（運用と端末条件の判断）。

次の確認: 判断記録の確認事項を合意し、未実施計画で確認する。例・推奨・実証の文脈は適用範囲を保ち、実装済みに数えない。

## 対応先の受入条件と実装・運用の判定

取り込み対応と充足・実行状態は別です。YAMLの構造検査を人による未実施計画の実績へ転用しません。

| 監査項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
| [GA-P04-01](../catalog/guide-audit/GA-P04-01.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| [GA-P02-01](../catalog/guide-audit/GA-P02-01.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [GA-P04-02](../catalog/guide-audit/GA-P04-02.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [GA-P02-03](../catalog/guide-audit/GA-P02-03.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [GA-P04-01](../catalog/guide-audit/GA-P04-01.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [GA-P01-09](../catalog/guide-audit/GA-P01-09.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | 完了画面の内容と保存済みレコードを照合し、自動採番した患者番号を確認できることを確かめる。採番そのものはSPEC-R01で別評価する。 | [AS-R100](../assurance/assessments/AS-R100.yaml) | 未充足 | false |
| [GA-P04-04](../catalog/guide-audit/GA-P04-04.yaml) | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。 | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | false |
| [GA-P04-03](../catalog/guide-audit/GA-P04-03.yaml) | [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) | 登録済み画像とサムネイルが対応し、選んだ画像の拡大画面へ進むことを確認する。入力中の画像候補表示SPEC-R95と画像公開期限SPEC-R51を区別する。 | [AS-R107](../assurance/assessments/AS-R107.yaml) | 未充足 | false |
| [GA-P03-04](../catalog/guide-audit/GA-P03-04.yaml) | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 調整中・自院確定・他院確定を用意し、対象条件とホーム/メニューからの入口を確認する。認証済みで閲覧条件を満たす参加医療機関を通知先・通知先外に分け、公開期間内の同じ調整中患者を双方から確認する。確定後は他院からの参照を拒否し、公開期限後は一覧に出さない。 | [AS-R109](../assurance/assessments/AS-R109.yaml) | 部分充足 | true |
| [GA-P03-04](../catalog/guide-audit/GA-P03-04.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 二つの医療機関で回答を変え、自院の回答だけが受入可/受入不可として表示され、未回答時は空欄であることを確認する。 | [AS-R110](../assurance/assessments/AS-R110.yaml) | 未充足 | false |
| [GA-P03-08](../catalog/guide-audit/GA-P03-08.yaml) | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 二つの医療機関で回答を変え、自院の回答だけが受入可/受入不可として表示され、未回答時は空欄であることを確認する。 | [AS-R110](../assurance/assessments/AS-R110.yaml) | 未充足 | false |
| [GA-P03-05](../catalog/guide-audit/GA-P03-05.yaml) | [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) | 番号全体と末尾数字で対象患者を検索できるか確認する。最小桁数・空入力・ゼロ件・並び順は記載がなく、勝手に完全一致だけへ限定しない。 | [AS-R114](../assurance/assessments/AS-R114.yaml) | 未充足 | false |
| [GA-P03-07](../catalog/guide-audit/GA-P03-07.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | 三つの入口で別の患者を選び、遷移後の患者番号・状態・表示条件が選択した患者と一致することを確認する。 | [AS-R116](../assurance/assessments/AS-R116.yaml) | 未充足 | false |
| [GA-P04-01](../catalog/guide-audit/GA-P04-01.yaml) | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 未回答・受入可・受入不可の各条件で両ボタンを確認する。既存の初回回答と回答更新の操作へ対応づけるが、汎用メニューがあるだけで専用ボタンの実現としない。 | [AS-R121](../assurance/assessments/AS-R121.yaml) | 未充足 | false |
| [GA-P04-02](../catalog/guide-audit/GA-P04-02.yaml) | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | 電話での合意と申告を区別して確認し、実行ボタンの原文・患者・自院・確定後の表示を確認する。状態と搬送先の保存はSPEC-R07/R09で扱い、実行後の画面遷移先は未指定として残す。 | [AS-R124](../assurance/assessments/AS-R124.yaml) | 未充足 | false |
| [GA-P03-01](../catalog/guide-audit/GA-P03-01.yaml) | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | ログイン状態とログアウト状態の両入口、両要素完了後のホーム遷移を確認する。片方の入力だけでは完了と扱わない。認証の実体はSPEC-R21で別に評価する。 | [AS-R128](../assurance/assessments/AS-R128.yaml) | 未充足 | false |
| [GA-P02-02](../catalog/guide-audit/GA-P02-02.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [GA-P01-01](../catalog/guide-audit/GA-P01-01.yaml) | [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | 試験用の紙媒体QRを読み取り、プリセットされる車両番号・QR台帳の車両番号・配置先の試験車両番号が一致することを確認する。別車両用の紙を配置した例を不一致として識別する。 | [AS-R137](../assurance/assessments/AS-R137.yaml) | 未充足 | false |
| [GA-P04-04](../catalog/guide-audit/GA-P04-04.yaml) | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 他院の画面・直接参照・APIからアクセスできず、不正アクセス時にエラーを返す。 | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | true |
| [GA-P02-02](../catalog/guide-audit/GA-P02-02.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| [GA-P01-01](../catalog/guide-audit/GA-P01-01.yaml) | [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) | 試験用QRを実端末で読み取り、読取結果から患者情報登録フォームが開いて入力を開始できることを、QR・遷移先・端末の操作記録で確認する。URLを手入力して開くことやQR台帳の登録だけで代用しない。ログイン不要はSPEC-R136、プリセットはSPEC-R40と併せて確認する。 | [AS-R148](../assurance/assessments/AS-R148.yaml) | 未充足 | false |
| [GA-P01-04](../catalog/guide-audit/GA-P01-04.yaml) | [SPEC-R149](../catalog/specifications/SPEC-R149.yaml) | 期限経過後の無効化と再起動要求をSPEC-R16で確認した上で、患者情報を一から入力し直せることを実端末で確認する。自動再起動と利用者の再操作の関係、QR由来の値・旧画像・旧時刻・再登録条件はDEC-28の合意後に期待値を確定する。患者の入力値の引継ぎを無条件の代替案とせず、期限を勝手にリセットして充足にしない。 | [AS-R149](../assurance/assessments/AS-R149.yaml) | 保留 | false |
| [GA-P01-10](../catalog/guide-audit/GA-P01-10.yaml) | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| [GA-P02-01](../catalog/guide-audit/GA-P02-01.yaml) | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| [GA-P03-07](../catalog/guide-audit/GA-P03-07.yaml) | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| [GA-P01-07](../catalog/guide-audit/GA-P01-07.yaml) | [SPEC-R152](../catalog/specifications/SPEC-R152.yaml) | 救急隊の利用者で登録済みの氏名・主訴等を変更できないことを、提供する編集経路で確認する。登録前の前へ操作による訂正は可能であることを比較する。医療機関の禁止はSPEC-R135、訂正内容の伝達はSPEC-R153で扱う。 | [AS-R152](../assurance/assessments/AS-R152.yaml) | 未充足 | false |
| [GA-P01-08](../catalog/guide-audit/GA-P01-08.yaml) | [SPEC-R153](../catalog/specifications/SPEC-R153.yaml) | 架空患者の登録後に訂正が必要な内容を用意し、救急隊役が医療機関役へ訂正内容を伝える模擬通話を行う。共通番号の照合はSPEC-R150と合わせて確認する。登録原本を勝手に変更せず、何を伝達・確認したかを実施記録に残す。 | [AS-R153](../assurance/assessments/AS-R153.yaml) | 未充足 | false |
| [GA-P02-04](../catalog/guide-audit/GA-P02-04.yaml) | [SPEC-R154](../catalog/specifications/SPEC-R154.yaml) | 受入可・受入不可・未回答を含む架空事案で、救急隊役が参考情報を読み、架電候補と理由を説明できることを机上で確認する。受入不可を架電禁止に、未回答を受入不可に、受入可を電話不要の確定に読み替えない。自動の順位計算や臨床判断は追加しない。 | [AS-R154](../assurance/assessments/AS-R154.yaml) | 未充足 | false |
| [GA-P04-05](../catalog/guide-audit/GA-P04-05.yaml) | [SPEC-R154](../catalog/specifications/SPEC-R154.yaml) | 受入可・受入不可・未回答を含む架空事案で、救急隊役が参考情報を読み、架電候補と理由を説明できることを机上で確認する。受入不可を架電禁止に、未回答を受入不可に、受入可を電話不要の確定に読み替えない。自動の順位計算や臨床判断は追加しない。 | [AS-R154](../assurance/assessments/AS-R154.yaml) | 未充足 | false |
| [GA-P02-06](../catalog/guide-audit/GA-P02-06.yaml) | [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) | DEC-32で通常の手順・担当・記録と復旧時の照合を合意してから、アクセス不能と端末故障を机上で再現し、両役割が合意した手順へ切り替えられるか確認する。合意前は具体的な代替手順を推定せず、エラー文の表示だけで業務切替を確認済みにしない。 | [AS-R155](../assurance/assessments/AS-R155.yaml) | 保留 | false |
| [GA-P04-08](../catalog/guide-audit/GA-P04-08.yaml) | [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) | DEC-32で通常の手順・担当・記録と復旧時の照合を合意してから、アクセス不能と端末故障を机上で再現し、両役割が合意した手順へ切り替えられるか確認する。合意前は具体的な代替手順を推定せず、エラー文の表示だけで業務切替を確認済みにしない。 | [AS-R155](../assurance/assessments/AS-R155.yaml) | 保留 | false |
| [GA-P03-06](../catalog/guide-audit/GA-P03-06.yaml) | [SPEC-R156](../catalog/specifications/SPEC-R156.yaml) | 対象端末とブラウザを決め、患者を探す場面と読込停滞の場面で、利用者の更新操作後に情報を再取得して操作を再開できるか確認する。端末ごとに利用可能な操作を確認する。認可・表示期限を保持し、定期自動リロードSPEC-R111や業務操作の自動再送と同一にしない。更新中の重複送信等の未指定条件は別途合意する。 | [AS-R156](../assurance/assessments/AS-R156.yaml) | 未充足 | false |
| [GA-P04-07](../catalog/guide-audit/GA-P04-07.yaml) | [SPEC-R156](../catalog/specifications/SPEC-R156.yaml) | 対象端末とブラウザを決め、患者を探す場面と読込停滞の場面で、利用者の更新操作後に情報を再取得して操作を再開できるか確認する。端末ごとに利用可能な操作を確認する。認可・表示期限を保持し、定期自動リロードSPEC-R111や業務操作の自動再送と同一にしない。更新中の重複送信等の未指定条件は別途合意する。 | [AS-R156](../assurance/assessments/AS-R156.yaml) | 未充足 | false |
| [GA-P01-14](../catalog/guide-audit/GA-P01-14.yaml) | [SPEC-R157](../catalog/specifications/SPEC-R157.yaml) | 取得困難とした氏名等の任意項目を省略して確認・登録へ進めることを確認する。入力済みの値は保持し、SMS番号等の必須項目を欠いたケースは別に拒否を確認する。省略可能な範囲は項目の原資料・契約と突き合わせる。 | [AS-R157](../assurance/assessments/AS-R157.yaml) | 未充足 | false |
| [GA-P01-04](../catalog/guide-audit/GA-P01-04.yaml) | [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | 10分ちょうど以降の次へ・登録を止め、遷移ボタンのない時間経過再起動要求画面を表示する。追加画像や患者登録で最初の画像時刻を延長しない。 | [AS-R16](../assurance/assessments/AS-R16.yaml) | 部分充足 | true |
| [GA-P03-04](../catalog/guide-audit/GA-P03-04.yaml) | [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | 登録基準日と誕生日の前後で年齢が正しく求まり、一覧・詳細・通知へ反映される。 | [AS-R18](../assurance/assessments/AS-R18.yaml) | 部分充足 | true |
| [GA-P03-01](../catalog/guide-audit/GA-P03-01.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| [GA-P03-02](../catalog/guide-audit/GA-P03-02.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| [GA-P01-02](../catalog/guide-audit/GA-P01-02.yaml) | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | 登録した値を保持する。生年月日の入力操作と妥当な日付の検証は別仕様で評価する。 | [AS-R33](../assurance/assessments/AS-R33.yaml) | 充足 | true |
| [GA-P01-02](../catalog/guide-audit/GA-P01-02.yaml) | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | 選択肢が原資料と一致し、選択外の値を拒否する。 | [AS-R34](../assurance/assessments/AS-R34.yaml) | 部分充足 | true |
| [GA-P04-06](../catalog/guide-audit/GA-P04-06.yaml) | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | 入力不備・画面遷移失敗等の想定条件を決め、メッセージから次の対応を選び、復帰又は代替手段へ移れるか確認する。 | [AS-R87](../assurance/assessments/AS-R87.yaml) | 未評価 | false |
| [GA-P01-02](../catalog/guide-audit/GA-P01-02.yaml) | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | 1枚と複数枚の選択を実端末で試し、選択画像が候補として登録されることを確認する。 | [AS-R93](../assurance/assessments/AS-R93.yaml) | 未充足 | false |
| [GA-P01-03](../catalog/guide-audit/GA-P01-03.yaml) | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | 1枚と複数枚の選択を実端末で試し、選択画像が候補として登録されることを確認する。 | [AS-R93](../assurance/assessments/AS-R93.yaml) | 未充足 | false |
| [GA-P01-02](../catalog/guide-audit/GA-P01-02.yaml) | [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | 対象端末で入力画面から撮影し、撮影した画像が候補へ追加されることを確認する。権限拒否等の仕様は別途確定する。 | [AS-R94](../assurance/assessments/AS-R94.yaml) | 未充足 | false |
| [GA-P01-03](../catalog/guide-audit/GA-P01-03.yaml) | [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | 対象端末で入力画面から撮影し、撮影した画像が候補へ追加されることを確認する。権限拒否等の仕様は別途確定する。 | [AS-R94](../assurance/assessments/AS-R94.yaml) | 未充足 | false |
| [GA-P01-02](../catalog/guide-audit/GA-P01-02.yaml) | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | 複数候補から登録対象を選び、登録結果が選択した集合と一致することを確認する。未選択候補の消去・保管条件は別途確認する。 | [AS-R96](../assurance/assessments/AS-R96.yaml) | 未充足 | false |
| [GA-P01-03](../catalog/guide-audit/GA-P01-03.yaml) | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | 複数候補から登録対象を選び、登録結果が選択した集合と一致することを確認する。未選択候補の消去・保管条件は別途確認する。 | [AS-R96](../assurance/assessments/AS-R96.yaml) | 未充足 | false |
| [GA-P01-06](../catalog/guide-audit/GA-P01-06.yaml) | [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | 有効な入力で確認画面へ進み、表示と入力内容を照合する。不正入力の拒否と画像10分の条件は既存仕様と合わせて確認する。 | [AS-R97](../assurance/assessments/AS-R97.yaml) | 未充足 | false |
| [GA-P01-11](../catalog/guide-audit/GA-P01-11.yaml) | [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) | 文字・選択値・画像候補を含む入力で前へ戻り、値が保持され修正できることを確認する。画像期限は戻る操作で延長したと扱わない。 | [AS-R98](../assurance/assessments/AS-R98.yaml) | 未充足 | false |
| [GA-P01-06](../catalog/guide-audit/GA-P01-06.yaml) | [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) | 有効な確認内容の登録成功後に完了画面へ進む。失敗時の表示条件は別途確定し、失敗を成功として表示しない。 | [AS-R99](../assurance/assessments/AS-R99.yaml) | 未充足 | false |
