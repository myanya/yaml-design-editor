# アプリの生成と独立ビルド

独立した Spring Boot プロジェクトの基本構造、物理テーブルの Java 行モデル、Mapper と XML、共通 DDL、状態型・業務例外・全操作の Service、業務の Controller と画面を生成する。
H2 で実際の保存・検索・更新・削除と業務処理を確認できる。30 画面・15 操作、入力バリデーション、確認・実行・通知を接続した。
設計書の内容と画面のオーナーレビューは継続する。対応範囲は [作業計画](application-generation-plan.md) と [業務画面の生成と確認](web-generation.md) にまとめる。

## 入力と出力

業務モデルから導けないアプリ名・パッケージ・依存版・起動ポートは、方式による追加設定として持つ。
人が書くのは `design/program/inputs/settings.yaml`。入力バリデーションを通した値だけを `design/program/final/application.yaml` に保存する。
`.yde/reports/application/` は、その確定値を生成用ビューから読み、文字のひな形で出力する。未確定の入力は直接読まない。

| 対象 | 現在の出力 |
|---|---|
| ビルド | settings・build・gradle.properties・専用 Wrapper |
| 起動 | Java の起動クラス・application.properties |
| データの型 | 物理テーブルごとの Java 行モデル（`data/model/`） |
| データアクセス | `data/mapper/` のインターフェースと入力・結果の型、`resources/mappers/` の MyBatis XML |
| DB | レビュー用 DDL と同じレポートから出す `resources/schema.sql` |
| 状態と例外 | `service/state/` の状態型と、`service/error/` の違反・業務例外 |
| 業務処理 | `service/` の 4 Service・15 操作、入力型・確認処理・共通実行部 |
| 画面入力 | `web/form/` の入力型と、`web/operation/` の Service 呼出し |
| 業務画面 | `web/` の 5 Controller と共通処理、29 の Thymeleaf、共通コンポーネント、表示用 JSON |
| 読出し | 既存の Service の詳細取得と、一覧の `TodoDashboardService` |
| デザインと部分更新 | 共通 CSS・デザイン確認画面・固定版 htmx |
| 検証 | Spring の起動、DB 初期化、Mapper の読込みを確認するテスト |
| 利用 | README・.gitignore |

基本構造に、テーブルの行モデル、Mapper と対応する XML、DDL、状態型と業務例外を加える。
Wrapper の JAR とスクリプトは、公式タスクで準備した固定資源をコピーする。
デザイン台帳から CSS・確認用の Controller と Thymeleaf、画面設計から入力 Form、詳細設計のメッセージ（`design/detail/final/messages.yaml`）からエラーメッセージを生成する。
業務画面の読出しは Service と Mapper、更新は入力バリデーション付きの操作を経由する。Mapper の直接呼出しは、業務の前提や状態の検査を代行しない。
空の DB には起動時に DDL を適用し、必要なテーブルがそろっている既存 DB はそのまま使う。必要なテーブルが欠けていれば起動を止める。
Flyway は使わない。既存の列・制約の比較や変更・データ移行は未対応なので、設計変更の検証には別の DB 名を使う。

## 型と出力単位の確定

全体の方針指定 `design/detail/inputs/policies.yaml` のセクション `javaTypes`（Java の型対応。ステップ 6-6 で、`application/java-types.yaml` からまとめた）を、
詳細設計の入力バリデーション（`detail-document-input-gate`）が検証し、変換定義 `application-java-types` が `design/detail/final/java-types.yaml` に確定する。
Form の設計と行モデルはこの同じ対応を読む。文字・ID・参照・区分は `String`、整数は `Long`、数は `BigDecimal`、真偽値は `Boolean`、日付は `LocalDate`。
省略された値と `false`・`0` を区別するため、プリミティブ型へ変換しない。Form の配列は要素の型を使う。
未知の基底型や対応表の不足を `String` で補わず、生成前の検査で止める。

`design/program/final/application-data-model.yaml` は、確定した物理列と基本設計の値から、クラス・プロパティ・Java 型・SQL 型を導く。
親のキーは元の型を引き継ぐ。複合の親キーには整数の並び順や文字のマップキーも含まれる。列名のオーバーライドもここへ届く。
Java 名の衝突・予約語、未対応の SQL と Java の組合せを検査する。SQL の対応範囲は VARCHAR・BOOLEAN・INTEGER・BIGINT・DECIMAL・NUMERIC・DATE。
行モデルはネストを組み立てるドメインオブジェクトではなく、物理テーブルの一行を表す。

