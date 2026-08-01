package com.sivpn.feature.settings

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sivpn.core.common.R
import com.sivpn.core.storage.VpnPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext


enum class AppFilterTab {
    ALL, USER, SYSTEM, SELECTED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPickerScreen(
    onNavigateBack: () -> Unit = {},
    viewModel: SettingsViewModel = viewModel()
) {
    val context = LocalContext.current
    val repo = remember { VpnPreferences(context) }
    
    val isLoading by viewModel.isLoading.collectAsState()
    val allApps by viewModel.installedApps.collectAsState()
    
    var selectedApps by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isGlobalMode by remember { mutableStateOf(false) }
    
    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(AppFilterTab.ALL) }
    var showMenu by remember { mutableStateOf(false) }

    // Load installed apps and preferences
    LaunchedEffect(Unit) {
        selectedApps = repo.getApps()
        isGlobalMode = com.sivpn.core.storage.TunnelPreferences(context).getGlobal()
        viewModel.loadInstalledApps()
    }

    fun toggleAppSelection(packageName: String) {
        val newSelection = if (selectedApps.contains(packageName)) {
            selectedApps - packageName
        } else {
            selectedApps + packageName
        }
        selectedApps = newSelection
        repo.setApps(newSelection)
    }

    fun selectAllVisible(visibleApps: List<AppItem>) {
        val visiblePackages = visibleApps.map { it.packageName }.toSet()
        val newSelection = selectedApps + visiblePackages
        selectedApps = newSelection
        repo.setApps(newSelection)
    }

    fun deselectAllVisible(visibleApps: List<AppItem>) {
        val visiblePackages = visibleApps.map { it.packageName }.toSet()
        val newSelection = selectedApps - visiblePackages
        selectedApps = newSelection
        repo.setApps(newSelection)
    }

    // Filter apps based on search query and tab filter
    val filteredApps = remember(allApps, searchQuery, selectedFilter, selectedApps) {
        allApps.filter { app ->
            val matchesSearch = searchQuery.isBlank() ||
                    app.appName.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true)
            
            val matchesFilter = when (selectedFilter) {
                AppFilterTab.ALL -> true
                AppFilterTab.USER -> !app.isSystem
                AppFilterTab.SYSTEM -> app.isSystem
                AppFilterTab.SELECTED -> selectedApps.contains(app.packageName)
            }
            
            matchesSearch && matchesFilter
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearching) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text(stringResource(R.string.placeholder_search_apps)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cd_clear))
                                    }
                                }
                            }
                        )
                    } else {
                        Column {
                            Text(
                                text = stringResource(R.string.title_app_picker),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = stringResource(R.string.subtitle_apps_selected, selectedApps.size, allApps.size),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (isSearching) {
                            isSearching = false
                            searchQuery = ""
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = stringResource(R.string.cd_back_indonesian))
                    }
                },
                actions = {
                    IconButton(onClick = { isSearching = !isSearching }) {
                        Icon(
                            imageVector = if (isSearching) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = stringResource(R.string.cd_search)
                        )
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.cd_more))
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_select_all, filteredApps.size)) },
                                onClick = {
                                    selectAllVisible(filteredApps)
                                    showMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.SelectAll, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text(stringResource(R.string.menu_deselect_all)) },
                                onClick = {
                                    deselectAllVisible(filteredApps)
                                    showMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.Deselect, contentDescription = null) }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Mode Banner Notice
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isGlobalMode) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isGlobalMode) Icons.Default.Warning else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isGlobalMode) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isGlobalMode) stringResource(R.string.banner_global_title) else stringResource(R.string.banner_per_app_title),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isGlobalMode) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = if (isGlobalMode) {
                                stringResource(R.string.banner_global_desc)
                            } else {
                                stringResource(R.string.banner_per_app_desc)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isGlobalMode) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedFilter == AppFilterTab.ALL,
                    onClick = { selectedFilter = AppFilterTab.ALL },
                    label = { Text(stringResource(R.string.filter_all_count, allApps.size)) }
                )
                FilterChip(
                    selected = selectedFilter == AppFilterTab.USER,
                    onClick = { selectedFilter = AppFilterTab.USER },
                    label = { Text(stringResource(R.string.filter_user)) }
                )
                FilterChip(
                    selected = selectedFilter == AppFilterTab.SYSTEM,
                    onClick = { selectedFilter = AppFilterTab.SYSTEM },
                    label = { Text(stringResource(R.string.filter_system)) }
                )
                FilterChip(
                    selected = selectedFilter == AppFilterTab.SELECTED,
                    onClick = { selectedFilter = AppFilterTab.SELECTED },
                    label = { Text(stringResource(R.string.filter_selected_count, selectedApps.size)) }
                )
            }

            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.msg_loading_apps),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else if (filteredApps.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (searchQuery.isNotEmpty()) stringResource(R.string.msg_no_apps_found) else stringResource(R.string.msg_no_apps),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(
                        items = filteredApps,
                        key = { it.packageName }
                    ) { app ->
                        val isSelected = selectedApps.contains(app.packageName)
                        AppItemRow(
                            app = app,
                            isSelected = isSelected,
                            onToggle = { toggleAppSelection(app.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppItemRow(
    app: AppItem,
    isSelected: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (app.iconBitmap != null) {
            Image(
                bitmap = app.iconBitmap,
                contentDescription = app.appName,
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
        } else {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Android,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = app.appName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                if (app.isSystem) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.tag_sys),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() }
        )
    }
}


