package com.obpiub.vkeducationpractice.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.obpiub.vkeducationpractice.R
import com.obpiub.vkeducationpractice.domain.AppsRepository
import com.obpiub.vkeducationpractice.domain.CatalogApp
import com.obpiub.vkeducationpractice.domain.GetAppDetailsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    repository: AppsRepository,
    private val getAppDetails: GetAppDetailsUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {
    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state = _state.asStateFlow()
    private val messages = Channel<Int>(Channel.BUFFERED)
    val messageIds = messages.receiveAsFlow()
    private var installJob: Job? = null
    private val appId: String = checkNotNull(savedStateHandle["appId"])
    private var showcasePages = emptyList<List<CatalogApp>>()

    init {
        viewModelScope.launch {
            getAppDetails.observe(appId)
                .catch { error ->
                    if (error is CancellationException) throw error
                    showLoadError(error)
                }
                .collect { app ->
                    _state.update { current ->
                        if (current is AppDetailsState.Content) current.copy(app = app)
                        else AppDetailsState.Content(app, showcasePages)
                    }
                }
        }
        viewModelScope.launch {
            try {
                getAppDetails(appId)
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                showLoadError(error)
                if (_state.value !is AppDetailsState.Content) return@launch
            }
            try {
                showcasePages = repository.getCatalog().filter { it.id != appId }.chunked(3)
                _state.update { current ->
                    if (current is AppDetailsState.Content) current.copy(showcasePages = showcasePages)
                    else current
                }
            } catch (_: IOException) {
            } catch (_: HttpException) {
            }
        }
    }

    private fun showLoadError(error: Throwable) {
        if (_state.value is AppDetailsState.Content) {
            messages.trySend(R.string.app_details_refresh_error)
            return
        }
        _state.value = when {
            error is HttpException && error.code() == 404 ->
                AppDetailsState.NotFound("Приложение не найдено")
            error is HttpException -> AppDetailsState.Error("Ошибка сервера: ${error.code()}")
            else -> AppDetailsState.Error("Не удалось загрузить приложение")
        }
    }

    fun onWishlistClick() {
        if (_state.value !is AppDetailsState.Content) return
        viewModelScope.launch {
            try {
                getAppDetails.toggleWishlist(appId)
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                messages.trySend(R.string.app_details_wishlist_error)
            }
        }
    }

    private fun updateInstallState(installState: InstallState) {
        _state.update { current ->
            if (current is AppDetailsState.Content) current.copy(installState = installState)
            else current
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        when (current.installState) {
            InstallState.NotInstalled -> {
                updateInstallState(InstallState.Installing(0))
                installJob = viewModelScope.launch {
                    emulateInstall()
                }
            }

            is InstallState.Installing -> {
                installJob?.cancel()
                installJob = null
                updateInstallState(InstallState.NotInstalled)
            }

            InstallState.Installed -> Unit
        }
    }

    private suspend fun emulateInstall() {
        for (progress in 5..100 step 5) {
            delay(150)
            updateInstallState(InstallState.Installing(progress))
        }
        updateInstallState(InstallState.Installed)
    }
}
