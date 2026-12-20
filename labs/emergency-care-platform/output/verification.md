# 検証内容の一覧

この文書はYDEの検証スイート・手順のビューから生成しています。直接編集しません。
入力・期待値の原本はリンク先のYAMLです。期待値数は比較の数であり、網羅率や仕様の一致率ではありません。
初期検証、拒否時の無変更、生成ファイルの一致、原資料と版の照合は共通ランナーでも確認します。

## スイート

| スイート | 手順数 | 確認範囲と限界 |
|---|---:|---|
| TEST-ACCESS-CONTRACTS ログイン・再設定・ポリシーの画面条件 | 12 | 12手順で既存認証仕様・入口/公開画面・未実施計画を逆引きし、段階と参照の矛盾を拒否する。実認証・再設定メール・セッション失効や公開画面の動作を実行した証跡ではない。 |
| TEST-ACTION-CONTRACTS 回答・確定・取り下げ画面と実行ボタンの対応 | 9 | 9手順で確認画面・実行ボタン・共通の戻り/エラーの逆引きと再生成を確認し、閲覧への誤参照・表記判断の欠落・未知状態を拒否する。実画面やボタン文言の採用判断の証跡ではない。 |
| TEST-ASSESSMENT 全対象の適合判定と人による確認の保留 | 14 | 評価原本と判断の照合を検証する。利用者の課題や導入施策の実施結果は記録しない。 |
| TEST-BASELINE-REVIEW 基準版と保留条件の確認 | 12 | 提案と判定を分け、保留27件と5親仕様の43件を確認先へつなぐ。適用合意や業務実行の代替にしない。 |
| TEST-BUSINESS 業務操作・入力・通知・マスタの検証 | 97 | 旧verify.pyの96回のCLIと期待値を移行。架空データで模擬記録を検証し、実際の通知やアクセス制御は検証しない。 |
| TEST-BUSINESS-CONTEXT 別紙1の列転記と業務説明の対応・判断待ち | 23 | 57業務行、54説明の受入条件への対応、1説明の一部対応・解釈待ち、電話2行の保持を検査する。新規2仕様は未充足1・保留1の未実行。構造検査は意味的網羅や仕様の充足の証明ではない。 |
| TEST-DASHBOARD 業務ダッシュボードの操作対象と状態更新 | 21 | ダッシュボードの各区画が既存操作の受け手を返すことと、同じ操作経路を適用した後の対象行を確認する。画面クリックの確認記録は別に残す。 |
| TEST-DRAFT-AUDIT 仕様書案と公開8資料の取り込み監査 | 15 | 資料とページ、抜粋と処置、末端仕様・評価の組、受入条件の欠落と判断待ち、ダッシュボードと一覧の再生成を確認。意味の照合はDEC-40。実端末での閲覧・位置取得は未実施。 |
| TEST-ER-MAPPING ER図のデータ・項目・関係とモデルの照合 | 19 | 8単位・28代表項目・6関係の保持先と型、逆引き、生成、原図への誤った補完と所有者の混同を19手順で検査する。全物理項目や認可の実効性の確認ではない。 原図にない追加目録を排除しないことも確認する。 |
| TEST-EXECUTION 業務モデルの実行範囲と未実行の確認先 | 10 | 実行済みと原仕様の充足を分け、複数の差異がある場合の集計・参照・再生成を検証する。 |
| TEST-FLOW-AUDIT 別紙2の処理・分岐・図注と実業務の接点 | 18 | 41監査項目の出典・位置・処置・末端仕様・判断、未実行の追加2仕様、一覧の再生成、対応の欠落・矛盾を検査する。構造検査は意味的網羅・実通話・実搬送を証明しない。 |
| TEST-FUNCTION-COVERAGE 原機能行の条件照合と処置の整合 | 25 | 55機能行の130条件を、末端仕様対応122・分解照合待ち0・将来案4・背景4として管理する。追加12仕様の判定は未充足11・保留1、すべて未実行。条件の構造・対応の検査は全原文の網羅や実装の充足の証明ではない。 |
| TEST-GAPS 差異の理由・代替・再評価計画 | 22 | 対象仕様との逆引き、分類と根拠の必須、評価と差異の一致、Lifecycle結合制約、YDEによる一覧再生成を確認する。台帳の構造検証であり外部連携・認証・非機能要求の実行確認ではない。 人による確認計画84件の証跡欄・仕様と差異の一致・実施結果との分離も検査する。 |
| TEST-GUIDE-AUDIT 簡易ガイドの指示・注記・例示と未実施の運用 | 18 | 43項目の出典・役割・表裏・処置・末端仕様と判断、追加6仕様と再起動の既知条件、逆引きと再生成、対応の欠落・矛盾を検査する。実運用や全端末の実績ではない。 |
| TEST-INPUT-MAPPING 入力項目・画面・ER図・業務モデルの対応 | 12 | 20項目の参照と業務モデルの入れ子の保持先、要求と原画面からの逆引き、YDEの一覧生成、対応の欠落・矛盾を12手順で検査する。原画面・実撮影等の実施証跡ではない。 |
| TEST-INPUT-RULES 入力規則の確定範囲と未確定の制約 | 6 | DEC-08の資料照合に基づく日付・GCS文字形式と、DEC-05/GAP-09の未確定条件を確認する。999や未確定の文字列が通る記録は臨床上の妥当性・原仕様の充足を意味しない。 |
| TEST-LIFECYCLE YDE標準の状態遷移検証 | 1 | 確定と取り下げはYDE behavior-scenariosで独立に計画・照合する。結果を保存しない。入口の登録はPF-01を受け手にするためGAP-08の制約を残し、連続業務検証で明示した初期状態・履歴を確認する。 |
| TEST-LIST-CONTRACTS 患者一覧・検索・受入可否・現在の対応状況の対応 | 8 | 8手順で逆引き・一覧生成・回答項目の定義参照と矛盾の拒否を検査する。検索・自動リロード・専用画面の実行証跡ではない。 |
| TEST-PARTICIPANT 出動場所の模擬記録と参加医療機関の閲覧条件 | 18 | 画像有無・応答の変更と未設定、通知先内外、調整中・自他院での確定、48時間の前後を架空データで照合。位置取得・地図・実認証・直接参照の拒否は含まない。 |
| TEST-PROGRESS 進捗の階層・集計・完了条件 | 26 | 旧verify_progress.pyの16確認項目。親の集計と明細の集計をYDEの異なる経路で比較し、負例を変更セットで作る。 |
| TEST-REPORT-AUDIT 報告書第4章の現状・将来案・観察と再認証条件 | 16 | 59項目の取り込み区分、左右と出典、比較参照と現行対応、未採用案の隔離、未実行の認証条件、逆引きと一覧生成を検査する。意味的網羅・実認証・報告書全体の受入を証明しない。 |
| TEST-REPORT-EFFECT 報告書の効果測定・現地意見と現在の判定の区別 | 20 | 115項目・55値、分母参照・未記載・期間/単位・将来21案・判定維持、逆引きと7区画、一覧の再生成と8負例を検証。実証データの再解析・因果効果・GUI操作の確認は含まない。 |
| TEST-REPORT-FOUNDATION 報告書の目的・実施条件と現行仕様の区別 | 15 | 冒頭・第1/2章の55項目、6種類の用途、既存7仕様の判定、逆引きと生成を確認する。期待効果・過去の日程/体制から実績・現行仕様への昇格を拒否する。資料全体の意味的網羅や実運用の受入を証明しない。 |
| TEST-REPORT-OPERATION 報告書の実証業務・端末条件と現在の実現の区別 | 17 | 20〜22ページの40項目、現行6項目と既存4仕様の7対応、凡例/将来連携/過去の端末記録の保持、逆引き・7区画・一覧生成と誤転用の拒否を確認する。実通話・認可・MDM・効率化の実現を証明しない。 |
| TEST-REPORT-PREPARATION 報告書の地域選定・開始準備と現在の仕様判定の区別 | 17 | 12〜19ページの74項目、現行3項目と既存5仕様、候補条件/実績/原記号の保持、未実行の維持、逆引き・7区画・一覧生成と誤った転用の拒否を検査する。実証・訓練の実施や全資料の意味的網羅は証明しない。 |
| TEST-REPORT-SURVEY アンケートの質問・役割・原値・条件と現在判定の分離 | 19 | アンケートの質問・役割・原値・条件と現在判定の分離。作業コピー上でYDEの検証・表示・再生成と負例を確認し、GUI操作の実施は含めない。 |
| TEST-SCREEN-CONTRACTS 画面の表示・遷移・データ段階の対応 | 13 | 17画面契約の段階と条件違い、要求と原画面からの逆引き、一覧再生成、表示/非表示・遷移条件の矛盾を13手順で検査する。専用画面や実端末操作の実施証跡ではない。 |
| TEST-STANDARDS 外部基準の版・取得状況・採用判断 | 27 | 2025-02-16のラボ基準で確定した3件と未完了1件、逆引き、一覧再生成、採用・対象外の記録と全体受入の条件を27手順で確認。適用日の異なる版・別の基準・別資料・対象業務の欠落を検出する。台帳検証を準拠実績にしない。 |
| TEST-SUPPORT 医療機関ユーザー・救急隊QRの代替モデル | 26 | 氏名・所属とQRレコードのCRUD、参照中削除、参照切れ・画像不備の拒否と無変更を確認する。付属SVGはQRではなく画像参照の検証用。認証ユーザーの発行・失効・管理者権限やQR生成読取の証明にはしない。 |
| TEST-TIME 画像10分・事案48時間の時間条件 | 37 | 時計を明示して599/600/601秒、48時間境界、月・年・閏日境界を確認する。公開範囲の非表示を認証・データ削除と数えない。 |
| TEST-TRACEABILITY ダッシュボードから要求仕様への追跡 | 13 | 全業務操作と閲覧区画を実際の定義へ照合する。未実現の条件、実験用追加、参照切れ、逆引き、YDEによる対応表の再生成を確認する。 |
| TEST-WORK-ESTIMATES WP工数の重複除外・着手時と残量・待ち時間の分離 | 10 | WP工数の重複除外・着手時と残量・待ち時間の分離。作業コピー上でYDEの検証・表示・再生成と負例を確認し、GUI操作の実施は含めない。 |

## 具体的な検証

