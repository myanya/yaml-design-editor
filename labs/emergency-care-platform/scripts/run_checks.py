"""YAML の検証定義を作業コピーで実行する。業務の操作・抽出・期待値は定義側に置く。"""
from pathlib import Path
from datetime import datetime
from collections import Counter
import argparse
import hashlib
import json
import os
import sys
import shutil
import subprocess
import tempfile

import yaml

ROOT = Path(__file__).resolve().parents[1]
REPO = ROOT.parents[1]
CLI_TIMEOUT_SECONDS = 180
# 負例1件に初期検証・対象の命令・結果の変換がある。コピーと版照合の時間も別に取る。
PROBE_TIMEOUT_SECONDS = 3 * CLI_TIMEOUT_SECONDS + 120


class Loader(yaml.SafeLoader):
    """YDE と同じく日付を文字として保持し、重複キーを拒否する。"""


Loader.yaml_implicit_resolvers = {
    key: [(tag, rule) for tag, rule in rules if tag != 'tag:yaml.org,2002:timestamp']
    for key, rules in Loader.yaml_implicit_resolvers.items()
}


def mapping(loader, node):
    result = {}
    for key_node, value_node in node.value:
        key = loader.construct_object(key_node)
        if key in result:
            raise ValueError(f'YAML のキーが重複しています: {key}')
        result[key] = loader.construct_object(value_node)
    return result


Loader.add_constructor('tag:yaml.org,2002:map', mapping)


def read(path):
    return yaml.load(path.read_text(encoding='utf-8-sig'), Loader=Loader)


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def inside(root, relative):
    path = (root / relative).resolve()
    if not path.is_relative_to(root.resolve()) or path == root.resolve():
        raise ValueError(f'作業領域の外を指しています: {relative}')
    return path


def digest(root, patterns, normalize=True):
    files = sorted({p for pattern in patterns for p in root.glob(pattern) if p.is_file()})
    if not files:
        raise ValueError(f'ハッシュ対象がありません: {patterns}')
    h = hashlib.sha256()
    for path in files:
        h.update(path.relative_to(root).as_posix().encode() + b'\0')
        data = path.read_bytes()
        h.update((data.replace(b'\r\n', b'\n') if normalize else data) + b'\0')
    return h.hexdigest()


def fingerprints(root, policy):
    return {name: digest(root, patterns) for name, patterns in policy['hashes'].items()}


def source_checks(root, policy):
    for definition in policy.get('manifests', []):
        for entry in read(inside(root, definition['file'])):
            path = inside(root, entry[definition['pathKey']])
            if hashlib.sha256(path.read_bytes()).hexdigest() != entry[definition['hashKey']]:
                raise ValueError(f'原資料のハッシュが一致しません: {path.name}')


def pick(value, path):
    """パスはキー・添字の配列。欠落と null を区別し、欠落は失敗にする。"""
    for key in path:
        if isinstance(value, dict) and key in value:
            value = value[key]
        elif isinstance(value, list) and type(key) is int and 0 <= key < len(value):
            value = value[key]
        else:
            raise ValueError(f'比較する値がありません: {path}')
    return value


def canonical(value):
    return json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(',', ':'))


