package com.example.data.repository

import com.example.data.database.ScannerDao
import com.example.data.database.ScannerRecord
import com.example.data.database.RandomMessage
import kotlinx.coroutines.flow.Flow

class ScannerRepository(private val scannerDao: ScannerDao) {

    val allRecords: Flow<List<ScannerRecord>> = scannerDao.getAllRecordsFlow()
    val allRandomMessages: Flow<List<RandomMessage>> = scannerDao.getAllRandomMessagesFlow()

    suspend fun getRecordByName(name: String): ScannerRecord? {
        return scannerDao.getRecordByName(name.trim())
    }

    suspend fun insertRecord(record: ScannerRecord) {
        scannerDao.insertRecord(record)
    }

    suspend fun updateRecord(record: ScannerRecord) {
        scannerDao.updateRecord(record)
    }

    suspend fun deleteRecord(record: ScannerRecord) {
        scannerDao.deleteRecord(record)
    }

    suspend fun deleteRecordByName(name: String) {
        scannerDao.deleteRecordByName(name)
    }

    suspend fun insertRandomMessage(randomMessage: RandomMessage) {
        scannerDao.insertRandomMessage(randomMessage)
    }

    suspend fun deleteRandomMessage(randomMessage: RandomMessage) {
        scannerDao.deleteRandomMessage(randomMessage)
    }

    suspend fun deleteRandomMessageById(id: Int) {
        scannerDao.deleteRandomMessageById(id)
    }

    suspend fun checkAndPrepopulate() {
        if (scannerDao.getRecordsCount() == 0) {
            scannerDao.insertRecord(ScannerRecord("ترایهارد", 100, "مامانش سر دسته جنده خونه هاس"))
            scannerDao.insertRecord(ScannerRecord("وندال", 100, "مامانش جندس زیاااد"))
            scannerDao.insertRecord(ScannerRecord("بهی دانته", 100, "خب این سطح مادرجندگیش فول"))
        }

        if (scannerDao.getRandomMessagesCount() == 0) {
            val defaults = listOf(
                "ریدم ننش جندس",
                "ته مادرجنده هاس",
                "جندگی ننش تو یه لیگ جداس",
                "ننش تو جندگی بازم عقب",
                "جندگی یه شغله مبارک مادرش"
            )
            for (msg in defaults) {
                scannerDao.insertRandomMessage(RandomMessage(message = msg))
            }
        }
    }
}
