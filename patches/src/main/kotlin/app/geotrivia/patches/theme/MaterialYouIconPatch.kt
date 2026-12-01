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

// 216x216 alpha mask of the original Geotrivia foreground. Each source
// color becomes a distinct alpha level: blue -> 80, green -> 160,
// face/smile -> 255, eye whites -> 0. The launcher tints this mask and the
// alpha levels become shades between the themed background and tint.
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
