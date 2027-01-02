package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.geotrivia.patches.shared.editHermesBundle
import app.geotrivia.patches.shared.logger
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull

// The two dark-theme background strings in Geotrivia 3.3.1.
private val AMOLED_OFFSETS = intArrayOf(1_876_160, 4_161_552)

// MainTabBar in Geotrivia 3.5.2 reads its background color here.
private const val TAB_BAR_COLOR_OFFSET = 0x01340E29

// The colors selectedControl and onSelectedControl of the dark theme in Geotrivia 3.5.2.
private const val DARK_THEME_CONTROL_COLORS_OFFSET = 0x00FF8250

/**
 * Replaces the dark-theme background color #202020 with pure black.
 * Cards and text keep their existing colors.
 *
 * In 3.5.2 the bottom bar on phones becomes black too. In versions other than 3.3.1, so does the
 * splash screen. The app only has a dark one for Android 12 and newer.
 */
@Suppress("unused")
val amoledDarkBackgroundPatch = patch(
    name = "AMOLED dark background",
    description = "Changes the dark-mode canvas background to pure black. In Geotrivia 3.5.2 the bottom bar on " +
        "phones and, on Android 12 and newer, the splash screen become black too. " +
        "Cards, text and accents keep their colors.",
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
                return@editHermesBundle
            }

            replaceText("#202020", "#000000")

            if (isVersion352) {
                // The bar has the gray color of the cards (surface). Let it read onSelectedControl,
                // which nothing else uses. In the light theme, both are white.
                replaceBytes(
                    TAB_BAR_COLOR_OFFSET,
                    byteArrayOf(0x37, 0x02, 0x03, 0x01, 0x51, 0xE1.toByte()),
                    byteArrayOf(0x37, 0x02, 0x03, 0x01, 0xFB.toByte(), 0xB3.toByte()),
                    "MainTabBar",
                )
                // #171717 -> the color of the background
                replaceBytes(
                    DARK_THEME_CONTROL_COLORS_OFFSET,
                    byteArrayOf(0x2A, 0x0D, 0x19, 0x0C),
                    byteArrayOf(0x2A, 0x0D, 0x2F, 0x0C),
                    "dark theme",
                )
            } else {
                logger.warning("The bottom bar stays gray in this app version.")
            }

            // This comes last, because it would stay in the app even if one of the edits above threw.
            val splashColors = resourceXmlOrNull("res/values-night-v31/colors.xml")?.use { colors ->
                listOf("splashscreen_background", "activityBackground")
                    .mapNotNull { colors.resourceOrNull(it) }
                    .onEach { it.text = "#000000" }
            }
            if (splashColors.isNullOrEmpty()) {
                logger.warning("The splash screen keeps its color in this app version.")
            }
        }
    }
}
