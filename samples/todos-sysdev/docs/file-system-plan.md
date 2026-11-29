# ファイル体系の全体と、いまのファイルをどうするか

状態: **案（オーナーの承認前）**。2026-11-27 に、進め方を「種類ごとに横へ」から「系統ごとに縦へ」に変える提案として書きました。
承認されたら、[移行計画](system-model-plan.md) の「進め方」をこの内容で置き換えます。

構造と進み具合は、[移行の進み具合](design-progress.html) で見られます（目標のファイル体系を段と系統の格子に置き、箱ごとに済んだこと・残っていることを計算して出すページ）。

この文書は 2 つの一覧からなります。

1. **目標のファイル体系**: 移行が終わったときに在るファイル。
2. **いまのファイルの一覧**: いま在るファイルと変換定義のすべてについて、そのまま・変える・作り直す・消す・移すのどれにするかと、どの歩で行うか。

いまの一覧は、変換定義（`.yde/transforms/design/`）と、[ファイル単位の生成グラフ](design-file-graph.html) の箱から機械的に拾いました（変換定義 81 本、人の入力 14 種）。

## 進め方の要点

- 詳細設計は、読む向きが データ → 業務処理 → 画面 の 3 系統に分かれています。この順に、基本設計の項目からソースコードまでを 1 系統ずつ通します。
- 系統を通し終えたら、その系統の古い仕組み（導出・確定・文書・名前の付け替え表）を同じコミットで消します。
- 新しく作る段は、1 つ前の段の項目だけを ID で読みます。読む側のために元の形へ戻す変換（解いた形）は、新しく作りません。
- 変わってはいけないのは `app/` と、アプリの検証テストの結果だけです。途中の設計ファイルは、形が変わっても消えてもかまいません。
- 作業を始める前に、どこをどのように実現するかを説明して、オーナーの確認を取ります。中間ファイル（目標のファイル体系に無いファイル）が出るときは、なぜ要るのかと、いつ消すのかを説明します（オーナーの指示。2026-11-27）。

| 歩 | 系統 | 通す範囲 |
|---|---|---|
| 1 | 状態（試し） | 状態と遷移 → 状態の型 → 状態型（Java の enum） |
| 2 | データ | エンティティ・操作・検索条件・決まり → テーブル・テーブルへの読み書き → 行モデル・Mapper |
| 3 | 業務処理 | エラー・メッセージ → 処理の手順・エラーの扱い → Service・例外 |
| 4 | 画面 | 画面・画面遷移 → 画面の部品と入力・URL と遷移・セッション → Form・Controller と画面 |
| 5 | 補正の足場 | 操作・画面・エンティティ・型を、補正後の業務モデルを通さずに作る |
| 6 | 仕上げ | プログラム設計を別の置き場所へ。人の入力を、段ごとの全体の判断と個別の判断にまとめる |
| 7 | 確認 | 形の違う別の業務モデルで、変換定義を直さずに通るかを確かめる |

### 決まったこと（2026-11-27。オーナーの確認済み）

- 向きと合格条件: 系統ごとに縦へ通す。変わってはいけないのは `app/` とアプリの検証テストだけ。
- 補正前のファイルは持たない（当てた判断は、項目の `decisions` に残す）。
- 詳細設計のファイルの名前と場所は変えない。
- 詳細設計の個別の判断は、`design/detail/inputs/decisions.yaml` の 1 ファイルに書く（歩ごとにファイルを増やさない）。
- 詳細設計では、状態の遷移（どの状態のときに操作できるか）を変えられない。遷移は業務の事実なので、業務モデルを直す。
- 状態の型の ID は、型 `ENM-`・定数 `ENC-`・判定 `ENG-`。
- 歩 2 で、論理削除を「詳細設計の全体の判断から規則で足す」例として実装する（技術検証を兼ねる）。
  状態の遷移と、操作の効果「消す」は変えず、テーブルの列と、テーブルへの読み書き（消すを UPDATE に、読み出しに「削除されていない」の条件）を変える。
  対象は区分かエンティティで指定する。サンプルにエンティティを消す操作が無いので、業務モデルへの追加を伴う。

### 進めて変えたこと（2026-11-28。歩 2-1）

- テーブルのカラムの項目に、次の段（行モデルのプログラム設計）が要る値を運ばせた（`base` 基底の種類・`maxLength` 最大の長さ・`default` 初期値）。
  着手前の説明では「項目の形は変えない」としていたが、行モデルが基本設計を読まないようにするには、カラムが値を持つ必要があった（段をまたぐときは、次の段が要る情報を運ぶ）。
  名称・必須・選択肢は運ばず、テーブル設計書のビューが導出元をたどって読む（いままでどおり）。
- 段の指定（`stage: detail`）を `detail-tables` から外した。段の規則と補正（`.yde/stages`）は使っておらず、外しても生成物は変わらない。

### 進めて変えたこと（2026-11-28。歩 2-2）

- 詳細設計の「テーブルへの読み書き」の ID は、まとまりが `ACC-`、メソッドが `MTH-`。着手前の説明では、まとまりを `MAP-` としていたが、プログラム設計の Mapper の ID が `MAP-` で、同じ ID は使えないため変えた。
- 読む元に、画面の項目（`SCR-`）が加わった。着手前の説明では、読む元を操作・検索条件・決まり・エンティティ・テーブルとしていた。
  ID で 1 件読むメソッド（`findDetail`）と参照の候補（`selectAll`）は、詳細画面があるエンティティにだけ作る決まりで、それを知るには画面の項目（`kind: detail`）を読む必要があった。
  画面を解いた形（`reach`）は読まない。入れ子でないエンティティすべてに作る案も試したが、詳細画面の無い形のエンティティ（テストが足す、マップを持つ見本）で読み出しを作れずに止まったので、やめた。
- エンティティの項目（`ENT-`）に、表題の項目（`title`）を足した。参照の候補と、参照先の名称の読み出しに要るため（次の段が要る情報を、前の段が運ぶ）。
- 基本設計の項目を読む側の形に組む規則を、変換定義の中に持った（`detail-table-access` の `item-entity`・`item-action`、`application-access` の `access-document`）。
  途中のファイルは無いが、同じ趣旨の規則が定義ごとにある。変換定義の規則を定義の間で共有できないためで、YDE 本体の課題として登録した（devtrack UX-384）。
- テーブルと列への補正（`DCOR-`）の `set` は、キーの検査が無い（知らないキーは警告だけで通る）。歩 6 で個別の判断にまとめるときに絞る。
- メソッドの中の `columns`（項目のキーの並び）と `groupBy` の `of`（エンティティ型の名前）は、まだ名前のまま。カラムとテーブルを指す場所（`column`・`table`・`counts`・`via`）は ID にした。

### 歩 2-3 でやったこと（2026-11-28。論理削除の技術検証）

