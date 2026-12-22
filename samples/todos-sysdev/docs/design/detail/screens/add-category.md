<!-- 生成物（レポート detail-screen-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計書: カテゴリを追加する

[【詳細設計】画面設計一覧](../screens.md) ／ 設計項目ID `PAGE-add-category`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | テンプレート | 幅 | 読み出し | Form | 処理 |
|---|---|---|---|---|---|---|---|---|---|
| PAGE-add-category | カテゴリを追加する | アクション画面 |  |  |  |  |  | AddCategoryForm | CategoryService.addCategory |
| PAGE-add-category.input | カテゴリを追加する | 入力画面 | GET | /category/add-category | category/add-category/input | 中（m） |  |  |  |
| PAGE-add-category.confirm | カテゴリを追加する（確認） | 確認画面 | POST | /category/add-category/confirm | category/add-category/confirm | 中（m） |  |  |  |

## 入力画面: カテゴリを追加する

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-add-category.input.02-form.01-field | フォーム | カテゴリ名 | 入力欄 | name | テキスト | 必須 | 40ch |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-add-category.input.02-form.02-actions.01 | フォーム | 確認へ | 送信ボタン | POST /category/add-category/confirm |  | プライマリ |  |  |
| UIB-add-category.input.02-form.02-actions.02 | フォーム | やめる | リンク | 遷移元画面 |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-add-category.input.02-form | フォーム | POST /category/add-category/confirm | AddCategoryForm | from |  |

## 確認画面: カテゴリを追加する（確認）

### 画面項目

| ID | 配置 | 項目名 | 部品 | 項目キー | コントロール | 必須 | 幅 | 初期値 | 書式 | 表示の変換 | リンク先 | 候補 |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| UIF-add-category.confirm.02-facts.01 | 入力した値 | カテゴリ名 | 表示項目 | name |  |  |  |  |  |  |  |  |

### ボタン・リンク

| ID | 配置 | 名称 | 種類 | 送信先／遷移先 | 操作 | 強調 | 表示条件（ステータス） | 行の指定 |
|---|---|---|---|---|---|---|---|---|
| UIB-add-category.confirm.03-form.01-actions.01 | フォーム | 確定 | 送信ボタン | POST /category/add-category |  | プライマリ |  |  |
| UIB-add-category.confirm.03-form.01-actions.02 | フォーム | 入力へ戻る | 送信ボタン | POST /category/add-category/back |  | セカンダリ |  |  |

### フォーム

| ID | 部品 | リクエスト | Form | hidden 項目 | 行の指定 |
|---|---|---|---|---|---|
| UIC-add-category.confirm.03-form | フォーム | POST /category/add-category |  | name, flow, from |  |

## Form

| ID | クラス | プロパティ | Java の型 | バリデーション | 入力パラメータ |
|---|---|---|---|---|---|
| FFD-add-category.name | AddCategoryForm | name | String | @NotNull, @Size(min = 1, max = 100), @Pattern(regexp = "^[^\r\n]*$") | カテゴリ名 |
