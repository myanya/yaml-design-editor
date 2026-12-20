# 差異の代替と再評価計画

YAML原本とYDEのビューから生成しています。直接編集しません。
領域と残る理由は別の軸です。未着手をYDEの制約と断定せず、再現済みの制約には根拠を残します。
確認計画の整備・台帳検証の成功は、要求の実行済み・充足・差異の解消を意味しません。

## 対応方針の一覧

| 差異 | 領域 | 残る理由 | 方針 | 確認先 | 次にすること |
|---|---|---|---|---|---|
| [GAP-01 本人確認とアクセス制御](../assurance/gaps/GAP-01.yaml) | 認証・認可 | 外部基盤・運用が必要  | 代替モデルあり | 依頼者・後続設計担当 | 役割・経路・データごとの権限表と、例外閲覧の承認者を決める。 |
| [GAP-02 SMS・サイト内通知](../assurance/gaps/GAP-02.yaml) | 外部連携 | 外部基盤・運用が必要  | 代替モデルあり | 依頼者・後続設計担当 | SMSとサイト通知の接点・結果・失敗時の運用を設計する。 |
| [GAP-03 専用画面と表示条件](../assurance/gaps/GAP-03.yaml) | 画面差異 | 詳細化・実装が未着手  | 代替モデルあり | 依頼者・後続設計担当 | REVIEW-109でホームとメニューの入口、実認証、確定後の他院からの直接参照拒否、公開期限を確認する。QR起動と期限後の再起動はDEC-27/28の未指定条件を確認する。 |
| [GAP-04 時刻による公開停止](../assurance/gaps/GAP-04.yaml) | 実行環境 | 外部基盤・運用が必要 詳細化・実装が未着手 仕様・判断が未確定  | 代替モデルあり | 依頼者・後続設計担当 | 時刻源・期限判定の配置・ファイル認可・フォーム状態を設計する。 DEC-28で再起動手順と未登録値・旧画像・時刻の扱いを合意する。 |
| [GAP-05 位置情報と外部地図](../assurance/gaps/GAP-05.yaml) | 外部連携 | 詳細化・実装が未着手 外部基盤・運用が必要  | 代替モデルあり | 依頼者・後続設計担当 | 測位拒否・変換失敗の扱いと実機の許可条件を確認し、架空データで取得・変換・登録の記録を比較する。 |
| [GAP-06 運用マスタと実際の利用経路の差異](../assurance/gaps/GAP-06.yaml) | 未実装 | 詳細化・実装が未着手 外部基盤・運用が必要  | 代替モデルあり | 依頼者・後続設計担当 | 実機・認証基盤の導入時にGAP-01・10・11の証跡と照らし、マスタ更新の反映範囲を確認する。 |
| [GAP-07 保管期限が未確定](../assurance/gaps/GAP-07.yaml) | 仕様未確定 | 仕様・判断が未確定 外部基盤・運用が必要  | 仕様・判断の確認待ち | 依頼者・後続設計担当 | 情報管理責任者に、保持期間と削除・復元の対象範囲を確認する。 |
| [GAP-08 マスタ参照を伴うLifecycle入口の結合](../assurance/gaps/GAP-08.yaml) | 実行環境 | 再現済みのYDE制約  | 代替モデルあり | 依頼者・YDE拡張の判断担当 | YDE拡張の要否は別途判断し、現在は初期化と履歴の一致を回帰検証する。 |
| [GAP-09 資料照合後も未確定の入力細則と削除方針](../assurance/gaps/GAP-09.yaml) | 仕様未確定 | 仕様・判断が未確定  | 代替モデルあり | 依頼者・資料照合担当 | 実証時の設定または依頼者の判断で入力細則と削除方針を確定する。 |
| [GAP-10 QR画像・URL・読取結果の整合](../assurance/gaps/GAP-10.yaml) | 未実装 | 詳細化・実装が未着手 外部基盤・運用が必要  | 代替モデルあり | 後続設計担当 | QR生成読取とフォームの接続方式を決める。 |
| [GAP-11 ユーザー台帳と認証ユーザーの接続](../assurance/gaps/GAP-11.yaml) | 外部連携 | 外部基盤・運用が必要  | 代替モデルあり | 後続設計担当 | 認証基盤の発行・同期・失効とパスワード再設定を設計し、メール/URLの期限・再使用・再設定後の遷移/セッションを確認する。 |
| [GAP-12 規模・容量の試験条件と基盤](../assurance/gaps/GAP-12.yaml) | 非機能・運用 | 仕様・判断が未確定 外部基盤・運用が必要  | 仕様・判断の確認待ち | 依頼者・性能試験担当・基盤担当 | 性能・容量の合格条件を決めて試験計画へ落とし込む。 |
| [GAP-13 監視・診断・監査の運用体制](../assurance/gaps/GAP-13.yaml) | 非機能・運用 | 外部基盤・運用が必要  | 確認計画を記録 | 基盤担当・運用責任者・セキュリティ担当 | 候補基盤と運用側の分担を作り、体制・診断・監査資料を収集する。 |
| [GAP-14 認証・データ・端末の監査記録](../assurance/gaps/GAP-14.yaml) | 認証・認可 | 外部基盤・運用が必要 詳細化・実装が未着手  | 確認計画を記録 | 認証基盤担当・端末管理担当・運用責任者 | 認証・データ・端末のログ取得点と保管・閲覧権限を設計する。 |
| [GAP-15 保存と通信の暗号化](../assurance/gaps/GAP-15.yaml) | 認証・認可 | 外部基盤・運用が必要  | 確認計画を記録 | 基盤担当・セキュリティ担当 | 原資料の方式と採用環境の差を記録し、適用基準を確認する。 |
| [GAP-16 停止・架電切替・再開の運用](../assurance/gaps/GAP-16.yaml) | 非機能・運用 | 詳細化・実装が未着手 外部基盤・運用が必要  | 確認計画を記録 | 運用責任者・救急隊/医療機関の連絡担当・基盤担当 | 停止判断者・周知先・停止画面・架電切替・再開の責任分担を具体化する。 |
| [GAP-17 外部基準の適用版と条項照合](../assurance/gaps/GAP-17.yaml) | 仕様未確定 | 仕様・判断が未確定  | 仕様・判断の確認待ち | 依頼者・情報管理責任者・基準照合担当 | STD-02の版と対象業務が確認できるまで保留。4件の確定後も条項別の要求・実施証跡を確認してから再評価する。 |
| [GAP-18 国内保管・複製・冗長化](../assurance/gaps/GAP-18.yaml) | 非機能・運用 | 外部基盤・運用が必要  | 確認計画を記録 | 基盤担当・運用責任者・情報管理責任者 | 対象基盤と復旧目標を決め、保全範囲・保持削除との整合を確認する。 |
| [GAP-19 端末の離席・盗難・紛失対策](../assurance/gaps/GAP-19.yaml) | 非機能・運用 | 外部基盤・運用が必要  | 確認計画を記録 | 端末管理担当・運用責任者 | 対象端末、管理方式、盗難・紛失時の連絡と削除承認を決める。 |
| [GAP-20 情報保護の利用・提供・受付・改定の運用](../assurance/gaps/GAP-20.yaml) | 非機能・運用 | 詳細化・実装が未着手 仕様・判断が未確定 外部基盤・運用が必要  | 確認計画を記録 | 依頼者・情報管理責任者・後続の運用/認証担当 | 運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [GAP-21 ユーザビリティの実端末・利用者による確認](../assurance/gaps/GAP-21.yaml) | 非機能・運用 | 詳細化・実装が未着手 仕様・判断が未確定 外部基盤・運用が必要  | 確認計画を記録 | 依頼者・代表利用者・画面設計担当 | 具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [GAP-22 導入支援の教材・練習・実演・動画・訓練](../assurance/gaps/GAP-22.yaml) | 非機能・運用 | 詳細化・実装が未着手 仕様・判断が未確定 外部基盤・運用が必要  | 確認計画を記録 | 依頼者・導入担当・操作を熟知した管理者 | 具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [GAP-23 取り下げ後の再表示と48時間非表示の優先関係](../assurance/gaps/GAP-23.yaml) | 仕様未確定 | 仕様・判断が未確定  | 仕様・判断の確認待ち | 依頼者・業務/認可/時間制御の設計担当 | DEC-24の候補をレビューし、合意した期待値をREVIEW-146と自動検証へ反映する。 |
| [GAP-24 電話での患者同定と実搬送への引き継ぎ](../assurance/gaps/GAP-24.yaml) | 非機能・運用 | 詳細化・実装が未着手 外部基盤・運用が必要 仕様・判断が未確定  | 確認計画を記録 | 依頼者・救急隊/医療機関の業務運用担当 | 電話照合と搬送への引き継ぎの担当・確認順・記録を合意し、机上/模擬通話で検証する。 |
| [GAP-25 登録後の訂正・可否回答の参考利用・利用不能時の切替](../assurance/gaps/GAP-25.yaml) | 非機能・運用 | 詳細化・実装が未着手 外部基盤・運用が必要 仕様・判断が未確定  | 確認計画を記録 | 依頼者・救急隊/医療機関の業務運用担当 | 運用担当・通常の手順・記録と復旧時の照合を確認し、机上/模擬通話で検証する。 |

## 個別の根拠と再評価

### GAP-01 本人確認とアクセス制御

要求: 利用者の本人性・所属、電話合意の事実、医療機関・管理者のアクセス権を担保する。

対象仕様: [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) [SPEC-R41](../catalog/specifications/SPEC-R41.yaml) [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) [SPEC-R65](../catalog/specifications/SPEC-R65.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) [SPEC-R152](../catalog/specifications/SPEC-R152.yaml) [SPEC-R159](../catalog/specifications/SPEC-R159.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R112](../catalog/specifications/SPEC-R112.yaml)

分類の根拠: 医療機関IDと電話合意は申告値で、実認証・認可には接続していない。YDE一般の表現不能とは断定しない。

今回の代替: 医療機関ID・電話合意の申告とビューの絞り込みで業務上の分岐を確認する。

実行定義: confirm-case withdraw-case register-response participant-coordinating participant-confirmed

残る差異: ファイル・CLI・任意の病院IDを使う経路は制限しない。認証・認可・通話の実在を担保できない。 ログイン状態による入口と共通ログアウトを追加照合したが、二要素認証とセッション失効は未接続。 医療機関が救急隊の入力内容を変更できないことも全編集経路で未確認。 DEC-23でSPEC-R136・SPEC-R144・SPEC-R146へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。 救急隊側からの受入確定登録の禁止（SPEC-R159）も、役割による認可が未接続。 閲覧元の選択は認証済みの本人や所属を保証しない。通知先外の参加者が調整中を閲覧することと、確定後の他院からの直接参照を拒否することは別に検証する。

