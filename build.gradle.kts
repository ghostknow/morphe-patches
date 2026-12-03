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
            val patcherJar = rt.files.firstOrNull { it.name.contains("morphe-patcher") }
            if (patcherJar == null) {
                println("morphe-patcher JAR NOT FOUND on classpath!")
                return@doLast
            }
            println("Patcher JAR: ${patcherJar.name}  size=${patcherJar.length()}")
            val entries = project.zipTree(patcherJar).matching {
                include("**/*PatchList*", "**/util/**")
            }
            if (entries.isEmpty) {
                println("  NO util/ or PatchList entries in JAR")
            } else {
                entries.files.forEach { println("  found: ${it.name}") }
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
