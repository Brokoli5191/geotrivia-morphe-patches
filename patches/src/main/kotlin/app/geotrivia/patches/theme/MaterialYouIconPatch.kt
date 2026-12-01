package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.resourcePatch
import java.util.Base64

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val MONOCHROME_ICON_PATH = "res/drawable-xxhdpi-v4/ic_resume.png"
private val ADAPTIVE_ICONS = listOf(
    "res/mipmap-anydpi-v26/ic_launcher.xml",
    "res/mipmap-anydpi-v26/ic_launcher_round.xml",
)

// 216x216 grayscale conversion of the original Geotrivia foreground.
private val MONOCHROME_ICON_BASE64 =
        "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" +
        "/n/bOKG6r0JUjAAAAABJRU5ErkJggg=="

/**
 * Replaces an unused drawable with a grayscale copy of the real launcher
 * foreground and points the adaptive icon's monochrome layer at it.
 */
@Suppress("unused")
val materialYouIconPatch = resourcePatch(
    name = "Material You icon",
    description = "Uses the real Geotrivia launcher artwork as a grayscale Material You " +
        "monochrome layer. The normal colored icon is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        val icon = Base64.getDecoder().decode(MONOCHROME_ICON_BASE64)
        get(MONOCHROME_ICON_PATH, false).writeBytes(icon)

        ADAPTIVE_ICONS.forEach { path ->
            document(path).use { document ->
                val root = document.documentElement
                val existing = root.getElementsByTagName("monochrome")
                if (existing.length == 0) {
                    val monochrome = document.createElement("monochrome")
                    monochrome.setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/ic_resume",
                    )
                    root.appendChild(monochrome)
                } else {
                    (existing.item(0) as org.w3c.dom.Element).setAttributeNS(
                        ANDROID_NS,
                        "android:drawable",
                        "@drawable/ic_resume",
                    )
                }
            }
        }
    }
}
