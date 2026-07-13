package com.example.data.database

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ScannerDao {
    // Scanner Records
    @Query("SELECT * FROM scanner_records ORDER BY name ASC")
    fun getAllRecordsFlow(): Flow<List<ScannerRecord>>

    @Query("SELECT * FROM scanner_records WHERE name = :name LIMIT 1")
    suspend fun getRecordByName(name: String): ScannerRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ScannerRecord)

    @Update
    suspend fun updateRecord(record: ScannerRecord)

    @Delete
    suspend fun deleteRecord(record: ScannerRecord)

    @Query("DELETE FROM scanner_records WHERE name = :name")
    suspend fun deleteRecordByName(name: String)

    // Random Messages
    @Query("SELECT * FROM random_messages ORDER BY id ASC")
    fun getAllRandomMessagesFlow(): Flow<List<RandomMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRandomMessage(randomMessage: RandomMessage)

    @Delete
    suspend fun deleteRandomMessage(randomMessage: RandomMessage)

    @Query("DELETE FROM random_messages WHERE id = :id")
    suspend fun deleteRandomMessageById(id: Int)
    
    @Query("SELECT COUNT(*) FROM scanner_records")
    suspend fun getRecordsCount(): Int

    @Query("SELECT COUNT(*) FROM random_messages")
    suspend fun getRandomMessagesCount(): Int
}
