# Keep the app's own classes intact: the WebView bridge (@JavascriptInterface),
# the IME service and the overlay are looked up by name at runtime.
-keep class com.harf.keyboard.** { *; }
-keepattributes JavascriptInterface,*Annotation*,Signature,InnerClasses,EnclosingMethod
-keepclassmembers class * { @android.webkit.JavascriptInterface <methods>; }
