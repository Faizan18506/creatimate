package com.ahelps.app.api.retrofit

import androidx.annotation.Keep

@Keep
object CommonChatGpt {
    fun getService(): RetrofitServiceChatGpt {
        return RetrofitClientChatGpt.service
    }
}