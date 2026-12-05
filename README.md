# Notification Vault

A private, local-only Android app that keeps a searchable copy of every notification your phone
receives.

It is built for the exact case where an app later removes a message or updates a notification:
Notification Vault stores the original notification snapshot at the moment it arrives. If WhatsApp
first shows **"Ali: meet me at 8"** and the sender later deletes it, the original captured snapshot
remains in the vault.

> **Android only.** iOS does not provide any public API that lets a third-party app read other apps'
> notifications. No app can do this on a non-jailbroken iPhone.

## What it does

- Captures notifications from every app that posts them.
- Saves title, message text, full messaging-style conversation snapshot, app name, package,
  category, channel, timestamps and notification flags.
- Keeps multiple revisions of the same notification. An update or deletion in the source app does
  not overwrite the original saved copy.
- Search across message text, sender/conversation names and app names.
- Filter by app.
- Long-press notifications to select several and delete them together.
- Mute apps you do not want saved (for example chatty system warnings).
- Alerts when a new version is available, with in-app download and install.
- Open a detail view with the complete captured text.
- Copy a snapshot.
- Export everything as a readable JSON file through Android's file picker.
- Delete one snapshot or clear the whole vault.
- Stores everything in an app-private Room/SQLite database. The only network use is checking
  GitHub for a new release and downloading it when you ask; nothing is uploaded.

## Important limits

1. **It cannot recover the past.** Android only hands notifications to the listener after the user
   grants notification access. Messages deleted before that were never seen by the app.
2. **It saves what the source app included in the notification.** Some apps post only
   "New message" instead of the actual text, or hide content on the lock screen. Notification Vault
   cannot reconstruct content that was never delivered to it.
3. **No decryption.** It captures the notification text that Android displays. It does not break
   end-to-end encryption or recover attachments, images, voice notes or view-once media.
4. **Some apps behave differently.** Snapchat and some other apps often use generic or grouped
   notifications. Group summaries and multiple notifications can produce several saved rows.
5. **The database is not separately encrypted.** It benefits from Android's app sandbox and
   device file-based encryption. Use a device lock and export/clear sensitive data when appropriate.
6. **Uninstalling deletes the local database.** Export a JSON copy first if you need the data.
   The exported JSON is a readable archive; this version does not import it back into the app.
7. **This is a personal/sideload app.** Google Play restricts notification-listener access and may
   reject this use case. Install it directly on your own device.

## Build and install

Requirements:

- Android Studio (a recent version with JDK 17) or a command-line JDK 17 + Android SDK 35.
- Android 8.0 (API 26) or newer phone.
- USB debugging enabled if installing over USB.

### Download / install

The latest signed APK is available from the project website or the GitHub release:

- Website: **https://habibullahdevv.github.io/notification-vault/**
- Direct download: `https://github.com/Habibullahdevv/notification-vault/releases/latest/download/NotificationVault.apk`

Copy the APK to the phone, open it, and allow "Install unknown apps" for the browser or file
manager if Android asks. Or install over USB:

```powershell
adb install -r NotificationVault.apk
```

Installing a newer APK over an older one keeps the saved notifications, as long as both are
signed with the same release key.

### Android Studio

1. Open the `notification-vault` folder in Android Studio.
2. Let Gradle sync and download dependencies.
3. Connect your phone and press **Run**.
4. Give notification access when prompted (see next section).

### Command line

```powershell
.\gradlew.bat assembleDebug
```

On macOS/Linux use `./gradlew assembleDebug`.

`local.properties` is machine-specific and is normally created by Android Studio. If you build
from the command line, make sure its `sdk.dir` (or the `ANDROID_HOME` environment variable) points
at your own Android SDK installation.

The APK is written to:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Install it with:

```powershell
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## Releasing updates

The public APK is the **release** build, signed with the key in `signing/notification-vault.jks`
(the passwords are in `signing/keystore.properties`; both are git-ignored). Back up the whole
`signing` folder: an update can only install over an existing app if it is signed with the same
key. Losing it forces users to uninstall (and lose their vault) before they can update.

To publish a new version:

1. Bump `versionCode` (must increase every time) and `versionName` in `app/build.gradle.kts`.
2. Build the signed APK:

   ```powershell
   .\gradlew.bat assembleRelease
   ```

3. Rename/copy `app/build/outputs/apk/release/app-release.apk` to `NotificationVault.apk`.
4. Publish it as a new GitHub release (the website's download button always points at the
   latest release):

   ```powershell
   gh release create v1.1 NotificationVault.apk --title "v1.1" --notes "What changed..."
   ```

Users install the new APK over the old app and keep all saved notifications.

## First-run setup

1. Open **Notification Vault**.
2. Tap **Open access settings**.
3. Find **Notification Vault** in the notification access list and turn it on.
4. Return to the app. The status dot should say **Listening in background**.
5. Send yourself a test notification from another app. It should appear within a second or two.

### If the access toggle is greyed out (Android 13+)

For apps installed from outside the Play Store, Android may block special access until you allow
restricted settings:

1. In Notification Vault, tap **Open access settings** and try to enable the toggle once; dismiss
   the "app was denied access" message.
2. Return to the app and tap **App info** (or Android Settings → Apps → Notification Vault).
3. Open the three-dot menu.
4. Tap **Allow restricted settings**.
5. Return to Notification Access and enable the toggle.

### If the browser or Play Protect warns during install

- The browser's "this type of file may harm your device" is the standard warning for every APK.
- In Play Protect's prompt, tap **More details → Install anyway** and confirm. The app is not
  distributed through Google Play, so Google has no reputation data for it. Keep Play Protect on.

### If capture stops on a Xiaomi/Redmi/Oppo/Vivo/Samsung phone

Aggressive battery management can kill background services:

- Allow autostart for Notification Vault.
- Set battery usage to **Unrestricted** / **No restrictions**.
- Do not "force stop" the app; Android will keep the listener disconnected until it is opened again.
- After an app update or reboot, open the app once if you notice capture is not running.

## How deletion retention works

Each notification is stored as an immutable row. The unique fingerprint is based on the notification
key, its content and its post time, so:

- The same active notification seen again is not duplicated.
- A changed notification creates a new row instead of replacing the old one.
- The old "hello" snapshot remains even after the source app posts "This message was deleted".
- Messaging-style notifications are also expanded into a multi-line conversation snapshot.

## Where the data lives

- Database: app-private `notification_vault.db` (Room/SQLite).
- Export: the location you choose in Android's document picker.
- Network: only update checks against the public GitHub releases API for this repository, and the APK download when you tap update. No analytics, no cloud sync, nothing uploaded.

## Project layout

```text
app/src/main/java/com/habibullah/notificationvault/
├── MainActivity.kt
├── data/                       Room entity, DAO, database and JSON export
├── service/                    NotificationListenerService and boot receiver
├── ui/                         Compose screens, view model, theme
└── util/                       Notification access helpers
```

The core pieces are:

- `NotificationCaptureService` — listens to `onNotificationPosted` and snapshots content.
- `NotificationRecord` — the immutable saved snapshot.
- `NotificationDao` — search, filter, delete and export queries.
- `VaultScreen` / `NotificationDetailScreen` — the Compose interface.

## Privacy and responsible use

This app can save personal messages, verification codes and other sensitive content from every app
on the phone. Use it only on your own device, and only where you have the right to retain those
messages. Do not install it on someone else's phone without their informed permission. Notification
capture may be regulated by local privacy and consent laws.
