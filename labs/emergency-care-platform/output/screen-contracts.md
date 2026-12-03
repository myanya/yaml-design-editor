# 原画面の表示・遷移とモデルの対応

YAML原本からYDEで生成しています。直接編集しません。
画面契約で、未登録の入力・登録後の情報・時間超過、調整中・自院確定後、一覧と詳細を分けています。
同じ画面IDに条件違いの契約があります。保持先・代替操作への対応は実装済みや充足を意味しません。

| 画面契約 | 原画面 | 役割 | データ段階 | 遷移の記載 |
|---|---|---|---|---|
| [SCREEN-01 患者入力から確認・時間超過へ](../catalog/screens/SCREEN-01.yaml) | [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) | 救急隊 | 未登録の入力 | 遷移を指定 |
| [SCREEN-02 入力内容確認と前へ戻る際の保持](../catalog/screens/SCREEN-02.yaml) | [ITEM-SCREEN-1-1-2-2](../catalog/items/ITEM-SCREEN-1-1-2-2.yaml) | 救急隊 | 未登録の入力 | 遷移を指定 |
| [SCREEN-03 登録完了の表示と次の遷移](../catalog/screens/SCREEN-03.yaml) | [ITEM-SCREEN-1-1-2-3](../catalog/items/ITEM-SCREEN-1-1-2-3.yaml) | 救急隊 | 登録後の情報 | 遷移を指定 |
| [SCREEN-04 通知先医療機関の名称一覧](../catalog/screens/SCREEN-04.yaml) | [ITEM-SCREEN-1-1-2-4](../catalog/items/ITEM-SCREEN-1-1-2-4.yaml) | 救急隊 | 登録後の情報 | 個別遷移は未指定 |
| [SCREEN-05 時間超過後の再起動要求](../catalog/screens/SCREEN-05.yaml) | [ITEM-SCREEN-1-1-2-5](../catalog/items/ITEM-SCREEN-1-1-2-5.yaml) | 救急隊 | 時間超過した入力 | 遷移ボタンなし |
| [SCREEN-06 調整中の患者詳細](../catalog/screens/SCREEN-06.yaml) | [ITEM-SCREEN-1-2-5-4](../catalog/items/ITEM-SCREEN-1-2-5-4.yaml) | 医療機関 | 登録後の情報 | 遷移を指定 |
| [SCREEN-07 自院確定後の患者詳細](../catalog/screens/SCREEN-07.yaml) | [ITEM-SCREEN-1-2-5-4](../catalog/items/ITEM-SCREEN-1-2-5-4.yaml) | 医療機関 | 登録後の情報 | 遷移を指定 |
| [SCREEN-08 登録済み画像の拡大](../catalog/screens/SCREEN-08.yaml) | [ITEM-SCREEN-1-2-5-5](../catalog/items/ITEM-SCREEN-1-2-5-5.yaml) | 医療機関 | 登録後の情報 | 個別遷移は未指定 |
| [SCREEN-09 搬送先調整中の患者一覧](../catalog/screens/SCREEN-09.yaml) | [ITEM-SCREEN-1-2-5-1](../catalog/items/ITEM-SCREEN-1-2-5-1.yaml) | 医療機関 | 登録後の情報 | 遷移を指定 |
| [SCREEN-10 自院が受入確定した患者一覧](../catalog/screens/SCREEN-10.yaml) | [ITEM-SCREEN-1-2-5-2](../catalog/items/ITEM-SCREEN-1-2-5-2.yaml) | 医療機関 | 登録後の情報 | 遷移を指定 |
| [SCREEN-11 患者番号の検索結果一覧](../catalog/screens/SCREEN-11.yaml) | [ITEM-SCREEN-1-2-5-3](../catalog/items/ITEM-SCREEN-1-2-5-3.yaml) | 医療機関 | 登録後の情報 | 遷移を指定 |
| [SCREEN-12 患者別の受入可否一覧](../catalog/screens/SCREEN-12.yaml) | [ITEM-SCREEN-1-2-5-6](../catalog/items/ITEM-SCREEN-1-2-5-6.yaml) | 医療機関 | 登録後の情報 | 個別遷移は未指定 |
## SCREEN-01 患者入力から確認・時間超過へ

対象条件: 有効な入力で次へ。最初の画像から10分以上なら時間経過再起動要求画面へ進む。

