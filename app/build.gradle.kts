import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("org.jetbrains.kotlin.kapt")
}

// Load keystore properties
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) load(keystorePropertiesFile.inputStream())
}

android {
    namespace = "com.farm_tech.farmhub"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.farm_tech.farmhub"
        minSdk = 25
        targetSdk = 36
        // Each Play upload must use a strictly higher version code.
        versionCode = 14
        versionName = "1.0.13"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }

    buildTypes {
        debug {
            // Debug APKs are also installed on physical devices, so they must use
            // the public HTTPS API rather than the emulator-only host alias.
            buildConfigField("String", "API_BASE_URL", "\"https://api.farmers-hub.co.ke/\"")
        }
        release {
            signingConfig = signingConfigs.getByName("release")
            // Enable R8 name obfuscation for Play's DEX optimization requirement.
            // The project rules preserve reflection-based API and JSON contracts.
            isMinifyEnabled = true
            // Leave resource shrinking disabled for this release so the change is
            // limited to DEX optimization and can be verified independently.
            isShrinkResources = false
            isDebuggable = false
            buildConfigField("String", "API_BASE_URL", "\"https://api.farmers-hub.co.ke/\"")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
        // Isolated rollout tests only. Never replaces the production package,
        // and never changes debug/release endpoint or certificate trust.
        if (providers.gradleProperty("rolloutStaging").orNull == "true") {
            create("staging") {
                initWith(getByName("release"))
                applicationIdSuffix = ".staging"
                versionNameSuffix = "-staging"
                matchingFallbacks += listOf("release")
                // USB-connected phones reach the same isolated HTTPS API using
                // adb reverse and -PstagingApiUrl=https://127.0.0.1:18443/.
                val stagingApiUrl = providers.gradleProperty("stagingApiUrl")
                    .orElse("https://10.0.2.2:18443/").get()
                require(stagingApiUrl in setOf("https://10.0.2.2:18443/", "https://127.0.0.1:18443/"))
                isMinifyEnabled = providers.gradleProperty("stagingMinify").orNull != "false"
                buildConfigField("String", "API_BASE_URL", "\"$stagingApiUrl\"")
            }
        }
    }
    if (providers.gradleProperty("rolloutStaging").orNull == "true") {
        sourceSets.getByName("staging").res.srcDir(rootProject.file("artifacts/rollout/staging-res"))
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}
dependencies {
    // Core Android libraries
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.9.0")
    implementation("androidx.datastore:datastore-preferences:1.0.0")

    // Room – persistent local storage for messaging cache
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Encrypted SharedPreferences for secure token storage
    implementation("androidx.security:security-crypto:1.0.0")


    // Jetpack Compose libraries
    implementation(platform(libs.androidx.compose.bom)) // BOM for Compose
    implementation(libs.androidx.ui) // Compose UI
    implementation(libs.androidx.ui.graphics) // Compose Graphics
    implementation(libs.androidx.ui.tooling.preview) // Preview support
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.runtime.android)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.coil.kt.coil.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.2")
    implementation("androidx.paging:paging-runtime:3.3.2")
    implementation("androidx.paging:paging-compose:3.3.2")
    implementation(libs.androidx.compose.material)
    implementation(libs.media3.exoplayer)
    implementation(libs.media3.ui)
    implementation("androidx.media3:media3-exoplayer-hls:1.3.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.3.1")
    // media3-datasource provides SimpleCache + CacheDataSource for video disk caching
    implementation("androidx.media3:media3-datasource:1.3.1")

    // Location and Play Services
    implementation("com.google.android.gms:play-services-location:21.0.1")
    // Pin the Fragment runtime above the outdated transitive 1.0.0 pulled by Play Services.
    implementation("androidx.fragment:fragment:1.8.9")
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.2")

    testImplementation(libs.junit) // Unit testing
    testImplementation("org.mockito:mockito-core:4.11.0")
    testImplementation("org.mockito.kotlin:mockito-kotlin:5.2.1")
    
    androidTestImplementation(libs.androidx.junit) // AndroidJUnit for UI tests
    androidTestImplementation(libs.androidx.espresso.core) // Espresso for UI testing
    androidTestImplementation(platform(libs.androidx.compose.bom)) // BOM for Compose tests
    androidTestImplementation(libs.androidx.ui.test.junit4) // Compose UI testing

    // Debugging libraries
    debugImplementation(libs.androidx.ui.tooling) // Tooling support for debugging
    debugImplementation(libs.androidx.ui.test.manifest) // Manifest for UI testing






}
