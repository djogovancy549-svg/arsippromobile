package com.example.data.model

import androidx.annotation.DrawableRes
import com.squareup.moshi.Json

data class LoginResult(
    val token: String = "",
    val role: String = "rekanan",
    val nama: String = "",
    val adminWa: String = "",
    val berlaku: String = ""
)

data class SyaratItem(
    val id: String = "",
    val tahap: String = "Umum",
    val nama: String = "",
    val wajib: Any? = true
) {
    val isWajib: Boolean
        get() = wajib == true || wajib.toString().equals("TRUE", ignoreCase = true) ||
            wajib.toString().equals("Ya", ignoreCase = true)
}

data class SubSyaratItem(
    val id: String = "",
    val syaratId: String = "",
    val nama: String = "",
    val urut: Int = 0
)

data class DocItem(
    val id: String = "",
    val email: String = "",
    val syaratId: String = "",
    val fileId: String = "",
    val fileName: String = "",
    val url: String = "",
    val status: String = "",
    val catatan: String = "",
    val tgl: String = ""
)

data class MyDataResponse(
    val syarat: List<SyaratItem> = emptyList(),
    val docs: List<DocItem> = emptyList(),
    val adminWa: String = ""
)

data class ChecklistResponse(
    val sub: List<SubSyaratItem> = emptyList(),
    val ck: Map<String, String> = emptyMap()
)

data class ReuploadItem(
    val syaratId: String = "",
    val status: String = ""
)

data class NoteItem(
    val waktu: String = "",
    val dokumen: String = "",
    val status: String = "",
    val isi: String = ""
)

data class BeritaAcaraItem(
    val no: String = "",
    val waktu: String = "",
    val email: String = "",
    val nama: String = "",
    val noKontrak: String = "",
    val dokumen: String = "",
    val alasan: String = "",
    val waktuAjuan: String = "",
    val waktuSetuju: String = "",
    val admin: String = "",
    val lamaNama: String = "",
    val lamaHash: String = "",
    val baruNama: String = "",
    val baruHash: String = ""
)

data class SyaratKeuItem(
    val id: String = "",
    val nama: String = "",
    val wajib: Boolean = true
)

data class TerminItem(
    val id: String = "",
    val termin: String = "",
    val jenis: String = "",
    val uraian: String = "",
    val nilai: Double = 0.0,
    val status: String = "",
    val tglAjuan: String = "",
    val catatan: String = "",
    val siap: Boolean = false,
    val ck: Map<String, String> = emptyMap()
)

data class PencairanResponse(
    val syarat: List<SyaratKeuItem> = emptyList(),
    val termin: List<TerminItem> = emptyList()
)

data class Sp2dDokInfo(
    val ok: Int = 0,
    val total: Int = 0
)

data class Sp2dTerminItem(
    val id: String = "",
    val termin: String = "",
    val uraian: String = "",
    val status: String = "",
    val keuOk: Int = 0,
    val keuTotal: Int = 0,
    val ada: Boolean = false,
    val lengkap: Boolean = false,
    val alasan: String = "",
    val waktu: String = ""
)

data class Sp2dStatusResponse(
    val cekKeu: Boolean = false,
    val dok: Sp2dDokInfo = Sp2dDokInfo(),
    val termin: List<Sp2dTerminItem> = emptyList()
)

data class Sp2dDownloadResponse(
    val nama: String = "",
    val mime: String = "",
    val b64: String = ""
)

data class CeklistRekStatus(
    val ok: Int = 0,
    val total: Int = 0,
    val lengkap: Boolean = false
)

enum class DocumentProgressState {
    VERIFIED,
    PENDING_REVIEW,
    REVISION_NEEDED,
    INCOMPLETE,
    NOT_UPLOADED,
    NOT_REQUIRED
}

