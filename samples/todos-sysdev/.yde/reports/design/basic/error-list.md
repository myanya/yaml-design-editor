<!-- 生成物（レポート basic-error-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エラー定義一覧

エラーケースの原因は、原因の種類ごとに、データ制約・エンティティ・項目・画面なら名称、前提条件ならキー、遷移元状態ならこのアクションを実行できる状態です。1 つのアクションのエラーケースは、アクション定義書にもあります。

## エラー種別

{#if kinds.rows}
| ID |{#each kinds.columns} {label:cell} |{/each}
|---|{#each kinds.columns}---|{/each}
{#each kinds.rows}
| {id:cell} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if kinds.none}
なし
{/if}

## エラーケース

{#if errors.rows}
| ID |{#each errors.columns} {label:cell} |{/each}
|---|{#each errors.columns}---|{/each}
{#each errors.rows}
| {id:cell} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if errors.none}
なし
{/if}
