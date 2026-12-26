plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.patel.volumecontrol"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.patel.volumecontrol"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}
