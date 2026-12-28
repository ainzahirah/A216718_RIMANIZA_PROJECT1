
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "com.example.a216718_rimaniza_lab1"

    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.a216718_rimaniza_lab1"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures {
        compose = true
    }
}

dependencies {

    // BASIC ANDROID DEPENDENCIES
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // JETPACK COMPOSE BOM
    implementation(platform(libs.androidx.compose.bom))

    // JETPACK COMPOSE UI
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)

    // MATERIAL 3
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)

    // LAB 3: GOOGLE FONTS (QUICKSAND AND NUNITO)
    implementation("androidx.compose.ui:ui-text-google-fonts")

    // LAB 4: NAVIGATION
    implementation("androidx.navigation:navigation-compose:2.9.5")

    // LAB 4: VIEWMODEL
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")

    // TESTING
    testImplementation(libs.junit)

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)

    // DEBUGGING
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
