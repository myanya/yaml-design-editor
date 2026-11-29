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

YDE の資料台帳は `catalog/sources/` にあります。今回は計画作成に必要な概要・主要図表を確認した段階で、全件棚卸しの状態は全資料とも「全件棚卸し前」です。
対象箇所の分割と仕様の抽出は作業計画の資料棚卸しから行います。

PDF のページ番号はファイル先頭を１とし、印刷されたページ番号とは別の属性で記録します。図や表は抽出テキストだけで確定せず、画像を確認します。
資料が改訂された場合は別ファイルとして保存し、同じ URL でもハッシュの違いを記録します。原本を上書きしません。

原本の著作者・権利表記は維持します。カタログは要約と出典参照を基本とし、第三者へ再配布する段階では資料ごとの利用条件を確認します。