- 業務モデルに、操作「作業項目を削除する」（`delete-todo-task`。並びの番号で 1 件を消す）を足した。
- 詳細設計の方式の指定（`design/detail/inputs/specifications.yaml`。ID は `DSPC-`）を足し、方式 `soft-delete`（論理削除）を作業項目（`ENT-todo-task`）に指定した。
  規則が、テーブルに削除の印のカラムを足し、消すメソッドを「印を立てる」に変え、読む・数える側に「削除されていない」の条件を足す。
  操作の項目・状態の遷移・処理の手順は変わらない。指定を外すと物理削除に戻る（作業用コピーとテストで確認）。
- 分かったこと:
  - 方式の指定を読むのは、テーブルの変換定義だけで足りた。テーブルへの読み書きは、テーブルの項目（削除の印のカラムがあるか）から決められる。同じ段の項目を ID でたどる形が、そのまま効いた。
  - 読む経路は 3 系統あった（Mapper の読み出しと件数、詳細の明細の読み出し、一覧の件数の式）。うち 2 系統は、条件を項目に書けば下流（Mapper のプログラム設計と SQL）が追加の変更なしで通った。明細の読み出しだけ、Mapper のプログラム設計とひな型に、条件を渡す場所を足した。
  - 入れ子のエンティティを並びの番号で消す流れは、基本設計の画面・処理の手順・テーブルへの読み書きの 3 本に、条件の追加が要った（これまでは、エンティティでない明細だけを扱っていた）。
  - `app/` が初めて変わった（操作 1 つと、論理削除）。アプリの検証テストに、論理削除の動き（行は残る・読まれない・番号を使い回さない・完了を妨げない）を足した。
- 残したこと: 論理削除の型を「参照してくる要素」として数える集計と、つなぐテーブルの側の条件は、まだ足していない（このサンプルの対象では出ない）。

### 歩 3 で決まったこと・変えたこと（2026-11-28）

オーナーの確認済み: 進める順（ドメイン → エラーとメッセージ → 処理の手順 → エラーの扱い）、確かめ方（Java か SQL か）は詳細設計の処理の手順だけが持つ、
基本設計の項目への個別の判断は `design/basic/inputs/decisions.yaml` の 1 ファイル、ID は断り `ERR-`・メッセージ `MSG-`・処理 `PRC-`・手順 `STP-`・例外 `EXC-`。

- 3-1 ドメイン定義書とドメイン関連定義書は、ファイルを持たないビュー（ダッシュボード `domain-definition`）にした。
- 3-2 エラーとメッセージを項目の形にした（`basic-errors`・`basic-messages`）。足場の「補正後の業務モデル（3 段目）」を消した。
  - 断りの種類の ID は `ERK-`、個別の判断の ID は `BDEC-`（説明に無かった ID）。
  - 断り（`ERR-`）が出すメッセージ（`MSG-`）を指し、メッセージは文を作る元（遷移・前提・決まり・操作・エンティティ・項目）を指す。メッセージは断りを指さない（見つからない・決まり・二重の確定の文は、複数の断りで共有するため）。
  - エラーの項目から外したもの: 決まりの確かめ方（Java・SQL・対象外。処理の手順が持つ）、HTTP の応答（エラーの扱いが持つ）、入力の検査の一覧（操作の入力 `PRM-` と同じ内容だった）。
  - 入力の検査の文のキーは、Form のプログラム設計（`application-web-forms` の `validationMessages`）が組み立て、メッセージの Java ソースのレポートは、基本設計ではなく、このプログラム設計を読む。
  - `app/` が 1 ファイル変わった（`web-model.json`）。アプリに埋め込むメッセージの一覧に、設計書の説明用の値（種類・出どころ・設計書の ID）まで写っていたので、実行時に使うキーと文だけにした。キーと文と並びは同じで、アプリの検証テストは通る。
- 3-3 処理の手順を ID 付きレコードにした（`detail-processes`。処理 `PRC-`・ステップ `STP-`）。
  - 状態エラーのチェックのステップは、事前条件（`PRE-`）ではなく、エラーケース（`ERR-<操作>.state`）を参照する（操作の事前条件のレコードが無いため）。
  - 操作のレコードの解決ルールを、中間ファイル「操作を解いた形」から `detail-processes` の中へコピーした。中間ファイルは、画面の設計書（歩 4）が読んでいる間は残るので、歩 4 までは同じルールが 2 か所にある。
  - 処理の手順を入力にする変換定義 4 本に、同じ入力アダプタを入れた（ID から名前・テキスト・定数名を解決する）。
  - 処理のレコードに、Service が受け取る入力パラメータの定義（`inputs`）を持たせた。Service の入力のプログラム設計（`application-service-inputs`）は、これを読み、中間ファイル「操作を解いた形」を読まなくなった（次の段が要る情報を、前の段が運ぶ）。
- 3-4 エラーハンドリングを ID 付きレコードにした（`detail-error-handling`。例外 `EXC-`）。
  - 入力は、処理の手順のレコードと、基本設計の画面のレコードだけ。着手前の説明では「エラー・メッセージ・処理の手順を読む」としていたが、エラーとメッセージは、処理の手順のステップがすでに ID で参照しているので、直接は読まない。
  - 操作ごとの例外は、処理の手順のステップから決める（読むステップがあれば対象なし、チェックのステップがあれば業務エラー）。以前は、操作の定義（受け手の有無・事前条件・制約のチェックの有無）から決めていた。結果は同じ。
  - 操作ごとの行から、Service の名前と確認時のチェックの説明文のコピーを外した（処理のレコードを ID で参照する）。並び順は、操作の順からファイル名の順に変わった。
  - 共通の例外ハンドラが使うメッセージキー（`error.notFound.型` のようなパターンを含む）は、文字列のまま（ID 参照にしていない）。
- Service のプログラム設計（`application-service-programs`）が基本設計のエンティティを直接読んでいた箇所（テーブルからエンティティ型の名前を引く 1 か所）を、テーブルのレコードが運ぶ `entity` を読む形にした。

## 1. 目標のファイル体系

「いま」の欄は、そのファイルがいまどうなっているかです。「歩」は、目標の形になる歩です。

### 人が書くもの

| ファイル | 中身 | いま | 歩 |
|---|---|---|---|
| `.yde/schemas/business/`・`.yde/views/business/` | 業務モデル | そのまま | ― |
| `design/basic/inputs/`（全体の判断） | 区分の定義、方式の指定（同時更新の検出など） | `entities/corrections.yaml` の中に、個別の判断と一緒に書いている | 6 |
| `design/basic/inputs/`（個別の判断） | 区分の割当、項目・操作・画面などへの判断（対象の ID と置き換える値） | `entities/`・`operations/`・`screens/` の 4 ファイルに分かれている | 6 |
| `design/detail/inputs/`（全体の判断） | SQL の型対応、Java の型対応、テーマ | 3 ファイル。そのまま | ― |
| `design/detail/inputs/`（個別の判断） | テーブルの台帳、テーブルと列への判断、詳細設計の項目への判断 | テーブルの分はそのまま。ほかは文書への補正・追加（`documents/`）として書いている | 1〜4 |
| `design/program/inputs/settings.yaml` | パッケージ、版、ポートなど | `design/detail/inputs/application/settings.yaml` | 6 |

