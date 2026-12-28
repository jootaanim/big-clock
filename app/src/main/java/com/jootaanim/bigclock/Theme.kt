package com.jootaanim.bigclock

/**
 * 시계 테마 팔레트 — 어르신도 한눈에 읽히는 고대비 5종.
 * 선택한 테마가 시계·타이머·설정 화면 전체의 배경·글자·강조색에 함께 적용된다.
 */
data class ThemePalette(
    val id: String,
    val bg: Int,
    val bgAlt: Int,
    val text: Int,
    val textSecondary: Int,
    val textMuted: Int,
    val accent: Int,
    val accentSoft: Int,
    val divider: Int,
    val onAccent: Int,
    val ripple: Int,
    val isDark: Boolean,
    val clockRing: Int,
    val clockTick: Int,
    val hourHand: Int,
    val minuteHand: Int,
    val secondHand: Int,
)

object AppThemes {
    const val WHITE = "white"
    const val BLACK = "black"
    const val BLUE = "blue"
    const val MINT = "mint"
    const val AMBER = "amber"

    val IDS = listOf(WHITE, BLACK, BLUE, MINT, AMBER)

    val WHITE_PALETTE = ThemePalette(
        id = WHITE,
        bg = 0xFFFFFFFF.toInt(),
        bgAlt = 0xFFF2F5F9.toInt(),
        text = 0xFF0B1220.toInt(),
        textSecondary = 0xFF44505F.toInt(),
        textMuted = 0xFF7D8896.toInt(),
        accent = 0xFF1F6FEB.toInt(),
        accentSoft = 0xFFE7F0FF.toInt(),
        divider = 0xFFE3E8EE.toInt(),
        onAccent = 0xFFFFFFFF.toInt(),
        ripple = 0x141F6FEB,
        isDark = false,
        clockRing = 0xFFC9D3DF.toInt(),
        clockTick = 0xFF0B1220.toInt(),
        hourHand = 0xFF0B1220.toInt(),
        minuteHand = 0xFF1F6FEB.toInt(),
        secondHand = 0xFFE5484D.toInt(),
    )

    val BLACK_PALETTE = ThemePalette(
        id = BLACK,
        bg = 0xFF000000.toInt(),
        bgAlt = 0xFF141518.toInt(),
        text = 0xFFFFFFFF.toInt(),
        textSecondary = 0xFFB3BCC8.toInt(),
        textMuted = 0xFF7A8592.toInt(),
        accent = 0xFF8AB4FF.toInt(),
        accentSoft = 0xFF1A2438.toInt(),
        divider = 0xFF262A31.toInt(),
        onAccent = 0xFF061124.toInt(),
        ripple = 0x22FFFFFF,
        isDark = true,
        clockRing = 0xFF3A3F47.toInt(),
        clockTick = 0xFFFFFFFF.toInt(),
        hourHand = 0xFFFFFFFF.toInt(),
        minuteHand = 0xFF8AB4FF.toInt(),
        secondHand = 0xFFFF6B6B.toInt(),
    )

    val BLUE_PALETTE = ThemePalette(
        id = BLUE,
        bg = 0xFF0A3D91.toInt(),
        bgAlt = 0xFF1049AC.toInt(),
        text = 0xFFFFFFFF.toInt(),
        textSecondary = 0xFFC9DDFF.toInt(),
        textMuted = 0xFF8FB4F2.toInt(),
        accent = 0xFF7FD4FF.toInt(),
        accentSoft = 0xFF1758C4.toInt(),
        divider = 0xFF1E56B8.toInt(),
        onAccent = 0xFF04265C.toInt(),
        ripple = 0x22FFFFFF,
        isDark = true,
        clockRing = 0xFF3F79D8.toInt(),
        clockTick = 0xFFFFFFFF.toInt(),
        hourHand = 0xFFFFFFFF.toInt(),
        minuteHand = 0xFF7FD4FF.toInt(),
        secondHand = 0xFFFFD166.toInt(),
    )

    val MINT_PALETTE = ThemePalette(
        id = MINT,
        bg = 0xFF053F35.toInt(),
        bgAlt = 0xFF0A4F43.toInt(),
        text = 0xFFF2FFFA.toInt(),
        textSecondary = 0xFFB5E9DA.toInt(),
        textMuted = 0xFF78BDAA.toInt(),
        accent = 0xFF57E6B8.toInt(),
        accentSoft = 0xFF116454.toInt(),
        divider = 0xFF18695A.toInt(),
        onAccent = 0xFF03332B.toInt(),
        ripple = 0x22FFFFFF,
        isDark = true,
        clockRing = 0xFF245F53.toInt(),
        clockTick = 0xFFF2FFFA.toInt(),
        hourHand = 0xFFF2FFFA.toInt(),
        minuteHand = 0xFF57E6B8.toInt(),
        secondHand = 0xFFFF7A8A.toInt(),
    )

    val AMBER_PALETTE = ThemePalette(
        id = AMBER,
        bg = 0xFF1B1206.toInt(),
        bgAlt = 0xFF2A1C0B.toInt(),
        text = 0xFFFFC66B.toInt(),
        textSecondary = 0xFFE0A94F.toInt(),
        textMuted = 0xFFA17A3E.toInt(),
        accent = 0xFFFF9B2F.toInt(),
        accentSoft = 0xFF3D2A0F.toInt(),
        divider = 0xFF48320F.toInt(),
        onAccent = 0xFF231506.toInt(),
        ripple = 0x2BFFC66B,
        isDark = true,
        clockRing = 0xFF5A431C.toInt(),
        clockTick = 0xFFFFC66B.toInt(),
        hourHand = 0xFFFFC66B.toInt(),
        minuteHand = 0xFFFF9B2F.toInt(),
        secondHand = 0xFFFF6B4A.toInt(),
    )

    val ALL: List<ThemePalette> = listOf(WHITE_PALETTE, BLACK_PALETTE, BLUE_PALETTE, MINT_PALETTE, AMBER_PALETTE)

    fun byId(id: String?): ThemePalette = ALL.firstOrNull { it.id == id } ?: WHITE_PALETTE

    fun nameRes(id: String): Int = when (id) {
        BLACK -> R.string.theme_black
        BLUE -> R.string.theme_blue
        MINT -> R.string.theme_mint
        AMBER -> R.string.theme_amber
        else -> R.string.theme_white
    }
}
