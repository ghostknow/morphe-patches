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

// The app.morphe.patches plugin JAR (loaded via settings.gradle.kts) contains
// app.morphe.util.PatchListGeneratorKt.  JavaExec spawns a new JVM without the
// Gradle build-script classpath, so we receive the JAR files from the settings
// classpath that settings.gradle.kts exposed through rootProject extra properties.
@Suppress("UNCHECKED_CAST")
val morphePluginJars = rootProject.extensions.extraProperties["morphePluginJars"] as FileCollection

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        // jar, not build: build runs check/test which don't exist here yet.
        // The generator reads build/libs/patches-<version>.mpp produced by jar.
        dependsOn(jar)

        doFirst {
            // Inspect morphe JARs to find which one has PatchListGeneratorKt
            val allJars = (sourceSets["main"].runtimeClasspath + sourceSets["main"].compileClasspath + morphePluginJars + patchListGeneratorClasspath).files
            allJars.filter { it.name.contains("morphe") }.forEach { jar ->
                println("=== ${jar.name} ===")
                val zip = java.util.zip.ZipFile(jar)
                val e = zip.entries()
                while (e.hasMoreElements()) {
                    val entry = e.nextElement()
                    if (entry.name.contains("PatchList") || entry.name.startsWith("app/morphe/util")) {
                        println("  ${entry.name}")
                    }
                }
                zip.close()
            }
        }

        classpath = sourceSets["main"].runtimeClasspath + sourceSets["main"].compileClasspath + morphePluginJars + patchListGeneratorClasspath
        mainClass.set("app.morphe.util.PatchListGeneratorKt")
        args(project.version.toString())
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
