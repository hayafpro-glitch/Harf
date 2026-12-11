package com.harf.keyboard

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.widget.Toast

/** يحمل نص الإملاء الصوتي من نشاط التعرف إلى لوحة المفاتيح. */
object VoiceBus {
    @Volatile var pending: String? = null
    fun put(s: String) { pending = s }
    fun take(): String? { val s = pending; pending = null; return s }
}

/**
 * نشاط شفاف يشغّل التعرف على الصوت من النظام (خدمة Google)، ثم يعيد النص للكيبورد.
 * لا يحتاج التطبيق إذن الميكروفون لأن واجهة التعرف تتبع خدمة النظام.
 */
class VoiceActivity : Activity() {

    private val REQ = 91

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val lang = intent.getStringExtra("lang") ?: if (Prefs.isEnglish(this)) "en-US" else "ar-SA"
        val enPrompt = Prefs.isEnglish(this) || lang.startsWith("en", ignoreCase = true)
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, lang)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
            putExtra(RecognizerIntent.EXTRA_PROMPT, if (enPrompt) "Speak now" else "تكلّم الآن")
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(i, REQ)
        } catch (e: ActivityNotFoundException) {
            val msg = if (Prefs.isEnglish(this)) "Voice dictation is unavailable on this device"
                else "الإملاء الصوتي غير متاح على هذا الجهاز"
            Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ && resultCode == RESULT_OK) {
            val t = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!t.isNullOrBlank()) VoiceBus.put(t.trim())
        }
        finish()
    }
}
