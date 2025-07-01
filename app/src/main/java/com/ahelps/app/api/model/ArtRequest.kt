package com.ahelps.app.api.model

import androidx.annotation.Keep

@Keep
data class ArtRequest(
    val prompt: String,
    val n: Int = 3,
    val size: String
)