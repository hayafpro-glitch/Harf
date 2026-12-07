package com.harf.keyboard

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/**
 * أدوات الخزنة المشتركة بين التطبيق والكيبورد والملء التلقائي:
 * مطابقة الحسابات مع المواقع والتطبيقات، ورموز التحقق بخطوتين (TOTP).
 */
object VaultTools {

    /** تطبيقات معروفة ← مواقعها، ليُعرف الحساب المحفوظ باسم الموقع حين تفتح تطبيقه. */
    private val APP_DOMAINS: Map<String, List<String>> = mapOf(
        "com.twitter.android" to listOf("x.com", "twitter.com"),
        "com.instagram.android" to listOf("instagram.com"),
        "com.facebook.katana" to listOf("facebook.com"),
        "com.facebook.lite" to listOf("facebook.com"),
        "com.whatsapp" to listOf("whatsapp.com"),
        "org.telegram.messenger" to listOf("telegram.org"),
        "com.snapchat.android" to listOf("snapchat.com"),
        "com.zhiliaoapp.musically" to listOf("tiktok.com"),
        "com.ss.android.ugc.trill" to listOf("tiktok.com"),
        "com.google.android.youtube" to listOf("youtube.com", "google.com"),
        "com.google.android.gm" to listOf("google.com", "gmail.com"),
        "com.linkedin.android" to listOf("linkedin.com"),
        "com.netflix.mediaclient" to listOf("netflix.com"),
        "com.amazon.mShop.android.shopping" to listOf("amazon.com", "amazon.sa", "amazon.ae"),
        "com.spotify.music" to listOf("spotify.com"),
        "com.discord" to listOf("discord.com"),
        "com.reddit.frontpage" to listOf("reddit.com"),
        "com.pinterest" to listOf("pinterest.com"),
        "com.microsoft.office.outlook" to listOf("outlook.com", "live.com", "microsoft.com"),
        "com.github.android" to listOf("github.com"),
        "com.paypal.android.p2pmobile" to listOf("paypal.com"),
        "com.binance.dev" to listOf("binance.com"),
        "com.openai.chatgpt" to listOf("openai.com", "chatgpt.com")
    )

    /** المتصفحات: المطابقة فيها بالموقع فقط وليس باسم التطبيق. */
    private val BROWSERS = setOf(
        "com.android.chrome", "org.mozilla.firefox", "com.brave.browser", "com.microsoft.emmx",
        "com.opera.browser", "com.sec.android.app.sbrowser", "com.kiwibrowser.browser",
        "com.duckduckgo.mobile.android", "org.chromium.chrome"
    )

    fun isBrowser(pkg: String): Boolean = BROWSERS.contains(pkg)

    /** يستخرج النطاق من رابط أو نص (بدون www وبدون مسار). يرجع "" إن لم يكن نطاقاً. */
    fun domainOf(raw: String): String {
        var s = raw.trim().lowercase()
        if (s.isEmpty()) return ""
        val i = s.indexOf("://")
        if (i >= 0) s = s.substring(i + 3)
        val cut = s.indexOfAny(charArrayOf('/', '?', '#', ':'))
        if (cut >= 0) s = s.substring(0, cut)
        if (s.startsWith("www.")) s = s.substring(4)
        else if (s.startsWith("m.")) s = s.substring(2)
        s = s.trim('.')
        return if (s.contains('.') && !s.contains(' ')) s else ""
    }

    private fun sameSite(a: String, b: String): Boolean {
        if (a.isEmpty() || b.isEmpty()) return false
        return a == b || a.endsWith(".$b") || b.endsWith(".$a")
    }

    fun appLabel(ctx: Context, pkg: String): String {
        if (pkg.isEmpty()) return ""
        return try {
            val pm = ctx.packageManager
            @Suppress("DEPRECATION")
            pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
        } catch (e: Exception) {
            ""
        }
    }