根拠・再現手順: [assurance/tests/suites/business.yaml](../assurance/tests/suites/business.yaml) [sources/originals/05-architecture-er.pdf](../sources/originals/05-architecture-er.pdf) [assurance/decisions/DEC-20.yaml](../assurance/decisions/DEC-20.yaml) [assurance/decisions/DEC-21.yaml](../assurance/decisions/DEC-21.yaml) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml) [assurance/decisions/DEC-31.yaml](../assurance/decisions/DEC-31.yaml) [assurance/decisions/DEC-33.yaml](../assurance/decisions/DEC-33.yaml) [assurance/decisions/DEC-53.yaml](../assurance/decisions/DEC-53.yaml)

確認先: 依頼者・後続設計担当

再評価を始める条件: 生成アプリの認証・認可方式と電話確認の運用を決定するとき

確認する内容と証跡: 医療機関/管理者の二要素認証と役割別の許可・拒否を、UI・API・画像の直接参照を含めて検証する。管理者の例外閲覧は承認と監査を確認する。 REVIEW-21/128/134で認証の両要素、入口の状態、ログアウトと直接参照の認可を区別して確認する。 REVIEW-152で簡易ガイドから追加した条件を確認する。

次の作業: 役割・経路・データごとの権限表と、例外閲覧の承認者を決める。

### GAP-02 SMS・サイト内通知

要求: 正しい宛先・本文で送信し、実端末・サイトで受信する。

対象仕様: [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) [SPEC-R147](../catalog/specifications/SPEC-R147.yaml)

分類の根拠: 通知レコードの宛先・項目・チャネルは検証済みだが、実配送サービスは接続していない。

今回の代替: 救急隊と医療機関の通知先・主要項目・SMS/サイトの区別をnotificationsへ記録する。

実行定義: register-case register-response confirm-case

残る差異: 実配信・再送・配送結果・サイトの受信UIは未実装。救急隊の通知先一覧リンクはモデル識別文字列で、実URLではない。 DEC-23でSPEC-R142・SPEC-R143・SPEC-R145・SPEC-R147へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

根拠・再現手順: [assurance/tests/suites/business.yaml](../assurance/tests/suites/business.yaml) [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml)

確認先: 依頼者・後続設計担当

再評価を始める条件: 外部サービス接続と通知仕様を設計するとき

確認する内容と証跡: 架空宛先への送受信、対象外への非配信、配送結果を確認する。再送・重複・失敗時の扱いは資料未確定の試験条件として合意する。

次の作業: SMSとサイト通知の接点・結果・失敗時の運用を設計する。

### GAP-03 専用画面と表示条件

要求: 原画面の手順・項目・通知・エラー・確認文言を実現する。

対象仕様: [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R19](../catalog/specifications/SPEC-R19.yaml) [SPEC-R26](../catalog/specifications/SPEC-R26.yaml) [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) [SPEC-R103](../catalog/specifications/SPEC-R103.yaml) [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) [SPEC-R108](../catalog/specifications/SPEC-R108.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [SPEC-R111](../catalog/specifications/SPEC-R111.yaml) [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) [SPEC-R129](../catalog/specifications/SPEC-R129.yaml) [SPEC-R131](../catalog/specifications/SPEC-R131.yaml) [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) [SPEC-R133](../catalog/specifications/SPEC-R133.yaml) [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) [SPEC-R149](../catalog/specifications/SPEC-R149.yaml) [SPEC-R156](../catalog/specifications/SPEC-R156.yaml) [SPEC-R157](../catalog/specifications/SPEC-R157.yaml)

分類の根拠: 専用画面の全条件は未分解で、汎用フォームとの差がある。試していない条件をYDEの制約に分類しない。

今回の代替: YDEのフォーム・操作・一覧で代表手順を再現する。参加医療機関別の調整中一覧と自院確定一覧に共通の48時間条件を適用する。

実行定義: care-dashboard participant-coordinating participant-confirmed

残る差異: 入力20項目と14画面契約を照合し、6件の実行ボタン対応を遷移から分けた。専用の回答ボタン・確認画面・表示連動・共通の戻りは未実現。取り下げの実行ボタン原文「受入確定」はDEC-04の判断待ち。未指定の保存効果・遷移先・表示優先順を補完していない。 ログイン・再設定・共通ログアウト・ポリシーの公開と入口も未実現。 DEC-23でSPEC-R136・SPEC-R138・SPEC-R139・SPEC-R140・SPEC-R144へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。 SPEC-R148でQR読取を起点とする患者情報登録フォームの起動を独立して追跡する。 SPEC-R149で画像期限経過後の患者情報登録フォームの再起動を独立して追跡する。

根拠・再現手順: [assurance/DASHBOARD.md](../assurance/DASHBOARD.md) [assurance/decisions/DEC-16.yaml](../assurance/decisions/DEC-16.yaml) [output/input-field-mapping.md](../output/input-field-mapping.md) [assurance/decisions/DEC-17.yaml](../assurance/decisions/DEC-17.yaml) [output/screen-contracts.md](../output/screen-contracts.md) [assurance/decisions/DEC-18.yaml](../assurance/decisions/DEC-18.yaml) [assurance/decisions/DEC-19.yaml](../assurance/decisions/DEC-19.yaml) [assurance/decisions/DEC-20.yaml](../assurance/decisions/DEC-20.yaml) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml) [assurance/decisions/DEC-26.yaml](../assurance/decisions/DEC-26.yaml) [assurance/decisions/DEC-31.yaml](../assurance/decisions/DEC-31.yaml) [assurance/decisions/DEC-53.yaml](../assurance/decisions/DEC-53.yaml)

確認先: 依頼者・後続設計担当

再評価を始める条件: 画面仕様の全件分解と生成UIの設計時

確認する内容と証跡: 原画面の各項目・選択肢・表示条件・文言・端末での手順を対応表と画面操作の証跡で確認する。 REVIEW-156で簡易ガイドから追加した条件を確認する。 REVIEW-157で取得困難な任意項目の省略と必須条件を区別して確認する。

次の作業: REVIEW-109でホームとメニューの入口、実認証、確定後の他院からの直接参照拒否、公開期限を確認する。QR起動と期限後の再起動はDEC-27/28の未指定条件を確認する。

### GAP-04 時刻による公開停止

要求: 画像の10分制限と事案の48時間制限を各経路へ適用する。

対象仕様: [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) [SPEC-R149](../catalog/specifications/SPEC-R149.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml)

分類の根拠: 申告時刻による期限判定は実行できるが、実アップロード時刻・時計・認可は接続していない。

今回の代替: 最初の画像時刻・登録日時・観測日時をYDEの式で秒差へ変換し、画像確認と画像付き登録を600秒未満に制限する。ダッシュボードの4区画で画像の600秒・事案と病院別2一覧の172800秒の境界を模擬する。

実行定義: review-image-input register-case-with-images set-simulation-time participant-coordinating participant-confirmed

残る差異: 自動時計、実アップロードの開始時刻の保証、専用の再起動画面、全参照経路の遮断は未実装。呼出し時刻と最初の画像時刻は申告値で、改ざん防止や確認から登録への画面状態管理はない。管理用の既存区画・候補ビュー・ID詳細・YAML・画像ファイルは直接参照できる。非表示とデータ削除を同一視しない。タイムゾーンの変換・夏時間・うるう秒は対象外。 DEC-23でSPEC-R146へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。 SPEC-R149で画像期限経過後の患者情報登録フォームの再起動を独立して追跡する。

根拠・再現手順: [assurance/tests/suites/time-control.yaml](../assurance/tests/suites/time-control.yaml) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml) [assurance/decisions/DEC-26.yaml](../assurance/decisions/DEC-26.yaml) [assurance/decisions/DEC-53.yaml](../assurance/decisions/DEC-53.yaml)

確認先: 依頼者・後続設計担当

再評価を始める条件: 期限判定と認可を行う実行環境を決めるとき

確認する内容と証跡: 信頼する時刻を使用し、600秒・172800秒の境界を全参照経路で拒否する。再起動画面と画像追加時の開始時刻保持も画面・接続試験で確認する。

次の作業: 時刻源・期限判定の配置・ファイル認可・フォーム状態を設計する。 DEC-28で再起動手順と未登録値・旧画像・時刻の扱いを合意する。

### GAP-05 位置情報と外部地図

要求: 端末GPSと位置変換サービスから出動場所を記録する。

対象仕様: [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) [SPEC-R141](../catalog/specifications/SPEC-R141.yaml)

分類の根拠: 事案に住所を渡す部分は実行できる。実機の位置取得と住所変換は外部基盤に依存し、確認画面への連携は未着手。

今回の代替: 登録時に選択した救急隊の架空の住所変換結果を、画像の有無を問わず事案に保存する。位置の入力欄は登録操作に設けない。

実行定義: register-case register-case-with-images emergency-team care-case

残る差異: 端末GPS、許可確認、座標から住所への変換、地図リンクは未接続。SPEC-R141の入力から確認への遷移時に取得した事実も確認できない。登録時に模擬値がなければ未記録にするのは実験用の挙動。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml) [assurance/decisions/DEC-53.yaml](../assurance/decisions/DEC-53.yaml)

確認先: 依頼者・後続設計担当

再評価を始める条件: 外部連携モデルを拡張するとき

確認する内容と証跡: 実機でGPS許可から住所変換・確認・登録までの時点と値を照合し、救急隊の手入力・修正が不要か確認する。精度の数値や修正禁止は仮定しない。

次の作業: 測位拒否・変換失敗の扱いと実機の許可条件を確認し、架空データで取得・変換・登録の記録を比較する。

### GAP-06 運用マスタと実際の利用経路の差異

要求: 医療機関・利用者・救急隊QRの登録保守と、端末や認証基盤からの実利用をつなぐ。

対象仕様: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-F-2-2-1-1](../catalog/specifications/SPEC-F-2-2-1-1.yaml) [SPEC-F-2-2-2-1](../catalog/specifications/SPEC-F-2-2-2-1.yaml) [SPEC-F-2-1-1-1](../catalog/specifications/SPEC-F-2-1-1-1.yaml) [SPEC-F-2-1-2-1](../catalog/specifications/SPEC-F-2-1-2-1.yaml)

