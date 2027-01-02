package app.geotrivia.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    // Morphe Manager shows the description below the version, but only in Expert mode.
    private val VERSION_3_5_2 = AppTarget(version = "3.5.2", description = "Not tested on a phone yet")
    private val VERSION_3_3_1 = AppTarget(version = "3.3.1")

    /** For patches that work with every supported version. */
    val COMPATIBILITY_GEOTRIVIA = compatibility(VERSION_3_5_2, VERSION_3_3_1)

    /** For patches that only know the code of Geotrivia 3.3.1 and stop on any other version. */
    val COMPATIBILITY_GEOTRIVIA_3_3_1 = compatibility(VERSION_3_3_1)

    /** For patches that look for names Geotrivia 3.3.1 may not have. */
    val COMPATIBILITY_GEOTRIVIA_3_5_2 = compatibility(VERSION_3_5_2)

    private fun compatibility(vararg targets: AppTarget) = Compatibility(
        name = "Geotrivia",
        packageName = "com.geotrivia",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1B5E20,
        targets = targets.toList(),
    )
}
