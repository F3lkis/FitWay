package br.com.fitway

import android.content.Context
import br.com.fitway.auth.GoogleSignIn
import br.com.fitway.auth.GoogleSignInResult
import br.com.fitway.data.local.FitWayDatabase
import br.com.fitway.domain.model.GoogleAccount
import kotlinx.coroutines.runBlocking
import org.robolectric.RuntimeEnvironment
import java.time.Clock
import java.time.LocalDate
import java.time.ZoneOffset

class FakeGoogleSignIn(var result: GoogleSignInResult, override val isConfigured: Boolean = true) : GoogleSignIn {
    var signOutCalls = 0
        private set

    override suspend fun signIn(activityContext: Context): GoogleSignInResult = result

    override suspend fun signOut(context: Context) {
        signOutCalls += 1
    }
}

object TestApp {

    val TODAY: LocalDate = LocalDate.of(2026, 11, 24)

    val ACCOUNT = GoogleAccount("João Gomes", "joao@example.com")

    fun install(
        today: LocalDate = TODAY,
        onboardingDone: Boolean = true,
        account: GoogleAccount? = ACCOUNT,
        googleSignIn: GoogleSignIn = FakeGoogleSignIn(GoogleSignInResult.Cancelled),
    ): AppContainer {
        val app = RuntimeEnvironment.getApplication() as FitWayApplication
        val clock = Clock.fixed(today.atTime(9, 0).toInstant(ZoneOffset.UTC), ZoneOffset.UTC)
        val container = AppContainer(app, clock, { FitWayDatabase.inMemory(it) }, googleSignIn)
        app.container = container
        runBlocking {
            container.catalogSeeder.seedIfNeeded()
            if (onboardingDone) container.trainingRepository.completeOnboarding()
            account?.let { container.trainingRepository.signIn(it) }
        }
        return container
    }

    fun AppContainer.workoutId(catalogKey: String): Long =
        runBlocking { requireNotNull(database.workoutDao().idOfCatalogKey(catalogKey)) }
}
