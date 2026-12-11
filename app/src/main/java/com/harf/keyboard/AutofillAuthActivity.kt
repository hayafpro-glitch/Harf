package com.harf.keyboard

import android.annotation.TargetApi
import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Parcelable
import android.service.autofill.Dataset
import android.service.autofill.FillResponse
import android.view.autofill.AutofillId
import android.view.autofill.AutofillManager
import android.view.autofill.AutofillValue
import android.widget.RemoteViews
import org.json.JSONArray

/**
 * شاشة التأكيد قبل الملء التلقائي: بصمة أو وجه أو رمز القفل، ثم تُسلَّم البيانات للنظام ليعبّيها في الحقول.
 * لا تُقرأ كلمة السر ولا تُرسل قبل نجاح التحقق.
 */
@TargetApi(Build.VERSION_CODES.O)
class AutofillAuthActivity : Activity() {

    companion object {
        const val X_USER = "tq_uid"
        const val X_PASS = "tq_pid"
        const val X_IDS = "tq_ids"
    }

    private val REQ = 94

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        if (!km.isDeviceSecure) {
            deliver()
            return
        }
        val en = Prefs.isEnglish(this)
        val i: Intent? = km.createConfirmDeviceCredentialIntent(
            if (en) "Passwords · TOLQAR" else "كلمات المرور · تولقار",
            if (en) "Verify your identity to autofill account" else "أكّد هويتك لتعبئة الحساب"
        )
        if (i == null) {
            setResult(RESULT_CANCELED)
            finish()
            return
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(i, REQ)
        } catch (e: Exception) {
            setResult(RESULT_CANCELED)
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ) {
            if (resultCode == RESULT_OK) {
                deliver()
            } else {
                setResult(RESULT_CANCELED)
                finish()
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun deliver() {
        try {
            val uid: AutofillId? = intent.getParcelableExtra(X_USER)
            val pid: AutofillId? = intent.getParcelableExtra(X_PASS)
            val ids = intent.getStringArrayExtra(X_IDS) ?: emptyArray()
            val raw = Vault.load(this)
            if (raw.isEmpty() || ids.isEmpty()) {
                setResult(RESULT_CANCELED)
                finish()
                return
            }
            val arr = JSONArray(raw)
            val sets = ArrayList<Dataset>()
            for (k in 0 until arr.length()) {
                val o = arr.optJSONObject(k) ?: continue
                if (!ids.contains(o.optString("id"))) continue
                val u = o.optString("u")
                val p = o.optString("p")
                val rv = RemoteViews(packageName, R.layout.autofill_item)
                val fallbackTitle = if (Prefs.isEnglish(this)) "Account" else "حساب"
                rv.setTextViewText(R.id.af_title, o.optString("t").ifEmpty { fallbackTitle })
                rv.setTextViewText(R.id.af_sub, u.ifEmpty { "••••••••" })
                val d = Dataset.Builder(rv)
                var n = 0
                if (uid != null && u.isNotEmpty()) {
                    d.setValue(uid, AutofillValue.forText(u))
                    n++
                }
                if (pid != null && p.isNotEmpty()) {
                    d.setValue(pid, AutofillValue.forText(p))
                    n++
                }
                if (n > 0) sets.add(d.build())
            }
            if (sets.isEmpty()) {
                setResult(RESULT_CANCELED)
                finish()
                return
            }
            val result: Parcelable = if (sets.size == 1) {
                sets[0]
            } else {
                val b = FillResponse.Builder()
                for (d in sets) b.addDataset(d)
                b.build()
            }
            val data = Intent().putExtra(AutofillManager.EXTRA_AUTHENTICATION_RESULT, result)
            setResult(RESULT_OK, data)
        } catch (e: Exception) {
            setResult(RESULT_CANCELED)
        }
        finish()
    }
}
