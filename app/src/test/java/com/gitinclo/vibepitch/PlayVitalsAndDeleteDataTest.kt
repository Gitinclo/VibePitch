package com.gitinclo.vibepitch

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.gitinclo.vibepitch.data.local.LocalGuestSessionManager
import com.gitinclo.vibepitch.data.model.NicheKey
import com.gitinclo.vibepitch.performance.DeviceRamTier
import com.gitinclo.vibepitch.performance.HardwareGovernor
import com.gitinclo.vibepitch.performance.HardwareTelemetryState
import com.gitinclo.vibepitch.performance.PlayMemoryVitalsEvaluator
import com.gitinclo.vibepitch.performance.VitalsComplianceStatus
import com.gitinclo.vibepitch.ui.UserDataDeletionUiState
import com.gitinclo.vibepitch.ui.VibePitchViewModel
import com.gitinclo.vibepitch.ui.features.compliance.ComplianceDocsDialog
import com.gitinclo.vibepitch.ui.features.performance.Realme8HardwareHudDialog
import com.gitinclo.vibepitch.ui.theme.VibePitchTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PlayVitalsAndDeleteDataTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun playMemoryVitalsEvaluator_classifiesTiersAndEvaluatesFeb2027PolicyThresholds() {
        assertEquals(DeviceRamTier.TIER_4GB, PlayMemoryVitalsEvaluator.classifyRamTier(4096))
        assertEquals(DeviceRamTier.TIER_6GB, PlayMemoryVitalsEvaluator.classifyRamTier(6144))
        assertEquals(DeviceRamTier.TIER_8GB_PLUS, PlayMemoryVitalsEvaluator.classifyRamTier(8192))

        // Nominal 4 GB baseline -> COMPLIANT
        val nominal = PlayMemoryVitalsEvaluator.evaluate(
            totalDeviceRamMb = 4096,
            foregroundRamMb = 95,
            retainedBgBitmapMb = 0,
            localStorageBytes = 5L * 1024L * 1024L,
            cacheDirBytes = 512L * 1024L
        )
        assertEquals(VitalsComplianceStatus.COMPLIANT, nominal.status)
        assertEquals(180, nominal.foregroundBudgetMb)
        assertEquals(90, nominal.backgroundBudgetMb)

        // Above 80% of 4 GB FG budget (150 / 180 = 83%) -> WATCH
        val watch = PlayMemoryVitalsEvaluator.evaluate(
            totalDeviceRamMb = 4096,
            foregroundRamMb = 150,
            retainedBgBitmapMb = 0,
            localStorageBytes = 2L * 1024L * 1024L
        )
        assertEquals(VitalsComplianceStatus.WATCH, watch.status)

        // Retained background bitmap > 0 MB -> ACTION_REQUIRED (violates 0 MB BG bitmap rule)
        val bitmapViolation = PlayMemoryVitalsEvaluator.evaluate(
            totalDeviceRamMb = 8192,
            foregroundRamMb = 100,
            retainedBgBitmapMb = 12,
            localStorageBytes = 1L * 1024L * 1024L
        )
        assertEquals(VitalsComplianceStatus.ACTION_REQUIRED, bitmapViolation.status)
        assertTrue(bitmapViolation.advisories.any { it.contains("0 MB background policy") })

        // Local ROM > 25 MB on 4 GB tier -> ACTION_REQUIRED
        val romViolation = PlayMemoryVitalsEvaluator.evaluate(
            totalDeviceRamMb = 4096,
            foregroundRamMb = 60,
            retainedBgBitmapMb = 0,
            localStorageBytes = 30L * 1024L * 1024L
        )
        assertEquals(VitalsComplianceStatus.ACTION_REQUIRED, romViolation.status)
        assertTrue(romViolation.advisories.any { it.contains("ROM budget") })
    }

    @Test
    fun hardwareGovernor_performMemoryTrim_clearsEphemeralCacheAndRefreshesPlayVitals() {
        val tempFile = File(context.cacheDir, "vitals_test_cache.tmp")
        tempFile.writeBytes(ByteArray(8 * 1024) { 0x42 })
        assertTrue(tempFile.exists())

        val governor = HardwareGovernor(context)
        val reclaimedKb = governor.performMemoryTrim("PLAY_VITALS_TRIM")

        assertFalse("Expected ephemeral cache file to be deleted", tempFile.exists())
        assertTrue("Expected at least 8 KB reclaimed, got $reclaimedKb", reclaimedKb >= 8L)
        assertEquals("PLAY_VITALS_TRIM", governor.telemetry.value.lastMemoryTrimLevel)
        assertEquals(reclaimedKb, governor.telemetry.value.lastReclaimedCacheKb)
        assertNotNull(governor.telemetry.value.playVitals)
    }

    @Test
    fun viewModel_executeDeleteMyData_erasesLocalGuestDataAndReportsHonestGuestCloudGuard() = runBlocking {
        val guestManager = LocalGuestSessionManager(context)
        guestManager.startOrResumeGuestSession()
        guestManager.addProspect(
            businessName = "Temp Test Bakery",
            contactName = "Elena Vance",
            nicheKey = NicheKey.SALON_AND_CLEANERS,
            websiteGapNote = "Manual bookings",
            setupFeeOffer = 300,
            monthlyRetainerOffer = 45,
            depositPercent = 25
        )
        guestManager.captureLead(
            businessName = "Temp Test Bakery",
            contactName = "Pat Client",
            nicheKey = NicheKey.SALON_AND_CLEANERS,
            notes = "Needs booking demo"
        )
        assertTrue(guestManager.guestLeads.value.isNotEmpty())

        val viewModel = VibePitchViewModel(
            repository = null,
            guestSessionManager = guestManager,
            currentUserId = LocalGuestSessionManager.GUEST_USER_ID,
            isGuestMode = true
        )

        // 1. Delete local guest storage
        viewModel.executeDeleteMyData(deleteLocal = true, deleteCloud = false)
        delay(100)
        assertTrue(viewModel.dataDeletionState.value.localCleared)
        assertNull(viewModel.dataDeletionState.value.errorMessage)
        assertNotNull(viewModel.dataDeletionState.value.statusMessage)
        assertTrue("Expected local guest leads to be cleared", guestManager.guestLeads.value.isEmpty())

        // 2. Request cloud deletion while in Guest Mode -> honest guard error
        viewModel.executeDeleteMyData(deleteLocal = false, deleteCloud = true)
        delay(100)
        assertNotNull(viewModel.dataDeletionState.value.errorMessage)
        assertTrue(
            viewModel.dataDeletionState.value.errorMessage!!.contains("Permanent Business Account")
        )
    }

    @Test
    fun complianceDocsDialog_deleteMyDataFlow_supportsGranularSelectionAndConfirmationInCompose() {
        var executedLocal: Boolean? = null
        var executedCloud: Boolean? = null
        var executedSignOut: Boolean? = null
        var deletionState by mutableStateOf(UserDataDeletionUiState())

        composeTestRule.setContent {
            VibePitchTheme {
                ComplianceDocsDialog(
                    onDismiss = {},
                    isGuestMode = false,
                    isDeviceOnline = true,
                    deletionState = deletionState,
                    onExecuteDeleteMyData = { local, cloud, signOut ->
                        executedLocal = local
                        executedCloud = cloud
                        executedSignOut = signOut
                        deletionState = UserDataDeletionUiState(
                            localCleared = local,
                            cloudDeletedCount = if (cloud) 4 else null,
                            statusMessage = "Deleted selected records."
                        )
                    },
                    onClearDeletionStatus = { deletionState = UserDataDeletionUiState() }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch to DELETE DATA tab and open Delete My Data dialog
        composeTestRule.onNodeWithTag("compliance_doc_tab_data_safety").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("data_safety_delete_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_delete_my_data_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("delete_my_data_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("confirm_delete_my_data_button").assertIsEnabled()

        // Uncheck both -> Confirm button must disable
        composeTestRule.onNodeWithTag("delete_local_data_checkbox").performClick()
        composeTestRule.onNodeWithTag("delete_cloud_data_checkbox").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_my_data_button").assertIsNotEnabled()

        // Re-check Cloud + Sign Out -> Confirm button enabled and invokes handler
        composeTestRule.onNodeWithTag("delete_cloud_data_checkbox").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("delete_sign_out_checkbox").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_delete_my_data_button").assertIsEnabled().performClick()
        composeTestRule.waitForIdle()

        assertEquals(false, executedLocal)
        assertEquals(true, executedCloud)
        assertEquals(true, executedSignOut)
        composeTestRule.onNodeWithTag("delete_dialog_status_message").assertIsDisplayed()
    }

    @Test
    fun realme8HardwareHudDialog_displaysPlayFeb2027VitalsCardAndStatusBadge() {
        val sampleVitals = PlayMemoryVitalsEvaluator.evaluate(
            totalDeviceRamMb = 4096,
            foregroundRamMb = 88,
            retainedBgBitmapMb = 0,
            localStorageBytes = 2048L * 1024L,
            cacheDirBytes = 256L * 1024L
        )
        composeTestRule.setContent {
            VibePitchTheme {
                Realme8HardwareHudDialog(
                    telemetry = HardwareTelemetryState(playVitals = sampleVitals),
                    onSelectRefreshRateMode = {},
                    onSelectGpuRenderScaleMode = {},
                    onPerformMemoryTrim = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("play_vitals_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_vitals_status_badge").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("play_vitals_advisory_text").performScrollTo().assertIsDisplayed()
    }
}
