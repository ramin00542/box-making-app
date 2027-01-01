# دروازه تست پیش از انتشار — تغییر لازم در workflow

> وضعیت: انجام شد و در `.github/workflows/android-apk.yml` هست (جاب `instrumented-tests` و `needs: instrumented-tests` در جاب ساخت، به‌همراه آپلود گزارش تست ابزاری). این سند فقط سابقه همان تغییر است و دیگر دستور کار نیست.

تصمیم کاربر (2027-01-01): انتشار Release فقط بعد از سبز شدن تست‌های
مهاجرت دیتابیس و تست‌های رابط انجام شود.

اتصال GitHub اجازه نوشتن فایل workflow ندارد؛ این تغییر باید در
مرورگر روی `.github/workflows/android-apk.yml` انجام شود. دو تغییر
دقیق لازم است و هیچ تغییر دیگری لازم نیست:

## ۱. افزودن جاب تست ابزاری پیش از جاب `build`

در بخش `jobs:`، پیش از `build:` این جاب افزوده شود:

```yaml
  instrumented-tests:
    name: تست مهاجرت و رابط روی شبیه‌ساز
    runs-on: ubuntu-latest
    defaults:
      run:
        working-directory: android
    steps:
      - name: گرفتن کد
        uses: actions/checkout@v7.0.1

      - name: فعال‌کردن KVM
        run: |
          echo 'KERNEL=="kvm", GROUP="kvm", MODE="0666", OPTIONS+="static_node=kvm"' | sudo tee /etc/udev/rules.d/99-kvm4all.rules
          sudo udevadm control --reload-rules
          sudo udevadm trigger --name-match=kvm

      - name: نصب JDK 25
        uses: actions/setup-java@v6.3.0
        with:
          distribution: temurin
          java-version: "25"

      - name: آماده‌سازی Gradle
        uses: gradle/actions/setup-gradle@v6.5.0
        with:
          gradle-version: "9.9.4"

      - name: اجرای تست مهاجرت دیتابیس و تست‌های رابط
        uses: reactivecircus/android-emulator-runner@v2.38.0
        with:
          api-level: 35
          arch: x86_64
          profile: pixel_6
          working-directory: android
          script: gradle connectedDebugAndroidTest --stacktrace
```

`connectedDebugAndroidTest` همه ماژول‌ها را اجرا می‌کند: تست مهاجرت
Room در `:core:database` و تست‌های رابط قالب، مشتری، فاکتور،
تنظیمات و حساب کارگاه.

## ۲. وابسته‌کردن جاب ساخت و انتشار به دروازه

در جاب `build:`، زیر `name: تست و ساخت APK` این خط افزوده شود:

```yaml
    needs: instrumented-tests
```

با این دو تغییر، جاب ساخت APK و انتشار Release فقط وقتی شروع
می‌شود که تست‌های مهاجرت و رابط روی شبیه‌ساز سبز شده باشند؛ قرمز
شدن هر کدام یعنی انتشار انجام نمی‌شود.
