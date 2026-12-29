package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.UserSessionPrefs
import com.example.data.model.BannerSlide
import com.example.data.model.DocumentChecklistRow
import com.example.data.model.DocumentProgressState
import com.example.data.model.PaketInfo
import com.example.data.model.PartnerNotification
import com.example.data.model.PartnerProfile
import com.example.ui.MainUiState
import com.example.ui.components.BannerCarousel
import com.example.ui.components.ColoredIconBadge
import com.example.ui.components.DocumentStatusBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGreenWa
import com.example.ui.theme.AccentRose
import com.example.ui.theme.AccentTeal
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.LocalArsipColors
import com.example.ui.theme.SkyCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    session: UserSessionPrefs,
    profile: PartnerProfile,
    uiState: MainUiState,
    notifications: List<PartnerNotification>,
    slides: List<BannerSlide>,
    onRefresh: () -> Unit,
    onSwitchPaket: (paketKey: String) -> Unit,
    onNavigateToDocuments: (initialFilter: String) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onUploadClick: (syaratId: String) -> Unit,
    onMissingWa: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalArsipColors.current
    var showPaketSheet by remember { mutableStateOf(false) }
    val animatedProgress by animateFloatAsState(
        targetValue = uiState.completionPercent / 100f,
        label = "docProgress"
    )
    val actionRows = uiState.checklistRows.filter { it.needsPartnerAction }
    val recentNotifications = notifications.take(3)
    val activePaket = uiState.activePaket
    val displayCompany = activePaket?.nama?.takeIf { it.isNotBlank() }
        ?: profile.companyName.ifBlank { session.companyName.ifBlank { "Rekanan Terdaftar" } }
    val displayPaketName = activePaket?.paket?.takeIf { it.isNotBlank() } ?: profile.paketName
    val displayDirektur = activePaket?.direktur?.takeIf { it.isNotBlank() } ?: profile.picName
    val displayContract = activePaket?.noKontrak?.takeIf { it.isNotBlank() } ?: profile.contractNumber

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("home_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. 5-Image Slide Banner
        item {
            BannerCarousel(slides = slides)
        }

        // 1b. Multi-Paket Switcher (PAKET.gs)
        if (uiState.paketList.isNotEmpty()) {
            item {
                PaketSwitcherCard(
                    paketList = uiState.paketList,
                    activePaket = activePaket,
                    isSwitching = uiState.isSwitchingPaket,
                    onClick = { showPaketSheet = true }
                )
            }
        }

        // 2. Hero Completion & Contract Status Card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(colors.heroGradientStart, colors.heroGradientEnd)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayCompany,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = buildString {
                                        if (displayPaketName.isNotBlank()) {
                                            append(displayPaketName)
                                        } else {
                                            append(session.userEmail)
                                        }
                                        if (displayContract.isNotBlank()) {
                                            append(" • Kontrak $displayContract")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFC4DBFF),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (displayDirektur.isNotBlank()) {
                                    Text(
                                        text = "Direktur / PIC: $displayDirektur",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF9FB9E8),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            if (session.tokenExpiry.isNotBlank()) {
                                StatusPill(
                                    text = "Token s.d. ${session.tokenExpiry}",
                                    color = SkyCyan,
                                    containerColor = SkyCyan.copy(alpha = 0.14f)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(68.dp)
                            ) {
                                CircularProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier.fillMaxSize(),
                                    color = if (uiState.completionPercent == 100) colors.verified else SkyCyan,
                                    trackColor = Color.White.copy(alpha = 0.14f),
                                    strokeWidth = 7.dp
                                )
                                Text(
                                    text = "${uiState.completionPercent}%",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Kelengkapan Dokumen Wajib",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "${uiState.verifiedMandatoryCount} dari ${uiState.mandatoryRows.size} dokumen wajib terverifikasi",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFC4DBFF)
                                )
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    color = if (uiState.completionPercent == 100) colors.verified else SkyCyan,
                                    trackColor = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(7.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                            }
                        }

                        if (session.lastSyncTime.isNotBlank()) {
                            Text(
                                text = "Sinkronisasi terakhir: ${session.lastSyncTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF9FB9E8)
                            )
                        }
                    }
                }
            }
        }

        // 3. Actionable KPI Counters
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KpiStatusTile(
                    count = uiState.missingCount,
                    label = "Belum Upload",
                    accentColor = colors.danger,
                    bgColor = colors.dangerContainer,
                    onClick = { onNavigateToDocuments("BELUM_UPLOAD") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_missing_docs")
                )
                KpiStatusTile(
                    count = uiState.revisionCount,
                    label = "Perlu Revisi",
                    accentColor = colors.warning,
                    bgColor = colors.warningContainer,
                    onClick = { onNavigateToDocuments("REVISI") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_revision_docs")
                )
                KpiStatusTile(
                    count = uiState.pendingReviewCount,
                    label = "Menunggu Cek",
                    accentColor = colors.pending,
                    bgColor = colors.pendingContainer,
                    onClick = { onNavigateToDocuments("MENUNGGU") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("kpi_pending_docs")
                )
            }
        }

        // 4. Quick Action Bar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onRefresh,
                    enabled = !uiState.isSyncing,
                    border = BorderStroke(1.dp, AccentTeal.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_refresh_button")
                ) {
                    if (uiState.isSyncing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = AccentTeal
                        )
                    } else {
                        Icon(
                            Icons.Default.CloudSync,
                            contentDescription = null,
                            tint = AccentTeal,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text("Segarkan", maxLines = 1, color = AccentTeal)
                }

                Button(
                    onClick = {
                        openWhatsApp(
                            context = context,
                            rawNumber = session.adminWa,
                            message = "Halo admin ARSIP-MAPRO, saya dari $displayCompany ingin mengonfirmasi kelengkapan dokumen kontrak.",
                            onMissing = onMissingWa
                        )
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentGreenWa,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("home_whatsapp_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("WA Admin", maxLines = 1)
                }
            }
        }

        // 5. Missing & Revision Documents Immediate Action List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    ColoredIconBadge(
                        icon = Icons.Default.UploadFile,
                        tint = AccentEmerald,
                        size = 32.dp,
                        iconSize = 17.dp,
                        cornerRadius = 10.dp
                    )
                    Text(
                        text = "Dokumen Perlu Tindakan (${actionRows.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(onClick = { onNavigateToDocuments("SEMUA") }) {
                    Text("Lihat Semua")
                }
            }
        }

        if (actionRows.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, colors.verified.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = colors.verified,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = if (uiState.checklistRows.isEmpty()) {
                                    "Belum ada data dokumen tersinkron"
                                } else {
                                    "Semua dokumen sudah diunggah!"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (uiState.checklistRows.isEmpty()) {
                                    "Ketuk Segarkan untuk memuat daftar persyaratan dari server."
                                } else {
                                    "Pantau status verifikasi dan notifikasi catatan admin secara berkala."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        } else {
            items(actionRows.take(5), key = { it.syarat.id }) { row ->
                UrgentDocumentCard(
                    row = row,
                    onUploadClick = { onUploadClick(row.syarat.id) }
                )
            }
        }

        // 6. Recent Notifications Preview
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ColoredIconBadge(
                        icon = Icons.Default.NotificationsActive,
                        tint = AccentRose,
                        size = 32.dp,
                        iconSize = 17.dp,
                        cornerRadius = 10.dp
                    )
                    Text(
                        text = "Notifikasi Terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                TextButton(onClick = onNavigateToNotifications) {
                    Text("Semua Notifikasi")
                }
            }
        }

        if (recentNotifications.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum ada notifikasi terbaru dari admin.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(recentNotifications, key = { it.id }) { notif ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        1.dp,
                        if (!notif.isRead) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else colors.cardBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToNotifications() }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (!notif.isRead) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                }
                                Text(
                                    text = notif.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = notif.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = notif.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 7. Profile Prompt Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                border = BorderStroke(1.dp, colors.cardBorder),
                onClick = onNavigateToProfile,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ColoredIconBadge(
                        icon = Icons.Default.ManageAccounts,
                        tint = AccentViolet,
                        size = 40.dp,
                        iconSize = 21.dp,
                        cornerRadius = 12.dp
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pengaturan Profil Rekanan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (profile.picName.isBlank()) {
                                "Lengkapi nama PIC, foto profil, nomor kontrak, dan preferensi notifikasi."
                            } else {
                                "PIC: ${profile.picName} • Ketuk untuk mengubah profil & tema"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "Atur",
                        style = MaterialTheme.typography.labelLarge,
                        color = AccentViolet,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    if (showPaketSheet) {
        ModalBottomSheet(onDismissRequest = { showPaketSheet = false }) {
            PaketSelectionSheet(
                paketList = uiState.paketList,
                activeKey = uiState.activePaketKey,
                onSelect = { key ->
                    showPaketSheet = false
                    onSwitchPaket(key)
                }
            )
        }
    }
}

@Composable
private fun PaketSwitcherCard(
    paketList: List<PaketInfo>,
    activePaket: PaketInfo?,
    isSwitching: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalArsipColors.current
    Surface(
        onClick = onClick,
        enabled = !isSwitching,
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, AccentAmber.copy(alpha = 0.5f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("paket_switcher_card")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isSwitching) {
                Surface(
                    color = AccentAmber.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = AccentAmber
                        )
                    }
                }
            } else {
                ColoredIconBadge(
                    icon = Icons.Default.Inventory2,
                    tint = AccentAmber,
                    size = 40.dp,
                    iconSize = 20.dp,
                    cornerRadius = 12.dp
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (paketList.size > 1) {
                        "Paket Aktif (${paketList.size} paket terdaftar)"
                    } else {
                        "Paket Aktif"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = AccentAmber,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = activePaket?.displayTitle ?: "Pilih paket",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = buildString {
                    if (!activePaket?.noKontrak.isNullOrBlank()) append(activePaket.noKontrak)
                    if (!activePaket?.direktur.isNullOrBlank()) {
                        if (isNotEmpty()) append(" • ")
                        append(activePaket.direktur)
                    }
                }
                if (meta.isNotBlank()) {
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                color = colors.pendingContainer,
                shape = RoundedCornerShape(99.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = null,
                        tint = colors.pending,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Ganti",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.pending,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun PaketSelectionSheet(
    paketList: List<PaketInfo>,
    activeKey: String,
    onSelect: (String) -> Unit
) {
    val colors = LocalArsipColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "Pilih Paket Proyek",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Satu akun perusahaan dapat mengelola beberapa paket kontrak. Hanya paket berstatus Aktif yang dapat dipilih.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        paketList.forEach { paket ->
            val selected = paket.key == activeKey
            val enabled = paket.isActive
            Surface(
                onClick = { onSelect(paket.key) },
                enabled = enabled,
                shape = RoundedCornerShape(14.dp),
                color = when {
                    selected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (enabled) 0.45f else 0.25f)
                },
                border = BorderStroke(
                    width = if (selected) 1.5.dp else 1.dp,
                    color = if (selected) MaterialTheme.colorScheme.primary else colors.cardBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("paket_option_${paket.key}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = paket.displayTitle,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        val detail = buildString {
                            if (paket.noKontrak.isNotBlank()) append("Kontrak: ${paket.noKontrak}")
                            if (paket.direktur.isNotBlank()) {
                                if (isNotEmpty()) append(" • ")
                                append("Dir: ${paket.direktur}")
                            }
                        }
                        if (detail.isNotBlank()) {
                            Text(
                                text = detail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    when {
                        selected -> Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Paket aktif",
                            tint = colors.verified
                        )
                        !enabled -> StatusPill(
                            text = paket.status.ifBlank { "Nonaktif" },
                            color = colors.warning,
                            containerColor = colors.warningContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiStatusTile(
    count: Int,
    label: String,
    accentColor: Color,
    bgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        color = bgColor,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun UrgentDocumentCard(
    row: DocumentChecklistRow,
    onUploadClick: () -> Unit
) {
    val colors = LocalArsipColors.current
    val isMissing = row.state == DocumentProgressState.NOT_UPLOADED

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = if (isMissing) colors.dangerContainer else colors.warningContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isMissing) Icons.Default.ErrorOutline else Icons.Default.WarningAmber,
                        contentDescription = null,
                        tint = if (isMissing) colors.danger else colors.warning
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "${row.syarat.nama}${if (row.syarat.isWajib) " *" else ""}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.syarat.tahap,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    DocumentStatusBadge(state = row.state)
                }
                val docCatatan = row.doc?.catatan
                if (!docCatatan.isNullOrBlank()) {
                    Text(
                        text = "Catatan: $docCatatan",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warning,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Button(
                onClick = onUploadClick,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier.height(48.dp)
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isMissing) "Unggah" else "Perbaiki")
            }
        }
    }
}
