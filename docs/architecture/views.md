# ビュー

業務の状況・一覧・詳細・操作を合成する画面は [ダッシュボード](dashboards.md) を参照。

ビュー（`_views`）はデータを持たない射影。セルは原本の座標（文書ID, YPath）に解決され、編集はその座標の原本の木へルーティングされる。`kind: grid` は行（論理 ID または束縛行）× 列（相対 YPath）の横断的な編集面、`kind: document` は文書単位の表示合成、`kind: chart` は元の表（grid / matrix）の数を図にする部品。
ビュー定義の型はカーネルの型で、読み取りとリントは workspace-core にある。

## 部品

| 部品 | ファイル | 責務 |
|---|---|---|
| `VirtualGridDef` / `VirtualDocViewDef` / `VirtualViewDefinition`（app-core の `ViewDef` / `DocViewDef` は別名） | semantic-core/semantic/VirtualViews.kt | ビュー定義の宣言の型と解決（仮想文書・テキスト表現） |
| `VirtualDocSection`（`fieldsIn`・`grid`）/ `VirtualDocGrid` / `VirtualDocSectionResolved`（`occurrence`・`term`・`origins`・`gridRows`・`reason`） | semantic-core/semantic/VirtualViews.kt | 複合文書ビューの区画の宣言と解決の結果。解決は `DocResolver` が区画から変換のひな型を組んで `SemanticTransform.build` で評価する |
| `FlowViewKind` / `VirtualFlowDef` / `FlowViews` / `FlowResolution` / `FlowViewResult` | app-core の view/flow/FlowViewKind.kt・FlowViews.kt | フロー（`kind: flow`）の読み取りと点検・移動と改名の影響、Constructによる文書の射影、原本対応、表示契約と接続先の診断 |
| `VirtualLensDef` / `VirtualLensRelation` / `LensArrow` / `LensFilter` / `LensFilters` | semantic-core/semantic/LensViews.kt | レンズの記法と関係ごとの矢印の向き（[図の記法](diagram-notations.md)）、箱の絞り込みと評価（ADR-0027） |
| `ExtensionViewDef` / `ExtensionViewResult` / `ViewContext` / `VirtualDocEmbed` | semantic-core/semantic/ExtensionViews.kt | 差し込み口を通る種類（chart・flow）のビューの共通の形（定義・解決の結果・解決に使う中核の表の窓口・文書ビューの区画への埋め込み）。中核はこの窓口だけで扱う |
| `ViewKind` / `ViewSchemaFragments` | workspace-core/workspace/ViewKind.kt・ViewSchemaFragments.kt | ビューの種類の差し込み口（読む・点検・断片・埋め込みのキー）と、メタスキーマへの断片の合成 |
| `ChartViewKind` / `VirtualChartDef` / `ChartKind` / `ChartData` / `ChartSelection` | app-core の view/chart/ChartViewKind.kt・ChartViews.kt・ChartSelection.kt・core/ChartMaterials.kt | チャート（`kind: chart`）の読み取りと点検・宣言と解決（元の表の解決結果を項目 × 系列の数に）・押した形の材料（索引を使う `ChartData.selection` は app.core）。定義の形の断片は資源 `view/chart/schema.yaml` |
| `ViewRenderer` / `ViewRenderers` / `ExtensionViewPane` / `EmbeddedExtensionPane` | ui/view/ViewRenderers.kt | 差し込み口を通る種類の描画の一覧と、解決して描く入口（台帳のビュータブ・文書ビューの区画・ダッシュボードの区画。文書ビューの区画へはフォームの差し込み口 `FormSlots` から） |
| `ChartRenderer` / `ChartCard` | ui/view/ChartViewPane.kt | チャートの描画。図の部品は `ui/view/Charts.kt`（Vico を包む `BarChart` / `LineChart`〔面・積み上げ面も〕・自前の `PieChart` / `HorizontalBarChart`） |
| フロー表示契約 | app-core の資源 `view/flow/flow-model.yaml` | 表示モデルの型・必須項目・形状をStructureValidatorで検査 |
| `FlowReports` | app-core の view/flow/FlowReports.kt | CLI・read_viewへ同じ表示モデルと座標・診断を開示（`FlowViewResult.report`） |
| `GraphLayouts.arrangeFlow` / `FlowSelection` / `FlowDisplayOptions` | ui/common/GraphLayouts.kt・app-core の view/flow/FlowSelection.kt・FlowDisplayOptions.kt | 計測寸法からの決定的配置と文書・版を考慮した選択の再解決・表示の設定 |
| `FlowViewPane` / `FlowRenderer` | ui/view/FlowViewPane.kt | 単独表示・文書埋め込み・Canvas描画と既存の原本フォームへの委譲。`FlowRenderer` は描画の一覧の 1 行 |
| `ViewDefinitions` / `ViewCatalog` | workspace-core/workspace/ViewDefinitions.kt | 読み取り（`parseView`＝definition 参照の列展開を含む）とリント（`lint` / `lintDocument`＝ビュー → スキーマの整合・`staticFieldAt` / `idElements`） |
| `Views` | core/Views.kt | app-core の窓口（views ゾーンのファイルを読んで渡す `load`・行 × セルの解決 `resolve`・文書ビューの解決 `resolveDocument` / `resolveAttachments`・`renderText` / `renderDocText`・`fieldAt`＝`SchemaDef.fieldAt` へ委譲） |
| `ViewRow`（＝`VirtualRow`）/ `ViewCell` | core/Views.kt | 解決の結果（別名） |
| `ViewGridPane` | ui/view/ViewGridPane.kt | ビューグリッド。セル編集は文書キャッシュの木の直接編集、行アクションで詳細文書の作成・新規行 |
| `DocViewSections` / `AttachedBacklinks` | ui/form/FormDocView.kt | 文書ビューの描画（fields セクションは既存フォームへの委譲・backlinks と attachments は読み取り専用の表） |
| `DocumentSession.createViewDetail` / `addViewRowFile` / `viewRowTarget`、`AppState.addViewRow` | session/DocumentSession.kt・desktop/AppState.kt | 詳細文書の作成・新規行（配列モード／ファイルモード）。作った文書を開くのは `AppState` |
| `Exporter`（`source.view`） | skill/Exporter.kt | ビューで見えている表をそのまま帳票へ（グリッドのみ） |

