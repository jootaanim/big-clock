package com.jootaanim.bigclock

import android.os.Looper
import android.view.View
import android.widget.NumberPicker
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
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

/** 타이머 탭 — 프리셋·직접 설정·카운트다운·일시정지/재개/초기화·종료 상태. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class TimerTest {

    private var fakeNow = 1_000L

    @Before
    fun setUp() {
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 14, 10, 35)
        clearPrefs()
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun launchTimer(): MainActivity {
        val act = launchMain()
        act.timerNow = { fakeNow }
        clickTag(act.window.decorView, "tab_timer")
        return act
    }

    private fun decor(act: MainActivity): View = act.window.decorView

    private fun timeText(act: MainActivity): String =
        (findTag(decor(act), "timer_time") as TextView).text.toString()

    private fun primaryText(act: MainActivity): String =
        (findTag(decor(act), "timer_start_pause") as TextView).text.toString()

    private fun status(act: MainActivity): TextView =
        findTag(decor(act), "timer_status") as TextView

    private fun advance(ms: Long) {
        fakeNow += ms
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(MainActivity.TIMER_TICK_MS))
    }

    @Test
    fun timerTab_showsDefaultDurationReadyStateAndPresets() {
        val act = launchTimer()
        assertEquals("03:00", timeText(act))
        assertEquals("시작", primaryText(act))
        assertEquals(View.VISIBLE, status(act).visibility)
        assertEquals("시간을 고르고 시작을 눌러 주세요", status(act).text.toString())
        for (tag in listOf("preset_1", "preset_3", "preset_5", "preset_10", "preset_30", "timer_custom")) {
            assertNotNull("missing $tag", findTag(decor(act), tag))
        }
        assertEquals("1분", (findTag(decor(act), "preset_1") as TextView).text.toString())
        assertEquals("30분", (findTag(decor(act), "preset_30") as TextView).text.toString())

        clickTag(decor(act), "preset_1")
        assertEquals("01:00", timeText(act))
        clickTag(decor(act), "preset_30")
        assertEquals("30:00", timeText(act))
        clickTag(decor(act), "preset_5")
        assertEquals("05:00", timeText(act))
        assertEquals("시작", primaryText(act))
    }

    @Test
    fun countdown_ticksEveryStepAndFinishesAtZero() {
        val act = launchTimer()
        clickTag(decor(act), "preset_1") // 60초
        clickTag(decor(act), "timer_start_pause")
        assertEquals("일시정지", primaryText(act))
        assertEquals(View.GONE, status(act).visibility)

        advance(30_000L)
        assertEquals("00:30", timeText(act))

        advance(29_000L)
        assertEquals("00:01", timeText(act))

        advance(1_000L)
        assertEquals("00:00", timeText(act))
        assertEquals("시작", primaryText(act))
        assertEquals(View.VISIBLE, status(act).visibility)
        assertEquals("시간이 다 됐어요!", status(act).text.toString())

        // 종료 후 다시 시작하면 처음 시간부터 다시 센다
        clickTag(decor(act), "timer_start_pause")
        assertEquals("일시정지", primaryText(act))
        assertEquals("01:00", timeText(act))
        assertEquals(View.GONE, status(act).visibility)
        advance(1_000L)
        assertEquals("00:59", timeText(act))
    }

    @Test
    fun pauseResumeAndReset_workAsExpected() {
        val act = launchTimer()
        clickTag(decor(act), "preset_1")
        clickTag(decor(act), "timer_start_pause")

        advance(20_000L)
        assertEquals("00:40", timeText(act))

        // 일시정지 — 시간이 흘러도 멈춰 있다
        clickTag(decor(act), "timer_start_pause")
        assertEquals("계속", primaryText(act))
        fakeNow += 30_000L
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(3))
        assertEquals("00:40", timeText(act))
        assertEquals("계속", primaryText(act))

        // 계속 — 남은 40초부터 이어서
        clickTag(decor(act), "timer_start_pause")
        assertEquals("일시정지", primaryText(act))
        advance(10_000L)
        assertEquals("00:30", timeText(act))

        // 초기화 — 처음 시간으로
        clickTag(decor(act), "timer_reset")
        assertEquals("01:00", timeText(act))
        assertEquals("시작", primaryText(act))
        assertEquals(View.VISIBLE, status(act).visibility)
        assertEquals("시간을 고르고 시작을 눌러 주세요", status(act).text.toString())
        // 초기화 후 시간이 흘러도 다시 시작하지 않으면 그대로
        fakeNow += 10_000L
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(2))
        assertEquals("01:00", timeText(act))
    }

    @Test
    fun customTimerDialog_setsMinutesAndSeconds() {
        val act = launchTimer()
        clickTag(decor(act), "timer_custom")
        idle()
        val dialog = ShadowDialog.getLatestDialog() as AlertDialog
        assertTrue(dialog.isShowing)
        val dRoot = dialog.window!!.decorView
        val mPicker = findTag(dRoot, "timer_minutes_picker") as NumberPicker
        val sPicker = findTag(dRoot, "timer_seconds_picker") as NumberPicker
        mPicker.value = 5
        sPicker.value = 30
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        idle()
        assertFalse(dialog.isShowing)
        assertEquals("05:30", timeText(act))
        assertEquals("시작", primaryText(act))

        // 0분 0초는 거부하고 안내
        clickTag(decor(act), "timer_custom")
        idle()
        val dialog2 = ShadowDialog.getLatestDialog() as AlertDialog
        val dRoot2 = dialog2.window!!.decorView
        (findTag(dRoot2, "timer_minutes_picker") as NumberPicker).value = 0
        (findTag(dRoot2, "timer_seconds_picker") as NumberPicker).value = 0
        dialog2.getButton(AlertDialog.BUTTON_POSITIVE).performClick()
        idle()
        assertTrue(dialog2.isShowing)
        assertEquals("1초 이상으로 맞춰 주세요", ShadowToast.getTextOfLatestToast())
        assertEquals("05:30", timeText(act))
        dialog2.dismiss()
    }
}
