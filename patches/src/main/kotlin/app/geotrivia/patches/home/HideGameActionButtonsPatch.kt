package app.geotrivia.patches.home

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.geotrivia.patches.shared.editHermesBundle
import app.geotrivia.patches.shared.logger
import app.morphe.patcher.patch.patch

// DailyArchiveActionRow in Geotrivia 3.3.1 renders the randomize/archive
// buttons below each game tile on the home screen.
private const val ACTION_ROW_OFFSET = 0x01297AA2

// DailyResultActions in Geotrivia 3.5.2 puts an archive button next to the
// statistics button once a daily game is finished.
private const val RESULT_ARCHIVE_BUTTON_OFFSET = 0x015CC666

/**
 * Removes the complete action row below every game tile on the home screen.
 * The game cards remain, but the randomize and archive buttons are hidden.
 * In Geotrivia 3.5.2 the archive button on the result screen of a daily game is removed too.
 */
@Suppress("unused")
val hideGameActionButtonsPatch = patch(
    name = "Hide game action buttons",
    description = "Removes the randomize and archive buttons below each game tile on the home " +
        "screen. The game cards remain playable. In Geotrivia 3.5.2 the archive button on the result " +
        "screen of a daily game is removed too, so there is practically no way left to open the archive, " +
        "even with a Pro subscription. Disabled by default.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        editHermesBundle {
            if (isVersion331) {
                // CreateEnvironment r4 / LoadParam r0, 1
                // ->
                // LoadConstNull r0 / Ret r0
                replaceBytes(
                    ACTION_ROW_OFFSET,
                    byteArrayOf(0x32, 0x04, 0x6C, 0x00),
                    byteArrayOf(0x77, 0x00, 0x5C, 0x00),
                    "DailyArchiveActionRow",
                )
            } else {
                returnNull("DailyArchiveActionRow")
                if (isVersion352) {
                    // Call3 r10, r12, r3, r11, r10 creates the button.
                    // ->
                    // LoadConstNull r10, three times to fill the same space
                    replaceBytes(
                        RESULT_ARCHIVE_BUTTON_OFFSET,
                        byteArrayOf(0x54, 0x0A, 0x0C, 0x03, 0x0B, 0x0A),
                        byteArrayOf(0x77, 0x0A, 0x77, 0x0A, 0x77, 0x0A),
                        "DailyResultActions",
                    )
                } else {
                    logger.warning("The archive button on the result screen stays in this app version.")
                }
            }
        }
    }
}
