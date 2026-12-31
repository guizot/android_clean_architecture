package com.guizot.android_clean_architecture_boilerplate.domain.model

data class GithubDetailWithFavorite(
    val detail: UserDetail,
    val isFavorite: Boolean,
)
