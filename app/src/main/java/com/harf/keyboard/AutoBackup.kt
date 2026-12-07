package com.harf.keyboard

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicBoolean

/**
 * نسخ احتياطي يومي تلقائي إلى ملف يختاره المستخدم من نافذة الملفات في النظام (ومنها Google Drive).
 * التطبيق لا يتصل بالإنترنت ولا يطلب حساباً: النظام هو من يكتب في المكان المختار.
 */
object AutoBackup {
    const val K_ON = "autoBackup"
    const val K_URI = "autoBackupUri"
    const val K_AT = "autoBackupAt"
    const val K_ERR = "autoBackupErr"
    const val K_TRY = "autoBackupTry"
    private const val DAY = 24L * 60 * 60 * 1000
    private const val RETRY = 60L * 60 * 1000
    private val busy = AtomicBoolean(false)

    private fun isOwnKey(k: String): Boolean =
        k == K_ON || k == K_URI || k == K_AT || k == K_ERR || k == K_TRY

    fun envelope(ctx: Context, cur: JSONObject, auto: Boolean = true): String {
        val data = JSONObject()
        val keys = cur.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            if (isOwnKey(k)) continue
            data.put(k, cur.get(k))
        }
        val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        fmt.timeZone = TimeZone.getTimeZone("UTC")
        val ver = try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: ""
        } catch (e: Exception) { "" }
        val out = JSONObject()
        out.put("app", "tolqar-keyboard")
        out.put("format", 1)
        out.put("exportedAt", fmt.format(Date()))
        out.put("appVersion", ver)
        out.put("auto", auto)
        out.put("data", data)
        return out.toString(1)
    }

    /** يكتب النسخة الآن في الملف المختار. يرجع true عند النجاح. */
    fun runNow(ctx: Context): Boolean {
        val cur = try { JSONObject(Prefs.load(ctx)) } catch (e: Exception) { return false }
        val uri = cur.optString(K_URI, "")
        if (uri.isEmpty()) return false
        val mark = JSONObject()
        mark.put(K_TRY, System.currentTimeMillis())
        Prefs.merge(ctx, mark.toString())
        return try {
            val os = ctx.contentResolver.openOutputStream(Uri.parse(uri), "wt")
                ?: throw Exception("no stream")
            os.use { it.write(envelope(ctx, cur).toByteArray(Charsets.UTF_8)) }
            val ok = JSONObject()
            ok.put(K_AT, System.currentTimeMillis())
            ok.put(K_ERR, "")
            Prefs.merge(ctx, ok.toString())
            true
        } catch (e: Exception) {
            val bad = JSONObject()
            bad.put(K_ERR, (e.message ?: "error").take(80))
            Prefs.merge(ctx, bad.toString())
            false
        }
    }

    /** يُستدعى من الكيبورد: إن كان مفعّلاً ومرّ يوم على آخر نسخة، ينسخ في خيط خلفي. */
    fun maybe(ctx: Context) {
        val app = ctx.applicationContext
        val cur = try { JSONObject(Prefs.load(app)) } catch (e: Exception) { return }
        if (!cur.optBoolean(K_ON, false) || cur.optString(K_URI, "").isEmpty()) return
        val now = System.currentTimeMillis()
        if (now - cur.optLong(K_AT, 0L) < DAY) return
        if (now - cur.optLong(K_TRY, 0L) < RETRY) return
        if (!busy.compareAndSet(false, true)) return
        Thread {
            try { runNow(app) } finally { busy.set(false) }
        }.start()
    }
}
