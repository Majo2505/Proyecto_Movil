import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.net.HttpURLConnection
import java.net.URI

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidMultiplatformLibrary)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.kotlinSerialization)
    alias(libs.plugins.detekt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.androidx.room3)
}

kotlin {
    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "Shared"
            isStatic = true
        }
    }

    android {
        namespace = "ucb.edu.bo.shared"
        compileSdk = libs.versions.android.compileSdk.get().toInt()
        minSdk = libs.versions.android.minSdk.get().toInt()

        compilerOptions {
            jvmTarget = JvmTarget.JVM_17
        }
        androidResources {
            enable = true
        }
        withHostTest {
            isIncludeAndroidResources = true
        }
        withDeviceTestBuilder {
            sourceSetTreeName = "test"
        }.configure {
            instrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        }
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.work.runtime.ktx)
            implementation(libs.koin.android)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.compose.uiTooling)
            implementation(libs.ktor.client.okhttp)
            implementation(libs.androidx.room3.sqlite.wrapper)
            implementation(project.dependencies.platform("com.google.firebase:firebase-bom:34.0.0"))
            implementation("com.google.firebase:firebase-messaging")
            implementation("com.google.firebase:firebase-analytics")
        }
        commonMain.dependencies {
            implementation(libs.koin.core)
            implementation(libs.koin.compose)
            implementation(libs.koin.compose.viewmodel)
            implementation(libs.compose.runtime)
            implementation(libs.compose.foundation)
            implementation(libs.compose.animation)
            implementation(libs.compose.material3)
            implementation(libs.compose.ui)
            implementation(libs.compose.components.resources)
            implementation(libs.compose.uiToolingPreview)
            implementation(libs.androidx.lifecycle.viewmodelCompose)
            implementation(libs.androidx.lifecycle.runtimeCompose)
            implementation(libs.navigation.compose)
            implementation(libs.kotlinx.serialization.json)
            implementation(libs.compose.materialIcons)
            implementation(libs.coil.compose)
            implementation(libs.coil.network.ktor)
            implementation(libs.ktor.client.core)
            implementation(libs.ktor.client.content.negotiation)
            implementation(libs.ktor.serialization.kotlinx.json)
            implementation(libs.ktor.client.logging)
            implementation(libs.androidx.room3.runtime)
            implementation(libs.androidx.sqlite.bundled)
            implementation(libs.firebase.database)
            implementation(libs.firebase.config)
            implementation(libs.firebase.firestore)
            implementation(libs.firebase.auth)
        }
        iosMain.dependencies {
            implementation(libs.ktor.client.darwin)
        }
        commonTest.dependencies {
            implementation(libs.kotlin.test)
            implementation(libs.ktor.client.mock)
            implementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.junit)
            implementation(libs.robolectric)
            implementation(libs.compose.uiTestJunit4)
            implementation(libs.compose.uiTestManifest)
        }
    }
}

dependencies {
    androidRuntimeClasspath(libs.compose.uiTooling)
    add("kspAndroid", libs.androidx.room3.compiler)
    add("kspIosArm64", libs.androidx.room3.compiler)
    add("kspIosSimulatorArm64", libs.androidx.room3.compiler)
}

room3 {
    schemaDirectory("$projectDir/schemas")
}

detekt {
    ignoreFailures = true
    buildUponDefaultConfig = true
    allRules = false
    config.setFrom("$projectDir/../config/detekt/detekt.yml")
    source.setFrom(
        "src/commonMain/kotlin",
        "src/androidMain/kotlin",
        "src/iosMain/kotlin"
    )
}

val locoApiKey = providers.gradleProperty("LOCO_API_KEY").orElse("")

val locoFeatures = listOf(
    "common", "navigation", "designsystem", "signin", "register",
    "home", "mood", "suggestions", "places", "social",
    "discover", "profile", "schedule", "push", "network", "config"
)

val locoLocales = mapOf("es-BO" to "values", "en" to "values-en")

tasks.register("downloadLocaliseTranslations") {
    group = "localization"
    description = "Descarga de Loco un archivo strings_<feature>.xml por feature e idioma"

    notCompatibleWithConfigurationCache("Descarga externa desde la API de Loco")

    doLast {
        val apiKey = locoApiKey.get().trim()
        if (apiKey.isEmpty()) {
            throw GradleException("Configura LOCO_API_KEY en el gradle.properties de tu usuario.")
        }

        val targetDir = projectDir.resolve("src/commonMain/composeResources")

        locoLocales.forEach { (locale, folder) ->
            locoFeatures.forEach { feature ->
                val url = URI("https://localise.biz/api/export/locale/$locale.xml?filter=$feature").toURL()
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Loco $apiKey")
                }

                val code = connection.responseCode
                if (code != 200) {
                    val error = connection.errorStream?.bufferedReader()?.readText() ?: "Error desconocido"
                    throw GradleException("Error al descargar $feature ($locale): $code $error")
                }

                val body = connection.inputStream.bufferedReader().readText()
                val destination = File(targetDir, "$folder/strings_$feature.xml")
                if (body.contains("<string ")) {
                    destination.parentFile.mkdirs()
                    destination.writeText(body.replace("\\'", "'"))
                    println("Descargado $feature ($locale) -> ${destination.name}")
                } else {
                    println("Sin textos para $feature ($locale), se omite")
                }
            }
        }
    }
}