## ビュー機構

- **ビューはデータを持たない**: 独自の永続化を一切持たない。セルは必ず原本上の座標に解決され、編集はその座標の原本の木へルーティングされる。
- **編集経路は既存と同一**: UI のセル編集は文書キャッシュ（`AppState.ensureDoc`）の木を `Slot` で直接変更し `markEdited()` する（dirty・Undo・保存・外部変更検出がそのまま効く）。エージェントは `read_view` で座標を得て既存の `apply_patch` で編集する。ビュー専用の書込経路を作らない。
- **行は索引基準・値は編集中優先**: 行の集合と座標は注入された索引から解決し、セル値の表示は loader 注入で「編集中の木（UI: docCache / エージェント: ステージング）→ ディスク」の順に読む。UI はオーバーレイ索引を渡すため未保存の新規 ID も行に現れる。ヘッドレス経路はディスク索引のまま。
- **`_views` は予約ディレクトリ**: 書込はメタアクティビティのみ、自動実行の監視対象外、ステージされた定義はパース可否が提出ゲートに加わる。
- **セルエディタの型解決**: 列の相対パスから `Views.fieldAt` でフィールド定義を辿る（`resolve` / `effectiveFields` を通す）。直接編集はスカラー系フィールドに限定し、複合値はジャンプで個別フォームへ。
- **バックリンク列は編集不可の派生表示**: `backlinks` 列は索引の被参照を relation・参照元スキーマで絞って解決し、出現の選択や `editable` とは排他（パースで拒否）。参照元要素の ID は「参照位置をパスの接頭辞に含む最も長いパスの出現」。セルが指す座標は参照値の位置＝ジャンプ先。
- **値の式の列**（`value`）は読み取り専用の派生表示（計算セル）で、行の出現の要素を「いまの要素」として値の式を評価する。座標は値の出どころ、来歴は材料、得られなければ値なしで理由を来歴に残す（[transform.md「計算列と決定論的射影」](transform.md)）。読み出す参照か値が書かれていないだけのセル（その読み出しを引数にした `first`・`map`・単項・`extract`・四則演算・集計の式も含む）は、理由の無い空欄にする。式のどこかで誤りが 1 つでも起きていれば、空欄にしない。集合から値へ落とす `all` には、行を 1 つの解と見なした解の一覧と、行の要素を起点に固定した照合（環境の `solveFrom`＝`SemanticQuery.matchesFrom`）を渡す。値が配列ならセルの値は配列の項。
- **クロス集計は列を広げたグリッド**（`kind: matrix`。`VirtualGridDef.matrix`＝`VirtualMatrixDef`）: 列の軸（`VirtualMatrixKey`＝参照先の ID か決まった値）を索引から並べ、列ごとに「行から集めた要素をその列に絞って畳む」値の式を組み立てる（`VirtualViews.lower`。参照先は照合に `edge`＋`node` を足し、値は `where` の `equals`、未分類は `exists: false` と `oneOf` の否定、合計の列は絞らない）。
  評価は値の式の列と同じで、CLI・書き出し・`read_view`・桁区切り・並びは何も知らなくてよい。合計の行はセルの値を `SemanticExpression.aggregate` で畳んで足す。
  ヘッダを描く側は `Views.effective`（同じ索引で `lower`）を使う。セルの集計の宣言は `all` の中身を書かれたまま（raw）持つ。
- **軸を値の式で広げるクロス集計**（`rows.value`＝`VirtualMatrixDef.rowsValue`・`cells.columns.value`＝`VirtualMatrixKey.Expr`）は `lower` では列が決まらない（値を読むには原本が要る）ので、`VirtualViews.resolvePivot` が解決のときに軸を決める: 起点（行が値の軸なら照合の最初の node に合う要素すべて・ID の軸なら rows.idPattern の ID）ごとに cells の照合（`all` の形。path を外して要素そのものを集める）を起点を固定して評価し、集めた要素を行の値（起点で計算）× 列の値（参照先・項目の値・要素で計算した式）で振り分けて `SemanticExpression.aggregate` で畳む。値の軸は順序の種類（`comparatorFor`）で並べる。列ごとの行の鍵（`cells.series`＝`VirtualMatrixKey.Series`）は、集めた要素ごとに列の数だけ鍵を計算し、行＝全列の鍵の値（`comparatorFor`）・セル＝その列の鍵がその行の要素にする（未分類と合計の列は置かない）。累計（`VirtualMatrixDef.cumulative`）は、行の順に要素を合わせてから同じ集計で畳む（新しい集計は足さない。合計の行は `withTotals` が出さない）。
  値の軸の行は `VirtualRow.valueRow`（原本の出現を持たないが合計の行ではない。ダッシュボードの件数に数える）。ヘッダと書き出しの見出しは `VirtualViews.columnsOf(view, rows)`（解決した行の列。ふつうのビューでは lower の列と同じ）から取る。
