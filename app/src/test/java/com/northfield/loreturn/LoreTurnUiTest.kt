package com.northfield.loreturn

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.northfield.loreturn.data.billing.LoreBillingProducts
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class LoreTurnUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun combatDeckRendersRailAndAdvancesTurn() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("canvas_initiative_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_next_turn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_dmg5_0").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun balancerTabDisplaysDifficultyGaugeAndAdjustsParty() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_balancer").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("canvas_difficulty_gauge").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_party_size_plus").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("txt_difficulty_tier").assertIsDisplayed()
    }

    @Test
    fun codexAndDossierTabsRenderAndProPreviewToggles() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_codex").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("input_codex_search").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_dossier").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_open_paywall").assertIsDisplayed()

        val app = ApplicationProvider.getApplicationContext<Application>() as LoreTurnApplication
        assertFalse(app.billingManager.state.value.isPro)
        app.billingManager.setProPreviewEnabled(true)
        composeRule.waitUntil(timeoutMillis = 3_000) {
            app.billingManager.state.value.isPro
        }
        assertTrue(app.billingManager.state.value.offers.any { it.productId == LoreBillingProducts.YEARLY_ID })
    }

    @Test
    fun quickCombatRollerOpensAndRolls() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_quick_roller").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_roll_die_now").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("txt_quick_roll_total").assertIsDisplayed()
    }
}