原画面の表示: 入力値・画像候補・救急隊情報を扱う。入力17項目・3制御の細目はINPUT-01〜20。

表示に対応する保持先:

非表示にする保持項目:

入力項目の対応: [INPUT-01](../catalog/input-fields/INPUT-01.yaml) [INPUT-02](../catalog/input-fields/INPUT-02.yaml) [INPUT-03](../catalog/input-fields/INPUT-03.yaml) [INPUT-04](../catalog/input-fields/INPUT-04.yaml) [INPUT-05](../catalog/input-fields/INPUT-05.yaml) [INPUT-06](../catalog/input-fields/INPUT-06.yaml) [INPUT-07](../catalog/input-fields/INPUT-07.yaml) [INPUT-08](../catalog/input-fields/INPUT-08.yaml) [INPUT-09](../catalog/input-fields/INPUT-09.yaml) [INPUT-10](../catalog/input-fields/INPUT-10.yaml) [INPUT-11](../catalog/input-fields/INPUT-11.yaml) [INPUT-12](../catalog/input-fields/INPUT-12.yaml) [INPUT-13](../catalog/input-fields/INPUT-13.yaml) [INPUT-14](../catalog/input-fields/INPUT-14.yaml) [INPUT-15](../catalog/input-fields/INPUT-15.yaml) [INPUT-16](../catalog/input-fields/INPUT-16.yaml) [INPUT-17](../catalog/input-fields/INPUT-17.yaml) [INPUT-18](../catalog/input-fields/INPUT-18.yaml) [INPUT-19](../catalog/input-fields/INPUT-19.yaml) [INPUT-20](../catalog/input-fields/INPUT-20.yaml)

要求: [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R17](../catalog/specifications/SPEC-R17.yaml)

遷移の記載: 遷移を指定

- 次へ（入力と画像期限を満たす） → [ITEM-SCREEN-1-1-2-2](../catalog/items/ITEM-SCREEN-1-1-2-2.yaml) ／ [SPEC-R97](../catalog/specifications/SPEC-R97.yaml)。未登録の入力内容を確認画面へ渡す。

- 次へ（画像10分以上） → [ITEM-SCREEN-1-1-2-5](../catalog/items/ITEM-SCREEN-1-1-2-5.yaml) ／ [SPEC-R16](../catalog/specifications/SPEC-R16.yaml)。再起動後の入力値等の初期化細目は未確定。

代替の操作・閲覧: [CAP-A01](../assurance/capabilities/CAP-A01.yaml) [CAP-A25](../assurance/capabilities/CAP-A25.yaml) [CAP-A26](../assurance/capabilities/CAP-A26.yaml)

残る差異: YDEは登録操作と画像期限の確認操作で代替。登録前に値を保持する専用WebフォームとGPS取得は未実現。

出典: [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-1-2-10](../catalog/fragments/FR-F-1-1-2-10.yaml) [FR-F-1-1-2-7](../catalog/fragments/FR-F-1-1-2-7.yaml) ／ [照合記録](../assurance/decisions/DEC-17.yaml)
## SCREEN-02 入力内容確認と前へ戻る際の保持

対象条件: 前へは入力を保持。登録成功で完了、画像10分以上なら再起動要求へ進む。

原画面の表示: 患者入力画面に入力した情報を確認表示する。保存済み患者レコードの表示とは区別する。

表示に対応する保持先:

非表示にする保持項目:

入力項目の対応: [INPUT-01](../catalog/input-fields/INPUT-01.yaml) [INPUT-02](../catalog/input-fields/INPUT-02.yaml) [INPUT-03](../catalog/input-fields/INPUT-03.yaml) [INPUT-04](../catalog/input-fields/INPUT-04.yaml) [INPUT-05](../catalog/input-fields/INPUT-05.yaml) [INPUT-06](../catalog/input-fields/INPUT-06.yaml) [INPUT-07](../catalog/input-fields/INPUT-07.yaml) [INPUT-08](../catalog/input-fields/INPUT-08.yaml) [INPUT-09](../catalog/input-fields/INPUT-09.yaml) [INPUT-10](../catalog/input-fields/INPUT-10.yaml) [INPUT-11](../catalog/input-fields/INPUT-11.yaml) [INPUT-12](../catalog/input-fields/INPUT-12.yaml) [INPUT-13](../catalog/input-fields/INPUT-13.yaml) [INPUT-14](../catalog/input-fields/INPUT-14.yaml) [INPUT-15](../catalog/input-fields/INPUT-15.yaml) [INPUT-16](../catalog/input-fields/INPUT-16.yaml) [INPUT-17](../catalog/input-fields/INPUT-17.yaml)

