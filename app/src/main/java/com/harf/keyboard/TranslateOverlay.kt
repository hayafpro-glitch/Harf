package com.harf.keyboard

import android.animation.ValueAnimator
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.sin

/** ScrollView بحدّ أقصى للارتفاع، حتى لا تطول النافذة مع النصوص الكبيرة. */
private class MaxScroll(c: Context, private val maxH: Int) : ScrollView(c) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST))
    }
}

/** ألوان الثيم الحالي للكيبورد، لتأخذ نافذة الترجمة هوية التطبيق. */
private class Pal(val panel: Int, val text: Int, val muted: Int, val accent: Int, val onAcc: Int) {
    val key: Int = mix(panel, text, 0.10f)
    val soft: Int = mix(panel, text, 0.06f)
    val line: Int = mix(panel, text, 0.18f)
    val accent2: Int = mix(accent, Color.WHITE, 0.24f)
}

private fun mix(a: Int, b: Int, t: Float): Int {
    val r = (Color.red(a) * (1 - t) + Color.red(b) * t).toInt()
    val g = (Color.green(a) * (1 - t) + Color.green(b) * t).toInt()
    val bl = (Color.blue(a) * (1 - t) + Color.blue(b) * t).toInt()
    return Color.rgb(r, g, bl)
}

private fun withAlpha(c: Int, a: Int): Int = (c and 0x00FFFFFF) or (a shl 24)

/**
 * «انسخ للترجمة»: عند نسخ نص في أي تطبيق يظهر زر «ترجمه» عائم على حافة الشاشة،
 * وبالضغط عليه تفتح نافذة الترجمة فوق التطبيق. لا يُرسل أي نص قبل ضغط الزر.
 * تتطلب إذن «الظهور فوق التطبيقات».
 */
class TranslateOverlay(base: Context, private val insertText: (String) -> Boolean) {

    // سياق التطبيق (وليس سياق لوحة المفاتيح) حتى تُرسم النوافذ كطبقة فوق التطبيقات بلا قيود
    private val ctx: Context = base.applicationContext