初期値は `{value, literal}` として保持し、空文字・`false`・`0` と未設定を分ける。
行モデルのフィールド初期化には使わない。挿入時に値が無く、DB の初期値がある列には `DEFAULT` を出す。`false`・`0`・空文字の入力はそのまま渡す。
更新では未指定の項目を保ち、設計のクリア操作で明示した列に `NULL` を書く。同じ列の通常指定とクリアが重なると、クリアを優先する。
SQL・XML・Java の文字列のエスケープはレポートの出力形式を使う。Service も同じ既定値とクリアの優先順位を使って更新後の行を組み立てる。

`design/program/final/application-output-plan.yaml` は、実行するレポートと引数を列挙する。
レポート `application-outputs` が実行用の一覧に変換し、スクリプトはその一覧を YDE の `report --batch` で実行する。
出力ごとの Java 起動とワークスペースの読込みをまとめ、レポート・ビュー定義を共有する。全出力の検査後に一時領域へ保存し、既存の生成記録と競合検査を通して適用する。
Java クラス名・型・対象数を PowerShell で計算しない。行モデルの増減も、既存の生成記録・競合検査・削除の経路で適用する。
レビュー用ビュー `application-row-models` で、物理名・Java 名・両方の型・初期値を照合できる。

## Mapper の確定と対応範囲

`design/detail/final/table-access/` と行モデルから `design/program/final/application-access.yaml` を作る。条件・列・型を解決し、検査を通った値だけをレポートとレビュー用ビューへ渡す。
検索の件数は `whereFrom` で元のメソッド ID を指定し、同じ条件を共有する。挿入の全列指定は `{mode: all}` で表す。
ビュー `application-mapper-methods`（「Java の Mapper と SQL の対応」）で、53 メソッドの入力型・取得項目・条件・更新内容を確認できる。

- 現在の検索、件数、最大値、挿入、更新、削除を生成する。引数は型付きの Input、取得結果は行モデルを継承する Result にする。
- 配列の絞り込みは `EXISTS` を使い、複数タグに一致しても親を重複させない。空入力を省く条件と、省かず不一致にする条件を区別する。
- 子の取得は親キーで対応付け、指定した並び順を保つ。参照先の表示名と、一覧の参照件数・状態別件数・作業数の表示を生成する。
- 値は MyBatis の引数として渡す。設計に書かれた定数は型に応じて出力し、列名・Java 名・演算子・未解決の参照・必須の更新条件を生成前に検査する。
- ID の最大値は文字数と文字の順、子の並び順は数の最大値を使う。ID の組み立てと採番の同時実行制御は Service が行う。

