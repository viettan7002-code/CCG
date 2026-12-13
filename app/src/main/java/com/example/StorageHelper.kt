package com.example

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class BlockedCallLog(
  val id: String,
  val rawNumber: String,
  val normalizedNumber: String,
  val matchedPrefix: String,
  val timestamp: String,
)

data class BlockerSnapshot(
  val prefixes: List<String>,
  val logs: List<BlockedCallLog>,
  val totalBlockedCount: Int,
)

class StorageHelper(context: Context) {

  private val prefs: SharedPreferences =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

  fun getSnapshot(): BlockerSnapshot =
    synchronized(lock) {
      BlockerSnapshot(
        prefixes = readPrefixesLocked(),
        logs = readLogsLocked(),
        totalBlockedCount = prefs.getInt(KEY_TOTAL_BLOCKED, 0),
      )
    }

  fun observeSnapshot(): Flow<BlockerSnapshot> = callbackFlow {
    trySend(getSnapshot())
    val listener =
      SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> trySend(getSnapshot()) }
    prefs.registerOnSharedPreferenceChangeListener(listener)
    awaitClose { prefs.unregisterOnSharedPreferenceChangeListener(listener) }
  }

  fun getBlockedPrefixes(): List<String> = synchronized(lock) { readPrefixesLocked() }

  fun addPrefix(input: String): AddPrefixResult {
    val cleaned = sanitizePrefixInput(input)
    if (cleaned.length < 2) {
      return AddPrefixResult.Invalid("Đầu số phải có ít nhất 2 chữ số")
    }
    if (cleaned.length > 12) {
      return AddPrefixResult.Invalid("Đầu số tối đa 12 chữ số")
    }
    synchronized(lock) {
      val current = readPrefixesLocked().toMutableList()
      if (current.contains(cleaned)) {
        return AddPrefixResult.Duplicate("Đầu số $cleaned đã tồn tại")
      }
      current.add(0, cleaned)
      writePrefixesLocked(current)
      return AddPrefixResult.Success(cleaned)
    }
  }

  fun removePrefix(prefix: String) {
    synchronized(lock) {
      val current = readPrefixesLocked().filterNot { it == prefix }
      writePrefixesLocked(current)
    }
  }

  fun findMatchingPrefix(rawPhoneNumber: String): String? {
    val normalized = normalizeVietnameseNumber(rawPhoneNumber)
    if (normalized.isEmpty()) return null
    val prefixes = getBlockedPrefixes()
    return prefixes
      .filter { prefix -> prefix.isNotEmpty() && normalized.startsWith(prefix) }
      .maxByOrNull { it.length }
  }

  fun recordBlockedCall(
    rawPhoneNumber: String,
    normalizedNumber: String,
    matchedPrefix: String,
    nowMillis: Long = System.currentTimeMillis(),
  ) {
    val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    val formattedTime = formatter.format(Date(nowMillis))
    val newEntry =
      BlockedCallLog(
        id = UUID.randomUUID().toString(),
        rawNumber = rawPhoneNumber.ifBlank { normalizedNumber },
        normalizedNumber = normalizedNumber,
        matchedPrefix = matchedPrefix,
        timestamp = formattedTime,
      )
    synchronized(lock) {
      val logs = readLogsLocked().toMutableList()
      logs.add(0, newEntry)
      val trimmedLogs = if (logs.size > MAX_LOG_ENTRIES) logs.take(MAX_LOG_ENTRIES) else logs
      val newCount = prefs.getInt(KEY_TOTAL_BLOCKED, 0) + 1
      prefs
        .edit()
        .putString(KEY_BLOCKED_LOGS, serializeLogs(trimmedLogs))
        .putInt(KEY_TOTAL_BLOCKED, newCount)
        .apply()
    }
  }

  fun clearLogs() {
    synchronized(lock) {
      prefs.edit().putString(KEY_BLOCKED_LOGS, "[]").apply()
    }
  }

  fun resetAllStatistics() {
    synchronized(lock) {
      prefs
        .edit()
        .putString(KEY_BLOCKED_LOGS, "[]")
        .putInt(KEY_TOTAL_BLOCKED, 0)
        .apply()
    }
  }

  private fun readPrefixesLocked(): List<String> {
    val json = prefs.getString(KEY_PREFIXES, null) ?: return emptyList()
    return try {
      val array = JSONArray(json)
      buildList(array.length()) {
        for (i in 0 until array.length()) {
          val value = array.optString(i, "").trim()
          if (value.isNotEmpty()) add(value)
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun writePrefixesLocked(prefixes: List<String>) {
    val array = JSONArray()
    prefixes.forEach { array.put(it) }
    prefs.edit().putString(KEY_PREFIXES, array.toString()).apply()
  }

  private fun readLogsLocked(): List<BlockedCallLog> {
    val json = prefs.getString(KEY_BLOCKED_LOGS, null) ?: return emptyList()
    return try {
      val array = JSONArray(json)
      buildList(array.length()) {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i) ?: continue
          val rawNumber = obj.optString("rawNumber", "")
          val normalizedNumber = obj.optString("normalizedNumber", rawNumber)
          val matchedPrefix = obj.optString("matchedPrefix", "")
          val timestamp = obj.optString("timestamp", "")
          val id = obj.optString("id", "$i-$timestamp-$rawNumber")
          if (rawNumber.isNotEmpty() && matchedPrefix.isNotEmpty()) {
            add(
              BlockedCallLog(
                id = id,
                rawNumber = rawNumber,
                normalizedNumber = normalizedNumber,
                matchedPrefix = matchedPrefix,
                timestamp = timestamp,
              )
            )
          }
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun serializeLogs(logs: List<BlockedCallLog>): String {
    val array = JSONArray()
    logs.forEach { log ->
      val obj =
        JSONObject().apply {
          put("id", log.id)
          put("rawNumber", log.rawNumber)
          put("normalizedNumber", log.normalizedNumber)
          put("matchedPrefix", log.matchedPrefix)
          put("timestamp", log.timestamp)
        }
      array.put(obj)
    }
    return array.toString()
  }

  sealed interface AddPrefixResult {
    data class Success(val prefix: String) : AddPrefixResult

    data class Invalid(val message: String) : AddPrefixResult

    data class Duplicate(val message: String) : AddPrefixResult
  }

  companion object {
    private const val PREFS_NAME = "call_prefix_blocker_prefs"
    private const val KEY_PREFIXES = "blocked_prefixes_json"
    private const val KEY_BLOCKED_LOGS = "blocked_call_logs_json"
    private const val KEY_TOTAL_BLOCKED = "total_blocked_count"
    private const val MAX_LOG_ENTRIES = 500
    private val lock = Any()

    /**
     * Normalizes Vietnamese phone numbers before prefix matching:
     * - Strips spaces, hyphens, parentheses, and "tel:" scheme
     * - Converts "+84..." or "0084..." to "0..."
     * - Converts leading "84..." (9+ digits) to "0..." without altering "084..." prefixes
     */
    fun normalizeVietnameseNumber(raw: String): String {
      val trimmed = raw.trim().removePrefix("tel:")
      val stripped = buildString {
        trimmed.forEachIndexed { index, ch ->
          if (ch.isDigit() || (ch == '+' && index == 0)) {
            append(ch)
          }
        }
      }
      if (stripped.isEmpty()) return ""

      return when {
        stripped.startsWith("+84") -> "0" + stripped.removePrefix("+84")
        stripped.startsWith("0084") -> "0" + stripped.removePrefix("0084")
        stripped.startsWith("84") && stripped.length >= 9 -> "0" + stripped.removePrefix("84")
        else -> stripped
      }
    }

    fun sanitizePrefixInput(input: String): String {
      val normalized = normalizeVietnameseNumber(input)
      return normalized.filter { it.isDigit() }
    }
  }
}
