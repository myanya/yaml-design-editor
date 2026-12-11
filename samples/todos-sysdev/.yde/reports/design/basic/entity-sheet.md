<!-- 生成物（レポート basic-entity-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】エンティティ定義書: {entity.label:cell}

[【基本設計】エンティティ定義一覧](../entities.md) ／ 設計項目ID `{entity.id}`

## 概要

{#if overview.rows}
| ID | 名称 | ドメイン | 区分 | 親エンティティ | 項目の数 | アクションの数 | 説明 |
|---|---|---|---|---|---|---|---|
{#each overview.rows}
| {id} | {label:cell} | {#each domains}{v:cell}{#if more}, {/if}{/each} | {entityClass:cell} | {parent:cell} | {fieldCount:cell} | {operationCount:cell} | {description:cell} |
{/each}
{/if}
{#if overview.none}
なし
{/if}

## ID の採番

{#if numbering.rows}
| 項目 | 値 |
|---|---|
{#each numbering.rows}
| {name} | {#each vs}{v:cell}{#if more}, {/if}{/each} |
{/each}
{/if}
{#if numbering.none}
なし
{/if}

## 項目

{#if items.rows}
| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
{#each items.rows}
| {id} | {seq:cell} | {label:cell} | {key:cell} | {type:cell} | {required:cell} | {#each range}{v:cell}{#if more}, {/if}{/each} | {#each default}{v:cell}{#if more}, {/if}{/each} | {description:cell} |
{/each}
{/if}
{#if items.none}
なし
{/if}

## 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

{#if crud.rows}
| ID |{#each crud.columns} {label:cell} |{/each}
|---|{#each crud.columns}---|{/each}
{#each crud.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if crud.none}
なし
{/if}

## 子要素 × アクション（C＝追加する・U＝更新する・D＝削除する）

{#if children.rows}
| ID |{#each children.columns} {label:cell} |{/each}
|---|{#each children.columns}---|{/each}
{#each children.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if children.none}
なし
{/if}
{#each childSections}

## 子要素: {label:cell}
{#if childEntity}

エンティティ [{childEntity.id}]({childEntity.name}.md) の項目です（詳しくは、そのエンティティ定義書）。
{/if}

### 項目

{#if childItems.rows}
| ID | 項番 | 名称 | 項目 | 型 | 必須 | 値の範囲 | 初期値 | 説明 |
|---|---|---|---|---|---|---|---|---|
{#each childItems.rows}
| {id} | {seq:cell} | {label:cell} | {key:cell} | {type:cell} | {required:cell} | {#each range}{v:cell}{#if more}, {/if}{/each} | {#each default}{v:cell}{#if more}, {/if}{/each} | {description:cell} |
{/each}
{/if}
{#if childItems.none}
なし
{/if}

### 項目 × アクション（C＝追加する・U＝更新する・D＝削除する）

{#if childCrud.rows}
| ID |{#each childCrud.columns} {label:cell} |{/each}
|---|{#each childCrud.columns}---|{/each}
{#each childCrud.rows}
| {id} |{#each cells} {#each vs}{v:cell}{#if more}, {/if}{/each} |{/each}
{/each}
{/if}
{#if childCrud.none}
なし
{/if}
{/each}