要求: [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) [SPEC-R16](../catalog/specifications/SPEC-R16.yaml)

遷移の記載: 遷移を指定

- 前へ → [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ [SPEC-R98](../catalog/specifications/SPEC-R98.yaml)。入力されていた情報を保持して修正可能にする。

- 登録（入力と画像期限を満たす） → [ITEM-SCREEN-1-1-2-3](../catalog/items/ITEM-SCREEN-1-1-2-3.yaml) ／ [SPEC-R99](../catalog/specifications/SPEC-R99.yaml)。登録により入力を患者レコードへ保存する。

- 登録（画像10分以上） → [ITEM-SCREEN-1-1-2-5](../catalog/items/ITEM-SCREEN-1-1-2-5.yaml) ／ [SPEC-R16](../catalog/specifications/SPEC-R16.yaml)。登録せず再起動を要求する。

代替の操作・閲覧: [CAP-A01](../assurance/capabilities/CAP-A01.yaml) [CAP-A25](../assurance/capabilities/CAP-A25.yaml) [CAP-A26](../assurance/capabilities/CAP-A26.yaml)

残る差異: 操作入力フォームを閉じて開き直すことを原画面の「前へ」と同一視しない。確認画面・保持・エラーからの復帰は未実装。

出典: [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-1-2-10](../catalog/fragments/FR-F-1-1-2-10.yaml) [FR-F-1-1-2-11](../catalog/fragments/FR-F-1-1-2-11.yaml) [FR-F-1-1-2-12](../catalog/fragments/FR-F-1-1-2-12.yaml) [FR-F-1-1-2-7](../catalog/fragments/FR-F-1-1-2-7.yaml) ／ [照合記録](../assurance/decisions/DEC-17.yaml)
## SCREEN-03 登録完了の表示と次の遷移

対象条件: 通知先一覧リンクは同じ患者の一覧へ、完了は患者入力へ戻る。

原画面の表示: 保存した患者情報と採番した患者番号を表示する。登録処理と完了表示の成否は分ける。

表示に対応する保持先: care-case.id care-case.registeredAt care-case.status

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) [SPEC-R103](../catalog/specifications/SPEC-R103.yaml)

遷移の記載: 遷移を指定

- 通知先医療機関一覧リンク → [ITEM-SCREEN-1-1-2-4](../catalog/items/ITEM-SCREEN-1-1-2-4.yaml) ／ [SPEC-R101](../catalog/specifications/SPEC-R101.yaml)。対象患者の識別を引き継ぐ。

- 完了 → [ITEM-SCREEN-1-1-2-1](../catalog/items/ITEM-SCREEN-1-1-2-1.yaml) ／ [SPEC-R103](../catalog/specifications/SPEC-R103.yaml)。次患者の入力・画像・時刻・QR値の初期化は記載がなく判断待ち。

代替の操作・閲覧: [CAP-A01](../assurance/capabilities/CAP-A01.yaml) [CAP-A26](../assurance/capabilities/CAP-A26.yaml) [CAP-V05](../assurance/capabilities/CAP-V05.yaml)

残る差異: 採番・保存は既存操作で実行できるが、原画面の完了表示・リンク・入力再開は未実現。

出典: [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-1-2-14](../catalog/fragments/FR-F-1-1-2-14.yaml) [FR-F-1-1-2-15](../catalog/fragments/FR-F-1-1-2-15.yaml) [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) ／ [照合記録](../assurance/decisions/DEC-17.yaml)
## SCREEN-04 通知先医療機関の名称一覧

対象条件: 登録完了画面のリンクから同じ患者の通知先を開く。

原画面の表示: 選択した二次医療圏に属する通知先医療機関の名称を表示する。複数番号と病院名の集合を区別する。

表示に対応する保持先: care-case.medicalAreas care-case.notifications

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) [SPEC-R102](../catalog/specifications/SPEC-R102.yaml)

