# Geotrivia Morphe Patches

Morphe-compatible patches for the Android release of **Geotrivia** (`com.geotrivia`).

These patches are applied on-device to the original Play Store APK. They do **not**
contain or distribute the app itself.

## Patches

| Patch | Versions | What it does | Important limitation |
|---|---|---|---|
| **Disable PairIP license check** | 3.5.2, 3.3.1 | Stops Google's PairIP license validation. Required for any re-signed/sideloaded build. | This is the only PairIP bypass. It does not unlock anything by itself. |
| **Unlock Geotrivia Pro (client-side)** | 3.3.1 | Forces the local Pro state, including guest sessions, so ads and the Pro banner/purchase prompt are gone. Also removes the **Geotrivia Pro** and **Restore purchases** rows from Settings. | The archive is **server-side**. This patch does **not** fake ad rewards, purchases or server proofs. Archived puzzles can still return HTTP 403 unless the account has a real server-side Pro entitlement. |
| **Restore archive video button** | 3.3.1 | Makes the normal rewarded-video unlock action the primary archive button when the server archive proof is unavailable. The extra undertext is removed. | Requires a real rewarded video, which only loads together with **Pro + rewarded ads**. It does not fake an ad completion or bypass the server check. |
| **Ad privacy: auto-decline consent** | 3.5.2, 3.3.1 | Skips the UMP consent form. Google is only asked for non-personalized ads. In 3.5.2 the settings row for ad choices disappears too. | Ads stay enabled. Other ad networks are not told about a refusal, and Google may still show its own consent message instead of an ad. In 3.5.2 the patch is not needed together with **Disable ads**. Disabled by default. |
| **Pro + rewarded ads** | 3.3.1 | Keeps local Pro but enables the ad stack so rewarded archive videos can load. | Gives up the ad-free part of Pro; banners/interstitials may appear. Overrides **Disable ads**. Combine with the ad privacy patch for non-personalized ads. Disabled by default. |
| **Disable ads** | 3.5.2, 3.3.1 | Turns off the app's own ad switch: no ad banners, interstitials or rewarded videos. In 3.5.2 the consent form and the settings row for ad choices do not appear either. The Pro status is not changed. | Archive games can no longer be unlocked with a video. On 3.3.1, **Pro + rewarded ads** turns the ads back on. Not tested on a phone yet. |
| **Hide Pro promotions** | 3.5.2 | Removes the Geotrivia Pro banner from the home screen and the Pro card from the settings. The purchase page no longer opens by itself. | Does not unlock Pro. The archive still offers Pro, but **Hide game action buttons** removes the way there. Without **Disable ads**, an ordinary ad is shown after a game where the purchase page would have opened. |
| **AMOLED dark background** | 3.5.2, 3.3.1 | Changes the dark-mode canvas background to pure black. In 3.5.2 the bottom bar on phones and, on Android 12 and newer, the splash screen become black too. | Only affects dark mode; cards, text and accents keep their colors. A few shades that the app mixes from the background get darker too. Flags with a black edge, such as the German one, can blend into the background. Disabled by default. |
| **Remove randomize button** | 3.3.1 | Removes the randomize button from the game action row; the archive button expands into the freed space. | Disabled by default. |
| **Hide game action buttons** | 3.5.2, 3.3.1 | Removes the complete randomize/archive action row below every home-screen game tile. In 3.5.2 it also removes the archive button from the result screen of the daily games. | Disabled by default. The game cards remain playable. In 3.5.2 there is then practically no way left to open the archive, even with a Pro subscription. The only archive button left is on the page of a locked past puzzle. |
| **Material You icon** | 3.5.2, 3.3.1 | Uses the original blue ocean as the transparent background area and the green land/face as the themed foreground symbol. The launcher supplies the actual Material You background color, so nothing is hardcoded to gray. | The normal colored icon is unchanged. Only affects launchers with Material You themed icons enabled. Disabled by default. |

No patch has been tested on a phone with 3.5.2 yet. For **Disable ads**, **Hide Pro promotions**,
**AMOLED dark background** and **Hide game action buttons**, the changed JavaScript of the app was
run on a computer. The splash screen color, the block of the native ad SDK in **Disable ads** and
the other three patches were only applied, not run.

### Why the archive is still limited

Geotrivia validates archived daily games on `geotrivia.com`. A client-side patch
cannot change that response. The patch description in Morphe Manager says so as
well, so users are not misled.

No ad completion, receipt or server response is forged. The normal purchase flow is left
intact. The normal per-puzzle ad unlock only works while ads are on. **Disable ads** and
**Unlock Geotrivia Pro** turn them off. On 3.3.1, **Pro + rewarded ads** turns them back on.

