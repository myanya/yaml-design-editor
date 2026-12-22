# samples/todos-sysdev で守ること

- `.yde/schemas/business/` と `.yde/views/business/` は samples/todos のコピーです。ここを直さず、samples/todos を直してから丸ごとコピーします（オーナーの指示があったとき）。
- `design/basic/`（基本設計）・`design/detail/`（詳細設計）・`design/program/`（プログラム設計）の `inputs/` は手書き入力、`composed/`（検証結果）・`final/`（確定項目）は生成物です（導出記録の `derived/` は、無くなりました）。生成物は手で直さず、入力か生成定義を直し、`generate samples/todos-sysdev --apply` で作り直します。生成物が最新かは `TodosSysdevTest` がチェックします。
  - 検証結果（`composed/`）の名前は、段ごとに同じです（ステップ 6-4）。`input-check.yaml` は入力バリデーションの結果、`review.yaml` は段の全体の検査の結果です
    （基本設計は `basic-document-input-gate`・`basic-final`、詳細設計は `detail-document-input-gate`・`system-final`。プログラム設計は `input-check.yaml`・`form-check.yaml`・`process-contract.yaml`）。
    `composed/` の下にフォルダ（`documents/`・`appearance/` など）を作りません。入力バリデーションは、段ごとに 1 本です。入力のファイルを増やすときは、その段の入力バリデーションに追加します（定義と検証結果のファイルを増やさない）。
- 設計項目一覧は独自の ID（ENT・FLD・TYP など）を持ち、業務モデルを導出元として参照します。確定項目への移行は ADR-0039 に従います。導出記録の中の識別子を、確定項目と同じ ID の出現として登録しません。ほかの設計書も ID 付きレコードで、作る元のレコードを ID で参照します（`source`・`sources`）（`designId` を持つドキュメント形式の設計書は、残っていません）。
- 基本設計の型・区分・エンティティは、変換定義 `basic-types`・`basic-classes`・`basic-entities` の各 1 本が、業務モデル（`$of: model`）と人が書く入力（ビュー）から直接作ります（ADR-0042）。中間ファイルを読みません。`stage` を再適用しません。
  - 3 本が共有する規則（値の組み立て `value`・`field`、宣言の対応付け `target-field`、確定と根拠 `complete`）は、規則ライブラリ `basic-values`（`.yde/transforms/design/basic/lib-basic-values.yaml`）にあります。直すときは、ライブラリの 1 か所を直します。
  - 入力エラーの検査は、各定義の `checks`（`build` の前に評価する検査）に書きます。文面を指定して止めるときは `$fail` を使い、文面は `$fail` の中で `$format` で組み立てます（[生成のマニュアル](../../docs/manual/generate.md)「入力エラーで生成を止める」）。
    規則へ「評価させるためだけ」の引数を渡す書き方と、必ず失敗する `$validate` で止める書き方（以前の規則 `reject`）に戻しません。規則ライブラリには `checks` を書けないので、検査の規則を呼ぶ `checks` は、取り込む定義に書きます。
  - `basic-final` は、確定の後の検証だけです（3 本に依存する。3 本は `basic-final` を読まない）。3 種のレコードを、スキーマと ID 参照で検証し、検証したファイルの一覧を `design/basic/composed/review.yaml` に保存します。ここにレコードの確定や、入力エラーの検査を戻しません（部分生成では `basic-final` が実行されないため）。
  - エンティティのレコードは、操作・画面と同じく 1 件 1 ファイルです（`design/basic/final/entities/<業務モデルのエンティティ型の ID>.yaml`。文書の根がレコード `ENT-`。ステップ 5-4）。
    `basic-entities` は `each: entities` で、全エンティティのレコードを組み立ててから、その要素のレコードを取り出します（方式の適用と根拠が、ほかのエンティティを読むため）。検査（`checks`）は、`each` の展開の前に 1 回だけ評価されます。
    - ファイルに分けると配列の順が無いので、エンティティの並び順は、レコードの `seq`（業務モデルでの並び順。`'01'` から）で持ちます。エンティティ（`ENT-`）を行にするビューは、`order: { path: seq }` で並べます
      （`order: { schemaId: basic-entity-list }` だと、ファイルのパスの文字の順になり、`todo-task` が `todo` より先になります）。全エンティティを 1 ファイルにまとめる形に戻しません。
    - エンティティの中の要素（`FLD-`・`OPS-`）を行にするビューは、行を照合（`rows.match`。エンティティを `e` に束縛する）で書き、`order: [{ of: e, path: seq }, { schemaId: basic-entity-list }]` で並べます
      （親のエンティティの `seq` の順 → 文書の中の順。列を広げる `each.rows` の `order` も同じ形）。`order: { schemaId: basic-entity-list }` だけにすると、エンティティで絞らないときのエンティティの間の順が、ファイルの名前の順になります。
      ビュー `basic-model-fields` は、ID で 1 件を取得するときに使います（行の順は、エンティティの `seq` の順 → 文書の中の順）。
    - 操作（`ACT-`）も 1 件 1 ファイルです。操作の中の要素（入力 `PRM-`・効果 `EFF-`）を行にするビューは、操作を `a` に束縛して、`order: [{ of: a, path: seq }, { schemaId: basic-operation }]` で並べます。
    - 確定値の検証（`basic-final`・`system-final`）は、検証する文書の場所を、レコードの `source` から組み立てます（`$entries`）。ファイル名の規則を変えるときは、`basic-entities` の `output` と一緒に直します。
  - 古い多段のパイプライン（`basic-derived`・`basic-targets`・`basic-descriptions`・`basic-type-*`・`basic-field-*`・候補 2 本の変換定義 10 本）と、中間ファイル（`design/basic/derived/` と、`composed/` の検証結果 2 本以外）、そのスキーマとビューは、削除しました（ステップ 5-3）。
    業務モデルをコピーしたファイル、宣言の対応付けのファイル、候補のファイルを、作り直しません（`design/basic/composed/` に置くのは、検証結果だけです）。
