package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.MainViewModel
import com.example.ui.screens.DisbursementScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.ArsipMaproTheme
import com.example.ui.theme.LocalArsipColors
import com.example.util.FileHelper
import com.example.util.NotificationHelper
import kotlinx.coroutines.launch

private object Routes {
    const val HOME = "home"
    const val DOCUMENTS = "documents"
    const val DISBURSEMENT = "disbursement"
    const val NOTIFICATIONS = "notifications"
    const val PROFILE = "profile"
}

private data class NavDestinationItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        NotificationHelper.ensureChannel(this)
        setContent {
            ArsipMaproApp()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArsipMaproApp(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val session by viewModel.sessionState.collectAsStateWithLifecycle()
    val profile by viewModel.profileState.collectAsStateWithLifecycle()
    val notifications by viewModel.notificationsState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var pendingUploadSyaratId by remember { mutableStateOf<String?>(null) }
    var docFilterKey by remember { mutableStateOf("SEMUA") }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val syaratId = pendingUploadSyaratId
        pendingUploadSyaratId = null
        if (uri != null && syaratId != null) {
            scope.launch {
                FileHelper.readUriForUpload(context, uri)
                    .onSuccess { file ->
                        viewModel.uploadDocument(
                            syaratId = syaratId,
                            fileName = file.fileName,
                            mimeType = file.mimeType,
                            base64Content = file.base64Content
                        )
                    }
                    .onFailure { err ->
                        viewModel.showError(err.message ?: "Gagal membaca berkas.")
                    }
            }
        }
    }

    val createSp2dDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val pending = uiState.pendingSp2dDownload
        viewModel.clearPendingSp2dDownload()
        if (uri != null && pending != null) {
            scope.launch {
                FileHelper.writeBytesToUri(context, uri, pending.b64)
                    .onSuccess { viewModel.notifySp2dSaved(pending.nama) }
                    .onFailure { err ->
                        viewModel.showError(err.message ?: "Gagal menyimpan berkas SP2D.")
                    }
            }
        }
    }

    LaunchedEffect(uiState.pendingSp2dDownload) {
        val pending = uiState.pendingSp2dDownload
        if (pending != null) {
            createSp2dDocumentLauncher.launch(pending.nama.ifBlank { "SP2D.pdf" })
        }
    }

    LaunchedEffect(uiState.feedbackMessage) {
        val msg = uiState.feedbackMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.clearFeedback()
        }
    }

    ArsipMaproTheme(themeMode = session.themeMode) {
        val extColors = LocalArsipColors.current

        if (!session.isLoggedIn) {
            Scaffold(
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = if (uiState.isFeedbackError) extColors.danger else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (uiState.isFeedbackError) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            ) { innerPadding ->
                Box(modifier = Modifier.padding(innerPadding)) {
                    LoginScreen(
                        serverUrl = session.serverUrl,
                        isLoading = uiState.isLoading,
                        isTestingConnection = uiState.isTestingConnection,
                        connectionTestMessage = uiState.connectionTestMessage,
                        connectionTestSuccess = uiState.connectionTestSuccess,
                        slides = viewModel.bannerSlides,
                        onLogin = viewModel::loginWithToken,
                        onResendToken = viewModel::resendToken,
                        onRequestExtension = viewModel::requestPerpanjang,
                        onRegister = viewModel::registerRekanan,
                        onSaveServerUrl = { url -> viewModel.saveServerUrl(url, testFirst = true) },
                        onClearConnectionTest = viewModel::clearConnectionTest
                    )
                }
            }
            return@ArsipMaproTheme
        }

        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

        val docActionBadge = uiState.missingCount + uiState.revisionCount
        val unreadNotifCount = notifications.count { !it.isRead }

        val destinations = listOf(
            NavDestinationItem(
                route = Routes.HOME,
                label = "Beranda",
                selectedIcon = Icons.Filled.Home,
                unselectedIcon = Icons.Outlined.Home
            ),
            NavDestinationItem(
                route = Routes.DOCUMENTS,
                label = "Dokumen",
                selectedIcon = Icons.Filled.Description,
                unselectedIcon = Icons.Outlined.Description,
                badgeCount = docActionBadge
            ),
            NavDestinationItem(
                route = Routes.DISBURSEMENT,
                label = "Pencairan",
                selectedIcon = Icons.Filled.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet
            ),
            NavDestinationItem(
                route = Routes.NOTIFICATIONS,
                label = "Notifikasi",
                selectedIcon = Icons.Filled.Notifications,
                unselectedIcon = Icons.Outlined.Notifications,
                badgeCount = unreadNotifCount
            ),
            NavDestinationItem(
                route = Routes.PROFILE,
                label = "Profil",
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person
            )
        )

        val navigateToTab: (String) -> Unit = { route ->
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        val launchUploadPicker: (String) -> Unit = { syaratId ->
            pendingUploadSyaratId = syaratId
            openDocumentLauncher.launch(
                arrayOf(
                    "application/pdf",
                    "image/*",
                    "application/msword",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                )
            )
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 700.dp

            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                                    contentDescription = "Logo ARSIP-MAPRO",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "ARSIP-MAPRO",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { viewModel.refreshDashboard(context) },
                                enabled = !uiState.isSyncing,
                                modifier = Modifier.testTag("topbar_refresh_button")
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = "Segarkan data"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                            badgeCount = dest.badgeCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                },
                snackbarHost = {
                    SnackbarHost(hostState = snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = if (uiState.isFeedbackError) extColors.danger else MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = if (uiState.isFeedbackError) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            destinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(dest.route) },
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = dest.label,
                                            badgeCount = dest.badgeCount
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag("rail_${dest.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                session = session,
                                profile = profile,
                                uiState = uiState,
                                notifications = notifications,
                                slides = viewModel.bannerSlides,
                                onRefresh = { viewModel.refreshDashboard(context) },
                                onNavigateToDocuments = { filter ->
                                    docFilterKey = filter
                                    navigateToTab(Routes.DOCUMENTS)
                                },
                                onNavigateToNotifications = { navigateToTab(Routes.NOTIFICATIONS) },
                                onNavigateToProfile = { navigateToTab(Routes.PROFILE) },
                                onUploadClick = launchUploadPicker,
                                onMissingWa = {
                                    viewModel.showError("Nomor WhatsApp admin belum tersedia.")
                                }
                            )
                        }

                        composable(Routes.DOCUMENTS) {
                            DocumentsScreen(
                                uiState = uiState,
                                initialFilter = docFilterKey,
                                onUploadClick = launchUploadPicker,
                                onRequestReupload = viewModel::requestReupload
                            )
                        }

                        composable(Routes.DISBURSEMENT) {
                            DisbursementScreen(
                                uiState = uiState,
                                onSavePlan = viewModel::savePencairanPlan,
                                onDeletePlan = viewModel::deletePencairanPlan,
                                onDownloadSp2d = viewModel::prepareSp2dDownload
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = notifications,
                                onMarkRead = viewModel::markNotificationRead,
                                onMarkAllRead = viewModel::markAllNotificationsRead,
                                onOpenDocumentUpload = { syaratId ->
                                    docFilterKey = "SEMUA"
                                    navigateToTab(Routes.DOCUMENTS)
                                    launchUploadPicker(syaratId)
                                }
                            )
                        }

                        composable(Routes.PROFILE) {
                            ProfileScreen(
                                session = session,
                                profile = profile,
                                uiState = uiState,
                                onSaveProfile = viewModel::saveProfile,
                                onSaveAvatarUri = viewModel::saveAvatarUri,
                                onSaveThemeMode = viewModel::saveThemeMode,
                                onSaveNotificationPrefs = viewModel::saveNotificationPrefs,
                                onSaveServerUrl = { url -> viewModel.saveServerUrl(url, testFirst = true) },
                                onClearConnectionTest = viewModel::clearConnectionTest,
                                onLogout = viewModel::logout,
                                onShowMessage = viewModel::showError
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    contentDescription: String,
    badgeCount: Int
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (badgeCount > 99) "99+" else badgeCount.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    } else {
        Icon(imageVector = icon, contentDescription = contentDescription)
    }
}