| 手順 | YDE命令 | 期待値数 | 拒否理由 | 移行元 |
|---|---|---:|---|---|
| [CHECK-AC-001 確定の実行ボタンから代替操作・確認計画・確認画面へ逆引き](../assurance/tests/suites/action-contracts.yaml) | view | 1 | — | — |
| [CHECK-AC-002 取り下げの表記保留から対応操作と未実施計画を辿る](../assurance/tests/suites/action-contracts.yaml) | view | 1 | — | — |
| [CHECK-AC-003 共通の前画面への戻りを個別の業務操作と区別して追跡](../assurance/tests/suites/action-contracts.yaml) | view | 1 | — | — |
| [CHECK-AC-004 共通エラーを保留中の仕様と確認計画へ接続する](../assurance/tests/suites/action-contracts.yaml) | view | 1 | — | — |
| [CHECK-AC-005 原文・判断待ち・業務操作を混同せずYAMLから一覧を生成](../assurance/tests/suites/action-contracts.yaml) | report | 6 | — | — |
| [CHECK-AC-006 閲覧を実行ボタンの業務操作として指定する誤りを拒否](../assurance/tests/suites/action-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AC-007 原文の表記判断への参照漏れを拒否](../assurance/tests/suites/action-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AC-008 定義していない表記判断状態を拒否](../assurance/tests/suites/action-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AC-009 負例を復元して画面と業務操作の整合を確認](../assurance/tests/suites/action-contracts.yaml) | validate | 2 | — | — |
| [CHECK-AR-001 保留を分母に含め、部分充足は適合の分子に含めない](../assurance/tests/suites/assessment-review.yaml) | view | 2 | — | — |
| [CHECK-AR-002 種別×判定の全セルと対象156件を照合](../assurance/tests/suites/assessment-review.yaml) | view | 1 | — | — |
| [CHECK-AR-003 保留15件で理由・判断・実施計画と評価が同じ仕様を向く](../assurance/tests/suites/assessment-review.yaml) | view | 4 | — | — |
| [CHECK-AR-004 仕様・業務モデル・差異から内訳と保留計画へ進める](../assurance/tests/suites/assessment-review.yaml) | view | 7 | — | — |
| [CHECK-AR-005 判定と種別の集計を同じ原本から再生成](../assurance/tests/suites/assessment-review.yaml) | report | 1 | — | — |
| [CHECK-AR-006 未評価を残したまま全件点検の完了を維持できない](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-007 点検を再開した状態では未評価を保持できる](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-008 完了判定の基準版参照を消す誤りを検出](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-009 判断を記録済みに変えて次の確認だけ外す誤りを検出](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-010 同じ差異の別の仕様へ計画を付け替える誤りを検出](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-011 基準版の代わりに対象外の判断を参照する誤りを検出](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-012 未実施計画だけで充足に変更する誤りを検出](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-013 対象仕様・計画・判断と作業状態を復元](../assurance/tests/suites/assessment-review.yaml) | validate | 2 | — | — |
| [CHECK-AR-014 モデル対応と確認実施の差を具体的な受入条件に結ぶ](../assurance/tests/suites/assessment-review.yaml) | view | 1 | — | — |
| [CHECK-AU-001 既存認証仕様に画面と確認計画を結び、台帳保守と混同しない](../assurance/tests/suites/access-contracts.yaml) | view | 1 | — | — |
| [CHECK-AU-002 状態別の入口とホームを既存の代替一覧へ対応づける](../assurance/tests/suites/access-contracts.yaml) | view | 1 | — | — |
| [CHECK-AU-003 再設定メールと新パスワードに架空の実行操作を割り当てない](../assurance/tests/suites/access-contracts.yaml) | view | 1 | — | — |
| [CHECK-AU-004 両役割の公開ポリシーを1つの原画面で管理](../assurance/tests/suites/access-contracts.yaml) | view | 1 | — | — |
| [CHECK-AU-005 フォームのフッターリンクを患者登録の実行と区別して追跡](../assurance/tests/suites/access-contracts.yaml) | view | 1 | — | — |
| [CHECK-AU-006 ログイン後の各画面からログアウトの要求を逆引き](../assurance/tests/suites/access-contracts.yaml) | view | 1 | — | — |
| [CHECK-AU-007 認証・公開画面の段階と未接続の処理をYAMLから生成](../assurance/tests/suites/access-contracts.yaml) | report | 6 | — | — |
| [CHECK-AU-008 認証画面へ患者表示項目を割り当てる矛盾を拒否](../assurance/tests/suites/access-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AU-009 患者データ段階の対象外へ患者非表示条件を混ぜる矛盾を拒否](../assurance/tests/suites/access-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AU-010 患者データ段階の対象外へ患者入力を混ぜる矛盾を拒否](../assurance/tests/suites/access-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AU-011 未指定を対象外へ読み替えず未知の段階を拒否](../assurance/tests/suites/access-contracts.yaml) | validate | 1 | — | — |
| [CHECK-AU-012 負例を復元し認証・ポリシー画面の参照と構造を確認](../assurance/tests/suites/access-contracts.yaml) | validate | 2 | — | — |
| [CHECK-B-001 初期ワークスペースの検証](../assurance/tests/suites/business.yaml) | validate | 2 | — | verify.py / CLI 001 |
| [CHECK-B-002 将来の生成入力をbusinessに限定](../assurance/tests/suites/business.yaml) | generate | 2 | — | verify.py / CLI 002 |
| [CHECK-B-003 患者登録と自動採番](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 003 |
| [CHECK-B-004 保存した値を読む: PA-000002](../assurance/tests/suites/business.yaml) | entity | 1 | — | verify.py / CLI 004 |
| [CHECK-B-005 電話合意なしを拒否](../assurance/tests/suites/business.yaml) | action | 0 | 電話による受入合意 | verify.py / CLI 005 |
| [CHECK-B-006 存在しない病院を拒否](../assurance/tests/suites/business.yaml) | action | 0 | HOSP-99 | verify.py / CLI 006 |
| [CHECK-B-007 第一病院が受入可](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 007 |
| [CHECK-B-008 同一病院の二重回答を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 回答済み | verify.py / CLI 008 |
| [CHECK-B-009 同じ回答は通知も日時も変更しない](../assurance/tests/suites/business.yaml) | action | 2 | — | verify.py / CLI 009 |
| [CHECK-B-010 回答を受入不可へ変更](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 010 |
| [CHECK-B-011 保存した値を読む: ANS-PA-000002-HOSP-01](../assurance/tests/suites/business.yaml) | entity | 1 | — | verify.py / CLI 011 |
| [CHECK-B-012 第二病院が受入可](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 012 |
| [CHECK-B-013 電話後に第二病院で確定](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 013 |
| [CHECK-B-014 保存した値を読む: PA-000002](../assurance/tests/suites/business.yaml) | entity | 2 | — | verify.py / CLI 014 |
| [CHECK-B-015 確定後の二重確定を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 搬送先確定 | verify.py / CLI 015 |
| [CHECK-B-016 確定後の回答更新を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 搬送先が確定した後 | verify.py / CLI 016 |
| [CHECK-B-017 他院からの取り下げを拒否](../assurance/tests/suites/business.yaml) | action | 0 | 確定した医療機関だけ | verify.py / CLI 017 |
| [CHECK-B-018 確定後の指定病院の射影: HOSP-01](../assurance/tests/suites/business.yaml) | view | 1 | — | verify.py / CLI 018 |
| [CHECK-B-019 確定後の指定病院の射影: HOSP-02](../assurance/tests/suites/business.yaml) | view | 1 | — | verify.py / CLI 019 |
| [CHECK-B-020 確定を取り下げる](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 020 |
| [CHECK-B-021 保存した値を読む: PA-000002](../assurance/tests/suites/business.yaml) | entity | 3 | — | verify.py / CLI 021 |
| [CHECK-B-022 取り下げ後の再調整](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 022 |
| [CHECK-B-023 第一病院で再確定](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 023 |
| [CHECK-B-024 回答なしで電話合意後に確定](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 024 |
| [CHECK-B-025 プラス入力でSMSを省略](../assurance/tests/suites/business.yaml) | action | 2 | — | verify.py / CLI 025 |
| [CHECK-B-026 プラス入力の回答通知も省略](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 026 |
| [CHECK-B-027 プラス入力の回答変更通知も省略](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 027 |
| [CHECK-B-028 プラス入力の確定通知も省略](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 028 |
| [CHECK-B-029 プラス入力の取り下げ通知も省略](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 029 |
| [CHECK-B-030 不正な日付を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 生年月日 | verify.py / CLI 030 |
| [CHECK-B-031 未登録の救急隊電話を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 登録された電話番号 | verify.py / CLI 031 |
| [CHECK-B-032 存在しない医療圏を拒否](../assurance/tests/suites/business.yaml) | action | 0 | AREA-99 | verify.py / CLI 032 |
| [CHECK-B-033 バイタルの数値以外を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 脈拍 | verify.py / CLI 033 |
| [CHECK-B-034 GCSの桁数違いを拒否](../assurance/tests/suites/business.yaml) | action | 0 | GCS | verify.py / CLI 034 |
| [CHECK-B-035 医療圏指定・年齢・全バイタルを登録](../assurance/tests/suites/business.yaml) | action | 10 | — | verify.py / CLI 035 |
| [CHECK-B-036 通知比較のため両院が受入可: HOSP-01](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 036 |
| [CHECK-B-037 通知比較のため両院が受入可: HOSP-02](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 037 |
| [CHECK-B-038 他院確定を両チャネルへ記録](../assurance/tests/suites/business.yaml) | action | 4 | — | verify.py / CLI 038 |
| [CHECK-B-039 他院取り下げを両チャネルへ記録](../assurance/tests/suites/business.yaml) | action | 4 | — | verify.py / CLI 039 |
| [CHECK-B-040 通知対象から外れる受入不可へ更新](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 040 |
| [CHECK-B-041 受入不可と自院を通知対象から除く](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 041 |
| [CHECK-B-042 誕生日境界と生年月日未入力: 5](../assurance/tests/suites/business.yaml) | action | 3 | — | verify.py / CLI 042 |
| [CHECK-B-043 誕生日境界と生年月日未入力: 6](../assurance/tests/suites/business.yaml) | action | 3 | — | verify.py / CLI 043 |
| [CHECK-B-044 誕生日境界と生年月日未入力: 7](../assurance/tests/suites/business.yaml) | action | 3 | — | verify.py / CLI 044 |
| [CHECK-B-045 閏日生まれの実験規則: 2025-02-28T10:00:00](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 045 |
| [CHECK-B-046 閏日生まれの実験規則: 2025-03-01T10:00:00](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 046 |
| [CHECK-B-047 未使用の医療圏を登録](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 047 |
| [CHECK-B-048 医療圏の名称を更新](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 048 |
| [CHECK-B-049 保存した値を読む: AREA-03](../assurance/tests/suites/business.yaml) | entity | 1 | — | verify.py / CLI 049 |
| [CHECK-B-050 同じ医療圏の病院を登録](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 050 |
| [CHECK-B-051 病院の名称とメールを更新](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 051 |
| [CHECK-B-052 保存した値を読む: HOSP-03](../assurance/tests/suites/business.yaml) | entity | 1 | — | verify.py / CLI 052 |
| [CHECK-B-053 初期選択は参加病院の医療圏を重複除去](../assurance/tests/suites/business.yaml) | action | 2 | — | verify.py / CLI 053 |
| [CHECK-B-054 電話未登録の病院が受入可](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 054 |
| [CHECK-B-055 電話未登録でもサイト通知を記録](../assurance/tests/suites/business.yaml) | action | 3 | — | verify.py / CLI 055 |
| [CHECK-B-056 参照される病院の削除を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 参照が残る | verify.py / CLI 056 |
| [CHECK-B-057 参照される医療圏の削除を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 参照が残る | verify.py / CLI 057 |
| [CHECK-B-058 未使用の医療圏を削除](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 058 |
| [CHECK-B-059 削除後の医療圏一覧](../assurance/tests/suites/business.yaml) | view | 1 | — | verify.py / CLI 059 |
| [CHECK-B-060 削除確認用の未使用病院を登録](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 060 |
| [CHECK-B-061 未使用の病院を削除](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 061 |
| [CHECK-B-062 削除後の病院一覧](../assurance/tests/suites/business.yaml) | view | 1 | — | verify.py / CLI 062 |
| [CHECK-B-063 救急隊通知先を登録](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 063 |
| [CHECK-B-064 救急隊通知先を更新](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 064 |
| [CHECK-B-065 更新前の番号を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 登録された電話番号 | verify.py / CLI 065 |
| [CHECK-B-066 更新後の番号で患者登録](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 066 |
| [CHECK-B-067 救急隊通知先を削除](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 067 |
| [CHECK-B-068 削除済みの番号を拒否](../assurance/tests/suites/business.yaml) | action | 0 | 登録された電話番号 | verify.py / CLI 068 |
| [CHECK-B-069 病院通知先を登録](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 069 |
| [CHECK-B-070 病院通知先を更新](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 070 |
| [CHECK-B-071 更新後の病院番号へ振り分け](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 071 |
| [CHECK-B-072 病院通知先を削除](../assurance/tests/suites/business.yaml) | action | 0 | — | verify.py / CLI 072 |
| [CHECK-B-073 削除後の病院番号には通知しない](../assurance/tests/suites/business.yaml) | action | 1 | — | verify.py / CLI 073 |
| [CHECK-B-074 保存した値を読む: PF-01](../assurance/tests/suites/business.yaml) | entity | 1 | — | verify.py / CLI 074 |
| [CHECK-B-075 ビューの解決: source-catalog](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 075 |
| [CHECK-B-076 ビューの解決: fragment-catalog](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 076 |
| [CHECK-B-077 ビューの解決: specification-catalog](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 077 |
| [CHECK-B-078 ビューの解決: business-inventory](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 078 |
| [CHECK-B-079 ビューの解決: conformance](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 079 |
| [CHECK-B-080 ビューの解決: model-gaps](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 080 |
| [CHECK-B-081 ビューの解決: decision-log](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 081 |
| [CHECK-B-082 ビューの解決: coordinating-cases](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 082 |
| [CHECK-B-083 ビューの解決: all-responses](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 083 |
| [CHECK-B-084 ビューの解決: catalog-maturity](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 084 |
| [CHECK-B-085 ビューの解決: conformance-summary](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 085 |
| [CHECK-B-086 ビューの解決: assurance-dashboard](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 086 |
| [CHECK-B-087 ビューの解決: pilot-metrics](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 087 |
| [CHECK-B-088 ビューの解決: all-hospitals](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 088 |
| [CHECK-B-089 ビューの解決: medical-area-master](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 089 |
| [CHECK-B-090 ビューの解決: emergency-phone-master](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 090 |
| [CHECK-B-091 ビューの解決: hospital-phone-master](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 091 |
| [CHECK-B-092 ビューの解決: case-notifications](../assurance/tests/suites/business.yaml) | view | 0 | — | verify.py / CLI 092 |
| [CHECK-B-093 連続操作後の検証](../assurance/tests/suites/business.yaml) | validate | 2 | — | verify.py / CLI 093 |
| [CHECK-B-094 搬送状態と搬送先の不整合を検出: confirmed](../assurance/tests/suites/business.yaml) | validate | 2 | — | verify.py / CLI 094 |
| [CHECK-B-095 搬送状態と搬送先の不整合を検出: coordinating](../assurance/tests/suites/business.yaml) | validate | 2 | — | verify.py / CLI 095 |
| [CHECK-B-096 証跡なし充足・重複評価を検出](../assurance/tests/suites/business.yaml) | validate | 3 | — | verify.py / CLI 096 |
| [CHECK-B-097 負例を復元した後の検証](../assurance/tests/suites/business.yaml) | validate | 2 | — | — |
| [CHECK-BC-001 原本の構造・参照と列の整合を確認](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-002 ヘッダとフッタを除く全業務行を位置で識別](../assurance/tests/suites/business-context.yaml) | view | 4 | — | — |
| [CHECK-BC-003 番号以外の検索範囲を対応済みにせず解釈待ちに残す](../assurance/tests/suites/business-context.yaml) | view | 2 | — | — |
| [CHECK-BC-004 電話業務を脱落させず架空の機能を付けない](../assurance/tests/suites/business-context.yaml) | view | 2 | — | — |
| [CHECK-BC-005 監査一覧をYAML原本から再生成](../assurance/tests/suites/business-context.yaml) | report | 4 | — | — |
| [CHECK-BC-006 機能照合参照の欠落を拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-007 長音記号の画面IDへ画面を推定して足す誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-008 画面IDありの目録参照欠落を拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-009 電話業務への架空の機能対応を拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-010 機能ありのL3説明をシステム外へ除外する誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-011 画面IDの原記号を空欄へ読み替える誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-012 対象者欄の管理者を提示先の救急隊へ読み替える誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-013 照合担当の欠落を拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-014 業務説明の対応と追加仕様の未実行・保留を分けて表示](../assurance/tests/suites/business-context.yaml) | view | 2 | — | — |
| [CHECK-BC-015 対応済みの説明から末端仕様参照を外す誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-016 非評価の親仕様だけで説明を対応完了にする誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-017 解釈待ちの判断記録を落とす誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-018 システム外の電話業務へ機能仕様対応を混ぜる誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-019 機能概要の抜粋をL3説明の出典として流用する誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-020 参照だけを残し照合理由を削除する誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-021 解釈待ちの次の確認を削除する誤りを拒否](../assurance/tests/suites/business-context.yaml) | validate | 2 | — | — |
| [CHECK-BC-022 負例を復元して監査ダッシュボードの新しい区画を解決](../assurance/tests/suites/business-context.yaml) | view | 2 | — | — |
| [CHECK-BC-023 新規仕様からL3説明と未実施計画へ逆引き](../assurance/tests/suites/business-context.yaml) | view | 1 | — | — |
| [CHECK-BR-001 判断の対象23件と記録の状態](../assurance/tests/suites/baseline-review.yaml) | view | 1 | — | — |
| [CHECK-BR-002 保留27件の判断記録と未実行の評価を照合](../assurance/tests/suites/baseline-review.yaml) | view | 1 | — | — |
| [CHECK-BR-003 判断と末端仕様の55組を過不足なく保持](../assurance/tests/suites/baseline-review.yaml) | view | 1 | — | — |
| [CHECK-BR-004 非機能などの5親仕様の43件で保留と未充足を区別](../assurance/tests/suites/baseline-review.yaml) | view | 1 | — | — |
| [CHECK-BR-005 基準版から保留・外部基準・確認先・影響の7区画を解決](../assurance/tests/suites/baseline-review.yaml) | view | 1 | — | — |
| [CHECK-BR-006 判断一覧を再生成し、保留・基準・記録と非機能の行数を確認](../assurance/tests/suites/baseline-review.yaml) | report | 1 | — | — |
| [CHECK-BR-007 保管期限と非表示を取り違え、保留中の保管期限が判断から漏れる誤りを検出](../assurance/tests/suites/baseline-review.yaml) | validate | 2 | — | — |
| [CHECK-BR-008 評価対象外の親を試験条件の対象にする誤りを検出](../assurance/tests/suites/baseline-review.yaml) | validate | 2 | — | — |
| [CHECK-BR-009 容量の次の確認を削除する誤りを検出](../assurance/tests/suites/baseline-review.yaml) | validate | 2 | — | — |
| [CHECK-BR-010 第三者提供の原資料参照を外す誤りを検出](../assurance/tests/suites/baseline-review.yaml) | validate | 2 | — | — |
| [CHECK-BR-011 改定判断の対象を空にする誤りを検出](../assurance/tests/suites/baseline-review.yaml) | validate | 2 | — | — |
| [CHECK-BR-012 判断と対象を復元し参照とスキーマを再確認](../assurance/tests/suites/baseline-review.yaml) | validate | 3 | — | — |
| [CHECK-D-001 登録・事案・回答・各マスタの対象をダッシュボードから選べる](../assurance/tests/suites/dashboard.yaml) | view | 9 | — | — |
| [CHECK-D-002 各区画の対象が既存操作の受け手と一致する](../assurance/tests/suites/dashboard.yaml) | action | 1 | — | — |
| [CHECK-D-003 登録入口のPF-01から患者を登録する](../assurance/tests/suites/dashboard.yaml) | action | 2 | — | — |
| [CHECK-D-004 登録した事案が搬送先調整中へ現れる](../assurance/tests/suites/dashboard.yaml) | view | 5 | — | — |
| [CHECK-D-005 調整中の事案から受入可否を回答する](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-006 回答の区画から回答を選べる](../assurance/tests/suites/dashboard.yaml) | view | 2 | — | — |
| [CHECK-D-007 回答を対象に受入不可へ変更する](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-008 変更した回答の値を確認する](../assurance/tests/suites/dashboard.yaml) | entity | 1 | — | — |
| [CHECK-D-009 ダッシュボード由来の対象でも電話合意なしを拒否する](../assurance/tests/suites/dashboard.yaml) | action | 0 | 電話による受入合意 | — |
| [CHECK-D-010 調整中の事案を電話合意後に確定する](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-011 確定した事案が確定済みの区画へ移る](../assurance/tests/suites/dashboard.yaml) | view | 3 | — | — |
| [CHECK-D-012 確定済みの事案から取り下げる](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-013 取り下げた事案が調整中の区画へ戻る](../assurance/tests/suites/dashboard.yaml) | view | 3 | — | — |
| [CHECK-D-014 取り下げ後に別の医療機関で再確定する](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-015 再確定した事案を確定済みから確認できる](../assurance/tests/suites/dashboard.yaml) | view | 3 | — | — |
| [CHECK-D-016 同じ登録入口から医療圏を登録する](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-017 登録した医療圏がマスタ保守の区画へ現れる](../assurance/tests/suites/dashboard.yaml) | view | 2 | — | — |
| [CHECK-D-018 マスタ保守の対象から未使用の医療圏を削除する](../assurance/tests/suites/dashboard.yaml) | action | 0 | — | — |
| [CHECK-D-019 マスタ削除後も登録入口と他のマスタが残る](../assurance/tests/suites/dashboard.yaml) | view | 4 | — | — |
| [CHECK-D-020 仕様・差異のダッシュボードも引き続き開ける](../assurance/tests/suites/dashboard.yaml) | view | 1 | — | — |
| [CHECK-D-021 ダッシュボード経由の対象で操作した結果を検証する](../assurance/tests/suites/dashboard.yaml) | validate | 2 | — | — |
| [CHECK-DA-001 仕様書案・出典・末端仕様・判定の整合](../assurance/tests/suites/draft-audit.yaml) | validate | 3 | — | — |
| [CHECK-DA-002 8資料87ページに欠番・重複・資料の取り違え・所在確認のみのページがない](../assurance/tests/suites/draft-audit.yaml) | view | 2 | — | — |
| [CHECK-DA-003 表紙・目次の紙面番号なしと本文の2ページ差、全72項目の処置を保存](../assurance/tests/suites/draft-audit.yaml) | view | 1 | — | — |
| [CHECK-DA-004 全192対応を末端仕様と評価の組で照合し、補足した2仕様の模擬実行を確認](../assurance/tests/suites/draft-audit.yaml) | view | 3 | — | — |
| [CHECK-DA-005 解釈待ちの検索条件・再起動・実搬送・復旧の判断へ辿れる](../assurance/tests/suites/draft-audit.yaml) | view | 4 | — | — |
| [CHECK-DA-006 全資料のダッシュボードから判断・原文・判定・ページへ進める](../assurance/tests/suites/draft-audit.yaml) | view | 1 | — | — |
| [CHECK-DA-007 同じ一覧を再生成し、旧表記・補足条件・報告と計画の区別を照合](../assurance/tests/suites/draft-audit.yaml) | report | 11 | — | — |
| [CHECK-DA-008 本文への対応を外す誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-009 実証記録に現在の仕様を混ぜる誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-010 分解済みの親で末端仕様を代用する誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-011 同一ページ内の別の図注に差し替える誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-012 出典を別資料の同じページに取り違える誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-013 評価単位から受入条件を落とす誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-014 評価単位から出典を全て外す誤りを検出](../assurance/tests/suites/draft-audit.yaml) | validate | 2 | — | — |
| [CHECK-DA-015 負例を復元して台帳と出典を再検証](../assurance/tests/suites/draft-audit.yaml) | validate | 3 | — | — |
| [CHECK-ER-001 ER対応・原仕様・差異の構造と参照](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-002 8データ単位と2つのレコードタイプ・添付の独立性](../assurance/tests/suites/er-mapping.yaml) | view | 4 | — | — |
| [CHECK-ER-003 28代表項目の転記と7個の自動設定IDを保持](../assurance/tests/suites/er-mapping.yaml) | view | 2 | — | — |
| [CHECK-ER-004 6関係線の方向と未指定の最小件数・削除連鎖](../assurance/tests/suites/er-mapping.yaml) | view | 1 | — | — |
| [CHECK-ER-005 28項目・6関係の保持先と参照型をYDE生成入力に照合](../assurance/tests/suites/er-mapping.yaml) | generate | 41 | — | — |
| [CHECK-ER-006 患者データ単位から9項目と3関係へ逆引き](../assurance/tests/suites/er-mapping.yaml) | view | 1 | — | — |
| [CHECK-ER-007 応対者のデータ目録を認証ユーザーへ直接同一視しない](../assurance/tests/suites/er-mapping.yaml) | view | 1 | — | — |
| [CHECK-ER-008 患者入力変更禁止の仕様から台帳・操作・未実施計画へ逆引き](../assurance/tests/suites/er-mapping.yaml) | view | 1 | — | — |
| [CHECK-ER-009 ERの対応と未指定条件をYAML原本から再生成](../assurance/tests/suites/er-mapping.yaml) | report | 7 | — | — |
| [CHECK-ER-010 代表項目のモデル所有者の取り違えを拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-011 N側と無関係な原項目を使う関係線を拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-012 関係線を自己参照へ誤転記したものを拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-013 原図にない最小必須件数の補完を拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-014 添付ファイルに架空のエンティティを補うことを拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-015 同じ目録へのER対応の重複を拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-016 存在しない定義参照を拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 1 | — | — |
| [CHECK-ER-017 保持先なしと定義参照の同時指定を拒否](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-018 原図にない追加データ目録へ架空のER対応を強制しない](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-ER-019 負例を復元してER対応を再検証](../assurance/tests/suites/er-mapping.yaml) | validate | 2 | — | — |
| [CHECK-EX-001 実行範囲と判定の分母を照合](../assurance/tests/suites/execution-review.yaml) | view | 2 | — | — |
| [CHECK-EX-002 末端仕様ごとに1行で評価へ辿れる](../assurance/tests/suites/execution-review.yaml) | view | 5 | — | — |
| [CHECK-EX-003 未実行の全仕様から差異の確認先を引ける](../assurance/tests/suites/execution-review.yaml) | view | 4 | — | — |
| [CHECK-EX-004 集計から未実行・操作・差異へ進む5区画](../assurance/tests/suites/execution-review.yaml) | view | 1 | — | — |
| [CHECK-EX-005 実行済みと未実行の仕様・根拠・確認先を再生成](../assurance/tests/suites/execution-review.yaml) | report | 2 | — | — |
| [CHECK-EX-006 部分充足のモデル参照が欠けた場合を検出](../assurance/tests/suites/execution-review.yaml) | validate | 2 | — | — |
| [CHECK-EX-007 部分充足の実行記録が欠けた場合を検出](../assurance/tests/suites/execution-review.yaml) | validate | 2 | — | — |
| [CHECK-EX-008 未評価の確認先が欠けた場合を検出](../assurance/tests/suites/execution-review.yaml) | validate | 2 | — | — |
| [CHECK-EX-009 差異から仕様にだけ参照が残る場合を検出](../assurance/tests/suites/execution-review.yaml) | validate | 2 | — | — |
| [CHECK-EX-010 元の評価を復元して再検証](../assurance/tests/suites/execution-review.yaml) | validate | 2 | — | — |
| [CHECK-FA-001 図の照合台帳・出典・仕様・判断の整合](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-002 41監査項目をページごとの出現として保持](../assurance/tests/suites/flow-audit.yaml) | view | 2 | — | — |
| [CHECK-FA-003 実搬送との接点を対応完了にせず判断待ちへ残す](../assurance/tests/suites/flow-audit.yaml) | view | 2 | — | — |
| [CHECK-FA-004 図の対応と新規2仕様の未実行判定を分ける](../assurance/tests/suites/flow-audit.yaml) | view | 1 | — | — |
| [CHECK-FA-005 電話照合仕様から3ページの図注と未実施計画へ戻る](../assurance/tests/suites/flow-audit.yaml) | view | 1 | — | — |
| [CHECK-FA-006 図の取り込み点検ダッシュボードを解決](../assurance/tests/suites/flow-audit.yaml) | view | 1 | — | — |
| [CHECK-FA-007 一覧をYAMLとYDEのビューから再生成](../assurance/tests/suites/flow-audit.yaml) | report | 3 | — | — |
| [CHECK-FA-008 出典と異なるページの転記を拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-009 出典と異なる図注の転記を拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-010 末端仕様なしの対応完了を拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-011 親仕様だけの対応完了を拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-012 判断なしの解釈待ちを拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-013 システム外の出動へ仕様を推定して足す誤りを拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-014 凡例を実装対応済みにしない](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FA-015 解釈・理由の欠落を拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 1 | — | — |
| [CHECK-FA-016 判断待ちの次の確認の欠落を拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 1 | — | — |
| [CHECK-FA-017 原資料の終了円から架空の状態項目を追加する誤りを拒否](../assurance/tests/suites/flow-audit.yaml) | validate | 1 | — | — |
| [CHECK-FA-018 負例を復元して原本と同じ整合状態へ戻す](../assurance/tests/suites/flow-audit.yaml) | validate | 2 | — | — |
| [CHECK-FC-001 構造と参照を検証する](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-002 原機能55行の照合台帳が重複・欠落なく存在する](../assurance/tests/suites/function-coverage.yaml) | view | 1 | — | — |
| [CHECK-FC-003 抽出済み130条件の分解・照合待ちが残っていない](../assurance/tests/suites/function-coverage.yaml) | view | 1 | — | — |
| [CHECK-FC-004 130条件と4種類の処置、将来案・背景を保持する](../assurance/tests/suites/function-coverage.yaml) | view | 4 | — | — |
| [CHECK-FC-005 原行から紙配置の仕様化・変更・背景へ逆引きする](../assurance/tests/suites/function-coverage.yaml) | view | 1 | — | — |
| [CHECK-FC-006 同じ仕様へ対応する本文と変更備考を仕様から逆引きする](../assurance/tests/suites/function-coverage.yaml) | view | 1 | — | — |
| [CHECK-FC-007 YAML原本から生成した一覧に未処理と範囲を残す](../assurance/tests/suites/function-coverage.yaml) | report | 3 | — | — |
| [CHECK-FC-008 原行の参照だけを末端仕様対応とする誤りを拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-009 対応済みなのに仕様が空の条件を拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-010 未処理の担当欠落を拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-011 未処理の次の確認欠落を拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-012 将来案へ現在仕様の参照を混ぜる誤りを拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-013 機能本文の要求を背景へ移す誤りを拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-014 原機能行の照合台帳の重複と欠落を拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-015 照合済み本文の条件ゼロを拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-016 備考なしと備考条件の存在の矛盾を拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-017 備考照合済みなのに条件ゼロを拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-018 条件照合を業務の実行済みへ読み替える項目を拒否](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-019 負例を復元し構造と参照を再検証](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-020 仕様化した12条件を未充足/保留・未実行のまま表示する](../assurance/tests/suites/function-coverage.yaml) | view | 12 | — | — |
| [CHECK-FC-021 SPEC-R136から操作・画面・原条件・未実施計画を辿る](../assurance/tests/suites/function-coverage.yaml) | view | 1 | — | — |
| [CHECK-FC-022 SPEC-R146から操作・画面・原条件・未実施計画を辿る](../assurance/tests/suites/function-coverage.yaml) | view | 1 | — | — |
| [CHECK-FC-023 保留仕様を証跡なしで充足へ変える誤りを拒否する](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-024 差異から対象仕様を外した確認計画の不整合を拒否する](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FC-025 追加した負例を復元し、既存モデルと整合する](../assurance/tests/suites/function-coverage.yaml) | validate | 2 | — | — |
| [CHECK-FM-001 入力項目・要求・原画面・モデル参照の整合](../assurance/tests/suites/input-mapping.yaml) | validate | 2 | — | — |
| [CHECK-FM-002 患者入力の17項目・3制御を一覧化](../assurance/tests/suites/input-mapping.yaml) | view | 3 | — | — |
| [CHECK-FM-003 YDEが展開した業務モデルで入れ子を含む保持先を照合](../assurance/tests/suites/input-mapping.yaml) | generate | 18 | — | — |
| [CHECK-FM-004 画像要求から操作・確認計画・項目対応へ逆引き](../assurance/tests/suites/input-mapping.yaml) | view | 1 | — | — |
| [CHECK-FM-005 原画面から20項目・制御と画面契約へ逆引き](../assurance/tests/suites/input-mapping.yaml) | view | 1 | — | — |
| [CHECK-FM-006 入力対応表をYAMLから再生成](../assurance/tests/suites/input-mapping.yaml) | report | 1 | — | — |
| [CHECK-FM-007 保持先ありで定義参照が欠落した対応を拒否](../assurance/tests/suites/input-mapping.yaml) | validate | 2 | — | — |
| [CHECK-FM-008 索引に存在しない入れ子の架空IDを拒否](../assurance/tests/suites/input-mapping.yaml) | validate | 1 | — | — |
| [CHECK-FM-009 未モデル化と保持先指定の矛盾を拒否](../assurance/tests/suites/input-mapping.yaml) | validate | 2 | — | — |
| [CHECK-FM-010 対応台帳への実行済みの混入を拒否](../assurance/tests/suites/input-mapping.yaml) | validate | 1 | — | — |
| [CHECK-FM-011 要求との紐づけが空の対応を拒否](../assurance/tests/suites/input-mapping.yaml) | validate | 2 | — | — |
| [CHECK-FM-012 負例を復元して整合を確認](../assurance/tests/suites/input-mapping.yaml) | validate | 2 | — | — |
| [CHECK-G-001 差異の分類・根拠・仕様参照を検証](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-002 全25差異の対応方針を一覧で確認](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-003 未分解の親仕様も含めて要求から差異を逆引き](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-004 対応方針ごとの件数を日本語の見出しで集計](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-005 差異の確認計画をYAMLから生成](../assurance/tests/suites/gap-management.yaml) | report | 1 | — | — |
| [CHECK-G-006 156判定と42件の実行を区別する](../assurance/tests/suites/gap-management.yaml) | view | 3 | — | — |
| [CHECK-G-007 残る理由が空の差異を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-008 未知の理由区分を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 1 | — | — |
| [CHECK-G-009 根拠が空の制約判定を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-010 実行定義がない代替モデルありを拒否](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-011 再評価の確認内容が欠落した差異を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 1 | — | — |
| [CHECK-G-012 対象仕様が空の差異を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-013 評価と差異の対象仕様が一致しない参照を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-014 受け手付き登録へのLifecycle入口の結合制約を再現](../assurance/tests/suites/gap-management.yaml) | validate | 1 | 受け手を持たない操作 | — |
| [CHECK-G-015 負例を復元して全体の整合を確認](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-016 差異ダッシュボードの追加一覧と集計を解決](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-017 対象仕様の人による確認計画を表示](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-018 仕様から人による確認計画を逆引き](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-019 残す証跡が欠落した確認計画を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 1 | — | — |
| [CHECK-G-020 確認計画と差異の対象不一致を拒否](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-021 確認計画への実行済み偽装を未知項目として拒否](../assurance/tests/suites/gap-management.yaml) | validate | 1 | — | — |
| [CHECK-G-022 確認計画の負例を復元して整合を確認](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-GA-001 簡易ガイドの台帳・出典・仕様・判断の整合](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-002 43監査項目と対応28・判断待ち3・文脈12を保持](../assurance/tests/suites/guide-audit.yaml) | view | 2 | — | — |
| [CHECK-GA-003 再起動と両役割の通常手順への切替を判断待ちに残す](../assurance/tests/suites/guide-audit.yaml) | view | 2 | — | — |
| [CHECK-GA-004 追加6仕様と再起動の未実行判定・既知条件を表示](../assurance/tests/suites/guide-audit.yaml) | view | 2 | — | — |
| [CHECK-GA-005 電話訂正の仕様からガイドと未実施計画へ戻る](../assurance/tests/suites/guide-audit.yaml) | view | 1 | — | — |
| [CHECK-GA-006 簡易ガイドの取り込み点検ダッシュボードを解決](../assurance/tests/suites/guide-audit.yaml) | view | 1 | — | — |
| [CHECK-GA-007 指示・例・判断待ちをYAMLとYDEのビューから再生成](../assurance/tests/suites/guide-audit.yaml) | report | 4 | — | — |
| [CHECK-GA-008 ガイドの出典と異なるPDFページを拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-009 ガイドの出典と異なる抜粋を拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-010 末端仕様なしの対応完了を拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-011 親仕様だけの対応完了を拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-012 判断記録なしの一部対応を拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-013 対象役割と表裏の取り違えを拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-014 画面例を仕様対応済みへ昇格しない](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-GA-015 解釈・理由の欠落を拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 1 | — | — |
| [CHECK-GA-016 判断待ちの次の確認の欠落を拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 1 | — | — |
| [CHECK-GA-017 画面例へ実装モデルを混入する誤りを拒否](../assurance/tests/suites/guide-audit.yaml) | validate | 1 | — | — |
| [CHECK-GA-018 負例を復元して原本と同じ整合状態へ戻す](../assurance/tests/suites/guide-audit.yaml) | validate | 2 | — | — |
| [CHECK-I-001 GCSは3文字でも数字以外が含まれる入力を拒否する](../assurance/tests/suites/input-rules.yaml) | action | 0 | GCS | — |
| [CHECK-I-002 閏年の2月29日は受け付け、取得困難な任意項目の省略を認める](../assurance/tests/suites/input-rules.yaml) | action | 1 | — | — |
| [CHECK-I-003 平年の2月29日を無効な日付として拒否する](../assurance/tests/suites/input-rules.yaml) | action | 0 | 生年月日 | — |
| [CHECK-I-004 性別の選択肢とGCS各桁を制限できない現状を記録する（充足根拠にしない）](../assurance/tests/suites/input-rules.yaml) | action | 2 | — | — |
| [CHECK-I-005 JCSの選択肢が未確定で自由文字列を保持する現状を記録する（充足根拠にしない）](../assurance/tests/suites/input-rules.yaml) | action | 1 | — | — |
| [CHECK-I-006 現在のモデルの構造検証と原仕様への適合を区別する](../assurance/tests/suites/input-rules.yaml) | validate | 1 | — | — |
| [CHECK-L-001 確定・取り下げの遷移と判定](../assurance/tests/suites/lifecycle.yaml) | behavior-scenarios | 8 | — | — |
| [CHECK-LC-001 自院回答の一覧仕様から代替と確認計画と原画面へ逆引き](../assurance/tests/suites/list-contracts.yaml) | view | 1 | — | — |
| [CHECK-LC-002 患者別回答一覧の仕様から代替と確認計画と原画面へ逆引き](../assurance/tests/suites/list-contracts.yaml) | view | 1 | — | — |
| [CHECK-LC-003 現在の対応状況から操作と状態別画面を追跡](../assurance/tests/suites/list-contracts.yaml) | view | 1 | — | — |
| [CHECK-LC-004 原受入可否画面から患者別の契約へ逆引き](../assurance/tests/suites/list-contracts.yaml) | view | 1 | — | — |
| [CHECK-LC-005 末尾検索・一覧の空欄・患者別回答をYAMLから再生成](../assurance/tests/suites/list-contracts.yaml) | report | 6 | — | — |
| [CHECK-LC-006 対象外のエンティティの項目を表示元にすることを拒否](../assurance/tests/suites/list-contracts.yaml) | validate | 1 | — | — |
| [CHECK-LC-007 回答項目も同じ画面で表示と非表示を重複指定できない](../assurance/tests/suites/list-contracts.yaml) | validate | 2 | — | — |
| [CHECK-LC-008 負例を復元し一覧契約の整合を確認](../assurance/tests/suites/list-contracts.yaml) | validate | 2 | — | — |
| [CHECK-P-001 原本のスキーマ・参照・完了条件](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 01 |
| [CHECK-P-002 目標別の集計](../assurance/tests/suites/progress.yaml) | view | 0 | — | — |
| [CHECK-P-003 工程別の集計](../assurance/tests/suites/progress.yaml) | view | 0 | — | — |
| [CHECK-P-004 具体作業一覧](../assurance/tests/suites/progress.yaml) | view | 0 | — | — |
| [CHECK-P-005 階層に欠落・重複がない](../assurance/tests/suites/progress.yaml) | view | 4 | — | verify_progress.py / 02 |
| [CHECK-P-006 上位の状態別集計が明細と一致](../assurance/tests/suites/progress.yaml) | view | 2 | — | verify_progress.py / 03 |
| [CHECK-P-007 工程で絞り込む](../assurance/tests/suites/progress.yaml) | view | 1 | — | verify_progress.py / 04 |
| [CHECK-P-008 工程と状態で絞り込む](../assurance/tests/suites/progress.yaml) | view | 1 | — | — |
| [CHECK-P-009 工程の個票には直下の具体作業がある](../assurance/tests/suites/progress.yaml) | view | 1 | — | verify_progress.py / 05 |
| [CHECK-P-010 目標の個票には直下の工程がある](../assurance/tests/suites/progress.yaml) | view | 1 | — | — |
| [CHECK-P-011 具体作業から根拠へ辿れる](../assurance/tests/suites/progress.yaml) | view | 1 | — | — |
| [CHECK-P-012 進捗ダッシュボードを解決](../assurance/tests/suites/progress.yaml) | view | 0 | — | — |
| [CHECK-P-013 進捗の再生成結果と全階層の表示](../assurance/tests/suites/progress.yaml) | report | 1 | — | verify_progress.py / 06 |
| [CHECK-P-014 状態変更は該当目標だけに反映](../assurance/tests/suites/progress.yaml) | view | 1 | — | verify_progress.py / 07 |
| [CHECK-P-015 状態変更は該当工程だけに反映](../assurance/tests/suites/progress.yaml) | view | 1 | — | — |
| [CHECK-P-016 未完了の子が残る親の完了を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 08 |
| [CHECK-P-017 洗い出し途中の完了を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 09 |
| [CHECK-P-018 根拠が空の完了を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 10 |
| [CHECK-P-019 具体作業同士の親子を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 11 |
| [CHECK-P-020 親がない具体作業を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 12 |
| [CHECK-P-021 親子の循環を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 13 |
| [CHECK-P-022 子のない工程を拒否](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 14 |
| [CHECK-P-023 生成入力に作業管理を混ぜない](../assurance/tests/suites/progress.yaml) | generate | 1 | — | verify_progress.py / 15 |
| [CHECK-P-024 負例の復元後の検証](../assurance/tests/suites/progress.yaml) | validate | 2 | — | verify_progress.py / 16 |
| [CHECK-P-025 検証管理の一覧・状態遷移・負例を解決](../assurance/tests/suites/progress.yaml) | view | 1 | — | — |
| [CHECK-P-026 検証一覧をYAML原本から再生成](../assurance/tests/suites/progress.yaml) | report | 0 | — | — |
| [CHECK-PV-001 出動場所を入力せず病院1の医療圏だけに通知する](../assurance/tests/suites/participant-visibility.yaml) | action | 7 | — | — |
| [CHECK-PV-002 通知された病院1に調整中の患者を表示](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-003 通知されない病院2にも同じ調整中患者を表示](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-004 閲覧元が空欄の実験用比較では各病院の行を保持](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-005 病院1で電話合意後に受入確定](../assurance/tests/suites/participant-visibility.yaml) | action | 0 | — | — |
| [CHECK-PV-006 観測日時を2026-11-29T09:01:00に設定](../assurance/tests/suites/participant-visibility.yaml) | action | 0 | — | — |
| [CHECK-PV-007 確定した患者は病院1の自院確定へ移る](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-008 病院2からは他院確定が両区画から外れ、残る調整中は閲覧可能](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-009 観測日時を2026-12-01T08:59:59に設定](../assurance/tests/suites/participant-visibility.yaml) | action | 0 | — | — |
| [CHECK-PV-010 48時間の1秒前には調整中・自院確定を表示](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-011 観測日時を2026-12-01T09:00:00に設定](../assurance/tests/suites/participant-visibility.yaml) | action | 0 | — | — |
| [CHECK-PV-012 ちょうど48時間で調整中・自院確定をともに除外](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-013 48時間で通知先外の病院の調整中も除外](../assurance/tests/suites/participant-visibility.yaml) | view | 2 | — | — |
| [CHECK-PV-014 期限を過ぎても登録した目安地点を保持](../assurance/tests/suites/participant-visibility.yaml) | entity | 1 | — | — |
| [CHECK-PV-015 模擬応答を変更して画像付き登録にも自動反映](../assurance/tests/suites/participant-visibility.yaml) | action | 2 | — | — |
| [CHECK-PV-016 後続の模擬位置が変わっても以前の登録値は変わらない](../assurance/tests/suites/participant-visibility.yaml) | entity | 1 | — | — |
| [CHECK-PV-017 模擬結果がない別隊に他隊の位置を流用しない](../assurance/tests/suites/participant-visibility.yaml) | action | 2 | — | — |
| [CHECK-PV-018 事案・通知・医療機関の参照が整合する](../assurance/tests/suites/participant-visibility.yaml) | validate | 2 | — | — |
| [CHECK-RA-001 第4章の台帳・仕様・出典・判断の整合](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-002 59項目と現行3・詳細判断待ち1・将来37・観察参考18](../assurance/tests/suites/report-audit.yaml) | view | 2 | — | — |
| [CHECK-RA-003 未採用37案を現行条件と別の一覧へ表示する](../assurance/tests/suites/report-audit.yaml) | view | 2 | — | — |
| [CHECK-RA-004 24時間再認証の未指定条件はDEC-34で追跡](../assurance/tests/suites/report-audit.yaml) | view | 3 | — | — |
| [CHECK-RA-005 現行4項目の5仕様だけを実装判定へ接続し全件未実行を維持](../assurance/tests/suites/report-audit.yaml) | view | 1 | — | — |
| [CHECK-RA-006 ダッシュボードの判断待ち・現行・将来・参考・全件を解決](../assurance/tests/suites/report-audit.yaml) | view | 2 | — | — |
| [CHECK-RA-007 登録後編集禁止から現行の根拠と未採用の修正案を逆引き](../assurance/tests/suites/report-audit.yaml) | view | 1 | — | — |
| [CHECK-RA-008 照合一覧をYAMLから再生成し未解決項目と古い出力を検出](../assurance/tests/suites/report-audit.yaml) | report | 1 | — | — |
| [CHECK-RA-009 将来の修正案を現行対応へ昇格する変更を拒否](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-010 比較先を現行仕様の対応欄に混ぜる変更を拒否](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-011 現行条件を親仕様だけに対応する誤りを拒否](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-012 資料内の左右・位置の取り違えを拒否](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-013 詳細判断待ちの判断記録欠落を拒否](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-014 未採用の将来目録を一致度へ算入する変更を拒否](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RA-015 監査項目へ実装済みモデルを紛れ込ませる変更を拒否](../assurance/tests/suites/report-audit.yaml) | validate | 1 | — | — |
| [CHECK-RA-016 負例を戻して原本と同じ整合状態へ戻す](../assurance/tests/suites/report-audit.yaml) | validate | 2 | — | — |
| [CHECK-RE-001 115監査項目・55測定値と出典・参照の整合](../assurance/tests/suites/report-effect.yaml) | validate | 3 | — | — |
| [CHECK-RE-002 用途別115項目と現行への採用対応0件](../assurance/tests/suites/report-effect.yaml) | view | 3 | — | — |
| [CHECK-RE-003 全55値の原表記・単位・期間・対象と未記載条件を保持](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-004 段階割合と全搬送割合10件の分子・分母を混同しない](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-005 未採用21案は評価対象外の将来目録に結ぶ](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-006 過去の調査・報告18項目を現在の実施済みから分ける](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-007 観察・案の比較先の現在の判定と実行状態を維持](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-008 修正禁止の仕様から課題と未採用の修正案を逆引き](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-009 無操作24時間の仕様から1日1回程度という別の意見へ逆引き](../assurance/tests/suites/report-effect.yaml) | view | 1 | — | — |
| [CHECK-RE-010 点検ダッシュボードの7区画を解決](../assurance/tests/suites/report-effect.yaml) | view | 2 | — | — |
| [CHECK-RE-011 一覧をYAMLから再生成して保存済み結果と照合](../assurance/tests/suites/report-effect.yaml) | report | 1 | — | — |
| [CHECK-RE-012 割合から分母の件数参照を落とす誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-013 件数でない測定値を分母にする誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-014 回答人数が未記載の調査へ搬送件数を補う誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-015 月次値の出典ページを日次グラフへ取り違える誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-016 掲載件数の単位を分へ変更する誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-017 過去の平均値へ現在の実行済み欄を混入する誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-018 登録後修正の希望を現行仕様の対応へ昇格する誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-019 全搬送の確定登録割合を搬送完了率に書き換える誤りを拒否](../assurance/tests/suites/report-effect.yaml) | validate | 2 | — | — |
| [CHECK-RE-020 負例を復元して台帳と参照の整合を確認](../assurance/tests/suites/report-effect.yaml) | validate | 3 | — | — |
| [CHECK-RF-001 冒頭・第1/2章の台帳・出典・仕様・判断の整合](../assurance/tests/suites/report-foundation.yaml) | validate | 3 | — | — |
| [CHECK-RF-002 55項目を6種類で保持し第4章の項目を混ぜない](../assurance/tests/suites/report-foundation.yaml) | view | 2 | — | — |
| [CHECK-RF-003 12件の目的・期待効果を実績から区別](../assurance/tests/suites/report-foundation.yaml) | view | 1 | — | — |
| [CHECK-RF-004 15件の過去の日程・体制を現在の計画・認可から区別](../assurance/tests/suites/report-foundation.yaml) | view | 1 | — | — |
| [CHECK-RF-005 現行5項目は既存7仕様へ結び判定と実行状態を維持](../assurance/tests/suites/report-foundation.yaml) | view | 1 | — | — |
| [CHECK-RF-006 サマリ右側の6将来案を現行条件・事業目的と分離](../assurance/tests/suites/report-foundation.yaml) | view | 1 | — | — |
| [CHECK-RF-007 ダッシュボードの6区画が定義を解決する](../assurance/tests/suites/report-foundation.yaml) | view | 2 | — | — |
| [CHECK-RF-008 救急隊プリセットから現行条件と入力例の比較を別々に逆引き](../assurance/tests/suites/report-foundation.yaml) | view | 1 | — | — |
| [CHECK-RF-009 照合一覧をYAMLから生成し未解決と古い出力を検出](../assurance/tests/suites/report-foundation.yaml) | report | 1 | — | — |
| [CHECK-RF-010 時間短縮の期待効果を現行対応へ変える誤りを拒否](../assurance/tests/suites/report-foundation.yaml) | validate | 2 | — | — |
| [CHECK-RF-011 支援体制を患者閲覧制約の実装対応へ結ぶ誤りを拒否](../assurance/tests/suites/report-foundation.yaml) | validate | 2 | — | — |
| [CHECK-RF-012 事業開始時の目的を実証後の将来案目録へ混ぜる誤りを拒否](../assurance/tests/suites/report-foundation.yaml) | validate | 2 | — | — |
| [CHECK-RF-013 過去の実施時期の抜粋を改変して出典と食い違う誤りを拒否](../assurance/tests/suites/report-foundation.yaml) | validate | 2 | — | — |
| [CHECK-RF-014 過去の事業記録へ実行済み欄を追加する誤りを拒否](../assurance/tests/suites/report-foundation.yaml) | validate | 2 | — | — |
| [CHECK-RF-015 負例を復元し元の整合を再確認](../assurance/tests/suites/report-foundation.yaml) | validate | 3 | — | — |
| [CHECK-RO-001 40項目・出典・対応・具体作業の整合](../assurance/tests/suites/report-operation.yaml) | validate | 3 | — | — |
| [CHECK-RO-002 全40項目と現行・目的・将来・事業記録・参考の内訳](../assurance/tests/suites/report-operation.yaml) | view | 2 | — | — |
| [CHECK-RO-003 電話合意・押下・個人情報表示は既存4仕様の7対応](../assurance/tests/suites/report-operation.yaml) | view | 1 | — | — |
| [CHECK-RO-004 期待効果8項目を達成実績へ昇格しない](../assurance/tests/suites/report-operation.yaml) | view | 2 | — | — |
| [CHECK-RO-005 電子カルテ・消防OAなど将来4項目は未採用の目録に保持](../assurance/tests/suites/report-operation.yaml) | view | 5 | — | — |
| [CHECK-RO-006 凡例・一例・レーン・通常枠の活動記録を文脈として保持](../assurance/tests/suites/report-operation.yaml) | view | 4 | — | — |
| [CHECK-RO-007 1隊/1院の貸与数・機種・付属品・脚注を過去記録で保持](../assurance/tests/suites/report-operation.yaml) | view | 3 | — | — |
| [CHECK-RO-008 過去の設定/MDM導入の比較先は未充足・未実行](../assurance/tests/suites/report-operation.yaml) | view | 1 | — | — |
| [CHECK-RO-009 電話合意仕様の現行根拠と期待・過去記録を別の欄から逆引き](../assurance/tests/suites/report-operation.yaml) | view | 1 | — | — |
| [CHECK-RO-010 点検ダッシュボードの7区画を解決](../assurance/tests/suites/report-operation.yaml) | view | 2 | — | — |
| [CHECK-RO-011 YDEのレポート生成と保存済み一覧が一致](../assurance/tests/suites/report-operation.yaml) | report | 1 | — | — |
| [CHECK-RO-012 将来連携を現行仕様へ誤対応する変更を拒否](../assurance/tests/suites/report-operation.yaml) | validate | 2 | — | — |
| [CHECK-RO-013 過去のMDM導入を現在の実行済みへ変える誤りを拒否](../assurance/tests/suites/report-operation.yaml) | validate | 2 | — | — |
| [CHECK-RO-014 効果対象④を現行の充足根拠へ昇格する誤りを拒否](../assurance/tests/suites/report-operation.yaml) | validate | 2 | — | — |
| [CHECK-RO-015 電話合意後の押下条件を落とす転記の食い違いを拒否](../assurance/tests/suites/report-operation.yaml) | validate | 2 | — | — |
| [CHECK-RO-016 貸与数の対象単位を同時接続上限へ書き換える誤りを拒否](../assurance/tests/suites/report-operation.yaml) | validate | 2 | — | — |
| [CHECK-RO-017 負例の復元後に台帳整合を確認](../assurance/tests/suites/report-operation.yaml) | validate | 3 | — | — |
| [CHECK-RP-001 台帳・出典・対応・具体作業の整合を確認](../assurance/tests/suites/report-preparation.yaml) | validate | 3 | — | — |
| [CHECK-RP-002 12〜19ページの全74項目と4種類を保持](../assurance/tests/suites/report-preparation.yaml) | view | 2 | — | — |
| [CHECK-RP-003 設計の目標13項目を達成実績から分ける](../assurance/tests/suites/report-preparation.yaml) | view | 1 | — | — |
| [CHECK-RP-004 地域の条件・参考統計・参加実績23項目を保持](../assurance/tests/suites/report-preparation.yaml) | view | 2 | — | — |
| [CHECK-RP-005 準備工程16項目を現在の実施済みから分ける](../assurance/tests/suites/report-preparation.yaml) | view | 1 | — | — |
| [CHECK-RP-006 過去の開始判定15項目とチェック9行の〇・備考を保持](../assurance/tests/suites/report-preparation.yaml) | view | 2 | — | — |
| [CHECK-RP-007 現行3項目の5対応に一覧の代替モデルの判定を反映](../assurance/tests/suites/report-preparation.yaml) | view | 1 | — | — |
| [CHECK-RP-008 原事業の訓練・開始判定の比較先を保留・未実行とする](../assurance/tests/suites/report-preparation.yaml) | view | 1 | — | — |
| [CHECK-RP-009 プリセット仕様から異なる章の現行条件と比較を逆引き](../assurance/tests/suites/report-preparation.yaml) | view | 1 | — | — |
| [CHECK-RP-010 新ダッシュボードの7区画を解決](../assurance/tests/suites/report-preparation.yaml) | view | 2 | — | — |
| [CHECK-RP-011 YAMLから一覧を再生成して保存済み結果と比較](../assurance/tests/suites/report-preparation.yaml) | report | 1 | — | — |
| [CHECK-RP-012 候補の自治体数を現行仕様への対応へ昇格する誤りを拒否](../assurance/tests/suites/report-preparation.yaml) | validate | 2 | — | — |
| [CHECK-RP-013 概数・対象範囲を落として出典と食い違う転記を拒否](../assurance/tests/suites/report-preparation.yaml) | validate | 2 | — | — |
| [CHECK-RP-014 過去の訓練完了を現在の対応へ混ぜる誤りを拒否](../assurance/tests/suites/report-preparation.yaml) | validate | 2 | — | — |
| [CHECK-RP-015 過去の開始チェックに現在の実行済み欄を追加する誤りを拒否](../assurance/tests/suites/report-preparation.yaml) | validate | 2 | — | — |
| [CHECK-RP-016 概略画面から評価対象外の親仕様へ対応する誤りを拒否](../assurance/tests/suites/report-preparation.yaml) | validate | 2 | — | — |
| [CHECK-RP-017 負例を復元し元の整合を確認](../assurance/tests/suites/report-preparation.yaml) | validate | 3 | — | — |
| [CHECK-RS-001 原本の型と参照・出典整合](../assurance/tests/suites/report-survey.yaml) | validate | 3 | — | — |
| [CHECK-RS-002 49質問・役割・形式・複合質問の保持](../assurance/tests/suites/report-survey.yaml) | view | 2 | — | — |
| [CHECK-RS-003 82監査項目と現行への採用0件](../assurance/tests/suites/report-survey.yaml) | view | 2 | — | — |
| [CHECK-RS-004 掲載76値の区分と原値・医療機関Q1に未掲載の2週間を追加しない](../assurance/tests/suites/report-survey.yaml) | view | 2 | — | — |
| [CHECK-RS-005 複数回答8・各図208/59を派生合計として表示し未記載母数を保持](../assurance/tests/suites/report-survey.yaml) | view | 1 | — | — |
| [CHECK-RS-006 質問なしを業務対象外や0件へ変更しない](../assurance/tests/suites/report-survey.yaml) | view | 1 | — | — |
| [CHECK-RS-007 混在する要望と全体が将来案の回答を保持](../assurance/tests/suites/report-survey.yaml) | view | 1 | — | — |
| [CHECK-RS-008 登録後修正の要望などの比較先は現在の判定を維持](../assurance/tests/suites/report-survey.yaml) | view | 1 | — | — |
| [CHECK-RS-009 アンケートダッシュボードの7区画](../assurance/tests/suites/report-survey.yaml) | view | 1 | — | — |
| [CHECK-RS-010 YAMLから同一の照合一覧を再生成](../assurance/tests/suites/report-survey.yaml) | report | 3 | — | — |
| [CHECK-RS-011 質問の出典ページ不一致を検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-012 なしを0件に読み替えを検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-013 複数回答の原単位を図中値へ変更する誤りを検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-014 混在要望の参照を欠落を検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-015 要望へ観察記録を参照を検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-016 掲載値を負数へ変更を検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-017 数値系列のない質問へ値を付けるを検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-018 現在の実行状態を過去の回答へ混入を検出](../assurance/tests/suites/report-survey.yaml) | validate | 2 | — | — |
| [CHECK-RS-019 負例を復元し整合を確認](../assurance/tests/suites/report-survey.yaml) | validate | 3 | — | — |
| [CHECK-S-001 業務ダッシュボードにユーザー・QRの保守対象がある](../assurance/tests/suites/support.yaml) | view | 3 | — | — |
| [CHECK-S-002 所属先の未使用病院を登録](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-003 PF-01から医療機関ユーザーを登録](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-004 利用者と所属を一覧で確認](../assurance/tests/suites/support.yaml) | view | 2 | — | — |
| [CHECK-S-005 利用者が所属する病院の削除を拒否](../assurance/tests/suites/support.yaml) | action | 0 | 参照が残る医療機関 | — |
| [CHECK-S-006 利用者の氏名と所属を変更](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-007 変更した利用者の保存値を確認](../assurance/tests/suites/support.yaml) | view | 2 | — | — |
| [CHECK-S-008 所属変更後の参照がない病院を削除](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-009 存在しない所属先での登録を拒否](../assurance/tests/suites/support.yaml) | action | 0 | HOSP-99 | — |
| [CHECK-S-010 存在しない所属先への更新を拒否](../assurance/tests/suites/support.yaml) | action | 0 | HOSP-99 | — |
| [CHECK-S-011 資格情報を操作入力に持ち込むことを拒否](../assurance/tests/suites/support.yaml) | action | 0 | password | — |
| [CHECK-S-012 追加利用者を削除](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-013 削除後も初期利用者が残る](../assurance/tests/suites/support.yaml) | view | 1 | — | — |
| [CHECK-S-014 QRレコードを模擬画像付きで登録](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-015 QRレコードの隊・車両・URL・画像を確認](../assurance/tests/suites/support.yaml) | view | 2 | — | — |
| [CHECK-S-016 QRの名称・車両・URL・画像参照を更新](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-017 QRの更新結果を一覧で確認](../assurance/tests/suites/support.yaml) | view | 2 | — | — |
| [CHECK-S-018 存在しない隊でのQR登録を拒否](../assurance/tests/suites/support.yaml) | action | 0 | TEAM-99 | — |
| [CHECK-S-019 存在しない隊へのQR更新を拒否](../assurance/tests/suites/support.yaml) | action | 0 | TEAM-99 | — |
| [CHECK-S-020 存在しない画像の登録を拒否](../assurance/tests/suites/support.yaml) | action | 0 | missing.svg | — |
| [CHECK-S-021 画像以外の拡張子への更新を拒否](../assurance/tests/suites/support.yaml) | action | 0 | png / jpg / jpeg / svg | — |
| [CHECK-S-022 必須のQR画像を省いた登録を拒否](../assurance/tests/suites/support.yaml) | action | 0 | qrImage | — |
| [CHECK-S-023 QRレコードを削除しても画像ファイルは保持](../assurance/tests/suites/support.yaml) | action | 0 | — | — |
| [CHECK-S-024 QR削除後も初期レコードが残る](../assurance/tests/suites/support.yaml) | view | 1 | — | — |
| [CHECK-S-025 新規登録入口のPF-01を維持](../assurance/tests/suites/support.yaml) | view | 1 | — | — |
| [CHECK-S-026 全保守操作後の参照とファイルの整合](../assurance/tests/suites/support.yaml) | validate | 2 | — | — |
| [CHECK-SC-001 画面契約・3桁の確認計画ID・既存台帳の整合](../assurance/tests/suites/screen-contracts.yaml) | validate | 2 | — | — |
| [CHECK-SC-002 17契約のデータ段階と同じ原画面の状態違いを保持](../assurance/tests/suites/screen-contracts.yaml) | view | 4 | — | — |
| [CHECK-SC-003 調整中の詳細仕様から代替一覧・未実施計画・画面契約を逆引き](../assurance/tests/suites/screen-contracts.yaml) | view | 1 | — | — |
| [CHECK-SC-004 一つの原画面から調整中と自院確定後の両契約を逆引き](../assurance/tests/suites/screen-contracts.yaml) | view | 1 | — | — |
| [CHECK-SC-005 画面契約の一覧をYAMLから同じ内容へ再生成](../assurance/tests/suites/screen-contracts.yaml) | report | 3 | — | — |
| [CHECK-SC-006 遷移ボタン禁止の画面へのボタン追加を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 2 | — | — |
| [CHECK-SC-007 同じ契約内の表示・非表示の衝突を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 2 | — | — |
| [CHECK-SC-008 存在しない原画面への遷移を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 1 | — | — |
| [CHECK-SC-009 要求との対応が空の契約を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 2 | — | — |
| [CHECK-SC-010 契約への実行済みの混入を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 1 | — | — |
| [CHECK-SC-011 遷移指定と空の遷移先の矛盾を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 2 | — | — |
| [CHECK-SC-012 未知のデータ段階を拒否](../assurance/tests/suites/screen-contracts.yaml) | validate | 1 | — | — |
| [CHECK-SC-013 負例を復元して整合を確認](../assurance/tests/suites/screen-contracts.yaml) | validate | 2 | — | — |
| [CHECK-STD-001 基準台帳の構造・資料・判断参照を検証](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-002 ラボの適用版・範囲を確定した3件と公開根拠待ち1件を区別](../assurance/tests/suites/external-standards.yaml) | view | 2 | — | — |
| [CHECK-STD-003 SPEC-R64から4基準へ逆引き](../assurance/tests/suites/external-standards.yaml) | view | 1 | — | — |
| [CHECK-STD-004 基準一覧をYAMLから同じ内容に再生成](../assurance/tests/suites/external-standards.yaml) | report | 14 | — | — |
| [CHECK-STD-005 未合意のまま採用資料を指定する矛盾を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-006 採用版の資料指定漏れを拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-007 採用判断の合意記録漏れを拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-008 調査記録を採用合意として使うことを拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-009 版候補以外の資料で採用を確定することを拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-010 コピー内で合意済み判断と候補資料を揃えれば採用状態を記録可能](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-011 対象外にも合意記録を必須とする](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-012 コピー内で合意済み判断があれば対象外を記録可能](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-013 採用模擬と負例を復元し原本で整合を確認](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-014 別の基準に対する採用合意を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-015 対象外の判断を採用に使う誤りを拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-016 同じ基準の別の版への合意を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-017 適用範囲の欠落を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-018 確認待ちに合意への参照を置く矛盾を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-019 合意の誤用を復元しラボの版と確認待ちを維持](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-020 合意記録だけに資料が多い場合を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-021 台帳だけに資料が多い場合を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-022 4基準の確認前にWP-20-05の完了を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-023 4基準の確認前にWP-60-02の完了を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-024 全体受入から1基準を外す変更を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-025 全件を復元して受入条件と調査記録を検証](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-026 判断と台帳が一致しても基準日後の令和7年度版の採用を拒否](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-STD-027 版の取り違えを復元して全件の整合を確認](../assurance/tests/suites/external-standards.yaml) | validate | 2 | — | — |
| [CHECK-T-001 操作26件と閲覧15件を対応台帳で表示する](../assurance/tests/suites/traceability.yaml) | view | 2 | — | — |
| [CHECK-T-002 実際の全業務操作と対応台帳のモデル参照が一致する](../assurance/tests/suites/traceability.yaml) | action | 1 | — | — |
| [CHECK-T-003 業務ダッシュボードの全閲覧区画と対応台帳が一致する](../assurance/tests/suites/traceability.yaml) | view | 2 | — | — |
| [CHECK-T-004 要求・出典・評価を結合して未実現の条件も残す](../assurance/tests/suites/traceability.yaml) | view | 3 | — | — |
| [CHECK-T-005 操作の個票に仕様・検証・限界を表示する](../assurance/tests/suites/traceability.yaml) | view | 2 | — | — |
| [CHECK-T-006 仕様側の個票から対応する確定操作へ戻れる](../assurance/tests/suites/traceability.yaml) | view | 1 | — | — |
| [CHECK-T-007 実験用追加を原仕様の実装と区別する](../assurance/tests/suites/traceability.yaml) | view | 1 | — | — |
| [CHECK-T-008 仕様参照の欠落を拒否](../assurance/tests/suites/traceability.yaml) | validate | 2 | — | — |
| [CHECK-T-009 実験用追加の判断欠落を拒否](../assurance/tests/suites/traceability.yaml) | validate | 2 | — | — |
| [CHECK-T-010 削除・改名されたモデルへの参照を検出](../assurance/tests/suites/traceability.yaml) | validate | 2 | — | — |
| [CHECK-T-011 原機能行を末端仕様の代わりに結ぶ誤りを拒否](../assurance/tests/suites/traceability.yaml) | validate | 2 | — | — |
| [CHECK-T-012 負例を復元して参照・構造に誤りがないことを確認](../assurance/tests/suites/traceability.yaml) | validate | 2 | — | — |
| [CHECK-T-013 対応表はYAMLとYDEのビューから再生成できる](../assurance/tests/suites/traceability.yaml) | report | 1 | — | — |
| [CHECK-TM-001 時間モデルのスキーマと参照](../assurance/tests/suites/time-control.yaml) | validate | 2 | — | — |
| [CHECK-TM-002 次へ相当は月をまたぐ599秒で成功](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-003 最初の画像時刻を確認記録に保持](../assurance/tests/suites/time-control.yaml) | view | 1 | — | — |
| [CHECK-TM-004 次へ相当は期限・開始前を拒否: 2026-12-01T00:05:00](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-005 次へ相当は期限・開始前を拒否: 2026-12-01T00:05:01](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-006 次へ相当は期限・開始前を拒否: 2026-11-30T23:54:59](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-007 画像付き登録は599秒で2画像を登録](../assurance/tests/suites/time-control.yaml) | action | 2 | — | — |
| [CHECK-TM-008 登録しても最初の画像時刻をリセットしない](../assurance/tests/suites/time-control.yaml) | view | 2 | — | — |
| [CHECK-TM-009 画像付き登録は期限・開始前を拒否: 2026-12-01T00:05:00](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-010 画像付き登録は期限・開始前を拒否: 2026-12-01T00:05:01](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-011 画像付き登録は期限・開始前を拒否: 2026-11-30T23:54:59](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-012 観測日時を指定: 2026-12-01T00:04:59](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-013 599秒では画像と事案を公開範囲に残す](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-014 観測日時を指定: 2026-12-01T00:05:00](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-015 600秒で画像だけ公開範囲から除く](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-016 観測日時を指定: 2026-12-01T00:05:01](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-017 601秒でも画像を非表示にする](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-018 非表示後も原本と画像参照は保持される（認可の残差）](../assurance/tests/suites/time-control.yaml) | view | 1 | — | — |
| [CHECK-TM-019 観測日時を指定: 2026-12-01T08:59:59](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-020 初期事案の登録48時間の1秒前](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-021 観測日時を指定: 2026-12-01T09:00:00](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-022 48時間ちょうどで初期事案を非表示](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-023 観測日時を指定: 2026-12-01T09:00:01](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-024 48時間の1秒後も初期事案を非表示](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-025 観測日時を指定: 2026-12-03T00:04:59](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-026 画像付き事案も登録48時間で非表示](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-027 観測日時を指定: 2026-11-29T08:59:59](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-028 登録前の観測日時では未公開](../assurance/tests/suites/time-control.yaml) | view | 3 | — | — |
| [CHECK-TM-029 秒省略・空白区切りで閏日をまたぐ9分](../assurance/tests/suites/time-control.yaml) | action | 0 | — | — |
| [CHECK-TM-030 年をまたぐ600秒も期限切れ](../assurance/tests/suites/time-control.yaml) | action | 0 | 10分 | — |
| [CHECK-TM-031 無効な観測日付を拒否](../assurance/tests/suites/time-control.yaml) | action | 0 | 日時 | — |
| [CHECK-TM-032 画像ファイル欠落を拒否](../assurance/tests/suites/time-control.yaml) | action | 0 | missing.svg | — |
| [CHECK-TM-033 追加画像の拡張子不備を拒否](../assurance/tests/suites/time-control.yaml) | action | 0 | png / jpg / jpeg / svg | — |
| [CHECK-TM-034 画像なし登録の既存経路は維持](../assurance/tests/suites/time-control.yaml) | action | 1 | — | — |
| [CHECK-TM-035 画像なし経路への画像パラメータ混入を拒否](../assurance/tests/suites/time-control.yaml) | action | 0 | firstImage | — |
| [CHECK-TM-036 登録時点で10分経過する不整合な原本を検出](../assurance/tests/suites/time-control.yaml) | validate | 1 | — | — |
| [CHECK-TM-037 負例の復元後の検証](../assurance/tests/suites/time-control.yaml) | validate | 2 | — | — |
| [CHECK-WE-001 具体作業と見積の参照・境界](../assurance/tests/suites/work-estimates.yaml) | validate | 3 | — | — |
| [CHECK-WE-002 重複計上しない8行の見積と完了した作業の残量0](../assurance/tests/suites/work-estimates.yaml) | view | 2 | — | — |
| [CHECK-WE-003 当面3目標16〜30時間・次段階3〜5時間・検証待ち12〜18時間を分離](../assurance/tests/suites/work-estimates.yaml) | view | 1 | — | — |
| [CHECK-WE-004 進捗ダッシュボードから見積と前提へ辿れる](../assurance/tests/suites/work-estimates.yaml) | view | 2 | — | — |
| [CHECK-WE-005 見積YAMLから同じMarkdownを再生成](../assurance/tests/suites/work-estimates.yaml) | report | 9 | — | — |
| [CHECK-WE-006 上限下限の逆転を検出](../assurance/tests/suites/work-estimates.yaml) | validate | 2 | — | — |
| [CHECK-WE-007 完了した具体作業への残量を検出](../assurance/tests/suites/work-estimates.yaml) | validate | 2 | — | — |
| [CHECK-WE-008 工程への工数割当を検出](../assurance/tests/suites/work-estimates.yaml) | validate | 2 | — | — |
| [CHECK-WE-009 同じ具体作業への二重割当を検出](../assurance/tests/suites/work-estimates.yaml) | validate | 2 | — | — |
| [CHECK-WE-010 負例を復元して見積の整合を確認](../assurance/tests/suites/work-estimates.yaml) | validate | 3 | — | — |

## YDE標準の状態遷移検証

原本は[状態遷移シナリオ](../assurance/behavior/care.yaml)です。各ケースを同じ初期データから独立に計画します。
登録の入口はGAP-08として残し、業務スイートで初期状態・履歴を確認します。

| ケース | 操作 | 受け手 | 前の状態 | 後の状態 | 期待判定 |
|---|---|---|---|---|---|
| LIFE-CONFIRM | confirm-case | PA-000001 |   - case-coordinating |   - case-confirmed | MATCHED |
| LIFE-WITHDRAW | withdraw-case | PA-000002 |   - case-confirmed |   - case-coordinating | MATCHED |

## 検証処理の負例

原本は[共通ランナーの負例](../assurance/tests/runner-probes.yaml)です。全実行時に、意図した失敗が記録されることを確認します。

| 負例 | 期待する失敗理由 |
|---|---|
| PROBE-01 期待値の不一致を失敗として記録する | 期待値と一致しません |
| PROBE-02 比較値の欠落を成功にしない | 比較する値がありません |
| PROBE-03 未知の比較方法をYDEスキーマが拒否する | 実行前の YDE 検証に失敗しました |
| PROBE-04 拒否されるはずの操作の成功を失敗にする | 拒否すべき操作が成功しました |
| PROBE-05 件数の真偽値を整数と同一視しない | 比較方法の期待値の型が不正です |

## 人による確認計画（未実施）

自動テストは計画の構造と参照を検証します。以下の操作や訓練を実施した記録ではありません。


### REVIEW-100 登録完了画面の保存済み情報と患者番号の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-100.yaml) / [対象仕様](../catalog/specifications/SPEC-R100.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 登録完了画面に、プラットフォームへ登録した情報と採番された患者番号を表示する。
- 期待結果: 完了画面の内容と保存済みレコードを照合し、自動採番した患者番号を確認できることを確かめる。採番そのものはSPEC-R01で別評価する。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-101 登録完了から通知先医療機関一覧へのリンクの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-101.yaml) / [対象仕様](../catalog/specifications/SPEC-R101.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 登録完了画面に、患者登録通知を送信した医療機関の一覧画面へ遷移するリンクを表示する。
- 期待結果: 完了画面のリンクから、同じ患者の通知先医療機関一覧へ進めることを確認する。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-102 通知先医療機関名の一覧表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-102.yaml) / [対象仕様](../catalog/specifications/SPEC-R102.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 入力時に選んだ二次医療圏に属し、患者登録通知の通知先となる医療機関名を一覧表示する。
- 期待結果: 複数医療圏・複数番号を持つ病院を含むケースで病院名の集合を通知先と照合する。通知予定の模擬記録を実送信成功とみなさない。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-103 完了ボタンから患者情報入力画面へ戻るの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-103.yaml) / [対象仕様](../catalog/specifications/SPEC-R103.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 画面遷移図に従い、登録完了画面の「完了」から患者情報入力画面へ戻る。
- 期待結果: 完了操作で入力画面へ戻ることを確認する。次患者の開始時に値・画像・時刻・QR由来情報をどう初期化するかは判断待ちとする。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-104 調整中の患者詳細の表示項目と氏名・生年月日の非表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-104.yaml) / [対象仕様](../catalog/specifications/SPEC-R104.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 搬送先調整中の患者詳細では、患者番号・状態・登録日時・年齢・性別・出動場所・主訴等・意識レベル・バイタル・救急隊・車両番号を表示し、氏名・生年月日は表示しない。
- 期待結果: 調整中の詳細画面の各表示項目を原行と照合し、氏名と生年月日が出ないことを確認する。汎用フォームや直接参照の認可はSPEC-R14等と別に扱う。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-105 自院確定後の患者詳細に氏名・生年月日を表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-105.yaml) / [対象仕様](../catalog/specifications/SPEC-R105.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 自院が受入確定した患者の詳細には、調整中の詳細項目に加えて氏名・生年月日を表示する。
- 期待結果: 自院確定後の詳細項目を照合する。他院による確定後の閲覧不可はSPEC-R14、48時間の条件はSPEC-R15で別評価する。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-106 出動場所から地図へのリンクの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-106.yaml) / [対象仕様](../catalog/specifications/SPEC-R106.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 患者詳細の出動場所にGoogleMapのハイパーリンクを設ける。出動場所はGPS由来の目安として扱う。
- 期待結果: 調整中・自院確定後の詳細から該当地点へ遷移することを架空座標で確認する。位置情報の自動取得はSPEC-R17で別評価する。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-107 患者詳細の添付画像サムネイルと拡大画面への遷移の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-107.yaml) / [対象仕様](../catalog/specifications/SPEC-R107.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 患者詳細に紐づく登録済み画像をサムネイル表示し、押下すると画像拡大表示画面を開く。
- 期待結果: 登録済み画像とサムネイルが対応し、選んだ画像の拡大画面へ進むことを確認する。入力中の画像候補表示SPEC-R95と画像公開期限SPEC-R51を区別する。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-108 同一タブ内の画像拡大表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-108.yaml) / [対象仕様](../catalog/specifications/SPEC-R108.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 患者に紐づく画像を、同一タブ内でページ遷移して拡大表示する。
- 期待結果: 対象端末で画像が同一タブに拡大表示されることを確認する。ポップアップは原資料の将来検討案として保持し、現行の必須条件へ混ぜない。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-109 調整中患者一覧のホーム表示と対象条件の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-109.yaml) / [対象仕様](../catalog/specifications/SPEC-R109.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空患者と認証済みの参加医療機関2院を準備する。選択した通知圏の内外に各1院を置く。登録時刻、通知記録、閲覧者と所属、回答の有無、確定先を記録する。
- 操作・確認手順: 両院でホームとナビゲーションから公開期間内の同じ調整中患者を確認する。通知先の病院で確定し、他院の一覧と直接参照を確認する。期限到達後に再確認する。
- 期待結果: 調整中・自院確定・他院確定を用意し、対象条件とホーム/メニューからの入口を確認する。認証済みで閲覧条件を満たす参加医療機関を通知先・通知先外に分け、公開期間内の同じ調整中患者を双方から確認する。確定後は他院からの参照を拒否し、公開期限後は一覧に出さない。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-110 調整中一覧の表示項目と自院回答の空欄の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-110.yaml) / [対象仕様](../catalog/specifications/SPEC-R110.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 調整中一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・自院の受入可否回答を表示する。未回答の場合は一覧の回答欄を空欄とする。
- 期待結果: 二つの医療機関で回答を変え、自院の回答だけが受入可/受入不可として表示され、未回答時は空欄であることを確認する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-111 調整中一覧の定期自動リロードの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-111.yaml) / [対象仕様](../catalog/specifications/SPEC-R111.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 調整中一覧を継続して開いている間、可能な限り最新の状態を表示するため定期的に自動リロードする。
- 期待結果: 別の利用者による登録・回答・確定を、手動更新せず一覧へ反映できるか確認する。間隔・更新遅延の基準は原資料に数値がなく、設計時に合意する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-112 自院確定患者一覧の対象条件と入口の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-112.yaml) / [対象仕様](../catalog/specifications/SPEC-R112.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: ナビゲーションから自院が受入確定した患者一覧を開き、受入確定した医療機関が自院である患者を表示する。
- 期待結果: 自院・他院の確定患者と調整中患者を用意し、対象条件と入口を確認する。認証済みの所属医療機関を基準にし、任意の病院ID指定を認可と扱わない。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-113 自院確定患者一覧の表示項目の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-113.yaml) / [対象仕様](../catalog/specifications/SPEC-R113.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 自院確定一覧に患者番号・登録日時・年齢・性別・主訴/その他既往歴等・救急隊を表示する。
- 期待結果: 一覧の列を原行と照合する。詳細画面で必要な氏名・生年月日の表示条件を、一覧の指定列に自動で持ち込まない。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-114 ヘッダー検索と患者番号末尾による検索の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-114.yaml) / [対象仕様](../catalog/specifications/SPEC-R114.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 医療機関サイトのヘッダーから患者番号を入力して検索する。簡易ガイドでは患者番号の末尾の数字による検索を案内する。
- 期待結果: 番号全体と末尾数字で対象患者を検索できるか確認する。最小桁数・空入力・ゼロ件・並び順は記載がなく、勝手に完全一致だけへ限定しない。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-115 検索結果一覧の表示項目の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-115.yaml) / [対象仕様](../catalog/specifications/SPEC-R115.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 検索結果一覧に患者番号・状態・登録日時・年齢・性別・主訴/その他既往歴等・救急隊・搬送先医療機関を表示する。
- 期待結果: 調整中と確定済みの検索結果を用い、状態・搬送先を含む列を照合する。可視範囲と48時間条件はSPEC-R14/15と併せて確認する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-116 三つの患者一覧から同じ患者の詳細への遷移の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-116.yaml) / [対象仕様](../catalog/specifications/SPEC-R116.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 調整中一覧・自院確定一覧・検索結果一覧の患者番号を押すと、選んだ患者の詳細画面へ遷移する。
- 期待結果: 三つの入口で別の患者を選び、遷移後の患者番号・状態・表示条件が選択した患者と一致することを確認する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-117 患者別の自院・他院の受入可否一覧の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-117.yaml) / [対象仕様](../catalog/specifications/SPEC-R117.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 対象患者に紐づく受入可否レコードを一覧表示し、自院の回答と他院の回答をともに参照する。
- 期待結果: 二患者・二医療機関の回答を用意し、選択患者の自院・他院の回答が表示され、別患者の回答は混在しないことを確認する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-118 患者詳細のすべて表示から受入可否一覧への遷移の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-118.yaml) / [対象仕様](../catalog/specifications/SPEC-R118.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 患者詳細の「すべて表示」から、その患者の受入可否一覧へ進む。
- 期待結果: 一覧へ移っても選択患者が引き継がれることを確認する。×やブラウザバックによる戻りの共通注記を併せて確認する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-119 自院の回答・確定に連動する現在の対応状況の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-119.yaml) / [対象仕様](../catalog/specifications/SPEC-R119.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 患者詳細に「現在の対応状況」を表示し、自院の受入可否回答と受入確定の登録状況に連動させる。
- 期待結果: 患者と閲覧医療機関を切り替え、回答・回答変更・確定・取り下げ後の表示を確認する。明記された文言はSPEC-R122/R124/R126へ対応づける。通信中・失敗時・競合時を含む全状態の表示優先順は未確定のまま管理する。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-120 未回答かつ未確定の場合の対応状況の文言の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-120.yaml) / [対象仕様](../catalog/specifications/SPEC-R120.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 二患者・二医療機関で、未回答・受入可・受入不可・自院確定・他院確定を区別して準備する。患者番号と閲覧医療機関、登録日時を記録する。
- 操作・確認手順: 自院が受入可否を未回答で受入確定も未登録の場合、患者詳細の現在の対応状況に「受入可否未回答」を表示する。
- 期待結果: 自院の未回答・未確定条件で文言を確認する。他院が回答済みでも自院の回答と取り違えず、一覧の未回答時の空欄とは分ける。
- 残す証跡: 選択した患者・閲覧医療機関・検索文字列・回答/確定の変更前後・表示文言・遷移先・更新時刻・画面記録を残す。実施日時と結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は実画面、定期更新、認証・認可、実際の業務操作の確認を意味しない。

### REVIEW-121 調整中の詳細に受入可・受入不可ボタンを表示するの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-121.yaml) / [対象仕様](../catalog/specifications/SPEC-R121.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 搬送先調整中の患者詳細に「受入可」「受入不可」ボタンを配置する。初回回答と登録済み回答の更新を、対象患者・自院の回答の有無で区別する。
- 期待結果: 未回答・受入可・受入不可の各条件で両ボタンを確認する。既存の初回回答と回答更新の操作へ対応づけるが、汎用メニューがあるだけで専用ボタンの実現としない。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-122 回答登録・更新後の現在の対応状況を表示するの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-122.yaml) / [対象仕様](../catalog/specifications/SPEC-R122.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 自院の受入可否を登録又は変更したとき、患者詳細の現在の対応状況を「受入可」又は「受入不可」に更新する。同じ回答の再押下では回答レコードを更新しない。
- 期待結果: 初回の可/不可、可から不可、不可から可、同じ回答の再押下で、選択患者・自院の回答と表示を照合する。データの無変更はSPEC-R06、画面への反映は本仕様で区別する。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-123 詳細の受入確定ボタンから確認画面を開くの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-123.yaml) / [対象仕様](../catalog/specifications/SPEC-R123.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 調整中の患者詳細の「受入確定」ボタンから、受入確定を登録するか確認する受入確定登録画面を開く。
- 期待結果: 同じ患者・自院の文脈で確認画面へ進み、画面を開く段階と電話確認後の実行段階を区別する。開いただけで確定を実行しないことを確認する。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-124 電話確認後の確定ボタンと確定後の表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-124.yaml) / [対象仕様](../catalog/specifications/SPEC-R124.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 受入確定登録画面で「救急隊と電話し受入確定」を押下して確定し、患者詳細の現在の対応状況を「受入確定」に更新する。
- 期待結果: 電話での合意と申告を区別して確認し、実行ボタンの原文・患者・自院・確定後の表示を確認する。状態と搬送先の保存はSPEC-R07/R09で扱い、実行後の画面遷移先は未指定として残す。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-125 自院確定の詳細から取り下げ確認画面を開くの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-125.yaml) / [対象仕様](../catalog/specifications/SPEC-R125.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 自院が受入確定した患者詳細に「受入確定の取り下げ」ボタンを配置し、取り下げるかを確認する画面を開く。
- 期待結果: 自院確定・他院確定・調整中を区別し、対象患者を引き継いで取り下げ確認画面を開く。開くだけの段階と取り下げを実行する段階を分け、実行ボタンの表記はSPEC-R26の判断待ちを維持する。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-126 取り下げ後の現在の対応状況を自院回答から表示するの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-126.yaml) / [対象仕様](../catalog/specifications/SPEC-R126.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 受入確定を取り下げた後、現在の対応状況を自院の回答登録状況に合わせて「受入可否未回答」「受入可」「受入不可」に更新する。
- 期待結果: 自院の回答なし・可・不可の3条件で取り下げ、表示文言を照合する。他院の回答を用いず、状態と搬送先の更新はSPEC-R10と区別する。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-127 医療機関画面の共通の戻り操作の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-127.yaml) / [対象仕様](../catalog/specifications/SPEC-R127.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: 架空の二患者・二医療機関と、自院回答なし/可/不可・調整中/自院確定/他院確定を準備する。対象版・患者・閲覧医療機関・電話確認の状況を記録する。
- 操作・確認手順: 医療機関向け画面遷移図の注記に従い、×ボタンやブラウザバックによって前画面へ遷移可能とする。
- 期待結果: 経路の異なる患者詳細・一覧・確認画面で前画面への復帰を確認する。各画面の×の配置、履歴がない場合、値の保持、保存や取り消しとの関係は未指定であり、固定の画面IDや業務のUndoへ読み替えない。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-128 認証状態による入口と認証完了後の遷移の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-128.yaml) / [対象仕様](../catalog/specifications/SPEC-R128.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 医療機関利用者・画面/認証設計担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: 医療機関サイトURLからログイン状態では搬送先調整中の患者一覧（ホーム）、ログアウト状態ではログイン画面へ進む。ログイン押下後は二要素認証の完了時にホームへ遷移する。
- 期待結果: ログイン状態とログアウト状態の両入口、両要素完了後のホーム遷移を確認する。片方の入力だけでは完了と扱わない。認証の実体はSPEC-R21で別に評価する。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-129 ログイン画面からパスワード再設定を開くの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-129.yaml) / [対象仕様](../catalog/specifications/SPEC-R129.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面/認証設計担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: ログイン画面の「パスワードをお忘れですか？」からパスワードリセット画面を開く。
- 期待結果: 医療機関ユーザーがログイン画面から再設定の入口へ進める。リンクを開くだけでパスワード変更や認証完了を起こさない。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-130 再設定メールの受信と変更後パスワードの入力の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-130.yaml) / [対象仕様](../catalog/specifications/SPEC-R130.yaml) / [差異と確認先](../assurance/gaps/GAP-11.yaml)

- 確認する人: 医療機関利用者・画面/認証設計担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: パスワードを忘れた医療機関ユーザーが自ら変更する手順に、パスワードリセット用メールの受信と変更後パスワードの入力を含める。
- 期待結果: 試験用ユーザーでメール受信から新しいパスワードの入力・変更までを確認する。送信先の決定、URLの期限/再使用、パスワード規則、再設定後の遷移・セッションの扱いは原資料から確定できず、設計時の確認事項に残す。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-131 救急隊・医療機関向けのポリシー公開画面の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-131.yaml) / [対象仕様](../catalog/specifications/SPEC-R131.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 救急隊・医療機関利用者・画面/情報管理担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: 救急隊・医療機関向けに公開するページで、プライバシーポリシーの文言を表示する。
- 期待結果: 両方の入口から公開する文言を閲覧でき、表示する本文と版を確認できる。本文の利用・提供・受付・改定条件はSPEC-R71〜77として別に評価する。画面の戻り先、同意チェック、版同意の保存は指定されていない。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-132 患者情報登録フォームのフッターからポリシーを開くの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-132.yaml) / [対象仕様](../catalog/specifications/SPEC-R132.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 救急隊・医療機関利用者・画面/情報管理担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: 患者情報登録Webフォームのフッターに、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。
- 期待結果: 患者情報入力画面のフッターからポリシーを開ける。別タブか同一タブか、戻り時の未登録値の保持は未指定であり、登録実行や同意取得に読み替えない。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-133 ログイン画面からポリシーを開くの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-133.yaml) / [対象仕様](../catalog/specifications/SPEC-R133.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 医療機関利用者・画面/認証設計担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: 医療機関向けサイトのログイン画面に、プライバシーポリシー画面へアクセスするハイパーリンクを配置する。
- 期待結果: ログイン画面から認証を完了する前にポリシーを開ける。リンクの配置はログイン画面であり、救急隊フォームと同じフッター位置を要求したことにはしない。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-134 ログイン後の共通ヘッダーからログアウトするの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-134.yaml) / [対象仕様](../catalog/specifications/SPEC-R134.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 医療機関利用者・画面/認証設計担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: 医療機関サイトのログイン後の各画面で、ヘッダーのユーザアイコン「ログアウト」からログイン画面へ遷移できる。
- 期待結果: 各対象画面からログアウトを選び、ログイン画面へ進むことを確認する。サーバー側セッション失効、他端末・他タブ、ブラウザバックや直接URLの認可は別に確認が必要で、遷移だけを失効の証明としない。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-135 医療機関による救急隊入力内容の変更禁止の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-135.yaml) / [対象仕様](../catalog/specifications/SPEC-R135.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 医療機関利用者・認可設計/試験担当
- 実施前の合意: 認可を実装した試験環境、医療機関2院の試験用アカウント、架空患者を用意する。実患者・本番資格情報を使わない。
- 初期条件: 救急隊入力の各値を保存し、調整中・自院確定・他院確定の事案を用意する。
- 操作・確認手順: 画面・直接URL・API等から患者入力値の変更を試みる。受入確定・取り下げを別に実行し、搬送管理と入力内容の前後差分を比較する。
- 期待結果: 医療機関による患者入力の変更は拒否され、許可された搬送管理の変更だけが反映される。失敗時も入力内容を保持する。
- 残す証跡: 役割・対象事案の状態・経路・操作前後の値と拒否結果・モデル/実行環境版を別の実行記録へ保存する。
- 限界: 未実施の確認計画。YDEでの模擬所属・ビューの非表示・操作の限定は全編集経路の認可を実現しない。

### REVIEW-136 救急隊の患者情報登録フォームのログイン不要入口の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-136.yaml) / [対象仕様](../catalog/specifications/SPEC-R136.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 認証セッションのないブラウザと、架空の救急隊・患者入力を用意する。
- 操作・確認手順: 救急隊用の登録フォームURLを新規ブラウザセッションで開く。医療機関用ログイン入口とは別の経路であることを確認し、入力開始までの画面を記録する。
- 期待結果: 認証セッションを持たない試験端末から登録フォームを開き、医療機関向けログインやアカウント作成を要求されず患者情報の入力を開始できることを確認する。患者一覧・詳細の閲覧権限や医療機関向け入口とは別に確認する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 YDEのローカル登録操作はあるが、匿名で到達できる専用Webフォームと公開範囲は未実装。

### REVIEW-137 QRコードの紙媒体と救急車車両番号の一致の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-137.yaml) / [対象仕様](../catalog/specifications/SPEC-R137.yaml) / [差異と確認先](../assurance/gaps/GAP-10.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 異なる車両番号の試験用QRを2枚、対応する試験車両表示を2つ用意する。付属の読取不能SVGをQRの実物として用いない。
- 操作・確認手順: 紙を配置し、QRを読んで表示された車両番号と配置先を照合する。意図的な取り違えを確認し、QR台帳の更新と紙の差し替えの記録を区別する。
- 期待結果: 試験用の紙媒体QRを読み取り、プリセットされる車両番号・QR台帳の車両番号・配置先の試験車両番号が一致することを確認する。別車両用の紙を配置した例を不一致として識別する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 QR台帳の登録・更新は可能だが、QR生成・読取と実際の紙の配置は未実施。

### REVIEW-138 SMS受信用電話番号の必須・形式と例外入力の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-138.yaml) / [対象仕様](../catalog/specifications/SPEC-R138.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 未入力、試験用の登録済み番号、ハイフンを含む番号、例外「+」を用意する。桁数等の未指定の境界は先に合意する。
- 操作・確認手順: 各入力をフォームへ入れ、確定される値と案内を比較する。ハイフンの拒否/正規化の方式を記録し、「+」の許容と通知省略を通常番号の形式から分けて確認する。
- 期待結果: 未入力を有効な入力として確定させず、通常の電話番号をハイフンなしで扱うことを確認する。ハイフン付き値がそのまま正規値として確定されないことと、「+」はマスタ照合エラーを出さず救急隊へのSMSを省略することを別々に確認する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 登録時の必須・マスタ照合の代替はあるが、専用入力欄の電話番号型・ハイフン制御は未実装。

### REVIEW-139 入力画面での電話番号マスタ不一致エラー表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-139.yaml) / [対象仕様](../catalog/specifications/SPEC-R139.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 登録済みと未登録の架空番号、「+」を用意する。表示の発火タイミングは実証時設定等と照合する。
- 操作・確認手順: 同じ入力画面で3種類の値を入力し、案内の有無と表示位置を確認する。登録時に返るCLIエラーとフォーム内の表示を別の証跡にする。
- 期待結果: 登録済み番号、マスタにない試験番号、「+」を入力して表示を比較し、マスタ不一致は患者情報入力画面で案内されること、登録済み番号と「+」ではそのエラーが出ないことを確認する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 登録操作は未登録番号を拒否するが、患者入力画面のマスタ照合エラー表示は未実装。

### REVIEW-140 入力不備のエラー表示と確認画面への遷移禁止の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-140.yaml) / [対象仕様](../catalog/specifications/SPEC-R140.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 入力画面と確認画面を区別できる環境、正常入力と3種類の不備を用意する。EVM各桁の受入例は資料/依頼者との合意後に追加する。
- 操作・確認手順: 各不備を単独で入れて次へを押し、画面のエラーと遷移しなかったことを記録する。修正後に進む正常系も試す。日付/GCSを登録時に拒否した結果とは別に記録する。
- 期待結果: 他の入力を正常に保ち、生年月日の無効日付、GCSの不正形式/合意したEVM範囲外、SMS番号の未入力を1条件ずつ設定する。次へ操作で該当するエラーが表示され、確認画面へ進まないことを各ケースで確認する。値を修正した正常系も比較する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 日付等の登録時検査はあるが、3条件を入力画面で案内して確認画面への遷移を止める専用フローは未実装。

### REVIEW-141 入力から確認への遷移時のGPS位置取得の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-141.yaml) / [対象仕様](../catalog/specifications/SPEC-R141.yaml) / [差異と確認先](../assurance/gaps/GAP-05.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 固定した試験位置を返す端末またはテスト用GPS応答を用意する。実患者や実災害の位置は使わない。
- 操作・確認手順: 入力から確認へ進む操作とGPS呼出しの時刻/結果を対応づけ、登録前の入力状態と登録後の出動場所を比較する。拒否・失敗・再遷移は未指定ケースとして別に記録する。
- 期待結果: 位置取得を許可した試験端末で入力から確認へ進み、その遷移に対応する取得結果が確認対象の患者情報へ渡され、登録後の出動場所へ記録されることを確認する。手入力した座標や登録後に取得した座標で代用しない。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 位置の値を渡す代替はあるが、端末GPSと確認画面への遷移の接続は未実装。

### REVIEW-142 救急隊への登録完了SMSの本文項目の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-142.yaml) / [対象仕様](../catalog/specifications/SPEC-R142.yaml) / [差異と確認先](../assurance/gaps/GAP-02.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 異なる登録日時・患者番号・通知先医療機関を持つ架空患者2件と、通知先を検査できる試験環境を用意する。
- 操作・確認手順: 登録完了時の本文と当該患者の値を比較し、通知先一覧リンクを開いて対象患者と医療機関を確認する。「+」では救急隊への送信がないことを別ケースで確認する。
- 期待結果: 架空患者の登録結果と救急隊宛て本文を照合し、患者番号・登録日時・年齢・性別・主訴/その他既往歴等が一致し、リンク先が当該患者に通知した医療機関の一覧であることを確認する。他患者や単なるモデル識別文字列のリンクと取り違えない。「+」の場合は本文の送信を省く。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 主要項目の模擬通知記録はあるが、実SMSの本文組立・表示と到達可能な一覧URLは未実装。

### REVIEW-143 救急隊への受入可否回答SMSの本文項目の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-143.yaml) / [対象仕様](../catalog/specifications/SPEC-R143.yaml) / [差異と確認先](../assurance/gaps/GAP-02.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 医療機関2院の架空回答を、患者登録日時とは異なる回答日時で用意する。
- 操作・確認手順: 回答の新規登録と変更を行い、それぞれの本文4項目を当該回答レコードと照合する。「+」では救急隊宛通知が生成/送信されないことを確認する。
- 期待結果: 初回回答と回答変更のそれぞれについて、対象の回答レコードと本文の患者番号・医療機関・受入可否・回答日時が一致することを確認する。別の医療機関の回答や患者登録日時と混同しない。「+」の通知省略も確認する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 回答内容の模擬通知は記録するが、実SMS本文の組立・表示は未実装。

### REVIEW-144 他院確定患者を参照できないときの画面エラーの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-144.yaml) / [対象仕様](../catalog/specifications/SPEC-R144.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 試験用の医療機関2院のアカウントと、片方で受入確定した架空患者を用意する。
- 操作・確認手順: 他院確定患者への一覧からの遷移や直接URLを試し、認可結果と画面案内を同時に記録する。アクセス拒否と一覧の非表示を区別する。
- 期待結果: 医療機関Aで確定した架空患者へ医療機関Bの画面から遷移を試み、参照が拒否されて画面にエラーが表示されることを確認する。行を一覧から隠すだけ、CLI/APIのエラーだけで画面案内を満たしたとしない。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 YDEのビューによる選別はあるが、医療機関の認可と参照拒否時の専用画面表示は未実装。

### REVIEW-145 救急隊への受入確定SMSの本文項目の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-145.yaml) / [対象仕様](../catalog/specifications/SPEC-R145.yaml) / [差異と確認先](../assurance/gaps/GAP-02.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 登録・回答・確定の日時がそれぞれ異なる架空患者と、医療機関2院を用意する。
- 操作・確認手順: 電話合意の試験入力の後に確定し、本文の3項目を確定結果と照合する。「+」による送信省略を別ケースで確認する。
- 期待結果: 受入確定を行った事案の患者番号・確定医療機関・確定登録日時が本文と一致することを確認する。回答した別の医療機関や回答日時、患者登録日時と混同しない。「+」の通知省略も確認する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 確定の模擬通知は記録するが、実SMS本文の組立・表示は未実装。

### REVIEW-146 取り下げ後の全医療機関への再表示と48時間条件の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-146.yaml) / [対象仕様](../catalog/specifications/SPEC-R146.yaml) / [差異と確認先](../assurance/gaps/GAP-23.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 元確定先と他院の試験ユーザー、48時間未満/ちょうど/経過後の架空事案を用意する。期限到達と取り下げの優先を事前に合意する。
- 操作・確認手順: 各時刻条件で取り下げ前後の一覧・詳細を両院から確認する。48時間未満の再表示と、期限境界の判断待ちケースを分けて記録する。
- 期待結果: 登録から48時間未満の取り下げ事案について、元確定先・他院の両方から一覧と詳細を表示できることを確認する。48時間ちょうど/経過後に取り下げた場合や、再表示後に48時間へ到達した場合の期待値はDEC-24の合意後に確定し、未合意のまま充足としない。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 再調整状態へ戻す代替はあるが、全医療機関の認可と48時間非表示との優先関係が未確定。DEC-24の採用判断前に一致と判定しない。

### REVIEW-147 救急隊への受入確定取り下げSMSの本文項目の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-147.yaml) / [対象仕様](../catalog/specifications/SPEC-R147.yaml) / [差異と確認先](../assurance/gaps/GAP-02.yaml)

- 確認する人: 依頼者・業務/画面/接続の設計・試験担当（QRの紙配置は運用担当を含む）
- 実施前の合意: 専用画面または接続を実装した試験環境で行う。架空患者・試験アカウント・試験宛先を用い、原資料で未指定の条件は実施前に合意する。
- 初期条件: 医療機関Aで確定し、異なる日時で取り下げた後にBへ再確定する架空事案を用意する。
- 操作・確認手順: 取り下げ時点の本文を保存し、搬送先が空になった事案と通知内の医療機関を比較する。再確定後も元の取り下げ通知が別院/別日時へ変わらないことを確認し、「+」も別ケースで確認する。
- 期待結果: 取り下げ対象の患者番号・取り下げた医療機関・取り下げ日時が本文と一致することを確認する。搬送先を空にした後も、通知には取り下げた医療機関を識別できる値が含まれ、確定日時や後の再確定先と混同しない。「+」の通知省略も確認する。
- 残す証跡: 対象仕様・原資料の版、環境と端末、入力・操作順・時刻、画面/通知/保持値の比較、合意済み条件と未確認ケースを別の実行記録へ保存する。
- 限界: 未実施の確認計画。YAMLの構造・参照検証や代替モデルの既存証跡を、この仕様の画面・外部接続・運用の実行済み証跡にしない。 取り下げの模擬通知は記録するが、実SMS本文の組立・表示は未実装。

### REVIEW-148 QR読取を起点とする患者情報登録フォームの起動の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-148.yaml) / [対象仕様](../catalog/specifications/SPEC-R148.yaml) / [差異と確認先](../assurance/gaps/GAP-10.yaml)

- 確認する人: 依頼者・業務/画面/QR・端末の設計・試験担当
- 実施前の合意: 専用フォームと端末連携を実装した試験環境。架空患者・画像・試験QRを使用する。
- 初期条件: 架空の救急隊・車両に対応する試験QR、公開範囲を合意した試験フォーム、認証セッションのない試験端末を用意する。
- 操作・確認手順: QRを端末で読み取り、読取結果のURLと開いたフォームを記録する。入力開始を確認し、ログイン不要・隊/車両の対応は各関連仕様と照合する。
- 期待結果: 試験用QRを実端末で読み取り、読取結果から患者情報登録フォームが開いて入力を開始できることを、QR・遷移先・端末の操作記録で確認する。URLを手入力して開くことやQR台帳の登録だけで代用しない。ログイン不要はSPEC-R136、プリセットはSPEC-R40と併せて確認する。
- 残す証跡: 原資料と実装の版、端末・ブラウザ、入力・操作順・時刻、遷移先と画面、合意事項と未確認事項を実行記録に残す。
- 限界: 未実施の確認計画。台帳の検証、既存CRUD、申告時刻による代替モデルを端末経路の実行済み証跡としない。 QR読取・URLとフォーム起動の接続は未実装。既存のQR台帳CRUDと登録操作の証跡は、この端末経路を確認していない。

### REVIEW-149 画像期限経過後の患者情報登録フォームの再起動の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-149.yaml) / [対象仕様](../catalog/specifications/SPEC-R149.yaml) / [差異と確認先](../assurance/gaps/GAP-04.yaml)

- 確認する人: 依頼者・業務/画面/QR・端末の設計・試験担当
- 実施前の合意: 専用フォームと端末連携を実装した試験環境。架空患者・画像・試験QRを使用する。
- 初期条件: 架空患者と画像を入力し、最初の画像から600秒の境界を再現できる試験環境を用意する。実施前にDEC-28の再起動手順と状態の扱いを合意する。
- 操作・確認手順: 期限経過後の無効化と再起動要求をSPEC-R16で確認した上で、患者情報を一から入力し直せることを実端末で確認する。自動再起動と利用者の再操作の関係、QR由来の値・旧画像・旧時刻・再登録条件はDEC-28の合意後に期待値を確定する。患者の入力値の引継ぎを無条件の代替案とせず、期限を勝手にリセットして充足にしない。
- 期待結果: 最初の画像から10分が経過した場合、ガイドに従いフォームを再起動して患者情報を一から入力し直す。再起動要求の表示と実際の再起動・再入力を分ける。 未指定条件の合意前は実施・充足と判定しない。
- 残す証跡: 原資料と実装の版、端末・ブラウザ、入力・操作順・時刻、遷移先と画面、合意事項と未確認事項を実行記録に残す。
- 限界: 未実施の確認計画。台帳の検証、既存CRUD、申告時刻による代替モデルを端末経路の実行済み証跡としない。 再起動という業務を原文から保持したが、再起動方法と未登録値・旧画像・時刻の扱いは未確定。再起動を実行する画面も未実装であり、DEC-28の合意前に一致と判定しない。

### REVIEW-150 電話調整時の共通患者番号による同定の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-150.yaml) / [対象仕様](../catalog/specifications/SPEC-R150.yaml) / [差異と確認先](../assurance/gaps/GAP-24.yaml)

- 確認する人: 依頼者・救急隊と医療機関の業務運用担当・試験担当
- 実施前の合意: 架空患者と試験用の画面・通知を用いる机上/模擬通話訓練。本番患者・実搬送・実SMSは使用しない。
- 初期条件: 番号が異なる複数の架空患者と、各役割の確認画面を用意し、担当・記録方法を合意する。
- 操作・確認手順: 救急隊役が患者番号を伝え、医療機関役が対応する患者情報を確認する。一致と不一致を別ケースにし、確認結果を記録する。
- 期待結果: 複数の架空患者を用意し、救急隊が提示する患者番号と医療機関が参照する患者番号・患者情報が一致することを模擬通話で確認する。不一致の番号では同一患者を確認した記録にしない。採番の成功や電話済みの申告だけを照合済みの証跡としない。
- 残す証跡: 資料・手順・モデルの版、架空事案番号、役割、確認した番号・操作・時刻・結果、未確認事項を実行記録へ保存する。
- 限界: 未実施の確認計画。YAML台帳の検証や既存業務モデルの実行は、この人による訓練の実績ではない。

### REVIEW-151 受入確定後の実搬送への引き継ぎの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-151.yaml) / [対象仕様](../catalog/specifications/SPEC-R151.yaml) / [差異と確認先](../assurance/gaps/GAP-24.yaml)

- 確認する人: 依頼者・救急隊と医療機関の業務運用担当・試験担当
- 実施前の合意: 架空患者と試験用の画面・通知を用いる机上/模擬通話訓練。本番患者・実搬送・実SMSは使用しない。
- 初期条件: DEC-30で引き継ぎ担当・確認順・取り下げ時の連絡を合意し、正常・通知遅延・取り下げが重なる架空事案を用意する。
- 操作・確認手順: 電話合意・確定・確認と連絡・搬送着手相当の引き継ぎを模擬し、各時刻と担当を記録する。通知遅延と取り下げが重なるケースを合意手順と照合する。
- 期待結果: DEC-30で担当・確認順・連絡手順を合意した後、架空事案の訓練で電話合意、確定登録、確認・連絡、搬送着手に相当する引き継ぎを時系列で確認する。通知遅延や取り下げが重なるケースも合意した手順と照合する。原文の「即座に」を任意の秒数へ置き換えず、confirmedの保存やSMS記録だけで実搬送の開始・完了としない。
- 残す証跡: 資料・手順・モデルの版、架空事案番号、役割、確認した番号・操作・時刻・結果、未確認事項を実行記録へ保存する。
- 限界: 未実施の確認計画。YAML台帳の検証や既存業務モデルの実行は、この人による訓練の実績ではない。

### REVIEW-152 救急隊による登録後の患者入力内容の修正禁止の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-152.yaml) / [対象仕様](../catalog/specifications/SPEC-R152.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・運用/画面/認可の設計担当
- 実施前の合意: 架空事案を使う机上/模擬通話又は試験用端末・画面。本番患者・実搬送・実SMS・本番認証には接続しない。
- 初期条件: 対象版・役割・操作条件・担当・記録方法を合意する。判断待ちは合意後に具体ケースを確定する。
- 操作・確認手順: 救急隊の利用者で登録済みの氏名・主訴等を変更できないことを、提供する編集経路で確認する。登録前の前へ操作による訂正は可能であることを比較する。医療機関の禁止はSPEC-R135、訂正内容の伝達はSPEC-R153で扱う。
- 期待結果: 救急隊が登録を完了した患者情報について、登録後の患者入力内容を画面で修正できない。登録前の確認画面からの訂正と区別する。
- 残す証跡: 資料と対象版、架空の事案番号、役割、実施日時、操作又は伝達内容、観察結果、未確認条件を別の実行記録へ残す。認証の秘密値は保存しない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-153 登録後の訂正内容を医療機関へ電話で伝達の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-153.yaml) / [対象仕様](../catalog/specifications/SPEC-R153.yaml) / [差異と確認先](../assurance/gaps/GAP-25.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・運用/画面/認可の設計担当
- 実施前の合意: 架空事案を使う机上/模擬通話又は試験用端末・画面。本番患者・実搬送・実SMS・本番認証には接続しない。
- 初期条件: 対象版・役割・操作条件・担当・記録方法を合意する。判断待ちは合意後に具体ケースを確定する。
- 操作・確認手順: 架空患者の登録後に訂正が必要な内容を用意し、救急隊役が医療機関役へ訂正内容を伝える模擬通話を行う。共通番号の照合はSPEC-R150と合わせて確認する。登録原本を勝手に変更せず、何を伝達・確認したかを実施記録に残す。
- 期待結果: 登録後に訂正が必要となった場合、救急隊は医療機関へ電話で訂正内容を伝える。システム上の登録内容の変更と電話での伝達を区別する。
- 残す証跡: 資料と対象版、架空の事案番号、役割、実施日時、操作又は伝達内容、観察結果、未確認条件を別の実行記録へ残す。認証の秘密値は保存しない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-154 自主的な可否回答を架電先選定の参考にするの確認計画

[確認計画の原本](../assurance/reviews/REVIEW-154.yaml) / [対象仕様](../catalog/specifications/SPEC-R154.yaml) / [差異と確認先](../assurance/gaps/GAP-25.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・運用/画面/認可の設計担当
- 実施前の合意: 架空事案を使う机上/模擬通話又は試験用端末・画面。本番患者・実搬送・実SMS・本番認証には接続しない。
- 初期条件: 対象版・役割・操作条件・担当・記録方法を合意する。判断待ちは合意後に具体ケースを確定する。
- 操作・確認手順: 受入可・受入不可・未回答を含む架空事案で、救急隊役が参考情報を読み、架電候補と理由を説明できることを机上で確認する。受入不可を架電禁止に、未回答を受入不可に、受入可を電話不要の確定に読み替えない。自動の順位計算や臨床判断は追加しない。
- 期待結果: 救急隊は医療機関の自主回答を架電先選定の参考として用いる。受入可なら積極的に架電し、受入不可なら架電の優先度を下げる。回答だけで搬送先を確定しない。
- 残す証跡: 資料と対象版、架空の事案番号、役割、実施日時、操作又は伝達内容、観察結果、未確認条件を別の実行記録へ残す。認証の秘密値は保存しない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-155 利用不能時に通常の方法へ切り替えて搬送調整の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-155.yaml) / [対象仕様](../catalog/specifications/SPEC-R155.yaml) / [差異と確認先](../assurance/gaps/GAP-25.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・運用/画面/認可の設計担当
- 実施前の合意: 架空事案を使う机上/模擬通話又は試験用端末・画面。本番患者・実搬送・実SMS・本番認証には接続しない。
- 初期条件: 対象版・役割・操作条件・担当・記録方法を合意する。判断待ちは合意後に具体ケースを確定する。
- 操作・確認手順: DEC-32で通常の手順・担当・記録と復旧時の照合を合意してから、アクセス不能と端末故障を机上で再現し、両役割が合意した手順へ切り替えられるか確認する。合意前は具体的な代替手順を推定せず、エラー文の表示だけで業務切替を確認済みにしない。
- 期待結果: システムにアクセスできない、端末が故障した等でシステムを用いた搬送調整ができない場合、救急隊と医療機関は通常の方法へ切り替えて搬送調整を行う。
- 残す証跡: 資料と対象版、架空の事案番号、役割、実施日時、操作又は伝達内容、観察結果、未確認条件を別の実行記録へ残す。認証の秘密値は保存しない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-156 患者検索時・読込停滞時の手動ページ更新の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-156.yaml) / [対象仕様](../catalog/specifications/SPEC-R156.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・運用/画面/認可の設計担当
- 実施前の合意: 架空事案を使う机上/模擬通話又は試験用端末・画面。本番患者・実搬送・実SMS・本番認証には接続しない。
- 初期条件: 対象版・役割・操作条件・担当・記録方法を合意する。判断待ちは合意後に具体ケースを確定する。
- 操作・確認手順: 対象端末とブラウザを決め、患者を探す場面と読込停滞の場面で、利用者の更新操作後に情報を再取得して操作を再開できるか確認する。端末ごとに利用可能な操作を確認する。認可・表示期限を保持し、定期自動リロードSPEC-R111や業務操作の自動再送と同一にしない。更新中の重複送信等の未指定条件は別途合意する。
- 期待結果: 医療機関の利用者が患者を見つけられない場合や画面が読込中で遷移しない場合、ページ更新を試せる。ガイドはURL欄の更新操作と下方向へのスワイプを案内する。
- 残す証跡: 資料と対象版、架空の事案番号、役割、実施日時、操作又は伝達内容、観察結果、未確認条件を別の実行記録へ残す。認証の秘密値は保存しない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-157 取得困難な任意の患者情報を未入力で登録の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-157.yaml) / [対象仕様](../catalog/specifications/SPEC-R157.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・運用/画面/認可の設計担当
- 実施前の合意: 架空事案を使う机上/模擬通話又は試験用端末・画面。本番患者・実搬送・実SMS・本番認証には接続しない。
- 初期条件: 対象版・役割・操作条件・担当・記録方法を合意する。判断待ちは合意後に具体ケースを確定する。
- 操作・確認手順: 取得困難とした氏名等の任意項目を省略して確認・登録へ進めることを確認する。入力済みの値は保持し、SMS番号等の必須項目を欠いたケースは別に拒否を確認する。省略可能な範囲は項目の原資料・契約と突き合わせる。
- 期待結果: 患者情報のうち氏名等の取得が困難な任意項目は未入力で登録できる。必須と定めた項目まで一律に省略可能としない。
- 残す証跡: 資料と対象版、架空の事案番号、役割、実施日時、操作又は伝達内容、観察結果、未確認条件を別の実行記録へ残す。認証の秘密値は保存しない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-158 無操作24時間後の再認証の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-158.yaml) / [対象仕様](../catalog/specifications/SPEC-R158.yaml) / [差異と確認先](../assurance/gaps/GAP-11.yaml)

- 確認する人: 依頼者・医療機関の運用担当・認証/セッション設計担当
- 実施前の合意: 試験用医療機関ユーザーと認証基盤、制御可能な時計・複数タブ/端末。本番アカウント・患者情報は使用しない。
- 初期条件: DEC-34で有効な操作、判定契機、セッション共有範囲、時計精度と記録方法を合意する。
- 操作・確認手順: 最後の有効な操作時刻から24時間直前・ちょうど・超過を比較する。24時間以上の無操作後の利用で二要素を含む再ログインが必要であることを確認する。途中の有効操作・閲覧だけ・自動更新の扱いは合意したケースで比較し、端末ロックや患者公開48時間と混同しない。
- 期待結果: 無操作が24時間以上なら二要素認証を含む再ログインが必要。無操作の定義等の未指定部分を確認なしに試験の期待値へ補わない。
- 残す証跡: 対象版・架空ユーザーID・最後の有効操作時刻・観測時刻・要求された認証段階・アクセス結果・未確認範囲を記録する。パスワード/OTP/トークンは残さない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-159 救急隊による受入確定登録の禁止の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-159.yaml) / [対象仕様](../catalog/specifications/SPEC-R159.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 依頼者・救急隊/医療機関の運用担当・認可設計担当
- 実施前の合意: 架空事案・救急隊のQR入口・試験用医療機関ユーザーを用いる試験環境。本番への接続はしない。
- 初期条件: 役割別の入口・操作経路・認証/認可方式・確認記録を合意する。救急隊用ログインは現行の必須条件として追加しない。
- 操作・確認手順: 救急隊側の提供する操作経路で受入確定を登録できないことと、拒否後の患者状態・搬送先の無変更を確認する。医療機関側では認証・所属・電話合意の条件を満たす確定と比較する。ボタンがないことだけで全経路の認可を証明しない。
- 期待結果: 救急隊側から確定を登録できず、医療機関側の適正な受入確定を一律に禁止しない。
- 残す証跡: 対象版・架空事案ID・役割と入口・操作経路・操作結果・前後の状態/搬送先・未確認経路を残す。認証秘密値は残さない。
- 限界: 未実施の確認計画。YAML台帳の整合検査や既存モデルの実行を、この確認の実績へ転用しない。

### REVIEW-21 医療機関の二要素認証とガイドの操作の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-21.yaml) / [対象仕様](../catalog/specifications/SPEC-R21.yaml) / [差異と確認先](../assurance/gaps/GAP-01.yaml)

- 確認する人: 医療機関利用者・画面/認証設計担当
- 実施前の合意: 試験用アカウント・メール環境と対象端末/OS/ブラウザ/画面版を用意する。実患者情報と本番認証情報は使わない。
- 初期条件: ログイン/ログアウト状態と、架空の患者入力を用意する。公開するポリシー本文の版と認証基盤の試験範囲を記録する。
- 操作・確認手順: ユーザー名・パスワードを入力してログインを押し、Authenticatorで6桁コードを確認してサイトへ戻り、コードを入力して検証を押す。片要素・誤ったコード・両要素完了を試験環境で比較する。
- 期待結果: 両要素の検証完了までは患者情報にアクセスできない。コードの期限・再使用・再試行制限は原資料から確定していないため、設計値と試験条件を別途確定する。ガイドの端末切替方法と実認証の成否を分ける。
- 残す証跡: 入口・操作・遷移前後の画面、対象版、実施日時、結果と残る不明点を別の実行記録に残す。パスワード・コード・再設定用トークンの値は証跡に保存しない。
- 限界: 未実施の確認計画。YAMLの参照・表示・生成検証は、認証・メール受信・セッション失効・専用UIの動作確認ではない。

### REVIEW-26 取り下げ実行ボタンの原文と意味の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-26.yaml) / [対象仕様](../catalog/specifications/SPEC-R26.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 依頼者（基準版レビュー）・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ・画面版・認証済みの所属医療機関を記録する。架空の患者・病院・回答を使用する。
- 初期条件: DEC-04の提案中を維持し、機能一覧PDF6の原文と画面遷移図PDF2を並べる。画面の採用版と担当者を確認する。
- 操作・確認手順: 取り下げ画面の原文「受入確定」と、取り下げによる搬送先調整中・搬送先空白の効果を照合する。採用する画面文言は合意した判断記録に残す。
- 期待結果: 表示文字列から確定操作を推測しない。保留の原文は表記の判断待ちとして示し、モデルのwithdraw-caseとの対応と、表示文言の受入を分ける。
- 残す証跡: 押下前後の画面・ボタン文言・患者と医療機関・回答と確定状態・遷移履歴・表示メッセージを残す。実施日時と結果は別の実行記録へ保存し、画面復帰と業務データの変更を区別する。
- 限界: 未実施の確認計画。台帳・参照・レポートの検証は専用画面・実端末操作・実通話・認証/認可の確認ではない。

### REVIEW-78 簡潔で分かりやすい画面

[確認計画の原本](../assurance/reviews/REVIEW-78.yaml) / [対象仕様](../catalog/specifications/SPEC-R78.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 役割ごとの登録・回答・確定の課題を、最初はマニュアルを参照せずに実施し、見た情報と迷った箇所を記録する。
- 期待結果: 救急隊の登録と医療機関の回答・確定について、目的に不要な表示と迷う箇所を利用者が指摘できる形で確認する。
- 残す証跡: 画面記録、不要と判断した情報・理由、課題の達否、利用者の所感を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-79 フォントと文字サイズの視認性

[確認計画の原本](../assurance/reviews/REVIEW-79.yaml) / [対象仕様](../catalog/specifications/SPEC-R79.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 対象端末の標準表示で患者番号・入力項目名・操作案内・エラーを読んでもらい、判読しづらい箇所を記録する。
- 期待結果: 対象端末・表示条件・利用者を決め、入力欄・一覧・操作案内・エラーの文字を識別できるか確認する。
- 残す証跡: 端末・OS・表示倍率・画面寸法、該当画面、読み誤り・読みづらさ、再確認結果を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-80 利用者による画面と文字の大きさの変更

[確認計画の原本](../assurance/reviews/REVIEW-80.yaml) / [対象仕様](../catalog/specifications/SPEC-R80.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 対象環境で拡大・縮小し、入力・回答・確定に必要な文字とボタンを確認し、元の表示へ戻す。
- 期待結果: 対象端末の利用可能な拡大方法を明示し、利用者が変更でき、変更後も必要な情報・操作へ到達できるか確認する。
- 残す証跡: 拡大方法・倍率・変更前後の画面・到達できない項目を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-81 不要な手順の排除と少ない操作

[確認計画の原本](../assurance/reviews/REVIEW-81.yaml) / [対象仕様](../catalog/specifications/SPEC-R81.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 各課題の開始点と終了点を決め、入力・画面遷移・戻りを記録する。電話合意や重要操作の確認を不要な手順と混同しない。
- 期待結果: 登録・回答・確定の課題ごとに手順を測り、業務上必要な確認と不要な反復を区別して削減可否を確認する。
- 残す証跡: 手順の記録、操作回数、所要時間、不要と判断した手順・削減後の比較を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-82 指示・説明・メニューの正確で分かりやすい用語

[確認計画の原本](../assurance/reviews/REVIEW-82.yaml) / [対象仕様](../catalog/specifications/SPEC-R82.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 救急隊・医療機関の代表利用者に案内やメニューの意味を説明してもらい、意図した業務との食い違いを記録する。
- 期待結果: 利用者が受入可否の回答と電話合意後の確定の意味・タイミングを区別し、表示用語を正しく説明できるか確認する。
- 残す証跡: 提示文言、利用者の解釈、誤解の箇所、変更案と再確認結果を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-83 文字とボタンによる留意点・重要度の伝達

[確認計画の原本](../assurance/reviews/REVIEW-83.yaml) / [対象仕様](../catalog/specifications/SPEC-R83.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 画面を提示し、利用者に重要な操作と注意すべき点を挙げてもらい、定義した一覧と照合する。
- 期待結果: 留意点・重要操作を先に列挙し、対象画面の文字・ボタンの色とサイズが利用者の認識に結び付くか確認する。
- 残す証跡: 対象操作・留意点一覧、画面記録、認識できなかった項目と再確認結果を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-84 誤操作を防ぐ配置・デザイン・タイミング案内

[確認計画の原本](../assurance/reviews/REVIEW-84.yaml) / [対象仕様](../catalog/specifications/SPEC-R84.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 架空事案で電話前の受入可否回答と電話合意後の確定を依頼し、押すボタン・案内の理解・誤操作を観察する。
- 期待結果: 回答と確定の違いを利用者が見分け、電話合意の前後で意図した操作を選べるか確認する。
- 残す証跡: 色・配置・案内文の画面、課題条件、選択結果、誤操作と回復の記録を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-85 問題のある入力箇所の強調と修正案内

[確認計画の原本](../assurance/reviews/REVIEW-85.yaml) / [対象仕様](../catalog/specifications/SPEC-R85.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 架空事案の必須項目を空にする場合と形式を誤る場合を試し、利用者が問題箇所へ到達して修正する過程を観察する。
- 期待結果: 必須未入力と形式不正の入力で、問題項目・修正方法を特定でき、修正後に処理を再開できるか確認する。
- 残す証跡: 入力値、エラー表示・強調・フォーカス等の画面、修正経路と結果を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-86 重要な処理の前の注意喚起

[確認計画の原本](../assurance/reviews/REVIEW-86.yaml) / [対象仕様](../catalog/specifications/SPEC-R86.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 合意した重要操作を実施し、注意喚起が現れる時点と実際にデータが変更される時点を記録する。
- 期待結果: 重要な処理の対象を合意し、処理が確定する前に注意喚起へ到達し、内容を理解できるか確認する。
- 残す証跡: 重要操作一覧、変更前後の状態、注意喚起の画面と時系列、利用者の理解を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-87 問題解決に役立つエラーメッセージ

[確認計画の原本](../assurance/reviews/REVIEW-87.yaml) / [対象仕様](../catalog/specifications/SPEC-R87.yaml) / [差異と確認先](../assurance/gaps/GAP-21.yaml)

- 確認する人: 依頼者・救急隊/医療機関の代表利用者・画面設計担当（具体的な担当者は未定）
- 実施前の合意: 対象端末・OS・ブラウザ又はアプリ版、画面寸法、表示倍率、利用者群、課題開始/終了点を実施前に決める。数値の合否基準は原資料にないため合意して記録する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 検証環境で合意したエラーを再現し、利用者が表示を読んで復帰・再入力・問合せ等の対応を選ぶ過程を観察する。 医療機関側の画面上の処理エラー、ホームへ戻る等の案内、読込中の更新、利用不能時の通常の搬送調整への切替を、対象条件に応じて確認する。
- 期待結果: 入力不備・画面遷移失敗等の想定条件を決め、メッセージから次の対応を選び、復帰又は代替手段へ移れるか確認する。
- 残す証跡: エラー条件・表示文・選んだ対応・復帰結果・解決できなかった点を保存する。 画面案内と利用者の復帰操作を残し、固定文言の仕様が未確定な箇所は区別する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-88 迷ったときに参照できるガイド・操作説明

[確認計画の原本](../assurance/reviews/REVIEW-88.yaml) / [対象仕様](../catalog/specifications/SPEC-R88.yaml) / [差異と確認先](../assurance/gaps/GAP-22.yaml)

- 確認する人: 依頼者・導入担当・操作を熟知した管理者・対象利用者（具体的な担当者は未定）
- 実施前の合意: 対象役割・利用開始日・教材/環境/システム版・配布又は公開先を実施前に決める。外部サービスや実利用者への連絡は別途準備する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 登録、回答と確定の区別、障害時の対応をガイドで探し、対象システムの操作と読み合わせる。過去の連絡先へ連絡しない。
- 期待結果: 役割別に必要な手順・注意・困ったときの対応へ到達でき、対象版の操作と説明が一致するか確認する。実証時の紙面形態も出典として保持する。
- 残す証跡: ガイドの版・配布形態・対応するシステム版、探す課題と結果、説明との不一致を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-89 実証開始前の練習環境

[確認計画の原本](../assurance/reviews/REVIEW-89.yaml) / [対象仕様](../catalog/specifications/SPEC-R89.yaml) / [差異と確認先](../assurance/gaps/GAP-22.yaml)

- 確認する人: 依頼者・導入担当・操作を熟知した管理者・対象利用者（具体的な担当者は未定）
- 実施前の合意: 対象役割・利用開始日・教材/環境/システム版・配布又は公開先を実施前に決める。外部サービスや実利用者への連絡は別途準備する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 対象者へ環境と手順を案内し、架空データの登録・回答・確定を体験する。外部配信は模擬し、本番データを利用しない。
- 期待結果: 対象利用者が開始前に練習環境へ到達でき、架空データで役割別の操作を体験できるか確認する。
- 残す証跡: 環境の版・対象役割・提供日・利用開始日・体験した手順・案内記録を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-90 熟知した管理者によるデモ実演

[確認計画の原本](../assurance/reviews/REVIEW-90.yaml) / [対象仕様](../catalog/specifications/SPEC-R90.yaml) / [差異と確認先](../assurance/gaps/GAP-22.yaml)

- 確認する人: 依頼者・導入担当・操作を熟知した管理者・対象利用者（具体的な担当者は未定）
- 実施前の合意: 対象役割・利用開始日・教材/環境/システム版・配布又は公開先を実施前に決める。外部サービスや実利用者への連絡は別途準備する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 管理者による架空事案の操作実演を行い、対象者に回答と確定の違い等を説明する。理解できなかった点を確認する。
- 期待結果: 役割別の操作を説明できる管理者、実演内容、対象者、開始前の実施記録を確認する。
- 残す証跡: 実演者の役割・実施日時・対象者・対象版・台本・質問と回答を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-91 いつでも参照できるデモ動画

[確認計画の原本](../assurance/reviews/REVIEW-91.yaml) / [対象仕様](../catalog/specifications/SPEC-R91.yaml) / [差異と確認先](../assurance/gaps/GAP-22.yaml)

- 確認する人: 依頼者・導入担当・操作を熟知した管理者・対象利用者（具体的な担当者は未定）
- 実施前の合意: 対象役割・利用開始日・教材/環境/システム版・配布又は公開先を実施前に決める。外部サービスや実利用者への連絡は別途準備する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 対象者の環境から動画の案内を辿り、任意の操作箇所を再生し、説明と操作版の一致を確認する。
- 期待結果: 対象利用者が必要な時に対象版の実演動画へ到達・再生でき、開始前に公開されているか確認する。
- 残す証跡: 動画の版・内容・公開日・到達経路・対象利用者の再生確認・更新担当を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-92 管理者同席での利用者の操作訓練

[確認計画の原本](../assurance/reviews/REVIEW-92.yaml) / [対象仕様](../catalog/specifications/SPEC-R92.yaml) / [差異と確認先](../assurance/gaps/GAP-22.yaml)

- 確認する人: 依頼者・導入担当・操作を熟知した管理者・対象利用者（具体的な担当者は未定）
- 実施前の合意: 対象役割・利用開始日・教材/環境/システム版・配布又は公開先を実施前に決める。外部サービスや実利用者への連絡は別途準備する。
- 初期条件: 対象版と架空データを準備し、実施者・確認日・確認条件を記録する。未合意の条件がある場合は結論を確定しない。
- 操作・確認手順: 利用者が架空事案を操作し、同席する管理者へ質問する。説明後の再試行と未解決の疑問を記録する。
- 期待結果: 管理者同席のもと対象利用者自身が操作し、疑問を確認できる訓練を開始前に実施したか確認する。
- 残す証跡: 開催日・対象版・参加者の役割・実施課題・質問回答・再試行結果・残課題を保存する。
- 限界: 未実施の確認計画。自動テストはこの計画の構造・参照・一覧生成だけを確認する。原要求の充足判定や実施記録を自動作成しない。

### REVIEW-93 写真アプリからの画像選択の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-93.yaml) / [対象仕様](../catalog/specifications/SPEC-R93.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・画面設計担当・対象端末担当
- 実施前の合意: 合意した対象端末・OS・ブラウザと、写真アプリまたはカメラの権限設定を記録する。実患者情報を使わず、識別できる架空画像を用意する。
- 初期条件: 未登録の患者入力画面を開き、架空画像A・B・Cを準備する。画像の最初のアップロード日時と候補一覧を記録する。
- 操作・確認手順: 写真アプリから、撮影済み画像を1枚または複数枚選んでアップロードする。
- 期待結果: 1枚と複数枚の選択を実端末で試し、選択画像が候補として登録されることを確認する。
- 残す証跡: 端末条件、操作順、選んだ候補、候補画像と登録後の画像の対応、画面記録と発生日時、失敗・中断条件を残す。実施日時・担当・結果は別の実施証跡に記録する。
- 限界: 未実施の計画。YDEのファイル参照の保存は、実アップロード・カメラ起動・サムネイル表示・候補選択の確認とは別。画像10分の境界はSPEC-R51/R16の確認も必要。

### REVIEW-94 入力画面からのカメラ起動と撮影の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-94.yaml) / [対象仕様](../catalog/specifications/SPEC-R94.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・画面設計担当・対象端末担当
- 実施前の合意: 合意した対象端末・OS・ブラウザと、写真アプリまたはカメラの権限設定を記録する。実患者情報を使わず、識別できる架空画像を用意する。
- 初期条件: 未登録の患者入力画面を開き、架空画像A・B・Cを準備する。画像の最初のアップロード日時と候補一覧を記録する。
- 操作・確認手順: 患者情報入力画面からカメラアプリを起動し、その場で撮影した画像をアップロードする。
- 期待結果: 対象端末で入力画面から撮影し、撮影した画像が候補へ追加されることを確認する。権限拒否等の仕様は別途確定する。
- 残す証跡: 端末条件、操作順、選んだ候補、候補画像と登録後の画像の対応、画面記録と発生日時、失敗・中断条件を残す。実施日時・担当・結果は別の実施証跡に記録する。
- 限界: 未実施の計画。YDEのファイル参照の保存は、実アップロード・カメラ起動・サムネイル表示・候補選択の確認とは別。画像10分の境界はSPEC-R51/R16の確認も必要。

### REVIEW-95 アップロード候補のサムネイル表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-95.yaml) / [対象仕様](../catalog/specifications/SPEC-R95.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・画面設計担当・対象端末担当
- 実施前の合意: 合意した対象端末・OS・ブラウザと、写真アプリまたはカメラの権限設定を記録する。実患者情報を使わず、識別できる架空画像を用意する。
- 初期条件: 未登録の患者入力画面を開き、架空画像A・B・Cを準備する。画像の最初のアップロード日時と候補一覧を記録する。
- 操作・確認手順: アップロードした画像を患者情報入力画面にサムネイル形式で表示する。
- 期待結果: アップロードした各候補のサムネイルを表示し、画像との対応を確認する。配置・大きさ・読込失敗時の扱いは未確定。
- 残す証跡: 端末条件、操作順、選んだ候補、候補画像と登録後の画像の対応、画面記録と発生日時、失敗・中断条件を残す。実施日時・担当・結果は別の実施証跡に記録する。
- 限界: 未実施の計画。YDEのファイル参照の保存は、実アップロード・カメラ起動・サムネイル表示・候補選択の確認とは別。画像10分の境界はSPEC-R51/R16の確認も必要。

### REVIEW-96 登録する画像の最終選択の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-96.yaml) / [対象仕様](../catalog/specifications/SPEC-R96.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・画面設計担当・対象端末担当
- 実施前の合意: 合意した対象端末・OS・ブラウザと、写真アプリまたはカメラの権限設定を記録する。実患者情報を使わず、識別できる架空画像を用意する。
- 初期条件: 未登録の患者入力画面を開き、架空画像A・B・Cを準備する。画像の最初のアップロード日時と候補一覧を記録する。
- 操作・確認手順: アップロードした画像候補から、最終的に患者情報として登録する画像を選択する。
- 期待結果: 複数候補から登録対象を選び、登録結果が選択した集合と一致することを確認する。未選択候補の消去・保管条件は別途確認する。
- 残す証跡: 端末条件、操作順、選んだ候補、候補画像と登録後の画像の対応、画面記録と発生日時、失敗・中断条件を残す。実施日時・担当・結果は別の実施証跡に記録する。
- 限界: 未実施の計画。YDEのファイル参照の保存は、実アップロード・カメラ起動・サムネイル表示・候補選択の確認とは別。画像10分の境界はSPEC-R51/R16の確認も必要。

### REVIEW-97 入力内容確認への遷移と入力内容の表示の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-97.yaml) / [対象仕様](../catalog/specifications/SPEC-R97.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 患者情報入力画面の「次へ」で入力内容確認画面へ進み、入力した情報を表示する。
- 期待結果: 有効な入力で確認画面へ進み、表示と入力内容を照合する。不正入力の拒否と画像10分の条件は既存仕様と合わせて確認する。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-98 前へ戻ったときの入力内容の保持の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-98.yaml) / [対象仕様](../catalog/specifications/SPEC-R98.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 入力内容確認画面の「前へ」で患者情報入力画面へ戻り、入力されていた情報を保持する。
- 期待結果: 文字・選択値・画像候補を含む入力で前へ戻り、値が保持され修正できることを確認する。画像期限は戻る操作で延長したと扱わない。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。

### REVIEW-99 登録操作後の完了画面への遷移の確認計画

[確認計画の原本](../assurance/reviews/REVIEW-99.yaml) / [対象仕様](../catalog/specifications/SPEC-R99.yaml) / [差異と確認先](../assurance/gaps/GAP-03.yaml)

- 確認する人: 代表救急隊利用者・医療機関利用者・画面設計担当
- 実施前の合意: 対象端末・OS・ブラウザ、救急隊または医療機関の役割、対象画面の版を記録する。架空の患者・病院・画像・座標を用いる。
- 初期条件: 未登録の入力、調整中の患者、自院確定後の患者を区別して準備する。入力値、登録済み値、選んだ医療圏、画像の初回時刻を記録する。
- 操作・確認手順: 入力内容確認画面の「登録」を押すと登録処理を行い、登録完了画面へ遷移する。
- 期待結果: 有効な確認内容の登録成功後に完了画面へ進む。失敗時の表示条件は別途確定し、失敗を成功として表示しない。
- 残す証跡: 役割・画面版・初期データ・操作順・表示項目・遷移前後の値・日時・画面記録を残す。実施担当・実施日時・結果は別の実行記録に保存する。
- 限界: 未実施の確認計画。台帳の構造・参照検証や既存の模擬操作は、専用画面・実認証・実配信・端末操作の実施を意味しない。
