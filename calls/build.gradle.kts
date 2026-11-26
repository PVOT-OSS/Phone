/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
    alias(libs.plugins.pvot.android.library)
    alias(libs.plugins.pvot.android.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "org.prauga.phone.calls"
    // Resources keep the names the app always gave them.
    resourcePrefix = null

    testOptions {
        unitTests {
            // Robolectric loads resources and the merged manifest.
            isIncludeAndroidResources = true
            all {
                // Robolectric's SDK 36 shared-memory shim reaches into this JDK package.
                it.jvmArgs("--add-opens=java.base/jdk.internal.access=ALL-UNNAMED")
            }
        }
    }

}

dependencies {
    implementation(libs.pvot.design.system)

    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    implementation(project(":common"))
    implementation(project(":telephony"))
    implementation(project(":ui"))
    implementation(project(":contacts"))
    implementation(project(":data"))
    implementation(project(":voicemail"))

    implementation(libs.androidx.annotation)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.preference)
    implementation(libs.dagger)
    implementation(libs.guava)
    implementation(libs.protobuf.javalite)
    implementation(libs.javax.inject)
    implementation(libs.jsr305)
    compileOnly(libs.auto.value.annotations)

    annotationProcessor(libs.auto.value)
    // Dagger generates through KSP, which reads the Kotlin and Java sources alike.
    ksp(libs.dagger.compiler)
}
