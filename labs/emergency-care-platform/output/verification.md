# 検証内容の一覧

この文書はYDEの検証スイート・手順のビューから生成しています。直接編集しません。
入力・期待値の原本はリンク先のYAMLです。期待値数は比較の数であり、網羅率や仕様の一致率ではありません。
初期検証、拒否時の無変更、生成ファイルの一致、原資料と版の照合は共通ランナーでも確認します。

## スイート

| スイート | 手順数 | 確認範囲と限界 |
|---|---:|---|
| TEST-BUSINESS 業務操作・入力・通知・マスタの検証 | 97 | 旧verify.pyの96回のCLIと期待値を移行。架空データで模擬記録を検証し、実際の通知やアクセス制御は検証しない。 |
| TEST-DASHBOARD 業務ダッシュボードの操作対象と状態更新 | 21 | ダッシュボードの各区画が既存操作の受け手を返すことと、同じ操作経路を適用した後の対象行を確認する。画面クリックの確認記録は別に残す。 |
| TEST-GAPS 差異の理由・代替・再評価計画 | 16 | 対象仕様との逆引き、分類と根拠の必須、評価と差異の一致、Lifecycle結合制約、YDEによる一覧再生成を確認する。台帳の構造検証であり外部連携・認証・非機能要求の実行確認ではない。 |
| TEST-INPUT-RULES 入力規則の確定範囲と未確定の制約 | 6 | DEC-08の資料照合に基づく日付・GCS文字形式と、DEC-05/GAP-09の未確定条件を確認する。999や未確定の文字列が通る記録は臨床上の妥当性・原仕様の充足を意味しない。 |
| TEST-LIFECYCLE YDE標準の状態遷移検証 | 1 | 確定と取り下げはYDE behavior-scenariosで独立に計画・照合する。結果を保存しない。入口の登録はPF-01を受け手にするためGAP-08の制約を残し、連続業務検証で明示した初期状態・履歴を確認する。 |
| TEST-PROGRESS 進捗の階層・集計・完了条件 | 26 | 旧verify_progress.pyの16確認項目。親の集計と明細の集計をYDEの異なる経路で比較し、負例を変更セットで作る。 |
| TEST-SUPPORT 医療機関ユーザー・救急隊QRの代替モデル | 26 | 氏名・所属とQRレコードのCRUD、参照中削除、参照切れ・画像不備の拒否と無変更を確認する。付属SVGはQRではなく画像参照の検証用。認証ユーザーの発行・失効・管理者権限やQR生成読取の証明にはしない。 |
| TEST-TIME 画像10分・事案48時間の時間条件 | 37 | 時計を明示して599/600/601秒、48時間境界、月・年・閏日境界を確認する。公開範囲の非表示を認証・データ削除と数えない。 |
| TEST-TRACEABILITY ダッシュボードから要求仕様への追跡 | 13 | 全業務操作と閲覧区画を実際の定義へ照合する。未実現の条件、実験用追加、参照切れ、逆引き、YDEによる対応表の再生成を確認する。 |

## 具体的な検証

| 手順 | YDE命令 | 期待値数 | 拒否理由 | 移行元 |
|---|---|---:|---|---|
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
| [CHECK-G-001 差異の分類・根拠・仕様参照を検証](../assurance/tests/suites/gap-management.yaml) | validate | 2 | — | — |
| [CHECK-G-002 全19差異の対応方針を一覧で確認](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-003 未分解の親仕様も含めて要求から差異を逆引き](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-004 対応方針ごとの件数を日本語の見出しで集計](../assurance/tests/suites/gap-management.yaml) | view | 1 | — | — |
| [CHECK-G-005 差異の確認計画をYAMLから生成](../assurance/tests/suites/gap-management.yaml) | report | 1 | — | — |
| [CHECK-G-006 台帳の整備で要求の実行済みや充足を増やさない](../assurance/tests/suites/gap-management.yaml) | view | 3 | — | — |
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
| [CHECK-I-001 GCSは3文字でも数字以外が含まれる入力を拒否する](../assurance/tests/suites/input-rules.yaml) | action | 0 | GCS | — |
| [CHECK-I-002 閏年の2月29日は受け付け、取得困難な任意項目の省略を認める](../assurance/tests/suites/input-rules.yaml) | action | 1 | — | — |
| [CHECK-I-003 平年の2月29日を無効な日付として拒否する](../assurance/tests/suites/input-rules.yaml) | action | 0 | 生年月日 | — |
| [CHECK-I-004 性別の選択肢とGCS各桁を制限できない現状を記録する（充足根拠にしない）](../assurance/tests/suites/input-rules.yaml) | action | 2 | — | — |
| [CHECK-I-005 JCSの選択肢が未確定で自由文字列を保持する現状を記録する（充足根拠にしない）](../assurance/tests/suites/input-rules.yaml) | action | 1 | — | — |
| [CHECK-I-006 現在のモデルの構造検証と原仕様への適合を区別する](../assurance/tests/suites/input-rules.yaml) | validate | 1 | — | — |
| [CHECK-L-001 確定・取り下げの遷移と判定](../assurance/tests/suites/lifecycle.yaml) | behavior-scenarios | 8 | — | — |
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
| [CHECK-T-001 操作26件と閲覧13件を対応台帳で表示する](../assurance/tests/suites/traceability.yaml) | view | 2 | — | — |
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
