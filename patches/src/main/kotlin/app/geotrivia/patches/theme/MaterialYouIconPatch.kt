package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.resourcePatch

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private val ADAPTIVE_ICONS = listOf(
    "res/mipmap-anydpi-v26/ic_launcher.xml",
    "res/mipmap-anydpi-v26/ic_launcher_round.xml",
)

/**
 * Adds a monochrome globe layer to the adaptive launcher icon. Android 13+
 * uses it for the Material You themed icon; older launchers keep the normal
 * color icon.
 */
@Suppress("unused")
val materialYouIconPatch = resourcePatch(
    name = "Material You icon",
    description = "Adds a monochrome globe layer to the adaptive launcher icon so Android 13+ " +
        "can render the Geotrivia icon in the Material You theme colors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        ADAPTIVE_ICONS.forEach { path ->
            document(path).use { document ->
                val root = document.documentElement
                if (root.getElementsByTagName("monochrome").length == 0) {
                    val monochrome = document.createElement("monochrome")
                    monochrome.setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/globe",
                    )
                    root.appendChild(monochrome)
                }
            }
        }
    }
}
