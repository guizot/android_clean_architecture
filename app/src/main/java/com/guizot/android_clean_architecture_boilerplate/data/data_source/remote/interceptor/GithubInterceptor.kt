package com.guizot.android_clean_architecture_boilerplate.data.data_source.remote.interceptor

import com.guizot.android_clean_architecture_boilerplate.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class GithubInterceptor @Inject constructor() : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val builder = chain.request().newBuilder()
            .addHeader("Accept", "application/vnd.github+json")
        if (BuildConfig.GITHUB_TOKEN.isNotBlank()) {
            builder.addHeader("Authorization", "Bearer ${BuildConfig.GITHUB_TOKEN}")
        }
        return chain.proceed(builder.build())
    }
}