<!-- 生成物（レポート basic-message-list-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】メッセージ定義一覧

エラーと通知のメッセージは、メッセージキーで参照します。生成元は、生成元の種類ごとに、データ制約・アクション・エンティティ・項目なら名称、前提条件ならキー、遷移元状態ならこのアクションを実行できる状態です。バリデーションメッセージはメッセージキーを持たず、アクション・入力パラメータ・チェック種別で決まります。

## プレースホルダ

{#each holes}
- {v}
{/each}

## エラーと通知のメッセージ

{#if keyed.rows}
| ID |{#each keyed.columns} {label:cell} |{/each}
|---|{#each keyed.columns}---|{/each}
{#each keyed.rows}
| {id:cell} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if keyed.none}
なし
{/if}

## バリデーションメッセージ

{#if validations.rows}
| ID |{#each validations.columns} {label:cell} |{/each}
|---|{#each validations.columns}---|{/each}
{#each validations.rows}
| {id:cell} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if validations.none}
なし
{/if}
