# RTICPZ Settings Batch 05 Audit

Date: 2026-12-22
Scope: settings 201–250 (50 controls), continuing the first 200 controls already recorded in batches 01–04.
Rule: continue the same canonical groups. No duplicate group or new feature panel is created.

## Numbered settings 201–250

| No. | Canonical group | Setting | Behavior / status |
|---:|---|---|---|
| 201 | Creator Desk | Audience insight privacy | Local toggle; defaults ON |
| 202 | Creator Desk | Analytics export (service required) | Locked; analytics service required |
| 203 | Creator Profile | Profile layout | Local choice |
| 204 | Creator Profile | Featured content | Local toggle |
| 205 | Creator Profile | Creator sections | Local toggle |
| 206 | Creator Profile | Public profile preview | Local toggle |
| 207 | Creator Profile | Link visibility | Local choice |
| 208 | Creator Profile | Channel name and handle | Local text field |
| 209 | Creator Profile | Channel description | Local text field |
| 210 | Creator Profile | Profile image and banner | Local toggle |
| 211 | Creator Profile | Featured video selection | Local toggle |
| 212 | Creator Profile | Homepage section visibility | Local toggle |
| 213 | Creator Profile | External link review | Local toggle |
| 214 | Creator Profile | Public channel preview | Local toggle |
| 215 | Creator Profile | Creator contact visibility privacy | Local toggle |
| 216 | Podcast Episodes | New episode alerts | Local toggle |
| 217 | Podcast Episodes | Remember podcast position | Local toggle |
| 218 | Podcast Episodes | Audio data saver | Local toggle |
| 219 | Podcast Episodes | Episode sort order | Local choice |
| 220 | Podcast Episodes | Autoplay next episode | Local toggle |
| 221 | Podcast Episodes | Episode download preference | Local toggle |
| 222 | Podcast Episodes | Episode title and description defaults | Local text field |
| 223 | Podcast Episodes | Episode artwork | Local toggle |
| 224 | Podcast Episodes | Episode language | Local choice |
| 225 | Podcast Episodes | Episode visibility | Local choice |
| 226 | Podcast Episodes | Release schedule | Local choice |
| 227 | Podcast Episodes | Transcript/caption availability | Local toggle |
| 228 | Podcast Episodes | Comment controls | Local toggle |
| 229 | Podcast Episodes | Episode rights declaration | Local toggle |
| 230 | Live | Live creator alerts | Local toggle |
| 231 | Live | Safety reminder before broadcast | Local toggle |
| 232 | Live | Live audience (backend required) | Locked; live service required |
| 233 | Live | Moderator controls (backend required) | Locked; moderation service required |
| 234 | Live | Stream quality | Local choice |
| 235 | Live | Chat unavailable until moderation is ready | Locked; moderation service required |
| 236 | Live | Pre-live privacy check | Local toggle |
| 237 | Live | Audience eligibility restrictions | Local toggle; enforcement requires backend |
| 238 | Live | Moderator safety checklist | Local toggle |
| 239 | Live | Chat controls locked until moderation | Locked; moderation service required |
| 240 | Live | Live replay visibility preference | Local choice |
| 241 | Live | End stream confirmation | Local toggle |
| 242 | Live | Report live broadcast route (backend required) | Locked; reporting service required |
| 243 | Ads and payments | Personalized ad preference | Local toggle; defaults OFF |
| 244 | Ads and payments | Ad transparency information | Local preference control |
| 245 | Ads and payments | Campaign review alerts | Local toggle |
| 246 | Ads and payments | Ad suitability preference | Local toggle |
| 247 | Ads and payments | Payment status (backend required) | Locked; payment provider required |
| 248 | Ads and payments | Payouts locked pending checks | Locked; legal, age and payment checks required |
| 249 | Ads and payments | Ad category suitability | Local toggle |
| 250 | Ads and payments | Ad personalization controls | Local toggle; defaults OFF |

## Code changes in this batch

- Reused the existing Creator Desk, Creator Profile, Podcast Episodes, Live and Ads and payments groups.
- No duplicate settings or feature groups were added.
- Creator profile channel name/handle and podcast episode title/description now render as text fields instead of generic toggles.
- Audience insight privacy now defaults ON.
- Existing generic controls save local choices on interaction; server-required controls remain visibly locked.
- Existing per-feature reset remains limited to that feature's local preferences.

## Status and limitations

- **CODE PRESENT / LOCAL:** local toggles, choices and text fields use the existing Android SharedPreferences renderer.
- **BACKEND REQUIRED / LOCKED:** analytics export, live audience, moderator/chat controls, live reporting, payment status and payout functions are not online services yet.
- **DEVICE QA REQUIRED:** verify settings screens, text entry, reset, accessibility, persistence after app restart and touch targets on a physical Android device.
- **BUILD QA:** the GitHub Actions Debug APK workflow must pass for this commit. A successful Debug build is not a signed release APK and does not prove backend functionality.
