<!-- 生成物（レポート basic-query-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義一覧

検索対象・固定条件・入力条件・ソート順は、「検索対象のうち、固定条件と入力条件を満たすレコードを、ソート順で取得する」と読みます（条件が空欄なら、検索対象のすべてのレコード）。項目と選択肢の値は名称で書きます。入力条件の「:名前」は画面の検索項目の入力値で、未入力なら、その条件は適用しません。

## 検索条件一覧

{#if queries.rows}
| ID |{#each queries.columns} {label:cell} |{/each}
|---|{#each queries.columns}---|{/each}
{#each queries.rows}
| [{id}](queries/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if queries.none}
なし
{/if}
