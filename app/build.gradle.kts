import java.net.URI

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val wloBackendUrl = providers.gradleProperty("wloBackendUrl").orElse("").get().trimEnd('/')
if (wloBackendUrl.isNotEmpty()) {
    val backend = URI.create(wloBackendUrl)
    require(backend.scheme == "https" && backend.host != null && backend.userInfo == null &&
        backend.rawQuery == null && backend.rawFragment == null &&
        wloBackendUrl.matches(Regex("https://[A-Za-z0-9.:/-]+"))) {
        "wloBackendUrl must be a public HTTPS base URL without credentials, query or fragment"
    }
}

android {
    namespace = "com.mobilelegend.wlo"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.mobilelegend.wlo"
        minSdk = 26
        targetSdk = 34
        versionCode = 2
        versionName = "1.1.0"
        buildConfigField("String", "WLO_BACKEND_URL", "\"$wloBackendUrl\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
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
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests.all {
            it.systemProperty("wlo.projectRoot", rootProject.projectDir.absolutePath)
            // Resource-policy tests read source XML even when Android resources are not loaded.
            it.inputs.files(
                file("src/main/AndroidManifest.xml"),
                file("src/main/res/xml/backup_rules.xml"),
                file("src/main/res/xml/data_extraction_rules.xml")
            )
            it.jvmArgs("-Dfile.encoding=UTF-8", "-Dsun.jnu.encoding=UTF-8")
        }
    }
    sourceSets.getByName("test").java.srcDir(rootProject.file("tests/src/test/kotlin"))
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.02.01")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    // Pin modern Fragment so Play Services does not pull legacy fragment 1.0.0 (ActivityResult Lint)
    implementation("androidx.fragment:fragment-ktx:1.6.2")

    // Jetpack Compose UI
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // OpenStreetMap (OSMdroid) cho Bản đồ Wi-Fi thực tế
    implementation("org.osmdroid:osmdroid-android:6.1.18")

    // ADDED: Google Play Services Fused Location cho định vị thật chính xác trong nhà & ngoài trời
    implementation("com.google.android.gms:play-services-location:21.2.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.0")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
    testImplementation("org.json:json:20231013")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
