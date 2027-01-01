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
// فایل‌های قدیمیِ هنوز بالای سقف در فهرست استثنا با سقف فعلی‌شان هستند و
// فقط می‌توانند کوچک‌تر شوند؛ بزرگ‌تر شدن هر کدام ساخت را قرمز می‌کند.
val heavyFileAllowlist = mapOf(
    "feature/invoices/src/main/kotlin/ir/ramin00542/boxmaking/feature/invoices/presentation/detail/InvoiceDetailScreenPart2.kt" to 1377,
    "feature/invoices/src/main/kotlin/ir/ramin00542/boxmaking/feature/invoices/presentation/share/InvoiceDocumentRenderer.kt" to 981,
    "feature/invoices/src/main/kotlin/ir/ramin00542/boxmaking/feature/invoices/presentation/edit/InvoiceEditScreenPart2.kt" to 874,
    "feature/invoices/src/main/kotlin/ir/ramin00542/boxmaking/feature/invoices/presentation/edit/InvoiceEditViewModelPart2.kt" to 794,
    "feature/finance/src/main/kotlin/ir/ramin00542/boxmaking/feature/finance/presentation/edit/ExpenseEditScreenPart2.kt" to 699,
    "feature/finance/src/main/kotlin/ir/ramin00542/boxmaking/feature/finance/presentation/list/FinanceListScreenPart2.kt" to 634,
    "feature/invoices/src/main/kotlin/ir/ramin00542/boxmaking/feature/invoices/data/repository/InvoiceRepositoryImpl.kt" to 629,
    "feature/templates/src/main/kotlin/ir/ramin00542/boxmaking/feature/templates/presentation/edit/TemplateEditViewModelPart2.kt" to 602,
    "feature/templates/src/main/kotlin/ir/ramin00542/boxmaking/feature/templates/presentation/edit/TemplateEditScreenPart2.kt" to 596,
    "feature/finance/src/main/kotlin/ir/ramin00542/boxmaking/feature/finance/presentation/list/FinanceListScreenPart5.kt" to 549,
)

tasks.register("checkFileSizes") {
    group = "verification"
    description = "هیچ فایل کاتلین بالای ۵۰۰ خط نباشد، جز استثناهای قدیمی با سقف فعلی"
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
