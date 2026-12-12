<!-- 生成物（レポート basic-action-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義一覧

## アクション一覧

{#if actions.rows}
| ID |{#each actions.columns} {label:cell} |{/each}
|---|{#each actions.columns}---|{/each}
{#each actions.rows}
| [{id}](actions/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if actions.none}
なし
{/if}
