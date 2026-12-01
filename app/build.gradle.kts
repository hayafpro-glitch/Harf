plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.harf.keyboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.harf.keyboard"
        minSdk = 24
        targetSdk = 34
        // Higher than v32 so Android accepts this as an in-place update.
        versionCode = 34
        versionName = "Hayaf.v21"
    }

    // Keep the original signing identity so this build can update the installed app.
    signingConfigs {
        create("hayaf") {
            storeFile = file("hayaf.jks")
            storePassword = "hayaf2026"
            keyAlias = "hayaf"
            keyPassword = "hayaf2026"
        }
    }

    buildTypes {
        debug { signingConfig = signingConfigs.getByName("hayaf") }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("hayaf")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
