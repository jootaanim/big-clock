package com.jootaanim.bigclock

import android.content.Context
import android.content.res.Configuration
import android.view.View
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.io.File
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.TextStyle
import java.util.Locale

/**
 * 10개 언어 리소스·금지 브랜드 표기 0건·locales_config·언어별 화면 검증.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ko-w360dp-h640dp-xxhdpi")
class BrandingAndLocaleTest {

    private val locales = listOf("en", "ko", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")
    private val banned = listOf("토스", "toss", "피클", "pickle")

    private val expectedNames = mapOf(
        "en" to "Simple Big Clock",
        "ko" to "초간단 큰글씨시계",
        "ja" to "シンプル大文字時計",
        "zh-TW" to "簡易大字時鐘",
        "es" to "Reloj Grande Simple",
        "pt-BR" to "Relógio Grande Simples",
        "de" to "Einfache Großuhr",
        "fr" to "Grande Horloge Simple",
        "id" to "Jam Besar Sederhana",
        "vi" to "Đồng Hồ Chữ Lớn",
    )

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

    private fun containsBanned(text: String): Boolean = banned.any { text.contains(it, ignoreCase = true) }

    private fun localized(tag: String): Context {
        val base = appContext()
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(tag))
        return base.createConfigurationContext(config)
    }

    private fun resDir(): File {
        val candidates = listOf(File("src/main/res"), File("app/src/main/res"))
        return candidates.firstOrNull { it.isDirectory } ?: error("res dir not found")
    }

    private fun projectRoot(): File {
        val cwd = File("").absoluteFile
        return if (File(cwd, "app/src/main").isDirectory) cwd else cwd.parentFile
    }

    private fun stringResourceIds(): List<Int> =
        R.string::class.java.declaredFields.filter { it.type == Int::class.javaPrimitiveType }.map { it.getInt(null) as Int }

    // ───────────── 금지 브랜드명 0건 ─────────────

    @Test
    fun noBannedBranding_inAnyLocaleStringResource() {
        val ids = stringResourceIds()
        assertTrue("문자열 리소스가 충분히 많다 (${ids.size})", ids.size >= 65)
        val hits = ArrayList<String>()
        for (tag in locales) {
            val c = localized(tag)
            for (id in ids) {
                val value = runCatching { c.getString(id) }.getOrNull() ?: continue
                if (containsBanned(value)) hits.add("$tag: $value")
            }
        }
        assertTrue("금지 브랜드명 흔적: $hits", hits.isEmpty())
    }

    @Test
    fun noBannedBranding_inResXmlSourceDocsReadmeAndStoreTexts() {
        val hits = ArrayList<String>()
        val root = projectRoot()
        resDir().walkTopDown().filter { it.isFile && it.extension == "xml" }.forEach { f ->
            if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        val mainJava = File(root, "app/src/main/java")
        if (mainJava.isDirectory) {
            mainJava.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                if (containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
            }
        }
        val extras = listOf(
            File(root, "docs/index.html"), File(root, "docs/contact.html"),
            File(root, "docs/privacy-policy.html"), File(root, "README.md"),
            File("/workspace/downloads/big-clock-store-v1.0.0/playstore_listings_10lang.json"),
            File("/workspace/downloads/big-clock-store-v1.0.0/playstore_listings_10lang.md"),
            File("/workspace/downloads/big-clock-store-v1.0.0/NOTES.md"),
        )
        for (f in extras) {
            if (f.isFile && containsBanned(f.readText(Charsets.UTF_8))) hits.add(f.path)
        }
        assertTrue("금지 브랜드명 흔적: $hits", hits.isEmpty())
    }

    // ───────────── 10개 언어 리소스 ─────────────

    @Test
    fun allTenLocales_haveExpectedAppNamesAndTranslatedCoreStrings() {
        for ((tag, expected) in expectedNames) {
            val c = localized(tag)
            assertEquals("app_name $tag", expected, c.getString(R.string.app_name))
            assertTrue("app_name <= 30자 $tag", c.getString(R.string.app_name).length <= 30)
            for (id in listOf(
                R.string.tab_clock, R.string.tab_timer, R.string.tab_settings, R.string.speak_time,
                R.string.clock_style_title, R.string.timer_start, R.string.timer_reset,
                R.string.timer_finished, R.string.theme_white, R.string.theme_black, R.string.theme_blue,
                R.string.theme_mint, R.string.theme_amber, R.string.font_size_title,
                R.string.toggle_24h, R.string.toggle_seconds, R.string.toggle_date, R.string.toggle_keep_on,
                R.string.brightness_title, R.string.language_label, R.string.contact_info_title,
                R.string.contact_email_label, R.string.privacy_policy, R.string.local_only_notice,
                R.string.admob_notice, R.string.am, R.string.pm, R.string.tts_time_format,
                R.string.timer_ready, R.string.timer_zero_error, R.string.clock_tap_hint,
                R.string.remove_ads_title, R.string.remove_ads_sub, R.string.remove_ads_button,
                R.string.remove_ads_done_badge, R.string.remove_ads_done_sub, R.string.remove_ads_restore,
                R.string.remove_ads_play_note, R.string.remove_ads_status_connecting,
                R.string.remove_ads_status_connected, R.string.remove_ads_status_unavailable,
                R.string.remove_ads_status_product_unavailable, R.string.remove_ads_status_purchasing,
                R.string.remove_ads_status_pending, R.string.remove_ads_status_purchased,
                R.string.remove_ads_status_restored, R.string.remove_ads_status_restore_empty,
                R.string.remove_ads_status_canceled, R.string.remove_ads_status_failed,
                R.string.remove_ads_status_already_owned,
            )) {
                assertTrue("non-blank $tag ${c.getString(id)}", c.getString(id).isNotBlank())
            }
            assertEquals("v1.0.1", c.getString(R.string.app_version_label))
            assertEquals("psdus", c.getString(R.string.operator_name))
            assertEquals("psdus0331@gmail.com", c.getString(R.string.contact_email))
            assertTrue(
                "privacy url $tag",
                c.getString(R.string.privacy_policy_url) == "https://jootaanim.github.io/big-clock/privacy-policy.html"
            )
            assertTrue(
                "contact url $tag",
                c.getString(R.string.contact_page_url) == "https://jootaanim.github.io/big-clock/contact.html"
            )
            if (tag != "en") {
                assertFalse("tab_clock translated $tag", c.getString(R.string.tab_clock) == "Clock")
                // 포르투갈어·독일어는 Timer가 같은 철자다
                if (tag != "pt-BR" && tag != "de") {
                    assertFalse("tab_timer translated $tag", c.getString(R.string.tab_timer) == "Timer")
                }
                assertFalse("tab_settings translated $tag", c.getString(R.string.tab_settings) == "Settings")
            }
        }
    }

    @Test
    fun localeXmlFiles_coverSameKeysAsDefault() {
        val res = resDir()
        // 기본 파일에만 있는 non-translatable 키
        val untranslated = setOf(
            "privacy_policy_url", "contact_page_url", "admob_banner_unit_id", "app_version_label",
            "operator_name", "contact_email", "app_package",
        )
        val rawDefault = stringKeys(File(res, "values/strings.xml"))
        assertTrue("default keys >= 70 (${rawDefault.size})", rawDefault.size >= 70)
        val defaultStrings = rawDefault - untranslated
        assertTrue("untranslated keys present", rawDefault.containsAll(untranslated))
        assertEquals(defaultStrings, stringKeys(File(res, "values-ko/strings.xml")))
        for (d in listOf("values-ja", "values-zh-rTW", "values-es", "values-pt-rBR", "values-de", "values-fr", "values-in", "values-vi")) {
            val f = File(res, "$d/strings.xml")
            assertTrue("$d exists", f.isFile)
            assertEquals("$d has same keys", defaultStrings, stringKeys(f))
        }
    }

    private fun stringKeys(file: File): Set<String> {
        val out = HashSet<String>()
        val p = android.util.Xml.newPullParser()
        file.inputStream().use { input ->
            p.setInput(input, "utf-8")
            var ev = p.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && p.name == "string") {
                    p.getAttributeValue(null, "name")?.let { out.add(it) }
                }
                ev = p.next()
            }
        }
        return out
    }

    @Test
    fun localesConfig_listsAllTenSupportedLanguages() {
        val parser = appContext().resources.getXml(R.xml.locales_config)
        val tags = ArrayList<String>()
        var event = parser.eventType
        while (event != XmlPullParser.END_DOCUMENT) {
            if (event == XmlPullParser.START_TAG && parser.name == "locale") {
                parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name")?.let { tags.add(it) }
            }
            event = parser.next()
        }
        assertEquals(10, tags.size)
        assertTrue(tags.containsAll(locales))
    }

    // ───────────── 언어별 화면·날짜·음성 문장 ─────────────

    private fun localeFor(tag: String): Locale = when (tag) {
        "ko" -> Locale.KOREAN
        "ja" -> Locale.JAPANESE
        "zh-TW" -> Locale.TRADITIONAL_CHINESE
        "es" -> Locale.forLanguageTag("es-ES")
        "pt-BR" -> Locale.forLanguageTag("pt-BR")
        "de" -> Locale.GERMAN
        "fr" -> Locale.FRENCH
        "id" -> Locale.forLanguageTag("id-ID")
        "vi" -> Locale.forLanguageTag("vi-VN")
        else -> Locale.US
    }

    @Test
    fun deviceEnglish_showsEnglishByDefault() {
        clearPrefs()
        // 기본 기기 로케일을 강제할 수 없으므로 앱 언어를 en 으로 두고 확인한다(시스템 기본 테스트는 별도).
        SettingsStore(appContext()).save(ClockSettings(language = "en"))
        val act = launchMain()
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Simple Big Clock"))
        assertTrue(texts.contains("Clock"))
        assertTrue(texts.contains("Timer"))
        assertTrue(texts.contains("Settings"))
        assertTrue(texts.contains("Hear the time"))
        assertEquals("Tuesday, December 29, 2026", (findTag(act.window.decorView, "clock_date") as android.widget.TextView).text.toString())
        assertEquals("PM", (findTag(act.window.decorView, "clock_ampm") as android.widget.TextView).text.toString())
    }

    @Test
    @Config(sdk = [35], qualifiers = "en-rUS-w360dp-h640dp-xxhdpi")
    fun systemDefaultLocale_englishDeviceShowsEnglish() {
        clearPrefs()
        val act = launchMain()
        val texts = ArrayList<String>()
        collectTexts(act.window.decorView, texts)
        assertTrue(texts.contains("Simple Big Clock"))
        assertTrue(texts.contains("Clock"))
        assertEquals("Tuesday, December 29, 2026", (findTag(act.window.decorView, "clock_date") as android.widget.TextView).text.toString())
    }

    @Test
    fun everyLocale_showsLocalizedClockDateWeekdayAndSpeechSentence() {
        val target = LocalDate.of(2026, 12, 29)
        var previous: MainActivity? = null
        for (tag in locales) {
            val norm = if (tag == "en") "en" else tag
            SettingsStore(appContext()).save(ClockSettings(language = tag, fontSizeStep = 0))
            val act = launchMain()
            val texts = ArrayList<String>()
            collectTexts(act.window.decorView, texts)
            assertTrue("app name $tag (${texts.firstOrNull()})", texts.contains(expectedNames[tag]))
            assertTrue("tab clock $tag", texts.contains(localized(norm).getString(R.string.tab_clock)))

            // 날짜 + 요일: 그 언어의 전체 날짜 문자열(요일 이름 포함)
            val dateText = (findTag(act.window.decorView, "clock_date") as android.widget.TextView).text.toString()
            val weekday = target.dayOfWeek.getDisplayName(TextStyle.FULL, localeFor(tag))
            assertTrue("date weekday $tag: $dateText !contains $weekday", dateText.contains(weekday, ignoreCase = true))
            assertTrue("date day $tag: $dateText", dateText.contains("29"))
            assertTrue("date year $tag: $dateText", dateText.contains("2026"))
            // 오전/오후 표시
            val expectedAmPm = localized(norm).getString(R.string.pm)
            assertEquals("ampm $tag", expectedAmPm, (findTag(act.window.decorView, "clock_ampm") as android.widget.TextView).text.toString())

            // 음성 문장 — 그 언어로 조합되고 시·분 숫자가 들어간다
            var spoken: String? = null
            act.ttsDelegate = { s, _ -> spoken = s }
            clickTag(act.window.decorView, "btn_speak")
            assertTrue("spoken $tag: $spoken", spoken != null && spoken!!.isNotBlank())
            assertTrue("spoken digits $tag: $spoken", spoken!!.contains("2") && spoken!!.contains("10"))
            when (tag) {
                "ko" -> assertEquals("지금은 오후 2시 10분입니다", spoken)
                "en" -> assertEquals("The time is 2:10 PM", spoken)
                "ja" -> assertEquals("今は午後2時10分です", spoken)
                "zh-TW" -> assertEquals("現在是下午2點10分", spoken)
                "de" -> assertEquals("Es ist 2:10 nachmittags", spoken)
                "fr" -> assertEquals("Il est 2:10 de l’après-midi", spoken)
                "es" -> assertEquals("Son las 2:10 de la tarde", spoken)
                "pt-BR" -> assertEquals("São 2:10 da tarde", spoken)
                "id" -> assertEquals("Sekarang pukul 2:10 siang", spoken)
                "vi" -> assertEquals("Bây giờ là 2 giờ 10 phút chiều", spoken)
            }
            if (previous != null && previous !== act) {
                runCatching { previous.finish() }
            }
            previous = act
        }
    }

    @Test
    fun inAppLanguage_japaneseAndTraditionalChineseScreens() {
        SettingsStore(appContext()).save(ClockSettings(language = "ja"))
        val ja = launchMain()
        val jaTexts = ArrayList<String>()
        collectTexts(ja.window.decorView, jaTexts)
        assertTrue(jaTexts.contains("シンプル大文字時計"))
        assertTrue(jaTexts.contains("時計"))
        assertTrue(jaTexts.contains("タイマー"))
        assertTrue(jaTexts.contains("設定"))
        assertTrue(jaTexts.contains("今の時刻を聞く"))
        val jaDate = (findTag(ja.window.decorView, "clock_date") as android.widget.TextView).text.toString()
        assertTrue("jaDate=$jaDate", jaDate.contains("2026年12月29日"))
        assertTrue("jaDate=$jaDate", jaDate.contains("火曜日"))
        assertEquals("午後", (findTag(ja.window.decorView, "clock_ampm") as android.widget.TextView).text.toString())

        SettingsStore(appContext()).save(ClockSettings(language = "zh-TW"))
        val zh = launchMain()
        val zhTexts = ArrayList<String>()
        collectTexts(zh.window.decorView, zhTexts)
        assertTrue(zhTexts.contains("簡易大字時鐘"))
        assertTrue(zhTexts.contains("時鐘"))
        assertTrue(zhTexts.contains("計時器"))
        assertTrue(zhTexts.contains("設定"))
        val zhDate = (findTag(zh.window.decorView, "clock_date") as android.widget.TextView).text.toString()
        assertTrue("zhDate=$zhDate", zhDate.contains("2026年12月29日"))
        assertTrue("zhDate=$zhDate", zhDate.contains("星期二"))
    }

    @Test
    fun inAppLanguage_vietnameseAndIndonesianScreens() {
        SettingsStore(appContext()).save(ClockSettings(language = "vi"))
        val vi = launchMain()
        val viTexts = ArrayList<String>()
        collectTexts(vi.window.decorView, viTexts)
        assertTrue(viTexts.contains("Đồng Hồ Chữ Lớn"))
        assertTrue(viTexts.contains("Đồng hồ"))
        assertTrue(viTexts.contains("Hẹn giờ"))
        val viDate = (findTag(vi.window.decorView, "clock_date") as android.widget.TextView).text.toString()
        assertTrue("viDate=$viDate", viDate.contains("Thứ Ba", ignoreCase = true))
        assertEquals("CH", (findTag(vi.window.decorView, "clock_ampm") as android.widget.TextView).text.toString())

        SettingsStore(appContext()).save(ClockSettings(language = "id"))
        val id = launchMain()
        val idTexts = ArrayList<String>()
        collectTexts(id.window.decorView, idTexts)
        assertTrue(idTexts.contains("Jam Besar Sederhana"))
        assertTrue(idTexts.contains("Jam"))
        assertTrue(idTexts.contains("Pengatur Waktu"))
        val idDate = (findTag(id.window.decorView, "clock_date") as android.widget.TextView).text.toString()
        assertTrue("idDate=$idDate", idDate.contains("Desember"))
    }

    @Test
    fun allTenLanguageScreensHaveNonBlankClockAndSettingsUi() {
        for (tag in locales) {
            SettingsStore(appContext()).save(ClockSettings(language = tag))
            val act = launchMain()
            for (tabTag in listOf("tab_timer", "tab_settings")) {
                clickTag(act.window.decorView, tabTag)
                val texts = ArrayList<String>()
                collectTexts(act.window.decorView, texts)
                assertTrue("$tag $tabTag has texts", texts.size > 5)
                assertTrue("$tag $tabTag no blank", texts.none { it.isBlank() })
            }
            runCatching { act.finish() }
        }
    }
}
