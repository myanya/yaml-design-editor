# 別紙2の業務フロー・図注の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

3ページを41監査項目に分け、33項目を受入条件へ対応づけました。実搬送との接点1項目は一部対応・解釈待ち、出動・架電・受電の3項目はシステム外、4項目は図の記法・文脈として保持しています。監査項目数は図のノード・矢印数や実装の充足率ではありません。

電話での患者番号照合と実搬送への引き継ぎを追加仕様にし、未充足・保留の未実行で管理します。[照合記録](../assurance/decisions/DEC-29.yaml)と[運用の判断待ち](../assurance/decisions/DEC-30.yaml)から範囲と残作業を確認できます。

原業務IDは複数ページに再掲されます。監査IDはこの台帳の識別子で、原図のノードIDではありません。抜粋中の「／」は複数ラベルの区切りとして追加し、折返し・空白を整えています。線の解釈は抜粋と別に記録します。修正不要の終了円を患者の終端状態とみなさず、確定状態を実搬送の開始・完了と同一視しません。

## 一覧

| 監査項目 | PDFページ | 種類 | 処置 | 図中の位置 |
|---|---|---|---|---|
| [FA-P01-01](../catalog/flow-audit/FA-P01-01.yaml) | 1 | 記法 | 図の記法・文脈 | 右上の凡例・下段システムレーン |
| [FA-P01-02](../catalog/flow-audit/FA-P01-02.yaml) | 1 | 状態帯 | 受入条件へ対応（充足とは別） | 上段の業務分類・患者情報ステータス帯と冒頭説明 |
| [FA-P01-03](../catalog/flow-audit/FA-P01-03.yaml) | 1 | 実業務との接点 | システム外の業務 | 救急隊レーン左端の開始円から1-1-1へ |
| [FA-P01-04](../catalog/flow-audit/FA-P01-04.yaml) | 1 | 処理 | 受入条件へ対応（充足とは別） | 救急隊1-1-1と直下の注記 |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | 1 | 処理 | 受入条件へ対応（充足とは別） | 救急隊1-1-2から患者情報への登録線 |
| [FA-P01-06](../catalog/flow-audit/FA-P01-06.yaml) | 1 | 通知・データ線 | 受入条件へ対応（充足とは別） | 救急隊1-1-3と患者情報から上がるSMS線 |
| [FA-P01-07](../catalog/flow-audit/FA-P01-07.yaml) | 1 | 注記 | 受入条件へ対応（充足とは別） | 救急隊と医療機関の間・電話アイコン上の注記 |
| [FA-P01-08](../catalog/flow-audit/FA-P01-08.yaml) | 1 | 処理 | システム外の業務 | 救急隊1-2-1の横長枠と医療機関1-2-2への線 |
| [FA-P01-09](../catalog/flow-audit/FA-P01-09.yaml) | 1 | 処理 | システム外の業務 | 医療機関レーンのルート①・1-2-2 |
| [FA-P01-10](../catalog/flow-audit/FA-P01-10.yaml) | 1 | 通知・データ線 | 受入条件へ対応（充足とは別） | ルート②・患者情報から1-2-3へのSMS線 |
| [FA-P01-11](../catalog/flow-audit/FA-P01-11.yaml) | 1 | 処理 | 受入条件へ対応（充足とは別） | 1-2-2・1-2-3から1-2-4への矢印とログイン注記 |
| [FA-P01-12](../catalog/flow-audit/FA-P01-12.yaml) | 1 | 処理 | 受入条件へ対応（充足とは別） | 医療機関1-2-5と患者情報への参照線 |
| [FA-P01-13](../catalog/flow-audit/FA-P01-13.yaml) | 1 | 分岐 | 受入条件へ対応（充足とは別） | 1-2-5右の最初の菱形から1-3-1または可否分岐へ |
| [FA-P01-14](../catalog/flow-audit/FA-P01-14.yaml) | 1 | 分岐 | 受入条件へ対応（充足とは別） | 二つ目の菱形から1-2-6・1-2-7へ |
| [FA-P01-15](../catalog/flow-audit/FA-P01-15.yaml) | 1 | 処理 | 受入条件へ対応（充足とは別） | 1-2-6・1-2-7から受入可否への登録線 |
| [FA-P01-16](../catalog/flow-audit/FA-P01-16.yaml) | 1 | 通知・データ線 | 受入条件へ対応（充足とは別） | 受入可否から1-2-8へのSMS線と1-2-1へ戻る矢印 |
| [FA-P01-17](../catalog/flow-audit/FA-P01-17.yaml) | 1 | 処理 | 受入条件へ対応（充足とは別） | 医療機関1-3-1から患者情報への更新線 |
| [FA-P01-18](../catalog/flow-audit/FA-P01-18.yaml) | 1 | 通知・データ線 | 受入条件へ対応（充足とは別） | 患者情報から1-3-2へのSMS線 |
| [FA-P01-19](../catalog/flow-audit/FA-P01-19.yaml) | 1 | 実業務との接点 | 受入条件へ対応（充足とは別） | 右端の搬送円と救急隊1-2-1・医療機関1-3-1からの経路 |
| [FA-P01-20](../catalog/flow-audit/FA-P01-20.yaml) | 1 | 注記 | 受入条件へ対応（充足とは別） | 下部の青枠・ルート①の説明と最終行 |
| [FA-P01-21](../catalog/flow-audit/FA-P01-21.yaml) | 1 | 注記 | 受入条件へ対応（充足とは別） | 下部の青枠・ルート②の説明 |
| [FA-P02-01](../catalog/flow-audit/FA-P02-01.yaml) | 2 | 記法 | 図の記法・文脈 | 右上凡例・システムレーン |
| [FA-P02-02](../catalog/flow-audit/FA-P02-02.yaml) | 2 | 状態帯 | 受入条件へ対応（充足とは別） | 上段の業務分類・患者情報ステータス帯 |
| [FA-P02-03](../catalog/flow-audit/FA-P02-03.yaml) | 2 | 注記 | 受入条件へ対応（充足とは別） | 救急隊1-1-3から1-2-1と電話アイコン上の注記 |
| [FA-P02-04](../catalog/flow-audit/FA-P02-04.yaml) | 2 | 処理 | 受入条件へ対応（充足とは別） | 医療機関1-2-2・1-2-3から1-2-4・1-2-5へ |
| [FA-P02-05](../catalog/flow-audit/FA-P02-05.yaml) | 2 | 通知・データ線 | 受入条件へ対応（充足とは別） | 可否の菱形、1-2-6・1-2-7、受入可否の登録線、1-2-8へのSMS線 |
| [FA-P02-06](../catalog/flow-audit/FA-P02-06.yaml) | 2 | 注記 | 受入条件へ対応（充足とは別） | 冒頭説明・緑枠の説明・修正要から1-2-9へ |
| [FA-P02-07](../catalog/flow-audit/FA-P02-07.yaml) | 2 | 分岐 | 図の記法・文脈 | 緑枠内・修正不要から小さい円への線 |
| [FA-P02-08](../catalog/flow-audit/FA-P02-08.yaml) | 2 | 通知・データ線 | 受入条件へ対応（充足とは別） | 1-2-9から受入可否への更新線、1-2-8へのSMS線、左に戻るループ |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | 2 | 実業務との接点 | 受入条件へ対応（充足とは別） | 最初の菱形から1-3-1、患者情報更新・SMS、上段の搬送円 |
| [FA-P03-01](../catalog/flow-audit/FA-P03-01.yaml) | 3 | 記法 | 図の記法・文脈 | 右上凡例・システムレーン |
| [FA-P03-02](../catalog/flow-audit/FA-P03-02.yaml) | 3 | 状態帯 | 受入条件へ対応（充足とは別） | 冒頭の説明と上段の三つの状態帯 |
| [FA-P03-03](../catalog/flow-audit/FA-P03-03.yaml) | 3 | 注記 | 受入条件へ対応（充足とは別） | 救急隊1-2-1、電話アイコン上と最初の菱形上の注記 |
| [FA-P03-04](../catalog/flow-audit/FA-P03-04.yaml) | 3 | 処理 | 受入条件へ対応（充足とは別） | 医療機関1-2-2・1-2-3・1-2-4・1-2-5と参照線 |
| [FA-P03-05](../catalog/flow-audit/FA-P03-05.yaml) | 3 | 通知・データ線 | 受入条件へ対応（充足とは別） | 二つの菱形、1-2-6・1-2-7、受入可否と1-2-8の間 |
| [FA-P03-06](../catalog/flow-audit/FA-P03-06.yaml) | 3 | 通知・データ線 | 受入条件へ対応（充足とは別） | 1-3-1、患者情報の更新線、SMSから1-3-2へ |
| [FA-P03-07](../catalog/flow-audit/FA-P03-07.yaml) | 3 | 分岐 | 受入条件へ対応（充足とは別） | 1-3-1右の菱形から1-3-2または1-3-3へ |
| [FA-P03-08](../catalog/flow-audit/FA-P03-08.yaml) | 3 | 処理 | 受入条件へ対応（充足とは別） | 緑枠の説明、1-3-3と患者情報への更新線 |
| [FA-P03-09](../catalog/flow-audit/FA-P03-09.yaml) | 3 | 通知・データ線 | 受入条件へ対応（充足とは別） | 患者情報から1-3-4へのSMS線 |
| [FA-P03-10](../catalog/flow-audit/FA-P03-10.yaml) | 3 | 実業務との接点 | 一部対応・運用の解釈待ち | 1-3-4から上方を回り1-2-1へ戻る矢印 |
| [FA-P03-11](../catalog/flow-audit/FA-P03-11.yaml) | 3 | 実業務との接点 | 受入条件へ対応（充足とは別） | 搬送円とその左下の注記、1-3-1/1-3-2からの経路 |

