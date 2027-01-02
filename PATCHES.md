# Patches

> Generated from `patches-list.json` — **v1.11.0** (`main`) · **11 patches** across **1 app** · back to [README](README.md)

---

## Geotrivia (com.geotrivia)

**Supported versions:** `3.5.2` `3.3.1`

| Patch | Details |
|---|---|
| **AMOLED dark background** | Changes the dark-mode canvas background to pure black. In Geotrivia 3.5.2 the bottom bar on phones and, on Android 12 and newer, the splash screen become black too. Cards, text and accents keep their colors. |
| **Ad privacy: auto-decline consent** | Skips the UMP consent form. Ads stay enabled, but Google is only asked for non-personalized ads. Other ad networks are not told about a refusal, and Google may still show its own consent message instead of an ad. In Geotrivia 3.5.2 the settings row for ad choices disappears too, and "Disable ads" makes this patch unnecessary. |
| **Disable PairIP license check** | Stops PairIP from validating the Play install/license. Required for every re-signed APK. |
| **Disable ads** | Turns off ad banners, interstitials and rewarded videos without changing the Pro status. Archive games can then no longer be unlocked with a video. In Geotrivia 3.5.2 the consent form does not appear either. On Geotrivia 3.3.1, "Pro + rewarded ads" turns the ads back on. |
| **Hide Pro promotions** | Removes the Geotrivia Pro banner from the home screen and the Pro card from the settings. The purchase page no longer opens by itself. Without "Disable ads", an ordinary ad is shown after a game where it would have opened. The archive still offers Pro. This does not unlock Pro. Only for Geotrivia 3.5.2. |
| **Hide game action buttons** | Removes the randomize and archive buttons below each game tile on the home screen. The game cards remain playable. In Geotrivia 3.5.2 the archive button on the result screen of a daily game is removed too, so there is practically no way left to open the archive, even with a Pro subscription. Disabled by default. |
| **Material You icon** | Adds a monochrome alpha silhouette of the real Geotrivia launcher artwork so Android 13+ can tint it with the Material You theme colors. The normal colored icon is unchanged. |
| **Pro + rewarded ads** | Keeps local Pro but enables ads so rewarded archive videos can load. Banners and interstitials may appear. Overrides "Disable ads". Combine with the ad privacy patch for non-personalized ads. Only for Geotrivia 3.3.1. |
| **Remove randomize button** | Removes the randomize button from game action rows. The archive button expands into the freed space. Only for Geotrivia 3.3.1. |
| **Restore archive video button** | Makes the normal rewarded-video unlock action the primary archive button when server archive access is unavailable. Does not fake ad completion; a real video is still required, and it only loads together with "Pro + rewarded ads". Only for Geotrivia 3.3.1. |
| **Unlock Geotrivia Pro (client-side)** | Unlocks the local Pro entitlement: removes ads and the Pro purchase prompt. Archive access is server-side and is NOT bypassed; archived puzzles still need a real Pro subscription or the normal ad unlock, which only works together with "Pro + rewarded ads". Only for Geotrivia 3.3.1. |

---
