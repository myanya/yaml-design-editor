<!-- 生成物（レポート basic-screen-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義書: {screen.label:cell}

[【基本設計】画面定義一覧](../screens.md) ／ 設計項目ID `{screen.id}`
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
