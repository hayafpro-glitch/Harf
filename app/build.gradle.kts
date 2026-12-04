plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The signing key is never stored in the repository. If app/hayaf.jks is absent
// (for example on a fresh checkout) the build falls back to the default debug key.
val hayafKeystore = file("hayaf.jks")

android {
    namespace = "com.harf.keyboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.harf.keyboard"
        minSdk = 24
        targetSdk = 34
        // Must stay higher than every previously installed build (last: 67) so Android accepts it as an update.
        versionCode = 68
        versionName = "1.0.0"
    }

    // Keep the original signing identity so this build can update the installed app.
    signingConfigs {
        if (hayafKeystore.exists()) {
            create("hayaf") {
                storeFile = hayafKeystore
                storePassword = System.getenv("HAYAF_STORE_PASSWORD") ?: ""
                keyAlias = "hayaf"
                keyPassword = System.getenv("HAYAF_KEY_PASSWORD") ?: ""
            }
        }
    }

    buildTypes {
        debug { if (hayafKeystore.exists()) signingConfig = signingConfigs.getByName("hayaf") }
        release {
            isMinifyEnabled = false
            if (hayafKeystore.exists()) signingConfig = signingConfigs.getByName("hayaf")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}
