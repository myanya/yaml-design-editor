# 仕様書案と全資料の取り込み点検

[照合記録](../assurance/decisions/DEC-40.yaml)・[取り込み監査](../planning/work-packages/WP-20-06.yaml)・[外部基準の版候補](external-baselines.md)

仕様書案のPDF全18ページを章・表・図注に分け、対応する受入条件と判定を下表から辿れるようにしました。表紙と目次には印刷ページがなく、本文はPDFの3ページから始まります。抜粋は空白・折り返しを整え、離れた語句を「／」で区切っています。表3-1の番号は業務のL3番号です。別紙1の機能IDと区別しています。

- 図3-2の「通知なしでも確認」は[一覧の受入条件](../catalog/specifications/SPEC-R109.yaml)と[未実施の確認計画](../assurance/reviews/REVIEW-109.yaml)に反映しました。認証・確定先・公開期限の制限は維持します。
- 3(3)の出動場所は[自動取得の受入条件](../catalog/specifications/SPEC-R17.yaml)に反映しました。手入力や手修正は不要で、精度の数値は未指定です。
- 年代・消防本部/消防署の原表記と変更後の扱いは[基準版の判断](../assurance/decisions/DEC-01.yaml)を参照してください。図表に再掲された仕様を重複して評価しません。

出動場所と通知先外の閲覧については、[実行した範囲と残る差異](execution-review.md)を確認できます。

## 判断待ちと確認先

提案段階の判断を案件全体から抽出します。確認者は根拠を参照し、採否と理由を判断記録に残します。

### [DEC-03](../assurance/decisions/DEC-03.yaml) YDE単体で電話による受入合意を確認できるか。

確定操作で電話確認済みの申告を必須とする。通話の成立・当事者の本人性は検証範囲外。

フローは電話後の受入確定を明記する。申告項目の名称・記録方法は実験用の追加である。

確認先　依頼者（基準版レビュー）
### [DEC-04](../assurance/decisions/DEC-04.yaml) 機能一覧の取り下げ処理の説明に「受入確定」ボタンとある。

モデル操作名は「受入確定を取り下げる」とし、原画面の正確な文言は要確認にする。

遷移先は搬送先調整中・搬送先空白と明確で、操作名から誤って確定しないよう区別する。

確認先　依頼者（基準版レビュー）
### [DEC-05](../assurance/decisions/DEC-05.yaml) 年齢の基準時点・閏日、性別・JCSの選択肢、GCSのEVM各桁はどう定めるか。

年齢は入力した登録日時の日付で暫定算出し、誕生月日前は年差から1を引く。閏日生まれの非閏年は3月1日に加算する実験条件。性別・JCSは仮の文字列、GCSは3桁文字列にとどめる。

DEC-08で仕様一覧の本文・備考とガイドの画面を照合した。年齢への変更、性別・JCSの単一選択、GCSのEVM数字3桁は確認できるが、基準時点・閏日・全選択肢・EVM各桁の許容範囲は保存資料から確定できない。暫定条件を法令上の年齢や臨床上の判定規則として認定しない。

確認先　依頼者・資料照合担当
### [DEC-06](../assurance/decisions/DEC-06.yaml) YDE内で運用マスタと削除時の参照をどう管理するか。

PF-01の配列へ各マスタを保有し、YAML操作で登録・更新・削除する。参照中の医療機関・医療圏の削除を拒否する。通知先は番号を送信時の記録へ写す。

原資料の医療機関と通知受信用番号は別レコード。集約文書、採番、二次医療圏の保守操作、参照中の削除拒否は実験用の設計であり、原資料の追加要求として扱わない。

確認先　依頼者・後続設計担当
### [DEC-24](../assurance/decisions/DEC-24.yaml) 別紙1の1-3-3-2は全医療機関への再表示、1-2-5-10は登録48時間後の非表示を求める。両者が重なった場合の表示をどう判定するか。

候補Aは48時間未満だけ再表示し、期限到達後は非表示を維持する。候補Bは取り下げ後の再表示を例外として扱い、例外期間・再停止条件を別途定める。どちらも未採用で、合意までSPEC-R146を保留とする。

原文に期限の延長・リセットや優先順位の指定がない。現モデルの申告時刻ビューがどちらの結果を返しても、それだけで原資料の規則を確定しない。48時間未満の再表示、期限ちょうど/経過後の取り下げ、再表示後の期限到達を分けて確認する。

確認先　依頼者・業務/認可/時間制御の設計担当
### [DEC-27](../assurance/decisions/DEC-27.yaml) L3説明の「患者番号等」の「等」は、患者番号以外のどの検索項目を指すか。

患者番号全体/末尾と検索結果は既存SPEC-R114/115へ対応する。追加検索項目の有無は未採用。番号だけが対象なのか、他の項目を含めるのかを業務担当に確認し、必要な仕様を分解する。

L3説明は「患者番号等」、同じ行の機能概要は患者番号による検索と結果項目を記す。結果に表示する項目を検索入力へ自動転用しない。氏名検索や一覧の全列検索を補わず、BC-P03-R06を一部対応・解釈待ちとする。

確認先　Codex（照合記録）。依頼者・業務/画面/接続の設計担当（未指定条件の判断）。
### [DEC-28](../assurance/decisions/DEC-28.yaml) 一から入力し直すというガイドの要件を前提に、再起動の発火方法、QR由来値・旧画像・旧時刻をどう扱うか。

患者入力を一からやり直すことを基準とする。ガイドの再起動されるという記載とL3の再起動する業務、要求画面との関係を確認する。QR由来の設定と患者が入力した値を分け、旧画像の利用可否・失効と再登録の時刻条件を合意する。入力値を保持する案を原仕様同等の選択肢にせず、変更提案なら明示して別途判断する。

ガイドPDF1の注意枠は、最初の画像から10分後にフォームが再起動され一から入力し直すと明記する。この既知条件を反映したが、自動再起動か利用者の再操作か、QR由来値、旧画像・旧時刻の扱いまでは確定していない。SPEC-R149は保留・未実行を維持する。

確認先　Codex（照合記録）。依頼者・業務/画面/接続の設計担当（未指定条件の判断）。
### [DEC-30](../assurance/decisions/DEC-30.yaml) 確定登録・通知の確認・実搬送への引き継ぎを誰がどの順で確認し、通知遅延や搬送着手と取り下げが重なった場合にどう連絡・再調整するか。

図の「受入確定次第 即座に搬送に進む」と取り下げ後の架電再開を保持する。業務運用担当が確認順・連絡手段・責任者を合意してから架空事案で訓練する。SMS受信を必須の開始条件にする案や一定秒数の目標、搬送開始済みのときの処置はいずれも未採用。

図には確定から搬送への直接経路、確定確認の経路、取り下げ確認から架電へ戻る経路がある。通信遅延時や実搬送開始後の具体的な連絡・判断手順は記されていない。状態の差し戻しだけで現実の搬送まで巻き戻す規則を補わない。

確認先　依頼者・救急隊/医療機関の業務運用担当
### [DEC-32](../assurance/decisions/DEC-32.yaml) ガイドが求める通常の方法への切替について、両役割の担当・手順・記録と復旧時の照合をどう定めるか。

現行の通常手順を業務運用担当に確認し、アクセス不能・端末故障の切替と、途中で登録/回答/確定を行っていた場合の記録・復旧時の照合を合意する。詳細が決まるまでSPEC-R155を保留し、無条件の自動再送・重複登録・実搬送制御を追加しない。

ガイドは救急隊・医療機関の双方に切替を求めるが、通常の方法の具体手順や復旧処理は示さない。エラー表示のSPEC-R87、手動更新のSPEC-R156、実搬送の接点DEC-30とは確認範囲を分ける。

確認先　依頼者・救急隊/医療機関の業務運用担当・システム運用担当
### [DEC-34](../assurance/decisions/DEC-34.yaml) PFの無操作24時間を数える有効操作、判定契機、複数タブ/端末のセッション共有範囲と時計精度をどう定めるか。

24時間以上の無操作後に二要素を含む再ログインが必要という既知条件を維持する。閲覧・書込・自動更新・バックグラウンド通信のどれが時間を更新するか、試験時計・境界のアクセス拒否と表示、タブ/端末間の扱いを認証担当と合意する。

報告書48ページは時間と再認証を明記するが、個別の活動判定やセッション実装は指定しない。24時間未満の無条件なアクセス許可、全端末共通の猶予、自動ロック24時間を推定しない。将来の認証案は採用していない。

確認先　依頼者・医療機関の運用担当・認証/セッション設計担当
### [DEC-41](../assurance/decisions/DEC-41.yaml) どの時点から何日間、どの記録を残し、誰が削除完了を確認するか。

DEC-02に従い、医療機関への48時間後の非表示と削除期限を分ける。期限の値は保留する。

別紙6は必要最低限の期間と経過後の削除を求めるが、期間・起算点・複製の扱いを特定できない。

確認先　情報管理責任者・基盤担当
### [DEC-42](../assurance/decisions/DEC-42.yaml) 43同時利用と430操作をどの時間幅・操作構成で、何をもって合格とするか。

原資料の規模を試験入力の候補とする。430件を毎秒の要求に変換しない。

操作構成・計測時間・応答時間・許容失敗率を特定できない。

確認先　性能試験担当・業務設計担当
### [DEC-43](../assurance/decisions/DEC-43.yaml) 約9GBの試算に対し何を測り、どの程度の余裕を確保するか。

約3000件、画像平均1枚を含む1件約3MBを原試算として保持する。必要な配備容量は未決とする。

保持期間、画像分布、索引・複製・ログの算入、余裕率を特定できない。

確認先　基盤担当・性能試験担当
### [DEC-44](../assurance/decisions/DEC-44.yaml) 厚生労働省情報セキュリティポリシーの基準日版とラボの適用範囲を公開資料から特定できるか。

DEC-49で2025-02-16時点の公開版を基準にした。政府統一基準群・医療機関等・提供事業者はDEC-50〜52で確定。STD-02は確認待ちのまま残す。

原仕様はポリシー名だけを列挙。公開された本件の調達審査記録と別案件の開示例では本件の適用版・範囲を確定できない。

確認先　依頼者・調達担当・情報管理責任者・契約担当
### [DEC-45](../assurance/decisions/DEC-45.yaml) 原則と5例外ごとに誰がどの根拠で提供の可否と範囲を決めるか。

条件別に承認者・確認資料・提供範囲・記録を区別する。例外の記載だけで操作を許可しない。

原資料から個別案件の判断手順や証跡を確定できない。

確認先　情報管理責任者・運用担当
### [DEC-46](../assurance/decisions/DEC-46.yaml) 本人確認、回答期間と全部・一部に応じない判断の手順をどう定めるか。

受付から回答までの記録を残し、全対応・一部対応・不応答の各経路を分ける。

原資料の合理的な期間・範囲から日数、本人確認手段、判断者は特定できない。

確認先　相談窓口・情報管理責任者
### [DEC-47](../assurance/decisions/DEC-47.yaml) どの担当が必要性・相当性と利用目的との整合を評価し、適用日を確定するか。

改定の判断と重要な変更の告知を別に管理する。告知日数から改定の判断規則を推定しない。

改定の観点はあるが、決裁担当と判断の記録方法が未指定。

確認先　情報管理責任者・運用担当
### [DEC-56](../assurance/decisions/DEC-56.yaml) どこからどこまでを一つの課題とし、表示・操作・用語の迷いをどう判断するか。

登録、回答、電話合意後の確定を分ける。操作回数に加え、不要な反復と業務上必要な確認を記録する。

役割や課題の区切りにより手順数と用語の受け止め方が変わる。

確認先　救急隊・医療機関の代表利用者と業務設計担当
### [DEC-57](../assurance/decisions/DEC-57.yaml) どの端末と表示条件で、識別・拡大・強調の効果を確かめるか。

標準表示と利用者が選んだ拡大表示で同じ課題を試す。重要な情報や操作に到達できたか記録する。

端末、倍率、利用者群や強調すべき箇所が固定されていない。

確認先　代表利用者と画面設計担当
### [DEC-58](../assurance/decisions/DEC-58.yaml) どの状態でどの案内が必要か。誤操作、入力不備、画面遷移の失敗から復帰できるか。

確定前の案内、処理の拒否、修正後の再開、代替手段の選択を別に観察する。

操作が制約で拒否された事実から、誤りに気付くか、修正方法が伝わるかは判断できない。

確認先　医療機関・救急隊の代表利用者と画面設計担当
### [DEC-59](../assurance/decisions/DEC-59.yaml) 対象版と整合する教材・環境をいつどこで利用できるか。

版と利用開始日を明記し、説明を探す課題と架空データによる練習を行う。

紙面の提供実績やラボの存在からは、対象者に必要な時期に利用できたか分からない。

確認先　導入担当と役割別の利用者代表
### [DEC-60](../assurance/decisions/DEC-60.yaml) 開始前の実演、動画公開、本人による同席訓練を何で確認するか。

実施日、教材の版、対象者の役割と利用開始日を照合する。実演、再生確認、本人操作の結果を個別に残す。

原事業の実績や管理者の実演だけでは、対象版の動画への到達と本人の訓練を証明できない。

確認先　導入担当・操作を熟知した管理者と対象利用者

## 仕様書案の照合