- 基本設計で人が書く入力は 2 ファイルです。全体の方針指定は `design/basic/inputs/policies.yaml`（区分の定義 `additions`＝`ADD-`、方式の指定 `specifications`＝`SPC-`）、
  個別のオーバーライドは `design/basic/inputs/decisions.yaml`（1 つの一覧 `decisions`＝`BDEC-`。エンティティ・項目・区分・操作・操作の入力・画面とその部品・メッセージを、対象の ID で書く。区分の割当も、対象 `ENT-…`・`set: {entityClass: CLS-…}` でここに書く）。
  入力のファイルを増やしません（種類ごとのファイルに戻さない）。個別のオーバーライドの ID は `BDEC-` だけです（`COR-` は無くしました）。生成中の対象は文字、確定項目だけが通常の設計 ID と参照です。
  - 各変換定義は、`decisions` の一覧（ビュー `basic-decisions-input`）から、対象の接頭辞で、自分の扱う種類だけを読みます。対象の種類を増やすときは、対象の形（スキーマ `basic-design-contract` の「オーバーライドの対象」）、
    受け付ける属性（スキーマ `basic-input-gate`）、適用する定義の `$compose`（対象が無いと止まる）の 3 つを一緒に直します。どの定義も読まない種類を、対象の形に追加しません（黙って読まれなくなります）。
  - どちらのファイルも、先頭の `inputId`（`INPUT-basic-policies`・`INPUT-basic-decisions`）で、ファイル全体を読んで検証します（ID を読めない要素も、ここで止まる）。`inputId` が違うファイルは、入力バリデーションの検査が止めます。この検査を外しません。
  - 入力のフォルダ（`design/basic/inputs/`・`design/detail/inputs/`・`design/program/inputs/`）には、受け皿のスキーマ（`basic-unread-inputs`・`detail-unread-inputs`・`program-unread-inputs`）があります。どの入力のスキーマにも一致しない YAML は、ここに一致して、`./yde validate` と生成（入力バリデーションの検査）が止めます。
    入力のファイルを増やすときは、そのファイルのスキーマを、受け皿より前に並ぶ名前（スキーマのファイルの場所の順）で書きます（書かないと、受け皿が止めます）。受け皿を外しません（古い場所のファイルや、名前を書き間違えたファイルが、何も言われずに読まれなくなります）。
- 業務の事実の誤りや食い違いは、オーバーライドではなく業務モデルを直します（ADR-0042）。TODO の ID の説明は、オーナーが選んだ代表の文に業務モデルの側でそろえ、オーバーライドを無くしました。基本設計の個別のオーバーライドは、いま、区分の割当の 4 件だけです。
- 基本設計の入力エラーは、入力バリデーション（`basic-document-input-gate`。ファイル全体のスキーマ検証と、受け付ける範囲の検査＝スキーマ `basic-input-gate`）と、レコードを作る定義の検査（`checks`。`$fail`・`$compose`）が止めます。
  対応範囲を変えるときは、スキーマ `basic-input-gate` の条件と、適用する規則（`basic-values` の `value`・`complete`）と、レコードを作る定義の検査を一緒に直し、`docs/entity-generation-contract.md` を更新してください。
  - 項目（`FLD-`）の値の制約のオーバーライドは、`basic-entities` の検査が検証します。業務モデルより緩い値（文字数と数の範囲）、基底の種類に合わない属性（例 date の項目に `maxLength`）、適用後に最小が最大を超える範囲、正規表現として読めない `pattern`、書式として読めない `format`、
    配列の要素の形に合わない `unique`（例 要素が参照の配列にキーの一覧、要素が object の配列に `true`、要素の項目に無いキー）、基底の種類と選択肢に合わない `default`、
    値の形が合わない `default`（値が 1 つの基底の種類の項目への配列とマップ、`null`、選択肢・日付・時刻・数・真偽値の項目への空文字、種類の違う値）、
    値の種類が合わない属性（数でない `maxLength`、文字でない `pattern`、真偽値でない `required` など。規則ライブラリ `basic-attributes`。操作と入力へのオーバーライドは `basic-operations` が同じ規則で検査します）、
    適用後の値の制約に合わない初期値（業務モデルの初期値が、狭めた制約に合わなくなる場合も）で、生成が止まります。
    `default` 以外は、削除した古い多段のパイプラインでは、業務スキーマを解決し直すとき（`$schemaModel`）に止まっていた入力です。いま止めているのは、この検査だけです。検査を外すと、不正な制約がレコードとテーブルに入ります。
    項目の定義として読めるか（`pattern`・`format`・`unique` の要素の形・`default` の値）は、本体と同じ検査（`$fieldIssues`）に渡し、返った文面に、オーバーライドの ID・対象・属性を前に付けて `$fail` で止めます（規則 `definition-violations`）。
    検査のために、項目 1 つのスキーマと文書を組み立てて `$validate` に渡す書き方に戻しません。`$fieldIssues` が指摘しない値（スカラーの項目に書いた配列・マップ、`null`・空文字）は、条件の `is` で先に止めます（規則 `unique-violations`・`default-violations`）。
  - `unique` の値は、`true`・`false` のほかに、キーの一覧（配列）があります。変換の条件の `equals`・`notEquals`・`oneOf` は、スカラーの値でだけ成り立ちます（配列とマップでは、否定の条件も成り立ちません）。
    配列かもしれない値を条件で分けるときは、`unique[0]` のように要素があるかを `exists` で判定します（`notEquals: false` だけで書くと、キーの一覧が適用されず、業務モデルの `unique` まで外れます）。
    条件の `equals`・`notEquals`・`oneOf` は、値を文字にして比べるので、真偽値の `true` と文字の `'true'`、`null` と空文字も区別しません。値の種類で分けるときは、条件の `is`（`string`・`number`・`boolean`・`null`・`array`・`map`）を使います
    （例 引用符を付けた `'true'`＝`[{path: ., is: string}, {path: ., oneOf: ['true', 'false']}]`、空文字＝`[{path: ., is: string}, {path: ., empty: true}]`）。
    値の種類を、`$each`・`$eachEntry` が結果を返すかや、`$group` のキーで判定する書き方（以前の規則 `value-shape`・`unique-form`）に戻しません。
  - 配列の要素が再帰する型（同じ型に戻る箇所）のとき、業務モデルは、要素を `recursiveType` で打ち切り、その型の項目を要素に持たせません。要素の項目を読む検査（`unique` のキー）は、業務モデルの名前付きの型（`types`）から読みます
    （要素の `fields` だけを読むと、正しいキーの一覧を誤って止めます）。
  - 設計項目の ID は、業務モデルの名前から機械的に作るので、違う名前から同じ ID ができることがあります（例 型 `alpha#beta.item` と `alpha.beta#item`）。`basic-types` と `basic-entities` の検査（規則ライブラリの `record-ids`・`duplicate-ids`）が、ID と重なった場所を示して止めます。
    `basic-final` は、ビューの行（ID ごとに 1 行）から文書を組み立て直すので、同じ ID のレコードが 2 件あっても検出しません。この検査を外しません。
  - 方式の指定は、入力バリデーションが、対象の種類（`optimistic-lock` は区分）と、必須の設定（`optimistic-lock` の `settings.key`・`settings.label`）、未対応の設定を検査します。対応している方式は `optimistic-lock` だけです。
    文字で書く場所（`target`・`rule`・`kind`・`reason`・設定・追加する区分の名前など）に書いた、数・真偽値・配列・マップは、入力のスキーマの条件（`text-…`。条件の `is`）が止めます。
    人が書いた値を、条件の比べる値（`equals: {$copy: …}`）に渡す前に、入力バリデーションか、条件の `is` で、値の種類を確かめます（配列・マップが届くと、入力の ID の出ない定義のエラーになります）。
    指定の組み合わせ（同じ区分への版が 2 つ以上＝区分に追加する版の項目は 1 つ。キーが違っても止める）は、入力バリデーションの検査（`checks` の `$fail`）が止めます。
    同じ ID の入力（`BDEC-`・`SPC-`・`ADD-`）は、ファイル全体の検証が、文書の中の ID の重複として止めます（入力ビューの行は ID ごとに 1 つなので、止めないと、同じ ID の入力は 1 つしか読まれません）。
    版の項目のキーが、追加先のエンティティの項目のキーと同じ指定は、`basic-entities` の検査が止めます。
    子エンティティの区分が版の対象で、版を持つ親（集約のルート）の区分が版の対象でない組み合わせも、`basic-entities` の検査（`revision-holders`）が止めます。
  - エンティティの区分は、個別のオーバーライド（`ENT-` の `entityClass`）だけで割り当てます。区分の割当の方式（`entity-class`）は無くしました（ステップ 6-2。書くと、対応していない方式として止まります）。方式に戻しません。
    区分で決まるもの（同時更新の版の項目の追加先・版の項目のキーの重なりの検査・子エンティティに版を追加しなかった理由の根拠）は、
    確定した区分（`basic-entities` の規則 `assigned-class`。根拠を付けた後は、レコードの `entityClass`）で決めます。
  - オーバーライドできるのは、`ENT-` の `label`・`description`・`entityClass`、`CLS-`・`OPS-` の `label`・`description`、`FLD-` の `label`・`description` と値の制約（`required`・`default`・`minLength`・`maxLength`・`pattern`・`format`・`min`・`max`・`unique`）と、選択肢を絞る指定（`values`＝残す値の一覧）です。レコードへ直接適用します。
  - 選択肢を絞る指定（`values`）は、業務モデルの選択肢のうち、残す値だけを、業務モデルの順と表示名のまま残します（追加と、表示名・順の変更はできません）。検査の規則は、規則ライブラリ `basic-choices`（`lib-basic-choices.yaml`）にあります。
    一覧の形・業務モデルに無い値・残す値に無い初期値・状態が使う値・`cases` を持つ値は `basic-entities` が、外した値を名指しで使う設計は、その値を読む段（`basic-rules`・`basic-queries`・`basic-operations`）の `checks` が止めます。
    値を名指しで読む場所を足したときは、その定義の `checks` にも、規則 `named-values`・`removed-uses` の検査を足してください。操作の入力（`PRM-`）の選択肢は、操作へのオーバーライドの `values` で絞ります（`basic-operations` が検査します）。
  - 型（`TYP-`）と、型の中の項目（`FLD-<スキーマ>.<型名>.…`）へのオーバーライド、項目の型・基底の種類の変更、選択肢の追加は、受け付けません（生成が止まります）。業務モデルを直します。業務スキーマの原文を変えて解決し直す仕組みを、作り直しません。
