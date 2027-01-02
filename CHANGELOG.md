## [1.11.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.10.0...v1.11.0) (2027-01-02)

### ✨ New Features

* **Geotrivia - AMOLED dark background:** in 3.5.2, also make the bottom bar on phones and the splash screen on Android 12 and newer black ([154ec2b](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/154ec2b351698172a6fe279fb346ff95f9accaaf))
* **Geotrivia - Disable ads:** turn this patch on by default. Archive games can then no longer be unlocked with a video. In 3.5.2 the consent form is gone too. To keep the videos there, deselect the patch in Expert mode. On 3.3.1, "Pro + rewarded ads" can now be combined with it and turns the ads back on ([bd7cf9f](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/bd7cf9f16cffd9be36d7cae1192cf0ebe9ccf817))
* **Geotrivia - Hide game action buttons:** also remove the archive button on the result screen of daily games in 3.5.2. There is then practically no way left to open the archive, even with a Pro subscription ([56e2823](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/56e2823ec4bb1de54e25b8790e467d064bf25a1d))
* **Geotrivia - Hide Pro promotions:** add a patch for 3.5.2 that hides the Pro banner on the home screen, the Pro card in the settings and the purchase page that opens by itself. It is on by default and does not unlock Pro ([09d0a56](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/09d0a56944e9557353f9633cabc8802466b24146))

### 🐛 Bug Fixes

* **Geotrivia - Ad privacy:** correct the description. Google is only asked for non-personalized ads, other ad networks are not told about a refusal ([1cac328](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/1cac3288b0fc5bf165c5a327e00195722cdc8e20))
* **Geotrivia - AMOLED dark background:** no longer change a color in the flag of Mexico in 3.5.2 ([dffcf28](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/dffcf285bf23c2777814b11ffa78d4a2e67bdb64))

### 🚀 Updated App Support

* **Geotrivia:** support version 3.5.2 (not tested on a phone yet). "Unlock Geotrivia Pro", "Restore archive video button", "Pro + rewarded ads" and "Remove randomize button" only work on 3.3.1, so keep 3.3.1 if you want them ([e47b59d](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/e47b59d2e36dab1448d1518c78490d9dea64efae))

## [1.10.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.9.8...v1.10.0) (2027-01-02)

### ✨ New Features

* **Geotrivia - Disable ads:** add a patch that turns ads off without changing the Pro status ([38b8b10](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/38b8b10fe7a082f7a886e96c9c5e28633cdfe4fa))
* **Geotrivia:** let "Ad privacy", "Hide game action buttons" and "AMOLED dark background" run on app versions other than 3.3.1 if "Unlock Geotrivia Pro" and "Restore archive video button" are turned off (not tested there yet) ([b59b2cd](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/b59b2cdbe4617f09bfb3bd2c0c62939e738679e0))

### 🐛 Bug Fixes

* **Geotrivia - Ad privacy:** return the consent information to the app instead of null when the consent form is skipped ([44d2f23](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/44d2f2392b7fa320bbf575702145008ee13e6ed8))

## [1.9.4](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.9.3...v1.9.4) (2026-12-01)

### 🐛 Bug Fixes

* render the Material You icon as a tinted alpha silhouette instead of an opaque black disc
* store the monochrome drawable in a new resource so the icon patch also applies to 3.3.1

## [1.9.1](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.9.0...v1.9.1) (2026-12-01)

### 🐛 Bug Fixes

* use a clean globe outline for the Material You icon ([f491559](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/f491559e658ac65a6a87c977134a3065c4cb4169))

## [1.9.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.8.0...v1.9.0) (2026-12-01)

### ✨ New Features

* add Material You monochrome launcher icon ([10abb37](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/10abb373fd2dc9535d0077a6b578560109e324aa))

## [1.8.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.7.0...v1.8.0) (2026-12-01)

### ✨ New Features

* hide archive caption and Pro settings rows; add action-row toggle ([fe60c04](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/fe60c047b584b2e30958a4d066743336f317e405))

## [1.7.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.6.0...v1.7.0) (2026-12-01)

### ✨ New Features

* force local Pro for guest sessions; drop experimental label ([4eab44a](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/4eab44a6470411ddfa11af2d8eb671a473f3edac))

## [1.6.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.5.0...v1.6.0) (2026-12-01)

### ✨ New Features

* remove randomize button and widen archive action ([402b5e3](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/402b5e3d2e6b629fbde3cc94af117d49c791efb3))

## [1.5.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.4.0...v1.5.0) (2026-12-01)

### ✨ New Features

* remove screen freeze patch and align archive video icon ([1888d20](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/1888d2024839d89f06953fd079dade53ab547ccf))

## [1.4.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.3.0...v1.4.0) (2026-12-01)

### ✨ New Features

* auto-decline ad consent with non-personalized ads ([bd3bab0](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/bd3bab0d70246e384b9ab192edb88f402708c7c5))

### 🐛 Bug Fixes

* document combining Pro rewarded ads with ad privacy ([7e8fce3](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/7e8fce35fa90a5dd2043910030be307b734d95f6))

## [1.3.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.2.0...v1.3.0) (2026-12-01)

### ✨ New Features

* add AMOLED and Pro rewarded ads patches ([15c9439](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/15c9439cf5de79509f7ec0eb668dc277d2102928))

## [1.2.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.1.0...v1.2.0) (2026-12-01)

### ✨ New Features

* add ad privacy and experimental screen freeze patches ([2828c0c](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/2828c0ce45e818195f45816bbafa10b61f7a4cef))

## [1.1.0](https://github.com/Brokoli5191/geotrivia-morphe-patches/compare/v1.0.0...v1.1.0) (2026-12-01)

### ✨ New Features

* restore archive video button ([6323466](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/632346657a747757fb4c0824757ab598f20852af))

## 1.0.0 (2026-12-01)

### ✨ New Features

* add Geotrivia Morphe patches ([39c89aa](https://github.com/Brokoli5191/geotrivia-morphe-patches/commit/39c89aa0ef93cd9a124cc5c5deb6a844f44a6250))
