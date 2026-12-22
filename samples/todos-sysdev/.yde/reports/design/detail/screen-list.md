<!-- 生成物（レポート detail-screen-list-md）: 手で直さず、詳細設計のレコードかレポートの定義（.yde/reports/design/detail/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【詳細設計】画面設計一覧

画面は、基本設計の画面 1 つにつき 1 つです。一覧画面・詳細画面はテンプレート 1 枚、アクション画面は入力画面と確認画面のテンプレート（入力が無い操作は確認画面だけ）を持ちます。読み出しは、詳細画面が 1 件を取得する Mapper のメソッドで、処理は、アクション画面が確定したときに呼ぶ Service のメソッドです。

## 画面の一覧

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
