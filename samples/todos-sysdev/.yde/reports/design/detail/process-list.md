<!-- 生成物（レポート detail-process-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】処理設計一覧

処理は、基本設計のアクション 1 つにつき Service のメソッド 1 つです。1 つの処理は 1 トランザクションで、ステップ（検索・採番・チェック・登録・更新・削除）を順に実行します。確認メソッドは、DB を更新せずに入力をチェックするメソッドです。

## 処理の一覧

{#if processes.rows}
| ID |{#each processes.columns} {label:cell} |{/each}
|---|{#each processes.columns}---|{/each}
{#each processes.rows}
| [{id}](processes/{name}.md) |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if processes.none}
なし
{/if}
