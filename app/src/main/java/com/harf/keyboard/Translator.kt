package com.harf.keyboard

import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** ترجمة عربي ⇄ إنجليزي عبر الإنترنت (تُستدعى فقط عند ضغط زر الترجمة). */
object Translator {

    fun translate(text: String, to: String): String =
        try { google(text, to) } catch (e: Exception) { myMemory(text, to) }

    private fun get(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000
        c.readTimeout = 10000
        c.setRequestProperty("User-Agent", "Mozilla/5.0")
        try {
            if (c.responseCode != 200) throw IOException("HTTP ${c.responseCode}")
            return c.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private fun google(text: String, to: String): String {
        val q = URLEncoder.encode(text, "UTF-8")
        val body = get("https://translate.googleapis.com/translate_a/single?client=gtx&sl=auto&tl=$to&dt=t&q=$q")
        val arr = JSONArray(body).getJSONArray(0)
        val sb = StringBuilder()
        for (i in 0 until arr.length()) {
            val seg = arr.optJSONArray(i) ?: continue
            sb.append(seg.optString(0, ""))
        }
        val r = sb.toString()
        if (r.isBlank()) throw IOException("empty")
        return r
    }

    private fun myMemory(text: String, to: String): String {
        val from = if (to == "ar") "en" else "ar"
        val q = URLEncoder.encode(text, "UTF-8")
        val body = get("https://api.mymemory.translated.net/get?q=$q&langpair=$from%7C$to")
        val r = JSONObject(body).getJSONObject("responseData").getString("translatedText")
        if (r.isBlank()) throw IOException("empty")
        return r
    }
}
