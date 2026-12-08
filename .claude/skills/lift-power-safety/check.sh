#!/bin/sh
# Runs LiftPowerSafetyTest and prints its summary and any counterexample, which Gradle hides.
# Extra arguments go to Gradle, such as --offline.
cd "$(dirname "$0")/../../.." || exit 1
./gradlew :TeamCode:testDebugUnitTest --tests '*.LiftPowerSafetyTest' "$@"
status=$?
python3 - <<'EOF'
import glob
import xml.etree.ElementTree as ET

reports = glob.glob('TeamCode/build/test-results/testDebugUnitTest/TEST-*LiftPowerSafetyTest.xml')
if not reports:
    print('lift-power-safety: no test report. The build failed before the check ran.')
for report in reports:
    suite = ET.parse(report).getroot()
    print(f"lift-power-safety: {suite.get('tests')} checks, {suite.get('failures')} failed, {suite.get('time')} s")
    print((suite.findtext('system-out') or '').strip())
    for case in suite.iter('testcase'):
        failure = case.find('failure')
        if failure is not None:
            message = (failure.text or '').split('\n\tat ')[0]
            print(f"\nFAILED {case.get('name')}\n{message}")
EOF
exit $status
