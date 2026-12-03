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
    register("debugPatcher") {
        doLast {
            val rt = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
            rt.files.filter { it.name.contains("morphe") }.forEach { jar ->
                println("JAR: ${jar.name}  size=${jar.length()}")
                exec {
                    commandLine("sh", "-c", "unzip -l '${jar.absolutePath}' | grep -E 'util/|PatchList' || echo '  (no util/ or PatchList entries found)'")
                }
            }
        }
    }

    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"

        dependsOn(build)

        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }

    // Used by gradle-semantic-release-plugin.
    publish {
        dependsOn("generatePatchesList")
    }
}
