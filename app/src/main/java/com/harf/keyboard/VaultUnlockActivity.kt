package com.harf.keyboard

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle

/**
 * نشاط شفاف يطلب من النظام تأكيد الهوية (بصمة أو وجه أو رمز القفل) قبل أن تُفتح الخزنة من الكيبورد.
 * يعمل في عملية الكيبورد نفسها (:ime) فتصل النتيجة إليه مباشرة.
 */
class VaultUnlockActivity : Activity() {

    private val REQ = 93

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (savedInstanceState != null) return
        val km = getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager
        val en = Prefs.isEnglish(this)
        val i: Intent? = if (km.isDeviceSecure) {
            km.createConfirmDeviceCredentialIntent(
                if (en) "TOLQAR Vault" else "خزنة تولقار",
                if (en) "Verify your identity to unlock passwords" else "أكّد هويتك لفتح كلمات المرور"
            )
        } else null
        if (i == null) {
            // لا قفل شاشة على الجهاز: لا توجد وسيلة تحقق، نسمح بالفتح (والتطبيق يحذّر المستخدم).
            VaultGate.mark()
            VaultGate.listener?.invoke(true)
            finish()
            return
        }
        try {
            @Suppress("DEPRECATION")
            startActivityForResult(i, REQ)
        } catch (e: Exception) {
            VaultGate.listener?.invoke(false)
            finish()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQ) {
            val ok = resultCode == RESULT_OK
            if (ok) VaultGate.mark()
            VaultGate.listener?.invoke(ok)
        }
        finish()
    }
}
