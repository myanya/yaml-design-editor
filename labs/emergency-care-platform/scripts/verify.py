"""YDE の操作を作業コピーで実行する受入検証。Python 標準ライブラリだけを使用する。"""
from pathlib import Path
from datetime import datetime
import argparse
import hashlib
import json
import shutil
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[1]
REPO = ROOT.parents[1]


def text_hash(path):
    return hashlib.sha256(path.read_bytes().replace(b'\r\n', b'\n')).hexdigest()


def digest(paths, relative_to):
    h = hashlib.sha256()
    for path in sorted(paths):
        h.update(path.relative_to(relative_to).as_posix().encode())
        h.update(b'\0')
        h.update(path.read_bytes().replace(b'\r\n', b'\n'))
        h.update(b'\0')
    return h.hexdigest()


def model_hash():
    paths = []
    for folder in ['.yde/schemas/business', '.yde/views/business', 'data']:
        paths.extend(p for p in (ROOT / folder).rglob('*') if p.is_file())
    return digest(paths, ROOT)


def catalog_hash():
    paths = []
    for folder in ['catalog', '.yde/schemas/catalog', '.yde/schemas/assurance',
                   '.yde/views/catalog', '.yde/views/assurance', 'assurance/decisions', 'assurance/scenarios']:
        paths.extend(p for p in (ROOT / folder).rglob('*') if p.is_file())
    return digest(paths, ROOT)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    java_home = (REPO / 'cli/build/yde-cli/java-home.txt').read_text().strip()
    java = Path(java_home) / 'bin' / ('java.exe' if __import__('os').name == 'nt' else 'java')
    cli = [str(java), '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8',
           '-cp', str(REPO / 'cli/build/yde-cli/lib/*'), 'dev.toros.yde.cli.MainKt']
    before = model_hash()
    evidence = dict(recordedAt=datetime.now().astimezone().isoformat(timespec='seconds'),
                    modelHash=before,
                    catalogHash=catalog_hash(),
                    sourcesHash=text_hash(ROOT / 'sources/download-manifest.json'),
                    verificationHash=text_hash(Path(__file__)), steps=[])
    scratch = REPO / 'scratchpad/emergency-care-checks'
    scratch.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='run-', dir=scratch) as tmp:
        temp = Path(tmp).resolve()
        if scratch.resolve() not in temp.parents:
            raise RuntimeError('作業用ディレクトリの境界を確認できません。')
        ws = temp / 'workspace'
        shutil.copytree(ROOT, ws, ignore=shutil.ignore_patterns('originals', 'evidence'))
        # file 型の検証に使う原本・既存証跡もコピーする。業務操作の対象にはしない。
        shutil.copytree(ROOT / 'sources/originals', ws / 'sources/originals')
        if (ROOT / 'assurance/evidence').exists():
            shutil.copytree(ROOT / 'assurance/evidence', ws / 'assurance/evidence')

        def call(name, command, *parts, reject=None):
            output = temp / f'{len(evidence["steps"]):03}.json'
            argv = [command, str(ws), *parts, '--format', 'json', '--output-file', str(output)]
            proc = subprocess.run(cli + argv, cwd=REPO, capture_output=True, encoding='utf-8')
            entry = dict(name=name, command=[command, '<作業コピー>', *parts], exitCode=proc.returncode)
            if reject:
                message = proc.stdout + proc.stderr
                failed_result = json.loads(output.read_text(encoding='utf-8-sig')) if output.exists() else {}
                message += json.dumps(failed_result, ensure_ascii=False)
                assert (proc.returncode != 0 or failed_result.get('ok') is False) and reject in message, (name, message)
                entry['rejection'] = message.strip()
                result = None
            else:
                assert proc.returncode == 0 and output.exists(), (name, proc.stdout, proc.stderr)
                result = json.loads(output.read_text(encoding='utf-8-sig'))
                entry['result'] = result
                assert result.get('ok', True), (name, result)
                assert not result.get('schemaErrors', []), (name, result)
                if command in ['view', 'generate']:
                    entry['result'] = dict(sha256=hashlib.sha256(output.read_bytes()).hexdigest(),
                                           rowCount=len(result.get('rows', [])),
                                           entityIds=[e['id'] for e in result.get('entities', [])])
            evidence['steps'].append(entry)
            print(name, flush=True)
            return result

        def action(name, id, target=None, reject=None, **params):
            argv = [id]
            if target:
                argv.extend(['--on', target])
            for key, value in params.items():
                argv.extend(['--param', key + '=' + json.dumps(value, ensure_ascii=False)])
            argv.append('--apply')
            # 拒否された操作がディスクを変えないことも確認する。
            old = digest([p for p in (ws / 'data').rglob('*') if p.is_file()], ws)
            result = call(name, 'action', *argv, reject=reject)
            if reject:
                assert old == digest([p for p in (ws / 'data').rglob('*') if p.is_file()], ws), name
            return result

        def fields(id):
            result = call('保存した値を読む: ' + id, 'entity', 'show', id)
            return {f['key']: f.get('value') for a in result['aspects'] for f in a['fields']}

        def notifications(result):
            created = [n for c in (result.get('changes') or []) for n in c.get('content', {}).get('notifications', [])]
            return created + [op['value'] for c in (result.get('changes') or []) for op in c.get('ops', [])
                    if op.get('op') == 'insert' and op.get('path', '').startswith('notifications[')]

        valid = call('初期ワークスペースの検証', 'validate')
        assert valid['errors'] == 0 and valid['warnings'] == 0, valid
        at = '2026-11-29T10:00:00'
        exported = call('将来の生成入力をbusinessに限定', 'generate', '--model', '--scope', 'business')
        assert {e['id'] for e in exported['entities']} == {'care-case', 'care-response', 'hospital', 'emergency-team'}
        assert all(s['document'].startswith('.yde/schemas/business/') for s in exported['schemas'])
        result = action('患者登録と自動採番', 'register-case', team='TEAM-01', at=at,
                        patientName='架空患者二', birthDate='1980-02-03', complaint='動作確認', smsPhone='00000000000')
        assert [n['kind'] for n in notifications(result)] == ['registered']
        assert fields('PA-000002')['status'] == 'coordinating'
        action('電話合意なしを拒否', 'confirm-case', 'PA-000002', hospital='HOSP-01', phoneAgreed=False,
               at=at, reject='電話による受入合意')
        action('存在しない病院を拒否', 'register-response', 'PA-000002', hospital='HOSP-99', answer='available', at=at, reject='HOSP-99')
        result = action('第一病院が受入可', 'register-response', 'PA-000002', hospital='HOSP-01', answer='available', at=at)
        assert notifications(result)[0]['answer'] == 'available'
        action('同一病院の二重回答を拒否', 'register-response', 'PA-000002', hospital='HOSP-01', answer='unavailable', at=at, reject='回答済み')
        response = 'ANS-PA-000002-HOSP-01'
        before_response = (ws / f'data/responses/{response}.yaml').read_bytes()
        result = action('同じ回答は通知も日時も変更しない', 'change-response', response, answer='available', at='2026-11-29T10:01:00')
        assert not result.get('changes') and not result['applied']
        assert before_response == (ws / f'data/responses/{response}.yaml').read_bytes()
        result = action('回答を受入不可へ変更', 'change-response', response, answer='unavailable', at='2026-11-29T10:02:00')
        assert notifications(result)[0]['kind'] == 'answer-changed'
        assert fields(response)['answer'] == 'unavailable'
        action('第二病院が受入可', 'register-response', 'PA-000002', hospital='HOSP-02', answer='available', at=at)
        action('電話後に第二病院で確定', 'confirm-case', 'PA-000002', hospital='HOSP-02', phoneAgreed=True, at=at)
        state = fields('PA-000002')
        assert state['status'] == 'confirmed' and state['destination'] == 'HOSP-02'
        action('確定後の二重確定を拒否', 'confirm-case', 'PA-000002', hospital='HOSP-01', phoneAgreed=True, at=at, reject='搬送先確定')
        action('確定後の回答更新を拒否', 'change-response', response, answer='available', at=at, reject='搬送先が確定した後')
        action('他院からの取り下げを拒否', 'withdraw-case', 'PA-000002', hospital='HOSP-01', at=at, reject='確定した医療機関だけ')
        for hospital in ['HOSP-01', 'HOSP-02']:
            visible = call('確定後の指定病院の射影: ' + hospital, 'view', 'accepted-cases', '--param', 'hospital=' + hospital)
            assert [r['id'] for r in visible['rows']] == ([] if hospital == 'HOSP-01' else ['PA-000002'])
        action('確定を取り下げる', 'withdraw-case', 'PA-000002', hospital='HOSP-02', at=at)
        state = fields('PA-000002')
        assert state['status'] == 'coordinating' and state['destination'] is None and state['phoneAgreed'] is None
        action('取り下げ後の再調整', 'change-response', response, answer='available', at=at)
        action('第一病院で再確定', 'confirm-case', 'PA-000002', hospital='HOSP-01', phoneAgreed=True, at=at)
        # 自主的な受入可否回答がなくても、電話合意による基本ルートで確定できる。
        action('回答なしで電話合意後に確定', 'confirm-case', 'PA-000001', hospital='HOSP-01', phoneAgreed=True, at=at)
        result = action('プラス入力でSMSを省略', 'register-case', team='TEAM-01', at=at, smsPhone='+')
        assert not notifications(result)
        result = action('プラス入力の回答通知も省略', 'register-response', 'PA-000003', hospital='HOSP-01', answer='available', at=at)
        assert not notifications(result)
        result = action('プラス入力の回答変更通知も省略', 'change-response', 'ANS-PA-000003-HOSP-01', answer='unavailable', at=at)
        assert not notifications(result)
        result = action('プラス入力の確定通知も省略', 'confirm-case', 'PA-000003', hospital='HOSP-01', phoneAgreed=True, at=at)
        assert not notifications(result)
        result = action('プラス入力の取り下げ通知も省略', 'withdraw-case', 'PA-000003', hospital='HOSP-01', at=at)
        assert not notifications(result)
        action('不正な日付を拒否', 'register-case', team='TEAM-01', at=at, birthDate='1980-02-31', smsPhone='+', reject='生年月日')
        for view in ['source-catalog', 'fragment-catalog', 'specification-catalog', 'business-inventory', 'conformance', 'model-gaps', 'decision-log', 'coordinating-cases', 'all-responses', 'catalog-maturity', 'conformance-summary', 'assurance-dashboard', 'pilot-metrics']:
            call('ビューの解決: ' + view, 'view', view)
        valid = call('連続操作後の検証', 'validate')
        assert valid['errors'] == 0 and valid['warnings'] == 0, valid
        # 充足の根拠がない評価を追加すると、証跡不足と重複評価の両方を検出する。
        negative = ws / 'assurance/assessments/AS-NEG.yaml'
        negative.write_text(json.dumps(dict(id='AS-NEG', title='検査の負例', specification='SPEC-R01',
            baseline='DEC-01', result='fulfilled', executed=False, model=[], evidence=[], gaps=[], rationale='負例'), ensure_ascii=False), encoding='utf-8')
        invalid = call('証跡なし充足・重複評価を検出', 'validate')
        messages = json.dumps(invalid, ensure_ascii=False)
        assert invalid['errors'] >= 2 and '充足には' in messages and 'ちょうど1件' in messages, invalid
        negative.unlink()
        for source in json.loads((ROOT / 'sources/download-manifest.json').read_text(encoding='utf-8-sig')):
            assert hashlib.sha256((ROOT / source['localPath']).read_bytes()).hexdigest() == source['sha256'], source['id']
    assert model_hash() == before, '原本のモデル・データが変更されました。'
    version = subprocess.run(cli + ['version'], cwd=REPO, capture_output=True, encoding='utf-8', check=True)
    evidence['ydeVersion'] = version.stdout.strip()
    evidence['result'] = 'passed'
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(evidence, ensure_ascii=False, indent=2), encoding='utf-8')
    print(f'{len(evidence["steps"])} steps passed: {args.output}')


if __name__ == '__main__':
    main()
