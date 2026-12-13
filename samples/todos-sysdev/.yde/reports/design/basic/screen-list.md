<!-- 生成物（レポート basic-screen-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】画面定義一覧

## 画面一覧

{#if screens.rows}
| ID |{#each screens.columns} {label:cell} |{/each}
|---|{#each screens.columns}---|{/each}
{#each screens.rows}
| [{id}](screens/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if screens.none}
なし
{/if}
