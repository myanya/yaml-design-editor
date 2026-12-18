<!-- 生成物（レポート detail-table-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブル設計一覧

論理名・テーブル区分・生成元は、基本設計のエンティティと項目の名称です。主テーブルはエンティティ 1 つ、明細テーブルは配列・マップの項目 1 つから作ります。

## テーブル一覧

{#if tables.rows}
| ID |{#each tables.columns} {label:cell} |{/each}
|---|{#each tables.columns}---|{/each}
{#each tables.rows}
| [{id}](tables/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if tables.none}
なし
{/if}
