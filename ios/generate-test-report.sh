#!/bin/bash
# Runs Swift tests and generates an HTML report by parsing console output.
# Usage: cd ios && ./generate-test-report.sh

set -uo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
cd "$SCRIPT_DIR"

REPORT_DIR="$SCRIPT_DIR/build/reports/tests"
HTML_PATH="$REPORT_DIR/index.html"
LOG_PATH="$REPORT_DIR/test-output.log"

mkdir -p "$REPORT_DIR"

echo "Running tests..."
swift test 2>&1 | tee "$LOG_PATH"
TEST_EXIT=${PIPESTATUS[0]}

echo "Generating HTML report..."

python3 - "$LOG_PATH" "$HTML_PATH" <<'PYTHON_SCRIPT'
import sys
import re
from datetime import datetime
from html import escape

log_path, html_path = sys.argv[1], sys.argv[2]

with open(log_path) as f:
    log = f.read()

# Parse individual test cases
# Format: Test Case '-[Module.Class testMethod]' passed (0.123 seconds).
case_pattern = re.compile(
    r"Test Case '-\[(\S+)\.(\S+)\s+(\S+)\]' (passed|failed) \((\S+) seconds\)\."
)

suites = {}
for m in case_pattern.finditer(log):
    module, cls, method, result, time_str = m.groups()
    suite_name = f"{module}.{cls}"
    if suite_name not in suites:
        suites[suite_name] = {"name": suite_name, "cases": []}
    suites[suite_name]["cases"].append({
        "name": method,
        "classname": suite_name,
        "time": float(time_str),
        "status": "passed" if result == "passed" else "failed",
    })

# Parse failure messages
# Format: <file>:<line>: error: -[Module.Class testMethod] : <message>
fail_pattern = re.compile(
    r":\d+: error: -\[(\S+)\.(\S+)\s+(\S+)\] : (.+)"
)
fail_messages = {}
for m in fail_pattern.finditer(log):
    module, cls, method, message = m.groups()
    fail_messages[f"{module}.{cls}.{method}"] = message

# Attach failure messages
for sd in suites.values():
    for c in sd["cases"]:
        key = f"{c['classname']}.{c['name']}"
        if key in fail_messages:
            c["message"] = fail_messages[key]
        else:
            c["message"] = ""

# Summary from the 'All tests' line
summary_match = re.search(
    r"Executed (\d+) tests?, with (\d+) failures? \((\d+) unexpected\) in ([\d.]+)",
    log
)
if summary_match:
    total_tests = int(summary_match.group(1))
    total_failures = int(summary_match.group(2))
    total_time = float(summary_match.group(4))
else:
    total_tests = sum(len(s["cases"]) for s in suites.values())
    total_failures = sum(1 for s in suites.values() for c in s["cases"] if c["status"] == "failed")
    total_time = sum(c["time"] for s in suites.values() for c in s["cases"])

total_passed = total_tests - total_failures
overall = "PASSED" if total_failures == 0 else "FAILED"
badge_color = "#4caf50" if overall == "PASSED" else "#f44336"
now = datetime.now().strftime("%Y-%m-%d %H:%M:%S")

def status_icon(s):
    return {"passed": "&#x2705;", "failed": "&#x274C;"}.get(s, "?")

def status_class(s):
    return {"passed": "pass", "failed": "fail"}.get(s, "")

rows = ""
for sd in suites.values():
    s_passed = sum(1 for c in sd["cases"] if c["status"] == "passed")
    s_failed = sum(1 for c in sd["cases"] if c["status"] == "failed")
    s_time = sum(c["time"] for c in sd["cases"])
    rows += f"""<tr class="suite-header"><td colspan="4"><strong>{escape(sd["name"])}</strong>
        &mdash; {len(sd["cases"])} tests, {s_failed} failures ({s_time:.3f}s)</td></tr>\n"""
    for c in sd["cases"]:
        msg_cell = f'<div class="failure-msg">{escape(c["message"])}</div>' if c["message"] else ""
        rows += f"""<tr class="{status_class(c["status"])}">
            <td>{status_icon(c["status"])}</td>
            <td>{escape(c["classname"])}</td>
            <td>{escape(c["name"])}{msg_cell}</td>
            <td class="time">{c["time"]:.3f}s</td></tr>\n"""

html = f"""<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>iOS Test Report &mdash; LoginFeature</title>
<style>
  * {{ box-sizing: border-box; margin: 0; padding: 0; }}
  body {{ font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
         background: #f5f5f5; color: #333; padding: 24px; }}
  .container {{ max-width: 960px; margin: 0 auto; }}
  h1 {{ font-size: 1.6rem; margin-bottom: 16px; }}
  .summary {{ display: flex; gap: 16px; flex-wrap: wrap; margin-bottom: 24px; }}
  .card {{ background: #fff; border-radius: 8px; padding: 16px 20px; box-shadow: 0 1px 3px rgba(0,0,0,0.1);
           flex: 1; min-width: 140px; text-align: center; }}
  .card .value {{ font-size: 2rem; font-weight: 700; }}
  .card .label {{ font-size: 0.85rem; color: #666; margin-top: 4px; }}
  .badge {{ display: inline-block; color: #fff; background: {badge_color}; border-radius: 4px;
            padding: 4px 12px; font-weight: 600; font-size: 0.9rem; }}
  table {{ width: 100%; border-collapse: collapse; background: #fff; border-radius: 8px;
           overflow: hidden; box-shadow: 0 1px 3px rgba(0,0,0,0.1); }}
  th {{ background: #fafafa; text-align: left; padding: 10px 12px; font-size: 0.85rem;
       color: #666; border-bottom: 2px solid #eee; }}
  td {{ padding: 8px 12px; border-bottom: 1px solid #f0f0f0; font-size: 0.9rem; vertical-align: top; }}
  tr.suite-header td {{ background: #fafafa; font-size: 0.85rem; color: #555; }}
  tr.pass td {{ }}
  tr.fail td {{ background: #fff5f5; }}
  .failure-msg {{ margin-top: 4px; padding: 6px 8px; background: #fee; border-radius: 4px;
                  font-size: 0.8rem; color: #c00; white-space: pre-wrap; word-break: break-word; }}
  .time {{ text-align: right; font-variant-numeric: tabular-nums; color: #888; }}
  .footer {{ margin-top: 16px; font-size: 0.8rem; color: #999; text-align: center; }}
</style>
</head>
<body>
<div class="container">
  <h1>iOS Test Report &mdash; LoginFeature <span class="badge">{overall}</span></h1>
  <div class="summary">
    <div class="card"><div class="value">{total_tests}</div><div class="label">Tests</div></div>
    <div class="card"><div class="value" style="color:#4caf50">{total_passed}</div><div class="label">Passed</div></div>
    <div class="card"><div class="value" style="color:#f44336">{total_failures}</div><div class="label">Failed</div></div>
    <div class="card"><div class="value">{total_time:.3f}s</div><div class="label">Duration</div></div>
  </div>
  <table>
    <thead><tr><th style="width:32px"></th><th>Class</th><th>Test</th><th class="time" style="width:80px">Time</th></tr></thead>
    <tbody>
{rows}
    </tbody>
  </table>
  <div class="footer">Generated on {now}</div>
</div>
</body>
</html>"""

with open(html_path, "w") as f:
    f.write(html)

print(f"\nReport: {html_path}")
print(f"Result: {overall} — {total_passed}/{total_tests} passed in {total_time:.3f}s")
PYTHON_SCRIPT

exit $TEST_EXIT
