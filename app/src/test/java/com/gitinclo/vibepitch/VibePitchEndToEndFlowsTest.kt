package com.gitinclo.vibepitch

import android.content.Context
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.gitinclo.vibepitch.data.local.LocalGuestSessionManager
import com.gitinclo.vibepitch.data.model.CapturedLead
import com.gitinclo.vibepitch.data.model.NicheCatalog
import com.gitinclo.vibepitch.data.model.NicheKey
import com.gitinclo.vibepitch.data.model.PipelineStage
import com.gitinclo.vibepitch.performance.HardwareTelemetryState
import com.gitinclo.vibepitch.ui.ActiveDemoBrandState
import com.gitinclo.vibepitch.ui.AppTab
import com.gitinclo.vibepitch.ui.QuoteCalculatorState
import com.gitinclo.vibepitch.ui.VibePitchViewModel
import com.gitinclo.vibepitch.ui.features.crm.StorageSyncStatusDotChip
import com.gitinclo.vibepitch.ui.features.livedemo.LiveDemoScreen
import com.gitinclo.vibepitch.ui.features.performance.HardwareTelemetryTopBarBadge
import com.gitinclo.vibepitch.ui.features.studio.BrandStudioScreen
import com.gitinclo.vibepitch.ui.theme.VibePitchTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class VibePitchEndToEndFlowsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun viewModel_quoteCalculationBookingSubmissionAndLeadReceipt_flowEndToEnd() {
        val guestManager = LocalGuestSessionManager(context)
        guestManager.clearAllGuestData()
        guestManager.startOrResumeGuestSession()

        val viewModel = VibePitchViewModel(
            repository = null,
            guestSessionManager = guestManager,
            currentUserId = LocalGuestSessionManager.GUEST_USER_ID,
            isGuestMode = true
        )

        viewModel.switchNichePreset(NicheKey.AUTO_DETAILING)
        val packages = NicheCatalog.getServicePackages(NicheKey.AUTO_DETAILING)
        val addOns = NicheCatalog.getAddOns(NicheKey.AUTO_DETAILING)
        assertTrue(packages.size >= 2)
        assertTrue(addOns.isNotEmpty())

        val lowestPackage = packages.minBy { it.basePrice }
        val highestPackage = packages.maxBy { it.basePrice }

        viewModel.selectServicePackage(lowestPackage.id)
        viewModel.updateUnitQuantity(NicheKey.AUTO_DETAILING.unitMin)
        val (baselineTotal, _) = viewModel.calculateCurrentQuote()

        viewModel.selectServicePackage(highestPackage.id)
        viewModel.updateUnitQuantity(NicheKey.AUTO_DETAILING.unitMax)
        viewModel.toggleAddOn(addOns.first().id)
        val (upgradedTotal, upgradedDeposit) = viewModel.calculateCurrentQuote()

        assertTrue("Expected upgraded quote ($upgradedTotal) > baseline ($baselineTotal)", upgradedTotal > baselineTotal)
        assertTrue("Expected positive deposit", upgradedDeposit > 0)

        // Blank customer fields should fail validation without creating a lead
        val leadCountBefore = guestManager.guestLeads.value.size
        viewModel.submitBookingIntake()
        assertEquals(leadCountBefore, guestManager.guestLeads.value.size)
        assertTrue(viewModel.snackbarMessage.value.orEmpty().contains("customer name"))

        // Populate customer intake and submit
        viewModel.updateBookingForm(
            customerName = "Jordan Avery",
            customerPhone = "555-0192",
            customerEmail = "jordan@example.com",
            preferredDate = "This Weekend Slot",
            notes = "2024 Rivian R1S full detail"
        )
        viewModel.submitBookingIntake()

        val receipt = viewModel.quoteState.value.latestSubmittedLead
        assertNotNull("Expected lead receipt dialog state to populate", receipt)
        assertEquals("Jordan Avery", receipt?.customerName)
        assertEquals(upgradedTotal.toLong(), receipt?.estimatedTotal)
        assertEquals(upgradedDeposit.toLong(), receipt?.depositAmount)
        assertEquals("", viewModel.quoteState.value.customerName)
        assertEquals(leadCountBefore + 1, guestManager.guestLeads.value.size)

        viewModel.dismissLeadReceiptDialog()
        assertNull(viewModel.quoteState.value.latestSubmittedLead)
    }

    @Test
    fun viewModel_brandStudioDraftSaveToCrmAndStageProgression_workEndToEnd() = runBlocking {
        val guestManager = LocalGuestSessionManager(context)
        guestManager.clearAllGuestData()
        guestManager.startOrResumeGuestSession()

        val viewModel = VibePitchViewModel(
            repository = null,
            guestSessionManager = guestManager,
            currentUserId = LocalGuestSessionManager.GUEST_USER_ID,
            isGuestMode = true
        )

        viewModel.selectTab(AppTab.BRAND_STUDIO)
        viewModel.updateActiveBrandDraft(
            businessName = "Summit HVAC & Air",
            contactName = "Elena Torres",
            niche = NicheKey.HOME_TRADES,
            tagline = "Instant 60-Second Comfort Quotes",
            brandColorHex = "#10B981",
            websiteGapNote = "No instant online quote form",
            depositPercent = 25,
            setupFeeOffer = 350,
            monthlyRetainerOffer = 45
        )
        viewModel.saveActiveBrandAsProspectAndLaunch()
        delay(120)

        assertEquals(AppTab.LIVE_DEMO, viewModel.selectedTab.value)
        val savedProspect = guestManager.guestProspects.value.firstOrNull {
            it.businessName == "Summit HVAC & Air"
        }
        assertNotNull("Expected new prospect in Guest CRM", savedProspect)
        val initialStage = PipelineStage.fromKey(savedProspect!!.stage)

        viewModel.advanceProspectStage(savedProspect)
        delay(120)
        val advancedProspect = guestManager.guestProspects.value.first { it.id == savedProspect.id }
        assertEquals(initialStage.nextStage().key, advancedProspect.stage)

        viewModel.deleteProspect(savedProspect.id)
        delay(120)
        assertTrue(guestManager.guestProspects.value.none { it.id == savedProspect.id })
    }

    @Test
    fun liveDemoScreen_switchesNicheCalculatesQuoteAndDisplaysReceiptInCompose() {
        var activeBrand by mutableStateOf(ActiveDemoBrandState())
        var quoteState by mutableStateOf(QuoteCalculatorState())
        var isPresentationMode by mutableStateOf(false)

        composeTestRule.setContent {
            VibePitchTheme {
                LiveDemoScreen(
                    activeBrand = activeBrand,
                    quoteState = quoteState,
                    estimatedTotal = 420,
                    depositAmount = 84,
                    isPresentationMode = isPresentationMode,
                    onTogglePresentationMode = { isPresentationMode = !isPresentationMode },
                    onSwitchRevenueStream = {},
                    onSwitchNichePreset = { niche ->
                        activeBrand = activeBrand.copy(
                            niche = niche,
                            businessName = niche.defaultBusinessName,
                            brandColorHex = niche.defaultColorHex
                        )
                    },
                    onOpenBrandStudio = {},
                    onOpenPitchScript = {},
                    onSelectService = { id -> quoteState = quoteState.copy(selectedServiceId = id) },
                    onUnitQuantityChange = { units -> quoteState = quoteState.copy(unitValue = units) },
                    onToggleAddOn = {},
                    onUpdateBookingForm = { name, phone, email, date, notes ->
                        quoteState = quoteState.copy(
                            customerName = name,
                            customerPhone = phone,
                            customerEmail = email,
                            preferredDate = date,
                            notes = notes
                        )
                    },
                    onSubmitBooking = {
                        quoteState = quoteState.copy(
                            latestSubmittedLead = CapturedLead(
                                id = "lead-demo-1",
                                prospectBusinessName = activeBrand.businessName,
                                customerName = "Taylor Reed",
                                customerPhone = "555-0144",
                                selectedServiceName = "Full Ceramic Detail",
                                preferredDate = "Tomorrow Morning",
                                estimatedTotal = 420L,
                                depositAmount = 84L
                            )
                        )
                    },
                    onDismissLeadReceipt = {
                        quoteState = quoteState.copy(latestSubmittedLead = null)
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Presentation mode button uses string resource R.string.presentation_mode_enter ("Loom View")
        composeTestRule.onNodeWithText("Loom View").assertIsDisplayed()
        composeTestRule.onNodeWithTag("toggle_presentation_mode_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("exit_presentation_mode_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        // Switch niche preset
        composeTestRule.onNodeWithTag("niche_chip_auto_detailing").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText(NicheKey.AUTO_DETAILING.defaultBusinessName).assertIsDisplayed()

        // Submit booking & verify receipt dialog displays and dismisses
        composeTestRule.onNodeWithTag("submit_booking_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Instant Quote Locked In!").assertIsDisplayed()
        composeTestRule.onNodeWithText("Done").performClick()
        composeTestRule.waitForIdle()
        assertNull(quoteState.latestSubmittedLead)
    }

    @Test
    fun touchTargetsAndAccessibility_enforce48dpMinimumAcrossBadgesAndBrandStudio() {
        var selectedHex by mutableStateOf("#F97316")
        var badgeClicks = 0

        composeTestRule.setContent {
            VibePitchTheme {
                Column {
                    HardwareTelemetryTopBarBadge(
                        telemetry = HardwareTelemetryState(),
                        onClick = { badgeClicks++ }
                    )
                    StorageSyncStatusDotChip(
                        isDeviceOnline = true,
                        isGuestMode = true,
                        onClick = { badgeClicks++ }
                    )
                    BrandStudioScreen(
                        activeBrand = ActiveDemoBrandState(brandColorHex = selectedHex),
                        onUpdateBrand = { _, _, _, _, hex, _, _, _, _ -> selectedHex = hex },
                        onSwitchNichePreset = {},
                        onPreviewLiveDemo = {},
                        onSaveProspectAndLaunch = {}
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hardware_telemetry_chip")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()

        composeTestRule.onNodeWithTag("storage_sync_status_chip")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()

        composeTestRule.onNodeWithTag("swatch_10B981")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .assertWidthIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()

        assertEquals(2, badgeClicks)
        assertEquals("#10B981", selectedHex)
    }
}
