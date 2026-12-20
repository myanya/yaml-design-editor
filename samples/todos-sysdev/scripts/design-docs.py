#!/usr/bin/env python3
"""確定した設計のレコードから、レビューが済んだ定義書のマークダウン（docs/design/ の下）を作り直す。

マークダウンの中身は YDE のレポート（.yde/reports/design/）が、定義書のビューと同じ部品のビューの行から作る。
作るファイルの一覧は、計画のレポート design-docs-outputs がレコードから決める（ドメイン定義書は、ドメインのレコード 1 件に 1 ファイル）。
このスクリプトは、設計を一時領域へコピーして report --batch を実行し、docs/design/ と比べて差し替えるだけを行う。

使い方（リポジトリのルートで）:
  python3 samples/todos-sysdev/scripts/design-docs.py            # 作成・更新・削除の予定を表示する（書かない）
  python3 samples/todos-sysdev/scripts/design-docs.py --apply    # 予定を適用する
  python3 samples/todos-sysdev/scripts/design-docs.py --check    # 差分があれば失敗する（終了コード 1）

docs/design/ の下は、すべてこのスクリプトの生成物として扱う（計画に無いファイルは、削除の予定になる）。
作り直した内容に、避ける言い換えた表現（scripts/design-terms.json）があれば、場所と使う用語を表示する。--check はそれでも失敗する。
GitHub Actions の todos-application（ジョブ design-maps）が、--check を push ごとに実行する。
設計を変更したときは、先に `generate samples/todos-sysdev --apply` で確定項目を更新してから実行する。
Windows では `py -3 samples/todos-sysdev/scripts/design-docs.py`。標準ライブラリだけで動く。
"""
import argparse
import json
import os
import re
import shutil
import subprocess
import sys
import uuid

SCRIPTS = os.path.dirname(os.path.abspath(__file__))
REPOSITORY = os.path.abspath(os.path.join(SCRIPTS, "..", "..", ".."))
OUTPUT_ROOT = "docs/design"
PLAN_REPORT = "design-docs-outputs"
TERMS = os.path.join(SCRIPTS, "design-terms.json")
ZONES = ("schemas", "views", "transforms", "reports", "stages")


class Stop(Exception):
    """利用者に伝えて停止するエラー。"""


def read_bytes(path):
    with open(path, "rb") as stream:
        return stream.read()


def design_inputs(root):
    """設計の入力（.yde/ 直下のファイルと定義のフォルダ、design/ 以下）を、ワークスペース相対のパスで返す（generate-app.py と同じ範囲）。"""
    found = []
    definitions = os.path.join(root, ".yde")
    for name in sorted(os.listdir(definitions)):
        if os.path.isfile(os.path.join(definitions, name)):
            found.append(".yde/" + name)
    for top in [os.path.join(definitions, zone) for zone in ZONES] + [os.path.join(root, "design")]:
        for folder, _, names in os.walk(top):
            for name in names:
                found.append(os.path.relpath(os.path.join(folder, name), root).replace(os.sep, "/"))
    return sorted(found)


def output_path(root, relative):
    """書き先を docs/design/ の中のマークダウンに限る。リンクを経由して別の場所を書き換えない。"""
    if not re.fullmatch(OUTPUT_ROOT + r"/[^\\:]+\.md", relative) or ".." in relative.split("/"):
        raise Stop(f"{OUTPUT_ROOT}/ の中のマークダウンでない書き先は使えません: {relative}")
    target = os.path.abspath(os.path.join(root, relative))
    entry = target
    while entry and entry != os.path.abspath(root):
        if os.path.islink(entry):
            raise Stop(f"リンクを経由する書き先は使えません: {relative}")
        entry = os.path.dirname(entry)
    return target


