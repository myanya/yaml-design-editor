<!-- 生成物（レポート detail-access-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計書: CategoryMapper

[【詳細設計】テーブルアクセス設計一覧](../table-access.md) ／ 設計項目ID `ACC-category`

## 概要

| ID | Mapper 名 | 名前 | 生成元 | テーブル | メソッド数 |
|---|---|---|---|---|---|
| ACC-category | CategoryMapper | カテゴリのテーブルアクセス | エンティティ「カテゴリ」 | category | 8 |

## メソッド一覧

| ID | メソッド名 | 処理種別 | テーブル | 呼び出し元 |
|---|---|---|---|---|
| MTH-category.findDetail | findDetail | 検索 | category | 画面「カテゴリ詳細」 |
| MTH-category.selectAll | selectAll | 検索 | category | エンティティ「カテゴリ」 |
| MTH-category.selectTodoDashboardCategories | selectTodoDashboardCategories | 集計 | category | 検索条件「カテゴリ別の状況」 |
| MTH-category.countTodoDashboardCategories | countTodoDashboardCategories | 件数取得 | category | 検索条件「カテゴリ別の状況」 |
| MTH-category.selectTodoDashboardCategoriesMaster | selectTodoDashboardCategoriesMaster | 検索 | category | 検索条件「カテゴリ一覧」 |
| MTH-category.countTodoDashboardCategoriesMaster | countTodoDashboardCategoriesMaster | 件数取得 | category | 検索条件「カテゴリ一覧」 |
| MTH-category.insert | insert | 登録 | category | アクション「カテゴリを追加する」 |
| MTH-category.maxId | maxId | 最大値取得 | category | アクション「カテゴリを追加する」 |

## 検索系メソッド

| ID | メソッド名 | 処理種別 | 取得カラム | 結合するテーブル | 検索条件（すべて AND） | ソート順 | 同時に取得する明細 | 名称を取得する参照 | 補足 |
|---|---|---|---|---|---|---|---|---|---|
| MTH-category.findDetail | findDetail | 検索 | 全カラム |  | id = :id |  |  |  |  |
| MTH-category.selectAll | selectAll | 検索 | id, name |  |  | id |  |  |  |
| MTH-category.selectTodoDashboardCategories | selectTodoDashboardCategories | 集計 | todo の件数（category.id × todo.status ごと） |  |  | id |  |  |  |
| MTH-category.countTodoDashboardCategories | countTodoDashboardCategories | 件数取得 | 件数 |  |  |  |  |  |  |
| MTH-category.selectTodoDashboardCategoriesMaster | selectTodoDashboardCategoriesMaster | 検索 | id, name, TODOの数（計算値） |  |  | id |  |  |  |
| MTH-category.countTodoDashboardCategoriesMaster | countTodoDashboardCategoriesMaster | 件数取得 | 件数 |  | selectTodoDashboardCategoriesMaster と同じ |  |  |  |  |
| MTH-category.maxId | maxId | 最大値取得 | id の最大値 |  | id LIKE 'CAT-%' |  |  |  | 採番（'CAT-' + 3 桁の連番） |

## 更新系メソッド

| ID | メソッド名 | 処理種別 | テーブル | 更新カラム | 更新条件（すべて AND） |
|---|---|---|---|---|---|
| MTH-category.insert | insert | 登録 | category | 全カラム |  |
