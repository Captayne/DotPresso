// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

plugins { id("com.android.application") }
val isolatedRelayTest = providers.gradleProperty("connectTestApp").orNull == "true"

providers.environmentVariable("DOTPRESSO_BUILD_ROOT").orNull?.takeIf { it.isNotBlank() }?.let {
    layout.buildDirectory.set(file("$it/android-app"))
}

android {
    namespace = "de.dotpresso.connect"
    compileSdk = 35
    defaultConfig {
        applicationId = if (isolatedRelayTest) "de.dotpresso.connect.testlab" else "de.dotpresso.connect"
        minSdk = 26
        targetSdk = 35
        versionCode = 10
        versionName = "0.6.1"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
dependencies {
    implementation("de.dotpresso:connect-transport:0.2.0")
    implementation("androidx.core:core:1.15.0")
    implementation("com.google.android.gms:play-services-code-scanner:16.1.0")
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test:runner:1.6.2")
    androidTestImplementation("org.bouncycastle:bcprov-jdk18on:1.87")
}
