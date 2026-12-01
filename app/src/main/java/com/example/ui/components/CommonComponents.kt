package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentProgressState
import com.example.data.remote.GasApiService
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalArsipColors
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(amount)
}

fun openWhatsApp(context: Context, rawNumber: String, message: String, onMissing: () -> Unit) {
    var digits = rawNumber.filter { it.isDigit() }
    if (digits.startsWith("0")) {
        digits = "62" + digits.drop(1)
    } else if (digits.startsWith("8")) {
        digits = "62$digits"
    }
    if (digits.isBlank()) {
        onMissing()
        return
    }
    val url = "https://wa.me/$digits?text=${Uri.encode(message)}"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }.onFailure { onMissing() }
}

@Composable
fun DocumentStatusBadge(
    state: DocumentProgressState,
    modifier: Modifier = Modifier
) {
    val colors = LocalArsipColors.current
    val (label, fg, bg, icon) = when (state) {
        DocumentProgressState.VERIFIED -> Quad("Terverifikasi", colors.verified, colors.verifiedContainer, Icons.Default.CheckCircle)
        DocumentProgressState.PENDING_REVIEW -> Quad("Menunggu Verifikasi", colors.pending, colors.pendingContainer, Icons.Default.HourglassTop)
        DocumentProgressState.REVISION_NEEDED -> Quad("Perlu Revisi", colors.warning, colors.warningContainer, Icons.Default.WarningAmber)
        DocumentProgressState.INCOMPLETE -> Quad("Belum Lengkap", colors.danger, colors.dangerContainer, Icons.Default.ErrorOutline)
        DocumentProgressState.NOT_UPLOADED -> Quad("Belum Diunggah", colors.danger, colors.dangerContainer, Icons.Default.UploadFile)
        DocumentProgressState.NOT_REQUIRED -> Quad("Tidak Diperlukan", MaterialTheme.colorScheme.onSurfaceVariant, MaterialTheme.colorScheme.surfaceVariant, Icons.Default.CheckCircle)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(99.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServerConfigBottomSheet(
    currentUrl: String,
    isTesting: Boolean,
    testMessage: String?,
    testSuccess: Boolean?,
    onSaveAndTest: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var urlInput by remember(currentUrl) { mutableStateOf(currentUrl) }
    var showSnippet by remember { mutableStateOf(false) }
    var copiedMessage by remember { mutableStateOf(false) }
    val colors = LocalArsipColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Koneksi Server ARSIP-MAPRO",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Tempel URL Web App Google Apps Script (/exec) yang sudah di-deploy dengan fungsi doPost(e) agar aplikasi terhubung ke Google Sheets Anda.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                label = { Text("URL Web App Apps Script") },
                placeholder = { Text("https://script.google.com/macros/s/.../exec") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("server_url_input")
            )

            if (testMessage != null) {
                val fg = if (testSuccess == true) colors.verified else colors.danger
                val bg = if (testSuccess == true) colors.verifiedContainer else colors.dangerContainer
                Surface(
                    color = bg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, fg.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = testMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = fg,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = { onSaveAndTest(urlInput) },
                enabled = !isTesting,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_test_server_button")
            ) {
                if (isTesting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Menguji Koneksi...")
                } else {
                    Text("Simpan & Uji Koneksi")
                }
            }

            OutlinedButton(
                onClick = { showSnippet = !showSnippet },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (showSnippet) "Sembunyikan Skrip Bridge doPost(e)" else "Lihat Skrip Bridge doPost(e) untuk Code.gs")
            }

            if (showSnippet) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tempel di bagian bawah Code.gs:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = {
                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cm.setPrimaryClip(ClipData.newPlainText("doPost", GasApiService.GAS_DOPOST_BRIDGE))
                                    copiedMessage = true
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "Salin skrip",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (copiedMessage) "Tersalin" else "Salin")
                            }
                        }
                        Text(
                            text = GasApiService.GAS_DOPOST_BRIDGE,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LogoutSecurityDialog(
    adminWa: String,
    onConfirmLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalArsipColors.current

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Security,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        title = { Text("Keluar dari ARSIP-MAPRO?") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pengingat keamanan akun rekanan:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "• Jaga kerahasiaan token akses 6 digit Anda.\n• Simpan salinan dokumen kontrak asli Anda secara mandiri.\n• Token berlaku sesuai masa kontrak dan dapat diperpanjang 14 hari atas persetujuan admin.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (adminWa.isNotBlank()) {
                    TextButton(
                        onClick = {
                            openWhatsApp(
                                context,
                                adminWa,
                                "Halo admin, saya ingin menanyakan terkait akun rekanan ARSIP-MAPRO."
                            ) {}
                        }
                    ) {
                        Text("Hubungi Admin via WhatsApp")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                colors = ButtonDefaults.buttonColors(containerColor = colors.danger)
            ) {
                Text("Ya, Keluar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}

private data class Quad(
    val label: String,
    val fg: Color,
    val bg: Color,
    val icon: ImageVector
)
