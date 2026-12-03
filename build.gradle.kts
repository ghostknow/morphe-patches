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
            rt.files.filter { it.name.contains("morphe-patcher") || it.name.contains("morphe-patches") }.forEach {
                println("JAR: ${it.name}  size=${it.length()} path=${it.absolutePath}")
                val zip = java.util.zip.ZipFile(it)
                val e = zip.entries()
                var count = 0
                var hasPatchList = false
                while (e.hasMoreElements()) { 
                    count++
                    val entry = e.nextElement()
                    if (entry.name.contains("PatchList") || entry.name.startsWith("util/")) hasPatchList = true
                }
                zip.close()
                println("  entries=$count, has util.PatchListGeneratorKt=$hasPatchList")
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
