package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.audio.SoundEffectType
import com.example.sensor.TiltSensorManager
import com.example.stats.LockStatsManager
import com.example.viewmodel.TiltTimerViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("TiltTimer", appName)
  }

  @Test
  fun `horizontal flat produces zero tilt angle`() {
    val angle = TiltSensorManager.calculateTiltAngle(0f, 0f, 9.8f)
    assertEquals(0f, angle, 0.01f)
  }

  @Test
  fun `upright produces 90 degree tilt angle`() {
    val angle = TiltSensorManager.calculateTiltAngle(0f, 9.8f, 0f)
    assertEquals(90f, angle, 0.01f)
  }

  @Test
  fun `angle greater than 8 degrees detected`() {
    val rad = Math.toRadians(9.0)
    val y = (9.8 * Math.sin(rad)).toFloat()
    val z = (9.8 * Math.cos(rad)).toFloat()
    val angle = TiltSensorManager.calculateTiltAngle(0f, y, z)
    assertTrue("Angle $angle should be greater than 8.0", angle > 8.0f)
    assertEquals(8.0f, TiltTimerViewModel.TILT_THRESHOLD_DEGREES, 0.001f)
  }

  @Test
  fun `sound effect types are valid and system alarm is default`() {
    assertEquals(SoundEffectType.BEEP, SoundEffectType.fromId("beep"))
    assertEquals(SoundEffectType.CHIME, SoundEffectType.fromId("chime"))
    assertEquals(SoundEffectType.BELL, SoundEffectType.fromId("bell"))
    assertEquals(SoundEffectType.SYSTEM_ALARM, SoundEffectType.fromId("alarm"))
    assertEquals(SoundEffectType.SYSTEM_ALARM, SoundEffectType.fromId("unknown_fallback"))
    assertNotNull(SoundEffectType.BEEP.rawResId)
    assertNotNull(SoundEffectType.CHIME.rawResId)
    assertNotNull(SoundEffectType.BELL.rawResId)
    assertTrue("sound_checkmark should exist in R.raw", R.raw.sound_checkmark != 0)
  }

  @Test
  fun `slider supports up to 300 minutes with 5 minute stepping`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = TiltTimerViewModel(app)

    vm.setSelectedMinutes(298)
    assertEquals(300, vm.selectedMinutes.value)
    assertEquals(300L * 60L, vm.totalSessionSeconds.value)

    vm.setSelectedMinutes(7)
    assertEquals(5, vm.selectedMinutes.value)

    vm.setSelectedMinutes(73)
    assertEquals(75, vm.selectedMinutes.value)
  }

  @Test
  fun `current time formatted as 24-hour h and m with weekday`() {
    val cal = java.util.Calendar.getInstance().apply {
      set(java.util.Calendar.YEAR, 2026)
      set(java.util.Calendar.MONTH, java.util.Calendar.OCTOBER)
      set(java.util.Calendar.DAY_OF_MONTH, 26) // Monday
      set(java.util.Calendar.HOUR_OF_DAY, 16)
      set(java.util.Calendar.MINUTE, 5)
    }
    val formatted = formatCurrentTimeWithDay(cal.timeInMillis)
    assertEquals("16:05 (星期一)", formatted)

    val calMorning = java.util.Calendar.getInstance().apply {
      set(java.util.Calendar.YEAR, 2026)
      set(java.util.Calendar.MONTH, java.util.Calendar.OCTOBER)
      set(java.util.Calendar.DAY_OF_MONTH, 25) // Sunday
      set(java.util.Calendar.HOUR_OF_DAY, 9)
      set(java.util.Calendar.MINUTE, 30)
    }
    val formattedMorning = formatCurrentTimeWithDay(calMorning.timeInMillis)
    assertEquals("9:30 (星期日)", formattedMorning)
  }

  @Test
  fun `mute mode toggle and default sound check`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = TiltTimerViewModel(app)

    assertEquals(SoundEffectType.SYSTEM_ALARM, vm.selectedSound.value)
    assertTrue("Default is muted", vm.isMuted.value)

    vm.toggleMute()
    assertFalse("Unmuted after click", vm.isMuted.value)

    vm.toggleMute()
    assertTrue("Muted again after second click", vm.isMuted.value)
  }

  @Test
  fun `lock stats manager records and computes weekly bar chart stats for 4 weeks`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val statsManager = LockStatsManager(context)

    val now = System.currentTimeMillis()
    statsManager.recordLockSession(1800L, now) // 30 min today

    val thisWeek = statsManager.getWeekStats(weekOffset = 0, nowMillis = now)
    assertEquals("本週", thisWeek.title)
    assertEquals(7, thisWeek.days.size)
    assertEquals("週一", thisWeek.days[0].dayLabel)
    assertEquals("週日", thisWeek.days[6].dayLabel)
    assertTrue("Total minutes this week should be at least 30", thisWeek.totalMinutes >= 30)

    val lastWeek = statsManager.getWeekStats(weekOffset = 1, nowMillis = now)
    assertEquals("上週", lastWeek.title)
    assertEquals(7, lastWeek.days.size)

    val twoWeeksAgo = statsManager.getWeekStats(weekOffset = 2, nowMillis = now)
    assertEquals("2週前", twoWeeksAgo.title)

    val threeWeeksAgo = statsManager.getWeekStats(weekOffset = 3, nowMillis = now)
    assertEquals("3週前", threeWeeksAgo.title)

    val formatted = LockStatsManager.formatMinutesToDisplay(30)
    assertEquals("30 分鐘", formatted)

    val formattedHours = LockStatsManager.formatMinutesToDisplay(75)
    assertEquals("1 小時 15 分鐘", formattedHours)
  }

  @Test
  fun `pet wallet calculates tokens according to saturation formula and reward breakdown`() {
    assertEquals(1, com.example.pet.PetWalletManager.calculateEarnedTokens(1))
    assertEquals(5, com.example.pet.PetWalletManager.calculateEarnedTokens(5))
    assertEquals(17, com.example.pet.PetWalletManager.calculateEarnedTokens(15))
    assertEquals(37, com.example.pet.PetWalletManager.calculateEarnedTokens(30))
    assertEquals(83, com.example.pet.PetWalletManager.calculateEarnedTokens(60))
    assertEquals(187, com.example.pet.PetWalletManager.calculateEarnedTokens(120))
    assertEquals(530, com.example.pet.PetWalletManager.calculateEarnedTokens(300))

    // 5 min: exact 5 tokens even when perfect focus (bonus kicks in at >=15m)
    val b5 = com.example.pet.PetWalletManager.calculateRewardBreakdown(5, isPerfectFocus = true)
    assertEquals(5, b5.totalTokens)
    assertEquals(0, b5.perfectBonusTokens)

    // 60 min perfect -> 83 + 12 = 95
    val b60Perfect = com.example.pet.PetWalletManager.calculateRewardBreakdown(60, isPerfectFocus = true)
    assertEquals(83, b60Perfect.baseTokens)
    assertEquals(12, b60Perfect.perfectBonusTokens)
    assertEquals(95, b60Perfect.totalTokens)

    // 60 min disturbed -> no perfect bonus
    val b60Disturbed = com.example.pet.PetWalletManager.calculateRewardBreakdown(60, isPerfectFocus = false)
    assertEquals(0, b60Disturbed.perfectBonusTokens)
    assertEquals(83, b60Disturbed.totalTokens)

    val context = ApplicationProvider.getApplicationContext<Context>()
    val wallet = com.example.pet.PetWalletManager(context)
    val initial = wallet.tokens.value
    wallet.addTokens(50)
    assertEquals(initial + 50, wallet.tokens.value)
    assertTrue(wallet.spendTokens(30))
    assertEquals(initial + 20, wallet.tokens.value)
  }

  @Test
  fun `shop categories do not contain all category and filter items per category`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val shopManager = com.example.pet.PetShopManager(context)
    val categories = com.example.pet.ItemCategory.entries

    assertFalse("Shop categories should not have 全部", categories.any { it.title == "全部" })
    assertEquals(10, categories.size)

    for (cat in categories) {
      val items = shopManager.allItems.filter { it.category == cat }
      assertTrue("Category ${cat.title} should have items", items.isNotEmpty())
      assertTrue(items.all { it.category == cat })
    }
  }

  @Test
  fun `theme color switching updates state flow`() {
    val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    val vm = com.example.viewmodel.TiltTimerViewModel(context)
    assertEquals(com.example.ui.theme.AppThemeColor.SAGE, vm.selectedThemeColor.value)

    vm.setSelectedThemeColor(com.example.ui.theme.AppThemeColor.OCEAN)
    assertEquals(com.example.ui.theme.AppThemeColor.OCEAN, vm.selectedThemeColor.value)

    vm.setSelectedThemeColor(com.example.ui.theme.AppThemeColor.SAKURA)
    assertEquals(com.example.ui.theme.AppThemeColor.SAKURA, vm.selectedThemeColor.value)
  }

  @Test
  fun `app language resolves locales properly and persists in view model`() {
    assertEquals(com.example.ui.settings.AppLanguage.SYSTEM, com.example.ui.settings.AppLanguage.fromCode(null))
    assertEquals(com.example.ui.settings.AppLanguage.ZH_TW, com.example.ui.settings.AppLanguage.fromCode("zh-TW"))
    assertEquals(com.example.ui.settings.AppLanguage.EN, com.example.ui.settings.AppLanguage.fromCode("en"))

    assertTrue(com.example.ui.settings.AppLanguage.isTraditionalChineseLocale(java.util.Locale.forLanguageTag("zh-TW")))
    assertTrue(com.example.ui.settings.AppLanguage.isTraditionalChineseLocale(java.util.Locale.forLanguageTag("zh-HK")))
    assertTrue(com.example.ui.settings.AppLanguage.isTraditionalChineseLocale(java.util.Locale.forLanguageTag("zh-Hant")))
    assertFalse(com.example.ui.settings.AppLanguage.isTraditionalChineseLocale(java.util.Locale.ENGLISH))
    assertFalse(com.example.ui.settings.AppLanguage.isTraditionalChineseLocale(java.util.Locale.SIMPLIFIED_CHINESE))

    val app = ApplicationProvider.getApplicationContext<Application>()
    app.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE).edit()
      .remove(TiltTimerViewModel.KEY_APP_LANGUAGE)
      .commit()

    val vm = TiltTimerViewModel(app)
    assertEquals(com.example.ui.settings.AppLanguage.SYSTEM, vm.appLanguage.value)

    vm.setAppLanguage(com.example.ui.settings.AppLanguage.EN)
    assertEquals(com.example.ui.settings.AppLanguage.EN, TiltTimerViewModel(app).appLanguage.value)

    vm.setAppLanguage(com.example.ui.settings.AppLanguage.ZH_TW)
    assertEquals(com.example.ui.settings.AppLanguage.ZH_TW, TiltTimerViewModel(app).appLanguage.value)

    val zhCtx = com.example.ui.settings.AppLanguage.ZH_TW.createLocalizedContext(app)
    assertEquals("設定", zhCtx.getString(R.string.settings_title))

    val enCtx = com.example.ui.settings.AppLanguage.EN.createLocalizedContext(app)
    assertEquals("Settings", enCtx.getString(R.string.settings_title))
  }

  @Test
  fun `boot completed receiver aborts pre-reboot focus session without resuming lock`() {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val shadowApp = org.robolectric.Shadows.shadowOf(context)
    shadowApp.clearStartedServices()

    // Simulate an active focus lock session from before reboot
    val tiltPrefs = context.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)
    tiltPrefs.edit()
      .putBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, true)
      .putLong(TiltTimerViewModel.KEY_SESSION_END_TIME, System.currentTimeMillis() + 120_000L)
      .commit()

    val receiver = com.example.service.BootCompletedReceiver()
    receiver.onReceive(context, android.content.Intent(android.content.Intent.ACTION_BOOT_COMPLETED))

    val startedServices = mutableListOf<String>()
    while (true) {
      val next = shadowApp.nextStartedService ?: break
      next.component?.className?.let { startedServices.add(it) }
    }

    assertFalse(
      "TiltLockService must NOT be resumed after BOOT_COMPLETED",
      startedServices.contains(com.example.service.TiltLockService::class.java.name)
    )
    assertFalse(
      "Pre-reboot active session flag should be cleared immediately on BOOT_COMPLETED",
      tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, false)
    )
  }

  @Test
  fun `view model aborts reboot-interrupted session and awards zero tokens even past end time`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val walletBefore = com.example.pet.PetWalletManager(app).tokens.value

    // Simulate boot count increment across reboot
    android.provider.Settings.Global.putInt(
      app.contentResolver,
      android.provider.Settings.Global.BOOT_COUNT,
      5
    )

    val tiltPrefs = app.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)
    // Case 1: reboot happened while endTime was still in the future
    tiltPrefs.edit()
      .putBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, true)
      .putInt(TiltTimerViewModel.KEY_SESSION_BOOT_COUNT, 4)
      .putLong(TiltTimerViewModel.KEY_SESSION_START_TIME, System.currentTimeMillis() - 60_000L)
      .putLong(TiltTimerViewModel.KEY_SESSION_END_TIME, System.currentTimeMillis() + 600_000L)
      .putLong(TiltTimerViewModel.KEY_SESSION_TOTAL_SECONDS, 1800L)
      .commit()

    val vm1 = TiltTimerViewModel(app)
    assertFalse("Session must not resume after reboot", vm1.isRunning.value)
    assertFalse(tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, false))
    assertEquals(walletBefore, vm1.tokens.value)
    assertEquals(null, vm1.lastEarnedTokens.value)

    // Case 2: reboot happened and phone stayed off past endTime -> still must NOT award coins!
    tiltPrefs.edit()
      .putBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, true)
      .putInt(TiltTimerViewModel.KEY_SESSION_BOOT_COUNT, 4)
      .putLong(TiltTimerViewModel.KEY_SESSION_START_TIME, System.currentTimeMillis() - 3_600_000L)
      .putLong(TiltTimerViewModel.KEY_SESSION_END_TIME, System.currentTimeMillis() - 1_800_000L)
      .putLong(TiltTimerViewModel.KEY_SESSION_TOTAL_SECONDS, 1800L)
      .commit()

    val vm2 = TiltTimerViewModel(app)
    assertFalse(vm2.isRunning.value)
    assertFalse(tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, false))
    assertEquals(walletBefore, vm2.tokens.value)
    assertEquals(null, vm2.lastEarnedTokens.value)
  }

  @Test
  fun `alarm volume defaults to 60 percent, clamps bounds, persists, and leaves system alarm stream untouched`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    app.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE).edit()
      .remove(TiltTimerViewModel.KEY_ALARM_VOLUME_PERCENT)
      .commit()

    val audioManager = app.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
    val maxStream = audioManager.getStreamMaxVolume(android.media.AudioManager.STREAM_ALARM).coerceAtLeast(1)
    audioManager.setStreamVolume(android.media.AudioManager.STREAM_ALARM, maxStream, 0)
    val systemAlarmBefore = audioManager.getStreamVolume(android.media.AudioManager.STREAM_ALARM)

    val vm = TiltTimerViewModel(app)
    assertEquals(60, vm.alarmVolumePercent.value)

    vm.setAlarmVolumePercent(85)
    assertEquals(85, vm.alarmVolumePercent.value)

    vm.setAlarmVolumePercent(0)
    assertEquals(5, vm.alarmVolumePercent.value)

    vm.setAlarmVolumePercent(140)
    assertEquals(100, vm.alarmVolumePercent.value)

    vm.setAlarmVolumePercent(35)
    val reloaded = TiltTimerViewModel(app)
    assertEquals(35, reloaded.alarmVolumePercent.value)

    assertEquals(
      systemAlarmBefore,
      audioManager.getStreamVolume(android.media.AudioManager.STREAM_ALARM)
    )

    val v5 = com.example.audio.TiltSoundPlayer.computeMediaPlayerVolume(5)
    val v35 = com.example.audio.TiltSoundPlayer.computeMediaPlayerVolume(35)
    val v60 = com.example.audio.TiltSoundPlayer.computeMediaPlayerVolume(60)
    val v100 = com.example.audio.TiltSoundPlayer.computeMediaPlayerVolume(100)
    assertTrue(v5 < v35 && v35 < v60 && v60 < v100)
    assertEquals(1.0f, v100, 0.001f)
    assertEquals(SoundEffectType.CUSTOM, SoundEffectType.fromId("custom"))
  }

  @Test
  fun `random theme mode picks a different color on selection and every app open`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    app.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE).edit()
      .remove(TiltTimerViewModel.KEY_SELECTED_THEME_COLOR)
      .remove(TiltTimerViewModel.KEY_THEME_IS_RANDOM)
      .commit()

    val vm1 = TiltTimerViewModel(app)
    assertFalse(vm1.isRandomTheme.value)
    val initialColor = vm1.selectedThemeColor.value

    vm1.selectRandomTheme()
    assertTrue(vm1.isRandomTheme.value)
    val colorAfterSelect = vm1.selectedThemeColor.value
    assertTrue("Selecting random should pick a different color", colorAfterSelect != initialColor)

    // Warm return to app picks another different color
    vm1.randomizeThemeOnAppReturnIfEnabled()
    val colorAfterReturn = vm1.selectedThemeColor.value
    assertTrue("Returning to app should pick a different color", colorAfterReturn != colorAfterSelect)

    // Cold reopen (new ViewModel) also picks a different color than the last open
    val vm2 = TiltTimerViewModel(app)
    assertTrue(vm2.isRandomTheme.value)
    val colorOnNextLaunch = vm2.selectedThemeColor.value
    assertTrue("Next app launch should pick a different color", colorOnNextLaunch != colorAfterReturn)

    // Selecting a fixed color disables random mode
    vm2.setSelectedThemeColor(com.example.ui.theme.AppThemeColor.OCEAN)
    assertFalse(vm2.isRandomTheme.value)
    assertEquals(com.example.ui.theme.AppThemeColor.OCEAN, vm2.selectedThemeColor.value)

    // Gradient themes are registered, marked as gradient, and persist across reload
    assertTrue(com.example.ui.theme.AppThemeColor.gradientThemes.isNotEmpty())
    assertTrue(com.example.ui.theme.AppThemeColor.gradientThemes.all { it.isGradient })
    assertTrue(com.example.ui.theme.AppThemeColor.solidThemes.none { it.isGradient })

    vm2.setSelectedThemeColor(com.example.ui.theme.AppThemeColor.AURORA_GRADIENT)
    val vm3 = TiltTimerViewModel(app)
    assertFalse(vm3.isRandomTheme.value)
    assertEquals(com.example.ui.theme.AppThemeColor.AURORA_GRADIENT, vm3.selectedThemeColor.value)
    assertTrue(vm3.selectedThemeColor.value.isGradient)
  }

  @Test
  fun `in-session mute toggle never overrides defaultMuted and restores default state on next session`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val tiltPrefs = app.getSharedPreferences("tilt_settings", Context.MODE_PRIVATE)
    tiltPrefs.edit().clear().commit()

    // Case 1: defaultMuted = true -> unmute during Session 1 -> finish -> Session 2 starts muted
    val vm = TiltTimerViewModel(app)
    vm.setDefaultMuted(true)
    assertTrue(vm.defaultMuted.value)
    assertTrue(vm.isMuted.value)

    vm.startSession()
    assertTrue(vm.isRunning.value)
    assertTrue(vm.isMuted.value)
    assertTrue(tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_MUTED, false))

    // User turns mute OFF during Session 1
    vm.toggleMute()
    assertFalse(vm.isMuted.value)
    assertTrue("defaultMuted setting must remain true", vm.defaultMuted.value)
    assertFalse(tiltPrefs.getBoolean(TiltTimerViewModel.KEY_SESSION_MUTED, true))

    // End Session 1: isMuted must reset to defaultMuted and KEY_SESSION_MUTED must be cleared
    vm.stopSession(finishedNormally = true)
    assertFalse(vm.isRunning.value)
    assertTrue(vm.defaultMuted.value)
    assertTrue("isMuted should restore to defaultMuted after session ends", vm.isMuted.value)
    assertFalse(
      "KEY_SESSION_MUTED should be removed when session ends",
      tiltPrefs.contains(TiltTimerViewModel.KEY_SESSION_MUTED)
    )

    // Even if toggleMute() is invoked while idle, KEY_SESSION_MUTED stays clear and next session resets to defaultMuted
    vm.toggleMute()
    assertFalse(
      "KEY_SESSION_MUTED must not be persisted when idle",
      tiltPrefs.contains(TiltTimerViewModel.KEY_SESSION_MUTED)
    )

    // Start Session 2 manually: must start muted again
    vm.startSession()
    assertTrue(vm.isRunning.value)
    assertTrue("Next manual session must honor defaultMuted=true", vm.isMuted.value)
    vm.stopSession(finishedNormally = false)

    // Case 2: Expired session restored with stale KEY_SESSION_MUTED=false -> clears and restores defaultMuted=true
    tiltPrefs.edit()
      .putBoolean(TiltTimerViewModel.KEY_SESSION_ACTIVE, true)
      .putLong(TiltTimerViewModel.KEY_SESSION_START_TIME, System.currentTimeMillis() - 120_000L)
      .putLong(TiltTimerViewModel.KEY_SESSION_END_TIME, System.currentTimeMillis() - 10_000L)
      .putLong(TiltTimerViewModel.KEY_SESSION_TOTAL_SECONDS, 60L)
      .putBoolean(TiltTimerViewModel.KEY_SESSION_MUTED, false)
      .commit()

    val vmAfterClose = TiltTimerViewModel(app)
    assertFalse(vmAfterClose.isRunning.value)
    assertTrue(vmAfterClose.defaultMuted.value)
    assertTrue(vmAfterClose.isMuted.value)
    assertFalse(tiltPrefs.contains(TiltTimerViewModel.KEY_SESSION_MUTED))

    // Case 3: Inverse (defaultMuted = false) -> mute during Session 1 -> Session 2 starts unmuted
    vmAfterClose.setDefaultMuted(false)
    assertFalse(vmAfterClose.defaultMuted.value)
    assertFalse(vmAfterClose.isMuted.value)

    vmAfterClose.startSession()
    assertFalse(vmAfterClose.isMuted.value)
    vmAfterClose.toggleMute()
    assertTrue(vmAfterClose.isMuted.value)
    assertFalse("defaultMuted setting must remain false", vmAfterClose.defaultMuted.value)

    vmAfterClose.stopSession(finishedNormally = true)
    assertFalse("isMuted should restore to defaultMuted=false after session ends", vmAfterClose.isMuted.value)

    vmAfterClose.startSession()
    assertFalse("Next session must honor defaultMuted=false", vmAfterClose.isMuted.value)
    vmAfterClose.stopSession(finishedNormally = false)
  }

  @Test
  fun `widget border shop items support default fur fallback, purchase, equip toggle, and gradient resolution`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.getSharedPreferences("pet_shop_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    context.getSharedPreferences("pet_wallet_prefs", Context.MODE_PRIVATE).edit().clear().commit()

    val shopManager = com.example.pet.PetShopManager(context)
    val wallet = com.example.pet.PetWalletManager(context)
    wallet.addTokens(15000)

    // Default border is owned and follows fur color
    assertTrue(shopManager.isOwned("wborder_default"))
    assertEquals("wborder_default", shopManager.equippedWidgetBorder.value)
    val defaultColors = com.example.pet.PetShopManager.resolveWidgetBorderArgbColors("wborder_default", "default")
    assertEquals(1, defaultColors.size)
    assertEquals(0xFFFF7700.toInt(), defaultColors[0])

    val snowColors = com.example.pet.PetShopManager.resolveWidgetBorderArgbColors("wborder_default", "fur_snow")
    assertEquals(0xFFE2E8F0.toInt(), snowColors[0])

    // Purchasing a paid solid border deducts tokens and equips it
    val sakuraItem = shopManager.allItems.first { it.id == "wborder_sakura" }
    val tokensBefore = wallet.tokens.value
    assertTrue(shopManager.buyItem(sakuraItem, wallet))
    assertEquals(tokensBefore - sakuraItem.price, wallet.tokens.value)
    assertTrue(shopManager.isOwned("wborder_sakura"))
    assertEquals("wborder_sakura", shopManager.equippedWidgetBorder.value)

    // Persisted across fresh instance
    val reloaded = com.example.pet.PetShopManager(context)
    assertTrue(reloaded.isOwned("wborder_sakura"))
    assertEquals("wborder_sakura", reloaded.equippedWidgetBorder.value)

    // Clicking equipped border toggles back to default follow-fur border
    reloaded.equipItem(sakuraItem)
    assertEquals("wborder_default", reloaded.equippedWidgetBorder.value)

    // Gradient border resolves multi-stop colors cleanly
    val auroraItem = reloaded.allItems.first { it.id == "wborder_aurora" }
    assertTrue(reloaded.buyItem(auroraItem, wallet))
    assertEquals("wborder_aurora", reloaded.equippedWidgetBorder.value)
    val auroraColors = com.example.pet.PetShopManager.resolveWidgetBorderArgbColors("wborder_aurora", "default")
    assertEquals(3, auroraColors.size)

    // Custom border thickness defaults to 3, clamps bounds 0..10, and persists across reload
    assertEquals(com.example.pet.PetShopManager.DEFAULT_WIDGET_BORDER_THICKNESS, reloaded.widgetBorderThickness.value)
    assertEquals(0.018f, com.example.pet.PetShopManager.computeWidgetBorderRatio(3), 0.0001f)
    assertEquals(0f, com.example.pet.PetShopManager.computeWidgetBorderRatio(0), 0.0001f)
    assertEquals(0.060f, com.example.pet.PetShopManager.computeWidgetBorderRatio(10), 0.0001f)

    reloaded.setWidgetBorderThickness(-5, sync = false)
    assertEquals(0, reloaded.widgetBorderThickness.value)

    reloaded.setWidgetBorderThickness(25, sync = false)
    assertEquals(10, reloaded.widgetBorderThickness.value)

    reloaded.setWidgetBorderThickness(7, sync = false)
    val reloadedAfterThickness = com.example.pet.PetShopManager(context)
    assertEquals(7, reloadedAfterThickness.widgetBorderThickness.value)

    // Snapshot helper generates valid widget PNGs for both 0 (borderless) and 10 (thick border)
    val whiteBorder = reloadedAfterThickness.allItems.first { it.id == "wborder_white" }
    reloadedAfterThickness.buyItem(whiteBorder, wallet)
    reloadedAfterThickness.setWidgetBorderThickness(0, sync = false)
    com.example.widget.FoxSnapshotHelper.updateSnapshot(context, reloadedAfterThickness)
    val bgFileZero = java.io.File(context.filesDir, "fox_bg_0.png")
    assertTrue(bgFileZero.exists() && bgFileZero.length() > 0L)

    reloadedAfterThickness.setWidgetBorderThickness(10, sync = false)
    com.example.widget.FoxSnapshotHelper.updateSnapshot(context, reloadedAfterThickness)
    val bgFileThick = java.io.File(context.filesDir, "fox_bg_0.png")
    assertTrue(bgFileThick.exists() && bgFileThick.length() > 0L)
  }

  @Test
  fun `interactive fox tap and walk states use basic idle pose instead of equipped special pose`() {
    val specialPose = "pose_dive_snow"
    assertEquals(
      null,
      com.example.ui.pet.resolveInteractiveFoxPose(com.example.ui.pet.FoxState.IDLE, specialPose)
    )
    assertEquals(
      null,
      com.example.ui.pet.resolveInteractiveFoxPose(com.example.ui.pet.FoxState.WALKING, specialPose)
    )
    assertEquals(
      specialPose,
      com.example.ui.pet.resolveInteractiveFoxPose(com.example.ui.pet.FoxState.TRANSITION, specialPose)
    )
    assertEquals(
      specialPose,
      com.example.ui.pet.resolveInteractiveFoxPose(com.example.ui.pet.FoxState.SLEEPING, specialPose)
    )

    // Facing direction when tapped (IDLE) must match WALKING facing direction (both right and left)
    assertEquals(
      com.example.ui.pet.resolveFoxScaleX(com.example.ui.pet.FoxState.WALKING, isFacingRight = true),
      com.example.ui.pet.resolveFoxScaleX(com.example.ui.pet.FoxState.IDLE, isFacingRight = true),
      0.001f
    )
    assertEquals(
      com.example.ui.pet.resolveFoxScaleX(com.example.ui.pet.FoxState.WALKING, isFacingRight = false),
      com.example.ui.pet.resolveFoxScaleX(com.example.ui.pet.FoxState.IDLE, isFacingRight = false),
      0.001f
    )
    assertEquals(
      -1f,
      com.example.ui.pet.resolveFoxScaleX(com.example.ui.pet.FoxState.IDLE, isFacingRight = true),
      0.001f
    )
    assertEquals(
      1f,
      com.example.ui.pet.resolveFoxScaleX(com.example.ui.pet.FoxState.IDLE, isFacingRight = false),
      0.001f
    )
  }

  @Test
  fun `snow splash burst creates left and right outward particles with crisp fade lifecycle`() {
    val startMs = 10_000L
    val burst = com.example.ui.pet.createSnowSplashBurst(startMs)
    assertEquals(8, burst.size)

    val leftCount = burst.count { it.vx < 0f }
    val rightCount = burst.count { it.vx > 0f }
    assertEquals(4, leftCount)
    assertEquals(4, rightCount)
    assertTrue("All snow particles should pop upward initially", burst.all { it.vy < 0f })

    assertEquals(1f, com.example.ui.pet.computeSnowSplashAlpha(0L), 0.001f)
    assertEquals(1f, com.example.ui.pet.computeSnowSplashAlpha(200L), 0.001f)
    val fadingAlpha = com.example.ui.pet.computeSnowSplashAlpha(450L)
    assertTrue("Alpha should smoothly fade near end: $fadingAlpha", fadingAlpha in 0.01f..0.99f)
    assertEquals(
      0f,
      com.example.ui.pet.computeSnowSplashAlpha(com.example.ui.pet.SNOW_SPLASH_DURATION_MS),
      0.001f
    )
  }

  @Test
  fun `all pixel fox pose sprites are strictly 16x16 with valid renderer palette characters`() {
    val sprites = com.example.ui.pet.allFoxSpriteGridsForValidation()
    val validChars = com.example.ui.pet.VALID_FOX_SPRITE_CHARS.toSet()
    assertTrue("Expected at least 35 sprite grids", sprites.size >= 35)

    for ((name, grid) in sprites) {
      assertEquals("Sprite '$name' must have exactly 16 rows", 16, grid.size)
      for ((rowIdx, row) in grid.withIndex()) {
        assertEquals(
          "Sprite '$name' row $rowIdx ('$row') must be exactly 16 characters",
          16,
          row.length
        )
        for ((colIdx, ch) in row.withIndex()) {
          assertTrue(
            "Sprite '$name' contains unmapped char '$ch' at ($colIdx, $rowIdx)",
            ch in validChars
          )
        }
      }
    }
  }
}
