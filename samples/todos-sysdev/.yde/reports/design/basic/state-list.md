<!-- 生成物（レポート basic-state-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】状態遷移定義一覧

## ライフサイクル一覧

{#if lifecycles.rows}
| ID |{#each lifecycles.columns} {label:cell} |{/each}
|---|{#each lifecycles.columns}---|{/each}
{#each lifecycles.rows}
| [{id}](states/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if lifecycles.none}
なし
{/if}

## 状態遷移一覧

{#if transitions.rows}
| ID |{#each transitions.columns} {label:cell} |{/each}
|---|{#each transitions.columns}---|{/each}
{#each transitions.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if transitions.none}
なし
{/if}
