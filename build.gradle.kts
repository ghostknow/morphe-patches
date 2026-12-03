group = "app.ghostknow"

patches {
    about {
        name = "ghostknow myTV SUPER Patches"
        description = "myTV SUPER patches for use with Morphe"
        source = "git@github.com:ghostknow/morphe-mytvsuper-patches.git"
        author = "ghostknow"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

// Separate configuration so gson is available at runtime for the
// generatePatchesList task but never bundled into the APK.
val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // jar, not build: build runs check/test which don't exist here yet.
        // The generator reads build/libs/patches-<version>.mpp produced by jar.
        dependsOn(jar)

        // compileClasspath includes compileOnly dependencies (like morphe-patcher added by
        // the app.morphe.patches plugin), making app.morphe.util.PatchListGeneratorKt accessible.
        classpath = sourceSets["main"].runtimeClasspath +
                    sourceSets["main"].compileClasspath +
                    patchListGeneratorClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
        args(project.version.toString())
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
