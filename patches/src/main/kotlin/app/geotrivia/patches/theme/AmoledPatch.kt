package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.geotrivia.patches.shared.editHermesBundle
import app.morphe.patcher.patch.patch

// The two dark-theme background strings in Geotrivia 3.3.1.
private val AMOLED_OFFSETS = intArrayOf(1_876_160, 4_161_552)

/**
 * Replaces the dark-theme background color #202020 with pure black.
 * Surfaces, cards and text keep their existing colors.
 */
@Suppress("unused")
val amoledDarkBackgroundPatch = patch(
    name = "AMOLED dark background",
    description = "Changes the dark-mode canvas background to pure black. " +
        "Only the background is changed; cards, text and accents keep their colors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        editHermesBundle {
            if (isVersion331) {
                AMOLED_OFFSETS.forEach { offset ->
                    replaceBytes(
                        offset,
                        "#202020".toByteArray(Charsets.US_ASCII),
                        "#000000".toByteArray(Charsets.US_ASCII),
                        "dark background",
                    )
                }
            } else {
                replaceText("#202020", "#000000")
            }
        }
    }
}