遷移の記載: 個別遷移は未指定

代替の操作・閲覧: [CAP-A01](../assurance/capabilities/CAP-A01.yaml) [CAP-A26](../assurance/capabilities/CAP-A26.yaml) [CAP-V05](../assurance/capabilities/CAP-V05.yaml)

残る差異: 既存の通知台帳は模擬送信予定であり、実送信成功・病院名一覧サイトを実現したものではない。戻り方の詳細は当該図では未指定。

出典: [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-1-2-16](../catalog/fragments/FR-F-1-1-2-16.yaml) [FR-F-1-1-2-17](../catalog/fragments/FR-F-1-1-2-17.yaml) ／ [照合記録](../assurance/decisions/DEC-17.yaml)
## SCREEN-05 時間超過後の再起動要求

対象条件: 画面遷移ボタンを設けない。既存のSPEC-R16を再利用する。

原画面の表示: 最初の画像アップロードから10分が経過した次へ・登録時に、フォーム再起動を要求するメッセージを表示する。

表示に対応する保持先: care-case.firstImageUploadedAt

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R16](../catalog/specifications/SPEC-R16.yaml)

遷移の記載: 遷移ボタンなし

代替の操作・閲覧: [CAP-A25](../assurance/capabilities/CAP-A25.yaml) [CAP-A26](../assurance/capabilities/CAP-A26.yaml)

残る差異: 時刻申告による拒否は実行できるが、遷移ボタンのない再起動画面と端末の再起動手順は未実現。

出典: [FR-SCREEN-RESCUE](../catalog/fragments/FR-SCREEN-RESCUE.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) ／ [照合記録](../assurance/decisions/DEC-17.yaml)
## SCREEN-06 調整中の患者詳細

対象条件: 搬送先調整中の患者を対象にする。氏名・生年月日の非表示と全参照経路の認可を区別する。

原画面の表示: 患者番号・状態・登録日時・年齢・性別・出動場所（地図リンク）・主訴等・JCS/GCS・脈拍・呼吸・体温・SpO2・収縮期/拡張期血圧・救急隊・車両番号を表示し、氏名・生年月日は表示しない。 現在の対応状況は自院の回答・確定に連動し、未回答かつ未確定では「受入可否未回答」。

表示に対応する保持先: care-case.id care-case.status care-case.registeredAt care-case.age care-case.sex care-case.complaint care-case.vitals care-case.team care-case.vehicle

非表示にする保持項目: care-case.patientName care-case.birthDate

入力項目の対応:

要求: [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml)

遷移の記載: 遷移を指定

- 画像 → [ITEM-SCREEN-1-2-5-5](../catalog/items/ITEM-SCREEN-1-2-5-5.yaml) ／ [SPEC-R107](../catalog/specifications/SPEC-R107.yaml)。押下した登録済み画像を引き継ぐ。期限はSPEC-R51で別評価。

- すべて表示 → [ITEM-SCREEN-1-2-5-6](../catalog/items/ITEM-SCREEN-1-2-5-6.yaml) ／ [SPEC-R118](../catalog/specifications/SPEC-R118.yaml)。同じ患者の自院・他院の受入可否へ進む。別患者を混ぜない。

代替の操作・閲覧: [CAP-V02](../assurance/capabilities/CAP-V02.yaml) [CAP-V13](../assurance/capabilities/CAP-V13.yaml) [CAP-V04](../assurance/capabilities/CAP-V04.yaml)

残る差異: DEC-17の詳細表示に加え、DEC-18で受入可否一覧と現在の対応状況を対応づけた。自院の文脈での連動表示・原遷移・認可は未実現。全表示文言と優先順は確認待ち。回答・確定・取り下げ画面の残条件は後続で分解する。

出典: [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-F-1-2-5-6](../catalog/fragments/FR-F-1-2-5-6.yaml) [FR-F-1-2-5-8](../catalog/fragments/FR-F-1-2-5-8.yaml) [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) ／ [照合記録](../assurance/decisions/DEC-18.yaml)
## SCREEN-07 自院確定後の患者詳細

対象条件: 自院が受入確定した患者を対象にする。別医療機関の閲覧不可と48時間の期限は既存仕様で別評価。

