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

// The build-script classpath holds the app.morphe.patches plugin JAR, which is where
// app.morphe.util.PatchListGeneratorKt lives. JavaExec spawns a new JVM without the
// Gradle build-script classpath, so we capture it here and pass it explicitly.
val pluginJars = files(buildscript.configurations.getByName("classpath").files)

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // jar, not build: build runs check/test which don't exist here yet.
        // The generator reads build/libs/patches-<version>.mpp produced by jar.
        dependsOn(jar)

        classpath = sourceSets["main"].runtimeClasspath + pluginJars + patchListGeneratorClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
        args(project.version.toString())
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
