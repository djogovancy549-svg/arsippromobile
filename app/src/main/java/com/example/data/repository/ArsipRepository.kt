package com.example.data.repository

import com.example.data.local.ArsipDao
import com.example.data.local.CachedDocEntity
import com.example.data.local.CachedNotificationEntity
import com.example.data.local.CachedSyaratEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.UserSessionPrefs
import com.example.data.model.BeritaAcaraItem
import com.example.data.model.CeklistRekStatus
import com.example.data.model.ChecklistPrintData
import com.example.data.model.ChecklistResponse
import com.example.data.model.DocItem
import com.example.data.model.DocumentChecklistRow
import com.example.data.model.LoginResult
import com.example.data.model.MyDataResponse
import com.example.data.model.NoteItem
import com.example.data.model.NotificationCategory
import com.example.data.model.PaketInfo
import com.example.data.model.PaketSayaResponse
import com.example.data.model.PartnerNotification
import com.example.data.model.PartnerProfile
import com.example.data.model.PencairanResponse
import com.example.data.model.PublicRecapResponse
import com.example.data.model.ReuploadItem
import com.example.data.model.Sp2dDownloadResponse
import com.example.data.model.Sp2dStatusResponse
import com.example.data.model.SyaratItem
import com.example.data.remote.GasApiService
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DashboardBundle(
    val checklistRows: List<DocumentChecklistRow>,
    val notes: List<NoteItem>,
    val beritaAcara: List<BeritaAcaraItem>,
    val pencairan: PencairanResponse,
    val sp2dStatus: Sp2dStatusResponse,
    val ceklistRekStatus: CeklistRekStatus,
    val paketList: List<PaketInfo>,
    val activePaketKey: String,
    val newlyUnreadCount: Int
)

