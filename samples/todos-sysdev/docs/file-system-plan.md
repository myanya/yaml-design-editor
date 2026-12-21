# ファイル体系の全体と、いまのファイルをどうするか

状態: **進行中（ステップ 1〜6 が済み。2026-12-10）**。2026-11-27 に、進め方を「種類ごとに横へ」から「系統ごとに縦へ」に変える提案として書き、オーナーの確認を取って、この内容で進めています（下の「決まったこと」）。
[移行計画](system-model-plan.md) の「進め方」の段階の表は、見直す前の計画のまま残してあります（進めた記録は、移行計画の「進み具合」の表に続けています）。

残っているのは、次の 1 つです（[移行の進み具合](design-progress.html) では、まだ済んでいないタスクとして出ます）。

- ステップ 7: 形の違う別の業務モデルで、変換定義を直さずに通るかを確認する。

ステップ 6-5（プログラム設計が、基本設計のメッセージを直接読むのを直す）は、2026-12-10 に済みました。詳細設計に、メッセージのレコードの一覧（`design/detail/final/messages.yaml`）を追加し、
プログラム設計は、それだけを読みます（下の「ステップ 6 で決まったこと・変えたこと」の 6-5 の項）。

構造と進み具合は、[移行の進み具合](design-progress.html) で見られます（目標のファイル体系を段と系統の格子に置き、箱ごとに済んだこと・残っていることを計算して出すページ）。

この文書は 2 つの一覧からなります。

1. **目標のファイル体系**: 移行が終わったときに在るファイル。
2. **いまのファイルの一覧**: いま在るファイルと変換定義のすべてについて、そのまま・変える・作り直す・削除する・移すのどれにするかと、どのステップで行うか。

いまの一覧は、変換定義（`.yde/transforms/design/`）と、[ファイル単位の生成グラフ](design-file-graph.html) の箱から機械的に拾いました（変換定義 81 本、人の入力 14 種）。

## 進め方の要点

- 詳細設計は、読む向きが データ → 業務処理 → 画面 の 3 系統に分かれています。この順に、基本設計のレコードからソースコードまでを 1 系統ずつ通します。
- 系統を通し終えたら、その系統の古い仕組み（導出・確定・文書・名前のマッピングテーブル）を同じコミットで削除します。
- 新しく作る段は、1 つ前の段の項目だけを ID で読みます。参照元のために元の形へ戻す変換（参照解決済みの形）は、新しく作りません。
- 変わってはいけないのは `app/` と、アプリの検証テストの結果だけです。途中の設計ファイルは、形が変わっても消えてもかまいません。
- 作業を始める前に、どこをどのように実現するかを説明して、オーナーの確認を取ります。中間ファイル（目標のファイル体系に無いファイル）が出るときは、なぜ要るのかと、いつ削除するのかを説明します（オーナーの指示。2026-11-27）。

| ステップ | 系統 | 通す範囲 |
|---|---|---|
| 1 | 状態（試し） | 状態と遷移 → 状態の型 → 状態型（Java の enum） |
| 2 | データ | エンティティ・操作・検索条件・制約 → テーブル・テーブルアクセス → 行モデル・Mapper |
| 3 | 業務処理 | エラー・メッセージ → 処理フロー・エラーハンドリング → Service・例外 |
| 4 | 画面 | 画面・画面遷移 → 画面コンポーネントと入力・URL と遷移・セッション → Form・Controller と画面 |
| 5 | オーバーライドの暫定処理 | 操作・画面・エンティティ・型を、オーバーライド後の業務モデルを通さずに作る |
| 6 | 仕上げ | プログラム設計を別の置き場所へ。人の入力を、段ごとの全体の方針指定と個別のオーバーライドにまとめる |
| 7 | 確認 | 形の違う別の業務モデルで、変換定義を直さずに通るかを確認する |

### 決まったこと（2026-11-27。オーナーの確認済み）

- 向きと合格条件: 系統ごとに縦へ通す。変わってはいけないのは `app/` とアプリの検証テストだけ。
- オーバーライド前のファイルは持たない（適用したオーバーライドは、項目の `decisions` に残す）。
- 詳細設計のファイルの名前と場所は変えない。
- 詳細設計の個別のオーバーライドは、`design/detail/inputs/decisions.yaml` の 1 ファイルに書く（ステップごとにファイルを増やさない）。
- 詳細設計では、状態の遷移（どの状態のときに操作できるか）を変えられない。遷移は業務の事実なので、業務モデルを直す。
- 状態の型の ID は、型 `ENM-`・定数 `ENC-`・判定 `ENG-`。
- ステップ 2 で、論理削除を「詳細設計の全体の方針指定から規則で追加する」例として実装する（技術検証を兼ねる）。
  状態の遷移と、操作の効果「削除する」は変えず、テーブルの列と、テーブルアクセス（削除するを UPDATE に、読み出しに「削除されていない」の条件）を変える。
  対象は区分かエンティティで指定する。サンプルにエンティティを削除する操作が無いので、業務モデルへの追加を伴う。

### 進めて変えたこと（2026-11-28。ステップ 2-1）

- テーブルのカラムの項目に、次の段（行モデルのプログラム設計）が要る値を渡させた（`base` 基底の種類・`maxLength` 最大の長さ・`default` 初期値）。
  着手前の説明では「ID 付きレコードは変えない」としていたが、行モデルが基本設計を読まないようにするには、カラムが値を持つ必要があった（段をまたぐときは、次の段が要る情報を渡す）。
  名称・必須・選択肢は渡さず、テーブル設計書のビューが導出元をたどって読む（いままでどおり）。
- 段の指定（`stage: detail`）を `detail-tables` から外した。段の規則とオーバーライド（`.yde/stages`）は使っておらず、外しても生成物は変わらない。

### 進めて変えたこと（2026-11-28。ステップ 2-2）

- 詳細設計の「テーブルアクセス」の ID は、グループが `ACC-`、メソッドが `MTH-`。着手前の説明では、グループを `MAP-` としていたが、プログラム設計の Mapper の ID が `MAP-` で、同じ ID は使えないため変えた。
- 読む元に、画面の項目（`SCR-`）が加わった。着手前の説明では、読む元を操作・検索条件・制約・エンティティ・テーブルとしていた。
  ID で 1 件読むメソッド（`findDetail`）と参照の候補（`selectAll`）は、詳細画面があるエンティティにだけ作る制約で、それを知るには画面の項目（`kind: detail`）を読む必要があった。
  参照解決済みの画面（`reach`）は読まない。子エンティティでないエンティティすべてに作る案も試したが、詳細画面の無い形のエンティティ（テストが追加する、マップを持つ見本）で読み出しを作れずに止まったので、やめた。
- エンティティの項目（`ENT-`）に、表題の項目（`title`）を追加した。参照の候補と、参照先の名称の読み出しに要るため（次の段が要る情報を、前の段が渡す）。
- 基本設計のレコードを参照元の形に組む規則を、変換定義の中に持った（`detail-table-access` の `item-entity`・`item-action`、`application-access` の `access-document`）。
  途中のファイルは無いが、同じ趣旨の規則が定義ごとにある。変換定義の規則を定義の間で共有できないためで、YDE 本体の課題として登録した（devtrack UX-384）。
- テーブルと列へのオーバーライド（`DCOR-`）の `set` は、キーの検査が無い（知らないキーは警告だけで通る）。ステップ 6 で個別のオーバーライドにまとめるときに絞る
  （ステップ 6-3 で、`design/detail/inputs/decisions.yaml` にまとめて、`set` のキーを対象の種類ごとに絞った。ID は `DDEC-`）。
- メソッドの中の `columns`（項目のキーの並び）と `groupBy` の `of`（エンティティ型の名前）は、まだ名前のまま。カラムとテーブルを参照する場所（`column`・`table`・`counts`・`via`）は ID にした。

### ステップ 2-3 でやったこと（2026-11-28。論理削除の技術検証）

- 業務モデルに、操作「作業項目を削除する」（`delete-todo-task`。配列のインデックスで 1 件を削除する）を追加した。
- 詳細設計の方式の指定（`design/detail/inputs/specifications.yaml`。ID は `DSPC-`）を追加し、方式 `soft-delete`（論理削除）を作業項目（`ENT-todo-task`）に指定した。
  規則が、テーブルに削除の印のカラムを追加し、削除するメソッドを「印を立てる」に変え、読む・数える側に「削除されていない」の条件を追加する。
  操作の項目・状態の遷移・処理フローは変わらない。指定を外すと物理削除に戻る（作業用コピーとテストで確認）。
- 分かったこと:
  - 方式の指定を読むのは、テーブルの変換定義だけで足りた。テーブルアクセスは、テーブルの項目（削除の印のカラムがあるか）から決められる。同じ段の項目を ID でたどる形が、そのまま効いた。
  - 読む経路は 3 系統あった（Mapper の読み出しと件数、詳細の明細の読み出し、一覧の件数の式）。うち 2 系統は、条件を項目に書けば下流（Mapper のプログラム設計と SQL）が追加の変更なしで通った。明細の読み出しだけ、Mapper のプログラム設計とひな型に、条件を渡す場所を追加した。
  - 子エンティティを配列のインデックスで削除する流れは、基本設計の画面・処理フロー・テーブルアクセスの 3 本に、条件の追加が要った（これまでは、エンティティでない明細だけを扱っていた）。
  - `app/` が初めて変わった（操作 1 つと、論理削除）。アプリの検証テストに、論理削除の動き（行は残る・読まれない・番号を使い回さない・完了を妨げない）を追加した。
- 残したこと: 論理削除の型を「参照してくる要素」として数える集計と、つなぐテーブルの側の条件は、まだ追加していない（このサンプルの対象では出ない）。

### ステップ 3 で決まったこと・変えたこと（2026-11-28）

オーナーの確認済み: 進める順（ドメイン → エラーとメッセージ → 処理フロー → エラーハンドリング）、チェック方法（Java か SQL か）は詳細設計の処理フローだけが持つ、
基本設計のレコードへの個別のオーバーライドは `design/basic/inputs/decisions.yaml` の 1 ファイル、ID はエラーケース `ERR-`・メッセージ `MSG-`・処理 `PRC-`・ステップ `STP-`・例外 `EXC-`。

- 3-1 ドメイン定義書とドメイン関連定義書は、ファイルを持たないビュー（ダッシュボード `domain-definition`）にした（2026-12-11 に、一覧のダッシュボード `basic-review-domain-list` と、ID から開く文書ビュー `basic-review-domain-sheet` に置き換えた。ドメインそのものは、確定したレコード `design/basic/final/domains.yaml` に持つ）。
- 3-2 エラーとメッセージを ID 付きレコードにした（`basic-errors`・`basic-messages`）。移行用の暫定処理の「オーバーライド後の業務モデル（3 段目）」を削除した。
  - エラー種別の ID は `ERK-`、個別のオーバーライドの ID は `BDEC-`（説明に無かった ID）。
  - エラーケース（`ERR-`）が出すメッセージ（`MSG-`）を参照し、メッセージはテキストの生成元（遷移・前提・制約・操作・エンティティ・項目）を参照する。メッセージはエラーケースを参照しない（見つからない・制約・二重送信のメッセージは、複数のエラーケースで共有するため）。
  - エラーの項目から外したもの: 制約のチェック方法（Java・SQL・対象外。処理フローが持つ）、HTTP の応答（エラーハンドリングが持つ）、入力バリデーションの一覧（操作の入力 `PRM-` と同じ内容だった）。
  - バリデーションメッセージのキーは、Form のプログラム設計（`application-web-forms` の `validationMessages`）が組み立て、メッセージの Java ソースのレポートは、基本設計ではなく、このプログラム設計を読む。
  - `app/` が 1 ファイル変わった（`web-model.json`）。アプリに埋め込むメッセージの一覧に、設計書の説明用の値（種類・生成元・設計書の ID）までコピーされていたので、実行時に使うキーとテキストだけにした。キーとテキストと並びは同じで、アプリの検証テストは通る。
- 3-3 処理フローを ID 付きレコードにした（`detail-processes`。処理 `PRC-`・ステップ `STP-`）。
  - 状態エラーのチェックのステップは、事前条件（`PRE-`）ではなく、エラーケース（`ERR-<操作>.state`）を参照する（操作の事前条件のレコードが無いため）。
  - 操作のレコードの解決ルールを、中間ファイル「参照解決済みの操作」から `detail-processes` の中へコピーした。中間ファイルは、画面の設計書（ステップ 4）が読んでいる間は残るので、ステップ 4 までは同じルールが 2 か所にある。
  - 処理フローを入力にする変換定義 4 本に、同じ入力アダプタを入れた（ID から名前・テキスト・定数名を解決する）。
  - 処理のレコードに、Service が受け取る入力パラメータの定義（`inputs`）を持たせた。Service の入力のプログラム設計（`application-service-inputs`）は、これを読み、中間ファイル「参照解決済みの操作」を読まなくなった（次の段が要る情報を、前の段が渡す）。
- 3-4 エラーハンドリングを ID 付きレコードにした（`detail-error-handling`。例外 `EXC-`）。
  - 入力は、処理フローのレコードと、基本設計の画面のレコードだけ。着手前の説明では「エラー・メッセージ・処理フローを読む」としていたが、エラーとメッセージは、処理フローのステップがすでに ID で参照しているので、直接は読まない。
  - 操作ごとの例外は、処理フローのステップから決める（読むステップがあれば対象なし、チェックのステップがあれば業務エラー）。以前は、操作の定義（対象エンティティの有無・事前条件・制約のチェックの有無）から決めていた。結果は同じ。
  - 操作ごとの行から、Service の名前と確認時のチェックの説明文のコピーを外した（処理のレコードを ID で参照する）。並び順は、操作の順からファイル名の順に変わった。
  - 共通の例外ハンドラが使うメッセージキー（`error.notFound.型` のようなパターンを含む）は、文字列のまま（ID 参照にしていない）。
- Service のプログラム設計（`application-service-programs`）が基本設計のエンティティを直接読んでいた箇所（テーブルからエンティティ型の名前を取得する 1 か所）を、テーブルのレコードが渡す `entity` を読む形にした。

## 1. 目標のファイル体系

「いま」の欄は、そのファイルがいまどうなっているかです。「ステップ」は、目標の形になるステップです。

### 人が書くもの

| ファイル | 中身 | いま | ステップ |
|---|---|---|---|
| `.yde/schemas/business/`・`.yde/views/business/` | 業務モデル | そのまま | ― |
| `design/basic/inputs/policies.yaml`（全体の方針指定） | ドメイン（入るエンティティ）、区分の定義、方式の指定（同時更新の検出など） | 済み（ステップ 6-2 で、`entities/additions.yaml` と、`entities/corrections.yaml` の方式の指定をまとめた。2026-12-11 に、ドメインのセクション `domains` を足した） | 6 |
| `design/basic/inputs/decisions.yaml`（個別のオーバーライド） | 区分の割当、項目・操作・画面・メッセージなどへのオーバーライド（対象の ID と置き換える値） | 済み（ステップ 6-2 で、`entities/`・`operations/`・`screens/` の 3 ファイルと `decisions.yaml` を、1 つの一覧にまとめた。ID は `BDEC-`） | 6 |
| `design/detail/inputs/policies.yaml`（全体の方針指定） | 方式の指定（論理削除など）、画面のクラスの追加、SQL の型対応、Java の型対応、テーマ | 済み（ステップ 6-6 で、`specifications.yaml`・`appearance/classes.yaml`・`tables/sql-types.yaml`・`application/java-types.yaml`・`appearance/theme.yaml` の 5 ファイルを、セクション `specifications`・`additions`・`sqlTypes`・`javaTypes`・`theme` にまとめた。先頭は `inputId: INPUT-detail-policies`。セクションは省けない） | 6 |
| `design/detail/inputs/decisions.yaml`（個別のオーバーライド） | 詳細設計のレコードへのオーバーライド（`decisions`。テーブル・カラム・索引・外部キー・型対応表の行へのオーバーライドも含む。対象の ID と置き換える値）、索引の追加（`indexes`。業務モデルから導けない索引） | 済み（ステップ 6-3 で、`tables/corrections.yaml` を `decisions` の 1 つの一覧にまとめた。ID は `DDEC-`。ステップ 6-6 で、テーブルの台帳 `tables/ledger.yaml` を、セクション `indexes` にまとめた。文書へのオーバーライド・追加の `documents/` は、ステップ 4-4 で削除した。セクションは省けない） | 1〜4・6 |
| `design/program/inputs/settings.yaml` | パッケージ、版、ポートなど | 済み（ステップ 6-1 で、`design/detail/inputs/application/settings.yaml` から移した） | 6 |

### 基本設計（抽象システムモデル）: `design/basic/final/`

どれも ID 付きレコードで、同じ段の項目を ID で参照します。作る元は業務モデルだけです。

| ファイル | 中身 | 数 | いま | ステップ |
|---|---|---|---|---|
| `types.yaml` | 型 | 1 | そのまま | ― |
| `classes.yaml` | 区分 | 1 | そのまま | ― |
| `domains.yaml` | ドメイン（入るエンティティを ID で参照する。操作・状態・制約は持たない） | 1 | 済み（2026-12-11 に追加。人が書く全体の方針指定の `domains` から作る） | ― |
| `entities/<エンティティ>.yaml` | エンティティと項目 | 4 | 済み（エンティティごとのファイルに分けた。ステップ 5-4） | 5 |
| `states.yaml` | 状態と遷移 | 1 | そのまま | ― |
| `rules.yaml` | データ制約 | 1 | そのまま | ― |
| `queries.yaml` | 一覧の検索条件 | 1 | そのまま | ― |
| `operations/<操作>.yaml` | 操作 | 15 | 済み（業務モデルを直接読む。ステップ 5-1） | 5 |
| `screens/<画面>.yaml` | 画面 | 19 | 済み（業務モデルを直接読む。ステップ 5-1） | 5 |
| `transitions.yaml` | 画面遷移 | 1 | 済み（ID 付きレコード） | 4 |
| `errors.yaml` | エラー | 1 | 済み（ID 付きレコード） | 3 |
| `messages.yaml` | メッセージ | 1 | 済み（ID 付きレコード） | 3 |
| （検証結果） | 入力バリデーションの結果と、確定の後の検証の結果 | 2 | 済み（`design/basic/composed/input-check.yaml`・`review.yaml`。ステップ 6-4 で、`documents/input-check.yaml`・`final.yaml` から名前を揃えた） | 6 |

定義書（ビュー。ファイルを持たない）: エンティティ・アクション・画面・画面遷移（ステップ 4）・エラー・メッセージ・ドメイン（ステップ 3）の 7 種とも済みです。
2026-12-11 に、入口をダッシュボード「【基本設計】○○定義一覧」の 11 本にそろえました（ステップ 3-1 のダッシュボード `domain-definition` と、エンティティ定義書のダッシュボード `entity-definition` は、一覧 `basic-review-domain-list`・`basic-review-entity-list` に置き換えました）。ドメイン・エンティティ・アクション・画面は、一覧の ID を押すと開く文書ビュー「【基本設計】○○定義書」で 1 件を読みます。
「数」は、いまのファイルの数です（2026-12-07 に数え直した。計画を立てた時点は、操作 14・画面 18。ステップ 2-3 で、操作「作業項目を削除する」を追加した）。

### 詳細設計（具体システムモデル）: `design/detail/final/`

どれも ID 付きレコードにします。作る元は基本設計のレコードだけで、業務モデルは読みません。ファイルの名前と置き場所は、いまのものを使い続けます。

| ファイル | 中身 | 作る元（基本設計） | 同じ段で参照するもの | 数 | いま | ステップ |
|---|---|---|---|---|---|---|
| `java-types.yaml`・`application-theme.yaml` | 全体の方針指定の確定値 | ― | ― | 2 | そのまま | ― |
| `tables.yaml` | テーブル | エンティティ、型 | ― | 1 | 済み（変換定義は 1 本。カラムが、次の段の要る値を渡す） | 2 |
| `table-access/<エンティティ>.yaml` | テーブルアクセス | 操作、検索条件、制約、エンティティ、画面 | テーブル | 4 | 済み（ID 付きレコード。`ACC-`・`MTH-`） | 2 |
| `status/<状態の流れ>.yaml` | 状態の型 | 状態と遷移 | ― | 1 | 済み（ID 付きレコード） | 1 |
| `processes/<操作>.yaml` | 処理フロー | 操作、制約、エラー | テーブルアクセス、状態の型 | 15 | 済み（ID 付きレコード） | 3 |
| `error-handling.yaml` | エラーハンドリング | エラー、メッセージ | 処理フロー | 1 | 済み（ID 付きレコード） | 3 |
| `messages.yaml` | メッセージ（メッセージのリソースのキーとテキスト。入力バリデーションのメッセージは、操作・入力・検査の種類とテキスト） | メッセージ | ― | 1 | 済み（ステップ 6-5 で追加した。ID 付きレコード `DMSG-`。基本設計のメッセージ `MSG-` と 1 対 1 で、導出元を ID で参照する。プログラム設計は、基本設計のメッセージを読まず、これを読む） | 6 |
| `screen-designs/styles.yaml` | 画面のクラスの対応表 | ― | ― | 1 | 済み（ID 付きレコード） | 4 |
| `screen-designs/{lists,details,operations}/<画面>.yaml` | 画面コンポーネントと入力 | 画面、メッセージ、エンティティ | クラスの対応表 | 19 | 済み（ID 付きレコード。業務モデルは読まない） | 4 |
| `controllers/<エンティティ>.yaml`・`controllers/dashboards/<一覧>.yaml` | URL と遷移 | 画面遷移、画面 | 処理フロー、コンポーネントと入力、セッション、テーブルアクセス | 5 | 済み（ID 付きレコード。業務モデルは読まない） | 4 |
| `session.yaml` | セッション | 画面遷移 | ― | 1 | 済み（ID 付きレコード） | 4 |
| （検証結果） | 入力バリデーションの結果と、段の全体の検査の結果 | ― | ― | 2 | 済み（`design/detail/composed/input-check.yaml`・`review.yaml`。ステップ 6-4 で、`documents/input-check.yaml` の場所を直し、テーマの入力バリデーションの結果 `appearance/input-check.yaml` をまとめた） | 4・6 |

設計書（ビュー。ファイルを持たない）: テーブルと、ほかの 8 種（テーブルアクセス・状態チェック・処理・エラー・画面・画面遷移・セッション情報・メッセージ設計）とも済みです。
「数」は、いまのファイルの数です（2026-12-07 に数え直した。計画を立てた時点は、処理フロー 14・画面コンポーネントと入力 18）。

### プログラム設計: `design/program/final/`

中身は変えません。置き場所を移し、読む元を詳細設計のレコードだけにします（ステップ 6-5 で、基本設計のメッセージを直接読む箇所を無くしました）。
置き場所は、ステップ 6-1 で移しました（2026-12-04。検証結果は `design/program/composed/`、生成記録は `design/program/reports/application-files.json`）。

| ファイル | 中身 | 読むもの（詳細設計） | いま | 読む元を直すステップ | 移すステップ |
|---|---|---|---|---|---|
| `application.yaml` | アプリの設定 | ― | 済み（`design/program/final/` へ移した） | ― | 6 |
| `application-data-model.yaml` | 行モデル | テーブル | 済み（置き場所は同上。読む元は、テーブルと Java の型対応の確定値だけ） | 2 | 6 |
| `application-access.yaml` | Mapper | テーブルアクセス、テーブル | 済み（置き場所は同上） | 2 | 6 |
| `application-runtime-model.yaml` | 状態型と例外 | 状態の型、エラーハンドリング | 済み（置き場所は同上） | 1・3 | 6 |
| `application-service-inputs.yaml`・`-bindings.yaml`・`-programs.yaml` | Service | 処理フロー、テーブルアクセス、メッセージ | 済み（置き場所は同上。規則ライブラリ `process-records` も、ステップ 6-4 でプログラム設計の置き場所へ移した）。メッセージのキーとテキストは、規則ライブラリが、詳細設計のメッセージを導出元で照合して取得する（ステップ 6-5。基本設計のメッセージは読まない） | 3・6 | 6 |
| `application-web-forms.yaml` | Form | 画面コンポーネントと入力、メッセージ | 済み（置き場所は同上）。入力バリデーションのメッセージは、詳細設計のメッセージから読む（ステップ 6-5） | 4・6 | 6 |
| `application-web-bindings.yaml`・`application-web.yaml` | Controller と画面 | URL と遷移、コンポーネントと入力、セッション、メッセージ | 済み（置き場所は同上）。画面に出すエラーと通知のキーとテキスト、業務エラーと 0 件のメッセージのキーは、詳細設計のメッセージから読む（ステップ 6-5） | 4・6 | 6 |
| `application-output-plan.yaml` | 出力計画 | ― | 済み（置き場所は同上） | ― | 6 |
| （検証結果） | 入力と受け渡しの検査 | ― | 済み（`design/program/composed/` へ移した）。`process-contract.yaml` を作る `application-process-gate` も、規則ライブラリを通して、詳細設計のメッセージだけを読む（ステップ 6-5） | 6 | 6 |

### ソースコード: `app/`

約 130 ファイル。プログラム設計からレポートで作ります（DDL と CSS は詳細設計から直接）。**最初から最後まで変わりません。** これが合格条件です。

## 2. いまのファイルをどうするか

### 集計

| どうする | 変換定義 | 行数 | 意味 |
|---|---|---|---|
| そのまま | 8 本 | 526 | 手を付けない |
| 変える | 19 本 | 16,769 | 残す。読む元や分け方を変える |
| 作り直す | 14 本 | 10,098 | 項目を読んで項目を作る変換定義に書き直す（古いものは削除する） |
| 削除する | 37 本 | 17,869 | 無くす（確定の変換定義・移行用の暫定処理・マッピングテーブル） |
| 移す | 3 本 | 277 | プログラム設計の置き場所へ移すだけ |
| 計 | 81 本 | 45,539 | |

ステップごとの、削除する・作り直す変換定義:

| ステップ | 本数 | 行数 |
|---|---|---|
| 1 状態 | 2 本 | 801 |
| 2 データ | 3 本 | 4,282 |
| 3 業務処理 | 13 本 | 8,019 |
| 4 画面 | 22 本 | 12,251 |
| 5 オーバーライドの暫定処理 | 11 本 | 2,614 |

### ステップ 4 で決まったこと・変えたこと（2026-11-28〜）

オーナーの確認済み: 進める順（4-1 画面遷移 → 4-2 画面のクラスの対応表・画面コンポーネントと入力・Form → 4-3 URL と遷移・セッション・Controller と画面 → 4-4 片付け）、
画面の Form は処理のレコード（`PRC-` の `inputs`）を ID で参照して読む、文書への追加で追加している CSS クラスは `design/detail/inputs/appearance/classes.yaml` へ移す、
セッション属性を置く・読むハンドラは、属性のレコードに持たせずハンドラ側の参照からビューで出す、
ID は 画面遷移 `NAV-`・クラス `CSS-`・テンプレート 1 枚 `PAGE-`・Form `FRM-`・Controller `CTL-`・ハンドラ `HDL-`・セッション属性 `SES-`。

- 4-1 画面遷移を ID 付きレコードにした（`basic-transitions`。出力は `design/basic/final/transitions.yaml`）。
  - 入力は、基本設計の画面のレコード（`SCR-`）だけ。業務モデル・中間ファイル（参照解決済みの操作・参照解決済みの画面）を読まない。
  - 遷移 1 件を 1 レコード（`NAV-`）にし、遷移元と遷移先の画面（`SCR-`）・トリガーのコンポーネント（セクション `SEC-`・ボタン `BTN-`・項目 `FLD-`）・完了通知のメッセージ（`MSG-`）を ID で参照する。
    画面の一覧（ID・種類・名称・URL）のコピーは持たない（画面のレコードと同じ内容だった）。
  - ファイルは、ダッシュボードごと（`screens/transitions/<ダッシュボード>.yaml`）ではなく、1 ファイルにした。どのダッシュボードからの遷移かは、遷移元の画面で分かる。
  - 入力画面と確認画面のレコード（`SCR-<操作>.input`・`.confirm`）に名称（`label`）を持たせた（説明に無かった変更。画面遷移定義書のビューが、遷移元と遷移先の名称を参照先から取得するため）。
  - 画面遷移定義書はビュー 1 本（`transition-definition`。全 77 行）。確定して遷移元画面へ戻る遷移は遷移先を持たないので、遷移先・遷移先の名称の列は空欄になる。
    任意の参照（`to`・`notice`）が空の行は、参照先から取得する列が空欄になる。
  - 基本設計の文書へのオーバーライド・追加の入力（`design/basic/inputs/documents/` の 2 ファイル）を、4-4 を待たずに削除した。基本設計に残っていた文書の種類は画面遷移だけだったため。
  - `app/` が 1 ファイル変わった（`web-model.json`）。アプリに埋め込む `transitions` に、画面遷移定義書が丸ごと（設計書の ID・生成元の変換定義のパスを含めて）入っていたので、
    実行時に使う値（遷移元画面と、遷移先にできる画面の ID と URL）だけにした。値は変更前と同じで、アプリの検証テストは通る。
    Web のプログラム設計（`application-web`）は、この値を基本設計の画面のレコードから取得する（4-3 で Controller のレコードから読む形に替える）。

- 4-2a 画面のクラスの対応表を ID 付きレコードにした（`detail-screen-styles`。出力は `design/detail/final/screen-designs/styles.yaml`）。
  - CSS クラス 1 つを 1 レコード（`CSS-クラス名`）にした。画面コンポーネントのクラス（30 個）は変換定義が持ち、業務モデルは読まない（以前は読み込むだけで使っていなかった）。
  - 文書への追加で追加していたクラス（`SADD-cyberpunk-components` の 18 個）は、`design/detail/inputs/appearance/classes.yaml`（指定の ID は `DCSS-`。説明に無かった ID）へ移した。
    追加したクラスのレコードは、指定の ID を `addedBy` に持つ。同じクラスの二重の追加は、生成が止まる。
  - オーバーライド（`design/detail/inputs/decisions.yaml`）に、クラス（`CSS-`）の CSS の宣言（`applies`）を追加した。
  - ビューは `screen-style-definition`。ダッシュボード「画面デザイン」（`appearance-definition`）の「コンポーネントのクラス」は、このビューを表示する。
  - クラスと宣言と並びは変更前と同じで、`app/`（`theme.css`）は変わらない。