data class DocumentChecklistRow(
    val syarat: SyaratItem,
    val doc: DocItem?,
    val subItems: List<Pair<SubSyaratItem, Boolean>>,
    val reuploadStatus: String?,
    val isRequiredForContract: Boolean
) {
    val state: DocumentProgressState
        get() = when {
            !isRequiredForContract -> DocumentProgressState.NOT_REQUIRED
            doc == null -> DocumentProgressState.NOT_UPLOADED
            doc.status.equals("Terverifikasi", ignoreCase = true) -> DocumentProgressState.VERIFIED
            doc.status.equals("Revisi", ignoreCase = true) -> DocumentProgressState.REVISION_NEEDED
            doc.status.equals("Belum Lengkap", ignoreCase = true) -> DocumentProgressState.INCOMPLETE
            else -> DocumentProgressState.PENDING_REVIEW
        }

    val needsPartnerAction: Boolean
        get() = state == DocumentProgressState.NOT_UPLOADED ||
            state == DocumentProgressState.REVISION_NEEDED ||
            state == DocumentProgressState.INCOMPLETE
}

enum class NotificationCategory(val label: String) {
    MISSING_DOC("Belum Upload"),
    REVISION("Revisi & Lengkapi"),
    ADMIN_NOTE("Catatan Admin"),
    BERITA_ACARA("Berita Acara"),
    TOKEN("Masa Token"),
    SP2D("Info SP2D")
}

data class PartnerNotification(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val category: NotificationCategory,
    val statusBadge: String = "",
    val isRead: Boolean = false,
    val relatedSyaratId: String? = null
)

data class PartnerProfile(
    val email: String = "",
    val companyName: String = "",
    val picName: String = "",
    val picRole: String = "",
    val phoneWa: String = "",
    val officeAddress: String = "",
    val contractNumber: String = "",
    val spmkNumber: String = "",
    val avatarUri: String = "",
    val paketName: String = "",
    val npwp: String = ""
)

data class PaketInfo(
    val key: String = "",
    val akun: String = "",
    val nama: String = "",
    val noKontrak: String = "",
    val status: String = "",
    val wa: String = "",
    val paket: String = "",
    val direktur: String = "",
    val alamat: String = "",
    val npwp: String = ""
) {
    val isActive: Boolean get() = status.equals("Aktif", ignoreCase = true)
    val displayTitle: String get() = paket.ifBlank { noKontrak.ifBlank { key } }
}

data class PaketSayaResponse(
    val aktif: String = "",
    val daftar: List<PaketInfo> = emptyList()
)

data class PublicJenisItem(
    val label: String = "",
    @param:Json(name = "val") val count: Int = 0
)

data class PublicRekananItem(
    val nama: String = "",
    val paket: String = "",
    val jenis: String = "",
    val status: String = "",
    val persen: Int = 0,
    val ok: Int = 0,
    val total: Int = 0
)

data class PublicRecapResponse(
    val total: Int = 0,
    val aktif: Int = 0,
    val menunggu: Int = 0,
    val perpanjang: Int = 0,
    val nonaktif: Int = 0,
    val rata: Int = 0,
    val progBucket: Map<String, Int> = emptyMap(),
    val waktuBucket: Map<String, Int> = emptyMap(),
    val jenisList: List<PublicJenisItem> = emptyList(),
    val rekananList: List<PublicRekananItem> = emptyList(),
    val updatedAt: String = ""
)

data class ChecklistPrintSub(
    val nama: String = "",
    val perlu: Boolean = true
)

data class ChecklistPrintItem(
    val tahap: String = "",
    val nama: String = "",
    val wajib: Boolean = false,
    val perlu: Boolean = true,
    val status: String = "",
    val berkas: String = "",
    val sub: List<ChecklistPrintSub> = emptyList()
)

data class ChecklistPrintData(
    val no: String = "",
    val waktu: String = "",
    val admin: String = "",
    val ppk: String = "",
    val nama: String = "",
    val paket: String? = null,
    val nilai: Any? = null,
    val lengkap: Boolean? = null,
    val noKontrak: String = "",
    val noSpmk: String = "",
    val email: String = "",
    val mulai: String = "",
    val akhir: String = "",
    val items: List<ChecklistPrintItem> = emptyList()
)

data class BannerSlide(
    @param:DrawableRes val imageRes: Int,
    val badge: String,
    val title: String,
    val subtitle: String
)
