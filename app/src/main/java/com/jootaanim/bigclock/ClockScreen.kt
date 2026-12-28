package com.jootaanim.bigclock

import com.jootaanim.bigclock.MainActivity.Companion.MATCH
import com.jootaanim.bigclock.MainActivity.Companion.WRAP
import com.jootaanim.bigclock.MainActivity.Companion.LANGUAGE_TAGS

import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.widget.TextViewCompat

/** ‘시계’ 탭 — 초대형 디지털/아날로그 시계. 시계 영역을 누르면 풀스크린 토글. */
internal fun MainActivity.buildClockScreen(): View {
    val p = palette()
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(p.bg)
        setPadding(dp(10f), dp(2f), dp(10f), dp(4f))
        tag = "clock_screen"
    }

    val header = buildHeader(getString(R.string.app_name), withInfo = true).apply {
        tag = "clock_header"
        visibility = if (isFullscreen) View.GONE else View.VISIBLE
    }
    headerRow = header
    col.addView(header, matchWrap())

    // 시계 영역 — 누르면 전체 화면(하단 탭·버튼 숨김), 다시 누르면 복귀
    val area = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        isClickable = true
        isFocusable = true
        tag = "clock_area"
        contentDescription = getString(R.string.desc_clock_area)
        setPadding(dp(2f), dp(2f), dp(2f), dp(2f))
        setOnClickListener { toggleFullscreen() }
    }
    clockArea = area
    col.addView(area, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

    // 날짜 + 요일
    val date = styledText("", 19f, p.textSecondary, medium = true).apply {
        gravity = Gravity.CENTER
        tag = "clock_date"
        maxLines = 2
    }
    clockDate = date
    area.addView(date, matchWrap())

    if (settings.analog) {
        val analog = AnalogClockView(this).apply {
            ringColor = p.clockRing
            tickColor = p.clockTick
            hourHandColor = p.hourHand
            minuteHandColor = p.minuteHand
            secondHandColor = p.secondHand
            tag = "analog_clock"
        }
        analogClock = analog
        area.addView(
            analog,
            LinearLayout.LayoutParams(MATCH, 0).apply {
                weight = 1f
                topMargin = dp(4f)
                bottomMargin = dp(4f)
            },
        )
        val ampm = styledText("", 36f, p.accent, bold = true).apply {
            gravity = Gravity.CENTER
            tag = "clock_ampm"
        }
        clockAmPm = ampm
        area.addView(ampm, matchWrap())
    } else {
        // 오전 / 오후
        val ampm = styledText("", 42f, p.accent, bold = true).apply {
            gravity = Gravity.CENTER
            tag = "clock_ampm"
            setPadding(0, 0, 0, dp(2f))
        }
        clockAmPm = ampm
        area.addView(ampm, matchWrap())

        // 초대형 시:분 — 가로·세로 남는 공간에 맞춰 자동 크기 조절
        val timeRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            tag = "clock_time_row"
        }
        area.addView(timeRow, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        val time = AppCompatTextView(this).apply {
            gravity = Gravity.CENTER
            maxLines = 1
            includeFontPadding = false
            typeface = boldTypeface()
            setTextColor(p.text)
            letterSpacing = -0.04f
            fontFeatureSettings = "tnum"
            tag = "clock_time"
            TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
                this, 24, 240, 4, TypedValue.COMPLEX_UNIT_SP
            )
        }
        clockTime = time
        timeRow.addView(time, LinearLayout.LayoutParams(0, MATCH).apply { weight = 1f })

        val seconds = TextView(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 34f)
            setTextColor(p.accent)
            typeface = boldTypeface()
            includeFontPadding = false
            fontFeatureSettings = "tnum"
            tag = "clock_seconds"
            setPadding(dp(4f), 0, dp(2f), 0)
        }
        clockSeconds = seconds
        timeRow.addView(seconds, LinearLayout.LayoutParams(WRAP, MATCH))
    }

    // 음성으로 현재 시각 읽기 (TTS) + 전체 화면 안내
    val controls = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
        tag = "clock_controls"
        setPadding(0, dp(4f), 0, dp(2f))
        visibility = if (isFullscreen) View.GONE else View.VISIBLE
    }
    val speak = pillButton(
        text = getString(R.string.speak_time),
        textColor = p.onAccent,
        bg = p.accent,
        tag = "btn_speak",
        heightDp = 56f,
        radiusDp = 18f,
        sizeSp = 17f,
        rippleColor = p.ripple,
    )
    speak.setOnClickListener { speakTime() }
    controls.addView(speak, LinearLayout.LayoutParams(MATCH, WRAP))

    val hint = styledText(getString(R.string.clock_tap_hint), 12.5f, p.textMuted).apply {
        gravity = Gravity.CENTER
        tag = "clock_tap_hint"
        setPadding(0, dp(6f), 0, 0)
    }
    controls.addView(hint, matchWrap())

    clockControls = controls
    col.addView(controls, matchWrap())

    return col
}
