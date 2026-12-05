"""版照合の互換入口。照合範囲は assurance/tests/policy.yaml。"""
import sys
from run_checks import ROOT, main
if __name__ == '__main__':
    path = sys.argv[1] if len(sys.argv) > 1 else str(ROOT / 'assurance/evidence/yaml-tests-15.json')
    sys.argv[1:] = ['--check-evidence', path]
    main()
