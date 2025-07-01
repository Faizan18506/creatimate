package com.ahelps.app.db.entity

import androidx.room.Embedded
import androidx.room.Relation

data class HistoryWithHistoryChat(
    @Embedded val histories: Histories,
    @Relation(
        parentColumn = "id",
        entityColumn = "userId"
    )
    val historyChats: List<HistoryChat>
)
