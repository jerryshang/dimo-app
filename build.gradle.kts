import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.ExperimentalKotlinGradlePluginApi
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile

plugins {
  alias(libs.plugins.kotlinMultiplatform)
  alias(libs.plugins.androidApplication)
  alias(libs.plugins.jetbrainsCompose)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlinSerialization)
  alias(libs.plugins.sqldelight)
}

abstract class GenerateCommonConstantsTask : DefaultTask() {
  @TaskAction
  fun generate() {
    val suffix = project.rootProject.extra["suffix"] as String
    val outputDir =
      project.file("build/generated/source/constants/commonMain/kotlin/com/wanontech/dimo")
    outputDir.mkdirs()
    val outputFile = project.file("$outputDir/BuildConstants.kt")
    outputFile.writeText(
      """
      package com.wanontech.dimo

      fun buildInfo(): String {
          return "$suffix"
      }
      """.trimIndent(),
    )
  }
}

tasks.register<GenerateCommonConstantsTask>("generateCommonConstants")
tasks.withType<KotlinCompile>().configureEach {
  dependsOn("generateCommonConstants")
}

kotlin {
  jvmToolchain(
    libs.versions.jvm
      .get()
      .toInt(),
  )

  @OptIn(ExperimentalKotlinGradlePluginApi::class)
  compilerOptions {
    // expect/actual **classes** is not encouraged
    freeCompilerArgs.addAll("-Xexpect-actual-classes", "-opt-in=kotlin.uuid.ExperimentalUuidApi")
    apiVersion.set(org.jetbrains.kotlin.gradle.dsl.KotlinVersion.KOTLIN_2_2)
    progressiveMode = true
  }

  androidTarget()

  jvm("desktop")

  sourceSets {
    val commonMain by getting {
      kotlin.srcDir("build/generated/source/constants/commonMain/kotlin")
    }

    commonMain.dependencies {
//      implementation(project.dependencies.platform(libs.androidx.compose.bom))
      implementation(compose.runtime)
      implementation(compose.foundation)
      implementation(compose.ui)
      implementation(compose.components.resources)
      implementation(libs.navigation.compose)
//      implementation(compose.material3)
      implementation(projects.shared)
      implementation(projects.ui)
      implementation(libs.koin.compose)
      implementation(libs.ktor.server.core)
      implementation(libs.ktor.server.cio)
      implementation(libs.bundles.ktor.client)
      implementation(libs.composeIcons.fontAwesome)
      implementation(libs.composeIcons.tablerIcons)
      implementation(libs.kotlinx.datetime)
      implementation(libs.sqldelight.runtime)
      implementation(libs.sqldelight.coroutines)
      implementation(libs.ulid)
//      implementation(libs.androidx.datastore)
      implementation(libs.androidx.datastore.preferences)
      implementation(libs.kotlinx.serialization.json)
      implementation(libs.androidx.lifecycle.viewmodel)
      implementation(libs.androidx.lifecycle.runtime.compose)
      implementation(libs.openlocationcode)
      implementation(libs.humanReadble)
      implementation(libs.qrose)
      implementation(libs.sonner)
      implementation(libs.napier)
      implementation(libs.filekit)

      implementation(project.dependencies.platform(libs.koin.bom))
      implementation(libs.koin.core)
    }

    commonTest.dependencies {
      implementation(kotlin("test"))

      @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
      implementation(compose.uiTest)

      implementation(libs.kotlinx.coroutines.test)
      implementation(libs.ktor.server.test.host)
    }

    val androidMain by getting
    androidMain.dependsOn(commonMain)
    androidMain.dependencies {
//      implementation(libs.compose.ui.tooling.preview)
      implementation(libs.androidx.activity.compose)
      implementation(libs.koin.android)
      implementation(libs.napier)
      implementation(libs.sqldelight.driver.android)
    }

    val desktopMain by getting {
      resources.srcDirs("src/desktopMain/resources")
    }
    desktopMain.dependsOn(commonMain)
    desktopMain.dependencies {
      implementation(compose.desktop.currentOs)
      implementation(libs.kotlinx.coroutines.swing)
      implementation(libs.napier)
      implementation(libs.logback)
      implementation(libs.sqldelight.driver.jvm)
    }

    val desktopTest by getting

    desktopTest.dependencies {
      implementation(compose.desktop.uiTestJUnit4)
      implementation(compose.desktop.currentOs)
    }

    val androidUnitTest by getting
    androidUnitTest.dependencies {
      implementation(libs.junit)
    }
  }
}

