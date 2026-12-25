package com.github.gszp1.carassistant.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.DeleteTable
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.AutoMigrationSpec

private const val DATABASE_NAME = "car-assistant.db"

/** Mileage reminders moved into the table that holds every kind of pending notification. */
@DeleteTable(tableName = "mileage_reminders")
class DropMileageReminders : AutoMigrationSpec

@Database(
    entities = [
        GridAppEntity::class,
        FuelEntryEntity::class,
        UsageEventEntity::class,
        ServiceRecordEntity::class,
        OdometerReadingEntity::class,
        PendingNotificationEntity::class,
    ],
    version = CarAssistantDatabase.DATABASE_VERSION,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7, spec = DropMileageReminders::class),
    ],
    exportSchema = true,
)
abstract class CarAssistantDatabase : RoomDatabase() {

    abstract fun gridAppDao(): GridAppDao

    abstract fun fuelEntryDao(): FuelEntryDao

    abstract fun usageEventDao(): UsageEventDao

    abstract fun serviceRecordDao(): ServiceRecordDao

    abstract fun odometerReadingDao(): OdometerReadingDao

    abstract fun pendingNotificationDao(): PendingNotificationDao

    companion object {
        const val DATABASE_VERSION = 7

        @Volatile
        private var instance: CarAssistantDatabase? = null

        fun get(context: Context): CarAssistantDatabase =
            instance ?: synchronized(this) {
                instance ?: build(context.applicationContext).also { instance = it }
            }

        private fun build(context: Context): CarAssistantDatabase =
            Room.databaseBuilder(context, CarAssistantDatabase::class.java, DATABASE_NAME).build()
    }
}
