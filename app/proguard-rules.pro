# Keep the entry points Compose and the Android framework look up by name.
-keep class org.eyesearch.eyebrowse.MainActivity { *; }

# Tink, pulled in by the encrypted store, refers to annotations that are compile-time only.
-dontwarn com.google.errorprone.annotations.**
-dontwarn javax.annotation.**
