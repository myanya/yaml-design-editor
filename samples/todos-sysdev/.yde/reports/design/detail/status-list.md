<!-- 生成物（レポート detail-status-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】状態チェック設計一覧

状態の型は、基本設計のライフサイクル 1 つにつき Java の enum 1 つです。定数は状態、判定メソッドは状態グループから作ります。初期状態と終了状態は定数名です。

## 状態の型の一覧

{#if types.rows}
| ID |{#each types.columns} {label:cell} |{/each}
|---|{#each types.columns}---|{/each}
{#each types.rows}
| [{id}](status/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if types.none}
なし
{/if}
