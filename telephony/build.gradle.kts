/*
 * SPDX-FileCopyrightText: Saalim Quadri <danascape@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */

plugins {
    alias(libs.plugins.pvot.android.library)
    alias(libs.plugins.ksp)
    alias(libs.plugins.protobuf)
}

android {
    namespace = "org.prauga.phone.telephony"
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

    // Ship the .proto files so modules above can import them.
    sourceSets { getByName("main") { resources.directories.add("src/main/proto") } }
}

protobuf {
    protoc { artifact = libs.protoc.get().toString() }
    generateProtoTasks { all().configureEach { builtins { create("java") { option("lite") } } } }
}

dependencies {

    testImplementation(libs.truth)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    implementation(project(":common"))

    implementation(libs.androidx.annotation)
    implementation(libs.androidx.preference)
    implementation(libs.dagger)
    implementation(libs.guava)
    implementation(libs.javax.inject)
    implementation(libs.jsr305)
    implementation(libs.libphonenumber)
    implementation(libs.libphonenumber.geocoder)
    implementation(libs.protobuf.javalite)
    compileOnly(libs.auto.value.annotations)

    annotationProcessor(libs.auto.value)
    // Dagger generates through KSP, which reads the Kotlin and Java sources alike.
    ksp(libs.dagger.compiler)
}