現在の `todos` にある条件・件数と表示用の計算が対象。任意の式からの SQL・Java 生成や、H2 以外の DB での動作は未対応。
設計の SQL 文字列定数に MyBatis の予約記法 `#{`・`${` が含まれる場合は生成を止める。実行時の入力値は引数で渡すので、この制限はない。
入力・結果の型と SQL の対応は [MyBatis の XML](https://mybatis.org/mybatis-3/sqlmap-xml.html) と [動的 SQL](https://mybatis.org/mybatis-3/dynamic-sql.html) の規則に従う。

## 処理の指定と状態型

処理設計の `transactionMode: atomic` は、操作全体を一つのトランザクションにする指定。
`checkMode` は状態・現在値・更新後の値・循環・件数を区別し、`entity` と `at` が検査対象、`phase` が書込み前後を示す。
採番した値は `{generated: numberedId}`、既存行を読むキーは `{param: id}`、親のキーは `{self: todo_id}` のように保持する。
明細の並び順は `{mode: position, start: 1}` または `{mode: next, call, key}`、値の中の採番は `{sequence: {call, key}}`。
説明文の中から呼出名や値の意味を取り出さない。並び順の呼び先にも Mapper のオーバーライドを適用する。
配列要素をインデックスで指定する操作（業務モデルの `comments[$row]`）は、明細テーブルの 1 行を、親のキーと並び順（`seq`）で参照する update・delete にする。
手順は行の鍵 `rowKey: {item: seq, param: row}` を持ち、書いた件数が 0 なら `NotFoundException`（`error.notFound.型.項目`）で拒否する。
操作が受け取る番号は、アプリでは `seq` の値として扱う（削除で欠番ができるので、業務モデルの 0 から数える番号とは一致しない）。

`design/program/composed/process-contract.yaml` は、確定した処理設計のトランザクション指定・検査区分・呼出先を照合する記録。
採番を含む呼び先が未解決ならアプリの生成を止める。式のすべてを Java にできることを保証する検査ではない。
更新全体には最初の代入の条件を付けず、各代入が条件を持つ。配列のクリアも明細の削除として保持する。

`design/program/final/application-runtime-model.yaml` は確定した状態設計とエラー設計を読み、状態型と例外クラスを組み立てる。
状態の群・終端・操作の可否・次の状態を Java の enum に生成する。未定義の状態、同じ操作と開始状態に重なる遷移、Java 名の不正は生成前に拒否する。
ビュー「Java の状態型と遷移」で同じ確定値を確認できる。
`BusinessViolation` はメッセージのキー・欄・埋め込み値を保持し、確認時の戻り値と実行時の `RefusedException` で共有するための型。
Service は同じ状態設計の許可値と表示名を使い、違反の内容を確認時の戻り値と実行時の例外に渡す。

`design/program/final/application-service-inputs.yaml` は、確定したアクションの入力と処理の引数を対応付ける。
日付・参照・配列・子エンティティの型を共通の Java 型対応から取得し、`service/input/` に入力クラスを生成する。未知の引数・型・使えない Java 名は拒否する。
型や桁数などの入力バリデーションは `web.form` の Form の担当で、Service の入力クラスには Bean Validation を付けない。
`design/program/final/application-service-bindings.yaml` は、入力・現在値・基準日・採番値と Mapper の引数の対応を保持する。
親のキーや明細の所有者は処理設計に参照元を明記する。処理と Mapper の更新値・条件・更新対象が異なるとき、値の参照元や引数の型を解決できないときは生成を止める。
状態の対象項目と許可される遷移は確定した状態設計を読む。遷移をオーバーライドするときは、基本設計のメッセージも内容をそろえる。
処理設計が ID（`MSG-…`）で参照するメッセージのキーとテキストは、詳細設計のメッセージ（`design/detail/final/messages.yaml`。`DMSG-`）から、導出元で照合して取得する（基本設計のメッセージは読まない。ステップ 6-5）。

`design/program/final/application-service-programs.yaml` は、その対応から Java の実行手順を確定する。
書込先は物理列の ID、条件と値は型付きの入力・現在値・基準日・採番値から解決する。文字列定数は出力時にエスケープする。
読み出す対象エンティティと採番はそれぞれ一つまで。確認と実行の引数は同じ項目・順序を必要とする。
値の参照・定数・明細の採番、条件の exists・empty・equals・oneOf・not・or、項目間の gte・ne、状態・件数・参照の循環を扱う。
未対応の式や解決できない列・検査対象を残して Java を出力せず、確定時に停止する。任意の YDE 式を扱う実行時の評価器は生成しない。

操作は、対象エンティティと必要な親の読出し → 更新後の行の組立て → 書込み前の検査 → 書込み → 書込み後の件数検査の順で実行する。
配列の検査は追加・置換する行を対象とし、変更しない既存の明細は再検査しない。入力の省略は null として扱い、未知の比較結果を違反へ変えない。
現在値の前提は満たした場合だけ通す。型・必須・桁などの入力バリデーションは Form と、下記の Service 呼出しで行う。入力に対応する違反は Controller から欄の横へ表示する。

## 操作の実行と同時更新

方式入力の `writeConcurrency: local-serialized` は、一つのアプリ内で操作を順番に実行する指定。
生成する `service/runtime/OperationRunner` はアプリ共通の一つのインスタンスを使い、採番の読出し前から DB の確定・取り消しと完了通知が終わるまでロックを保つ。
`execute` の中で Mapper を呼び、業務例外や書込みエラーが出ればその操作全体を取り消す。外側のトランザクションや別の操作の途中からの呼出しは拒否する。
この境界は [Spring の TransactionTemplate](https://docs.spring.io/spring-framework/docs/7.0.10/javadoc-api/org/springframework/transaction/support/TransactionTemplate.html) を使う。
`preview` は読出し専用として実行し、DB 更新を確定させない。設計に確認メソッドがある操作は同じ行の組立てと検査を使い、書込み前に違反の一覧を返す。
`SequenceNumbers` は接頭辞と桁数に従う次の ID と明細の並び順を計算する。MAX の取得と書込みは必ず同じ `execute` 内で行う。
桁を超えた ID は桁数を広げ、不正な既存番号や並び順の整数上限は拒否する。

共通実行部について、同時採番・確定と取り消しの完了までの待機・拒否後の再実行・確認時の非確定を H2 で検証する。
全操作がこの実行部を使う。親子の一方を更新した後に件数のチェックで拒否された場合も、操作全体をロールバックする。
古い画面からの更新（A が画面を開いている間に B が保存し、そのあと A が保存する）は、直列の実行だけでは防げない。
これは楽観ロックで検出する。方式の指定 `optimistic-lock`（`design/basic/inputs/policies.yaml`）が、TODO にバージョン（`version`）を追加する。

- 画面を表示するときに `version` を読み、hidden フィールドで引き継ぐ（入力画面の無い操作は、確認画面を表示するときに読む）。
- Service が、取得したレコードの `version` と、受け取った `version` を比較する。不一致なら `<操作>.version-unchanged` で拒否する。
- 一致すれば、`version + 1` で UPDATE する。
- 対象エンティティが作業項目の操作（作業項目を済にする）は、親の TODO の行を読んで、同じ比較とインクリメントを行う。

検査の範囲は、操作の画面を開いてから確定するまで。確認用メソッドを持たない操作（コメントの追加など）は、確認を通り、確定で拒否する。
比較と UPDATE はアトミックではないので、操作を直列に実行する現在の構成が前提になる。

複数のアプリから同じ DB を更新する方式は対象外。将来その構成にする場合は、DB による採番と同時更新の方式を別途設計する。

これらは Query で確定値を選び、Construct で生成値を組み立て、Predicate で検査し、既存レポートで Java に出力する。
YDE 本体に業務固有の評価器や書込経路を追加しない。

## 画面入力と Service の接続

`design/program/final/application-web-bindings.yaml` は、確定した Controller の呼出先・生成用 Form・Service の入力と確認用メソッドを照合する。
`application-web-bindings` が `$validate` で対応を確認し、`app-web-operation` が `web/operation/` のクラスを操作ごとに出す。
生成規則は業務モデルから入力を作り直さず、保存した確定項目だけを使う。

Form の `item` と Service 入力の `key` で対応付け、Java の項目名や明細クラス名が異なっていても同じ入力を渡す。
双方にある全項目を照合し、片側にだけある項目・重複・型の食い違い・未定義の明細クラス・呼出先の食い違いでは生成を止める。
対応先の件数は、YDE の `count` を使う成立条件で検査する。

呼出しは `execute` と、処理設計に確認がある場合の `check`。両方が同じ `toInput` を通り、Form の Bean Validation を実行してから Service を呼ぶ。
対象の ID は Form の値に混ぜず、呼出しの引数で受け取る。Form のない操作も同じ経路で実行できる。
クリア指定（と、入力に行の並びを持つ操作の明細）は Service の型へ変換する。省略・空の配列・`false` を区別し、配列とネストの可変オブジェクトを Form と共有しない。
確認後に入力が変わった場合も実行時に検査し直す。Service の確認処理は書き込まず、操作本体が業務の規則を再確認して更新する。

この接続を業務の Controller が使い、確認では非更新の検査、確定では再検査と更新を行う。
画面・読出し・セッションの対応とテンプレートの場所は [業務画面の生成と確認](web-generation.md) を参照する。
次は一覧・詳細の読出し、入力の初期値と参照候補、確認・戻る・確定の遷移、トークン・通知・エラー表示を接続する。

## 生成する

Windows の PowerShell 7 で、YDE リポジトリのルートから実行する。
設計を変更したときは、先に通常の `generate samples/todos-sysdev --apply` で確定項目を更新する。
デスクトップがワークスペースを開いている場合は、作業用コピーで生成して確認する。

```powershell
# 作成・更新・削除の予定を確認する（アプリには書かない）
./samples/todos-sysdev/scripts/generate-app.ps1
# 予定を検査して適用する
./samples/todos-sysdev/scripts/generate-app.ps1 -Apply
# 同じ入力で差分がないことを確認する（差分があれば失敗）
./samples/todos-sysdev/scripts/generate-app.ps1 -Check
```

PowerShell の無い環境（Linux・macOS）では、同じ手順の `scripts/generate-app.py` を使う（Python 3。標準ライブラリだけで動く）。

```bash
python3 samples/todos-sysdev/scripts/generate-app.py
```

```bash
python3 samples/todos-sysdev/scripts/generate-app.py --apply
```

```bash
python3 samples/todos-sysdev/scripts/generate-app.py --check
```

2 つのスクリプトは、手順と安全確認が同じで、どちらで作り直しても同じ結果になる（生成記録の並びと書式も同じ）。
GitHub Actions の `todos-application` が、Windows のジョブで `generate-app.ps1 -Check` を、Linux のジョブで `generate-app.py --check` を実行する。片方を変えたら、もう片方も合わせる。

スクリプトは YDE CLI を一度ビルドしてから、設計だけを一時領域へコピーする。
検証・確定項目の最新性・全レポート・固定資源を確認し、生成先の重複と未解決のプレースホルダも検出する。
`-Workspace <場所>` で作業用コピーを指定できる。コピーには `.yde/`・`design/`・`assets/`・生成済みの `app/` を含める。固定資源も指定先から読む。
CLI が最新の検証では `-SkipCliBuild` でそのビルドを省ける。

ファイルの一覧と SHA-256 は `design/program/reports/application-files.json` に保存する。
前回の内容から変更・削除されたファイルや、生成記録のない異なる内容のファイルがあれば上書きせず止める。
新たな出力と同じ内容の既存ファイルだけは、生成記録へ登録できる。不要な出力は、記録と現在の内容が一致するものだけ削除する。
適用中に書込が失敗した場合は、今回の変更を戻す。別の処理による変更や復元自体の失敗は、該当ファイルを報告する。
電源断からの自動復旧は、この手順では扱わない。

## ビルド・起動して確認する

Java 21 を用意し、`app/` を作業場所にする。初回は依存関係の取得にネットワークが必要。

```powershell
cd samples/todos-sysdev/app
./gradlew.bat test bootJar projects
java -jar build/libs/todos-generated.jar
```

`projects` に `todos-generated` だけが出ることと、テストの成功を確認する。
起動時は 8085 番ポートを使う。`http://localhost:8085/` で業務の一覧を開き、登録から完了まで操作できる。
`/design-preview` ではデザインと入力バリデーションを確認できる。詳しくは [業務画面の生成と確認](web-generation.md) と [画面デザインの台帳と生成](appearance-generation.md) を参照する。終了は起動した端末で Ctrl+C。
DB・ビルド成果物はアプリ内の `data/`・`build/`・`.gradle/` に置かれ、設計の入力にも Git にも入らない。
`app/.gitignore` の `/data/` は `app/` 直下の保存先だけを除外する。Java パッケージの `src/main/java/.../data/` は生成ソースとして Git に登録する。
保存データは生成記録に含めず、再生成でも更新・削除しない。別の作業場所から起動すると DB の保存先も変わるため、上の起動手順では `app/` へ移動する。
`app/` だけを別の場所へコピーして同じ手順で実行できる。macOS・Linux では `sh ./gradlew test bootJar projects` を使う。

標準の todos 設計について Mapper・Service と業務画面を確認する場合は、リポジトリのルートで次を実行する。

```powershell
./samples/todos-sysdev/scripts/verify-app.ps1
```

PowerShell の無い環境（Linux・macOS・Git Bash）では、同じ手順の `scripts/verify-app.sh` を使う。

```bash
samples/todos-sysdev/scripts/verify-app.sh
```

この検証は `./gradlew test` には入れていない（毎回の待ちが長くなるので、意図して外に出している。GitHub Actions の `todos-application` が push ごとに回す）。業務モデル・生成の定義・ひな形を変えてアプリの型や操作が変わったら、`verification/` のテストも合わせて直す。手元でチェックするなら上のスクリプトを使い、GitHub 上で失敗が見つかったら、そのとき直す。

アプリだけを `scratchpad/application-verification/<作業ID>/` にコピーし、`verification/` の Mapper・状態型・例外・共通実行部・Service・画面入力・実 HTTP の結合テストを検証用コピーへ追加して実行する。
この検証用データは標準の `example.todos` と現在の業務項目を対象とする。生成したアプリ自体のテストは、パッケージやテーブルをオーバーライドした場合も確定項目から作る。
検証結果はコピー内の `build/reports/tests/test/index.html` に残す。元のアプリとその DB には書かない。

## Git に登録する内容の検証

コミット前には、設計・生成定義・固定資源・生成物・生成記録・検証コードの変更を `git add` してから、次を実行する。
取り出し先は毎回新しいフォルダにする。既存のフォルダは上書きしない。

```powershell
./samples/todos-sysdev/scripts/export-app-index.ps1 -Destination scratchpad/application-index-review
./samples/todos-sysdev/scripts/generate-app.ps1 -Workspace scratchpad/application-index-review/samples/todos-sysdev -Check
./samples/todos-sysdev/scripts/verify-app.ps1 -Application scratchpad/application-index-review/samples/todos-sysdev/app -Verification scratchpad/application-index-review/samples/todos-sysdev/verification
```

最初の処理は Git のインデックスから設計とアプリを取り出し、生成記録にあるファイルの登録漏れと内容の不一致を検出する。
手元の未登録ファイルや、ステージしていない変更はコピーしない。保存データが登録されている場合は、取り出す前に停止する。
取り出した除外規則を Git で検査し、保存データは除外され、生成物は除外されていないことも確認する。
続く再生成とビルドは取り出した内容を使う。CI も同じ手順を使い、登録漏れの検査を YDE のビルドより先に行う。

## 検証の分担と固定資源

- `TodosApplicationTest`: 確定設定と生成物の一致、未確定値を読まないこと、方式の変更と不正な入力の拒否。
- `TodosJavaModelsTest`: Form の要素型、物理列の網羅、オーバーライドの伝達、型の不足・SQL の不一致・Java 名の衝突による停止。
- `TodosMappersTest`: 全メソッドの網羅、検索と件数の一致、オーバーライドの伝達、未解決の条件・列・演算子による停止。
- `TodosServiceFoundationTest`: 処理の個別条件・明細の削除・親の検査対象、状態型・例外・採番の呼出名のオーバーライド、未解決の状態と呼び先による停止。標準型と同名にオーバーライドした Java のコンパイルも確認する。
- `TodosServiceBindingsTest`: ネストの入力型、親のキー、状態・物理名・呼出名のオーバーライド、未知の引数と更新内容の食い違いによる停止。
- `TodosServiceProgramsTest`: 全操作の実行手順、未対応の比較・参照・検査対象による停止。
- `TodosWebDesignTest`: デザインの確定値と Form の制約・メッセージの一致、未対応の入力による停止。
- `TodosWebBindingsTest`: 全操作の Form と Service の照合、オーバーライドされた項目名と明細・呼出名の接続、余分な項目・重複・型の不一致による停止。
- `TodosWebPagesTest`: 保存した確定値と画面・入口・読出しの一致、題と列順のオーバーライド、未対応コンポーネントと遷移先の不足による停止。
- `scripts/verify-app.ps1`（`verify-app.sh`）: 全 Mapper と全操作、画面入力からの更新と再検査、クリアの優先、確認時の非更新、親子の取り消し、同時採番、コメントの 1 行の編集と削除（番号の 1 件だけ・無い番号の拒否）、実 HTTP での全画面・二重送信・別タブ・入力の保持・行のボタンからの編集と削除、独立ビルド。
- `scripts/test-application-files.ps1`: 再生成の一致、空ファイル、競合、書込失敗時の復元、名前変更・削除の範囲。
- `scripts/test-application-index.ps1`: Git の登録漏れ・誤った除外規則・未登録ファイルの分離・保存データの保護・バッチの改行・生成記録の一致。
- `.github/workflows/todos-application.yml`: YDE の通常テストと別のジョブで、Git 登録内容の不足と除外規則、再生成の一致、アプリ単独のビルドを確認する。

固定する版は Java 21・Spring Boot 4.0.9・MyBatis Starter 4.0.1・Gradle 9.3.0。
[Spring Boot の対応範囲](https://docs.spring.io/spring-boot/4.0/system-requirements.html)と、
[MyBatis の対応範囲](https://mybatis.org/spring-boot-starter/mybatis-spring-boot-autoconfigure/index.html)を基に、独立ビルドで検証する。
対応版を変えるときは設定の形式と固定資源も更新し、同じ検証をやり直す。
Wrapper の取得元・作り直し方・ハッシュは [固定資源の記録](../assets/gradle-wrapper/README.md)を参照する。
htmx の版・取得元・ライセンス・ハッシュは [Web の固定資源](../assets/web/README.md) に記録する。
