package com.jootaanim.bigclock

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatTextView
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.widget.TextViewCompat
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import java.time.LocalDateTime
import java.util.Locale

class MainActivity : AppCompatActivity() {

    internal lateinit var store: SettingsStore
    internal var settings: ClockSettings = ClockSettings()
    internal var tab: Int = TAB_CLOCK
    internal var isFullscreen: Boolean = false
    internal var bannerLoaded: Boolean = false

    internal lateinit var root: LinearLayout
    internal lateinit var pageHost: FrameLayout
    internal lateinit var bannerSlot: FrameLayout
    internal lateinit var bannerAdContainer: FrameLayout
    internal lateinit var bannerTopLine: View
    internal lateinit var tabBar: LinearLayout
    internal var bannerAdView: AdView? = null
    internal val tabViews = ArrayList<TextView>()

    // 시계 탭 뷰 참조(매 초 갱신)
    internal var headerRow: LinearLayout? = null
    internal var clockArea: LinearLayout? = null
    internal var clockDate: TextView? = null
    internal var clockAmPm: TextView? = null
    internal var clockTime: TextView? = null
    internal var clockSeconds: TextView? = null
    internal var analogClock: AnalogClockView? = null
    internal var clockControls: LinearLayout? = null

    // 타이머 탭 뷰 참조
    internal var timerTime: TextView? = null
    internal var timerStatus: TextView? = null
    internal var timerPrimary: TextView? = null

    // 타이머 엔진 — 시간 공급자는 테스트에서 바꿔 끼울 수 있다.
    internal var timerNow: () -> Long = { SystemClock.elapsedRealtime() }
    internal lateinit var timerEngine: CountdownTimerEngine
    internal var timerAlertShown: Boolean = false

    // 음성 안내 — 테스트에서 delegate 로 대체한다.
    internal var ttsDelegate: ((String, Locale) -> Unit)? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeech: String? = null

    private var insetTop = 0
    private var insetBottom = 0

    private val handler = Handler(Looper.getMainLooper())

    private val clockTicker = object : Runnable {
        override fun run() {
            refreshClock()
            handler.postDelayed(this, CLOCK_TICK_MS)
        }
    }

    private val timerTicker = object : Runnable {
        override fun run() {
            val snap = timerEngine.tick()
            if (snap.finished) {
                if (!timerAlertShown) {
                    timerAlertShown = true
                    onTimerFinished()
                }
                updateTimerUi()
                return
            }
            updateTimerUi()
            if (snap.running) handler.postDelayed(this, TIMER_TICK_MS)
        }
    }

