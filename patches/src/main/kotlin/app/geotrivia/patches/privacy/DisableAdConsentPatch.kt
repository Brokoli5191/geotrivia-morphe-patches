package app.geotrivia.patches.privacy

import app.geotrivia.patches.shared.Constants.COMPATIBILITY_GEOTRIVIA
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

private const val CONSENT_MODULE = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsConsentModule;"

private object ConsentInfoFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "getConsentInformation",
    returnType = "Lcom/facebook/react/bridge/WritableMap;",
)

private object LoadFormFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "loadAndShowConsentFormIfRequired",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)

private object RequestInfoFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "requestInfoUpdate",
    returnType = "V",
    parameters = listOf(
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

private object PurposeConsentsFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "getPurposeConsents",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)

private object PurposeLegitimateInterestsFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "getPurposeLegitimateInterests",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)

private object ShowFormFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "showForm",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)

private object ShowPrivacyOptionsFormFingerprint : Fingerprint(
    definingClass = CONSENT_MODULE,
    name = "showPrivacyOptionsForm",
    returnType = "V",
    parameters = listOf("Lcom/facebook/react/bridge/Promise;"),
)

// The class, the method and the type it returns can get new obfuscated names with every app update.
// The name of the option it reads from the JS side stays the same.
private object AdRequestBuilderFingerprint : Fingerprint(
    parameters = listOf("Lcom/facebook/react/bridge/ReadableMap;"),
    filters = listOf(
        methodCall(definingClass = "Landroid/os/Bundle;", name = "<init>"),
        string("requestNonPersonalizedAdsOnly"),
    ),
)

/**
 * Skips the UMP consent form and reports the equivalent of
 * "Manage options -> every consent and legitimate interest off".
 *
 * Ads are not disabled. The ad request builder is additionally forced to
 * non-personalized mode so no personalized advertising is requested.
 */
@Suppress("unused")
val disableAdConsentPatch = patch(
    name = "Ad privacy: auto-decline consent",
    description = "Skips the UMP consent form and reports all consent and legitimate-interest " +
        "choices as off. Ads stay enabled and are requested as non-personalized.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_GEOTRIVIA)

    execute {
        ConsentInfoFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, Lcom/facebook/react/bridge/Arguments;->createMap()Lcom/facebook/react/bridge/WritableMap;
                move-result-object v0
                const-string v1, "status"
                const-string v2, "OBTAINED"
                invoke-interface {v0, v1, v2}, Lcom/facebook/react/bridge/WritableMap;->putString(Ljava/lang/String;Ljava/lang/String;)V
                const-string v1, "canRequestAds"
                const/4 v2, 0x1
                invoke-interface {v0, v1, v2}, Lcom/facebook/react/bridge/WritableMap;->putBoolean(Ljava/lang/String;Z)V
                const-string v1, "privacyOptionsRequirementStatus"
                const-string v2, "NOT_REQUIRED"
                invoke-interface {v0, v1, v2}, Lcom/facebook/react/bridge/WritableMap;->putString(Ljava/lang/String;Ljava/lang/String;)V
                const-string v1, "isConsentFormAvailable"
                const/4 v2, 0x0
                invoke-interface {v0, v1, v2}, Lcom/facebook/react/bridge/WritableMap;->putBoolean(Ljava/lang/String;Z)V
                return-object v0
            """,
        )

        LoadFormFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        RequestInfoFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p2, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        PurposeConsentsFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "0000000000"
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        PurposeLegitimateInterestsFingerprint.method.addInstructions(
            0,
            """
                const-string v0, "0000000000"
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        ShowFormFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        ShowPrivacyOptionsFormFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                invoke-interface {p1, v0}, Lcom/facebook/react/bridge/Promise;->resolve(Ljava/lang/Object;)V
                return-void
            """,
        )

        // Force "npa" into every AdManagerAdRequest bundle. This is a second
        // safeguard in case the JS layer does not propagate the all-off flags.
        AdRequestBuilderFingerprint.method.apply {
            val index = AdRequestBuilderFingerprint.instructionMatches.first().index
            val extras = getInstruction<FiveRegisterInstruction>(index).registerC
            val freeRegisters = getFreeRegisterProvider(index + 1, 2, extras)
            val key = freeRegisters.getFreeRegister4Bit()
            val value = freeRegisters.getFreeRegister4Bit()

            addInstructions(
                index + 1,
                """
                    const-string v$key, "npa"
                    const-string v$value, "1"
                    invoke-virtual {v$extras, v$key, v$value}, Landroid/os/BaseBundle;->putString(Ljava/lang/String;Ljava/lang/String;)V
                """,
            )
        }
    }
}
