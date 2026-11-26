package br.com.fitway

import android.app.Application
import androidx.annotation.VisibleForTesting

open class FitWayApplication : Application() {

    lateinit var container: AppContainer
        @VisibleForTesting set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        startBackgroundWork()
    }

    protected open fun startBackgroundWork() = container.start()
}