val gitCommitCount = getGitCommitCount(rootProject.rootDir)
val gitIsDirty = isGitDirty(rootProject.rootDir)
val marketingVersion = getCurrentYYMM()
val wipSuffix = if (gitIsDirty) "-wip" else ""
val computedVersionName = "$marketingVersion-b${gitCommitCount}$wipSuffix"

android {
  val suffix: String by rootProject.extra

  namespace = "com.wanontech.dimo"
  compileSdk =
    libs.versions.android.compileSdk
      .get()
      .toInt()

  sourceSets["main"].manifest.srcFile("src/androidMain/AndroidManifest.xml")
  sourceSets["main"].res.srcDirs("src/androidMain/res")
  sourceSets["main"].resources.srcDirs("src/commonMain/resources")

  defaultConfig {
    applicationId = "com.wanontech.dimo"

    versionCode = if (gitIsDirty) 1 else gitCommitCount
    versionName = computedVersionName

    minSdk =
      libs.versions.android.minSdk
        .get()
        .toInt()
    targetSdk =
      libs.versions.android.targetSdk
        .get()
        .toInt()

    ndk {
      abiFilters.retainAll(setOf("arm64-v8a"))
    }
    packaging {
      jniLibs {
        useLegacyPackaging = true
        pickFirsts +=
          setOf(
            "lib/arm64-v8a/libc++_shared.so",
          )
        keepDebugSymbols +=
          setOf(
            // dji msdk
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
            // amap
            "*/*/libAMapSDK_MAP_v10_0_600.so",
            "*/*/libDJIOpus.so",
            "*/*/libDJIProtobuf.so",
            "*/*/libPPAL.so",
            "*/*/libSdkHelper_sdk.so",
            "*/*/libartcm_jni.so",
            "*/*/libcloud_access_jni.so",
            "*/*/libdatastore_shared_counter.so",
            "*/*/libhash.so",
            "*/*/libntp_client.so",
            "*/*/libopus.so",
            "*/*/libppal-jni.so",
            "*/*/librtcm.so",
            "*/*/libsqlcipher.so",
            "*/*/libwpmz_jni.so",
            "*/*/libxcrash.so",
            "*/*/libxcrash_dumper.so",
          )
      }
    }

    buildConfigField("String", "CHANNEL", "\"\"")
    buildConfigField("String", "APP_TITLE", "\"\"")
    buildConfigField("boolean", "FEAT_ENGINEERING", "true")
    buildConfigField("boolean", "FEAT_EXPERIMENTAL", "false")

    buildConfigField("boolean", "FEAT_CLOUD_DATA", "false")
    buildConfigField("String", "CLOUD_DATA_ENDPOINT", "\"\"")
    buildConfigField("String", "CLOUD_DATA_CREDENTIAL", "\"\"")
    buildConfigField("String", "CLOUD_DATA_SUBJECT", "\"\"")

    buildConfigField("boolean", "FEAT_CLOUD_CTRL", "false")
    buildConfigField("String", "CLOUD_CTRL_ENDPOINT", "\"\"")
    buildConfigField("String", "CLOUD_CTRL_CREDENTIAL", "\"\"")
    buildConfigField("String", "CLOUD_CTRL_SUBJECT", "\"\"")

    buildConfigField("boolean", "FEAT_UPDATER", "false")
    buildConfigField("String", "UPDATER_ENDPOINT", "\"\"")
    buildConfigField("String", "UPDATER_SUBJECT", "\"\"")
    buildConfigField("String", "UPDATER_CREDENTIAL", "\"\"")
    buildConfigField("String", "UPDATER_PRODUCT", "\"\"")
    buildConfigField("String", "UPDATER_MODULE", "\"\"")

    buildConfigField("float", "HOME_LATITUDE", "23.30339")
    buildConfigField("float", "HOME_LONGITUDE", "113.466152")
    buildConfigField("float", "TILE_SIZE_METERS", "7.5")

    resValue("raw", "preset", "@raw/preset_wanon")
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
  buildTypes {
    getByName("debug") {
      isMinifyEnabled = false
      isShrinkResources = false
    }
    getByName("release") {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    isCoreLibraryDesugaringEnabled = true
  }

  applicationVariants.all {
    outputs.all {
      val fileName =
        "${rootProject.name}-$versionName.${productFlavors[0].name}.${buildType.name}.apk"
      (this as com.android.build.gradle.internal.api.BaseVariantOutputImpl).outputFileName =
        fileName
    }
  }

  buildFeatures {
    buildConfig = true
  }
  flavorDimensions.add("customer")
  productFlavors {
    create("wa") {
      dimension = "customer"
      buildConfigField("String", "CHANNEL", "\"wanon\"")

      buildConfigField("boolean", "FEAT_EXPERIMENTAL", "true")

      buildConfigField("boolean", "FEAT_CLOUD_DATA", "true")
      buildConfigField(
        "String",
        "CLOUD_DATA_ENDPOINT",
        "\"https://dimo.sniffly.cn/api/cloud/metrics\"",
      )
      buildConfigField("String", "CLOUD_DATA_CREDENTIAL", "\"tFklHeiEpJLN4Aob\"")
      buildConfigField("String", "CLOUD_DATA_SUBJECT", "\"\"")

      buildConfigField("boolean", "FEAT_UPDATER", "true")
      buildConfigField("String", "UPDATER_ENDPOINT", "\"https://ota.wanontech.com\"")
      buildConfigField("String", "UPDATER_SUBJECT", "\"wa\"")
      buildConfigField("String", "UPDATER_CREDENTIAL", "\"FVhEGxWBU0TrXdA9\"")
      buildConfigField("String", "UPDATER_PRODUCT", "\"dimo\"")
      buildConfigField("String", "UPDATER_MODULE", "\"app\"")
    }

    create("qingyuan") {
      dimension = "customer"
      buildConfigField("String", "CHANNEL", "\"qingyuan\"")
      buildConfigField("String", "APP_TITLE", "\"QY2023-DW\"")

      buildConfigField("boolean", "FEAT_CLOUD_DATA", "false")
      buildConfigField(
        "String",
        "CLOUD_DATA_ENDPOINT",
        "\"http://183.234.11.120:9494/api/cloud/metrics\"",
      )
      buildConfigField("String", "CLOUD_DATA_CREDENTIAL", "\"tFklHeiEpJLN4Aob\"")

      buildConfigField("boolean", "FEAT_UPDATER", "true")
      buildConfigField("String", "UPDATER_ENDPOINT", "\"https://ota.wanontech.com\"")
      buildConfigField("String", "UPDATER_SUBJECT", "\"qingyuan\"")
      buildConfigField("String", "UPDATER_CREDENTIAL", "\"FVhEGxWBU0TrXdA9\"")
      buildConfigField("String", "UPDATER_PRODUCT", "\"dimo\"")
      buildConfigField("String", "UPDATER_MODULE", "\"app\"")

      resValue("string", "app_name_dimo", "QY2023-DW")
      resValue("string", "title_notification", "QY2023-DW")
      resValue("string", "name_notification_channel", "QY2023-DW")
      resValue("raw", "preset", "@raw/preset_qingyuan")
    }
  }

  androidComponents {
    beforeVariants { variantBuilder ->
      if (variantBuilder.buildType == "release") {
        variantBuilder.enable = false
      }

      if (variantBuilder.productFlavors.containsAll(listOf("customer" to "qingyuan"))) {
        variantBuilder.enable = false
      }
    }
  }

  dependencies {
//    debugImplementation(libs.compose.ui.tooling)

    coreLibraryDesugaring(libs.desugar.jdk.libs)

    implementation(libs.dji.sdk)
    compileOnly(libs.dji.sdk.provided)
    runtimeOnly(libs.dji.sdk.network)

    implementation(libs.amap)
    implementation(libs.jts.core)

    implementation(libs.bundles.paho)
    runtimeOnly(libs.androidx.legacy.support.v4)

    implementation(libs.androidx.lifecycle.service)
    implementation(libs.androidx.lifecycle.process)

    testImplementation(kotlin("test"))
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

compose.resources {
  publicResClass = true
  packageOfResClass = "com.wanontech.dimo.resources"
  generateResClass = always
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
      packageName = "Dimo"
      packageVersion = verPackage
      copyright = "© 2024 Wanontech. All rights reserved."
//      modules("jdk.crypto.ec")
//      modules("java.sql")
      // https://www.jetbrains.com/help/kotlin-multiplatform-dev/compose-native-distribution.html#including-jdk-modules
      includeAllModules = true

      macOS {
        bundleID = "com.wanontech.dimo"
        dockName = "Dimo"
        infoPlist {
          extraKeysRawXml = macExtraPlistKeys
        }
      }
    }
  }
}

val macExtraPlistKeys: String
  get() =
    """
    <key>LSBackgroundOnly</key>
    <false/>
    <key>LSUIElement</key>
    <false/>
    """.trimIndent()

tasks.withType<Test>().configureEach {
  useJUnitPlatform()
}

sqldelight {
  databases {
    create("Database") {
      packageName.set("com.wanontech.dimo.data")
      schemaOutputDirectory.set(file("src/commonMain/sqldelight/databases"))
      verifyMigrations.set(true)
      version = 5
    }
  }
}

composeCompiler {
  includeSourceInformation = true
}
