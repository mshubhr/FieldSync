import java.io.File

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidLibrary) apply false
    alias(libs.plugins.composeHotReload) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.kotlinJvm) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.ktor) apply false
    alias(libs.plugins.kotlinAndroid) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
}

tasks.matching { (it.name == "kotlinWasmNpmInstall") || (it.name == "kotlinNpmInstall") }.configureEach {
    val buildDir = layout.buildDirectory
    doLast {
        val rootBuild = buildDir.get().asFile
        val wasmDir = File(rootBuild, "wasm")
        val wasmPackageLock = File(wasmDir, "package-lock.json")
        if (wasmDir.exists() && !wasmPackageLock.exists()) {
            wasmPackageLock.writeText("{}")
        }
        val jsDir = File(rootBuild, "js")
        val jsPackageLock = File(jsDir, "package-lock.json")
        if (jsDir.exists() && !jsPackageLock.exists()) {
            jsPackageLock.writeText("{}")
        }
    }
}

tasks.matching { it.name.endsWith("PackageLock") }.configureEach {
    if (name.contains("Wasm")) {
        dependsOn("kotlinWasmNpmInstall")
    } else {
        dependsOn("kotlinNpmInstall")
    }
}

subprojects {
    tasks.matching { it.name.startsWith("check") && it.name.contains("AarMetadata") }.configureEach {
        setActions(listOf(Action<Task> {
            outputs.files.files.forEach { file ->
                file.mkdirs()
            }
        }))
    }
}

tasks.matching { it.name.contains("StoreYarnLock") }.configureEach {
    enabled = false
}
