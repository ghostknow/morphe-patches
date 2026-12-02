group = "app.ghostknow"

patches {
    about {
        name = "ghostknow myTV SUPER ATV Patches"
        description = "myTV SUPER Android TV patches for use with Morphe"
        source = "git@github.com:ghostknow/morphe-mytvsuper-atv-patches.git"
        author = "ghostknow"
        contact = "na"
        website = "na"
        license = "GPLv3"
    }
}

val patchListGeneratorClasspath = configurations.create("patchListGeneratorClasspath")

dependencies {
    compileOnly(libs.gson)
    patchListGeneratorClasspath(libs.gson)
}

tasks {
    register<JavaExec>("generatePatchesList") {
        description = "Build patch with patch list"
        dependsOn(build)
        classpath = sourceSets["main"].runtimeClasspath + patchListGeneratorClasspath
        mainClass.set("util.PatchListGeneratorKt")
    }
    publish {
        dependsOn("generatePatchesList")
    }
}