- 既存のエンティティ定義書・横断ビュー・C/U とテーブル生成は、保存した確定値を読みます。ビューへ基本設計のオーバーライドや型継承の計算を戻しません。
- 生成用ビューで確定項目を集めるときは、`rows.schemaIds` などで確定文書に限定します。`idPattern` だけだと、メタスキーマを注入しないカーネルのテストで、検索条件に書いた ID の文字まで対象になることがあります。
- 設計書はすべて ID 付きレコードで、変換定義 1 本が、上流のレコードから直接作ります（導出と確定の 2 本立て・ドキュメント形式の設計書・設計書別のダッシュボード `design-review-<kind>` はありません）。個別のオーバーライドは `design/basic/inputs/decisions.yaml`・`design/detail/inputs/decisions.yaml` に、対象のレコードの ID と置き換える値を書きます。存在しない対象と、変更できない属性では、生成が止まります。
- 人が書く入力ファイルの形は `basic-document-input-gate`・`detail-document-input-gate` が検証します。文書へのオーバーライド・指定・追加の入力（`inputs/documents/`。ID は `SCOR-`・`SSPC-`・`SADD-`）と、そのスキーマ・ビューは、ドキュメント形式の設計書と一緒に削除しました（ステップ 4-4）。
- `system-final` は、テーブルのレコード（`design/detail/final/tables.yaml`）を、参照先の基本設計のエンティティ・型・区分のレコードと合わせて、スキーマと ID 参照で検証するだけです（検証したファイルの一覧を `design/detail/composed/review.yaml` に保存します）。`detail-tables` は `$validate` を持たず、テーブルの種類（`TBL-`・`COL-`・`IDX-`・`FK-`・`SQL-`）へのオーバーライド（`design/detail/inputs/decisions.yaml`）は、入力のスキーマ（`detail-decisions`）が `set` のキーと値の種類（文字・真偽値）を絞ります（値の中身は決めません）。オーバーライドの後のレコードの、選択肢に無い値（例 `onDelete: wrong`）と存在しない参照先（例 `sqlType: SQL-nothing`）を、ここで生成の定義のエラーとして止めます（`generate` は作る文書も検証しますが、そのエラーは `--allow-errors` で書けます。ここで止めたものは書けません）。この検査を外しません。ほかの種類のレコードは、入力のスキーマ・各変換定義のオーバーライドの適用・参照元のプログラム設計の `$validate`・`basic-final`・`validate` が検証するので、ここに検査を追加しません。
  - `system-final` は `scope: design` です。基本設計のレコードの `source` は業務モデルの要素を参照するので、`$validate` の `scopes: [business]` で、業務モデルのスキーマとビュー定義を検証にだけ追加します。追加した定義は `model` には現れないので、導出には使えません（`scope` を外して、業務モデルを `model` から取り出す形に戻しません）。
