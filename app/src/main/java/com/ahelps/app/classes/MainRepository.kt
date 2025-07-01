package com.ahelps.app.classes

import com.ahelps.app.api.model.ChatRequest
import com.ahelps.app.api.model.ArtRequest
import com.ahelps.app.api.retrofit.CommonChatGpt
import com.ahelps.app.model.ChatResponse
import com.ahelps.app.model.ArtResponse

class MainRepository {
    private val retrofitServiceChatGpt = CommonChatGpt.getService()
    suspend fun getChatResponse(authentication: String, request: ChatRequest): ChatResponse {
        val response = retrofitServiceChatGpt.getChat(authentication, request)
        val textResponse = response.choices[0].message.content
        val finishResponse = response.choices[0].finish_reason
        return ChatResponse(text = textResponse, finishReason = finishResponse, isSender = false)
    }

    suspend fun getImageResponse(authentication: String, request: ArtRequest): ArrayList<ArtResponse> {
        val response = retrofitServiceChatGpt.getImageUrl(authentication, request)
        val list = ArrayList<ArtResponse>()
        response.data.forEach {
            list.add(ArtResponse(response.created, it.url))
        }
        return list

    }

}