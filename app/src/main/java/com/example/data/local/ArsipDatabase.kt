package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class CachedNotificationEntity(
    val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val category: String,
    val statusBadge: String,
    val isRead: Boolean,
    val relatedSyaratId: String?
)

data class CachedSyaratEntity(
    val id: String,
    val tahap: String,
    val nama: String,
    val wajib: Boolean,
    val isRequiredForContract: Boolean
)

data class CachedDocEntity(
    val id: String,
    val syaratId: String,
    val fileName: String,
    val url: String,
    val status: String,
    val catatan: String,
    val tgl: String
)

interface ArsipDao {
    fun observeNotifications(): Flow<List<CachedNotificationEntity>>
    suspend fun getReadNotificationIds(): List<String>
    suspend fun upsertNotifications(items: List<CachedNotificationEntity>)
    suspend fun markNotificationRead(id: String)
    suspend fun markAllNotificationsRead()
    suspend fun clearNotifications()

    fun observeSyarat(): Flow<List<CachedSyaratEntity>>
    suspend fun insertSyarat(items: List<CachedSyaratEntity>)
    suspend fun clearSyarat()

    fun observeDocs(): Flow<List<CachedDocEntity>>
    suspend fun insertDocs(items: List<CachedDocEntity>)
    suspend fun clearDocs()
}

