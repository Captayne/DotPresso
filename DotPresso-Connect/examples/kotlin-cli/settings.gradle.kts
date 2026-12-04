// Copyright (c) 2026 Dr.-Ing. Andreas Keibel
// SPDX-License-Identifier: Apache-2.0

pluginManagement {
    repositories { gradlePluginPortal(); mavenCentral() }
    plugins { kotlin("jvm") version "2.2.10" }
}
dependencyResolutionManagement { repositories { mavenCentral() } }
rootProject.name = "dotpresso-send"
includeBuild("../../transport-kotlin") { name = "connect-transport" }
