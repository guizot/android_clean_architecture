package com.guizot.android_clean_architecture_boilerplate.data.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.guizot.android_clean_architecture_boilerplate.data.data_source.remote.GithubApiService
import com.guizot.android_clean_architecture_boilerplate.data.mappers.toDomain
import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import retrofit2.HttpException
import java.io.IOException

class GithubPagingSource(
    private val githubApiService: GithubApiService,
    private val query: String,
    private val pageSize: Int = DEFAULT_PAGE_SIZE,
) : PagingSource<Int, User>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, User> {
        val currentPage = params.key ?: STARTING_PAGE_INDEX
        return try {
            val response = githubApiService.searchUser(
                mapOf(
                    "q" to query,
                    "per_page" to pageSize.toString(),
                    "page" to currentPage.toString(),
                )
            )
            if (!response.isSuccessful) {
                return LoadResult.Error(
                    Exception("GitHub search failed (HTTP ${response.code()})")
                )
            }

            val body = response.body()
            val users = body?.items?.toDomain().orEmpty()
            val totalCount = minOf(body?.totalCount ?: 0, MAX_GITHUB_SEARCH_RESULTS)
            val reachedEnd = users.size < pageSize || currentPage * pageSize >= totalCount

            LoadResult.Page(
                data = users,
                prevKey = if (currentPage == STARTING_PAGE_INDEX) null else currentPage - 1,
                nextKey = if (reachedEnd || users.isEmpty()) null else currentPage + 1,
            )
        } catch (exception: IOException) {
            LoadResult.Error(exception)
        } catch (exception: HttpException) {
            LoadResult.Error(exception)
        } catch (exception: Exception) {
            LoadResult.Error(exception)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, User>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            val anchorPage = state.closestPageToPosition(anchorPosition)
            anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
        }
    }

    companion object {
        const val STARTING_PAGE_INDEX = 1
        const val DEFAULT_PAGE_SIZE = 10
        const val MAX_GITHUB_SEARCH_RESULTS = 1000
    }
}
