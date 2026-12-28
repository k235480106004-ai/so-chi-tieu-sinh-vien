package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.security.PasswordHasher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
    assertEquals("Sổ Chi Tiêu", appName)
  }

  @Test
  fun `pbkdf2 password hasher uses random salt and verifies accurately`() {
    val hash1 = PasswordHasher.hash("matkhau123", iterations = 1_000)
    val hash2 = PasswordHasher.hash("matkhau123", iterations = 1_000)

    assertNotEquals(hash1.saltBase64, hash2.saltBase64)
    assertNotEquals(hash1.hashBase64, hash2.hashBase64)
    assertTrue(PasswordHasher.verify("matkhau123", hash1.hashBase64, hash1.saltBase64, hash1.iterations))
    assertFalse(PasswordHasher.verify("sai_mat_khau", hash1.hashBase64, hash1.saltBase64, hash1.iterations))
  }
}