分類の根拠: 運用支援の4原機能行とSPEC-R40を再点検した。登録と更新・削除は架空マスタで検証し、実機や認証基盤での利用まで実現したとは扱わない。

今回の代替: ユーザー台帳とQRレコードを追加し、YDEの登録・更新・削除で保守する。QRの生成読取はGAP-10、認証ユーザーの発行失効はGAP-11へ分離した。

実行定義: register-emergency-qr update-emergency-qr delete-emergency-qr register-hospital-user update-hospital-user delete-hospital-user register-case

残る差異: 救急隊と車両はマスタから設定する。QRの生成・読取・入力時の編集禁止はGAP-10、利用者の発行失効はGAP-11、管理権限はGAP-01に残る。

根拠・再現手順: [planning/work-packages/WP-20-03.yaml](../planning/work-packages/WP-20-03.yaml) [assurance/decisions/DEC-54.yaml](../assurance/decisions/DEC-54.yaml)

確認先: 依頼者・後続設計担当

再評価を始める条件: QR読取・認証連携・管理者権限の接続条件が決まったとき

確認する内容と証跡: QRの内容から事案へ設定された隊・車両、ユーザーの所属と有効な利用権限が実運用の記録に合うか確認する。

次の作業: 実機・認証基盤の導入時にGAP-01・10・11の証跡と照らし、マスタ更新の反映範囲を確認する。

### GAP-07 保管期限が未確定

要求: 必要最小限の保管期限を決め、期間経過後に削除する。

対象仕様: [SPEC-R24](../catalog/specifications/SPEC-R24.yaml)

分類の根拠: 保存期間の具体値は資料にない。48時間の非表示を保存期限と扱えない。

今回の代替: 48時間の非表示とは別の要求として管理する。

実行定義:

残る差異: 保存期間の具体値、バックアップ等の対象範囲、承認者が未確定。

根拠・再現手順: [sources/originals/08-privacy-policy.pdf](../sources/originals/08-privacy-policy.pdf)

確認先: 依頼者・後続設計担当

再評価を始める条件: 運用責任者が保持・削除の要件を決定するとき

確認する内容と証跡: 期間・削除対象・バックアップ等の復元範囲・承認者を決め、期限経過後の削除と復元の挙動を確認する。

次の作業: 情報管理責任者に、保持期間と削除・復元の対象範囲を確認する。

### GAP-08 マスタ参照を伴うLifecycle入口の結合

要求: 受け手PF-01を持つ登録操作にはLifecycleの入口を直接付けられない。

対象仕様: [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R27](../catalog/specifications/SPEC-R27.yaml)

分類の根拠: 受け手を持つ登録操作にLifecycle入口を直接付ける定義は検証で拒否される。再現できた結合制約に限定して分類する。

今回の代替: DEC-07に従い初期状態と履歴を明示する。業務結果の初期状態は受入検証で確認する。

実行定義: register-case care-lifecycle

残る差異: 入口の自動初期化とYAMLに書いた初期化を一元化できていない。定義変更時の一致を検査する必要がある。再現はregister-caseにlifecycle: care-lifecycleを追加してvalidateする。拒否結果をassurance/evidence/lifecycle-entry-limitation.jsonへ保存。

根拠・再現手順: [assurance/evidence/lifecycle-entry-limitation.json](../assurance/evidence/lifecycle-entry-limitation.json) [assurance/tests/suites/gap-management.yaml](../assurance/tests/suites/gap-management.yaml)

確認先: 依頼者・YDE拡張の判断担当

再評価を始める条件: Lifecycle入口とマスタ参照の結合を見直すとき。拡張の実施は別途判断する。

確認する内容と証跡: CHECK-G-014で受け手付き登録へのLifecycle追加を拒否する現状を再現する。見直す際は初期状態・履歴・マスタ参照を含めて再実行する。

次の作業: YDE拡張の要否は別途判断し、現在は初期化と履歴の一致を回帰検証する。

### GAP-09 資料照合後も未確定の入力細則と削除方針

要求: 年齢の境界、性別・JCSの選択肢、GCSの各桁、参照中マスタの削除条件を原仕様と一致と断定できない。

対象仕様: [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R140](../catalog/specifications/SPEC-R140.yaml)

分類の根拠: 資料に明記された形式は検証できるが、全選択肢と境界・削除方針は未確定。未確定をYDEの制約としない。

今回の代替: DEC-08で資料に明記された部分を照合し、DEC-05/06の実験条件を維持する。日付・GCSの文字形式と、自由文字列・EVM各桁を制限できない現状を別の期待値として確認する。

実行定義: care-case

残る差異: 年齢の基準時点と閏日、性別・JCSの全選択肢、EVM各桁の許容範囲は依頼者または実証時の設定等による追加確認が必要。GCSの3桁形式のみをEVM検証の代替にしている。参照中の削除方針はDEC-06の実験条件のまま。 ER図の1:Nから最小件数・必須性・削除連鎖は確定しない。参照中マスタの削除拒否は実験条件として維持する。 DEC-23でSPEC-R138・SPEC-R140へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。

根拠・再現手順: [assurance/decisions/DEC-08.yaml](../assurance/decisions/DEC-08.yaml) [assurance/tests/suites/input-rules.yaml](../assurance/tests/suites/input-rules.yaml) [assurance/decisions/DEC-21.yaml](../assurance/decisions/DEC-21.yaml) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml)

確認先: 依頼者・資料照合担当

再評価を始める条件: 実証時の設定・入力規則資料を追加取得するか、依頼者が実験条件を決定したとき

確認する内容と証跡: 年齢の基準、性別・JCS・GCSの選択肢、参照中のマスタ削除を合意し、境界と拒否例をYAML検証へ追加する。

次の作業: 実証時の設定または依頼者の判断で入力細則と削除方針を確定する。

### GAP-10 QR画像・URL・読取結果の整合

要求: QR画像から救急隊・車両を読み、患者入力画面に編集不能な初期値を設定する。

対象仕様: [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) [SPEC-R148](../catalog/specifications/SPEC-R148.yaml)

分類の根拠: 画像・URL・隊の台帳保守は検証済みだが、QR生成・読取・フォーム起動は未実装。

今回の代替: YDEでQRレコードの画像ファイル・URL・隊・車両を管理する。画像の存在・許可拡張子と隊参照を検証する。

実行定義: register-emergency-qr update-emergency-qr

残る差異: QR生成・デコード・URLと画像の一致・紙媒体との一致・フォーム起動と編集禁止は未実装。付属SVGは代用品であり、QRを読み取れることの証跡ではない。YDE本体の拡張は行わず後続の生成・外部連携で判断する。 原図の旧名称・QRコードURL・実証中のQR画像要求を別々に保持する。 DEC-23でSPEC-R137へ接続した。対応づけは専用画面・通知本文・外部接続・紙運用の充足や実行済みを意味しない。 SPEC-R148でQR読取を起点とする患者情報登録フォームの起動を独立して追跡する。

根拠・再現手順: [assurance/tests/suites/support.yaml](../assurance/tests/suites/support.yaml) [assurance/decisions/DEC-21.yaml](../assurance/decisions/DEC-21.yaml) [assurance/decisions/DEC-23.yaml](../assurance/decisions/DEC-23.yaml) [assurance/decisions/DEC-26.yaml](../assurance/decisions/DEC-26.yaml)

確認先: 後続設計担当

再評価を始める条件: QR生成・読取と患者フォームの連携方式を決めたとき

確認する内容と証跡: 実QRの生成・読取結果、URL/画像/紙媒体の一致、フォームの隊・車両の初期値と編集禁止を確認する。

次の作業: QR生成読取とフォームの接続方式を決める。

### GAP-11 ユーザー台帳と認証ユーザーの接続

要求: 管理した利用者で医療機関サイトへログインでき、更新・削除を認証基盤へ反映する。

対象仕様: [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) [SPEC-R129](../catalog/specifications/SPEC-R129.yaml) [SPEC-R130](../catalog/specifications/SPEC-R130.yaml) [SPEC-R158](../catalog/specifications/SPEC-R158.yaml)

分類の根拠: 台帳の保守・参照整合は検証済みだが認証ユーザーと結び付いていない。

今回の代替: 氏名・所属医療機関を持つ模擬ユーザー台帳をYDEで保守し、所属の参照整合を検証する。

実行定義: register-hospital-user update-hospital-user delete-hospital-user

残る差異: 認証ユーザーの発行・失効、パスワード、二要素認証、管理者の認可は未接続。台帳削除を実ユーザーの失効と同一視しない。 再設定メールの受信と変更後パスワードの入力も未実現。 原図の医療機関応対者はユーザー作成のために保持する情報で、YDEの模擬台帳や実認証ユーザーとの同一性は未確定。 無操作24時間後の再ログインと二要素の再検証も未接続（SPEC-R158）。

根拠・再現手順: [assurance/tests/suites/support.yaml](../assurance/tests/suites/support.yaml) [assurance/decisions/DEC-20.yaml](../assurance/decisions/DEC-20.yaml) [assurance/decisions/DEC-21.yaml](../assurance/decisions/DEC-21.yaml) [assurance/decisions/DEC-33.yaml](../assurance/decisions/DEC-33.yaml)

確認先: 後続設計担当

再評価を始める条件: 認証基盤と必要属性・作成失効の連携方式を決めたとき

確認する内容と証跡: 台帳の登録・更新・削除を認証基盤の発行・変更・失効へ対応づけ、失効後のログインと既存セッションの扱いを確認する。 DEC-34で活動判定・判定契機を合意し、24時間境界の再認証を確認する。

次の作業: 認証基盤の発行・同期・失効とパスワード再設定を設計し、メール/URLの期限・再使用・再設定後の遷移/セッションを確認する。

### GAP-12 規模・容量の試験条件と基盤

要求: 実証規模を支える容量と負荷を、採用環境で検証する。

対象仕様: [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) [SPEC-R53](../catalog/specifications/SPEC-R53.yaml)

分類の根拠: 目安の数値はあるが、合否の基準と試験対象の基盤が未確定。

今回の代替: 43同時・430操作・約9GBの前提をカタログへ残し、試験条件の確認計画を作る。

実行定義:

残る差異: 応答時間・操作の時間幅・許容失敗率・余裕率が未確定。大容量データの投入・負荷試験は未実施。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf)

確認先: 依頼者・性能試験担当・基盤担当

