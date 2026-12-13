<!-- 生成物（レポート basic-state-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】状態遷移定義書: {lifecycle.label:cell}

[【基本設計】状態遷移定義一覧](../states.md) ／ 設計項目ID `{lifecycle.id}`
{#each sections}

## {label:cell}

{#if rows}
| ID |{#each columns} {label:cell} |{/each}
|---|{#each columns}---|{/each}
{#each rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if none}
なし
{/if}
{/each}
