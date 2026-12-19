# 公開資料の保存と利用

[掲載元](https://www.mhlw.go.jp/stf/newpage_69814.html)から、2026-11-29 に掲載ページと PDF８点を取得しました。
原本は変更せず、出典 URL・取得時刻（UTC）・バイト数・SHA-256 を [取得記録](download-manifest.json) に保存しています。
Git に保存・取り出す際も原本のバイト列を維持するため、原資料には改行変換を適用しません。
PDF は合計87ページです。ページ数は保存したファイルから確認しています。

| 資料ID | 資料 | ページ数 | 原本 | 出典 |
|---|---|---|---|---|
| SRC-00 | 資料掲載ページ | — | [保存ファイル](originals/index.html) | [掲載元](https://www.mhlw.go.jp/stf/newpage_69814.html) |
| SRC-01 | 実証実施報告書 | 49 | [保存ファイル](originals/01-demonstration-report.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477567.pdf) |
| SRC-02 | 構築したプラットフォームモデルの仕様書案 | 18 | [保存ファイル](originals/02-platform-specification.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477569.pdf) |
| SRC-03 | 別紙1 業務仕様・機能仕様一覧 | 6 | [保存ファイル](originals/03-business-functions.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477571.pdf) |
| SRC-04 | 別紙2 業務フロー | 3 | [保存ファイル](originals/04-business-flows.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477572.pdf) |
| SRC-05 | 別紙3 システム全体構成・ER図 | 2 | [保存ファイル](originals/05-architecture-er.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477598.pdf) |
| SRC-06 | 別紙4 画面遷移図 | 2 | [保存ファイル](originals/06-screen-transitions.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477601.pdf) |
| SRC-07 | 別紙5 救急隊・医療機関向け簡易ガイド | 4 | [保存ファイル](originals/07-quick-guides.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477605.pdf) |
| SRC-08 | 別紙6 プライバシーポリシー | 3 | [保存ファイル](originals/08-privacy-policy.pdf) | [掲載元](https://www.mhlw.go.jp/content/10800000/001477611.pdf) |

## 棚卸しの記録

YDE の資料台帳は `catalog/sources/`、照合した箇所は `catalog/fragments/` にあります。現在の棚卸し状態は各YAML原本が正です。箇所ごとの照合を進めており、資料全体の棚卸し完了とは区別します。

PDF のページ番号はファイル先頭を１とし、印刷されたページ番号とは別の属性で記録します。図や表は抽出テキストだけで確定せず、画像を確認します。
資料が改訂された場合は別ファイルとして保存し、同じ URL でもハッシュの違いを記録します。原本を上書きしません。

原本の著作者・権利表記は維持します。カタログは要約と出典参照を基本とし、第三者へ再配布する段階では資料ごとの利用条件を確認します。

## 外部基準の追加調査（2026-12-01）

4つの準拠文書の版候補と適用判断は[基準一覧](../output/external-baselines.md)へ生成します。取得した9ファイル（PDF7点・掲載ページ2点）は`external/2026-12-01/`、取得URL・UTC時刻・バイト数・ハッシュは[追加取得記録](external-manifest-2026-12-01.json)に保存しました。取得日と掲載日・改訂日は別で、確認できない掲載日は資料台帳で省略します。

この調査時点では提供事業者向けの公式本文はHTTP 403、厚生労働省情報セキュリティポリシー本文は未取得です。[取得できなかった経路](external-retrieval-2026-12-01.yaml)を残しています。別調達の仕様書は開示条件の参考例であり、本件の契約条件やポリシー本文を代替しません。

照合は表紙・改訂履歴・適用対象など台帳に記した箇所に限ります。旧版候補を実証時の採用版と断定せず、新しい版へも自動更新しません。2026-12-01の調査時点では4件とも確認待ちでした。現在のラボの判断は[外部基準一覧](../output/external-baselines.md)を参照してください。

## 提供事業者向けガイドラインの追加取得（2026-12-19）

経済産業省サイトでの直接取得がHTTP 403だったため、e-Govで公開された[第1.1版](https://public-comment.e-gov.go.jp/pcm/download?seqNo=0000256257)と[第2.0版](https://public-comment.e-gov.go.jp/pcm/download?seqNo=0000290006)を別々に保存しました。[取得記録](external-manifest-2026-12-19.json)に取得時刻（UTC）・バイト数・SHA-256があります。以前の取得記録はそのままです。

第2.0版の改定履歴（PDF2）と両版の第2章2.1・図2-1を照合しました。[STD-04](../catalog/standards/STD-04.yaml)から各版の参照箇所を確認できます。公表日だけから本件の契約上の採用版は判断できません。厚生労働省情報セキュリティポリシーは本件に適用する版・範囲の根拠を引き続き確認します。

## 本件の調達記録（2026-12-19）

[厚生労働省の調達審査資料](https://www.mhlw.go.jp/sinsei/chotatu/zuikeisinsa/dl/ippan_kaikei_250403_1.pdf#page=7)から、事業名・契約日・担当部局を[FR-STD-11](../catalog/fragments/FR-STD-11.yaml)に記録しました。外部基準の指定を照会する際に案件を特定する資料です。適用版の候補には数えません。
