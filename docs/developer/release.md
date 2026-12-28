# Releasing LogSleuth

A push to `main` can deploy documentation. Publishing Android and SDK packages requires a release tag. See [0.6.3](../releases/v0.6.3.md) for a complete bilingual example.

## The runbook

1. Compare all commits since the previous release with the merged pull requests. Include user-visible changes committed directly to `main`.

   ```bash
   git fetch origin --tags
   git log --oneline "$(git describe --tags --match 'v*' --abbrev=0 origin/main)..origin/main"
   python3 scripts/draft_release_notes.py --list
   ```

2. Update `versionCode` and `versionName` in `app/build.gradle.kts`. Check the SDK dependency examples, Termux package name and versioned links in both languages. Run `python3 scripts/draft_release_notes.py` to print a draft. Write the final [bilingual notes](../releases/README.md) to a new `docs/releases/vX.Y.Z.md` file.
3. Review and merge the version changes. Confirm CI is green on the commit you plan to tag. Replace `X.Y.Z` with the release version in the commands below.

   ```bash
   git checkout main
   git pull --ff-only
   git tag -a vX.Y.Z -m "LogSleuth X.Y.Z"
   git push origin vX.Y.Z
   ```

4. Check **Release** in GitHub Actions. The workflow checks the tag against `versionName`, requires the notes file, runs string and unit tests, builds the sample against the staged SDK, tests the bridge and verifies the APK certificate.
5. Run `gh release view vX.Y.Z`. Check both languages and all four assets. After **Docs Deploy** finishes, check the [public SDK repository](https://shiaho777.github.io/LogSleuth/maven/io/github/shiaho777/logsleuth/logsleuth-sdk/maven-metadata.xml).

| Asset | Purpose |
| --- | --- |
| `LogSleuth-X.Y.Z.APK` | Signed Android viewer |
| `logsleuth-sdk-X.Y.Z-maven.zip` | Local Maven repository |
| `logsleuth-mcp-X.Y.Z.tgz` | Termux stdio bridge |
| `LogSleuth-X.Y.Z-SHA256SUMS.txt` | Checksums for the three downloads |

## Release signing

Before tagging, configure the GitHub Actions environment named `release` for
release tags. Set `LOGSLEUTH_RELEASE_KEYSTORE_BASE64`,
`LOGSLEUTH_RELEASE_STORE_PASSWORD`, `LOGSLEUTH_RELEASE_KEY_ALIAS` and
`LOGSLEUTH_RELEASE_KEY_PASSWORD` as environment secrets. Set the public
SHA-256 signing-certificate fingerprint as the environment variable
`LOGSLEUTH_RELEASE_CERT_SHA256`. The workflow verifies the signed APK before
publishing.

Treat the historic key in Git as exposed. Record the signing certificate for
each distribution channel and test the upgrade from its last release before
selecting a replacement. Android 9 and newer can use a v3 signing lineage for
APK rotation. Android 8.x cannot switch to the new signer through that lineage.
For these devices, decide how existing installations will migrate and how users
can preserve sessions before changing what the release serves. Google Play
signing has its own key upgrade workflow.

See the [Android APK signing reference](https://developer.android.com/tools/apksigner)
and [Play signing guide](https://developer.android.com/studio/publish/app-signing).

## Termux MCP asset

The tag workflow tests the bridge and installs the packed artifact with an empty npm cache in offline mode. The resulting `logsleuth-mcp-<version>.tgz` ships with the APK and SDK archive, and the release checksum file covers all three. For local QA, run `scripts/package_mcp.sh /tmp/logsleuth-mcp-local.tgz`.

## SDK smoke build

```bash
./gradlew :sdk:publishReleasePublicationToStagingRepository -Plogsleuth.sdkVersion=0.0.0-local
./gradlew :sample:assembleDebug -Plogsleuth.sdkVersion=0.0.0-local
```

Install the sample, export its log ZIP, and open that ZIP in the viewer to
verify replay. The Maven archive contains the AAR, POM, Gradle metadata and
sources for the release version.

## Version numbers

Increase `versionCode` for Android upgrades. The workflow reads this number but does not compare it with the previous release. The in-app updater compares the three numeric components of the GitHub tag with `BuildConfig.VERSION_NAME` after removing the build suffix. For 0.6.3 the tag is `v0.6.3` and the code is `21`.

## Checklist

- [ ] Run `python3 scripts/check_string_parity.py` and `./gradlew test lint assembleDebug`.
- [ ] Check both languages of the notes manually. The workflow checks that the file exists.
- [ ] Confirm the release and documentation workflows succeeded and all four assets are present.
- [ ] On the previous release, open **Settings → About → Check for updates**. Verify the offered version and test an upgrade with an existing session.