- **チャート**（`kind: chart`＝`VirtualChartDef`。app-core の組込み）は元の表（grid / matrix）の解決結果を受け取る純粋な変換（`ChartViews.resolve`）: 行＝横軸の項目（クロス集計の合計の行は除く）、系列＝`series` の列か数として読める列すべて〔散布図は `x` の数の列を項目ごとの横軸の値 `xValues` にして系列から除き、名前は `label` の列〕（合計・未分類の列は除く）、値は `SemanticExpression.numberOf`、並びは元の表の行の順か `order`（系列の値の順。項目と全系列と材料を同じ置換で並べ替える）。データも評価器も持たず、描画は画面（`ChartCard`）だけで、CLI `view` / `read_view` は結果の `report` / `text` の数を返す。
  形を押したときの材料は `ChartData.selection`（索引を使うので app.core）: 対応するセルの来歴の入力（集めた要素の値と場所）に、その場所を含む最も内側の ID を索引から添える（表のセルの来歴メニューと同じ材料）。押した位置から項目と系列を決めるのは `ui/view/Charts.kt`（Vico のマーカーの対象を `CartesianMarkerVisibilityListener` で覚え、消費しない押下 `tapWithoutConsuming` で読む。積み上げ棒は高さで系列・円は角度）。一覧の置き方は `VirtualChartDef.drill`（popup / below / right / none）で、`ChartCard` が組む。置き場は台帳のビュータブ（`ViewGridView` が差し込み口を通る種類の ID なら `ExtensionViewPane`）・文書ビューの区画（`VirtualDocSection.embed`）・ダッシュボードの区画（`DashboardSectionResult.embedded`）で、どれも下の「ビューの種類の差し込み口」を通る。
- **要素ごとに列を広げる**（columns の `each`＝`VirtualEachDef`）は、クロス集計と同じ `VirtualViews.lower` で索引の要素ごとの列に広がる。値の式は書かれたまま（raw）を持ち、列ごとに `$bind` の文字をその要素の ID に置き換えて（`substituteColumnRef`）値の式にする。
  置き換え前の式でも `$cat` は決まった ID の文字として読めるので、定義の文書の検証（メタスキーマの式の点検）とリントはそのまま通る（`{same: …}` は「前のステップの束縛」の点検に引っかかるので使わない）。列の集まりの並べ方（`entitiesOf`）はクロス集計と共有。
- **列幅と見出しの印は画面だけ**（`ViewGridPane`・`GridWidths`）: 列幅は見出しと値の文字の幅から決める（表示だけの列・編集できる列は値の型ごとの飾りと最小幅・被参照の列・ID の列）。見出しは編集できる列に鉛筆、被参照の列に ← の印（以前の「（参照）」「（被参照）」の文字の代わり）。状態の列は、行の要素のスキーマに状態を出す検査（`Validator.reportsStatus`）があるときだけ。
- **セルの併記は画面だけ**（`ViewGridPane`）: 編集できない列の enum は `FieldDef.optionFor` のラベル、参照は索引のタイトルを「値（ラベル）」「ID（名前）」で添える。編集できる参照のセルは入力欄の下に名前を出す。セルの値・CLI・書き出し・`read_view` は変えない（`read_view` は元から「ID（タイトル）」を注記する）。
- **行の並びはソートキーの列**（`VirtualViews.sortRows`。宣言は `VirtualGridDef.order`＝`VirtualOrderKey` の列で、マップ 1 つで書いた `order` はソートキー 1 つの列）: ソートキーを上から順に比べ、前のソートキーが同じ行だけを次のソートキーで比べる。ソートキーが無ければ ID 順。
  ソートキーは 2 種類で、`path` を書いたソートキー（`VirtualOrderValue`）は並び基準の出現から読んだ値の順、書かないソートキーは条件に合う出現の（ファイル → 文書の中の場所）の順。値の読み出しは `resolve` の木の読み込みを共有する。
  値の順の種類は `type` の宣言か、読む項目の型（`resolve` に渡す `fieldAt` で取得する）。数値は `SemanticExpression.numberOf`・日付などは `ValueSemantics.orderKey`・決まらなければ文字の順。
  値を読めない行・合う出現が無い行は、そのソートキーでは向きによらず後ろ。すべてのソートキーが同じ行は ID 順（クエリ行ではクエリの順。安定な並べ替えで、元の並びを残す）。
  ソートキーの `of`（`VirtualOrderKey.of`）は、行の照合の束縛名で、そのソートキーが読む要素を、行キーの要素から束縛の要素（`VirtualRow.bindings` の ID の出現）に替える。新しいたどり方は追加しない（親は、クエリが既に束縛している）。
  行の順を決めるのはここだけで、画面・CLI `view`・書き出し・`read_view`・変換の `$view`・レポートは、`resolveDetailed` の結果の順をそのまま使う。
  読み取り（`ViewDefinitions` の `parseOrder`）は、読めないソートキー（`path` も `schemaId`・`fileGlob` も無い・知らないキー・空の配列）と、`of` に書けない名前（照合に無い名前・線や文書のノードの束縛・照合を書かない行の `of`）を定義のエラーにする。
  列を広げる `each.rows` の `order` とクロス集計の行の `order` は同じ読み取りを通る（`of` のエラーの文面は、照合の場所＝`rows.match` か `columns[i].each.rows.match` を示す）。
  `rows` を書かない `each.order` と列の軸の `cells.columns.order` は、並び基準の出現（`{schemaId, fileGlob}`）だけで（`parseOrderSource`）、配列・ほかのキー（`path`・`of`・`type`・`direction` を含む）・空のマップは定義のエラー（黙って無視すると、列が ID 順のままになる）。
- **項目の型を知るのは呼び出し側**: `VirtualViews.resolve` の `fieldAt`（文書とパス → 解決済みの項目）はアプリの `Views.resolve` が `schemaFor` から組み立てて渡す（CLI・エクスポート・エージェント・グリッドの全経路）。値の式の列の順序の種類（`SemanticCheckSide.kind`）と合計の行の畳み方（`VirtualCell.kind`）もこれで決まる。
- **桁区切りと表示の形は見せ方だけ**: 列の `display: grouped` / `format`（`VirtualViewColumn.display` / `format`）か、`path` の列の項目のヒント（`FieldHints.numberDisplay` / `format`）で、グリッドのセルの文字を `ValueFormat.display` に通す（値の式の列は値が数か日付として読めれば整形）。セルの値・`read_view`・CLI `view`・エクスポートは元のまま。編集できる列はエディタに同じヒントを渡す。
- **クエリ行**（`rows: match:`。`rows: idPattern` と排他）: 行＝クエリの束縛行（`limit` を書かなければ上限なし。書けば打ち切り、全行数は `ResolvedRows.total` で一覧・ダッシュボード・CLI に示す）。行キーは `rowKey:`（省略時は先頭の束縛。kind: entity 限定）。列の `of:` で結合先ノードの値をセル化でき、セルは各束縛ノードの原本座標へ解決される。バックリンク列・値の式の列も `of` の束縛 ID を対象にでき、値の式は行の束縛を式の `of` で読める。行の同一性は `ViewRow.key`（束縛値の組）。
  並びは、`order` が無ければクエリの決定的順序で `sortRows` を通さない。`order` があれば、ソートキーごとの要素（行キーか、ソートキーの `of` の束縛）の出現で `sortRows` に通し、`limit` は並べた後で切る（照合は上限なしで回す）。
