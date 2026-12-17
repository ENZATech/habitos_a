package com.enzatech.habitos.di

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import com.enzatech.habitos.HabitOSApp

/**
 * Creates a [ViewModelProvider.Factory] backed by [AppContainer].
 */
inline fun <reified VM : ViewModel> habitOSViewModelFactory(
    container: AppContainer,
    crossinline create: (AppContainer) -> VM,
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(VM::class.java)) {
            "Unexpected ViewModel class: ${modelClass.name}"
        }
        return create(container) as T
    }
}

/**
 * Creates a [ViewModelProvider.Factory] backed by [AppContainer] and [SavedStateHandle].
 */
inline fun <reified VM : ViewModel> habitOSSavedStateViewModelFactory(
    container: AppContainer,
    crossinline create: (AppContainer, SavedStateHandle) -> VM,
): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
        require(modelClass.isAssignableFrom(VM::class.java)) {
            "Unexpected ViewModel class: ${modelClass.name}"
        }
        return create(container, extras.createSavedStateHandle()) as T
    }
}

@Composable
fun rememberAppContainer(): AppContainer {
    val app = LocalContext.current.applicationContext as HabitOSApp
    return app.container
}
