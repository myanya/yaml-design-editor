# 基準版と保留条件の確認

[原資料の照合](draft-audit.md)と[外部基準の版候補](external-baselines.md)から判断の必要な箇所を抽出しました。この一覧はYDEで生成します。

まず[DEC-01](../assurance/decisions/DEC-01.yaml)で旧表記と実証中の変更を確認してください。年齢の算出時点などは[DEC-05](../assurance/decisions/DEC-05.yaml)に残ります。判断を合意した後も、対象仕様の受入条件と証跡を再確認してから判定を更新します。

## 評価を保留した仕様

| 仕様 | 評価と差異 | 保留の理由 | 確認先と次の作業 |
|---|---|---|---|
| [SPEC-R146 取り下げ後の全医療機関への再表示と48時間条件](../catalog/specifications/SPEC-R146.yaml) | [AS-R146](../assurance/assessments/AS-R146.yaml) [GAP-23](../assurance/gaps/GAP-23.yaml) [GAP-01](../assurance/gaps/GAP-01.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml) | 再調整状態へ戻す代替はあるが、全医療機関の認可と48時間非表示との優先関係が未確定。期限延長を推定しない。 | [DEC-24](../assurance/decisions/DEC-24.yaml)　依頼者・業務/認可/時間制御の設計担当　登録後48時間の直前・到達時・経過後に取り下げた3例で、一覧と直接参照の許否を同時に決める。 |
| [SPEC-R149 画像期限経過後の患者情報登録フォームの再起動](../catalog/specifications/SPEC-R149.yaml) | [AS-R149](../assurance/assessments/AS-R149.yaml) [GAP-04](../assurance/gaps/GAP-04.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) | 最初の画像から10分後に一から入力し直す要求を保持したが、再起動の契機とQR由来値・旧画像・時刻の処置が未確定。再起動画面も未実装。 | [DEC-28](../assurance/decisions/DEC-28.yaml)　Codex（照合記録）。依頼者・業務/画面/接続の設計担当（未指定条件の判断）。　画像の期限到達後に再起動する例で、QR設定・再入力・旧画像・時刻を分けて比較し、発火方法と失効条件を決める。 |
| [SPEC-R151 受入確定後の実搬送への引き継ぎ](../catalog/specifications/SPEC-R151.yaml) | [AS-R151](../assurance/assessments/AS-R151.yaml) [GAP-24](../assurance/gaps/GAP-24.yaml) | 実搬送への引き継ぎは未実施。通知遅延、取り下げ、搬送開始が重なる場合の担当・確認順が未合意で、モデルの状態変更だけでは判定できない。 | [DEC-30](../assurance/decisions/DEC-30.yaml)　依頼者・救急隊/医療機関の業務運用担当　確定後の連絡遅延と取り下げが重なる例で担当・連絡順・記録を合意し、架空事案で引き継ぎを確認する。 |
| [SPEC-R155 利用不能時に通常の方法へ切り替えて搬送調整](../catalog/specifications/SPEC-R155.yaml) | [AS-R155](../assurance/assessments/AS-R155.yaml) [GAP-25](../assurance/gaps/GAP-25.yaml) | 通常の方法へ切り替える際の連絡方法・復旧時の照合手順が未確定。実搬送や本番障害での試験は行わない。 | [DEC-32](../assurance/decisions/DEC-32.yaml)　依頼者・救急隊/医療機関の業務運用担当・システム運用担当　計画停止・障害・端末故障ごとに代替手段と実施者を確かめ、復旧時の重複防止と回答・確定結果の照合を確認する。 |
| [SPEC-R24 保管期限と削除](../catalog/specifications/SPEC-R24.yaml) | [AS-R24](../assurance/assessments/AS-R24.yaml) [GAP-07](../assurance/gaps/GAP-07.yaml) | 保存期間と削除の対象・復元範囲を決める根拠が不足している。48時間の非表示では削除を確認できない。 | [DEC-41](../assurance/decisions/DEC-41.yaml)　情報管理責任者・基盤担当　本体・画像・複製・バックアップの区分ごとに、起算点、期間、削除と復元の手順、承認者を記録し、期限前後を確認する。 |
| [SPEC-R26 取り下げ確認の画面文言](../catalog/specifications/SPEC-R26.yaml) | [AS-R26](../assurance/assessments/AS-R26.yaml) [GAP-03](../assurance/gaps/GAP-03.yaml) | 取り下げの説明中のボタン名が「受入確定」で、遷移後の調整中・搬送先空白と矛盾する。当時の画面文言を確認するまで保留する。 | [DEC-04](../assurance/decisions/DEC-04.yaml)　依頼者（基準版レビュー）　画面設計担当に当時の確定版画面を照会し、確認画面のボタン名と実行後の状態を別々に確認する。 |
| [SPEC-R52 利用規模と同時アクセスの目安](../catalog/specifications/SPEC-R52.yaml) | [AS-R52](../assurance/assessments/AS-R52.yaml) [GAP-12](../assurance/gaps/GAP-12.yaml) | 原資料の43同時利用・430操作には、操作の時間幅や許容失敗率等の合格条件がない。負荷試験は未実施。 | [DEC-42](../assurance/decisions/DEC-42.yaml)　性能試験担当・業務設計担当　代表操作の混在比、試験時間、対象環境、応答時間と失敗率の合格線を承認した試験表を用意する。 |
| [SPEC-R53 実証データ量の見積り](../catalog/specifications/SPEC-R53.yaml) | [AS-R53](../assurance/assessments/AS-R53.yaml) [GAP-12](../assurance/gaps/GAP-12.yaml) | 約9GBは実証時の試算。保存期間、余裕率、複製等の算入を決めていない。容量試験は未実施。 | [DEC-43](../assurance/decisions/DEC-43.yaml)　基盤担当・性能試験担当　DEC-41の保管方針に合わせて内訳と余裕率を決め、想定件数の登録・参照と実使用量を記録する。 |
| [SPEC-R64 準拠対象文書と適用版の確定](../catalog/specifications/SPEC-R64.yaml) | [AS-R64](../assurance/assessments/AS-R64.yaml) [GAP-17](../assurance/gaps/GAP-17.yaml) | ラボは4件中3件の適用版・範囲を確定。STD-02は基準日時点の版と適用範囲を示す公開根拠がなく、条項ごとの照合・実施証跡の確認も残る。 | [DEC-44](../assurance/decisions/DEC-44.yaml)　依頼者・調達担当・情報管理責任者・契約担当　STD-02の公開根拠が得られたら、版・対象業務と役割を照合する。確定まではSPEC-R64を保留し、仕様整理と全体受入を未完了に残す。 |
| [SPEC-R73 第三者提供の原則と5つの例外](../catalog/specifications/SPEC-R73.yaml) | [AS-R73](../assurance/assessments/AS-R73.yaml) [GAP-20](../assurance/gaps/GAP-20.yaml) | 原則と5例外の運用判断者・承認方法・必要な記録が未確定で、運用の確認も未実施。 | [DEC-45](../assurance/decisions/DEC-45.yaml)　情報管理責任者・運用担当　提供しない例と5例外の架空事案で、該当条件・判断担当・承認記録と対象項目を確認する。 |
| [SPEC-R74 開示・訂正等の受付と全部・一部の不応答](../catalog/specifications/SPEC-R74.yaml) | [AS-R74](../assurance/assessments/AS-R74.yaml) [GAP-20](../assurance/gaps/GAP-20.yaml) | 開示・訂正等の受付後の期限・本人確認と、全部または一部に応じない場合の担当と根拠が未確定。運用試験は未実施。 | [DEC-46](../assurance/decisions/DEC-46.yaml)　相談窓口・情報管理責任者　3経路の架空の受付例で、確認資料、担当、回答期限、判断理由と記録先を定めて照合する。 |
| [SPEC-R76 利用目的に反しない合理的なポリシー改定](../catalog/specifications/SPEC-R76.yaml) | [AS-R76](../assurance/assessments/AS-R76.yaml) [GAP-20](../assurance/gaps/GAP-20.yaml) | 変更の必要性・相当性と目的の整合を判断する責任者と記録方法が未確定。重要な変更の事前告知とは別に確認する。 | [DEC-47](../assurance/decisions/DEC-47.yaml)　情報管理責任者・運用担当　改定前後の条項、目的、判断理由、承認者、適用日の記録例を確認し、重要な変更はSPEC-R77の告知要件へつなぐ。 |
| [SPEC-R78 簡潔で分かりやすい画面](../catalog/specifications/SPEC-R78.yaml) | [AS-R78](../assurance/assessments/AS-R78.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 救急隊の登録と病院の回答・確定で、利用者が迷った箇所や不要と感じた情報の記録がない。 | [DEC-56](../assurance/decisions/DEC-56.yaml)　救急隊・医療機関の代表利用者と業務設計担当　役割と課題の開始・終了点を決め、操作記録と利用者による用語の説明を比較する。 |
| [SPEC-R79 フォントと文字サイズの視認性](../catalog/specifications/SPEC-R79.yaml) | [AS-R79](../assurance/assessments/AS-R79.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 対象端末・倍率ごとに、入力欄やエラー表示の読み誤りを確認した記録がない。 | [DEC-57](../assurance/decisions/DEC-57.yaml)　代表利用者と画面設計担当　端末・画面版・倍率・強調する箇所を決め、変更前後の画面と読み誤りを記録する。 |
| [SPEC-R80 利用者による画面と文字の大きさの変更](../catalog/specifications/SPEC-R80.yaml) | [AS-R80](../assurance/assessments/AS-R80.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 利用者が選ぶ拡大方法と、変更後も操作できるかを示す画面記録がない。 | [DEC-57](../assurance/decisions/DEC-57.yaml)　代表利用者と画面設計担当　端末・画面版・倍率・強調する箇所を決め、変更前後の画面と読み誤りを記録する。 |
| [SPEC-R81 不要な手順の排除と少ない操作](../catalog/specifications/SPEC-R81.yaml) | [AS-R81](../assurance/assessments/AS-R81.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 登録・回答・確定の開始点と終了点が未合意。必要な確認と不要な反復を分けた測定結果がない。 | [DEC-56](../assurance/decisions/DEC-56.yaml)　救急隊・医療機関の代表利用者と業務設計担当　役割と課題の開始・終了点を決め、操作記録と利用者による用語の説明を比較する。 |
| [SPEC-R82 指示・説明・メニューの正確で分かりやすい用語](../catalog/specifications/SPEC-R82.yaml) | [AS-R82](../assurance/assessments/AS-R82.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 受入可否の回答と電話合意後の確定を、利用者が文言から区別できるか確認していない。 | [DEC-56](../assurance/decisions/DEC-56.yaml)　救急隊・医療機関の代表利用者と業務設計担当　役割と課題の開始・終了点を決め、操作記録と利用者による用語の説明を比較する。 |
| [SPEC-R83 文字とボタンによる留意点・重要度の伝達](../catalog/specifications/SPEC-R83.yaml) | [AS-R83](../assurance/assessments/AS-R83.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | どの留意点を強調するか未合意。文字やボタンの色・大きさに利用者が気付いた記録がない。 | [DEC-57](../assurance/decisions/DEC-57.yaml)　代表利用者と画面設計担当　端末・画面版・倍率・強調する箇所を決め、変更前後の画面と読み誤りを記録する。 |
| [SPEC-R84 誤操作を防ぐ配置・デザイン・タイミング案内](../catalog/specifications/SPEC-R84.yaml) | [AS-R84](../assurance/assessments/AS-R84.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 電話合意の前後で、利用者が配置や案内から正しい処理を選べるか未確認。操作の拒否だけでは判断できない。 | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当　重要操作と失敗条件を合意し、架空事案で案内の時点、実際の選択、修正・復帰結果を記録する。 |
| [SPEC-R85 問題のある入力箇所の強調と修正案内](../catalog/specifications/SPEC-R85.yaml) | [AS-R85](../assurance/assessments/AS-R85.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 必須漏れや形式不正を検出しても、利用者が箇所を特定して修正・再開できた記録がない。 | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当　重要操作と失敗条件を合意し、架空事案で案内の時点、実際の選択、修正・復帰結果を記録する。 |
| [SPEC-R86 重要な処理の前の注意喚起](../catalog/specifications/SPEC-R86.yaml) | [AS-R86](../assurance/assessments/AS-R86.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 注意喚起が必要な処理と表示の時点が未合意。確定前に内容を理解できたか未確認。 | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当　重要操作と失敗条件を合意し、架空事案で案内の時点、実際の選択、修正・復帰結果を記録する。 |
| [SPEC-R87 問題解決に役立つエラーメッセージ](../catalog/specifications/SPEC-R87.yaml) | [AS-R87](../assurance/assessments/AS-R87.yaml) [GAP-21](../assurance/gaps/GAP-21.yaml) | 入力不備や遷移失敗の案内を受けて、利用者が復帰や代替手段を選べた記録がない。原画面の文言も一部未確定。 | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当　重要操作と失敗条件を合意し、架空事案で案内の時点、実際の選択、修正・復帰結果を記録する。 |
| [SPEC-R88 迷ったときに参照できるガイド・操作説明](../catalog/specifications/SPEC-R88.yaml) | [AS-R88](../assurance/assessments/AS-R88.yaml) [GAP-22](../assurance/gaps/GAP-22.yaml) | 実証時の簡易ガイドはあるが、対象版の手順に合い、利用者が必要な情報を探せるか未確認。 | [DEC-59](../assurance/decisions/DEC-59.yaml)　導入担当と役割別の利用者代表　対象版・配布先と練習環境をそろえ、役割別の到達経路と開始前の操作記録を確認する。 |
| [SPEC-R89 実証開始前の練習環境](../catalog/specifications/SPEC-R89.yaml) | [AS-R89](../assurance/assessments/AS-R89.yaml) [GAP-22](../assurance/gaps/GAP-22.yaml) | 利用開始前に対象者が練習環境へ到達し、役割別の操作を試した記録がない。 | [DEC-59](../assurance/decisions/DEC-59.yaml)　導入担当と役割別の利用者代表　対象版・配布先と練習環境をそろえ、役割別の到達経路と開始前の操作記録を確認する。 |
| [SPEC-R90 熟知した管理者によるデモ実演](../catalog/specifications/SPEC-R90.yaml) | [AS-R90](../assurance/assessments/AS-R90.yaml) [GAP-22](../assurance/gaps/GAP-22.yaml) | 対象版で管理者が開始前に実演した日時・対象者・質疑の記録がない。 | [DEC-60](../assurance/decisions/DEC-60.yaml)　導入担当・操作を熟知した管理者と対象利用者　開始日と対象者を決め、実演記録、動画の公開・再生記録、同席訓練での質問と再試行を別々に照合する。 |
| [SPEC-R91 いつでも参照できるデモ動画](../catalog/specifications/SPEC-R91.yaml) | [AS-R91](../assurance/assessments/AS-R91.yaml) [GAP-22](../assurance/gaps/GAP-22.yaml) | 対象版の動画の公開先と公開日、利用者が必要時に再生できた記録がない。実演の記録だけでは判断できない。 | [DEC-60](../assurance/decisions/DEC-60.yaml)　導入担当・操作を熟知した管理者と対象利用者　開始日と対象者を決め、実演記録、動画の公開・再生記録、同席訓練での質問と再試行を別々に照合する。 |
| [SPEC-R92 管理者同席での利用者の操作訓練](../catalog/specifications/SPEC-R92.yaml) | [AS-R92](../assurance/assessments/AS-R92.yaml) [GAP-22](../assurance/gaps/GAP-22.yaml) | 原事業の開始判定は対象版の訓練記録には使えない。管理者同席で利用者本人が操作し、質問・再試行した記録がない。 | [DEC-60](../assurance/decisions/DEC-60.yaml)　導入担当・操作を熟知した管理者と対象利用者　開始日と対象者を決め、実演記録、動画の公開・再生記録、同席訓練での質問と再試行を別々に照合する。 |

## 画面・導入支援の保留と確認計画

[分解時の判断](../assurance/decisions/DEC-14.yaml)を引き継ぎ、[評価の扱い](../assurance/decisions/DEC-55.yaml)を更新しました。上表の保留のうち表4-1の確認手順を示します。担当は候補の役割です。実施日や結果は未記録です。

| 確認計画と仕様 | 条件を確認する相手 | 試すこと | 残す証跡 |
|---|---|---|---|
| [REVIEW-78](../assurance/reviews/REVIEW-78.yaml)・[SPEC-R78](../catalog/specifications/SPEC-R78.yaml) | [DEC-56](../assurance/decisions/DEC-56.yaml)　救急隊・医療機関の代表利用者と業務設計担当 | 役割ごとの登録・回答・確定の課題を、最初はマニュアルを参照せずに実施し、見た情報と迷った箇所を記録する。 | 画面記録、不要と判断した情報・理由、課題の達否、利用者の所感を保存する。 |
| [REVIEW-79](../assurance/reviews/REVIEW-79.yaml)・[SPEC-R79](../catalog/specifications/SPEC-R79.yaml) | [DEC-57](../assurance/decisions/DEC-57.yaml)　代表利用者と画面設計担当 | 対象端末の標準表示で患者番号・入力項目名・操作案内・エラーを読んでもらい、判読しづらい箇所を記録する。 | 端末・OS・表示倍率・画面寸法、該当画面、読み誤り・読みづらさ、再確認結果を保存する。 |
| [REVIEW-80](../assurance/reviews/REVIEW-80.yaml)・[SPEC-R80](../catalog/specifications/SPEC-R80.yaml) | [DEC-57](../assurance/decisions/DEC-57.yaml)　代表利用者と画面設計担当 | 対象環境で拡大・縮小し、入力・回答・確定に必要な文字とボタンを確認し、元の表示へ戻す。 | 拡大方法・倍率・変更前後の画面・到達できない項目を保存する。 |
| [REVIEW-81](../assurance/reviews/REVIEW-81.yaml)・[SPEC-R81](../catalog/specifications/SPEC-R81.yaml) | [DEC-56](../assurance/decisions/DEC-56.yaml)　救急隊・医療機関の代表利用者と業務設計担当 | 各課題の開始点と終了点を決め、入力・画面遷移・戻りを記録する。電話合意や重要操作の確認を不要な手順と混同しない。 | 手順の記録、操作回数、所要時間、不要と判断した手順・削減後の比較を保存する。 |
| [REVIEW-82](../assurance/reviews/REVIEW-82.yaml)・[SPEC-R82](../catalog/specifications/SPEC-R82.yaml) | [DEC-56](../assurance/decisions/DEC-56.yaml)　救急隊・医療機関の代表利用者と業務設計担当 | 救急隊・医療機関の代表利用者に案内やメニューの意味を説明してもらい、意図した業務との食い違いを記録する。 | 提示文言、利用者の解釈、誤解の箇所、変更案と再確認結果を保存する。 |
| [REVIEW-83](../assurance/reviews/REVIEW-83.yaml)・[SPEC-R83](../catalog/specifications/SPEC-R83.yaml) | [DEC-57](../assurance/decisions/DEC-57.yaml)　代表利用者と画面設計担当 | 画面を提示し、利用者に重要な操作と注意すべき点を挙げてもらい、定義した一覧と照合する。 | 対象操作・留意点一覧、画面記録、認識できなかった項目と再確認結果を保存する。 |
| [REVIEW-84](../assurance/reviews/REVIEW-84.yaml)・[SPEC-R84](../catalog/specifications/SPEC-R84.yaml) | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当 | 架空事案で電話前の受入可否回答と電話合意後の確定を依頼し、押すボタン・案内の理解・誤操作を観察する。 | 色・配置・案内文の画面、課題条件、選択結果、誤操作と回復の記録を保存する。 |
| [REVIEW-85](../assurance/reviews/REVIEW-85.yaml)・[SPEC-R85](../catalog/specifications/SPEC-R85.yaml) | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当 | 架空事案の必須項目を空にする場合と形式を誤る場合を試し、利用者が問題箇所へ到達して修正する過程を観察する。 | 入力値、エラー表示・強調・フォーカス等の画面、修正経路と結果を保存する。 |
| [REVIEW-86](../assurance/reviews/REVIEW-86.yaml)・[SPEC-R86](../catalog/specifications/SPEC-R86.yaml) | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当 | 合意した重要操作を実施し、注意喚起が現れる時点と実際にデータが変更される時点を記録する。 | 重要操作一覧、変更前後の状態、注意喚起の画面と時系列、利用者の理解を保存する。 |
| [REVIEW-87](../assurance/reviews/REVIEW-87.yaml)・[SPEC-R87](../catalog/specifications/SPEC-R87.yaml) | [DEC-58](../assurance/decisions/DEC-58.yaml)　医療機関・救急隊の代表利用者と画面設計担当 | 検証環境で合意したエラーを再現し、利用者が表示を読んで復帰・再入力・問合せ等の対応を選ぶ過程を観察する。 医療機関側の画面上の処理エラー、ホームへ戻る等の案内、読込中の更新、利用不能時の通常の搬送調整への切替を、対象条件に応じて確認する。 | エラー条件・表示文・選んだ対応・復帰結果・解決できなかった点を保存する。 画面案内と利用者の復帰操作を残し、固定文言の仕様が未確定な箇所は区別する。 |
| [REVIEW-88](../assurance/reviews/REVIEW-88.yaml)・[SPEC-R88](../catalog/specifications/SPEC-R88.yaml) | [DEC-59](../assurance/decisions/DEC-59.yaml)　導入担当と役割別の利用者代表 | 登録、回答と確定の区別、障害時の対応をガイドで探し、対象システムの操作と読み合わせる。過去の連絡先へ連絡しない。 | ガイドの版・配布形態・対応するシステム版、探す課題と結果、説明との不一致を保存する。 |
| [REVIEW-89](../assurance/reviews/REVIEW-89.yaml)・[SPEC-R89](../catalog/specifications/SPEC-R89.yaml) | [DEC-59](../assurance/decisions/DEC-59.yaml)　導入担当と役割別の利用者代表 | 対象者へ環境と手順を案内し、架空データの登録・回答・確定を体験する。外部配信は模擬し、本番データを利用しない。 | 環境の版・対象役割・提供日・利用開始日・体験した手順・案内記録を保存する。 |
| [REVIEW-90](../assurance/reviews/REVIEW-90.yaml)・[SPEC-R90](../catalog/specifications/SPEC-R90.yaml) | [DEC-60](../assurance/decisions/DEC-60.yaml)　導入担当・操作を熟知した管理者と対象利用者 | 管理者による架空事案の操作実演を行い、対象者に回答と確定の違い等を説明する。理解できなかった点を確認する。 | 実演者の役割・実施日時・対象者・対象版・台本・質問と回答を保存する。 |
| [REVIEW-91](../assurance/reviews/REVIEW-91.yaml)・[SPEC-R91](../catalog/specifications/SPEC-R91.yaml) | [DEC-60](../assurance/decisions/DEC-60.yaml)　導入担当・操作を熟知した管理者と対象利用者 | 対象者の環境から動画の案内を辿り、任意の操作箇所を再生し、説明と操作版の一致を確認する。 | 動画の版・内容・公開日・到達経路・対象利用者の再生確認・更新担当を保存する。 |
| [REVIEW-92](../assurance/reviews/REVIEW-92.yaml)・[SPEC-R92](../catalog/specifications/SPEC-R92.yaml) | [DEC-60](../assurance/decisions/DEC-60.yaml)　導入担当・操作を熟知した管理者と対象利用者 | 利用者が架空事案を操作し、同席する管理者へ質問する。説明後の再試行と未解決の疑問を記録する。 | 開催日・対象版・参加者の役割・実施課題・質問回答・再試行結果・残課題を保存する。 |

## 外部基準ごとの判断

[今回の受入条件](../assurance/decisions/DEC-49.yaml)は4基準すべての適用版・適用範囲の確定です。4件とも[準拠対象文書の原要求](../catalog/specifications/SPEC-R64.yaml)を保持します。2025-02-16時点の公開版をラボの実証業務に適用し、実証当時の契約や後続環境での適用と区別します。資料にアクセスできても本件での採用・準拠が確定するわけではありません。

| 対象 | 採否 | 残る確認 | 確認先 |
|---|---|---|---|
| [STD-01 政府統一基準群](../catalog/standards/STD-01.yaml) | ラボの適用版を確定 | 実環境への移行時に確認する事項。実運用の所管・システム境界、委託先との責任分界、必要な経過措置。 | 依頼者・調達担当・情報管理責任者 |
| [STD-02 厚生労働省情報セキュリティポリシー](../catalog/standards/STD-02.yaml) | 確認待ち | 2025-02-16時点の版識別子、対象部局・運用者・受託者と患者情報取扱業務の範囲が分かる公開根拠。 | 依頼者・厚生労働省医政局の本件調達担当・情報管理責任者 |
| [STD-03 医療情報システムの安全管理に関するガイドライン](../catalog/standards/STD-03.yaml) | ラボの適用版を確定 | 実環境への移行時に確認する事項。実際の医療機関の管理体制、情報の保管・廃棄、運用委託先との契約と役割。 | 依頼者・医療機関の情報管理責任者・システム運用担当 |
| [STD-04 医療情報を取り扱う情報システム・サービスの提供事業者における安全管理ガイドライン](../catalog/standards/STD-04.yaml) | ラボの適用版を確定 | 実環境への移行時に確認する事項。実際の契約関係、再委託先と外部サービスが扱う情報、患者指示による受領の有無。 | 依頼者・サービス提供事業者・契約担当・基準照合担当 |

## ラボで確定した適用版と業務範囲

| 判断 | 基準 | 適用版 | 対象業務と境界 |
|---|---|---|---|
| [DEC-50](../assurance/decisions/DEC-50.yaml) | [STD-01](../catalog/standards/STD-01.yaml) | 政府統一基準群 令和5年度版（ガイドラインは2024-07-24一部改定） | 原要求の政府情報システムを想定し、管理運営者が扱う患者情報・職務情報、登録、照会、搬送調整、保存、通知の送受信と運用委託の境界を対象とする。救急隊や病院の組織全体、外部サービス内部の運用は含めない。 |
| [DEC-51](../assurance/decisions/DEC-51.yaml) | [STD-03](../catalog/standards/STD-03.yaml) | 医療情報システムの安全管理に関するガイドライン 第6.0版 | 医療機関等の経営管理・企画管理・システム運用の役割から、患者情報の参照、受入可否の回答、搬送時の情報の引継ぎ、保管・廃棄と委託の管理を対象とする。救急隊の組織全体と院内の他システムは含めない。サービス提供側はSTD-04に分ける。 |
| [DEC-52](../assurance/decisions/DEC-52.yaml) | [STD-04](../catalog/standards/STD-04.yaml) | 医療情報システム・サービスの提供事業者向けガイドライン 第1.1版 | 医療機関にシステムを提供する事業者とその運用・保守・資源提供者を想定し、患者情報の受領、保存、共有、通知連携と再委託の責任分界を対象とする。機器の売買だけの者、患者の指示による別サービスへの提供、実際の外部事業者の内部業務は再現範囲に含めない。 |

## 争点ごとの根拠と提案

### [DEC-01](../assurance/decisions/DEC-01.yaml) 実証中の変更を含む基準版（基準版・合意済み）

本文・図・備考に旧称が混在する。

公開資料の実証時仕様に別紙1の2025-02-16の変更を反映し、「年代」を「年齢」、「消防本部／消防署」を「救急隊」とする。旧表記は出典に保持し、将来案は別管理とする。

別紙1の備考と2026-12-19の依頼者回答「変更後を採用する」に基づく。年齢の算出時点・閏日の扱い、外部基準の版と範囲はこの合意に含まない。

確認先　依頼者（2026-12-19合意）

次の確認　画面・通知・QRの再点検時に変更後の表示を照合する。年齢の算出条件はDEC-05で確認する。

関連仕様　 [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R40](../catalog/specifications/SPEC-R40.yaml)

根拠箇所　 [FR-F-1-1-2-1](../catalog/fragments/FR-F-1-1-2-1.yaml) [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml)

### [DEC-03](../assurance/decisions/DEC-03.yaml) 電話合意の証跡を模擬する（代替モデル・確認待ち）

YDE単体で電話による受入合意を確認できるか。

確定操作で電話確認済みの申告を必須とする。通話の成立・当事者の本人性は検証範囲外。

フローは電話後の受入確定を明記する。申告項目の名称・記録方法は実験用の追加である。

確認先　依頼者（基準版レビュー）

次の確認　電話で合意した相手・時刻の記録方法と模擬操作の限界を運用担当に示し、必要な証跡と保管先を決める。

関連仕様　 [SPEC-R07](../catalog/specifications/SPEC-R07.yaml) [SPEC-R124](../catalog/specifications/SPEC-R124.yaml) [SPEC-R150](../catalog/specifications/SPEC-R150.yaml)

根拠箇所　 [FR-SRC-04-01](../catalog/fragments/FR-SRC-04-01.yaml) [FR-F-1-3-1-1](../catalog/fragments/FR-F-1-3-1-1.yaml)

### [DEC-04](../assurance/decisions/DEC-04.yaml) 取り下げ確認ボタンの表記（記載の不一致・確認待ち）

機能一覧の取り下げ処理の説明に「受入確定」ボタンとある。

モデル操作名は「受入確定を取り下げる」とし、原画面の正確な文言は要確認にする。

遷移先は搬送先調整中・搬送先空白と明確で、操作名から誤って確定しないよう区別する。

確認先　依頼者（基準版レビュー）

次の確認　画面設計担当に当時の確定版画面を照会し、確認画面のボタン名と実行後の状態を別々に確認する。

関連仕様　 [SPEC-R26](../catalog/specifications/SPEC-R26.yaml) [SPEC-R125](../catalog/specifications/SPEC-R125.yaml) [SPEC-R126](../catalog/specifications/SPEC-R126.yaml)

根拠箇所　 [FR-F-1-3-3-1](../catalog/fragments/FR-F-1-3-3-1.yaml) [FR-SRC-06-02](../catalog/fragments/FR-SRC-06-02.yaml)

### [DEC-05](../assurance/decisions/DEC-05.yaml) 登録時年齢と未確定の入力規則（未指定の条件・確認待ち）

年齢の基準時点・閏日、性別・JCSの選択肢、GCSのEVM各桁はどう定めるか。

年齢は入力した登録日時の日付で暫定算出し、誕生月日前は年差から1を引く。閏日生まれの非閏年は3月1日に加算する実験条件。性別・JCSは仮の文字列、GCSは3桁文字列にとどめる。

DEC-08で仕様一覧の本文・備考とガイドの画面を照合した。年齢への変更、性別・JCSの単一選択、GCSのEVM数字3桁は確認できるが、基準時点・閏日・全選択肢・EVM各桁の許容範囲は保存資料から確定できない。暫定条件を法令上の年齢や臨床上の判定規則として認定しない。

確認先　依頼者・資料照合担当

次の確認　時点・時区・閏日境界の期待年齢と性別・JCSの候補表、GCS各桁の範囲を項目単位で取得して再試験する。

関連仕様　 [SPEC-R18](../catalog/specifications/SPEC-R18.yaml) [SPEC-R34](../catalog/specifications/SPEC-R34.yaml) [SPEC-R36](../catalog/specifications/SPEC-R36.yaml)

根拠箇所　 [FR-F-1-1-2-13](../catalog/fragments/FR-F-1-1-2-13.yaml) [FR-F-1-1-2-2](../catalog/fragments/FR-F-1-1-2-2.yaml) [FR-F-1-1-2-8](../catalog/fragments/FR-F-1-1-2-8.yaml) [FR-SRC-07-01](../catalog/fragments/FR-SRC-07-01.yaml) [FR-SRC-07-04](../catalog/fragments/FR-SRC-07-04.yaml)

### [DEC-06](../assurance/decisions/DEC-06.yaml) マスタの集約と削除の実験条件（代替モデル・確認待ち）

YDE内で運用マスタと削除時の参照をどう管理するか。

PF-01の配列へ各マスタを保有し、YAML操作で登録・更新・削除する。参照中の医療機関・医療圏の削除を拒否する。通知先は番号を送信時の記録へ写す。

原資料の医療機関と通知受信用番号は別レコード。集約文書、採番、二次医療圏の保守操作、参照中の削除拒否は実験用の設計であり、原資料の追加要求として扱わない。

確認先　依頼者・後続設計担当

次の確認　後続設計担当とマスタ別に一意性・採番・参照中の削除・過去の宛先保持を確認し、PF-01への集約の採否を記録する。

関連仕様　 [SPEC-R41](../catalog/specifications/SPEC-R41.yaml) [SPEC-R42](../catalog/specifications/SPEC-R42.yaml) [SPEC-R43](../catalog/specifications/SPEC-R43.yaml) [SPEC-R44](../catalog/specifications/SPEC-R44.yaml) [SPEC-R45](../catalog/specifications/SPEC-R45.yaml) [SPEC-R46](../catalog/specifications/SPEC-R46.yaml) [SPEC-R47](../catalog/specifications/SPEC-R47.yaml) [SPEC-R48](../catalog/specifications/SPEC-R48.yaml) [SPEC-R49](../catalog/specifications/SPEC-R49.yaml) [SPEC-R50](../catalog/specifications/SPEC-R50.yaml)

根拠箇所　 [FR-F-2-1-1-1](../catalog/fragments/FR-F-2-1-1-1.yaml) [FR-F-2-1-2-1](../catalog/fragments/FR-F-2-1-2-1.yaml) [FR-F-2-3-1-1](../catalog/fragments/FR-F-2-3-1-1.yaml) [FR-F-2-3-3-1](../catalog/fragments/FR-F-2-3-3-1.yaml)

### [DEC-24](../assurance/decisions/DEC-24.yaml) 取り下げ後の再表示に48時間非表示を優先するか（記載の不一致・確認待ち）

別紙1の1-3-3-2は全医療機関への再表示、1-2-5-10は登録48時間後の非表示を求める。両者が重なった場合の表示をどう判定するか。

候補Aは48時間未満だけ再表示し、期限到達後は非表示を維持する。候補Bは取り下げ後の再表示を例外として扱い、例外期間・再停止条件を別途定める。どちらも未採用で、合意までSPEC-R146を保留とする。

原文に期限の延長・リセットや優先順位の指定がない。現モデルの申告時刻ビューがどちらの結果を返しても、それだけで原資料の規則を確定しない。48時間未満の再表示、期限ちょうど/経過後の取り下げ、再表示後の期限到達を分けて確認する。

確認先　依頼者・業務/認可/時間制御の設計担当

次の確認　登録後48時間の直前・到達時・経過後に取り下げた3例で、一覧と直接参照の許否を同時に決める。

関連仕様　 [SPEC-R15](../catalog/specifications/SPEC-R15.yaml) [SPEC-R146](../catalog/specifications/SPEC-R146.yaml)

根拠箇所　 [FR-F-1-3-3-2](../catalog/fragments/FR-F-1-3-3-2.yaml) [FR-F-1-2-5-10](../catalog/fragments/FR-F-1-2-5-10.yaml)

### [DEC-27](../assurance/decisions/DEC-27.yaml) 患者検索の「患者番号等」の範囲（未指定の条件・確認待ち）

L3説明の「患者番号等」の「等」は、患者番号以外のどの検索項目を指すか。

患者番号全体/末尾と検索結果は既存SPEC-R114/115へ対応する。追加検索項目の有無は未採用。番号だけが対象なのか、他の項目を含めるのかを業務担当に確認し、必要な仕様を分解する。

L3説明は「患者番号等」、同じ行の機能概要は患者番号による検索と結果項目を記す。結果に表示する項目を検索入力へ自動転用しない。氏名検索や一覧の全列検索を補わず、BC-P03-R06を一部対応・解釈待ちとする。

確認先　Codex（照合記録）。依頼者・業務/画面/接続の設計担当（未指定条件の判断）。

次の確認　検索項目と照合方法を画面担当に確認し、患者番号以外を追加する場合は項目別の結果と可視範囲を定める。

関連仕様　 [SPEC-R114](../catalog/specifications/SPEC-R114.yaml) [SPEC-R115](../catalog/specifications/SPEC-R115.yaml)

根拠箇所　 [FR-L3-1-2-5-3](../catalog/fragments/FR-L3-1-2-5-3.yaml) [FR-F-1-2-5-3](../catalog/fragments/FR-F-1-2-5-3.yaml)

### [DEC-28](../assurance/decisions/DEC-28.yaml) 画像期限後のフォーム再起動と未登録状態の扱い（未指定の条件・確認待ち）

一から入力し直すというガイドの要件を前提に、再起動の発火方法、QR由来値・旧画像・旧時刻をどう扱うか。

患者入力を一からやり直すことを基準とする。ガイドの再起動されるという記載とL3の再起動する業務、要求画面との関係を確認する。QR由来の設定と患者が入力した値を分け、旧画像の利用可否・失効と再登録の時刻条件を合意する。入力値を保持する案を原仕様同等の選択肢にせず、変更提案なら明示して別途判断する。

ガイドPDF1の注意枠は、最初の画像から10分後にフォームが再起動され一から入力し直すと明記する。この既知条件を反映したが、自動再起動か利用者の再操作か、QR由来値、旧画像・旧時刻の扱いまでは確定していない。SPEC-R149は保留・未実行を維持する。

確認先　Codex（照合記録）。依頼者・業務/画面/接続の設計担当（未指定条件の判断）。

次の確認　画像の期限到達後に再起動する例で、QR設定・再入力・旧画像・時刻を分けて比較し、発火方法と失効条件を決める。

関連仕様　 [SPEC-R16](../catalog/specifications/SPEC-R16.yaml) [SPEC-R51](../catalog/specifications/SPEC-R51.yaml) [SPEC-R149](../catalog/specifications/SPEC-R149.yaml)

根拠箇所　 [FR-L3-1-1-2-18](../catalog/fragments/FR-L3-1-1-2-18.yaml) [FR-F-1-1-2-18](../catalog/fragments/FR-F-1-1-2-18.yaml) [FR-GUIDE-P01-04](../catalog/fragments/FR-GUIDE-P01-04.yaml)

### [DEC-30](../assurance/decisions/DEC-30.yaml) 受入確定から実搬送へ引き継ぐ確認順と取り下げ時の連絡（業務運用・確認待ち）

確定登録・通知の確認・実搬送への引き継ぎを誰がどの順で確認し、通知遅延や搬送着手と取り下げが重なった場合にどう連絡・再調整するか。

図の「受入確定次第 即座に搬送に進む」と取り下げ後の架電再開を保持する。業務運用担当が確認順・連絡手段・責任者を合意してから架空事案で訓練する。SMS受信を必須の開始条件にする案や一定秒数の目標、搬送開始済みのときの処置はいずれも未採用。

図には確定から搬送への直接経路、確定確認の経路、取り下げ確認から架電へ戻る経路がある。通信遅延時や実搬送開始後の具体的な連絡・判断手順は記されていない。状態の差し戻しだけで現実の搬送まで巻き戻す規則を補わない。

確認先　依頼者・救急隊/医療機関の業務運用担当

次の確認　確定後の連絡遅延と取り下げが重なる例で担当・連絡順・記録を合意し、架空事案で引き継ぎを確認する。

関連仕様　 [SPEC-R151](../catalog/specifications/SPEC-R151.yaml)

根拠箇所　 [FR-FLOW-P01-19](../catalog/fragments/FR-FLOW-P01-19.yaml) [FR-FLOW-P03-10](../catalog/fragments/FR-FLOW-P03-10.yaml) [FR-FLOW-P03-11](../catalog/fragments/FR-FLOW-P03-11.yaml)

### [DEC-32](../assurance/decisions/DEC-32.yaml) 利用不能時の通常手順と復旧後の照合（業務運用・確認待ち）

ガイドが求める通常の方法への切替について、両役割の担当・手順・記録と復旧時の照合をどう定めるか。

現行の通常手順を業務運用担当に確認し、アクセス不能・端末故障の切替と、途中で登録/回答/確定を行っていた場合の記録・復旧時の照合を合意する。詳細が決まるまでSPEC-R155を保留し、無条件の自動再送・重複登録・実搬送制御を追加しない。

ガイドは救急隊・医療機関の双方に切替を求めるが、通常の方法の具体手順や復旧処理は示さない。エラー表示のSPEC-R87、手動更新のSPEC-R156、実搬送の接点DEC-30とは確認範囲を分ける。

確認先　依頼者・救急隊/医療機関の業務運用担当・システム運用担当

次の確認　計画停止・障害・端末故障ごとに代替手段と実施者を確かめ、復旧時の重複防止と回答・確定結果の照合を確認する。

関連仕様　 [SPEC-R62](../catalog/specifications/SPEC-R62.yaml) [SPEC-R63](../catalog/specifications/SPEC-R63.yaml) [SPEC-R155](../catalog/specifications/SPEC-R155.yaml)

根拠箇所　 [FR-GUIDE-P02-06](../catalog/fragments/FR-GUIDE-P02-06.yaml) [FR-GUIDE-P04-08](../catalog/fragments/FR-GUIDE-P04-08.yaml)

### [DEC-34](../assurance/decisions/DEC-34.yaml) 無操作24時間の活動判定と再認証の確認条件（未指定の条件・確認待ち）

PFの無操作24時間を数える有効操作、判定契機、複数タブ/端末のセッション共有範囲と時計精度をどう定めるか。

24時間以上の無操作後に二要素を含む再ログインが必要という既知条件を維持する。閲覧・書込・自動更新・バックグラウンド通信のどれが時間を更新するか、試験時計・境界のアクセス拒否と表示、タブ/端末間の扱いを認証担当と合意する。

報告書48ページは時間と再認証を明記するが、個別の活動判定やセッション実装は指定しない。24時間未満の無条件なアクセス許可、全端末共通の猶予、自動ロック24時間を推定しない。将来の認証案は採用していない。

確認先　依頼者・医療機関の運用担当・認証/セッション設計担当

次の確認　タブ・端末・自動更新ごとの最終操作時刻を定義し、無操作24時間の前後と到達時の再認証を確認する。

関連仕様　 [SPEC-R158](../catalog/specifications/SPEC-R158.yaml)

根拠箇所　 [FR-REPORT-P48-04](../catalog/fragments/FR-REPORT-P48-04.yaml)

### [DEC-41](../assurance/decisions/DEC-41.yaml) 保管期限と削除対象（情報保護・確認待ち）

どの時点から何日間、どの記録を残し、誰が削除完了を確認するか。

DEC-02に従い、医療機関への48時間後の非表示と削除期限を分ける。期限の値は保留する。

別紙6は必要最低限の期間と経過後の削除を求めるが、期間・起算点・複製の扱いを特定できない。

確認先　情報管理責任者・基盤担当

次の確認　本体・画像・複製・バックアップの区分ごとに、起算点、期間、削除と復元の手順、承認者を記録し、期限前後を確認する。

関連仕様　 [SPEC-R24](../catalog/specifications/SPEC-R24.yaml)

根拠箇所　 [FR-SRC-08-02](../catalog/fragments/FR-SRC-08-02.yaml)

### [DEC-42](../assurance/decisions/DEC-42.yaml) 同時利用と操作負荷の合否（性能・容量・確認待ち）

43同時利用と430操作をどの時間幅・操作構成で、何をもって合格とするか。

原資料の規模を試験入力の候補とする。430件を毎秒の要求に変換しない。

操作構成・計測時間・応答時間・許容失敗率を特定できない。

確認先　性能試験担当・業務設計担当

次の確認　代表操作の混在比、試験時間、対象環境、応答時間と失敗率の合格線を承認した試験表を用意する。

関連仕様　 [SPEC-R52](../catalog/specifications/SPEC-R52.yaml)

根拠箇所　 [FR-NF-52](../catalog/fragments/FR-NF-52.yaml)

### [DEC-43](../assurance/decisions/DEC-43.yaml) 想定容量の対象と余裕（性能・容量・確認待ち）

約9GBの試算に対し何を測り、どの程度の余裕を確保するか。

約3000件、画像平均1枚を含む1件約3MBを原試算として保持する。必要な配備容量は未決とする。

保持期間、画像分布、索引・複製・ログの算入、余裕率を特定できない。

確認先　基盤担当・性能試験担当

次の確認　DEC-41の保管方針に合わせて内訳と余裕率を決め、想定件数の登録・参照と実使用量を記録する。

関連仕様　 [SPEC-R53](../catalog/specifications/SPEC-R53.yaml)

根拠箇所　 [FR-NF-53](../catalog/fragments/FR-NF-53.yaml)

### [DEC-44](../assurance/decisions/DEC-44.yaml) 外部基準を照合する単位と範囲（外部基準・確認待ち）

厚生労働省情報セキュリティポリシーの基準日版とラボの適用範囲を公開資料から特定できるか。

DEC-49で2025-02-16時点の公開版を基準にした。政府統一基準群・医療機関等・提供事業者はDEC-50〜52で確定。STD-02は確認待ちのまま残す。

原仕様はポリシー名だけを列挙。公開された本件の調達審査記録と別案件の開示例では本件の適用版・範囲を確定できない。

確認先　依頼者・調達担当・情報管理責任者・契約担当

次の確認　STD-02の公開根拠が得られたら、版・対象業務と役割を照合する。確定まではSPEC-R64を保留し、仕様整理と全体受入を未完了に残す。

関連仕様　 [SPEC-R64](../catalog/specifications/SPEC-R64.yaml)

根拠箇所　 [FR-NF-64](../catalog/fragments/FR-NF-64.yaml) [FR-STD-07](../catalog/fragments/FR-STD-07.yaml) [FR-STD-11](../catalog/fragments/FR-STD-11.yaml)

### [DEC-45](../assurance/decisions/DEC-45.yaml) 第三者提供の判断と記録（情報保護・確認待ち）

原則と5例外ごとに誰がどの根拠で提供の可否と範囲を決めるか。

条件別に承認者・確認資料・提供範囲・記録を区別する。例外の記載だけで操作を許可しない。

原資料から個別案件の判断手順や証跡を確定できない。

確認先　情報管理責任者・運用担当

次の確認　提供しない例と5例外の架空事案で、該当条件・判断担当・承認記録と対象項目を確認する。

関連仕様　 [SPEC-R73](../catalog/specifications/SPEC-R73.yaml)

根拠箇所　 [FR-PR-73](../catalog/fragments/FR-PR-73.yaml) [FR-PR-73-CONT](../catalog/fragments/FR-PR-73-CONT.yaml)

### [DEC-46](../assurance/decisions/DEC-46.yaml) 開示・訂正等の受付と回答範囲（情報保護・確認待ち）

本人確認、回答期間と全部・一部に応じない判断の手順をどう定めるか。

受付から回答までの記録を残し、全対応・一部対応・不応答の各経路を分ける。

原資料の合理的な期間・範囲から日数、本人確認手段、判断者は特定できない。

確認先　相談窓口・情報管理責任者

次の確認　3経路の架空の受付例で、確認資料、担当、回答期限、判断理由と記録先を定めて照合する。

関連仕様　 [SPEC-R74](../catalog/specifications/SPEC-R74.yaml)

根拠箇所　 [FR-PR-74](../catalog/fragments/FR-PR-74.yaml)

### [DEC-47](../assurance/decisions/DEC-47.yaml) ポリシー改定の判断と承認（情報保護・確認待ち）

どの担当が必要性・相当性と利用目的との整合を評価し、適用日を確定するか。

改定の判断と重要な変更の告知を別に管理する。告知日数から改定の判断規則を推定しない。

改定の観点はあるが、決裁担当と判断の記録方法が未指定。

確認先　情報管理責任者・運用担当

次の確認　改定前後の条項、目的、判断理由、承認者、適用日の記録例を確認し、重要な変更はSPEC-R77の告知要件へつなぐ。

関連仕様　 [SPEC-R76](../catalog/specifications/SPEC-R76.yaml)

根拠箇所　 [FR-PR-76](../catalog/fragments/FR-PR-76.yaml)

### [DEC-56](../assurance/decisions/DEC-56.yaml) 役割別の課題と用語（画面の使いやすさ・確認待ち）

どこからどこまでを一つの課題とし、表示・操作・用語の迷いをどう判断するか。

登録、回答、電話合意後の確定を分ける。操作回数に加え、不要な反復と業務上必要な確認を記録する。

役割や課題の区切りにより手順数と用語の受け止め方が変わる。

確認先　救急隊・医療機関の代表利用者と業務設計担当

次の確認　役割と課題の開始・終了点を決め、操作記録と利用者による用語の説明を比較する。

関連仕様　 [SPEC-R78](../catalog/specifications/SPEC-R78.yaml) [SPEC-R81](../catalog/specifications/SPEC-R81.yaml) [SPEC-R82](../catalog/specifications/SPEC-R82.yaml)

根拠箇所　 [FR-UX-78](../catalog/fragments/FR-UX-78.yaml) [FR-UX-81](../catalog/fragments/FR-UX-81.yaml) [FR-UX-82](../catalog/fragments/FR-UX-82.yaml)

### [DEC-57](../assurance/decisions/DEC-57.yaml) 文字の視認性と拡大後の操作（画面の使いやすさ・確認待ち）

どの端末と表示条件で、識別・拡大・強調の効果を確かめるか。

標準表示と利用者が選んだ拡大表示で同じ課題を試す。重要な情報や操作に到達できたか記録する。

端末、倍率、利用者群や強調すべき箇所が固定されていない。

確認先　代表利用者と画面設計担当

次の確認　端末・画面版・倍率・強調する箇所を決め、変更前後の画面と読み誤りを記録する。

関連仕様　 [SPEC-R79](../catalog/specifications/SPEC-R79.yaml) [SPEC-R80](../catalog/specifications/SPEC-R80.yaml) [SPEC-R83](../catalog/specifications/SPEC-R83.yaml)

根拠箇所　 [FR-UX-79](../catalog/fragments/FR-UX-79.yaml) [FR-UX-80](../catalog/fragments/FR-UX-80.yaml) [FR-UX-83](../catalog/fragments/FR-UX-83.yaml)

### [DEC-58](../assurance/decisions/DEC-58.yaml) 誤操作の防止と入力・遷移エラーからの復帰（画面の使いやすさ・確認待ち）

どの状態でどの案内が必要か。誤操作、入力不備、画面遷移の失敗から復帰できるか。

確定前の案内、処理の拒否、修正後の再開、代替手段の選択を別に観察する。

操作が制約で拒否された事実から、誤りに気付くか、修正方法が伝わるかは判断できない。

確認先　医療機関・救急隊の代表利用者と画面設計担当

次の確認　重要操作と失敗条件を合意し、架空事案で案内の時点、実際の選択、修正・復帰結果を記録する。

関連仕様　 [SPEC-R84](../catalog/specifications/SPEC-R84.yaml) [SPEC-R85](../catalog/specifications/SPEC-R85.yaml) [SPEC-R86](../catalog/specifications/SPEC-R86.yaml) [SPEC-R87](../catalog/specifications/SPEC-R87.yaml)

根拠箇所　 [FR-UX-84](../catalog/fragments/FR-UX-84.yaml) [FR-UX-85](../catalog/fragments/FR-UX-85.yaml) [FR-UX-86](../catalog/fragments/FR-UX-86.yaml) [FR-UX-87](../catalog/fragments/FR-UX-87.yaml) [FR-SCREEN-ACTIONS](../catalog/fragments/FR-SCREEN-ACTIONS.yaml) [FR-GUIDE-RECOVERY](../catalog/fragments/FR-GUIDE-RECOVERY.yaml)

### [DEC-59](../assurance/decisions/DEC-59.yaml) ガイドと練習環境の提供（導入支援・確認待ち）

対象版と整合する教材・環境をいつどこで利用できるか。

版と利用開始日を明記し、説明を探す課題と架空データによる練習を行う。

紙面の提供実績やラボの存在からは、対象者に必要な時期に利用できたか分からない。

確認先　導入担当と役割別の利用者代表

次の確認　対象版・配布先と練習環境をそろえ、役割別の到達経路と開始前の操作記録を確認する。

関連仕様　 [SPEC-R88](../catalog/specifications/SPEC-R88.yaml) [SPEC-R89](../catalog/specifications/SPEC-R89.yaml)

根拠箇所　 [FR-UX-88](../catalog/fragments/FR-UX-88.yaml) [FR-UX-89](../catalog/fragments/FR-UX-89.yaml)

### [DEC-60](../assurance/decisions/DEC-60.yaml) 実演・動画公開・同席訓練の完了条件（導入支援・確認待ち）

開始前の実演、動画公開、本人による同席訓練を何で確認するか。

実施日、教材の版、対象者の役割と利用開始日を照合する。実演、再生確認、本人操作の結果を個別に残す。

原事業の実績や管理者の実演だけでは、対象版の動画への到達と本人の訓練を証明できない。

確認先　導入担当・操作を熟知した管理者と対象利用者

次の確認　開始日と対象者を決め、実演記録、動画の公開・再生記録、同席訓練での質問と再試行を別々に照合する。

関連仕様　 [SPEC-R90](../catalog/specifications/SPEC-R90.yaml) [SPEC-R91](../catalog/specifications/SPEC-R91.yaml) [SPEC-R92](../catalog/specifications/SPEC-R92.yaml)

根拠箇所　 [FR-UX-90](../catalog/fragments/FR-UX-90.yaml) [FR-UX-91](../catalog/fragments/FR-UX-91.yaml) [FR-UX-92](../catalog/fragments/FR-UX-92.yaml)

## 情報保護・非機能・運用の確認先

各行は末端仕様と差異の組です。確認先の作業は[差異の対応計画](gap-response-plan.md)にまとめています。実端末・導入支援を含む未実施の確認計画は[検証一覧](verification.md)で参照できます。

| 分類 | 仕様 | 受入条件 | 判定と差異 | 確認先と次の作業 |
|---|---|---|---|---|
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R24 保管期限と削除](../catalog/specifications/SPEC-R24.yaml) | 具体的な保管期間と削除対象・復元範囲を決定して削除検証する。 | [保留](../assurance/assessments/AS-R24.yaml)　[GAP-07](../assurance/gaps/GAP-07.yaml) | 依頼者・後続設計担当　情報管理責任者に、保持期間と削除・復元の対象範囲を確認する。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R25 管理者の患者情報閲覧制限](../catalog/specifications/SPEC-R25.yaml) | 通常管理者と例外承認の権限・証跡を分けて検証する。 | [未充足](../assurance/assessments/AS-R25.yaml)　[GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当　役割・経路・データごとの権限表と、例外閲覧の承認者を決める。 |
| [SPEC-N02](../catalog/specifications/SPEC-N02.yaml) | [SPEC-R52 利用規模と同時アクセスの目安](../catalog/specifications/SPEC-R52.yaml) | 43同時利用・430操作を試験条件へ落とし込み、操作の時間幅・混在比・応答時間・許容失敗率を合意して負荷試験する。 | [保留](../assurance/assessments/AS-R52.yaml)　[GAP-12](../assurance/gaps/GAP-12.yaml) | 依頼者・性能試験担当・基盤担当　性能・容量の合格条件を決めて試験計画へ落とし込む。 |
| [SPEC-N02](../catalog/specifications/SPEC-N02.yaml) | [SPEC-R53 実証データ量の見積り](../catalog/specifications/SPEC-R53.yaml) | 画像を含む想定データを用意し、対象範囲・余裕・保持期間を決めて容量と登録・参照を検証する。 | [保留](../assurance/assessments/AS-R53.yaml)　[GAP-12](../assurance/gaps/GAP-12.yaml) | 依頼者・性能試験担当・基盤担当　性能・容量の合格条件を決めて試験計画へ落とし込む。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R54 監視とインシデント対応体制](../catalog/specifications/SPEC-R54.yaml) | 採用基盤と運用側の責任分担、監視対象、連絡経路を確認し、体制・訓練記録で継続対応を確認する。 | [未充足](../assurance/assessments/AS-R54.yaml)　[GAP-13](../assurance/gaps/GAP-13.yaml) | 基盤担当・運用責任者・セキュリティ担当　候補基盤と運用側の分担を作り、体制・診断・監査資料を収集する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R55 脆弱性診断とパッチ適用](../catalog/specifications/SPEC-R55.yaml) | 診断対象・周期と適用判断の期限を決め、診断結果、対応判断、適用後の確認記録を照合する。 | [未充足](../assurance/assessments/AS-R55.yaml)　[GAP-13](../assurance/gaps/GAP-13.yaml) | 基盤担当・運用責任者・セキュリティ担当　候補基盤と運用側の分担を作り、体制・診断・監査資料を収集する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R56 SOCレポートによる統制確認](../catalog/specifications/SPEC-R56.yaml) | 対象サービス・期間・統制範囲を特定したレポートと責任分界を確認し、採用基盤での対応方法を判断する。 | [未充足](../assurance/assessments/AS-R56.yaml)　[GAP-13](../assurance/gaps/GAP-13.yaml) | 基盤担当・運用責任者・セキュリティ担当　候補基盤と運用側の分担を作り、体制・診断・監査資料を収集する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R57 6か月のログイン履歴](../catalog/specifications/SPEC-R57.yaml) | 認証基盤で実利用者のログインを記録し、対象期間の履歴を検索・保全できることを確認する。 | [未充足](../assurance/assessments/AS-R57.yaml)　[GAP-14](../assurance/gaps/GAP-14.yaml) | 認証基盤担当・端末管理担当・運用責任者　認証・データ・端末のログ取得点と保管・閲覧権限を設計する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R58 データ登録者と登録日時の記録](../catalog/specifications/SPEC-R58.yaml) | 対象データごとに認証した登録者・信頼できる時刻との対応を確認し、参照・訂正時の扱いを運用側と決める。 | [未充足](../assurance/assessments/AS-R58.yaml)　[GAP-14](../assurance/gaps/GAP-14.yaml) | 認証基盤担当・端末管理担当・運用責任者　認証・データ・端末のログ取得点と保管・閲覧権限を設計する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R59 実証用端末の操作ログ](../catalog/specifications/SPEC-R59.yaml) | 管理対象端末とログ項目・収集経路を決め、架空の操作を端末側から記録・検索できることを確認する。 | [未充足](../assurance/assessments/AS-R59.yaml)　[GAP-14](../assurance/gaps/GAP-14.yaml) | 認証基盤担当・端末管理担当・運用責任者　認証・データ・端末のログ取得点と保管・閲覧権限を設計する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R60 保存データの暗号化](../catalog/specifications/SPEC-R60.yaml) | 採用基盤の保存対象と鍵管理の責任を確認し、保存時暗号化の設定・適用範囲・運用証跡を取得する。 | [未充足](../assurance/assessments/AS-R60.yaml)　[GAP-15](../assurance/gaps/GAP-15.yaml) | 基盤担当・セキュリティ担当　原資料の方式と採用環境の差を記録し、適用基準を確認する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R61 通信データの暗号化](../catalog/specifications/SPEC-R61.yaml) | 接続経路と終端を特定し、実証時の記載と採用する環境の方式の差を記録して、接続試験と設定証跡で確認する。 | [未充足](../assurance/assessments/AS-R61.yaml)　[GAP-15](../assurance/gaps/GAP-15.yaml) | 基盤担当・セキュリティ担当　原資料の方式と採用環境の差を記録し、適用基準を確認する。 |
| [SPEC-N04](../catalog/specifications/SPEC-N04.yaml) | [SPEC-R62 計画停止と架電への切替](../catalog/specifications/SPEC-R62.yaml) | 周知、利用無効化、停止中画面、架電への切替、保守後の動作確認、利用有効化と業務再開を手順と訓練記録で照合する。 | [未充足](../assurance/assessments/AS-R62.yaml)　[GAP-16](../assurance/gaps/GAP-16.yaml) | 運用責任者・救急隊/医療機関の連絡担当・基盤担当　停止判断者・周知先・停止画面・架電切替・再開の責任分担を具体化する。 |
| [SPEC-N04](../catalog/specifications/SPEC-N04.yaml) | [SPEC-R63 緊急停止時の架電への切替](../catalog/specifications/SPEC-R63.yaml) | 停止判断者・連絡先・切替条件を定め、模擬障害で架電への切替を確認する。復旧・再開の承認条件は別途決定する。 | [未充足](../assurance/assessments/AS-R63.yaml)　[GAP-16](../assurance/gaps/GAP-16.yaml) | 運用責任者・救急隊/医療機関の連絡担当・基盤担当　停止判断者・周知先・停止画面・架電切替・再開の責任分担を具体化する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R64 準拠対象文書と適用版の確定](../catalog/specifications/SPEC-R64.yaml) | 対象文書の実証時の版と後続環境への適用版・範囲を特定し、条項別の要求・担当・証跡を確認する。 | [保留](../assurance/assessments/AS-R64.yaml)　[GAP-17](../assurance/gaps/GAP-17.yaml) | 依頼者・情報管理責任者・基準照合担当　STD-02の版と対象業務が確認できるまで保留。4件の確定後も条項別の要求・実施証跡を確認してから再評価する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R65 管理者サイトの二要素認証](../catalog/specifications/SPEC-R65.yaml) | 管理者アカウントでも二要素の検証を必須とし、未認証・片方だけの認証による管理機能の利用を拒否する。 | [未充足](../assurance/assessments/AS-R65.yaml)　[GAP-01](../assurance/gaps/GAP-01.yaml) | 依頼者・後続設計担当　役割・経路・データごとの権限表と、例外閲覧の承認者を決める。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R66 国内データセンターでの保管](../catalog/specifications/SPEC-R66.yaml) | 保存先・運用主体・複製先の所在と責任分界を基盤資料で確認し、代替基盤との相違を判断する。 | [未充足](../assurance/assessments/AS-R66.yaml)　[GAP-18](../assurance/gaps/GAP-18.yaml) | 基盤担当・運用責任者・情報管理責任者　対象基盤と復旧目標を決め、保全範囲・保持削除との整合を確認する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R67 端末のパスコードと自動ロック](../catalog/specifications/SPEC-R67.yaml) | 対象端末の設定を確認し、未解除時の操作拒否と離席後の自動ロックを実機で検証する。 | [未充足](../assurance/assessments/AS-R67.yaml)　[GAP-19](../assurance/gaps/GAP-19.yaml) | 端末管理担当・運用責任者　対象端末、管理方式、盗難・紛失時の連絡と削除承認を決める。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R68 盗難・紛失端末の遠隔削除](../catalog/specifications/SPEC-R68.yaml) | 対象データ・端末・実施権限を定め、架空データを使った端末管理基盤の試験で遠隔削除と結果を確認する。 | [未充足](../assurance/assessments/AS-R68.yaml)　[GAP-19](../assurance/gaps/GAP-19.yaml) | 端末管理担当・運用責任者　対象端末、管理方式、盗難・紛失時の連絡と削除承認を決める。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R69 ミラーリング・スナップショット・複製](../catalog/specifications/SPEC-R69.yaml) | 対象範囲と保存・複製・復元の設定を確認し、架空データの障害・復元試験で各方式の結果を記録する。 | [未充足](../assurance/assessments/AS-R69.yaml)　[GAP-18](../assurance/gaps/GAP-18.yaml) | 基盤担当・運用責任者・情報管理責任者　対象基盤と復旧目標を決め、保全範囲・保持削除との整合を確認する。 |
| [SPEC-N03](../catalog/specifications/SPEC-N03.yaml) | [SPEC-R70 関東・関西間の冗長構成](../catalog/specifications/SPEC-R70.yaml) | 構成と複製範囲を確認し、障害・切替・復旧を試験して結果を残す。復旧時間とデータ損失の受入条件は別途合意する。 | [未充足](../assurance/assessments/AS-R70.yaml)　[GAP-18](../assurance/gaps/GAP-18.yaml) | 基盤担当・運用責任者・情報管理責任者　対象基盤と復旧目標を決め、保全範囲・保持削除との整合を確認する。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R71 搬送患者情報の登録主体と利用目的](../catalog/specifications/SPEC-R71.yaml) | 項目ごとの目的、登録主体、利用者、利用経路を対応づけ、目的外利用がないことを運用・認可・記録で確認する。 | [未充足](../assurance/assessments/AS-R71.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R72 患者情報の不正アクセス・紛失・破壊・改ざん・漏えい対策](../catalog/specifications/SPEC-R72.yaml) | 5種類のリスクについて管理策・責任者・試験または運用証跡を揃え、既存の認証、監査、暗号化、保全、端末の各差異と重ねて確認する。 | [未充足](../assurance/assessments/AS-R72.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R73 第三者提供の原則と5つの例外](../catalog/specifications/SPEC-R73.yaml) | 原則と5例外、目的、同意困難の条件を欠落なく保持し、各例外の判断者・確認資料・承認・提供範囲・記録を情報管理責任者と確認する。 | [保留](../assurance/assessments/AS-R73.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R74 開示・訂正等の受付と全部・一部の不応答](../catalog/specifications/SPEC-R74.yaml) | 受付、本人確認、状況確認、回答範囲と期限、不応答の判断者・根拠・記録を具体化し、全対応・一部対応・不応答の手順を確認する。 | [保留](../assurance/assessments/AS-R74.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R75 患者情報の取扱いに関する問合せ窓口](../catalog/specifications/SPEC-R75.yaml) | 後続システムの窓口組織・連絡方法を決め、利用者が案内を確認して開示訂正・取扱い質問の受付へ到達できることを確認する。 | [未充足](../assurance/assessments/AS-R75.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R76 利用目的に反しない合理的なポリシー改定](../catalog/specifications/SPEC-R76.yaml) | 改定前後の目的と条項、必要性・相当性の判断根拠、判断者、版と適用日を記録する運用を確認する。 | [保留](../assurance/assessments/AS-R76.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N05](../catalog/specifications/SPEC-N05.yaml) | [SPEC-R77 重要なポリシー変更の1週間前までの告知](../catalog/specifications/SPEC-R77.yaml) | 重要な変更の識別、改定版、変更日、告知日時・方法・公開記録を対応づける。1週間前を満たす境界と満たさない場合を、合意した時刻・日付の数え方で確認する。 | [未充足](../assurance/assessments/AS-R77.yaml)　[GAP-20](../assurance/gaps/GAP-20.yaml) | 依頼者・情報管理責任者・後続の運用/認証担当　運用担当と目的・承認・受付・告知の手順を決め、架空データで模擬する範囲と外部で検証する範囲を分ける。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R78 簡潔で分かりやすい画面](../catalog/specifications/SPEC-R78.yaml) | 救急隊の登録と医療機関の回答・確定について、目的に不要な表示と迷う箇所を利用者が指摘できる形で確認する。 | [保留](../assurance/assessments/AS-R78.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R79 フォントと文字サイズの視認性](../catalog/specifications/SPEC-R79.yaml) | 対象端末・表示条件・利用者を決め、入力欄・一覧・操作案内・エラーの文字を識別できるか確認する。 | [保留](../assurance/assessments/AS-R79.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R80 利用者による画面と文字の大きさの変更](../catalog/specifications/SPEC-R80.yaml) | 対象端末の利用可能な拡大方法を明示し、利用者が変更でき、変更後も必要な情報・操作へ到達できるか確認する。 | [保留](../assurance/assessments/AS-R80.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R81 不要な手順の排除と少ない操作](../catalog/specifications/SPEC-R81.yaml) | 登録・回答・確定の課題ごとに手順を測り、業務上必要な確認と不要な反復を区別して削減可否を確認する。 | [保留](../assurance/assessments/AS-R81.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R82 指示・説明・メニューの正確で分かりやすい用語](../catalog/specifications/SPEC-R82.yaml) | 利用者が受入可否の回答と電話合意後の確定の意味・タイミングを区別し、表示用語を正しく説明できるか確認する。 | [保留](../assurance/assessments/AS-R82.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R83 文字とボタンによる留意点・重要度の伝達](../catalog/specifications/SPEC-R83.yaml) | 留意点・重要操作を先に列挙し、対象画面の文字・ボタンの色とサイズが利用者の認識に結び付くか確認する。 | [保留](../assurance/assessments/AS-R83.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R84 誤操作を防ぐ配置・デザイン・タイミング案内](../catalog/specifications/SPEC-R84.yaml) | 回答と確定の違いを利用者が見分け、電話合意の前後で意図した操作を選べるか確認する。 | [保留](../assurance/assessments/AS-R84.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R85 問題のある入力箇所の強調と修正案内](../catalog/specifications/SPEC-R85.yaml) | 必須未入力と形式不正の入力で、問題項目・修正方法を特定でき、修正後に処理を再開できるか確認する。 | [保留](../assurance/assessments/AS-R85.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R86 重要な処理の前の注意喚起](../catalog/specifications/SPEC-R86.yaml) | 重要な処理の対象を合意し、処理が確定する前に注意喚起へ到達し、内容を理解できるか確認する。 | [保留](../assurance/assessments/AS-R86.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R87 問題解決に役立つエラーメッセージ](../catalog/specifications/SPEC-R87.yaml) | 入力不備・画面遷移失敗等の想定条件を決め、メッセージから次の対応を選び、復帰又は代替手段へ移れるか確認する。 | [保留](../assurance/assessments/AS-R87.yaml)　[GAP-21](../assurance/gaps/GAP-21.yaml) | 依頼者・代表利用者・画面設計担当　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R88 迷ったときに参照できるガイド・操作説明](../catalog/specifications/SPEC-R88.yaml) | 役割別に必要な手順・注意・困ったときの対応へ到達でき、対象版の操作と説明が一致するか確認する。実証時の紙面形態も出典として保持する。 | [保留](../assurance/assessments/AS-R88.yaml)　[GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R89 実証開始前の練習環境](../catalog/specifications/SPEC-R89.yaml) | 対象利用者が開始前に練習環境へ到達でき、架空データで役割別の操作を体験できるか確認する。 | [保留](../assurance/assessments/AS-R89.yaml)　[GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R90 熟知した管理者によるデモ実演](../catalog/specifications/SPEC-R90.yaml) | 役割別の操作を説明できる管理者、実演内容、対象者、開始前の実施記録を確認する。 | [保留](../assurance/assessments/AS-R90.yaml)　[GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R91 いつでも参照できるデモ動画](../catalog/specifications/SPEC-R91.yaml) | 対象利用者が必要な時に対象版の実演動画へ到達・再生でき、開始前に公開されているか確認する。 | [保留](../assurance/assessments/AS-R91.yaml)　[GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
| [SPEC-N01](../catalog/specifications/SPEC-N01.yaml) | [SPEC-R92 管理者同席での利用者の操作訓練](../catalog/specifications/SPEC-R92.yaml) | 管理者同席のもと対象利用者自身が操作し、疑問を確認できる訓練を開始前に実施したか確認する。 | [保留](../assurance/assessments/AS-R92.yaml)　[GAP-22](../assurance/gaps/GAP-22.yaml) | 依頼者・導入担当・操作を熟知した管理者　具体的な担当・環境・判定条件を決め、架空データによる確認と記録を実施する。 |
