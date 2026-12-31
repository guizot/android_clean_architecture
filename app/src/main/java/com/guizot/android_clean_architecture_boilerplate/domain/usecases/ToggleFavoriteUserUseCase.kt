package com.guizot.android_clean_architecture_boilerplate.domain.usecases

import com.guizot.android_clean_architecture_boilerplate.domain.model.UserEntity
import com.guizot.android_clean_architecture_boilerplate.domain.repositories.GithubRepository
import javax.inject.Inject

class ToggleFavoriteUserUseCase @Inject constructor(
    private val githubRepository: GithubRepository,
) {
    suspend operator fun invoke(user: UserEntity, isCurrentlyFavorite: Boolean): Boolean {
        return if (isCurrentlyFavorite) {
            githubRepository.deleteUser(user)
            false
        } else {
            githubRepository.insertUser(user)
            true
        }
    }
}
