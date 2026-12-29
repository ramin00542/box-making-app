package ir.ramin00542.boxmaking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import ir.ramin00542.boxmaking.core.common.SettingsRepository
import javax.inject.Inject
import ir.ramin00542.boxmaking.core.designsystem.component.BottomNavItem
import ir.ramin00542.boxmaking.core.designsystem.component.FloatingBottomNav
import ir.ramin00542.boxmaking.core.designsystem.component.WorkshopBackground
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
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
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.TemplateEditRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.TemplateEditViewModel
import ir.ramin00542.boxmaking.feature.settings.presentation.SettingsRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListRoute

/**
 * مسیرهای برنامه. هر ماژول صفحه‌های خودش را می‌دهد و app فقط آن‌ها را
 * با ناوبری پایین شناور نسخه وب به هم وصل می‌کند.
 */
private object Routes {
    const val TEMPLATES = "templates"
    const val TEMPLATE_NEW = "templates/new"
    const val TEMPLATE_EDIT = "templates/{${TemplateEditViewModel.ARG_TEMPLATE_ID}}/edit"

    const val CUSTOMERS = "customers"
    const val CUSTOMER_NEW = "customers/new"
    const val CUSTOMER_DETAIL =
        "customers/{${CustomerDetailViewModel.ARG_CUSTOMER_ID}}"
    const val CUSTOMER_EDIT =
        "customers/{${CustomerEditViewModel.ARG_CUSTOMER_ID}}/edit"

    const val INVOICES = "invoices"
    const val SETTINGS = "settings"
    const val INVOICE_NEW =
        "invoices/new?${InvoiceEditViewModel.ARG_CUSTOMER_ID}=" +
            "{${InvoiceEditViewModel.ARG_CUSTOMER_ID}}"
    const val INVOICE_DETAIL = "invoices/{${InvoiceDetailViewModel.ARG_INVOICE_ID}}"
    const val INVOICE_EDIT =
        "invoices/{${InvoiceEditViewModel.ARG_INVOICE_ID}}/edit"

    fun templateEdit(id: Long): String = "templates/$id/edit"
    fun customerDetail(id: Long): String = "customers/$id"
    fun customerEdit(id: Long): String = "customers/$id/edit"
    fun invoiceNew(customerId: Long = 0): String = "invoices/new?customerId=$customerId"
    fun invoiceDetail(id: Long): String = "invoices/$id"
    fun invoiceEdit(id: Long): String = "invoices/$id/edit"
}

private val TAB_ROUTES = listOf(
    Routes.TEMPLATES,
    Routes.CUSTOMERS,
    Routes.INVOICES,
    Routes.SETTINGS,
)

/**
 * زبان حرکت برنامه، با الهام از نرمی Carbon (بدون کپی کد یا دارایی):
 * گذار تب جهت‌دار و پیوسته است و هر صفحه پس‌زمینه مات خودش را دارد تا
 * متن دو صفحه روی هم نیفتد و شبح نسازد. فرم و جزئیات از پایین می‌آیند
 * و برگشت معکوس همان حرکت است.
 */
private val EmphasizedEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)
private const val TAB_TRANSITION_MS = 290
private const val DETAIL_TRANSITION_MS = 300

private fun tabIndexOf(route: String?): Int = TAB_ROUTES.indexOf(route)

/**
 * ورود صفحه تازه. تب به تب: از سمت تب مقصد وارد می‌شود؛ در راست‌چین
 * تب بعدی سمت چپ است، پس رفتن به تب جلوتر یعنی ورود از چپ. رفتن به
 * فرم و جزئیات: اسلاید نرم از پایین، مثل برگه‌ای روی صفحه فعلی.
 */
private fun pageEnter(from: String?, to: String?): EnterTransition {
    val fromTab = tabIndexOf(from)
    val toTab = tabIndexOf(to)
    return when {
        fromTab >= 0 && toTab >= 0 && fromTab != toTab ->
            slideInHorizontally(
                animationSpec = tween(TAB_TRANSITION_MS, easing = EmphasizedEasing),
            ) { width -> if (toTab > fromTab) -width else width }
        toTab < 0 ->
            slideInVertically(
                animationSpec = tween(DETAIL_TRANSITION_MS, easing = EmphasizedEasing),
            ) { height -> height }
        else -> fadeIn(animationSpec = tween(220, easing = EmphasizedEasing))
    }
}

