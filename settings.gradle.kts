pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/") { name = "FabricMC" }
        maven("https://maven.ornithemc.net/releases") { name = "Ornithe Releases" }
        maven("https://maven.kikugie.dev/releases") { name = "KikuGie Releases" }
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }

    plugins {
        id("ploceus") version "1.19.2"
        id("me.modmuss50.mod-publish-plugin") version "2.2.1"
    }
}

plugins {
    id("dev.kikugie.stonecutter") version "0.10.1"

    id("dev.kikugie.loom-back-compat") version "0.4.3"

    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

stonecutter {
    create(rootProject) {
        fun match(project: String, vararg loaders: String) {
            for (loader in loaders) version("$project-$loader", project)
        }

        match("1.8.9", "ornithe")
        match("1.21.1", "fabric")
        match("1.21.11", "fabric")
        match("26.1", "fabric")
        match("26.2", "fabric")
        match("26.3", "fabric")
        match("26.4", "fabric")
        vcsVersion = "26.4-fabric"
    }
}

rootProject.name = "Freelook"
