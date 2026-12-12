<!-- 生成物（レポート basic-domain-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】ドメイン定義書: {domain.label:cell}

[【基本設計】ドメイン定義一覧](../domains.md) ／ 設計項目ID `{domain.id}`

## 概要

| 項目 | 値 |
|---|---|
| 名称 | {domain.label:cell} |
| 説明 | {domain.description:cell} |

## エンティティ

{#if entities.rows}
| ID | 名称 | 区分 | 親エンティティ | 説明 |
|---|---|---|---|---|
{#each entities.rows}
| [{id}](../entities/{name}.md) | {label:cell} | {entityClass:cell} | {parent:cell} | {description:cell} |
{/each}
{/if}
{#if entities.none}
なし
{/if}

## 関連（このドメインからの参照）

{#if relations.rows}
| ID | 参照元エンティティ | 参照項目 | 参照先エンティティ | 多重度 | 参照先ドメイン |
|---|---|---|---|---|---|
{#each relations.rows}
| {id} | {owner:cell} | {field:cell} | {#each targets}{v:cell}{#if more}, {/if}{/each} | {count:cell} | {#each targetDomains}{v:cell}{#if more}, {/if}{/each} |
{/each}
{/if}
{#if relations.none}
なし
{/if}

## 関連（ほかのドメインからの参照）

{#if incoming.rows}
| ID | 参照元ドメイン | 参照元エンティティ | 参照項目 | 参照先エンティティ | 多重度 |
|---|---|---|---|---|---|
{#each incoming.rows}
| {id} | {ownerDomain:cell} | {owner:cell} | {field:cell} | {target:cell} | {count:cell} |
{/each}
{/if}
{#if incoming.none}
なし
{/if}

## 状態遷移

{#if transitions.rows}
| ID | エンティティ | アクション | 遷移元状態 | 遷移先状態 |
|---|---|---|---|---|
{#each transitions.rows}
| {id} | {entity:cell} | {operation:cell} | {#each from}{v:cell}{#if more}, {/if}{/each} | {to:cell} |
{/each}
{/if}
{#if transitions.none}
なし
{/if}

## アクション

{#if operations.rows}
| ID | 名称 | エンティティ | 遷移先状態 | 説明 |
|---|---|---|---|---|
{#each operations.rows}
| [{id}](../actions/{name}.md) | {label:cell} | {entity:cell} | {to:cell} | {description:cell} |
{/each}
{/if}
{#if operations.none}
なし
{/if}

## データ制約

{#if rules.rows}
| ID | 名称 | エンティティ | 重大度 | エラーメッセージ |
|---|---|---|---|---|
{#each rules.rows}
| {id} | {label:cell} | {entity:cell} | {level:cell} | {message:cell} |
{/each}
{/if}
{#if rules.none}
なし
{/if}
