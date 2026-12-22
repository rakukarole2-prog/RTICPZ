# RTICPZ Settings Batch 07 — Feature Placement (301–350)

Date: 2026-12-22
Scope: 50 additional settings, numbered 301–350.
Placement rule: every control is appended to its existing feature group in MainActivity.kt. No duplicate feature group or separate generic panel is created.

| No. | Feature group | Setting |
|---:|---|---|
| 301 | Video Manager | Video processing notification preference |
| 302 | Video Manager | Thumbnail change confirmation |
| 303 | Video Manager | Private video preview preference |
| 304 | Video Manager | Content warning review reminder |
| 305 | Video Manager | Schedule visibility summary |
| 306 | Video Manager | Video archive confirmation |
| 307 | Video Manager | Restore archived video preference |
| 308 | Video Manager | Bulk action review summary |
| 309 | Per-video Analytics | Analytics metric explanation |
| 310 | Per-video Analytics | Retention comparison period |
| 311 | Per-video Analytics | Traffic source privacy threshold |
| 312 | Per-video Analytics | Hide low-sample audience breakdowns |
| 313 | Per-video Analytics | Export report format preference |
| 314 | Per-video Analytics | Analytics alert threshold |
| 315 | Per-video Analytics | Compare selected videos |
| 316 | Per-video Analytics | Analytics data refresh preference |
| 317 | Creator Tasks | Task reminder frequency |
| 318 | Creator Tasks | Task completion confirmation |
| 319 | Creator Tasks | Task eligibility explanation |
| 320 | Creator Tasks | Task deadline calendar reminder |
| 321 | Creator Tasks | Task evidence privacy |
| 322 | Creator Tasks | Task review explanation |
| 323 | Creator Tasks | Task notification quiet hours |
| 324 | Digital Gifts | Gift feature availability notice |
| 325 | Digital Gifts | Gift sender display preference |
| 326 | Digital Gifts | Gift animation sound preference |
| 327 | Digital Gifts | Gift receipt notification preference |
| 328 | Digital Gifts | Gift spending confirmation requirement |
| 329 | Digital Gifts | Gift history privacy preference |
| 330 | Digital Gifts | Gift feature safety information |
| 331 | Channel Membership | Membership feature availability notice |
| 332 | Channel Membership | Membership benefit description visibility |
| 333 | Channel Membership | Member content label preference |
| 334 | Channel Membership | Membership reminder frequency |
| 335 | Channel Membership | Membership privacy explanation |
| 336 | Channel Membership | Membership cancellation information |
| 337 | Community Posts | Community post preview preference |
| 338 | Community Posts | Poll result visibility preference |
| 339 | Community Posts | Post attachment review reminder |
| 340 | Community Posts | Community post schedule confirmation |
| 341 | Community Posts | Community post edit confirmation |
| 342 | Community Posts | Community post notification preference |
| 343 | Community Posts | Community post audience summary |
| 344 | Creator Promotions | Promotion disclosure reminder |
| 345 | Creator Promotions | Promotion content preview |
| 346 | Creator Promotions | Promotion audience summary |
| 347 | Creator Promotions | Promotion end-date reminder |
| 348 | Creator Promotions | Promotion request confirmation |
| 349 | Creator Promotions | Promotion status notification preference |
| 350 | Creator Promotions | Promotion privacy review reminder |

## Placement and implementation status

- Added these 50 labels to the corresponding existing groups in `MainActivity.kt`.
- Existing settings renderer is reused; this batch does not add a second copy of the groups.
- Most controls currently render through the existing local-preference renderer. Their presence does not prove that video management, analytics, tasks, gifts, memberships, community publishing or promotions services are connected.
- Payment, gift, membership, promotion approval and analytics actions require secure backend/provider services; do not represent these as active transactions.
- Verify actual per-feature entry points and test on a physical Android device before calling the placement complete.
- Debug build status must be checked separately. This is not a signed release APK.
