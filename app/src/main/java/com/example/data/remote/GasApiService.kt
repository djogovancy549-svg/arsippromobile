package com.example.data.remote

import com.example.data.model.BeritaAcaraItem
import com.example.data.model.CeklistRekStatus
import com.example.data.model.ChecklistPrintData
import com.example.data.model.ChecklistResponse
import com.example.data.model.LoginResult
import com.example.data.model.MyDataResponse
import com.example.data.model.NoteItem
import com.example.data.model.PaketSayaResponse
import com.example.data.model.PencairanResponse
import com.example.data.model.PublicRecapResponse
import com.example.data.model.ReuploadItem
import com.example.data.model.Sp2dDownloadResponse
import com.example.data.model.Sp2dStatusResponse
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.util.concurrent.TimeUnit

class GasApiException(message: String) : Exception(message)

class GasApiService {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun loginRekanan(email: String, token: String): LoginResult {
        val raw = callAction("loginRekanan", listOf(email.trim(), token.trim()))
        return decode(raw, LoginResult::class.java)
    }

    suspend fun resendToken(email: String): String {
        return callActionString("resendToken", listOf(email.trim()))
    }

    suspend fun requestPerpanjang(email: String, token: String): String {
        return callActionString("requestPerpanjang", listOf(email.trim(), token.trim()))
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
        val payload = mapOf(
            "nama" to nama.trim(),
            "noKontrak" to noKontrak.trim(),
            "email" to email.trim(),
            "wa" to wa.trim(),
            "noSpmk" to noSpmk.trim(),
            "mulai" to mulai.trim(),
            "akhir" to akhir.trim(),
            "jenis" to jenis.trim(),
            "nilai" to nilai.trim()
        )
        return callActionString("registerRekanan2", listOf(payload))
    }

    suspend fun logout(sessionToken: String) {
        runCatching { callActionString("logout", listOf(sessionToken)) }
    }

    suspend fun getMyData(sessionToken: String): MyDataResponse {
        val raw = callAction("getMyData", listOf(sessionToken))
        return decode(raw, MyDataResponse::class.java)
    }

    suspend fun getMyNotes(sessionToken: String): List<NoteItem> {
        val raw = callAction("getMyNotes", listOf(sessionToken))
        return decodeList(raw, NoteItem::class.java)
    }

    suspend fun getMyChecklist(sessionToken: String): ChecklistResponse {
        val raw = callAction("getMyChecklist", listOf(sessionToken))
        return decode(raw, ChecklistResponse::class.java)
    }

    suspend fun getMyReuploads(sessionToken: String): List<ReuploadItem> {
        val raw = callAction("getMyReuploads", listOf(sessionToken))
        return decodeList(raw, ReuploadItem::class.java)
    }

    suspend fun getMyBA(sessionToken: String): List<BeritaAcaraItem> {
        val raw = callAction("getMyBA", listOf(sessionToken))
        return decodeList(raw, BeritaAcaraItem::class.java)
    }

    suspend fun uploadDoc(
        sessionToken: String,
        syaratId: String,
        fileName: String,
        mimeType: String,
        base64Content: String
    ): String {
        return callActionString(
            "uploadDoc",
            listOf(sessionToken, syaratId, fileName, mimeType, base64Content)
        )
    }

    suspend fun requestReupload(
        sessionToken: String,
        syaratId: String,
        alasan: String
    ): String {
        return callActionString("requestReupload", listOf(sessionToken, syaratId, alasan))
    }

    suspend fun getPencairanSaya(sessionToken: String): PencairanResponse {
        val raw = callAction("pencairanSaya", listOf(sessionToken))
        return decode(raw, PencairanResponse::class.java)
    }

    suspend fun simpanRencana(
        sessionToken: String,
        id: String?,
        jenis: String,
        tanggal: String,
        uraian: String
    ): String {
        val payload = buildMap<String, Any> {
            if (!id.isNullOrBlank()) put("id", id)
            put("jenis", jenis)
            put("tanggal", tanggal)
            put("uraian", uraian)
        }
        return callActionString("simpanRencana", listOf(sessionToken, payload))
    }

    suspend fun hapusRencana(sessionToken: String, id: String): String {
        return callActionString("hapusRencana", listOf(sessionToken, id))
    }

    suspend fun getStatusSP2D(sessionToken: String): Sp2dStatusResponse {
        val raw = callAction("statusSP2D", listOf(sessionToken))
        return decode(raw, Sp2dStatusResponse::class.java)
    }

    suspend fun downloadSP2D(
        sessionToken: String,
        terminId: String
    ): Sp2dDownloadResponse {
        val raw = callAction("downloadSP2D", listOf(sessionToken, terminId))
        return decode(raw, Sp2dDownloadResponse::class.java)
    }

    suspend fun getStatusCeklistRek(sessionToken: String): CeklistRekStatus {
        val raw = callAction("statusCeklistRek", listOf(sessionToken))
        return decode(raw, CeklistRekStatus::class.java)
    }

    suspend fun getChecklistData(sessionToken: String): ChecklistPrintData {
        val raw = callAction("getChecklistData", listOf(sessionToken, ""))
        return decode(raw, ChecklistPrintData::class.java)
    }

    suspend fun getPaketSaya(sessionToken: String): PaketSayaResponse {
        val raw = callAction("paketSaya", listOf(sessionToken))
        return decode(raw, PaketSayaResponse::class.java)
    }

    suspend fun pilihPaket(sessionToken: String, key: String): String {
        return callActionString("pilihPaket", listOf(sessionToken, key.trim()))
    }

