package com.guizot.android_clean_architecture_boilerplate.data.repositories

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.guizot.android_clean_architecture_boilerplate.data.data_source.local.GithubUserDao
import com.guizot.android_clean_architecture_boilerplate.data.data_source.remote.GithubApiService
import com.guizot.android_clean_architecture_boilerplate.data.mappers.toDomain
import com.guizot.android_clean_architecture_boilerplate.data.mappers.toDto
import com.guizot.android_clean_architecture_boilerplate.data.paging.GithubPagingSource
import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserDetail
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserEntity
import com.guizot.android_clean_architecture_boilerplate.domain.repositories.GithubRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GithubRepositoryImpl(
    private val githubApiService: GithubApiService,
    private val githubUserDao: GithubUserDao,
) : GithubRepository {

    override fun searchUser(query: String): Flow<PagingData<User>> {
        return Pager(
            config = PagingConfig(
                pageSize = GithubPagingSource.DEFAULT_PAGE_SIZE,
                prefetchDistance = 2,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = {
                GithubPagingSource(
                    githubApiService = githubApiService,
                    query = query,
                    pageSize = GithubPagingSource.DEFAULT_PAGE_SIZE,
                )
            },
        ).flow
    }

    override suspend fun detailUser(username: String): Result<UserDetail> {
        return try {
            val response = githubApiService.detailUser(username = username)
            if (response.isSuccessful) {
                response.body()?.let {
                    Result.success(it.toDomain())
                } ?: Result.failure(Exception("Empty response body for user '$username'"))
            } else {
                Result.failure(
                    Exception("Failed to load user '$username' (HTTP ${response.code()})")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun insertUser(user: UserEntity) {
        githubUserDao.insertUser(user.toDto())
    }

    override suspend fun deleteUser(user: UserEntity) {
        githubUserDao.deleteUser(user.toDto())
    }

    override fun getAllUsers(): Flow<List<UserEntity>> {
        return githubUserDao.getAllUsers().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getUser(login: String): Flow<UserEntity?> {
        return githubUserDao.getUser(login).map { item -> item?.toDomain() }
    }
}
