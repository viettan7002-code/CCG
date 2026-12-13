package com.example

import android.app.Application
import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import android.os.PowerManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class BlockerTab(val label: String) {
  PREFIXES("Đầu số chặn"),
  HISTORY("Lịch sử & Thống kê"),
  SYSTEM("Pin & Hệ thống"),
}

data class CallBlockerUiState(
  val selectedTab: BlockerTab = BlockerTab.PREFIXES,
  val prefixInput: String = "",
  val inputError: String? = null,
  val feedbackMessage: String? = null,
  val blockedPrefixes: List<BlockedPrefix> = emptyList(),
  val blockedLogs: List<BlockedCallLog> = emptyList(),
  val totalBlockedCount: Int = 0,
  val isCallScreeningRoleHeld: Boolean = false,
  val isCallScreeningRoleAvailable: Boolean = true,
  val isIgnoringBatteryOptimizations: Boolean = false,
  val testNumberInput: String = "",
  val testEvaluation: MatchEvaluation? = null,
)

class CallBlockerViewModel(application: Application) : AndroidViewModel(application) {

  private val storage = StorageHelper(application)

  private val _uiState = MutableStateFlow(CallBlockerUiState())
  val uiState: StateFlow<CallBlockerUiState> = _uiState.asStateFlow()

  init {
    refreshSystemStatuses()
    viewModelScope.launch {
      storage.observeSnapshot().collect { snapshot ->
        _uiState.update { state ->
          val updatedEval =
            if (state.testNumberInput.isNotBlank()) {
              storage.evaluateNumber(state.testNumberInput)
            } else {
              null
            }
          state.copy(
            blockedPrefixes = snapshot.prefixes,
            blockedLogs = snapshot.logs,
            totalBlockedCount = snapshot.totalBlockedCount,
            testEvaluation = updatedEval,
          )
        }
      }
    }
  }

  fun selectTab(tab: BlockerTab) {
    _uiState.update { it.copy(selectedTab = tab, feedbackMessage = null) }
  }

  fun onPrefixInputChanged(value: String) {
    val filtered = value.filter { it.isDigit() || it == '+' || it == ' ' }
    _uiState.update { it.copy(prefixInput = filtered, inputError = null) }
  }

  fun onTestNumberInputChanged(value: String) {
    val filtered = value.filter { it.isDigit() || it == '+' || it == ' ' || it == '-' }
    val evaluation = if (filtered.isNotBlank()) storage.evaluateNumber(filtered) else null
    _uiState.update {
      it.copy(testNumberInput = filtered, testEvaluation = evaluation)
    }
  }

  fun addPrefixFromInput() {
    addPrefix(_uiState.value.prefixInput, clearInputOnSuccess = true)
  }

  fun addPrefix(rawPrefix: String, clearInputOnSuccess: Boolean = false) {
    when (val result = storage.addPrefix(rawPrefix)) {
      is StorageHelper.AddPrefixResult.Success -> {
        _uiState.update { state ->
          state.copy(
            prefixInput = if (clearInputOnSuccess) "" else state.prefixInput,
            inputError = null,
            feedbackMessage = "Đã thêm & bật chặn đầu số ${result.prefix}",
          )
        }
      }
      is StorageHelper.AddPrefixResult.Invalid -> {
        _uiState.update { it.copy(inputError = result.message) }
      }
      is StorageHelper.AddPrefixResult.Duplicate -> {
        _uiState.update { it.copy(inputError = result.message) }
      }
    }
  }

  fun togglePrefix(prefix: String, enabled: Boolean) {
    storage.setPrefixEnabled(prefix, enabled)
    val statusText = if (enabled) "Đã bật chặn đầu số $prefix" else "Đã tạm tắt đầu số $prefix"
    _uiState.update { it.copy(feedbackMessage = statusText) }
  }

  fun removePrefix(prefix: String) {
    storage.removePrefix(prefix)
    _uiState.update { it.copy(feedbackMessage = "Đã xóa đầu số $prefix") }
  }

  fun clearHistory(resetCounter: Boolean = false) {
    if (resetCounter) {
      storage.resetAllStatistics()
      _uiState.update { it.copy(feedbackMessage = "Đã xóa lịch sử và đặt lại bộ đếm") }
    } else {
      storage.clearLogs()
      _uiState.update { it.copy(feedbackMessage = "Đã xóa danh sách nhật ký cuộc gọi") }
    }
  }

  fun clearFeedback() {
    _uiState.update { it.copy(feedbackMessage = null) }
  }

  fun refreshSystemStatuses() {
    val context = getApplication<Application>()
    val roleHeld: Boolean
    val roleAvailable: Boolean
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val roleManager = context.getSystemService(RoleManager::class.java)
      roleAvailable = roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true
      roleHeld = roleManager?.isRoleHeld(RoleManager.ROLE_CALL_SCREENING) == true
    } else {
      roleAvailable = false
      roleHeld = false
    }

    val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    val ignoringBattery =
      powerManager?.isIgnoringBatteryOptimizations(context.packageName) == true

    _uiState.update {
      it.copy(
        isCallScreeningRoleHeld = roleHeld,
        isCallScreeningRoleAvailable = roleAvailable,
        isIgnoringBatteryOptimizations = ignoringBattery,
      )
    }
  }
}
