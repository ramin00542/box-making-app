# اپ اندروید

کاربر در ۲۰۲۶-۱۲-۲۹ صریحاً گفت برنامه را اپ واقعی اندروید (APK) می‌خواهد، نه وب، و معماری زیر را خودش مشخص کرد. نسخه وب Next.js در ریشه پروژه دست‌نخورده می‌ماند و پروژه اندروید در زیرپوشه `android/` است تا با وب قاطی نشود.

## فناوری و معماری خواسته کاربر

| بخش | انتخاب |
| --- | --- |
| زبان برنامه‌نویسی | Kotlin |
| طراحی رابط کاربری | Jetpack Compose (Material 3) |
| دیتابیس محلی | Room |
| ارتباط با API | Retrofit / Ktor — فعلاً سروری نیست؛ `core:network` جای آن در معماری است و وابستگی بی‌استفاده اضافه نشده تا APK سنگین نشود. وقتی API واقعی آمد Ktor همان‌جا اضافه می‌شود. |
| مدیریت وابستگی‌ها | Hilt |
| پردازش غیرهم‌زمان | Coroutines و Flow/StateFlow |
| مدیریت ساخت پروژه | Gradle چندماژولی با Version Catalog |
| کنترل نسخه | Git و GitHub Actions برای ساخت APK |

معماری: Clean Architecture و MVVM و Modularization و Repository Pattern و Dependency Injection و تست واحد و UI Test. هر امکان ماژول `feature` خودش را دارد با لایه‌های domain (مدل، قرارداد Repository، UseCase) و data (پیاده‌سازی Room و mapper) و presentation (صفحه Compose و ViewModel با StateFlow). لایه presentation موجودیت Room را نمی‌بیند و داده فقط از قرارداد Repository رد می‌شود.

## ماژول‌ها

- `:app` — نقطه ورود، `MainActivity`، ناوبری Compose و وصل‌کردن ماژول‌ها
- `:core:common` — ابزار مشترک خالص Kotlin: تبدیل رقم فارسی/عربی و خواندن عدد از فرم (همان منطق نسخه وب)
- `:core:database` — Room: موجودیت و DAO قالب برش، ساخت دیتابیس با Hilt، اسکیما در `core/database/schemas`
- `:core:designsystem` — تم «میز برش کارگاه»: گرافیت گرم و کهربایی کرافت، فرم‌های منحنی و گوشه‌های نرم بزرگ، راست‌چین همیشگی، بدون ایموجی و آیکون Material
- `:core:network` — جای لایه شبکه آینده؛ فعلاً بدون وابستگی Retrofit/Ktor
- `:feature:templates` — قالب‌های برش: فهرست، جستجو، افزودن، ویرایش و حذف با تأیید؛ فیلدها همان `DATA-MODEL.md` و نسخه وب‌اند و کد قالب یکتاست

## نسخه‌ها

AGP 8.7.3، Kotlin 2.0.21، KSP 2.0.21-1.0.28، Compose BOM 2024.12.01، Room 2.6.1، Hilt 2.52، Navigation Compose 2.8.5، Lifecycle 2.8.7، Coroutines 1.9.0، Gradle wrapper 8.9، compileSdk و targetSdk برابر 35، minSdk برابر 26، JDK 17.

## ساخت APK

مخزن با دستور کاربر عمومی شد تا دقایق GitHub Actions رایگان باشد. workflow در `.github/workflows/android-apk.yml` با push روی `android/**` یا اجرای دستی (workflow_dispatch) این کارها را می‌کند: JDK 17، اجرای `./gradlew testDebugUnitTest`، ساخت `./gradlew assembleDebug` و آپلود `app-debug.apk` به‌عنوان artifact با نام `box-making-debug-apk`.

APK این قدم امضای دیباگ دارد و مستقیم روی گوشی نصب می‌شود. هیچ راز، کلید امضا یا keystoreای داخل پروژه نیست؛ امضای انتشار بعداً جدا و بیرون از مخزن انجام می‌شود و کلیدش باید نزد کاربر پشتیبان داشته باشد، چون گم‌شدنش یعنی به‌روزرسانی نصب قبلی ممکن نیست.

ساخت محلی با JDK 17 و Android SDK: در پوشه `android` دستور `./gradlew testDebugUnitTest assembleDebug`.

## وضعیت قدم‌ها

- قدم ۱ اندروید (۲۰۲۶-۱۲-۲۹): اسکلت چندماژولی و ماژول قالب برش کارکردی با Room و Hilt و تست واحد و UI Test ساخته شد.
- هنوز نیامده: ماژول مشتری و فاکتور در اندروید، عکس قالب و فایل نقشه، انتخاب تاریخ شمسی ساخت/آخرین استفاده در فرم (فیلدها در مدل و دیتابیس هستند و هنگام ویرایش حفظ می‌شوند)، فونت وزیرمتن داخل برنامه (فعلاً فونت سیستم)، فیلتر وضعیت/نوع در فهرست، پشتیبان‌گیری و خروجی/ورودی داده، امضای انتشار.
- داده روی گوشی است و برنامه هیچ مجوز اینترنتی نمی‌خواهد.
