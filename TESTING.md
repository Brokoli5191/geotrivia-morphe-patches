# Test report (v1.0.0)

Tested on 2026-12-01.

## Environment

- Morphe Desktop 2.5.0
- Morphe patcher 2.7.0 (used by the patch bundle)
- JDK 21 (Temurin)
- Android SDK 36
- Android 15 / API 35 x86_64 emulator with arm64 NDK translation
- Test inputs:
  - `Geotrivia - v3.3.1.apk` (provided base split, no native libraries)
  - Geotrivia 3.2 XAPK (complete split bundle used as a runtime proxy)

## Results

| Test | Result |
|---|---|
| Build `patches-1.0.0.mpp` | PASS |
| Patch bundle signature (`MorpheSig1`) | PASS |
| Public GitHub source resolves `patches-bundle.json` | PASS |
| Remote source downloads and verifies v1.0.0 | PASS |
| Apply both patches to 3.3.1 | PASS |
| Apply both patches to 3.2 with `--force` | PASS |
| 3.2 without `--force` | Patches correctly skipped as incompatible |
| Control: 3.2 with no patches | FAILS as expected: `LicenseActivity`, license error |
| 3.2 with PairIP patch | App starts; React Native main runs; no `LicenseActivity` |
| Repeated PairIP check window | No license/close event after >15 minutes |
| `EntitlementInfosMapperKt.map` on patched 3.3.1 DEX | PASS: active map contains `Geotrivia Pro` |
| `EntitlementInfosMapperKt.map` on patched 3.2 DEX | PASS: active map contains `Geotrivia Pro` |
| Tampered `.mpp` | Rejected while loading |
| Release workflow | PASS; v1.0.0 published |

## Limitations

- The provided 3.3.1 file is a base split without native libraries. It cannot be
  installed as-is, so the full 3.3.1 app could not be started on the emulator.
  3.3.1 was verified by patch application and by running the patched
  `EntitlementInfosMapperKt.map` against the patched DEX.
- Full runtime startup was tested with a complete 3.2 bundle. The 3.3.1 app adds
  a MapLibre native library that is not present in 3.2, so 3.2 libraries cannot
  be used to boot 3.3.1.
- RevenueCat was not configured on the emulator because it has no Play Store
  installation/offerings. The local entitlement map was therefore verified
  directly instead of through the paywall UI.
- The normal per-puzzle ad unlock and the server-side archive check are not
  bypassed by design. An archived game can still return HTTP 403 without a real
  server-side Pro entitlement.