def compare(actual, operator, expected):
    if operator == 'equals':
        return canonical(actual) == canonical(expected)
    if operator == 'unordered-equals':
        return isinstance(actual, list) and isinstance(expected, list) and Counter(map(canonical, actual)) == Counter(map(canonical, expected))
    if operator == 'contains':
        return expected in actual
    if operator == 'text-contains':
        return isinstance(expected, str) and expected in canonical(actual)
    if operator == 'at-least':
        return type(actual) in (int, float) and type(expected) in (int, float) and actual >= expected
    if operator == 'count':
        if type(expected) is not int:
            raise ValueError('比較方法の期待値の型が不正です: count は整数を指定してください。')
        return isinstance(actual, (list, dict, str)) and len(actual) == expected
    if operator == 'unique':
        if type(expected) is not bool:
            raise ValueError('比較方法の期待値の型が不正です: unique は真偽値を指定してください。')
        return isinstance(actual, list) and (len(set(map(canonical, actual))) == len(actual)) == expected
    if operator == 'each-equals':
        return isinstance(actual, list) and bool(actual) and all(canonical(v) == canonical(expected) for v in actual)
    if operator == 'absent-keys':
        return isinstance(actual, list) and bool(actual) and all(isinstance(v, dict) and not any(k in v for k in expected) for v in actual)
    if operator == 'occurrences':
        if not isinstance(expected, list) or not expected or any(not isinstance(item, dict) or not isinstance(item.get('text'), str) or type(item.get('count')) is not int for item in expected):
            raise ValueError('比較方法の期待値の型が不正です: occurrences は文字列と整数の並びを指定してください。')
        return isinstance(actual, str) and all(actual.count(item['text']) == item['count'] for item in expected)
    raise ValueError(f'未知の比較方法です: {operator}')


