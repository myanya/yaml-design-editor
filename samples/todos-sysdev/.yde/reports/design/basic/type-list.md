<!-- 生成物（レポート basic-type-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】型定義一覧

型名は業務モデルの型の名前で、エンティティ定義書の項目の「型」と同じです。選択肢は「名称（値）」、項目は「名称（キー）」で書きます。

## 論理型

{#if types.rows}
| ID |{#each types.columns} {label:cell} |{/each}
|---|{#each types.columns}---|{/each}
{#each types.rows}
| {id:cell} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if types.none}
なし
{/if}