- 中間ファイル（参照解決済みの操作・参照解決済みの画面）と、名前のマッピングテーブル（URL・Mapper・Service・セッション）は削除しました。参照元の変換定義が、基本設計のレコードを直接読み、ID の参照先を定義の中のルールで解決します。同じ形の中間ファイルを作り直しません。
- 変換定義の中に、レコードの ID を直接書きません（`id: EXC-refused` ではなく、`$format: EXC-{kind}` のように組み立てます）。ID の文字で検索したときに、定義の文書がレコードと一緒に見つからないようにするためです。生成するファイルの ID（`SYS-…`・`APP-…`・`CMP-…`・`DRV-…`）は、直接書いています。
- `.yde/` の設計の定義は基本（`design/basic/`）・詳細（`design/detail/`）・プログラム設計（`design/program/`）・共用に分け、ビューは `input/` と `review/` を分けます。フォルダを定義 ID の名前空間にせず、既存 ID を維持します。
  - 規則ライブラリと生成入力のビューは、参照元の段に置きます（読む・取り込むのがプログラム設計の変換定義だけなら、詳細設計のレコードを読むビューでも、プログラム設計の置き場所。ステップ 6-1・6-4）。
    詳細設計の変換定義も読むものと、アプリのレポートが読むもの（`application-theme-input`・`detail-model-screen-styles`）は、詳細設計の置き場所に置いています。参照元が変わったら、置き場所も見直します。
- 設計のテスト入力は `.yde/` の定義と `design/` に限定します。生成アプリの `app/` や、その `build/`・`.gradle/`、ワークスペースの表示状態をコピーしません。
- `app/` は独立した Gradle プロジェクトです。YDE 本体の settings に登録しません。生成方法・固定資源・検証は `docs/application-generation.md` に従います。生成済みファイルは `scripts/generate-app.ps1` から更新し、記録や競合検査を迂回して上書きしません。
- アプリの型・操作・画面が変わる変更（業務モデル・生成の定義・ひな形）では、`verification/` の検証テストも合わせて直し、`scripts/verify-app.ps1`（PowerShell が無ければ `scripts/verify-app.sh`）を手元で通します。この検証は `./gradlew test` に入れていません（毎回の待ちが長くなり開発が滞るので、意図して外に出しています。オーナーの判断 2026-11-24）。GitHub Actions の `todos-application` が push ごとに回すので、そこで失敗が見つかったら、そのとき直します。
- `app/data/` は実行時の保存データで、生成記録にも Git にも入れません。Java パッケージの `data/` は生成ソースとして登録します。コミット前は `scripts/export-app-index.ps1` で Git の登録内容を取り出し、その内容で再生成と独立ビルドを確認します。
- 画面の入力は、操作の入力（`PRM-`）が持ちます（画面だけの入力の制約は持ちません）。Form は処理フローのレコード（`PRC-` の `inputs`）から、バリデーションメッセージは基本設計の操作のレコードの入力から作ります。
- テーブルの項目は、変換定義 `detail-tables` の 1 本で作ります（基本設計のレコードからの導出と、索引の追加・型対応表・オーバーライドの合成を 1 本で行い、オーバーライド前のファイルは作りません。オーバーライドは、詳細設計の個別のオーバーライド `design/detail/inputs/decisions.yaml` のうち、対象が `TBL-`・`COL-`・`IDX-`・`FK-`・`SQL-` のものです。適用したオーバーライドは `decisions` に残ります）。ビューへオーバーライドの適用を戻さず、DDL と Mapper は同じ物理名を読みます。
  - 個別のオーバーライドを適用したレコード（`TBL-`・`COL-`・`IDX-`・`FK-`・`SQL-`）には、`detail-tables` が、根拠（`origins`）を書きます（規則 `applied`・`traced`。UX-430）。要素は、基本設計のレコードの根拠の `correction` と同じ形（`kind: correction`・`source`＝オーバーライドの ID `DDEC-…`・`value`＝`set`・`reason`）で、入力に書いた順に並びます。テーブル設計書のビュー 4 本と型対応表のビュー（`sql-type-map`）の最後の列「オーバーライド」が、これを読みます（`origins[*].source`）。
    - 適用が無いレコードには、キーを書きません（空の一覧も書かない）。いまのサンプルは、詳細設計のオーバーライドが 0 件なので、`design/detail/final/tables.yaml` に `origins` はありません。キーを必ず書く形や、導出元（`kind: derived`）も並べる形にすると、生成物が変わります。
    - `origins` の `source` は文字です（スキーマ `detail-table-list` の「根拠」。形は `^DDEC-\S+$`）。参照（`type: ref`）にしません。キーの名前が `source` の参照をレコードの中に追加すると、ビューと DDL のレポートの `via: source`（導出元をたどる）が「source の参照が 1 つに決まりません」になり、テーブル日本語名・論理型・NOT NULL を読めなくなります。確定の後の検証（`system-final`）も、入力のファイルを検証に渡していないので、参照切れで止まります。
    - 後ろの定義（`detail-table-access`・`application-data-model`・`application-access`・`application-service-programs`・`application-web`）は、テーブルのレコードから、必要な項目だけを読みます。レコードを丸ごと生成物へコピーする定義を追加すると、`origins` が下流の生成物へ出るので、項目を選んで読みます。
- 詳細設計項目一覧（`design/detail/final/tables.yaml`）には、詳細設計にだけ出てくるものと、次の段が要るので渡すもの（カラムの `base`・`maxLength`・`default`、主のテーブルの `entity`＝業務のエンティティ型の名前）を持たせます。Service のプログラム設計（`application-service-programs`）も、基本設計のエンティティを読まず、テーブルのレコードの `entity` を読みます。行モデルのプログラム設計（`application-data-model`）はカラムの項目だけを読み、基本設計を読みません。名称・必須・選択肢は、テーブル設計書のビューが導出元をたどって読みます。SQL の型は型対応表（`design/detail/inputs/policies.yaml` のセクション `sqlTypes`。人が書く）で決め、DDL はレポート `ddl` で作り直します（`TodosSysdevTest` が `design/detail/reports/ddl/schema.sql` が最新かを確認します）。
- 業務モデルを読む生成には `scope: business` を書きます。入力バリデーションと確定の後の検証は、設計のスキーマの原文を得るため `scope: design` を使い、業務モデルのスキーマは `$validate` の `scopes: [business]` で検証にだけ追加します。設計の型は設計のスコープに置き、業務モデルから設計は使いません。
  - 基本設計の操作・画面・一覧の検索条件・データ制約・状態と遷移（`basic-operations`・`basic-screens`・`basic-queries`・`basic-rules`・`basic-states`）は、業務モデルを直接読みます（`$of: model`）。オーバーライド適用後の業務モデル（`system-model`）は削除しました（ステップ 5-1）。同じものを作り直しません。
  - 画面でエンティティの名称を使うときは、業務モデルの名称ではなく、確定したエンティティのレコード（ビュー `basic-model-entities`。`ENT-` の `label`）から取得します（名称のオーバーライドを画面まで反映するため）。
  - 型（`TYP-`）の制約と、項目（`FLD-`）の型は、オーバーライドで変えず、業務モデルを直します（入力バリデーションが止めます）。項目（`FLD-`）の値の制約のオーバーライドは、エンティティのレコードとテーブルに届きますが、操作の入力（`PRM-`）の制約には届きません（操作の入力は、操作へのオーバーライドで変えます）。
  - 項目だけを狭めて、その項目へ直接書く入力の制約（`minLength`・`maxLength`・`min`・`max`）が項目より緩くなると、`basic-operations` の検査（`checks`）が、狭める入力と値を示して止めます（入力が通した値を、項目に保存できなくなるため）。
    この検査は `basic-operations` にあるので、`basic-operations` に依存しない部分生成（例 `generate <ws> detail-tables`）では実行されません。全体の生成では止まります。
