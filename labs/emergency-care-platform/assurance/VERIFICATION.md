# 検証内容をYDEで管理する

検証の原本はYAMLです。YDEのスキーマで編集・参照・検証し、一覧は`verification-catalog`レポートから生成します。
業務ルール、制約、操作、状態遷移の実行は既存のYDEを使います。今回YDE本体は変更していません。

## 原本と担当

| 原本 | 担当する内容 |
|---|---|
| [business.yaml](tests/suites/business.yaml) | 旧業務検証の96回のCLI、各期待値、負例の復元後の検証 |
| [progress.yaml](tests/suites/progress.yaml) | 旧進捗検証の16確認項目を具体的なCLI手順に分解 |
| [lifecycle.yaml](tests/suites/lifecycle.yaml)・[care.yaml](behavior/care.yaml) | 確定・取り下げの初期条件、遷移前後と判定の期待値 |
| [dashboard.yaml](tests/suites/dashboard.yaml) | 業務ダッシュボードの区画と操作対象、適用後の一覧の更新、拒否時の無変更 |
| [traceability.yaml](tests/suites/traceability.yaml) | 全操作・閲覧から要求仕様への対応、仕様からの逆引き、参照切れ等の負例、対応表の再生成 |
| [input-rules.yaml](tests/suites/input-rules.yaml) | 入力規則の資料照合に伴う日付・文字形式の境界と、未制限の選択肢・EVM各桁を区別した検証 |
| [support.yaml](tests/suites/support.yaml) | 医療機関ユーザー台帳・QRレコードの保守、所属中の病院削除拒否、参照先・画像の不備を拒否した際の無変更 |
| [cli-result.yaml](projections/cli-result.yaml) | CLIの結果から通知・保存値・ビュー行を取り出すYDE変換 |
| [business-result.yaml](projections/business-result.yaml) | 業務比較の値と生成スキーマの所在を抽出し、定義全文を比較履歴に蓄積しないYDE変換 |
| [time-result.yaml](projections/time-result.yaml) | 時間区画・画像の参照元・登録履歴を比較するYDE変換 |
| [time-control.yaml](tests/suites/time-control.yaml) | 画像10分・事案48時間の37手順。秒・月・年・閏日境界、拒否時の無変更と原本保持 |
| [gap-management.yaml](tests/suites/gap-management.yaml) | 22差異・要求127組の逆引き、分類と根拠の必須、評価との一致、結合制約、確認計画の生成を扱う22手順 |
| [dashboard-result.yaml](projections/dashboard-result.yaml) | 連続するダッシュボード検証で比較する対象ID・操作・保存値を保持するYDE変換 |
| [external-standards.yaml](tests/suites/external-standards.yaml) | 4基準の確認待ち状態・要求からの逆引き・一覧再生成・採用と対象外の合意条件を検査する13手順 |
| [input-mapping.yaml](tests/suites/input-mapping.yaml) | 患者入力20項目の構造・参照、業務モデルの入れ子の保持先、原画面と要求からの逆引き、一覧生成、欠落・矛盾の拒否を12手順で確認 |
| [screen-contracts.yaml](tests/suites/screen-contracts.yaml) | 14画面契約の条件違い・データ段階・逆引き・一覧生成・表示と遷移の矛盾を13手順で検査 |
| [list-contracts.yaml](tests/suites/list-contracts.yaml) | 一覧・検索・回答状況の逆引き、再生成、回答項目の参照と表示矛盾を検査する8手順 |
| [action-contracts.yaml](tests/suites/action-contracts.yaml) | 確認画面・実行ボタン・表記保留・共通の戻り/エラーの逆引きと生成、操作参照と判断項目の不備を検査する9手順 |
| [policy.yaml](tests/policy.yaml) | 全実行の対象、版照合の対象、原資料のハッシュ照合 |

`assurance/reviews/`は人による未実施の確認計画です。担当・環境・手順・期待結果・証跡欄をYAMLで管理します。スイートが検査するのは構造・参照・逆引きであり、操作・訓練を実施した証跡にはしません。全51計画を`verification-catalog`へ生成し、版照合にも含めます。

`assurance/scenarios/`は仕様に結び付いた受入シナリオの概要です。`verification`参照から実行スイートへ辿れます。
具体的な入力と期待値はスイートの`steps`に置き、旧Pythonの何番目から移したかを`legacy`に残しています。

