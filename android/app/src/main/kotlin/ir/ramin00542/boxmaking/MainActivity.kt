package ir.ramin00542.boxmaking

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import ir.ramin00542.boxmaking.core.designsystem.R as DesignSystemR
import ir.ramin00542.boxmaking.core.common.ThemeMode
import javax.inject.Inject
import kotlinx.coroutines.launch
import ir.ramin00542.boxmaking.core.designsystem.component.BottomNavItem
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingBottomNav
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopIcons
import ir.ramin00542.boxmaking.core.designsystem.component.SwipeBackContainer
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopSizes
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopBackground
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.core.designsystem.theme.WorkshopMotion
import ir.ramin00542.boxmaking.feature.customers.presentation.detail.CustomerDetailRoute
import ir.ramin00542.boxmaking.feature.customers.presentation.detail.CustomerDetailViewModel
import ir.ramin00542.boxmaking.feature.customers.presentation.edit.CustomerEditRoute
import ir.ramin00542.boxmaking.feature.customers.presentation.edit.CustomerEditViewModel
import ir.ramin00542.boxmaking.feature.customers.presentation.list.CustomerListRoute
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.InvoiceDetailRoute
import ir.ramin00542.boxmaking.feature.invoices.presentation.detail.InvoiceDetailViewModel
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.InvoiceEditRoute
import ir.ramin00542.boxmaking.feature.invoices.presentation.edit.InvoiceEditViewModel
import ir.ramin00542.boxmaking.feature.invoices.presentation.list.InvoiceListRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.detail.TemplateDetailRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.detail.TemplateDetailViewModel
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.TemplateEditRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.TemplateEditViewModel
import ir.ramin00542.boxmaking.feature.finance.presentation.detail.ExpenseDetailRoute
import ir.ramin00542.boxmaking.feature.finance.presentation.detail.ExpenseDetailViewModel
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.ExpenseEditRoute
import ir.ramin00542.boxmaking.feature.finance.presentation.edit.ExpenseEditViewModel
import ir.ramin00542.boxmaking.feature.finance.presentation.list.FinanceListRoute
import ir.ramin00542.boxmaking.feature.finance.presentation.workshop.WorkshopRoute
import ir.ramin00542.boxmaking.feature.home.presentation.HomeRoute
import ir.ramin00542.boxmaking.feature.settings.presentation.ProfileRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListRoute

/**
 * مسیرهای برنامه. هر ماژول صفحه‌های خودش را می‌دهد و app فقط آن‌ها را
 * با ناوبری پایین شناور نسخه وب به هم وصل می‌کند.
 */
internal object Routes {
    const val MAIN = "main"
    const val PROFILE = "profile"
    const val TEMPLATES = "templates"
    const val TEMPLATE_NEW = "templates/new"
    const val TEMPLATE_DETAIL =
        "templates/{${TemplateDetailViewModel.ARG_TEMPLATE_ID}}"
    const val TEMPLATE_EDIT = "templates/{${TemplateEditViewModel.ARG_TEMPLATE_ID}}/edit"

    const val CUSTOMERS = "customers"
    const val CUSTOMER_NEW = "customers/new"
    const val CUSTOMER_DETAIL =
        "customers/{${CustomerDetailViewModel.ARG_CUSTOMER_ID}}"
    const val CUSTOMER_EDIT =
        "customers/{${CustomerEditViewModel.ARG_CUSTOMER_ID}}/edit"

    const val INVOICES = "invoices"
    const val INVOICE_NEW =
        "invoices/new?${InvoiceEditViewModel.ARG_CUSTOMER_ID}=" +
            "{${InvoiceEditViewModel.ARG_CUSTOMER_ID}}"
    const val INVOICE_DETAIL = "invoices/{${InvoiceDetailViewModel.ARG_INVOICE_ID}}"
    const val INVOICE_EDIT =
        "invoices/{${InvoiceEditViewModel.ARG_INVOICE_ID}}/edit"

    fun templateDetail(id: Long): String = "templates/$id"
    fun templateEdit(id: Long): String = "templates/$id/edit"
    fun customerDetail(id: Long): String = "customers/$id"
    fun customerEdit(id: Long): String = "customers/$id/edit"
    fun invoiceNew(customerId: Long = 0): String = "invoices/new?customerId=$customerId"
    const val EXPENSE_NEW = "finance/new"
    const val WORKSHOP = "workshop"
    const val EXPENSE_DETAIL =
        "finance/{${ExpenseDetailViewModel.ARG_EXPENSE_ID}}"
    const val EXPENSE_EDIT =
        "finance/{${ExpenseEditViewModel.ARG_EXPENSE_ID}}/edit"

