package com.harf.keyboard

import android.annotation.SuppressLint
import android.app.Activity
import android.app.KeyguardManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.net.Uri
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.webkit.JavascriptInterface
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.AuthorizationResult
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.common.api.Scope
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.IOException

/** تطبيق حرف: الرئيسية، الإعدادات، المطور (الواجهة في assets/app.html). */
class MainActivity : Activity() {

    private lateinit var web: WebView
    private var pendingBackup = ""
    private var previewOverlay: TranslateOverlay? = null
    private val REQ_EXPORT = 71
    private val REQ_IMPORT = 72
    private val REQ_IMAGE = 73
    private val REQ_AUTO = 74
    private val REQ_VAULT = 75
    @Volatile private var vaultAuthBusy = false
    private val REQ_DRIVE = 76
    private var driveAction = ""
    private var fileCb: ValueCallback<Array<Uri>>? = null
    private var pendingPage: String? = null
    private var pageLoaded = false
    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())
    @Volatile private var previewSoundPool: SoundPool? = null
    private val previewSoundIds = mutableMapOf<String, Int>()
    private val previewLoadedIds = java.util.Collections.synchronizedSet(mutableSetOf<Int>())
    private val previewLoadedStyles = java.util.Collections.synchronizedSet(mutableSetOf<String>())

    private fun ensurePreviewStyle(pool: SoundPool, style: String) {
        val safeStyle = KeySounds.style(style)
        if (!previewLoadedStyles.add(safeStyle)) return
        for (kind in KeySounds.KINDS) {
            try { assets.openFd(KeySounds.asset(safeStyle, kind)).use { fd -> previewSoundIds["$safeStyle:$kind"] = pool.load(fd, 1) } }
            catch (_: Exception) { }
        }
    }

    private fun initPreviewSounds() {
        if (previewSoundPool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attrs).build()
        pool.setOnLoadCompleteListener { _, id, status -> if (status == 0) previewLoadedIds.add(id) }
        previewSoundPool = pool
        for (style in KeySounds.STYLES) ensurePreviewStyle(pool, style)
    }

    private fun playPreviewSound(kind: String, style: String, volume: Int, attempt: Int = 0) {
        if (volume <= 0 || style == "silent") return
        if (previewSoundPool == null) initPreviewSounds()
        val pool = previewSoundPool ?: return
        val safeStyle = KeySounds.style(style)
        val safeKind = KeySounds.kind(kind)
        ensurePreviewStyle(pool, safeStyle)
        val id = previewSoundIds["$safeStyle:$safeKind"] ?: return
        if (!previewLoadedIds.contains(id)) {
            // SoundPool loads asynchronously; retry for a short window so an early preview tap is not lost.
            if (attempt < 5) mainHandler.postDelayed({ playPreviewSound(safeKind, safeStyle, volume, attempt + 1) }, 100L)
            return
        }
        val gain = (volume.coerceIn(0, 100) / 100f)
        try { pool.play(id, gain, gain, 1, 0, 1f) } catch (_: Exception) { }
    }

    /** يفتح صفحة داخل التطبيق (مثلاً «الاختصارات») عند الطلب من لوحة المفاتيح. */
    private fun pageFromIntent(i: Intent?) {
        val p = i?.getStringExtra("page") ?: return
        if (!Regex("[a-z]{1,20}").matches(p)) return
        pendingPage = p
        flushPage()
    }

    private fun flushPage() {
        val p = pendingPage ?: return
        if (!pageLoaded) return
        pendingPage = null
        web.evaluateJavascript("window.app && app.open && app.open(${jsq(p)})", null)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pageFromIntent(intent)
    }

    private fun jsq(s: String): String =
        JSONObject.quote(s).replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ_IMAGE) {
            val cb = fileCb
            fileCb = null
            val res: Array<Uri>? = if (resultCode == RESULT_OK) {
                WebChromeClient.FileChooserParams.parseResult(resultCode, data)
            } else null
            cb?.onReceiveValue(res)
            return
        }
        if (requestCode == REQ_VAULT) {
            vaultAuthBusy = false
            val ok = resultCode == RESULT_OK
            if (ok) VaultGate.mark()
            web.evaluateJavascript("window.app && app.vaultUnlocked($ok)", null)
            return
        }
        if (requestCode == REQ_DRIVE) {
            val action = driveAction
            if (resultCode != RESULT_OK) { driveReport(action, false, "cancel"); return }
            if (data == null) { driveReport(action, false, "err"); return }
            try {
                val r = Identity.getAuthorizationClient(this).getAuthorizationResultFromIntent(data)
                driveGotToken(action, r)
            } catch (e: Exception) { driveFail(action, e) }
            return
        }
        val uri = data?.data
        if (requestCode == REQ_EXPORT) {
            var ok = false
            if (resultCode == RESULT_OK && uri != null) {
                try {
                    contentResolver.openOutputStream(uri, "wt")?.use { it.write(pendingBackup.toByteArray(Charsets.UTF_8)) }
                    ok = true
                } catch (e: Exception) { }
            }
            pendingBackup = ""
            web.evaluateJavascript("window.app && app.exported($ok)", null)
        } else if (requestCode == REQ_IMPORT) {
            if (resultCode != RESULT_OK || uri == null) return
            try {
                val buf = ByteArrayOutputStream()
                contentResolver.openInputStream(uri)?.use { ins ->
                    val b = ByteArray(8192)
                    while (true) {
                        val n = ins.read(b)
                        if (n < 0) break
                        buf.write(b, 0, n)
                        if (buf.size() > 6_000_000) throw Exception("big")
                    }
                }
                web.evaluateJavascript("window.app && app.imported(${jsq(buf.toString("UTF-8"))})", null)
            } catch (e: Exception) {
                web.evaluateJavascript("window.app && app.imported(null)", null)
            }
        } else if (requestCode == REQ_AUTO) {
            if (resultCode == RESULT_OK && uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                } catch (e: Exception) { }
                val cfg = JSONObject()
                cfg.put(AutoBackup.K_URI, uri.toString())
                cfg.put(AutoBackup.K_ON, true)
                cfg.put(AutoBackup.K_AT, 0L)
                cfg.put(AutoBackup.K_ERR, "")
                Prefs.merge(this, cfg.toString())
                Thread {
                    val r = AutoBackup.runNow(applicationContext)
                    runOnUiThread { web.evaluateJavascript("window.app && app.autoDone($r)", null) }
                }.start()
            } else {
                web.evaluateJavascript("window.app && app.autoDone(null)", null)
            }
        }
    }

    // ---- Google Drive ----
    private fun driveReport(action: String, ok: Boolean, msg: String) {
        runOnUiThread {
            web.evaluateJavascript("window.app && app.driveDone(${jsq(action)}, $ok, ${jsq(msg)})", null)
        }
    }

    private fun driveFail(action: String, e: Throwable?) {
        val code = when {
            e is ApiException && (e.statusCode == 16 || e.statusCode == 12501) -> "cancel"
            e is ApiException && (e.statusCode == 10 || e.statusCode == 12500) -> "config"
            e is ApiException && e.statusCode == 7 -> "net"
            e is DriveBackup.DriveException && (e.code == 401) -> "auth"
            e is DriveBackup.DriveException && e.code == 403 -> "api"
            e is IOException && e !is DriveBackup.DriveException -> "net"
            else -> "err"
        }
        driveReport(action, false, code)
    }

    /** يطلب إذن Drive (appDataFolder فقط). إن كان ممنوحاً مسبقاً يرجع الرمز مباشرة بلا شاشة. */
    private fun driveAuth(action: String) {
        driveAction = action
        try {
            val req = AuthorizationRequest.builder()
                .setRequestedScopes(listOf(Scope(DriveBackup.SCOPE)))
                .build()
            Identity.getAuthorizationClient(this).authorize(req)
                .addOnSuccessListener { r ->
                    if (r.hasResolution()) {
                        try {
                            val sender = r.pendingIntent?.intentSender
                            if (sender == null) { driveReport(action, false, "err"); return@addOnSuccessListener }
                            @Suppress("DEPRECATION")
                            startIntentSenderForResult(sender, REQ_DRIVE, null, 0, 0, 0)
                        } catch (e: Exception) { driveFail(action, e) }
                    } else {
                        driveGotToken(action, r)
                    }
                }
                .addOnFailureListener { e -> driveFail(action, e) }
        } catch (e: Exception) {
            driveFail(action, e)
        }
    }

    private fun driveGotToken(action: String, r: AuthorizationResult) {
        val token = r.accessToken
        if (token.isNullOrEmpty()) { driveReport(action, false, "err"); return }
        val email = try { r.toGoogleSignInAccount()?.email } catch (e: Exception) { null }
        val app = applicationContext
        Thread {
            try {
                when (action) {
                    "login" -> {
                        DriveBackup.link(app, email)
                        DriveBackup.setAt(app, DriveBackup.latestAt(token))
                        driveReport(action, true, "")
                    }
                    "backup" -> {
                        val cur = JSONObject(Prefs.load(app))
                        val at = DriveBackup.upload(token, AutoBackup.envelope(app, cur, false))
                        DriveBackup.setAt(app, at)
                        driveReport(action, true, "")
                    }
                    "restore" -> {
                        val text = DriveBackup.download(token)
                        if (text == null) {
                            driveReport(action, false, "none")
                        } else {
                            runOnUiThread {
                                web.evaluateJavascript("window.app && app.imported(${jsq(text)})", null)
                            }
                            driveReport(action, true, "")
                        }
                    }
                    else -> { }
                }
            } catch (e: Exception) {
                driveFail(action, e)
            }
        }.start()
    }

    /** يطلب تأكيد الهوية (بصمة/وجه/رمز القفل) قبل فتح الخزنة. */
    private fun startVaultAuth() {
        try {
            val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
            val en = Prefs.isEnglish(this)
            val i: Intent? = if (km.isDeviceSecure) {
                km.createConfirmDeviceCredentialIntent(
                    if (en) "Passwords" else "كلمات المرور",
                    if (en) "Verify your identity with biometrics or device PIN to unlock your vault"
                    else "أكّد هويتك ببصمتك أو رمز الهاتف لفتح المحفظة"
                )
            } else null
            if (i == null) {
                VaultGate.mark()
                web.evaluateJavascript("window.app && app.vaultUnlocked(true)", null)
                return
            }
            vaultAuthBusy = true
            @Suppress("DEPRECATION")
            startActivityForResult(i, REQ_VAULT)
        } catch (e: Exception) {
            vaultAuthBusy = false
            web.evaluateJavascript("window.app && app.vaultUnlocked(false)", null)
        }
    }

    override fun onStop() {
        super.onStop()
        VaultGate.lock()
        // الخروج من التطبيق يقفل المحفظة فوراً (إلا أثناء شاشة التحقق نفسها)
        if (!vaultAuthBusy) web.evaluateJavascript("window.app && app.paused && app.paused()", null)
    }

    /** هل الوضع الليلي مفعّل في النظام الآن؟ */
    private fun systemNight(): Boolean =
        (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES

    /** مظهر التطبيق المحفوظ (ليلي/نهاري/تلقائي) → هل الواجهة فاتحة؟ */
    private fun savedAppLight(): Boolean {
        val m = try { JSONObject(Prefs.load(this)).optString("appTheme", "dark") } catch (e: Exception) { "dark" }
        return m == "light" || (m == "auto" && !systemNight())
    }

    @Suppress("DEPRECATION")
    private fun applyBarIcons(light: Boolean) {
        var flags = window.decorView.systemUiVisibility
        flags = if (light) {
            flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        } else {
            flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv() and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
        }
        window.decorView.systemUiVisibility = flags
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (::web.isInitialized) {
            web.evaluateJavascript("window.app && app.sysTheme && app.sysTheme(${systemNight()})", null)
            web.evaluateJavascript("window.app && app.sysLang && app.sysLang('${Prefs.systemLang()}')", null)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initPreviewSounds()
        val lightUi = savedAppLight()
        val bg = Color.parseColor(if (lightUi) "#F2F3F7" else "#0A0B0F")
        window.statusBarColor = bg
        window.navigationBarColor = bg
        applyBarIcons(lightUi)

        web = WebView(this).apply {
            setBackgroundColor(bg)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.textZoom = 100
            isVerticalScrollBarEnabled = false
            overScrollMode = View.OVER_SCROLL_NEVER
            addJavascriptInterface(AppBridge(), "Android")
            // فتح المعرض لاختيار صورة الخلفية (input type=file داخل المحرّر)
            webChromeClient = object : WebChromeClient() {
                override fun onShowFileChooser(
                    view: WebView?,
                    callback: ValueCallback<Array<Uri>>?,
                    params: FileChooserParams?
                ): Boolean {
                    fileCb?.onReceiveValue(null)
                    fileCb = callback
                    return try {
                        // صورة أو فيديو (استوديو الملصقات يطلب الفيديو لأخذ لقطة منه)
                        val wantVideo = params?.acceptTypes?.any { it.startsWith("video") } == true
                        val i = Intent(Intent.ACTION_GET_CONTENT).apply {
                            addCategory(Intent.CATEGORY_OPENABLE)
                            type = if (wantVideo) "video/*" else "image/*"
                            // استيراد عدة ملصقات دفعة واحدة (input multiple)
                            if (params?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE)
                                putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                        }
                        @Suppress("DEPRECATION")
                        startActivityForResult(Intent.createChooser(i, null), REQ_IMAGE)
                        true
                    } catch (e: Exception) {
                        fileCb?.onReceiveValue(null)
                        fileCb = null
                        false
                    }
                }
            }
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    if (url?.startsWith("file:///android_asset/app.html") == true) {
                        pageLoaded = true
                        flushPage()
                    }
                }

                // صور «استوديو الملصقات» من مجلد التطبيق الخاص عبر رابط داخلي
                override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                    val u = request?.url ?: return null
                    return StickerStore.response(this@MainActivity, u)
                }

                @Deprecated("Deprecated in Java")
                // نسمح فقط بتحميل معاينة الكيبورد داخل محرّر الثيم، ونمنع أي تنقّل آخر
                override fun shouldOverrideUrlLoading(view: WebView?, url: String?): Boolean =
                    url?.startsWith("file:///android_asset/keyboard.html") != true
            }
            loadUrl("file:///android_asset/app.html")
        }
        setContentView(web)
        pageFromIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        web.evaluateJavascript("window.app && app.refresh()", null)
        // الرجوع للتطبيق وصفحة كلمات المرور مقفلة: يظهر طلب البصمة أو الرمز تلقائياً
        if (!vaultAuthBusy) web.evaluateJavascript("window.app && app.resumed && app.resumed()", null)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && ::web.isInitialized) {
            web.evaluateJavascript("window.app && app.refresh()", null)
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        web.evaluateJavascript("window.app ? app.back() : false") { r ->
            if (r != "true") {
                @Suppress("DEPRECATION")
                super.onBackPressed()
            }
        }
    }

    override fun onDestroy() {
        try { previewOverlay?.destroy() } catch (e: Exception) { }
        previewOverlay = null
        try { previewSoundPool?.release() } catch (_: Exception) { }
        previewSoundPool = null
        previewSoundIds.clear()
        previewLoadedIds.clear()
        previewLoadedStyles.clear()
        web.destroy()
        super.onDestroy()
    }

    private fun imm() = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    inner class AppBridge {

        @JavascriptInterface
        fun status(): String {
            val enabled = imm().enabledInputMethodList.any { it.packageName == packageName }
            val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
            val version = try {
                packageManager.getPackageInfo(packageName, 0).versionName ?: ""
            } catch (e: Exception) {
                ""
            }
            return JSONObject()
                .put("enabled", enabled)
                .put("selected", current.startsWith("$packageName/"))
                .put("version", version)
                .toString()
        }

        @JavascriptInterface
        fun openEnable() {
            runOnUiThread { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }
        }

        @JavascriptInterface
        fun openPicker() {
            runOnUiThread { imm().showInputMethodPicker() }
        }

        @JavascriptInterface
        fun loadSettings(): String = Prefs.load(this@MainActivity)

        @JavascriptInterface
        fun isNight(): Boolean = systemNight()

        @JavascriptInterface
        fun systemLang(): String = Prefs.systemLang()

        @JavascriptInterface
        fun saveSettings(json: String) = Prefs.merge(this@MainActivity, json)

        /** معاينة صوت فعلية من ملفات الصوت المحلية نفسها المستخدمة في لوحة المفاتيح. */
        @JavascriptInterface
        fun sound(kind: String, style: String, volume: Int) = playPreviewSound(kind, style, volume)

        @Suppress("DEPRECATION")
        @JavascriptInterface
        fun vibrate(ms: Int) {
            try {
                val v = if (Build.VERSION.SDK_INT >= 31)
                    (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                else getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (v != null && v.hasVibrator()) {
                    val duration = ms.coerceIn(1, 60).toLong()
                    if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE))
                    else v.vibrate(duration)
                }
            } catch (_: Exception) { }
        }

        @Suppress("DEPRECATION")
        @JavascriptInterface
        fun vibrateWithIntensity(ms: Int, intensity: Int) {
            try {
                val v = if (Build.VERSION.SDK_INT >= 31)
                    (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
                else getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                if (v != null && v.hasVibrator()) {
                    val duration = ms.coerceIn(1, 60).toLong()
                    if (Build.VERSION.SDK_INT >= 26) {
                        val amplitude = if (v.hasAmplitudeControl()) intensity.coerceIn(1, 100) * 255 / 100
                            else VibrationEffect.DEFAULT_AMPLITUDE
                        v.vibrate(VibrationEffect.createOneShot(duration, amplitude))
                    } else v.vibrate(duration)
                }
            } catch (_: Exception) { }
        }

        @JavascriptInterface
        fun share(text: String) {
            runOnUiThread {
                try {
                    val i = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, text)
                    }
                    startActivity(Intent.createChooser(i, null))
                } catch (e: Exception) { }
            }
        }

        @JavascriptInterface
        fun mail(to: String, subject: String, body: String) {
            runOnUiThread {
                try {
                    val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:")).apply {
                        putExtra(Intent.EXTRA_EMAIL, arrayOf(to))
                        putExtra(Intent.EXTRA_SUBJECT, subject)
                        putExtra(Intent.EXTRA_TEXT, body)
                    }
                    startActivity(i)
                } catch (e: Exception) { }
            }
        }

        // ---- استوديو الملصقات ----
        @JavascriptInterface
        fun stickerList(): String = try { StickerStore.list(this@MainActivity) } catch (e: Exception) { "[]" }

        /** يحفظ ملصقاً: الصورة الكاملة والمصغّرة PNG مرمّزة base64 (بلا بادئة data:). */
        @JavascriptInterface
        fun stickerSave(id: String, meta: String, fullB64: String, thumbB64: String): Boolean = try {
            val f = android.util.Base64.decode(fullB64, android.util.Base64.DEFAULT)
            val t = android.util.Base64.decode(thumbB64, android.util.Base64.DEFAULT)
            StickerStore.save(this@MainActivity, id, meta, f, t)
        } catch (e: Exception) { false }

        @JavascriptInterface
        fun stickerUpdate(id: String, patch: String): Boolean = StickerStore.update(this@MainActivity, id, patch)

        @JavascriptInterface
        fun stickerDelete(id: String): Boolean = StickerStore.delete(this@MainActivity, id)

        /** مشاركة الملصق مع أي تطبيق (واتساب، تيليجرام…) كصورة PNG. */
        @JavascriptInterface
        fun stickerShare(id: String): Boolean {
            if (!StickerStore.validId(id) || !StickerStore.full(this@MainActivity, id).exists()) return false
            runOnUiThread {
                try {
                    val uri = StickerStore.uri(id)
                    val i = Intent(Intent.ACTION_SEND).apply {
                        type = "image/png"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        clipData = ClipData.newRawUri("", uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    startActivity(Intent.createChooser(i, null))
                } catch (e: Exception) { }
            }
            return true
        }

        @JavascriptInterface
        fun copy(text: String): Boolean = try {
            (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                .setPrimaryClip(ClipData.newPlainText("tolqar", text))
            true
        } catch (e: Exception) { false }

        /** ينسخ سراً: يُعلَّم حساساً فلا يدخل سجل الحافظة، ويُمسح بعد 30 ثانية إن لم يتغيّر. */
        @JavascriptInterface
        fun copySecret(text: String): Boolean = try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = ClipData.newPlainText("tolqar", text)
            if (Build.VERSION.SDK_INT >= 26) {
                val b = android.os.PersistableBundle()
                b.putBoolean("android.content.extra.IS_SENSITIVE", true)
                clip.description.extras = b
            }
            cm.setPrimaryClip(clip)
            mainHandler.postDelayed({
                try {
                    val now = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
                    if (now == text) {
                        if (Build.VERSION.SDK_INT >= 28) cm.clearPrimaryClip()
                        else cm.setPrimaryClip(ClipData.newPlainText("", ""))
                    }
                } catch (e: Exception) { }
            }, 30_000L)
            true
        } catch (e: Exception) { false }

        @JavascriptInterface
        fun deviceInfo(): String = JSONObject()
            .put("android", Build.VERSION.RELEASE ?: "")
            .put("sdk", Build.VERSION.SDK_INT)
            .put("model", Build.MODEL ?: "")
            .put("brand", Build.MANUFACTURER ?: "")
            .toString()

        @JavascriptInterface
        fun voiceAvailable(): Boolean = try {
            packageManager.queryIntentActivities(
                Intent(android.speech.RecognizerIntent.ACTION_RECOGNIZE_SPEECH), 0
            ).isNotEmpty()
        } catch (e: Exception) { false }

        @JavascriptInterface
        fun exportBackup(json: String, name: String) {
            pendingBackup = json
            runOnUiThread {
                try {
                    val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/json"
                        putExtra(Intent.EXTRA_TITLE, name)
                    }
                    @Suppress("DEPRECATION")
                    startActivityForResult(i, REQ_EXPORT)
                } catch (e: Exception) {
                    web.evaluateJavascript("window.app && app.exported(false)", null)
                }
            }
        }

        @JavascriptInterface
        fun autoBackupPick() {
            runOnUiThread {
                try {
                    val i = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "application/json"
                        putExtra(Intent.EXTRA_TITLE, "tolqar-auto-backup.json")
                        addFlags(
                            Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                                Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                        )
                    }
                    @Suppress("DEPRECATION")
                    startActivityForResult(i, REQ_AUTO)
                } catch (e: Exception) {
                    web.evaluateJavascript("window.app && app.autoDone(null)", null)
                }
            }
        }

        @JavascriptInterface
        fun autoBackupNow() {
            Thread {
                val r = AutoBackup.runNow(applicationContext)
                runOnUiThread { web.evaluateJavascript("window.app && app.autoDone($r)", null) }
            }.start()
        }

        @JavascriptInterface
        fun autoBackupOff() {
            try {
                val u = JSONObject(Prefs.load(this@MainActivity)).optString(AutoBackup.K_URI, "")
                if (u.isNotEmpty()) {
                    contentResolver.releasePersistableUriPermission(
                        Uri.parse(u),
                        Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                    )
                }
            } catch (e: Exception) { }
            val cfg = JSONObject()
            cfg.put(AutoBackup.K_ON, false)
            cfg.put(AutoBackup.K_URI, "")
            cfg.put(AutoBackup.K_AT, 0L)
            cfg.put(AutoBackup.K_ERR, "")
            Prefs.merge(this@MainActivity, cfg.toString())
        }

        // ---- Google Drive ----
        @JavascriptInterface
        fun driveState(): String = DriveBackup.state(this@MainActivity)

        @JavascriptInterface
        fun driveLogin() { runOnUiThread { driveAuth("login") } }

        @JavascriptInterface
        fun driveBackup() { runOnUiThread { driveAuth("backup") } }

        @JavascriptInterface
        fun driveRestore() { runOnUiThread { driveAuth("restore") } }

        @JavascriptInterface
        fun driveLogout() { DriveBackup.unlink(this@MainActivity) }

        // ---- خزنة تولقار ----
        @JavascriptInterface
        fun vaultOpen(): Boolean = VaultGate.isOpen()

        @JavascriptInterface
        fun vaultSecure(): Boolean = try {
            (getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager).isDeviceSecure
        } catch (e: Exception) { true }

        @JavascriptInterface
        fun vaultUnlock() { runOnUiThread { startVaultAuth() } }

        @JavascriptInterface
        fun vaultLock() { VaultGate.lock() }

        /** يمنع لقطة الشاشة أثناء عرض الخزنة. */
        @JavascriptInterface
        fun vaultScreen(on: Boolean) {
            runOnUiThread {
                try {
                    if (on) window.addFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                    else window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_SECURE)
                } catch (e: Exception) { }
            }
        }

        @JavascriptInterface
        fun vaultLoad(): String {
            if (!VaultGate.isOpen()) return ""
            VaultGate.mark()
            return Vault.load(this@MainActivity)
        }

        @JavascriptInterface
        fun vaultSave(json: String): Boolean {
            if (!VaultGate.isOpen()) return false
            VaultGate.mark()
            return Vault.save(this@MainActivity, json)
        }

        /** نسخة احتياطية مشفّرة بكلمة سر. تتطلب أن تكون الخزنة مفتوحة. */
        @JavascriptInterface
        fun vaultExport(pass: String): String {
            if (!VaultGate.isOpen()) return ""
            VaultGate.mark()
            return Vault.exportEncrypted(this@MainActivity, pass)
        }

        @JavascriptInterface
        fun vaultImport(envelope: String, pass: String): Int {
            if (!VaultGate.isOpen()) return -3
            VaultGate.mark()
            return Vault.importEncrypted(this@MainActivity, envelope, pass)
        }

        /** رمز التحقق بخطوتين الحالي لمفتاح عنصر (تتطلب أن تكون الخزنة مفتوحة). يرجع "الرمز|الثواني المتبقية". */
        @JavascriptInterface
        fun vaultTotp(secret: String): String {
            if (!VaultGate.isOpen()) return ""
            val c = VaultTools.totp(secret)
            return if (c.isEmpty()) "" else c + "|" + VaultTools.totpLeft()
        }

        /** حالة الملء التلقائي: 0 غير مدعوم، 1 متوقف، 2 مفعّل لتطبيقنا. */
        @JavascriptInterface
        fun autofillState(): Int {
            if (Build.VERSION.SDK_INT < 26) return 0
            return try {
                val am = getSystemService(android.view.autofill.AutofillManager::class.java)
                if (am == null || !am.isAutofillSupported) 0 else if (am.hasEnabledAutofillServices()) 2 else 1
            } catch (e: Exception) { 0 }
        }

        @JavascriptInterface
        fun autofillEnable() {
            runOnUiThread {
                try {
                    startActivity(Intent(Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE, Uri.parse("package:$packageName")))
                } catch (e: Exception) {
                    try { startActivity(Intent(Settings.ACTION_SETTINGS)) } catch (_: Exception) { }
                }
            }
        }

        @JavascriptInterface
        fun loadClips(): String = ClipStore.load(this@MainActivity)

        @JavascriptInterface
        fun saveClips(json: String) = ClipStore.save(this@MainActivity, json)

        @JavascriptInterface
        fun importBackup() {
            runOnUiThread {
                try {
                    val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                        addCategory(Intent.CATEGORY_OPENABLE)
                        type = "*/*"
                        putExtra(Intent.EXTRA_MIME_TYPES, arrayOf("application/json", "text/plain", "application/octet-stream"))
                    }
                    @Suppress("DEPRECATION")
                    startActivityForResult(i, REQ_IMPORT)
                } catch (e: Exception) {
                    web.evaluateJavascript("window.app && app.imported(null)", null)
                }
            }
        }

        @JavascriptInterface
        fun overlayGranted(): Boolean = try {
            Settings.canDrawOverlays(this@MainActivity)
        } catch (e: Exception) { false }

        @JavascriptInterface
        fun openOverlaySettings() {
            runOnUiThread {
                try {
                    startActivity(
                        Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    )
                } catch (e: Exception) {
                    try {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                    } catch (e2: Exception) { }
                }
            }
        }

        /** يعرض الزر العائم الحقيقي فوق الشاشة الآن، بإعداداتك (الجانب والارتفاع والحجم)، للتجربة. */
        @JavascriptInterface
        fun previewBubble(): Boolean {
            if (!TranslateOverlay.canDraw(this@MainActivity)) return false
            runOnUiThread {
                try {
                    val ov = previewOverlay ?: TranslateOverlay(this@MainActivity) { false }.also { previewOverlay = it }
                    ov.showBubble("Hello! Can you give me a warranty on this phone?")
                } catch (e: Exception) { }
            }
            return true
        }

        @JavascriptInterface
        fun openUrl(url: String) {
            if (!url.startsWith("https://")) return
            runOnUiThread {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (e: Exception) {
                }
            }
        }

        @Suppress("DEPRECATION")
        @JavascriptInterface
        fun setBars(color: String, light: Boolean) {
            runOnUiThread {
                val c = try { Color.parseColor(color) } catch (e: Exception) { return@runOnUiThread }
                window.statusBarColor = c
                window.navigationBarColor = c
                web.setBackgroundColor(c)
                var flags = window.decorView.systemUiVisibility
                flags = if (light) {
                    flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                } else {
                    flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv() and View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
                }
                window.decorView.systemUiVisibility = flags
            }
        }
    }
}
