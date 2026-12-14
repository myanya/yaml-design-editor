<!-- 生成物（レポート basic-rule-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】データ制約定義一覧

対象・前提・条件は、「対象の各要素について、前提 ⇒ 条件」と読みます（前提が空欄なら、対象のすべての要素）。項目と選択肢の値は名称で書きます。

## データ制約一覧

{#if rules.rows}
| ID |{#each rules.columns} {label:cell} |{/each}
|---|{#each rules.columns}---|{/each}
{#each rules.rows}
| [{id}](rules/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if rules.none}
なし
{/if}
