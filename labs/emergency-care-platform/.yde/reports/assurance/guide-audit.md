# 別紙5の指示・注記・画面例の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

全4ページを43監査項目に整理しました。受入条件への対応28、一部対応・判断待ち3、例・推奨・実証の文脈12です。監査単位の件数であり、全UI部品数や実装の充足率ではありません。[照合記録](../assurance/decisions/DEC-31.yaml)に範囲を残しています。

登録後の編集禁止・電話での訂正伝達・可否回答の参考利用・利用不能時の切替・手動更新・取得困難な任意項目の省略を6仕様へ追加しました。追加分は未充足5・保留1の未実行です。ガイドの既知条件「一から入力し直す」は再起動仕様へ反映しましたが、[再起動の未指定条件](../assurance/decisions/DEC-28.yaml)と[通常手順への切替](../assurance/decisions/DEC-32.yaml)は判断待ちです。

操作・注意と、画面/端末の例・推奨・実証の参加者/連絡先を分けます。画面内の値・選択表示・件数を、固定初期値・全選択肢・臨床基準に転用しません。旧年代の画面例から変更後の年齢仕様を戻さず、ホームボタンの操作例を全端末へ強制しません。問い合わせ先へ連絡は送っていません。

共通の表題・役割・表裏・著作権表示はページの文脈として保持します。抜粋は折返し・空白を整え、「／」で複数箇所を区切っています。実装・人による訓練・端末操作の確認は別の判定です。

## 一覧

| 監査項目 | PDFページ | 対象役割 | 表裏 | 種類 | 処置 | 位置 |
|---|---|---|---|---|---|---|
{#each rows}
| [{id}](../catalog/guide-audit/{id}.yaml) | {pdfPage} | {audience} | {face} | {kind} | {disposition} | {location} |
{/each}

## ガイドの記載と対応理由

{#each rows}
### {id} {title}

出典: [{source}](../catalog/fragments/{source}.yaml)

抜粋: {excerpt}

指示・例の解釈: {interpretation}

対応する末端仕様:{#each specifications} [{id}](../catalog/specifications/{id}.yaml){/each}

残る判断:{#each decisions} [{id}](../assurance/decisions/{id}.yaml){/each}

担当: {owner}

次の確認: {nextAction}
{/each}

## 対応先の受入条件と実装・運用の判定

取り込み対応と充足・実行状態は別です。YAMLの構造検査を人による未実施計画の実績へ転用しません。

| 監査項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each matches}
| [{context}](../catalog/guide-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}
