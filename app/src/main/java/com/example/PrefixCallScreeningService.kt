package com.example

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService

class PrefixCallScreeningService : CallScreeningService() {

  override fun onScreenCall(callDetails: Call.Details) {
    // Allow outgoing calls immediately; screen incoming and unknown-direction calls
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
        callDetails.callDirection == Call.Details.DIRECTION_OUTGOING
    ) {
      respondToCall(callDetails, allowCallResponse())
      return
    }

    val rawNumber = extractPhoneNumber(callDetails)
    if (rawNumber.isEmpty()) {
      respondToCall(callDetails, allowCallResponse())
      return
    }

    val storage = StorageHelper(applicationContext)
    val evaluation = storage.evaluateNumber(rawNumber)
    val matchedPrefix = evaluation.activeMatch

    if (matchedPrefix != null) {
      // Respond immediately before disk I/O so Android rejects the call before ringing
      val rejectResponse =
        CallResponse.Builder()
          .setDisallowCall(true)
          .setRejectCall(true)
          .setSkipCallLog(false)
          .setSkipNotification(true)
          .build()
      respondToCall(callDetails, rejectResponse)

      storage.recordBlockedCall(
        rawPhoneNumber = rawNumber,
        normalizedNumber = evaluation.normalizedNumber,
        matchedPrefix = matchedPrefix,
      )
    } else {
      respondToCall(callDetails, allowCallResponse())
    }
  }

  private fun extractPhoneNumber(callDetails: Call.Details): String {
    val handleNumber = callDetails.handle?.schemeSpecificPart?.trim().orEmpty()
    if (handleNumber.isNotEmpty()) return handleNumber
    return callDetails.gatewayInfo?.originalAddress?.schemeSpecificPart?.trim().orEmpty()
  }

  private fun allowCallResponse(): CallResponse =
    CallResponse.Builder()
      .setDisallowCall(false)
      .setRejectCall(false)
      .setSkipCallLog(false)
      .setSkipNotification(false)
      .build()
}
