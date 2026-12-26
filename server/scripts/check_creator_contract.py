#!/usr/bin/env python3
"""Static source-contract checks for authenticated creator read APIs."""
from pathlib import Path

repo = Path(__file__).resolve().parents[2]
api = (repo / "server/src/main/kotlin/com/rticpz/server/Application.kt").read_text(encoding="utf-8")
schema = (repo / "server/db/migrations/001_initial_schema.sql").read_text(encoding="utf-8")
rls = (repo / "server/db/migrations/002_supabase_private_test_rls.sql").read_text(encoding="utf-8")
openapi = (repo / "server/openapi.yaml").read_text(encoding="utf-8")

def route(path, next_path):
    return api.split(f'get("{path}")', 1)[1].split(f'get("{next_path}")', 1)[0]

analytics = route("/creator/analytics", "/creator/eligibility")
eligibility = route("/creator/eligibility", "/creator/ledger")
ledger = route("/creator/ledger", "/feed")
checks = {
    "Creator analytics requires authenticated identity": "authenticated(call)" in analytics,
    "Creator analytics scopes metrics to current owner": "creator_id=eq.$uid" in analytics,
    "Creator analytics pagination is bounded": "limit !in 1..50" in analytics and "offset !in 0..10_000" in analytics,
    "Creator analytics selects only aggregate metrics": "views,watch_seconds,completions,booms,boomers,comments" in analytics,
    "Eligibility requires authentication": "authenticated(call)" in eligibility,
    "Eligibility scopes row to current user": "user_id=eq.$uid" in eligibility,
    "Ledger requires authentication": "authenticated(call)" in ledger,
    "Ledger scopes entries to current account": "account_user_id=eq.$uid" in ledger,
    "Ledger pagination is bounded": "limit !in 1..50" in ledger and "offset !in 0..10_000" in ledger,
    "Metrics schema stores server aggregate counters": "CREATE TABLE creator_daily_metrics" in schema and "watch_seconds BIGINT" in schema,
    "Metrics RLS is owner-only": "CREATE POLICY metrics_self ON creator_daily_metrics FOR SELECT USING (creator_id = rticpz_current_user_id())" in rls,
    "Eligibility RLS is owner-only": "CREATE POLICY eligibility_self ON creator_eligibility FOR SELECT USING (user_id = rticpz_current_user_id())" in rls,
    "Ledger RLS is account-owner-only": "CREATE POLICY ledger_self ON financial_ledger FOR SELECT USING (account_user_id = rticpz_current_user_id())" in rls,
    "OpenAPI documents creator analytics": "/creator/analytics:" in openapi,
    "OpenAPI documents creator eligibility": "/creator/eligibility:" in openapi,
    "OpenAPI documents creator ledger": "/creator/ledger:" in openapi,
}
failed = [name for name, ok in checks.items() if not ok]
for name, ok in checks.items():
    print(("PASS" if ok else "FAIL") + ": " + name)
if failed:
    raise SystemExit(f"{len(failed)} creator API contract check(s) failed")
print(f"Creator API contract verified: {len(checks)} checks.")
