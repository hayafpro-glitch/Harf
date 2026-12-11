plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

// The signing key is never stored in the repository. Release builds require it;
// debug builds fall back to the default debug key when it is absent.
val hayafKeystore = file("hayaf.jks")

android {
    namespace = "com.harf.keyboard"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.harf.keyboard"
        minSdk = 24
        targetSdk = 34
        // Must stay higher than every previously installed build (last: 127) so Android accepts it as an update.
        versionCode = 128
        versionName = "1.0.54"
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
            isMinifyEnabled = true
            isDebuggable = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (hayafKeystore.exists()) signingConfig = signingConfigs.getByName("hayaf")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    // Google Identity (Authorization API) for the optional Google Drive backup. Nothing else uses it.
    implementation("com.google.android.gms:play-services-auth:21.2.0")
}

// A release build must never be produced with the wrong (debug) key: it could not update the installed app.
gradle.taskGraph.whenReady {
    if (allTasks.any { it.name.contains("Release") && it.project == project } && !hayafKeystore.exists()) {
        throw GradleException("Missing app/hayaf.jks: release builds must be signed with the release key.")
    }
}
