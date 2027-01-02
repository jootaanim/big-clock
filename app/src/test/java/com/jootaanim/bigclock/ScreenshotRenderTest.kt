package com.jootaanim.bigclock

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import java.io.File
import java.io.FileOutputStream
import java.time.Duration
import java.time.LocalDateTime
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Robolectric API 35 · 1080×1920(360×640dp xxhdpi) 환경에서 스토어용 스크린샷 4장을 실제로 렌더해 PNG 로 저장한다.
 * 저장 위치: downloads/big-clock-store-v1.0.2/screenshots/  (광고 없음)
 *  01_clock_light.png · 02_clock_night.png · 03_timer.png · 04_settings.png
 * 04_settings.png 에는 가이드 14번 ‘앱 공유 · 더 보기’ 카드가 맨 위에, 헤더 ⓘ 버튼은 없는 상태가 담긴다.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenshotRenderTest {

    private val outDir: File
        get() {
            val env = System.getenv("SCREENSHOT_OUT_DIR")
            val candidates = listOfNotNull(
                env?.takeIf { it.isNotBlank() }?.let { File(it) },
                File("/workspace/downloads/big-clock-store-v1.0.2/screenshots")
                    .takeIf { File("/workspace/downloads").isDirectory },
                File("build/screenshots"),
            )
            for (dir in candidates) {
                if (dir.isDirectory || dir.mkdirs()) return dir
            }
            return File("build/screenshots").apply { mkdirs() }
        }

    @Before
    fun setUp() {
        clearPrefs()
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 10, 8, 42)
    }

    @After
    fun tearDown() {
        AppClock.reset()
        clearPrefs()
    }

    private fun idle(rounds: Int = 3) {
        repeat(rounds) { shadowOf(Looper.getMainLooper()).idle() }
    }

    private fun layoutFull(act: MainActivity) {
        val decor = act.window.decorView
        decor.measure(
            View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY),
        )
        decor.layout(0, 0, 1080, 1920)
        idle()
    }

    private fun captureBitmap(act: MainActivity): Bitmap {
        layoutFull(act)
        val decor = act.window.decorView
        val bmp = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        decor.draw(canvas)
        return bmp
    }

    private fun save(bmp: Bitmap, name: String): File = saveIn(outDir, bmp, name)

    private fun saveIn(dir: File, bmp: Bitmap, name: String): File {
        val file = File(dir, name)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.PNG, 100, out) }
        assertEquals(1080, bmp.width)
        assertEquals(1920, bmp.height)
        assertTrue(file.length() > 10_000)
        println("SCREENSHOT ${file.absolutePath} ${bmp.width}x${bmp.height} ${file.length()} bytes")
        return file
    }

    private fun findTag(root: View, tag: String): View? {
        if (root.tag == tag) return root
        if (root is ViewGroup) {
            for (i in 0 until root.childCount) {
                findTag(root.getChildAt(i), tag)?.let { return it }
            }
        }
        return null
    }

    private fun clickTag(act: MainActivity, tag: String) {
        val v = findTag(act.window.decorView, tag) ?: error("view not found: $tag")
        v.performClick()
        idle()
    }

    @Test
    fun renderStoreScreens() {
        val act = launchMain()
        idle()

        // 01 — 깔끔 화이트 테마, 오전 10:08:42 (헤더에는 제목만 — ⓘ 버튼 없음)
        save(captureBitmap(act), "01_clock_light.png")

        // 02 — 딥 블랙(야간 탁상) 테마, 오후 10:48:10
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 22, 48, 10)
        act.updateSettings(act.settings.copy(themeId = AppThemes.BLACK))
        idle()
        val night = captureBitmap(act)
        save(night, "02_clock_night.png")
        // 야간 화면은 실제로 어두운 배경(검정)이어야 한다
        assertTrue(night.getPixel(40, 900) == Color.BLACK || night.getPixel(1040, 900) == Color.BLACK)

        // 다시 깔끔 화이트로 되돌리고 타이머 화면
        act.updateSettings(act.settings.copy(themeId = AppThemes.WHITE))
        idle()
        AppClock.overrideNow = LocalDateTime.of(2026, 12, 29, 14, 10, 35)
        var fakeNow = 1_000L
        act.timerNow = { fakeNow }
        clickTag(act, "tab_timer")
        clickTag(act, "preset_5")
        clickTag(act, "timer_start_pause")
        fakeNow = 1_000L + 23_000L
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(MainActivity.TIMER_TICK_MS))
        idle()
        save(captureBitmap(act), "03_timer.png")

        // 04 — 설정 화면 (맨 위 ‘앱 공유 · 더 보기’ 카드, 헤더 부제·URL 부제 없음)
        clickTag(act, "tab_settings")
        save(captureBitmap(act), "04_settings.png")
        act.finish()
    }
}
