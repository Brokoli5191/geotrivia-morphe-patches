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

// 216x216 alpha mask of the original Geotrivia foreground. Blue is
// half-opaque (128), which renders as the launcher's medium-gray Material You
// foreground. Green is lighter (80), the face darker (200), eye whites clear.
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
