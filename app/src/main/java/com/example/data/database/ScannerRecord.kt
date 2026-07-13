package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scanner_records")
data class ScannerRecord(
    @PrimaryKey val name: String,
    val percentage: Int,
    val finalMessage: String
)
