// پلاگین‌ها اینجا فقط اعلام می‌شوند؛ هر ماژول آن‌هایی را که لازم دارد فعال می‌کند.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}

// قانون فایل سنگین نباشد: هیچ فایل کاتلین تازه‌ای بالای ۵۰۰ خط نمی‌شود.
// فهرست استثنا خالی است؛ هیچ فایل کدی بالای سقف نیست.
val heavyFileAllowlist = emptyMap<String, Int>()

tasks.register("checkFileSizes") {
    group = "verification"
    description = "هیچ فایل کاتلین بالای ۵۰۰ خط نباشد"
    doLast {
        val violations = mutableListOf<String>()
        fileTree(rootDir) {
            include("**/*.kt")
            exclude("**/build/**")
        }.forEach { file ->
            val relative = file.relativeTo(rootDir).path.replace('\\', '/')
            val lines = file.readLines().size
            val cap = heavyFileAllowlist[relative] ?: 500
            if (lines > cap) {
                violations += "$relative: $lines خط (سقف $cap)"
            }
        }
        if (violations.isNotEmpty()) {
            throw GradleException(
                "فایل سنگین پیدا شد؛ به فایل‌های کوچک هم‌مسئولیت بشکن:\n" +
                    violations.joinToString("\n")
            )
        }
    }
}

// نام تست واحد ناموفق در حاشیه‌نویسی GitHub دیده شود تا بدون لاگ کامل
// هم علت قرمز شدن ساخت روشن باشد.
tasks.register("reportUnitTestFailures") {
    group = "verification"
    description = "نام تست‌های واحد ناموفق را گزارش می‌کند"
    doLast {
        val failures = mutableListOf<String>()
        fileTree(rootDir) {
            include("**/build/test-results/**/TEST-*.xml")
        }.forEach { file ->
            val text = file.readText()
            Regex(
                "<testcase name=\"([^\"]+)\" classname=\"([^\"]+)\"[^>]*>" +
                    "\\s*<(?:failure|error) message=\"([^\"]*)\"",
            ).findAll(text).forEach { match ->
                failures += "${match.groupValues[2]}.${match.groupValues[1]}: " +
                    match.groupValues[3].take(300)
            }
        }
        failures.forEach { failure ->
            println("::error title=Unit test failed::$failure")
        }
    }
}

// نام تست ابزاری ناموفق هم در حاشیه‌نویسی GitHub دیده شود؛ گزارش XML
// تست‌های روی شبیه‌ساز در outputs/androidTest-results نوشته می‌شود.
tasks.register("reportInstrumentedTestFailures") {
    group = "verification"
    description = "نام تست‌های ابزاری ناموفق را گزارش می‌کند"
    doLast {
        val failures = mutableListOf<String>()
        fileTree(rootDir) {
            include("**/build/outputs/androidTest-results/**/TEST-*.xml")
        }.forEach { file ->
            val text = file.readText()
            Regex(
                "<testcase[^>]*name=\"([^\"]+)\"[^>]*classname=\"([^\"]+)\"[^>]*>" +
                    "\\s*<(?:failure|error)(?: message=\"([^\"]*)\")?[^>]*>([^<]*)",
            ).findAll(text).forEach { match ->
                failures += "${match.groupValues[2]}.${match.groupValues[1]}: " +
                    (match.groupValues[3] + " " + match.groupValues[4])
                        .replace("\n", " ").take(500)
            }
            Regex(
                "<testcase[^>]*classname=\"([^\"]+)\"[^>]*name=\"([^\"]+)\"[^>]*>" +
                    "\\s*<(?:failure|error)(?: message=\"([^\"]*)\")?[^>]*>([^<]*)",
            ).findAll(text).forEach { match ->
                failures += "${match.groupValues[1]}.${match.groupValues[2]}: " +
                    (match.groupValues[3] + " " + match.groupValues[4])
                        .replace("\n", " ").take(500)
            }
        }
        failures.distinct().forEach { failure ->
            println("::error title=Instrumented test failed::$failure")
        }
    }
}

subprojects {
    tasks.matching { it.name == "testDebugUnitTest" }.configureEach {
        dependsOn(rootProject.tasks.named("checkFileSizes"))
        finalizedBy(rootProject.tasks.named("reportUnitTestFailures"))
    }
    tasks.matching { it.name == "test" }.configureEach {
        finalizedBy(rootProject.tasks.named("reportUnitTestFailures"))
    }
    tasks.matching { it.name == "connectedDebugAndroidTest" }.configureEach {
        finalizedBy(rootProject.tasks.named("reportInstrumentedTestFailures"))
    }
}
