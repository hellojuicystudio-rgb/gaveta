// SPDX-License-Identifier: GPL-3.0-only

import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.artifacts.component.ProjectComponentIdentifier

plugins {
    base
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.compose.compiler) apply false
    alias(libs.plugins.ktlint)
}

val coreModel = project(":core:model")
val architectureClasspathNames =
    listOf(
        "testCompileClasspath",
        "testRuntimeClasspath",
    )
val verifyArchitecture =
    tasks.register("verifyArchitecture") {
        group = "verification"
        description = "Verifies that :core:model has no Android or other Gaveta module dependencies."
        dependsOn(coreModel.tasks.named("test"))

        doLast {
            val violations = mutableListOf<String>()

            coreModel.configurations
                .filter { it.name in architectureClasspathNames }
                .forEach { configuration ->
                    configuration.incoming.resolutionResult.allComponents.forEach { component ->
                        when (val id = component.id) {
                            is ProjectComponentIdentifier -> {
                                if (id.projectPath != coreModel.path) {
                                    violations += "${configuration.name} depends on project ${id.projectPath}"
                                }
                            }

                            is ModuleComponentIdentifier -> {
                                val isAndroidDependency =
                                    id.group == "com.android" ||
                                        id.group.startsWith("com.android.") ||
                                        id.group == "androidx" ||
                                        id.group.startsWith("androidx.") ||
                                        (id.group == "com.google.android" && id.module == "android") ||
                                        id.module.startsWith("android-all") ||
                                        id.group.startsWith("org.robolectric")

                                if (isAndroidDependency) {
                                    violations += "${configuration.name} includes Android artifact ${id.group}:${id.module}"
                                }
                            }
                        }
                    }
                }

            val forbiddenImports =
                listOf(
                    Regex("^\\s*import\\s+android\\."),
                    Regex("^\\s*import\\s+androidx\\."),
                    Regex("^\\s*import\\s+java\\.io\\.File\\b"),
                    Regex("^\\s*import\\s+java\\.io\\.\\*"),
                )
            coreModel
                .fileTree("src/main/kotlin") {
                    include("**/*.kt")
                }.files
                .forEach { sourceFile ->
                    sourceFile.readLines().forEachIndexed { index, line ->
                        if (forbiddenImports.any { it.containsMatchIn(line) }) {
                            violations += "${sourceFile.relativeTo(coreModel.projectDir)}:${index + 1} imports a forbidden API"
                        }
                    }
                }

            check(violations.isEmpty()) {
                "Architecture rules violated in :core:model:\n${violations.joinToString(separator = "\n") { " - $it" }}"
            }
        }
    }

tasks.named("check") {
    dependsOn(verifyArchitecture)
    dependsOn("ktlintKotlinScriptCheck")
}

subprojects {
    plugins.withId("org.jlleitschuh.gradle.ktlint") {
        tasks.named("check") {
            dependsOn("ktlintCheck")
        }
    }
}
