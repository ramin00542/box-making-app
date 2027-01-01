plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
    alias(libs.plugins.hilt)
}

android {
    namespace = "ir.ramin00542.boxmaking"
    compileSdk {
        version = release(37) {
            minorApiLevel = 2
        }
    }

    defaultConfig {
        applicationId = "ir.ramin00542.boxmaking"
        minSdk = 26
        targetSdk = 35
        versionCode = 45
        versionName = "0.12.8"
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

    // در CI امضای ثابت اجباری است: نبود متغیرها یعنی secret حذف یا عوض شده
    // و ساخت باید قرمز شود، نه اینکه بی‌صدا با کلید تصادفی همان ماشین
    // امضا شود و نصب روی نسخه قبلی کاربر را خراب کند. بیلد محلی این
    // متغیر را ندارد و مثل قبل با کلید پیش‌فرض کار می‌کند.
    if (System.getenv("BOXMAKING_REQUIRE_FIXED_SIGNING") == "true" && !hasFixedKey) {
        throw GradleException(
            "امضای ثابت در CI اجباری است ولی متغیرهای ANDROID_KEYSTORE_* کامل نیستند؛ " +
                "secret کلید امضا را بررسی کن. ساخت متوقف شد تا APK با کلید تصادفی ساخته نشود.",
        )
    }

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
            // نسخه انتشار با همان کلید ثابت امضا می‌شود تا روی نسخه قبلی
            // نصب شود. غیرقابل‌اشکال‌زدایی بودن این build سرعت ترکیب و
            // گذار صفحه‌ها را روی گوشی واقعی چند برابر build دیباگ می‌کند.
            if (hasFixedKey) {
                signingConfig = signingConfigs.getByName("fixed")
            }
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
    implementation(project(":feature:finance"))
    implementation(project(":feature:home"))
    implementation(project(":core:common"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.core)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    // Hilt 2.61 خواننده متادیتای Kotlin تا 2.4 دارد؛ نسخه هم‌تراز Kotlin پروژه روی مسیر پردازش می‌نشیند.
    ksp(libs.kotlin.metadata.jvm)
    annotationProcessor(libs.kotlin.metadata.jvm)

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.runner)
}
