package app.geotrivia.patches.privacy

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import java.security.MessageDigest

private const val BUNDLE_PATH = "assets/index.android.bundle"
private const val BUNDLE_SIZE = 21_067_908
private const val SHA1_SIZE = 20

// GoogleMobileAdsProvider in Geotrivia 3.3.1.
// adsEnabled = isReady && !hasPro. Forcing r10 to 0 skips the whole
// UMP consent flow (gatherConsent/showForm), ad SDK initialization and ad requests.
private const val ADS_ENABLED_OFFSET = 0x0129A51F

/**
 * Turns the ad privacy side fully off instead of presenting the UMP form:
 * no consent form, no personalized advertising, no legitimate-interest
 * selection and no ad requests. adsEnabled is forced to false, so the ad
 * provider completes without calling gatherConsent().
 */
@Suppress("unused")
val disableAdConsentPatch = patch(
    name = "Ad privacy: disable consent and ads",
    description = "Skips the Google UMP consent form and disables ad requests. " +
        "No personalized ads and no legitimate-interest processing.",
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

        // Mov r10, r8 -> LoadConstUInt8 r10, 0
        val oldValue = byteArrayOf(0x08, 0x0A, 0x08)
        val newValue = byteArrayOf(0x6E, 0x0A, 0x00)
        val current = bytes.copyOfRange(ADS_ENABLED_OFFSET, ADS_ENABLED_OFFSET + oldValue.size)
        if (!current.contentEquals(oldValue)) {
            throw PatchException(
                "Unexpected GoogleMobileAdsProvider adsEnabled bytes: " + current.toHex() +
                    " (expected " + oldValue.toHex() + ").",
            )
        }

        newValue.copyInto(bytes, ADS_ENABLED_OFFSET)
        val newHash = digest.digest(bytes.copyOfRange(0, bytes.size - SHA1_SIZE))
        newHash.copyInto(bytes, bytes.size - SHA1_SIZE)

        bundle.writeBytes(bytes)
    }
}

private fun ByteArray.toHex() = joinToString(" ") { "%02X".format(it) }
