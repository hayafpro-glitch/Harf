package com.harf.keyboard

import android.annotation.TargetApi
import android.app.PendingIntent
import android.app.assist.AssistStructure
import android.content.Intent
import android.os.Build
import android.os.CancellationSignal
import android.service.autofill.AutofillService
import android.service.autofill.FillCallback
import android.service.autofill.FillRequest
import android.service.autofill.FillResponse
import android.service.autofill.SaveCallback
import android.service.autofill.SaveInfo
import android.service.autofill.SaveRequest
import android.text.InputType
import android.view.View
import android.view.autofill.AutofillId
import android.widget.RemoteViews
import org.json.JSONArray
import org.json.JSONObject

/**
 * الملء التلقائي لكلمات المرور في المواقع والتطبيقات.
 * - يتعرف على حقلي المعرّف وكلمة السر في أي تطبيق أو متصفح.
 * - يعرض اقتراحاً واحداً «كلمات المرور · تولقار» دون كشف أي سر، وعند الضغط عليه يُطلب التحقق بالبصمة أو رمز القفل.
 * - بعد تسجيل دخول جديد أو تغيير كلمة السر يعرض النظام حفظها في الخزنة.
 * كل شيء يبقى على الجهاز ولا يمر على أي خادم.
 */
@TargetApi(Build.VERSION_CODES.O)
class VaultAutofillService : AutofillService() {

    private class Found {
        var userId: AutofillId? = null
        var passId: AutofillId? = null
        var userVal = ""
        var passVal = ""
        var pkg = ""
        var web = ""
        var lastUser: AutofillId? = null
        var lastUserVal = ""
    }

    private var req = 0

    private fun parse(st: AssistStructure): Found {
        val f = Found()
        f.pkg = st.activityComponent?.packageName ?: ""
        for (i in 0 until st.windowNodeCount) walk(st.getWindowNodeAt(i).rootViewNode, f)
        if (f.passId == null && f.lastUser != null) {
            f.userId = f.lastUser
            f.userVal = f.lastUserVal
        }
        return f
    }

    private fun walk(n: AssistStructure.ViewNode, f: Found) {
        val wd = n.webDomain
        if (!wd.isNullOrEmpty() && f.web.isEmpty()) f.web = wd
        val id = n.autofillId
        if (id != null && n.autofillType == View.AUTOFILL_TYPE_TEXT) {
            val kind = classify(n)
            if (kind != 0) {
                val v = try {
                    val av = n.autofillValue
                    if (av != null && av.isText) av.textValue.toString() else ""
                } catch (e: Exception) {
                    ""
                }
                if (kind == 2) {
                    if (f.passId == null) {
                        f.passId = id
                        f.passVal = v
                        f.userId = f.lastUser
                        f.userVal = f.lastUserVal
                    }
                } else if (f.passId == null) {
                    f.lastUser = id
                    f.lastUserVal = v
                }
            }
        }
        for (i in 0 until n.childCount) walk(n.getChildAt(i), f)
    }

