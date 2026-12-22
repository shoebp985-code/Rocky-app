package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.PwaFileTab
import com.example.model.RockyNavTab
import com.example.ui.RockyViewModel
import com.example.ui.screens.ConfigScreen
import com.example.ui.screens.FilesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.StandalonePreviewOverlay
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            MyApplicationTheme {
                RockyApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: RockyNavTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

private val RockyDestinations = listOf(
    NavDestination(
        tab = RockyNavTab.HOME,
        labelRes = R.string.tab_overview,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    NavDestination(
        tab = RockyNavTab.CONFIG,
        labelRes = R.string.tab_config,
        selectedIcon = Icons.Rounded.Tune,
        unselectedIcon = Icons.Outlined.Tune,
    ),
    NavDestination(
        tab = RockyNavTab.FILES,
        labelRes = R.string.tab_files,
        selectedIcon = Icons.Rounded.Code,
        unselectedIcon = Icons.Outlined.Code,
    ),
)

@Composable
fun RockyApp(viewModel: RockyViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    if (!uiState.showStandalonePreview && uiState.selectedTab != RockyNavTab.HOME) {
        BackHandler { viewModel.selectNavTab(RockyNavTab.HOME) }
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
        scope.launch {
            snackbarHostState.showSnackbar(
                context.getString(R.string.msg_copied_to_clipboard, label),
            )
        }
    }

    fun shareText(subject: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, subject))
        }.onFailure {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.msg_share_error))
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            RockyDestinations.forEach { dest ->
                                val selected = dest.tab == uiState.selectedTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectNavTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = uiState.config.themeSwatch.accentColor,
                                        selectedTextColor = uiState.config.themeSwatch.accentColor,
                                        indicatorColor = uiState.config.themeSwatch.accentColor.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("nav_${dest.tab.labelResName}"),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            RockyDestinations.forEach { dest ->
                                val selected = dest.tab == uiState.selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectNavTab(dest.tab) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes),
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = stringResource(dest.labelRes),
                                            style = MaterialTheme.typography.labelMedium,
                                        )
                                    },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = uiState.config.themeSwatch.accentColor,
                                        selectedTextColor = uiState.config.themeSwatch.accentColor,
                                        indicatorColor = uiState.config.themeSwatch.accentColor.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag("rail_${dest.tab.labelResName}"),
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = uiState.selectedTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "rocky_tab_transition",
                        modifier = Modifier.weight(1f),
                    ) { tab ->
                        when (tab) {
                            RockyNavTab.HOME -> HomeScreen(
                                config = uiState.config,
                                onOpenPreview = viewModel::openStandalonePreview,
                                onShareBundle = {
                                    shareText(
                                        "${uiState.config.appName.ifBlank { "Rocky" }} PWA Bundle",
                                        uiState.config.buildShareBundle(),
                                    )
                                },
                                onOpenFiles = {
                                    viewModel.selectFileTab(PwaFileTab.MANIFEST)
                                    viewModel.selectNavTab(RockyNavTab.FILES)
                                },
                            )

                            RockyNavTab.CONFIG -> ConfigScreen(
                                config = uiState.config,
                                onAppNameChange = viewModel::updateAppName,
                                onShortNameChange = viewModel::updateShortName,
                                onStartUrlChange = viewModel::updateStartUrl,
                                onCacheNameChange = viewModel::updateCacheName,
                                onSelectDisplayMode = viewModel::selectDisplayMode,
                                onSelectOrientation = viewModel::selectOrientation,
                                onSelectSwatch = viewModel::selectThemeSwatch,
                                onResetDefaults = {
                                    viewModel.resetDefaults()
                                    scope.launch {
                                        snackbarHostState.showSnackbar(
                                            context.getString(R.string.msg_reset_done),
                                        )
                                    }
                                },
                            )

                            RockyNavTab.FILES -> FilesScreen(
                                config = uiState.config,
                                selectedTab = uiState.selectedFileTab,
                                onSelectFileTab = viewModel::selectFileTab,
                                onCopyFile = { name, content -> copyToClipboard(name, content) },
                                onShareFile = { name, content -> shareText(name, content) },
                            )
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = uiState.showStandalonePreview,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            StandalonePreviewOverlay(
                config = uiState.config,
                isInstalled = uiState.previewInstalled,
                promptVisible = uiState.previewPromptVisible,
                onShowInstallPrompt = viewModel::showInstallPromptDemo,
                onAcceptInstall = viewModel::acceptInstallPromptDemo,
                onDismissInstall = viewModel::dismissInstallPromptDemo,
                onResetDemo = viewModel::resetInstallPromptDemo,
                onClose = viewModel::closeStandalonePreview,
            )
        }
    }
}
