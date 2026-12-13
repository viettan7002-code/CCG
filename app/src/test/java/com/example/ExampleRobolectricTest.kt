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
    context.getSharedPreferences("call_prefix_blocker_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    storage = StorageHelper(context)
  }

  @Test
  fun `app name matches localized title`() {
    assertEquals("Chặn Đầu Số", context.getString(R.string.app_name))
  }

  @Test
  fun `normalizes Vietnamese +84 and 84 phone numbers accurately`() {
    assertEquals("02412345678", StorageHelper.normalizeVietnameseNumber("+842412345678"))
    assertEquals("0288123456", StorageHelper.normalizeVietnameseNumber("84 288 123 456"))
    assertEquals("0841234567", StorageHelper.normalizeVietnameseNumber("0841234567"))
    assertEquals("0591234567", StorageHelper.normalizeVietnameseNumber("tel:+84-59-123-4567"))
  }

  @Test
  fun `adds prefixes, matches normalized incoming numbers, and logs blocked calls`() {
    assertTrue(storage.addPrefix("024") is StorageHelper.AddPrefixResult.Success)
    assertTrue(storage.addPrefix("+84288") is StorageHelper.AddPrefixResult.Success)

    assertEquals("024", storage.findMatchingPrefix("+84 24 7300 9999"))
    assertEquals("0288", storage.findMatchingPrefix("84288999111"))
    assertNull(storage.findMatchingPrefix("+84901234567"))

    storage.recordBlockedCall("+842473009999", "02473009999", "024")
    val snapshot = storage.getSnapshot()
    assertEquals(1, snapshot.totalBlockedCount)
    assertEquals(1, snapshot.logs.size)
    assertEquals("024", snapshot.logs.first().matchedPrefix)
    assertEquals("+842473009999", snapshot.logs.first().rawNumber)
  }
}
