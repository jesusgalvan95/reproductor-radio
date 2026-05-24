plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.funktastycrew.radio"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.funktastycrew.radio"
        minSdk = 28
        targetSdk = 36
        versionCode = 3
        versionName = "1.0.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)

    // MediaSession para notificación y pantalla bloqueada
    implementation("androidx.media:media:1.7.0")

    // ExoPlayer
    implementation(libs.media3.exoplayer)


    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}

