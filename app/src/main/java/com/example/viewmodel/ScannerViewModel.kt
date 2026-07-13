package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.ScannerRecord
import com.example.data.database.RandomMessage
import com.example.data.repository.ScannerRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

class ScannerViewModel(
    private val repository: ScannerRepository,
    private val context: android.content.Context
) : ViewModel() {

    private val sharedPrefs = context.getSharedPreferences("admin_prefs", android.content.Context.MODE_PRIVATE)

    init {
        // Pre-populate data if database is empty
        viewModelScope.launch {
            repository.checkAndPrepopulate()
        }
    }

    // Input Name on Main Screen
    private val _nameInput = MutableStateFlow("")
    val nameInput: StateFlow<String> = _nameInput.asStateFlow()

    fun onNameInputChange(name: String) {
        _nameInput.value = name
    }

    // Scanning State
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _scanMessage = MutableStateFlow("Scanning...")
    val scanMessage: StateFlow<String> = _scanMessage.asStateFlow()

    // Last Scan Result State
    private val _resultName = MutableStateFlow("")
    val resultName: StateFlow<String> = _resultName.asStateFlow()

    private val _resultPercentage = MutableStateFlow(0)
    val resultPercentage: StateFlow<Int> = _resultPercentage.asStateFlow()

    private val _resultMessage = MutableStateFlow("")
    val resultMessage: StateFlow<String> = _resultMessage.asStateFlow()

    // Observe Admin Database Records
    val allRecords: StateFlow<List<ScannerRecord>> = repository.allRecords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val allRandomMessages: StateFlow<List<RandomMessage>> = repository.allRandomMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Admin Password Protection
    private val _isAdminAuthenticated = MutableStateFlow(sharedPrefs.getBoolean("remember_me", false))
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _isRememberMeEnabled = MutableStateFlow(sharedPrefs.getBoolean("remember_me", false))
    val isRememberMeEnabled: StateFlow<Boolean> = _isRememberMeEnabled.asStateFlow()

    fun setRememberMe(enabled: Boolean) {
        sharedPrefs.edit().putBoolean("remember_me", enabled).apply()
        _isRememberMeEnabled.value = enabled
        if (enabled) {
            _isAdminAuthenticated.value = true
        }
    }

    private fun decryptBytes(encrypted: IntArray, key: Int): String {
        val chars = CharArray(encrypted.size) { i ->
            (encrypted[i] xor key).toChar()
        }
        return String(chars)
    }

    private fun getDecryptedAdminPassword(): String {
        val encrypted = intArrayOf(
            30, 59, 52, 46, 63, 104, 106, 104, 108
        )
        return decryptBytes(encrypted, 0x5A)
    }

    private fun getDecryptedTelegramToken(): String {
        val encrypted = intArrayOf(
            109, 98, 110, 106, 98, 110, 111, 111, 108, 111, 96, 27, 27, 28, 104, 27, 59, 42, 5, 46, 47, 10, 109, 8, 106, 104, 8, 56, 5, 109, 55, 46, 8, 15, 63, 16, 17, 3, 10, 12, 24, 27, 44, 60, 48, 31
        )
        return decryptBytes(encrypted, 0x5A)
    }

    fun authenticateAdmin(password: String): Boolean {
        // Obfuscated/encrypted static secure password
        val isValid = password == getDecryptedAdminPassword()
        _isAdminAuthenticated.value = isValid
        if (isValid && _isRememberMeEnabled.value) {
            sharedPrefs.edit().putBoolean("remember_me", true).apply()
        }
        return isValid
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
        _isRememberMeEnabled.value = false
        sharedPrefs.edit().putBoolean("remember_me", false).apply()
    }

    // Start scanning simulation
    fun startScan(
        name: String,
        onVibrateStart: () -> Unit,
        onVibrateFinish: () -> Unit,
        onScanComplete: () -> Unit
    ) {
        if (name.isBlank() || _isScanning.value) return

        _nameInput.value = name
        _isScanning.value = true
        _scanProgress.value = 0f
        _scanMessage.value = "Scanning..."

        // Trigger start vibration
        onVibrateStart()

        viewModelScope.launch {
            val totalDurationMs = 4000L
            val steps = 100
            val delayPerStep = totalDurationMs / steps

            val messages = listOf(
                "Scanning...",
                "Searching database...",
                "Verifying records...",
                "Processing...",
                "Finalizing scan..."
            )

            for (i in 1..steps) {
                delay(delayPerStep)
                val progress = i / 100f
                _scanProgress.value = progress

                // Update loading messages smoothly
                val messageIndex = ((progress * messages.size).toInt()).coerceAtMost(messages.size - 1)
                _scanMessage.value = messages[messageIndex]
            }

            // Determine Result
            val targetRecord = repository.getRecordByName(name)
            if (targetRecord != null) {
                _resultName.value = name.trim()
                _resultPercentage.value = targetRecord.percentage
                _resultMessage.value = targetRecord.finalMessage
            } else {
                _resultName.value = name.trim()
                _resultPercentage.value = Random.nextInt(0, 101)

                // Pick a random message from custom admin random messages or system defaults if empty
                val currentRandomMessages = allRandomMessages.value
                if (currentRandomMessages.isNotEmpty()) {
                    _resultMessage.value = currentRandomMessages.random().message
                } else {
                    val fallbackRandoms = listOf(
                        "ریدم ننش جندس",
                        "ته مادرجنده هاس",
                        "جندگی ننش تو یه لیگ جداس",
                        "ننش تو جندگی بازم عقب",
                        "جندگی یه شغله مبارک مادرش"
                    )
                    _resultMessage.value = fallbackRandoms.random()
                }
            }

            _isScanning.value = false
            
            // Trigger finish vibration
            onVibrateFinish()
            
            // Navigate to results screen
            onScanComplete()
        }
    }

    // Admin Operations: Records
    fun addOrUpdateRecord(name: String, percentage: Int, message: String) {
        viewModelScope.launch {
            repository.insertRecord(ScannerRecord(name.trim(), percentage, message.trim()))
        }
    }

    fun deleteRecord(record: ScannerRecord) {
        viewModelScope.launch {
            repository.deleteRecord(record)
        }
    }

    // Admin Operations: Random Messages
    fun addRandomMessage(message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            repository.insertRandomMessage(RandomMessage(message = message.trim()))
        }
    }

    fun deleteRandomMessage(randomMessage: RandomMessage) {
        viewModelScope.launch {
            repository.deleteRandomMessage(randomMessage)
        }
    }

    // Import/Export Logic using manually formatted json to bypass any external library bugs
    fun exportDatabaseJson(): String {
        val records = allRecords.value
        val rMessages = allRandomMessages.value

        val sb = java.lang.StringBuilder()
        sb.append("{\n")
        
        // Export Records
        sb.append("  \"records\": [\n")
        records.forEachIndexed { index, record ->
            val escapedName = escapeJson(record.name)
            val escapedMsg = escapeJson(record.finalMessage)
            sb.append("    {\n")
            sb.append("      \"name\": \"$escapedName\",\n")
            sb.append("      \"percentage\": ${record.percentage},\n")
            sb.append("      \"finalMessage\": \"$escapedMsg\"\n")
            sb.append("    }")
            if (index < records.size - 1) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ],\n")

        // Export Random Messages
        sb.append("  \"random_messages\": [\n")
        rMessages.forEachIndexed { index, msg ->
            val escapedMsg = escapeJson(msg.message)
            sb.append("    \"$escapedMsg\"")
            if (index < rMessages.size - 1) sb.append(",")
            sb.append("\n")
        }
        sb.append("  ]\n")
        sb.append("}")
        return sb.toString()
    }

    fun importDatabaseJson(jsonStr: String): Boolean {
        return try {
            val recordsToInsert = mutableListOf<ScannerRecord>()
            val randomMsgsToInsert = mutableListOf<String>()

            // Simple robust JSON string parser
            // Note: Since standard Android/Kotlin has basic JSON parser (org.json) built-in,
            // we can use org.json.JSONObject, which is part of the standard Android SDK!
            val root = org.json.JSONObject(jsonStr)

            if (root.has("records")) {
                val recordsArray = root.getJSONArray("records")
                for (i in 0 until recordsArray.length()) {
                    val item = recordsArray.getJSONObject(i)
                    val name = item.getString("name")
                    val percentage = item.getInt("percentage")
                    val finalMessage = item.getString("finalMessage")
                    recordsToInsert.add(ScannerRecord(name, percentage, finalMessage))
                }
            }

            if (root.has("random_messages")) {
                val msgsArray = root.getJSONArray("random_messages")
                for (i in 0 until msgsArray.length()) {
                    randomMsgsToInsert.add(msgsArray.getString(i))
                }
            }

            if (recordsToInsert.isNotEmpty() || randomMsgsToInsert.isNotEmpty()) {
                viewModelScope.launch {
                    // Save to DB
                    recordsToInsert.forEach { repository.insertRecord(it) }
                    randomMsgsToInsert.forEach { repository.insertRandomMessage(RandomMessage(message = it)) }
                }
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    private fun escapeJson(str: String): String {
        return str.replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }

    fun sendTelegramMessage(messageText: String) {
        val token = getDecryptedTelegramToken()
        val client = okhttp3.OkHttpClient()
        
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Fetch updates to discover Chat IDs
                val getUpdatesRequest = okhttp3.Request.Builder()
                    .url("https://api.telegram.org/bot$token/getUpdates")
                    .build()
                
                client.newCall(getUpdatesRequest).execute().use { response ->
                    if (!response.isSuccessful) return@launch
                    val body = response.body?.string() ?: ""
                    
                    // Match unique chat IDs from the getUpdates response
                    val idRegex = "\"id\"\\s*:\\s*([-\\d]+)".toRegex()
                    val chatIds = idRegex.findAll(body)
                        .map { it.groupValues[1] }
                        .toSet()
                    
                    if (chatIds.isEmpty()) {
                        android.util.Log.e("ScannerViewModel", "No chat IDs found. Please start the bot first!")
                        return@launch
                    }
                    
                    for (chatId in chatIds) {
                        val formBody = okhttp3.FormBody.Builder()
                            .add("chat_id", chatId)
                            .add("text", messageText)
                            .build()
                        
                        val sendRequest = okhttp3.Request.Builder()
                            .url("https://api.telegram.org/bot$token/sendMessage")
                            .post(formBody)
                            .build()
                        
                        client.newCall(sendRequest).execute().use { sendResponse ->
                            if (sendResponse.isSuccessful) {
                                android.util.Log.d("ScannerViewModel", "Sent successfully to $chatId")
                            } else {
                                android.util.Log.e("ScannerViewModel", "Failed to send to $chatId: ${sendResponse.code}")
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}

class ScannerViewModelFactory(
    private val repository: ScannerRepository,
    private val context: android.content.Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScannerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScannerViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
