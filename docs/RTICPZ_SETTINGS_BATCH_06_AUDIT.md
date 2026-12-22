# RTICPZ Settings Batch 06 — Audit (251–300)

Date: 2026-12-22
Scope: the next 50 numbered controls, continuing after the first 250.
Approach: reuse the existing feature groups and labels; no new feature group or duplicate setting was introduced.

| No. | Existing feature group | Setting | Current behavior / requirement |
|---:|---|---|---|
| 251 | Recommendations | Exclude topics | Local text preference |
| 252 | Recommendations | Reset recommendations | Reset action needs dedicated implementation; currently a generic control |
| 253 | Recommendations | Explain recommendation preference | Local preference; explanatory service not connected |
| 254 | Recommendations | Sensitive-content limits | Local choice |
| 255 | Recommendations | Age-appropriate recommendations locked on | Safety default ON |
| 256 | Categories | Preferred categories | Local category choice |
| 257 | Categories | Excluded categories | Local category choice |
| 258 | Categories | Sort categories | Local sort choice |
| 259 | Categories | Content language filter | Local language choice |
| 260 | Categories | Hide category | Local preference |
| 261 | Categories | Reset category preferences | Reset action needs dedicated implementation; currently a generic control |
| 262 | Movie Library | Movie title and synopsis | Local text field; publishing/catalogue service not connected |
| 263 | Movie Library | Poster/thumbnail selection | Local preference; media picker integration required |
| 264 | Movie Library | Genre and language filters | Local filter choices |
| 265 | Movie Library | Release year and duration | Local metadata preference |
| 266 | Movie Library | Rights-holder and license details | Local text field; rights verification service required |
| 267 | Movie Library | Territory and availability dates | Local text field; rights enforcement service required |
| 268 | Movie Library | Age classification | Local classification choice; review required |
| 269 | Movie Library | Subtitle and audio-track options | Local preference; actual tracks depend on media support |
| 270 | Movie Library | Resume playback preference | Local preference |
| 271 | Movie Library | Report movie rights issue (backend required) | Locked until reporting backend exists |
| 272 | Creator Discovery | Preferred creator topics | Local text preference |
| 273 | Creator Discovery | Hide creator suggestions | Local toggle |
| 274 | Creator Discovery | Recently viewed privacy | Local toggle |
| 275 | Creator Discovery | Profile preview preference | Local toggle |
| 276 | Creator Discovery | Recommendation frequency | Local choice |
| 277 | Video Details | Show description by default | Local toggle |
| 278 | Video Details | Expand details preference | Local toggle |
| 279 | Video Details | Show creator information | Local toggle |
| 280 | Video Details | Show content labels | Local toggle |
| 281 | Video Details | Show upload date | Local toggle |
| 282 | Video Queue | Remember queue | Local toggle |
| 283 | Video Queue | Autoplay next item | Local toggle |
| 284 | Video Queue | Remove played items | Local toggle |
| 285 | Video Queue | Shuffle queue | Local toggle |
| 286 | Video Queue | Clear queue confirmation | Confirmation preference; queue action integration required |
| 287 | Audio Player | Audio playback speed | Local choice |
| 288 | Audio Player | Repeat audio | Local toggle |
| 289 | Audio Player | Remember audio position | Local toggle |
| 290 | Audio Player | Audio quality preference | Local choice |
| 291 | Audio Player | Playback history preference | Local toggle |
| 292 | Audio Player | Background playback where supported | Device/platform capability dependent |
| 293 | Music Library | Licensed catalogue filter | Local filter; licensed catalogue service required |
| 294 | Music Library | Language filter | Local choice |
| 295 | Music Library | Genre filter | Local choice |
| 296 | Music Library | Favorites preference | Local preference; synced favorites service not connected |
| 297 | Music Library | Audio preview quality | Local choice |
| 298 | Music Library | Show usage terms and attribution | Local display preference |
| 299 | Music Library | Search authorized tracks | Local preference; authorized catalogue service required |
| 300 | Music Library | Track license and permitted uses | Display preference; verified license metadata service required |

## Code changes in this batch

- Reused Recommendations, Categories, Movie Library, Creator Discovery, Video Details, Video Queue, Audio Player and Music Library.
- No new feature group or duplicate setting was added.
- Existing renderer now treats campaign dates, budget limit, topic interests, excluded topics, movie title/synopsis, rights-holder/license details, territory/availability dates and preferred creator topics as text-entry fields.
- “Approved creative only” is treated as a safety-default-on control.
- Movie rights reporting is explicitly marked backend-required and remains unavailable until a reporting service is connected.

## Important audit notes

- The current Android screen renderer stores local preferences on-device. It does not create a cloud catalogue, recommendation engine, movie licensing database, music licensing service, synced favorites, or a working queue/media backend.
- “Reset recommendations” and “Reset category preferences” are present in the existing list, but the current generic settings renderer does not implement their dedicated reset actions yet. Do not treat them as working reset buttons.
- Any rights, licensed-catalogue, report, or territory enforcement requires verified server-side services and must not be represented as active merely because a preference is displayed.
- Device QA remains necessary for text fields, selection persistence, reset behavior, playback, accessibility, and touch targets.
- Build verification is tracked separately. A Debug APK build does not mean this feature set is production-ready.