| 項目 | PDF / 紙面 | 章・表・図 | 処置 | 出典の抜粋 | 対応と留意点 |
|---|---|---|---|---|---|
| [DA-P01-01](../catalog/draft-audit/DA-P01-01.yaml) 資料の名称と版 | 1 / 記載なし | 表紙 | 文脈・索引 | [構築したプラットフォームの仕様書案／令和７年３月](../catalog/fragments/FR-DRAFT-P01-01.yaml) | 厚生労働省 医政局 地域医療計画課の事業。作成者はデロイト トーマツ コンサルティング合同会社。案の発行月と公開日を区別する。 |
| [DA-P02-01](../catalog/draft-audit/DA-P02-01.yaml) 章と別紙の索引 | 2 / 記載なし | 目次・仕様書別紙 | 文脈・索引 | [本仕様書の位置づけ／業務仕様／機能仕様／非機能仕様](../catalog/fragments/FR-DRAFT-P02-01.yaml) | 本文の印刷1〜16ページと別紙1〜6（機能一覧・フロー・構成とER・遷移・ガイド・ポリシー）を区別する。 |
| [DA-P03-01](../catalog/draft-audit/DA-P03-01.yaml) 対象とした事業期間 | 3 / 1 | 1 本仕様書の位置づけ | 文脈・索引 | [令和6年8月から令和7年3月にかけて実施](../catalog/fragments/FR-DRAFT-P03-01.yaml) | PFの仕様を対象とし、事業概要・結果・効果・課題は報告書へ。事業の期間と実証運用期間を区別する。 |
| [DA-P03-02](../catalog/draft-audit/DA-P03-02.yaml) 搬送調整の利用者 | 3 / 1 | 2 本文・(1) 冒頭 | 文脈・索引 | [「救急隊」と「医療機関」／この二者を本事業におけるPFの利用者と定義する](../catalog/fragments/FR-DRAFT-P03-02.yaml) | 詳細は別紙1・2。運用管理者は図3-1の管理経路として別に扱う。 |
| [DA-P03-03](../catalog/draft-audit/DA-P03-03.yaml) 救急隊の操作環境 | 3 / 1 | 2(1) 救急隊 | 対応あり | [緊急性の高い救急出動現場／携帯性に優れたスマートフォン](../catalog/fragments/FR-DRAFT-P03-03.yaml) | 初期治療と搬送は実業務。操作に不慣れな人も想定し、現場での入力手順・視認性を確認する。 [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) |
| [DA-P03-04](../catalog/draft-audit/DA-P03-04.yaml) 医療機関の操作環境 | 3 / 1 | 2(1) 医療機関 | 対応あり | [情報の一覧表示が容易で持ち運びも可能なタブレット](../catalog/fragments/FR-DRAFT-P03-04.yaml) | 患者の状態と院内状況を踏まえた受入判断は医療機関が行う。習熟度の異なる利用者を想定する。 [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) |
| [DA-P04-01](../catalog/draft-audit/DA-P04-01.yaml) 基本業務の三段階 | 4 / 2 | 2(2) 冒頭 | 文脈・索引 | [①患者情報登録／②搬送先調整／③搬送](../catalog/fragments/FR-DRAFT-P04-01.yaml) | 別紙2の更新・取り下げを含む各経路と照合。業務の段階とシステムの状態値を区別する。 |
| [DA-P04-02](../catalog/draft-audit/DA-P04-02.yaml) QR読取と初期表示 | 4 / 2 | 2(2) 手順① 前段 | 対応あり | [QRコードをスマートフォンで読み取り／ログイン無しで起動する](../catalog/fragments/FR-DRAFT-P04-02.yaml) | 車両のQRから救急隊情報を設定し、認証を求めず登録を開始する。 [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) |
| [DA-P04-03](../catalog/draft-audit/DA-P04-03.yaml) 患者・画像・医療圏 | 4 / 2 | 2(2) 手順① 後段 | 対応あり | [氏名、生年月日、主訴等／必要に応じて写真／照会先の医療圏を選択する](../catalog/fragments/FR-DRAFT-P04-03.yaml) | 傷病部位・事故現場・心電図モニター・救急搬送票等は例示。画像登録と通知先の選択を分ける。 [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R157](../catalog/specifications/SPEC-R157.yaml) |
| [DA-P04-04](../catalog/draft-audit/DA-P04-04.yaml) 電話照会と患者情報の確認 | 4 / 2 | 2(2) 手順② 基本経路 | 対応あり | [収容依頼の電話照会／対象患者の受入を判断する](../catalog/fragments/FR-DRAFT-P04-04.yaml) | 医療機関がサイトで患者情報を確認し判断する。YDEの電話確認済み申告では通話を証明できない。 [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) [DEC-03](../assurance/decisions/DEC-03.yaml) |
| [DA-P04-05](../catalog/draft-audit/DA-P04-05.yaml) 自主回答の位置づけ | 4 / 2 | 2(2) 手順② 他ユースケース・なお書き | 対応あり | [自主的に患者の受入可否を医療機関向けWebサイト上で回答する／参考情報として活用する](../catalog/fragments/FR-DRAFT-P04-05.yaml) | 全患者への回答は求めない。回答は架電先選定の参考。電話による照会が基本。 [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R154](../catalog/specifications/SPEC-R154.yaml) |
| [DA-P04-06](../catalog/draft-audit/DA-P04-06.yaml) 実搬送と確定登録 | 4 / 2 | 2(2) 手順③ | 対応あり | [患者を搬送する／対象患者の受入確定を登録する](../catalog/fragments/FR-DRAFT-P04-06.yaml) | 本文の記載順のみで搬送開始の操作や厳密な順序を補わない。別紙2との引き継ぎ条件を確認する。 [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) [DEC-30](../assurance/decisions/DEC-30.yaml) |
| [DA-P05-01](../catalog/draft-audit/DA-P05-01.yaml) 構築基盤と採用理由 | 5 / 3 | 3(1) 第1・2段落 | 実証時の記録 | [Salesforce／スクラッチ開発を極力排除／プロトタイプ](../catalog/fragments/FR-DRAFT-P05-01.yaml) | 全国展開への拡張性・標準機能・試作と意見反映、政府機関での利用実績は当時の選定理由。将来の生成基盤を指定しない。 |
| [DA-P05-02](../catalog/draft-audit/DA-P05-02.yaml) ISMAPの注記 | 5 / 3 | 3(1) ※1 | 文脈・索引 | [政府情報システムのためのセキュリティ評価制度／ISMAP](../catalog/fragments/FR-DRAFT-P05-02.yaml) | 当時の制度説明と採用理由。表4-3の前に列挙された4文書とは別に保持し、現時点の登録状況を推定しない。 |
| [DA-P05-03](../catalog/draft-audit/DA-P05-03.yaml) 入口別の認証 | 5 / 3 | 図3-1 上部・左右の入口 | 対応あり | [ゲストユーザー／アカウント無し／ログイン無し／二要素認証ログイン](../catalog/fragments/FR-DRAFT-P05-03.yaml) | 別紙3と照合。救急隊登録、医療機関参照、管理者向けサイトの認証条件を個別に扱う。 [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R65](../catalog/specifications/SPEC-R65.yaml) |
| [DA-P05-04](../catalog/draft-audit/DA-P05-04.yaml) 患者レコードの更新境界 | 5 / 3 | 図3-1 中央・更新の注記 | 対応あり | [更新は「受入確定」時のレコードのステータス変更を指し、救急隊が入力した情報の変更は行わない](../catalog/fragments/FR-DRAFT-P05-04.yaml) | 可否の参照・登録・更新とは別。別紙1・2に記載の取り下げを消さず、医療機関側の患者入力変更を認めない。 [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) |
| [DA-P05-05](../catalog/draft-audit/DA-P05-05.yaml) 外部サービス・関係の省略 | 5 / 3 | 図3-1 ※1・※2・下端 | 対応あり | [Google Maps Platform／KDDI Message Cast for Salesforce／可読性のため最小限の内容を記載](../catalog/fragments/FR-DRAFT-P05-05.yaml) | 位置・SMSの処理線は3(3)へ、論理関係の詳細は別紙3へ。例示行数や省略された列を制約にしない。 [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) |
| [DA-P06-01](../catalog/draft-audit/DA-P06-01.yaml) 機能概要の番号体系 | 6 / 4 | 3(2)(ア) 表3-1 前文 | 文脈・索引 | [「No.」列の採番は、「仕様書別紙1 業務仕様・機能仕様一覧」の業務(L3) IDに準拠する](../catalog/fragments/FR-DRAFT-P06-01.yaml) | 概要表の業務番号と別紙1の機能IDは粒度が違う。概要にない更新・取り下げや管理機能は別紙側で管理する。 |
| [DA-P06-02](../catalog/draft-audit/DA-P06-02.yaml) Webフォーム起動 | 6 / 4 | 表3-1 1-1-1 救急隊 | 対応あり | [患者情報登録Webフォームにログイン無しでアクセスする](../catalog/fragments/FR-DRAFT-P06-02.yaml) | 登録用の入口に限定する。 [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) |
| [DA-P06-03](../catalog/draft-audit/DA-P06-03.yaml) 患者属性と複数画像 | 6 / 4 | 表3-1 1-1-2 入力欄 前半 | 対応あり | [氏名／性別／生年月日／主訴・その他既往歴／画像（※複数登録可）／バイタルサイン](../catalog/fragments/FR-DRAFT-P06-03.yaml) | 入力・選択・保持を別紙1の詳細条件と照合する。複数登録と容量試算の平均1枚を区別する。 [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) |
| [DA-P06-04](../catalog/draft-audit/DA-P06-04.yaml) 隊・車両・通知先 | 6 / 4 | 表3-1 1-1-2 入力欄 後半 | 対応あり | [消防本部/消防署（※QRコードからプリセット）／救急車車両番号／SMS通知受信用の電話番号／通知先の二次医療圏](../catalog/fragments/FR-DRAFT-P06-04.yaml) | 両項目のQRプリセットと変更前の原語を保存。番号照合・例外入力・複数圏選択は別紙1で具体化する。 [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) |
| [DA-P06-05](../catalog/draft-audit/DA-P06-05.yaml) 一意な採番と初期状態 | 6 / 4 | 表3-1 1-1-2 登録処理 | 対応あり | [「患者番号」をPF上で自動的に採番する／「搬送先調整中」に設定する](../catalog/fragments/FR-DRAFT-P06-05.yaml) | 患者番号と基盤内部のIDを区別する。 [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) |
| [DA-P06-06](../catalog/draft-audit/DA-P06-06.yaml) 救急隊への登録完了通知 | 6 / 4 | 表3-1 1-1-3- 患者登録完了確認 | 対応あり | [患者情報の登録完了を知らせる通知をSMSで送信する](../catalog/fragments/FR-DRAFT-P06-06.yaml) | 原表の末尾ハイフンを保持。救急隊の入力番号への送信と別紙1の例外を照合する。 [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) |
| [DA-P06-07](../catalog/draft-audit/DA-P06-07.yaml) 電話をかける・受ける | 6 / 4 | 表3-1 1-2-1・1-2-2 | システム外 | [架電／受電／PFのシステム処理を含まない業務のため、機能なし](../catalog/fragments/FR-DRAFT-P06-07.yaml) | 救急隊と医療機関の実業務。サイトの登録結果を通話実績にしない。 |
| [DA-P06-08](../catalog/draft-audit/DA-P06-08.yaml) 患者の新規登録通知 | 6 / 4 | 表3-1 1-2-3 医療機関 | 対応あり | [各医療機関が予め指定するSMS通知受信用の電話番号](../catalog/fragments/FR-DRAFT-P06-08.yaml) | 通知対象の圏に属する医療機関の事前登録番号へ送る。 [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) |
| [DA-P06-09](../catalog/draft-audit/DA-P06-09.yaml) 医療機関向けサイト起動 | 6 / 4 | 表3-1 1-2-4 医療機関 | 対応あり | [二要素認証のログインを経たことでアクセスする](../catalog/fragments/FR-DRAFT-P06-09.yaml) | 認証済みと未認証の入口を別紙4に照合する。 [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) |
| [DA-P07-01](../catalog/draft-audit/DA-P07-01.yaml) 患者一覧の7項目 | 7 / 5 | 表3-1 1-2-5 一覧 | 対応あり | [患者番号／登録日時／年代／性別／主訴・その他既往歴等／消防本部/消防署／自院の受入可否回答](../catalog/fragments/FR-DRAFT-P07-01.yaml) | 調整中の一覧に対応。自院確定一覧・検索結果の列は別紙1の定義に従い一括適用しない。 [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) |
| [DA-P07-02](../catalog/draft-audit/DA-P07-02.yaml) 患者詳細と確定時の追加項目 | 7 / 5 | 表3-1 1-2-5 詳細 | 対応あり | [患者番号／ステータス／登録日時／氏名（※受入確定時のみ表示）／生年月日（※受入確定時のみ表示）／年代／性別／出動場所／主訴・その他既往歴等／バイタルサイン／消防本部/消防署／救急車車両番号](../catalog/fragments/FR-DRAFT-P07-02.yaml) | 調整中は氏名と生年月日を表示せず、自院確定後に追加する。表示列と認可は別に確認する。 [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) |
| [DA-P07-03](../catalog/draft-audit/DA-P07-03.yaml) 患者別の画像・回答 | 7 / 5 | 表3-1 1-2-5 詳細末尾 | 対応あり | [患者に紐づく画像一覧／患者に紐づく受入可否回答一覧](../catalog/fragments/FR-DRAFT-P07-03.yaml) | 画像期限と紐づく回答の一覧を別に扱う。 [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) |
| [DA-P07-04](../catalog/draft-audit/DA-P07-04.yaml) 受入可能登録 | 7 / 5 | 表3-1 1-2-6 | 対応あり | [「受入可」ボタン／“受入可”の受入可否レコードを登録する](../catalog/fragments/FR-DRAFT-P07-04.yaml) | 調整中の患者に可の回答を関連付ける。搬送先確定とは別。 [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) |
| [DA-P07-05](../catalog/draft-audit/DA-P07-05.yaml) 受入不可登録 | 7 / 5 | 表3-1 1-2-7 | 対応あり | [「受入不可」ボタン／“受入不可”の受入可否レコードを登録する](../catalog/fragments/FR-DRAFT-P07-05.yaml) | 調整中の患者に不可の回答を関連付ける。 [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) |
| [DA-P08-01](../catalog/draft-audit/DA-P08-01.yaml) 救急隊への回答通知 | 8 / 6 | 表3-1 1-2-8 | 対応あり | [受入可否の回答を知らせる通知をSMSで送信する](../catalog/fragments/FR-DRAFT-P08-01.yaml) | 救急隊の入力番号への回答通知。通知省略条件と同一回答の扱いは別紙1を併読する。 [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) |
| [DA-P08-02](../catalog/draft-audit/DA-P08-02.yaml) 確定時の更新 | 8 / 6 | 表3-1 1-3-1 状態・搬送先 | 対応あり | [「搬送先確定」に更新する／受入確定を登録した医療機関を設定する](../catalog/fragments/FR-DRAFT-P08-02.yaml) | 電話合意とサイト上の確定登録を区別し、状態と搬送先を同時に確認する。 [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) |
| [DA-P08-03](../catalog/draft-audit/DA-P08-03.yaml) 確定後の他院非表示 | 8 / 6 | 表3-1 1-3-1 可視範囲 | 対応あり | [受入確定を登録した医療機関のみに表示し、他医療機関には非表示とする](../catalog/fragments/FR-DRAFT-P08-03.yaml) | 他院の直接参照とエラーも確認。取り下げ後の再表示と48時間の関係は別途判断する。 [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [DEC-24](../assurance/decisions/DEC-24.yaml) |
| [DA-P08-04](../catalog/draft-audit/DA-P08-04.yaml) 救急隊への確定通知 | 8 / 6 | 表3-1 1-3-2 | 対応あり | [受入確定の登録を知らせる通知をSMSで送信する](../catalog/fragments/FR-DRAFT-P08-04.yaml) | 入力した番号を使用する。可否回答と確定の通知を区別する。 [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) |
| [DA-P09-01](../catalog/draft-audit/DA-P09-01.yaml) スマートフォンの画面設計 | 9 / 7 | 3(2)(イ) 前文・救急隊 | 対応あり | [仕様書別紙4 画面遷移図／マニュアル等を参照しなくても直感的に操作が可能](../catalog/fragments/FR-DRAFT-P09-01.yaml) | スマートフォンでの操作と見やすさを表4-1で確認する。画像は一部を省略した例示。 [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) |
| [DA-P09-02](../catalog/draft-audit/DA-P09-02.yaml) 入力項目と省略部分 | 9 / 7 | 図3-2 左・右の入力例 | 対応あり | [生年月日（和暦/西暦）／画像候補をアップロードする／画像を追加するには①を再実行／消防本部/消防署／救急車車両番号／SMS受信用の実証端末電話番号／次へ](../catalog/fragments/FR-DRAFT-P09-02.yaml) | 画像追加の反復、QR由来の表示、必須印と次への遷移を照合。性別の初期表示を全選択肢と解釈しない。 [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) [DEC-05](../assurance/decisions/DEC-05.yaml) |
| [DA-P09-03](../catalog/draft-audit/DA-P09-03.yaml) 通知がなくても患者情報を確認 | 9 / 7 | 図3-2 右下「搬送情報」注記 | 対応あり | [選択地域の実証参加医療機関に患者登録を予め通知します／実証参加医療機関は通知なしでも本システムから患者情報を確認できます](../catalog/fragments/FR-DRAFT-P09-03.yaml) | 通知先の選定と調整中の閲覧対象を分ける。認証済みの参加機関で比較し、他院確定後・公開期限後の非表示を優先する。 [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) |
| [DA-P10-01](../catalog/draft-audit/DA-P10-01.yaml) タブレットの一覧と検索 | 10 / 8 | 3(2)(イ) 医療機関・図3-3 | 対応あり | [搬送先調整中の患者一覧／自院が受入確定した患者一覧／患者番号を検索](../catalog/fragments/FR-DRAFT-P10-01.yaml) | 一覧の自院回答の空欄・受入可と年代・消防本部/消防署の例を別紙1と照合。表示例の行数は上限でない。 [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) [DEC-27](../assurance/decisions/DEC-27.yaml) |
| [DA-P11-01](../catalog/draft-audit/DA-P11-01.yaml) 調整中の患者詳細例 | 11 / 9 | 図3-4 左側 | 対応あり | [搬送先調整中／出動場所／患者情報／救急隊情報](../catalog/fragments/FR-DRAFT-P11-01.yaml) | 地図へのリンク・意識レベル・バイタル・所属・車両を表示。氏名と生年月日の条件は表3-1と照合する。 [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) |
| [DA-P11-02](../catalog/draft-audit/DA-P11-02.yaml) 可否・確定と画像・回答の表示例 | 11 / 9 | 図3-4 右側 | 対応あり | [受入可否未回答／受入可／受入不可／受入確定／画像（3）／受入可否（1）／すべて表示](../catalog/fragments/FR-DRAFT-P11-02.yaml) | 現在の対応状況と回答一覧の主体を分け、架電前の回答・電話確認後の確定を区別する。例の画像3枚・回答1件を上限にしない。 [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) |
| [DA-P12-01](../catalog/draft-audit/DA-P12-01.yaml) 実証時のSMS製品 | 12 / 10 | 3(3) 冒頭・SMSの導入 | 実証時の記録 | [KDDI Message Cast for Salesforce／AppExchange](../catalog/fragments/FR-DRAFT-P12-01.yaml) | KDDI・Supership提供の製品を連携した記録。開発の容易さ、ISO27001・通信暗号化・約60自治体での導入は当時の評価理由。現在の契約や認証状態を推定しない。 |
| [DA-P12-02](../catalog/draft-audit/DA-P12-02.yaml) SMSの契機と概要の本文項目 | 12 / 10 | 3(3) SMSの契機・本文 | 対応あり | [患者情報レコードの登録や受入可否レコードの登録等をトリガー／患者番号・年代・性別・主訴等](../catalog/fragments/FR-DRAFT-P12-02.yaml) | 概要の項目例を全イベントに共通化しない。別紙1の登録・回答・確定・取り下げごとの本文と宛先を照合する。 [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) [DEC-01](../assurance/decisions/DEC-01.yaml) |
| [DA-P12-03](../catalog/draft-audit/DA-P12-03.yaml) 位置の取得と住所変換 | 12 / 10 | 3(3) Google Maps Platform | 対応あり | [JavaScript／緯度経度情報を取得／Geocoding API／テキストの住所情報に変換](../catalog/fragments/FR-DRAFT-P12-03.yaml) | 端末GPSの位置取得（別紙1では確認への遷移時）と登録処理内の住所変換を分ける。製品名は実証時の方式。 [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) |
| [DA-P12-04](../catalog/draft-audit/DA-P12-04.yaml) 出動場所の精度と手入力 | 12 / 10 | 3(3) Google Maps Platform 末尾 | 対応あり | [手入力・修正することは不要／自動取得による誤差を許容した目安地点](../catalog/fragments/FR-DRAFT-P12-04.yaml) | 目安の住所で登録まで進めることを確認する。手修正不要を全ての修正の禁止に読み替えず、許容距離や失敗時処理を補わない。 [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) |
| [DA-P13-01](../catalog/draft-audit/DA-P13-01.yaml) 画面構成の3条件 | 13 / 11 | 4(1) 冒頭・表4-1 No.1 | 対応あり | [簡潔で分かりやすい画面／十分な視認性／ピンチイン・ピンチアウト](../catalog/fragments/FR-DRAFT-P13-01.yaml) | 情報を絞った画面、文字の視認性、ブラウザ等での拡大縮小を利用者が確認する。 [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) [SPEC-R80](../catalog/specifications/SPEC-R80.yaml) |
| [DA-P13-02](../catalog/draft-audit/DA-P13-02.yaml) 操作・指示の3条件 | 13 / 11 | 表4-1 No.2 | 対応あり | [最小限の操作／用語の使用／文字やボタンの色・サイズ](../catalog/fragments/FR-DRAFT-P13-02.yaml) | 手順数、意味の伝達、重要度の認識を区別する。 [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) [SPEC-R83](../catalog/specifications/SPEC-R83.yaml) |
| [DA-P13-03](../catalog/draft-audit/DA-P13-03.yaml) 誤操作・入力誤りへの対応 | 13 / 11 | 表4-1 No.3 前半 | 対応あり | [「受入可」「受入不可」と「受入確定」／強調表示](../catalog/fragments/FR-DRAFT-P13-03.yaml) | 色・配置・タイミングの案内と、未入力欄を特定する表示が例示されている。 [SPEC-R84](../catalog/specifications/SPEC-R84.yaml) [SPEC-R85](../catalog/specifications/SPEC-R85.yaml) |
| [DA-P13-04](../catalog/draft-audit/DA-P13-04.yaml) 処理前の注意と問題解決 | 13 / 11 | 表4-1 No.3 後半 | 対応あり | [重要な処理を行う前に注意喚起／エラーメッセージの表示](../catalog/fragments/FR-DRAFT-P13-04.yaml) | 事前確認と処理後のエラー説明を別々に確認する。 [SPEC-R86](../catalog/specifications/SPEC-R86.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) |
| [DA-P13-05](../catalog/draft-audit/DA-P13-05.yaml) ガイドと実証前の練習 | 13 / 11 | 4(1) 本文・表4-1 No.4 | 対応あり | [表裏1枚紙のラミネート加工した簡易ガイド／練習環境の提供](../catalog/fragments/FR-DRAFT-P13-05.yaml) | 簡易ガイド・説明書の参照と事前の練習環境を照合。No.4は次ページへ続く。 [SPEC-R88](../catalog/specifications/SPEC-R88.yaml) [SPEC-R89](../catalog/specifications/SPEC-R89.yaml) |
| [DA-P14-01](../catalog/draft-audit/DA-P14-01.yaml) 実演・動画・同席訓練 | 14 / 12 | 表4-1 No.4 続き | 対応あり | [デモ操作の実演／動画の公開／トレーニングの開催](../catalog/fragments/FR-DRAFT-P14-01.yaml) | 熟知した管理者による実演、随時参照可能な動画、管理者同席で利用者が操作し不明点を解消する訓練。前ページと同じ分類。 [SPEC-R90](../catalog/specifications/SPEC-R90.yaml) [SPEC-R91](../catalog/specifications/SPEC-R91.yaml) [SPEC-R92](../catalog/specifications/SPEC-R92.yaml) |
| [DA-P15-01](../catalog/draft-audit/DA-P15-01.yaml) 救急隊の想定負荷 | 15 / 13 | 4(2)(ア) 表4-2 No.1・脚注 | 対応あり | [救急隊／35隊／最大同時PF利用者数：35名／約175名](../catalog/fragments/FR-DRAFT-P15-01.yaml) | 1隊に端末1台、隊員5名と仮定。約175名は利用し得る担当者の試算。報告書の参加実績29隊や同時利用者数と区別する。 [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) |
| [DA-P15-02](../catalog/draft-audit/DA-P15-02.yaml) 医療機関の想定負荷 | 15 / 13 | 表4-2 No.2・脚注 | 対応あり | [医療機関／8機関／最大同時PF利用者数：8名／約80名](../catalog/fragments/FR-DRAFT-P15-02.yaml) | 1機関に端末1台、医師・看護師計10名が利用する想定。終日利用と同時利用人数を分ける。 [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) |
| [DA-P15-03](../catalog/draft-audit/DA-P15-03.yaml) 容量の試算 | 15 / 13 | 4(2)(イ) データ量・脚注 | 対応あり | [約9GB／約3MB／約3,000件](../catalog/fragments/FR-DRAFT-P15-03.yaml) | テキストと平均画像1枚で患者1件約3MB。2025年2月3日9時〜28日23時59分の想定搬送件数。実績や上限に置き換えない。 [SPEC-R53](../catalog/specifications/SPEC-R53.yaml) |
| [DA-P15-04](../catalog/draft-audit/DA-P15-04.yaml) 同時アクセスと操作数の目安 | 15 / 13 | 4(2)(ウ) 処理件数・脚注 | 対応あり | [同時アクセス数は、最大43件／操作件数は、最大430件](../catalog/fragments/FR-DRAFT-P15-04.yaml) | 35名と8名が同時に各10操作。時間幅・応答性能の保証値は示されていない。 [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) |
| [DA-P16-01](../catalog/draft-audit/DA-P16-01.yaml) 準拠対象と版の確認 | 16 / 14 | 4(3) 冒頭 4文書 | 対応あり | [政府機関等のサイバーセキュリティ対策のための統一基準群／厚生労働省情報セキュリティポリシー／医療情報システムの安全管理に関するガイドライン／医療情報を取り扱う情報システム・サービスの提供事業者における安全管理ガイドライン](../catalog/fragments/FR-DRAFT-P16-01.yaml) | 実証時と後続環境の版・適用範囲は外部基準台帳へ。取得した候補を採用済みにしない。 [SPEC-R64](../catalog/specifications/SPEC-R64.yaml) [DEC-15](../assurance/decisions/DEC-15.yaml) |
| [DA-P16-02](../catalog/draft-audit/DA-P16-02.yaml) 監視・診断・修正 | 16 / 14 | 表4-3 No.1 侵害対策 | 対応あり | [ネットワークオペレーションセンターとCSIRT／第三者からの脆弱性診断／セキュリティパッチ](../catalog/fragments/FR-DRAFT-P16-02.yaml) | 24時間365日の体制、定期診断、必要時の迅速な適用を別々に確認する。 [SPEC-R54](../catalog/specifications/SPEC-R54.yaml) [SPEC-R55](../catalog/specifications/SPEC-R55.yaml) |
| [DA-P16-03](../catalog/draft-audit/DA-P16-03.yaml) 統制環境に関する監査 | 16 / 14 | 表4-3 No.1 監査 | 対応あり | [SOC／年二回公表される](../catalog/fragments/FR-DRAFT-P16-03.yaml) | 取得・保管・処理・転送、IT全般の統制、顧客データの可用性・機密保持・セキュリティの範囲を確認する。 [SPEC-R56](../catalog/specifications/SPEC-R56.yaml) |
| [DA-P16-04](../catalog/draft-audit/DA-P16-04.yaml) 3種類の記録 | 16 / 14 | 表4-3 No.2 不正監視・追跡 | 対応あり | [過去6カ月間のログイン履歴／どのユーザーがいつ登録したか／操作者ID、操作内容、操作日時](../catalog/fragments/FR-DRAFT-P16-04.yaml) | ログイン履歴、データ登録記録、端末操作ログを区別する。6か月を他の保管期間へ転用しない。 [SPEC-R57](../catalog/specifications/SPEC-R57.yaml) [SPEC-R58](../catalog/specifications/SPEC-R58.yaml) [SPEC-R59](../catalog/specifications/SPEC-R59.yaml) |
| [DA-P16-05](../catalog/draft-audit/DA-P16-05.yaml) 参照時の認証と制御 | 16 / 14 | 表4-3 No.3 アクセス・利用制限 | 対応あり | [知識認証と端末による所有認証／権限ごとにアクセスできるデータが制御される](../catalog/fragments/FR-DRAFT-P16-05.yaml) | 登録用のゲスト経路と参照の認証を区別。実行例の画面絞り込みだけでアクセス制御を満たさない。 [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) [SPEC-R65](../catalog/specifications/SPEC-R65.yaml) [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) |
| [DA-P16-06](../catalog/draft-audit/DA-P16-06.yaml) 保存と通信の暗号化 | 16 / 14 | 表4-3 No.4 データ保護 | 対応あり | [ストレージ上で暗号化／TLS1.2 AES256](../catalog/fragments/FR-DRAFT-P16-06.yaml) | 実証時の方式を記録し、将来の採用構成・設定証跡と区別する。 [SPEC-R60](../catalog/specifications/SPEC-R60.yaml) [SPEC-R61](../catalog/specifications/SPEC-R61.yaml) |
| [DA-P17-01](../catalog/draft-audit/DA-P17-01.yaml) 保管場所と端末管理 | 17 / 15 | 表4-3 No.5 物理対策 | 対応あり | [国内大手IT企業二社の国内データセンター／パスコード必須設定や自動スクリーンロック／遠隔でのデータ削除](../catalog/fragments/FR-DRAFT-P17-01.yaml) | 国内保管、離席対策、盗難・紛失時の遠隔削除を区別する。 [SPEC-R66](../catalog/specifications/SPEC-R66.yaml) [SPEC-R67](../catalog/specifications/SPEC-R67.yaml) [SPEC-R68](../catalog/specifications/SPEC-R68.yaml) |
| [DA-P17-02](../catalog/draft-audit/DA-P17-02.yaml) データ保全と地域冗長化 | 17 / 15 | 表4-3 No.6 障害対策（事業継続対応） | 対応あり | [ミラーリング及び時間差スナップショット／レプリケーション／関東・関西間で完全に複製された冗長構成](../catalog/fragments/FR-DRAFT-P17-02.yaml) | センター内、複数センター間、広域災害時の対策を別に確認する。 [SPEC-R69](../catalog/specifications/SPEC-R69.yaml) [SPEC-R70](../catalog/specifications/SPEC-R70.yaml) |
| [DA-P17-03](../catalog/draft-audit/DA-P17-03.yaml) 個人情報の登録と受入後利用 | 17 / 15 | 4(3) 表下段 個人情報 | 対応あり | [患者の氏名・生年月日／搬送先として決定した医療機関のユーザーのみに付与する](../catalog/fragments/FR-DRAFT-P17-03.yaml) | 別紙6の項目別利用目的と照合。救急隊が登録し、受入後の業務で利用する。 [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) |
| [DA-P17-04](../catalog/draft-audit/DA-P17-04.yaml) 管理者の例外参照 | 17 / 15 | 4(3) 最終文 | 対応あり | [システム管理者についても／システム不具合対応等のために必要不可欠な場合を除く](../catalog/fragments/FR-DRAFT-P17-04.yaml) | 通常は患者の個人情報を参照不可。例外の承認者・範囲・記録を別に確認する。 [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) |
| [DA-P18-01](../catalog/draft-audit/DA-P18-01.yaml) 製品の定期停止 | 18 / 16 | 4(4) 冒頭 | 実証時の記録 | [年3回の大規模バージョンアップ／1回あたり最大5分間のサービス中断](../catalog/fragments/FR-DRAFT-P18-01.yaml) | 実証時の製品特性。24時間365日の搬送業務を踏まえ、PF停止期間と停止中の運用を計画・周知する根拠。 |
| [DA-P18-02](../catalog/draft-audit/DA-P18-02.yaml) 実証中の計画停止枠 | 18 / 16 | 4(4) Spring '25 | 実証時の記録 | [令和7年2月16日2時00分／令和7年2月16日1時00分から令和7年2月16日4時00分まで](../catalog/fragments/FR-DRAFT-P18-02.yaml) | 製品更新に加え仕様変更を含む3時間の計画枠。実測停止時間や将来のサービス保証とは区別する。 |
| [DA-P18-03](../catalog/draft-audit/DA-P18-03.yaml) 事前周知と認知 | 18 / 16 | 図4-1 計画停止前・システム管理者と参加者 | 対応あり | [PF画面・メール等で5日前までを予定／計画停止期間・運用方法の認知](../catalog/fragments/FR-DRAFT-P18-03.yaml) | 管理者が周知し参加者が認知する。5日前は実証時の予定であり、後続運用の期限は別に定める。 [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) |
| [DA-P18-04](../catalog/draft-audit/DA-P18-04.yaml) 停止中の管理者処理 | 18 / 16 | 図4-1 計画停止中 上段 | 対応あり | [PF使用の無効化／システムメンテナンスの完了確認、及び仕様変更／PFの動作確認](../catalog/fragments/FR-DRAFT-P18-04.yaml) | 利用を止め、保守・変更と動作確認を経てから有効化する。 [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) |
| [DA-P18-05](../catalog/draft-audit/DA-P18-05.yaml) 参加者の切替と再開 | 18 / 16 | 図4-1 計画停止中 下段・PF稼働再開 | 対応あり | [架電のみによる搬送調整業務の実施／計画停止中である旨を知らせる画面／PF使用の有効化](../catalog/fragments/FR-DRAFT-P18-05.yaml) | 停止中画面を表示し、救急隊・医療機関は電話だけで調整。有効化後にPFを使う業務を再開する。 [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) |
| [DA-P18-06](../catalog/draft-audit/DA-P18-06.yaml) 緊急停止と代替手順 | 18 / 16 | 4(4) 末段 障害・不具合 | 対応あり | [PFの緊急停止を講じ／架電のみの搬送調整業務に切り替える](../catalog/fragments/FR-DRAFT-P18-06.yaml) | サーバーダウンを含め継続困難な場合の方針。復旧後の照合や再開承認の条件は判断待ち。 [SPEC-R63](../catalog/specifications/SPEC-R63.yaml) [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) [DEC-32](../assurance/decisions/DEC-32.yaml) |
| [DA-P18-07](../catalog/draft-audit/DA-P18-07.yaml) 緊急停止の発生実績 | 18 / 16 | 4(4) 最終文 | 実証時の記録 | [本事業の実証においてPFの緊急停止は発生しなかった](../catalog/fragments/FR-DRAFT-P18-07.yaml) | 発生なしという事業記録。緊急停止時の訓練完了や切替の充足根拠に使わない。 |

## 受入条件と判定

1行は照合項目と仕様の組です。複数の箇所で同じ仕様が現れます。個別の評価と実行証跡は評価IDから確認できます。

| 項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
| DA-P06-05 | [SPEC-R01](../catalog/specifications/SPEC-R01.yaml) | 既存PA-000001の後の登録がPA-000002となり、既存事案を上書きしない。 | [AS-R01](../assurance/assessments/AS-R01.yaml) | 充足 | true |
| DA-P06-05 | [SPEC-R02](../catalog/specifications/SPEC-R02.yaml) | 登録した事案の状態がcoordinatingとなる。 | [AS-R02](../assurance/assessments/AS-R02.yaml) | 充足 | true |
| DA-P04-05 | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| DA-P05-04 | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| DA-P07-04 | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| DA-P07-05 | [SPEC-R04](../catalog/specifications/SPEC-R04.yaml) | 病院ごとに回答が保持され、同一患者・病院の二重作成は拒否される。 | [AS-R04](../assurance/assessments/AS-R04.yaml) | 充足 | true |
| DA-P05-04 | [SPEC-R05](../catalog/specifications/SPEC-R05.yaml) | 回答値と回答日時が更新される。 | [AS-R05](../assurance/assessments/AS-R05.yaml) | 充足 | true |
| DA-P08-01 | [SPEC-R06](../catalog/specifications/SPEC-R06.yaml) | 同じ回答で変更セット・新しい通知を作らず、ファイルの内容・回答日時が変わらない。 | [AS-R06](../assurance/assessments/AS-R06.yaml) | 充足 | true |
| DA-P04-04 | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| DA-P04-06 | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| DA-P08-02 | [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) | 電話確認の申告がfalseなら拒否し、trueなら確定できる。通話自体は別の確認を要する。 | [AS-R07](../assurance/assessments/AS-R07.yaml) | 部分充足 | true |
| DA-P04-05 | [SPEC-R08](../catalog/specifications/SPEC-R08.yaml) | 回答のないPA-000001を電話合意の申告後に確定できる。 | [AS-R08](../assurance/assessments/AS-R08.yaml) | 充足 | true |
| DA-P04-06 | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| DA-P05-04 | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| DA-P08-02 | [SPEC-R09](../catalog/specifications/SPEC-R09.yaml) | 状態がconfirmed、搬送先が申告した病院となり、さらに別病院で確定できない。 | [AS-R09](../assurance/assessments/AS-R09.yaml) | 充足 | true |
| DA-P05-04 | [SPEC-R10](../catalog/specifications/SPEC-R10.yaml) | coordinatingに戻りdestinationが無くなり、回答更新と他院での再確定が可能になる。 | [AS-R10](../assurance/assessments/AS-R10.yaml) | 充足 | true |
| DA-P04-04 | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| DA-P07-02 | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| DA-P11-01 | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| DA-P17-03 | [SPEC-R104](../catalog/specifications/SPEC-R104.yaml) | 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。 | [AS-R104](../assurance/assessments/AS-R104.yaml) | 未充足 | false |
| DA-P07-02 | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。 | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | false |
| DA-P11-01 | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。 | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | false |
| DA-P17-03 | [SPEC-R105](../catalog/specifications/SPEC-R105.yaml) | 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。 | [AS-R105](../assurance/assessments/AS-R105.yaml) | 未充足 | false |
| DA-P11-01 | [SPEC-R106](../catalog/specifications/SPEC-R106.yaml) | 調整中・自院確定後の詳細から該当地点へ遷移することを架空座標で確認する。位置情報の自動取得はSPEC-R17で別評価する。 | [AS-R106](../assurance/assessments/AS-R106.yaml) | 未充足 | false |
| DA-P07-03 | [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) | 登録済み画像とサムネイルが対応し、選んだ画像の拡大画面へ進むことを確認する。入力中の画像候補表示SPEC-R95と画像公開期限SPEC-R51を区別する。 | [AS-R107](../assurance/assessments/AS-R107.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R107](../catalog/specifications/SPEC-R107.yaml) | 登録済み画像とサムネイルが対応し、選んだ画像の拡大画面へ進むことを確認する。入力中の画像候補表示SPEC-R95と画像公開期限SPEC-R51を区別する。 | [AS-R107](../assurance/assessments/AS-R107.yaml) | 未充足 | false |
| DA-P03-04 | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 調整中・自院確定・他院確定を用意し、対象条件とホーム/メニューからの入口を確認する。認証済みで閲覧条件を満たす参加医療機関を通知先・通知先外に分け、公開期間内の同じ調整中患者を双方から確認する。確定後は他院からの参照を拒否し、公開期限後は一覧に出さない。 | [AS-R109](../assurance/assessments/AS-R109.yaml) | 部分充足 | true |
| DA-P07-01 | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 調整中・自院確定・他院確定を用意し、対象条件とホーム/メニューからの入口を確認する。認証済みで閲覧条件を満たす参加医療機関を通知先・通知先外に分け、公開期間内の同じ調整中患者を双方から確認する。確定後は他院からの参照を拒否し、公開期限後は一覧に出さない。 | [AS-R109](../assurance/assessments/AS-R109.yaml) | 部分充足 | true |
| DA-P09-03 | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 調整中・自院確定・他院確定を用意し、対象条件とホーム/メニューからの入口を確認する。認証済みで閲覧条件を満たす参加医療機関を通知先・通知先外に分け、公開期間内の同じ調整中患者を双方から確認する。確定後は他院からの参照を拒否し、公開期限後は一覧に出さない。 | [AS-R109](../assurance/assessments/AS-R109.yaml) | 部分充足 | true |
| DA-P10-01 | [SPEC-R109](../catalog/specifications/SPEC-R109.yaml) | 調整中・自院確定・他院確定を用意し、対象条件とホーム/メニューからの入口を確認する。認証済みで閲覧条件を満たす参加医療機関を通知先・通知先外に分け、公開期間内の同じ調整中患者を双方から確認する。確定後は他院からの参照を拒否し、公開期限後は一覧に出さない。 | [AS-R109](../assurance/assessments/AS-R109.yaml) | 部分充足 | true |
| DA-P07-01 | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 二つの医療機関で回答を変え、自院の回答だけが受入可/受入不可として表示され、未回答時は空欄であることを確認する。 | [AS-R110](../assurance/assessments/AS-R110.yaml) | 未充足 | false |
| DA-P10-01 | [SPEC-R110](../catalog/specifications/SPEC-R110.yaml) | 二つの医療機関で回答を変え、自院の回答だけが受入可/受入不可として表示され、未回答時は空欄であることを確認する。 | [AS-R110](../assurance/assessments/AS-R110.yaml) | 未充足 | false |
| DA-P10-01 | [SPEC-R112](../catalog/specifications/SPEC-R112.yaml) | 自院・他院の確定患者と調整中患者を用意し、対象条件と入口を確認する。認証済みの所属医療機関を基準にし、任意の病院ID指定を認可と扱わない。 | [AS-R112](../assurance/assessments/AS-R112.yaml) | 部分充足 | true |
| DA-P10-01 | [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) | 番号全体と末尾数字で対象患者を検索できるか確認する。最小桁数・空入力・ゼロ件・並び順は記載がなく、勝手に完全一致だけへ限定しない。 | [AS-R114](../assurance/assessments/AS-R114.yaml) | 未充足 | false |
| DA-P10-01 | [SPEC-R116](../catalog/specifications/SPEC-R116.yaml) | 三つの入口で別の患者を選び、遷移後の患者番号・状態・表示条件が選択した患者と一致することを確認する。 | [AS-R116](../assurance/assessments/AS-R116.yaml) | 未充足 | false |
| DA-P07-03 | [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) | 二患者・二医療機関の回答を用意し、選択患者の自院・他院の回答が表示され、別患者の回答は混在しないことを確認する。 | [AS-R117](../assurance/assessments/AS-R117.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R117](../catalog/specifications/SPEC-R117.yaml) | 二患者・二医療機関の回答を用意し、選択患者の自院・他院の回答が表示され、別患者の回答は混在しないことを確認する。 | [AS-R117](../assurance/assessments/AS-R117.yaml) | 未充足 | false |
| DA-P07-03 | [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) | 一覧へ移っても選択患者が引き継がれることを確認する。×やブラウザバックによる戻りの共通注記を併せて確認する。 | [AS-R118](../assurance/assessments/AS-R118.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R118](../catalog/specifications/SPEC-R118.yaml) | 一覧へ移っても選択患者が引き継がれることを確認する。×やブラウザバックによる戻りの共通注記を併せて確認する。 | [AS-R118](../assurance/assessments/AS-R118.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R119](../catalog/specifications/SPEC-R119.yaml) | 患者と閲覧医療機関を切り替え、回答・回答変更・確定・取り下げ後の表示を確認する。明記された文言はSPEC-R122/R124/R126へ対応づける。通信中・失敗時・競合時を含む全状態の表示優先順は未確定のまま管理する。 | [AS-R119](../assurance/assessments/AS-R119.yaml) | 未充足 | false |
| DA-P06-06 | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | 登録・回答・確定・取り下げの操作で模擬通知記録を作らない。 | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | true |
| DA-P08-01 | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | 登録・回答・確定・取り下げの操作で模擬通知記録を作らない。 | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | true |
| DA-P08-04 | [SPEC-R12](../catalog/specifications/SPEC-R12.yaml) | 登録・回答・確定・取り下げの操作で模擬通知記録を作らない。 | [AS-R12](../assurance/assessments/AS-R12.yaml) | 充足 | true |
| DA-P11-02 | [SPEC-R120](../catalog/specifications/SPEC-R120.yaml) | 自院の未回答・未確定条件で文言を確認する。他院が回答済みでも自院の回答と取り違えず、一覧の未回答時の空欄とは分ける。 | [AS-R120](../assurance/assessments/AS-R120.yaml) | 未充足 | false |
| DA-P07-04 | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 未回答・受入可・受入不可の各条件で両ボタンを確認する。既存の初回回答と回答更新の操作へ対応づけるが、汎用メニューがあるだけで専用ボタンの実現としない。 | [AS-R121](../assurance/assessments/AS-R121.yaml) | 未充足 | false |
| DA-P07-05 | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 未回答・受入可・受入不可の各条件で両ボタンを確認する。既存の初回回答と回答更新の操作へ対応づけるが、汎用メニューがあるだけで専用ボタンの実現としない。 | [AS-R121](../assurance/assessments/AS-R121.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R121](../catalog/specifications/SPEC-R121.yaml) | 未回答・受入可・受入不可の各条件で両ボタンを確認する。既存の初回回答と回答更新の操作へ対応づけるが、汎用メニューがあるだけで専用ボタンの実現としない。 | [AS-R121](../assurance/assessments/AS-R121.yaml) | 未充足 | false |
| DA-P07-04 | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | 初回の可/不可、可から不可、不可から可、同じ回答の再押下で、選択患者・自院の回答と表示を照合する。データの無変更はSPEC-R06、画面への反映は本仕様で区別する。 | [AS-R122](../assurance/assessments/AS-R122.yaml) | 未充足 | false |
| DA-P07-05 | [SPEC-R122](../catalog/specifications/SPEC-R122.yaml) | 初回の可/不可、可から不可、不可から可、同じ回答の再押下で、選択患者・自院の回答と表示を照合する。データの無変更はSPEC-R06、画面への反映は本仕様で区別する。 | [AS-R122](../assurance/assessments/AS-R122.yaml) | 未充足 | false |
| DA-P08-02 | [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) | 同じ患者・自院の文脈で確認画面へ進み、画面を開く段階と電話確認後の実行段階を区別する。開いただけで確定を実行しないことを確認する。 | [AS-R123](../assurance/assessments/AS-R123.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R123](../catalog/specifications/SPEC-R123.yaml) | 同じ患者・自院の文脈で確認画面へ進み、画面を開く段階と電話確認後の実行段階を区別する。開いただけで確定を実行しないことを確認する。 | [AS-R123](../assurance/assessments/AS-R123.yaml) | 未充足 | false |
| DA-P08-02 | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | 電話での合意と申告を区別して確認し、実行ボタンの原文・患者・自院・確定後の表示を確認する。状態と搬送先の保存はSPEC-R07/R09で扱い、実行後の画面遷移先は未指定として残す。 | [AS-R124](../assurance/assessments/AS-R124.yaml) | 未充足 | false |
| DA-P11-02 | [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) | 電話での合意と申告を区別して確認し、実行ボタンの原文・患者・自院・確定後の表示を確認する。状態と搬送先の保存はSPEC-R07/R09で扱い、実行後の画面遷移先は未指定として残す。 | [AS-R124](../assurance/assessments/AS-R124.yaml) | 未充足 | false |
| DA-P06-09 | [SPEC-R128](../catalog/specifications/SPEC-R128.yaml) | ログイン状態とログアウト状態の両入口、両要素完了後のホーム遷移を確認する。片方の入力だけでは完了と扱わない。認証の実体はSPEC-R21で別に評価する。 | [AS-R128](../assurance/assessments/AS-R128.yaml) | 未充足 | false |
| DA-P04-05 | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| DA-P05-05 | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| DA-P06-06 | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| DA-P08-01 | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| DA-P08-04 | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| DA-P12-02 | [SPEC-R13](../catalog/specifications/SPEC-R13.yaml) | 適切な宛先と内容で送信され、端末で受信する。 | [AS-R13](../assurance/assessments/AS-R13.yaml) | 部分充足 | true |
| DA-P05-04 | [SPEC-R135](../catalog/specifications/SPEC-R135.yaml) | 医療機関の権限で患者入力の氏名・生年月日・主訴・救急隊情報等を変更できないことを、画面・直接参照・API等の経路で確認する。確定・取り下げによる搬送状態/搬送先の変更と区別する。 | [AS-R135](../assurance/assessments/AS-R135.yaml) | 未充足 | false |
| DA-P04-02 | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | 認証セッションを持たない試験端末から登録フォームを開き、医療機関向けログインやアカウント作成を要求されず患者情報の入力を開始できることを確認する。患者一覧・詳細の閲覧権限や医療機関向け入口とは別に確認する。 | [AS-R136](../assurance/assessments/AS-R136.yaml) | 未充足 | false |
| DA-P05-03 | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | 認証セッションを持たない試験端末から登録フォームを開き、医療機関向けログインやアカウント作成を要求されず患者情報の入力を開始できることを確認する。患者一覧・詳細の閲覧権限や医療機関向け入口とは別に確認する。 | [AS-R136](../assurance/assessments/AS-R136.yaml) | 未充足 | false |
| DA-P06-02 | [SPEC-R136](../catalog/specifications/SPEC-R136.yaml) | 認証セッションを持たない試験端末から登録フォームを開き、医療機関向けログインやアカウント作成を要求されず患者情報の入力を開始できることを確認する。患者一覧・詳細の閲覧権限や医療機関向け入口とは別に確認する。 | [AS-R136](../assurance/assessments/AS-R136.yaml) | 未充足 | false |
| DA-P04-02 | [SPEC-R137](../catalog/specifications/SPEC-R137.yaml) | 試験用の紙媒体QRを読み取り、プリセットされる車両番号・QR台帳の車両番号・配置先の試験車両番号が一致することを確認する。別車両用の紙を配置した例を不一致として識別する。 | [AS-R137](../assurance/assessments/AS-R137.yaml) | 未充足 | false |
| DA-P06-04 | [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | 未入力を有効な入力として確定させず、通常の電話番号をハイフンなしで扱うことを確認する。ハイフン付き値がそのまま正規値として確定されないことと、「+」はマスタ照合エラーを出さず救急隊へのSMSを省略することを別々に確認する。 | [AS-R138](../assurance/assessments/AS-R138.yaml) | 未充足 | false |
| DA-P09-02 | [SPEC-R138](../catalog/specifications/SPEC-R138.yaml) | 未入力を有効な入力として確定させず、通常の電話番号をハイフンなしで扱うことを確認する。ハイフン付き値がそのまま正規値として確定されないことと、「+」はマスタ照合エラーを出さず救急隊へのSMSを省略することを別々に確認する。 | [AS-R138](../assurance/assessments/AS-R138.yaml) | 未充足 | false |
| DA-P07-02 | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 他院の画面・直接参照・APIからアクセスできず、不正アクセス時にエラーを返す。 | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | true |
| DA-P08-03 | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 他院の画面・直接参照・APIからアクセスできず、不正アクセス時にエラーを返す。 | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | true |
| DA-P09-03 | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 他院の画面・直接参照・APIからアクセスできず、不正アクセス時にエラーを返す。 | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | true |
| DA-P16-05 | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 他院の画面・直接参照・APIからアクセスできず、不正アクセス時にエラーを返す。 | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | true |
| DA-P17-03 | [SPEC-R14](../catalog/specifications/SPEC-R14.yaml) | 他院の画面・直接参照・APIからアクセスできず、不正アクセス時にエラーを返す。 | [AS-R14](../assurance/assessments/AS-R14.yaml) | 部分充足 | true |
| DA-P12-03 | [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) | 位置取得を許可した試験端末で入力から確認へ進み、その遷移に対応する取得結果が確認対象の患者情報へ渡され、登録後の出動場所へ記録されることを確認する。手入力した座標や登録後に取得した座標で代用しない。 | [AS-R141](../assurance/assessments/AS-R141.yaml) | 未充足 | false |
| DA-P12-04 | [SPEC-R141](../catalog/specifications/SPEC-R141.yaml) | 位置取得を許可した試験端末で入力から確認へ進み、その遷移に対応する取得結果が確認対象の患者情報へ渡され、登録後の出動場所へ記録されることを確認する。手入力した座標や登録後に取得した座標で代用しない。 | [AS-R141](../assurance/assessments/AS-R141.yaml) | 未充足 | false |
| DA-P06-06 | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | 架空患者の登録結果と救急隊宛て本文を照合し、患者番号・登録日時・年齢・性別・主訴/その他既往歴等が一致し、リンク先が当該患者に通知した医療機関の一覧であることを確認する。他患者や単なるモデル識別文字列のリンクと取り違えない。「+」の場合は本文の送信を省く。 | [AS-R142](../assurance/assessments/AS-R142.yaml) | 未充足 | false |
| DA-P12-02 | [SPEC-R142](../catalog/specifications/SPEC-R142.yaml) | 架空患者の登録結果と救急隊宛て本文を照合し、患者番号・登録日時・年齢・性別・主訴/その他既往歴等が一致し、リンク先が当該患者に通知した医療機関の一覧であることを確認する。他患者や単なるモデル識別文字列のリンクと取り違えない。「+」の場合は本文の送信を省く。 | [AS-R142](../assurance/assessments/AS-R142.yaml) | 未充足 | false |
| DA-P08-01 | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| DA-P12-02 | [SPEC-R143](../catalog/specifications/SPEC-R143.yaml) | 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R143](../assurance/assessments/AS-R143.yaml) | 未充足 | false |
| DA-P08-03 | [SPEC-R144](../catalog/specifications/SPEC-R144.yaml) | 医療機関Aで確定した架空患者へ医療機関Bの画面から遷移を試み、参照が拒否されて画面にエラーが表示されることを確認する。行を一覧から隠すだけ、CLI/APIのエラーだけで画面案内を満たしたとしない。 | [AS-R144](../assurance/assessments/AS-R144.yaml) | 未充足 | false |
| DA-P08-04 | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定を行った事案の患者番号・確定医療機関・確定登録日時が本文と一致することを確認する。回答した別の医療機関や回答日時、患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R145](../assurance/assessments/AS-R145.yaml) | 未充足 | false |
| DA-P12-02 | [SPEC-R145](../catalog/specifications/SPEC-R145.yaml) | 受入確定を行った事案の患者番号・確定医療機関・確定登録日時が本文と一致することを確認する。回答した別の医療機関や回答日時、患者登録日時と混同しない。「+」の通知省略も確認する。 | [AS-R145](../assurance/assessments/AS-R145.yaml) | 未充足 | false |
| DA-P08-03 | [SPEC-R146](../catalog/specifications/SPEC-R146.yaml) | 登録から48時間未満の取り下げ事案について、元確定先・他院の両方から一覧と詳細を表示できることを確認する。48時間ちょうど/経過後に取り下げた場合や、再表示後に48時間へ到達した場合の期待値はDEC-24の合意後に確定し、未合意のまま充足としない。 | [AS-R146](../assurance/assessments/AS-R146.yaml) | 保留 | false |
| DA-P12-02 | [SPEC-R147](../catalog/specifications/SPEC-R147.yaml) | 取り下げ対象の患者番号・取り下げた医療機関・取り下げ日時が本文と一致することを確認する。搬送先を空にした後も、通知には取り下げた医療機関を識別できる値が含まれ、確定日時や後の再確定先と混同しない。「+」の通知省略も確認する。 | [AS-R147](../assurance/assessments/AS-R147.yaml) | 未充足 | false |
| DA-P04-02 | [SPEC-R148](../catalog/specifications/SPEC-R148.yaml) | 試験用QRを実端末で読み取り、読取結果から患者情報登録フォームが開いて入力を開始できることを、QR・遷移先・端末の操作記録で確認する。URLを手入力して開くことやQR台帳の登録だけで代用しない。ログイン不要はSPEC-R136、プリセットはSPEC-R40と併せて確認する。 | [AS-R148](../assurance/assessments/AS-R148.yaml) | 未充足 | false |
| DA-P08-03 | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間ちょうど以降、医療機関向けの一覧・詳細参照を拒否する。48時間未満の公開範囲と境界を確認し、保存期限とは分ける。 | [AS-R15](../assurance/assessments/AS-R15.yaml) | 部分充足 | true |
| DA-P09-03 | [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) | 登録から48時間ちょうど以降、医療機関向けの一覧・詳細参照を拒否する。48時間未満の公開範囲と境界を確認し、保存期限とは分ける。 | [AS-R15](../assurance/assessments/AS-R15.yaml) | 部分充足 | true |
| DA-P04-04 | [SPEC-R150](../catalog/specifications/SPEC-R150.yaml) | 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。 | [AS-R150](../assurance/assessments/AS-R150.yaml) | 未充足 | false |
| DA-P04-06 | [SPEC-R151](../catalog/specifications/SPEC-R151.yaml) | DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。 | [AS-R151](../assurance/assessments/AS-R151.yaml) | 保留 | false |
| DA-P04-05 | [SPEC-R154](../catalog/specifications/SPEC-R154.yaml) | 受入可・受入不可・未回答を含む架空事案で、救急隊役が参考情報を読み、架電候補と理由を説明できることを机上で確認する。受入不可を架電禁止に、未回答を受入不可に、受入可を電話不要の確定に読み替えない。自動の順位計算や臨床判断は追加しない。 | [AS-R154](../assurance/assessments/AS-R154.yaml) | 未充足 | false |
| DA-P18-05 | [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) | DEC-32で通常の手順・担当・記録と復旧時の照合を合意してから、アクセス不能と端末故障を机上で再現し、両役割が合意した手順へ切り替えられるか確認する。合意前は具体的な代替手順を推定せず、エラー文の表示だけで業務切替を確認済みにしない。 | [AS-R155](../assurance/assessments/AS-R155.yaml) | 保留 | false |
| DA-P18-06 | [SPEC-R155](../catalog/specifications/SPEC-R155.yaml) | DEC-32で通常の手順・担当・記録と復旧時の照合を合意してから、アクセス不能と端末故障を机上で再現し、両役割が合意した手順へ切り替えられるか確認する。合意前は具体的な代替手順を推定せず、エラー文の表示だけで業務切替を確認済みにしない。 | [AS-R155](../assurance/assessments/AS-R155.yaml) | 保留 | false |
| DA-P04-03 | [SPEC-R157](../catalog/specifications/SPEC-R157.yaml) | 取得困難とした氏名等の任意項目を省略して確認・登録へ進めることを確認する。入力済みの値は保持し、SMS番号等の必須項目を欠いたケースは別に拒否を確認する。省略可能な範囲は項目の原資料・契約と突き合わせる。 | [AS-R157](../assurance/assessments/AS-R157.yaml) | 未充足 | false |
| DA-P05-05 | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 端末GPSと位置変換を通じて住所が記録される。位置取得を許可した端末で、出動場所の手入力や修正を求められずに登録できることを確認する。精度の数値基準や修正禁止は仮定しない。 | [AS-R17](../assurance/assessments/AS-R17.yaml) | 部分充足 | true |
| DA-P12-03 | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 端末GPSと位置変換を通じて住所が記録される。位置取得を許可した端末で、出動場所の手入力や修正を求められずに登録できることを確認する。精度の数値基準や修正禁止は仮定しない。 | [AS-R17](../assurance/assessments/AS-R17.yaml) | 部分充足 | true |
| DA-P12-04 | [SPEC-R17](../catalog/specifications/SPEC-R17.yaml) | 端末GPSと位置変換を通じて住所が記録される。位置取得を許可した端末で、出動場所の手入力や修正を求められずに登録できることを確認する。精度の数値基準や修正禁止は仮定しない。 | [AS-R17](../assurance/assessments/AS-R17.yaml) | 部分充足 | true |
| DA-P05-03 | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| DA-P06-09 | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| DA-P09-03 | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| DA-P16-05 | [SPEC-R21](../catalog/specifications/SPEC-R21.yaml) | 両要素の検証が必要であり、未認証者は患者情報へアクセスできない。 | [AS-R21](../assurance/assessments/AS-R21.yaml) | 未充足 | false |
| DA-P06-04 | [SPEC-R22](../catalog/specifications/SPEC-R22.yaml) | 未登録番号では登録できず、+は例外として扱う。 | [AS-R22](../assurance/assessments/AS-R22.yaml) | 充足 | true |
| DA-P16-05 | [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) | 通常管理者と例外承認の権限・証跡を分けて検証する。 | [AS-R25](../assurance/assessments/AS-R25.yaml) | 未充足 | false |
| DA-P17-04 | [SPEC-R25](../catalog/specifications/SPEC-R25.yaml) | 通常管理者と例外承認の権限・証跡を分けて検証する。 | [AS-R25](../assurance/assessments/AS-R25.yaml) | 未充足 | false |
| DA-P06-08 | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | 圏を1つ選ぶと圏内の全登録番号へ記録し、圏外へ記録しない。複数番号も保持する。 | [AS-R27](../assurance/assessments/AS-R27.yaml) | 充足 | true |
| DA-P09-03 | [SPEC-R27](../catalog/specifications/SPEC-R27.yaml) | 圏を1つ選ぶと圏内の全登録番号へ記録し、圏外へ記録しない。複数番号も保持する。 | [AS-R27](../assurance/assessments/AS-R27.yaml) | 充足 | true |
| DA-P06-08 | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | 既知の生年月日と全項目を入力した場合、通知記録に各値を保持する。 | [AS-R28](../assurance/assessments/AS-R28.yaml) | 充足 | true |
| DA-P12-02 | [SPEC-R28](../catalog/specifications/SPEC-R28.yaml) | 既知の生年月日と全項目を入力した場合、通知記録に各値を保持する。 | [AS-R28](../assurance/assessments/AS-R28.yaml) | 充足 | true |
| DA-P05-05 | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 実端末で受信できる。模擬記録だけでは充足しない。 | [AS-R29](../assurance/assessments/AS-R29.yaml) | 未充足 | false |
| DA-P06-08 | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 実端末で受信できる。模擬記録だけでは充足しない。 | [AS-R29](../assurance/assessments/AS-R29.yaml) | 未充足 | false |
| DA-P12-02 | [SPEC-R29](../catalog/specifications/SPEC-R29.yaml) | 実端末で受信できる。模擬記録だけでは充足しない。 | [AS-R29](../assurance/assessments/AS-R29.yaml) | 未充足 | false |
| DA-P12-02 | [SPEC-R31](../catalog/specifications/SPEC-R31.yaml) | 既知の入力に対して両イベントの通知記録に各値が一致する。 | [AS-R31](../assurance/assessments/AS-R31.yaml) | 充足 | true |
| DA-P12-02 | [SPEC-R32](../catalog/specifications/SPEC-R32.yaml) | 実SMSの受信とサイト上の参照を確認する。 | [AS-R32](../assurance/assessments/AS-R32.yaml) | 未充足 | false |
| DA-P04-03 | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | 登録した値を保持する。生年月日の入力操作と妥当な日付の検証は別仕様で評価する。 | [AS-R33](../assurance/assessments/AS-R33.yaml) | 充足 | true |
| DA-P06-03 | [SPEC-R33](../catalog/specifications/SPEC-R33.yaml) | 登録した値を保持する。生年月日の入力操作と妥当な日付の検証は別仕様で評価する。 | [AS-R33](../assurance/assessments/AS-R33.yaml) | 充足 | true |
| DA-P06-03 | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | 選択肢が原資料と一致し、選択外の値を拒否する。 | [AS-R34](../assurance/assessments/AS-R34.yaml) | 部分充足 | true |
| DA-P09-02 | [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) | 選択肢が原資料と一致し、選択外の値を拒否する。 | [AS-R34](../assurance/assessments/AS-R34.yaml) | 部分充足 | true |
| DA-P06-03 | [SPEC-R35](../catalog/specifications/SPEC-R35.yaml) | 6項目を保持し、数値でない入力を拒否する。資料にない臨床上の閾値を追加しない。 | [AS-R35](../assurance/assessments/AS-R35.yaml) | 充足 | true |
| DA-P06-03 | [SPEC-R36](../catalog/specifications/SPEC-R36.yaml) | 原資料の選択肢・EVM規則と照合し、選択した方式で入力を検証する。 | [AS-R36](../assurance/assessments/AS-R36.yaml) | 部分充足 | true |
| DA-P06-03 | [SPEC-R37](../catalog/specifications/SPEC-R37.yaml) | 初期非表示、表示操作、方式ごとの欄を画面で確認する。 | [AS-R37](../assurance/assessments/AS-R37.yaml) | 未充足 | false |
| DA-P06-03 | [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) | 双方の入力が同じ日付へ解決されることを画面で確認する。 | [AS-R38](../assurance/assessments/AS-R38.yaml) | 未充足 | false |
| DA-P09-02 | [SPEC-R38](../catalog/specifications/SPEC-R38.yaml) | 双方の入力が同じ日付へ解決されることを画面で確認する。 | [AS-R38](../assurance/assessments/AS-R38.yaml) | 未充足 | false |
| DA-P04-03 | [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) | 同じ圏の病院が複数でも重複せず、病院未所属のマスタ圏は既定値へ含めない。 | [AS-R39](../assurance/assessments/AS-R39.yaml) | 充足 | true |
| DA-P06-04 | [SPEC-R39](../catalog/specifications/SPEC-R39.yaml) | 同じ圏の病院が複数でも重複せず、病院未所属のマスタ圏は既定値へ含めない。 | [AS-R39](../assurance/assessments/AS-R39.yaml) | 充足 | true |
| DA-P04-02 | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | 選択した隊の車両を登録時に写す。実QR読取・画面の編集禁止まで確認する。 | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | true |
| DA-P06-04 | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | 選択した隊の車両を登録時に写す。実QR読取・画面の編集禁止まで確認する。 | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | true |
| DA-P09-02 | [SPEC-R40](../catalog/specifications/SPEC-R40.yaml) | 選択した隊の車両を登録時に写す。実QR読取・画面の編集禁止まで確認する。 | [AS-R40](../assurance/assessments/AS-R40.yaml) | 部分充足 | true |
| DA-P06-08 | [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) | 追加番号が該当医療機関への通知対象になる。管理者限定の実効性も確認する。 | [AS-R43](../assurance/assessments/AS-R43.yaml) | 部分充足 | true |
| DA-P06-08 | [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) | 一覧と更新・削除後の通知先を確認する。管理者限定の実効性も確認する。 | [AS-R44](../assurance/assessments/AS-R44.yaml) | 部分充足 | true |
| DA-P04-03 | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | 選択値を保持し、存在しない圏を拒否する。画面の候補は参加医療機関の属する圏だけに限定する。 | [AS-R46](../assurance/assessments/AS-R46.yaml) | 部分充足 | true |
| DA-P06-04 | [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) | 選択値を保持し、存在しない圏を拒否する。画面の候補は参加医療機関の属する圏だけに限定する。 | [AS-R46](../assurance/assessments/AS-R46.yaml) | 部分充足 | true |
| DA-P07-03 | [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) | 599秒では公開対象にあり、600秒以降は画像を参照できない。追加画像・登録によって期限を延長しない。 | [AS-R51](../assurance/assessments/AS-R51.yaml) | 部分充足 | true |
| DA-P15-01 | [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) | 43同時利用・430操作を試験条件へ落とし込み、操作の時間幅・混在比・応答時間・許容失敗率を合意して負荷試験する。 | [AS-R52](../assurance/assessments/AS-R52.yaml) | 保留 | false |
| DA-P15-02 | [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) | 43同時利用・430操作を試験条件へ落とし込み、操作の時間幅・混在比・応答時間・許容失敗率を合意して負荷試験する。 | [AS-R52](../assurance/assessments/AS-R52.yaml) | 保留 | false |
| DA-P15-04 | [SPEC-R52](../catalog/specifications/SPEC-R52.yaml) | 43同時利用・430操作を試験条件へ落とし込み、操作の時間幅・混在比・応答時間・許容失敗率を合意して負荷試験する。 | [AS-R52](../assurance/assessments/AS-R52.yaml) | 保留 | false |
| DA-P15-03 | [SPEC-R53](../catalog/specifications/SPEC-R53.yaml) | 画像を含む想定データを用意し、対象範囲・余裕・保持期間を決めて容量と登録・参照を検証する。 | [AS-R53](../assurance/assessments/AS-R53.yaml) | 保留 | false |
| DA-P16-02 | [SPEC-R54](../catalog/specifications/SPEC-R54.yaml) | 採用基盤と運用側の責任分担、監視対象、連絡経路を確認し、体制・訓練記録で継続対応を確認する。 | [AS-R54](../assurance/assessments/AS-R54.yaml) | 未充足 | false |
| DA-P16-02 | [SPEC-R55](../catalog/specifications/SPEC-R55.yaml) | 診断対象・周期と適用判断の期限を決め、診断結果、対応判断、適用後の確認記録を照合する。 | [AS-R55](../assurance/assessments/AS-R55.yaml) | 未充足 | false |
| DA-P16-03 | [SPEC-R56](../catalog/specifications/SPEC-R56.yaml) | 対象サービス・期間・統制範囲を特定したレポートと責任分界を確認し、採用基盤での対応方法を判断する。 | [AS-R56](../assurance/assessments/AS-R56.yaml) | 未充足 | false |
| DA-P16-04 | [SPEC-R57](../catalog/specifications/SPEC-R57.yaml) | 認証基盤で実利用者のログインを記録し、対象期間の履歴を検索・保全できることを確認する。 | [AS-R57](../assurance/assessments/AS-R57.yaml) | 未充足 | false |
| DA-P16-04 | [SPEC-R58](../catalog/specifications/SPEC-R58.yaml) | 対象データごとに認証した登録者・信頼できる時刻との対応を確認し、参照・訂正時の扱いを運用側と決める。 | [AS-R58](../assurance/assessments/AS-R58.yaml) | 未充足 | false |
| DA-P16-04 | [SPEC-R59](../catalog/specifications/SPEC-R59.yaml) | 管理対象端末とログ項目・収集経路を決め、架空の操作を端末側から記録・検索できることを確認する。 | [AS-R59](../assurance/assessments/AS-R59.yaml) | 未充足 | false |
| DA-P16-06 | [SPEC-R60](../catalog/specifications/SPEC-R60.yaml) | 採用基盤の保存対象と鍵管理の責任を確認し、保存時暗号化の設定・適用範囲・運用証跡を取得する。 | [AS-R60](../assurance/assessments/AS-R60.yaml) | 未充足 | false |
| DA-P16-06 | [SPEC-R61](../catalog/specifications/SPEC-R61.yaml) | 接続経路と終端を特定し、実証時の記載と採用する環境の方式の差を記録して、接続試験と設定証跡で確認する。 | [AS-R61](../assurance/assessments/AS-R61.yaml) | 未充足 | false |
| DA-P18-03 | [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) | 周知、利用無効化、停止中画面、架電への切替、保守後の動作確認、利用有効化と業務再開を手順と訓練記録で照合する。 | [AS-R62](../assurance/assessments/AS-R62.yaml) | 未充足 | false |
| DA-P18-04 | [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) | 周知、利用無効化、停止中画面、架電への切替、保守後の動作確認、利用有効化と業務再開を手順と訓練記録で照合する。 | [AS-R62](../assurance/assessments/AS-R62.yaml) | 未充足 | false |
| DA-P18-05 | [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) | 周知、利用無効化、停止中画面、架電への切替、保守後の動作確認、利用有効化と業務再開を手順と訓練記録で照合する。 | [AS-R62](../assurance/assessments/AS-R62.yaml) | 未充足 | false |
| DA-P18-06 | [SPEC-R63](../catalog/specifications/SPEC-R63.yaml) | 停止判断者・連絡先・切替条件を定め、模擬障害で架電への切替を確認する。復旧・再開の承認条件は別途決定する。 | [AS-R63](../assurance/assessments/AS-R63.yaml) | 未充足 | false |
| DA-P16-01 | [SPEC-R64](../catalog/specifications/SPEC-R64.yaml) | 対象文書の実証時の版と後続環境への適用版・範囲を特定し、条項別の要求・担当・証跡を確認する。 | [AS-R64](../assurance/assessments/AS-R64.yaml) | 保留 | false |
| DA-P05-03 | [SPEC-R65](../catalog/specifications/SPEC-R65.yaml) | 管理者アカウントでも二要素の検証を必須とし、未認証・片方だけの認証による管理機能の利用を拒否する。 | [AS-R65](../assurance/assessments/AS-R65.yaml) | 未充足 | false |
| DA-P16-05 | [SPEC-R65](../catalog/specifications/SPEC-R65.yaml) | 管理者アカウントでも二要素の検証を必須とし、未認証・片方だけの認証による管理機能の利用を拒否する。 | [AS-R65](../assurance/assessments/AS-R65.yaml) | 未充足 | false |
| DA-P17-01 | [SPEC-R66](../catalog/specifications/SPEC-R66.yaml) | 保存先・運用主体・複製先の所在と責任分界を基盤資料で確認し、代替基盤との相違を判断する。 | [AS-R66](../assurance/assessments/AS-R66.yaml) | 未充足 | false |
| DA-P17-01 | [SPEC-R67](../catalog/specifications/SPEC-R67.yaml) | 対象端末の設定を確認し、未解除時の操作拒否と離席後の自動ロックを実機で検証する。 | [AS-R67](../assurance/assessments/AS-R67.yaml) | 未充足 | false |
| DA-P17-01 | [SPEC-R68](../catalog/specifications/SPEC-R68.yaml) | 対象データ・端末・実施権限を定め、架空データを使った端末管理基盤の試験で遠隔削除と結果を確認する。 | [AS-R68](../assurance/assessments/AS-R68.yaml) | 未充足 | false |
| DA-P17-02 | [SPEC-R69](../catalog/specifications/SPEC-R69.yaml) | 対象範囲と保存・複製・復元の設定を確認し、架空データの障害・復元試験で各方式の結果を記録する。 | [AS-R69](../assurance/assessments/AS-R69.yaml) | 未充足 | false |
| DA-P17-02 | [SPEC-R70](../catalog/specifications/SPEC-R70.yaml) | 構成と複製範囲を確認し、障害・切替・復旧を試験して結果を残す。復旧時間とデータ損失の受入条件は別途合意する。 | [AS-R70](../assurance/assessments/AS-R70.yaml) | 未充足 | false |
| DA-P16-05 | [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) | 項目ごとの目的、登録主体、利用者、利用経路を対応づけ、目的外利用がないことを運用・認可・記録で確認する。 | [AS-R71](../assurance/assessments/AS-R71.yaml) | 未充足 | false |
| DA-P17-03 | [SPEC-R71](../catalog/specifications/SPEC-R71.yaml) | 項目ごとの目的、登録主体、利用者、利用経路を対応づけ、目的外利用がないことを運用・認可・記録で確認する。 | [AS-R71](../assurance/assessments/AS-R71.yaml) | 未充足 | false |
| DA-P03-03 | [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) | 救急隊の登録と医療機関の回答・確定について、目的に不要な表示と迷う箇所を利用者が指摘できる形で確認する。 | [AS-R78](../assurance/assessments/AS-R78.yaml) | 保留 | false |
| DA-P03-04 | [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) | 救急隊の登録と医療機関の回答・確定について、目的に不要な表示と迷う箇所を利用者が指摘できる形で確認する。 | [AS-R78](../assurance/assessments/AS-R78.yaml) | 保留 | false |
| DA-P09-01 | [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) | 救急隊の登録と医療機関の回答・確定について、目的に不要な表示と迷う箇所を利用者が指摘できる形で確認する。 | [AS-R78](../assurance/assessments/AS-R78.yaml) | 保留 | false |
| DA-P13-01 | [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) | 救急隊の登録と医療機関の回答・確定について、目的に不要な表示と迷う箇所を利用者が指摘できる形で確認する。 | [AS-R78](../assurance/assessments/AS-R78.yaml) | 保留 | false |
| DA-P03-03 | [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) | 対象端末・表示条件・利用者を決め、入力欄・一覧・操作案内・エラーの文字を識別できるか確認する。 | [AS-R79](../assurance/assessments/AS-R79.yaml) | 保留 | false |
| DA-P03-04 | [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) | 対象端末・表示条件・利用者を決め、入力欄・一覧・操作案内・エラーの文字を識別できるか確認する。 | [AS-R79](../assurance/assessments/AS-R79.yaml) | 保留 | false |
| DA-P09-01 | [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) | 対象端末・表示条件・利用者を決め、入力欄・一覧・操作案内・エラーの文字を識別できるか確認する。 | [AS-R79](../assurance/assessments/AS-R79.yaml) | 保留 | false |
| DA-P13-01 | [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) | 対象端末・表示条件・利用者を決め、入力欄・一覧・操作案内・エラーの文字を識別できるか確認する。 | [AS-R79](../assurance/assessments/AS-R79.yaml) | 保留 | false |
| DA-P13-01 | [SPEC-R80](../catalog/specifications/SPEC-R80.yaml) | 対象端末の利用可能な拡大方法を明示し、利用者が変更でき、変更後も必要な情報・操作へ到達できるか確認する。 | [AS-R80](../assurance/assessments/AS-R80.yaml) | 保留 | false |
| DA-P03-03 | [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) | 登録・回答・確定の課題ごとに手順を測り、業務上必要な確認と不要な反復を区別して削減可否を確認する。 | [AS-R81](../assurance/assessments/AS-R81.yaml) | 保留 | false |
| DA-P03-04 | [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) | 登録・回答・確定の課題ごとに手順を測り、業務上必要な確認と不要な反復を区別して削減可否を確認する。 | [AS-R81](../assurance/assessments/AS-R81.yaml) | 保留 | false |
| DA-P09-01 | [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) | 登録・回答・確定の課題ごとに手順を測り、業務上必要な確認と不要な反復を区別して削減可否を確認する。 | [AS-R81](../assurance/assessments/AS-R81.yaml) | 保留 | false |
| DA-P13-02 | [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) | 登録・回答・確定の課題ごとに手順を測り、業務上必要な確認と不要な反復を区別して削減可否を確認する。 | [AS-R81](../assurance/assessments/AS-R81.yaml) | 保留 | false |
| DA-P03-03 | [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) | 利用者が受入可否の回答と電話合意後の確定の意味・タイミングを区別し、表示用語を正しく説明できるか確認する。 | [AS-R82](../assurance/assessments/AS-R82.yaml) | 保留 | false |
| DA-P09-01 | [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) | 利用者が受入可否の回答と電話合意後の確定の意味・タイミングを区別し、表示用語を正しく説明できるか確認する。 | [AS-R82](../assurance/assessments/AS-R82.yaml) | 保留 | false |
| DA-P13-02 | [SPEC-R82](../catalog/specifications/SPEC-R82.yaml) | 利用者が受入可否の回答と電話合意後の確定の意味・タイミングを区別し、表示用語を正しく説明できるか確認する。 | [AS-R82](../assurance/assessments/AS-R82.yaml) | 保留 | false |
| DA-P13-02 | [SPEC-R83](../catalog/specifications/SPEC-R83.yaml) | 留意点・重要操作を先に列挙し、対象画面の文字・ボタンの色とサイズが利用者の認識に結び付くか確認する。 | [AS-R83](../assurance/assessments/AS-R83.yaml) | 保留 | false |
| DA-P13-03 | [SPEC-R84](../catalog/specifications/SPEC-R84.yaml) | 回答と確定の違いを利用者が見分け、電話合意の前後で意図した操作を選べるか確認する。 | [AS-R84](../assurance/assessments/AS-R84.yaml) | 保留 | false |
| DA-P13-03 | [SPEC-R85](../catalog/specifications/SPEC-R85.yaml) | 必須未入力と形式不正の入力で、問題項目・修正方法を特定でき、修正後に処理を再開できるか確認する。 | [AS-R85](../assurance/assessments/AS-R85.yaml) | 保留 | false |
| DA-P13-04 | [SPEC-R86](../catalog/specifications/SPEC-R86.yaml) | 重要な処理の対象を合意し、処理が確定する前に注意喚起へ到達し、内容を理解できるか確認する。 | [AS-R86](../assurance/assessments/AS-R86.yaml) | 保留 | false |
| DA-P13-04 | [SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | 入力不備・画面遷移失敗等の想定条件を決め、メッセージから次の対応を選び、復帰又は代替手段へ移れるか確認する。 | [AS-R87](../assurance/assessments/AS-R87.yaml) | 保留 | false |
| DA-P13-05 | [SPEC-R88](../catalog/specifications/SPEC-R88.yaml) | 役割別に必要な手順・注意・困ったときの対応へ到達でき、対象版の操作と説明が一致するか確認する。実証時の紙面形態も出典として保持する。 | [AS-R88](../assurance/assessments/AS-R88.yaml) | 保留 | false |
| DA-P13-05 | [SPEC-R89](../catalog/specifications/SPEC-R89.yaml) | 対象利用者が開始前に練習環境へ到達でき、架空データで役割別の操作を体験できるか確認する。 | [AS-R89](../assurance/assessments/AS-R89.yaml) | 保留 | false |
| DA-P14-01 | [SPEC-R90](../catalog/specifications/SPEC-R90.yaml) | 役割別の操作を説明できる管理者、実演内容、対象者、開始前の実施記録を確認する。 | [AS-R90](../assurance/assessments/AS-R90.yaml) | 保留 | false |
| DA-P14-01 | [SPEC-R91](../catalog/specifications/SPEC-R91.yaml) | 対象利用者が必要な時に対象版の実演動画へ到達・再生でき、開始前に公開されているか確認する。 | [AS-R91](../assurance/assessments/AS-R91.yaml) | 保留 | false |
| DA-P14-01 | [SPEC-R92](../catalog/specifications/SPEC-R92.yaml) | 管理者同席のもと対象利用者自身が操作し、疑問を確認できる訓練を開始前に実施したか確認する。 | [AS-R92](../assurance/assessments/AS-R92.yaml) | 保留 | false |
| DA-P04-03 | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | 1枚と複数枚の選択を実端末で試し、選択画像が候補として登録されることを確認する。 | [AS-R93](../assurance/assessments/AS-R93.yaml) | 未充足 | false |
| DA-P06-03 | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | 1枚と複数枚の選択を実端末で試し、選択画像が候補として登録されることを確認する。 | [AS-R93](../assurance/assessments/AS-R93.yaml) | 未充足 | false |
| DA-P09-02 | [SPEC-R93](../catalog/specifications/SPEC-R93.yaml) | 1枚と複数枚の選択を実端末で試し、選択画像が候補として登録されることを確認する。 | [AS-R93](../assurance/assessments/AS-R93.yaml) | 未充足 | false |
| DA-P04-03 | [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | 対象端末で入力画面から撮影し、撮影した画像が候補へ追加されることを確認する。権限拒否等の仕様は別途確定する。 | [AS-R94](../assurance/assessments/AS-R94.yaml) | 未充足 | false |
| DA-P06-03 | [SPEC-R94](../catalog/specifications/SPEC-R94.yaml) | 対象端末で入力画面から撮影し、撮影した画像が候補へ追加されることを確認する。権限拒否等の仕様は別途確定する。 | [AS-R94](../assurance/assessments/AS-R94.yaml) | 未充足 | false |
| DA-P06-03 | [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) | アップロードした各候補のサムネイルを表示し、画像との対応を確認する。配置・大きさ・読込失敗時の扱いは未確定。 | [AS-R95](../assurance/assessments/AS-R95.yaml) | 未充足 | false |
| DA-P09-02 | [SPEC-R95](../catalog/specifications/SPEC-R95.yaml) | アップロードした各候補のサムネイルを表示し、画像との対応を確認する。配置・大きさ・読込失敗時の扱いは未確定。 | [AS-R95](../assurance/assessments/AS-R95.yaml) | 未充足 | false |
| DA-P04-03 | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | 複数候補から登録対象を選び、登録結果が選択した集合と一致することを確認する。未選択候補の消去・保管条件は別途確認する。 | [AS-R96](../assurance/assessments/AS-R96.yaml) | 未充足 | false |
| DA-P06-03 | [SPEC-R96](../catalog/specifications/SPEC-R96.yaml) | 複数候補から登録対象を選び、登録結果が選択した集合と一致することを確認する。未選択候補の消去・保管条件は別途確認する。 | [AS-R96](../assurance/assessments/AS-R96.yaml) | 未充足 | false |
| DA-P09-02 | [SPEC-R97](../catalog/specifications/SPEC-R97.yaml) | 有効な入力で確認画面へ進み、表示と入力内容を照合する。不正入力の拒否と画像10分の条件は既存仕様と合わせて確認する。 | [AS-R97](../assurance/assessments/AS-R97.yaml) | 未充足 | false |

## 公開8資料のページ点検

対象は[当初の公開PDF](../sources/README.md)です。内容確認を終えたページにも、判断待ちや未実現の条件が残ります。

報告書は[冒頭](report-foundation.md)・[開始準備](report-preparation.md)・[業務](report-operation.md)・[効果測定](report-effect.md)・[アンケート](report-survey.md)・[第4章](report-audit.md)に分けています。別紙は[機能](function-coverage.md)・[業務列](business-context-audit.md)・[フロー](flow-audit.md)・[ER](er-mapping.md)・[画面](screen-contracts.md)・[ガイド](guide-audit.md)・[情報保護](../assurance/decisions/DEC-13.yaml)から詳細を確認できます。

| 資料 | PDF | 確認 | 照合範囲・処置の根拠 |
|---|---|---|---|
| [SRC-01](../catalog/sources/SRC-01.yaml) | [1](../catalog/fragments/FR-SRC-01-01.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [2](../catalog/fragments/FR-SRC-01-02.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [3](../catalog/fragments/FR-SRC-01-03.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [4](../catalog/fragments/FR-SRC-01-04.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [5](../catalog/fragments/FR-SRC-01-05.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [6](../catalog/fragments/FR-SRC-01-06.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [7](../catalog/fragments/FR-SRC-01-07.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [8](../catalog/fragments/FR-SRC-01-08.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [9](../catalog/fragments/FR-SRC-01-09.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [10](../catalog/fragments/FR-SRC-01-10.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [11](../catalog/fragments/FR-SRC-01-11.yaml) | 確認済み | DEC-35で冒頭・第1/2章1〜11ページを55項目へ分けて画像・本文で初回照合。現行5・将来6・目的12・事業記録15・観察8・参考9。全体の評価や第3章12〜42ページの照合完了ではない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [12](../catalog/fragments/FR-SRC-01-12.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [13](../catalog/fragments/FR-SRC-01-13.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [14](../catalog/fragments/FR-SRC-01-14.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [15](../catalog/fragments/FR-SRC-01-15.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [16](../catalog/fragments/FR-SRC-01-16.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [17](../catalog/fragments/FR-SRC-01-17.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [18](../catalog/fragments/FR-SRC-01-18.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [19](../catalog/fragments/FR-SRC-01-19.yaml) | 確認済み | DEC-36。章扉、設計思想、画面の工夫例、候補条件と参加実績、準備日程と開始判定を本文・画像で初回照合。細目は同ページのFR-REPORTとRAに記録。原事業の実施済みを現在の判定へ転記しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [20](../catalog/fragments/FR-SRC-01-20.yaml) | 確認済み | DEC-37でPDF20ページの本文・図表・注記を初回照合。細目はcatalog/report-auditの同ページの項目へ分割。採用対応と目的・将来案・過去記録・文脈を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [21](../catalog/fragments/FR-SRC-01-21.yaml) | 確認済み | DEC-37でPDF21ページの本文・図表・注記を初回照合。細目はcatalog/report-auditの同ページの項目へ分割。採用対応と目的・将来案・過去記録・文脈を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [22](../catalog/fragments/FR-SRC-01-22.yaml) | 確認済み | DEC-37でPDF22ページの本文・図表・注記を初回照合。細目はcatalog/report-auditの同ページの項目へ分割。採用対応と目的・将来案・過去記録・文脈を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [23](../catalog/fragments/FR-SRC-01-23.yaml) | 確認済み | DEC-38でPDF23ページの12項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [24](../catalog/fragments/FR-SRC-01-24.yaml) | 確認済み | DEC-38でPDF24ページの18項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [25](../catalog/fragments/FR-SRC-01-25.yaml) | 確認済み | DEC-38でPDF25ページの30項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [26](../catalog/fragments/FR-SRC-01-26.yaml) | 確認済み | DEC-38でPDF26ページの8項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [27](../catalog/fragments/FR-SRC-01-27.yaml) | 確認済み | DEC-38でPDF27ページの10項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [28](../catalog/fragments/FR-SRC-01-28.yaml) | 確認済み | DEC-38でPDF28ページの8項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [29](../catalog/fragments/FR-SRC-01-29.yaml) | 確認済み | DEC-38でPDF29ページの7項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [30](../catalog/fragments/FR-SRC-01-30.yaml) | 確認済み | DEC-38でPDF30ページの22項目を画像・本文で初回照合。測定条件・観察・提案と現在の充足を区別。測定値は公表値だけを保持する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [31](../catalog/fragments/FR-SRC-01-31.yaml) | 確認済み | DEC-39でPDF31ページの9監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [32](../catalog/fragments/FR-SRC-01-32.yaml) | 確認済み | DEC-39でPDF32ページの7監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [33](../catalog/fragments/FR-SRC-01-33.yaml) | 確認済み | DEC-39でPDF33ページの8監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [34](../catalog/fragments/FR-SRC-01-34.yaml) | 確認済み | DEC-39でPDF34ページの4監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [35](../catalog/fragments/FR-SRC-01-35.yaml) | 確認済み | DEC-39でPDF35ページの3監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [36](../catalog/fragments/FR-SRC-01-36.yaml) | 確認済み | DEC-39でPDF36ページの9監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [37](../catalog/fragments/FR-SRC-01-37.yaml) | 確認済み | DEC-39でPDF37ページの8監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [38](../catalog/fragments/FR-SRC-01-38.yaml) | 確認済み | DEC-39でPDF38ページの6監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [39](../catalog/fragments/FR-SRC-01-39.yaml) | 確認済み | DEC-39でPDF39ページの6監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [40](../catalog/fragments/FR-SRC-01-40.yaml) | 確認済み | DEC-39でPDF40ページの6監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [41](../catalog/fragments/FR-SRC-01-41.yaml) | 確認済み | DEC-39でPDF41ページの4監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [42](../catalog/fragments/FR-SRC-01-42.yaml) | 確認済み | DEC-39でPDF42ページの12監査項目を画像・本文で初回照合。質問・役割・原値・複数回答・なし・未記載母数を保持。観察と要望、現在の判定を区別する。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [43](../catalog/fragments/FR-SRC-01-43.yaml) | 確認済み | DEC-33で第4章のこのページを1項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [44](../catalog/fragments/FR-SRC-01-44.yaml) | 確認済み | DEC-33で第4章のこのページを8項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [45](../catalog/fragments/FR-SRC-01-45.yaml) | 確認済み | DEC-33で第4章のこのページを4項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [46](../catalog/fragments/FR-SRC-01-46.yaml) | 確認済み | DEC-33で第4章のこのページを7項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [47](../catalog/fragments/FR-SRC-01-47.yaml) | 確認済み | DEC-33で第4章のこのページを22項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [48](../catalog/fragments/FR-SRC-01-48.yaml) | 確認済み | DEC-33で第4章のこのページを9項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-01](../catalog/sources/SRC-01.yaml) | [49](../catalog/fragments/FR-SRC-01-49.yaml) | 確認済み | DEC-33で第4章のこのページを8項目へ分解した。現行の明記・観察・未採用の将来案を各FR-REPORT/RAで区別する。ページ全体を将来案や現行仕様に一括分類しない。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [1](../catalog/fragments/FR-SRC-02-01.yaml) | 確認済み | DEC-40でDA-P01-01からDA-P01-01までの1項目を照合。資料の名称と版。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [2](../catalog/fragments/FR-SRC-02-02.yaml) | 確認済み | DEC-40でDA-P02-01からDA-P02-01までの1項目を照合。章と別紙の索引。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [3](../catalog/fragments/FR-SRC-02-03.yaml) | 確認済み | DEC-40でDA-P03-01からDA-P03-04までの4項目を照合。対象とした事業期間、搬送調整の利用者、救急隊の操作環境、医療機関の操作環境。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [4](../catalog/fragments/FR-SRC-02-04.yaml) | 確認済み | DEC-40でDA-P04-01からDA-P04-06までの6項目を照合。基本業務の三段階、QR読取と初期表示、患者・画像・医療圏、電話照会と患者情報の確認、自主回答の位置づけ、実搬送と確定登録。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [5](../catalog/fragments/FR-SRC-02-05.yaml) | 確認済み | DEC-40でDA-P05-01からDA-P05-05までの5項目を照合。構築基盤と採用理由、ISMAPの注記、入口別の認証、患者レコードの更新境界、外部サービス・関係の省略。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [6](../catalog/fragments/FR-SRC-02-06.yaml) | 確認済み | DEC-40でDA-P06-01からDA-P06-09までの9項目を照合。機能概要の番号体系、Webフォーム起動、患者属性と複数画像、隊・車両・通知先、一意な採番と初期状態、救急隊への登録完了通知、電話をかける・受ける、患者の新規登録通知、医療機関向けサイト起動。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [7](../catalog/fragments/FR-SRC-02-07.yaml) | 確認済み | DEC-40でDA-P07-01からDA-P07-05までの5項目を照合。患者一覧の7項目、患者詳細と確定時の追加項目、患者別の画像・回答、受入可能登録、受入不可登録。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [8](../catalog/fragments/FR-SRC-02-08.yaml) | 確認済み | DEC-40でDA-P08-01からDA-P08-04までの4項目を照合。救急隊への回答通知、確定時の更新、確定後の他院非表示、救急隊への確定通知。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [9](../catalog/fragments/FR-SRC-02-09.yaml) | 確認済み | DEC-40でDA-P09-01からDA-P09-03までの3項目を照合。スマートフォンの画面設計、入力項目と省略部分、通知がなくても患者情報を確認。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [10](../catalog/fragments/FR-SRC-02-10.yaml) | 確認済み | DEC-40でDA-P10-01からDA-P10-01までの1項目を照合。タブレットの一覧と検索。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [11](../catalog/fragments/FR-SRC-02-11.yaml) | 確認済み | DEC-40でDA-P11-01からDA-P11-02までの2項目を照合。調整中の患者詳細例、可否・確定と画像・回答の表示例。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [12](../catalog/fragments/FR-SRC-02-12.yaml) | 確認済み | DEC-40でDA-P12-01からDA-P12-04までの4項目を照合。実証時のSMS製品、SMSの契機と概要の本文項目、位置の取得と住所変換、出動場所の精度と手入力。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [13](../catalog/fragments/FR-SRC-02-13.yaml) | 確認済み | DEC-40でDA-P13-01からDA-P13-05までの5項目を照合。画面構成の3条件、操作・指示の3条件、誤操作・入力誤りへの対応、処理前の注意と問題解決、ガイドと実証前の練習。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [14](../catalog/fragments/FR-SRC-02-14.yaml) | 確認済み | DEC-40でDA-P14-01からDA-P14-01までの1項目を照合。実演・動画・同席訓練。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [15](../catalog/fragments/FR-SRC-02-15.yaml) | 確認済み | DEC-40でDA-P15-01からDA-P15-04までの4項目を照合。救急隊の想定負荷、医療機関の想定負荷、容量の試算、同時アクセスと操作数の目安。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [16](../catalog/fragments/FR-SRC-02-16.yaml) | 確認済み | DEC-40でDA-P16-01からDA-P16-06までの6項目を照合。準拠対象と版の確認、監視・診断・修正、統制環境に関する監査、3種類の記録、参照時の認証と制御、保存と通信の暗号化。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [17](../catalog/fragments/FR-SRC-02-17.yaml) | 確認済み | DEC-40でDA-P17-01からDA-P17-04までの4項目を照合。保管場所と端末管理、データ保全と地域冗長化、個人情報の登録と受入後利用、管理者の例外参照。 |
| [SRC-02](../catalog/sources/SRC-02.yaml) | [18](../catalog/fragments/FR-SRC-02-18.yaml) | 確認済み | DEC-40でDA-P18-01からDA-P18-07までの7項目を照合。製品の定期停止、実証中の計画停止枠、事前周知と認知、停止中の管理者処理、参加者の切替と再開、緊急停止と代替手順、緊急停止の発生実績。 |
| [SRC-03](../catalog/sources/SRC-03.yaml) | [1](../catalog/fragments/FR-SRC-03-01.yaml) | 確認済み | 機能ID別の箇所と備考を別行で収録。 |
| [SRC-03](../catalog/sources/SRC-03.yaml) | [2](../catalog/fragments/FR-SRC-03-02.yaml) | 確認済み | 機能ID別の箇所と備考を別行で収録。 |
| [SRC-03](../catalog/sources/SRC-03.yaml) | [3](../catalog/fragments/FR-SRC-03-03.yaml) | 確認済み | 機能ID別の箇所と備考を別行で収録。 |
| [SRC-03](../catalog/sources/SRC-03.yaml) | [4](../catalog/fragments/FR-SRC-03-04.yaml) | 確認済み | 機能ID別の箇所と備考を別行で収録。 |
| [SRC-03](../catalog/sources/SRC-03.yaml) | [5](../catalog/fragments/FR-SRC-03-05.yaml) | 確認済み | 機能ID別の箇所と備考を別行で収録。 |
| [SRC-03](../catalog/sources/SRC-03.yaml) | [6](../catalog/fragments/FR-SRC-03-06.yaml) | 確認済み | 機能ID別の箇所と備考を別行で収録。 |
| [SRC-04](../catalog/sources/SRC-04.yaml) | [1](../catalog/fragments/FR-SRC-04-01.yaml) | 確認済み | ページ全体を描画・本文で照合し、21監査項目へ分解した。詳細はcatalog/flow-auditとDEC-29、未指定の実搬送との接点はDEC-30。内容確認済みは実装の充足ではない。 |
| [SRC-04](../catalog/sources/SRC-04.yaml) | [2](../catalog/fragments/FR-SRC-04-02.yaml) | 確認済み | ページ全体を描画・本文で照合し、9監査項目へ分解した。詳細はcatalog/flow-auditとDEC-29、未指定の実搬送との接点はDEC-30。内容確認済みは実装の充足ではない。 |
| [SRC-04](../catalog/sources/SRC-04.yaml) | [3](../catalog/fragments/FR-SRC-04-03.yaml) | 確認済み | ページ全体を描画・本文で照合し、11監査項目へ分解した。詳細はcatalog/flow-auditとDEC-29、未指定の実搬送との接点はDEC-30。内容確認済みは実装の充足ではない。 |
| [SRC-05](../catalog/sources/SRC-05.yaml) | [1](../catalog/fragments/FR-SRC-05-01.yaml) | 確認済み | 構成図の利用者・端末・処理線・簡略化の注と更新禁止を図3-1およびDEC-21と照合。認証経路はSPEC-R21・65・136、救急隊入力の変更禁止はSPEC-R135へ。 |
| [SRC-05](../catalog/sources/SRC-05.yaml) | [2](../catalog/fragments/FR-SRC-05-02.yaml) | 確認済み | DEC-21で全8データ単位・28代表項目・6関係線と、代表項目・非管理テーブル省略の凡例を照合した。 |
| [SRC-06](../catalog/sources/SRC-06.yaml) | [1](../catalog/fragments/FR-SRC-06-01.yaml) | 確認済み | QR起動、次へ・前へ・登録・完了・通知先一覧、画像10分経過後の2経路、ポリシーの線と画面IDの凡例をDEC-17・20・28と照合。 |
| [SRC-06](../catalog/sources/SRC-06.yaml) | [2](../catalog/fragments/FR-SRC-06-02.yaml) | 確認済み | ログイン状態・二要素・再設定、一覧3種と詳細、画像・回答・確定・取り下げ、共通のN印・ログアウト・検索・戻り・エラーの図注をDEC-17〜20と照合。 |
| [SRC-07](../catalog/sources/SRC-07.yaml) | [1](../catalog/fragments/FR-SRC-07-01.yaml) | 確認済み | DEC-31で全4ページの指示・注記・画面/端末例・実証の補足を43項目へ整理。対応先と判断待ちを記録した。 |
| [SRC-07](../catalog/sources/SRC-07.yaml) | [2](../catalog/fragments/FR-SRC-07-02.yaml) | 確認済み | DEC-31で全4ページの指示・注記・画面/端末例・実証の補足を43項目へ整理。対応先と判断待ちを記録した。 |
| [SRC-07](../catalog/sources/SRC-07.yaml) | [3](../catalog/fragments/FR-SRC-07-03.yaml) | 確認済み | DEC-31で全4ページの指示・注記・画面/端末例・実証の補足を43項目へ整理。対応先と判断待ちを記録した。 |
| [SRC-07](../catalog/sources/SRC-07.yaml) | [4](../catalog/fragments/FR-SRC-07-04.yaml) | 確認済み | DEC-31で全4ページの指示・注記・画面/端末例・実証の補足を43項目へ整理。対応先と判断待ちを記録した。 |
| [SRC-08](../catalog/sources/SRC-08.yaml) | [1](../catalog/fragments/FR-SRC-08-01.yaml) | 確認済み | 適用範囲と基本方針はFR-PR-CONTEXT、情報と目的の表へ続く説明はSPEC-R71へ対応づけた。 |
| [SRC-08](../catalog/sources/SRC-08.yaml) | [2](../catalog/fragments/FR-SRC-08-02.yaml) | 確認済み | 表の結合セルと管理・保管・第三者提供の開始を照合。SPEC-R24/R25/R71/R72/R73へ対応づけた。 |
| [SRC-08](../catalog/sources/SRC-08.yaml) | [3](../catalog/fragments/FR-SRC-08-03.yaml) | 確認済み | 第三者提供の第2〜5号、開示訂正、窓口、改定と1週間前告知をSPEC-R73〜77へ対応づけた。 |
