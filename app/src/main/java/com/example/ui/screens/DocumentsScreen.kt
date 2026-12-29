package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.BeritaAcaraItem
import com.example.data.model.ChecklistPrintData
import com.example.data.model.DocumentChecklistRow
import com.example.data.model.DocumentProgressState
import com.example.ui.MainUiState
import com.example.ui.components.ColoredIconBadge
import com.example.ui.components.DocumentStatusBadge
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentViolet
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalArsipColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsScreen(
    uiState: MainUiState,
    initialFilter: String,
    onUploadClick: (syaratId: String) -> Unit,
    onRequestReupload: (syaratId: String, reason: String) -> Unit,
    onOpenChecklistPrint: () -> Unit,
    onDismissChecklistPrint: () -> Unit
) {
    val colors = LocalArsipColors.current
    var activeFilter by remember(initialFilter) { mutableStateOf(initialFilter) }
    var searchQuery by remember { mutableStateOf("") }
    var reuploadTarget by remember { mutableStateOf<DocumentChecklistRow?>(null) }
    var reuploadReason by remember { mutableStateOf("") }
    var showBaSheet by remember { mutableStateOf(false) }

    val filters = listOf(
        "SEMUA" to "Semua",
        "BELUM_UPLOAD" to "Belum Upload",
        "REVISI" to "Revisi",
        "MENUNGGU" to "Menunggu",
        "TERVERIFIKASI" to "Terverifikasi",
        "TIDAK_PERLU" to "Tidak Perlu"
    )

    val filteredRows = remember(uiState.checklistRows, activeFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        uiState.checklistRows.filter { row ->
            val matchesFilter = when (activeFilter) {
                "BELUM_UPLOAD" -> row.state == DocumentProgressState.NOT_UPLOADED
                "REVISI" -> row.state == DocumentProgressState.REVISION_NEEDED ||
                    row.state == DocumentProgressState.INCOMPLETE
                "MENUNGGU" -> row.state == DocumentProgressState.PENDING_REVIEW
                "TERVERIFIKASI" -> row.state == DocumentProgressState.VERIFIED
                "TIDAK_PERLU" -> row.state == DocumentProgressState.NOT_REQUIRED
                else -> true
            }
            val matchesQuery = q.isBlank() ||
                row.syarat.nama.lowercase().contains(q) ||
                row.syarat.tahap.lowercase().contains(q)
            matchesFilter && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("documents_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Checklist Summary Header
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
                                icon = Icons.Default.Description,
                                tint = AccentEmerald,
                                size = 40.dp,
                                iconSize = 20.dp,
                                cornerRadius = 12.dp
                            )
                            Column {
                                Text(
                                    text = "Ceklis Dokumen Kontrak",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${uiState.verifiedMandatoryCount}/${uiState.mandatoryRows.size} dokumen wajib terverifikasi (${uiState.completionPercent}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (uiState.beritaAcara.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { showBaSheet = true },
                                border = BorderStroke(1.dp, AccentViolet.copy(alpha = 0.55f)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(
                                    Icons.Default.HistoryEdu,
                                    contentDescription = null,
                                    tint = AccentViolet,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("BA (${uiState.beritaAcara.size})", color = AccentViolet)
                            }
                        }
                    }

                    LinearProgressIndicator(
                        progress = { uiState.completionPercent / 100f },
                        color = if (uiState.completionPercent == 100) colors.verified else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(RoundedCornerShape(99.dp))
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (uiState.ceklistRekStatus.lengkap) Icons.Default.AssignmentTurnedIn else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (uiState.ceklistRekStatus.lengkap) colors.verified else colors.warning,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = if (uiState.ceklistRekStatus.lengkap) {
                                "Seluruh dokumen wajib lengkap (${uiState.ceklistRekStatus.ok}/${uiState.ceklistRekStatus.total}). Ceklist & SP2D siap diakses."
                            } else {
                                "Cetak ceklist aktif setelah seluruh dokumen wajib terverifikasi lengkap (${uiState.ceklistRekStatus.ok}/${uiState.ceklistRekStatus.total})."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenChecklistPrint,
                        enabled = uiState.ceklistRekStatus.lengkap && !uiState.isChecklistPrintLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_checklist_print_button")
                    ) {
                        if (uiState.isChecklistPrintLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Menyusun Ceklist...")
                        } else {
                            Icon(
                                imageVector = if (uiState.ceklistRekStatus.lengkap) Icons.Default.Print else Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                if (uiState.ceklistRekStatus.lengkap) {
                                    "Lihat / Bagikan Ceklist Kelengkapan"
                                } else {
                                    "Ceklist Terkunci (${uiState.ceklistRekStatus.ok}/${uiState.ceklistRekStatus.total})"
                                }
                            )
                        }
                    }
                }
            }
        }

        // Search & Filter Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Cari dokumen atau tahap...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("docs_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { (key, label) ->
                        FilterChip(
                            selected = activeFilter == key,
                            onClick = { activeFilter = key },
                            label = { Text(label) }
                        )
                    }
                }
            }
        }

        if (filteredRows.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, colors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Default.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Tidak ada dokumen pada filter ini",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = "Ubah filter atau tekan Segarkan di Beranda untuk memperbarui daftar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(filteredRows, key = { it.syarat.id }) { row ->
                DocumentRowCard(
                    row = row,
                    isLoading = uiState.isLoading,
                    onUploadClick = { onUploadClick(row.syarat.id) },
                    onRequestReuploadClick = {
                        reuploadTarget = row
                        reuploadReason = ""
                    }
                )
            }
        }
    }

    // Reupload Request Dialog
    reuploadTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { reuploadTarget = null },
            title = { Text("Ajukan Unggah Ulang") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Dokumen \"${target.syarat.nama}\" sudah terverifikasi dan terkunci. Masukkan alasan unggah ulang (dicatat otomatis di Berita Acara).",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = reuploadReason,
                        onValueChange = { reuploadReason = it },
                        label = { Text("Alasan (min. 5 karakter)") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRequestReupload(target.syarat.id, reuploadReason)
                        reuploadTarget = null
                    },
                    enabled = reuploadReason.trim().length >= 5
                ) {
                    Text("Kirim Pengajuan")
                }
            },
            dismissButton = {
                TextButton(onClick = { reuploadTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }

    // Berita Acara Sheet
    if (showBaSheet) {
        ModalBottomSheet(onDismissRequest = { showBaSheet = false }) {
            BeritaAcaraSheetContent(items = uiState.beritaAcara)
        }
    }

    // Checklist Print Preview Sheet (SP2D.gs v2 / statusCeklistRek)
    uiState.checklistPrintData?.let { data ->
        ModalBottomSheet(onDismissRequest = onDismissChecklistPrint) {
            ChecklistPrintSheetContent(data = data)
        }
    }
}

@Composable
private fun DocumentRowCard(
    row: DocumentChecklistRow,
    isLoading: Boolean,
    onUploadClick: () -> Unit,
    onRequestReuploadClick: () -> Unit
) {
    val colors = LocalArsipColors.current
    val doc = row.doc

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, colors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("doc_card_${row.syarat.id}")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.syarat.tahap.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${row.syarat.nama}${if (row.syarat.isWajib) " *" else ""}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.width(8.dp))
                DocumentStatusBadge(state = row.state)
            }

            // Sub-checklist items
            if (row.subItems.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        row.subItems.forEach { (sub, required) ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (required) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = null,
                                    tint = if (required) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (required) sub.nama else "${sub.nama} (tidak diperlukan)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (required) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                    textDecoration = if (required) TextDecoration.None else TextDecoration.LineThrough
                                )
                            }
                        }
                    }
                }
            }

            if (doc != null) {
                Text(
                    text = "Berkas: ${doc.fileName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (doc.catatan.isNotBlank()) {
                    Surface(
                        color = colors.warningContainer,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Catatan Admin: ${doc.catatan}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.warning,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Action area
            if (!row.isRequiredForContract) {
                Text(
                    text = "Tidak perlu diunggah untuk kontrak ini.",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else if (row.state == DocumentProgressState.VERIFIED && row.reuploadStatus != "Disetujui") {
                if (row.reuploadStatus == "Diminta") {
                    OutlinedButton(
                        onClick = {},
                        enabled = false,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Menunggu Persetujuan Unggah Ulang")
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = colors.verified,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Terkunci (Terverifikasi)",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.verified
                            )
                        }
                        OutlinedButton(
                            onClick = onRequestReuploadClick,
                            enabled = !isLoading,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Ajukan Unggah Ulang")
                        }
                    }
                }
            } else {
                Button(
                    onClick = onUploadClick,
                    enabled = !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upload_doc_${row.syarat.id}")
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when {
                            doc != null && row.reuploadStatus == "Disetujui" -> "Unggah Pengganti (Diizinkan Admin)"
                            doc != null -> "Unggah Ulang (PDF / Gambar / Word)"
                            else -> "Unggah Dokumen (Maks. 10 MB)"
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BeritaAcaraSheetContent(items: List<BeritaAcaraItem>) {
    val colors = LocalArsipColors.current
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Berita Acara Unggah Ulang",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Rekaman jejak penggantian dokumen terverifikasi beserta sidik jari SHA-256.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(items, key = { it.no }) { ba ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, colors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = ba.no,
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMono),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${ba.dokumen} • ${ba.waktu}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Alasan: ${ba.alasan} | Disetujui: ${ba.admin}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Berkas lama: ${ba.lamaNama}\nBerkas baru: ${ba.baruNama}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        item { Spacer(Modifier.height(20.dp)) }
    }
}

@Composable
private fun ChecklistPrintSheetContent(data: ChecklistPrintData) {
    val context = LocalContext.current
    val colors = LocalArsipColors.current
    val needed = data.items.filter { it.perlu }
    val verified = needed.count { it.status.equals("Terverifikasi", ignoreCase = true) }

    val shareText = remember(data) {
        buildString {
            appendLine("CEKLIST KELENGKAPAN DOKUMEN - ARSIP-MAPRO")
            appendLine("Nomor: ${data.no}")
            appendLine("Waktu: ${data.waktu}")
            appendLine("Perusahaan: ${data.nama}")
            if (!data.paket.isNullOrBlank()) appendLine("Paket: ${data.paket}")
            appendLine("Kontrak / SPMK: ${data.noKontrak} / ${data.noSpmk}")
            appendLine("Masa Kontrak: ${data.mulai} s.d. ${data.akhir}")
            if (data.ppk.isNotBlank()) appendLine("PPK: ${data.ppk}")
            appendLine("Ringkasan: $verified/${needed.size} dokumen perlu terverifikasi.")
            appendLine()
            data.items.forEachIndexed { i, it ->
                val mark = when {
                    !it.perlu -> "[—]"
                    it.status.equals("Terverifikasi", ignoreCase = true) -> "[OK]"
                    else -> "[ ]"
                }
                appendLine("${i + 1}. $mark ${it.nama}${if (it.wajib) " *" else ""} (${it.tahap}) - ${if (it.perlu) it.status else "Tidak perlu"}")
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Ceklist Kelengkapan Dokumen",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${data.no} • ${data.waktu}",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMono),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(data.nama, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    if (!data.paket.isNullOrBlank()) {
                        Text(
                            "Paket: ${data.paket}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        "Kontrak: ${data.noKontrak.ifBlank { "-" }} | SPMK: ${data.noSpmk.ifBlank { "-" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        "Masa: ${data.mulai.ifBlank { "-" }} s.d. ${data.akhir.ifBlank { "-" }}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (data.ppk.isNotBlank()) {
                        Text("PPK: ${data.ppk}", style = MaterialTheme.typography.bodySmall)
                    }
                    Text(
                        "Terverifikasi: $verified / ${needed.size} dokumen yang diperlukan",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (needed.isNotEmpty() && verified == needed.size) colors.verified else colors.warning,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = {
                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, "Ceklist Kelengkapan ${data.no}")
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    runCatching {
                        context.startActivity(Intent.createChooser(sendIntent, "Bagikan Ceklist Kelengkapan"))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_checklist_button")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Bagikan Ringkasan Ceklist")
            }
        }

        items(data.items) { it ->
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, colors.cardBorder),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "${it.nama}${if (it.wajib) " *" else ""}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${it.tahap} • ${if (it.perlu) it.status else "Tidak perlu"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = when {
                            !it.perlu -> MaterialTheme.colorScheme.onSurfaceVariant
                            it.status.equals("Terverifikasi", ignoreCase = true) -> colors.verified
                            else -> colors.warning
                        }
                    )
                    if (it.berkas.isNotBlank() && it.perlu) {
                        Text(
                            text = "Berkas: ${it.berkas}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(20.dp)) }
    }
}
