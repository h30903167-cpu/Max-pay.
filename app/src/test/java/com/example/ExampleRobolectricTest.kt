package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MarketOrderEntity
import com.example.data.local.UserAccountEntity
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BuyDetailsScreen
import com.example.ui.screens.BuyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MineScreen
import com.example.ui.screens.TeamScreen
import com.example.ui.screens.UpiScreen
import com.example.ui.theme.MaxPayTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val sampleUser = UserAccountEntity(
    phone = "9876543210",
    password = "secret",
    agentId = "MX123456",
    registeredUpiId = "test@ybl",
    inviteCodeSelf = "MAX999"
  )

  private val sampleOrder = MarketOrderEntity(
    orderNo = "ORD123456",
    category = "UPI",
    priceInr = 2500.0,
    rewardAmount = 87.5,
    itokenTotal = 2587.5,
    rewardLabel = "3.5%",
    walletType = "UPI",
    usdtAmount = 0.0
  )

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("MaxPay", appName)
  }

  @Test
  fun `main activity launches and destroys cleanly`() {
    val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
    val activity = controller.get()
    assertEquals("MaxPay", activity.getString(R.string.app_name))
    controller.pause().stop().destroy()
  }

  @Test
  fun `home screen renders cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        HomeScreen(
          user = sampleUser,
          upiAccounts = emptyList(),
          orderHistory = emptyList(),
          onGoBuy = {},
          onGoBuyHistory = {},
          onGoSellHistory = {},
          onGoLinkUpi = {},
          onToggleAutoSelling = {},
          onCreateSellOrder = { _, _, _ -> },
          onUpdateOrderSize = { _, _, _ -> },
          onOpenEventCenter = {},
          onOpenTransactionHistory = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_promo_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_buy_button").assertIsDisplayed()
  }

  @Test
  fun `auth login and register render cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        AuthScreen(
          initialSavedPhone = "",
          initialSavedPassword = "",
          initialSavePassword = false,
          authError = null,
          duplicatePhoneForLogin = null,
          onConsumeDuplicatePhone = {},
          onClearAuthError = {},
          onLogin = { _, _, _ -> },
          onRegister = { _, _, _, _, _ -> },
          onResetPassword = { _, _, _, _ -> },
          onShowMessage = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("login_submit_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("go_register_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("register_upi_input").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `buy details screen renders cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        BuyDetailsScreen(
          order = sampleOrder,
          registeredUpiId = "user@ybl",
          upiAccounts = emptyList(),
          onBack = {},
          onOpenSupport = {},
          onShowMessage = {},
          onCompleteOrder = {},
          onCancelOrder = {}
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("go_pay_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("buy_registered_upi_bottom").assertIsDisplayed()
  }

  @Test
  fun `buy screen renders cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        BuyScreen(
          user = sampleUser,
          orders = listOf(sampleOrder),
          isLiveFeedEnabled = true,
          onToggleLiveFeed = {},
          onOpenOrderDetails = {},
          onRefreshOrders = {}
        )
      }
    }
    composeTestRule.waitForIdle()
  }

  @Test
  fun `upi screen renders cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        UpiScreen(
          upiAccounts = emptyList(),
          onOpenTutorial = {},
          onOpenLinkNewUpi = {},
          onToggleUpiActive = {},
          onActivateAllUpi = {},
          onDeleteUpi = {}
        )
      }
    }
    composeTestRule.waitForIdle()
  }

  @Test
  fun `team screen renders cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        TeamScreen(
          user = sampleUser,
          onShowMessage = {}
        )
      }
    }
    composeTestRule.waitForIdle()
  }

  @Test
  fun `mine screen renders cleanly`() {
    composeTestRule.setContent {
      MaxPayTheme {
        MineScreen(
          user = sampleUser,
          onGoTransactionHistory = {},
          onGoSellHistory = {},
          onGoBuyHistory = {},
          onGoTransferHistory = {},
          onGoEventCenter = {},
          onGoTutorial = {},
          onGoOfficialService = {},
          onUpdateOrderSize = { _, _, _ -> },
          onTransferItoken = { _, _, _, _ -> },
          onLogout = {}
        )
      }
    }
    composeTestRule.waitForIdle()
  }
}
