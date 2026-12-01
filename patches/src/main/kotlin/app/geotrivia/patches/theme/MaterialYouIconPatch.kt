package app.geotrivia.patches.theme

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.resourcePatch

private const val ANDROID_NS = "http://schemas.android.com/apk/res/android"
private const val GLOBE_DRAWABLE = "res/drawable/globe.xml"
private const val GLOBE_PATH = "M12,2 A10,10 0 1,0 12,22 A10,10 0 1,0 12,2 " +
    "M12,2 A4,10 0 1,0 12,22 A4,10 0 1,0 12,2 M2,12 L22,12"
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
    description = "Adds a clean monochrome globe outline to the adaptive launcher icon so " +
        "Android 13+ can render the Geotrivia icon in the Material You theme colors.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        // Replace the RevenueCat globe glyph with a clean outline globe. The
        // previous filled glyph was clipped into a puzzle-piece shape by the
        // adaptive-icon mask. The group keeps it inside the safe zone.
        document(GLOBE_DRAWABLE).use { document ->
            val root = document.documentElement
            val path = root.getElementsByTagName("path").item(0) as? org.w3c.dom.Element
                ?: throw PatchException("Globe vector has no path element.")
            path.setAttributeNS(ANDROID_NS, "android:fillColor", "#00000000")
            path.setAttributeNS(ANDROID_NS, "android:strokeColor", "#FF000000")
            path.setAttributeNS(ANDROID_NS, "android:strokeWidth", "1.4")
            path.setAttributeNS(ANDROID_NS, "android:strokeLineCap", "round")
            path.setAttributeNS(ANDROID_NS, "android:pathData", GLOBE_PATH)
            if (root.getElementsByTagName("group").length == 0) {
                val group = document.createElement("group")
                group.setAttributeNS(ANDROID_NS, "android:scaleX", "0.70")
                group.setAttributeNS(ANDROID_NS, "android:scaleY", "0.70")
                group.setAttributeNS(ANDROID_NS, "android:pivotX", "12")
                group.setAttributeNS(ANDROID_NS, "android:pivotY", "12")
                root.removeChild(path)
                group.appendChild(path)
                root.appendChild(group)
            }
        }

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