- 4-2b 画面コンポーネントと入力のうち、一覧画面を ID 付きレコードにした（`detail-pages-lists`。出力は `design/detail/final/screen-designs/lists/<画面>.yaml`）。
  - テンプレート 1 枚を 1 レコード（`PAGE-画面`）にし、画面のレコード（`SCR-`）を `source` で参照する。1 ファイルの形は、画面のレコードと同じ（`id`・`source`・`kind`・`label`）に、`template` とコンポーネントツリー（`page`）。
  - 入力は、基本設計のレコード（画面・一覧の検索条件・エンティティと項目・型・操作・状態と遷移・メッセージ）と、同じ詳細設計のテーブルアクセスのレコードだけ。
    業務モデル（ダッシュボード・ビュー）・中間ファイル（参照解決済みの操作・参照解決済みの画面）・URL と Mapper の名前のマッピングテーブル・メッセージ定義の丸ごとの読み込みをやめた。
  - コンポーネントツリーの中で、ほかのレコードを参照する値は ID にした: 操作（`ACT-`）・Mapper のメソッド（`MTH-`）・エンティティ（`ENT-`）・画面（`SCR-`）・0 件のときのメッセージ（`MSG-`）。
    表示に使う値（ラベル・リクエストの URL・ボタンを出す状態・書式・区分値のラベル）と、行モデルのプロパティへのパス（`item`）は、値のまま持つ（次の段が要る情報は、この段が渡す）。
  - 基準日の入力を出すかどうかは、セクションの読み出しのメソッド（`MTH-`）が基準日（`today`）を引数に取るかで決める（以前は、業務モデルのダッシュボードの `usesToday`）。
  - 参照元（Web のプログラム設計 `application-web`）には、ID を名前に解決して画面の形（`id`・`template`・`page`）に戻す入力アダプタを入れた。本体のルールは変えていない。
    一覧画面の画面遷移設計の導出（`dashboard-flows-derived`）は、絞り込みの入力のキーと名称だけを読むので、レコードを直接読む。
  - 画面設計書のビューは `page-definition`（テンプレートの一覧）と `page-definition-parts`（コンポーネントツリー）。
  - 新しいレコードの ID を名前に解決し直すと、変更前の画面設計書（一覧画面）とキーの順序まで一致する。`application-web.yaml`・Controller・`app/` は変わらない。

- 4-2c 画面コンポーネントと入力のうち、詳細画面を ID 付きレコードにした（`detail-pages-details`。出力は `design/detail/final/screen-designs/details/<画面>.yaml`）。
  - 形は一覧画面と同じ（`id: PAGE-画面`・`source: SCR-`・`kind: detail`・`label`・`template`・`page`）で、読み出しのメソッド（`read: MTH-<型>.findDetail`）を追加した。
  - 入力は、基本設計のレコード（画面・エンティティと項目・操作・状態と遷移）と、同じ詳細設計のテーブルアクセスのレコードだけ。
    業務モデル（エンティティの項目の並び）・中間ファイル（参照解決済みの操作・参照解決済みの画面）・URL と Mapper の名前のマッピングテーブル・メッセージ定義を読まない。
    値の項目・表・ボタンの並びは、画面のレコード（`items`・`tables`・`buttons`）の並び。作るファイルは、画面のレコードのうち `kind: detail` のもの（以前は、たどれないエンティティの分も導出だけ作っていた）。
  - コンポーネントツリーの中で、ほかのレコードを参照する値は ID にした: 操作（`ACT-`）・エンティティ（facts の `of`。`ENT-`）・画面（`link.to`・`from`。`SCR-`）。
    表の `of`（行モデルのプロパティ）・行の番号の `row.param`・`item` は、値のまま。
  - 参照元（`application-web`）は、4-2b の入力アダプタを詳細画面にも使う（`read` を Mapper 名.メソッド名に、`of` の `ENT-` を名前に戻す処理を追加した）。
  - 新しいレコードの ID を名前に解決し直すと、変更前の画面設計書（詳細画面）3 本とキーの順序まで一致する。`application-web.yaml`・Controller・`app/` は変わらない。
  - 変更前の導出にあった食い違いを 2 つ見つけた。変更前と同じ出力にするため、新しい変換定義にも同じ制約を残し、devtrack に登録した。
    子エンティティの表に、行をインデックスで指定する操作のボタンが出ない（作業項目の削除。UX-385）。表の列の名称が、画面の同じキーの項目の名称で置き換わる（作業項目の「作業」が「タイトル」になる。UX-386）。
  - 2026-11-29 に、オーナーの確認を得て 2 件とも直した（UX-385・UX-386）。子エンティティの表に、行をインデックスで指定する操作の行ボタンを出し、表の列の名称は列の項目（`FLD-`）の名称にした。
    あわせて、行ボタンの URL の ID（画面の対象の ID にする）と、確認画面の「対象の行」の項目（子エンティティの項目を出す）も直した。`app/` は `WebPage.java` と `web-model.json` が変わった。

- 4-2d 画面コンポーネントと入力のうち、操作の画面（Form を含む）を ID 付きレコードにした（`detail-pages-operations`。出力は `design/detail/final/screen-designs/operations/<操作>.yaml`）。
  - 形は画面のレコード（`SCR-`）と同じ構造: `id: PAGE-操作`・`source: SCR-`・`kind: operation`・`label`・`process: PRC-`・`form`（`id: FRM-操作`）・`input`（`id: PAGE-操作.input`・`screen: SCR-操作.input`）・`confirm`。
    入力画面は、人が入力する項目がある操作だけが持つ。Form の項目は、操作の入力パラメータを参照する（`param: PRM-`）。
  - 入力は、基本設計のレコード（画面・操作・エンティティと項目・状態と遷移）と、同じ詳細設計のレコード（処理フロー・テーブルアクセス・Java の型対応の確定値）だけ。
    業務モデル・中間ファイル（参照解決済みの操作・参照解決済みの画面）・URL と Mapper の名前のマッピングテーブル・メッセージ定義を読まない。
  - 読み分け: Form の入力パラメータの定義（型・必須・長さ・書式・参照先など、解決済みの値）は、処理フローのレコード（`PRC-` の `inputs`）から読む。
    画面の構成（入力する項目・hidden 項目・リクエストの URL）は画面のレコード（`SCR-`）、対象エンティティ・インデックスで指定する行・変わった項目だけを送るか・状態の遷移は操作のレコード（`ACT-`）から読む。
    操作のレコードの `inputs` は読まない。リクエストの URL は、規則で組み立ててからマッピングテーブルで置き換えるのをやめ、画面のレコードの値をそのまま使う。
  - コンポーネントツリーの中で、ほかのレコードを参照する値は ID にした: エンティティ（facts の `of`・選択肢と名前の `entity`。`ENT-`）・Mapper のメソッド（選択肢の `read`。`MTH-`）・Form（フォームの `object`。`FRM-`）。
    Form と行モデルのプロパティへのパス（`item`・`hidden`・`row`）と、表示に使う値は、値のまま。
  - オーバーライド（`design/detail/inputs/decisions.yaml`）に、Form（`FRM-`）のクラス名（`class`）を追加した。Form のプログラム設計・Controller の設計・Web のプログラム設計まで届く。
    - Controller の設計（`screen-flows-derived`）は、Form のクラス名を規則で組み立てるのをやめ、Form のレコードを ID で取得する。
    - Form のプログラム設計（`application-web-forms`）は、バリデーションメッセージのキーの Form 名を「操作の名前 + Form」で組み立てるのをやめ、Form のレコードのクラス名から組み立てる
      （説明に無かった変更。クラス名を変えるとキーが合わず、生成が止まったため）。
  - 参照元は入力アダプタで切り替えた: `application-web`（4-2b の `page-record-*` に、操作のレコードの入力画面・確認画面を 1 枚ずつ取り出す `page-record-template` と、`FRM-` をクラス名に戻す処理を追加した）、
    `application-web-forms`（`form-record`）。`application-form-gate`（Java の型が決まらない Form を止める検査）は、導出した文書ではなく Form のレコードを読み、Form のプログラム設計の前に置いた。
  - `system-final`（文書の確定前検査）: 操作の画面の文書に対する検査（導出と確定で ID と Form のクラス名が変わっていないこと）は、文書が無くなったので外した。
    Controller の文書の `form` が Form のクラス名と一致する検査（`check-form`）は、Form のレコードを ID で取得して残した。
  - 下流のプログラム設計の差は、生成元の ID だけ（`application-web-forms` の `source` と `application-web-bindings` の `formSource` が `DOC-screen-designs-operations.<操作>` から `FRM-<操作>` に）。
    新しいレコードの ID を名前に解決し直すと、変更前の画面設計書（操作の画面）15 本とキーの順序まで一致する。`application-web.yaml`・Controller・`app/` は変わらない。
  - 画面設計書のビューに、Form の一覧（`page-definition-forms`）を追加した。横断ビュー `screen-design-related` は、画面のレコード経由で操作の画面のレコードを取得し、`form`・`input`・`confirm` を表示する。

- 4-3 Controller（URL と遷移）とセッションを ID 付きレコードにし、Web のプログラム設計を切り替えた（`detail-controllers`・`detail-session`）。
  - Controller: 出力は `design/detail/final/controllers/<エンティティ>.yaml` と `controllers/dashboards/<ダッシュボード>.yaml`。変換定義は 1 本で、出力先を要素ごとに変える（`output` の `{path}`。一覧画面の Controller は `dashboards/<ダッシュボード>`）。
    Controller 1 つを 1 ファイル（`CTL-`）、ハンドラ 1 つを 1 レコード（`HDL-Controller の名前.既定のメソッド名`）にした。
    エンティティごとの Controller は、詳細画面を表示するハンドラ（`handlers`）と、操作ごとのグループ（`operations`）を持つ。グループは、操作（`ACT-`）・処理フロー（`PRC-`）・Form（`FRM-`）・
    対象エンティティ（`ENT-`）・遷移元（画面遷移 `NAV-` と画面 `SCR-`）・入力ハンドラが使う値（Form の初期値・hidden 項目の値・入力する項目）と、入力 → 確認 → 入力へ戻る → 確定のハンドラを持つ。
    ハンドラをグループに入れたのは、操作の単位の値（Form・処理フロー・確定後の遷移先・遷移元）をハンドラごとに重複して持たないため。ハンドラも、操作（`operation`）への参照を持つ（ビューと逆引き用）。
  - ハンドラが ID で参照するもの: 画面（`SCR-`）・テンプレート（`PAGE-`）・Mapper のメソッド（`MTH-`）・セッション属性（`SES-`）・業務エラーのメッセージ（`MSG-`）。
    値のまま持つもの: リクエストの URL・処理の説明（`does`）・表示のハンドラが呼ぶ Service 名（`CategoryService.findDetail` など。対応するレコードが詳細設計に無い）・
    確認で呼ぶ Service のチェックのメソッド（`calls`。処理フローのレコードの `confirm` から求めた、クラス名.メソッド名）・Form の初期値の式（`input`）。
  - 入力は、基本設計のレコード（画面・操作・エンティティと項目・一覧の検索条件）と、同じ詳細設計のレコード（処理フロー・一覧画面のテンプレート）だけ。
    業務モデル・中間ファイル（参照解決済みの操作・参照解決済みの画面）・名前のマッピングテーブル 4 本を読まない。
    業務エラーのメッセージは画面のレコードの `execute.refusals`、確認のチェックと Service 名は処理フローのレコード、一覧画面のリクエストパラメータ・セクションごとの読み出し・選択肢の読み出しは、
    一覧画面のテンプレートのレコード（`PAGE-`）のコンポーネントツリーから取得する。
  - セッション: 出力は `design/detail/final/session.yaml`。セッション属性 1 つを 1 レコード（`SES-ロール`）にした。内容は固定のルールで、業務モデルも基本設計も読まない。
    属性を put／read するハンドラの一覧は持たない。ハンドラのレコードの `session`（`puts`・`reads`・`removes`）が正で、ビュー（`session-definition-puts`・`session-definition-reads`）が逆引きする。
    ハンドラ以外が put／read する場合の説明は `putBy`・`readBy` に書く。
  - オーバーライド（`design/detail/inputs/decisions.yaml`）に、Controller（`CTL-`）のクラス名（`class`）、ハンドラ（`HDL-`）のメソッド名（`method`）、セッション属性（`SES-`）のキー（`key`）を追加した。
    ID は変わらない。Web のプログラム設計と、生成する Controller の Java まで反映される。
  - 参照元は入力アダプタで切り替えた: `application-web-bindings`（`controller-operation` 以下。操作ごとのグループを、ID を名前に解決した形にする）と、
    `application-web`（`controller-documents` 以下。Controller のレコードを、種類ごとに解決済みの形にする）。本体のルールは変えていない。
    `application-web` の `transitions`（ホームの画面と、遷移先にできる画面の ID と URL）は、基本設計の画面のレコードではなく、Controller のレコードの表示のハンドラから取得する。
    `inputs`（操作ごとの対象エンティティ・遷移元画面・入力ハンドラが使う値）は、中間ファイル「参照解決済みの画面」ではなく、Controller のレコードの操作ごとのグループから取得する。
    `application-web` が基本設計を直接読むのは、メッセージの一覧（`messages-input`）だけになった。
  - `app/` が 1 ファイル変わった（`web-model.json`）。`session` に、セッション情報設計が丸ごと（設計書の ID・生成元の変換定義のパスを含めて）入っていたので、
    実行時に使う値（属性のキーとロール）だけにした。`transitions` の画面の並びが、Controller の ID の順になった。実行時に読む値は変更前と同じで、アプリの検証テストは通る。
  - ドキュメント形式の設計書が無くなった（種類が 0 件）。文書へのオーバーライド・指定・追加の種類（`system-inputs` の `種類`）は、どの値も一致しないパターンにした
    （選択肢が 0 件の enum は定義できない）。`system-final` は、3 種類の文書に対する検査（導出と確定で ID と Controller のクラス名が変わらないこと・Controller の `form` と Form のクラス名の一致）を外し、
    エンティティ・型・区分・テーブルと入力ファイルのスキーマ検証だけにした。設計書別のダッシュボード（`design-review-*`）は無くなり、全体レビュー（`system-review`）は、操作とエンティティの対応表だけを出す。
  - セッションのキーのマッピングテーブル（`system-session-bindings`）は、依存先（`session-design`）が無くなるので、4-4 を待たずに削除した。
    残りの中間ファイル 2 本（`basic-operations-resolved`・`basic-screens-resolved`）とマッピングテーブル 3 本（`system-screen-bindings`・`system-access-bindings`・`system-process-bindings`）は、
    参照元が無くなった（互いに読むだけ）。4-4 で削除した。
  - 対応の検査: `dashboard-has-screens`（一覧画面の Controller）と `action-has-handler` は、レコードの `source`・`operation` 経由でたどる形にした。
    横断ビュー `entity-trace` の Controller の列も同じ。`action-trace` の「扱う Controller と Mapper」（操作への参照の数）は、「Controller のハンドラ」（その操作のハンドラの数）に替えた。
  - 新しいレコードの ID を名前に解決し直すと、変更前の Controller の設計 5 本とキーの順序まで一致し、セッション情報設計の put／read するハンドラの一覧は、ハンドラのレコードからの逆引きと一致する。
    `application-web-bindings.yaml` は変わらず、`application-web.yaml` の差は `session` と `transitions` だけ。

- 4-4 参照元の無くなった中間ファイル・名前のマッピングテーブル・文書へのオーバーライドと追加の入力の仕組みを削除した（2026-11-29）。ステップ 4 は、ここまで。
  - 削除した変換定義は 5 本（59 → 54）: 中間ファイル `basic-operations-resolved`・`basic-screens-resolved` と、名前のマッピングテーブル `system-screen-bindings`・`system-access-bindings`・`system-process-bindings`。
    それぞれのスキーマ・入力ビュー・出力ファイル（`design/basic/composed/operations-resolved.yaml`・`screens-resolved.yaml`、`composed/documents/system-*-bindings.yaml` の 3 本）も削除した。
  - 文書へのオーバーライド・指定・追加の入力を削除した: 入力ファイル `design/detail/inputs/documents/corrections.yaml`・`additions.yaml`（ID は `SCOR-`・`SSPC-`・`SADD-`）、
    スキーマ `system-inputs`・`detail-document-corrections`・`detail-document-additions`、入力を読むビュー `system-corrections-input`・`system-specifications-input`・`system-additions-input`・`detail-document-corrections`・`detail-document-additions`、
    文書を選んで見るビュー `system-document-list`・`system-document-content`・`system-document-summary`・`system-design-document`・`system-related-documents`。
    入力バリデーション（`basic-document-input-gate`・`detail-document-input-gate`）は、残る入力（操作と画面へのオーバーライド・`decisions.yaml`・`specifications.yaml`）のスキーマ検証として残した。
    既存挙動の変更: `design/detail/inputs/documents/` にファイルを置いても、どの変換定義も読まない（以前は、種類が無いので、1 件でも書くと生成が止まった）。
  - `system-final`（ドキュメント形式の設計書の確定前検査）は、テーブルのレコードの検証だけにした。
    - 削除した検査: 文書へのオーバーライド・指定・追加の未処理の検査（識別子と導出記録を変える入力・コレクションへの追加）、入力ファイル 2 本のスキーマ検証、確定前検査の記録（`finalization-gate.yaml`。スキーマ `system-final-gate`）。
      対象の入力が無くなったので、検査するものが無い。入力ファイルのスキーマ検証は入力バリデーションが、存在しない対象と変更できない属性は、各変換定義のオーバーライドの適用（`$compose`）が止める。
    - 残した検査: テーブルのレコード（`design/detail/final/tables.yaml`）を、参照先の基本設計のエンティティ・型・区分のレコードと合わせて、スキーマと ID 参照で検証する。
      テーブルへのオーバーライド（`design/detail/inputs/tables/corrections.yaml`）の `set` は `any` で、`detail-tables` は `$validate` を持たないので、型の誤り（例 `notNull: maybe`）と存在しない参照先（例 `sqlType: SQL-nothing`）を、
      生成の定義のエラーとして止めるのは、ここだけである。`generate` は作る文書も検証するので、同じ指摘は `issues` にも出るが、そのエラーは `--allow-errors` で書ける。ここで止めたものは書けない。
      この違いを残すかどうかは判断が要るので、検査を削除せずに残した（`TodosSystemDocumentsTest` が 2 つの例でチェックする）。
      （ステップ 6-3 で、テーブルへのオーバーライドは `design/detail/inputs/decisions.yaml` に移り、`set` のキーは入力バリデーションが絞るようになった。値の型と参照先を止めるのは、いまもここである。）
    - 出力 `design/detail/composed/review.yaml` は、確定した文書と入力の一覧（`documents`・`inputs`。どちらも空だった）をやめ、検証したファイルの一覧（`validated`）だけにした。スキーマ `system-review` もその形にした。
      全体レビューのダッシュボード（ビュー `system-review`）は変えていない。
  - 参照元の無い定義を削除した: 入力ビュー `application-basic-field-input`・`physical-columns-input`・`basic-model-transitions`、スキーマ `basic-ledger`（区分参照の型。使う定義が無い）・`system-derived`（`derived/documents/` の文書の形。該当するファイルが無い）。
    ビュー `sql-type-map`（型対応表を論理型の値と並べて見るビュー）は、変換定義は読まないが、YDE のマニュアル（`docs/manual/views.md`）が実例として参照しているので残した。
  - 変換定義に直接書いていたレコードの ID を、`$format` で組み立てる形にした（`basic-errors` の `ERK-`、`basic-messages` の `MSG-error.token`・`MSG-error.unexpected`、`detail-error-handling` の `EXC-`、`detail-screen-styles` の `CSS-`、`application-output-plan` の `OUTPUT-`）。
    ID の文字で検索したときに、定義の文書がレコードと一緒に見つからないようにするため。生成するファイルの ID（`SYS-…`・`APP-…`・`CMP-…`・`DRV-…`）は、直接書いたままである。出力は変わらない。
  - 削除・整理したテスト: `TodosSystemDocumentsTest` の「ドキュメント形式で無くなった種類へのオーバーライドと指定と追加は確定前に止める」（削除した仕組みだけをチェックしていた）を削除した。
    中間ファイルを読んでいた確認（`TodosSysdevTest`・`TodosSystemDocumentsTest`）は、同じ値を、画面コンポーネントと Controller のレコードから読む形にした。
  - 残る生成物（`design/**/final/**`・プログラム設計）と `app/` は、変更前と同じ。変わった生成物は `review.yaml` だけ。
  - [設計書の確定と全体レビュー](design-document-migration-plan.md)（ドキュメント形式の仕組みの計画書）は、役目を終えたので、何が何に置き換わったかの記録に整理した。
  - ステップ 4 のタスク 34 件は、すべて済んだ（[移行の進み具合](design-progress.html)。タスク 99 件のうち 67 件。残りはステップ 5 の 15 件とステップ 6 の 17 件）。

### ステップ 5 で決まったこと・変えたこと（2026-11-29〜）

オーナーの確認済み:

- 型（`TYP-`）の制約と、項目（`FLD-`）の型の変更は、オーバーライドをやめて業務モデルを直す。
- `ENT-`・`FLD-`・`CLS-` の名称と説明、`FLD-` の値の制約は、レコードへ直接適用して残す。
- `basic-final` は検証だけにする。
- 変換定義は `basic-types`・`basic-classes`・`basic-entities` の 3 本のままにする（1 本に統合するかは、後で検討する。devtrack UX-388）。
- エンティティの並び順がファイル名順になる場合は、`ENT-` に `seq` を持たせる。

進めたこと:

- 5-1 基本設計の操作と画面が、オーバーライド適用後の業務モデル（`system-model`）を読まないようにして、`system-model` を削除した（2026-11-29）。
  - `basic-operations` は、業務モデルの操作（`actions`）を直接読む（`$of: model`。`basic-queries`・`basic-rules`・`basic-states` と同じ書き方）。
  - `basic-screens` は、ダッシュボード・たどれる範囲（`reach`）・エンティティの側面の項目を、業務モデルから直接読む。
    詳細画面の名称（「{名称}詳細」）に使うエンティティの名称は、確定したエンティティのレコード（ビュー `basic-model-entities`。`ENT-` の `label`）から取得する。`ENT-` の名称のオーバーライドは、変更前と同じく画面まで反映される。
  - `system-final` は、`scope` を書かない形にした。検証（`$validate`）に渡すスキーマ原文とビュー定義を、設計と業務モデルの両方について `model` から得る。
    - 先に、業務モデルのスキーマとビュー定義を渡さない形を試したが、成立しなかった。基本設計のレコードの `source`（エンティティ・項目・型）と `operations[].action` は業務モデルの要素への参照なので、
      業務モデルのスキーマが無いと「参照を解決できません」で止まる。`scope: design` のままだと、設計のスキーマしか読めない。
    - 検証に渡すビュー定義は、業務モデルのものに加えて、設計のものも入る（`model` の `viewDefinitions` をそのまま渡す）。スキーマ `design-coverage` を除くのは、変更前と同じ。
    - 検査は弱くなっていない。テーブルへのオーバーライドの型の誤り（`notNull: maybe`）と存在しない参照先（`sqlType: SQL-nothing`）は、変更前と同じエラーで生成が止まる（作業用コピーで実行して確認）。
  - 削除したもの: 変換定義 `system-model`、スキーマ `system-model`、入力ビュー `system-model-input`、生成物 `design/basic/composed/documents/model.yaml`。変換定義は 54 → 53 本。
  - 既存挙動の変更: 型（`TYP-`）の制約へのオーバーライド（例 `TYP-common.文章` の `maxLength`）が、操作の入力（`PRM-`）の制約に届かなくなった
    （変更前は、オーバーライド適用後の業務モデルを通して届き、処理フロー・Form まで変わっていた）。型のレコード・エンティティの項目・テーブルには、これまで通り届く。
    型の制約は、オーバーライドではなく業務モデルを直す（上の「オーナーの確認済み」）。型へのオーバーライドを入力として受け付けない形にするのは、ステップ 5 の残りのグループで行う。いまオーバーライドは 0 件なので、出力は変わらない。
  - 残る生成物（`design/basic/final/**`・`design/detail/final/**`・`review.yaml`）と `app/` は、変更前と同じ。
  - 調べたこと（後のグループのため）: ビュー `basic-model-entities`（`order: {schemaId: basic-entity-list}`）の行の順は、複数ファイルに分けると、ファイルのパスの文字の順（その中では文書の中の順）になる。
    エンティティごとのファイル（`entities/<エンティティ>.yaml`）に分けると `category`・`tag`・`todo-task`・`todo` の順になり、いまの順（`category`・`tag`・`todo`・`todo-task`）と変わる。
    いまの順を保つには、`ENT-` に `seq` を持たせて、ビューの `order` を `path: seq` にする。
  - [移行の進み具合](design-progress.html): タスク 99 件のうち 70 件（ステップ 5 は 15 件のうち 3 件）。
- `system-final` を `scope: design` に戻した（2026-11-29）。YDE 本体に、`$validate` のキー `scopes` を追加したため（検証にだけ、書いたスコープのスキーマとビュー定義を追加する）。
  - `$validate` に `scopes: [business]` を書き、`model` から業務モデルのスキーマ原文とビュー定義を取り出す処理を外した。`schemas` には、設計のスキーマ原文（`design-coverage` を除く）だけを渡す。
  - `scope` が `design` なので、`model` には設計のスキーマしか現れない。業務モデルのスキーマは検証にしか使えず、導出には使えない（各段は 1 つ前の段だけを読む、を崩さない）。
  - 検証に渡すビュー定義は、業務モデルのものだけになった（5-1 では設計のものも入っていた）。検証する 4 ファイルは設計のビューを参照しないので、結果は変わらない。
  - 生成物は変更前と同じ（`review.yaml` も同じ）。テーブルへのオーバーライドの型の誤り（`notNull: maybe`）は、変更前と同じエラーで生成が止まる（作業用コピーで実行して確認）。
  - `basic-final` は変えていない（次に作り直す）。
- 変換定義の規則を、規則ライブラリで共有し始めた（2026-11-29）。YDE 本体に、規則だけを持つ定義（`kind: library`）と、取り込む `uses` を追加したため（devtrack UX-384 の解決。ADR-0043）。
  - Service のプログラム設計 4 本（`application-service-inputs`・`application-service-bindings`・`application-service-programs`・`application-process-gate`）に同じ文面であった入力アダプタ
    （`process-document` ほか、ID で 12 個の規則。335 行 × 4 本）を、規則ライブラリ `process-records`（`.yde/transforms/design/detail/lib-process-records.yaml`）に移した。4 本は `uses: [process-records]` で取り込む。
  - 移したのは、4 本で ID と本文が完全に同じ規則だけ。同じ ID で本文が違う規則（`operation`・`call`・`step`・`operation-ready`）と、ほかの定義とも共通の小さな規則（`first`・`validated`）は、各定義に残した
    （取り込んだ規則と同じ ID の規則を定義に書くとエラーになるので、移す規則と同じ ID の規則は、4 本に残していない）。
  - 規則ライブラリは変換定義に数えない（文書を作らない）。変換定義は 53 本のまま。4 本とライブラリの合計は 7,616 行から 6,627 行になった。
  - `design-map.py` は、規則ライブラリを変換定義に数えず、`uses` で取り込んだ変換定義が、ライブラリの規則の読むビューと出力先も読む・作るものとして扱う。図 5 枚は変更前と同じ。
  - 生成物（`design/**`）と `app/` は、変更前と同じ。
  - 残りの重複（画面コンポーネント 3 本・Web のプログラム設計・詳細設計のオーバーライドの適用・`basic-type-candidates` と `basic-entity-candidates`・`first` と `validated`）は、後のステップで移す。
- 5-2 基本設計の型・区分・エンティティを、業務モデルと人が書く入力から直接作る形にした（2026-11-30）。
  - 変換定義は 3 本のまま（ID と、下流の `dependsOn` は変えていない）。3 本とも、古い多段のパイプライン（`basic-derived` 〜 `basic-field-model`・候補 2 本）と中間ファイル（`composed/`・`derived/`）を読まない。
    - `basic-types`（12 → 245 行。`scope: business`）: 業務モデルの名前付きの型（`types`）と、項目が使う組込み型から、型のレコード（`TYP-`）を作る。
    - `basic-classes`（12 → 130 行）: 追加（`ADD-` の `kind: class`）から、区分のレコード（`CLS-`）を作る。区分の名前の重複は `$compose` の `keySpace` が止める。
    - `basic-entities`（13 → 1,187 行。`scope: business`）: 業務モデルのエンティティ型と操作から、エンティティ・項目・操作・書込のレコードを作る。
      側面の間の一致の検査（`agreement`）、項目へのオーバーライドの適用、方式（区分の割当 `entity-class`・同時更新の版 `optimistic-lock`）の適用、根拠（`origins`）も、この 1 本で行う。
    - 宣言の対応付け（`basic-targets` がファイルにしていた、設計項目の ID と業務モデルの宣言の対応）は、定義の中の規則にした（`target-field`・`target-children`。ファイルにしない）。
  - 共有する規則は、規則ライブラリ `basic-values`（`.yde/transforms/design/basic/lib-basic-values.yaml`。1,092 行）に置き、3 本が `uses: [basic-values]` で取り込む。
    - 値を組み立てる規則（`type-ref`・`value`・`field`・`field-with-value`。候補 2 本に同じ文面であった約 460 行）、宣言の対応付け（`target-field`・`target-children`）、
      確定（`complete`・`complete-composed`・`children`。名称・説明・区分のオーバーライドの適用と根拠）、オーバーライドの取得（`override-set`・`first-of`）、エラーで止める規則（`reject`）。
    - `reject` は、文面の配列を受け取り、空でなければ、その文面のエラーで生成を止めていた。変換のひな型に「エラーにする」指示が無かったので、必ず失敗する検査（`$validate` とその場に書いたスキーマ）で止めていた。
      本体に `$fail` と `checks` が入ったので、下の「5-2 のレビューの指摘の修正」で置き換えた。
  - `basic-final`（728 → 83 行。`scope: design`）は、検証だけにした。3 本に依存し、3 種のレコードをビューで読んで、設計のスキーマと、`$validate` の `scopes: [business]` で追加した業務モデルのスキーマ・ビュー定義で検証する（`system-final` と同じ形）。
    人が書くオーバーライドと方式の指定の対象（`target`）が、確定したレコードへの参照として解決できることも、ここで検証する（スキーマ `basic-final-gate`）。
    - 出力 `design/basic/composed/final.yaml` は、レコードのコピー（4,039 行）をやめ、検証したファイルの一覧（`validated`。7 行）にした。スキーマ `basic-final` もその形にした。読むビュー `basic-final-input` は、参照元が無くなったので削除した。
  - 入力エラーを止める場所を、確定前の検査（`basic-final`）から、入力バリデーションと、適用する変換定義に移した。3 本は `basic-final` に依存しないので、部分生成（例 `generate <ws> detail-tables`）でも止まる。
    - `basic-document-input-gate`（49 → 149 行）: 型・区分・エンティティへの入力（`corrections*.yaml`・`additions*.yaml`）のスキーマ検証と、受け付ける範囲の検査（スキーマ `basic-entity-input-gate`。新規）を追加した。
      受け付けない属性・知らない方式・区分以外の追加は、入力の ID・対象・属性を示したエラーになる。3 本は、この定義に依存する。
    - 存在しない対象・同じ対象への異なる値のオーバーライド・区分の名前の重複・作っていない区分の割当は、3 本の `$compose` が止める。
    - 業務モデルの制約より緩い値（`maxLength` を大きくするなど）へのオーバーライドは、`basic-entities` の検査（`reject`）が止める（変更前は、解決し直すときの型の規則が止めていた）。
  - オーバーライドできる範囲を絞った（既存挙動の変更）。
    - 受け付ける: エンティティ（`ENT-`）の `label`・`description`・`entityClass`、区分（`CLS-`）と操作（`OPS-`）の `label`・`description`、
      項目（`FLD-`）の `label`・`description`・`required`・`default`・`minLength`・`maxLength`・`pattern`・`format`・`min`・`max`・`unique`。レコードへ直接適用する（業務スキーマの原文を変えて解決し直さない）。
    - 受け付けない: 型（`TYP-`）へのオーバーライド（制約も説明も）、型の中の項目（`FLD-<スキーマ>.<型名>.…`）へのオーバーライド、項目の型・基底の種類・選択肢（`type`・`base`・`values`）の変更、書込（`CRUD-`）へのオーバーライド。業務モデルを直す。
      型の中の項目を受け付けないのは、型の定義の一部であり、レコードへ直接適用すると、その型を使うエンティティの項目に届かないため。
    - 型から継承した選択肢（`cases`）の中の項目は、変更前は適用できずに生成が止まっていた。レコードには 1 件ずつあるので、直接適用できるようになった。
    - 形（`pattern`）のオーバーライドは、型の形に追加する（変更前と同じ）。`unique: false` は、指定を外す（変更前と同じ）。
  - 型・区分・エンティティのレコード（`types.yaml`・`classes.yaml`・`entities.yaml`）は、変更前とバイト単位で同じ。残る生成物（`design/basic/final/**`・`design/detail/final/**`）と `app/` も同じ。変わった生成物は `composed/final.yaml` だけ。
  - 作業用コピーで、変更前の定義と同じ入力を試して比べた。名称・説明・値の制約のオーバーライド、区分の割当の変更、`optimistic-lock` を外した場合、区分の追加は、変更前と同じ結果（下流のテーブル・画面・メッセージまで）になる。
  - 古いパイプライン（変換定義 10 本・中間ファイル 10 本・そのスキーマとビュー）は、参照元が無いまま残っている（互いに読むだけで、生成され続ける）。次のステップ（5-3）で削除する。
    古いパイプラインだけを検証しているテスト（`TodosDesignTargetsTest`・`TodosSchemaInputsTest`・`TodosDesignCompositionTest`・`TodosDesignGenerationTest` ほか）も、そのときに削除する。
  - 変換定義は 53 本のまま（規則ライブラリは 2 本）。[移行の進み具合](design-progress.html): タスク 99 件のうち 71 件（ステップ 5 は 15 件のうち 4 件）。
