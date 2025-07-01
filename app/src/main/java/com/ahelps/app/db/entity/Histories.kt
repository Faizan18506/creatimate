package com.ahelps.app.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "histories")
data class Histories(
    @PrimaryKey(autoGenerate = false)
    @ColumnInfo(name = "id") val id: String,
    @ColumnInfo(name = "senderFirstMessage") val senderFirstMessage: String,
    @ColumnInfo(name = "receiverFirstMessage") val receiverFirstMessage: String,
    @ColumnInfo(name = "character") val character: String = "",
    @ColumnInfo(name = "friend") val friend: String? = null

)