    fun invoiceDetail(id: Long): String = "invoices/$id"
    fun expenseDetail(id: Long): String = "finance/$id"
    fun expenseEdit(id: Long): String = "finance/$id/edit"
    fun invoiceEdit(id: Long): String = "invoices/$id/edit"
}

/** تعداد تب‌های اصلی داخل pager. */
internal const val TAB_COUNT = 5

/**
 * زبان حرکت برنامه با منحنی دقیق Carbon یعنی cubic-bezier(0.2, 0, 0, 1)
 * از توکن WorkshopMotion (بدون کپی کد یا دارایی):
 * پنج تب اصلی داخل HorizontalPager هستند تا تعویض تب پیوسته و فنری
 * باشد و با کشیدن انگشت هم کار کند. فرم و جزئیات مثل برگه‌ای مات از
 * پایین روی صفحه فعلی می‌آیند و برگشت معکوس همان حرکت است؛ صفحه زیر
 * ثابت می‌ماند تا متن‌ها روی هم نیفتند و شبح نسازند.
 */
/**
 * ورود فرم و جزئیات: اسلاید کوتاه از پایین با محوشدن. اسلاید تمام‌قد
 * قبلی کل فرم سنگین را در هر فریم جابه‌جا می‌کرد و بازشدن چند ثانیه
 * حس می‌شد؛ حرکت کوتاه همان نرمی Carbon را با هزینه رندر بسیار کمتر
 * می‌دهد.
 */
internal fun pageEnter(): EnterTransition =
    slideInVertically(
        animationSpec = WorkshopMotion.pageSpec(),
    ) { height -> height / 10 } +
        fadeIn(animationSpec = WorkshopMotion.pageSpec())

/** صفحه زیر برگه ثابت می‌ماند؛ محوشدنش شبح متن می‌ساخت. */
internal fun pageExit(): ExitTransition = ExitTransition.None

/** برگشت: صفحه زیرین از اول سر جایش است و فقط برگه کنار می‌رود. */
internal fun pagePopEnter(): EnterTransition = EnterTransition.None

internal fun pagePopExit(): ExitTransition =
    slideOutVertically(
        animationSpec = WorkshopMotion.pageExitSpec(),
    ) { height -> height / 10 } +
        fadeOut(animationSpec = WorkshopMotion.pageExitSpec())

/**
 * هر مقصد پس‌زمینه مات خودش را دارد؛ حین اسلاید، صفحه زیر از میان
 * صفحه تازه دیده نمی‌شود و متن‌ها شبح نمی‌سازند.
 */
internal fun NavGraphBuilder.page(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    swipeBack: Boolean = true,
    content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable(route = route, arguments = arguments) { entry ->
        WorkshopBackground {
            if (swipeBack) {
                // کشیدن از لبه چپ به راست برگشت سیستم را صدا می‌زند تا
                // هشدار تغییرات ذخیره‌نشده فرم و قفل حین ذخیره حفظ شود.
                val context = LocalContext.current
                SwipeBackContainer(
                    onBack = {
                        (context as? ComponentActivity)
                            ?.onBackPressedDispatcher
                            ?.onBackPressed()
                    },
                ) {
                    content(entry)
                }
            } else {
                content(entry)
            }
        }
    }
}

/** فونت وزیرمتن داخل برنامه، با مجوز OFL (سندش در docs پروژه است). */
internal val Vazirmatn = FontFamily(
    Font(DesignSystemR.font.vazirmatn_regular, FontWeight.Normal),
    Font(DesignSystemR.font.vazirmatn_medium, FontWeight.Medium),
    Font(DesignSystemR.font.vazirmatn_bold, FontWeight.Bold),
    Font(DesignSystemR.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var settingsRepository: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val settings by settingsRepository.settings.collectAsStateWithLifecycle()
            // آیکون‌های نوار وضعیت و ناوبری با تم حل‌شده خود برنامه
            // هماهنگ می‌شوند، نه فقط تم سیستم: اگر کاربر داخل برنامه
            // تم تیره را دستی انتخاب کرده باشد، آیکون‌ها روشن می‌شوند
            // تا روی پس‌زمینه تیره خوانا بمانند و برعکس.
            val darkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            LaunchedEffect(darkTheme) {
                val barStyle = if (darkTheme) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }
            BoxMakingTheme(
                fontFamily = Vazirmatn,
                themeMode = settings.themeMode,
                accentColorArgb = settings.accentColorArgb,
                currencyUnit = settings.currencyUnit,
                showAmountInWords = settings.showAmountInWords,
                amountWordsUnit = settings.amountWordsUnit,
                workshopName = settings.workshopName,
            ) {
                WorkshopBackground {
                    BoxMakingApp()
                }
            }
        }
    }
}
