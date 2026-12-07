package com.harf.keyboard

import android.content.Context
import android.net.Uri
import android.webkit.WebResourceResponse
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.RandomAccessFile

/**
 * مخزن «استوديو الملصقات»: كل ملصق ملف PNG شفاف (٥١٢×٥١٢) ومعه صورة مصغّرة، والفهرس ملف JSON واحد.
 * يكتب فيه التطبيق ويقرأ منه الكيبورد (عمليتان مختلفتان)، لذلك الكتابة ذرّية وبقفل ملف.
 * كل شيء يبقى على الجهاز، ولا يدخل النسخ الاحتياطي لأنه صور.
 */
object StickerStore {
    const val MAX = 300
    const val AUTHORITY = "com.harf.keyboard.stickers"
    const val SCHEME = "tolqar-sticker"
    private const val MAX_FULL = 2_000_000
    private const val MAX_THUMB = 400_000
    private val ID = Regex("[a-z0-9]{6,32}")

    fun validId(id: String): Boolean = ID.matches(id)

    fun dir(ctx: Context): File = File(ctx.filesDir, "stickers").also { if (!it.exists()) it.mkdirs() }
    fun full(ctx: Context, id: String): File = File(dir(ctx), "$id.png")
    fun thumb(ctx: Context, id: String): File = File(dir(ctx), "${id}_t.png")

    /** رابط الملصق الذي يُسلَّم لتطبيق المحادثة (مزوّد المحتوى الخاص بنا). */
    fun uri(id: String): Uri = Uri.parse("content://$AUTHORITY/s/$id.png")

    private fun index(ctx: Context) = File(dir(ctx), "index.json")

    private fun readAll(ctx: Context): JSONArray = try {
        val f = index(ctx)
        if (f.exists()) JSONArray(f.readText(Charsets.UTF_8)) else JSONArray()
    } catch (e: Exception) { JSONArray() }

    private fun writeAll(ctx: Context, a: JSONArray) {
        val target = index(ctx)
        val tmp = File(dir(ctx), "index.json.tmp")
        tmp.writeText(a.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(target)) {
            target.writeText(a.toString(), Charsets.UTF_8)
            tmp.delete()
        }
    }

    private fun <T> locked(ctx: Context, body: () -> T): T = synchronized(this) {
        RandomAccessFile(File(dir(ctx), "index.lock"), "rw").use { raf ->
            val lock = raf.channel.lock()
            try { body() } finally { lock.release() }
        }
    }

    /** الفهرس كنص JSON، الأحدث أولاً، دون الملصقات التي فُقد ملفها. */
    fun list(ctx: Context): String {
        val src = readAll(ctx)
        val rows = ArrayList<JSONObject>()
        for (i in 0 until src.length()) {
            val o = src.optJSONObject(i) ?: continue
            val id = o.optString("id")
            if (validId(id) && full(ctx, id).exists()) rows.add(o)
        }
        rows.sortByDescending { it.optLong("at", 0L) }
        val out = JSONArray()
        for (r in rows) out.put(r)
        return out.toString()
    }

    /** يحفظ ملصقاً جديداً. false إن امتلأ المخزن أو كانت البيانات غير صالحة. */
    fun save(ctx: Context, id: String, meta: String, full: ByteArray, thumb: ByteArray): Boolean {
        if (!validId(id) || full.isEmpty() || full.size > MAX_FULL || thumb.isEmpty() || thumb.size > MAX_THUMB) return false
        val m = try { JSONObject(meta) } catch (e: Exception) { JSONObject() }
        return try {
            locked(ctx) {
                val a = readAll(ctx)
                var exists = false
                for (i in 0 until a.length()) if (a.optJSONObject(i)?.optString("id") == id) exists = true
                if (!exists && a.length() >= MAX) return@locked false
                full(ctx, id).writeBytes(full)
                thumb(ctx, id).writeBytes(thumb)
                val row = JSONObject()
                row.put("id", id)
                row.put("n", m.optString("n", "").take(40))
                val k = m.optString("k", "photo")
                row.put("k", if (k == "text" || k == "video" || k == "photo") k else "photo")
                row.put("fv", m.optBoolean("fv", false))
                row.put("at", System.currentTimeMillis())
                val out = JSONArray()
                for (i in 0 until a.length()) {
                    val o = a.optJSONObject(i) ?: continue
                    if (o.optString("id") != id) out.put(o)
                }
                out.put(row)
                writeAll(ctx, out)
                true
            }
        } catch (e: Exception) { false }
    }

    /** تعديل الاسم أو المفضلة فقط. */
    fun update(ctx: Context, id: String, patch: String): Boolean {
        if (!validId(id)) return false
        val p = try { JSONObject(patch) } catch (e: Exception) { return false }
        return try {
            locked(ctx) {
                val a = readAll(ctx)
                var hit = false
                for (i in 0 until a.length()) {
                    val o = a.optJSONObject(i) ?: continue
                    if (o.optString("id") == id) {
                        if (p.has("n")) o.put("n", p.optString("n", "").take(40))
                        if (p.has("fv")) o.put("fv", p.optBoolean("fv", false))
                        hit = true
                    }
                }
                if (hit) writeAll(ctx, a)
                hit
            }
        } catch (e: Exception) { false }
    }

    fun delete(ctx: Context, id: String): Boolean {
        if (!validId(id)) return false
        return try {
            locked(ctx) {
                val a = readAll(ctx)
                val out = JSONArray()
                for (i in 0 until a.length()) {
                    val o = a.optJSONObject(i) ?: continue
                    if (o.optString("id") != id) out.put(o)
                }
                writeAll(ctx, out)
                full(ctx, id).delete()
                thumb(ctx, id).delete()
                true
            }
        } catch (e: Exception) { false }
    }

    /** يخدم صور الملصقات لصفحات الواجهة: tolqar-sticker://s/ID.png أو ID_t.png للمصغّرة. */
    fun response(ctx: Context, u: Uri): WebResourceResponse? {
        if (u.scheme != SCHEME) return null
        val seg = u.lastPathSegment ?: return null
        val name = seg.removeSuffix(".png")
        val isThumb = name.endsWith("_t")
        val id = if (isThumb) name.removeSuffix("_t") else name
        if (!validId(id)) return null
        val f = if (isThumb) thumb(ctx, id) else full(ctx, id)
        if (!f.exists()) return null
        return try {
            WebResourceResponse("image/png", null, FileInputStream(f)).also {
                it.responseHeaders = mapOf("Access-Control-Allow-Origin" to "*", "Cache-Control" to "max-age=31536000")
            }
        } catch (e: Exception) { null }
    }
}
