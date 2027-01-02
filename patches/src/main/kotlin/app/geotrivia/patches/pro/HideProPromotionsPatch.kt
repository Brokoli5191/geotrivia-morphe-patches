package app.geotrivia.patches.pro

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA_3_5_2
import app.geotrivia.patches.shared.editHermesBundle
import app.geotrivia.patches.shared.logger
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch

// SettingsScreen in Geotrivia 3.5.2 decides here between the Pro card and a row for Pro.
private const val SETTINGS_ROW_OFFSET = 0x01644237

/** The functions in Geotrivia 3.5.2 that advertise Pro outside the archive, and what the user sees of them. */
private val PROMOTIONS = mapOf(
    "useHomeProBannerVisibility" to "the banner on the home screen",
    "SettingsProCard" to "the card in the settings",
    "PaywallPrompts" to "the purchase page that opens when the app starts",
    "takePaywallSlot" to "the purchase page that opens after a game",
)

/**
 * Hides the places where the app advertises Geotrivia Pro on its own. The Pro status keeps its
 * real value, so subscribers still get what they paid for and can manage their subscription.
 */
@Suppress("unused")
val hideProPromotionsPatch = patch(
    name = "Hide Pro promotions",
    description = "Removes the Geotrivia Pro banner from the home screen and the Pro card from the settings. " +
        "The purchase page no longer opens by itself. Without \"Disable ads\", an ordinary ad is shown after a " +
        "game where it would have opened. The archive still offers Pro. This does not unlock Pro. " +
        "Only for Geotrivia 3.5.2.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA_3_5_2)

    execute {
        editHermesBundle {
            // Morphe Manager 2.13.0 adds this patch to a selection that was saved for 3.3.1, and it
            // stays selected for people who go back to 3.3.1. Nobody checked what it would change
            // there, so leave the app alone instead of stopping the run.
            if (isVersion331) {
                logger.warning("\"Hide Pro promotions\" only works with Geotrivia 3.5.2, so it changed nothing.")
                return@editHermesBundle
            }

            val missing = PROMOTIONS.filterKeys { !returnNullIfFound(it) }
            if (missing.size == PROMOTIONS.size) {
                throw PatchException("Found no promotion for Geotrivia Pro in this app version.")
            }
            missing.values.forEach {
                logger.warning("Could not remove $it, because it was not found in this app version.")
            }

            if (isVersion352) {
                // If the settings are opened before the Pro status is known, they show a row instead
                // of the card: wasKnown && !hasPro. The row advertises Pro or, if the purchase
                // service failed, offers to try again. The app also tries again by itself when it
                // comes back to the foreground.
                // JmpFalse +6, r41 / Not r41, r58
                // ->
                // JmpFalse +3, r41 no longer skips the Not, which leaves !hasPro. The row then only
                // appears once the app knows that the user is a subscriber.
                replaceBytes(
                    SETTINGS_ROW_OFFSET,
                    byteArrayOf(0x92.toByte(), 0x06, 0x29, 0x0B, 0x29, 0x3A),
                    byteArrayOf(0x92.toByte(), 0x03, 0x29, 0x0B, 0x29, 0x3A),
                    "SettingsScreen",
                )
            } else {
                logger.warning("The settings can still show a row for Geotrivia Pro in this app version.")
            }
        }
    }
}
