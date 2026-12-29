plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "ir.ramin00542.boxmaking"
    compileSdk = 35

    defaultConfig {
        applicationId = "ir.ramin00542.boxmaking"
        minSdk = 26
        targetSdk = 35
        versionCode = 8
        versionName = "0.4.3"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // امضای ثابت: هر اجرای GitHub Actions روی ماشین تازه کلید debug تازه
    // می‌ساخت و امضای هر نسخه با قبلی فرق داشت، پس اندروید نصب روی نسخه
    // قبلی را با خطای تعارض بسته رد می‌کرد. اگر متغیرهای محیطی کلید ثابت
    // داده شوند (در CI از secret مخزن می‌آیند) build دیباگ با همان کلید
    // امضا می‌شود؛ اگر نباشند رفتار پیش‌فرض می‌ماند تا بیلد محلی نشکند.
    val keystorePath = System.getenv("ANDROID_KEYSTORE_PATH")
    val keystorePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
    val keyAlias = System.getenv("ANDROID_KEY_ALIAS")
    val keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
    val hasFixedKey = !keystorePath.isNullOrBlank() &&
        !keystorePassword.isNullOrBlank() &&
        !keyAlias.isNullOrBlank() &&
        !keyPassword.isNullOrBlank()

    signingConfigs {
        if (hasFixedKey) {
            create("fixed") {
                storeFile = file(keystorePath)
                storePassword = keystorePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
                storeType = "PKCS12"
            }
        }
    }

    buildTypes {
        debug {
            if (hasFixedKey) {
                signingConfig = signingConfigs.getByName("fixed")
            }
        }
        release {
            // امضای انتشار بعداً جدا انجام می‌شود؛ هیچ keystoreای داخل مخزن نیست.
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":core:database"))
    implementation(project(":core:designsystem"))
    implementation(project(":feature:templates"))
    implementation(project(":feature:customers"))
    implementation(project(":feature:invoices"))
    implementation(project(":feature:settings"))
    implementation(project(":core:common"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)
}
