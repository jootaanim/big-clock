package com.jootaanim.bigclock

import com.jootaanim.bigclock.MainActivity.Companion.MATCH
import com.jootaanim.bigclock.MainActivity.Companion.WRAP
import com.jootaanim.bigclock.MainActivity.Companion.LANGUAGE_TAGS

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.appcompat.widget.SwitchCompat
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/** ‘설정’ 화면 — 글자 크기·색상 테마·표시 방식·화면·언어·문의/앱 정보. */
internal fun MainActivity.buildSettingsScreen(): View {
    val p = palette()
    val col = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(p.bg)
        setPadding(dp(16f), dp(4f), dp(16f), dp(24f))
        tag = "settings_screen"
    }
    col.addView(
        styledText(getString(R.string.tab_settings), 22f, p.text, bold = true).apply {
            tag = "settings_title"
        },
        matchWrap(),
    )
    col.addView(
        styledText(getString(R.string.settings_subtitle), 12.5f, p.textSecondary).apply {
            setPadding(0, dp(4f), 0, 0)
        },
        matchWrap(),
    )

    // 광고 제거(인앱 결제) 카드 — 개인용 무광고 빌드(billing_enabled=false)에는 나오지 않는다.
    var nextTop = dp(12f)
    if (billingEnabled()) {
        col.addView(buildRemoveAdsCard(), matchWrap().apply { topMargin = nextTop })
        nextTop = dp(10f)
    }
    col.addView(buildFontSizeCard(), matchWrap().apply { topMargin = nextTop })
    col.addView(buildThemeCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildClockDisplayCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildScreenCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildLanguageCard(), matchWrap().apply { topMargin = dp(10f) })
    col.addView(buildInfoCard(), matchWrap().apply { topMargin = dp(10f) })
    return col
}

private fun MainActivity.sectionCard(title: String, tag: String): LinearLayout {
    val p = palette()
    val card = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(p.bgAlt, 20f, 1f, p.divider)
        setPadding(dp(16f), dp(16f), dp(16f), dp(16f))
        this.tag = tag
    }
    card.addView(
        styledText(title, 16f, p.text, bold = true).apply {
            setPadding(0, 0, 0, dp(8f))
        }
    )
    return card
}

private fun MainActivity.cardDivider(): View {
    val p = palette()
    return View(this).apply {
        setBackgroundColor(p.divider)
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f)).apply {
            topMargin = dp(8f)
            bottomMargin = dp(8f)
        }
    }
}

private fun MainActivity.hintText(text: String, tag: String? = null): TextView {
    val p = palette()
    return styledText(text, 11.5f, p.textMuted).apply {
        setLineSpacing(0f, 1.25f)
        if (tag != null) this.tag = tag
    }
}

/** 같은 줄에 옵션 버튼들을 같은 폭으로 놓는 세그먼트 행. 선택은 누른 즉시 자체적으로 표시한다. */
private fun MainActivity.optionRow(
    options: List<Triple<String, String, Boolean>>, // (label, tag, selected)
    onPick: (Int) -> Unit,
): LinearLayout {
    val p = palette()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        tag = "option_row"
    }
    val buttons = ArrayList<TextView>()
    fun applySelection(selectedIndex: Int) {
        for ((i, b) in buttons.withIndex()) {
            val sel = i == selectedIndex
            b.setTextColor(if (sel) p.onAccent else p.textSecondary)
            b.background = rippleBg(
                if (sel) p.accent else p.bg, 16f, p.ripple,
                if (sel) 0f else 1.5f, if (sel) 0 else p.divider,
            )
            b.typeface = if (sel) boldTypeface() else mediumTypeface()
        }
    }
    for ((i, opt) in options.withIndex()) {
        val (label, tag, selected) = opt
        val b = pillButton(
            text = label,
            textColor = if (selected) p.onAccent else p.textSecondary,
            bg = if (selected) p.accent else p.bg,
            strokeColor = if (selected) 0 else p.divider,
            tag = tag,
            heightDp = 52f,
            radiusDp = 16f,
            sizeSp = 15.5f,
            hPadDp = 8f,
            rippleColor = p.ripple,
        )
        b.setOnClickListener {
            applySelection(i)
            onPick(i)
        }
        buttons.add(b)
        row.addView(
            b,
            LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                if (i > 0) leftMargin = dp(6f)
            },
        )
    }
    return row
}

