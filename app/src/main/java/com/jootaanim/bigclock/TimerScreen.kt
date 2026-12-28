package com.jootaanim.bigclock

import com.jootaanim.bigclock.MainActivity.Companion.MATCH
import com.jootaanim.bigclock.MainActivity.Companion.WRAP
import com.jootaanim.bigclock.MainActivity.Companion.LANGUAGE_TAGS

import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.NumberPicker
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.widget.AppCompatTextView
import androidx.core.widget.TextViewCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** ‘타이머’ 탭 — 큰 프리셋 버튼 + 직접 설정 + 초대형 카운트다운. */
internal fun MainActivity.buildTimerScreen(): View {
    val p = palette()
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(p.bg)
        setPadding(dp(14f), dp(2f), dp(14f), dp(14f))
        tag = "timer_screen"
    }
    col.addView(buildHeader(getString(R.string.tab_timer), withInfo = true), matchWrap())

    val time = AppCompatTextView(this).apply {
        gravity = Gravity.CENTER
        maxLines = 1
        includeFontPadding = false
        typeface = boldTypeface()
        setTextColor(p.text)
        letterSpacing = -0.03f
        fontFeatureSettings = "tnum"
        tag = "timer_time"
        text = TimerFormat.format(timerEngine.remainingMs)
        TextViewCompat.setAutoSizeTextTypeUniformWithConfiguration(
            this, 40, 220, 4, TypedValue.COMPLEX_UNIT_SP
        )
    }
    timerTime = time
    col.addView(time, LinearLayout.LayoutParams(MATCH, dp(168f)).apply { topMargin = dp(6f) })

    val status = styledText("", 20f, p.accent, bold = true).apply {
        gravity = Gravity.CENTER
        tag = "timer_status"
        setPadding(0, dp(2f), 0, dp(4f))
    }
    timerStatus = status
    col.addView(status, matchWrap())

    // 큰 프리셋 버튼 5개 + 직접 설정
    val presets = FlowLayout(this, 8f, 8f).apply { tag = "timer_presets" }
    for (m in listOf(1, 3, 5, 10, 30)) {
        val b = pillButton(
            text = getString(R.string.preset_minutes, m),
            textColor = p.accent,
            bg = p.accentSoft,
            strokeColor = p.divider,
            tag = "preset_$m",
            heightDp = 56f,
            radiusDp = 16f,
            sizeSp = 17f,
            hPadDp = 14f,
            rippleColor = p.ripple,
        )
        b.setOnClickListener { setTimerDuration(m * 60_000L) }
        presets.addView(b)
    }
    val custom = pillButton(
        text = getString(R.string.timer_custom),
        textColor = p.text,
        bg = p.bgAlt,
        strokeColor = p.divider,
        tag = "timer_custom",
        heightDp = 56f,
        radiusDp = 16f,
        sizeSp = 16f,
        hPadDp = 14f,
        rippleColor = p.ripple,
    )
    custom.setOnClickListener { showTimerCustomDialog() }
    presets.addView(custom)
    col.addView(presets, matchWrap().apply { topMargin = dp(6f) })

    // 시작 / 일시정지 / 초기화
    val controls = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "timer_controls"
    }
    col.addView(controls, matchWrap().apply { topMargin = dp(12f) })

    val primary = pillButton(
        text = getString(R.string.timer_start),
        textColor = p.onAccent,
        bg = p.accent,
        tag = "timer_start_pause",
        heightDp = 64f,
        radiusDp = 20f,
        sizeSp = 20f,
        rippleColor = p.ripple,
    )
    primary.setOnClickListener { onTimerPrimaryClick() }
    timerPrimary = primary
    controls.addView(primary, LinearLayout.LayoutParams(0, WRAP, 2f))

    val reset = pillButton(
        text = getString(R.string.timer_reset),
        textColor = p.accent,
        bg = p.accentSoft,
        strokeColor = p.divider,
        tag = "timer_reset",
        heightDp = 64f,
        radiusDp = 20f,
        sizeSp = 17f,
        rippleColor = p.ripple,
    )
    reset.setOnClickListener { resetTimer() }
    controls.addView(reset, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(8f) })

    return col
}

/** 직접 설정 다이얼로그 — 분(0~180)·초(0~59) 큰 숫자 선택기. */
internal fun MainActivity.showTimerCustomDialog() {
    val totalSec = TimerFormat.presetLabel(timerEngine.totalMs).toInt()
    val min = (totalSec / 60).coerceIn(0, MAX_CUSTOM_MINUTES)
    val sec = (totalSec % 60).coerceIn(0, 59)

    val wrap = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22f), dp(8f), dp(22f), dp(0f))
        tag = "timer_custom_content"
    }
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }
    wrap.addView(row, matchWrap())

    val mPicker = NumberPicker(this).apply {
        minValue = 0
        maxValue = MAX_CUSTOM_MINUTES
        value = min
        wrapSelectorWheel = false
        tag = "timer_minutes_picker"
    }
    val sPicker = NumberPicker(this).apply {
        minValue = 0
        maxValue = 59
        value = sec
        wrapSelectorWheel = false
        tag = "timer_seconds_picker"
    }

    val mCol = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    mCol.addView(
        styledText(getString(R.string.timer_minutes), 15f, col(R.color.text_secondary), bold = true).apply {
            gravity = Gravity.CENTER
        },
        matchWrap(),
    )
    mCol.addView(mPicker, LinearLayout.LayoutParams(dp(120f), WRAP).apply { gravity = Gravity.CENTER_HORIZONTAL })
    row.addView(mCol, LinearLayout.LayoutParams(0, WRAP, 1f))

    val sCol = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_HORIZONTAL
    }
    sCol.addView(
        styledText(getString(R.string.timer_seconds), 15f, col(R.color.text_secondary), bold = true).apply {
            gravity = Gravity.CENTER
        },
        matchWrap(),
    )
    sCol.addView(sPicker, LinearLayout.LayoutParams(dp(120f), WRAP).apply { gravity = Gravity.CENTER_HORIZONTAL })
    row.addView(sCol, LinearLayout.LayoutParams(0, WRAP, 1f))

    val dialog = MaterialAlertDialogBuilder(this)
        .setTitle(R.string.timer_custom_title)
        .setView(wrap)
        .setPositiveButton(R.string.btn_ok, null)
        .setNegativeButton(R.string.btn_cancel, null)
        .create()
    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val total = mPicker.value * 60L + sPicker.value
            if (total <= 0L) {
                toast(getString(R.string.timer_zero_error))
                return@setOnClickListener
            }
            dialog.dismiss()
            setTimerDuration(total * 1000L)
        }
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.minHeight = dp(52f)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.minHeight = dp(52f)
    }
    dialog.show()
}

internal const val MAX_CUSTOM_MINUTES = 180
