rootProject.name = "interop-gradle"

pluginManagement {
    plugins {
        kotlin("jvm") version "1.8.0"
    }

    repositories {
        mavenLocal()
        gradlePluginPortal()
        mavenCentral()
    }
}
