#!/usr/bin/env python3
"""Guard the canonical private-cloud migration source set against gaps/collisions.

This is a source-integrity check only. It does not connect to Supabase or apply SQL.
The canonical source set is 001-020; the top-level legacy supabase/migrations tree
is intentionally separate and must not be mixed into this sequence.
"""
from pathlib import Path
import re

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

expected = {f"{number:03d}" for number in range(1, 21)}
actual = set(prefixes)
if actual != expected:
    raise SystemExit(
        f"Canonical migration source set mismatch. "
        f"Missing={sorted(expected - actual)} unexpected={sorted(actual - expected)}"
    )

workflow_text = workflow.read_text(encoding="utf-8")
for version, filename in sorted(prefixes.items()):
    if f"db/migrations/{filename}" not in workflow_text:
        raise SystemExit(f"CI does not apply checked-in migration {filename}")

ordered = [f"db/migrations/{prefixes[f'{number:03d}']}" for number in range(2, 21)]
positions = [workflow_text.find(path) for path in ordered]
if any(position < 0 for position in positions) or positions != sorted(positions):
    raise SystemExit("CI migration loop must apply canonical migrations 002-020 in order")

print("Migration source integrity verified: 20 canonical files, no gaps or duplicate prefixes; CI applies 002-019 in order.")
