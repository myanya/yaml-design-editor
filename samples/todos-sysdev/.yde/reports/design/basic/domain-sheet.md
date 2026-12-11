<!-- 生成物（レポート basic-domain-sheet-md）: 手で直さず、基本設計のレコードかレポートの定義（.yde/reports/design/basic/）を直して、python3 samples/todos-sysdev/scripts/design-docs.py --apply で作り直します。 -->
# 【基本設計】ドメイン定義書: {domain.label:cell}

[【基本設計】ドメイン定義一覧](../domains.md) ／ 設計項目ID `{domain.id}`

## 概要

| 項目 | 値 |
|---|---|
| 名称 | {domain.label:cell} |
| 説明 | {domain.description:cell} |

## エンティティ（親エンティティは保有の関係）

{#if entities.rows}
| ID | 名称 | 区分 | 親エンティティ | 説明 |
|---|---|---|---|---|
{#each entities.rows}
| {id} | {label:cell} | {entityClass:cell} | {parent:cell} | {description:cell} |
{/each}
{/if}
{#if entities.none}
なし
{/if}

## 関連（このドメインのエンティティが持つ参照）

{#if relations.rows}
| ID | 持つ側 | 項目 | 参照先 | いくつ | 参照先のドメイン |
|---|---|---|---|---|---|
{#each relations.rows}
| {id} | {owner:cell} | {field:cell} | {#each targets}{v:cell}{#if more}, {/if}{/each} | {count:cell} | {#each targetDomains}{v:cell}{#if more}, {/if}{/each} |
{/each}
{/if}
{#if relations.none}
なし
{/if}

## 関連（ほかのドメインから指される参照）

{#if incoming.rows}
| ID | 持つ側のドメイン | 持つ側 | 項目 | 参照先 | いくつ |
|---|---|---|---|---|---|
{#each incoming.rows}
| {id} | {ownerDomain:cell} | {owner:cell} | {field:cell} | {target:cell} | {count:cell} |
{/each}
{/if}
{#if incoming.none}
なし
{/if}

## 状態の流れ（はじまりと遷移）

{#if transitions.rows}
| ID | エンティティ | 操作 | できる状態 | 移り先の状態 |
|---|---|---|---|---|
{#each transitions.rows}
| {id} | {entity:cell} | {operation:cell} | {#each from}{v:cell}{#if more}, {/if}{/each} | {to:cell} |
{/each}
{/if}
{#if transitions.none}
なし
{/if}

## 操作

{#if operations.rows}
| ID | 名称 | エンティティ | 移り先の状態 | 説明 |
|---|---|---|---|---|
{#each operations.rows}
| {id} | {label:cell} | {entity:cell} | {to:cell} | {description:cell} |
{/each}
{/if}
{#if operations.none}
なし
{/if}

## データ制約

{#if rules.rows}
| ID | 名称 | エンティティ | 厳しさ | 違反したときの文 |
|---|---|---|---|---|
{#each rules.rows}
| {id} | {label:cell} | {entity:cell} | {level:cell} | {message:cell} |
{/each}
{/if}
{#if rules.none}
なし
{/if}
