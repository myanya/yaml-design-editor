<!-- 生成物（レポート detail-table-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計書: {table.label:cell}

[【詳細設計】テーブル設計一覧](../tables.md) ／ 設計項目ID `{table.id}`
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
