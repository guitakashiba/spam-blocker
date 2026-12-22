# Architecture

Android app that blocks spam calls. Version 1 blocks every incoming call from a number that is not in the user's contacts.

## 1. Platform rules that shape the design

The app uses the official [`CallScreeningService`](https://developer.android.com/reference/android/telecom/CallScreeningService) and holds the `ROLE_CALL_SCREENING` role. The user keeps their normal phone app.

| Platform rule | Effect on the design |
|---|---|
| Without `READ_CONTACTS`, the system only sends us calls from numbers **not in the contacts** | The app needs no contacts permission. Being asked to screen a call already means "not a contact" |
| We must respond within 5 seconds, or our response is ignored | Decide from local data only, never from the network. Use an internal limit of 2 seconds |
| Restricted, unknown, unavailable and payphone callers are **not sent to us** | Hidden numbers cannot be blocked this way. The UI must say so |
| Only `tel:` calls are screened | Calls inside apps such as WhatsApp are out of scope |
| Outgoing calls are also sent to us | Ignore everything that is not `DIRECTION_INCOMING` |

### Invariant: never request `READ_CONTACTS`

If the app held this permission, the system would start sending calls from contacts too, and `UnknownCallerRule` would block them. The Gradle task `checkDebugForbiddenPermissions` (part of `check`) protects this, because a library could add the permission without us noticing. If a future feature needs contacts, add an explicit contact rule first.

## 2. Stack

| Concern | Choice | Why |
|---|---|---|
| Language | Kotlin | Standard for Android |
| UI | Jetpack Compose, Material 3 | Current UI toolkit, less code than XML |
| Async | Coroutines, Flow | Reactive state from database to screen |
| Dependency injection | Hilt | Supports injection into a `Service`; checked at compile time |
| Database | Room 2.8 | Call history and allowlist. Room 3 is stable, but its multiplatform features are not needed here |
| Settings | DataStore Preferences | Async and safe replacement for SharedPreferences |
| Tests | JUnit, coroutines-test | Fast tests with hand-written fakes, shared by `:domain` test fixtures; no mocking library |
| Build | Gradle Kotlin DSL, version catalog | One place for all versions |

- `minSdk 29` (Android 10): first version with `ROLE_CALL_SCREENING`.
- `compileSdk 37.2`: the current Compose libraries need 37.1 or later.
- `targetSdk 37`: Google Play requires at least 36.

Versions chosen on 2026-12-22: AGP 9.5.3 (needs Gradle 9.6+ and JDK 17+), Kotlin 2.4.21, KSP 2.3.16, Compose BOM 2026.12.00, Hilt 2.61, Room 2.8.5, DataStore 1.3.0, Lifecycle 2.11.1, Coroutines 1.11.0. Hilt 2.61 does not support Kotlin 2.5 yet. `gradle/libs.versions.toml` is the source of truth.

## 3. Modules and layers

Two Gradle modules. `:domain` is pure Kotlin, so the compiler prevents business rules from depending on Android.

```text
:app  ──depends on──▶  :domain

:domain                             pure Kotlin
  model/        IncomingCall, PhoneNumber, CallDecision, ScreeningSettings, BlockedCall, AllowlistEntry
  rule/         CallRule, defaultCallRules (the order), ProtectionDisabledRule, AllowlistRule,
                RepeatedCallRule, UnknownCallerRule
  repository/   SettingsRepository, AllowlistRepository, CallHistoryRepository (interfaces)
  usecase/      ScreenCallUseCase

:app                                Android
  telecom/      SpamCallScreeningService, CallScreener, BlockedCallRecorder, CallResponseMapper,
                CallScreeningRoleManager
  data/         database/ (Room), settings/ (DataStore); each has its repository implementations
  ui/           MainScreen (tabs), onboarding/, home/, history/, allowlist/, common/, theme/
  di/           Hilt modules
```

More modules would add build overhead without benefit at this size.

## 4. Call flow

```text
Incoming call from a number that is not a contact
  │
  ▼
SpamCallScreeningService.onScreenCall
  ├─ outgoing, or no readable number ─▶ allow
  ▼
ScreenCallUseCase (2 second limit)
  │  rules in order; the first one with an opinion wins
  ├─ 1. ProtectionDisabledRule   protection is off      ─▶ allow
  ├─ 2. AllowlistRule            number is allowlisted  ─▶ allow
  ├─ 3. RepeatedCallRule         blocked in the last 5 minutes, if the option is on ─▶ allow
  ├─ 4. UnknownCallerRule        not a contact          ─▶ block
  └─ no opinion, error or timeout                       ─▶ allow
  ▼
respondToCall                    always first
  ▼
Save blocked call to history     afterwards; a failure here never affects the call
```

**Fail open:** if anything goes wrong, the call rings. Missing an important call is worse than receiving one spam call.

### Block modes

| Mode | Response | Result |
|---|---|---|
| `REJECT` (default) | `setDisallowCall(true)`, `setRejectCall(true)` | Call is disconnected |
| `SILENCE` | `setSilenceCall(true)` | Call arrives without ringing |

Blocked calls stay in the system call log, so the user can always find a wrongly blocked number.

## 5. Core contracts

```kotlin
fun interface CallRule {
    /** Returns a decision, or null when this rule has no opinion. */
    suspend fun evaluate(call: IncomingCall): CallDecision?
}

sealed interface CallDecision {
    data class Allow(val reason: AllowReason) : CallDecision
    data class Block(val reason: BlockReason, val mode: BlockMode) : CallDecision
}

class ScreenCallUseCase(private val rules: List<CallRule>) {
    suspend operator fun invoke(call: IncomingCall): CallDecision =
        rules.firstNotNullOfOrNull { it.evaluate(call) }
            ?: CallDecision.Allow(AllowReason.NO_RULE_MATCHED)
}
```

`CallScreener`, in `:app`, owns the time limit and error handling, so both can be tested without Android. New behavior, such as blocking by prefix, is a new `CallRule` class added to the ordered list.

## 6. Patterns

| Pattern | Where | Purpose |
|---|---|---|
| Chain of Responsibility | `ScreenCallUseCase` and `CallRule` | Add rules without changing existing ones |
| Repository | Interfaces in `:domain`, implementations in `:app` | Hide Room and DataStore; allow fakes in tests |
| Use case | `ScreenCallUseCase` | Created only for real logic. Simple reads go from ViewModel to repository |
| MVVM with one-way data flow | `ui/` | ViewModel exposes the state as a `StateFlow`; the screen sends events back |
| Adapter | `telecom/` | Convert Android telecom types to domain types and back |
| Dependency injection | Hilt | Constructor injection everywhere possible |

## 7. Data

- **Room `blocked_calls`:** `id`, `number`, `blocked_at`, `reason`, `mode`.
- **Room `allowlist`:** `number` (primary key), `label`, `created_at`.
- **DataStore:** `protection_enabled`, `block_mode`, `allow_repeated_calls` (off by default, because some spam callers also insist). A damaged file goes back to the defaults.

The files in `app/schemas` record each database version. When a table changes, increase the version in `AppDatabase` and add a migration.

Numbers are normalized before they are saved or compared, by `PhoneNumber.parse`:

| Input | Stored as |
|---|---|
| `+5511999998888`, `11999998888`, `011999998888`, `01511999998888` (with carrier code) | `+5511999998888` |
| Other international numbers, such as `+1 (415) 555-0100` | `+14155550100` |
| Short codes, 0800, 0303 and numbers without an area code | Digits only |

National numbers are read as Brazilian. If the app needs other countries, replace this class with Google's libphonenumber.

**Privacy:** no `INTERNET` permission, no analytics, and no phone numbers in release logs. The database is excluded from cloud backup.

## 8. Screens

The three tabs are switched in `MainScreen` without a navigation library, because they need no arguments or deep links.

1. **Onboarding:** explains the app and requests the call screening role. Shown while the role is missing, unless the user skips it.
2. **Home:** protection switch, block mode and repeated calls, or only a warning when the role is missing.
3. **History:** blocked calls, with an action to allow a number.
4. **Allowlist:** add and remove numbers.

## 9. Testing

| Level | Covers |
|---|---|
| Unit, `:domain` | Each rule, rule order, default decision, number normalization |
| Unit, `:app` | ViewModels, timeout and error fallback |
| Manifest check | `READ_CONTACTS` and `INTERNET` are absent |
| On a device, `:app` | Room and DataStore repositories, with `gradlew connectedDebugAndroidTest` (it uninstalls the app at the end) |
| Emulator | Response mapping for each block mode; simulated calls from a contact, an unknown number and an allowlisted number |
| Real phone | Final check, because manufacturers can change call behavior |

## 10. Release

- R8 removes unused code and resources. Test the release APK in the emulator, because it can behave differently from the debug one.
- The signing key and its password stay outside Git. `local.properties` points to them.
- For each new version, increase `versionCode` and `versionName` in `app/build.gradle.kts`.

## 11. Code conventions

- Official Kotlin style. Everything in English, with UI text in `strings.xml` (English, plus Brazilian Portuguese).
- Conventional Commits, such as `feat: add allowlist rule`. Small commits, one idea each.
- Immutable models. No `!!`, no `GlobalScope`, no Android imports in `:domain`.