- 5-2 のレビューの指摘の修正（2026-11-30）。古いパイプラインを削除しても、不正な入力が今までどおり止まるようにした。生成物（`design/**`）と `app/` は変わらない。
  - 入力エラーの検査を、本体の `$fail`（文面を指定して止める）と `checks`（`build` の前に評価する検査）に置き換えた。
    - 規則ライブラリの `reject` を削除した。エラーは「定義 ID: 文面」だけになり、前置き（`$validate: 検査に失敗しました／rejected-inputs.yaml:[rejected, 0]:`）と後置き（`— 受け付けない入力`）が付かない。
    - 規則へ「評価させるためだけ」に渡していた引数（`accepted`・`requested`・`agreed`・`narrowed`）を、3 本の `checks` に移した。`$compose` で止めるエラーは、頭が「定義 ID.checks:」になる。
    - `basic-classes` の `scope: business` を外した（業務モデルを読まない。出力と、系譜の読み取りは変わらない）。
    - 項目（`FLD-`）の名称・説明のオーバーライドの適用を、値を組み立てる規則（`value`）の 1 か所にした（`complete` との二重の適用をやめた。出力は変わらない）。
  - `basic-entities` の検査に、項目の値の制約のオーバーライドの検証を追加した（既存挙動の変更。新しく止まる入力）。古いパイプラインでは、業務スキーマを解決し直すとき（`basic-field-model` の `$schemaModel`）に止まっていた入力で、
    5-2 の時点では、全体の生成は古い `basic-field-model` が止めていたが、部分生成（`detail-tables`）では通り、テーブルまで届いていた。
    - 基底の種類に合わない属性（`minLength`・`maxLength` は string、`min`・`max` は int・number、`format` は int・number・date・time・datetime、`unique` は array、`pattern` は string・id・ref・file・date・time・datetime）。
    - 適用後に `minLength` が `maxLength` を、`min` が `max` を超える範囲（別々のオーバーライドが書いた値も、合成した結果で比べる）。
    - 正規表現として読めない `pattern`。変換の条件では検査できないので、オーバーライドごとに、その形を持つ項目 1 つのスキーマを組み立てて `$validate` に渡す。
    - 緩める指定の文面を、実装に合わせた（狭めるだけなのは、文字数と数の範囲。`required: false`・`unique: false` は受け付ける）。4 つの属性の繰り返しは、規則（`loosened`）にまとめた。
  - 方式の指定の検査を、入力バリデーション（スキーマ `basic-entity-input-gate`）に追加した（既存挙動の変更。新しく止まる入力）。
    - `optimistic-lock` の対象が区分（`CLS-`）でない指定。変更前は、エラーにならず、何も追加されないまま、根拠（`origins`）にだけ残っていた。存在しない対象（例 `FLD-nothing.x`）は、部分生成では止まっていなかった。
    - 方式に必須の設定が無い指定（`entity-class` の `settings.entityClass`、`optimistic-lock` の `settings.key`・`settings.label`）。変更前は、`$compose` の読めないエラーになっていた。
  - オーバーライドの `entityClass` で、作っていない区分を割り当てた指定は、`basic-entities` の検査（`$compose`）が止める（変更前は、部分生成では、作る文書の検証エラーにしかならなかった）。
  - `basic-operations` に検査を追加した（既存挙動の変更。新しく止まる入力）。入力を項目へ直接書く効果で、入力（`PRM-`）の `minLength`・`maxLength`・`min`・`max` が、書き込み先の項目（`FLD-`）のレコードより緩ければ止める。
    - 項目の値の制約のオーバーライドは、操作の入力に届かない。項目だけを狭めると（例 `FLD-todo.title` に `maxLength: 60`）、Form が通した 61〜100 文字の値が、VARCHAR(60) の INSERT で失敗する組み合わせになっていた。
    - エラーの文面が、狭める入力と値を示す（操作へのオーバーライド `design/basic/inputs/operations/corrections.yaml` で、同じ値に狭める）。オーバーライドの無い現状では、該当する組は無い。
    - この検査は、`basic-operations` に依存しない部分生成（`detail-tables`）では実行されない。
  - 行数: `basic-types` 245 → 239、`basic-classes` 130 → 133、`basic-entities` 1,187 → 1,527、`lib-basic-values.yaml` 1,092 → 1,082、`basic-operations` 1,067 → 1,389、`basic-document-input-gate` 149 → 171。
  - テスト: `TodosFieldCorrectionsTest` に 3 件を追加（基底の種類・範囲・正規表現の 6 入力が、古いパイプラインを削除した部分生成でも止まる。操作の名称と区分のオーバーライド。操作の入力の検査）。
    既存の止まるテストに、緩める指定の `minLength`・`min`・`max` と、エラーの文面の形（前置きと後置きが無いこと）を追加した。
    `TodosEntityFoundationTest` の「受け付けない入力…」に、方式の指定の 5 入力と、オーバーライドでの区分の割当を追加した。
- 5-3 の前の調査と対応（2026-11-30）。古いパイプラインだけが止めていた入力が、もう 1 つあった。書式として読めない `format` のオーバーライドである（既存挙動の変更。部分生成で新しく止まる入力）。
  - 調査: 作業用コピーで、date の項目 `FLD-todo.due_on` に `format: 'yyyy-bb'`（`DateTimeFormatter` が読めないパターン）を書くと、全体の生成は、古い `basic-field-model` の `$schemaModel` が
    「format が日付の形（DateTimeFormatter）として読めません」で止めていた。新しい 3 本と `basic-final` は通していた（`format` の値は文字なので、スキーマ検証では止まらない）。古いパイプラインを削除すると、全体の生成でも通る状態だった。
    基底の種類として読める書式（例 `zzz`・`yyyy/MM/dd`）は、古いパイプラインでも通る。
  - 対応: `basic-entities` の検査に、規則 `valid-formats` を追加した。`valid-patterns` と同じ方式で、`format` をオーバーライドした項目（`FLD-`）ごとに、対象の項目と同じ基底の種類で、その書式を持つ項目 1 つのスキーマを組み立てて `$validate` に渡す
    （int・number は `DecimalFormat`、date・time・datetime は `DateTimeFormatter` として、スキーマの定義の検査が検証する）。
    エラーは「basic-entities.checks: $validate: スキーマを解決できません」で、項目の名前にオーバーライドの ID と対象が出る（例 `オーバーライド COR-900（対象 FLD-todo.due_on）の format`）。
    `format` を書けない基底の種類は、これまでどおり `$fail` が止める。
  - 生成物は変わらない（オーバーライドは 0 件）。`basic-entities` は 1,527 → 1,608 行。テスト: `TodosFieldCorrectionsTest` に 1 件を追加（日付と数の読めない書式が止まり、読める書式はレコードに入る）。
- 5-3 古い多段のパイプラインを削除した（2026-11-30）。5-2 で参照元が無くなった、変換定義・中間ファイル・スキーマ・ビューである。残る生成物（`design/basic/final/**`・`design/detail/**`）と `app/` は変わらない。
  - 削除したもの:
    - 変換定義 10 本（2,505 行）: `basic-derived`・`basic-targets`・`basic-descriptions`・`basic-type-changes`・`basic-type-model`・`basic-field-uses`・`basic-field-changes`・`basic-field-model`・`basic-entity-candidates`・`basic-type-candidates`。
    - 中間ファイル 10 本（約 33,000 行）: `design/basic/derived/` の 2 本（`model.yaml`・`targets.yaml`。フォルダも無くなった）と、`design/basic/composed/` の 8 本
      （`descriptions`・`type-changes`・`type-model`・`field-uses`・`field-changes`・`field-model`・`entity-candidates`・`type-candidates`）。
    - スキーマ 11 本: 上の 10 本の出力のスキーマと、業務モデルをコピーしたファイルの形（`basic-derived-model`）。
    - ビュー 14 本: 中間ファイルを読む入力ビュー 9 本（`basic-*-input`）と、中間結果を見るレビュー用ビュー 5 本
      （`basic-derived-descriptions`・`basic-derived-targets`・`basic-composed-descriptions`・`basic-field-model-review`・`basic-type-model-review`）。
  - 残したもの:
    - `design/basic/composed/` には、検証結果の 2 本が残る（`final.yaml`＝`basic-final` が検証したファイルの一覧、`documents/input-check.yaml`＝入力バリデーションの結果）。詳細設計の `composed/` と同じ使い方である。
    - スキーマ `basic-design-contract`・`basic-design-values`（人が書く入力と、確定したレコードの形）。追加（`ADD-`）の形は、区分以外（エンティティ・型・項目・操作）の候補の形も持ったままである
      （入力バリデーションが、区分以外の追加を止める）。規則が展開した候補の形（`展開した候補`）は、今回より前から、使う定義が無い（次に接続する方式の展開のための形。`TodosDesignContractTest` が形を検証している）。
    - 規則ライブラリ `basic-values` の規則と、残るビューに、参照元が無くなったものは無い（機械的に検索して確認した）。
  - 既存挙動の変更（1 件）: 違う型の名前から同じ ID ができる業務モデル（例 `alpha#beta.item` と `alpha.beta#item` は、どちらも `TYP-alpha.beta.item`）は、止まり方が変わった。
    - 変更前の全体の生成は、古いパイプラインの `$compose`（`basic-descriptions`・`basic-type-changes`）が「生成対象「TYP-alpha.beta.item」が重複しています」という生成の定義のエラーで止めていた。
    - 変更後は、`basic-types` が同じ ID のレコードを 2 件作り、作る文書の検証が「ID「TYP-alpha.beta.item」がこの文書内で重複しています」というエラーにする。
      CLI の `generate --apply` は書かないが、`--allow-errors` を付ければ書ける。部分生成は、5-2 からこの形だった。
      `basic-final` の `$validate` がこの重複を検出しないのは、ビューの行（ID ごとに 1 行）から文書を組み立て直すので、同じ ID の型のレコードが 1 件しか検証に入らないためである
      （1 つのレコードの中の項目の ID の重複は、`basic-final` が検出する。当初ここに書いた「文書の中の ID の重複を検査しない」は不正確だった）。
    - → 下の「5-3 のレビューの指摘の修正」で、`basic-types` と `basic-entities` の検査（`checks`）に ID の重複の検査を追加し、生成の定義のエラーに戻した。
  - 削除後も、下に挙げた不正な入力は止まる。作業用コピーで、全体の生成と部分生成（`generate <ws> detail-tables --apply`）の両方を実行して確認した
    （この時点では、`unique` の値の形と、項目の ID の重複の検査が失われていた。下の「5-3 のレビューの指摘の修正」で追加した）。
    - 基底の種類に合わない属性（date の項目に `maxLength`、string の項目に `min`・`format`・`unique`）、読めない正規表現と書式、逆転した範囲（`minLength: 150`）、型より緩い値（`maxLength: 200`）、
      存在しない対象（`FLD-nothing.x`）、作っていない区分の割当（`entityClass: CLS-nothing`）。どれも `basic-entities` の検査のエラーで、何も書かない。
  - テスト（`app-core`）:
    - 削除した 5 クラス（18 件）: `TodosDesignTargetsTest`・`TodosSchemaInputsTest`・`TodosDesignCompositionTest`・`TodosDesignGenerationTest`・`TodosTypeCorrectionsTest`。
      古い中間ファイルの形と、業務スキーマの原文を変えて解決し直す方式（`$compose` → `$schemaModel`）を検証していた。この方式そのものは、本体のテスト（`TermCompositionTest`・`TransformCompositionTest`・`SchemaModelsTest`・`SchemaUsesTest`）が検証している。
    - 一部を削除: `TodosFieldCorrectionsTest` の古いパイプラインのテスト 1 件と入力の組み立て、`TodosDesignContractTest` の業務モデルをコピーしたファイルの形のテスト 2 件。
    - 新しい定義に対するテストとして移したもの（4 件）:
      側面の間で説明が違う項目は止まり、オーバーライドで採用した説明と元の宣言が根拠に残る・異なる説明のオーバーライド同士は競合で止まる（`TodosFieldCorrectionsTest`。`TodosDesignTargetsTest` から）、
      前回の生成物に対象が残っていても、今回消えた項目へのオーバーライドは止まる（`TodosFieldCorrectionsTest`。`TodosDesignTargetsTest`・`TodosDesignGenerationTest` から）、
      共通型と同じ値の明記も、継承と区別して根拠に残す（`TodosEntityFoundationTest`。業務モデルをコピーしたファイルで検証していたテストを、レコードの根拠で検証する形にした）、
      違う型の名前から同じ ID ができても、1 つにまとめない（`TodosEntityFoundationTest`。上の「既存挙動の変更」の形を検証する。下の修正で、生成の定義のエラーで止まることを検証する形に変えた）。
    - 「古い 10 本を削除したコピーで…」という前提のテストは、前提を外して普通のテストにした。`TodosEntityFoundationTest` に、`design/basic/derived/` が無いことと、`composed/` の中身が検証結果だけであることの検証を追加した。
    - `app-core/build.gradle.kts` の `sampleTest` の対象から、削除した 5 クラスを外した。機能索引（devtrack の C-21）のテストの一覧も合わせた。
  - 依存マップ: `scripts/design-map.json` から、古い変換定義・中間ファイル・ビューの項目（エンティティ定義書の箱の変換定義 10 本と ID の型 3 つ、目指す形への対応のグループ 4 つ）を外し、注記を現状に合わせた。
    タスクの定義は残した（済んだかどうかは、変換定義が無いことから計算する）。ファイル単位の生成グラフの箱の種類から、該当するファイルが無くなった「導出（derived/）」を外し（`scripts/design-map.py` とひな形）、
    `composed/` の呼び名を「検証結果」にした。5 枚を作り直した。README の表の箱の数（33・58・42・57）も、いまの数に直した（以前から古い数のままだった）。
  - 変換定義は 53 → 43 本（規則ライブラリは 2 本）。設計のスキーマは 74 → 63、ビューは 161 → 147。[移行の進み具合](design-progress.html): タスク 99 件のうち 81 件（ステップ 5 は 15 件のうち 14 件。残りは、エンティティごとのファイルに分けるタスク）。
    無くすもの「オーバーライドを適用する中間結果と、オーバーライド後の業務モデル」は 10 件すべて済み。
- 5-3 のレビューの指摘の修正（2026-11-30）。削除で失われていた検査を追加し、5-2 から残っていた `unique` の適用の不具合を直した。変えたのは、サンプルの定義・スキーマ・ビュー・テスト・文書だけである（本体は変えていない）。
  生成物（`design/**`・`app/`）は変わらない（オーバーライドは 0 件）。有効なオーバーライドの結果も、`unique` のキーの一覧の適用を除いて、変更前と同じである（作業用コピーで、変更前の定義と変更後の定義の `design/**` を比べた）。
  - `unique` の値の形の検査（削除で失われていた。古いパイプラインでは `$schemaModel` が止めていた）。`basic-entities` の検査に、規則 `valid-uniques` を追加した。
    `valid-formats` と同じ方式で、`unique` をオーバーライドした項目（`FLD-`）ごとに、対象の項目と同じ要素の形（要素の基底の種類と、要素の項目のキー。要素がエンティティなら、そのエンティティの項目のキー）を持つ配列の項目 1 つのスキーマを組み立てて、`$validate` に渡す。
    次の入力が、全体の生成でも部分生成でも止まる: 要素が参照の配列（`FLD-todo.tags`）にキーの一覧、要素が object の配列（`FLD-todo.comments`）に要素の項目に無いキーと `true`、要素がエンティティの配列（`FLD-todo.tasks`）に `true`。
    `true`・`false`・キーの一覧のどれでもない値（`unique: abc`・`unique: []`）は、`$fail` が、オーバーライドの ID と対象を示して止める。
    - 変更前は、`FLD-todo.tags` に `unique: [name]` を書くと `errors: []` で適用され、レコードから `unique: true` が消えて、テーブルの一意インデックス `IDX-ux_todo_tags_tag_id` が削除されていた。
  - 配列で書いた `unique` の適用（5-2 からの不具合）。規則ライブラリ `basic-values` の規則 `value` が、`unique` を `notEquals: false` で判定していた。変換の条件の `notEquals` は、スカラーの値でだけ成り立つので、
    キーの一覧（配列）では条件が成り立たず、`unique` のキーごと出力されなかった（オーバーライドは `origins` にだけ残り、業務モデルの `unique` も外れた）。
    条件に、配列の場合の分岐（`unique[0]` があるか）を追加した（`value` の `unique` と、`attributeStates.unique`）。`FLD-todo.comments` に `unique: [body]` を書くと、レコードに `unique: [body]` が入り、
    テーブルに `IDX-ux_todo_comments_body`（todo_id・body）ができる。5-2 の前（コミット `4e2d9ef`）と同じ結果である（テーブルの項目は同じ文字、エンティティのレコードは同じ値）。
    同じ原因（スカラーでない値に `equals`・`notEquals`・`oneOf` を使う条件）は、基本設計の定義 6 本と規則ライブラリの中では、この 2 か所だけだった。
  - ID の重複の検査（削除で失われていた。古いパイプラインでは `basic-descriptions` の `$compose` が止めていた）。規則ライブラリに、レコードと子のレコードの ID を集める規則 `record-ids` と、同じ ID を探す規則 `duplicate-ids` を追加した。
    `basic-types` の検査は型と型の中の項目のレコードを、`basic-entities` の検査はエンティティ・項目・操作・書込のレコードと、型のレコード（`basic-types` が作ったもの）を調べ、同じ ID が 2 件以上あれば `$fail` で止める。
    文面は、ID と、重なった場所を示す（例 `basic-entities: ID「FLD-extra.part.note」のレコードが、2 つ以上できます（エンティティ extra（FLD-extra.part の項目 note）と、型 extra#part（TYP-extra.part の項目 note））。…`）。
    - 型: `alpha#beta.item` と `alpha.beta#item`（どちらも `TYP-alpha.beta.item`）。変更前は、作る文書の検証エラーだけだった（上の「既存挙動の変更」）。
    - 型の中の項目とエンティティの項目: スキーマ `extra` の型 `part` の項目 `note` と、エンティティ型 `extra` の項目 `part` の子 `note`（どちらも `FLD-extra.part.note`）。変更前は、どこでも検出されなかった
      （`types.yaml` と `entities.yaml` の両方に同じ ID ができ、`validate` も指摘しなかった）。
    - エンティティの中: object の項目 `x` の子 `y` と、キー `x.y` の項目。変更前は、全体の生成では `basic-final` が止め、部分生成では作る文書の検証エラーだけだった。
    - `basic-types` は、型のレコードを作る部分を規則 `candidates` に移した（検査と `build` の両方から呼ぶため。出力は同じ）。
  - `default` の検査（削除前から無かった）。`basic-entities` の検査に、規則 `valid-defaults` を追加した。対象の項目と同じ基底の種類と選択肢を持つ項目 1 つのスキーマと、その項目に初期値を入れた文書を組み立てて、`$validate` に渡す。
    選択肢に無い値（`FLD-todo.status` に `default: NOPE`）と、基底の種類に合わない値（`FLD-todo.due_on` に `default: abc`）が止まる。本体のスキーマの定義の検査は `default` を見ないので、文書の値として検証する形にした。
    検証するのは、値がスカラーの基底の種類（string・int・number・boolean・date・time・datetime・enum）だけである。
  - 入力バリデーション（`basic-document-input-gate`）:
    - 同じ ID の入力（`COR-`・`SPC-`・`ADD-`）を止める。入力ビューの行は ID ごとに 1 つなので、変更前は、同じ ID の入力の 1 つだけが読まれ、残りは検証も適用もされなかった。
      入力ビュー 3 本に、同じ ID の入力の数の列（`occurrences`。値の式 `occurrenceCount`）を追加し、定義の `checks` の `$fail` が、2 以上を止める。
    - 方式の指定の組み合わせを、`checks` の `$fail` で止める: 同じエンティティへの区分の割当（`entity-class`）が 2 つ以上（変更前は、同じ区分なら版の項目が 2 回追加され、`basic-final` の「ID が重複」で止まっていた）、
      同じ区分への同じキーの版（`optimistic-lock`）が 2 つ以上。文面は、両方の指定の ID を示す。
      - → 下の「5-3 のレビューの指摘の修正と 5-4 に対する、レビューの指摘の修正」で、キーが違っても止める形にした。
    - スキーマ `basic-entity-input-gate` に、空の名称（`label: ''`）と、同時更新の版の未対応の設定（`key`・`label` 以外）の条件を追加した。
  - `basic-entities` の検査のそのほか:
    - 版の項目のキー（`optimistic-lock` の `settings.key`）が、追加先のエンティティの項目のキーと同じ指定を、指定の ID と項目を示して止める（変更前は、`basic-final` の「ID が重複」で止まり、原因の指定が分からなかった）。
    - 割り当てた区分の検査（`assigned-classes`）を、対象の検査（`requested-records`）と分け、区分のレコードだけを候補にした。区分でない ID の割当（`settings.entityClass: ENT-todo`）が、部分生成でも止まる。
    - 側面の間の値の比較（`agreement`）を、属性ごとの候補にした。エラーの文面に、違う属性が出る（`「FLD-todo.id」の 側面ごとの値.description に異なる規則の既定値 があります（根拠: todo-detail、todo-list）`）。
      片方の側面にだけある属性も、違いとして止まる（変更前と同じ）。
  - 直していないもの:
    - `valid-patterns`・`valid-formats`・`valid-uniques` のエラーの先頭の `0.yaml [root.…]` は、本体が、渡したスキーマに付ける仮の場所で、定義からは変えられない。
    - 区分をオーバーライド（`entityClass`）で割り当てたエンティティには、版の項目が追加されない（5-2 より前からの動作）。制限として `entity-generation-contract.md` に書いた。
    - 要素がエンティティの配列（`FLD-todo.tasks`）の `unique` のキーの一覧は、レコードには入るが、子エンティティのテーブルに一意インデックスは作られない（5-2 より前からの動作）。
  - 過去のコミットメッセージの訂正: ステップ 5-3 のコミット（`a286f42`）の「ほかの不正な入力は、今までどおり止まる」と、5-2 のレビューの指摘の修正のコミット（`566ca1d`）の
    「古い多段のパイプラインを削除しても、不正な入力が今までどおり止まる」は、`unique` の値の形と、項目の ID の重複については事実と違った。
  - 定義の行数: `basic-entities` 1,608 → 2,097、`basic-values` 1,082 → 1,186、`basic-types` 239 → 265、`basic-document-input-gate` 171 → 273、`basic-final` 83 → 85（説明だけ）、スキーマ `basic-entity-input-gate` 151 → 164。
    検査が、エンティティのレコードの候補をもう 1 回評価する（`checks` で 2 回、`build` で 1 回）。全体の生成の時間は、計測で約 15.4 秒 → 約 15.9 秒（CLI の起動を含む。ばらつきの範囲）。
  - 依存マップ: ファイル単位の生成グラフ（`design-file-graph.html`）で、`types.yaml` から `basic-entities` への線が「順序だけ」から「読む」に変わった（ID の重複の検査が、型のレコードを読むため）。箱の数は変わらない。
  - テスト: `TodosFieldCorrectionsTest` に 3 件を追加（`unique` の 5 入力が全体の生成と部分生成で止まる、`unique` の `true` とキーの一覧の適用とテーブルの一意インデックス、`default` の検査）。
    側面の間の違いのテストは、違う属性が文面に出ることを検証する。`TodosEntityFoundationTest` の「違う型の名前から同じ ID…」は、型・型の中の項目・エンティティの項目の 4 入力が、生成の定義のエラーで止まることを検証する形に変えた。
    受け付けない入力のテストに、同じ ID の入力、方式の指定の組み合わせ、版のキーの重なり、未対応の設定、空の名称、区分でない ID の割当を追加した。
- 5-4 基本設計のエンティティのレコードを、エンティティごとのファイルに分けた（2026-11-30）。ステップ 5 の最後のタスクである。変えたのは、サンプルの定義・スキーマ・ビュー・テスト・文書だけである（本体は変えていない）。
  - 置き場所と形: `design/basic/final/entities.yaml`（全エンティティ。2,817 行）を削除し、`design/basic/final/entities/<エンティティ>.yaml`（4 本。`category`・`tag`・`todo`・`todo-task`）にした。
    - ファイル名は、業務モデルのエンティティ型の ID（レコードの `source`。`ENT-` の後ろ）。操作（`operations/<操作>.yaml`）・画面（`screens/<画面>.yaml`）と同じ規則である。
    - 文書の根がレコード（`ENT-`）で、`entities:` の配列は無い（操作・画面と同じ形。`documentId` は持たない）。スキーマ `basic-entity-list` の `match` を `design/basic/final/entities/*.yaml`、根を `basic-design-contract#確定したエンティティ` にした
      （スキーマの ID は変えていない。型 `確定エンティティ一覧` は、使う文書が無くなったので削除した）。
    - レコードの中身は、`seq` の追加を除いて、変更前と同じである。古い `entities.yaml` の各エンティティのブロック（インデントを戻したもの）と、新しいファイルの本文（見出しと `seq` の行を除く）は、同じ文字だった（スクリプトで照合。4 件・2,815 行）。
  - 変換定義 `basic-entities`: `each: entities`（業務モデルのエンティティ型ごとに 1 文書）と `output: design/basic/final/entities/{id}.yaml` にした。
    - `build` は、全エンティティのレコードを組み立ててから（方式の適用と根拠が、ほかのエンティティを読むので、規則は業務モデルを「いまの場所」にして呼ぶ。`$at: .`・`$of: model`）、その要素のレコードを取り出す（規則 `record-of`）。
      レコードの組み立てを、エンティティの数だけ評価する。全体の生成の時間は、計測で約 14.5 秒 → 約 15.0〜15.8 秒（CLI の起動を含む）。
    - 検査（`checks`）は変えていない。`each` の展開の前に 1 回だけ評価され、不正な入力のエラーの文面は、変更前と同じである（下の確認）。操作・画面のように `input` でレコードを組み立てる形にしなかったのは、
      `input` は `checks` より先に評価され、`checks` の「いまの場所」が `input` の結果になるためである（検査が業務モデルを読めなくなり、入力エラーが `input` の中の `$compose` のエラーに変わる）。
    - 業務モデルからエンティティ型が無くなると、そのファイルは生成が削除する（出力の場所にある、同じ定義の生成物で、作らなかったもの）。古い `entities.yaml` は、出力の場所の外なので、手で削除した。
      - 全体の生成は、`--allow-errors` なしで書ける。`generate` は適用後の状態を検証し、削除する文書（`entities/<エンティティ>.yaml`・`design/detail/final/table-access/<エンティティ>.yaml`）は検証の対象に入れない
        （5-4 の時点では、削除する文書も検証の対象で、その文書の「参照を解決できません」で止まっていた。本体を修正した。devtrack UX-391）。
      - `basic-final` までの部分生成は、作り直さない詳細設計の文書（`tables.yaml`・`table-access/<エンティティ>.yaml`）が、削除するエンティティのレコードを参照したまま残るので、
        その文書の「参照を解決できません」で止まる（残る文書からの参照切れ）。全体の生成で削除するか、`--allow-errors` を付けて書いてから詳細設計を作り直す。
  - 並び順: ファイルに分けると配列の順が無いので、エンティティのレコードに `seq`（業務モデルでの並び順。`'01'` から。`source` の次）を持たせた。操作（`ACT-` の `seq`）と同じ方法である。
    - エンティティ型を追加・削除すると、`seq` を振り直すので、並び順が後ろのエンティティのファイルも、`seq` の 1 行が変わる
      （例 `category` の次に入る `label` を追加すると、`entities/label.yaml` を作り、`tag`・`todo`・`todo-task` の 3 本を `seq` の 1 行だけ作り直す。1 ファイルのときは、1 か所の差分だった）。
    - エンティティ（`ENT-`）を行にするビュー 3 本（`basic-model-entities`・`entity-definition-list`・`entity-definition-summary`）の `order` を、`{ schemaId: basic-entity-list }` から `{ path: seq }` にした。
      下流（詳細設計のテーブル・テーブルアクセスほか）は、`basic-model-entities` の行の順でエンティティを読むので、並びは変わらない。
    - エンティティの中の要素（`FLD-`・`OPS-`）を行にするビュー 7 本（`entity-definition-items`・`-review-items`・`-operations`・`-review-operations`・`-crud`・`-children` と、生成用の `basic-model-fields`）は、
      `order` を、親のエンティティの `seq` の順 → 文書の中の順（`[{ of: e, path: seq }, { schemaId: basic-entity-list }]`）にした。エンティティで絞らないときも、エンティティの間の順は、業務モデルでの並び順（`category`・`tag`・`todo`・`todo-task`）である。
      `entity-definition-crud`・`-children` の操作の列（`each.order`）も同じ形である。`basic-model-fields` は、親のエンティティをソートキーに書くために、行を照合（`rows.match`。配列の要素・ネストした項目の中の項目も含めるので、線に `repeat: true`）で書いた。
      - 5-4 の時点では、7 本とも `order: { schemaId: basic-entity-list }` のままで、絞らないときのエンティティの間の順が、ファイルのパスの文字の順（`category`・`tag`・`todo-task`・`todo`）になっていた。
        ビューの `order` が、行の要素の値か、出現のファイルと文書の中の順のどちらか 1 つでしか並べられなかったためである。本体に、`order` のソートキーの配列と、行の照合の束縛を読む `of` を追加して直した（devtrack UX-390）。
      - 直した後の 7 本の行（`-crud`・`-children` は列の順も）は、エンティティを 1 ファイルに持っていたとき（5-3）と同じである（セルの座標の、ファイルと文書の中の場所をそろえて比べた）。
        エンティティを受け取る値（`entity`）で絞った結果（6 本 × エンティティ 4 つ）と、ほかのビュー 151 本の結果は、直す前と同じである。`basic-model-fields` を読む変換定義 8 本の結果（生成物）も変わらない（`generate --check` が `upToDate: true`）。
    - 操作の入力・効果を並べるビュー（`operation-definition-inputs`・`operation-definition-effects`）は、操作の間がファイルの名前の順だった（以前から。操作は最初から 1 件 1 ファイル）。
      `order` を、操作の `seq` の順 → 文書の中の順（`[{ of: a, path: seq }, { schemaId: basic-operation }]`）にした（2026-12-01）。
      子要素のビュー（`entity-definition-child-crud` の行と操作の列・`-child-items`・`-review-nested`）も、エンティティの `seq` の順 → 文書の中の順にそろえた
      （`-child-crud`・`-child-items` は、エンティティをソートキーに書くために、行の照合をエンティティから書いた。行は変わらない）。
  - 確定値の検証（`basic-final`・`system-final`）: `$validate` に渡す文書の場所を、エンティティのレコードの `source` から組み立てる形にした（`$entries`）。検証したファイルの一覧（`validated`）は、`$validate` の結果（場所 → 内容）のキーから作る。
    - 生成物の変化: `design/basic/composed/final.yaml` と `design/detail/composed/review.yaml` の `validated` が、`design/basic/final/entities.yaml` の 1 行から、エンティティのファイル 4 行（`seq` の順）になった。
      `review.yaml` は詳細設計の下にあるが、検証したファイルの場所の一覧なので、場所を変えると変わる。ほかの生成物（`design/basic/final/` の `entities/` 以外、`design/detail/**`、プログラム設計）と `app/` は、変更前と同じである。
  - 確認したこと:
    - `generate --apply` は `errors: []`、`--check` は `upToDate: true`。`validate` はエラー 0・警告 24（変更前と同じ）。`scripts/generate-app.py --check` は終了コード 0。
    - ビュー: 全 158 本を、変更前と変更後で解決して比べた（セルの座標の、ファイルと文書の中の場所の違いは、そろえてから比べる）。151 本は行も順も同じ。違うのは、上の 7 本だけである（5-4 の時点。7 本は、その後 `order` を直して、変更前と同じになった）。
      エンティティを受け取るビュー 8 本（上の 7 本のうち `basic-model-fields` を除く 6 本と、`entity-definition-review-nested`・`-summary`）を、エンティティ 4 つで絞って比べると、32 通りとも同じだった。
    - 不正な入力（`FLD-todo.due_on` に `maxLength: 5`、`FLD-todo.tags` に `unique: [name]`、存在しない対象 `FLD-nothing.x`、`ENT-todo` に `entityClass: CLS-nothing`）は、作業用コピーで、全体の生成と部分生成（`generate <ws> detail-tables --apply`）の両方が、
      変更前と同じエラーの文面で止まり、ファイルを変えない。入力を削除した後の部分生成は、今までどおり動く（`upToDate: true`）。
  - テスト（`app-core`）: エンティティのレコードを読むテスト 4 クラス（`TodosEntityFoundationTest`・`TodosSysdevTest`・`TodosSystemDocumentsTest`・`TodosFieldCorrectionsTest`）を、エンティティごとのファイルを読む形にした
    （`TodosSysdevFiles` に、レコードを `seq` の順に読む `entities` と、ファイルの場所 `entityFile` を追加）。`TodosEntityFoundationTest` は、`seq` と、検証したファイルの一覧の順、古い 1 ファイルが無いことも検証する。
    `TodosDesignContractTest` は、保存形式の検証を、1 エンティティ 1 文書（`確定したエンティティ`）の形にした。
  - 依存マップ: `scripts/design-map.json` の注記を直し、5 枚を作り直した（箱の数は変わらない。33・58・42・57）。変換定義は 43 本のまま。設計のスキーマ 63、ビュー 147 も同じ。
    [移行の進み具合](design-progress.html): タスク 99 件のうち 82 件（ステップ 5 は 15 件のうち 15 件。いまはステップ 6）。目標の形になった箱は 51 のうち 40。
