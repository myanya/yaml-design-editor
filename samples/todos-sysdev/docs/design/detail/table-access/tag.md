<!-- 生成物（レポート detail-access-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計書: TagMapper

[【詳細設計】テーブルアクセス設計一覧](../table-access.md) ／ 設計項目ID `ACC-tag`

## 概要

| ID | Mapper 名 | 名前 | 生成元 | テーブル | メソッド数 |
|---|---|---|---|---|---|
| ACC-tag | TagMapper | タグのテーブルアクセス | エンティティ「タグ」 | tag | 8 |

## メソッド一覧

| ID | メソッド名 | 処理種別 | テーブル | 呼び出し元 |
|---|---|---|---|---|
| MTH-tag.findDetail | findDetail | 検索 | tag | 画面「タグ詳細」 |
| MTH-tag.selectAll | selectAll | 検索 | tag | エンティティ「タグ」 |
| MTH-tag.selectTodoDashboardTags | selectTodoDashboardTags | 集計 | tag | 検索条件「タグ別の状況」 |
| MTH-tag.countTodoDashboardTags | countTodoDashboardTags | 件数取得 | tag | 検索条件「タグ別の状況」 |
| MTH-tag.selectTodoDashboardTagsMaster | selectTodoDashboardTagsMaster | 検索 | tag | 検索条件「タグ一覧」 |
| MTH-tag.countTodoDashboardTagsMaster | countTodoDashboardTagsMaster | 件数取得 | tag | 検索条件「タグ一覧」 |
| MTH-tag.insert | insert | 登録 | tag | アクション「タグを追加する」 |
| MTH-tag.maxId | maxId | 最大値取得 | tag | アクション「タグを追加する」 |

## 検索系メソッド

| ID | メソッド名 | 処理種別 | 取得カラム | 結合するテーブル | 検索条件（すべて AND） | ソート順 | 同時に取得する明細 | 名称を取得する参照 | 補足 |
|---|---|---|---|---|---|---|---|---|---|
| MTH-tag.findDetail | findDetail | 検索 | 全カラム |  | id = :id |  |  |  |  |
| MTH-tag.selectAll | selectAll | 検索 | id, name |  |  | id |  |  |  |
| MTH-tag.selectTodoDashboardTags | selectTodoDashboardTags | 集計 | todo の件数（tag.id × todo.status ごと） |  |  | id |  |  |  |
| MTH-tag.countTodoDashboardTags | countTodoDashboardTags | 件数取得 | 件数 |  |  |  |  |  |  |
| MTH-tag.selectTodoDashboardTagsMaster | selectTodoDashboardTagsMaster | 検索 | id, name, TODOの数（計算値） |  |  | id |  |  |  |
| MTH-tag.countTodoDashboardTagsMaster | countTodoDashboardTagsMaster | 件数取得 | 件数 |  | selectTodoDashboardTagsMaster と同じ |  |  |  |  |
| MTH-tag.maxId | maxId | 最大値取得 | id の最大値 |  | id LIKE 'TAG-%' |  |  |  | 採番（'TAG-' + 3 桁の連番） |

## 更新系メソッド

| ID | メソッド名 | 処理種別 | テーブル | 更新カラム | 更新条件（すべて AND） |
|---|---|---|---|---|---|
| MTH-tag.insert | insert | 登録 | tag | 全カラム |  |