class Yde:
    """YDE の CLI を呼び、結果（JSON か文字）を読む。"""

    def __init__(self, stage):
        self.stage = stage
        self.number = 0
        launcher = os.path.join(REPOSITORY, "yde.cmd" if os.name == "nt" else "yde")
        self.command = ["cmd", "/c", launcher] if os.name == "nt" else ["bash", launcher]

    def text(self, *arguments):
        self.number += 1
        output = os.path.join(self.stage, f"result-{self.number}.txt")
        done = subprocess.run(self.command + list(arguments) + ["--format", "json", "--output-file", output],
                              cwd=REPOSITORY, stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
        if done.returncode != 0 and not os.path.exists(output):
            sys.stderr.write(done.stdout.decode("utf-8", "replace"))
            raise Stop(f"YDE の処理に失敗しました: {' '.join(arguments[:2])}")
        with open(output, encoding="utf-8") as stream:
            return stream.read()

    def result(self, *arguments):
        return json.loads(self.text(*arguments))


def render(workspace, work):
    """設計だけを一時領域へコピーし、計画のレポートが決めた出力を、一時領域に全部作る。"""
    stage = os.path.join(work, "workspace")
    for relative in design_inputs(workspace):
        destination = os.path.join(stage, relative)
        os.makedirs(os.path.dirname(destination), exist_ok=True)
        shutil.copyfile(os.path.join(workspace, relative), destination)
    yde = Yde(work)
    reports = yde.result("report", stage)
    if reports.get("errors"):
        raise Stop("レポート定義にエラーがあります: " + " / ".join(reports["errors"]))
    if PLAN_REPORT not in {report["id"] for report in reports["reports"]}:
        raise Stop(f"計画のレポート {PLAN_REPORT} がありません")
    plan_text = yde.text("report", stage, PLAN_REPORT, "--print")
    try:
        rows = json.loads(plan_text)["outputs"]
    except (ValueError, KeyError) as error:
        raise Stop(f"計画のレポート {PLAN_REPORT} の結果を読めません（{error}）: {plan_text}")
    if not rows:
        raise Stop("作る定義書がありません")
    plan = os.path.join(work, "plan.json")
    with open(plan, "w", encoding="utf-8") as stream:
        json.dump({"outputs": rows}, stream, ensure_ascii=False)
    batch = yde.result("report", stage, "--batch", plan)
    if len(batch.get("outputs", [])) != len(rows):
        raise Stop("出力計画と実行結果の件数が一致しません")
    files = {}
    for output in batch["outputs"]:
        relative = output["written"]
        if output.get("missing"):
            raise Stop(f"埋まらない穴があります: {relative}（{'・'.join(output['missing'])}）")
        target = output_path(stage, relative)
        if relative in files:
            raise Stop(f"書き先が重複しています: {relative}")
        files[relative] = read_bytes(target)
    return files


def file_plan(workspace, files):
    """いまの docs/design/ を、作り直した内容と比べる。計画に無いファイルは削除の予定にする。"""
    current = set()
    top = os.path.join(workspace, OUTPUT_ROOT)
    if os.path.islink(top):
        raise Stop(f"{OUTPUT_ROOT} がリンクです")
    for folder, _, names in os.walk(top):
        for name in names:
            current.add(os.path.relpath(os.path.join(folder, name), workspace).replace(os.sep, "/"))
    operations = []
    for relative in sorted(set(files) | current):
        before = None
        if relative in current:
            if not relative.endswith(".md"):
                raise Stop(f"{OUTPUT_ROOT}/ にマークダウンでないファイルがあります: {relative}")
            before = read_bytes(output_path(workspace, relative))
        after = files.get(relative)
        if before != after:
            kind = "create" if before is None else "delete" if after is None else "update"
            operations.append({"kind": kind, "path": relative, "target": output_path(workspace, relative), "after": after})
    return operations


def term_hits(files):
    """作り直した内容から、避ける言い換えた表現（design-terms.json）を探す。"""
    with open(TERMS, encoding="utf-8") as stream:
        terms = [(re.compile(term["avoid"]), term["avoid"], term["use"]) for term in json.load(stream)["terms"]]
    hits = []
    for relative in sorted(files):
        for number, line in enumerate(files[relative].decode("utf-8").splitlines(), start=1):
            for pattern, avoid, use in terms:
                if pattern.search(line):
                    hits.append({"path": f"{relative}:{number}", "avoid": avoid, "use": use})
    return hits


def write_bytes(target, data):
    if data is None:
        os.remove(target)
        return
    os.makedirs(os.path.dirname(target), exist_ok=True)
    temporary = f"{target}.yde-{uuid.uuid4().hex}.tmp"
    try:
        with open(temporary, "wb") as stream:
            stream.write(data)
        os.replace(temporary, target)
    finally:
        if os.path.exists(temporary):
            os.remove(temporary)


def main():
    parser = argparse.ArgumentParser(description="確定した設計のレコードから、定義書のマークダウン（docs/design/）を作り直す")
    parser.add_argument("--workspace", default=os.path.dirname(SCRIPTS), help="設計ワークスペース（既定は samples/todos-sysdev）")
    parser.add_argument("--apply", action="store_true", help="予定を適用する")
    parser.add_argument("--check", action="store_true", help="差分があれば失敗する")
    options = parser.parse_args()
    workspace = os.path.abspath(options.workspace)
    work = os.path.join(REPOSITORY, "scratchpad", "design-docs", uuid.uuid4().hex)
    try:
        if options.apply and options.check:
            raise Stop("--apply と --check は同時に指定できません")
        if not os.path.isfile(os.path.join(workspace, ".yde", "workspace.yaml")):
            raise Stop("設計ワークスペースが見つかりません")
        os.makedirs(os.path.join(work, "workspace"))
        files = render(workspace, work)
        operations = file_plan(workspace, files)
        hits = term_hits(files)
        print(json.dumps({"files": len(files),
                          "operations": [{"kind": operation["kind"], "path": operation["path"]} for operation in operations],
                          "terms": hits,
                          "apply": options.apply}, indent=2, ensure_ascii=False))
        if options.check and operations:
            raise Stop("定義書のマークダウンが最新ではありません。予定を確認して --apply で作り直してください")
        if options.check and hits:
            raise Stop("定義書のマークダウンに、避ける言い換えた表現があります（terms）。元のレコード・ビュー・レポートの文言を、使う用語に直してください")
        if options.apply:
            for operation in operations:
                write_bytes(operation["target"], operation["after"])
            # 空になったフォルダを残さない
            for folder, _, _ in sorted(os.walk(os.path.join(workspace, OUTPUT_ROOT)), key=lambda entry: -len(entry[0])):
                if not os.listdir(folder):
                    os.rmdir(folder)
    except Stop as stop:
        print(str(stop), file=sys.stderr)
        return 1
    finally:
        shutil.rmtree(work, ignore_errors=True)
    return 0


if __name__ == "__main__":
    sys.exit(main())
