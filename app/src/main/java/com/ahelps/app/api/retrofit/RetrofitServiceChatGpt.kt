package com.ahelps.app.api.retrofit

import androidx.annotation.Keep
import com.ahelps.app.api.model.ChatGptData
import com.ahelps.app.api.model.ChatRequest
import com.ahelps.app.api.model.ImageGptData
import com.ahelps.app.api.model.ArtRequest
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

@Keep
interface RetrofitServiceChatGpt {
    @Headers(
        "Content-Type: application/json"
    )
    @POST("chat/completions")
    suspend fun getChat(@Header("Authorization") authentication: String, @Body request: ChatRequest): ChatGptData

    @POST("images/generations")
    suspend fun getImageUrl(@Header("Authorization") authentication: String, @Body request: ArtRequest): ImageGptData
}