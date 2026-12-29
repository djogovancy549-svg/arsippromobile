package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Menu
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
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.ColoredIconBadge
import com.example.ui.components.LogoutSecurityDialog
import com.example.ui.components.openWhatsApp
import com.example.ui.screens.CoverScreen
import com.example.ui.screens.DisbursementScreen
import com.example.ui.screens.DocumentsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGreenWa
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.AccentRose
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.ArsipMaproTheme
import com.example.ui.theme.LocalArsipColors
import com.example.ui.theme.NavyMidnight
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
    val drawerLabel: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentColor: Color,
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

    var showCover by rememberSaveable { mutableStateOf(true) }
    var pendingUploadSyaratId by remember { mutableStateOf<String?>(null) }
    var docFilterKey by remember { mutableStateOf("SEMUA") }
    var showDrawerLogoutDialog by remember { mutableStateOf(false) }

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

        val screenStage = when {
            showCover -> "cover"
            !session.isLoggedIn -> "login"
            else -> "dashboard"
        }

        AnimatedContent(
            targetState = screenStage,
            transitionSpec = {
                fadeIn(animationSpec = tween(260)) togetherWith fadeOut(animationSpec = tween(200))
            },
            label = "appStage"
        ) { stage ->
            when (stage) {
                "cover" -> {
                    CoverScreen(
                        isLoggedIn = session.isLoggedIn,
                        companyName = uiState.activePaket?.nama?.takeIf { it.isNotBlank() }
                            ?: profile.companyName.ifBlank { session.companyName },
                        publicRecap = uiState.publicRecap,
                        onEnter = { showCover = false }
                    )
                }

                "login" -> {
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
                                isLoading = uiState.isLoading,
                                slides = viewModel.bannerSlides,
                                publicRecap = uiState.publicRecap,
                                isRecapLoading = uiState.isRecapLoading,
                                recapError = uiState.recapError,
                                onRefreshRecap = viewModel::refreshPublicRecap,
                                onLogin = viewModel::loginWithToken,
                                onResendToken = viewModel::resendToken,
                                onRequestExtension = viewModel::requestPerpanjang,
                                onRegister = viewModel::registerRekanan,
                                onBackToCover = { showCover = true }
                            )
                        }
                    }
                }

                else -> {
                    val navController = rememberNavController()
                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route ?: Routes.HOME

                    val docActionBadge = uiState.missingCount + uiState.revisionCount
                    val unreadNotifCount = notifications.count { !it.isRead }

                    val destinations = listOf(
                        NavDestinationItem(
                            route = Routes.HOME,
                            label = "Beranda",
                            drawerLabel = "Beranda Utama",
                            selectedIcon = Icons.Filled.Home,
                            unselectedIcon = Icons.Outlined.Home,
                            accentColor = AccentCyan
                        ),
                        NavDestinationItem(
                            route = Routes.DOCUMENTS,
                            label = "Dokumen",
                            drawerLabel = "Dokumen Kontrak",
                            selectedIcon = Icons.Filled.Description,
                            unselectedIcon = Icons.Outlined.Description,
                            accentColor = AccentEmerald,
                            badgeCount = docActionBadge
                        ),
                        NavDestinationItem(
                            route = Routes.DISBURSEMENT,
                            label = "Pencairan",
                            drawerLabel = "Pencairan & SP2D",
                            selectedIcon = Icons.Filled.AccountBalanceWallet,
                            unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                            accentColor = AccentAmber
                        ),
                        NavDestinationItem(
                            route = Routes.NOTIFICATIONS,
                            label = "Notifikasi",
                            drawerLabel = "Notifikasi & Revisi",
                            selectedIcon = Icons.Filled.Notifications,
                            unselectedIcon = Icons.Outlined.Notifications,
                            accentColor = AccentRose,
                            badgeCount = unreadNotifCount
                        ),
                        NavDestinationItem(
                            route = Routes.PROFILE,
                            label = "Profil",
                            drawerLabel = "Profil Rekanan",
                            selectedIcon = Icons.Filled.Person,
                            unselectedIcon = Icons.Outlined.Person,
                            accentColor = AccentViolet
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

                    val companyDisplay = uiState.activePaket?.nama?.takeIf { it.isNotBlank() }
                        ?: profile.companyName.ifBlank { session.companyName.ifBlank { "Rekanan Terdaftar" } }
                    val activePaketLabel = uiState.activePaket?.displayTitle.orEmpty()

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet(
                                drawerContainerColor = MaterialTheme.colorScheme.surface,
                                modifier = Modifier
                                    .width(304.dp)
                                    .testTag("navigation_drawer")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    // Branded Drawer Header using user engineering image
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(172.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.bg_cover_engineering),
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            NavyMidnight.copy(alpha = 0.55f),
                                                            NavyMidnight.copy(alpha = 0.92f)
                                                        )
                                                    )
                                                )
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp),
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                                                    contentDescription = "Logo ARSIP-MAPRO",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                )
                                                Column {
                                                    Text(
                                                        text = "ARSIP-MAPRO",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White
                                                    )
                                                    Text(
                                                        text = "Portal Rekanan",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFBAE6FD)
                                                    )
                                                }
                                            }

                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Text(
                                                    text = companyDisplay,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = session.userEmail,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFCBD9F2),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (activePaketLabel.isNotBlank()) {
                                                    Surface(
                                                        color = AccentAmber.copy(alpha = 0.22f),
                                                        shape = RoundedCornerShape(99.dp),
                                                        border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f)),
                                                        modifier = Modifier.clickable {
                                                            scope.launch { drawerState.close() }
                                                            navigateToTab(Routes.HOME)
                                                        }
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Default.Inventory2,
                                                                contentDescription = null,
                                                                tint = Color(0xFFFDE68A),
                                                                modifier = Modifier.size(13.dp)
                                                            )
                                                            Text(
                                                                text = activePaketLabel,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = Color(0xFFFEF3C7),
                                                                fontWeight = FontWeight.SemiBold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        text = "MENU UTAMA",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                    )

                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        destinations.forEach { dest ->
                                            val selected = currentRoute == dest.route
                                            DrawerColoredItem(
                                                label = dest.drawerLabel,
                                                icon = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                accentColor = dest.accentColor,
                                                selected = selected,
                                                badgeCount = dest.badgeCount,
                                                testTag = "drawer_${dest.route}",
                                                onClick = {
                                                    scope.launch { drawerState.close() }
                                                    navigateToTab(dest.route)
                                                }
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(12.dp))
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 18.dp),
                                        color = extColors.cardBorder
                                    )
                                    Spacer(Modifier.height(10.dp))

                                    Text(
                                        text = "AKSI CEPAT",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                                    )

                                    Column(
                                        modifier = Modifier.padding(horizontal = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        DrawerColoredItem(
                                            label = if (uiState.isSyncing) "Menyinkronkan..." else "Segarkan Data",
                                            icon = Icons.Default.Sync,
                                            accentColor = AccentTeal,
                                            selected = false,
                                            testTag = "drawer_refresh",
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                viewModel.refreshDashboard(context)
                                            }
                                        )
                                        DrawerColoredItem(
                                            label = "Lihat Laman Cover",
                                            icon = Icons.Default.AutoAwesome,
                                            accentColor = AccentIndigo,
                                            selected = false,
                                            testTag = "drawer_cover",
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                showCover = true
                                            }
                                        )
                                        DrawerColoredItem(
                                            label = "WhatsApp Admin",
                                            icon = Icons.AutoMirrored.Filled.Chat,
                                            accentColor = AccentGreenWa,
                                            selected = false,
                                            testTag = "drawer_whatsapp",
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                openWhatsApp(
                                                    context = context,
                                                    rawNumber = session.adminWa,
                                                    message = "Halo admin ARSIP-MAPRO, saya dari $companyDisplay ingin mengonfirmasi dokumen kontrak.",
                                                    onMissing = { viewModel.showError("Nomor WhatsApp admin belum tersedia.") }
                                                )
                                            }
                                        )
                                        DrawerColoredItem(
                                            label = "Keluar Akun",
                                            icon = Icons.AutoMirrored.Filled.Logout,
                                            accentColor = extColors.danger,
                                            selected = false,
                                            testTag = "drawer_logout",
                                            onClick = {
                                                scope.launch { drawerState.close() }
                                                showDrawerLogoutDialog = true
                                            }
                                        )
                                    }

                                    Spacer(Modifier.height(20.dp))
                                }
                            }
                        }
                    ) {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useNavigationRail = maxWidth >= 700.dp

                            Scaffold(
                                topBar = {
                                    TopAppBar(
                                        navigationIcon = {
                                            IconButton(
                                                onClick = { scope.launch { drawerState.open() } },
                                                modifier = Modifier.testTag("topbar_menu_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Menu,
                                                    contentDescription = "Buka panel bilah samping",
                                                    tint = AccentCyan
                                                )
                                            }
                                        },
                                        title = {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Image(
                                                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                                                    contentDescription = "Logo ARSIP-MAPRO",
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                )
                                                Spacer(Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = "ARSIP-MAPRO",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (activePaketLabel.isNotBlank()) {
                                                        Text(
                                                            text = activePaketLabel,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = AccentAmber,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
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
                                                        contentDescription = "Segarkan data",
                                                        tint = AccentTeal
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
                                                    colors = NavigationBarItemDefaults.colors(
                                                        selectedIconColor = dest.accentColor,
                                                        selectedTextColor = dest.accentColor,
                                                        indicatorColor = dest.accentColor.copy(alpha = 0.16f),
                                                        unselectedIconColor = dest.accentColor.copy(alpha = 0.7f),
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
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
                                                    colors = NavigationRailItemDefaults.colors(
                                                        selectedIconColor = dest.accentColor,
                                                        selectedTextColor = dest.accentColor,
                                                        indicatorColor = dest.accentColor.copy(alpha = 0.16f),
                                                        unselectedIconColor = dest.accentColor.copy(alpha = 0.7f),
                                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                                    ),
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
                                                onSwitchPaket = viewModel::switchPaket,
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
                                                onRequestReupload = viewModel::requestReupload,
                                                onOpenChecklistPrint = viewModel::loadChecklistPrintData,
                                                onDismissChecklistPrint = viewModel::clearChecklistPrintData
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
                                                activePaket = uiState.activePaket,
                                                isSaving = uiState.isLoading,
                                                onSaveProfile = viewModel::saveProfile,
                                                onSaveAvatarUri = viewModel::saveAvatarUri,
                                                onSaveThemeMode = viewModel::saveThemeMode,
                                                onSaveNotificationPrefs = viewModel::saveNotificationPrefs,
                                                onLogout = viewModel::logout,
                                                onShowMessage = viewModel::showError
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (showDrawerLogoutDialog) {
                        LogoutSecurityDialog(
                            adminWa = session.adminWa,
                            onConfirmLogout = {
                                showDrawerLogoutDialog = false
                                viewModel.logout()
                            },
                            onDismiss = { showDrawerLogoutDialog = false }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerColoredItem(
    label: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    badgeCount: Int = 0,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) accentColor.copy(alpha = 0.16f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ColoredIconBadge(
                icon = icon,
                tint = accentColor,
                size = 36.dp,
                iconSize = 19.dp,
                cornerRadius = 11.dp,
                containerAlpha = if (selected) 0.25f else 0.14f
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount > 0) {
                Surface(
                    color = accentColor,
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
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
