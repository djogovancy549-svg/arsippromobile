package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "cached_notifications")
data class CachedNotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val category: String,
    val statusBadge: String,
    val isRead: Boolean,
    val relatedSyaratId: String?
)

@Entity(tableName = "cached_syarat")
data class CachedSyaratEntity(
    @PrimaryKey val id: String,
    val tahap: String,
    val nama: String,
    val wajib: Boolean,
    val isRequiredForContract: Boolean
)

@Entity(tableName = "cached_docs")
data class CachedDocEntity(
    @PrimaryKey val id: String,
    val syaratId: String,
    val fileName: String,
    val url: String,
    val status: String,
    val catatan: String,
    val tgl: String
)

@Dao
interface ArsipDao {
    @Query("SELECT * FROM cached_notifications")
    fun observeNotifications(): Flow<List<CachedNotificationEntity>>

    @Query("SELECT id FROM cached_notifications WHERE isRead = 1")
    suspend fun getReadNotificationIds(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertNotifications(items: List<CachedNotificationEntity>)

    @Query("UPDATE cached_notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE cached_notifications SET isRead = 1")
    suspend fun markAllNotificationsRead()

    @Query("DELETE FROM cached_notifications")
    suspend fun clearNotifications()

    @Query("SELECT * FROM cached_syarat")
    fun observeSyarat(): Flow<List<CachedSyaratEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSyarat(items: List<CachedSyaratEntity>)

    @Query("DELETE FROM cached_syarat")
    suspend fun clearSyarat()

    @Query("SELECT * FROM cached_docs")
    fun observeDocs(): Flow<List<CachedDocEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDocs(items: List<CachedDocEntity>)

    @Query("DELETE FROM cached_docs")
    suspend fun clearDocs()
}

@Database(
    entities = [
        CachedNotificationEntity::class,
        CachedSyaratEntity::class,
        CachedDocEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ArsipDatabase : RoomDatabase() {
    abstract fun arsipDao(): ArsipDao

    companion object {
        @Volatile
        private var INSTANCE: ArsipDatabase? = null

        fun getInstance(context: Context): ArsipDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ArsipDatabase::class.java,
                    "arsip_mapro_cache.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
