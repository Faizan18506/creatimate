package com.ahelps.app.api.model

import androidx.annotation.Keep

@Keep
data class ChatGptData(
    val choices: List<Choice>,
    val created: Int,
    val id: String,
    val model: String,
    val `object`: String,
    val usage: Usage
)

@Keep
data class Choice(
    val message: Message,
    val finish_reason: String,
    val index: Int
)

@Keep
data class Usage(
    val completion_tokens: Int,
    val prompt_tokens: Int,
    val total_tokens: Int
)
@Keep
data class Report(
    val generatedTxt: String,
    val feedback: String,
    val time: Long
)