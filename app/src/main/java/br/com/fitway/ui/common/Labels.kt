package br.com.fitway.ui.common

import androidx.annotation.StringRes
import br.com.fitway.R
import br.com.fitway.domain.model.FitnessLevel
import br.com.fitway.domain.model.TrainingEnvironment

@StringRes
fun TrainingEnvironment.labelRes(): Int = when (this) {
    TrainingEnvironment.HOME -> R.string.environment_home
    TrainingEnvironment.GYM -> R.string.environment_gym
    TrainingEnvironment.OUTDOOR -> R.string.environment_outdoor
    TrainingEnvironment.WORK -> R.string.environment_work
}

@StringRes
fun FitnessLevel.labelRes(): Int = when (this) {
    FitnessLevel.BEGINNER -> R.string.level_beginner
    FitnessLevel.INTERMEDIATE -> R.string.level_intermediate
    FitnessLevel.ADVANCED -> R.string.level_advanced
}