### 基本設計（抽象システムモデル）: `design/basic/final/`

どれも項目の形で、同じ段の項目を ID で指します。作る元は業務モデルだけです。

| ファイル | 中身 | 数 | いま | 歩 |
|---|---|---|---|---|
| `types.yaml` | 型 | 1 | そのまま | ― |
| `classes.yaml` | 区分 | 1 | そのまま | ― |
| `entities/<エンティティ>.yaml` | エンティティと項目 | 4 | 項目の形。1 ファイル（約 2,800 行）にまとまっているので分ける | 5 |
| `states.yaml` | 状態と遷移 | 1 | そのまま | ― |
| `rules.yaml` | データの決まり | 1 | そのまま | ― |
| `queries.yaml` | 一覧の検索条件 | 1 | そのまま | ― |
| `operations/<操作>.yaml` | 操作 | 14 | 項目の形。補正後の業務モデルを読んで作っている | 5 |
| `screens/<画面>.yaml` | 画面 | 18 | 項目の形。補正後の業務モデルを読んで作っている | 5 |
| `transitions.yaml` | 画面遷移 | 1 | 文書の形（`screens/transitions/todo-dashboard.yaml`） | 4 |
| `errors.yaml` | エラー | 1 | 文書の形 | 3 |
| `messages.yaml` | メッセージ | 1 | 文書の形 | 3 |
| （検査記録） | 確定前の検査の結果 | 2 | `composed/final.yaml`・`composed/documents/input-check.yaml` | ― |

定義書（ビュー。ファイルを持たない）: エンティティ・アクション・画面は済み。画面遷移（歩 4）・エラー・メッセージ・ドメイン（歩 3）を足します。

### 詳細設計（具体システムモデル）: `design/detail/final/`

どれも項目の形にします。作る元は基本設計の項目だけで、業務モデルは読みません。ファイルの名前と置き場所は、いまのものを使い続けます。

| ファイル | 中身 | 作る元（基本設計） | 同じ段で指すもの | 数 | いま | 歩 |
|---|---|---|---|---|---|---|
| `java-types.yaml`・`application-theme.yaml` | 全体の判断の確定値 | ― | ― | 2 | そのまま | ― |
| `tables.yaml` | テーブル | エンティティ、型 | ― | 1 | 済み（変換定義は 1 本。カラムが、次の段の要る値を運ぶ） | 2 |
| `table-access/<エンティティ>.yaml` | テーブルへの読み書き | 操作、検索条件、決まり、エンティティ、画面 | テーブル | 4 | 済み（項目の形。`ACC-`・`MTH-`） | 2 |
| `status/<状態の流れ>.yaml` | 状態の型 | 状態と遷移 | ― | 1 | 文書の形 | 1 |
| `processes/<操作>.yaml` | 処理の手順 | 操作、決まり、エラー | 読み書き、状態の型 | 14 | 文書の形 | 3 |
| `error-handling.yaml` | エラーの扱い | エラー、メッセージ | 処理の手順 | 1 | 文書の形 | 3 |
| `screen-designs/styles.yaml` | 画面のクラスの対応表 | ― | ― | 1 | 文書の形 | 4 |
| `screen-designs/{lists,details,operations}/<画面>.yaml` | 画面の部品と入力 | 画面、メッセージ、エンティティ | クラスの対応表 | 18 | 文書の形。業務モデルも読んでいる | 4 |
| `controllers/<エンティティ>.yaml`・`controllers/dashboards/<一覧>.yaml` | URL と遷移 | 画面遷移、画面 | 処理の手順、部品と入力、セッション、読み書き | 5 | 文書の形。業務モデルも読んでいる | 4 |
| `session.yaml` | セッション | 画面遷移 | ― | 1 | 文書の形 | 4 |
| （検査記録） | 検査の結果 | ― | ― | 2〜3 | `composed/` の下 | 4 |

設計書（ビュー。ファイルを持たない）: テーブルは済み。ほかの 7 種は、項目にした歩で足します。

### プログラム設計: `design/program/final/`

中身は変えません。置き場所を移し、読む元を詳細設計の項目だけにします。

| ファイル | 中身 | 読むもの（詳細設計） | いま | 読む元を直す歩 | 移す歩 |
|---|---|---|---|---|---|
| `application.yaml` | アプリの設定 | ― | `design/detail/final/` | ― | 6 |
| `application-data-model.yaml` | 行モデル | テーブル | 同上。エンティティ定義書も直接読んでいる | 2 | 6 |
| `application-access.yaml` | Mapper | 読み書き、テーブル | 同上 | 2 | 6 |
| `application-runtime-model.yaml` | 状態型と例外 | 状態の型、エラーの扱い | 同上 | 1・3 | 6 |
| `application-service-inputs.yaml`・`-bindings.yaml`・`-programs.yaml` | Service | 処理の手順、読み書き | 同上。操作とエンティティ定義書も直接読んでいる | 3 | 6 |
| `application-web-forms.yaml` | Form | 画面の部品と入力 | 同上。メッセージ定義書も直接読んでいる | 4 | 6 |
| `application-web-bindings.yaml`・`application-web.yaml` | Controller と画面 | URL と遷移、部品と入力、セッション | 同上。基本設計の画面・画面遷移・メッセージも直接読んでいる | 4 | 6 |
| `application-output-plan.yaml` | 出力計画 | ― | 同上 | ― | 6 |
| （検査記録） | 入力と受け渡しの検査 | ― | `design/detail/composed/application/` | ― | 6 |

### ソースコード: `app/`

約 130 ファイル。プログラム設計からレポートで作ります（DDL と CSS は詳細設計から直接）。**最初から最後まで変わりません。** これが合格条件です。

## 2. いまのファイルをどうするか

### 集計

| どうする | 変換定義 | 行数 | 意味 |
|---|---|---|---|
| そのまま | 8 本 | 526 | 手を付けない |
| 変える | 19 本 | 16,769 | 残す。読む元や分け方を変える |
| 作り直す | 14 本 | 10,098 | 項目を読んで項目を作る変換定義に書き直す（古いものは消す） |
| 消す | 37 本 | 17,869 | 無くす（確定の変換定義・足場・付け替え表） |
| 移す | 3 本 | 277 | プログラム設計の置き場所へ移すだけ |
| 計 | 81 本 | 45,539 | |

歩ごとの、消す・作り直す変換定義:

| 歩 | 本数 | 行数 |
|---|---|---|
| 1 状態 | 2 本 | 801 |
| 2 データ | 3 本 | 4,282 |
| 3 業務処理 | 13 本 | 8,019 |
| 4 画面 | 22 本 | 12,251 |
| 5 補正の足場 | 11 本 | 2,614 |

### 歩 4 で決まったこと・変えたこと（2026-11-28〜）

