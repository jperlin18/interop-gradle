plugins {
    `kotlin-dsl`
    `java-gradle-plugin`
}

repositories {
    mavenLocal()
    mavenCentral()
    gradlePluginPortal()
}

dependencies {
    implementation(libs.releases.hub.gradle.plugin)
}

gradlePlugin {
    plugins {
        create("interopGradleDependencyPlugin") {
            id = "com.projectronin.interop.gradle.dependency"
            implementationClass = "com.projectronin.interop.gradle.GradleDependencyPlugin"
        }
    }
}
