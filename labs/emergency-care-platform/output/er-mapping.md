# ER図と業務モデルの対応

YAML原本とYDEのビューから生成しています。直接編集しません。
別紙3 PDF2の8データ単位・28代表項目・6関係線を照合しました。原図は代表セクション・代表項目を示し、非管理テーブルを省略しています。記載のない項目・一時記録を禁止する意味ではありません。
原図の1:Nは最小件数・NULL許可・削除連鎖まで指定していません。YDEの必須・参照中削除拒否を原図の条件へ逆輸入しません。
患者情報IDはSalesforceの内部IDです。業務上の患者番号やYDEのIDと同一と確定しません。原図のオブジェクト・レコードタイプとモデルの保有配列は別の構造です。
台帳と保持先の照合は要求の充足ではありません。[DEC-21](../assurance/decisions/DEC-21.yaml)に範囲と残る条件を記録しています。

## データ単位

| 原図 | 種別 | モデルの対応方式 | 生成入力のエンティティ |
|---|---|---|---|
| [ER-01 患者情報](../catalog/er/objects/ER-01.yaml) | カスタムオブジェクト | 業務エンティティで代替 | care-case |
| [ER-02 受入可否](../catalog/er/objects/ER-02.yaml) | カスタムオブジェクト | 業務エンティティで代替 | care-response |
| [ER-03 医療機関](../catalog/er/objects/ER-03.yaml) | 標準オブジェクトの名称変更 | 業務エンティティで代替 | hospital |
| [ER-04 救急隊QRコード](../catalog/er/objects/ER-04.yaml) | カスタムオブジェクト | 業務エンティティで代替 | emergency-qr |
| [ER-05 救急隊通知受信用電話番号](../catalog/er/objects/ER-05.yaml) | カスタムオブジェクト | 業務エンティティで代替 | emergency-phone |
| [ER-06 医療機関通知受信用電話番号](../catalog/er/objects/ER-06.yaml) | カスタムオブジェクト | 業務エンティティで代替 | hospital-phone |
| [ER-07 医療機関応対者](../catalog/er/objects/ER-07.yaml) | 標準オブジェクトの名称変更 | 業務エンティティで代替 | hospital-user |
| [ER-08 ファイル（添付画像）](../catalog/er/objects/ER-08.yaml) | 添付ファイル | ファイル参照配列で代替 | — |
### ER-01 患者情報

原オブジェクト: 患者情報オブジェクト ／ 名称変更前: — ／ レコードタイプ: —

原図の備考: Salesforceカスタムオブジェクト。患者情報・救急隊情報・搬送管理・システム情報の代表セクション。

データ目録: [ITEM-DATA-01](../catalog/items/ITEM-DATA-01.yaml) ／ 定義参照: care-case

要求: [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) ／ 差異: [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-09](../assurance/gaps/GAP-09.yaml)

残る条件: YDEの事案を代替にする。Salesforce内部の患者情報IDと業務上の患者番号の同一性は資料から決まらない。

出典: [FR-ER-01](../catalog/fragments/FR-ER-01.yaml)
### ER-02 受入可否

原オブジェクト: 受入可否オブジェクト ／ 名称変更前: — ／ レコードタイプ: —

原図の備考: Salesforceカスタムオブジェクト。対象患者と医療機関に結び付く。

データ目録: [ITEM-DATA-02](../catalog/items/ITEM-DATA-02.yaml) ／ 定義参照: care-response

要求: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) ／ 差異:

残る条件: YDEの回答IDは患者と医療機関から組み立てる実験規則。原図の内部IDの採番方式・回答の一意制約と同一とはしない。

出典: [FR-ER-02](../catalog/fragments/FR-ER-02.yaml)
### ER-03 医療機関

原オブジェクト: 医療機関オブジェクト ／ 名称変更前: 取引先 ／ レコードタイプ: —

原図の備考: Salesforce標準オブジェクト「取引先」から名称変更。

データ目録: [ITEM-DATA-03](../catalog/items/ITEM-DATA-03.yaml) ／ 定義参照: care-platform.hospitals

要求: [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) ／ 差異: [GAP-09](../assurance/gaps/GAP-09.yaml)

残る条件: 独立テーブルを運用マスタ内の保有要素で代替。図にない二次医療圏も別紙1の要求として保持する。

出典: [FR-ER-03](../catalog/fragments/FR-ER-03.yaml)
### ER-04 救急隊QRコード

原オブジェクト: 救急隊QRコードオブジェクト ／ 名称変更前: — ／ レコードタイプ: —

