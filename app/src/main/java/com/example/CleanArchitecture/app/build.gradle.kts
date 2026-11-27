plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.rianda.cleanarchitecture"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.rianda.cleanarchitecture"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
    implementation(libs.activity.ktx)
    implementation(libs.appcompat)
    implementation(libs.constraintlayout)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.espresso.core)
    androidTestImplementation(libs.ext.junit)
    dependencies {
        implementation(libs.activity.ktx)
        implementation(libs.appcompat)
        implementation(libs.constraintlayout)
        implementation(libs.material)

        // RecyclerView
        implementation("androidx.recyclerview:recyclerview:1.3.2")

        // Room Database Library
        val roomVersion = "2.6.1"
        implementation("androidx.room:room-runtime:$roomVersion")
        annotationProcessor("androidx.room:room-compiler:$roomVersion")

        // Architecture Components: ViewModel & LiveData
        val lifecycleVersion = "2.7.0"
        implementation("androidx.lifecycle:lifecycle-viewmodel:$lifecycleVersion")
        implementation("androidx.lifecycle:lifecycle-livedata:$lifecycleVersion")

        testImplementation(libs.junit)
        androidTestImplementation(libs.espresso.core)
        androidTestImplementation(libs.ext.junit)
    }
}