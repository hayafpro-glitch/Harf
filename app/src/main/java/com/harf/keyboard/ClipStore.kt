package com.harf.keyboard

import android.content.Context
import java.io.File

/**
 * سجل الحافظة: يُحفظ في ملف داخل التطبيق، فلا يضيع عند إغلاق الكيبورد
 * أو عند مسح تخزين المتصفح الداخلي (WebView).
 */
object ClipStore {
    private const val FILE = "harf_clips.json"

    @Synchronized
    fun load(ctx: Context): String = try {
        val f = File(ctx.filesDir, FILE)
        if (f.exists()) f.readText(Charsets.UTF_8) else ""
    } catch (e: Exception) { "" }

    @Synchronized
    fun save(ctx: Context, json: String) {
        try {
            if (json.length > 3_000_000) return
            val target = File(ctx.filesDir, FILE)
            val tmp = File(ctx.filesDir, "$FILE.tmp")
            tmp.writeText(json, Charsets.UTF_8)
            if (!tmp.renameTo(target)) {
                target.writeText(json, Charsets.UTF_8)
                tmp.delete()
            }
        } catch (e: Exception) { }
    }
}