private fun MainActivity.toggleRow(
    labelText: String,
    checked: Boolean,
    switchTag: String,
    onChange: (Boolean) -> Unit,
): View {
    val p = palette()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(56f)
        isClickable = true
        isFocusable = true
        tag = "row_$switchTag"
    }
    row.addView(
        styledText(labelText, 15.5f, p.text, bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    val sw = SwitchCompat(this).apply {
        isChecked = checked
        tag = switchTag
        contentDescription = labelText
        minimumWidth = dp(52f)
        minimumHeight = dp(52f)
        setOnCheckedChangeListener { _, isChecked -> onChange(isChecked) }
    }
    row.addView(sw, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    row.setOnClickListener { sw.toggle() }
    return row
}

// ───────────────────────── 광고 제거 (인앱 결제) ─────────────────────────

private fun MainActivity.buildRemoveAdsCard(): View {
    val p = palette()
    val card = sectionCard(getString(R.string.remove_ads_title), "remove_ads_card")
    removeAdsCard = card

    val badge = styledText(getString(R.string.remove_ads_done_badge), 12.5f, p.accent, bold = true).apply {
        gravity = Gravity.CENTER
        includeFontPadding = false
        setPadding(dp(10f), dp(6f), dp(10f), dp(6f))
        background = rounded(p.accentSoft, 14f)
        visibility = View.GONE
        tag = "remove_ads_badge"
    }
    card.addView(badge, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(10f) })
    removeAdsBadge = badge

    val sub = styledText(getString(R.string.remove_ads_sub), 13f, p.textSecondary).apply {
        setLineSpacing(0f, 1.35f)
        tag = "remove_ads_sub"
    }
    card.addView(sub, matchWrap().apply { bottomMargin = dp(14f) })
    removeAdsSub = sub

    val priceBtn = pillButton(
        text = getString(R.string.remove_ads_button, AdFreeStore.DEFAULT_PRICE),
        textColor = p.onAccent,
        bg = p.accent,
        tag = "remove_ads_price_btn",
        heightDp = 52f,
        radiusDp = 16f,
        sizeSp = 15f,
        hPadDp = 14f,
        rippleColor = p.ripple,
    )
    priceBtn.setOnClickListener { requestRemoveAdsPurchase() }
    card.addView(priceBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52f)))
    removeAdsPriceBtn = priceBtn

    val restoreBtn = pillButton(
        text = getString(R.string.remove_ads_restore),
        textColor = p.text,
        bg = p.bg,
        strokeColor = p.divider,
        tag = "remove_ads_restore_btn",
        heightDp = 52f,
        radiusDp = 16f,
        sizeSp = 14.5f,
        hPadDp = 14f,
        rippleColor = p.ripple,
    )
    restoreBtn.setOnClickListener { requestRemoveAdsRestore() }
    card.addView(restoreBtn, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52f)).apply { topMargin = dp(8f) })
    removeAdsRestoreBtn = restoreBtn

    val note = hintText(getString(R.string.remove_ads_play_note), "remove_ads_play_note").apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(0, dp(10f), 0, 0)
    }
    card.addView(note, matchWrap())
    removeAdsPlayNote = note

    val status = styledText("", 12.5f, p.accent, bold = true).apply {
        gravity = Gravity.CENTER_HORIZONTAL
        setPadding(0, dp(8f), 0, 0)
        visibility = View.GONE
        tag = "remove_ads_status"
    }
    card.addView(status, matchWrap())
    removeAdsStatus = status

    renderRemoveAdsCard()
    return card
}

// ───────────────────────── 글자 크기 ─────────────────────────

private fun MainActivity.buildFontSizeCard(): View {
    val card = sectionCard(getString(R.string.font_size_title), "settings_font_card")
    val step = settings.fontSizeStep
    card.addView(
        optionRow(
            listOf(
                Triple(getString(R.string.font_size_normal), "font_size_0", step == 0),
                Triple(getString(R.string.font_size_large), "font_size_1", step == 1),
                Triple(getString(R.string.font_size_xlarge), "font_size_2", step == 2),
            ),
        ) { which -> changeFontSize(which) },
        matchWrap(),
    )
    return card
}

