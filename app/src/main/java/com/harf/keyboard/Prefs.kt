package com.harf.keyboard

import android.content.Context
import org.json.JSONObject
import java.io.File
import java.io.RandomAccessFile
import java.util.Locale

/**
 * تخزين الإعدادات في ملف واحد يشاركه التطبيق ولوحة المفاتيح (وهما في عمليتين مختلفتين)،
 * مع قفل ملف عند الكتابة وكتابة ذرّية، ليرى كل طرف آخر التغييرات فوراً.
 */
object Prefs {
    private const val FILE = "harf_settings.json"
    private const val LOCK = "harf_settings.lock"
    private const val OLD_FILE = "harf_prefs"

    /** لغة النظام الحالية: "ar" للعربية، وإلا "en". */
    fun systemLang(): String =
        if (Locale.getDefault().language.equals("ar", ignoreCase = true)) "ar" else "en"

    /** لغة واجهة التطبيق الفعلية ("ar" أو "en") بناءً على اختيار المستخدم أو لغة النظام. */
    fun uiLang(ctx: Context): String {
        val pref = try { JSONObject(load(ctx)).optString("uiLang", "auto") } catch (e: Exception) { "auto" }
        return when (pref) {
            "ar", "en" -> pref
            else -> systemLang()
        }
    }

    fun isEnglish(ctx: Context): Boolean = uiLang(ctx) == "en"

    private fun read(ctx: Context): String? = try {
        val f = File(ctx.filesDir, FILE)
        if (f.exists()) f.readText(Charsets.UTF_8) else null
    } catch (e: Exception) { null }

    fun load(ctx: Context): String {
        val cur = read(ctx)
        if (!cur.isNullOrBlank()) return cur
        // ترحيل من التخزين القديم (الإصدارات السابقة)
        return ctx.getSharedPreferences(OLD_FILE, Context.MODE_PRIVATE).getString("settings", null) ?: "{}"
    }

    /** يدمج المفاتيح الجديدة مع المحفوظة دون مسح الباقي. */
    fun merge(ctx: Context, json: String) {
        val add = try { JSONObject(json) } catch (e: Exception) { return }
        synchronized(this) {
            try {
                RandomAccessFile(File(ctx.filesDir, LOCK), "rw").use { raf ->
                    val lock = raf.channel.lock()
                    try {
                        val cur = try { JSONObject(load(ctx)) } catch (e: Exception) { JSONObject() }
                        val keys = add.keys()
                        while (keys.hasNext()) {
                            val k = keys.next()
                            cur.put(k, add.get(k))
                        }
                        val target = File(ctx.filesDir, FILE)
                        val tmp = File(ctx.filesDir, "$FILE.tmp")
                        tmp.writeText(cur.toString(), Charsets.UTF_8)
                        if (!tmp.renameTo(target)) {
                            target.writeText(cur.toString(), Charsets.UTF_8)
                            tmp.delete()
                        }
                    } finally {
                        lock.release()
                    }
                }
            } catch (e: Exception) { }
        }
    }
}