原画面の表示: 調整中の詳細項目に加え氏名・生年月日を表示する。原資料の同じ画面IDでも状態と閲覧医療機関で表示条件が異なる。 現在の対応状況は自院の回答・確定に連動し、未回答かつ未確定では「受入可否未回答」。

表示に対応する保持先: care-case.id care-case.status care-case.registeredAt care-case.age care-case.sex care-case.complaint care-case.vitals care-case.team care-case.vehicle care-case.patientName care-case.birthDate

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml)

遷移の記載: 遷移を指定

- 画像 → [ITEM-SCREEN-1-2-5-5](../catalog/items/ITEM-SCREEN-1-2-5-5.yaml) ／ [SPEC-R107](../catalog/specifications/SPEC-R107.yaml)。自院が閲覧できる患者の登録済み画像を対象にする。

- すべて表示 → [ITEM-SCREEN-1-2-5-6](../catalog/items/ITEM-SCREEN-1-2-5-6.yaml) ／ [SPEC-R118](../catalog/specifications/SPEC-R118.yaml)。同じ患者の自院・他院の受入可否へ進む。別患者を混ぜない。

代替の操作・閲覧: [CAP-V03](../assurance/capabilities/CAP-V03.yaml) [CAP-V13](../assurance/capabilities/CAP-V13.yaml) [CAP-V04](../assurance/capabilities/CAP-V04.yaml)

残る差異: DEC-17の詳細表示に加え、DEC-18で受入可否一覧と現在の対応状況を対応づけた。自院の文脈での連動表示・原遷移・認可は未実現。全表示文言と優先順は確認待ち。回答・確定・取り下げ画面の残条件は後続で分解する。

出典: [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-2-5-4](../catalog/fragments/FR-F-1-2-5-4.yaml) [FR-F-1-2-5-5](../catalog/fragments/FR-F-1-2-5-5.yaml) [FR-F-1-2-5-6](../catalog/fragments/FR-F-1-2-5-6.yaml) [FR-F-1-2-5-8](../catalog/fragments/FR-F-1-2-5-8.yaml) [FR-F-1-2-5-9](../catalog/fragments/FR-F-1-2-5-9.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) ／ [照合記録](../assurance/decisions/DEC-18.yaml)
## SCREEN-08 登録済み画像の拡大

対象条件: 医療機関の閲覧範囲と画像公開期限を満たす場合に表示する。×やブラウザバックによる戻りは遷移図の共通脚注。

原画面の表示: 患者に紐づく選択画像を同一タブでページ遷移して拡大表示する。ポップアップは将来検討案。

表示に対応する保持先: care-case.images care-case.firstImageUploadedAt

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R108](../catalog/specifications/SPEC-R108.yaml)

遷移の記載: 個別遷移は未指定

代替の操作・閲覧: [CAP-V13](../assurance/capabilities/CAP-V13.yaml)

残る差異: ファイル参照や時間区画を表示する既存一覧を、原画面のサムネイル・画像拡大の実現と扱わない。

出典: [FR-SCREEN-MEDICAL](../catalog/fragments/FR-SCREEN-MEDICAL.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-F-1-2-5-7](../catalog/fragments/FR-F-1-2-5-7.yaml) ／ [照合記録](../assurance/decisions/DEC-17.yaml)
## SCREEN-09 搬送先調整中の患者一覧

対象条件: ホーム/ナビゲーションから調整中の患者を表示する。継続表示中は定期自動リロードするが間隔は未指定。

原画面の表示: 患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・自院の受入可否回答。未回答は空欄。

