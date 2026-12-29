package ir.ramin00542.boxmaking

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import ir.ramin00542.boxmaking.core.designsystem.theme.BoxMakingTheme
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.TemplateEditRoute
import ir.ramin00542.boxmaking.feature.templates.presentation.edit.TemplateEditViewModel
import ir.ramin00542.boxmaking.feature.templates.presentation.list.TemplateListRoute

/**
 * مسیرهای برنامه. هر ماژول تازه (مشتری، فاکتور و…) مسیر خودش را همین‌جا
 * اضافه می‌کند؛ صفحه‌ها از ماژول خودشان می‌آیند و app فقط آن‌ها را وصل می‌کند.
 */
private object Routes {
    const val TEMPLATES = "templates"
    const val TEMPLATE_NEW = "templates/new"
    const val TEMPLATE_EDIT = "templates/{${TemplateEditViewModel.ARG_TEMPLATE_ID}}/edit"

    fun templateEdit(id: Long): String = "templates/$id/edit"
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BoxMakingTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = Routes.TEMPLATES,
                    ) {
                        composable(Routes.TEMPLATES) {
                            TemplateListRoute(
                                onAddTemplate = {
                                    navController.navigate(Routes.TEMPLATE_NEW)
                                },
                                onEditTemplate = { id ->
                                    navController.navigate(Routes.templateEdit(id))
                                },
                            )
                        }
                        composable(Routes.TEMPLATE_NEW) {
                            TemplateEditRoute(
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(
                            route = Routes.TEMPLATE_EDIT,
                            arguments = listOf(
                                navArgument(TemplateEditViewModel.ARG_TEMPLATE_ID) {
                                    type = NavType.LongType
                                },
                            ),
                        ) {
                            TemplateEditRoute(
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
