package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.UserSessionPrefs
import com.example.data.model.PaketInfo
import com.example.data.model.PartnerProfile
import com.example.ui.components.LogoutSecurityDialog
import com.example.ui.components.openWhatsApp
import com.example.ui.theme.LocalArsipColors
import com.example.ui.theme.ThemeMode
import com.example.util.NotificationHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    session: UserSessionPrefs,
    profile: PartnerProfile,
    activePaket: PaketInfo?,
    isSaving: Boolean,
    onSaveProfile: (PartnerProfile) -> Unit,
    onSaveAvatarUri: (String) -> Unit,
    onSaveThemeMode: (ThemeMode) -> Unit,
    onSaveNotificationPrefs: (missing: Boolean, notes: Boolean, token: Boolean) -> Unit,
    onLogout: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val colors = LocalArsipColors.current

    var showEditSheet by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            onSaveAvatarUri(uri.toString())
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted) {
            onShowMessage("Izin notifikasi ditolak. Aktifkan lewat Pengaturan Android jika ingin menerima pengingat.")
        } else {
            onShowMessage("Notifikasi sistem diaktifkan.")
        }
    }

    val companyDisplay = activePaket?.nama?.takeIf { it.isNotBlank() }
        ?: profile.companyName.ifBlank { session.companyName.ifBlank { "Perusahaan Rekanan" } }
    val displayPaketName = profile.paketName.ifBlank { activePaket?.paket.orEmpty() }
    val displayDirektur = profile.picName.ifBlank { activePaket?.direktur.orEmpty() }
    val displayWa = profile.phoneWa.ifBlank { activePaket?.wa.orEmpty() }
    val displayContract = profile.contractNumber.ifBlank { activePaket?.noKontrak.orEmpty() }
    val displayAddress = profile.officeAddress.ifBlank { activePaket?.alamat.orEmpty() }
    val displayNpwp = profile.npwp.ifBlank { activePaket?.npwp.orEmpty() }
    val initials = companyDisplay
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "RM" }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("profile_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card with Editable Avatar & Info
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clickable {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("profile_avatar_picker")
                    ) {
                        if (profile.avatarUri.isNotBlank()) {
                            AsyncImage(
                                model = profile.avatarUri,
                                contentDescription = "Foto profil perusahaan",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            )
                        } else {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    text = initials,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(30.dp)
                                .align(Alignment.BottomEnd)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "Ubah foto profil",
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = companyDisplay,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = session.userEmail,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (session.tokenExpiry.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Token aktif s.d. ${session.tokenExpiry}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.verified,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { showEditSheet = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Atur Profil Perusahaan & PIC")
                    }
                }
            }
        }

        // Profile Details Summary
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Business,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Identitas Rekanan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    ProfileInfoRow("Nama Paket", displayPaketName.ifBlank { "Belum diatur" })
                    ProfileInfoRow("Direktur / PIC (Paket ini)", displayDirektur.ifBlank { "Belum diatur" })
                    ProfileInfoRow("Jabatan PIC", profile.picRole.ifBlank { "Belum diatur" })
                    ProfileInfoRow("NPWP", displayNpwp.ifBlank { "Belum diatur" })
                    ProfileInfoRow("No. WhatsApp Rekanan", displayWa.ifBlank { "Belum diatur" })
                    ProfileInfoRow("Nomor Kontrak", displayContract.ifBlank { "Belum diatur" })
                    ProfileInfoRow("Nomor SPMK", profile.spmkNumber.ifBlank { "Belum diatur" })
                    ProfileInfoRow("Alamat Perusahaan", displayAddress.ifBlank { "Belum diatur" })
                }
            }
        }

        // Theme Settings
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Palette,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tampilan Aplikasi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        ThemeMode.entries.forEachIndexed { idx, mode ->
                            SegmentedButton(
                                selected = session.themeMode == mode,
                                onClick = { onSaveThemeMode(mode) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = idx,
                                    count = ThemeMode.entries.size
                                )
                            ) {
                                Text(mode.label, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Notification Preferences
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Pengaturan Notifikasi",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val requestNotifPermissionIfNeeded = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificationHelper.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }

                    NotificationSwitchRow(
                        title = "Pengingat Dokumen Belum Upload",
                        subtitle = "Tampilkan peringatan untuk dokumen wajib yang belum diunggah.",
                        checked = session.notifyMissingDocs,
                        onCheckedChange = { checked ->
                            if (checked) requestNotifPermissionIfNeeded()
                            onSaveNotificationPrefs(checked, session.notifyAdminNotes, session.notifyTokenExpiry)
                        }
                    )
                    HorizontalDivider()
                    NotificationSwitchRow(
                        title = "Notifikasi Catatan & Revisi Admin",
                        subtitle = "Pemberitahuan langsung ketika admin mengirim catatan atau status revisi.",
                        checked = session.notifyAdminNotes,
                        onCheckedChange = { checked ->
                            if (checked) requestNotifPermissionIfNeeded()
                            onSaveNotificationPrefs(session.notifyMissingDocs, checked, session.notifyTokenExpiry)
                        }
                    )
                    HorizontalDivider()
                    NotificationSwitchRow(
                        title = "Pengingat Masa Berlaku Token",
                        subtitle = "Info masa aktif token dan pengingat perpanjangan 14 hari.",
                        checked = session.notifyTokenExpiry,
                        onCheckedChange = { checked ->
                            onSaveNotificationPrefs(session.notifyMissingDocs, session.notifyAdminNotes, checked)
                        }
                    )
                }
            }
        }

        // Support & Logout Actions
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (session.adminWa.isNotBlank()) {
                    OutlinedButton(
                        onClick = {
                            openWhatsApp(
                                context,
                                session.adminWa,
                                "Halo admin ARSIP-MAPRO, saya dari $companyDisplay ingin berkonsultasi."
                            ) {
                                onShowMessage("Nomor WhatsApp admin tidak tersedia.")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Hubungi Admin via WhatsApp")
                    }
                }

                Button(
                    onClick = { showLogoutDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.danger),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("logout_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Keluar dari Akun")
                }
            }
        }
    }

    if (showEditSheet) {
        EditProfileBottomSheet(
            initialProfile = profile.copy(
                companyName = companyDisplay,
                paketName = displayPaketName,
                picName = displayDirektur,
                phoneWa = displayWa,
                contractNumber = displayContract,
                officeAddress = displayAddress,
                npwp = displayNpwp
            ),
            isSaving = isSaving,
            onSave = { updated ->
                onSaveProfile(updated)
                showEditSheet = false
            },
            onDismiss = { showEditSheet = false }
        )
    }

    if (showLogoutDialog) {
        LogoutSecurityDialog(
            adminWa = session.adminWa,
            onConfirmLogout = {
                showLogoutDialog = false
                onLogout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1.2f)
        )
    }
}

