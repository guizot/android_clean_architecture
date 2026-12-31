package com.guizot.android_clean_architecture_boilerplate.domain.usecases

import androidx.paging.PagingData
import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import com.guizot.android_clean_architecture_boilerplate.domain.repositories.GithubRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchUsersUseCase @Inject constructor(
    private val githubRepository: GithubRepository,
) {
    operator fun invoke(rawQuery: String): Flow<PagingData<User>> {
        val normalized = normalizeQuery(rawQuery)
        return githubRepository.searchUser(normalized)
    }

    companion object {
        const val DEFAULT_QUERY = "followers:>10000"

        fun normalizeQuery(rawQuery: String): String {
            val trimmed = rawQuery.trim()
            return trimmed.ifEmpty { DEFAULT_QUERY }
        }
    }
}
