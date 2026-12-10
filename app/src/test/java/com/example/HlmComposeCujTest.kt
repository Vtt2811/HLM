package com.example

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import com.example.data.AppDatabase
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class HlmComposeCujTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @After
    fun tearDown() {
        AppDatabase.resetForTest()
    }

    @Test
    fun `full critical user journeys work offline across all tabs`() {
        composeRule.waitForIdle()

        // 1. Dashboard loads with HLM brand & all 4 quick actions
        composeRule.onNodeWithText("HLM").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_new_sale_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_add_stock_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_add_downline_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("quick_backup_btn").assertIsDisplayed()

        // 2. Navigate to Stock tab and add a Herbalife product
        composeRule.onNodeWithTag("nav_stock").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fab_add_stock").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("product_name_input").performScrollTo().performTextInput("Formula 1 Vanilla")
        composeRule.onNodeWithTag("product_price_input").performScrollTo().performTextInput("2200")
        composeRule.onNodeWithTag("save_product_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Formula 1 Vanilla").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Formula 1 Vanilla").assertIsDisplayed()

        // 3. Navigate to Sales tab and record a partial-payment order
        composeRule.onNodeWithTag("nav_sales").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fab_add_sale").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("order_customer_input").performScrollTo().performTextInput("Meena Ben")
        composeRule.onNodeWithTag("order_product_input").performScrollTo().performTextInput("Formula 1 Vanilla")
        composeRule.onNodeWithTag("order_price_input").performScrollTo().performTextInput("2200")
        composeRule.onNodeWithTag("order_paid_input").performScrollTo().performTextInput("1000")
        composeRule.onNodeWithTag("save_order_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Meena Ben").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Meena Ben").assertIsDisplayed()

        // 4. Navigate to Team tab, add a downline member, open profile, and log work
        composeRule.onNodeWithTag("nav_team").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("fab_add_downline").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("downline_name_input").performScrollTo().performTextInput("Kavita Sharma")
        composeRule.onNodeWithTag("save_downline_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Kavita Sharma").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Kavita Sharma").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("detail_log_work_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("worklog_sales_input").performScrollTo().performTextInput("5500")
        composeRule.onNodeWithTag("worklog_vp_input").performScrollTo().performTextInput("120")
        composeRule.onNodeWithTag("save_worklog_button").performScrollTo().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("120 VP").fetchSemanticsNodes().size == 2
        }
        // Verify 120 VP appears in both Member Total VP summary and Work Log item
        composeRule.onAllNodesWithText("120 VP").assertCountEquals(2)
        composeRule.onAllNodesWithText("120 VP").onFirst().assertIsDisplayed()

        // Navigate back from detail to Team list
        composeRule.onNodeWithTag("downline_detail_back").performClick()
        composeRule.waitForIdle()

        // 5. Navigate to Settings & test instant offline language switching and accessibility
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("lang_chip_hi"))
        composeRule.onNodeWithTag("lang_chip_hi").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("स्टॉक").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("स्टॉक").assertIsDisplayed()

        // Switch back to English
        composeRule.onNodeWithTag("lang_chip_en").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText("Stock").fetchSemanticsNodes().isNotEmpty()
        }

        // Scroll to and toggle accessibility switches
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("large_text_switch"))
        composeRule.onNodeWithTag("large_text_switch").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settings_list").performScrollToNode(hasTestTag("high_contrast_switch"))
        composeRule.onNodeWithTag("high_contrast_switch").performClick()
        composeRule.waitForIdle()

        // 6. Return to Home dashboard and verify live totals are rendered
        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("metric_payment_due").assertIsDisplayed()
    }
}