`scripts/run_checks.py`は共通の実行処理です。作業コピー、CLI呼出し、値の比較、ファイルの照合、証跡記録を担当します。
期待する拒否を指定した手順では、終了コード・`ok: false`に加え、YDEの`schemaErrors`も拒否結果として照合します。拒否の指定がない手順のスキーマ不備は失敗です。正常な検証を拒否と誤認しないことは検証器の負例で確認します。
患者や病院のID、通知ルール、具体的な入力値・期待値をPythonへ書きません。値の抽出と進捗の計算はYDE変換に置きます。
旧3ファイルはこのランナーを呼ぶ互換入口だけになりました。旧版の証跡を厳密に再現する場合は、その記録時点のGit版を使います。

## 手順の書き方

各スイートは独立した初期コピーから始め、`steps`の順に実行します。
`command`・`args`・`params`がYDEの命令と入力、`checks`が比較です。

```yaml
- id: CHECK-EXAMPLE
  title: 初期データに検証エラーがない
  source: assurance/tests/suites/business.yaml
  command: validate
  checks:
  - title: エラー件数
    path: [current, raw, errors]
    operator: equals
    expected: 0
```

`path`はキー・配列の添字を順に並べます。欠落した値は失敗で、nullや空配列と区別します。
`expected`は固定の期待値、`expectedFrom`は先行手順の結果などから取り出す期待値です。どちらか一方を指定します。
比較は完全一致、順不同の配列一致、最小件数、要素数、各要素の一致などです。順不同の比較でも重複数を確認します。
複雑な抽出・計算には`project`と`rules`にYDEの変換定義を書き、`projected`から比較します。Python式は受け付けません。
ダッシュボードの連続検証は専用の変換で必要な比較値だけを保持し、過去の全画面出力の蓄積による読込上限超過を避けます。比較条件は維持し、CLI失敗・解決エラーは変換前にも共通ランナーで検出します。
CLI呼出し前に前回の出力ファイルを取り除き、出力ファイルを作らない拒否でも過去の結果を読みません。実行順をダッシュボードから業務へ移す全件検証で、スイート間の出力再利用も確認します。

`prepare`は作業コピーへ適用するYDE変更セット、`restore`は原本から戻すファイルです。負例を原本へ保存しません。
`rejection`には拒否理由、`unchanged`には拒否や無操作時に変更してはいけないファイルのglobを書きます。
`sameFiles`は生成結果と保存済みファイルの一致、`texts`は見出し・行の出現回数の確認に使います。
正常終了だけを要求するビュー解決などでは`checks`を空にできます。失敗・スキーマエラーは共通処理が検出します。

任意型の入力・変換ひな型の内部まで、台帳のスキーマだけで検証できるわけではありません。
操作入力はYDEの操作計画、変換はYDEの変換読込、状態遷移は標準シナリオ検証が実行時に検査します。

## 状態遷移の確認範囲

`behavior-scenarios`は各ケースを同じ初期データから独立に計画し、変更を保存しません。
今回の標準シナリオは確定と取り下げの2遷移です。連続操作は業務スイートで確認します。
登録操作の受け手は`PF-01`であり、Lifecycle入口との結合の差異は`GAP-08`に残ります。
登録時の状態・履歴は業務スイートの期待値で確認します。未実行の遷移や未実装の要求を充足に変更しません。

## 変更と実行記録

