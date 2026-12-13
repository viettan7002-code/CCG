package com.example

import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService

class PrefixCallScreeningService : CallScreeningService() {

  override fun onScreenCall(callDetails: Call.Details) {
    // Only screen incoming calls on Android Q+ where callDirection is available
    if (
      Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
        callDetails.callDirection == Call.Details.DIRECTION_OUTGOING
    ) {
      respondToCall(callDetails, allowCallResponse())
      return
    }

    val rawNumber = callDetails.handle?.schemeSpecificPart?.trim().orEmpty()
    if (rawNumber.isEmpty()) {
      respondToCall(callDetails, allowCallResponse())
      return
    }

    val storage = StorageHelper(applicationContext)
    val normalizedNumber = StorageHelper.normalizeVietnameseNumber(rawNumber)
    val matchedPrefix = storage.findMatchingPrefix(rawNumber)

    if (matchedPrefix != null) {
      storage.recordBlockedCall(
        rawPhoneNumber = rawNumber,
        normalizedNumber = normalizedNumber,
        matchedPrefix = matchedPrefix,
      )
      val rejectResponse =
        CallResponse.Builder()
          .setDisallowCall(true)
          .setRejectCall(true)
          .setSkipCallLog(false)
          .setSkipNotification(true)
          .build()
      respondToCall(callDetails, rejectResponse)
    } else {
      respondToCall(callDetails, allowCallResponse())
    }
  }

  private fun allowCallResponse(): CallResponse =
    CallResponse.Builder()
      .setDisallowCall(false)
      .setRejectCall(false)
      .setSkipCallLog(false)
      .setSkipNotification(false)
      .build()
}
