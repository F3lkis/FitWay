package br.com.fitway.data

import br.com.fitway.data.local.entity.ExerciseEntity
import br.com.fitway.data.local.entity.ProfileEntity
import br.com.fitway.data.local.entity.SessionEntity
import br.com.fitway.data.local.entity.WeeklyPlanEntity
import br.com.fitway.data.local.entity.WorkoutEntity
import br.com.fitway.data.local.entity.WorkoutWithExercises
import br.com.fitway.data.remote.GymDto
import br.com.fitway.data.remote.ProfessionalDto
import br.com.fitway.data.remote.SharedExerciseDto
import br.com.fitway.data.remote.SharedWorkoutDto
import br.com.fitway.domain.model.Exercise
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.domain.model.Gym
import br.com.fitway.domain.model.Professional
import br.com.fitway.domain.model.UserProfile
import br.com.fitway.domain.model.WeeklyPlan
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutSession
import java.time.DayOfWeek
import java.time.LocalDate

fun WorkoutWithExercises.toDomain(): Workout = Workout(
    id = workout.id,
    title = workout.title,
    description = workout.description,
    environment = workout.environment,
    level = workout.level,
    audience = workout.audience,
    durationMinutes = workout.durationMinutes,
    exercises = exercises.sortedBy { it.position }.map { it.toDomain() },
    updatedAt = workout.updatedAt,
    kind = workout.kind,
    goal = workout.goal,
    calories = workout.calories,
    rounds = workout.rounds,
    imageKey = workout.imageKey,
    catalogKey = workout.catalogKey,
    placement = workout.placement,
)

fun ExerciseEntity.toDomain(): Exercise = Exercise(
    id = id,
    name = name,
    sets = sets,
    reps = reps,
    durationSeconds = durationSeconds,
    restSeconds = restSeconds,
    notes = notes,
    imageKey = imageKey,
)

fun Workout.toEntity(updatedAt: Long): WorkoutEntity = WorkoutEntity(
    id = id,
    title = title,
    description = description,
    environment = environment,
    level = level,
    audience = audience,
    durationMinutes = durationMinutes,
    updatedAt = updatedAt,
    kind = kind,
    goal = goal,
    calories = calories,
    rounds = rounds,
    imageKey = imageKey,
    catalogKey = catalogKey,
    placement = placement,
)

fun Exercise.toEntity(): ExerciseEntity = ExerciseEntity(
    workoutId = 0,
    position = 0,
    name = name,
    sets = sets,
    reps = reps,
    durationSeconds = durationSeconds,
    restSeconds = restSeconds,
    notes = notes,
    imageKey = imageKey,
)

fun Workout.toSharedDto(): SharedWorkoutDto = SharedWorkoutDto(
    title = title,
    description = description,
    environment = environment,
    level = level,
    audience = audience,
    durationMinutes = durationMinutes,
    exercises = exercises.map {
        SharedExerciseDto(
            name = it.name,
            sets = it.sets,
            reps = it.reps,
            durationSeconds = it.durationSeconds,
            restSeconds = it.restSeconds,
            notes = it.notes,
        )
    },
)

fun SharedWorkoutDto.toDomain(): Workout = Workout(
    title = title,
    description = description,
    environment = environment,
    level = level,
    audience = audience,
    durationMinutes = durationMinutes,
    exercises = exercises.map {
        Exercise(
            name = it.name,
            sets = it.sets,
            reps = it.reps,
            durationSeconds = it.durationSeconds,
            restSeconds = it.restSeconds,
            notes = it.notes,
        )
    },
)

fun GymDto.toDomain(): Gym = Gym(id, name, address, latitude, longitude)

fun ProfessionalDto.toDomain(): Professional = Professional(id, name, specialty, gymId)

fun SessionEntity.toDomain(): WorkoutSession = WorkoutSession(
    id = id,
    workoutId = workoutId,
    date = LocalDate.ofEpochDay(epochDay),
    startedAt = startedAt,
    finishedAt = finishedAt,
    completedSteps = completedSteps,
    totalSteps = totalSteps,
    durationSeconds = durationSeconds,
    calories = calories,
)

fun WorkoutSession.toEntity(): SessionEntity = SessionEntity(
    id = id,
    workoutId = workoutId,
    epochDay = date.toEpochDay(),
    startedAt = startedAt,
    finishedAt = finishedAt,
    completedSteps = completedSteps,
    totalSteps = totalSteps,
    durationSeconds = durationSeconds,
    calories = calories,
)

fun ProfileEntity.toDomain(): UserProfile = UserProfile(
    account = email?.let { GoogleAccount(name = name, email = it) },
    preferredEnvironment = preferredEnvironment,
    waterGoal = waterGoal,
    onboardingDone = onboardingDone,
    remindersEnabled = remindersEnabled,
    reminderMinutes = reminderMinutes,
    localName = if (email == null) name else "",
)

fun WeeklyPlanEntity.toDomain(): WeeklyPlan = WeeklyPlan(
    id = id,
    workoutId = workoutId,
    dayOfWeek = DayOfWeek.of(dayOfWeek),
    startDate = LocalDate.ofEpochDay(startEpochDay),
)

fun UserProfile.toEntity(): ProfileEntity = ProfileEntity(
    name = displayName,
    preferredEnvironment = preferredEnvironment,
    waterGoal = waterGoal,
    onboardingDone = onboardingDone,
    email = account?.email,
    remindersEnabled = remindersEnabled,
    reminderMinutes = reminderMinutes,
)
