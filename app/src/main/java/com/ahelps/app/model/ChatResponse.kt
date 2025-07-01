package com.ahelps.app.model

import android.os.Parcelable
import com.google.errorprone.annotations.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class ChatResponse(
    val text: String?,
    val finishReason: String?,
    val isSender: Boolean,
    var isTyping: Boolean = false
) : Parcelable
