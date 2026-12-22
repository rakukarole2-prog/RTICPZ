# RTICPZ Trust, Privacy and Safety Baseline

This is a required launch gate, not optional polish.

## Account and privacy defaults
- Use privacy-protective defaults for young users. Do not expose precise location, contact details, school, routine, or identity documents in public profiles.
- Do not add direct messaging or public live chat until robust moderation, reporting, blocking, rate limits and age-appropriate safeguards are ready.
- Collect the minimum account data needed. Never put passwords, OTPs, service-role keys or private credentials in app code or Git.
- Provide clear privacy settings, account deletion and data-retention disclosures.

## User-generated content
- Add report, block and mute controls at profile, post and comment level.
- Add moderation review queues, audit trails, appeals and repeat-abuse controls before public launch.
- Add copyright ownership declarations, takedown handling and appeals before media publishing is opened to everyone.
- Do not allow user-generated audio/video uploads to bypass file validation, malware scanning, size limits or moderation workflows.

## Live and monetization
- Keep live streaming, gifts, paid memberships, advertising payouts and financial transactions disabled until legal, age, guardian, fraud, tax, payment-provider and moderation requirements have been independently reviewed.
- Never display demo earnings as withdrawable money.
- Make ads clearly labeled and apply age-appropriate ad suitability controls.

## Release gates
1. Security review of database policies, storage policies and API permissions.
2. Abuse and moderation workflow tests.
3. Privacy notice, terms, copyright policy and community rules.
4. Test on real Android devices and slow/unstable networks.
5. Signed release build, crash testing and rollback plan.
