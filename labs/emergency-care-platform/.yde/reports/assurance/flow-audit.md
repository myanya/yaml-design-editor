# 別紙2の業務フロー・図注の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

3ページを41監査項目に分け、33項目を受入条件へ対応づけました。実搬送との接点1項目は一部対応・解釈待ち、出動・架電・受電の3項目はシステム外、4項目は図の記法・文脈として保持しています。監査項目数は図のノード・矢印数や実装の充足率ではありません。

電話での患者番号照合と実搬送への引き継ぎを追加仕様にし、未充足・保留の未実行で管理します。[照合記録](../assurance/decisions/DEC-29.yaml)と[運用の判断待ち](../assurance/decisions/DEC-30.yaml)から範囲と残作業を確認できます。

原業務IDは複数ページに再掲されます。監査IDはこの台帳の識別子で、原図のノードIDではありません。抜粋中の「／」は複数ラベルの区切りとして追加し、折返し・空白を整えています。線の解釈は抜粋と別に記録します。修正不要の終了円を患者の終端状態とみなさず、確定状態を実搬送の開始・完了と同一視しません。

## 一覧

| 監査項目 | PDFページ | 種類 | 処置 | 図中の位置 |
|---|---|---|---|---|
{#each rows}
| [{id}](../catalog/flow-audit/{id}.yaml) | {pdfPage} | {kind} | {disposition} | {location} |
{/each}

## 図中の記載と対応理由

{#each rows}
### {id} {title}

出典: [{source}](../catalog/fragments/{source}.yaml) ／ 原業務ID:{#each originalIds} {id}{/each}

原ラベル・本文の抜粋: {excerpt}

線・分岐・注記の解釈: {interpretation}

対応する末端仕様:{#each specifications} [{id}](../catalog/specifications/{id}.yaml){/each}

残る判断:{#each decisions} [{id}](../assurance/decisions/{id}.yaml){/each}

担当: {owner}

次の確認: {nextAction}
{/each}

## 対応先の受入条件と実装・運用の判定

取り込みの対応と判定は別です。YAML台帳の構造検証を、実通話・実搬送や未実施の訓練の証跡にしません。

| 監査項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each matches}
| [{context}](../catalog/flow-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}
