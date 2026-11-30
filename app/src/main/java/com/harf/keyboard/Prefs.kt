package com.harf.keyboard

import android.content.Context
import org.json.JSONObject

/** تخزين إعدادات حرف في مكان واحد يشاركه التطبيق ولوحة المفاتيح. */
object Prefs {
    private const val FILE = "harf_prefs"
    private const val KEY = "settings"

    fun load(ctx: Context): String =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getString(KEY, "{}") ?: "{}"

    /** يدمج المفاتيح الجديدة مع المحفوظة دون مسح الباقي. */
    @Synchronized
    fun merge(ctx: Context, json: String) {
        val sp = ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE)
        val cur = try { JSONObject(sp.getString(KEY, "{}") ?: "{}") } catch (e: Exception) { JSONObject() }
        val add = try { JSONObject(json) } catch (e: Exception) { return }
        val it = add.keys()
        while (it.hasNext()) {
            val k = it.next()
            cur.put(k, add.get(k))
        }
        sp.edit().putString(KEY, cur.toString()).apply()
    }
}
