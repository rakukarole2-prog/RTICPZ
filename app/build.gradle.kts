plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.rticpz.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rticpz.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 4
        versionName = "0.4.0"
    }
}
