plugins {
    // this is necessary to avoid the plugins to be loaded multiple times
    // in each subproject's classloader
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ktor) apply false
}

tasks.register<Exec>("runWebApp") {
    group = "application"
    description = "Builds the Kotlin/JS library and starts the Astro dev server on port 8080 (requires pnpm install)"
    dependsOn(":app:sharedLogic:jsBrowserDevelopmentLibraryDistribution")
    workingDir = rootDir
    commandLine("pnpm", "--filter", "webApp", "start")
}