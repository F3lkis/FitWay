package br.com.fitway.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import br.com.fitway.data.local.entity.ExerciseEntity
import br.com.fitway.data.local.entity.ProfileEntity
import br.com.fitway.data.local.entity.ScheduleEntity
import br.com.fitway.data.local.entity.SessionEntity
import br.com.fitway.data.local.entity.WaterEntity
import br.com.fitway.data.local.entity.WeeklyPlanEntity
import br.com.fitway.data.local.entity.WorkoutEntity

@Database(
    entities = [
        WorkoutEntity::class,
        ExerciseEntity::class,
        ScheduleEntity::class,
        SessionEntity::class,
        WaterEntity::class,
        ProfileEntity::class,
        WeeklyPlanEntity::class,
    ],
    version = 4,
    exportSchema = true,
    autoMigrations = [AutoMigration(from = 1, to = 2), AutoMigration(from = 2, to = 3), AutoMigration(from = 3, to = 4)],
)
abstract class FitWayDatabase : RoomDatabase() {

    abstract fun workoutDao(): WorkoutDao

    abstract fun trainingDao(): TrainingDao

    companion object {
        fun create(context: Context): FitWayDatabase =
            Room.databaseBuilder(context, FitWayDatabase::class.java, "fitway.db").build()

        fun inMemory(context: Context): FitWayDatabase =
            Room.inMemoryDatabaseBuilder(context, FitWayDatabase::class.java).allowMainThreadQueries().build()
    }
}
