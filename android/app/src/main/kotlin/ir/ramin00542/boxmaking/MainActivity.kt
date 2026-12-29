package ir.ramin00542.boxmaking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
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

private val TAB_ROUTES = listOf(Routes.TEMPLATES, Routes.CUSTOMERS, Routes.INVOICES)

/** فونت وزیرمتن داخل برنامه، با مجوز OFL (سندش در docs پروژه است). */
private val Vazirmatn = FontFamily(
    Font(R.font.vazirmatn_regular, FontWeight.Normal),
    Font(R.font.vazirmatn_medium, FontWeight.Medium),
    Font(R.font.vazirmatn_bold, FontWeight.Bold),
    Font(R.font.vazirmatn_extrabold, FontWeight.ExtraBold),
)

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BoxMakingTheme(fontFamily = Vazirmatn) {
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
                enter = slideInVertically(
                    animationSpec = tween(durationMillis = 260),
                    initialOffsetY = { it },
                ) + fadeIn(animationSpec = tween(durationMillis = 200)),
                exit = slideOutVertically(
                    animationSpec = tween(durationMillis = 200),
                    targetOffsetY = { it },
                ) + fadeOut(animationSpec = tween(durationMillis = 160)),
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
                    fadeIn(animationSpec = tween(durationMillis = 220)) +
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 260),
                            initialOffsetX = { it / 10 },
                        )
                },
                exitTransition = {
                    fadeOut(animationSpec = tween(durationMillis = 160)) +
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 200),
                            targetOffsetX = { -it / 14 },
                        )
                },
                popEnterTransition = {
                    fadeIn(animationSpec = tween(durationMillis = 220)) +
                        slideInHorizontally(
                            animationSpec = tween(durationMillis = 260),
                            initialOffsetX = { -it / 10 },
                        )
                },
                popExitTransition = {
                    fadeOut(animationSpec = tween(durationMillis = 160)) +
                        slideOutHorizontally(
                            animationSpec = tween(durationMillis = 200),
                            targetOffsetX = { it / 14 },
                        )
                },
            ) {
                composable(Routes.TEMPLATES) {
                    TemplateListRoute(
                        onAddTemplate = { navigateSingle(Routes.TEMPLATE_NEW) },
                        onEditTemplate = { id ->
                            navigateSingle(Routes.templateEdit(id))
                        },
                    )
                }
                composable(Routes.TEMPLATE_NEW) {
                    TemplateEditRoute(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Routes.TEMPLATE_EDIT,
                    arguments = listOf(
                        navArgument(TemplateEditViewModel.ARG_TEMPLATE_ID) {
                            type = NavType.LongType
                        },
                    ),
                ) {
                    TemplateEditRoute(onBack = { navController.popBackStack() })
                }

                composable(Routes.CUSTOMERS) {
                    CustomerListRoute(
                        onAddCustomer = { navigateSingle(Routes.CUSTOMER_NEW) },
                        onOpenCustomer = { id ->
                            navigateSingle(Routes.customerDetail(id))
                        },
                    )
                }
                composable(Routes.CUSTOMER_NEW) {
                    CustomerEditRoute(onBack = { navController.popBackStack() })
                }
                composable(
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
                composable(
                    route = Routes.CUSTOMER_EDIT,
                    arguments = listOf(
                        navArgument(CustomerEditViewModel.ARG_CUSTOMER_ID) {
                            type = NavType.LongType
                        },
                    ),
                ) {
                    CustomerEditRoute(onBack = { navController.popBackStack() })
                }

                composable(Routes.INVOICES) {
                    InvoiceListRoute(
                        onAddInvoice = { navigateSingle(Routes.invoiceNew()) },
                        onOpenInvoice = { id ->
                            navigateSingle(Routes.invoiceDetail(id))
                        },
                    )
                }
                composable(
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
                composable(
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
                composable(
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
