    plugins {
        alias(libs.plugins.android.application)
        alias(libs.plugins.kotlin.android)
        alias(libs.plugins.kotlin.compose)
        id("kotlin-kapt")
        id("dagger.hilt.android.plugin")
    }

    android {
        namespace = "com.example.jesusquoteapp1"
        compileSdk = 36

        defaultConfig {
            applicationId = "com.example.jesusquoteapp1"
            minSdk = 26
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
            sourceCompatibility = JavaVersion.VERSION_1_8
            targetCompatibility = JavaVersion.VERSION_1_8
        }
        kotlinOptions {
            jvmTarget = "1.8"
            kotlinOptions {
                freeCompilerArgs += "-opt-in=androidx.compose.foundation.ExperimentalFoundationApi"
            }
        }
        buildFeatures {
            compose = true
        }
        composeOptions {
            kotlinCompilerExtensionVersion = "1.5.11"
        }
    }

    dependencies {
        // Core Android
        implementation(libs.androidx.core.ktx)
        implementation(libs.androidx.lifecycle.runtime.ktx)
        implementation(libs.androidx.activity.compose)

        // Compose BOM
        implementation(platform(libs.androidx.compose.bom))
        implementation(libs.androidx.ui)
        implementation(libs.androidx.ui.graphics)
        implementation(libs.androidx.ui.tooling.preview)
        implementation(libs.androidx.material3)
        implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

        // Additional Compose libraries
        implementation("androidx.compose.material:material-icons-extended:1.6.8")
        implementation("androidx.compose.animation:animation:1.6.8")
        implementation("androidx.compose.foundation:foundation:1.6.8")

        // Coroutines
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
        implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    // Hilt
        implementation("com.google.dagger:hilt-android:2.51")
        kapt("com.google.dagger:hilt-android-compiler:2.51")
        implementation("androidx.hilt:hilt-navigation-compose:1.2.0")

    // Pager (for swipe between chapters)
        implementation("androidx.compose.foundation:foundation:1.6.0")
        // ViewModel
        implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
        implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
        implementation("androidx.navigation:navigation-compose:2.7.7")

        // DataStore (instead of SharedPreferences)
        implementation("androidx.datastore:datastore-preferences:1.0.0")

        // For JSON parsing
        implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.0")

        // Testing
        testImplementation(libs.junit)
        androidTestImplementation(libs.androidx.junit)
        androidTestImplementation(libs.androidx.espresso.core)
        androidTestImplementation(platform(libs.androidx.compose.bom))
        androidTestImplementation(libs.androidx.ui.test.junit4)
        debugImplementation(libs.androidx.ui.tooling)
        debugImplementation(libs.androidx.ui.test.manifest)
    }