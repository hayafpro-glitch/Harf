package com.harf.keyboard

import android.content.Context
import android.os.Build
import android.os.SystemClock
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * بوابة الفتح: الخزنة لا تُقرأ إلا بعد تأكيد الهوية (بصمة / وجه / رمز القفل).
 * كل عملية (التطبيق والكيبورد) لها بوابتها، والفتح ينتهي تلقائياً بعد دقيقتين من آخر استخدام.
 */
object VaultGate {
    private const val WINDOW = 120_000L
    @Volatile private var at = 0L
    @Volatile var listener: ((Boolean) -> Unit)? = null

    fun mark() { at = SystemClock.elapsedRealtime() }
    fun lock() { at = 0L }
    fun isOpen(): Boolean = at != 0L && SystemClock.elapsedRealtime() - at < WINDOW
}

/**
 * خزنة تولقار: كلمات مرور وبطاقات وهويات وملاحظات سرية.
 * تُشفَّر بـ AES-256-GCM بمفتاح داخل Android Keystore لا يخرج من الجهاز، وتُحفظ في ملف خاص بالتطبيق.
 * لا تُرسل إلى أي خادم. النسخة الاحتياطية للخزنة تُشفَّر بكلمة سر تختارها أنت (PBKDF2 + AES-GCM).
 */
object Vault {
    private const val FILE = "harf_vault.bin"
    private const val ALIAS = "tolqar_vault_key"
    private const val MAX_CHARS = 1_000_000
    private const val ITER = 200_000

    @Synchronized
    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore")
        ks.load(null)
        val existing = ks.getKey(ALIAS, null)
        if (existing is SecretKey) return existing
        val kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        kg.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return kg.generateKey()
    }

    /** يرجع قائمة العناصر كنص JSON. "[]" إن لم توجد خزنة بعد، و"" إن تعذّرت القراءة. */
    @Synchronized
    fun load(ctx: Context): String {
        try {
            val f = File(ctx.filesDir, FILE)
            if (!f.exists()) return "[]"
            val b = f.readBytes()
            if (b.size < 20) return ""
            val n = b[0].toInt() and 0xFF
            if (b.size <= 1 + n) return ""
            val iv = b.copyOfRange(1, 1 + n)
            val ct = b.copyOfRange(1 + n, b.size)
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            return String(c.doFinal(ct), Charsets.UTF_8)
        } catch (e: Exception) {
            return ""
        }
    }

    @Synchronized
    fun save(ctx: Context, json: String): Boolean {
        try {
            if (json.length > MAX_CHARS) return false
            JSONArray(json)
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.ENCRYPT_MODE, key())
            val iv = c.iv
            val ct = c.doFinal(json.toByteArray(Charsets.UTF_8))
            val out = ByteArray(1 + iv.size + ct.size)
            out[0] = iv.size.toByte()
            System.arraycopy(iv, 0, out, 1, iv.size)
            System.arraycopy(ct, 0, out, 1 + iv.size, ct.size)
            val target = File(ctx.filesDir, FILE)
            val tmp = File(ctx.filesDir, "$FILE.tmp")
            tmp.writeBytes(out)
            if (!tmp.renameTo(target)) {
                target.writeBytes(out)
                tmp.delete()
            }
            return true
        } catch (e: Exception) {
            return false
        }
    }

    private fun kdfName(): String =
        if (Build.VERSION.SDK_INT >= 26) "PBKDF2WithHmacSHA256" else "PBKDF2WithHmacSHA1"

    private fun derive(pass: String, salt: ByteArray, iter: Int, kdf: String): SecretKeySpec {
        val spec = PBEKeySpec(pass.toCharArray(), salt, iter, 256)
        val raw = SecretKeyFactory.getInstance(kdf).generateSecret(spec).encoded
        return SecretKeySpec(raw, "AES")
    }

    /** نسخة احتياطية مشفّرة بكلمة سر (تُستعاد على أي جهاز). تعيد "" عند الفشل. */
    fun exportEncrypted(ctx: Context, pass: String): String {
        try {
            if (pass.length < 6) return ""
            val items = load(ctx)
            if (items.isEmpty()) return ""
            val rnd = SecureRandom()
            val salt = ByteArray(16)
            rnd.nextBytes(salt)
            val iv = ByteArray(12)
            rnd.nextBytes(iv)
            val kdf = kdfName()
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.ENCRYPT_MODE, derive(pass, salt, ITER, kdf), GCMParameterSpec(128, iv))
            val ct = c.doFinal(items.toByteArray(Charsets.UTF_8))
            val o = JSONObject()
            o.put("v", 1)
            o.put("kdf", kdf)
            o.put("iter", ITER)
            o.put("salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            o.put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            o.put("ct", Base64.encodeToString(ct, Base64.NO_WRAP))
            return o.toString()
        } catch (e: Exception) {
            return ""
        }
    }

    /**
     * يستعيد نسخة مشفّرة ويدمجها مع الموجود (العنصر بنفس المعرّف يُستبدل، والجديد يُضاف).
     * يعيد عدد العناصر المستعادة، أو -1 إن كانت كلمة السر خاطئة أو الملف تالفاً، أو -2 إن تعذّر الحفظ.
     */
    fun importEncrypted(ctx: Context, envelope: String, pass: String): Int {
        val incoming: JSONArray = try {
            val o = JSONObject(envelope)
            val salt = Base64.decode(o.getString("salt"), Base64.NO_WRAP)
            val iv = Base64.decode(o.getString("iv"), Base64.NO_WRAP)
            val ct = Base64.decode(o.getString("ct"), Base64.NO_WRAP)
            val iter = o.optInt("iter", ITER)
            if (iter < 10_000 || iter > 2_000_000) return -1
            val c = Cipher.getInstance("AES/GCM/NoPadding")
            c.init(Cipher.DECRYPT_MODE, derive(pass, salt, iter, o.optString("kdf", "PBKDF2WithHmacSHA256")), GCMParameterSpec(128, iv))
            JSONArray(String(c.doFinal(ct), Charsets.UTF_8))
        } catch (e: Exception) {
            return -1
        }
        try {
            // إن كانت الخزنة الحالية غير قابلة للقراءة (مفتاح تغيّر) نبدأ بخزنة جديدة من النسخة
            val cur = load(ctx).ifEmpty { "[]" }
            val merged = JSONArray()
            val have = HashMap<String, Int>()
            val old = JSONArray(cur)
            for (i in 0 until old.length()) {
                val row = old.getJSONObject(i)
                have[row.optString("id")] = merged.length()
                merged.put(row)
            }
            var n = 0
            for (i in 0 until incoming.length()) {
                val row = incoming.optJSONObject(i) ?: continue
                val id = row.optString("id")
                if (id.isEmpty()) continue
                val at = have[id]
                if (at != null) {
                    merged.put(at, row)
                } else {
                    have[id] = merged.length()
                    merged.put(row)
                }
                n++
            }
            return if (save(ctx, merged.toString())) n else -2
        } catch (e: Exception) {
            return -2
        }
    }
}
