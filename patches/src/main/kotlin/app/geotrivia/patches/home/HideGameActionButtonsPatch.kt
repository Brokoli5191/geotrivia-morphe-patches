package app.geotrivia.patches.home

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.geotrivia.patches.shared.editHermesBundle
import app.morphe.patcher.patch.patch

// DailyArchiveActionRow in Geotrivia 3.3.1 renders the randomize/archive
// buttons below each game tile on the home screen.
private const val ACTION_ROW_OFFSET = 0x01297AA2

/**
 * Removes the complete action row below every game tile on the home screen.
 * The game cards remain, but the randomize and archive buttons are hidden.
 */
@Suppress("unused")
val hideGameActionButtonsPatch = patch(
    name = "Hide game action buttons",
    description = "Removes the randomize and archive buttons below each game tile on the home " +
        "screen. The game cards remain playable. Disabled by default.",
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
            }
        }
    }
}