    suspend fun simpanProfilPaket(
        sessionToken: String,
        key: String,
        paket: String,
        direktur: String,
        wa: String,
        alamat: String,
        npwp: String
    ): String {
        val payload = buildMap<String, Any> {
            if (key.isNotBlank()) put("key", key.trim())
            put("paket", paket.trim())
            put("direktur", direktur.trim())
            put("wa", wa.trim())
            put("alamat", alamat.trim())
            put("npwp", npwp.trim())
        }
        return callActionString("simpanProfilPaket", listOf(sessionToken, payload))
    }

    suspend fun getRekapPublik(): PublicRecapResponse {
        val raw = callAction("getRekapPublik", emptyList())
        return decode(raw, PublicRecapResponse::class.java)
    }

    private suspend fun callAction(
        action: String,
        args: List<Any?>
    ): Any? = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put("action", action)
            put("args", JSONArray(args.map { toJsonValue(it) }))
        }
        val responseBody = executePost(WEBHOOK_URL, payload.toString())
        val envelope = parseEnvelope(responseBody)
        if (!envelope.optBoolean("ok", false)) {
            val errMsg = envelope.optString("error", "Permintaan ke server gagal.")
                .removePrefix("Error: ")
                .trim()
            throw GasApiException(errMsg.ifBlank { "Permintaan ke server gagal." })
        }
        envelope.opt("data")
    }

    private suspend fun callActionString(
        action: String,
        args: List<Any?>
    ): String {
        val data = callAction(action, args)
        return data?.toString()?.takeIf { it != "null" } ?: "Berhasil."
    }

    private fun toJsonValue(value: Any?): Any? {
        return when (value) {
            null -> JSONObject.NULL
            is Map<*, *> -> JSONObject().apply {
                value.forEach { (k, v) ->
                    if (k != null) put(k.toString(), toJsonValue(v))
                }
            }
            is List<*> -> JSONArray(value.map { toJsonValue(it) })
            else -> value
        }
    }

    private fun executePost(url: String, jsonBody: String): String {
        val request = Request.Builder()
            .url(url)
            .post(jsonBody.toRequestBody(jsonMediaType))
            .header("Accept", "application/json")
            .header("User-Agent", "ARSIP-MAPRO-Android/1.0")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val finalHost = response.request.url.host
                val body = response.body?.string().orEmpty()
                if (finalHost.contains("accounts.google.com", ignoreCase = true)) {
                    throw GasApiException(
                        "Akses Web App Apps Script masih terkunci. Di Apps Script, atur 'Yang memiliki akses' (Who has access) ke 'Siapa saja' (Anyone) lalu Deploy versi baru."
                    )
                }
                if (!response.isSuccessful) {
                    throw GasApiException("Server mengembalikan kode HTTP ${response.code}.")
                }
                if (body.trimStart().startsWith("<")) {
                    val lower = body.lowercase()
                    when {
                        lower.contains("dopost") ||
                            lower.contains("script function not found") ||
                            lower.contains("fungsi skrip tidak ditemukan") -> {
                            throw GasApiException(
                                "Fungsi doPost(e) belum ada atau belum di-deploy sebagai Versi Baru di Google Apps Script."
                            )
                        }
                        lower.contains("accounts.google.com") || lower.contains("sign in") -> {
                            throw GasApiException(
                                "Web App Apps Script meminta login Google. Pastikan 'Yang memiliki akses' diatur ke 'Siapa saja' (Anyone)."
                            )
                        }
                        else -> {
                            val snippet = body
                                .replace(Regex("<style[^>]*>[\\s\\S]*?</style>", RegexOption.IGNORE_CASE), " ")
                                .replace(Regex("<script[^>]*>[\\s\\S]*?</script>", RegexOption.IGNORE_CASE), " ")
                                .replace(Regex("<[^>]+>"), " ")
                                .replace(Regex("\\s+"), " ")
                                .trim()
                                .take(140)
                            throw GasApiException(
                                if (snippet.isNotBlank()) "Server mengirim HTML: $snippet"
                                else "Server mengembalikan HTML, pastikan doPost(e) sudah ter-deploy sebagai versi terbaru."
                            )
                        }
                    }
                }
                body
            }
        } catch (e: GasApiException) {
            throw e
        } catch (e: IOException) {
            throw GasApiException("Gagal terhubung ke server: ${e.localizedMessage ?: "periksa koneksi internet"}")
        }
    }

    private fun parseEnvelope(body: String): JSONObject {
        return try {
            JSONObject(body)
        } catch (_: Exception) {
            throw GasApiException("Respons server tidak valid.")
        }
    }

    private fun <T> decode(data: Any?, clazz: Class<T>): T {
        val jsonStr = when (data) {
            is JSONObject -> data.toString()
            else -> data?.toString() ?: "{}"
        }
        val adapter: JsonAdapter<T> = moshi.adapter(clazz)
        return adapter.fromJson(jsonStr)
            ?: throw GasApiException("Gagal membaca data ${clazz.simpleName} dari server.")
    }

    private fun <T> decodeList(data: Any?, clazz: Class<T>): List<T> {
        val jsonStr = when (data) {
            is JSONArray -> data.toString()
            else -> data?.toString() ?: "[]"
        }
        val listType = Types.newParameterizedType(List::class.java, clazz)
        val adapter: JsonAdapter<List<T>> = moshi.adapter(listType)
        return adapter.fromJson(jsonStr) ?: emptyList()
    }

    companion object {
        const val WEBHOOK_URL =
            "https://script.google.com/macros/s/AKfycbxz7DN23yFw3QF56DW9IqVSlJLovTiXw48CFA4Xq4XOsfAIlliK0wZsZRpLn9nGzQys/exec"
    }
}
