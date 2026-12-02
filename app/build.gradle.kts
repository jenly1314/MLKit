plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.king.mlkit.vision.app"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "com.king.mlkit.vision.app"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = properties["VERSION_CODE"].toString().toInt()
        versionName = properties["VERSION_NAME"].toString()

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        ndk {
            abiFilters += "armeabi-v7a"
        }

        // 全局相机角度，配置项见 gradle.properties
        val cameraRotation =
            (project.findProperty("cameraRotation") as? String)?.trim() ?: "auto"
        require(cameraRotation == "auto" || cameraRotation in setOf("0", "90", "180", "270")) {
            "cameraRotation must be one of auto/0/90/180/270, but was: $cameraRotation"
        }
        buildConfigField("String", "CAMERA_ROTATION", "\"$cameraRotation\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = JavaVersion.VERSION_1_8.toString()
    }
    lint {
        abortOnError = false
    }
}

dependencies {
    testImplementation(libs.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.espresso.core)

    implementation(libs.androidx.material)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.app.dialog)

    implementation(project(":mlkit-common"))
    implementation(project(":mlkit-barcode-scanning"))
    implementation(project(":mlkit-face-detection"))
    implementation(project(":mlkit-face-mesh-detection"))
    implementation(project(":mlkit-image-labeling"))
    implementation(project(":mlkit-object-detection"))
    implementation(project(":mlkit-pose-detection"))
    implementation(project(":mlkit-pose-detection-accurate"))
    implementation(project(":mlkit-segmentation-selfie"))
    implementation(project(":mlkit-text-recognition"))
}
