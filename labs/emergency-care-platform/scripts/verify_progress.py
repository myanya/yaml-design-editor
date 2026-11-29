"""進捗検証の互換入口。検証内容は assurance/tests/suites/progress.yaml。"""
import sys
from run_checks import main
if __name__ == '__main__':
    sys.argv.extend(['--suite', 'assurance/tests/suites/progress.yaml'])
    main()
