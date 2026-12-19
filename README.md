# Walking Buddy

Walking Buddy is an original Android walking companion: daily steps help your pixel-art buddy grow and earn rewards. Progress is stored on the phone.

## Development: 1.5.2

The canonical development branch is **`recovery/1.4.1`**. This is a source-recovery and integration line based on the actual 1.4.1 APK and the December 2026 development history, not a downgrade to 1.1.0. It is a preview, not a production release. See [recovery notes](docs/RECOVERY.md) for the baseline, migration decisions, checks, and remaining work.

- Adopt or change buddies, personalize their nicknames and daily goal, earn leaves and unlock buddies, hats, and walking sticks.
- Track steps via the phone sensor or import daily aggregate steps via Health Connect (optional; read-only).
- Care for your buddy, revive friends, buy potions, and maintain individual buddy levels and walking history.
- Review daily goals and progress in the journal. Export/restore JSON backups and export the journal as CSV.
- Three home-screen widgets: square, large, and wide. The artwork uses a stable scene composition with uniform center cropping to fill each actual launcher slot; feeding has its own control.

## Build

Use JDK 17, Android SDK platform 36 and build-tools 35.0.0. The Gradle wrapper and Android Gradle plugin are pinned. On a machine with the SDK installed:

```sh
./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

Patch 1.5.2 uses the build-generated version label in Settings and About. Patch 1.5.1 addresses the Pixel 2 × 2 compressed artwork report and labels the debug installation Walking Buddy Preview.

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. It installs as `com.walkingbuddy.app.debug`, separate from production. To try your existing saved progress, export a JSON backup from 1.4.1 and restore it in the preview.

For a production release, use the original signing key via the local `signing/keystore.properties` file or `WB_KEYSTORE`, `WB_STORE_PASSWORD`, `WB_KEY_ALIAS`, `WB_KEY_PASSWORD` environment variables. Without it, `bundleRelease` produces an unsigned validation bundle; do not distribute that as an installable upgrade. Never commit keys, passwords, personal backups, or health records.

## Checks

The new JVM tests cover the recovered progression, step ordering, Health Connect reconciliation, historical goals, and widget sizing/status. Device instrumentation checks adoption, navigation, the save codec, and renders actual RemoteViews into bitmaps at multiple widget dimensions. The CI emulator script runs at normal and enlarged font scale. Older 1.1.0-only tests and manual-step assumptions remain in the prior Git history, rather than running against incompatible v4 mechanics.

## Privacy

See the bundled [Privacy Policy](app/src/main/assets/privacy.txt). No account or Internet permission is required. Health Connect is optional, and reads only step totals with your permission. Do not attach private walking history or backup files to public issues.

See [release signing and update identity](docs/RELEASE_SIGNING.md) before distributing any APK as an upgrade.
