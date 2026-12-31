package com.guizot.android_clean_architecture_boilerplate.data.mappers

import com.guizot.android_clean_architecture_boilerplate.data.model.UserDetailDto
import com.guizot.android_clean_architecture_boilerplate.data.model.UserDto
import com.guizot.android_clean_architecture_boilerplate.data.model.UserEntityDto
import com.guizot.android_clean_architecture_boilerplate.domain.model.User
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserDetail
import com.guizot.android_clean_architecture_boilerplate.domain.model.UserEntity

fun List<UserDto>.toDomain(): List<User> = map {
    User(
        login = it.login,
        id = it.id,
        nodeId = it.nodeId,
        avatarUrl = it.avatarUrl,
        gravatarId = it.gravatarId,
        url = it.url,
        htmlUrl = it.htmlUrl,
        followersUrl = it.followersUrl,
        followingUrl = it.followingUrl,
        gistsUrl = it.gistsUrl,
        starredUrl = it.starredUrl,
        subscriptionsUrl = it.subscriptionsUrl,
        organizationsUrl = it.organizationsUrl,
        reposUrl = it.reposUrl,
        eventsUrl = it.eventsUrl,
        receivedEventsUrl = it.receivedEventsUrl,
        type = it.type,
        siteAdmin = it.siteAdmin,
        score = it.score,
    )
}

fun UserDetailDto.toDomain(): UserDetail = UserDetail(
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
    name = name,
    company = company,
    blog = blog,
    location = location,
    email = email,
    hireable = hireable,
    bio = bio,
    twitterUsername = twitterUsername,
    publicRepos = publicRepos,
    publicGists = publicGists,
    followers = followers,
    following = following,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun UserEntityDto.toDomain(): UserEntity = UserEntity(
    login = login,
    id = id,
    avatarUrl = avatarUrl,
    url = url,
)

fun UserEntity.toDto(timestamp: Long = System.currentTimeMillis()): UserEntityDto = UserEntityDto(
    id = id,
    login = login,
    avatarUrl = avatarUrl,
    url = url,
    createdAt = timestamp,
)
