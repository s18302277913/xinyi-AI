# Compose / Kotlin defaults — minify disabled in release for now.
# Keep generic info for debugging stack traces.
-keepattributes Signature, *Annotation*, InnerClasses, EnclosingMethod, SourceFile, LineNumberTable

# Kotlinx Serialization
-keepclasseswithmembers class * {
    @kotlinx.serialization.Serializable <fields>;
}
-keepclasseswithmembers,allowshrinking,allowobfuscation class * {
    public static ** Companion;
}
