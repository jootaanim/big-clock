package com.jootaanim.bigclock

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

    // 인앱 결제: 광고 제거 (remove_ads, 1회성 영구 · v1.0.1)
    internal lateinit var billing: BillingManager
    internal var adsRemoved: Boolean = false
    internal var removeAdsCard: LinearLayout? = null
    internal var removeAdsBadge: TextView? = null
    internal var removeAdsSub: TextView? = null
    internal var removeAdsPriceBtn: TextView? = null
    internal var removeAdsRestoreBtn: TextView? = null
    internal var removeAdsPlayNote: TextView? = null
    internal var removeAdsStatus: TextView? = null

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
        adsRemoved = AdFreeStore.isAdFree(this)
        billing = BillingManager(this, object : BillingManager.Listener {
            override fun onBillingStateChanged(state: BillingManager.State) {
                this@MainActivity.onBillingStateChanged(state)
            }
        })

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
        if (billingEnabled()) billing.start()
    }

    /** 스토어용 빌드는 true, 광고 없는 개인용 빌드는 false로 두어 결제 UI를 분리한다. */
    internal fun billingEnabled(): Boolean = resources.getBoolean(R.bool.billing_enabled)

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
        if (!adsRemoved && bannerLoaded && !(isFullscreen && tab == TAB_CLOCK)) bannerAdView?.resume()
        // 앱으로 돌아올 때마다 Play 구매 내역을 다시 확인해 기기 변경·재설치 구매를 자동 복원한다.
        if (::billing.isInitialized && billingEnabled()) billing.onResume()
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
        if (::billing.isInitialized) billing.destroy()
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
        removeAdsCard = null
        removeAdsBadge = null
        removeAdsSub = null
        removeAdsPriceBtn = null
        removeAdsRestoreBtn = null
        removeAdsPlayNote = null
        removeAdsStatus = null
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
        bannerSlot.visibility = if (on || !bannerLoaded || adsRemoved) View.GONE else View.VISIBLE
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
        } else if (bannerLoaded && !adsRemoved) {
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

    private fun setupBanner() {
        // 광고 제거를 구매했으면(오프라인 캐시 포함) 배너를 새로 불러오지 않고 슬롯을 접는다.
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            adsRemoved = true
            bannerLoaded = false
            bannerSlot.visibility = View.GONE
            return
        }
        if (isTestEnvironment()) return
        try {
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
                        // 로드가 끝나는 사이에 광고 제거를 구매했을 수 있다 — 다시 보이지 않게 차단한다.
                        if (adsRemoved || AdFreeStore.isAdFree(this@MainActivity)) {
                            bannerLoaded = false
                            bannerSlot.visibility = View.GONE
                            return
                        }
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
        if (adsRemoved || AdFreeStore.isAdFree(this)) {
            bannerLoaded = false
            bannerSlot.visibility = View.GONE
            return
        }
        bannerLoaded = true
        bannerAdContainer.removeAllViews()
        val mock = View(this).apply {
            tag = "mock_banner"
            layoutParams = FrameLayout.LayoutParams(MATCH, dp(heightDp.toFloat()))
        }
        bannerAdContainer.addView(mock)
        bannerSlot.visibility = if (isFullscreen && tab == TAB_CLOCK) View.GONE else View.VISIBLE
    }

    // ───────────────────────── 인앱 결제: 광고 제거 (remove_ads) ─────────────────────────

    /** 설정 화면 '광고 제거' 가격 버튼 — Play 결제 화면을 연다. */
    internal fun requestRemoveAdsPurchase() {
        if (::billing.isInitialized) billing.buy(this)
    }

    /** 설정 화면 '구매 복원' 버튼 — Play 구매 내역을 다시 조회한다. */
    internal fun requestRemoveAdsRestore() {
        if (::billing.isInitialized) billing.restore()
    }

    /** BillingManager 상태가 바뀔 때마다 호출 — 구매 즉시 배너를 숨기고 설정 화면의 결제 카드를 갱신한다. */
    internal fun onBillingStateChanged(state: BillingManager.State) {
        if (state.adFree && !adsRemoved) {
            hideBannerForAdFree()
        } else if (!state.adFree && adsRemoved) {
            // 환불·취소로 Play 구매 내역이 사라진 것이 확인된 경우 — 광고를 다시 불러온다.
            adsRemoved = false
            if (bannerAdView == null) setupBanner()
            applyFullscreenState()
        }
        renderRemoveAdsCard()
        if (state.status == BillingManager.Status.PURCHASED) {
            toast(getString(R.string.remove_ads_status_purchased))
        }
    }

    /** 광고 제거 구매가 확인되면 배너 영역을 즉시 숨기고 다시 로드되지 않게 막는다. */
    private fun hideBannerForAdFree() {
        adsRemoved = true
        bannerLoaded = false
        bannerSlot.visibility = View.GONE
        val ad = bannerAdView
        if (ad != null) {
            try {
                ad.destroy()
            } catch (_: Throwable) {
                // 이미 해제된 AdView 정리는 실패해도 화면을 막지 않는다.
            }
        }
        bannerAdView = null
        try {
            bannerAdContainer.removeAllViews()
        } catch (_: Throwable) {
            // 배너 뷰 정리 실패가 화면을 막지 않는다.
        }
    }

    /** 설정 화면의 '광고 제거' 카드 상태를 갱신한다 — 구매 전에는 가격 버튼+구매 복원, 구매 후에는 완료 배지. */
    internal fun renderRemoveAdsCard() {
        val card = removeAdsCard ?: return
        if (!billingEnabled() || !::billing.isInitialized) {
            card.visibility = View.GONE
            return
        }
        val p = palette()
        val st = billing.state
        val price = st.priceText.ifBlank { AdFreeStore.DEFAULT_PRICE }
        removeAdsBadge?.visibility = if (st.adFree) View.VISIBLE else View.GONE
        removeAdsSub?.text = getString(if (st.adFree) R.string.remove_ads_done_sub else R.string.remove_ads_sub)
        removeAdsPriceBtn?.apply {
            visibility = if (st.adFree) View.GONE else View.VISIBLE
            text = getString(R.string.remove_ads_button, price)
            val enabled = st.status != BillingManager.Status.PURCHASING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        removeAdsRestoreBtn?.apply {
            val enabled = st.status != BillingManager.Status.PURCHASING && st.status != BillingManager.Status.CONNECTING
            isEnabled = enabled
            alpha = if (enabled) 1f else 0.6f
        }
        val msg = removeAdsStatusMessage(st)
        removeAdsStatus?.apply {
            visibility = if (msg == null) View.GONE else View.VISIBLE
            text = msg ?: ""
            setTextColor(when (st.status) {
                BillingManager.Status.PURCHASED,
                BillingManager.Status.RESTORED,
                BillingManager.Status.CONNECTED -> p.accent
                BillingManager.Status.CANCELED,
                BillingManager.Status.RESTORE_EMPTY,
                BillingManager.Status.UNAVAILABLE -> p.textSecondary
                BillingManager.Status.FAILED,
                BillingManager.Status.PRODUCT_UNAVAILABLE -> p.text
                else -> p.textSecondary
            })
        }
    }

    private fun removeAdsStatusMessage(st: BillingManager.State): String? = when (st.status) {
        BillingManager.Status.IDLE -> null
        BillingManager.Status.CONNECTING -> getString(R.string.remove_ads_status_connecting)
        BillingManager.Status.CONNECTED -> getString(R.string.remove_ads_status_connected)
        BillingManager.Status.UNAVAILABLE -> getString(R.string.remove_ads_status_unavailable)
        BillingManager.Status.PRODUCT_UNAVAILABLE -> getString(R.string.remove_ads_status_product_unavailable)
        BillingManager.Status.PURCHASING -> getString(R.string.remove_ads_status_purchasing)
        BillingManager.Status.PENDING -> getString(R.string.remove_ads_status_pending)
        BillingManager.Status.PURCHASED -> getString(R.string.remove_ads_status_purchased)
        BillingManager.Status.RESTORED -> getString(R.string.remove_ads_status_restored)
        BillingManager.Status.RESTORE_EMPTY -> getString(R.string.remove_ads_status_restore_empty)
        BillingManager.Status.CANCELED -> getString(R.string.remove_ads_status_canceled)
        BillingManager.Status.FAILED -> getString(R.string.remove_ads_status_failed)
        BillingManager.Status.ALREADY_OWNED -> getString(R.string.remove_ads_status_already_owned)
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

    /** 상단 헤더 — 왼쪽 제목, 오른쪽 ⓘ(앱 정보·문의) 버튼. */
    internal fun buildHeader(title: String, withInfo: Boolean = true): LinearLayout {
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
            LinearLayout.LayoutParams(0, WRAP, 1f),
        )
        if (withInfo) {
            val info = TextView(this).apply {
                text = "i"
                gravity = Gravity.CENTER
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                setTextColor(p.accent)
                typeface = boldTypeface()
                includeFontPadding = false
                isClickable = true
                isFocusable = true
                contentDescription = getString(R.string.contact_info_title)
                tag = "btn_info_header"
                background = rippleBg(p.accentSoft, 26f, p.ripple)
                minimumWidth = dp(52f)
                minimumHeight = dp(52f)
                setOnClickListener { showInfoDialog() }
            }
            row.addView(info, LinearLayout.LayoutParams(dp(52f), dp(52f)))
        }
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
