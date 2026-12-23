plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "tw.asm.livewallpaper"
    compileSdk = 35

    defaultConfig {
        applicationId = "tw.asm.livewallpaper"
        minSdk = 26
        targetSdk = 35
        versionCode = 5
        versionName = "0.4.2"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