/** خروج صفحه قبلی، هم‌جهت و هم‌زمان با ورود صفحه تازه. */
private fun pageExit(from: String?, to: String?): ExitTransition {
    val fromTab = tabIndexOf(from)
    val toTab = tabIndexOf(to)
    return when {
        fromTab >= 0 && toTab >= 0 && fromTab != toTab ->
            slideOutHorizontally(
                animationSpec = tween(TAB_TRANSITION_MS, easing = EmphasizedEasing),
            ) { width -> if (toTab > fromTab) width else -width }
        // زیر برگه فرم و جزئیات می‌ماند و آرام محو می‌شود؛ صفحه تازه
        // مات است، پس متن‌ها روی هم دیده نمی‌شوند.
        else -> fadeOut(animationSpec = tween(200, easing = EmphasizedEasing))
    }
}

/** برگشت: صفحه زیرین آرام ظاهر می‌شود و فرم و جزئیات به پایین می‌روند. */
private fun pagePopEnter(from: String?, to: String?): EnterTransition {
    val fromTab = tabIndexOf(from)
    val toTab = tabIndexOf(to)
    return when {
        fromTab >= 0 && toTab >= 0 && fromTab != toTab ->
            slideInHorizontally(
                animationSpec = tween(TAB_TRANSITION_MS, easing = EmphasizedEasing),
            ) { width -> if (toTab > fromTab) -width else width }
        else -> fadeIn(animationSpec = tween(240, easing = EmphasizedEasing))
    }
}

private fun pagePopExit(from: String?, to: String?): ExitTransition {
    val fromTab = tabIndexOf(from)
    val toTab = tabIndexOf(to)
    return when {
        fromTab >= 0 && toTab >= 0 && fromTab != toTab ->
            slideOutHorizontally(
                animationSpec = tween(TAB_TRANSITION_MS, easing = EmphasizedEasing),
            ) { width -> if (toTab > fromTab) width else -width }
        fromTab < 0 ->
            slideOutVertically(
                animationSpec = tween(280, easing = EmphasizedEasing),
            ) { height -> height }
        else -> fadeOut(animationSpec = tween(160, easing = EmphasizedEasing))
    }
}

/**
 * هر مقصد پس‌زمینه مات خودش را دارد؛ حین اسلاید، صفحه زیر از میان
 * صفحه تازه دیده نمی‌شود و متن‌ها شبح نمی‌سازند.
 */
private fun NavGraphBuilder.page(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    content: @Composable (NavBackStackEntry) -> Unit,
) {
    composable(route = route, arguments = arguments) { entry ->
        WorkshopBackground {
            content(entry)
        }
    }
}