    /** درجة تطابق عنصر من الخزنة مع تطبيق (pkg) أو موقع (web). 10 = تطابق مؤكد، 0 = لا تطابق. */
    fun score(o: JSONObject, pkg: String, web: String, label: String): Int {
        val w = o.optString("w").trim()
        val wl = w.lowercase()
        val t = o.optString("t").trim().lowercase()
        var best = 0
        if (pkg.isNotEmpty() && wl == pkg.lowercase()) best = 10
        if (web.isNotEmpty()) {
            if (sameSite(domainOf(web), domainOf(w))) best = maxOf(best, 10)
        }
        if (pkg.isNotEmpty() && w.isNotEmpty()) {
            val id = domainOf(w)
            val known = APP_DOMAINS[pkg]
            if (id.isNotEmpty() && known != null && known.any { sameSite(it, id) }) best = maxOf(best, 8)
        }
        if (web.isEmpty() && !isBrowser(pkg)) {
            val lb = label.trim().lowercase()
            if (lb.length >= 3 && (t.contains(lb) || wl.contains(lb))) best = maxOf(best, 5)
            if (best < 4 && lb.isNotEmpty() && t.length >= 3 && lb.contains(t)) best = maxOf(best, 4)
        }
        return best
    }

    /** حسابات الخزنة المناسبة للتطبيق أو الموقع، الأقوى تطابقاً أولاً. */
    fun matching(ctx: Context, pkg: String, web: String): List<JSONObject> {
        val raw = Vault.load(ctx)
        if (raw.isEmpty()) return emptyList()
        return try {
            val label = if (web.isEmpty()) appLabel(ctx, pkg) else ""
            val arr = JSONArray(raw)
            val out = ArrayList<Pair<Int, JSONObject>>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val c = o.optString("c")
                if (c != "pw" && c.isNotEmpty()) continue
                val s = score(o, pkg, web, label)
                if (s >= 4) out.add(Pair(s, o))
            }
            out.sortByDescending { it.first }
            out.map { it.second }
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ------------------------------------------------------------------ TOTP (RFC 6238)

    private const val B32 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    private fun b32(s: String): ByteArray? {
        val clean = s.uppercase().filter { B32.indexOf(it) >= 0 }
        if (clean.isEmpty()) return null
        val out = ByteArrayOutputStream()
        var buf = 0
        var bits = 0
        for (ch in clean) {
            buf = (buf shl 5) or B32.indexOf(ch)
            bits += 5
            if (bits >= 8) {
                bits -= 8
                out.write((buf shr bits) and 0xFF)
            }
        }
        val r = out.toByteArray()
        return if (r.isEmpty()) null else r
    }

    /** رمز التحقق الحالي (6 أرقام) من مفتاح base32 أو رابط otpauth://. "" إن كان المفتاح غير صالح. */
    fun totp(secretRaw: String, nowMs: Long = System.currentTimeMillis()): String {
        var s = secretRaw.trim()
        if (s.startsWith("otpauth://", ignoreCase = true)) {
            val m = Regex("[?&]secret=([^&]+)", RegexOption.IGNORE_CASE).find(s)
            s = m?.groupValues?.get(1) ?: ""
        }
        val key = b32(s) ?: return ""
        return try {
            val counter = nowMs / 1000L / 30L
            val msg = ByteBuffer.allocate(8).putLong(counter).array()
            val mac = Mac.getInstance("HmacSHA1")
            mac.init(SecretKeySpec(key, "HmacSHA1"))
            val h = mac.doFinal(msg)
            val off = h[h.size - 1].toInt() and 0x0F
            val bin = ((h[off].toInt() and 0x7F) shl 24) or
                    ((h[off + 1].toInt() and 0xFF) shl 16) or
                    ((h[off + 2].toInt() and 0xFF) shl 8) or
                    (h[off + 3].toInt() and 0xFF)
            (bin % 1_000_000).toString().padStart(6, '0')
        } catch (e: Exception) {
            ""
        }
    }

    fun totpLeft(nowMs: Long = System.currentTimeMillis()): Int = 30 - ((nowMs / 1000L) % 30L).toInt()
}