class Runner:
    def __init__(self, root, temp, original=ROOT):
        self.root, self.temp, self.original = root, temp, original
        java_home = (REPO / 'cli/build/yde-cli/java-home.txt').read_text().strip()
        java = Path(java_home) / 'bin' / ('java.exe' if os.name == 'nt' else 'java')
        self.cli = [str(java), '-Dfile.encoding=UTF-8', '-Dstdout.encoding=UTF-8', '-Dstderr.encoding=UTF-8',
                    '-cp', str(REPO / 'cli/build/yde-cli/lib/*'), 'dev.toros.yde.cli.MainKt']
        self.counter = 0

    def call(self, command, args, text=False):
        if command not in {'action', 'entity', 'view', 'validate', 'generate', 'behavior-scenarios', 'report', 'apply', 'transform'}:
            raise ValueError(f'許可されていない CLI 命令です: {command}')
        # 出力先などの運用オプションはランナーが所有する。
        if any(arg in {'--output-file', '--format'} for arg in args):
            raise ValueError('定義で出力形式・出力ファイルを上書きできません。')
        self.counter += 1
        output = self.temp / f'cli-{self.counter:04}.out'
        # 次のスイートでは番号を再利用する。出力を伴わない拒否で以前の結果を読まない。
        output.unlink(missing_ok=True)
        proc = subprocess.run(self.cli + [command, str(self.root), *args, '--format', 'json', '--output-file', str(output)],
                              cwd=REPO, capture_output=True, encoding='utf-8', timeout=CLI_TIMEOUT_SECONDS)
        result = (read(output) if text else json.loads(output.read_text(encoding='utf-8-sig'))) if output.exists() else None
        return proc.returncode, result, proc.stdout + proc.stderr

    def transform(self, definition, data):
        source = self.temp / 'input.json'
        write(source, data)
        code, result, message = self.call('transform', [str(definition), '--input', str(source)], text=True)
        if code != 0 or result is None:
            raise ValueError(f'YDE の変換に失敗しました: {message}')
        return result

    def suite(self, definition, record):
        saved = {}
        ids = [step['id'] for step in definition['steps']]
        if len(set(ids)) != len(ids):
            raise ValueError('検証手順のIDが重複しています。')
        for step in definition['steps']:
            item = {'id': step['id'], 'title': step['title'], 'result': 'failed', 'checks': []}
            record['steps'].append(item)
            print(step['id'] + ' ' + step['title'], flush=True)
            for check in step.get('checks', []):
                if ('expected' in check) == ('expectedFrom' in check):
                    raise ValueError('expected と expectedFrom はどちらか一方を指定してください。')
            for relative in step.get('restore', []):
                target = inside(self.root, relative)
                original = inside(self.original, relative)
                if original.exists():
                    shutil.copy2(original, target)
                elif target.exists():
                    target.unlink()
            if step.get('prepare'):
                changes = self.temp / 'changes.json'
                write(changes, {'changes': step['prepare']})
                code, prepared, message = self.call('apply', [str(changes)])
                if code != 0 or not prepared or prepared.get('ok') is False:
                    raise ValueError(f'初期条件の適用に失敗しました: {message} {prepared}')
            unchanged = step.get('unchanged', [])
            before = digest(self.root, unchanged, normalize=False) if unchanged else None
            args = list(step.get('args', []))
            if step['command'] == 'behavior-scenarios' and args:
                args[0] = str(inside(self.root, args[0]))
            for key, value in step.get('params', {}).items():
                encoded = json.dumps(value, ensure_ascii=False) if step['command'] == 'action' else str(value)
                args.extend(['--param', key + '=' + encoded])
            code, result, message = self.call(step['command'], args)
            item['exitCode'] = code
            if result is None:
                result = {}
            rejection = step.get('rejection')
            if rejection:
                # validate は終了コード0でもスキーマの拒否を schemaErrors に返す。
                if not (code != 0 or result.get('ok') is False or result.get('schemaErrors')):
                    raise ValueError('拒否すべき操作が成功しました。')
                if rejection not in message + canonical(result):
                    raise ValueError(f'期待した拒否理由がありません: {rejection}')
            elif code != 0 or result.get('ok') is False or result.get('schemaErrors'):
                raise ValueError(f'CLI が失敗しました: {message} {canonical(result)}')
            if step['command'] in {'view', 'generate', 'report'} and (result.get('errors') or result.get('missing')):
                raise ValueError(f'ビュー・生成の解決に失敗しました: {canonical(result)}')
            if unchanged and digest(self.root, unchanged, normalize=False) != before:
                raise ValueError('変更しないはずのファイルが変わりました。')
            if step.get('sameFiles'):
                for relative in step['sameFiles']:
                    if inside(self.original, relative).read_bytes().replace(b'\r\n', b'\n') != inside(self.root, relative).read_bytes().replace(b'\r\n', b'\n'):
                        raise ValueError(f'再生成結果が原本と一致しません: {relative}')
            current = self.transform(inside(self.root, definition['projection']), result)
            context = {'current': current, 'saved': saved,
                       'texts': {path: inside(self.root, path).read_text(encoding='utf-8') for path in step.get('texts', [])}}
            if step.get('project'):
                projection = self.temp / 'checks.json'
                write(projection, {'id': 'step-expectations', 'build': step['project'], 'rules': step.get('rules', [])})
                context['projected'] = self.transform(projection, context)
            for check in step.get('checks', []):
                actual = pick(context, check['path'])
                expected = pick(context, check['expectedFrom']) if 'expectedFrom' in check else check['expected']
                checked = {'title': check['title'], 'operator': check['operator'], 'actual': actual, 'expected': expected}
                checked['result'] = 'passed' if compare(actual, check['operator'], expected) else 'failed'
                item['checks'].append(checked)
                if checked['result'] == 'failed':
                    raise ValueError(f"期待値と一致しません: {check['title']} / {canonical(checked)}")
            saved[step['id']] = current
            item['outputHash'] = hashlib.sha256(canonical(result).encode()).hexdigest()
            item['result'] = 'passed'


