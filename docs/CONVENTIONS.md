# 開発規約

本書はコードとドキュメントの書き方の規約を定義します。設計上の方針（依存方向・状態管理・安全性の原則）は [architecture/](architecture/README.md) を参照。規約を変更したら本書を更新してください。

## 1. 言語・コードスタイル

- Kotlin 公式コードスタイル（`kotlin.code.style=official`）。インデント4スペース、1行はおおむね120桁まで。
- KDoc・コード内コメント・コミットメッセージ・UI文言・エラーメッセージは**日本語**で書く（識別子は英語）。
- コメントは「何をするか」の逐語訳ではなく、制約・理由・注意点を書く（例: 「索引はディスク基準のため未保存編集は反映されない」）。
- パッケージごとの配置は [architecture/README.md](architecture/README.md)「モジュールと依存方向」の依存ルールに従う。コアの3モジュールと app-core（`app.core`・`app.index`・`app.schema`・`app.validate`・`app.text`・`app.session`・`app.skill`）と agent（`agent`・`agent.llm`・`agent.run`・`agent.auto`・`agent.eval`）に Compose を import しない（モジュールの依存にも入れない）。機械で確かめられる規則は repo-tests の `rules/SourceRulesTest` が守る（architecture/README.md「ソース規則テスト」）。

## 2. Compose UI の書き方

