# Plan: Spam Blocker

**Goal:** An Android app that blocks incoming calls from numbers not in the user's contacts.
**Status:** Version 1.0.0 released. Compatibility tests are postponed
**Updated:** 2026-12-22

## Context
- **Environment:** Windows 11, Git 2.56, Android Studio 2026.2.3 (bundled JDK 25), SDK in `C:\Android\Sdk`, emulator with Android 37.0.
- **Material:** New project in `C:\dev\spam-blocker`. Design in [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).
- **Working mode:** The assistant writes one phase at a time and explains it. The user reviews before the next phase.
- **Git:** one branch and one pull request per phase. Only the user merges.

## Review
| Severity | Finding | Proposed action |
|---|---|---|
| Critical | Holding `READ_CONTACTS` would make contacts reach the blocking rule | Never request it; check the merged manifest automatically |
| Critical | Legitimate unknown callers (deliveries, hospitals, schools) are blocked | History, allowlist, quick off switch, silence mode |
| Limitation | Hidden numbers are not sent to screening apps | Explain it in the UI |
| Limitation | Phone manufacturers can change call behavior | Test on a real phone |

**Verified:** platform rules in the official Android reference; library versions in the public Maven repositories.
**Versions:** confirmed by the first build, after the two fixes in the log.

## Phases

### Phase 0: Environment
- [x] **GATE:** architecture and installation approved (2026-12-22)
- [x] (assistant) Install Android Studio with winget. **Validate:** the bundled JDK responds. **Undo:** uninstall
- [x] (user) Finish the setup wizard: accept the licenses, download the SDK and an emulator. **Validate:** `adb --version` responds. **Undo:** uninstall

### Phase 1: Project skeleton
- [x] (assistant) Initialize Git; create `:app` and `:domain`, the version catalog and Hilt. **Validate:** `gradlew assembleDebug` passes and an empty app opens in the emulator

### Phase 2: Domain
- [x] (assistant) Models, rules, `ScreenCallUseCase` and number normalization, with tests. **Validate:** `gradlew :domain:test`

### Phase 3: First real block
- [x] (assistant) Screening service, role request, response mapper, manifest check. **Validate:** in the emulator, an unknown number is blocked and a contact rings

### Phase 4: Data
- [x] (assistant) DataStore settings, Room history and allowlist. **Validate:** tests pass; an allowlisted number rings

### Phase 5: Interface
- [x] (assistant) Onboarding, home, history and allowlist screens. **Validate:** ViewModel tests and a full pass through the app

### Phase 6: Real phone
- [x] (user) Install on a phone and test real calls. **Validate:** a contact rings, an unknown number is blocked, and it still works after a restart

### Phase 7: Compatibility (postponed)
- [ ] (assistant) Repeat the call tests in the emulator with Android 10 (the oldest supported version) and Android 13. **Validate:** the same results as on Android 17
- [ ] (user) Test on phones from other manufacturers, when available. **Validate:** blocking still works after a restart

### Phase 8: Repeated calls
- [x] (assistant) `RepeatedCallRule`, off by default, with a switch on the home screen. **Validate:** with the option on, the second call within 5 minutes rings; with it off, it is blocked

### Phase 9: Release
- [x] (user) Create the signing key and keep a backup. **Validate:** the key file and its password are stored outside the repository
- [x] (assistant) Signed release build, version 1.0.0. **Validate:** the signed APK blocks calls in the emulator
- [x] (user) Install the release on the phone. **Validate:** an unknown number is blocked
- [x] (assistant) Publish the `v1.0.0` release on GitHub. **Validate:** the downloaded APK is identical to the tested one

## Later ideas
- Block by prefix, such as 0303 (telemarketing in Brazil)
- Schedules
- Google Play release

## Execution log
| Date | Step | Result | Notes |
|---|---|---|---|
| 2026-12-22 | Architecture and plan | OK | Approved by the user |
| 2026-12-22 | Install Android Studio | OK | 2026.2.3.7 with bundled JDK 25. The first attempt stopped until the user accepted the license |
| 2026-12-22 | SDK setup | OK | Installed in `C:\Android\Sdk` |
| 2026-12-22 | Gradle in the sandboxed shell | FAILED | The Gradle daemon cannot open a loopback connection there. Builds work in the Terminal panel, with `JAVA_HOME` set to the JDK bundled with Android Studio |
| 2026-12-22 | First build | FAILED | Compose needs `compileSdk` 37.1 or later. Fixed with 37.2 |
| 2026-12-22 | Second build | FAILED | Hilt 2.61 does not support Kotlin 2.5. Fixed with Kotlin 2.4.21 |
| 2026-12-22 | Project skeleton | OK | `assembleDebug` and `lintDebug` pass; the app opens in the emulator without crashes |
| 2026-12-22 | Version control | OK | First commits pushed to the private GitHub repository `guitakashiba/spam-blocker` |
| 2026-12-22 | Domain rules | OK | 37 tests pass; `assembleDebug` and `lintDebug` still pass |
| 2026-12-22 | First real block | OK | In the emulator, with the app closed: an unknown number was blocked and a contact rang. Silence mode did not ring. The permission check rejects `READ_CONTACTS` |
| 2026-12-22 | Local storage | OK | In the emulator: a blocked call was saved, an allowlisted number rang, and with protection off an unknown number rang |
| 2026-12-22 | User interface | OK | Full pass in the emulator, in English and Portuguese, light and dark: enable, block, allow from history, add, remove, silence, turn off |
| 2026-12-22 | Real phone | OK | Galaxy S25+ (Android 17, One UI 9), reported by the user: an unknown number was blocked, also after a restart; an allowed number and a contact rang |
| 2026-12-22 | Repeated calls | OK | 62 unit tests and 9 storage tests pass. In the emulator, with the app closed: the second call rang with the option on and was blocked with it off |
| 2026-12-22 | Signed release | OK | Version 1.0.0, 2.7 MB. In the emulator: an unknown number was blocked, the repeated call and a contact rang, and the history and allowlist worked |
| 2026-12-22 | Version 1.0.0 | OK | Installed on the Galaxy S25+, where the user confirmed that it works, and published on GitHub with the signed APK |
