<!-- 生成物（レポート basic-type-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】型定義一覧

型名は業務モデルの型の名前で、エンティティ定義書の項目の「型」と同じです。選択肢は「名称（値）」、項目は「名称（キー）」で書きます。

## 論理型

| ID | 型名 | 基本型 | 桁数 | 複数行 | パターン | 表示形式 | 選択肢 | 参照先 | 項目 | 説明 |
|---|---|---|---|---|---|---|---|---|---|---|
| TYP-common.TODO番号 | TODO番号 | ID |  |  | ^TODO-[0-9]{3,}$ |  |  |  |  | 「TODO-」と 3 桁以上の数字。一覧と個票で同じ番号を使い、個票のファイル名にもなります。 |
| TYP-common.カテゴリ番号 | カテゴリ番号 | ID |  |  | ^CAT-[0-9]{3,}$ |  |  |  |  | 「CAT-」と 3 桁以上の数字。 |
| TYP-common.タグ番号 | タグ番号 | ID |  |  | ^TAG-[0-9]{3,}$ |  |  |  |  | 「TAG-」と 3 桁以上の数字。 |
| TYP-common.作業項目番号 | 作業項目番号 | ID |  |  | ^TODO-[0-9]{3,}-S[0-9]{2,}$ |  |  |  |  | TODO の番号・「-S」・2 桁以上の数字。追加すると、その TODO の中の続き番号を自動で振ります。 |
| TYP-common.カテゴリ参照 | カテゴリ参照 | 参照 |  |  |  |  |  | カテゴリ |  | カテゴリ一覧の ID を 1 件。未分類なら省略します。 |
| TYP-common.タグ参照 | タグ参照 | 参照 |  |  |  |  |  | タグ |  | タグ一覧の ID を 1 件。 |
| TYP-common.TODO参照 | TODO参照 | 参照 |  |  |  |  |  | TODO |  | 元のTODOの番号を 1 件。 |
| TYP-common.年月日 | 年月日 | 日付 |  |  |  | yyyy年M月d日 |  |  |  | YYYY-MM-DD 形式で入力します（例 2026-09-22）。 |
| TYP-common.一行の文 | 一行の文 | 文字列 | 100 文字まで |  | ^[^\r\n]*$ |  |  |  |  |  |
| TYP-common.文章 | 文章 | 文字列 |  | ● |  |  |  |  |  |  |
| TYP-common.ステータス | ステータス | 列挙型 |  |  |  |  | 未着手（OPEN）, 対応中（IN_PROGRESS）, 中断（SUSPENDED）, 完了（CLOSED）, 中止（CANCELED） |  |  |  |
| TYP-common.TODOの操作 | TODOの操作 | 列挙型 |  |  |  |  | TODOを登録する（register-todo）, TODOに着手する（start-todo）, TODOを完了する（complete-todo）, TODOを中断する（suspend-todo）, TODOを再開する（resume-todo）, TODOを中止する（cancel-todo） |  |  |  |
| TYP-common.コメント | コメント | オブジェクト |  |  |  |  |  |  | 日付（date）, コメント本文（body） |  |
| TYP-common.状態の記録 | 状態の記録 | オブジェクト |  |  |  |  |  |  | 日付（date）, 操作（action）, 前の状態（from）, 後の状態（to）, 理由（note）, 再開予定日（resume_on） |  |
| TYP-todo-operations.操作の記録 | 操作の記録 | 文字列 | 1 文字以上 | ● |  |  |  |  |  | 完了結果・中止理由・中断理由・コメントとして残す空でない文章。 |
| TYP-text | text | 文字列 |  | ● |  |  |  |  |  |  |
| TYP-boolean | boolean | 真偽値 |  |  |  |  |  |  |  |  |
