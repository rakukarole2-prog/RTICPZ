# RTICPZ Settings Batch 05 Audit

Date: 2026-12-22
Scope: settings 201–250 (50 controls) in the existing 124-feature / 391-setting plan.
Rule: reuse the existing canonical groups and controls. No duplicate group or new feature panel is created.

## Numbered settings 201–250

| No. | Canonical group | Setting | Behavior / status |
|---:|---|---|---|
| 201 | BOOM & BOOMER | Abuse rate limits (backend required) | Locked; server enforcement required |
| 202 | Subs & Audience | Block/report (backend required) | Locked; moderation service required |
| 203 | Reports & Blocks | Report status (backend required) | Locked; server status required |
| 204 | Reports & Blocks | Blocked accounts (backend required) | Locked; account safety service required |
| 205 | Reports & Blocks | Muted accounts (backend required) | Locked; account safety service required |
| 206 | Reports & Blocks | Appeal guidance | Local guidance preference |
| 207 | Creator Desk | Audience insight privacy | Local toggle; defaults ON |
| 208 | Creator Desk | Analytics export (service required) | Locked; analytics service required |
| 209 | Creator Profile | Profile layout | Local choice |
| 210 | Creator Profile | Featured content | Local toggle |
| 211 | Creator Profile | Creator sections | Local toggle |
| 212 | Creator Profile | Public profile preview | Local toggle |
| 213 | Creator Profile | Link visibility | Local choice |
| 214 | Creator Profile | Channel name and handle | Local text field |
| 215 | Creator Profile | Channel description | Local text field |
| 216 | Creator Profile | Profile image and banner | Local toggle |
| 217 | Creator Profile | Featured video selection | Local toggle |
| 218 | Creator Profile | Homepage section visibility | Local toggle |
| 219 | Creator Profile | External link review | Local toggle |
| 220 | Creator Profile | Public channel preview | Local toggle |
| 221 | Creator Profile | Creator contact visibility privacy | Local toggle |
| 222 | Podcast Episodes | New episode alerts | Local toggle |
| 223 | Podcast Episodes | Remember podcast position | Local toggle |
| 224 | Podcast Episodes | Audio data saver | Local toggle |
| 225 | Podcast Episodes | Episode sort order | Local choice |
| 226 | Podcast Episodes | Autoplay next episode | Local toggle |
| 227 | Podcast Episodes | Episode download preference | Local toggle |
| 228 | Podcast Episodes | Episode title and description defaults | Local text field |
| 229 | Podcast Episodes | Episode artwork | Local toggle |
| 230 | Podcast Episodes | Episode language | Local choice |
| 231 | Podcast Episodes | Episode visibility | Local choice |
| 232 | Podcast Episodes | Release schedule | Local choice |
| 233 | Podcast Episodes | Transcript/caption availability | Local toggle |
| 234 | Podcast Episodes | Comment controls | Local toggle |
| 235 | Podcast Episodes | Episode rights declaration | Local toggle |
| 236 | Live | Live creator alerts | Local toggle |
| 237 | Live | Safety reminder before broadcast | Local toggle |
| 238 | Live | Live audience (backend required) | Locked; live service required |
| 239 | Live | Moderator controls (backend required) | Locked; moderation service required |
| 240 | Live | Stream quality | Local choice |
| 241 | Live | Chat unavailable until moderation is ready | Locked; moderation service required |
| 242 | Live | Pre-live privacy check | Local toggle |
| 243 | Live | Audience eligibility restrictions | Local toggle; enforcement requires backend |
| 244 | Live | Moderator safety checklist | Local toggle |
| 245 | Live | Chat controls locked until moderation | Locked; moderation service required |
| 246 | Live | Live replay visibility preference | Local choice |
| 247 | Live | End stream confirmation | Local toggle |
| 248 | Live | Report live broadcast route (backend required) | Locked; reporting service required |
| 249 | Ads and payments | Personalized ad preference | Local toggle; defaults OFF |
| 250 | Ads and payments | Ad transparency information | Local preference control |

## Code changes in this batch

- Reused the existing BOOM & BOOMER, Subs & Audience, Reports & Blocks, Creator Desk, Creator Profile, Podcast Episodes, Live and Ads and payments groups.
- Added no duplicate settings or feature groups.
- Creator profile channel name/handle and podcast episode title/description now render as text fields instead of generic toggles.
- Audience insight privacy now defaults ON.
- Existing generic controls save local choices on interaction; server-required controls remain visibly locked.
- Existing per-feature reset remains limited to that feature's local preferences.

## Status and limitations

- **CODE PRESENT / LOCAL:** local toggles, choices and text fields use the existing Android SharedPreferences renderer.
- **BACKEND REQUIRED / LOCKED:** abuse rate limits, block/report actions, report status, blocked/muted account lists, analytics export, live audience, moderator/chat controls, live reporting and other explicitly backend-required actions are not online services yet.
- **DEVICE QA REQUIRED:** verify the settings screens, text entry, reset, accessibility, persistence after app restart and touch targets on a physical Android device.
- **BUILD QA:** the GitHub Actions Debug APK workflow must pass for this commit. A successful Debug build is not a signed release APK and does not prove backend functionality.
