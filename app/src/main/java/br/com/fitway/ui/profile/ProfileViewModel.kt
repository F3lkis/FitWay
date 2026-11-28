package br.com.fitway.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.com.fitway.R
import br.com.fitway.auth.GoogleSignIn
import br.com.fitway.auth.GoogleSignInResult
import br.com.fitway.data.TrainingRepository
import br.com.fitway.domain.model.GoogleAccount
import br.com.fitway.reminders.ReminderScheduler
import br.com.fitway.ui.common.appContainer
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val account: GoogleAccount?,
    val remindersEnabled: Boolean,
    val reminderMinutes: Int,
    val signingIn: Boolean,
    val name: String = account?.name.orEmpty(),
    val googleUnavailable: Boolean = false,
) {
    val isIdentified: Boolean get() = account != null || name.isNotBlank()
}

class ProfileViewModel(
    private val training: TrainingRepository,
    private val googleSignIn: GoogleSignIn,
    private val reminderScheduler: ReminderScheduler,
) : ViewModel() {

    private val signingIn = MutableStateFlow(false)
    private val googleUnavailable = MutableStateFlow(!googleSignIn.isConfigured)

    val uiState: StateFlow<ProfileUiState?> = combine(training.observeProfile(), signingIn, googleUnavailable) { profile, busy, unavailable ->
        ProfileUiState(profile.account, profile.remindersEnabled, profile.reminderMinutes, busy, profile.displayName, unavailable)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val errors = Channel<Int>(Channel.BUFFERED)

    val errorMessages: Flow<Int> = errors.receiveAsFlow()

    fun signIn(activityContext: Context) {
        if (signingIn.value) return
        viewModelScope.launch {
            signingIn.value = true
            try {
                when (val result = googleSignIn.signIn(activityContext)) {
                    is GoogleSignInResult.Success -> training.signIn(result.account)
                    GoogleSignInResult.Cancelled -> Unit
                    GoogleSignInResult.NotConfigured -> googleFailed(R.string.profile_error_not_configured)
                    GoogleSignInResult.NoAccount -> googleFailed(R.string.profile_error_no_account)
                    is GoogleSignInResult.Failure -> googleFailed(R.string.profile_error_generic)
                }
            } finally {
                signingIn.value = false
            }
        }
    }

    private suspend fun googleFailed(message: Int) {
        googleUnavailable.value = true
        errors.send(message)
    }

    fun continueWithName(name: String) {
        viewModelScope.launch {
            if (!training.signInWithName(name)) errors.send(R.string.login_name_error)
        }
    }

    private val signOuts = Channel<Unit>(Channel.BUFFERED)

    val signedOut: Flow<Unit> = signOuts.receiveAsFlow()

    fun signOut(context: Context) {
        viewModelScope.launch {
            googleSignIn.signOut(context.applicationContext)
            training.signOut()
            signOuts.send(Unit)
        }
    }

    fun setReminder(enabled: Boolean, minutesOfDay: Int) {
        viewModelScope.launch {
            training.setReminder(enabled, minutesOfDay)
            reminderScheduler.sync(training.profile())
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ProfileViewModel(container.trainingRepository, container.googleSignIn, container.reminderScheduler)
            }
        }
    }
}