/** فونت وزیرمتن داخل برنامه، با مجوز OFL (سندش در docs پروژه است). */
private val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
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
            BoxMakingTheme(
                fontFamily = Vazirmatn,
                themeMode = settings.themeMode,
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
    val selectedTab = TAB_ROUTES.indexOf(currentRoute)
    // در صفحه جزئیات و فرم ناوبری محو می‌شود؛ نشان روی آخرین تب می‌ماند
    // تا حین محوشدن به سمت تب اول نلغزد.
    var lastSelectedTab by remember { mutableIntStateOf(0) }
    if (selectedTab >= 0) lastSelectedTab = selectedTab

    // دوبار کلیک سریع روی کارت یا دکمه، مقصد را دوبار روی پشته نمی‌گذارد.
    fun navigateSingle(route: String) {
        navController.navigate(route) { launchSingleTop = true }
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            AnimatedVisibility(
                visible = selectedTab >= 0,
                // هم‌زمان و هم‌جهت با گذار صفحه: هنگام رفتن به فرم به
                // پایین می‌لغزد و هنگام برگشت از پایین برمی‌گردد.
                enter = slideInVertically(
                    animationSpec = tween(280, easing = EmphasizedEasing),
                ) { height -> height } +
                    fadeIn(animationSpec = tween(240, easing = EmphasizedEasing)),
                exit = slideOutVertically(
                    animationSpec = tween(240, easing = EmphasizedEasing),
                ) { height -> height } +
                    fadeOut(animationSpec = tween(180, easing = EmphasizedEasing)),
            ) {
                Box(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                ) {
                    FloatingBottomNav(
                        items = listOf(
                            BottomNavItem("قالب‌های برش", Icons.Filled.Build),
                            BottomNavItem("مشتری‌ها", Icons.Filled.Person),
                            BottomNavItem("فاکتور", Icons.Filled.ShoppingCart),
                            BottomNavItem("تنظیمات", Icons.Filled.Settings),
                        ),
                        selectedIndex = lastSelectedTab,
                        onSelect = { index ->
                            navController.navigate(TAB_ROUTES[index]) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
            }
        },
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                // با بازشدن صفحه‌کلید، فرم و دکمه ذخیره بالای آن می‌مانند.
                // در صفحه‌های فهرست padding اسکفولد ارتفاع ناوبری را دارد و
                // imePadding فضای اضافه می‌ساخت، پس فقط در فرم و جزئیات است.
                .then(if (selectedTab < 0) Modifier.imePadding() else Modifier),
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.TEMPLATES,
                enterTransition = {
                    pageEnter(initialState.destination.route, targetState.destination.route)
                },
                exitTransition = {
                    pageExit(initialState.destination.route, targetState.destination.route)
                },
                popEnterTransition = {
                    pagePopEnter(initialState.destination.route, targetState.destination.route)
                },
                popExitTransition = {
                    pagePopExit(initialState.destination.route, targetState.destination.route)
                },
            ) {
                page(Routes.TEMPLATES) {
                    TemplateListRoute(
                        onAddTemplate = { navigateSingle(Routes.TEMPLATE_NEW) },
                        onEditTemplate = { id ->
                            navigateSingle(Routes.templateEdit(id))
                        },
                    )
                }
                page(Routes.TEMPLATE_NEW) {
                    TemplateEditRoute(onBack = { navController.popBackStack() })
                }
                page(
                    route = Routes.TEMPLATE_EDIT,
                    arguments = listOf(
                        navArgument(TemplateEditViewModel.ARG_TEMPLATE_ID) {
                            type = NavType.LongType
                        },
                    ),
                ) {
                    TemplateEditRoute(onBack = { navController.popBackStack() })
                }

                page(Routes.CUSTOMERS) {
                    CustomerListRoute(
                        onAddCustomer = { navigateSingle(Routes.CUSTOMER_NEW) },
                        onOpenCustomer = { id ->
                            navigateSingle(Routes.customerDetail(id))
                        },
                    )
                }
                page(Routes.CUSTOMER_NEW) {
                    CustomerEditRoute(onBack = { navController.popBackStack() })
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
                        onBack = { navController.popBackStack() },
                        onEditCustomer = { id ->
                            navigateSingle(Routes.customerEdit(id))
                        },
                        onOpenTemplate = { id ->
                            navigateSingle(Routes.templateEdit(id))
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
                    CustomerEditRoute(onBack = { navController.popBackStack() })
                }

                page(Routes.INVOICES) {
                    InvoiceListRoute(
                        onAddInvoice = { navigateSingle(Routes.invoiceNew()) },
                        onOpenInvoice = { id ->
                            navigateSingle(Routes.invoiceDetail(id))
                        },
                    )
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
                    InvoiceEditRoute(onBack = { navController.popBackStack() })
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
                        onBack = { navController.popBackStack() },
                        onEditInvoice = { id ->
                            navigateSingle(Routes.invoiceEdit(id))
                        },
                    )
                }
                page(Routes.SETTINGS) {
                    SettingsRoute()
                }
                page(
                    route = Routes.INVOICE_EDIT,
                    arguments = listOf(
                        navArgument(InvoiceEditViewModel.ARG_INVOICE_ID) {
                            type = NavType.LongType
                        },
                    ),
                ) {
                    InvoiceEditRoute(onBack = { navController.popBackStack() })
                }
            }
        }
    }
}
