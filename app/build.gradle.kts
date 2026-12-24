plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

dependencies {
    implementation("androidx.security:security-crypto:1.1.0-alpha06")
}

android {
    namespace = "com.rticpz.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.rticpz.app"
        minSdk = 23
        targetSdk = 35
        versionCode = 9
        versionName = "0.9.0"
    }

    buildTypes {
        getByName("debug") {
            applicationIdSuffix = ".test"
            versionNameSuffix = "-test"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}
