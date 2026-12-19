import java.util.Properties
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.devtools.ksp")
    id("kotlin-parcelize")
}

// Top-level (di luar receiver android DSL); import eksplisit karena
// identifier `java` di Kotlin DSL ambigu dengan ekstensi java milik Project
val ksProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) load(f.inputStream())
}
val buildEnv = System.getenv()

android {
    namespace = "com.mas.tikdown"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.naufalirfan.tikdown"
        minSdk = 26
        targetSdk = 36
        versionCode = 14
        versionName = "1.0.13"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        manifestPlaceholders["admobAppId"] = "ca-app-pub-3711769019430264~4299902617"
    }
    signingConfigs {
        create("release") {
            // isi di keystore.properties atau env â jangan commit ke git
            val p = (ksProps.getProperty("storeFile") ?: buildEnv["TIKDOWN_STORE_FILE"])?.takeIf { it.isNotBlank() }
            storeFile = p?.let { file(it) }
            storePassword = ksProps.getProperty("storePassword") ?: buildEnv["TIKDOWN_STORE_PASSWORD"] ?: ""
            keyAlias = ksProps.getProperty("keyAlias") ?: buildEnv["TIKDOWN_KEY_ALIAS"] ?: ""
            keyPassword = ksProps.getProperty("keyPassword") ?: buildEnv["TIKDOWN_KEY_PASSWORD"] ?: ""
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
        freeCompilerArgs += listOf("-Xskip-metadata-version-check")
    }
    buildFeatures { compose = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.8" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
    testOptions { unitTests { isIncludeAndroidResources = true } }
}
dependencies {
    val composeBom = "2024.02.00"
    implementation(platform("androidx.compose:compose-bom:$composeBom"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    // Retrofit
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")
    // Coil
    implementation("io.coil-kt:coil-compose:2.6.0")
    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    // AdMob + UMP
    implementation("com.google.android.gms:play-services-ads:23.0.0")
    implementation("com.google.android.ump:user-messaging-platform:3.0.0")
    // Play Billing (Premium: lifetime 60k + sub 5k/bln)
    implementation("com.android.billingclient:billing:8.0.0")
    // Core (force androidx.fragment >= 1.8.5 to resolve Play Console deprecated SDK warning)
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.fragment:fragment-ktx:1.8.5")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    debugImplementation("androidx.compose.ui:ui-tooling")
    // Startup smoke test (Robolectric) â verifikasi sebelum build
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.11.1")
    testImplementation("androidx.test:core:1.5.0")
}
