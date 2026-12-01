package com.harf.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import org.json.JSONObject

/** ScrollView بحدّ أقصى للارتفاع، حتى لا تطول النافذة مع النصوص الكبيرة. */
private class MaxScroll(c: Context, private val maxH: Int) : ScrollView(c) {
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxH, View.MeasureSpec.AT_MOST))
    }
}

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
    }

    private val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val main = Handler(Looper.getMainLooper())
    private var bubble: View? = null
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
                .setPrimaryClip(ClipData.newPlainText("hayaf", s))
        } catch (e: Exception) { }
    }

    // ------------------------------------------------------------ الزر العائم

    fun showBubble(clip: String) {
        if (!canDraw(ctx)) return
        hideBubble()
        val r = dp(26).toFloat()
        val row = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(16), dp(11), dp(18), dp(11))
            background = GradientDrawable().apply {
                setColor(0xFF1E88E5.toInt())
                cornerRadii = floatArrayOf(r, r, 0f, 0f, 0f, 0f, r, r)
            }
            elevation = dp(6).toFloat()
        }
        val icon = ImageView(ctx).apply { setImageResource(R.drawable.ic_translate) }
        row.addView(icon, LinearLayout.LayoutParams(dp(26), dp(26)))
        val label = TextView(ctx).apply {
            this.text = "ترجمه"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val llp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        )
        llp.marginStart = dp(8)
        row.addView(label, llp)
        row.setOnClickListener {
            hideBubble()
            openCard(clip)
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        lp.gravity = Gravity.TOP or Gravity.RIGHT
        lp.x = 0
        lp.y = (ctx.resources.displayMetrics.heightPixels * 0.30f).toInt()
        try {
            wm.addView(row, lp)
            bubble = row
        } catch (e: Exception) {
            return
        }
        val run = Runnable { hideBubble() }
        hideRun = run
        main.postDelayed(run, 8000)
    }

    fun hideBubble() {
        hideRun?.let { main.removeCallbacks(it) }
        hideRun = null
        bubble?.let { try { wm.removeView(it) } catch (e: Exception) { } }
        bubble = null
    }

    // ------------------------------------------------------------ نافذة الترجمة

    fun openCard(src: String) {
        if (!canDraw(ctx)) return
        hideCard()
        val night = (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val bg = if (night) 0xFF2B2D31.toInt() else 0xFFFFFFFF.toInt()
        val fg = if (night) 0xFFF1F1F1.toInt() else 0xFF1B1B1B.toInt()
        val sub = if (night) 0xFF9AA0A8.toInt() else 0xFF6B7280.toInt()
        val acc = if (night) 0xFF6DB3FF.toInt() else 0xFF1E88E5.toInt()
        val onAcc = if (night) 0xFF0B1B2B.toInt() else Color.WHITE
        val line = if (night) 0xFF45484E.toInt() else 0xFFE2E5E9.toInt()
        val dm = ctx.resources.displayMetrics
        val wrap = LinearLayout.LayoutParams.WRAP_CONTENT
        val match = LinearLayout.LayoutParams.MATCH_PARENT

        val root = LinearLayout(ctx).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(18), dp(14), dp(18), dp(14))
            background = GradientDrawable().apply {
                setColor(bg)
                cornerRadius = dp(20).toFloat()
            }
            elevation = dp(10).toFloat()
        }

        // الرأس: العنوان وزر الإغلاق
        val head = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(ctx).apply {
            this.text = "ترجمة هياف"
            setTextColor(fg)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = Typeface.DEFAULT_BOLD
        }
        val close = TextView(ctx).apply {
            this.text = "✕"
            setTextColor(sub)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            setPadding(dp(10), dp(4), dp(10), dp(4))
            setOnClickListener { hideCard() }
        }
        head.addView(title, LinearLayout.LayoutParams(0, wrap, 1f))
        head.addView(close)
        root.addView(head)

        // النص الأصلي واللغة المكتشفة
        val det = TextView(ctx).apply {
            this.text = "الكشف عن اللغة…"
            setTextColor(sub)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setPadding(0, dp(6), 0, dp(4))
        }
        root.addView(det)
        val srcTv = TextView(ctx).apply {
            this.text = src
            setTextColor(fg)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            textAlignment = View.TEXT_ALIGNMENT_TEXT_START
            setPadding(0, dp(2), 0, dp(8))
        }
        val srcSc = MaxScroll(ctx, dp(130))
        srcSc.addView(srcTv)
        root.addView(srcSc)

        val divider = View(ctx).apply { setBackgroundColor(line) }
        root.addView(divider, LinearLayout.LayoutParams(match, dp(1)))

        // اختيار لغة الهدف
        val chipsRow = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(10), 0, dp(6))
        }
        val chipsSc = HorizontalScrollView(ctx).apply {
            isHorizontalScrollBarEnabled = false
            addView(chipsRow)
        }
        root.addView(chipsSc)

        // الترجمة
        val outTv = TextView(ctx).apply {
            this.text = "جاري الترجمة…"
            setTextColor(acc)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            textAlignment = View.TEXT_ALIGNMENT_TEXT_START
            setPadding(0, dp(2), 0, dp(8))
        }
        val outSc = MaxScroll(ctx, dp(170))
        outSc.addView(outTv)
        root.addView(outSc)

        // الحالة
        val prefs = try { JSONObject(Prefs.load(ctx)) } catch (e: Exception) { JSONObject() }
        val pref = prefs.optString("trTo", "auto")
        var auto = pref.isBlank() || pref == "auto"
        val hasAr = src.any { it in '\u0600'..'\u06FF' }
        var target = if (auto) (if (hasAr) "en" else "ar") else pref
        var retried = false
        var out = ""

        val chipViews = mutableListOf<Pair<String, TextView>>()
        fun paintChips() {
            for ((code, tv) in chipViews) {
                val on = code == target
                tv.setTextColor(if (on) onAcc else fg)
                (tv.background as GradientDrawable).setColor(if (on) acc else line)
            }
        }

        fun doTr() {
            val id = ++token
            val to = target
            outTv.text = "جاري الترجمة…"
            det.text = "الكشف عن اللغة…"
            out = ""
            Thread {
                var res: Translator.Result? = null
                try { res = Translator.translate(src, to) } catch (e: Exception) { }
                main.post {
                    if (id != token || card == null) return@post
                    val r = res
                    if (r == null) {
                        outTv.text = "تعذّرت الترجمة، تأكد من الإنترنت"
                        det.text = "—"
                        return@post
                    }
                    // النص بلغة الهدف نفسها: بدّل الهدف مرة واحدة
                    if (auto && !retried && r.lang.isNotEmpty() &&
                        r.lang.substringBefore('-') == to.substringBefore('-')
                    ) {
                        retried = true
                        target = if (to == "ar") "en" else "ar"
                        paintChips()
                        doTr()
                        return@post
                    }
                    out = r.text
                    outTv.text = r.text
                    det.text = if (r.lang.isNotEmpty())
                        "اللغة المكتشفة: " + (LN[r.lang] ?: LN[r.lang.substringBefore('-')] ?: r.lang)
                    else "—"
                }
            }.start()
        }

        for ((code, name) in LANGS) {
            val tv = TextView(ctx).apply {
                this.text = name
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setPadding(dp(14), dp(7), dp(14), dp(7))
                background = GradientDrawable().apply { cornerRadius = dp(16).toFloat() }
                setOnClickListener {
                    target = code
                    auto = false
                    retried = true
                    paintChips()
                    doTr()
                }
            }
            val clp = LinearLayout.LayoutParams(wrap, wrap)
            clp.marginEnd = dp(8)
            chipsRow.addView(tv, clp)
            chipViews.add(code to tv)
        }

        // الأزرار: نسخ وإدراج
        fun pill(label: String, onTap: () -> Unit): TextView = TextView(ctx).apply {
            this.text = label
            setTextColor(acc)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(10), dp(20), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(20).toFloat()
                setStroke(dp(1), acc)
            }
            setOnClickListener { onTap() }
        }
        val btns = LinearLayout(ctx).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(4), 0, 0)
        }
        btns.addView(pill("نسخ") {
            if (out.isBlank()) {
                toast("لا توجد ترجمة بعد")
            } else {
                ignored = out.trim()
                copyToClip(out)
                toast("تم نسخ الترجمة")
            }
        })
        val ilp = LinearLayout.LayoutParams(wrap, wrap)
        ilp.marginStart = dp(10)
        btns.addView(pill("إدراج") {
            if (out.isBlank()) toast("لا توجد ترجمة بعد")
            else if (insertText(out)) toast("تم الإدراج")
            else toast("لا يوجد حقل كتابة مفتوح")
        }, ilp)
        root.addView(btns)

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
        paintChips()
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
