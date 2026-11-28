package br.com.fitway.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import br.com.fitway.data.local.entity.ProfileEntity
import br.com.fitway.data.local.entity.ScheduleEntity
import br.com.fitway.data.local.entity.ScheduleWithWorkout
import br.com.fitway.data.local.entity.SessionEntity
import br.com.fitway.data.local.entity.WaterEntity
import br.com.fitway.data.local.entity.WeeklyPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TrainingDao {

    @Transaction
    @Query("SELECT * FROM schedules WHERE epoch_day BETWEEN :fromDay AND :toDay ORDER BY epoch_day, id")
    fun observeSchedules(fromDay: Long, toDay: Long): Flow<List<ScheduleWithWorkout>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSchedule(schedule: ScheduleEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSchedules(schedules: List<ScheduleEntity>)

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteSchedule(id: Long)

    @Query("SELECT COUNT(*) FROM schedules")
    suspend fun scheduleCount(): Int

    @Query("SELECT * FROM weekly_plans ORDER BY id")
    fun observeWeeklyPlans(): Flow<List<WeeklyPlanEntity>>

    @Query("SELECT * FROM weekly_plans WHERE generated_until < :untilDay")
    suspend fun weeklyPlansBehind(untilDay: Long): List<WeeklyPlanEntity>

    @Query("SELECT * FROM weekly_plans WHERE workout_id = :workoutId AND day_of_week = :dayOfWeek")
    suspend fun weeklyPlan(workoutId: Long, dayOfWeek: Int): WeeklyPlanEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWeeklyPlan(plan: WeeklyPlanEntity): Long

    @Query("UPDATE weekly_plans SET generated_until = MAX(generated_until, :untilDay) WHERE id = :planId")
    suspend fun advanceWeeklyPlan(planId: Long, untilDay: Long)

    @Query("UPDATE schedules SET weekly_plan_id = :planId WHERE workout_id = :workoutId AND epoch_day IN (:days)")
    suspend fun linkSchedules(planId: Long, workoutId: Long, days: List<Long>)

    @Query("DELETE FROM weekly_plans WHERE id = :planId")
    suspend fun deleteWeeklyPlan(planId: Long)

    @Query("UPDATE weekly_plans SET start_epoch_day = MIN(start_epoch_day, :startDay) WHERE id = :planId")
    suspend fun moveWeeklyPlanStart(planId: Long, startDay: Long)

    @Query(
        "DELETE FROM schedules WHERE weekly_plan_id = :planId AND epoch_day >= :fromDay AND NOT EXISTS (" +
            "SELECT 1 FROM sessions WHERE sessions.workout_id = schedules.workout_id AND sessions.epoch_day = schedules.epoch_day)",
    )
    suspend fun deleteWeeklySchedulesFrom(planId: Long, fromDay: Long)

    @Query("UPDATE schedules SET weekly_plan_id = NULL WHERE weekly_plan_id = :planId")
    suspend fun unlinkSchedules(planId: Long)

    @Query("DELETE FROM schedules WHERE epoch_day < :day")
    suspend fun deleteSchedulesBefore(day: Long)

    @Query("DELETE FROM sessions WHERE epoch_day < :day")
    suspend fun deleteSessionsBefore(day: Long)

    @Query("DELETE FROM water_intake WHERE epoch_day < :day")
    suspend fun deleteWaterBefore(day: Long)

    @Query("SELECT * FROM sessions WHERE epoch_day BETWEEN :fromDay AND :toDay ORDER BY finished_at")
    fun observeSessions(fromDay: Long, toDay: Long): Flow<List<SessionEntity>>

    @Query(
        "SELECT MAX(completed_steps) FROM sessions " +
            "WHERE workout_id = :workoutId AND epoch_day = :day AND total_steps = :totalSteps",
    )
    suspend fun bestCompletedSteps(workoutId: Long, day: Long, totalSteps: Int): Int?

    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Query("SELECT * FROM water_intake WHERE epoch_day = :day")
    fun observeWater(day: Long): Flow<WaterEntity?>

    @Query("SELECT * FROM water_intake WHERE epoch_day = :day")
    suspend fun water(day: Long): WaterEntity?

    @Upsert
    suspend fun upsertWater(water: WaterEntity)

    @Query("SELECT * FROM profile WHERE id = 1")
    fun observeProfile(): Flow<ProfileEntity?>

    @Query("SELECT * FROM profile WHERE id = 1")
    suspend fun profile(): ProfileEntity?

    @Upsert
    suspend fun upsertProfile(profile: ProfileEntity)
}
