# Updating an installed APK

An Android update needs the same application ID, a matching signing certificate
(or a valid supported signing lineage), and a higher version code.

The user's original 1.4.1 release has application ID `com.walkingbuddy.app`,
version code 7 and this SHA-256 signing certificate fingerprint:

```
d311d35cb5a14a280ec0bffb554c2fc3f67ab71819c011b8ff1de6180441f646
```

The original private keystore was not found in the recovered project, Library, or
available previous build records, and the owner confirmed they do not have it.
A certificate extracted from the APK contains the public key only. A new key
cannot sign an in-place upgrade of the original app.

The debug build uses `com.walkingbuddy.app.debug`, and 1.5.1 labels it Walking
Buddy Preview to distinguish it from production. Debug builds signed with the
same debug key can update one another. The initial 1.5.0 preview's fingerprint
is `695f5c44b520a48fe2610215bd0a98ebb24ead231f13e9f60a5a22fd1b443486`.
Always validate a proposed preview update against the previous APK as well.

Run the identity guard before distributing an update:

```sh
ANDROID_HOME=/path/to/sdk ./tools/verify_upgrade.sh previous.apk candidate.apk
```

For release, build only with an owner-controlled, securely backed-up signing
key. Never commit a private key or signing password to GitHub. If the original
key cannot be recovered, a newly signed production package requires an explicit
migration, not an in-place update. The user should export a JSON backup in
1.4.1 (Settings > Back up my buddy) and restore in a separate preview, verify
history, buddy progress, goal and cosmetics, and keep the original APK/app and
backup intact. Do not uninstall 1.4.1 without the owner's explicit decision.
A new long-term key must be retained securely for future releases.
