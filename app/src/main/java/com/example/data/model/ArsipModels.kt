package com.example.data.model

import androidx.annotation.DrawableRes
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginResult(
    val token: String = "",
    val role: String = "rekanan",
    val nama: String = "",
    val adminWa: String = "",
    val berlaku: String = ""
)

@JsonClass(generateAdapter = true)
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

@JsonClass(generateAdapter = true)
data class SubSyaratItem(
    val id: String = "",
    val syaratId: String = "",
    val nama: String = "",
    val urut: Int = 0
)

@JsonClass(generateAdapter = true)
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

@JsonClass(generateAdapter = true)
data class MyDataResponse(
    val syarat: List<SyaratItem> = emptyList(),
    val docs: List<DocItem> = emptyList(),
    val adminWa: String = ""
)

@JsonClass(generateAdapter = true)
data class ChecklistResponse(
    val sub: List<SubSyaratItem> = emptyList(),
    val ck: Map<String, String> = emptyMap()
)

@JsonClass(generateAdapter = true)
data class ReuploadItem(
    val syaratId: String = "",
    val status: String = ""
)

@JsonClass(generateAdapter = true)
data class NoteItem(
    val waktu: String = "",
    val dokumen: String = "",
    val status: String = "",
    val isi: String = ""
)

@JsonClass(generateAdapter = true)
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

@JsonClass(generateAdapter = true)
data class SyaratKeuItem(
    val id: String = "",
    val nama: String = "",
    val wajib: Boolean = true
)

@JsonClass(generateAdapter = true)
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

@JsonClass(generateAdapter = true)
data class PencairanResponse(
    val syarat: List<SyaratKeuItem> = emptyList(),
    val termin: List<TerminItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Sp2dDokInfo(
    val ok: Int = 0,
    val total: Int = 0
)

@JsonClass(generateAdapter = true)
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

@JsonClass(generateAdapter = true)
data class Sp2dStatusResponse(
    val cekKeu: Boolean = true,
    val dok: Sp2dDokInfo = Sp2dDokInfo(),
    val termin: List<Sp2dTerminItem> = emptyList()
)

@JsonClass(generateAdapter = true)
data class Sp2dDownloadResponse(
    val nama: String = "",
    val mime: String = "",
    val b64: String = ""
)

@JsonClass(generateAdapter = true)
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
    val avatarUri: String = ""
)

data class BannerSlide(
    @param:DrawableRes val imageRes: Int,
    val badge: String,
    val title: String,
    val subtitle: String
)
