# 救急医療情報連携プラットフォームの業務モデル

厚生労働省の[実証実施報告書・仕様書案の公開資料](https://www.mhlw.go.jp/stf/newpage_69814.html)を起点に、仕様カタログと実行できる YDE 業務モデルを作るワークスペースです。
当面の到達点は、仕様・業務モデル・確認結果・未実現事項を相互に追跡できることです。

[作業計画](PLAN.md)に、実施順序、成果物、完了条件、将来の機械生成への受け渡しをまとめています。

## 現在の範囲

- 公開 PDF と掲載ページを保存し、出典とハッシュを記録しています。
- YDE 用の資料台帳と作業項目、およびそれらの一覧を用意しています。
- 要件の全件転記・業務モデル・一致度の集計は、これから実施する計画です。
- 実験データは架空データに限定します。実運用システムの構築・本番接続はこの段階に含めません。

## 配置

| 場所 | 役割 |
|---|---|
| [PLAN.md](PLAN.md) | 計画、判断方針、到達点 |
| [sources/README.md](sources/README.md) | 資料の一覧と取扱い |
| `sources/originals/` | ダウンロードした原資料 |
| `sources/download-manifest.json` | 取得時の URL・時刻・バイト数・SHA-256 の記録 |
| `catalog/sources/` | YDE で編集・参照する資料台帳 |
| `planning/work-packages/` | 作業項目と依存関係・完了条件 |
| `.yde/schemas/`・`.yde/views/` | 台帳の定義と表示 |
| `data/`・`assurance/` | 業務の架空データと対応・検証の台帳の配置先 |

業務モデルの定義は今後 `.yde/schemas/business/` と `.yde/views/business/` に置きます。
このモデルが将来の生成入力となり、仕様カタログや作業管理の定義を業務モデルと混ぜない構成にします。

## 開き方と確認

YDE の「ワークスペースを開く」で、この `labs/emergency-care-platform` フォルダを選びます。
一覧ビューの「資料一覧」「作業計画」から原本と作業項目を確認できます。
作業項目のフォームで、先行作業への参照と完了条件を確認してください。

リポジトリのルートから CLI でも確認できます。

```powershell
$env:GRADLE_USER_HOME = Join-Path $env:USERPROFILE '.gradle'
.\yde.cmd validate labs/emergency-care-platform
.\yde.cmd view labs/emergency-care-platform source-catalog
.\yde.cmd view labs/emergency-care-platform work-plan
```

初期状態の構造・参照の検証が成功しても、業務仕様への適合を意味しません。
業務の適合判定は、計画に沿って仕様と受入シナリオを整備した後に行います。
[初期構成の確認記録](planning/PREPARATION.md)に今回の検証範囲を残しています。