再評価を始める条件: 対象環境と負荷・容量の受入条件を合意したとき

確認する内容と証跡: 43同時・430操作の時間幅と操作構成、約9GBのデータ条件を合意し、負荷・容量試験の入力と計測結果を保存する。

次の作業: 性能・容量の合格条件を決めて試験計画へ落とし込む。

### GAP-13 監視・診断・監査の運用体制

要求: 24時間365日の監視、第三者診断とパッチ、SOC資料による統制確認を実現する。

対象仕様: [SPEC-R54](../catalog/specifications/SPEC-R54.yaml) [SPEC-R55](../catalog/specifications/SPEC-R55.yaml) [SPEC-R56](../catalog/specifications/SPEC-R56.yaml)

分類の根拠: 構築基盤・運用組織の継続的な体制と実績を必要とする。YAML定義だけでは実績にならない。

今回の代替: 要求を3仕様に分け、体制と実施記録の確認先を管理する。

実行定義:

残る差異: 実基盤と運用組織が未選定。監視体制・診断・パッチ・監査報告の実績はない。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf)

確認先: 基盤担当・運用責任者・セキュリティ担当

再評価を始める条件: 候補基盤の責任分界と監査資料を取得したとき

確認する内容と証跡: 監視体制と連絡訓練、第三者診断とパッチ適用記録、対象範囲を明示したSOCレポートを確認する。

次の作業: 候補基盤と運用側の分担を作り、体制・診断・監査資料を収集する。

### GAP-14 認証・データ・端末の監査記録

要求: ログイン履歴、データ登録者・日時、端末操作ログを区別して取得・管理する。

対象仕様: [SPEC-R57](../catalog/specifications/SPEC-R57.yaml) [SPEC-R58](../catalog/specifications/SPEC-R58.yaml) [SPEC-R59](../catalog/specifications/SPEC-R59.yaml)

分類の根拠: 本人性・時刻・端末からの収集を保証する実装は未着手。業務履歴だけで保証したとは扱わない。

今回の代替: 3種類の記録について対象・保持条件・確認証跡を台帳へ整理する。

実行定義:

残る差異: 業務履歴は申告の隊ID・日時であり認証の監査証跡ではない。ログイン基盤と端末管理基盤は未接続。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf) [.yde/schemas/business/care-behavior.yaml](../.yde/schemas/business/care-behavior.yaml)

確認先: 認証基盤担当・端末管理担当・運用責任者

再評価を始める条件: 認証主体・信頼する時刻・端末管理と保全の方式を決めたとき

確認する内容と証跡: ログイン履歴6か月、データ登録者/日時、端末操作者/操作/日時をそれぞれ検索できる記録と保全手順を確認する。

次の作業: 認証・データ・端末のログ取得点と保管・閲覧権限を設計する。

### GAP-15 保存と通信の暗号化

要求: 保存時と通信時の暗号化を採用環境の全対象へ適用する。

対象仕様: [SPEC-R60](../catalog/specifications/SPEC-R60.yaml) [SPEC-R61](../catalog/specifications/SPEC-R61.yaml)

分類の根拠: 実行環境の保存・通信・鍵管理の保証が必要で、現在のファイル保存とCLI実行は証明にならない。

今回の代替: 保存場所・通信経路・鍵管理を確認する計画として管理する。

実行定義:

残る差異: YAML・画像を暗号化していない。実サービスの接続経路・終端・鍵管理と設定検証は未実施。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf)

確認先: 基盤担当・セキュリティ担当

再評価を始める条件: 実行環境・保存先・通信経路と適用基準を決めたとき

確認する内容と証跡: 保存対象・鍵・通信終端を棚卸しし、設定と実接続の証跡で暗号化の適用範囲を確認する。

次の作業: 原資料の方式と採用環境の差を記録し、適用基準を確認する。

### GAP-16 停止・架電切替・再開の運用

要求: 計画停止と緊急停止を区別し、架電による搬送調整へ切り替える。

対象仕様: [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) [SPEC-R63](../catalog/specifications/SPEC-R63.yaml)

分類の根拠: 停止フローを資料から抽出した段階で、停止制御・実際の周知・架電訓練は未実施。

今回の代替: 図4-1と本文に沿った停止前・停止中・再開時の確認項目を台帳に残す。

実行定義:

残る差異: 停止画面・利用無効化・復旧判定・周知・架電の訓練は未実装・未実施。CLIの終了を業務の切替検証とは扱わない。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf)

確認先: 運用責任者・救急隊/医療機関の連絡担当・基盤担当

再評価を始める条件: 停止判断者・周知経路・復旧基準を決めたとき

確認する内容と証跡: 計画停止の周知から再開までを図4-1に照合し、緊急停止は別の判断・連絡経路で模擬訓練する。画面・架電切替・再開承認の記録を残す。

次の作業: 停止判断者・周知先・停止画面・架電切替・再開の責任分担を具体化する。

### GAP-17 外部基準の適用版と条項照合

要求: 列挙された準拠文書について、対象版と適用条項を確認する。

対象仕様: [SPEC-R64](../catalog/specifications/SPEC-R64.yaml)

分類の根拠: 資料は4文書を列挙するが版と全適用条項を示さない。現在版を実証時の根拠に自動置換しない。

今回の代替: 原仕様の4文書をSTD-01〜04へ対応づけ、探索候補・取得版・採用判断・確認先を分離して管理する。

実行定義:

残る差異: 2025-02-16のラボ基準は4件中3件の版と範囲を確定した。STD-02の適用版・範囲が判明していない。契約上の採用、後続環境への適用、全条項の分解と準拠判断は別途確認する。別紙6の法令・業界ガイドラインの具体名・版も引き続き確認する。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf) [catalog/fragments/FR-PR-CONTEXT.yaml](../catalog/fragments/FR-PR-CONTEXT.yaml) [catalog/standards/STD-01.yaml](../catalog/standards/STD-01.yaml) [catalog/standards/STD-02.yaml](../catalog/standards/STD-02.yaml) [catalog/standards/STD-03.yaml](../catalog/standards/STD-03.yaml) [catalog/standards/STD-04.yaml](../catalog/standards/STD-04.yaml) [assurance/decisions/DEC-15.yaml](../assurance/decisions/DEC-15.yaml) [assurance/decisions/DEC-44.yaml](../assurance/decisions/DEC-44.yaml) [assurance/decisions/DEC-48.yaml](../assurance/decisions/DEC-48.yaml) [assurance/decisions/DEC-49.yaml](../assurance/decisions/DEC-49.yaml) [sources/external-manifest-2026-12-19.json](../sources/external-manifest-2026-12-19.json) [assurance/decisions/DEC-50.yaml](../assurance/decisions/DEC-50.yaml) [assurance/decisions/DEC-51.yaml](../assurance/decisions/DEC-51.yaml) [assurance/decisions/DEC-52.yaml](../assurance/decisions/DEC-52.yaml)

確認先: 依頼者・情報管理責任者・基準照合担当

再評価を始める条件: 基準日時点のSTD-02の版と適用範囲を示す公開情報を確認できたとき

確認する内容と証跡: ラボの適用版はDEC-49の条件で決める。STD-02の版と適用範囲が分かる公開根拠を確認する。実証契約の採用版や後続環境の適用は別に扱う。

次の作業: STD-02の版と対象業務が確認できるまで保留。4件の確定後も条項別の要求・実施証跡を確認してから再評価する。

### GAP-18 国内保管・複製・冗長化

要求: 国内保管、全データの保全、地域を分けた冗長構成を確認する。

対象仕様: [SPEC-R66](../catalog/specifications/SPEC-R66.yaml) [SPEC-R69](../catalog/specifications/SPEC-R69.yaml) [SPEC-R70](../catalog/specifications/SPEC-R70.yaml)

分類の根拠: 実環境と運用に依存する要求であり、YDE定義や台帳の検証だけでは保証できない。

今回の代替: 原資料の要求を個別仕様にし、接続後の確認計画と担当を台帳で管理する。

実行定義:

残る差異: 保存・複製先、保全方式、切替・復旧目標が未確定。原資料の製品構成やGit保存をラボの保全実績にはしない。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf)

確認先: 基盤担当・運用責任者・情報管理責任者

再評価を始める条件: 採用基盤・対象範囲と責任分担を決定したとき

確認する内容と証跡: 国内の保存・複製先と運用主体、ミラー/スナップショット/レプリケーション、地域間の切替を構成資料と架空データの復元試験で確認する。

次の作業: 対象基盤と復旧目標を決め、保全範囲・保持削除との整合を確認する。

### GAP-19 端末の離席・盗難・紛失対策

要求: パスコード・自動ロック・遠隔削除を実機と端末管理基盤で確認する。

対象仕様: [SPEC-R67](../catalog/specifications/SPEC-R67.yaml) [SPEC-R68](../catalog/specifications/SPEC-R68.yaml)

分類の根拠: 実環境と運用に依存する要求であり、YDE定義や台帳の検証だけでは保証できない。

今回の代替: 原資料の要求を個別仕様にし、接続後の確認計画と担当を台帳で管理する。

実行定義:

残る差異: 端末配布と管理基盤に接続していない。設定値・削除範囲・オフライン時の対応が未確定。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf)

確認先: 端末管理担当・運用責任者

再評価を始める条件: 採用基盤・対象範囲と責任分担を決定したとき

確認する内容と証跡: 架空データの検証用端末で、パスコード必須・自動ロック・遠隔削除を実行し、設定と結果・承認を記録する。

次の作業: 対象端末、管理方式、盗難・紛失時の連絡と削除承認を決める。

### GAP-20 情報保護の利用・提供・受付・改定の運用

要求: 利用目的、安全管理、第三者提供、開示訂正、問合せ窓口、合理的な改定、重要変更の1週間前告知を運用として満たす必要がある。

対象仕様: [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) [SPEC-R72](../catalog/specifications/SPEC-R72.yaml) [SPEC-R73](../catalog/specifications/SPEC-R73.yaml) [SPEC-R74](../catalog/specifications/SPEC-R74.yaml) [SPEC-R75](../catalog/specifications/SPEC-R75.yaml) [SPEC-R76](../catalog/specifications/SPEC-R76.yaml) [SPEC-R77](../catalog/specifications/SPEC-R77.yaml) [SPEC-R131](../catalog/specifications/SPEC-R131.yaml)

分類の根拠: 条項のカタログ化と既存画面の入力・非表示は、情報保護運用の実装ではない。YDEで表現不能と確認したわけではなく、まず運用・判断を具体化する必要がある。