@Composable
private fun NotificationSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileBottomSheet(
    initialProfile: PartnerProfile,
    isSaving: Boolean,
    onSave: (PartnerProfile) -> Unit,
    onDismiss: () -> Unit
) {
    var paketName by remember { mutableStateOf(initialProfile.paketName) }
    var picName by remember { mutableStateOf(initialProfile.picName) }
    var npwp by remember { mutableStateOf(initialProfile.npwp) }
    var phoneWa by remember { mutableStateOf(initialProfile.phoneWa) }
    var officeAddress by remember { mutableStateOf(initialProfile.officeAddress) }
    var companyName by remember { mutableStateOf(initialProfile.companyName) }
    var picRole by remember { mutableStateOf(initialProfile.picRole) }
    var contractNumber by remember { mutableStateOf(initialProfile.contractNumber) }
    var spmkNumber by remember { mutableStateOf(initialProfile.spmkNumber) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Atur Profil Paket & Rekanan",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Nama paket, direktur, WhatsApp, alamat, dan NPWP otomatis disinkronkan ke server ARSIP-MAPRO.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = paketName,
                onValueChange = { paketName = it },
                label = { Text("Nama Paket") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = picName,
                onValueChange = { picName = it },
                label = { Text("Nama Direktur (Paket ini)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = phoneWa,
                onValueChange = { phoneWa = it },
                label = { Text("No. WhatsApp Aktif") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = npwp,
                onValueChange = { npwp = it },
                label = { Text("NPWP") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = officeAddress,
                onValueChange = { officeAddress = it },
                label = { Text("Alamat Perusahaan") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
            OutlinedTextField(
                value = companyName,
                onValueChange = { companyName = it },
                label = { Text("Nama Perusahaan (CV / PT)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = picRole,
                onValueChange = { picRole = it },
                label = { Text("Jabatan PIC (Lokal)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = contractNumber,
                    onValueChange = { contractNumber = it },
                    label = { Text("No. Kontrak") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = spmkNumber,
                    onValueChange = { spmkNumber = it },
                    label = { Text("No. SPMK") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    onSave(
                        initialProfile.copy(
                            companyName = companyName,
                            paketName = paketName,
                            picName = picName,
                            picRole = picRole,
                            phoneWa = phoneWa,
                            contractNumber = contractNumber,
                            spmkNumber = spmkNumber,
                            officeAddress = officeAddress,
                            npwp = npwp
                        )
                    )
                },
                enabled = !isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_profile_button")
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan & Sinkronkan Profil")
            }
        }
    }
}