// ───────────────────────── 색상 테마 ─────────────────────────

private fun MainActivity.buildThemeCard(): View {
    val card = sectionCard(getString(R.string.theme_section), "settings_theme_card")
    val flow = FlowLayout(this, 8f, 8f).apply { tag = "theme_flow" }
    for (theme in AppThemes.ALL) {
        val pal = AppThemes.byId(theme.id)
        val selected = theme.id == settings.themeId
        val label = (if (selected) "● " else "") + getString(AppThemes.nameRes(theme.id))
        val chip = pillButton(
            text = label,
            textColor = pal.text,
            bg = pal.bg,
            strokeColor = if (selected) pal.accent else pal.divider,
            tag = "theme_${theme.id}",
            heightDp = 52f,
            radiusDp = 16f,
            sizeSp = 15f,
            hPadDp = 14f,
            rippleColor = pal.ripple,
            strokeWidthDp = if (selected) 3f else 1.5f,
        )
        chip.setOnClickListener { updateSettings(settings.copy(themeId = theme.id)) }
        flow.addView(chip)
    }
    card.addView(flow, matchWrap())
    return card
}

// ───────────────────────── 시계 표시 ─────────────────────────

private fun MainActivity.buildClockDisplayCard(): View {
    val card = sectionCard(getString(R.string.section_clock), "settings_clock_card")
    card.addView(
        styledText(getString(R.string.clock_style_title), 14.5f, palette().textSecondary, bold = true),
        matchWrap(),
    )
    card.addView(
        optionRow(
            listOf(
                Triple(getString(R.string.style_digital), "style_digital", !settings.analog),
                Triple(getString(R.string.style_analog), "style_analog", settings.analog),
            ),
        ) { which -> updateSettings(settings.copy(analog = which == 1)) },
        matchWrap().apply { topMargin = dp(8f) },
    )
    card.addView(cardDivider())
    card.addView(
        toggleRow(getString(R.string.toggle_24h), settings.use24Hour, "switch_24h") { checked ->
            updateSettings(settings.copy(use24Hour = checked))
        },
        matchWrap(),
    )
    card.addView(
        toggleRow(getString(R.string.toggle_seconds), settings.showSeconds, "switch_seconds") { checked ->
            updateSettings(settings.copy(showSeconds = checked))
        },
        matchWrap(),
    )
    card.addView(
        toggleRow(getString(R.string.toggle_date), settings.showDate, "switch_date") { checked ->
            updateSettings(settings.copy(showDate = checked))
        },
        matchWrap(),
    )
    return card
}

// ───────────────────────── 화면 ─────────────────────────

