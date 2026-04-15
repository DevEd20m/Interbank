// JaCoCo coverage configuration for the Interbank project.
// Apply to modules that have actual source code to measure.

// To run coverage verification:
//   ./gradlew jacocoTestReport jacocoTestCoverageVerification
//
// To generate HTML reports:
//   ./gradlew jacocoTestReport
//   Reports will be at: <module>/build/reports/jacoco/

subprojects {
    afterEvaluate {
        // Only apply JaCoCo to modules that have Kotlin source files
        val hasKotlinSources = file("$projectDir/src/main/java").exists() &&
            fileTree("$projectDir/src/main/java").matching { include("**/*.kt") }.files.isNotEmpty()

        if (hasKotlinSources && plugins.hasPlugin("com.android.library")) {
            apply(plugin = "jacoco")

            extensions.configure<JacocoPluginExtension> {
                toolVersion = "0.8.12"
            }

            tasks.register<JacocoReport>("jacocoTestReport") {
                dependsOn("testDebugUnitTest")

                reports {
                    xml.required.set(true)
                    html.required.set(true)
                }

                val kotlinClasses = fileTree("$buildDir/tmp/kotlin-classes/debug") {
                    exclude(
                        "**/di/**",           // Hilt modules
                        "**/*_Factory.*",      // Dagger generated
                        "**/*_HiltModules*",   // Hilt generated
                        "**/*Module_*.*",      // Dagger module bindings
                        "**/*Hilt_*.*",        // Hilt generated
                        "**/BuildConfig.*"     // Build config
                    )
                }

                classDirectories.setFrom(kotlinClasses)
                sourceDirectories.setFrom("$projectDir/src/main/java")
                executionData.setFrom(
                    fileTree(buildDir) { include("jacoco/testDebugUnitTest.exec") }
                )
            }

            tasks.register<JacocoCoverageVerification>("jacocoTestCoverageVerification") {
                dependsOn("jacocoTestReport")

                violationRules {
                    rule {
                        limit {
                            minimum = "0.80".toBigDecimal()
                        }
                    }
                }

                val kotlinClasses = fileTree("$buildDir/tmp/kotlin-classes/debug") {
                    exclude(
                        "**/di/**",
                        "**/*_Factory.*",
                        "**/*_HiltModules*",
                        "**/*Module_*.*",
                        "**/*Hilt_*.*",
                        "**/BuildConfig.*"
                    )
                }

                classDirectories.setFrom(kotlinClasses)
                sourceDirectories.setFrom("$projectDir/src/main/java")
                executionData.setFrom(
                    fileTree(buildDir) { include("jacoco/testDebugUnitTest.exec") }
                )
            }
        }
    }
}
