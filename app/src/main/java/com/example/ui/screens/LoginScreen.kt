package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BannerSlide
import com.example.ui.components.BannerCarousel
import com.example.ui.components.ServerConfigBottomSheet
import com.example.ui.components.formatRupiah
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalArsipColors
import com.example.ui.theme.SkyCyan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    serverUrl: String,
    isLoading: Boolean,
    isTestingConnection: Boolean,
    connectionTestMessage: String?,
    connectionTestSuccess: Boolean?,
    slides: List<BannerSlide>,
    onLogin: (email: String, token: String) -> Unit,
    onResendToken: (email: String) -> Unit,
    onRequestExtension: (email: String, token: String) -> Unit,
    onRegister: (
        nama: String,
        noKontrak: String,
        email: String,
        wa: String,
        noSpmk: String,
        mulai: String,
        akhir: String,
        jenis: String,
        nilai: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onSaveServerUrl: (String) -> Unit,
    onClearConnectionTest: () -> Unit
) {
    val colors = LocalArsipColors.current
    var selectedTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Masuk, 1 = Daftar
    var showServerSheet by remember { mutableStateOf(false) }

    // Login fields
    var loginEmail by rememberSaveable { mutableStateOf("") }
    var loginToken by rememberSaveable { mutableStateOf("") }
    var tokenVisible by rememberSaveable { mutableStateOf(false) }

    // Register fields
    var regNama by rememberSaveable { mutableStateOf("") }
    var regKontrak by rememberSaveable { mutableStateOf("") }
    var regEmail by rememberSaveable { mutableStateOf("") }
    var regSpmk by rememberSaveable { mutableStateOf("") }
    var regWa by rememberSaveable { mutableStateOf("") }
    var regMulai by rememberSaveable { mutableStateOf("") }
    var regAkhir by rememberSaveable { mutableStateOf("") }
    var regJenis by rememberSaveable { mutableStateOf("Jasa Konstruksi") }
    var regNilai by rememberSaveable { mutableStateOf("") }
    var jenisExpanded by remember { mutableStateOf(false) }

    val serverConnected = serverUrl.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 600.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header Brand + Server Status Chip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_app_icon_fg),
                            contentDescription = "Logo ARSIP-MAPRO",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Column {
                            Text(
                                text = "ARSIP-MAPRO",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Portal Informasi Rekanan",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        onClick = {
                            onClearConnectionTest()
                            showServerSheet = true
                        },
                        color = if (serverConnected) colors.verifiedContainer else colors.warningContainer,
                        shape = RoundedCornerShape(99.dp),
                        border = BorderStroke(
                            1.dp,
                            if (serverConnected) colors.verified.copy(alpha = 0.5f)
                            else colors.warning.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.testTag("server_config_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (serverConnected) Icons.Default.CloudDone else Icons.Default.CloudOff,
                                contentDescription = "Atur server",
                                tint = if (serverConnected) colors.verified else colors.warning,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (serverConnected) "Server Terhubung" else "Atur Server",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (serverConnected) colors.verified else colors.warning,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // 5-Image Slide Banner on Login as decorative & informative showcase
                BannerCarousel(slides = slides)

                // Main Auth Card
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = selectedTab == 0,
                                onClick = { selectedTab = 0 },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                modifier = Modifier.testTag("tab_login_rekanan")
                            ) {
                                Text("Masuk Token")
                            }
                            SegmentedButton(
                                selected = selectedTab == 1,
                                onClick = { selectedTab = 1 },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                modifier = Modifier.testTag("tab_register_rekanan")
                            ) {
                                Text("Daftar Rekanan")
                            }
                        }

                        if (selectedTab == 0) {
                            Text(
                                text = "Masuk dengan Token Terdaftar",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Masukkan email perusahaan dan token 6 digit yang telah diaktifkan oleh admin dinas.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = loginEmail,
                                onValueChange = { loginEmail = it },
                                label = { Text("Email Terdaftar") },
                                leadingIcon = {
                                    Icon(Icons.Default.Email, contentDescription = null)
                                },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input")
                            )

                            OutlinedTextField(
                                value = loginToken,
                                onValueChange = { input ->
                                    if (input.length <= 6 && input.all { it.isDigit() }) {
                                        loginToken = input
                                    }
                                },
                                label = { Text("Token Akses (6 Digit)") },
                                leadingIcon = {
                                    Icon(Icons.Default.Key, contentDescription = null)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { tokenVisible = !tokenVisible }) {
                                        Icon(
                                            imageVector = if (tokenVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = if (tokenVisible) "Sembunyikan token" else "Tampilkan token"
                                        )
                                    }
                                },
                                visualTransformation = if (tokenVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMono),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_token_input")
                            )

                            if (!serverConnected) {
                                Surface(
                                    color = colors.warningContainer,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.45f)),
                                    onClick = {
                                        onClearConnectionTest()
                                        showServerSheet = true
                                    }
                                ) {
                                    Text(
                                        text = "URL Web App Apps Script belum diatur. Ketuk di sini untuk menghubungkan ke backend ARSIP-MAPRO Anda.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.warning,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    if (!serverConnected) {
                                        onClearConnectionTest()
                                        showServerSheet = true
                                    } else {
                                        onLogin(loginEmail, loginToken)
                                    }
                                },
                                enabled = !isLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("login_submit_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Memverifikasi...")
                                } else {
                                    Text("Masuk Portal Rekanan")
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onResendToken(loginEmail) },
                                    enabled = !isLoading && serverConnected,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("resend_token_button")
                                ) {
                                    Icon(
                                        Icons.Default.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Kirim Ulang", maxLines = 1)
                                }

                                OutlinedButton(
                                    onClick = { onRequestExtension(loginEmail, loginToken) },
                                    enabled = !isLoading && serverConnected,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("request_extension_button")
                                ) {
                                    Icon(
                                        Icons.Default.Schedule,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("+14 Hari", maxLines = 1)
                                }
                            }
                        } else {
                            Text(
                                text = "Ajukan Pendaftaran Rekanan",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Pengajuan diperiksa admin. Token 6 digit dikirim ke email setelah disetujui.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedTextField(
                                value = regNama,
                                onValueChange = { regNama = it },
                                label = { Text("Nama Perusahaan (CV / PT)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regKontrak,
                                onValueChange = { regKontrak = it },
                                label = { Text("Nomor Kontrak") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it },
                                label = { Text("Email Perusahaan") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regSpmk,
                                onValueChange = { regSpmk = it },
                                label = { Text("Nomor SPMK") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = regWa,
                                onValueChange = { regWa = it },
                                label = { Text("No. WhatsApp (628...)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = regMulai,
                                    onValueChange = { regMulai = it },
                                    label = { Text("Mulai (YYYY-MM-DD)") },
                                    placeholder = { Text("2026-01-15") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = regAkhir,
                                    onValueChange = { regAkhir = it },
                                    label = { Text("Akhir (YYYY-MM-DD)") },
                                    placeholder = { Text("2026-12-31") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            ExposedDropdownMenuBox(
                                expanded = jenisExpanded,
                                onExpandedChange = { jenisExpanded = !jenisExpanded }
                            ) {
                                OutlinedTextField(
                                    value = regJenis,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Jenis Pekerjaan") },
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded)
                                    },
                                    modifier = Modifier
                                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                        .fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = jenisExpanded,
                                    onDismissRequest = { jenisExpanded = false }
                                ) {
                                    listOf("Jasa Konstruksi", "Jasa Konsultansi").forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                regJenis = option
                                                jenisExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = regNilai,
                                onValueChange = { input ->
                                    if (input.all { it.isDigit() }) regNilai = input
                                },
                                label = { Text("Nilai Kontrak (Rp)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            val nilaiNum = regNilai.toDoubleOrNull() ?: 0.0
                            if (nilaiNum > 0) {
                                val batas = if (regJenis == "Jasa Konstruksi") 400_000_000.0 else 100_000_000.0
                                val bentuk = if (nilaiNum <= batas) "SPK" else "Surat Perjanjian"
                                Text(
                                    text = "${formatRupiah(nilaiNum)} • Bentuk kontrak: $bentuk",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Button(
                                onClick = {
                                    onRegister(
                                        regNama, regKontrak, regEmail, regWa,
                                        regSpmk, regMulai, regAkhir, regJenis, regNilai
                                    ) {
                                        loginEmail = regEmail
                                        selectedTab = 0
                                    }
                                },
                                enabled = !isLoading && serverConnected,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("register_submit_button")
                            ) {
                                Text("Ajukan Pendaftaran")
                            }
                        }
                    }
                }

                TextButton(
                    onClick = {
                        onClearConnectionTest()
                        showServerSheet = true
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text(
                        text = "Konfigurasi Server Apps Script & Panduan Integrasi",
                        color = SkyCyan
                    )
                }
            }
        }
    }

    if (showServerSheet) {
        ServerConfigBottomSheet(
            currentUrl = serverUrl,
            isTesting = isTestingConnection,
            testMessage = connectionTestMessage,
            testSuccess = connectionTestSuccess,
            onSaveAndTest = onSaveServerUrl,
            onDismiss = { showServerSheet = false }
        )
    }
}
