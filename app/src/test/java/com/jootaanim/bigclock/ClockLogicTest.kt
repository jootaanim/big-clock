package com.jootaanim.bigclock

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** 12/24시간 포맷·오전/오후·날짜/초 표시·타이머 계산 — 순수 단위 테스트. */
class ClockLogicTest {

    @Test
    fun hour12_converts24HourTo1To12() {
        assertEquals(12, ClockLogic.hour12(0))
        assertEquals(1, ClockLogic.hour12(1))
        assertEquals(11, ClockLogic.hour12(11))
        assertEquals(12, ClockLogic.hour12(12))
        assertEquals(1, ClockLogic.hour12(13))
        assertEquals(11, ClockLogic.hour12(23))
        assertEquals(12, ClockLogic.hour12(24))
    }

    @Test
    fun format12Hour_showsAmPmAndSeconds() {
        val d = ClockLogic.format(14, 10, 35, use24Hour = false, showSeconds = true, amLabel = "오전", pmLabel = "오후")
        assertEquals("2", d.hourText)
        assertEquals("10", d.minuteText)
        assertEquals("2:10", d.timeText)
        assertEquals(":35", d.secondsText)
        assertEquals("오후", d.amPmText)
        assertFalse(d.use24Hour)
        assertTrue(d.showSeconds)

        val morning = ClockLogic.format(9, 5, 7, use24Hour = false, showSeconds = true, amLabel = "오전", pmLabel = "오후")
        assertEquals("9:05", morning.timeText)
        assertEquals("오전", morning.amPmText)
        assertEquals(":07", morning.secondsText)
    }

    @Test
    fun format12Hour_midnightAndNoon() {
        val midnight = ClockLogic.format(0, 0, 0, use24Hour = false, showSeconds = true, amLabel = "오전", pmLabel = "오후")
        assertEquals("12:00", midnight.timeText)
        assertEquals("오전", midnight.amPmText)
        assertEquals(":00", midnight.secondsText)

        val noon = ClockLogic.format(12, 30, 0, use24Hour = false, showSeconds = false, amLabel = "오전", pmLabel = "오후")
        assertEquals("12:30", noon.timeText)
        assertEquals("오후", noon.amPmText)
        assertEquals("", noon.secondsText)
    }

    @Test
    fun format24Hour_hidesAmPmAndShows24HourClock() {
        val d = ClockLogic.format(14, 10, 35, use24Hour = true, showSeconds = true, amLabel = "오전", pmLabel = "오후")
        assertEquals("14", d.hourText)
        assertEquals("14:10", d.timeText)
        assertEquals("", d.amPmText)
        assertEquals(":35", d.secondsText)

        val zero = ClockLogic.format(0, 5, 9, use24Hour = true, showSeconds = false, amLabel = "오전", pmLabel = "오후")
        assertEquals("0:05", zero.timeText)
        assertEquals("", zero.amPmText)
        assertEquals("", zero.secondsText)
    }

    @Test
    fun format_padsMinutesAndSeconds() {
        val d = ClockLogic.format(7, 4, 3, use24Hour = true, showSeconds = true, amLabel = "AM", pmLabel = "PM")
        assertEquals("7:04", d.timeText)
        assertEquals(":03", d.secondsText)
    }

    @Test
    fun speechParts_koreanAndEnglish() {
        val ko = ClockLogic.speechParts(14, 10, "오전", "오후", "지금은 %1\$s %2\$d시 %3\$d분입니다")
        assertEquals("지금은 오후 2시 10분입니다", ko)
        val koMorning = ClockLogic.speechParts(0, 5, "오전", "오후", "지금은 %1\$s %2\$d시 %3\$d분입니다")
        assertEquals("지금은 오전 12시 5분입니다", koMorning)
        val en = ClockLogic.speechParts(14, 10, "PM", "PM", "The time is %2\$d:%3\$02d %1\$s")
        assertEquals("The time is 2:10 PM", en)
        val enMorning = ClockLogic.speechParts(9, 5, "AM", "PM", "The time is %2\$d:%3\$02d %1\$s")
        assertEquals("The time is 9:05 AM", enMorning)
    }

