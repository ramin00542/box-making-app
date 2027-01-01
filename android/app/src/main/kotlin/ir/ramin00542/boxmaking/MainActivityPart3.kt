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
 * ناوبری شناور پایین، جدا از بدنه اصلی تا خواندن موقعیت پیوسته pager
 * فقط همین نوار را بازترکیب کند، نه کل صفحه‌ها را.
 */
@Composable
internal fun WorkshopBottomNav(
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
