<!-- 生成物（レポート basic-action-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】アクション定義書: {action.label:cell}

[【基本設計】アクション定義一覧](../actions.md) ／ 設計項目ID `{action.id}`

## 概要

{#if overview.rows}
| ID |{#each overview.columns} {label:cell} |{/each}
|---|{#each overview.columns}---|{/each}
{#each overview.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if overview.none}
なし
{/if}

## 状態遷移

{#if transition.rows}
| ID |{#each transition.columns} {label:cell} |{/each}
|---|{#each transition.columns}---|{/each}
{#each transition.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if transition.none}
なし
{/if}

## 入力パラメータ

{#if inputs.rows}
| ID |{#each inputs.columns} {label:cell} |{/each}
|---|{#each inputs.columns}---|{/each}
{#each inputs.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if inputs.none}
なし
{/if}

## 前提条件

{#if preconditions.rows}
| ID |{#each preconditions.columns} {label:cell} |{/each}
|---|{#each preconditions.columns}---|{/each}
{#each preconditions.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if preconditions.none}
なし
{/if}

## データ更新

{#if effects.rows}
| ID |{#each effects.columns} {label:cell} |{/each}
|---|{#each effects.columns}---|{/each}
{#each effects.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if effects.none}
なし
{/if}

## データ制約チェック

{#if checks.rows}
| ID |{#each checks.columns} {label:cell} |{/each}
|---|{#each checks.columns}---|{/each}
{#each checks.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if checks.none}
なし
{/if}

## エラーケース

{#if errors.rows}
| ID |{#each errors.columns} {label:cell} |{/each}
|---|{#each errors.columns}---|{/each}
{#each errors.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if errors.none}
なし
{/if}
