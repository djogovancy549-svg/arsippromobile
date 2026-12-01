package com.example.data.remote

import com.example.data.model.BeritaAcaraItem
import com.example.data.model.CeklistRekStatus
import com.example.data.model.ChecklistResponse
import com.example.data.model.LoginResult
import com.example.data.model.MyDataResponse
import com.example.data.model.NoteItem
import com.example.data.model.PencairanResponse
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

    suspend fun ping(serverUrl: String): Boolean = withContext(Dispatchers.IO) {
        val cleanUrl = validateUrl(serverUrl)
        val payload = JSONObject().apply {
            put("action", "ping")
        }
        val bodyStr = executePost(cleanUrl, payload.toString())
        val json = parseEnvelope(bodyStr)
        json.optBoolean("ok", false)
    }

    suspend fun loginRekanan(serverUrl: String, email: String, token: String): LoginResult {
        val raw = callAction(serverUrl, "loginRekanan", listOf(email.trim(), token.trim()))
        return decode(raw, LoginResult::class.java)
    }

    suspend fun resendToken(serverUrl: String, email: String): String {
        return callActionString(serverUrl, "resendToken", listOf(email.trim()))
    }

    suspend fun requestPerpanjang(serverUrl: String, email: String, token: String): String {
        return callActionString(serverUrl, "requestPerpanjang", listOf(email.trim(), token.trim()))
    }

    suspend fun registerRekanan(
        serverUrl: String,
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
        return callActionString(serverUrl, "registerRekanan2", listOf(payload))
    }

    suspend fun logout(serverUrl: String, sessionToken: String) {
        runCatching { callActionString(serverUrl, "logout", listOf(sessionToken)) }
    }

    suspend fun getMyData(serverUrl: String, sessionToken: String): MyDataResponse {
        val raw = callAction(serverUrl, "getMyData", listOf(sessionToken))
        return decode(raw, MyDataResponse::class.java)
    }

    suspend fun getMyNotes(serverUrl: String, sessionToken: String): List<NoteItem> {
        val raw = callAction(serverUrl, "getMyNotes", listOf(sessionToken))
        return decodeList(raw, NoteItem::class.java)
    }

    suspend fun getMyChecklist(serverUrl: String, sessionToken: String): ChecklistResponse {
        val raw = callAction(serverUrl, "getMyChecklist", listOf(sessionToken))
        return decode(raw, ChecklistResponse::class.java)
    }

    suspend fun getMyReuploads(serverUrl: String, sessionToken: String): List<ReuploadItem> {
        val raw = callAction(serverUrl, "getMyReuploads", listOf(sessionToken))
        return decodeList(raw, ReuploadItem::class.java)
    }

    suspend fun getMyBA(serverUrl: String, sessionToken: String): List<BeritaAcaraItem> {
        val raw = callAction(serverUrl, "getMyBA", listOf(sessionToken))
        return decodeList(raw, BeritaAcaraItem::class.java)
    }

    suspend fun uploadDoc(
        serverUrl: String,
        sessionToken: String,
        syaratId: String,
        fileName: String,
        mimeType: String,
        base64Content: String
    ): String {
        return callActionString(
            serverUrl,
            "uploadDoc",
            listOf(sessionToken, syaratId, fileName, mimeType, base64Content)
        )
    }

    suspend fun requestReupload(
        serverUrl: String,
        sessionToken: String,
        syaratId: String,
        alasan: String
    ): String {
        return callActionString(serverUrl, "requestReupload", listOf(sessionToken, syaratId, alasan))
    }

    suspend fun getPencairanSaya(serverUrl: String, sessionToken: String): PencairanResponse {
        val raw = callAction(serverUrl, "pencairanSaya", listOf(sessionToken))
        return decode(raw, PencairanResponse::class.java)
    }

    suspend fun simpanRencana(
        serverUrl: String,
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
        return callActionString(serverUrl, "simpanRencana", listOf(sessionToken, payload))
    }

    suspend fun hapusRencana(serverUrl: String, sessionToken: String, id: String): String {
        return callActionString(serverUrl, "hapusRencana", listOf(sessionToken, id))
    }

    suspend fun getStatusSP2D(serverUrl: String, sessionToken: String): Sp2dStatusResponse {
        val raw = callAction(serverUrl, "statusSP2D", listOf(sessionToken))
        return decode(raw, Sp2dStatusResponse::class.java)
    }

    suspend fun downloadSP2D(
        serverUrl: String,
        sessionToken: String,
        terminId: String
    ): Sp2dDownloadResponse {
        val raw = callAction(serverUrl, "downloadSP2D", listOf(sessionToken, terminId))
        return decode(raw, Sp2dDownloadResponse::class.java)
    }

    suspend fun getStatusCeklistRek(serverUrl: String, sessionToken: String): CeklistRekStatus {
        val raw = callAction(serverUrl, "statusCeklistRek", listOf(sessionToken))
        return decode(raw, CeklistRekStatus::class.java)
    }

    private suspend fun callAction(
        serverUrl: String,
        action: String,
        args: List<Any?>
    ): Any? = withContext(Dispatchers.IO) {
        val cleanUrl = validateUrl(serverUrl)
        val payload = JSONObject().apply {
            put("action", action)
            put("args", JSONArray(args.map { toJsonValue(it) }))
        }
        val responseBody = executePost(cleanUrl, payload.toString())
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
        serverUrl: String,
        action: String,
        args: List<Any?>
    ): String {
        val data = callAction(serverUrl, action, args)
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

    private fun validateUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isBlank()) {
            throw GasApiException("URL Server Google Apps Script belum diatur. Silakan atur melalui tombol Server Apps Script.")
        }
        if (!trimmed.startsWith("https://")) {
            throw GasApiException("URL Server harus diawali https:// (URL Web App /exec).")
        }
        return trimmed
    }

    private fun executePost(url: String, jsonBody: String): String {
        val request = Request.Builder()
            .url(url)
            .post(jsonBody.toRequestBody(jsonMediaType))
            .header("Accept", "application/json")
            .build()

        return try {
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw GasApiException("Server mengembalikan kode HTTP ${response.code}. Pastikan Web App di-deploy dengan akses 'Anyone'.")
                }
                if (body.trimStart().startsWith("<")) {
                    throw GasApiException("Server mengirim halaman HTML, bukan JSON. Pastikan fungsi doPost(e) sudah terpasang dan di-deploy versi baru.")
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
            throw GasApiException("Respons server tidak valid (bukan format JSON).")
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
        const val GAS_DOPOST_BRIDGE: String = """function doPost(e) {
  const out = o => ContentService.createTextOutput(JSON.stringify(o))
    .setMimeType(ContentService.MimeType.JSON);
  try {
    const req = JSON.parse((e.postData && e.postData.contents) || '{}');
    if (req.action === 'ping') return out({ ok: true, data: 'pong' });
    const allow = {
      loginRekanan: 1, resendToken: 1, requestPerpanjang: 1,
      registerRekanan2: 1, logout: 1, getMyData: 1, getMyNotes: 1,
      getMyChecklist: 1, getMyReuploads: 1, getMyBA: 1,
      uploadDoc: 1, requestReupload: 1, pencairanSaya: 1,
      simpanRencana: 1, hapusRencana: 1, statusSP2D: 1,
      downloadSP2D: 1, statusCeklistRek: 1
    };
    if (!allow[req.action]) throw new Error('Aksi tidak diizinkan.');
    const fn = globalThis[req.action];
    const data = fn.apply(null, req.args || []);
    return out({ ok: true, data: data });
  } catch (err) {
    return out({ ok: false, error: err.message || String(err) });
  }
}"""
    }
}
