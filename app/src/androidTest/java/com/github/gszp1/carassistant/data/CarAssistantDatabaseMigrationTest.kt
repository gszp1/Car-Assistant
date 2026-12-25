package com.github.gszp1.carassistant.data

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private const val TestDatabase = "migration-test.db"

@RunWith(AndroidJUnit4::class)
class CarAssistantDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        CarAssistantDatabase::class.java,
    )

    @Test
    fun carriesWhatTheDriverLoggedAllTheWayToTheCurrentVersion() {
        helper.createDatabase(TestDatabase, 1).use { database ->
            database.execSQL(
                "INSERT INTO grid_apps (package_name, label, position) " +
                    "VALUES ('com.spotify.music', 'Spotify', 0)",
            )
        }

        helper.runMigrationsAndValidate(
            TestDatabase,
            CarAssistantDatabase.DATABASE_VERSION,
            true,
        ).use { database ->
            database.query("SELECT label FROM grid_apps").use { row ->
                row.moveToFirst()
                assertEquals("Spotify", row.getString(0))
            }
        }
    }

    @Test
    fun dropsTheTableMileageRemindersMovedOutOf() {
        helper.createDatabase(TestDatabase, 6).use { database ->
            database.execSQL(
                "INSERT INTO mileage_reminders (channel, title, message, due_kilometers) " +
                    "VALUES ('UPDATES', 'Oil change', 'Time for an oil change', 194320)",
            )
        }

        helper.runMigrationsAndValidate(
            TestDatabase,
            CarAssistantDatabase.DATABASE_VERSION,
            true,
        ).use { database ->
            database.query(
                "SELECT name FROM sqlite_master WHERE type = 'table' AND name = 'mileage_reminders'",
            ).use { row ->
                assertFalse(row.moveToFirst())
            }
        }
    }

    @Test
    fun opensTheTableThatReplacedIt() {
        helper.createDatabase(TestDatabase, 6).close()

        helper.runMigrationsAndValidate(
            TestDatabase,
            CarAssistantDatabase.DATABASE_VERSION,
            true,
        ).use { database ->
            database.execSQL(
                "INSERT INTO notifications (channel, title, message, due_kilometers) " +
                    "VALUES ('UPDATES', 'Oil change', 'Time for an oil change', 194320)",
            )
            database.query("SELECT due_kilometers FROM notifications").use { row ->
                row.moveToFirst()
                assertEquals(194_320, row.getInt(0))
            }
        }
    }
}