- 命名規則（ケバブからの機械的な変換だけ・URL は業務の ID のまま）と、データ系・画面系・エラーとメッセージ系のルール（テーブル・カラムの名前・型の対応・採番・前提とデータ制約のチェック方法・エラーの表示方法）は README の通りです。
- 「どの制約（データ制約）を、操作の実行時にチェックするか」の条件は、エラー定義（`basic-errors`）・メッセージ定義（`basic-messages`）・処理設計書・テーブルアクセス・Controller の変換定義に、同じ条件で書いています。1 つを直したら、ほかもそろえます（参照しているメッセージキーが定義にあるかは `TodosSysdevTest` が検証します）。チェックの実装方式（アプリ側の判定か SQL か）は、基本設計のエラー定義には持たせず、処理設計書だけが持ちます。
- `design/basic/final/errors.yaml`（エラー定義）と `messages.yaml`（メッセージ定義）は、ID 付きレコードのリストです。変換定義は `basic-errors`・`basic-messages` の各 1 本で、入力は基本設計のレコード（操作・制約・一覧の検索条件・エンティティ・画面）だけです（業務モデルは読まない）。
  - エラーケース `ERR-<操作>.<名前>` は、エラー種別 `ERK-`・操作 `ACT-`・原因（`ENT-`・`FLD-`・`TRN-`・`PRE-`・`RUL-`・`SCR-`）・メッセージ `MSG-` を ID で参照します。入力値が原因の制約違反は、その入力パラメータ `PRM-` も参照します。
  - メッセージ `MSG-<キー>` は、テキストの生成元を `source` で参照します。バリデーションメッセージ（`MSG-input.<操作>.<入力>.<チェック>`）は、キーを持たず、操作・入力パラメータ・チェックの種類で持ちます。メッセージキー（`validation.NotNull.addCategoryForm.name` のように Form クラス名と Bean Validation のコードを含む）は、Form のプログラム設計（`application-web-forms` の `validationMessages`）が組み立てます。
  - アプリに埋め込むメッセージカタログ（`web-model.json` の `messages`）は、Web のプログラム設計（`application-web`）がキーとテキストだけを出力します（詳細設計のメッセージから読みます。下の項）。
  - 基本設計のレコードへのオーバーライド（個別のオーバーライド）は `design/basic/inputs/decisions.yaml` の 1 ファイルに「対象の ID と `set`」で書きます（ID は `BDEC-`）。メッセージ（`MSG-`）で置き換えられるのはテキスト（`text`）です。操作・画面・エンティティへのオーバーライドも、同じ一覧に書きます（ステップ 6-2 で、ここへまとめました）。
- `design/detail/final/messages.yaml`（詳細設計のメッセージ。メッセージ設計）は、基本設計のメッセージ（`MSG-`）1 件を 1 レコード（`DMSG-<MSG- の後ろ>`）にした一覧です（ステップ 6-5。変換定義 `detail-messages`、スキーマ `detail-message-list`）。
  導出元（`source`）を ID で参照し、プログラム設計が使う項目（エラーと通知は `key`・`kind`・`text`、入力バリデーションのメッセージは `kind`・`text`・`operation`・`input`・`check`）と、プレースホルダの意味（`holes`）を、基本設計と同じ値で持ちます。中間ファイルではなく、詳細設計の成果物です。
  - **プログラム設計（変換定義・規則ライブラリ・生成入力のビュー・アプリのレポート）は、基本設計のメッセージを読みません。** 読むのは、詳細設計のメッセージを読むビュー（`.yde/views/design/program/input/` の `detail-messages-input`＝1 ファイルまとめて、`detail-model-messages`＝1 件ずつ）だけです。
    メッセージを読む定義は、`dependsOn` に `detail-messages` を書きます（`basic-messages` を書きません）。基本設計のビュー `messages-input`・`basic-model-messages` を、プログラム設計から読む形に戻しません（`TodosSystemDocumentsTest` が検査します）。
  - 詳細設計のほかのレコード（処理フロー・Controller・一覧画面のテンプレート）は、メッセージを基本設計の ID（`MSG-…`）で参照したままです（付け替えていません）。プログラム設計は、その参照を、詳細設計のメッセージの導出元で照合して解決します
    （`detail-model-messages` の行を `values.record.source` で選ぶ。規則ライブラリ `process-records` の `process-message-key`・`process-message-text`、Web の `controller-message-key`）。`MSG-…` の ID の文字からキーを作る書き方（接頭辞を除く）に戻しません。
  - テキストを変えるのは、基本設計の個別のオーバーライド（対象 `MSG-…`、`set` の `text`）です。詳細設計の個別のオーバーライドは、`DMSG-` を対象にできません（入力のスキーマ `detail-decisions` の対象の形に無い）。詳細設計でキーやテキストを変える仕組みを追加するときは、
    対象の形・`set` のキー・`detail-messages` の適用（`$compose`）と、対応の検査（下）を一緒に直します。
  - 基本設計のメッセージと 1 対 1 で、キー・種類・テキスト・操作・入力・検査の種類が同じことは、設計の対応の検査（スキーマ `design-coverage` の条件 `message-has-detail-message`・`detail-message-follows-message`。`./yde validate`）が検査します。
    基本設計のメッセージの項目を増やして、プログラム設計が使うときは、`detail-messages`・スキーマ `detail-message-list`・この条件に、同じ項目を追加します（詳細設計のメッセージに無い項目は、プログラム設計へ届きません）。
