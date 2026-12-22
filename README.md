# Spam Blocker

An Android app that blocks calls from numbers that are not in your contacts. It works on its own, without ads, accounts or internet access, and you keep using your normal phone app.

<p>
  <img src="docs/images/protection.png" width="240" alt="Protection screen, with the switch that blocks unknown callers and the options to reject or silence calls">
  <img src="docs/images/history.png" width="240" alt="History screen, with a list of blocked calls and a button to allow each number">
  <img src="docs/images/allowed-numbers.png" width="240" alt="Allowed numbers screen, with a list of numbers and a button to add more">
</p>

## Features

- Blocks calls from unknown numbers, even when the app is closed
- Rejects the call, or lets it arrive without ringing
- Optionally lets a blocked number ring if it calls again within 5 minutes
- Keeps a history of blocked calls
- Lets you allow specific numbers, from the history or by typing them
- Available in English and Brazilian Portuguese, with light and dark themes

## Privacy

- **It does not read your contacts.** Android only sends the app calls from numbers that are not in your contacts, so the app never needs that permission.
- **It does not use the internet.** The history and the allowed numbers stay on your phone and are not included in backups.

A build check fails if the app ever requests the contacts or internet permission.

## Limitations

- Hidden numbers cannot be blocked, because Android does not send them to call screening apps.
- Calls inside other apps, such as WhatsApp, are not screened.
- Useful calls from unknown numbers, such as deliveries, are blocked too. Allow the number, let repeated calls ring, silence calls instead of rejecting them, or turn protection off for a while.
- Numbers without a country code are read as Brazilian.
- Android accepts only one caller ID and spam app at a time, so this app replaces any other.

## Compatibility

The app requires Android 10 or later. It has been tested on a Galaxy S25+ (One UI 9) and in the emulator, both with Android 17. Older versions and other manufacturers have not been tested yet.

## Install on your phone

You need a phone with Android 10 or later. Menu names can vary between manufacturers.

1. On the phone, download the `.apk` file from the [latest release](https://github.com/guitakashiba/spam-blocker/releases/latest). While this repository is private, only people with access can open that page.
2. Open the file. If Android asks, allow your browser or file manager to install apps, then go back and tap **Install**.
3. Open **Spam Blocker** and tap **Enable protection**.
4. Android asks which app should be your default caller ID and spam app. Select **Spam Blocker** and confirm.
5. To test it, ask someone who is not in your contacts to call you. The call should not ring, and it should appear in **History**.

<img src="docs/images/choose-app.png" width="240" alt="Android dialog that asks to set Spam Blocker as the default caller ID and spam app">

**Why does Android ask this?** Only the app you choose here can screen your calls, and only one app can have this role. Your phone app stays the same. Without this step, nothing is blocked.

**If the installation is blocked:** on Samsung phones, Auto Blocker stops apps from outside the official stores. Turn it off in **Settings > Security and privacy > Auto Blocker**, install the app, and turn it on again. While it is off, the phone does not have that protection.

**To stop blocking:** turn off the switch in the app, or uninstall it. Uninstalling also deletes the history and the allowed numbers.

**To update:** install the new version over the current one. Your data is kept.

## Build from source

You need [Android Studio](https://developer.android.com/studio).

1. Clone the repository and open the folder in Android Studio.
2. Wait for the Gradle sync to finish. It downloads any missing part of the Android SDK.
3. Select a phone or an emulator and click **Run**.
4. In the app, tap **Enable protection** and choose **Spam Blocker**.

### Command line

Gradle needs JDK 17 or later. This example, for PowerShell, uses the one that comes with Android Studio:

```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
```

The build also needs to find the Android SDK. Android Studio creates the `local.properties` file with its location; without Android Studio, set `ANDROID_HOME`.

| Command | What it does |
|---|---|
| `.\gradlew assembleDebug` | Builds the app in `app/build/outputs/apk/debug` |
| `.\gradlew installDebug` | Builds and installs the app on the connected device |
| `.\gradlew test` | Runs the unit tests |
| `.\gradlew check` | Runs the unit tests, lint and the permission check |
| `.\gradlew connectedDebugAndroidTest` | Runs the storage tests on a device, then uninstalls the app |

On macOS and Linux, use `./gradlew`.

### Signed release

`.\gradlew assembleRelease` builds the release in `app/build/outputs/apk/release`. Without a signing key, the APK is unsigned and cannot be installed.

To sign it, create a file outside the repository, for example `C:/keys/keystore.properties`:

```properties
storeFile=C:/keys/spam-blocker.jks
keyAlias=spam-blocker
password=your-password
```

Then add its location to `local.properties`, which is not in Git:

```properties
signing.properties=C\:/keys/keystore.properties
```

Android only installs an update signed with the same key, so keep a backup of the key and its password.

### Simulating calls

With the app running in the emulator, simulate an unknown caller:

```powershell
adb emu gsm call 11999998888
```

`adb` is in the `platform-tools` folder of the Android SDK. Calls that ring can be ended with `adb emu gsm cancel 11999998888`.

## How it works

For each call from an unknown number, Android starts a service in the app. The service runs a list of rules, and the first rule with an opinion decides:

1. Protection is off: allow
2. The number is on the allowed list: allow
3. The number was blocked in the last 5 minutes, and the option to let repeated calls ring is on: allow
4. Any other number: block

If something fails or takes more than 2 seconds, the call rings. Missing an important call is worse than receiving one spam call.

## Project structure

| Module | Contents |
|---|---|
| `:domain` | The rules and models, in pure Kotlin, with no Android code |
| `:app` | The call screening service, storage and screens |

Built with Kotlin, Jetpack Compose, Coroutines, Hilt, Room and DataStore. The screens follow MVVM.

- [Architecture](docs/ARCHITECTURE.md): design decisions, call flow and code conventions
- [Plan](PLAN.md): development phases and what comes next
