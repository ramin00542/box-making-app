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
import ir.ramin00542.boxmaking.feature.home.presentation.HomeRoute
import ir.ramin00542.boxmaking.feature.settings.presentation.ProfileRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListRoute

/**
 * مسیرهای برنامه. هر ماژول صفحه‌های خودش را می‌دهد و app فقط آن‌ها را
 * با ناوبری پایین شناور نسخه وب به هم وصل می‌کند.
 */
private object Routes {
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
private const val TAB_COUNT = 5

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
private fun pageEnter(): EnterTransition =
    slideInVertically(
        animationSpec = WorkshopMotion.pageSpec(),
    ) { height -> height / 10 } +
        fadeIn(animationSpec = WorkshopMotion.pageSpec())

/** صفحه زیر برگه ثابت می‌ماند؛ محوشدنش شبح متن می‌ساخت. */
private fun pageExit(): ExitTransition = ExitTransition.None

/** برگشت: صفحه زیرین از اول سر جایش است و فقط برگه کنار می‌رود. */
private fun pagePopEnter(): EnterTransition = EnterTransition.None

private fun pagePopExit(): ExitTransition =
    slideOutVertically(
        animationSpec = WorkshopMotion.pageExitSpec(),
    ) { height -> height / 10 } +
        fadeOut(animationSpec = WorkshopMotion.pageExitSpec())

/**
 * هر مقصد پس‌زمینه مات خودش را دارد؛ حین اسلاید، صفحه زیر از میان
 * صفحه تازه دیده نمی‌شود و متن‌ها شبح نمی‌سازند.
 */
private fun NavGraphBuilder.page(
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
private val Vazirmatn = FontFamily(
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
                workshopName = settings.workshopName,
            ) {
                WorkshopBackground {
                    BoxMakingApp()
                }
            }
        }
    }
}

