package ir.ramin00542.boxmaking.core.network

/**
 * جای لایه شبکه در معماری.
 *
 * برنامه فعلاً کاملاً آفلاین است و سروری ندارد، پس هیچ وابستگی Retrofit/Ktor
 * اضافه نشده تا APK بی‌دلیل سنگین نشود. وقتی API واقعی آمد (مثلاً همگام‌سازی
 * بین گوشی و کارگاه)، Ktor در همین ماژول اضافه می‌شود و Repositoryها بدون
 * تغییر در لایه‌های domain و presentation از آن استفاده می‌کنند.
 */
object NetworkConfig {
    /** نشانی پایه API آینده؛ تا وقتی سروری نیست خالی می‌ماند. */
    const val BASE_URL: String = ""
}

/** قرارداد منبع داده راه‌دور؛ پیاده‌سازی‌اش با آمدن API ساخته می‌شود. */
interface RemoteDataSource {
    val isConfigured: Boolean get() = NetworkConfig.BASE_URL.isNotBlank()
}
