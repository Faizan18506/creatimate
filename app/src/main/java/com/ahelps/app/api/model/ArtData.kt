package com.ahelps.app.api.model

import androidx.annotation.Keep

@Keep
data class ImageGptData(
    val created: Int,
    val `data`: List<Data>
)

@Keep
data class Data(
    val url: String
)