- 5-3 のレビューの指摘の修正と 5-4 に対する、レビューの指摘の修正（2026-11-30）。`unique` の検査の誤検出を直し、`default` の検査の抜けと、`unique`・方式の指定の端の入力を止めた。変えたのは、サンプルの定義・テスト・文書と devtrack だけである（本体は変えていない）。
  生成物（`design/**`・`app/`）は変わらない（オーバーライドは 0 件）。有効なオーバーライドの結果も、変更前（コミット `fc9c39d`）と同じである（作業用コピーで、変更前の定義と変更後の定義の `design/**` を比べた。
  todos の入力 16 件は全体の生成、試験用スキーマの入力 11 件は `basic-final` までの部分生成）。
  - 再帰する型の配列への `unique` の誤検出（5-3 のレビューの指摘の修正で入った）。業務モデルは、同じ型に戻る箇所の要素を `{type, base: object, recursiveType}` で打ち切り、その型の項目を要素に持たせない。
    `valid-uniques` が、要素を「項目の無い object」として検証していたので、正しいキーの一覧（例 型 `part` が `next: array of part` を持つときの、`FLD-extra.left.next` に `unique: [note]`）が、
    「unique のキー「note」は要素の項目にありません」で止まっていた。規則ライブラリの `target-field` が `current.item` に `recursiveType` を渡し、`unique-item` に、再帰する型の分岐を追加した
    （業務モデルの名前付きの型 `types` から、その型の項目のキーを読む。利用箇所に明記した項目も含める）。古いパイプライン（コミット `dfa2d51`）と同じく `errors: []` で通り、その型の項目に無いキー（`unique: [nothing]`）と `true` は止まる。
    - `basic-entities` が、業務モデルの型（`types`）も読むようになった（検査だけ。系譜 `generate --lineage` の `concepts` に `types` が加わる。依存マップの 5 枚は変わらない）。
    - 再帰するエンティティ型の配列は、変更前から、エンティティの項目のキーで検証している（変えていない）。
  - `default` の値の形の検査（検査の抜け。5-3 のレビューの指摘の修正で追加した `valid-defaults` は、文書の検証に渡すだけだった）。文書の検証は、スカラーの項目に入れた配列・マップを警告にしかせず、
    `null` と空文字を「値が無い」と読むので、次の入力が `errors: []` で通り、配列や `null` が、レコード・テーブル・Mapper のプログラム設計の初期値まで届いていた。`field-checks` の `$fail`（規則 `malformed-default`）が、オーバーライドの ID と対象を示して止める。
    - 値が 1 つの基底の種類（string・int・number・boolean・enum・date・time・datetime・file・id・ref）の項目への、配列とマップ（空の `[]`・`{}` も）。
    - `default: null`（どの項目でも）。オーバーライドでは、初期値を外せない。項目が初期値を持つかどうかは業務の事実なので、業務モデルを直す。
    - int・number・boolean・enum・date・time・datetime の項目への、空文字（空白だけの文字も）。string の項目への空文字は、今までどおり初期値として受け付ける。
    - `valid-defaults` が `$validate` に渡すのは、文字のある値 1 つだけにした（値の形は `$fail` が止めるので、文書の検証には渡さない）。
  - `unique` の端の入力: 引用符を付けた `unique: 'true'`（文字）は、変更前は `.yde/schemas/input/0.yaml: unique は true か、…` で止まり、オーバーライドの ID と対象が出なかった。`unique: [[body]]`（配列の配列）は、通ってレコードに入っていた。
    どちらも `$fail`（規則 `malformed-unique`）が、オーバーライドの ID と対象を示して止める（キーの一覧の要素は、項目のキーの文字だけ）。
  - 値の形の判定: 変換の条件だけでは、値の形を区別できない（`equals`・`notEquals`・`oneOf` は、文字のあるスカラーの値でだけ成り立ち、値を文字にして比べる。`empty` は、`null`・空文字・空の配列・空のマップを、どれも「空」と判定する）。
    `basic-entities` に、値の形を返す規則 `value-shape`（scalar・array・map・nil・blank）と `unique-form`（ok・quoted・nested）を追加した。配列とマップは `$each`・`$eachEntry` が結果を返すかで、
    `null` と空文字、真偽値の `true` と文字の `'true'` は `$group` のキー（値で比べる）で区別する。
  - 入力バリデーション（`basic-document-input-gate`）: 同じ区分を対象にした同時更新の版（`optimistic-lock`）の指定が 2 つ以上あると、設定のキー（`settings.key`）が違っても止める（区分に追加する版の項目は 1 つ）。
    変更前は、同じキーのときだけ止め、違うキーなら `errors: []` で、保存のたびに 1 ずつ増える版の項目（`auto: revision`）が 2 つできていた。同じキーの検査は、この検査にまとめた（文面が変わった。両方の指定の ID を示す）。
  - テスト: `TodosFieldCorrectionsTest` に 2 件を追加（再帰する型の配列の `unique`、`default` の値の形の入力が全体の生成と部分生成で止まる）。`unique` の入力に、引用符を付けた `true` と配列の配列を追加した。
    `TodosEntityFoundationTest` に 1 件を追加（エンティティ型を追加するとファイルを作って `seq` を振り直し、削除するとファイルを削除して元に戻す計画になる）。受け付けない入力のテストに、違うキーの版の重複を追加した。
    系譜のテストは、`basic-entities` の `concepts` に `types` が加わった形にした。
  - 文書と devtrack: エンティティ型の削除と `--allow-errors`、`seq` の振り直しで後ろのファイルも変わることを、上の 5-4 の項に書いた。本体の動作（削除する予定の文書を検証の対象に入れる）は UX-391 に登録した。
    再帰する型が、自分を使う箇所で項目を追加すると、ワークスペースを開くときに `StackOverflowError` で落ちる（本体の動作。今回の入力を試して見つけた）ことは、UX-392 に登録した。
    UX-378・UX-342 に、エンティティのレコードの場所が変わったことの注記を追加した。
  - 定義の行数: `basic-entities` 2,134 → 2,460、`basic-values` 1,186 → 1,189、`basic-document-input-gate` 273 → 267。全体の生成の時間は、計測で約 15.6〜16.4 秒 → 約 14.9〜16.3 秒（CLI の起動を含む。ばらつきの範囲）。
- 基本設計の型・区分・エンティティの変換定義を、本体に追加した語（条件の `is`、`$let`・`$名前`・`[$名前]`、`$fieldIssues`）で書き直した（2026-12-01）。挙動は変えていない。
  生成物（`design/**`・`app/`）は変わらない。入力エラーの対照（オーバーライドと方式の指定の 211 通りの入力を、変更前の定義と変更後の定義で、作業用コピーに対して `basic-operations` までの部分生成の計画にした）で、
  エラーの有無と、エラーが無い入力の生成物は、すべて同じだった。変わったのは、下のエラーの文面と、1 つの組み合わせの報告の件数だけである。
  ただし、この 211 通りには、形式には合うが存在しない日付・時刻・日時の初期値（`default: 2026-02-30`・`'25:00'`・`'2026-02-30 10:00'` など）が入っていなかった。
  この書き直しで、これらの初期値はいったん止まらなくなっていた（`$validate` は文書の検証を通すので「日付として読めません」で止めていたが、`$fieldIssues` の値の検証は構造の検証だけで、形式しか見なかった）。
  コードレビューの対照（828 通り）で見つかり、本体の `$fieldIssues` の値の検証を文書の検証と同じにして、元に戻した（2026-12-03。`…の default: 「初期値」は日付として読めません（現在値: 2026-02-30）` で止まる。定義は変えていない）。
  - 項目の定義として読めるかの検査（正規表現として読めない `pattern`、書式として読めない `format`、配列の要素の形に合わない `unique`、基底の種類と選択肢に合わない `default`）を、
    項目 1 つのスキーマと文書を組み立てて `$validate` に渡す形から、本体と同じ検査 `$fieldIssues` に渡す形にした。無くなった規則は `valid-patterns`・`valid-formats`・`format-field`・`valid-uniques`・`unique-field`・
    `valid-defaults`・`validate-defaults`・`default-field`・`target-current` と、それを呼ぶ `checks` の 4 件。検査に使う要素の形（`unique-item`）と、検査する条件（`format` は書式を書ける基底の種類の項目、
    `unique` は配列の項目に書いた書ける形の値、`default` は値がスカラーの基底の種類の項目に書いた文字のある値 1 つ）は、同じである。
    - エラーの文面が変わった。`basic-entities.checks: $validate: スキーマを解決できません／0.yaml [root.オーバーライド COR-900（対象 FLD-todo.title）の pattern]: pattern が正規表現として不正です: ([a-z` は、
      `basic-entities: オーバーライド COR-900（対象 FLD-todo.title）の pattern: pattern が正規表現として不正です: ([a-z` になった（本体の文面に、規則 `definition-violations` が、オーバーライドの ID・対象と属性を前に付ける）。
      `default` は、`…の default: 「初期値」の値「NOPE」は選択肢 [OPEN, …] に含まれていません` の形になった（項目名は、検査に渡す定義の `label`）。違反は 1 件ずつのエラーになる。
  - 値の種類の判定を、条件の `is` にした。無くなった規則は `value-shape`・`value-shape-of`・`unique-form`・`unique-form-of`（配列とマップを `$each`・`$eachEntry` が結果を返すかで、
    `null` と空文字、真偽値と文字を `$group` のキーで区別していた）と、その結果を受け取る `malformed-unique`（3 つ）・`malformed-default`（3 つ）。
    `unique` の検査は規則 `unique-violations`、`default` の検査は規則 `default-violations` の 1 つずつにした（値の形の検査と、`$fieldIssues` に渡す検査を、同じ規則に書く）。文面は変わらない。
  - 2 つに分かれていた規則を、`$let` で 1 つにした（`loosened`／`loosened-message`、`unsupported-base`／`unsupported-base-message`）。属性と基底の種類の対応は、`$let` に書いた表を `[$名前]` で読む。
    `override-violations` は、属性 1 つを検査する規則 `attribute-violations` にした。
  - 検査（`checks`）を、属性ごとの検査（`attribute-checks`。オーバーライド 1 件だけで決まるもの）と、オーバーライドを合成した結果の検査（`field-checks`。競合と対象の無いもの、
    適用後に最小が最大を超える範囲、側面の間の値の食い違い）の 2 件にした。変更前の `field-checks` は、合成の結果（`field-overrides` の `$compose`）を受け取ってから属性の検査を評価していたので、
    競合や対象の無いオーバーライドがあると、緩い値などの `$fail` の検査を評価しなかった。変更後は、競合と一緒に報告する。
    - 報告の件数が変わる組み合わせが 1 つある。対象の無いオーバーライドに書いた読めない `pattern` は、変更前は「対象が無い」と「正規表現として不正」の 2 件、変更後は「対象が無い」の 1 件になる
      （属性の検査は、対象の項目ごとに評価する。対象を直すと、`pattern` のエラーが出る）。
  - 規則ライブラリ `basic-values`: マップをキーで読む規則 `entry-of` を削除した（`[$名前]` で読む）。`value` の `attributeStates`（属性ごとに約 19 行の `$first` が 14 個）を、
    属性と基底の種類の表（`$let`）と `$eachEntry` 1 つにした（出力のキーは、表の順に並ぶ。変更前と同じ順）。
  - 引数をそのまま渡す `{$copy: ., $of: 名前}`（3 行）を `$名前`（1 行）に、条件の `of: 名前`／`path: .` を `path: $名前` にした（3 ファイル）。
    値の式（`$value`）の中の `of`／`path` は、別の書き方なので変えていない。
  - 条件の比べる値をローカルな名前（`$名前`）にすると、配列・マップが届いたときに、黙って「成り立たない」にならず、定義のエラーになる。人が書いた値が届く条件（`reversed-range` の最大の値）には、
    値の種類の条件（`{not: {path: $upper, is: [array, map]}}`）を前に並べて、今までと同じ結果にした。
  - テスト: `TodosFieldCorrectionsTest` の期待値を、新しい文面にした。入力を追加した（参照・日付・配列の中の項目の `pattern`、マップと配列の `pattern`・`format`、数・日時・時刻の `format`、
    要素がマップの配列と文字の配列の `unique`、`null`・数・マップ・空文字の `unique`、要素が `null`・空白・数の一覧、数・真偽値・日時・時刻・選択肢の `default`、複数の入力エラーをまとめて報告すること、競合と一緒に報告すること）。
  - 系譜（`generate --lineage`）は、`concepts` は変わらず、`reads` の順が変わった（`basic-entities` の `entities[*].aspects[*].fields[*]` と `…schema` の位置）。
  - 定義の行数: `basic-entities` 2,460 → 1,824、`basic-values` 1,189 → 945、`basic-types` 265 → 263。
- 基本設計の操作の変換定義（`basic-operations`）も、同じ語で書き直した（2026-12-01）。挙動は変えていない（生成物も、止める入力とエラーの文面も同じ。上と同じ 211 通りの入力で比べた）。
  - `looser-input`／`looser-input-message` を、`$let` で 1 つにした。`write-violations` の、属性名だけが違う 4 つのブロックを、属性と緩い向きの表（`$let`）と `$eachEntry` 1 つにした（報告の順は、変更前と同じ maxLength・max・minLength・min）。
  - はじめの値を入力のキーで取得する規則 `initial` を、`[$名前]` で読む形にした（`$eachEntry` で探す 12 行 → 2 行）。引数をそのまま渡す `{$copy: ., $of: 名前}` を `$名前` にした。
  - 書き込み先の項目の値（`limit`）は、項目へのオーバーライドの値（人が書いた値）のことがある。条件の比べる値をローカルな名前（`$limit`）にしたので、値の種類の条件
    （`{not: {path: $limit, is: [array, map]}}`）を前に並べて、配列・マップが届いたときも、今までと同じ結果（比べない）にした。
  - 系譜（`generate --lineage`）は、`concepts` は変わらず、`reads` から、ローカルな名前を通して読む場所（`documents[*].document.inputs[*].maxLength` など 7 つ）が出なくなった。
  - 定義の行数: `basic-operations` 1,389 → 1,259。
- エンティティの区分の割当で、オーバーライドを方式の指定より優先するようにした（2026-12-01。オーナーの決定。既存の挙動の変更）。
  - 変更前は、オーバーライド（`ENT-` の `set: {entityClass}`）と方式の指定（`rule: entity-class`）の両方を、`$compose` の個別指定（`priority: individual`）で渡していたので、
    同じエンティティに違う区分を書くと、競合で止まっていた。方式の指定を規則の既定値（`priority: rule`）にした（規則ライブラリ `basic-values` の `complete`）。
    根拠（`origins`）には、オーバーライドと方式の指定の両方が、書いた区分と一緒に残る。
  - 区分で決まるものを、確定した区分で決めるようにした。変更前は、方式の指定の `settings.entityClass` を直接読んでいたので、オーバーライドだけで区分を割り当てたエンティティには、
    版の項目（`optimistic-lock`）が追加されなかった。`basic-entities` に、確定した区分を返す規則 `assigned-class`（オーバーライドがあればその区分、無ければ方式の指定の区分）を追加し、
    版の項目の追加先（`policy-entities`）と、版の項目のキーの重なりの検査（`unique-ids`）が読む。子エンティティに版を追加しなかった理由の根拠（`complete-composed`）は、合成した結果の `entityClass` を読む。
  - 割り当てた区分が、作った区分にあることの検査（`assigned-classes`）は、変えていない。採用されない方式の指定の区分も検査する。
  - 現在の入力（オーバーライドは 0 件）では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` に 1 件を追加した（オーバーライドの区分になること、根拠に両方が残ること、版の項目の追加先とキーの重なりの検査が確定した区分に従うこと、
    作っていない区分・区分でない ID・違う区分のオーバーライド同士が止まること）。
- 詳細設計の変換定義 2 本で、値 1 つと比べる条件（`equals`）の比べる値に、マップが届かないようにした（2026-12-01。UX-399 の前準備。生成物は変わらない）。
  本体は、この条件の比べる値（`{$copy: …}`）に配列・マップが届くと、黙って「成り立たない」にしていた。2 本は、その動作に依存していた（本体は、この後で、定義のエラーにする）。
  - `detail-table-access` の規則 `physical-find-table`: 木をたどる規則 `physical-walk` が、テーブルの名前でない値（`counts`・`via` のマップなど）も渡す。規則の `when` に `{path: $name, is: [string, number]}` を書き、名前のときだけ探す。
  - `application-access` の規則 `access-table`・`access-column-name`: 規則の `when` に `{path: $ref, is: string}` を書き、ID（文字）のときだけ探す。
- 項目の選択肢（`values`）を絞るオーバーライドを受け付けるようにした（2026-12-03。オーナーの決定。新しい機能）。
  - 入力の形は `{id: COR-…, target: FLD-…, set: {values: [HIGH, LOW]}, reason: …}`。基底の種類が enum の項目（とその中の項目）に、残す値の一覧だけを書く。
    レコードの `values` は、業務モデルの選択肢のうち、残す値だけになる（順と表示名は業務モデルのまま）。操作の入力（`PRM-`）へのオーバーライドにも、同じ指定を書ける。
    型（`type`・`base`）の変更、型（`TYP-`）と型の中の項目への指定、選択肢の追加は、受け付けないままである。
  - 入力バリデーション（スキーマ `basic-entity-input-gate`）の、`values` を止める条件を外した（`type`・`base` は止めたまま）。既存の挙動の変更は、この 1 点である
    （`FLD-todo.status` に `values: [OPEN]` を書くと、入力バリデーションでなく、`basic-entities` の検査が「状態が使う値は、外せません」で止める）。
  - 検査の規則は、規則ライブラリ `basic-choices`（`lib-basic-choices.yaml`。新規）に置いた。一覧の形と業務モデルの選択肢にある値か（`choice-list-violations`）、絞った選択肢（`choice-values`）、
    絞った項目の一覧（`narrowed-choices`。エンティティのレコードの根拠から読む）、条件の中で名指しされた値（`named-values`）、外した値を使う設計の文面（`removed-uses`）。
  - 止める入力（`$fail`）: 一覧でない値・空の一覧・値 1 つでない要素・重複・業務モデルの選択肢に無い値（値の種類も比べる）・enum でない項目への指定（`basic-entities`。入力は `basic-operations`）。
  - 絞った結果と合わない設計の検査は、その値を読む段の定義の `checks` に書いた（ADR-0042）。残す値に無い初期値・`cases` を持つ値（`basic-entities`）、データ制約の条件（`basic-rules`）、
    一覧の条件・セクションの条件・クロス集計の軸（`basic-queries`）、操作の前提の条件・項目へ書く固定の値・項目より広い入力の選択肢（`basic-operations`）。
    状態の項目は、読み手（状態・遷移・履歴・操作の前提）が多いので、入口の `basic-entities` が、状態が使う値を外す指定を止める。
    検査しないもの（値の比較 `check` の式・配列の要素を束縛して比べる条件・ほかの項目からコピーして書く値）は、`docs/entity-generation-contract.md` に書いた。
  - 後段への反映を、試験用の入力（状態の履歴の「前の状態」`FLD-todo.history.item.from` を、遷移の元になる 3 つの状態に絞る）で確かめた。変わるのは、エンティティのレコード・詳細画面の画面設計・
    Web の確定設定（選択肢の表示名）と、DDL の CHECK 制約（`from_ IN ('OPEN', 'IN_PROGRESS', 'SUSPENDED')`。テーブル設計書のビューが導出元の項目から読むので、テーブルの確定項目は変わらない）。
    操作の入力の選択肢は、作業用コピーの操作に enum の入力を足して確かめた（入力画面の選択肢・処理フロー・Service の入力の検証・Web の確定設定に届く）。型から作る共有の定義は、型のままである。
  - 絞った項目が無ければ、追加した検査は何も評価しない。現在の入力（オーバーライドは 0 件）では、生成物は変わらない。リポジトリの入力には、`values` のオーバーライドを追加していない。
  - テスト: `TodosFieldCorrectionsTest` に 4 件を追加した（レコードの `values` と後段への反映・操作の入力・止める入力・外した値を使う設計）。
  - 定義の行数: `basic-entities` 1,843 → 2,020、`basic-operations` 1,259 → 1,601、`basic-queries` 151 → 241、`basic-rules` 68 → 106、`basic-choices` 337（新規）。
- 項目へのオーバーライドの、値の種類が合わない属性と、値の制約に合わない初期値を止めるようにした（2026-12-03。UX-405。既存の挙動の変更）。
  - 値の種類が合わない属性（`maxLength: [1]`・`maxLength: abc`・`pattern: [a]`・`format: [a]`・`required: [true]` など）は、基本設計の検査を通っていた
    （全体の生成では、一部が後ろの段で、原因の分からない文面で止まり、残りはレコードに入っていた）。
    規則ライブラリ `basic-attributes`（新規）の規則 `kind-violations` が、条件の `is` で検査する（文字数と数の範囲は数、`pattern`・`format` は文字のある文字列、`required` は真偽値）。
    `basic-entities` の `attribute-violations` と、`basic-operations` の検査（`attribute-kind-checks`。操作と入力へのオーバーライド）が呼ぶ。
    名称・説明・区分の割当（`label`・`description`・`entityClass`）に書いた、文字でない値は、入力バリデーション（スキーマ `basic-entity-input-gate` の `text-label`・`text-description`・`text-entity-class`）が止める。
  - 文面が変わる入力: `pattern` と `format` に書いたマップ・配列・真偽値は、「文字にした形が読めない」という項目の定義の検査の文面で止まっていた。値の種類の検査の文面になる。
  - 初期値（`default`）: 配列の項目に配列でない値、マップ・object の項目にマップでない値、string の項目に数・真偽値、int・number の項目に引用符を付けた数を、受け付けない。
    オーバーライドを適用した後の値の制約（文字数・数の範囲・形）に合わない初期値も止める（`field-checks` の `defaults`）。業務モデルの初期値が、狭めた制約に合わなくなる場合も止まる。
  - 現在の入力（オーバーライドは 0 件）では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` に 2 件を追加し、既存の期待値 4 件（`pattern`・`format` のマップ・配列・真偽値）を直した。
- 子エンティティの区分が版（`optimistic-lock`）の対象で、親（集約のルート）の区分が版の対象でない組み合わせを止めるようにした（2026-12-03。UX-406。既存の挙動の変更）。
  - 変更前は、親にも子にも版の項目が追加されず、子の根拠にだけ「版は親が持つ」（`heldBy`）が付いていた。子エンティティの操作は、親の版で守る前提（`basic-operations` の `revision-items`）なので、
    子の更新を守る版がどこにも無かった（エラーにも警告にもならなかった）。
  - `basic-entities` の検査 `revision-holders`（`$fail`）が、確定した区分（`assigned-class`。オーバーライドが方式の指定より優先）で判定する。親に区分が無いときも止める。
    親の区分にも `optimistic-lock` の指定があれば通す（親は、その指定の版を持つ）。親が版の対象で、子が版の対象でない組み合わせは、止めない（親の版が、子の更新も守る）。
  - 判断: 子エンティティの区分を親と同じ区分に限る案と、版を追加するかどうかを集約のルートの区分で決める案は採らず、いまの決まり（版の追加先は、エンティティごとの確定した区分）のまま、
    守る版が無くなる組み合わせだけを止める。親は 1 段だけ見る（子エンティティの子は、このサンプルの業務モデルに無い。2 段以上のネストでは、版の持ち主が、版を持たない直接の親になる。UX-413）。
  - 現在の入力では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` に 1 件を追加し、区分の割当のテストの入力を直した（親の区分だけを変える入力は、止まるようになったため）。
- 文字で書く場所に書いた、数・真偽値・配列・マップを、入力バリデーションで止めるようにした（2026-12-03。独立レビューの指摘。既存の挙動の変更）。
  - 変更前: 方式の指定の `settings.key: [version]` と、操作へのオーバーライドの `target: {a: PRM-…}` は、条件の比べる値に配列・マップが届いて、入力の ID の出ない定義のエラーになった。
    `settings.label: [版]` と `settings.key: 1` は通って、レコードに入った。`target: [CLS-…]`・`rule: […]` は「必須項目「入力の名前」が未設定です」で止まった。
    追加する区分の `class.designId: […]` は、`basic-classes` の `$compose` の定義のエラーになった。画面へのオーバーライドの `target: […]` も、`basic-screens` の定義のエラーになった。
  - 入力のスキーマの条件（`text-…`。`where` に `exists` と `not`・`is: string`）を足した: `basic-design-contract` のオーバーライド・指定・追加、`basic-operation-corrections`・`basic-screen-corrections`・`basic-decisions`。
    文面は「方式の指定 SPC-optimistic-lock の設定 settings.key（追加する版の項目のキー）は、文字で書きます（数・真偽値・配列・マップは書けません）」の形で、入力の ID と場所を示す。
    スキーマの型では止められない（本体の構造の検証は、文字の項目に書いた配列・マップをエラーにしない。UX-393）。
  - 変換定義 `basic-document-input-gate` の、受け付ける範囲の検査の行は、対象・方式・追加するものが文字の入力にだけ作る（入力の名前を作れない行を作らない）。
    同じ対象の指定の組み合わせの検査（`checks`）は、対象が文字の指定だけを比べる。
  - 指示との違い: スキーマ `basic-entity-input-gate` の `hasKey`・`hasLabel`・`hasEntityClass`（設定があるか）は変えず、文字かどうかは、入力のスキーマの別の条件にした
    （「設定がありません」と「文字で書きます」を分けるため。`./yde validate` も同じ条件で止まる）。
  - 残り: 型・区分・エンティティへの入力（`COR-`・`SPC-`・`ADD-`）の、ID が読めない要素は、入力ビューの行にならないので、生成が読まない（`./yde validate` は止める。UX-411）。
  - 人が書いた値が `equals` の比べる値に届く条件を、`basic-document-input-gate`・`basic-types`・`basic-classes`・`basic-entities`・`basic-operations` と規則ライブラリ 3 本で調べた。
    届くのは、対象（`target`）・版の項目のキー（`settings.key`）・区分（`set.entityClass`・`settings.entityClass`）・残す値の一覧（`values`）・数の範囲で、どれも、入力バリデーションか、前に並べた値の種類の検査を通った値だけになった。
  - 現在の入力では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` に 1 件を追加した。
  - 変わった既存の挙動の追記（2026-12-04。独立レビューの指摘 B-3。この変更のコミット `9359612` のメッセージは、理由と、追加する区分の名前・名称・説明と、画面へのオーバーライドの `set` の値について、配列・マップだけを挙げていた）。
    次の、数・真偽値も、この変更から、入力バリデーションが止める（変更前は、止まらずに通っていた）。
    理由（`reason`。エンティティ・操作・画面・メッセージへのオーバーライド、方式の指定、追加）、追加する区分の項番・名前・名称・説明（`class.seq`・`class.name`・`class.label`・`class.description`）、
    画面へのオーバーライドの `set` の値（名称・説明・URL・リクエスト）、メッセージへの個別のオーバーライドの `set.text`。
    例: `reason: 2026`・`reason: true`・`seq: 3`・`description: No`（YAML が真偽値に読む）。番号だけの理由と項番は、引用符を付けて、文字で書く（`reason: '4021'`・`seq: '03'`）。
