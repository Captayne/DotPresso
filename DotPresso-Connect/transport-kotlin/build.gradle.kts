// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    kotlin("jvm")
    `maven-publish`
}

group = "de.dotpresso"
version = "0.2.0"

providers.environmentVariable("DOTPRESSO_BUILD_ROOT").orNull?.takeIf { it.isNotBlank() }?.let {
    layout.buildDirectory.set(file("$it/transport-kotlin"))
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
    withSourcesJar()
}
kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_17) } }

dependencies {
    implementation("org.bouncycastle:bcprov-jdk18on:1.87")
    testImplementation("junit:junit:4.13.2")
}

publishing {
    publications {
        create<MavenPublication>("transport") {
            from(components["java"])
            pom {
                name.set("DotPresso Connect Transport")
                description.set("Reusable TLS IRC transport and DP1 encoding for DotPresso connectors")
                licenses {
                    license {
                        name.set("Apache License, Version 2.0")
                        url.set("https://www.apache.org/licenses/LICENSE-2.0")
                        distribution.set("repo")
                    }
                }
            }
        }
    }
    repositories { maven { name = "project"; url = layout.buildDirectory.dir("maven").get().asFile.toURI() } }
}
