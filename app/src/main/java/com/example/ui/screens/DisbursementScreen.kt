package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.Sp2dTerminItem
import com.example.data.model.TerminItem
import com.example.ui.MainUiState
import com.example.ui.components.ColoredIconBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.formatRupiah
import com.example.ui.theme.AccentAmber
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentIndigo
import com.example.ui.theme.LocalArsipColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisbursementScreen(
    uiState: MainUiState,
    onSavePlan: (id: String?, jenis: String, tanggal: String, uraian: String) -> Unit,
    onDeletePlan: (id: String) -> Unit,
    onDownloadSp2d: (terminId: String) -> Unit
) {
    val colors = LocalArsipColors.current
    var showPlanDialog by remember { mutableStateOf(false) }
    var editingTermin by remember { mutableStateOf<TerminItem?>(null) }

    val sp2dData = uiState.sp2dStatus
    val pencairan = uiState.pencairan
    val dokTotal = sp2dData.dok.total
    val dokOk = sp2dData.dok.ok
    val dokPct = if (dokTotal > 0) dokOk.toFloat() / dokTotal else 1f

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("disbursement_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // SP2D Download Eligibility Card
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            ColoredIconBadge(
                                icon = Icons.Default.AccountBalanceWallet,
                                tint = AccentAmber,
                                size = 40.dp,
                                iconSize = 20.dp,
                                cornerRadius = 12.dp
                            )
                            Column {
                                Text(
                                    text = "Pencairan & Unduh SP2D",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (sp2dData.cekKeu) {
                                        "Unduh SP2D aktif setelah admin mengunggah SP2D, dokumen arsip wajib terverifikasi, dan syarat berkas pencairan terpenuhi."
                                    } else {
                                        "Unduh SP2D aktif setelah admin mengunggah SP2D dan dokumen syarat pembayaran pencairan lengkap."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Dokumen Arsip Wajib Terverifikasi",
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text(
                            text = "$dokOk / $dokTotal",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (dokOk == dokTotal && dokTotal > 0) colors.verified else MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { dokPct },
                        color = if (dokOk == dokTotal && dokTotal > 0) colors.verified else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )

                    Button(
                        onClick = {
                            editingTermin = null
                            showPlanDialog = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_pencairan_plan_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ajukan Rencana Pencairan")
                    }
                }
            }
        }

        // SP2D Status per Termin
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColoredIconBadge(
                    icon = Icons.Default.Download,
                    tint = AccentCyan,
                    size = 30.dp,
                    iconSize = 16.dp,
                    cornerRadius = 9.dp
                )
                Text(
                    text = "Status SP2D Pencairan (${sp2dData.termin.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (sp2dData.termin.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Belum ada data pencairan atau termin yang terdaftar.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(sp2dData.termin, key = { "sp2d_${it.id}" }) { sp2dItem ->
                Sp2dCard(
                    item = sp2dItem,
                    cekKeu = sp2dData.cekKeu,
                    dokOk = dokOk,
                    dokTotal = dokTotal,
                    isLoading = uiState.isLoading,
                    onDownload = { onDownloadSp2d(sp2dItem.id) }
                )
            }
        }

        // Rencana Pencairan & Syarat Berkas Keuangan
        item {
            Spacer(Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ColoredIconBadge(
                    icon = Icons.Default.ReceiptLong,
                    tint = AccentIndigo,
                    size = 30.dp,
                    iconSize = 16.dp,
                    cornerRadius = 9.dp
                )
                Text(
                    text = "Riwayat & Rencana Pencairan (${pencairan.termin.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(pencairan.termin, key = { "plan_${it.id}" }) { termin ->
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
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = termin.termin,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = termin.uraian.ifBlank { "-" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TerminStatusTag(status = termin.status)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (termin.nilai > 0) formatRupiah(termin.nilai) else "Nilai diisi admin",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Tanggal: ${termin.tglAjuan.ifBlank { "-" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (termin.siap && pencairan.syarat.isNotEmpty()) {
                        val needed = pencairan.syarat.filter { termin.ck[it.id] != "NA" }
                        if (needed.isNotEmpty()) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Syarat Berkas Keuangan:",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    needed.forEach { sk ->
                                        val isAda = termin.ck[sk.id] == "Ada"
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isAda) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                                contentDescription = null,
                                                tint = if (isAda) colors.verified else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "${sk.nama}${if (sk.wajib) " *" else ""}",
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else if (!termin.siap) {
                        Text(
                            text = if (sp2dData.cekKeu) {
                                "Menunggu admin mengisi nilai dan syarat berkas."
                            } else {
                                "Menunggu admin memproses nilai dan syarat dokumen pembayaran."
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.warning
                        )
                    }

                    if (termin.status == "Rencana" && !termin.siap) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = {
                                    editingTermin = termin
                                    showPlanDialog = true
                                }
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Ubah rencana")
                            }
                            IconButton(onClick = { onDeletePlan(termin.id) }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Batalkan rencana",
                                    tint = colors.danger
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPlanDialog) {
        val defaultDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        var jenis by remember(editingTermin) { mutableStateOf(editingTermin?.jenis?.ifBlank { "Uang Muka" } ?: "Uang Muka") }
        var tanggal by remember(editingTermin) { mutableStateOf(editingTermin?.tglAjuan?.ifBlank { defaultDate } ?: defaultDate) }
        var uraian by remember(editingTermin) { mutableStateOf(editingTermin?.uraian ?: "") }
        var jenisExpanded by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showPlanDialog = false },
            title = { Text(if (editingTermin != null) "Ubah Rencana Pencairan" else "Rencana Pencairan Baru") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ExposedDropdownMenuBox(
                        expanded = jenisExpanded,
                        onExpandedChange = { jenisExpanded = !jenisExpanded }
                    ) {
                        OutlinedTextField(
                            value = jenis,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Jenis Pencairan") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = jenisExpanded) },
                            modifier = Modifier
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = jenisExpanded,
                            onDismissRequest = { jenisExpanded = false }
                        ) {
                            listOf("Uang Muka", "Termin", "Pelunasan").forEach { opt ->
                                DropdownMenuItem(
                                    text = { Text(opt) },
                                    onClick = {
                                        jenis = opt
                                        jenisExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Perkiraan Tanggal (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uraian,
                        onValueChange = { uraian = it },
                        label = { Text("Keterangan (opsional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePlan(editingTermin?.id, jenis, tanggal, uraian)
                        showPlanDialog = false
                    }
                ) {
                    Text("Kirim ke Admin")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlanDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
private fun Sp2dCard(
    item: Sp2dTerminItem,
    cekKeu: Boolean,
    dokOk: Int,
    dokTotal: Int,
    isLoading: Boolean,
    onDownload: () -> Unit
) {
    val colors = LocalArsipColors.current
    val canDownload = item.ada && item.lengkap

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (canDownload) colors.verified.copy(alpha = 0.5f) else colors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.termin,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = item.uraian,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                TerminStatusTag(status = item.status)
            }

            Text(
                text = buildString {
                    append("Arsip $dokOk/$dokTotal")
                    if (cekKeu) append(" • Berkas Keu ${item.keuOk}/${item.keuTotal}")
                    if (item.ada && item.waktu.isNotBlank()) append(" • Diunggah ${item.waktu}")
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (!item.lengkap && item.alasan.isNotBlank()) {
                Surface(
                    color = colors.warningContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.alasan,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.warning,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            if (canDownload) {
                Button(
                    onClick = onDownload,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Unduh Berkas SP2D")
                }
            } else {
                OutlinedButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(if (item.ada) "Unduh SP2D Terkunci (Syarat Belum Lengkap)" else "SP2D Belum Diunggah Admin")
                }
            }
        }
    }
}

@Composable
private fun TerminStatusTag(status: String) {
    val colors = LocalArsipColors.current
    val (fg, bg) = when (status) {
        "Dibayar" -> colors.verified to colors.verifiedContainer
        "Diverifikasi" -> MaterialTheme.colorScheme.primary to MaterialTheme.colorScheme.primaryContainer
        "Ditolak" -> colors.danger to colors.dangerContainer
        "Rencana" -> colors.warning to colors.warningContainer
        else -> colors.pending to colors.pendingContainer
    }
    StatusPill(text = status.ifBlank { "Diajukan" }, color = fg, containerColor = bg)
}
