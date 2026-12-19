# No custom shrinking rules are required for the debug build.
# Keep JavaScript bridge methods when producing a minified release APK.
-keepclassmembers class com.artcraft.photocraft.MainActivity$PhotoCraftBridge {
    @android.webkit.JavascriptInterface <methods>;
}
