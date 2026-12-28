package com.jootaanim.bigclock

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** 설정 저장(SharedPreferences) 기본값·왕복·범위 제한. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class SettingsStoreTest {

    @Before
    fun setUp() {
        clearPrefs()
    }

    @After
    fun tearDown() {
        clearPrefs()
    }

    @Test
    fun defaults_matchSpec() {
        val s = SettingsStore(appContext()).load()
        assertEquals(ClockSettings(), s)
        assertEquals(AppThemes.WHITE, s.themeId)
        assertEquals(false, s.use24Hour)
        assertEquals(true, s.showSeconds)
        assertEquals(true, s.showDate)
        assertEquals(true, s.keepScreenOn)
        assertEquals(100, s.brightnessPercent)
        assertEquals("", s.language)
        assertEquals(0, s.fontSizeStep)
        assertEquals(false, s.analog)
    }

    @Test
    fun saveAndLoad_roundTripsEveryField() {
        val store = SettingsStore(appContext())
        val custom = ClockSettings(
            themeId = AppThemes.MINT,
            use24Hour = true,
            showSeconds = false,
            showDate = false,
            keepScreenOn = false,
            brightnessPercent = 35,
            language = "ja",
            fontSizeStep = 2,
            analog = true,
        )
        store.save(custom)
        assertEquals(custom, SettingsStore(appContext()).load())
        assertEquals("ja", SettingsStore.readLanguage(appContext()))
        assertEquals(2, SettingsStore.readFontStep(appContext()))
    }

    @Test
    fun save_clampsBrightnessAndFontStep() {
        val store = SettingsStore(appContext())
        store.save(ClockSettings(brightnessPercent = 1, fontSizeStep = 99))
        var loaded = store.load()
        assertEquals(10, loaded.brightnessPercent)
        assertEquals(2, loaded.fontSizeStep)

        store.save(ClockSettings(brightnessPercent = 500, fontSizeStep = -3))
        loaded = store.load()
        assertEquals(100, loaded.brightnessPercent)
        assertEquals(0, loaded.fontSizeStep)
    }

    @Test
    fun unknownTheme_fallsBackToWhite() {
        SettingsStore(appContext()).save(ClockSettings(themeId = "no-such-theme"))
        assertEquals(AppThemes.WHITE, AppThemes.byId(SettingsStore(appContext()).load().themeId).id)
    }
}
