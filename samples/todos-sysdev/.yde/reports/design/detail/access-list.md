<!-- 生成物（レポート detail-access-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】テーブルアクセス設計一覧

Mapper はエンティティ 1 つにつき 1 つで、そのエンティティのテーブル（主テーブルと明細テーブル）を読み書きするメソッドを持ちます。生成元は基本設計のエンティティの名称です。

## Mapper 一覧

{#if mappers.rows}
| ID |{#each mappers.columns} {label:cell} |{/each}
|---|{#each mappers.columns}---|{/each}
{#each mappers.rows}
| [{id}](table-access/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if mappers.none}
なし
{/if}
