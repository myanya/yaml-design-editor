<!-- 生成物（レポート basic-entity-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エンティティ定義一覧

## エンティティ一覧

{#if entities.rows}
| ID | 名称 | ドメイン | 区分 | 親エンティティ | 項目の数 | アクションの数 | 説明 |
|---|---|---|---|---|---|---|---|
{#each entities.rows}
| [{id}](entities/{name}.md) | {label:cell} | {#each domains}{v:cell}{#if more}, {/if}{/each} | {entityClass:cell} | {parent:cell} | {fieldCount:cell} | {operationCount:cell} | {description:cell} |
{/each}
{/if}
{#if entities.none}
なし
{/if}
