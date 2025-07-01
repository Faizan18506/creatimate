package com.ahelps.app.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "imageTable")
data class ImageTable(
    @PrimaryKey(autoGenerate = true) var id: Int = 0,
    @ColumnInfo(name = "prompt") val prompt: String,
    @ColumnInfo(name = "path") val path: String,
    @ColumnInfo(name = "timestamp") val timestamp: String
)

