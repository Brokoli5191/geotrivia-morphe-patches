package app.geotrivia.patches.pro

import app.geotrivia.patches.pairip.disablePairIpPatch
import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

/**
 * Makes the RevenueCat CustomerInfo map report an active "Geotrivia Pro"
 * entitlement. This drives the app's local hasPro state:
 *
 * - ads are disabled by GoogleMobileAdsProvider
 * - the paywall/purchase CTA switches to the Pro state
 *
 * The archive is server-authoritative. This patch intentionally does not
 * fake ad rewards or server responses, so archived daily games can still be
 * rejected by the backend.
 */
@Suppress("unused")
val unlockProPatch = patch(
    name = "Unlock Geotrivia Pro (client-side)",
    description = "Unlocks the local Pro entitlement: removes ads and the Pro purchase prompt. " +
        "Archive access is server-side and is NOT bypassed; archived puzzles still need a " +
        "real Pro subscription or the normal ad unlock.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    // A patched APK cannot start without the PairIP bypass, so select it too.
    dependsOn(disablePairIpPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // EntitlementInfosMapperKt.map ends with:
        //   move-result-object p0
        //   return-object p0
        // Insert before the return so p0 already holds the mapped entitlements.
        EntitlementInfosMapperFingerprint.method.apply {
            val returnIndex = implementation!!.instructions.count() - 1
            addInstructions(
                returnIndex,
                """
                    invoke-static {p0}, Lapp/geotrivia/extension/ProPatch;->unlock(Ljava/util/Map;)Ljava/util/Map;
                    move-result-object p0
                """,
            )
        }
    }
}
