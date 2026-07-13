package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "random_messages")
data class RandomMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val message: String
)
