package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

  private lateinit var context: Context
  private lateinit var storage: StorageHelper

  @Before
  fun setUp() {
    context = ApplicationProvider.getApplicationContext()
    context
      .getSharedPreferences("call_prefix_blocker_prefs", Context.MODE_PRIVATE)
      .edit()
      .clear()
      .commit()
    storage = StorageHelper(context)
  }

  @Test
  fun `app name matches localized title`() {
    assertEquals("Chặn Đầu Số", context.getString(R.string.app_name))
  }

  @Test
  fun `normalizes Vietnamese +84, 84, VoLTE IMS, and international numbers accurately`() {
    assertEquals("02412345678", StorageHelper.normalizeVietnameseNumber("+842412345678"))
    assertEquals("0288123456", StorageHelper.normalizeVietnameseNumber("84 288 123 456"))
    assertEquals("0841234567", StorageHelper.normalizeVietnameseNumber("0841234567"))
    assertEquals("0591234567", StorageHelper.normalizeVietnameseNumber("tel:+84-59-123-4567"))
    assertEquals(
      "02412345678",
      StorageHelper.normalizeVietnameseNumber("+842412345678@ims.mnc004.mcc452.3gppnetwork.org"),
    )
    assertEquals("+855971234567", StorageHelper.normalizeVietnameseNumber("+855 97 123 4567"))
  }

  @Test
  fun `sanitizes 84xx prefix and preserves international + prefix`() {
    assertEquals("024", StorageHelper.sanitizePrefixInput("8424"))
    assertEquals("0288", StorageHelper.sanitizePrefixInput("+84 288"))
    assertEquals("+855", StorageHelper.sanitizePrefixInput("+855"))
    assertEquals("1900", StorageHelper.sanitizePrefixInput("1900"))
  }

  @Test
  fun `respects per-prefix toggle state and matches international and hotline numbers`() {
    assertTrue(storage.addPrefix("024") is StorageHelper.AddPrefixResult.Success)
    assertTrue(storage.addPrefix("84288") is StorageHelper.AddPrefixResult.Success)
    assertTrue(storage.addPrefix("+855") is StorageHelper.AddPrefixResult.Success)
    assertTrue(storage.addPrefix("1900") is StorageHelper.AddPrefixResult.Success)

    assertEquals("024", storage.findMatchingPrefix("+84 24 7300 9999"))
    assertEquals("0288", storage.findMatchingPrefix("84288999111"))
    assertEquals("+855", storage.findMatchingPrefix("+855971234567"))
    assertEquals("1900", storage.findMatchingPrefix("+8419001234"))
    assertNull(storage.findMatchingPrefix("+84901234567"))

    // Disable 024 -> should no longer match active blocking, but report pausedMatch in evaluation
    storage.setPrefixEnabled("024", false)
    assertNull(storage.findMatchingPrefix("+84 24 7300 9999"))
    val pausedEval = storage.evaluateNumber("+84 24 7300 9999")
    assertNull(pausedEval.activeMatch)
    assertEquals("024", pausedEval.pausedMatch)

    // Re-enable 024 -> blocks again
    storage.setPrefixEnabled("024", true)
    assertEquals("024", storage.findMatchingPrefix("+84 24 7300 9999"))

    storage.recordBlockedCall("+842473009999", "02473009999", "024")
    val snapshot = storage.getSnapshot()
    assertEquals(1, snapshot.totalBlockedCount)
    assertEquals(1, snapshot.logs.size)
    assertEquals("024", snapshot.logs.first().matchedPrefix)
    assertEquals("+842473009999", snapshot.logs.first().rawNumber)
  }

  @Test
  fun `migrates legacy string array prefixes safely`() {
    context
      .getSharedPreferences("call_prefix_blocker_prefs", Context.MODE_PRIVATE)
      .edit()
      .putString("blocked_prefixes_json", "[\"024\",\"059\"]")
      .commit()

    val prefixes = storage.getBlockedPrefixes()
    assertEquals(2, prefixes.size)
    assertTrue(prefixes.all { it.isEnabled })
    assertEquals("024", storage.findMatchingPrefix("+842411112222"))
  }
}
