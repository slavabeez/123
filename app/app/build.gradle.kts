plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "ru.matule.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "ru.matule.app"
        // По ТЗ минимальная версия — Android 13 (API 33). Для проверки на старых телефонах
        // можно собрать с -Pmatule.minSdk=28 (Android 9); код поддерживает API 28+.
        minSdk = providers.gradleProperty("matule.minSdk").orElse("33").get().toInt()
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        // Адрес Pocketbase: 10.0.2.2 — это localhost хоста из эмулятора.
        val baseUrl = providers.gradleProperty("matule.baseUrl").orElse("http://10.0.2.2:8090").get()
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
        // Ключ AppMetrica (Яндекс-метрика); без ключа аналитика отключена.
        val metricaKey = providers.gradleProperty("matule.appmetricaKey").orElse("").get()
        buildConfigField("String", "APPMETRICA_KEY", "\"$metricaKey\"")

        // Демо-режим (-Pmatule.demo=true): вместо сервера — локальные данные на устройстве.
        // Ставится рядом с обычной версией (свой applicationId и название).
        val demo = providers.gradleProperty("matule.demo").orElse("false").get().toBoolean()
        buildConfigField("Boolean", "DEMO", demo.toString())
        manifestPlaceholders["appLabel"] = if (demo) "Matule (демо)" else "Matule"
        if (demo) applicationIdSuffix = ".demo"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation("ru.matule:uikit")
    implementation("ru.matule:network")

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.work.runtime)
    implementation(libs.coil.compose)
    implementation(libs.appmetrica)
    debugImplementation(libs.androidx.compose.ui.tooling)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
