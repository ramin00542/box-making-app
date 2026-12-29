# معماری ماژولار

معماری کامل و به‌روز در [`ANDROID.md`](ANDROID.md) است. خلاصه:

- برنامه اپ واقعی اندروید است: Kotlin و Jetpack Compose و Room و Hilt و Coroutines و Gradle چندماژولی.
- Clean Architecture و MVVM و Repository Pattern و تزریق وابستگی و تست واحد و UI Test.
- هر امکان ماژول `feature` جدا دارد با لایه‌های domain و data و presentation؛ ماژول‌های feature به هم وابسته نیستند و داده مشترک از `core:database` و قراردادهای Repository رد می‌شود.
- سیستم طراحی مشترک در `core:designsystem` است تا هر سه بخش یکدست بمانند.
- داده روی گوشی و آفلاین است؛ مهاجرت دیتابیس همیشه واقعی و بدون حذف داده انجام می‌شود.
- Retrofit/Ktor وقتی API واقعی آمد به‌صورت ماژول تازه اضافه می‌شود؛ وابستگی بی‌استفاده داخل APK نمی‌رود.
- نسخه وب Next.js مرجع طراحی و منطق بود و بعد از انتقال کامل حذف شد؛ تاریخچه‌اش در گیت هست.
