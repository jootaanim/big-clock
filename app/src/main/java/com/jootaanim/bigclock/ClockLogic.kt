package com.jootaanim.bigclock

import java.util.Locale

/** 시계 화면에 표시할 시간 조각들. */
data class ClockDisplay(
    val hourText: String,
    val minuteText: String,
    val timeText: String,
    val secondsText: String,
    val amPmText: String,
    val use24Hour: Boolean,
    val showSeconds: Boolean,
)

/** 12/24시간 포맷·오전/오후·초 표시 규칙. */
object ClockLogic {

    /** 24시간제 시(0~23)를 12시간제 시(1~12)로 바꾼다. */
    fun hour12(hour24: Int): Int {
        val h = ((hour24 % 24) + 24) % 24
        val h12 = h % 12
        return if (h12 == 0) 12 else h12
    }

    fun format(
        hour24: Int,
        minute: Int,
        second: Int,
        use24Hour: Boolean,
        showSeconds: Boolean,
        amLabel: String,
        pmLabel: String,
    ): ClockDisplay {
        val h = ((hour24 % 24) + 24) % 24
        val hourValue = if (use24Hour) h else hour12(h)
        val hourText = hourValue.toString()
        val minuteText = String.format(Locale.US, "%02d", minute)
        val timeText = "$hourText:$minuteText"
        val secondsText = if (showSeconds) ":" + String.format(Locale.US, "%02d", second) else ""
        val amPmText = if (use24Hour) "" else if (h < 12) amLabel else pmLabel
        return ClockDisplay(
            hourText = hourText,
            minuteText = minuteText,
            timeText = timeText,
            secondsText = secondsText,
            amPmText = amPmText,
            use24Hour = use24Hour,
            showSeconds = showSeconds,
        )
    }

    /** 음성으로 읽어 줄 문장 성분 — 항상 12시간제 + 오전/오후 (24시간제 표시 중이라도). */
    fun speechParts(hour24: Int, minute: Int, amSpeech: String, pmSpeech: String, format: String): String {
        val h = ((hour24 % 24) + 24) % 24
        val h12 = hour12(h)
        val period = if (h < 12) amSpeech else pmSpeech
        return String.format(Locale.US, format, period, h12, minute)
    }
}

/** 타이머 남은 시간 계산·표시. */
object TimerFormat {
    /** 남은 밀리초를 올림 초로 바꿔 “MM:SS” 로 표시한다. 0 이하이면 “00:00”. */
    fun format(remainingMs: Long): String {
        val totalSeconds = if (remainingMs <= 0L) 0L else (remainingMs + 999L) / 1000L
        val minutes = totalSeconds / 60L
        val seconds = totalSeconds % 60L
        return String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }

    fun presetLabel(totalMs: Long): Long = if (totalMs <= 0L) 0L else (totalMs + 999L) / 1000L
}

/** 상태 저장이 필요 없는 카운트다운 엔진 — 시간 공급자를 주입할 수 있다. */
class CountdownTimerEngine(private val nowMs: () -> Long) {

    var totalMs: Long = 0L
        private set
    var remainingMs: Long = 0L
        private set
    var running: Boolean = false
        private set
    var finished: Boolean = false
        private set
    private var endAtMs: Long = 0L

    fun set(durationMs: Long) {
        totalMs = durationMs.coerceAtLeast(0L)
        remainingMs = totalMs
        running = false
        finished = false
        endAtMs = 0L
    }

    /** 시작. 남은 시간이 0(종료 직후)이면 전체 시간으로 되돌려 다시 시작한다. */
    fun start(): Boolean {
        if (running || totalMs <= 0L) return false
        if (remainingMs <= 0L) remainingMs = totalMs
        endAtMs = nowMs() + remainingMs
        running = true
        finished = false
        return true
    }

    fun pause() {
        if (!running) return
        val rem = endAtMs - nowMs()
        running = false
        if (rem <= 0L) {
            remainingMs = 0L
            finished = true
        } else {
            remainingMs = rem
        }
    }

    fun reset() {
        running = false
        finished = false
        remainingMs = totalMs
        endAtMs = 0L
    }

    /** 현재 시각 기준으로 남은 시간을 갱신하고 상태를 돌려준다. */
    fun tick(): Snapshot {
        if (running) {
            val rem = endAtMs - nowMs()
            if (rem <= 0L) {
                remainingMs = 0L
                running = false
                finished = true
            } else {
                remainingMs = rem
            }
        }
        return snapshot()
    }

    fun snapshot(): Snapshot = Snapshot(totalMs, remainingMs, running, finished)

    /** 아직 시작하지 않은 초기 상태인지(남은 시간 == 전체, 멈춤, 종료 아님). */
    fun isFresh(): Boolean = !running && !finished && remainingMs == totalMs && totalMs > 0L

    data class Snapshot(val totalMs: Long, val remainingMs: Long, val running: Boolean, val finished: Boolean)
}
