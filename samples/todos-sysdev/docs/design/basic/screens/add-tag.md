<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: タグを追加する

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `SCR-add-tag`

## 概要

| ID | 名称 | 画面種別 | HTTP メソッド | URL | エンティティ | アクション | 説明 |
|---|---|---|---|---|---|---|---|
| SCR-add-tag | タグを追加する | アクション画面 |  |  | タグ | タグを追加する |  |
| SCR-add-tag.input | タグを追加する（入力） | 入力画面 | GET | /tag/add-tag | タグ | タグを追加する |  |
| SCR-add-tag.confirm | タグを追加する（確認） | 確認画面 | POST | /tag/add-tag/confirm | タグ | タグを追加する |  |

## 入力画面の入力項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-tag.name | タグ名 | name | 一行の文 | ● |

## 確認画面の表示項目

| ID | 名称 | キー | 型 | 必須 |
|---|---|---|---|---|
| PRM-add-tag.name | タグ名 | name | 一行の文 | ● |

## 画面遷移

| ID | 遷移元画面 | トリガー | コンポーネント | 遷移先画面 | 完了通知 |
|---|---|---|---|---|---|
| NAV-add-tag.input.submit | タグを追加する（入力） | 送信 |  | タグを追加する（確認） |  |
| NAV-add-tag.confirm.back | タグを追加する（確認） | 戻る |  | タグを追加する（入力） |  |
| NAV-add-tag.confirm.execute | タグを追加する（確認） | 確定 |  | 遷移元画面 | タグを追加しました（{id}） |