- **新規行の入口は 2 モード**: `newRow` は配列モード（`file` ＋ `path`: 一覧文書の配列へ要素追加＝未保存編集として積む）とファイルモード（`filePattern`: 詳細文書をスキャフォールドしてディスクへ書込＝索引更新で行が現れる）の排他。スキャフォールドは `detail.filePattern` の「作成」と共通（[schema.md「ひな型」](schema.md)）。`newRow.filePattern` に書ける穴は `{id}` だけ。ビューが宣言するのは「新しい原本がどこで生まれるか」だけ。

## 文書ビュー

- **スキーマ＝データ契約、ビュー＝画面の合成**。表示決定の優先順位は「①文書ビュー（合成）＞ ②スキーマの固有表示ヒント（`role` / `display` / `label`）＞ ③予約語規約」。画面合成のためのオプションをスキーマへ足さない。
- **文書ビューは編集画面のビューのタブ**（フォームのタブはいつでもスキーマ駆動フォーム）。適用は `match`（glob）と `schemaId` の AND で台帳の文書に限る。当たるビューは `Views.LoadResult.docViewsFor`（定義ファイル名順）で、既定は先頭（`docViewFor`）、画面はビューのタブの ▾ で選ぶ。マッチしない文書はビューのタブが押せない形（[ui](ui.md)「UI シェル」）。
- **fields セクションは既存フォームへの委譲**: ルート全体は従来のルート描画、部分表示（`path`）は `Views.fieldAt` ＋ `slotAt` ＋ `FieldRow`。`include` / `exclude` は描画対象の選別で、編集経路・実効フィールド合成は変えない。
- **backlinks セクションは編集不可の派生表示**: グリッドのバックリンク列と同じ解決規則。行＝文書内の ID（`idPattern` で絞る）。`columns` は参照元要素からの相対 YPath の値を表示専用で添える。
- **要素単位アタッチ（`attachments`）**: `at` パターン（YPath ＋ `[*]`）に一致する要素の展開フォーム内に、その要素の ID への被参照表を差し込む。解決結果を `FormCtx.attachments` で運び、`ObjectFields` の末尾で描画する（全描画経路に効く。専用の分岐を作らない）。
- **個票に当てる文書ビュー**: `idPattern`（`VirtualDocViewDef.idPattern`）を書いた文書ビューは、文書ではなく、その形の ID を持つ要素に当たる（`appliesToElement`。`appliesTo` は偽＝ビューのタブには出ない）。
  解決は同じ `resolveDocument` に根の場所 `at` を渡すだけで、区画のパス・受け取る値・被参照の行を、その要素を根として読む（`DocResolver` の `rootNode`）。
  画面は業務詳細（`EntityPage` の `business`）が `AppState.elementViewFor`（定義した側の出現を優先）で引き、`ElementSheet` が `DocViewSections` に `at` を渡して描く。区画の描き方は文書ビューと同じで、個票のための描画は足していない。
  同じ ID に当たる個票が複数あるときの選び方は `Views.elementViewFor` の 1 か所: ビュー ID を渡せばそのビュー（ダッシュボードの区画の `opens`＝`DashboardSection.opens`。業務詳細の場所 `AppState.dashboardEntityView` が持ち、戻るで戻る）、渡さなければ既定の個票（`VirtualDocViewDef.default` が真のもの。`default: false` は名指しでだけ開く）。既定の個票が同じ ID の形で 2 つあるのは定義のエラー（`ViewDefinitions.load`）で、読み込みの順で開くビューが決まることはない。
- **区画の繰り返し（`each`）**: 区画の `each: {path, where}` と `sections`（`VirtualDocEach`）は、根の要素から path に合う要素ごとに、その要素を根にして中の区画を解く。
  個票と同じ「根の場所 `at` を渡す」だけの仕組みで、`resolveDocument` が要素ごとに `DocResolver` を作り直し、結果は区画の `groups`（`VirtualDocEachGroup`＝場所・見出し・ID・中の区画）に入る。
  要素の絞り込みと見出しのプレースホルダの置換は変換の条件とひな型（`SemanticTransform.holds`・`Template.Format`）で、独自の条件やプレースホルダの置換は書かない。
  条件の比べる値に配列・マップが届いた要素（定義のエラー。文書の値しだいで起きる）は、`eachSection` が要素ごとに受けて、その要素を出さず、セクションの `reason` に最初の要素の場所と文面を出す（例外を画面・CLI へ出さない）。画面は `ResolvedSections` が自分を要素の場所で呼び直す。検査（`lintSection`）も、中のセクションをその要素の定義を根にして見る。
  リントは、パスと選別キーを、スキーマの ID を持つ要素のどれかから解決できるかで見る（どの要素に当たるかは定義からは 1 つに決まらない）。
- **区画を出す条件（`when`）**: 区画の `when`（`VirtualDocSection.shownWhen`）は、根の要素（each の中ならその要素）を「いまの場所」にした変換の条件（`SemanticTransform.holds`）で、合わない区画を `resolveDocument` の結果から外す（画面・CLI・テストは外れた区画を見ない）。
  評価できない条件（比べる値に配列・マップが届いた）は、each の where と同じく区画を出して `reason` に文面を出す（`DocResolver.shown`）。画面の種類ごとに区画が違う個票（画面定義書の一覧画面・詳細画面・アクションの画面）に使う。