## 図中の記載と対応理由

### FA-P01-01 凡例とデータ記号

出典: [FR-FLOW-P01-01](../catalog/fragments/FR-FLOW-P01-01.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 業務処理　データテーブル　条件分岐　開始/終了

線・分岐・注記の解釈: 矩形・円柱・菱形・円の凡例を保持する。患者情報の円柱は複数箇所に再掲され、別テーブルの宣言とは読まない。線の交差を処理の合流と自動判定せず、矢印の端と登録・参照・更新・SMSの文字を照合した。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P01-02 三つの業務分類と患者情報の状態

出典: [FR-FLOW-P01-02](../catalog/fragments/FR-FLOW-P01-02.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 1-1. 患者情報登録／1-2. 搬送先調整／1-3. 搬送／搬送先調整中／搬送先確定

線・分岐・注記の解釈: 業務分類と患者レコードの状態を区別する。登録時は調整中、受入確定登録で確定となる。物理的な搬送完了状態はこの帯にはない。

対応する末端仕様: [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-03 救急隊の出動

出典: [FR-FLOW-P01-03](../catalog/fragments/FR-FLOW-P01-03.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 出動

線・分岐・注記の解釈: 実際の出動はシステム外の開始条件として保持する。出動指令・車両制御・開始イベントの自動取得を図から追加しない。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P01-04 QRからログインなしで起動

出典: [FR-FLOW-P01-04](../catalog/fragments/FR-FLOW-P01-04.yaml) ／ 原業務ID: 1-1-1

原ラベル・本文の抜粋: Webフォーム起動／ログイン無／QRコードから起動

線・分岐・注記の解釈: QRを読む端末経路と認証不要の入口を別の受入条件へ対応づける。QR台帳のCRUDを起動の証跡にしない。

対応する末端仕様: [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) [SPEC-R136](../catalog/specifications/SPEC-R136.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-05 救急隊の患者情報登録と保存

出典: [FR-FLOW-P01-05](../catalog/fragments/FR-FLOW-P01-05.yaml) ／ 原業務ID: 1-1-2

原ラベル・本文の抜粋: 患者情報登録／登録／患者情報

線・分岐・注記の解釈: 救急隊による入力と患者情報の保存を対応づける。図には入力項目の細目がないため項目一覧は別紙1・画面資料の仕様を参照する。

対応する末端仕様: [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R71](../catalog/specifications/SPEC-R71.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-06 登録完了確認と救急隊宛SMS

出典: [FR-FLOW-P01-06](../catalog/fragments/FR-FLOW-P01-06.yaml) ／ 原業務ID: 1-1-3

原ラベル・本文の抜粋: 患者登録完了確認／SMS

線・分岐・注記の解釈: 完了画面の確認とSMSの実配信を区別する。図のSMSには本文詳細がないため別紙1の本文条件と合わせる。

対応する末端仕様: [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-07 電話で共通患者を特定する番号

出典: [FR-FLOW-P01-07](../catalog/fragments/FR-FLOW-P01-07.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 救急隊と医療機関の間で共通の患者を特定するために、患者番号（例.PA-000001）を使用する

線・分岐・注記の解釈: 採番済みであることだけでは双方が同じ患者を特定した証明にならない。電話照合の確認単位を追加する。

対応する末端仕様: [SPEC-R150](../catalog/specifications/SPEC-R150.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-08 確定まで繰り返す架電

出典: [FR-FLOW-P01-08](../catalog/fragments/FR-FLOW-P01-08.yaml) ／ 原業務ID: 1-2-1 1-2-2

原ラベル・本文の抜粋: 架電（※受入確定まで繰り返し行われる）

線・分岐・注記の解釈: 架電そのものはシステム外の業務。回数・間隔・病院の優先順位は未指定で、自動架電・自動選定を実装条件へ加えない。電話後の確定条件は別項目でSPEC-R07/08に対応する。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P01-09 医療機関の受電

出典: [FR-FLOW-P01-09](../catalog/fragments/FR-FLOW-P01-09.yaml) ／ 原業務ID: 1-2-2

原ラベル・本文の抜粋: ルート①／受電

線・分岐・注記の解釈: 通話の受電はシステム処理を伴わない外部業務として保持する。電話確認の申告を実通話の証拠としない。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P01-10 患者登録を検知する医療機関宛SMS

出典: [FR-FLOW-P01-10](../catalog/fragments/FR-FLOW-P01-10.yaml) ／ 原業務ID: 1-2-3

原ラベル・本文の抜粋: ルート②／患者登録確認／SMS

線・分岐・注記の解釈: 医療機関への登録通知から自主的な確認へ進む経路。宛先・本文・実配信を既存の三つの受入条件に分ける。

対応する末端仕様: [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-11 両ルートから二要素認証付きサイトへ

出典: [FR-FLOW-P01-11](../catalog/fragments/FR-FLOW-P01-11.yaml) ／ 原業務ID: 1-2-2 1-2-3 1-2-4

原ラベル・本文の抜粋: 医療機関向けサイト起動／ログイン有（二要素認証）

線・分岐・注記の解釈: 電話を受けた場合も登録通知を検知した場合もサイト起動へ接続する。認証済みかどうかの入口と二要素認証を別々に確認する。

対応する末端仕様: [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-12 患者情報の参照

出典: [FR-FLOW-P01-12](../catalog/fragments/FR-FLOW-P01-12.yaml) ／ 原業務ID: 1-2-5

原ラベル・本文の抜粋: 患者情報確認／参照／患者情報

線・分岐・注記の解釈: 対象患者の詳細参照に対応する。図の参照線は全項目の閲覧権限の宣言ではなく、調整中と自院確定後の表示条件は別紙1等の仕様で確認する。

対応する末端仕様: [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-13 電話後の確定と未確定側の分岐

出典: [FR-FLOW-P01-13](../catalog/fragments/FR-FLOW-P01-13.yaml) ／ 原業務ID: 1-2-5 1-3-1

原ラベル・本文の抜粋: 受入確定／受入不可／受入確定は必ず”電話”後

線・分岐・注記の解釈: 最初の菱形は電話後の確定への分岐で、次の可否回答の菱形と区別する。受入可の自主回答だけで確定させない。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-14 受入可と受入不可の回答分岐

出典: [FR-FLOW-P01-14](../catalog/fragments/FR-FLOW-P01-14.yaml) ／ 原業務ID: 1-2-6 1-2-7

原ラベル・本文の抜粋: 受入可／受入不可

線・分岐・注記の解釈: 可否の回答は病院ごとに保持し、患者の確定状態とは区別する。

対応する末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-15 受入可否レコードの登録

出典: [FR-FLOW-P01-15](../catalog/fragments/FR-FLOW-P01-15.yaml) ／ 原業務ID: 1-2-6 1-2-7

原ラベル・本文の抜粋: 受入可能登録／受入不可登録／登録／受入可否

線・分岐・注記の解釈: 両分岐とも受入可否を保存する。原ラベル「受入可能登録」と回答値「受入可」を保持し、確定と読み替えない。

対応する末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-16 回答通知から救急隊の架電へ

出典: [FR-FLOW-P01-16](../catalog/fragments/FR-FLOW-P01-16.yaml) ／ 原業務ID: 1-2-8 1-2-1

原ラベル・本文の抜粋: SMS／受入可否回答確認

線・分岐・注記の解釈: 救急隊が回答を確認して架電による調整へ進む。SMSの受信を自動確定の契機とはしない。

対応する末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-17 受入確定登録と患者情報更新

出典: [FR-FLOW-P01-17](../catalog/fragments/FR-FLOW-P01-17.yaml) ／ 原業務ID: 1-3-1

原ラベル・本文の抜粋: 受入確定登録／更新／患者情報

線・分岐・注記の解釈: 電話合意後の登録、搬送先・状態の保存、画面上の実行を区別して対応する。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-18 確定SMSと救急隊の登録確認

出典: [FR-FLOW-P01-18](../catalog/fragments/FR-FLOW-P01-18.yaml) ／ 原業務ID: 1-3-2

原ラベル・本文の抜粋: SMS／受入確定登録確認

線・分岐・注記の解釈: 確定の通知・確認を記録する。図中の搬送への直接線と確認経路を、必ずSMS受信を待つ直列処理へ変換しない。

対応する末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-19 受入確定後の実搬送への引き継ぎ

出典: [FR-FLOW-P01-19](../catalog/fragments/FR-FLOW-P01-19.yaml) ／ 原業務ID: 1-2-1 1-3-1 1-3-2

原ラベル・本文の抜粋: 受入確定次第 即座に搬送に進む／搬送

線・分岐・注記の解釈: システム上の確定と現実の搬送着手を別の確認対象にする。確認の順序・連絡方法と取り下げが重なる場合はDEC-30へ残す。

対応する末端仕様: [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

残る判断: [DEC-30](../assurance/decisions/DEC-30.yaml)

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: DEC-30で運用の担当・確認順・取り下げ時の連絡を確認し、合意前に実搬送を自動化しない。
### FA-P01-20 電話照会を基本運用とするルート①

出典: [FR-FLOW-P01-20](../catalog/fragments/FR-FLOW-P01-20.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 救急隊から医療機関に架電し、電話を通じて対象患者の受入確定（搬送先が確定した状態）をする／※ルート①を基本運用とする

線・分岐・注記の解釈: 事前の自主回答を確定の必須条件にしない。電話自体の実施と本人確認は代替モデルの外に残る。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P01-21 自主回答から電話調整へ戻るルート②

出典: [FR-FLOW-P01-21](../catalog/fragments/FR-FLOW-P01-21.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 患者の登録を検知した医療機関が、自主的に対象患者の受入可否の回答（架電先の候補が挙がった状態）をする。救急隊は受入可の回答を受領したとき、回答した医療機関宛に架電し受入確定の調整をする（ルート①）

線・分岐・注記の解釈: 自主回答は架電候補を示す段階。受入可の回答を搬送先確定と混同せず、電話後の登録へ接続する。

対応する末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-01 例外図の凡例と反復表示

出典: [FR-FLOW-P02-01](../catalog/fragments/FR-FLOW-P02-01.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 業務処理　データテーブル　条件分岐　開始/終了

線・分岐・注記の解釈: 同じ原業務IDが1ページと3ページにも現れる。ページごとの出現を保持し、受入可否の登録と更新で描かれた円柱を別の回答テーブルと解釈しない。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P02-02 回答修正中も搬送先調整中

出典: [FR-FLOW-P02-02](../catalog/fragments/FR-FLOW-P02-02.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 1-2. 搬送先調整／搬送先調整中／搬送先確定

線・分岐・注記の解釈: 回答更新は調整中の業務で、受入可への変更だけで患者を確定しない。

対応する末端仕様: [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-03 登録完了・架電・共通患者番号

出典: [FR-FLOW-P02-03](../catalog/fragments/FR-FLOW-P02-03.yaml) ／ 原業務ID: 1-1-3 1-2-1

原ラベル・本文の抜粋: 患者登録完了確認／架電（※受入確定まで繰り返し行われる）／患者番号（例. PA-000001）を使用する

線・分岐・注記の解釈: 基本経路の完了確認と電話照合を再掲する。実際の架電の反復回数・待機時間は未指定で、モデルへ数値を補わない。

対応する末端仕様: [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R150](../catalog/specifications/SPEC-R150.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-04 二つの入口・認証・患者確認

出典: [FR-FLOW-P02-04](../catalog/fragments/FR-FLOW-P02-04.yaml) ／ 原業務ID: 1-2-2 1-2-3 1-2-4 1-2-5

原ラベル・本文の抜粋: ルート①／受電／ルート②／患者登録確認／医療機関向けサイト起動／患者情報確認／ログイン有（二要素認証）

線・分岐・注記の解釈: 基本図と同じ入口・認証・参照を再掲する。受電そのものはシステム外、SMS検知とサイト内の確認は別の経路である。

対応する末端仕様: [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-05 初回可否登録と回答確認への通知

出典: [FR-FLOW-P02-05](../catalog/fragments/FR-FLOW-P02-05.yaml) ／ 原業務ID: 1-2-6 1-2-7 1-2-8

原ラベル・本文の抜粋: 受入可／受入不可／受入可能登録／受入不可登録／登録／SMS／受入可否回答確認

線・分岐・注記の解釈: 可否登録後に修正の要否を選ぶ例外を追加する。初回回答と回答の実通知は各仕様へ対応する。

対応する末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-06 誤登録・状況変更による回答修正

出典: [FR-FLOW-P02-06](../catalog/fragments/FR-FLOW-P02-06.yaml) ／ 原業務ID: 1-2-9

原ラベル・本文の抜粋: 医療機関が登録した受入可否を、誤登録や受入状況の変更によって修正する業務を想定する／修正要／受入可否更新

線・分岐・注記の解釈: 可から不可、不可から可の変更に対応する。同じ回答の再入力は別紙1の条件を併せて確認し、変更理由の必須入力を図から捏造しない。

対応する末端仕様: [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R06](../catalog/specifications/SPEC-R06.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-07 修正不要の終了円

出典: [FR-FLOW-P02-07](../catalog/fragments/FR-FLOW-P02-07.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 修正不要

線・分岐・注記の解釈: 回答修正を行わない分岐の終了である。搬送事案全体の終了や患者削除・確定を表す円とは扱わず、terminal状態を自動生成しない。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P02-08 更新保存・SMS・再度の修正要否判断

出典: [FR-FLOW-P02-08](../catalog/fragments/FR-FLOW-P02-08.yaml) ／ 原業務ID: 1-2-9 1-2-8

原ラベル・本文の抜粋: 更新／受入可否／SMS／修正要／修正不要

線・分岐・注記の解釈: 保存した更新が救急隊の回答確認へ届き、必要なら修正を繰り返す。更新回数の上限やSMS到達保証は図にない。

対応する末端仕様: [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P02-09 確定への直接経路と搬送

出典: [FR-FLOW-P02-09](../catalog/fragments/FR-FLOW-P02-09.yaml) ／ 原業務ID: 1-3-1

原ラベル・本文の抜粋: 受入確定／受入確定登録／更新／SMS／受入確定次第 即座に搬送に進む

線・分岐・注記の解釈: 修正ループを必ず通ってから確定する図ではない。基本図の電話前提を維持し、搬送着手は運用の確認へ分ける。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

残る判断: [DEC-30](../assurance/decisions/DEC-30.yaml)

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: DEC-30で運用の担当・確認順・取り下げ時の連絡を確認し、合意前に実搬送を自動化しない。
### FA-P03-01 取り下げ図の凡例と状態の再掲

出典: [FR-FLOW-P03-01](../catalog/fragments/FR-FLOW-P03-01.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 業務処理　データテーブル　条件分岐　開始/終了

線・分岐・注記の解釈: 同じ患者情報の円柱を参照・確定更新・取り下げ更新で描く。ページ位置で出現を区別し、同じ原業務IDを別の業務へ採番し直さない。

対応する末端仕様:

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: システム外の業務または図の記法として保持し、患者の状態や自動操作を推測して追加しない。
### FA-P03-02 取り下げで調整中へ差し戻す

出典: [FR-FLOW-P03-02](../catalog/fragments/FR-FLOW-P03-02.yaml) ／ 原業務ID:

原ラベル・本文の抜粋: 取り下げを行った場合、患者情報のステータスは搬送先調整中に差し戻される。

線・分岐・注記の解釈: 調整中→確定→調整中の遷移を対応づける。戻りは新しい患者の作成を意味しない。

対応する末端仕様: [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R10](../catalog/specifications/SPEC-R10.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-03 繰返し架電・患者番号・電話後の確定

出典: [FR-FLOW-P03-03](../catalog/fragments/FR-FLOW-P03-03.yaml) ／ 原業務ID: 1-2-1 1-2-2

原ラベル・本文の抜粋: 架電（※受入確定まで繰り返し行われる）／患者番号（例. PA-000001）を使用する／受入確定は必ず”電話”後

線・分岐・注記の解釈: 取り下げ後の再確定にも電話前提を維持する。患者番号の同定と電話確認申告の違いを残す。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R150](../catalog/specifications/SPEC-R150.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-04 受電・登録検知から認証・患者参照へ

出典: [FR-FLOW-P03-04](../catalog/fragments/FR-FLOW-P03-04.yaml) ／ 原業務ID: 1-2-2 1-2-3 1-2-4 1-2-5

原ラベル・本文の抜粋: 受電／患者登録確認／医療機関向けサイト起動／患者情報確認／ログイン有（二要素認証）／参照

線・分岐・注記の解釈: 基本図の入口と認証・参照を再掲する。図中の線が省略されたことを認証不要や無制限閲覧の根拠にはしない。

対応する末端仕様: [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-05 初回可否の分岐・登録・SMS

出典: [FR-FLOW-P03-05](../catalog/fragments/FR-FLOW-P03-05.yaml) ／ 原業務ID: 1-2-6 1-2-7 1-2-8

原ラベル・本文の抜粋: 受入可／受入不可／受入可能登録／受入不可登録／登録／SMS／受入可否回答確認

線・分岐・注記の解釈: 受入可否を確定とは別の回答として保持する。取り下げ図にも初回回答と通知の経路が再掲される。

対応する末端仕様: [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-06 確定登録・患者更新・救急隊への確認通知

出典: [FR-FLOW-P03-06](../catalog/fragments/FR-FLOW-P03-06.yaml) ／ 原業務ID: 1-3-1 1-3-2

原ラベル・本文の抜粋: 受入確定登録／更新／SMS／受入確定登録確認

線・分岐・注記の解釈: 取り下げ要否を判断する前に確定登録がある。確定の保存と実通知を別々に確認する。

対応する末端仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-07 取り下げ要・不要の分岐

出典: [FR-FLOW-P03-07](../catalog/fragments/FR-FLOW-P03-07.yaml) ／ 原業務ID: 1-3-1 1-3-2 1-3-3

原ラベル・本文の抜粋: 取り下げ不要／取り下げ要

線・分岐・注記の解釈: 不要側は確定確認の経路、要側は取り下げ業務へ進む。分岐を開いただけで状態を更新せず、専用確認画面と実行条件は別紙1・画面仕様で確認する。

対応する末端仕様: [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) [SPEC-R125](../catalog/specifications/SPEC-R125.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-08 誤った受入確定の取り下げと患者更新

出典: [FR-FLOW-P03-08](../catalog/fragments/FR-FLOW-P03-08.yaml) ／ 原業務ID: 1-3-3

原ラベル・本文の抜粋: 医療機関が誤登録した受入確定を取り下げる業務を想定する／受入確定取り下げ／更新

線・分岐・注記の解釈: 取り下げは確定病院の操作として状態と搬送先へ反映する。誤登録の理由コードや申請承認フローは図にない。

対応する末端仕様: [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) [SPEC-R126](../catalog/specifications/SPEC-R126.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-09 取り下げSMSと救急隊の確認

出典: [FR-FLOW-P03-09](../catalog/fragments/FR-FLOW-P03-09.yaml) ／ 原業務ID: 1-3-4

原ラベル・本文の抜粋: SMS／受入確定取り下げ確認

線・分岐・注記の解釈: 取り下げ元の病院・対象患者・時刻を通知する既存条件へ対応する。モデルの通知記録だけで救急隊の実受信・確認を済ませたとしない。

対応する末端仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R147](../catalog/specifications/SPEC-R147.yaml)

残る判断:

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: 対応仕様の判定・未実施の確認計画と残る差異を参照する。
### FA-P03-10 取り下げ確認から架電に戻る経路

出典: [FR-FLOW-P03-10](../catalog/fragments/FR-FLOW-P03-10.yaml) ／ 原業務ID: 1-3-4 1-2-1

原ラベル・本文の抜粋: 受入確定取り下げ確認／架電（※受入確定まで繰り返し行われる）

線・分岐・注記の解釈: モデル上の再調整・再確定は対応できる。現実の搬送が開始済みの場合の連絡・調整・中断判断の手順は図にないため、通常の状態巻き戻しだけで実搬送も巻き戻るとは解釈しない。

対応する末端仕様: [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

残る判断: [DEC-30](../assurance/decisions/DEC-30.yaml)

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: DEC-30で運用の担当・確認順・取り下げ時の連絡を確認し、合意前に実搬送を自動化しない。
### FA-P03-11 確定後の搬送着手と取り下げとの関係

出典: [FR-FLOW-P03-11](../catalog/fragments/FR-FLOW-P03-11.yaml) ／ 原業務ID: 1-3-1 1-3-2

原ラベル・本文の抜粋: 受入確定次第 即座に搬送に進む／搬送

線・分岐・注記の解釈: 確定直後の搬送への引き継ぎを運用仕様として保持する。所要秒数やSMS受信待ちを新設せず、取り下げが重なる時の確認順をDEC-30で合意する。

対応する末端仕様: [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

残る判断: [DEC-30](../assurance/decisions/DEC-30.yaml)

担当: Codex（図と受入条件の照合）。依頼者・業務運用担当（電話照合と実搬送への引き継ぎ）。

次の確認: DEC-30で運用の担当・確認順・取り下げ時の連絡を確認し、合意前に実搬送を自動化しない。

## 対応先の受入条件と実装・運用の判定

取り込みの対応と判定は別です。YAML台帳の構造検証を、実通話・実搬送や未実施の訓練の証跡にしません。

| 監査項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
| [FA-P01-02](../catalog/flow-audit/FA-P01-02.yaml) | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | 登録した事案の状態がcoordinatingとなる。 | [AS-R02](../assurance/assessments/AS-R02.yaml) | 充足 | true |
| [FA-P02-02](../catalog/flow-audit/FA-P02-02.yaml) | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | 登録した事案の状態がcoordinatingとなる。 | [AS-R02](../assurance/assessments/AS-R02.yaml) | 充足 | true |
| [FA-P03-02](../catalog/flow-audit/FA-P03-02.yaml) | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | 登録した事案の状態がcoordinatingとなる。 | [AS-R02](../assurance/assessments/AS-R02.yaml) | 充足 | true |
| [FA-P01-14](../catalog/flow-audit/FA-P01-14.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| [FA-P01-15](../catalog/flow-audit/FA-P01-15.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| [FA-P01-21](../catalog/flow-audit/FA-P01-21.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| [FA-P02-05](../catalog/flow-audit/FA-P02-05.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| [FA-P03-05](../catalog/flow-audit/FA-P03-05.yaml) | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| [FA-P02-02](../catalog/flow-audit/FA-P02-02.yaml) | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | 回答値と回答日時が更新される。 | [AS-R05](../assurance/assessments/AS-R05.yaml) | 充足 | true |
| [FA-P02-06](../catalog/flow-audit/FA-P02-06.yaml) | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | 回答値と回答日時が更新される。 | [AS-R05](../assurance/assessments/AS-R05.yaml) | 充足 | true |
| [FA-P02-08](../catalog/flow-audit/FA-P02-08.yaml) | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | 回答値と回答日時が更新される。 | [AS-R05](../assurance/assessments/AS-R05.yaml) | 充足 | true |
| [FA-P02-06](../catalog/flow-audit/FA-P02-06.yaml) | [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) | 同じ回答で変更セット・新しい通知を作らず、ファイルの内容・回答日時が変わらない。 | [AS-R06](../assurance/assessments/AS-R06.yaml) | 充足 | true |
| [FA-P01-13](../catalog/flow-audit/FA-P01-13.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P01-16](../catalog/flow-audit/FA-P01-16.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P01-17](../catalog/flow-audit/FA-P01-17.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P01-20](../catalog/flow-audit/FA-P01-20.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P01-21](../catalog/flow-audit/FA-P01-21.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P03-03](../catalog/flow-audit/FA-P03-03.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P03-06](../catalog/flow-audit/FA-P03-06.yaml) | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| [FA-P01-13](../catalog/flow-audit/FA-P01-13.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P01-16](../catalog/flow-audit/FA-P01-16.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P01-20](../catalog/flow-audit/FA-P01-20.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P01-21](../catalog/flow-audit/FA-P01-21.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P02-03](../catalog/flow-audit/FA-P02-03.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P02-04](../catalog/flow-audit/FA-P02-04.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P03-03](../catalog/flow-audit/FA-P03-03.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P03-10](../catalog/flow-audit/FA-P03-10.yaml) | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| [FA-P01-02](../catalog/flow-audit/FA-P01-02.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P01-17](../catalog/flow-audit/FA-P01-17.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P02-02](../catalog/flow-audit/FA-P02-02.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P03-02](../catalog/flow-audit/FA-P03-02.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P03-06](../catalog/flow-audit/FA-P03-06.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P03-07](../catalog/flow-audit/FA-P03-07.yaml) | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| [FA-P03-02](../catalog/flow-audit/FA-P03-02.yaml) | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | coordinatingに戻りdestinationが無くなり、回答更新と他院での再確定が可能になる。 | [AS-R10](../assurance/assessments/AS-R10.yaml) | 充足 | true |
| [FA-P03-07](../catalog/flow-audit/FA-P03-07.yaml) | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | coordinatingに戻りdestinationが無くなり、回答更新と他院での再確定が可能になる。 | [AS-R10](../assurance/assessments/AS-R10.yaml) | 充足 | true |
| [FA-P03-08](../catalog/flow-audit/FA-P03-08.yaml) | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | coordinatingに戻りdestinationが無くなり、回答更新と他院での再確定が可能になる。 | [AS-R10](../assurance/assessments/AS-R10.yaml) | 充足 | true |
| [FA-P03-10](../catalog/flow-audit/FA-P03-10.yaml) | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | coordinatingに戻りdestinationが無くなり、回答更新と他院での再確定が可能になる。 | [AS-R10](../assurance/assessments/AS-R10.yaml) | 充足 | true |
| [FA-P01-06](../catalog/flow-audit/FA-P01-06.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | 完了画面の内容と保存済みレコードを照合し、自動採番した患者番号を確認できることを確かめる。採番そのものはSPEC-R01で別評価する。 | [AS-R100](../assurance/assessments/AS-R100.yaml) | 未充足 | false |
| [FA-P02-03](../catalog/flow-audit/FA-P02-03.yaml) | [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | 完了画面の内容と保存済みレコードを照合し、自動採番した患者番号を確認できることを確かめる。採番そのものはSPEC-R01で別評価する。 | [AS-R100](../assurance/assessments/AS-R100.yaml) | 未充足 | false |
| [FA-P01-12](../catalog/flow-audit/FA-P01-12.yaml) | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| [FA-P02-04](../catalog/flow-audit/FA-P02-04.yaml) | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| [FA-P03-04](../catalog/flow-audit/FA-P03-04.yaml) | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| [FA-P01-12](../catalog/flow-audit/FA-P01-12.yaml) | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。 | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | false |
| [FA-P03-04](../catalog/flow-audit/FA-P03-04.yaml) | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。 | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | false |
| [FA-P03-07](../catalog/flow-audit/FA-P03-07.yaml) | [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) | 申告病院IDが搬送先と違えば拒否する。申告者の本人性・所属検証は別途必要。 | [AS-R11](../assurance/assessments/AS-R11.yaml) | 部分充足 | true |
| [FA-P03-08](../catalog/flow-audit/FA-P03-08.yaml) | [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) | 申告病院IDが搬送先と違えば拒否する。申告者の本人性・所属検証は別途必要。 | [AS-R11](../assurance/assessments/AS-R11.yaml) | 部分充足 | true |
| [FA-P01-12](../catalog/flow-audit/FA-P01-12.yaml) | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | 三つの入口で別の患者を選び、遷移後の患者番号・状態・表示条件が選択した患者と一致することを確認する。 | [AS-R116](../assurance/assessments/AS-R116.yaml) | 未充足 | false |
| [FA-P01-17](../catalog/flow-audit/FA-P01-17.yaml) | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | 電話での合意と申告を区別して確認し、実行ボタンの原文・患者・自院・確定後の表示を確認する。状態と搬送先の保存はSPEC-R07/R09で扱い、実行後の画面遷移先は未指定として残す。 | [AS-R124](../assurance/assessments/AS-R124.yaml) | 未充足 | false |
| [FA-P03-07](../catalog/flow-audit/FA-P03-07.yaml) | [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) | 自院確定・他院確定・調整中を区別し、対象患者を引き継いで取り下げ確認画面を開く。開くだけの段階と取り下げを実行する段階を分け、実行ボタンの表記はSPEC-R26の判断待ちを維持する。 | [AS-R125](../assurance/assessments/AS-R125.yaml) | 未充足 | false |
| [FA-P03-08](../catalog/flow-audit/FA-P03-08.yaml) | [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) | 自院の回答なし・可・不可の3条件で取り下げ、表示文言を照合する。他院の回答を用いず、状態と搬送先の更新はSPEC-R10と区別する。 | [AS-R126](../assurance/assessments/AS-R126.yaml) | 未充足 | false |
| [FA-P01-11](../catalog/flow-audit/FA-P01-11.yaml) | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | ログイン状態とログアウト状態の両入口、両要素完了後のホーム遷移を確認する。片方の入力だけでは完了と扱わない。認証の実体はSPEC-R21で別に評価する。 | [AS-R128](../assurance/assessments/AS-R128.yaml) | 未充足 | false |
| [FA-P02-04](../catalog/flow-audit/FA-P02-04.yaml) | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | ログイン状態とログアウト状態の両入口、両要素完了後のホーム遷移を確認する。片方の入力だけでは完了と扱わない。認証の実体はSPEC-R21で別に評価する。 | [AS-R128](../assurance/assessments/AS-R128.yaml) | 未充足 | false |
| [FA-P03-04](../catalog/flow-audit/FA-P03-04.yaml) | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | ログイン状態とログアウト状態の両入口、両要素完了後のホーム遷移を確認する。片方の入力だけでは完了と扱わない。認証の実体はSPEC-R21で別に評価する。 | [AS-R128](../assurance/assessments/AS-R128.yaml) | 未充足 | false |
| [FA-P01-06](../catalog/flow-audit/FA-P01-06.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P01-16](../catalog/flow-audit/FA-P01-16.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P01-18](../catalog/flow-audit/FA-P01-18.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P02-05](../catalog/flow-audit/FA-P02-05.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P02-08](../catalog/flow-audit/FA-P02-08.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P03-05](../catalog/flow-audit/FA-P03-05.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P03-06](../catalog/flow-audit/FA-P03-06.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P03-09](../catalog/flow-audit/FA-P03-09.yaml) | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| [FA-P01-04](../catalog/flow-audit/FA-P01-04.yaml) | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | 認証セッションを持たない試験端末から登録フォームを開き、医療機関向けログインやアカウント作成を要求されず患者情報の入力を開始できることを確認する。患者一覧・詳細の閲覧権限や医療機関向け入口とは別に確認する。 | [AS-R136](../assurance/assessments/AS-R136.yaml) | 未充足 | false |
| [FA-P01-06](../catalog/flow-audit/FA-P01-06.yaml) | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | 架空患者の登録結果と救急隊宛て本文を照合し、患者番号・登録日時・年齢・性別・主訴/その他既往歴等が一致し、リンク先が当該患者に通知した医療機関の一覧であることを確認する。他患者や単なるモデル識別文字列のリンクと取り違えない。「+」の場合は本文の送信を省く。 | [AS-R142](../assurance/assessments/AS-R142.yaml) | 未充足 | false |
| [FA-P01-16](../catalog/flow-audit/FA-P01-16.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| [FA-P02-05](../catalog/flow-audit/FA-P02-05.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| [FA-P02-08](../catalog/flow-audit/FA-P02-08.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| [FA-P03-05](../catalog/flow-audit/FA-P03-05.yaml) | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| [FA-P01-18](../catalog/flow-audit/FA-P01-18.yaml) | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定を行った事案の患者番号・確定医療機関・確定登録日時が本文と一致することを確認する。回答した別の医療機関や回答日時、患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R145](../assurance/assessments/AS-R145.yaml) | 未充足 | false |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定を行った事案の患者番号・確定医療機関・確定登録日時が本文と一致することを確認する。回答した別の医療機関や回答日時、患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R145](../assurance/assessments/AS-R145.yaml) | 未充足 | false |
| [FA-P03-06](../catalog/flow-audit/FA-P03-06.yaml) | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定を行った事案の患者番号・確定医療機関・確定登録日時が本文と一致することを確認する。回答した別の医療機関や回答日時、患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R145](../assurance/assessments/AS-R145.yaml) | 未充足 | false |
| [FA-P03-09](../catalog/flow-audit/FA-P03-09.yaml) | [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) | 取り下げ対象の患者番号・取り下げた医療機関・取り下げ日時が本文と一致することを確認する。搬送先を空にした後も、通知には取り下げた医療機関を識別できる値が含まれ、確定日時や後の再確定先と混同しない。「+」の通知省略も確認する。 | [AS-R147](../assurance/assessments/AS-R147.yaml) | 未充足 | false |
| [FA-P01-04](../catalog/flow-audit/FA-P01-04.yaml) | [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) | 試験用QRを実端末で読み取り、読取結果から患者情報登録フォームが開いて入力を開始できることを、QR・遷移先・端末の操作記録で確認する。URLを手入力して開くことやQR台帳の登録だけで代用しない。ログイン不要はSPEC-R136、プリセットはSPEC-R40と併せて確認する。 | [AS-R148](../assurance/assessments/AS-R148.yaml) | 未充足 | false |
| [FA-P01-07](../catalog/flow-audit/FA-P01-07.yaml) | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| [FA-P02-03](../catalog/flow-audit/FA-P02-03.yaml) | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| [FA-P03-03](../catalog/flow-audit/FA-P03-03.yaml) | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| [FA-P01-02](../catalog/flow-audit/FA-P01-02.yaml) | [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。 | [AS-R151](../assurance/assessments/AS-R151.yaml) | 保留 | false |
| [FA-P01-19](../catalog/flow-audit/FA-P01-19.yaml) | [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。 | [AS-R151](../assurance/assessments/AS-R151.yaml) | 保留 | false |
| [FA-P02-09](../catalog/flow-audit/FA-P02-09.yaml) | [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。 | [AS-R151](../assurance/assessments/AS-R151.yaml) | 保留 | false |
| [FA-P03-10](../catalog/flow-audit/FA-P03-10.yaml) | [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。 | [AS-R151](../assurance/assessments/AS-R151.yaml) | 保留 | false |
| [FA-P03-11](../catalog/flow-audit/FA-P03-11.yaml) | [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。 | [AS-R151](../assurance/assessments/AS-R151.yaml) | 保留 | false |
| [FA-P01-11](../catalog/flow-audit/FA-P01-11.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| [FA-P02-04](../catalog/flow-audit/FA-P02-04.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| [FA-P03-04](../catalog/flow-audit/FA-P03-04.yaml) | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| [FA-P01-10](../catalog/flow-audit/FA-P01-10.yaml) | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | 圏を1つ選ぶと圏内の全登録番号へ記録し、圏外へ記録しない。複数番号も保持する。 | [AS-R27](../assurance/assessments/AS-R27.yaml) | 充足 | true |
| [FA-P01-10](../catalog/flow-audit/FA-P01-10.yaml) | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | 既知の生年月日と全項目を入力した場合、通知記録に各値を保持する。 | [AS-R28](../assurance/assessments/AS-R28.yaml) | 充足 | true |
| [FA-P01-10](../catalog/flow-audit/FA-P01-10.yaml) | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 実端末で受信できる。模擬記録だけでは充足しない。 | [AS-R29](../assurance/assessments/AS-R29.yaml) | 未充足 | false |
| [FA-P02-04](../catalog/flow-audit/FA-P02-04.yaml) | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 実端末で受信できる。模擬記録だけでは充足しない。 | [AS-R29](../assurance/assessments/AS-R29.yaml) | 未充足 | false |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | 登録した値を保持する。生年月日の入力操作と妥当な日付の検証は別仕様で評価する。 | [AS-R33](../assurance/assessments/AS-R33.yaml) | 充足 | true |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | 選択肢が原資料と一致し、選択外の値を拒否する。 | [AS-R34](../assurance/assessments/AS-R34.yaml) | 部分充足 | true |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) | 6項目を保持し、数値でない入力を拒否する。資料にない臨床上の閾値を追加しない。 | [AS-R35](../assurance/assessments/AS-R35.yaml) | 充足 | true |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | 原資料の選択肢・EVM規則と照合し、選択した方式で入力を検証する。 | [AS-R36](../assurance/assessments/AS-R36.yaml) | 部分充足 | true |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | 選択した隊の車両を登録時に写す。実QR読取・画面の編集禁止まで確認する。 | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | true |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | 選択値を保持し、存在しない圏を拒否する。画面の候補は参加医療機関の属する圏だけに限定する。 | [AS-R46](../assurance/assessments/AS-R46.yaml) | 部分充足 | true |
| [FA-P01-02](../catalog/flow-audit/FA-P01-02.yaml) | [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) | 項目ごとの目的、登録主体、利用者、利用経路を対応づけ、目的外利用がないことを運用・認可・記録で確認する。 | [AS-R71](../assurance/assessments/AS-R71.yaml) | 未充足 | false |
| [FA-P01-05](../catalog/flow-audit/FA-P01-05.yaml) | [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) | 項目ごとの目的、登録主体、利用者、利用経路を対応づけ、目的外利用がないことを運用・認可・記録で確認する。 | [AS-R71](../assurance/assessments/AS-R71.yaml) | 未充足 | false |
