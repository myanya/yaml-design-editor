"""検証時のモデル・初期データ・検証スクリプト・原資料の版が現在も一致するか調べる。"""
from pathlib import Path
import hashlib
import json
import sys
from verify import ROOT, model_hash, catalog_hash, text_hash

path = Path(sys.argv[1]) if len(sys.argv) > 1 else ROOT / 'assurance/evidence/expansion-01.json'
record = json.loads(path.read_text(encoding='utf-8'))
checks = {
    'modelHash': model_hash(),
    'catalogHash': catalog_hash(),
    'verificationHash': text_hash(ROOT / 'scripts/verify.py'),
    'sourcesHash': text_hash(ROOT / 'sources/download-manifest.json'),
}
stale = [key for key, value in checks.items() if record.get(key) != value]
for source in json.loads((ROOT / 'sources/download-manifest.json').read_text(encoding='utf-8-sig')):
    if hashlib.sha256((ROOT / source['localPath']).read_bytes()).hexdigest() != source['sha256']:
        stale.append(source['id'])
if record.get('result') != 'passed':
    stale.append('result')
if stale:
    raise SystemExit('証跡を現在の充足根拠として使えません。再評価が必要です: ' + ', '.join(stale))
print('モデル・初期データ・カタログ・検証スクリプト・原資料は記録した検証時の版と一致しています。')
