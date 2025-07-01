package com.ahelps.app.model

import com.google.errorprone.annotations.Keep

@Keep
data class ArtResponse(
    val id: Int,
    val url: String
)
