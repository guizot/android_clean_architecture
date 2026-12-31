package com.guizot.android_clean_architecture_boilerplate.github

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserDetail
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserEntity
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.ObserveGithubDetailUseCase
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.SearchUsersUseCase
import com.guizot.android_clean_architecture_boilerplate.domain.usecases.ToggleFavoriteUserUseCase
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubDetail
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubDetailViewModel
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubFavorite
import com.guizot.android_clean_architecture_boilerplate.presentation.github.GithubFavoriteViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GithubUseCasesAndViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun sampleDetail() = UserDetail(
        login = "torvalds",
        id = 1024025,
        nodeId = null,
        avatarUrl = "https://avatars.githubusercontent.com/u/1024025",
        gravatarId = null,
        url = "https://api.github.com/users/torvalds",
        htmlUrl = "https://github.com/torvalds",
        followersUrl = null,
        followingUrl = null,
        gistsUrl = null,
        starredUrl = null,
        subscriptionsUrl = null,
        organizationsUrl = null,
        reposUrl = null,
        eventsUrl = null,
        receivedEventsUrl = null,
        type = "User",
        siteAdmin = false,
        name = "Linus Torvalds",
        company = "Linux Foundation",
        blog = null,
        location = "Portland, OR",
        email = null,
        hireable = null,
        bio = null,
        twitterUsername = null,
        publicRepos = 7,
        publicGists = 0,
        followers = 200000,
        following = 0,
        createdAt = "2011-09-03T15:26:22Z",
        updatedAt = null,
    )

    @Test
    fun `SearchUsersUseCase normalizes blank query to default`() {
        assertEquals(SearchUsersUseCase.DEFAULT_QUERY, SearchUsersUseCase.normalizeQuery(""))
        assertEquals(SearchUsersUseCase.DEFAULT_QUERY, SearchUsersUseCase.normalizeQuery("   "))
        assertEquals("octocat", SearchUsersUseCase.normalizeQuery("  octocat  "))
    }

    @Test
    fun `GithubDetailViewModel reactively toggles favorite state without duplicate collectors`() = runTest {
        val repo = FakeGithubRepository().apply {
            detailResult = Result.success(sampleDetail())
        }
        val viewModel = GithubDetailViewModel(
            savedStateHandle = SavedStateHandle(mapOf("username" to "torvalds")),
            observeGithubDetailUseCase = ObserveGithubDetailUseCase(repo),
            toggleFavoriteUserUseCase = ToggleFavoriteUserUseCase(repo),
        )

        viewModel.uiState.test {
            assertEquals(GithubDetail.UiState.Loading, awaitItem())
            val loaded = awaitItem() as GithubDetail.UiState.Success
            assertEquals("Linus Torvalds", loaded.detail.name)
            assertFalse(loaded.isFavorite)

            viewModel.onEvent(GithubDetail.Event.ToggleFavorite)
            val favorited = awaitItem() as GithubDetail.UiState.Success
            assertTrue(favorited.isFavorite)

            viewModel.onEvent(GithubDetail.Event.ToggleFavorite)
            val unfavorited = awaitItem() as GithubDetail.UiState.Success
            assertFalse(unfavorited.isFavorite)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `GithubFavoriteViewModel supports delete and undo restore`() = runTest {
        val repo = FakeGithubRepository()
        val user = UserEntity(
            id = 1024025,
            login = "torvalds",
            avatarUrl = "https://img",
            url = "https://github.com/torvalds",
        )
        repo.insertUser(user)

        val viewModel = GithubFavoriteViewModel(repo)
        viewModel.uiState.test {
            assertTrue(awaitItem().isLoading)
            val populated = awaitItem()
            assertEquals(1, populated.users.size)

            val uiUser = populated.users.first()
            viewModel.onEvent(GithubFavorite.Event.DeleteUser(uiUser))
            advanceUntilIdle()
            assertTrue(awaitItem().users.isEmpty())

            viewModel.onEvent(GithubFavorite.Event.UndoDelete(uiUser))
            advanceUntilIdle()
            assertEquals(1, awaitItem().users.size)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