@Composable
private fun BoxMakingApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val onMain = currentRoute == Routes.MAIN
    // pager تب‌ها بیرون NavHost نگه داشته می‌شود تا رفتن به فرم و
    // جزئیات و برگشت، تب و وضعیت هر صفحه را حفظ کند. تب جاری جدا
    // هم ماندگار است تا مرگ پروسه کاربر را به تب اول برنگرداند.
    var savedTab by rememberSaveable { mutableStateOf(HOME_TAB_INDEX) }
    val pagerState = rememberPagerState(
        initialPage = savedTab.coerceIn(0, TAB_COUNT - 1),
        pageCount = { TAB_COUNT },
    )
    LaunchedEffect(pagerState.currentPage) {
        savedTab = pagerState.currentPage
    }
    // جای اسکرول فهرست قالب و مشتری و تنظیمات بیرون پیجر نگه داشته
    // می‌شود؛ صفحه تب دور از ترکیب بیرون می‌رود ولی اسکرولش می‌ماند
    // و با مرگ پروسه هم از حالت ذخیره‌شده برمی‌گردد.
    val templateListState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState()
    }
    val customerListState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState()
    }
    val invoiceListState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState()
    }
    val financeListState = rememberSaveable(saver = LazyListState.Saver) {
        LazyListState()
    }
    val settingsScrollState = rememberSaveable(saver = ScrollState.Saver) {
        ScrollState(0)
    }
    val scope = rememberCoroutineScope()

    // دوبار کلیک سریع روی کارت یا دکمه، مقصد را دوبار روی پشته نمی‌گذارد.
    fun navigateSingle(route: String) {
        navController.navigate(route) { launchSingleTop = true }
    }

    fun goToTab(index: Int) {
        scope.launch {
            pagerState.animateScrollToPage(
                index,
                animationSpec = WorkshopMotion.indicatorSpec(),
            )
        }
    }

    // برگشت فقط وقتی صفحه‌ای روی پشته هست؛ دوبار زدن برگشت یا برگشت
    // خودکار بعد از ذخیره، صفحه اصلی را از پشته بیرون نمی‌اندازد و
    // برنامه فقط از تب اصلی با برگشت سیستم بسته می‌شود.
    fun popBack() {
        if (navController.currentDestination?.route != Routes.MAIN) {
            navController.popBackStack()
        }
    }

    // برگشت در تب اصلی: اول برگشت به تب قالب‌ها، بعد دوبار برگشت
    // برای خروج؛ برگشت اتفاقی حین گذار صفحه برنامه را نمی‌بندد.
    val context = LocalContext.current
    var lastRootBackAt by remember { mutableLongStateOf(0L) }
    // زمان‌سنج دوبار برگشت با تعویض تب یا رفتن به فرم و جزئیات ریست
    // می‌شود تا برگشتِ بعد از جابه‌جایی خروج بی‌هشدار ندهد.
    LaunchedEffect(pagerState.currentPage, currentRoute) {
        lastRootBackAt = 0L
    }
    BackHandler(enabled = onMain) {
        val now = System.currentTimeMillis()
        when (
            rootBackAction(
                currentPage = pagerState.currentPage,
                lastRootBackAt = lastRootBackAt,
                now = now,
            )
        ) {
            RootBackAction.GO_TO_HOME_TAB -> scope.launch {
                pagerState.animateScrollToPage(
                    HOME_TAB_INDEX,
                    animationSpec = WorkshopMotion.indicatorSpec(),
                )
            }
            RootBackAction.EXIT -> (context as? Activity)?.finish()
            RootBackAction.WARN_EXIT -> {
                lastRootBackAt = now
                Toast.makeText(
                    context,
                    "برای خروج دوباره برگشت را بزن",
                    Toast.LENGTH_SHORT,
                ).show()
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            // با بازشدن صفحه‌کلید، فرم و دکمه ذخیره بالای آن می‌مانند.
            // در تب‌های اصلی imePadding فضای اضافه می‌ساخت، پس فقط در
            // فرم و جزئیات است.
            .then(if (!onMain) Modifier.imePadding() else Modifier),
    ) {
        NavHost(
            navController = navController,
            startDestination = Routes.MAIN,
            enterTransition = { pageEnter() },
            exitTransition = { pageExit() },
            popEnterTransition = { pagePopEnter() },
            popExitTransition = { pagePopExit() },
        ) {
            page(Routes.MAIN, swipeBack = false) {
                HorizontalPager(
                    state = pagerState,
                    // فقط تب همسایه از پیش ساخته می‌شود؛ زنده نگه‌داشتن
                    // هر چهار تب ترکیب و رندر صفحه زیر فرم را سنگین و
                    // بازشدن و برگشت را کند می‌کرد.
                    beyondViewportPageCount = 1,
                    modifier = Modifier.fillMaxSize(),
                ) { tab ->
                    // محتوا تمام‌قد پشت منوی شناور پایین می‌رود و
                    // پس‌زمینه یکدست است؛ نوار خالی جدا زیر محتوا
                    // نیست. آخرین کارت هر تب با پدینگ پایین اسکرول
                    // خودش (ListBottomPadding و خانه) بالای منو و
                    // دکمه + دیده می‌شود.
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (tab) {
                            0 -> TemplateListRoute(
                                isActiveTab = pagerState.currentPage == 0,
                                onOpenProfile = { navigateSingle(Routes.PROFILE) },
                                onAddTemplate = { navigateSingle(Routes.TEMPLATE_NEW) },
                                onOpenTemplate = { id ->
                                    navigateSingle(Routes.templateDetail(id))
                                },
                                onEditTemplate = { id ->
                                    navigateSingle(Routes.templateEdit(id))
                                },
                                listState = templateListState,
                            )
                            1 -> CustomerListRoute(
                                isActiveTab = pagerState.currentPage == 1,
                                onOpenProfile = { navigateSingle(Routes.PROFILE) },
                                onAddCustomer = { navigateSingle(Routes.CUSTOMER_NEW) },
                                onOpenCustomer = { id ->
                                    navigateSingle(Routes.customerDetail(id))
                                },
                                onEditCustomer = { id ->
                                    navigateSingle(Routes.customerEdit(id))
                                },
                                listState = customerListState,
                            )
                            2 -> HomeRoute(
                                isActiveTab = pagerState.currentPage == 2,
                                onOpenProfile = { navigateSingle(Routes.PROFILE) },
                                onNewInvoice = { navigateSingle(Routes.invoiceNew()) },
                                onOpenTemplates = { goToTab(0) },
                                onOpenInvoices = { goToTab(3) },
                                onOpenCustomers = { goToTab(1) },
                                onOpenFinance = { goToTab(4) },
                                onOpenInvoice = { id ->
                                    navigateSingle(Routes.invoiceDetail(id))
                                },
                                onNewCustomer = {
                                    navigateSingle(Routes.CUSTOMER_NEW)
                                },
                                onRecordReceipt = { goToTab(3) },
                            )
                            3 -> InvoiceListRoute(
                                isActiveTab = pagerState.currentPage == 3,
                                onOpenProfile = { navigateSingle(Routes.PROFILE) },
                                onAddInvoice = { navigateSingle(Routes.invoiceNew()) },
                                onOpenInvoice = { id ->
                                    navigateSingle(Routes.invoiceDetail(id))
                                },
                                listState = invoiceListState,
                            )
                            else -> FinanceListRoute(
                                isActiveTab = pagerState.currentPage == 4,
                                onOpenProfile = { navigateSingle(Routes.PROFILE) },
                                onAddExpense = {
                                    navigateSingle(Routes.EXPENSE_NEW)
                                },
                                onOpenExpense = { id ->
                                    navigateSingle(Routes.expenseDetail(id))
                                },
                                onOpenInvoice = { id ->
                                    navigateSingle(Routes.invoiceDetail(id))
                                },
                                listState = financeListState,
                            )
                        }
                    }
                }
            }
            page(Routes.PROFILE) {
                ProfileRoute(
                    onBack = { popBack() },
                    scrollState = settingsScrollState,
                )
            }
            page(Routes.TEMPLATE_NEW) {
                TemplateEditRoute(onBack = { popBack() })
            }
            page(
                route = Routes.TEMPLATE_DETAIL,
                arguments = listOf(
                    navArgument(TemplateDetailViewModel.ARG_TEMPLATE_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                TemplateDetailRoute(
                    onBack = { popBack() },
                    onEditTemplate = { id ->
                        navigateSingle(Routes.templateEdit(id))
                    },
                )
            }
            page(
                route = Routes.TEMPLATE_EDIT,
                arguments = listOf(
                    navArgument(TemplateEditViewModel.ARG_TEMPLATE_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                TemplateEditRoute(onBack = { popBack() })
            }

            page(Routes.CUSTOMER_NEW) {
                CustomerEditRoute(onBack = { popBack() })
            }
            page(
                route = Routes.CUSTOMER_DETAIL,
                arguments = listOf(
                    navArgument(CustomerDetailViewModel.ARG_CUSTOMER_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                CustomerDetailRoute(
                    onBack = { popBack() },
                    onEditCustomer = { id ->
                        navigateSingle(Routes.customerEdit(id))
                    },
                    onOpenTemplate = { id ->
                        navigateSingle(Routes.templateDetail(id))
                    },
                    onOpenInvoice = { id ->
                        navigateSingle(Routes.invoiceDetail(id))
                    },
                    onNewInvoice = { customerId ->
                        navigateSingle(Routes.invoiceNew(customerId))
                    },
                )
            }
            page(
                route = Routes.CUSTOMER_EDIT,
                arguments = listOf(
                    navArgument(CustomerEditViewModel.ARG_CUSTOMER_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                CustomerEditRoute(onBack = { popBack() })
            }

            page(
                route = Routes.INVOICE_NEW,
                arguments = listOf(
                    navArgument(InvoiceEditViewModel.ARG_CUSTOMER_ID) {
                        type = NavType.LongType
                        defaultValue = 0L
                    },
                ),
            ) {
                InvoiceEditRoute(onBack = { popBack() })
            }
            page(
                route = Routes.INVOICE_DETAIL,
                arguments = listOf(
                    navArgument(InvoiceDetailViewModel.ARG_INVOICE_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                InvoiceDetailRoute(
                    onBack = { popBack() },
                    onEditInvoice = { id ->
                        navigateSingle(Routes.invoiceEdit(id))
                    },
                )
            }
            page(
                route = Routes.INVOICE_EDIT,
                arguments = listOf(
                    navArgument(InvoiceEditViewModel.ARG_INVOICE_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                InvoiceEditRoute(onBack = { popBack() })
            }

            page(Routes.EXPENSE_NEW) {
                ExpenseEditRoute(onBack = { popBack() })
            }
            page(
                route = Routes.EXPENSE_DETAIL,
                arguments = listOf(
                    navArgument(ExpenseDetailViewModel.ARG_EXPENSE_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                ExpenseDetailRoute(
                    onBack = { popBack() },
                    onEditExpense = { id ->
                        navigateSingle(Routes.expenseEdit(id))
                    },
                )
            }
            page(
                route = Routes.EXPENSE_EDIT,
                arguments = listOf(
                    navArgument(ExpenseEditViewModel.ARG_EXPENSE_ID) {
                        type = NavType.LongType
                    },
                ),
            ) {
                ExpenseEditRoute(onBack = { popBack() })
            }
        }

        // ناوبری پایین در کامپوزابل جدا خوانده می‌شود تا خواندن موقعیت
        // پیوسته pager در هر فریم، کل NavHost و صفحه زیر فرم را
        // بازترکیب نکند؛ این یکی از علت‌های تأخیر بازشدن فرم بود.
        WorkshopBottomNav(
            visible = onMain,
            pagerState = pagerState,
            onSelect = { index ->
                scope.launch {
                    pagerState.animateScrollToPage(
                        index,
                        animationSpec = WorkshopMotion.indicatorSpec(),
                    )
                }
            },
            modifier = Modifier.align(Alignment.BottomCenter),
        )
    }
}

/**
 * ناوبری شناور پایین، جدا از بدنه اصلی تا خواندن موقعیت پیوسته pager
 * فقط همین نوار را بازترکیب کند، نه کل صفحه‌ها را.
 */
@Composable
private fun WorkshopBottomNav(
    visible: Boolean,
    pagerState: androidx.compose.foundation.pager.PagerState,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = visible,
        // هم‌زمان و هم‌جهت با گذار صفحه: هنگام رفتن به فرم به پایین
        // می‌لغزد و هنگام برگشت از پایین برمی‌گردد.
        enter = slideInVertically(
            animationSpec = WorkshopMotion.pageExitSpec(),
        ) { height -> height } +
            fadeIn(animationSpec = WorkshopMotion.sectionSpec()),
        exit = slideOutVertically(
            animationSpec = WorkshopMotion.sectionSpec(),
        ) { height -> height } +
            fadeOut(animationSpec = WorkshopMotion.sectionSpec()),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(
                start = WorkshopSizes.BottomNavHorizontalPadding,
                end = WorkshopSizes.BottomNavHorizontalPadding,
                top = 6.dp,
                bottom = WorkshopSizes.BottomNavBottomPadding,
            ),
        ) {
            FloatingBottomNav(
                items = listOf(
                    BottomNavItem("قالب‌ها", WorkshopIcons.Box),
                    BottomNavItem("مشتری‌ها", WorkshopIcons.People),
                    BottomNavItem("خانه", WorkshopIcons.Home),
                    BottomNavItem("فاکتورها", WorkshopIcons.Document),
                    BottomNavItem("حساب کارگاه", WorkshopIcons.Chart),
                ),
                selectedIndex = pagerState.currentPage,
                // موقعیت پیوسته pager؛ نشان ناوبری حین کشیدن و حین
                // انیمیشن کلیک دقیقاً با صفحه حرکت می‌کند.
                pagerPosition =
                    pagerState.currentPage + pagerState.currentPageOffsetFraction,
                onSelect = onSelect,
            )
        }
    }

}
