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
        versionCode = 30
        versionName = "30"
    }

    // توقيع ثابت: كل نسخة تُبنى بنفس المفتاح فيعمل التحديث فوق النسخة المثبّتة بدون حذفها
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