オーナーの確認済み: 進める順（4-1 画面遷移 → 4-2 画面のクラスの対応表・画面の部品と入力・Form → 4-3 URL と遷移・セッション・Controller と画面 → 4-4 片付け）、
画面の Form は処理のレコード（`PRC-` の `inputs`）を ID で参照して読む、文書への追加で足している CSS クラスは `design/detail/inputs/appearance/classes.yaml` へ移す、
セッション属性を置く・読むハンドラは、属性のレコードに持たせずハンドラ側の参照からビューで出す、
ID は 画面遷移 `NAV-`・クラス `CSS-`・テンプレート 1 枚 `PAGE-`・Form `FRM-`・Controller `CTL-`・ハンドラ `HDL-`・セッション属性 `SES-`。

- 4-1 画面遷移を ID 付きレコードにした（`basic-transitions`。出力は `design/basic/final/transitions.yaml`）。
  - 入力は、基本設計の画面のレコード（`SCR-`）だけ。業務モデル・中間ファイル（操作を解いた形・画面を解いた形）を読まない。
  - 遷移 1 件を 1 レコード（`NAV-`）にし、遷移元と遷移先の画面（`SCR-`）・きっかけの部品（区画 `SEC-`・ボタン `BTN-`・項目 `FLD-`）・完了通知のメッセージ（`MSG-`）を ID で参照する。
    画面の一覧（ID・種類・名称・URL）のコピーは持たない（画面のレコードと同じ内容だった）。
  - ファイルは、ダッシュボードごと（`screens/transitions/<ダッシュボード>.yaml`）ではなく、1 ファイルにした。どのダッシュボードからの遷移かは、遷移元の画面で分かる。
  - 入力画面と確認画面のレコード（`SCR-<操作>.input`・`.confirm`）に名称（`label`）を持たせた（説明に無かった変更。画面遷移定義書のビューが、遷移元と遷移先の名称を参照先から取得するため）。
  - 画面遷移定義書はビュー 2 本（`transition-definition`＝遷移先の画面が決まっている遷移、`transition-definition-returns`＝確定して起点の画面へ戻る遷移）。
    任意の参照（`to`・`notice`）が空の行をビューが表示できないので、行の種類で分けた。
  - 基本設計の文書への補正・追加の入力（`design/basic/inputs/documents/` の 2 ファイル）を、4-4 を待たずに消した。基本設計に残っていた文書の種類は画面遷移だけだったため。
  - `app/` が 1 ファイル変わった（`web-model.json`）。アプリに埋め込む `transitions` に、画面遷移定義書が丸ごと（設計書の ID・生成元の変換定義のパスを含めて）入っていたので、
    実行時に使う値（起点の画面と、遷移先にできる画面の ID と URL）だけにした。値は変更前と同じで、アプリの検証テストは通る。
    Web のプログラム設計（`application-web`）は、この値を基本設計の画面のレコードから取得する（4-3 で Controller のレコードから読む形に替える）。

- 4-2a 画面のクラスの対応表を ID 付きレコードにした（`detail-screen-styles`。出力は `design/detail/final/screen-designs/styles.yaml`）。
  - CSS クラス 1 つを 1 レコード（`CSS-クラス名`）にした。画面の部品のクラス（30 個）は変換定義が持ち、業務モデルは読まない（以前は読み込むだけで使っていなかった）。
  - 文書への追加で足していたクラス（`SADD-cyberpunk-components` の 18 個）は、`design/detail/inputs/appearance/classes.yaml`（指定の ID は `DCSS-`。説明に無かった ID）へ移した。
    足したクラスのレコードは、指定の ID を `addedBy` に持つ。同じクラスの二重の追加は、生成が止まる。
  - オーバーライド（`design/detail/inputs/decisions.yaml`）に、クラス（`CSS-`）の CSS の宣言（`applies`）を足した。
  - ビューは `screen-style-definition`。ダッシュボード「画面デザイン」（`appearance-definition`）の「部品のクラス」は、このビューを表示する。
  - クラスと宣言と並びは変更前と同じで、`app/`（`theme.css`）は変わらない。

- 4-2b 画面の部品と入力のうち、一覧画面を ID 付きレコードにした（`detail-pages-lists`。出力は `design/detail/final/screen-designs/lists/<画面>.yaml`）。
  - テンプレート 1 枚を 1 レコード（`PAGE-画面`）にし、画面のレコード（`SCR-`）を `source` で参照する。1 ファイルの形は、画面のレコードと同じ（`id`・`source`・`kind`・`label`）に、`template` と部品の木（`page`）。
  - 入力は、基本設計のレコード（画面・一覧の検索条件・エンティティと項目・型・操作・状態と遷移・メッセージ）と、同じ詳細設計のテーブルへの読み書きのレコードだけ。
    業務モデル（ダッシュボード・ビュー）・中間ファイル（操作を解いた形・画面を解いた形）・URL と Mapper の名前のマッピングテーブル・メッセージ定義の丸ごとの読み込みをやめた。
  - 部品の木の中で、ほかのレコードを指す値は ID にした: 操作（`ACT-`）・Mapper のメソッド（`MTH-`）・エンティティ（`ENT-`）・画面（`SCR-`）・0 件のときのメッセージ（`MSG-`）。
    表示に使う値（ラベル・リクエストの URL・ボタンを出す状態・書式・区分値のラベル）と、行モデルのプロパティへのパス（`item`）は、値のまま持つ（次の段が要る情報は、この段が運ぶ）。
  - 基準日の入力を出すかどうかは、区画の読み出しのメソッド（`MTH-`）が基準日（`today`）を引数に取るかで決める（以前は、業務モデルのダッシュボードの `usesToday`）。
  - 読む側（Web のプログラム設計 `application-web`）には、ID を名前に解決して画面の形（`id`・`template`・`page`）に戻す入力アダプタを入れた。本体のルールは変えていない。
    一覧画面の画面遷移設計の導出（`dashboard-flows-derived`）は、絞り込みの入力のキーと名称だけを読むので、レコードを直接読む。
  - 画面設計書のビューは `page-definition`（テンプレートの一覧）と `page-definition-parts`（部品の木）。
  - 新しいレコードの ID を名前に解決し直すと、変更前の画面設計書（一覧画面）とキーの順序まで一致する。`application-web.yaml`・Controller・`app/` は変わらない。

