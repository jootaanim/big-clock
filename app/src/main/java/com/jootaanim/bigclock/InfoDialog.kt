package com.jootaanim.bigclock

import com.jootaanim.bigclock.MainActivity.Companion.MATCH
import com.jootaanim.bigclock.MainActivity.Companion.WRAP
import com.jootaanim.bigclock.MainActivity.Companion.LANGUAGE_TAGS

import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * 문의하기 · 앱 정보 다이얼로그 (설정 탭의 ‘문의하기 · 앱 정보’ 행에서 연다 — 가이드 15번: 헤더 ⓘ 버튼 없음).
 * 운영자 psdus, 이메일 psdus0331@gmail.com(열기/복사), 전용 contact.html · privacy-policy.html 링크.
 */
internal fun MainActivity.showInfoDialog() {
    val content = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(22f), dp(6f), dp(22f), dp(0f))
        tag = "info_dialog_content"
    }

    content.addView(
        styledText(
            getString(R.string.app_name) + " · " + getString(R.string.app_version_label),
            16f, col(R.color.text_primary), bold = true
        ).apply { tag = "info_app_line" },
        matchWrap(),
    )
    content.addView(
        styledText(getString(R.string.contact_intro), 13f, col(R.color.text_secondary)).apply {
            setPadding(0, dp(6f), 0, dp(4f))
            setLineSpacing(0f, 1.25f)
        },
        matchWrap(),
    )

    // 운영자
    content.addView(
        pairRow(getString(R.string.contact_operator_label), getString(R.string.operator_name), "info_operator", boldValue = true),
        matchWrap(),
    )
    // 이메일
    content.addView(
        pairRow(getString(R.string.contact_email_label), getString(R.string.contact_email), "info_email", accentValue = true),
        matchWrap(),
    )

    // 메일 보내기 · 이메일 복사
    val actionRow = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, dp(12f), 0, dp(4f))
    }
    val emailBtn = pillButton(
        text = getString(R.string.contact_open_email),
        textColor = col(R.color.white),
        bg = col(R.color.blue),
        tag = "btn_info_email",
        heightDp = 52f,
        radiusDp = 14f,
        sizeSp = 15f,
        hPadDp = 10f,
        rippleColor = 0x33FFFFFF,
    )
    emailBtn.setOnClickListener { openEmailClient() }
    actionRow.addView(emailBtn, LinearLayout.LayoutParams(0, WRAP, 1f))

    val copyBtn = pillButton(
        text = getString(R.string.contact_copy_email),
        textColor = col(R.color.blue),
        bg = col(R.color.blue_soft),
        tag = "btn_info_copy",
        heightDp = 52f,
        radiusDp = 14f,
        sizeSp = 15f,
        hPadDp = 10f,
        rippleColor = 0x1F000000,
    )
    copyBtn.setOnClickListener { copyEmailToClipboard() }
    actionRow.addView(copyBtn, LinearLayout.LayoutParams(0, WRAP, 1f).apply { leftMargin = dp(8f) })
    content.addView(actionRow, matchWrap())

    content.addView(divider(), matchWrap())

    // 문의하기 페이지 · 개인정보처리방침 링크
    content.addView(linkRow(getString(R.string.contact_page), "btn_info_contact_page") { openContactPage() }, matchWrap())
    content.addView(divider(), matchWrap())
    content.addView(linkRow(getString(R.string.privacy_policy), "btn_info_privacy") { openPrivacyPolicy() }, matchWrap())

    val dialog = MaterialAlertDialogBuilder(this)
        .setTitle(R.string.contact_info_title)
        .setView(content)
        .setNegativeButton(R.string.btn_close, null)
        .create()
    dialog.setOnShowListener {
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.minHeight = dp(52f)
    }
    dialog.show()
}

private fun MainActivity.pairRow(
    key: String,
    value: String,
    tag: String,
    boldValue: Boolean = false,
    accentValue: Boolean = false,
): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(52f)
        setPadding(0, dp(4f), 0, dp(4f))
    }
    row.addView(
        styledText(key, 14f, col(R.color.text_secondary), bold = true),
        LinearLayout.LayoutParams(dp(86f), ViewGroup.LayoutParams.WRAP_CONTENT),
    )
    val valueColor = if (accentValue) col(R.color.blue) else col(R.color.text_primary)
    row.addView(
        styledText(value, 15f, valueColor, bold = boldValue || accentValue).apply { this.tag = tag },
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    return row
}

private fun MainActivity.linkRow(text: String, tag: String, onClick: () -> Unit): View {
    val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        minimumHeight = dp(52f)
        isClickable = true
        isFocusable = true
        this.tag = tag
        setOnClickListener { onClick() }
    }
    row.addView(
        styledText(text, 15f, col(R.color.blue), bold = true),
        LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f),
    )
    row.addView(styledText("›", 18f, col(R.color.text_secondary), bold = true))
    return row
}

private fun MainActivity.divider(): View = View(this).apply {
    setBackgroundColor(col(R.color.ground))
    layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1f))
}
