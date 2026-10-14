package com.mas.tikdown.data.api

import retrofit2.http.*
import retrofit2.Response

// ponytail: swap baseUrl via BuildConfig / env when backend ready
data class TikInfoResponse(
    val code: Int = 0,
    val author: String? = null,
    val title: String? = null,
    val thumbnail: String? = null,
    val play: String? = null,          // SD 576p (free)
    val hdplay: String? = null,        // HD/4K (premium / rewarded)
    val wmplay: String? = null,
    val musicUrl: String? = null,
    val music: String? = null,
    val duration: Int? = null
) {
    // backward-compat: videoUrl bisa datang dari backend lama
    val videoUrl: String? get() = hdplay ?: play
}

interface TikTokApiService {
    // Ganti baseUrl ke server sendiri atau RapidAPI. Endpoint bebas, adapt di Repository.
    @GET("api/info")
    suspend fun fetchInfo(@Query("url") tiktokUrl: String): Response<TikInfoResponse>

    @GET
    suspend fun downloadFile(@Url fileUrl: String): Response<okhttp3.ResponseBody>
}

// Mock fallback untuk dev tanpa backend: parse id saja, return null videoUrl biar UI handle gracefully