- 4-2c 画面の部品と入力のうち、詳細画面を ID 付きレコードにした（`detail-pages-details`。出力は `design/detail/final/screen-designs/details/<画面>.yaml`）。
  - 形は一覧画面と同じ（`id: PAGE-画面`・`source: SCR-`・`kind: detail`・`label`・`template`・`page`）で、読み出しのメソッド（`read: MTH-<型>.findDetail`）を足した。
  - 入力は、基本設計のレコード（画面・エンティティと項目・操作・状態と遷移）と、同じ詳細設計のテーブルへの読み書きのレコードだけ。
    業務モデル（エンティティの項目の並び）・中間ファイル（操作を解いた形・画面を解いた形）・URL と Mapper の名前のマッピングテーブル・メッセージ定義を読まない。
    値の項目・表・ボタンの並びは、画面のレコード（`items`・`tables`・`buttons`）の並び。作るファイルは、画面のレコードのうち `kind: detail` のもの（以前は、たどれないエンティティの分も導出だけ作っていた）。
  - 部品の木の中で、ほかのレコードを指す値は ID にした: 操作（`ACT-`）・エンティティ（facts の `of`。`ENT-`）・画面（`link.to`・`from`。`SCR-`）。
    表の `of`（行モデルのプロパティ）・行の番号の `row.param`・`item` は、値のまま。
  - 読む側（`application-web`）は、4-2b の入力アダプタを詳細画面にも使う（`read` を Mapper 名.メソッド名に、`of` の `ENT-` を名前に戻す処理を足した）。
  - 新しいレコードの ID を名前に解決し直すと、変更前の画面設計書（詳細画面）3 本とキーの順序まで一致する。`application-web.yaml`・Controller・`app/` は変わらない。
  - 変更前の導出にあった食い違いを 2 つ見つけた。変更前と同じ出力にするため、新しい変換定義にも同じ決まりを残し、devtrack に登録した。
    入れ子の要素の表に、行を番号で指す操作のボタンが出ない（作業項目の削除。UX-385）。表の列の名称が、画面の同じキーの項目の名称で置き換わる（作業項目の「作業」が「タイトル」になる。UX-386）。
  - 2026-11-29 に、オーナーの確認を得て 2 件とも直した（UX-385・UX-386）。入れ子のエンティティの表に、行を番号で指定する操作の行ボタンを出し、表の列の名称は列の項目（`FLD-`）の名称にした。
    あわせて、行ボタンの URL の ID（画面の対象の ID にする）と、確認画面の「対象の行」の項目（入れ子のエンティティの項目を出す）も直した。`app/` は `WebPage.java` と `web-model.json` が変わった。

- 4-2d 画面の部品と入力のうち、操作の画面（Form を含む）を ID 付きレコードにした（`detail-pages-operations`。出力は `design/detail/final/screen-designs/operations/<操作>.yaml`）。
  - 形は画面のレコード（`SCR-`）と同じ構造: `id: PAGE-操作`・`source: SCR-`・`kind: operation`・`label`・`process: PRC-`・`form`（`id: FRM-操作`）・`input`（`id: PAGE-操作.input`・`screen: SCR-操作.input`）・`confirm`。
    入力画面は、人が入力する項目がある操作だけが持つ。Form の項目は、操作の入力パラメータを参照する（`param: PRM-`）。
  - 入力は、基本設計のレコード（画面・操作・エンティティと項目・状態と遷移）と、同じ詳細設計のレコード（処理の手順・テーブルへの読み書き・Java の型対応の確定値）だけ。
    業務モデル・中間ファイル（操作を解いた形・画面を解いた形）・URL と Mapper の名前のマッピングテーブル・メッセージ定義を読まない。
  - 読み分け: Form の入力パラメータの定義（型・必須・長さ・書式・参照先など、解決済みの値）は、処理の手順のレコード（`PRC-` の `inputs`）から読む。
    画面の構成（入力する項目・画面が持ち回す項目・リクエストの URL）は画面のレコード（`SCR-`）、受け手・番号で指す行・変わった項目だけを送るか・状態の遷移は操作のレコード（`ACT-`）から読む。
    操作のレコードの `inputs` は読まない。リクエストの URL は、規則で組み立ててからマッピングテーブルで置き換えるのをやめ、画面のレコードの値をそのまま使う。
  - 部品の木の中で、ほかのレコードを指す値は ID にした: エンティティ（facts の `of`・選択肢と名前の `entity`。`ENT-`）・Mapper のメソッド（選択肢の `read`。`MTH-`）・Form（フォームの `object`。`FRM-`）。
    Form と行モデルのプロパティへのパス（`item`・`hidden`・`row`）と、表示に使う値は、値のまま。
  - オーバーライド（`design/detail/inputs/decisions.yaml`）に、Form（`FRM-`）のクラス名（`class`）を足した。Form のプログラム設計・Controller の設計・Web のプログラム設計まで届く。
    - Controller の設計（`screen-flows-derived`）は、Form のクラス名を規則で組み立てるのをやめ、Form のレコードを ID で引く。
    - Form のプログラム設計（`application-web-forms`）は、バリデーションメッセージのキーの Form 名を「操作の名前 + Form」で組み立てるのをやめ、Form のレコードのクラス名から組み立てる
      （説明に無かった変更。クラス名を変えるとキーが合わず、生成が止まったため）。
  - 読む側は入力アダプタで切り替えた: `application-web`（4-2b の `page-record-*` に、操作のレコードの入力画面・確認画面を 1 枚ずつ取り出す `page-record-template` と、`FRM-` をクラス名に戻す処理を足した）、
    `application-web-forms`（`form-record`）。`application-form-gate`（Java の型が決まらない Form を止める検査）は、導出した文書ではなく Form のレコードを読み、Form のプログラム設計の前に置いた。
  - `system-final`（文書の確定前検査）: 操作の画面の文書に対する検査（導出と確定で ID と Form のクラス名が変わっていないこと）は、文書が無くなったので外した。
    Controller の文書の `form` が Form のクラス名と一致する検査（`check-form`）は、Form のレコードを ID で引いて残した。
  - 下流のプログラム設計の差は、生成元の ID だけ（`application-web-forms` の `source` と `application-web-bindings` の `formSource` が `DOC-screen-designs-operations.<操作>` から `FRM-<操作>` に）。
    新しいレコードの ID を名前に解決し直すと、変更前の画面設計書（操作の画面）15 本とキーの順序まで一致する。`application-web.yaml`・Controller・`app/` は変わらない。
  - 画面設計書のビューに、Form の一覧（`page-definition-forms`）を足した。横断ビュー `screen-design-related` は、画面のレコード経由で操作の画面のレコードを引き、`form`・`input`・`confirm` を表示する。

作り直す 14 本（約 10,000 行）の置き換えとして、新しく書く変換定義は 13 本です（下の「新しく書く変換定義」）。移行が終わると、変換定義は 81 本から 43 本前後になります。

### 人の入力（16 種）