private fun MainActivity.buildScreenCard(): View {
    val p = palette()
    val card = sectionCard(getString(R.string.section_screen), "settings_screen_card")
    card.addView(
        toggleRow(getString(R.string.toggle_keep_on), settings.keepScreenOn, "switch_keep_on") { checked ->
            updateSettings(settings.copy(keepScreenOn = checked))
        },
        matchWrap(),
    )
    card.addView(cardDivider())

    val labelRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    labelRow.addView(
        styledText(getString(R.string.brightness_title), 15.5f, p.text, bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    val valueText = styledText(
        getString(R.string.brightness_value, settings.brightnessPercent), 15.5f, p.accent, bold = true
    ).apply { tag = "brightness_value" }
    labelRow.addView(valueText)
    card.addView(labelRow, matchWrap())

    val slider = SeekBar(this).apply {
        max = 100 - SettingsStore.MIN_BRIGHTNESS
        progress = (settings.brightnessPercent - SettingsStore.MIN_BRIGHTNESS).coerceIn(0, max)
        tag = "brightness_slider"
        contentDescription = getString(R.string.brightness_title)
        minimumHeight = dp(52f)
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val percent = progress + SettingsStore.MIN_BRIGHTNESS
                valueText.text = getString(R.string.brightness_value, percent)
                setBrightness(percent)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
    }
    card.addView(
        slider,
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(56f)).apply { topMargin = dp(4f) },
    )
    return card
}

// ───────────────────────── 언어 ─────────────────────────

private fun MainActivity.buildLanguageCard(): View {
    val p = palette()
    val card = sectionCard(getString(R.string.section_language), "settings_language_card")
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
    }
    row.addView(
        styledText(getString(R.string.language_label), 15f, p.text, bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(
        styledText(languageDisplayName(), 13.5f, p.accent, bold = true).apply { tag = "language_value" },
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            rightMargin = dp(8f)
        },
    )
    val change = pillButton(
        text = getString(R.string.btn_change),
        textColor = p.accent,
        bg = p.accentSoft,
        strokeColor = p.divider,
        tag = "btn_language",
        heightDp = 52f,
        radiusDp = 14f,
        sizeSp = 14f,
        hPadDp = 14f,
        rippleColor = p.ripple,
    )
    change.setOnClickListener { showLanguageDialog() }
    row.addView(change)
    card.addView(row, matchWrap())
    return card
}

internal fun MainActivity.languageDisplayName(): String = when (currentLanguageTag()) {
    "" -> getString(R.string.language_system)
    "ko" -> "한국어"
    "en" -> "English"
    "ja" -> "日本語"
    "zh-TW" -> "繁體中文"
    "es" -> "Español"
    "pt-BR" -> "Português (Brasil)"
    "de" -> "Deutsch"
    "fr" -> "Français"
    "id" -> "Bahasa Indonesia"
    "vi" -> "Tiếng Việt"
    else -> getString(R.string.language_system)
}

internal fun MainActivity.showLanguageDialog() {
    val tags = LANGUAGE_TAGS
    val labels = arrayOf(
        getString(R.string.language_system),
        "한국어", "English", "日本語", "繁體中文", "Español",
        "Português (Brasil)", "Deutsch", "Français", "Bahasa Indonesia", "Tiếng Việt",
    )
    val current = currentLanguageTag()
    val checked = tags.indexOf(current).let { if (it < 0) 0 else it }
    MaterialAlertDialogBuilder(this)
        .setTitle(R.string.dialog_language_title)
        .setSingleChoiceItems(labels, checked) { dialog, which ->
            dialog.dismiss()
            if (tags[which] != current) applyLanguage(tags[which])
        }
        .setNegativeButton(R.string.btn_cancel, null)
        .show()
}

// ───────────────────────── 정보 ─────────────────────────

private fun MainActivity.buildInfoCard(): View {
    val p = palette()
    val card = sectionCard(getString(R.string.section_info), "settings_info_card")

    val contact = actionRow(
        title = getString(R.string.contact_info_title),
        sub = getString(R.string.operator_name) + " · " + getString(R.string.contact_email),
        tag = "btn_contact_info",
        tint = p.text,
    ) { showInfoDialog() }
    card.addView(contact, matchWrap())
    card.addView(cardDivider())

    val privacy = actionRow(
        title = getString(R.string.privacy_policy),
        sub = getString(R.string.privacy_policy_url),
        tag = "btn_privacy_policy",
        tint = p.accent,
    ) { openPrivacyPolicy() }
    card.addView(privacy, matchWrap())
    card.addView(cardDivider())

    val versionRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(52f)
    }
    versionRow.addView(
        styledText(getString(R.string.app_version), 14.5f, p.text, bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    versionRow.addView(
        styledText(getString(R.string.app_version_label), 14f, p.textSecondary, bold = true).apply {
            tag = "app_version"
        }
    )
    card.addView(versionRow, matchWrap())
    card.addView(cardDivider())
    card.addView(hintText(getString(R.string.local_only_notice), "local_only_notice"))
    card.addView(
        hintText(getString(R.string.admob_notice), "admob_notice").apply {
            setPadding(0, dp(8f), 0, 0)
        }
    )
    return card
}

private fun MainActivity.actionRow(
    title: String,
    sub: String,
    tag: String,
    tint: Int,
    onClick: () -> Unit,
): View {
    val p = palette()
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(56f)
        isClickable = true
        isFocusable = true
        this.tag = tag
        background = rippleBg(p.bgAlt, 12f, p.ripple)
        setOnClickListener { onClick() }
        setPadding(dp(2f), dp(6f), dp(2f), dp(6f))
    }
    row.addView(styledText(title, 15f, tint, bold = true))
    row.addView(
        styledText(sub, 11.5f, p.textMuted).apply {
            setPadding(0, dp(3f), 0, 0)
            maxLines = 1
        }
    )
    return row
}
