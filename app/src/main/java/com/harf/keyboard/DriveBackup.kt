package com.harf.keyboard

import android.content.Context
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * نسخة احتياطية في Google Drive داخل مجلد التطبيق الخاص (appDataFolder): لا يراه إلا التطبيق نفسه،
 * ولا يطلب التطبيق صلاحية على باقي ملفات Drive. الاتصال مباشر بين الجهاز وGoogle ولا يمر بأي خادم لنا.
 */
object DriveBackup {
    const val SCOPE = "https://www.googleapis.com/auth/drive.appdata"
    private const val FILE_NAME = "tolqar-keyboard-backup.json"
    private const val PREFS = "tolqar_drive"
    private const val API = "https://www.googleapis.com/drive/v3/files"
    private const val UPLOAD = "https://www.googleapis.com/upload/drive/v3/files"
    private const val MAX_BYTES = 6_000_000

    class DriveException(val code: Int, msg: String) : IOException(msg)

    private fun sp(ctx: Context) = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isLinked(ctx: Context): Boolean = sp(ctx).getBoolean("on", false)

    fun state(ctx: Context): String {
        val p = sp(ctx)
        val o = JSONObject()
        o.put("on", p.getBoolean("on", false))
        o.put("email", p.getString("email", "") ?: "")
        o.put("at", p.getLong("at", 0L))
        return o.toString()
    }

    fun link(ctx: Context, email: String?) {
        val e = sp(ctx).edit().putBoolean("on", true)
        if (!email.isNullOrEmpty()) e.putString("email", email)
        e.apply()
    }

    fun unlink(ctx: Context) {
        sp(ctx).edit().clear().apply()
    }

    fun setAt(ctx: Context, at: Long) {
        sp(ctx).edit().putLong("at", at).apply()
    }

    private fun conn(url: String, method: String, token: String): HttpURLConnection {
        val c = URL(url).openConnection() as HttpURLConnection
        c.requestMethod = method
        c.connectTimeout = 15000
        c.readTimeout = 30000
        c.setRequestProperty("Authorization", "Bearer $token")
        return c
    }

    private fun body(c: HttpURLConnection): String {
        val code = c.responseCode
        val stream = if (code in 200..299) c.inputStream else c.errorStream
        val text = stream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
        if (code !in 200..299) throw DriveException(code, text.take(120))
        return text
    }

    private fun parseTime(s: String): Long = try {
        val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        f.timeZone = TimeZone.getTimeZone("UTC")
        f.parse(s.take(19))?.time ?: 0L
    } catch (e: Exception) { 0L }

    /** يرجع قائمة (المعرّف، وقت الإنشاء) للنسخ، الأحدث أولاً. */
    private fun list(token: String): List<Pair<String, Long>> {
        val q = URLEncoder.encode("name='$FILE_NAME' and trashed=false", "UTF-8")
        val fields = URLEncoder.encode("files(id,createdTime)", "UTF-8")
        val url = "$API?spaces=appDataFolder&q=$q&orderBy=createdTime%20desc&pageSize=20&fields=$fields"
        val c = conn(url, "GET", token)
        try {
            val arr = JSONObject(body(c)).optJSONArray("files") ?: return emptyList()
            val out = ArrayList<Pair<String, Long>>()
            for (i in 0 until arr.length()) {
                val f = arr.getJSONObject(i)
                out.add(Pair(f.getString("id"), parseTime(f.optString("createdTime", ""))))
            }
            return out
        } finally { c.disconnect() }
    }

    /** وقت أحدث نسخة في Drive، أو 0 إن لم توجد. */
    fun latestAt(token: String): Long = list(token).firstOrNull()?.second ?: 0L

    /** يرفع النسخة كملف جديد، وبعد نجاحه فقط يحذف النسخ الأقدم (فلا تضيع نسخة إن فشل الرفع). */
    fun upload(token: String, json: String): Long {
        val old = list(token)
        val boundary = "tolqar" + System.currentTimeMillis()
        val meta = JSONObject()
        meta.put("name", FILE_NAME)
        meta.put("parents", org.json.JSONArray().put("appDataFolder"))
        val payload = StringBuilder()
            .append("--").append(boundary).append("\r\n")
            .append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            .append(meta.toString()).append("\r\n")
            .append("--").append(boundary).append("\r\n")
            .append("Content-Type: application/json; charset=UTF-8\r\n\r\n")
            .append(json).append("\r\n")
            .append("--").append(boundary).append("--")
            .toString().toByteArray(Charsets.UTF_8)
        val c = conn("$UPLOAD?uploadType=multipart&fields=id", "POST", token)
        try {
            c.doOutput = true
            c.setRequestProperty("Content-Type", "multipart/related; boundary=$boundary")
            c.setFixedLengthStreamingMode(payload.size)
            c.outputStream.use { it.write(payload) }
            body(c)
        } finally { c.disconnect() }
        for ((id, _) in old) {
            try {
                val d = conn("$API/$id", "DELETE", token)
                try { d.responseCode } finally { d.disconnect() }
            } catch (e: Exception) { }
        }
        return System.currentTimeMillis()
    }

    /** يحمّل أحدث نسخة، أو null إن لم توجد. */
    fun download(token: String): String? {
        val id = list(token).firstOrNull()?.first ?: return null
        val c = conn("$API/$id?alt=media", "GET", token)
        try {
            val code = c.responseCode
            if (code !in 200..299) {
                val err = c.errorStream?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
                throw DriveException(code, err.take(120))
            }
            val bytes = c.inputStream.use { it.readBytes() }
            if (bytes.size > MAX_BYTES) throw DriveException(-1, "big")
            return bytes.toString(Charsets.UTF_8)
        } finally { c.disconnect() }
    }
}
