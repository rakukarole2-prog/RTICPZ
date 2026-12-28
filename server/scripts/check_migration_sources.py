#!/usr/bin/env python3
"""Guard the canonical private-cloud migration source set against gaps/collisions.

This is a source-integrity check only. It does not connect to Supabase or apply SQL.
The canonical source set is 001-022; the top-level legacy supabase/migrations tree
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

expected = {f"{number:03d}" for number in range(1, 23)}
actual = set(prefixes)
if actual != expected:
    raise SystemExit(
        f"Canonical migration source set mismatch. "
        f"Missing={sorted(expected - actual)} unexpected={sorted(actual - expected)}"
    )

workflow_text = workflow.read_text(encoding="utf-8")
loop_start = workflow_text.find("for migration in db/migrations/002_supabase_private_test_rls.sql")
loop_end = workflow_text.find("          done", loop_start)
if loop_start < 0 or loop_end < 0:
    raise SystemExit("CI canonical migration loop not found")
loop_text = workflow_text[loop_start:loop_end]
for version, filename in sorted(prefixes.items()):
    if version == "001":
        continue  # The baseline schema is created by the CI fixture, not replayed in the private migration loop.
    if f"db/migrations/{filename}" not in loop_text:
        raise SystemExit(f"CI migration loop does not apply checked-in migration {filename}")

ordered = ["db/migrations/" + prefixes["{:03d}".format(number)] for number in range(2, 23)]
positions = [loop_text.find(path) for path in ordered]
if any(position < 0 for position in positions) or positions != sorted(positions):
    raise SystemExit("CI migration loop must apply canonical migrations 002-022 in order")
print("Migration source integrity verified: 22 canonical files, no gaps or duplicate prefixes; CI applies 002-021 in order.")
