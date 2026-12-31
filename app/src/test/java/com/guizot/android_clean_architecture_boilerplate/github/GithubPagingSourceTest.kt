package com.guizot.android_clean_architecture_boilerplate.github

import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.guizot.android_clean_architecture_boilerplate.data.data_source.remote.GithubApiService
import com.guizot.android_clean_architecture_boilerplate.data.model.UserDetailDto
import com.guizot.android_clean_architecture_boilerplate.data.model.UserDto
import com.guizot.android_clean_architecture_boilerplate.data.model.UserResponse
import com.guizot.android_clean_architecture_boilerplate.data.paging.GithubPagingSource
import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class GithubPagingSourceTest {

    private fun fakeUserDto(id: Int) = UserDto(
        login = "user$id",
        id = id,
        nodeId = null,
        avatarUrl = "https://img/$id",
        gravatarId = null,
        url = "https://api.github.com/users/user$id",
        htmlUrl = "https://github.com/user$id",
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
        score = 1.0,
    )

    private fun fakeApi(searchHandler: (Map<String, String>) -> Response<UserResponse<UserDto>>) =
        object : GithubApiService {
            override suspend fun searchUser(parameter: Map<String, String>) = searchHandler(parameter)
            override suspend fun detailUser(username: String): Response<UserDetailDto> =
                error("Not used")
        }

    @Test
    fun `load returns Page with nextKey when full page is returned`() = runTest {
        val api = fakeApi { params ->
            assertEquals("torvalds", params["q"])
            assertEquals("10", params["per_page"])
            assertEquals("1", params["page"])
            Response.success(
                UserResponse(
                    totalCount = 30,
                    incompleteResults = false,
                    items = (1..10).map(::fakeUserDto),
                )
            )
        }

        val source = GithubPagingSource(api, query = "torvalds", pageSize = 10)
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 10, placeholdersEnabled = false))

        assertTrue(result is PagingSource.LoadResult.Page)
        val page = result as PagingSource.LoadResult.Page
        assertEquals(10, page.data.size)
        assertNull(page.prevKey)
        assertEquals(2, page.nextKey)
    }

    @Test
    fun `load returns Error on non-2xx HTTP response`() = runTest {
        val api = fakeApi {
            Response.error(403, "rate limit".toResponseBody("text/plain".toMediaType()))
        }

        val source = GithubPagingSource(api, query = "torvalds")
        val result = source.load(PagingSource.LoadParams.Refresh(key = null, loadSize = 10, placeholdersEnabled = false))

        assertTrue(result is PagingSource.LoadResult.Error)
        val error = result as PagingSource.LoadResult.Error
        assertTrue(error.throwable.message.orEmpty().contains("403"))
    }

    @Test
    fun `getRefreshKey resolves page from closestPageToPosition instead of raw anchor index`() {
        val api = fakeApi { error("Not called") }
        val source = GithubPagingSource(api, query = "torvalds")
        val page1 = PagingSource.LoadResult.Page(
            data = (1..10).map {
                User("user$it", it, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null)
            },
            prevKey = null,
            nextKey = 2,
        )
        val page2 = PagingSource.LoadResult.Page(
            data = (11..20).map {
                User("user$it", it, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null)
            },
            prevKey = 1,
            nextKey = 3,
        )
        val state = PagingState(
            pages = listOf(page1, page2),
            anchorPosition = 15,
            config = PagingConfig(pageSize = 10),
            leadingPlaceholderCount = 0,
        )

        assertEquals(2, source.getRefreshKey(state))
    }
}
