# Recovery and 1.5.0 development

## Source provenance

- Start from the prior weekly-development commit `b8156cc85d61915ff9afe4e9ec2291f0e20dd3cf` (2026-12-13). Its source was still on the older 1.1.0 design.
- The owner's archived Walking-Buddy-1.4.1.apk (version code 7) has SHA-256 `4ad159f1f2e2d521731c1d2bbf61a33c672e29ab0e9fa4a9ce97a99e86d820dc`. Its original Java/Kotlin source was not separately archived in the repository. Recover the app's own classes, resources, and asset references from that binary, repair decompilation artifacts, and rebuild with its original AndroidX dependency versions. Do not check in decompiled third-party libraries.
- Version 1.5.0, code 8, retains the 1.4.1 package identity for eventual signed releases. Debug installations are separate. The original release signing key is not available here.

## Integration and changes

- Preserve the v4 state format: per-buddy lifetime steps, health, names, life counts, unlocks, cosmetics, potions, health activity and journal records. The immediate predecessor is version 1.4.1, not the 1.1.0 branch. Older manual step entry and food/water mechanics are not silently reintroduced into the newer gameplay.
- Recover Android 1.4.1's Health Connect aggregation and background read scheduling. Port the legacy counter ordering, paused tracking and stale date checks; preserve historical goals for late imports.
- Port backup validation and a local previous-progress recovery copy, including a restore button during onboarding. Preserve unsaved goal and nickname editor drafts during recreation.
- Render separate, bounded pixel art for each widget ID based on its launcher dimensions. Uniform `fitCenter` replaces non-uniform stretching. Feed is outside the artwork, health and step labels have distinct roles, goal percentage accompanies the progress bar, and the stale Feed token is scoped to the current buddy life.
- Replace obsolete pre-v4 JVM and UI tests with tests targeted to the recovered features. Revisit older coverage as future work; the old test suite remains in Git history.

## Verification and open work

- Initial local JDK 17 / Android 36 build compiled and generated a debug APK. Initial seven JVM tests passed.
- The new device instrumentation is intended for a GitHub Actions API 35 emulator; real launcher resize, large-font rendering, all buddy/shop paths, Android 17 Pixel launcher behavior, hardware sensor and live Health Connect permission/background behavior remain to be verified. Do not advertise these as tested until device results exist.
- Verify backup transfer from a real 1.4.1 save before a production upgrade; never reset or uninstall the original app as a prerequisite to testing. Test corrupted, oversized, and version-mismatched backups.
- Decompilation is not identical to the original hand-written source: continue simplifying the recovered MainActivity, auditing lifecycle and permissions, and adding regression tests. Reconcile legacy tests and improvements individually rather than wholesale-merging old game state.
- Keep weekly development on this branch, checking the latest head and CI before changes. Do not publish a stable release or overwrite an older release without verified compatibility and signing.

## 1.5.1 Pixel widget follow-up

The user's physical launcher screenshot showed a tiny panoramic scene in the 2×2
preview. Legacy minimum-width and minimum-height options can describe different
orientation bounds. Remove their use as a scene aspect ratio, compose each
scene at a stable layout-specific ratio, and set the image to a uniformly scaled
center crop with a rounded view outline. Consolidate the square widget footer
so the scene gets more vertical space and keep Feed separate from the artwork.
Add regressions for scene composition, uniform scale, filled image bounds,
and substantial square-widget artwork height. Release code 9, name 1.5.1.
The preview is labeled distinctly. See RELEASE_SIGNING.md for the original
certificate and migration gate.

## 1.5.2: accurate in-app version

The Settings footer and About dialog contained stale hardcoded version strings
from the recovered source. All in-app version labels now read the variant's
generated `BuildConfig.VERSION_NAME`. Change versionName and versionCode in
app/build.gradle only when preparing future releases. The device smoke test
compares the label and About dialog with Android's installed package version.
Version code 10, version name 1.5.2.

## Compact widget accessibility

- Start from verified recovery commit `9a78db1`, not the legacy development line.
- Supply compact and expanded square RemoteViews to Android 12+ launchers. The
  native host selects a layout using its actual content slot; artwork composition
  remains fixed and uniformly cropped. Older hosts get the compact fallback.
- Compact slots retain the scene, full step count, health percentage, progress
  bar, and a native 48 dp Feed button. Secondary name and written-goal labels
  return when space permits. Their full descriptions remain accessible in the
  compact layout. Text autosizing keeps essential values within their bounds;
  foreground/background text contrast is checked at 4.5:1 or better.
- Device checks now use AppWidgetHostView itself and resize one host in both
  directions. They cover 110×140 minimum slots, the reported 156×172 Pixel slot,
  maximum step/goal values, long names, and dark appearance at both CI font sizes.
- Keep the Settings/About version regression and compare the installed version
  code with BuildConfig as well. Future version changes belong in app/build.gradle.

These are native-host emulator checks, not proof of physical Pixel/OEM launcher
behavior or live Health Connect background operation. Consult the recovery PR's
latest CI results before treating a new commit as verified. Ongoing work should
also inspect newer verified PRs targeting `recovery/1.4.1` before making changes.
