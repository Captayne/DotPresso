// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

plugins { id("com.android.application") }

providers.environmentVariable("DOTPRESSO_BUILD_ROOT").orNull?.takeIf { it.isNotBlank() }?.let {
    layout.buildDirectory.set(file("$it/android-app"))
}

android {
    namespace = "de.dotpresso.connect"
    compileSdk = 35
    defaultConfig {
        applicationId = "de.dotpresso.connect"
        minSdk = 26
        targetSdk = 35
        versionCode = 6
        versionName = "0.3.1"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation("de.dotpresso:connect-transport:0.1.1")
    implementation("androidx.core:core:1.15.0")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    testImplementation("junit:junit:4.13.2")
}
