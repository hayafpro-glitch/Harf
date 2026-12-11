package com.harf.keyboard

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.text.InputType
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.content.ClipDescription
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import android.view.inputmethod.InputMethodManager
import android.webkit.JavascriptInterface
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import org.json.JSONObject
import java.text.BreakIterator
import kotlin.math.abs

/**
 * لوحة مفاتيح «حرف»: الواجهة مكتوبة بـ HTML/JS (assets/keyboard.html)
 * وهذا الملف يربطها بنظام أندرويد ويرسل الحروف للتطبيق المفتوح.
 */
class HarfIME : InputMethodService() {

    private var webView: WebView? = null
    @Volatile private var voiceSpace = true
    private var container: FrameLayout? = null
    private var pageReady = false
    private val main = Handler(Looper.getMainLooper())
    @Volatile private var soundPool: SoundPool? = null
    private val soundIds = mutableMapOf<String, Int>()
    private val loadedSoundIds = mutableSetOf<Int>()
    private val loadedStyles = mutableSetOf<String>()
    private val soundLock = Any()

    private fun ensureStyleLoaded(pool: SoundPool, style: String) {
        val safeStyle = KeySounds.style(style)
        synchronized(soundLock) {
            if (!loadedStyles.add(safeStyle)) return
        }
        for (kind in KeySounds.KINDS) {
            try {
                assets.openFd(KeySounds.asset(safeStyle, kind)).use { fd ->
                    val id = pool.load(fd, 1)
                    synchronized(soundLock) { soundIds["$safeStyle:$kind"] = id }
                }
            } catch (_: Exception) { }
        }
    }

    private fun initKeySounds() {
        if (soundPool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val pool = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attrs).build()
        pool.setOnLoadCompleteListener { _, sampleId, status ->
            if (status == 0) synchronized(soundLock) { loadedSoundIds.add(sampleId) }
        }
        soundPool = pool
        for (style in KeySounds.STYLES) ensureStyleLoaded(pool, style)
    }
    @Suppress("DEPRECATION")
    private val vibrator: Vibrator? by lazy {
        if (Build.VERSION.SDK_INT >= 31)
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        else getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
    }

    // «انسخ للترجمة»: الزر العائم ونافذة الترجمة فوق التطبيقات
    private var overlayObj: TranslateOverlay? = null
    private val overlay: TranslateOverlay
        get() = overlayObj ?: TranslateOverlay(this) { t -> insertFromOverlay(t) }.also { overlayObj = it }

    private fun insertFromOverlay(t: String): Boolean {
        val c = currentInputConnection ?: return false
        c.commitText(t, 1)
        return true
    }

