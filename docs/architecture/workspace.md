# ワークスペース

ワークスペースの物理配置（レガシー構成・`.yde` 構成）と機能の適用範囲（エディタ層・台帳層）の判定は `WorkspaceLayout` に一元化する。
アプリはディスクを映すセッション（`core.Workspace` の内部）と編集用のセッション（`DocumentSession`）を持ち、ディスクの変更の取り込みは `Workspace.noteDiskChanges` が振り分ける。変更セットの適用はカーネルの `ChangeSetApplier` の 1 実装。

## 部品

| 部品 | ファイル | 責務 |
|---|---|---|
| `WorkspaceLayout` | workspace-core/layout/WorkspaceLayout.kt | 配置ポリシー。レガシー／`.yde` 構成の判定・ゾーン解決（`zoneOf` / `isReserved`）・台帳判定（`inLedger`）・索引除外（`indexExcluded`）・定義体のスコープ（`scopes` / `scopeOf`） |
| `DefinitionScopes` / `ScopeChecks` | workspace-core/layout/DefinitionScopes.kt・workspace/ScopeChecks.kt | 定義体のスコープの宣言の読み取り（`workspace.yaml` の `scopes:`）と、スコープの点検（宣言の誤り・重なり・使ってよいとしていないスコープを使う誤り） |
| `Workspace` / `WorkspaceScan` | core/Workspace.kt | ヘッドレスなワークスペース操作の窓口（開く・読む・保存・検証・変更セット適用・`schemaFor`・`refresh`）。相対パス解決はワークスペース外への脱出を拒否 |
| `WorkspaceSession` | workspace-core | カーネルのセッション（読み込み・派生状態・履歴・トランザクション・保存・`fork`・`planRefactoring` / `applyRefactoring`） |
| `WorkspaceReader` | workspace-core | 読み込み（スキーマ・文書・派生状態の導出 `derive`） |
| `EditBuffer` / `WorkspaceRecords` | core/Documents.kt | 文書キャッシュ層の中核（複数ドキュメントの再出力・保存内容との比較・一覧レコード・一括編集） |
| `FileWatcher` | core/FileWatcher.kt | WatchService による再帰的なファイル監視。「変更があったか」のフラグだけを通知し、使えない環境では open() が null（ポーリングへフォールバック） |
| `ExternalCheck` / `ExternalScan` | session/ExternalCheck.kt | 外部変更の確認の材料と結果。一覧の走査・本文の照合・再読込の候補の読込を IO 側で行うための、場所・更新時刻・不変の原文の写し |
| `ChangeSet` / `FileChange` / `ChangeSets` | workspace-core/changeset/ChangeSets.kt | 変更セット（複数の文書への変更の束・base ハッシュ・YAML の読み取り） |
| `ChangeSetApplier` / `ChangeSetApplication` | workspace-core/workspace/ChangeSetApplier.kt | 変更セットの適用の本体 |
| `RefactoringImpact` | workspace-core/workspace/RefactoringImpact.kt | リファクタリングの計画のうち定義文書を見て決まる分 |
| `Disclosure` | core/Disclosure.kt | 段階的開示（カタログ → 骨子 → ノード全文・文字数予算つきバンドル） |
| `Bench` | core/Bench.kt | 合成ワークスペースの生成と計測（[README.md「規模の計測」](README.md)） |
| `ParallelReads` | workspace-core/workspace/ParallelReads.kt | 全読込の本文を読む並列。文書ごとの「読む直前の実パスの確認 → 読み取り」の組を流し、結果を入力の順に並べる。本数は環境変数 `YDE_READ_THREADS`（既定 8・1 で並列にしない）、32 件未満は呼び手のスレッドで読む |
| `Timings` / `OpenTimingsLog` | workspace-core/workspace/Timings.kt・desktop/OpenTimings.kt | 処理の段階ごとの時間の記録。読み込みは呼び出し側がスレッドに置いた記録へ書き（`Timings.within` / `measure`）、画面は開く処理を最初の描画まで測って `.yde/state/timings.log` に追記する。CLI は `--timings` |
| `BuildInfo` | core/BuildInfo.kt | ビルド時に生成される `build-info.properties`（外部バージョン・内部バージョン・コミット）を読む |
| `WorkspaceTemplate` / `WorkspaceTemplates` | workspace-core/WorkspaceTemplates.kt | 出発点のテンプレート（資源 `templates/`。台帳 `template.yaml` の名前・説明・問い `params` と、写すファイル） |
| `WorkspaceInit` / `InitRequest` / `InitPlan` | workspace-core/WorkspaceInit.kt | ワークスペースの初期化の計画と書き込み（テンプレートの展開・後入れ・答えの整形と点検・初期化済みの判定・後入れの候補） |
| `InitWizardHost` | ui/shell/InitWizard.kt | 初期化ウィザード（浮いたパネル。場所 → 始め方 → 内容 → 確認 → 作成して開く） |

