package com.example.trainingproject.presentation.ui.appdetails

import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.trainingproject.domain.appdetails.GetAppDetailsUseCase
import com.example.trainingproject.domain.applist.GetShowcaseAppsUseCase
import com.example.trainingproject.domain.appdetails.GetSimilarAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.Channel.Factory.BUFFERED
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import com.example.trainingproject.domain.appdetails.ObserveAppDetailsUseCase
import com.example.trainingproject.domain.appdetails.ToggleWishlistUseCase
import kotlinx.coroutines.flow.catch

@HiltViewModel
class AppDetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAppDetailsUseCase: GetAppDetailsUseCase,
    private val getSimilarAppsUseCase: GetSimilarAppsUseCase,
    private val getShowcaseAppsUseCase: GetShowcaseAppsUseCase,
    private val observeAppDetailsUseCase: ObserveAppDetailsUseCase,
    private val toggleWishlistUseCase: ToggleWishlistUseCase,
) : ViewModel() {

    private val _state = MutableStateFlow<AppDetailsState>(AppDetailsState.Loading)
    val state = _state.asStateFlow()

    private val _events = Channel<AppDetailsEvent>(BUFFERED)
    val events = _events.receiveAsFlow()

    private var loadingJob: Job? = null
    private var installJob: Job? = null

    private val appId: String = checkNotNull(savedStateHandle["appId"])

    init {
        observeAppDetails()
        getAppDetails()
    }

    fun showUnderDevelopmentMessage() {
        viewModelScope.launch {
            _events.send(AppDetailsEvent.UnderDevelopment)
        }
    }

    fun onBackClicked() {
        viewModelScope.launch {
            _events.send(AppDetailsEvent.NavigateBack)
        }
    }

    fun onShowcaseAppClicked(showcaseAppId: String) {
        viewModelScope.launch {
            _events.send(AppDetailsEvent.NavigateToShowcaseApp(showcaseAppId))
        }
    }

    fun collapseDescription() {
        _state.update { currentState ->
            if (currentState is AppDetailsState.Content) {
                currentState.copy(descriptionCollapsed = true)
            } else {
                currentState
            }
        }
    }

    fun onInstallClick() {
        val current = _state.value
        if (current !is AppDetailsState.Content) return

        if (current.installState is InstallState.Installing) {
            installJob?.cancel()
            installJob = null

            _state.update {
                if (it is AppDetailsState.Content) {
                    it.copy(installState = InstallState.NotInstalled)
                } else it
            }
        } else {
            installJob = viewModelScope.launch {
                emulateInstall()
            }
        }
    }

    private suspend fun emulateInstall() {
        try {
            for (progress in 0..100 step 5) {
                _state.update { currentState ->
                    if (currentState is AppDetailsState.Content) {
                        currentState.copy(installState = InstallState.Installing(progress))
                    } else {
                        currentState
                    }
                }
                delay(150.milliseconds)
            }

            _state.update { currentState ->
                if (currentState is AppDetailsState.Content) {
                    currentState.copy(installState = InstallState.Installed)
                } else {
                    currentState
                }
            }
        } catch (e: CancellationException) {
            throw e
        }
    }

    private fun observeAppDetails() {
        viewModelScope.launch {
            observeAppDetailsUseCase(appId)
                .catch { error ->
                    Log.e(
                        "AppDetailsViewModel",
                        "Failed to observe app details",
                        error,
                    )

                    if (_state.value !is AppDetailsState.Content) {
                        _state.value = AppDetailsState.Error
                    }
                }
                .collect { appDetails ->
                    _state.update { currentState ->
                        if (currentState is AppDetailsState.Content) {
                            currentState.copy(
                                appDetails = appDetails,
                            )
                        } else {
                            currentState
                        }
                    }
                }
        }
    }

    fun getAppDetails() {
        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            _state.value = AppDetailsState.Loading

            try {
                val similarApps = getSimilarAppsUseCase()
                val showcaseApps = getShowcaseAppsUseCase()
                val appDetails = getAppDetailsUseCase(appId)

                val currentState = _state.value
                _state.value = AppDetailsState.Content(
                    appDetails = appDetails,
                    similarApps = similarApps,
                    showcaseApps = showcaseApps,
                    descriptionCollapsed = (currentState as? AppDetailsState.Content)
                        ?.descriptionCollapsed ?: false,
                )

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.value = AppDetailsState.Error
                Log.e("AppDetailsViewModel", "Failed to load app details", e)
            }
        }
    }

    fun toggleWishlist() {
        viewModelScope.launch {
            try {
                toggleWishlistUseCase(appId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(
                    "AppDetailsViewModel",
                    "Failed to toggle wishlist",
                    e,
                )
            }
        }
    }
}