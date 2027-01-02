package app.geotrivia.patches.privacy

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.geotrivia.patches.shared.editHermesBundle
import app.geotrivia.patches.shared.logger
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

// GoogleMobileAdsProvider in Geotrivia 3.3.1: adsEnabled = isReady && !hasPro.
private const val ADS_ENABLED_NOT_OFFSET = 0x0129A525

private object InitializeAdsFingerprint : Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsModule;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)

/**
 * Turns off the app's own ad switch. This is the state the app already uses
 * for subscribers, but the Pro status itself is left alone: hasPro and the
 * RevenueCat entitlements keep their real values.
 *
 * Rewarded videos are ads too, so archive games can no longer be unlocked by
 * watching one.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Turns off ad banners, interstitials and rewarded videos without changing the Pro status. " +
        "Archive games can then no longer be unlocked with a video. " +
        "In Geotrivia 3.5.2 the consent form does not appear either. " +
        "On Geotrivia 3.3.1, \"Pro + rewarded ads\" turns the ads back on.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        editHermesBundle {
            if (isVersion331) {
                // Not r10, r5 -> Not r10, r8. The Not is only reached while isReady (r8) is true,
                // so negating it instead of hasPro (r5) makes adsEnabled false in every case.
                replaceBytes(
                    ADS_ENABLED_NOT_OFFSET,
                    byteArrayOf(0x0B, 0x0A, 0x05),
                    byteArrayOf(0x0B, 0x0A, 0x08),
                    "GoogleMobileAdsProvider",
                )
                return@editHermesBundle
            }

            makeAndNotFalse("GoogleMobileAdsProvider", "hasPro")
            if (!isVersion352) {
                logger.warning("Disable ads was not tested with this app version. Check whether ads still appear.")
            }

            // Another build may start the ad SDK without asking the switch.
            InitializeAdsFingerprint.method.addInstructions(
                0,
                """
                    const-string v0, "Ads are disabled"
                    invoke-interface {p1, v0, v0}, Lcom/facebook/react/bridge/Promise;->reject(Ljava/lang/String;Ljava/lang/String;)V
                    return-void
                """,
            )
        }
    }
}
