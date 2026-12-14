"""POSTs every sample in triage-samples.json to /triage and prints the outcome.

Not a test: a quick way to call the running app 20 times and look at the results.
Usage: python3 scripts/triage_run.py [base-url]     (default http://localhost:8080)
"""
import json
import pathlib
import sys
import urllib.error
import urllib.request

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
samples = json.loads((pathlib.Path(__file__).parent / "triage-samples.json").read_text())

counts = {}
for i, ticket in enumerate(samples, 1):
    req = urllib.request.Request(f"{BASE}/triage", data=json.dumps(ticket).encode(),
                                 headers={"Content-Type": "application/json"}, method="POST")
    try:
        with urllib.request.urlopen(req, timeout=120) as r:
            status, body = r.status, json.loads(r.read())
    except urllib.error.HTTPError as e:
        status, body = e.code, json.loads(e.read() or b"{}")
    counts[status] = counts.get(status, 0) + 1
    if status == 200:
        line = f"{body['severity']:8} {body['component']:9} {body['suggestedOwner']:10} {body['summary']}"
    else:
        line = body.get("detail", body)
    print(f"{i:2} [{status}] {ticket['title'][:28]:28} | {line}")

print("\nstatus counts:", counts)
