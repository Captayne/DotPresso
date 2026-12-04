// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins { kotlin("jvm"); application }
providers.environmentVariable("DOTPRESSO_BUILD_ROOT").orNull?.takeIf { it.isNotBlank() }?.let {
    layout.buildDirectory.set(file("$it/example-cli"))
}
kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }
java { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
dependencies { implementation("de.dotpresso:connect-transport:0.1.1") }
application { mainClass.set("de.dotpresso.connect.example.SendKt"); applicationName = "dotpresso-send" }
