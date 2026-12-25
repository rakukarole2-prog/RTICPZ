#!/usr/bin/env python3
"""Guard the checked-in server migration set against accidental gaps/collisions.

This is a source-integrity check only. It does not connect to Supabase or apply SQL.
Live migrations 010-015 are intentionally listed as unrecovered until their exact
original SQL can be obtained; never synthesize or replay guessed definitions.
"""
from pathlib import Path
import re
import sys

root = Path(__file__).resolve().parents[1]
migration_dir = root / "db" / "migrations"
workflow = root.parent / ".github" / "workflows" / "rticpz-server-ci.yml"

files = sorted(migration_dir.glob("*.sql"))
prefixes = {}
for path in files:
    match = re.match(r"^(\d{3})_", path.name)
    if not match:
        raise SystemExit(f"Migration filename has no three-digit prefix: {path.name}")
    version = match.group(1)
    if version in prefixes:
        raise SystemExit(
            f"Duplicate migration prefix {version}: {prefixes[version]} and {path.name}"
        )
    prefixes[version] = path.name

expected = {
    "001", "002", "003", "004", "005", "006", "007", "008", "009",
    "016", "017", "018", "019",
}
actual = set(prefixes)
if actual != expected:
    raise SystemExit(
        f"Migration source set changed unexpectedly. "
        f"Missing={sorted(expected - actual)} unexpected={sorted(actual - expected)}"
    )

workflow_text = workflow.read_text(encoding="utf-8")
for version, filename in sorted(prefixes.items()):
    if f"db/migrations/{filename}" not in workflow_text:
        raise SystemExit(f"CI does not apply checked-in migration {filename}")

for version in ("010", "011", "012", "013", "014", "015"):
    if version in prefixes:
        raise SystemExit(
            f"Migration {version} was added without removing the explicit recovery gate"
        )

print(
    "Migration source integrity verified: 13 canonical files, no duplicate prefixes; "
    "live source gap 010-015 remains explicitly documented and is not replayed."
)
