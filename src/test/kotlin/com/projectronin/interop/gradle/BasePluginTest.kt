package com.projectronin.interop.gradle

import org.gradle.api.JavaVersion
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.internal.artifacts.ivyservice.resolutionstrategy.DefaultCachePolicy
import org.gradle.api.internal.artifacts.ivyservice.resolutionstrategy.DefaultResolutionStrategy
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.provider.Provider
import org.gradle.api.tasks.SourceSet
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class BasePluginTest {
    private lateinit var project: Project

    @BeforeEach
    fun setup() {
        project = getProject()
        project.pluginManager.apply("com.projectronin.interop.gradle.base")
    }

    @Test
    fun `includes kotlin jvm plugin`() {
        assertNotNull(project.plugins.findPlugin("org.jetbrains.kotlin.jvm"))
    }

    @Test
    fun `includes ktlint plugin`() {
        assertNotNull(project.plugins.findPlugin("org.jlleitschuh.gradle.ktlint"))
    }

    @Test
    fun `sets java source compatibility`() {
        assertEquals(JavaVersion.VERSION_17, project.getExtension<JavaPluginExtension>("java").sourceCompatibility)
    }

    @Test
    fun `adds maven local repository`() {
        assertTrue(project.repositories.contains(project.repositories.mavenLocal()))
    }

    @Test
    fun `adds maven central repository`() {
        assertTrue(project.repositories.contains(project.repositories.mavenCentral()))
    }

    @Test
    fun `adds gradle plugin portal repository`() {
        assertTrue(project.repositories.contains(project.repositories.gradlePluginPortal()))
    }

    @Test
    fun `sets KotlinCompile options`() {
        val compile = project.getTask<KotlinCompile>("compileKotlin")
        val options = compile.compilerOptions
        assertEquals(listOf("-Xjsr305=strict"), options.freeCompilerArgs.get())
        assertEquals(JvmTarget.JVM_17, options.jvmTarget.get())
    }

    @Test
    fun `includes Kotlin dependencies`() {
        val mainSourceSet =
            project.sourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME)
        mainSourceSet.compileClasspath.assertHasJars(
            "kotlin-reflect",
            "kotlin-stdlib-jdk8",
        )
    }

    @Test
    fun `includes logging dependencies`() {
        val mainSourceSet =
            project.sourceSets().getByName(SourceSet.MAIN_SOURCE_SET_NAME)
        mainSourceSet.compileClasspath.assertHasJars("kotlin-logging-jvm", "slf4j-api")
        mainSourceSet.runtimeClasspath.assertHasJars("logback-classic")
    }

    @Test
    fun `loadKtlintReporters depends on cleanLoadKtlintReporters`() {
        val task = project.tasks.named("loadKtlintReporters").get()
        val dependencies = task.dependsOn.filterIsInstance<Provider<Task>>().map { it.get() }

        assertTrue(dependencies.contains(project.tasks.named("cleanLoadKtlintReporters").get()))
    }

    @Test
    fun `disables changing module caching`() {
        val property = DefaultCachePolicy::class.java.getDeclaredField("keepChangingModulesFor")
        property.isAccessible = true

        project.configurations.forEach { configuration ->
            val strategy = configuration.resolutionStrategy as DefaultResolutionStrategy

            val changingModulesTime = property.get(strategy.cachePolicy) as Long
            assertEquals(0L, changingModulesTime)
        }
    }
}