## ワークスペース構造と layout

- 配置の判定は `WorkspaceLayout` の 1 つのポリシーオブジェクト。「どこが定義・記録ディレクトリか」「どこが台帳か」「索引から除外するか」の述語群に分解されている。機能側でプレフィックスやディレクトリ名の直書き判定を書かない。
- **2 つの構成モード**: `.yde/` が無ければレガシー構成（ルート直下の `_schemas` 等 7 予約ディレクトリ・台帳＝ワークスペース全体）。あれば `.yde` 構成（定義・記録は `.yde/schemas` 等のサブディレクトリ・`.yde/workspace.yaml` の `ledger:` で台帳ディレクトリを宣言。未宣言なら全体）。判定は `WorkspaceLayout.of(root)` で、`Workspace` が保持し `refresh()` で再評価する。
- `.yde/workspace.yaml` の変更は走査規則が変わるためスキーマ変更と同じ扱い（全再構築）。レガシー → `.yde` の移行は CLI `migrate`（ディレクトリ移動と構成ファイル作成だけ）。
- `.yde/workspace.yaml` の `files:`（`FilePolicy`＝`WorkspaceLayout.files`）は file 型の値の許可: `outside`（ワークスペースの外）・`allowedRoots`（外でも許す場所）・`missing`（無いファイル）。読めない値は既定（外は警告・無いファイルは違反）。ファイルの存在は `DocumentStore.exists`（YAML 以外も）が答え、`LoadedWorkspace.fileExists` と `WorkspaceSession.fileExists` が検証へ渡す。
- 構成ファイル（`workspace.yaml`）には、構成のメタスキーマ（`builtin-workspace`）だけを当てる（`WorkspaceLayout.isConfigFile`。一般スキーマの `match` は及ばない）。決まった語でないキーは検証の警告になる。`_runs/`（runs ゾーン）は索引対象外。
- 生成の定義の置き場は transforms ゾーン（`.yde/transforms`・レガシーは `_transforms`。メタスキーマは `builtin-transform`、`kind: library` の規則ライブラリは `builtin-transform-library`）。生成は [transform.md「生成（業務モデルから文書へ）」](transform.md)。
- 段の規則と補正の置き場は stages ゾーン（`.yde/stages`・レガシーは `_stages`。メタスキーマ `builtin-stage`）。段の並びは `.yde/workspace.yaml` の `stages:`（`DefinitionStages`＝`WorkspaceLayout.stages`。ADR-0034）。段の項は [transform.md「段の項（段階的詳細化）」](transform.md)。
- **定義ゾーンの下のフォルダ**: ゾーンの判定（`zoneOf`）とメタスキーマの match は深さを問わない。ファイルから定義を読む入口（ビュー・レポート・skill・エージェント・アクティビティ・評価）は `WorkspaceLayout.definitionFiles` で一覧を取り、下のフォルダも読む（点で始まるフォルダと、外を指すリンクは除く。並びはゾーンの中の場所の順）。フォルダは置き場所の整理だけで名前空間にしない。ID はゾーン全体で 1 つで、重なりは各読み込みが両方の場所を示して誤りにする。誤りの文の名前は `WorkspaceLayout.nameInZone`（`business/todo.yaml`）。`Files.list` でゾーンのすぐ下だけを読む書き方は、ソース規則テストが拒む。
- **定義体のスコープ**（ADR-0032）: `.yde/workspace.yaml` の `scopes:` は、名前のある定義体のまとまり（業務モデル・設計など）。中身は構成ディレクトリから見た場所の glob（`include`）で書き、`WorkspaceLayout.scopeOf` が定義体の場所から引く。1 つの定義体は 1 つのスコープで、`uses` は使ってよい別のスコープ（一方向）。点検は `ScopeChecks` がスキーマの読み込みの誤りに出す。スコープが変わると構成が変わるので、定義を読み直す（`layout != disk.layout`）。生成はスコープのスキーマだけから業務モデルの項を作る（[transform.md「生成（業務モデルから文書へ）」](transform.md)）。
- 表示状態は `WorkspaceLayout.stateDir`（レガシーは `_state`、`.yde` 構成は `.yde/state`）。文書集合・台帳・索引から除外し、外部変更通知でも意味の再計算を行わない。CLI `migrate` はこの領域も移す（[図の手動位置](diagram-positions.md)）。

