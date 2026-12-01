package com.harf.keyboard

import android.app.Application
import android.os.Build
import android.webkit.WebView

/**
 * الكيبورد يعمل في عملية مستقلة (:ime) حتى لا يتعطل عند الكتابة داخل خانات التطبيق نفسه.
 * ويحتاج WebView في أي عملية ثانية إلى مجلد بيانات خاص به.
 */
class HarfApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 28) {
            try {
                val p = Application.getProcessName()
                if (p != null && p.endsWith(":ime")) WebView.setDataDirectorySuffix("ime")
            } catch (e: Exception) { }
        }
    }
}