原図の備考: Salesforceカスタムオブジェクト。QR読取時に消防本部/消防署・救急車車両番号を呼び出す。

データ目録: [ITEM-DATA-04](../catalog/items/ITEM-DATA-04.yaml) ／ 定義参照: care-platform.emergencyQrCodes

要求: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) ／ 差異: [GAP-10](../assurance/gaps/GAP-10.yaml)

残る条件: 消防本部/消防署は別紙1で救急隊へ変更。QRコードURLとQR画像を同一視しない。図に患者情報との関連線はなく、team参照は代替モデル側の構造。

出典: [FR-ER-04](../catalog/fragments/FR-ER-04.yaml)
### ER-05 救急隊通知受信用電話番号

原オブジェクト: 通知受信用電話番号オブジェクト ／ 名称変更前: — ／ レコードタイプ: 救急隊レコードタイプ

原図の備考: Salesforceカスタムオブジェクト。救急隊宛SMSの通知先。類似属性をレコードタイプで一元管理。

データ目録: [ITEM-DATA-05](../catalog/items/ITEM-DATA-05.yaml) ／ 定義参照: care-platform.emergencyPhones

要求: [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R41](../catalog/specifications/SPEC-R41.yaml) [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) ／ 差異:

残る条件: 共有オブジェクトのレコードタイプをYDEの別型・別の保有配列で代替。救急隊との関連線や所属参照を原図から補わない。

出典: [FR-ER-05](../catalog/fragments/FR-ER-05.yaml)
### ER-06 医療機関通知受信用電話番号

原オブジェクト: 通知受信電話番号オブジェクト ／ 名称変更前: — ／ レコードタイプ: 医療機関レコードタイプ

原図の備考: Salesforceカスタムオブジェクト。医療機関宛SMSの通知先。類似属性をレコードタイプで一元管理。

データ目録: [ITEM-DATA-06](../catalog/items/ITEM-DATA-06.yaml) ／ 定義参照: care-platform.hospitalPhones

要求: [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) ／ 差異:

残る条件: 図のオブジェクト表記は救急隊側と「用」の有無が異なるため原文を保持する。レコードタイプを別型で代替し、病院との参照を保持する。

出典: [FR-ER-06](../catalog/fragments/FR-ER-06.yaml)
### ER-07 医療機関応対者

原オブジェクト: 医療機関応対者オブジェクト ／ 名称変更前: 取引先責任者 ／ レコードタイプ: —

原図の備考: Salesforce標準オブジェクト「取引先責任者」から名称変更。医療機関ユーザーの作成のために保持する。

データ目録: [ITEM-DATA-07](../catalog/items/ITEM-DATA-07.yaml) ／ 定義参照: care-platform.hospitalUsers

要求: [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) ／ 差異: [GAP-11](../assurance/gaps/GAP-11.yaml)

残る条件: 氏名・所属の代替台帳であり、応対者と認証ユーザーを同一エンティティと確定したものではない。発行・失効は未接続。

出典: [FR-ER-07](../catalog/fragments/FR-ER-07.yaml)
### ER-08 ファイル（添付画像）

原オブジェクト: — ／ 名称変更前: — ／ レコードタイプ: —

原図の備考: 患者情報から添付ファイルへの1:Nの線を記載。項目・オブジェクト名・IDの列挙はない。

データ目録: [ITEM-DATA-08](../catalog/items/ITEM-DATA-08.yaml) ／ 定義参照: care-case.images

要求: [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) ／ 差異: [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)

残る条件: care-case.imagesのファイル参照配列で代替。独立したファイルエンティティ・アップロード・保護・共有・削除連鎖の実現とはしない。

出典: [FR-ER-08](../catalog/fragments/FR-ER-08.yaml)

## 代表項目

項目定義の参照は実在する親の項目を指します。入れ子のエンティティ内の項目は「生成入力の保持先」と定義原本で照合し、架空の定義IDを作りません。