    private fun currentClipText(): String = try {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this)?.toString()?.trim() ?: ""
    } catch (e: Exception) { "" }

    private fun maybeFloat(t: String) {
        if (t.length < 2 || t.length > 4000) return
        val st = try { JSONObject(Prefs.load(this)) } catch (e: Exception) { return }
        if (!st.optBoolean("trFloat", false) || st.optBoolean("incognito", false)) return
        if (!TranslateOverlay.canDraw(this)) return
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val sensitive = cm.primaryClipDescription?.extras?.getBoolean("android.content.extra.IS_SENSITIVE", false)
            if (sensitive == true) return
        } catch (e: Exception) { }
        if (isInputViewShown && currentInputEditorInfo != null) {
            val ed = try { JSONObject(editorJson()) } catch (e: Exception) { null }
            if (ed != null && (ed.optString("kind") == "password" || ed.optBoolean("noPers"))) return
        }
        overlay.showBubble(t)
    }

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        val t = currentClipText()
        val own = t.isNotEmpty() && overlay.isOwn(t)
        if (pageReady && !own) js("harf.clipChanged(true)")
        if (!own) maybeFloat(t)
    }

    override fun onCreate() {
        super.onCreate()
        try {
            (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                .addPrimaryClipChangedListener(clipListener)
        } catch (e: Exception) { }
        initKeySounds()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateInputView(): View {
        val wv = webView ?: WebView(this).also { v ->
            v.setBackgroundColor(Color.parseColor("#1B2028"))
            v.settings.javaScriptEnabled = true
            v.settings.domStorageEnabled = true
            v.settings.textZoom = 100
            v.isVerticalScrollBarEnabled = false
            v.isHorizontalScrollBarEnabled = false
            v.overScrollMode = View.OVER_SCROLL_NEVER
            v.isHapticFeedbackEnabled = false
            v.addJavascriptInterface(Bridge(), "Android")
            v.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    pageReady = true
                }

                // صور «استوديو الملصقات» من مجلد التطبيق الخاص عبر رابط داخلي
                override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                    val u = request?.url ?: return null
                    return StickerStore.response(this@HarfIME, u)
                }
            }
            v.loadUrl("file:///android_asset/keyboard.html")
            webView = v
        }
        (wv.parent as? ViewGroup)?.removeView(wv)
        val box = FrameLayout(this)
        box.addView(
            wv, FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(lastHeightCss.takeIf { it > 0 } ?: 300)
            )
        )
        container = box
        return box
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    /** يُدرج نص الإملاء الصوتي المنتظر عند عودة الحقل للتركيز. */
    private fun flushVoice() {
        val t = VoiceBus.take() ?: return
        val ic = currentInputConnection
        if (ic == null) { VoiceBus.put(t); return }
        ic.commitText(if (voiceSpace) "$t " else t, 1)
        if (pageReady) js("harf.refresh()")
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        main.postDelayed({ flushVoice() }, 250)
    }

    // الحقل قد يحمل «منطقة تأليف» (composing) من لوحة سابقة أو من المتصفح عند لمس كلمة؛
    // أي commitText بعدها يستبدل تلك الكلمة فيبدو أن الكتابة «تحذف». لذلك ننهي التأليف دائماً.
    @Volatile private var hasComposing = false

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        try { currentInputConnection?.finishComposingText() } catch (_: Exception) { }
        hasComposing = false
        if (pageReady) js("harf.start(${editorJson()})")
        main.postDelayed({ flushVoice() }, 300)
        try { AutoBackup.maybe(this) } catch (_: Exception) { }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        if (pageReady) js("harf.reset()")
    }

    override fun onUpdateSelection(
        oldSelStart: Int, oldSelEnd: Int, newSelStart: Int, newSelEnd: Int,
        candidatesStart: Int, candidatesEnd: Int
    ) {
        super.onUpdateSelection(oldSelStart, oldSelEnd, newSelStart, newSelEnd, candidatesStart, candidatesEnd)
        if (candidatesStart >= 0 && candidatesEnd >= 0 && candidatesStart != candidatesEnd) {
            hasComposing = true
            try { currentInputConnection?.finishComposingText() } catch (_: Exception) { }
        } else hasComposing = false
        if (pageReady) js("harf.refresh(${newSelStart != newSelEnd})")
    }

    override fun onDestroy() {
        try {
            (getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                .removePrimaryClipChangedListener(clipListener)
        } catch (e: Exception) { }
        overlayObj?.destroy()
        try { soundPool?.release() } catch (_: Exception) { }
        soundPool = null
        synchronized(soundLock) {
            loadedSoundIds.clear()
            loadedStyles.clear()
            soundIds.clear()
        }
        overlayObj = null
        webView?.destroy()
        webView = null
        super.onDestroy()
    }

    // ---------------------------------------------------------------- helpers

    private var lastHeightCss = 0

    private fun jsStr(s: String): String =
        JSONObject.quote(s).replace("\u2028", "\\u2028").replace("\u2029", "\\u2029")

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density + 0.5f).toInt()

    private fun js(code: String) = main.post { webView?.evaluateJavascript(code, null) }

    private fun editorJson(): String {
        val ei = currentInputEditorInfo ?: EditorInfo()
        val cls = ei.inputType and InputType.TYPE_MASK_CLASS
        val variation = ei.inputType and InputType.TYPE_MASK_VARIATION
        val kind = when {
            cls == InputType.TYPE_CLASS_NUMBER -> "number"
            cls == InputType.TYPE_CLASS_PHONE -> "phone"
            cls == InputType.TYPE_CLASS_DATETIME -> "number"
            cls == InputType.TYPE_CLASS_TEXT && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD) -> "password"
            cls == InputType.TYPE_CLASS_TEXT && (variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS) -> "email"
            cls == InputType.TYPE_CLASS_TEXT && variation == InputType.TYPE_TEXT_VARIATION_URI -> "url"
            else -> "text"
        }
        val noEnterAction = ei.imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0
        val enter = if (noEnterAction) "enter" else when (ei.imeOptions and EditorInfo.IME_MASK_ACTION) {
            EditorInfo.IME_ACTION_SEND -> "send"
            EditorInfo.IME_ACTION_SEARCH -> "search"
            EditorInfo.IME_ACTION_GO -> "go"
            EditorInfo.IME_ACTION_NEXT -> "next"
            EditorInfo.IME_ACTION_DONE -> "done"
            else -> "enter"
        }
        val noPers = ei.imeOptions and EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING != 0
        return JSONObject().put("kind", kind).put("enter", enter).put("noPers", noPers)
            .put("vm", vaultMatchCount(ei, kind)).toString()
    }

    /** كم حساباً في الخزنة يناسب التطبيق المفتوح؟ (عدد فقط، لا تُكشف أي بيانات قبل التحقق). */
    private fun vaultMatchCount(ei: EditorInfo, kind: String): Int {
        return try {
            val pkg = ei.packageName ?: return 0
            if (pkg.isEmpty() || pkg == packageName) return 0
            val hint = ((ei.hintText ?: "").toString() + " " + (ei.fieldName ?: "")).lowercase()
            val login = kind == "password" || kind == "email" ||
                    listOf("user", "email", "mail", "login", "phone", "اسم المستخدم", "البريد", "الجوال").any { hint.contains(it) }
            if (!login) return 0
            VaultTools.matching(this, pkg, "").size
        } catch (e: Exception) {
            0
        }
    }

    private fun lastGraphemeLength(text: String): Int {
        if (text.isEmpty()) return 0
        val last = text.last()
        // الحركات تُحذف وحدها حتى يمكن تصحيح التشكيل دون حذف الحرف
        if (last in 'ً'..'ٓ' || last == 'ٰ') return 1
        val it = BreakIterator.getCharacterInstance()
        it.setText(text)
        val end = it.last()
        val start = it.previous()
        return if (start == BreakIterator.DONE) 1 else end - start
    }

    // ---------------------------------------------------------------- JS bridge

    /** نوع البطاقة من أول أرقامها: mc / visa / mada / amex أو فارغ. */
    private fun brandKey(n: String): String {
        val d = n.filter { it.isDigit() }
        if (d.length < 4) return ""
        val mada = setOf("440647","440795","446404","457865","968208","457997","474491","636120","417633","468540","468541","468542","468543","446393","588845","968201","968202","968203","968204","968205","968206","968207","968209","968210","968211","604906","589206","588848")
        if (d.length >= 6 && d.substring(0, 6) in mada) return "mada"
        if (d.startsWith("4")) return "visa"
        val p2 = d.substring(0, 2).toInt()
        val p4 = d.substring(0, 4).toInt()
        if (p2 in 51..55 || p4 in 2221..2720) return "mc"
        if (d.startsWith("34") || d.startsWith("37")) return "amex"
        return ""
    }

    inner class Bridge {
        private val ic get() = currentInputConnection

        @JavascriptInterface
        fun editorInfo(): String = editorJson()

        @JavascriptInterface
        fun loadSettings(): String = Prefs.load(this@HarfIME)

        @JavascriptInterface
        fun saveSettings(json: String) = Prefs.merge(this@HarfIME, json)

        @JavascriptInterface
        fun isNight(): Boolean =
            (resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES

        @JavascriptInterface
        fun systemLang(): String = Prefs.systemLang()

        @JavascriptInterface
        fun selected(): String = ic?.getSelectedText(0)?.toString() ?: ""

        @JavascriptInterface
        fun translate(id: Int, text: String, to: String) {
            val errMsg = if (Prefs.isEnglish(this@HarfIME))
                "Translation failed. Check your internet connection."
            else
                "تعذّرت الترجمة، تأكد من الإنترنت"
            Thread {
                val call = try {
                    val r = Translator.translate(text, to)
                    "harf.translated($id,true,${jsStr(r.text)},${jsStr(r.lang)})"
                } catch (e: Exception) {
                    "harf.translated($id,false,${jsStr(errMsg)})"
                }
                js(call)
            }.start()
        }

        @JavascriptInterface
        fun copyText(s: String): Boolean = try {
            overlay.ignore(s)
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("tolqar", s))
            true
        } catch (e: Exception) { false }

        @JavascriptInterface
        fun shareText(s: String): Boolean = try {
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, s)
            }
            val chooser = Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            this@HarfIME.startActivity(chooser)
            true
        } catch (e: Exception) { false }

        // ---- خزنة تولقار: الأسرار لا تدخل صفحة الكيبورد أبداً، تُكتب مباشرة في الحقل من هنا ----
        @JavascriptInterface
        fun vaultOpen(): Boolean = VaultGate.isOpen()

        @JavascriptInterface
        fun vaultAsk() {
            main.post {
                try {
                    VaultGate.listener = { ok -> js("harf.vaultResult($ok)") }
                    val i = Intent(this@HarfIME, VaultUnlockActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(i)
                } catch (e: Exception) { }
            }
        }

        @JavascriptInterface
        fun vaultLock() { VaultGate.lock() }

        /** قائمة العناصر بدون كلمات السر: id، الفئة، العنوان، المعرّف الظاهر، وهل لها سر. */
        @JavascriptInterface
        fun vaultItems(): String {
            if (!VaultGate.isOpen()) return "[]"
            VaultGate.mark()
            return try {
                val a = org.json.JSONArray(Vault.load(this@HarfIME))
                val out = org.json.JSONArray()
                val pkg = currentInputEditorInfo?.packageName ?: ""
                val mids = HashSet<String>()
                if (pkg.isNotEmpty() && pkg != packageName) {
                    for (m in VaultTools.matching(this@HarfIME, pkg, "")) mids.add(m.optString("id"))
                }
                for (k in 0 until a.length()) {
                    val o = a.getJSONObject(k)
                    val row = JSONObject()
                    row.put("id", o.optString("id"))
                    row.put("m", mids.contains(o.optString("id")))
                    row.put("ho", o.optString("o").isNotEmpty())
                    row.put("fv", o.optBoolean("fv", false))
                    row.put("c", o.optString("c"))
                    row.put("t", o.optString("t"))
                    val cat = o.optString("c")
                    val u = o.optString("u")
                    // أرقام البطاقات والهويات تُعرض مخفية إلا آخر أربعة أرقام
                    row.put("u", if ((cat == "bank" || cat == "id" || cat == "iban") && u.length > 4) "•••• " + u.takeLast(4) else u)
                    row.put("hx", o.optString("x").isNotEmpty())
                    row.put("bk", if (cat == "bank") brandKey(u) else "")
                    row.put("hw", cat == "bank" && o.optString("w").isNotEmpty())
                    row.put("hp", o.optString("p").isNotEmpty())
                    out.put(row)
                }
                out.toString()
            } catch (e: Exception) { "[]" }
        }

        /** يكتب حقلاً من عنصر في الخزنة (u أو p أو w أو n) داخل الحقل المفتوح. */
        @JavascriptInterface
        fun vaultFill(id: String, field: String): Boolean {
            if (!VaultGate.isOpen()) return false
            if (field != "u" && field != "p" && field != "w" && field != "n" && field != "o" && field != "x") return false
            val c = ic ?: return false
            return try {
                val a = org.json.JSONArray(Vault.load(this@HarfIME))
                var v = ""
                for (k in 0 until a.length()) {
                    val o = a.getJSONObject(k)
                    if (o.optString("id") == id) { v = if (field == "o") VaultTools.totp(o.optString("o")) else o.optString(field); break }
                }
                if (v.isEmpty()) return false
                VaultGate.mark()
                bkReset()
                if (hasComposing) { c.finishComposingText(); hasComposing = false }
                c.commitText(v, 1)
                true
            } catch (e: Exception) { false }
        }

        // ---- استوديو الملصقات: القائمة من مخزن التطبيق، والإرسال مباشرة للمحادثة ----
        @JavascriptInterface
        fun stickerList(): String = try { StickerStore.list(this@HarfIME) } catch (e: Exception) { "[]" }

        /**
         * يرسل الملصق كصورة إلى التطبيق المفتوح (commitContent). إن لم يقبل الحقل الصور
         * يُنسخ الملصق إلى الحافظة ليُلصق باللصق المطوّل. النتيجة: send / copy / fail.
         */
        @JavascriptInterface
        fun stickerSend(id: String): String {
            if (!StickerStore.validId(id)) return "fail"
            if (!StickerStore.full(this@HarfIME, id).exists()) return "fail"
            val uri = StickerStore.uri(id)
            val c = ic
            if (c != null && Build.VERSION.SDK_INT >= 25) {
                try {
                    bkReset()
                    if (hasComposing) { c.finishComposingText(); hasComposing = false }
                    val desc = ClipDescription("tolqar-sticker", arrayOf("image/png"))
                    val info = InputContentInfo(uri, desc)
                    if (c.commitContent(info, InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION, null)) return "send"
                } catch (e: Exception) { }
            }
            return try {
                overlay.ignore(uri.toString())
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newUri(contentResolver, "tolqar-sticker", uri))
                "copy"
            } catch (e: Exception) { "fail" }
        }

        @JavascriptInterface
        fun loadClips(): String = ClipStore.load(this@HarfIME)

        @JavascriptInterface
        fun saveClips(json: String) = ClipStore.save(this@HarfIME, json)

        @JavascriptInterface
        fun openApp(page: String): Boolean {
            main.post {
                try {
                    val i = Intent(this@HarfIME, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                        .putExtra("page", page)
                    startActivity(i)
                } catch (e: Exception) { }
            }
            return true
        }

        @JavascriptInterface
        fun clipSensitive(): Boolean = try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.primaryClipDescription?.extras?.getBoolean("android.content.extra.IS_SENSITIVE", false) ?: false
        } catch (e: Exception) { false }

        @JavascriptInterface
        fun voice(lang: String, space: Boolean) {
            voiceSpace = space
            main.post {
                try {
                    val i = Intent(this@HarfIME, VoiceActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        .putExtra("lang", lang)
                    startActivity(i)
                } catch (e: Exception) { }
            }
        }

        @JavascriptInterface
        fun before(n: Int): String = ic?.getTextBeforeCursor(n, 0)?.toString() ?: ""

        @JavascriptInterface
        fun commit(text: String) {
            val c = ic ?: return
            bkReset()
            if (hasComposing) { c.finishComposingText(); hasComposing = false }
            c.commitText(text, 1)
        }

        @JavascriptInterface
        fun del(n: Int) {
            bkReset()
            if (n > 0) ic?.deleteSurroundingText(n, 0)
        }

        @JavascriptInterface
        fun backspace() {
            val c = ic ?: return
            bkReset()
            if (hasComposing) { c.finishComposingText(); hasComposing = false }
            val sel = c.getSelectedText(0)
            if (!sel.isNullOrEmpty()) { c.commitText("", 1); return }
            val b = c.getTextBeforeCursor(32, 0)?.toString() ?: ""
            if (b.isEmpty()) {
                // بعض الحقول لا تكشف النص — نرسل زر الحذف كحدث مفتاح
                sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
                return
            }
            c.deleteSurroundingText(lastGraphemeLength(b), 0)
        }

        // ---- حذف متكرر (ضغط مطوّل) ----
        // القراءة من الحقل بطيئة جداً في المتصفحات وWebView (قد تنتظر مئات الأجزاء من الثانية)،
        // وكانت تتكرر كل 24 مللي ثانية فتعلق الواجهة ويستمر الحذف بعد رفع الإصبع.
        // الآن: قراءة واحدة تقريباً لكل ~150 حرفاً، ونحذف من نسخة محلية، وتُلغى النسخة عند أي تغيير آخر.
        private var bkBuf = ""
        private var bkAt = 0L
        private var bkComplete = false
        private var bkBlind = false

        fun bkReset() { bkBuf = ""; bkAt = 0L; bkComplete = false; bkBlind = false }

        @JavascriptInterface
        fun backspaceEnd() { bkReset() }

        @JavascriptInterface
        fun backspaceN(count: Int) {
            val c = ic ?: return
            val now = SystemClock.uptimeMillis()
            if (now - bkAt > 350) bkReset()          // جلسة قديمة: نقرأ من جديد
            val fresh = bkAt == 0L
            bkAt = now
            if (fresh) {
                if (hasComposing) { c.finishComposingText(); hasComposing = false }
                val sel = c.getSelectedText(0)
                if (!sel.isNullOrEmpty()) { c.commitText("", 1); bkReset(); return }
            }
            val n = count.coerceIn(1, 12)
            if (bkBlind) {                            // الحقل لا يكشف نصه: أحداث مفاتيح فقط
                repeat(minOf(n, 4)) { sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL) }
                return
            }
            var total = 0
            var done = 0
            while (done < n) {
                if (bkBuf.length < 24 && !bkComplete) {
                    if (total > 0) { c.deleteSurroundingText(total, 0); total = 0 }
                    val t = c.getTextBeforeCursor(160, 0)?.toString() ?: ""
                    bkBuf = t
                    bkComplete = t.length < 160
                }
                if (bkBuf.isEmpty()) {
                    if (total > 0) { c.deleteSurroundingText(total, 0); total = 0 }
                    bkBlind = true
                    repeat(minOf(n - done, 4)) { sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL) }
                    return
                }
                val len = lastGraphemeLength(bkBuf.takeLast(24))
                if (len <= 0) break
                total += len
                bkBuf = bkBuf.substring(0, bkBuf.length - len)
                done++
            }
            if (total > 0) c.deleteSurroundingText(total, 0)
        }

        @JavascriptInterface
        fun deleteWord() {
            val c = ic ?: return
            bkReset()
            val sel = c.getSelectedText(0)
            if (!sel.isNullOrEmpty()) { c.commitText("", 1); return }
            val b = c.getTextBeforeCursor(64, 0)?.toString() ?: ""
            val m = Regex("(\\s*\\S+|\\s+)$").find(b)
            val n = m?.value?.length ?: 0
            if (n > 0) c.deleteSurroundingText(n, 0) else sendDownUpKeyEvents(KeyEvent.KEYCODE_DEL)
        }

        @JavascriptInterface
        fun move(n: Int) {
            val c = ic ?: return
            bkReset()
            val et = c.getExtractedText(ExtractedTextRequest(), 0)
            if (et?.text == null || et.selectionStart < 0) {
                val code = if (n < 0) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
                repeat(abs(n)) { sendDownUpKeyEvents(code) }
                return
            }
            val max = et.startOffset + et.text.length
            val p = (et.startOffset + et.selectionStart + n).coerceIn(0, max)
            c.setSelection(p, p)
        }

        private var selAnchor = -1
        private var selFocus = -1

        /** بدء تحديد بالسحب من لوحة المؤشر: يثبّت نقطة البداية */
        @JavascriptInterface
        fun selBegin(): Boolean {
            val c = ic ?: return false
            val et = c.getExtractedText(ExtractedTextRequest(), 0) ?: return false
            if (et.text == null || et.selectionStart < 0) return false
            selAnchor = et.startOffset + et.selectionStart
            selFocus = et.startOffset + et.selectionEnd
            return true
        }

        /** توسيع التحديد n حرفاً (سالب = لليسار منطقياً) */
        @JavascriptInterface
        fun extend(n: Int) {
            val c = ic ?: return
            if (selAnchor < 0) return
            val et = c.getExtractedText(ExtractedTextRequest(), 0) ?: return
            val max = et.startOffset + (et.text?.length ?: 0)
            selFocus = (selFocus + n).coerceIn(0, max)
            c.setSelection(minOf(selAnchor, selFocus), maxOf(selAnchor, selFocus))
        }

        /** تحريك المؤشر n سطراً (سالب = للأعلى) */
        @JavascriptInterface
        fun moveV(n: Int) {
            val code = if (n < 0) KeyEvent.KEYCODE_DPAD_UP else KeyEvent.KEYCODE_DPAD_DOWN
            repeat(abs(n)) { sendDownUpKeyEvents(code) }
        }

        @JavascriptInterface
        fun enter() {
            val ei = currentInputEditorInfo
            val c = ic ?: return
            bkReset()
            val action = (ei?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
            val noEnter = ((ei?.imeOptions ?: 0) and EditorInfo.IME_FLAG_NO_ENTER_ACTION) != 0
            if (!noEnter && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                c.performEditorAction(action)
            } else {
                sendDownUpKeyEvents(KeyEvent.KEYCODE_ENTER)
            }
        }

        @JavascriptInterface
        fun selectAll() {
            ic?.performContextMenuAction(android.R.id.selectAll)
        }

        @JavascriptInterface
        fun copy(): Boolean {
            val c = ic ?: return false
            if (c.getSelectedText(0).isNullOrEmpty()) c.performContextMenuAction(android.R.id.selectAll)
            return c.performContextMenuAction(android.R.id.copy)
        }

        @JavascriptInterface
        fun clipText(): String = try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this@HarfIME)?.toString() ?: ""
        } catch (e: Exception) { "" }

        @JavascriptInterface
        fun paste(): Boolean {
            val c = ic ?: return false
            bkReset()
            // Termux وغيره لا يدعمون أمر اللصق من القائمة: ندخل نص الحافظة مباشرة
            val t = try {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.coerceToText(this@HarfIME)?.toString() ?: ""
            } catch (e: Exception) { "" }
            if (t.isNotEmpty()) return c.commitText(t, 1)
            return c.performContextMenuAction(android.R.id.paste)
        }

        @JavascriptInterface
        fun undo(): Boolean {
            val c = ic ?: return false
            bkReset()
            return c.performContextMenuAction(android.R.id.undo)
        }

        @JavascriptInterface
        fun redo(): Boolean {
            val c = ic ?: return false
            bkReset()
            return c.performContextMenuAction(android.R.id.redo)
        }

        @Suppress("DEPRECATION")
        @JavascriptInterface
        fun vibrate(ms: Int) {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= 26)
                v.vibrate(VibrationEffect.createOneShot(ms.toLong().coerceIn(1, 60), VibrationEffect.DEFAULT_AMPLITUDE))
            else v.vibrate(ms.toLong())
        }

        @Suppress("DEPRECATION")
        @JavascriptInterface
        fun vibrateWithIntensity(ms: Int, intensity: Int) {
            val v = vibrator ?: return
            if (!v.hasVibrator()) return
            val duration = ms.toLong().coerceIn(1, 60)
            if (Build.VERSION.SDK_INT >= 26) {
                val amplitude = if (v.hasAmplitudeControl()) intensity.coerceIn(1, 100) * 255 / 100
                    else VibrationEffect.DEFAULT_AMPLITUDE
                v.vibrate(VibrationEffect.createOneShot(duration, amplitude))
            } else v.vibrate(duration)
        }

        @JavascriptInterface
        fun sound(kind: String, style: String, volume: Int) {
            if (style == "silent" || volume <= 0) return
            val safeStyle = KeySounds.style(style)
            val safeKind = KeySounds.kind(kind)
            try {
                if (soundPool == null) initKeySounds()
                val pool = soundPool ?: return
                ensureStyleLoaded(pool, safeStyle)
                val id = synchronized(soundLock) { soundIds["$safeStyle:$safeKind"] } ?: return
                val ready = synchronized(soundLock) { loadedSoundIds.contains(id) }
                if (!ready) return
                val gain = (volume.coerceIn(0, 100) / 100f)
                pool.play(id, gain, gain, 1, 0, 1f)
            } catch (_: Exception) { }
        }

        @JavascriptInterface
        fun setHeight(cssPx: Int) {
            if (cssPx <= 0) return
            main.post {
                lastHeightCss = cssPx
                val wv = webView ?: return@post
                val lp = wv.layoutParams ?: return@post
                val h = dp(cssPx)
                if (lp.height != h) { lp.height = h; wv.layoutParams = lp }
            }
        }

        @JavascriptInterface
        fun hide() {
            main.post { requestHideSelf(0) }
        }

        @JavascriptInterface
        fun picker() {
            main.post {
                (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        }

        @JavascriptInterface
        fun nextKeyboard() {
            main.post {
                val ok = if (Build.VERSION.SDK_INT >= 28) switchToNextInputMethod(false) else false
                if (!ok) (getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showInputMethodPicker()
            }
        }
    }
}
