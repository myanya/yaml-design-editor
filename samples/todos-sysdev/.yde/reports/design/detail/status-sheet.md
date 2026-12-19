<!-- 生成物（レポート detail-status-sheet-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】状態チェック設計書: {type.label:cell}

[【詳細設計】状態チェック設計一覧](../status.md) ／ 設計項目ID `{type.id}`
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