- **複合文書ビュー（段階 1）**: 区画に `fields.in`（同じ ID の別の出現＝側面。`VirtualDocSection.fieldsIn`）と `grid`（受け取る値つきの表の埋め込み。`VirtualDocGrid`）を足した。解決は `VirtualViews.resolveDocument` の `DocResolver` が、区画から**変換のひな型**を組んで `SemanticTransform.build` で評価する: 側面は束縛 `self`（ルートの ID の出現を選び方で選ぶ）への写し `Template.Copy`、表は `Template.ViewRows`（行は呼び出し側の `gridRows` が受け取る値で解決）。結果は `VirtualDocSectionResolved` の `term`（組み立てた項）と `origins`（出どころ）で、側面の区画は出どころが原本 1 か所の部分木なので `occurrence`（出現の座標）をそのまま編集面にする。表の行は派生（出どころ無し）。解決できなければ `reason`。
  表の区画の `columns`（`VirtualDocGrid.columns`）は見せる列の見出しで、`VirtualViews.selectColumns` が定義に当ててから解く（解決の呼び出し側は `gridDef` で定義を引き、`gridRows` で列を選んだ定義を受け取る値で解く）。クロス集計と要素ごとに広げる列は選べない（読み込み時の点検）。
  画面（`DocViewSections`）は側面の区画を `OccurrenceSection`（出現の文書を `ensureDoc` で取り込み、エンティティページの側面カードと同じ `FormCtx`＋`Slot` の経路で編集）、表の区画を `GridSection`（`FormSlots.embeddedGrid`＝台帳のビュータブと同じ `ResolvedViewGrid`。遅延描画の表に行数で高さを与える）で描く。表の定義は呼び出し側が `catalog`（`Views.LoadResult`）で渡し、CLI `view`・`read_view`・画面が同じ `resolveDocument` を使う。骨子（`documentViewOutline`）では側面・表の区画は「関連情報」の 1 項目（`isLocalFields` が偽）。
  段階 2 以降（線を辿った要素の区画・場所から要素へ・射影ビュー・出どころで編集）は [ROADMAP「複合文書ビューと射影ビュー」](../ROADMAP.md)。区画の種類を足すときは、変換のひな型に写せる形で足し、`DocResolver` に評価を書かない。
- **人間と AI が同じ面を見る**: `read_view`（`file` 引数）・CLI `view <id> [file]` が同じ解決（`resolveDocument` / `resolveAttachments` / `renderDocText`）を返す。エクスポートはグリッドのみ。

## フローの解決

`kind: flow`は文書の項目を、ノード・辺・任意のレーンへ射影する。差し込み口を通る組込みの種類で、文書に縛られる（`perDocument`。解決に対象の文書が要る）。GUI・CLI・read_viewは同じ解決（`Views.resolveExtension` に文書を渡す）を使う。
`match`と`schemaId`をANDで適用し、`projection`は既存のTransformDefを読む。projection自身のfromと外部paramsは認めない。
通常の入力は対象文書。任意の`sources`はfromを持つ変換の並びで、同じ索引・未保存優先loaderを使う`ViewContext.transform`へ委譲する。
結果の配列をsourceのIDに、対象文書をdocumentに置いてprojectionへ渡す。source間の依存・外部params・名前の重複は認めない。

- 値の導出はSemanticTransformに委譲し、FlowResolutionに表示モデル・TransformOrigin・診断を分けて返す。
- sourcesの来歴は合成入力の場所へ移し、DiagramInputPlaceからprojectionへ伝える。TransformResultのクエリ結果から打切り・未解決経路を診断し、失敗した入力はエラーにする。
- 型・必須・列挙値は組込みの構造スキーマで検査し、重複key・図内の接続・レーン対応は意味側で解決する。
- 不完全な配列要素も出力位置で保持し、未知の形状はboxへ代替する。診断の位置は値の来歴、detailの来歴、定義の順で補う。
- 図内に接続先がなくても、単なる文字列からワークスペース内の不存在を断定しない。
  来歴が指す文書のref型と索引が裏付ける場合だけ、既存の参照解決で「表示対象外」と「未解決」を区別する。
- detailの編集適格性は、配列eachの通常マップ直下のcopy（パス`.`、of・inなし）と、そのeach同士のconcatに限定する。
  出力番号・原本位置・来歴を照合し、合成入力では写した場所に単一の原本があることも確認する。条件付き・規則経由・複数原本の組立ては編集不可とする。
- editableは射影上の適格性を表し、利用者の権限や閲覧専用状態を解除するものではない。
- 解決は原本を書き換えず、図の派生データを保存しない。相対DocumentIdと、同じスナップショットの索引・原本loader・スキーマを渡す。

## フローの画面と配置

- GraphLayouts.arrangeFlowは計測寸法を受け取り、FlowGeometryの矩形と折れ線を返す。ELKの階層配置で閉路・自己ループ・条件ラベルをまとめて配置する。
- 箱の置き方は線をまっすぐにする方式（NETWORK_SIMPLEX）で、多くの線を持つ箱は相手の並びの中ほどに来る。ELKが経路を返さない線は、箱を避けた直交線で引く。
- 自動配置の調整（`FlowLayoutOption`）は、間隔・ラベルの席（取らないときは配置の後で線の近くへ置く）・長い図の折り返しを変える。折り返しは、流れの向きに長く画面に収まらない図にだけ当てる。
- ラベルの席は計測した寸法のラベルとしてELKへ渡す。ELKは文字が空のラベルを無視して席を取らないため、記法が描くラベル（`edge.label` が無い辺）にも空でない文字を渡す。
  深さ優先の閉路処理で入力順の流れを保ち、循環する工程も複数段に置く。グループ表示は所属ノードを枠で包み、レーンなし表示は全体を一括配置する。
  辺の端はノードかレーン（枠）で、レーンから出る辺は枠の縁から引く（業務の流れの群から出る工程。保存した位置からの配置では、枠の中のノードを障害物にしない）。
  接続不明の辺もラベル領域を残し、菱形への接続は輪郭まで延ばす。乱数種を固定し、選択は配置の入力に含めない。
