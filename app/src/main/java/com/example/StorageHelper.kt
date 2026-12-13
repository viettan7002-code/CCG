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

data class BlockedPrefix(
  val prefix: String,
  val isEnabled: Boolean = true,
)

data class BlockedCallLog(
  val id: String,
  val rawNumber: String,
  val normalizedNumber: String,
  val matchedPrefix: String,
  val timestamp: String,
)

data class BlockerSnapshot(
  val prefixes: List<BlockedPrefix>,
  val logs: List<BlockedCallLog>,
  val totalBlockedCount: Int,
)

data class MatchEvaluation(
  val normalizedNumber: String,
  val activeMatch: String?,
  val pausedMatch: String?,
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

  fun getBlockedPrefixes(): List<BlockedPrefix> = synchronized(lock) { readPrefixesLocked() }

  fun addPrefix(input: String): AddPrefixResult {
    val cleaned = sanitizePrefixInput(input)
    val digitCount = cleaned.count { it.isDigit() }
    if (digitCount < 2) {
      return AddPrefixResult.Invalid("Đầu số phải có ít nhất 2 chữ số")
    }
    if (digitCount > 15) {
      return AddPrefixResult.Invalid("Đầu số tối đa 15 chữ số")
    }
    synchronized(lock) {
      val current = readPrefixesLocked().toMutableList()
      if (current.any { it.prefix == cleaned }) {
        return AddPrefixResult.Duplicate("Đầu số $cleaned đã tồn tại")
      }
      current.add(0, BlockedPrefix(prefix = cleaned, isEnabled = true))
      writePrefixesLocked(current)
      return AddPrefixResult.Success(cleaned)
    }
  }

  fun setPrefixEnabled(prefix: String, enabled: Boolean) {
    synchronized(lock) {
      val current =
        readPrefixesLocked().map { item ->
          if (item.prefix == prefix) item.copy(isEnabled = enabled) else item
        }
      writePrefixesLocked(current)
    }
  }

  fun removePrefix(prefix: String) {
    synchronized(lock) {
      val current = readPrefixesLocked().filterNot { it.prefix == prefix }
      writePrefixesLocked(current)
    }
  }

  fun findMatchingPrefix(rawPhoneNumber: String): String? =
    evaluateNumber(rawPhoneNumber).activeMatch

  fun evaluateNumber(rawPhoneNumber: String): MatchEvaluation {
    val normalized = normalizeVietnameseNumber(rawPhoneNumber)
    if (normalized.isEmpty()) {
      return MatchEvaluation(normalizedNumber = "", activeMatch = null, pausedMatch = null)
    }
    val allPrefixes = getBlockedPrefixes()
    val activeMatch = findBestPrefixMatch(normalized, allPrefixes.filter { it.isEnabled })
    val pausedMatch =
      if (activeMatch == null) {
        findBestPrefixMatch(normalized, allPrefixes.filterNot { it.isEnabled })
      } else {
        null
      }
    return MatchEvaluation(
      normalizedNumber = normalized,
      activeMatch = activeMatch,
      pausedMatch = pausedMatch,
    )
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
    synchronized(lock) { prefs.edit().putString(KEY_BLOCKED_LOGS, "[]").apply() }
  }

  fun resetAllStatistics() {
    synchronized(lock) {
      prefs.edit().putString(KEY_BLOCKED_LOGS, "[]").putInt(KEY_TOTAL_BLOCKED, 0).apply()
    }
  }

  private fun readPrefixesLocked(): List<BlockedPrefix> {
    val json = prefs.getString(KEY_PREFIXES, null) ?: return emptyList()
    return try {
      val array = JSONArray(json)
      buildList(array.length()) {
        for (i in 0 until array.length()) {
          val obj = array.optJSONObject(i)
          if (obj != null) {
            val prefix = obj.optString("prefix", "").trim()
            val enabled = obj.optBoolean("isEnabled", true)
            if (prefix.isNotEmpty()) {
              add(BlockedPrefix(prefix = prefix, isEnabled = enabled))
            }
          } else {
            val legacyPrefix = array.optString(i, "").trim()
            if (legacyPrefix.isNotEmpty()) {
              add(BlockedPrefix(prefix = legacyPrefix, isEnabled = true))
            }
          }
        }
      }
    } catch (_: Exception) {
      emptyList()
    }
  }

  private fun writePrefixesLocked(prefixes: List<BlockedPrefix>) {
    val array = JSONArray()
    prefixes.forEach { item ->
      val obj =
        JSONObject().apply {
          put("prefix", item.prefix)
          put("isEnabled", item.isEnabled)
        }
      array.put(obj)
    }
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

    private fun findBestPrefixMatch(
      normalized: String,
      candidates: List<BlockedPrefix>,
    ): String? {
      val digitsOnly = normalized.removePrefix("+")
      val withoutLeadingZero =
        if (normalized.startsWith("0")) normalized.removePrefix("0") else null

      return candidates
        .asSequence()
        .map { it.prefix }
        .filter { prefix ->
          if (prefix.isEmpty()) return@filter false
          when {
            // Standard exact normalized match (covers 024..., 0288..., +855..., 1900...)
            normalized.startsWith(prefix) -> true
            // International call (+855...) matched against prefix entered without '+' (855)
            normalized.startsWith("+") && !prefix.startsWith("+") && digitsOnly.startsWith(prefix) ->
              true
            // Hotline prefixes (e.g., 1900, 1800) arriving with +841900 -> 01900...
            withoutLeadingZero != null &&
              !prefix.startsWith("0") &&
              !prefix.startsWith("+") &&
              prefix.length >= 4 &&
              withoutLeadingZero.startsWith(prefix) -> true
            else -> false
          }
        }
        .maxByOrNull { it.length }
    }

    /**
     * Normalizes incoming phone numbers before prefix matching:
     * - Strips "tel:" scheme, VoLTE/IMS ";..." and "@..." parameters, spaces, and punctuation
     * - Converts "+84..." or "0084..." to "0..."
     * - Converts leading "84..." (9+ digits) to "0..." without altering "084..." prefixes
     * - Preserves leading "+" for non-Vietnam international numbers (e.g., "+855...")
     */
    fun normalizeVietnameseNumber(raw: String): String {
      val cleanBase =
        raw.trim().removePrefix("tel:").substringBefore(';').substringBefore('@').trim()
      val stripped = buildString {
        cleanBase.forEachIndexed { index, ch ->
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

    /**
     * Sanitizes a user-entered prefix:
     * - Converts "+84...", "0084...", or "84..." (3+ digits) to "0..."
     * - Preserves leading "+" for international prefixes such as "+855" or "+1"
     */
    fun sanitizePrefixInput(input: String): String {
      val cleanBase =
        input.trim().removePrefix("tel:").substringBefore(';').substringBefore('@').trim()
      val stripped = buildString {
        cleanBase.forEachIndexed { index, ch ->
          if (ch.isDigit() || (ch == '+' && index == 0)) {
            append(ch)
          }
        }
      }
      if (stripped.isEmpty()) return ""

      return when {
        stripped.startsWith("+84") -> "0" + stripped.removePrefix("+84")
        stripped.startsWith("0084") -> "0" + stripped.removePrefix("0084")
        stripped.startsWith("84") && stripped.length >= 3 -> "0" + stripped.removePrefix("84")
        else -> stripped
      }
    }
  }
}
