package br.com.fitway.data.catalog

import br.com.fitway.domain.model.Exercise
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.Placement
import br.com.fitway.domain.model.TrainingEnvironment
import br.com.fitway.domain.model.Workout
import br.com.fitway.domain.model.WorkoutKind

object WorkoutCatalog {

    private fun timed(name: String, seconds: Int, image: String, rest: Int = 10) =
        Exercise(name = name, sets = 1, durationSeconds = seconds, restSeconds = rest, imageKey = image)

    private fun reps(name: String, reps: Int, image: String, rest: Int = 20) =
        Exercise(name = name, sets = 1, reps = reps, restSeconds = rest, imageKey = image)

    private val jumpingJacks30 = timed("Polichinelo", 30, "jumping_jacks")
    private val squats60 = timed("Agachamentos", 60, "squats")
    private val biceps30 = timed("Bíceps", 30, "biceps")

    val workouts: List<Workout> = listOf(
        Workout(
            catalogKey = "treino-de-pernas",
            title = "Treino de Pernas",
            description = "A parte inferior do abdômen e os quadris são as áreas do corpo mais difíceis de reduzir " +
                "durante uma dieta. Ainda assim, essa região é especialmente focada nas pernas como um todo, " +
                "é possível perder peso mesmo sem utilizar equipamentos.",
            environment = TrainingEnvironment.OUTDOOR,
            level = FitnessLevel.INTERMEDIATE,
            durationMinutes = 20,
            calories = 95,
            rounds = 8,
            goal = "8 rodadas",
            imageKey = "legs",
            placement = Placement.TRENDING,
            exercises = listOf(jumpingJacks30, squats60, biceps30),
        ),
        Workout(
            catalogKey = "treino-na-academia",
            title = "Treino na Academia",
            description = "Circuito com pesos livres para trabalhar pernas, ombros e braços na mesma sessão.",
            environment = TrainingEnvironment.GYM,
            level = FitnessLevel.INTERMEDIATE,
            durationMinutes = 40,
            calories = 600,
            rounds = 7,
            goal = "7 rodadas",
            imageKey = "gym",
            placement = Placement.TRENDING,
            exercises = listOf(
                reps("Agachamento com peso", 12, "squat_gym", rest = 45),
                reps("Desenvolvimento de ombros", 12, "shoulders", rest = 45),
                reps("Rosca bíceps", 12, "biceps", rest = 45),
                timed("Prancha", 45, "plank", rest = 45),
            ),
        ),
        Workout(
            catalogKey = "melhor-treino-em-casa",
            title = "Melhor Treino em Casa",
            description = "Sem equipamentos: agachamentos, flexões, abdominais e prancha para treinar o corpo todo " +
                "na sala de casa.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 25,
            calories = 180,
            rounds = 7,
            goal = "7 rodadas",
            imageKey = "home_banner",
            placement = Placement.BANNER,
            exercises = listOf(
                timed("Agachamentos", 45, "squats", rest = 15),
                reps("Flexões", 12, "pushups", rest = 15),
                reps("Abdominais", 15, "abs", rest = 15),
                timed("Prancha", 30, "plank", rest = 15),
            ),
        ),
        Workout(
            catalogKey = "abdominais",
            title = "Abdominais",
            description = "Fortalece o core com abdominais e prancha, sem precisar de equipamentos.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 10,
            calories = 70,
            rounds = 5,
            goal = "75 abdominais",
            imageKey = "abs",
            exercises = listOf(reps("Abdominais", 15, "abs"), timed("Prancha", 30, "plank", rest = 20)),
        ),
        Workout(
            catalogKey = "prancha-experiente",
            title = "Prancha",
            description = "Prancha isométrica longa para quem já tem o core forte.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.ADVANCED,
            durationMinutes = 5,
            calories = 40,
            rounds = 3,
            goal = "3 × 1 minuto",
            imageKey = "plank",
            exercises = listOf(timed("Prancha", 60, "plank", rest = 30)),
        ),
        Workout(
            catalogKey = "ombros",
            title = "Ombros",
            description = "Desenvolvimento com halteres para ombros mais fortes e estáveis.",
            environment = TrainingEnvironment.GYM,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 10,
            calories = 60,
            rounds = 9,
            goal = "9 séries de 12",
            imageKey = "shoulders",
            exercises = listOf(reps("Desenvolvimento de ombros", 12, "shoulders", rest = 30)),
        ),
        Workout(
            catalogKey = "biceps",
            title = "Bíceps",
            description = "Rosca direta, rosca martelo e flexões para braços mais definidos.",
            environment = TrainingEnvironment.GYM,
            level = FitnessLevel.INTERMEDIATE,
            durationMinutes = 30,
            calories = 150,
            rounds = 8,
            goal = "192 roscas",
            imageKey = "biceps",
            exercises = listOf(
                reps("Rosca bíceps", 12, "biceps", rest = 45),
                reps("Rosca martelo", 12, "biceps", rest = 45),
                reps("Flexões", 10, "pushups", rest = 45),
            ),
        ),
        Workout(
            catalogKey = "flexoes",
            title = "Flexões",
            description = "Cinco séries de 20 flexões para peito, ombros e tríceps.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.INTERMEDIATE,
            durationMinutes = 10,
            calories = 80,
            rounds = 5,
            goal = "100 Flexões",
            imageKey = "pushups",
            exercises = listOf(reps("Flexões", 20, "pushups", rest = 60)),
        ),
        Workout(
            catalogKey = "agachamento",
            title = "Agachamento",
            description = "Agachamento com kettlebell para pernas e glúteos.",
            environment = TrainingEnvironment.GYM,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 3,
            calories = 25,
            rounds = 2,
            goal = "20 Agachamentos",
            imageKey = "squat_gym",
            exercises = listOf(reps("Agachamento com peso", 10, "squat_gym", rest = 45)),
        ),
        Workout(
            catalogKey = "prancha-iniciante",
            title = "Prancha",
            description = "Prancha curta para começar a fortalecer o core.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 3,
            calories = 15,
            rounds = 3,
            goal = "3 × 30 segundos",
            imageKey = "plank_home",
            exercises = listOf(timed("Prancha", 30, "plank_home", rest = 30)),
        ),
        Workout(
            catalogKey = "aquecimento-perna",
            kind = WorkoutKind.WARMUP,
            title = "Perna",
            description = "Ativa as pernas antes do treino com movimentos leves.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 10,
            calories = 40,
            rounds = 5,
            goal = "5 rodadas",
            imageKey = "warmup_legs",
            exercises = listOf(timed("Afundo", 30, "warmup_legs"), jumpingJacks30, timed("Agachamento livre", 30, "squats")),
        ),
        Workout(
            catalogKey = "aquecimento-costas",
            kind = WorkoutKind.WARMUP,
            title = "Costas",
            description = "Mobilidade e alongamento para a coluna e os ombros.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 5,
            calories = 20,
            rounds = 4,
            goal = "4 rodadas",
            imageKey = "warmup_back",
            exercises = listOf(timed("Alongamento de costas", 45, "warmup_back"), timed("Prancha", 20, "plank")),
        ),
        Workout(
            catalogKey = "desafio-prancha",
            kind = WorkoutKind.CHALLENGE,
            title = "Desafio da Prancha",
            description = "Segure a prancha pelo maior tempo possível durante cinco minutos, descansando só o necessário.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.INTERMEDIATE,
            durationMinutes = 5,
            calories = 40,
            goal = "5 minutos",
            imageKey = "plank",
            exercises = listOf(timed("Prancha", 60, "plank", rest = 15)),
        ),
        Workout(
            catalogKey = "desafio-corrida",
            kind = WorkoutKind.CHALLENGE,
            title = "Desafio Corrida",
            description = "Vinte minutos de cardio em ritmo constante para melhorar o fôlego.",
            environment = TrainingEnvironment.OUTDOOR,
            level = FitnessLevel.INTERMEDIATE,
            durationMinutes = 20,
            calories = 220,
            goal = "20 minutos",
            imageKey = "legs",
            exercises = listOf(timed("Polichinelo", 60, "jumping_jacks")),
        ),
        Workout(
            catalogKey = "desafio-agachamento",
            kind = WorkoutKind.CHALLENGE,
            title = "Desafio Agachamento",
            description = "Quantos agachamentos você consegue fazer em dez minutos?",
            environment = TrainingEnvironment.GYM,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 10,
            calories = 90,
            goal = "10 minutos",
            imageKey = "squat_gym",
            exercises = listOf(squats60),
        ),
        Workout(
            catalogKey = "desafio-polichinelo",
            kind = WorkoutKind.CHALLENGE,
            title = "Desafio do Polichinelo",
            description = "Fazer polichinelo, acelera o gasto calórico, melhora o condicionamento cardiorrespiratório " +
                "e ativa vários grupos musculares ao mesmo tempo.  Este é um exercício calistênico e pliométrico " +
                "que traz diversos efeitos positivos.",
            environment = TrainingEnvironment.HOME,
            level = FitnessLevel.BEGINNER,
            durationMinutes = 20,
            calories = 180,
            goal = "20 minutos",
            imageKey = "legs",
            exercises = listOf(jumpingJacks30),
        ),
    )

    val starterPlan: Map<Long, List<String>> = mapOf(
        0L to listOf("flexoes", "agachamento", "prancha-iniciante"),
        1L to listOf("aquecimento-perna", "treino-de-pernas"),
        3L to listOf("abdominais", "ombros"),
        4L to listOf("desafio-polichinelo"),
        6L to listOf("melhor-treino-em-casa"),
    )

    val withIds: List<Workout> by lazy {
        workouts.mapIndexed { index, workout ->
            workout.copy(
                id = index + 1L,
                exercises = workout.exercises.mapIndexed { i, exercise -> exercise.copy(id = (index + 1L) * 100 + i) },
            )
        }
    }

    fun byKey(catalogKey: String): Workout = withIds.first { it.catalogKey == catalogKey }
}
