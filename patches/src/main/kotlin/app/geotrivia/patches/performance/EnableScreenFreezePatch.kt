package app.geotrivia.patches.performance

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// react-native-screens module #9456 in Geotrivia 3.3.1.
// At relative offset 0x95 the module stores its global freeze flag:
//   LoadConstFalse r1
//   StoreNPToEnvironment env, slot 3, r1
private const val FREEZE_FLAG_OFFSET = 0x00F4112B

/**
 * react-native-screens initializes its global freeze flag to false and the app
 * never calls enableFreeze(true). Freezing inactive screens is an official
 * react-native-screens feature; it can reduce work when switching bottom tabs.
 *
 * This is experimental: some screens may show stale content until they are
 * focused again. The patch is therefore disabled by default.
 */
@Suppress("unused")
val enableScreenFreezePatch = patch(
    name = "Enable screen freeze on blur (experimental)",
    description = "Freezes inactive react-native-screens screens to reduce work during tab switches. " +
        "Experimental: may show stale content on inactive screens.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        val bundle = resourceFile(BUNDLE_PATH)
        val bytes = bundle.readBytes()

        if (bytes.size != BUNDLE_SIZE) {
            throw PatchException(
                "Unexpected index.android.bundle size: ${bytes.size}. " +
                    "This patch is only verified for Geotrivia 3.3.1.",
            )
        }

        val digest = MessageDigest.getInstance("SHA-1")
        val storedHash = bytes.copyOfRange(bytes.size - SHA1_SIZE, bytes.size)
        val currentHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        if (!currentHash.contentEquals(storedHash)) {
            throw PatchException("The Geotrivia 3.3.1 Hermes bundle has an unexpected SHA-1 hash.")
        }

        // LoadConstFalse r1 -> LoadConstTrue r1
        val oldValue = byteArrayOf(0x79, 0x01)
        val newValue = byteArrayOf(0x78, 0x01)
        val current = bytes.copyOfRange(FREEZE_FLAG_OFFSET, FREEZE_FLAG_OFFSET + oldValue.size)
        if (!current.contentEquals(oldValue)) {
            throw PatchException(
                "Unexpected react-native-screens freeze flag bytes: " + current.toHex() +
                    " (expected " + oldValue.toHex() + ").",
            )
        }

        newValue.copyInto(bytes, FREEZE_FLAG_OFFSET)
        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)
    }
}

private fun ByteArray.toHex() = joinToString(" ") { "%02X".format(it) }
