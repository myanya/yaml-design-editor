"""進捗の階層・集計・完了条件を作業コピーで確認する。標準ライブラリだけを使用する。"""
from collections import Counter
from datetime import datetime
from pathlib import Path
import argparse
import json
import os
import shutil
import subprocess
import tempfile

from verify import ROOT, REPO, digest, model_hash, catalog_hash, text_hash


def planning_hash():
    paths = [ROOT / '.yde/workspace.yaml', Path(__file__)]
    for folder in ['planning/work-packages', '.yde/schemas/planning',
                   '.yde/views/planning', '.yde/reports/planning']:
        paths.extend(p for p in (ROOT / folder).rglob('*') if p.is_file())
    return digest(paths, ROOT)


def cells(row):
    return {cell['column']: cell.get('value') for cell in row['cells']}


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--output', type=Path, required=True)
    args = parser.parse_args()
    java_home = (REPO / 'cli/build/yde-cli/java-home.txt').read_text().strip()
    java = Path(java_home) / 'bin' / ('java.exe' if os.name == 'nt' else 'java')
    cli = [str(java), '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8',
           '-cp', str(REPO / 'cli/build/yde-cli/lib/*'), 'dev.toros.yde.cli.MainKt']
    before = dict(planningHash=planning_hash(), modelHash=model_hash(), catalogHash=catalog_hash())
    evidence = dict(recordedAt=datetime.now().astimezone().isoformat(timespec='seconds'),
                    **before, guiVerified=False, checks=[])
    scratch = REPO / 'scratchpad/emergency-care-progress'
    scratch.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(prefix='run-', dir=scratch) as tmp:
        temp = Path(tmp).resolve()
        if scratch.resolve() not in temp.parents:
            raise RuntimeError('作業用ディレクトリの境界を確認できません。')
        ws = temp / 'workspace'

        def ignored(directory, names):
            excluded = {'__pycache__'}
            if Path(directory) == ROOT / '.yde':
                excluded.add('state')
            return excluded.intersection(names)

        shutil.copytree(ROOT, ws, ignore=ignored)
        calls = 0

        def call(command, *parts, reject=None):
            nonlocal calls
            calls += 1
            output = temp / f'{calls:03}.json'
            proc = subprocess.run(cli + [command, str(ws), *parts, '--format', 'json',
                                        '--output-file', str(output)], cwd=REPO,
                                  capture_output=True, encoding='utf-8', timeout=180)
            result = json.loads(output.read_text(encoding='utf-8-sig')) if output.exists() else {}
            if reject:
                message = proc.stdout + proc.stderr + json.dumps(result, ensure_ascii=False)
                assert (proc.returncode != 0 or result.get('errors', 0) > 0) and reject in message, (command, parts, message)
            else:
                assert proc.returncode == 0 and result, (command, parts, proc.stdout, proc.stderr)
                assert not result.get('schemaErrors') and result.get('ok', True), result
            return result

        def passed(name, **detail):
            evidence['checks'].append(dict(name=name, result='passed', **detail))
            print(name, flush=True)

        def view(id, *parts):
            return call('view', id, *parts)['rows']

        def children(id):
            result = call('view', 'work-detail', f'planning/work-packages/{id}.yaml')
            return {child['id'] for section in result['sections']
                    for row in section.get('rows', []) for child in row.get('backlinks', [])}

        def replace(id, old, new):
            path = ws / f'planning/work-packages/{id}.yaml'
            original = path.read_text(encoding='utf-8')
            assert original.count(old) == 1, (id, old)
            path.write_text(original.replace(old, new), encoding='utf-8')
            return path, original

        result = call('validate')
        assert result['errors'] == result['warnings'] == 0, result
        passed('原本のスキーマ・参照・完了条件を検証')
        goals = view('work-goals')
        phases = view('work-plan')
        tasks = view('work-tasks')
        tree = view('work-breakdown')
        assert len({row['id'] for row in tree}) == len(tree) == len(tasks)
        assert {row['id'] for row in tree} == {row['id'] for row in tasks}
        assert {cells(row)['目標ID'] for row in tree} == {row['id'] for row in goals}
        assert {cells(row)['工程ID'] for row in tree} == {row['id'] for row in phases}
        passed('目標→工程→具体作業が欠落・重複なく対応', goals=len(goals), phases=len(phases), tasks=len(tasks))

        labels = {'done': '完了', 'in-progress': '作業中', 'review': '確認待ち', 'planned': '未着手'}
        for rows, parent_column in [(goals, '目標ID'), (phases, '工程ID')]:
            for row in rows:
                expected = Counter(cells(t)['状態'] for t in tree if cells(t)[parent_column] == row['id'])
                actual = cells(row)
                assert int(actual['計画済み作業']) == sum(expected.values()), row
                for status, label in labels.items():
                    assert int(actual[label]) == expected[status], (row['id'], status, actual, expected)
        passed('上位の状態別集計が具体作業の内訳と一致し、親を二重計上しない')

        expected = {row['id'] for row in tree if cells(row)['工程ID'] == 'WP-40'}
        filtered = view('work-tasks', '--param', 'parent=WP-40')
        assert {row['id'] for row in filtered} == expected
        filtered = view('work-tasks', '--param', 'parent=WP-40', '--param', 'status=planned')
        assert {row['id'] for row in filtered} == {
            row['id'] for row in tree if cells(row)['工程ID'] == 'WP-40' and cells(row)['状態'] == 'planned'}
        passed('工程・状態の絞り込みが該当する具体作業だけを返す')
        assert children('WP-40') == expected
        assert children('WP-G2') == {cells(row)['工程ID'] for row in tree if cells(row)['目標ID'] == 'WP-G2'}
        card = call('view', 'work-detail-card', 'WP-40-01')
        assert 'evidence' in card['sections'][-1]['include']
        call('view', 'progress-dashboard')
        passed('個票で直下の子と根拠を参照でき、ダッシュボードが解決する')

        proc = subprocess.run(cli + ['report', str(ws), 'work-progress', '--out', 'output/progress.md'],
                              cwd=REPO, capture_output=True, encoding='utf-8', timeout=180)
        assert proc.returncode == 0, proc.stdout + proc.stderr
        report = ws / 'output/progress.md'
        text = report.read_text(encoding='utf-8')
        assert text_hash(report) == text_hash(ROOT / 'output/progress.md'), '進捗レポートを再生成してください。'
        assert text.count('\n### ') == len(goals) and text.count('\n#### ') == len(phases)
        for row in tasks:
            assert text.count(f"| [{row['id']} ") == 1, row['id']
        passed('保存済みレポートがYDEの再生成結果と一致し、全階層・全作業を表示')

        path, original = replace('WP-40-01', 'status: done', 'status: in-progress')
        changed_goals = {row['id']: cells(row) for row in view('work-goals')}
        changed_phases = {row['id']: cells(row) for row in view('work-plan')}
        for rows, changed, target in [(goals, changed_goals, 'WP-G2'), (phases, changed_phases, 'WP-40')]:
            for row in rows:
                previous = cells(row)
                for label in ['計画済み作業', *labels.values()]:
                    delta = (-1 if label == '完了' else 1 if label == '作業中' else 0) if row['id'] == target else 0
                    assert int(changed[row['id']][label]) == int(previous[label]) + delta
        path.write_text(original, encoding='utf-8')
        passed('具体作業の状態変更が該当工程・目標だけに反映')

        # 完了済み工程の配下だけを未完了に戻し、親完了の矛盾を検出する。
        path, original = replace('WP-00-01', 'status: done', 'status: in-progress')
        call('validate', reject='未完了の子作業がある工程・目標は完了にできません。')
        path.write_text(original, encoding='utf-8')
        passed('未完了の子が残る親の完了を拒否')

        path, original = replace('WP-40-01', 'breakdown: defined', 'breakdown: provisional')
        call('validate', reject='洗い出し途中の範囲を完了にしないでください。')
        path.write_text(original, encoding='utf-8')
        passed('作業を洗い出し途中のまま完了にすることを拒否')

        # JSON は YAML の部分集合。外部パーサなしで、根拠だけ欠けた負例を追加する。
        invalid = ws / 'planning/work-packages/WP-99-01.yaml'
        invalid.write_text(json.dumps(dict(id='WP-99-01', title='根拠のない完了の負例', kind='task',
            parent='WP-40', order=9901, breakdown='defined', status='done', owner='検証',
            summary='負例', nextAction='負例', evidence=[], references=[], dependsOn=[],
            startCondition='負例', objective='負例', deliverables=['負例'], acceptance=['負例']),
            ensure_ascii=False), encoding='utf-8')
        call('validate', reject='作業の完了には成果・確認の根拠ファイルが必要です。')
        invalid.unlink()
        passed('成果・確認の根拠が空の完了を拒否')

        path, original = replace('WP-40-01', 'parent: WP-40', 'parent: WP-40-02')
        call('validate', reject='具体作業の親は工程にしてください。')
        path.write_text(original, encoding='utf-8')
        passed('具体作業を別の具体作業の子にする階層違反を拒否')
        path, original = replace('WP-40-01', 'parent: WP-40\n', '')
        call('validate', reject='工程と具体作業には親が必要です。')
        path.write_text(original, encoding='utf-8')
        passed('親がない具体作業を拒否')

        path, original = replace('WP-40', 'parent: WP-G2', 'parent: WP-40-01')
        call('validate', reject='循環')
        path.write_text(original, encoding='utf-8')
        passed('親子の循環を拒否')

        invalid = ws / 'planning/work-packages/WP-99.yaml'
        invalid.write_text(json.dumps(dict(id='WP-99', title='子のない工程の負例', kind='phase',
            parent='WP-G2', order=99, breakdown='provisional', status='planned', owner='検証',
            summary='負例', nextAction='負例', evidence=[], references=[], dependsOn=[],
            startCondition='負例', objective='負例', deliverables=['負例'], acceptance=['負例']),
            ensure_ascii=False), encoding='utf-8')
        call('validate', reject='目標・共通作業・工程には具体化した子項目を置いてください。')
        invalid.unlink()
        passed('具体作業がなく集計から消える工程を拒否')

        exported = call('generate', '--model', '--scope', 'business')
        ids = [entity['id'] for entity in exported['entities']]
        assert len(ids) == 8 and 'work-package' not in ids, ids
        passed('将来の業務モデル生成入力に進捗台帳が混入しない', entityIds=ids)
        result = call('validate')
        assert result['errors'] == result['warnings'] == 0, result
        passed('負例を復元した作業コピーが正常')

    after = dict(planningHash=planning_hash(), modelHash=model_hash(), catalogHash=catalog_hash())
    assert before == after, '検証中に原本が変わったため証跡を保存しません。'
    evidence['result'] = 'passed'
    args.output.parent.mkdir(parents=True, exist_ok=True)
    args.output.write_text(json.dumps(evidence, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print(f"{len(evidence['checks'])}項目を確認しました。{args.output}")


if __name__ == '__main__':
    main()
