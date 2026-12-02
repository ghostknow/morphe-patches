package app.ghostknow.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_MYTVSUPER = Compatibility(
        name = "myTV SUPER",
        packageName = "com.tvb.mytvsuper",
        apkFileType = ApkFileType.APK,
        appIconColor = 0xE50914,
        signatures = setOf(
            // CN=TVB
            "9b7bd6127019450538117789ba8f2cdacc9992e8fc77e53505c40569a78d6b45",
        ),
        targets = listOf(
            AppTarget(
                version = null,
                minSdk = 24,
                isExperimental = true,
            ),
            AppTarget(
                version = "8.3.1",
                minSdk = 24,
            ),
        ),
    )
}
