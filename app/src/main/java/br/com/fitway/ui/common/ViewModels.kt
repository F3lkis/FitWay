package br.com.fitway.ui.common

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import br.com.fitway.AppContainer
import br.com.fitway.FitWayApplication

fun CreationExtras.appContainer(): AppContainer = (this[APPLICATION_KEY] as FitWayApplication).container
