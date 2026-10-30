package com.mas.tikdown

import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Smoke test startup: tirikan Application.onCreate + Activity.onCreate.
// Differential: test ini dijalankan di commit aman vs commit FC.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class StartupSmokeTest {

    @Test
    fun application_onCreate_tanpaCrash() {
        val app = ApplicationProvider.getApplicationContext<TikDownApp>()
        assertEquals("com.naufalirfan.tikdown", app.packageName)
    }

    @Test
    fun mainActivity_onCreate_tanpaCrash() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).create()
        assertNotNull(controller.get())
    }
}
