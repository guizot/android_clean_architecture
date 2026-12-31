package com.guizot.android_clean_architecture_boilerplate.presentation.github

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.guizot.android_clean_architecture_boilerplate.domain.repositories.GithubRepository
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserEntityUi
import com.guizot.android_clean_architecture_boilerplate.presentation.mappers.toDomain
import com.guizot.android_clean_architecture_boilerplate.presentation.mappers.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GithubFavoriteViewModel @Inject constructor(
    private val githubRepository: GithubRepository,
) : ViewModel() {

    val uiState: StateFlow<GithubFavorite.UiState> = githubRepository
        .getAllUsers()
        .map { users ->
            GithubFavorite.UiState(
                isLoading = false,
                users = users.map { it.toUi() },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = GithubFavorite.UiState(isLoading = true),
        )

    private val _navigation = Channel<GithubFavorite.Navigation>(Channel.BUFFERED)
    val navigation: Flow<GithubFavorite.Navigation> = _navigation.receiveAsFlow()

    private val _effects = Channel<GithubFavorite.Effect>(Channel.BUFFERED)
    val effects: Flow<GithubFavorite.Effect> = _effects.receiveAsFlow()

    fun onEvent(event: GithubFavorite.Event) {
        when (event) {
            is GithubFavorite.Event.GoToDetail -> {
                viewModelScope.launch {
                    _navigation.send(GithubFavorite.Navigation.GoToDetail(event.username))
                }
            }
            is GithubFavorite.Event.DeleteUser -> {
                viewModelScope.launch {
                    githubRepository.deleteUser(event.user.toDomain())
                    _effects.send(GithubFavorite.Effect.ShowUndoDelete(event.user))
                }
            }
            is GithubFavorite.Event.UndoDelete -> {
                viewModelScope.launch {
                    githubRepository.insertUser(event.user.toDomain())
                }
            }
        }
    }
}

object GithubFavorite {
    data class UiState(
        val isLoading: Boolean = false,
        val users: List<UserEntityUi> = emptyList(),
    )

    sealed interface Navigation {
        data class GoToDetail(val username: String) : Navigation
    }

    sealed interface Event {
        data class GoToDetail(val username: String) : Event
        data class DeleteUser(val user: UserEntityUi) : Event
        data class UndoDelete(val user: UserEntityUi) : Event
    }

    sealed interface Effect {
        data class ShowUndoDelete(val deletedUser: UserEntityUi) : Effect
    }
}
