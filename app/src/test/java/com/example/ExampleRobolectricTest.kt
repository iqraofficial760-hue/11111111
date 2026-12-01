package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppRoute
import com.example.data.model.BottomTab
import com.example.data.model.GiftCategory
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.AnuLiveTheme
import com.example.viewmodel.AnuLiveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `auth screen renders ANU Live branding and Sign in with Google button`() {
        composeRule.setContent {
            AnuLiveTheme {
                AuthScreen(
                    onAuthSuccess = {},
                    enableAutoSignIn = false
                )
            }
        }
        composeRule.onNodeWithTag("auth_brand_title").assertIsDisplayed()
        composeRule.onNodeWithTag("google_sign_in_button").assertIsDisplayed()
    }

    @Test
    fun `home launches with carousel feature cards and 3 bottom tabs`() {
        composeRule.setContent {
            AnuLiveTheme {
                AnuLiveRootApp(viewModel = AnuLiveViewModel())
            }
        }
        composeRule.onNodeWithTag("home_hero_carousel").assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_ranking").assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_cp").assertIsDisplayed()
        composeRule.onNodeWithTag("feature_card_family").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_tab_home").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_tab_message").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_tab_me").assertIsDisplayed()
    }

    @Test
    fun `navigating bottom tabs to Message and Me displays expected views and sign out`() {
        composeRule.setContent {
            AnuLiveTheme {
                AnuLiveRootApp(viewModel = AnuLiveViewModel())
            }
        }
        composeRule.onNodeWithTag("bottom_tab_message").performClick()
        composeRule.onNodeWithTag("message_hub_search").assertIsDisplayed()

        composeRule.onNodeWithTag("bottom_tab_me").performClick()
        composeRule.onNodeWithTag("me_username").assertIsDisplayed()
        composeRule.onNodeWithTag("me_wallet_banner").assertIsDisplayed()
    }

    @Test
    fun `entering live room and opening gift sheet works`() {
        composeRule.setContent {
            AnuLiveTheme {
                AnuLiveRootApp(viewModel = AnuLiveViewModel())
            }
        }
        composeRule.onNodeWithTag("home_rooms_grid")
            .performScrollToNode(hasTestTag("home_room_card_room_jalane"))
        composeRule.onNodeWithTag("home_room_card_room_jalane").performClick()
        composeRule.onNodeWithTag("room_host_seat").assertIsDisplayed()
        composeRule.onNodeWithTag("room_seat_5").assertIsDisplayed()

        composeRule.onNodeWithTag("room_gift_button").assertIsDisplayed().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("gift_bottom_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("gift_send_confirm_button").assertIsDisplayed()
    }

    @Test
    fun `viewmodel handles seat join gift deduction vip 1 to 8 upgrade and vip 9 lock`() {
        val vm = AnuLiveViewModel()
        assertEquals(BottomTab.HOME, vm.uiState.value.selectedBottomTab)
        assertTrue(vm.uiState.value.rooms.isNotEmpty())

        vm.openRoom("room_jalane")
        assertEquals(AppRoute.LIVE_ROOM, vm.uiState.value.currentRoute)
        vm.toggleSeat(5)
        val seat5 = vm.uiState.value.activeRoom?.seats?.first { it.number == 5 }
        assertEquals(vm.uiState.value.currentUser.id, seat5?.occupant?.id)

        val initialCoins = vm.uiState.value.wallet.balance
        vm.openGiftSheet("jalane")
        vm.selectGiftCategory(GiftCategory.GIFT)
        vm.selectGift("gift_heart")
        vm.setGiftQuantity(2)
        vm.sendSelectedGift()
        assertEquals(initialCoins - 540L, vm.uiState.value.wallet.balance)

        vm.selectOrUpgradeVip(8)
        assertEquals(8, vm.uiState.value.currentUser.vipLevel)
        assertNotNull(vm.uiState.value.vipLevelUpNotice)
        vm.selectOrUpgradeVip(9)
        assertEquals(8, vm.uiState.value.currentUser.vipLevel)
    }

    @Test
    fun `read app name and firestore database id from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        val dbId = context.getString(R.string.firestore_database_id)
        assertEquals("ANU Live", appName)
        assertEquals("ai-studio-android-anulive-0370f0b8-f64e-4475-937e-b500c14b700e", dbId)
    }
}
