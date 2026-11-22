package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.ThreatCategory
import com.example.model.ThreatItem
import com.example.model.ThreatSeverity
import com.example.security.ThreatScannerEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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
    assertEquals("Hyper-LuX A&O", appName)
  }

  @Test
  fun `test threat scanner engine initialization`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val engine = ThreatScannerEngine(context)
    assertNotNull(engine.selfPackageName)
  }
}