今回の代替: 原資料の条件を7仕様へ分解し、確認事項と判断待ちを一覧化する。業務を代行する実行モデルはまだない。

実行定義:

残る差異: 目的別の利用制御、管理策の統合、例外提供と不応答の判断・承認、窓口、改定版と告知記録が未実装。期限の具体値や判断者等は未確定。 両役割向けの公開画面へ本文と版を反映する経路も未実装。

根拠・再現手順: [sources/originals/08-privacy-policy.pdf](../sources/originals/08-privacy-policy.pdf) [assurance/decisions/DEC-13.yaml](../assurance/decisions/DEC-13.yaml) [assurance/decisions/DEC-20.yaml](../assurance/decisions/DEC-20.yaml)

確認先: 依頼者・情報管理責任者・後続の運用/認証担当

再評価を始める条件: 後続システムの主体・利用目的・窓口・改定責任者と判断基準を具体化するとき

確認する内容と証跡: 利用目的と項目の対応、5種リスクの管理策、第三者提供の原則と5例外、開示訂正と全部/一部不応答、窓口到達、改定理由・版、重要変更の1週間前告知を個別に確認する。認証はGAP-01、監査/暗号化/保全/端末はGAP-14/15/18/19、保持削除はGAP-07と合わせて確認する。

次の作業: 運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。

### GAP-21 ユーザビリティの実端末・利用者による確認

要求: 画面構成、視認性・拡大、手順・用語・強調、誤操作防止とエラー処理を利用者に確認する必要がある。

対象仕様: [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) [SPEC-R80](../catalog/specifications/SPEC-R80.yaml) [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) [SPEC-R83](../catalog/specifications/SPEC-R83.yaml) [SPEC-R84](../catalog/specifications/SPEC-R84.yaml) [SPEC-R85](../catalog/specifications/SPEC-R85.yaml) [SPEC-R86](../catalog/specifications/SPEC-R86.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml)

分類の根拠: 資料と計画の存在は要求を実施した証拠ではない。YDEで表現不能と再現したわけではないため、未着手・未確定と外部の実施条件を区別して残す。

今回の代替: 原要求を保持し、YDEの確認計画と仕様からの逆引きで実施準備を管理する。原要求を代行する実行モデルはまだない。

実行定義:

残る差異: 対象端末・利用者群・合否基準・重要操作の範囲が未確定で、実端末と利用者による確認は未実施。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf) [assurance/decisions/DEC-14.yaml](../assurance/decisions/DEC-14.yaml) [assurance/decisions/DEC-55.yaml](../assurance/decisions/DEC-55.yaml)

確認先: 依頼者・代表利用者・画面設計担当

再評価を始める条件: 対象環境・担当・実施日と確認条件を合意し、確認記録が揃ったとき

確認する内容と証跡: REVIEW-78〜87で対象端末、課題条件、画面と操作記録、誤操作・修正・復帰結果を残す。

次の作業: 具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。

### GAP-22 導入支援の教材・練習・実演・動画・訓練

要求: 操作に迷ったときの支援と、開始前の練習環境・実演・動画・同席訓練を用意する必要がある。

対象仕様: [SPEC-R88](../catalog/specifications/SPEC-R88.yaml) [SPEC-R89](../catalog/specifications/SPEC-R89.yaml) [SPEC-R90](../catalog/specifications/SPEC-R90.yaml) [SPEC-R91](../catalog/specifications/SPEC-R91.yaml) [SPEC-R92](../catalog/specifications/SPEC-R92.yaml)

分類の根拠: 資料と計画の存在は要求を実施した証拠ではない。YDEで表現不能と再現したわけではないため、未着手・未確定と外部の実施条件を区別して残す。

今回の代替: 原要求を保持し、YDEの確認計画と仕様からの逆引きで実施準備を管理する。原要求を代行する実行モデルはまだない。

実行定義:

残る差異: 対象版の教材・練習環境の提供、実演・動画公開・利用者訓練の実施証跡が未取得。実施者・対象者・開始日・公開先は未確定。

根拠・再現手順: [sources/originals/02-platform-specification.pdf](../sources/originals/02-platform-specification.pdf) [assurance/decisions/DEC-14.yaml](../assurance/decisions/DEC-14.yaml) [assurance/decisions/DEC-55.yaml](../assurance/decisions/DEC-55.yaml)

確認先: 依頼者・導入担当・操作を熟知した管理者

再評価を始める条件: 対象環境・担当・実施日と確認条件を合意し、確認記録が揃ったとき

確認する内容と証跡: REVIEW-88〜92で教材/環境の版、提供日・開始日、対象役割、到達/再生/体験、質問回答と残課題を残す。

次の作業: 具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。

### GAP-23 取り下げ後の再表示と48時間非表示の優先関係

要求: 取り下げた患者情報を全医療機関に再表示する要求と、登録48時間後に非表示とする要求の重なりを判断できない。

対象仕様: [SPEC-R146](../catalog/specifications/SPEC-R146.yaml)

分類の根拠: 別紙1の両行は要求を明記するが、重なる場合の優先関係を明記しない。YDEの機能制約ではなく仕様の判断待ち。

今回の代替: 両方の原文をSPEC-R146とSPEC-R15に保持し、期限未満の再表示と期限境界の判断待ちを確認計画で分ける。既存の状態復帰・申告時刻による代替を維持する。

実行定義:

残る差異: 48時間ちょうど/経過後の取り下げ、再表示後の期限到達、全参照経路での可視範囲の合意と確認は未完了。既存モデルの挙動を原資料の優先規則として採用しない。

根拠・再現手順: [assurance/decisions/DEC-24.yaml](../assurance/decisions/DEC-24.yaml) [sources/originals/03-business-functions.pdf](../sources/originals/03-business-functions.pdf)

確認先: 依頼者・業務/認可/時間制御の設計担当

再評価を始める条件: DEC-24で優先関係と境界の期待値を合意したとき

確認する内容と証跡: 48時間未満/ちょうど/経過後と元確定先/他院、一覧/詳細の組合せで期待値を合意し、実装環境で確認する。

次の作業: DEC-24の候補をレビューし、合意した期待値をREVIEW-146と自動検証へ反映する。

### GAP-24 電話での患者同定と実搬送への引き継ぎ

要求: 共通患者番号を双方で照合し、確定後に実搬送へ引き継ぐ運用を確認する必要がある。

