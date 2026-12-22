# Add project specific ProGuard rules here.
# Unity Ads SDK keep rules (safe for release builds if minify is enabled)
-keepattributes SourceFile,LineNumberTable
-keepattributes JavascriptInterface
-keep class android.webkit.JavascriptInterface { *; }
-keep class com.unity3d.ads.** { *; }
-keep class com.unity3d.services.** { *; }
-dontwarn com.google.ads.**
-dontwarn com.unity3d.**
