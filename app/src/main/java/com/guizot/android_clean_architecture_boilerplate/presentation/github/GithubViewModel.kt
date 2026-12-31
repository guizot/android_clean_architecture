package com.guizot.android_clean_architecture_boilerplate.presentation.github

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.SearchUsersUseCase
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserUi
import com.guizot.android_clean_architecture_boilerplate.presentation.mappers.toUi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class GithubViewModel @Inject constructor(
    private val searchUsersUseCase: SearchUsersUseCase,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearchActive = MutableStateFlow(false)
    val isSearchActive: StateFlow<Boolean> = _isSearchActive.asStateFlow()

    val usersPagingState: Flow<PagingData<UserUi>> = _searchQuery
        .debounce(500L)
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { query ->
            searchUsersUseCase(query)
        }
        .map { pagingData ->
            pagingData.map { it.toUi() }
        }
        .cachedIn(viewModelScope)

    private val _navigation = Channel<GithubList.Navigation>(Channel.BUFFERED)
    val navigation: Flow<GithubList.Navigation> = _navigation.receiveAsFlow()

    fun onEvent(event: GithubList.Event) {
        when (event) {
            is GithubList.Event.GoToDetail -> {
                viewModelScope.launch {
                    _navigation.send(GithubList.Navigation.GoToDetail(event.username))
                }
            }
            is GithubList.Event.SearchQueryChanged -> {
                _searchQuery.value = event.query
            }
            GithubList.Event.ToggleSearch -> {
                val willBeActive = !_isSearchActive.value
                _isSearchActive.update { willBeActive }
                if (!willBeActive) {
                    _searchQuery.value = ""
                }
            }
            GithubList.Event.ClearSearch -> {
                _searchQuery.value = ""
            }
        }
    }
}

object GithubList {
    sealed interface Navigation {
        data class GoToDetail(val username: String?) : Navigation
    }

    sealed interface Event {
        data class GoToDetail(val username: String?) : Event
        data class SearchQueryChanged(val query: String) : Event
        data object ToggleSearch : Event
        data object ClearSearch : Event
    }
}
