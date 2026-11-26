package br.com.fitway.data.local

import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.WorkoutKind
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class DatabaseMigrationTest {

    @Test
    fun migratesFromVersion1KeepingWorkouts() = runBlocking {
        val context = RuntimeEnvironment.getApplication()
        val file = context.getDatabasePath("migration-test.db").apply { parentFile?.mkdirs(); delete() }
        val schema = Json.parseToJsonElement(File("schemas/br.com.fitway.data.local.FitWayDatabase/1.json").readText())
            .jsonObject.getValue("database").jsonObject
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            for (entity in schema.getValue("entities").jsonArray) {
                val table = entity.jsonObject
                val tableName = table.getValue("tableName").jsonPrimitive.content
                db.execSQL(table.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", tableName))
                table["indices"]?.jsonArray?.forEach { index ->
                    db.execSQL(index.jsonObject.getValue("createSql").jsonPrimitive.content.replace("\${TABLE_NAME}", tableName))
                }
            }
            schema.getValue("setupQueries").jsonArray.forEach { db.execSQL(it.jsonPrimitive.content) }
            db.execSQL(
                "INSERT INTO workouts (title, description, environment, level, audience, duration_minutes, updated_at) " +
                    "VALUES ('Alongamento', '', 'WORK', 'BEGINNER', 'WORKER', 10, 1)",
            )
            db.version = 1
        }

        val room = Room.databaseBuilder(context, FitWayDatabase::class.java, file.absolutePath).build()
        val migrated = room.workoutDao().findById(1)
        room.close()

        assertNotNull(migrated)
        assertEquals("Alongamento", migrated!!.workout.title)
        assertEquals(WorkoutKind.WORKOUT, migrated.workout.kind)
        assertEquals(Placement.NONE, migrated.workout.placement)
        assertEquals(1, migrated.workout.rounds)
    }
}