- `design/detail/final/status/<状態の流れ>.yaml`（状態の型）は、詳細設計で最初に ID 付きレコードにした確定項目です。基本設計の「状態と遷移」の項目だけを読み（変換定義 `detail-status` の 1 本。導出と確定に分けない）、型 `ENM-`・定数 `ENC-`・判定 `ENG-` に ID を振り、各要素が作る元（`LCY-`・`STA-`・`STG-`・`TRN-`）を `source` で参照します。同じファイルの中の定数は ID で参照し、参照元（`application-runtime-model`・`detail-processes`）が定数の名前に解きます。
- `design/detail/final/table-access/<エンティティ>.yaml`（テーブルアクセス）も ID 付きレコードです。変換定義は `detail-table-access` の 1 本で、基本設計のレコード（エンティティ・操作・データ制約・一覧の検索条件・画面）と、同じ詳細設計のテーブルの項目だけを読みます（業務モデルは読まない）。エンティティ型ごとのグループ `ACC-`（Mapper 1 つ）とメソッド `MTH-` に ID を振り、メソッドは作る元（`sources`。`ACT-`・`QRY-`・`SCR-`・`ENT-`）を参照し、テーブルとカラムは ID（`TBL-`・`COL-`）で参照します（名前をコピーしない）。前提・データ制約・同じ条件のメソッドも ID（`PRE-`・`RUL-`・`MTH-`）です。Mapper のプログラム設計（`application-access`）は、入口の規則（`access-document`）で ID から名前を取得して読みます。
  - プログラム設計の Mapper の ID が `MAP-` なので、詳細設計の側は `ACC-` にしています（同じ ID は使えない）。
  - 一覧の並びは、一覧の検索条件（`QRY-`）の `order`（業務モデルのビューの `order` を、書かれたまま持つ。ソートキー 1 つのマップか、ソートキーの配列）から、ソートキーごとに並びの項目 1 つを作ります（規則 `order`・`order-key`）。
    値の順（`path`）は、その項目の昇順（値の無い行は後ろ）、文書の中の順（`path` なし）は、ID の順として読みます。ソートキー 1 つの配列は、マップ 1 つと同じ結果です。
    同じ項目のソートキーが 2 つ以上あれば、最初の 1 つだけを並びの項目にします（文書の中の順を 2 つ書いても、`item: id` は 1 つ）。
    並びの項目にできないソートキー（`of`＝別の要素の値・`direction: desc`・`type`）は、検査（`checks` の `$fail`。規則 `order-key-errors`）が、ビューの ID と場所を示して止めます。黙って ID の順にする形に戻しません。
    1 つのソートキーに複数あれば、すべて報告します。`of` に行キーの束縛（行の照合の最初の束縛。業務モデルのビューの行は、照合の最初の節のエンティティ）を書いたソートキーは、`of` を省いたのと同じ意味なので通します。
  - ID で 1 件読むメソッド（`findDetail`）と参照の候補（`selectAll`）は、詳細画面（画面の項目の `kind: detail`）があるエンティティに作ります（画面のレコードを直接読みます）。詳細画面の無いエンティティ（明細の形によっては、1 件読む読み出しをまだ作れない）には作りません。
  - 基本設計のレコードを参照元の形に組む規則（`item-entity`・`item-action`）は、この定義の中に持っています。同じ趣旨の規則がほかの定義にもあります。規則ライブラリ（下の処理フローの項）へ移すのは、後のステップです。
- `design/detail/final/processes/<操作>.yaml`（処理フロー）も ID 付きレコードです。変換定義は `detail-processes` の 1 本で、入力は基本設計のレコード（操作・エンティティ・型・状態と遷移・制約）と、同じ詳細設計のレコード（テーブルアクセス・状態の型）だけです（業務モデルは読まない）。
  - 処理 `PRC-<操作>`（Service のメソッド 1 つ）とステップ `STP-<操作>.<連番>` に ID を振ります。ステップは、呼ぶ Mapper のメソッド `MTH-`・事前条件 `PRE-`・状態エラーのエラーケース `ERR-<操作>.state`・制約 `RUL-`・メッセージ `MSG-`・エンティティ `ENT-`・状態の定数 `ENC-` を ID で参照します。メッセージのテキストと Mapper の名前はコピーしません。業務モデルの式（`rule` など）の中は変えません。
  - 操作のレコードが ID で参照している先の解決は、この変換定義の中のルール（`resolved-action` 以下）で行います。
  - 処理のレコードは、Service が受け取る入力パラメータの定義（`inputs`。基本設計の操作の入力を、参照先を解決したもの）も持ちます。Service の入力のプログラム設計（`application-service-inputs`）は、基本設計を読まず、これを読みます。
  - オーバーライドは `decisions.yaml` に書きます（対象 `PRC-`。`serviceClass`・`serviceMethod`）。
  - 処理フローを入力にする変換定義（`application-service-inputs`・`application-service-bindings`・`application-service-programs`・`application-process-gate`）は、入力アダプタ（`process-document` 以下のルール）で、ID から名前・テキスト・定数名を解決してから読みます。
    入力アダプタは、規則ライブラリ `process-records`（`.yde/transforms/design/program/lib-process-records.yaml`。`kind: library`。取り込むのがプログラム設計の変換定義だけなので、ステップ 6-4 で、プログラム設計の置き場所へ移しました）に 1 つだけあり、4 本は `uses: [process-records]` で取り込みます（YDE 本体の機能。[生成のマニュアル](../../docs/manual/generate.md)「規則ライブラリ（規則を定義の間で共有する）」）。
    直すときは、ライブラリの 1 か所を直します。アダプタが読むビュー（`detail-model-messages`・`detail-model-methods`・`detail-model-status-constants`）を作る定義（`detail-messages` など）は、取り込む 4 本の `dependsOn` に書きます。
    取り込んだ規則と同じ ID の規則を、4 本の `rules` に書くとエラーになります。ほかのグループの重複した規則（画面コンポーネント 3 本・Web のプログラム設計など）は、まだ定義ごとにあります。
