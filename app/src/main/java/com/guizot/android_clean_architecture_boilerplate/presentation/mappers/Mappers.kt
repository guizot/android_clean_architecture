package com.guizot.android_clean_architecture_boilerplate.presentation.mappers

import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserDetail
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserEntity
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserDetailUi
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserEntityUi
import com.guizot.android_clean_architecture_boilerplate.presentation.github.model.UserUi

fun User.toUi(): UserUi = UserUi(
    login = login,
    id = id,
    nodeId = nodeId,
    avatarUrl = avatarUrl,
    gravatarId = gravatarId,
    url = url,
    htmlUrl = htmlUrl,
    followersUrl = followersUrl,
    followingUrl = followingUrl,
    gistsUrl = gistsUrl,
    starredUrl = starredUrl,
    subscriptionsUrl = subscriptionsUrl,
    organizationsUrl = organizationsUrl,
    reposUrl = reposUrl,
    eventsUrl = eventsUrl,
    receivedEventsUrl = receivedEventsUrl,
    type = type,
    siteAdmin = siteAdmin,
    score = score,
)

fun UserDetail.toUi(): UserDetailUi = UserDetailUi(
    login = login,
    id = id,
    nodeId = nodeId,
    avatarUrl = avatarUrl,
    gravatarId = gravatarId,
    url = url,
    htmlUrl = htmlUrl,
    followersUrl = followersUrl,
    followingUrl = followingUrl,
    gistsUrl = gistsUrl,
    starredUrl = starredUrl,
    subscriptionsUrl = subscriptionsUrl,
    organizationsUrl = organizationsUrl,
    reposUrl = reposUrl,
    eventsUrl = eventsUrl,
    receivedEventsUrl = receivedEventsUrl,
    type = type,
    siteAdmin = siteAdmin,
    name = name?.trim()?.ifEmpty { null },
    company = company?.trim()?.ifEmpty { null },
    blog = blog?.trim()?.ifEmpty { null },
    location = location?.trim()?.ifEmpty { null },
    email = email?.trim()?.ifEmpty { null },
    hireable = hireable,
    bio = bio?.trim()?.ifEmpty { null },
    twitterUsername = twitterUsername?.trim()?.ifEmpty { null },
    publicRepos = publicRepos,
    publicGists = publicGists,
    followers = followers,
    following = following,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun UserEntity.toUi(): UserEntityUi = UserEntityUi(
    id = id,
    login = login,
    avatarUrl = avatarUrl,
    url = url,
)

fun UserEntityUi.toDomain(): UserEntity = UserEntity(
    id = id,
    login = login,
    avatarUrl = avatarUrl,
    url = url,
)

fun UserDetailUi.toEntity(): UserEntityUi = UserEntityUi(
    id = id ?: 0,
    login = login.orEmpty(),
    avatarUrl = avatarUrl.orEmpty(),
    url = htmlUrl ?: url.orEmpty(),
)