1. YDEでYAML原本を更新し、ワークスペース検証を行います。
2. `work-progress`・`verification-catalog`・`operation-traceability`・`gap-response-plan`・`external-baselines`・`patient-input-mapping`・`screen-contracts`のレポートを再生成します。生成Markdownは直接編集しません。
3. [READMEのコマンド](../README.md#受入検証と証跡の更新)で全スイートを実行します。`--suite`を付けた部分実行は全件の証跡として扱いません。
4. 成功した証跡の版を`--check-evidence`で照合し、別名で保存します。実行記録と適合評価の参照を更新します。

証跡には手順ID、実測値と期待値、比較結果、CLI結果のハッシュ、YDE版、原本・検証定義・ランナーのハッシュを保存します。
版照合には操作・仕様の対応台帳に加え、差異台帳も含めます。差異の説明を変更した場合も、保存済み証跡との不一致として扱います。
原資料は取得時のバイト列、テキストはLFへ正規化して照合します。失敗した手順も`failed`として保存します。
鮮度の判定は共通ランナーで行います。YDEのビューだけで外部ファイルのハッシュ更新を監視する機能は追加していません。

検証管理の導入は目標3 → WP-50 → [WP-50-06](../planning/work-packages/WP-50-06.yaml)、業務ダッシュボードの追加は目標2 → WP-30 → [WP-30-05](../planning/work-packages/WP-30-05.yaml)です。
操作と要求の紐づけは [WP-50-07](../planning/work-packages/WP-50-07.yaml)、入力規則の資料照合は [WP-40-02](../planning/work-packages/WP-40-02.yaml) で管理します。未制限の値が保存されることを確認した手順はモデルの制限を示す記録であり、要求の充足や臨床上の妥当性の証明には使いません。
CLIの証跡はGUIの表示・クリック操作、実SMS・通話・認証の確認を含みません。画面の確認範囲は[業務ダッシュボード](DASHBOARD.md#検証の原本と記録)に分けて記録しています。

## 現在の実行記録

[RUN-YAML-13](runs/RUN-YAML-13.yaml)と[実行証跡](evidence/yaml-tests-13.json)に、304手順と検証処理の負例5ケースの成功を記録しました。
内訳は業務97手順、進捗・検証管理26手順、標準状態遷移1手順（2ケース）、業務ダッシュボード21手順、操作と要求の追跡13手順、入力規則6手順、ユーザー・QR保守26手順、時間条件37手順、差異管理22手順、外部基準13手順、入力対応12手順、画面契約13手順、一覧対応8手順、操作画面9手順です。未実行のLifecycle登録入口1遷移も期待値として残しています。
受け手PF-01を必要とする登録操作は、業務ダッシュボードの登録入口でPF-01を選んで実行します。共通操作として対象を省略することはできません。
画面の証跡は[dashboard-ui-01.json](evidence/dashboard-ui-01.json)です。登録入口と、確定・取り下げの適用・一覧更新を意味ツリーで確認し、未確認の画面操作を区別しています。

既存117件の判定値と実行状態を維持し、再実行した39件を今回の証跡へ対応づけました。画面条件7仕様を未充足・未実行で加え、全124件の内訳は充足18・部分充足21・未充足62・保留8・未評価15です。人による確認計画は51件とも未実施で、うちユーザビリティ・導入支援の15仕様は未評価です。SPEC-R26の取り下げボタン表記は保留、DEC-04は提案中、SPEC-R87の共通エラーは未評価を維持しています。台帳・参照・レポートの構造検証は、専用画面・表示連動・実通話・実端末の操作・原文表記の採用合意・運用の実績ではありません。[RUN-YAML-01](runs/RUN-YAML-01.yaml)・[RUN-YAML-02](runs/RUN-YAML-02.yaml)・[RUN-YAML-03](runs/RUN-YAML-03.yaml)・[RUN-YAML-04](runs/RUN-YAML-04.yaml)・[RUN-YAML-05](runs/RUN-YAML-05.yaml)・[RUN-YAML-06](runs/RUN-YAML-06.yaml)・[RUN-YAML-07](runs/RUN-YAML-07.yaml)・[RUN-YAML-08](runs/RUN-YAML-08.yaml)・[RUN-YAML-09](runs/RUN-YAML-09.yaml)・[RUN-YAML-10](runs/RUN-YAML-10.yaml)・[RUN-YAML-11](runs/RUN-YAML-11.yaml)・[RUN-YAML-12](runs/RUN-YAML-12.yaml)と旧証跡も当時の記録として保持しています。

外部基準4件の取得版・採用判断を管理し、全件確認待ちを保持しました。採用・対象外の模擬はテストのコピー内だけで行っています。元の9資料と追加9ファイルは取得記録のSHA-256で検証し、版照合には追加取得記録と取得失敗記録も含めています。本文・分冊の未取得と全条項の未照合は[基準一覧](../output/external-baselines.md)で確認できます。

患者入力の17項目・3制御は[入力対応表](../output/input-field-mapping.md)で追跡し、18件の保持先をYDEが展開した業務モデルと照合しました。原画面13件の14条件と6件の実行ボタン対応を[画面対応表](../output/screen-contracts.md)で管理します。画面を開く遷移・業務の実行・前画面への復帰を区別し、原文・表記判断・患者/自院/回答の文脈を保持しました。取り下げの原文を確定操作へ読み替えず、戻り時の保存効果や固定の遷移先を捏造していません。保持先や操作への対応は要求の充足や原画面の再現とは別です。操作・閲覧と要求は198組、差異と要求は127組で、追加7仕様はGAP-03と未実施の確認計画へ対応づけています。
