#!/usr/bin/env python3
"""Print failing JUnit tests as GitHub annotations.

Raw workflow logs are not always reachable from the agent sandbox, so CI mirrors
test failures into the checks API where they can be read programmatically.
"""
import glob
import xml.etree.ElementTree as ET

count = 0
for path in sorted(glob.glob("app/build/test-results/testDebugUnitTest/*.xml")):
    root = ET.parse(path).getroot()
    for case in root.iter("testcase"):
        problems = list(case.findall("failure")) + list(case.findall("error"))
        for problem in problems:
            message = (problem.get("message") or problem.text or "").replace("\n", " ")[:280]
            print(
                f"::error title=Test {case.get('classname')}.{case.get('name')}::{message}"
            )
            count += 1
print(f"reported {count} failing test(s)")
