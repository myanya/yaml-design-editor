# 検証内容の一覧

この文書はYDEの検証スイート・手順のビューから生成しています。直接編集しません。
入力・期待値の原本はリンク先のYAMLです。期待値数は比較の数であり、網羅率や仕様の一致率ではありません。
初期検証、拒否時の無変更、生成ファイルの一致、原資料と版の照合は共通ランナーでも確認します。

## スイート

| スイート | 手順数 | 確認範囲と限界 |
|---|---:|---|
{#each suites}
| {id} {title} | {values.手順数} | {values.確認範囲と限界} |
{/each}

## 具体的な検証

| 手順 | YDE命令 | 期待値数 | 拒否理由 | 移行元 |
|---|---|---:|---|---|
{#each steps}
| [{id} {title}](../{values.原本}) | {values.YDE命令} | {values.期待値数} | {values.拒否理由} | {values.移行元} |
{/each}

## YDE標準の状態遷移検証

原本は[状態遷移シナリオ](../assurance/behavior/care.yaml)です。各ケースを同じ初期データから独立に計画します。
登録の入口はGAP-08として残し、業務スイートで初期状態・履歴を確認します。

| ケース | 操作 | 受け手 | 前の状態 | 後の状態 | 期待判定 |
|---|---|---|---|---|---|
{#each lifecycles}
| {id} | {values.操作} | {values.受け手} | {values.前の状態} | {values.後の状態} | {values.期待判定} |
{/each}

## 検証処理の負例

原本は[共通ランナーの負例](../assurance/tests/runner-probes.yaml)です。全実行時に、意図した失敗が記録されることを確認します。

| 負例 | 期待する失敗理由 |
|---|---|
{#each probes}
| {id} {title} | {values.期待する失敗理由} |
{/each}

## 人による確認計画（未実施）

自動テストは計画の構造と参照を検証します。以下の操作や訓練を実施した記録ではありません。

{#each reviews}

### {id} {title}

[確認計画の原本](../assurance/reviews/{id}.yaml) / [対象仕様](../catalog/specifications/{values.対象仕様}.yaml) / [差異と確認先](../assurance/gaps/{values.差異と確認先}.yaml)

- 確認する人: {values.確認する人}
- 実施前の合意: {values.対象環境と実施前の合意}
- 初期条件: {values.初期条件}
- 操作・確認手順: {values.操作・確認手順}
- 期待結果: {values.期待結果}
- 残す証跡: {values.残す証跡}
- 限界: {values.確認範囲の限界}
{/each}
