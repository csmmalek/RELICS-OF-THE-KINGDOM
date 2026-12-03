package com.example

import com.example.update.AppUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {
    private val rel = """{"tag_name":"v1.0.7","body":"notes","assets":[
        {"name":"game-1.0.7.apk","browser_download_url":"https://x/a.apk","size":42}]}"""

    @Test
    fun comparesVersionsNumerically() {
        assertTrue(AppUpdater.isNewer("1.0.10", "1.0.9"))
        assertTrue(AppUpdater.isNewer("1.0.1", "1.0"))
        assertFalse(AppUpdater.isNewer("1.0.7", "1.0.7"))
        assertFalse(AppUpdater.isNewer("1.0.6", "1.0.7"))
    }

    @Test
    fun parsesNewerReleaseWithApk() {
        val info = AppUpdater.parse("[$rel]", "1.0")
        assertNotNull(info)
        assertEquals("1.0.7", info!!.version)
        assertEquals("https://x/a.apk", info.apkUrl)
        assertEquals(42L, info.sizeBytes)
    }

    @Test
    fun ignoresSameVersionAndNonVersionTags() {
        assertNull(AppUpdater.parse("[$rel]", "1.0.7"))
        assertNull(AppUpdater.parse("[" + rel.replace("v1.0.7", "latest") + "]", "1.0"))
    }
}