## Usage

1. Install [Morphe Manager](https://morphe.software).
2. Add this repository as a patch source
   ([Brokoli5191/geotrivia-morphe-patches](https://github.com/Brokoli5191/geotrivia-morphe-patches)),
   or import a locally built `.mpp` file.
3. Decide which version you need. Morphe Manager suggests 3.5.2, the newest one. Patches that
   only support 3.3.1 need the APK of 3.3.1. If you want **Unlock Geotrivia Pro**, stay on
   3.3.1, even if Morphe Manager offers an app update.
4. Without Expert mode, Morphe Manager applies the default patches and starts as soon as you
   have selected the APK. For 3.5.2 these are **Disable PairIP license check**,
   **Disable ads** and **Hide Pro promotions**. If you want any other patch, or want to leave
   one of these out, turn on Expert mode first (Settings > Patching). For example, leave out
   **Disable ads** if you want to unlock archive games with a video.
5. Select the original Geotrivia APK (or a split bundle such as `.apks`, `.apkm`
   or `.xapk`; Morphe Manager merges split bundles). The `base.apk` of a split bundle is not
   enough on its own, because the native libraries are in the other parts.
6. In Expert mode, select the patches you want and keep **Disable PairIP license check**
   selected. If you used Expert mode before, Morphe Manager starts with your old selection:
   - Patches that only support 3.3.1 can still be selected for 3.5.2. Deselect them, otherwise
     patching fails. Morphe Manager 2.14.0 and newer has a button for this, **Deselect them**.
   - If you patched with v1.10.0 of these patches, **Disable ads** is not selected
     automatically.
7. Install the patched APK.

> The patched APK is signed with a different certificate than the Play Store
> build. Android will therefore not install it over the Play Store version.
> Uninstall the Play Store version first. Local app data may be lost.

### Signing in with Google

3.5.2 needs no extra patch for this. The app opens the sign-in page in the browser, where the
certificate of the APK does not matter. Stay in the browser until the app opens by itself. If you
switch back earlier, the app stops waiting and you are not signed in. To try again, close the old
sign-in page in the browser first. This comes from the code of the app and has not been tried with
a real account yet.

## Building

Prerequisites:

- JDK 21
- A GitHub personal access token with `read:packages` for the Morphe Gradle
  plugin registry

Set the credentials for this shell only:

```bash
export GITHUB_ACTOR="your-github-username"
export GITHUB_TOKEN="your-token"
```

Then build:

```bash
./gradlew buildAndroid
```

The patch bundle is written to:

```text
patches/build/libs/patches-*.mpp
```

Apply it locally with Morphe Desktop or import it into Morphe Manager.

## Release signing

Signed bundles let Morphe Manager detect a modified or swapped release.

```bash
./gradlew generateSigningKey
```

- Commit `morphe-signing.pub`.
- Never commit `morphe-signing.key`.
- Add the private key as the `MORPHE_SIGNING_KEY` GitHub Actions secret.

The included release workflow uses semantic-release. Do not edit generated
files such as `patches-list.json`, `patches-bundle.json` or `CHANGELOG.md` by
hand.

## Development notes

- Target versions: Geotrivia `3.5.2` (versionCode `56`) and `3.3.1` (versionCode `42`).
- PairIP patch point: `com.pairip.licensecheck.LicenseClient`.
- Pro patch point: `com.revenuecat.purchases.hybridcommon.mappers.EntitlementInfosMapperKt.map`.
- The Pro patch uses extension code in `extensions/extension`.
- Add new app versions to `Constants.kt` only after testing them. If that was not on a phone, say
  so in the description of the version, which Morphe Manager only shows in Expert mode, and in
  the subject of the commit, which ends up in the release notes.
- **Disable ads**, **Ad privacy: auto-decline consent**, **Hide game action buttons**,
  **Hide Pro promotions** and **AMOLED dark background** look up what they change by
  name in any version other than 3.3.1, so they may keep working after an update. If
  something is not found, they stop with an error or log a warning. The archive button on
  the result screen, the color of the bottom bar and the Pro row in the settings are at fixed
  offsets and only change in 3.5.2.
- **Unlock Geotrivia Pro**, **Restore archive video button**, **Remove randomize button**
  and **Pro + rewarded ads** only accept 3.3.1 and stop the whole run on any other version.
  Morphe Manager does not preselect them for 3.5.2. In a version not listed here it does
  preselect the first two, which are on by default, so turn them off there.

## License

GPL-3.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).

This project is not affiliated with Morphe, Google, RevenueCat or Geotrivia.
Only patch APKs you are allowed to modify.