- `design/detail/final/error-handling.yaml`（エラーハンドリング）も ID 付きレコードです。変換定義は `detail-error-handling` の 1 本で、入力は処理フローのレコード（`PRC-`）と、基本設計の画面のレコードだけです。例外 `EXC-<種類>` に ID を振り、共通の例外ハンドラと、操作ごとに投げる例外（`operations`）は、例外と処理を ID で参照します。操作ごとの例外は、処理フローのステップから決めます（読むステップがあれば対象なし、チェックのステップがあれば業務エラー）。オーバーライドは `decisions.yaml`（対象 `EXC-`。`class`）。エラー設計書は、ビュー `error-handling-definition`・`error-handling-definition-operations` です。
- `design/detail/final/screen-designs/{lists,details,operations}/<画面>.yaml`（画面コンポーネントと入力）も ID 付きレコードです。変換定義は `detail-pages-lists`・`detail-pages-details`・`detail-pages-operations` の 3 本で、入力は基本設計のレコードと、同じ詳細設計のレコード（テーブルアクセス・処理フロー・Java の型対応の確定値）だけです。
  - テンプレート 1 枚が `PAGE-`（操作の画面は `PAGE-<操作>` の下に `PAGE-<操作>.input`・`.confirm`）、Form が `FRM-<操作>` です。コンポーネントツリーの中で、ほかのレコードを参照する値は ID で参照します（`ACT-`・`MTH-`・`ENT-`・`SCR-`・`MSG-`・`FRM-`。Form の項目は `param: PRM-`）。表示に使う値（ラベル・URL・書式）と、プロパティへのパス（`item`・`hidden`・`row`）は値のまま持ちます。
  - コンポーネントツリーの部品は ID を持ちます（レイアウトの部品 `UIC-`・画面項目 `UIF-`・ボタンとリンク `UIB-`）。ID は、3 本が取り込む規則ライブラリ `page-ids`（`.yde/transforms/design/detail/lib-page-ids.yaml`）が、組み立てたツリーに、テンプレートの名前と部品の並びの番号から付けます（例 `UIF-complete-todo.input.03-form.01-field`）。部品を足す・並べ替えると、後ろの部品の ID が変わります。Form の項目は `FFD-<操作>.<プロパティ>`、ネストしたクラスは `FCL-<操作>.<プロパティ>`（その項目は `FFD-<操作>.<プロパティ>.<項目>`）です。画面設計書のビュー（`screen-design-*`）は、この ID の行で表を作ります。
  - Form の入力パラメータの定義は、処理フローのレコード（`PRC-` の `inputs`）から読みます。画面の構成とリクエストの URL は画面のレコード（`SCR-`）、対象エンティティ・インデックスで指定する行・状態の遷移は操作のレコード（`ACT-`）から読みます。
  - オーバーライドは `decisions.yaml` に書きます（対象 `FRM-`。`class`）。Controller の設計と、Form のプログラム設計のバリデーションメッセージのキーは、Form のレコードのクラス名を ID で取得します（規則で「操作の名前 + Form」を組み立てません）。
  - 参照元（`application-web`・`application-web-forms`）は、入力アダプタ（`page-record-*`・`form-record`）で、ID を名前に解決してから読みます。コンポーネントツリーのスキーマは、ライブラリのスキーマ `detail-page-components`（部品の種類ごとの定義。知らないキーはエラー）なので、木の中の ID 参照も `validate` が検査します。部品の形を変えるときは、変換定義とこのスキーマを一緒に直します。
- 詳細設計の方式の指定は、全体の方針指定（`design/detail/inputs/policies.yaml`）のセクション `specifications` に「方式（`rule`）と対象」で書きます（ID は `DSPC-`。対象は基本設計のエンティティ `ENT-` か区分 `CLS-`）。規則が項目を追加する・変えるもので、個別の項目の値を置き換える個別のオーバーライド（`decisions.yaml`）とは分けます。いまの方式は論理削除（`soft-delete`）です。
  - `detail-tables` が、対象のエンティティの主のテーブルに、削除の印のカラム（`deleted`。`role: deleted`・`addedBy` に指定の ID）を追加します。対象が見つからない指定は、生成が止まります。
  - `detail-table-access` は、方式の指定を読まず、テーブルの項目（削除の印のカラムがあるか）から決めます。削除するメソッドは印を立てる update（`softDelete: true`）に、読む・数える・集計のメソッドと、一緒に読む明細・件数の式には「削除されていない」の条件を追加します。最大の値（番号と並び順の採番）と追加するメソッドは変えません（削除した行の番号を使い回さない）。
  - 操作の項目（効果は「削除する」）・状態の遷移・処理フローは変わりません。指定を外すと、行を削除する（物理削除）に戻ります。
  - まだ対応していない所: 論理削除の型を「参照してくる要素」として数える集計（`via` の集計）と、つなぐテーブル（`join`）の側の条件。このサンプルの対象（作業項目）では出ません。
- 詳細設計のレコードへの個別のオーバーライドは `design/detail/inputs/decisions.yaml` の 1 ファイルに「対象の ID と `set`」で書きます（1 つの一覧 `decisions`。ID は `DDEC-` だけです）。テーブル・カラム・索引・外部キー・型対応表の行（`TBL-`・`COL-`・`IDX-`・`FK-`・`SQL-`）へのオーバーライドも、ここに書きます（ステップ 6-3 で、`tables/corrections.yaml` と ID の `DCOR-` を無くしました。種類ごとのファイルに戻しません）。対象の種類・置き換えられる属性・検査の段の正は、[移行計画](docs/system-model-plan.md)「詳細設計の個別のオーバーライド」です。
  - 置き換えられるのは、詳細設計で決めるもの（物理設計の名前・SQL の型・NOT NULL・索引と外部キーの名前と動き、クラスやメソッドの名前など）だけです。レコードの ID、生成元（`source`・`entity`・`item`・`table`・`originalName`）、並び（`seq`）、基本設計から届く値（`base`・`maxLength`・`default` など）は、置き換えられません（業務モデルか基本設計を直します）。
  - 各変換定義は、`decisions` の一覧（ビュー `detail-decisions-input`）から、対象の接頭辞で、自分の扱う種類だけを読みます。対象の種類を増やすときは、対象の形と `set` のキー（スキーマ `detail-decisions`）、その種類の変換定義（置き換えられるキーの検査と、対象が無いと止まる `$compose`）を一緒に直します。どの定義も読まない種類を、対象の形に追加しません（黙って読まれなくなります）。
  - `set` に書けるキーと値の種類は、スキーマ `detail-decisions` が決めます（すべての種類のキーを並べた 1 つの object。種類ごとの絞り込みは、条件 `set-fits-<種類>`。値の種類は、項目の型と条件 `text-set-<キー>`・`flag-set-<キー>`。空の `set` は、条件 `set-not-empty`）。入力のスキーマなので、`./yde validate` でも、どの部分生成でも、同じ入力が止まります。`detail-tables` は `set` をレコードへそのまま適用するので、この条件を外しません。置き換えられる属性を増やすときは、スキーマの `set` の項目と、種類ごとの条件（増やす種類の条件からキーを外し、ほかの種類の条件の一覧にキーを追加する）を一緒に直します。基本設計の `set`（スキーマ `basic-design-contract`）も同じ形です。
  - 詳細設計で人が書く入力は、全体の方針指定 `design/detail/inputs/policies.yaml`（セクションは、方式の指定 `specifications`・画面のクラスの追加 `additions`・型対応表 `sqlTypes`・Java の型対応 `javaTypes`・画面デザイン台帳 `theme`）と、個別のオーバーライド `design/detail/inputs/decisions.yaml`（レコードへのオーバーライド `decisions` と、索引の追加 `indexes`）の 2 ファイルです（ステップ 6-6 で、7 ファイルをまとめました。種類ごとのファイルやフォルダに戻しません。入力のフォルダにある 2 ファイル以外の YAML は、読まれないファイルとして、検証と生成が止めます）。ファイル・セクション・検査の段の正は、[移行計画](docs/system-model-plan.md)「詳細設計の人が書く入力」です。
  - セクションは、どれも省けません。一覧のセクション（`specifications`・`additions`・`decisions`・`indexes`）は、中身が無いときも、空の一覧 `[]` を書きます（スキーマの条件 `section-<キー>` が止めます。キーを省いたものを「無い」と読むと、書き忘れで、方式の指定や索引が、何も言われずに適用されなくなります）。セクションを増やすときは、スキーマの項目と条件、受け皿のスキーマ `detail-unread-inputs` が ID を拾うキーを一緒に直します。
  - 2 ファイルは、先頭の `inputId`（`INPUT-detail-policies`・`INPUT-detail-decisions`）で、ファイル全体を読んで検証します（ID を読めない要素・同じ ID・`DCOR-` の ID・省いたセクションも、ここで止まる）。`inputId` が違うファイルと、置いていないファイルは、入力バリデーションの検査（`checks` の `$fail`）が止めます。入力バリデーションは `detail-document-input-gate` の 1 本です（テーマだけの入力バリデーション `application-theme-input-gate` は、ステップ 6-4 で、Java の型対応を確定する定義 `application-java-types` が持っていたファイルの検証は、ステップ 6-6 で、ここへまとめました。分けた定義に戻しません）。索引の追加と型対応表の行だけは、参照先のレコードが生成の途中でできるので、入力バリデーションでは行の中身を検証せず（規則 `input-document`）、行の ID が文字であることを検査が見ます。
  - 確定値（`APP-java-types`・`APP-theme`）の `source` は、入力のファイルの先頭の `inputId`（`INPUT-detail-policies`）のコピーです（UX-440 で、まとめる前の入力の名前を定数で書く形をやめました）。テーマの `source` は、Web のプログラム設計（`application-web.yaml`）と `app/` の `web-model.json` まで届くので、`inputId` を変えると、そこまで変わります。
  - 「ファイルを読めない」の検査と、スキーマの条件 `text-id`（ID が文字でない要素を止める）を外しません（外すと、ID を読めない要素が、何も言われずに読まれなくなります。UX-424）。入力バリデーションは、既存の `detail-document-input-gate` に追加します（検査の記録のファイルを増やさない）。
