package com.ahelps.app.api.model

import androidx.annotation.Keep
import com.ahelps.app.helpers.Constants

@Keep
data class ChatRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<Message>,
    val max_tokens: Int = Constants.tokens,
    val temperature: Double = 0.7,
    val top_p: Double = 0.7
)