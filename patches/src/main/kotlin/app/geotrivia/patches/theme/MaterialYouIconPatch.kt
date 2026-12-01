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

// 216x216 alpha mask of the original Geotrivia foreground. Blue is fully
// opaque so it receives the launcher's standard Material You color; green
// and the face use lower alpha levels for distinct shades.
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
