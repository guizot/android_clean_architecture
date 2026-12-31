package com.guizot.android_clean_architecture_boilerplate.data.model

import com.google.gson.annotations.SerializedName

data class UserResponse<T>(
    @SerializedName("total_count")
    val totalCount: Int?,
    @SerializedName("incomplete_results")
    val incompleteResults: Boolean?,
    @SerializedName("items")
    val items: List<T>?,
)
