<!-- 生成物（レポート detail-access-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計書: {mapper.label:cell}

[【詳細設計】テーブルアクセス設計一覧](../table-access.md) ／ 設計項目ID `{mapper.id}`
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
