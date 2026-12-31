package com.guizot.android_clean_architecture_boilerplate.domain.usecases

import com.guizot.android_clean_architecture_boilerplate.domain.model.GithubDetailWithFavorite
import com.guizot.android_clean_architecture_boilerplate.domain.repositories.GithubRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ObserveGithubDetailUseCase @Inject constructor(
    private val githubRepository: GithubRepository,
) {
    operator fun invoke(username: String): Flow<Result<GithubDetailWithFavorite>> {
        val remoteDetailFlow = flow {
            emit(githubRepository.detailUser(username))
        }
        val localFavoriteFlow = githubRepository.getUser(username)
        return combine(remoteDetailFlow, localFavoriteFlow) { remoteResult, favorite ->
            remoteResult.map { detail ->
                GithubDetailWithFavorite(
                    detail = detail,
                    isFavorite = favorite != null,
                )
            }
        }
    }
}