    companion object {
        fun canDraw(c: Context): Boolean = try { Settings.canDrawOverlays(c) } catch (e: Exception) { false }

        private val LANGS = listOf(
            "ar" to "العربية", "en" to "English", "fr" to "Français", "es" to "Español",
            "de" to "Deutsch", "tr" to "Türkçe", "ur" to "اردو", "fa" to "فارسی",
            "hi" to "हिन्दी", "id" to "Indonesia", "ru" to "Русский", "it" to "Italiano",
            "pt" to "Português", "zh-CN" to "中文", "ja" to "日本語", "ko" to "한국어"
        )
        private val LN: Map<String, String> = LANGS.toMap() + mapOf("zh" to "中文", "iw" to "עברית")

        // panel, text, muted, accent, accentText — مأخوذة من ثيمات الكيبورد
        private val THEME: Map<String, IntArray> = mapOf(
            "dark" to intArrayOf(0xFF161B22.toInt(), 0xFFE8ECF1.toInt(), 0xFF8A94A3.toInt(), 0xFF2FBF8F.toInt(), 0xFF03130D.toInt()),
            "light" to intArrayOf(0xFFFFFFFF.toInt(), 0xFF111418.toInt(), 0xFF5D6673.toInt(), 0xFF0F9D6E.toInt(), 0xFFFFFFFF.toInt()),
            "desert" to intArrayOf(0xFF211A10.toInt(), 0xFFF3E7D3.toInt(), 0xFFB39D7C.toInt(), 0xFFD9A441.toInt(), 0xFF1A1206.toInt()),
            "emerald" to intArrayOf(0xFF0B2415.toInt(), 0xFFE6FFF0.toInt(), 0xFF8FCFA5.toInt(), 0xFF25D366.toInt(), 0xFF02170A.toInt()),
            "violet" to intArrayOf(0xFF1A1030.toInt(), 0xFFEFE6FF.toInt(), 0xFFA995CF.toInt(), 0xFFA66BFF.toInt(), 0xFF12072A.toInt()),
            "tolqar" to intArrayOf(0xFF14161B.toInt(), 0xFFF2F3F5.toInt(), 0xFF8D93A0.toInt(), 0xFFFF9F0A.toInt(), 0xFF1A0F00.toInt()),
            "ocean" to intArrayOf(0xFF0C1D2E.toInt(), 0xFFE3F1FF.toInt(), 0xFF7EA3C4.toInt(), 0xFF3AA0FF.toInt(), 0xFF001426.toInt()),
            "aurora" to intArrayOf(0xFF0D1330.toInt(), 0xFFEEF3FF.toInt(), 0xFF9FB0D6.toInt(), 0xFF4DE1C1.toInt(), 0xFF02201A.toInt()),
            "neon" to intArrayOf(0xFF0E0E18.toInt(), 0xFFF0F0FF.toInt(), 0xFF9A9AC0.toInt(), 0xFFFF3DF0.toInt(), 0xFF16001A.toInt()),
            "dunes" to intArrayOf(0xFF3B2A18.toInt(), 0xFFFFF1DC.toInt(), 0xFFD9B98C.toInt(), 0xFFFFB74D.toInt(), 0xFF2A1500.toInt()),
            "islamic" to intArrayOf(0xFF0C2B2A.toInt(), 0xFFFDF1CF.toInt(), 0xFF9FC4B8.toInt(), 0xFFE3B04B.toInt(), 0xFF1F1500.toInt()),
            "stars" to intArrayOf(0xFF070C22.toInt(), 0xFFEEF2FF.toInt(), 0xFF8E9AD0.toInt(), 0xFF9DB4FF.toInt(), 0xFF06103A.toInt()),
            "waves" to intArrayOf(0xFF0A4A58.toInt(), 0xFFE9FBFF.toInt(), 0xFF9FD6DC.toInt(), 0xFF7FF0E0.toInt(), 0xFF00262C.toInt()),
            "diamond" to intArrayOf(0xFF17181B.toInt(), 0xFFF1F2F4.toInt(), 0xFF9A9EA6.toInt(), 0xFFE0E3EA.toInt(), 0xFF111214.toInt()),
            "dotgrid" to intArrayOf(0xFF0B1226.toInt(), 0xFFE8EFFF.toInt(), 0xFF8FA3CC.toInt(), 0xFF4DA3FF.toInt(), 0xFF001A38.toInt()),
            "dusk" to intArrayOf(0xFF4A1A6B.toInt(), 0xFFFFF0FA.toInt(), 0xFFD3B5E8.toInt(), 0xFFFFD166.toInt(), 0xFF2A1A00.toInt()),
            "deepsea" to intArrayOf(0xFF04303D.toInt(), 0xFFE6FFFB.toInt(), 0xFF8FCFD0.toInt(), 0xFF5EF2D6.toInt(), 0xFF00231C.toInt()),
            "forest" to intArrayOf(0xFF0A2A14.toInt(), 0xFFEAFFEA.toInt(), 0xFF9CCAA2.toInt(), 0xFF8DF06E.toInt(), 0xFF0A2200.toInt()),
            "ember" to intArrayOf(0xFF5A1208.toInt(), 0xFFFFF0E6.toInt(), 0xFFE6AA90.toInt(), 0xFFFFB347.toInt(), 0xFF2A1400.toInt()),
            "ice" to intArrayOf(0xFFFFFFFF.toInt(), 0xFF0B2540.toInt(), 0xFF4A6A85.toInt(), 0xFF1B7FE0.toInt(), 0xFFFFFFFF.toInt()),
            "royal" to intArrayOf(0xFF2A2008.toInt(), 0xFFFFF4D6.toInt(), 0xFFC9B57A.toInt(), 0xFFF5C542.toInt(), 0xFF1F1500.toInt()),
            "ruby" to intArrayOf(0xFF2A0D11.toInt(), 0xFFFFE9EC.toInt(), 0xFFD19AA3.toInt(), 0xFFFF4D5E.toInt(), 0xFF2A0005.toInt()),
            "gold" to intArrayOf(0xFF1D1810.toInt(), 0xFFFFF1C9.toInt(), 0xFFC2AE78.toInt(), 0xFFF5C542.toInt(), 0xFF1F1500.toInt()),
            "rose" to intArrayOf(0xFF2A1020.toInt(), 0xFFFFE6F3.toInt(), 0xFFD79CBD.toInt(), 0xFFFF6BB5.toInt(), 0xFF2A0016.toInt()),
            "mint" to intArrayOf(0xFFFFFFFF.toInt(), 0xFF0E2A1F.toInt(), 0xFF4F6E60.toInt(), 0xFF12A56F.toInt(), 0xFFFFFFFF.toInt()),
            "graphite" to intArrayOf(0xFF1A1B1E.toInt(), 0xFFECEEF0.toInt(), 0xFF9A9EA6.toInt(), 0xFFC4C9D4.toInt(), 0xFF111214.toInt()),
            "sunset" to intArrayOf(0xFF2A140C.toInt(), 0xFFFFEADB.toInt(), 0xFFD9A98A.toInt(), 0xFFFF7A2F.toInt(), 0xFF230D00.toInt()),
            "midnight" to intArrayOf(0xFF0A0C1C.toInt(), 0xFFE6E9FF.toInt(), 0xFF8C93C4.toInt(), 0xFF6B7BFF.toInt(), 0xFF060A2A.toInt())
        )
    }

    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val main = Handler(Looper.getMainLooper())
    private var bubble: View? = null
    private var bubbleAnim: ValueAnimator? = null
    private var card: View? = null
    private var hideRun: Runnable? = null
    @Volatile private var ignored = ""
    private var token = 0

