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
        def ignored(directory, names):
            excluded = {'originals', 'evidence', '__pycache__'}
            if Path(directory) == ROOT / '.yde':
                excluded.add('state')
            return excluded.intersection(names)

        shutil.copytree(ROOT, ws, ignore=ignored)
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
            if id == 'register-case' and target is None:
                target = 'PF-01'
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

        def notifications(result, audience='team'):
            created = [n for c in (result.get('changes') or []) for n in c.get('content', {}).get('notifications', [])]
            inserted = [op['value'] for c in (result.get('changes') or []) for op in c.get('ops', [])
                    if op.get('op') == 'insert' and op.get('path', '').startswith('notifications[')]
            return [n for n in created + inserted if n['audience'] == audience]

        valid = call('初期ワークスペースの検証', 'validate')
        assert valid['errors'] == 0 and valid['warnings'] == 0, valid
        at = '2026-11-29T10:00:00'
        exported = call('将来の生成入力をbusinessに限定', 'generate', '--model', '--scope', 'business')
        assert {e['id'] for e in exported['entities']} == {'care-case', 'care-response', 'hospital', 'emergency-team', 'care-platform', 'medical-area', 'emergency-phone', 'hospital-phone'}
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
        assert len(notifications(result, 'hospital')) == 3, '救急隊への省略は医療機関への通知を止めない'
        result = action('プラス入力の回答通知も省略', 'register-response', 'PA-000003', hospital='HOSP-01', answer='available', at=at)
        assert not notifications(result)
        result = action('プラス入力の回答変更通知も省略', 'change-response', 'ANS-PA-000003-HOSP-01', answer='unavailable', at=at)
        assert not notifications(result)
        result = action('プラス入力の確定通知も省略', 'confirm-case', 'PA-000003', hospital='HOSP-01', phoneAgreed=True, at=at)
        assert not notifications(result)
        result = action('プラス入力の取り下げ通知も省略', 'withdraw-case', 'PA-000003', hospital='HOSP-01', at=at)
        assert not notifications(result)
        action('不正な日付を拒否', 'register-case', team='TEAM-01', at=at, birthDate='1980-02-31', smsPhone='+', reject='生年月日')
        action('未登録の救急隊電話を拒否', 'register-case', team='TEAM-01', at=at,
               smsPhone='00000000099', reject='登録された電話番号')
        action('存在しない医療圏を拒否', 'register-case', team='TEAM-01', at=at,
               smsPhone='+', medicalAreas=['AREA-99'], reject='AREA-99')
        action('バイタルの数値以外を拒否', 'register-case', team='TEAM-01', at=at,
               smsPhone='+', vitals={'pulse': 'abc'}, reject='脈拍')
        action('GCSの桁数違いを拒否', 'register-case', team='TEAM-01', at=at,
               smsPhone='+', vitals={'consciousnessScale': 'GCS', 'gcs': '45'}, reject='GCS')

        vitals = dict(consciousnessScale='GCS', gcs='456', respiration=18, pulse=80,
                      systolic=120, diastolic=80, temperature=36.5, spo2=98)
        result = action('医療圏指定・年齢・全バイタルを登録', 'register-case', team='TEAM-01', at=at,
                        patientName='架空患者四', birthDate='1980-11-30', sex='架空選択値',
                        vitals=vitals, complaint='検証用の主訴', smsPhone='00000000000', medicalAreas=['AREA-01'])
        created = next(c['content'] for c in result['changes'] if c.get('content', {}).get('id') == 'PA-000004')
        assert created['vitals'] == vitals and created['medicalAreas'] == ['AREA-01'], created
        assert created['vehicle'] == '架空車両001' and created['age'] == 45, created
        assert created['history'][0] == dict(date='2026-11-29', action='register-case', to='coordinating')
        hospital_notes = notifications(result, 'hospital')
        assert {n['recipient'] for n in hospital_notes} == {'00000000001', '00000000002'}
        assert all(n['hospital'] == 'HOSP-01' and n['age'] == 45 and n['caseNumber'] == 'PA-000004'
                   and n['registeredAt'] == at and n['complaint'] == '検証用の主訴'
                   and n['sex'] == '架空選択値' for n in hospital_notes)
        assert all('patientName' not in n and 'birthDate' not in n for n in created['notifications'])
        assert notifications(result)[0]['recipientList'] == 'notified-hospitals:PA-000004'

        for hospital in ['HOSP-01', 'HOSP-02']:
            action('通知比較のため両院が受入可: ' + hospital, 'register-response', 'PA-000004',
                   hospital=hospital, answer='available', at=at)
        for name, operation, kind in [('他院確定を両チャネルへ記録', 'confirm-case', 'other-confirmed'),
                                      ('他院取り下げを両チャネルへ記録', 'withdraw-case', 'other-withdrawn')]:
            params = dict(hospital='HOSP-02', at=at)
            if operation == 'confirm-case':
                params['phoneAgreed'] = True
            result = action(name, operation, 'PA-000004', **params)
            notes = notifications(result, 'hospital')
            assert len(notes) == 3 and {n['kind'] for n in notes} == {kind}, notes
            assert {(n['channel'], n['recipient']) for n in notes} == {
                ('site', 'HOSP-01'), ('sms', '00000000001'), ('sms', '00000000002')}, notes
            assert all(n['hospital'] == 'HOSP-01' and n['relatedHospital'] == 'HOSP-02'
                       and n['age'] == 45 and n['sex'] == '架空選択値' for n in notes)
        action('通知対象から外れる受入不可へ更新', 'change-response', 'ANS-PA-000004-HOSP-01', answer='unavailable', at=at)
        result = action('受入不可と自院を通知対象から除く', 'confirm-case', 'PA-000004', hospital='HOSP-02', phoneAgreed=True, at=at)
        assert not notifications(result, 'hospital')

        for index, birth, expected in [(5, '1980-11-29', 46), (6, '1980-11-28', 46), (7, None, None)]:
            params = dict(team='TEAM-01', at=at, smsPhone='+', medicalAreas=[])
            if birth:
                params['birthDate'] = birth
            result = action('誕生日境界と生年月日未入力: ' + str(index), 'register-case', **params)
            created = next(c['content'] for c in result['changes'] if c.get('content', {}).get('id') == f'PA-{index:06}')
            assert created.get('age') == expected and not created['medicalAreas'] and not created['notifications'], created
        for index, date, age in [(8, '2025-02-28T10:00:00', 44), (9, '2025-03-01T10:00:00', 45)]:
            result = action('閏日生まれの実験規則: ' + date, 'register-case', team='TEAM-01', at=date,
                            birthDate='1980-02-29', smsPhone='+', medicalAreas=[])
            created = next(c['content'] for c in result['changes'] if c.get('content', {}).get('id') == f'PA-{index:06}')
            assert created['age'] == age

        action('未使用の医療圏を登録', 'register-medical-area', 'PF-01', title='架空医療圏3')
        action('医療圏の名称を更新', 'update-medical-area', 'AREA-03', title='架空医療圏3改')
        assert fields('AREA-03')['title'] == '架空医療圏3改'
        action('同じ医療圏の病院を登録', 'register-hospital', 'PF-01', title='架空病院3', medicalArea='AREA-01')
        action('病院の名称とメールを更新', 'update-hospital', 'HOSP-03', title='架空病院3改', medicalArea='AREA-01', email='hospital3@example.invalid')
        assert fields('HOSP-03')['email'] == 'hospital3@example.invalid'
        result = action('初期選択は参加病院の医療圏を重複除去', 'register-case', team='TEAM-01', at=at, smsPhone='+')
        created = next(c['content'] for c in result['changes'] if c.get('content', {}).get('id') == 'PA-000010')
        assert set(created['medicalAreas']) == {'AREA-01', 'AREA-02'} and len(created['medicalAreas']) == 2
        assert len(notifications(result, 'hospital')) == 3
        action('電話未登録の病院が受入可', 'register-response', 'PA-000010', hospital='HOSP-03', answer='available', at=at)
        result = action('電話未登録でもサイト通知を記録', 'confirm-case', 'PA-000010', hospital='HOSP-02', phoneAgreed=True, at=at)
        notes = notifications(result, 'hospital')
        assert len(notes) == 1 and notes[0]['channel'] == 'site' and notes[0]['recipient'] == 'HOSP-03', notes
        action('参照される病院の削除を拒否', 'delete-hospital', 'HOSP-03', reject='参照が残る')
        action('参照される医療圏の削除を拒否', 'delete-medical-area', 'AREA-01', reject='参照が残る')
        action('未使用の医療圏を削除', 'delete-medical-area', 'AREA-03')
        areas = call('削除後の医療圏一覧', 'view', 'medical-area-master')
        assert {r['id'] for r in areas['rows']} == {'AREA-01', 'AREA-02'}
        action('削除確認用の未使用病院を登録', 'register-hospital', 'PF-01', title='架空病院4', medicalArea='AREA-02')
        action('未使用の病院を削除', 'delete-hospital', 'HOSP-04')
        hospitals = call('削除後の病院一覧', 'view', 'all-hospitals')
        assert {r['id'] for r in hospitals['rows']} == {'HOSP-01', 'HOSP-02', 'HOSP-03'}

        action('救急隊通知先を登録', 'register-emergency-phone', 'PF-01', title='架空追加端末', number='00000000010')
        action('救急隊通知先を更新', 'update-emergency-phone', 'EPHONE-002', title='架空追加端末改', number='00000000011')
        action('更新前の番号を拒否', 'register-case', team='TEAM-01', at=at, smsPhone='00000000010', reject='登録された電話番号')
        result = action('更新後の番号で患者登録', 'register-case', team='TEAM-01', at=at, smsPhone='00000000011', medicalAreas=[])
        assert notifications(result)[0]['recipient'] == '00000000011'
        action('救急隊通知先を削除', 'delete-emergency-phone', 'EPHONE-002')
        action('削除済みの番号を拒否', 'register-case', team='TEAM-01', at=at, smsPhone='00000000011', reject='登録された電話番号')
        action('病院通知先を登録', 'register-hospital-phone', 'PF-01', title='病院3の端末', hospital='HOSP-03', number='00000000020')
        action('病院通知先を更新', 'update-hospital-phone', 'HPHONE-004', title='病院3の端末改', hospital='HOSP-03', number='00000000021')
        result = action('更新後の病院番号へ振り分け', 'register-case', team='TEAM-01', at=at, smsPhone='+', medicalAreas=['AREA-01'])
        assert {n['recipient'] for n in notifications(result, 'hospital')} == {'00000000001', '00000000002', '00000000021'}
        action('病院通知先を削除', 'delete-hospital-phone', 'HPHONE-004')
        result = action('削除後の病院番号には通知しない', 'register-case', team='TEAM-01', at=at, smsPhone='+', medicalAreas=['AREA-01'])
        assert {n['recipient'] for n in notifications(result, 'hospital')} == {'00000000001', '00000000002'}
        assert fields('PF-01')['title'] == '架空の救急医療連携PF', '子の削除でマスタ文書が消えない'
        for view in ['source-catalog', 'fragment-catalog', 'specification-catalog', 'business-inventory', 'conformance', 'model-gaps', 'decision-log', 'coordinating-cases', 'all-responses', 'catalog-maturity', 'conformance-summary', 'assurance-dashboard', 'pilot-metrics', 'all-hospitals', 'medical-area-master', 'emergency-phone-master', 'hospital-phone-master', 'case-notifications']:
            call('ビューの解決: ' + view, 'view', view)
        valid = call('連続操作後の検証', 'validate')
        assert valid['errors'] == 0 and valid['warnings'] == 0, valid
        negative_case = ws / 'data/cases/PA-999999.yaml'
        for status, destination, message in [('confirmed', None, '搬送先医療機関が必要'),
                                             ('coordinating', 'HOSP-01', '確定した搬送先を残せません')]:
            case = dict(id='PA-999999', title='状態不整合の負例', team='TEAM-01', registeredAt=at,
                        smsPhone='+', medicalAreas=[], status=status, notifications=[], history=[])
            if destination:
                case['destination'] = destination
            negative_case.write_text(json.dumps(case, ensure_ascii=False), encoding='utf-8')
            invalid = call('搬送状態と搬送先の不整合を検出: ' + status, 'validate')
            assert invalid['errors'] >= 1 and message in json.dumps(invalid, ensure_ascii=False), invalid
        negative_case.unlink()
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
    assert catalog_hash() == evidence['catalogHash'], '検証中にカタログが変更されました。'
    assert text_hash(Path(__file__)) == evidence['verificationHash'], '検証中に検証スクリプトが変更されました。'
    version = subprocess.run(cli + ['version'], cwd=REPO, capture_output=True, encoding='utf-8', check=True)
    evidence['ydeVersion'] = version.stdout.strip()
    evidence['result'] = 'passed'
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(evidence, ensure_ascii=False, indent=2), encoding='utf-8')
    print(f'{len(evidence["steps"])} steps passed: {args.output}')


if __name__ == '__main__':
    main()