def probes(root, definition, temp, record):
    """意図的に誤った検証定義が失敗の証跡になることを、実プロセスで確認する。"""
    record['probes'] = []
    if not definition.get('cases'):
        raise ValueError('検証処理の負例が空です。')
    for index, case in enumerate(definition['cases']):
        ws = temp / f'probe-{index}'
        shutil.copytree(root, ws, ignore=shutil.ignore_patterns('__pycache__', 'state'))
        suite = definition['suiteFile']
        content = dict(definition['suite'], steps=[case['step']])
        write(inside(ws, suite), content)
        output = temp / f'probe-{index}.json'
        proc = subprocess.run([sys.executable, str(Path(__file__).resolve()), '--workspace', str(ws),
                               '--suite', suite, '--output', str(output)], cwd=REPO,
                              capture_output=True, encoding='utf-8', timeout=PROBE_TIMEOUT_SECONDS)
        result = read(output) if output.exists() else {}
        detected = proc.returncode != 0 and result.get('result') == 'failed' and case['message'] in result.get('error', '')
        record['probes'].append({'title': case['title'], 'result': 'passed' if detected else 'failed',
                                 'expectedFailure': True, 'exitCode': proc.returncode, 'observed': result})
        if not detected:
            raise ValueError(f"負例を失敗として記録できません: {case['title']} {proc.stderr}")
        print('負例を検出: ' + case['title'], flush=True)


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--workspace', type=Path, default=ROOT)
    parser.add_argument('--policy', default='assurance/tests/policy.yaml')
    parser.add_argument('--suite', action='append', help='省略時は方針 YAML に列挙した全スイート')
    parser.add_argument('--output', type=Path)
    parser.add_argument('--check-evidence', type=Path)
    args = parser.parse_args()
    root = args.workspace.resolve()
    try:
        policy = read(inside(root, args.policy))
        before = fingerprints(root, policy)
        source_checks(root, policy)
    except Exception as error:
        if args.output:
            write(args.output, {'recordedAt': datetime.now().astimezone().isoformat(timespec='seconds'),
                                'result': 'failed', 'error': str(error), 'steps': []})
        raise
    if args.check_evidence:
        recorded = read(args.check_evidence)
        if recorded.get('result') != 'passed' or recorded.get('hashes') != before:
            raise SystemExit('証跡が成功していないか、現在の原本と版が一致しません。')
        if recorded.get('suites') != policy['suites']:
            raise SystemExit('全スイートの証跡ではありません。')
        if policy.get('probes') and (not recorded.get('probes') or any(p.get('result') != 'passed' for p in recorded['probes'])):
            raise SystemExit('検証処理の負例確認が完了していません。')
        print('原本・検証定義・実行処理・資料と証跡の版が一致しています。')
        return
    if not args.output:
        parser.error('--output または --check-evidence が必要です。')
    record = {'recordedAt': datetime.now().astimezone().isoformat(timespec='seconds'), 'hashes': before,
              'suites': args.suite or policy['suites'], 'result': 'failed', 'guiVerified': False, 'steps': []}
    scratch = REPO / 'scratchpad/emergency-care-yaml-runs'
    scratch.mkdir(parents=True, exist_ok=True)
    try:
        with tempfile.TemporaryDirectory(prefix='run-', dir=scratch) as tmp:
            temp = Path(tmp).resolve()
            for index, suite_path in enumerate(record['suites']):
                ws = temp / f'workspace-{index}'
                shutil.copytree(root, ws, ignore=shutil.ignore_patterns('__pycache__', 'state'))
                runner = Runner(ws, temp, root)
                code, validated, message = runner.call('validate', [])
                if code != 0 or not validated or validated.get('errors') or validated.get('warnings') or validated.get('schemaErrors'):
                    raise ValueError(f'実行前の YDE 検証に失敗しました: {validated} {message}')
                definition = read(inside(ws, suite_path))
                if not definition.get('steps'):
                    raise ValueError('検証手順が空です。')
                runner.suite(definition, record)
            version = subprocess.run(runner.cli + ['version'], cwd=REPO, capture_output=True, encoding='utf-8', check=True)
            record['ydeVersion'] = version.stdout.strip()
            if not args.suite and policy.get('probes'):
                probes(root, read(inside(root, policy['probes'])), temp, record)
        if fingerprints(root, policy) != before:
            raise ValueError('検証中に原本が変わりました。')
        source_checks(root, policy)
        record['result'] = 'passed'
    except Exception as error:
        record['error'] = str(error)
        raise
    finally:
        write(args.output, record)
    print(f"{len(record['steps'])} 手順が成功しました: {args.output}")


if __name__ == '__main__':
    main()
