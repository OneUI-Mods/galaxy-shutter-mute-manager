// Galaxy Shutter Mute Manager アプリモジュールの build.gradle.kts
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "net.ryuya.dev.galaxyshutter.mute.manager"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        applicationId = "net.ryuya.dev.galaxyshutter.mute.manager"
        minSdk = 26
        targetSdk = 37
        versionCode = 23
        versionName = "1.2.20"

        ndk {
            // 64bit arm64-v8a 端末向けのため不要 ABI の .so を除外する
            abiFilters += "arm64-v8a"
        }
    }

    androidResources {
        // 対応 10 ロケールのみを APK に収録する
        localeFilters += listOf("en", "ja", "ko", "zh-rCN", "zh-rTW", "ru", "pt-rBR", "in", "tr", "es")
    }

    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }

    buildTypes {
        release {
            isDebuggable = false
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
            vcsInfo { include = false }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            // 実行時に不要なメタファイルのみ除外（Coroutines の META-INF/services/kotlinx.* と assets/ は保持）
            excludes +=
                listOf(
                    "DebugProbesKt.bin",
                    "kotlin/**",
                    "META-INF/*.version",
                    "META-INF/androidx/**",
                    "META-INF/LICENSE*",
                    "META-INF/NOTICE*",
                    "META-INF/*.kotlin_module",
                    "META-INF/AL2.0",
                    "META-INF/LGPL2.1",
                )
        }
    }
}

dependencies {
    // AndroidX コア
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Compose の依存バージョンを統一する
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.core)

    // Shizuku（インストール・権限付与に使用）
    implementation(libs.shizuku.api)
    implementation(libs.shizuku.provider)

    // ネットワーク（GitHub Releases API）
    implementation(libs.retrofit)
    implementation(libs.retrofit.gson)
    implementation(libs.okhttp)

    // 設定の永続化
    implementation(libs.datastore.preferences)

    // コルーチン
    implementation(libs.kotlinx.coroutines.android)

    // 通信ログはデバッグ版だけに含める
    debugImplementation(libs.okhttp.logging)
    debugImplementation(libs.androidx.ui.tooling)
}

dependencies { testImplementation("junit:junit:4.13.2") }

kotlin { compilerOptions { jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17 } }
