package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.local.ArsipDatabase
import com.example.data.local.PreferencesManager
import com.example.data.local.UserSessionPrefs
import com.example.data.model.BannerSlide
import com.example.data.model.BeritaAcaraItem
import com.example.data.model.CeklistRekStatus
import com.example.data.model.ChecklistPrintData
import com.example.data.model.DocumentChecklistRow
import com.example.data.model.DocumentProgressState
import com.example.data.model.NoteItem
import com.example.data.model.PaketInfo
import com.example.data.model.PartnerNotification
import com.example.data.model.PartnerProfile
import com.example.data.model.PencairanResponse
import com.example.data.model.PublicRecapResponse
import com.example.data.model.Sp2dDownloadResponse
import com.example.data.model.Sp2dStatusResponse
import com.example.data.remote.GasApiService
import com.example.data.repository.ArsipRepository
import com.example.ui.theme.ThemeMode
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val checklistRows: List<DocumentChecklistRow> = emptyList(),
    val notes: List<NoteItem> = emptyList(),
    val beritaAcara: List<BeritaAcaraItem> = emptyList(),
    val pencairan: PencairanResponse = PencairanResponse(),
    val sp2dStatus: Sp2dStatusResponse = Sp2dStatusResponse(),
    val ceklistRekStatus: CeklistRekStatus = CeklistRekStatus(),
    val paketList: List<PaketInfo> = emptyList(),
    val activePaketKey: String = "",
    val publicRecap: PublicRecapResponse? = null,
    val isRecapLoading: Boolean = false,
    val recapError: String? = null,
    val checklistPrintData: ChecklistPrintData? = null,
    val isChecklistPrintLoading: Boolean = false,
    val isSwitchingPaket: Boolean = false,
    val pendingSp2dDownload: Sp2dDownloadResponse? = null,
    val feedbackMessage: String? = null,
    val isFeedbackError: Boolean = false,
    val lastError: String? = null
) {
    val activePaket: PaketInfo?
        get() = paketList.find { it.key == activePaketKey } ?: paketList.firstOrNull()

    val mandatoryRows: List<DocumentChecklistRow>
        get() = checklistRows.filter { it.isRequiredForContract && it.syarat.isWajib }

    val verifiedMandatoryCount: Int
        get() = mandatoryRows.count { it.state == DocumentProgressState.VERIFIED }

    val missingCount: Int
        get() = checklistRows.count { it.state == DocumentProgressState.NOT_UPLOADED }

    val revisionCount: Int
        get() = checklistRows.count {
            it.state == DocumentProgressState.REVISION_NEEDED ||
                it.state == DocumentProgressState.INCOMPLETE
        }

    val pendingReviewCount: Int
        get() = checklistRows.count { it.state == DocumentProgressState.PENDING_REVIEW }

    val completionPercent: Int
        get() = if (mandatoryRows.isEmpty()) 0 else (verifiedMandatoryCount * 100) / mandatoryRows.size
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = PreferencesManager(application)
    private val db = ArsipDatabase.getInstance(application)
    private val api = GasApiService()
    private val repository = ArsipRepository(api, db.arsipDao(), prefs)

    val sessionState: StateFlow<UserSessionPrefs> = repository.sessionFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserSessionPrefs())

    val profileState: StateFlow<PartnerProfile> = repository.profileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PartnerProfile())

    val notificationsState: StateFlow<List<PartnerNotification>> = repository.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val bannerSlides: List<BannerSlide> = listOf(
        BannerSlide(
            imageRes = R.drawable.img_banner_1,
            badge = "KEAMANAN TOKEN",
            title = "Perisai Keamanan Data Rekanan",
            subtitle = "Akses arsip kontrak dilindungi token 6 digit unik yang terdaftar resmi oleh admin dinas."
        ),
        BannerSlide(
            imageRes = R.drawable.img_banner_2,
            badge = "CEKLIS DOKUMEN",
            title = "Pantau Dokumen Belum Diunggah",
            subtitle = "Ketahui dokumen wajib yang belum lengkap dan progres verifikasi tiap tahap kontrak."
        ),
        BannerSlide(
            imageRes = R.drawable.img_banner_3,
            badge = "NOTIFIKASI LANGSUNG",
            title = "Peringatan Revisi & Catatan Admin",
            subtitle = "Selain ke email, catatan verifikasi dan pengingat berkas masuk langsung ke aplikasi ini."
        ),
        BannerSlide(
            imageRes = R.drawable.img_banner_4,
            badge = "PENCAIRAN & SP2D",
            title = "Rencana Termin & Unduh SP2D",
            subtitle = "Ajukan jadwal uang muka atau termin serta unduh berkas SP2D saat seluruh syarat lengkap."
        ),
        BannerSlide(
            imageRes = R.drawable.img_banner_5,
            badge = "ARSIP DIGITAL",
            title = "Tersimpan Rapi & Terverifikasi",
            subtitle = "Mulai dari Surat Perjanjian, SPMK, hingga Berita Acara Serah Terima terpantau dalam satu portal."
        )
    )

    init {
        viewModelScope.launch {
            val cachedRows = repository.cachedChecklistFlow.first()
            if (cachedRows.isNotEmpty()) {
                _uiState.update { it.copy(checklistRows = cachedRows) }
            }
            val session = repository.sessionFlow.first()
            if (session.isLoggedIn) {
                refreshDashboard(getApplication(), silent = true)
            } else {
                refreshPublicRecap()
            }
        }
    }

    fun refreshPublicRecap() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRecapLoading = true, recapError = null) }
            runCatching { repository.fetchPublicRecap() }
                .onSuccess { recap ->
                    _uiState.update {
                        it.copy(
                            isRecapLoading = false,
                            publicRecap = recap,
                            recapError = null
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isRecapLoading = false,
                            recapError = err.message ?: "Rekap publik belum dapat dimuat."
                        )
                    }
                }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null, isFeedbackError = false) }
    }

    fun loginWithToken(email: String, token: String) {
        if (email.isBlank() || token.trim().length != 6) {
            showError("Masukkan email terdaftar dan token 6 digit.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, lastError = null) }
            runCatching {
                repository.loginWithToken(email, token)
            }.onSuccess { res ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        feedbackMessage = "Selamat datang, ${res.nama}",
                        isFeedbackError = false
                    )
                }
                refreshDashboard(getApplication(), silent = true)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lastError = err.message,
                        feedbackMessage = err.message ?: "Gagal masuk.",
                        isFeedbackError = true
                    )
                }
            }
        }
    }

    fun resendToken(email: String) {
        if (email.isBlank()) {
            showError("Isi email terdaftar terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.resendToken(email) }
                .onSuccess { msg -> showSuccess(msg) }
                .onFailure { err -> showError(err.message ?: "Gagal mengirim ulang token.") }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun requestPerpanjang(email: String, token: String) {
        if (email.isBlank() || token.trim().length != 6) {
            showError("Isi email terdaftar dan token 6 digit untuk mengajukan perpanjangan.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.requestPerpanjang(email, token) }
                .onSuccess { msg -> showSuccess(msg) }
                .onFailure { err -> showError(err.message ?: "Gagal mengajukan perpanjangan.") }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun registerRekanan(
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
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                repository.registerRekanan(nama, noKontrak, email, wa, noSpmk, mulai, akhir, jenis, nilai)
            }.onSuccess { msg ->
                _uiState.update { it.copy(isLoading = false) }
                showSuccess(msg)
                onSuccess()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false) }
                showError(err.message ?: "Gagal mengirim pengajuan.")
            }
        }
    }

    fun refreshDashboard(context: Context = getApplication(), silent: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSyncing = true, lastError = null) }
            runCatching { repository.syncDashboard() }
                .onSuccess { bundle ->
                    _uiState.update {
                        it.copy(
                            isSyncing = false,
                            checklistRows = bundle.checklistRows,
                            notes = bundle.notes,
                            beritaAcara = bundle.beritaAcara,
                            pencairan = bundle.pencairan,
                            sp2dStatus = bundle.sp2dStatus,
                            ceklistRekStatus = bundle.ceklistRekStatus,
                            paketList = bundle.paketList,
                            activePaketKey = bundle.activePaketKey
                        )
                    }
                    if (!silent) {
                        showSuccess("Data arsip & notifikasi berhasil diperbarui.")
                    }
                    val prefsNow = sessionState.value
                    if (prefsNow.notifyMissingDocs || prefsNow.notifyAdminNotes) {
                        val missing = if (prefsNow.notifyMissingDocs) _uiState.value.missingCount else 0
                        val rev = if (prefsNow.notifyAdminNotes) _uiState.value.revisionCount else 0
                        val unread = if (prefsNow.notifyAdminNotes) bundle.newlyUnreadCount else 0
                        NotificationHelper.showSummaryNotification(context, missing, rev, unread)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSyncing = false, lastError = err.message) }
                    if (!silent) {
                        showError(err.message ?: "Gagal menyinkronkan data.")
                    }
                }
        }
    }

    fun switchPaket(key: String) {
        if (key.isBlank() || key == _uiState.value.activePaketKey) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSwitchingPaket = true, isLoading = true) }
            runCatching { repository.switchPaket(key) }
                .onSuccess { msg ->
                    _uiState.update {
                        it.copy(
                            isSwitchingPaket = false,
                            isLoading = false,
                            activePaketKey = key,
                            checklistRows = emptyList(),
                            notes = emptyList(),
                            beritaAcara = emptyList(),
                            pencairan = PencairanResponse(),
                            sp2dStatus = Sp2dStatusResponse(),
                            ceklistRekStatus = CeklistRekStatus()
                        )
                    }
                    showSuccess(msg)
                    refreshDashboard(getApplication(), silent = true)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isSwitchingPaket = false, isLoading = false) }
                    showError(err.message ?: "Gagal berpindah paket.")
                }
        }
    }

    fun loadChecklistPrintData() {
        val status = _uiState.value.ceklistRekStatus
        if (!status.lengkap) {
            showError("Ceklist aktif setelah seluruh dokumen wajib terverifikasi lengkap (${status.ok}/${status.total}).")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isChecklistPrintLoading = true) }
            runCatching { repository.fetchChecklistPrintData() }
                .onSuccess { data ->
                    _uiState.update {
                        it.copy(
                            isChecklistPrintLoading = false,
                            checklistPrintData = data
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isChecklistPrintLoading = false) }
                    showError(err.message ?: "Gagal memuat data ceklist kelengkapan.")
                }
        }
    }

    fun clearChecklistPrintData() {
        _uiState.update { it.copy(checklistPrintData = null) }
    }

    fun uploadDocument(syaratId: String, fileName: String, mimeType: String, base64Content: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                repository.uploadDocument(syaratId, fileName, mimeType, base64Content)
            }.onSuccess { msg ->
                _uiState.update { it.copy(isLoading = false) }
                showSuccess(msg)
                refreshDashboard(getApplication(), silent = true)
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false) }
                showError(err.message ?: "Gagal mengunggah dokumen.")
            }
        }
    }

    fun requestReupload(syaratId: String, reason: String) {
        if (reason.trim().length < 5) {
            showError("Alasan unggah ulang minimal 5 karakter.")
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.requestReupload(syaratId, reason.trim()) }
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false) }
                    showSuccess(msg)
                    refreshDashboard(getApplication(), silent = true)
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false) }
                    showError(err.message ?: "Gagal mengajukan izin unggah ulang.")
                }
        }
    }

    fun savePencairanPlan(id: String?, jenis: String, tanggal: String, uraian: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.savePencairanPlan(id, jenis, tanggal, uraian) }
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false) }
                    showSuccess(msg)
                    refreshDashboard(getApplication(), silent = true)
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false) }
                    showError(err.message ?: "Gagal menyimpan rencana pencairan.")
                }
        }
    }

    fun deletePencairanPlan(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.deletePencairanPlan(id) }
                .onSuccess { msg ->
                    _uiState.update { it.copy(isLoading = false) }
                    showSuccess(msg)
                    refreshDashboard(getApplication(), silent = true)
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false) }
                    showError(err.message ?: "Gagal membatalkan rencana.")
                }
        }
    }

    fun prepareSp2dDownload(terminId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.downloadSp2d(terminId) }
                .onSuccess { payload ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pendingSp2dDownload = payload
                        )
                    }
                }.onFailure { err ->
                    _uiState.update { it.copy(isLoading = false) }
                    showError(err.message ?: "Gagal mengunduh berkas SP2D.")
                }
        }
    }

    fun clearPendingSp2dDownload() {
        _uiState.update { it.copy(pendingSp2dDownload = null) }
    }

    fun notifySp2dSaved(fileName: String) {
        showSuccess("SP2D berhasil disimpan: $fileName")
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
            showSuccess("Semua notifikasi ditandai sudah dibaca.")
        }
    }

    fun saveProfile(profile: PartnerProfile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching { repository.saveProfile(profile) }
                .onSuccess { serverMsg ->
                    _uiState.update { it.copy(isLoading = false) }
                    showSuccess(serverMsg ?: "Profil rekanan berhasil disimpan.")
                    if (sessionState.value.isLoggedIn) {
                        refreshDashboard(getApplication(), silent = true)
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false) }
                    showError("Tersimpan lokal, gagal sinkron ke server: ${err.message ?: "periksa koneksi"}")
                }
        }
    }

    fun saveAvatarUri(uri: String) {
        viewModelScope.launch {
            repository.saveAvatarUri(uri)
            showSuccess("Foto profil diperbarui.")
        }
    }

    fun saveThemeMode(mode: ThemeMode) {
        viewModelScope.launch { repository.saveThemeMode(mode) }
    }

    fun saveNotificationPrefs(missingDocs: Boolean, adminNotes: Boolean, tokenExpiry: Boolean) {
        viewModelScope.launch {
            repository.saveNotificationPrefs(missingDocs, adminNotes, tokenExpiry)
        }
    }

    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.logout()
            _uiState.value = MainUiState(feedbackMessage = "Anda telah keluar dari ARSIP-MAPRO.")
            refreshPublicRecap()
        }
    }

    fun showSuccess(message: String) {
        _uiState.update { it.copy(feedbackMessage = message, isFeedbackError = false) }
    }

    fun showError(message: String) {
        _uiState.update { it.copy(feedbackMessage = message, isFeedbackError = true) }
    }
}
