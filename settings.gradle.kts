pluginManagement {
    repositories {
        mavenLocal()
        mavenCentral()
        gradlePluginPortal()
        maven("https://maven.fabricmc.net/")
        maven("https://maven.kikugie.dev/snapshots") { name = "KikuGie Snapshots" }
    }
    }

plugins {
    id("dev.kikugie.stonecutter") version "0.7.10"
}

stonecutter {
    create(rootProject) {
        // See https://stonecutter.kikugie.dev/wiki/start/#choosing-minecraft-versions
        versions(
            "1.21.11"
        ).buildscript("build.gradle.kts")
        versions(
            "26.1",
            "26.2",
            "26.3"
        ).buildscript("unobfuscated.gradle.kts")
        vcsVersion = "1.21.11"
    }

}

rootProject.name = "lucidity"