| 原項目 | 所属 | 原セクション | 原図での役割 | 生成入力の保持先 | 定義参照 |
|---|---|---|---|---|---|
| [ERF-01 氏名](../catalog/er/fields/ERF-01.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 患者情報 | 代表値 | care-case.patientName | care-case.patientName |
| [ERF-02 性別](../catalog/er/fields/ERF-02.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 患者情報 | 代表値 | care-case.sex | care-case.sex |
| [ERF-03 生年月日](../catalog/er/fields/ERF-03.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 患者情報 | 代表値 | care-case.birthDate | care-case.birthDate |
| [ERF-04 主訴・その他既往歴等](../catalog/er/fields/ERF-04.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 患者情報 | 代表値 | care-case.complaint | care-case.complaint |
| [ERF-05 消防本部/消防署](../catalog/er/fields/ERF-05.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 救急隊情報 | 代表値 | care-case.team | care-case.team |
| [ERF-06 救急車車両番号](../catalog/er/fields/ERF-06.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 救急隊情報 | 代表値 | care-case.vehicle | care-case.vehicle |
| [ERF-07 ステータス](../catalog/er/fields/ERF-07.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 搬送管理 | 代表値 | care-case.status | care-case.status |
| [ERF-08 搬送先医療機関](../catalog/er/fields/ERF-08.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 搬送管理 | 関連線の項目 | care-case.destination | care-case.destination |
| [ERF-09 患者情報ID](../catalog/er/fields/ERF-09.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | システム情報(自動設定) | 自動設定のID | care-case.id | care-case.id |
| [ERF-10 受入可否](../catalog/er/fields/ERF-10.yaml) | [ER-02](../catalog/er/objects/ER-02.yaml) | 受入可否情報 | 代表値 | care-response.answer | care-response.answer |
| [ERF-11 対象患者](../catalog/er/fields/ERF-11.yaml) | [ER-02](../catalog/er/objects/ER-02.yaml) | 受入可否情報 | 関連線の項目 | care-response.caseId | care-response.caseId |
| [ERF-12 医療機関](../catalog/er/fields/ERF-12.yaml) | [ER-02](../catalog/er/objects/ER-02.yaml) | 受入可否情報 | 関連線の項目 | care-response.hospital | care-response.hospital |
| [ERF-13 受入可否ID](../catalog/er/fields/ERF-13.yaml) | [ER-02](../catalog/er/objects/ER-02.yaml) | システム情報(自動設定) | 自動設定のID | care-response.id | care-response.id |
| [ERF-14 医療機関名](../catalog/er/fields/ERF-14.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | 基本情報 | 代表値 | hospital.title | care-platform.hospitals |
| [ERF-15 メールアドレス](../catalog/er/fields/ERF-15.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | 基本情報 | 代表値 | hospital.email | care-platform.hospitals |
| [ERF-16 医療機関ID](../catalog/er/fields/ERF-16.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | システム情報(自動設定) | 自動設定のID | hospital.id | care-platform.hospitals |
| [ERF-17 消防本部/消防署](../catalog/er/fields/ERF-17.yaml) | [ER-04](../catalog/er/objects/ER-04.yaml) | 基本情報 | 代表値 | emergency-qr.team | care-platform.emergencyQrCodes |
| [ERF-18 救急車車両番号](../catalog/er/fields/ERF-18.yaml) | [ER-04](../catalog/er/objects/ER-04.yaml) | 基本情報 | 代表値 | emergency-qr.vehicle | care-platform.emergencyQrCodes |
| [ERF-19 QRコードURL](../catalog/er/fields/ERF-19.yaml) | [ER-04](../catalog/er/objects/ER-04.yaml) | 基本情報 | 代表値 | emergency-qr.qrUrl | care-platform.emergencyQrCodes |
| [ERF-20 救急車QRコードID](../catalog/er/fields/ERF-20.yaml) | [ER-04](../catalog/er/objects/ER-04.yaml) | システム情報(自動設定) | 自動設定のID | emergency-qr.id | care-platform.emergencyQrCodes |
| [ERF-21 電話番号](../catalog/er/fields/ERF-21.yaml) | [ER-05](../catalog/er/objects/ER-05.yaml) | 基本情報 | 代表値 | emergency-phone.number | care-platform.emergencyPhones |
| [ERF-22 通知受信電話番号ID](../catalog/er/fields/ERF-22.yaml) | [ER-05](../catalog/er/objects/ER-05.yaml) | システム情報(自動設定) | 自動設定のID | emergency-phone.id | care-platform.emergencyPhones |
| [ERF-23 電話番号](../catalog/er/fields/ERF-23.yaml) | [ER-06](../catalog/er/objects/ER-06.yaml) | 基本情報 | 代表値 | hospital-phone.number | care-platform.hospitalPhones |
| [ERF-24 医療機関](../catalog/er/fields/ERF-24.yaml) | [ER-06](../catalog/er/objects/ER-06.yaml) | 基本情報 | 関連線の項目 | hospital-phone.hospital | care-platform.hospitalPhones |
| [ERF-25 通知受信電話番号ID](../catalog/er/fields/ERF-25.yaml) | [ER-06](../catalog/er/objects/ER-06.yaml) | システム情報(自動設定) | 自動設定のID | hospital-phone.id | care-platform.hospitalPhones |
| [ERF-26 氏名](../catalog/er/fields/ERF-26.yaml) | [ER-07](../catalog/er/objects/ER-07.yaml) | 基本情報 | 代表値 | hospital-user.title | care-platform.hospitalUsers |
| [ERF-27 医療機関](../catalog/er/fields/ERF-27.yaml) | [ER-07](../catalog/er/objects/ER-07.yaml) | 基本情報 | 関連線の項目 | hospital-user.hospital | care-platform.hospitalUsers |
| [ERF-28 医療機関応対者ID](../catalog/er/fields/ERF-28.yaml) | [ER-07](../catalog/er/objects/ER-07.yaml) | システム情報(自動設定) | 自動設定のID | hospital-user.id | care-platform.hospitalUsers |
- [ERF-01](../catalog/er/fields/ERF-01.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-02](../catalog/er/fields/ERF-02.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-03](../catalog/er/fields/ERF-03.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-04](../catalog/er/fields/ERF-04.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-05](../catalog/er/fields/ERF-05.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 原文の消防本部/消防署と、別紙1で変更された救急隊を区別する。図にない参照線を推測しない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-06](../catalog/er/fields/ERF-06.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-07](../catalog/er/fields/ERF-07.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-08](../catalog/er/fields/ERF-08.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-09](../catalog/er/fields/ERF-09.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/care-case.yaml ／ [出典](../catalog/fragments/FR-ER-01.yaml)
- [ERF-10](../catalog/er/fields/ERF-10.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-response.yaml ／ [出典](../catalog/fragments/FR-ER-02.yaml)
- [ERF-11](../catalog/er/fields/ERF-11.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-response.yaml ／ [出典](../catalog/fragments/FR-ER-02.yaml)
- [ERF-12](../catalog/er/fields/ERF-12.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-response.yaml ／ [出典](../catalog/fragments/FR-ER-02.yaml)
- [ERF-13](../catalog/er/fields/ERF-13.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/care-response.yaml ／ [出典](../catalog/fragments/FR-ER-02.yaml)
- [ERF-14](../catalog/er/fields/ERF-14.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-03.yaml)
- [ERF-15](../catalog/er/fields/ERF-15.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-03.yaml)
- [ERF-16](../catalog/er/fields/ERF-16.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-03.yaml)
- [ERF-17](../catalog/er/fields/ERF-17.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 原文の消防本部/消防署と、別紙1で変更された救急隊を区別する。図にない参照線を推測しない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-04.yaml)
- [ERF-18](../catalog/er/fields/ERF-18.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-04.yaml)
- [ERF-19](../catalog/er/fields/ERF-19.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-04.yaml)
- [ERF-20](../catalog/er/fields/ERF-20.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-04.yaml)
- [ERF-21](../catalog/er/fields/ERF-21.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-05.yaml)
- [ERF-22](../catalog/er/fields/ERF-22.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-05.yaml)
- [ERF-23](../catalog/er/fields/ERF-23.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-06.yaml)
- [ERF-24](../catalog/er/fields/ERF-24.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-06.yaml)
- [ERF-25](../catalog/er/fields/ERF-25.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/care-types.yaml ／ [出典](../catalog/fragments/FR-ER-06.yaml)
- [ERF-26](../catalog/er/fields/ERF-26.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-07.yaml)
- [ERF-27](../catalog/er/fields/ERF-27.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-07.yaml)
- [ERF-28](../catalog/er/fields/ERF-28.yaml): 図は代表項目で、型・長さ・必須性・候補値の全設定は示していない。代替の保持先の存在を原仕様への充足としない。 Salesforceの自動設定IDとYDEの実験用IDは別方式。患者情報IDを患者番号と同一と確定しない。 定義原本: .yde/schemas/business/support-types.yaml ／ [出典](../catalog/fragments/FR-ER-07.yaml)

## 関係線

| 原図の線 | 1側 | N側 | 多重度 | 最小件数 | 削除連鎖 | モデルの保持先 |
|---|---|---|---|---|---|---|
| [ERR-01 患者情報 → ファイル（添付画像）](../catalog/er/relations/ERR-01.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | [ER-08](../catalog/er/objects/ER-08.yaml) | 1:N | 図から確定できない | 図から確定できない | care-case.images |
| [ERR-02 患者情報 → 受入可否](../catalog/er/relations/ERR-02.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | [ER-02](../catalog/er/objects/ER-02.yaml) | 1:N | 図から確定できない | 図から確定できない | care-response.caseId |
| [ERR-03 医療機関 → 患者情報](../catalog/er/relations/ERR-03.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | [ER-01](../catalog/er/objects/ER-01.yaml) | 1:N | 図から確定できない | 図から確定できない | care-case.destination |
| [ERR-04 医療機関 → 受入可否](../catalog/er/relations/ERR-04.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | [ER-02](../catalog/er/objects/ER-02.yaml) | 1:N | 図から確定できない | 図から確定できない | care-response.hospital |
| [ERR-05 医療機関 → 医療機関通知受信用電話番号](../catalog/er/relations/ERR-05.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | [ER-06](../catalog/er/objects/ER-06.yaml) | 1:N | 図から確定できない | 図から確定できない | hospital-phone.hospital |
| [ERR-06 医療機関 → 医療機関応対者](../catalog/er/relations/ERR-06.yaml) | [ER-03](../catalog/er/objects/ER-03.yaml) | [ER-07](../catalog/er/objects/ER-07.yaml) | 1:N | 図から確定できない | 図から確定できない | hospital-user.hospital |
### ERR-01 患者情報 → ファイル（添付画像）

対応方式: ファイル参照配列で代替 ／ 定義参照: care-case.images ／ N側の原項目: —

要求: [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) ／ 差異: [GAP-03](../assurance/gaps/GAP-03.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml)

残る条件: 凡例と線の丸印をN側として照合。最小件数・NULL許可・参照中削除・連鎖削除は図から確定しない。YDEのrequiredや参照中削除拒否を原図の制約として逆輸入しない。 ファイルは配列で代替し、独立したファイルIDや患者への逆参照項目を補わない。

出典: [FR-ER-RELATIONS](../catalog/fragments/FR-ER-RELATIONS.yaml)
### ERR-02 患者情報 → 受入可否

対応方式: 参照項目で代替 ／ 定義参照: care-response.caseId ／ N側の原項目: ERF-11

要求: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) ／ 差異:

残る条件: 凡例と線の丸印をN側として照合。最小件数・NULL許可・参照中削除・連鎖削除は図から確定しない。YDEのrequiredや参照中削除拒否を原図の制約として逆輸入しない。

出典: [FR-ER-RELATIONS](../catalog/fragments/FR-ER-RELATIONS.yaml)
### ERR-03 医療機関 → 患者情報

対応方式: 参照項目で代替 ／ 定義参照: care-case.destination ／ N側の原項目: ERF-08

要求: [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) ／ 差異:

残る条件: 凡例と線の丸印をN側として照合。最小件数・NULL許可・参照中削除・連鎖削除は図から確定しない。YDEのrequiredや参照中削除拒否を原図の制約として逆輸入しない。

出典: [FR-ER-RELATIONS](../catalog/fragments/FR-ER-RELATIONS.yaml)
### ERR-04 医療機関 → 受入可否

対応方式: 参照項目で代替 ／ 定義参照: care-response.hospital ／ N側の原項目: ERF-12

要求: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) ／ 差異:

残る条件: 凡例と線の丸印をN側として照合。最小件数・NULL許可・参照中削除・連鎖削除は図から確定しない。YDEのrequiredや参照中削除拒否を原図の制約として逆輸入しない。

出典: [FR-ER-RELATIONS](../catalog/fragments/FR-ER-RELATIONS.yaml)
### ERR-05 医療機関 → 医療機関通知受信用電話番号

対応方式: 参照項目で代替 ／ 定義参照: care-platform.hospitalPhones ／ N側の原項目: ERF-24

要求: [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) ／ 差異:

残る条件: 凡例と線の丸印をN側として照合。最小件数・NULL許可・参照中削除・連鎖削除は図から確定しない。YDEのrequiredや参照中削除拒否を原図の制約として逆輸入しない。

出典: [FR-ER-RELATIONS](../catalog/fragments/FR-ER-RELATIONS.yaml)
### ERR-06 医療機関 → 医療機関応対者

対応方式: 参照項目で代替 ／ 定義参照: care-platform.hospitalUsers ／ N側の原項目: ERF-27

要求: [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) ／ 差異: [GAP-11](../assurance/gaps/GAP-11.yaml)

残る条件: 凡例と線の丸印をN側として照合。最小件数・NULL許可・参照中削除・連鎖削除は図から確定しない。YDEのrequiredや参照中削除拒否を原図の制約として逆輸入しない。

出典: [FR-ER-RELATIONS](../catalog/fragments/FR-ER-RELATIONS.yaml)
