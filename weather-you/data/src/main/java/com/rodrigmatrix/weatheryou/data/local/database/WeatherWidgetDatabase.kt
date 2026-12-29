package com.rodrigmatrix.weatheryou.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.rodrigmatrix.weatheryou.data.local.dao.WeatherDAO
import com.rodrigmatrix.weatheryou.data.local.dao.WidgetDataDao
import com.rodrigmatrix.weatheryou.data.local.model.CurrentLocationEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherLocationEntity
import com.rodrigmatrix.weatheryou.data.local.model.WeatherWidgetLocationEntity

@Database(
    entities = [
        WeatherLocationEntity::class,
        WeatherWidgetLocationEntity::class,
        WeatherEntity::class,
        CurrentLocationEntity::class,
    ],
    version = 3,
    exportSchema = true,
)
@TypeConverters(WeatherDatabaseConverters::class)
abstract class WeatherWidgetDatabase : RoomDatabase() {

    abstract fun widgetDataDao(): WidgetDataDao

    companion object {
        @Volatile private var instance: WeatherWidgetDatabase? = null
        private val LOCK = Any()

        operator fun invoke(context: Context) = instance ?: synchronized(LOCK) {
            instance ?: buildDatabase(context).also { instance = it }
        }

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE weather ADD COLUMN alerts TEXT NOT NULL DEFAULT '[]'"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE weather ADD COLUMN precipitationIntensity REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN cloudCoverLow REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN cloudCoverMid REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN cloudCoverHigh REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE weather ADD COLUMN nextHourForecast TEXT DEFAULT NULL")
            }
        }

        private fun buildDatabase(context: Context) = Room.databaseBuilder(
            context.applicationContext,
            WeatherWidgetDatabase::class.java,
            "weather_you_widget_database.db")
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .fallbackToDestructiveMigration(false)
            .build()
    }
}