    @Test
    fun timerFormat_roundsUpSeconds() {
        assertEquals("00:00", TimerFormat.format(0))
        assertEquals("00:00", TimerFormat.format(-5))
        assertEquals("00:01", TimerFormat.format(1))
        assertEquals("00:01", TimerFormat.format(1000))
        assertEquals("00:02", TimerFormat.format(1001))
        assertEquals("00:02", TimerFormat.format(1500))
        assertEquals("00:02", TimerFormat.format(2000))
        assertEquals("01:00", TimerFormat.format(60_000))
        assertEquals("03:00", TimerFormat.format(180_000))
        assertEquals("05:00", TimerFormat.format(300_000))
        assertEquals("30:00", TimerFormat.format(1_800_000))
        assertEquals("180:00", TimerFormat.format(10_800_000))
    }

    @Test
    fun countdownEngine_countsDownAndFinishes() {
        var now = 1_000L
        val engine = CountdownTimerEngine { now }
        engine.set(60_000L)
        assertTrue(engine.isFresh())
        assertEquals(60_000L, engine.remainingMs)

        assertTrue(engine.start())
        assertTrue(engine.running)
        assertFalse(engine.finished)

        now = 1_000L + 30_000L
        var snap = engine.tick()
        assertTrue(snap.running)
        assertEquals(30_000L, snap.remainingMs)
        assertEquals("00:30", TimerFormat.format(snap.remainingMs))

        now = 1_000L + 60_000L
        snap = engine.tick()
        assertTrue(snap.finished)
        assertFalse(snap.running)
        assertEquals(0L, snap.remainingMs)
        assertEquals("00:00", TimerFormat.format(snap.remainingMs))
    }

    @Test
    fun countdownEngine_pauseResumeResetAndRestart() {
        var now = 0L
        val engine = CountdownTimerEngine { now }
        engine.set(10_000L)
        assertTrue(engine.start())

        now = 4_000L
        engine.pause()
        assertFalse(engine.running)
        assertEquals(6_000L, engine.remainingMs)
        assertFalse(engine.isFresh())

        // 멈춘 동안 시간이 흘러도 남은 시간은 그대로
        now = 100_000L
        assertEquals(6_000L, engine.tick().remainingMs)

        // 재개하면 남은 시간부터
        assertTrue(engine.start())
        now = 103_000L
        assertEquals(3_000L, engine.tick().remainingMs)

        engine.reset()
        assertTrue(engine.isFresh())
        assertEquals(10_000L, engine.remainingMs)

        // 종료 후 다시 시작하면 전체 시간으로 되돌아가 다시 센다
        assertTrue(engine.start())
        now += 11_000L
        assertTrue(engine.tick().finished)
        assertFalse(engine.start().not())
        assertEquals(10_000L, engine.remainingMs)
        assertTrue(engine.running)
    }

    @Test
    fun countdownEngine_zeroDurationDoesNotStart() {
        val engine = CountdownTimerEngine { 0L }
        engine.set(0L)
        assertFalse(engine.start())
        assertFalse(engine.running)
    }

    @Test
    fun countdownEngine_pauseAtEndMarksFinished() {
        var now = 0L
        val engine = CountdownTimerEngine { now }
        engine.set(5_000L)
        engine.start()
        now = 6_000L
        engine.pause()
        assertTrue(engine.finished)
        assertEquals(0L, engine.remainingMs)
    }

    @Test
    fun themes_haveFiveHighContrastPalettes() {
        assertEquals(5, AppThemes.ALL.size)
        assertEquals(listOf("white", "black", "blue", "mint", "amber"), AppThemes.IDS)
        assertEquals(AppThemes.WHITE, AppThemes.byId(null).id)
        assertEquals(AppThemes.AMBER, AppThemes.byId("amber").id)
        assertEquals(AppThemes.WHITE, AppThemes.byId("unknown").id)
        for (t in AppThemes.ALL) {
            assertTrue("${t.id} text differs from bg", t.text != t.bg)
            assertTrue("${t.id} accent differs from bg", t.accent != t.bg)
            assertEquals(t.isDark, t.id != AppThemes.WHITE)
        }
    }
}