- レビューの残りの整理（2026-12-03。挙動は変えない。生成物・エラーの文面・件数は同じ）。
  - 属性 → その属性を持てる基底の種類の表が 2 か所にあった（`basic-entities` の `unsupported-base` と、`basic-values` の `attributeStates`）。
    規則ライブラリ `basic-values` の規則 `attribute-kinds` の 1 つにした（`kinds` と、文面に出す名前 `text`）。`unsupported-base` は、`kinds` のある属性だけを検査する。
  - オーバーライド × 対象の項目（`designId` が一致）の照合が、`attribute-checks` と、`field-checks` の `reversed`・`defaults`・`narrowed` に同じ形であった。
    組（`{correction, designId, current}`）を返す規則 `correction-fields` の 1 つにした。`$each` には規則を書けない（パスかビューだけ）ので、`$let` で受けて読む。
    `reversed` の、オーバーライドを合成した結果（`override-set`）は、範囲 2 つの繰り返しの外（`$let`）に出した。
  - `default-violations` の基底の種類の一覧 3 つに、`$let` で名前を付けた（`single`＝値が 1 つの種類・`filled`＝空文字を書けない種類・`checked`＝値の中身を検査する種類）。
  - `basic-operations` の `with-added` の `- - $copy: .`／`$of: added` を `- - $added` にした。
  - 項目より緩い入力の検査（`write-violations`）の、数の範囲（`min`・`max`）のテストを足した（試験用の業務モデル `choice` の `count`）。
  - 確認: 整理の前後で、同じ入力（57 通り × 部分生成 2 つ）のエラーの文面と、作る・変える・消す文書の一覧を比べた。
  - 速さ: `basic-operations` までの部分生成（CLI。`--check` 相当の計画まで）を 2 回ずつ測った。`c87bf46` の定義は 4.3 秒・4.6 秒、いまの定義は 4.5 秒・4.3 秒で、差は無い。
