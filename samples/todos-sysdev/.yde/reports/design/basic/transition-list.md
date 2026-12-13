<!-- 生成物（レポート basic-transition-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面遷移定義一覧

## ドメイン一覧

{#if domains.rows}
| ID |{#each domains.columns} {label:cell} |{/each}
|---|{#each domains.columns}---|{/each}
{#each domains.rows}
| [{id}](transitions/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if domains.none}
なし
{/if}

## 画面遷移一覧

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
