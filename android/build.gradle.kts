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

subprojects {
    tasks.matching { it.name == "testDebugUnitTest" }.configureEach {
        dependsOn(rootProject.tasks.named("checkFileSizes"))
    }
}