    /** نص نسخناه نحن (نسخ الترجمة)، فلا يظهر له زر ترجمة من جديد. */
    fun ignore(t: String) { ignored = t.trim() }
    fun isOwn(t: String): Boolean = t.isNotEmpty() && t.trim() == ignored

    private fun dp(v: Int): Int = (v * ctx.resources.displayMetrics.density + 0.5f).toInt()

    @Suppress("DEPRECATION")
    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else WindowManager.LayoutParams.TYPE_PHONE

    private fun toast(msg: String) {
        try { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() } catch (e: Exception) { }
    }

    private fun copyToClip(s: String) {
        try {
            (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager)
                .setPrimaryClip(ClipData.newPlainText("tolqar", s))
        } catch (e: Exception) { }
    }

    private fun pal(): Pal {
        val js = try { JSONObject(Prefs.load(ctx)) } catch (e: Exception) { JSONObject() }
        val id = js.optString("theme", "tolqar")
        var a: IntArray? = THEME[id]
        if (a == null) {
            // ثيم مخصّص صنعه المستخدم
            try {
                val arr = js.optJSONArray("customThemes")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val o = arr.optJSONObject(i) ?: continue
                        if (o.optString("id") == id) {
                            val kb = Color.parseColor(o.optString("kb"))
                            val kt = Color.parseColor(o.optString("kt"))
                            a = intArrayOf(kb, kt, mix(kb, kt, 0.6f),
                                Color.parseColor(o.optString("ac")), Color.parseColor(o.optString("at")))
                            break
                        }
                    }
                }
            } catch (e: Exception) { a = null }
        }
        val t = a ?: THEME["tolqar"] ?: THEME["dark"]!!
        return Pal(t[0], t[1], t[2], t[3], t[4])
    }

    // ---- قياسات الشاشة الحقيقية (بما فيها شريط الحالة والتنقل) ليطابق مكان الزر المعاينة تماماً
    @Suppress("DEPRECATION")
    private fun screen(): IntArray = try {
        if (Build.VERSION.SDK_INT >= 30) {
            val b = wm.currentWindowMetrics.bounds
            intArrayOf(b.width(), b.height())
        } else {
            val m = android.util.DisplayMetrics()
            wm.defaultDisplay.getRealMetrics(m)
            intArrayOf(m.widthPixels, m.heightPixels)
        }
    } catch (e: Exception) {
        val d = ctx.resources.displayMetrics
        intArrayOf(d.widthPixels, d.heightPixels)
    }

    private fun sysDim(name: String): Int = try {
        val id = ctx.resources.getIdentifier(name, "dimen", "android")
        if (id > 0) ctx.resources.getDimensionPixelSize(id) else 0
    } catch (e: Exception) { 0 }

    /** تأثير ضغط: يصغر قليلاً عند اللمس ويعود عند الرفع. */
    private fun pressFx(v: View) {
        v.setOnTouchListener { x, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> x.animate().scaleX(0.94f).scaleY(0.94f).setDuration(80).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    x.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
            }
            false
        }
    }

    // ------------------------------------------------------------ الزر العائم

    private var hideMs = 8000L

    private fun scheduleHide() {
        hideRun?.let { main.removeCallbacks(it) }
        val run = Runnable { hideBubble() }
        hideRun = run
        main.postDelayed(run, hideMs)
    }

    /** يحفظ مكان الزر الجديد (الجانب والارتفاع) ليراه التطبيق وتُفتح به المرة القادمة. */
    private fun saveSpot(side: String, yPct: Int) {
        try { Prefs.merge(ctx, JSONObject().put("trSide", side).put("trY", yPct).toString()) } catch (e: Exception) { }
    }

    fun showBubble(clip: String) {
        if (!canDraw(ctx)) return
        hideBubble()
        val p = pal()
        val scr = screen()
        val sw = scr[0]
        val sh = scr[1]
        val topInset = sysDim("status_bar_height")
        val botInset = sysDim("navigation_bar_height")

        // إعدادات المستخدم: الحجم والجانب والارتفاع ومدة البقاء
        val st = try { JSONObject(Prefs.load(ctx)) } catch (e: Exception) { JSONObject() }
        val scale = st.optDouble("trSize", 1.0).toFloat().coerceIn(0.7f, 1.5f)
        var side = st.optString("trSide", "right").let { if (it == "left" || it == "center") it else "right" }
        val yPct = st.optDouble("trY", 30.0).toFloat().coerceIn(0f, 100f)
        hideMs = (st.optDouble("trHide", 8.0).coerceIn(3.0, 20.0) * 1000).toLong()
        fun sd(v: Int): Int = (dp(v) * scale + 0.5f).toInt()

        fun corners(s: String): FloatArray {
            val r = sd(28).toFloat()
            return when (s) {
                "left" -> floatArrayOf(0f, 0f, r, r, r, r, 0f, 0f)
                "center" -> floatArrayOf(r, r, r, r, r, r, r, r)
                else -> floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
            }
        }

        // الزر نفسه
        val en = Prefs.isEnglish(ctx)
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = if (en) View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL
            setPadding(sd(16), sd(11), sd(18), sd(11))
            elevation = dp(6).toFloat()
        }
        val icon = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_translate)
            setColorFilter(p.onAcc)
        }
        row.addView(icon, LinearLayout.LayoutParams(sd(26), sd(26)))
        val label = TextView(ctx).apply {
            this.text = if (en) "Translate" else "ترجمه"
            setTextColor(p.onAcc)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f * scale)
            typeface = Typeface.DEFAULT_BOLD
        }
        val llp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        llp.marginStart = sd(8)
        row.addView(label, llp)

        // نقيس الزر أولاً لنعرف حجمه بالضبط، ثم نجعل كل شيء بأحجام ثابتة
        // (لا شيء يملأ الشاشة، فلا تظهر أي أشرطة ولا تُحجب اللمسات خلف الزر)
        row.measure(
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )
        val rw = row.measuredWidth
        val rh = row.measuredHeight
        val padH = sd(14)
        val padV = sd(12)
        val fw = rw + padH * 2
        val fh = rh + padV * 2

        val frame = FrameLayout(ctx)
        frame.clipChildren = false
        frame.clipToPadding = false

        // هالة تنبض خلف الزر (بحجم الزر تماماً)
        val halo = View(ctx)
        val hlp = FrameLayout.LayoutParams(rw, rh)
        hlp.leftMargin = padH
        hlp.topMargin = padV
        frame.addView(halo, hlp)
        val rlp = FrameLayout.LayoutParams(rw, rh)
        rlp.leftMargin = padH
        rlp.topMargin = padV
        frame.addView(row, rlp)

        fun applyShape() {
            val c = corners(side)
            halo.background = GradientDrawable().apply {
                setColor(withAlpha(p.accent, 150))
                cornerRadii = c
            }
            row.background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(p.accent2, p.accent)
            ).apply {
                cornerRadii = c
                setStroke(dp(1), withAlpha(Color.WHITE, 90))
            }
        }
        applyShape()

        // المنطقة الصالحة للحركة: بين شريط الحالة وشريط التنقل
        val yMin = topInset
        val yRange = (sh - topInset - botInset - fh).coerceAtLeast(1)
        fun xFor(s: String): Int = when (s) {
            "left" -> -padH
            "center" -> (sw - fw) / 2
            else -> sw - fw + padH
        }

        val lp = WindowManager.LayoutParams(
            fw,
            fh,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.LEFT
        lp.x = xFor(side)
        lp.y = yMin + (yRange * yPct / 100f).toInt()

        // لمس تفاعلي: اضغط لفتح الترجمة، أو اسحب الزر إلى أي مكان؛ يلتصق بأقرب جانب ويحفظ مكانه
        var downX = 0f
        var downY = 0f
        var startX = 0
        var startY = 0
        var moved = false
        frame.setOnTouchListener { v, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = e.rawX
                    downY = e.rawY
                    startX = lp.x
                    startY = lp.y
                    moved = false
                    hideRun?.let { main.removeCallbacks(it) }
                    row.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).start()
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (e.rawX - downX).toInt()
                    val dy = (e.rawY - downY).toInt()
                    if (abs(dx) > dp(6) || abs(dy) > dp(6)) moved = true
                    if (moved) {
                        lp.x = (startX + dx).coerceIn(-padH, sw - fw + padH)
                        lp.y = (startY + dy).coerceIn(yMin, yMin + yRange)
                        val c = (lp.x + fw / 2f) / sw
                        val ns = if (c > 0.66f) "right" else if (c < 0.34f) "left" else "center"
                        if (ns != side) {
                            side = ns
                            applyShape()
                        }
                        try { wm.updateViewLayout(frame, lp) } catch (ex: Exception) { }
                    }
                }
                MotionEvent.ACTION_UP -> {
                    row.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    if (!moved) {
                        try { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) } catch (ex: Exception) { }
                        hideBubble()
                        openCard(clip)
                    } else {
                        // التصاق ناعم بالجانب الأقرب ثم حفظ المكان
                        val to = xFor(side)
                        ValueAnimator.ofInt(lp.x, to).apply {
                            duration = 200
                            addUpdateListener { a ->
                                lp.x = a.animatedValue as Int
                                try { wm.updateViewLayout(frame, lp) } catch (ex: Exception) { }
                            }
                            start()
                        }
                        saveSpot(side, ((lp.y - yMin) * 100f / yRange).toInt().coerceIn(0, 100))
                        scheduleHide()
                    }
                }
                MotionEvent.ACTION_CANCEL -> {
                    row.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    scheduleHide()
                }
            }
            true
        }

        try {
            wm.addView(frame, lp)
            bubble = frame
        } catch (e: Exception) {
            return
        }

        // دخول ناعم: من الحافة بارتداد، أو تكبير من الوسط
        if (side == "center") {
            row.alpha = 0f
            row.scaleX = 0.6f
            row.scaleY = 0.6f
            row.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(340)
                .setInterpolator(OvershootInterpolator(1.4f)).start()
        } else {
            row.translationX = (if (side == "left") -fw else fw).toFloat()
            row.animate().translationX(0f).setDuration(420)
                .setInterpolator(OvershootInterpolator(1.15f)).start()
        }

        // وميض ونبض مستمر: هالة تتوسع وتخفت، والأيقونة تهتز بلطف
        bubbleAnim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { a ->
                val t = a.animatedValue as Float
                halo.scaleX = 1f + 0.12f * t
                halo.scaleY = 1f + 0.30f * t
                halo.alpha = 0.85f * (1f - t)
                icon.rotation = 9f * sin(t * 2.0 * Math.PI).toFloat()
            }
            start()
        }
        scheduleHide()
    }

    fun hideBubble() {
        hideRun?.let { main.removeCallbacks(it) }
        hideRun = null
        bubbleAnim?.cancel()
        bubbleAnim = null
        bubble?.let { try { wm.removeView(it) } catch (e: Exception) { } }
        bubble = null
    }

    // ------------------------------------------------------------ نافذة الترجمة

    fun openCard(src: String) {
        if (!canDraw(ctx)) return
        hideCard()
        val p = pal()
        val fg = p.text
        val sub = p.muted
        val acc = p.accent
        val onAcc = p.onAcc
        val dm = ctx.resources.displayMetrics
        val wrap = LinearLayout.LayoutParams.WRAP_CONTENT
        val match = LinearLayout.LayoutParams.MATCH_PARENT

        val en = Prefs.isEnglish(ctx)
        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = if (en) View.LAYOUT_DIRECTION_LTR else View.LAYOUT_DIRECTION_RTL
            setPadding(dp(18), dp(10), dp(18), dp(16))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, intArrayOf(mix(p.panel, acc, 0.10f), p.panel)
            ).apply {
                cornerRadius = dp(26).toFloat()
                setStroke(dp(1), withAlpha(acc, 120))
            }
            elevation = dp(12).toFloat()
        }

        // مقبض بلون الهوية
        val handle = View(ctx).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(p.accent2, acc)
            ).apply { cornerRadius = dp(3).toFloat() }
        }
        val hlp = LinearLayout.LayoutParams(dp(44), dp(4))
        hlp.gravity = Gravity.CENTER_HORIZONTAL
        hlp.bottomMargin = dp(10)
        root.addView(handle, hlp)

        // الرأس: شارة + عنوان واللغة المكتشفة + إغلاق
        val head = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val badge = FrameLayout(ctx).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR, intArrayOf(p.accent2, acc)
            ).apply { shape = GradientDrawable.OVAL }
        }
        val bi = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_translate)
            setColorFilter(onAcc)
        }
        val bil = FrameLayout.LayoutParams(dp(22), dp(22))
        bil.gravity = Gravity.CENTER
        badge.addView(bi, bil)
        head.addView(badge, LinearLayout.LayoutParams(dp(40), dp(40)))

        val titleCol = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(ctx).apply {
            this.text = if (en) "TOLQAR Translate" else "ترجمة تولقار"
            setTextColor(fg)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val det = TextView(ctx).apply {
            this.text = if (en) "Detecting language…" else "الكشف عن اللغة…"
            setTextColor(sub)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f)
        }
        titleCol.addView(title)
        titleCol.addView(det)
        val tclp = LinearLayout.LayoutParams(0, wrap, 1f)
        tclp.marginStart = dp(10)
        head.addView(titleCol, tclp)

        val close = ImageView(ctx).apply {
            setImageResource(R.drawable.ic_close)
            setColorFilter(fg)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(9), dp(9), dp(9), dp(9))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(p.key)
            }
            setOnClickListener { hideCard() }
        }
        pressFx(close)
        head.addView(close, LinearLayout.LayoutParams(dp(36), dp(36)))
        root.addView(head)

        // النص الأصلي
        val srcTv = TextView(ctx).apply {
            this.text = src
            setTextColor(fg)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            textAlignment = View.TEXT_ALIGNMENT_TEXT_START
        }
        val srcSc = MaxScroll(ctx, dp(120))
        srcSc.addView(srcTv)
        val srcBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                setColor(p.soft)
                cornerRadius = dp(16).toFloat()
            }
        }
        srcBox.addView(srcSc)
        val sblp = LinearLayout.LayoutParams(match, wrap)
        sblp.topMargin = dp(12)
        root.addView(srcBox, sblp)

        // اختيار لغة الهدف: قائمة منسدلة، تظهر لغة واحدة وبالضغط تظهر الباقي
        val selRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val selLab = TextView(ctx).apply {
            this.text = if (en) "Translate to" else "الترجمة إلى"
            setTextColor(sub)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
        }
        selRow.addView(selLab, LinearLayout.LayoutParams(0, wrap, 1f))
        val dd = TextView(ctx).apply {
            setTextColor(acc)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(8), dp(18), dp(8))
            background = GradientDrawable().apply {
                setColor(withAlpha(acc, 38))
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), withAlpha(acc, 170))
            }
        }
        pressFx(dd)
        selRow.addView(dd, LinearLayout.LayoutParams(wrap, wrap))
        val srlp = LinearLayout.LayoutParams(match, wrap)
        srlp.topMargin = dp(12)
        root.addView(selRow, srlp)

        val grid = LinearLayout(ctx).apply { orientation = LinearLayout.VERTICAL }
        val gridSc = MaxScroll(ctx, dp(190))
        gridSc.addView(grid)
        val gridBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8), dp(4), dp(8), dp(10))
            visibility = View.GONE
            background = GradientDrawable().apply {
                setColor(p.soft)
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), p.line)
            }
        }
        gridBox.addView(gridSc)
        val gblp = LinearLayout.LayoutParams(match, wrap)
        gblp.topMargin = dp(8)
        root.addView(gridBox, gblp)

        // الترجمة
        val outTv = TextView(ctx).apply {
            this.text = if (en) "Translating…" else "جاري الترجمة…"
            setTextColor(fg)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            textAlignment = View.TEXT_ALIGNMENT_TEXT_START
        }
        val outSc = MaxScroll(ctx, dp(170))
        outSc.addView(outTv)
        val outBox = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                setColor(withAlpha(acc, 30))
                cornerRadius = dp(16).toFloat()
                setStroke(dp(1), withAlpha(acc, 100))
            }
        }
        outBox.addView(outSc)
        val oblp = LinearLayout.LayoutParams(match, wrap)
        oblp.topMargin = dp(12)
        root.addView(outBox, oblp)

        // الحالة
        val prefs = try { JSONObject(Prefs.load(ctx)) } catch (e: Exception) { JSONObject() }
        val pref = prefs.optString("trTo", "auto")
        var auto = pref.isBlank() || pref == "auto"
        val hasAr = src.any { it in '\u0600'..'\u06FF' }
        var target = if (auto) (if (hasAr) "en" else "ar") else pref
        var retried = false
        var out = ""
        var open = false

        fun refreshDd() {
            dd.text = LN[target] ?: target
            val arrow = ctx.getDrawable(if (open) R.drawable.ic_chev_up else R.drawable.ic_chev_down)?.mutate()
            arrow?.setTint(dd.currentTextColor)
            arrow?.setBounds(0, 0, dp(16), dp(16))
            dd.compoundDrawablePadding = dp(6)
            dd.setCompoundDrawablesRelative(null, null, arrow, null)
        }

        fun setOpen(o: Boolean) {
            open = o
            refreshDd()
            if (o) {
                gridBox.visibility = View.VISIBLE
                gridBox.alpha = 0f
                gridBox.animate().alpha(1f).setDuration(170).start()
            } else {
                gridBox.visibility = View.GONE
            }
        }

        fun doTr() {
            val id = ++token
            val to = target
            outTv.text = if (en) "Translating…" else "جاري الترجمة…"
            outTv.alpha = 0.55f
            det.text = if (en) "Detecting language…" else "الكشف عن اللغة…"
            out = ""
            Thread {
                var res: Translator.Result? = null
                try { res = Translator.translate(src, to) } catch (e: Exception) { }
                main.post {
                    if (id != token || card == null) return@post
                    val r = res
                    if (r == null) {
                        outTv.text = if (en) "Translation failed. Check your internet connection." else "تعذّرت الترجمة، تأكد من الإنترنت"
                        outTv.alpha = 1f
                        det.text = "—"
                        return@post
                    }
                    // النص بلغة الهدف نفسها: بدّل الهدف مرة واحدة
                    if (auto && !retried && r.lang.isNotEmpty() &&
                        r.lang.substringBefore('-') == to.substringBefore('-')
                    ) {
                        retried = true
                        target = if (to == "ar") "en" else "ar"
                        refreshDd()
                        doTr()
                        return@post
                    }
                    out = r.text
                    outTv.text = r.text
                    outTv.animate().alpha(1f).setDuration(180).start()
                    val langName = LN[r.lang] ?: LN[r.lang.substringBefore('-')] ?: r.lang
                    det.text = if (r.lang.isNotEmpty())
                        (if (en) "Detected: " else "اللغة المكتشفة: ") + langName
                    else "—"
                }
            }.start()
        }

        fun fillGrid() {
            grid.removeAllViews()
            val others = LANGS.filter { it.first != target }
            var cur: LinearLayout? = null
            for ((i, pr) in others.withIndex()) {
                if (i % 3 == 0) {
                    cur = LinearLayout(ctx).apply { orientation = LinearLayout.HORIZONTAL }
                    val rl = LinearLayout.LayoutParams(match, wrap)
                    rl.topMargin = dp(6)
                    grid.addView(cur, rl)
                }
                val code = pr.first
                val tv = TextView(ctx).apply {
                    this.text = pr.second
                    setTextColor(fg)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    ellipsize = TextUtils.TruncateAt.END
                    setPadding(dp(4), dp(9), dp(4), dp(9))
                    background = GradientDrawable().apply {
                        setColor(p.key)
                        cornerRadius = dp(14).toFloat()
                    }
                    setOnClickListener {
                        target = code
                        auto = false
                        retried = true
                        setOpen(false)
                        fillGrid()
                        doTr()
                    }
                }
                pressFx(tv)
                val clp = LinearLayout.LayoutParams(0, wrap, 1f)
                clp.marginStart = dp(3)
                clp.marginEnd = dp(3)
                cur?.addView(tv, clp)
            }
            val pad = (3 - others.size % 3) % 3
            for (k in 0 until pad) {
                val sp = LinearLayout.LayoutParams(0, 1, 1f)
                sp.marginStart = dp(3)
                sp.marginEnd = dp(3)
                cur?.addView(View(ctx), sp)
            }
        }

        dd.setOnClickListener { setOpen(!open) }

        // الأزرار: نسخ وإدراج
        fun pill(label: String, filled: Boolean, onTap: () -> Unit): TextView = TextView(ctx).apply {
            this.text = label
            setTextColor(if (filled) onAcc else acc)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(22), dp(11), dp(22), dp(11))
            background = if (filled) GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT, intArrayOf(p.accent2, acc)
            ).apply { cornerRadius = dp(22).toFloat() }
            else GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), withAlpha(acc, 190))
            }
            setOnClickListener { onTap() }
            pressFx(this)
        }
        val btns = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        btns.addView(pill(if (en) "Copy" else "نسخ", false) {
            if (out.isBlank()) {
                toast(if (en) "No translation yet" else "لا توجد ترجمة بعد")
            } else {
                ignored = out.trim()
                copyToClip(out)
                toast(if (en) "Translation copied" else "تم نسخ الترجمة")
            }
        }, LinearLayout.LayoutParams(0, wrap, 1f))
        val ilp = LinearLayout.LayoutParams(0, wrap, 1f)
        ilp.marginStart = dp(10)
        btns.addView(pill(if (en) "Insert" else "إدراج", true) {
            if (out.isBlank()) toast(if (en) "No translation yet" else "لا توجد ترجمة بعد")
            else if (insertText(out)) toast(if (en) "Inserted" else "تم الإدراج")
            else toast(if (en) "No active text field" else "لا يوجد حقل كتابة مفتوح")
        }, ilp)
        val blp = LinearLayout.LayoutParams(match, wrap)
        blp.topMargin = dp(14)
        root.addView(btns, blp)

        val lp = WindowManager.LayoutParams(
            dm.widthPixels - dp(24),
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
        lp.y = (dm.heightPixels * 0.07f).toInt()
        root.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_OUTSIDE) {
                hideCard()
                true
            } else false
        }
        try {
            wm.addView(root, lp)
            card = root
        } catch (e: Exception) {
            return
        }
        // دخول ناعم
        root.alpha = 0f
        root.translationY = -dp(26).toFloat()
        root.scaleX = 0.96f
        root.scaleY = 0.96f
        root.animate().alpha(1f).translationY(0f).scaleX(1f).scaleY(1f)
            .setDuration(240).setInterpolator(DecelerateInterpolator()).start()

        refreshDd()
        fillGrid()
        doTr()
    }

    fun hideCard() {
        token++
        card?.let { try { wm.removeView(it) } catch (e: Exception) { } }
        card = null
    }

    fun destroy() {
        hideBubble()
        hideCard()
    }
}
