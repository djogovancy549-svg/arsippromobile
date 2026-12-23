package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.PartnerProfile
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "arsip_mapro_prefs")

data class UserSessionPrefs(
    val sessionToken: String = "",
    val userEmail: String = "",
    val companyName: String = "",
    val tokenExpiry: String = "",
    val adminWa: String = "",
    val lastSyncTime: String = "",
    val themeMode: ThemeMode = ThemeMode.DARK,
    val notifyMissingDocs: Boolean = true,
    val notifyAdminNotes: Boolean = true,
    val notifyTokenExpiry: Boolean = true,
    val activePaketKey: String = ""
) {
    val isLoggedIn: Boolean get() = sessionToken.isNotBlank() && userEmail.isNotBlank()
}

class PreferencesManager(private val context: Context) {

    private object Keys {
        val SESSION_TOKEN = stringPreferencesKey("session_token")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val COMPANY_NAME = stringPreferencesKey("company_name")
        val TOKEN_EXPIRY = stringPreferencesKey("token_expiry")
        val ADMIN_WA = stringPreferencesKey("admin_wa")
        val LAST_SYNC_TIME = stringPreferencesKey("last_sync_time")

        val PIC_NAME = stringPreferencesKey("pic_name")
        val PIC_ROLE = stringPreferencesKey("pic_role")
        val PHONE_WA = stringPreferencesKey("phone_wa")
        val OFFICE_ADDRESS = stringPreferencesKey("office_address")
        val CONTRACT_NUMBER = stringPreferencesKey("contract_number")
        val SPMK_NUMBER = stringPreferencesKey("spmk_number")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val PAKET_NAME = stringPreferencesKey("paket_name")
        val NPWP = stringPreferencesKey("npwp")
        val ACTIVE_PAKET_KEY = stringPreferencesKey("active_paket_key")

        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFY_MISSING = booleanPreferencesKey("notify_missing")
        val NOTIFY_NOTES = booleanPreferencesKey("notify_notes")
        val NOTIFY_TOKEN = booleanPreferencesKey("notify_token")
    }

    val sessionFlow: Flow<UserSessionPrefs> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val themeMode = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.DARK)
        UserSessionPrefs(
            sessionToken = prefs[Keys.SESSION_TOKEN].orEmpty(),
            userEmail = prefs[Keys.USER_EMAIL].orEmpty(),
            companyName = prefs[Keys.COMPANY_NAME].orEmpty(),
            tokenExpiry = prefs[Keys.TOKEN_EXPIRY].orEmpty(),
            adminWa = prefs[Keys.ADMIN_WA].orEmpty(),
            lastSyncTime = prefs[Keys.LAST_SYNC_TIME].orEmpty(),
            themeMode = themeMode,
            notifyMissingDocs = prefs[Keys.NOTIFY_MISSING] ?: true,
            notifyAdminNotes = prefs[Keys.NOTIFY_NOTES] ?: true,
            notifyTokenExpiry = prefs[Keys.NOTIFY_TOKEN] ?: true,
            activePaketKey = prefs[Keys.ACTIVE_PAKET_KEY].orEmpty()
        )
    }

    val profileFlow: Flow<PartnerProfile> = context.dataStore.data.map { prefs ->
        PartnerProfile(
            email = prefs[Keys.USER_EMAIL].orEmpty(),
            companyName = prefs[Keys.COMPANY_NAME].orEmpty(),
            picName = prefs[Keys.PIC_NAME].orEmpty(),
            picRole = prefs[Keys.PIC_ROLE].orEmpty(),
            phoneWa = prefs[Keys.PHONE_WA].orEmpty(),
            officeAddress = prefs[Keys.OFFICE_ADDRESS].orEmpty(),
            contractNumber = prefs[Keys.CONTRACT_NUMBER].orEmpty(),
            spmkNumber = prefs[Keys.SPMK_NUMBER].orEmpty(),
            avatarUri = prefs[Keys.AVATAR_URI].orEmpty(),
            paketName = prefs[Keys.PAKET_NAME].orEmpty(),
            npwp = prefs[Keys.NPWP].orEmpty()
        )
    }

    suspend fun saveLoginSession(
        token: String,
        email: String,
        companyName: String,
        tokenExpiry: String,
        adminWa: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SESSION_TOKEN] = token
            prefs[Keys.USER_EMAIL] = email.trim().lowercase()
            if (prefs[Keys.COMPANY_NAME].isNullOrBlank() || companyName.isNotBlank()) {
                prefs[Keys.COMPANY_NAME] = companyName
            }
            prefs[Keys.TOKEN_EXPIRY] = tokenExpiry
            if (adminWa.isNotBlank()) {
                prefs[Keys.ADMIN_WA] = adminWa
            }
        }
    }

    suspend fun updateAdminWaAndSync(adminWa: String, syncTime: String) {
        context.dataStore.edit { prefs ->
            if (adminWa.isNotBlank()) prefs[Keys.ADMIN_WA] = adminWa
            prefs[Keys.LAST_SYNC_TIME] = syncTime
        }
    }

    suspend fun saveProfile(profile: PartnerProfile) {
        context.dataStore.edit { prefs ->
            if (profile.companyName.isNotBlank()) {
                prefs[Keys.COMPANY_NAME] = profile.companyName.trim()
            }
            prefs[Keys.PIC_NAME] = profile.picName.trim()
            prefs[Keys.PIC_ROLE] = profile.picRole.trim()
            prefs[Keys.PHONE_WA] = profile.phoneWa.trim()
            prefs[Keys.OFFICE_ADDRESS] = profile.officeAddress.trim()
            prefs[Keys.CONTRACT_NUMBER] = profile.contractNumber.trim()
            prefs[Keys.SPMK_NUMBER] = profile.spmkNumber.trim()
            prefs[Keys.AVATAR_URI] = profile.avatarUri
            prefs[Keys.PAKET_NAME] = profile.paketName.trim()
            prefs[Keys.NPWP] = profile.npwp.trim()
        }
    }

    suspend fun syncActivePaket(
        key: String,
        companyName: String,
        contractNumber: String,
        wa: String,
        paketName: String,
        direktur: String,
        alamat: String,
        npwp: String
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PAKET_KEY] = key
            if (companyName.isNotBlank()) prefs[Keys.COMPANY_NAME] = companyName.trim()
            if (contractNumber.isNotBlank()) prefs[Keys.CONTRACT_NUMBER] = contractNumber.trim()
            prefs[Keys.PHONE_WA] = wa.trim()
            prefs[Keys.PAKET_NAME] = paketName.trim()
            prefs[Keys.PIC_NAME] = direktur.trim()
            prefs[Keys.OFFICE_ADDRESS] = alamat.trim()
            prefs[Keys.NPWP] = npwp.trim()
        }
    }

    suspend fun saveAvatarUri(uri: String) {
        context.dataStore.edit { it[Keys.AVATAR_URI] = uri }
    }

    suspend fun saveThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveNotificationPrefs(missingDocs: Boolean, adminNotes: Boolean, tokenExpiry: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFY_MISSING] = missingDocs
            prefs[Keys.NOTIFY_NOTES] = adminNotes
            prefs[Keys.NOTIFY_TOKEN] = tokenExpiry
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SESSION_TOKEN)
            prefs.remove(Keys.TOKEN_EXPIRY)
            prefs.remove(Keys.LAST_SYNC_TIME)
            prefs.remove(Keys.ACTIVE_PAKET_KEY)
        }
    }
}
