package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DocumentProgressState
import com.example.ui.theme.LocalArsipColors
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"))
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

@Composable
fun ColoredIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 38.dp,
    iconSize: androidx.compose.ui.unit.Dp = 20.dp,
    cornerRadius: androidx.compose.ui.unit.Dp = 12.dp,
    containerAlpha: Float = 0.16f,
    contentDescription: String? = null
) {
    Surface(
        color = tint.copy(alpha = containerAlpha),
        shape = RoundedCornerShape(cornerRadius),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
        modifier = modifier.size(size)
    ) {
        androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

