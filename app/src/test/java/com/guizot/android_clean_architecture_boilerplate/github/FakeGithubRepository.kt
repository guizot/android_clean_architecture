package com.guizot.android_clean_architecture_boilerplate.github

import androidx.paging.PagingData
import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserDetail
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserEntity
import com.guizot.android_clean_architecture_boilerplate.domain.repositories.GithubRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeGithubRepository : GithubRepository {
    val lastSearchQueries = mutableListOf<String>()
    var detailResult: Result<UserDetail> = Result.failure(Exception("Not configured"))
    private val favorites = MutableStateFlow<List<UserEntity>>(emptyList())

    override fun searchUser(query: String): Flow<PagingData<User>> {
        lastSearchQueries += query
        return flowOf(PagingData.empty())
    }

    override suspend fun detailUser(username: String): Result<UserDetail> = detailResult

    override suspend fun insertUser(user: UserEntity) {
        favorites.update { current ->
            listOf(user) + current.filterNot { it.id == user.id }
        }
    }

    override suspend fun deleteUser(user: UserEntity) {
        favorites.update { current -> current.filterNot { it.id == user.id } }
    }

    override fun getAllUsers(): Flow<List<UserEntity>> = favorites

    override fun getUser(login: String): Flow<UserEntity?> =
        favorites.map { list -> list.firstOrNull { it.login.equals(login, ignoreCase = true) } }
}
