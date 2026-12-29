package ir.ramin00542.boxmaking.feature.templates.presentation.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ir.ramin00542.boxmaking.feature.templates.domain.model.CuttingTemplate
import ir.ramin00542.boxmaking.feature.templates.domain.model.TemplateStatus

/** برچسب‌های تست رابط کاربری صفحه فهرست. */
object TemplateListTestTags {
    const val SEARCH_FIELD = "template_search_field"
    const val LIST = "template_list"
    const val EMPTY = "template_empty"
    const val ADD_BUTTON = "template_add_button"
}

@Composable
fun TemplateListRoute(
    onAddTemplate: () -> Unit,
    onEditTemplate: (Long) -> Unit,
    viewModel: TemplateListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    TemplateListScreen(
        uiState = uiState,
        searchQuery = searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onAddTemplate = onAddTemplate,
        onEditTemplate = onEditTemplate,
        onDeleteTemplate = viewModel::onDeleteTemplate,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplateListScreen(
    uiState: TemplateListUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onAddTemplate: () -> Unit,
    onEditTemplate: (Long) -> Unit,
    onDeleteTemplate: (CuttingTemplate) -> Unit,
) {
    var templateToDelete by remember { mutableStateOf<CuttingTemplate?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "قالب‌های برش",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = "کارگاه جعبه‌سازی",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddTemplate,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.testTag(TemplateListTestTags.ADD_BUTTON),
            ) {
                Icon(imageVector = Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text(text = "قالب تازه")
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag(TemplateListTestTags.SEARCH_FIELD),
                placeholder = { Text(text = "جستجو با کد، نام، مشتری یا محل قالب") },
                leadingIcon = {
                    Icon(imageVector = Icons.Filled.Search, contentDescription = "جستجو")
                },
                singleLine = true,
                shape = RoundedCornerShape(20.dp),
            )

            when {
                uiState.isLoading -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }

                uiState.templates.isEmpty() -> EmptyTemplates(
                    isSearching = searchQuery.isNotBlank(),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(TemplateListTestTags.EMPTY),
                )

                else -> LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag(TemplateListTestTags.LIST),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 96.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(uiState.templates, key = { it.id }) { template ->
                        TemplateCard(
                            template = template,
                            onEdit = { onEditTemplate(template.id) },
                            onDelete = { templateToDelete = template },
                        )
                    }
                }
            }
        }
    }

    templateToDelete?.let { template ->
        AlertDialog(
            onDismissRequest = { templateToDelete = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text(text = "حذف قالب") },
            text = {
                Text(text = "قالب «${template.name}» با کد ${template.code} حذف شود؟ این کار برگشت ندارد.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTemplate(template)
                        templateToDelete = null
                    },
                ) {
                    Text(text = "حذف کن", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { templateToDelete = null }) {
                    Text(text = "نه، نگه دار")
                }
            },
        )
    }
}

@Composable
private fun EmptyTemplates(isSearching: Boolean, modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(32.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(84.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        modifier = Modifier.size(38.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (isSearching) "چیزی پیدا نشد" else "هنوز قالبی ثبت نشده",
                style = MaterialTheme.typography.titleMedium,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (isSearching) {
                    "کد یا نام دیگری را امتحان کن."
                } else {
                    "با دکمه «قالب تازه» اولین قالب برش را ثبت کن."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun TemplateCard(
    template: CuttingTemplate,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        onClick = onEdit,
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Text(
                        text = template.code,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
                Spacer(modifier = Modifier.size(10.dp))
                StatusChip(status = template.status)
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onEdit) {
                    Icon(imageVector = Icons.Filled.Edit, contentDescription = "ویرایش قالب")
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "حذف قالب",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = template.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )

            val subtitle = listOfNotNull(
                template.boxType,
                template.customerName,
                template.dimensionsText?.let { "ابعاد $it میلی‌متر" },
            ).joinToString(" · ")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            template.storageLocation?.let { location ->
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Place,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(
                        text = location,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusChip(status: TemplateStatus) {
    val dotColor = when (status) {
        TemplateStatus.ACTIVE -> Color(0xFF3E7C4F)
        TemplateStatus.REPAIR -> Color(0xFFD98E32)
        TemplateStatus.ARCHIVED -> Color(0xFF8A7D6B)
        TemplateStatus.LOST -> Color(0xFFB3261E)
    }
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(shape = CircleShape, color = dotColor, modifier = Modifier.size(8.dp)) {}
            Spacer(modifier = Modifier.size(6.dp))
            Text(text = status.label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
