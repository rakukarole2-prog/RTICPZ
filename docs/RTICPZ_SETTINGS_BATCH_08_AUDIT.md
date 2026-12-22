# RTICPZ Settings Batch 08 — Final Settings (351–391)

Date: 2026-12-22
Scope: Final 41 settings. These are settings within existing feature groups, not new features.

| No. | Existing feature group | Setting |
|---:|---|---|
| 351 | Video Manager | Upload version history preference |
| 352 | Video Manager | Confirm before replacing source media |
| 353 | Video Manager | Thumbnail preview before saving |
| 354 | Video Manager | Processing failure notification |
| 355 | Video Manager | Visibility expiry reminder |
| 356 | Video Manager | Archive retention reminder |
| 357 | Per-video Analytics | Compare audience retention by upload version |
| 358 | Per-video Analytics | Engaged viewing trend |
| 359 | Per-video Analytics | Returning viewer trend comparison |
| 360 | Per-video Analytics | Minimum sample-size warning |
| 361 | Per-video Analytics | Analytics report time zone |
| 362 | Per-video Analytics | Privacy threshold explanation |
| 363 | Creator Tasks | Pause task reminders |
| 364 | Creator Tasks | Completed task history visibility |
| 365 | Creator Tasks | Task progress milestone alerts |
| 366 | Creator Tasks | Eligibility rule change notification |
| 367 | Creator Tasks | Incomplete task reminder |
| 368 | Creator Tasks | Reward terms acknowledgement |
| 369 | Digital Gifts | Gift animation display preference |
| 370 | Digital Gifts | Gift recipient identity privacy |
| 371 | Digital Gifts | Daily gift limit information |
| 372 | Digital Gifts | Report inappropriate gift activity |
| 373 | Digital Gifts | Gift refund help information |
| 374 | Digital Gifts | Gift receipt history visibility |
| 375 | Channel Membership | Membership tier comparison display |
| 376 | Channel Membership | Next renewal date reminder |
| 377 | Channel Membership | Membership benefit change notification |
| 378 | Channel Membership | Member-only post preview preference |
| 379 | Channel Membership | Membership billing help shortcut |
| 380 | Community Posts | Confirm poll vote submission |
| 381 | Community Posts | Community post edit history visibility |
| 382 | Community Posts | Hide poll results until voting ends |
| 383 | Community Posts | Attachment alternative-text reminder |
| 384 | Community Posts | Community comment review summary |
| 385 | Community Posts | Confirm community post deletion |
| 386 | Creator Promotions | Campaign budget threshold warning |
| 387 | Creator Promotions | Promotion region targeting summary |
| 388 | Creator Promotions | Creative ownership confirmation |
| 389 | Creator Promotions | Ad disclosure preview before submission |
| 390 | Creator Promotions | Promotion pause confirmation |
| 391 | Creator Promotions | Campaign performance summary preference |

## Implementation status

- The 41 labels were appended to the existing seven feature groups in MainActivity.kt.
- No new feature group was created.
- The existing local settings renderer is reused. These controls do not by themselves activate backend functions, analytics, payments, gifts, memberships, campaigns, or publishing.
- Server-dependent actions must remain unavailable until secure backend, provider, privacy and age-safety requirements are implemented and tested.
- This completes the numerical settings list: 350 previously recorded + 41 = 391. It does not certify that all 124 features have been fully mapped or that every setting is correctly routed in the app. A separate 124-feature placement audit remains necessary.
