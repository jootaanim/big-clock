package com.jootaanim.bigclock

import android.content.ClipboardManager
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Looper
import android.view.View
import android.view.WindowManager
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.SwitchCompat
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import org.robolectric.shadows.ShadowToast
import java.time.Duration
import java.time.LocalDateTime
import java.util.Locale

/**
 * 시계 탭의 12/24시간·날짜/요일·테마·풀스크린·배너 비겹침·화면 설정·문의/정보·음성 안내·터치 크기 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class MainActivityTest {

    private val fixedNow = LocalDateTime.of(2026, 12, 29, 14, 10, 35) // 화요일 오후 2:10:35

    @Before
    fun setUp() {
        AppClock.overrideNow = fixedNow
        clearPrefs()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun decor(act: MainActivity): View = act.window.decorView

    private fun text(act: MainActivity, tag: String): TextView =
        findTag(decor(act), tag) as TextView

    // ───────────── 12/24시간 · 날짜/요일 · 초 ─────────────

    @Test
    fun clockTab_showsBigTimeDateWeekdayAmPmSeconds() {
        val act = launchMain()
        assertEquals("2:10", text(act, "clock_time").text.toString())
        assertEquals(":35", text(act, "clock_seconds").text.toString())
        assertEquals(View.VISIBLE, findTag(decor(act), "clock_seconds")!!.visibility)
        assertEquals("오후", text(act, "clock_ampm").text.toString())
        assertEquals(View.VISIBLE, findTag(decor(act), "clock_ampm")!!.visibility)
        val date = text(act, "clock_date").text.toString()
        assertTrue("date=$date", date.contains("2026년 12월 29일"))
        assertTrue("date=$date", date.contains("화요일"))
        assertEquals(View.VISIBLE, findTag(decor(act), "clock_date")!!.visibility)
        // 시계 영역은 초대형 글자로 측정된다
        layoutActivity(act)
        assertTrue("big time text size", text(act, "clock_time").textSize > act.dpf(60f))
    }

    @Test
    fun toggle24Hour_switchesClockFormatAndHidesAmPm() {
        val act = launchMain()
        clickTag(decor(act), "tab_settings")
        val sw = findTag(decor(act), "switch_24h") as SwitchCompat
        assertFalse(sw.isChecked)
        sw.performClick()
        idle()
        assertTrue(act.settings.use24Hour)
        assertTrue(sw.isChecked)

        clickTag(decor(act), "tab_clock")
        assertEquals("14:10", text(act, "clock_time").text.toString())
        assertEquals(View.GONE, findTag(decor(act), "clock_ampm")!!.visibility)

        // 다시 12시간제로
        clickTag(decor(act), "tab_settings")
        (findTag(decor(act), "switch_24h") as SwitchCompat).performClick()
        idle()
        clickTag(decor(act), "tab_clock")
        assertEquals("2:10", text(act, "clock_time").text.toString())
        assertEquals("오후", text(act, "clock_ampm").text.toString())
        assertEquals(View.VISIBLE, findTag(decor(act), "clock_ampm")!!.visibility)
    }

    @Test
    fun toggles_hideSecondsAndDate() {
        val act = launchMain()
        clickTag(decor(act), "tab_settings")
        (findTag(decor(act), "switch_seconds") as SwitchCompat).performClick()
        idle()
        (findTag(decor(act), "switch_date") as SwitchCompat).performClick()
        idle()
        assertFalse(act.settings.showSeconds)
        assertFalse(act.settings.showDate)

        clickTag(decor(act), "tab_clock")
        assertEquals(View.GONE, findTag(decor(act), "clock_seconds")!!.visibility)
        assertEquals(View.GONE, findTag(decor(act), "clock_date")!!.visibility)
        assertEquals("2:10", text(act, "clock_time").text.toString())
        // 저장 확인
        val saved = SettingsStore(appContext()).load()
        assertFalse(saved.showSeconds)
        assertFalse(saved.showDate)
    }

    @Test
    fun clock_updatesEverySecondAndAtMidnight() {
        val act = launchMain()
        assertEquals(":35", text(act, "clock_seconds").text.toString())

        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 14, 10, 36)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertEquals(":36", text(act, "clock_seconds").text.toString())

        // 자정이 지나면 날짜·요일·오전도 새 날짜로 바뀐다
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 30, 0, 0, 5)
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1))
        assertEquals("12:00", text(act, "clock_time").text.toString())
        assertEquals("오전", text(act, "clock_ampm").text.toString())
        assertEquals(":05", text(act, "clock_seconds").text.toString())
        val date = text(act, "clock_date").text.toString()
        assertTrue("date=$date", date.contains("12월 30일"))
        assertTrue("date=$date", date.contains("수요일"))
    }

    // ───────────── 풀스크린 ─────────────

    @Test
    fun clockAreaTap_togglesFullscreen() {
        val act = launchMain()
        layoutActivity(act)
        assertEquals(View.VISIBLE, act.tabBar.visibility)
        assertNotNull(findTag(decor(act), "btn_info_header"))
        assertNotNull(findTag(decor(act), "btn_speak"))

        clickTag(decor(act), "clock_area")
        assertTrue(act.isFullscreen)
        assertEquals(View.GONE, act.tabBar.visibility)
        assertEquals(View.GONE, findTag(decor(act), "clock_header")!!.visibility)
        assertEquals(View.GONE, findTag(decor(act), "clock_controls")!!.visibility)
        assertFalse(findTag(decor(act), "btn_info_header")!!.isShown)
        assertFalse(findTag(decor(act), "btn_speak")!!.isShown)
        assertFalse(findTag(decor(act), "clock_tap_hint")!!.isShown)
        layoutActivity(act)
        assertEquals(1920, act.pageHost.height)

        // 다시 탭하면 복귀
        clickTag(decor(act), "clock_area")
        assertFalse(act.isFullscreen)
        assertEquals(View.VISIBLE, act.tabBar.visibility)
        assertEquals(View.VISIBLE, findTag(decor(act), "clock_header")!!.visibility)
        assertEquals(View.VISIBLE, findTag(decor(act), "clock_controls")!!.visibility)
        layoutActivity(act)
        assertTrue(findTag(decor(act), "btn_info_header")!!.isShown)
        assertTrue(findTag(decor(act), "btn_speak")!!.isShown)
        assertTrue(act.pageHost.height < 1920)
    }

    @Test
    fun fullscreen_backPressExitsFullscreenFirst() {
        val act = launchMain()
        clickTag(decor(act), "clock_area")
        assertTrue(act.isFullscreen)
        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertFalse(act.isFullscreen)
        assertFalse(act.isFinishing)

        act.onBackPressedDispatcher.onBackPressed()
        idle()
        assertTrue(act.isFinishing)
    }

    // ───────────── 테마 5종 ─────────────

    @Test
    fun themeSelection_appliesToClockAndChrome_forAllFiveThemes() {
        val act = launchMain()
        for (theme in AppThemes.ALL) {
            clickTag(decor(act), "tab_settings")
            val chip = findTag(decor(act), "theme_${theme.id}") as TextView
            chip.performClick()
            idle()
            assertEquals(theme.id, act.settings.themeId)
            assertEquals(theme.id, act.palette().id)
            assertEquals(theme.bg, (act.root.background as ColorDrawable).color)
            // 설정 칩은 선택 표시(●)를 붙이고 테마 색으로 칠해진다
            val rebuilt = findTag(decor(act), "theme_${theme.id}") as TextView
            assertTrue(rebuilt.text.toString().startsWith("● "))
            assertEquals(theme.text, rebuilt.currentTextColor)

            clickTag(decor(act), "tab_clock")
            val screen = findTag(decor(act), "clock_screen")!!
            assertEquals(theme.bg, (screen.background as ColorDrawable).color)
            val time = text(act, "clock_time")
            assertEquals(theme.text, time.currentTextColor)
            assertEquals(theme.accent, text(act, "clock_ampm").currentTextColor)
            assertEquals(theme.accent, text(act, "clock_seconds").currentTextColor)
            assertEquals(theme.bg, (act.pageHost.background as ColorDrawable).color)
            // 글자와 배경의 밝기 차이가 커서 고대비(색이 서로 다름)
            assertTrue(theme.text != theme.bg)
        }
        // 마지막 선택(앰버)이 저장되어 새 실행에서도 유지된다
        assertEquals(AppThemes.AMBER, SettingsStore(appContext()).load().themeId)
    }

    @Test
    fun analogStyle_switchesBetweenDigitalAndAnalogClock() {
        val act = launchMain()
        clickTag(decor(act), "tab_settings")
        clickTag(decor(act), "style_analog")
        assertTrue(act.settings.analog)

        clickTag(decor(act), "tab_clock")
        val analog = findTag(decor(act), "analog_clock") as AnalogClockView
        assertEquals(View.VISIBLE, analog.visibility)
        assertNull(findTag(decor(act), "clock_time"))
        assertEquals(14, analog.hour)
        assertEquals(10, analog.minute)
        assertEquals(35, analog.second)
        assertEquals("오후", text(act, "clock_ampm").text.toString())

        // 다시 디지털
        clickTag(decor(act), "tab_settings")
        clickTag(decor(act), "style_digital")
        assertFalse(act.settings.analog)
        clickTag(decor(act), "tab_clock")
        assertNotNull(findTag(decor(act), "clock_time"))
        assertNull(findTag(decor(act), "analog_clock"))
        assertEquals("2:10", text(act, "clock_time").text.toString())
    }

    // ───────────── 탭 전환 ─────────────

    @Test
    fun bottomTabs_switchBetweenClockTimerSettings() {
        val act = launchMain()
        assertNotNull(findTag(decor(act), "clock_screen"))

        clickTag(decor(act), "tab_timer")
        assertEquals(MainActivity.TAB_TIMER, act.tab)
        assertNotNull(findTag(decor(act), "timer_screen"))
        assertNotNull(findTag(decor(act), "timer_time"))

        clickTag(decor(act), "tab_settings")
        assertEquals(MainActivity.TAB_SETTINGS, act.tab)
        assertNotNull(findTag(decor(act), "settings_screen"))
        assertNotNull(findTag(decor(act), "theme_white"))
        assertNotNull(findTag(decor(act), "app_version"))
        assertEquals("v1.0.1", text(act, "app_version").text.toString())

        clickTag(decor(act), "tab_clock")
        assertEquals(MainActivity.TAB_CLOCK, act.tab)
        assertNotNull(findTag(decor(act), "clock_screen"))
    }

    // ───────────── 배너 비겹침 3단 구조 ─────────────

    @Test
    fun bannerSlot_layoutDoesNotOverlapBodyOrTabBar() {
        val act = launchMain()
        layoutActivity(act)
        val root = act.root
        assertEquals(3, root.childCount)
        assertEquals("page_host", root.getChildAt(0).tag)
        assertEquals("banner_slot", root.getChildAt(1).tag)
        assertEquals("tab_bar", root.getChildAt(2).tag)

        // 배너 로드 전(GONE) — 높이 0, 본문이 탭바 직전까지 차지
        assertEquals(View.GONE, act.bannerSlot.visibility)
        assertEquals(0, act.bannerSlot.height)
        assertEquals(act.tabBar.top - act.dp(6f), act.pageHost.bottom)
        assertTrue(act.pageHost.bottom <= act.tabBar.top)
        assertTrue(act.tabBar.bottom <= 1920)
        val pageHeightWithoutBanner = act.pageHost.height

        // 모의 배너(60dp)가 뜨면 그만큼 본문이 줄고, 아무것도 가리지 않는다
        act.showMockBanner(60)
        layoutActivity(act)
        assertEquals(View.VISIBLE, act.bannerSlot.visibility)
        val bannerHeight = act.bannerSlot.height
        assertTrue("bannerHeight=$bannerHeight", bannerHeight >= act.dp(60f))
        assertEquals(act.pageHost.bottom, act.bannerSlot.top)
        assertTrue(act.bannerSlot.bottom <= act.tabBar.top)
        assertEquals(act.bannerSlot.bottom + act.dp(6f), act.tabBar.top)
        assertEquals(pageHeightWithoutBanner - bannerHeight, act.pageHost.height)
        // 배너·탭바가 본문 버튼(음성 버튼)을 가리지 않는다
        val speak = findTag(decor(act), "btn_speak")!!
        assertTrue("speak bottom=${speak.bottom} banner top=${act.bannerSlot.top}", speak.bottom <= act.bannerSlot.top)
        assertTrue(act.pageHost.top <= speak.top)
    }

    @Test
    fun fullscreen_hidesBannerAndTabBarAndExpandsClock() {
        val act = launchMain()
        act.showMockBanner(60)
        layoutActivity(act)
        assertEquals(View.VISIBLE, act.bannerSlot.visibility)
        assertEquals(View.VISIBLE, act.tabBar.visibility)

        clickTag(decor(act), "clock_area")
        layoutActivity(act)
        assertTrue(act.isFullscreen)
        assertEquals(View.GONE, act.bannerSlot.visibility)
        assertFalse(act.bannerSlot.isShown)
        assertEquals(View.GONE, act.tabBar.visibility)
        assertFalse(act.tabBar.isShown)
        assertEquals(1920, act.pageHost.height)

        clickTag(decor(act), "clock_area")
        layoutActivity(act)
        assertFalse(act.isFullscreen)
        assertEquals(View.VISIBLE, act.bannerSlot.visibility)
        assertEquals(View.VISIBLE, act.tabBar.visibility)
    }

    // ───────────── 화면 항상 켜짐 · 야간 밝기 ─────────────

    @Test
    fun keepScreenOnAndBrightness_applyToWindowAndPersist() {
        val act = launchMain()
        assertTrue(act.settings.keepScreenOn)
        assertTrue(act.window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0)
        assertEquals(1.0f, act.window.attributes.screenBrightness, 0.001f)

        clickTag(decor(act), "tab_settings")
        layoutActivity(act)
        val keepSwitch = findTag(decor(act), "switch_keep_on") as SwitchCompat
        assertTrue(keepSwitch.isChecked)
        keepSwitch.performClick()
        idle()
        assertFalse(act.settings.keepScreenOn)
        assertEquals(0, act.window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val slider = findTag(decor(act), "brightness_slider") as SeekBar
        slider.progress = 40 // 10 + 40 = 50%
        idle()
        assertEquals(50, act.settings.brightnessPercent)
        assertEquals(0.5f, act.window.attributes.screenBrightness, 0.001f)
        assertEquals("50%", text(act, "brightness_value").text.toString())

        slider.progress = 0 // 최소 10%
        idle()
        assertEquals(10, act.settings.brightnessPercent)
        assertEquals(0.1f, act.window.attributes.screenBrightness, 0.001f)
        assertEquals("10%", text(act, "brightness_value").text.toString())

        // 저장되어 새 실행에서도 유지된다
        val saved = SettingsStore(appContext()).load()
        assertFalse(saved.keepScreenOn)
        assertEquals(10, saved.brightnessPercent)
    }

    // ───────────── 글자 크기 ─────────────

    @Test
    fun fontSizeSetting_changesAppFontScale() {
        val normal = launchMain()
        assertEquals(1.0f, normal.resources.configuration.fontScale, 0.01f)

        SettingsStore(appContext()).save(ClockSettings(fontSizeStep = 1))
        val large = launchMain()
        assertEquals(1.15f, large.resources.configuration.fontScale, 0.01f)

        SettingsStore(appContext()).save(ClockSettings(fontSizeStep = 2))
        val xlarge = launchMain()
        assertEquals(1.30f, xlarge.resources.configuration.fontScale, 0.01f)
    }

    // ───────────── 문의하기 · 앱 정보 ─────────────

    @Test
    fun infoDialog_headerAndSettings_showsContactDetailsAndActions() {
        val act = launchMain()
        clickTag(decor(act), "btn_info_header")
        idle()
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        val dRoot = dialog.window!!.decorView
        assertEquals("psdus", (findTag(dRoot, "info_operator") as TextView).text.toString())
        assertEquals("psdus0331@gmail.com", (findTag(dRoot, "info_email") as TextView).text.toString())
        assertNotNull(findTag(dRoot, "btn_info_contact_page"))
        assertNotNull(findTag(dRoot, "btn_info_privacy"))
        assertNotNull(findTag(dRoot, "btn_info_email"))
        assertNotNull(findTag(dRoot, "btn_info_copy"))
        assertTrue((findTag(dRoot, "info_app_line") as TextView).text.toString().contains("초간단 큰글씨시계"))

        // 이메일 복사
        clickTag(dRoot, "btn_info_copy")
        val cm = act.getSystemService(ClipboardManager::class.java)
        assertEquals("psdus0331@gmail.com", cm.primaryClip?.getItemAt(0)?.text.toString())
        assertEquals("이메일 주소를 복사했어요", ShadowToast.getTextOfLatestToast())

        // 메일 보내기 → mailto 인텐트
        clickTag(dRoot, "btn_info_email")
        val started = shadowOf(act).nextStartedActivity
        assertNotNull(started)
        assertEquals(Intent.ACTION_SENDTO, started.action)
        assertEquals("mailto:psdus0331@gmail.com", started.data.toString())
        dialog.dismiss()

        // 설정 → 문의하기 · 앱 정보 로도 같은 다이얼로그가 열린다
        clickTag(decor(act), "tab_settings")
        assertNotNull(findTag(decor(act), "btn_contact_info"))
        assertNotNull(findTag(decor(act), "btn_privacy_policy"))
        clickTag(decor(act), "btn_contact_info")
        idle()
        val second = ShadowDialog.getLatestDialog()
        assertNotNull(second)
        assertTrue(second.isShowing)
    }

    // ───────────── 음성으로 현재 시각 읽기 ─────────────

    @Test
    fun speakButton_readsLocalizedTimeSentence() {
        val act = launchMain()
        var spoken: String? = null
        var locale: Locale? = null
        act.ttsDelegate = { text, loc ->
            spoken = text
            locale = loc
        }
        clickTag(decor(act), "btn_speak")
        assertEquals("지금은 오후 2시 10분입니다", spoken)
        assertEquals(Locale.KOREAN, locale)

        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 0, 5, 0)
        val midnight = launchMain()
        midnight.ttsDelegate = { text, _ -> spoken = text }
        clickTag(decor(midnight), "btn_speak")
        assertEquals("지금은 오전 12시 5분입니다", spoken)

        // 영어 앱 언어
        SettingsStore(appContext()).save(ClockSettings(language = "en"))
        AppClock.overrideNow = fixedNow
        val en = launchMain()
        en.ttsDelegate = { text, loc ->
            spoken = text
            locale = loc
        }
        clickTag(decor(en), "btn_speak")
        assertEquals("The time is 2:10 PM", spoken)
        assertEquals(Locale.US, locale)
    }

    // ───────────── 접근성: 모든 버튼 52dp 이상 ─────────────

    @Test
    fun buttons_meetMinimum52dpTouchHeight() {
        val act = launchMain()
        layoutActivity(act)
        val min = act.dp(52f)
        for (tag in listOf("btn_speak", "btn_info_header", "tab_clock", "tab_timer", "tab_settings", "clock_area")) {
            val v = findTag(decor(act), tag)!!
            assertTrue("$tag height=${v.height}", v.height >= min)
            assertTrue("$tag width=${v.width}", v.width >= min)
        }

        clickTag(decor(act), "tab_timer")
        layoutActivity(act)
        for (tag in listOf(
            "preset_1", "preset_3", "preset_5", "preset_10", "preset_30", "timer_custom",
            "timer_start_pause", "timer_reset",
        )) {
            val v = findTag(decor(act), tag)!!
            assertTrue("$tag height=${v.height}", v.height >= min)
            assertTrue("$tag width=${v.width}", v.width >= min)
        }

        clickTag(decor(act), "tab_settings")
        layoutActivity(act)
        for (tag in listOf(
            "font_size_0", "font_size_1", "font_size_2", "style_digital", "style_analog",
            "btn_language", "btn_contact_info", "btn_privacy_policy", "brightness_slider",
            "theme_white", "theme_black", "theme_blue", "theme_mint", "theme_amber",
            "switch_24h", "switch_seconds", "switch_date", "switch_keep_on",
            "remove_ads_price_btn", "remove_ads_restore_btn",
        )) {
            val v = findTag(decor(act), tag) ?: error("missing $tag")
            assertTrue("$tag height=${v.height}", v.height >= min)
            assertTrue("$tag width=${v.width}", v.width >= min)
        }
    }

    @Test
    fun clockScreen_usesFullWhiteBackgroundByDefault() {
        val act = launchMain()
        assertEquals(Color.WHITE, (act.root.background as ColorDrawable).color)
        assertEquals("white", act.settings.themeId)
    }
}