- スイムレーン表示はFlowSwimlanesで、ELKの段を保ちつつ定義順の帯へ配置する。下向きでは縦帯、右向きでは横帯とし、全レーンの開始・終了位置を揃える。
  空レーンも残し、未割当ノードは帯の外へ置く。条件ラベルは段間に、長い辺・戻り線は工程を避けてレーン境界に配置する。
- FlowDisplayOptionsはAppStateがビューID・文書IDごとに保持する。レイアウトと方向の変更は再配置と全体表示を行い、選択や原本を変更しない。
  台帳と文書埋め込みで共有し、画面の往復でも維持する。ワークスペース切替時に解除し、ファイルへの保存やUndo履歴には含めない。
- FlowViewPaneは台帳のフロータブと文書内埋め込みで共用。配置計算はUIスレッド外で行い、初期表示と表示条件変更時は全体を画面に収める。
  `FlowCanvas` はダッシュボードの業務の流れの図にも使う。台帳のフロータブ（`DashboardFlowEditor`）が位置を書き、ダッシュボードと業務詳細は `editable = false` で同じ記録を読むだけ（[dashboards.md「業務の流れ」](dashboards.md)）。
  Canvasのパン・ズームと「全体」操作は画面内の状態であり、原本へ保存しない。
- Constructによる表示モデルと来歴は変更せず、配置だけをUI層で処理する。新しい評価語彙・原本書込経路は増やさない。
- 全ノードの現在位置と固定、レーンの原点を記録する。通常は既存位置を保持し、「再配置」で未固定を並べ直す。原本・ビュー定義・文書履歴から分離する（[図の手動位置](diagram-positions.md)）。
- 原本と定義の読取は同じ未保存優先loader、索引はoverlayIndexを使う。再解決はdoc.version・indexVersion・editVersionを購読する。
- detailは編集用の木ではない。適格な単一原本座標をensureDoc・slotAt・FormCtx・FieldRowへ渡し、通常のUndo・保存・閲覧専用を適用する。
- 選択はビューID・文書ID・種別・keyで現在のモデルへ再解決する。keyなしの辺だけ出力座標と原本・定義の版を使い、どちらかの変更で解除する。
  OpenDocumentの生成番号も版に含め、文書が再生成されても誤復元しない。NavLocationは図の対象文書と選択を保持する。
- sections[].flow.viewは一意なflowビューを参照する（文書ビューの区画への埋め込み `VirtualDocEmbed`）。静的リントは存在・種別を確認し、globの包含は判定しない。
  適用条件は現在の文書に対する通常のフロー解決で診断する。CLI・read_viewも同じ文書を渡す（`Views.embeddedReport`）。

## definition 参照とリント

- **named definition がビューの一級語彙**: ビューからスキーマ構造を指す単位は named definition（`module#name`。非修飾名は `schemaId` から補完）。グリッド列の `definition:` は定義のセル型フィールド（`Display.tableColumns` と同じ規則。ID 型は除外）を列へ展開し、ラベル・パスをスキーマから導出する。展開はパース時で、展開後は通常の列と同一。
- **リントは load 時の助言**: `Views.load(workspace, schemas)` はビュー → スキーマの参照（schemaId・パス・definition・`newRow.filePattern` の作成先とスキーマの有無・`detail` 認定条件）の整合を検査し、指摘を errors として返す。ビューは無効化しない。
- パスの検査は「スキーマの ID 要素のいずれかから静的に解決できるか」（`staticFieldAt`）。ID 要素が見つからないスキーマは判定しない（誤検知で作者を煩わせないことを優先）。`fileGlob` だけで出現を選ぶ列も、glob の代表パスにマッチするスキーマで検査する。
- **definition の存在はパースで拒否**: 未知の definition への参照はパースエラーで、提出ゲートでも拒否される。本番経路はすべて schemas を渡す。
- 指摘はグリッドのバナー・`read_view`・CLI `view` に出る。`_views` の定義文書を開いている間は検証パネルにも出て、編集中の木で判定するため未保存でも追随する（`lintDocument`）。
- **読み込めない定義は、文書の指摘にもなる**: パースで拒否された定義（`ViewCatalog.failures`＝文書・書かれた ID・原因）は読み込まれないので、CLI `view <ws> <id>` は「見つかりません」ではなく原因を答え、
  アプリの検証（`Workspace.validateDetailed`。CLI `validate`）は、views ゾーンの文書に `ViewDefinitions.loadIssue` の指摘（「ビューの定義を読み込めません: …」。場所は文面の先頭の場所を `writtenPathIn` で文書の中の場所にしたもの。文面の先頭が場所でなく種類の引用＝`kind: chart では使えないキーです: …` なら、`kind` を指さず、ルート）を追加する。
  追加の決まりは生成の定義の読み込みエラーと同じ（`WorkspaceCheckRunner.withDefinitionIssues`＝エラーの指摘がある文書には重ねない）。リントの指摘は追加しない（ビューを無効にしないため）。
  カーネルの検証（`WorkspaceCheckRunner.validateAll`。CLI `workspace validate`・`ChangeSetValidation`・`Generators.validate`）には、まだ追加していない（台帳に登録済み）。
  拡張の種類（`ViewKind`）は入口が登録するが、`WorkspaceSession.viewKinds` が持っている（`Generators.plan`・`RefactoringImpact` は、それで `ViewDefinitions.load` を呼ぶ）ので、`validateAll` に渡せばカーネルで配れる。
  追加していない間は、追加の組み立て（views ゾーンの文書に追加する・エラーの指摘がある文書には重ねない）が `Workspace` にあり、読み込めないビュー定義を書く変更セットは、カーネルの検証ではエラーにならない（エージェントの経路は `Staging` の定義ゲートが止める）。