    /** 0 = ليس حقل دخول، 1 = معرّف (مستخدم/بريد/جوال)، 2 = كلمة سر. */
    private fun classify(n: AssistStructure.ViewNode): Int {
        val hints = n.autofillHints?.map { it.lowercase() } ?: emptyList()
        if (hints.any { it.startsWith("creditcard") || it.startsWith("postal") }) return 0
        val txt = ((n.idEntry ?: "") + " " + (n.hint ?: "")).lowercase()
        var htmlType = ""
        var htmlName = ""
        n.htmlInfo?.attributes?.forEach { a ->
            val k = (a.first ?: "").lowercase()
            val v = (a.second ?: "").lowercase()
            when (k) {
                "type" -> htmlType = v
                "name", "id", "autocomplete", "placeholder" -> htmlName += " $v"
            }
        }
        val inp = n.inputType
        val cls = inp and InputType.TYPE_MASK_CLASS
        val variation = inp and InputType.TYPE_MASK_VARIATION
        val isText = cls == InputType.TYPE_CLASS_TEXT
        val passInput = isText && (variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
        val numPass = cls == InputType.TYPE_CLASS_NUMBER && (inp and InputType.TYPE_NUMBER_VARIATION_PASSWORD) != 0
        if (hints.any { it.contains("password") } || htmlType == "password" || passInput || numPass) return 2
        val key = "$txt $htmlName"
        if (key.contains("password") || key.contains("passwd") || key.contains("pwd") || key.contains("كلمة السر") || key.contains("كلمة المرور")) return 2
        val emailInput = isText && (variation == InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS ||
                variation == InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS)
        val userHint = hints.any { it.contains("username") || it.contains("email") || it == "phone" || it.contains("phonenumber") }
        val words = listOf("user", "email", "e-mail", "mail", "login", "signin", "phone", "mobile",
            "اسم المستخدم", "البريد", "الجوال", "الهاتف", "تسجيل الدخول")
        val userText = words.any { key.contains(it) }
        if (userHint || emailInput || htmlType == "email" || htmlType == "tel" || userText) return 1
        return 0
    }

    private fun nextReq(): Int {
        req++
        return (System.currentTimeMillis() and 0x3FFFFFFF).toInt() + req
    }

    override fun onFillRequest(request: FillRequest, cancellationSignal: CancellationSignal, callback: FillCallback) {
        try {
            val ctxs = request.fillContexts
            val f = parse(ctxs[ctxs.size - 1].structure)
            val uid = f.userId
            val pid = f.passId
            if (f.pkg == packageName || (uid == null && pid == null)) {
                callback.onSuccess(null)
                return
            }
            val found = VaultTools.matching(this, f.pkg, f.web)
            val b = FillResponse.Builder()
            var any = false
            if (found.isNotEmpty()) {
                val ids = ArrayList<AutofillId>()
                if (uid != null) ids.add(uid)
                if (pid != null) ids.add(pid)
                val i = Intent(this, AutofillAuthActivity::class.java)
                i.putExtra(AutofillAuthActivity.X_USER, uid)
                i.putExtra(AutofillAuthActivity.X_PASS, pid)
                i.putExtra(AutofillAuthActivity.X_IDS, found.map { it.optString("id") }.toTypedArray())
                var flags = PendingIntent.FLAG_CANCEL_CURRENT
                if (Build.VERSION.SDK_INT >= 31) flags = flags or PendingIntent.FLAG_MUTABLE
                val pi = PendingIntent.getActivity(this, nextReq(), i, flags)
                val rv = RemoteViews(packageName, R.layout.autofill_item)
                val en = Prefs.isEnglish(this)
                rv.setTextViewText(R.id.af_title, if (en) "Passwords · TOLQAR" else "كلمات المرور · تولقار")
                rv.setTextViewText(
                    R.id.af_sub,
                    if (en) {
                        if (found.size == 1) found[0].optString("t") + " — Tap to verify"
                        else "${found.size} matching accounts — Tap to verify"
                    } else {
                        if (found.size == 1) found[0].optString("t") + " — اضغط للتأكيد ببصمتك"
                        else "${found.size} حسابات مطابقة — اضغط للتأكيد ببصمتك"
                    }
                )
                b.setAuthentication(ids.toTypedArray(), pi.intentSender, rv)
                any = true
            }
            if (pid != null) {
                val sb = SaveInfo.Builder(SaveInfo.SAVE_DATA_TYPE_PASSWORD, arrayOf(pid))
                if (uid != null) sb.setOptionalIds(arrayOf(uid))
                b.setSaveInfo(sb.build())
                any = true
            }
            callback.onSuccess(if (any) b.build() else null)
        } catch (e: Exception) {
            callback.onFailure(null)
        }
    }

    override fun onSaveRequest(request: SaveRequest, callback: SaveCallback) {
        try {
            val ctxs = request.fillContexts
            val f = parse(ctxs[ctxs.size - 1].structure)
            if (f.passVal.isEmpty() || f.pkg == packageName) {
                callback.onSuccess()
                return
            }
            val cur = Vault.load(this)
            if (cur.isEmpty()) {
                callback.onFailure(null)
                return
            }
            val arr = JSONArray(cur)
            val label = if (f.web.isEmpty()) VaultTools.appLabel(this, f.pkg) else ""
            var done = false
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                if (o.optString("c") != "pw") continue
                if (VaultTools.score(o, f.pkg, f.web, label) >= 8 && o.optString("u").equals(f.userVal, ignoreCase = true)) {
                    if (o.optString("p") != f.passVal) {
                        o.put("p", f.passVal.take(200))
                        o.put("ts", System.currentTimeMillis())
                    }
                    done = true
                    break
                }
            }
            if (!done) {
                val site = if (f.web.isNotEmpty()) VaultTools.domainOf(f.web).ifEmpty { f.web } else f.pkg
                val o = JSONObject()
                o.put("id", java.lang.Long.toString(System.currentTimeMillis(), 36) +
                        java.lang.Long.toString((Math.random() * 1.0e9).toLong(), 36))
                o.put("c", "pw")
                o.put("t", label.ifEmpty { site }.take(60))
                o.put("u", f.userVal.take(200))
                o.put("p", f.passVal.take(200))
                o.put("w", site.take(200))
                o.put("n", "")
                o.put("ts", System.currentTimeMillis())
                arr.put(o)
            }
            if (Vault.save(this, arr.toString())) callback.onSuccess() else callback.onFailure(null)
        } catch (e: Exception) {
            callback.onFailure(null)
        }
    }
}
