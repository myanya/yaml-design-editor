# 画面デザインの台帳と生成

ゲーム風のサイバーパンクを、濃紺の背景・シアンの主要操作・マゼンタの補助線で表す。
日本語の本文と入力欄を読みやすくし、状態は色と文字を併用する。点滅は使わず、動きを減らす利用者設定に従う。

## 入力と確定値

| 内容 | 人が書く場所 | 確定項目と利用先 |
|---|---|---|
| 配色・文字・余白・幅・動き・名前 | `design/detail/inputs/policies.yaml` のセクション `theme`（画面デザイン台帳。ステップ 6-6 で、`appearance/theme.yaml` からまとめた） | `final/application-theme.yaml` → 共通 CSS・業務画面・確認画面 |
| コンポーネントと CSS の対応 | 画面コンポーネントのクラスは変換定義 `detail-screen-styles` が持つ。画面コンポーネントに無いクラスの追加は `inputs/policies.yaml` のセクション `additions`（ID は `DCSS-`）、宣言のオーバーライドは `inputs/decisions.yaml`（対象は `CSS-クラス名`、変更できるのは `applies`） | `final/screen-designs/styles.yaml`（クラス 1 つを 1 レコード `CSS-`。追加したクラスは `addedBy` に指定の ID を持つ）→ CSS |
| 入力欄・型・制約 | 基本設計から導出した画面設計と、詳細設計のオーバーライド・追加 | `design/detail/final/screen-designs/operations/` → `design/program/final/application-web-forms.yaml` → Form |
| 入力エラーのメッセージ | 基本設計のメッセージ定義と、基本設計の個別のオーバーライド（対象 `MSG-…`） | `design/basic/final/messages.yaml` → `design/detail/final/messages.yaml`（詳細設計のメッセージ。ステップ 6-5）→ `design/program/final/application-web-forms.yaml` の `validationMessages` → Form の検査と入力エラー表示 |

表の省略したパスは `design/detail/` を起点にする。台帳は業務モデルから導けない方式の追加で、入力 ID と理由を確定項目に保持する。
台帳は YDE のフォームで編集でき、ダッシュボード「画面デザイン」で配色などの確定値とコンポーネントのクラスを確認できる。
ビューとレポートは確定値だけを読む。未確定の台帳を直接画面へ反映しない。

詳細設計の入力バリデーション `detail-document-input-gate` が色や単位、対応する出力方式を検査し、`application-theme` が保存する
（ステップ 6-4 で、テーマだけの入力バリデーション `application-theme-input-gate` を、ここへまとめた。検証結果は `design/detail/composed/input-check.yaml`）。
台帳と画面のクラスの追加の入力エラーは、詳細設計のどの部分生成でも止まり、テーマだけを作る部分生成（`generate <ws> application-theme`）も、詳細設計のほかの入力ファイルの入力エラーで止まる。
色は 6 桁の 16 進数、長さは px、アニメーションの時間は 0〜200 ms とする。文字列を CSS の宣言や外部資源として解釈しない。
CSS の通常の宣言はコンポーネントの対応表で管理し、`applies` に記す。従来の Tailwind ユーティリティ名から通常の CSS 宣言へ変更した。
Tailwind の `@apply` や Node の工程、外部フォントは使わず、独立アプリだけで配信する。

入力フォームは受け取る値のある 12 操作を生成する（うち 1 操作は、行のボタンが渡す番号だけを受け取り、入力画面は無い）。受け取る値のない 2 操作は Form を作らない。
必須・文字数・改行禁止などの形式・日付・配列の重複禁止・ネストの検査を接続する。
空文字だけを null にし、前後の空白は保持する。未対応の検査、型と検査の不一致、必要なメッセージの不足は生成前に拒否する。
これは入力の形式の検査であり、Service の業務検査の代わりにはしない。
Form と Service は、確定した項目キーで照合し、明細とクリア指定も別の入力型へ変換する。
接続と対応範囲は [アプリの生成「画面入力と Service の接続」](application-generation.md#画面入力と-service-の接続) を参照する。

## 再生成と確認

1. 台帳の色や文字を YDE で変更し、保存する。
2. 作業用コピーで設計を `generate <コピー先> --apply` し、検証した生成結果を反映する。使用中のワークスペースを閉じる必要はない。
3. `scripts/generate-app.ps1 -Apply` でアプリを生成する。
4. `app/` で `gradlew.bat bootJar` を実行し、`java -jar build/libs/todos-generated.jar` で起動する。
5. `http://localhost:8085/design-preview` で配色・入力・通知・一覧を確認する。

確認画面ではタイトルの未入力・101 文字、概要の未入力で「入力バリデーションを試す」を押し、欄の近くに日本語のエラーが出ることを見る。
正しい入力では形式確認の通知を出す。いずれも Service を呼ばず、DB を更新しない。
一覧と状態の値は表示例で、業務データではない。狭い画面での配置と、Tab キーでの移動、フォーカスの見え方も確認する。

業務の一覧・詳細・入力から確認・確定までの 30 画面も、同じ確定デザインと CSS を使う。
`http://localhost:8085/` から操作できる。テンプレートの場所と試し方は [業務画面の生成と確認](web-generation.md) を参照する。
