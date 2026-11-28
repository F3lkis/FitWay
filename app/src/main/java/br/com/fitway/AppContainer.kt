package br.com.fitway

import android.content.Context
import br.com.fitway.auth.CredentialManagerGoogleSignIn
import br.com.fitway.auth.GoogleSignIn
import br.com.fitway.data.CurrentZoneClock
import br.com.fitway.data.PartnerRepository
import br.com.fitway.data.TrainingRepository
import br.com.fitway.data.WorkoutRepository
import br.com.fitway.data.catalog.CatalogSeeder
import br.com.fitway.data.local.FitWayDatabase
import br.com.fitway.data.remote.FitWayApi
import br.com.fitway.data.remote.createHttpClient
import br.com.fitway.reminders.ReminderNotifier
import br.com.fitway.reminders.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.Clock

class AppContainer(
    context: Context,
    val clock: Clock = CurrentZoneClock,
    databaseFactory: (Context) -> FitWayDatabase = FitWayDatabase::create,
    val googleSignIn: GoogleSignIn = CredentialManagerGoogleSignIn(BuildConfig.GOOGLE_WEB_CLIENT_ID),
) {

    private val appContext = context.applicationContext

    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val database: FitWayDatabase by lazy { databaseFactory(appContext) }

    private val api by lazy { FitWayApi(createHttpClient(BuildConfig.API_BASE_URL)) }

    val workoutRepository by lazy { WorkoutRepository(database.workoutDao(), api) }

    val trainingRepository by lazy { TrainingRepository(database.trainingDao(), clock) }

    val partnerRepository by lazy { PartnerRepository(api) }

    val catalogSeeder by lazy { CatalogSeeder(database, trainingRepository) }

    val reminderScheduler by lazy { ReminderScheduler(appContext, clock) }

    val reminderNotifier by lazy { ReminderNotifier(appContext, trainingRepository) }

    fun start() {
        appScope.launch {
            catalogSeeder.seedIfNeeded()
            trainingRepository.purgeHistory()
            reminderScheduler.sync(trainingRepository.profile())
        }
    }
}
