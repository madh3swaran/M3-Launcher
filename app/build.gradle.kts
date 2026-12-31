import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val versionProps = Properties().apply {
    rootProject.file("version.properties").inputStream().use { load(it) }
}
val optimize = !providers.gradleProperty("optimize").orNull.equals("false", ignoreCase = true)

android {
    namespace = "com.madh3swaran.launcher"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.madh3swaran.launcher"
        minSdk = 26
        targetSdk = 34
        versionCode = versionProps.getProperty("VERSION_CODE").trim().toInt()
        versionName = versionProps.getProperty("VERSION_NAME").trim()
    }

    signingConfigs {
        create("release") {
            storeFile = file("m3launcher.jks")
            storePassword = "m3launcher_release"
            keyAlias = "m3launcher"
            keyPassword = "m3launcher_release"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = optimize
            isShrinkResources = optimize
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }

    dependenciesInfo {
        includeInApk = !optimize
        includeInBundle = !optimize
    }

    packaging {
        resources {
            if (optimize) {
                excludes += setOf(
                    "DebugProbesKt.bin",
                    "kotlin-tooling-metadata.json",
                    "kotlin/**",
                    "META-INF/*.kotlin_module",
                    "META-INF/*.version"
                )
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    lint {
        abortOnError = false
        checkReleaseBuilds = false
    }
}
