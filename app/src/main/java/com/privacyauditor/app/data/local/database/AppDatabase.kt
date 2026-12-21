package com.privacyauditor.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.privacyauditor.app.data.local.dao.AppDao
import com.privacyauditor.app.data.local.dao.ReportDao
import com.privacyauditor.app.data.local.dao.ScanSessionDao
import com.privacyauditor.app.data.local.dao.TrackerDao

@Database(
    entities = [
        InstalledAppEntity::class,
        PermissionEntity::class,
        ApkComponentEntity::class,
        ApkExtractionEntity::class,
        TrackerEntity::class,
        TrackerMatchEntity::class,
        ScanSessionEntity::class,
        PrivacyReportEntity::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun appDao(): AppDao
    abstract fun trackerDao(): TrackerDao
    abstract fun reportDao(): ReportDao
    abstract fun scanSessionDao(): ScanSessionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = try {
                    Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "privacy_auditor_database"
                    )
                        .addMigrations(Migrations.MIGRATION_1_2)
                        .fallbackToDestructiveMigration()
                        .build()
                } catch (_: Exception) {
                    Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "privacy_auditor_database"
                    )
                        .fallbackToDestructiveMigration()
                        .build()
                }
                INSTANCE = instance
                instance
            }
        }
    }
}