private class ArsipSqliteHelper(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "arsip_mapro_cache.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cached_notifications (
                id TEXT PRIMARY KEY,
                title TEXT NOT NULL,
                message TEXT NOT NULL,
                timestamp TEXT NOT NULL,
                category TEXT NOT NULL,
                statusBadge TEXT NOT NULL,
                isRead INTEGER NOT NULL,
                relatedSyaratId TEXT
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cached_syarat (
                id TEXT PRIMARY KEY,
                tahap TEXT NOT NULL,
                nama TEXT NOT NULL,
                wajib INTEGER NOT NULL,
                isRequiredForContract INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS cached_docs (
                id TEXT PRIMARY KEY,
                syaratId TEXT NOT NULL,
                fileName TEXT NOT NULL,
                url TEXT NOT NULL,
                status TEXT NOT NULL,
                catatan TEXT NOT NULL,
                tgl TEXT NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS cached_notifications")
        db.execSQL("DROP TABLE IF EXISTS cached_syarat")
        db.execSQL("DROP TABLE IF EXISTS cached_docs")
        onCreate(db)
    }
}

private class SqliteArsipDao(private val helper: ArsipSqliteHelper) : ArsipDao {

    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dbMutex = Mutex()

    private val notificationsState = MutableStateFlow<List<CachedNotificationEntity>>(emptyList())
    private val syaratState = MutableStateFlow<List<CachedSyaratEntity>>(emptyList())
    private val docsState = MutableStateFlow<List<CachedDocEntity>>(emptyList())

    init {
        ioScope.launch {
            dbMutex.withLock {
                notificationsState.value = readNotificationsLocked()
                syaratState.value = readSyaratLocked()
                docsState.value = readDocsLocked()
            }
        }
    }

    override fun observeNotifications(): Flow<List<CachedNotificationEntity>> =
        notificationsState.asStateFlow()

    override suspend fun getReadNotificationIds(): List<String> = withContext(Dispatchers.IO) {
        dbMutex.withLock {
            val ids = mutableListOf<String>()
            helper.readableDatabase.rawQuery(
                "SELECT id FROM cached_notifications WHERE isRead = 1",
                null
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    ids.add(cursor.getString(0))
                }
            }
            ids
        }
    }

    override suspend fun upsertNotifications(items: List<CachedNotificationEntity>) {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                val db = helper.writableDatabase
                db.beginTransaction()
                try {
                    items.forEach { item ->
                        val cv = ContentValues().apply {
                            put("id", item.id)
                            put("title", item.title)
                            put("message", item.message)
                            put("timestamp", item.timestamp)
                            put("category", item.category)
                            put("statusBadge", item.statusBadge)
                            put("isRead", if (item.isRead) 1 else 0)
                            if (item.relatedSyaratId != null) {
                                put("relatedSyaratId", item.relatedSyaratId)
                            } else {
                                putNull("relatedSyaratId")
                            }
                        }
                        db.insertWithOnConflict(
                            "cached_notifications",
                            null,
                            cv,
                            SQLiteDatabase.CONFLICT_REPLACE
                        )
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
                notificationsState.value = readNotificationsLocked()
            }
        }
    }

    override suspend fun markNotificationRead(id: String) {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                val cv = ContentValues().apply { put("isRead", 1) }
                helper.writableDatabase.update(
                    "cached_notifications",
                    cv,
                    "id = ?",
                    arrayOf(id)
                )
                notificationsState.value = readNotificationsLocked()
            }
        }
    }

    override suspend fun markAllNotificationsRead() {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                val cv = ContentValues().apply { put("isRead", 1) }
                helper.writableDatabase.update("cached_notifications", cv, null, null)
                notificationsState.value = readNotificationsLocked()
            }
        }
    }

    override suspend fun clearNotifications() {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                helper.writableDatabase.delete("cached_notifications", null, null)
                notificationsState.value = emptyList()
            }
        }
    }

    override fun observeSyarat(): Flow<List<CachedSyaratEntity>> = syaratState.asStateFlow()

    override suspend fun insertSyarat(items: List<CachedSyaratEntity>) {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                val db = helper.writableDatabase
                db.beginTransaction()
                try {
                    items.forEach { item ->
                        val cv = ContentValues().apply {
                            put("id", item.id)
                            put("tahap", item.tahap)
                            put("nama", item.nama)
                            put("wajib", if (item.wajib) 1 else 0)
                            put("isRequiredForContract", if (item.isRequiredForContract) 1 else 0)
                        }
                        db.insertWithOnConflict(
                            "cached_syarat",
                            null,
                            cv,
                            SQLiteDatabase.CONFLICT_REPLACE
                        )
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
                syaratState.value = readSyaratLocked()
            }
        }
    }

    override suspend fun clearSyarat() {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                helper.writableDatabase.delete("cached_syarat", null, null)
                syaratState.value = emptyList()
            }
        }
    }

    override fun observeDocs(): Flow<List<CachedDocEntity>> = docsState.asStateFlow()

    override suspend fun insertDocs(items: List<CachedDocEntity>) {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                val db = helper.writableDatabase
                db.beginTransaction()
                try {
                    items.forEach { item ->
                        val cv = ContentValues().apply {
                            put("id", item.id)
                            put("syaratId", item.syaratId)
                            put("fileName", item.fileName)
                            put("url", item.url)
                            put("status", item.status)
                            put("catatan", item.catatan)
                            put("tgl", item.tgl)
                        }
                        db.insertWithOnConflict(
                            "cached_docs",
                            null,
                            cv,
                            SQLiteDatabase.CONFLICT_REPLACE
                        )
                    }
                    db.setTransactionSuccessful()
                } finally {
                    db.endTransaction()
                }
                docsState.value = readDocsLocked()
            }
        }
    }

    override suspend fun clearDocs() {
        withContext(Dispatchers.IO) {
            dbMutex.withLock {
                helper.writableDatabase.delete("cached_docs", null, null)
                docsState.value = emptyList()
            }
        }
    }

    private fun readNotificationsLocked(): List<CachedNotificationEntity> {
        val list = mutableListOf<CachedNotificationEntity>()
        helper.readableDatabase.rawQuery(
            "SELECT id, title, message, timestamp, category, statusBadge, isRead, relatedSyaratId FROM cached_notifications",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    CachedNotificationEntity(
                        id = cursor.getString(0),
                        title = cursor.getString(1),
                        message = cursor.getString(2),
                        timestamp = cursor.getString(3),
                        category = cursor.getString(4),
                        statusBadge = cursor.getString(5),
                        isRead = cursor.getInt(6) != 0,
                        relatedSyaratId = if (cursor.isNull(7)) null else cursor.getString(7)
                    )
                )
            }
        }
        return list
    }

    private fun readSyaratLocked(): List<CachedSyaratEntity> {
        val list = mutableListOf<CachedSyaratEntity>()
        helper.readableDatabase.rawQuery(
            "SELECT id, tahap, nama, wajib, isRequiredForContract FROM cached_syarat",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    CachedSyaratEntity(
                        id = cursor.getString(0),
                        tahap = cursor.getString(1),
                        nama = cursor.getString(2),
                        wajib = cursor.getInt(3) != 0,
                        isRequiredForContract = cursor.getInt(4) != 0
                    )
                )
            }
        }
        return list
    }

    private fun readDocsLocked(): List<CachedDocEntity> {
        val list = mutableListOf<CachedDocEntity>()
        helper.readableDatabase.rawQuery(
            "SELECT id, syaratId, fileName, url, status, catatan, tgl FROM cached_docs",
            null
        ).use { cursor ->
            while (cursor.moveToNext()) {
                list.add(
                    CachedDocEntity(
                        id = cursor.getString(0),
                        syaratId = cursor.getString(1),
                        fileName = cursor.getString(2),
                        url = cursor.getString(3),
                        status = cursor.getString(4),
                        catatan = cursor.getString(5),
                        tgl = cursor.getString(6)
                    )
                )
            }
        }
        return list
    }
}

class ArsipDatabase private constructor(context: Context) {
    private val dao: ArsipDao = SqliteArsipDao(ArsipSqliteHelper(context))

    fun arsipDao(): ArsipDao = dao

    companion object {
        @Volatile
        private var INSTANCE: ArsipDatabase? = null

        fun getInstance(context: Context): ArsipDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ArsipDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