    /** 앱 언어·글자 크기 설정을 attachBaseContext 단계에서 바로 적용한다. */
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(wrapConfig(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLocale.attach(resources)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        store = SettingsStore(this)
        settings = store.load()

        timerEngine = CountdownTimerEngine { timerNow() }
        timerEngine.set(SettingsStore.DEFAULT_TIMER_MS)

        savedInstanceState?.let { st ->
            tab = st.getInt("tab", TAB_CLOCK).coerceIn(0, TAB_SETTINGS)
            isFullscreen = st.getBoolean("fullscreen", false) && tab == TAB_CLOCK
        }

        setContentView(buildRoot())
        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
            )
            insetTop = bars.top
            insetBottom = bars.bottom
            applyInsetsPadding()
            insets
        }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isFullscreen) changeFullscreen(false) else finish()
            }
        })

        applyWindowSettings()
        render()
        setupBanner()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("tab", tab)
        outState.putBoolean("fullscreen", isFullscreen)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        render()
    }

    override fun onResume() {
        super.onResume()
        applyWindowSettings()
        refreshClock()
        startClockTicker()
        if (tab == TAB_TIMER) {
            val snap = timerEngine.tick()
            if (snap.finished && !timerAlertShown) {
                timerAlertShown = true
                onTimerFinished()
            }
            updateTimerUi()
            if (snap.running) startTimerTicker()
        }
        if (bannerLoaded && !(isFullscreen && tab == TAB_CLOCK)) bannerAdView?.resume()
    }

    override fun onPause() {
        stopClockTicker()
        stopTimerTicker()
        bannerAdView?.pause()
        super.onPause()
    }

    override fun onDestroy() {
        stopClockTicker()
        stopTimerTicker()
        try {
            tts?.shutdown()
        } catch (_: Throwable) {
        }
        tts = null
        bannerAdView?.destroy()
        bannerAdView = null
        super.onDestroy()
    }

    // ───────────────────────── 테마 · 화면 설정 ─────────────────────────

    internal fun palette(): ThemePalette = AppThemes.byId(settings.themeId)

    internal fun updateSettings(next: ClockSettings) {
        val prev = settings
        if (next == prev) return
        settings = next
        store.save(settings)
        applyWindowSettings()
        applyChrome()
        if (prev.themeId != next.themeId) {
            render()
            return
        }
        if (tab == TAB_CLOCK) refreshClock()
    }

    /** 야간 밝기 슬라이더 — 화면을 다시 그리지 않고 밝기만 바로 바꾸고 저장한다. */
    internal fun setBrightness(percent: Int) {
        val clamped = percent.coerceIn(SettingsStore.MIN_BRIGHTNESS, 100)
        if (settings.brightnessPercent == clamped) return
        settings = settings.copy(brightnessPercent = clamped)
        store.save(settings)
        applyWindowSettings()
    }

    /** 글자 크기 변경 — 글꼴 배율은 컨텍스트에 적용되므로 화면을 다시 만든다. */
    internal fun changeFontSize(step: Int) {
        val clamped = step.coerceIn(0, 2)
        if (settings.fontSizeStep == clamped) return
        updateSettings(settings.copy(fontSizeStep = clamped))
        recreateSafely()
    }

    internal fun currentLanguageTag(): String = settings.language

    internal fun applyLanguage(tag: String) {
        if (tag == settings.language) return
        updateSettings(settings.copy(language = tag))
        recreateSafely()
    }

    private fun recreateSafely() {
        try {
            recreate()
        } catch (_: Throwable) {
            render()
        }
    }

    /** 화면 항상 켜짐 + 야간 밝기(10%~100%)를 현재 창에 적용한다. */
    internal fun applyWindowSettings() {
        try {
            val percent = settings.brightnessPercent.coerceIn(SettingsStore.MIN_BRIGHTNESS, 100)
            val lp = window.attributes
            lp.screenBrightness = percent / 100f
            window.attributes = lp
            if (settings.keepScreenOn) {
                window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 탭 · 렌더 ─────────────────────────

    internal fun selectTab(index: Int) {
        val next = index.coerceIn(0, TAB_SETTINGS)
        if (tab == next) return
        if (isFullscreen) {
            isFullscreen = false
        }
        tab = next
        render()
        if (tab == TAB_TIMER) {
            updateTimerUi()
            if (timerEngine.running) startTimerTicker()
        }
    }

    internal fun render() {
        if (!::pageHost.isInitialized) return
        applyChrome()
        pageHost.removeAllViews()
        headerRow = null
        clockArea = null
        clockDate = null
        clockAmPm = null
        clockTime = null
        clockSeconds = null
        analogClock = null
        clockControls = null
        timerTime = null
        timerStatus = null
        timerPrimary = null

        val content: View = when (tab) {
            TAB_CLOCK -> buildClockScreen()
            TAB_TIMER -> wrapScroll(buildTimerScreen())
            else -> wrapScroll(buildSettingsScreen())
        }
        pageHost.addView(content, FrameLayout.LayoutParams(MATCH, MATCH))
        when (tab) {
            TAB_CLOCK -> refreshClock()
            TAB_TIMER -> updateTimerUi()
        }
        updateTabBar()
        applyFullscreenState()
    }

    private fun wrapScroll(content: View): View {
        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_IF_CONTENT_SCROLLS
            tag = "page_scroll"
        }
        scroll.addView(content, FrameLayout.LayoutParams(MATCH, WRAP))
        return scroll
    }

    private fun updateTabBar() {
        val p = palette()
        for ((i, v) in tabViews.withIndex()) {
            val selected = i == tab
            v.setTextColor(if (selected) p.accent else p.textSecondary)
            v.typeface = if (selected) boldTypeface() else mediumTypeface()
            v.background = if (selected) rounded(p.accentSoft, 18f) else rounded(0x00000000, 18f)
        }
    }

    internal fun applyChrome() {
        val p = palette()
        root.setBackgroundColor(p.bg)
        pageHost.setBackgroundColor(p.bg)
        bannerSlot.setBackgroundColor(p.bgAlt)
        bannerTopLine.setBackgroundColor(p.divider)
        tabBar.background = rounded(p.bgAlt, 22f, 1f, p.divider)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.isAppearanceLightStatusBars = !p.isDark
        controller.isAppearanceLightNavigationBars = !p.isDark
        updateTabBar()
    }

    // ───────────────────────── 풀스크린 ─────────────────────────

    internal fun toggleFullscreen() {
        if (tab != TAB_CLOCK) return
        changeFullscreen(!isFullscreen)
    }

    internal fun changeFullscreen(on: Boolean) {
        val target = on && tab == TAB_CLOCK
        if (isFullscreen == target) return
        isFullscreen = target
        applyFullscreenState()
    }

    internal fun applyFullscreenState() {
        if (!::tabBar.isInitialized) return
        val on = isFullscreen && tab == TAB_CLOCK
        headerRow?.visibility = if (on) View.GONE else View.VISIBLE
        clockControls?.visibility = if (on) View.GONE else View.VISIBLE
        tabBar.visibility = if (on) View.GONE else View.VISIBLE
        bannerSlot.visibility = if (on || !bannerLoaded) View.GONE else View.VISIBLE
        applyInsetsPadding()
        try {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (on) {
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        } catch (_: Throwable) {
        }
        if (on) {
            bannerAdView?.pause()
        } else if (bannerLoaded) {
            bannerAdView?.resume()
        }
    }

    private fun applyInsetsPadding() {
        if (!::root.isInitialized) return
        val on = isFullscreen && tab == TAB_CLOCK
        root.setPadding(0, if (on) 0 else insetTop, 0, if (on) 0 else insetBottom)
    }

    // ───────────────────────── 시계 갱신 ─────────────────────────

    internal fun refreshClock() {
        if (tab != TAB_CLOCK) return
        val now = AppClock.now()
        val dateText = Formats.fullDate(now.toLocalDate())
        val display = ClockLogic.format(
            hour24 = now.hour,
            minute = now.minute,
            second = now.second,
            use24Hour = settings.use24Hour,
            showSeconds = settings.showSeconds,
            amLabel = getString(R.string.am),
            pmLabel = getString(R.string.pm),
        )
        clockDate?.let { tv ->
            tv.text = dateText
            tv.visibility = if (settings.showDate) View.VISIBLE else View.GONE
        }
        clockAmPm?.let { tv ->
            tv.text = display.amPmText
            tv.visibility = if (settings.use24Hour) View.GONE else View.VISIBLE
        }
        clockTime?.text = display.timeText
        clockSeconds?.let { tv ->
            tv.text = display.secondsText
            tv.visibility = if (settings.showSeconds) View.VISIBLE else View.GONE
        }
        analogClock?.let { view ->
            view.setTime(now.hour, now.minute, now.second)
            view.contentDescription = "${getString(R.string.desc_clock_area)} $dateText ${display.timeText}${display.secondsText} ${display.amPmText}".trim()
        }
        clockArea?.let { area ->
            area.contentDescription = "${getString(R.string.desc_clock_area)} $dateText ${display.timeText}${display.secondsText} ${display.amPmText}".trim()
        }
    }

    private fun startClockTicker() {
        handler.removeCallbacks(clockTicker)
        handler.postDelayed(clockTicker, CLOCK_TICK_MS)
    }

    private fun stopClockTicker() {
        handler.removeCallbacks(clockTicker)
    }

    internal fun tickClockNow() = refreshClock()

    // ───────────────────────── 음성으로 현재 시각 읽기 (TTS) ─────────────────────────

    internal fun buildSpeechText(now: LocalDateTime = AppClock.now()): String =
        ClockLogic.speechParts(
            hour24 = now.hour,
            minute = now.minute,
            amSpeech = getString(R.string.am_speech),
            pmSpeech = getString(R.string.pm_speech),
            format = getString(R.string.tts_time_format),
        )

    internal fun speakTime() {
        val text = buildSpeechText()
        val locale = AppLocale.locale()
        ttsDelegate?.let {
            it(text, locale)
            return
        }
        try {
            if (tts == null) {
                tts = TextToSpeech(this) { status ->
                    ttsReady = status == TextToSpeech.SUCCESS
                    if (ttsReady) {
                        try {
                            tts?.language = AppLocale.locale()
                        } catch (_: Throwable) {
                        }
                        pendingSpeech?.let { pending ->
                            try {
                                tts?.speak(pending, TextToSpeech.QUEUE_FLUSH, null, "big_clock_time")
                            } catch (_: Throwable) {
                            }
                        }
                        pendingSpeech = null
                    } else {
                        toast(getString(R.string.tts_unavailable))
                    }
                }
            }
            if (ttsReady) {
                try {
                    tts?.language = locale
                    tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "big_clock_time")
                } catch (_: Throwable) {
                    toast(getString(R.string.tts_unavailable))
                }
            } else {
                pendingSpeech = text
            }
        } catch (_: Throwable) {
            toast(getString(R.string.tts_unavailable))
        }
    }

    // ───────────────────────── 타이머 ─────────────────────────

    internal fun setTimerDuration(durationMs: Long) {
        stopTimerTicker()
        timerEngine.set(durationMs.coerceAtLeast(0L))
        timerAlertShown = false
        updateTimerUi()
    }

    internal fun onTimerPrimaryClick() {
        if (timerEngine.running) {
            timerEngine.pause()
            stopTimerTicker()
            updateTimerUi()
            return
        }
        if (timerEngine.totalMs <= 0L) return
        if (timerEngine.finished || timerEngine.remainingMs <= 0L) {
            timerAlertShown = false
        }
        if (timerEngine.start()) {
            updateTimerUi()
            startTimerTicker()
        }
    }

    internal fun resetTimer() {
        stopTimerTicker()
        timerEngine.reset()
        timerAlertShown = false
        updateTimerUi()
    }

    internal fun updateTimerUi() {
        if (tab != TAB_TIMER) return
        val p = palette()
        val snap = timerEngine.snapshot()
        timerTime?.let { tv ->
            tv.text = TimerFormat.format(snap.remainingMs)
            tv.setTextColor(if (snap.finished) p.accent else p.text)
        }
        timerPrimary?.text = when {
            snap.running -> getString(R.string.timer_pause)
            !snap.finished && snap.remainingMs > 0L && snap.remainingMs < snap.totalMs ->
                getString(R.string.timer_resume)
            else -> getString(R.string.timer_start)
        }
        timerStatus?.let { tv ->
            when {
                snap.finished -> {
                    tv.text = getString(R.string.timer_finished)
                    tv.visibility = View.VISIBLE
                }
                timerEngine.isFresh() -> {
                    tv.text = getString(R.string.timer_ready)
                    tv.visibility = View.VISIBLE
                }
                else -> tv.visibility = View.GONE
            }
        }
    }

    private fun startTimerTicker() {
        handler.removeCallbacks(timerTicker)
        handler.postDelayed(timerTicker, TIMER_TICK_MS)
    }

    private fun stopTimerTicker() {
        handler.removeCallbacks(timerTicker)
    }

    private fun onTimerFinished() {
        vibrateOnFinish()
        playFinishSound()
    }

    private fun vibrateOnFinish() {
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator != null && vibrator.hasVibrator()) {
                vibrator.vibrate(
                    VibrationEffect.createWaveform(longArrayOf(0L, 500L, 200L, 500L, 200L, 800L), -1)
                )
            }
        } catch (_: Throwable) {
        }
    }

    private fun playFinishSound() {
        try {
            val uri = android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM)
                ?: android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_NOTIFICATION)
            if (uri != null) {
                android.media.RingtoneManager.getRingtone(this, uri)?.play()
            }
        } catch (_: Throwable) {
        }
    }

    // ───────────────────────── 앱 공유 · 개발자의 다른 앱 보기 (가이드 14번) ─────────────────────────

    /** ‘앱 공유하기’ — 앱 이름·간단 소개·Play 스토어 링크를 담은 공유 인텐트. */
    internal fun buildShareAppIntent(): Intent {
        val text = getString(
            R.string.share_app_message,
            getString(R.string.app_name),
            getString(R.string.share_app_tagline),
            getString(R.string.play_store_url),
        )
        return Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.app_name))
            putExtra(Intent.EXTRA_TEXT, text)
        }
    }

    /** ‘앱 공유하기’ — 시스템 공유 시트를 연다. 공유할 앱이 없으면 안내만 띄운다. */
    internal fun shareApp() {
        try {
            startActivity(Intent.createChooser(buildShareAppIntent(), getString(R.string.share_app_chooser_title)))
        } catch (_: ActivityNotFoundException) {
            toast(getString(R.string.toast_share_app_failed))
        }
    }

    /** ‘개발자의 다른 앱 보기’ — 개발자 페이지를 브라우저로 여는 인텐트. */
    internal fun buildMoreAppsIntent(): Intent =
        Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.dev_page_url)))

    /** ‘개발자의 다른 앱 보기’ — 브라우저가 없으면 안내만 띄운다. */
    internal fun openMoreApps() {
        try {
            startActivity(buildMoreAppsIntent())
        } catch (_: ActivityNotFoundException) {
            toast(getString(R.string.toast_cant_open_browser))
        }
    }

    // ───────────────────────── 문의 · 정보 ─────────────────────────

    internal fun openUrl(url: String) {
        val uri = Uri.parse(url)
        try {
            CustomTabsIntent.Builder().build().launchUrl(this, uri)
        } catch (_: Throwable) {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, uri))
            } catch (_: Throwable) {
                toast(getString(R.string.toast_cant_open_browser))
            }
        }
    }

    internal fun openPrivacyPolicy() = openUrl(getString(R.string.privacy_policy_url))

    internal fun openContactPage() = openUrl(getString(R.string.contact_page_url))

    internal fun openEmailClient() {
        val email = getString(R.string.contact_email)
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$email"))
        try {
            startActivity(intent)
        } catch (_: Throwable) {
            toast(getString(R.string.toast_cant_open_browser))
        }
    }

    internal fun copyEmailToClipboard() {
        try {
            val email = getString(R.string.contact_email)
            val cm = getSystemService(ClipboardManager::class.java)
            cm?.setPrimaryClip(ClipData.newPlainText("email", email))
            toast(getString(R.string.contact_copy_done))
        } catch (_: Throwable) {
            toast(getString(R.string.contact_copy_failed))
        }
    }

    internal fun toast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    // ───────────────────────── 하단 광고 (Google AdMob) ─────────────────────────

    /**
     * 가이드 13번 — 18세 이상 성인 광고 제외.
     * 모든 광고 요청의 최대 광고 콘텐츠 등급을 전체이용가(`MAX_AD_CONTENT_RATING_G`)로 잠근다.
     * 반드시 `MobileAds.initialize(...)` 호출 ‘직전’에 전역으로 설정한다.
     */
    internal fun adRequestConfiguration(): RequestConfiguration =
        RequestConfiguration.Builder()
            .setMaxAdContentRating(RequestConfiguration.MAX_AD_CONTENT_RATING_G)
            .build()

    private fun setupBanner() {
        if (isTestEnvironment()) return
        try {
            // 가이드 13번 — initialize 직전에 전역 RequestConfiguration(G 등급 상한)을 적용한다.
            MobileAds.setRequestConfiguration(adRequestConfiguration())
            MobileAds.initialize(this) {}
            val widthDp = resources.configuration.screenWidthDp
            val adView = AdView(this).apply {
                adUnitId = getString(R.string.admob_banner_unit_id)
                setAdSize(
                    if (widthDp > 0) AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(this@MainActivity, widthDp)
                    else AdSize.BANNER
                )
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        bannerLoaded = true
                        if (!(isFullscreen && tab == TAB_CLOCK)) bannerSlot.visibility = View.VISIBLE
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        bannerLoaded = false
                        bannerSlot.visibility = View.GONE
                    }
                }
            }
            bannerAdContainer.addView(
                adView,
                FrameLayout.LayoutParams(WRAP, WRAP).apply { gravity = Gravity.CENTER }
            )
            bannerAdView = adView
            adView.loadAd(AdRequest.Builder().build())
        } catch (_: Throwable) {
            bannerSlot.visibility = View.GONE
        }
    }

    /** Robolectric 같은 테스트 환경인지 — 테스트에서는 광고 SDK를 초기화하지 않는다. */
    private fun isTestEnvironment(): Boolean =
        Build.FINGERPRINT.contains("robolectric", ignoreCase = true) ||
            Build.MODEL.contains("robolectric", ignoreCase = true)

    /** 테스트용 — 실제 AdView 없이 배너 슬롯을 모의 높이로 펼쳐 비겹침 레이아웃을 검증한다. */
    internal fun showMockBanner(heightDp: Int) {
        bannerLoaded = true
        bannerAdContainer.removeAllViews()
        val mock = View(this).apply {
            tag = "mock_banner"
            layoutParams = FrameLayout.LayoutParams(MATCH, dp(heightDp.toFloat()))
        }
        bannerAdContainer.addView(mock)
        bannerSlot.visibility = if (isFullscreen && tab == TAB_CLOCK) View.GONE else View.VISIBLE
    }

    // ───────────────────────── 기본 레이아웃 ─────────────────────────

    private fun buildRoot(): View {
        // 세로 3단 구조 — [본문(weight 1)] / [배너 슬롯] / [하단 탭바]
        // 각자 전용 줄을 차지하므로 배너가 떠 있거나 닫혀도(GONE) 본문·버튼을 가리지 않는다.
        val p = palette()
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(p.bg)
            tag = "root_column"
        }

        pageHost = FrameLayout(this).apply {
            tag = "page_host"
            setBackgroundColor(p.bg)
        }
        root.addView(pageHost, LinearLayout.LayoutParams(MATCH, 0).apply { weight = 1f })

        bannerSlot = FrameLayout(this).apply {
            visibility = View.GONE
            setBackgroundColor(p.bgAlt)
            tag = "banner_slot"
        }
        root.addView(bannerSlot, LinearLayout.LayoutParams(MATCH, WRAP))

        bannerTopLine = View(this).apply {
            setBackgroundColor(p.divider)
            tag = "banner_top_line"
        }
        bannerSlot.addView(bannerTopLine, FrameLayout.LayoutParams(MATCH, dp(1f)).apply { gravity = Gravity.TOP })

        bannerAdContainer = FrameLayout(this).apply {
            setPadding(0, dp(4f), 0, dp(2f))
            tag = "banner_ad_container"
        }
        bannerSlot.addView(
            bannerAdContainer,
            FrameLayout.LayoutParams(MATCH, WRAP).apply { topMargin = dp(1f) }
        )

        tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(p.bgAlt, 22f, 1f, p.divider)
            elevation = dp(8f).toFloat()
            clipToOutline = true
            setPadding(dp(6f), 0, dp(6f), 0)
            tag = "tab_bar"
        }
        root.addView(
            tabBar,
            LinearLayout.LayoutParams(MATCH, dp(60f)).apply {
                setMargins(dp(16f), dp(6f), dp(16f), dp(10f))
            }
        )

        val entries = listOf(
            R.string.tab_clock to "tab_clock",
            R.string.tab_timer to "tab_timer",
            R.string.tab_settings to "tab_settings",
        )
        for ((i, entry) in entries.withIndex()) {
            val tv = TextView(this).apply {
                text = getString(entry.first)
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                typeface = mediumTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                tag = entry.second
                contentDescription = getString(entry.first)
                layoutParams = LinearLayout.LayoutParams(0, dp(52f), 1f).apply {
                    topMargin = dp(4f)
                    bottomMargin = dp(4f)
                }
                setOnClickListener { selectTab(i) }
            }
            tabViews.add(tv)
            tabBar.addView(tv)
        }
        return root
    }

    /**
     * 상단 헤더 — 제목만 둔다.
     * 가이드 15번 — 오른쪽 위 ⓘ(정보) · 문의 버튼은 두지 않는다(문의하기는 설정 탭에서 연다).
     */
    internal fun buildHeader(title: String): LinearLayout {
        val p = palette()
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = dp(52f)
            setPadding(dp(6f), dp(2f), dp(2f), dp(2f))
            tag = "header"
        }
        row.addView(
            styledText(title, 18f, p.text, bold = true).apply { tag = "header_title" },
            LinearLayout.LayoutParams(WRAP, WRAP),
        )
        return row
    }

    companion object {
        const val TAB_CLOCK = 0
        const val TAB_TIMER = 1
        const val TAB_SETTINGS = 2

        const val CLOCK_TICK_MS = 1_000L
        const val TIMER_TICK_MS = 200L

        const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
        const val WRAP = ViewGroup.LayoutParams.WRAP_CONTENT

        /** 언어 선택지 — "" 은 시스템 기본. */
        val LANGUAGE_TAGS = listOf("", "ko", "en", "ja", "zh-TW", "es", "pt-BR", "de", "fr", "id", "vi")

        /** 저장된 앱 언어·글자 크기 설정을 리소스 컨텍스트에 적용한다. */
        fun wrapConfig(base: Context): Context {
            val tag = SettingsStore.readLanguage(base)
            val step = SettingsStore.readFontStep(base)
            val config = Configuration(base.resources.configuration)
            if (tag.isNotEmpty()) {
                val locale = Locale.forLanguageTag(tag)
                config.setLocale(locale)
                config.setLayoutDirection(locale)
            }
            config.fontScale = 1f + step * 0.15f
            return base.createConfigurationContext(config)
        }
    }
}
