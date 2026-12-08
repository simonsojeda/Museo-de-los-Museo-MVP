import java.net.URI
import org.gradle.testing.jacoco.tasks.JacocoCoverageVerification
import org.gradle.testing.jacoco.tasks.JacocoReport

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.kapt")
    jacoco
}
val releaseGateway = providers.gradleProperty("MUSEO_GATEWAY_URL")
    .orElse("https://gateway.example.org/").get()
val gatewayUri = URI(releaseGateway)
require(gatewayUri.scheme == "https" && gatewayUri.host != null && gatewayUri.rawUserInfo == null &&
    gatewayUri.rawFragment == null && gatewayUri.rawQuery == null && releaseGateway.endsWith("/") &&
    releaseGateway.all { it.code in 33..126 } && '"' !in releaseGateway && '\\' !in releaseGateway) {
    "MUSEO_GATEWAY_URL debe ser una URL HTTPS válida terminada en /"
}

val signingValues = listOf("MUSEO_KEYSTORE_FILE", "MUSEO_KEYSTORE_PASSWORD", "MUSEO_KEY_ALIAS", "MUSEO_KEY_PASSWORD")
    .associateWith { providers.environmentVariable(it).orNull?.takeIf(String::isNotBlank) }
val hasSigning = signingValues.values.all { it != null }
require(hasSigning || signingValues.values.all { it == null }) {
    "Define las cuatro variables MUSEO_KEYSTORE_FILE, MUSEO_KEYSTORE_PASSWORD, MUSEO_KEY_ALIAS y MUSEO_KEY_PASSWORD."
}

android {
    namespace = "cl.duoc.museodelosmuseos"
    compileSdk = 35
    defaultConfig {
        applicationId = "cl.duoc.museodelosmuseos"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0-demo"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    if (hasSigning) {
        signingConfigs.create("entrega") {
            storeFile = rootProject.file(signingValues.getValue("MUSEO_KEYSTORE_FILE")!!)
            storePassword = signingValues.getValue("MUSEO_KEYSTORE_PASSWORD")
            keyAlias = signingValues.getValue("MUSEO_KEY_ALIAS")
            keyPassword = signingValues.getValue("MUSEO_KEY_PASSWORD")
        }
    }
    buildTypes {
        debug {
            buildConfigField("String", "BACKEND_URL", "\"http://10.0.2.2:8080/\"")
        }
        release {
            isMinifyEnabled = false
            if (hasSigning) signingConfig = signingConfigs.getByName("entrega")
            buildConfigField("String", "BACKEND_URL", "\"$releaseGateway\"")
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        create("localDemo") {
            initWith(getByName("release"))
            matchingFallbacks += listOf("release")
            buildConfigField("String", "BACKEND_URL", "\"http://10.0.2.2:8080/\"")
        }
    }
    buildFeatures { compose = true; buildConfig = true }
    composeOptions { kotlinCompilerExtensionVersion = "1.5.14" }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    packaging { resources { excludes += "/META-INF/{AL2.0,LGPL2.1}" } }
}
kapt { correctErrorTypes = true }
dependencies {
    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.activity:activity-compose:1.9.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.4")
    implementation(platform("androidx.compose:compose-bom:2024.06.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.navigation:navigation-compose:2.7.7")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")
    implementation("org.osmdroid:osmdroid-android:6.1.20")
    implementation("com.journeyapps:zxing-android-embedded:4.3.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation(platform("androidx.compose:compose-bom:2024.06.00"))
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

jacoco { toolVersion = "0.8.13" }

// Lógica Kotlin y conversiones DTO en data/domain. Room generado y Android Keystore
// dependen del dispositivo. El algoritmo AES/GCM y el control de sesión sí se miden.
val logicalClasses = fileTree(layout.buildDirectory.dir("tmp/kotlin-classes/debug")) {
    include("**/cl/duoc/museodelosmuseos/data/**", "**/cl/duoc/museodelosmuseos/domain/**")
    exclude("**/RoomCatalogStore*", "**/SessionStore*", "**/MuseoDatabase*", "**/MuseoDao*")
}
val logicalExecution = layout.buildDirectory.file("jacoco/testDebugUnitTest.exec")
val logicalSources = files("src/main/java")

tasks.register<JacocoReport>("reporteCoberturaLogica") {
    group = "verification"
    description = "Genera el reporte JaCoCo de la lógica Android."
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(logicalClasses)
    sourceDirectories.setFrom(logicalSources)
    executionData.setFrom(logicalExecution)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("verificarCoberturaLogica") {
    group = "verification"
    description = "Comprueba el mínimo de 80% de líneas de lógica Android."
    dependsOn("reporteCoberturaLogica")
    classDirectories.setFrom(logicalClasses)
    sourceDirectories.setFrom(logicalSources)
    executionData.setFrom(logicalExecution)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}
