# Add project specific ProGuard rules here.
# By default, the flags in this file are appended to flags specified
# in $ANDROID_HOME/tools/proguard/proguard-android.txt
# You can edit the include path and order by changing the proguardFiles
# directive in build.gradle.
#
# For more details, see
#   http://developer.android.com/guide/developing/tools/proguard.html

# WebView apps rarely need extra rules; keep the class names for JS bridge if ever added:
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}