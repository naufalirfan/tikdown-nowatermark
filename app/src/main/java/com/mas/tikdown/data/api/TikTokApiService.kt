package com.mas.tikdown.data.api

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import retrofit2.http.*
import retrofit2.Response

// ponytail: swap baseUrl via BuildConfig / env when backend ready
@Keep
data class TikInfoResponse(
    @SerializedName("code") val code: Int = 0,
    @SerializedName("author") val author: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("thumbnail") val thumbnail: String? = null,
    @SerializedName("play") val play: String? = null,          // SD 576p (free)
    @SerializedName("hdplay") val hdplay: String? = null,        // HD/4K (premium / rewarded)
    @SerializedName("wmplay") val wmplay: String? = null,
    @SerializedName("musicUrl") val musicUrl: String? = null,
    @SerializedName("music") val music: String? = null,
    @SerializedName("duration") val duration: Int? = null,
    @SerializedName("videoUrl") private val rawVideoUrl: String? = null
) {
    // backward-compat: videoUrl bisa datang dari backend lama
    val videoUrl: String? get() = rawVideoUrl ?: hdplay ?: play

    val resolvedThumbnail: String?
        get() = thumbnail?.let { if (it.startsWith("/")) "https://www.tikwm.com$it" else it }
}

interface TikTokApiService {
    // Ganti baseUrl ke server sendiri atau RapidAPI. Endpoint bebas, adapt di Repository.
    @GET("api/info")
    suspend fun fetchInfo(@Query("url") tiktokUrl: String): Response<TikInfoResponse>

    @GET
    suspend fun downloadFile(@Url fileUrl: String): Response<okhttp3.ResponseBody>
}

// Mock fallback untuk dev tanpa backend: parse id saja, return null videoUrl biar UI handle gracefully
