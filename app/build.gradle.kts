import com.android.build.api.variant.impl.VariantOutputImpl
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.kotlinCompose)
    alias(libs.plugins.kotlinxSerialization)
    alias(libs.plugins.kotlinParcelize)
    alias(libs.plugins.baselineProfile)
    alias(libs.plugins.dependencyGuard)

    // for release
}

val applicationName = "CodeReader"
val versionMajor = 0
val versionMinor = 5
val versionPatch = 5

android {
    namespace = "net.mm2d.codereader"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }
    defaultConfig {
        applicationId = "net.mm2d.codereader"
        minSdk = 26
        targetSdk = 37
        versionCode = versionMajor * 10000 + versionMinor * 100 + versionPatch
        versionName = "$versionMajor.$versionMinor.$versionPatch"
        base.archivesName.set("$applicationName-$versionName")
    }
    buildTypes {
        debug {
            isDebuggable = true
            applicationIdSuffix = ".debug"
            enableAndroidTestCoverage = true
        }
        release {
            isShrinkResources = true
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        isCoreLibraryDesugaringEnabled = true
    }
    buildFeatures {
        buildConfig = true
        viewBinding = true
        compose = true
    }
    lint {
        abortOnError = true
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

androidComponents {
    onVariants(selector().withBuildType("release")) { variant ->
        variant.outputs.forEach {
            (it as VariantOutputImpl).outputFileName.set("$applicationName-${it.versionName.get()}.apk")
        }
    }
    androidComponents {
        beforeVariants { variantBuilder ->
            (variantBuilder as? com.android.build.api.variant.HasUnitTestBuilder)?.enableUnitTest = true
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_11
    }
}

dependencies {
    coreLibraryDesugaring(libs.desugarJdkLibs)

    implementation(libs.kotlinxCoroutinesAndroid)
    implementation(libs.androidxCore)
    implementation(libs.androidxAppCompat)
    implementation(libs.androidxActivity)
    implementation(libs.androidxFragment)
    implementation(libs.androidxBrowser)
    implementation(libs.androidxPreference)
    implementation(libs.androidxConstraintLayout)
    implementation(libs.bundles.androidxCamera)
    implementation(libs.mlkitBarcodeScanning)
    implementation(libs.material)
    implementation(libs.playReview)
    implementation(libs.playAppUpdate)

    implementation(platform(libs.androidxComposeBom))
    implementation(libs.androidxComposeUi)
    implementation(libs.androidxComposeMaterial3)
    implementation(libs.androidxActivityCompose)
    implementation(libs.androidxLifecycleRuntimeCompose)
    implementation(libs.androidxLifecycleViewModelNavigation3)
    implementation(libs.androidxNavigation3Runtime)
    implementation(libs.androidxNavigation3Ui)
    implementation(libs.kotlinxSerializationCore)
    implementation(libs.androidxComposeUiToolingPreview)
    debugImplementation(libs.androidxComposeUiTooling)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidxTestCore)
    testImplementation(libs.androidxJunit)
    testImplementation(libs.androidxComposeUiTestJunit4)

    implementation(libs.profileInstaller)
    baselineProfile(projects.baselineProfile)

    // for release
}

dependencyGuard {
    configuration("releaseRuntimeClasspath")
}