## ビュー定義の読み取り

- 定義文書の座標（`source`）はワークスペース相対の文書ID。読み取り（`parseView`＝グリッド・文書ビュー・definition 参照の列展開）とリントは workspace-core（作り先に合うスキーマを選ぶ `WorkspaceSchema.matches` を使うため）。
- `filePattern` と列の `value` は値の式（[schema.md「値の式」](schema.md)）で、共通の読み取り `ExpressionFields` を通る（`viewSchemaTree`）。`value` は `path` / `backlinks` / `definition` / `editable` と排他。古い `computed` は定義エラー（同じ意味の `value` を案内）。
- 値の式の列のリントは、式が読む項目（穴・読み出し・集計のパス）が出現のスキーマの ID 要素から解決できるか、`via` が参照型の項目か、`in` のスキーマがあるか、相手から読む `path` が相手のスキーマから解決できるか、集計の順序の種類と項目の型（date）が食い違っていないかを見る。
- `[*]` を含むパス（アタッチ先・集計のパス）の読み取りは `PathPattern`。`-1` への置き換えを機能側に書かない。
- リファクタリングのビュー定義の追随（フィールド改名）と言及の警告は、カーネルの `RefactoringImpact` が作り `planRefactoring` が計画に含める（[workspace.md「リファクタリングの影響」](workspace.md)）。
- `flow.view`は組込みスキーマのref型で、ビューIDの改名は既存の意味的リファクタリングを使う（ビュー定義の ID は文書ルートなので、削除は拒否され、残る参照が理由に添えられる）。
- projectionの相対パス・規則・固定値は自動改名せず、`RefactoringImpact`がキーと値の言及を場所付きで計画へ開示する。
- 原本文書の移動でflowのmatchから外れる場合も計画で警告する（差し込み口の `moveWarnings`）。projectionの言及の場所も種類が返す（`mentionSites`）。
- レンズの定義（`kind: lens`）は記法と矢印の見え方と、箱の絞り込み（`filters`）の既定を持つ（ADR-0027）。
  絞り込みを入れる・外すことと、型・関係のチェック・起点・畳みは画面の操作（`ScreenMemory`）で、定義が操作を封じない。
  絞り込みの条件は変換の `$when` と同じ評価器（`SemanticTransform.holds`）で、記法と同じ箱の材料（`DiagramInputs`）の上で評価する（`LensFilters.hidden`）。
  描画の途中で箱ごとに評価し、エラーを出す場所が無いので、条件の比べる値に配列・マップが届いた箱は例外にせず、決められない箱として扱う（`ConditionOperands.LENIENT`。[transform.md](transform.md)「変換」の条件の比べる値）。
  結果は隠す ID（と、つながりで残した ID の数）だけで、選択は `LensGraphs.select` の 1 か所。
  「つながりで残す」（`keepIfLinked`）が見る線は `LensGraphs.links`（レンズのグラフの参照と保有を ID どうし両方向に）で、画面の関係のチェックに依らない。
  `via` の線を `depth` 段（既定 1）まで幅優先で辿り、途中の箱は問わない。
  相手は値で判定し、見えているかでは決めない（入れる順で結果が変わらない）。
  読み取りは `parseView` の 1 経路、リントは関係レジストリがあるときだけ関係名の宣言を見る。関係の改名は言及を警告で開示する（`viewMentionWarnings`）。消費はレンズだけ（[graph-query.md](graph-query.md)「スキーマレンズ（型の段）」）。
- スキーマと関係レジストリに見え方を足さない。レンズの見え方の要望（矢印の向き・色・既定の配置）は `kind: lens` の語彙で受ける。

## ビューの種類の差し込み口

- 中核の種類は grid・document・matrix・lens・dashboard で、`ViewDefinitions.parseView` が直接読む。差し込み口を通る種類（chart・flow）は app-core の組込み（`app.view.chart`・`app.view.flow`。カーネルだけを使う）で、差し込み口 `ViewKind`（workspace-core）を実装する（ADR-0014・ADR-0015）。
- 登録簿（app-core の `ExtensionRegistry`）が組込みの種類を最初から持ち、入口は別モジュールの種類を足せる（今は無い）。読む側は `Extensions.viewKinds` から受け取る。カーネルは大域の登録簿を持たず、`ViewDefinitions.load` / `parseView` / `lintDocument`・`BuiltinSchemaResources.kernelSchemas`・`WorkspaceSession`（改名の影響が読む）が引数 `kinds` で受け取る。
- 読むときは、kind が中核でなければ登録した種類の `parse` に渡す。登録していない種類は使える種類を並べた誤りになる。定義一式を見た点検（チャートの元の表の有無など）は種類の `lint`、定義 1 件とスキーマで分かる点検（フローの適用先のスキーマ）は `lintDefinition` で、文の前にファイル名を付けるのは `ViewDefinitions.load`。
- リファクタリングでは、文書の移動で対象から外れる警告を `moveWarnings`、改名で自動に書き換えない言及の場所を `mentionSites`（探すのは `DefinitionMentions`）で種類が返し、`RefactoringImpact` が文に組む。
- 中核は差し込み口を通る種類の中身を知らない。一覧・CLI・read_view は `ExtensionViewDef.listing` / `listingText`、解決は `resolve(ViewContext)`（元の表・対象の文書・項目・参照は呼ぶ側が同じ索引・原本・受け取る値で答える）、結果は `ExtensionViewResult` の件数・`report`・`text` で扱う。
- 文書に縛られる種類（`perDocument`。フロー）は `appliesTo` で当たる文書を選び、CLI `view <id> <file>`・read_view の `file` で対象を受け取る。台帳のビュータブの一覧には並べない。
- 文書ビューの区画には `<sectionKey>: {view: ID}` で埋め込み（`VirtualDocEmbed`）、ダッシュボードの区画には `inDashboard` の種類を置ける。`view` を書かない区画は種類の `parseSection` が読む「その場の定義」（`VirtualDocEmbed.inline`）で、開いた文書（`ViewContext.document`）から解決する。読む・解決・描く・点検はどれも `Views.embeddedDef` でその場の定義か ID の定義を選び、中身は知らない。チャートのその場の定義（`rows`）は、開いた文書の配列の要素を行にした ID の無い表（`ChartViews.resolveDocument`。セルは原本の場所を持つ）を元にし、元の表の解決と同じ規則で数にする。
- 定義の形はメタスキーマの断片（種類の資源 `view/<名前>/schema.yaml`）で、`ViewSchemaFragments` が `builtin-view` に合成する。足せるのは kind の選択肢・ルートの項目・文書ビューの区画の項目だけで、名前がぶつかれば誤り。複数の種類が使う項目（`order`）は中核に残す。`viewSchemaTree`（値の式の印を読む木）は中核の項目だけ。
- 描画は desktop の `ViewRenderers`（ui/view/ViewRenderers.kt）の一覧で、種類の ID から引く。文書ビューの区画は `ViewRenderer.Section`（既定はその文書で解決して描く。フローは原本の文書を編集に使うので自分で描く）。描画が読む型（`VirtualChartDef`・`ChartData`・`VirtualFlowDef`・`FlowModel` など）は app-core の `app.view` が公開する。

