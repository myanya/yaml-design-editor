# 救急医療情報連携プラットフォームの業務モデル

厚生労働省の[実証実施報告書・仕様書案の公開資料](https://www.mhlw.go.jp/stf/newpage_69814.html)を起点に、仕様カタログと実行できる YDE 業務モデルを作るワークスペースです。
当面の到達点は、仕様・業務モデル・確認結果・未実現事項を相互に追跡できることです。

[作業計画](PLAN.md)に、実施順序、成果物、完了条件、将来の機械生成への受け渡しをまとめています。

## 業務モデルの実行範囲を見る

[実行済み・未実行の一覧](output/execution-review.md)で、各仕様から原資料の箇所、判定、実行定義、残る差異と確認先に進めます。YDEでは「業務モデルの実行範囲」を開きます。[ダッシュボードの試し方](assurance/DASHBOARD.md#通知を受けていない病院から見える範囲)では、模擬住所が入る登録と、通知先外・確定先・48時間経過後の表示を比較できます。

## 適合率と保留の理由を見る

「仕様・業務モデル・差異」の「基準版の対応・確認・適合率」で、モデル参照・証跡を伴う確認・原仕様の充足を比べます。全体と種別ごとの件数は[実行範囲と一致度](output/execution-review.md#一致度の読み方)で確認できます。保留も分母に含めます。

「基準版と保留条件の確認」では[保留理由・確認先・次の作業](output/baseline-review.md)を参照できます。画面の使いやすさや導入支援については、同じ画面の「画面・導入支援の保留と確認計画」で、条件を相談する相手、実際に試す操作、残す証跡を確認できます。

## 進捗を見る

現在地は[階層別の進捗](output/progress.md)から確認できます。`work-packages` を原本とし、YDEで生成した一覧です。
**目標 → 工程 → 具体作業**の順に、完了した範囲・残作業・次にすることを辿れます。作業名のリンク先に完了条件と根拠ファイルがあります。

YDEではダッシュボード「プロジェクトの進捗」を選びます。
「目標別の現在地」で目標2を開き、配下の `WP-40`、さらに `WP-40-01` を開くと、工程・具体作業・確認根拠へ進めます。
「具体作業の一覧」は工程と状態で絞れます。「階層をまとめて確認」では、各作業がどの目標・工程に属するかを一表で見られます。
件数は具体作業だけを集計します。作業量の比率や業務仕様の充足率ではありません。「洗い出し途中」の目標・工程には今後作業が増えます。

更新時は具体作業の状態・到達点・次の作業・根拠と、上位工程・目標の要約を更新し、次で一覧を再生成します。
子が未完了、根拠が空、範囲が洗い出し途中のままの完了は検証エラーになります。子が全件完了しても、親は受入条件を確認してから完了にします。

```powershell
.\yde.cmd report labs/emergency-care-platform work-progress --out output/progress.md
```

## 公開資料の照合結果

「仕様書案と全資料の取り込み点検」で、判断待ちの確認先、原文と受入条件、現在の判定、公開8資料87ページの確認状態を辿れます。[照合一覧](output/draft-audit.md)はYDEで再生成します。

```powershell
.\yde.cmd report labs/emergency-care-platform draft-audit-report --out output/draft-audit.md
```

仕様書案18ページの72項目のうち59項目は109末端仕様へ192組で対応しました。残りは文脈・索引7、実証時の記録5、システム外の電話業務1です。図3-2の未通知時の閲覧と3(3)の出動場所の手入力不要を既存の受入条件に加え、模擬実行で確認できた範囲を部分充足としました。外部基準の版と適用範囲は[別台帳](output/external-baselines.md)で管理します。

## 基準版と保留条件の確認

YDEの同名ダッシュボードで、資料間の不一致や未指定条件から対象仕様と現在の判定を引けます。[判断と確認先の一覧](output/baseline-review.md)には、公開8資料の判断、評価を保留した仕様、情報保護・非機能・運用の受入条件を載せています。[DEC-01](assurance/decisions/DEC-01.yaml)で年齢・救急隊への変更後を採用しました。[DEC-49](assurance/decisions/DEC-49.yaml)により、外部基準4件すべての適用版と適用範囲の確定を今回の受入条件に含めます。

```powershell
.\yde.cmd report labs/emergency-care-platform baseline-review --out output/baseline-review.md
```

## 現在の範囲

- 公開 PDF と掲載ページを保存し、出典とハッシュを記録しています。
- PDF全87ページの所在と別紙1の全55機能行を台帳へ取り込み、業務・画面・役割の目録を用意しています。
- 156件の末端仕様に受入条件を付け、原機能行・分解済みの親仕様と区別して対応・判定・差異を管理します。
- 登録、受入可否の回答・変更、電話合意後の確定、取り下げ・再調整をYAMLの操作とLifecycleで実行できます。
- 患者の入力項目、登録時年齢の暫定計算、医療圏別の通知先選定、他院への確定・取り下げ通知の模擬記録、医療機関・通知先のマスタ保守を追加しています。
- ダッシュボードの26操作・15の閲覧／入口をYAML台帳にし、要求仕様・出典・評価・差異・検証へ辿れます。参照があることと、仕様を満たしたことを区別しています。
- 画像確認・画像付き登録の10分条件と、画像10分・事案48時間の公開範囲を、申告時刻によるモデルとして実行できます。実時計・全参照経路のアクセス制御は未接続です。
- 医療機関ユーザーの模擬台帳と救急隊QRレコードを登録・更新・削除できます。実認証への接続とQRの生成・読取は差異に残しています。
- 外部基盤・非機能の19仕様を追加し、25件の差異に理由・代替・根拠・確認先・再評価条件を記録しました。未着手と再現済みのYDE制約を分け、[差異の確認計画](output/gap-response-plan.md)をYAMLから生成します。
- 情報保護ポリシーの3ページを照合し、利用目的・第三者提供・開示訂正・窓口・改定/告知の7仕様を追加しました。運用の詳細化はGAP-20で追跡し、追加分は未充足4・保留3の未実行です。
- ユーザビリティ・導入支援の表4-1を15仕様へ分解し、確認する人・端末条件・操作・残す証跡をYAMLで管理します。15件は確認条件・対象版の証跡が揃うまで保留・未実行です。「検証の管理」から「人による確認計画（未実施）」を開くか、[検証一覧](output/verification.md#人による確認計画未実施)で確認できます。
- YAML作成時の共通SDK要望は、YDE本体の[バックログ](../../devtrack/themes/T-05.yaml)へ具体例付きで集約します（T-05、UX-384〜399・401〜407・409〜416・418〜420。SDKは未実装）。
- 患者入力の17項目・3制御を、原画面・要求・ER図・モデルの保持先へ対応づけました。画像取得・サムネイル・最終選択の4仕様は未充足・未実行で、確認計画を持ちます。[入力対応表](output/input-field-mapping.md)から確認できます。
- ログイン・再設定・公開ポリシーを含む全16原画面を17件の画面契約で管理します。遷移と6件の実行ボタン対応、患者データ段階の対象外を分け、今回の画面条件7仕様は未充足・未実行で、[画面対応表](output/screen-contracts.md)から要求・代替操作・確認先へ辿れます。
- 別紙3のER図を8データ単位・28代表項目・6関係線として照合し、[ER対応表](output/er-mapping.md)から原図とYDEの代替を辿れます。WP-20-04の画面・入力・ER照合は完了しました。最小件数・削除連鎖は未指定のままです。
- 医療機関による救急隊入力の変更禁止をSPEC-R135へ追加しました。全編集経路の認可は未接続で、未充足・未実行の確認計画を持ちます。
- 別紙1の55機能行の本文・備考を130条件に整理しました。末端仕様対応122、分解・照合待ち0、将来案4、背景4です。追加12仕様は未充足11・保留1の未実行です。[条件の取り込み点検](output/function-coverage.md)とダッシュボード「機能条件の取り込み点検」から、条件の対応先と仕様の判定・未実施の確認計画へ辿れます。対応は実装の充足を意味しません。
- 別紙1の全57業務行のL1〜L3・対象者記号・画面IDを[列の監査](output/business-context-audit.md)へ転記しました。電話の2業務を目録に追加し、55行のL3説明を照合し、54行を受入条件へ対応づけ、検索の「患者番号等」の1行は解釈待ちに残しました。QR読取からの起動と期限後の再起動をSPEC-R148/149に追加し、未充足1・保留1の未実行で管理します。ダッシュボード「機能条件の取り込み点検」の「業務・対象者・画面列の転記と残る照合」から確認できます。対象者欄の〇は閲覧権限を意味しません。「業務説明と受入条件・実装判定」から対応先の受入条件と判定へ、「業務説明の未照合・解釈待ち」からDEC-27へ進めます。
- WP-20-03の抽出済み130条件の分解と、WP-20-07の別紙1の列転記は完了しました。WP-20-08のL3説明の初回照合も実施しました。WP-20-06で公開8資料を初回照合しました。当面の3目標の全件完了ではありません。
- 別紙2の3ページを41監査項目へ分け、33項目を受入条件へ対応、実搬送との接点1項目を解釈待ち、出動・架電・受電3項目をシステム外、4項目を図の記法として保持しました。電話での共通患者番号の照合と実搬送への引き継ぎをSPEC-R150/151へ追加し、未充足1・保留1の未実行で管理します。全84件の人による確認計画は未実施です。[業務フローの照合](output/flow-audit.md)とダッシュボード「業務フローの取り込み点検」から、原図の位置・対応仕様・判定・DEC-30の判断待ちへ辿れます。WP-20-09は初回照合を完了し、全資料監査は継続中です。
- 別紙5の簡易ガイド全4ページを43項目へ分け、28項目を仕様へ対応、3項目を解釈待ち、12項目を画面・機種の例や参考情報として保持しました。登録後編集の制約・電話訂正・回答の参照・利用不能時の切替・手動更新・任意項目の省略をSPEC-R152〜157に追加し、未充足5・保留1の未実行で管理します。[簡易ガイドの照合](output/guide-audit.md)とダッシュボード「簡易ガイドの取り込み点検」から確認できます。WP-20-10の初回照合は完了し、84件の人による確認計画は未実施です。
- 報告書第4章（43〜49ページ）の59項目を、現行対応3・詳細判断待ち1・将来案37・観察/参考18へ整理しました。無操作24時間後の再認証と救急隊による受入確定登録の禁止をSPEC-R158/159へ追加し、未充足・未実行としました。[報告書の照合](output/report-audit.md)とダッシュボード「報告書の現状・将来案の点検」から確認できます。WP-20-11は完了しました。
- 報告書の冒頭・第1/2章（1〜11ページ）の55項目を現行5・将来6・目的12・事業記録15・観察8・参考9へ整理しました。現行5項目は既存7仕様へ対応しています。[目的・実施条件の照合](output/report-foundation.md)とダッシュボード「報告書の目的・実施条件の点検」から確認できます。WP-20-12は完了し、報告書全49ページは初回照合済みで、仕様書案も初回照合済みです。
- 報告書第3章12〜19ページの74項目を現行3・目的13・事業記録43・参考15へ整理し、現行3項目を既存5仕様へ結びました。地域の条件・参考人口・参加実績と、過去の開始チェック9行の「〇」を現在の業務制約・実行済みと区別します。[地域選定・開始準備の照合](output/report-preparation.md)とダッシュボード「報告書の地域選定・開始準備の点検」で確認できます。WP-20-13は完了しました。
- 報告書第3章20〜22ページの40項目を現行6・目的8・将来4・事業記録9・参考13へ整理し、現行6項目を既存4仕様へ7対応で結びました。電話合意後の確定・個人情報表示、今回の期待と将来連携、端末・MDMの過去記録を区別します。[実証業務・端末条件の照合](output/report-operation.md)とダッシュボード「報告書の実証業務・端末条件の点検」で確認できます。WP-20-14は完了し、23〜30ページはWP-20-15で照合し、31〜42ページもWP-20-16で照合しました。
- 報告書31〜42ページのアンケートを49記録・76値・82監査項目へ整理し、全49ページの初回照合を終えました。[照合一覧](output/report-survey.md)とダッシュボード「報告書のアンケートの点検」で質問・役割・掲載値・比較先の現在判定を確認できます。
- [残作業見積もり](output/work-estimates.md)をWPに対応するYAMLから生成します。進捗ダッシュボードでも実作業の残量・着手時の幅・検証待ち・重複除外・未確定範囲を確認できます。
- 報告書23〜30ページの115項目（事業記録18・観察58・将来21・目的1・参考17）と公表値55件を照合しました。分母が異なる割合、月次集計と日次平均、調査方法・役割別の意見を区別し、未記載条件を補完しません。[効果測定・現地意見の照合](output/report-effect.md)とダッシュボード「報告書の効果測定・現地意見の点検」で確認できます。WP-20-15は完了し、現行仕様の採用対応・追加・判定変更はありません。
- 実験データは架空データに限定します。実運用システムの構築・本番接続はこの段階に含めません。

## 配置

| 場所 | 役割 |
|---|---|
| [PLAN.md](PLAN.md) | 計画、判断方針、到達点 |
| [sources/README.md](sources/README.md) | 資料の一覧と取扱い |
| `sources/originals/` | ダウンロードした原資料 |
| `sources/download-manifest.json` | 取得時の URL・時刻・バイト数・SHA-256 の記録 |
| `catalog/sources/` | YDE で編集・参照する資料台帳 |
| `catalog/fragments/`・`catalog/specifications/`・`catalog/items/` | 資料箇所、仕様、業務・画面・役割の目録 |
| `planning/work-packages/` | 目標・工程・具体作業の親子関係、状態、到達点、次の作業、根拠、完了条件 |
| `.yde/reports/planning/`・`output/progress.md` | 進捗レポートの定義と生成結果 |
| `.yde/schemas/`・`.yde/views/` | 台帳の定義と表示 |
| `data/` | 運用マスタ1（医療圏2・救急隊1・医療機関2・救急隊番号1・病院番号3・ユーザー台帳1・QRレコード1）、搬送事案1、読取不能な模擬画像 |
| `assurance/` | 対応、差異、判断、シナリオ、実行証跡 |
| `assurance/capabilities/`・`output/operation-traceability.md` | ダッシュボードの操作・閲覧と要求仕様の対応原本、YDE生成の一覧 |
| `assurance/gaps/`・`output/gap-response-plan.md` | 差異の理由・代替・再評価条件と確認先、YDE生成の一覧 |
| `catalog/draft-audit/`・`output/draft-audit.md` | 仕様書案の原文・対応先、公開資料のページ確認、判断待ちと確認先 |
| `catalog/flow-audit/`・`output/flow-audit.md` | 別紙2の処理・分岐・図注と受入条件、実業務との接点の判断待ち |
| `catalog/report-audit/`・`output/report-foundation.md`・`output/report-preparation.md`・`output/report-operation.md`・`output/report-effect.md`・`output/report-audit.md` | 報告書の現行条件・目的・事業記録・将来案と仕様への対応・比較、照合範囲別のYDE生成一覧 |
| `catalog/survey-questions/`・`catalog/survey-values/`・`output/report-survey.md` | 質問・役割・掲載形式・原値・未記載条件と現在の評価の比較 |
| `planning/estimates/`・`planning/estimate-baselines/`・`output/work-estimates.md` | WPごとの着手時と残量、重複除外・検証待ち・判断待ちの前提 |
| `catalog/report-measurements/` | 公表された55値と期間・対象集団・単位・分母参照・未記載条件。観測値を現在の実績へ転用しない |
| `catalog/business-contexts/`・`output/business-context-audit.md` | 別紙1の業務行・列の転記と受入条件への対応・解釈待ち、YDE生成の一覧 |
| `catalog/function-reviews/`・`catalog/function-conditions/`・`output/function-coverage.md` | 原行の点検範囲と条件ごとの処置、YDE生成の一覧 |
| `catalog/er/`・`output/er-mapping.md` | ER図のデータ単位・代表項目・関係線と、YDE生成の対応表 |
| `assurance/reviews/` | 人による確認計画の原本。実施者・環境・手順・期待結果・残す証跡。実行記録ではない |
| `assurance/tests/`・`assurance/behavior/` | 検証の順序・入力・期待値・状態遷移と版照合のYAML原本 |
| `assurance/projections/` | CLI結果から比較値を取り出すYDEの変換定義 |
| `scripts/run_checks.py` | 作業コピーでのCLI実行・比較・証跡記録を行う共通ランナー |
| `.yde/reports/assurance/`・`output/verification.md` | 検証一覧の定義と生成結果 |

業務モデルの定義は `.yde/schemas/business/` と `.yde/views/business/` に置いています。
業務と仕様の対応をまとめるダッシュボードは `.yde/views/assurance/care-dashboard.yaml` に置き、両方を参照します。
`generate --model --scope business` で、カタログ・作業管理を含まない10エンティティの生成入力を取り出せます。アプリ生成は後続です。

## 開き方と確認

YDE の「ワークスペースを開く」で、この `labs/emergency-care-platform` フォルダを選びます。
最初のダッシュボードは「搬送調整の業務」です。登録・搬送調整・回答・マスタ保守をここから実行できます。
上部のダッシュボード選択から「仕様・業務モデル・差異」「プロジェクトの進捗」にも切り替えられます。

1. 「患者・マスタの新規登録」で、`PF-01` 行の「⋯」（操作）から「患者情報を登録する（模擬）」を実行します。救急隊を `TEAM-01`、SMS番号を `00000000000` または `+` に指定します。医療圏 `AREA-01` のみを選ぶと、病院1の2番号だけが病院への通知先になります。`+` は救急隊への通知だけを省きます。
2. 「搬送先調整中 — 回答・受入確定」で事案の操作メニューから確定操作を開きます。電話確認をしていない入力では拒否され、確認済みの申告では状態と搬送先が変わることを確認します。
3. 「医療機関通知先の更新・削除」などの区画で、対象行の「⋯」から更新・削除を試します。新規登録は同じ登録入口の `PF-01` から行います。「通知の模擬記録」で通知内容を確認できます。
4. 同じダッシュボードの下部「要求仕様との対応」で「操作・閲覧と要求仕様」を開きます。`CAP-A04`（受入確定）から対応する要求 `SPEC-R07` へ進み、出典箇所を辿れます。仕様側にも「この仕様に対応する操作・閲覧」を表示します。
5. 「仕様・出典・評価を辿る」では、同じ行で `AS-R07` の判定と `GAP-01` を確認できます。電話合意の申告と、実際の通話・本人確認の違いが残っています。「仕様・業務モデル・差異」へ切り替えて全仕様を見ることもできます。

具体的な操作手順と画面確認の範囲は[業務ダッシュボード](assurance/DASHBOARD.md)を参照してください。
ユーザー・QRの追加保守は同文書の[ユーザー台帳とQRレコードを保守する](assurance/DASHBOARD.md#ユーザー台帳とqrレコードを保守する)から試せます。付属SVGは画像参照の動作確認用で、QRコードではありません。
時間条件は同文書の[時間条件を指定して確認する](assurance/DASHBOARD.md#時間条件を指定して確認する)から試せます。
差異の分類と確認先は、同文書の[差異の確認計画を管理する](assurance/DASHBOARD.md#差異の確認計画を管理する)から確認・編集できます。
[操作・閲覧と要求仕様の対応表](output/operation-traceability.md)もYAML原本から生成しています。要求への対応、実験用の追加、残る制限を記載し、判定は既存の適合評価を参照します。

年齢・性別・JCS/GCSの資料照合は `DEC-08` に記録しました。年齢の基準日・閏日の扱い、全選択肢、GCSの各桁の規則は未確定です。実験上の条件は `DEC-05/06`、残る差異は `GAP-09` に記録しています。
初期状態と履歴は登録操作内で明示し、確定・取り下げはLifecycleで実行します。この結合上の制約は `GAP-08` に残しています。

操作を適用するとこのワークスペースの架空データが変わります。原本を保持して試す場合は、下の受入検証を使うかフォルダをコピーして開いてください。

リポジトリのルートから CLI でも確認できます。

```powershell
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE '.gradle'
.\yde.cmd validate labs/emergency-care-platform
.\yde.cmd view labs/emergency-care-platform source-catalog
.\yde.cmd view labs/emergency-care-platform work-plan
.\yde.cmd view labs/emergency-care-platform progress-dashboard
.\yde.cmd view labs/emergency-care-platform care-dashboard
.\yde.cmd view labs/emergency-care-platform capability-specifications
.\yde.cmd view labs/emergency-care-platform assurance-dashboard
```

## 受入検証と証跡の更新

検証内容の原本はYAMLです。[検証一覧](output/verification.md)から各手順へ辿れます。
YDEでは「検証スイートの一覧」「検証手順と期待値」を開き、入力・比較する値・期待値を編集できます。
実行方式と変更手順は[検証管理](assurance/VERIFICATION.md)を参照してください。

初回はリポジトリのルートでCLIと作業用Python環境を用意します。共通ランナーのYAML読込にはPyYAMLを使います。

```powershell
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE '.gradle'
.\gradlew.bat :cli:cliDist --console=plain
py -3 -m venv scratchpad/emergency-care-checks/venv
& scratchpad/emergency-care-checks/venv/Scripts/python.exe -m pip install -r labs/emergency-care-platform/scripts/requirements.txt
```

原本を編集した後は一覧を再生成し、全スイートを実行します。

```powershell
.\yde.cmd report labs/emergency-care-platform work-progress --out output/progress.md
.\yde.cmd report labs/emergency-care-platform verification-catalog --out output/verification.md
.\yde.cmd report labs/emergency-care-platform operation-traceability --out output/operation-traceability.md
.\yde.cmd report labs/emergency-care-platform gap-response-plan --out output/gap-response-plan.md
.\yde.cmd report labs/emergency-care-platform external-baselines --out output/external-baselines.md
.\yde.cmd report labs/emergency-care-platform patient-input-mapping --out output/input-field-mapping.md
.\yde.cmd report labs/emergency-care-platform screen-contracts --out output/screen-contracts.md
.\yde.cmd report labs/emergency-care-platform er-mapping --out output/er-mapping.md
.\yde.cmd report labs/emergency-care-platform function-coverage --out output/function-coverage.md
.\yde.cmd report labs/emergency-care-platform business-context-audit --out output/business-context-audit.md
.\yde.cmd report labs/emergency-care-platform flow-audit-report --out output/flow-audit.md
.\yde.cmd report labs/emergency-care-platform guide-audit-report --out output/guide-audit.md
.\yde.cmd report labs/emergency-care-platform report-audit-report --out output/report-audit.md
.\yde.cmd report labs/emergency-care-platform report-foundation-report --out output/report-foundation.md
.\yde.cmd report labs/emergency-care-platform report-preparation-report --out output/report-preparation.md
.\yde.cmd report labs/emergency-care-platform report-operation-report --out output/report-operation.md
.\yde.cmd report labs/emergency-care-platform report-effect-report --out output/report-effect.md
.\yde.cmd report labs/emergency-care-platform report-survey-report --out output/report-survey.md
.\yde.cmd report labs/emergency-care-platform work-estimate-report --out output/work-estimates.md
& scratchpad/emergency-care-checks/venv/Scripts/python.exe labs/emergency-care-platform/scripts/run_checks.py --output scratchpad/emergency-care-checks/replay.json
& scratchpad/emergency-care-checks/venv/Scripts/python.exe labs/emergency-care-platform/scripts/run_checks.py --check-evidence scratchpad/emergency-care-checks/replay.json
```

検証はスイートごとに新しい作業コピーを作り、業務操作・進捗・状態遷移・仕様への紐づけ・入力規則の境界を確認します。原本の架空データは変更しません。
CLIで同じ定義の計画・適用・ビュー解決を検証します。GUIでは登録入口と、受入確定・取り下げ後の一覧更新を意味ツリーで確認しました。
依頼者によるダッシュボード確認は `DEC-09` に記録しました。個々の全入力・全操作や要求仕様全体の受入完了を意味しません。実SMS・認証は接続しません。
失敗時も`result: failed`の証跡を残します。検証中に原本が変わった場合も成功とは記録しません。

新しい証跡は旧記録を残して別名で保存し、`assurance/runs/`と評価側の参照を更新します。版が一致しない証跡を現在の充足根拠にしません。
過去の[入力・通知・マスタの確認記録](assurance/EXPANSION.md)、[代表モデルの確認記録](assurance/PILOT.md)、[進捗管理の確認記録](assurance/evidence/progress-01.json)は当時の記録として保持しています。

外部基準の取得版・採用判断・確認先は[外部基準一覧](output/external-baselines.md)で確認できます。YDEでは「仕様・業務モデル・差異」の「外部基準の版・適用判断」から開きます。`SPEC-R64`の詳細からも4件へ逆引きできます。2025-02-16時点の公開版からラボの適用版・範囲を3件確定しました。STD-02は公開根拠が足りず未完了です。実証当時の契約における採用や全条項の準拠は未確認です。
