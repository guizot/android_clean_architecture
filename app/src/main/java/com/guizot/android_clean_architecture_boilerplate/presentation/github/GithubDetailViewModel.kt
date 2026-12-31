package com.guizot.android_clean_architecture_boilerplate.presentation.github

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.ObserveGithubDetailUseCase
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.ToggleFavoriteUserUseCase
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserDetailUi
import com.guizot.android_clean_architecture_boilerplate.presentation.mappers.toDomain
import com.guizot.android_clean_architecture_boilerplate.presentation.mappers.toEntity
import com.guizot.android_clean_architecture_boilerplate.presentation.mappers.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class GithubDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val observeGithubDetailUseCase: ObserveGithubDetailUseCase,
    private val toggleFavoriteUserUseCase: ToggleFavoriteUserUseCase,
) : ViewModel() {

    private val username: String = savedStateHandle.get<String>("username").orEmpty()
    private val retryTrigger = MutableStateFlow(0)

    val uiState: StateFlow<GithubDetail.UiState> = retryTrigger
        .flatMapLatest {
            if (username.isBlank()) {
                flowOf(GithubDetail.UiState.Error("Username is missing"))
            } else {
                observeGithubDetailUseCase(username)
                    .map { result ->
                        result.fold(
                            onSuccess = { data ->
                                GithubDetail.UiState.Success(
                                    detail = data.detail.toUi(),
                                    isFavorite = data.isFavorite,
                                )
                            },
                            onFailure = { error ->
                                GithubDetail.UiState.Error(
                                    error.message ?: "Failed to load user detail"
                                )
                            },
                        )
                    }
                    .onStart { emit(GithubDetail.UiState.Loading) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = GithubDetail.UiState.Loading,
        )

    private val _effects = Channel<GithubDetail.Effect>(Channel.BUFFERED)
    val effects: Flow<GithubDetail.Effect> = _effects.receiveAsFlow()

    fun onEvent(event: GithubDetail.Event) {
        when (event) {
            GithubDetail.Event.Retry -> {
                retryTrigger.update { it + 1 }
            }
            GithubDetail.Event.ToggleFavorite -> {
                val current = uiState.value as? GithubDetail.UiState.Success ?: return
                viewModelScope.launch {
                    val saved = toggleFavoriteUserUseCase(
                        user = current.detail.toEntity().toDomain(),
                        isCurrentlyFavorite = current.isFavorite,
                    )
                    val message = if (saved) {
                        "Added ${current.detail.login.orEmpty()} to favorites"
                    } else {
                        "Removed ${current.detail.login.orEmpty()} from favorites"
                    }
                    _effects.send(GithubDetail.Effect.ShowSnackbar(message))
                }
            }
        }
    }
}

object GithubDetail {
    sealed interface UiState {
        data object Loading : UiState
        data class Success(
            val detail: UserDetailUi,
            val isFavorite: Boolean,
        ) : UiState
        data class Error(val message: String) : UiState
    }

    sealed interface Event {
        data object Retry : Event
        data object ToggleFavorite : Event
    }

    sealed interface Effect {
        data class ShowSnackbar(val message: String) : Effect
    }
}
