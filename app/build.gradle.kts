plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    id("kotlin-kapt")
    jacoco // coverage reporting for data/ layer (no runtime dependency)
}

android {
    namespace = "org.geeksforgeeks.grocery"
    compileSdk = 35

    defaultConfig {
        applicationId = "org.geeksforgeeks.grocery"
        minSdk = 24
        targetSdk = 35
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
    buildFeatures {
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    testOptions {
        // Room schema JSON is used by MigrationTestHelper (androidTest) to verify migrations
        unitTests.isReturnDefaultValues = true
    }
    sourceSets {
        // Exposes exported Room schemas to instrumented migration tests
        getByName("androidTest").assets.srcDir("$projectDir/schemas")
    }
}

// Room: export schema JSON for migration verification (constitution principle 3)
kapt {
    arguments {
        arg("room.schemaLocation", "$projectDir/schemas")
    }
}

// JaCoCo coverage scoped to the data layer (spec SC: >= 80% data/ coverage)
jacoco {
    toolVersion = "0.8.11"
}

tasks.register<JacocoReport>("jacocoDataLayerReport") {
    dependsOn("testDebugUnitTest")
    reports {
        xml.required.set(true)
        html.required.set(true)
    }
    val dataPkg = "org/geeksforgeeks/grocery/data/**"
    classDirectories.setFrom(
        fileTree("$buildDir/tmp/kotlin-classes/debug") { include(dataPkg) }
    )
    sourceDirectories.setFrom("$projectDir/src/main/java")
    executionData.setFrom(
        fileTree(buildDir) { include("jacoco/testDebugUnitTest.exec") }
    )
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // Room and Architectural Components
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.legacy:legacy-support-v4:1.0.0")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0") // ViewModelProvider/LiveData (single declaration)
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.4") // viewModelScope (single, newest version)
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Lifecycle compiler (annotation processing for legacy lifecycle observers)
    kapt("androidx.lifecycle:lifecycle-compiler:2.2.0")

    // image loading
    implementation ("com.github.bumptech.glide:glide:4.16.0")

    // Test-only dependencies (no effect on release APK)
    // Room in-memory/migration testing: MigrationTestHelper
    androidTestImplementation("androidx.room:room-testing:2.6.1")
    // runTest/TestDispatcher for suspend repository/ViewModel tests
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    // InstantTaskExecutorRule for LiveData tests
    testImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation("androidx.arch.core:core-testing:2.2.0")
    androidTestImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
}
