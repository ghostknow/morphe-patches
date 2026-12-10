package app.ghostknow.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor

object Constants {
    val COMPATIBILITY_MYTVSUPER_ATV = Compatibility(
        name = "myTV SUPER (Android TV)",
        packageName = "com.tvb.mytvsuper.atv",
        apkFileType = ApkFileType.APKS,
        appIconColor = 0xE50914,
        signatures = setOf(
            // CN=TVB
            "00842e3c0fbff4a1699fae12506f5aaba694c4dac5d67db4c46c9c86c31d7afc",
        ),
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            AppTarget(
                version = "4.3.6",
                minSdk = 24,
            ),
        ),
        formFactor = FormFactor.TV,
    )
}
