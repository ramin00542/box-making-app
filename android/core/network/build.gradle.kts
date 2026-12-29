plugins {
    alias(libs.plugins.kotlin.jvm)
}

kotlin {
    jvmToolchain(17)
}

// فعلاً هیچ وابستگی Retrofit/Ktor اضافه نشده است: برنامه آفلاین است و سروری ندارد.
// این ماژول فقط جای لایه شبکه در معماری است؛ وقتی API واقعی آمد، Ktor اینجا اضافه می‌شود.
dependencies {
    implementation(project(":core:common"))
    testImplementation(libs.junit)
}
