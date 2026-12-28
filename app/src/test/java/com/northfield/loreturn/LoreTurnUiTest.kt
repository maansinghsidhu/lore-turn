package com.northfield.loreturn

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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

    private fun waitForTag(tag: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun combatDeckRendersRailAndAdvancesTurn() {
        waitForTag("canvas_initiative_rail")
        composeRule.onNodeWithTag("canvas_initiative_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_next_turn").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        waitForTag("btn_dmg5_0")
        composeRule.onNodeWithTag("btn_dmg5_0").performScrollTo().assertIsDisplayed().performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun balancerTabDisplaysDifficultyGaugeAndAdjustsParty() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_balancer").performClick()
        waitForTag("canvas_difficulty_gauge")
        composeRule.onNodeWithTag("canvas_difficulty_gauge").assertIsDisplayed()
        composeRule.onNodeWithTag("btn_party_size_plus").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("txt_difficulty_tier").assertIsDisplayed()
    }

    @Test
    fun codexAndDossierTabsRenderAndProPreviewToggles() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("tab_codex").performClick()
        waitForTag("input_codex_search")
        composeRule.onNodeWithTag("input_codex_search").assertIsDisplayed()

        composeRule.onNodeWithTag("tab_dossier").performClick()
        waitForTag("btn_open_paywall")
        composeRule.onNodeWithTag("btn_open_paywall").performScrollTo().assertIsDisplayed()

        val app = ApplicationProvider.getApplicationContext<Application>() as LoreTurnApplication
        app.billingManager.setProPreviewEnabled(false)
        composeRule.waitUntil(timeoutMillis = 3_000) { !app.billingManager.state.value.isPro }
        assertFalse(app.billingManager.state.value.isPro)

        app.billingManager.setProPreviewEnabled(true)
        composeRule.waitUntil(timeoutMillis = 3_000) { app.billingManager.state.value.isPro }
        assertTrue(app.billingManager.state.value.offers.any { it.productId == LoreBillingProducts.YEARLY_ID })
        app.billingManager.setProPreviewEnabled(false)
    }

    @Test
    fun quickCombatRollerOpensAndRolls() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("btn_quick_roller").performClick()
        waitForTag("btn_roll_die_now")
        composeRule.onNodeWithTag("btn_roll_die_now").assertIsDisplayed().performClick()
        composeRule.onNodeWithTag("txt_quick_roll_total").assertIsDisplayed()
    }
}
