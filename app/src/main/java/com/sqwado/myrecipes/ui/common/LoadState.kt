package com.sqwado.myrecipes.ui.common

/**
 * État de chargement générique exposé par les ViewModels.
 */
sealed class LoadState<out T> {
    data object Idle : LoadState<Nothing>()
    data object Loading : LoadState<Nothing>()
    data class Success<T>(val data: T) : LoadState<T>()
    data object Empty : LoadState<Nothing>()
    data object Error : LoadState<Nothing>()
}
