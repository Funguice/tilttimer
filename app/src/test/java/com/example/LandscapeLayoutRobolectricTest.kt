package com.example

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SoundEffectType
import com.example.ui.pet.BottomWalkingFox
import com.example.ui.pet.PetShopDialog
import com.example.ui.settings.AppLanguage
import com.example.ui.settings.AppSettingsDialog
import com.example.ui.stats.LockStatsDialog
import com.example.ui.stats.computeChartScaleMinutes
import com.example.ui.stats.formatAxisMinutesLabel
import com.example.ui.theme.AppThemeColor
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.timer.RunningScreenContent
import com.example.ui.timer.StartScreenContent
import com.example.viewmodel.TiltTimerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LandscapeLayoutRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `landscape start screen places start button beside slider without clipping`() {
    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
          StartScreenContent(
            selectedMinutes = 30,
            onMinutesChange = {},
            isLandscapeCompact = true,
            onStart = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("duration_display").assertIsDisplayed()
    composeTestRule.onNodeWithTag("duration_slider").assertIsDisplayed()
    composeTestRule.onNodeWithTag("start_button").assertIsDisplayed()

    val startBounds = composeTestRule.onNodeWithTag("start_button").getUnclippedBoundsInRoot()
    val sliderBounds = composeTestRule.onNodeWithTag("duration_slider").getUnclippedBoundsInRoot()
    assertTrue("Start button should sit beside slider in landscape", startBounds.left > sliderBounds.left)
    assertTrue("Start screen must fit inside 360dp height", startBounds.bottom <= 360.dp)
  }

  @Test
  fun `landscape running screen places mute button beside timer ring without clipping`() {
    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.AURORA_GRADIENT) {
        Box(modifier = Modifier.size(800.dp, 240.dp)) {
          RunningScreenContent(
            remainingSeconds = 1200L,
            totalSessionSeconds = 1800L,
            isTilted = false,
            isMuted = true,
            isStartupGrace = false,
            isPerfectFocus = true,
            isLandscapeCompact = true,
            onToggleMute = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("visual_timer_container").assertIsDisplayed()
    composeTestRule.onNodeWithTag("timer_display").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mute_toggle_button").assertIsDisplayed()

    val ringBounds = composeTestRule.onNodeWithTag("visual_timer_container").getUnclippedBoundsInRoot()
    val muteBounds = composeTestRule.onNodeWithTag("mute_toggle_button").getUnclippedBoundsInRoot()
    assertTrue("Mute button should sit beside timer ring in landscape", muteBounds.left >= ringBounds.right)
    assertTrue("Timer ring must fit within compact landscape height", ringBounds.bottom <= 240.dp)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w800dp-h360dp-land")
  fun `landscape settings dialog keeps confirm button visible within 360dp height`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = TiltTimerViewModel(app)

    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
          AppSettingsDialog(
            currentSound = SoundEffectType.SYSTEM_ALARM,
            onSoundSelected = {},
            onPreviewSound = {},
            alarmVolumePercent = 60,
            onAlarmVolumeChange = {},
            customAudioName = null,
            customAudioError = null,
            onCustomAudioSelected = {},
            currentTheme = AppThemeColor.SAGE,
            isRandomTheme = false,
            onThemeSelected = {},
            onRandomThemeSelected = {},
            defaultMuted = true,
            onDefaultMutedChange = {},
            currentLanguage = AppLanguage.EN,
            onLanguageSelected = {},
            onDismiss = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_confirm_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("language_option_system").assertIsDisplayed()
    composeTestRule.onNodeWithTag("language_option_zh_tw").assertIsDisplayed()
    composeTestRule.onNodeWithTag("language_option_en").assertIsDisplayed()
    assertTrue(
      composeTestRule.onNodeWithTag("settings_confirm_button").getUnclippedBoundsInRoot().bottom <= 360.dp
    )
  }

  @Test
  fun `opening sound tab under localized context does not crash activity result launcher`() {
    var selectedSound = SoundEffectType.SYSTEM_ALARM
    composeTestRule.setContent {
      val baseContext = androidx.compose.ui.platform.LocalContext.current
      val localizedContext = androidx.compose.runtime.remember(baseContext) {
        AppLanguage.ZH_TW.createLocalizedContext(baseContext)
      }
      androidx.compose.runtime.CompositionLocalProvider(
        androidx.compose.ui.platform.LocalContext provides localizedContext,
        androidx.compose.ui.platform.LocalConfiguration provides localizedContext.resources.configuration
      ) {
        MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
          AppSettingsDialog(
            currentSound = selectedSound,
            onSoundSelected = { selectedSound = it },
            onPreviewSound = {},
            alarmVolumePercent = 60,
            onAlarmVolumeChange = {},
            customAudioName = null,
            customAudioError = null,
            onCustomAudioSelected = {},
            currentTheme = AppThemeColor.SAGE,
            isRandomTheme = false,
            onThemeSelected = {},
            onRandomThemeSelected = {},
            defaultMuted = true,
            onDefaultMutedChange = {},
            currentLanguage = AppLanguage.ZH_TW,
            onLanguageSelected = {},
            onDismiss = {}
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("settings_confirm_button").assertIsDisplayed()
    // Click the Sound tab ("提醒音效" in Traditional Chinese)
    composeTestRule.onNode(
      androidx.compose.ui.test.hasText("提醒音效"),
      useUnmergedTree = true
    ).performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("alarm_volume_slider").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pick_custom_audio_button").assertExists()
  }

  @Test
  fun `landscape stats dialog keeps confirm button visible within 360dp height`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = TiltTimerViewModel(app)

    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
          LockStatsDialog(statsManager = vm.statsManager, onDismiss = {})
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("stats_confirm_button").assertIsDisplayed()
    assertTrue(
      composeTestRule.onNodeWithTag("stats_confirm_button").getUnclippedBoundsInRoot().bottom <= 360.dp
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w800dp-h360dp-land")
  fun `landscape pet shop dialog fits split fitting room within 360dp height`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = TiltTimerViewModel(app)

    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
          PetShopDialog(shopManager = vm.shopManager, walletManager = vm.walletManager, onDismiss = {})
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("shop_close_button").assertIsDisplayed()
    assertTrue(
      composeTestRule.onNodeWithTag("shop_close_button").getUnclippedBoundsInRoot().bottom <= 360.dp
    )
    composeTestRule.onNodeWithTag("shop_category_row", useUnmergedTree = true)
      .performScrollToIndex(com.example.pet.ItemCategory.WIDGET_BORDER.ordinal)
    composeTestRule.onNodeWithTag("shop_category_WIDGET_BORDER", useUnmergedTree = true)
      .assertIsDisplayed()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("widget_border_thickness_slider", useUnmergedTree = true)
      .assertIsDisplayed()
      .performSemanticsAction(SemanticsActions.SetProgress) { it(8f) }
    composeTestRule.waitForIdle()
    assertEquals(8, vm.shopManager.widgetBorderThickness.value)
    composeTestRule.onNodeWithTag("widget_border_thickness_value", useUnmergedTree = true)
      .assertTextEquals("8")
    composeTestRule.onNodeWithTag("widget_border_thickness_slider", useUnmergedTree = true)
      .performSemanticsAction(SemanticsActions.SetProgress) { it(0f) }
    composeTestRule.waitForIdle()
    assertEquals(0, vm.shopManager.widgetBorderThickness.value)
    composeTestRule.onNodeWithTag("widget_border_thickness_value", useUnmergedTree = true)
      .assertTextEquals("None")
    composeTestRule.onNodeWithTag("item_preview_wborder_default", useUnmergedTree = true)
      .assertIsDisplayed()
  }

  @Test
  fun `landscape bottom walking fox keeps generous 86dp bar height without clipping`() {
    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
        Box(modifier = Modifier.size(800.dp, 360.dp)) {
          BottomWalkingFox(barHeight = 86.dp)
        }
      }
    }
    composeTestRule.waitForIdle()
    val foxBounds = composeTestRule.onNodeWithTag("tamagotchi_fox_container").getUnclippedBoundsInRoot()
    assertTrue("Landscape fox bar should keep 86dp height", (foxBounds.bottom - foxBounds.top) >= 84.dp)
  }

  @Test
  fun `bottom walking fox handles pose_dive_snow render and tap transition without clipping or crashing`() {
    composeTestRule.setContent {
      MyApplicationTheme(selectedTheme = AppThemeColor.SAGE) {
        Box(modifier = Modifier.size(400.dp, 120.dp)) {
          BottomWalkingFox(
            equippedPose = "pose_dive_snow",
            barHeight = 96.dp
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tamagotchi_fox_container")
      .assertIsDisplayed()
      .performClick()
    composeTestRule.mainClock.advanceTimeBy(180)
    composeTestRule.waitForIdle()
    composeTestRule.mainClock.advanceTimeBy(400)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tamagotchi_fox_container").assertIsDisplayed()
  }

  @Test
  fun `stats chart adaptive scale matches session range cleanly`() {
    assertEquals(60, computeChartScaleMinutes(0))
    assertEquals(60, computeChartScaleMinutes(45))
    assertEquals(120, computeChartScaleMinutes(95))
    assertEquals(240, computeChartScaleMinutes(210))
    assertEquals(360, computeChartScaleMinutes(300))
    assertEquals(600, computeChartScaleMinutes(500))
    assertEquals(960, computeChartScaleMinutes(720))
    assertEquals(1440, computeChartScaleMinutes(1100))

    assertEquals("0", formatAxisMinutesLabel(0))
    assertEquals("30分", formatAxisMinutesLabel(30))
    assertEquals("1小時", formatAxisMinutesLabel(60))
    assertEquals("2小時", formatAxisMinutesLabel(120))
  }
}