class ArsipRepository(
    private val api: GasApiService,
    private val dao: ArsipDao,
    private val prefs: PreferencesManager
) {
    val sessionFlow: Flow<UserSessionPrefs> = prefs.sessionFlow
    val profileFlow: Flow<PartnerProfile> = prefs.profileFlow

    val notificationsFlow: Flow<List<PartnerNotification>> =
        dao.observeNotifications().map { list ->
            list.map { entity ->
                val cat = runCatching { NotificationCategory.valueOf(entity.category) }
                    .getOrDefault(NotificationCategory.ADMIN_NOTE)
                PartnerNotification(
                    id = entity.id,
                    title = entity.title,
                    message = entity.message,
                    timestamp = entity.timestamp,
                    category = cat,
                    statusBadge = entity.statusBadge,
                    isRead = entity.isRead,
                    relatedSyaratId = entity.relatedSyaratId
                )
            }
        }

    val cachedChecklistFlow: Flow<List<DocumentChecklistRow>> =
        dao.observeSyarat().map { syaratList ->
            val docs = dao.observeDocs().first()
            syaratList.map { s ->
                val d = docs.find { it.syaratId == s.id }
                DocumentChecklistRow(
                    syarat = SyaratItem(s.id, s.tahap, s.nama, s.wajib),
                    doc = d?.let {
                        DocItem(
                            id = it.id,
                            syaratId = it.syaratId,
                            fileName = it.fileName,
                            url = it.url,
                            status = it.status,
                            catatan = it.catatan,
                            tgl = it.tgl
                        )
                    },
                    subItems = emptyList(),
                    reuploadStatus = null,
                    isRequiredForContract = s.isRequiredForContract
                )
            }
        }

    suspend fun loginWithToken(email: String, token: String): LoginResult {
        val result = api.loginRekanan(email, token)
        prefs.saveLoginSession(
            token = result.token,
            email = email,
            companyName = result.nama,
            tokenExpiry = result.berlaku,
            adminWa = result.adminWa
        )
        return result
    }

    suspend fun resendToken(email: String): String {
        return api.resendToken(email)
    }

    suspend fun requestPerpanjang(email: String, token: String): String {
        return api.requestPerpanjang(email, token)
    }

    suspend fun registerRekanan(
        nama: String,
        noKontrak: String,
        email: String,
        wa: String,
        noSpmk: String,
        mulai: String,
        akhir: String,
        jenis: String,
        nilai: String
    ): String {
        return api.registerRekanan(
            nama = nama,
            noKontrak = noKontrak,
            email = email,
            wa = wa,
            noSpmk = noSpmk,
            mulai = mulai,
            akhir = akhir,
            jenis = jenis,
            nilai = nilai
        )
    }

    suspend fun logout() {
        val session = prefs.sessionFlow.first()
        if (session.sessionToken.isNotBlank()) {
            api.logout(session.sessionToken)
        }
        prefs.clearSession()
        dao.clearDocs()
        dao.clearSyarat()
        dao.clearNotifications()
    }

    suspend fun syncDashboard(): DashboardBundle = coroutineScope {
        val session = prefs.sessionFlow.first()
        val token = session.sessionToken

        val myDataDeferred = async { api.getMyData(token) }
        val checklistDeferred = async { runCatching { api.getMyChecklist(token) }.getOrDefault(ChecklistResponse()) }
        val reuploadDeferred = async { runCatching { api.getMyReuploads(token) }.getOrDefault(emptyList()) }
        val notesDeferred = async { runCatching { api.getMyNotes(token) }.getOrDefault(emptyList()) }
        val baDeferred = async { runCatching { api.getMyBA(token) }.getOrDefault(emptyList()) }
        val pencairanDeferred = async { runCatching { api.getPencairanSaya(token) }.getOrDefault(PencairanResponse()) }
        val sp2dDeferred = async { runCatching { api.getStatusSP2D(token) }.getOrDefault(Sp2dStatusResponse()) }
        val ceklistRekDeferred = async { runCatching { api.getStatusCeklistRek(token) }.getOrDefault(CeklistRekStatus()) }
        val paketDeferred = async { runCatching { api.getPaketSaya(token) }.getOrDefault(PaketSayaResponse()) }

        val myData = myDataDeferred.await()
        val checklist = checklistDeferred.await()
        val reuploads = reuploadDeferred.await()
        val notes = notesDeferred.await()
        val baList = baDeferred.await()
        val pencairan = pencairanDeferred.await()
        val sp2dStatus = sp2dDeferred.await()
        val ceklistRek = ceklistRekDeferred.await()
        val paketSaya = paketDeferred.await()

        val rows = buildChecklistRows(myData, checklist, reuploads)
        val nowStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        prefs.updateAdminWaAndSync(myData.adminWa, nowStr)

        // Sync authoritative active paket profile fields from server (PAKET.gs)
        val activePaket = paketSaya.daftar.find { it.key == paketSaya.aktif }
            ?: paketSaya.daftar.firstOrNull()
        if (activePaket != null) {
            prefs.syncActivePaket(
                key = paketSaya.aktif.ifBlank { activePaket.key },
                companyName = activePaket.nama,
                contractNumber = activePaket.noKontrak,
                wa = activePaket.wa,
                paketName = activePaket.paket,
                direktur = activePaket.direktur,
                alamat = activePaket.alamat,
                npwp = activePaket.npwp
            )
        }

        // Update Room cache for syarat & docs
        dao.clearSyarat()
        dao.insertSyarat(rows.map { r ->
            CachedSyaratEntity(
                id = r.syarat.id,
                tahap = r.syarat.tahap,
                nama = r.syarat.nama,
                wajib = r.syarat.isWajib,
                isRequiredForContract = r.isRequiredForContract
            )
        })
        dao.clearDocs()
        dao.insertDocs(myData.docs.map { d ->
            CachedDocEntity(
                id = d.id,
                syaratId = d.syaratId,
                fileName = d.fileName,
                url = d.url,
                status = d.status,
                catatan = d.catatan,
                tgl = d.tgl
            )
        })

        // Build unified notifications while preserving read state
        val readIds = dao.getReadNotificationIds().toSet()
        val generated = buildNotifications(
            rows = rows,
            notes = notes,
            baList = baList,
            sp2dStatus = sp2dStatus,
            tokenExpiry = session.tokenExpiry,
            readIds = readIds
        )
        dao.clearNotifications()
        dao.upsertNotifications(generated.map { n ->
            CachedNotificationEntity(
                id = n.id,
                title = n.title,
                message = n.message,
                timestamp = n.timestamp,
                category = n.category.name,
                statusBadge = n.statusBadge,
                isRead = n.isRead,
                relatedSyaratId = n.relatedSyaratId
            )
        })

        DashboardBundle(
            checklistRows = rows,
            notes = notes,
            beritaAcara = baList,
            pencairan = pencairan,
            sp2dStatus = sp2dStatus,
            ceklistRekStatus = ceklistRek,
            paketList = paketSaya.daftar,
            activePaketKey = paketSaya.aktif.ifBlank { activePaket?.key.orEmpty() },
            newlyUnreadCount = generated.count { !it.isRead }
        )
    }

    suspend fun switchPaket(key: String): String {
        val session = prefs.sessionFlow.first()
        val msg = api.pilihPaket(session.sessionToken, key)
        // Clear local cache so stale rows from the previous package do not flash during refresh
        dao.clearDocs()
        dao.clearSyarat()
        dao.clearNotifications()
        return msg
    }

    suspend fun fetchPublicRecap(): PublicRecapResponse {
        return api.getRekapPublik()
    }

    suspend fun fetchChecklistPrintData(): ChecklistPrintData {
        val session = prefs.sessionFlow.first()
        return api.getChecklistData(session.sessionToken)
    }

    suspend fun uploadDocument(
        syaratId: String,
        fileName: String,
        mimeType: String,
        base64Content: String
    ): String {
        val session = prefs.sessionFlow.first()
        return api.uploadDoc(
            sessionToken = session.sessionToken,
            syaratId = syaratId,
            fileName = fileName,
            mimeType = mimeType,
            base64Content = base64Content
        )
    }

    suspend fun requestReupload(syaratId: String, alasan: String): String {
        val session = prefs.sessionFlow.first()
        return api.requestReupload(session.sessionToken, syaratId, alasan)
    }

    suspend fun savePencairanPlan(
        id: String?,
        jenis: String,
        tanggal: String,
        uraian: String
    ): String {
        val session = prefs.sessionFlow.first()
        return api.simpanRencana(session.sessionToken, id, jenis, tanggal, uraian)
    }

    suspend fun deletePencairanPlan(id: String): String {
        val session = prefs.sessionFlow.first()
        return api.hapusRencana(session.sessionToken, id)
    }

    suspend fun downloadSp2d(terminId: String): Sp2dDownloadResponse {
        val session = prefs.sessionFlow.first()
        return api.downloadSP2D(session.sessionToken, terminId)
    }

    suspend fun markNotificationRead(id: String) {
        dao.markNotificationRead(id)
    }

    suspend fun markAllNotificationsRead() {
        dao.markAllNotificationsRead()
    }

    suspend fun saveProfile(profile: PartnerProfile): String? {
        prefs.saveProfile(profile)
        val session = prefs.sessionFlow.first()
        if (!session.isLoggedIn) return null
        return runCatching {
            api.simpanProfilPaket(
                sessionToken = session.sessionToken,
                key = session.activePaketKey,
                paket = profile.paketName,
                direktur = profile.picName,
                wa = profile.phoneWa,
                alamat = profile.officeAddress,
                npwp = profile.npwp
            )
        }.getOrElse { err ->
            throw err
        }
    }

    suspend fun saveAvatarUri(uri: String) {
        prefs.saveAvatarUri(uri)
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        prefs.saveThemeMode(mode)
    }

    suspend fun saveNotificationPrefs(missingDocs: Boolean, adminNotes: Boolean, tokenExpiry: Boolean) {
        prefs.saveNotificationPrefs(missingDocs, adminNotes, tokenExpiry)
    }

    private fun buildChecklistRows(
        myData: MyDataResponse,
        checklist: ChecklistResponse,
        reuploads: List<ReuploadItem>
    ): List<DocumentChecklistRow> {
        val docBySyarat = myData.docs.associateBy { it.syaratId }
        val reupBySyarat = reuploads.associateBy { it.syaratId }
        val subBySyarat = checklist.sub.groupBy { it.syaratId }

        return myData.syarat.map { s ->
            val required = checklist.ck["S|${s.id}"] != "Tidak"
            val subs = (subBySyarat[s.id] ?: emptyList())
                .sortedBy { it.urut }
                .map { sub -> sub to (checklist.ck["B|${sub.id}"] != "Tidak") }
            DocumentChecklistRow(
                syarat = s,
                doc = docBySyarat[s.id],
                subItems = subs,
                reuploadStatus = reupBySyarat[s.id]?.status,
                isRequiredForContract = required
            )
        }
    }

    private fun buildNotifications(
        rows: List<DocumentChecklistRow>,
        notes: List<NoteItem>,
        baList: List<BeritaAcaraItem>,
        sp2dStatus: Sp2dStatusResponse,
        tokenExpiry: String,
        readIds: Set<String>
    ): List<PartnerNotification> {
        val items = mutableListOf<PartnerNotification>()

        // 1. Missing mandatory / required documents
        rows.filter { it.isRequiredForContract && it.doc == null }.forEach { row ->
            val id = "missing_${row.syarat.id}"
            items.add(
                PartnerNotification(
                    id = id,
                    title = "Dokumen Belum Diunggah: ${row.syarat.nama}",
                    message = "Tahap ${row.syarat.tahap}${if (row.syarat.isWajib) " (Wajib)" else ""}. Segera unggah berkas agar proses verifikasi dan pencairan SP2D tidak tertunda.",
                    timestamp = "Perlu Tindakan",
                    category = NotificationCategory.MISSING_DOC,
                    statusBadge = "Belum Diunggah",
                    isRead = readIds.contains(id),
                    relatedSyaratId = row.syarat.id
                )
            )
        }

        // 2. Documents requiring revision or completion
        rows.filter {
            it.doc != null && (it.doc.status.equals("Revisi", ignoreCase = true) ||
                it.doc.status.equals("Belum Lengkap", ignoreCase = true))
        }.forEach { row ->
            val doc = row.doc!!
            val id = "rev_${doc.id}_${doc.status}"
            items.add(
                PartnerNotification(
                    id = id,
                    title = "${doc.status}: ${row.syarat.nama}",
                    message = doc.catatan.ifBlank { "Admin meminta pembaruan dokumen ini. Silakan unggah ulang." },
                    timestamp = doc.tgl.take(10).ifBlank { "Menunggu Perbaikan" },
                    category = NotificationCategory.REVISION,
                    statusBadge = doc.status,
                    isRead = readIds.contains(id),
                    relatedSyaratId = row.syarat.id
                )
            )
        }

        // 3. Reupload approvals
        rows.filter { it.reuploadStatus == "Disetujui" }.forEach { row ->
            val id = "reup_ok_${row.syarat.id}"
            items.add(
                PartnerNotification(
                    id = id,
                    title = "Izin Unggah Ulang Disetujui: ${row.syarat.nama}",
                    message = "Admin telah membuka kunci dokumen ini. Anda dapat mengunggah berkas pengganti sekarang.",
                    timestamp = "Izin Aktif",
                    category = NotificationCategory.ADMIN_NOTE,
                    statusBadge = "Diizinkan",
                    isRead = readIds.contains(id),
                    relatedSyaratId = row.syarat.id
                )
            )
        }

        // 4. SP2D ready to download
        sp2dStatus.termin.filter { it.ada && it.lengkap }.forEach { t ->
            val id = "sp2d_${t.id}_${t.waktu}"
            items.add(
                PartnerNotification(
                    id = id,
                    title = "SP2D Siap Diunduh: ${t.termin}",
                    message = "${t.uraian}. Seluruh dokumen persyaratan sudah lengkap.",
                    timestamp = t.waktu.ifBlank { "Tersedia" },
                    category = NotificationCategory.SP2D,
                    statusBadge = "Siap Unduh",
                    isRead = readIds.contains(id)
                )
            )
        }

        // 5. Admin notes from Catatan sheet
        notes.forEachIndexed { index, note ->
            val id = "note_${note.waktu}_${note.dokumen}_$index"
            items.add(
                PartnerNotification(
                    id = id,
                    title = if (note.dokumen.isNotBlank()) "Catatan: ${note.dokumen}" else "Catatan Admin ARSIP-MAPRO",
                    message = note.isi.ifBlank { "Pembaruan status dokumen dari admin." },
                    timestamp = note.waktu.ifBlank { "Info Admin" },
                    category = NotificationCategory.ADMIN_NOTE,
                    statusBadge = note.status,
                    isRead = readIds.contains(id)
                )
            )
        }

        // 6. Berita Acara records
        baList.forEach { ba ->
            val id = "ba_${ba.no}"
            items.add(
                PartnerNotification(
                    id = id,
                    title = "Berita Acara Unggah Ulang ${ba.no}",
                    message = "Dokumen ${ba.dokumen} telah diganti (${ba.baruNama}) dan disetujui oleh ${ba.admin}.",
                    timestamp = ba.waktu,
                    category = NotificationCategory.BERITA_ACARA,
                    statusBadge = "Tercatat",
                    isRead = readIds.contains(id)
                )
            )
        }

        // 7. Token validity alert
        if (tokenExpiry.isNotBlank()) {
            val id = "token_$tokenExpiry"
            items.add(
                PartnerNotification(
                    id = id,
                    title = "Masa Berlaku Token Akses",
                    message = "Token Anda aktif hingga $tokenExpiry. Ajukan perpanjangan 14 hari sebelum masa berlaku berakhir jika kontrak diperpanjang.",
                    timestamp = tokenExpiry,
                    category = NotificationCategory.TOKEN,
                    statusBadge = "Info Token",
                    isRead = readIds.contains(id)
                )
            )
        }

        return items
    }
}
