plugins { id("com.android.application") }
android {
    namespace = "com.example.whackamole"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.example.whackamole"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "com.example.whackamole.GameplayChecks"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies { implementation("androidx.constraintlayout:constraintlayout:2.2.1") }