- 独立レビュー（`9f46afc..4e79d58`）の指摘の修正（2026-12-03）。
  - 型に書いたデータ制約の条件を、その型を使う場所の項目で比べるようにした（既存の挙動の変更）。
    変更前の `basic-rules` の検査は、決まりの場所（レコードの `at`。例 `history[*]`）を読まず、条件の `path: from` を `FLD-todo.from` として比べていた。
    外した値を名指しする決まりを見逃し（`FLD-todo.history.item.from` から外した値を、`状態の記録` の決まりが使っても通る）、
    同じキーの別の項目を絞ると、誤って止めていた（根の `priority` を絞ると、履歴の行の `priority` を読む決まりで止まる）。
    規則 `element-prefix`（`basic-choices`）が、場所から項目の ID の先頭を作る（`rows[*]` → `.rows.item`、`named.*` → `.named.value`、object の項目はそのまま。何段でもよい）。
    場所から ID を作れない形（配列の配列・マップの中の配列の要素）の決まりは、対象から外した（契約の「検査しないもの」）。
    現在の入力では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` に 1 件を追加した。
  - ほかの項目からコピーして書く値が、書き込み先の項目の、外した値になりうる操作を止めるようにした（既存の挙動の変更。指摘 A-2）。
    変更前は、状態の履歴の「前の状態」（`FLD-todo.history.item.from`。操作が、実行時の状態をコピーして書く）から、遷移の元になる状態を外しても通り、
    実行時に必ず CHECK 制約に違反する DDL ができた（例 `[IN_PROGRESS, SUSPENDED]` に絞ると、「TODOに着手する」が `OPEN` を書けない）。
    `basic-operations` の検査（`copied-choice-writes`）が、書き込まれうる値を静的に決めて、残す値と比べる。
    コピー元が状態の項目で、操作に遷移（`TRN-`）があれば、遷移の元の状態の値（`basic-states` のレコードから読む）。それ以外は、コピー元の項目の、絞った後の選択肢のすべて。
    遷移の元になる状態のすべて（`[OPEN, IN_PROGRESS, SUSPENDED]`）を残す指定は、今までどおり通る。
    静的に決まらない形（インデックスで指定した配列の要素・束縛した要素・文脈からのコピー、式で決まる値）は検査しない（契約の「検査しないもの」に、実行時に CHECK 制約で失敗することを書いた）。
    現在の入力では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` に 1 件を追加した。
    依存マップ: 状態のレコード（`states.yaml`）から `basic-operations` への線が、「順序だけ」から「読む」に変わった（遷移の元の状態を読むため）。箱の数は変わらない。
    設計の地図 3 枚（`design-dependency-map.html`・`design-file-graph.html`・`design-target-map.html`）は、最後の全体の検証（`design-map.py --check`）で古いと分かり、後のコミットで作り直した（2026-12-04）。
  - 一覧の列の計算式（`value`）の中の条件が、外した値を名指しで使う設計を止めるようにした（既存の挙動の変更。指摘 B-1）。
    変更前の `basic-queries` の検査は、一覧の条件・セクションの条件・クロス集計の軸だけを読み、列の計算式の中の条件（例 `count.all.where: [{of: x, path: level, equals: LOW}]`）を読まなかった。
    規則 `expression-uses` が、式の入れ子（マップと配列）をすべてたどって、集合を読む式（`all`。照合 `match` を持つもの）の条件を、`named-values` に渡す。
    現在の入力では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` の、外した値を使う設計のテストに、列の計算式を足した。
  - 数で書いた選択肢を、数で絞れるようにした（既存の挙動の変更。指摘 B-2・C-4）。
    業務モデルの展開は、選択肢の `value` を文字にする（スキーマの `values: [1, 2, 3]` は `'1'`・`'2'`・`'3'`）。変更前の検査は、YAML の値の種類まで比べていたので、
    業務モデルと同じ書き方（`set: {values: [2, 1]}`）が「業務モデルの選択肢にありません」で止まり、文面と契約（「値の種類も、業務モデルの値と同じにする」）が、実際（常に文字で書く）と合っていなかった。
    残す値は、文字にして、選択肢の `value` と比べる。書けるのは、文字と整数（規則 `choice-literal`）で、`[2, 1]` も `['2', '1']` も通る。
    引用符の無い真偽値と小数（`[true]`・`[1.5]`・`[2.0]`）は、今までどおり止まる（文字で書けば通る）。数の `2` と文字の `'2'` を両方書くと、重複で止まる（同じ値かも、文字にして比べる）。
    選択肢が文字の `'1'`・`'2'` の項目への `values: [1]`（数）は、変更前は止まり、いまは通る（展開の後では、スキーマが数で書いたか文字で書いたかを区別できない）。
    enum の項目の初期値（`default`）も、同じ書き方に揃えた。引用符の無い真偽値と小数は、変更前は、選択肢に文字にした同じ値があれば通り、いまは止まる（整数と文字は、今までどおり通る）。
    文面と契約を、実際に合わせた。現在の入力では、生成物は変わらない。テスト: `TodosFieldCorrectionsTest` の、選択肢の入力エラーのテストに、スキーマが `values: [1, 2, 3]`（引用符なし）の項目を足した。
  - enum でない項目・入力への `values` で、文面が 2〜3 件重なっていたのを、1 件にした（既存の挙動の変更。指摘 C-1）。
    変更前は、`FLD-todo-task.done`（boolean）への `values: [true]` に、「enum の項目です」に加えて「初期値 false が、残す値に含まれなくなります」も出て、
    `FLD-todo.category` への `values: CAT-001` に、「enum の項目です」と「一覧で書きます」の 2 件が出ていた。
    一覧の形の検査（`choice-list-violations`）と、絞った結果の検査（`field-checks` の `narrowed`）を、基底の種類が enum の項目でだけ行う。
    操作の入力（`PRM-`）も同じにした（enum でない入力には、「enum の入力です」の 1 件だけ）。現在の入力では、生成物は変わらない。
  - 残す値の一覧の読み方の重複を整理した（挙動は変えない。指摘 B-5）。
    「値 1 つの要素」と「値 1 つでない要素」の取り出しが、`basic-choices` の `choice-list-violations`・`choice-values`、`basic-entities` の `narrowed-violations`、
    `basic-operations` の `input-choice-violations` に、同じ形であった。規則ライブラリ `basic-choices` の規則 `list-scalars`・`list-invalid` の 1 つずつにした。
    「残す値で絞る」（`basic-values` の `value` と、`basic-choices` の `choice-values`）は、1 つにできなかった。規則ライブラリは、ほかの規則ライブラリの規則を呼べない
    （`uses` を書けず、同じライブラリに無い規則を `$apply` すると読み込みのエラーになる）。`value` の側は、同じ形（値 1 つの、空でない要素だけを、文字にして比べる）を持ち、
    コメントで相互に示す（UX-417 に登録した）。
    確認: 整理の前後で、同じ入力（59 通り。項目と入力への `values` の入力エラー・絞った結果と合わない設計・通る指定と、適用した後の基本設計のレコード 46 文書）の、
    エラーの文面と、作る・変える・消す文書の一覧と、レコードの本文が一致した。
  - テストを足した（指摘 B-4）。
    入力（`PRM-`）の選択肢と、一覧の表示名が、後段へ届くことのテストが無かった。試験用の業務モデル `choice` は、全体の生成が `detail-tables` で止まるので、テストは `basic-operations` までだった。
    止まる原因は、`choice` が、名前の無い型（`type: id`・`type: enum` を項目に直接書く）を使っていること。詳細設計のテーブルは、列の SQL の型を、型対応表（`sql-types.yaml`）の `SQL-論理型` から引き、
    名前の無い id・string・enum の型対応（`SQL-id` ほか）は無い。明細テーブルの親のキーの列は、次の段へ渡す値が 1 つも決まらず、`$compose` の変更の `set` が空になって、列の ID の出ない文面で止まる
    （サンプルの業務モデルは、名前付きの型だけを使う。UX-415 に登録した。指摘 C-8 と同じ原因）。
    テストは、名前付きの型だけの試験用のエンティティ型 `pick` と、その型対応（人が書く入力なので、コピーに足す）で、全体の生成を通す。
    項目と入力を同じ値に絞ると、項目と入力のレコード・一覧の表示名・入力画面の選択肢と確認画面の表示名・処理フローの入力・Service のプログラム設計の入力・Web の確定設定が、絞った値になり、
    外した値は、型のレコードと、エンティティのレコードの根拠にだけ残ることを確かめる。
    入力バリデーションのテスト（文字を書く場所に書いた、数・配列・マップ）の期待値を、「先頭のエラーに含まれる」から、エラーの一覧の形
    （入力バリデーションのエラー 1 件・指摘は 1 行・残りは「依存先の生成が成功していません」だけ）に寄せた。
- 修正の再レビュー（`4e79d58..0436fc7`）の指摘の修正（2026-12-04）。
  - コピーして書く値の検査（`copied-choice-writes`）が、操作の前提の条件を読んで、書き込まれうる値を絞るようにした（既存の挙動の変更。指摘 B-1）。
    変更前は、遷移の無い操作が、状態の項目（やほかの enum の項目）をコピーして書くとき、前提の条件で起こりえない値まで「書き込まれうる」として止めた
    （例 前提が `state: todo-ACTIVE` の操作が、状態を履歴にコピーする形で、`from` を `[OPEN, IN_PROGRESS, SUSPENDED]` に絞ると、`CLOSED`・`CANCELED` で止まった。文面の直し方に従うと、絞れなくなる）。
    規則 `source-restrictions` が、受け手そのものを照合する前提（照合が、受け手のエンティティのノード 1 つで、`expect: exists`）の、受け手の束縛への条件のうち、
    コピー元の項目を、決まった値と比べる `equals`・`oneOf` を読む（状態の条件 `state:` は、業務モデルの展開が、状態の項目への `oneOf` にしているので、操作のレコードでは同じ形）。
    書き込まれうる値は、遷移の元の状態の値か、コピー元の選択肢のうち、どの条件にも合う値。読めない形の条件（`notEquals`・`not`・`or`、受け取る値と比べる条件など）は、絞らない（今までどおり）。
    文面の「書き込まれうるのは…」は、根拠（遷移の元の状態／前提の条件／選択肢のすべて）を示す。前提の ID は 3 件まで並べる（変換の語に、配列を文字につなぐものが無い）。
    現在の入力では、生成物は変わらない（この形の操作は、サンプルに無い）。テスト: `TodosFieldCorrectionsTest` の、コピーして書く値のテストに、前提つきの操作（試験用の `copy-guarded`・`copy-fixed`）と、
    遷移の無い操作が状態をコピーする形（作業項目の追加が、履歴に状態を書く）を足した。
  - object の項目の中の項目へ書く効果（`path: frame.kind`）を、その中の項目（`FLD-エンティティ.frame.kind`）で検査するようにした（既存の挙動の変更。指摘 B-2）。
    効果のレコードの `item` は、パスの先頭の項目（`FLD-エンティティ.frame`）なので、書き込み先を `item` で引く検査（入力が項目より緩い `effect-violations`・固定の値 `fixed-writes`・
    コピーして書く値 `copied-writes`）は、どれも当たらなかった（今回より前からの抜け）。規則 `write-target` が、キーを `.` でつないだパスから、項目の ID を作る。
    効果のレコードの形（`item`）は変えていない。パスから作った ID の項目が無い形（マップの値の中の項目 `named.キー.kind`）は、検査の対象にならない（契約の「検査しないもの」に書いた）。
    現在の入力では、生成物は変わらない（サンプルの操作は、キー 1 つのパスか、配列の要素にだけ書く）。テスト: `TodosFieldCorrectionsTest` に 1 件を追加した（試験用の `frame-choice`・`frame-fixed`）。
  - 契約の「検査しないもの」に、2 つを足した（指摘 C-4・C-5。文書だけ）。コピーして書く値の検査が読むのは、操作の対象（`$of: self`）からのコピーだけで、親の文書（`$of: owner`）からのコピーは読まない。
    型に書いた決まりの場所は、配列の中のマップ（`rows[*].*`）とマップの中のマップ（`named.*.*`）も、項目の ID を作らない（試験用のスキーマで、その場所の項目から名指しの値を外しても、止まらないことを確かめた）。

### ステップ 6 で決まったこと・変えたこと（2026-12-04〜）

オーナーの確認済み: ステップ 6-1 では、プログラム設計の置き場所だけを移す（中身と定義の ID は変えない）。Java の型対応とテーマは、詳細設計の全体の方針指定なので、詳細設計に残す。
`design/detail/inputs/application/` のフォルダの名前は変えない（名前の整理は 6-4）。プログラム設計が詳細設計のほかを直接読んでいる箇所は、6-1 では直さない。

- 6-1 プログラム設計を `design/program/` へ移した（2026-12-04）。移動だけで、レコードの ID・値と、変換定義・スキーマ・ビューの `id` は変えていない。
  - 既存の挙動の変更: ファイルの場所が変わる。プログラム設計のファイルや定義をパスで読んでいる外部のスクリプトなどは、読む場所を直す必要がある。`app/` は 1 バイトも変わらない。
  - 移したもの（`git mv`。履歴は残る）:

    | 種類 | 移す前 | 移した後 | 数 |
    |---|---|---|---|
    | 確定項目 | `design/detail/final/application.yaml`・`application-*.yaml`（`application-theme.yaml` を除く） | `design/program/final/` | 11 |
    | 検証結果 | `design/detail/composed/application/{input-check,form-check,process-contract}.yaml` | `design/program/composed/` | 3 |
    | 人が書く入力 | `design/detail/inputs/application/settings.yaml` | `design/program/inputs/settings.yaml` | 1 |
    | アプリの生成記録 | `design/detail/reports/application-files.json` | `design/program/reports/application-files.json` | 1 |
    | 変換定義 | `.yde/transforms/design/detail/application-*.yaml` のうち、上のファイルを作るもの | `.yde/transforms/design/program/` | 14 |
    | スキーマ | `.yde/schemas/design/detail/application-*.yaml` のうち、上のファイルと `settings.yaml` に付くもの | `.yde/schemas/design/program/` | 16 |
    | 生成入力のビュー | `.yde/views/design/detail/input/application-*.yaml` のうち、プログラム設計の変換定義とレポートだけが読むもの | `.yde/views/design/program/input/` | 24 |
    | レビュー用のビュー | `.yde/views/design/detail/review/application-{mapper-methods,row-models,state-types}.yaml` | `.yde/views/design/program/review/` | 3 |

  - 詳細設計に残したもの: Java の型対応（入力 `design/detail/inputs/application/java-types.yaml`・確定値 `final/java-types.yaml`・変換定義 `application-java-types`・
    スキーマ `application-java-type-values`・`application-java-types-input`・`application-java-types`・ビュー `application-java-types-input`・`application-java-types-source`）と、
    テーマ（確定値 `final/application-theme.yaml`・検証結果 `composed/appearance/input-check.yaml`・変換定義 `application-theme`・`application-theme-input-gate`・
    スキーマ `application-theme`・`application-theme-ledger`・`application-theme-values`・ビュー `application-theme-input`・`application-theme-ledger-input`・`application-theme-values`）。
    DDL のレポート（`design/detail/reports/ddl/`）も残した。
  - スキーマとビューの振り分けのルール: それを読む（それが付く）のが、プログラム設計のファイル・変換定義・アプリのレポートだけなら移す。詳細設計の変換定義も読むなら残す
    （例 ビュー `application-java-types-input` は `detail-pages-operations` が、`application-theme-input` は `detail-screen-styles` が読む）。
    読む元が詳細設計のファイルでも、参照元がプログラム設計の変換定義だけのビューは移した
    （`application-tables-input`・`application-columns-input`・`application-physical-table-input`・`application-physical-column-input`・`application-reference-input`）。
  - 生成物の差分は、先頭のコメントの 1 行（生成の定義の場所 `design/detail/…` → `design/program/…`）だけ（14 本。本文は同じ）。
    `settings.yaml` と `application-files.json` は、内容が同じまま場所だけが変わった。
  - 一緒に直したもの: 変換定義の `output` と `$validate` の文書名、スキーマの `match`、ビューの `fileGlob`、レポート `application-outputs` の出力先
    （スクリプトが一時領域に書く実行用の一覧。`design/program/reports/application-outputs.json`）、スクリプト（`generate-app.py`・`*.ps1` の生成記録の場所）、
    テスト（`Todos*Test` のパスと、プログラム設計の変換定義をコピーして試す定義の置き場所）、文書、設計の地図の設定（`scripts/design-map.json`）。
  - 規則ライブラリ `process-records`（`.yde/transforms/design/detail/lib-process-records.yaml`）は、取り込むのがプログラム設計の 4 本だけだが、
    6-1 の対象（`application-*.yaml`）に入っていないので、詳細設計の置き場所に残した。
  - まだ残っていること（6-1 では直していない）: プログラム設計の変換定義 6 本が、基本設計のメッセージ（`design/basic/final/messages.yaml`）を直接読んでいる。
    `application-service-inputs`・`application-service-bindings`・`application-service-programs`・`application-process-gate` は、規則ライブラリ `process-records` の規則がビュー `basic-model-messages` を読み、
    `application-web-forms`・`application-web` は、ビュー `messages-input` を読む。業務モデルを直接読む箇所は無い（`$of: model` は、`$validate` に渡す設計のスキーマの宣言を読むだけ）。
  - 設計の地図: 進み具合のページで、ステップ 6 のタスク 17 件のうち、置き場所を移す 13 件が済みになった（残りは、基本設計の人の入力をまとめ直す 4 件）。
    プログラム設計の箱 9 つは、すべて目標の形になった。理想のファイル体系のページの「置き場所を移す」の箱 9 つは、「いまと同じ形」になった。

オーナーの確認済み（ステップ 6-2）: 基本設計の人が書く入力を `policies.yaml` と `decisions.yaml` の 2 ファイルにする。個別のオーバーライドの ID を `BDEC-` に統一する（`COR-` を無くす）。
区分の割当（`SPC-class-ENT-…` の 4 件）を個別のオーバーライド（対象 `ENT-…`、`set: {entityClass: CLS-…}`）に書き換えて、方式 `entity-class` を無くす。

- 6-2 基本設計の人が書く入力を、全体の方針指定（`design/basic/inputs/policies.yaml`）と個別のオーバーライド（`design/basic/inputs/decisions.yaml`）の 2 ファイルにまとめた（2026-12-04）。
  変えたのは、サンプルの入力・定義・スキーマ・ビュー・テスト・スクリプト・文書だけである（本体は変えていない）。対応範囲と検査の正は [エンティティの生成の契約](entity-generation-contract.md)。
  - 既存の挙動の変更:
    - 入力のファイルと ID の形が変わる。古い 4 ファイル（`entities/additions.yaml`・`entities/corrections.yaml`・`operations/corrections.yaml`・`screens/corrections.yaml`）は読まれない
      （置いても、どのスキーマにも一致しないので、検証も適用もされない）。入力を複数のファイルに分ける書き方（`corrections-*.yaml`・`additions-*.yaml`）も無くなった。
    - 古い形の入力は止まる。ID が `COR-` のオーバーライドは、ID の形（`^BDEC-\S+$`）で止まり、一覧のキー `corrections` は、スキーマに無い項目として止まる。
    - 方式 `entity-class` が無くなった。書くと、対応していない方式として止まり、文面が書き直す先（個別のオーバーライドの `entityClass`）を示す。
      「オーバーライドが方式の指定より優先する」の合成（規則の既定値 `rule` と個別指定 `individual`）は、区分については無くなった。区分は、個別のオーバーライドだけで決まる。
    - 同じエンティティに区分を 2 回割り当てたとき: 同じ区分なら通り（根拠に 2 件とも残る）、違う区分なら合成の衝突で止まる（これまでのオーバーライド同士と同じ）。
      方式の指定の重複（同じエンティティへの `entity-class` が 2 件）を止めていた検査は、方式と一緒に無くなった。
    - 2 ファイルは、どちらも必ず置く。先頭の `inputId`（`INPUT-basic-policies`・`INPUT-basic-decisions`）を読めないと、入力バリデーションが止める（新しい検査。下の「入力バリデーション」）。
    - ID の重複のエラーの文面と場所が変わった。ファイル全体の検証が、書いた場所を 2 か所とも示す（`design/basic/inputs/decisions.yaml:[decisions, 4]: ID「BDEC-900」がこの文書内で重複しています`）。
      入力バリデーションが独自の文面（`…の ID が重複しています`）で止めていた検査は、届かなくなったので削除した。対象の種類が違っても、同じ ID は止まる。
    - 操作の入力（`PRM-`）へ書いた、値の種類の合わない属性（`maxLength: abc` など）の文面が変わった。これまでは、ファイルのスキーマの型（`「最大の長さ」は数値である必要があります`）で止まっていた。
      いまは、操作の変換定義の検査（`…は受け付けません。maxLength は、数で書きます…`）で止まる。`set` を、対象の種類を問わない 1 つの形にしたためである（次の「スキーマ」）。
    - 画面の一覧に書いた操作の入力（`PRM-`）のように、「書くファイルが違う」ことで止まっていた入力は、1 つの一覧になったので、そのまま適用される。
  - 入力の対応:

    | 前 | 後 |
    |---|---|
    | `entities/additions.yaml` の `additions`（`ADD-001`・`ADD-002`） | `policies.yaml` の `additions`（書き方と ID は同じ） |
    | `entities/corrections.yaml` の `specifications` のうち `SPC-optimistic-lock` | `policies.yaml` の `specifications`（書き方と ID は同じ） |
    | `entities/corrections.yaml` の `specifications` のうち `SPC-class-ENT-…`（方式 `entity-class`。4 件） | `decisions.yaml` の `BDEC-001`〜`BDEC-004`（対象 `ENT-…`、`set: {entityClass: CLS-…}`） |
    | `entities/corrections.yaml` の `corrections`（`COR-`。エンティティ・項目・区分・エンティティの操作） | `decisions.yaml` の `decisions`（`BDEC-`） |
    | `operations/corrections.yaml` の `corrections`（`COR-`。操作・操作の入力） | 同上 |
    | `screens/corrections.yaml` の `corrections`（`COR-`。画面・絞り込み・セクションと表・ボタン） | 同上 |
    | `decisions.yaml` の `decisions`（`BDEC-`。メッセージ） | 同上 |

  - スキーマ（5 本 → 2 本）: `basic-additions`・`basic-corrections`・`basic-operation-corrections`・`basic-screen-corrections` を削除し、`basic-policies` を追加した。`basic-decisions` は、すべての種類の対象を受け付ける形にした。
    契約のスキーマ（`basic-design-contract`）の型は、`全体の方針指定`（`inputId`・`additions`・`specifications`）と `個別のオーバーライド一覧`（`inputId`・`decisions`）にして、
    `オーバーライドと指定一覧`・`追加一覧`・`text-setting-entity-class`（方式 `entity-class` の設定）を削除した。対象の形は `オーバーライドの対象`（接頭辞の一覧）で決める。
    `set` は、対象の種類を問わないマップである（本体のスキーマは、対象の接頭辞で `set` のキーを切り替えられない。UX-423）。
    対象の種類ごとの `set` のキーは、入力バリデーションの行の検査（次）が止める。
  - 入力バリデーション: 変換定義は `basic-document-input-gate` の 1 本のまま。2 ファイルを、それぞれ 1 件の行（`inputId`）として読んで、ファイル全体をスキーマで検証する（エラーは、書いたファイルと場所で出る）。
    行ごとの検査（対象の種類ごとの `set` のキー・方式・設定）のスキーマは、`basic-entity-input-gate` を `basic-input-gate` に変えた（検証する文書も `input-gate.yaml` の 1 つ。操作・画面・メッセージの `set` のキーの検査を追加した）。
    新しい検査: 2 ファイルのどちらかを `inputId` の行として読めないとき（ファイルが無い・`inputId` が違う・文字でない）は、止める。
    読めないと、ファイル全体の検証が行われず、ID を読めない要素が黙って読まれなくなるためである（UX-411 の残りを塞いだ）。
  - ビュー（`.yde/views/design/basic/input/`）: `basic-description-corrections-input`・`basic-operation-corrections-input`・`basic-operation-corrections`・`basic-screen-corrections-input`・`basic-screen-corrections` を削除した。
    `basic-decisions-input`（1 件ずつ。行は `BDEC-*`）と `basic-decisions`（ファイル全体）が、すべての種類のオーバーライドを読む。`basic-policies`（ファイル全体）を追加した。
    `basic-specifications-input`・`basic-additions-input` は、読む先を `policies.yaml` にした（ID は同じ）。重複を数えるための列 `occurrences` は、3 本とも削除した。
  - 各変換定義は、`decisions` の一覧から、対象の接頭辞で自分の扱う種類だけを選ぶ（`basic-entities` は `ENT-`・`FLD-`・`OPS-`、`basic-classes` は `CLS-`、`basic-operations` は `ACT-`・`PRM-`、
    `basic-screens` は `SCR-`・`FLT-`・`SEC-`・`BTN-`、`basic-messages` は `MSG-`）。どの定義も扱わない対象は、入力バリデーションが対象の形で止め、存在しない ID は、その種類のレコードを作る定義が合成で止める
    （契約の「対象の種類」と「検査の段」の表）。
  - 生成物の差分は、`design/basic/final/entities/{category,tag,todo,todo-task}.yaml` の根拠（`origins`）の 1 件ずつだけ
    （`kind: rule`・`source: SPC-class-ENT-…` → `kind: correction`・`source: BDEC-00x`。区分の値 `entityClass` は同じ）。
    検証結果（`design/basic/composed/**`）、詳細設計、プログラム設計、`app/` は、1 バイトも変わらない。
  - 一緒に直したもの: テスト（`Todos*Test`。入力を書く場所と ID を新しい形にして、1 つの一覧に種類の違う対象を並べる試験と、古い形の入力が止まる試験を追加した）、
    設計の地図の設定とスクリプト（`scripts/design-map.json`・`design-map.py`。`design-map.py` は、入力バリデーションが検証する人の入力のファイルを、変換定義の出力として数えないようにした）、文書、`AGENTS.md`（基本設計の入力の説明）。
  - 設計の地図: 5 枚を作り直した。進み具合のページで、6-2 のタスク 5 件（`policies.yaml` が在る・古い 4 ファイルが無い。`entities/corrections.yaml` が無いことを、条件に 1 件追加した）が済みになり、
    タスクは 100 件のうち 100 件が済み、箱は 51 のうち 51 が目標の形になった（6-1 の後は、99 件のうち 95 件、51 のうち 49）。
    理想のファイル体系のページの「全体の方針指定」と「個別のオーバーライド」（基本設計）の箱は、「いまと同じ形」になった。

オーナーの確認済み（ステップ 6-3）: 詳細設計の個別のオーバーライドを、`design/detail/inputs/decisions.yaml` の 1 つの一覧にまとめる（`tables/corrections.yaml` と `DCOR-` を無くして、ID を `DDEC-` に統一する）。
テーブルの種類の `set` のキーは、物理設計の決定に絞る。

- 6-3 詳細設計のテーブルへのオーバーライドを、`design/detail/inputs/decisions.yaml` にまとめた（2026-12-07）。
  変えたのは、サンプルの入力・定義・スキーマ・ビュー・テスト・スクリプト・文書だけである（本体は変えていない）。対象の種類・置き換えられる属性・検査の段の正は、
  [移行計画](system-model-plan.md)「詳細設計の個別のオーバーライド」。
  - 既存の挙動の変更:
    - 入力のファイルと ID の形が変わる。`design/detail/inputs/tables/corrections.yaml` は読まれない（置いても、どのスキーマにも一致しないので、検証も適用もされない。UX-425）。
      テーブル・カラム・索引・外部キー・型対応表の行へのオーバーライドは、`decisions.yaml` の `decisions` に、ほかの種類と並べて書く。
    - 古い形の入力は止まる。ID が `DCOR-` のオーバーライドは、ID の形（`^DDEC-\S+$`）で止まり、文面が書き直す先（`DDEC-…`）を示す。一覧のキー `corrections` は、スキーマに無い項目として止まる。
    - テーブルの種類の `set` に書けるキーが決まった（これまでは `any` で、どのキーも通った）。対象の種類で置き換えられないキーは、入力バリデーションが止める
      （レコードの ID・生成元・並び・基本設計から届く値は、`set` に無い項目として。ほかの種類のキーは、検査 `table-attribute` が）。
      例: `COL-…` に `maxLength`・`source`・`seq`、`TBL-…` に `sqlType`、`FK-…` に `columns`、`SQL-…` に `description`。
    - テーブルの種類へのオーバーライドも、入力バリデーションが検証する。これまで、`tables/corrections.yaml` は入力バリデーションの対象でなく、生成で止まるのは、存在しない対象（`detail-tables` の合成）と、
      オーバーライドの後のレコードの型と参照（`system-final`）だけだった。そのため、同じ ID を 2 回書いても、ID の形が違っても（`DCOR-1`）、要素に知らないキーを書いても、`generate` は `errors: []` で適用した
      （生成元 `source` も、参照できる ID を書けば置き換えられた）。いまは、どれもファイル全体の検証で止まる。対象にできない種類の ID（知らない接頭辞。`ENC-…`・基本設計の `ENT-…` など）も、対象の形で止まる。
    - 入力を複数のファイルに分ける書き方（`tables/corrections-*.yaml`）は、無くなった。
    - ID を読めない要素（`id: [DDEC-900]`）と、読めない `inputId`（別の値・配列・ファイルが無い）が止まる（UX-424。これまでは `errors: []` で、その要素やファイルが黙って読まれなかった）。
      方式の指定（`specifications.yaml`）にも同じ穴があったので、同じ方法で塞いだ（`id: [DSPC-001]` と書くと、論理削除が黙って外れていた）。2 ファイルは、どちらも必ず置く。
    - ID の重複は、対象の種類が違っても止まる（1 つの一覧になったため。これまでは、テーブルの分とほかの分でファイルが違ったので、同じ番号を使えた）。
    - テーブルアクセスのメソッド（`MTH-`）の名前（`set.name`）の形の検査は、項目の `pattern` から、条件 `method-name` に移した（`name` は、テーブルの種類では別の形の名前を書くため）。
      止まる入力は同じで、文面が変わる（`オーバーライド … のメソッドの名前（set.name）は、小文字で始まる英数字で書きます…`）。
    - テーブル設計書のビュー（概要・カラム一覧・索引・外部キー）と型対応表のビューの「オーバーライド」の列を削除した（次の「ビュー」）。
      この列は、UX-430 で戻した（2026-12-09。下の「テーブル設計書のビューの「オーバーライド」の列を戻した」の項）。
  - 入力の対応:

    | 前 | 後 |
    |---|---|
    | `tables/corrections.yaml` の `corrections`（`DCOR-`。テーブル・カラム・索引・外部キー・型対応表の行） | `decisions.yaml` の `decisions`（`DDEC-`。対象と `set` の書き方は同じ。`set` のキーは絞った） |
    | `decisions.yaml` の `decisions`（`DDEC-`。状態の型・判定・テーブルアクセス・処理・例外・画面のクラス・Form・Controller・ハンドラ・セッション属性） | 同上（書き方と ID は同じ） |
    | `tables/ledger.yaml`（台帳）・`tables/sql-types.yaml`（型対応表）・`specifications.yaml`（方式の指定） | そのまま |

  - スキーマ（2 本 → 1 本）: `detail-corrections` を削除し、`detail-decisions` が、すべての種類の対象を受け付ける。対象の形は `オーバーライドの対象`（接頭辞の一覧。16 種）で決める。
    `set` は、キーを並べた閉じた形（`unknownFields: error`）で、テーブルの種類のキー（`primaryKeyName`・`label`・`description`・`sqlType`・`notNull`・`unique`・`columns`・`onDelete`・`sql`・`literal`）を追加した。
    テーブルの種類のキーの値は `any` にした（値の型と参照先は、これまでどおり、オーバーライドの後のレコードを `system-final` が検証する。既存のテストが、この止まり方を検証しているため）。
    対象の種類では `set` の形を切り替えられないので（UX-423）、ほかの種類のキーを書いたテーブルの種類のオーバーライドは、スキーマでは止まらない。入力バリデーションの検査が止める（次）。
    条件を追加した: `text-id`（ID が文字でない）、`no-dcor-id`（`DCOR-` の ID に、書き直す先を示す）、`table-keeps-identity`・`table-keeps-basic-values`（テーブルの種類に、ID・生成元・並び・基本設計から届く値を書いたときに、直す場所を示す）、`method-name`。
    方式の指定のスキーマ `detail-specifications` にも、`text-id`・`text-rule`・`text-target`・`text-reason` を追加した。
  - 入力バリデーション: 変換定義は `detail-document-input-gate` の 1 本のまま。`decisions.yaml` と `specifications.yaml` を、それぞれ 1 件の行（`inputId`）として読んで、ファイル全体をスキーマで検証する（これは前から）。
    検査（`checks`）を 2 つ追加した。(1) 2 ファイルのどちらかを `inputId` の行として読めないときは、止める。(2) テーブルの種類へのオーバーライドの `set` のキーを、対象の種類ごとの一覧と照らす（規則 `table-attribute`）。
    基本設計の 6-2 は、行ごとの検査を別のスキーマ（`basic-input-gate`）に持つが、ここでは、キーの一覧だけなので、変換定義の検査に書いた（スキーマと検証する文書を増やさない）。
  - 変換定義: `detail-tables` は、`decisions` の一覧から、対象の接頭辞（`TBL-`・`COL-`・`IDX-`・`FK-`・`SQL-`）で自分の扱う種類だけを選ぶ（ほかの定義は、前からこの形）。
    適用の規則（`$compose`。優先度 `individual`、根拠はオーバーライドの ID）は変えていない。
  - ビュー: `detail-corrections-input` を削除した。`detail-decisions-input`（1 件ずつ。行は `DDEC-*`）と `detail-decisions`（ファイル全体）が、すべての種類のオーバーライドを読む。
    テーブル設計書のビュー 4 本（`table-definition-summary`・`table-definition-columns`・`table-definition-indexes`・`table-definition-foreign-keys`）と型対応表のビュー `sql-type-map` の
    「オーバーライド」の列（スキーマ `detail-corrections` の文書からの参照を逆にたどる）を削除した。対象は文字で、ID 参照ではないので、逆にたどれない。
    適用したオーバーライドは、詳細設計項目一覧（`design/detail/final/tables.yaml`）の `decisions` に残る。
    （UX-430 で、レコードの根拠 `origins` を読む列として戻した。下の「テーブル設計書のビューの「オーバーライド」の列を戻した」の項。）
  - 置き換えられる属性（テーブルの種類）: テーブルは `name`・`primaryKeyName`・`label`、カラムは `name`・`sqlType`・`notNull`・`label`・`description`、索引は `name`・`unique`・`columns`、
    外部キーは `name`・`onDelete`、型対応表の行は `sql`・`literal`。外した属性と理由は、契約の節の表にある。
  - 生成物の差分は無い（`design/**/final/**`・`design/**/composed/**`・`design/detail/reports/`・`app/` は、1 バイトも変わらない。どちらの一覧も空だったため）。
  - 一緒に直したもの: テスト（`TodosSystemDocumentsTest`・`TodosJavaModelsTest`・`TodosMappersTest`・`TodosServiceBindingsTest`。入力を書く場所と ID を新しい形にして、
    1 つの一覧に種類の違う対象を並べる試験と、置き換えられない属性・古い形・読めない ID と `inputId` が止まる試験を追加した）、設計の地図の設定（`scripts/design-map.json`）、文書、`AGENTS.md`（詳細設計の入力の説明）。
  - 設計の地図: 5 枚を作り直した。進み具合のページで、6-3 のタスク 1 件（`tables/corrections.yaml` が無い）が済みになり、タスクは 101 件のうち 101 件が済み、箱は 51 のうち 51 が目標の形のままである。
    理想のファイル体系のページの「個別のオーバーライド」（詳細設計）の箱は、読む元から `tables/corrections.yaml` を外した（「まとめ直す」のままにしてある。台帳・方式の指定・画面のクラスの置き場所と名前の整理が、6-4 に残るため）。
  - 見つけたこと（直していない。devtrack に登録した）: 詳細設計のほかの人の入力（画面のクラスの台帳・Java の型対応・テーマ・テーブルの台帳・型対応表）にも、ID を読めない要素と読めない `inputId` の穴がある（UX-426）。
    テーブルの種類へのオーバーライドの、文字で書く値に配列・マップを書くと、`system-final` は警告だけで通し、後の定義が分かりにくい文面で止める（UX-427）。

- 6-2・6-3 のレビューの指摘の修正（2026-12-07）。人が書く入力の検証を強くした。変えたのは、サンプルのスキーマ・定義・ビュー・テスト・文書だけである（本体・入力のファイル・生成物は変えていない）。
  - `set` のキーと値の型を、入力のスキーマで決める（基本設計・詳細設計とも同じ形）。
    `set` は、すべての種類のキーを並べた 1 つの object（`unknownFields: error`）にして、種類ごとの絞り込みを、条件（`set-fits-<種類>`。「この種類では置き換えられないキーが、`set` に無いこと」）で書いた。
    本体のスキーマは、対象の接頭辞で `set` の形を切り替えられないが、条件の `where`（対象の接頭辞）と `or`（キーがあること）で、同じ範囲を書けた（UX-423 を解決した）。
    基本設計は、数・真偽値で書く属性（`minLength`・`maxLength`・`min`・`max`、`required`・`multiline`）を、項目の型で宣言した。詳細設計は、文字で書く値を条件 `text-set-<キー>`、真偽値を項目の型と条件 `flag-set-<キー>` で決めた（UX-427 を解決した）。
    何も置き換えないオーバーライド（`set: {}`）は、どちらも、条件 `set-not-empty` で止める。
  - 詳細設計の入力バリデーション（`detail-document-input-gate`）の、テーブルの種類のキーの検査（`checks` の規則 `table-attribute`）は、削除した（スキーマの条件が先に止めるので、届かなくなったため）。
    基本設計の、行ごとの検査（スキーマ `basic-input-gate`。属性 1 つを 1 行にして、どの属性かを示す）は、残した（スキーマの条件と一緒に出る。エラーは 2 行になる）。
  - 既存の挙動の変更:
    - 基本設計: `./yde validate` と、対象の種類の定義が実行されない部分生成（例 `generate <ws> basic-classes`）でも、`set` に無いキー・対象の種類に合わないキー・数と真偽値の属性に書いた文字・空の `set` が止まる
      （6-2 の後は、`set` が、値の型を決めないマップだったので、`validate` は指摘せず、値の型は、対象の種類の定義が実行される生成だけが止めていた。6-2 より前に、操作・画面・メッセージの入力のスキーマが止めていた範囲に戻した）。
    - 基本設計: 数・真偽値の属性に書いた文字（`maxLength: abc`・`max: ''`・`required: abc`・`required: 'true'`・`multiline: 1`）のエラーの文面が変わる。
      変換定義の検査の文面（`basic-entities: オーバーライド …（対象 … の maxLength）は受け付けません。maxLength は、数で書きます…`）から、入力のスキーマの文面
      （`basic-document-input-gate.input: … design/basic/inputs/decisions.yaml:[decisions, n, set, maxLength]: 「最大の長さ」は数値である必要があります（現在値: abc）`）になる。
      項目の型で止まらない値（配列・マップ・null・引用符を付けた数）は、これまで通り、変換定義の検査が止める。
    - 基本設計: 空の `set`（`set: {}`）が止まる（これまでは、行の検査の行にならず、対象が存在しなくても `errors: []` だった）。
    - 詳細設計: 対象の種類に合わないキーの文面が変わる（`detail-document-input-gate: オーバーライド DDEC-…（対象 … の …）は、置き換えられない属性です。…` から、
      `detail-document-input-gate.input: … design/detail/inputs/decisions.yaml:[decisions, n]: オーバーライド DDEC-… の set に、…（XXX-）では置き換えられない属性があります。…`）。`./yde validate` でも指摘される。
    - 詳細設計: テーブルの種類でない対象（`ENM-`〜`SES-`）の、対象の種類に合わないキーが、`./yde validate` と、ほかの種類の部分生成でも止まる（これまでは、その種類のレコードを作る定義だけが止めていた）。
    - 詳細設計: 文字で書く値に書いた配列・マップ・数と、真偽値で書く値（`notNull`・`unique`）に書いた文字・配列・マップ、空の `set` が、入力バリデーションで止まる
      （これまでは、`SES-…` の `key: [a]`・`EXC-…` の `class: {a: b}`・`COL-…` の `notNull: [true]`・`SES-…` の `set: {}` が `errors: []` で、`COL-…` の `name: [a, b]` などは、後の定義の分かりにくい文面で止まっていた）。
      `notNull: maybe` は、`system-final` ではなく、入力バリデーションで止まる（`…[decisions, n, set, notNull]: 「NOT NULL」は真偽値である必要があります（現在値: maybe）`）。
      選択肢に無い値（`onDelete: wrong`）と存在しない参照先（`sqlType: SQL-nothing`）は、これまで通り `system-final` が止める。
  - 入力のフォルダにある、読まれないファイルを指摘する（UX-425 を解決した）。`design/basic/inputs/`・`design/detail/inputs/`・`design/program/inputs/` に、
    受け皿のスキーマ（`basic-unread-inputs`・`detail-unread-inputs`・`program-unread-inputs`。`match` は `design/<工程>/inputs/**/*.yaml`。必ずエラーになる条件つき）を置いた。
    どの入力のスキーマにも一致しない YAML（古い場所のファイル・名前を書き間違えたファイル・分けたファイル）は、ここに一致して、`./yde validate` が、ファイルの場所で指摘する。
    生成は、受け皿の ID を読むビュー（スキーマと同じ名前）と、入力バリデーション（`basic-document-input-gate`・`detail-document-input-gate`・`application-input-gate`）の検査 `$fail` が、
    そこに書かれた ID（`inputId` と、一覧の要素の `id`）ごとに止める。正しい入力のファイルには、それぞれのスキーマが先に一致する（スキーマは、スキーマのファイルの場所の順で、最初に一致したものが付く）。
    制限: ID を 1 つも持たないファイルは、生成では止められない（`./yde validate` は指摘する）。生成の文面には、ファイルの場所を出せない（ビューの行に、文書の場所が無いので、ID を出す）。
  - 2 ファイルの `inputId` を入れ替えた入力を止める。入力バリデーションの検査は、ファイル全体を読むビューに行があるかではなく、そのファイルから読めたか（列 `record` の `inputId`）を見る
    （基本設計・詳細設計とも。これまでは、行があるので通り、ファイル全体の検証が行われないまま、ID を読めない要素が黙って読まれなかった）。
  - 詳細設計とプログラム設計の、ほかの人が書く入力にも、同じ検査を入れた（UX-426 を解決した）。先頭の `inputId` を読めない（別の値・配列・ファイルが無い）と、入力バリデーションの検査が、ファイルと、書く `inputId` を示して止める。
    詳細設計項目台帳（`tables/ledger.yaml`）・型対応表（`tables/sql-types.yaml`）・Java の型対応（`application/java-types.yaml`）は `detail-document-input-gate`、
    画面デザイン台帳（`appearance/theme.yaml`）と画面のクラスの追加（`appearance/classes.yaml`）は `application-theme-input-gate`（ステップ 6-4 で、`detail-document-input-gate` にまとめた）、`settings.yaml` は `application-input-gate` が検査する。
    `application-java-types` は、`detail-document-input-gate` に依存させた（入力を読めないと、この定義は、エラーを出さずに何も作らないため。UX-429）。
    ID が文字でない要素は、画面のクラスの追加（`DCSS-`）は、ファイル全体の検証（スキーマ `detail-appearance-classes` の条件 `text-id`）が、台帳の索引と型対応表の行は、`detail-document-input-gate` の検査が止める
    （スキーマ `detail-ledger`・`detail-sql-types` にも条件 `text-id` を追加した。`./yde validate` が指摘する）。
    台帳と型対応表は、参照先（テーブル・カラム・論理型のレコード）が生成の途中でできるので、入力バリデーションでは、ファイル全体をスキーマで検証していない。
  - 既存の挙動の変更（入力のファイル）:
    - 入力のフォルダにある、どの入力のスキーマにも一致しない YAML が、`./yde validate` のエラーになる。ID を持つものは、生成も止まる（これまでは、何も指摘されなかった）。
    - 2 ファイルの `inputId` を入れ替えた入力が、生成で止まる（これまでは `errors: []`）。
    - 画面のクラスの追加（`appearance/classes.yaml`）は、必ず置く（これまで、ファイルが無いか、`inputId` を読めないと、追加したクラスが無いまま生成されていた。追加が無いときは `additions: []`）。
      要素の `id` が文字でない（`id: [DCSS-001]`）と、ファイル全体の検証で止まる（これまでは、そのクラスが黙って外れた）。
    - 画面デザイン台帳・Java の型対応・`settings.yaml` の `inputId` を読めないときの文面が変わる（これまでは、後の定義の「依存先の生成が成功していません」だけ）。
      詳細設計項目台帳・型対応表の、読めない `inputId`・ファイルが無い・文字でない ID の文面も変わる（これまでは、`detail-tables` の合成のエラー。例 `…$compose（(root)）.additions は配列で書きます`）。
      これらは、`detail-document-input-gate` が止めるので、テーブルを作らない部分生成（例 `generate <ws> detail-session`）でも止まる。
  - 古い語と名前の整理。設計の網羅の検査（スキーマ `design-coverage` の条件 `entity-has-class`）の文面を、いまの書き方（個別のオーバーライド。対象 `ENT-…`、`set` の `entityClass`）を示す文面にした
    （これまでは「区分をオーバーライド・指定一覧に指定してください」。区分は、方式の指定では割り当てられない）。
    スキーマ `basic-input-gate` の、重複していた条件 ID `operation-attributes` を分けた（エンティティの操作 `OPS-` の条件を `entity-operation-attributes` にした。条件の ID だけで、文面は変わらない）。
    変換定義 `basic-operations`・`basic-screens` の規則 `composed-items` の引数名 `corrections` を `decisions` にした（名前だけ。結果は変わらない）。
  - テーブル設計書のビューの「オーバーライド」の列（6-3 で削除した 5 本）は、戻していない。生成物（`design/detail/final/tables.yaml`）の形を変えずに戻す方法が無かった
    （ビューは、行の ID と値が一致する別の文書の要素を取得できない。`tables.yaml` の `decisions` の要素は ID を持たない）。
    戻すには、レコードに、適用したオーバーライドの ID を書く（生成物の形が変わる）か、本体のビューに、値の一致で別の行を取得する列を追加する（UX-430）。
    （前者の方法で戻した。2026-12-09。下の「テーブル設計書のビューの「オーバーライド」の列を戻した」の項。）

オーナーの確認済み（ステップ 6-4）: 検証結果（`composed/` の下）の名前を、段ごとに `input-check.yaml`（入力バリデーションの結果）と `review.yaml`（段の全体の検査の結果）に揃える。
`documents/` のフォルダは無くす。計画文書と、進み具合の定義を現状に合わせる。詳細設計の人が書く入力（7 ファイル）を、基本設計と同じ 2 つの役割にどうまとめるかは、確認中（6-4 では変えない）。
これに合わせて、テーマの入力バリデーションを詳細設計の入力バリデーションにまとめ（段ごとに `input-check.yaml` を 1 つにするため）、
プログラム設計だけが使う定義をプログラム設計の置き場所へ移した（UX-422 の 3。置き場所のルールは、6-1 と同じ「参照元の段に置く」）。

- 6-4 検証結果のファイルの名前を揃え、プログラム設計だけが使う定義を移し、計画文書と設計の地図を現状に合わせた（2026-12-07）。
  変えたのは、サンプルの定義・スキーマ・生成物の場所・テスト・設計の地図・文書だけである（本体と、人が書く入力のファイルは変えていない）。変換定義・スキーマ・ビューの `id` と、生成物のレコードの ID は変えていない。
  - 既存の挙動の変更:
    - 検証結果のファイルの場所が変わる。検証結果をパスで読んでいる外部のスクリプトなどは、読む場所を直す必要がある。
    - テーマ（画面デザイン台帳 `appearance/theme.yaml`）と画面のクラスの追加（`appearance/classes.yaml`）の入力エラーが、詳細設計のどの部分生成でも止まる（例 `generate <ws> detail-session`。
      これまでは、テーマと画面のクラスを作る定義 `application-theme`・`detail-screen-styles` と、その下流だけが止まった）。全体の生成のエラーは、5 件から 27 件になる（入力バリデーションの 1 件と、それに依存する定義の「依存先の生成が成功していません」）。
    - テーマだけを作る部分生成（`generate <ws> application-theme`）が、詳細設計のほかの入力（個別のオーバーライド・方式の指定・台帳・型対応表・Java の型対応・読まれないファイル）の入力エラーでも止まる。
    - テーマと画面のクラスの追加のエラーの文面は、先頭の定義の ID だけが変わる（`application-theme-input-gate…` → `detail-document-input-gate…`。後ろは同じ）。
      作業用のコピーで、11 通りの入力エラー（`inputId` が別の値・配列、ファイルが無い、色・単位・出力方式の不正な値、知らないキー、`id` の配列）を、まとめる前と後で実行して、文面が同じことをチェックした。
      入力バリデーションが止めない入力エラー（クラス名 `class` に書いた配列。前も後も、`detail-screen-styles` が止める）は、変わらない（devtrack UX-433）。
    - 定義 `application-theme-input-gate` と、その出力 `design/detail/composed/appearance/input-check.yaml`（レコードの ID `SYS-application-theme-input-check`）は、無くなった。
  - 検証結果の対応（`git mv`。内容は同じ）:

    | 前 | 後 | 作る変換定義 |
    |---|---|---|
    | `design/basic/composed/documents/input-check.yaml` | `design/basic/composed/input-check.yaml` | `basic-document-input-gate` |
    | `design/basic/composed/final.yaml` | `design/basic/composed/review.yaml` | `basic-final` |
    | `design/detail/composed/documents/input-check.yaml` | `design/detail/composed/input-check.yaml` | `detail-document-input-gate` |
    | `design/detail/composed/appearance/input-check.yaml` | 無くした（上の `input-check.yaml` にまとめた） | `application-theme-input-gate`（削除した） |
    | `design/detail/composed/review.yaml` | そのまま | `system-final` |
    | `design/program/composed/{input-check,form-check,process-contract}.yaml` | そのまま | `application-input-gate`・`application-form-gate`・`application-process-gate` |

  - スキーマの `match`: `basic-final` は `design/basic/composed/review.yaml`、`system-input-check` は `design/{basic,detail}/composed/input-check.yaml` にした。
    プログラム設計の `input-check.yaml` には、これまでどおり `application-input-check`（`match: design/program/composed/*-check.yaml`）が付く。
    `system-input-check` の `match` を `design/*/composed/input-check.yaml` と書くと、プログラム設計の `input-check.yaml` にも一致して、先に読まれる `system-input-check` が付く
    （スキーマは、スキーマのファイルの場所の順で、最初に一致したものが付く。`common/` は `program/` より前）ので、段の名前を並べて書いた。
  - テーマの入力バリデーションのまとめ方: `detail-document-input-gate` の `$validate` に、スキーマ 3 本（`application-theme-values`・`application-theme-ledger`・`detail-appearance-classes`）と、
    文書 2 つ（`theme.yaml`・`classes.yaml`）を追加し、「ファイルを読めない」の検査（`checks` の `$fail`）に、2 ファイルの分を追加した。
    `application-theme`・`detail-screen-styles` の `dependsOn` は、`detail-document-input-gate` にした。循環はできない（入力バリデーションは、どの定義にも依存しない）。いまの入力は、そのまま通る。
  - プログラム設計の置き場所へ移したもの（`git mv`。`id` は同じ。UX-422 の 3）:

    | 種類 | 移す前 | 移した後 | 数 |
    |---|---|---|---|
    | 規則ライブラリ | `.yde/transforms/design/detail/lib-process-records.yaml`（`process-records`） | `.yde/transforms/design/program/` | 1 |
    | 生成入力のビュー | `.yde/views/design/detail/input/` の `detail-model-controllers`・`detail-model-forms`・`detail-model-pages-details`・`detail-model-pages-operations`・`detail-model-session-attributes`・`error-handling-input` | `.yde/views/design/program/input/` | 6 |
    | 生成入力のビュー（同じ条件だったもの） | `.yde/views/design/detail/input/` の `detail-model-methods`・`detail-model-status-constants` | `.yde/views/design/program/input/` | 2 |

    `detail-model-methods` は、規則ライブラリ `process-records` と `application-web`・`application-web-bindings` だけが、`detail-model-status-constants` は、規則ライブラリだけが読む
    （規則ライブラリを移すと、参照元がプログラム設計の変換定義だけになる）。
  - 詳細設計の置き場所に残したもの: 詳細設計の変換定義も読むビュー（`detail-model-processes`・`detail-model-table-access`・`detail-model-pages-lists`・`detail-model-status`・`application-java-types-input` など）。
    アプリのレポートが読むビュー（`application-theme-input`＝`application-web` と、レポート `app-theme-css`・`app-design-preview`・`app-design-preview-controller` が読む。
    `detail-model-screen-styles`＝同じレポート 3 本だけが読む）は、レポートが読むので、移していない
    （6-1 の説明の「`application-theme-input` は `detail-screen-styles` が読む」は、事実と違った。`detail-screen-styles` は、このビューを読んでいない）。
    どの定義も読まないビュー（`detail-model-session`・`sql-type-map`）も、そのままにした（devtrack UX-432）。
  - 生成物の差分は、検証結果のファイルの場所だけ（3 本を移して、1 本を削除した。内容は 1 バイトも変わらない。先頭のコメントの定義の場所も、変換定義を移していないので同じ）。
    `design/**/final/**`・`design/detail/reports/`・`design/program/**`・`app/` は、1 バイトも変わらない。
  - 設計の地図（`scripts/design-map.json`）:
    - 依存マップの箱「Java 型の対応」（`application-java-types`）と「画面テーマ」（`application-theme`）を、列「プログラム設計」から列「詳細設計」へ移した（UX-422 の 1。どちらも、詳細設計の全体の方針指定）。
      集計は、基本設計と詳細設計の間の「内容を読む」線が 47 本から 48 本（画面コンポーネントと入力 ← Java 型の対応 が、詳細設計の中の線になった）、
      「後ろの工程を読む線」が 1 本（同じ線）から 0 本になった。「工程を 1 つ飛ばして内容を読む線」は、5 本のまま変わらない（どれも、プログラム設計が基本設計のメッセージを読む線）。
      「順序だけの線（全体）」は、8 本から 7 本になった（テーマの入力バリデーションをまとめたので、画面のクラスの対応表 ← 画面テーマ の順序だけの線が無くなった）。
    - 理想のファイル体系の「全体の方針指定」と「個別のオーバーライド」（詳細設計）の箱は、「まとめ直す」のままにしてある（詳細設計の入力のまとめ方を、確認中のため）。説明を、いまの状態に直した。
    - 進み具合のページ: 6-4 のタスク 17 件（検証結果の名前と置き場所 8 件、移した定義 9 件）を追加して、すべて済みになった。まだ済んでいないタスク 9 件を追加した
      （プログラム設計の 6 本が基本設計のメッセージを直接読む＝6-5、詳細設計の入力の置き場所 2 件、ステップ 7 の 1 件。詳細設計の入力とステップ 7 の完了条件は仮で、決まったら直す）。
      タスクは 127 件のうち 118 件が済み、箱は 51 のうち 45 が目標の形、6 が「形は目標どおり」（読む元か置き場所が残る。Service・Form・Controller と画面・プログラム設計の検証結果・詳細設計の入力の 2 つ）である
      （6-3 の後は、101 件のうち 101 件、51 のうち 51。残っているものが、ページに出ていなかった）。変換定義は 43 本から 42 本になり、目標の数も 42 本にした。
      箱の数（操作 15・処理フロー 15・画面 19・画面コンポーネントと入力 19。検証結果は詳細設計も 2）を、いまのファイルの数に直した。
  - 一緒に直したもの: テスト（`TodosSystemDocumentsTest`・`TodosEntityFoundationTest`。検証結果の場所と、テーマの入力エラーの文面の先頭。テーマの入力エラーがテーマを読まない部分生成でも止まること、
    テーマだけの部分生成がほかの入力ファイルの入力エラーで止まることの試験を追加した）、文書（この文書の先頭の状態と「1. 目標のファイル体系」の数・「いま」の欄、[移行計画](system-model-plan.md)、
    [契約](entity-generation-contract.md)、[画面デザインの台帳と生成](appearance-generation.md)、README、`AGENTS.md`）。
  - まだ残っていること（6-4 では直していない）:
    - プログラム設計の変換定義 6 本が、基本設計のメッセージ（`design/basic/final/messages.yaml`）を直接読んでいる（6-1 の項と同じ。ステップ 6-5）。
      ビュー `messages-input`（`.yde/views/design/basic/input/`）は、プログラム設計の変換定義 2 本とアプリのレポート 1 本だけが読むが、基本設計の置き場所にある（読む線を無くすときに、一緒に決める）。
    - 詳細設計の人が書く入力（`decisions.yaml`・`specifications.yaml`・`tables/ledger.yaml`・`tables/sql-types.yaml`・`application/java-types.yaml`・`appearance/theme.yaml`・`appearance/classes.yaml` の 7 ファイル）の
      置き場所と名前。個別のオーバーライドは `decisions.yaml` にまとまったが、台帳・方式の指定・型対応表・テーマ・画面のクラスの追加を、基本設計と同じ 2 つの役割にどうまとめるかは、オーナーに確認中である
      （6-1 と 6-3 の項で「6-4 に残る」と書いた、`design/detail/inputs/application/` のフォルダの名前と、台帳・方式の指定・画面のクラスの置き場所の整理は、ここに含まれる）。ステップ 6-6 で、2 ファイルにまとめた（下の 6-6 の項）。
    - ステップ 7（形の違う別の業務モデルで、変換定義を直さずに通るかの確認）。

オーナーの確認済み（ステップ 6-6）: 詳細設計の人が書く入力（7 ファイル）を、基本設計と同じ 2 つの役割の 2 ファイルにまとめる。全体の方針指定は `design/detail/inputs/policies.yaml`
（方式の指定・画面のクラスの追加・型対応表・Java の型対応・画面デザイン台帳）、個別のオーバーライドは `design/detail/inputs/decisions.yaml`（レコードへのオーバーライドと、索引の追加）。
レコードの ID と内容は変えない（変えるのは、書く場所と、ファイルの先頭の `inputId` だけ）。中間のファイルは作らない。

- 6-6 詳細設計の人が書く入力を、`policies.yaml` と `decisions.yaml` の 2 ファイルにまとめた（2026-12-09）。
  変えたのは、サンプルの入力・定義・スキーマ・ビュー・テスト・設計の地図の設定・文書だけである（本体は変えていない）。入力エラーの止まり方は、まとめる前（`59978bb`）と比べて確認した
  （158 通りの入力を、`./yde validate`・全体の生成・部分生成で比べた。違いは、下の「既存の挙動の変更」にすべて書いた）。
  - 入力の対応:

    | 前（ファイルと、先頭の `inputId`） | 後 |
    |---|---|
    | `specifications.yaml` の `specifications`（`INPUT-detail-specifications`。`DSPC-`） | `policies.yaml` の `specifications`（書き方と ID は同じ） |
    | `appearance/classes.yaml` の `additions`（`INPUT-detail-appearance-classes`。`DCSS-`） | `policies.yaml` の `additions`（同上） |
    | `tables/sql-types.yaml` の `mappings`（`INPUT-detail-sql-types`。行の ID は `SQL-…` の後ろの部分） | `policies.yaml` の `sqlTypes`（キーの名前だけが変わる。行の形と ID は同じ） |
    | `application/java-types.yaml` の `mappings`・`reason`（`INPUT-application-java-types`） | `policies.yaml` の `javaTypes`（その下に `mappings`・`reason`。行の形は同じ） |
    | `appearance/theme.yaml` の `theme`・`reason`（`INPUT-application-theme`） | `policies.yaml` の `theme`（その下に `theme`・`reason`。値の形は同じ） |
    | `tables/ledger.yaml` の `indexes`（`INPUT-detail-ledger`。`IDX-`） | `decisions.yaml` の `indexes`（書き方と ID は同じ） |
    | `decisions.yaml` の `decisions`（`INPUT-detail-decisions`。`DDEC-`） | 同じ（書き方と ID は同じ） |

    `policies.yaml` の先頭は `inputId: INPUT-detail-policies`、`decisions.yaml` の先頭は `inputId: INPUT-detail-decisions`（変えていない）。
    フォルダ `tables/`・`application/`・`appearance/` と `specifications.yaml` は削除した。ファイルの先頭のコメント（書き方の説明）は、セクションごとに、2 ファイルの先頭へ移した。
  - 既存の挙動の変更:
    - 入力のファイルと、先頭の `inputId` が変わる。まとめる前の場所のファイル（`specifications.yaml`・`tables/ledger.yaml`・`tables/sql-types.yaml`・`application/java-types.yaml`・
      `appearance/theme.yaml`・`appearance/classes.yaml`）は、読まれないファイルとして止まる。`./yde validate` は、そのファイルを
      `このファイルは、詳細設計の入力として読まれません…` で指摘し、生成は、全体でも、どの部分生成でも、そこに書かれた ID（`inputId` と、一覧の要素の `id`）ごとに、
      入力バリデーションの検査が止める（`detail-document-input-gate: 詳細設計の入力のフォルダ（design/detail/inputs/）に、読まれないファイルがあります（そのファイルに書かれた ID DSPC-001）…`）。
      `policies-2.yaml`・`tables/policies.yaml`・`policy.yaml` のような、分けたファイル・書き間違えた名前も同じである。
    - 型対応表のキーは `mappings` から `sqlTypes` に、Java の型対応と画面デザイン台帳は、セクション（`javaTypes`・`theme`）の下に入れ子になった。
      `policies.yaml` の直下に `mappings` や `reason` を書くと、スキーマに無い項目として止まる。
    - セクションは省けない（まとめた後の決まり）。2 ファイルの 7 つのセクションは、どれも必ず書く。一覧のセクション（`specifications`・`additions`・`decisions`・`indexes`）は、
      中身が無いときも、空の一覧 `[]` を書く。キーを省くと、ファイル全体の検証が、セクションの名前と書き方を示して止める
      （`…policies.yaml:[]: 方式の指定のセクション（specifications）がありません。方式の指定が無いときも、specifications: [] と書きます（キーを省くと、書き忘れと区別できないので、止めます）`）。
      `sqlTypes`・`javaTypes`・`theme` は必須の項目で、省くと `必須項目「型対応」が未設定です` のように止まる。
      まとめる前は、ファイルを必ず置く決まりだった（ファイルが無いと、入力バリデーションが止めた）。セクションのキーを省いたものを「無い」と読むと、書き忘れ・消し忘れで、
      方式の指定や索引が、何も言われずに適用されなくなるので、同じ強さの決まりにした。
      これまで、`specifications`・`additions`・`decisions` のキーを省いたファイルは、`errors: []` で通っていた（一覧が空のときと同じ結果だった）。いまは止まる。
    - 索引の追加（`indexes`）と型対応表（`sqlTypes`）の、キーを省いた・一覧でない値（`null`・文字・マップ）は、入力バリデーションが、入力のファイルと場所を示して止める
      （`design/detail/inputs/decisions.yaml:[indexes]: 「索引」は配列である必要があります`）。これまでは、全体の生成と、テーブルを作る部分生成だけが、
      テーブルの変換定義の分かりにくい文面で止まり（`detail-tables: 変換「detail-tables」の $compose（(root)）.additions は配列で書きます…`）、テーブルを読まない部分生成は通っていた。
      `./yde validate` も、キーを省いたファイルを指摘しなかった。
    - Java の型対応の入力エラー（知らないキー・基底の種類の誤り・行の不足・理由が無い、など）が、詳細設計のどの部分生成でも止まる（例 `generate <ws> detail-session`）。
      これまでは、Java の型対応を確定する定義 `application-java-types` が、自分でファイルを検証していたので、その定義を含む生成だけが止まった。
      検証を入力バリデーションにまとめたので、エラーの先頭が `application-java-types.input: $validate: 検査に失敗しました` から `detail-document-input-gate.input: $validate: 検査に失敗しました` に変わり、
      全体の生成のエラーの件数が 14 件から 27 件になる（詳細設計のレコードを作る定義が、どれも「依存先の生成が成功していません」で止まるため）。個々の指摘の文面は同じで、場所だけが
      `design/detail/inputs/policies.yaml:[javaTypes, mappings, 0, base]` のように変わる。
    - 台帳と型対応表のファイルの、直下の知らないキー（`foo: 1`）が止まる（`スキーマに定義されていない項目です: foo`）。これまでは、この 2 ファイルは、入力バリデーションでファイル全体を検証していなかったので、
      `./yde validate` でも、生成でも、指摘されなかった。
    - ファイルを読めないとき（先頭の `inputId` が決まった値でない・配列で書いた・ファイルが無い・2 ファイルの `inputId` の入れ替え）の文面が、7 ファイルの分から 2 ファイルの分になった。
      止まる入力と、止まる範囲（全体の生成と、どの部分生成でも）は同じである。
      `detail-document-input-gate: 全体の方針指定（design/detail/inputs/policies.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-detail-policies にします（inputId が違うと、ファイルの検証が行われず、方式の指定・画面のクラスの追加・型対応表・Java の型対応・画面デザイン台帳が読まれません。方式の指定・追加するクラスが無いときは、specifications・additions を空の一覧 [] にします）`、
      `detail-document-input-gate: 個別のオーバーライド（design/detail/inputs/decisions.yaml）を読めません。ファイルを置いて、先頭の inputId を INPUT-detail-decisions にします（inputId が違うと、ファイルの検証が行われず、オーバーライドと追加した索引が読まれません。オーバーライド・追加する索引が無いときは、decisions・indexes を空の一覧 [] にします）`。
    - ID が文字でない行の文面が、書く場所を示す形に変わった（止まる入力は同じ）。
      `索引の追加（design/detail/inputs/decisions.yaml の indexes）の索引（索引名 …）の ID（id）は、文字で書きます…`、
      `型対応表（design/detail/inputs/policies.yaml の sqlTypes）の行（SQL の型 …）の ID（id）は、文字で書きます…`。
    - そのほかの入力エラーは、止まる入力・止まる範囲・文面が同じで、ファイルの場所だけが変わる
      （例 `design/detail/inputs/specifications.yaml:[specifications, 0, rule]` → `design/detail/inputs/policies.yaml:[specifications, 0, rule]`、
      `design/detail/inputs/appearance/theme.yaml:[theme, colors, background]` → `design/detail/inputs/policies.yaml:[theme, theme, colors, background]`、
      `./yde validate` の `mappings[17].type` → `sqlTypes[17].type`）。
    - ビューの名前が変わる（次の「ビュー」）。テーブル設計書の索引の列の見出し「張る理由（台帳）」は、「張る理由（追加した索引）」にした。
  - スキーマ（7 本 → 2 本）: `detail-policies`（新しく書いた。`match: design/detail/inputs/policies.yaml`）が、5 つのセクションを 1 つの文書として検証する。
    セクションの中の形と条件は、まとめる前のスキーマ（`detail-specifications`・`detail-appearance-classes`・`detail-sql-types`・`application-java-types-input`・`application-theme-ledger`）から、そのまま移した
    （項目・`pattern`・`unknownFields: error`・条件 `text-id`・`text-rule`・`text-target`・`text-reason`。Java の型対応の行と、画面デザイン台帳の値の型は、これまでどおり、
    スキーマ `application-java-type-values`・`application-theme-values` の型を参照する）。`detail-decisions` に、セクション `indexes`（スキーマ `detail-ledger` の行の形と条件）を追加した。
    まとめる前の 6 本は削除した。検査は 1 つも減らしていない。追加したのは、セクションを省けないことの条件（`section-specifications`・`section-additions`・`section-decisions`・`section-indexes`）と、
    `sqlTypes`・`javaTypes`・`theme` の必須だけである。
    索引の追加の行が参照する型（テーブル参照・カラム参照・索引のカラム）は、確定値のスキーマ `detail-table-list` の型を参照せずに、`detail-decisions` に同じ形を書いた
    （入力バリデーションへ、確定値のスキーマを渡さずに済ませるため。確定値の索引の形を変えるときは、一緒に直す）。
    受け皿のスキーマ `detail-unread-inputs` は残した（`match: design/detail/inputs/**/*.yaml`）。2 ファイルには、それぞれのスキーマが先に一致する
    （スキーマは、スキーマのファイルの場所の順で、最初に一致したものが付く。`detail-decisions` < `detail-policies` < `detail-unread-inputs`。`./yde catalog` で確認した）。
    受け皿が ID を拾うキーに、`sqlTypes` を追加した（まとめる前の一覧のキーも残してある）。
  - 入力バリデーション: 変換定義は `detail-document-input-gate` の 1 本のまま。`$validate` の対象を、文書 4 つ（`decisions.yaml`・`specifications.yaml`・`appearance/theme.yaml`・`appearance/classes.yaml`）から、
    文書 2 つ（`decisions.yaml`・`policies.yaml`）にした。渡すスキーマは、`detail-decisions`・`detail-policies` と、値の型の `application-java-type-values`・`application-theme-values` の 4 つ。
    2 ファイルを、それぞれ 1 件の行（`inputId`）として読んで、ファイル全体をスキーマで検証する
    （まとめる前は、台帳と型対応表のファイルは、入力バリデーションの `$validate` の対象でなく、Java の型対応は、確定する定義が検証していた。いまは、どのセクションも、ここで検証する）。
    索引の追加（`indexes`）と型対応表（`sqlTypes`）の行は、参照先のレコード（テーブル・カラム・論理型）が生成の途中でできるので、これまでどおり、入力バリデーションでは、行の中身を検証しない
    （検証に渡す文書では、この 2 つのセクションが一覧のときだけ、空の一覧にして渡す。規則 `input-document`。一覧でない値と、省いたキーは、そのまま渡して、スキーマが止める）。
    行の ID が文字であることは、これまでどおり、検査（`checks` の `$fail`）が見る。行の中身は、テーブルのレコードになった後で、確定の後の検証 `system-final` が検証する。
    「ファイルを読めない」の検査は、7 ファイルの分を 2 ファイルの分にした（行があるかではなく、そのファイルから読めたか＝列 `record` の `inputId` を見る。2 ファイルの `inputId` を入れ替えると、両方が止まる）。
    読まれないファイルの検査は、そのままである。
    Java の型対応を確定する定義 `application-java-types` が持っていた、ファイルの検証（`$validate`）は、ここへまとめた（定義は、入力バリデーションに依存する。前から）。
  - 変換定義（本数は 42 本のまま）: `detail-tables` は、索引の追加を `decisions.yaml` の `indexes` から、型対応表を `policies.yaml` の `sqlTypes` から、方式の指定を `policies.yaml` の `specifications` から読む。
    `detail-screen-styles` は、クラスの追加を `policies.yaml` の `additions` から読む。`application-java-types`・`application-theme` は、`policies.yaml` の `javaTypes`・`theme` を読む。
    確定値（`APP-java-types`・`APP-theme`）の `source` は、まとめる前の入力の名前（`INPUT-application-java-types`・`INPUT-application-theme`）を、変換定義に定数で書いて、そのまま出す。
    入力の `inputId` をコピーすると、確定値（`design/detail/final/java-types.yaml`・`application-theme.yaml`）と、それを読むプログラム設計・`app/` が変わるためである
    （生成物を 1 バイトも変えない条件を優先した。名前を直すかどうかは、UX-440）。
  - ビュー（10 本 → 5 本）: ファイル全体を 1 件で読むビューは、`detail-policies`（新しく書いた。行は `INPUT-detail-policies`）と `detail-decisions`（行は `INPUT-detail-decisions`）の 2 本。
    1 件ずつ読むビュー `detail-specifications-input`（行は `DSPC-*`）と `detail-appearance-classes-input`（行は `DCSS-*`）は、読むスキーマを `detail-policies` にした（`detail-decisions-input` は、そのまま）。
    ファイル全体を読むビュー 6 本（`detail-specifications`・`detail-appearance-classes`・`detail-sql-types-input`・`detail-ledger-input`・`application-java-types-source`・`application-theme-ledger-input`）は削除した。
    型対応表のビュー `sql-type-map` とテーブル設計書のビューは、説明だけを直した（読むのは確定値で、入力ではない）。
  - 生成物の差分は無い（`design/**/final/**`・`design/**/composed/**`・`design/detail/reports/`・`design/program/**`・`design/basic/**`・`app/` は、1 バイトも変わらない。
    検証結果 `design/detail/composed/input-check.yaml` も変わらなかった）。入力の内容を変えたときの生成物も、まとめる前と同じになることを、15 通りの変更（オーバーライドを書く・方式の指定を追加する・クラスを追加する・
    型対応表の行を変える・索引を追加する・テーマの色を変える、など）で、`generate --apply` の結果を比べて確認した（うち 3 通りは、SQL の型を Java の型と合わない値に変えるもので、行モデルの検証の止まり方が同じ）。
  - 設計の地図: 5 枚を作り直した。
    - 理想のファイル体系の「全体の方針指定」「個別のオーバーライド」（詳細設計）の箱が、「まとめ直す」から「いまと同じ形」になった（いまと同じ形 48 → 50、まとめ直す 2 → 0。ファイルの種類は 53 → 48）。
    - ファイル単位の生成グラフ: 人の入力が 10 から 5、読む線が 178 本から 171 本（順序だけの線は 36 本のまま）。
    - 進み具合のページ: 仮の完了条件だった 2 件（詳細設計の入力の置き場所）を、6-6 のタスク 6 件（`specifications.yaml`・`appearance/classes.yaml`・`tables/sql-types.yaml`・`application/`・`appearance/`・`tables/` が無い）に
      置き換えて、すべて済みになった。タスクは 131 件のうち 124 件が済み（6-4 の後は 127 件のうち 118 件）、箱は 51 のうち 47 が目標の形（45 から。詳細設計の入力の 2 つが、目標の形になった）、
      4 が「形は目標どおり」（Service・Form・Controller と画面・プログラム設計の検証結果。6-5 で読む元を直す）である。
      済んでいないタスクは 7 件（プログラム設計が基本設計のメッセージを直接読む 6 本＝6-5 と、ステップ 7 の 1 件）。
  - 一緒に直したもの: テスト（`TodosSystemDocumentsTest`・`TodosSysdevTest`・`TodosFieldCorrectionsTest`・`TodosJavaModelsTest`・`TodosWebDesignTest`・`TodosMappersTest`・`TodosServiceBindingsTest`・
    `TodosServiceFoundationTest` と、共通の `TodosSysdevFiles`。
    入力を書く場所とエラーの場所を新しい形にして、2 ファイルが先頭の `inputId` とスキーマで読まれること・まとめる前の場所のファイルが止まること・セクションを省けないこと・
    セクションごとの入力エラーが、検証と、どの部分生成でも止まることの試験を追加した）、設計の地図の設定（`scripts/design-map.json`）、文書（この文書、[移行計画](system-model-plan.md)、
    [画面デザインの台帳と生成](appearance-generation.md)、[アプリの生成](application-generation.md)、README、`AGENTS.md`）、devtrack の未解決の指摘のメモにあるファイルの場所（UX-335・UX-415・UX-429・UX-431・UX-433）。
    `scripts/`（`generate-app.py`・`verify-app.sh`・`*.ps1`）と `.github/workflows/` には、まとめる前の場所を読む箇所が無かった（直していない）。
  - 見つけたこと（直していない。devtrack に登録した）: 生成物に、まとめる前の名前が残っている（確定値の `source` の `INPUT-application-java-types`・`INPUT-application-theme`、
    DDL の先頭のコメント「詳細設計項目台帳・補正一覧」。直すと、生成物と `app/` が変わる。UX-440）。
    索引の追加と型対応表の行の中身の一部は、`./yde validate` だけが指摘するか、どこも指摘せず、生成では止まらない（索引の ID の形・理由やカラムが無い・存在しないテーブル・行の知らないキー。
    型対応表を空の一覧 `sqlTypes: []` にしたときは、テーブルの変換定義が分かりにくい文面で止まる。どれも、まとめる前から同じ。UX-441）。
  - まだ残っていること（6-6 では直していない）:
    - プログラム設計の変換定義 6 本が、基本設計のメッセージ（`design/basic/final/messages.yaml`）を直接読んでいる（ステップ 6-5。2026-12-10 に済み。下の 6-5 の項）。
    - ステップ 7（形の違う別の業務モデルで、変換定義を直さずに通るかの確認）。

オーナーの確認済み（2026-12-08。UX-430 の対応の候補 (a)）: 変換定義 `detail-tables` が、テーブル設計書のレコードに、適用した個別のオーバーライドを書く。ビューの列は、そのキーを読む。本体は変えない。

- テーブル設計書のビューの「オーバーライド」の列を戻した（UX-430。2026-12-09）。変えたのは、サンプルの変換定義・スキーマ・ビュー・テスト・文書だけである（本体は変えていない）。
  - レコードの形: `detail-tables` が、個別のオーバーライド（`design/detail/inputs/decisions.yaml` の `decisions`。対象 `TBL-`・`COL-`・`IDX-`・`FK-`・`SQL-`）を適用したレコードに、根拠（`origins`）を書く。
    キーの名前と要素の形は、基本設計のレコードの根拠（エンティティ・項目・論理型の `origins`）の `correction` と同じである（`kind: correction`・`source`＝オーバーライドの ID・`value`＝オーバーライドの `set`・`reason`＝理由）。
    1 つのレコードに複数のオーバーライドを適用したときは、入力に書いた順に並ぶ（ID の順ではない）。キーは、レコードの末尾に付く。例は、[移行計画](system-model-plan.md)「詳細設計の個別のオーバーライド」。
    - 適用が無いレコードには、キーを書かない（空の一覧も書かない）。基本設計の根拠は、導出元（`derived`）と継承（`inherited`）も並べるが、ここでは並べない
      （導出元は `source`、追加した方式の指定は `addedBy`、追加した索引の理由は `reason` に、別のキーで持っている。並べると、オーバーライドが無いレコードも変わる）。
    - `source` は文字で、参照（`type: ref`）にしていない。理由は 2 つある。(1) キーの名前が `source` の参照をレコードの中に追加すると、テーブル設計書のビューと DDL のレポートの `via: source`（導出元をたどる）が
      「source の参照が 1 つに決まりません」になり、テーブル日本語名・カラム日本語名・論理型・NOT NULL を読めなくなる（作業用コピーで確認した）。(2) 確定の後の検証（`system-final`）は、入力のファイルを検証に渡していないので、参照切れで止まる
      （渡すと、検証結果 `design/detail/composed/review.yaml` の「検証したファイル」が変わる）。参照にするなら、キーの名前を変えて（基本設計の形と違う形になる）、`system-final` に入力を渡す必要がある。
      ID の形は、スキーマが `^DDEC-\S+$` で検証する。レコードと入力は同じ生成で作るので、`generate --check` が通っていれば、ID は入力に在る。
  - 変換定義 `detail-tables`: 規則 `applied`（対象がそのレコードの ID のオーバーライドを、入力に書いた順で、根拠の形に並べる。入力は、ファイル全体を読むビュー `detail-decisions`）と、
    `traced`（根拠が 1 つ以上あるレコードの末尾に `origins` を追加し、無ければレコードをそのまま返す）を追加した。規則 `rebuild` が、テーブル・カラム・索引・外部キー・型対応表の行を並べる所で、`traced` を通す。
    オーバーライドの適用（`$compose`）と、文書の先頭の `decisions`（合成の記録）は変えていない。
  - スキーマ `detail-table-list`: 型「根拠」（基本設計の型 `basic-design-values#根拠` を、`kind` は `correction` だけ、`source` は `^DDEC-\S+$` に狭めたもの。知らないキーはエラー）と、
    テーブル・カラム・索引・外部キー・型対応表の行の項目 `origins`（「根拠」の配列）を追加した。
  - ビュー 5 本（`table-definition-summary`・`table-definition-columns`・`table-definition-indexes`・`table-definition-foreign-keys`・`sql-type-map`）: 最後の列に「オーバーライド」（`origins[*].source`。ID の配列）を戻した。
    見出しと位置は、6-3 で削除する前と同じである。前は、オーバーライドからの参照を逆にたどる列（`backlinks`）だった。適用が無い行は、空の配列になる。
  - 後ろの定義: テーブルのレコードを読む定義（`detail-table-access`・`system-final`・`application-data-model`・`application-access`・`application-service-programs`・`application-web`）と DDL のレポートは、変えていない。
    どれも、レコードから必要な項目だけを読むので、`origins` は下流の生成物へ出ない。作業用コピーで、すべてのレコード（テーブル 7・カラム 38・索引 6・外部キー 7・型対応表の行 17 の計 75 件）に、値を変えないオーバーライドを書いて確認した
    （変わる生成物は `design/detail/final/tables.yaml` だけで、`design/program/**` と `app/` は変わらない）。
  - 既存の挙動の変更: テーブルの種類へのオーバーライドを書いたとき、対象のレコードに `origins` が付く（`design/detail/final/tables.yaml` の形が変わる）。ビュー 5 本に列が 1 つ増える。
    止まる入力・通る入力と、`design/program/**`・`app/` は変わらない。
  - 生成物の差分は無い（`design/**` と `app/` は、1 バイトも変わらない。サンプルは、詳細設計の個別のオーバーライドが 0 件のため）。設計の地図の設定（`scripts/design-map.json`）と 5 枚も変わらない（読む線は同じ）。
  - 一緒に直したもの: テスト（`TodosSystemDocumentsTest` に、対象のレコードにだけ根拠が付くこと・同じレコードの 2 つの並び・後ろの生成物へ出ないこと・ビュー 5 本の列・0 件なら生成物がサンプルと同じことの試験を追加した）、
    文書（この文書、[移行計画](system-model-plan.md)、README、`AGENTS.md`）。
  - 見つけたこと（直していない。devtrack に登録した）: ほかの種類のレコード（基本設計の操作・画面・メッセージ、詳細設計の状態の型・テーブルアクセス・処理フロー・例外・画面のクラス・Form・Controller・セッション属性）のレビュー用のビューには、
    「オーバーライド」の列が無い（6-3 で削除したのではなく、前から無い）。適用したオーバーライドは、文書の `decisions`（`target`・`path`・`value`・`by`）に残るだけで、行からは読めない（UX-442）。

オーナーの確認済み（2026-12-09。UX-440）: 生成物に残った、詳細設計の入力を 2 ファイルにまとめる前の名前を、3 か所とも直す（確定値と `app/` の文字が変わる）。

- 生成物に残っていた、まとめる前の名前を直した（UX-440。2026-12-10。上の 6-6 の項の「そのまま出す」「直していない」は、6-6 の時点の記録である）。
  - 確定値の `source`: `application-java-types`・`application-theme` が、変換定義に定数で書いていた値（まとめる前の入力の名前）をやめて、入力のファイルの先頭の `inputId` をコピーする形に戻した。
    `design/detail/final/java-types.yaml`（`APP-java-types`）と `design/detail/final/application-theme.yaml`（`APP-theme`）の `source` は、`INPUT-detail-policies` になる。
    テーマの `source` は、`design/program/final/application-web.yaml` の `theme.source` と、`app/src/main/resources/web-model.json` まで届く（どちらも、この文字だけが変わる）。
  - DDL のレポートのテンプレート（`.yde/reports/design/detail/ddl.sql`）の 1 行目のコメントを、いまの名前にした
    （「詳細設計項目台帳」→「索引の追加」、「補正一覧（詳細設計）」→「個別のオーバーライド（詳細設計）」、「基本設計項目一覧・基本設計項目台帳」→「基本設計項目一覧（エンティティ・型・区分）」）。
    `design/detail/reports/ddl/schema.sql` と `app/src/main/resources/schema.sql` の 1 行目が変わる（文は変わらない）。
  - 変換定義 `detail-tables` の、合成の生成元の名前を、いまのセクションの名前にした（`ledger` → `indexes`、`sql-types` → `sqlTypes`）。
    入力エラーの文面の根拠だけが変わる（例 `…（根拠: index、indexes（design/detail/inputs/decisions.yaml:(root)））`）。生成物には出ない。
  - 変わった生成物は、上の 6 ファイル（1 行ずつ）と、生成記録 `design/program/reports/application-files.json` の、`app/` の 2 ファイルのハッシュだけである。
  - 一緒に直したもの: テスト（`TodosSystemDocumentsTest` に、確定値の `source` が入力の `inputId` であること・生成物にまとめる前の名前が残っていないこと・合成の生成元の名前の検査を追加した）、
    文書（この文書、[移行計画](system-model-plan.md)、`AGENTS.md`）。
  - 残っているもの（直していない。devtrack に登録した）: 入力のファイル `design/detail/inputs/policies.yaml` の先頭のコメントに、確定値の `source` に「まとめる前の入力の名前が残る」と書いた 1 行がある
    （人が書く入力のファイルなので、この作業では変えていない。UX-443）。

オーナーの確認済み（2026-12-09。ステップ 6-5）: 詳細設計に、メッセージのレコードの一覧を 1 ファイル追加する（`design/detail/final/messages.yaml`。基本設計のメッセージを元に、リソースのキーとテキストを持つ）。
プログラム設計（変換定義・規則ライブラリ・生成入力のビュー・アプリのレポート）は、このファイルだけを読み、基本設計のメッセージへの依存を無くす。中間ファイルではなく、詳細設計の成果物（メッセージ設計）として残す。`app/` は変えない。

- プログラム設計が、基本設計のメッセージを直接読むのを直した（ステップ 6-5。2026-12-10）。体系は「各段は 1 つ前の段だけを読む」（ADR-0042）で、プログラム設計が基本設計を読む線が、メッセージにだけ残っていた。
  - 詳細設計のメッセージ（`design/detail/final/messages.yaml`。変換定義 `detail-messages`、スキーマ `detail-message-list`）を追加した。
    - 基本設計のメッセージ（`MSG-`）1 件を、詳細設計のメッセージ 1 件（`DMSG-<基本設計の ID の MSG- の後ろ>`）にする。件数（114 件）と順は、基本設計と同じである。
    - レコードは、導出元（`source`。基本設計のメッセージの ID への参照）と、プログラム設計が使う項目を持つ。画面に出すエラーと通知（56 件）は、メッセージのリソースのキー（`key`）・種類（`kind`）・テキスト（`text`）、
      入力バリデーションのメッセージ（58 件）は、種類・テキストと、取得するのに使う操作（`operation`。`ACT-`）・入力（`input`。`PRM-`）・検査の種類（`check`）。プレースホルダの意味（文書の `holes`）も、同じ値で渡す。
      基本設計のメッセージが持つ、テキストの生成元（`TRN-`・`PRE-`・`RUL-` など）は、持たない（プログラム設計が読まない。メッセージ設計のビューが、導出元をたどって出す）。
    - 調べた「プログラム設計が基本設計のメッセージから読んでいた項目」は、次のとおりである。Web のプログラム設計（`application-web`）は、キーを持つメッセージの `key`・`text`。
      Form のプログラム設計（`application-web-forms`）は、検査の種類を持つメッセージの `check`・`operation`・`input`・`text`。規則ライブラリ `process-records`（Service の 3 本と `application-process-gate` が取り込む）は、ID で取得したメッセージの `key`・`text`。
      `kind`・`holes`・テキストの生成元は、どの定義も読んでいなかった（`kind` と `holes` は、メッセージ設計として読めるように、レコードに持たせた）。
    - テキストを変えるのは、これまでどおり、基本設計の個別のオーバーライド（`design/basic/inputs/decisions.yaml`。対象 `MSG-…`、`set` の `text`）である。詳細設計の個別のオーバーライドは、`DMSG-` を対象にできない
      （入力のスキーマ `detail-decisions` の対象の形に無いので、入力バリデーションが止める。詳細設計でキーやテキストを変える仕組みは、作っていない）。
    - 入力は、基本設計のメッセージのレコードだけである（ビュー `messages-input`）。詳細設計のほかの定義と同じく、入力バリデーション（`detail-document-input-gate`）に依存する。
  - 既存の詳細設計のレコード（処理フロー・Controller・画面コンポーネントと入力）は、変えていない。メッセージを、基本設計の ID（`MSG-…`）で参照したままである。
    プログラム設計が、その参照を、詳細設計のメッセージの導出元（`source`）で照合して解決する（生成入力のビュー `detail-model-messages` の行を、`values.record.source` で選ぶ）。
    参照を詳細設計のメッセージの ID に付け替えると、`design/detail/final/` の既存のファイル（`MSG-…` を持つのは、処理フロー 13・Controller 2・一覧画面 1 の 16 ファイル）が変わり、同じメッセージを指す基本設計のエラー（`ERR-` の `message`）と、ID が違うものになるので、行っていない。
  - プログラム設計の側（`app/` と `design/program/**` は、1 バイトも変わらない）:
    - 規則ライブラリ `process-records`: メッセージのキーとテキストを、`basic-model-messages`（ID で選ぶ）から、`detail-model-messages`（導出元で選ぶ）に変えた。
    - `application-web`: メッセージカタログを、`messages-input` から `detail-messages-input` に変えた。Controller の業務エラー（`refusals`）と、一覧画面の 0 件のメッセージ（`empty`）のキーは、
      `MSG-…` の ID の文字から接頭辞を除いて作っていたのをやめて、詳細設計のメッセージから取得する（規則 `controller-message-key`）。
    - `application-web-bindings`: Controller のレコードを読む入力アダプタ（`application-web` と同じ規則）の、業務エラーのキーを、同じ規則で取得する（このキーは、出力には出ない）。`detail-messages` への依存を追加した。
    - `application-web-forms`: 入力バリデーションのメッセージを、`detail-messages-input` から読む。
    - `dependsOn`: `application-service-inputs`・`application-service-bindings`・`application-process-gate`・`application-web-forms`・`application-web` の `basic-messages` を `detail-messages` に変えた。
      `application-service-programs`（規則ライブラリを取り込むが、依存を書いていなかった）と `application-web-bindings` に、`detail-messages` を追加した。
    - 生成入力のビュー 2 本を、プログラム設計の置き場所（`.yde/views/design/program/input/`）に追加した: `detail-messages-input`（1 ファイルまとめて読む）、`detail-model-messages`（1 件ずつ読む）。
    - アプリのレポート `app-web-binding`（`WebBinding.java`）: `messages-input` を読んでいたが、ひな形は、その値を使っていなかった。読む箇所を削除した（出力は同じ）。
      入力バリデーションのメッセージのレポート `app-validation-messages` と、ビュー `application-validation-messages-input` は、前から、Form のプログラム設計（`application-web-forms.yaml`）を読んでいて、基本設計のメッセージは読んでいなかった（変えていない）。
    - プログラム設計の入力バリデーション（`application-input-gate`）は、方式の設定のファイルだけを検証していて、詳細設計の文書の一覧を持っていなかった（変えていない）。
  - 基本設計のビュー `messages-input`・`basic-model-messages` は、残した（説明だけ直した）。`messages-input` は `detail-messages` が、`basic-model-messages` は `detail-pages-lists`（一覧画面の 0 件のメッセージが在るかをチェックする）が読む。
    どちらも、基本設計のレコードを読む生成入力のビューなので、基本設計の置き場所のままである。
  - 検査: 基本設計のメッセージと詳細設計のメッセージが 1 対 1 で、内容が同じことは、設計の対応の検査（スキーマ `design-coverage`。`./yde validate`）に、条件 2 つを追加して検査する。
    - `message-has-detail-message`: 基本設計のどのメッセージにも、それを導出元にする詳細設計のメッセージが、ちょうど 1 つある（足りない・重なっている、を止める。指摘は基本設計のメッセージの場所に出る）。
    - `detail-message-follows-message`: 詳細設計のメッセージのキー・種類・テキスト・操作・入力・検査の種類が、導出元と同じ（詳細設計の生成物だけが古い、を止める。指摘は詳細設計のメッセージの場所に出る）。
    - 余っているメッセージ（導出元が無い）は、参照の検査が止める（`参照「MSG-…」を解決できません`）。レコードの形（ID の形・必須・知らないキー・キーか検査の種類のどちらかを持つ）は、スキーマ `detail-message-list` が検査する。
    - 確定の後の検証（`system-final`）には、追加していない。生成では、詳細設計のメッセージを、同じ生成の中で基本設計のメッセージから作り直すので、食い違いは起きない
      （食い違うのは、ディスクの上の生成物が古いときで、`./yde validate` と `generate --check` が見つける）。追加すると、参照先の基本設計の操作 15 ファイルも検証に渡すことになり、検証結果（`review.yaml`）の一覧が大きく変わる。
  - 詳細設計のレビュー用のビュー `message-design`（メッセージ設計）を追加した。列は、基本設計のメッセージ定義書（`message-definition`）に合わせ、導出元と、導出元のテキストの生成元を追加した。
  - 生成物の差分: 追加は `design/detail/final/messages.yaml` の 1 本だけである。`app/`・`design/basic/**`・`design/detail/final/` の既存のファイル・`design/detail/reports/`・`design/detail/composed/`・`design/program/**` は、1 バイトも変わらない。
    作業用コピーで、メッセージのテキスト（業務エラー・入力バリデーション・0 件・二重送信）・操作の名称・入力の上限・エンティティの名称のオーバーライドを書いて、変更前の定義と生成物の木を比べ、一致することを確認した。
  - 既存の挙動の変更: `./yde validate` が、基本設計と詳細設計のメッセージの食い違いをエラーにする。変換定義が 1 本増える（42 本 → 43 本）。メッセージを読むプログラム設計の部分生成（例 `generate <ws> application-web`）は、`detail-messages` も作る。
    止まる入力・通る入力と、生成物の内容は、変わらない。
  - 設計の地図: 依存マップに、詳細設計の箱「メッセージ設計」を追加した。「工程を 1 つ飛ばして内容を読む線」は 5 本 → 0 本、目指す形から外れている流れは 1 本 → 0 本になった。
    理想のファイル体系に、詳細設計の「メッセージ」と、ビュー「メッセージ設計」を追加した（オーナーが承認した追加）。進み具合は、6-5 のタスク 6 件が済みになり、タスク 6 件を追加した（137 件のうち 136 件が済み。残りは、ステップ 7 の 1 件）。
  - 一緒に直したもの: テスト（`TodosSystemDocumentsTest` に、1 対 1 であること・プログラム設計とアプリのレポートが基本設計のメッセージに依存しないこと・テキストに関わる入力の変更が `app/` のメッセージのリソースまで届くこと・
    食い違いを検証が止めることの試験を追加した。`TodosServiceFoundationTest` の、依存する生成を省く試験の入力を、基本設計のメッセージから詳細設計のメッセージに変えた）、
    文書（この文書、[移行計画](system-model-plan.md)、[業務画面の生成と確認](web-generation.md)、[アプリの生成](application-generation.md)・[その作業計画](application-generation-plan.md)、[生成の契約](entity-generation-contract.md)、README、`AGENTS.md`）。
  - 調べたこと（プログラム設計が基本設計を読む箇所が、ほかに残っていないか）: 変換定義の `dependsOn`・`$view`・`$of: model`、ビューの行と列、レポート、`generate --lineage` を調べた。
    - プログラム設計の変換定義 14 本と規則ライブラリは、基本設計の変換定義に依存せず、基本設計のレコードを行に選ぶビューを読まない。業務モデルも読まない（`$of: model` は、スキーマの一覧 `schemas` だけ）。
    - 残っているもの（直していない。devtrack に登録した）: Mapper のプログラム設計（`application-access`）が読む生成入力のビュー `application-reference-input` は、行は詳細設計のカラム（`COL-`）だが、
      列で、カラムの導出元（`via: source`）をたどって、基本設計の項目（`FLD-`）の `reference.relation`・`item.reference.relation`・`owner` を読む（参照してくる側の関連の名前と、持ち主。UX-444）。
      変換定義の `dependsOn` と、ビューの行には出ないので、設計の地図の線にも出ない。
    - 読むのではなく、ID の文字から名前を作っている箇所がある。詳細設計のレコードが参照する基本設計の ID（`ACT-`・`ENT-`・`SCR-`・`PRM-`）の接頭辞を除いて、操作・エンティティ・画面・入力の名前にする
      （`application-web`・`application-web-bindings`・`application-web-forms`・規則ライブラリ）。基本設計のファイルは読まないが、ID の付け方に依存する（UX-444 に書いた）。
    - ソースコードの側: DDL のレポートは、テーブル設計書のビュー（詳細設計の置き場所）を読み、ビューが、導出元をたどって基本設計のエンティティ・項目・型・区分の名称・必須・選択肢を読む（前からの設計。`AGENTS.md` に書いてある）。
  - 見つけたこと（直していない。devtrack に登録した）: 操作の名称をオーバーライドしても、状態エラーのメッセージのテキスト（「…なので、「操作の名称」はできません」）は、業務モデルの名称のままになる
    （完了通知のテキストには届く。基本設計の操作のレコードの `refusal` が、業務モデルの文のコピーのため。6-5 より前から同じ。UX-445）。

作り直す 14 本（約 10,000 行）の置き換えとして、新しく書く変換定義は 13 本です（下の「新しく書く変換定義」）。移行が終わると、変換定義は 81 本から 43 本前後になります（いまは 43 本。ステップ 6-4 で、テーマの入力バリデーションをまとめて 42 本に、ステップ 6-5 で、詳細設計のメッセージの変換定義を追加して 43 本になった）。

### 人の入力（16 種）

| いまのファイル | 作る変換定義（行数） | どうする | ステップ | 行き先・理由 |
|---|---|---|---|---|
| `design/basic/inputs/documents/additions.yaml` | （人が書く） | 削除する | 4 画面 | 基本設計の文書への追加。ドキュメント形式が無くなるので、項目へのオーバーライドに置き換わる |
| `design/basic/inputs/documents/corrections.yaml` | （人が書く） | 削除する | 4 画面 | 基本設計の文書へのオーバーライド。同上 |
| `design/basic/inputs/operations/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | 操作への個別のオーバーライド。ステップ 6 で「個別のオーバーライド」にまとめる（ステップ 6-2 で、`design/basic/inputs/decisions.yaml` にまとめて、ファイルを削除した） |
| `design/basic/inputs/screens/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | 画面への個別のオーバーライド。同上（同上） |
| `design/detail/inputs/appearance/theme.yaml` | （人が書く） | 変える | 6 仕上げ | テーマ（詳細設計の全体の方針指定。ステップ 6-6 で、`design/detail/inputs/policies.yaml` の `theme` にまとめて、ファイルを削除した。ステップ 4 で追加した画面のクラスの追加 `appearance/classes.yaml` も、同じファイルの `additions` にまとめた） |
| `design/detail/inputs/application/java-types.yaml` | （人が書く） | 変える | 6 仕上げ | Java の型対応（詳細設計の全体の方針指定。ステップ 6-6 で、`design/detail/inputs/policies.yaml` の `javaTypes` にまとめて、ファイルを削除した） |
| `design/detail/inputs/application/settings.yaml` | （人が書く） | 移す | 6 仕上げ | プログラム設計の全体の方針指定へ移す（ステップ 6-1 で、`design/program/inputs/settings.yaml` へ移した） |
| `design/detail/inputs/documents/additions.yaml` | （人が書く） | 削除する | 4 画面 | 詳細設計の文書への追加。項目へのオーバーライドに置き換わる |
| `design/detail/inputs/documents/corrections.yaml` | （人が書く） | 削除する | 4 画面 | 詳細設計の文書へのオーバーライド。同上 |
| `design/basic/inputs/entities/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | 区分の定義と方式の指定（全体の方針指定）と、区分の割当とオーバーライド（個別のオーバーライド）が同居している。ステップ 6 で分ける（ステップ 6-2 で、方式の指定は `design/basic/inputs/policies.yaml`、区分の割当は `design/basic/inputs/decisions.yaml` へ移して、ファイルを削除した） |
| `design/basic/inputs/entities/additions.yaml` | （人が書く） | 変える | 6 仕上げ | 区分の定義（全体の方針指定。ステップ 6-2 で、`design/basic/inputs/policies.yaml` へ移して、ファイルを削除した） |
| `design/detail/inputs/tables/corrections.yaml` | （人が書く） | 変える | 6 仕上げ | テーブルと列への個別のオーバーライド（ステップ 6-3 で、`design/detail/inputs/decisions.yaml` の一覧へまとめて、ファイルを削除した。ID は `DCOR-` から `DDEC-` にした） |
| `design/detail/inputs/tables/ledger.yaml` | （人が書く） | 変える | 6 仕上げ | テーブルの台帳（詳細設計の個別のオーバーライド。ステップ 6-6 で、`design/detail/inputs/decisions.yaml` の `indexes` にまとめて、ファイルを削除した） |
| `design/detail/inputs/tables/sql-types.yaml` | （人が書く） | 変える | 6 仕上げ | SQL の型対応（詳細設計の全体の方針指定。ステップ 6-6 で、`design/detail/inputs/policies.yaml` の `sqlTypes` にまとめて、ファイルを削除した） |
| `design/detail/inputs/specifications.yaml` | （人が書く） | 変える | 6 仕上げ | 詳細設計の方式の指定（全体の方針指定。ステップ 2-3 で追加した。論理削除。ステップ 6-6 で、`design/detail/inputs/policies.yaml` の `specifications` にまとめて、ファイルを削除した） |
| `design/basic/inputs/decisions.yaml` | （人が書く） | そのまま | ― | 基本設計のレコードへの個別のオーバーライド（ステップ 3-2 で、メッセージのテキストのために追加した。ステップ 6-2 で、エンティティ・項目・区分・操作・画面へのオーバーライドと、区分の割当も、ここの 1 つの一覧にまとめた） |

### 基本設計の生成物と変換定義（35 本）

「どうする」は、そのファイルを作る変換定義の扱いです。行数は変換定義の行数です。
「いまのファイル」は、計画を立てた時点の場所です。検証結果の 2 本は、ステップ 6-4 で名前を揃えました（`basic/composed/final.yaml` は `basic/composed/review.yaml`、`basic/composed/documents/input-check.yaml` は `basic/composed/input-check.yaml`）。

| いまのファイル | 作る変換定義（行数） | どうする | ステップ | 行き先・理由 |
|---|---|---|---|---|
| `basic/final/classes.yaml` | `basic-classes`（12） | そのまま | ― | 区分の確定値 |
| `basic/final/types.yaml` | `basic-types`（12） | そのまま | ― | 型（ID 付きレコード） |
| `basic/final/queries.yaml` | `basic-queries`（151） | そのまま | ― | 一覧の検索条件（ID 付きレコード） |
| `basic/final/rules.yaml` | `basic-rules`（68） | そのまま | ― | データ制約（ID 付きレコード） |
| `basic/final/states.yaml` | `basic-states`（170） | そのまま | ― | 状態と遷移（ID 付きレコード） |
| `basic/derived/documents/errors/errors.yaml` | `errors-derived`（469） | 作り直す | 3 業務処理 | オーバーライド前のファイルは無くなる。エラーを ID 付きレコードで作る変換定義 1 本にする（操作・状態・制約の項目を読む） |
| `basic/derived/documents/messages/messages.yaml` | `messages-derived`（682） | 作り直す | 3 業務処理 | オーバーライド前のファイルは無くなる。メッセージを ID 付きレコードで作る変換定義 1 本にする（操作・画面・制約・エラーの項目を読む） |
| `basic/derived/documents/domains/*.yaml（4）` | `domains-derived`（481） | 削除する | 3 業務処理 | ドメイン定義書は、レコードを読むビューだけにする |
| `basic/final/domains/*.yaml（3）` | `domains`（640） | 削除する | 3 業務処理 | 同上 |
| `basic/composed/documents/system-screen-input-model.yaml` | `system-screen-input-model`（245） | 削除する | 3 業務処理 | オーバーライド後の業務モデル（3 段目）。メッセージを項目にしたら削除する |
| `basic/derived/documents/domain-relations/domain-relations.yaml` | `domain-relations-derived`（206） | 削除する | 3 業務処理 | ドメイン関連定義書も、ビューだけにする |
| `basic/final/domain-relations.yaml` | `domain-relations`（634） | 削除する | 3 業務処理 | 同上 |
| `basic/final/errors.yaml` | `errors`（634） | 削除する | 3 業務処理 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `basic/final/messages.yaml` | `messages`（634） | 削除する | 3 業務処理 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `basic/derived/documents/screen-transitions/*.yaml（1）` | `screen-transitions-derived`（592） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。画面遷移を ID 付きレコードで作る変換定義 1 本にする（画面の項目だけを読む） |
| `basic/composed/operations-resolved.yaml` | `basic-operations-resolved`（801） | 削除する | 4 画面 | 参照解決済みの操作（移行用の暫定処理）。参照元がレコードを直接読むようになったら削除する |
| `basic/composed/screens-resolved.yaml` | `basic-screens-resolved`（1,156） | 削除する | 4 画面 | 参照解決済みの画面（移行用の暫定処理） |
| `basic/composed/documents/system-screen-bindings.yaml` | `system-screen-bindings`（106） | 削除する | 4 画面 | URL のマッピングテーブル。参照元が画面の項目の URL を直接読む |
| `basic/final/screens/transitions/*.yaml（1）` | `screen-transitions`（640） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `basic/composed/final.yaml` | `basic-final`（728） | 変える | 5 オーバーライドの暫定処理 | 検証結果として残す。業務モデルと人が書く入力を直接読んで、型・エンティティ・区分を確定する形にする |
| `basic/final/entities.yaml` | `basic-entities`（13） | 変える | 5 オーバーライドの暫定処理 | 中身は同じ。エンティティごとのファイルに分ける（entities/<エンティティ>.yaml） |
| `basic/final/operations/*.yaml（14）` | `basic-operations`（1,075） | 変える | 5 オーバーライドの暫定処理 | 項目はそのまま。読む元を、オーバーライド後の業務モデルから、業務モデルと確定した型・項目に替える |
| `basic/final/screens/*.yaml（18）` | `basic-screens`（1,354） | 変える | 5 オーバーライドの暫定処理 | 項目はそのまま。読む元を、オーバーライド後の業務モデルから業務モデルに替える |
| `basic/derived/model.yaml` | `basic-derived`（12） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理（業務モデルをコピーしたもの） |
| `basic/derived/targets.yaml` | `basic-targets`（166） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理 |
| `basic/composed/descriptions.yaml` | `basic-descriptions`（71） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理 |
| `basic/composed/type-changes.yaml` | `basic-type-changes`（62） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理 |
| `basic/composed/type-model.yaml` | `basic-type-model`（183） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理（オーバーライド後の業務モデルの手前） |
| `basic/composed/field-uses.yaml` | `basic-field-uses`（57） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理 |
| `basic/composed/field-changes.yaml` | `basic-field-changes`（55） | 削除する | 5 オーバーライドの暫定処理 | オーバーライドの暫定処理 |
| `basic/composed/field-model.yaml` | `basic-field-model`（188） | 削除する | 5 オーバーライドの暫定処理 | オーバーライド後の業務モデル（1 段目） |
| `basic/composed/entity-candidates.yaml` | `basic-entity-candidates`（1,080） | 削除する | 5 オーバーライドの暫定処理 | エンティティと項目を、業務モデルと人が書く入力から直接作る形にまとめる |
| `basic/composed/type-candidates.yaml` | `basic-type-candidates`（624） | 削除する | 5 オーバーライドの暫定処理 | 型を、業務モデルと人が書く入力から直接作る形にまとめる |
| `basic/composed/documents/model.yaml` | `system-model`（116） | 削除する | 5 オーバーライドの暫定処理 | オーバーライド後の業務モデル（2 段目）。操作と画面の項目が読まなくなったら削除する |
| `basic/composed/documents/input-check.yaml` | `basic-document-input-gate`（56） | 変える | 6 仕上げ | オーバーライドの入力バリデーション。入力を全体・個別にまとめ直すときに合わせる |

### 詳細設計の生成物と変換定義（29 本）

「どうする」は、そのファイルを作る変換定義の扱いです。行数は変換定義の行数です。
「いまのファイル」は、計画を立てた時点の場所です。入力バリデーションの結果は、ステップ 6-4 で `detail/composed/input-check.yaml` へ移しました（`detail/composed/documents/` のフォルダは無くした）。

| いまのファイル | 作る変換定義（行数） | どうする | ステップ | 行き先・理由 |
|---|---|---|---|---|
| `detail/derived/documents/status-rules/*.yaml（1）` | `status-rules-derived`（161） | 作り直す | 1 状態 | オーバーライド前のファイルは無くなる。状態の型を ID 付きレコードで作る変換定義 1 本にする |
| `detail/final/status/*.yaml（1）` | `status-rules`（640） | 削除する | 1 状態 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/final/tables.yaml` | `detail-tables`（285） | 変える | 2 データ | 項目はそのまま。導出と確定の 2 本を 1 本にする |
| `detail/derived/documents/table-access/*.yaml（4）` | `table-access-derived`（1,769） | 作り直す | 2 データ | オーバーライド前のファイルは無くなる。テーブルアクセスを ID 付きレコードで作る変換定義 1 本にする（操作・検索条件・制約・エンティティ・テーブルの項目だけを読む） |
| `detail/derived/tables.yaml` | `detail-tables-derived`（1,873） | 削除する | 2 データ | テーブルの項目を作る変換定義 1 本にまとめる（オーバーライドは直接適用して、項目に記録を残す） |
| `detail/final/table-access/*.yaml（4）` | `table-access`（640） | 削除する | 2 データ | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/derived/documents/processes/*.yaml（14）` | `processes-derived`（1,621） | 作り直す | 3 業務処理 | オーバーライド前のファイルは無くなる。処理フローを ID 付きレコードで作る変換定義 1 本にする |
| `detail/derived/documents/error-handling/error-handling.yaml` | `error-handling-derived`（499） | 作り直す | 3 業務処理 | オーバーライド前のファイルは無くなる。エラーハンドリングを ID 付きレコードで作る変換定義 1 本にする |
| `detail/final/processes/*.yaml（14）` | `processes`（640） | 削除する | 3 業務処理 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/final/error-handling.yaml` | `error-handling`（634） | 削除する | 3 業務処理 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/composed/review.yaml` | `system-final`（1,441） | 変える | 4 画面 | 全設計書の確定前検査。ドキュメント形式が無くなるので、項目の検証結果に作り直す（ステップ 1〜3 では、削除した種類の分だけ削る） |
| `detail/derived/documents/screen-styles/screen-styles.yaml` | `screen-styles-derived`（117） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。画面のクラスの対応表を ID 付きレコードで作る変換定義 1 本にする |
| `detail/derived/documents/session-session-design.yaml` | `session-design-derived`（186） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。セッションを ID 付きレコードで作る変換定義 1 本にする |
| `detail/derived/documents/screen-designs-details/*.yaml（4）` | `screen-designs-details-derived`（987） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。画面コンポーネントと入力（詳細）を ID 付きレコードで作る。画面とエンティティの項目だけを読む |
| `detail/derived/documents/screen-designs-lists/*.yaml（1）` | `screen-designs-lists-derived`（897） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。画面コンポーネントと入力（一覧）を ID 付きレコードで作る。画面と検索条件の項目だけを読む |
| `detail/derived/documents/screen-designs-operations/*.yaml（14）` | `screen-designs-operations-derived`（1,120） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。画面コンポーネントと入力（操作）を ID 付きレコードで作る。画面と操作の項目だけを読む |
| `detail/derived/documents/dashboard-flows/*.yaml（1）` | `dashboard-flows-derived`（394） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。URL と遷移（一覧画面）。上と同じ変換定義にまとめる |
| `detail/derived/documents/screen-flows/*.yaml（4）` | `screen-flows-derived`（604） | 作り直す | 4 画面 | オーバーライド前のファイルは無くなる。URL と遷移を ID 付きレコードで作る変換定義 1 本にする |
| `detail/final/screen-designs/styles.yaml` | `screen-styles`（634） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/final/session.yaml` | `session-design`（634） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/composed/documents/system-access-bindings.yaml` | `system-access-bindings`（75） | 削除する | 4 画面 | Mapper の名前のマッピングテーブル。最後の参照元（画面の系統）が項目を読むようになったら削除する |
| `detail/composed/documents/system-session-bindings.yaml` | `system-session-bindings`（37） | 削除する | 4 画面 | セッションのキーのマッピングテーブル |
| `detail/final/screen-designs/details/*.yaml（3）` | `screen-designs-details`（640） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/final/screen-designs/lists/*.yaml（1）` | `screen-designs-lists`（640） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/final/screen-designs/operations/*.yaml（14）` | `screen-designs-operations`（641） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/composed/documents/system-process-bindings.yaml` | `system-process-bindings`（70） | 削除する | 4 画面 | Service の名前のマッピングテーブル |
| `detail/final/controllers/dashboards/*.yaml（1）` | `dashboard-flows`（640） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/final/controllers/*.yaml（4）` | `screen-flows`（640） | 削除する | 4 画面 | ファイルは同じ場所に、ID 付きレコードで残る。この変換定義（確定）は削除し、オーバーライドはレコードへ直接適用する |
| `detail/composed/documents/input-check.yaml` | `detail-document-input-gate`（42） | 変える | 6 仕上げ | オーバーライドの入力バリデーション。入力をまとめ直すときに合わせる |

### プログラム設計と、詳細設計の全体の方針指定の確定値（17 本）

「どうする」は、そのファイルを作る変換定義の扱いです。行数は変換定義の行数です。
「いまのファイル」は、計画を立てた時点の場所です。「移す」「ステップ 6 で移す」と書いた 14 本は、ステップ 6-1 で `design/program/` へ移しました（`detail/final/application*.yaml` は `program/final/`、`detail/composed/application/` は `program/composed/`）。
テーマの入力バリデーション（`application-theme-input-gate`。「そのまま」と書いた行）は、ステップ 6-4 で、詳細設計の入力バリデーション `detail-document-input-gate` にまとめて、定義と出力（`detail/composed/appearance/input-check.yaml`）を無くしました。

| いまのファイル | 作る変換定義（行数） | どうする | ステップ | 行き先・理由 |
|---|---|---|---|---|
| `detail/final/java-types.yaml` | `application-java-types`（61） | そのまま | ― | Java の型対応の確定値（詳細設計の全体の方針指定） |
| `detail/composed/appearance/input-check.yaml` | `application-theme-input-gate`（35） | そのまま | ― | テーマの入力バリデーション |
| `detail/final/application-theme.yaml` | `application-theme`（17） | そのまま | ― | テーマの確定値（詳細設計の全体の方針指定） |
| `detail/final/application-runtime-model.yaml` | `application-runtime-model`（216） | 変える | 1 状態 | 読む元を、状態の型の項目（ステップ 1）とエラーハンドリングの項目（ステップ 3）にする。ステップ 6 で移す |
| `detail/final/application-data-model.yaml` | `application-data-model`（193） | 変える | 2 データ | 読む元をテーブルの項目だけにする（エンティティ定義書を直接読まない）。ステップ 6 でプログラム設計へ移す |
| `detail/final/application-access.yaml` | `application-access`（2,310） | 変える | 2 データ | 読む元を、テーブルアクセスの項目にする。ステップ 6 で移す |
| `detail/composed/application/process-contract.yaml` | `application-process-gate`（153） | 変える | 3 業務処理 | 読む元を項目にする。ステップ 6 で移す |
| `detail/final/application-service-inputs.yaml` | `application-service-inputs`（486） | 変える | 3 業務処理 | 読む元を、処理フローの項目だけにする（操作を直接読まない）。ステップ 6 で移す |
| `detail/final/application-service-bindings.yaml` | `application-service-bindings`（1,063） | 変える | 3 業務処理 | 読む元を、処理フローとテーブルアクセスの項目にする。ステップ 6 で移す |
| `detail/final/application-service-programs.yaml` | `application-service-programs`（4,594） | 変える | 3 業務処理 | 同上（エンティティ定義書を直接読まない）。ステップ 6 で移す |
| `detail/composed/application/form-check.yaml` | `application-form-gate`（32） | 変える | 4 画面 | 読む元を項目にする。ステップ 6 で移す |
| `detail/final/application-web-forms.yaml` | `application-web-forms`（538） | 変える | 4 画面 | 読む元を、画面コンポーネントと入力の項目だけにする（メッセージ定義書を直接読まない）。ステップ 6 で移す |
| `detail/final/application-web-bindings.yaml` | `application-web-bindings`（1,231） | 変える | 4 画面 | 読む元を項目にする。ステップ 6 で移す |
| `detail/final/application-web.yaml` | `application-web`（959） | 変える | 4 画面 | 読む元を詳細設計のレコードだけにする（基本設計の画面・画面遷移・メッセージを直接読まない）。ステップ 6 で移す |
| `detail/composed/application/input-check.yaml` | `application-input-gate`（35） | 移す | 6 仕上げ | プログラム設計へ移す |
| `detail/final/application.yaml` | `application-configuration`（17） | 移す | 6 仕上げ | プログラム設計へ移す |
| `detail/final/application-output-plan.yaml` | `application-output-plan`（225） | 移す | 6 仕上げ | プログラム設計へ移す |

### 新しく書く変換定義（13 本）

| ステップ | 変換定義 | 作るもの | 読むもの | 置き換えるもの |
|---|---|---|---|---|
| 1 | 状態の型 | `detail/final/status/` | 状態と遷移 | `status-rules-derived`・`status-rules` |
| 2 | テーブルアクセス | `detail/final/table-access/` | 操作、検索条件、制約、エンティティ、画面、テーブル | `table-access-derived`・`table-access` |
| 3 | エラー | `basic/final/errors.yaml` | 操作、状態、制約 | `errors-derived`・`errors` |
| 3 | メッセージ | `basic/final/messages.yaml` | 操作、画面、制約、エラー | `messages-derived`・`messages`・`system-screen-input-model` |
| 3 | 処理フロー | `detail/final/processes/` | 操作、制約、エラー、テーブルアクセス、状態の型 | `processes-derived`・`processes` |
| 3 | エラーハンドリング | `detail/final/error-handling.yaml` | エラー、メッセージ、処理フロー | `error-handling-derived`・`error-handling` |
| 4 | 画面遷移 | `basic/final/transitions.yaml` | 画面 | `screen-transitions-derived`・`screen-transitions` |
| 4 | 画面のクラスの対応表 | `detail/final/screen-designs/styles.yaml` | （詳細設計の入力） | `screen-styles-derived`・`screen-styles` |
| 4 | 画面コンポーネントと入力（一覧・詳細・操作の 3 本） | `detail/final/screen-designs/` | 画面、検索条件、エンティティ、操作、メッセージ | `screen-designs-*-derived`・`screen-designs-*` の 6 本 |
| 4 | URL と遷移 | `detail/final/controllers/` | 画面遷移、画面、処理フロー、セッション | `screen-flows-*`・`dashboard-flows-*` の 4 本 |
| 4 | セッション | `detail/final/session.yaml` | 画面遷移 | `session-design-derived`・`session-design` |

テーブル（ステップ 2）は、2 本（導出・確定）を 1 本にまとめました（2026-11-28）。エンティティ・型（ステップ 5）は、`basic-types`・`basic-classes`・`basic-entities` が業務モデルと人が書く入力を直接読んで確定し、`basic-final` は確定の後の検証だけにしました（2026-11-30。ステップ 5-2）。

## 3. スキーマ・ビュー・レポート

スキーマとビューは、生成物に付いています。生成物を削除する・作り直すときに、同じコミットで合わせます。

| 種類 | いま | 扱い |
|---|---|---|
| 設計のスキーマ（`.yde/schemas/design/`） | 89 | 削除する生成物のスキーマ（ドキュメント形式・移行用の暫定処理・マッピングテーブル）を削除し、項目にした種類に 1 つずつ追加する。突き合わせできた範囲で、削除する生成物に付くものが 34 |
| 生成入力のビュー（`.yde/views/design/*/input/`） | 113 | 生成物を読むためのビュー。削除する生成物の分を削除し、項目の種類ごとに 1 つにする。削除する生成物に付くものが 41 以上 |
| レビュー用のビュー（`.yde/views/design/*/review/`） | 69 | 文書を選んで見るダッシュボード（`design-review-*`）は、ドキュメント形式が無くなるステップで削除する。定義書・設計書のビューを、項目の種類ごとに追加する |
| レポート（`.yde/reports/`） | 84 | ソースコードのひな形と出力定義。そのまま（読む元のプログラム設計の形は変えない） |

## 4. 終わったときに無くなるもの

- **移行用の暫定処理**: オーバーライドを適用する中間結果とオーバーライド後の業務モデル（12 種）、参照解決済みの形（2 種）、名前のマッピングテーブル（4 種）、画面の入力を重ねたモデル（1 種）。
- **確定の変換定義**: 文書ごとに 1 本ずつある、ほぼ同文の 16 本（約 10,000 行）。オーバーライドはレコードへ直接適用します。
- **ドキュメント形式のファイル**: 基本設計の 5 種と、詳細設計の 11 種。
- **文書へのオーバーライド・追加の入力**: `design/*/inputs/documents/` の 4 ファイル。項目へのオーバーライドに置き換わります。

## 5. 決めていただきたい点

1. **向きと合格条件。** 系統ごとに縦へ通し、通すたびに古い仕組みを削除する。変わってはいけないのは `app/` とアプリの検証テストだけにする。
2. **オーバーライド前のファイルを持たない。** 理想のファイル体系には「オーバーライド前（比較用）」の箱がありますが、操作と画面では、オーバーライド前のファイルを作らず、適用したオーバーライドを項目（`decisions`）に残す形にしました。ほかの種類もこれにそろえる前提で書いています。箱を残したい場合は、ステップごとに導出のファイルが残ります。
3. **ファイルの名前は変えない。** 詳細設計は、いまの名前（`table-access`・`processes`・`screen-designs`・`controllers`）を使い続けます。理想のファイル体系の箱の名前（テーブルアクセス・処理フロー など）に合わせて名前を変えることもできますが、差分が増えるだけなので、変えない案にしています。
4. **ステップ 1（状態）から始めてよいか。**
