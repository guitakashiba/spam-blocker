import com.android.build.api.artifact.SingleArtifact
import java.util.Properties

plugins {
    // AGP 9 compiles Kotlin by itself, so there is no kotlin-android plugin here.
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
    alias(libs.plugins.room)
}

fun loadProperties(file: File) = Properties().apply {
    if (file.exists()) file.inputStream().use(::load)
}

/** The signing key and its password stay outside Git. Without them, the release APK is built unsigned. */
val signingProperties: Properties? = loadProperties(rootProject.file("local.properties"))
    .getProperty("signing.properties")
    ?.let { loadProperties(file(it)) }

android {
    namespace = "com.spamblocker.app"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "com.spamblocker.app"
        minSdk = 29
        targetSdk = 37
        versionCode = 1
        versionName = "1.0.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        signingProperties?.let { properties ->
            create("release") {
                storeFile = file(properties.getProperty("storeFile"))
                storePassword = properties.getProperty("password")
                keyAlias = properties.getProperty("keyAlias")
                keyPassword = properties.getProperty("password")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.all { it.useJUnitPlatform() }
    }
}

room {
    schemaDirectory("$projectDir/schemas")
}

/** Fails when the final manifest, including the libraries, requests a permission the app must not have. */
abstract class CheckForbiddenPermissionsTask : DefaultTask() {
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    abstract val mergedManifest: RegularFileProperty

    @get:Input
    abstract val forbiddenPermissions: ListProperty<String>

    @TaskAction
    fun check() {
        val manifest = mergedManifest.get().asFile.readText()
        val found = forbiddenPermissions.get().filter { "\"$it\"" in manifest }
        if (found.isNotEmpty()) {
            throw GradleException("Forbidden permissions in the merged manifest: $found. See docs/ARCHITECTURE.md.")
        }
    }
}

androidComponents {
    onVariants { variant ->
        val variantName = variant.name.replaceFirstChar(Char::uppercase)
        val checkPermissions = tasks.register<CheckForbiddenPermissionsTask>("check${variantName}ForbiddenPermissions") {
            group = "verification"
            mergedManifest = variant.artifacts.get(SingleArtifact.MERGED_MANIFEST)
            forbiddenPermissions = listOf("android.permission.READ_CONTACTS", "android.permission.INTERNET")
        }
        tasks.named("check") { dependsOn(checkPermissions) }
    }
}

dependencies {
    implementation(project(":domain"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.hilt.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)

    testImplementation(testFixtures(project(":domain")))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testImplementation(libs.kotlinx.coroutines.test)
    testRuntimeOnly(libs.junit.platform.launcher)

    // Tests that run on a device use JUnit 4, which is what AndroidX Test supports.
    androidTestImplementation(libs.androidx.test.junit)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.kotlinx.coroutines.test)
}
