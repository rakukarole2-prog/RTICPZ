# RTICPZ Security and Release Gates

- [ ] Passwords stored only with Argon2id or vetted adaptive hash; no plaintext.
- [ ] Verification and recovery challenges are short-lived, single-use, hashed, rate-limited and do not reveal account existence.
- [ ] Access tokens are short-lived; refresh tokens rotate and are stored hashed; reuse revokes sessions.
- [ ] Server authorization applies to every profile/media/comment/analytics request; client flags never grant access.
- [ ] Private media storage is non-public; signed access follows server permission checks.
- [ ] Upload MIME/signature, size, malware scanning, quarantine and sandboxed transcoding tested.
- [ ] Rate limits, spam prevention, reporting and safe errors tested.
- [ ] Age suitability and teen/child safety enforced before feed, search and playback.
- [ ] Block, private profile, deleted content and moderation status apply across feeds, search and shared links.
- [ ] Moderator/admin access has least privilege, MFA and auditable actions.
- [ ] Export/deletion, retention policy and backup cleanup tested.
- [ ] Secrets stay out of source control and are rotated if exposed.
- [ ] TLS, monitoring, incident response, backups and restore drills ready.
- [ ] Ads, gifts, rewards and payouts remain off until legal/payment/age/fraud checks pass.
- [ ] Multi-account privacy tests and real-device Android QA pass before public launch.