## ワークスペースの初期化

新しいワークスペースを作る入口。1 つのワークスペースに 1 度だけ動く前提で、初期化済みかどうかは `.yde/` かレガシーの `_schemas/` の有無で決め、印やフラグを残さない。

- **計画は 1 つ**: `WorkspaceInit.plan(root, request)` が「どの相対パスにどんな中身を書くか」（`InitPlan`）を作り、画面（`InitWizardHost`）と CLI `init` はそれを見せて `WorkspaceInit.apply` で書く。入口に組み立てや書き込みの規則を書かない。
- **所有を確認して書く**: 画面は `AppState.initializeWorkspace`、CLI は命令の入口で [ワークスペースの所有](local-connections.md#ワークスペースの所有) を取得してから適用する。カーネルの初期化計画・適用規則には OS の排他を混ぜない。
- **求めは 2 つ**: テンプレートの展開（`InitRequest.FromTemplate`＝テンプレート・答え・サンプルデータの有無）と、既存のフォルダへの後入れ（`InitRequest.Adopt`＝`.yde/workspace.yaml` の `ledger:` の宣言だけ）。どちらも `.yde` 構成で書く。
- **テンプレートはファイル**: リポジトリの `templates/<id>/` を workspace-core のビルドが資源 `templates/` へ写し（一覧は `index.txt`、各テンプレートのファイルは `files.txt`）、`WorkspaceTemplates` が読む。Kotlin に埋め込まない。
  `template.yaml` の `params`（操作の `params` と同じ、項目の定義の配列）を持つテンプレートは「問いを持つ」テンプレートで、「自分の項目で」の実体（`WorkspaceTemplates.CUSTOM`）。持たないものが「テンプレートから」に並ぶ。
- **答えからの組み立ては Construct**: 問いを持つテンプレートの YAML は、答えを「いまの場所」とし答えを `params` に渡して、変換定義のひな型（`TransformDef` ＋ `SemanticTransform.run`）で組み立てる。ファイル名と Markdown の `{名前}` は `Projection` で埋める。組み立てた結果が無い・空のファイルは作らない。
  答えは `normalizeAnswers`（前後の空白・空の答え・既定値）で整えてから `checkAnswers`（必須・形式・選択肢・数）で点検する。問いの名前に繰り返しの予約語（`key` / `index`）は使えない。
- **サンプルデータの有無**: 台帳（組み立てた `.yde/workspace.yaml` の `ledger:`。未宣言なら `.yde/` と Markdown 以外）の中のファイルがサンプルデータ。含めないときは写さず、`match` が 1 つのファイルを指す文書スキーマのぶんだけ、スキーマの初期値（必須の項目と既定値を持つ root 直下の項目）で空の文書を作る。台帳のフォルダは中身が無くても作る。
- **開く前に書く**: ワークスペースを開く前に直接書くので履歴（Undo）は無く、既存のファイルは上書きしない（`InitPlan.skipped`）。確認の画面が作られるファイルを全部見せる。開いたあとの着地は `openWorkspace` の決まり（ダッシュボードがあればダッシュボード）で、後入れだけは設計スペースの「既存文書から推測」を開いて迎える（`AppState.pendingDesignInfer`）。
- **画面の入口**: スタート画面・「ファイル」メニュー・コマンドパレットの「新しいワークスペースを作る…」と、未初期化のフォルダを開いたときの編集スペースの案内（`AppState.isUninitializedWorkspace`。案内はモーダルにせず、閉じたことは `ScreenMemory.initBannerDismissed`）。どれも `AppState.startInitWizard` を呼び、Main がスペースに関係なく載せる。

## エディタ層と台帳層

- 分割基準は「単一ファイルで完結するか」。スキーマ適用（match → フォーム・単文書検証・表示解決）は 1 文書とスキーマ定義で完結するためエディタ層＝台帳外の YAML にも効く。`match` は常にワークスペース相対。
- 台帳層（ID 索引・参照解決・バックリンク・カバレッジ・ビュー・エージェント・自動化・入出力 skill・検証の集計）は `inLedger` のファイルだけを対象にする。台帳外の文書では未解決参照を情報レベルへ降格する（`Validator.validate` の `indexed` フラグ）。
- 走査は台帳と構成ディレクトリのみ（`WorkspaceScan`。隠しディレクトリを枝刈り、`.yde` だけ例外）。台帳外 YAML の表示・編集は UI 側の別走査（`AppState.editorFiles`）で、ファイルツリーで視覚的に区別する。
- 書込権限: エージェントの書込可否は `inLedger`（メタアクティビティは定義ゾーンも可）に一本化（app-core の `Toolset`）。`.yde/workspace.yaml` と `schemas` / `runs` ゾーンはメタでも書込不可。skill・evals のパース時の静的検査は保守的に「`_` または `.` 始まりのパス禁止」。

## 文書キャッシュと Workspace

- セッション側の `session.DocumentSession`（Compose 非依存）が、走査・スキーマ・索引・更新方針を保持する `core.Workspace` とカーネルのセッションを持ち、写し（`schemas` / `yamlFiles` / `indexVersion` / `editVersion`）・開いている文書（`DocumentState`）・未保存編集を重ねた索引と派生・編集の記録・セッションの開き直しとディスクとの同期・再読込と保存・履歴の一手・全体検証と検索・一括変更・リファクタリングの計画と適用・文書の作成・配置の計画と前後・操作（アクション）の論理を担う。core 側を更新したら `mirrorCore` で写し直し `indexVersion` を進める。
- `AppState`（画面側）は WorkspaceHost のセッションを受け取り、`observeChanges` で Compose の状態へ写す。文書の殻（`OpenDocument`）のキャッシュ（`docCache`）・ナビゲーション・通知・確認と画面の追随を担い、編集元の画面の印と記録 ID の対応も持つ。
- セッション・監視・実行の寿命と処理中の受付は [local-connections.md「共通状態と寿命」](local-connections.md#共通状態と寿命) にある。
- `OpenDocument` は `EditBuffer` のシェル（[editing-history.md](editing-history.md)）。編集 API の意味を変えるときは `EditBuffer` を直す。
- `docCache` は `mutableStateMapOf` で、文書と内部の State を同じスナップショットから参照する。描画開始後に生成した文書は次の描画から見え、破棄したスナップショットの文書は公開しない。
- 一覧・一括編集（`WorkspaceRecords`）は「未保存編集を優先する木の取得」を注入で受ける。UI は docCache を、ヘッドレス経路はディスクを渡す。
- `Workspace.refresh` は、開いたセッションが読んだ結果を `SchemaLoader.fromKernel` でアプリの形にする。app-core でファイルからスキーマを読み直さない。
- 全読込では `FileSystemDocumentStore.capture` が YAML 本文・更新時刻・Markdown の一覧を一回の走査から集める。`Workspace.loadedFiles` は読込候補の採用にだけ使い、監視時には取り直す。
- `WorkspaceReader.load` の原文を `LoadedWorkspace.storeTexts` から保存基準へ渡す。解析後に原文を読み直して基準だけを新しくせず、読込中の変更も後の照合・保存競合で検出する。
- 読み込みは、全文書の保存基準の書き出しと構造の検証をしない。保存基準（`WorkspaceDocument.persistedText`）は読み込んだ木を書き出した文字で、読まれたときに書き出す。木が読み込んだときのままなら（`matchesPersisted`）、未保存の判定と保存は書き出さずに済ませる。
  構造の検証の結果（`WorkspaceDerivedState.structuralIssues`＝`StructuralIssueMap`）は、文書ごとに読まれたときに計算し、増分の導出では計算していない入れ物をそのまま引き継ぐ。全部を読むのは `requireValid` の適用と CLI の shell の `validate` だけ。
- `WorkspacePaths.ReadBoundary` は一回の列挙・読込の間だけルート実パスを固定し、対象の実パスは本文へのアクセス直前にも確認する。外部リンクを拒否し、対象の検査結果や書込の境界を操作間で使い回さない。
- 全読込（`capture`）では、YAML の実パスを本文を読む直前の 1 回だけ確かめる。守りはこの確認で、一覧で確かめるのはフォルダ（外のフォルダへ降りない枝刈り）・リンクのファイル（リンク先の時刻を読む前に）・読まずに一覧に出す Markdown だけ。読む直前に確かめられない文書は読まずに一覧から外し、開く処理は続ける。フォルダの実パスを覚えて読む直前の確認を省くことはしない（読込中の親フォルダの差し替えを見逃すため）。
- 全読込の本文は `ParallelReads` で文書ごとに並列に読み、一覧の順に並べ直す。確認と読み取りは同じスレッドで続けて行う。読めない文書があれば、全部を待ってから一覧の順で最初の誤りを投げる（1 本で読んだときと同じ誤り）。スレッドに渡すのはパスと境界（変わらない値）だけで、返すのは原文だけ。セッションや文書の木には触れない。

## 外部変更の取り込み

- 保存・外部変更・変更セット適用のいずれも、`Workspace.noteDiskChanges` が「スキーマ（`_schemas/`）・構成ファイル・派生スキーマの導出元文書が変わったら全再構築、それ以外は変更ファイルだけの増分更新」を振り分ける。UI・CLI・エージェント経路が共有する。
- 外部変更の検出は `FileWatcher` の変更フラグ（または 1 秒周期のフォールバック）から `pollExternalChanges`（セッション側）のスタンプ比較へ進む。編集・履歴がある場合は下記の候補取り込みを使い、それ以外は増分更新する。
- 確認は 3 段に分かれる。所有スレッドの `prepareExternalCheck` が場所・更新時刻・保存済みの原文の写し（`ExternalCheck`）を作る。
  `ExternalCheck.scan` が一覧の走査・本文の照合・再読込の候補の読込を行い、所有スレッドの `applyExternalCheck` が取り込む。
- 画面の監視は scan を IO で行う。`pollExternalChanges` と `AppState.noteFileEvents` は 3 段をその場で続けて行う。
- 確認の間に保存・取り込み・セッションの交換があれば、`applyExternalCheck` は古い結果で印や本文を戻さずに断り、次の確認に回す。同じ時刻の上書きとして見つけた文書は、取り込む前にいまの保存基準で比べ直す。
- 一覧の走査（`WorkspaceScan`）とまとめた読込（`DocumentStore.readAll`）は、ルートの実パスを 1 回の走査・読込の間だけ共有し、項目ごとの実パスは毎回確かめる。

- 自動化エンジンの監視もイベント駆動＋フォールバック（[agents.md「自動実行」](agents.md)）。

## 再読込と履歴の保持

- `DocumentSession.reload`（入口は `AppState.reload`）はディスク版の `core.Workspace` を候補として開き、編集用セッションの `refreshFrom` で取り込みを検査する。成功した場合だけディスク側と画面のミラーを交換する。
- `WorkspaceSession.refreshFrom` は既知の生テキストとの差から変更を求め、未保存文書・削除予約・アプリが渡す下書きの保護対象を残して外部版を候補へ反映する。派生状態の導出まで成功してから交換し、ストアへは書かない。
- 構成と定義が変わらない取り込みでは、入れ替わった文書だけを増分で導出し直す。定義・構成が変わったときは全体を導出し直す。
- Undo/Redo の両スタック・未表示文書を含む working・保存基準・削除予約・配置履歴を維持する。画面側の文書・下書き・カーソル・`historyLocations` も変更のない対象では保持する。
- 保護対象の外部変更は保存基準ごと未解決の競合として残し、無関係な変更は取り込む。保存と Undo/Redo は生テキストの比較で停止し、明示的な上書き許可かディスク版の採用で解決する。
- 採用した外部版に触れる既存の Undo/Redo 記録は `invalidatedHistory` に対象を記録し、履歴自体は消さず適用を拒否する。一括履歴の一部だけを適用せず、その後の新しい編集は通常どおり戻せる。
- スキーマ・導出元・構成が変わった場合は、保護した working と外部版を合わせた候補からスキーマ・割当・派生を再構築する。定義の読込エラーや、新構成が編集・履歴の対象を扱えない場合は全体を中止し、現在値・保存基準・履歴を残す。
- 保存・監視による同期でも、保持すべき状態がある場合は同じ `refreshFrom` を使う。失敗時にセッションの開き直しへ降格しない。
- カーネルの `reload()` は履歴を捨てて開き直す低水準 API のまま。通常の画面再読込には使わない。
- 明示的な破棄は `AppState.requestDiscardAndReload` → `ui/ReloadConfirmationDialog` → `confirmDiscardAndReload`。未保存の対象と両スタックの件数を示し、確認時の文書・下書き・セッションが変わっていない場合だけ実行する。
- 破棄では新しい Workspace・編集用セッション・ファイル一覧の読込成功後に交換し、文書キャッシュ・復帰先・通知・確認待ちを消す。キャンセルと読込失敗では残し、ディスク上の内容や配置を巻き戻さない。
- Core Calculus 上は既存 Term と変更履歴の整合を保つ状態管理で、Query・Expression・Predicate・Aggregate・Rewrite・Construct の演算や書込経路を追加しない。

## 保存時の競合

- `WorkspaceSession.save` / `saveAsText` は書き込み・削除の直前に既知の生テキストと現物を比較する。dirty の正規化テキストとは分けて持ち、更新時刻に依存しない。
- 不一致は対象の保存失敗として返し、履歴と未保存内容を残す。`SaveResult.conflicts` とテキスト保存の `externalConflict` は読み取りエラーと区別する。
- `acknowledgeStoreText` は明示上書きで許可された版を記録する。dirty の基準は変えず、保存前に再び内容を比較する。`acceptStoreText` は採用したディスク版へ文書と保存基準を揃える。
- アプリは自動値を入れる前にも検査し、競合した文書を除いて保存する。テキスト文書・構成ファイルは `OpenDocument.expectedStoreText` を比較基準に使う。
- 未保存の文書は監視による取り込みから除く。ワークスペース構成が同じなら、同時に届いた他文書の通知でも、未表示文書の Undo と保存基準を保持する。
- ファイル配置変更の強制保存も検査を通す。検査済みの控えに物理移動と文面変更を適用した期待値を使い、現物の読み直しで外部変更を承認しない。
- 比較と書き込みの間を排他する OS ロック、および複数ファイルの保存全体の原子性は保証しない。

## 開く処理の時間の記録

- 段階の区切りは `Timings.measure` で書く。記録はスレッドに置いたもの（`Timings.within`）にだけ書き、置かれていなければ何もしない。ふだんの処理と、ほかのスレッドの処理には影響しない。
- 区切りは、読み込み（`WorkspaceReader.load` のファイルの読み取り・YAML の解析・スキーマの組み立て・スキーマの割当・意味の導出）と、`Workspace.refresh`（ファイルの一覧と本文・組込みスキーマ・セッション・索引と定義の窓口）に置く。
- 何度も呼ぶ小さな処理（文書ごとの実パスの確認・本文の読み取り）は `Timings.measureEach` で名前ごとに合計し、「名前（n 回の合計）」の 1 行で出す。`FileSystemDocumentStore.capture` は、ルートの実パス・一覧・本文と、その中の文書ごとの実パスの確認と読み取りの合計を区切る。
- 処理を別のスレッドへ分けるときは、分ける側で `Timings.carrier` を取り、分けた先で `Timings.carry` する（記録と、分けた時点の深さを渡す）。複数のスレッドで測った合計には本数を添える（各スレッドの時間の合計なので、経過より長くなる）。
- 画面は `DesktopRuntime.openWorkspace` が所有権・読み込み・写し・切り替え・画面の状態を測り、`AppRoot` が開いた後の最初の描画を待って閉じる（`AppState.finishOpenTimings`）。
  切り替えから最初の描画までは、画面のスレッドに記録を置いたままにする（`Timings.attach`。最初の描画か、開けなかったときに `Timings.detach`）。その間のビュー定義の読み込み・ビューの行の解決・ダッシュボードの集計・業務の流れの集計が、回数つきの合計で内訳に出る。記録は表示状態の置き場の `timings.log` に新しい 50 件まで残し、状態欄に合計を添える。
- CLI は `--timings` を付けたコマンドの、開く段階とコマンドの処理（`validate` は全体の検証）を標準エラーに出す。

## セッションの fork

- ワークスペースを開くとき、`WorkspaceSession.fork()` がディスクを映すセッションの読み込み済みの状態から編集用セッションを起こす。読み込み・パースを重複せず、履歴は引き継がない。通常の再読込は上記の `refreshFrom` を使う。
- 文書の中身は初めは同じものを指すが、セッションは変更のたびに対象を写してから書き換える（ADR-0003）うえ、導出した結果は毎回新しく作る変わらない値なので、片方の編集はもう片方へ漏れない。未保存の変更を持つセッションからは起こせない。
- 2 つのセッションを 1 つにまとめない。編集用は未保存の編集と作業中のスキーマを持ち、ディスクを映す側はエージェント・自動実行・CLI の基準。

## 変更セットの適用

- `ChangeSetApplier.apply(base, changeSet, dryRun, requireValid, target)`: ①変更ごとにストアの内容に対して競合を判定し（`create` は既にあれば競合・`base` のハッシュの食い違いは競合）、メモリの上で操作を当てる。1 件でも失敗すれば何も書かない。
- ②適用後の姿を重ねた派生状態の上で、変更した文書をアプリの検証と同じ組み立て（`DocumentValidator`）で検証する。③`requireValid` なら検証のエラーが残るときも書かない。④書き込みはセッションの 1 つのトランザクション＋保存。Undo 1 回で全部の文書が戻る。
- `base` は競合の判定と検証の基準にするセッション、`target` は書き込み先。CLI と app-core の `Workspace.apply` は同じセッションを両方に使う。アプリの承認の経路（`applyViaSession`）は `base` にディスクを映した内部のセッション、`target` に編集用のセッションを渡す（検証の基準はディスクの内容）。
- 適用できるのはセッションが読み込んでいる YAML 文書と新しく作る文書だけ。変更セットの `file` はワークスペース相対のパスだけ。
- 保存時に自動で入る値（更新日・版。[auto-values.md](auto-values.md)）は、操作を当てた木へ検証の前に入れる（必須の更新日が無い新しい要素も通る）。同じトランザクションに含まれ、Undo 1 回で一緒に戻る。「今」は `apply` の `now` で渡す。
- app-core の `Workspace.apply` / `applyViaSession` はカーネルの適用を呼び、結果をファイルの座標へ写して、書いたファイルの分だけ索引を更新する。カーネル側の CLI は `workspace apply <root> <変更セット.yaml> [--dry-run] [--require-valid]`（終了コード 0＝成功・2＝競合や操作のエラー・3＝検証エラーで書き込まず）。
- `prepare` は検証と自動値を含む確定候補を文字列で保持し、`applyPrepared` はその内容を保存する。書込途中の失敗は文書別の保存済み・未保存・結果不明として返す。
  既存の `apply` はこの二段を呼ぶ互換窓口。外部確定は独立したセッションへ書き、編集用には結果だけを取り込む → [ローカル接続「操作の計画と外部確定」](local-connections.md)。

## リファクタリングの影響

フローのprojection内の言及は、フィールド・ID・関係名・スキーマIDの変更計画に含める。フローは差し込み口を通る種類なので、言及の場所と文書の移動の警告は差し込み口（`ViewKind.mentionSites` / `moveWarnings`）が返し、`RefactoringImpact` が文に組む（[views.md「ビューの種類の差し込み口」](views.md)）。
静的な意味を保証しない保守的な走査であり、規則・条件・辞書キーも確認対象として列挙し、自動置換しない。
埋め込みのビュー参照はref型として通常の改名計画へ含まれ、専用の書込経路を持たない。

- リファクタリングの計画のうちワークスペースの定義文書を見て決まる分（フィールドの改名へのビュー定義の追随・宣言節と定義文書の言及の警告・フィールドの削除の言及の警告・文書の移動でビュー定義の対象から外れる警告）は `RefactoringImpact` が作り、`WorkspaceSession.planRefactoring` が計画に含める。
- ビュー定義・スキーマ文書・定義文書の内容は保存されている内容から読む（`storedText` / `storedDocuments`。ディレクトリの直下のファイルだけ・ファイル名順）。どの入口（アプリ・CLI・シェル）でも同じ計画になる。app-core の `core.RefactorImpact` は窓口。
- app-core に意図して残す読み出しモデル: 画面とエージェントの文脈づくりのためのもの（`Traverse`・`Disclosure`・`Search`・`SchemaInference`・`IdSuggest`・`Aspects`・`Readiness`）。

## 規律

- `WorkspacePaths` が相対パスと実体の所属を検証する。新規作成先は最も近い既存祖先を確認し、外部リンク・壊れたリンクも拒否する。AI の書込先は内部リンクも拒否する。
- 変更セットの事前検証失敗では原本を書かないが、保存段階の I/O 失敗では部分保存があり得る。セッションのトランザクションとディスク全体の原子性を混同しない。
- 配置判定は `WorkspaceLayout` に一元化する。機能側で `startsWith("_")` やディレクトリ名の直書き判定を書かない。
- ディスクの変更の取り込みの振り分けは `Workspace.noteDiskChanges` だけ。AppState 側に振り分けを書かない。
- セッションの文書の木をその場で書き換えない（写してから書き換える。ADR-0003）。保存基準と構造の検証は読み込んだ木を後から読むので、その場で書き換えると未保存の判定と検証の結果が黙ってずれる。
- ディスクを映すセッションと編集用のセッションを 1 つにまとめない。読み込みは 1 回で、編集用は `fork()` で起こす。
- app-core の `Workspace.apply` / `applyViaSession` はカーネルの適用を呼ぶだけ。適用の規則を app-core に書き足さない。ファイルへ直接書く適用の経路を作らない。
- app-core でスキーマをファイルから読む処理を書き足さない。
- リファクタリングの計画をアプリ側で補強しない。
- 破壊的操作（削除・一括編集・ワークスペース切替・終了）は未保存文書があれば拒否または確認ダイアログを挟む。
- 初期化の計画は `WorkspaceInit` だけが作る。テンプレートの中身を Kotlin の文字列で組み立てない。初期化済みの判定に印を使わない。

## 拡張ポイント

- **テンプレートの追加**: `templates/<id>/` にフォルダを作り `template.yaml` と写すファイルを置く（書き方は templates/README.md）。`WorkspaceTemplatesTest` が自動で拾い、サンプルデータの有無の両方で検証エラー 0 とダッシュボードの解決を確かめる。
- **問いの種類の追加**: 問いは項目の定義なので、入力欄は `ui/shell/InitWizard.kt` の `ParamEditor`（文字・選択肢・はい／いいえ・数・一覧・項目の組の一覧）に足し、点検は `WorkspaceInit.checkAnswers` に足す。

- **ゾーンや台帳の決まりの追加**: `WorkspaceLayout` の述語に足し、消費側（走査・書込権限・スキーマ適用・監視）はそれを読む。
- **セッションの操作の追加**: `WorkspaceOperation` / `YamlOperation` として表し、トランザクションと履歴に載せる。
- **変更セットの形式の拡張**: `ChangeSets` の読み取りと `ChangeSetApplier` に足し、CLI `workspace apply` と app-core の `apply` の両方で同じ結果になることを `ChangeSetApplierTest` で確かめる。

## ファイル配置の変更

`FileArrangementPlanner` は配置対応・文書参照・型付き file 値・定義のパス指定を計画する。`PathRewrite` の glob はフォルダー全体なら接頭辞を移し、部分移動なら元の対象も残す選択を作る。未対応の言及は警告として開示する。
適用は `WorkspaceSession.applyFileArrangement`。`FileArrangementJournal` が一般ファイルを移動し、文書は既存のトランザクションと保存を通す。履歴と失敗時の復元はカーネルが所有する（[ADR-0011](../decisions/0011-file-arrangement-history.md)）。
UI は `AppState.applyFileArrangementFromUi` で準備と結果反映を EDT、カーネルの操作を IO に分ける（準備の判定＝下書きの反映と未保存の拒否と、文書側の追随は `DocumentSession.prepareFileArrangement` / `afterFileArrangement`）。配置変更の Undo/Redo も同じ境界を使い、文書の再生成・キャッシュ更新・画面移動を IO で行わない。
計画・適用時の未保存、内容ハッシュの不一致、移動先の衝突、リンクを拒否する。定義修正は Rewrite の組合せで、AI には依存しない。
一般ファイルの部分移動も実際の移動対象を列挙して glob の追加候補に含める。計画時は読み込んだ原文と現在のストアも照合し、監視通知が届く前の変更を上書きしない。
`FileSystemDocumentStore` は隠し領域を列挙の段階で枝刈りする（`.yde` は例外）。UI の補助走査は拡張子を絞ってから実パスを確認し、参考ソース全件への不要なパス解決を避ける。