表示に対応する保持先: care-case.id care-case.registeredAt care-case.age care-case.sex care-case.complaint care-case.team care-response.answer

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [SPEC-R111](../catalog/specifications/SPEC-R111.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

遷移の記載: 遷移を指定

- 患者番号 → [ITEM-SCREEN-1-2-5-4](../catalog/items/ITEM-SCREEN-1-2-5-4.yaml) ／ [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)。選択した患者番号と閲覧医療機関の文脈を引き継ぐ。詳細の可視範囲は別途確認する。

代替の操作・閲覧: [CAP-V02](../assurance/capabilities/CAP-V02.yaml) [CAP-V04](../assurance/capabilities/CAP-V04.yaml)

残る差異: 調整中の射影はあるが、自院の回答の結合、専用の入口と遷移、定期自動リロードは未実現。YDEのファイル監視を原仕様の定期更新と同一視しない。

出典: [FR-F-1-2-5-1](../catalog/fragments/FR-F-1-2-5-1.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) ／ [照合記録](../assurance/decisions/DEC-18.yaml)
## SCREEN-10 自院が受入確定した患者一覧

対象条件: ナビゲーションから自院が受入確定した患者を表示する。認証済み所属医療機関と病院IDのパラメータ指定を区別する。

原画面の表示: 患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊。詳細画面の氏名・生年月日を一覧の指定列へ自動追加しない。

表示に対応する保持先: care-case.id care-case.registeredAt care-case.age care-case.sex care-case.complaint care-case.team

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

遷移の記載: 遷移を指定

- 患者番号 → [ITEM-SCREEN-1-2-5-4](../catalog/items/ITEM-SCREEN-1-2-5-4.yaml) ／ [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)。選択した患者番号と閲覧医療機関の文脈を引き継ぐ。詳細の可視範囲は別途確認する。

代替の操作・閲覧: [CAP-V03](../assurance/capabilities/CAP-V03.yaml)

残る差異: 既存の確定済み一覧は病院ID指定で代替するが、登録日時・救急隊の列が不足し、氏名・生年月日等の詳細向け項目を含む。専用一覧・認可・原遷移の実現とは扱わない。

出典: [FR-F-1-2-5-2](../catalog/fragments/FR-F-1-2-5-2.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) ／ [照合記録](../assurance/decisions/DEC-18.yaml)
## SCREEN-11 患者番号の検索結果一覧

対象条件: 共通ヘッダーから患者番号で検索する。ガイドは末尾の数字を案内する。最小桁数・空入力・ゼロ件・並び順は未確定。

原画面の表示: 患者番号・状態・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・搬送先医療機関。

表示に対応する保持先: care-case.id care-case.registeredAt care-case.age care-case.sex care-case.complaint care-case.team care-case.status care-case.destination

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

遷移の記載: 遷移を指定

- 患者番号 → [ITEM-SCREEN-1-2-5-4](../catalog/items/ITEM-SCREEN-1-2-5-4.yaml) ／ [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)。選択した患者番号と閲覧医療機関の文脈を引き継ぐ。詳細の可視範囲は別途確認する。

代替の操作・閲覧: [CAP-V02](../assurance/capabilities/CAP-V02.yaml) [CAP-V03](../assurance/capabilities/CAP-V03.yaml)

残る差異: 既存の調整中/確定済み一覧から事案を探す代替であり、ヘッダーの患者番号末尾検索と指定された結果一覧は未実装。検索結果にも可視範囲・48時間の原要求が残る。

出典: [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-GUIDE-MEDICAL-LIST](../catalog/fragments/FR-GUIDE-MEDICAL-LIST.yaml) ／ [照合記録](../assurance/decisions/DEC-18.yaml)
## SCREEN-12 患者別の受入可否一覧

対象条件: 患者詳細のすべて表示から同じ患者の受入可否を参照する。自院と他院の回答を含み、別患者の回答を混ぜない。

原画面の表示: 対象患者に紐づく医療機関と受入可否。本文の列一覧は未指定で、ガイド画面例とER図の対象患者・医療機関・受入可否を参照する。

表示に対応する保持先: care-response.caseId care-response.hospital care-response.answer

非表示にする保持項目:

入力項目の対応:

要求: [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml)

遷移の記載: 個別遷移は未指定

代替の操作・閲覧: [CAP-V04](../assurance/capabilities/CAP-V04.yaml)

残る差異: 既存の全回答一覧は全患者を横断し、選択患者の引継ぎ・専用一覧ではない。受入可否の回答と受入確定は別の概念。

出典: [FR-F-1-2-5-8](../catalog/fragments/FR-F-1-2-5-8.yaml) [FR-SCREEN-LISTS](../catalog/fragments/FR-SCREEN-LISTS.yaml) [FR-FIELD-ER](../catalog/fragments/FR-FIELD-ER.yaml) [FR-GUIDE-MEDICAL-DETAIL](../catalog/fragments/FR-GUIDE-MEDICAL-DETAIL.yaml) ／ [照合記録](../assurance/decisions/DEC-18.yaml)
