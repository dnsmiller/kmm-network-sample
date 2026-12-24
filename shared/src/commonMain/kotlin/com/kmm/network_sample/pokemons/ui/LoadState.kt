package com.kmm.network_sample.pokemons.ui

import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data object Empty : LoadState<Nothing>
    data class Failed(val message: String) : LoadState<Nothing>
    data class Data<T>(
        val value: T,
        val refreshing: Boolean = false,
        val refreshError: String? = null
    ) : LoadState<T>
}

/** Owned by a Decompose component. All refresh actions run on the main thread. */
internal class ScreenLoader<T : Any>(
    private val scope: CoroutineScope,
    private val errorMessage: (Throwable) -> String,
    private val load: suspend () -> T?
) {
    private val current = MutableValue<LoadState<T>>(LoadState.Empty)
    val state: Value<LoadState<T>> = current

    init {
        refresh()
    }

    fun refresh() {
        val previous = current.value
        val data = previous as? LoadState.Data
        if (previous == LoadState.Loading || data?.refreshing == true) return

        current.value = data?.copy(refreshing = true, refreshError = null) ?: LoadState.Loading
        scope.launch {
            // Both clients can fail during loading or mapping. Show a retry and propagate cancellation.
            @Suppress("TooGenericExceptionCaught")
            try {
                val result = load()
                ensureActive()
                current.value = result?.let { LoadState.Data(it) } ?: LoadState.Empty
            } catch (e: CancellationException) {
                current.value = previous
                throw e
            } catch (e: Exception) {
                ensureActive()
                val message = errorMessage(e)
                current.value = data?.copy(refreshError = message) ?: LoadState.Failed(message)
            }
        }
    }
}