- 画面単位で `ui/` に1ファイル。ファイル内の大区分は `// ================ 見出し` 形式のセクションコメントで区切る。
- `YNode` ツリーを表示するコンポーザブルは、先頭で `doc.version` / `state.indexVersion` を読んで再コンポーズを購読する（読み忘れると更新されない）。
- **`Dispatchers.Main` は使わない**（提供モジュールがなく実行時例外になる）。単独の計算結果は既存のスナップショット状態へ渡せるが、文書の生成・キャッシュ公開・画面遷移を伴う処理は `ui.DesktopUiDispatcher` で EDT へ戻す。
- State を含む文書キャッシュも `mutableStateMapOf` 等で管理し、古い描画へ新しい文書を漏らさない。ファイル IO と UI 状態の反映は分離する（[workspace.md「文書キャッシュと Workspace」](architecture/workspace.md#文書キャッシュと-workspace)）。
- ツリーの変更は必ず `ctx.markEdited()`（または `doc.markEdited()`）とセットで行う。
- 画面を離れても残したい見え方（畳み・タブ・絞り込み・チェック・ツリーの展開）は `remember` に置かず `state.memory`（`ScreenMemory`）へ。覚えは「あれば使う・無ければ既定」で、再読込で無くなった鍵を誤りにしない。操作の途中（ダイアログ・メニュー・入力途中の欄）は `remember` のまま（architecture/ui.md「規律」）。
- 入力欄は `CompactTextField`、色は `Palette.*`、角丸は `PanelShape` を使う。生の `Color(0x...)` や Material 既定色をビューに直接書かない（テーマ切替が壊れるため）。
- 入力・フォーカス・補助表示は [UI 操作規則](architecture/ui-interactions.md) の適用範囲と例外に従い、共通部品を通す。フォームの Esc を画面ごとに実装したり、ウィンドウ全体で先取りしたりしない。
- 等幅で見せる文字（YAML ソース・差分・ログ・サンプル）は `AppFonts.Mono`（同梱の Cica。ビルド時に取得して資源 `fonts/cica/` に入る）。`FontFamily.Monospace` を書かない（OS 任せで日本語と英数の幅が揃わず、OS ごとに見た目が変わる）。
- 外部の UI ライブラリ（FileKit・Reorderable・Markdown の描画・Vico・ELK）は ui/ の 1 ファイルで包み、ライブラリの型やimport をその外へ出さない。より良いライブラリが見つかったとき、その 1 ファイルだけ書き換えれば済むようにするため。共通の部品（表＝`VirtualTable`・Markdown＝`MarkdownView`・ファイル選択＝`FilePickers`・並べ替え＝`ReorderableList`・グラフ＝`BarChart`・節点と辺の配置＝`GraphLayouts`）を画面ごとに作り直さない。
- 入力欄のプレースホルダーは呼び出し側で装飾しない（`Text("...")` のみ）。`CompactTextField` が「入力テキストと同サイズ・`Palette.SubText` 色」を一律に与える（画面ごとの濃さ・大きさのばらつき防止）。
- 文字サイズの目安: 文書見出し 18–20sp、節見出し 14sp、本文・項目名 13sp、操作ラベル 12sp、補足 11sp。
- フォームの余白は `FormSpacing` を基準にする。複合項目は単一項目より大きく区切り、入れ子は縦線と上限付きの字下げで示す。
- ペインの開閉は領域を示すアイコン・文字・表示状態を併用し、ペイン見出しにも閉じる操作を置く。
- 破壊的操作（削除・破棄・一括変更）は `AlertDialog` で確認し、確定ボタンの文言に `Palette.ErrorRed` を使う。

## 3. エラー処理・検証

- ユーザー操作に対する失敗は例外を漏らさず `Result` / `runCatching` で受け、`state.status` へ日本語メッセージで反映する。
- 事前条件は `require(...) { "利用者に見せられる日本語メッセージ" }`。
- 検証結果は `Issue(severity, message, path)` に統一し、必ず `YPath` を紐付けてジャンプ可能にする。

## 4. テスト

- テストは `src/test/kotlin` にプロダクトと同じパッケージで置き、`kotlin.test` を使う。
- **新設するテストのメソッド名は日本語**のバッククォート文で書き、意図を文で表す（例: `` fun `保存後もUndoできる`() ``）。既存の英語名テスト（例: `idPatterns filter candidates`）は無理に改名せず、そのファイルへ手を入れる機会に合わせて直してよい。
- **テストしたいロジックはコンポーザブルから純粋関数へ切り出し**、`internal` にしてテストする（例: `calculateDiff`, `combineProposal`, `parseResponse`）。
- 画面の振る舞い（項目が出る・閲覧専用の分岐・入力が文書の木に届く）は Compose の UI テスト（`runComposeUiTest`。画面無しで描き、semantics＝部品が持つ文字と操作で確かめる）で確かめてよい。見た目（色・配置）は見ない。fixture は一時ディレクトリへ写して使い、1 本は数秒に収める（例 `FormViewUiTest`）。
- テストに書きにくい画面の流れ（画面の行き来・ダッシュボード・図）は、実際の画面で確かめる。手順は `.claude/skills/ui-check/SKILL.md`（起動・画面の木の読み方・片付け）。
- 外部のネットワークは叩かない。APIクライアントはレスポンス解析関数（`parseResponse(statusCode, body)`）を単体テストする。
  ローカル接続の契約試験はインメモリ通信を優先し、待受と同梱ランタイムの検査だけは自分が起動した loopback と一時ポートを使って必ず閉じる。
- **OS に依存する絶対パスを書かない**: 全テストは GitHub Actions（Linux）でも回る。`Path.of("C:/ws")` は Linux では相対パスになり、`\` は区切りでなく名前の一部になる。絶対パスが要るテストは `Path.of("").toAbsolutePath().root` から組むか、一時ディレクトリを使う（文字だけを見る検査＝`FilePath` の入力に `C:/` を書くのは可）。
- 実行: `./gradlew test`（コミット前に通すこと）。コミット前フック（`scripts/git-hooks/pre-commit`）は docs-lint と規則・参照・devtrack のテストだけを回し、全テストは GitHub Actions（`.github/workflows/test.yml`）が push ごとに回す。
- コミット前の検査は `:repo-tests:preCommitTest`。全件実行も同じタスクに依存するため、入力が変わらなければ直後のフックで再実行しない。TODO の実サンプルの結合検査は `:app-core:sampleTest`、小さな入力の検査だけなら `:app-core:test -x :app-core:sampleTest`。
  `./gradlew test --tests '…'` の条件は各区分にも渡す。XML と HTML の結果は各モジュールの `build/test-results/<タスク名>/` と `build/reports/tests/<タスク名>/` に出る。
- サンプルを読む検査では原本と比較先を Gradle の入力に宣言する。`sampleTest` は設計・ひな形・生成アプリのソースを読むが、実行データ `app/data/` や `build/`・`.gradle/` は入力にもコピーにも含めない。

### スキーマ語彙と編集UIの同期

スキーマ語彙（項目・操作・検査）を追加・変更する場合は、パーサーと同時にメタスキーマ・設計画面・マニュアルを確認し、仕様（`devtrack/spec/`）の語を同じコミットで直す。
設計画面はメタ定義から未対応項目を補うが、`any` の説明を足しただけでは構造化入力の対応完了としない。
入力例を既存パーサーで検証し、`SchemaDefinitionCoverageTest`・`SchemaAuthoringTest`・`SchemaValueFormsTest` を通す。
意味モデルの内部項目として契約テストから除外する場合は、利用者が宣言する項目ではない理由を明記する。
構文だけの変更でモデルのプロパティが増えない場合も、入力用の形・選択肢と往復確認を更新する。
複合項目は入力欄だけで対応完了としない。構成ツリーの子項目・選択編集・全体表示との連動を確認する。
追加区画は共通の `schemaAdditionalOutline` を通し、区画名だけの別一覧を作らない。

### 語を変える・廃止するとき

定義の言語には、版の印（スキーマ文書や構成ファイルに書く版のキー）を持たない。語ごとに、仕様（`devtrack/spec/`）の状態で扱う。

- 語を足すだけの変更は、そのまま足す（既存の定義は読める）。
- 語の書き方を変えるときは、古い書き方を「別の書き方」（`alias`）として読み続けるか、廃止する。
- 廃止するときは、仕様の語の状態を廃止予定（`deprecated`）にしてから、読み取りで止める。止めるときは「未知のキー」ではなく、置き換え先を案内する誤りにする（検査の語彙の `removed`・読み取りの個別の案内）。
- 意味を黙って変えない。同じ書き方で意味が変わる変更は、コミットメッセージに既存の挙動の変更として書き、仕様の例を直す。
- 版の印が要るのは、配布した定義との互換を保証する必要が出たとき。そのときは ADR で決める。
`SchemaAdditionalOutlineTest` で新しいメタ項目の階層・原本パス・型・並べ替え／削除／Undoの選択追従を検査する。
実画面では三つの表示方式・狭幅・閲覧専用を確認し、自動テストと実画面確認の実施状況を分けて報告する。

## 5. Git

- コミットメッセージは日本語で「何を・なぜ」を要約する（既存履歴のスタイルに合わせる）。利用者に見える挙動を変えたときは、それをコミットメッセージに書く。
- **1 コミット 1 関心事**。論理的に独立した変更は分けてコミットする。機能の変更には、その機能の文書の更新を同じコミットに含める（文書と実装がずれない）。`samples/`・`labs/` のデータの追加や整備は別のコミットにする（機能の試験に要る最小の fixture は除く）。大きな機能は段階ごとに分ける。
- **改行コードは LF**（Windows のバッチ `*.bat` / `*.cmd` だけ CRLF）。決まりはリポジトリの `.gitattributes`（git の保存と取り出し）と `.editorconfig`（エディタ）に置き、開発者ごとの `core.autocrlf` に頼らない。ソースに生の制御文字（NUL など）を書かない（git がバイナリとみなし、差分と正規化から外れる。エスケープ `"\u0000"` で書く）。
- `samples/` は公開用のサンプル、`labs/` は今後の開発用の実験場で、どちらも履歴に含める。試作は `labs/` で作り、ある程度良いものができたら `samples/` へ置き直す。`scratchpad/` は `.gitignore` 対象（履歴に含めない）。
- **バージョンは2層**。外部バージョン（利用者に見せる。メジャー.マイナー.パッチ）は `gradle.properties` の `appVersion` で、リリース時に手で上げる。配布物の `packageVersion` もこれで、形式によってはメジャー 1 以上が要る。
- 内部バージョン（開発管理用。`yyyymmdd.ビルド番号`）はビルド時に git から自動算出する。HEAD のコミット日と、その日の何番目のコミットか。未コミットの変更があれば `-dirty`。`-PbuildVersion=…` で手動指定できる。
- 両方を `build-info.properties` として jar に入れ、スタート画面と CLI `version` が表示する（app-core の `core/BuildInfo.kt`）。

## 6. ドキュメント更新規約（重要）

文書は 2 種類に分ける。役割と更新のタイミングは [docs/README.md](README.md) の表が正で、本書には重複して書かない。

- **今の姿**: 何があるか・どう動くか・何を守るかを書く文書。書き直して小さく保つ。
- **記録**: 完了した計画・台帳・経緯。追記だけで `docs/archive/` に置き、読まない前提にする。AGENTS.md からリンクしない。

規則:

1. 1 つの事実は 1 か所に書き、他からはリンクする。
2. **完了したら移す**。ROADMAP のテーマが完了したら、devtrack の操作「テーマを終える」で、その時点で本文と節をそのテーマの記録の項へ移す（作り直した `archive/roadmap-history.md` に出る）。BACKLOG の指摘は devtrack で解決にすれば、作り直した `archive/backlog-closed.md` へ出る（[devtrack/README.md](../devtrack/README.md)「運用」）。今の姿の文書に「〜だった」「当初は」「〜へ移した」を書かない。
3. 設計・マニュアル・規約・機能索引・用語集・AGENTS.md（モジュールのものも）には、チケット番号（P／R／D／UX と決定の番号）と日付を書かない。経緯は git log と archive が持つ。台帳（ROADMAP・BACKLOG・UX-SCENARIOS）は番号を持つ。
   例外は機能索引の「未解決の指摘」の列だけ（devtrack から作り直す生成物で古くならない。古いままなら `DevtrackTest` が止める）。
4. **形（目安）**: 1 行は 300 字まで。表のセルに 2 文以上書かない（説明が要るなら見出しと箇条書きにする）。1 ファイルは 4 万字まで（機能索引と台帳は 8 万字、マニュアルは 6 万字）。
   これらは目安で、守るために語を削らない。長くなりすぎた文書の扱いは、字数でない別の方法を考える（指摘台帳）。
5. 見出しは短い名詞句にし、番号を付けない。他の文書やコードからの参照は「ファイル名＋見出しの文言」で書く（例: `architecture/checks.md「4 つの結果」`）。§番号や行番号で参照しない。
6. 行番号・件数など変わりやすい値を書かない。パッケージは接頭辞を省いた短い形で書く（§8）。
7. 機械チェック `scripts/docs-lint.sh` を通す。チケット番号の混入と切れたリンクは失敗、サイズ・行長・セルの文数は目安として報告だけ出す。`/sync-docs` スキルが呼ぶ。文書が指すファイル名・テスト名・見出しの実在は `./gradlew test` の `rules/DocReferencesTest` が見る。

### 用語の置換表

文書・コメント・UI 文言・エラーメッセージ・コミットメッセージは、エンジニア向けの普通の日本語で書き、一般的な技術用語を言い換えない。
既存の文書には言い換えた表現が残っている。まとめて直す作業は立てず、文書を直すたびに、直す箇所とその周りを下の表に沿って直す。
既存の文書の書き方に合わせて、新しい文を言い換えた表現で書かない。表に無い語も、同じ考え方（一般的な技術用語があればそれを使う）で直す。

| 言い換えた表現 | 使う用語 |
|---|---|
| 項目の形 | ID 付きレコード |
| 文書の形 | ドキュメント形式 |
| 解いた形 | 参照解決済み（の中間ファイル） |
| 足場 | 移行用の暫定処理 |
| 名前の付け替え表・呼び名 | マッピングテーブル・名前 |
| 読む側 | 参照元（下流の変換定義） |
| 個別の判断 | 個別のオーバーライド |
| 全体の判断 | 全体の方針指定 |
| 補正 | オーバーライド |
| 決まり（データの決まり） | 制約（データ制約） |
| 受け手 | 対象エンティティ（レシーバ） |
| 区画 | セクション |
| 断り・断る | 業務エラー・拒否する |
| 知らせ | 通知（完了通知） |
| 誤り（入力の誤り） | 入力エラー |
| 確かめる | チェックする・検証する |
| 運ぶ・持ち回す | 引き継ぐ |
| 並びの 1 件を番号で指す | 配列要素をインデックスで指定する |
| 入れ子（の要素） | 子エンティティ（ネスト） |
| 部品の木 | コンポーネントツリー |
| 起点の画面 | 遷移元画面 |
| テーブルへの読み書き | テーブルアクセス |
| 処理の手順 | 処理フロー |
| エラーの扱い | エラーハンドリング |
| 状態の判定 | 状態チェック |
| 検査記録 | 検証結果 |
| 写し | コピー |

[用語集](GLOSSARY.md) にある語のうち、この表にある語（補正・決まり・受け手・区画など）も、文書を直すときに右の用語へ直し、用語集の行も合わせて直す。
UI 文言とエラーメッセージを直すときは、その文言を期待値にしているテストも同じコミットで直す。

作業のたびに次を確認する:

1. **着手前**: 設計文書の該当する主題と、FEATURES の該当行を読む（どの文書かは docs/README.md）。
2. **実装後**: docs/README.md の表に従って更新する。機能を足したら devtrack の `features/` に 1 件足して FEATURES を作り直し（`./gradlew devtrackDocs`）、利用者に見える変更は manual/ に書く。
3. **完了したものは移す**（規則 2）。移す先が無いなら archive に新しいファイルを作り、`archive/README.md` に 1 行足す。

## 7. UXフィードバック運用（機能追加の完了報告と指摘の記録）

機能の追加・変更が「実際にどう触ればよいか分からない」まま放置されることを防ぎ、触り心地の指摘を開発ループへ確実に還流させるための規約。

- **利用者が操作できる変更の完了報告には「試し方」を含める**: チャットに（1）具体的な操作手順（起動方法・画面のたどり方・入力する値の例）と（2）**見てほしい観点**（どこに注目し、何を感じたら教えてほしいか）を添える。個別の動作確認の依頼はチャットで行う。
- 内部基盤だけの段階では、開発側が行った検証と未公開の範囲を報告する。自動テストの実行を利用者の操作確認の代わりにしない。
- 利用者が触って感想を返し、それを踏まえて**チューニングするかどうかを決める**（作りっぱなしにしない）。[UX-SCENARIOS.md](UX-SCENARIOS.md) には、オーナーが実際に操作して使用感を確認する、再利用可能なシナリオを置く。開発段階ごとの細かな確認手順や自動テストの実行案内は蓄積せず、既存シナリオに関わる操作変更を反映する。
- **気になりポイントは台帳へ即時記録する**: 作業中・試験中に見つかった「今のタスクと本質が異なる指摘」は、その場で直しに行かず（脱線防止）、まず devtrack に 1 件登録する（[BACKLOG.md](BACKLOG.md) は作り直す。手順は [devtrack/README.md](../devtrack/README.md)「運用」）。登録の敷居は最低にする（完璧な分析は不要）。
- 対応するか・いつやるかは後で個別に判断し、大きいものは ROADMAP の項目へ起こす。
- **良かった点も残す**: 方向性の確認になった所感（「この体験は正しい」）も台帳の所感メモ（devtrack の `notes/NOTE-01.yaml`）へ残し、チューニングの判断材料にする。

- **共通規則へ育てる**: 個別の指摘は適用箇所を絞って改善し、UX シナリオで確かめる。同じ目的・操作が複数箇所にあるときは、適用範囲・例外・共通部品・確認方法を [UI 操作規則](architecture/ui-interactions.md) にまとめる。
- 共通規則の範囲を広げるときも、対象の実装と検証を伴わせる。規則本文を台帳・マニュアル・各画面の設計へ重複させず、各文書の役割は [文書の地図](README.md) に従う。

## 8. モジュールの規約

[decisions/](decisions/README.md) の ADR は本規約と同格。矛盾があれば ADR を正として規約側を直す。

- **依存方向**（ADR-0002）: `yaml-core ← semantic-core ← workspace-core ← app-core ← agent ← desktop`（cli は app-core・agent・拡張まで・拡張 format-office は app-core まで）。コアからアプリ・Compose・AI・agent・skill へ依存しない。
- ローカル接続は `app-core ← local-server ← desktop / cli`。Ktor・MCP は local-server だけに閉じ、agent・拡張へ依存しない（[ローカル接続](architecture/local-connections.md)）。
- yaml-core と semantic-core の main ソースへ `java.nio.file.Path` を持ち込まない（テストが fixture 読込に使うのは可）。
- **パッケージ名**: 接頭辞は `dev.toros.yde`、その下にモジュールの根（yaml-core `yaml` / semantic-core `semantic` / workspace-core `workspace` / cli `cli` / app-core `app` / agent `agent` / local-server `server` / 拡張 format-office `format.office` / desktop `desktop`）。
- モジュール名と同じ名前のクラス（`YamlIO`・`SemanticEngine`・`WorkspaceSession`・`AppState`）とアプリの `Main.kt` は根に置き、ほかは根の下に置く（`semantic.schema`・`desktop.ui` など。対応表は architecture/README.md「モジュールと依存方向」）。同じ裸の名前を複数のモジュールに作らない。
- **文書とコメントでは接頭辞を省いた短い形**（`schema.FieldDef`・`validate/Validator.kt`）で書き、同じ短い名前が複数のモジュールにあるとき（`schema`・`validate`・`core`）はモジュール名を添える。
- **root にソースを置かない**: root はビルド全体の設定（settings.gradle.kts・buildSrc）だけ。テストは試す対象のモジュールに置き、1 つのモジュールの依存で書けないもの（入口どうし・入口と拡張の一覧をまたぐもの）と規則テストだけを repo-tests（テストだけのモジュール）に置く。
- **移動であって複製ではない**: ファイルをモジュール間で移すときは `git mv` し、旧位置に残さない。各ステップで `./gradlew test` を緑に保つ。
- **fixture は読み取り専用**: `test-fixtures/` の期待結果は [test-fixtures/README.md](../test-fixtures/README.md) にある。変更を伴うテストは一時ディレクトリへコピーして使う。`labs/` 配下をテストから読まない（labs は試作に合わせて変わり続け、テストの入力にも入らない）。labs の試作を使いたいときは、その時点の写しを `test-fixtures/` に置いて読む（規則テストの規則 21 が止める）。
- **設計の決定を変えるとき**は、既存の ADR を書き換えず、新しい ADR で上書きを宣言する。
- **機械で確かめられる規約は規則テストに足す**: 依存の向き・禁止する API・置き場の決まりのような規約は、文章に書くだけでなく `rules/SourceRules` の表に 1 つ足す（architecture/README.md「ソース規則テスト」）。
- **新しいモジュールの build.gradle.kts は 3 行から**: `plugins { id("yde.kotlin-module") }` と dependencies、固有の設定（資源の生成・テストの作業ディレクトリなど）だけを書く。共通の設定（Kotlin の版・toolchain 21・テストの依存・JUnit Platform・`fixtures.root`・絞り込みで失敗にしない）は buildSrc の convention plugin `yde.kotlin-module` が持つ。Kotlin の版は buildSrc/build.gradle.kts が正で、desktop の compose 用プラグインも同じ版にそろえる。Compose を使うモジュール（desktop）は Compose の版と JUnit 4 が絡むので別に書く。
- **Gradle のタスクの実行時の処理（`doLast`）からスクリプトの値を直接参照しない**: 手元の `val` に取ってから使う（`generateBuildInfo` / `copyHelp` の書き方）。Hot Reload の再コンパイルは構成キャッシュを再利用し、スクリプトの参照を持つタスクは復元できずに失敗する。

## 9. Core Calculus（新しい決定論的機能の設計レビュー）

新しい決定論的機能（検証・導出・ビュー・一括変更・リファクタリング等）を追加・拡張するときの規約。方針の原本は [CORE-CALCULUS.md](CORE-CALCULUS.md)（[ADR-0009](decisions/0009-core-calculus.md) で採択）。

- **実装前に CORE-CALCULUS「新機能追加時の設計レビュー」のチェックリスト（10項目）を通す**: 対象選択は Query か・値導出は Expression か・判定は Predicate か・集合演算は既存 Aggregate で足りるか・変更は Rewrite → PatchOp に lower できるか・既存評価器と意味が重複しないか・provenance を付与できるか・評価は決定的か・Unknown / Conflict の意味が定義されているか・新しい書込経路を作っていないか。
- **専用評価器・専用書込経路の追加条件は「既存 calculus で表現不能であること」**。表現できるなら組合せとして実装し、できないなら不足している最小プリミティブの追加を先に検討する（機能でなくプリミティブを増やす）。
- **設計メモ・完了報告に、その機能が6体系（Term / Query / Expression / Predicate / Rewrite / Construct ＋ Aggregate）のどこへ落ちるかを書く**。新分類は CORE-CALCULUS「既存機能の再分類」の分類表へ追記する。
- **LLM 境界**: 確定済み定義の実行結果を LLM に依存させない（AI＝定義を作る／Calculus＝実行する）。
- **語彙の予算**: 表面語彙（スキーマ・レジストリの新しいキー）を増やせるのは、**核にない演算へ名前を付けるとき**（例: flow の到達閉包）だけ。それ以外の新しい検証要求は、まず正準の綴り（[DESIGN-CHECK-CATALOG.md](DESIGN-CHECK-CATALOG.md) §8）の組合せで書けることを確認し、書けない場合も新キーより既存キーの拡張を優先する。
- 表面語彙を追加・変更したときは、CORE-CALCULUS の分類表へ追記し、DESIGN-CHECK-CATALOG §8 の正準の綴りと重ならないことを確認する。
- **検査は、まず YAML の定義体で書けるかを考える**（CORE-CALCULUS「定義層モデル」・architecture/checks.md「定義層の 3 段」）。検証に関わるものは4層——文法プリミティブ（yaml-core。YAML の構造と最小の構造チェックだけ・小さく保つ）／意味プリミティブ（semantic-core。どう解釈するか）／組込み定義体（同梱の YAML）／ユーザ定義。
  - 既存のプリミティブの組合せで無理なく書ける検査は、コードで作らず**定義体**（`builtin-definitions/*.yaml` の `functions` / `vocabulary`）にする。
  - 書けないなら、足りない部分を小さな意味プリミティブとして足す（想定される処理と計算は需要を待たずに用意してよい）。
  - 複雑なアルゴリズムの検査は**専用チェッカー**として個別に実装してよい（すべてを YAML で定義できる必要はない）。
  - yaml-core には、YAML の構造と最小の構造チェックに属するものしか足さない——迷うものは意味側。
  - **組込み定義体だけが使える特別な機能を作らない**（組込みにできることは利用者にもできる）。
  - 指摘のメッセージとエラー時の対応は、検査の実装へ作り込まず、定義の宣言（`message` / `responses`）で決める。設計メモ・完了報告には、その検査をどの層に置いたかを書く。
- **共有評価部を通す**: 値どうしの比較・出現からの値の読み出し・式側の出現選択は `semantic.SemanticExpression`（`compare` / `textAt` / `select`）を通し、`toDoubleOrNull` の比較や `firstOrNull { selector.matches }` を機能側へ書かない（比較の3値＝数値として読めなければ判定保留、選択の定義出現優先を全機能で同じにするため）。
- 規則系の検証語彙（起点エンティティごとに判定して定義出現へ報告する型）の指摘は、まず YAML の定義体で書く。配り方そのものを足すときは、カーネルの `validate/WorkspaceChecks.kt`（workspace-core）に**診断を1つ足す**——判定式やメッセージ組立を配送先（報告先／出現先）ごとに書かない。規則の level → 重大度は `CoverageLevel.toSeverity()`。
- **変更操作は Rewrite 共有基盤を通す**: 文書への変更を生成する操作（リファクタリング・一括変更の類）は「場所の列挙 × 絞り込みと中止条件 × 場所ごとの操作」で書き、列挙と集積は `semantic.SemanticRewrite`（`walkDocument` / `fieldHits` / `reach` / `forEachSchemaEntry` / `rewriteDocuments` / `PlanOps`）を使う——スキーマ誘導の走査や文書ループを操作ごとに書き直さない。
- 中止条件は部分計画を返さず全対象の評価後にまとめて中止する。計画の内容（操作の順序を含む）を変える変更は `RefactoringPlanGoldenTest` の期待値差分としてレビューし、既存挙動の変更ならコミットメッセージに書く（architecture/schema.md「リファクタリング」）。
- **新しい YAML を組み立てる処理は、まず変換定義で書けるかを考える**（CORE-CALCULUS「Construct Calculus」・architecture/transform.md「変換」）。入力の YAML から別の形の YAML を作る処理（スキーマからの導出・一覧や帳票のもとになる値の一式など）は、`SemanticTransform` の変換定義（選ぶ × 組み立てる × 規則を子に当てる）で書けるかを先に確かめ、書けないなら足りない部品を足す。
- 組み立ての Kotlin を機能ごとに書き足さない。変換の出力はワークスペースへ保存しない（原本へ書くなら Rewrite を通す）。