- 状態の型で置き換えられるのは、enum の名前と、判定のメソッドの名前だけです。遷移は業務の事実なので変えられません。定数の名前も変えられません（enum の定数の名前が、そのままテーブルに保存する値になるため。変えるなら、保存する値と定数の対応を持つ仕組みが先に要ります）。
- 変換の条件の `matches` は、正規表現が文字列の全体に合うときだけ成り立ちます。接頭辞で分けるときは `startsWith` を使います。
- **作業の始め方（オーナーの指示。2026-11-27）。** 移行の作業（ステップ、またはその中のグループ）を始める前に、次を説明して、オーナーの確認を取ってから着手します。
  - どこを実現するか（[移行の進み具合](docs/design-progress.html) のどの箱か）。
  - どのように実現するか（作る ID 付きレコード、読むもの、書く変換定義、変える参照元、削除するもの、チェック方法）。
  - 中間ファイル（目標のファイル体系に無いファイル）が出るかどうか。出るなら、なぜ要るのか、いつ削除するのか。出さずに済む方法があるなら、そちらを選びます。
- **作業の進め方（オーナーの指示）。**
  - ステップの中のグループごとに、結果をオーナーへ報告します。着手前の説明と違う形になったときは、その場で止めて確認を取ります。
  - 説明・報告・文書・コミットメッセージは、エンジニア向けの普通の日本語で書き、一般的な技術用語を言い換えません（[用語の置換表](../../docs/CONVENTIONS.md)）。進め方の呼び名は「ステップ」「タスク」です。
  - 定義書（ビュー・レポート・レコードの文言と、`docs/design/` のマークダウン）も同じです。DB の操作は「取得する・登録する・更新する・削除する」、時点は「DB 更新前・DB 更新後」、行は「取得したレコード・親レコード」、値は「更新後の値」で書きます。表のセルに「する」「しない」を書かず、値そのものを書きます。
    避ける表現は `scripts/design-terms.json` にあり、`python3 scripts/design-docs.py --check` が見つけると失敗します（場所と使う用語を `terms` に表示します）。オーナーが気になった表現を直したら、機械で見つけられるものは一覧に追加します。
  - 変更前の導出の不具合を見つけたら、直さずに同じ出力を保ち、devtrack に登録して報告します。直すのは、オーナーの確認を取ってからです。
- **1 グループの確認手順。** 変換定義・スキーマ・ビューを書く → `./yde generate samples/todos-sysdev --apply` → 変更前の出力と機械的に比較（ID を名前に解決し直して一致を見る）→
  参照元を切り替える → 作業用コピーで、オーバーライドが下流まで反映されることと、入力エラーで生成が止まることを実行して確かめる → `./yde validate` →
  `python3 scripts/generate-app.py --check`（変わるなら `--apply` と `bash scripts/verify-app.sh`）→ `scripts/design-map.json` を直して `python3 scripts/design-map.py` →
  文書 → リポジトリのルートで `scripts/docs-lint.sh`・`./gradlew :repo-tests:preCommitTest -q`・`./gradlew :app-core:sampleTest`（約 12 分。同時に 2 本実行しない）→ コミットと push。
  検査を変えたら、作業用コピーで壊して検出されることを確かめます。定義を削除するときは、名前でリポジトリ全体を検索して参照元が無いことを確かめます。
- **サブエージェントに任せるときは、会話を引き継がない方式（指示書だけを渡す）にします。** 会話全体を引き継ぐ方式（fork）は、呼び出しのたびに会話全体を読み直すので、使用量が大きくなります。
  指示書には、範囲・入力・出力の形・参照元の切り替え・確認手順・守ること・報告の項目を書きます。同じ作業ツリーを使うので、同時に 1 つだけ動かします。
- **公開ページ（オーナーが見る進み具合のページ）。** `python3 scripts/design-map.py --fragment --out … --files-out … --target-out … --ideal-out … --progress-out …` で 5 枚の断片を作り、公開済みのページを同じ URL で更新します（新しいページを作らない）。
- labs の下のワークスペースは入力にしません。
