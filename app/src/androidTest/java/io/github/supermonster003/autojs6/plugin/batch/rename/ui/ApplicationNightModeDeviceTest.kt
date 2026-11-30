package io.github.supermonster003.autojs6.plugin.batch.rename.ui

import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import io.github.supermonster003.autojs6.plugin.batch.rename.BatchRenameActivity
import io.github.supermonster003.autojs6.plugin.batch.rename.BatchRenamePlugin
import org.autojs.plugin.explorer.api.ExplorerActionHostSessionKeys
import org.autojs.plugin.explorer.api.ExplorerActionIntentExtras
import org.autojs.plugin.explorer.api.ExplorerActionPluginActions
import org.autojs.plugin.explorer.api.ExplorerActionTargetKeys
import org.autojs.plugin.explorer.api.ExplorerActionValues
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import java.util.UUID

/**
 * The night mode recorded with the system on API 31+ and the host copy of the next process. AutoJs6
 * is replaced at the reader; the copy is put back afterwards. The case that ends
 * in following the system matters in a process that started under a recorded mode: run
 * `-e held DARK|LIGHT -e class ...#hold` before it, in its own process.
 */
class ApplicationNightModeDeviceTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext
    private val held = InstrumentationRegistry.getArguments().getString("held")
    private var initial: HostAppearance? = null
    private lateinit var reader: (Context) -> HostAppearance?

    @Before
    fun remember() {
        assumeTrue("UiModeManager.setApplicationNightMode needs API 31", Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
        reader = HostAppearance.reader
        initial = HostAppearanceCopy.load(context)
        HostAppearance.reader = { initial }
    }

    @After
    fun restore() {
        if (!::reader.isInitialized || held != null) return
        HostAppearance.reader = { initial }
        reload()
        open()
        HostAppearance.reader = reader
    }

    @Test
    fun followingAutoJs6RecordsItsAppearanceAndKeepsItWhileItIsNotReadable() {
        assumeTrue(held == null)
        host(dark = true)
        assertTrue(open())
        assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        assertEquals(true, HostAppearanceCopy.load(context)?.dark)

        // The official AutoJs6 of the device is installed, so this one is only not readable for now.
        if (hostInstalled()) {
            HostAppearance.reader = { null }
            reload()
            assertNull(HostAppearanceCopy.load(context))
            open()
            assertEquals(UiModeManager.MODE_NIGHT_YES, ApplicationNightModeSync.appliedForTest)
        }

        host(dark = false)
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)

        hostFollowingTheSystem()
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    @Test
    fun aHostThatChangedSinceTheLastReadIsFollowed() {
        assumeTrue(held == null)
        host(dark = true)
        HostAppearance.reader = { result(dark = false) }
        assertFalse(open())
        assertEquals(UiModeManager.MODE_NIGHT_NO, ApplicationNightModeSync.appliedForTest)
        assertEquals(false, HostAppearanceCopy.load(context)?.dark)
    }

    @Test
    fun aHostThatBeginsToFollowTheSystemDrawsTheSystem() {
        assumeTrue(held == null)
        HostAppearance.reader = { result(systemNight(), followsSystem = true) }
        assertSystem(open())
        assertEquals(UiModeManager.MODE_NIGHT_AUTO, ApplicationNightModeSync.appliedForTest)
    }

    /** Records [held] as the appearance of AutoJs6 for the next process (device scripts only). */
    @Test
    fun hold() {
        assumeTrue("only with -e held", held != null)
        host(dark = held == "DARK")
        assertEquals(held == "DARK", open())
    }

    private fun host(dark: Boolean) {
        HostAppearance.reader = { result(dark) }
        reload()
    }

    private fun hostFollowingTheSystem() {
        HostAppearance.reader = { result(systemNight(), followsSystem = true) }
        reload()
    }

    private fun result(dark: Boolean, followsSystem: Boolean = false) = HostAppearance(-8_531, -8_531, dark, "en", followsSystem)

    private fun reload() {
        HostAppearance.load(context)
    }

    private fun hostInstalled() = runCatching { context.packageManager.getApplicationInfo("org.autojs.autojs6", 0).enabled }.getOrDefault(false)

    /** What an AutoJs6 that follows the system reports as its night mode. */
    private fun systemNight() = context.getSystemService(UiModeManager::class.java).nightMode == UiModeManager.MODE_NIGHT_YES

    private fun assertSystem(dark: Boolean) {
        // Automatic schedules depend on the time of day; only the fixed system modes are compared.
        when (context.getSystemService(UiModeManager::class.java).nightMode) {
            UiModeManager.MODE_NIGHT_YES -> assertTrue("system dark", dark)
            UiModeManager.MODE_NIGHT_NO -> assertFalse("system light", dark)
            else -> Unit
        }
    }

    /** Opens the screen, lets the host refresh settle; whether the screen is drawn dark. */
    private fun open(): Boolean {
        var dark = false
        ActivityScenario.launch<BatchRenameActivity>(request()).use { scenario ->
            SystemClock.sleep(SETTLE_MILLIS)
            scenario.onActivity {
                dark = it.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            }
        }
        return dark
    }

    /** A request of the AutoJs6 file manager for one folder. */
    private fun request() = Intent(ExplorerActionPluginActions.EXECUTE).apply {
        val session = FakeHostSession(parent = listOf("album/"), tree = mapOf("" to listOf("IMG_1.jpg")))
        val target = Bundle().apply {
            putString(ExplorerActionTargetKeys.ID, "album")
            putString(ExplorerActionTargetKeys.DISPLAY_NAME, "album")
            putInt(ExplorerActionTargetKeys.KIND, ExplorerActionValues.TARGET_DIRECTORY)
            putString(ExplorerActionTargetKeys.MIME_TYPE, "inode/directory")
            putLong(ExplorerActionTargetKeys.SIZE, -1L)
            putLong(ExplorerActionTargetKeys.LAST_MODIFIED, 1_700_000_000_000L)
        }
        setClassName(context, BatchRenameActivity::class.java.name)
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        putExtra(ExplorerActionIntentExtras.ACTION_ID, "batch-rename-directory")
        putExtra(ExplorerActionIntentExtras.PROTOCOL_VERSION, BatchRenamePlugin.EXPLORER_PROTOCOL_VERSION)
        putExtra(ExplorerActionIntentExtras.REQUEST_ID, UUID.randomUUID().toString())
        putExtra(ExplorerActionIntentExtras.PARENT_DISPLAY_PATH, "/storage/emulated/0/Pictures")
        putExtra(ExplorerActionIntentExtras.HOST_VERSION_CODE, BatchRenamePlugin.REQUIRED_HOST_VERSION)
        putParcelableArrayListExtra(ExplorerActionIntentExtras.TARGETS, arrayListOf(target))
        putExtra(ExplorerActionIntentExtras.HOST_SESSION, Bundle().apply { putBinder(ExplorerActionHostSessionKeys.BINDER, session.asBinder()) })
    }

    private companion object {
        const val SETTLE_MILLIS = 1_500L
    }
}
