import sys
from pathlib import Path
from xml.etree import ElementTree

for report in Path(sys.argv[1]).rglob("*.xml"):
    for case in ElementTree.parse(report).iter("testcase"):
        for problem in case.findall("failure") + case.findall("error"):
            details = (problem.text or problem.get("message") or "").splitlines()
            print(f"{case.get('classname')}.{case.get('name')}")
            print("\n".join(details[:60]))
