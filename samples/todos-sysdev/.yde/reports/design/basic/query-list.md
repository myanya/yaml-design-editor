<!-- 生成物（レポート basic-query-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】検索条件定義一覧

対象・条件・絞り込み・並び順は、「対象の各要素のうち、条件と絞り込みを満たすものを、並び順で読む」と読みます（条件が空欄なら、対象のすべての要素）。項目と選択肢の値は名称で書き、今日は基準日です。絞り込みの「:名前」は画面の絞り込みの入力で、入力が空なら、その条件は外します。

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
