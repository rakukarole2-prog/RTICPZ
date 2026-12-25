# RTICPZ Fast Quality Fix — Media Upload MIME Validation

## Code change committed
- File: `app/src/main/java/com/rticpz/app/CloudDataActivity.kt`
- Commit: `d0b91f91ce9ed4f02a5938a9ee967f65d583c100`
- Replaced broad `video/*`, `image/*`, `audio/*` acceptance with explicit supported MIME allowlist (common MP4/WebM/MOV/3GPP video, JPEG/PNG/WebP/HEIC/HEIF photos, MP3/MP4/AAC/WAV/OGG/FLAC audio).
- Unknown or generic MIME types now reject before Storage upload instead of accepting any audio/video/image subtype.
- This is client-side validation only; backend/storage must also enforce type/size and inspect actual file contents. MIME headers can be spoofed.

## CI
- New Android workflow is triggered by commit `d0b91f91ce9ed4f02a5938a9ee967f65d583c100`.
- Await workflow completion before considering this fix build-verified.
- Prior Android run #345 for commit `214faee225a16067ed2a1165b797b1837a60778` succeeded.

## Next 30 priority fixes
1. Backend Storage MIME allowlist enforcement.
2. Verify object path UID equals authenticated UID.
3. Reject media metadata whose owner differs from token identity.
4. Verify rights confirmation cannot be bypassed via REST insert.
5. Add signed playback URL only for owner/authorized audience.
6. Add upload cancellation cleanup.
7. Prevent duplicate metadata rows on retry.
8. Add upload progress UI.
9. Validate media title and description server-side.
10. Check server max body size against 100 MB app cap.
11. Test zero-byte file rejection.
12. Test unsupported MIME rejection.
13. Test forged MIME mismatch handling.
14. Test private bucket cross-user read denial.
15. Test private bucket cross-user delete denial.
16. Test token expiry during upload.
17. Test connection timeout and safe retry.
18. Test storage success / metadata failure orphan cleanup.
19. Test metadata success / storage failure prevention.
20. Add storage key uniqueness.
21. Ensure private media excluded from feed endpoints.
22. Test own-media listing authorization.
23. Test BOOM requires visible/authorized media.
24. Test BOOMER requires visible/authorized media.
25. Prevent reactions to pending moderation media.
26. Test Connect target existence and account visibility.
27. Test block relationship excludes interactions.
28. Add rate limits for auth, upload, reactions and comments.
29. Add live-device upload/list/logout verification.
30. Document any failed checks and block APK release if unresolved.

## Truth
The code change is committed. It has not yet been confirmed by the new CI run or real Android device test. This app remains private owner testing, not public release-ready.
