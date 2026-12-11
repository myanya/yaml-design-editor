<!-- 生成物（レポート basic-domain-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】ドメイン定義一覧

## ドメイン一覧

{#if domains.rows}
| ID | 名称 | 説明 | エンティティの数 | アクションの数 |
|---|---|---|---|---|
{#each domains.rows}
| [{id}](domains/{name}.md) | {label:cell} | {description:cell} | {entityCount:cell} | {operationCount:cell} |
{/each}
{/if}
{#if domains.none}
なし
{/if}
