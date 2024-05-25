import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.jetbrainsCompose)
  alias(libs.plugins.mokoResources)
  alias(libs.plugins.kotlinSerialization)
}

kotlin {
  @OptIn(ExperimentalKotlinGradlePluginApi::class)
  compilerOptions {
    // expect/actual **classes** is not encouraged
    freeCompilerArgs.add("-Xexpect-actual-classes")
  }
  androidTarget {
    compilations.all {
      kotlinOptions {
        jvmTarget = "1.8"
      }
    }
  }

  jvm("desktop")

  sourceSets {
    getByName("desktopMain").dependsOn(commonMain.get())
    getByName("androidMain").dependsOn(commonMain.get())

    commonMain.dependencies {
      implementation(compose.runtime)
      implementation(compose.foundation)
//      implementation(compose.material)
      implementation(compose.ui)
      implementation(compose.components.resources)
      implementation(compose.material3)
      implementation(projects.shared)
      implementation(libs.ktor.server.core)
      implementation(libs.ktor.server.cio)
      implementation(libs.composeIcons.fontAwesome)
      implementation(libs.composeIcons.tablerIcons)
      implementation(libs.kotlinx.datetime)
      implementation(libs.sqldelight.coroutines)
      implementation(libs.uuid)
      implementation(libs.ulid)
      implementation(libs.moko.resources)
      implementation(libs.moko.resources.compose)
      implementation(libs.androidx.datastore)
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.kotlinx.serialization.json)
      implementation(libs.openlocationcode)
      implementation(libs.humanReadble)
      implementation(libs.qrose)

      implementation(libs.kodein)
    }

    commonTest.dependencies {
      implementation(kotlin("test"))
      implementation(libs.ktor.server.test.host)
      implementation(libs.moko.resources.test)
    }

    androidMain.dependencies {
      implementation(libs.compose.ui.tooling.preview)
      implementation(libs.androidx.activity.compose)
      implementation(libs.kodein.android.core)
//      implementation(libs.kodein.android.support)
      implementation(libs.kodein.androidx)
//      implementation(libs.kodein.androidx.viewmodel)
    }

    val desktopMain by getting
    desktopMain.dependencies {
      implementation(compose.desktop.currentOs)
      implementation(libs.logback)
    }
  }
}

android {
  val suffix: String by rootProject.extra

  namespace = "com.wanontech.dimo"
  compileSdk = libs.versions.android.compileSdk.get().toInt()

  sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
  sourceSets["main"].res.srcDirs("src/androidMain/res")
  sourceSets["main"].resources.srcDirs("src/commonMain/resources")

  defaultConfig {
    applicationId = "com.wanontech.dimo"
    minSdk = libs.versions.android.minSdk.get().toInt()
    targetSdk = libs.versions.android.targetSdk.get().toInt()
    versionCode = 1
    versionName = suffix
    ndk {
      abiFilters.retainAll(setOf("arm64-v8a"))
    }
    packaging {
      jniLibs {
        useLegacyPackaging = true
        pickFirsts +=
          setOf(
            "lib/arm64-v8a/libc++_shared.so",
            "lib/armeabi-v7a/libc++_shared.so",
          )
        keepDebugSymbols +=
          setOf(
            "*/*/libconstants.so",
            "*/*/libdji_innertools.so",
            "*/*/libdjibase.so",
            "*/*/libDJICSDKCommon.so",
            "*/*/libDJIFlySafeCore-CSDK.so",
            "*/*/libdjifs_jni-CSDK.so",
            "*/*/libDJIRegister.so",
            "*/*/libdjisdk_jni.so",
            "*/*/libDJIUpgradeCore.so",
            "*/*/libDJIUpgradeJNI.so",
            "*/*/libDJIWaypointV2Core-CSDK.so",
            "*/*/libdjiwpv2-CSDK.so",
            "*/*/libFlightRecordEngine.so",
            "*/*/libvideo-framing.so",
            "*/*/libwaes.so",
            "*/*/libagora-rtsa-sdk.so",
            "*/*/libc++.so",
            "*/*/libc++_shared.so",
            "*/*/libmrtc_28181.so",
            "*/*/libmrtc_agora.so",
            "*/*/libmrtc_core.so",
            "*/*/libmrtc_core_jni.so",
            "*/*/libmrtc_data.so",
            "*/*/libmrtc_log.so",
            "*/*/libmrtc_onvif.so",
            "*/*/libmrtc_rtmp.so",
            "*/*/libmrtc_rtsp.so",
          )
      }
    }
  }
  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
  buildTypes {
    getByName("release") {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8

    isCoreLibraryDesugaringEnabled = true
  }
  applicationVariants.all {
    outputs.all {
      val fileName = "${rootProject.name}-$versionName.${buildType.name}.apk"
      (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl).outputFileName =
        fileName
    }
  }

  dependencies {
    debugImplementation(libs.compose.ui.tooling)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(libs.dji.sdk)
    compileOnly(libs.dji.sdk.provided)
    runtimeOnly(libs.dji.sdk.network)

    implementation(libs.amap)
    implementation(libs.jts.core)

    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.lifecycle.process)
  }
  signingConfigs {
    getByName("debug") {
      storeFile = file("dimo.keystore")
      storePassword = "\$wanon^tech\$"
      keyAlias = "debug"
      keyPassword = "\$wanon^tech\$"
    }
  }
}

compose.desktop {
  val verPackage: String by rootProject.extra

  application {
    mainClass = "MainKt"

    nativeDistributions {
      targetFormats(
        TargetFormat.Dmg,
        TargetFormat.Msi,
        TargetFormat.Deb,
      )
      packageName = "com.wanontech.dimo"
      packageVersion = verPackage
    }
  }
}

multiplatformResources {
  multiplatformResourcesPackage = "com.wanontech.dimo" // required
  multiplatformResourcesClassName = "MR" // optional, default MR
  multiplatformResourcesVisibility =
    dev.icerock.gradle.MRVisibility.Internal // optional, default Public
  multiplatformResourcesSourceSet = "commonMain" // optional, default "commonMain"
  iosBaseLocalizationRegion = "en" // optional, default "en"
}
