package com.rodrigmatrix.weatheryou.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rodrigmatrix.weatheryou.data.local.dao.WeatherDAO
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity

@Database(
    entities = [
        WeatherEntity::class,
    ],
    version = 7,
    exportSchema = true,
)
@TypeConverters(WeatherDatabaseConverters::class)
abstract class WeatherDatabase : RoomDatabase() {

    abstract fun weatherDao(): WeatherDAO

    companion object {
        @Volatile private var instance: WeatherDatabase? = null
        private val LOCK = Any()

        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: buildDatabase(context).also { instance = it }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE weather ADD COLUMN alerts TEXT NOT NULL DEFAULT '[]'"
                )
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE weather ADD COLUMN precipitationIntensity REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN cloudCoverLow REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN cloudCoverMid REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN cloudCoverHigh REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN nextHourForecast TEXT DEFAULT NULL")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE weather ADD COLUMN airQuality TEXT DEFAULT NULL")
                db.execSQL("ALTER TABLE weather ADD COLUMN enrichmentUpdatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        private fun buildDatabase(context: Context) = Room.databaseBuilder(
            context.applicationContext,
            WeatherDatabase::class.java,
            "weather_you_weather_database.db")
            .addMigrations(MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
            .fallbackToDestructiveMigration(false)
            .build()
    }
}