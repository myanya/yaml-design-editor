# 救急医療情報連携プラットフォームの業務モデル

厚生労働省の[実証実施報告書・仕様書案の公開資料](https://www.mhlw.go.jp/stf/newpage_69814.html)を起点に、仕様カタログと実行できる YDE 業務モデルを作るワークスペースです。
当面の到達点は、仕様・業務モデル・確認結果・未実現事項を相互に追跡できることです。

[作業計画](PLAN.md)に、実施順序、成果物、完了条件、将来の機械生成への受け渡しをまとめています。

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

## 現在の範囲

- 公開 PDF と掲載ページを保存し、出典とハッシュを記録しています。
- PDF全87ページの所在と別紙1の全55機能行を台帳へ取り込み、業務・画面・役割の目録を用意しています。
- 43件の末端仕様に受入条件を付け、原機能行・分解済みの親仕様と区別して対応・判定・差異を管理します。
- 登録、受入可否の回答・変更、電話合意後の確定、取り下げ・再調整をYAMLの操作とLifecycleで実行できます。
- 患者の入力項目、登録時年齢の暫定計算、医療圏別の通知先選定、他院への確定・取り下げ通知の模擬記録、医療機関・通知先のマスタ保守を追加しています。
- 資料の細目・図注の読み合わせ、全仕様の分解、入力項目・運用支援への展開は継続中です。当面の3目標の全件完了ではありません。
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
| `data/` | 運用マスタ1（医療圏2・救急隊1・医療機関2・救急隊番号1・病院番号3）と搬送事案1の架空データ |
| `assurance/` | 対応、差異、判断、シナリオ、実行証跡 |
| `scripts/verify.py`・`scripts/check_evidence.py` | 作業コピーでの受入検証と証跡の版照合 |
| `scripts/verify_progress.py` | 進捗の集計・階層・完了条件と生成レポートの検証 |

業務モデルの定義は `.yde/schemas/business/` と `.yde/views/business/` に置いています。
`generate --model --scope business` で、カタログ・作業管理を含まない8エンティティの生成入力を取り出せます。アプリ生成は後続です。

## 開き方と確認

YDE の「ワークスペースを開く」で、この `labs/emergency-care-platform` フォルダを選びます。
最初のダッシュボード「仕様・業務モデル・差異」から、整理状況、代表仕様の判定、残る差異を開けます。

1. 「仕様カタログ」で `SPEC-R07` を開き、電話後の確定という要求から出典箇所をたどります。
2. 「仕様とモデルの対応」で `AS-R07` を開き、モデルの前提・証跡・`GAP-01` を確認します。電話合意の申告と、実際の通話・本人確認の違いが残っています。
3. 「搬送先調整中」で `PA-000001` の操作メニューから確定操作を開きます。電話確認をしていない入力では拒否され、確認済みの申告では状態と搬送先が変わることを確認します。
4. `data/masters/platform.yaml` の `PF-01` を選び、「患者情報を登録する（模擬）」を実行します。救急隊を `TEAM-01`、SMS番号を `00000000000` または `+` に指定します。医療圏 `AREA-01` のみを選ぶと、病院1の2番号だけが病院への通知先になります。`+` は救急隊への通知だけを省きます。
5. 「医療機関通知先」などのマスタ一覧から更新・削除を試します。新規登録は `PF-01` の操作から行います。「通知の模擬記録」で通知内容を確認できます。

年齢の基準日・閏日の扱い、性別・JCSの選択肢、GCSの各桁の規則は確認待ちです。実験上の条件は `DEC-05/06`、残る差異は `GAP-09` に記録しています。
初期状態と履歴は登録操作内で明示し、確定・取り下げはLifecycleで実行します。この結合上の制約は `GAP-08` に残しています。

操作を適用するとこのワークスペースの架空データが変わります。原本を保持して試す場合は、下の受入検証を使うかフォルダをコピーして開いてください。

リポジトリのルートから CLI でも確認できます。

```powershell
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE '.gradle'
.\yde.cmd validate labs/emergency-care-platform
.\yde.cmd view labs/emergency-care-platform source-catalog
.\yde.cmd view labs/emergency-care-platform work-plan
.\yde.cmd view labs/emergency-care-platform progress-dashboard
.\yde.cmd view labs/emergency-care-platform assurance-dashboard
```

## 受入検証と証跡の更新

リポジトリのルートで実行します。Pythonの外部パッケージは不要です。

```powershell
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE '.gradle'
.\gradlew.bat :cli:cliDist --console=plain
py -3 labs/emergency-care-platform/scripts/verify.py --output scratchpad/emergency-care-checks/replay.json
py -3 labs/emergency-care-platform/scripts/check_evidence.py
py -3 labs/emergency-care-platform/scripts/verify_progress.py --output scratchpad/emergency-care-checks/progress-replay.json
```

検証は作業コピーに対して搬送調整、入力境界、通知先選定、マスタ保守、状態と搬送先の整合性、ビュー・生成入力・判定台帳の負例を確認します。ステップ数と結果は最新の確認記録に記載しています。
元の架空データは変更しません。GUIの表示・操作は未確認で、CLIで同じ定義の計画・適用・ビュー解決を検証しています。
画面配置などの個人状態 `.yde/state/` はコピーしません。検証中にモデル・カタログ・検証スクリプトが変わった場合は証跡の保存を止めます。

`check_evidence.py` は、モデル・初期データ・カタログ・検証スクリプト・資料取得記録のハッシュと、各原資料のSHA-256を確認します。
テキストのハッシュは改行をLFに正規化し、原資料は取得したバイト列のまま照合します。
変更後に不一致となった証跡を現在の適合根拠として使わず、該当評価を未評価に戻して再実行してください。YDEのビューだけでは証跡の鮮度を自動更新しません。

新しい実行証跡は旧記録を残して別名で保存し、`assurance/runs/` の実行記録と評価側の参照を更新します。
現在の記録と残作業は[入力・通知・マスタの確認記録](assurance/EXPANSION.md)を参照してください。
過去の[代表モデルの確認記録](assurance/PILOT.md)と[準備記録](planning/PREPARATION.md)は当時の記録として保持しています。

進捗管理の検証は作業コピーで状態を変更し、工程・目標の内訳への反映、親子の辿り方、不正な完了や階層の拒否、レポートの一致を確認します。
計画のハッシュは業務モデル・カタログと別に保存します。[進捗管理の確認記録](assurance/evidence/progress-01.json)はその版の結果で、変更後は再実行します。
GUIの表示・クリック操作は未確認です。ここでの確認はCLIでのビュー解決までです。