| いまのファイル | 作る変換定義（行数） | どうする | 歩 | 行き先・理由 |
|---|---|---|---|---|
| `design/basic/inputs/documents/additions.yaml` | （人が書く） | 消す | 4 画面 | 基本設計の文書への追加。文書の形が無くなるので、項目への判断に置き換わる |
| `design/basic/inputs/documents/corrections.yaml` | （人が書く） | 消す | 4 画面 | 基本設計の文書への補正。同上 |
| `design/basic/inputs/operations/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | 操作への個別の判断。歩 6 で「個別の判断」にまとめる |
| `design/basic/inputs/screens/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | 画面への個別の判断。同上 |
| `design/detail/inputs/appearance/theme.yaml` | （人が書く） | そのまま | ― | テーマ（詳細設計の全体の判断） |
| `design/detail/inputs/application/java-types.yaml` | （人が書く） | そのまま | ― | Java の型対応（詳細設計の全体の判断） |
| `design/detail/inputs/application/settings.yaml` | （人が書く） | 移す | 6 仕上げ | プログラム設計の全体の判断へ移す |
| `design/detail/inputs/documents/additions.yaml` | （人が書く） | 消す | 4 画面 | 詳細設計の文書への追加。項目への判断に置き換わる |
| `design/detail/inputs/documents/corrections.yaml` | （人が書く） | 消す | 4 画面 | 詳細設計の文書への補正。同上 |
| `design/basic/inputs/entities/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | 区分の定義と方式の指定（全体の判断）と、区分の割当と補正（個別の判断）が同居している。歩 6 で分ける |
| `design/basic/inputs/entities/additions.yaml` | （人が書く） | 変える | 6 仕上げ | エンティティへの追加（個別の判断） |
| `design/detail/inputs/tables/corrections.yaml` | （人が書く） | そのまま | ― | テーブルと列への個別の判断 |
| `design/detail/inputs/tables/ledger.yaml` | （人が書く） | そのまま | ― | テーブルの台帳（詳細設計の個別の判断） |
| `design/detail/inputs/tables/sql-types.yaml` | （人が書く） | そのまま | ― | SQL の型対応（詳細設計の全体の判断） |
| `design/detail/inputs/specifications.yaml` | （人が書く） | そのまま | ― | 詳細設計の方式の指定（全体の判断。歩 2-3 で足した。論理削除） |
| `design/basic/inputs/decisions.yaml` | （人が書く） | そのまま | ― | 基本設計の項目への個別の判断（歩 3-2 で足した。いまはメッセージの文。歩 6 で、操作と画面への判断もここへ移す） |

### 基本設計の生成物と変換定義（35 本）

「どうする」は、そのファイルを作る変換定義の扱いです。行数は変換定義の行数です。

| いまのファイル | 作る変換定義（行数） | どうする | 歩 | 行き先・理由 |
|---|---|---|---|---|
| `basic/final/classes.yaml` | `basic-classes`（12） | そのまま | ― | 区分の確定値 |
| `basic/final/types.yaml` | `basic-types`（12） | そのまま | ― | 型（項目の形） |
| `basic/final/queries.yaml` | `basic-queries`（151） | そのまま | ― | 一覧の検索条件（項目の形） |
| `basic/final/rules.yaml` | `basic-rules`（68） | そのまま | ― | データの決まり（項目の形） |
| `basic/final/states.yaml` | `basic-states`（170） | そのまま | ― | 状態と遷移（項目の形） |
| `basic/derived/documents/errors/errors.yaml` | `errors-derived`（469） | 作り直す | 3 業務処理 | 補正前のファイルは無くなる。エラーを項目の形で作る変換定義 1 本にする（操作・状態・決まりの項目を読む） |
| `basic/derived/documents/messages/messages.yaml` | `messages-derived`（682） | 作り直す | 3 業務処理 | 補正前のファイルは無くなる。メッセージを項目の形で作る変換定義 1 本にする（操作・画面・決まり・エラーの項目を読む） |
| `basic/derived/documents/domains/*.yaml（4）` | `domains-derived`（481） | 消す | 3 業務処理 | ドメイン定義書は、項目を読むビューだけにする |
| `basic/final/domains/*.yaml（3）` | `domains`（640） | 消す | 3 業務処理 | 同上 |
| `basic/composed/documents/system-screen-input-model.yaml` | `system-screen-input-model`（245） | 消す | 3 業務処理 | 補正後の業務モデル（3 段目）。メッセージを項目にしたら消す |
| `basic/derived/documents/domain-relations/domain-relations.yaml` | `domain-relations-derived`（206） | 消す | 3 業務処理 | ドメイン関連定義書も、ビューだけにする |
| `basic/final/domain-relations.yaml` | `domain-relations`（634） | 消す | 3 業務処理 | 同上 |
| `basic/final/errors.yaml` | `errors`（634） | 消す | 3 業務処理 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `basic/final/messages.yaml` | `messages`（634） | 消す | 3 業務処理 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `basic/derived/documents/screen-transitions/*.yaml（1）` | `screen-transitions-derived`（592） | 作り直す | 4 画面 | 補正前のファイルは無くなる。画面遷移を項目の形で作る変換定義 1 本にする（画面の項目だけを読む） |
| `basic/composed/operations-resolved.yaml` | `basic-operations-resolved`（801） | 消す | 4 画面 | 操作を解いた形（足場）。読む側が項目を直接読むようになったら消す |
| `basic/composed/screens-resolved.yaml` | `basic-screens-resolved`（1,156） | 消す | 4 画面 | 画面を解いた形（足場） |
| `basic/composed/documents/system-screen-bindings.yaml` | `system-screen-bindings`（106） | 消す | 4 画面 | URL の付け替え表。読む側が画面の項目の URL を直接読む |
| `basic/final/screens/transitions/*.yaml（1）` | `screen-transitions`（640） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `basic/composed/final.yaml` | `basic-final`（728） | 変える | 5 補正の足場 | 検査記録として残す。業務モデルと判断を直接読んで、型・エンティティ・区分を確定する形にする |
| `basic/final/entities.yaml` | `basic-entities`（13） | 変える | 5 補正の足場 | 中身は同じ。エンティティごとのファイルに分ける（entities/<エンティティ>.yaml） |
| `basic/final/operations/*.yaml（14）` | `basic-operations`（1,075） | 変える | 5 補正の足場 | 項目はそのまま。読む元を、補正後の業務モデルから、業務モデルと確定した型・項目に替える |
| `basic/final/screens/*.yaml（18）` | `basic-screens`（1,354） | 変える | 5 補正の足場 | 項目はそのまま。読む元を、補正後の業務モデルから業務モデルに替える |
| `basic/derived/model.yaml` | `basic-derived`（12） | 消す | 5 補正の足場 | 補正の足場（業務モデルを写したもの） |
| `basic/derived/targets.yaml` | `basic-targets`（166） | 消す | 5 補正の足場 | 補正の足場 |
| `basic/composed/descriptions.yaml` | `basic-descriptions`（71） | 消す | 5 補正の足場 | 補正の足場 |
| `basic/composed/type-changes.yaml` | `basic-type-changes`（62） | 消す | 5 補正の足場 | 補正の足場 |
| `basic/composed/type-model.yaml` | `basic-type-model`（183） | 消す | 5 補正の足場 | 補正の足場（補正後の業務モデルの手前） |
| `basic/composed/field-uses.yaml` | `basic-field-uses`（57） | 消す | 5 補正の足場 | 補正の足場 |
| `basic/composed/field-changes.yaml` | `basic-field-changes`（55） | 消す | 5 補正の足場 | 補正の足場 |
| `basic/composed/field-model.yaml` | `basic-field-model`（188） | 消す | 5 補正の足場 | 補正後の業務モデル（1 段目） |
| `basic/composed/entity-candidates.yaml` | `basic-entity-candidates`（1,080） | 消す | 5 補正の足場 | エンティティと項目を、業務モデルと判断から直接作る形にまとめる |
| `basic/composed/type-candidates.yaml` | `basic-type-candidates`（624） | 消す | 5 補正の足場 | 型を、業務モデルと判断から直接作る形にまとめる |
| `basic/composed/documents/model.yaml` | `system-model`（116） | 消す | 5 補正の足場 | 補正後の業務モデル（2 段目）。操作と画面の項目が読まなくなったら消す |
| `basic/composed/documents/input-check.yaml` | `basic-document-input-gate`（56） | 変える | 6 仕上げ | 判断の入力の検査。入力を全体・個別にまとめ直すときに合わせる |

### 詳細設計の生成物と変換定義（29 本）

「どうする」は、そのファイルを作る変換定義の扱いです。行数は変換定義の行数です。

| いまのファイル | 作る変換定義（行数） | どうする | 歩 | 行き先・理由 |
|---|---|---|---|---|
| `detail/derived/documents/status-rules/*.yaml（1）` | `status-rules-derived`（161） | 作り直す | 1 状態 | 補正前のファイルは無くなる。状態の型を項目の形で作る変換定義 1 本にする |
| `detail/final/status/*.yaml（1）` | `status-rules`（640） | 消す | 1 状態 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/final/tables.yaml` | `detail-tables`（285） | 変える | 2 データ | 項目はそのまま。導出と確定の 2 本を 1 本にする |
| `detail/derived/documents/table-access/*.yaml（4）` | `table-access-derived`（1,769） | 作り直す | 2 データ | 補正前のファイルは無くなる。テーブルへの読み書きを項目の形で作る変換定義 1 本にする（操作・検索条件・決まり・エンティティ・テーブルの項目だけを読む） |
| `detail/derived/tables.yaml` | `detail-tables-derived`（1,873） | 消す | 2 データ | テーブルの項目を作る変換定義 1 本にまとめる（判断は直接当てて、項目に記録を残す） |
| `detail/final/table-access/*.yaml（4）` | `table-access`（640） | 消す | 2 データ | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/derived/documents/processes/*.yaml（14）` | `processes-derived`（1,621） | 作り直す | 3 業務処理 | 補正前のファイルは無くなる。処理の手順を項目の形で作る変換定義 1 本にする |
| `detail/derived/documents/error-handling/error-handling.yaml` | `error-handling-derived`（499） | 作り直す | 3 業務処理 | 補正前のファイルは無くなる。エラーの扱いを項目の形で作る変換定義 1 本にする |
| `detail/final/processes/*.yaml（14）` | `processes`（640） | 消す | 3 業務処理 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/final/error-handling.yaml` | `error-handling`（634） | 消す | 3 業務処理 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/composed/review.yaml` | `system-final`（1,441） | 変える | 4 画面 | 全設計書の確定前検査。文書の形が無くなるので、項目の検査記録に作り直す（歩 1〜3 では、消した種類の分だけ削る） |
| `detail/derived/documents/screen-styles/screen-styles.yaml` | `screen-styles-derived`（117） | 作り直す | 4 画面 | 補正前のファイルは無くなる。画面のクラスの対応表を項目の形で作る変換定義 1 本にする |
| `detail/derived/documents/session-session-design.yaml` | `session-design-derived`（186） | 作り直す | 4 画面 | 補正前のファイルは無くなる。セッションを項目の形で作る変換定義 1 本にする |
| `detail/derived/documents/screen-designs-details/*.yaml（4）` | `screen-designs-details-derived`（987） | 作り直す | 4 画面 | 補正前のファイルは無くなる。画面の部品と入力（詳細）を項目の形で作る。画面とエンティティの項目だけを読む |
| `detail/derived/documents/screen-designs-lists/*.yaml（1）` | `screen-designs-lists-derived`（897） | 作り直す | 4 画面 | 補正前のファイルは無くなる。画面の部品と入力（一覧）を項目の形で作る。画面と検索条件の項目だけを読む |
| `detail/derived/documents/screen-designs-operations/*.yaml（14）` | `screen-designs-operations-derived`（1,120） | 作り直す | 4 画面 | 補正前のファイルは無くなる。画面の部品と入力（操作）を項目の形で作る。画面と操作の項目だけを読む |
| `detail/derived/documents/dashboard-flows/*.yaml（1）` | `dashboard-flows-derived`（394） | 作り直す | 4 画面 | 補正前のファイルは無くなる。URL と遷移（一覧画面）。上と同じ変換定義にまとめる |
| `detail/derived/documents/screen-flows/*.yaml（4）` | `screen-flows-derived`（604） | 作り直す | 4 画面 | 補正前のファイルは無くなる。URL と遷移を項目の形で作る変換定義 1 本にする |
| `detail/final/screen-designs/styles.yaml` | `screen-styles`（634） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/final/session.yaml` | `session-design`（634） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/composed/documents/system-access-bindings.yaml` | `system-access-bindings`（75） | 消す | 4 画面 | Mapper の呼び名の付け替え表。最後の読み手（画面の系統）が項目を読むようになったら消す |
| `detail/composed/documents/system-session-bindings.yaml` | `system-session-bindings`（37） | 消す | 4 画面 | セッションのキーの付け替え表 |
| `detail/final/screen-designs/details/*.yaml（3）` | `screen-designs-details`（640） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/final/screen-designs/lists/*.yaml（1）` | `screen-designs-lists`（640） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/final/screen-designs/operations/*.yaml（14）` | `screen-designs-operations`（641） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/composed/documents/system-process-bindings.yaml` | `system-process-bindings`（70） | 消す | 4 画面 | Service の呼び名の付け替え表 |
| `detail/final/controllers/dashboards/*.yaml（1）` | `dashboard-flows`（640） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/final/controllers/*.yaml（4）` | `screen-flows`（640） | 消す | 4 画面 | ファイルは同じ場所に、項目の形で残る。この変換定義（確定）は消し、判断は項目へ直接当てる |
| `detail/composed/documents/input-check.yaml` | `detail-document-input-gate`（42） | 変える | 6 仕上げ | 判断の入力の検査。入力をまとめ直すときに合わせる |

### プログラム設計と、詳細設計の全体の判断の確定値（17 本）

「どうする」は、そのファイルを作る変換定義の扱いです。行数は変換定義の行数です。

| いまのファイル | 作る変換定義（行数） | どうする | 歩 | 行き先・理由 |
|---|---|---|---|---|
| `detail/final/java-types.yaml` | `application-java-types`（61） | そのまま | ― | Java の型対応の確定値（詳細設計の全体の判断） |
| `detail/composed/appearance/input-check.yaml` | `application-theme-input-gate`（35） | そのまま | ― | テーマの入力の検査 |
| `detail/final/application-theme.yaml` | `application-theme`（17） | そのまま | ― | テーマの確定値（詳細設計の全体の判断） |
| `detail/final/application-runtime-model.yaml` | `application-runtime-model`（216） | 変える | 1 状態 | 読む元を、状態の型の項目（歩 1）とエラーの扱いの項目（歩 3）にする。歩 6 で移す |
| `detail/final/application-data-model.yaml` | `application-data-model`（193） | 変える | 2 データ | 読む元をテーブルの項目だけにする（エンティティ定義書を直接読まない）。歩 6 でプログラム設計へ移す |
| `detail/final/application-access.yaml` | `application-access`（2,310） | 変える | 2 データ | 読む元を、テーブルへの読み書きの項目にする。歩 6 で移す |
| `detail/composed/application/process-contract.yaml` | `application-process-gate`（153） | 変える | 3 業務処理 | 読む元を項目にする。歩 6 で移す |
| `detail/final/application-service-inputs.yaml` | `application-service-inputs`（486） | 変える | 3 業務処理 | 読む元を、処理の手順の項目だけにする（操作を直接読まない）。歩 6 で移す |
| `detail/final/application-service-bindings.yaml` | `application-service-bindings`（1,063） | 変える | 3 業務処理 | 読む元を、処理の手順とテーブルへの読み書きの項目にする。歩 6 で移す |
| `detail/final/application-service-programs.yaml` | `application-service-programs`（4,594） | 変える | 3 業務処理 | 同上（エンティティ定義書を直接読まない）。歩 6 で移す |
| `detail/composed/application/form-check.yaml` | `application-form-gate`（32） | 変える | 4 画面 | 読む元を項目にする。歩 6 で移す |
| `detail/final/application-web-forms.yaml` | `application-web-forms`（538） | 変える | 4 画面 | 読む元を、画面の部品と入力の項目だけにする（メッセージ定義書を直接読まない）。歩 6 で移す |
| `detail/final/application-web-bindings.yaml` | `application-web-bindings`（1,231） | 変える | 4 画面 | 読む元を項目にする。歩 6 で移す |
| `detail/final/application-web.yaml` | `application-web`（959） | 変える | 4 画面 | 読む元を詳細設計の項目だけにする（基本設計の画面・画面遷移・メッセージを直接読まない）。歩 6 で移す |
| `detail/composed/application/input-check.yaml` | `application-input-gate`（35） | 移す | 6 仕上げ | プログラム設計へ移す |
| `detail/final/application.yaml` | `application-configuration`（17） | 移す | 6 仕上げ | プログラム設計へ移す |
| `detail/final/application-output-plan.yaml` | `application-output-plan`（225） | 移す | 6 仕上げ | プログラム設計へ移す |

### 新しく書く変換定義（13 本）

| 歩 | 変換定義 | 作るもの | 読むもの | 置き換えるもの |
|---|---|---|---|---|
| 1 | 状態の型 | `detail/final/status/` | 状態と遷移 | `status-rules-derived`・`status-rules` |
| 2 | テーブルへの読み書き | `detail/final/table-access/` | 操作、検索条件、決まり、エンティティ、画面、テーブル | `table-access-derived`・`table-access` |
| 3 | エラー | `basic/final/errors.yaml` | 操作、状態、決まり | `errors-derived`・`errors` |
| 3 | メッセージ | `basic/final/messages.yaml` | 操作、画面、決まり、エラー | `messages-derived`・`messages`・`system-screen-input-model` |
| 3 | 処理の手順 | `detail/final/processes/` | 操作、決まり、エラー、読み書き、状態の型 | `processes-derived`・`processes` |
| 3 | エラーの扱い | `detail/final/error-handling.yaml` | エラー、メッセージ、処理の手順 | `error-handling-derived`・`error-handling` |
| 4 | 画面遷移 | `basic/final/transitions.yaml` | 画面 | `screen-transitions-derived`・`screen-transitions` |
| 4 | 画面のクラスの対応表 | `detail/final/screen-designs/styles.yaml` | （詳細設計の判断） | `screen-styles-derived`・`screen-styles` |
| 4 | 画面の部品と入力（一覧・詳細・操作の 3 本） | `detail/final/screen-designs/` | 画面、検索条件、エンティティ、操作、メッセージ | `screen-designs-*-derived`・`screen-designs-*` の 6 本 |
| 4 | URL と遷移 | `detail/final/controllers/` | 画面遷移、画面、処理の手順、セッション | `screen-flows-*`・`dashboard-flows-*` の 4 本 |
| 4 | セッション | `detail/final/session.yaml` | 画面遷移 | `session-design-derived`・`session-design` |

テーブル（歩 2）は、2 本（導出・確定）を 1 本にまとめました（2026-11-28）。エンティティ・型（歩 5）は、いまの確定の変換定義（`basic-final`）を、業務モデルと判断を直接読む形に直します。

## 3. スキーマ・ビュー・レポート

スキーマとビューは、生成物に付いています。生成物を消す・作り直すときに、同じコミットで合わせます。

| 種類 | いま | 扱い |
|---|---|---|
| 設計のスキーマ（`.yde/schemas/design/`） | 89 | 消す生成物のスキーマ（文書の形・足場・付け替え表）を消し、項目にした種類に 1 つずつ足す。突き合わせできた範囲で、消す生成物に付くものが 34 |
| 生成入力のビュー（`.yde/views/design/*/input/`） | 113 | 生成物を読むためのビュー。消す生成物の分を消し、項目の種類ごとに 1 つにする。消す生成物に付くものが 41 以上 |
| レビュー用のビュー（`.yde/views/design/*/review/`） | 69 | 文書を選んで見るダッシュボード（`design-review-*`）は、文書の形が無くなる歩で消す。定義書・設計書のビューを、項目の種類ごとに足す |
| レポート（`.yde/reports/`） | 84 | ソースコードのひな形と出力定義。そのまま（読む元のプログラム設計の形は変えない） |

## 4. 終わったときに無くなるもの

- **足場**: 補正を当てる途中経過と補正後の業務モデル（12 種）、解いた形（2 種）、名前の付け替え表（4 種）、画面の入力を重ねたモデル（1 種）。
- **確定の変換定義**: 文書ごとに 1 本ずつある、ほぼ同文の 16 本（約 10,000 行）。判断は項目へ直接当てます。
- **文書の形のファイル**: 基本設計の 5 種と、詳細設計の 11 種。
- **文書への補正・追加の入力**: `design/*/inputs/documents/` の 4 ファイル。項目への判断に置き換わります。

## 5. 決めていただきたい点

1. **向きと合格条件。** 系統ごとに縦へ通し、通すたびに古い仕組みを消す。変わってはいけないのは `app/` とアプリの検証テストだけにする。
2. **補正前のファイルを持たない。** 理想のファイル体系には「補正前（比較用）」の箱がありますが、操作と画面では、補正前のファイルを作らず、当てた判断を項目（`decisions`）に残す形にしました。ほかの種類もこれにそろえる前提で書いています。箱を残したい場合は、歩ごとに導出のファイルが残ります。
3. **ファイルの名前は変えない。** 詳細設計は、いまの名前（`table-access`・`processes`・`screen-designs`・`controllers`）を使い続けます。理想のファイル体系の箱の名前（テーブルへの読み書き・処理の手順 など）に合わせて名前を変えることもできますが、差分が増えるだけなので、変えない案にしています。
4. **歩 1（状態）から始めてよいか。**
