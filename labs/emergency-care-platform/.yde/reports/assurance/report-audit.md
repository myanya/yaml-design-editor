# 報告書第4章の現状・将来案の照合

YAML原本とYDEのビューから生成しています。直接編集しません。

対象は実証報告書の第4章（PDF・紙面43〜49ページ）。59監査項目を現行条件への対応3、詳細判断待ち1、将来案37、観察・参考18に整理しました。[照合記録](../assurance/decisions/DEC-33.yaml)に範囲を残しています。全49ページの照合完了や実装充足率ではありません。

「本実証事業の状況」と「将来的な目指す姿・対応方針」、表の検討課題・対応方針・将来像を分けます。登録後修正・AI入力・他システム連携は未採用です。比較する仕様への参照は採用や充足の根拠ではありません。将来案の採用時は変更を別途合意します。

無操作24時間後の再認証をSPEC-R158、救急隊による受入確定登録の禁止をSPEC-R159に追加しました。両方とも未充足・未実行です。無操作の定義・判定契機等は[DEC-34](../assurance/decisions/DEC-34.yaml)に残し、未充足・未実行です。既存154判定は維持し、156末端仕様・84未実施確認計画を管理します。端末ロックの未指定の時間、画像10分・患者情報の公開48時間とは別条件です。

抜粋は折返し・空白を整え、離れた箇所を「／」で区切っています。共通の章名・著作権表示はページの文脈です。実証の参加規模29隊を仕様書案の想定35隊へ上書きしません。画面の認証値・製品・機器の例や図の病院数を実行データ・採用製品・制約へ変換しません。

## 一覧

| 監査項目 | PDFページ | 種類 | 処置 | 左右・表の欄・図注 |
|---|---|---|---|---|
{#each rows}
| [{id}](../catalog/report-audit/{id}.yaml) | {pdfPage} | {kind} | {disposition} | {part} |
{/each}

## 記載と処置理由

{#each rows}
### {id} {title}

出典: [{source}](../catalog/fragments/{source}.yaml) — {location}

抜粋: {excerpt}

解釈: {interpretation}

対応する現行の末端仕様:{#each specifications} [{id}](../catalog/specifications/{id}.yaml){/each}

比較する仕様（採用ではない）:{#each relatedSpecifications} [{id}](../catalog/specifications/{id}.yaml){/each}

将来案の目録:{#each proposalGroup} [{id}](../catalog/specifications/{id}.yaml){/each}

残る判断:{#each decisions} [{id}](../assurance/decisions/{id}.yaml){/each}

担当: {owner}

次の確認: {nextAction}
{/each}

## 現行条件の受入条件と実装判定

取り込み対応と充足・実行状態は別です。将来案や比較の参照はこの表へ含めません。

| 監査項目 | 仕様 | 受入条件 | 評価 | 判定 | 実行済み |
|---|---|---|---|---|---|
{#each matches}
| [{context}](../catalog/report-audit/{context}.yaml) | [{spec}](../catalog/specifications/{spec}.yaml) | {acceptance} | [{assessment}](../assurance/assessments/{assessment}.yaml) | {result} | {executed} |
{/each}
