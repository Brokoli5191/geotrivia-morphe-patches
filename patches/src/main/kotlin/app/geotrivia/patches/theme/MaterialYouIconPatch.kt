package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.resourcePatch
import java.util.Base64

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MONOCHROME_ICON_PATH = "res/drawable-xxhdpi-v4/geotrivia_monochrome.png"
private val ADAPTIVE_ICONS = listOf(
    "res/mipmap-anydpi-v26/ic_launcher.xml",
    "res/mipmap-anydpi-v26/ic_launcher_round.xml",
)

// 432x432 monochrome silhouette of the original Geotrivia foreground.
private val MONOCHROME_ICON_BASE64 =
        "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"

/**
 * Adds a new drawable containing an alpha-only silhouette of the real launcher
 * foreground and points the adaptive icon's monochrome layer at it. Themed
 * launchers tint the opaque pixels with their Material You colors; the
 * transparent eyes and smile show the launcher background through.
 */
@Suppress("unused")
val materialYouIconPatch = resourcePatch(
    name = "Material You icon",
    description = "Adds a monochrome alpha silhouette of the real Geotrivia launcher " +
        "artwork so Android 13+ can tint it with the Material You theme colors. " +
        "The normal colored icon is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        val icon = Base64.getDecoder().decode(MONOCHROME_ICON_BASE64)
        get(MONOCHROME_ICON_PATH, false).apply {
            parentFile?.mkdirs()
            writeBytes(icon)
        }

        ADAPTIVE_ICONS.forEach { path ->
            document(path).use { document ->
                val root = document.documentElement
                val existing = root.getElementsByTagName("monochrome")
                if (existing.length == 0) {
                    val monochrome = document.createElement("monochrome")
                    monochrome.setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/geotrivia_monochrome",
                    )
                    root.appendChild(monochrome)
                } else {
                    (existing.item(0) as org.w3c.dom.Element).setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/geotrivia_monochrome",
                    )
                }
            }
        }
    }
}