対象仕様: [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

分類の根拠: 未実施の運用と未確定の手順であり、YDEの表現不能を実証したものではない。確定状態の保存を現実の搬送着手や完了と同一視しない。

今回の代替: 番号・確定状態・模擬通知は既存モデルにあり、原図の接点を仕様と未実施の訓練計画へ分解した。実運用の代行モデルはない。

実行定義:

残る差異: 電話での番号照合と実搬送への引き継ぎは未実施。通知遅延や取り下げが重なる場合の担当・確認順・連絡方法はDEC-30で判断待ち。

根拠・再現手順: [sources/originals/04-business-flows.pdf](../sources/originals/04-business-flows.pdf) [assurance/decisions/DEC-29.yaml](../assurance/decisions/DEC-29.yaml) [assurance/decisions/DEC-30.yaml](../assurance/decisions/DEC-30.yaml)

確認先: 依頼者・救急隊/医療機関の業務運用担当

再評価を始める条件: DEC-30の運用手順を合意し、架空事案の訓練を実施するとき

確認する内容と証跡: REVIEW-150で番号の一致/不一致、REVIEW-151で正常・通知遅延・取り下げを含む引き継ぎを確認する。

次の作業: 電話照合と搬送への引き継ぎの担当・確認順・記録を合意し、机上/模擬通話で検証する。

### GAP-25 登録後の訂正・可否回答の参考利用・利用不能時の切替

要求: ガイドの人による業務を、画面表示や通知記録だけで実施済みにしない。

対象仕様: [SPEC-R153](../catalog/specifications/SPEC-R153.yaml) [SPEC-R154](../catalog/specifications/SPEC-R154.yaml) [SPEC-R155](../catalog/specifications/SPEC-R155.yaml)

分類の根拠: 未実施の運用と資料未指定の手順であり、YDEで表現不能と実証したものではない。

今回の代替: 訂正伝達・架電選定・通常手順への切替を仕様と未実施計画へ分離する。業務を代行するモデルはない。

実行定義:

残る差異: 電話での訂正伝達と可否回答の参考利用は未確認。通常の切替手順と復旧時の扱いはDEC-32の合意待ち。

根拠・再現手順: [sources/originals/07-quick-guides.pdf](../sources/originals/07-quick-guides.pdf) [assurance/decisions/DEC-31.yaml](../assurance/decisions/DEC-31.yaml) [assurance/decisions/DEC-32.yaml](../assurance/decisions/DEC-32.yaml)

確認先: 依頼者・救急隊/医療機関の業務運用担当

再評価を始める条件: DEC-32の通常手順を合意し、架空事案による運用の確認を実施するとき

確認する内容と証跡: REVIEW-153で訂正伝達、REVIEW-154で参考情報の利用、REVIEW-155で合意した通常手順への切替を確認する。

次の作業: 運用担当・通常の手順・記録と復旧時の照合を確認し、机上/模擬通話で検証する。


## 要求からの逆引き

1行は差異と仕様の組です。末端仕様がfalseの行は未分解の親仕様であり、適合判定の母数へ加えません。

| 仕様 | 末端仕様 | 要求 | 差異 | 確認先 |
|---|---|---|---|---|
| [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | true | 救急隊と電話で合意した後に受入確定を登録する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | true | 医療機関サイトのホームとナビゲーションから、状態が搬送先調整中の患者一覧を開く。実証参加医療機関は、登録通知がなくても調整中の患者を確認できる。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R11](../catalog/specifications/SPEC-R11.yaml) | true | 確定した医療機関だけが受入確定を取り下げる。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) | true | ナビゲーションから自院が受入確定した患者一覧を開き、受入確定した医療機関が自院である患者を表示する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | true | 医療機関サイトURLからログイン状態では搬送先調整中の患者一覧（ホーム）、ログアウト状態ではログイン画面へ進む。ログイン押下後は二要素認証の完了時にホームへ遷移する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | true | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | true | 医療機関による患者情報の更新は受入確定等の搬送管理の更新として扱い、救急隊が入力した情報を変更しない。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | true | 救急隊はログインを行わずに患者情報登録Webフォームへアクセスできる。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | true | 確定後は確定した医療機関だけが患者情報を参照できる。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) | true | 他の医療機関が受入確定した患者情報への不正な遷移等により参照できない場合、エラーメッセージを画面上に表示する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | true | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R152](../catalog/specifications/SPEC-R152.yaml) | true | 救急隊が登録を完了した患者情報について、登録後の患者入力内容を画面で修正できない。登録前の確認画面からの訂正と区別する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R159](../catalog/specifications/SPEC-R159.yaml) | true | 救急隊側の利用経路では、登録済み患者情報の受入確定を登録できない。医療機関側の受入確定と区別する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | true | 医療機関向けサイトは知識認証と所有物認証でログインする。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) | true | 障害対応等に不可欠な場合を除き、管理者は患者情報を閲覧しない。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R41](../catalog/specifications/SPEC-R41.yaml) | true | 管理者が救急隊通知受信用電話番号を登録する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) | true | 管理者が通知先を参照・更新・削除する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) | true | 管理者が医療機関と電話番号を関連付けて登録する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) | true | 管理者が医療機関通知先を参照・更新・削除する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | true | 管理者が医療機関名・メール・二次医療圏を登録・参照・更新・削除する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) | true | システム管理者が医療機関レコードに紐づけて医療機関ユーザーを登録する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) | true | システム管理者が医療機関ユーザーを参照・更新・削除する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) | true | システム管理者が救急隊・救急車車両番号・QRコード画像を含むレコードを登録する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) | true | システム管理者が救急隊QRレコードを参照・更新・削除する。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R65](../catalog/specifications/SPEC-R65.yaml) | true | 管理者向けサイトはシステム管理者が二要素認証でログインする。 | [GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当 |
| [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | true | 登録・回答更新・確定・取り下げの結果を救急隊へSMS通知する。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | true | 患者登録完了SMSに、患者番号、登録日時、通知先医療機関一覧へのリンク、年齢、性別、主訴・その他既往歴等を含める。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | true | 受入可否回答レコードの登録または更新に伴う救急隊宛SMSに、患者番号、回答した医療機関、受入可否、回答日時を含める。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | true | 受入確定登録時の救急隊宛SMSに、患者番号、受入確定した医療機関、受入確定の登録日時を含める。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) | true | 受入確定取り下げ時の救急隊宛SMSに、患者番号、受入確定を取り下げた医療機関、取り下げ日時を含める。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | true | 患者登録を契機に医療機関の端末へSMSを送信する。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | true | 他院への通知をSMSとサイト内通知で送信し、サイトのヘッダーから参照できる。 | [GAP-02](../assurance/gaps/GAP-02.yaml) | 依頼者・後続設計担当 |
| [SPEC-R100](../catalog/specifications/SPEC-R100.yaml) | true | 登録完了画面に、プラットフォームへ登録した情報と採番された患者番号を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R101](../catalog/specifications/SPEC-R101.yaml) | true | 登録完了画面に、患者登録通知を送信した医療機関の一覧画面へ遷移するリンクを表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R102](../catalog/specifications/SPEC-R102.yaml) | true | 入力時に選んだ二次医療圏に属し、患者登録通知の通知先となる医療機関名を一覧表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R103](../catalog/specifications/SPEC-R103.yaml) | true | 画面遷移図に従い、登録完了画面の「完了」から患者情報入力画面へ戻る。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | true | 搬送先調整中の患者詳細では、患者番号・状態・登録日時・年齢・性別・出動場所・主訴等・意識レベル・バイタル・救急隊・車両番号を表示し、氏名・生年月日は表示しない。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | true | 自院が受入確定した患者の詳細には、調整中の詳細項目に加えて氏名・生年月日を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) | true | 患者詳細の出動場所にGoogleMapのハイパーリンクを設ける。出動場所はGPS由来の目安として扱う。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) | true | 患者詳細に紐づく登録済み画像をサムネイル表示し、押下すると画像拡大表示画面を開く。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R108](../catalog/specifications/SPEC-R108.yaml) | true | 患者に紐づく画像を、同一タブ内でページ遷移して拡大表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | true | 医療機関サイトのホームとナビゲーションから、状態が搬送先調整中の患者一覧を開く。実証参加医療機関は、登録通知がなくても調整中の患者を確認できる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | true | 調整中一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・自院の受入可否回答を表示する。未回答の場合は一覧の回答欄を空欄とする。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R111](../catalog/specifications/SPEC-R111.yaml) | true | 調整中一覧を継続して開いている間、可能な限り最新の状態を表示するため定期的に自動リロードする。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) | true | ナビゲーションから自院が受入確定した患者一覧を開き、受入確定した医療機関が自院である患者を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R113](../catalog/specifications/SPEC-R113.yaml) | true | 自院確定一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) | true | 医療機関サイトのヘッダーから患者番号を入力して検索する。簡易ガイドでは患者番号の末尾の数字による検索を案内する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R115](../catalog/specifications/SPEC-R115.yaml) | true | 検索結果一覧に患者番号・状態・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・搬送先医療機関を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | true | 調整中一覧・自院確定一覧・検索結果一覧の患者番号を押すと、選んだ患者の詳細画面へ遷移する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) | true | 対象患者に紐づく受入可否レコードを一覧表示し、自院の回答と他院の回答をともに参照する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) | true | 患者詳細の「すべて表示」から、その患者の受入可否一覧へ進む。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | true | 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | true | 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | true | 搬送先調整中の患者詳細に「受入可」「受入不可」ボタンを配置する。初回回答と登録済み回答の更新を、対象患者・自院の回答の有無で区別する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | true | 自院の受入可否を登録又は変更したとき、患者詳細の現在の対応状況を「受入可」又は「受入不可」に更新する。同じ回答の再押下では回答レコードを更新しない。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) | true | 調整中の患者詳細の「受入確定」ボタンから、受入確定を登録するか確認する受入確定登録画面を開く。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | true | 受入確定登録画面で「救急隊と電話し受入確定」を押下して確定し、患者詳細の現在の対応状況を「受入確定」に更新する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) | true | 自院が受入確定した患者詳細に「受入確定の取り下げ」ボタンを配置し、取り下げるかを確認する画面を開く。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R126](../catalog/specifications/SPEC-R126.yaml) | true | 受入確定を取り下げた後、現在の対応状況を自院の回答登録状況に合わせて「受入可否未回答」「受入可」「受入不可」に更新する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R127](../catalog/specifications/SPEC-R127.yaml) | true | 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | true | 医療機関サイトURLからログイン状態では搬送先調整中の患者一覧（ホーム）、ログアウト状態ではログイン画面へ進む。ログイン押下後は二要素認証の完了時にホームへ遷移する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R129](../catalog/specifications/SPEC-R129.yaml) | true | ログイン画面の「パスワードをお忘れですか？」からパスワードリセット画面を開く。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R131](../catalog/specifications/SPEC-R131.yaml) | true | 救急隊・医療機関向けに公開するページで、プライバシーポリシーの文言を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R132](../catalog/specifications/SPEC-R132.yaml) | true | 患者情報登録Webフォームのフッターに、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R133](../catalog/specifications/SPEC-R133.yaml) | true | 医療機関向けサイトのログイン画面に、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R134](../catalog/specifications/SPEC-R134.yaml) | true | 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | true | 救急隊はログインを行わずに患者情報登録Webフォームへアクセスできる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | true | 患者情報入力画面のSMS受信用電話番号は入力必須の電話番号型・ハイフンなしとし、別機能に明記されたエラー回避文字列「+」を例外として扱う。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R139](../catalog/specifications/SPEC-R139.yaml) | true | SMS受信用電話番号が通知先マスタにない場合、患者情報入力画面にエラーメッセージを表示する。「+」の入力ではこのエラーを表示しない。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | true | 確定後は確定した医療機関だけが患者情報を参照できる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) | true | 無効な生年月日、無効なEVMの数字3桁、SMS受信用電話番号の未入力がある場合、患者情報入力画面にエラーを表示し、入力内容確認画面へ遷移しない。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) | true | 他の医療機関が受入確定した患者情報への不正な遷移等により参照できない場合、エラーメッセージを画面上に表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) | true | 救急隊がQRコードを読み取り、患者情報登録Webフォームを起動する。ログイン不要の条件、隊・車両のプリセット、QRレコード保守とは確認する経路を分ける。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R149](../catalog/specifications/SPEC-R149.yaml) | true | 最初の画像から10分が経過した場合、ガイドに従いフォームを再起動して患者情報を一から入力し直す。再起動要求の表示と実際の再起動・再入力を分ける。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R156](../catalog/specifications/SPEC-R156.yaml) | true | 医療機関の利用者が患者を見つけられない場合や画面が読込中で遷移しない場合、ページ更新を試せる。ガイドはURL欄の更新操作と下方向へのスワイプを案内する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R157](../catalog/specifications/SPEC-R157.yaml) | true | 患者情報のうち氏名等の取得が困難な任意項目は未入力で登録できる。必須と定めた項目まで一律に省略可能としない。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | true | 2025-02-16の変更後は、生年月日から年齢を算出する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R19](../catalog/specifications/SPEC-R19.yaml) | false | 基本属性・主訴・既往歴・バイタルを入力する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R26](../catalog/specifications/SPEC-R26.yaml) | true | 取り下げの確認画面から操作の意味を識別できる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | true | 他院への通知をSMSとサイト内通知で送信し、サイトのヘッダーから参照できる。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | true | 性別を単一選択として入力する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | true | JCSの単一選択とGCSのEVM入力規則を備える。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) | true | バイタル入力を初期状態で非表示とし、表示とJCS/GCS方式を切り替える。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) | true | 生年月日は和暦・西暦を選択して入力する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | true | QRコードの救急隊・車両を入力画面へ事前設定し編集できなくする。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | true | 参加医療機関の属する二次医療圏から複数を選ぶ。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | true | 写真アプリから、撮影済み画像を1枚または複数枚選んでアップロードする。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | true | 患者情報入力画面からカメラアプリを起動し、その場で撮影した画像をアップロードする。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) | true | アップロードした画像を患者情報入力画面にサムネイル形式で表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | true | アップロードした画像候補から、最終的に患者情報として登録する画像を選択する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | true | 患者情報入力画面の「次へ」で入力内容確認画面へ進み、入力した情報を表示する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R98](../catalog/specifications/SPEC-R98.yaml) | true | 入力内容確認画面の「前へ」で患者情報入力画面へ戻り、入力されていた情報を保持する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R99](../catalog/specifications/SPEC-R99.yaml) | true | 入力内容確認画面の「登録」を押すと登録処理を行い、登録完了画面へ遷移する。 | [GAP-03](../assurance/gaps/GAP-03.yaml) | 依頼者・後続設計担当 |
| [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | true | 医療機関サイトのホームとナビゲーションから、状態が搬送先調整中の患者一覧を開く。実証参加医療機関は、登録通知がなくても調整中の患者を確認できる。 | [GAP-04](../assurance/gaps/GAP-04.yaml) | 依頼者・後続設計担当 |
| [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | true | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [GAP-04](../assurance/gaps/GAP-04.yaml) | 依頼者・後続設計担当 |
| [SPEC-R149](../catalog/specifications/SPEC-R149.yaml) | true | 最初の画像から10分が経過した場合、ガイドに従いフォームを再起動して患者情報を一から入力し直す。再起動要求の表示と実際の再起動・再入力を分ける。 | [GAP-04](../assurance/gaps/GAP-04.yaml) | 依頼者・後続設計担当 |
| [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | true | 登録から48時間経過した事案を医療機関へ非表示にする。 | [GAP-04](../assurance/gaps/GAP-04.yaml) | 依頼者・後続設計担当 |
| [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) | true | 最初の画像のアップロードから10分が経過した後の次へ・登録操作ではフォーム再起動を求める。 | [GAP-04](../assurance/gaps/GAP-04.yaml) | 依頼者・後続設計担当 |
| [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) | true | 画像は最初の画像がアップロードされてから10分間を有効期間とし、10分経過時点で非公開にする。 | [GAP-04](../assurance/gaps/GAP-04.yaml) | 依頼者・後続設計担当 |
| [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) | true | 患者情報入力画面から入力内容確認画面に遷移するときに端末GPSから位置情報を取得し、目安の出動場所として患者情報に記録する。 | [GAP-05](../assurance/gaps/GAP-05.yaml) | 依頼者・後続設計担当 |
| [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | true | 位置情報を自動取得し目安の出動場所を記録する。救急隊の手入力・修正を必要とせず、自動取得の誤差を許容した目安地点として扱う。 | [GAP-05](../assurance/gaps/GAP-05.yaml) | 依頼者・後続設計担当 |
| [SPEC-F-2-1-1-1](../catalog/specifications/SPEC-F-2-1-1-1.yaml) | false | 救急医療情報連携プラットフォーム上に医療機関レコードを保持する医療機関レコードは、以下の情報を保持し、システム管理者が登録する・医療機関名・メールアドレス・二次医療圏医療機関レコードに紐づけて、医療機関ユーザーをシステム管理者が登録する | [GAP-06](../assurance/gaps/GAP-06.yaml) | 依頼者・後続設計担当 |
| [SPEC-F-2-1-2-1](../catalog/specifications/SPEC-F-2-1-2-1.yaml) | false | 医療機関レコードと医療機関ユーザーを、システム管理者が参照・更新・削除する | [GAP-06](../assurance/gaps/GAP-06.yaml) | 依頼者・後続設計担当 |
| [SPEC-F-2-2-1-1](../catalog/specifications/SPEC-F-2-2-1-1.yaml) | false | 救急医療情報連携プラットフォーム上に救急隊QRコードレコードを保持する救急隊QRコードレコードは、以下の情報を保持し、システム管理者が登録する・消防本部/消防署・救急車車両番号・QRコード画像 | [GAP-06](../assurance/gaps/GAP-06.yaml) | 依頼者・後続設計担当 |
| [SPEC-F-2-2-2-1](../catalog/specifications/SPEC-F-2-2-2-1.yaml) | false | 救急隊QRコードレコードを、システム管理者が参照・更新・削除する | [GAP-06](../assurance/gaps/GAP-06.yaml) | 依頼者・後続設計担当 |
| [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | true | QRコードの救急隊・車両を入力画面へ事前設定し編集できなくする。 | [GAP-06](../assurance/gaps/GAP-06.yaml) | 依頼者・後続設計担当 |
| [SPEC-R24](../catalog/specifications/SPEC-R24.yaml) | true | 必要最低限の保管期間を定め、その経過後に遅滞なく削除する。 | [GAP-07](../assurance/gaps/GAP-07.yaml) | 依頼者・後続設計担当 |
| [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | true | 登録時の状態を搬送先調整中にする。 | [GAP-08](../assurance/gaps/GAP-08.yaml) | 依頼者・YDE拡張の判断担当 |
| [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) | true | +以外の受信電話番号は登録済みの救急隊通知先に限定する。 | [GAP-08](../assurance/gaps/GAP-08.yaml) | 依頼者・YDE拡張の判断担当 |
| [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | true | 選択した医療圏に属する医療機関の通知受信用番号を通知先とする。 | [GAP-08](../assurance/gaps/GAP-08.yaml) | 依頼者・YDE拡張の判断担当 |
| [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | true | 患者情報入力画面のSMS受信用電話番号は入力必須の電話番号型・ハイフンなしとし、別機能に明記されたエラー回避文字列「+」を例外として扱う。 | [GAP-09](../assurance/gaps/GAP-09.yaml) | 依頼者・資料照合担当 |
| [SPEC-R140](../catalog/specifications/SPEC-R140.yaml) | true | 無効な生年月日、無効なEVMの数字3桁、SMS受信用電話番号の未入力がある場合、患者情報入力画面にエラーを表示し、入力内容確認画面へ遷移しない。 | [GAP-09](../assurance/gaps/GAP-09.yaml) | 依頼者・資料照合担当 |
| [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) | true | 2025-02-16の変更後は、生年月日から年齢を算出する。 | [GAP-09](../assurance/gaps/GAP-09.yaml) | 依頼者・資料照合担当 |
| [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | true | 性別を単一選択として入力する。 | [GAP-09](../assurance/gaps/GAP-09.yaml) | 依頼者・資料照合担当 |
| [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | true | JCSの単一選択とGCSのEVM入力規則を備える。 | [GAP-09](../assurance/gaps/GAP-09.yaml) | 依頼者・資料照合担当 |
| [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) | true | 管理者が医療機関名・メール・二次医療圏を登録・参照・更新・削除する。 | [GAP-09](../assurance/gaps/GAP-09.yaml) | 依頼者・資料照合担当 |
| [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | true | 救急車車両番号に対応するQRコードを紙媒体で、その車両番号が一致する救急車へ配置する。 | [GAP-10](../assurance/gaps/GAP-10.yaml) | 後続設計担当 |
| [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) | true | 救急隊がQRコードを読み取り、患者情報登録Webフォームを起動する。ログイン不要の条件、隊・車両のプリセット、QRレコード保守とは確認する経路を分ける。 | [GAP-10](../assurance/gaps/GAP-10.yaml) | 後続設計担当 |
| [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | true | QRコードの救急隊・車両を入力画面へ事前設定し編集できなくする。 | [GAP-10](../assurance/gaps/GAP-10.yaml) | 後続設計担当 |
| [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) | true | システム管理者が救急隊・救急車車両番号・QRコード画像を含むレコードを登録する。 | [GAP-10](../assurance/gaps/GAP-10.yaml) | 後続設計担当 |
| [SPEC-R50](../catalog/specifications/SPEC-R50.yaml) | true | システム管理者が救急隊QRレコードを参照・更新・削除する。 | [GAP-10](../assurance/gaps/GAP-10.yaml) | 後続設計担当 |
| [SPEC-R129](../catalog/specifications/SPEC-R129.yaml) | true | ログイン画面の「パスワードをお忘れですか？」からパスワードリセット画面を開く。 | [GAP-11](../assurance/gaps/GAP-11.yaml) | 後続設計担当 |
| [SPEC-R130](../catalog/specifications/SPEC-R130.yaml) | true | パスワードを忘れた医療機関ユーザーが自ら変更する手順に、パスワードリセット用メールの受信と変更後パスワードの入力を含める。 | [GAP-11](../assurance/gaps/GAP-11.yaml) | 後続設計担当 |
| [SPEC-R158](../catalog/specifications/SPEC-R158.yaml) | true | 医療機関ユーザーは、ログイン後にPFを操作しないまま24時間以上経過した場合、二要素認証を含めて再度ログインする。 | [GAP-11](../assurance/gaps/GAP-11.yaml) | 後続設計担当 |
| [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | true | 医療機関向けサイトは知識認証と所有物認証でログインする。 | [GAP-11](../assurance/gaps/GAP-11.yaml) | 後続設計担当 |
| [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) | true | システム管理者が医療機関レコードに紐づけて医療機関ユーザーを登録する。 | [GAP-11](../assurance/gaps/GAP-11.yaml) | 後続設計担当 |
| [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) | true | システム管理者が医療機関ユーザーを参照・更新・削除する。 | [GAP-11](../assurance/gaps/GAP-11.yaml) | 後続設計担当 |
| [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) | true | 救急隊35隊・医療機関8機関の終日利用を想定し、同時アクセス最大43件、1アクセス10操作で操作件数最大430件を目安とする。 | [GAP-12](../assurance/gaps/GAP-12.yaml) | 依頼者・性能試験担当・基盤担当 |
| [SPEC-R53](../catalog/specifications/SPEC-R53.yaml) | true | 患者1件約3MB（画像平均1枚を含む）、約3000件で約9GBを見込む。 | [GAP-12](../assurance/gaps/GAP-12.yaml) | 依頼者・性能試験担当・基盤担当 |
| [SPEC-R54](../catalog/specifications/SPEC-R54.yaml) | true | 構築基盤のNOCとCSIRTによる24時間365日の監視・運用体制を持つ。 | [GAP-13](../assurance/gaps/GAP-13.yaml) | 基盤担当・運用責任者・セキュリティ担当 |
| [SPEC-R55](../catalog/specifications/SPEC-R55.yaml) | true | 第三者による定期的な脆弱性診断を行い、必要に応じて迅速にセキュリティパッチを適用する。 | [GAP-13](../assurance/gaps/GAP-13.yaml) | 基盤担当・運用責任者・セキュリティ担当 |
| [SPEC-R56](../catalog/specifications/SPEC-R56.yaml) | true | 構築基盤のデータ取扱いと統制について、年2回公表されるSOCレポートを利用できる。 | [GAP-13](../assurance/gaps/GAP-13.yaml) | 基盤担当・運用責任者・セキュリティ担当 |
| [SPEC-R57](../catalog/specifications/SPEC-R57.yaml) | true | 利用者の過去6か月間のログイン履歴を保存する。 | [GAP-14](../assurance/gaps/GAP-14.yaml) | 認証基盤担当・端末管理担当・運用責任者 |
| [SPEC-R58](../catalog/specifications/SPEC-R58.yaml) | true | 蓄積したデータについて、登録した利用者と日時を記録する。 | [GAP-14](../assurance/gaps/GAP-14.yaml) | 認証基盤担当・端末管理担当・運用責任者 |
| [SPEC-R59](../catalog/specifications/SPEC-R59.yaml) | true | 設定済みの配布端末で、操作者ID・操作内容・日時等の操作ログを取得・管理する。 | [GAP-14](../assurance/gaps/GAP-14.yaml) | 認証基盤担当・端末管理担当・運用責任者 |
| [SPEC-R60](../catalog/specifications/SPEC-R60.yaml) | true | 登録したデータをストレージ上で暗号化して保存する。 | [GAP-15](../assurance/gaps/GAP-15.yaml) | 基盤担当・セキュリティ担当 |
| [SPEC-R61](../catalog/specifications/SPEC-R61.yaml) | true | 実証時の構築基盤ではTLS1.2・AES256による暗号化通信を使用する。 | [GAP-15](../assurance/gaps/GAP-15.yaml) | 基盤担当・セキュリティ担当 |
| [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) | true | 停止期間と停止中の運用を周知し、利用を無効化して保守・動作確認後に再開する。停止中は画面で告知し、救急隊・医療機関は架電のみの搬送調整へ切り替える。 | [GAP-16](../assurance/gaps/GAP-16.yaml) | 運用責任者・救急隊/医療機関の連絡担当・基盤担当 |
| [SPEC-R63](../catalog/specifications/SPEC-R63.yaml) | true | 障害等でPFによる搬送調整が継続困難な場合、緊急停止して架電のみの業務へ切り替える。 | [GAP-16](../assurance/gaps/GAP-16.yaml) | 運用責任者・救急隊/医療機関の連絡担当・基盤担当 |
| [SPEC-R64](../catalog/specifications/SPEC-R64.yaml) | true | 患者情報を取り扱う政府情報システムとして、政府統一基準群、厚生労働省情報セキュリティポリシー、医療情報システムの安全管理に関するガイドライン、提供事業者における安全管理ガイドラインを準拠対象として扱う。 | [GAP-17](../assurance/gaps/GAP-17.yaml) | 依頼者・情報管理責任者・基準照合担当 |
| [SPEC-R66](../catalog/specifications/SPEC-R66.yaml) | true | 登録データを国内大手IT企業2社の国内データセンターで厳重に保管する。 | [GAP-18](../assurance/gaps/GAP-18.yaml) | 基盤担当・運用責任者・情報管理責任者 |
| [SPEC-R69](../catalog/specifications/SPEC-R69.yaml) | true | 全データを対象にデータセンター内のミラーリングと時間差スナップショット、複数データセンター間のレプリケーションを行う。 | [GAP-18](../assurance/gaps/GAP-18.yaml) | 基盤担当・運用責任者・情報管理責任者 |
| [SPEC-R70](../catalog/specifications/SPEC-R70.yaml) | true | 関東・関西間で完全に複製した冗長構成を持ち、大規模災害時にも可用性を確保する。 | [GAP-18](../assurance/gaps/GAP-18.yaml) | 基盤担当・運用責任者・情報管理責任者 |
| [SPEC-R67](../catalog/specifications/SPEC-R67.yaml) | true | 配布する実証用端末にパスコード必須設定と自動スクリーンロック等の離席対策を施す。 | [GAP-19](../assurance/gaps/GAP-19.yaml) | 端末管理担当・運用責任者 |
| [SPEC-R68](../catalog/specifications/SPEC-R68.yaml) | true | 実証用端末の盗難・紛失時に遠隔でデータを削除できるようにする。 | [GAP-19](../assurance/gaps/GAP-19.yaml) | 端末管理担当・運用責任者 |
| [SPEC-R131](../catalog/specifications/SPEC-R131.yaml) | true | 救急隊・医療機関向けに公開するページで、プライバシーポリシーの文言を表示する。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) | true | 救急隊が患者情報を登録し、救急隊・医療機関の搬送先選定業務と医療機関の受入後業務に利用する。表で性別・年代・画像・主訴等・バイタル・出動場所等は両目的、氏名・生年月日は受入後業務に対応する。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R72](../catalog/specifications/SPEC-R72.yaml) | true | 搬送患者情報の取扱いに注意を払い、不正アクセス、紛失、破壊、改ざん、漏えいを防ぐ適切な管理を行う。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R73](../catalog/specifications/SPEC-R73.yaml) | true | 原則として第三者提供を行わない。管理等の目的達成のため、法令に基づく場合、生命・身体・財産保護に必要で同意取得が困難な場合、国・地方公共団体及びその委託先の業務への協力、個人情報保護法に基づく共同利用、その他社会通念上必要と判断し同意取得が困難な場合、という5例外を原資料どおり区別する。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R74](../catalog/specifications/SPEC-R74.yaml) | true | 開示・訂正等の希望と取扱いの質問を窓口で受け、状況を聞いたうえで合理的な期間・範囲で対応する。本人又は第三者の生命・健康・財産等を害するおそれ、管理者運用への著しい支障、その他法令違反の場合は全部又は一部に応じられないことがある。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R75](../catalog/specifications/SPEC-R75.yaml) | true | 搬送患者情報の取扱いに関する問合せ窓口を公開する。原資料の窓口はモデル事業の委託事業者である。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R76](../catalog/specifications/SPEC-R76.yaml) | true | 患者情報の管理等の目的に反せず、変更の必要性、変更後の内容の相当性、その他の事情に照らして合理的な場合にポリシーを改定する。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R77](../catalog/specifications/SPEC-R77.yaml) | true | ポリシーに重要な変更がある場合、変更の少なくとも1週間前までに、サイトでの公表等の所定の方法で知らせる。 | [GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当 |
| [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) | true | 無駄な情報・デザイン・機能を極力排除し、簡潔で分かりやすい画面とする。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) | true | 十分な視認性のあるフォント及び文字サイズを用いる。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R80](../catalog/specifications/SPEC-R80.yaml) | true | ピンチ操作やブラウザの表示サイズ変更等により、画面・文字の大きさをユーザー自身で変更可能にする。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) | true | 無駄な手順を極力排除し、最小限の操作でユーザーが使用できるようにする。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) | true | 操作の指示・説明・メニュー等では、ユーザーが正確に内容を理解して利用できる用語を使用する。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R83](../catalog/specifications/SPEC-R83.yaml) | true | 各操作の留意点や重要度をユーザーが認識できる文字やボタンの色・サイズを用いる。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R84](../catalog/specifications/SPEC-R84.yaml) | true | ユーザーが操作を間違えないデザインや案内を表示する。原資料の例では受入可否と受入確定の色・配置を分け、押下タイミングを案内する。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R85](../catalog/specifications/SPEC-R85.yaml) | true | 入力形式に問題がある場合、対象項目を容易に見つけられる強調表示を行う。必須項目未入力では該当項目の入力を促す。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R86](../catalog/specifications/SPEC-R86.yaml) | true | 重要な処理を行う前に注意喚起する画面・メッセージを表示する。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | true | エラー時は、ユーザーが容易に問題を解決できるエラーメッセージを表示する。 | [GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当 |
| [SPEC-R88](../catalog/specifications/SPEC-R88.yaml) | true | 操作に迷った際に方法を参照できる簡易ガイドや詳細な操作説明書・マニュアルを用意する。実証では表裏1枚のラミネート加工ガイドを提供した。 | [GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者 |
| [SPEC-R89](../catalog/specifications/SPEC-R89.yaml) | true | 実証開始前にユーザーがプラットフォームの操作を体験するための練習環境を提供する。 | [GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者 |
| [SPEC-R90](../catalog/specifications/SPEC-R90.yaml) | true | 実証開始前に、操作方法を熟知したシステム管理者がデモ操作を実演する。 | [GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者 |
| [SPEC-R91](../catalog/specifications/SPEC-R91.yaml) | true | 実演内容をいつでも参照できるような動画を実証開始前に公開する。 | [GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者 |
| [SPEC-R92](../catalog/specifications/SPEC-R92.yaml) | true | 実証開始前に、操作方法を熟知した管理者が同席し、ユーザーが操作して必要に応じ不明点を解消するトレーニングを開催する。 | [GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者 |
| [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | true | 受入確定を取り下げた患者情報を、すべての医療機関ユーザーに表示する。登録から48時間経過後の非表示要求も保持し、重なった場合の優先関係は判断待ちとする。 | [GAP-23](../assurance/gaps/GAP-23.yaml) | 依頼者・業務/認可/時間制御の設計担当 |
| [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | true | 救急隊と医療機関の間で共通の患者を特定するために患者番号を使用する。採番・画面表示と、電話で双方が同じ患者を特定する業務を区別する。 | [GAP-24](../assurance/gaps/GAP-24.yaml) | 依頼者・救急隊/医療機関の業務運用担当 |
| [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | true | 受入確定次第、即座に搬送に進む業務上の引き継ぎを行う。システム上の確定・通知・確認と実際の搬送着手を区別する。 | [GAP-24](../assurance/gaps/GAP-24.yaml) | 依頼者・救急隊/医療機関の業務運用担当 |
| [SPEC-R153](../catalog/specifications/SPEC-R153.yaml) | true | 登録後に訂正が必要となった場合、救急隊は医療機関へ電話で訂正内容を伝える。システム上の登録内容の変更と電話での伝達を区別する。 | [GAP-25](../assurance/gaps/GAP-25.yaml) | 依頼者・救急隊/医療機関の業務運用担当 |
| [SPEC-R154](../catalog/specifications/SPEC-R154.yaml) | true | 救急隊は医療機関の自主回答を架電先選定の参考として用いる。受入可なら積極的に架電し、受入不可なら架電の優先度を下げる。回答だけで搬送先を確定しない。 | [GAP-25](../assurance/gaps/GAP-25.yaml) | 依頼者・救急隊/医療機関の業務運用担当 |
| [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) | true | システムにアクセスできない、端末が故障した等でシステムを用いた搬送調整ができない場合、救急隊と医療機関は通常の方法へ切り替えて搬送調整を行う。 | [GAP-25](../assurance/gaps/GAP-25.yaml) | 依頼者・救急隊/医療機関の業務運用担当 |
