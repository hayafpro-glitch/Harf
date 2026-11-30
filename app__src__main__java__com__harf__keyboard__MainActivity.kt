package com.harf.keyboard

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/** شاشة الإعداد: تفعيل اللوحة، اختيارها، وتجربتها. */
class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var btnEnable: Button
    private lateinit var btnPick: Button

    private val bg = Color.parseColor("#0D1117")
    private val panel = Color.parseColor("#161B22")
    private val accent = Color.parseColor("#2FBF8F")
    private val cText = Color.parseColor("#E8ECF1")
    private val cMuted = Color.parseColor("#8A94A3")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            setPadding(dp(22), dp(36), dp(22), dp(28))
        }

        root.addView(TextView(this).apply {
            this.text = "ح"
            setTextColor(Color.parseColor("#03130D"))
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = round(accent, 18)
        }, LinearLayout.LayoutParams(dp(64), dp(64)))

        root.addView(label("حَرْف", 28f, cText, true).apply { setPadding(0, dp(14), 0, 0) })
        root.addView(label("لوحة مفاتيح عربية ذكية", 15f, cMuted, false).apply { setPadding(0, dp(2), 0, dp(24)) })

        btnEnable = button("١. فعّل لوحة حرف") {
            startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
        }
        root.addView(btnEnable, lp(top = 0))

        btnPick = button("٢. اختر حرف كلوحة أساسية") {
            imm().showInputMethodPicker()
        }
        root.addView(btnPick, lp(top = 12))

        status = label("", 14f, cMuted, false).apply { setPadding(0, dp(14), 0, dp(20)) }
        root.addView(status)

        root.addView(label("جرّب هنا", 15f, cText, true).apply { setPadding(0, 0, 0, dp(8)) })
        root.addView(EditText(this).apply {
            hint = "اكتب أي شيء…"
            setHintTextColor(cMuted)
            setTextColor(cText)
            textSize = 18f
            minLines = 3
            gravity = Gravity.TOP or Gravity.START
            textDirection = View.TEXT_DIRECTION_FIRST_STRONG_RTL
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            background = round(panel, 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))

        root.addView(label(
            "• اضغط مطولاً على «ا» لـ أ إ آ، وعلى «ي» لـ ئ ى\n" +
            "• اسحب على المسافة لتحريك المؤشر\n" +
            "• ضغط مطوّل على المسافة = التبديل للوحة مفاتيح أخرى\n" +
            "• 🌐 للتبديل عربي/English، وضغط مطوّل عليه للإعدادات",
            13.5f, cMuted, false
        ).apply { setPadding(0, dp(18), 0, 0); setLineSpacing(0f, 1.5f) })

        setContentView(ScrollView(this).apply {
            setBackgroundColor(bg)
            isFillViewport = true
            addView(root)
        })
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) refresh()
    }

    private fun refresh() {
        val enabled = imm().enabledInputMethodList.any { it.packageName == packageName }
        val current = Settings.Secure.getString(contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD) ?: ""
        val selected = current.startsWith("$packageName/")
        btnEnable.alpha = if (enabled) 0.45f else 1f
        btnPick.isEnabled = enabled
        btnPick.alpha = if (enabled && !selected) 1f else 0.45f
        status.text = when {
            selected -> "✓ حرف هي لوحة المفاتيح الحالية — جاهزة في كل التطبيقات"
            enabled -> "✓ تم التفعيل — الآن اختر «حرف» من القائمة"
            else -> "اللوحة غير مفعّلة بعد. فعّل «حرف» من الإعدادات ثم ارجع هنا."
        }
        status.setTextColor(if (selected) accent else cMuted)
    }

    // ---------------------------------------------------------------- ui helpers

    private fun imm() = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager

    private fun dp(v: Int) = (v * resources.displayMetrics.density + 0.5f).toInt()

    private fun round(color: Int, r: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(r).toFloat()
    }

    private fun label(s: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = s
        textSize = size
        setTextColor(color)
        if (bold) typeface = Typeface.DEFAULT_BOLD
    }

    private fun button(s: String, onClick: () -> Unit) = Button(this).apply {
        text = s
        isAllCaps = false
        textSize = 16f
        setTextColor(Color.parseColor("#03130D"))
        typeface = Typeface.DEFAULT_BOLD
        background = round(accent, 14)
        stateListAnimator = null
        setOnClickListener { onClick() }
    }

    private fun lp(top: Int) = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT, dp(54)
    ).apply { topMargin = dp(top) }
}