## 規律

- **補正は読み取りの入力に重ねる**: `SemanticCorrections.project` が当たり先の参照と `set` を `TermChanges` へ下ろす。原本を変えない木と、その木の参照・索引を作り、`VirtualViews.resolveDetailed` の path 列・値の式・照合で共有する。補正したセルは読み取り専用で、元の値と補正の座標を来歴に残す。後段の生成も同じビューを読み、別の重ね方を作らない。ID の集合と場所は変えられない。
- **照合で選ぶ列**: `columns.each.rows` は通常のクエリ行として下ろし、同じ入力と補正後の木で解決する。選んだ要素の ID を列の式に差し込み、解決した行から `columnsOf` で見出しを取る。

- ビュー専用の書込経路を作らない。UI は docCache の木の直接編集、エージェントは `read_view` → `apply_patch`。
- 画面のビュー定義は `AppState.viewCatalog` から受け取る。部品ごとに `Views.load` を呼ばない。`viewCatalog` は同じ版（ワークスペース・スキーマ・索引の版・編集の版）の間は 1 回だけ読んで共有する。部品は `remember` の鍵に `state.indexVersion`（未保存の定義も見るなら `state.editVersion` も）を入れて購読する。
- ビュー定義の型はカーネルの型（`semantic/VirtualViews.kt`）で、app-core の型はその別名。app-core にビュー定義の型や読み取りを書き足さない。
- 定義項目の追加は、宣言の型・`ViewDefinitions.parseView`・メタスキーマ `builtin-view`（`builtin-schemas/view.yaml`）を対で更新する。差し込み口を通る種類なら、その種類の型・`ViewKind.parse`・断片を対で更新する。
- 中核（カーネル・app-core の読み出し・画面の共通部）に種類ごとの分岐（`is VirtualChartDef` や kind の文字での分岐）を書かない。差し込み口を通る種類は `ExtensionViewDef` / `ExtensionViewResult` の窓口と `ViewRenderers` で扱う。
- 画面合成のためのオプションをスキーマ（`FieldDef`）へ足さない。合成の要望はビュー側の語彙で受ける。
- リファクタリングの計画をアプリ側で補強しない（入口によって計画が食い違う）。
- チャートに集計を書かない（集計は元の表の仕事。チャートは見せ方だけ。文書の配列が元のときも、要素の値をそのまま描く）。図の部品（Vico）の型は `ui/view/Charts.kt` の外へ出さない。
- 受け取る値（`params`）は解決のときに差し込む（`VirtualViews.bindParams`＝クエリ行の原文 `rowsRaw` とクロス集計の `cells.all` の `$名前`）。値の無い名前の条件は `ActionRequire.prune` で外す（空＝絞らない）。定義の読み取りで `$名前` が `params` に無ければ誤り。
- 列がデータから決まるビュー（軸を値の式で広げたクロス集計）のヘッダは `view.columns` でなく `columnsOf(view, rows)` から取る。

## 拡張ポイント

- **ビュー定義の項目追加**: 宣言の型・`parseView`・`builtin-view` を対で更新する。
- **ビューの種類の追加**: app-core に `app.view.<名前>` を作り（例は `app.view.chart`）、`ViewKind` の実装・定義の型（`ExtensionViewDef`）・解決の結果（`ExtensionViewResult`）・断片 `view/<名前>/schema.yaml` を置く。登録簿の組込みの一覧（`ExtensionRegistry.BUILTIN_VIEWS`）に 1 行足し、desktop の `ViewRenderers` に描画を 1 行足す。別モジュールに出すのは、中核に入れたくない大きな依存を持つときだけ（ADR-0015）。中核の種類の読み取りには手を入れない。
- **図の種類の追加**: `app.view.chart` の `ChartKind` に種類を足し、`ChartCard` の分岐と `ui/view/Charts.kt` の部品を足す（宣言・解決・CLI は変わらない。横軸の項目 × 系列の数という形に収まる図だけ。散布図は項目ごとの横軸の値 `xValues` を添える）。積み上げ面のように積んだ値で描く図は、積むのを部品の中で行い、解決の数は元の値のまま。横棒のように Vico に無い図は自前で描く（円と同じ）。
- **横断ビューの追加**: データソースとして `AppState.workspaceRecords()` と `IdIndex` を使い、`ui/shell/Shell.kt` の `LedgerSpace` に足す。1 行要約は `Display` を使う。
- **セルの型の追加**: `Views.fieldAt` の解決と `ViewGridPane` のセルエディタに足し、書込は `Slot` ＋ `markEdited()` のまま。
